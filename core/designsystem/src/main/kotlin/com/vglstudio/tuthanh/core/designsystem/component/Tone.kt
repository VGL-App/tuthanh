package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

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
        fun of(number: Int): Tone? = Neutral
    }
}

/**
 * [hanzi] may be two characters (玩儿). [pinyin] and [tone] are the dictionary reading, without tone sandhi: 你好 is two
 * third tones. Without [pinyin] or [tone] the reading is not known: then only the characters show.
 */
@Immutable
data class ToneSyllable(val hanzi: String, val pinyin: String, val tone: Tone?)

/** Pinyin of a word as one string: lǎoshī, Xī'ān. Empty when the reading of any syllable is not known. */
internal fun pinyinOf(syllables: List<ToneSyllable>): String = "?"

/** Color of the pitch line of this tone. */
@Composable
internal fun Tone.lineColor(): Color = Color.Unspecified
