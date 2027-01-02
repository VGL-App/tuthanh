package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButtonTestTags
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val uiState = mutableStateOf<PathUiState>(PathUiState.Loading)
    private val calls = mutableListOf<String>()

    private fun show(state: PathUiState) {
        uiState.value = state
        composeRule.setContent {
            PathFrame {
                PathScreen(
                    uiState = uiState.value,
                    onRetry = { calls += "retry" },
                    onFeaturedLessonClick = { calls += "featured" },
                    onLockedLessonClick = { calls += "locked $it" },
                    onLockNoticeDismissed = { calls += "dismissed" },
                )
            }
        }
    }

    /**
     * With the clock stopped, a new state is seen only after the main thread ran, and a layout that changed waits for
     * the next frame of the window.
     */
    private fun advance(millis: Long) {
        ShadowLooper.idleMainLooper()
        composeRule.mainClock.advanceTimeBy(millis)
        ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS)
    }

    private fun change(state: PathUiState) = composeRule.runOnIdle { uiState.value = state }

    private fun lesson(id: String) = composeRule.onNodeWithTag(PathTestTags.lesson(id))

    private val buttons = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    @Test
    fun loading_saysSo_andShowsNoNumber() {
        composeRule.mainClock.autoAdvance = false
        show(PathUiState.Loading)

        composeRule.onNodeWithContentDescription("Đang tải").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.TOP_BAR).assertCountEquals(0)
    }

    @Test
    fun loadFailed_offersRetry_withoutStreakAndMinutes() {
        show(PathUiState.LoadFailed)

        composeRule.onNodeWithText("Không tải được lộ trình").assertIsDisplayed()
        composeRule.onNodeWithText("Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn.").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.TOP_BAR).assertCountEquals(0)
        composeRule.onAllNodesWithText("ngày", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("phút", substring = true).assertCountEquals(0)

        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(listOf("retry"), calls)
    }

    @Test
    fun ready_showsTodayAndTheStage() {
        show(PathUiState.Ready(DesignPath))

        composeRule.onNodeWithContentDescription("Chuỗi 5 ngày").assertIsDisplayed()
        composeRule.onNodeWithText("5 ngày", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Hôm nay 6/10 phút").assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.6f, 0f..1f))).assertIsDisplayed()
        composeRule.onNodeWithText("HSK 1 (HSK 3.0) · Chặng 2").assertIsDisplayed()
        composeRule.onNodeWithText("Hỏi và trả lời").assertIsDisplayed().assert(isHeading())
        composeRule.onNodeWithText("2/5 bài").assertIsDisplayed()
    }

    @Test
    fun pastTheGoal_minutesGrow_andTheBarIsFull() {
        show(PathUiState.Ready(DesignPath.copy(today = TodayProgress(streakDays = 0, minutes = 12, goalMinutes = 10))))

        composeRule.onNodeWithText("Hôm nay 12/10 phút").assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1f, 0f..1f))).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Chuỗi 0 ngày").assertIsDisplayed()
    }

    @Test
    fun rows_areWhereTheDesignHasThem() {
        show(PathUiState.Ready(DesignPath))

        // The design has a status bar of 24 above, which the app adds outside of the screen.
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertHeightIsEqualTo(56.dp)
        listOf("l1" to (152 to 80), "l2" to (232 to 80), "l3" to (312 to 160), "l4" to (472 to 88), "l5" to (560 to 88))
            .forEach { (id, place) ->
                lesson(id).assertTopPositionInRootIsEqualTo(place.first.dp).assertHeightIsEqualTo(place.second.dp)
            }
        // The row that skips a stage comes with a later slice, so the locked stage is 68 higher.
        lesson("p1").assertTopPositionInRootIsEqualTo(708.dp).assertHeightIsEqualTo(68.dp)
    }

    @Test
    fun segments_areFilledForPassedLessonsOnly() {
        show(PathUiState.Ready(RetakePath))

        val pixels = composeRule.pixels()
        val colors = composeRule.onAllNodesWithTag(PathTestTags.SEGMENT).fetchSemanticsNodes().map {
            val center = it.boundsInRoot.center
            pixels[center.x / 3, center.y / 3]
        }
        assertEquals(listOf(PRIMARY, PRIMARY, TRACK, TRACK, TRACK), colors)
    }

    @Test
    fun screenReader_hearsWordTitleAndState() {
        show(PathUiState.Ready(DesignPath))

        lesson("l1").assertTextEquals("学生", "xuésheng", "Tôi là học sinh", "Đã xong")
        lesson("l3").assertTextEquals("东西", "dōngxi", "Đây là cái gì?", "6 phút")
        lesson("l4").assertTextEquals("人", "rén", "Người Trung Quốc", "Xong bài 3 để mở")
        // The reason is only drawn at the top of a locked stage, so its lessons say it.
        lesson("p1").assertTextEquals("书", "shū", "Ở trường")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Xong chặng 2 để mở"))
        composeRule.onNodeWithText("Chặng 3").assertTextEquals("Chặng 3", "Xong chặng 2 để mở").assert(isHeading())
    }

    /** Else a screen reader says the Chinese characters in Vietnamese. */
    @Test
    fun chineseInALessonTitle_hasItsFontAndLanguage() {
        val title = "Chữ 人 và 口"
        val path = listOf("l1", "l3").fold(DesignPath) { path, id -> path.withLesson(id) { it.copy(title = title) } }
        show(PathUiState.Ready(path))

        listOf("l1", "l3").forEach { id ->
            val spoken = lesson(id).fetchSemanticsNode().config[SemanticsProperties.Text].single { it.text == title }
            val chinese = spoken.spanStyles
                .filter { it.item.localeList == LocaleList("zh-Hans") && it.item.fontFamily != null }
                .map { title.substring(it.start, it.end) }
            assertEquals(id, listOf("人", "口"), chinese)
        }
    }

    @Test
    fun everyLockReason_hasItsText() {
        val hints = listOf(
            LockHint.FinishLesson(3) to "Xong bài 3 để mở",
            LockHint.FinishStage(2) to "Xong chặng 2 để mở",
            LockHint.ScoreNeeded(lessonNumber = 3, neededPercent = 80) to "Cần 80% ở bài 3",
            LockHint.PaidPlan to "Có trong gói trả phí",
            LockHint.Unknown to "Chưa mở",
        )
        show(PathUiState.Ready(DesignPath))

        hints.forEach { (hint, text) ->
            val path = DesignPath.withLesson("l4") { it.copy(status = LessonStatus.Locked(hint)) }
            change(PathUiState.Ready(path))
            lesson("l4").assertTextEquals("人", "rén", "Người Trung Quốc", text)
        }
    }

    @Test
    fun lockedStage_saysWhatItsFirstLessonNeeds() {
        val paid = DesignPath.withLesson("p1") { it.copy(status = LessonStatus.Locked(LockHint.PaidPlan)) }
        show(PathUiState.Ready(paid))
        composeRule.onNodeWithText("Chặng 3").assertTextEquals("Chặng 3", "Có trong gói trả phí")

        // Never the title of a stage that is open.
        composeRule.onAllNodesWithText("Cuộc sống quanh ta").assertCountEquals(0)
    }

    @Test
    fun onlyTheNextLesson_hasAButton() {
        show(PathUiState.Ready(DesignPath))

        composeRule.onAllNodes(buttons).assertCountEquals(1)
        composeRule.onNode(buttons).assertTextEquals("Học").performClick()
        assertEquals(listOf("featured"), calls)
    }

    @Test
    fun failedLesson_hasItsScoreAndRetake() {
        show(PathUiState.Ready(RetakePath))

        lesson("l3").assertTextEquals("东西", "dōngxi", "Đây là cái gì?", "Được 69%, cần 80%")
        composeRule.onNode(buttons).assertTextEquals("Học lại")
        lesson("l4").assertTextEquals("人", "rén", "Người Trung Quốc", "Cần 80% ở bài 3")
    }

    @Test
    fun lockedLesson_canBeTapped_othersCannot() {
        val path = DesignPath.withLesson("l2") { it.copy(status = LessonStatus.Open(minutes = 4)) }
        show(PathUiState.Ready(path))

        lesson("l1").assertHasNoClickAction()
        lesson("l2").assertHasNoClickAction()
        lesson("l3").assertHasNoClickAction()
        // A screen reader says what the tap is for, not only that there is one.
        listOf("l4", "p1").forEach { id ->
            val click = lesson(id).fetchSemanticsNode().config[SemanticsActions.OnClick]
            assertEquals("Xem lý do chưa mở", click.label)
        }
        lesson("l4").assertHasClickAction().performClick()
        lesson("p1").assertHasClickAction().performClick()
        assertEquals(listOf("locked l4", "locked p1"), calls)
    }

    @Test
    fun lockNotice_isShownForAWhile_thenDismissed() {
        show(PathUiState.Ready(DesignPath))
        composeRule.mainClock.autoAdvance = false
        uiState.value = PathUiState.Ready(DesignPath, lockNotice = LockNotice("p1", LockHint.PaidPlan))
        advance(1_000)

        composeRule.onNodeWithText("Có trong gói trả phí").assertIsDisplayed()
        assertEquals(emptyList<String>(), calls)

        advance(10_000)
        assertEquals(listOf("dismissed"), calls)
        composeRule.onAllNodesWithText("Có trong gói trả phí").assertCountEquals(0)
    }

    @Test
    fun secondLockNotice_replacesTheFirst() {
        show(PathUiState.Ready(DesignPath))
        composeRule.mainClock.autoAdvance = false
        uiState.value = PathUiState.Ready(DesignPath, lockNotice = LockNotice("p1", LockHint.PaidPlan))
        advance(1_000)
        uiState.value = PathUiState.Ready(DesignPath, lockNotice = LockNotice("p2", LockHint.Unknown))
        advance(1_000)

        composeRule.onNodeWithText("Chưa mở").assertIsDisplayed()
        composeRule.onAllNodesWithText("Có trong gói trả phí").assertCountEquals(0)
        assertEquals(emptyList<String>(), calls)
    }

    @Test
    fun refreshing_aloneShowsNothing() {
        show(PathUiState.Ready(DesignPath, refreshing = true))

        lesson("l3").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
        composeRule.onAllNodesWithTag(PrimaryButtonTestTags.SPINNER, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun refreshFailed_keepsThePath_andOffersRetry() {
        show(PathUiState.Ready(DesignPath, refreshFailed = true))

        composeRule.onNodeWithText("Chưa cập nhật được lộ trình").assertIsDisplayed()
        lesson("l3").assertIsDisplayed()
        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(listOf("retry"), calls)
    }

    @Test
    fun refreshFailedAndRetrying_theButtonWaits() {
        show(PathUiState.Ready(DesignPath, refreshing = true, refreshFailed = true))

        val waits = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Đang tải")
        composeRule.onNodeWithText("Thử lại").assertIsDisplayed().assertIsNotEnabled().assert(waits).performClick()
        assertEquals(emptyList<String>(), calls)

        change(PathUiState.Ready(DesignPath, refreshFailed = true))
        val noState = SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)
        composeRule.onNodeWithText("Thử lại").assertIsEnabled().assert(noState)
    }

    /** The answer to "Thử lại" comes where the focus of a screen reader is not. */
    @Test
    fun failedOrEmptyPath_isSaidByAScreenReader() {
        val empty = PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null))
        show(PathUiState.Ready(DesignPath, refreshFailed = true))
        composeRule.onNodeWithText("Chưa cập nhật được lộ trình").assert(saidWhenItComes)

        listOf(
            PathUiState.LoadFailed to "Không tải được lộ trình",
            empty to "Chưa có bài học",
            empty.copy(refreshFailed = true) to "Không tải được lộ trình",
        ).forEach { (state, title) ->
            change(state)
            composeRule.onNodeWithText(title).assert(saidWhenItComes)
        }
    }

    private val saidWhenItComes =
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    /** The description, or else the first text, of the only part that a screen reader says when it changes. */
    private fun said(): String = composeRule.onNode(saidWhenItComes).fetchSemanticsNode().config.run {
        getOrNull(SemanticsProperties.ContentDescription)?.single() ?: this[SemanticsProperties.Text].first().text
    }

    /** What [said] is at [state] and after two more tries, and while each of them runs. */
    private fun saidInTwoTries(state: PathUiState.Ready): List<String> {
        // The button of a page without lessons has a spinner that never rests.
        composeRule.mainClock.autoAdvance = false
        return listOf(false, true, false, true, false).map { refreshing ->
            uiState.value = state.copy(refreshing = refreshing)
            advance(100)
            said()
        }
    }

    /** The same failure twice: a text that does not change in between gives a screen reader nothing new to say. */
    @Test
    fun refreshFailedAgain_changesWhatIsSaid_untilThePathIsUpdated() {
        val failed = PathUiState.Ready(DesignPath, refreshFailed = true)
        show(failed)

        val error = "Chưa cập nhật được lộ trình"
        assertEquals(listOf(error, "Đang tải", error, "Đang tải", error), saidInTwoTries(failed))
        // Only what is said changes, not what is drawn.
        uiState.value = failed.copy(refreshing = true)
        advance(100)
        composeRule.onNodeWithText(error).assertIsDisplayed()

        uiState.value = PathUiState.Ready(DesignPath)
        advance(100)
        lesson("l3").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
        composeRule.onAllNodes(saidWhenItComes).assertCountEquals(0)
    }

    @Test
    fun emptyPathAgain_changesWhatIsSaid() {
        val empty = PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null))
        show(empty)

        listOf(
            empty to "Chưa có bài học",
            empty.copy(refreshFailed = true) to "Không tải được lộ trình",
        ).forEach { (state, title) ->
            assertEquals(listOf(title, "Đang tải", title, "Đang tải", title), saidInTwoTries(state))
        }
    }

    /** As in the card of the design that has a button: it does not compete with the button of the next lesson. */
    @Test
    fun refreshFailed_theButtonIsSecondary() {
        show(PathUiState.Ready(DesignPath, refreshFailed = true))

        // Between the left side of the button and its text.
        val button = composeRule.onNodeWithText("Thử lại").fetchSemanticsNode().boundsInRoot
        assertEquals(PRIMARY_CONTAINER, composeRule.pixels()[button.left / 3 + 6f, button.center.y / 3])
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun lessonCount_inEnglish_followsTheNumberOfLessons() {
        show(PathUiState.Ready(longPath(next = 2, count = 5)))
        composeRule.onNodeWithText("1/5 lessons").assertIsDisplayed()

        change(PathUiState.Ready(longPath(next = null, count = 1)))
        composeRule.onNodeWithText("1/1 lesson").assertIsDisplayed()
    }

    @Test
    fun pathWithoutLessons_saysSo_andOffersRetry() {
        val emptyStage = DesignPath.stages.first().copy(lessons = emptyList())
        listOf(emptyList(), listOf(emptyStage)).forEachIndexed { index, stages ->
            val path = PathUiState.Ready(DesignPath.copy(stages = stages, featured = null))
            if (index == 0) show(path) else change(path)

            composeRule.onNodeWithText("Chưa có bài học").assertIsDisplayed()
            composeRule.onNodeWithText("5 ngày", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("Thử lại").performClick()
            assertEquals(index + 1, calls.size)
        }
        assertEquals(setOf("retry"), calls.toSet())
    }

    @Test
    fun pathWithoutLessons_showsARetry_andItsFailure() {
        val path = PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null))
        show(path.copy(refreshFailed = true))
        composeRule.onNodeWithText("Không tải được lộ trình").assertIsDisplayed()
        composeRule.onAllNodesWithText("Thử lại").assertCountEquals(1)

        composeRule.mainClock.autoAdvance = false
        uiState.value = path.copy(refreshing = true)
        advance(100)
        composeRule.onNodeWithText("Chưa có bài học").assertIsDisplayed()
        composeRule.onNodeWithTag(PrimaryButtonTestTags.SPINNER, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun stageWithoutLessons_isLeftOut() {
        val empty = PathStage("s9", number = 1, title = "Chặng rỗng", state = UnitState.CURRENT, lessons = emptyList())
        show(PathUiState.Ready(DesignPath.copy(stages = listOf(empty) + DesignPath.stages)))

        composeRule.onAllNodesWithText("Chặng rỗng").assertCountEquals(0)
        composeRule.onNodeWithText("Hỏi và trả lời").assertIsDisplayed()
    }

    @Test
    fun rail_isPrimaryWhereLessonsArePassed() {
        show(PathUiState.Ready(DesignPath))

        // Points on the line, in the gaps between two markers.
        val pixels = composeRule.pixels()
        assertEquals("above the first", BACKGROUND, pixels[52f, 156f])
        assertEquals("l1 to l2", PRIMARY, pixels[52f, 228f])
        assertEquals("l1 to l2", PRIMARY, pixels[52f, 238f])
        assertEquals("l2 to l3", PRIMARY, pixels[52f, 308f])
        assertEquals("in the card, above", ON_FOCUS_VARIANT, pixels[52f, 330f])
        assertEquals("in the card, below", ON_FOCUS_VARIANT, pixels[52f, 460f])
        assertEquals("l3 to l4", OUTLINE, pixels[52f, 480f])
        assertEquals("l4 to l5", OUTLINE, pixels[52f, 555f])
        assertEquals("below the last", BACKGROUND, pixels[52f, 642f])
        assertEquals("above the first of the next stage", SURFACE_VARIANT, pixels[52f, 711f])
        assertEquals("p1 to p2", OUTLINE, pixels[52f, 774f])
    }

    @Test
    fun markers_haveTheColorsOfTheirState() {
        show(PathUiState.Ready(DesignPath.withLesson("l2") { it.copy(status = LessonStatus.Open(minutes = 4)) }))

        // The tile is 56 high, in the middle of its row: its border is 27.5 above the middle, and 20 above is between
        // the border and the lines of the tones.
        fun middle(id: String) = lesson(id).fetchSemanticsNode().boundsInRoot.center.y / 3
        val pixels = composeRule.pixels()
        assertEquals("passed: second tone", "#FFB52E", pixels[30f, middle("l1") - 20f])
        assertEquals("next", "#FFFFFF", pixels[30f, middle("l3") - 20f])
        assertEquals("open, border", PRIMARY, pixels[40f, middle("l2") - 27.5f])
        assertEquals("open", "#FFFFFF", pixels[30f, middle("l2") - 20f])
        assertEquals("locked, border", OUTLINE, pixels[40f, middle("l4") - 27.5f])
        assertEquals("locked", "#FFFFFF", pixels[30f, middle("l4") - 20f])
    }

    /** With a large font the icon would stay at the top of the line. */
    @Test
    fun statusIcon_isInTheMiddleOfTheFirstLine() {
        composeRule.setContent { PathFrame(fontScale = 2f) { StillPathScreen(PathUiState.Ready(DesignPath)) } }

        val icon = composeRule.onAllNodesWithTag(PathTestTags.STATUS_ICON, useUnmergedTree = true).onFirst()
        val text = composeRule.onAllNodesWithText("Đã xong", useUnmergedTree = true).onFirst()
        val (iconMiddle, textMiddle) = listOf(icon, text).map { it.fetchSemanticsNode().boundsInRoot.center.y }
        assertEquals(textMiddle, iconMiddle, 6f)
    }

    @Test
    fun withoutTones_theMarkerIsPlain() {
        // Inside of the border and of the round corners.
        fun marker(id: String) = lesson(id).fetchSemanticsNode().boundsInRoot.let { row ->
            val top = row.center.y - 20 * 3
            androidx.compose.ui.geometry.Rect(left = 24f * 3, top = top, right = 80f * 3, bottom = top + 40 * 3)
        }
        show(PathUiState.Ready(DesignPath))
        listOf("l1", "l3", "l4").forEach { id ->
            assertEquals("$id has lines", true, composeRule.pixels().colorsIn(marker(id)).size > 1)
        }

        val plain = listOf("l1", "l3", "l4").fold(DesignPath) { path, id ->
            path.withLesson(id) { it.copy(tones = emptyList()) }
        }
        change(PathUiState.Ready(plain))
        listOf("l1", "l3", "l4").forEach { id ->
            assertEquals("$id is plain", 1, composeRule.pixels().colorsIn(marker(id)).size)
        }
        lesson("l1").assertTextEquals("学生", "xuésheng", "Tôi là học sinh", "Đã xong")
    }

    private companion object {
        const val PRIMARY = "#2338DB"
        const val PRIMARY_CONTAINER = "#DFE4FF"
        const val TRACK = "#D0D5E4"
        const val OUTLINE = "#747A96"
        const val BACKGROUND = "#F3F5FA"
        const val SURFACE_VARIANT = "#E6E9F3"
        const val ON_FOCUS_VARIANT = "#DCE1FF"
    }
}
