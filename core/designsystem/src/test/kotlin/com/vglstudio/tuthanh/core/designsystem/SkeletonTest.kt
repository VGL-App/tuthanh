package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.PULSE_MILLIS
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class SkeletonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun size_isThatOfTheCaller_and16HighByDefault() {
        setBlocks()

        composeRule.onNodeWithTag(LINE).assertSize(width = 116f, height = 16f)
        composeRule.onNodeWithTag(MARKER).assertSize(width = 72f, height = 56f)
    }

    @Test
    fun pulsesForever_withinItsOwnColor() {
        setBlocks()

        // #DDE1EE on #F3F5FA: half of it at the start of each pulse, all of it in the middle.
        val reds = List(5) { step ->
            if (step > 0) composeRule.mainClock.advanceTimeBy(PULSE_MILLIS.toLong())
            composeRule.onNodeWithTag(MARKER).pixelAt(composeRule.drawWindow(), 36.dp, 28.dp) shr 16 and 0xFF
        }
        listOf(0, 2, 4).forEach { assertTrue("faint at $it of $reds", reds[it] >= 0xE6) }
        listOf(1, 3).forEach { assertTrue("full at $it of $reds", reds[it] <= 0xDF) }
    }

    @Test
    fun blockOfTheDefaultHeight_isDrawnToItsEdges() {
        setBlocks()
        composeRule.mainClock.advanceTimeBy(PULSE_MILLIS.toLong())

        val window = composeRule.drawWindow()
        listOf(1f, 8f, 15f).forEach { y ->
            val red = composeRule.onNodeWithTag(LINE).pixelAt(window, 58.dp, y.dp) shr 16 and 0xFF
            assertTrue("$red at $y", red <= 0xDF)
        }
    }

    @Test
    fun isNotRead() {
        setBlocks()

        listOf(LINE, MARKER).forEach { tag ->
            val config = composeRule.onNodeWithTag(tag).fetchSemanticsNode().config
            assertEquals("only the tag of the test", listOf(SemanticsProperties.TestTag), config.map { it.key })
        }
    }

    private fun setBlocks() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setInFrame {
            Skeleton(modifier = Modifier.testTag(LINE).width(116.dp))
            Skeleton(modifier = Modifier.testTag(MARKER).size(72.dp, 56.dp), radius = 16.dp)
        }
        composeRule.mainClock.advanceTimeByFrame()
    }

    private companion object {
        const val LINE = "line"
        const val MARKER = "marker"
    }
}
