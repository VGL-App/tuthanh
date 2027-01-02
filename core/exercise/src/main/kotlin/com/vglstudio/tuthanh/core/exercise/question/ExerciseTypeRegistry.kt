package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Stable
import com.vglstudio.tuthanh.core.api.Exercise
import javax.inject.Inject

/** Every type of question this app version can show. */
@Stable
class ExerciseTypeRegistry @Inject constructor(
    @Suppress("unused") private val types: Set<@JvmSuppressWildcards ExerciseType<*>>,
) {
    /** What to ask `LessonRepository.loadLesson` for. Any other question then comes back as skipped. */
    val supportedTypes: Set<String> = emptySet()

    internal fun of(exercise: Exercise): ExerciseType<Exercise> = error("No look for ${exercise.type} yet")
}
