package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.time.Clock
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LessonRun(
    private val lesson: Lesson,
    private val logger: AppLogger,
    private val clock: Clock = Clock.systemUTC(),
    private val random: Random = Random.Default,
    private val newId: () -> String = { "" },
) {
    /** Always on the first question. */
    val state: StateFlow<LessonRunState> = MutableStateFlow(
        LessonRunState(
            stage = lesson.exercises.firstOrNull()?.let { LessonStage.Asking(it, tryNumber = 1, it.optionIds) }
                ?: LessonStage.Finished,
            progress = LessonProgress(0, 0),
            hasStarted = false,
            settled = null,
        ),
    )

    fun answer(exerciseId: String, answer: List<String>) = Unit

    fun retry() = Unit

    fun next(exerciseId: String) = Unit

    fun skipForMissingFile(exerciseId: String) = Unit

    fun questionsMissingFiles(): List<Exercise> = emptyList()

    fun reopen(exerciseIds: Set<String>) = Unit
}
