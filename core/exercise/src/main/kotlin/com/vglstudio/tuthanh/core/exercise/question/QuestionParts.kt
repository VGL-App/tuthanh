package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable

@Composable
internal fun QuestionTitle(text: String, modifier: Modifier = Modifier) = Unit

@Composable
internal fun AnswerOptions(
    question: Question<*>,
    modifier: Modifier = Modifier,
    option: @Composable (optionId: String) -> Unit,
) = Unit

internal val Word.toneSyllables: List<ToneSyllable> get() = emptyList()
