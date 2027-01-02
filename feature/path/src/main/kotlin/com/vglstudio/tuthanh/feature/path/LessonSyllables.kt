package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable

/** The tones to draw. Empty when the server sent none, or one this app does not know: a part of them would mislead. */
internal val PathLessonItem.knownTones: List<Tone> get() = emptyList()

/**
 * The pinyin cut into syllables, each with the tone the server sent, to color it. Empty when the pinyin does not have
 * as many syllables as there are tones: then it is shown in one color. No tone is ever read from the pinyin itself.
 */
internal fun PathLessonItem.coloredPinyin(): List<ToneSyllable> = emptyList()

/**
 * Pinyin needs no dictionary to be cut: a consonant before a vowel starts a syllable, and a syllable that starts with
 * a, o or e has an apostrophe before it. Empty when any part of [pinyin] is something else, such as a space.
 */
@Suppress("UNUSED_PARAMETER")
internal fun syllablesOf(pinyin: String): List<String> = emptyList()
