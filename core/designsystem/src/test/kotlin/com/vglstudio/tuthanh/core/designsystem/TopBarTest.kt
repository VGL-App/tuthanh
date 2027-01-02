package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AppChipTestTags
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.TopBar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `LessonScreen_correct_light.md`, section 3, in the frame 411 wide. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lessonTopBar_isWhereTheDesignHasIt() {
        composeRule.setOnGround { LessonTopBar(6, 14, {}, true, {}, Modifier.testTag(BAR)) }

        composeRule.onNodeWithTag(BAR).assertHeightIsEqualTo(56.dp)
        val exit = composeRule.onNodeWithContentDescription("Thoát bài").getUnclippedBoundsInRoot()
        assertEquals("exit", 4f, exit.left.value, 0.5f)
        val progress = composeRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(6f / 14, 0f..1f)), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals("progress left", 56f, progress.left.value, 0.5f)
        assertEquals("progress width", 201f, progress.width.value, 1f)
        val chip = composeRule
            .onNodeWithTag(AppChipTestTags.CONTAINER, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals("chip left", 309f, chip.left.value, 1f)
        assertEquals("chip right", 395f, chip.right.value, 0.5f)
    }

    @Test
    fun lessonTopBar_isReadInWords() {
        composeRule.setOnGround { LessonTopBar(6, 14, {}, true, {}) }

        composeRule.onNodeWithContentDescription("Câu 6 trên 14").assertExists()
        composeRule.onAllNodesWithText("6/14").assertCountEquals(0)
        composeRule.onAllNodesWithText("6/14", useUnmergedTree = true).assertCountEquals(1)
        composeRule.onNode(isToggleable()).assertIsOn()
    }

    @Test
    fun lessonTopBar_withoutPinyinSwitch() {
        composeRule.setOnGround {
            LessonTopBar(6, 14, {}, null, {})
            LessonTopBar(7, 14, {}, false, {})
        }

        composeRule.onAllNodesWithText("Pinyin").assertCountEquals(1)
    }

    @Test
    fun lessonTopBar_callsBack() {
        val calls = mutableListOf<Any>()
        composeRule.setOnGround { LessonTopBar(6, 14, { calls += "exit" }, false, { calls += it }) }

        composeRule.onNodeWithContentDescription("Thoát bài").performClick()
        composeRule.onNodeWithText("Pinyin").performClick()
        assertEquals(listOf("exit", true), calls)
    }

    @Test
    fun lessonTopBar_noQuestions_isEmpty() {
        composeRule.setOnGround { LessonTopBar(0, 0, {}, null, {}) }

        composeRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0f, 0f..1f)), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun lessonTopBar_fontScale2_keepsAProgressBar() {
        composeRule.setOnGround(fontScale = 2f) { LessonTopBar(13, 14, {}, true, {}) }

        assertTextsAreWhole(composeRule.allDrawnTexts(), holder = Rect(0f, 0f, 1080f, 1920f))
        val progress = composeRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(13f / 14, 0f..1f)), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue("progress is ${progress.width} wide", progress.width >= 48.dp)
    }

    @Test
    fun topBar_isWhereTheDesignHasIt() {
        composeRule.setOnGround { TopBar("Đây là cái gì?", {}, Modifier.testTag(BAR)) }

        composeRule.onNodeWithTag(BAR).assertHeightIsEqualTo(56.dp)
        val title = composeRule.onNodeWithText("Đây là cái gì?")
        title.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals("title left", 56f, title.getUnclippedBoundsInRoot().left.value, 0.5f)
    }

    @Test
    fun topBar_otherNavigationAndActions() {
        var back = 0
        composeRule.setOnGround {
            TopBar(
                title = "Tên bài",
                onNavigate = { back++ },
                navigationIcon = painterResource(R.drawable.ic_history),
                navigationDescription = "Quay lại",
            ) { Text("Nộp bài", Modifier.width(80.dp)) }
        }

        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, back)
        assertEquals(395f, composeRule.onNodeWithText("Nộp bài").getUnclippedBoundsInRoot().right.value, 0.5f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun topBar_fontScale2_longTitleWraps() {
        composeRule.setOnGround(fontScale = 2f) {
            TopBar("Một tên bài rất dài, phải xuống dòng", {}, Modifier.testTag(BAR))
        }

        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithTag(BAR).assertHeightIsAtLeast(80.dp)
    }

    private companion object {
        const val BAR = "bar"
    }
}
