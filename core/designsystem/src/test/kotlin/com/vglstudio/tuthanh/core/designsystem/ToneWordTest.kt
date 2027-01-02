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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppColors
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.DarkAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneWordTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sizes_matchTheDesign() {
        setAllSizes(showPinyin = true)

        size(ToneWordSize.Display).assertSize(width = 288f, height = 236.7f)
        size(ToneWordSize.DisplayCompact).assertSize(width = 204f, height = 160f)
        size(ToneWordSize.Large).assertSize(width = 152f, height = 116f)
        size(ToneWordSize.Medium).assertSize(height = 56f)
        size(ToneWordSize.Small).assertSize(width = 68f, height = 44f)
    }

    @Test
    fun hiddenPinyin_needsNoRoomForPinyin() {
        setAllSizes(showPinyin = false)

        size(ToneWordSize.Display).assertSize(width = 288f, height = 144f)
        size(ToneWordSize.DisplayCompact).assertSize(width = 192f, height = 96f)
        size(ToneWordSize.Large).assertSize(width = 112f, height = 64f)
        size(ToneWordSize.Medium).assertSize(width = 56f, height = 36f)
        size(ToneWordSize.Small).assertSize(width = 40f, height = 28f)
    }

    @Test
    fun pinyinIsAboveItsOwnCharacter() {
        setAllSizes(showPinyin = true)

        ToneWordSize.entries.forEach { size ->
            val cells = Dongxi.map { syllable ->
                val pinyin = composeRule.part(size.name, syllable.pinyin).rect
                val hanzi = composeRule.part(size.name, syllable.hanzi).rect
                val name = "$size ${syllable.hanzi}"
                assertEquals("$name: center", hanzi.center.x / DENSITY, pinyin.center.x / DENSITY, 0.5f)
                assertTrue("$name: $pinyin should be above $hanzi", pinyin.bottom <= hanzi.top)
                minOf(pinyin.left, hanzi.left) to maxOf(pinyin.right, hanzi.right)
            }
            assertTrue("$size: $cells should not overlap", cells[0].second <= cells[1].first)
        }
    }

    @Test
    fun hiddenPinyin_leavesOnlyCharacters() {
        setColumn {
            ToneWord(Dongxi, Modifier.testTag("shown"), size = ToneWordSize.Display)
            ToneWord(Dongxi, Modifier.testTag("hidden"), size = ToneWordSize.Display, showPinyin = false)
        }

        composeRule.word("shown").assertSize(width = 288f, height = 236.7f)
        composeRule.word("hidden").assertSize(width = 288f, height = 144f)
        assertEquals(listOf("dōng", "东", "xi", "西"), composeRule.drawnTexts("shown").map { it.string })
        assertEquals(listOf("东", "西"), composeRule.drawnTexts("hidden").map { it.string })
        val window = composeRule.drawWindow()
        assertTrue(window.shows(LightAppColors.tone1Line, composeRule.word("shown").rect))
        assertFalse(window.shows(LightAppColors.tone1Line, composeRule.word("hidden").rect))
    }

    @Test
    fun pinyin_usesTheToneColor() {
        val onBackground = mutableMapOf<String, Color>()
        composeRule.setContent {
            Column {
                listOf("light", "dark").forEach { theme ->
                    AppTheme(darkTheme = theme == "dark") {
                        onBackground[theme] = MaterialTheme.colorScheme.onBackground
                        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
                            ToneWord(Dongxi, Modifier.testTag(theme), size = ToneWordSize.Display)
                        }
                    }
                }
            }
        }

        val window = composeRule.drawWindow()
        listOf("light" to LightAppColors, "dark" to DarkAppColors).forEach { (theme, colors: AppColors) ->
            val dong = composeRule.part(theme, "dōng").rect
            val xi = composeRule.part(theme, "xi").rect
            assertTrue("$theme dōng", window.shows(colors.tone1, dong))
            assertFalse("$theme dōng in the color of xi", window.shows(colors.tone5, dong))
            assertTrue("$theme xi", window.shows(colors.tone5, xi))
            Dongxi.forEach {
                val rect = composeRule.part(theme, it.hanzi).rect
                assertTrue("$theme ${it.hanzi}", window.shows(onBackground.getValue(theme), rect))
            }
        }
    }

    @Test
    fun missingPinyin_keepsTheCharacterAligned() {
        setColumn {
            ToneWord(Dongxi, Modifier.testTag("known"))
            ToneWord(listOf(Dongxi[0], ToneSyllable("西", "", Tone.Neutral)), Modifier.testTag("no pinyin"))
            ToneWord(listOf(Dongxi[0], ToneSyllable("西", "xi", null)), Modifier.testTag("no tone"))
        }

        val window = composeRule.drawWindow()
        assertTrue(window.shows(LightAppColors.tone5Line, composeRule.word("known").rect))
        listOf("no pinyin", "no tone").forEach { tag ->
            assertEquals(tag, listOf("dōng", "东", "西"), composeRule.drawnTexts(tag).map { it.string })
            val word = composeRule.word(tag)
            word.assertSize(width = 152f, height = 116f)
            assertFalse("$tag: a line", window.shows(LightAppColors.tone5Line, word.rect))
            val bottom = composeRule.part(tag, "东").rect.bottom
            assertEquals("$tag: bottom", bottom, composeRule.part(tag, "西").rect.bottom, 0f)
        }
        assertEquals(listOf("东西, dōngxi", "东西", "东西"), composeRule.spokenTexts().map { it.single().text })
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_scale13_isNotCut() {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides Density(DENSITY, 2f)) {
                    Box(Modifier.width(328.dp).testTag("holder")) {
                        ToneWord(List(3) { Zhuang }, Modifier.testTag("word"), hanziScale = 1.3f)
                    }
                }
            }
        }

        val texts = composeRule.drawnTexts("word")
        assertEquals(listOf("zhuāng", "装", "zhuāng", "装", "zhuāng", "装"), texts.map { it.string })
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
        val (first, second, third) = texts.map { it.rect }.chunked(2)
        assertEquals("the second syllable is on the first line", first[1].bottom, second[1].bottom, 0f)
        assertTrue("the third syllable is on the second line", third[0].top >= first[1].bottom)
        listOf(first, second, third).forEach { (pinyin, hanzi) ->
            assertEquals("center", hanzi.center.x / DENSITY, pinyin.center.x / DENSITY, 0.5f)
            assertTrue("$pinyin should be above $hanzi", pinyin.bottom <= hanzi.top)
        }
    }

    /** 装 and 东 would fit on the first line together, and so would 西 and 好. */
    @Test
    fun severalWords_breakBetweenWords() {
        setColumn {
            Box(Modifier.width(200.dp)) {
                ToneWord(listOf(Zhuang) + Dongxi + Nihao, Modifier.testTag("words"), wordLengths = listOf(1, 2, 2))
            }
        }

        val lines = composeRule.drawnTexts("words").filter { it.string in "装东西你好" }.groupBy { it.rect.bottom }
        assertEquals(listOf("装", "东西", "你好"), lines.values.map { line -> line.joinToString("") { it.string } })
    }

    @Test
    fun screenReader_readsOneChineseWord() {
        var showPinyin by mutableStateOf(true)
        setColumn { ToneWord(Dongxi, showPinyin = showPinyin) }

        listOf(true to "东西, dōngxi", false to "东西").forEach { (shown, expected) ->
            showPinyin = shown
            composeRule.waitForIdle()
            val spoken = composeRule.spokenTexts()
            assertEquals("nodes with text", 1, spoken.size)
            assertEquals("texts of the node", 1, spoken.single().size)
            val text = spoken.single().single()
            assertEquals(expected, text.text)
            val span = text.spanStyles.single()
            assertEquals(SpanStyle(localeList = LocaleList("zh-Hans")), span.item)
            assertEquals(0 to 2, span.start to span.end)
        }
    }

    @Test
    fun caller_canHideTheReading() {
        setColumn {
            Box(Modifier.clearAndSetSemantics { contentDescription = "x" }) { ToneWord(Dongxi) }
            ToneWord(Chuzuche)
        }

        composeRule.onNodeWithContentDescription("x").assertExists()
        composeRule.onNode(hasText("出租车", substring = true)).assertExists()
        composeRule.onAllNodes(hasText("东", substring = true)).assertCountEquals(0)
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

    private fun setAllSizes(showPinyin: Boolean) = setColumn {
        ToneWordSize.entries.forEach { size ->
            ToneWord(Dongxi, Modifier.testTag(size.name), size = size, showPinyin = showPinyin)
        }
    }

    private fun size(size: ToneWordSize) = composeRule.word(size.name)

    private companion object {
        /** Px in a dp at xxhdpi. */
        const val DENSITY = 3f
    }
}
