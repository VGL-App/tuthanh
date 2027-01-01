package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Size, colors and behaviour of [AppButton], measured against the "Bốn thanh" design (ADR-0008). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AppButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun secondary_colors() = assertColors(AppButtonStyle.Secondary, ground = "#DFE4FF", icon = "#14208A")

    /** The button has no ground of its own, so the background of the screen shows through. */
    @Test
    fun text_colors() = assertColors(AppButtonStyle.Text, ground = "#F3F5FA", icon = "#2338DB")

    @Test
    fun focus_colors() = assertColors(AppButtonStyle.Focus, ground = "#FFFFFF", icon = "#1B2CB8")

    @Test
    fun label_usesTheContentColor() {
        composeRule.setContent {
            Column {
                LABELS.forEach { label ->
                    AppTheme(darkTheme = label.dark) {
                        Ground(label.style) { AppButton(label.name, {}, label.style, Modifier.testTag(label.name)) }
                    }
                }
            }
        }

        val window = composeRule.drawWindow()
        LABELS.forEach { label ->
            val ground = hexOf(composeRule.onNodeWithTag(label.name).pixelAt(window, 8.dp, 26.dp))
            assertEquals("${label.name} ground", label.ground, ground)
            assertNotEquals("${label.name} text and ground", label.text, ground)
            val frame = composeRule.onNodeWithText(
                label.name,
                useUnmergedTree = true,
            ).fetchSemanticsNode().boundsInWindow
            val painted = (frame.left.toInt() until frame.right.toInt()).any { x ->
                (frame.top.toInt() until frame.bottom.toInt()).any { y -> hexOf(window.getPixel(x, y)) == label.text }
            }
            assertTrue("${label.name} has no pixel of color ${label.text}", painted)
        }
    }

    @Test
    fun disabled_colors_andIgnoresClick() {
        var disabledClicks = 0
        var enabledClicks = 0
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                    AppButtonStyle.entries.forEach { style ->
                        AppButton(
                            text = "Disabled",
                            onClick = { disabledClicks++ },
                            style = style,
                            modifier = Modifier.testTag(style.name),
                            enabled = false,
                            icon = painterResource(R.drawable.ic_stop_fill),
                        )
                    }
                    AppButton("Enabled", { enabledClicks++ }, AppButtonStyle.Secondary, Modifier.testTag(ENABLED))
                }
            }
        }

        val window = composeRule.drawWindow()
        val grounds = mapOf(
            AppButtonStyle.Secondary to "#DDE1EE",
            AppButtonStyle.Text to "#F3F5FA",
            AppButtonStyle.Focus to "#DDE1EE",
        )
        grounds.forEach { (style, ground) ->
            val button = composeRule.onNodeWithTag(style.name)
            assertEquals("$style ground", ground, hexOf(button.pixelAt(window, 8.dp, 26.dp)))
            assertEquals("$style icon", "#505672", hexOf(button.pixelAt(window, ICON_CENTER, 26.dp)))
            button.assertIsNotEnabled().performClick()
        }
        composeRule.onNodeWithTag(ENABLED).performClick()
        assertEquals("clicks on disabled buttons", 0, disabledClicks)
        assertEquals("clicks on the enabled button", 1, enabledClicks)
    }

    @Test
    fun size() {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Column {
                    AppButton("No icon", {}, AppButtonStyle.Secondary, Modifier.testTag("No icon"))
                    AppButton(
                        text = "With icon",
                        onClick = {},
                        style = AppButtonStyle.Secondary,
                        modifier = Modifier.testTag("With icon"),
                        icon = painterResource(R.drawable.ic_stop_fill),
                    )
                }
            }
        }

        // 16 of padding; with an icon, 24 of icon and 8 of gap more.
        mapOf("No icon" to 16f, "With icon" to 48f).forEach { (name, offset) ->
            val button = composeRule.onNodeWithTag(name)
                .assertHeightIsEqualTo(52.dp)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            val text = composeRule.onNodeWithText(name, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals(name, offset, (text.left - button.getUnclippedBoundsInRoot().left).value, 0.5f)
        }
    }

    @Test
    fun fontScale2_isNotCut() {
        val short = "Nghe chậm"
        val long = "Làm lại tất cả các câu sai của bài"
        val longWithIcon = "Nghe lại tất cả các câu sai của bài"
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = 2f)) {
                AppTheme(darkTheme = false) {
                    Column {
                        AppButton(short, {}, AppButtonStyle.Secondary, Modifier.testTag(short))
                        AppButton(long, {}, AppButtonStyle.Secondary, Modifier.testTag(long).width(200.dp))
                        AppButton(
                            text = longWithIcon,
                            onClick = {},
                            style = AppButtonStyle.Text,
                            modifier = Modifier.testTag(longWithIcon).width(200.dp),
                            icon = painterResource(R.drawable.ic_stop_fill),
                        )
                    }
                }
            }
        }

        val heights = listOf(short, long, longWithIcon).associateWith { text ->
            val bounds = composeRule.onNodeWithTag(text).getUnclippedBoundsInRoot()
            val height = (bounds.bottom - bounds.top).value
            val layout = composeRule.onNodeWithText(text, useUnmergedTree = true).textLayout()
            // The size of the layout is squeezed into the button, the paragraph keeps the height it needs.
            val needed = layout.multiParagraph.height / 3f
            assertTrue("$text needs $needed in a button of $height", needed <= height - 16f + 0.5f)
            repeat(layout.lineCount) { assertFalse("$text line $it", layout.isLineEllipsized(it)) }
            height
        }
        assertEquals("one line", 58f, heights.getValue(short), 0.5f)
        listOf(long, longWithIcon).forEach { assertTrue("$it: ${heights[it]}", heights.getValue(it) > 58.5f) }
    }

    private fun assertColors(style: AppButtonStyle, ground: String, icon: String) {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Ground(style) {
                    AppButton(
                        text = "Button",
                        onClick = {},
                        style = style,
                        modifier = Modifier.testTag(style.name),
                        icon = painterResource(R.drawable.ic_stop_fill),
                    )
                }
            }
        }

        val window = composeRule.drawWindow()
        val button = composeRule.onNodeWithTag(style.name)
        assertEquals("ground", ground, hexOf(button.pixelAt(window, 8.dp, 26.dp)))
        assertEquals("icon", icon, hexOf(button.pixelAt(window, ICON_CENTER, 26.dp)))
    }

    /** The color a button of [style] sits on in the design. */
    @Composable
    private fun Ground(style: AppButtonStyle, content: @Composable () -> Unit) {
        val focus = style == AppButtonStyle.Focus
        val color = if (focus) AppTheme.colors.focus else MaterialTheme.colorScheme.background
        Box(modifier = Modifier.background(color).padding(8.dp)) { content() }
    }

    private class Label(
        val name: String,
        val style: AppButtonStyle,
        val dark: Boolean,
        val text: String,
        val ground: String,
    )

    private companion object {
        const val ENABLED = "enabled"

        /** 16 of padding and half of the 24 dp icon. */
        val ICON_CENTER = 28.dp

        val LABELS = listOf(
            Label("Secondary light", AppButtonStyle.Secondary, dark = false, text = "#14208A", ground = "#DFE4FF"),
            Label("Secondary dark", AppButtonStyle.Secondary, dark = true, text = "#E0E4FF", ground = "#2B357F"),
            Label("Text light", AppButtonStyle.Text, dark = false, text = "#2338DB", ground = "#F3F5FA"),
            Label("Text dark", AppButtonStyle.Text, dark = true, text = "#B4BEFF", ground = "#0E1120"),
            Label("Focus light", AppButtonStyle.Focus, dark = false, text = "#1B2CB8", ground = "#FFFFFF"),
            Label("Focus dark", AppButtonStyle.Focus, dark = true, text = "#1B2CB8", ground = "#FFFFFF"),
        )
    }
}
