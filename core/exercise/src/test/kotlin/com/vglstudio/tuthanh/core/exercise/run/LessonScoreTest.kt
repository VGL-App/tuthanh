package com.vglstudio.tuthanh.core.exercise.run

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonScoreTest {
    @Test
    fun exactlyTheThreshold_passes() {
        for (fifths in 1..40) {
            val score = lessonScore(correct = 4 * fifths, counted = 5 * fifths, passScore = 80.0)
            assertEquals(LessonScore(80.0, passed = true), score)
        }
    }

    @Test
    fun justBelow_failsAndIsNotShownAsThreshold() {
        val score = lessonScore(correct = 799, counted = 1000, passScore = 80.0)

        assertEquals(79.9, checkNotNull(score.percent), 1e-9)
        assertFalse(score.passed)
        assertEquals(79, shownPercent(79.9))
    }

    @Test
    fun shownPercent_isRoundedDown() {
        assertEquals(92, shownPercent(checkNotNull(lessonScore(12, 13, 80.0).percent)))
        for (counted in 1..200) {
            for (correct in 0..counted) {
                val score = lessonScore(correct, counted, passScore = 80.0)
                val shown = shownPercent(checkNotNull(score.percent))
                assertEquals("$correct of $counted", correct * 100 / counted, shown)
                assertEquals("$correct of $counted", score.passed, shown >= 80)
            }
        }
    }

    @Test
    fun threshold_isTheOneOfTheLesson() {
        assertTrue(lessonScore(1, 2, passScore = 50.0).passed)
        assertFalse(lessonScore(1, 2, passScore = 50.5).passed)
    }

    @Test
    fun nothingCounted_passesWithoutScore() {
        assertEquals(LessonScore(percent = null, passed = true), lessonScore(0, 0, passScore = 80.0))
    }
}
