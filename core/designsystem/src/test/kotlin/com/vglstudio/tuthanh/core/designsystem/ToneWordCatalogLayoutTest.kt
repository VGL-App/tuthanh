package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.CATALOG_CONTOUR_TAG
import com.vglstudio.tuthanh.core.designsystem.catalog.ToneWordCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneWordCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun toneWordCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { ToneWordCatalog() }

        val contours = composeRule.onAllNodesWithTag(CATALOG_CONTOUR_TAG).assertCountEquals(5)
        repeat(5) { contours[it].assertSize(width = 62.6f, height = 24f) }
        val display = composeRule.onAllNodesWithText("东西, dōngxi").assertCountEquals(2)
        display[0].assertSize(width = 288f, height = 236.7f)
        display[1].assertSize(width = 204f, height = 160f)
        composeRule.onAllNodesWithText("老师, lǎoshī").assertCountEquals(1)[0].assertSize(width = 152f, height = 116f)
        val small = composeRule.onAllNodesWithText("你好, nǐhǎo").assertCountEquals(2)
        small[0].assertSize(height = 56f)
        small[1].assertSize(width = 68f, height = 44f)
    }
}
