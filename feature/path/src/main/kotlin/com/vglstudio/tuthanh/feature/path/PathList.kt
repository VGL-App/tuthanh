package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** One row of the list. */
private sealed interface PathRow {
    data class Header(val stage: PathStage) : PathRow

    data class Peek(val stage: PathStage) : PathRow

    data class Lesson(val lesson: PathLessonItem, val rail: Rail, val inLockedStage: Boolean) : PathRow

    /** Ground below the last lesson of a locked stage. */
    data object PeekEnd : PathRow
}

/** True when no stage has a lesson: a list would be a blank page. */
internal val PathContent.isEmpty: Boolean get() = stages.all { it.lessons.isEmpty() }

/**
 * The stages of the course below each other, scrolled to the lesson to learn next. [notice] is part of the first row
 * when [noticePlace] is [NoticePlace.InList]: as a row of its own it would move the learner to another lesson.
 */
@Composable
internal fun PathList(
    path: PathContent,
    noticePlace: NoticePlace?,
    notice: @Composable () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember(path.stages) { path.stages.filter { it.lessons.isNotEmpty() }.flatMap { it.rows() } }
    val featured = path.featured
    val listState = rememberLazyListState()
    if (featured != null) {
        val index = rows.indexOfFirst { it is PathRow.Lesson && it.lesson.id == featured.lessonId }
        ScrollToFeatured(listState, featured.lessonId, index)
        KeepButtonInView(listState, index, noticePlace)
    }
    // No keys: the same id twice in an answer of the server would crash the list.
    LazyColumn(modifier = modifier.testTag(PathTestTags.LIST), state = listState) {
        itemsIndexed(rows, contentType = { _, row -> row::class }) { index, row ->
            if (index == 0 && noticePlace == NoticePlace.InList) notice()
            when (row) {
                is PathRow.Header -> StageHeader(courseTitle = path.courseTitle, stage = row.stage)

                is PathRow.Peek -> StagePeek(stage = row.stage)

                is PathRow.Lesson -> if (featured != null && row.lesson.id == featured.lessonId) {
                    FeaturedMilestone(row.lesson, featured.action, row.rail, onClick = onFeaturedLessonClick)
                } else {
                    Milestone(
                        lesson = row.lesson,
                        rail = row.rail,
                        inLockedStage = row.inLockedStage,
                        onLockedClick = { onLockedLessonClick(row.lesson.id) },
                    )
                }

                PathRow.PeekEnd -> Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Spacing.sm)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        }
    }
}

private fun PathStage.rows(): List<PathRow> {
    val locked = state == UnitState.LOCKED
    val lessonRows = lessons.mapIndexed { index, lesson ->
        val rail = Rail(
            above = lessons.getOrNull(index - 1)?.railPart ?: RailPart.None,
            below = if (index == lessons.lastIndex) RailPart.None else lesson.railPart,
        )
        PathRow.Lesson(lesson, rail, inLockedStage = locked)
    }
    return if (locked) {
        listOf(PathRow.Peek(this)) + lessonRows + PathRow.PeekEnd
    } else {
        listOf(PathRow.Header(this)) + lessonRows
    }
}

/** The line from this lesson to the next one. */
private val PathLessonItem.railPart: RailPart
    get() = if (status == LessonStatus.Done) RailPart.Done else RailPart.Todo

/**
 * Scrolls once for each lesson that becomes the next one. Turning the phone, or coming back with the same lesson
 * next, keeps the place where the learner was.
 */
@Composable
private fun ScrollToFeatured(listState: LazyListState, lessonId: String, index: Int) {
    var shownLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(lessonId) {
        if (lessonId == shownLessonId || index < 0) return@LaunchedEffect
        // The rows of this path are measured before the next frame.
        withFrameNanos {}
        // First, because a finger on the list ends the scroll, and this effect with it. It must not come later instead.
        shownLessonId = lessonId
        listState.showWhole(index)
    }
}

/**
 * The notice takes room from the list when it comes, moves or goes. When that hides the button of the next lesson,
 * scrolls as far as needed, which also leaves the card whole when it fits. Without the button in view before, the
 * learner looks at something else and stays there.
 */
@Composable
private fun KeepButtonInView(listState: LazyListState, index: Int, noticePlace: NoticePlace?) {
    val belowButton = with(LocalDensity.current) { FeaturedPadding.roundToPx() }
    // The list is not measured with its new height yet.
    val wasInView = remember(noticePlace) {
        Snapshot.withoutReadObservation { listState.showsEndOf(index, except = belowButton) }
    }
    LaunchedEffect(noticePlace) {
        if (!wasInView) return@LaunchedEffect
        withFrameNanos {}
        if (listState.showsEndOf(index)) return@LaunchedEffect
        listState.scrollToItem(index)
        val size = listState.item(index)?.size ?: return@LaunchedEffect
        listState.scrollToItem(index, size - listState.layoutInfo.viewportEndOffset)
    }
}

private fun LazyListState.item(index: Int) = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }

/** The button is at the end of the card, with only its padding below. [except] is how much may be out of view. */
private fun LazyListState.showsEndOf(index: Int, except: Int = 0): Boolean =
    item(index)?.let { it.offset + it.size - except <= layoutInfo.viewportEndOffset } ?: false

/** Does nothing when all of the item is in view. Else puts it in the middle, or at the top when it is too high. */
private suspend fun LazyListState.showWhole(index: Int) {
    val now = item(index)
    if (now != null && now.offset >= 0 && now.offset + now.size <= layoutInfo.viewportEndOffset) return
    scrollToItem(index)
    val free = layoutInfo.viewportEndOffset - (item(index)?.size ?: return)
    if (free > 0) scrollToItem(index, -free / 2)
}
