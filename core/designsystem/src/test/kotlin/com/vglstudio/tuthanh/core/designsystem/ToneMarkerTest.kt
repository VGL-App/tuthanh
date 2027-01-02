package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneMarker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of `components.md`, section 2: one tone is drawn in a frame of 40 by 30. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ToneMarkerTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val shown = mutableStateListOf<Tone>()

    @Test
    fun oneTone_isDrawnInTheMiddle() {
        setMarker()

        // A frame of 40 by 30 is 48 by 36 in the tile, from 12 and 10.
        assertDrawn(listOf(Tone.First), "#4FC9F2", on = listOf(36f to 18.4f, 36f to 21.8f), off = listOf(36f to 22.2f))
        assertDrawn(listOf(Tone.Second), "#FFB52E", on = listOf(36f to 27.4f), off = listOf(24f to 20f))
        assertDrawn(listOf(Tone.Third), "#AC92FF", on = listOf(34.5f to 38.5f), off = listOf(36f to 20f))
        assertDrawn(listOf(Tone.Fourth), "#FF8ACB", on = listOf(36f to 27.4f), off = listOf(48f to 20f))
        assertDrawn(listOf(Tone.Neutral), "#C3C9DC", on = listOf(36f to 29.2f), off = listOf(24f to 29.2f))
    }

    @Test
    fun twoTones_areSideBySide_onTheColorOfTheFirst() {
        setMarker()

        // The two frames are 57.6 by 21.6 in the tile, from 7.2 and 17.2. The line is 5 wide, so it ends at 24.8.
        assertDrawn(
            listOf(Tone.First, Tone.Neutral),
            "#4FC9F2",
            on = listOf(21.6f to 22.2f, 21.6f to 24.5f, 50.4f to 28.7f),
            off = listOf(36f to 22.2f, 50.4f to 22.2f),
        )
    }

    @Test
    fun threeTones_areInOneRow() {
        setMarker()

        // Each frame is 19.2 by 14.4, from 7.2 and 20.8.
        assertDrawn(
            listOf(Tone.First, Tone.First, Tone.Neutral),
            "#4FC9F2",
            on = listOf(16.8f to 24.2f, 36f to 24.2f, 55.2f to 28.5f),
            off = listOf(26.4f to 24.2f, 55.2f to 23f),
        )
    }

    @Test
    fun fourTones_areTwoByTwo() {
        setMarker()

        // Each frame is 24 by 18, from 12 and 10.
        assertDrawn(
            listOf(Tone.First, Tone.Neutral, Tone.Neutral, Tone.First),
            "#4FC9F2",
            on = listOf(24f to 14.2f, 48f to 19.6f, 24f to 37.6f, 48f to 32.2f),
            off = listOf(48f to 14.2f, 24f to 32.2f),
        )
    }

    @Test
    fun withoutTones_isAPlainTile() {
        setMarker()

        val marker = composeRule.onNodeWithTag(MARKER)
        marker.assertSize(width = 72f, height = 56f)
        val window = composeRule.drawWindow()
        assertEquals("#E6E9F3", hexOf(marker.pixelAt(window, 36.dp, 28.dp)))
        assertFalse("lines", window.shows(Color(0xFF12152B), marker.rect))
    }

    private fun setMarker() = composeRule.setInFrame {
        ToneMarker(tones = shown.toList(), modifier = Modifier.testTag(MARKER))
    }

    private fun assertDrawn(
        tones: List<Tone>,
        ground: String,
        on: List<Pair<Float, Float>>,
        off: List<Pair<Float, Float>>,
    ) {
        composeRule.runOnIdle {
            shown.clear()
            shown.addAll(tones)
        }
        val window = composeRule.drawWindow()
        val marker = composeRule.onNodeWithTag(MARKER)
        marker.assertSize(width = 72f, height = 56f)
        on.forEach { (x, y) -> assertEquals("$tones at $x, $y", LINE, hexOf(marker.pixelAt(window, x.dp, y.dp))) }
        off.forEach { (x, y) -> assertEquals("$tones at $x, $y", ground, hexOf(marker.pixelAt(window, x.dp, y.dp))) }
    }

    private companion object {
        const val MARKER = "marker"
        const val LINE = "#12152B"
    }
}
