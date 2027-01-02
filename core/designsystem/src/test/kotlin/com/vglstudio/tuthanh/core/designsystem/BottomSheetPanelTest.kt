package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.BottomSheetPanel
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.StatusBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, section 3 of the files `LessonScreen_wrong-first_light.md` and `-final_light.md`. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class BottomSheetPanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var clicks = 0

    @Test
    fun withExplanation_hasTheSizesOfTheDesign() {
        composeRule.setOnGround {
            Panel("Chưa đúng, thử lại nhé") { Text(WRONG_FIRST, Modifier.testTag(BODY)) }
        }

        composeRule.onNodeWithTag(PANEL).assertSize(width = 411f, height = 184f)
        val title = composeRule.onNodeWithText("Chưa đúng, thử lại nhé")
        title.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals("title left", 52f, title.getUnclippedBoundsInRoot().left.value, 0.5f)
        assertEquals("title top", 22f, title.getUnclippedBoundsInRoot().top.value, 0.5f)
        val body = composeRule.onNodeWithTag(BODY).getUnclippedBoundsInRoot()
        assertEquals("body top", 68f, body.top.value, 0.5f)
        assertEquals("body height", 40f, body.height.value, 0.5f)
        val button = composeRule.onNodeWithTag(BUTTON).getUnclippedBoundsInRoot()
        assertEquals("button top", 124f, button.top.value, 0.5f)
        assertEquals("button width", 379f, button.width.value, 0.5f)
    }

    @Test
    fun withHanVietNote_isAsHighAsTheDesign() {
        composeRule.setOnGround {
            Panel("Chưa đúng. Đáp án: đồ vật") {
                HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật")
                Text("Từ này chỉ đồ vật.")
            }
        }

        // 280 in the design, whose last line is 22 high because of a Chinese character; this one has none.
        composeRule.onNodeWithTag(PANEL).assertSize(height = 278f)
    }

    @Test
    fun withoutExplanation_leavesNoGap() {
        composeRule.setOnGround { Panel("Chưa đúng, thử lại nhé", body = null) }

        // 184 without the 40 of the text and the 16 before it.
        composeRule.onNodeWithTag(PANEL).assertSize(height = 128f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_longContentScrolls_buttonStaysInSight() {
        composeRule.setOnGround(fontScale = 2f) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Panel("Chưa đúng. Đáp án: đồ vật") {
                    HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật", note = WRONG_FIRST)
                    Text(WRONG_FIRST + WRONG_FIRST, Modifier.testTag(BODY))
                }
            }
        }

        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithTag(PANEL).assertSize(height = 640f)
        assertButtonIsWhole(bottom = 632f)
        assertScrollsToTheLastLine()
        assertButtonIsWhole(bottom = 632f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun lineAboveTheButton_isThereUntilTheEnd() {
        composeRule.setOnGround(fontScale = 2f) {
            Panel("Chưa đúng. Đáp án: đồ vật") {
                HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật", note = WRONG_FIRST)
                Text(WRONG_FIRST + WRONG_FIRST, Modifier.testTag(BODY))
            }
        }

        assertEquals("more to read", listOf("#FFFFFF", "#D0D5E4", "#FFFFFF"), colorsAboveTheButton())
        composeRule.onNodeWithTag(BODY).performScrollTo()
        assertEquals("at the end", listOf("#FFFFFF", "#FFFFFF", "#FFFFFF"), colorsAboveTheButton())
    }

    @Test
    fun lineAboveTheButton_isNotThereWhenAllIsShown() {
        composeRule.setOnGround { Panel("Chưa đúng, thử lại nhé") { Text(WRONG_FIRST) } }

        assertEquals(listOf("#FFFFFF", "#FFFFFF", "#FFFFFF"), colorsAboveTheButton())
    }

    @Test
    fun title_keepsTheFontAndLanguageOfItsChinese() {
        composeRule.setOnGround {
            BottomSheetPanel(withTeacherInChinese("Đáp án: "), correct = false, action = {}, Modifier.testTag(PANEL))
        }

        composeRule.part(PANEL, "Đáp án: 老师").assertChineseKeepsItsStyle("老师")
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-xxhdpi")
    fun landscape_fontScale2_buttonStaysInSight() {
        composeRule.setOnGround(fontScale = 2f) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Panel("Chưa đúng. Đáp án: đồ vật") {
                    Text(WRONG_FIRST + WRONG_FIRST + WRONG_FIRST + WRONG_FIRST, Modifier.testTag(BODY))
                }
            }
        }

        composeRule.assertNoTextIsCut()
        assertButtonIsWhole(bottom = 352f)
        assertScrollsToTheLastLine()
        assertButtonIsWhole(bottom = 352f)
    }

    @Test
    fun navigationBar_isUnderTheGroundNotTheContent() {
        composeRule.setOnGround {
            Panel("Đúng", correct = true, windowInsets = WindowInsets(bottom = 24.dp), body = null)
        }

        composeRule.onNodeWithTag(PANEL).assertSize(height = 152f)
        val window = composeRule.drawWindow()
        val panel = composeRule.onNodeWithTag(PANEL)
        assertEquals("#FFFFFF", hexOf(panel.pixelAt(window, 200.dp, 150.dp)))
        assertEquals("the corner is round", "#F3F5FA", hexOf(panel.pixelAt(window, 2.dp, 2.dp)))
    }

    @Test
    fun badge_isATickOrACross() {
        composeRule.setOnGround {
            StatusBadge(correct = true, modifier = Modifier.testTag("good"), contentDescription = "Đúng")
            StatusBadge(correct = false, modifier = Modifier.testTag("bad"))
            Panel("Đúng", correct = true, body = null)
        }

        val window = composeRule.drawWindow()
        fun check(tag: String, ground: String, hasCross: Boolean) {
            val badge = composeRule.onNodeWithTag(tag)
            badge.assertSize(width = 28f, height = 28f)
            assertEquals("$tag ground", ground, hexOf(badge.pixelAt(window, 3.dp, 14.dp)))
            val ink = (4..23).sumOf { y -> (4..23).count { x -> hexOf(badge.pixelAt(window, x.dp, y.dp)) != ground } }
            assertTrue("$tag has an icon", ink > 0)
            assertEquals("$tag has a cross", hasCross, hexOf(badge.pixelAt(window, 14.dp, 14.dp)) != ground)
        }
        check("good", "#1B7438", hasCross = false)
        check("bad", "#B52A0B", hasCross = true)
        val panel = composeRule.onNodeWithTag(PANEL)
        // The badge of the panel is 16 from its side and 22 from its top.
        assertEquals("panel badge", "#1B7438", hexOf(panel.pixelAt(window, 19.dp, 36.dp)))
    }

    /** Just above, on and just below the line that starts 16 above the button, left of every text. */
    private fun colorsAboveTheButton(): List<String> {
        composeRule.waitForIdle()
        val window = composeRule.drawWindow()
        val panel = composeRule.onNodeWithTag(PANEL)
        val line = composeRule.onNodeWithTag(BUTTON).getUnclippedBoundsInRoot().top -
            panel.getUnclippedBoundsInRoot().top - 16.dp
        return listOf((-0.5).dp, 0.5.dp, 1.5.dp).map { hexOf(panel.pixelAt(window, 4.dp, line + it)) }
    }

    private fun assertScrollsToTheLastLine() {
        val text = composeRule.onNodeWithTag(BODY)
        val button = composeRule.onNodeWithTag(BUTTON).getUnclippedBoundsInRoot()
        val hidden = text.getUnclippedBoundsInRoot().bottom > button.top - 16.dp
        assertTrue("the end of the text is out of sight", hidden)
        text.performScrollTo()
        val end = text.fetchSemanticsNode().boundsInRoot.bottom / 3
        assertEquals("the last line is shown above the button", button.top.value - 16, end, 0.5f)
    }

    private fun assertButtonIsWhole(bottom: Float) {
        val button = composeRule.onNodeWithTag(BUTTON).assertIsDisplayed()
        val whole = button.getUnclippedBoundsInRoot()
        assertTrue("button height ${whole.height}", whole.height >= 51.5.dp)
        assertEquals("button bottom", bottom, whole.bottom.value, 0.5f)
        assertEquals("shown part", whole.height.value, button.fetchSemanticsNode().boundsInRoot.height / 3, 0.5f)
        val before = clicks
        button.performClick()
        assertEquals("button takes a tap", before + 1, clicks)
    }

    @Composable
    private fun Panel(
        title: String,
        correct: Boolean = false,
        windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
        body: (@Composable ColumnScope.() -> Unit)?,
    ) = BottomSheetPanel(
        title = title,
        correct = correct,
        action = { PrimaryButton("Làm lại", { clicks++ }, Modifier.testTag(BUTTON)) },
        modifier = Modifier.testTag(PANEL),
        windowInsets = windowInsets,
        body = body,
    )

    private companion object {
        const val PANEL = "panel"
        const val BODY = "body"
        const val BUTTON = "button"
        const val WRONG_FIRST = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác."
    }
}
