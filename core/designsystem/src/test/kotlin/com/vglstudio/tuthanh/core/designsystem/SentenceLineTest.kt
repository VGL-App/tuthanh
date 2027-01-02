package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** [SentenceLine], [PinyinText] and [HanziText]. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SentenceLineTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** 这是什么？ */
    private val whatIsThis = listOf(
        SentencePiece.Word(listOf(ToneSyllable("这", "zhè", Tone.Fourth))),
        SentencePiece.Word(listOf(ToneSyllable("是", "shì", Tone.Fourth))),
        SentencePiece.Word(Shenme),
        SentencePiece.Plain("？"),
    )

    /** 你好！ */
    private val hello = listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("！"))

    @Test
    fun sizes_matchTheDesign() {
        setColumn {
            SentenceLine(whatIsThis, Modifier.testTag("large"))
            SentenceLine(hello, Modifier.testTag("small"), size = ToneWordSize.Small)
        }

        composeRule.word("large").assertSize(width = 318f, height = 116f)
        composeRule.word("small").assertSize(width = 88f, height = 44f)
        val window = composeRule.drawWindow()
        assertTrue(window.shows(LightAppColors.tone4Line, composeRule.word("large").rect))
        assertFalse(window.shows(LightAppColors.tone3Line, composeRule.word("small").rect))
    }

    @Test
    fun hiddenPinyin_leavesOnlyCharacters() {
        setColumn { SentenceLine(whatIsThis, Modifier.testTag("line"), showPinyin = false, showContour = true) }

        composeRule.word("line").assertSize(height = 64f)
        assertEquals(listOf("这", "是", "什", "么", "？"), composeRule.drawnTexts("line").map { it.string })
        val window = composeRule.drawWindow()
        assertFalse(window.shows(LightAppColors.tone4Line, composeRule.word("line").rect))
    }

    @Test
    fun pinyin_staysAboveItsCharacter_besidePunctuation() {
        setColumn {
            SentenceLine(whatIsThis, Modifier.testTag("large"))
            SentenceLine(whatIsThis, Modifier.testTag("small"), size = ToneWordSize.Small)
        }

        listOf("large", "small").forEach { tag ->
            val pinyin = composeRule.part(tag, "me").rect
            val hanzi = composeRule.part(tag, "么").rect
            val mark = composeRule.part(tag, "？").rect
            assertEquals("$tag: center", hanzi.center.x / DENSITY, pinyin.center.x / DENSITY, 0.5f)
            assertTrue("$tag: $pinyin should be above $hanzi", pinyin.bottom <= hanzi.top)
            assertEquals("$tag: bottom of the mark", hanzi.bottom, mark.bottom, 0f)
            assertTrue("$tag: $mark should be right of $hanzi", mark.left >= hanzi.right)
        }
    }

    @Test
    fun hiddenPinyin_isAsWideAsPlainText() {
        val small = ToneWordSize.Small
        setColumn {
            HanziText("你是老师吗？", Modifier.testTag("text"), style = AppTextStyles.hanziSmall)
            SentenceLine(areYouATeacher(), Modifier.testTag("hidden"), size = small, showPinyin = false)
            SentenceLine(areYouATeacher(), Modifier.testTag("shown"), size = small)
            SentenceLine(areYouATeacher(maKnown = false), Modifier.testTag("unknown"), size = small)
        }

        composeRule.word("text").assertSize(width = 120f, height = 28f)
        val width = composeRule.word("text").rect.width / DENSITY
        composeRule.word("hidden").assertSize(width = width, height = 28f)
        composeRule.word("shown").assertSize(width = 196f, height = 44f)
        composeRule.word("unknown").assertSize(width = 196f, height = 44f)
    }

    @Test
    fun hiddenPinyin_breaksBetweenSyllables() {
        setColumn {
            Box(Modifier.width(110.dp)) {
                SentenceLine(
                    pieces = areYouATeacher(),
                    modifier = Modifier.testTag("line"),
                    size = ToneWordSize.Small,
                    showPinyin = false,
                )
            }
        }

        val rects = composeRule.drawnTexts("line").associate { it.string to it.rect }
        assertEquals(listOf("你", "是", "老", "师", "吗", "？"), rects.keys.toList())
        val first = rects.getValue("你")
        "是老师".forEach { assertEquals("$it", first.top, rects.getValue("$it").top, 0f) }
        val ma = rects.getValue("吗")
        val mark = rects.getValue("？")
        assertTrue("吗 should be on the second line", ma.top >= first.bottom)
        assertEquals("？ should be beside 吗", ma.top, mark.top, 0f)
        assertTrue("？ should be right of 吗", mark.left >= ma.right)
    }

    /** 买 and 东 would fit on the first line together. */
    @Test
    fun aLine_breaksBetweenWords_notInsideOne() {
        val buyThings = listOf(
            SentencePiece.Word(listOf(ToneSyllable("买", "mǎi", Tone.Third))),
            SentencePiece.Word(Dongxi),
            SentencePiece.Plain("。"),
        )

        assertEquals(listOf("买", "东西。"), linesOf(buyThings, width = 70.dp))
    }

    /** A word takes its marks along, those before it too. */
    @Test
    fun marks_stayWithTheirWord() {
        val quote = listOf(
            SentencePiece.Word(Nihao),
            SentencePiece.Plain("，“"),
            SentencePiece.Word(Dongxi),
            SentencePiece.Plain("”。"),
        )

        assertEquals(listOf("你好，", "“东西”。"), linesOf(quote, width = 105.dp))
    }

    /** Characters without a word are no word together: nothing says where one ends. */
    @Test
    fun charactersWithoutAWord_breakAnywhere() {
        val buyABook = listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("买书"))

        assertEquals(listOf("你好买", "书"), linesOf(buyABook, width = 70.dp))
    }

    @Test
    fun aWordWiderThanTheLine_breaksBetweenSyllables() {
        val taxi = listOf(SentencePiece.Word(Nihao), SentencePiece.Word(Chuzuche), SentencePiece.Plain("！买书"))

        assertEquals(listOf("你好", "出租", "车！", "买书"), linesOf(taxi, width = 50.dp))
    }

    /** The characters on each line, in the small size without pinyin: 20 dp for each. */
    private fun linesOf(pieces: List<SentencePiece>, width: Dp): List<String> {
        setColumn {
            Box(Modifier.width(width).testTag("holder")) {
                SentenceLine(pieces, Modifier.testTag("line"), size = ToneWordSize.Small, showPinyin = false)
            }
        }
        val texts = composeRule.drawnTexts("line")
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
        return texts.groupBy { it.rect.bottom }.toSortedMap().values.map { line ->
            line.sortedBy { it.rect.left }.joinToString("") { it.string }
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_scale13_isNotCut() {
        setNarrow(whatIsThis)

        val holder = composeRule.word("holder").rect
        val texts = composeRule.drawnTexts("line")
        assertEquals("zhè 这 shì 是 shén 什 me 么 ？", texts.joinToString(" ") { it.string })
        assertTextsAreWhole(texts, holder)
        val (me, hanzi, mark) = texts.takeLast(3).map { it.rect }
        assertEquals("center", hanzi.center.x / DENSITY, me.center.x / DENSITY, 0.5f)
        assertEquals("？ should be on the line of 么", hanzi.bottom, mark.bottom, 0f)
        assertTrue("？ should not start a line", mark.left > holder.left)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun cellWiderThanTheLine_isNotCut() {
        setNarrow(
            listOf(
                SentencePiece.Plain("“《"),
                SentencePiece.Word(listOf(ToneSyllable("书", "shū", Tone.First))),
                SentencePiece.Plain("》”"),
            ),
        )

        val texts = composeRule.drawnTexts("line")
        assertEquals("“《书》”", texts.map { it.string }.filter { it != "shū" }.joinToString(""))
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
    }

    @Test
    fun screenReader_readsTheSentence() {
        setColumn { SentenceLine(whatIsThis) }

        assertChinese("这是什么？", composeRule.spokenTexts().single().single())
    }

    @Test
    fun pinyinText_colorsEachSyllable() {
        val style = AppTextStyles.pinyinMedium
        setColumn {
            PinyinText(Shenme, Modifier.testTag("page"), style = style)
            Box(Modifier.background(LightAppColors.focus)) {
                PinyinText(Shenme, Modifier.testTag("focus"), style = style, onFocus = true)
            }
        }

        val window = composeRule.drawWindow()
        val page = listOf("shén" to LightAppColors.tone2, "me" to LightAppColors.tone5)
        val focus = listOf("shén" to LightAppColors.tone2OnFocus, "me" to LightAppColors.tone5OnFocus)
        listOf("page" to page, "focus" to focus).forEach { (tag, colors) ->
            colors.forEach { (pinyin, color) ->
                assertTrue("$tag $pinyin", window.shows(color, composeRule.part(tag, pinyin).rect))
            }
        }
    }

    @Test
    fun pinyinText_breaksBetweenSyllables() {
        var limit by mutableStateOf<Dp?>(null)
        setColumn {
            Box(Modifier.testTag("holder").then(limit?.let { Modifier.width(it) } ?: Modifier)) {
                PinyinText(Shenme, Modifier.testTag("pinyin"))
            }
        }

        val (shen, me) = composeRule.drawnTexts("pinyin").map { it.rect }
        assertEquals("one line", shen.top, me.top, 0f)
        assertEquals("no gap", shen.right, me.left, 0f)
        limit = (composeRule.word("pinyin").rect.width / DENSITY).dp - 1.dp
        composeRule.waitForIdle()
        val texts = composeRule.drawnTexts("pinyin")
        assertEquals(listOf("shén", "me"), texts.map { it.string })
        assertTrue("me should be on the second line", texts[1].rect.top >= texts[0].rect.bottom)
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
    }

    @Test
    fun pinyinText_showsNothing_whenOneReadingIsMissing() {
        setColumn {
            Box(Modifier.testTag("known")) { PinyinText(Shenme) }
            Box(Modifier.testTag("no pinyin")) { PinyinText(listOf(Shenme[0], Shenme[1].copy(pinyin = ""))) }
            Box(Modifier.testTag("no tone")) { PinyinText(listOf(Shenme[0], Shenme[1].copy(tone = null))) }
        }

        // The word itself and its two syllables.
        assertEquals(3, composeRule.drawnTexts("known").size)
        assertEquals(0, composeRule.drawnTexts("no pinyin").size)
        assertEquals(0, composeRule.drawnTexts("no tone").size)
        assertEquals(1, composeRule.spokenTexts().size)
    }

    @Test
    fun pinyinText_readsTheWord() {
        setColumn { PinyinText(Shenme) }

        assertEquals(AnnotatedString("shénme"), composeRule.spokenTexts().single().single())
    }

    @Test
    fun hanziText_scales() {
        setColumn {
            HanziText("老师", Modifier.testTag("text"))
            HanziText("老师", Modifier.testTag("text 1.3"), hanziScale = 1.3f)
            CompositionLocalProvider(LocalHanziScale provides 1.3f) {
                HanziText("老师", Modifier.testTag("local"))
                ToneWord(Dongxi, Modifier.testTag("word"))
            }
        }

        composeRule.word("text").assertSize(width = 56f, height = 36f)
        composeRule.word("text 1.3").assertSize(width = 72.8f, height = 46.8f)
        composeRule.word("local").assertSize(width = 72.8f, height = 46.8f)
        composeRule.word("word").assertSize(height = 135.2f)
    }

    @Test
    fun hanziText_isChinese() {
        setColumn { HanziText("老师") }

        assertChinese("老师", composeRule.spokenTexts().single().single())
    }

    /** 你是老师吗？ */
    private fun areYouATeacher(maKnown: Boolean = true) = listOf(
        SentencePiece.Word(listOf(ToneSyllable("你", "nǐ", Tone.Third))),
        SentencePiece.Word(listOf(ToneSyllable("是", "shì", Tone.Fourth))),
        SentencePiece.Word(listOf(ToneSyllable("老", "lǎo", Tone.Third), ToneSyllable("师", "shī", Tone.First))),
        if (maKnown) {
            SentencePiece.Word(listOf(ToneSyllable("吗", "ma", Tone.Neutral)))
        } else {
            SentencePiece.Plain("吗")
        },
        SentencePiece.Plain("？"),
    )

    private fun assertChinese(expected: String, text: AnnotatedString) {
        assertEquals(expected, text.text)
        val span = text.spanStyles.single()
        assertEquals(LocaleList("zh-Hans"), span.item.localeList)
        assertEquals(0 to expected.length, span.start to span.end)
    }

    private fun setColumn(content: @Composable () -> Unit) {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    Unlimited { Column { content() } }
                }
            }
        }
    }

    /** The sentence at the largest text: font scale 200%, Chinese characters 1.3 times larger, on a 360 dp window. */
    private fun setNarrow(pieces: List<SentencePiece>) {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides Density(DENSITY, 2f)) {
                    Box(Modifier.width(328.dp).testTag("holder")) {
                        SentenceLine(pieces, Modifier.testTag("line"), hanziScale = 1.3f)
                    }
                }
            }
        }
    }

    private companion object {
        /** Px in a dp at xxhdpi. */
        const val DENSITY = 3f
    }
}
