package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.OmitReason.INVALID_CONTENT
import com.vglstudio.tuthanh.core.api.OmitReason.UNSUPPORTED_TYPE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The table of spec lesson, KB-11. */
class NoScoreTest {
    @Test
    fun missingFile_comesFirst() {
        val lesson = lessonOf(
            listen("e1"),
            skipped = listOf(skipped("e2", UNSUPPORTED_TYPE), skipped("e3", INVALID_CONTENT)),
        )
        val run = runOf(lesson)
        assertNull(lesson.noScoreAtOpening())

        run.skipForMissingFile()

        assertNoScore(NoScoreReason.MISSING_FILES, run)
    }

    @Test
    fun unknownType_comesBeforeBrokenContent() {
        val skipped = listOf(skipped("e2", INVALID_CONTENT), skipped("e3", UNSUPPORTED_TYPE))

        assertNoScore(NoScoreReason.UPDATE_NEEDED, runOf(lessonOf(skipped = skipped)))
    }

    @Test
    fun onlyBrokenContent_orNothingAtAll() {
        val broken = listOf(skipped("e2", INVALID_CONTENT))

        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lessonOf(skipped = broken)))
        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lessonOf()))
    }

    @Test
    fun knownAtOpening_showsAtOnce_evenWithCardsLeft() {
        val lesson = lessonOf(card("e1"), skipped = listOf(skipped("e2", UNSUPPORTED_TYPE)))

        assertEquals(NoScoreReason.UPDATE_NEEDED, lesson.noScoreAtOpening())
        assertNoScore(NoScoreReason.UPDATE_NEEDED, runOf(lesson))
    }

    @Test
    fun droppedLater_showsAtTheEnd() {
        val run = runOf(lessonOf(listen("e1"), card("e2")))

        run.skipForMissingFile()
        assertEquals("the card comes first", "e2", run.askedId)
        run.next()

        assertNoScore(NoScoreReason.MISSING_FILES, run)
    }

    @Test
    fun questionWithoutId_stillCounts() {
        val lesson = lessonOf(card("e1"), skipped = listOf(skipped(id = null, reason = INVALID_CONTENT)))

        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lesson))
    }

    @Test
    fun droppedCard_doesNotChangeTheReason() {
        val skipped = listOf(
            skipped("e1", UNSUPPORTED_TYPE, scored = false),
            skipped("e2", INVALID_CONTENT),
        )

        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lessonOf(skipped = skipped)))
    }

    @Test
    fun noScoredQuestionEver_looksAtWhatIsLeft() {
        val dropped = listOf(skipped("e2", UNSUPPORTED_TYPE, scored = false))

        assertNoScore(NoScoreReason.UPDATE_NEEDED, runOf(lessonOf(skipped = dropped)))
        val withCard = lessonOf(card("e1"), skipped = dropped)
        assertNull(withCard.noScoreAtOpening())
        assertEquals("e1", runOf(withCard).askedId)
    }

    private fun assertNoScore(reason: NoScoreReason, run: LessonRun) {
        assertEquals(LessonStage.NoScore(reason), run.state.value.stage)
        assertNull("nothing to send", run.settled)
    }
}
