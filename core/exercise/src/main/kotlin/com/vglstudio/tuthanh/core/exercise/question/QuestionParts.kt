package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** What to do in this question. Chinese in [text] is drawn and read as Chinese. */
@Composable
internal fun QuestionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = withChinese(text),
        modifier = modifier.padding(top = Spacing.xs).semantics { heading() },
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleMedium,
    )
}

/** The options of a question with one answer. They take no taps while feedback shows. */
@Composable
internal fun AnswerOptions(
    question: Question<*>,
    modifier: Modifier = Modifier,
    option: @Composable (optionId: String) -> Unit,
) {
    Column(modifier = modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        question.optionIds.forEach { optionId ->
            key(optionId) {
                AnswerOption(
                    state = question.stateOf(optionId),
                    onClick = { question.onChoose(listOf(optionId)) },
                    enabled = question.feedback == null,
                ) {
                    option(optionId)
                }
            }
        }
    }
}

internal val Word.toneSyllables: List<ToneSyllable>
    get() = syllables.map { ToneSyllable(hanzi = it.hanzi, pinyin = it.pinyin, tone = Tone.of(it.tone)) }
