package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ProgressBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun filledPart_endsAtTheProgress_onAWholeTrack() {
        setBar(0.5f)

        // The bar is 200 wide and 12 high, so the filled part ends at 100.
        assertPixels(50f to FILLED, 99f to FILLED, 101f to TRACK, 103f to TRACK, 150f to TRACK)
        // The round end of the filled part lies on the track.
        assertPixels(99f to TRACK, 101f to TRACK, y = 0.5f)
    }

    @Test
    fun track_hasNoNotchNextToTheFilledPart() {
        setBar(0.5f)

        // Along the top edge, away from the ends of the bar. The ground, #F3F5FA, is lighter than both parts.
        val window = composeRule.drawWindow()
        val bar = composeRule.onNodeWithTag(BAR)
        val lightest = (20..180).maxOf { bar.pixelAt(window, it.dp, 0.5.dp) shr 16 and 0xFF }
        assertEquals("most red of any pixel", 0xD0, lightest)
    }

    @Test
    fun zero_showsOnlyTheTrack() {
        setBar(0f)

        assertFalse(composeRule.drawWindow().shows(Color(0xFF2338DB), composeRule.onNodeWithTag(BAR).rect))
        assertPixels(4f to TRACK, 196f to TRACK)
    }

    @Test
    fun partOfNothing_isZero() {
        setBar(0f / 0f)

        assertFalse(composeRule.drawWindow().shows(Color(0xFF2338DB), composeRule.onNodeWithTag(BAR).rect))
        composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo(0f, 0f..1f))
    }

    @Test
    fun hundred_showsNoTrack() {
        setBar(1f)

        assertPixels(4f to FILLED, 99f to FILLED, 196f to FILLED)
    }

    @Test
    fun rightToLeft_startsAtTheRight() {
        setBar(0.25f, LayoutDirection.Rtl)

        assertPixels(149f to TRACK, 151f to FILLED, 196f to FILLED)
    }

    @Test
    fun focusArea_isHigherThanTheBar() {
        setBar(0.5f)

        val node = composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .fetchSemanticsNode()
        assertEquals("12 and 10 on both sides, in px", 96, node.size.height)
    }

    private fun setBar(progress: Float, direction: LayoutDirection = LayoutDirection.Ltr) = composeRule.setInFrame {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Box(modifier = Modifier.padding(Spacing.lg).width(200.dp).testTag(BAR)) {
                ProgressBar(progress = { progress }, height = 12.dp)
            }
        }
    }

    private fun assertPixels(vararg expected: Pair<Float, String>, y: Float = 6f) {
        val window = composeRule.drawWindow()
        expected.forEach { (x, color) ->
            assertEquals("at $x", color, hexOf(composeRule.onNodeWithTag(BAR).pixelAt(window, x.dp, y.dp)))
        }
    }

    private companion object {
        const val BAR = "bar"
        const val FILLED = "#2338DB"
        const val TRACK = "#D0D5E4"
    }
}
