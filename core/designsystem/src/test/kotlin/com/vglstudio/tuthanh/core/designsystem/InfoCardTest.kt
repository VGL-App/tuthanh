package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.SpeakingScoreCard
import com.vglstudio.tuthanh.core.designsystem.catalog.SubmitErrorCard
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class InfoCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun card_isWhereTheDesignHasIt_andIsReadAsOne() {
        composeRule.setInFrame { SpeakingScoreCard(modifier = Modifier.testTag(CARD)) }

        composeRule.onNodeWithTag(CARD).assertSize(height = 76f)
        val title = composeRule.frameText("Điểm nói: 78%").getUnclippedBoundsInRoot()
        assertEquals("title left", 60f, title.left.value, 0.5f)
        assertEquals("title top", 16f, title.top.value, 0.5f)
        composeRule
            .onNode(hasText("Điểm nói: 78%"))
            .assert(hasText(PLAIN_DETAIL))
    }

    @Test
    fun errorCard_isWhereTheDesignHasIt() {
        composeRule.setInFrame {
            SubmitErrorCard(modifier = Modifier.padding(horizontal = Spacing.md).testTag(CARD))
        }

        // The detail needs two lines in the width of the design.
        composeRule.onNodeWithTag(CARD).assertSize(width = 379f, height = 96f)
        assertEquals("detail top", 40f, composeRule.frameText(ERROR_DETAIL).getUnclippedBoundsInRoot().top.value, 0.5f)
    }

    @Test
    fun plainAndError_haveTheirOwnColors() {
        composeRule.setInFrame {
            SpeakingScoreCard(modifier = Modifier.testTag(CARD))
            SubmitErrorCard(modifier = Modifier.testTag(ERROR_CARD))
        }

        assertColors(CARD, "#FFFFFF", icon = 0xFF12152B, "Điểm nói: 78%" to 0xFF12152B, PLAIN_DETAIL to 0xFF505672)
        assertColors(
            ERROR_CARD,
            "#FFE6DE",
            icon = 0xFF7F1B04,
            "Chưa gửi được kết quả" to 0xFF7F1B04,
            ERROR_DETAIL to 0xFF7F1B04,
        )
    }

    @Test
    fun withoutDetail_leavesNoGap() {
        composeRule.setInFrame {
            InfoCard(
                icon = painterResource(R.drawable.ic_history),
                title = "7 từ đến hạn",
                modifier = Modifier.testTag(CARD),
            )
        }

        // The icon is 32 high, higher than the one line of text.
        composeRule.onNodeWithTag(CARD).assertSize(height = 64f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_textsFit() {
        composeRule.setInFrame(fontScale = 2f) {
            SpeakingScoreCard()
            SubmitErrorCard()
        }

        composeRule.assertTextsFit()
    }

    /** Each part shows its own color and none of the other text colors. */
    private fun assertColors(tag: String, ground: String, icon: Long, vararg texts: Pair<String, Long>) {
        val window = composeRule.drawWindow()
        val card = composeRule.onNodeWithTag(tag)
        assertEquals("ground of $tag", ground, hexOf(card.pixelAt(window, 200.dp, 8.dp)))
        // The icon is 32 wide, after the padding of 16.
        val iconArea = card.rect.run { Rect(left + 48f, top, left + 144f, bottom) }
        val parts = texts.map { (text, color) -> Triple(text, composeRule.frameText(text).rect, color) }
        (parts + Triple("icon of $tag", iconArea, icon)).forEach { (name, area, color) ->
            val shown = TextColors.filter { window.shows(Color(it), area) }
            assertEquals(name, listOf(color), shown)
        }
    }

    private companion object {
        const val CARD = "card"
        const val ERROR_CARD = "error card"
        const val PLAIN_DETAIL = "3 câu nói, không tính vào điểm bài"
        const val ERROR_DETAIL = "Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở."

        /** onBackground, onSurfaceVariant, onErrorContainer. */
        val TextColors = listOf(0xFF12152B, 0xFF505672, 0xFF7F1B04)
    }
}
