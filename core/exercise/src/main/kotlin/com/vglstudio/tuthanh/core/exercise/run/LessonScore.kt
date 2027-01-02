package com.vglstudio.tuthanh.core.exercise.run

data class LessonScore(val percent: Double?, val passed: Boolean)

internal fun lessonScore(correct: Int, counted: Int, passScore: Double): LessonScore = LessonScore(0.0, false)

fun shownPercent(percent: Double): Int = 0
