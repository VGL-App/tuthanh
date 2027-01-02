package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/** Where the list is, on a path that is longer than the screen. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathScrollTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val uiState = mutableStateOf<PathUiState>(PathUiState.Loading)
    private val fontScale = mutableStateOf(1f)
    private val hanziScale = mutableStateOf(1f)

    private val content = @androidx.compose.runtime.Composable {
        PathFrame(fontScale = fontScale.value, hanziScale = hanziScale.value) { StillPathScreen(uiState.value) }
    }

    /** From the skeleton to [state], as on the phone. */
    private fun load(state: PathUiState) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent(content)
        composeRule.mainClock.advanceTimeByFrame()
        change(state)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    private fun change(state: PathUiState) {
        uiState.value = state
        composeRule.mainClock.advanceTimeBy(100)
    }

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().let { node ->
        node.positionInRoot.y to node.positionInRoot.y + node.size.height
    }

    private fun assertInTheMiddle(lessonId: String) {
        val (listTop, listBottom) = bounds(PathTestTags.LIST)
        val (top, bottom) = bounds(PathTestTags.lesson(lessonId))
        assertEquals((listTop + listBottom) / 2, (top + bottom) / 2, 2f)
    }

    private val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    @Test
    fun loadedPath_scrollsToTheNextLesson() {
        load(PathUiState.Ready(longPath(next = 20)))

        assertInTheMiddle("l20")
        composeRule.onNode(button).assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
    }

    @Test
    fun nextLessonInView_doesNotScroll() {
        // Lesson 6 starts at 96 + 5 * 80 = 496 in a list of 835, which could scroll it up to the middle.
        load(PathUiState.Ready(longPath(next = 6)))

        composeRule.onNode(button).assertIsDisplayed()
        composeRule.onNodeWithText("Chặng dài").assertIsDisplayed()
    }

    @Test
    fun nextLessonPartlyInView_scrolls() {
        // Lesson 9 starts at 96 + 8 * 80 = 736 in the list, so its 160 end below the 835 of the list.
        load(PathUiState.Ready(longPath(next = 9)))

        assertInTheMiddle("l9")
    }

    @Test
    fun withoutNextLesson_staysAtTheTop() {
        load(PathUiState.Ready(longPath(next = null)))

        composeRule.onNodeWithText("Chặng dài").assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.lesson("l1")).assertIsDisplayed()
        composeRule.onAllNodes(button).assertCountEquals(0)
    }

    @Test
    fun refreshWithTheSameLesson_keepsThePlace() {
        load(PathUiState.Ready(longPath(next = 20)))
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(3)

        val sameLesson = longPath(next = 20).copy(today = TodayProgress(streakDays = 6, minutes = 8, goalMinutes = 10))
        change(PathUiState.Ready(sameLesson))

        composeRule.onNodeWithTag(PathTestTags.lesson("l3")).assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.lesson("l20")).assertCountEquals(0)
    }

    @Test
    fun newNextLesson_isScrolledTo() {
        load(PathUiState.Ready(longPath(next = 12)))
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(0)

        change(PathUiState.Ready(longPath(next = 13)))

        assertInTheMiddle("l13")
    }

    @Test
    fun turningThePhone_keepsThePlace() {
        val tester = StateRestorationTester(composeRule)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        tester.setContent(content)
        composeRule.waitForIdle()
        assertInTheMiddle("l20")
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(3)
        val before = bounds(PathTestTags.lesson("l3"))

        tester.emulateSavedInstanceStateRestore()

        assertEquals(before, bounds(PathTestTags.lesson("l3")))
    }

    /** KB-12: the smallest screen, the largest font of Android and the largest Chinese characters of the app. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun largestText_isWholeOnTheSmallestScreen() = assertLargestTextFits()

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun largestText_isWholeOnTheSmallestScreen_inEnglish() = assertLargestTextFits()

    private fun assertLargestTextFits() {
        fontScale.value = 2f
        hanziScale.value = 1.3f
        load(PathUiState.LoadFailed)
        composeRule.assertTextsFit()
        change(PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null)))
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.assertTextsFit()

        change(PathUiState.Ready(RetakePath, refreshFailed = true))
        composeRule.onNodeWithTag(PathTestTags.lesson("l3")).assertIsDisplayed()
        // Header and 5 lessons, then header, 2 lessons and end of the locked stage.
        repeat(10) { index ->
            composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(index)
            composeRule.assertTextsFit()
        }
    }

    /** The reason lies over the list, so only its own text is looked at. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun lockReason_largestText_isWholeOnTheSmallestScreen() {
        fontScale.value = 2f
        load(PathUiState.Ready(DesignPath))
        composeRule.mainClock.autoAdvance = false
        uiState.value =
            PathUiState.Ready(DesignPath, lockNotice = LockNotice("l4", LockHint.ScoreNeeded(3, neededPercent = 80)))
        ShadowLooper.idleMainLooper()
        composeRule.mainClock.advanceTimeBy(1_000)
        ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS)

        composeRule.onNodeWithText("Cần 80% ở bài 3").assertIsDisplayed()
        composeRule.assertTextsFit(only = "Cần 80% ở bài 3")
    }

    /** The finger wins over the scroll to the new lesson, which must not come later instead. */
    @Test
    fun newNextLesson_whileTheFingerScrolls_isNotScrolledToLater() {
        val tester = StateRestorationTester(composeRule)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        tester.setContent(content)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(3)

        composeRule.onNodeWithTag(PathTestTags.LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -150f))
        }
        uiState.value = PathUiState.Ready(longPath(next = 21))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PathTestTags.LIST).performTouchInput {
            advanceEventTime(500)
            up()
        }
        composeRule.waitForIdle()
        val before = bounds(PathTestTags.lesson("l5"))

        tester.emulateSavedInstanceStateRestore()

        assertEquals(before, bounds(PathTestTags.lesson("l5")))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun smallestScreen_hasTheButtonInView() {
        load(PathUiState.Ready(DesignPath))

        val (_, listBottom) = bounds(PathTestTags.LIST)
        val (_, cardBottom) = bounds(PathTestTags.lesson("l3"))
        composeRule.onNode(button).assertIsDisplayed()
        assertTrue("card ends at $cardBottom, list at $listBottom", cardBottom <= listBottom)
    }
}
