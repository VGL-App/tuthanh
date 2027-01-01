package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import java.text.Normalizer

/** The four tones of Mandarin and the neutral one. */
enum class Tone {
    First,
    Second,
    Third,
    Fourth,
    Neutral,
    ;

    companion object {
        /**
         * The tone of [number], 1 to 5 as in the lesson contract. Null for any other number: it must not pass for a
         * neutral tone.
         */
        fun of(number: Int): Tone? = entries.getOrNull(number - 1)
    }
}

/**
 * [hanzi] may be two characters (玩儿). [pinyin] and [tone] are the dictionary reading, without tone sandhi: 你好 is two
 * third tones. Without [pinyin] or [tone] the reading is not known: then only the characters show.
 */
@Immutable
data class ToneSyllable(val hanzi: String, val pinyin: String, val tone: Tone?)

/** The tone to show, or null when the reading of the syllable is not known. */
internal val ToneSyllable.knownTone: Tone?
    get() = tone.takeIf { pinyin.isNotBlank() }

/** Pinyin of a word as one string: lǎoshī, Xī'ān. Empty when the reading of any syllable is not known. */
internal fun pinyinOf(syllables: List<ToneSyllable>): String = if (syllables.all { it.knownTone != null }) {
    syllables.indices.joinToString("") { pinyinPart(syllables, it) }
} else {
    ""
}

/** Pinyin of one syllable inside its word, with the apostrophe that separates it from the syllable before. */
internal fun pinyinPart(syllables: List<ToneSyllable>, index: Int): String {
    val pinyin = syllables[index].pinyin
    return if (index > 0 && pinyin.startsWithOpenVowel()) "'$pinyin" else pinyin
}

/** True for a, o and e, with or without a tone mark. */
private fun String.startsWithOpenVowel(): Boolean =
    Normalizer.normalize(take(1), Normalizer.Form.NFD).take(1).lowercase() in setOf("a", "o", "e")

/** Color of pinyin in this tone, on a page or on the focus color. */
@Composable
@ReadOnlyComposable
internal fun Tone.textColor(onFocus: Boolean): Color {
    val colors = AppTheme.colors
    return when (this) {
        Tone.First -> if (onFocus) colors.tone1OnFocus else colors.tone1
        Tone.Second -> if (onFocus) colors.tone2OnFocus else colors.tone2
        Tone.Third -> if (onFocus) colors.tone3OnFocus else colors.tone3
        Tone.Fourth -> if (onFocus) colors.tone4OnFocus else colors.tone4
        Tone.Neutral -> if (onFocus) colors.tone5OnFocus else colors.tone5
    }
}

/** Color of the pitch line of this tone. */
@Composable
@ReadOnlyComposable
internal fun Tone.lineColor(): Color {
    val colors = AppTheme.colors
    return when (this) {
        Tone.First -> colors.tone1Line
        Tone.Second -> colors.tone2Line
        Tone.Third -> colors.tone3Line
        Tone.Fourth -> colors.tone4Line
        Tone.Neutral -> colors.tone5Line
    }
}
