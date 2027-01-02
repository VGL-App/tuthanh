package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import java.text.Normalizer

/** The tones to draw. Empty when the server sent none, or one this app does not know: a part of them would mislead. */
internal val PathLessonItem.knownTones: List<Tone>
    get() = tones.mapNotNull(Tone::of).takeIf { it.size == tones.size }.orEmpty()

/**
 * The pinyin cut into syllables, each with the tone the server sent, to color it. Empty when the pinyin does not have
 * as many syllables as there are tones: then it is shown in one color. No tone is ever read from the pinyin itself.
 */
internal fun PathLessonItem.coloredPinyin(): List<ToneSyllable> {
    val tones = knownTones
    val syllables = syllablesOf(pinyin)
    if (tones.isEmpty() || syllables.size != tones.size) return emptyList()
    return syllables.zip(tones) { syllable, tone -> ToneSyllable(hanzi = "", pinyin = syllable, tone = tone) }
}

/**
 * Pinyin needs no dictionary to be cut: a consonant before a vowel starts a syllable, and a syllable that starts with
 * a, o or e has an apostrophe before it. Empty when any part of [pinyin] is something else, such as a space.
 */
internal fun syllablesOf(pinyin: String): List<String> {
    val parts = Normalizer.normalize(pinyin, Normalizer.Form.NFC).split('\'', '’')
    return parts.flatMap { part ->
        val plain = part.map { Normalizer.normalize(it.toString(), Normalizer.Form.NFD).first() }.joinToString("")
        val ranges = Syllable.findAll(plain).map { it.range }.toList()
        if (part.isEmpty() || ranges.sumOf { it.count() } != part.length) return emptyList()
        ranges.map(part::substring)
    }
}

/** The r at the end is that of 儿, as in wánr. */
private val Syllable =
    Regex("(?:zh|ch|sh|[bpmfdtnlgkhjqxrzcsyw])?[aeiou]+(?:ng|n)?r?(?![aeiou])", RegexOption.IGNORE_CASE)
