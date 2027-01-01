package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.IconCatalog
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class IconCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun iconCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { IconCatalog() }

        assertEquals(16, DESIGN_ICONS.size)
        DESIGN_ICONS.forEach { (name, _) -> composeRule.onNodeWithText(name).assertExists() }
    }
}
