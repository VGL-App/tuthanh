package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Stable
import com.vglstudio.tuthanh.core.api.Exercise
import javax.inject.Inject

/** Every type of question this app version can show. */
@Stable
class ExerciseTypeRegistry @Inject constructor(types: Set<@JvmSuppressWildcards ExerciseType<*>>) {
    private val byType = types.associateBy { it.type }

    /** What to ask `LessonRepository.loadLesson` for. Any other question then comes back as skipped. */
    val supportedTypes: Set<String> = byType.keys

    init {
        require(byType.size == types.size) { "Two looks for one type of question: ${types.map { it.type }}" }
    }

    /** [exercise] comes from a lesson loaded with [supportedTypes], so its type is always here. */
    @Suppress("UNCHECKED_CAST") // ExerciseType.type promises the class of its questions.
    internal fun of(exercise: Exercise): ExerciseType<Exercise> =
        byType.getValue(exercise.type) as ExerciseType<Exercise>
}
