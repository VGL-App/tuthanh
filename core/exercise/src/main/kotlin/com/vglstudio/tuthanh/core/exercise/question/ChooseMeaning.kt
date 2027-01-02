package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import javax.inject.Inject

/** Choose what a word means, or the word for a meaning (spec lesson, KB-13). */
internal class ChooseMeaning @Inject constructor() : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) = Unit
}

/** [hanzi] cut into the [words] the question asks about, which know their reading, and what is between them. */
@Suppress("UNUSED_PARAMETER")
internal fun piecesOf(hanzi: String, words: List<Word>): List<SentencePiece> = emptyList()
