---
ticket: T-015
title: Bài học, phần xử lý
status: done
version: 1
risk_score: 8
risk_level: high
token_estimate: 15M
blocking_points: [analytics, core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-015: BÀI HỌC: PHẦN XỬ LÝ

## 1. Tóm tắt

Viết `LessonViewModel` và `LessonUiState` cho một bài, từ lúc tải tới khi máy chủ trả kết quả, gồm học lại, gửi lại, tải lại bài, thoát và ba sự kiện phân tích. Lượt gửi nằm ở `LessonResultSender` của `:core:api`, chạy tiếp khi người học rời màn, rồi phát tín hiệu "kết quả đã ghi" cho lộ trình. Toàn bộ code, test và khung nằm trong plan, đã chạy thử trên nhánh chính (mục 4.1): 76 test mới, 76 đột biến đối chứng.

**Nền.** Nhánh chính ở `96439cc`: T-003 tới T-012, T-018, T-019 và T-021 đã merge. T-014 merge sau đó (`b478376`), không chạm file nào của plan này.

## 2. Hiểu yêu cầu

Ticket chỉ làm phần xử lý của lát 1. Phần người học nhìn thấy của các kịch bản này do T-016 và T-017 vẽ.

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-1 | Mở bài, lỗi thì thử lại được; vào thẳng câu đầu; file chưa về sau 10 giây vẫn vào bài | Truyền đúng danh sách dạng bài đã đăng ký. Tên bài lấy từ nơi mở bài, có ngay khi đang tải |
| KB-1 | Lỗi kết nối lúc tải: thông báo mất mạng đóng thì tự tải lại một lần, không được thì hiện lỗi | Đúng một lần cho mỗi lần người học tự bấm tải. Thông báo đóng mà mạng chưa có lại thì hiện lỗi có "Thử lại", không để màn quay mãi |
| KB-1 | Mất mạng giữa bài rồi có lại thì vẫn ở đúng câu | Chỉ lần tải bài bị lỗi mới tự tải lại |
| KB-2 | Lựa chọn Pinyin giữ ở câu sau, bài sau | Đọc xong lựa chọn đã lưu rồi mới hiện câu đầu |
| KB-11, KB-36 | Mọi câu tính điểm bị bỏ: một trong ba màn; "Tải lại bài" | Có file về thì học đúng các câu có file. Vẫn thiếu thì ở lại màn đó |
| KB-36 | Chốt là gửi ngay; chờ máy chủ thì có điểm app tính; trả lời rồi thì theo máy chủ | Gửi khi còn đang xem phản hồi của câu cuối hay còn thẻ phía sau |
| KB-36 | Bài tiếp theo | Chỉ đưa ra khi máy chủ đã trả lời, lượt này đạt và `lockReason` là `null` |
| KB-37 | Câu sai; chưa tính được điểm khi câu bị từ chối | `score` là `null`, `passed` là `false` thành trạng thái `NotScored`. `passed` là `true` là bài chỉ có thẻ, trạng thái `Studied` |
| Lát 1, mục 9 | Gửi lỗi thì giữ điểm, có "Gửi lại", không nói bài sau đã mở; thoát thì kết quả mất | `lessonResult` là `null`, hay câu trả lời thuộc `sessionId` khác, cũng là chưa gửi xong |
| KB-5, phần thoát | Chưa làm gì, bài đã chốt, hay ở màn của KB-11 thì ra ngay; còn lại thì hỏi | Đang hỏi thì mọi lần chạm vào câu hỏi bị bỏ qua |
| Mục 6 | Ba sự kiện, mỗi sự kiện đúng lúc, đúng một lần, đúng tham số | Một lượt học không bao giờ ghi cả `lesson_completed` lẫn `lesson_exited`. Rời bài khi máy chủ đã trả lời thì ghi điểm máy chủ |

Thiết kế tham chiếu: Không có thiết kế riêng, vì ticket không vẽ màn nào.

ADR liên quan: ADR-0001, ADR-0003, ADR-0012, ADR-0015, ADR-0019, ADR-0024, ADR-0031, ADR-1001, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write: mỗi khối code là toàn bộ nội dung của file. File "Sửa" duy nhất là `feature/lesson/build.gradle.kts`: nếu nhánh chính đã đổi file này từ `96439cc` (`git diff 96439cc -- feature/lesson/build.gradle.kts`) thì giữ phần mới và chỉ thêm dòng `testImplementation(project(":core:api-fake"))`.

**Chia việc.**

| Phần | Giữ gì |
| --- | --- |
| `LessonRun`, `LessonFiles` (T-011), `LessonSounds`, `PinyinPreference` (T-021) | Luật của câu, file, tiếng, lựa chọn Pinyin. Không sửa |
| `LessonViewModel` | Nối các phần trên với máy chủ, mạng và sự kiện; đổi thành `LessonUiState` |
| `LessonAttempt` (nội bộ) | Một lượt học và điều ViewModel nhớ về nó: đang gửi, đã ghi sự kiện, đang hỏi thoát. "Học lại" là một đối tượng mới |
| `LessonResultSender` (`:core:api`) | Gửi kết quả, log câu bị từ chối, phát tín hiệu đã ghi |
| `LessonResults` (`:core:api`) | Mặt chỉ đọc của lớp trên, cho feature khác |

**Gửi kết quả và chỗ phát tín hiệu.**

- `LessonResultSender` là `@Singleton`, có scope riêng (`SupervisorJob` và `Dispatchers.Default`). Rời màn không dừng lượt gửi. Đóng app thì kết quả chưa gửi mất, theo lát 1.
- `send()` bắt đầu gửi ngay trong lời gọi và trả `Deferred`. ViewModel chờ nó trong scope của lượt học; thôi chờ thì lượt gửi vẫn chạy.
- "Đã ghi" là câu trả lời đúng `sessionId` và có `lessonResult`. Khác vậy thì `send()` trả `null`, và "Gửi lại" gửi đúng `settled.submission` cũ nên `sessionId`, `attemptId` không đổi.
- `LessonResults` chỉ có `recorded: Flow<String>`, phát mã bài. Không phát lại cho người nghe đến sau. `LessonResultsModule` gắn interface vào chính `LessonResultSender`, nên bài học và lộ trình dùng chung một đối tượng. `:feature:path` đã phụ thuộc `:core:api`, nên không thêm module hay phụ thuộc nào.
- `try/catch` chỉ có một chỗ, quanh `repository.submit`. Ngoại lệ nào cũng thành "chưa gửi được", vì để lọt thì màn đứng mãi ở trạng thái đang gửi. `CancellationException` từ trong lời gọi, kể cả hết giờ chờ, cũng vậy; chỉ khi chính scope gửi bị hủy thì mới ném tiếp (`ensureActive`).
- Log của câu bị từ chối chỉ có mã câu, lần thử và mã lỗi. Mã lỗi là chữ từ máy chủ, nên chỉ ghi khi khớp `[A-Za-z0-9_.-]{1,40}`, khác thì ghi `unreadable`. Không cắt ngắn, vì phần bị cắt vẫn có thể là chữ người học gõ. Ngoại lệ chỉ ghi tên lớp, không ghi message. Ở bản release, R8 có thể đã đổi tên lớp đó.

**Mở bài.**

- `noScoreAtOpening()` khác `null` thì hiện màn của KB-11 ngay, không tải file. Còn lại: tạo `LessonFiles`, chờ `preload()`, đọc `PinyinPreference.shown`, rồi mới tạo `LessonRun`, vì giờ của câu đầu tính từ lúc đó.
- Lỗi kết nối khi thông báo mất mạng đang phủ màn thì giữ trạng thái đang tải tới khi thông báo đóng. `recovered` phát thì tự tải lại một lần. Không phát thì hiện lỗi. Không có thông báo nào thì hiện lỗi ngay. "Thử lại" là lần tải mới, có lượt tự tải lại riêng, và hủy lần cũ đang chờ.
- `NetworkDialogController` đổi `dialogShown` thành `false` ngay trước khi phát `recovered`, nên `LoadFailed` có thể đứng trong khoảnh khắc trước `Loading`.

**Trong bài.**

- `LessonRun` chỉ đổi khi ViewModel gọi nó, nên sau mỗi lời gọi ViewModel tự chạy `follow()` và không theo dõi `run.state`. `follow()` gọi `files.enter` đúng một lần khi vào câu mới, gửi khi bài vừa chốt, rồi vẽ lại. Chỉ `files.state` và `pinyin.shown` được theo dõi.
- Mỗi lượt học có một scope con của `viewModelScope`. "Học lại" hủy scope đó, tạo `LessonFiles`, `LessonRun`, `LessonSounds` mới từ bài đã có trong bộ nhớ, không tải lại bài. Câu trả lời muộn của lượt cũ không chạm lượt mới. Lượt gửi đang chạy vẫn chạy tới khi xong; lượt đã gửi lỗi thì kết quả mất, như khi rời màn.

**Thoát.**

- `onExitClick()` cho cả nút thoát, nút back và "Về lộ trình". Ra ngay hay hỏi theo bảng ở mục 2. `closed` thành `true` thì route rời màn.
- Rời bài gọi `LessonSounds.stop()` trước mọi việc khác, rồi mới hủy scope. Mở hộp hỏi thì tiếng vẫn phát.
- Đang hỏi thì `onQuestionAction` bỏ qua lần chạm: hộp hỏi hiện sau một khung hình, nên một lần chạm "Kiểm tra" vẫn có thể lọt vào và chốt bài. Hai lớp dự phòng: `lesson_exited` chỉ ghi khi bài chưa chốt, và cờ đang hỏi xóa khi đổi câu.

**Ba sự kiện.**

| Sự kiện | Khi nào | Tham số |
| --- | --- | --- |
| `lesson_started` | Vào câu đầu, mỗi lượt học một lần, gồm cả "Học lại". "Tải lại bài" không ghi lại | `lesson_id` |
| `lesson_completed` | Ở màn kết quả và lượt gửi đầu đã có kết cục. Rời màn hay học lại sớm hơn thì ghi lúc đó, theo máy chủ nếu đã trả lời, chưa thì theo điểm app. Gửi lại không ghi thêm, không sửa | `lesson_id`, `passed`, `score` (số nguyên làm tròn xuống, không có khóa khi không có điểm), `speaking_skipped` (lát 1 luôn là 0) |
| `lesson_exited` | Xác nhận thoát khi bài chưa chốt | `lesson_id`, `exercise_index` (lấy từ `progress.current`: đếm từ 1, không tính câu bị bỏ vì thiếu file) |

- Chờ lượt gửi đầu vì chỉ máy chủ biết mọi câu có bị từ chối không. `onCleared` là lưới an toàn cho cách rời màn không qua `onExitClick()`.
- Cả ba dùng `lessonId` của đích điều hướng, không dùng mã trong nội dung bài. Tín hiệu `recorded` và log của lượt gửi dùng mã trong nội dung bài, vì đó là mã máy chủ nhận.

**Hạn chế đã biết.** Hệ thống đóng app thì mất lượt học và kết quả chưa gửi (lát 2). Câu bị máy chủ từ chối vẫn có thể nằm trong `Finished.wrongQuestions`, vì danh sách này lấy từ bài làm trên máy.

**Code.**

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LessonResultSender.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Sends the results of lessons. It works in [scope], which lives as long as the app: a learner who leaves the lesson
 * does not stop a result on its way. Nothing is stored, so a result that was not sent when the app closes is lost.
 */
@Singleton
class LessonResultSender(
    private val repository: LessonRepository,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) : LessonResults {
    @Inject
    constructor(repository: LessonRepository, logger: AppLogger) :
        this(repository, logger, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    private val _recorded = MutableSharedFlow<String>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override val recorded: Flow<String> = _recorded.asSharedFlow()

    /**
     * Starts sending at once. Ends with the result of the server, or with null while the server does not have the
     * whole go at the lesson: then send the same [submission] again. Cancelling the wait does not stop the sending.
     */
    fun send(submission: LessonSubmission): Deferred<LessonResult?> = scope.async {
        val answer = try {
            repository.submit(submission)
        } catch (error: Exception) {
            // Also a CancellationException, such as a timeout inside the call: only the end of [scope] is ours to pass
            // on. Anything else would leave the learner looking at "sending" for good.
            ensureActive()
            // No message: it may hold what the learner answered.
            return@async notSent(submission, error.javaClass.simpleName)
        }
        when (answer) {
            is ApiResult.Success -> accept(submission, answer.value)
            is ApiResult.Failure -> notSent(submission, answer.error.logName())
        }
    }

    private fun accept(submission: LessonSubmission, receipt: SubmissionReceipt): LessonResult? {
        if (receipt.sessionId != submission.sessionId) return notSent(submission, "another session answered")
        logRejected(submission, receipt)
        val result = receipt.lessonResult ?: return notSent(submission, "session incomplete")
        logger.info(TAG, "Lesson ${submission.lessonId}: result recorded, passed=${result.passed}")
        _recorded.tryEmit(submission.lessonId)
        return result
    }

    /** The learner is not told (contract, section 5), so the log is the only trace. */
    private fun logRejected(submission: LessonSubmission, receipt: SubmissionReceipt) {
        val sent = submission.results.associateBy { it.attemptId }
        receipt.attempts.forEach { attempt ->
            val status = attempt.status as? AttemptStatus.Rejected ?: return@forEach
            val result = sent[attempt.attemptId]
            val question = if (result == null) "unknown, try 0" else "${result.exerciseId}, try ${result.tryNumber}"
            logger.warn(TAG, "Question $question rejected: ${logCode(status.errorCode)}")
        }
    }

    private fun notSent(submission: LessonSubmission, reason: String): LessonResult? {
        logger.warn(TAG, "Lesson ${submission.lessonId}: result not sent, $reason")
        return null
    }

    private companion object {
        const val TAG = "lesson-result"
    }
}
```

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LessonResults.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import kotlinx.coroutines.flow.Flow

/** What the rest of the app may know about the results that [LessonResultSender] sends. */
interface LessonResults {
    /**
     * The id of a lesson, each time the server has recorded a whole go at it: the learning path may have changed.
     * Only for those who listen at that moment; whoever comes later loads the path anyway.
     */
    val recorded: Flow<String>
}
```

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LogNames.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

/** For log lines. Written out because R8 renames the classes in release builds. */
fun ApiError.logName(): String = when (this) {
    ApiError.Network -> "network"
    is ApiError.Server -> "server code=${logCode(code)}"
    ApiError.InvalidResponse -> "invalid_response"
    ApiError.NoServer -> "no_server"
}

/**
 * An error code of the server as it may stand in a log line. It is text from outside: anything that does not look like
 * a code is left out as a whole, because a part of it could still be what the learner typed.
 */
internal fun logCode(code: String?): String = when {
    code == null -> "none"
    CODE.matches(code) -> code
    else -> "unreadable"
}

private val CODE = Regex("[A-Za-z0-9_.-]{1,40}")
```

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/di/LessonResultsModule.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.di

import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.api.LessonResults
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface LessonResultsModule {
    /** The sender is a singleton, so whoever listens hears the one that the lesson sends with. */
    @Binds
    fun bindLessonResults(sender: LessonResultSender): LessonResults
}
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.SettledLesson
import com.vglstudio.tuthanh.core.exercise.run.shownPercent
import kotlinx.coroutines.CoroutineScope

/** One go at [lesson] and what the ViewModel remembers about it. Learning it again is a new one. */
internal class LessonAttempt(
    val lesson: Lesson,
    val files: LessonFiles,
    val run: LessonRun,
    val sounds: LessonSounds,
    /** Ends with this go at the lesson, so nothing of it reaches the next one. */
    val scope: CoroutineScope,
) {
    /** The question whose files were asked for last. */
    var enteredId: String? = null
    var askingToExit = false
    var reloading = false

    /** Null until the score is final. */
    var sending: Sending? = null

    /** What the server said. Null until then. */
    var result: LessonResult? = null
    var completedLogged = false

    enum class Sending { RUNNING, FAILED, DONE }

    val settled: SettledLesson? get() = run.state.value.settled
    val isFinished: Boolean get() = run.state.value.stage is LessonStage.Finished

    /** The server decides as soon as it has answered. */
    private fun outcome(settled: SettledLesson): LessonOutcome {
        val answer = result
        val percent = if (answer == null) settled.score.percent else answer.score
        val passed = answer?.passed ?: settled.score.passed
        return when {
            percent != null -> LessonOutcome.Scored(percent, passed)
            passed -> LessonOutcome.Studied
            else -> LessonOutcome.NotScored
        }
    }

    private fun delivery(): ResultDelivery = when (sending) {
        Sending.FAILED -> ResultDelivery.NotSent
        Sending.DONE -> ResultDelivery.Sent(
            openLesson = result?.takeIf { it.passed }?.nextLesson?.takeIf { it.lockReason == null },
        )
        else -> ResultDelivery.Sending
    }

    fun finished(settled: SettledLesson): LessonUiState.Finished {
        val wrong = settled.submission.results
            .filter { it.tryNumber == 1 && it.outcome == AttemptOutcome.WRONG }
            .map { it.exerciseId }
            .toSet()
        return LessonUiState.Finished(
            title = lesson.title,
            passScore = lesson.passScore,
            outcome = outcome(settled),
            delivery = delivery(),
            wrongQuestions = lesson.exercises.filter { it.id in wrong },
            newWords = lesson.newWordIds.mapNotNull { lesson.words[it] },
        )
    }

    /**
     * Spec lesson, section 6. A lesson without a percentage leaves `score` out. [lessonId] is the one of the
     * destination, as in the other events.
     */
    fun completedEvent(lessonId: String, settled: SettledLesson): AnalyticsEvent {
        val outcome = outcome(settled)
        val scored = outcome as? LessonOutcome.Scored
        val skipped = settled.submission.results.count { it.outcome == AttemptOutcome.SKIPPED }
        return AnalyticsEvent(
            LessonViewModel.EVENT_COMPLETED,
            buildMap {
                put(LessonViewModel.PARAM_LESSON_ID, lessonId)
                put("passed", (scored?.passed ?: (outcome == LessonOutcome.Studied)).toString())
                if (scored != null) put("score", shownPercent(scored.percent).toString())
                put("speaking_skipped", skipped.toString())
            },
        )
    }
}
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonUiState.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.NoScoreReason

/** Everything the lesson screen needs to draw itself, from opening a lesson to its result. */
sealed interface LessonUiState {
    /** Also while the network dialog covers a first load that failed. [title] is null if the caller gave none. */
    data class Loading(val title: String?) : LessonUiState

    data class LoadFailed(val title: String?) : LessonUiState

    /** Give [files] to both the question frame and `rememberQuestionAudio`: they have to see the same moment. */
    data class Learning(
        val question: LessonStage.Asking,
        val progress: LessonProgress,
        /** Every word of the lesson by id. */
        val words: Map<String, Word>,
        val files: LessonFilesState,
        val sounds: LessonSounds,
        val pinyinShown: Boolean,
        /** Ask the learner whether to leave: the part already done would be lost. */
        val askingToExit: Boolean,
    ) : LessonUiState

    /**
     * No question is left that could give a score (spec lesson, KB-11). Nothing was sent. [reloading] is true while
     * "Tải lại bài" looks for the missing files: the exit button still works, the reload button does not.
     */
    data class NoScore(val reason: NoScoreReason, val reloading: Boolean) : LessonUiState

    /** The result screen. */
    data class Finished(
        val title: String,
        /** What the lesson asks for, in percent, exact. */
        val passScore: Double,
        val outcome: LessonOutcome,
        val delivery: ResultDelivery,
        /** Questions whose first answer was wrong, in the order of the lesson. */
        val wrongQuestions: List<Exercise>,
        val newWords: List<Word>,
    ) : LessonUiState
}

/** Worked out by the app until the server has answered, then always what the server said. */
sealed interface LessonOutcome {
    /** [percent] is exact. Show it with `shownPercent`. */
    data class Scored(val percent: Double, val passed: Boolean) : LessonOutcome

    /** A lesson without scored questions: done is passed, and there is no percentage. */
    data object Studied : LessonOutcome

    /** The server refused every question that counted. Neither passed nor failed: offer the lesson again. */
    data object NotScored : LessonOutcome
}

sealed interface ResultDelivery {
    data object Sending : ResultDelivery

    /** Offer "Gửi lại", and do not say that the next lesson is open. */
    data object NotSent : ResultDelivery

    /** [openLesson] is the next lesson if this one was passed and the learner may open it now. */
    data class Sent(val openLesson: NextLesson?) : ResultDelivery
}
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonViewModel.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.logName
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import com.vglstudio.tuthanh.core.exercise.question.ExerciseTypeRegistry
import com.vglstudio.tuthanh.core.exercise.question.LessonSounds
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.noScoreAtOpening
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus

/**
 * One lesson, from loading it to the answer of the server to its result (spec lesson, KB-1, KB-2, KB-11, KB-36,
 * KB-37). The rules of the questions are in [LessonRun]; this class ties it to files, sounds, the server and events.
 *
 * Only this class moves the run on, so it looks at the run right after doing so, in [follow], and never collects its
 * state. The result is sent by [LessonResultSender], which goes on when this screen is gone.
 */
@HiltViewModel
class LessonViewModel @Inject constructor(
    savedState: SavedStateHandle,
    /** For the question frame. */
    val exerciseTypes: ExerciseTypeRegistry,
    private val repository: LessonRepository,
    private val sender: LessonResultSender,
    private val assets: RemoteAssets,
    private val player: AudioPlayer,
    private val pinyin: PinyinPreference,
    private val network: NetworkStatus,
    private val analytics: Analytics,
    private val logger: AppLogger,
) : ViewModel() {
    private val lessonId: String = checkNotNull(savedState[ARG_LESSON_ID]) { "No lesson to open" }
    private val title: String? = savedState[ARG_TITLE]

    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading(title))
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    private val _closed = MutableStateFlow(false)

    /** True once the learner has left the lesson: the route goes back. Every other call does nothing from then on. */
    val closed: StateFlow<Boolean> = _closed.asStateFlow()

    private var loadJob: Job? = null

    /** Of the go at the lesson that is on screen, or whose files are loading. */
    private var attemptScope: CoroutineScope? = null
    private var attempt: LessonAttempt? = null

    /** The last load failed for the connection, and was not itself the automatic one. */
    private var loadsAgainOnRecovery = false
    private var pinyinShown = true

    init {
        viewModelScope.launch { network.recovered.collect { onNetworkBack() } }
        viewModelScope.launch {
            pinyin.shown.collect {
                pinyinShown = it
                render()
            }
        }
        load(automatic = false)
    }

    /** "Thử lại" and "Tải lại bài", on the error screen and on those of KB-11. */
    fun onRetry() {
        val state = _uiState.value
        val current = attempt
        when {
            closed.value -> Unit
            state is LessonUiState.LoadFailed -> load(automatic = false)
            state !is LessonUiState.NoScore || state.reloading -> Unit
            // There was nothing to learn in the lesson as it came: ask for the lesson again.
            current == null -> load(automatic = false)
            else -> reloadFiles(current)
        }
    }

    /** A button at the bottom of the question frame. A tap that slips in while the learner is asked does nothing. */
    fun onQuestionAction(action: QuestionAction) {
        val current = attempt?.takeUnless { it.askingToExit } ?: return
        when (action) {
            is QuestionAction.Check -> current.run.answer(action.exerciseId, action.answer)
            is QuestionAction.Retry -> current.run.retry()
            is QuestionAction.Next -> current.run.next(action.exerciseId)
            is QuestionAction.Skip -> current.run.skipForMissingFile(action.exerciseId)
        }
        follow(current)
    }

    fun onPinyinChange(shown: Boolean) {
        viewModelScope.launch { pinyin.setShown(shown) }
    }

    /** "Gửi lại": the same submission with the same ids, so the server counts it once. */
    fun onSendAgain() {
        val current = attempt ?: return
        val settled = current.settled ?: return
        if (!current.isFinished || current.sending != LessonAttempt.Sending.FAILED) return
        logger.info(LOG_TAG, "Lesson $lessonId: sending the result again")
        send(current, settled.submission)
        render()
    }

    /** "Học lại", on the result screen: from the first question, as a new go. */
    fun onLearnAgain() {
        val current = attempt?.takeIf { it.isFinished } ?: return
        logger.info(LOG_TAG, "Lesson $lessonId: learning it again")
        // Its answer may still be on the way, and nobody will wait for it any more.
        logCompleted(current)
        endAttempt()
        _uiState.value = LessonUiState.Loading(current.lesson.title)
        loadJob = viewModelScope.launch { begin(current.lesson) }
    }

    /** The exit button, system back, and "Về lộ trình". Asks first if something would be lost (spec lesson, KB-5). */
    fun onExitClick() {
        if (closed.value) return
        val current = attempt
        val run = current?.run?.state?.value
        if (run != null && run.stage is LessonStage.Asking && run.hasStarted && run.settled == null) {
            current.askingToExit = true
            render()
        } else {
            close()
        }
    }

    fun onExitDismissed() {
        attempt?.askingToExit = false
        render()
    }

    fun onExitConfirmed() {
        val current = attempt?.takeIf { it.askingToExit } ?: return
        val run = current.run.state.value
        close()
        // A go whose score is final was recorded as completed, never as both.
        if (run.settled != null) return
        val index = run.progress.current
        analytics.log(
            AnalyticsEvent(EVENT_EXITED, mapOf(PARAM_LESSON_ID to lessonId, "exercise_index" to index.toString())),
        )
    }

    /** The safety net for a way out that did not go through [onExitClick]. */
    override fun onCleared() {
        attempt?.let(::logCompleted)
    }

    private fun onNetworkBack() {
        if (loadsAgainOnRecovery) load(automatic = true)
    }

    /** [automatic] is the one load that follows a lost connection by itself (spec lesson, KB-1). */
    private fun load(automatic: Boolean) {
        loadsAgainOnRecovery = false
        // It may be a failed one that waits for the network dialog to close.
        loadJob?.cancel()
        _uiState.value = LessonUiState.Loading(title)
        loadJob = viewModelScope.launch {
            when (val answer = repository.loadLesson(lessonId, exerciseTypes.supportedTypes)) {
                is ApiResult.Success -> open(answer.value)
                is ApiResult.Failure -> showLoadFailure(answer.error, automatic)
            }
        }
    }

    private suspend fun showLoadFailure(error: ApiError, automatic: Boolean) {
        logger.warn(LOG_TAG, "Lesson $lessonId did not load: ${error.logName()}")
        loadsAgainOnRecovery = error == ApiError.Network && !automatic
        // The network dialog covers the screen and says why it is still loading. The dialog can also go without the
        // network being back; then only the error and its button are left.
        if (loadsAgainOnRecovery) network.dialogShown.first { !it }
        _uiState.value = LessonUiState.LoadFailed(title)
    }

    private suspend fun open(lesson: Lesson) {
        val reason = lesson.noScoreAtOpening()
        if (reason == null) {
            begin(lesson)
        } else {
            logger.warn(LOG_TAG, "Lesson $lessonId has nothing to learn: $reason")
            _uiState.value = LessonUiState.NoScore(reason, reloading = false)
        }
    }

    private suspend fun begin(lesson: Lesson) {
        val scope = viewModelScope + SupervisorJob(viewModelScope.coroutineContext.job)
        attemptScope = scope
        val files = LessonFiles(lesson, assets, logger, scope)
        files.preload()
        pinyinShown = pinyin.shown.first()
        // Answer times count from here on, so nothing may come between the run and its first question.
        val run = LessonRun(lesson, logger)
        val next = LessonAttempt(lesson, files, run, LessonSounds(player, files, run, scope), scope)
        attempt = next
        logger.info(LOG_TAG, "Lesson $lessonId started")
        analytics.log(AnalyticsEvent(EVENT_STARTED, mapOf(PARAM_LESSON_ID to lessonId)))
        follow(next)
        scope.launch { files.state.collect { render() } }
    }

    /** Call after everything that can move the run on. */
    private fun follow(current: LessonAttempt) {
        val run = current.run.state.value
        val question = (run.stage as? LessonStage.Asking)?.exercise
        if (question?.id != current.enteredId) {
            current.enteredId = question?.id
            // It was asked about a question that is gone.
            current.askingToExit = false
            question?.let(current.files::enter)
        }
        val settled = run.settled
        if (settled != null && current.sending == null) send(current, settled.submission)
        if (current.isFinished && current.sending != LessonAttempt.Sending.RUNNING) logCompleted(current)
        render()
    }

    private fun send(current: LessonAttempt, submission: LessonSubmission) {
        current.sending = LessonAttempt.Sending.RUNNING
        val answer = sender.send(submission)
        current.scope.launch {
            val result = answer.await()
            current.result = result
            current.sending = if (result == null) LessonAttempt.Sending.FAILED else LessonAttempt.Sending.DONE
            follow(current)
        }
    }

    private fun reloadFiles(current: LessonAttempt) {
        current.reloading = true
        render()
        current.scope.launch {
            val found = current.files.reload(current.run.questionsMissingFiles())
            current.reloading = false
            current.run.reopen(found)
            follow(current)
        }
    }

    /**
     * Once for each go at the lesson whose score is final. It waits for the first answer of the server, which alone
     * can tell that there is no score after all; a learner who leaves before it is recorded with the score of the app.
     */
    private fun logCompleted(current: LessonAttempt) {
        val settled = current.settled ?: return
        if (current.completedLogged) return
        current.completedLogged = true
        analytics.log(current.completedEvent(lessonId, settled))
    }

    private fun close() {
        logger.info(LOG_TAG, "Lesson $lessonId left")
        attempt?.let {
            // Now, not in onCleared: that comes only when the next screen is already there.
            it.sounds.stop()
            logCompleted(it)
        }
        loadsAgainOnRecovery = false
        endAttempt()
        _closed.value = true
    }

    /** The screen keeps its last state. */
    private fun endAttempt() {
        loadJob?.cancel()
        attemptScope?.cancel()
        attempt = null
    }

    private fun render() {
        val current = attempt ?: return
        val run = current.run.state.value
        when (val stage = run.stage) {
            is LessonStage.Asking -> _uiState.value = LessonUiState.Learning(
                question = stage,
                progress = run.progress,
                words = current.lesson.words,
                files = current.files.state.value,
                sounds = current.sounds,
                pinyinShown = pinyinShown,
                askingToExit = current.askingToExit,
            )
            is LessonStage.NoScore ->
                _uiState.value = LessonUiState.NoScore(stage.reason, reloading = current.reloading)
            LessonStage.Finished -> run.settled?.let { _uiState.value = current.finished(it) }
        }
    }

    internal companion object {
        /** Names of the arguments of the destination that opens a lesson. */
        const val ARG_LESSON_ID = "lessonId"
        const val ARG_TITLE = "title"
        const val LOG_TAG = "Lesson"
        const val EVENT_STARTED = "lesson_started"
        const val EVENT_COMPLETED = "lesson_completed"
        const val EVENT_EXITED = "lesson_exited"
        const val PARAM_LESSON_ID = "lesson_id"
    }
}
```

`feature/lesson/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.template.android.feature)
}

android {
    namespace = "com.vglstudio.tuthanh.feature.lesson"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:audio"))
    implementation(project(":core:exercise"))
    implementation(project(":core:network"))

    testImplementation(project(":core:api-fake"))
}
```

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LessonResultSender.kt` | Gửi kết quả ngoài vòng đời của màn, phát tín hiệu đã ghi (khung ở commit test) |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LessonResults.kt` | Mặt chỉ đọc của tín hiệu, cho feature khác (khung ở commit test) |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LogNames.kt` | `ApiError.logName()`, lọc mã lỗi của máy chủ (khung ở commit test) |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/di/LessonResultsModule.kt` | Hilt: `LessonResults` là `LessonResultSender` |
| Tạo | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonAttempt.kt` | Một lượt học: trạng thái gửi, kết quả, `lesson_completed` |
| Tạo | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonUiState.kt` | `LessonUiState`, `LessonOutcome`, `ResultDelivery` |
| Tạo | `feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonViewModel.kt` | `LessonViewModel` (khung ở commit test) |
| Sửa | `feature/lesson/build.gradle.kts` | `testImplementation(project(":core:api-fake"))` |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonFixture.kt` | Bài mẫu, máy chủ, mạng, file giả, `LessonHost` |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/MainDispatcherRule.kt` | Như các feature khác |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/LessonResultSenderTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonLearningTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonOpeningTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonSilenceTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonWithFakeServerTest.kt` | Test ở mục 4 |
| Tạo | `feature/lesson/src/test/resources/robolectric.properties` | `sdk=35`, như các module khác |

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có ở ticket này. Chưa có lối nào vào bài học; T-020 nối lối vào sau `feature_lesson_enabled`
- Quảng cáo: Không chạm
- Sự kiện phân tích: `lesson_started`, `lesson_completed`, `lesson_exited`, đúng bảng ở mục 6 của spec `lesson`. Không có dữ liệu cá nhân hay chữ người học
- File R2: Không chạm đường dẫn nào; file của bài tải qua `RemoteAssets` như T-011
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. `:feature:lesson` thêm `testImplementation(project(":core:api-fake"))`, chỉ cho test

### 3.4. Phương án dự phòng

Không có. Toàn bộ code đã chạy thử trên nền ở mục 4.1.

### 3.5. Hành vi đã có bị đổi

Không có. Plan không sửa file Kotlin nào có sẵn: mọi file code và test là file mới, file "Sửa" duy nhất là `feature/lesson/build.gradle.kts`, chỉ thêm một phụ thuộc cho test. Lần chạy `scripts/check.sh` ở mục 4.1 cho thấy mọi test có sẵn vẫn xanh.

## 4. Kiểm thử

Thứ tự làm:

1. Viết các file test, `robolectric.properties`, `feature/lesson/build.gradle.kts`, `LessonUiState.kt` (bản cuối ở mục 3.1) và bốn file khung ở cuối mục này. Chưa viết `LessonAttempt.kt` và `LessonResultsModule.kt`. Chạy lệnh dưới, phải thấy: 76 test, 76 đỏ, `ktlintCheck` qua. Commit test gồm các file đó.
2. Viết các file của mục 3.1, đè lên khung. Chạy lại: mọi test xanh. Chạy `scripts/check.sh`. Commit code.

```bash
./gradlew :core:api:testDebugUnitTest --tests '*LessonResultSenderTest' :feature:lesson:testDebugUnitTest :core:api:ktlintCheck :feature:lesson:ktlintCheck checkModuleDependencies --continue
```

`--tests` chỉ áp cho task đứng ngay trước nó, nên `:feature:lesson` chạy hết test của module.

**Lý do đỏ.** Khung không làm gì: ViewModel đứng ở `Loading(title=null)`, `send()` trả `null` mà không gửi. Phần lớn test của ViewModel vì vậy đỏ ngay ở bước mở bài (`not learning: Loading(title=null)`, `not finished`, `No load is waiting`), hai test tiếng đỏ vì chưa có câu nào để vẽ (`lateinit property audio`), không phải ở câu kiểm riêng của test. Các đột biến bên dưới mới chứng minh câu kiểm riêng có tác dụng. Lỗi biên dịch không tính là đỏ đúng lý do.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-1: hỏi bài với đúng danh sách dạng bài đã đăng ký; tên bài có ngay | Unit test | `LessonOpeningTest.opening_asksForTheTypesThisAppCanShow` |
| KB-1: tải xong vào thẳng câu đầu, `lesson_started` | Unit test | `LessonOpeningTest.loaded_showsTheFirstQuestion` |
| KB-1: máy chủ lỗi thì hiện lỗi, "Thử lại" tải lại | Unit test | `LessonOpeningTest.serverError_showsTheError_andRetryLoads` |
| KB-1: file chưa về sau 10 giây vẫn vào bài; file về sau hiện ở câu | Unit test | `LessonOpeningTest.filesOnTheirWay_holdTheLessonBack_tenSecondsAtMost`, `LessonLearningTest.filesArriving_showInTheState`, `LessonLearningTest.fileThatDidNotCome_isAskedForOnceMore_whenItsQuestionComes` |
| KB-1: lỗi kết nối, thông báo đóng thì tự tải lại đúng một lần | Unit test | `LessonOpeningTest.lostConnection_loadsAgainOnce_whenTheDialogCloses`, `lostConnection_loadedAgain_opensTheLesson`, `networkBackBeforeTheDialogCloses_keepsLoading`, `retryByHand_mayLoadAgainByItselfOnceMore` |
| KB-1: thông báo đóng mà chưa có mạng, hay không có thông báo | Unit test | `LessonOpeningTest.dialogClosedWithoutTheNetwork_showsTheError`, `dialogClosedWithoutTheNetwork_retryLoads`, `lostConnection_withoutDialog_showsTheError` |
| KB-1: có mạng lại giữa bài thì vẫn ở đúng câu | Unit test | `LessonLearningTest.networkBack_keepsTheQuestion` |
| KB-1: "Bỏ qua câu này" | Unit test | `LessonLearningTest.skip_leavesTheQuestionOut` |
| KB-2: trả lời, làm lại, sang câu; chạm hai lần không trả lời thay câu sau | Unit test | `LessonLearningTest.actions_moveTheLessonOn`, `tapDrawnForAnEarlierQuestion_doesNothing` |
| KB-2: lựa chọn Pinyin được lưu, giữ ở câu sau và bài sau | Unit test | `LessonLearningTest.pinyinSwitch_isSaved_andStaysForTheNextQuestion`, `LessonOpeningTest.savedPinyinChoice_isReadBeforeTheFirstQuestion` |
| KB-11: không còn câu tính điểm lúc mở bài thì nói lý do ngay | Unit test | `LessonOpeningTest.nothingThisAppCanScore_saysWhyAtOnce` |
| KB-11, KB-36: "Tải lại bài" được hết, được một phần, vẫn thiếu | Unit test | `LessonOpeningTest.reload_found_asksTheMissingQuestion`, `reload_foundInPart_asksOnlyWhatCameBack`, `reload_stillMissing_staysThere` |
| KB-36: chốt thì gửi ngay, bài vẫn đi tiếp; đang chờ thì có điểm app | Unit test | `LessonResultTest.lastScoredAnswer_isSentAtOnce_andTheLessonGoesOn`, `whileSending_theAppsOwnScoreIsShown` |
| KB-36: máy chủ trả lời thì theo máy chủ, kể cả khi trả lời trước màn kết quả | Unit test | `LessonResultTest.serverAnswer_replacesTheAppsScore`, `answerBeforeTheResultScreen_isKept_andRecordedOnlyThere` |
| KB-36: bài tiếp theo chỉ khi đạt và không khóa | Unit test | `LessonResultTest.nextLesson_isOffered_onlyWhenItIsOpenAndThisOneIsPassed` |
| KB-36: bài chỉ có thẻ là đạt, không có phần trăm | Unit test | `LessonResultTest.lessonOfCards_isPassedWithoutAScore` |
| KB-37: `score` là `null`, `passed` là `false` | Unit test | `LessonResultTest.everyAnswerRefused_isNeitherPassedNorFailed` |
| KB-37: "Học lại" là lượt mới hoàn toàn | Unit test, Robolectric | `LessonResultTest.learnAgain_isANewGo`, `learnAgain_endsTheCoroutinesOfTheFirstGo`, `learnAgain_afterAFailedSending_givesThatResultUp`, `learnAgain_beforeTheResult_doesNothing`, `LessonSilenceTest.learnAgain_startsWithNewFilesAndSounds` |
| Gửi lỗi, `lessonResult` là `null`: giữ điểm, gửi lại cùng mã, lần sau theo máy chủ | Unit test | `LessonResultTest.failedSending_keepsTheScore_andSendsTheSameAgain`, `answerWithoutResult_countsAsNotSent` |
| Rời màn khi đang gửi: vẫn gửi xong, tín hiệu phát một lần; lỗi thì không phát | Unit test | `LessonResultTest.leavingTheResult_doesNotStopTheSending`, `leavingTheResult_thenFailing_tellsNobody`, `LessonResultSenderTest.recordedResult_isReturned_andToldOnce`, `failedCall_hasNoResult_andTellsNobody`, `callerThatGoesAway_doesNotStopTheSending` |
| "Đã ghi" đòi đúng lượt và có `lessonResult` | Unit test | `LessonResultSenderTest.answerWithoutLessonResult_isNotRecordedYet`, `answerToAnotherSession_isNotAResult` |
| Lời gọi ném ngoại lệ hay hết giờ chờ: thành chưa gửi được | Unit test | `LessonResultSenderTest.repositoryThatThrows_countsAsNotSent`, `timeoutInsideTheCall_countsAsNotSent`, `scopeThatEnds_cancelsTheSending` |
| Hàm tạo mà Hilt gọi không chạy trên luồng chính; một đối tượng dùng chung | Unit test | `LessonResultSenderTest.senderOfTheApp_worksOffTheMainThread`, `sender_isSingleton` |
| Log mã câu và mã lỗi của câu bị từ chối; không log nội dung hay câu trả lời | Unit test | `LessonResultSenderTest.rejectedAttempts_areLoggedWithCodeAndQuestion_only`, `codeThatIsNoCode_isNotLogged`, `LessonResultTest.log_hasNoAnswerAndNoContent` |
| App và máy chủ giả tính cùng điểm; gửi lại không tính hai lần; câu bị từ chối đổi điểm | Unit test với `FakeServer` | `LessonWithFakeServerTest.passedLesson_opensTheNextOne`, `appAndServer_giveTheSameScore`, `lostAnswer_isSentAgain_andCountsOnce`, `withheldResult_comesWithTheNextSending`, `refusedAnswer_changesTheScore_toThatOfTheServer` |
| KB-5: ra ngay khi chưa làm gì, đang tải, đang tải lại | Unit test | `LessonLearningTest.exit_beforeAnythingIsDone_closesAtOnce`, `LessonOpeningTest.exitWhileLoading_closes_andNothingBeginsLater`, `exitWhileFilesAreLoading_neverStartsTheLesson`, `exitAfterALostConnection_loadsNothingLater`, `exitWhileReloading_closesWithoutAsking` |
| KB-5: hỏi khi có phần sẽ mất; ở lại; thoát | Unit test | `LessonLearningTest.exit_afterACard_asksFirst`, `exitDismissed_letsTheLearnerGoOn`, `exitConfirmed_closes_andIsRecordedOnce`, `exitConfirmed_withoutAQuestion_doesNothing`, `tapThatSlipsInWhileAsked_doesNothing`, `afterClosing_tapsDoNothing` |
| Thoát thì tiếng dừng ngay | Test giao diện Robolectric | `LessonSilenceTest.askingToExit_letsTheSoundGoOn_confirmingStopsIt`, `exitWithoutAsking_stopsTheSound_andNoneStartsLater`, `exit_stopsTheSound_beforeAnyCoroutineRuns` |
| Mục 6: `lesson_completed` ghi một lần, theo kết cục của lượt gửi đầu | Unit test | `LessonResultTest.failedSending_isRecordedAtOnce_andNotChangedLater`, `exitOnceTheScoreIsFinal_isACompletedLesson`, `exitBeforeTheResultScreen_withTheAnswerHere_recordsTheServersScore`, `screenGoneOnceTheScoreIsFinal_isACompletedLesson` |
| Mục 6: cả ba sự kiện mang mã của bài đã mở | Unit test | `LessonWithFakeServerTest.everyEvent_namesTheLessonThatWasOpened` |

Chưa có màn nào dùng ViewModel nên ticket không có kiểm tra thủ công; T-017 và T-020 kiểm trên máy.

**Ngoại lệ viết test trước:** `LessonResultsModule.kt`, chỉ là phần nối Hilt, đã thử ở mục 4.1. Ở khung, `LessonUiState.kt` là bản cuối vì chỉ có kiểu dữ liệu.

**Đột biến đối chứng.** Đã thử 76 đột biến trên code cuối, nền `96439cc`: 73 có test đỏ, 3 còn sống (lý do ở dưới). Phiên chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Cột cuối là số test đỏ đã thấy và một test trong số đó. Khoảng trắng đầu dòng đã bỏ trong bảng.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| r01 | `LessonResultSender.kt` | `if (receipt.sessionId != submission.sessionId) return notSent(submission, "another session answered")` | bỏ | 1, `answerToAnotherSession_isNotAResult` |
| r02 | `LessonResultSender.kt` | `logRejected(submission, receipt)` | `logRejected(submission, receipt)`<br>`_recorded.tryEmit(submission.lessonId)` | 2, `answerWithoutLessonResult_isNotRecordedYet` |
| r03, chạy lại | `LessonResultSender.kt` | `_recorded.tryEmit(submission.lessonId)` | bỏ | 13, `senderOfTheApp_worksOffTheMainThread` |
| r04 | `LessonResultSender.kt` | `= scope.async {` | `= scope.async(start = kotlinx.coroutines.CoroutineStart.LAZY) {` | 6, `rejectedAttempts_areLoggedWithCodeAndQuestion_only` |
| r05, chạy lại | `LogNames.kt` | `else -> "unreadable"` | `else -> code` | 3, `codeThatIsNoCode_isNotLogged` |
| r06 | `LogNames.kt` | `else -> "unreadable"` | `else -> code.take(40)` | 3, `codeThatIsNoCode_isNotLogged` |
| r07 | `LessonResultSender.kt` | `"${result.exerciseId}, try` | `"${result.attemptId}, try` | 2, `rejectedAttempts_areLoggedWithCodeAndQuestion_only` |
| r08 | `LessonResultSender.kt` | `logRejected(submission, receipt)` | bỏ | 2, `rejectedAttempts_areLoggedWithCodeAndQuestion_only` |
| r09 | `LessonResultSender.kt` | `catch (error: Exception) {` | `catch (error: NoSuchFieldException) {` | 2, `repositoryThatThrows_countsAsNotSent` |
| r10, chạy lại | `LessonResultSender.kt` | `ensureActive()` | `if (error is kotlinx.coroutines.CancellationException) throw error` | 2, `repositoryThatThrows_countsAsNotSent` |
| r11 | `LessonResultSender.kt` | `ensureActive()` | bỏ | 1, `scopeThatEnds_cancelsTheSending` |
| r12, chạy lại | `LessonResultSender.kt` | `error.javaClass.simpleName` | `error.toString()` | 2, `repositoryThatThrows_countsAsNotSent` |
| r13 | `LessonResultSender.kt` | `SupervisorJob() + Dispatchers.Default` | `SupervisorJob() + Dispatchers.Unconfined` | 1, `senderOfTheApp_worksOffTheMainThread` |
| r14, chạy lại | `LessonResultSender.kt` | `@Singleton`<br>và<br>`import javax.inject.Singleton` | bỏ<br>và<br>bỏ | 1, `sender_isSingleton` |
| r15 | `LessonResultSender.kt` | `extraBufferCapacity = 1,`<br>`onBufferOverflow = BufferOverflow.DROP_OLDEST,`<br>và<br>`import kotlinx.coroutines.channels.BufferOverflow` | bỏ<br>và<br>bỏ | 13, `senderOfTheApp_worksOffTheMainThread` |
| o01, chạy lại | `LessonViewModel.kt` | `ApiError.Network && !automatic` | `ApiError.Network` | 1, `lostConnection_loadsAgainOnce_whenTheDialogCloses` |
| o02 | `LessonViewModel.kt` | `if (loadsAgainOnRecovery) load(automatic = true)` | `Unit` | 6, `retryByHand_mayLoadAgainByItselfOnceMore` |
| o03 | `LessonViewModel.kt` | `error == ApiError.Network && !automatic` | `!automatic` | 1, `serverError_showsTheError_andRetryLoads` |
| o04 | `LessonViewModel.kt` | `if (loadsAgainOnRecovery) network.dialogShown.first { !it }` | bỏ | 1, `lostConnection_loadsAgainOnce_whenTheDialogCloses` |
| o05 | `LessonViewModel.kt` | `if (loadsAgainOnRecovery) network.dialogShown` | `network.dialogShown` | 1, `lostConnection_loadsAgainOnce_whenTheDialogCloses` |
| o06, chạy lại | `LessonViewModel.kt` | `if (loadsAgainOnRecovery) network.dialogShown.first { !it }` | `if (loadsAgainOnRecovery && network.dialogShown.value) return` | 2, `dialogClosedWithoutTheNetwork_retryLoads` |
| o07 | `LessonViewModel.kt` | `loadJob?.cancel()`<br>`_uiState` | `_uiState` | 1, `networkBackBeforeTheDialogCloses_keepsLoading` |
| o08 | `LessonViewModel.kt` | `loadsAgainOnRecovery = false`<br>`// It may` | `// It may` | 2, `retryByHand_mayLoadAgainByItselfOnceMore` |
| o09 | `LessonViewModel.kt` | `files.preload()` | bỏ | 3, `fileThatDidNotCome_isAskedForOnceMore_whenItsQuestionComes` |
| o10 | `LessonViewModel.kt` | `pinyinShown = pinyin.shown.first()` | bỏ | 1, `savedPinyinChoice_isReadBeforeTheFirstQuestion` |
| o11, chạy lại | `LessonViewModel.kt` | `exerciseTypes.supportedTypes` | `setOf("intro")` | 7, `opening_asksForTheTypesThisAppCanShow` |
| o12 | `LessonViewModel.kt` | `val reason = lesson.noScoreAtOpening()` | `val reason = lesson.noScoreAtOpening().takeIf { false }` | 1, `nothingThisAppCanScore_saysWhyAtOnce` |
| o13 | `LessonViewModel.kt` | `current == null -> load(automatic = false)` | `current == null -> Unit` | 1, `nothingThisAppCanScore_saysWhyAtOnce` |
| o14, chạy lại | `LessonViewModel.kt` | `state !is LessonUiState.NoScore \|\| state.reloading -> Unit` | `state !is LessonUiState.NoScore -> Unit` | 1, `reload_stillMissing_staysThere` |
| o15, chạy lại | `LessonViewModel.kt` | `current.run.reopen(found)` | `current.run.reopen(current.run.questionsMissingFiles().map { it.id }.toSet())` | 2, `reload_foundInPart_asksOnlyWhatCameBack` |
| o16 | `LessonViewModel.kt` | `current.reloading = false` | bỏ | 2, `reload_found_asksTheMissingQuestion` |
| o17 | `LessonViewModel.kt` | `savedState[ARG_TITLE]` | `null` | 13, `nothingThisAppCanScore_saysWhyAtOnce` |
| l01 | `LessonViewModel.kt` | `question?.let(current.files::enter)` | bỏ | 1, `fileThatDidNotCome_isAskedForOnceMore_whenItsQuestionComes` |
| l02 | `LessonViewModel.kt` | `question?.let(current.files::enter)`<br>`}` | `}`<br>`question?.let(current.files::enter)` | 1, `fileThatDidNotCome_isAskedForOnceMore_whenItsQuestionComes` |
| l03 | `LessonViewModel.kt` | `scope.launch { files.state.collect { render() } }` | bỏ | 2, `filesArriving_showInTheState` |
| l04 | `LessonViewModel.kt` | `viewModelScope.launch { pinyin.setShown(shown) }` | `pinyinShown = shown; render()` | 1, `pinyinSwitch_isSaved_andStaysForTheNextQuestion` |
| l05 | `LessonViewModel.kt` | `pinyinShown = it`<br>`render()` | `pinyinShown = it` | 1, `pinyinSwitch_isSaved_andStaysForTheNextQuestion` |
| l06 | `LessonViewModel.kt` | `current.run.skipForMissingFile(action.exerciseId)` | `Unit` | 6, `skip_leavesTheQuestionOut` |
| x01, chạy lại | `LessonViewModel.kt` | `it.sounds.stop()` | bỏ | 1, `exit_stopsTheSound_beforeAnyCoroutineRuns` |
| x02 | `LessonViewModel.kt` | `current.askingToExit = true` | `current.askingToExit = true`<br>`current.sounds.stop()` | 1, `askingToExit_letsTheSoundGoOn_confirmingStopsIt` |
| x03 | `LessonViewModel.kt` | `attemptScope?.cancel()` | bỏ | 2, `learnAgain_endsTheCoroutinesOfTheFirstGo` |
| x04 | `LessonViewModel.kt` | `&& run.settled == null) {` | `) {` | 2, `exitBeforeTheResultScreen_withTheAnswerHere_recordsTheServersScore` |
| x05 | `LessonViewModel.kt` | `&& run.hasStarted` | bỏ | 3, `exit_beforeAnythingIsDone_closesAtOnce` |
| x06 | `LessonViewModel.kt` | `} else {`<br>`close()`<br>`}`<br>`}`<br>`fun onExitDismissed` | `} else {`<br>`analytics.log(AnalyticsEvent(EVENT_EXITED, mapOf(PARAM_LESSON_ID to lessonId)))`<br>`close()`<br>`}`<br>`}`<br>`fun onExitDismissed` | 8, `exit_beforeAnythingIsDone_closesAtOnce` |
| x07, chạy lại | `LessonViewModel.kt` | `attempt?.takeUnless { it.askingToExit } ?: return` | `attempt ?: return` | 1, `tapThatSlipsInWhileAsked_doesNothing` |
| x08 | `LessonViewModel.kt` | `if (run.settled != null) return` | bỏ | không có, xem dưới |
| x09 | `LessonViewModel.kt` | `current.askingToExit = false` | bỏ | không có, xem dưới |
| x10 | `LessonViewModel.kt` | `attempt?.takeUnless { it.askingToExit } ?: return`<br>và<br>`if (run.settled != null) return` | `attempt ?: return`<br>và<br>bỏ | 1, `tapThatSlipsInWhileAsked_doesNothing` |
| x11 | `LessonViewModel.kt` | `attempt?.takeUnless { it.askingToExit } ?: return`<br>và<br>`current.askingToExit = false` | `attempt ?: return`<br>và<br>bỏ | 1, `tapThatSlipsInWhileAsked_doesNothing` |
| x12 | `LessonViewModel.kt` | `attempt?.takeUnless { it.askingToExit } ?: return`<br>và<br>`if (run.settled != null) return`<br>và<br>`current.askingToExit = false` | `attempt ?: return`<br>và<br>bỏ<br>và<br>bỏ | 1, `tapThatSlipsInWhileAsked_doesNothing` |
| x13 | `LessonViewModel.kt` | `attempt?.askingToExit = false` | bỏ | 2, `exit_afterACard_asksFirst` |
| x14 | `LessonViewModel.kt` | `attempt?.takeIf { it.askingToExit } ?: return`<br>`val run` | `attempt ?: return`<br>`val run` | 2, `exitDismissed_letsTheLearnerGoOn` |
| x15, chạy lại | `LessonViewModel.kt` | `private fun endAttempt() {`<br>`loadJob?.cancel()` | `private fun endAttempt() {` | 1, `exitWhileFilesAreLoading_neverStartsTheLesson` |
| x16 | `LessonViewModel.kt` | `loadsAgainOnRecovery = false`<br>`endAttempt()` | `endAttempt()` | 1, `exitAfterALostConnection_loadsNothingLater` |
| x17 | `LessonViewModel.kt` | `_closed.value = true` | bỏ | 6, `exitConfirmed_closes_andIsRecordedOnce` |
| e01, chạy lại | `LessonViewModel.kt` | `if (settled != null && current.sending == null)` | `if (settled != null && current.isFinished && current.sending == null)` | 3, `answerBeforeTheResultScreen_isKept_andRecordedOnlyThere` |
| e02, chạy lại | `LessonViewModel.kt` | `if (!current.isFinished \|\| current.sending != LessonAttempt.Sending.FAILED) return` | `if (!current.isFinished) return` | 1, `failedSending_keepsTheScore_andSendsTheSameAgain` |
| e03 | `LessonAttempt.kt` | `else -> LessonOutcome.NotScored` | `else -> LessonOutcome.Studied` | 1, `everyAnswerRefused_isNeitherPassedNorFailed` |
| e04 | `LessonAttempt.kt` | `?.takeIf { it.passed }` | bỏ | 3, `nextLesson_isOffered_onlyWhenItIsOpenAndThisOneIsPassed` |
| e05 | `LessonAttempt.kt` | `?.takeIf { it.lockReason == null }` | bỏ | 1, `nextLesson_isOffered_onlyWhenItIsOpenAndThisOneIsPassed` |
| e06, chạy lại | `LessonViewModel.kt` | `if (current.isFinished && current.sending != LessonAttempt.Sending.RUNNING)` | `if (current.isFinished)` | 6, `reload_found_asksTheMissingQuestion` |
| e07, chạy lại | `LessonViewModel.kt` | `if (current.completedLogged) return` | bỏ | 4, `failedSending_keepsTheScore_andSendsTheSameAgain` |
| e08 | `LessonViewModel.kt` | `attempt?.let(::logCompleted)` | bỏ | 1, `screenGoneOnceTheScoreIsFinal_isACompletedLesson` |
| e09 | `LessonViewModel.kt` | `logCompleted(current)`<br>`endAttempt()` | `logCompleted(current)`<br>`attempt = null` | 1, `learnAgain_endsTheCoroutinesOfTheFirstGo` |
| e10, chạy lại | `LessonViewModel.kt` | `logCompleted(current)`<br>`endAttempt()` | `endAttempt()` | 1, `learnAgain_isANewGo` |
| e11 | `LessonViewModel.kt` | `attempt?.takeIf { it.isFinished } ?: return` | `attempt ?: return` | 1, `learnAgain_beforeTheResult_doesNothing` |
| e12 | `LessonAttempt.kt` | `PARAM_LESSON_ID, lessonId)` | `PARAM_LESSON_ID, lesson.id)` | 1, `everyEvent_namesTheLessonThatWasOpened` |
| e13 | `LessonViewModel.kt` | `current.sending != LessonAttempt.Sending.RUNNING) logCompleted` | `current.sending == LessonAttempt.Sending.DONE) logCompleted` | 1, `failedSending_isRecordedAtOnce_andNotChangedLater` |
| e14 | `LessonViewModel.kt` | `if (current.isFinished && current.sending != LessonAttempt.Sending.RUNNING)` | `if (current.sending != null && current.sending != LessonAttempt.Sending.RUNNING)` | 1, `answerBeforeTheResultScreen_isKept_andRecordedOnlyThere` |
| e15, chạy lại | `LessonViewModel.kt` | `it.sounds.stop()`<br>`logCompleted(it)` | `it.sounds.stop()` | 3, `exitBeforeTheResultScreen_withTheAnswerHere_recordsTheServersScore` |
| e16, chạy lại | `LessonAttempt.kt` | `if (answer == null) settled.score.percent else answer.score` | `settled.score.percent` | 7, `answerBeforeTheResultScreen_isKept_andRecordedOnlyThere` |
| e17 | `LessonAttempt.kt` | `answer?.passed ?: settled.score.passed` | `settled.score.passed` | 7, `answerBeforeTheResultScreen_isKept_andRecordedOnlyThere` |
| e18 | `LessonViewModel.kt` | `val files = LessonFiles(lesson, assets, logger, scope)`<br>và<br>`private var loadJob: Job? = null` | `val files = keptFiles ?: LessonFiles(lesson, assets, logger, scope).also { keptFiles = it }`<br>và<br>`private var loadJob: Job? = null`<br>`private var keptFiles: LessonFiles? = null` | 1, `learnAgain_startsWithNewFilesAndSounds` |
| e19 | `LessonAttempt.kt` | `it.tryNumber == 1 &&` | bỏ | không có, xem dưới |
| e20 | `LessonViewModel.kt` | `current.run.reopen(found)` | `current.run.reopen(found)`<br>`analytics.log(AnalyticsEvent(EVENT_STARTED, mapOf(PARAM_LESSON_ID to lessonId)))` | 1, `reload_found_asksTheMissingQuestion` |
| e21 | `LessonAttempt.kt` | `shownPercent(scored.percent)` | `Math.round(scored.percent)` | 1, `answerBeforeTheResultScreen_isKept_andRecordedOnlyThere` |

**3 đột biến còn sống:**

- x08 (ghi `lesson_exited` cả khi bài đã chốt) và x09 (không xóa cờ đang hỏi khi đổi câu) là hai lớp dự phòng. Khi đang hỏi, `onQuestionAction` bỏ qua mọi lần chạm, nên bài không thể chốt hay đổi câu, và không test nào tới được hai nhánh này qua hàm công khai. Bỏ lớp chặn chính, một mình (x07) hay cùng hai lớp này (x10 tới x12), đều có test đỏ. Giữ lại vì ghi cả hai sự kiện cho một lượt là số liệu sai mà không ai thấy.
- e19 (câu sai tính cả lần trả lời hai) không đổi hành vi: lần hai chỉ có khi lần một đã sai. Giữ điều kiện cho rõ nghĩa "điểm theo lần đầu".

**Test.** `LessonFixture.kt` có `LessonHost`, dựng một `LessonViewModel` với `LessonFiles`, `LessonRun`, `LessonSounds`, `LessonResultSender` thật và máy chủ trả lời khi test bảo. `LessonWithFakeServerTest` dùng `FakeServer` của T-004. `LessonSilenceTest` vẽ câu trong một màn không có hình, vì tiếng chỉ bắt đầu từ giao diện.

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptReceipt
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.api.LessonSection
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SectionFeedback
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Streak
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.api.fake.BundledAssetSource
import com.vglstudio.tuthanh.core.api.fake.FakeRemoteAssets
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.FakeAudioPlayer
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import com.vglstudio.tuthanh.core.exercise.question.ExerciseType
import com.vglstudio.tuthanh.core.exercise.question.ExerciseTypeRegistry
import com.vglstudio.tuthanh.core.exercise.question.Question
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher

internal const val LESSON = "hsk1-u02-l03"
internal const val TITLE = "Đây là sách"

/** Packed with the fake server, so [FakeRemoteAssets] finds them. */
internal val SHU = AssetPath("audio/v1/w_shu.m4a")
internal val DONGXI = AssetPath("audio/v1/w_dongxi.m4a")

internal fun word(id: String, audio: AssetPath? = SHU) =
    Word(id, hanzi = "书", syllables = emptyList(), meaning = "sách", sinoVietnamese = null, audio, hskLevel = 1)

internal fun card(id: String, audio: AssetPath = SHU) = IntroExercise(
    id = id,
    wordIds = listOf("w_shu"),
    explanation = null,
    blocks = listOf(IntroBlock.WordCard(word("w_shu", audio), image = null)),
)

/** The right option is `a`. With [sound], the question cannot be answered without that file. */
internal fun choose(id: String, sound: AssetPath? = null) = ChooseMeaningExercise(
    id = id,
    wordIds = listOf("w_shu"),
    explanation = null,
    prompt = if (sound == null) MeaningPrompt.Text("sách") else MeaningPrompt.Listen(sound, hanzi = "书"),
    options = listOf("a", "b", "c").map { MeaningOption(it, OptionLabel.Meaning("nghĩa $it"), whyWrong = null) },
    answerId = "a",
)

internal fun lessonOf(vararg exercises: Exercise, skipped: List<SkippedExercise> = emptyList()) = Lesson(
    id = LESSON,
    version = 3,
    title = TITLE,
    hskLevel = 1,
    passScore = 80.0,
    newWordIds = listOf("w_shu", "w_ren"),
    words = listOf("w_ren", "w_wo", "w_shu").associateWith { word(it) },
    sections = listOf(LessonSection("learn", SectionFeedback.IMMEDIATE, exercises.toList())),
    skipped = skipped,
)

internal fun skipped(id: String, reason: OmitReason) = SkippedExercise(id, type = null, reason, scored = true)

internal val NEXT = NextLesson("hsk1-u02-l04", "Người Trung Quốc", Access.FREE, lockReason = null)
internal val NEXT_LOCKED = NEXT.copy(lockReason = LockReason.PREMIUM)

internal fun result(score: Double?, passed: Boolean, next: NextLesson? = NEXT) = LessonResult(
    score = score,
    passed = passed,
    nextLesson = next,
    streak = Streak(days = 1, increased = true, studiedDatesThisWeek = emptyList()),
    minutesToday = 5,
    dailyGoalMinutes = 10,
    dueWordCount = 0,
)

/** Answers when the test says so. */
internal class ControlledLessonRepository : LessonRepository {
    val loads = mutableListOf<Pair<String, Set<String>>>()
    val submissions = mutableListOf<LessonSubmission>()
    private var loading = CompletableDeferred<ApiResult<Lesson>>()
    private var submitting = CompletableDeferred<ApiResult<SubmissionReceipt>>()

    override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> {
        loads += lessonId to supportedTypes
        return CompletableDeferred<ApiResult<Lesson>>().also { loading = it }.await()
    }

    override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> {
        submissions += submission
        return CompletableDeferred<ApiResult<SubmissionReceipt>>().also { submitting = it }.await()
    }

    fun give(lesson: Lesson) = check(loading.complete(ApiResult.Success(lesson))) { "No load is waiting" }

    fun failLoad(error: ApiError) = check(loading.complete(ApiResult.Failure(error))) { "No load is waiting" }

    fun record(result: LessonResult?) {
        val submission = submissions.last()
        val attempts = submission.results.map { AttemptReceipt(it.attemptId, AttemptStatus.Recorded) }
        val receipt = SubmissionReceipt(submission.sessionId, attempts, result)
        check(submitting.complete(ApiResult.Success(receipt))) { "No submission is waiting" }
    }

    fun failSubmit() = check(submitting.complete(ApiResult.Failure(ApiError.Server()))) { "No submission is waiting" }
}

internal class FakeNetworkStatus : NetworkStatus {
    override val dialogShown = MutableStateFlow(false)
    override val recovered = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun comeBack() {
        dialogShown.value = false
        check(recovered.tryEmit(Unit)) { "Nobody took the event" }
    }
}

/** [saved] is null while the device has not answered yet. */
internal class FakePinyinPreference(saved: Boolean? = true) : PinyinPreference {
    val saved = MutableStateFlow(saved)
    override val shown: Flow<Boolean> = this.saved.filterNotNull()

    override suspend fun setShown(shown: Boolean) {
        saved.value = shown
    }
}

internal class RecordingAnalytics : Analytics {
    val events = mutableListOf<AnalyticsEvent>()

    override fun log(event: AnalyticsEvent) {
        events += event
    }
}

/** Counts what is asked for, and keeps every answer back while [gate] is set. */
internal class WatchedAssets(private val assets: RemoteAssets) : RemoteAssets {
    val asked = mutableListOf<AssetPath>()
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun load(path: AssetPath): AssetResult {
        asked += path
        gate?.await()
        return assets.load(path)
    }
}

private class NoLook(override val type: String) : ExerciseType<Exercise> {
    @Composable
    override fun Content(question: Question<Exercise>) = Unit
}

/** A lesson screen without its looks: everything around one [LessonViewModel]. */
@OptIn(ExperimentalCoroutinesApi::class)
internal class LessonHost(folder: File, repository: LessonRepository? = null, pinyinSaved: Boolean? = true) {
    val server = ControlledLessonRepository()
    val network = FakeNetworkStatus()
    val bundled = BundledAssetSource(folder, {}, UnconfinedTestDispatcher())
    val assets = WatchedAssets(FakeRemoteAssets(bundled))
    val player = FakeAudioPlayer()
    val pinyin = FakePinyinPreference(pinyinSaved)
    val analytics = RecordingAnalytics()
    val logger = RecordingAppLogger()

    /** Lessons told as recorded, as the learning path will hear it. */
    val recorded = mutableListOf<String>()

    private val lessons = repository ?: server
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val sender = LessonResultSender(lessons, logger, appScope)
    private val store = ViewModelStore()

    val viewModel = LessonViewModel(
        savedState = SavedStateHandle(mapOf("lessonId" to LESSON, "title" to "Title of the path")),
        exerciseTypes = ExerciseTypeRegistry(setOf(NoLook(ExerciseTypes.INTRO), NoLook(ExerciseTypes.CHOOSE_MEANING))),
        repository = lessons,
        sender = sender,
        assets = assets,
        player = player,
        pinyin = pinyin,
        network = network,
        analytics = analytics,
        logger = logger,
    )

    val state: LessonUiState get() = viewModel.uiState.value
    val learning: LessonUiState.Learning
        get() = state as? LessonUiState.Learning ?: throw AssertionError("not learning: $state")
    val finished: LessonUiState.Finished
        get() = state as? LessonUiState.Finished ?: throw AssertionError("not finished: $state")
    val askedId: String get() = learning.question.exercise.id
    val closed: Boolean get() = viewModel.closed.value
    val events: List<AnalyticsEvent> get() = analytics.events

    init {
        store.put("lesson", viewModel)
        appScope.launch { sender.recorded.collect { recorded += it } }
    }

    /** The screen is gone for good, as after navigating away. */
    fun clear() = store.clear()

    fun check(vararg answer: String) = viewModel.onQuestionAction(QuestionAction.Check(askedId, answer.toList()))

    fun next() = viewModel.onQuestionAction(QuestionAction.Next(askedId))

    fun retry() = viewModel.onQuestionAction(QuestionAction.Retry(askedId))

    fun skip() = viewModel.onQuestionAction(QuestionAction.Skip(askedId))

    fun answerAndNext(vararg answer: String) {
        check(*answer)
        next()
    }

    /** Wrong twice, so the question is over. */
    fun failAndNext() {
        check("b")
        retry()
        answerAndNext("b")
    }
}

internal fun started() = AnalyticsEvent("lesson_started", mapOf("lesson_id" to LESSON))

internal fun exited(index: Int) =
    AnalyticsEvent("lesson_exited", mapOf("lesson_id" to LESSON, "exercise_index" to "$index"))

internal fun completed(passed: Boolean, score: Int?) = AnalyticsEvent(
    "lesson_completed",
    listOfNotNull(
        "lesson_id" to LESSON,
        "passed" to "$passed",
        score?.let { "score" to "$it" },
        "speaking_skipped" to "0",
    ).toMap(),
)
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/MainDispatcherRule.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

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

`core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/LessonResultSenderTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.IOException
import java.time.Instant
import javax.inject.Singleton
import kotlin.coroutines.ContinuationInterceptor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LessonResultSenderTest {
    private val answers = mutableListOf<CompletableDeferred<ApiResult<SubmissionReceipt>>>()
    private val sent = mutableListOf<LessonSubmission>()
    private val logger = RecordingAppLogger()
    private val recorded = mutableListOf<String>()

    private val repository = object : LessonRepository {
        override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>) = error("not used")

        override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> {
            sent += submission
            return CompletableDeferred<ApiResult<SubmissionReceipt>>().also { answers += it }.await()
        }
    }

    private val submission = LessonSubmission(
        sessionId = "session-1",
        lessonId = "hsk1-u01-l01",
        lessonVersion = 1,
        exerciseCount = 1,
        results = listOf(attempt("first", tryNumber = 1), attempt("second", tryNumber = 2)),
        omitted = emptyList(),
    )

    private val result = LessonResult(
        score = 80.0,
        passed = true,
        nextLesson = null,
        streak = Streak(days = 1, increased = true, studiedDatesThisWeek = emptyList()),
        minutesToday = 5,
        dailyGoalMinutes = 10,
        dueWordCount = 0,
    )

    private fun attempt(id: String, tryNumber: Int) = AttemptResult(
        attemptId = id,
        exerciseId = "e06",
        tryNumber = tryNumber,
        outcome = AttemptOutcome.CORRECT,
        answer = listOf("secret answer"),
        durationMs = 1_000,
        answeredAt = Instant.EPOCH,
    )

    private fun receipt(
        sessionId: String = submission.sessionId,
        result: LessonResult? = this.result,
        attempts: List<AttemptReceipt> = listOf("first", "second").map { AttemptReceipt(it, AttemptStatus.Recorded) },
    ) = ApiResult.Success(SubmissionReceipt(sessionId, attempts, result))

    private fun TestScope.sender(): LessonResultSender {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val sender = LessonResultSender(repository, logger, TestScope(dispatcher))
        backgroundScope.launch(dispatcher) { sender.recorded.collect { recorded += it } }
        return sender
    }

    private val warnings get() = logger.entries.filter { it.level == LogLevel.WARN }.map { it.message }

    @Test
    fun recordedResult_isReturned_andToldOnce() = runTest {
        val answer = sender().send(submission)
        assertEquals(listOf(submission), sent)
        assertEquals(emptyList<String>(), recorded)

        answers.single().complete(receipt())
        assertEquals(result, answer.await())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
        assertEquals(emptyList<String>(), warnings)
    }

    @Test
    fun failedCall_hasNoResult_andTellsNobody() = runTest {
        val kinds = mapOf(
            ApiError.Network to "network",
            ApiError.Server("maintenance") to "server code=maintenance",
            ApiError.Server() to "server code=none",
            ApiError.InvalidResponse to "invalid_response",
            ApiError.NoServer to "no_server",
        )
        val sender = sender()
        kinds.forEach { (error, logged) ->
            val answer = sender.send(submission)
            answers.last().complete(ApiResult.Failure(error))
            assertNull(answer.await())
            assertEquals("Lesson hsk1-u01-l01: result not sent, $logged", warnings.last())
        }
        assertEquals(emptyList<String>(), recorded)
    }

    @Test
    fun answerWithoutLessonResult_isNotRecordedYet() = runTest {
        val sender = sender()
        val first = sender.send(submission)
        answers.last().complete(receipt(result = null))
        assertNull(first.await())
        assertEquals(emptyList<String>(), recorded)
        assertEquals(listOf("Lesson hsk1-u01-l01: result not sent, session incomplete"), warnings)

        val second = sender.send(submission)
        answers.last().complete(receipt())
        assertEquals(result, second.await())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
    }

    @Test
    fun answerToAnotherSession_isNotAResult() = runTest {
        val answer = sender().send(submission)
        answers.single().complete(receipt(sessionId = "session-2"))

        assertNull(answer.await())
        assertEquals(emptyList<String>(), recorded)
        assertEquals(listOf("Lesson hsk1-u01-l01: result not sent, another session answered"), warnings)
    }

    @Test
    fun rejectedAttempts_areLoggedWithCodeAndQuestion_only() = runTest {
        val statuses = listOf(
            AttemptReceipt("first", AttemptStatus.Rejected("unknown_exercise")),
            AttemptReceipt("second", AttemptStatus.Duplicate),
            AttemptReceipt("stranger", AttemptStatus.Rejected(null)),
        )
        val answer = sender().send(submission)
        answers.single().complete(receipt(attempts = statuses))

        assertEquals(result, answer.await())
        assertEquals(
            listOf(
                "Question e06, try 1 rejected: unknown_exercise",
                "Question unknown, try 0 rejected: none",
            ),
            warnings,
        )
        assertTrue(logger.entries.none { "secret" in it.message || "session-1" in it.message })
    }

    /** The code is text from the server: it may be anything, also what the learner typed. */
    @Test
    fun codeThatIsNoCode_isNotLogged() {
        assertEquals("unknown_exercise", logCode("unknown_exercise"))
        assertEquals("E-4.2", logCode("E-4.2"))
        assertEquals("a".repeat(40), logCode("a".repeat(40)))
        assertEquals("none", logCode(null))
        listOf("a".repeat(41), "", "two words", "答案", "line\nbreak", "code\n").forEach {
            assertEquals("unreadable", logCode(it))
        }
        assertEquals("server code=unreadable", ApiError.Server("learner wrote this").logName())
    }

    /** Without an answer the learner would look at "sending" for good, so every way to fail has to end in null. */
    @Test
    fun repositoryThatThrows_countsAsNotSent() = runTest {
        val kinds = listOf(
            IllegalStateException("secret answer"),
            IOException("secret answer"),
            CancellationException("secret answer"),
        )
        val sender = sender()
        kinds.forEach { error ->
            val answer = sender.send(submission)
            answers.last().completeExceptionally(error)
            assertNull(answer.await())
            assertEquals("Lesson hsk1-u01-l01: result not sent, ${error.javaClass.simpleName}", warnings.last())
        }
        assertTrue(logger.entries.none { "secret" in it.message || it.error != null })
        assertEquals(emptyList<String>(), recorded)

        val again = sender.send(submission)
        answers.last().complete(receipt())
        assertEquals("the sender still works", result, again.await())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
    }

    /** It is a CancellationException, yet nobody cancelled the sending. */
    @Test
    fun timeoutInsideTheCall_countsAsNotSent() = runTest {
        val slow = object : LessonRepository {
            override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>) = error("not used")

            override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> =
                withTimeout(5_000) { awaitCancellation() }
        }
        val sender = LessonResultSender(slow, logger, TestScope(UnconfinedTestDispatcher(testScheduler)))

        assertNull(sender.send(submission).await())
        assertEquals(
            listOf("Lesson hsk1-u01-l01: result not sent, TimeoutCancellationException"),
            warnings,
        )
    }

    @Test
    fun scopeThatEnds_cancelsTheSending() = runTest {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        val answer = LessonResultSender(repository, logger, scope).send(submission)
        scope.cancel()

        assertTrue(answer.isCancelled)
        assertEquals(emptyList<String>(), warnings)
    }

    /** The one Hilt calls. Real threads: the main thread must not do the work. */
    @Test
    fun senderOfTheApp_worksOffTheMainThread() = runTest {
        var dispatcher: ContinuationInterceptor? = null
        val quick = object : LessonRepository {
            override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>) = error("not used")

            override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> {
                dispatcher = currentCoroutineContext()[ContinuationInterceptor]
                return receipt()
            }
        }
        val sender = LessonResultSender(quick, logger)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { sender.recorded.collect { recorded += it } }

        assertEquals(result, sender.send(submission).await())
        assertEquals(Dispatchers.Default, dispatcher)
        assertEquals("a second one works too", result, sender.send(submission).await())
        runCurrent()
        assertEquals("hsk1-u01-l01", recorded.first())
    }

    /** Hilt gives it under two names. Two objects would mean that the learning path never hears a thing. */
    @Test
    fun sender_isSingleton() {
        assertTrue(LessonResultSender::class.java.isAnnotationPresent(Singleton::class.java))
    }

    @Test
    fun callerThatGoesAway_doesNotStopTheSending() = runTest {
        val sender = sender()
        val caller = launch(UnconfinedTestDispatcher(testScheduler)) { sender.send(submission).await() }
        caller.cancelAndJoin()
        assertEquals(listOf(submission), sent)

        answers.single().complete(receipt())
        assertEquals(listOf("hsk1-u01-l01"), recorded)
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonLearningTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Between the first question and the result: answering, files, pinyin, leaving (spec lesson, KB-1, KB-2). */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonLearningTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private fun host() = LessonHost(folder.root)

    private fun hostAtFirstQuestion() = host().also {
        it.server.give(lessonOf(card("e1"), choose("e2"), choose("e3"), card("e4")))
    }

    @Test
    fun actions_moveTheLessonOn() {
        val host = hostAtFirstQuestion()
        host.next()
        assertEquals("e2", host.askedId)
        assertEquals(LessonProgress(2, 4), host.learning.progress)

        host.check("b")
        assertEquals(AnswerFeedback.WRONG_FIRST, host.learning.question.feedback)
        assertEquals(listOf("b"), host.learning.question.answer)
        host.retry()
        assertNull(host.learning.question.feedback)
        assertEquals(2, host.learning.question.tryNumber)
        host.answerAndNext("a")
        assertEquals("e3", host.askedId)
    }

    @Test
    fun tapDrawnForAnEarlierQuestion_doesNothing() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onQuestionAction(QuestionAction.Next("e1"))
        host.viewModel.onQuestionAction(QuestionAction.Check("e1", listOf("a")))

        assertEquals("e2", host.askedId)
        assertNull(host.learning.question.feedback)
    }

    @Test
    fun fileThatDidNotCome_isAskedForOnceMore_whenItsQuestionComes() {
        val host = host()
        host.bundled.fail(DONGXI, AssetFailureReason.NOT_FOUND)
        host.server.give(lessonOf(choose("e1"), choose("e2", sound = DONGXI), choose("e3")))
        fun timesAsked() = host.assets.asked.count { it == DONGXI }
        assertEquals("before the lesson", 1, timesAsked())
        host.check("a")
        assertEquals("another question", 1, timesAsked())

        host.next()
        assertEquals("e2", host.askedId)
        assertEquals(2, timesAsked())
        assertTrue(host.learning.files.isBlocked(host.learning.question.exercise))

        host.viewModel.onExitClick()
        host.viewModel.onExitDismissed()
        host.viewModel.onPinyinChange(false)
        assertEquals("the same question is still there", 2, timesAsked())
        assertFalse("nobody tapped retry", host.learning.files.canSkip(host.learning.question.exercise))
        host.check("b")
        host.retry()
        assertEquals("its second try is no new question", 2, timesAsked())
    }

    @Test
    fun filesArriving_showInTheState() = runTest {
        val host = host()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.server.give(lessonOf(choose("e1", sound = SHU)))
        advanceTimeBy(10_001)
        assertEquals(FileState.Loading, host.learning.files.of(SHU))

        gate.complete(Unit)
        assertTrue(host.learning.files.of(SHU) is FileState.Ready)
        assertFalse(host.learning.files.isBlocked(host.learning.question.exercise))
    }

    @Test
    fun skip_leavesTheQuestionOut() {
        val host = host()
        host.bundled.fail(SHU, AssetFailureReason.NOT_FOUND)
        host.server.give(lessonOf(choose("e1", sound = SHU), choose("e2")))
        host.skip()

        assertEquals("e2", host.askedId)
        assertEquals(LessonProgress(1, 1), host.learning.progress)
    }

    @Test
    fun pinyinSwitch_isSaved_andStaysForTheNextQuestion() {
        val host = hostAtFirstQuestion()
        assertTrue(host.learning.pinyinShown)
        host.viewModel.onPinyinChange(false)

        assertEquals(false, host.pinyin.saved.value)
        assertFalse(host.learning.pinyinShown)
        host.next()
        assertFalse(host.learning.pinyinShown)
    }

    @Test
    fun networkBack_keepsTheQuestion() {
        val host = hostAtFirstQuestion()
        host.next()
        host.check("b")
        val before = host.state
        host.network.comeBack()

        assertEquals(before, host.state)
        assertEquals(1, host.server.loads.size)
    }

    @Test
    fun exit_beforeAnythingIsDone_closesAtOnce() {
        val host = hostAtFirstQuestion()
        host.viewModel.onExitClick()

        assertTrue(host.closed)
        assertFalse(host.learning.askingToExit)
        assertEquals("nobody was asked", listOf(started()), host.events)
    }

    @Test
    fun exit_afterACard_asksFirst() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onExitClick()
        assertTrue(host.learning.askingToExit)
        assertFalse(host.closed)
        assertEquals(listOf(started()), host.events)

        host.viewModel.onExitDismissed()
        assertFalse(host.learning.askingToExit)
        assertFalse(host.closed)
        assertEquals("e2", host.askedId)
        assertEquals(listOf(started()), host.events)
    }

    @Test
    fun exitConfirmed_closes_andIsRecordedOnce() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onExitClick()
        host.viewModel.onExitConfirmed()
        assertTrue(host.closed)
        assertEquals(listOf(started(), exited(index = 2)), host.events)

        host.viewModel.onExitConfirmed()
        host.viewModel.onExitClick()
        host.clear()
        assertEquals(listOf(started(), exited(index = 2)), host.events)
        assertEquals("nothing to send", 0, host.server.submissions.size)
    }

    /** The dialog comes a frame after the tap on exit, so a tap on "Kiểm tra" can still get through. */
    @Test
    fun tapThatSlipsInWhileAsked_doesNothing() {
        val host = host()
        host.server.give(lessonOf(choose("e1"), choose("e2")))
        host.answerAndNext("a")
        host.viewModel.onExitClick()
        val asked = host.state
        host.check("a")
        assertEquals("the last question is still open", asked, host.state)
        assertEquals("the lesson is not settled", 0, host.server.submissions.size)

        host.viewModel.onExitConfirmed()
        host.clear()
        assertEquals("left, not completed too", listOf(started(), exited(index = 2)), host.events)
    }

    @Test
    fun exitDismissed_letsTheLearnerGoOn() {
        val host = host()
        host.server.give(lessonOf(choose("e1"), choose("e2")))
        host.answerAndNext("a")
        host.viewModel.onExitClick()
        host.viewModel.onExitDismissed()
        host.answerAndNext("a")
        host.viewModel.onExitConfirmed()

        assertFalse("the question was answered with no", host.closed)
        assertEquals(1, host.server.submissions.size)
    }

    @Test
    fun exitConfirmed_withoutAQuestion_doesNothing() {
        val host = hostAtFirstQuestion()
        host.next()
        host.viewModel.onExitConfirmed()

        assertFalse(host.closed)
        assertEquals(listOf(started()), host.events)
    }

    @Test
    fun afterClosing_tapsDoNothing() {
        val host = hostAtFirstQuestion()
        host.viewModel.onExitClick()
        host.next()

        assertEquals("e1", host.askedId)
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonOpeningTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.NoScoreReason
import com.vglstudio.tuthanh.core.logging.LogLevel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** From opening a lesson to its first question, or to the reason why there is none (spec lesson, KB-1, KB-11). */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonOpeningTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val lesson = lessonOf(card("e1"), choose("e2"))
    private val loading = LessonUiState.Loading("Title of the path")
    private val failed = LessonUiState.LoadFailed("Title of the path")

    private fun host(pinyinSaved: Boolean? = true) = LessonHost(folder.root, pinyinSaved = pinyinSaved)

    @Test
    fun opening_asksForTheTypesThisAppCanShow() {
        val host = host()

        assertEquals(loading, host.state)
        assertEquals(listOf(LESSON to setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING)), host.server.loads)
        assertEquals(emptyList<AnalyticsEvent>(), host.events)
    }

    @Test
    fun loaded_showsTheFirstQuestion() {
        val host = host()
        host.server.give(lesson)

        assertEquals("e1", host.askedId)
        assertEquals(LessonProgress(1, 2), host.learning.progress)
        assertEquals(lesson.words, host.learning.words)
        assertFalse(host.learning.askingToExit)
        assertEquals(listOf(started()), host.events)
    }

    @Test
    fun serverError_showsTheError_andRetryLoads() {
        val kinds = mapOf(
            ApiError.Server("maintenance") to "server code=maintenance",
            ApiError.Server("Anna wrote this") to "server code=unreadable",
            ApiError.InvalidResponse to "invalid_response",
            ApiError.NoServer to "no_server",
        )
        kinds.forEach { (error, logged) ->
            val host = host()
            host.server.failLoad(error)
            assertEquals(failed, host.state)
            val entry = host.logger.entries.last()
            assertEquals(LogLevel.WARN, entry.level)
            assertEquals("Lesson $LESSON did not load: $logged", entry.message)
            host.network.comeBack()
            assertEquals("no lost connection, so nothing to wait for", 1, host.server.loads.size)

            host.viewModel.onRetry()
            assertEquals(loading, host.state)
            assertEquals(2, host.server.loads.size)
            host.viewModel.onRetry()
            assertEquals("a second tap", 2, host.server.loads.size)
            host.server.give(lesson)
            assertEquals("e1", host.askedId)
        }
    }

    @Test
    fun lostConnection_loadsAgainOnce_whenTheDialogCloses() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        assertEquals("the dialog covers the screen", loading, host.state)
        assertEquals(1, host.server.loads.size)

        host.network.comeBack()
        assertEquals(loading, host.state)
        assertEquals(2, host.server.loads.size)

        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        assertEquals(failed, host.state)
        host.network.comeBack()
        assertEquals("once only", 2, host.server.loads.size)
        assertEquals(failed, host.state)
    }

    @Test
    fun lostConnection_loadedAgain_opensTheLesson() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        host.network.comeBack()
        host.server.give(lesson)

        assertEquals("e1", host.askedId)
        host.network.comeBack()
        assertEquals("the lesson is not loaded again under the learner", 2, host.server.loads.size)
        assertEquals(listOf(started()), host.events)
    }

    /** As when a full-screen ad comes up: the dialog goes, and nobody says that the network is back. */
    @Test
    fun dialogClosedWithoutTheNetwork_showsTheError() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        host.network.dialogShown.value = false
        assertEquals(failed, host.state)
        assertEquals(1, host.server.loads.size)

        host.network.dialogShown.value = true
        host.network.comeBack()
        assertEquals("the one automatic load is still due", loading, host.state)
        assertEquals(2, host.server.loads.size)
        host.server.give(lesson)
        assertEquals("e1", host.askedId)
    }

    @Test
    fun dialogClosedWithoutTheNetwork_retryLoads() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        host.network.dialogShown.value = false
        host.viewModel.onRetry()
        assertEquals(loading, host.state)
        assertEquals(2, host.server.loads.size)

        host.network.dialogShown.value = true
        host.network.dialogShown.value = false
        assertEquals("that load is still running", loading, host.state)
        host.server.give(lesson)
        assertEquals("e1", host.askedId)
    }

    /** The network tells it is back a moment before or after its dialog has closed. */
    @Test
    fun networkBackBeforeTheDialogCloses_keepsLoading() {
        val host = host()
        host.network.dialogShown.value = true
        host.server.failLoad(ApiError.Network)
        assertTrue(host.network.recovered.tryEmit(Unit))
        host.network.dialogShown.value = false

        assertEquals(loading, host.state)
        assertEquals(2, host.server.loads.size)
    }

    /** Nothing tells when to go on, so the learner must not be left with a spinner. */
    @Test
    fun lostConnection_withoutDialog_showsTheError() {
        val host = host()
        host.server.failLoad(ApiError.Network)
        assertEquals(failed, host.state)

        host.network.comeBack()
        assertEquals(2, host.server.loads.size)
        assertEquals(loading, host.state)
    }

    @Test
    fun retryByHand_mayLoadAgainByItselfOnceMore() {
        val host = host()
        host.server.failLoad(ApiError.Network)
        host.viewModel.onRetry()
        host.network.comeBack()
        assertEquals("the load by hand is still running", 2, host.server.loads.size)

        host.server.failLoad(ApiError.Network)
        host.network.comeBack()
        assertEquals(3, host.server.loads.size)
    }

    @Test
    fun filesOnTheirWay_holdTheLessonBack_tenSecondsAtMost() = runTest {
        val host = host()
        host.assets.gate = CompletableDeferred()
        host.server.give(lesson)
        advanceTimeBy(9_999)
        runCurrent()
        assertEquals(loading, host.state)
        assertEquals("the lesson has not begun", emptyList<AnalyticsEvent>(), host.events)

        advanceTimeBy(2)
        runCurrent()
        assertEquals("e1", host.askedId)
    }

    @Test
    fun savedPinyinChoice_isReadBeforeTheFirstQuestion() {
        val host = host(pinyinSaved = null)
        host.server.give(lesson)
        assertEquals(loading, host.state)

        host.pinyin.saved.value = false
        assertFalse(host.learning.pinyinShown)
    }

    @Test
    fun exitWhileLoading_closes_andNothingBeginsLater() {
        val host = host()
        host.viewModel.onExitClick()
        assertTrue(host.closed)

        host.network.comeBack()
        host.viewModel.onRetry()
        assertEquals(1, host.server.loads.size)
        assertEquals(loading, host.state)
        assertEquals(emptyList<AnalyticsEvent>(), host.events)
    }

    @Test
    fun exitAfterALostConnection_loadsNothingLater() {
        val host = host()
        host.server.failLoad(ApiError.Network)
        host.viewModel.onExitClick()
        host.network.comeBack()

        assertEquals(1, host.server.loads.size)
        assertEquals(failed, host.state)
    }

    @Test
    fun exitWhileFilesAreLoading_neverStartsTheLesson() {
        val host = host()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.server.give(lesson)
        host.viewModel.onExitClick()
        gate.complete(Unit)

        assertEquals(loading, host.state)
        assertEquals(emptyList<AnalyticsEvent>(), host.events)
    }

    @Test
    fun nothingThisAppCanScore_saysWhyAtOnce() {
        val reasons = mapOf(
            OmitReason.UNSUPPORTED_TYPE to NoScoreReason.UPDATE_NEEDED,
            OmitReason.INVALID_CONTENT to NoScoreReason.BROKEN_CONTENT,
        )
        reasons.forEach { (dropped, shown) ->
            val host = host()
            host.server.give(lessonOf(card("e1"), skipped = listOf(skipped("e2", dropped))))
            assertEquals(LessonUiState.NoScore(shown, reloading = false), host.state)
            assertEquals("no file is worth loading", emptyList<AssetPath>(), host.assets.asked)

            host.viewModel.onRetry()
            assertEquals(loading, host.state)
            assertEquals(2, host.server.loads.size)
            host.server.give(lesson)
            assertEquals("e1", host.askedId)
            assertEquals(listOf(started()), host.events)
        }
    }

    /** Answers nothing, drops the only scored question: "Tải lại bài" is all that is left. */
    private fun hostWithMissingFile(): LessonHost = host().also { host ->
        host.bundled.fail(SHU, AssetFailureReason.NOT_FOUND)
        host.server.give(lessonOf(choose("e1", sound = SHU), card("e2", audio = DONGXI)))
        host.skip()
        host.next()
        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = false), host.state)
        host.assets.asked.clear()
    }

    @Test
    fun reload_stillMissing_staysThere() {
        val host = hostWithMissingFile()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.viewModel.onRetry()
        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = true), host.state)
        host.viewModel.onRetry()
        gate.complete(Unit)

        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = false), host.state)
        assertEquals("only what is missing, once", listOf(SHU), host.assets.asked)
        val reloads = host.logger.entries.count { it.message == "Reload: 0 of 1 questions are back" }
        assertEquals("a second tap does not start another", 1, reloads)
        assertEquals("the lesson itself is not loaded again", 1, host.server.loads.size)
    }

    @Test
    fun reload_found_asksTheMissingQuestion() {
        val host = hostWithMissingFile()
        host.viewModel.onRetry()
        host.bundled.recover(SHU)
        host.viewModel.onRetry()

        assertEquals("e1", host.askedId)
        host.answerAndNext("a")
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals("the same go at the lesson", listOf(started()), host.events)
    }

    @Test
    fun reload_foundInPart_asksOnlyWhatCameBack() {
        val host = host()
        listOf(SHU, DONGXI).forEach { host.bundled.fail(it, AssetFailureReason.NOT_FOUND) }
        host.server.give(lessonOf(choose("e1", sound = SHU), choose("e2", sound = DONGXI)))
        host.skip()
        host.skip()
        host.bundled.recover(DONGXI)
        host.viewModel.onRetry()

        assertEquals("e2", host.askedId)
        assertEquals(LessonProgress(1, 1), host.learning.progress)
        host.answerAndNext("a")
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        val sent = host.server.submissions.single()
        assertEquals(listOf("e2"), sent.results.map { it.exerciseId })
        assertEquals(listOf(OmittedExercise("e1", OmitReason.ASSET_UNAVAILABLE)), sent.omitted)
    }

    @Test
    fun exitWhileReloading_closesWithoutAsking() {
        val host = hostWithMissingFile()
        val gate = CompletableDeferred<Unit>()
        host.assets.gate = gate
        host.bundled.recover(SHU)
        host.viewModel.onRetry()
        host.viewModel.onExitClick()
        gate.complete(Unit)

        assertTrue(host.closed)
        assertEquals(LessonUiState.NoScore(NoScoreReason.MISSING_FILES, reloading = true), host.state)
        assertEquals("no lesson_exited: nobody was asked", listOf(started()), host.events)
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonResultTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.lifecycle.viewModelScope
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.OptionLabel
import kotlinx.coroutines.job
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** From the last scored answer on: sending, the result, leaving (spec lesson, KB-36, KB-37, and section 6). */
class LessonResultTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    /** Two scored questions and a card after them. */
    private fun host() = LessonHost(folder.root).also {
        it.server.give(lessonOf(choose("e1"), choose("e2"), card("e3")))
    }

    /** The result screen with [right] of the two questions right, while the server has not answered. */
    private fun finishedHost(right: Int = 2) = host().also { host ->
        repeat(2) { if (it < right) host.answerAndNext("a") else host.failAndNext() }
        host.next()
    }

    @Test
    fun lastScoredAnswer_isSentAtOnce_andTheLessonGoesOn() {
        val host = host()
        host.answerAndNext("a")
        assertEquals(0, host.server.submissions.size)
        host.check("a")
        assertEquals(1, host.server.submissions.size)
        assertEquals(listOf("e1", "e2"), host.server.submissions.single().results.map { it.exerciseId })

        host.next()
        host.server.failSubmit()
        assertEquals("the learner is not interrupted", "e3", host.askedId)
        host.next()
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(1, host.server.submissions.size)
    }

    @Test
    fun whileSending_theAppsOwnScoreIsShown() {
        val host = finishedHost(right = 1)

        assertEquals(
            LessonUiState.Finished(
                title = TITLE,
                passScore = 80.0,
                outcome = LessonOutcome.Scored(50.0, passed = false),
                delivery = ResultDelivery.Sending,
                wrongQuestions = listOf(choose("e2")),
                newWords = listOf(word("w_shu"), word("w_ren")),
            ),
            host.state,
        )
        assertEquals("the server may still refuse the score", listOf(started()), host.events)
    }

    @Test
    fun serverAnswer_replacesTheAppsScore() {
        val host = finishedHost(right = 1)
        host.server.record(result(score = 92.3, passed = true))

        assertEquals(LessonOutcome.Scored(92.3, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.Sent(NEXT), host.finished.delivery)
        assertEquals(listOf(started(), completed(passed = true, score = 92)), host.events)
        assertEquals(listOf(LESSON), host.recorded)
    }

    @Test
    fun answerBeforeTheResultScreen_isKept_andRecordedOnlyThere() {
        val host = host()
        host.answerAndNext("a")
        host.answerAndNext("a")
        host.server.record(result(score = 79.9, passed = false))
        assertEquals(listOf(started()), host.events)

        host.next()
        assertEquals(LessonOutcome.Scored(79.9, passed = false), host.finished.outcome)
        assertEquals(listOf(started(), completed(passed = false, score = 79)), host.events)
    }

    @Test
    fun nextLesson_isOffered_onlyWhenItIsOpenAndThisOneIsPassed() {
        val cases = mapOf(
            result(score = 100.0, passed = true, next = NEXT_LOCKED) to null,
            result(score = 100.0, passed = true, next = null) to null,
            result(score = 50.0, passed = false, next = NEXT) to null,
            result(score = 100.0, passed = true, next = NEXT) to NEXT,
        )
        cases.forEach { (answer, offered) ->
            val host = finishedHost()
            host.server.record(answer)
            assertEquals(ResultDelivery.Sent(offered), host.finished.delivery)
        }
    }

    @Test
    fun failedSending_keepsTheScore_andSendsTheSameAgain() {
        val host = finishedHost()
        host.server.failSubmit()
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(emptyList<String>(), host.recorded)
        host.network.comeBack()
        assertEquals("only the learner sends again", 1, host.server.submissions.size)

        host.viewModel.onSendAgain()
        assertEquals(ResultDelivery.Sending, host.finished.delivery)
        host.viewModel.onSendAgain()
        assertEquals("a second tap", 2, host.server.submissions.size)
        assertEquals("the same ids", host.server.submissions[0], host.server.submissions[1])

        host.server.record(result(score = 100.0, passed = true))
        assertEquals(ResultDelivery.Sent(NEXT), host.finished.delivery)
        host.viewModel.onSendAgain()
        assertEquals("already sent", 2, host.server.submissions.size)
        assertEquals(listOf(LESSON), host.recorded)
        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    /** The event of a go is never corrected, so what counts is the first answer, also if it was a failure. */
    @Test
    fun failedSending_isRecordedAtOnce_andNotChangedLater() {
        val host = finishedHost(right = 1)
        assertEquals(listOf(started()), host.events)
        host.server.failSubmit()
        val events = listOf(started(), completed(passed = false, score = 50))
        assertEquals("with the app's own score", events, host.events)

        host.viewModel.onSendAgain()
        host.server.record(result(score = 90.0, passed = true))
        assertEquals("the screen follows the server", LessonOutcome.Scored(90.0, passed = true), host.finished.outcome)
        assertEquals(events, host.events)
        host.viewModel.onExitClick()
        host.clear()
        assertEquals(events, host.events)
    }

    @Test
    fun answerWithoutResult_countsAsNotSent() {
        val host = finishedHost()
        host.server.record(null)
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(emptyList<String>(), host.recorded)

        host.viewModel.onSendAgain()
        assertEquals(host.server.submissions[0], host.server.submissions[1])
        host.server.record(result(score = 50.0, passed = false))
        assertEquals(LessonOutcome.Scored(50.0, passed = false), host.finished.outcome)
        assertEquals(ResultDelivery.Sent(openLesson = null), host.finished.delivery)
        assertEquals(listOf(LESSON), host.recorded)
    }

    @Test
    fun everyAnswerRefused_isNeitherPassedNorFailed() {
        val host = finishedHost()
        host.server.record(result(score = null, passed = false))

        assertEquals(LessonOutcome.NotScored, host.finished.outcome)
        assertEquals(ResultDelivery.Sent(openLesson = null), host.finished.delivery)
        assertEquals(listOf(started(), completed(passed = false, score = null)), host.events)
    }

    @Test
    fun lessonOfCards_isPassedWithoutAScore() {
        val host = LessonHost(folder.root)
        host.server.give(lessonOf(card("e1")))
        host.next()
        assertEquals(LessonOutcome.Studied, host.finished.outcome)
        assertEquals(ResultDelivery.Sending, host.finished.delivery)

        host.server.record(result(score = null, passed = true))
        assertEquals(LessonOutcome.Studied, host.finished.outcome)
        assertEquals(ResultDelivery.Sent(NEXT), host.finished.delivery)
        assertEquals(listOf(started(), completed(passed = true, score = null)), host.events)
    }

    @Test
    fun leavingTheResult_doesNotStopTheSending() {
        val host = finishedHost(right = 1)
        host.viewModel.onExitClick()
        assertTrue(host.closed)
        val events = listOf(started(), completed(passed = false, score = 50))
        assertEquals("with the app's own score", events, host.events)
        host.clear()
        assertEquals(emptyList<String>(), host.recorded)

        host.server.record(result(score = 50.0, passed = false))
        assertEquals(listOf(LESSON), host.recorded)
        assertEquals(events, host.events)
    }

    @Test
    fun leavingTheResult_thenFailing_tellsNobody() {
        val host = finishedHost()
        host.viewModel.onExitClick()
        host.clear()
        host.server.failSubmit()

        assertEquals(emptyList<String>(), host.recorded)
        assertEquals(1, host.server.submissions.size)
    }

    @Test
    fun exitOnceTheScoreIsFinal_isACompletedLesson() {
        val host = host()
        host.answerAndNext("a")
        host.answerAndNext("a")
        host.viewModel.onExitClick()

        assertTrue("nothing can be lost, so nobody asks", host.closed)
        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    /** The app's own score only stands in for an answer that is not here yet. */
    @Test
    fun exitBeforeTheResultScreen_withTheAnswerHere_recordsTheServersScore() {
        val host = host()
        host.answerAndNext("a")
        host.failAndNext()
        host.server.record(result(score = 100.0, passed = true))
        assertEquals("e3", host.askedId)
        host.viewModel.onExitClick()

        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    /** The safety net for a way out that does not go through the exit button. */
    @Test
    fun screenGoneOnceTheScoreIsFinal_isACompletedLesson() {
        val host = finishedHost()
        host.clear()

        assertFalse(host.closed)
        assertEquals(listOf(started(), completed(passed = true, score = 100)), host.events)
    }

    @Test
    fun learnAgain_isANewGo() {
        val host = finishedHost(right = 1)
        host.viewModel.onLearnAgain()
        assertEquals("e1", host.askedId)
        assertEquals("the lesson is still here", 1, host.server.loads.size)
        val firstGo = listOf(started(), completed(passed = false, score = 50), started())
        assertEquals(firstGo, host.events)

        host.server.record(result(score = 50.0, passed = false))
        assertEquals("the answer to the first go", "e1", host.askedId)
        assertEquals(listOf(LESSON), host.recorded)
        host.answerAndNext("a")
        host.answerAndNext("a")
        host.next()
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(ResultDelivery.Sending, host.finished.delivery)
        assertNotEquals(host.server.submissions[0].sessionId, host.server.submissions[1].sessionId)
        assertEquals(firstGo, host.events)
    }

    /** Otherwise every go would leave its collectors behind until the screen is gone. */
    @Test
    fun learnAgain_endsTheCoroutinesOfTheFirstGo() {
        val host = host()
        fun running() = host.viewModel.viewModelScope.coroutineContext.job.children.count()
        val atFirst = running()
        repeat(2) { host.answerAndNext("a") }
        host.next()
        host.viewModel.onLearnAgain()

        assertEquals("e1", host.askedId)
        assertEquals(atFirst, running())
    }

    /** Nothing is stored yet: the result of the first go is lost, as when the learner leaves the screen. */
    @Test
    fun learnAgain_afterAFailedSending_givesThatResultUp() {
        val host = finishedHost(right = 1)
        host.server.failSubmit()
        host.viewModel.onLearnAgain()
        host.viewModel.onSendAgain()
        host.network.comeBack()
        assertEquals("nobody sends the first go again", 1, host.server.submissions.size)
        assertEquals(listOf(started(), completed(passed = false, score = 50), started()), host.events)

        repeat(2) { host.answerAndNext("a") }
        host.next()
        assertEquals(2, host.server.submissions.size)
        assertNotEquals(host.server.submissions[0].sessionId, host.server.submissions[1].sessionId)
        host.server.record(result(score = 100.0, passed = true))
        assertEquals("only the second go", listOf(LESSON), host.recorded)
    }

    @Test
    fun learnAgain_beforeTheResult_doesNothing() {
        val host = host()
        host.answerAndNext("a")
        host.viewModel.onLearnAgain()
        host.viewModel.onSendAgain()

        assertEquals("e2", host.askedId)
        assertEquals(0, host.server.submissions.size)
    }

    @Test
    fun log_hasNoAnswerAndNoContent() {
        // Ids no other word of a log line contains, unlike "a" and "b".
        val options = listOf("optRight", "optWrong", "optOther")
        fun question(id: String) = choose(id).copy(
            options = options.map { MeaningOption(it, OptionLabel.Meaning("nghĩa $it"), whyWrong = null) },
            answerId = "optRight",
        )
        val host = LessonHost(folder.root)
        host.server.failLoad(ApiError.Server("sách"))
        host.viewModel.onRetry()
        host.server.give(lessonOf(question("e1"), question("e2")))
        host.answerAndNext("optRight")
        host.check("optWrong")
        host.retry()
        host.answerAndNext("optWrong")
        host.server.failSubmit()
        host.viewModel.onSendAgain()
        host.server.record(result(score = 50.0, passed = false))
        host.viewModel.onExitClick()

        val messages = host.logger.entries.map { it.message }
        assertTrue("$messages", messages.size > 5)
        val session = host.server.submissions.last()
        assertEquals(3, session.results.size)
        val ids = session.results.map { it.attemptId } + session.sessionId
        val secrets = listOf(TITLE, "sách", "书", "nghĩa") + options + ids
        assertEquals(emptyList<String>(), messages.filter { message -> secrets.any { it in message } })
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonSilenceTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.exercise.question.QuestionAudio
import com.vglstudio.tuthanh.core.exercise.question.Sound
import com.vglstudio.tuthanh.core.exercise.question.rememberQuestionAudio
import com.vglstudio.tuthanh.core.exercise.run.FileState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

/** The sound of a question can only be started from a screen, so these tests draw one without looks. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class LessonSilenceTest {
    @get:Rule
    val composeRule = createComposeRule()

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var audio: QuestionAudio

    /** Draws whatever question [host] is at. */
    private fun show(host: LessonHost) = composeRule.setContent {
        val state by host.viewModel.uiState.collectAsState()
        (state as? LessonUiState.Learning)?.let {
            audio = rememberQuestionAudio(it.sounds, it.question.exercise, it.files)
        }
    }

    /** At question e2, its sound playing. */
    private fun playingHost(passCard: Boolean): LessonHost {
        lateinit var host: LessonHost
        composeRule.runOnUiThread {
            host = LessonHost(folder.root)
            host.server.give(lessonOf(card("e1"), choose("e2")))
        }
        composeRule.waitForIdle()
        composeRule.runOnUiThread { if (passCard) host.next() }
        show(host)
        composeRule.runOnIdle { audio.onTap(Sound(SHU)) }
        assertTrue("${host.player.state.value}", host.player.state.value is AudioState.Playing)
        return host
    }

    @Test
    fun askingToExit_letsTheSoundGoOn_confirmingStopsIt() {
        val host = playingHost(passCard = true)
        composeRule.runOnUiThread { host.viewModel.onExitClick() }
        assertTrue(host.player.state.value is AudioState.Playing)

        composeRule.runOnUiThread {
            host.viewModel.onExitConfirmed()
            assertEquals("before the route can leave", AudioState.Idle, host.player.state.value)
        }
        assertEquals("the player may already play for the next screen", 0, host.player.stopCalls)
    }

    @Test
    fun exitWithoutAsking_stopsTheSound_andNoneStartsLater() {
        val host = playingHost(passCard = false)
        composeRule.runOnUiThread {
            host.viewModel.onExitClick()
            assertEquals(AudioState.Idle, host.player.state.value)
            audio.onTap(Sound(SHU))
            assertEquals(1, host.player.plays.size)
        }
    }

    /** Coroutines that were cancelled clean up when they run next. The sound must not wait for that. */
    @Test
    fun exit_stopsTheSound_beforeAnyCoroutineRuns() {
        val main = StandardTestDispatcher()
        Dispatchers.setMain(main)
        try {
            lateinit var host: LessonHost
            composeRule.runOnUiThread {
                host = LessonHost(folder.root)
                main.scheduler.runCurrent()
                host.server.give(lessonOf(card("e1"), choose("e2")))
                main.scheduler.runCurrent()
            }
            show(host)
            composeRule.runOnIdle {
                audio.onTap(Sound(SHU))
                assertTrue("${host.player.state.value}", host.player.state.value is AudioState.Playing)
                host.viewModel.onExitClick()
                assertEquals(AudioState.Idle, host.player.state.value)
                main.scheduler.runCurrent()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    /** What the first go remembers about files and sounds must not reach the second. */
    @Test
    fun learnAgain_startsWithNewFilesAndSounds() {
        lateinit var host: LessonHost
        composeRule.runOnUiThread {
            host = LessonHost(folder.root)
            host.bundled.fail(DONGXI, AssetFailureReason.NOT_FOUND)
            host.server.give(lessonOf(choose("e1", sound = SHU), choose("e2", sound = DONGXI)))
        }
        show(host)
        val firstSounds = composeRule.runOnIdle {
            assertEquals("e1 plays by itself", 1, host.player.plays.size)
            host.answerAndNext("a")
            host.learning.sounds
        }
        fun canSkip() = host.learning.files.canSkip(host.learning.question.exercise)
        composeRule.runOnIdle {
            assertEquals("e2", host.askedId)
            assertFalse(canSkip())
            audio.onTap(Sound(DONGXI))
        }
        composeRule.runOnIdle {
            assertTrue("retried once", canSkip())
            host.skip()
            host.viewModel.onLearnAgain()
        }
        composeRule.runOnIdle {
            assertEquals("e1", host.askedId)
            assertNotSame(firstSounds, host.learning.sounds)
            assertEquals("e1 plays by itself again", 2, host.player.plays.size)
            host.answerAndNext("a")
        }
        composeRule.runOnIdle {
            assertEquals("the missing question is asked again", "e2", host.askedId)
            assertFalse("nobody retried in this go", canSkip())
            assertTrue("its file was asked for again", host.learning.files.of(DONGXI) is FileState.Missing)
        }
    }
}
```

`feature/lesson/src/test/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonWithFakeServerTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.ContractReader
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.fake.FakeCall
import com.vglstudio.tuthanh.core.api.fake.FakeConditions
import com.vglstudio.tuthanh.core.api.fake.FakeFailure
import com.vglstudio.tuthanh.core.api.fake.FakeLessonRepository
import com.vglstudio.tuthanh.core.api.fake.FakePathRepository
import com.vglstudio.tuthanh.core.api.fake.FakeServer
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Whole lessons against the server of the staging build, which scores by itself: both sides have to agree. */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonWithFakeServerTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val folder = TemporaryFolder()

    private val conditions = FakeConditions()
    private val server = FakeServer(
        reader = ContractReader(RecordingAppLogger()),
        networkFailures = {},
        conditions = conditions,
        dispatcher = UnconfinedTestDispatcher(),
    )
    private val lessons = FakeLessonRepository(server)

    /** The first lesson of the sample content, under the id of the fixture. The true or false type is not shown. */
    private val firstLesson = object : LessonRepository by lessons {
        override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
            lessons.loadLesson(SAMPLE, supportedTypes)
    }

    private fun Exercise.rightAnswer(): String? = when (this) {
        is IntroExercise -> null
        is ChooseMeaningExercise -> answerId
        is TrueFalseExercise -> answer.toString()
    }

    /** To the result screen. The first [wrong] scored questions get a wrong answer, twice. */
    private fun LessonHost.learn(wrong: Int = 0) {
        var left = wrong
        while (state is LessonUiState.Learning) {
            val right = learning.question.exercise.rightAnswer()
            when {
                right == null -> next()
                left > 0 -> {
                    left--
                    val other = learning.question.optionIds.first { it != right }
                    check(other)
                    retry()
                    answerAndNext(other)
                }
                else -> answerAndNext(right)
            }
        }
    }

    private suspend fun stateOfSecondLesson(): LessonState {
        val path = (FakePathRepository(server).loadPath() as ApiResult.Success).value
        return path.courses.first().units.first().lessons[1].state
    }

    @Test
    fun passedLesson_opensTheNextOne() = runTest {
        val host = LessonHost(folder.root, firstLesson)
        host.learn()

        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals("hsk1-u01-l02", (host.finished.delivery as ResultDelivery.Sent).openLesson?.lessonId)
        assertEquals(LessonState.AVAILABLE, stateOfSecondLesson())
        assertEquals(listOf(SAMPLE), host.recorded)
    }

    /** Here the lesson names itself otherwise than the destination that opened it, so a mix would show. */
    @Test
    fun everyEvent_namesTheLessonThatWasOpened() = runTest {
        val host = LessonHost(folder.root, firstLesson)
        host.learn()
        host.viewModel.onLearnAgain()
        host.next()
        host.viewModel.onExitClick()
        host.viewModel.onExitConfirmed()

        assertEquals(
            listOf(started(), completed(passed = true, score = 100), started(), exited(index = 2)),
            host.events,
        )
    }

    @Test
    fun appAndServer_giveTheSameScore() = runTest {
        conditions.fail(FakeCall.SUBMIT, FakeFailure.Server())
        val host = LessonHost(folder.root, firstLesson)
        host.learn(wrong = 1)
        val own = host.finished.outcome
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)

        conditions.recover(FakeCall.SUBMIT)
        host.viewModel.onSendAgain()
        assertEquals(ResultDelivery.Sent(openLesson = null), host.finished.delivery)
        assertEquals(own, host.finished.outcome)
        assertEquals(LessonState.LOCKED, stateOfSecondLesson())
    }

    /** The server has the result, only its answer was lost: the same ids must not count twice. */
    @Test
    fun lostAnswer_isSentAgain_andCountsOnce() = runTest {
        conditions.fail(FakeCall.SUBMIT, FakeFailure.Network, afterWork = true)
        val host = LessonHost(folder.root, firstLesson)
        host.learn()
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)
        assertEquals(emptyList<String>(), host.recorded)

        conditions.recover(FakeCall.SUBMIT)
        host.viewModel.onSendAgain()
        assertEquals(LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        assertEquals(listOf(SAMPLE), host.recorded)
    }

    @Test
    fun withheldResult_comesWithTheNextSending() = runTest {
        conditions.withholdNextResult()
        val host = LessonHost(folder.root, firstLesson)
        host.learn()
        assertEquals(ResultDelivery.NotSent, host.finished.delivery)

        host.viewModel.onSendAgain()
        assertEquals("hsk1-u01-l02", (host.finished.delivery as ResultDelivery.Sent).openLesson?.lessonId)
    }

    @Test
    fun refusedAnswer_changesTheScore_toThatOfTheServer() = runTest {
        conditions.reject("e02")
        val host = LessonHost(folder.root, firstLesson)
        host.learn(wrong = 1)

        assertEquals("only the right ones are left", LessonOutcome.Scored(100.0, passed = true), host.finished.outcome)
        val logged = host.logger.entries.map { it.message }
        assertEquals(1, logged.count { it == "Question e02, try 1 rejected: unknown_exercise" })
    }

    private companion object {
        const val SAMPLE = "hsk1-u01-l01"
    }
}
```

`feature/lesson/src/test/resources/robolectric.properties`:

```properties
sdk=35
```

**Khung cho commit test.** Bốn file dưới là chữ ký với thân rỗng; khung đã qua `ktlintCheck`. Các file còn lại của commit test (`LessonResultSenderTest.kt`, `build.gradle.kts`, `LessonUiState.kt`, `LessonFixture.kt`, `LessonLearningTest.kt`, `LessonOpeningTest.kt`, `LessonResultTest.kt`, `LessonSilenceTest.kt`, `LessonWithFakeServerTest.kt`, `MainDispatcherRule.kt`, `robolectric.properties`) là bản cuối ở trên.

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LessonResultSender.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Suppress("UNUSED_PARAMETER")
class LessonResultSender(
    private val repository: LessonRepository,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) : LessonResults {
    @Inject
    constructor(repository: LessonRepository, logger: AppLogger) :
        this(repository, logger, CoroutineScope(SupervisorJob() + Dispatchers.Default))

    override val recorded: Flow<String> = emptyFlow()

    fun send(submission: LessonSubmission): Deferred<LessonResult?> = CompletableDeferred(value = null)
}
```

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LessonResults.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import kotlinx.coroutines.flow.Flow

interface LessonResults {
    val recorded: Flow<String>
}
```

`core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LogNames.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

fun ApiError.logName(): String = ""

internal fun logCode(code: String?): String = ""
```

`feature/lesson/src/main/kotlin/com/vglstudio/tuthanh/feature/lesson/LessonViewModel.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.lesson

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import com.vglstudio.tuthanh.core.exercise.question.ExerciseTypeRegistry
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.logging.AppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@HiltViewModel
@Suppress("UNUSED_PARAMETER")
class LessonViewModel @Inject constructor(
    savedState: SavedStateHandle,
    val exerciseTypes: ExerciseTypeRegistry,
    private val repository: LessonRepository,
    private val sender: LessonResultSender,
    private val assets: RemoteAssets,
    private val player: AudioPlayer,
    private val pinyin: PinyinPreference,
    private val network: NetworkStatus,
    private val analytics: Analytics,
    private val logger: AppLogger,
) : ViewModel() {
    private val _uiState = MutableStateFlow<LessonUiState>(LessonUiState.Loading(title = null))
    val uiState: StateFlow<LessonUiState> = _uiState.asStateFlow()

    private val _closed = MutableStateFlow(false)
    val closed: StateFlow<Boolean> = _closed.asStateFlow()

    fun onRetry() = Unit

    fun onQuestionAction(action: QuestionAction) = Unit

    fun onPinyinChange(shown: Boolean) = Unit

    fun onSendAgain() = Unit

    fun onLearnAgain() = Unit

    fun onExitClick() = Unit

    fun onExitConfirmed() = Unit

    fun onExitDismissed() = Unit

    internal companion object {
        const val ARG_LESSON_ID = "lessonId"
        const val ARG_TITLE = "title"
        const val LOG_TAG = "Lesson"
        const val EVENT_STARTED = "lesson_started"
        const val EVENT_COMPLETED = "lesson_completed"
        const val EVENT_EXITED = "lesson_exited"
    }
}
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên bản sao của nhánh chính ở `96439cc`.
- **Nền:** `origin/main` lúc viết plan là `0f1227b`, chỉ thêm tài liệu so với `96439cc` (`git diff --stat 96439cc origin/main` chỉ có file trong `docs/`), nên không chạy lại trên `0f1227b`. Hai lần merge tài liệu sau đó (tới `223fd9c`) cũng không đổi code. T-014 merge trước task này; hai plan không sửa chung file nào và hai nhánh thử merge không xung đột, và một bản gộp có T-013, T-014, T-015, T-016, T-022 đã xanh ở `:core:exercise`, `:core:designsystem`, `:feature:lesson` (706 test). Bản gộp đó không chạy test của `:core:api`: bước 1 của mục 4 và `check.sh` của task kiểm việc đó.
- **Khác với bản thử trước:** bản đầu chạy trên bản thử của T-021, chưa phải bản đã merge. Bản merge thêm `LessonSounds.silence()` (nội bộ `:core:exercise`) cho lần chạm loa đang phát; `stop()` giữ nguyên chữ ký và nghĩa. Code và test của T-015 không phải đổi dòng nào.
- **Phải chạy lại** các bước của mục 4 khi làm task; đột biến thì chỉ các dòng ghi "chạy lại".

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| Lệnh ở đầu mục 4 | Khung | 76 test, 76 đỏ, không có lỗi biên dịch; `checkModuleDependencies` qua. `ktlintCheck` của `:core:api` và `:feature:lesson` chạy lại riêng với `--rerun-tasks`: qua |
| Lệnh ở đầu mục 4 | Code cuối | 76 test, 0 đỏ; `ktlintCheck` và `checkModuleDependencies` qua |
| `scripts/check.sh` | Code cuối | Qua: 3281 test JVM, 0 lỗi |
| `./gradlew :app:assembleStagingRelease` | Code cuối | Build được |
| `:app:assembleStagingDebug`, có phần thử Hilt tạm | Code cuối | Build được |
| `:app:assembleProductionDebug`, có phần thử Hilt tạm | Code cuối | Không build được, vì thiếu tham số thật (xem "Chưa kiểm") |
| 76 đột biến đối chứng | Code cuối | 73 có test đỏ, 3 còn sống (x08, x09, e19), không đột biến nào lỗi biên dịch |

**Hilt.** `:app` tạm có một activity `@AndroidEntryPoint` lấy `LessonViewModel` bằng `viewModels()` và một `@EntryPoint` lấy `LessonResults`, `LessonResultSender`. `:app:assembleStagingDebug` build được. Trong code Hilt sinh ra, `LessonResultSender` nằm trong một `DoubleCheck` của `SingletonComponent`, và `LessonViewModel` nhận nó từ chính provider đó. Đã gỡ.

**Chưa kiểm:**

- **Bản production.** `:app:assembleProductionDebug` dừng ở `preProductionDebugBuild`, vì máy không có tham số thật `-PadmobAppId`, `-PadUnits`, `-PassetsBaseUrl`. Không đặt giá trị giả để đi qua. Vì vậy đồ thị Hilt của production chưa được kiểm; phần khác của nó là `ProductionApiModule`, vẫn cung cấp `LessonRepository` như staging.
- Máy thật và emulator: chưa có màn nào dùng ViewModel này.
- R8: bản staging release build được, nhưng có thể đã bỏ phần lớn code mới vì chưa ai gọi. T-020 mở thử bản release.

**Lỗi tìm ra khi chạy thử, đã sửa trong code và test của plan:**

- Một lần chạm "Kiểm tra" lọt vào lúc đang hỏi thoát làm một lượt ghi cả `lesson_completed` lẫn `lesson_exited`.
- Thông báo mất mạng đóng mà mạng chưa có lại thì màn đứng mãi ở trạng thái đang tải.
- Ngoại lệ từ lời gọi gửi làm màn đứng mãi ở trạng thái đang gửi.
- `lesson_completed` dùng mã trong nội dung bài, hai sự kiện kia dùng mã của đích điều hướng.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 4 (thêm ba sự kiện phân tích) và điểm 7 (module core dùng chung, `:core:api`). Mức Cao theo điểm chặn. Không chạm điểm 9: không có khóa lưu trữ mới.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Hai module, `:core:api` có thêm lớp công khai |
| B. Độ rõ của yêu cầu | 1 | Spec và ticket rõ; AI tự chốt chỗ phát tín hiệu và lúc hiện lỗi khi thông báo mất mạng đóng |
| C. Khả năng kiểm chứng tự động | 1 | Mọi tiêu chí của ticket có test; đồ thị Hilt của production chưa kiểm được |
| D. Ảnh hưởng chéo | 2 | T-016, T-017, T-020 dựng trên các chữ ký này. Không sửa code có sẵn |
| E. Độ mới của kỹ thuật | 1 | ViewModel theo mẫu của `PathViewModel`; singleton có scope riêng đã có ở `:core:network`. Vẫn chạy thử đủ |
| **Tổng** | 8 | **Mức: Cao**, vì chạm điểm chặn |

**Điểm rủi ro cần rà kỹ:**

- Đếm sự kiện: mỗi lượt đúng một trong hai sự kiện kết thúc, hoặc không sự kiện nào khi ra lúc chưa làm gì hay ở màn của KB-11. Sai thì số liệu sai mà app vẫn chạy bình thường.
- Lượt gửi sống lâu hơn màn: trạng thái của lượt cũ không được chạm lượt mới, và kết quả không được gửi hai lần với hai mã.
- Log: không được có câu trả lời của người học, kể cả qua mã lỗi máy chủ hay message của ngoại lệ.

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: chỉ thêm file mới vào `:core:api`. Hàm `ApiError.logName()` công khai là mới. `PathViewModel.kt` có hàm riêng (`private`) cùng tên, hàm riêng được dùng trước nên không xung đột.
- T-003, T-005, T-011, T-012, T-021 đã merge, nên không còn phải chờ task nào.
- T-013, T-014, T-022 sửa `:core:exercise`, không cùng file với plan này; chạy trước hay sau đều được.
- Đề xuất thứ tự chạy: T-015, rồi T-016, T-017, T-020.

**Cho ticket sau:**

T-016, màn kết quả:

- T-016 sẽ đổi kiểu của `Finished.wrongQuestions`. Hiện là `List<Exercise>`, theo thứ tự trong bài, gồm câu có lần trả lời đầu sai. Chỗ phải sửa theo: `LessonUiState.Finished`, `LessonAttempt.finished()` và một câu khẳng định trong `LessonResultTest.whileSending_theAppsOwnScoreIsShown` (`wrongQuestions = listOf(choose("e2"))`); plan T-016 ghi câu mới ở mục 3.5, giữ ý định "đúng câu sai ở lần đầu, không có câu đúng". `LessonAttempt` có cả `lesson` và `settled.submission.results`, nên lấy được đáp án người học đã chọn.
- Câu bị máy chủ từ chối vẫn có thể nằm trong danh sách đó. Vì vậy có thể gặp điểm 100% mà vẫn có câu sai, hay `NotScored` mà danh sách không rỗng. Màn phải chịu được cả hai.
- `outcome` có ba dạng: `Scored`, `Studied` (không có phần trăm, coi là đạt), `NotScored` (chưa tính được điểm, mời học lại). Phần trăm hiện bằng `shownPercent`, không tự làm tròn.
- `NotSent` thì có "Gửi lại" và không nói bài sau đã mở. "Học lại" lúc này làm mất kết quả chưa gửi, như khi rời màn.

T-017, màn bài học và điều hướng:

- Thuộc tính của đích điều hướng đặt tên đúng `lessonId` và `title`, truyền cả hai. ViewModel đọc theo hai tên này, thiếu `lessonId` thì app dừng.
- Mở bài tiếp theo phải `popUpTo` bài cũ với `inclusive = true`, không chỉ `launchSingleTop`: cùng một đích với tham số khác vẫn có thể giữ ViewModel của bài cũ, hay để bài cũ lại trong ngăn xếp. Có test.
- Route đọc `closed` để rời màn. Nút thoát, nút back và "Về lộ trình" đều gọi `onExitClick()`.
- `files` trong `Learning` truyền cho cả `QuestionFrame` và `rememberQuestionAudio`; `exerciseTypes` lấy từ ViewModel.
- Thoát bài thì ViewModel dừng tiếng và hủy scope của lượt, nên chạm loa trong lúc màn trượt đi không phát thêm (`LessonSilenceTest.exitWithoutAsking_stopsTheSound_andNoneStartsLater`). Lời dặn chặn chạm của plan T-021 đã xong ở đây; T-017 chỉ giữ hành vi này.
- `NoScore` với `BROKEN_CONTENT` vẽ như màn lỗi tải.
- `LoadFailed` có thể đứng trong khoảnh khắc trước `Loading` khi có mạng lại. Không đặt hiệu ứng hay lời đọc riêng lúc vào màn lỗi.

Ticket nối backend, chưa có mã:

- `loadLesson` phải đưa mọi lỗi về `ApiResult`, vì ViewModel không bắt ngoại lệ ở đó; `submit` phải có hạn chờ, vì `LessonResultSender` không tự đặt, thiếu thì màn đứng ở "Đang gửi".

T-020, nối lộ trình với bài học:

- Mọi đường mở bài theo ý `popUpTo` ở T-017 và truyền `lessonId`, `title`.
- `PathViewModel` tiêm `LessonResults`, theo dõi `recorded` trong `init` bằng `viewModelScope`, không theo dõi ở màn hình: màn lộ trình không có mặt khi kết quả được ghi. Vẫn phải tải lại khi quay về lộ trình, vì tín hiệu không phát lại cho người nghe đến sau.
- Test dùng một `LessonResults` giả có `MutableSharedFlow`, không cần dựng `LessonResultSender`.
- Bỏ hàm `logName()` riêng trong `PathViewModel`, dùng `ApiError.logName()` của `:core:api`: hàm riêng ghi nguyên mã lỗi của máy chủ, chưa lọc.
- Kiểm đồ thị Hilt của production ở lần đầu có người build bản production với tham số thật.

Lát 2, hàng chờ kết quả:

- `LessonResultSender` là chỗ tự nhiên cho hàng chờ. Giữ cùng `sessionId` và `attemptId` khi gửi lại. Khi đó test `learnAgain_afterAFailedSending_givesThatResultUp` phải viết lại.
- `recorded` có bộ đệm 1 và bỏ giá trị cũ. Gửi bù nhiều bài liền nhau có thể mất mã bài ở giữa; người nghe cần từng mã thì tăng bộ đệm.

## 7. Điều kiện dừng riêng

- Một test "đúng một lần" (sự kiện, tín hiệu, tự tải lại, gửi lại) chỉ xanh được khi nới câu kiểm: dừng.
- Chữ ký của `LessonRun`, `LessonFiles`, `LessonSounds` hay `PinyinPreference` trên nhánh chính đã đổi so với `96439cc` đến mức phải đổi hành vi ở mục 3.1: dừng.

## 8. Câu hỏi cho người duyệt

1. Tín hiệu kết quả đã ghi phát ở đâu? Đề xuất: `LessonResults` trong `:core:api`, như mục 3.1. Hai feature đều đã phụ thuộc module này.
2. Thông báo mất mạng đóng mà mạng chưa có lại thì sao? Spec không nói. Đề xuất: hiện lỗi có "Thử lại", và vẫn tự tải lại một lần nếu sau đó có mạng.
3. Rời bài khi máy chủ đã trả lời thì `lesson_completed` ghi điểm nào? Đã có trong spec, mục 6: điểm máy chủ. Code làm đúng vậy, test `exitBeforeTheResultScreen_withTheAnswerHere_recordsTheServersScore` giữ điều này.
4. "Học lại" khi kết quả chưa gửi được làm mất kết quả đó. Có hỏi người học trước không? Đề xuất: không, vì lát 1 cũng để mất khi rời màn, và lát 2 có hàng chờ.
5. Giữ hai lớp dự phòng mà không test nào tới được (x08, x09)? Đề xuất: giữ, lý do ở mục 4.
6. Đồ thị Hilt của production chưa kiểm. Có chờ tham số thật rồi mới duyệt không? Đề xuất: không chờ. Phần nối mới không có biến thể theo bản build, và chưa có lối nào vào bài học.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập một lượt cho plan và một lượt cho cả danh sách, ghi ở `docs/runs/RUN-20270102-06.md`, mục 1. Các câu ở mục 8: theo đề xuất.

## 10. Nhật ký thực hiện

### RUN-20270102-06, phiên bản plan 1

- **Kết quả:** đã merge (b9b691b)
- **Nhánh, PR:** `claude/T-015-lesson-logic`, PR #35
- **Đã làm:** phần xử lý của bài học ở `:feature:lesson` và phần gửi kết quả ở `:core:api`. 17 file, đúng mục 3.2, trùng khối code của plan
- **Test viết trước:** 6e9a9bd, 76 test, 76 đỏ trên khung. Phần lớn đỏ ở câu kiểm bước mở bài; 2 test tiếng đỏ vì `lateinit property audio`, 2 test vì `No load is waiting`, 5 test của `LessonResultSenderTest` vì `NoSuchElementException` (khung không gửi gì; mục 4 không nêu riêng loại này). Code ở d7f9fc3, không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 5 ghi chú: (1) `loadLesson` ném ngoại lệ thì màn đứng ở trạng thái tải hoặc app dừng: hợp đồng `ApiResult` cấm ném và hai repository hiện có không ném, ticket nối backend giữ điều này như mục 6; (2) có mạng lại khi lần tải đầu còn treo thì không tự tải lại, khác `PathViewModel`, không trái KB-1, giữ nguyên; (3) `PathViewModel` còn hàm `logName()` riêng chưa lọc mã lỗi, T-020 thay như mục 6; (4) chú thích ở `LessonViewModel.kt:70` nói mọi lời gọi sau khi đóng đều không làm gì, nhưng `onPinyinChange` vẫn lưu lựa chọn, vô hại, sửa chữ khi có ticket chạm file này; (5) hai lớp dự phòng x08, x09 không có test tới được, đã chấp nhận ở mục 8, câu 5
- **Kết quả CI:** xanh ngay lần đầu, gồm bản release. Trên máy `scripts/check.sh` qua, 3342 test, 171 ảnh; `:app:assembleStagingRelease` qua nhưng chưa màn nào gọi code này, nên chưa chứng minh gì về R8; 20/20 đột biến mà mục 4 ghi chạy lại đều đỏ, đúng số test của plan
- **Lệch so với plan:** chỉ cách làm: chép file từ bản nháp rồi so với plan. Số test của `check.sh` là 3342 thay cho 3281, vì nhánh chính đã có thêm T-014
- **Việc còn lại:** như mục 6 cho T-016, T-017, T-020 và ticket nối backend
- **Cần người xem:** không có ảnh mới. Đồ thị Hilt của bản production kiểm ở lần đầu build production với tham số thật
