package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

sealed interface SentencePiece {
    data class Word(val syllables: List<ToneSyllable>) : SentencePiece

    /** Text without a word: punctuation, or characters whose word is missing. */
    data class Plain(val text: String) : SentencePiece
}

/**
 * A sentence with its punctuation. Breaks between two words, inside a word only when it is wider than the line; a mark
 * stays on the line of its character. Nothing says where a word in [SentencePiece.Plain] ends, so it breaks anywhere.
 *
 * [showContour] adds pitch lines to a size that has them; without [showPinyin] they do not show. A screen reader gets
 * the whole sentence as one Chinese text, without pinyin: find it in a test with `hasText("这是什么？")`.
 */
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
    val metrics = size.metrics(hanziScale)
    val spoken = spokenHanzi(pieces.joinToString("") { it.string })
    SyllableFlow(
        groups = groupPieces(pieces),
        wordLengths = pieces.flatMap { it.wordLengths },
        metrics = metrics.copy(
            contour = metrics.contour.takeIf { showContour },
            gap = Spacing.xs,
            bareGap = 0.dp,
            minWidth = if (size == ToneWordSize.Large) 0.dp else metrics.minWidth,
        ),
        showPinyin = showPinyin,
        color = color,
        modifier = modifier.clearAndSetSemantics { text = spoken },
    )
}

private val SentencePiece.string: String
    get() = when (this) {
        is SentencePiece.Word -> syllables.joinToString("") { it.hanzi }
        is SentencePiece.Plain -> text
    }

/** Syllables in each word of this piece. Every character outside a word counts as one. */
private val SentencePiece.wordLengths: List<Int>
    get() = when (this) {
        is SentencePiece.Word -> listOf(syllables.size)
        is SentencePiece.Plain -> text.symbols().filter { it.isCharacterOfAWord() }.map { 1 }
    }

/** Marks that open something, so they belong to the character after them. */
private const val OPENING_MARKS = "“‘《（「『【〈"

/**
 * The syllables of a sentence, each with the punctuation beside it, so no line starts with "。" or ends with "《".
 * Every letter, digit or character outside a word is a syllable without a reading.
 */
internal fun groupPieces(pieces: List<SentencePiece>): List<SyllableGroup> {
    val groups = mutableListOf<SyllableGroup>()
    var before = ""

    fun addSyllable(syllable: ToneSyllable) {
        groups += SyllableGroup(syllable, before = before)
        before = ""
    }

    fun attachToLast(mark: String) {
        val last = groups.removeAt(groups.lastIndex)
        groups += last.copy(after = last.after + mark)
    }

    fun addPlain(mark: String) {
        when {
            mark.isCharacterOfAWord() -> addSyllable(ToneSyllable(hanzi = mark, pinyin = "", tone = null))

            // A mark after one that still waits for its character waits too, which keeps their order.
            mark in OPENING_MARKS || before.isNotEmpty() || groups.isEmpty() -> before += mark

            else -> attachToLast(mark)
        }
    }

    pieces.forEach { piece ->
        when (piece) {
            is SentencePiece.Word -> piece.syllables.forEach(::addSyllable)
            is SentencePiece.Plain -> piece.text.symbols().forEach(::addPlain)
        }
    }
    when {
        before.isEmpty() -> Unit
        groups.isEmpty() -> groups += SyllableGroup(ToneSyllable(hanzi = before, pinyin = "", tone = null))
        else -> attachToLast(before)
    }
    return groups
}

/** The code points of this text, so a character of two [Char]s stays whole. */
private fun String.symbols(): List<String> = codePoints().toArray().map { String(Character.toChars(it)) }

/** 〇 is ideographic but not a letter. */
private fun String.isCharacterOfAWord(): Boolean = codePointAt(0).let {
    Character.isLetterOrDigit(it) || Character.isIdeographic(it)
}
