package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Between the first question and the result: answering, files, pinyin, leaving (spec lesson, KB-1, KB-2). */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonLearningTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private fun host() = LessonHost(folder.root)

    private fun hostAtFirstQuestion() = host().also {
        it.server.give(lessonOf(card("e1"), choose("e2"), choose("e3"), card("e4")))
    }

    @Test
    fun actions_moveTheLessonOn() {
        val host = hostAtFirstQuestion()
        host.next()
        assertEquals("e2", host.askedId)
        assertEquals(LessonProgress(2, 4), host.learning.progress)

        host.check("b")
        assertEquals(AnswerFeedback.WRONG_FIRST, host.learning.question.feedback)
        assertEquals(listOf("b"), host.learning.question.answer)
        host.retry()
        assertNull(host.learning.question.feedback)
        assertEquals(2, host.learning.question.tryNumber)
        host.answerAndNext("a")
        assertEquals("e3", host.askedId)
    }

    @Test
    fun tapDrawnForAnEarlierQuestion_doesNothing() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onQuestionAction(QuestionAction.Next("e1"))
        host.viewModel.onQuestionAction(QuestionAction.Check("e1", listOf("a")))

        assertEquals("e2", host.askedId)
        assertNull(host.learning.question.feedback)
    }

    @Test
    fun fileThatDidNotCome_isAskedForOnceMore_whenItsQuestionComes() {
        val host = host()
        host.bundled.fail(DONGXI, AssetFailureReason.NOT_FOUND)
        host.server.give(lessonOf(choose("e1"), choose("e2", sound = DONGXI), choose("e3")))
        fun timesAsked() = host.assets.asked.count { it == DONGXI }
        assertEquals("before the lesson", 1, timesAsked())
        host.check("a")
        assertEquals("another question", 1, timesAsked())

        host.next()
        assertEquals("e2", host.askedId)
        assertEquals(2, timesAsked())
        assertTrue(host.learning.files.isBlocked(host.learning.question.exercise))

        host.viewModel.onExitClick()
        host.viewModel.onExitDismissed()
        host.viewModel.onPinyinChange(false)
        assertEquals("the same question is still there", 2, timesAsked())
        assertFalse("nobody tapped retry", host.learning.files.canSkip(host.learning.question.exercise))
        host.check("b")
        host.retry()
        assertEquals("its second try is no new question", 2, timesAsked())
    }

    @Test
    fun filesArriving_showInTheState() = runTest {
        val host = host()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.server.give(lessonOf(choose("e1", sound = SHU)))
        advanceTimeBy(10_001)
        assertEquals(FileState.Loading, host.learning.files.of(SHU))

        gate.complete(Unit)
        assertTrue(host.learning.files.of(SHU) is FileState.Ready)
        assertFalse(host.learning.files.isBlocked(host.learning.question.exercise))
    }

    @Test
    fun skip_leavesTheQuestionOut() {
        val host = host()
        host.bundled.fail(SHU, AssetFailureReason.NOT_FOUND)
        host.server.give(lessonOf(choose("e1", sound = SHU), choose("e2")))
        host.skip()

        assertEquals("e2", host.askedId)
        assertEquals(LessonProgress(1, 1), host.learning.progress)
    }

    @Test
    fun pinyinSwitch_isSaved_andStaysForTheNextQuestion() {
        val host = hostAtFirstQuestion()
        assertTrue(host.learning.pinyinShown)
        host.viewModel.onPinyinChange(false)

        assertEquals(false, host.pinyin.saved.value)
        assertFalse(host.learning.pinyinShown)
        host.next()
        assertFalse(host.learning.pinyinShown)
    }

    @Test
    fun networkBack_keepsTheQuestion() {
        val host = hostAtFirstQuestion()
        host.next()
        host.check("b")
        val before = host.state
        host.network.comeBack()

        assertEquals(before, host.state)
        assertEquals(1, host.server.loads.size)
    }

    @Test
    fun exit_beforeAnythingIsDone_closesAtOnce() {
        val host = hostAtFirstQuestion()
        host.viewModel.onExitClick()

        assertTrue(host.closed)
        assertFalse(host.learning.askingToExit)
        assertEquals("nobody was asked", listOf(started()), host.events)
    }

    @Test
    fun exit_afterACard_asksFirst() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onExitClick()
        assertTrue(host.learning.askingToExit)
        assertFalse(host.closed)
        assertEquals(listOf(started()), host.events)

        host.viewModel.onExitDismissed()
        assertFalse(host.learning.askingToExit)
        assertFalse(host.closed)
        assertEquals("e2", host.askedId)
        assertEquals(listOf(started()), host.events)
    }

    @Test
    fun exitConfirmed_closes_andIsRecordedOnce() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onExitClick()
        host.viewModel.onExitConfirmed()
        assertTrue(host.closed)
        assertEquals(listOf(started(), exited(index = 2)), host.events)

        host.viewModel.onExitConfirmed()
        host.viewModel.onExitClick()
        host.clear()
        assertEquals(listOf(started(), exited(index = 2)), host.events)
        assertEquals("nothing to send", 0, host.server.submissions.size)
    }

    /** The dialog comes a frame after the tap on exit, so a tap on "Kiểm tra" can still get through. */
    @Test
    fun tapThatSlipsInWhileAsked_doesNothing() {
        val host = host()
        host.server.give(lessonOf(choose("e1"), choose("e2")))
        host.answerAndNext("a")
        host.viewModel.onExitClick()
        val asked = host.state
        host.check("a")
        assertEquals("the last question is still open", asked, host.state)
        assertEquals("the lesson is not settled", 0, host.server.submissions.size)

        host.viewModel.onExitConfirmed()
        host.clear()
        assertEquals("left, not completed too", listOf(started(), exited(index = 2)), host.events)
    }

    @Test
    fun exitDismissed_letsTheLearnerGoOn() {
        val host = host()
        host.server.give(lessonOf(choose("e1"), choose("e2")))
        host.answerAndNext("a")
        host.viewModel.onExitClick()
        host.viewModel.onExitDismissed()
        host.answerAndNext("a")
        host.viewModel.onExitConfirmed()

        assertFalse("the question was answered with no", host.closed)
        assertEquals(1, host.server.submissions.size)
    }

    @Test
    fun exitConfirmed_withoutAQuestion_doesNothing() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onExitConfirmed()

        assertFalse(host.closed)
        assertEquals(listOf(started()), host.events)
    }

    @Test
    fun afterClosing_tapsDoNothing() {
        val host = hostAtFirstQuestion()
        host.viewModel.onExitClick()
        host.next()

        assertEquals("e1", host.askedId)
    }
}
