package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.assets.AssetPath

/** Values of `type` in the contract, section 3. The caller of [LessonRepository.loadLesson] gives those it can show. */
object ExerciseTypes {
    const val INTRO = "intro"
    const val CHOOSE_MEANING = "choose_meaning"
    const val TRUE_FALSE = "true_false"

    private val unscored = setOf(INTRO, "read_aloud", "speak_hidden", "dialogue")

    /** Cards and speaking questions never count for the score; every other type does, known or not. */
    fun isScored(type: String?): Boolean = type !in unscored
}

sealed interface Exercise {
    val id: String
    val type: String

    /** The words asked about. Each is in [Lesson.words] and has audio. */
    val wordIds: List<String>
    val explanation: String?

    val isScored: Boolean get() = ExerciseTypes.isScored(type)
}

data class IntroExercise(
    override val id: String,
    override val wordIds: List<String>,
    override val explanation: String?,
    val blocks: List<IntroBlock>,
) : Exercise {
    override val type: String get() = ExerciseTypes.INTRO
}

sealed interface IntroBlock {
    data class WordCard(val word: Word, val image: AssetPath?) : IntroBlock

    data class SentenceCard(val tokens: List<SentenceToken>, val meaning: String, val audio: AssetPath) : IntroBlock
}

/** [wordId] is null for punctuation, and for a word that [Lesson.words] does not have. */
data class SentenceToken(val text: String, val wordId: String?)

data class ChooseMeaningExercise(
    override val id: String,
    override val wordIds: List<String>,
    override val explanation: String?,
    val prompt: MeaningPrompt,
    val options: List<MeaningOption>,
    /** Id of the one right option. */
    val answerId: String,
) : Exercise {
    override val type: String get() = ExerciseTypes.CHOOSE_MEANING
}

/** One case per `promptMode`. */
sealed interface MeaningPrompt {
    data class Hanzi(val hanzi: String, val audio: AssetPath) : MeaningPrompt

    /** [hanzi] stays hidden until the question is over. */
    data class Listen(val audio: AssetPath, val hanzi: String) : MeaningPrompt

    /** Options are [OptionLabel.Hanzi]. Audio comes from the asked words, once the question is over. */
    data class Text(val text: String) : MeaningPrompt
}

data class MeaningOption(val id: String, val label: OptionLabel, val whyWrong: String?)

sealed interface OptionLabel {
    data class Meaning(val text: String) : OptionLabel

    data class Hanzi(val hanzi: String, val pinyin: String) : OptionLabel
}

data class TrueFalseExercise(
    override val id: String,
    override val wordIds: List<String>,
    override val explanation: String?,
    val context: TrueFalseContext?,
    val statement: Statement,
    val answer: Boolean,
) : Exercise {
    override val type: String get() = ExerciseTypes.TRUE_FALSE
}

data class TrueFalseContext(val audio: AssetPath?, val lines: List<DialogueLine>)

/** [meaning] stays hidden until the question is over. */
data class DialogueLine(val speaker: String?, val tokens: List<SentenceToken>, val meaning: String?)

sealed interface Statement {
    data class Vietnamese(val text: String) : Statement

    data class Chinese(val tokens: List<SentenceToken>) : Statement
}
