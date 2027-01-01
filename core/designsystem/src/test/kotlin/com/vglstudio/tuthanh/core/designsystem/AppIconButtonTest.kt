package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AppIconButton
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Size, color and behaviour of [AppIconButton], measured against the "Bốn thanh" design (ADR-0008). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AppIconButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun size_is48_icon_is24() {
        setButton(fontScale = 1f)
        assertSizes()
    }

    @Test
    fun fontScale2_isNotCut() {
        setButton(fontScale = 2f)
        assertSizes()
    }

    @Test
    fun readsItsDescription_andClicks() {
        var clicks = 0
        setButton(fontScale = 1f) { clicks++ }

        composeRule.onNodeWithContentDescription(DESCRIPTION)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun tint() {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                val colors = MaterialTheme.colorScheme
                val icon = painterResource(R.drawable.ic_stop_fill)
                Column(modifier = Modifier.background(colors.background)) {
                    AppIconButton(icon, "Default", {}, Modifier.testTag("default"))
                    AppIconButton(icon, "Variant", {}, Modifier.testTag("variant"), tint = colors.onSurfaceVariant)
                }
            }
        }

        val window = composeRule.drawWindow()
        mapOf("default" to "#12152B", "variant" to "#505672").forEach { (tag, color) ->
            assertEquals(tag, color, hexOf(composeRule.onNodeWithTag(tag).pixelAt(window, 24.dp, 24.dp)))
        }
    }

    private fun setButton(fontScale: Float, onClick: () -> Unit = {}) = composeRule.setContent {
        CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
            AppTheme(darkTheme = false) {
                AppIconButton(painterResource(R.drawable.ic_close), DESCRIPTION, onClick, Modifier.testTag(BUTTON))
            }
        }
    }

    private fun assertSizes() {
        composeRule.onNodeWithTag(BUTTON).assertWidthIsEqualTo(48.dp).assertHeightIsEqualTo(48.dp)
        composeRule.onNodeWithContentDescription(DESCRIPTION, useUnmergedTree = true)
            .assertWidthIsEqualTo(24.dp)
            .assertHeightIsEqualTo(24.dp)
    }

    private companion object {
        const val BUTTON = "button"
        const val DESCRIPTION = "Close"
    }
}
