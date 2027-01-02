package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.TopBarCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun topBarCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { TopBarCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Câu 6 trên 14" to 3, "Thoát bài" to 6, "Nghe" to 2, "Thử lại, Nghe" to 1).forEach { (name, count) ->
            composeRule.onAllNodesWithContentDescription(name).assertCountEquals(count)
        }
        composeRule.onAllNodesWithText("Pinyin").assertCountEquals(2)
    }
}
