package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The page in the space that the bars of the system and the tabs leave, and what the notice does to the list. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w640dp-h891dp-xxhdpi")
class PathFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val uiState = mutableStateOf<PathUiState>(PathUiState.Loading)
    private val frame = mutableStateOf(NORMAL)
    private val fontScale = mutableStateOf(1f)

    private val content = @Composable {
        PathFrame(fontScale = fontScale.value, hanziScale = if (fontScale.value > 1f) 1.3f else 1f) {
            Box(modifier = Modifier.size(frame.value)) { StillPathScreen(uiState.value) }
        }
    }

    private fun show(path: PathContent, size: DpSize, font: Float = 1f) {
        frame.value = size
        fontScale.value = font
        uiState.value = PathUiState.Ready(path)
        composeRule.setContent(content)
        composeRule.waitForIdle()
    }

    /** As the phone does it: loads again behind the path, then fails. */
    private fun failToRefresh() {
        val ready = uiState.value as PathUiState.Ready
        listOf(ready.copy(refreshing = true), ready.copy(refreshFailed = true)).forEach {
            uiState.value = it
            composeRule.waitForIdle()
        }
    }

    private fun scrollTo(index: Int) = composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(index)

    private fun top(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    private fun heightOf(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().size.height

    private fun topInList(lessonId: String) = top(PathTestTags.lesson(lessonId)) - top(PathTestTags.LIST)

    private val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
    private val lessonButton get() = composeRule.onNode(button and hasText("Thử lại").not())

    private fun assertWholeInList(what: String, node: SemanticsNode) {
        val list = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode()
        val (top, bottom) = node.positionInRoot.y to node.positionInRoot.y + node.size.height
        val (listTop, listBottom) = list.positionInRoot.y to list.positionInRoot.y + list.size.height
        // Places are rounded to whole pixels.
        val whole = top >= listTop - 1 && bottom <= listBottom + 1
        assertTrue("$what: $top to $bottom, list: $listTop to $listBottom", whole)
    }

    private fun assertButtonWhole() = assertWholeInList("button", lessonButton.fetchSemanticsNode())

    private fun assertCardWhole(id: String) =
        assertWholeInList("card", composeRule.onNodeWithTag(PathTestTags.lesson(id)).fetchSemanticsNode())

    /** What must hold in every frame, however low. */
    private fun assertUsableWithNotice(size: DpSize, font: Float) {
        show(RetakePath, size, font)
        failToRefresh()

        val listHeight = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode().size.height / 3
        assertTrue("list is $listHeight dp high", listHeight >= 96)
        // Header and 5 lessons, then header, 2 lessons and end of the locked stage.
        repeat(10) { index ->
            scrollTo(index)
            composeRule.assertTextsFit()
        }
        scrollTo(3)
        lessonButton.performScrollTo()
        assertButtonWhole()

        // The reader of another lesson stays there.
        uiState.value = PathUiState.Ready(longPath(next = 20))
        composeRule.waitForIdle()
        scrollTo(3)
        val before = topInList("l3")
        failToRefresh()
        assertEquals(before, topInList("l3"), 1f)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        composeRule.waitForIdle()
        assertEquals(before, topInList("l3"), 1f)
    }

    @Test
    fun smallPhone_largestText_keepsRoomForTheList() {
        assertUsableWithNotice(SMALL, font = 2f)
    }

    @Test
    fun landscape_keepsRoomForTheList() {
        assertUsableWithNotice(LANDSCAPE, font = 1f)
    }

    @Test
    fun landscape_largestText_keepsRoomForTheList() {
        assertUsableWithNotice(LANDSCAPE, font = 2f)
    }

    @Test
    fun halfAScreen_largestText_keepsRoomForTheList() {
        assertUsableWithNotice(HALF, font = 2f)
    }

    @Test
    fun notice_isBelowTheTopBar_whenThereIsRoom() {
        show(DesignPath, NORMAL)
        failToRefresh()

        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.REFRESH_NOTICE).assertIsDisplayed()
        assertTrue(top(PathTestTags.TOP_BAR) < top(PathTestTags.REFRESH_NOTICE))
        assertTrue(top(PathTestTags.REFRESH_NOTICE) < top(PathTestTags.LIST))
    }

    @Test
    fun notice_takesThePlaceOfTheTopBar_inALowFrame() {
        show(longPath(next = 20), LANDSCAPE)
        failToRefresh()

        // In view while the list is far from its start.
        composeRule.onNodeWithTag(PathTestTags.REFRESH_NOTICE).assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.TOP_BAR).assertCountEquals(0)

        uiState.value = PathUiState.Ready(longPath(next = 20))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
    }

    @Test
    fun notice_isTheStartOfTheList_inTheLowestFrame() {
        show(longPath(next = null), HALF, font = 2f)
        failToRefresh()

        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.REFRESH_NOTICE).assertIsDisplayed()
        scrollTo(5)
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
    }

    @Test
    fun nextLessonInView_staysWhole_whenTheNoticeComes() {
        // Lesson 8 ends at 96 + 7 * 80 + 160 = 816 in a list of 835, so the notice would cover the end of it.
        show(longPath(next = 8), NORMAL)
        assertCardWhole("l8")
        assertEquals(96f + 7 * 80, topInList("l8") / 3, 1f)

        failToRefresh()
        assertCardWhole("l8")
        assertButtonWhole()
    }

    @Test
    fun nextLessonInView_staysWhole_whenTheNoticeComes_largestText() {
        show(longPath(next = 12), NORMAL, font = 2f)
        // To the end of the list, where the notice takes its room.
        val list = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode().size.height
        val card = composeRule.onNodeWithTag(PathTestTags.lesson("l12")).fetchSemanticsNode().size.height
        scrollBy(topInList("l12") - (list - card))
        assertCardWhole("l12")

        failToRefresh()
        assertCardWhole("l12")
        assertButtonWhole()
    }

    @Test
    fun button_staysInView_whenTheCardIsHigherThanTheList() {
        show(longPath(next = 12), LANDSCAPE, font = 2f)
        // No farther than needed: the ground below the button stays out of view.
        lessonButton.performScrollTo()
        assertButtonWhole()
        val before = heightOf(PathTestTags.LIST)

        failToRefresh()
        val list = heightOf(PathTestTags.LIST)
        val card = heightOf(PathTestTags.lesson("l12"))
        assertTrue("list: $before, with the notice $list, card: $card", list < before && list < card)
        assertButtonWhole()
    }

    /** The path is updated and has a new next lesson: the notice goes, and the card of that lesson comes, at once. */
    private fun updateTo(next: Int) {
        uiState.value = PathUiState.Ready(longPath(next = next))
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
    }

    @Test
    fun newNextLesson_isWhole_whenTheNoticeGoes() {
        show(longPath(next = 12), NORMAL)
        failToRefresh()

        updateTo(next = 20)
        assertCardWhole("l20")
        assertButtonWhole()
    }

    /** The row was in view, so the scroll to the new card and the one that keeps its button in view both run. */
    @Test
    fun newNextLesson_hasItsButtonInView_whenTheNoticeGoes_andTheCardIsHigherThanTheList() {
        show(longPath(next = 12), LANDSCAPE, font = 2f)
        failToRefresh()
        scrollTo(13)
        assertCardWhole("l13")

        updateTo(next = 13)
        val list = heightOf(PathTestTags.LIST)
        val card = heightOf(PathTestTags.lesson("l13"))
        assertTrue("list: $list, card: $card", list < card)
        assertButtonWhole()
    }

    /** From the portrait frame to the landscape one and back, as the same composition and as a new one. */
    @Test
    fun turningThePhone_keepsThePlace_andTheButtonIsReached() {
        val tester = StateRestorationTester(composeRule)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        tester.setContent(content)
        composeRule.waitForIdle()
        scrollTo(3)
        val before = topInList("l3")

        listOf(WIDE, NORMAL).forEach { size ->
            frame.value = size
            composeRule.waitForIdle()
            assertEquals(before, topInList("l3"), 1f)
        }
        frame.value = WIDE
        tester.emulateSavedInstanceStateRestore()
        assertEquals(before, topInList("l3"), 1f)

        scrollTo(20)
        lessonButton.performScrollTo()
        assertButtonWhole()
    }

    private fun scrollBy(pixels: Float) {
        val scroll = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode()
            .config[SemanticsActions.ScrollBy].action!!
        composeRule.runOnUiThread { scroll(0f, pixels) }
        composeRule.waitForIdle()
    }

    private companion object {
        /** 411 x 891 without the bar at the top and the tabs, as good as. */
        val NORMAL = DpSize(411.dp, 891.dp)

        /** 360 x 640 without the bar at the top (24) and the tabs (80). */
        val SMALL = DpSize(360.dp, 536.dp)
        val WIDE = DpSize(640.dp, 360.dp)

        /** [WIDE] without the bar at the top and the tabs. */
        val LANDSCAPE = DpSize(640.dp, 256.dp)

        /** Two apps below each other. */
        val HALF = DpSize(360.dp, 300.dp)
    }
}
