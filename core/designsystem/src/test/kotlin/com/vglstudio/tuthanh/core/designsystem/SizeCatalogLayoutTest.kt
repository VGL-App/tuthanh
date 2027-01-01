package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.CATALOG_RADIUS_TAG
import com.vglstudio.tuthanh.core.designsystem.catalog.SizeCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SizeCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sizeCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { SizeCatalog() }

        val values = Radius.all + StrokeWidth.all + Sizes.all
        assertEquals(5 + 3 + 38, values.size)
        values.forEach { (name, value) ->
            composeRule.onNodeWithText("$name ${value.value.toInt()}").assertExists()
        }
    }

    /** A row that does not fit the width of the frame squeezes its last boxes. */
    @Test
    fun sizeCatalog_boxesKeepTheirSize() {
        composeRule.assertCatalogPageFitsFrame { SizeCatalog() }

        val boxes = composeRule.onAllNodesWithTag(CATALOG_RADIUS_TAG).assertCountEquals(5)
        repeat(5) { index -> boxes[index].assertWidthIsEqualTo(64.dp).assertHeightIsEqualTo(64.dp) }
    }
}
