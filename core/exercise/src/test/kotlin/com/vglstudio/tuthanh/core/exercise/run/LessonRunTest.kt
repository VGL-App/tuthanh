package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonRunTest {
    @Test
    fun questions_comeInLessonOrder_withProgress() {
        val run = runOf(lessonOf(card("e1"), choose("e2"), trueFalse("e3", answer = true)))

        assertEquals("e1", run.askedId)
        assertEquals(LessonProgress(1, 3), run.state.value.progress)
        run.next()
        assertEquals("e2", run.askedId)
        assertEquals(listOf("a", "b", "c"), run.asking.optionIds)
        run.answer(listOf("a"))
        assertEquals("still on the answered question", LessonProgress(2, 3), run.state.value.progress)
        run.next()
        assertEquals("e3", run.askedId)
        assertEquals(listOf("true", "false"), run.asking.optionIds)
        run.answerAndNext("true")
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(LessonProgress(3, 3), run.state.value.progress)
    }

    @Test
    fun droppedQuestions_areNotInProgress() {
        val run = runOf(
            lessonOf(listen("e1"), choose("e2"), skipped = listOf(skipped("e0", OmitReason.UNSUPPORTED_TYPE))),
        )

        assertEquals(LessonProgress(1, 2), run.state.value.progress)
        run.skipForMissingFile()
        assertEquals("e2", run.askedId)
        assertEquals(LessonProgress(1, 1), run.state.value.progress)
    }

    @Test
    fun rightAnswer_hasNoSecondTry() {
        val run = runOf(lessonOf(choose("e1"), choose("e2")))

        run.answer(listOf("a"))

        assertEquals(AnswerFeedback.CORRECT, run.asking.feedback)
        assertEquals(listOf("a"), run.asking.answer)
        run.retry()
        assertEquals("retry does nothing", AnswerFeedback.CORRECT, run.asking.feedback)
        run.next()
        assertEquals("e2", run.askedId)
    }

    @Test
    fun wrongTwice_showsBothTries() {
        val run = runOf(lessonOf(choose("e1"), choose("e2")))

        run.answer(listOf("b"))
        assertEquals(AnswerFeedback.WRONG_FIRST, run.asking.feedback)
        run.next()
        assertEquals("cannot leave before the second try", "e1", run.askedId)

        run.retry()
        assertEquals(2, run.asking.tryNumber)
        assertNull(run.asking.feedback)
        assertEquals(emptyList<String>(), run.asking.answer)

        run.answer(listOf("c"))
        assertEquals(AnswerFeedback.WRONG_FINAL, run.asking.feedback)
        assertEquals(listOf("c"), run.asking.answer)
        run.next()
        assertEquals("e2", run.askedId)
    }

    @Test
    fun twoOptions_wrongIsFinal() {
        val lesson = lessonOf(trueFalse("e1", answer = true), choose("e2", options = "ab"), choose("e3"))
        val run = runOf(lesson)

        run.answer(listOf("false"))
        assertEquals(AnswerFeedback.WRONG_FINAL, run.asking.feedback)
        run.next()
        run.answer(listOf("b"))
        assertEquals(AnswerFeedback.WRONG_FINAL, run.asking.feedback)
        run.next()
        assertEquals("e3", run.askedId)
    }

    @Test
    fun retry_movesEveryOption_forEverySeed() {
        for (options in listOf("abc", "abcd", "abcde")) {
            val orders = (0 until 200).map { seed ->
                val run = runOf(lessonOf(choose("e1", options = options)), seed = seed)
                val before = run.asking.optionIds
                run.answer(listOf("b"))
                run.retry()
                val after = run.asking.optionIds
                assertEquals("same options", before.sorted(), after.sorted())
                before.zip(after).forEach { (old, new) -> assertNotEquals("seed $seed: $after", old, new) }
                after
            }
            assertTrue("the order depends on the seed", orders.distinct().size > 1)
        }
    }

    @Test
    fun score_isFromFirstTries() {
        val run = runOf(lessonOf(choose("e1"), choose("e2")))

        run.answer(listOf("b"))
        run.retry()
        run.answerAndNext("a")
        run.answerAndNext("a")

        assertEquals(LessonScore(50.0, passed = false), run.settled?.score)
    }

    @Test
    fun score_hasNoCardsAndNoDroppedQuestions() {
        val run = runOf(
            lessonOf(
                card("e1"),
                listen("e2"),
                choose("e3"),
                skipped = listOf(skipped("e4", OmitReason.UNSUPPORTED_TYPE)),
            ),
        )

        run.next()
        run.skipForMissingFile()
        run.answer(listOf("a"))

        assertEquals(LessonScore(100.0, passed = true), run.settled?.score)
    }

    @Test
    fun settles_atTheLastAnswer_beforeNext() {
        val run = runOf(lessonOf(choose("e1"), choose("e2"), card("e3")))

        run.answerAndNext("a")
        assertNull(run.settled)
        run.answer(listOf("b"))
        assertNull("a second try is still to come", run.settled)
        run.retry()
        run.answer(listOf("b"))

        val settled = run.settled
        assertNotNull(settled)
        run.next()
        assertEquals("cards still follow", "e3", run.askedId)
        run.next()
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals("settled once", settled, run.settled)
    }

    @Test
    fun lastScoredQuestionDropped_settlesWithTheOthers() {
        val run = runOf(lessonOf(choose("e1"), listen("e2"), card("e3")))

        run.answerAndNext("a")
        assertNull(run.settled)
        run.skipForMissingFile()

        assertEquals("settled before the card is passed", "e3", run.askedId)
        assertEquals(LessonScore(100.0, passed = true), run.settled?.score)
        assertEquals(listOf(OmittedExercise("e2", OmitReason.ASSET_UNAVAILABLE)), run.settled?.submission?.omitted)
    }

    @Test
    fun cardsOnly_settleAtTheEnd_withoutScore() {
        val run = runOf(lessonOf(card("e1"), card("e2")))

        run.next()
        assertNull(run.settled)
        run.next()

        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(LessonScore(percent = null, passed = true), run.settled?.score)
        assertEquals(0, run.settled?.submission?.exerciseCount)
    }

    @Test
    fun skippedDuringSecondTry_staysWrong_notOmitted() {
        val run = runOf(lessonOf(listen("e1")))

        run.answer(listOf("b"))
        run.retry()
        run.skipForMissingFile()

        val submission = checkNotNull(run.settled).submission
        assertEquals(listOf(AttemptOutcome.WRONG), submission.results.map { it.outcome })
        assertEquals(emptyList<OmittedExercise>(), submission.omitted)
        assertEquals(LessonScore(0.0, passed = false), run.settled?.score)
    }

    @Test
    fun callsThatDoNotFit_doNothing() {
        val run = runOf(lessonOf(card("e1"), listen("e2"), choose("e3")))

        run.answer(listOf("a"))
        run.skipForMissingFile()
        assertEquals("a card has no answer and needs no file", "e1", run.askedId)
        run.next()
        run.next()
        assertEquals("not answered yet", "e2", run.askedId)
        run.answer(emptyList())
        assertNull(run.asking.feedback)
        run.answer(listOf("a"))
        run.answer(listOf("b"))
        run.skipForMissingFile()
        run.reopen(setOf("e2"))
        assertEquals(listOf("a"), run.asking.answer)
        run.next()
        run.answer(listOf("a"))

        assertEquals("one result per check", 2, run.settled?.submission?.results?.size)
    }

    @Test
    fun secondTapOnNext_keepsTheNextCard() {
        val run = runOf(lessonOf(card("e1"), card("e2"), choose("e3"), card("e4"), card("e5")))

        run.next("e1")
        run.next("e1")
        assertEquals("after a card", "e2", run.askedId)
        run.next("e2")
        run.answer("e3", listOf("a"))
        run.next("e3")
        run.next("e3")
        assertEquals("after an answer", "e4", run.askedId)
    }

    @Test
    fun secondTapOnSkip_keepsTheNextQuestion() {
        val run = runOf(lessonOf(listen("e1"), listen("e2"), choose("e3")))

        run.skipForMissingFile("e1")
        run.skipForMissingFile("e1")

        assertEquals("e2", run.askedId)
        assertEquals(LessonProgress(1, 2), run.state.value.progress)
        assertEquals(listOf("e1"), run.questionsMissingFiles().map { it.id })
    }

    @Test
    fun lateAnswer_isNotGivenToTheNextQuestion() {
        val run = runOf(lessonOf(listen("e1"), choose("e2")))

        run.skipForMissingFile("e1")
        run.answer("e1", listOf("b"))

        assertEquals("e2", run.askedId)
        assertNull(run.asking.feedback)
        assertFalse(run.state.value.hasStarted)
    }

    @Test
    fun hasStarted_afterTheFirstCardOrAnswer() {
        val cards = runOf(lessonOf(card("e1"), choose("e2")))
        assertFalse(cards.state.value.hasStarted)
        cards.next()
        assertTrue(cards.state.value.hasStarted)

        val wrong = runOf(lessonOf(choose("e1")))
        assertFalse(wrong.state.value.hasStarted)
        wrong.answer(listOf("b"))
        assertTrue(wrong.state.value.hasStarted)
    }

    @Test
    fun log_hasResults_butNoAnswers() {
        val logger = RecordingAppLogger()
        val run = runOf(lessonOf(listen("e1"), choose("e2"), trueFalse("e3", answer = true)), logger = logger)

        run.skipForMissingFile()
        run.answer(listOf("b"))
        run.retry()
        run.answerAndNext("c")
        run.answer(listOf("true"))

        assertEquals(
            listOf(
                "Question e1 dropped: asset_unavailable",
                "Question e2, try 1: WRONG_FIRST",
                "Question e2, try 2: WRONG_FINAL",
                "Question e3, try 1: CORRECT",
                "Lesson hsk1-u02-l03 settled: 1 of 2, passed=false",
            ),
            logger.entries.map { it.message },
        )
    }
}
