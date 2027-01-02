package com.vglstudio.tuthanh.feature.path

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

internal fun item(
    number: Int,
    status: LessonStatus,
    title: String = "Bài số $number",
    hanzi: String = "东西",
    pinyin: String = "dōngxi",
    tones: List<Int> = listOf(1, 5),
    id: String = "l$number",
) = PathLessonItem(id, number, title, hanzi, pinyin, tones, status)

internal fun lockedAfter(lessonNumber: Int) = LessonStatus.Locked(LockHint.FinishLesson(lessonNumber))

/** Stage 2 and the locked stage 3 of `PathScreen_default`. In slice 1 the next lesson was not started yet. */
internal val DesignPath = PathContent(
    today = TodayProgress(streakDays = 5, minutes = 6, goalMinutes = 10),
    courseTitle = "HSK 1 (HSK 3.0)",
    stages = listOf(
        PathStage(
            id = "s2",
            number = 2,
            title = "Hỏi và trả lời",
            state = UnitState.CURRENT,
            lessons = listOf(
                item(1, LessonStatus.Done, "Tôi là học sinh", "学生", "xuésheng", listOf(2, 5)),
                item(2, LessonStatus.Done, "Bạn là giáo viên à?", "老师", "lǎoshī", listOf(3, 1)),
                item(3, LessonStatus.Open(minutes = 6), "Đây là cái gì?"),
                item(4, lockedAfter(3), "Người Trung Quốc", "人", "rén", listOf(2)),
                item(5, lockedAfter(4), "Hỏi về đồ vật", "什么", "shénme", listOf(2, 5)),
            ),
        ),
        PathStage(
            id = "s3",
            number = 3,
            title = "Cuộc sống quanh ta",
            state = UnitState.LOCKED,
            lessons = listOf(
                item(1, LessonStatus.Locked(LockHint.FinishStage(2)), "Ở trường", "书", "shū", listOf(1), id = "p1"),
                item(2, LessonStatus.Locked(LockHint.FinishStage(2)), "To và nhỏ", "大", "dà", listOf(4), id = "p2"),
            ),
        ),
    ),
    featured = FeaturedLesson("l3", LessonAction.START),
)

/** [DesignPath] with the next lesson failed once. */
internal val RetakePath = DesignPath.withLesson("l3") {
    it.copy(status = LessonStatus.NotPassed(scorePercent = 69, neededPercent = 80))
}.withLesson("l4") {
    it.copy(status = LessonStatus.Locked(LockHint.ScoreNeeded(lessonNumber = 3, neededPercent = 80)))
}.copy(featured = FeaturedLesson("l3", LessonAction.RETAKE))

/** One stage of [count] lessons; those before [next] are passed, those after it locked. */
internal fun longPath(next: Int?, count: Int = 30) = PathContent(
    today = DesignPath.today,
    courseTitle = DesignPath.courseTitle,
    stages = listOf(
        PathStage(
            id = "s1",
            number = 1,
            title = "Chặng dài",
            state = UnitState.CURRENT,
            lessons = (1..count).map { number ->
                when {
                    next == null || number < next -> item(number, LessonStatus.Done)
                    number == next -> item(number, LessonStatus.Open(minutes = 6))
                    else -> item(number, lockedAfter(number - 1))
                }
            },
        ),
    ),
    featured = next?.let { FeaturedLesson("l$it", LessonAction.START) },
)

internal fun PathContent.withLesson(id: String, change: (PathLessonItem) -> PathLessonItem) = copy(
    stages = stages.map { stage ->
        stage.copy(lessons = stage.lessons.map { if (it.id == id) change(it) else it })
    },
)

/** What the screen is drawn in. xxhdpi has 3 pixels for each dp. */
@Composable
internal fun PathFrame(
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    hanziScale: Float = 1f,
    content: @Composable () -> Unit,
) = CompositionLocalProvider(
    LocalDensity provides Density(density = 3f, fontScale = fontScale),
    LocalHanziScale provides hanziScale,
) { AppTheme(darkTheme = darkTheme, content = content) }

@Composable
internal fun StillPathScreen(uiState: PathUiState) = PathScreen(
    uiState = uiState,
    onRetry = {},
    onFeaturedLessonClick = {},
    onLockedLessonClick = {},
    onLockNoticeDismissed = {},
)

/** The window as it is drawn. Points are in dp from its top left corner. */
internal class Pixels(private val bitmap: Bitmap) {
    operator fun get(x: Float, y: Float): String =
        String.format("#%06X", bitmap.getPixel((x * 3).toInt(), (y * 3).toInt()) and 0xFFFFFF)

    /** Every color inside [bounds], which is in pixels. */
    fun colorsIn(bounds: Rect): Set<Int> = buildSet {
        for (x in bounds.left.toInt() until bounds.right.toInt()) {
            for (y in bounds.top.toInt() until bounds.bottom.toInt()) add(bitmap.getPixel(x, y))
        }
    }
}

internal fun ComposeContentTestRule.pixels(): Pixels {
    waitForIdle()
    val view = (this as AndroidComposeTestRule<*, *>).activity.let { (it as ComponentActivity).window.decorView }
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    runOnUiThread { view.draw(Canvas(bitmap).apply { drawColor(Color.WHITE) }) }
    return Pixels(bitmap)
}

/** [only], or every text in view, is whole, and no two of them overlap. */
internal fun ComposeContentTestRule.assertTextsFit(only: String? = null) {
    val matcher = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
    // A text without any height is not out of view, but squeezed to nothing.
    val texts = onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes()
        .filter { it.layoutInfo.isPlaced && (it.boundsInRoot.height > 0 || it.size.height == 0) }
        .filter { only == null || it.name == only }
    val frameWidth = onRoot().fetchSemanticsNode().size.width
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("${node.name} is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        val needed = layout.multiParagraph.intrinsics.run {
            if (layout.lineCount == 1) maxIntrinsicWidth else minIntrinsicWidth
        }
        assertTrue("${node.name} needs $needed px, has ${node.size.width}", needed <= node.size.width)
        val left = node.positionInRoot.x
        assertTrue("${node.name} leaves the frame", left >= 0f && left + node.size.width <= frameWidth)
    }
    texts.forEachIndexed { index, node ->
        texts.drop(index + 1).forEach { other ->
            assertFalse("${node.name} and ${other.name} overlap", node.boundsInRoot.overlaps(other.boundsInRoot))
        }
    }
}

private val SemanticsNode.name: String get() = config.getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()
