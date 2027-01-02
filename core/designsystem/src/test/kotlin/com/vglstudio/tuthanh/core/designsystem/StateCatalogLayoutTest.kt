package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.StateCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class StateCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun stateCatalog_fitsFrame() {
        // The skeleton pulses forever, so the page is never idle.
        composeRule.mainClock.autoAdvance = false
        composeRule.assertCatalogPageFitsFrame { StateCatalog() }

        composeRule.assertTextsFit()
        mapOf("Thử lại" to 1, "Sắp có" to 1, "Học" to 1).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(count)
        }
    }
}
