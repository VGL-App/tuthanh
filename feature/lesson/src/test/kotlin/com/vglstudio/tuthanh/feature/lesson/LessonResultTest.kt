package com.vglstudio.tuthanh.feature.lesson

import androidx.lifecycle.viewModelScope
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.OptionLabel
import kotlinx.coroutines.job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** From the last scored answer on: sending, the result, leaving (spec lesson, KB-36, KB-37, and section 6). */
class LessonResultTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    /** Two scored questions and a card after them. */
    private fun host() = LessonHost(folder.root).also {
        it.server.give(lessonOf(choose("e1"), choose("e2"), card("e3")))
    }

    /** The result screen with [right] of the two questions right, while the server has not answered. */
    private fun finishedHost(right: Int = 2) = host().also { host ->
        repeat(2) { if (it < right) host.answerAndNext("a") else host.failAndNext() }
        host.next()
    }

    @Test
    fun lastScoredAnswer_isSentAtOnce_andTheLessonGoesOn() {
        val host = host()
        host.answerAndNext("a")
        assertEquals(0, host.server.submissions.size)
        host.check("a")
        assertEquals(1, host.server.submissions.size)
        assertEquals(listOf("e1", "e2"), host.server.submissions.single().results.map { it.exerciseId })

        host.next()
        host.server.failSubmit()
        assertEquals("the learner is not interrupted", "e3", host.askedId)
        host.next()
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(1, host.server.submissions.size)
    }

    @Test
    fun whileSending_theAppsOwnScoreIsShown() {
        val host = finishedHost(right = 1)

        assertEquals(
            LessonUiState.Finished(
                title = TITLE,
                passScore = 80.0,
                outcome = LessonOutcome.Scored(50.0, passed = false),
                delivery = ResultDelivery.Sending,
                wrongQuestions = listOf(choose("e2")),
                newWords = listOf(word("w_shu"), word("w_ren")),
            ),
            host.state,
        )
        assertEquals("the server may still refuse the score", listOf(started()), host.events)
    }

    @Test
    fun serverAnswer_replacesTheAppsScore() {
        val host = finishedHost(right = 1)
        host.server.record(result(score = 92.3, passed = true))

        assertEquals(LessonOutcome.Scored(92.3, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.Sent(NEXT), host.finished.delivery)
        assertEquals(listOf(started(), completed(passed = true, score = 92)), host.events)
        assertEquals(listOf(LESSON), host.recorded)
    }

    @Test
    fun answerBeforeTheResultScreen_isKept_andRecordedOnlyThere() {
        val host = host()
        host.answerAndNext("a")
        host.answerAndNext("a")
        host.server.record(result(score = 79.9, passed = false))
        assertEquals(listOf(started()), host.events)

        host.next()
        assertEquals(LessonOutcome.Scored(79.9, passed = false), host.finished.outcome)
        assertEquals(listOf(started(), completed(passed = false, score = 79)), host.events)
    }

    @Test
    fun nextLesson_isOffered_onlyWhenItIsOpenAndThisOneIsPassed() {
        val cases = mapOf(
            result(score = 100.0, passed = true, next = NEXT_LOCKED) to null,
            result(score = 100.0, passed = true, next = null) to null,
            result(score = 50.0, passed = false, next = NEXT) to null,
            result(score = 100.0, passed = true, next = NEXT) to NEXT,
        )
        cases.forEach { (answer, offered) ->
            val host = finishedHost()
            host.server.record(answer)
            assertEquals(ResultDelivery.Sent(offered), host.finished.delivery)
        }
    }

    @Test
    fun failedSending_keepsTheScore_andSendsTheSameAgain() {
        val host = finishedHost()
        host.server.failSubmit()
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(emptyList<String>(), host.recorded)
        host.network.comeBack()
        assertEquals("only the learner sends again", 1, host.server.submissions.size)

        host.viewModel.onSendAgain()
        assertEquals(ResultDelivery.Sending, host.finished.delivery)
        host.viewModel.onSendAgain()
        assertEquals("a second tap", 2, host.server.submissions.size)
        assertEquals("the same ids", host.server.submissions[0], host.server.submissions[1])

        host.server.record(result(score = 100.0, passed = true))
        assertEquals(ResultDelivery.Sent(NEXT), host.finished.delivery)
        host.viewModel.onSendAgain()
        assertEquals("already sent", 2, host.server.submissions.size)
        assertEquals(listOf(LESSON), host.recorded)
        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    /** The event of a go is never corrected, so what counts is the first answer, also if it was a failure. */
    @Test
    fun failedSending_isRecordedAtOnce_andNotChangedLater() {
        val host = finishedHost(right = 1)
        assertEquals(listOf(started()), host.events)
        host.server.failSubmit()
        val events = listOf(started(), completed(passed = false, score = 50))
        assertEquals("with the app's own score", events, host.events)

        host.viewModel.onSendAgain()
        host.server.record(result(score = 90.0, passed = true))
        assertEquals("the screen follows the server", LessonOutcome.Scored(90.0, passed = true), host.finished.outcome)
        assertEquals(events, host.events)
        host.viewModel.onExitClick()
        host.clear()
        assertEquals(events, host.events)
    }

    @Test
    fun answerWithoutResult_countsAsNotSent() {
        val host = finishedHost()
        host.server.record(null)
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(emptyList<String>(), host.recorded)

        host.viewModel.onSendAgain()
        assertEquals(host.server.submissions[0], host.server.submissions[1])
        host.server.record(result(score = 50.0, passed = false))
        assertEquals(LessonOutcome.Scored(50.0, passed = false), host.finished.outcome)
        assertEquals(ResultDelivery.Sent(openLesson = null), host.finished.delivery)
        assertEquals(listOf(LESSON), host.recorded)
    }

    @Test
    fun everyAnswerRefused_isNeitherPassedNorFailed() {
        val host = finishedHost()
        host.server.record(result(score = null, passed = false))

        assertEquals(LessonOutcome.NotScored, host.finished.outcome)
        assertEquals(ResultDelivery.Sent(openLesson = null), host.finished.delivery)
        assertEquals(listOf(started(), completed(passed = false, score = null)), host.events)
    }

    @Test
    fun lessonOfCards_isPassedWithoutAScore() {
        val host = LessonHost(folder.root)
        host.server.give(lessonOf(card("e1")))
        host.next()
        assertEquals(LessonOutcome.Studied, host.finished.outcome)
        assertEquals(ResultDelivery.Sending, host.finished.delivery)

        host.server.record(result(score = null, passed = true))
        assertEquals(LessonOutcome.Studied, host.finished.outcome)
        assertEquals(ResultDelivery.Sent(NEXT), host.finished.delivery)
        assertEquals(listOf(started(), completed(passed = true, score = null)), host.events)
    }

    @Test
    fun leavingTheResult_doesNotStopTheSending() {
        val host = finishedHost(right = 1)
        host.viewModel.onExitClick()
        assertTrue(host.closed)
        val events = listOf(started(), completed(passed = false, score = 50))
        assertEquals("with the app's own score", events, host.events)
        host.clear()
        assertEquals(emptyList<String>(), host.recorded)

        host.server.record(result(score = 50.0, passed = false))
        assertEquals(listOf(LESSON), host.recorded)
        assertEquals(events, host.events)
    }

    @Test
    fun leavingTheResult_thenFailing_tellsNobody() {
        val host = finishedHost()
        host.viewModel.onExitClick()
        host.clear()
        host.server.failSubmit()

        assertEquals(emptyList<String>(), host.recorded)
        assertEquals(1, host.server.submissions.size)
    }

    @Test
    fun exitOnceTheScoreIsFinal_isACompletedLesson() {
        val host = host()
        host.answerAndNext("a")
        host.answerAndNext("a")
        host.viewModel.onExitClick()

        assertTrue("nothing can be lost, so nobody asks", host.closed)
        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    /** The app's own score only stands in for an answer that is not here yet. */
    @Test
    fun exitBeforeTheResultScreen_withTheAnswerHere_recordsTheServersScore() {
        val host = host()
        host.answerAndNext("a")
        host.failAndNext()
        host.server.record(result(score = 100.0, passed = true))
        assertEquals("e3", host.askedId)
        host.viewModel.onExitClick()

        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    /** The safety net for a way out that does not go through the exit button. */
    @Test
    fun screenGoneOnceTheScoreIsFinal_isACompletedLesson() {
        val host = finishedHost()
        host.clear()

        assertFalse(host.closed)
        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    @Test
    fun learnAgain_isANewGo() {
        val host = finishedHost(right = 1)
        host.viewModel.onLearnAgain()
        assertEquals("e1", host.askedId)
        assertEquals("the lesson is still here", 1, host.server.loads.size)
        val firstGo = listOf(started(), completed(passed = false, score = 50), started())
        assertEquals(firstGo, host.events)

        host.server.record(result(score = 50.0, passed = false))
        assertEquals("the answer to the first go", "e1", host.askedId)
        assertEquals(listOf(LESSON), host.recorded)
        host.answerAndNext("a")
        host.answerAndNext("a")
        host.next()
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.Sending, host.finished.delivery)
        assertNotEquals(host.server.submissions[0].sessionId, host.server.submissions[1].sessionId)
        assertEquals(firstGo, host.events)
    }

    /** Otherwise every go would leave its collectors behind until the screen is gone. */
    @Test
    fun learnAgain_endsTheCoroutinesOfTheFirstGo() {
        val host = host()
        fun running() = host.viewModel.viewModelScope.coroutineContext.job.children.count()
        val atFirst = running()
        repeat(2) { host.answerAndNext("a") }
        host.next()
        host.viewModel.onLearnAgain()

        assertEquals("e1", host.askedId)
        assertEquals(atFirst, running())
    }

    /** Nothing is stored yet: the result of the first go is lost, as when the learner leaves the screen. */
    @Test
    fun learnAgain_afterAFailedSending_givesThatResultUp() {
        val host = finishedHost(right = 1)
        host.server.failSubmit()
        host.viewModel.onLearnAgain()
        host.viewModel.onSendAgain()
        host.network.comeBack()
        assertEquals("nobody sends the first go again", 1, host.server.submissions.size)
        assertEquals(listOf(started(), completed(passed = false, score = 50), started()), host.events)

        repeat(2) { host.answerAndNext("a") }
        host.next()
        assertEquals(2, host.server.submissions.size)
        assertNotEquals(host.server.submissions[0].sessionId, host.server.submissions[1].sessionId)
        host.server.record(result(score = 100.0, passed = true))
        assertEquals("only the second go", listOf(LESSON), host.recorded)
    }

    @Test
    fun learnAgain_beforeTheResult_doesNothing() {
        val host = host()
        host.answerAndNext("a")
        host.viewModel.onLearnAgain()
        host.viewModel.onSendAgain()

        assertEquals("e2", host.askedId)
        assertEquals(0, host.server.submissions.size)
    }

    @Test
    fun log_hasNoAnswerAndNoContent() {
        // Ids no other word of a log line contains, unlike "a" and "b".
        val options = listOf("optRight", "optWrong", "optOther")
        fun question(id: String) = choose(id).copy(
            options = options.map { MeaningOption(it, OptionLabel.Meaning("nghĩa $it"), whyWrong = null) },
            answerId = "optRight",
        )
        val host = LessonHost(folder.root)
        host.server.failLoad(ApiError.Server("sách"))
        host.viewModel.onRetry()
        host.server.give(lessonOf(question("e1"), question("e2")))
        host.answerAndNext("optRight")
        host.check("optWrong")
        host.retry()
        host.answerAndNext("optWrong")
        host.server.failSubmit()
        host.viewModel.onSendAgain()
        host.server.record(result(score = 50.0, passed = false))
        host.viewModel.onExitClick()

        val messages = host.logger.entries.map { it.message }
        assertTrue("$messages", messages.size > 5)
        val session = host.server.submissions.last()
        assertEquals(3, session.results.size)
        val ids = session.results.map { it.attemptId } + session.sessionId
        val secrets = listOf(TITLE, "sách", "书", "nghĩa") + options + ids
        assertEquals(emptyList<String>(), messages.filter { message -> secrets.any { it in message } })
    }
}
