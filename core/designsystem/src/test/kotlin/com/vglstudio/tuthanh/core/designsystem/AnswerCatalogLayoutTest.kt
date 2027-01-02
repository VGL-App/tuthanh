package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.AnswerCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AnswerCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun answerCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { AnswerCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Bạn chọn" to 2, "Đáp án" to 2, "Đúng" to 1, "老师" to 2).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text).assertCountEquals(count)
        }
    }
}
