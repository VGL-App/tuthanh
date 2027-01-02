package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject

/** Choose what a word means, or the word for a meaning (spec lesson, KB-13). */
internal class ChooseMeaning @Inject constructor() : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    override val centeredPart = 1

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) {
        when (val prompt = question.exercise.prompt) {
            is MeaningPrompt.Hanzi -> {
                PromptTitle(
                    question = question,
                    hanzi = prompt.hanzi,
                    ofWord = R.string.exercise_choose_meaning_title,
                    ofSentence = R.string.exercise_choose_meaning_sentence_title,
                )
                HanziPrompt(question, prompt.hanzi, prompt.audio)
            }

            is MeaningPrompt.Listen -> {
                PromptTitle(
                    question = question,
                    hanzi = prompt.hanzi,
                    ofWord = R.string.exercise_choose_meaning_listen_title,
                    ofSentence = R.string.exercise_choose_meaning_listen_sentence_title,
                )
                // Until then the characters are nowhere on screen, so a screen reader cannot find them either.
                if (question.isOver) {
                    HanziPrompt(question, prompt.hanzi, prompt.audio)
                } else {
                    ListenPrompt(question.audio, prompt.audio)
                }
            }

            is MeaningPrompt.Text -> {
                QuestionTitle(stringResource(R.string.exercise_choose_hanzi_title))
                MeaningInWords(question, prompt.text)
            }
        }
        AnswerOptions(question) { optionId ->
            when (val label = question.exercise.labelOf(optionId)) {
                is OptionLabel.Meaning -> Text(withChinese(label.text))
                is OptionLabel.Hanzi -> HanziOption(label, question.showPinyin)
            }
        }
    }

    @Composable
    override fun rightAnswer(exercise: ChooseMeaningExercise): String =
        when (val label = exercise.labelOf(exercise.answerId)) {
            is OptionLabel.Meaning -> label.text
            is OptionLabel.Hanzi -> label.hanzi
        }

    override fun whyWrong(exercise: ChooseMeaningExercise, answer: List<String>): String? =
        exercise.options.firstOrNull { it.id in answer }?.whyWrong
}

@Module
@InstallIn(SingletonComponent::class)
internal interface ChooseMeaningModule {
    @Binds
    @IntoSet
    fun chooseMeaning(type: ChooseMeaning): ExerciseType<*>
}

private fun ChooseMeaningExercise.labelOf(optionId: String): OptionLabel = options.first { it.id == optionId }.label

@Composable
private fun PromptTitle(question: Question<*>, hanzi: String, @StringRes ofWord: Int, @StringRes ofSentence: Int) {
    QuestionTitle(stringResource(if (question.piecesOf(hanzi).hasSeveralWords()) ofSentence else ofWord))
}

/** A word as large as the screen allows. Anything longer is a sentence, small enough to leave the options in sight. */
@Composable
private fun HanziPrompt(question: Question<*>, hanzi: String, audio: AssetPath) {
    val pieces = question.piecesOf(hanzi)
    val word = pieces.asOneWord()
    val sound = Sound(audio)
    SoundsWithNotice(question.audio, listOf(sound)) {
        if (word != null) {
            ToneWordHeadline(
                syllables = word,
                showPinyin = question.showPinyin,
                feedbackOpen = question.feedback != null,
                wordLengths = pieces.map { (it as? SentencePiece.Word)?.syllables?.size ?: 1 },
                trailing = { SoundButton(question.audio, sound) },
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SentenceLine(
                    pieces = pieces,
                    modifier = Modifier.weight(1f),
                    size = ToneWordSize.Medium,
                    showPinyin = question.showPinyin,
                )
                SoundButton(question.audio, sound)
            }
        }
    }
}

/** What the words sound like would tell which one is right, so they can only be heard once the question is over. */
@Composable
private fun MeaningInWords(question: Question<*>, text: String) {
    val heard = question.exercise.wordIds.distinct()
        .mapNotNull { id -> question.words[id]?.let { word -> word.audio?.let { word.hanzi to Sound(it) } } }
        .takeIf { question.isOver }
        .orEmpty()
    SoundsWithNotice(question.audio, heard.map { (_, sound) -> sound }) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = withChinese(text),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                heard.forEach { (hanzi, sound) ->
                    val name = if (heard.size > 1) "${sound.defaultName} $hanzi" else sound.defaultName
                    SoundButton(question.audio, sound, name = name)
                }
            }
        }
    }
}

@Composable
private fun HanziOption(label: OptionLabel.Hanzi, showPinyin: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        HanziText(label.hanzi)
        if (showPinyin) {
            Text(
                text = label.pinyin,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AppTheme.textStyles.pinyinSmall,
            )
        }
    }
}

private fun Question<*>.piecesOf(hanzi: String) = piecesOf(hanzi, exercise.wordIds.mapNotNull { words[it] })

/** [hanzi] cut into the [words] the question asks about, which know their reading, and what is between them. */
internal fun piecesOf(hanzi: String, words: List<Word>): List<SentencePiece> {
    val longestFirst = words.filter { it.hanzi.isNotEmpty() }.sortedByDescending { it.hanzi.length }
    val pieces = mutableListOf<SentencePiece>()
    var start = 0
    while (start < hanzi.length) {
        val word = longestFirst.firstOrNull { hanzi.startsWith(it.hanzi, start) }
        val end = if (word != null) start + word.hanzi.length else hanzi.offsetByCodePoints(start, 1)
        pieces += word?.let { SentencePiece.Word(it.toneSyllables) } ?: SentencePiece.Plain(hanzi.substring(start, end))
        start = end
    }
    return pieces
}

/**
 * Counts what is in the prompt, since the question may also name words that are not. Characters without their word count
 * beside one that has it. Without any, nothing tells how many words there are.
 */
private fun List<SentencePiece>.hasSeveralWords() =
    any { it is SentencePiece.Word } && count { it is SentencePiece.Word || it.isPlainHanzi } > 1

private val SentencePiece.isPlainHanzi
    get() = this is SentencePiece.Plain && Character.isIdeographic(text.codePointAt(0))

/** Null when there is punctuation, or more characters than fit on one line in the size for a word. */
private fun List<SentencePiece>.asOneWord(): List<ToneSyllable>? = flatMap { piece ->
    when (piece) {
        is SentencePiece.Word -> piece.syllables

        is SentencePiece.Plain -> {
            if (!piece.isPlainHanzi) return null
            listOf(ToneSyllable(hanzi = piece.text, pinyin = "", tone = null))
        }
    }
}.takeIf { it.size <= LONGEST_WORD }

private const val LONGEST_WORD = 4
