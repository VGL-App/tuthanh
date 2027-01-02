package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.PathErrorMessage
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `PathScreen_error_light.md`, section 3, from the top of the message at 294. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class StateMessageTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun error_isWhereTheDesignHasIt() {
        composeRule.setInFrame { PathErrorMessage(modifier = Modifier.testTag(MESSAGE)) }

        composeRule.onNodeWithTag(MESSAGE).assertSize(width = 411f, height = 296f)
        assertEquals("title", 128f, top("Không tải được lộ trình"), 0.5f)
        assertEquals("message", 164f, top("Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn."), 0.5f)
        val button = composeRule.onNode(hasClickAction()).getUnclippedBoundsInRoot()
        assertEquals("button top", 212f, button.top.value, 0.5f)
        assertEquals("button left, as wide as its text", 163f, button.left.value, 1.5f)
        assertEquals("button right", 247f, button.right.value, 1.5f)
    }

    @Test
    fun withoutAction_leavesNoGap() {
        composeRule.setInFrame { Notice(modifier = Modifier.testTag(MESSAGE)) }

        // As LessonScreen_error_light, which has its button at the bottom of the screen.
        composeRule.onNodeWithTag(MESSAGE).assertSize(height = 220f)
    }

    @Test
    fun errorAndNotice_haveTheirOwnColor() {
        composeRule.setInFrame {
            PathErrorMessage(modifier = Modifier.testTag(MESSAGE))
            Notice(modifier = Modifier.testTag(NOTICE))
        }

        val window = composeRule.drawWindow()
        mapOf(MESSAGE to "#FFE6DE", NOTICE to "#DFE4FF").forEach { (tag, color) ->
            assertEquals(tag, color, hexOf(composeRule.onNodeWithTag(tag).pixelAt(window, 205.5.dp, 40.dp)))
        }
    }

    @Test
    fun title_isTheHeading_andTheActionTakesTaps() {
        var taps = 0
        composeRule.setInFrame {
            StateMessage(
                icon = painterResource(R.drawable.ic_cloud_off),
                title = "Không tải được lộ trình",
                message = "Máy chủ chưa trả lời.",
                action = { PrimaryButton(text = "Thử lại", onClick = { taps++ }) },
            )
        }

        composeRule.onNode(isHeading()).assert(hasText("Không tải được lộ trình"))
        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(1, taps)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_textsFit() {
        composeRule.setInFrame(fontScale = 2f) { PathErrorMessage() }

        composeRule.assertTextsFit()
    }

    @Composable
    private fun Notice(modifier: Modifier) {
        StateMessage(
            icon = painterResource(R.drawable.ic_history),
            title = "Sắp có",
            message = "Phần ôn tập đang được làm.",
            modifier = modifier,
            style = StateMessageStyle.Notice,
        )
    }

    private fun top(text: String): Float = composeRule.frameText(text).getUnclippedBoundsInRoot().top.value

    private companion object {
        const val MESSAGE = "message"
        const val NOTICE = "notice"
    }
}
