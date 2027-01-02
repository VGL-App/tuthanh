package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import kotlin.random.Random

/** What the learner picks from, as sent in `answer` (contract, section 3). Empty for a card. */
internal val Exercise.optionIds: List<String>
    get() = when (this) {
        is IntroExercise -> emptyList()
        is ChooseMeaningExercise -> options.map { it.id }
        is TrueFalseExercise -> listOf("true", "false")
    }

internal fun Exercise.isRight(answer: List<String>): Boolean = when (this) {
    is IntroExercise -> false
    is ChooseMeaningExercise -> answer == listOf(answerId)
    is TrueFalseExercise -> answer == listOf(this.answer.toString())
}

/** With two options a second try would give the answer away (spec lesson, KB-4). */
internal val Exercise.hasSecondTry: Boolean get() = optionIds.size > 2

/** Every file the question shows or plays, also those heard only once it is over. */
internal fun Exercise.files(words: Map<String, Word>): List<AssetPath> = when (this) {
    is IntroExercise -> blocks.flatMap { block ->
        when (block) {
            is IntroBlock.WordCard -> listOfNotNull(block.word.audio, block.image)
            is IntroBlock.SentenceCard -> listOf(block.audio)
        }
    }

    is ChooseMeaningExercise -> when (val prompt = prompt) {
        is MeaningPrompt.Hanzi -> listOf(prompt.audio)
        is MeaningPrompt.Listen -> listOf(prompt.audio)
        is MeaningPrompt.Text -> wordIds.mapNotNull { words[it]?.audio }
    }

    is TrueFalseExercise -> listOfNotNull(context?.audio)
}

/** Files without which the question cannot be answered. A card, or a question with its text in view, needs none. */
internal val Exercise.requiredFiles: List<AssetPath>
    get() = listOfNotNull(openingSound)

/** What has to be heard to answer. It plays by itself once, when the question opens (spec lesson, KB-2). */
internal val Exercise.openingSound: AssetPath?
    get() = when (this) {
        is IntroExercise -> null
        is ChooseMeaningExercise -> (prompt as? MeaningPrompt.Listen)?.audio
        is TrueFalseExercise -> context?.takeIf { it.lines.isEmpty() }?.audio
    }

/** A random order in which every item has moved (Sattolo's algorithm), so a second try never looks the same. */
internal fun List<String>.reordered(random: Random): List<String> {
    val items = toMutableList()
    for (last in items.lastIndex downTo 1) {
        val other = random.nextInt(last)
        items[last] = items[other].also { items[other] = items[last] }
    }
    return items
}
