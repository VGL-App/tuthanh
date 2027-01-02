package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.designsystem.component.Tone
import org.junit.Assert.assertEquals
import org.junit.Test

class LessonSyllablesTest {
    private fun split(pinyin: String) = syllablesOf(pinyin).joinToString("|")

    @Test
    fun pinyin_isCutBeforeEachSyllable() {
        val words = listOf(
            "rén", "dōng|xi", "lǎo|shī", "xué|sheng", "Zhōng|guó", "shén|me", "kě|néng", "èr|shí", "nǚ|rén", "lǜ|sè",
            "xiàn|zài", "fàn|guǎn", "fāng|biàn", "wánr", "diàn|yǐng|yuàn", "duì|bu|qǐ",
        )
        words.forEach { assertEquals(it, split(it.replace("|", ""))) }
    }

    @Test
    fun apostrophe_startsASyllable() {
        assertEquals("Xī|ān", split("Xī'ān"))
        assertEquals("nǚ|ér", split("nǚ’ér"))
    }

    @Test
    fun decomposedMarks_areTheSame() {
        assertEquals("dōng|xi", split("do\u0304ngxi"))
    }

    @Test
    fun anythingElse_isNotCut() {
        listOf("", "nǐ hǎo", "东西", "ng", "dōngxi?", "'").forEach { assertEquals("", split(it)) }
    }

    @Test
    fun tones_areThoseOfTheServer() {
        // Not what the pinyin says: the app never reads a tone from it.
        val syllables = item(1, LessonStatus.Done, pinyin = "dōngxi", tones = listOf(4, 2)).coloredPinyin()

        assertEquals(listOf("dōng", "xi"), syllables.map { it.pinyin })
        assertEquals(listOf(Tone.Fourth, Tone.Second), syllables.map { it.tone })
    }

    @Test
    fun withoutOneToneForEachSyllable_thePinyinHasNoColor() {
        listOf(emptyList(), listOf(1), listOf(1, 5, 5), listOf(1, 6), listOf(0, 1)).forEach { tones ->
            assertEquals("$tones", 0, item(1, LessonStatus.Done, tones = tones).coloredPinyin().size)
        }
    }

    @Test
    fun unknownTone_hidesAllTones() {
        assertEquals(emptyList<Tone>(), item(1, LessonStatus.Done, tones = listOf(1, 6)).knownTones)
        assertEquals(listOf(Tone.First, Tone.Neutral), item(1, LessonStatus.Done).knownTones)
    }
}
