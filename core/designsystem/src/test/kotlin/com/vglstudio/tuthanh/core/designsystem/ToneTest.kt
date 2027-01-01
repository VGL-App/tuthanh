package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vglstudio.tuthanh.core.designsystem.component.HeadlineLayout
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.SyllableGroup
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.component.chooseHeadline
import com.vglstudio.tuthanh.core.designsystem.component.groupPieces
import com.vglstudio.tuthanh.core.designsystem.component.pinyinOf
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi
import org.junit.Assert.assertEquals
import org.junit.Test

class ToneTest {
    @Test
    fun toneOf_mapsContractNumbers() {
        assertEquals(
            listOf(Tone.First, Tone.Second, Tone.Third, Tone.Fourth, Tone.Neutral),
            (1..5).map { Tone.of(it) },
        )
        listOf(0, 6, -1).forEach { assertEquals("tone $it", null, Tone.of(it)) }
    }

    @Test
    fun pinyinOf_joinsSyllables() {
        val laoshi = listOf(ToneSyllable("老", "lǎo", Tone.Third), ToneSyllable("师", "shī", Tone.First))
        val xian = listOf(ToneSyllable("西", "Xī", Tone.First), ToneSyllable("安", "ān", Tone.First))
        val tiananmen = listOf(
            ToneSyllable("天", "Tiān", Tone.First),
            ToneSyllable("安", "ān", Tone.First),
            ToneSyllable("门", "mén", Tone.Second),
        )
        val nver = listOf(ToneSyllable("女", "nǚ", Tone.Third), ToneSyllable("儿", "ér", Tone.Second))

        assertEquals("lǎoshī", pinyinOf(laoshi))
        assertEquals("Xī'ān", pinyinOf(xian))
        assertEquals("Tiān'ānmén", pinyinOf(tiananmen))
        assertEquals("nǚ'ér", pinyinOf(nver))
        assertEquals("dōngxi", pinyinOf(Dongxi))
    }

    @Test
    fun pinyinOf_isEmpty_whenOneReadingIsMissing() {
        assertEquals("", pinyinOf(listOf(Dongxi[0], ToneSyllable("西", "", Tone.Neutral))))
        assertEquals("", pinyinOf(listOf(Dongxi[0], ToneSyllable("西", " ", Tone.Neutral))))
        assertEquals("", pinyinOf(listOf(Dongxi[0], ToneSyllable("西", "xi", null))))
    }

    @Test
    fun scaledHanzi_isLimited() {
        val style = TextStyle(fontSize = 56.sp, lineHeight = 64.sp)
        listOf(1.3f to 1.3f, 2f to 1.3f, 1f to 1f, 0.5f to 1f).forEach { (scale, used) ->
            val scaled = style.scaledHanzi(scale)
            assertEquals("font size at $scale", 56f * used, scaled.fontSize.value, 0.01f)
            assertEquals("line height at $scale", 64f * used, scaled.lineHeight.value, 0.01f)
        }
    }

    @Test
    fun chooseHeadline_start() {
        fun start(height: Dp, feedbackOpen: Boolean) = chooseHeadline(
            windowHeight = height,
            feedbackOpen = feedbackOpen,
            available = 1000,
            sideWidth = 0,
            wordWidth = { 1 },
        )
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Display), start(700.dp, feedbackOpen = false))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.DisplayCompact), start(699.dp, feedbackOpen = false))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Large), start(699.dp, feedbackOpen = true))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Display), start(700.dp, feedbackOpen = true))
    }

    @Test
    fun chooseHeadline_width() {
        val widths = mapOf(
            ToneWordSize.Display to 300,
            ToneWordSize.DisplayCompact to 200,
            ToneWordSize.Large to 100,
        )

        fun choose(available: Int, sideWidth: Int) = chooseHeadline(
            windowHeight = 800.dp,
            feedbackOpen = false,
            available = available,
            sideWidth = sideWidth,
            wordWidth = widths::getValue,
        )
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Display), choose(available = 350, sideWidth = 50))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.DisplayCompact), choose(available = 349, sideWidth = 50))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.DisplayCompact), choose(available = 250, sideWidth = 50))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Large), choose(available = 249, sideWidth = 50))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Large), choose(available = 150, sideWidth = 50))
        assertEquals(HeadlineLayout.Below, choose(available = 149, sideWidth = 50))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Display), choose(available = 300, sideWidth = 0))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Large), choose(available = 100, sideWidth = 0))
        assertEquals(HeadlineLayout.Below, choose(available = 99, sideWidth = 0))
    }

    @Test
    fun groupPieces_attachesPunctuation() {
        val (ni, hao) = Nihao
        assertEquals(
            listOf(SyllableGroup(ni, before = "《"), SyllableGroup(hao, after = "》。")),
            groupPieces(listOf(SentencePiece.Plain("《"), SentencePiece.Word(Nihao), SentencePiece.Plain("》。"))),
        )
        assertEquals(
            listOf(SyllableGroup(ni), SyllableGroup(hao, after = "？！")),
            groupPieces(listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("？"), SentencePiece.Plain("！"))),
        )
        // An opening mark that follows a word waits for the next one.
        assertEquals(
            listOf(SyllableGroup(ni), SyllableGroup(hao, after = "，"), SyllableGroup(ni, before = "“")),
            groupPieces(
                listOf(
                    SentencePiece.Word(Nihao),
                    SentencePiece.Plain("，“"),
                    SentencePiece.Word(listOf(ni)),
                ),
            ),
        )
        listOf("……", "。", "《》", "“《", "》“").forEach { text ->
            val groups = groupPieces(listOf(SentencePiece.Plain(text)))
            assertEquals("punctuation alone", listOf(SyllableGroup(plain(text))), groups)
        }
        assertEquals(
            "marks keep their order",
            "你好《》",
            groupPieces(listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("《》")))
                .joinToString("") { it.before + it.syllable.hanzi + it.after },
        )
        assertEquals(emptyList<SyllableGroup>(), groupPieces(emptyList()))
    }

    @Test
    fun groupPieces_givesPlainCharactersTheirOwnCell() {
        val (ni, hao) = Nihao
        assertEquals(
            listOf(SyllableGroup(ni), SyllableGroup(hao), SyllableGroup(plain("吗"), after = "？")),
            groupPieces(listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("吗"), SentencePiece.Plain("？"))),
        )
        assertEquals(
            listOf(
                SyllableGroup(plain("二")),
                SyllableGroup(plain("〇"), after = "，"),
                SyllableGroup(plain("T"), before = "“"),
                SyllableGroup(plain("恤"), after = "”"),
                SyllableGroup(plain("7"), after = "。"),
            ),
            groupPieces(listOf(SentencePiece.Plain("二〇，“T恤”7。"))),
        )
    }

    private fun plain(hanzi: String) = ToneSyllable(hanzi = hanzi, pinyin = "", tone = null)
}
