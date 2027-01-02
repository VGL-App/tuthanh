package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun resultCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { ResultCatalog() }

        composeRule.assertTextsFit()
        listOf("Đạt bài 3", "Cần thêm 11%", "Cần 80%", "Chưa gửi được kết quả").forEach { text ->
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(1)
        }
    }
}
