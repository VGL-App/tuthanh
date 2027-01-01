package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale

sealed interface SentencePiece {
    data class Word(val syllables: List<ToneSyllable>) : SentencePiece

    /** Text without a word: punctuation, or characters whose word is missing. */
    data class Plain(val text: String) : SentencePiece
}

@Composable
fun SentenceLine(
    pieces: List<SentencePiece>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    showContour: Boolean = size == ToneWordSize.Large,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
) {
    Box(modifier)
}

/** The syllables of a sentence, each with the punctuation beside it. */
internal fun groupPieces(pieces: List<SentencePiece>): List<SyllableGroup> =
    listOf(SyllableGroup(ToneSyllable(hanzi = "?", pinyin = "", tone = null)))
