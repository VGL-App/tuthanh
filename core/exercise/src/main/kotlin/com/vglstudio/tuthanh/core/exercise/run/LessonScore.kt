package com.vglstudio.tuthanh.core.exercise.run

import kotlin.math.floor

/** [percent] is exact, for comparing. It is null for a lesson that never had a scored question: done is passed. */
data class LessonScore(val percent: Double?, val passed: Boolean)

/** Contract, section 5. Multiplying first keeps whole percents exact: 4 of 5 is 80.0, never 79.99. */
internal fun lessonScore(correct: Int, counted: Int, passScore: Double): LessonScore {
    if (counted == 0) return LessonScore(percent = null, passed = true)
    val percent = correct * 100.0 / counted
    return LessonScore(percent, passed = percent >= passScore)
}

/** The number to show for a score of the app or of the server: rounded down, so 79.9 never reads as 80. */
fun shownPercent(percent: Double): Int = floor(percent).toInt()
