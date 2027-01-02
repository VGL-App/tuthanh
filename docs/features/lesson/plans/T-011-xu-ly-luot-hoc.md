---
ticket: T-011
title: Module core:exercise, xử lý lượt học
status: approved
version: 1
risk_score: 6
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-011: `:CORE:EXERCISE`: XỬ LÝ LƯỢT HỌC

## 1. Tóm tắt

Viết hai lớp Kotlin thuần cho một lượt học. `LessonRun` giữ thứ tự câu, chấm, làm lại, chốt bài và dựng kết quả gửi. `LessonFiles` tải file của bài, cho thử lại và "Tải lại bài". Cả hai phát ra trạng thái bất biến qua `StateFlow`, ViewModel của T-015 giữ chúng. Mọi luật kiểm bằng unit test JVM với đồng hồ, mã và hạt giống ngẫu nhiên đặt sẵn, thời gian ảo cho phần tải.

Plan viết theo nhánh chính sau khi T-001, T-003 và T-004 merge. Code không dùng gì của T-004.

## 2. Hiểu yêu cầu

Ticket thuộc lát 0, chưa trọn kịch bản nào. Tiêu chí lấy từ phạm vi của ticket, đánh số để mục 4 dẫn tới:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| TC-1 | Thứ tự câu, câu hiện tại, số câu trên thanh tiến độ sau khi trừ câu bị bỏ (KB-2, KB-11) | Theo thứ tự trong bài. Mẫu số là các câu còn lại. Tử số là số câu đã xong cộng một, nên sau "Tải lại bài" vẫn tăng dần |
| TC-2 | Sai lần đầu thì làm lại, lựa chọn đổi thứ tự; hai lựa chọn thì không làm lại; điểm theo lần đầu (KB-4) | Mọi lựa chọn đều sang chỗ khác, không chỉ "thứ tự khác trước" |
| TC-3 | Ngưỡng 80%, 79,9% không thành 80% (KB-36, KB-37) | So số thật với `passScore` của bài, hiện số làm tròn xuống |
| TC-4 | Lúc chốt bài, `omitted` kèm lý do, chọn màn của KB-11 | Chốt ngay lúc trả lời lần cuối hay bỏ câu tính điểm cuối, trước khi bấm "Tiếp tục" |
| TC-5 | Kết quả gửi khớp mẫu của hợp đồng, mã giữ nguyên khi gửi lại | So trên model `LessonSubmission` với giá trị của mẫu ở mục 5 của hợp đồng, vì chưa có phần đổi ra JSON (plan T-003, mục 3.1, phần Cho ticket sau) |
| TC-6 | Tải trước tối đa 10 giây; file thiếu tải tiếp ở câu; thử lại một lần rồi cho bỏ câu; tách lỗi kết nối với lỗi khác (KB-1) | Lỗi kết nối do `RemoteAssets` tự báo để hiện thông báo chung; phần này chỉ chuyển lý do cho màn hình |
| TC-7 | "Tải lại bài": được hết, được một phần, vẫn thiếu hết (KB-11, KB-36) | Chỉ câu bị bỏ vì thiếu file mới vào lại lượt |

Thiết kế tham chiếu: Không có thiết kế riêng, ticket không có giao diện.

ADR liên quan: ADR-0001, ADR-0006, ADR-0015, ADR-0019, ADR-0024, ADR-1001.

## 3. Giải pháp

### 3.1. Cách làm

Code nằm ở gói `com.vglstudio.tuthanh.core.exercise.run`, thư mục `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/`. Không đổi `core/exercise/build.gradle.kts`: T-001 đã khai `:core:api`, `:core:assets`, `:core:logging`, và plugin chung đã có `kotlinx-coroutines-test`. Không có Hilt module: T-015 dựng hai lớp bằng hàm tạo.

**Ai giữ gì.**

| Lớp | Giữ | Không giữ |
| --- | --- | --- |
| `LessonRun` | Câu đã xong, câu bị bỏ vì thiếu file, mọi lần trả lời, kết quả đã chốt | Phần đang chọn, chưa kiểm tra (T-012), file (lớp dưới) |
| `LessonFiles` | Trạng thái từng file, câu nào đã thử lại | Câu nào bị bỏ |
| ViewModel của T-015 | Hai đối tượng trên, và lời gọi nối chúng | Luật |

`LessonRun` có trạng thái bên trong và phát ra `LessonRunState` bất biến. Không chọn một `data class` có hàm trả bản sao, vì việc trả lời sinh mã và đọc đồng hồ: gọi trong `MutableStateFlow.update` có thể chạy lại và sinh mã hai lần. Hai lớp chỉ gọi từ luồng chính. Lời gọi không hợp với lúc đó, ví dụ chạm "Kiểm tra" hai lần, không làm gì.

`answer`, `next` và `skipForMissingFile` nhận mã của câu mà nút đó được vẽ cho; khác câu hiện tại thì không làm gì. Lần chạm thứ hai có thể tới khi lượt đã sang câu sau mà màn chưa vẽ lại. Không so mã thì nó làm thẻ kế trôi qua, bỏ luôn câu nghe kế tiếp vào `omitted`, hay chấm câu sau bằng lựa chọn của câu trước. `retry()` không cần mã: nó chỉ chạy ở `WRONG_FIRST`, không rời câu, nên lần gọi thứ hai không còn gì để làm. Mã câu không chặn được lần chạm thứ hai khi màn đã vẽ lại: nút lúc đó là nút của trạng thái mới và mang đúng mã. Phần đó là việc của khung ở T-012.

**Máy trạng thái của một lượt.**

| Đang ở | Việc | Sang |
| --- | --- | --- |
| Mở bài, mọi câu tính điểm đã mất lúc đọc, hay không còn câu nào | Tạo `LessonRun` | `NoScore(lý do)` ngay, dù còn thẻ |
| Mở bài, còn lại | Tạo `LessonRun` | `Asking`, câu đầu, lần 1 |
| `Asking`, thẻ | `next()` | Câu sau |
| `Asking`, chưa chấm | `answer()` đúng | `CORRECT` |
| `Asking`, lần 1, từ ba lựa chọn | `answer()` sai | `WRONG_FIRST` |
| `Asking`, lần 2, hay câu hai lựa chọn | `answer()` sai | `WRONG_FINAL` |
| `WRONG_FIRST` | `retry()` | `Asking`, lần 2, lựa chọn đổi chỗ |
| `CORRECT`, `WRONG_FINAL` | `next()` | Câu sau |
| `Asking`, lần 1, chưa chấm, câu cần file | `skipForMissingFile()` | Câu vào `omitted`, sang câu sau |
| `Asking`, lần 2, chưa chấm, câu cần file | `skipForMissingFile()` | Câu giữ kết quả sai của lần 1, sang câu sau |
| Hết câu, đã chốt hay bài chỉ có thẻ | | `Finished` |
| Hết câu, mọi câu tính điểm đều bị bỏ | | `NoScore(lý do)` |
| `NoScore(MISSING_FILES)` | `reopen()` có câu về | `Asking`, câu đầu trong các câu vừa về |
| `NoScore(MISSING_FILES)` | `reopen()` rỗng | Giữ nguyên |

**Ca biên đã chốt.**

| Ca | Quyết định |
| --- | --- |
| Đúng 80% | Đạt. Nhân trước chia sau (`correct * 100.0 / counted`), nên 4 trên 5 là 80.0 đúng, không phải 79,99 |
| 79,9% | Chưa đạt, hiện 79 |
| 12 trên 13 | Hiện 92 |
| Đổi chỗ khi làm lại | Thuật toán Sattolo: mọi lựa chọn rời chỗ cũ, luôn kết thúc, không phải xáo lại tới khi khác. Hạt giống tiêm qua `Random` |
| Câu hai lựa chọn | Đếm lựa chọn, không nhìn dạng câu: chọn nghĩa hai lựa chọn cũng không có làm lại |
| Chốt bài | Khi mọi câu tính điểm chưa bị bỏ đều xong và có ít nhất một câu. Sai lần đầu mà còn lần hai thì chưa xong |
| Câu tính điểm cuối bị bỏ | Chốt ngay với các câu đã xong, dù phía sau còn thẻ |
| Bài chỉ có thẻ | Chốt khi hết bài, điểm `null`, đạt |
| Mọi câu tính điểm bị bỏ | Không chốt, `settled` là `null`, không có gì để gửi. Lý do theo thứ tự: thiếu file, dạng chưa biết, nội dung hỏng |
| Lý do của câu không tính điểm | Không xét khi bài vốn có câu tính điểm. Nếu xét, "Tải lại bài" có thể hiện vì một câu mà tải về cũng không cho ra điểm |
| Câu hỏng không có `id` | Không vào `omitted`, vẫn tính khi chọn màn |
| Thiếu file ở lần làm lại | Giữ là sai: điểm theo lần đầu (KB-4), thiếu file không xóa được một lần đã sai. Câu đã có trong `results` nên cũng không vào `omitted` |
| Lần chạm tới khi màn chưa vẽ lại câu mới | Lời gọi mang mã câu cũ không làm gì, câu sau giữ nguyên |
| Câu nào bị chặn khi thiếu file | Chỉ câu nghe, và câu đúng sai có tiếng mà không có lời thoại. Thẻ, câu có chữ trên màn thì học được không cần file, nên không có "Bỏ qua câu này" |
| Hết 10 giây | Thôi chờ, không hủy tải. Tới câu thì nối vào lần tải đang chạy |
| Mọi file lỗi sớm | Vào bài ngay, không chờ đủ 10 giây |
| File đã lỗi lúc tải trước | Tới câu thì tự tải lại một lần; lần này chưa phải là "thử lại" của người học |
| Thử lại | Tính theo câu. Hai câu cùng một file thì mỗi câu phải thử lại riêng |
| Gửi lại | `settled` đặt một lần, cùng một đối tượng, nên cùng `sessionId` và `attemptId` |
| Học lại | Tạo `LessonRun` và `LessonFiles` mới: mọi mã mới, và câu phải thử lại một lần ở lượt này rồi mới bỏ qua được |
| Log | Mã câu, lần thử và kết quả của từng lần trả lời (ADR-0019); không có lựa chọn hay nội dung câu |
| Đồng hồ máy bị chỉnh lùi | `durationMs` ít nhất là 0 |

Câu nói, nút bỏ qua cho trình đọc màn hình và phần kiểu đề chưa có: model của T-003 chưa có dạng nào như vậy, và bảng ở mục 9 của spec để chúng cho lát 6, 7, 10.

**Bước 1 (commit test).** Sáu file test ở mục 4, `LessonRunState.kt` như bước 2, và khung của năm file còn lại để test biên dịch được. Khung giữ gói, tên và chữ ký của bước 2, thân như sau:

| File | Khung |
| --- | --- |
| `ExerciseRules.kt` | `optionIds`, `files`, `requiredFiles` trả danh sách rỗng; `isRight`, `hasSecondTry` trả `false`; `reordered` trả chính danh sách đó |
| `LessonScore.kt` | `lessonScore` trả `LessonScore(0.0, false)`; `shownPercent` trả 0 |
| `NoScoreRule.kt` | Chỉ có `noScoreAtOpening()`, trả `null` |
| `LessonRun.kt` | `state` luôn là `Asking` ở câu đầu (bài rỗng thì `Finished`), tiến độ 0 trên 0, `hasStarted` là `false`, `settled` là `null`; các hàm không làm gì, `questionsMissingFiles()` trả danh sách rỗng |
| `LessonFiles.kt` | `LessonFilesState`, `FileState` như bước 2, trừ `isBlocked`, `canSkip` trả `false`; các hàm của `LessonFiles` không làm gì, `reload` trả tập rỗng |

**Bước 2 (commit code).**

`LessonRunState.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.LessonSubmission

data class LessonRunState(
    val stage: LessonStage,
    val progress: LessonProgress,
    /**
     * At least one question was answered or one card passed, so leaving now would lose something. Skipping a question
     * for a missing file does not count.
     */
    val hasStarted: Boolean,
    /** Set once, as soon as the score cannot change any more; cards may still follow. Send it right away. */
    val settled: SettledLesson?,
)

/** "6/14": [current] is the question on screen, [total] leaves out every question that was dropped. */
data class LessonProgress(val current: Int, val total: Int)

/** Sending again uses this same [submission], so the server sees the same ids. */
data class SettledLesson(val submission: LessonSubmission, val score: LessonScore)

sealed interface LessonStage {
    data class Asking(
        val exercise: Exercise,
        /** 1, or 2 after "Làm lại". */
        val tryNumber: Int,
        /** In the order to show. `true` and `false` for a true or false question, empty for a card. */
        val optionIds: List<String>,
        /** What was checked in this try, empty until then. */
        val answer: List<String> = emptyList(),
        /** Null until an answer is checked. */
        val feedback: AnswerFeedback? = null,
    ) : LessonStage

    /** Every scored question was dropped, or nothing is left to show. Nothing is sent (spec lesson, KB-11). */
    data class NoScore(val reason: NoScoreReason) : LessonStage

    /** The end of the lesson. [LessonRunState.settled] is set. */
    data object Finished : LessonStage
}

enum class AnswerFeedback {
    CORRECT,

    /** Wrong with a second try left: do not show the right answer. */
    WRONG_FIRST,

    WRONG_FINAL,
}

/** In order of priority (spec lesson, KB-11). */
enum class NoScoreReason {
    /** Offer "Tải lại bài". */
    MISSING_FILES,

    /** Ask to update the app. */
    UPDATE_NEEDED,

    /** The lesson could not be loaded. */
    BROKEN_CONTENT,
}
```

`ExerciseRules.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import kotlin.random.Random

/** What the learner picks from, as sent in `answer` (contract, section 3). Empty for a card. */
internal val Exercise.optionIds: List<String>
    get() = when (this) {
        is IntroExercise -> emptyList()
        is ChooseMeaningExercise -> options.map { it.id }
        is TrueFalseExercise -> listOf("true", "false")
    }

internal fun Exercise.isRight(answer: List<String>): Boolean = when (this) {
    is IntroExercise -> false
    is ChooseMeaningExercise -> answer == listOf(answerId)
    is TrueFalseExercise -> answer == listOf(this.answer.toString())
}

/** With two options a second try would give the answer away (spec lesson, KB-4). */
internal val Exercise.hasSecondTry: Boolean get() = optionIds.size > 2

/** Every file the question shows or plays, also those heard only once it is over. */
internal fun Exercise.files(words: Map<String, Word>): List<AssetPath> = when (this) {
    is IntroExercise -> blocks.flatMap { block ->
        when (block) {
            is IntroBlock.WordCard -> listOfNotNull(block.word.audio, block.image)
            is IntroBlock.SentenceCard -> listOf(block.audio)
        }
    }

    is ChooseMeaningExercise -> when (val prompt = prompt) {
        is MeaningPrompt.Hanzi -> listOf(prompt.audio)
        is MeaningPrompt.Listen -> listOf(prompt.audio)
        is MeaningPrompt.Text -> wordIds.mapNotNull { words[it]?.audio }
    }

    is TrueFalseExercise -> listOfNotNull(context?.audio)
}

/** Files without which the question cannot be answered. A card, or a question with its text in view, needs none. */
internal val Exercise.requiredFiles: List<AssetPath>
    get() = when (this) {
        is IntroExercise -> emptyList()
        is ChooseMeaningExercise -> listOfNotNull((prompt as? MeaningPrompt.Listen)?.audio)
        is TrueFalseExercise -> listOfNotNull(context?.takeIf { it.lines.isEmpty() }?.audio)
    }

/** A random order in which every item has moved (Sattolo's algorithm), so a second try never looks the same. */
internal fun List<String>.reordered(random: Random): List<String> {
    val items = toMutableList()
    for (last in items.lastIndex downTo 1) {
        val other = random.nextInt(last)
        items[last] = items[other].also { items[other] = items[last] }
    }
    return items
}
```

`LessonScore.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import kotlin.math.floor

/** [percent] is exact, for comparing. It is null for a lesson that never had a scored question: done is passed. */
data class LessonScore(val percent: Double?, val passed: Boolean)

/** Contract, section 5. Multiplying first keeps whole percents exact: 4 of 5 is 80.0, never 79.99. */
internal fun lessonScore(correct: Int, counted: Int, passScore: Double): LessonScore {
    if (counted == 0) return LessonScore(percent = null, passed = true)
    val percent = correct * 100.0 / counted
    return LessonScore(percent, passed = percent >= passScore)
}

/** The number to show for a score of the app or of the server: rounded down, so 79.9 never reads as 80. */
fun shownPercent(percent: Double): Int = floor(percent).toInt()
```

`NoScoreRule.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.OmitReason

internal data class Dropped(val reason: OmitReason, val scored: Boolean)

internal val Lesson.droppedWhileReading: List<Dropped> get() = skipped.map { Dropped(it.reason, it.scored) }

/**
 * Not null when the lesson is over before it starts. Check it before downloading files: this screen shows at once,
 * also when there are cards left (spec lesson, KB-11).
 */
fun Lesson.noScoreAtOpening(): NoScoreReason? = noScoreReason(exercises, droppedWhileReading)

/**
 * The reasons of scored questions decide; only a lesson without any looks at the others. A missing file of a question
 * that never counts must not offer a reload that cannot lead to a score.
 */
internal fun noScoreReason(left: List<Exercise>, dropped: List<Dropped>): NoScoreReason? {
    if (left.any { it.isScored }) return null
    val scored = dropped.filter { it.scored }
    if (scored.isEmpty() && left.isNotEmpty()) return null
    val reasons = scored.ifEmpty { dropped }.map { it.reason }
    return when {
        OmitReason.ASSET_UNAVAILABLE in reasons -> NoScoreReason.MISSING_FILES
        OmitReason.UNSUPPORTED_TYPE in reasons -> NoScoreReason.UPDATE_NEEDED
        else -> NoScoreReason.BROKEN_CONTENT
    }
}
```

`LessonRun.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.time.Clock
import java.time.Duration
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * One go at a lesson, from the first question to the result to send (spec lesson, KB-2, KB-4, KB-11, KB-36).
 * Learning the lesson again is a new [LessonRun], with new ids.
 *
 * Kept by a ViewModel and called from the main thread only. A call that does not fit the current stage does nothing.
 * Calls that can leave a question, or answer it, name the question the button was drawn for: a second tap that comes
 * in after the run has moved on must not touch the next one. Create it when the first question shows: answer times
 * count from then.
 */
class LessonRun(
    private val lesson: Lesson,
    private val logger: AppLogger,
    private val clock: Clock = Clock.systemUTC(),
    private val random: Random = Random.Default,
    private val newId: () -> String = { UUID.randomUUID().toString() },
) {
    private val sessionId = newId()
    private val exercises = lesson.exercises

    /** Questions with their last answer given, and cards already passed. */
    private val done = mutableSetOf<String>()
    private val missingFiles = mutableSetOf<String>()
    private val results = mutableListOf<AttemptResult>()
    private var settled: SettledLesson? = null
    private var askedAt = clock.instant()

    private val mutableState = MutableStateFlow(
        stateOf(lesson.noScoreAtOpening()?.let(::noScore) ?: nextStage()),
    )
    val state: StateFlow<LessonRunState> = mutableState.asStateFlow()

    /** "Kiểm tra". [answer] holds option ids, as sent to the server. */
    fun answer(exerciseId: String, answer: List<String>) {
        val asking = asking(exerciseId) ?: return
        val exercise = asking.exercise
        if (asking.feedback != null || exercise.optionIds.isEmpty() || answer.isEmpty()) return
        val right = exercise.isRight(answer)
        val now = clock.instant()
        results += AttemptResult(
            attemptId = newId(),
            exerciseId = exercise.id,
            tryNumber = asking.tryNumber,
            outcome = if (right) AttemptOutcome.CORRECT else AttemptOutcome.WRONG,
            answer = answer,
            // The device clock may be set back while a question is open.
            durationMs = Duration.between(askedAt, now).toMillis().coerceAtLeast(0),
            answeredAt = now,
        )
        val feedback = when {
            right -> AnswerFeedback.CORRECT
            asking.tryNumber == 1 && exercise.hasSecondTry -> AnswerFeedback.WRONG_FIRST
            else -> AnswerFeedback.WRONG_FINAL
        }
        logger.info(TAG, "Question ${exercise.id}, try ${asking.tryNumber}: $feedback")
        if (feedback != AnswerFeedback.WRONG_FIRST) finish(exercise)
        show(asking.copy(answer = answer, feedback = feedback))
    }

    /** "Làm lại", after a first wrong answer. It stays on the question, so a second tap finds nothing to do. */
    fun retry() {
        val asking = asking()?.takeIf { it.feedback == AnswerFeedback.WRONG_FIRST } ?: return
        askedAt = clock.instant()
        show(LessonStage.Asking(asking.exercise, tryNumber = 2, optionIds = asking.optionIds.reordered(random)))
    }

    /** "Tiếp tục", after the last answer to a question, or on a card. */
    fun next(exerciseId: String) {
        val exercise = asking(exerciseId)?.exercise ?: return
        if (exercise.optionIds.isEmpty()) finish(exercise)
        if (exercise.id in done) show(nextStage())
    }

    /**
     * "Bỏ qua câu này", when [LessonFilesState.canSkip]. A question already answered once stays wrong: it is in the
     * results, so it cannot be dropped too.
     */
    fun skipForMissingFile(exerciseId: String) {
        val asking = asking(exerciseId)?.takeIf { it.feedback == null } ?: return
        val exercise = asking.exercise
        if (exercise.requiredFiles.isEmpty()) return
        if (asking.tryNumber == 1) {
            missingFiles += exercise.id
            logger.info(TAG, "Question ${exercise.id} dropped: ${OmitReason.ASSET_UNAVAILABLE.code}")
            settleWhenScoreIsFinal()
        } else {
            finish(exercise)
        }
        show(nextStage())
    }

    /** The questions "Tải lại bài" has to find files for: give them to [LessonFiles.reload], then call [reopen]. */
    fun questionsMissingFiles(): List<Exercise> = exercises.filter { it.id in missingFiles }

    /** Goes on with the questions in [exerciseIds], whose files are here now. None of them: the screen stays. */
    fun reopen(exerciseIds: Set<String>) {
        val stage = state.value.stage
        if (stage !is LessonStage.NoScore) return
        val back = missingFiles.intersect(exerciseIds)
        logger.info(TAG, "Reload: ${back.size} of ${missingFiles.size} questions are back")
        if (back.isEmpty()) return
        missingFiles -= back
        show(nextStage())
    }

    private fun asking() = state.value.stage as? LessonStage.Asking

    private fun asking(exerciseId: String) = asking()?.takeIf { it.exercise.id == exerciseId }

    private fun finish(exercise: Exercise) {
        done += exercise.id
        settleWhenScoreIsFinal()
    }

    private fun settleWhenScoreIsFinal() {
        val scored = exercises.filter { it.isScored && it.id !in missingFiles }
        if (scored.isNotEmpty() && scored.all { it.id in done }) settle()
    }

    private fun nextStage(): LessonStage {
        val next = exercises.firstOrNull { it.id !in done && it.id !in missingFiles }
        if (next != null) {
            askedAt = clock.instant()
            return LessonStage.Asking(next, tryNumber = 1, optionIds = next.optionIds)
        }
        val dropped = lesson.droppedWhileReading +
            questionsMissingFiles().map { Dropped(OmitReason.ASSET_UNAVAILABLE, it.isScored) }
        noScoreReason(exercises.filter { it.id in done }, dropped)?.let { return noScore(it) }
        // Only a lesson of cards gets here unsettled: its end is what settles it.
        settle()
        return LessonStage.Finished
    }

    private fun noScore(reason: NoScoreReason): LessonStage {
        logger.info(TAG, "Lesson ${lesson.id} has no score: $reason")
        return LessonStage.NoScore(reason)
    }

    private fun settle() {
        if (settled != null) return
        val firstTries = results.filter { it.tryNumber == 1 }
        val correct = firstTries.count { it.outcome == AttemptOutcome.CORRECT }
        val score = lessonScore(correct, firstTries.size, lesson.passScore)
        val submission = LessonSubmission(
            sessionId = sessionId,
            lessonId = lesson.id,
            lessonVersion = lesson.version,
            exerciseCount = firstTries.size,
            results = results.toList(),
            omitted = omitted(),
        )
        settled = SettledLesson(submission, score)
        logger.info(TAG, "Lesson ${lesson.id} settled: $correct of ${firstTries.size}, passed=${score.passed}")
    }

    /** A question without a usable id cannot be named to the server (see `SkippedExercise`). */
    private fun omitted(): List<OmittedExercise> =
        lesson.skipped.mapNotNull { skipped -> skipped.id?.let { OmittedExercise(it, skipped.reason) } } +
            questionsMissingFiles().map { OmittedExercise(it.id, OmitReason.ASSET_UNAVAILABLE) }

    private fun show(stage: LessonStage) {
        mutableState.value = stateOf(stage)
    }

    private fun stateOf(stage: LessonStage): LessonRunState {
        val total = exercises.size - missingFiles.size
        val current = if (stage is LessonStage.Asking) (done - stage.exercise.id).size + 1 else total
        return LessonRunState(
            stage = stage,
            progress = LessonProgress(current, total),
            hasStarted = done.isNotEmpty() || results.isNotEmpty(),
            settled = settled,
        )
    }

    private companion object {
        const val TAG = "lesson-run"
    }
}
```

`LessonFiles.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.File
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Files of one lesson (spec lesson, KB-1, KB-11). Downloads run in [scope], the `viewModelScope` of the lesson:
 * they stop when it is cancelled. Call from the main thread only.
 *
 * [RemoteAssets] itself reports a lost connection, which opens the common network dialog. Here the reason is only
 * passed on in [FileState.Missing].
 */
class LessonFiles(
    private val lesson: Lesson,
    private val assets: RemoteAssets,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) {
    private val downloads = mutableMapOf<AssetPath, Job>()
    private val mutableState = MutableStateFlow(LessonFilesState())
    val state: StateFlow<LessonFilesState> = mutableState.asStateFlow()

    /** Downloads every file. Returns when all have an outcome, after 10 seconds at most; the rest goes on. */
    suspend fun preload() {
        val jobs = lesson.exercises.flatMap { it.files(lesson.words) }.distinct().mapNotNull(::download)
        withTimeoutOrNull(PRELOAD_LIMIT) { jobs.joinAll() }
        val ready = state.value.files.values.count { it is FileState.Ready }
        logger.info(TAG, "Lesson ${lesson.id} opens with $ready of ${state.value.files.size} files")
    }

    /** Call when a question comes on screen: what it still lacks is downloaded, once. */
    fun enter(exercise: Exercise) {
        exercise.files(lesson.words).forEach(::download)
    }

    /** The retry button of a question. Failing again for a file it needs lets the learner skip the question. */
    fun retry(exercise: Exercise) {
        val missing = exercise.files(lesson.words).filter { state.value.of(it) is FileState.Missing }
        if (missing.isEmpty()) return
        logger.info(TAG, "Question ${exercise.id}: retry ${missing.size} files")
        mutableState.update { it.copy(retriedIds = it.retriedIds + exercise.id) }
        missing.forEach(::download)
    }

    /** "Tải lại bài": downloads only what [questions] still need. Returns the ids of those that can be asked now. */
    suspend fun reload(questions: List<Exercise>): Set<String> {
        questions.flatMap { it.requiredFiles }.distinct().mapNotNull(::download).joinAll()
        return questions.filterNot { state.value.isBlocked(it) }.map { it.id }.toSet()
    }

    /** Null when the file is here. A download already running is joined, not started again. */
    private fun download(path: AssetPath): Job? {
        if (state.value.of(path) is FileState.Ready) return null
        downloads[path]?.takeIf { it.isActive }?.let { return it }
        set(path, FileState.Loading)
        val job = scope.launch {
            val outcome = when (val result = assets.load(path)) {
                is AssetResult.Ready -> FileState.Ready(result.file)
                is AssetResult.Unavailable -> FileState.Missing(result.reason)
            }
            set(path, outcome)
        }
        downloads[path] = job
        return job
    }

    private fun set(path: AssetPath, file: FileState) {
        mutableState.update { it.copy(files = it.files + (path to file)) }
    }

    private companion object {
        const val TAG = "lesson-files"
        val PRELOAD_LIMIT = 10.seconds
    }
}

data class LessonFilesState(
    internal val files: Map<AssetPath, FileState> = emptyMap(),
    /** Questions whose retry button was used. */
    internal val retriedIds: Set<String> = emptySet(),
) {
    /** Null when nothing asked for this file yet. */
    fun of(path: AssetPath): FileState? = files[path]

    /** The question cannot be answered yet. Never true for a card, or for a question with its text in view. */
    fun isBlocked(exercise: Exercise): Boolean = exercise.requiredFiles.any { of(it) !is FileState.Ready }

    /** Show "Bỏ qua câu này": a file the question needs is still missing after one retry. */
    fun canSkip(exercise: Exercise): Boolean {
        val files = exercise.requiredFiles.map(::of)
        return exercise.id in retriedIds && files.any { it is FileState.Missing } && FileState.Loading !in files
    }
}

sealed interface FileState {
    data object Loading : FileState

    data class Ready(val file: File) : FileState

    /** [reason] is `NETWORK` for a lost connection; any other reason opens no dialog. */
    data class Missing(val reason: AssetFailureReason) : FileState
}
```

**Cho ticket sau:**

- T-015, mở bài: `lesson.noScoreAtOpening()` khác `null` thì hiện màn của KB-11 ngay, không tải file. Còn lại thì tạo `LessonFiles(..., viewModelScope)`, chờ `preload()`, rồi mới tạo `LessonRun`, vì giờ của câu đầu tính từ lúc tạo. Mỗi lần câu hiện tại đổi thì gọi `files.enter(câu)` một lần, không gọi lại khi xoay máy.
- T-015, gửi kết quả: theo dõi `state.settled`, khác `null` là gửi ngay, lúc đó người học có thể còn đang xem phản hồi của câu cuối hay còn thẻ. "Gửi lại" thì gửi lại đúng `settled.submission`.
- T-015, "Tải lại bài": `run.reopen(files.reload(run.questionsMissingFiles()))`, trong một coroutine, khóa nút trong lúc chờ. `reload` không có giới hạn 10 giây; nó kết thúc khi mọi lần tải có kết quả. Mất mạng thì có hạn kết nối và hạn đọc 15 giây của `:core:assets`, nhưng hạn đọc tính cho từng lần đọc, nên mạng nhỏ giọt có thể kéo rất lâu: giữ nút thoát bấm được trong lúc tải lại.
- T-015 và T-012, chạm hai lần: `answer`, `next`, `skipForMissingFile` nhận mã câu. Mã đi từ câu đang vẽ, qua callback của màn, tới ViewModel. ViewModel không tự lấy mã từ `run.state.value` lúc nhận lời gọi, vì khi đó phép so luôn khớp.
- T-015, thoát: `hasStarted` là `false`, `settled` khác `null`, hay `stage` là `NoScore` thì ra ngay, không hỏi; còn lại thì hỏi. Thẻ đã qua cũng tính là đã bắt đầu; câu bị bỏ vì thiếu file thì không. Hủy `viewModelScope` thì hai lớp này thôi chờ và không cập nhật trạng thái nữa, nên không có hàm dừng riêng. Một lần đọc mạng đang dở của `:core:assets` không ngắt được giữa chừng, luồng IO còn chạy tới khi đọc xong hay hết hạn. Hàm dừng tiếng là của T-021.
- T-015, `exercise_index` của `lesson_exited` lấy từ `progress.current`. Chỉ ghi sự kiện này khi người học xác nhận thoát ở hộp hỏi; các ca ra ngay không ghi (spec, mục 6).
- T-015, "Học lại": tạo cả `LessonRun` lẫn `LessonFiles` mới. `LessonFiles` nhớ câu nào đã thử lại, dùng tiếp thì nút "Bỏ qua câu này" hiện khi lượt mới chưa thử lại lần nào, trái KB-1. File đã tải nằm trên máy, `RemoteAssets` trả ngay, không tải lại từ mạng.
- T-015, hệ thống tắt tiến trình: mất `LessonRun`, kể cả `settled` chưa gửi; mở lại thì tải bài và bắt đầu từ câu 1 với `sessionId` mới. Xoay máy thì không mất, vì ViewModel giữ. Phần học tiếp của KB-2 để lát 2, theo bảng ở mục 9 của spec.
- Backend: `durationMs` tính từ lúc câu hiện ra tới lúc bấm "Kiểm tra", gồm cả thời gian chờ file, mất mạng và app ở nền. Hợp đồng chưa định nghĩa, nên số này không phải thời gian suy nghĩ thật.
- T-012, bấm hai lần liền: nút đáy bỏ qua lần chạm trong một khoảng ngắn sau khi `exercise.id`, `tryNumber` hay `feedback` đổi, vì mã câu không chặn được lần chạm thứ hai sau khi màn đã vẽ lại. Plan T-012 chốt khoảng này và có test.
- T-012: `Asking.optionIds` là thứ tự để vẽ. Phần đang chọn là của khung; xóa nó khi `exercise.id` hay `tryNumber` đổi. Luật theo dạng câu ở lại `ExerciseRules.kt`, phần đăng ký của T-012 chỉ lo giao diện. Thêm dạng mới thì thêm một nhánh ở `ExerciseRules.kt`, không sửa file giao diện của dạng khác. Các `when` ở đó đủ nhánh theo model, nên quên luật thì không biên dịch được.
- T-016: hiện điểm bằng `shownPercent`, cho cả điểm app tự tính và `score` của máy chủ. Câu sai là các phần tử có `tryNumber` 1 và `outcome` `WRONG` trong `settled.submission.results`.
- T-021: loa đọc `files.state.of(đường dẫn)`. Câu bị chặn theo `isBlocked`, nút "Bỏ qua câu này" theo `canSkip`. Nút thử lại gọi `files.retry(câu)`, nút bỏ qua gọi `run.skipForMissingFile(mã câu đang vẽ)`. File không bắt buộc mà thiếu thì chỉ có nút thử lại. File bắt buộc đang `Loading` thì hiện trạng thái chờ ở câu, vì lúc đó chưa có nút thử lại hay bỏ qua, và lần tải có thể lâu.
- Lát 3: `LessonFiles.retry()` đánh dấu câu đã thử lại cả khi file thiếu là file không bắt buộc. Hiện chưa dạng nào có cả hai loại file; dạng có cả hai thì chỉ đánh dấu khi thử lại file bắt buộc.
- Lát 2: lưu chỗ dở cần đọc và dựng lại được phần trong của `LessonRun`; hiện chưa có.
- Lát 6: `LessonRun` chưa đọc `SectionFeedback.ON_SUBMIT`, nên phần kiểu đề đang chạy như phần học. Hợp đồng, mục 2, nói làm lại chỉ áp cho phần `immediate`.
- Lát 7: câu nói còn sau câu tính điểm cuối phải vào `results` là `skipped` lúc chốt, và `exerciseCount` khi đó đếm cả câu nói.
- Lát 10: nút bỏ qua cho trình đọc màn hình thêm lý do `SCREEN_READER`. Mọi câu tính điểm đều bỏ vì lý do đó thì bài đạt, nên `noScoreReason` phải loại lý do này trước.

**Quay lui.** Revert PR là đủ: chưa màn nào dùng, không có dữ liệu trên máy.

### 3.2. Danh sách file

Thư mục nguồn `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/` và thư mục test `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/`.

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonRunState.kt` | Trạng thái của một lượt |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/ExerciseRules.kt` | Luật theo dạng câu: lựa chọn, đáp án, file, đổi chỗ |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonScore.kt` | Tính điểm, làm tròn |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/NoScoreRule.kt` | Bảng của KB-11 |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonRun.kt` | Lượt học, chốt bài, kết quả gửi |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonFiles.kt` | Tải trước, tải tiếp, thử lại, tải lại bài |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonRunFixture.kt` | Bài, câu, đồng hồ cho test |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonRunTest.kt` | 18 test |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonScoreTest.kt` | 5 test |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/NoScoreTest.kt` | 8 test |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonSubmissionTest.kt` | 5 test |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonFilesTest.kt` | 13 test |

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có. Chưa màn nào dùng phần này
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không thêm file nào; chỉ tải các đường dẫn có trong bài qua `RemoteAssets`
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. `kotlinx-coroutines` đã có trên classpath của module. `java.time` có sẵn từ API 26, đúng `minSdk`

### 3.4. Phương án dự phòng

Không có. Phần này chỉ dùng Kotlin và coroutine như các module đang có; lỗi biên dịch hay ktlint thì sửa tại chỗ (ADR-0051, L5).

### 3.5. Hành vi đã có bị đổi

Không có. Plan chỉ tạo file Kotlin mới, không sửa hay xóa file Kotlin nào đã có. `scripts/existing-tests.py` không báo test nào phải xem.

## 4. Kiểm thử

Mọi test là unit test JVM, không cần Robolectric, không chờ thật.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| TC-1 | Unit test | `LessonRunTest.questions_comeInLessonOrder_withProgress`, `droppedQuestions_areNotInProgress`, `callsThatDoNotFit_doNothing`, `hasStarted_afterTheFirstCardOrAnswer`, `log_hasResults_butNoAnswers` |
| TC-1, chạm hai lần | Unit test | `LessonRunTest.secondTapOnNext_keepsTheNextCard`, `secondTapOnSkip_keepsTheNextQuestion`, `lateAnswer_isNotGivenToTheNextQuestion` |
| TC-2, làm lại | Unit test | `LessonRunTest.rightAnswer_hasNoSecondTry`, `wrongTwice_showsBothTries`, `twoOptions_wrongIsFinal` |
| TC-2, đổi chỗ | Unit test | `LessonRunTest.retry_movesEveryOption_forEverySeed`: 3, 4, 5 lựa chọn, 200 hạt giống |
| TC-2, điểm theo lần đầu | Unit test | `LessonRunTest.score_isFromFirstTries`, `score_hasNoCardsAndNoDroppedQuestions` |
| TC-3 | Unit test | `LessonScoreTest.exactlyTheThreshold_passes`, `justBelow_failsAndIsNotShownAsThreshold`, `shownPercent_isRoundedDown` (mọi cặp tới 200 câu), `threshold_isTheOneOfTheLesson`, `nothingCounted_passesWithoutScore` |
| TC-4, lúc chốt | Unit test | `LessonRunTest.settles_atTheLastAnswer_beforeNext`, `lastScoredQuestionDropped_settlesWithTheOthers`, `cardsOnly_settleAtTheEnd_withoutScore`, `skippedDuringSecondTry_staysWrong_notOmitted` |
| TC-4, chọn màn | Unit test | `NoScoreTest`, cả 8 test: ba lý do, thứ tự ưu tiên, hiện ngay hay cuối bài, câu không có `id`, câu không tính điểm |
| TC-5 | Unit test | `LessonSubmissionTest.contractSample_isBuilt`, `omitted_hasEveryReason_butNoQuestionWithoutId`, `sendingAgain_usesTheSameSubmission`, `learningAgain_hasNewIds`, `clockSetBack_durationIsNotNegative` |
| TC-6, tải trước | Unit test, thời gian ảo | `LessonFilesTest.preload_returnsAsSoonAsAllFilesAreHere`, `preload_stopsWaitingAfterTenSeconds_butNotTheDownload`, `preload_failedFiles_doNotHoldTheLesson`, `preload_asksForEveryFileOnce` |
| TC-6, ở câu | Unit test, thời gian ảo | `LessonFilesTest.enter_loadsWhatFailedBefore`, `skip_onlyAfterOneFailedRetry`, `retryOnOneQuestion_doesNotAllowSkippingAnother`, `fileNotNeededToAnswer_doesNotBlock`, `lostConnection_isToldApart`, `cancelledScope_stopsDownloads` |
| TC-7 | Unit test | `LessonFilesTest.reload_allBack`, `reload_someBack`, `reload_nothingBack_staysThere` |

Mẫu ở mục 5 của hợp đồng có câu nói `e13`, gửi là `skipped`. App chưa có dạng câu nói tới lát 7, nên test so sáu phần tử còn lại và `exerciseCount` là 5 thay vì 6. Mẫu có `e12` là câu viết chữ, cũng chưa có dạng; test thay bằng câu nghe thiếu file, vì chỉ `omitted` của nó cần khớp.

`LessonRunFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSection
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SectionFeedback
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.random.Random

internal fun audioOf(name: String) = AssetPath("audio/v1/$name.ogg")

internal fun word(id: String) = Word(
    id = id,
    hanzi = "书",
    syllables = emptyList(),
    meaning = "sách",
    sinoVietnamese = null,
    audio = audioOf(id),
    hskLevel = 1,
)

internal val wordBook = word("w_shu")

/** Can be read without its file. */
internal fun card(id: String) = IntroExercise(
    id = id,
    wordIds = listOf(wordBook.id),
    explanation = null,
    blocks = listOf(IntroBlock.WordCard(wordBook, image = AssetPath("images/v1/$id.webp"))),
)

/** The right option is `a`. */
internal fun choose(id: String, prompt: MeaningPrompt = MeaningPrompt.Text("sách"), options: String = "abc") =
    ChooseMeaningExercise(
        id = id,
        wordIds = listOf(wordBook.id),
        explanation = null,
        prompt = prompt,
        options = options.map { MeaningOption("$it", OptionLabel.Meaning("nghĩa $it"), whyWrong = null) },
        answerId = "a",
    )

/** Cannot be answered without the file `audio/v1/<id>.ogg`. */
internal fun listen(id: String) = choose(id, MeaningPrompt.Listen(audioOf(id), hanzi = "书"))

internal fun trueFalse(id: String, answer: Boolean) = TrueFalseExercise(
    id = id,
    wordIds = emptyList(),
    explanation = null,
    context = null,
    statement = Statement.Vietnamese("Đây là sách."),
    answer = answer,
)

internal fun lessonOf(vararg exercises: Exercise, skipped: List<SkippedExercise> = emptyList()) = Lesson(
    id = "hsk1-u02-l03",
    version = 3,
    title = "Đây là sách",
    hskLevel = 1,
    passScore = 80.0,
    newWordIds = emptyList(),
    words = mapOf(wordBook.id to wordBook),
    sections = listOf(LessonSection("learn", SectionFeedback.IMMEDIATE, exercises.toList())),
    skipped = skipped,
)

internal fun skipped(id: String?, reason: OmitReason, scored: Boolean = true) =
    SkippedExercise(id, type = null, reason = reason, scored = scored)

internal class SettableClock(var now: Instant = Instant.parse("2027-01-01T08:00:00Z")) : Clock() {
    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this

    fun advance(millis: Long) {
        now = now.plusMillis(millis)
    }
}

/** Ids are `id-1`, `id-2`, ...; the first one is the session. */
internal fun runOf(
    lesson: Lesson,
    clock: Clock = SettableClock(),
    logger: RecordingAppLogger = RecordingAppLogger(),
    seed: Int = 1,
    newId: () -> String = countingIds(),
) = LessonRun(lesson, logger, clock, Random(seed), newId)

internal fun countingIds(): () -> String {
    var last = 0
    return { "id-${++last}" }
}

internal val LessonRun.asking get() = state.value.stage as LessonStage.Asking

internal val LessonRun.askedId get() = asking.exercise.id

internal val LessonRun.settled get() = state.value.settled

/** The calls of a screen that is up to date: they name the question on screen. */
internal fun LessonRun.answer(answer: List<String>) = answer(askedId, answer)

internal fun LessonRun.next() = next(askedId)

internal fun LessonRun.skipForMissingFile() = skipForMissingFile(askedId)

internal fun LessonRun.answerAndNext(vararg answer: String) {
    answer(answer.toList())
    next()
}
```

`LessonRunTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonRunTest {
    @Test
    fun questions_comeInLessonOrder_withProgress() {
        val run = runOf(lessonOf(card("e1"), choose("e2"), trueFalse("e3", answer = true)))

        assertEquals("e1", run.askedId)
        assertEquals(LessonProgress(1, 3), run.state.value.progress)
        run.next()
        assertEquals("e2", run.askedId)
        assertEquals(listOf("a", "b", "c"), run.asking.optionIds)
        run.answer(listOf("a"))
        assertEquals("still on the answered question", LessonProgress(2, 3), run.state.value.progress)
        run.next()
        assertEquals("e3", run.askedId)
        assertEquals(listOf("true", "false"), run.asking.optionIds)
        run.answerAndNext("true")
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(LessonProgress(3, 3), run.state.value.progress)
    }

    @Test
    fun droppedQuestions_areNotInProgress() {
        val run = runOf(
            lessonOf(listen("e1"), choose("e2"), skipped = listOf(skipped("e0", OmitReason.UNSUPPORTED_TYPE))),
        )

        assertEquals(LessonProgress(1, 2), run.state.value.progress)
        run.skipForMissingFile()
        assertEquals("e2", run.askedId)
        assertEquals(LessonProgress(1, 1), run.state.value.progress)
    }

    @Test
    fun rightAnswer_hasNoSecondTry() {
        val run = runOf(lessonOf(choose("e1"), choose("e2")))

        run.answer(listOf("a"))

        assertEquals(AnswerFeedback.CORRECT, run.asking.feedback)
        assertEquals(listOf("a"), run.asking.answer)
        run.retry()
        assertEquals("retry does nothing", AnswerFeedback.CORRECT, run.asking.feedback)
        run.next()
        assertEquals("e2", run.askedId)
    }

    @Test
    fun wrongTwice_showsBothTries() {
        val run = runOf(lessonOf(choose("e1"), choose("e2")))

        run.answer(listOf("b"))
        assertEquals(AnswerFeedback.WRONG_FIRST, run.asking.feedback)
        run.next()
        assertEquals("cannot leave before the second try", "e1", run.askedId)

        run.retry()
        assertEquals(2, run.asking.tryNumber)
        assertNull(run.asking.feedback)
        assertEquals(emptyList<String>(), run.asking.answer)

        run.answer(listOf("c"))
        assertEquals(AnswerFeedback.WRONG_FINAL, run.asking.feedback)
        assertEquals(listOf("c"), run.asking.answer)
        run.next()
        assertEquals("e2", run.askedId)
    }

    @Test
    fun twoOptions_wrongIsFinal() {
        val lesson = lessonOf(trueFalse("e1", answer = true), choose("e2", options = "ab"), choose("e3"))
        val run = runOf(lesson)

        run.answer(listOf("false"))
        assertEquals(AnswerFeedback.WRONG_FINAL, run.asking.feedback)
        run.next()
        run.answer(listOf("b"))
        assertEquals(AnswerFeedback.WRONG_FINAL, run.asking.feedback)
        run.next()
        assertEquals("e3", run.askedId)
    }

    @Test
    fun retry_movesEveryOption_forEverySeed() {
        for (options in listOf("abc", "abcd", "abcde")) {
            val orders = (0 until 200).map { seed ->
                val run = runOf(lessonOf(choose("e1", options = options)), seed = seed)
                val before = run.asking.optionIds
                run.answer(listOf("b"))
                run.retry()
                val after = run.asking.optionIds
                assertEquals("same options", before.sorted(), after.sorted())
                before.zip(after).forEach { (old, new) -> assertNotEquals("seed $seed: $after", old, new) }
                after
            }
            assertTrue("the order depends on the seed", orders.distinct().size > 1)
        }
    }

    @Test
    fun score_isFromFirstTries() {
        val run = runOf(lessonOf(choose("e1"), choose("e2")))

        run.answer(listOf("b"))
        run.retry()
        run.answerAndNext("a")
        run.answerAndNext("a")

        assertEquals(LessonScore(50.0, passed = false), run.settled?.score)
    }

    @Test
    fun score_hasNoCardsAndNoDroppedQuestions() {
        val run = runOf(
            lessonOf(
                card("e1"),
                listen("e2"),
                choose("e3"),
                skipped = listOf(skipped("e4", OmitReason.UNSUPPORTED_TYPE)),
            ),
        )

        run.next()
        run.skipForMissingFile()
        run.answer(listOf("a"))

        assertEquals(LessonScore(100.0, passed = true), run.settled?.score)
    }

    @Test
    fun settles_atTheLastAnswer_beforeNext() {
        val run = runOf(lessonOf(choose("e1"), choose("e2"), card("e3")))

        run.answerAndNext("a")
        assertNull(run.settled)
        run.answer(listOf("b"))
        assertNull("a second try is still to come", run.settled)
        run.retry()
        run.answer(listOf("b"))

        val settled = run.settled
        assertNotNull(settled)
        run.next()
        assertEquals("cards still follow", "e3", run.askedId)
        run.next()
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals("settled once", settled, run.settled)
    }

    @Test
    fun lastScoredQuestionDropped_settlesWithTheOthers() {
        val run = runOf(lessonOf(choose("e1"), listen("e2"), card("e3")))

        run.answerAndNext("a")
        assertNull(run.settled)
        run.skipForMissingFile()

        assertEquals("settled before the card is passed", "e3", run.askedId)
        assertEquals(LessonScore(100.0, passed = true), run.settled?.score)
        assertEquals(listOf(OmittedExercise("e2", OmitReason.ASSET_UNAVAILABLE)), run.settled?.submission?.omitted)
    }

    @Test
    fun cardsOnly_settleAtTheEnd_withoutScore() {
        val run = runOf(lessonOf(card("e1"), card("e2")))

        run.next()
        assertNull(run.settled)
        run.next()

        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(LessonScore(percent = null, passed = true), run.settled?.score)
        assertEquals(0, run.settled?.submission?.exerciseCount)
    }

    @Test
    fun skippedDuringSecondTry_staysWrong_notOmitted() {
        val run = runOf(lessonOf(listen("e1")))

        run.answer(listOf("b"))
        run.retry()
        run.skipForMissingFile()

        val submission = checkNotNull(run.settled).submission
        assertEquals(listOf(AttemptOutcome.WRONG), submission.results.map { it.outcome })
        assertEquals(emptyList<OmittedExercise>(), submission.omitted)
        assertEquals(LessonScore(0.0, passed = false), run.settled?.score)
    }

    @Test
    fun callsThatDoNotFit_doNothing() {
        val run = runOf(lessonOf(card("e1"), listen("e2"), choose("e3")))

        run.answer(listOf("a"))
        run.skipForMissingFile()
        assertEquals("a card has no answer and needs no file", "e1", run.askedId)
        run.next()
        run.next()
        assertEquals("not answered yet", "e2", run.askedId)
        run.answer(emptyList())
        assertNull(run.asking.feedback)
        run.answer(listOf("a"))
        run.answer(listOf("b"))
        run.skipForMissingFile()
        run.reopen(setOf("e2"))
        assertEquals(listOf("a"), run.asking.answer)
        run.next()
        run.answer(listOf("a"))

        assertEquals("one result per check", 2, run.settled?.submission?.results?.size)
    }

    @Test
    fun secondTapOnNext_keepsTheNextCard() {
        val run = runOf(lessonOf(card("e1"), card("e2"), choose("e3"), card("e4"), card("e5")))

        run.next("e1")
        run.next("e1")
        assertEquals("after a card", "e2", run.askedId)
        run.next("e2")
        run.answer("e3", listOf("a"))
        run.next("e3")
        run.next("e3")
        assertEquals("after an answer", "e4", run.askedId)
    }

    @Test
    fun secondTapOnSkip_keepsTheNextQuestion() {
        val run = runOf(lessonOf(listen("e1"), listen("e2"), choose("e3")))

        run.skipForMissingFile("e1")
        run.skipForMissingFile("e1")

        assertEquals("e2", run.askedId)
        assertEquals(LessonProgress(1, 2), run.state.value.progress)
        assertEquals(listOf("e1"), run.questionsMissingFiles().map { it.id })
    }

    @Test
    fun lateAnswer_isNotGivenToTheNextQuestion() {
        val run = runOf(lessonOf(listen("e1"), choose("e2")))

        run.skipForMissingFile("e1")
        run.answer("e1", listOf("b"))

        assertEquals("e2", run.askedId)
        assertNull(run.asking.feedback)
        assertFalse(run.state.value.hasStarted)
    }

    @Test
    fun hasStarted_afterTheFirstCardOrAnswer() {
        val cards = runOf(lessonOf(card("e1"), choose("e2")))
        assertFalse(cards.state.value.hasStarted)
        cards.next()
        assertTrue(cards.state.value.hasStarted)

        val wrong = runOf(lessonOf(choose("e1")))
        assertFalse(wrong.state.value.hasStarted)
        wrong.answer(listOf("b"))
        assertTrue(wrong.state.value.hasStarted)
    }

    @Test
    fun log_hasResults_butNoAnswers() {
        val logger = RecordingAppLogger()
        val run = runOf(lessonOf(listen("e1"), choose("e2"), trueFalse("e3", answer = true)), logger = logger)

        run.skipForMissingFile()
        run.answer(listOf("b"))
        run.retry()
        run.answerAndNext("c")
        run.answer(listOf("true"))

        assertEquals(
            listOf(
                "Question e1 dropped: asset_unavailable",
                "Question e2, try 1: WRONG_FIRST",
                "Question e2, try 2: WRONG_FINAL",
                "Question e3, try 1: CORRECT",
                "Lesson hsk1-u02-l03 settled: 1 of 2, passed=false",
            ),
            logger.entries.map { it.message },
        )
    }
}
```

`LessonScoreTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LessonScoreTest {
    @Test
    fun exactlyTheThreshold_passes() {
        for (fifths in 1..40) {
            val score = lessonScore(correct = 4 * fifths, counted = 5 * fifths, passScore = 80.0)
            assertEquals(LessonScore(80.0, passed = true), score)
        }
    }

    @Test
    fun justBelow_failsAndIsNotShownAsThreshold() {
        val score = lessonScore(correct = 799, counted = 1000, passScore = 80.0)

        assertEquals(79.9, checkNotNull(score.percent), 1e-9)
        assertFalse(score.passed)
        assertEquals(79, shownPercent(79.9))
    }

    @Test
    fun shownPercent_isRoundedDown() {
        assertEquals(92, shownPercent(checkNotNull(lessonScore(12, 13, 80.0).percent)))
        for (counted in 1..200) {
            for (correct in 0..counted) {
                val score = lessonScore(correct, counted, passScore = 80.0)
                val shown = shownPercent(checkNotNull(score.percent))
                assertEquals("$correct of $counted", correct * 100 / counted, shown)
                assertEquals("$correct of $counted", score.passed, shown >= 80)
            }
        }
    }

    @Test
    fun threshold_isTheOneOfTheLesson() {
        assertTrue(lessonScore(1, 2, passScore = 50.0).passed)
        assertFalse(lessonScore(1, 2, passScore = 50.5).passed)
    }

    @Test
    fun nothingCounted_passesWithoutScore() {
        assertEquals(LessonScore(percent = null, passed = true), lessonScore(0, 0, passScore = 80.0))
    }
}
```

`NoScoreTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.OmitReason.INVALID_CONTENT
import com.vglstudio.tuthanh.core.api.OmitReason.UNSUPPORTED_TYPE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The table of spec lesson, KB-11. */
class NoScoreTest {
    @Test
    fun missingFile_comesFirst() {
        val lesson = lessonOf(
            listen("e1"),
            skipped = listOf(skipped("e2", UNSUPPORTED_TYPE), skipped("e3", INVALID_CONTENT)),
        )
        val run = runOf(lesson)
        assertNull(lesson.noScoreAtOpening())

        run.skipForMissingFile()

        assertNoScore(NoScoreReason.MISSING_FILES, run)
    }

    @Test
    fun unknownType_comesBeforeBrokenContent() {
        val skipped = listOf(skipped("e2", INVALID_CONTENT), skipped("e3", UNSUPPORTED_TYPE))

        assertNoScore(NoScoreReason.UPDATE_NEEDED, runOf(lessonOf(skipped = skipped)))
    }

    @Test
    fun onlyBrokenContent_orNothingAtAll() {
        val broken = listOf(skipped("e2", INVALID_CONTENT))

        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lessonOf(skipped = broken)))
        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lessonOf()))
    }

    @Test
    fun knownAtOpening_showsAtOnce_evenWithCardsLeft() {
        val lesson = lessonOf(card("e1"), skipped = listOf(skipped("e2", UNSUPPORTED_TYPE)))

        assertEquals(NoScoreReason.UPDATE_NEEDED, lesson.noScoreAtOpening())
        assertNoScore(NoScoreReason.UPDATE_NEEDED, runOf(lesson))
    }

    @Test
    fun droppedLater_showsAtTheEnd() {
        val run = runOf(lessonOf(listen("e1"), card("e2")))

        run.skipForMissingFile()
        assertEquals("the card comes first", "e2", run.askedId)
        run.next()

        assertNoScore(NoScoreReason.MISSING_FILES, run)
    }

    @Test
    fun questionWithoutId_stillCounts() {
        val lesson = lessonOf(card("e1"), skipped = listOf(skipped(id = null, reason = INVALID_CONTENT)))

        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lesson))
    }

    @Test
    fun droppedCard_doesNotChangeTheReason() {
        val skipped = listOf(
            skipped("e1", UNSUPPORTED_TYPE, scored = false),
            skipped("e2", INVALID_CONTENT),
        )

        assertNoScore(NoScoreReason.BROKEN_CONTENT, runOf(lessonOf(skipped = skipped)))
    }

    @Test
    fun noScoredQuestionEver_looksAtWhatIsLeft() {
        val dropped = listOf(skipped("e2", UNSUPPORTED_TYPE, scored = false))

        assertNoScore(NoScoreReason.UPDATE_NEEDED, runOf(lessonOf(skipped = dropped)))
        val withCard = lessonOf(card("e1"), skipped = dropped)
        assertNull(withCard.noScoreAtOpening())
        assertEquals("e1", runOf(withCard).askedId)
    }

    private fun assertNoScore(reason: NoScoreReason, run: LessonRun) {
        assertEquals(LessonStage.NoScore(reason), run.state.value.stage)
        assertNull("nothing to send", run.settled)
    }
}
```

`LessonSubmissionTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.AttemptOutcome
import com.vglstudio.tuthanh.core.api.AttemptOutcome.CORRECT
import com.vglstudio.tuthanh.core.api.AttemptOutcome.WRONG
import com.vglstudio.tuthanh.core.api.AttemptResult
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OmittedExercise
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.Instant
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test

class LessonSubmissionTest {
    /**
     * The sample of the contract, section 5, without `e13`: no speaking question exists in the app before slice 7.
     * `e12` is a listening question here, for the same reason; only its dropped file matters.
     */
    @Test
    fun contractSample_isBuilt() {
        val ids = listOf(SESSION, E06_FIRST, E06_SECOND, E09, E15, E16, E17).iterator()
        val clock = SettableClock()
        val lesson = lessonOf(
            card("e01"),
            card("e03"),
            choose("e06"),
            trueFalse("e09", answer = false),
            listen("e12"),
            choose("e15"),
            choose("e16"),
            trueFalse("e17", answer = true),
        )
        val run = runOf(lesson, clock, newId = ids::next)

        fun answerAt(time: String, durationMs: Long, answer: String, open: () -> Unit) {
            val answeredAt = Instant.parse(time)
            clock.now = answeredAt.minusMillis(durationMs)
            open()
            clock.now = answeredAt
            run.answer(listOf(answer))
        }
        run.next()
        answerAt("2027-01-01T08:15:30Z", 4200, "b") { run.next() }
        answerAt("2027-01-01T08:15:41Z", 3100, "a") { run.retry() }
        answerAt("2027-01-01T08:16:20Z", 9800, "false") { run.next() }
        run.next()
        answerAt("2027-01-01T08:16:48Z", 5100, "a") { run.skipForMissingFile() }
        answerAt("2027-01-01T08:17:05Z", 3900, "a") { run.next() }
        answerAt("2027-01-01T08:17:24Z", 6400, "true") { run.next() }

        val expected = LessonSubmission(
            sessionId = SESSION,
            lessonId = "hsk1-u02-l03",
            lessonVersion = 3,
            exerciseCount = 5,
            results = listOf(
                result(E06_FIRST, "e06", 1, WRONG, "b", 4200, "2027-01-01T08:15:30Z"),
                result(E06_SECOND, "e06", 2, CORRECT, "a", 3100, "2027-01-01T08:15:41Z"),
                result(E09, "e09", 1, CORRECT, "false", 9800, "2027-01-01T08:16:20Z"),
                result(E15, "e15", 1, CORRECT, "a", 5100, "2027-01-01T08:16:48Z"),
                result(E16, "e16", 1, CORRECT, "a", 3900, "2027-01-01T08:17:05Z"),
                result(E17, "e17", 1, CORRECT, "true", 6400, "2027-01-01T08:17:24Z"),
            ),
            omitted = listOf(OmittedExercise("e12", OmitReason.ASSET_UNAVAILABLE)),
        )
        assertEquals(SettledLesson(expected, LessonScore(80.0, passed = true)), run.settled)
    }

    @Test
    fun omitted_hasEveryReason_butNoQuestionWithoutId() {
        val run = runOf(
            lessonOf(
                choose("e1"),
                listen("e2"),
                skipped = listOf(
                    skipped("e3", OmitReason.UNSUPPORTED_TYPE, scored = false),
                    skipped("e4", OmitReason.INVALID_CONTENT),
                    skipped(id = null, reason = OmitReason.INVALID_CONTENT),
                ),
            ),
        )

        run.answerAndNext("a")
        run.skipForMissingFile()

        assertEquals(
            listOf(
                OmittedExercise("e3", OmitReason.UNSUPPORTED_TYPE),
                OmittedExercise("e4", OmitReason.INVALID_CONTENT),
                OmittedExercise("e2", OmitReason.ASSET_UNAVAILABLE),
            ),
            run.settled?.submission?.omitted,
        )
    }

    @Test
    fun sendingAgain_usesTheSameSubmission() {
        val run = runOf(lessonOf(choose("e1"), card("e2"), card("e3")))

        run.answer(listOf("a"))
        val first = checkNotNull(run.settled).submission
        run.next()
        run.next()
        run.next()

        assertSame(first, run.settled?.submission)
    }

    @Test
    fun learningAgain_hasNewIds() {
        val lesson = lessonOf(choose("e1"), choose("e2"))
        val ids = List(2) {
            val run = LessonRun(lesson, RecordingAppLogger())
            run.answerAndNext("a")
            run.answer(listOf("a"))
            val submission = checkNotNull(run.settled).submission
            listOf(submission.sessionId) + submission.results.map { it.attemptId }
        }

        assertEquals("every id is new", 6, ids.flatten().distinct().size)
        ids.flatten().forEach { assertEquals(it, UUID.fromString(it).toString()) }
        assertNotEquals(ids[0].first(), ids[1].first())
    }

    @Test
    fun clockSetBack_durationIsNotNegative() {
        val clock = SettableClock()
        val run = runOf(lessonOf(choose("e1")), clock)

        clock.advance(-60_000)
        run.answer(listOf("a"))

        assertEquals(0L, run.settled?.submission?.results?.single()?.durationMs)
    }

    private fun result(
        attemptId: String,
        exerciseId: String,
        tryNumber: Int,
        outcome: AttemptOutcome,
        answer: String,
        durationMs: Long,
        answeredAt: String,
    ) = AttemptResult(
        attemptId,
        exerciseId,
        tryNumber,
        outcome,
        listOf(answer),
        durationMs,
        Instant.parse(answeredAt),
    )

    private companion object {
        const val SESSION = "5b0b7c0e-31c5-4f0b-8f0e-6a2f6f1f8a20"
        const val E06_FIRST = "7f7c1f3a-0b7a-4a0c-8a2e-2f1d7c9b1e44"
        const val E06_SECOND = "b1d2c3e4-5f60-4a7b-8c9d-0e1f2a3b4c5d"
        const val E09 = "c2e3d4f5-6071-4b8c-9dae-1f203b4c5d6e"
        const val E15 = "d3f4e5a6-7182-4c9d-8ebf-203a4c5d6e7f"
        const val E16 = "e4a5f6b7-8293-4dae-9fc0-314b5d6e7f80"
        const val E17 = "f5b6a7c8-93a4-4ebf-a0d1-425c6e7f8091"
    }
}
```

`LessonFilesTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.job
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every wait is in virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class LessonFilesTest {
    private val assets = FakeAssets()

    @Test
    fun preload_returnsAsSoonAsAllFilesAreHere() = runTest {
        assets.delays[audioOf("e1")] = 3.seconds
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))

        files.preload()

        assertEquals(3_000, currentTime)
        assertEquals(FileState.Ready(File(audioOf("e1").value)), files.state.value.of(audioOf("e1")))
        assertFalse(files.state.value.isBlocked(listen("e1")))
    }

    @Test
    fun preload_stopsWaitingAfterTenSeconds_butNotTheDownload() = runTest {
        assets.delays[audioOf("e1")] = 12.seconds
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))

        files.preload()

        assertEquals(10_000, currentTime)
        assertEquals(FileState.Loading, files.state.value.of(audioOf("e1")))
        assertTrue(files.state.value.isBlocked(listen("e1")))
        assertFalse("its file is here", files.state.value.isBlocked(listen("e2")))

        files.enter(listen("e1"))
        advanceTimeBy(2.seconds)
        runCurrent()
        assertFalse(files.state.value.isBlocked(listen("e1")))
        assertEquals("one download", 1, assets.asked.count { it == audioOf("e1") })
    }

    @Test
    fun preload_failedFiles_doNotHoldTheLesson() = runTest {
        assets.missing[audioOf("e1")] = AssetFailureReason.NOT_FOUND
        val files = filesOf(lessonOf(listen("e1")))

        files.preload()

        assertEquals(0, currentTime)
        assertEquals(FileState.Missing(AssetFailureReason.NOT_FOUND), files.state.value.of(audioOf("e1")))
    }

    @Test
    fun preload_asksForEveryFileOnce() = runTest {
        val sentence = card("e2").copy(blocks = listOf(IntroBlock.SentenceCard(emptyList(), "", audioOf("s1"))))
        val hanzi = choose("e3", MeaningPrompt.Hanzi("书", audioOf("h1")))
        val files = filesOf(
            lessonOf(card("e1"), sentence, hanzi, choose("e4"), listen("e5"), trueFalse("e6", true).withDialogue("d1")),
        )

        files.preload()

        // The word is on the card and, through its id, in the question that shows its meaning.
        val image = AssetPath("images/v1/e1.webp")
        assertEquals(listOf(wordBook.audio, image) + listOf("s1", "h1", "e5", "d1").map(::audioOf), assets.asked)
    }

    @Test
    fun enter_loadsWhatFailedBefore() = runTest {
        assets.missing[audioOf("e1")] = AssetFailureReason.OTHER
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))
        files.preload()
        assets.missing.clear()

        files.enter(listen("e1"))
        assertEquals(FileState.Loading, files.state.value.of(audioOf("e1")))
        runCurrent()
        files.enter(listen("e2"))
        runCurrent()

        assertFalse(files.state.value.isBlocked(listen("e1")))
        assertEquals("a file that is here is not asked for again", 3, assets.asked.size)
    }

    @Test
    fun skip_onlyAfterOneFailedRetry() = runTest {
        val question = listen("e1")
        assets.missing[audioOf("e1")] = AssetFailureReason.OTHER
        assets.delays[audioOf("e1")] = 1.seconds
        val files = filesOf(lessonOf(question))

        files.preload()
        files.enter(question)
        files.retry(question)
        advanceTimeBy(1.seconds)
        runCurrent()
        assertFalse("nothing was missing when retry was called", files.state.value.canSkip(question))

        files.retry(question)
        assertFalse("still trying", files.state.value.canSkip(question))
        advanceTimeBy(1.seconds)
        runCurrent()
        assertTrue(files.state.value.canSkip(question))

        assets.missing.clear()
        files.retry(question)
        advanceTimeBy(1.seconds)
        runCurrent()
        assertFalse("the file came", files.state.value.canSkip(question))
        assertFalse(files.state.value.isBlocked(question))
    }

    @Test
    fun retryOnOneQuestion_doesNotAllowSkippingAnother() = runTest {
        val first = listen("e1")
        val second = first.copy(id = "e2")
        assets.missing[audioOf("e1")] = AssetFailureReason.OTHER
        val files = filesOf(lessonOf(first, second))
        files.preload()
        files.retry(first)
        runCurrent()

        files.enter(second)
        runCurrent()

        assertTrue(files.state.value.canSkip(first))
        assertFalse(files.state.value.canSkip(second))
    }

    @Test
    fun fileNotNeededToAnswer_doesNotBlock() = runTest {
        val readable = listOf(
            card("e1"),
            choose("e2"),
            choose("e3", MeaningPrompt.Hanzi("书", audioOf("h1"))),
            trueFalse("e4", answer = true).withDialogue("d1", DialogueLine("A", emptyList(), null)),
        )
        val onlyHeard = trueFalse("e5", answer = true).withDialogue("d2")
        val files = filesOf(lessonOf(*readable.toTypedArray(), onlyHeard))
        assets.missing += (listOf("w_shu", "h1", "d1", "d2").map(::audioOf) + AssetPath("images/v1/e1.webp"))
            .associateWith { AssetFailureReason.NOT_FOUND }
        files.preload()

        for (question in readable) {
            files.retry(question)
            runCurrent()
            assertFalse(question.id, files.state.value.isBlocked(question))
            assertFalse(question.id, files.state.value.canSkip(question))
        }
        assertTrue(files.state.value.isBlocked(onlyHeard))
    }

    @Test
    fun lostConnection_isToldApart() = runTest {
        assets.missing[audioOf("e1")] = AssetFailureReason.NETWORK
        assets.missing[audioOf("e2")] = AssetFailureReason.NOT_FOUND
        val files = filesOf(lessonOf(listen("e1"), listen("e2")))

        files.preload()

        assertEquals(FileState.Missing(AssetFailureReason.NETWORK), files.state.value.of(audioOf("e1")))
        assertEquals(FileState.Missing(AssetFailureReason.NOT_FOUND), files.state.value.of(audioOf("e2")))
    }

    @Test
    fun cancelledScope_stopsDownloads() = runTest {
        assets.delays[audioOf("e1")] = 5.seconds
        val files = filesOf(lessonOf(listen("e1")))
        files.enter(listen("e1"))
        runCurrent()

        backgroundScope.coroutineContext.job.cancelChildren()
        advanceTimeBy(6.seconds)

        assertEquals(1, assets.asked.size)
        assertEquals(0, assets.finished)
    }

    @Test
    fun reload_allBack() = runTest {
        val (run, files) = lessonWithoutFiles()
        val askedBefore = assets.asked.size
        assets.missing.clear()

        run.reopen(files.reload(run.questionsMissingFiles()))

        assertEquals(listOf(audioOf("e2"), audioOf("e3")), assets.asked.drop(askedBefore))
        assertEquals("the card is not shown again", "e2", run.askedId)
        assertEquals(LessonProgress(2, 3), run.state.value.progress)
        run.answerAndNext("a")
        run.answerAndNext("a")
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(OTHER_DROPPED, run.settled?.submission?.omitted?.map { it.exerciseId })
        assertEquals("id-1", run.settled?.submission?.sessionId)
    }

    @Test
    fun reload_someBack() = runTest {
        val (run, files) = lessonWithoutFiles()
        assets.missing -= audioOf("e3")

        run.reopen(files.reload(run.questionsMissingFiles()))

        assertEquals("e3", run.askedId)
        assertEquals(LessonProgress(2, 2), run.state.value.progress)
        run.answerAndNext("a")
        assertEquals(LessonStage.Finished, run.state.value.stage)
        assertEquals(OTHER_DROPPED + "e2", run.settled?.submission?.omitted?.map { it.exerciseId })
    }

    @Test
    fun reload_nothingBack_staysThere() = runTest {
        val (run, files) = lessonWithoutFiles()
        val before = run.state.value

        run.reopen(files.reload(run.questionsMissingFiles()))

        assertEquals(before, run.state.value)
        assertEquals(LessonStage.NoScore(NoScoreReason.MISSING_FILES), run.state.value.stage)
        assertEquals(listOf("e2", "e3"), run.questionsMissingFiles().map { it.id })
        assertNull(run.settled)
    }

    /** At the end of a lesson where both listening questions were skipped. */
    private fun TestScope.lessonWithoutFiles(): Pair<LessonRun, LessonFiles> {
        val lesson = lessonOf(
            card("e1"),
            listen("e2"),
            listen("e3"),
            skipped = OTHER_DROPPED.map { skipped(it, OmitReason.UNSUPPORTED_TYPE) },
        )
        assets.missing[audioOf("e2")] = AssetFailureReason.OTHER
        assets.missing[audioOf("e3")] = AssetFailureReason.OTHER
        val files = filesOf(lesson)
        val run = runOf(lesson)
        files.enter(card("e1"))
        run.next()
        for (question in listOf(listen("e2"), listen("e3"))) {
            files.enter(question)
            runCurrent()
            files.retry(question)
            runCurrent()
            assertTrue(files.state.value.canSkip(question))
            run.skipForMissingFile()
        }
        return run to files
    }

    private fun TestScope.filesOf(lesson: Lesson) = LessonFiles(lesson, assets, RecordingAppLogger(), backgroundScope)

    private fun TrueFalseExercise.withDialogue(audio: String, vararg lines: DialogueLine) =
        copy(context = TrueFalseContext(audioOf(audio), lines.toList()))

    private class FakeAssets : RemoteAssets {
        val delays = mutableMapOf<AssetPath, Duration>()
        val missing = mutableMapOf<AssetPath, AssetFailureReason>()
        val asked = mutableListOf<AssetPath>()
        var finished = 0

        override suspend fun load(path: AssetPath): AssetResult {
            asked += path
            delay(delays[path] ?: Duration.ZERO)
            finished++
            return missing[path]?.let { AssetResult.Unavailable(it) } ?: AssetResult.Ready(File(path.value))
        }
    }

    private companion object {
        val OTHER_DROPPED = listOf("e9")
    }
}
```

**Đột biến đối chứng.** Sau commit code (chưa commit mà trả lại bằng `git checkout` thì file quay về khung của bước 1), đổi từng chỗ bằng công cụ sửa tệp, chạy `git diff --stat -- <tệp>`, rồi `./gradlew :core:exercise:testDebugUnitTest`, thấy đỏ, trả lại bằng `git checkout -- <tệp>`.

| Số | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| 1 | `LessonScore.kt` | `percent >= passScore` | `percent > passScore` | `exactlyTheThreshold_passes` và ba test khác |
| 2 | `LessonScore.kt` | `correct * 100.0 / counted` | `correct / counted.toDouble() * 100` | `shownPercent_isRoundedDown` |
| 3 | `LessonScore.kt` | `floor(percent).toInt()` | `Math.round(percent).toInt()` | `justBelow_failsAndIsNotShownAsThreshold`, `shownPercent_isRoundedDown` |
| 4 | `ExerciseRules.kt` | `random.nextInt(last)` | `random.nextInt(last + 1)` | `retry_movesEveryOption_forEverySeed` |
| 5 | `ExerciseRules.kt` | `optionIds.size > 2` | `optionIds.size > 1` | `twoOptions_wrongIsFinal` |
| 6 | `ExerciseRules.kt` | `context?.takeIf { it.lines.isEmpty() }?.audio` | `context?.audio` | `fileNotNeededToAnswer_doesNotBlock` |
| 7 | `NoScoreRule.kt` | `scored.ifEmpty { dropped }.map` | `dropped.map` | `droppedCard_doesNotChangeTheReason` |
| 8 | `NoScoreRule.kt` | Dòng `ASSET_UNAVAILABLE` đứng trên dòng `UNSUPPORTED_TYPE` | Đổi chỗ hai dòng | `missingFile_comesFirst`, `reload_nothingBack_staysThere` |
| 9 | `LessonRun.kt` | `lesson.noScoreAtOpening()?.let(::noScore) ?: nextStage()` | `nextStage()` | `knownAtOpening_showsAtOnce_evenWithCardsLeft`, `questionWithoutId_stillCounts` |
| 10 | `LessonRun.kt` | `results.filter { it.tryNumber == 1 }` | `results.toList()` | `score_isFromFirstTries`, `contractSample_isBuilt`, `log_hasResults_butNoAnswers` |
| 11 | `LessonRun.kt` | `if (asking.feedback != null \|\| exercise` | `if (exercise` | `callsThatDoNotFit_doNothing` |
| 12 | `LessonRun.kt` | `.toMillis().coerceAtLeast(0)` | `.toMillis()` | `clockSetBack_durationIsNotNegative` |
| 13 | `LessonRun.kt` | Dòng `askedAt = clock.instant()` trong `retry()` | Xóa | `contractSample_isBuilt` |
| 14 | `LessonRun.kt` | `if (asking.tryNumber == 1) {` | `if (asking.tryNumber >= 1) {` | `skippedDuringSecondTry_staysWrong_notOmitted` |
| 15 | `LessonRun.kt` | Dòng `settleWhenScoreIsFinal()` trong `skipForMissingFile()` | Xóa | `lastScoredQuestionDropped_settlesWithTheOthers` |
| 16 | `LessonRun.kt` | `missingFiles.intersect(exerciseIds)` | `missingFiles.toSet()` | `reload_someBack`, `reload_nothingBack_staysThere` |
| 17 | `LessonRun.kt` | Dòng `if (settled != null) return` | Xóa | `sendingAgain_usesTheSameSubmission` |
| 18 | `LessonFiles.kt` | `10.seconds` | `15.seconds` | `preload_stopsWaitingAfterTenSeconds_butNotTheDownload` |
| 19 | `LessonFiles.kt` | Dòng `downloads[path]?.takeIf { it.isActive }?.let { return it }` | Xóa | `preload_stopsWaitingAfterTenSeconds_butNotTheDownload` |
| 20 | `LessonFiles.kt` | Dòng `if (missing.isEmpty()) return` | Xóa | `skip_onlyAfterOneFailedRetry` |
| 21 | `LessonRun.kt` | `?.takeIf { it.feedback == null } ?: return` | ` ?: return` | `callsThatDoNotFit_doNothing` |
| 22 | `LessonRun.kt` | Dòng `if (exercise.requiredFiles.isEmpty()) return` | Xóa | `callsThatDoNotFit_doNothing` |
| 23 | `LessonFiles.kt` | Dòng `if (state.value.of(path) is FileState.Ready) return null` | Xóa | `enter_loadsWhatFailedBefore` |
| 24 | `LessonRun.kt` | `asking(exerciseId)?.exercise` trong `next()` | `asking()?.exercise` | `secondTapOnNext_keepsTheNextCard` |
| 25 | `LessonRun.kt` | `asking(exerciseId)?.takeIf` trong `skipForMissingFile()` | `asking()?.takeIf` | `secondTapOnSkip_keepsTheNextQuestion` |
| 26 | `LessonRun.kt` | `val asking = asking(exerciseId) ?: return` trong `answer()` | `val asking = asking() ?: return` | `lateAnswer_isNotGivenToTheNextQuestion` |

**Ngoại lệ viết test trước:** Không có.

### 4.1. Chạy thử

Tiêu chí E là 1 nên không bắt buộc; vẫn chạy thử để chắc code trong plan biên dịch và qua test. Chạy ngày 2027-01-02 trên máy dev (macOS), ở bản sao đã có code của T-001, T-003 và T-004, chưa merge. Mười hai khối Kotlin của plan đã so bằng máy, khớp từng chữ với bản đã chạy.

| Việc | Lệnh | Kết quả |
| --- | --- | --- |
| Khung của bước 1 và test | `./gradlew :core:exercise:testDebugUnitTest --continue` | 49 test, cả 49 đỏ vì khung không làm gì |
| Code đủ | `./gradlew :core:exercise:testDebugUnitTest` | 49 test, 0 lỗi |
| 26 đột biến ở mục 4 | Như trên | Mỗi đột biến đỏ đúng test ở cột cuối |
| Định dạng | `./gradlew :core:exercise:ktlintCheck` | Qua |
| Kiểm tra toàn bộ | `scripts/check.sh` | Qua, 2665 test, 0 lỗi |

Bảng trên là lượt chạy sau khi sửa theo rà soát độc lập (so mã câu, log kết quả), chạy lại hết từ khung tới cả 26 đột biến. Đột biến 24, 25, 26 bỏ phép so mã ở từng hàm, tức là cách làm trước khi sửa, nên cũng cho thấy ba test chạm hai lần đỏ trên code cũ.

`scripts/check.sh` lần đầu dừng ở `:app:mergeLibDexStagingDebug`, vì bản chạy thử chép từ bản khác kèm thư mục `build/` còn đường dẫn cũ. Chạy `./gradlew clean` rồi chạy lại thì qua, không sửa code.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 7, module core dùng chung. Mức Cao, không tính tổng. Không chạm điểm 4: plan chỉ dựng dữ liệu gửi, việc gửi là của T-015.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Một module, toàn bộ giao diện công khai mới |
| B. Độ rõ của yêu cầu | 1 | Spec và hợp đồng rõ; vài ca biên AI tự chốt ở mục 3.1 và hỏi lại ở mục 8 |
| C. Khả năng kiểm chứng tự động | 0 | Mọi luật có unit test, đồng hồ và ngẫu nhiên tiêm được |
| D. Ảnh hưởng chéo | 2 | T-012, T-015, T-016, T-021 dựng trên các chữ ký này |
| E. Độ mới của kỹ thuật | 1 | Lớp giữ trạng thái và phát `StateFlow` như ViewModel đang có |
| **Tổng** | 6 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- **File dùng chung bị chạm:** không có; mọi file là file mới trong gói `run` của `:core:exercise`.
- **Test quét mã nguồn có sẵn:** không test nào quét `core/exercise/`.
- **Task có thể chạy song song:** T-002, T-004, T-005, T-006, T-007, T-008, T-018 không sửa file nào ở mục 3.2. T-012 cùng module, chạy sau vì dùng `LessonStage`.
- **Không dùng `FakeServer` của T-004 trong test:** dùng nó phải thêm hai phụ thuộc test vào `build.gradle.kts` và bắt ticket chờ T-004. T-015 gửi kết quả thật qua `FakeServer` nên kiểm phần khớp điểm giữa app và máy chủ ở đó.
- **Đề xuất thứ tự chạy:** sau T-003, trước T-012, T-015, T-021.

## 7. Điều kiện dừng riêng

- Chữ ký của `:core:api` sau khi T-003 merge khác tới mức phải đổi luật ở mục 3.1: dừng. Chỉ đổi tên hay thứ tự tham số thì sửa theo.
- Mẫu hay luật tính điểm ở mục 5 của hợp đồng đã đổi so với test: dừng.
- Phải sửa `:core:api`, `:core:assets` hay thêm phụ thuộc cho `:core:exercise` mới làm được: dừng.

## 8. Câu hỏi cho người duyệt

Cả bốn câu đã trả lời: AI theo ADR-1008, 2027-01-02, sau rà soát độc lập. Spec đã sửa theo câu 1, 2 và 4.

1. Khi mọi câu tính điểm bị bỏ, chọn màn theo lý do của riêng các câu tính điểm, hay của mọi câu bị bỏ? Đề xuất: chỉ câu tính điểm; bài vốn không có câu tính điểm thì mới xét câu còn lại. Nếu xét mọi câu, "Tải lại bài" có thể hiện vì một câu mà tải về cũng không cho ra điểm. **Trả lời: theo đề xuất** (spec, KB-11).
2. Câu thiếu file ở lần làm lại thì sao? Đề xuất: cho đi tiếp, giữ kết quả sai của lần đầu, vì điểm theo lần đầu (KB-4) và thiếu file không xóa được một lần đã sai. **Trả lời: theo đề xuất** (spec, KB-1).
3. Câu nào bị chặn khi thiếu tiếng? Đề xuất: chỉ câu nghe, và câu đúng sai có tiếng mà không có lời thoại. Thẻ và câu có chữ trên màn thì vẫn học được, chỉ có nút thử lại. **Trả lời: theo đề xuất**, khớp KB-1, không sửa spec.
4. Người học đã xem một thẻ rồi bấm thoát thì app có hỏi không? Đề xuất: có, vì thẻ được đếm trên thanh tiến độ. Chưa trả lời câu nào và chưa qua thẻ nào thì ra ngay. **Trả lời: theo đề xuất** (spec, KB-5; ticket T-015).

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-03.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-03, phiên bản plan 1

- **Kết quả:** đã merge (af86e3d)
- **Nhánh, PR:** `claude/T-011-luot-hoc`, PR #20
- **Đã làm:** `LessonRun`, `LessonFiles` và các luật của lượt học; 12 file mới, đúng mục 3.2, trùng từng chữ với khối code của plan
- **Test viết trước:** 49 test ở 1f0f52d, 49 đỏ đúng lý do. Code ở cf1946f không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 3 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2872 test, 113 ảnh không đổi, `:app:assembleStagingRelease` qua; 26/26 đột biến đỏ đúng test ở mục 4
- **Lệch so với plan:** Không có
- **Việc còn lại:** T-015, T-021 không làm việc một lần (ghi sự kiện, tự bỏ câu) dựa vào lúc `canSkip` chuyển sang `true`, vì `retry()` đổi cờ trước khi file sang đang tải; chỉ gọi `enter()`, `retry()` theo thao tác và lúc đổi câu, không gọi trong lúc thu `state`
- **Cần người xem:** Không có
