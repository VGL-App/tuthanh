package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.component.metrics
import com.vglstudio.tuthanh.core.designsystem.component.toneWordWidth
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneWordHeadlineTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val holder get() = composeRule.word("holder").rect
    private val side get() = composeRule.word("side").rect

    @Test
    @Config(qualifiers = "w411dp-h700dp-xxhdpi")
    fun window700_isDisplay() {
        setHeadline(Dongxi, width = 379.dp)

        drawn(Dongxi).assertSize(width = 288f, height = 236.7f)
    }

    @Test
    @Config(qualifiers = "w411dp-h699dp-xxhdpi")
    fun window699_isCompact() {
        setHeadline(Dongxi, width = 379.dp)

        drawn(Dongxi).assertSize(width = 204f, height = 160f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun narrowWindow_isCompact() {
        setHeadline(Dongxi, width = 328.dp)

        drawn(Dongxi).assertSize(width = 204f, height = 160f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun threeSyllables_areLarge() {
        setHeadline(Chuzuche, width = 328.dp)

        drawn(Chuzuche).assertSize(width = 232f, height = 116f)
    }

    @Test
    @Config(qualifiers = "w411dp-h640dp-xxhdpi")
    fun feedbackOpen_onShortWindow_isLarge() {
        setHeadline(Dongxi, width = 379.dp, feedbackOpen = true)

        drawn(Dongxi).assertSize(width = 152f, height = 116f)
    }

    @Test
    fun trailing_isAtTheRight_centered() {
        setHeadline(Dongxi, width = 379.dp)

        val word = drawn(Dongxi).rect
        assertEquals("left of the word", holder.left, word.left, 0f)
        assertEquals("right of the trailing part", holder.right, side.right, 0f)
        assertEquals("center", word.center.y / DENSITY, side.center.y / DENSITY, 0.5f)
    }

    @Test
    fun fontScale2_besideOn411() {
        val word = listOf(Zhuang, Zhuang)
        setHeadline(word, width = 379.dp, density = Density(DENSITY, 2f))

        drawn(word).assertSize(width = 294f, height = 247f)
        assertBeside(word)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_belowOn360() {
        val word = listOf(Zhuang) + Dongxi
        setHeadline(word, width = 328.dp, density = Density(DENSITY, 2f))

        drawn(word).assertSize(width = 291f, height = 141.6f)
        val rect = drawn(word).rect
        assertEquals("top of the trailing part", rect.bottom + 8 * DENSITY, side.top, 0f)
        assertEquals("left of the trailing part", rect.left, side.left, 0f)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_hiddenPinyin_besideOn360() {
        val word = listOf(Zhuang) + Dongxi
        setHeadline(word, width = 328.dp, density = Density(DENSITY, 2f), showPinyin = false)

        drawn(word).assertSize(width = 183f, height = 70f)
        assertBeside(word)
    }

    @Test
    fun wrappedWord_withoutTrailing_hasNoGapBelow() {
        val word = List(5) { Zhuang }
        composeRule.setContent {
            AppTheme {
                Box(Modifier.width(379.dp)) { ToneWordHeadline(word, Modifier.testTag("headline")) }
            }
        }

        drawn(word).assertSize(height = 116f + 8f + 116f)
        composeRule.word("headline").assertSize(width = 379f, height = 116f + 8f + 116f)
    }

    @Test
    fun measuredWidth_isTheDrawnWidth() {
        val words = listOf(
            Dongxi,
            Chuzuche,
            listOf(Zhuang, Zhuang),
            listOf(Zhuang, Zhuang.copy(tone = null)),
        )
        val sizes = listOf(ToneWordSize.Display, ToneWordSize.DisplayCompact, ToneWordSize.Large)
        val measured = mutableMapOf<String, Int>()
        composeRule.setContent {
            AppTheme {
                Unlimited {
                    Column {
                        listOf(1f, 2f).forEach { fontScale ->
                            CompositionLocalProvider(LocalDensity provides Density(DENSITY, fontScale)) {
                                val measurer = rememberTextMeasurer()
                                val density = LocalDensity.current
                                for (case in cases(words, sizes)) {
                                    val tag = "$fontScale $case"
                                    measured[tag] = density.toneWordWidth(
                                        measurer,
                                        case.word,
                                        case.size.metrics(case.hanziScale),
                                        case.showPinyin,
                                    )
                                    ToneWord(
                                        syllables = case.word,
                                        modifier = Modifier.testTag(tag),
                                        size = case.size,
                                        showPinyin = case.showPinyin,
                                        hanziScale = case.hanziScale,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        assertEquals(4 * 3 * 2 * 2 * 2, measured.size)
        val drawn = measured.keys.associateWith { composeRule.word(it).fetchSemanticsNode().size.width }
        assertEquals(drawn, measured)
        assertTrue(drawn.values.all { it > 0 })
    }

    @Test
    fun exactWidth_keepsTheWordOnOneLine() = assertExactWidth(Density(DENSITY))

    /** 16 dp is 44.2 px here: a line breaks when 45 px are not free, and the gap is drawn 44 px wide. */
    @Test
    fun exactWidth_keepsTheWordOnOneLine_atAnOddDensity() = assertExactWidth(Density(2.7625f))

    private fun assertExactWidth(density: Density) {
        var spare by mutableIntStateOf(0)
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides density) {
                    val word = density.toneWordWidth(
                        rememberTextMeasurer(),
                        Dongxi,
                        ToneWordSize.Display.metrics(1f),
                        showPinyin = true,
                    )
                    val width = with(density) { (word + 8.dp.roundToPx() + 56.dp.roundToPx() + spare).toDp() }
                    Box(Modifier.width(width)) { ToneWordHeadline(Dongxi, trailing = { Side() }) }
                }
            }
        }

        drawn(Dongxi).assertSize(height = 236.7f)
        spare = -1
        composeRule.waitForIdle()
        drawn(Dongxi).assertSize(height = 160f)
    }

    private fun setHeadline(
        word: List<ToneSyllable>,
        width: Dp,
        density: Density = Density(DENSITY),
        showPinyin: Boolean = true,
        feedbackOpen: Boolean = false,
    ) {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides density) {
                    Box(Modifier.width(width).testTag("holder")) {
                        ToneWordHeadline(
                            syllables = word,
                            showPinyin = showPinyin,
                            feedbackOpen = feedbackOpen,
                            trailing = { Side() },
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun Side() {
        Box(Modifier.size(56.dp).testTag("side"))
    }

    /** The [ToneWord] inside the headline: the only node a screen reader gets for the word. */
    private fun drawn(word: List<ToneSyllable>): SemanticsNodeInteraction =
        composeRule.onNode(hasText(word.string, substring = true))

    private fun assertBeside(word: List<ToneSyllable>) {
        val rect = drawn(word).rect
        assertEquals("center", rect.center.y / DENSITY, side.center.y / DENSITY, 0.5f)
        assertEquals("right of the trailing part", holder.right, side.right, 0f)
        assertTrue("$side should be right of $rect", side.left >= rect.right + 8 * DENSITY)
    }

    private data class Case(
        val word: List<ToneSyllable>,
        val size: ToneWordSize,
        val hanziScale: Float,
        val showPinyin: Boolean,
    )

    private fun cases(words: List<List<ToneSyllable>>, sizes: List<ToneWordSize>): List<Case> = words.flatMap { word ->
        sizes.flatMap { size ->
            listOf(1f, 1.3f).flatMap { scale -> listOf(true, false).map { Case(word, size, scale, it) } }
        }
    }

    private companion object {
        /** Px in a dp at xxhdpi. */
        const val DENSITY = 3f
    }
}
