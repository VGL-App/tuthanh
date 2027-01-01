package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.SentenceCatalog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SentenceCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sentenceCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { SentenceCatalog() }

        val parts = composeRule.spokenTexts().map { it.single().text }.drop(1) // The title of the page.
        assertEquals(
            listOf("shénme", "shénme", "shénme", "老师", "这是什么？", "你好！", "你好！", "你是老师吗？", "学生, xuésheng"),
            parts,
        )
        composeRule.onNodeWithText("老师").assertSize(width = 56f, height = 36f)
        composeRule.onNodeWithText("这是什么？").assertSize(width = 318f, height = 116f)
        val hello = composeRule.onAllNodesWithText("你好！")
        hello[0].assertSize(height = 56f)
        hello[1].assertSize(width = 88f, height = 44f)
        composeRule.onNodeWithText("你是老师吗？").assertSize(width = 120f, height = 28f)
        composeRule.onNodeWithText("学生, xuésheng").assertSize(height = 135.2f)
    }
}
