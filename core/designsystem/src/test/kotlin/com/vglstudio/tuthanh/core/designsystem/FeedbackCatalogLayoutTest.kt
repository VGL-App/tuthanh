package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.FeedbackCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feedbackCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { FeedbackCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Hán Việt" to 1, "Hán Việt lệch nghĩa" to 1, "Tiếp tục" to 2, "Làm lại" to 1).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text).assertCountEquals(count)
        }
    }
}
