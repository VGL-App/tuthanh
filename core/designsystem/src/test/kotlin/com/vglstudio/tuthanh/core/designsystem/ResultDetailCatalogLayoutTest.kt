package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultDetailCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultDetailCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun resultDetailCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { ResultDetailCatalog() }

        composeRule.assertTextsFit()
        mapOf("Cần 80%" to 4, "东西" to 1, "dōng" to 1, "Điểm nói: 78%" to 1).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(count)
        }
    }
}
