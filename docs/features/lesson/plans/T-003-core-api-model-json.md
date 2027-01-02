---
ticket: T-003
title: Module core:api, model, interface và đọc JSON
status: approved
version: 1
risk_score:
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-003: `:CORE:API`: MODEL, INTERFACE, ĐỌC JSON

## 1. Tóm tắt

Viết phần app nhìn thấy của backend: hai interface repository, model và lớp `ContractReader` đổi chữ JSON của hợp đồng thành model. Từng câu được giữ ở dạng `JsonElement` rồi giải mã riêng, nên câu lạ hay hỏng chỉ mất chính nó. Production và staging đều có Hilt module trả lỗi "chưa có máy chủ"; T-004 thay phần của staging bằng bản giả. Kiểm bằng unit test trên mẫu JSON chép nguyên từ hợp đồng. Toàn bộ code của plan đã chạy thử (mục 4.1).

Plan viết theo nhánh chính sau khi T-001 merge.

## 2. Hiểu yêu cầu

Ticket chưa trọn kịch bản nào (`scenarios: []`). Nó chuẩn bị phần dữ liệu cho `lesson` KB-11. Tiêu chí lấy từ phạm vi và Định nghĩa hoàn thành của ticket:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| TC-1 | Mẫu JSON của hợp đồng cho lộ trình, bài học và kết quả đọc được | Kết quả là câu trả lời của máy chủ (mục 5). Hợp đồng chưa có mẫu JSON cho lộ trình, chỉ có bảng ở mục 8.1: plan viết mẫu và thêm vào hợp đồng |
| TC-2 | Dạng lạ, câu hỏng, đường dẫn sai: chỉ câu đó bị bỏ, kèm lý do và log. Trường lạ thì bỏ qua | `Lesson.skipped` giữ mã câu, dạng, lý do, và câu có tính điểm không (T-011 cần để chọn màn của KB-11) |
| TC-3 | Từ chỉ để tra nghĩa mà đường dẫn sai: từ mất file, câu vẫn còn | Từ vẫn có trong `words`, `audio` là `null` |
| TC-4 | `lessonResult` là `null`; `score` là `null` với `passed` đúng và sai | Ba trường hợp phân biệt được trên model. Thiếu hẳn khóa `score` không được hiểu là `null` |
| TC-5 | Đủ trạng thái `recorded`, `duplicate`, `rejected` | Trạng thái lạ coi như không có trạng thái: kết quả ở lại hàng chờ (ADR-1001, mục 8) |
| TC-6 | Hàm lấy bài nhận danh sách dạng app hiểu | Dạng ngoài danh sách là `unsupported_type`, kể cả khi `:core:api` đọc được nó |
| TC-7 | Production trả lỗi "chưa có máy chủ"; cả hai biến thể build được | Hilt module ở `app/src/production`, và một module tạm ở `app/src/staging` (mục 3.1, bước 5) |

Thiết kế tham chiếu: không có thiết kế riêng. Không ảnh chuẩn nào đổi.

ADR liên quan: ADR-1001 (mục 2, 3, 6, 7, 8), ADR-0001, ADR-0015, ADR-0019, ADR-0024, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Mọi file của `:core:api` nằm ở gói `com.vglstudio.tuthanh.core.api`, thư mục `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/`. Không đổi `core/api/build.gradle.kts`: T-001 đã khai `:core:assets`, `:core:logging` và `kotlinx-serialization-json`. Model lộ `AssetPath`, và mọi nơi dùng trường đó (`:core:api-fake`, `:core:exercise`, các feature) đã phụ thuộc `:core:assets`.

**Bước 1 (commit test).** Các file test và mẫu JSON ở mục 4, cùng phần khung để test biên dịch được: toàn bộ bước 2 và 3, và `ContractReader` có ba hàm đều trả `ApiResult.Failure(ApiError.InvalidResponse)`, hai lớp `NoServer...` cũng tạm trả `InvalidResponse`. Chưa tạo hai Hilt module.

**Bước 2. Model công khai.** Không có chú thích của thư viện JSON nào trên model.

`ApiResult.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

/** Outcome of a call to the server. Repositories never throw for a failed call, only for cancellation. */
sealed interface ApiResult<out T> {
    data class Success<out T>(val value: T) : ApiResult<T>

    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

sealed interface ApiError {
    /** No connection or a timeout. The repository has already told `NetworkFailureReporter` (ADR-1001, section 7). */
    data object Network : ApiError

    /** The server answered with an error. [code] is the error code of the contract, null when there is none. */
    data class Server(val code: String? = null) : ApiError

    /** The server answered, but the answer as a whole cannot be read. */
    data object InvalidResponse : ApiError

    /** This build has no server yet. */
    data object NoServer : ApiError
}
```

`LearningPath.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

data class LearningPath(
    val streakDays: Int,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
    val lastStudiedCourseId: String,
    val courses: List<Course>,
)

/** [currentUnitId] and [currentLessonId] are null as described in the contract, section 8.1. */
data class Course(
    val id: String,
    val title: String,
    val hskLevel: Int,
    val currentUnitId: String?,
    val currentLessonId: String?,
    val units: List<PathUnit>,
)

data class PathUnit(val id: String, val title: String, val state: UnitState, val lessons: List<PathLesson>)

/**
 * [bestScore] is the exact score, not rounded; null when there is no score yet. [mainTones] has the tone, 1 to 5, of
 * each syllable of [mainHanzi]; empty when the server sent none that can be used, and then no tone is drawn.
 */
data class PathLesson(
    val id: String,
    val title: String,
    val state: LessonState,
    val access: Access,
    val lockReason: LockReason?,
    val bestScore: Double?,
    val passScore: Double,
    val estimatedMinutes: Int,
    val mainHanzi: String,
    val mainPinyin: String,
    val mainTones: List<Int>,
)

enum class UnitState(internal val code: String) {
    LOCKED("locked"),
    CURRENT("current"),
    COMPLETED("completed"),
    SKIPPED("skipped"),
}

enum class LessonState(internal val code: String) {
    LOCKED("locked"),
    AVAILABLE("available"),
    FAILED("failed"),
    PASSED("passed"),
    SKIPPED("skipped"),
}

enum class Access(internal val code: String) {
    FREE("free"),
    PREMIUM("premium"),
}

enum class LockReason(internal val code: String) {
    PREVIOUS_LESSON("previous_lesson"),
    SCORE_TOO_LOW("score_too_low"),
    PREMIUM("premium"),

    /** A reason this app version does not know. The lesson is still locked. */
    OTHER(""),
}
```

`Lesson.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.assets.AssetPath

/**
 * A lesson this app version can show. Questions that could not be read are in [skipped], never in [sections].
 * A lesson may have no question left: the lesson screen picks the message (spec lesson, KB-11).
 */
data class Lesson(
    val id: String,
    val version: Int,
    val title: String,
    val hskLevel: Int,
    val passScore: Double,
    /** New words in the order of the result screen. Every id is in [words]. */
    val newWordIds: List<String>,
    /** Every word of the lesson by id, also those only looked up. */
    val words: Map<String, Word>,
    val sections: List<LessonSection>,
    val skipped: List<SkippedExercise>,
) {
    /** Every question that can be shown, in order. */
    val exercises: List<Exercise> get() = sections.flatMap { it.exercises }
}

data class LessonSection(val id: String, val feedback: SectionFeedback, val exercises: List<Exercise>)

enum class SectionFeedback(internal val code: String) {
    IMMEDIATE("immediate"),
    ON_SUBMIT("on_submit"),
}

/** [audio] is null when the word has no usable file. A question asking about such a word is skipped. */
data class Word(
    val id: String,
    val hanzi: String,
    val syllables: List<Syllable>,
    val meaning: String,
    val sinoVietnamese: SinoVietnamese?,
    val audio: AssetPath?,
    val hskLevel: Int,
)

data class Syllable(
    val hanzi: String,
    val pinyin: String,
    val initialSound: String?,
    val finalSound: String?,
    val tone: Int,
)

data class SinoVietnamese(val reading: String, val note: String?, val sameMeaning: Boolean)

/**
 * A question left out while reading. [id] is null when it cannot be named in a submission: it has no id, or its id
 * is already used by another question. [type] is null when it is not known: then the question is taken as [scored],
 * which tells whether it would have counted for the score.
 */
data class SkippedExercise(val id: String?, val type: String?, val reason: OmitReason, val scored: Boolean)
```

`Exercise.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.assets.AssetPath

/** Values of `type` in the contract, section 3. The caller of [LessonRepository.loadLesson] gives those it can show. */
object ExerciseTypes {
    const val INTRO = "intro"
    const val CHOOSE_MEANING = "choose_meaning"
    const val TRUE_FALSE = "true_false"

    private val unscored = setOf(INTRO, "read_aloud", "speak_hidden", "dialogue")

    /** Cards and speaking questions never count for the score; every other type does, known or not. */
    fun isScored(type: String?): Boolean = type !in unscored
}

sealed interface Exercise {
    val id: String
    val type: String

    /** The words asked about. Each is in [Lesson.words] and has audio. */
    val wordIds: List<String>
    val explanation: String?

    val isScored: Boolean get() = ExerciseTypes.isScored(type)
}

data class IntroExercise(
    override val id: String,
    override val wordIds: List<String>,
    override val explanation: String?,
    val blocks: List<IntroBlock>,
) : Exercise {
    override val type: String get() = ExerciseTypes.INTRO
}

sealed interface IntroBlock {
    data class WordCard(val word: Word, val image: AssetPath?) : IntroBlock

    data class SentenceCard(val tokens: List<SentenceToken>, val meaning: String, val audio: AssetPath) : IntroBlock
}

/** [wordId] is null for punctuation, and for a word that [Lesson.words] does not have. */
data class SentenceToken(val text: String, val wordId: String?)

data class ChooseMeaningExercise(
    override val id: String,
    override val wordIds: List<String>,
    override val explanation: String?,
    val prompt: MeaningPrompt,
    val options: List<MeaningOption>,
    /** Id of the one right option. */
    val answerId: String,
) : Exercise {
    override val type: String get() = ExerciseTypes.CHOOSE_MEANING
}

/** One case per `promptMode`. */
sealed interface MeaningPrompt {
    data class Hanzi(val hanzi: String, val audio: AssetPath) : MeaningPrompt

    /** [hanzi] stays hidden until the question is over. */
    data class Listen(val audio: AssetPath, val hanzi: String) : MeaningPrompt

    /** Options are [OptionLabel.Hanzi]. Audio comes from the asked words, once the question is over. */
    data class Text(val text: String) : MeaningPrompt
}

data class MeaningOption(val id: String, val label: OptionLabel, val whyWrong: String?)

sealed interface OptionLabel {
    data class Meaning(val text: String) : OptionLabel

    data class Hanzi(val hanzi: String, val pinyin: String) : OptionLabel
}

data class TrueFalseExercise(
    override val id: String,
    override val wordIds: List<String>,
    override val explanation: String?,
    val context: TrueFalseContext?,
    val statement: Statement,
    val answer: Boolean,
) : Exercise {
    override val type: String get() = ExerciseTypes.TRUE_FALSE
}

data class TrueFalseContext(val audio: AssetPath?, val lines: List<DialogueLine>)

/** [meaning] stays hidden until the question is over. */
data class DialogueLine(val speaker: String?, val tokens: List<SentenceToken>, val meaning: String?)

sealed interface Statement {
    data class Vietnamese(val text: String) : Statement

    data class Chinese(val tokens: List<SentenceToken>) : Statement
}
```

`Submission.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import java.time.Instant
import java.time.LocalDate

/** One learning session, as sent (contract, section 5). Sending again uses the same ids. */
data class LessonSubmission(
    val sessionId: String,
    val lessonId: String,
    val lessonVersion: Int,
    /** Number of different questions in the results of the whole session, not the number of results. */
    val exerciseCount: Int,
    val results: List<AttemptResult>,
    val omitted: List<OmittedExercise>,
)

data class AttemptResult(
    val attemptId: String,
    val exerciseId: String,
    val tryNumber: Int,
    val outcome: AttemptOutcome,
    val answer: List<String>,
    val durationMs: Long,
    val answeredAt: Instant,
    val hintUsed: Boolean = false,
    val selfOverride: Boolean = false,
)

enum class AttemptOutcome(val code: String) {
    CORRECT("correct"),
    WRONG("wrong"),
    SKIPPED("skipped"),
    SELF_CHECKED("self_checked"),
}

data class OmittedExercise(val exerciseId: String, val reason: OmitReason)

enum class OmitReason(val code: String) {
    UNSUPPORTED_TYPE("unsupported_type"),
    INVALID_CONTENT("invalid_content"),
    ASSET_UNAVAILABLE("asset_unavailable"),
    SCREEN_READER("screen_reader"),
    REJECTED("rejected"),
}

/** [lessonResult] is null while the server has not received the whole session. */
data class SubmissionReceipt(
    val sessionId: String,
    val attempts: List<AttemptReceipt>,
    val lessonResult: LessonResult?,
)

data class AttemptReceipt(val attemptId: String, val status: AttemptStatus)

sealed interface AttemptStatus {
    data object Recorded : AttemptStatus

    data object Duplicate : AttemptStatus

    /** Refused for good. [errorCode] is logged by the caller with the id of the question. */
    data class Rejected(val errorCode: String?) : AttemptStatus
}

/**
 * [score] is exact, not rounded. Null with [passed] true: a lesson without scored questions. Null with [passed]
 * false: the server refused every scored question, so there is no score.
 */
data class LessonResult(
    val score: Double?,
    val passed: Boolean,
    val nextLesson: NextLesson?,
    val streak: Streak,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
)

data class NextLesson(val lessonId: String, val title: String, val access: Access, val lockReason: LockReason?)

data class Streak(val days: Int, val increased: Boolean, val studiedDatesThisWeek: List<LocalDate>)
```

**Bước 3. Interface.** `Repositories.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

/** Learning path of the current learner. */
interface PathRepository {
    suspend fun loadPath(): ApiResult<LearningPath>
}

interface LessonRepository {
    /**
     * [supportedTypes] are the question types the caller can show, see [ExerciseTypes]. Other questions come back in
     * [Lesson.skipped]. Success does not mean there is a question left.
     */
    suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson>

    /** Safe to call again with the same [submission]. The receipt has the same session id as the submission. */
    suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt>
}
```

`NoServerRepositories.kt`, hai lớp công khai không có phụ thuộc:

```kotlin
package com.vglstudio.tuthanh.core.api

/** For builds without a server: every call fails with [ApiError.NoServer]. */
class NoServerPathRepository : PathRepository {
    override suspend fun loadPath(): ApiResult<LearningPath> = ApiResult.Failure(ApiError.NoServer)
}

/** For builds without a server: every call fails with [ApiError.NoServer]. */
class NoServerLessonRepository : LessonRepository {
    override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> =
        ApiResult.Failure(ApiError.NoServer)

    override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> =
        ApiResult.Failure(ApiError.NoServer)
}
```

Hai lớp nằm ở `:core:api` vì CI chỉ chạy unit test của staging: đặt ở `app/src/production` thì không test nào chạm được.

Chưa làm "lấy bài theo `version`" (lát 2). Khi cần thì thêm một tham số.

**Bước 4. Đọc JSON.** `ContractReader` là lớp công khai duy nhất của phần đọc. T-004 tiêm nó vào bản giả, sau này lớp gọi HTTP dùng cùng lớp đó; nó nhận chữ và trả model nên DTO vẫn `internal`. Feature không dùng lớp này (ADR-1001, mục 2), rà soát độc lập của các ticket feature kiểm điều đó.

Lệch có chủ ý so với ADR-1001, mục 2: mục đó để dịch vụ HTTP, DTO và lớp cài đặt là `internal`, còn plan mở `ContractReader` và hai lớp `NoServer...`. Lý do: `:core:api-fake` và `:app` là module khác, không thấy lớp `internal`. Điều mục đó cần giữ vẫn giữ: DTO là `internal`, feature chỉ dùng interface và model.

`ContractReader.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.api.json.LessonDto
import com.vglstudio.tuthanh.core.api.json.LessonMapper
import com.vglstudio.tuthanh.core.api.json.PathDto
import com.vglstudio.tuthanh.core.api.json.ReceiptDto
import com.vglstudio.tuthanh.core.api.json.missingFields
import com.vglstudio.tuthanh.core.api.json.toModel
import com.vglstudio.tuthanh.core.logging.AppLogger
import javax.inject.Inject
import kotlinx.serialization.json.Json

/**
 * Turns the JSON of the server into models. Only for implementations of the repositories, real or fake; features use
 * the repositories. Reading a lesson takes a moment: call it off the main thread.
 */
class ContractReader @Inject constructor(private val logger: AppLogger) {
    private val json = Json { ignoreUnknownKeys = true }

    fun readPath(text: String): ApiResult<LearningPath> =
        read("path") { json.decodeFromString(PathDto.serializer(), text).toModel(logger) }

    /** A question of a type outside [supportedTypes], or with broken content, is left out and listed as skipped. */
    fun readLesson(text: String, supportedTypes: Set<String>): ApiResult<Lesson> = read("lesson") {
        LessonMapper(json, logger, supportedTypes).map(json.decodeFromString(LessonDto.serializer(), text))
    }

    fun readReceipt(text: String): ApiResult<SubmissionReceipt> =
        read("receipt") { json.decodeFromString(ReceiptDto.serializer(), text).toModel(logger) }

    private inline fun <T> read(what: String, block: () -> T): ApiResult<T> = try {
        ApiResult.Success(block())
    } catch (e: IllegalArgumentException) {
        // The exception is not logged: its message quotes the answer of the server (ADR-1001).
        logger.error(API_LOG_TAG, "unreadable answer: $what${missingFields(e)}")
        ApiResult.Failure(ApiError.InvalidResponse)
    }
}

internal const val API_LOG_TAG = "api"
```

Các file `internal` ở gói con `json`. `JsonSupport.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.LockReason
import java.time.DateTimeException
import java.time.LocalDate
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val MAX_LOGGED_LENGTH = 64

/**
 * Content that a newer app version would understand. Broken content is an [IllegalArgumentException] instead, like
 * the exceptions of the JSON library, of `require` and of `AssetPath`.
 */
internal class UnsupportedContentException : Exception()

/** The non-blank text at [name], or null. Never throws, whatever this element is. */
internal fun JsonElement.text(name: String): String? = ((this as? JsonObject)?.get(name) as? JsonPrimitive)
    ?.takeIf { it.isString }
    ?.content
    ?.takeIf { it.isNotBlank() }

internal fun String?.required(): String {
    require(!isNullOrBlank()) { "missing text" }
    return this
}

internal inline fun <T : Any> List<T>.withCode(code: String, codeOf: (T) -> String): T =
    requireNotNull(firstOrNull { codeOf(it) == code }) { "unknown value" }

/** An unknown reason still means locked, so it never becomes null. */
internal fun lockReason(code: String?): LockReason? =
    code?.let { LockReason.entries.firstOrNull { reason -> reason.code == it } ?: LockReason.OTHER }

/** DateTimeParseException is not an IllegalArgumentException, so a bad date would escape the reader. */
internal fun date(text: String): LocalDate = try {
    LocalDate.parse(text)
} catch (e: DateTimeException) {
    throw IllegalArgumentException("bad date")
}

/** Names of missing fields, for the log. They are names of the DTO, never content of the answer. */
@OptIn(ExperimentalSerializationApi::class)
internal fun missingFields(error: IllegalArgumentException): String =
    (error as? MissingFieldException)?.let { " missing=${it.missingFields.joinToString(",")}" }.orEmpty()

/** The server writes ids and types, so a very long one is cut before it is logged. */
internal fun String?.forLog(): String? = this?.take(MAX_LOGGED_LENGTH)
```

`LessonDtos.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.json

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/** Words and exercises stay raw, so each is decoded on its own and a broken one does not break the lesson. */
@Serializable
internal data class LessonDto(
    val lessonId: String,
    val version: Int,
    val title: String,
    val hskLevel: Int,
    val passScore: Double,
    val newWordIds: List<String> = emptyList(),
    val words: List<JsonElement>,
    val sections: List<SectionDto>,
    val exercises: List<JsonElement>,
)

@Serializable
internal data class SectionDto(val id: String, val feedback: String, val exerciseIds: List<String>)

@Serializable
internal data class WordDto(
    val id: String,
    val hanzi: String,
    val syllables: List<SyllableDto>,
    val meaning: String,
    val sinoVietnamese: SinoVietnameseDto? = null,
    val audio: String? = null,
    val hskLevel: Int,
)

@Serializable
internal data class SyllableDto(
    val hanzi: String,
    val pinyin: String,
    @SerialName("initial") val initialSound: String? = null,
    @SerialName("final") val finalSound: String? = null,
    val tone: Int,
)

@Serializable
internal data class SinoVietnameseDto(val reading: String, val note: String? = null, val sameMeaning: Boolean)

/** [prompt] stays raw until the kind of question is known. */
@Serializable
internal data class ExerciseDto(
    val id: String,
    val type: String,
    val wordIds: List<String>,
    val prompt: JsonElement? = null,
    val payload: JsonObject,
    val explanation: String? = null,
)

@Serializable
internal data class PromptDto(val hanzi: String? = null, val audio: String? = null, val text: String? = null)

@Serializable
internal data class IntroPayloadDto(val blocks: List<JsonElement>)

@Serializable
internal data class WordBlockDto(val wordId: String, val image: String? = null)

@Serializable
internal data class SentenceBlockDto(val tokens: List<TokenDto>, val meaning: String, val audio: String)

@Serializable
internal data class TokenDto(val text: String, val wordId: String? = null)

@Serializable
internal data class ChooseMeaningPayloadDto(val options: List<OptionDto>, val answer: List<String>)

@Serializable
internal data class OptionDto(
    val id: String,
    val text: String? = null,
    val hanzi: String? = null,
    val pinyin: String? = null,
    val whyWrong: String? = null,
)

@Serializable
internal data class TrueFalsePayloadDto(
    val context: ContextDto? = null,
    val statement: StatementDto,
    val answer: Boolean,
)

@Serializable
internal data class ContextDto(val audio: String? = null, val lines: List<LineDto> = emptyList())

@Serializable
internal data class LineDto(val speaker: String? = null, val tokens: List<TokenDto>, val meaning: String? = null)

@Serializable
internal data class StatementDto(val text: String? = null, val tokens: List<TokenDto>? = null)
```

`LessonMapper.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.API_LOG_TAG
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSection
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.SectionFeedback
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/** Logs ids and types only, never an exception: messages of the JSON library quote the content (ADR-1001). */
internal class LessonMapper(
    private val json: Json,
    private val logger: AppLogger,
    private val supportedTypes: Set<String>,
) {
    fun map(dto: LessonDto): Lesson {
        val words = readWords(dto.words)
        val exerciseMapper = ExerciseMapper(json, words)
        val placedIds = dto.sections.flatMap { it.exerciseIds }.toSet()
        val kept = mutableMapOf<String, Exercise>()
        val skipped = mutableListOf<SkippedExercise>()
        val seenIds = mutableSetOf<String>()
        dto.exercises.forEach { element ->
            val writtenId = element.text("id")
            val type = element.text("type")
            val id = writtenId?.takeIf { seenIds.add(it) }
            try {
                val exercise = readExercise(element, exerciseMapper)
                // No usable id, or in no section: there is no place to show it.
                require(id != null && id in placedIds) { "misplaced question" }
                kept[id] = exercise
            } catch (e: UnsupportedContentException) {
                skipped += skip(id, type, OmitReason.UNSUPPORTED_TYPE, writtenId)
            } catch (e: IllegalArgumentException) {
                skipped += skip(id, type, OmitReason.INVALID_CONTENT, writtenId, missingFields(e))
            }
        }
        // A section may name a question that is not in the answer: the learner loses it like a broken one.
        (placedIds - seenIds).forEach { id ->
            skipped += skip(id.takeIf { it.isNotBlank() }, type = null, OmitReason.INVALID_CONTENT, id)
        }
        require(kept.isNotEmpty() || skipped.isNotEmpty()) { "no question" }
        return Lesson(
            id = dto.lessonId,
            version = dto.version,
            title = dto.title,
            hskLevel = dto.hskLevel,
            passScore = dto.passScore,
            newWordIds = dto.newWordIds.filter { it in words },
            words = words,
            sections = readSections(dto.sections, kept),
            skipped = skipped,
        )
    }

    /** The type is read before the rest: a question of an unknown type may have any other shape. */
    private fun readExercise(element: JsonElement, exerciseMapper: ExerciseMapper): Exercise {
        val type = element.text("type").required()
        if (type !in supportedTypes || type !in ExerciseMapper.READABLE_TYPES) throw UnsupportedContentException()
        return exerciseMapper.map(type, element)
    }

    /** [writtenId] is the id in the answer, logged also when it is not usable. */
    private fun skip(
        id: String?,
        type: String?,
        reason: OmitReason,
        writtenId: String?,
        details: String = "",
    ): SkippedExercise {
        val question = "id=${writtenId.forLog()} type=${type.forLog()}"
        logger.warn(API_LOG_TAG, "skipped question: $question reason=${reason.code}$details")
        return SkippedExercise(id, type, reason, ExerciseTypes.isScored(type))
    }

    /** A question named twice is shown once. Ids of skipped questions are simply not found. */
    private fun readSections(sections: List<SectionDto>, kept: Map<String, Exercise>): List<LessonSection> {
        val used = mutableSetOf<String>()
        return sections.map { section ->
            LessonSection(
                id = section.id,
                feedback = SectionFeedback.entries.withCode(section.feedback) { it.code },
                exercises = section.exerciseIds.filter { used.add(it) }.mapNotNull { kept[it] },
            )
        }
    }

    /** A broken word is left out like a missing one: questions asking about it are then skipped. */
    private fun readWords(elements: List<JsonElement>): Map<String, Word> {
        val words = linkedMapOf<String, Word>()
        elements.forEach { element ->
            try {
                val word = readWord(json.decodeFromJsonElement(WordDto.serializer(), element))
                if (word.id !in words) words[word.id] = word
            } catch (e: IllegalArgumentException) {
                logger.warn(API_LOG_TAG, "dropped word: id=${element.text("id").forLog()}${missingFields(e)}")
            }
        }
        return words
    }

    private fun readWord(dto: WordDto): Word = Word(
        id = dto.id.required(),
        hanzi = dto.hanzi.required(),
        syllables = readSyllables(dto.syllables),
        meaning = dto.meaning.required(),
        sinoVietnamese = dto.sinoVietnamese?.let { SinoVietnamese(it.reading, it.note, it.sameMeaning) },
        audio = audioOfWord(dto),
        hskLevel = dto.hskLevel,
    )

    /** A wrong tone would teach a wrong reading, so the whole word is dropped (lesson contract, section 2). */
    private fun readSyllables(dtos: List<SyllableDto>): List<Syllable> {
        require(dtos.isNotEmpty()) { "no syllable" }
        return dtos.map { dto ->
            require(dto.tone in 1..5) { "tone out of range" }
            Syllable(dto.hanzi.required(), dto.pinyin.required(), dto.initialSound, dto.finalSound, dto.tone)
        }
    }

    /** A bad path only removes the file here; [ExerciseMapper] skips the questions that need it. */
    private fun audioOfWord(dto: WordDto): AssetPath? = try {
        dto.audio?.let { AssetPath(it) }
    } catch (e: IllegalArgumentException) {
        logger.warn(API_LOG_TAG, "dropped audio with a bad path: word=${dto.id.forLog()}")
        null
    }
}
```

`ExerciseMapper.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Reads one question. Throws [UnsupportedContentException] for content of a newer app, [IllegalArgumentException]
 * for broken content, also from `AssetPath` for a path of a bad form.
 */
internal class ExerciseMapper(private val json: Json, private val words: Map<String, Word>) {
    fun map(type: String, element: JsonElement): Exercise {
        checkKnown(type, (element as? JsonObject)?.get("payload") as? JsonObject)
        val dto = json.decodeFromJsonElement(ExerciseDto.serializer(), element)
        dto.wordIds.forEach { askedWord(it) }
        return when (type) {
            ExerciseTypes.INTRO -> intro(dto)
            ExerciseTypes.CHOOSE_MEANING -> chooseMeaning(dto)
            ExerciseTypes.TRUE_FALSE -> trueFalse(dto)
            else -> throw UnsupportedContentException()
        }
    }

    /**
     * Comes before anything that can fail: the rest of a question made for a newer app may have any shape. A missing
     * mode or kind is broken content, found later.
     */
    private fun checkKnown(type: String, payload: JsonObject?) {
        val isKnown = when (type) {
            ExerciseTypes.CHOOSE_MEANING -> payload?.text("promptMode").let { it == null || it in PROMPT_MODES }

            ExerciseTypes.INTRO -> (payload?.get("blocks") as? JsonArray).orEmpty()
                .mapNotNull { it.text("kind") }
                .all { it in BLOCK_KINDS }

            else -> true
        }
        if (!isKnown) throw UnsupportedContentException()
    }

    /** A word the question asks about must be complete, with a usable audio file (ADR-1001, section 6). */
    private fun askedWord(id: String): Word {
        val word = requireNotNull(words[id]) { "unknown word" }
        requireNotNull(word.audio) { "word without audio" }
        return word
    }

    private fun intro(dto: ExerciseDto): IntroExercise {
        val payload = json.decodeFromJsonElement(IntroPayloadDto.serializer(), dto.payload)
        require(payload.blocks.isNotEmpty()) { "no block" }
        return IntroExercise(dto.id, dto.wordIds, dto.explanation, payload.blocks.map { introBlock(it) })
    }

    private fun introBlock(element: JsonElement): IntroBlock = when (element.text("kind").required()) {
        KIND_WORD -> {
            val block = json.decodeFromJsonElement(WordBlockDto.serializer(), element)
            IntroBlock.WordCard(askedWord(block.wordId), block.image?.let { AssetPath(it) })
        }

        KIND_SENTENCE -> {
            val block = json.decodeFromJsonElement(SentenceBlockDto.serializer(), element)
            IntroBlock.SentenceCard(tokens(block.tokens), block.meaning.required(), AssetPath(block.audio))
        }

        else -> throw UnsupportedContentException()
    }

    /** It always asks about a word: for the mode `text`, the audio comes from that word. */
    private fun chooseMeaning(dto: ExerciseDto): ChooseMeaningExercise {
        val mode = dto.payload.text("promptMode").required()
        require(dto.wordIds.isNotEmpty()) { "no word" }
        val rawPrompt = requireNotNull(dto.prompt) { "no prompt" }
        val prompt = json.decodeFromJsonElement(PromptDto.serializer(), rawPrompt)
        val payload = json.decodeFromJsonElement(ChooseMeaningPayloadDto.serializer(), dto.payload)
        val options = payload.options.map { option ->
            val label = if (mode == MODE_TEXT) {
                OptionLabel.Hanzi(option.hanzi.required(), option.pinyin.required())
            } else {
                OptionLabel.Meaning(option.text.required())
            }
            MeaningOption(option.id.required(), label, option.whyWrong)
        }
        val optionIds = options.map { it.id }
        require(options.size >= 2 && optionIds.toSet().size == options.size) { "bad options" }
        val answerId = requireNotNull(payload.answer.singleOrNull()) { "not one answer" }
        require(answerId in optionIds) { "answer is not an option" }
        return ChooseMeaningExercise(
            id = dto.id,
            wordIds = dto.wordIds,
            explanation = dto.explanation,
            prompt = meaningPrompt(mode, prompt),
            options = options,
            answerId = answerId,
        )
    }

    private fun meaningPrompt(mode: String, prompt: PromptDto): MeaningPrompt = when (mode) {
        MODE_HANZI -> MeaningPrompt.Hanzi(prompt.hanzi.required(), AssetPath(prompt.audio.required()))
        MODE_LISTEN -> MeaningPrompt.Listen(AssetPath(prompt.audio.required()), prompt.hanzi.required())
        else -> MeaningPrompt.Text(prompt.text.required())
    }

    private fun trueFalse(dto: ExerciseDto): TrueFalseExercise {
        val payload = json.decodeFromJsonElement(TrueFalsePayloadDto.serializer(), dto.payload)
        return TrueFalseExercise(
            id = dto.id,
            wordIds = dto.wordIds,
            explanation = dto.explanation,
            context = payload.context?.let { trueFalseContext(it) },
            statement = statement(payload.statement),
            answer = payload.answer,
        )
    }

    private fun trueFalseContext(dto: ContextDto): TrueFalseContext {
        require(dto.audio != null || dto.lines.isNotEmpty()) { "empty context" }
        val lines = dto.lines.map { DialogueLine(it.speaker, tokens(it.tokens), it.meaning) }
        return TrueFalseContext(dto.audio?.let { AssetPath(it) }, lines)
    }

    private fun statement(dto: StatementDto): Statement = if (dto.tokens != null) {
        Statement.Chinese(tokens(dto.tokens))
    } else {
        Statement.Vietnamese(dto.text.required())
    }

    /** A word that is only looked up may be missing: the token is then plain text. */
    private fun tokens(dtos: List<TokenDto>): List<SentenceToken> {
        require(dtos.isNotEmpty()) { "no token" }
        return dtos.map { token -> SentenceToken(token.text.required(), token.wordId?.takeIf { it in words }) }
    }

    companion object {
        val READABLE_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

        private const val MODE_HANZI = "hanzi"
        private const val MODE_LISTEN = "listen"
        private const val MODE_TEXT = "text"
        private val PROMPT_MODES = setOf(MODE_HANZI, MODE_LISTEN, MODE_TEXT)

        private const val KIND_WORD = "word"
        private const val KIND_SENTENCE = "sentence"
        private val BLOCK_KINDS = setOf(KIND_WORD, KIND_SENTENCE)
    }
}
```

`PathDtos.kt`. Trường mà hợp đồng cho giá trị `null` một nghĩa riêng (`score`, `lessonResult`, `nextLesson`, `lockReason`, `bestScore`, `currentUnitId`, `currentLessonId`) không có giá trị mặc định: thiếu khóa là lỗi, không được đọc thành `null`. Ví dụ thiếu `lockReason` mà đọc thành `null` thì bài khóa thành bài mở.

`mainTones` là ngoại lệ: nó chỉ để vẽ đường thanh ở ô mốc của bài. Thiếu khóa, `null`, rỗng, có phần tử không phải số nguyên 1 tới 5, hay sai kiểu JSON thì cả danh sách thành rỗng; bài và lộ trình vẫn đọc được. Mỗi lần đọc lộ trình ghi nhiều nhất một dòng WARN cho mọi bài không có thanh, `lessons without tones: count=12 first=<id>`, mã bài cắt còn 64 ký tự: backend quên gửi trường này thì log không có một dòng cho mỗi bài ở mỗi lần tải. Bỏ cả danh sách, không bỏ riêng số sai, vì mất một số thì các thanh sau lệch sang âm tiết khác. Trường giữ ở dạng `JsonElement` để kiểu sai không làm hỏng cả câu trả lời. App không so số phần tử với số âm tiết: nó không biết `mainPinyin` có mấy âm tiết.

```kotlin
package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.API_LOG_TAG
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.Course
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.LessonState
import com.vglstudio.tuthanh.core.api.PathLesson
import com.vglstudio.tuthanh.core.api.PathUnit
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

/**
 * Nullable fields have no default: null has a meaning in the contract, a missing field is an error. Only the tones of
 * a lesson may be missing, see [PathLessonDto.readTones].
 */
@Serializable
internal data class PathDto(
    val streakDays: Int,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
    val lastStudiedCourseId: String,
    val courses: List<CourseDto>,
)

@Serializable
internal data class CourseDto(
    val courseId: String,
    val title: String,
    val hskLevel: Int,
    val currentUnitId: String?,
    val currentLessonId: String?,
    val units: List<UnitDto>,
)

@Serializable
internal data class UnitDto(val unitId: String, val title: String, val state: String, val lessons: List<PathLessonDto>)

@Serializable
internal data class PathLessonDto(
    val lessonId: String,
    val title: String,
    val state: String,
    val access: String,
    val lockReason: String?,
    val bestScore: Double?,
    val passScore: Double,
    val estimatedMinutes: Int,
    val mainHanzi: String,
    val mainPinyin: String,
    val mainTones: JsonElement? = null,
)

internal fun PathDto.toModel(logger: AppLogger): LearningPath {
    val path = LearningPath(
        streakDays = streakDays,
        minutesToday = minutesToday,
        dailyGoalMinutes = dailyGoalMinutes,
        dueWordCount = dueWordCount,
        lastStudiedCourseId = lastStudiedCourseId,
        courses = courses.map { it.toModel() },
    )
    path.logMissingTones(logger)
    return path
}

/** One line for the whole path: a server that sends no tones at all must not fill the log on every load. */
private fun LearningPath.logMissingTones(logger: AppLogger) {
    val lessons = courses.flatMap { it.units }.flatMap { it.lessons }.filter { it.mainTones.isEmpty() }
    lessons.firstOrNull()?.let { first ->
        logger.warn(API_LOG_TAG, "lessons without tones: count=${lessons.size} first=${first.id.forLog()}")
    }
}

private fun CourseDto.toModel(): Course =
    Course(courseId, title, hskLevel, currentUnitId, currentLessonId, units.map { it.toModel() })

private fun UnitDto.toModel(): PathUnit =
    PathUnit(unitId, title, UnitState.entries.withCode(state) { it.code }, lessons.map { it.toModel() })

private fun PathLessonDto.toModel(): PathLesson = PathLesson(
    id = lessonId,
    title = title,
    state = LessonState.entries.withCode(state) { it.code },
    access = Access.entries.withCode(access) { it.code },
    lockReason = lockReason(lockReason),
    bestScore = bestScore,
    passScore = passScore,
    estimatedMinutes = estimatedMinutes,
    mainHanzi = mainHanzi,
    mainPinyin = mainPinyin,
    mainTones = readTones(),
)

/** One bad tone drops them all, or the next ones would move to another syllable. The lesson itself stays usable. */
private fun PathLessonDto.readTones(): List<Int> {
    val items = (mainTones as? JsonArray).orEmpty()
    val tones = items.mapNotNull { it.toneOrNull() }
    return if (tones.size == items.size) tones else emptyList()
}

private fun JsonElement.toneOrNull(): Int? =
    (this as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull?.takeIf { it in 1..5 }
```

`ReceiptDtos.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.API_LOG_TAG
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.AttemptReceipt
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.Streak
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Nullable fields have no default: null has a meaning in the contract, a missing field is an error. */
@Serializable
internal data class ReceiptDto(
    val sessionId: String,
    val attempts: List<JsonElement>,
    val lessonResult: LessonResultDto?,
)

@Serializable
internal data class LessonResultDto(
    val score: Double?,
    val passed: Boolean,
    val nextLesson: NextLessonDto?,
    val streak: StreakDto,
    val minutesToday: Int,
    val dailyGoalMinutes: Int,
    val dueWordCount: Int,
)

@Serializable
internal data class NextLessonDto(val lessonId: String, val title: String, val access: String, val lockReason: String?)

@Serializable
internal data class StreakDto(val days: Int, val increased: Boolean, val studiedDatesThisWeek: List<String>)

internal fun ReceiptDto.toModel(logger: AppLogger): SubmissionReceipt = SubmissionReceipt(
    sessionId = sessionId,
    attempts = attempts.mapNotNull { attemptReceipt(it, logger) },
    lessonResult = lessonResult?.toModel(),
)

/** An attempt without a known status is left out, so the caller keeps it and sends it again (ADR-1001, section 8). */
private fun attemptReceipt(element: JsonElement, logger: AppLogger): AttemptReceipt? {
    val id = element.text("attemptId")
    val status = when (element.text("status")) {
        "recorded" -> AttemptStatus.Recorded
        "duplicate" -> AttemptStatus.Duplicate
        "rejected" -> AttemptStatus.Rejected(element.text("errorCode"))
        else -> null
    }
    if (id == null || status == null) {
        logger.warn(API_LOG_TAG, "attempt without a known status")
        return null
    }
    return AttemptReceipt(id, status)
}

private fun LessonResultDto.toModel(): LessonResult = LessonResult(
    score = score,
    passed = passed,
    nextLesson = nextLesson?.let { next ->
        NextLesson(
            lessonId = next.lessonId,
            title = next.title,
            access = Access.entries.withCode(next.access) { it.code },
            lockReason = lockReason(next.lockReason),
        )
    },
    streak = Streak(streak.days, streak.increased, streak.studiedDatesThisWeek.map { date(it) }),
    minutesToday = minutesToday,
    dailyGoalMinutes = dailyGoalMinutes,
    dueWordCount = dueWordCount,
)
```

Các chỗ dễ sai, giữ đúng như mã trên:

- Không dùng giải mã đa hình của thư viện (`classDiscriminator`): gặp `type` lạ, nó ném lỗi cho cả danh sách.
- Đọc `type`, `promptMode`, `kind` từ JSON thô trước khi giải mã phần còn lại và trước khi xét từ được hỏi. Làm sau thì câu dạng lạ có `prompt` hình dạng khác, hay hỏi một từ không có tiếng, bị ghi nhầm là `invalid_content`, và KB-11 hiện sai màn ("không tải được bài" thay cho "cần cập nhật app").
- Chỉ bắt `IllegalArgumentException` (`SerializationException` là lớp con của nó) và `UnsupportedContentException`. Không bắt `Exception`.
- Không đưa ngoại lệ vào log: thông báo của thư viện JSON trích cả nội dung. Chỉ lấy tên trường thiếu từ `MissingFieldException.missingFields`, vì đó là tên trong DTO. Mã câu, mã từ và dạng câu cắt còn 64 ký tự.

Các cách hiểu mà hợp đồng chưa nói, plan chốt và ghi vào hợp đồng ở bước 6:

- `kind` lạ trong thẻ (thẻ ngữ pháp của lát sau) là `unsupported_type`, như `promptMode` lạ. Câu có cả hai lỗi thì `unsupported_type` thắng `invalid_content`.
- Câu không nằm trong phần nào, và mã câu có trong `sections` mà không có trong `exercises`, là `invalid_content`. Mã không có câu thì không biết dạng, nên `type` là `null`, app coi như câu tính điểm và gửi mã đó trong `omitted`; máy chủ không từ chối lời gọi vì mã lạ đó. Bài không có câu nào, kể cả câu bị bỏ, thì cả câu trả lời là `InvalidResponse`.
- Câu chọn nghĩa phải có đúng một đáp án và phải hỏi ít nhất một từ. Câu đúng sai và thẻ phải có khóa `wordIds`, nhưng danh sách được rỗng: hợp đồng không bắt các dạng này lấy tiếng từ `wordIds`.
- Từ được hỏi phải có `audio`. Từ chỉ để tra nghĩa mà thiếu `audio` thì vẫn giữ, `audio` là `null`.
- Từ không có âm tiết nào, hay có một âm tiết với `tone` ngoài 1 tới 5, `hanzi` hay `pinyin` trắng, thì cả từ hỏng, như từ thiếu `meaning`. Giữ từ đó thì app dạy sai thanh mà người học không biết. Log chỉ có mã từ: thông điệp của `require` không được ghi.

Ba trường của bài có trong mẫu mà DTO cố ý không đọc, nên chúng bị bỏ qua như trường lạ: `schemaVersion` (hợp đồng chưa nói app làm gì với nó), `speechQuota` (chấm phát âm ngoài phạm vi ticket), `skill` (chưa màn nào của lát 1 dùng). Lát nào cần thì thêm.

Giá trị lạ ngoài phạm vi từng câu: `lockReason` lạ thành `OTHER`, bài vẫn khóa. `state`, `access`, `feedback` lạ thì cả câu trả lời là `InvalidResponse`, vì app không đoán được bài mở hay khóa.

**Bước 5. Hilt.** `app/src/production/kotlin/com/vglstudio/tuthanh/di/ProductionApiModule.kt`:

```kotlin
package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.NoServerLessonRepository
import com.vglstudio.tuthanh.core.api.NoServerPathRepository
import com.vglstudio.tuthanh.core.api.PathRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Production has no server yet: every call fails with `ApiError.NoServer` (ADR-1001). */
@Module
@InstallIn(SingletonComponent::class)
object ProductionApiModule {
    @Provides
    fun pathRepository(): PathRepository = NoServerPathRepository()

    @Provides
    fun lessonRepository(): LessonRepository = NoServerLessonRepository()
}
```

`app/src/staging/kotlin/com/vglstudio/tuthanh/di/StagingApiModule.kt` giống hệt, khác tên `object StagingApiModule` và KDoc: `/** Until the fake server of :core:api-fake is here (T-004), staging has no server either. */`.

Vì sao staging cần module tạm: Hilt chỉ báo thiếu binding khi có nơi tiêm. Trong T-003 chưa ai tiêm, nên staging build được dù không có module. Nhưng T-018 chỉ phụ thuộc T-003, không phụ thuộc T-004. ViewModel của nó nằm trong đồ thị Hilt của `:app`, nên merge trước T-004 thì staging không build được. Hai hàm tạm tránh việc đó mà không phải thêm phụ thuộc giữa các ticket.

**Bước 6. Hợp đồng.** Sửa chín chỗ của `docs/research/lesson-contract.md`, chép đúng chữ dưới đây.

Mục 2, gạch đầu dòng cuối ("Đường dẫn file có mã băm ít nhất 8 ký tự hex..."), thay cả dòng bằng dòng dưới đây. Chữ cũ hẹp hơn `AssetPath` và ADR-1001, vốn nhận cả thư mục phiên bản mà JSON mẫu của T-004 dùng:

```markdown
- Đường dẫn file có thư mục phiên bản (`v1/`), hoặc phiên bản hay mã băm trong tên file (mã băm ít nhất 8 ký tự hex viết thường, 0-9, a-f); nội dung đổi thì đường dẫn đổi. Sai dạng này thì app bỏ qua câu dùng file đó.
```

Mục 2, ngay sau dòng vừa thay, thêm:

```markdown
- `syllables` có ít nhất một âm tiết; mỗi âm tiết có `hanzi`, `pinyin` không trắng và `tone` là số nguyên 1 tới 5, 5 là thanh nhẹ. Từ không đạt một trong các điều kiện này là từ hỏng: app bỏ cả từ, câu hỏi về từ đó là `invalid_content`. `tone` là thanh gốc, chưa tính biến điệu, và phải khớp dấu của `pinyin`; app không kiểm được điều này, nên phần soạn nội dung phải bảo đảm.
```

Mục 3, ngay sau gạch đầu dòng "`statement` có `text` khi là tiếng Việt...", thêm:

```markdown
- Khối có `kind` mà app chưa biết thì cả câu là `unsupported_type`, như `promptMode` lạ. App xét `type`, `promptMode` và `kind` trước mọi phần khác của câu, nên câu vừa có giá trị lạ vừa có nội dung hỏng là `unsupported_type`, không phải `invalid_content`.
- Mọi câu phải có `id`, và `id` không trùng trong bài. Câu thiếu `id`, hay dùng lại `id` của câu đứng trước, là `invalid_content`; app không đưa nó vào `omitted` vì không có mã để gọi tên. Bài có câu thiếu hay trùng `id` không được phát hành; nếu vẫn có, máy chủ không tính câu đó vào điểm (đây là ngoại lệ của luật tính điểm 1 và của ý `omitted` ở mục 5).
- Mọi câu phải có khóa `wordIds`. Từ trong `wordIds` và từ của khối `word` phải có trong `words[]` và có `audio`; thiếu một trong hai thì câu là `invalid_content`. Ở `intro`, `true_false` `wordIds` được rỗng; `choose_meaning` không được rỗng; các dạng khác chốt khi làm dạng đó.
- Từ chỉ để tra nghĩa (không câu nào hỏi) mà thiếu `audio` thì app vẫn giữ từ đó, chỉ không có tiếng; câu có từ đó không bị bỏ.
- Thiếu khóa `explanation`, `whyWrong`, `sinoVietnamese`, `image`, `context` thì như `null`. Thiếu `newWordIds` thì như rỗng. Thiếu khóa khác mà app cần thì câu hay từ đó hỏng.
```

Mục 3, ngay sau câu "Thiếu `promptMode` hay thiếu trường của kiểu đó thì câu là `invalid_content`. Giá trị app chưa biết thì là `unsupported_type`.", trên cùng dòng đó, thêm:

```markdown
`answer` có đúng một mã, là `id` của một lựa chọn; `id` các lựa chọn không trùng nhau. `wordIds` có ít nhất một từ.
```

Mục 5, ngay sau gạch đầu dòng "**`omitted`** là các câu app đã bỏ...", thêm:

```markdown
- Câu có trong `exercises` mà không nằm trong phần nào của `sections`, và mã có trong `sections` mà không có câu trong `exercises`, cũng là `invalid_content`. App coi mã không có câu là câu tính điểm và gửi mã đó trong `omitted`; máy chủ không từ chối lời gọi vì mã lạ đó.
- Bài không có câu nào (`exercises` rỗng và `sections` không ghi mã câu nào) thì cả câu trả lời lấy bài không dùng được.
```

Mục 5, ngay sau gạch đầu dòng "`minutesToday` đã gồm bài vừa xong.", thêm:

```markdown
- Trong câu trả lời này, `lessonResult`, `score`, `nextLesson` và `lockReason` luôn phải có mặt, kể cả khi là `null`. Thiếu khóa thì app coi cả câu trả lời là hỏng, không hiểu là `null`.
```

Mục 6, ngay sau đoạn "`access`: `free` hoặc `premium`. `lockReason`: ..." ở cuối mục, thêm một đoạn:

```markdown
Giá trị lạ của `state`, `access` hay `feedback` (mục 2) làm hỏng cả câu trả lời chứa nó, nên thêm giá trị mới phải đi cùng bản app mới. `lockReason` lạ thì bài vẫn khóa, và phần còn lại của câu trả lời vẫn dùng được.
```

Mục 8.1, dòng cuối của bảng (`mainHanzi`, `mainPinyin`), thay cả dòng bằng:

```markdown
| `mainHanzi`, `mainPinyin`, `mainTones` | Từng bài | Chữ chính, pinyin và thanh hiện trên lộ trình. `mainTones` là danh sách số nguyên 1 tới 5, mỗi âm tiết của `mainHanzi` một số, theo thứ tự; là thanh gốc, chưa tính biến điệu, 5 là thanh nhẹ. Backend phải gửi. Nếu vẫn thiếu, `null`, rỗng hay có phần tử ngoài 1 tới 5 thì app không vẽ đường thanh; bài và lộ trình vẫn dùng được |
```

Mục 8.1, chỗ thứ hai: ngay trước tiêu đề `### 8.2. Bài học và chấm phát âm` thêm câu "Mẫu lộ trình. `courseId`, `unitId`, `lessonId`, `title`, `hskLevel` là tên đề xuất như các trường khác. Trường có thể `null` thì vẫn phải có mặt." và khối JSON dưới đây. Cũng nội dung này vào `contract/path.json` của test.

```json
{
  "streakDays": 5,
  "minutesToday": 6,
  "dailyGoalMinutes": 10,
  "dueWordCount": 12,
  "lastStudiedCourseId": "hsk1",
  "courses": [
    {
      "courseId": "hsk1",
      "title": "HSK 1 (HSK 3.0)",
      "hskLevel": 1,
      "currentUnitId": "hsk1-u02",
      "currentLessonId": "hsk1-u02-l03",
      "units": [
        {
          "unitId": "hsk1-u02",
          "title": "Đồ vật quanh ta",
          "state": "current",
          "lessons": [
            {
              "lessonId": "hsk1-u02-l02",
              "title": "Đây là ai",
              "state": "passed",
              "access": "free",
              "lockReason": null,
              "bestScore": 83.3,
              "passScore": 80,
              "estimatedMinutes": 6,
              "mainHanzi": "谁",
              "mainPinyin": "shéi",
              "mainTones": [2]
            },
            {
              "lessonId": "hsk1-u02-l03",
              "title": "Đây là cái gì",
              "state": "available",
              "access": "free",
              "lockReason": null,
              "bestScore": null,
              "passScore": 80,
              "estimatedMinutes": 7,
              "mainHanzi": "什么",
              "mainPinyin": "shénme",
              "mainTones": [2, 5]
            },
            {
              "lessonId": "hsk1-u02-l04",
              "title": "Người Trung Quốc",
              "state": "locked",
              "access": "free",
              "lockReason": "previous_lesson",
              "bestScore": null,
              "passScore": 80,
              "estimatedMinutes": 7,
              "mainHanzi": "中国人",
              "mainPinyin": "Zhōngguórén",
              "mainTones": [1, 2, 2]
            }
          ]
        }
      ]
    }
  ]
}
```

**Cho ticket sau:**

- T-004: tiêm `ContractReader` vào bản giả, đọc JSON mẫu bằng `readPath`, `readLesson(text, supportedTypes)`. Kết quả gửi và biên nhận dựng thẳng bằng model, không cần JSON. Tự gọi `NetworkFailureReporter` rồi trả `ApiError.Network`; lỗi máy chủ trả `ApiError.Server`. Thay hai hàm của `StagingApiModule` bằng bản giả, hoặc xóa file đó khi module mới đã nối đủ hai interface; để cả hai thì Hilt báo binding trùng. Hai repository giả dùng chung một lớp trạng thái `@Singleton`, vì gửi kết quả phải đổi lộ trình.
- T-011: câu bị bỏ lúc đọc lấy từ `Lesson.skipped`; phần tử có `id` là `null` không đưa vào `omitted`, nhưng vẫn tính khi chọn màn của KB-11. `type` là `null` khi không biết dạng câu. Không lấy số phần tử của `skipped` làm số câu hỏng: một câu thiếu `id` mà mã của nó vẫn ghi trong `sections` cho ra hai phần tử.
- T-015: trước khi coi là gửi xong, so `SubmissionReceipt.sessionId` với lượt đã gửi.
- T-011, kết quả gửi: ticket đó ghi "Kết quả gửi khớp mẫu JSON của hợp đồng", nhưng T-003 chưa đổi `LessonSubmission` thành JSON và `:core:exercise` không có thư viện JSON. T-011 so trên model `LessonSubmission`, với các giá trị của mẫu ở mục 5 của hợp đồng.
- Ticket nối backend thật: đổi `LessonSubmission` thành JSON cùng Retrofit, kèm test so với mẫu ở mục 5 của hợp đồng.
- Ticket làm hàng chờ kết quả (lát 2): tách việc đọc `attempts` khỏi `lessonResult`. Hiện biên nhận đọc được cả hoặc mất cả: ngày học sai hay `nextLesson.access` lạ làm cả câu trả lời thành `InvalidResponse`, mất luôn trạng thái `recorded`, và gửi lại vẫn lỗi như vậy. Lát 1 chưa có hàng chờ nên chấp nhận; có hàng chờ mà giữ vậy thì trái ADR-1001, mục 8 (hàng chờ không được kẹt).

**Quay lui.** Revert PR là đủ khi chưa ticket nào dùng `:core:api`: không có dữ liệu trên máy.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/ApiResult.kt` | Bước 2 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LearningPath.kt` | Bước 2 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/Lesson.kt` | Bước 2 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/Exercise.kt` | Bước 2 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/Submission.kt` | Bước 2 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/Repositories.kt` | Bước 3 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/NoServerRepositories.kt` | Bước 3 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/ContractReader.kt` | Khung ở bước 1, code ở bước 4 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/JsonSupport.kt` | Bước 4 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/LessonDtos.kt` | Bước 4 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/LessonMapper.kt` | Bước 4 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/ExerciseMapper.kt` | Bước 4 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/PathDtos.kt` | Bước 4 |
| Tạo | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/ReceiptDtos.kt` | Bước 4 |
| Tạo | `app/src/production/kotlin/com/vglstudio/tuthanh/di/ProductionApiModule.kt` | Bước 5 |
| Tạo | `app/src/staging/kotlin/com/vglstudio/tuthanh/di/StagingApiModule.kt` | Bước 5, tạm tới T-004 |
| Sửa | `docs/research/lesson-contract.md` | Bước 6: thêm `mainTones` và mẫu lộ trình ở mục 8.1, dạng đường dẫn file và luật của `syllables` ở mục 2, các quy tắc câu hỏng và thiếu khóa ở mục 3 và 5, giá trị lạ ở mục 6 |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/ContractSamples.kt` | Hàm dựng JSON cho test, mục 4 |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/ReadLessonTest.kt` | Mục 4 |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/ReadPathTest.kt` | Mục 4 |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/ReadReceiptTest.kt` | Mục 4 |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/ContractCodesTest.kt` | Mục 4 |
| Tạo | `core/api/src/test/kotlin/com/vglstudio/tuthanh/core/api/NoServerRepositoriesTest.kt` | Mục 4 |
| Tạo | `core/api/src/test/resources/contract/lesson.json` | Mẫu ở mục 2 của hợp đồng, chép nguyên |
| Tạo | `core/api/src/test/resources/contract/intro-and-true-false.json` | Mẫu thứ nhất ở mục 3, chép nguyên |
| Tạo | `core/api/src/test/resources/contract/choose-meaning.json` | Mẫu thứ hai ở mục 3, chép nguyên |
| Tạo | `core/api/src/test/resources/contract/receipt.json` | Mẫu câu trả lời ở mục 5, chép nguyên |
| Tạo | `core/api/src/test/resources/contract/path.json` | Mẫu ở bước 6 |
| Tạo | `app/src/test/kotlin/com/vglstudio/tuthanh/ApiBindingsSourceTest.kt` | Mục 4 |

Không sửa: `core/api/build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `core/api-fake/`.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có. Chưa màn nào dùng phần này
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm; chỉ kiểm dạng đường dẫn bằng `AssetPath`
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. `kotlinx-serialization-json` 1.9.0 và plugin `kotlin-serialization` đã được T-001 khai cho `:core:api`. `java.time` có sẵn từ API 26, đúng `minSdk`

### 3.4. Phương án dự phòng

Không có. Phần giải mã dùng API ổn định của thư viện đã có trong dự án; lỗi biên dịch hay ktlint thì sửa tại chỗ (ADR-0051, L5).

### 3.5. Hành vi đã có bị đổi

Không có. Plan chỉ tạo file Kotlin mới, không sửa hay xóa file Kotlin nào đã có. `scripts/existing-tests.py` không báo test nào phải xem.

## 4. Kiểm thử

Mọi test là unit test JVM, không cần Robolectric. Log kiểm bằng `RecordingAppLogger`. Cột cuối là trạng thái với khung của bước 1.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra | Với khung |
| --- | --- | --- | --- |
| TC-1, bài học | Unit test | `ReadLessonTest.contractLesson_isRead` | Đỏ |
| TC-1, các dạng của lát 1 | Unit test | `ReadLessonTest.contractCardsAndTrueFalse_areRead`, `cardAndTrueFalse_optionalParts`, `contractChooseMeaning_readsThreePromptModes` | Đỏ |
| TC-1, lộ trình | Unit test | `ReadPathTest.contractPath_isRead`, `noCurrentUnitOrLesson_isRead` | Đỏ |
| TC-1, thanh của chữ chính không dùng được thì bài vẫn còn | Unit test | `ReadPathTest.unusableTones_leaveTheLessonWithoutTones`, có đối chứng đọc được thanh; `manyLessonsWithoutTones_logOneLine` | Đỏ |
| TC-1, kết quả | Unit test | `ReadReceiptTest.contractReceipt_isRead`, `nextLesson_nullOrLocked` | Đỏ |
| TC-1, mọi mã app đọc | Unit test | `ReadPathTest.everyCode_isRead`, `ReadLessonTest.everyFeedbackCode_isRead` | Đỏ |
| TC-1, mọi mã app gửi | Unit test | `ContractCodesTest.sentCodes_matchContract` | Xanh, vì khung có enum thật |
| TC-2, dạng lạ | Unit test | `ReadLessonTest.unknownType_dropsOnlyThatQuestion`, `unknownPromptModeOrBlockKind_isUnsupported` | Đỏ |
| TC-2, câu hỏng | Unit test | `ReadLessonTest.brokenQuestion_dropsOnlyThatQuestion` | Đỏ |
| TC-2, trường lạ | Unit test | `ReadLessonTest.unknownFields_areIgnored` | Đỏ |
| TC-2, đường dẫn sai trong câu | Unit test | `ReadLessonTest.badPathInQuestion_dropsThatQuestion` | Đỏ |
| TC-2, từ được hỏi có đường dẫn sai hay không có `audio` | Unit test | `ReadLessonTest.badPathOfAskedWord_dropsQuestionsAskingIt`, `askedWordWithoutAudio_dropsQuestionsAskingIt` | Đỏ |
| TC-2, từ hỏng cả phần tử | Unit test | `ReadLessonTest.brokenWord_isDroppedAndLoggedById` | Đỏ |
| TC-2, âm tiết sai hợp đồng: thanh ngoài 1 tới 5, không có âm tiết, chữ hay pinyin trắng | Unit test | `ReadLessonTest.toneOutsideContract_dropsTheWord` | Đỏ |
| TC-2, mã câu thiếu, trùng, ngoài phần, không có câu | Unit test | `ReadLessonTest.questionWithoutUsableId_isSkippedWithoutId`, `questionInNoSection_isInvalid`, `idWithoutQuestion_isInvalid` | Đỏ |
| TC-2, không còn câu nào; bài không có câu nào | Unit test | `ReadLessonTest.noQuestionLeft_isStillSuccess`, `lessonWithoutAnyQuestion_isInvalid` | Đỏ |
| TC-2, log | Unit test | `ReadLessonTest.skippedQuestion_logsIdAndTypeOnly` | Đỏ |
| TC-3 | Unit test | `ReadLessonTest.badPathOfLookedUpWord_keepsQuestion` | Đỏ |
| TC-4 | Unit test | `ReadReceiptTest.lessonResultNull_isRead`, `scoreNull_keepsPassed` | Đỏ |
| TC-4, thiếu khóa | Unit test | `ReadReceiptTest.missingNullableField_isInvalid`, có đối chứng đọc được cùng mẫu khi đủ khóa | Đỏ, nhờ đối chứng |
| TC-5 | Unit test | `ReadReceiptTest.everyStatus_isRead`, `unknownStatus_leavesAttemptOut` | Đỏ |
| TC-6 | Unit test | `ReadLessonTest.typeOutsideSupportedTypes_isUnsupported` | Đỏ |
| Câu trả lời hỏng cả khối | Unit test | `ReadLessonTest.unreadableLesson_isInvalidAndLogsNoContent`, `ReadPathTest.missingNullableField_isInvalid`, `ReadPathTest.unknownState_isInvalid`, `ReadReceiptTest.badDate_isInvalid`; các test lỗi có đối chứng như trên | Đỏ |
| TC-7, hành vi | Unit test | `NoServerRepositoriesTest.everyCall_failsWithNoServer` | Đỏ |
| TC-7, đủ binding | Unit test | `ApiBindingsSourceTest.everyRepository_isBoundInBothFlavors` | Đỏ |
| TC-7, staging build được | Cổng | `scripts/check.sh` build staging | Không áp dụng |
| TC-7, production build được | Lệnh của phiên | Lệnh production ở mục 4.1, chạy lại trên bản cuối, ghi kết quả vào mô tả PR. CI không build production | Không áp dụng |

`ContractSamples.kt`:

```kotlin
package com.vglstudio.tuthanh.core.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertTrue

/** JSON copied from docs/research/lesson-contract.md, and helpers to change one part of it. */
internal object ContractSamples {
    val LESSON = text("lesson.json")
    val PATH = text("path.json")
    val RECEIPT = text("receipt.json")
    val CARDS_AND_TRUE_FALSE: List<JsonObject> = questions("intro-and-true-false.json")
    val CHOOSE_MEANING: List<JsonObject> = questions("choose-meaning.json")

    val ALL_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

    /** Every word used by the sample questions. */
    val WORDS: List<JsonObject> = listOf(
        "w_dongxi" to "东西",
        "w_zhe" to "这",
        "w_shi" to "是",
        "w_shenme" to "什么",
        "w_ni" to "你",
        "w_wo" to "我",
        "w_ma" to "吗",
        "w_laoshi" to "老师",
        "w_xuesheng" to "学生",
        "w_shu" to "书",
    ).map { (id, hanzi) -> word(id, hanzi) }

    fun word(id: String, hanzi: String, audio: String = "audio/$id.a1b2c3d4.mp3", tone: Int = 1): JsonObject = parse(
        """
        {"id": "$id", "hanzi": "$hanzi", "meaning": "nghĩa", "audio": "$audio", "hskLevel": 1,
         "syllables": [{"hanzi": "$hanzi", "pinyin": "a", "tone": $tone}], "sinoVietnamese": null}
        """,
    )

    /** A lesson with [questions] in one section. */
    fun lesson(questions: List<JsonElement>, words: List<JsonElement> = WORDS, placed: List<String>? = null): String {
        val ids = placed ?: questions.mapNotNull { ((it as? JsonObject)?.get("id") as? JsonPrimitive)?.content }
        val section = parse("""{"id": "learn", "feedback": "immediate"}""")
            .with("exerciseIds", JsonArray(ids.distinct().map { JsonPrimitive(it) }))
        return parse("""{"lessonId": "l1", "version": 1, "title": "Bài", "hskLevel": 1, "passScore": 80}""")
            .with("words", JsonArray(words))
            .with("sections", JsonArray(listOf(section)))
            .with("exercises", JsonArray(questions))
            .toString()
    }

    fun parse(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

    private fun questions(name: String) = Json.parseToJsonElement(text(name)).jsonArray.map { it.jsonObject }

    private fun text(name: String): String =
        requireNotNull(ContractSamples::class.java.getResource("/contract/$name")) { name }.readText()
}

internal fun JsonObject.with(key: String, value: JsonElement): JsonObject = JsonObject(this + (key to value))

internal fun JsonObject.with(key: String, value: String): JsonObject = with(key, JsonPrimitive(value))

internal fun JsonObject.without(key: String): JsonObject = JsonObject(this - key)

/** Changes the object at [key]. */
internal fun JsonObject.change(key: String, change: (JsonObject) -> JsonObject): JsonObject =
    with(key, change(getValue(key).jsonObject))

internal fun <T> ApiResult<T>.value(): T {
    assertTrue("expected a readable answer, got $this", this is ApiResult.Success)
    return (this as ApiResult.Success).value
}
```

`ReadLessonTest.kt`, phần dễ sai. Các test còn lại trong lớp này viết theo bảng sau nó.

```kotlin
package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.api.ContractSamples.ALL_TYPES
import com.vglstudio.tuthanh.core.api.ContractSamples.CARDS_AND_TRUE_FALSE
import com.vglstudio.tuthanh.core.api.ContractSamples.CHOOSE_MEANING
import com.vglstudio.tuthanh.core.api.ContractSamples.WORDS
import com.vglstudio.tuthanh.core.api.ContractSamples.lesson
import com.vglstudio.tuthanh.core.api.ContractSamples.parse
import com.vglstudio.tuthanh.core.api.ContractSamples.word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.logging.LogEntry
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadLessonTest {
    private val logger = RecordingAppLogger()
    private val reader = ContractReader(logger)

    private val dongxi = CHOOSE_MEANING[0]
    private val shu = CHOOSE_MEANING[2]
    private val trueFalse = CARDS_AND_TRUE_FALSE[2]

    private fun read(vararg questions: JsonElement, words: List<JsonObject> = WORDS): Lesson =
        reader.readLesson(lesson(questions.toList(), words), ALL_TYPES).value()

    private fun Lesson.ids() = exercises.map { it.id }

    /** [broken] sits between two good questions, which must stay. */
    private fun assertSkipped(name: String, broken: JsonElement, reason: OmitReason, words: List<JsonObject> = WORDS) {
        val lesson = read(dongxi, broken, shu, words = words)
        assertEquals(name, listOf("e06", "e16"), lesson.ids())
        assertEquals(name, listOf(reason), lesson.skipped.map { it.reason })
    }

    @Test
    fun unknownType_dropsOnlyThatQuestion() {
        // The rest of the question has a shape this app cannot decode: it is still unsupported, not broken.
        val unknown = parse("""{"id": "x1", "type": "odd_one_out", "prompt": [1, 2], "wordIds": "none"}""")
        val lesson = read(dongxi, unknown, shu)
        assertEquals(listOf("e06", "e16"), lesson.ids())
        val expected = SkippedExercise("x1", "odd_one_out", OmitReason.UNSUPPORTED_TYPE, scored = true)
        assertEquals(listOf(expected), lesson.skipped)
        // A speaking question of a later version does not count for the score.
        val speaking = parse("""{"id": "x2", "type": "read_aloud", "payload": {}}""")
        assertEquals(listOf(false), read(dongxi, speaking).skipped.map { it.scored })
    }

    @Test
    fun unknownPromptModeOrBlockKind_isUnsupported() {
        // In each case the rest of the question is also unreadable: the unknown mode or kind comes first.
        val picture = CHOOSE_MEANING[1].change("payload") { it.with("promptMode", "picture") }
        val grammar = JsonArray(listOf(parse("""{"kind": "grammar", "rule": 1}""")))
        val card = CARDS_AND_TRUE_FALSE[0].change("payload") { it.with("blocks", grammar) }
        val newer = mapOf(
            "mode" to picture,
            "mode, other options" to picture.change("payload") { it.with("options", "a") },
            "mode, other prompt" to picture.with("prompt", JsonArray(listOf(JsonPrimitive(1)))),
            "mode, no word ids" to picture.without("wordIds"),
            "mode, unknown word" to picture.with("wordIds", strings("w_none")),
            "kind" to card,
            "kind, unknown word" to card.with("wordIds", strings("w_none")),
        )
        newer.forEach { (name, element) -> assertSkipped(name, element, OmitReason.UNSUPPORTED_TYPE) }
        val silent = WORDS.filterNot { it["id"] == JsonPrimitive("w_laoshi") } + word("w_laoshi", "老师").without("audio")
        assertSkipped("mode, word without audio", picture, OmitReason.UNSUPPORTED_TYPE, silent)
    }

    @Test
    fun brokenQuestion_dropsOnlyThatQuestion() {
        val question = CHOOSE_MEANING[1]
        val textQuestion = shu.with("id", "x16")
        val broken = mapOf(
            "no type" to question.without("type"),
            "no payload" to question.without("payload"),
            "no prompt" to question.without("prompt"),
            "no prompt text" to question.change("prompt") { it.without("hanzi") },
            "blank prompt text" to question.change("prompt") { it.with("hanzi", " ") },
            "listen without audio" to question.change("prompt") { it.without("audio") },
            "text without text" to textQuestion.change("prompt") { it.without("text") },
            "option without pinyin" to textQuestion.changeOption(1) { it.without("pinyin") },
            "two options with one id" to question.changeOption(1) { it.with("id", "a") },
            "no word ids" to question.without("wordIds"),
            "empty word ids" to question.with("wordIds", strings()),
            "true or false without word ids" to trueFalse.without("wordIds"),
            "card without word ids" to CARDS_AND_TRUE_FALSE[0].without("wordIds"),
            "no prompt mode" to question.change("payload") { it.without("promptMode") },
            "answer not an option" to question.change("payload") { it.with("answer", strings("z")) },
            "no answer" to question.change("payload") { it.with("answer", strings()) },
            "two answers" to question.change("payload") { it.with("answer", strings("a", "b")) },
            "options of a wrong type" to question.change("payload") { it.with("options", "a") },
            "unknown asked word" to question.with("wordIds", strings("w_none")),
            "statement without text" to trueFalse.change("payload") { it.with("statement", JsonObject(emptyMap())) },
            "card without block" to CARDS_AND_TRUE_FALSE[0].change("payload") { it.with("blocks", strings()) },
        )
        broken.forEach { (name, element) -> assertSkipped(name, element, OmitReason.INVALID_CONTENT) }
        assertSkipped("null question", JsonNull, OmitReason.INVALID_CONTENT)
        // Control: the same question unchanged is kept.
        assertEquals(listOf("e06", "e15", "e16"), read(dongxi, question, shu).ids())
    }

    @Test
    fun badPathInQuestion_dropsThatQuestion() {
        val sentence = CARDS_AND_TRUE_FALSE[1]
        val block = (sentence.getValue("payload") as JsonObject).getValue("blocks") as JsonArray
        val badSentence = (block.single() as JsonObject).with("audio", BAD_PATH)
        val wordCard = CARDS_AND_TRUE_FALSE[0]
        val badImage = parse("""{"kind": "word", "wordId": "w_dongxi", "image": "$BAD_PATH"}""")
        val broken = mapOf(
            "prompt audio" to CHOOSE_MEANING[1].change("prompt") { it.with("audio", BAD_PATH) },
            "sentence audio" to sentence.change("payload") { it.with("blocks", JsonArray(listOf(badSentence))) },
            "card image" to wordCard.change("payload") { it.with("blocks", JsonArray(listOf(badImage))) },
            "dialogue audio" to trueFalse.change("payload") { payload ->
                payload.change("context") { it.with("audio", BAD_PATH) }
            },
        )
        broken.forEach { (name, element) -> assertSkipped(name, element, OmitReason.INVALID_CONTENT) }
    }

    @Test
    fun badPathOfAskedWord_dropsQuestionsAskingIt() {
        val words = WORDS.filterNot { it["id"] == JsonPrimitive("w_shu") } + word("w_shu", "书", BAD_PATH)
        val lesson = read(dongxi, shu, words = words)
        assertEquals(listOf("e06"), lesson.ids())
        val expected = SkippedExercise("e16", "choose_meaning", OmitReason.INVALID_CONTENT, scored = true)
        assertEquals(listOf(expected), lesson.skipped)
    }

    @Test
    fun askedWordWithoutAudio_dropsQuestionsAskingIt() {
        val others = WORDS.filterNot { it["id"] == JsonPrimitive("w_laoshi") }
        val laoshi = word("w_laoshi", "老师")
        val question = CHOOSE_MEANING[1]
        assertSkipped("no audio", question, OmitReason.INVALID_CONTENT, others + laoshi.without("audio"))
        assertSkipped("audio null", question, OmitReason.INVALID_CONTENT, others + laoshi.with("audio", JsonNull))
    }

    @Test
    fun brokenWord_isDroppedAndLoggedById() {
        fun wordsWithBroken(id: String) = WORDS.map { if (it["id"] == JsonPrimitive(id)) it.without("meaning") else it }

        // Only looked up: the question stays, and the word becomes plain text.
        val lesson = read(trueFalse, words = wordsWithBroken("w_ma"))
        assertEquals(listOf("e09"), lesson.ids())
        assertNull(lesson.words["w_ma"])
        val tokens = (lesson.exercises.single() as TrueFalseExercise).context!!.lines[0].tokens
        assertEquals(SentenceToken("吗", wordId = null), tokens[3])
        val message = "dropped word: id=w_ma missing=meaning"
        assertEquals(listOf(LogEntry(LogLevel.WARN, "api", message)), logger.entries)
        // Asked about: the question goes with it.
        assertSkipped("asked word", CHOOSE_MEANING[1], OmitReason.INVALID_CONTENT, wordsWithBroken("w_laoshi"))
    }

    @Test
    fun badPathOfLookedUpWord_keepsQuestion() {
        // w_ma is in the dialogue of the question, but the question does not ask about it.
        val words = WORDS.filterNot { it["id"] == JsonPrimitive("w_ma") } + word("w_ma", "吗", BAD_PATH)
        val lesson = read(trueFalse, words = words)
        assertEquals(listOf("e09"), lesson.ids())
        assertEquals(emptyList<SkippedExercise>(), lesson.skipped)
        val word = lesson.words["w_ma"]
        assertNotNull("the word can still be looked up", word)
        assertEquals("吗", word?.hanzi)
        assertNull(word?.audio)
        assertNotNull("other words keep their audio", lesson.words["w_wo"]?.audio)
        val exercise = lesson.exercises.single() as TrueFalseExercise
        assertTrue(exercise.context!!.lines[0].tokens.any { it.wordId == "w_ma" })
    }

    private fun strings(vararg values: String) = JsonArray(values.map { JsonPrimitive(it) })

    private fun JsonObject.changeOption(index: Int, change: (JsonObject) -> JsonObject) = change("payload") { payload ->
        val options = payload.getValue("options").jsonArray.map { it.jsonObject }
        val changed = options.mapIndexed { i, option -> if (i == index) change(option) else option }
        payload.with("options", JsonArray(changed))
    }

    private companion object {
        /** The hash has 7 digits, `AssetPath` needs 8. */
        const val BAD_PATH = "audio/x.a1b2c3d.mp3"
    }
}
```

| Test | Câu khẳng định |
| --- | --- |
| `contractLesson_isRead` | `id` `hsk1-u01-l01`, `version` 3, `title` "Xin chào", `passScore` 80.0, `newWordIds` `[w_nihao]`; từ có `hanzi` 你好, hai âm tiết, âm hai là `initialSound` `h`, `finalSound` `ao`, `tone` 3, Hán Việt "nhĩ hảo" với `sameMeaning` sai, `audio` là `AssetPath("audio/w_nihao.a1b2c3d4.mp3")`; một phần `immediate` có câu `e01`, kiểu `Listen`, `answerId` `a`, lựa chọn `b` có `whyWrong`; `skipped` rỗng, log rỗng |
| `contractCardsAndTrueFalse_areRead` | `e01`: `WordCard` có từ `w_dongxi` và hình, `isScored` sai. `e03`: `SentenceCard` bốn mảnh, mảnh cuối `？` có `wordId` `null`, nghĩa "Đây là cái gì?". `e09`: hai lượt thoại người nói A, B, câu cần xét là `Statement.Vietnamese("B là giáo viên.")`, `answer` sai, `isScored` đúng |
| `cardAndTrueFalse_optionalParts` | `image` là `null` và `context` là `null` thì đọc ra `null`; `statement` có `tokens` thì ra `Statement.Chinese`; `e09` và `e03` với `wordIds` rỗng vẫn đọc được |
| `contractChooseMeaning_readsThreePromptModes` | `e06` là `Hanzi` với nhãn `Meaning("đồ vật")`; `e15` là `Listen` với `hanzi` 老师; `e16` là `Text("sách")` với nhãn `Hanzi("书", "shū")` |
| `toneOutsideContract_dropsTheWord` | Bài chỉ có câu `e09`, `w_ma` lần lượt có `tone` 0, 6, -1, âm tiết thứ hai có `tone` 6, `syllables` rỗng, `pinyin` trắng, `hanzi` trắng: câu `e09` còn, `skipped` rỗng, `words["w_ma"]` là `null`, `tokens[3]` là `SentenceToken("吗", wordId = null)`, log đúng một dòng WARN `dropped word: id=w_ma`, `error` là `null`. `w_laoshi` có `tone` 0: câu `e15` hỏi nó là `INVALID_CONTENT`. Đối chứng: `tone` 1 tới 5 thì `w_ma` còn, âm tiết giữ đúng số, `tokens[3].wordId` là `w_ma`, không có log |
| `unknownFields_areIgnored` | Thêm `"later": {"a": [1]}` vào bài, từ, phần, câu, `prompt`, `payload` và lựa chọn: đọc ra đúng bằng `Lesson` khi không thêm |
| `questionWithoutUsableId_isSkippedWithoutId` | Câu thiếu `id`, và câu thứ hai dùng lại `id` `e06`: câu `e06` đầu còn, `skipped` có hai phần tử `id` `null`, `INVALID_CONTENT` |
| `questionInNoSection_isInvalid` | `lesson(..., placed = listOf("e06"))` với `e06`, `e16`: chỉ còn `e06`; `skipped` đúng một phần tử, mã `e16`, `INVALID_CONTENT` |
| `idWithoutQuestion_isInvalid` | `lesson(..., placed = listOf("e99", "e06", " "))` với `e06`: còn `e06`; `skipped` có `SkippedExercise("e99", null, INVALID_CONTENT, scored = true)`, và mã trắng thành phần tử có `id` `null`; dòng log đầu là WARN `skipped question: id=e99 type=null reason=invalid_content` |
| `lessonWithoutAnyQuestion_isInvalid` | `lesson(emptyList())`: `Failure(InvalidResponse)`. Đối chứng: có `e06` thì đọc được |
| `noQuestionLeft_isStillSuccess` | Chỉ một câu dạng lạ: `Success`, `exercises` rỗng, `skipped` một phần tử |
| `typeOutsideSupportedTypes_isUnsupported` | Cùng bài `e06`, `e09`, truyền `setOf("choose_meaning")`: `e09` là `UNSUPPORTED_TYPE`. Truyền thêm `"match_pairs"` và đưa vào một câu dạng đó: cũng `UNSUPPORTED_TYPE`, vì chưa có phần đọc |
| `skippedQuestion_logsIdAndTypeOnly` | Câu `e15` hỏng vì thiếu `promptMode`: log đúng một dòng WARN, thẻ `api`, chữ `skipped question: id=e15 type=choose_meaning reason=invalid_content`, `error` là `null`. Câu có `id` dài 200 ký tự và thiếu `wordIds`: mã trong log còn 64 ký tự, cuối dòng có ` missing=wordIds` |
| `everyFeedbackCode_isRead` | `immediate`, `on_submit` ra đúng hằng, và danh sách của test trùng `SectionFeedback.entries` |
| `unreadableLesson_isInvalidAndLogsNoContent` | `LESSON` bỏ khóa `sections`, `"{"`, và `feedback` lạ: `Failure(InvalidResponse)`; mỗi lần một dòng ERROR `unreadable answer: lesson`, lần đầu có thêm ` missing=sections`, `error` là `null`. Đối chứng: `LESSON` nguyên vẹn đọc được |

`ReadPathTest`:

- `contractPath_isRead`: so cả `LearningPath` với model dựng tay (đủ `state`, `lockReason`, `bestScore` 83.3 và `null`, `mainTones` 2; 2, 5; 1, 2, 2), và không có dòng log nào.
- `everyCode_isRead`: lặp mọi mã bằng chuỗi của hợp đồng, viết tay trong test: bốn `state` của chặng, năm `state` của bài, hai `access`, ba `lockReason` và `"maintenance"` ra `LockReason.OTHER`. Mỗi bảng so với `entries` của enum, nên thêm hằng mà quên test thì đỏ.
- `noCurrentUnitOrLesson_isRead`: `currentLessonId` là `null`, rồi cả `currentUnitId` cũng `null`.
- `missingNullableField_isInvalid`: lần lượt bỏ khóa `currentUnitId`, `currentLessonId`, `lockReason`, `bestScore`, đều `InvalidResponse`.
- `unknownState_isInvalid`: `state` lạ của chặng, của bài, `access` lạ, đều `InvalidResponse`.
- `unusableTones_leaveTheLessonWithoutTones`: đổi `mainTones` của bài cuối, mỗi ca một bộ đọc mới: thiếu khóa, `null`, `[]`, `[1, 0, 2]`, `[1, 6, 2]`, `[1, null, 2]`, `[1, 2.5, 2]`, `[1, "2", 2]`, `[1, [2], 2]`, `"122"`, `{}`. Mỗi ca: cả `LearningPath` bằng bản của mẫu, chỉ khác `mainTones` của bài cuối là rỗng (hai bài kia giữ thanh), và log đúng một dòng WARN, thẻ `api`, chữ `lessons without tones: count=1 first=hsk1-u02-l04`. Đối chứng: `[1, 2, 3, 4, 5]` đọc ra đủ năm số, không có log.
- `manyLessonsWithoutTones_logOneLine`: mỗi ca một bộ đọc mới, lộ trình đọc được và log đúng một dòng WARN, thẻ `api`. Hai bài cuối của mẫu thiếu khóa `mainTones`: `lessons without tones: count=2 first=hsk1-u02-l03`. Khóa đó lặp lại hai lần trong `courses`: `count=4`, cùng `first`. Bài cuối thiếu khóa và có mã dài 200 ký tự: `count=1`, `first` là 64 ký tự đầu của mã.

`ContractCodesTest.sentCodes_matchContract`: `code` của `AttemptOutcome` và `OmitReason` so với chuỗi ở mục 5 của hợp đồng.

`ReadReceiptTest`:

- `contractReceipt_isRead`: bảy lần trả lời `Recorded`, điểm 80.0, đạt, bài sau `hsk1-u02-l04` không khóa, chuỗi 6 ngày có tăng, năm ngày học mà ngày cuối là `LocalDate.of(2027, 1, 1)`, 12 phút, 12 từ.
- `everyStatus_isRead`: ba trạng thái; `rejected` có `errorCode` `unknown_exercise`, và một `rejected` không có mã thì `Rejected(null)`.
- `unknownStatus_leavesAttemptOut`: `status` lạ và thiếu `status` không có trong `attempts`; lần trả lời khác và `lessonResult` vẫn đọc được.
- `lessonResultNull_isRead`: `Success` với `lessonResult` `null`.
- `scoreNull_keepsPassed`: chạy với `passed` đúng rồi sai; `score` là `null`, `passed` giữ đúng giá trị.
- `nextLesson_nullOrLocked`: `nextLesson` là `null` thì `lessonResult` vẫn có; `access` và `lockReason` là `premium` thì ra đúng hai hằng.
- `missingNullableField_isInvalid`: lần lượt bỏ khóa `lessonResult`, `score`, `nextLesson`, `nextLesson.lockReason`, đều `InvalidResponse`.
- `badDate_isInvalid`: `studiedDatesThisWeek` là `["hôm qua"]` thì `InvalidResponse`, không ném lỗi ra ngoài.

`NoServerRepositoriesTest.everyCall_failsWithNoServer`: gọi cả ba hàm trong `runTest`, mỗi hàm trả `ApiResult.Failure(ApiError.NoServer)`.

`ApiBindingsSourceTest.kt`:

```kotlin
package com.vglstudio.tuthanh

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every repository of :core:api has a Hilt binding in both flavors (ADR-1001). Production is not built on CI, so a
 * missing one would only show when a release is built. The working directory of a unit test is the module directory.
 */
class ApiBindingsSourceTest {
    private fun kotlinSources(folder: String): String = File(folder).walkTopDown()
        .filter { it.isFile && it.extension == "kt" }
        .joinToString("\n") { it.readText() }

    @Test
    fun everyRepository_isBoundInBothFlavors() {
        val repositories = Regex("(?m)^interface (\\w+Repository)\\b")
            .findAll(kotlinSources("../core/api/src/main/kotlin"))
            .map { it.groupValues[1] }
            .toList()
        // Control: the scan finds the interfaces.
        assertTrue("found $repositories", repositories.containsAll(listOf("PathRepository", "LessonRepository")))
        listOf("staging", "production").forEach { flavor ->
            val sources = kotlinSources("src/$flavor/kotlin")
            repositories.forEach { name ->
                val binding = Regex("fun \\w+\\([^)]*\\): $name\\b")
                assertTrue("src/$flavor has no binding for $name", binding.containsMatchIn(sources))
            }
        }
    }
}
```

Test này chỉ chứng minh có hàm khai binding, không thay được lần build production. Sửa riêng `app/src/production` thì Gradle trên máy dev có thể báo `UP-TO-DATE`: chạy với `--rerun`.

**Đột biến đối chứng.** Làm sau khi mọi test xanh. Mỗi lần một đột biến: đổi bằng công cụ sửa tệp, chạy `git diff --stat -- <tệp>`, chạy `./gradlew :core:api:testDebugUnitTest` (dòng cuối: `:app:testStagingDebugUnitTest --tests '*ApiBindingsSourceTest' --rerun`), rồi `git checkout -- <tệp>`. Các file mapper và DTO ở `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/json/`.

| Điều kiểm | Tệp | Chữ cũ | Chữ mới | Test phải đỏ |
| --- | --- | --- | --- | --- |
| Câu hỏng không làm hỏng bài | `LessonMapper.kt` | `skipped += skip(id, type, OmitReason.INVALID_CONTENT, writtenId, missingFields(e))` | `throw e` | `brokenQuestion_dropsOnlyThatQuestion` |
| Câu lạ không bị gộp với câu hỏng | `LessonMapper.kt` | `skipped += skip(id, type, OmitReason.UNSUPPORTED_TYPE, writtenId)` | `skipped += skip(id, type, OmitReason.INVALID_CONTENT, writtenId)` | `unknownType_dropsOnlyThatQuestion` |
| Xét `promptMode`, `kind` trước phần còn lại | `ExerciseMapper.kt` | Dòng `checkKnown(type, ...)` đầu hàm `map` | Chuyển xuống ngay sau dòng `dto.wordIds.forEach { askedWord(it) }` | `unknownPromptModeOrBlockKind_isUnsupported` |
| Từ hỏng không làm hỏng bài | `LessonMapper.kt` | `logger.warn(API_LOG_TAG, "dropped word: id=${element.text("id").forLog()}${missingFields(e)}")` | `throw e` | `brokenWord_isDroppedAndLoggedById` |
| Thanh ngoài 1 tới 5 là từ hỏng | `LessonMapper.kt` | `require(dto.tone in 1..5) { "tone out of range" }` | xóa dòng | `toneOutsideContract_dropsTheWord` |
| Mã không có câu được ghi lại | `LessonMapper.kt` | `(placedIds - seenIds).forEach` | `emptySet<String>().forEach` | `idWithoutQuestion_isInvalid` |
| Bài không có câu nào là hỏng | `LessonMapper.kt` | `require(kept.isNotEmpty() \|\| skipped.isNotEmpty()) { "no question" }` | xóa dòng | `lessonWithoutAnyQuestion_isInvalid` |
| Thiếu `wordIds` là hỏng | `LessonDtos.kt` | `val wordIds: List<String>,` | `val wordIds: List<String> = emptyList(),` | `brokenQuestion_dropsOnlyThatQuestion` (true or false without word ids) |
| Chọn nghĩa phải hỏi một từ | `ExerciseMapper.kt` | `require(dto.wordIds.isNotEmpty()) { "no word" }` | xóa dòng | `brokenQuestion_dropsOnlyThatQuestion` (empty word ids) |
| Mã enum đúng hợp đồng | `core/api/src/main/kotlin/com/vglstudio/tuthanh/core/api/LearningPath.kt` | `"score_too_low"` | `"score_low"` | `ReadPathTest.everyCode_isRead` |
| Một thanh sai thì bỏ cả danh sách | `PathDtos.kt` | `return if (tones.size == items.size) tones else emptyList()` | `return tones` | `ReadPathTest.unusableTones_leaveTheLessonWithoutTones` |
| Một dòng log cho cả lộ trình | `PathDtos.kt` | `lessons.firstOrNull()?.let { first ->` | `lessons.forEach { first ->` | `ReadPathTest.manyLessonsWithoutTones_logOneLine` |
| Đường dẫn sai trong câu | `ExerciseMapper.kt` | `block.image?.let { AssetPath(it) }` | `block.image?.let { runCatching { AssetPath(it) }.getOrNull() }` | `badPathInQuestion_dropsThatQuestion` (card image) |
| Đường dẫn sai ở từ được hỏi | `ExerciseMapper.kt` | `requireNotNull(word.audio) { "word without audio" }` | xóa dòng | `badPathOfAskedWord_dropsQuestionsAskingIt` |
| Đường dẫn sai ở từ tra nghĩa chỉ mất file | `LessonMapper.kt` | `audio = audioOfWord(dto),` | `audio = dto.audio?.let { AssetPath(it) },` | `badPathOfLookedUpWord_keepsQuestion` |
| Thiếu `score` khác `score` `null` | `ReceiptDtos.kt` | `val score: Double?,` | `val score: Double? = null,` | `ReadReceiptTest.missingNullableField_isInvalid` |
| Đủ binding ở production | `app/src/production/kotlin/com/vglstudio/tuthanh/di/ProductionApiModule.kt` | `fun lessonRepository(): LessonRepository = NoServerLessonRepository()` | `fun lessonRepository(): NoServerLessonRepository = NoServerLessonRepository()` | `everyRepository_isBoundInBothFlavors` |

**Ngoại lệ viết test trước:** phần production build được. CI không build production, nên kiểm bằng lệnh ở mục 4.1 thay cho test. Khung ở bước 1 gồm model và interface thật vì chúng là kiểu mà test biên dịch theo.

### 4.1. Chạy thử

Chạy ngày 2027-01-02 trên máy dev (macOS), ở bản sao tách từ nhánh của T-001 (commit `3f9e713`, chưa merge). Các khối Kotlin và mẫu lộ trình chép bằng máy từ chính plan này, các mẫu JSON khác chép từ hợp đồng; test chỉ tả bằng bảng thì viết theo bảng.

| Việc | Lệnh | Kết quả |
| --- | --- | --- |
| Khung của bước 1 và test | `./gradlew :core:api:testDebugUnitTest` | 40 test, 39 đỏ vì khung trả `InvalidResponse`; chỉ `sentCodes_matchContract` xanh, đúng cột "Với khung" |
| Khung, binding | `./gradlew :app:testStagingDebugUnitTest --tests '*ApiBindingsSourceTest'` | Đỏ |
| Code đủ | Hai lệnh trên | Xanh, `:core:api` 40 test |
| 17 đột biến ở mục 4 | Như mục 4 | Mỗi đột biến đỏ đúng test ở cột cuối |
| Định dạng | `./gradlew :core:api:ktlintCheck :app:ktlintCheck` | Lần đầu đỏ, đã sửa code trong plan; sau đó qua |
| Staging | `./gradlew :app:assembleStagingDebug`, rồi `./gradlew :app:assembleStagingRelease` | Qua. Chưa ai gọi `ContractReader` nên bản release chưa chứng minh gì về R8 với lớp `@Serializable`; T-004 phải thử lại khi có nơi gọi |
| Đồ thị Hilt của production | `./gradlew :app:hiltJavaCompileProductionDebug -x processProductionDebugGoogleServices -PadmobAppId=ca-app-pub-3940256099942544~3347511713 -PadUnits=dummy=dummy -PassetsBaseUrl=https://example.invalid/ -PappsFlyerDevKey=dummy` | Qua, đồ thị sinh ra có `ProductionApiModule` |
| Cổng chất lượng | `scripts/check.sh` | Qua: 2562 test, 0 lỗi, ở bản chưa có luật âm tiết và chưa có `mainTones` |

Luật âm tiết (`readSyllables`, test `toneOutsideContract_dropsTheWord`) thêm sau lần chạy trọn trên. Với luật này đã chạy lại: test mới trên code cũ (đỏ ở ca `tone` 0, 37 test khác xanh), khung, code đủ của `:core:api`, đột biến xóa dòng kiểm thanh, `:core:api:ktlintCheck`. Chưa chạy lại 14 đột biến kia, các lệnh của `:app` và `scripts/check.sh`; luật chỉ đổi `LessonMapper.kt` và hai file test của `:core:api`.

`mainTones` thêm sau cùng, chạy ở bản sao có cả code của T-004 và T-018. Đã chạy: khung (39 test, 38 đỏ), code đủ, `:core:api:ktlintCheck`, đột biến "Một thanh sai thì bỏ cả danh sách", `:app:assembleStagingDebug`, `ApiBindingsSourceTest` và lệnh Hilt của production. Cách đọc thẳng (`val mainTones: List<Int> = emptyList()`, không kiểm) làm đúng một test đỏ là `unusableTones_leaveTheLessonWithoutTones`. Chưa chạy lại 15 đột biến kia, `:app:assembleStagingRelease` và `scripts/check.sh`.

Sau rà soát, dòng WARN của `mainTones` gộp thành một dòng cho cả lộ trình. Đã chạy lại ở cùng bản sao: trên code ghi mỗi bài một dòng, đúng hai test đỏ (`unusableTones_leaveTheLessonWithoutTones`, `manyLessonsWithoutTones_logOneLine`); khung (40 test, 39 đỏ), code đủ, `:core:api:ktlintCheck`, test của `:core:api-fake` (52 test, xanh), hai đột biến "Một thanh sai thì bỏ cả danh sách" và "Một dòng log cho cả lộ trình". Chưa chạy lại 15 đột biến kia, các lệnh của `:app` và `scripts/check.sh`.

Lệnh production chỉ biên dịch, dùng mã thử công khai của Google và giá trị giả trên dòng lệnh, không lưu gì vào repo. Chưa ai tiêm hai repository, nên lần qua này chứng minh module biên dịch được và nằm trong đồ thị, chưa chứng minh một ViewModel tiêm được.

Chưa thử: phần sửa hợp đồng ở bước 6 (chỉ là tài liệu), và build trên nhánh chính sau khi T-001 merge.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 7, module core dùng chung. Mức Cao, không tính tổng. Không chạm điểm 8: plan chỉ kiểm đường dẫn bằng `AssetPath` đã có, không đổi cách đặt tên.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | `:core:api` và `:app`, toàn bộ giao diện công khai mới |
| B. Độ rõ của yêu cầu | 1 | Hợp đồng có mẫu cho bài và kết quả; lộ trình chỉ có bảng nên AI viết mẫu, và vài chỗ hợp đồng chưa nói, plan chốt rồi ghi vào hợp đồng (mục 3.1, bước 4 và 6) |
| C. Khả năng kiểm chứng tự động | 1 | Mọi hành vi có unit test; riêng production build được phải chạy tay |
| D. Ảnh hưởng chéo | 2 | T-004, T-011, T-015, T-018 dựng trên các chữ ký này; `StagingApiModule` sẽ được T-004 sửa |
| E. Độ mới của kỹ thuật | 1 | `kotlinx.serialization` đã có trong dự án; giải mã từng phần tử `JsonElement` là biến thể nhỏ |
| **Tổng** | 8 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- **File dùng chung bị chạm:** chỉ `docs/research/lesson-contract.md`, thêm các đoạn ở bước 6; chữ đã có chỉ đổi hai dòng: dạng đường dẫn file ở mục 2, và dòng `mainHanzi`, `mainPinyin` của bảng ở mục 8.1. Không script, workflow hay test nào đọc file này.
- **Test quét mã nguồn có sẵn:** `app/src/test/kotlin/com/vglstudio/tuthanh/LocalRemoteValuesSourceSetTest.kt` và hai test `...SourceSetTest` cạnh nó quét `app/src/`, tìm ký hiệu của quảng cáo và Remote Config; hai Hilt module mới không có ký hiệu đó. `AppShellNoAdsSourceTest` của T-002 cũng vậy.
- **Task có thể chạy song song:** T-002, T-006, T-007 không sửa file nào ở mục 3.2.
- **Đề xuất thứ tự chạy:** sau T-001, trước T-004, T-011, T-015, T-018. T-018 merge trước hay sau T-004 đều được nhờ `StagingApiModule`.

## 7. Điều kiện dừng riêng

- Hợp đồng đã đổi so với bản mà mục 4 chép mẫu, và mẫu mới không khớp DTO: dừng, vì DTO phải theo hợp đồng.
- Phải đưa DTO hay lớp của thư viện JSON ra công khai mới làm được: dừng, vì trái ADR-1001, mục 2.
- Phải thêm thư viện hay sửa `build.gradle.kts` của `:app` để biên dịch được: dừng.

## 8. Câu hỏi cho người duyệt

1. Hợp đồng chưa có mẫu JSON cho lộ trình. Thêm mẫu ở bước 6 vào mục 8.1 của hợp đồng được không? Đề xuất: được; không có mẫu thì T-004 và backend mỗi bên đoán một kiểu. **Trả lời: có.**
2. Từ được hỏi mà không có `audio` (thiếu trường, không phải sai dạng) thì câu có bị bỏ không? Đề xuất: bỏ như đường dẫn sai. Mẫu từ nào của hợp đồng cũng có `audio`, và câu chọn nghĩa kiểu `text` lấy tiếng từ đó. **Trả lời: có.**
3. Đặt binding tạm ở `app/src/staging`, ngoài hai thư mục ở mục File chính của ticket? Đề xuất: có, để T-018 không phải chờ T-004. **Trả lời: có.**
4. Câu chọn nghĩa có từ hai đáp án trở lên trong `answer` thì coi là hỏng? Đề xuất: có, vì hợp đồng chỉ có mẫu một đáp án và chưa nói phải chọn đủ hay chọn một trong số đó. **Trả lời: có.**
5. Ô mốc bài trong thiết kế vẽ đường thanh từng âm tiết, mà `mainPinyin` là chuỗi liền. Thêm `mainTones` vào lộ trình? Đề xuất: có, backend phải gửi; thiếu hay sai thì app không vẽ đường thanh, không làm hỏng lộ trình. **Trả lời: có (AI theo ADR-1008, 2027-01-02).**

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-02.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-02, phiên bản plan 1

- **Kết quả:** đã merge (40669dc)
- **Nhánh, PR:** `claude/T-003-core-api`, PR #13
- **Đã làm:** model, interface và phần đọc JSON của `:core:api`; 29 file, đúng mục 3.2
- **Test viết trước:** 41 test mới ở 4f09b68, 40 đỏ đúng lý do; `sentCodes_matchContract` xanh sẵn với khung như plan ghi. Code ở caec485 không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2613 test, `:app:assembleStagingRelease` và lệnh Hilt production của mục 4.1 qua; 17/17 đột biến đỏ
- **Lệch so với plan:** Không có
- **Việc còn lại:** `forLog` không bỏ ký tự xuống dòng; nơi gọi phải tự cắt `AttemptStatus.Rejected.errorCode` trước khi ghi log; CI không build production
- **Cần người xem:** Không có
