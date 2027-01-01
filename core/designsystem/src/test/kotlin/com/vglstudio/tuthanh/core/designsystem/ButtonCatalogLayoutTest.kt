package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.ButtonCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ButtonCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun buttonCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { ButtonCatalog() }

        val texts = mapOf(
            "Primary" to 1,
            "Primary disabled" to 1,
            "Secondary" to 1,
            "Text" to 1,
            "Focus" to 1,
            "Disabled" to 3,
            "Pinyin" to 2,
        )
        texts.forEach { (text, count) -> composeRule.onAllNodesWithText(text).assertCountEquals(count) }
        listOf("Close", "Slow").forEach { composeRule.onAllNodesWithContentDescription(it).assertCountEquals(1) }
        composeRule.onAllNodes(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.68f, 0f..1f))).assertCountEquals(2)
    }
}
