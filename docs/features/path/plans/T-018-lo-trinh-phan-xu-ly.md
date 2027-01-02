---
ticket: T-018
title: Lộ trình, phần xử lý
status: approved
version: 1
risk_score: 5
risk_level: medium
token_estimate: 5M
blocking_points: []
run_order:
reviewer: AI theo ADR-1008
cross_reviewer:
approved_at: 2027-01-02
lane:
---

# PLAN T-018: LỘ TRÌNH, PHẦN XỬ LÝ

## 1. Tóm tắt

Viết `PathViewModel` và các trạng thái của trang Học: tải lộ trình từ `PathRepository`, đổi model của máy chủ thành dữ liệu sẵn để vẽ, tải lại khi người học quay về, giữ lộ trình cũ khi tải lại lỗi, và trả lý do khi chạm bài khóa. Bài nổi bật và trạng thái khóa lấy nguyên từ máy chủ. Chưa có màn hình nào; T-019 vẽ các trạng thái này. Kiểm bằng unit test trên JVM, không cần Robolectric.

Plan viết theo nhánh chính sau khi T-003 merge (T-001 đã merge). T-004 merge trước hay sau đều được.

## 2. Hiểu yêu cầu

Ticket xử lý phần lát 1 của các kịch bản sau trong `features/path/spec.md`:

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-1, khung chờ | Khi lộ trình đang tải thì thấy khung chờ | `PathUiState.Loading`. Chỉ hiện khi chưa có lộ trình nào để giữ lại |
| KB-1, đã tải | Chuỗi ngày, số phút, tên khóa, số và tên chặng, "2/5 bài" | `PathContent`. Chỉ bài `passed` được đếm; bài `failed`, `skipped` không đếm |
| KB-1, bài nổi bật | Một bài duy nhất, theo máy chủ | Bài ở `currentLessonId` của khóa `lastStudiedCourseId`; khóa đó `null` thì của khóa kia |
| KB-1, nút | "Học lại" kèm "Được 69%, cần 80%", còn lại là "Học" | `failed` thì học lại, còn lại là học. "Gửi lại", "Học tiếp" thuộc lát 2 |
| KB-1, dòng bài | "Đã xong", số phút, hoặc điều kiện để mở | `LessonStatus`, `LockHint`. Điểm làm tròn xuống theo spec `lesson`, mục 9. Ô mốc của thiết kế vẽ thanh từng âm tiết: `tones`, rỗng thì không vẽ |
| KB-1, quá mục tiêu | "12/10 phút", thanh đầy | Số phút giữ nguyên, `goalProgress` tối đa là 1 |
| KB-1, người mới | Chuỗi 0 ngày, 0 phút | Số 0 do máy chủ trả thì hiện; khác với chưa tải được (KB-7) |
| KB-1, mất mạng | Có mạng lại thì trang tự tải tiếp | Nghe `NetworkStatus.recovered` của `:core:network`, không đọc trạng thái mạng (ADR-0024) |
| KB-3, vào bài | Bấm nút của bài nổi bật thì vào thẳng bài | ViewModel đưa mã bài vào `openLessonId`; màn điều hướng rồi báo đã mở |
| KB-3, quay về | Học xong quay về thì lộ trình cập nhật | Mỗi lần màn hiện lại là một lần tải, lộ trình cũ còn trên màn trong lúc tải |
| KB-3, chưa cập nhật được | Lộ trình cũ vẫn hiện, kèm dòng báo và nút thử lại | `refreshFailed`, không chuyển sang màn lỗi |
| Lát 1, mục 9 | Chạm bài khóa thì hiện lý do ngắn, ví dụ "Học xong bài 3 để mở" | `LockNotice`; không bao giờ đặt `openLessonId` |
| KB-7 | Lỗi ở lần tải đầu, "Thử lại" hiện khung chờ rồi tải lại; ẩn chuỗi ngày và số phút | `PathUiState.LoadFailed` không mang số nào, nên màn không thể hiện số 0 hay số đoán |

Để lại cho ticket khác, đúng phạm vi ticket ghi: bốn tab bấm được khi đang tải hay lỗi (T-020), tự cuộn (T-019), chạm bài đã xong, "Học tiếp", hai khóa trên một trang, bảng lý do khóa (lát 2), hai tiêu chí của KB-1: người mới được xếp vào chặng 3 thì chặng 1 và 2 ghi "Đã vượt", mọi bài trong đó mở; có gói và đã xong mọi bài hiện có thì trang nói đã học hết và có lối sang Ôn tập (lát 2), thẻ mời gói (lát 4), từ đến hạn (lát 3).

Thiết kế tham chiếu: `features/path/design/README.md`, mục 2.1, 2.3 và 4, để biết màn cần dữ liệu gì. Plan này không vẽ màn nào.

ADR liên quan: ADR-1001 (mục 7), ADR-0001, ADR-0003, ADR-0019, ADR-0024, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Mọi file nằm ở gói `com.vglstudio.tuthanh.feature.path`. Không đổi `feature/path/build.gradle.kts`: T-001 đã khai `:core:api` và `:core:network`, convention plugin khai `:core:logging`.

**Bước 1 (commit test).** Bốn file test ở mục 4, cùng phần khung để test biên dịch được:

- `PathUiState.kt` đủ như bước 2.
- `PathContentMapper.kt` chỉ có `internal fun LearningPath.toContent(): PathContent? = null` và `internal fun PathContent.lockNoticeOf(lessonId: String): LockNotice? = null`.
- `PathViewModel.kt` có đúng hàm tạo, các hàm công khai và `companion object` (`LOG_TAG`, test có đọc) của bước 4, `uiState` luôn là `Loading`, mọi hàm có thân rỗng, không có khối `init`.

**Bước 2. Trạng thái.** `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathUiState.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.UnitState

/** Everything the Learn tab needs to draw itself. */
sealed interface PathUiState {
    /** No path yet and a load is running, or about to run. */
    data object Loading : PathUiState

    /** No path could be loaded so far. It carries no number, so the screen cannot show a streak (spec path, KB-7). */
    data object LoadFailed : PathUiState

    /**
     * [refreshing] is true while the path is loaded again behind [path]. [refreshFailed] is true from a failed refresh
     * until a successful one, also while retrying. [lockNotice] answers a tap on a locked lesson until
     * [PathViewModel.onLockNoticeDismissed]. [openLessonId] is a lesson to open now: the route navigates, then calls
     * [PathViewModel.onLessonOpened].
     */
    data class Ready(
        val path: PathContent,
        val refreshing: Boolean = false,
        val refreshFailed: Boolean = false,
        val lockNotice: LockNotice? = null,
        val openLessonId: String? = null,
    ) : PathUiState
}

/** One course. [featured] is null when the server names no lesson to learn next, for example when all are passed. */
data class PathContent(
    val today: TodayProgress,
    val courseTitle: String,
    val stages: List<PathStage>,
    val featured: FeaturedLesson?,
)

data class TodayProgress(val streakDays: Int, val minutes: Int, val goalMinutes: Int) {
    /** 0 to 1. Stays full past the goal, while [minutes] keeps growing. */
    val goalProgress: Float
        get() = if (goalMinutes > 0) (minutes.toFloat() / goalMinutes).coerceIn(0f, 1f) else 0f
}

/** [number] counts from 1 in the course. */
data class PathStage(
    val id: String,
    val number: Int,
    val title: String,
    val state: UnitState,
    val lessons: List<PathLessonItem>,
) {
    /** Lessons passed. A lesson that was failed, or skipped with its stage, does not count. */
    val doneCount: Int get() = lessons.count { it.status == LessonStatus.Done }
}

data class PathLessonItem(
    val id: String,
    /** Counts from 1 in the stage. */
    val number: Int,
    val title: String,
    val hanzi: String,
    val pinyin: String,
    /** Tone, 1 to 5, of each syllable of [hanzi]. Empty when the server sent none: then no tone is drawn. */
    val tones: List<Int>,
    val status: LessonStatus,
)

sealed interface LessonStatus {
    data object Done : LessonStatus

    data class Open(val minutes: Int) : LessonStatus

    /** Percents as shown: the score is rounded down and the needed score up, so a failed lesson never looks passed. */
    data class NotPassed(val scorePercent: Int, val neededPercent: Int) : LessonStatus

    data class Locked(val hint: LockHint) : LessonStatus
}

/** What opens a locked lesson. Numbers are those of [PathLessonItem.number] and [PathStage.number]. */
sealed interface LockHint {
    data class FinishLesson(val lessonNumber: Int) : LockHint

    data class FinishStage(val stageNumber: Int) : LockHint

    data class ScoreNeeded(val lessonNumber: Int, val neededPercent: Int) : LockHint

    data object PaidPlan : LockHint

    /** Locked, but the server gave no reason this app version can explain. */
    data object Unknown : LockHint
}

/** The only lesson with a button. Its row is the [PathLessonItem] with the same id. */
data class FeaturedLesson(val lessonId: String, val action: LessonAction)

enum class LessonAction { START, RETAKE }

data class LockNotice(val lessonId: String, val hint: LockHint)
```

**Bước 3. Đổi model thành nội dung màn.** Hàm thuần, không log, không giữ trạng thái. `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathContentMapper.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.UnitState
import kotlin.math.ceil
import kotlin.math.floor

/**
 * The course with the lesson to learn next, as the server says: the course studied last, or the other one when that
 * course has no lesson left. Nothing is unlocked or chosen here. Null when the path has no course at all.
 */
internal fun LearningPath.toContent(): PathContent? {
    val lastStudiedFirst = courses.sortedByDescending { it.id == lastStudiedCourseId }
    val course = lastStudiedFirst.firstOrNull { it.currentLessonId != null } ?: lastStudiedFirst.firstOrNull()
    if (course == null) return null
    return PathContent(
        today = TodayProgress(streakDays = streakDays, minutes = minutesToday, goalMinutes = dailyGoalMinutes),
        courseTitle = course.title,
        stages = course.units.mapIndexed { index, unit -> unit.toStage(index) },
        featured = course.featuredLesson(),
    )
}

/** Null unless the lesson is locked. */
internal fun PathContent.lockNoticeOf(lessonId: String): LockNotice? {
    val lesson = stages.flatMap { it.lessons }.firstOrNull { it.id == lessonId }
    val status = lesson?.status as? LessonStatus.Locked ?: return null
    return LockNotice(lessonId, status.hint)
}

/** A locked lesson is never featured, even if the server names it: its button would open a locked lesson. */
private fun Course.featuredLesson(): FeaturedLesson? {
    val lesson = units.flatMap { it.lessons }.firstOrNull { it.id == currentLessonId }
    if (lesson == null || lesson.state == LessonState.LOCKED) return null
    val action = if (lesson.state == LessonState.FAILED) LessonAction.RETAKE else LessonAction.START
    return FeaturedLesson(lesson.id, action)
}

private fun PathUnit.toStage(stageIndex: Int): PathStage = PathStage(
    id = id,
    number = stageIndex + 1,
    title = title,
    state = state,
    lessons = lessons.mapIndexed { index, lesson ->
        PathLessonItem(
            id = lesson.id,
            number = index + 1,
            title = lesson.title,
            hanzi = lesson.mainHanzi,
            pinyin = lesson.mainPinyin,
            tones = lesson.mainTones,
            status = statusOf(lesson, index, stageIndex),
        )
    },
)

private fun PathUnit.statusOf(lesson: PathLesson, index: Int, stageIndex: Int): LessonStatus = when (lesson.state) {
    LessonState.PASSED -> LessonStatus.Done
    LessonState.AVAILABLE, LessonState.SKIPPED -> LessonStatus.Open(lesson.estimatedMinutes)
    LessonState.FAILED -> lesson.failedStatus()
    LessonState.LOCKED -> LessonStatus.Locked(lockHintOf(lesson, index, stageIndex))
}

/** A failed lesson may have no score, when the server refused every scored question: then only its length is shown. */
private fun PathLesson.failedStatus(): LessonStatus {
    val score = bestScore ?: return LessonStatus.Open(estimatedMinutes)
    return LessonStatus.NotPassed(scorePercent = floor(score).toInt(), neededPercent = neededPercent)
}

private val PathLesson.neededPercent: Int get() = ceil(passScore).toInt()

/** The needed score is the one of the lesson before, not of the locked lesson. */
private fun PathUnit.lockHintOf(lesson: PathLesson, index: Int, stageIndex: Int): LockHint {
    val previous = lessons.getOrNull(index - 1)
    val opensWithStage = stageIndex > 0 && (previous == null || state == UnitState.LOCKED)
    return when {
        lesson.lockReason == LockReason.PREMIUM -> LockHint.PaidPlan
        lesson.lockReason == null || lesson.lockReason == LockReason.OTHER -> LockHint.Unknown
        opensWithStage -> LockHint.FinishStage(stageIndex)
        previous == null -> LockHint.Unknown
        lesson.lockReason == LockReason.SCORE_TOO_LOW -> LockHint.ScoreNeeded(index, previous.neededPercent)
        else -> LockHint.FinishLesson(index)
    }
}
```

`stageIndex` và `index` đếm từ 0, nên chúng cũng là số của chặng trước và bài trước khi đếm từ 1.

**Bước 4. ViewModel.** `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathViewModel.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The Learn tab (spec path, KB-1, KB-3, KB-7). The path always comes from the server and is never stored: each time
 * the screen comes back, it is loaded again behind the one on screen. One load at a time; a new one replaces the one
 * still running, so an answer asked for before a lesson was finished never covers a newer one.
 *
 * Being offline is shown by the dialog of :app (ADR-0024). This class only loads again once the network is back.
 */
@HiltViewModel
class PathViewModel @Inject constructor(
    private val repository: PathRepository,
    networkStatus: NetworkStatus,
    private val logger: AppLogger,
) : ViewModel() {
    private val _uiState = MutableStateFlow<PathUiState>(PathUiState.Loading)
    val uiState: StateFlow<PathUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private val isLoading: Boolean get() = loadJob?.isActive == true

    init {
        viewModelScope.launch { networkStatus.recovered.collect { onNetworkBack() } }
    }

    /** Call each time the screen starts, the first time too: nothing is loaded before. */
    fun onScreenStarted() {
        // A request the route did not get to must not open a lesson on a later visit.
        updateReady { it.copy(openLessonId = null) }
        // The first load is still running: nothing on screen could have changed it since.
        if (_uiState.value is PathUiState.Loading && isLoading) return
        load()
    }

    fun onRetry() {
        if (!isLoading) load()
    }

    fun onFeaturedLessonClick() {
        updateReady { ready ->
            val featured = ready.path.featured ?: return@updateReady ready
            logger.info(LOG_TAG, "Opening the featured lesson: ${featured.action}")
            // The learner leaves for the lesson: the reason must not be there again on the way back.
            ready.copy(openLessonId = featured.lessonId, lockNotice = null)
        }
    }

    /** The route has navigated to [PathUiState.Ready.openLessonId]. */
    fun onLessonOpened() = updateReady { it.copy(openLessonId = null) }

    /** Only explains why the lesson is locked. Does nothing for a lesson that is not locked. */
    fun onLockedLessonClick(lessonId: String) {
        updateReady { ready ->
            val notice = ready.path.lockNoticeOf(lessonId) ?: return@updateReady ready
            logger.info(LOG_TAG, "Locked lesson tapped")
            ready.copy(lockNotice = notice)
        }
    }

    fun onLockNoticeDismissed() = updateReady { it.copy(lockNotice = null) }

    /** Loads again only if something is missing: a failed load, or one that may be stuck on the lost connection. */
    private fun onNetworkBack() {
        val state = _uiState.value
        val failed = state is PathUiState.LoadFailed || (state is PathUiState.Ready && state.refreshFailed)
        if (failed || isLoading) load()
    }

    private fun load() {
        loadJob?.cancel()
        _uiState.update { state ->
            if (state is PathUiState.Ready) state.copy(refreshing = true) else PathUiState.Loading
        }
        loadJob = viewModelScope.launch {
            when (val result = repository.loadPath()) {
                is ApiResult.Success -> showPath(result.value)
                is ApiResult.Failure -> showFailure(result.error)
            }
        }
    }

    private fun showPath(path: LearningPath) {
        val content = path.toContent()
        if (content == null) {
            showFailure(ApiError.InvalidResponse)
            return
        }
        logger.info(LOG_TAG, "Path loaded: stages=${content.stages.size} next=${content.featured?.action ?: "none"}")
        val previous = _uiState.value as? PathUiState.Ready
        _uiState.value = PathUiState.Ready(
            path = content,
            // Same lesson, reason of the new path; gone if the lesson is open now.
            lockNotice = previous?.lockNotice?.let { content.lockNoticeOf(it.lessonId) },
            openLessonId = previous?.openLessonId,
        )
    }

    private fun showFailure(error: ApiError) {
        val state = _uiState.value
        logger.warn(LOG_TAG, "Path load failed: ${error.logName()} keepsOldPath=${state is PathUiState.Ready}")
        _uiState.value = when (state) {
            is PathUiState.Ready -> state.copy(refreshing = false, refreshFailed = true)
            else -> PathUiState.LoadFailed
        }
    }

    private fun updateReady(change: (PathUiState.Ready) -> PathUiState.Ready) {
        val state = _uiState.value
        if (state is PathUiState.Ready) _uiState.value = change(state)
    }

    internal companion object {
        const val LOG_TAG = "Path"
    }
}

/** Written out because R8 renames the classes in release builds. */
private fun ApiError.logName(): String = when (this) {
    ApiError.Network -> "network"
    is ApiError.Server -> "server code=$code"
    ApiError.InvalidResponse -> "invalid_response"
    ApiError.NoServer -> "no_server"
}
```

Mọi hàm của ViewModel và mọi coroutine của `viewModelScope` chạy trên luồng chính, nên `loadJob` và việc đọc rồi ghi `_uiState` không cần khóa.

**Các chỗ đã chốt:**

- **Một trạng thái lỗi cho mọi loại lỗi.** Mất mạng, máy chủ lỗi, câu trả lời không đọc được, chưa có máy chủ, và lộ trình không có khóa nào đều cho `LoadFailed` ở lần đầu, hay `refreshFailed` ở lần sau. Thiết kế chỉ có một lời ("Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn."). Loại lỗi ghi trong log. Lúc mất mạng thì popup chung của `:app` phủ lên trên.
- **`NoServer` chỉ gặp ở production**, nơi `feature_path_enabled` tắt nên màn không mở. Lỡ mở thì thấy màn lỗi, app không dừng.
- **Khi nào tải.** Lần đầu và mọi lần màn hiện lại (`onScreenStarted`); "Thử lại"; có mạng lại mà lần tải gần nhất lỗi hay còn đang chạy. Lộ trình đang đúng thì có mạng lại không tải thêm.
- **Không có hai lời gọi song song.** Quay về khi lần tải trước còn chạy thì hủy lần đó, vì câu trả lời của nó có thể được tính trước khi bài vừa xong được ghi. Ngoại lệ là lần tải đầu: chưa có lộ trình thì chưa vào bài được, nên xoay máy lúc này không tải lại. "Thử lại" bấm nhiều lần chỉ tính lần đầu.
- **Xoay máy khi đã có lộ trình** cũng gọi `onScreenStarted`, nên có một lần tải lặng. Chấp nhận: màn không nhấp nháy, và nhờ vậy không phải phân biệt xoay máy với quay về.
- **Mở bài và báo lý do là trạng thái, không phải `Channel`.** Màn dựng lại đúng lúc đó không làm mất hay lặp việc; bấm đúp trước khi màn kịp mở cũng chỉ ra một yêu cầu. Yêu cầu mở bài còn sót lại bị xóa khi màn hiện lại. Lý do khóa thì giữ qua xoay máy và qua lần tải lại bị lỗi, và lát 2 mở bảng từ chính trường này; bấm bài nổi bật thì lý do mất, để học xong quay về không còn thấy nó.
- **Chạm bài khóa không vào bài:** chỉ `onFeaturedLessonClick` đặt `openLessonId`, và bài khóa không bao giờ là bài nổi bật.
- **Bài của chặng khóa** báo "Xong chặng 2 để mở" chứ không "Xong bài 1 để mở", vì bài 1 của chặng đó cũng đang khóa. Bài đầu của một chặng cũng vậy, vì bài trước nó nằm ở chặng khác.
- **Ngưỡng ở "Cần 80% ở bài 3"** là `passScore` của bài 3, không phải của bài đang khóa.
- **ViewModel không nhận `FeatureFlags` và `Analytics`**, khác mẫu `:feature:sample`. Hai cờ do T-020 xét ở `:app` (màn nào mở, có vào bài không); đọc thêm ở đây thì một cờ có hai nơi xử lý. Spec `path` mục 6 chỉ có hai sự kiện của bài thi vượt, không có sự kiện nào cho trang Học.

**Cho ticket sau:**

- T-019 gọi `onScreenStarted()` từ `LifecycleStartEffect` trong `PathRoute`, không gọi từ `LaunchedEffect`: quay về từ bài học phải tải lại. Plan của T-019 phải có test cho chỗ nối này, gồm cả đưa màn ra nền rồi trở lại.
- T-019 mở bài bằng `LaunchedEffect(openLessonId)`: gọi hàm điều hướng rồi gọi `onLessonOpened()`. Cú chạm của nút bọc trong `dropUnlessResumed`, để chạm thêm lúc đang chuyển màn không sinh yêu cầu mới.
- T-019, chữ: `FinishLesson` dùng `path_lesson_unlock_previous`, `FinishStage` dùng `path_stage_unlock`, `ScoreNeeded` dùng `path_lesson_unlock_score`, `PaidPlan` dùng `path_lesson_premium`. `Unknown` chưa có chữ trong thiết kế: T-019 thêm khóa `path_lesson_locked`, "Chưa mở" (câu hỏi 4).
- T-019, ô mốc: vẽ đường thanh theo `PathLessonItem.tones`, mỗi âm tiết một số, 5 là thanh nhẹ. `tones` rỗng thì vẽ ô không có đường thanh, không tự suy thanh từ `pinyin`; cần một test cho trường hợp này.
- T-019: dòng báo hiện theo `refreshFailed`, nút của nó ở trạng thái chờ khi `refreshing`. `refreshing` một mình thì không vẽ gì.
- T-019: `featured` là `null` gặp được ngay trên staging, sau khi đạt cả hai bài mẫu của T-004. Lát 1 chưa có thẻ cho trường hợp này, nên màn vẽ danh sách không có nút và không tự cuộn.
- T-020: đích bài học mở với `launchSingleTop`. Cần test chạm bài khóa không vào bài ở mức cả app, và mở thử bản staging release: đó là lần đầu có lối tới code đọc JSON (plan T-004, mục 4.1).
- T-015, T-016: bấm "Về lộ trình" khi kết quả chưa gửi xong thì lộ trình có thể tải xong trước khi máy chủ ghi kết quả, và giữ nội dung cũ tới lần màn hiện lại sau. Hai ticket đã ghi cách giải quyết (câu hỏi 3). T-015: lượt gửi chạy tiếp khi rời màn kết quả, xong thì phát tín hiệu kết quả đã ghi ở một chỗ trong core, plan T-015 chọn chỗ. T-020: nối tín hiệu đó vào `PathViewModel` để lộ trình tải lại, kèm test.
- Ticket làm backend thật: giới hạn độ dài mã lỗi của máy chủ trong log. `logName()` ghi nguyên `ApiError.Server.code`; ở lát 1 mã này chỉ đến từ máy chủ giả.

**Quay lui.** Revert PR: chưa màn nào dùng ViewModel này, không có dữ liệu trên máy.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathUiState.kt` | Bước 2 |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathContentMapper.kt` | Khung ở bước 1, code ở bước 3 |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathViewModel.kt` | Khung ở bước 1, code ở bước 4 |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/MainDispatcherRule.kt` | Mục 4, như của `:feature:sample` |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathSamples.kt` | Mục 4, lộ trình mẫu cho test |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathContentMapperTest.kt` | Mục 4 |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathViewModelTest.kt` | Mục 4 |

Không sửa: `feature/path/build.gradle.kts`, `core/`, `app/`, `gradle/libs.versions.toml`.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: `feature_path_enabled` đã có (T-001), do T-020 xét ở `:app`. ViewModel không đọc cờ
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm. Spec không có sự kiện cho trang Học
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. Code dùng `:core:api`, `:core:network`, `:core:logging`, Hilt và coroutines mà module đã khai

### 3.4. Phương án dự phòng

Không có. Lỗi biên dịch hay ktlint thì sửa tại chỗ (ADR-0051, L5).

### 3.5. Hành vi đã có bị đổi

Không có. Plan chỉ tạo file Kotlin mới trong module chưa có code. `scripts/existing-tests.py` không báo test nào phải xem.

## 4. Kiểm thử

Repository trong test là bản tự viết, trả lời khi test cho phép, để kiểm được đúng lúc đang tải và hai lần tải gối nhau. Không dùng `FakeServer` của T-004: ticket chỉ phụ thuộc T-003.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-1, khung chờ | Unit test | `PathViewModelTest.firstStart_showsLoadingThenThePath`, `secondStartDuringFirstLoad_doesNotLoadAgain` |
| KB-1, số ngày, phút, tên khóa, chặng | Unit test | `PathContentMapperTest.header_usesNumbersOfServer`, `newLearner_hasZeroes` |
| KB-1, quá mục tiêu ngày | Unit test | `PathContentMapperTest.goalProgress_staysFullPastTheGoal` |
| KB-1, số bài đã xong, bài chưa đạt không tính | Unit test | `PathContentMapperTest.doneCount_countsPassedLessonsOnly` |
| KB-1, bài nổi bật theo khóa vừa học | Unit test | `PathContentMapperTest.featured_isOfCourseStudiedLast`, `featured_movesToOtherCourse_whenLastOneHasNone`, `nothingLeftToLearn_keepsCourseStudiedLast`, `lockedOrUnknownLesson_isNeverFeatured` |
| KB-1, "Học", "Học lại" kèm điểm | Unit test | `PathContentMapperTest.failedLesson_isRetakenWithItsScore`, `failedLessonWithoutScore_showsMinutes`, `shownPercents_neverLookPassed` |
| KB-1, trạng thái từng bài, app không tự mở khóa | Unit test | `PathContentMapperTest.openLessons_showMinutes`, `lessonLockedByServer_staysLocked_afterPassedLesson` |
| KB-1, ô mốc có thanh của từng âm tiết; thiếu thanh thì bài vẫn còn | Unit test | `PathContentMapperTest.header_usesNumbersOfServer`, `lessonWithoutTones_staysOnThePath` |
| Lý do khóa | Unit test | `PathContentMapperTest.lockHint_namesPreviousLesson`, `lockHint_usesNeededScoreOfPreviousLesson`, `lockHint_ofLockedStage_namesStageBefore`, `lockHint_paidPlanAndUnknown` |
| KB-1, có mạng lại thì tải tiếp | Unit test | `PathViewModelTest.networkBack_loadsAgain_afterFailedFirstLoad`, `networkBack_loadsAgain_afterFailedRefresh`, `networkBack_replacesRunningLoad`, `networkBack_doesNothing_whenPathIsFine` |
| KB-3, vào bài nổi bật, một lần | Unit test | `PathViewModelTest.featuredClick_asksToOpenLessonOnce`, `openRequestLeftOver_isDroppedOnNextStart`, `openRequestDuringRefresh_survivesTheNewPath`, `noFeaturedLesson_clickDoesNothing` |
| KB-3, quay về thì cập nhật | Unit test | `PathViewModelTest.comingBack_keepsOldPathUntilNewOneIsThere`, `comingBackDuringRefresh_dropsOldAnswer` |
| KB-3, chưa cập nhật được; Định nghĩa hoàn thành, ý 2 | Unit test | `PathViewModelTest.comingBack_whenServerFails_keepsOldPathAndCanRetry` |
| Chạm bài khóa: có lý do, không vào bài | Unit test | `PathViewModelTest.lockedLesson_explainsAndNeverOpens`, `lockNotice_followsNewPath`, `lockNotice_survivesFailedRefresh`, `featuredClick_removesLockNotice`, `openLesson_hasNoLockNotice` |
| KB-7, lỗi lần đầu, mọi loại lỗi | Unit test | `PathViewModelTest.firstLoadFails_showsErrorForEveryKind`, `pathWithoutCourse_isAFailure` |
| KB-7, "Thử lại" | Unit test | `PathViewModelTest.retry_showsLoadingThenThePath`, `retryWhileLoading_isIgnored`; màn hiện lại khi đang lỗi cũng tải lại: `startAfterFailedFirstLoad_loadsAgain` |
| Trước khi có lộ trình, mọi hành động vô hại | Unit test | `PathViewModelTest.actionsWithoutPath_doNothing` |
| Log không chứa mã bài, tên bài (ADR-0019) | Unit test | `PathViewModelTest.logs_haveNoLessonData` |

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/MainDispatcherRule.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Replaces Dispatchers.Main so that viewModelScope runs in unit tests. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(private val dispatcher: TestDispatcher = UnconfinedTestDispatcher()) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathSamples.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.UnitState

internal fun lesson(
    id: String,
    state: LessonState = LessonState.AVAILABLE,
    lockReason: LockReason? = if (state == LessonState.LOCKED) LockReason.PREVIOUS_LESSON else null,
    bestScore: Double? = null,
    passScore: Double = 80.0,
    minutes: Int = 6,
    tones: List<Int> = listOf(1, 5),
) = PathLesson(
    id = id,
    title = "Title of $id",
    state = state,
    access = Access.FREE,
    lockReason = lockReason,
    bestScore = bestScore,
    passScore = passScore,
    estimatedMinutes = minutes,
    mainHanzi = "东西",
    mainPinyin = "dōngxi",
    mainTones = tones,
)

internal fun stage(id: String, vararg lessons: PathLesson, state: UnitState = UnitState.CURRENT) =
    PathUnit(id = id, title = "Title of $id", state = state, lessons = lessons.toList())

internal fun course(vararg units: PathUnit, currentLessonId: String?, id: String = "hsk1") = Course(
    id = id,
    title = "Title of $id",
    hskLevel = 1,
    currentUnitId = units.firstOrNull { it.state == UnitState.CURRENT }?.id,
    currentLessonId = currentLessonId,
    units = units.toList(),
)

internal fun path(
    vararg courses: Course,
    lastStudied: String = "hsk1",
    streakDays: Int = 5,
    minutes: Int = 6,
    goalMinutes: Int = 10,
) = LearningPath(
    streakDays = streakDays,
    minutesToday = minutes,
    dailyGoalMinutes = goalMinutes,
    dueWordCount = 12,
    lastStudiedCourseId = lastStudied,
    courses = courses.toList(),
)

/** Lesson l1 is next, l2 and l3 are locked behind it. */
internal fun pathBeforeLesson1(): LearningPath = path(
    course(
        stage("u1", lesson("l1"), lesson("l2", LessonState.LOCKED), lesson("l3", LessonState.LOCKED)),
        currentLessonId = "l1",
    ),
)

/** The same path once l1 is passed: l2 is next, l3 still locked. */
internal fun pathAfterLesson1(): LearningPath = path(
    course(
        stage("u1", lesson("l1", LessonState.PASSED), lesson("l2"), lesson("l3", LessonState.LOCKED)),
        currentLessonId = "l2",
    ),
    streakDays = 6,
    minutes = 12,
)
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathContentMapperTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.UnitState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PathContentMapperTest {
    @Test
    fun header_usesNumbersOfServer() {
        val content = content(pathBeforeLesson1())

        assertEquals(TodayProgress(streakDays = 5, minutes = 6, goalMinutes = 10), content.today)
        assertEquals("Title of hsk1", content.courseTitle)
        assertEquals(listOf(1), content.stages.map { it.number })
        assertEquals("Title of u1", content.stages.single().title)
        val item = content.stages.single().lessons.first()
        assertEquals(PathLessonItem("l1", 1, "Title of l1", "东西", "dōngxi", listOf(1, 5), LessonStatus.Open(6)), item)
    }

    @Test
    fun lessonWithoutTones_staysOnThePath() {
        val content = contentOf(lesson("l1", tones = emptyList()), lesson("l2", tones = listOf(3, 1)))

        assertEquals(listOf(emptyList(), listOf(3, 1)), content.stages.single().lessons.map { it.tones })
        assertEquals(FeaturedLesson("l1", LessonAction.START), content.featured)
    }

    @Test
    fun newLearner_hasZeroes() {
        val path = pathBeforeLesson1().copy(streakDays = 0, minutesToday = 0)

        assertEquals(TodayProgress(streakDays = 0, minutes = 0, goalMinutes = 10), content(path).today)
    }

    @Test
    fun goalProgress_staysFullPastTheGoal() {
        assertEquals(0f, TodayProgress(0, minutes = 0, goalMinutes = 10).goalProgress)
        assertEquals(0.6f, TodayProgress(5, minutes = 6, goalMinutes = 10).goalProgress)
        assertEquals(1f, TodayProgress(5, minutes = 12, goalMinutes = 10).goalProgress)
        assertEquals(0f, TodayProgress(5, minutes = 6, goalMinutes = 0).goalProgress)
    }

    @Test
    fun doneCount_countsPassedLessonsOnly() {
        val lessons = arrayOf(
            lesson("l1", LessonState.PASSED, bestScore = 90.0),
            lesson("l2", LessonState.FAILED, bestScore = 69.0),
            lesson("l3", LessonState.SKIPPED),
            lesson("l4"),
            lesson("l5", LessonState.LOCKED),
        )
        val stage = content(path(course(stage("u1", *lessons), currentLessonId = "l2"))).stages.single()

        assertEquals(1, stage.doneCount)
        assertEquals(5, stage.lessons.size)
    }

    @Test
    fun featured_isOfCourseStudiedLast() {
        val courses = arrayOf(
            course(stage("u1", lesson("a")), currentLessonId = "a", id = "hsk1"),
            course(stage("u2", lesson("b")), currentLessonId = "b", id = "hsk2"),
        )
        val first = content(path(*courses, lastStudied = "hsk1"))
        val second = content(path(*courses, lastStudied = "hsk2"))

        assertEquals("Title of hsk1" to "a", first.courseTitle to first.featured?.lessonId)
        assertEquals("Title of hsk2" to "b", second.courseTitle to second.featured?.lessonId)
    }

    @Test
    fun featured_movesToOtherCourse_whenLastOneHasNone() {
        val content = content(
            path(
                course(stage("u1", lesson("a")), currentLessonId = "a", id = "hsk1"),
                course(stage("u2", lesson("b", LessonState.PASSED)), currentLessonId = null, id = "hsk2"),
                lastStudied = "hsk2",
            ),
        )

        assertEquals("Title of hsk1", content.courseTitle)
        assertEquals(FeaturedLesson("a", LessonAction.START), content.featured)
    }

    @Test
    fun nothingLeftToLearn_keepsCourseStudiedLast() {
        val content = content(
            path(
                course(stage("u1", lesson("a", LessonState.PASSED)), currentLessonId = null, id = "hsk1"),
                course(stage("u2", lesson("b", LessonState.PASSED)), currentLessonId = null, id = "hsk2"),
                lastStudied = "hsk2",
            ),
        )

        assertEquals("Title of hsk2", content.courseTitle)
        assertNull(content.featured)
    }

    @Test
    fun lockedOrUnknownLesson_isNeverFeatured() {
        val stage = stage("u1", lesson("l1"), lesson("l2", LessonState.LOCKED))

        assertNull(content(path(course(stage, currentLessonId = "l2"))).featured)
        assertNull(content(path(course(stage, currentLessonId = "missing"))).featured)
        // Control: the same stage with a lesson that is open.
        assertEquals("l1", content(path(course(stage, currentLessonId = "l1"))).featured?.lessonId)
    }

    @Test
    fun failedLesson_isRetakenWithItsScore() {
        val content = contentOf(lesson("l1", LessonState.FAILED, bestScore = 69.2))

        assertEquals(FeaturedLesson("l1", LessonAction.RETAKE), content.featured)
        assertEquals(LessonStatus.NotPassed(scorePercent = 69, neededPercent = 80), content.statusOf("l1"))
    }

    @Test
    fun failedLessonWithoutScore_showsMinutes() {
        val content = contentOf(lesson("l1", LessonState.FAILED, bestScore = null, minutes = 7))

        assertEquals(FeaturedLesson("l1", LessonAction.RETAKE), content.featured)
        assertEquals(LessonStatus.Open(7), content.statusOf("l1"))
    }

    @Test
    fun shownPercents_neverLookPassed() {
        val almost = contentOf(lesson("l1", LessonState.FAILED, bestScore = 79.9, passScore = 80.0))
        val halfPoint = contentOf(lesson("l1", LessonState.FAILED, bestScore = 79.2, passScore = 79.5))

        assertEquals(LessonStatus.NotPassed(scorePercent = 79, neededPercent = 80), almost.statusOf("l1"))
        assertEquals(LessonStatus.NotPassed(scorePercent = 79, neededPercent = 80), halfPoint.statusOf("l1"))
    }

    @Test
    fun openLessons_showMinutes() {
        val content = contentOf(lesson("l1", minutes = 4), lesson("l2", LessonState.SKIPPED, minutes = 5))

        assertEquals(LessonStatus.Open(4), content.statusOf("l1"))
        assertEquals(LessonStatus.Open(5), content.statusOf("l2"))
    }

    @Test
    fun lessonLockedByServer_staysLocked_afterPassedLesson() {
        val content = contentOf(lesson("l1", LessonState.PASSED), lesson("l2", LessonState.LOCKED))

        assertEquals(LessonStatus.Done, content.statusOf("l1"))
        assertEquals(LessonStatus.Locked(LockHint.FinishLesson(1)), content.statusOf("l2"))
    }

    @Test
    fun lockHint_namesPreviousLesson() {
        val content = content(pathBeforeLesson1())

        assertEquals(LockNotice("l2", LockHint.FinishLesson(1)), content.lockNoticeOf("l2"))
        assertEquals(LockNotice("l3", LockHint.FinishLesson(2)), content.lockNoticeOf("l3"))
    }

    @Test
    fun lockHint_usesNeededScoreOfPreviousLesson() {
        val content = contentOf(
            lesson("l1", LessonState.FAILED, bestScore = 60.0, passScore = 70.0),
            lesson("l2", LessonState.LOCKED, LockReason.SCORE_TOO_LOW, passScore = 90.0),
        )

        assertEquals(LessonStatus.Locked(LockHint.ScoreNeeded(1, neededPercent = 70)), content.statusOf("l2"))
    }

    @Test
    fun lockHint_ofLockedStage_namesStageBefore() {
        val content = content(
            path(
                course(
                    stage("u1", lesson("a"), state = UnitState.COMPLETED),
                    stage("u2", lesson("b", LessonState.LOCKED), lesson("c", LessonState.LOCKED)),
                    stage(
                        "u3",
                        lesson("d", LessonState.LOCKED),
                        lesson("e", LessonState.LOCKED, LockReason.SCORE_TOO_LOW),
                        state = UnitState.LOCKED,
                    ),
                    currentLessonId = "a",
                ),
            ),
        )

        // First lesson of a stage: the lesson before it is in another stage.
        assertEquals(LessonStatus.Locked(LockHint.FinishStage(1)), content.statusOf("b"))
        assertEquals(LessonStatus.Locked(LockHint.FinishLesson(1)), content.statusOf("c"))
        // Every lesson of a locked stage.
        assertEquals(LessonStatus.Locked(LockHint.FinishStage(2)), content.statusOf("d"))
        assertEquals(LessonStatus.Locked(LockHint.FinishStage(2)), content.statusOf("e"))
    }

    @Test
    fun lockHint_paidPlanAndUnknown() {
        val content = contentOf(
            // Nothing comes before the first lesson of the first stage.
            lesson("l1", LessonState.LOCKED, LockReason.PREVIOUS_LESSON),
            lesson("l2", LessonState.LOCKED, LockReason.PREMIUM),
            lesson("l3", LessonState.LOCKED, LockReason.OTHER),
            lesson("l4", LessonState.LOCKED, lockReason = null),
        )

        assertEquals(LessonStatus.Locked(LockHint.Unknown), content.statusOf("l1"))
        assertEquals(LessonStatus.Locked(LockHint.PaidPlan), content.statusOf("l2"))
        assertEquals(LessonStatus.Locked(LockHint.Unknown), content.statusOf("l3"))
        assertEquals(LessonStatus.Locked(LockHint.Unknown), content.statusOf("l4"))
    }

    private fun contentOf(vararg lessons: PathLesson): PathContent =
        content(path(course(stage("u1", *lessons), currentLessonId = "l1")))

    private fun content(path: LearningPath): PathContent = checkNotNull(path.toContent()) { "No content" }

    private fun PathContent.statusOf(lessonId: String): LessonStatus =
        stages.flatMap { it.lessons }.single { it.id == lessonId }.status
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathViewModelTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PathViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val server = ControlledPathRepository()
    private val network = FakeNetworkStatus()
    private val logger = RecordingAppLogger()

    private val before = ready(pathBeforeLesson1())
    private val after = ready(pathAfterLesson1())

    private fun viewModel() = PathViewModel(server, network, logger)

    /** On screen with [pathBeforeLesson1] loaded. */
    private fun loadedViewModel(): PathViewModel = viewModel().also {
        it.onScreenStarted()
        server.answer(pathBeforeLesson1())
    }

    @Test
    fun firstStart_showsLoadingThenThePath() {
        val viewModel = viewModel()
        assertEquals(0, server.callCount)

        viewModel.onScreenStarted()
        assertEquals(1, server.callCount)
        assertEquals(PathUiState.Loading, viewModel.uiState.value)

        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun secondStartDuringFirstLoad_doesNotLoadAgain() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        viewModel.onScreenStarted()
        assertEquals(1, server.callCount)

        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun firstLoadFails_showsErrorForEveryKind() {
        val kinds = mapOf(
            ApiError.Network to "network",
            ApiError.Server("maintenance") to "server code=maintenance",
            ApiError.InvalidResponse to "invalid_response",
            ApiError.NoServer to "no_server",
        )
        kinds.forEach { (error, logged) ->
            val viewModel = viewModel()
            viewModel.onScreenStarted()
            server.fail(error)

            assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)
            val entry = logger.entries.last()
            assertEquals(LogLevel.WARN, entry.level)
            assertEquals("Path load failed: $logged keepsOldPath=false", entry.message)
        }
    }

    @Test
    fun startAfterFailedFirstLoad_loadsAgain() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())
        assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)

        viewModel.onScreenStarted()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)
        assertEquals(2, server.callCount)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun pathWithoutCourse_isAFailure() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.answer(path())

        assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)
    }

    @Test
    fun retry_showsLoadingThenThePath() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())

        viewModel.onRetry()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun retryWhileLoading_isIgnored() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())

        viewModel.onRetry()
        viewModel.onRetry()
        assertEquals(2, server.callCount)
        assertEquals(1, server.maxRunning)
    }

    @Test
    fun comingBack_keepsOldPathUntilNewOneIsThere() {
        val viewModel = loadedViewModel()

        viewModel.onScreenStarted()
        assertEquals(before.copy(refreshing = true), viewModel.uiState.value)

        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
        // Control: the new path differs in everything the learner expects to see updated.
        assertEquals(listOf(0, 1), listOf(before, after).map { it.path.stages.single().doneCount })
        assertEquals(listOf("l1", "l2"), listOf(before, after).map { it.path.featured?.lessonId })
        assertEquals(listOf(5, 6), listOf(before, after).map { it.path.today.streakDays })
        assertEquals(listOf(6, 12), listOf(before, after).map { it.path.today.minutes })
    }

    @Test
    fun comingBack_whenServerFails_keepsOldPathAndCanRetry() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Server())
        assertEquals(before.copy(refreshFailed = true), viewModel.uiState.value)
        assertEquals("Path load failed: server code=null keepsOldPath=true", logger.entries.last().message)

        // The line stays while retrying, and after another failure.
        viewModel.onRetry()
        assertEquals(before.copy(refreshing = true, refreshFailed = true), viewModel.uiState.value)
        server.fail(ApiError.Network)
        assertEquals(before.copy(refreshFailed = true), viewModel.uiState.value)

        viewModel.onRetry()
        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun comingBackDuringRefresh_dropsOldAnswer() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        viewModel.onScreenStarted()
        assertEquals(3, server.callCount)
        assertEquals(1, server.maxRunning)

        server.answer(pathAfterLesson1(), call = 2)
        server.answer(pathBeforeLesson1(), call = 1)
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun networkBack_loadsAgain_afterFailedFirstLoad() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Network)

        network.comeBack()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun networkBack_loadsAgain_afterFailedRefresh() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        server.fail(ApiError.Network)

        network.comeBack()
        assertEquals(before.copy(refreshing = true, refreshFailed = true), viewModel.uiState.value)
        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun networkBack_replacesRunningLoad() {
        val viewModel = viewModel()
        viewModel.onScreenStarted()

        network.comeBack()
        assertEquals(2, server.callCount)
        assertEquals(1, server.maxRunning)
        server.answer(pathBeforeLesson1())
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun networkBack_doesNothing_whenPathIsFine() {
        val notStarted = viewModel()
        network.comeBack()
        assertEquals(0, server.callCount)
        assertEquals(PathUiState.Loading, notStarted.uiState.value)

        val viewModel = loadedViewModel()
        network.comeBack()
        assertEquals(1, server.callCount)
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun featuredClick_asksToOpenLessonOnce() {
        val viewModel = loadedViewModel()
        viewModel.onFeaturedLessonClick()
        viewModel.onFeaturedLessonClick()
        assertEquals(before.copy(openLessonId = "l1"), viewModel.uiState.value)

        viewModel.onLessonOpened()
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun openRequestLeftOver_isDroppedOnNextStart() {
        val viewModel = loadedViewModel()
        viewModel.onFeaturedLessonClick()

        viewModel.onScreenStarted()
        assertEquals(before.copy(refreshing = true), viewModel.uiState.value)
        server.answer(pathAfterLesson1())
        assertEquals(after, viewModel.uiState.value)
    }

    @Test
    fun openRequestDuringRefresh_survivesTheNewPath() {
        val viewModel = loadedViewModel()
        viewModel.onScreenStarted()
        viewModel.onFeaturedLessonClick()
        server.answer(pathAfterLesson1())

        assertEquals(after.copy(openLessonId = "l1"), viewModel.uiState.value)
    }

    @Test
    fun featuredClick_removesLockNotice() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        assertEquals("l2", viewModel.readyState().lockNotice?.lessonId)

        viewModel.onFeaturedLessonClick()
        assertEquals(before.copy(openLessonId = "l1"), viewModel.uiState.value)
    }

    @Test
    fun noFeaturedLesson_clickDoesNothing() {
        val allPassed = path(course(stage("u1", lesson("l1", LessonState.PASSED)), currentLessonId = null))
        val viewModel = viewModel()
        viewModel.onScreenStarted()
        server.answer(allPassed)

        viewModel.onFeaturedLessonClick()
        assertEquals(ready(allPassed), viewModel.uiState.value)
    }

    @Test
    fun lockedLesson_explainsAndNeverOpens() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        assertEquals(before.copy(lockNotice = LockNotice("l2", LockHint.FinishLesson(1))), viewModel.uiState.value)
        assertNull(viewModel.readyState().openLessonId)

        viewModel.onLockedLessonClick("l3")
        assertEquals(before.copy(lockNotice = LockNotice("l3", LockHint.FinishLesson(2))), viewModel.uiState.value)
        assertNull(viewModel.readyState().openLessonId)

        viewModel.onLockNoticeDismissed()
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun openLesson_hasNoLockNotice() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l1")
        viewModel.onLockedLessonClick("missing")

        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun lockNotice_followsNewPath() {
        val l1Failed = path(
            course(
                stage(
                    "u1",
                    lesson("l1", LessonState.FAILED, bestScore = 69.0),
                    lesson("l2", LessonState.LOCKED, LockReason.SCORE_TOO_LOW),
                ),
                currentLessonId = "l1",
            ),
        )
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")

        viewModel.onScreenStarted()
        server.answer(l1Failed)
        assertEquals(LockNotice("l2", LockHint.ScoreNeeded(1, 80)), viewModel.readyState().lockNotice)

        viewModel.onScreenStarted()
        server.answer(pathAfterLesson1())
        assertNull(viewModel.readyState().lockNotice)
    }

    @Test
    fun lockNotice_survivesFailedRefresh() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        val notice = LockNotice("l2", LockHint.FinishLesson(1))

        viewModel.onScreenStarted()
        assertEquals(before.copy(lockNotice = notice, refreshing = true), viewModel.uiState.value)
        server.fail(ApiError.Server())
        assertEquals(before.copy(lockNotice = notice, refreshFailed = true), viewModel.uiState.value)
    }

    @Test
    fun actionsWithoutPath_doNothing() {
        val viewModel = viewModel()
        viewModel.tapEverything()
        assertEquals(PathUiState.Loading, viewModel.uiState.value)

        viewModel.onScreenStarted()
        server.fail(ApiError.Server())
        viewModel.tapEverything()
        assertEquals(PathUiState.LoadFailed, viewModel.uiState.value)
        assertEquals(1, server.callCount)
    }

    @Test
    fun logs_haveNoLessonData() {
        val viewModel = loadedViewModel()
        viewModel.onLockedLessonClick("l2")
        viewModel.onFeaturedLessonClick()

        val messages = logger.entries.map { it.message }
        assertEquals(
            listOf(
                "Path loaded: stages=1 next=START",
                "Locked lesson tapped",
                "Opening the featured lesson: START",
            ),
            messages,
        )
        assertTrue(logger.entries.all { it.tag == PathViewModel.LOG_TAG })
        assertFalse(messages.any { "l1" in it || "l2" in it || "Title of" in it })
    }

    private fun PathViewModel.tapEverything() {
        onFeaturedLessonClick()
        onLessonOpened()
        onLockedLessonClick("l2")
        onLockNoticeDismissed()
    }

    private fun PathViewModel.readyState(): PathUiState.Ready = uiState.value as PathUiState.Ready
}

private fun ready(path: LearningPath): PathUiState.Ready =
    PathUiState.Ready(checkNotNull(path.toContent()) { "No content" })

/** Each call waits until the test answers it. A call may be answered out of order, or after it was cancelled. */
private class ControlledPathRepository : PathRepository {
    private val calls = mutableListOf<CompletableDeferred<ApiResult<LearningPath>>>()
    private var running = 0

    val callCount: Int get() = calls.size
    var maxRunning = 0
        private set

    override suspend fun loadPath(): ApiResult<LearningPath> {
        val answer = CompletableDeferred<ApiResult<LearningPath>>()
        calls += answer
        running++
        maxRunning = maxOf(maxRunning, running)
        try {
            return answer.await()
        } finally {
            running--
        }
    }

    fun answer(path: LearningPath, call: Int = calls.lastIndex) {
        calls[call].complete(ApiResult.Success(path))
    }

    fun fail(error: ApiError) {
        calls.last().complete(ApiResult.Failure(error))
    }
}

private class FakeNetworkStatus : NetworkStatus {
    override val dialogShown = MutableStateFlow(false)
    override val recovered = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun comeBack() {
        check(recovered.tryEmit(Unit)) { "Nobody took the event" }
    }
}
```

**Test đỏ với khung của bước 1.** `before`, `after` gọi `toContent()` khi dựng lớp test; khung trả `null` nên mọi test của `PathViewModelTest` đỏ với "No content". Lý do đỏ này chung cho cả lớp, chưa chứng minh từng câu khẳng định; việc đó do đột biến 7 tới 15 và 17 làm. Ở `PathContentMapperTest` chỉ `goalProgress_staysFullPastTheGoal` xanh sẵn, vì `PathUiState.kt` có đủ từ bước 1; đối chứng của nó là đột biến 1.

**Đột biến đối chứng.** Làm từng cái bằng công cụ sửa tệp, chạy `git diff --stat -- <tệp>`, chạy test của module, rồi trả về bằng `git checkout -- <tệp>`. Làm sau khi đã commit code.

| Số | Tệp | Chữ cũ | Chữ mới | Test phải đỏ |
| --- | --- | --- | --- | --- |
| 1 | `PathUiState.kt` | `(minutes.toFloat() / goalMinutes).coerceIn(0f, 1f)` | `(minutes.toFloat() / goalMinutes)` | `goalProgress_staysFullPastTheGoal` |
| 2 | `PathContentMapper.kt` | `courses.sortedByDescending { it.id == lastStudiedCourseId }` | `courses` | `featured_isOfCourseStudiedLast`, `nothingLeftToLearn_keepsCourseStudiedLast` |
| 3 | `PathContentMapper.kt` | `if (lesson == null \|\| lesson.state == LessonState.LOCKED) return null` | `if (lesson == null) return null` | `lockedOrUnknownLesson_isNeverFeatured` |
| 4 | `PathContentMapper.kt` | `scorePercent = floor(score).toInt()` | `scorePercent = ceil(score).toInt()` | `shownPercents_neverLookPassed`, `failedLesson_isRetakenWithItsScore` |
| 5 | `PathContentMapper.kt` | `LockHint.ScoreNeeded(index, previous.neededPercent)` | `LockHint.ScoreNeeded(index, lesson.neededPercent)` | `lockHint_usesNeededScoreOfPreviousLesson` |
| 6 | `PathContentMapper.kt` | `(previous == null \|\| state == UnitState.LOCKED)` | `previous == null` | `lockHint_ofLockedStage_namesStageBefore` |
| 7 | `PathViewModel.kt` | `loadJob?.cancel()` | bỏ dòng | `comingBackDuringRefresh_dropsOldAnswer`, `networkBack_replacesRunningLoad` |
| 8 | `PathViewModel.kt` | `if (_uiState.value is PathUiState.Loading && isLoading) return` | bỏ dòng | `secondStartDuringFirstLoad_doesNotLoadAgain` |
| 9 | `PathViewModel.kt` | `state.copy(refreshing = true)` | `state.copy(refreshing = true, refreshFailed = false)` | `comingBack_whenServerFails_keepsOldPathAndCanRetry`, `networkBack_loadsAgain_afterFailedRefresh` |
| 10 | `PathViewModel.kt` | `is PathUiState.Ready -> state.copy(refreshing = false, refreshFailed = true)` | `is PathUiState.Ready -> PathUiState.LoadFailed` | `comingBack_whenServerFails_keepsOldPathAndCanRetry` |
| 11 | `PathViewModel.kt` | `if (failed \|\| isLoading) load()` | `if (failed) load()` | `networkBack_replacesRunningLoad` |
| 12 | `PathViewModel.kt` | `if (failed \|\| isLoading) load()` | `load()` | `networkBack_doesNothing_whenPathIsFine` |
| 13 | `PathViewModel.kt` | `ready.copy(lockNotice = notice)` | `ready.copy(lockNotice = notice, openLessonId = lessonId)` | `lockedLesson_explainsAndNeverOpens` |
| 14 | `PathViewModel.kt` | `if (!isLoading) load()` | `load()` | `retryWhileLoading_isIgnored` |
| 15 | `PathViewModel.kt` | dòng `updateReady { it.copy(openLessonId = null) }` trong `onScreenStarted` | bỏ dòng | `openRequestLeftOver_isDroppedOnNextStart` |
| 16 | `PathContentMapper.kt` | `tones = lesson.mainTones` | `tones = emptyList()` | `header_usesNumbersOfServer`, `lessonWithoutTones_staysOnThePath` |
| 17 | `PathViewModel.kt` | `ready.copy(openLessonId = featured.lessonId, lockNotice = null)` | `ready.copy(openLessonId = featured.lessonId)` | `featuredClick_removesLockNotice` |

Trong bảng, `\|\|` là cách viết của `||` trong ô Markdown.

**Ngoại lệ viết test trước:** Không có.

### 4.1. Chạy thử

Không bắt buộc (E dưới 2), nhưng đã chạy ngày 2027-01-02 trên máy dev (macOS), ở bản sao có code của plan T-003 và T-004 (chưa merge). Mọi file chép bằng máy từ chính plan này.

| Việc | Lệnh | Kết quả |
| --- | --- | --- |
| Khung của bước 1 và test | `./gradlew :feature:path:testDebugUnitTest --continue` | 43 test, 42 đỏ; chỉ `goalProgress_staysFullPastTheGoal` xanh. Lần đầu không biên dịch được vì khung thiếu `LOG_TAG`, đã thêm vào bước 1 |
| Code đủ | Lệnh trên | Xanh, 43 test |
| 17 đột biến | `./gradlew :feature:path:testDebugUnitTest --rerun` | Mỗi đột biến đỏ đủ các test ở cột cuối. Đột biến 10 còn làm đỏ `networkBack_loadsAgain_afterFailedRefresh` |
| Định dạng | `./gradlew :feature:path:ktlintCheck` | Qua |
| Đồ thị Hilt của staging | `./gradlew :app:assembleStagingDebug` | Qua. Đây là nơi đầu tiên tiêm `PathRepository` |
| Đồ thị Hilt của production | `./gradlew :app:hiltJavaCompileProductionDebug -x processProductionDebugGoogleServices -PadmobAppId=ca-app-pub-3940256099942544~3347511713 -PadUnits=dummy=dummy -PassetsBaseUrl=https://example.invalid/ -PappsFlyerDevKey=dummy` | Qua. Giá trị giả trên dòng lệnh, như plan T-003, mục 4.1 |
| Cổng chất lượng | `scripts/check.sh` | Qua ở bản sao có code của T-003, T-004, T-018: 2662 test, 0 lỗi, 102 ảnh không đổi |

Sau rà soát, `onFeaturedLessonClick` xóa thêm lý do khóa và có ba test mới. Đã chạy lại: khung, code đủ, ktlint và đột biến 17. Trên code trước khi sửa chỉ `featuredClick_removesLockNotice` đỏ. `startAfterFailedFirstLoad_loadsAgain` và `lockNotice_survivesFailedRefresh` kiểm hành vi đã đúng sẵn nên xanh ngay; mỗi test đã đỏ với một đột biến thử riêng, không đưa vào bảng (không tải lại khi đang lỗi; xóa lý do khóa khi tải lỗi). Chưa chạy lại đột biến 1 tới 16 và các lệnh của `:app`.

Staging chưa được build ở bản chỉ có T-003: bản sao đã có bản giả của T-004. Chưa màn nào gọi ViewModel này, nên R8 và lúc chạy thật chưa được kiểm.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** Không có. `:core:network` và `:core:api` chỉ được dùng, không sửa.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 1 | Ba file code trong một module feature |
| B. Độ rõ của yêu cầu | 1 | Spec rõ; AI tự chốt lý do khóa của chặng khóa, lúc nào tải lại và cách mở bài một lần. Dữ liệu còn là đề xuất với backend |
| C. Khả năng kiểm chứng tự động | 1 | Mọi hành vi của ticket có unit test; việc gọi `onScreenStarted` đúng lúc chỉ kiểm được khi có màn (T-019) |
| D. Ảnh hưởng chéo | 1 | Dùng `NetworkStatus` và `:core:api` mà không sửa; T-019, T-020 dựng trên các trạng thái này |
| E. Độ mới của kỹ thuật | 1 | Theo mẫu ViewModel có sẵn. `NetworkStatus.recovered` có sẵn nhưng lần đầu một feature dùng |
| **Tổng** | 5 | **Mức: Trung bình** |

## 6. Ảnh hưởng chéo

- **File dùng chung bị chạm:** không có.
- **Task có thể xung đột:** không có. T-019 thêm file vào cùng module và dùng lại `MainDispatcherRule.kt`, `PathSamples.kt`; T-019 chạy sau.
- **Đề xuất thứ tự chạy:** sau T-003, trước T-019. Trước hay sau T-004 đều được: chưa có T-004 thì staging trả `NoServer`.
- **Hợp đồng dữ liệu của T-003, T-004:** plan này cần `PathLesson.mainTones`, đã thêm vào plan T-003 và dữ liệu giả của T-004 (câu hỏi 1). T-003 merge mà thiếu trường này thì dừng, báo.

## 7. Điều kiện dừng riêng

- `LearningPath` sau khi T-003 merge khác bản ở plan T-003 tới mức đổi nghĩa của `state`, `lockReason` hay `currentLessonId`: dừng. Chỉ đổi tên hay thêm trường thì sửa theo.
- Phải đọc trạng thái có mạng hay không mới làm được: dừng, vì trái ADR-0024.

## 8. Câu hỏi cho người duyệt

1. Ô mốc của mỗi bài vẽ đường thanh (`components.md`, mục 2), ví dụ 东西 là thanh 1 và 5, mà hợp đồng chỉ có `mainPinyin` là "dōngxi". Suy thanh từ chuỗi liền phải tách âm tiết, và dễ sai ở thanh nhẹ. Đề xuất: thêm `mainTones` (danh sách số 1 tới 5) vào hợp đồng, plan T-003 và T-004 trước khi chúng chạy; plan này khi đó thêm trường `tones` vào `PathLessonItem`. Không nhận thì T-019 phải tự tách âm tiết. **Trả lời:** có, ba plan đã thêm (AI theo ADR-1008, 2027-01-02).
2. ViewModel không đọc `feature_path_enabled`, để T-020 xét ở `:app`. Đề xuất: được. Ticket và T-019 không có trạng thái "tắt", và T-020 ghi rõ cờ tắt thì giữ màn mẫu. **Trả lời:** được (AI theo ADR-1008, 2027-01-02).
3. Bấm "Về lộ trình" khi kết quả chưa gửi xong thì lộ trình có thể cũ. Đề xuất: giải quyết ở T-015 và T-020, không ở đây: lượt gửi chạy tiếp khi rời màn kết quả, và lộ trình tải lại khi kết quả đã ghi. Lát 2 có hàng chờ kết quả thì trường hợp này có dòng "Gửi lại" theo KB-3. **Trả lời:** có. T-015 giữ lượt gửi chạy tiếp và phát tín hiệu kết quả đã ghi ở một chỗ trong core; T-020 nối tín hiệu vào `PathViewModel`. Cả hai ticket đã ghi việc này (AI theo ADR-1008, 2027-01-02).
4. Lý do khóa app không hiểu thì ghi gì? Đề xuất: "Chưa mở" (khóa `path_lesson_locked`), T-019 thêm chữ. **Trả lời:** có (AI theo ADR-1008, 2027-01-02).

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-02.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-02, phiên bản plan 1

- **Kết quả:** đã merge (408b343)
- **Nhánh, PR:** `claude/T-018-lo-trinh-xu-ly`, PR #17
- **Đã làm:** `PathViewModel` và phần đổi model thành nội dung màn; 7 file mới, đúng mục 3.2
- **Test viết trước:** 43 test ở 9ca9789, 42 đỏ đúng lý do, `goalProgress_staysFullPastTheGoal` xanh sẵn như plan ghi. Code ở 2cb3c95 không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 5 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2823 test, 113 ảnh không đổi, `:app:assembleStagingRelease` qua; 17/17 đột biến đỏ
- **Lệch so với plan:** Không có. Đột biến 10 làm đỏ thêm `lockNotice_survivesFailedRefresh`, test mà mục 4.1 chưa ghi
- **Việc còn lại:** lộ trình trống từ máy chủ vẫn ra `Ready`, T-019 vẽ trạng thái trống; `onScreenStarted` xóa `openLessonId`, T-019 giữ đúng thứ tự; T-020 xử lý khi máy chủ từ chối mở bài; giới hạn độ dài mã lỗi của máy chủ trong log là việc của ticket backend
- **Cần người xem:** Không có
