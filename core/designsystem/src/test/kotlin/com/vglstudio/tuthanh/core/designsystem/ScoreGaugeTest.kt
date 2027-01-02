package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGaugeTestTags
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `LessonResultScreen_failed_light.md`, section 3: the gauge is 379 wide. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ScoreGaugeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun gauge_isWhereTheDesignHasIt() {
        setGauge(69, 80)

        // 36 of the design, and the 4 that the line goes below the bar.
        gauge().assertSize(width = 379f, height = 40f)
        val bar = bounds(ScoreGaugeTestTags.BAR)
        assertEquals("bar top, with its focus area", 24f - 10f, bar.top.value, 0.5f)
        assertEquals("bar bottom, with its focus area", 36f + 10f, bar.bottom.value, 0.5f)
        val line = bounds(ScoreGaugeTestTags.REQUIRED_LINE)
        assertEquals("line left", 0.8f * 379f - 2f, line.left.value, 0.5f)
        assertEquals("line right", 0.8f * 379f + 2f, line.right.value, 0.5f)
        assertEquals("line top", 0f, line.top.value, 0.1f)
        assertEquals("line bottom", 40f, line.bottom.value, 0.5f)
        val needed = composeRule.frameText("Cần 80%").getUnclippedBoundsInRoot()
        assertEquals("needed right", 0.8f * 379f - 8f, needed.right.value, 1f)
        assertEquals("needed top", 0f, needed.top.value, 1f)
        val yours = composeRule.frameText("Bạn được 69%").getUnclippedBoundsInRoot()
        assertEquals("score left", 0f, yours.left.value, 0.1f)
    }

    @Test
    fun zero_hasAnEmptyBar() {
        setGauge(0, 80)

        assertFalse(composeRule.drawWindow().shows(Color(0xFF505672), gauge().rect))
        composeRule.onNodeWithContentDescription("Được 0%, cần 80%").assertExists()
    }

    @Test
    fun justBelow_stopsBeforeTheLine() {
        setGauge(79, 80)

        // The bar ends at 299.4 and the line starts at 301.2.
        assertPixels(298.5f to FILLED, 300.5f to TRACK, 303f to LINE, 307f to TRACK)
        composeRule.onNodeWithContentDescription("Được 79%, cần 80%").assertExists()
    }

    @Test
    fun exactlyEnough_reachesTheLine() {
        setGauge(80, 80)

        assertPixels(300.5f to FILLED, 303f to LINE, 307f to TRACK)
        composeRule.onNodeWithContentDescription("Được 80%, cần 80%").assertExists()
    }

    @Test
    fun hundred_fillsTheBar_andKeepsTheLine() {
        setGauge(100, 80)

        assertPixels(300f to FILLED, 303f to LINE, 307f to FILLED, 372f to FILLED)
        composeRule.onNodeWithContentDescription("Được 100%, cần 80%").assertExists()
    }

    @Test
    fun neededHundred_keepsTheLineInside() {
        setGauge(100, 100)

        assertEquals(379f, bounds(ScoreGaugeTestTags.REQUIRED_LINE).right.value, 0.5f)
        composeRule.assertTextsFit()
    }

    @Test
    fun isReadOnce_inWords() {
        setGauge(69, 80)

        composeRule.onNodeWithContentDescription("Được 69%, cần 80%").assertExists()
        assertTrue("no other text is read", composeRule.spokenTexts().flatten().isEmpty())
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_labelsTouchNeitherEachOtherNorTheLine() = assertLabelsAreClear()

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_english_labelsTouchNeitherEachOtherNorTheLine() = assertLabelsAreClear()

    /** Also with a needed score so low that its label does not fit before the line. */
    private fun assertLabelsAreClear() {
        val required = listOf(0, 10, 45, 50, 60, 80, 100)
        composeRule.setInFrame(fontScale = 2f) {
            Column(
                modifier = Modifier.padding(horizontal = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                required.forEach { ScoreGauge(score = 69, required = it) }
            }
        }

        composeRule.assertTextsFit()
        val lines = composeRule
            .onAllNodes(hasTestTag(ScoreGaugeTestTags.REQUIRED_LINE), useUnmergedTree = true)
            .fetchSemanticsNodes()
        assertEquals(required.size, lines.size)
        composeRule.frameTexts().forEach { text ->
            lines.forEach { assertFalse("${text.string} is under a line", text.rect.overlaps(it.rect)) }
        }
    }

    private fun setGauge(score: Int, required: Int) = composeRule.setInFrame {
        ScoreGauge(score = score, required = required, modifier = Modifier.width(379.dp).testTag(GAUGE))
    }

    private fun gauge() = composeRule.onNodeWithTag(GAUGE)

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun assertPixels(vararg expected: Pair<Float, String>) {
        val window = composeRule.drawWindow()
        expected.forEach { (x, color) ->
            assertEquals("at $x", color, hexOf(gauge().pixelAt(window, x.dp, 30.dp)))
        }
    }

    private companion object {
        const val GAUGE = "gauge"
        const val FILLED = "#505672"
        const val TRACK = "#D0D5E4"
        const val LINE = "#2338DB"
    }
}
