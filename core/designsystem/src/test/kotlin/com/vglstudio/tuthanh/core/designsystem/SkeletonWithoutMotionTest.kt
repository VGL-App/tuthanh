package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.PULSE_MILLIS
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A phone with animations turned off. */

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
@OptIn(ExperimentalTestApi::class)
class SkeletonWithoutMotionTest {
    @get:Rule
    val composeRule = createComposeRule(
        effectContext = object : MotionDurationScale {
            override val scaleFactor = 0f
        },
    )

    @Test
    fun staysInItsFullColor() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setInFrame { Skeleton(modifier = Modifier.testTag("block").size(72.dp, 56.dp)) }

        val block = composeRule.onNodeWithTag("block")
        // With animations it would be faint at the start of each of these pulses.
        repeat(3) {
            composeRule.mainClock.advanceTimeBy(2L * PULSE_MILLIS)
            assertEquals("#DDE1EE", hexOf(block.pixelAt(composeRule.drawWindow(), 36.dp, 28.dp)))
        }
    }
}
