package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors and sizes are those of the design, `components.md`, section AnswerOption. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AnswerOptionTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<AnswerState>()

    @Test
    fun everyState_hasItsColors() {
        setEveryState()

        val window = composeRule.drawWindow()
        val expected = mapOf(
            AnswerState.Default to listOf("#747A96", "#FFFFFF", "#12152B"),
            AnswerState.Selected to listOf("#2338DB", "#DFE4FF", "#14208A"),
            AnswerState.Correct to listOf("#1B7438", "#DDF5E1", "#0B4F22"),
            AnswerState.Solution to listOf("#1B7438", "#DDF5E1", "#0B4F22"),
            AnswerState.Wrong to listOf("#B52A0B", "#FFE6DE", "#7F1B04"),
            AnswerState.Faded to listOf("#E6E9F3", "#E6E9F3", "#505672"),
        )
        assertEquals(AnswerState.entries.toSet(), expected.keys)
        expected.forEach { (state, colors) ->
            val option = composeRule.onNodeWithTag(state.name)
            val (border, ground, text) = colors
            assertEquals("$state border", border, hexOf(option.pixelAt(window, 100.dp, 0.5.dp)))
            // 1.5 dp down is still the border of a thin line, and past that of a hair line.
            val thin = state != AnswerState.Default && state != AnswerState.Faded
            val second = if (thin) border else ground
            assertEquals("$state border width", second, hexOf(option.pixelAt(window, 100.dp, 1.5.dp)))
            assertEquals("$state ground", ground, hexOf(option.pixelAt(window, 200.dp, 28.dp)))
            val drawn = (17..60).flatMap { x -> (18..38).map { y -> hexOf(option.pixelAt(window, x.dp, y.dp)) } }
            assertTrue("$state text", text in drawn)
        }
    }

    @Test
    fun everyState_hasTheSizeOfTheDesign() {
        setEveryState()

        AnswerState.entries.forEach { composeRule.onNodeWithTag(it.name).assertSize(width = 411f, height = 56f) }
        // 16 of padding and the border, as on the design.
        assertEquals(17f, composeRule.part("Default", "Default").getUnclippedBoundsInRoot().left.value, 0.5f)
        assertEquals(18f, composeRule.part("Wrong", "Wrong").getUnclippedBoundsInRoot().left.value, 0.5f)
    }

    /** Right and wrong can be told apart without colors: a word, and a tick or a cross. */
    @Test
    fun results_haveAWordAndAnIcon() {
        setEveryState()

        val marks = mapOf(
            AnswerState.Correct to "Đúng",
            AnswerState.Solution to "Đáp án",
            AnswerState.Wrong to "Bạn chọn",
        )
        val window = composeRule.drawWindow()
        AnswerState.entries.forEach { state ->
            val option = composeRule.onNodeWithTag(state.name)
            val mark = marks[state]
            if (mark == null) option.assertTextEquals(state.name) else option.assertTextEquals(state.name, mark)
            val width = option.getUnclippedBoundsInRoot().width
            if (mark != null) {
                // The word ends 8 before the icon, so what the lines below measure is the icon.
                val word = composeRule.onNodeWithText(mark, useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertEquals("$state word", (width - 50.dp).value, word.right.value, 0.5f)
            }
            val ground = hexOf(option.pixelAt(window, 200.dp, 28.dp))

            // The icon is 24 dp, 16 and the border from the edge. A cross has ink in its middle, a tick has not.
            fun inkAt(x: Float, y: Float) = hexOf(option.pixelAt(window, width - 42.dp + x.dp, 16.dp + y.dp)) != ground
            val ink = (0..23).sumOf { y -> (0..23).count { x -> inkAt(x + 0.5f, y + 0.5f) } }
            assertEquals("$state has an icon", mark != null, ink > 0)
            assertEquals("$state has a cross", state == AnswerState.Wrong, inkAt(12f, 12f))
        }
    }

    @Test
    fun onlyAnOpenOption_takesTaps() {
        setEveryState()

        AnswerState.entries.forEach { composeRule.onNodeWithTag(it.name).performTouchInput { click() } }
        composeRule.waitForIdle()
        assertEquals(listOf(AnswerState.Default, AnswerState.Selected), clicks)
        listOf(AnswerState.Correct, AnswerState.Solution, AnswerState.Wrong, AnswerState.Faded).forEach {
            composeRule.onNodeWithTag(it.name).assertIsNotEnabled()
        }
    }

    @Test
    fun screenReader_knowsWhichOneIsChosen() {
        setEveryState()

        val chosen = setOf(AnswerState.Selected, AnswerState.Correct, AnswerState.Wrong)
        AnswerState.entries.forEach { state ->
            val option = composeRule.onNodeWithTag(state.name)
            option.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            if (state in chosen) option.assertIsSelected() else option.assertIsNotSelected()
            val spoken = option.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
            val expected = if (state == AnswerState.Wrong) listOf("Chưa đúng") else null
            assertEquals("$state is called wrong", expected, spoken)
        }
    }

    @Test
    fun enabledFalse_keepsTheLookButTakesNoTaps() {
        composeRule.setOnGround {
            AnswerOption("one", AnswerState.Default, { clicks += AnswerState.Default }, Modifier.testTag("off"), false)
            AnswerOption("two", AnswerState.Default, {}, Modifier.testTag("on"))
        }

        composeRule.onNodeWithTag("off").assertIsNotEnabled().performTouchInput { click() }
        composeRule.onNodeWithTag("on").assertIsEnabled().performClick()
        assertEquals(emptyList<AnswerState>(), clicks)
        val window = composeRule.drawWindow()
        listOf("off", "on").forEach { tag ->
            assertEquals(tag, "#747A96", hexOf(composeRule.onNodeWithTag(tag).pixelAt(window, 100.dp, 0.5.dp)))
        }
    }

    @Test
    fun hanziContent_takesTheColorOfTheState() {
        composeRule.setOnGround {
            AnswerOption(AnswerState.Wrong, {}, Modifier.testTag("hanzi")) { HanziText("老师") }
        }

        val window = composeRule.drawWindow()
        assertTrue(window.shows(Color(0xFF7F1B04), composeRule.part("hanzi", "老师").rect))
        composeRule.onNodeWithTag("hanzi").assertTextEquals("老师", "Bạn chọn")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_longAnswerWrapsBesideItsMark() {
        val long = "nghiêng người sang một bên rồi nhìn lên trời"
        composeRule.setOnGround(fontScale = 2f) { AnswerOption(long, AnswerState.Wrong, {}, Modifier.testTag("long")) }

        composeRule.assertNoTextIsCut()
        val answer = composeRule.part("long", long)
        val mark = composeRule.onNodeWithText("Bạn chọn", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("the mark is beside the answer", answer.getUnclippedBoundsInRoot().right <= mark.left)
        val layout = answer.textLayout()
        repeat(layout.lineCount - 1) { line ->
            assertEquals("line $line ends between words", ' ', long[layout.getLineEnd(line) - 1])
        }
    }

    /** "nghiêng" is as long as a syllable of Vietnamese gets, and "Your answer" is the longest mark. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_markThatWouldBreakAWord_goesUnder() {
        val long = "đường nghiêng"
        composeRule.setOnGround(fontScale = 2f) {
            AnswerOption(long, AnswerState.Wrong, {}, Modifier.width(328.dp).testTag("long"))
            AnswerOption("phía đông", AnswerState.Wrong, {}, Modifier.width(328.dp).testTag("short"))
        }

        composeRule.assertNoTextIsCut()
        val answer = composeRule.part("long", long)
        val mark = composeRule.part("long", "Your answer").getUnclippedBoundsInRoot()
        val bounds = answer.getUnclippedBoundsInRoot()
        assertEquals("under the answer", 4f, (mark.top - bounds.bottom).value, 0.5f)
        assertEquals("at its left", bounds.left.value, mark.left.value, 0.5f)
        assertTrue(mark.bottom < composeRule.onNodeWithTag("long").getUnclippedBoundsInRoot().bottom)
        assertEquals("with the whole width", 1, answer.textLayout().lineCount)
        val beside = composeRule.part("short", "Your answer").getUnclippedBoundsInRoot()
        assertTrue(beside.left >= composeRule.part("short", "phía đông").getUnclippedBoundsInRoot().right)
    }

    /** Chinese may break between any two characters, so nothing but the option keeps a word in one piece. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_markThatWouldSplitAChineseWord_goesUnder() {
        val word = Chuzuche.string
        composeRule.setOnGround(fontScale = 2f) {
            val width = Modifier.width(328.dp)
            AnswerOption(AnswerState.Wrong, {}, width.testTag("plain")) { HanziText(word) }
            AnswerOption(AnswerState.Wrong, {}, width.testTag("syllables")) {
                ToneWord(Chuzuche, Modifier.testTag("word"), ToneWordSize.Medium, showPinyin = false)
            }
            AnswerOption(AnswerState.Wrong, {}, width.testTag("short")) { HanziText("书") }
        }

        composeRule.assertNoTextIsCut()
        assertEquals("on one line", 1, composeRule.part("plain", word).textLayout().lineCount)
        val tops = Chuzuche.map { composeRule.part("word", it.hanzi).getUnclippedBoundsInRoot().top.value }
        assertEquals("on one line", 1, tops.distinct().size)
        fun markOf(tag: String) = composeRule.part(tag, "Your answer").getUnclippedBoundsInRoot()
        assertTrue(markOf("plain").top >= composeRule.part("plain", word).getUnclippedBoundsInRoot().bottom)
        assertTrue(markOf("syllables").top >= composeRule.part("word", "车").getUnclippedBoundsInRoot().bottom)
        assertTrue(markOf("short").left >= composeRule.part("short", "书").getUnclippedBoundsInRoot().right)
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_chineseWiderThanTheOption_wraps() {
        val long = "出租车出租车出租车"
        composeRule.setOnGround(fontScale = 2f) {
            AnswerOption(AnswerState.Wrong, {}, Modifier.width(328.dp).testTag("long")) { HanziText(long) }
        }

        composeRule.assertNoTextIsCut()
        assertTrue(composeRule.part("long", long).textLayout().lineCount > 1)
        val mark = composeRule.part("long", "Your answer").getUnclippedBoundsInRoot()
        assertTrue(mark.top >= composeRule.part("long", long).getUnclippedBoundsInRoot().bottom)
    }

    /**
     * The limit that the KDoc of [AnswerOption] tells. It stops an option of any state, so the first test of a new kind
     * of content finds it. When this test fails the limit is gone, and so can be those lines.
     */
    @Test
    fun contentThatComposesWhileItIsMeasured_isNotAllowed() {
        assertThrows(IllegalStateException::class.java) {
            composeRule.setOnGround { AnswerOption(AnswerState.Default, {}) { LazyRow { item { Text("one") } } } }
            composeRule.waitForIdle()
        }
    }

    private fun setEveryState() = composeRule.setOnGround {
        AnswerState.entries.forEach { AnswerOption(it.name, it, { clicks += it }, Modifier.testTag(it.name)) }
    }
}
