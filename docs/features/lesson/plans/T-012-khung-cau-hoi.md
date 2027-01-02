---
ticket: T-012
title: Module core:exercise, khung câu hỏi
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

# PLAN T-012: `:CORE:EXERCISE`: KHUNG CÂU HỎI

## 1. Tóm tắt

Thêm vào `:core:exercise` khung giao diện của mọi dạng bài: `QuestionFrame` (thanh trên và nút đáy ghim, câu hỏi cuộn ở giữa, bảng phản hồi), cách đăng ký dạng bài bằng `ExerciseType`, và các phần dùng lại cho T-013, T-014, T-021, T-022. Toàn bộ code, test và khung rỗng nằm trong plan, đã chạy thử (mục 4.1). Kiểm bằng 55 test, trong đó một dạng bài giả chạy trọn một câu, và chín ảnh chuẩn mới.

**Nền.** T-008 đã merge (`f96b4d1`). T-009 và T-011 chưa merge; lần chạy thử dùng code đúng từng byte như trong hai plan đó. Sau khi cả hai merge phải chạy lại mục 4 trên nhánh chính (mục 4.1, ý "Phải chạy lại").

## 2. Hiểu yêu cầu

Ticket thuộc lát 0, chưa trọn kịch bản nào. Tiêu chí lấy từ phạm vi và định nghĩa hoàn thành của ticket, cùng phần của KB-2, KB-3, KB-4, KB-43 thuộc về khung:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| DOD-1 | Một dạng bài giả chạy trọn: chọn, kiểm tra, sai, làm lại, đúng, tiếp tục | Chạy với `LessonRun` thật của T-011, không giả phần xử lý |
| DOD-2 | Danh sách dạng bài app hiểu khớp các dạng đã đăng ký | `ExerciseTypeRegistry.supportedTypes`, T-015 truyền vào `loadLesson` |
| DOD-3 | Bấm hai lần liền ở "Kiểm tra" và "Tiếp tục" | Lần chạm thứ hai không đóng bảng, không trôi thẻ |
| DOD-4 | Xoay máy giữ câu, lựa chọn và bảng đang mở | Câu và bảng do `LessonRun` giữ; khung chỉ giữ phần đang chọn |
| DOD-5 | Ở 360 x 640, chữ 200%, nút chính không bị che | Cả lúc đang chọn lẫn lúc bảng mở, thêm khung xoay ngang |
| KB-2 | Luôn thấy nút thoát, tiến độ, số câu; chưa chọn thì "Kiểm tra" mờ; đổi lựa chọn bao nhiêu lần cũng được | Chọn chưa phải là trả lời |
| KB-3 | Bảng khi đúng: Hán Việt, cảnh báo lệch nghĩa, giải thích, ghi rõ của từ nào khi có từ hai từ trở lên có Hán Việt | Dùng `HanVietNote` của T-009, tham số `word` |
| KB-4 | Sai lần đầu: nói vì sao sai, không nói đáp án. Sai lần cuối: đáp án, lựa chọn của mình, giải thích. Không có lời giải thích thì bỏ dòng | Sai lần đầu cũng không hiện Hán Việt và lời giải thích chung, vì cả hai có thể lộ đáp án |
| KB-43 | Bảng hiện thì trình đọc màn hình tự đọc đúng hay sai rồi lời giải thích; chữ Hán đọc bằng giọng tiếng Trung; xoay ngang vẫn cuộn và bấm được | Phần của khung; nội dung từng dạng ở T-013, T-014, T-022 |

Thiết kế tham chiếu: `features/lesson/design/context/LessonScreen_correct_light.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_light.md`; `features/lesson/design/README.md`, mục 2.1, 2.3 và 6.

ADR liên quan: ADR-0001, ADR-0008, ADR-0020, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write. Gói mới `com.vglstudio.tuthanh.core.exercise.question`, cạnh gói `run` của T-011. Không sửa `build.gradle.kts`: T-001 đã khai đủ phụ thuộc, Hilt và Roborazzi.

**Cách các phần nối với nhau.**

- `QuestionFrame` nhận thẳng `LessonStage.Asking` và `LessonProgress` của T-011, trả ra `QuestionAction` (`Check`, `Retry`, `Next`). Mỗi hành động mang mã của câu mà nút được vẽ cho, như plan T-011 yêu cầu. `LessonRun.retry()` không nhận mã, nơi gọi bỏ qua mã đó.
- Mỗi dạng bài cài `ExerciseType<E>` trong một file riêng và tự gắn bằng `@Binds @IntoSet` ngay trong file đó, nên thêm dạng mới không chạm file của dạng khác. `@Multibinds` để app dựng được khi chưa có dạng nào. Hai dạng cùng `type` thì báo lỗi ngay khi tạo `ExerciseTypeRegistry`.
- Luật theo dạng câu vẫn ở `ExerciseRules.kt` của T-011; `ExerciseType` chỉ lo giao diện và chữ của bảng (`rightAnswer`, `whyWrong`).

**Quyết định đã chọn.**

- **Chặn bấm hai lần: 500 ms**, tính từ lúc câu, lần làm hay bảng phản hồi đổi. Android coi hai lần chạm cách nhau tới 300 ms là chạm đúp; phần còn lại dành cho chính lần chạm và khung hình vẽ thay đổi. Nút không mờ đi trong lúc chặn. Dùng `delay` trong `LaunchedEffect` nên đồng hồ của test Compose điều khiển được.
- **Phần đang chọn** giữ bằng `rememberSaveable`, lưu kèm mã câu và lần làm. Khôi phục vào câu khác thì bỏ.
- **Tự đọc bảng:** một vùng `liveRegion = Polite` luôn có trong cây, rỗng khi chưa có bảng. Android chỉ đọc phần thêm vào một vùng đã biết từ trước, mà node cỡ 0 thì Android không biết. Vì vậy vùng rỗng cao 1 px, nằm đè lên lề dưới nút, không chiếm chỗ. Không dùng nút thông báo ẩn vì trình đọc gặp chữ hai lần; không dùng `paneTitle` vì nó là `String`, mất ngôn ngữ của chữ Hán; không dùng `announceForAccessibility` vì đã lỗi thời.
- **Bảng cao nhất 2/3** phần dưới thanh trên, để câu hỏi luôn còn chỗ cuộn. Ở khung thiết kế bảng chỉ chiếm khoảng 37%, nên không đổi gì.
- **Sai lần cuối mà câu không có `explanation`** thì hiện lời giải thích riêng của lựa chọn đã chọn. Không có cả hai thì bỏ dòng.
- **Hán Việt của từ nào:** một khối cho mỗi từ có Hán Việt, theo thứ tự `wordIds`. Chỉ khi có từ hai khối mới truyền `word` cho `HanVietNote`. Câu hai từ mà một từ có Hán Việt thì không ghi tên từ. Plan T-009 đã có tham số `word`, nên không phải sửa plan T-009.
- **Chữ Hán trong chữ của bài:** `withChinese` tự tìm đoạn chữ Hán, gắn phông và ngôn ngữ zh-Hans. Trong thân bảng dùng cỡ `hanziInline`, trong tiêu đề giữ cỡ của tiêu đề. Dấu câu toàn khổ đứng sau chữ Hán đi cùng đoạn đó.
- `QuestionAudio` là chỗ nối cho T-021; ở ticket này mặc định là `None`, không có loa nào.
- **Hình và file của bài:** `QuestionFrame` nhận `files: LessonFilesState` của T-011, `Question.imageOf(path)` trả file hình khi đã tải xong, không thì `null`. Truyền cả trạng thái, không truyền một hàm `(AssetPath) -> File?`: trạng thái là giá trị không đổi, có giá trị mới thì Compose vẽ lại, còn một hàm đọc `StateFlow.value` sẽ đứng ở hình cũ. T-021 cũng cần chính trạng thái này cho `isBlocked` và `canSkip`. Mặc định là chưa có file nào.
- **Từ bị ghi hai lần trong `wordIds`** chỉ giải thích Hán Việt một lần, và không tính là hai từ.

**Khác thiết kế, biết trước, không phải lỗi của task này:**

1. Không có nút cờ báo lỗi ở tiêu đề bảng (KB-7, lát sau).
2. Phần đã qua của thanh tiến độ dài hơn một ít và có khấc; T-010 sửa `ProgressBar`. T-010 đã merge (như thứ tự ở `RUN-20270102-03`) thì không còn khác biệt này, và cả chín ảnh phải có thanh mới.
3. Pinyin trong lời giải thích ("dōngxi") vẽ bằng `bodyMedium`, thiết kế dùng `pinyinSmall`: dữ liệu không đánh dấu đoạn nào là pinyin.
4. Chữ Hán lớn cao hơn khoảng 7 px ảnh so với ảnh thiết kế; đây là hình của T-008.

**Số đo và nguồn** (`design/context/`, mục 3 của mỗi file):

| Phần | Giá trị | Nguồn |
| --- | --- | --- |
| Nút đáy, mọi trạng thái | 16,807, rộng 379, cao 52 | `LessonScreen_choose-meaning_light.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_light.md` |
| Tiêu đề câu | y = 84 | 80 cộng đệm trên 4, `LessonScreen_wrong-final_light.md` |
| Tiêu đề bảng, sai lần cuối | y = 609, test cho sai số 2 | `LessonScreen_wrong-final_light.md`. Dòng cuối của thiết kế cao 22, dòng của code có thể thấp hơn (plan T-009, mục 3.1) |
| Bảng, sai lần đầu | cao 184, cộng 24 của thanh điều hướng | `LessonScreen_wrong-first_light.md` |
| Bảng, không có giải thích | cao 128, cộng 24 | Plan T-009, mục 3.1: 184 trừ 40 của câu chữ và 16 khoảng cách |

**Chữ hiển thị.** Năm khóa theo `design/README.md`, mục 2.1. `exercise_feedback_correct` và `exercise_answer_wrong_description` dùng lại của `:core:designsystem`.

`core/exercise/src/main/res/values/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Keys are those of docs/features/lesson/design/README.md. Texts of single components are in :core:designsystem. -->
    <string name="exercise_action_check">Check</string>
    <string name="exercise_action_continue">Continue</string>
    <string name="exercise_action_retry">Try again</string>
    <string name="exercise_feedback_wrong_first">Not quite, try again</string>
    <string name="exercise_feedback_wrong_final">Not quite. Answer: %1$s</string>
</resources>
```

`core/exercise/src/main/res/values-vi/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_action_check">Kiểm tra</string>
    <string name="exercise_action_continue">Tiếp tục</string>
    <string name="exercise_action_retry">Làm lại</string>
    <string name="exercise_feedback_wrong_first">Chưa đúng, thử lại nhé</string>
    <string name="exercise_feedback_wrong_final">Chưa đúng. Đáp án: %1$s</string>
</resources>
```

**Đăng ký dạng bài.**

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.Exercise

/**
 * How one type of question looks. Each type is one file of its own, added to the app with `@Binds @IntoSet`, so a new
 * type never touches the file of another one. What is right, which files a question needs and whether it has a second
 * try are rules, not looks: they are in `ExerciseRules.kt`.
 */
interface ExerciseType<E : Exercise> {
    /** One of `ExerciseTypes`. Questions of this type are always an [E]. */
    val type: String

    /**
     * The question, without the bar above it and the main button below it. Its parts go under each other in a column
     * that scrolls and sets the space between them.
     */
    @Composable
    fun Content(question: Question<E>)

    /**
     * The right answer in words, for "Đáp án: ..." after the last wrong try. Chinese needs no mark here. Null for a
     * type that has no single answer: then the panel only says that the answer is wrong.
     */
    @Composable
    fun rightAnswer(exercise: E): String? = null

    /** Why [answer] is wrong, without telling the right one. Null when the lesson does not say. */
    fun whyWrong(exercise: E, answer: List<String>): String? = null
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseTypeRegistry.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Stable
import com.vglstudio.tuthanh.core.api.Exercise
import javax.inject.Inject

/** Every type of question this app version can show. */
@Stable
class ExerciseTypeRegistry @Inject constructor(types: Set<@JvmSuppressWildcards ExerciseType<*>>) {
    private val byType = types.associateBy { it.type }

    /** What to ask `LessonRepository.loadLesson` for. Any other question then comes back as skipped. */
    val supportedTypes: Set<String> = byType.keys

    init {
        require(byType.size == types.size) { "Two looks for one type of question: ${types.map { it.type }}" }
    }

    /** [exercise] comes from a lesson loaded with [supportedTypes], so its type is always here. */
    @Suppress("UNCHECKED_CAST") // ExerciseType.type promises the class of its questions.
    internal fun of(exercise: Exercise): ExerciseType<Exercise> =
        byType.getValue(exercise.type) as ExerciseType<Exercise>
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/di/ExerciseTypesModule.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.di

import com.vglstudio.tuthanh.core.exercise.question.ExerciseType
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/** Declares the set, so the app also builds without a single type. Each type binds itself next to its own code. */
@Module
@InstallIn(SingletonComponent::class)
internal interface ExerciseTypesModule {
    @Multibinds
    fun exerciseTypes(): Set<ExerciseType<*>>
}
```

**Câu hỏi và phần dùng lại.**

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Question.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.isRight
import java.io.File

/** One question as it is on screen now, for the look of its type. */
data class Question<out E : Exercise>(
    val exercise: E,
    /** Every word of the lesson by id. */
    val words: Map<String, Word>,
    /** In the order to show. */
    val optionIds: List<String>,
    /** What the learner has chosen. Once there is [feedback] it is what was checked. */
    val chosen: List<String>,
    /** Null while the learner can still choose. */
    val feedback: AnswerFeedback?,
    /**
     * What the learner chose with the switch. Also true when the question has no switch because its pinyin is the
     * answer: a type that asks for the reading must keep the pinyin back itself until the question [isOver].
     */
    val showPinyin: Boolean,
    val audio: QuestionAudio,
    /** The files of the lesson as they are now. */
    val files: LessonFilesState,
    /** Replaces [chosen]. Choosing is not answering: that is the main button. */
    val onChoose: (List<String>) -> Unit,
) {
    /** No try is left, so the question may show everything it kept back. */
    val isOver: Boolean
        get() = feedback == AnswerFeedback.CORRECT || feedback == AnswerFeedback.WRONG_FINAL

    /** Null until the picture is here. The question is drawn again when that changes. */
    fun imageOf(path: AssetPath): File? = (files.of(path) as? FileState.Ready)?.file
}

/** How to draw one option. After a first wrong try the right one looks like any other. */
internal fun Question<*>.stateOf(optionId: String): AnswerState {
    val isChosen = optionId in chosen
    return when {
        feedback == null -> if (isChosen) AnswerState.Selected else AnswerState.Default
        isChosen -> if (feedback == AnswerFeedback.CORRECT) AnswerState.Correct else AnswerState.Wrong
        !isOver -> AnswerState.Default
        exercise.isRight(listOf(optionId)) -> AnswerState.Solution
        else -> AnswerState.Faded
    }
}

/** What the main button asks for. Each names the question the button was drawn for, see `LessonRun`. */
sealed interface QuestionAction {
    val exerciseId: String

    data class Check(override val exerciseId: String, val answer: List<String>) : QuestionAction

    data class Retry(override val exerciseId: String) : QuestionAction

    data class Next(override val exerciseId: String) : QuestionAction
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself.
 *
 * [stateOf] is called while drawing but is no composable. Read it from Compose state (`mutableStateOf`), or give the
 * frame a new [QuestionAudio] for each change. With `StateFlow.value` the button would keep its old state.
 */
interface QuestionAudio {
    /** Null when there is nothing to offer: then no button shows. */
    fun stateOf(sound: Sound): AudioButtonState?

    /** Plays, stops or loads again, depending on the state. */
    fun onTap(sound: Sound)

    /** A question without sound. */
    object None : QuestionAudio {
        override fun stateOf(sound: Sound): AudioButtonState? = null

        override fun onTap(sound: Sound) = Unit
    }
}

/** [name] says what is heard, for screen readers. */
@Composable
internal fun SoundButton(audio: QuestionAudio, sound: Sound, name: String, modifier: Modifier = Modifier) {
    val state = audio.stateOf(sound) ?: return
    AudioButton(state = state, onClick = { audio.onTap(sound) }, modifier = modifier, contentDescription = name)
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** What to do in this question. Chinese in [text] is drawn and read as Chinese. */
@Composable
internal fun QuestionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = withChinese(text),
        modifier = modifier.padding(top = Spacing.xs).semantics { heading() },
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleMedium,
    )
}

/** The options of a question with one answer. They take no taps while feedback shows. */
@Composable
internal fun AnswerOptions(
    question: Question<*>,
    modifier: Modifier = Modifier,
    option: @Composable (optionId: String) -> Unit,
) {
    Column(modifier = modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        question.optionIds.forEach { optionId ->
            key(optionId) {
                AnswerOption(
                    state = question.stateOf(optionId),
                    onClick = { question.onChoose(listOf(optionId)) },
                    enabled = question.feedback == null,
                ) {
                    option(optionId)
                }
            }
        }
    }
}

internal val Word.toneSyllables: List<ToneSyllable>
    get() = syllables.map { ToneSyllable(hanzi = it.hanzi, pinyin = it.pinyin, tone = Tone.of(it.tone)) }
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChineseInText.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.TextUnit
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme

/**
 * Lesson text in which every run of Chinese has the Chinese font and language, so a screen reader changes its voice
 * for it. The language has to be on the characters themselves. [inlineSize] draws the characters at the size the
 * design has for a line of body text; without it they are as large as the text around them, as in a title.
 */
@Composable
@ReadOnlyComposable
internal fun withChinese(text: String, inlineSize: Boolean = false): AnnotatedString {
    val style = AppTheme.textStyles.hanziInline.toSpanStyle()
    return markChinese(text, if (inlineSize) style else style.copy(fontSize = TextUnit.Unspecified))
}

/** Puts [style] on each run of Chinese characters, with the Chinese punctuation that follows them. */
internal fun markChinese(text: String, style: SpanStyle): AnnotatedString = buildAnnotatedString {
    append(text)
    var start = -1
    var index = 0
    while (index < text.length) {
        val code = text.codePointAt(index)
        val belongs = Character.isIdeographic(code) || (start >= 0 && isChineseMark(code))
        if (belongs && start < 0) start = index
        if (!belongs && start >= 0) {
            addStyle(style, start, index)
            start = -1
        }
        index += Character.charCount(code)
    }
    if (start >= 0) addStyle(style, start, text.length)
}

/** 。、《》 and the wide forms ，！？： */
private fun isChineseMark(code: Int): Boolean = code in 0x3001..0x303F || code in 0xFF01..0xFF65
```

**Khung.**

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage

/**
 * The screen around every question: the bar on top and the main button stay in place, the question scrolls between
 * them, and the panel with the feedback takes the place of the button once an answer is checked.
 *
 * [stage] and [progress] come from `LessonRun`, [words] from the lesson. Only what is chosen and not checked yet is
 * kept here. Give each [QuestionAction] to the function of `LessonRun` with its name. [pinyinShown] is null when the
 * question must not offer the switch. [files] is the state of `LessonFiles`, collected: give the new one on each change.
 * [windowInsets] is the part of the window this screen must not draw content in.
 */
@Composable
fun QuestionFrame(
    stage: LessonStage.Asking,
    progress: LessonProgress,
    words: Map<String, Word>,
    types: ExerciseTypeRegistry,
    onAction: (QuestionAction) -> Unit,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    audio: QuestionAudio = QuestionAudio.None,
    files: LessonFilesState = LessonFilesState(),
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    val exercise = stage.exercise
    val type = types.of(exercise)
    var choice by rememberChoice(exercise.id, stage.tryNumber)
    val question = Question(
        exercise = exercise,
        words = words,
        optionIds = stage.optionIds,
        chosen = if (stage.feedback == null) choice else stage.answer,
        feedback = stage.feedback,
        showPinyin = pinyinShown ?: true,
        audio = audio,
        files = files,
        onChoose = { choice = it },
    )
    val sides = windowInsets.only(WindowInsetsSides.Horizontal)
    val top = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val bottom = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            LessonTopBar(
                current = progress.current,
                total = progress.total,
                onExit = onExit,
                pinyinShown = pinyinShown,
                onPinyinShownChange = onPinyinShownChange,
                modifier = Modifier.windowInsetsPadding(top),
            )
            Column(modifier = Modifier.weight(1f)) {
                // A new question starts at its top, and its look starts with nothing remembered from the one before.
                key(exercise.id) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(sides)
                            .padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        type.Content(question)
                    }
                }
                if (stage.feedback == null) {
                    MainButton(
                        question = question,
                        tryNumber = stage.tryNumber,
                        onAction = onAction,
                        modifier = Modifier
                            .windowInsetsPadding(bottom)
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    )
                }
                // Always here, also while empty: a screen reader only reads what is added to a live region it already
                // knows. It then reads the panel from its title on, in the order on screen.
                Box(
                    modifier = Modifier
                        .then(PanelHeight)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                ) {
                    stage.feedback?.let { feedback ->
                        FeedbackPanel(
                            question = question,
                            feedback = feedback,
                            type = type,
                            action = { MainButton(question, stage.tryNumber, onAction) },
                            windowInsets = bottom,
                        )
                    }
                }
            }
        }
    }
}

/** The next step of the question. Until an answer is checked that is "Kiểm tra", or "Tiếp tục" on a card. */
@Composable
private fun MainButton(
    question: Question<*>,
    tryNumber: Int,
    onAction: (QuestionAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val exerciseId = question.exercise.id
    val (text, action) = when {
        question.optionIds.isEmpty() || question.isOver ->
            R.string.exercise_action_continue to QuestionAction.Next(exerciseId)

        question.feedback == AnswerFeedback.WRONG_FIRST ->
            R.string.exercise_action_retry to QuestionAction.Retry(exerciseId)

        else -> R.string.exercise_action_check to QuestionAction.Check(exerciseId, question.chosen)
    }
    PrimaryButton(
        text = stringResource(text),
        onClick = guardedTap(exerciseId, tryNumber, question.feedback) { onAction(action) },
        modifier = modifier.fillMaxWidth(),
        enabled = action !is QuestionAction.Check || action.answer.isNotEmpty(),
    )
}

/**
 * At most [PANEL_MAX_SHARE] of the height there is, so the question never disappears behind a long explanation. An empty
 * panel takes no height either, but it keeps one pixel that lies over the margin of the button: Android does not know a
 * node without a size.
 */
private val PanelHeight = Modifier.layout { measurable, constraints ->
    val maxHeight = (constraints.maxHeight * PANEL_MAX_SHARE).toInt().coerceAtLeast(1)
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth, minHeight = 1, maxHeight = maxHeight),
    )
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** The panels of the design take less than half. Large text on a low screen needs the limit. */
private const val PANEL_MAX_SHARE = 2f / 3
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanel.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.BottomSheetPanel
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.exercise.R
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback

/** Right or wrong, and why. After a first wrong try it keeps back everything that would tell the right answer. */
@Composable
internal fun FeedbackPanel(
    question: Question<Exercise>,
    feedback: AnswerFeedback,
    type: ExerciseType<Exercise>,
    action: @Composable () -> Unit,
    windowInsets: WindowInsets,
    modifier: Modifier = Modifier,
) {
    val exercise = question.exercise
    val whyWrong = type.whyWrong(exercise, question.chosen)
    val explanation = when (feedback) {
        AnswerFeedback.CORRECT -> exercise.explanation
        AnswerFeedback.WRONG_FIRST -> whyWrong
        AnswerFeedback.WRONG_FINAL -> exercise.explanation ?: whyWrong
    }?.takeIf { it.isNotBlank() }
    val readings = if (question.isOver) {
        exercise.wordIds.distinct().mapNotNull { question.words[it]?.withReading() }
    } else {
        emptyList()
    }
    BottomSheetPanel(
        title = withChinese(feedbackTitle(feedback, type.rightAnswer(exercise))),
        correct = feedback == AnswerFeedback.CORRECT,
        action = action,
        modifier = modifier,
        windowInsets = windowInsets,
        body = if (explanation == null && readings.isEmpty()) {
            null
        } else {
            {
                readings.forEach { (word, reading) ->
                    HanVietNote(
                        reading = reading.reading,
                        misleadingMeaning = word.meaning.takeUnless { reading.sameMeaning },
                        note = reading.note?.let { withChinese(it, inlineSize = true) },
                        word = word.hanzi.takeIf { readings.size > 1 },
                    )
                }
                if (explanation != null) Text(withChinese(explanation, inlineSize = true))
            }
        },
    )
}

@Composable
private fun feedbackTitle(feedback: AnswerFeedback, rightAnswer: String?): String = when {
    feedback == AnswerFeedback.CORRECT -> stringResource(DesignR.string.exercise_feedback_correct)
    feedback == AnswerFeedback.WRONG_FIRST -> stringResource(R.string.exercise_feedback_wrong_first)
    rightAnswer == null -> stringResource(DesignR.string.exercise_answer_wrong_description)
    else -> stringResource(R.string.exercise_feedback_wrong_final, rightAnswer)
}

private fun Word.withReading(): Pair<Word, SinoVietnamese>? = sinoVietnamese?.let { this to it }
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Choice.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * What is chosen but not checked yet, empty at the start of every try. It outlives a turn of the device. Android may
 * also bring it back after it closed the app, when the lesson is at another question: then it is dropped.
 */
@Composable
internal fun rememberChoice(exerciseId: String, tryNumber: Int): MutableState<List<String>> =
    rememberSaveable(exerciseId, tryNumber, saver = choiceSaver(exerciseId, tryNumber)) {
        mutableStateOf(emptyList())
    }

private fun choiceSaver(exerciseId: String, tryNumber: Int): Saver<MutableState<List<String>>, ArrayList<String>> {
    val owner = listOf(exerciseId, tryNumber.toString())
    return Saver(
        save = { choice -> ArrayList(owner + choice.value) },
        restore = { saved ->
            if (saved.take(owner.size) == owner) mutableStateOf(saved.drop(owner.size)) else null
        },
    )
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.delay

/**
 * How long the main button ignores taps after what it does has changed. The buttons of a question follow each other
 * on the same spot, so the second half of a double tap would land on the next one. Android counts two taps up to
 * 300 ms apart as a double tap; the rest leaves room for the tap itself and for the frame that draws the change. It
 * is too short to notice: nobody reads the panel or a card within it.
 */
internal const val TAP_GUARD_MILLIS = 500L

/** [onTap], ignored for [TAP_GUARD_MILLIS] from the moment any of [meaning], what the button stands for, changes. */
@Composable
internal fun guardedTap(vararg meaning: Any?, onTap: () -> Unit): () -> Unit {
    val isOpen = remember(*meaning) { mutableStateOf(false) }
    LaunchedEffect(isOpen) {
        delay(TAP_GUARD_MILLIS)
        isOpen.value = true
    }
    val currentOnTap = rememberUpdatedState(onTap)
    return remember(isOpen) { { if (isOpen.value) currentOnTap.value() } }
}
```

**Trả lại khi có lỗi.** Task chỉ thêm file, chưa màn nào dùng: revert commit squash là đủ. Sau khi T-013 hay T-021 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/exercise/src/main/res/values-vi/strings.xml` | Chữ hiển thị tiếng Việt |
| Tạo | `core/exercise/src/main/res/values/strings.xml` | Chữ hiển thị tiếng Anh |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/di/ExerciseTypesModule.kt` | Hilt: tập các dạng bài |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChineseInText.kt` | `withChinese`, `markChinese` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Choice.kt` | Phần đang chọn, giữ khi xoay máy |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt` | `ExerciseType`, giao diện của một dạng bài |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseTypeRegistry.kt` | `ExerciseTypeRegistry`, danh sách dạng app hiểu |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanel.kt` | `FeedbackPanel` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Question.kt` | `Question`, `imageOf`, `stateOf`, `QuestionAction` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt` | `Sound`, `QuestionAudio`, `SoundButton` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt` | `QuestionFrame`, nút đáy, vùng tự đọc |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt` | `QuestionTitle`, `AnswerOptions`, `toneSyllables` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuard.kt` | Chặn bấm hai lần liền |
| Tạo | `core/exercise/src/test/resources/robolectric.properties` | `sdk=35`, như các module khác |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt` | Dạng bài giả, `RunningFrame`, `StillFrame` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChineseInTextTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseTypeRegistryTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanelTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/PanelSpeechTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameScreenshotTest.kt` | Chín ảnh chuẩn |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SmallScreenTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuardTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TurnDeviceTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_correct-two-words_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_correct_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_correct_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_wrong-final_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_wrong-final_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_wrong-final_small-large-text.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_wrong-final_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_wrong-first-no-reason_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_wrong-first_light.png` | Ảnh chuẩn mới |

Không sửa file có sẵn nào.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. `TurnDeviceTest` dùng `setContentView(ComposeView(...))` vì module không có `activity-compose`

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ. Không có bóng mờ nên không dự kiến lệch, nhưng chưa kiểm trên Linux.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong chín ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `core/exercise/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code, chép về `core/exercise/src/test/screenshots/<Tên>.png`. Chỉ làm khi đã mở ảnh `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

Không có: plan chỉ tạo file mới, không sửa hay xóa code Kotlin nào. `scripts/existing-tests.py` không tìm thấy file nguồn nào bị sửa hay xóa, nên không có test nào phải xem. Lần chạy thử cả module xác nhận 49 test của T-011 vẫn xanh.

## 4. Kiểm thử

Thứ tự làm:

1. Chắc rằng T-009 và T-011 đã có trên nhánh đang làm. Các bước dưới đây chính là lần chạy lại mục 4 trên code đã merge của chúng (mục 4.1); không cần ai chạy trước khi bắt đầu task.
2. Viết 10 file test, `robolectric.properties` và 8 file khung (cuối mục này). Chưa viết `TapGuard.kt`, `Choice.kt`, `FeedbackPanel.kt` và hai file chữ. Chạy lệnh test bên dưới, phải thấy 55 test, 46 đỏ, 9 xanh. Commit test gồm các file đó.
3. Viết 13 file của mục 3.1, đè lên khung. Chạy lại: 55 test xanh.
4. Ghi ảnh, mở xem cả chín ảnh, rồi chạy `scripts/check.sh`. Commit code gồm code, chữ và chín ảnh.

```bash
./gradlew :core:exercise:testDebugUnitTest --tests '*.question.*' --continue
./gradlew :core:exercise:ktlintCheck
```

Hai lệnh chạy riêng: `--tests` đi cùng `ktlintCheck` thì Gradle báo lỗi.

**Chín screenshot test xanh ở khung là bình thường.** `testDebugUnitTest` không so ảnh, và commit test chưa có ảnh chuẩn, nên cả chín test của `QuestionFrameScreenshotTest` xanh dù khung chưa vẽ gì. 46 test kia đỏ vì không tìm thấy node, vì khẳng định sai, hay vì khung báo `No look for intro yet`. Lỗi biên dịch không tính là đỏ đúng lý do.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| DOD-1 | Compose UI test | `QuestionFrameTest.question_goesFromChoosingToTheNextOne`, kiểm cả bốn hành động gửi ra; thẻ không cần trả lời ở `card_goesOnWithoutAnAnswer` |
| DOD-2 | Unit test | `ExerciseTypeRegistryTest.supportedTypes_areTheRegisteredOnes`, `question_isDrawnByItsType`, `twoLooksForOneType_stopTheApp` |
| Dạng bài lấy được hình, hình tải xong sau thì vẫn hiện | Compose UI test | `QuestionFrameTest.picture_showsOnceItsFileIsHere`: chưa tải, đang tải và lỗi thì không có hình; tải xong thì hiện khi thẻ vẫn đang mở |
| DOD-3 | Compose UI test | `TapGuardTest.doubleTapOnCheck_doesNotCloseThePanel`, `doubleTapOnCheck_afterAWrongAnswer_keepsTheReason`, `doubleTapOnContinue_doesNotPassTheNextCard`, `newQuestion_isGuardedFromTheStart`, `retry_guardsCheckAgain`: lần chạm thứ hai sau 400 ms bị bỏ, sau 600 ms thì nhận |
| DOD-4 | Compose UI test, dựng lại activity | `TurnDeviceTest.choice_staysAndCanBeChecked`, `openPanel_staysWithTheAnswer`, `choiceOfAnotherQuestion_isDropped` |
| DOD-5, KB-43 | Compose UI test 360 x 640, chữ 200% | `SmallScreenTest.choosing_everythingCanBeReached`, `wrongFirst_everythingCanBeReached`, `wrongFinal_everythingCanBeReached`, `correct_everythingCanBeReached`: nút hiện đủ, cao từ 52 dp, nằm trên thanh điều hướng; cuộn tới được mọi phần; không chữ nào bị cắt; câu hỏi còn ít nhất một phần ba chỗ |
| KB-43, xoay ngang | Compose UI test 640 x 360, chữ 200% | `SmallScreenTest.turned_everythingCanBeReached`, `nextQuestion_startsAtItsTop`; tai thỏ bên trái ở `QuestionFrameTest.everyPart_staysOutOfTheSideInset` |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi`, trạng thái nhiều nội dung nhất | `LessonScreen_wrong-final_small.png`, thêm bản chữ 200% `LessonScreen_wrong-final_small-large-text.png` |
| KB-2 | Compose UI test | `QuestionFrameTest.check_waitsForAChoiceThatCanStillChange`, `retry_startsWithNothingChosen`, `nextQuestion_startsWithNothingChosen`, `bar_leavesAndSwitchesPinyin` |
| KB-3 | Compose UI test | `FeedbackPanelTest.correct_explains`, `sameMeaning_onlyShowsTheReading`, `withoutReadingAndExplanation_onlySaysRight`, `twoWordsWithAReading_eachSaysWhoseItIs`, `twoWordsOneReading_namesNoWord`, `wordListedTwice_isExplainedOnce` |
| KB-4, sai lần đầu | Compose UI test | `FeedbackPanelTest.wrongFirst_saysWhyButNotTheAnswer`, `wrongFirst_withoutAReason_leavesNoGap`; `QuestionFrameTest.firstWrongTry_marksOnlyTheChoice` |
| KB-4, sai lần cuối | Compose UI test | `FeedbackPanelTest.wrongFinal_tellsTheAnswer`, `wrongFinal_withoutAnExplanation_saysWhyTheChoiceIsWrong`, `typeWithoutOneAnswer_onlySaysWrong`; `QuestionFrameTest.lastWrongTry_marksTheChoiceAndTheAnswer` |
| KB-43, tự đọc bảng | Compose UI test, bật trình đọc màn hình giả | `PanelSpeechTest.panel_isReadByItself`: Android nhận đúng một báo đổi từ vùng đã biết trước; bật tắt Pinyin thì không đọc lại |
| KB-43, chữ Hán đọc bằng giọng tiếng Trung | Compose UI test và unit test | `PanelSpeechTest.chineseInTheExplanation_hasItsLanguage`, `FeedbackPanelTest.chineseInTheTitleAndTheExplanation_isReadAsChinese`, ba test của `ChineseInTextTest` |
| Vị trí theo thiết kế | Compose UI test | `QuestionFrameTest.parts_areWhereTheDesignHasThem`, `checkButton_isWhereTheDesignHasIt` |
| Ảnh của khung và bảng | Screenshot test cùng tên ảnh thiết kế | `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`, vẽ bằng dạng bài giả |
| Ảnh thêm, thiết kế không vẽ | Screenshot test | `LessonScreen_wrong-first-no-reason_light` (`design/README.md`, mục 2.3), `LessonScreen_correct-two-words_light` |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở chín ảnh, so năm ảnh cùng tên với `design/screens/`. Khác biệt được phép ở mục 3.1 |
| Trình đọc màn hình thật | Kiểm tra thủ công (máy thật: TalkBack) | Chưa làm được ở task này vì chưa màn nào mở được khung. Khi có màn bài học: bảng có tự đọc không, đọc theo thứ tự nào, con trỏ đọc đi đâu khi nút "Kiểm tra" biến mất |

Các ảnh `LessonScreen_*` khác trong `design/screens/` là của ticket khác. Ngoài ra, công cụ so ảnh với thiết kế của dự án chỉ xem `feature/lesson`, không thấy ảnh của `:core:exercise`, nên task này so bằng mắt.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ chín ảnh mới được thêm:

```bash
./gradlew :core:exercise:recordRoborazziDebug :core:exercise:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
```

**Ngoại lệ viết test trước:** chín screenshot test nói trên. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung rỗng: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Đã thử 40 đột biến, 39 có test đỏ (mục 4.1). Phiên làm task chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi một chỗ bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Cột cuối là số test đỏ đã thấy và một test trong số đó. Riêng q30 cần ảnh chuẩn đã ghi và chạy bằng `:core:exercise:verifyRoborazziDebug :core:exercise:testDebugUnitTest`.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| q01, chạy lại | `TapGuard.kt` | `mutableStateOf(false)` | `mutableStateOf(true)` | 5, `TapGuardTest.newQuestion_isGuardedFromTheStart` |
| q02 | `TapGuard.kt` | `TAP_GUARD_MILLIS = 500L` | `TAP_GUARD_MILLIS = 300L` | 3, `TapGuardTest.doubleTapOnCheck_afterAWrongAnswer_keepsTheReason` |
| q03, chạy lại | `TapGuard.kt` | `remember(*meaning)` | `remember` | 1, `TapGuardTest.doubleTapOnContinue_doesNotPassTheNextCard` |
| q04 | `Choice.kt` | `rememberSaveable(exerciseId, tryNumber, saver = choiceSaver(exerciseId, tryNumber)) {` | `androidx.compose.runtime.remember(exerciseId, tryNumber) {` | 1, `TurnDeviceTest.choice_staysAndCanBeChecked` |
| q05, chạy lại | `Choice.kt` | `if (saved.take(owner.size) == owner) mutableStateOf(saved.drop(owner.size)) else null` | `mutableStateOf(saved.drop(owner.size))` | 1, `TurnDeviceTest.choiceOfAnotherQuestion_isDropped` |
| q06 | `Choice.kt` | `rememberSaveable(exerciseId, tryNumber, saver` | `rememberSaveable(saver` | 2, `QuestionFrameTest.retry_startsWithNothingChosen` |
| q07 | `Choice.kt` | `rememberSaveable(exerciseId, tryNumber, saver` | `rememberSaveable(exerciseId, saver` | 1, `QuestionFrameTest.retry_startsWithNothingChosen` |
| q08 | `QuestionFrame.kt` | `.semantics { liveRegion = LiveRegionMode.Polite }` | `.semantics {}` | 17, `FeedbackPanelTest.typeWithoutOneAnswer_onlySaysWrong` |
| q09, chạy lại | `QuestionFrame.kt` | `Box(` có `liveRegion` | `if (stage.feedback != null) Box(` | 1, `PanelSpeechTest.panel_isReadByItself` |
| q10, chạy lại | `QuestionFrame.kt` | `.verticalScroll(rememberScrollState())` | bỏ dòng | 9, `SmallScreenTest.correct_everythingCanBeReached` |
| q11, chạy lại | `QuestionFrame.kt` | `PANEL_MAX_SHARE = 2f / 3` | `PANEL_MAX_SHARE = 1f` | 3, `SmallScreenTest.correct_everythingCanBeReached` |
| q12, chạy lại | `QuestionFrame.kt` | `windowInsets = bottom` | `windowInsets = sides` | 8, `FeedbackPanelTest.withoutReadingAndExplanation_onlySaysRight` |
| q13 | `QuestionFrame.kt` | `.windowInsetsPadding(bottom)` | `.windowInsetsPadding(sides)` | 2, `QuestionFrameTest.checkButton_isWhereTheDesignHasIt` |
| q14 | `QuestionFrame.kt` | `.windowInsetsPadding(sides)` | bỏ dòng | 1, `QuestionFrameTest.everyPart_staysOutOfTheSideInset` |
| q15 | `QuestionFrame.kt` | `windowInsetsPadding(top)` | `windowInsetsPadding(sides)` | 4, `QuestionFrameTest.parts_areWhereTheDesignHasThem` |
| q16, chạy lại | `QuestionFrame.kt` | `key(exercise.id) {` | `key(Unit) {` | 1, `SmallScreenTest.nextQuestion_startsAtItsTop` |
| q17 | `QuestionFrame.kt` | `action !is QuestionAction.Check \|\| action.answer.isNotEmpty()` | `true` | 4, `QuestionFrameTest.check_waitsForAChoiceThatCanStillChange` |
| q18, chạy lại | `QuestionFrame.kt` | `if (stage.feedback == null) choice else stage.answer` | `choice` | 6, `FeedbackPanelTest.wrongFirst_saysWhyButNotTheAnswer` |
| q19, chạy lại | `FeedbackPanel.kt` | `AnswerFeedback.WRONG_FIRST -> whyWrong` | `AnswerFeedback.WRONG_FIRST -> exercise.explanation` | 6, `FeedbackPanelTest.wrongFirst_saysWhyButNotTheAnswer` |
| q20, chạy lại | `FeedbackPanel.kt` | `val readings = if (question.isOver) {` | `val readings = if (true) {` | 3, `FeedbackPanelTest.wrongFirst_saysWhyButNotTheAnswer` |
| q21 | `FeedbackPanel.kt` | `if (explanation == null && readings.isEmpty())` | `if (false)` | 2, `FeedbackPanelTest.withoutReadingAndExplanation_onlySaysRight` |
| q22 | `FeedbackPanel.kt` | `word.meaning.takeUnless { reading.sameMeaning }` | `word.meaning` | 2, `FeedbackPanelTest.sameMeaning_onlyShowsTheReading` |
| q23 | `FeedbackPanel.kt` | `exercise.explanation ?: whyWrong` | `exercise.explanation` | 1, `FeedbackPanelTest.wrongFinal_withoutAnExplanation_saysWhyTheChoiceIsWrong` |
| q24, chạy lại | `ChineseInText.kt` | `return markChinese(text, if` | `return if (text.isNotEmpty()) AnnotatedString(text) else markChinese(text, if` | 3, `FeedbackPanelTest.chineseInTheTitleAndTheExplanation_isReadAsChinese` |
| q25 | `ChineseInText.kt` | `(start >= 0 && isChineseMark(code))` | `false` | 1, `ChineseInTextTest.chinesePunctuation_goesWithTheCharactersBeforeIt` |
| q26 | `ChineseInText.kt` | `index += Character.charCount(code)` | `index++` | 1, `ChineseInTextTest.rareCharacter_isMarkedWhole` |
| q27, chạy lại | `Question.kt` | `!isOver -> AnswerState.Default` | bỏ dòng | 1, `QuestionFrameTest.firstWrongTry_marksOnlyTheChoice` |
| q28 | `QuestionParts.kt` | `enabled = question.feedback == null` | `enabled = true` | 2, `QuestionFrameTest.firstWrongTry_marksOnlyTheChoice` |
| q29 | `ExerciseTypeRegistry.kt` | `byType.size == types.size` | `true` | 1, `ExerciseTypeRegistryTest.twoLooksForOneType_stopTheApp` |
| q30 | `FeedbackPanel.kt` | `correct = feedback == AnswerFeedback.CORRECT` | `correct = true` | 6, `QuestionFrameScreenshotTest.wrongFirst_light` |
| q31 | `QuestionFrame.kt` | `question.optionIds.isEmpty() \|\| question.isOver` | `question.isOver` | 3, `QuestionFrameTest.card_goesOnWithoutAnAnswer` |
| q32 | `FeedbackPanel.kt` | `stringResource(R.string.exercise_feedback_wrong_final, rightAnswer)` | `stringResource(DesignR.string.exercise_answer_wrong_description)` | 4, `FeedbackPanelTest.wrongFinal_tellsTheAnswer` |
| q33, chạy lại | `QuestionFrame.kt` | `minHeight = 1,` | `minHeight = 0,` | 1, `PanelSpeechTest.panel_isReadByItself` |
| q34 | `QuestionFrame.kt` | `private val PanelHeight = Modifier.layout` | `private val PanelHeight get() = Modifier.layout` | không có, xem dưới |
| q35 | `FeedbackPanel.kt` | `readings.size > 1` | `readings.size > 0` | 5, `FeedbackPanelTest.correct_explains` |
| q36, chạy lại | `FeedbackPanel.kt` | `readings.size > 1` | `false` | 1, `FeedbackPanelTest.twoWordsWithAReading_eachSaysWhoseItIs` |
| q37 | `FeedbackPanel.kt` | `exercise.explanation ?: whyWrong` | `whyWrong ?: exercise.explanation` | 5, `FeedbackPanelTest.chineseInTheTitleAndTheExplanation_isReadAsChinese` |
| q38, chạy lại | `QuestionFrame.kt` | `files = files,` | `files = androidx.compose.runtime.remember { files },` | 1, `QuestionFrameTest.picture_showsOnceItsFileIsHere` |
| q39 | `QuestionFrame.kt` | `files = files,` | `files = LessonFilesState(),` | 1, `QuestionFrameTest.picture_showsOnceItsFileIsHere` |
| q40, chạy lại | `FeedbackPanel.kt` | `wordIds.distinct()` | `wordIds` | 1, `FeedbackPanelTest.wordListedTwice_isExplainedOnce` |

**q34 không bắt được, và không cần test.** Đột biến này tạo một `Modifier` mới mỗi lần vẽ thay vì dùng chung một giá trị. Lo ngại ban đầu là Android sẽ báo bảng đổi và đọc lại. Chạy thử thì Android không báo gì thêm, kể cả khi bật tắt Pinyin lúc bảng đang mở: hành vi không đổi, nên không có gì cho test bắt. Code giữ một giá trị chung chỉ vì gọn.

**Test.** Gốc: `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/`. `FrameFixture.kt` có dạng bài giả `FakeChoice`, `FakeCard` và hai cách dựng khung: `RunningFrame` chạy với `LessonRun` thật, `StillFrame` vẽ một trạng thái cố định. Test dùng `lessonOf`, `runOf`, `audioOf`, `card`, `LessonRun.asking` của `LessonRunFixture.kt` (T-011, không sửa).

`core/exercise/src/test/resources/robolectric.properties`:

```properties
sdk=35
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/** The word, options and texts of the design, `LessonScreen_wrong-first_light.md` and its neighbours. */
internal val thing = Word(
    id = "w_dongxi",
    hanzi = "东西",
    syllables = listOf(Syllable("东", "dōng", "d", "ong", 1), Syllable("西", "xi", "x", "i", 5)),
    meaning = "đồ vật",
    sinoVietnamese = SinoVietnamese("đông tây", note = null, sameMeaning = false),
    audio = audioOf("dongxi"),
    hskLevel = 1,
)

internal val teacher = Word(
    id = "w_laoshi",
    hanzi = "老师",
    syllables = listOf(Syllable("老", "lǎo", "l", "ao", 3), Syllable("师", "shī", "sh", "i", 1)),
    meaning = "thầy cô giáo",
    sinoVietnamese = SinoVietnamese("lão sư", note = null, sameMeaning = true),
    audio = null,
    hskLevel = 1,
)

internal const val RIGHT = "right"
internal const val WRONG = "wrong"
internal const val OTHER = "other"
internal const val WHY_WRONG = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác."
internal const val EXPLANATION = "Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật."

/** [OTHER] is wrong and the lesson does not say why. */
internal fun meaningOfThing(id: String = "q6", explanation: String? = EXPLANATION) = ChooseMeaningExercise(
    id = id,
    wordIds = listOf(thing.id),
    explanation = explanation,
    prompt = MeaningPrompt.Hanzi(thing.hanzi, audioOf("dongxi")),
    options = listOf(
        MeaningOption(RIGHT, OptionLabel.Meaning("đồ vật"), whyWrong = null),
        MeaningOption(WRONG, OptionLabel.Meaning("đông và tây"), whyWrong = WHY_WRONG),
        MeaningOption(OTHER, OptionLabel.Meaning("phía đông"), whyWrong = null),
    ),
    answerId = RIGHT,
)

/** Stands in for the type of T-014, close enough to compare the frame with the design. */
internal open class FakeChoice : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) {
        QuestionTitle("Từ này nghĩa là gì?")
        question.exercise.wordIds.mapNotNull { question.words[it] }.forEach { word ->
            ToneWordHeadline(
                syllables = word.toneSyllables,
                showPinyin = question.showPinyin,
                feedbackOpen = question.feedback != null,
                trailing = { word.audio?.let { SoundButton(question.audio, Sound(it), name = "Nghe") } },
            )
        }
        AnswerOptions(question) { Text(question.exercise.labelOf(it)) }
    }

    @Composable
    override fun rightAnswer(exercise: ChooseMeaningExercise): String? = exercise.labelOf(exercise.answerId)

    override fun whyWrong(exercise: ChooseMeaningExercise, answer: List<String>): String? =
        exercise.options.firstOrNull { it.id in answer }?.whyWrong
}

private fun ChooseMeaningExercise.labelOf(optionId: String): String =
    when (val label = options.first { it.id == optionId }.label) {
        is OptionLabel.Meaning -> label.text
        is OptionLabel.Hanzi -> label.hanzi
    }

internal class FakeCard : ExerciseType<IntroExercise> {
    override val type = ExerciseTypes.INTRO

    @Composable
    override fun Content(question: Question<IntroExercise>) {
        QuestionTitle("Thẻ ${question.exercise.id}")
        question.exercise.blocks.filterIsInstance<IntroBlock.WordCard>().forEach { card ->
            card.image?.let { question.imageOf(it) }?.let { Text("Hình ${it.name}") }
        }
    }
}

internal val fakeTypes = ExerciseTypeRegistry(setOf(FakeChoice(), FakeCard()))

internal object ReadyAudio : QuestionAudio {
    override fun stateOf(sound: Sound) = AudioButtonState.Idle

    override fun onTap(sound: Sound) = Unit
}

/** What the lesson screen does with a run. Every action is also kept in [actions]. */
@Composable
internal fun RunningFrame(
    run: LessonRun,
    words: Map<String, Word> = mapOf(thing.id to thing),
    actions: MutableList<QuestionAction> = mutableListOf(),
    fontScale: Float = 1f,
) {
    val state by run.state.collectAsState()
    val stage = state.stage as? LessonStage.Asking ?: return
    var pinyinShown by remember { mutableStateOf(true) }
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
        AppTheme(darkTheme = false) {
            QuestionFrame(
                stage = stage,
                progress = state.progress,
                words = words,
                types = fakeTypes,
                onAction = { action ->
                    actions += action
                    when (action) {
                        is QuestionAction.Check -> run.answer(action.exerciseId, action.answer)
                        is QuestionAction.Retry -> run.retry()
                        is QuestionAction.Next -> run.next(action.exerciseId)
                    }
                },
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = { pinyinShown = it },
            )
        }
    }
}

internal fun asking(
    feedback: AnswerFeedback? = null,
    answer: String? = null,
    exercise: Exercise = meaningOfThing(),
    optionIds: List<String> = listOf(RIGHT, WRONG, OTHER),
) = LessonStage.Asking(
    exercise = exercise,
    tryNumber = if (feedback == AnswerFeedback.WRONG_FINAL) 2 else 1,
    optionIds = optionIds,
    answer = listOfNotNull(answer),
    feedback = feedback,
)

/** One moment of question 6 of 14, with the system bars of the design. */
@Composable
internal fun StillFrame(
    stage: LessonStage.Asking,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
    words: List<Word> = listOf(thing),
    types: ExerciseTypeRegistry = fakeTypes,
    files: LessonFilesState = LessonFilesState(),
    windowInsets: WindowInsets = WindowInsets(top = 24.dp, bottom = 24.dp),
) {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = darkTheme) {
            QuestionFrame(
                stage = stage,
                progress = LessonProgress(current = 6, total = 14),
                words = words.associateBy { it.id },
                types = types,
                onAction = {},
                onExit = {},
                pinyinShown = true,
                onPinyinShownChange = {},
                audio = ReadyAudio,
                files = files,
                windowInsets = windowInsets,
            )
        }
    }
}

/** Waits until the main button takes taps again. */
internal fun ComposeTestRule.passTapGuard() = mainClock.advanceTimeBy(600)

/** Texts under this node, in the order a screen reader goes through them. */
internal fun SemanticsNode.texts(): List<AnnotatedString> =
    config.getOrNull(SemanticsProperties.Text).orEmpty() + children.flatMap { it.texts() }

/** Every drawn text has the room it needs, on as many lines as it takes. */
internal fun ComposeTestRule.assertNoTextIsCut() {
    val nodes = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
    assertTrue("there is text", nodes.isNotEmpty())
    nodes.forEach { node ->
        val name = node.texts().joinToString()
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        repeat(layout.lineCount) { assertFalse("$name line $it has an ellipsis", layout.isLineEllipsized(it)) }
        if (layout.lineCount == 1) {
            val needed = layout.multiParagraph.intrinsics.maxIntrinsicWidth
            assertTrue("$name needs $needed px", needed <= node.size.width)
        }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChineseInTextTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import org.junit.Assert.assertEquals
import org.junit.Test

class ChineseInTextTest {
    private val style = SpanStyle(localeList = LocaleList("zh-Hans"))

    private fun chineseIn(text: String): List<String> {
        val marked = markChinese(text, style)
        assertEquals("text is kept", text, marked.text)
        return marked.spanStyles.map { text.substring(it.start, it.end) }
    }

    @Test
    fun everyRunOfChinese_isMarked() {
        assertEquals(listOf("西"), chineseIn("Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật."))
        assertEquals(listOf("老师", "学生"), chineseIn("老师 là thầy cô, không phải 学生"))
        assertEquals(emptyList<String>(), chineseIn("“Đông” và “tây” là nghĩa của từng chữ."))
        assertEquals(emptyList<String>(), chineseIn(""))
    }

    @Test
    fun chinesePunctuation_goesWithTheCharactersBeforeIt() {
        assertEquals(listOf("你好，老师！"), chineseIn("Câu 你好，老师！ dùng để chào."))
        assertEquals(emptyList<String>(), chineseIn("Dấu 。 là dấu chấm."))
    }

    /** 𠮷 takes two places in a String. */
    @Test
    fun rareCharacter_isMarkedWhole() {
        assertEquals(listOf("𠮷"), chineseIn("Chữ 𠮷 hiếm"))
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseTypeRegistryTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.exercise.run.card
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class ExerciseTypeRegistryTest {
    @Test
    fun supportedTypes_areTheRegisteredOnes() {
        assertEquals(setOf(ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.INTRO), fakeTypes.supportedTypes)
        assertEquals(setOf(ExerciseTypes.INTRO), ExerciseTypeRegistry(setOf(FakeCard())).supportedTypes)
        assertEquals(emptySet<String>(), ExerciseTypeRegistry(emptySet()).supportedTypes)
    }

    @Test
    fun question_isDrawnByItsType() {
        val cards = FakeCard()
        val choices = FakeChoice()
        val registry = ExerciseTypeRegistry(setOf(choices, cards))

        assertSame(cards, registry.of(card("c1")))
        assertSame(choices, registry.of(meaningOfThing()))
    }

    @Test
    fun twoLooksForOneType_stopTheApp() {
        assertThrows(IllegalArgumentException::class.java) { ExerciseTypeRegistry(setOf(FakeCard(), FakeCard())) }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanelTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Everything the panel says, in order, in each state. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackPanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val panel = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    private fun panelTexts() = composeRule.onNode(panel, useUnmergedTree = true).fetchSemanticsNode().texts()

    private fun assertPanelSays(vararg texts: String) = assertEquals(texts.toList(), panelTexts().map { it.text })

    private fun panelHeight() = composeRule.onNode(panel).getUnclippedBoundsInRoot().height.value

    @Test
    fun correct_explains() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT)) }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wrongFirst_saysWhyButNotTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)) }

        assertPanelSays("Chưa đúng, thử lại nhé", WHY_WRONG, "Làm lại")
        assertEquals(184f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun wrongFirst_withoutAReason_leavesNoGap() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = OTHER)) }

        assertPanelSays("Chưa đúng, thử lại nhé", "Làm lại")
        assertEquals(128f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun wrongFinal_tellsTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wrongFinal_withoutAnExplanation_saysWhyTheChoiceIsWrong() {
        val exercise = meaningOfThing(explanation = null)
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = exercise), words = emptyList())
        }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", WHY_WRONG, "Tiếp tục")
    }

    @Test
    fun sameMeaning_onlyShowsTheReading() {
        val teacher = thing.withReading(SinoVietnamese("lão sư", note = "老师 là thầy cô giáo.", sameMeaning = true))
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT), words = listOf(teacher))
        }

        assertPanelSays("Đúng", "Hán Việt", "lão sư", "老师 là thầy cô giáo.", EXPLANATION, "Tiếp tục")
        assertEquals(listOf("老师"), chineseIn("老师 là thầy cô giáo."))
    }

    @Test
    fun twoWordsWithAReading_eachSaysWhoseItIs() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher),
            )
        }

        val ofThing = "Hán Việt lệch nghĩa: 东西"
        val ofTeacher = "Hán Việt: 老师"
        assertPanelSays("Đúng", ofThing, MISMATCH, ofTeacher, "lão sư", EXPLANATION, "Tiếp tục")
        assertEquals(listOf("东西"), chineseIn(ofThing))
        assertEquals(listOf("老师"), chineseIn(ofTeacher))
    }

    @Test
    fun twoWordsOneReading_namesNoWord() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher.withReading(null)),
            )
        }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wordListedTwice_isExplainedOnce() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, thing.id))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise)) }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun withoutReadingAndExplanation_onlySaysRight() {
        val exercise = meaningOfThing(explanation = null)
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing.withReading(null)),
            )
        }

        assertPanelSays("Đúng", "Tiếp tục")
        assertEquals(128f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun chineseInTheTitleAndTheExplanation_isReadAsChinese() {
        val types = ExerciseTypeRegistry(setOf(ChineseAnswer()))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG), types = types) }

        assertEquals(listOf("老师"), chineseIn("Chưa đúng. Đáp án: 老师"))
        assertEquals(listOf("西"), chineseIn(EXPLANATION))
    }

    @Test
    fun typeWithoutOneAnswer_onlySaysWrong() {
        val types = ExerciseTypeRegistry(setOf(NoSingleAnswer()))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG), types = types) }

        assertEquals("Chưa đúng", panelTexts().first().text)
    }

    private fun chineseIn(text: String): List<String> {
        val shown = panelTexts().single { it.text == text }
        return shown.spanStyles
            .filter { it.item.localeList == LocaleList("zh-Hans") }
            .map { shown.text.substring(it.start, it.end) }
    }

    private class ChineseAnswer : FakeChoice() {
        @Composable
        override fun rightAnswer(exercise: ChooseMeaningExercise) = "老师"
    }

    private class NoSingleAnswer : FakeChoice() {
        @Composable
        override fun rightAnswer(exercise: ChooseMeaningExercise): String? = null
    }

    private companion object {
        const val MISMATCH = "Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”."
        const val NAVIGATION_BAR = 24f

        fun Word.withReading(reading: SinoVietnamese?) = copy(sinoVietnamese = reading)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/PanelSpeechTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.text.Spanned
import android.text.style.LocaleSpan
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** What Android tells a screen reader when an answer is checked (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PanelSpeechTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val liveRegion = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
    private val changedNodes = mutableListOf<Int>()

    @Before
    fun turnOnAScreenReader() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context.getSystemService(AccessibilityManager::class.java)).apply {
            setEnabled(true)
            setTouchExplorationEnabled(true)
            setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
        }
    }

    private fun composeView() = (composeRule.onRoot().fetchSemanticsNode().root as ViewRootForTest).view

    private fun listen() {
        (composeView().parent as ViewGroup).accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onRequestSendAccessibilityEvent(
                host: ViewGroup,
                child: View,
                event: AccessibilityEvent,
            ): Boolean {
                if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
                    changedNodes += shadowOf(event).virtualDescendantId
                }
                return true
            }
        }
    }

    private fun settle() {
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()
    }

    /** A screen reader reads a live region when Android reports a change in a node it already knew as one. */
    @Test
    fun panel_isReadByItself() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }
        listen()
        // What the screen itself sends when it opens.
        settle()
        changedNodes.clear()
        composeRule.onNodeWithText("đông và tây").performClick()
        settle()
        val before = composeRule.onNode(liveRegion).fetchSemanticsNode().id
        val info = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(before)
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, info!!.liveRegion)
        assertTrue("choosing says nothing: $changedNodes", before !in changedNodes)
        changedNodes.clear()

        composeRule.onNodeWithText("Kiểm tra").performClick()
        settle()

        val panel = composeRule.onNode(liveRegion).fetchSemanticsNode()
        assertEquals("the same node", before, panel.id)
        assertEquals("changes of the panel in $changedNodes", 1, changedNodes.count { it == panel.id })
        assertEquals(listOf("Chưa đúng, thử lại nhé", WHY_WRONG, "Làm lại"), panel.texts().map { it.text })

        changedNodes.clear()
        composeRule.onNodeWithText("Pinyin").performClick()
        settle()
        assertTrue("the switch does not read the panel again", panel.id !in changedNodes)
    }

    @Test
    fun chineseInTheExplanation_hasItsLanguage() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }
        composeRule.onNodeWithText("đồ vật").performClick()
        settle()
        composeRule.onNodeWithText("Kiểm tra").performClick()
        settle()

        val id = composeRule.onNodeWithText(EXPLANATION).fetchSemanticsNode().id
        val spoken = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(id)!!.text as Spanned
        val span = spoken.getSpans(0, spoken.length, LocaleSpan::class.java).single()
        assertEquals("zh-Hans", span.locale!!.toLanguageTag())
        assertEquals("西", spoken.substring(spoken.getSpanStart(span), spoken.getSpanEnd(span)))
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The design images whose subject is the frame and its panel (ADR-0020). The question inside is a stand-in until the
 * real type draws it; the lesson screen has its own image of each.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionFrameScreenshotTest {
    private val correct = asking(AnswerFeedback.CORRECT, answer = RIGHT)
    private val wrongFirst = asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)
    private val wrongFinal =
        asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, optionIds = listOf(WRONG, RIGHT, OTHER))

    @Test
    fun correct_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_correct_light.png") { StillFrame(correct) }
    }

    @Test
    fun correct_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_correct_dark.png") { StillFrame(correct, darkTheme = true) }
    }

    /** Two words with a Sino-Vietnamese reading: each block names its word (spec lesson, KB-3). */
    @Test
    fun correct_twoWords() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        captureRoboImage("src/test/screenshots/LessonScreen_correct-two-words_light.png") {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher),
            )
        }
    }

    @Test
    fun wrongFirst_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-first_light.png") { StillFrame(wrongFirst) }
    }

    /** The lesson does not say why this option is wrong (design README, 2.3). */
    @Test
    fun wrongFirst_withoutReason() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-first-no-reason_light.png") {
            StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = OTHER))
        }
    }

    @Test
    fun wrongFinal_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_light.png") { StillFrame(wrongFinal) }
    }

    @Test
    fun wrongFinal_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_dark.png") {
            StillFrame(wrongFinal, darkTheme = true)
        }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_small.png") { StillFrame(wrongFinal) }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_smallWithLargeText() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_small-large-text.png") {
            StillFrame(wrongFinal, fontScale = 2f)
        }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<QuestionAction>()

    /** Presses the main button the way a learner who has looked at it does. */
    private fun press(text: String) {
        composeRule.passTapGuard()
        composeRule.onNodeWithText(text).assertIsEnabled().performClick()
    }

    private fun choose(text: String) = composeRule.onNodeWithText(text).performClick()

    @Test
    fun question_goesFromChoosingToTheNextOne() {
        val run = runOf(lessonOf(meaningOfThing("q1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        composeRule.onNodeWithContentDescription("Câu 1 trên 2").assertIsDisplayed()
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
        press("Làm lại")
        choose("đồ vật")
        press("Kiểm tra")
        composeRule.onNode(hasText("đồ vật") and hasText("Đúng")).assertIsSelected()
        press("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Câu 2 trên 2").assertIsDisplayed()

        val expected = listOf(
            QuestionAction.Check("q1", listOf(WRONG)),
            QuestionAction.Retry("q1"),
            QuestionAction.Check("q1", listOf(RIGHT)),
            QuestionAction.Next("q1"),
        )
        assertEquals(expected, actions)
    }

    @Test
    fun check_waitsForAChoiceThatCanStillChange() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        composeRule.onNodeWithText("Kiểm tra").assertIsDisplayed().assertIsNotEnabled()
        listOf("đông và tây", "phía đông", "đồ vật").forEach { choose(it) }
        composeRule.onNodeWithText("đồ vật").assertIsSelected()
        composeRule.onNodeWithText("phía đông").assertIsNotSelected()
        assertTrue("choosing is not answering: $actions", actions.isEmpty())
        press("Kiểm tra")
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)
    }

    @Test
    fun retry_startsWithNothingChosen() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }

        choose("phía đông")
        press("Kiểm tra")
        press("Làm lại")

        composeRule.onNodeWithText("phía đông").assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertDoesNotExist()
    }

    @Test
    fun nextQuestion_startsWithNothingChosen() {
        val run = runOf(lessonOf(meaningOfThing("q1"), meaningOfThing("q2")))
        composeRule.setContent { RunningFrame(run) }

        choose("đồ vật")
        press("Kiểm tra")
        press("Tiếp tục")

        composeRule.onNodeWithText("đồ vật").assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
    }

    @Test
    fun card_goesOnWithoutAnAnswer() {
        val run = runOf(lessonOf(card("c1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        press("Tiếp tục")

        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Next("c1")), actions)
    }

    /** The file of a card can come while the card is on screen. */
    @Test
    fun picture_showsOnceItsFileIsHere() {
        val path = AssetPath("images/v1/c1.webp")
        val files = mutableStateOf(LessonFilesState())
        val stage = asking(exercise = card("c1"), optionIds = emptyList())
        composeRule.setContent { StillFrame(stage, files = files.value) }

        listOf(null, FileState.Loading, FileState.Missing(AssetFailureReason.NETWORK)).forEach { state ->
            files.value = LessonFilesState(listOfNotNull(state).associateBy { path })
            composeRule.onNodeWithText("Thẻ c1").assertIsDisplayed()
            composeRule.onNodeWithText("Hình c1.webp").assertDoesNotExist()
        }
        files.value = LessonFilesState(mapOf(path to FileState.Ready(File("c1.webp"))))
        composeRule.onNodeWithText("Hình c1.webp").assertIsDisplayed()
    }

    @Test
    fun firstWrongTry_marksOnlyTheChoice() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)) }

        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNodeWithText("đồ vật").assertIsNotEnabled()
        composeRule.onAllNodesWithText("Đáp án", substring = true).fetchSemanticsNodes().let {
            assertTrue("the answer is not told", it.isEmpty())
        }
    }

    @Test
    fun lastWrongTry_marksTheChoiceAndTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNode(hasText("đồ vật") and hasText("Đáp án")).assertIsNotEnabled()
        composeRule.onNodeWithText("phía đông").assertIsNotEnabled()
    }

    @Test
    fun bar_leavesAndSwitchesPinyin() {
        var exits = 0
        val switched = mutableListOf<Boolean>()
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                QuestionFrame(
                    stage = asking(),
                    progress = LessonProgress(6, 14),
                    words = mapOf(thing.id to thing),
                    types = fakeTypes,
                    onAction = {},
                    onExit = { exits++ },
                    pinyinShown = false,
                    onPinyinShownChange = { switched += it },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Thoát bài").performClick()
        composeRule.onNodeWithText("Pinyin").performClick()

        assertEquals(1, exits)
        assertEquals(listOf(true), switched)
        composeRule.onNodeWithText("dōng", useUnmergedTree = true).assertDoesNotExist()
    }

    /** Numbers of the design: the button has the same place in every state, and the panel is 280 high. */
    @Test
    fun parts_areWhereTheDesignHasThem() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        assertBounds("Tiếp tục", left = 16f, top = 807f, right = 395f, bottom = 859f)
        assertEquals(84f, composeRule.onNodeWithText("Từ này nghĩa là gì?").getUnclippedBoundsInRoot().top.value, 0.5f)
        val title = composeRule.onNodeWithText("Chưa đúng. Đáp án: đồ vật").getUnclippedBoundsInRoot()
        assertEquals("panel title", 609f, title.top.value, 2f)
    }

    @Test
    fun checkButton_isWhereTheDesignHasIt() {
        composeRule.setContent { StillFrame(asking()) }

        assertBounds("Kiểm tra", left = 16f, top = 807f, right = 395f, bottom = 859f)
    }

    /** A phone turned on its side with the camera at the left. */
    @Test
    fun everyPart_staysOutOfTheSideInset() {
        val stage = mutableStateOf(asking())
        composeRule.setContent { StillFrame(stage.value, windowInsets = WindowInsets(left = 48.dp)) }
        fun leftOf(text: String) = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot().left.value

        val exit = composeRule.onNodeWithContentDescription("Thoát bài").getUnclippedBoundsInRoot().left.value
        assertTrue("exit at $exit", exit >= 48f)
        assertEquals(64f, leftOf("Từ này nghĩa là gì?"), 0.5f)
        assertEquals(64f, leftOf("Kiểm tra"), 0.5f)

        stage.value = asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)
        assertEquals(64f, leftOf(WHY_WRONG), 0.5f)
        assertEquals(64f, leftOf("Làm lại"), 0.5f)
    }

    private fun assertBounds(text: String, left: Float, top: Float, right: Float, bottom: Float) {
        val bounds = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot()
        assertEquals("left", left, bounds.left.value, 0.5f)
        assertEquals("top", top, bounds.top.value, 0.5f)
        assertEquals("right", right, bounds.right.value, 0.5f)
        assertEquals("bottom", bottom, bounds.bottom.value, 0.5f)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SmallScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The smallest screen with the largest text of Android (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class SmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val panel = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    private fun show(stage: LessonStage.Asking) = composeRule.setContent { StillFrame(stage, fontScale = 2f) }

    /** All of the button is on screen, above the navigation bar, and not pressed flat. */
    private fun assertButtonIsInSight(text: String) {
        val button = composeRule.onNodeWithText(text).assertIsDisplayed().assertHasClickAction()
        val whole = button.getUnclippedBoundsInRoot()
        assertEquals("seen", whole, button.getBoundsInRoot())
        assertTrue("height ${whole.height}", whole.height.value >= 52f)
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        assertTrue("ends at ${whole.bottom}", whole.bottom.value <= screen.bottom.value - NAVIGATION_BAR)
    }

    /** At least a third of the room between the bar and the bottom is left to scroll the question in. */
    private fun assertQuestionHasRoom() {
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        val panelTop = composeRule.onNode(panel).getUnclippedBoundsInRoot().top.value
        val room = panelTop - BARS_ON_TOP
        assertTrue("room is $room", room >= (screen.bottom.value - BARS_ON_TOP) / 3 - 1)
    }

    @Test
    fun choosing_everythingCanBeReached() {
        show(asking())

        assertButtonIsInSight("Kiểm tra")
        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed().performClick().assertIsSelected()
        assertButtonIsInSight("Kiểm tra")
    }

    @Test
    fun wrongFirst_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG))

        assertPanelCanBeRead("Làm lại", last = WHY_WRONG)
    }

    @Test
    fun wrongFinal_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    @Test
    fun correct_everythingCanBeReached() {
        show(asking(AnswerFeedback.CORRECT, answer = RIGHT))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun turned_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    /** The question before was scrolled to its end. */
    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun nextQuestion_startsAtItsTop() {
        val run = runOf(lessonOf(meaningOfThing("q1"), meaningOfThing("q2")))
        composeRule.setContent { RunningFrame(run, fontScale = 2f) }
        val title = composeRule.onNodeWithText("Từ này nghĩa là gì?")
        val top = title.getUnclippedBoundsInRoot().top.value

        composeRule.onNodeWithText("đồ vật").performScrollTo().performClick()
        composeRule.passTapGuard()
        composeRule.onNodeWithText("Kiểm tra").performClick()
        composeRule.onNodeWithText("phía đông").performScrollTo()
        composeRule.passTapGuard()
        assertTrue("scrolled", title.getUnclippedBoundsInRoot().top.value < top - 50)
        composeRule.onNodeWithText("Tiếp tục").performClick()

        composeRule.onNodeWithContentDescription("Câu 2 trên 2").assertExists()
        assertEquals(top, title.getUnclippedBoundsInRoot().top.value, 0.5f)
    }

    private fun assertPanelCanBeRead(button: String, last: String) {
        assertButtonIsInSight(button)
        assertQuestionHasRoom()
        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithText(last).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed()
        assertButtonIsInSight(button)
    }

    private companion object {
        const val NAVIGATION_BAR = 24f

        /** Status bar and `LessonTopBar`. */
        const val BARS_ON_TOP = 80f
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TapGuardTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Time is that of the test clock: nothing passes until a test lets it. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TapGuardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<QuestionAction>()

    private fun show(lesson: Lesson) {
        val run = runOf(lesson)
        composeRule.setContent { RunningFrame(run, actions = actions) }
        composeRule.passTapGuard()
    }

    private fun tap(text: String) = composeRule.onNodeWithText(text).performClick()

    /** The longest time between the two taps of a double tap, and the second tap itself. */
    private fun waitAsInADoubleTap() = composeRule.mainClock.advanceTimeBy(400)

    @Test
    fun doubleTapOnCheck_doesNotCloseThePanel() {
        show(lessonOf(meaningOfThing("q1"), card("c2")))
        tap("đồ vật")

        tap("Kiểm tra")
        tap("Tiếp tục")
        waitAsInADoubleTap()
        tap("Tiếp tục")

        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)

        composeRule.passTapGuard()
        tap("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
    }

    @Test
    fun doubleTapOnCheck_afterAWrongAnswer_keepsTheReason() {
        show(lessonOf(meaningOfThing("q1")))
        tap("đông và tây")

        tap("Kiểm tra")
        waitAsInADoubleTap()
        tap("Làm lại")

        composeRule.onNodeWithText(WHY_WRONG).assertIsDisplayed()
    }

    @Test
    fun doubleTapOnContinue_doesNotPassTheNextCard() {
        show(lessonOf(card("c1"), card("c2"), card("c3")))

        tap("Tiếp tục")
        tap("Tiếp tục")
        waitAsInADoubleTap()
        tap("Tiếp tục")

        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Next("c1")), actions)

        composeRule.passTapGuard()
        tap("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c3").assertIsDisplayed()
    }

    @Test
    fun newQuestion_isGuardedFromTheStart() {
        val run = runOf(lessonOf(card("c1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        tap("Tiếp tục")

        assertEquals(emptyList<QuestionAction>(), actions)
    }

    /** A new try is a new start for the guard too: the same question and no feedback, as before the first one. */
    @Test
    fun retry_guardsCheckAgain() {
        show(lessonOf(meaningOfThing("q1")))
        tap("đông và tây")
        tap("Kiểm tra")
        composeRule.passTapGuard()
        tap("Làm lại")
        actions.clear()

        tap("đồ vật")
        tap("Kiểm tra")
        assertEquals(emptyList<QuestionAction>(), actions)

        composeRule.passTapGuard()
        tap("Kiểm tra")
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TurnDeviceTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.asking
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The activity is made anew, as Android does when the device turns. The run stays, as it does in a ViewModel. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TurnDeviceTest {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<ComponentActivity>

    @Before
    fun open() {
        scenario = ActivityScenario.launch(ComponentActivity::class.java)
    }

    @After
    fun close() = scenario.close()

    private fun show(run: LessonRun) {
        scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply { setContent { RunningFrame(run) } })
        }
        composeRule.passTapGuard()
    }

    private fun turn(run: LessonRun) {
        RuntimeEnvironment.setQualifiers("+w891dp-h411dp-land")
        scenario.recreate()
        show(run)
    }

    @Test
    fun choice_staysAndCanBeChecked() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        show(run)
        composeRule.onNodeWithText("đông và tây").performClick()

        turn(run)

        composeRule.onNodeWithText("đông và tây").performScrollTo().assertIsSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
    }

    @Test
    fun openPanel_staysWithTheAnswer() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        show(run)
        composeRule.onNodeWithText("đông và tây").performClick()
        composeRule.onNodeWithText("Kiểm tra").performClick()

        turn(run)

        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Làm lại").performClick()
        composeRule.waitForIdle()
        assertEquals(2, run.asking.tryNumber)
    }

    /** Android closed the app, and the lesson starts again at its first question. */
    @Test
    fun choiceOfAnotherQuestion_isDropped() {
        show(runOf(lessonOf(meaningOfThing("q6"))))
        composeRule.onNodeWithText("đông và tây").performClick()

        turn(runOf(lessonOf(meaningOfThing("q1"))))

        composeRule.onNodeWithText("đông và tây").performScrollTo().assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
    }
}
```

**Khung cho commit test.** Bốn file đầu (`ExerciseTypesModule.kt`, `ExerciseType.kt`, `Question.kt`, `QuestionAudio.kt`) giống hệt bản cuối; bốn file sau cùng chữ ký, thân rỗng. Khung đã qua `ktlintCheck`.

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/di/ExerciseTypesModule.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.di

import com.vglstudio.tuthanh.core.exercise.question.ExerciseType
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.Multibinds

/** Declares the set, so the app also builds without a single type. Each type binds itself next to its own code. */
@Module
@InstallIn(SingletonComponent::class)
internal interface ExerciseTypesModule {
    @Multibinds
    fun exerciseTypes(): Set<ExerciseType<*>>
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.Exercise

/**
 * How one type of question looks. Each type is one file of its own, added to the app with `@Binds @IntoSet`, so a new
 * type never touches the file of another one. What is right, which files a question needs and whether it has a second
 * try are rules, not looks: they are in `ExerciseRules.kt`.
 */
interface ExerciseType<E : Exercise> {
    /** One of `ExerciseTypes`. Questions of this type are always an [E]. */
    val type: String

    /**
     * The question, without the bar above it and the main button below it. Its parts go under each other in a column
     * that scrolls and sets the space between them.
     */
    @Composable
    fun Content(question: Question<E>)

    /**
     * The right answer in words, for "Đáp án: ..." after the last wrong try. Chinese needs no mark here. Null for a
     * type that has no single answer: then the panel only says that the answer is wrong.
     */
    @Composable
    fun rightAnswer(exercise: E): String? = null

    /** Why [answer] is wrong, without telling the right one. Null when the lesson does not say. */
    fun whyWrong(exercise: E, answer: List<String>): String? = null
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Question.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.isRight
import java.io.File

/** One question as it is on screen now, for the look of its type. */
data class Question<out E : Exercise>(
    val exercise: E,
    /** Every word of the lesson by id. */
    val words: Map<String, Word>,
    /** In the order to show. */
    val optionIds: List<String>,
    /** What the learner has chosen. Once there is [feedback] it is what was checked. */
    val chosen: List<String>,
    /** Null while the learner can still choose. */
    val feedback: AnswerFeedback?,
    /**
     * What the learner chose with the switch. Also true when the question has no switch because its pinyin is the
     * answer: a type that asks for the reading must keep the pinyin back itself until the question [isOver].
     */
    val showPinyin: Boolean,
    val audio: QuestionAudio,
    /** The files of the lesson as they are now. */
    val files: LessonFilesState,
    /** Replaces [chosen]. Choosing is not answering: that is the main button. */
    val onChoose: (List<String>) -> Unit,
) {
    /** No try is left, so the question may show everything it kept back. */
    val isOver: Boolean
        get() = feedback == AnswerFeedback.CORRECT || feedback == AnswerFeedback.WRONG_FINAL

    /** Null until the picture is here. The question is drawn again when that changes. */
    fun imageOf(path: AssetPath): File? = (files.of(path) as? FileState.Ready)?.file
}

/** How to draw one option. After a first wrong try the right one looks like any other. */
internal fun Question<*>.stateOf(optionId: String): AnswerState {
    val isChosen = optionId in chosen
    return when {
        feedback == null -> if (isChosen) AnswerState.Selected else AnswerState.Default
        isChosen -> if (feedback == AnswerFeedback.CORRECT) AnswerState.Correct else AnswerState.Wrong
        !isOver -> AnswerState.Default
        exercise.isRight(listOf(optionId)) -> AnswerState.Solution
        else -> AnswerState.Faded
    }
}

/** What the main button asks for. Each names the question the button was drawn for, see `LessonRun`. */
sealed interface QuestionAction {
    val exerciseId: String

    data class Check(override val exerciseId: String, val answer: List<String>) : QuestionAction

    data class Retry(override val exerciseId: String) : QuestionAction

    data class Next(override val exerciseId: String) : QuestionAction
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself.
 *
 * [stateOf] is called while drawing but is no composable. Read it from Compose state (`mutableStateOf`), or give the
 * frame a new [QuestionAudio] for each change. With `StateFlow.value` the button would keep its old state.
 */
interface QuestionAudio {
    /** Null when there is nothing to offer: then no button shows. */
    fun stateOf(sound: Sound): AudioButtonState?

    /** Plays, stops or loads again, depending on the state. */
    fun onTap(sound: Sound)

    /** A question without sound. */
    object None : QuestionAudio {
        override fun stateOf(sound: Sound): AudioButtonState? = null

        override fun onTap(sound: Sound) = Unit
    }
}

/** [name] says what is heard, for screen readers. */
@Composable
internal fun SoundButton(audio: QuestionAudio, sound: Sound, name: String, modifier: Modifier = Modifier) {
    val state = audio.stateOf(sound) ?: return
    AudioButton(state = state, onClick = { audio.onTap(sound) }, modifier = modifier, contentDescription = name)
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChineseInText.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle

internal fun markChinese(text: String, style: SpanStyle): AnnotatedString = AnnotatedString(text)
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseTypeRegistry.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Stable
import com.vglstudio.tuthanh.core.api.Exercise
import javax.inject.Inject

/** Every type of question this app version can show. */
@Stable
class ExerciseTypeRegistry @Inject constructor(
    @Suppress("unused") private val types: Set<@JvmSuppressWildcards ExerciseType<*>>,
) {
    /** What to ask `LessonRepository.loadLesson` for. Any other question then comes back as skipped. */
    val supportedTypes: Set<String> = emptySet()

    internal fun of(exercise: Exercise): ExerciseType<Exercise> = error("No look for ${exercise.type} yet")
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage

@Composable
fun QuestionFrame(
    stage: LessonStage.Asking,
    progress: LessonProgress,
    words: Map<String, Word>,
    types: ExerciseTypeRegistry,
    onAction: (QuestionAction) -> Unit,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    audio: QuestionAudio = QuestionAudio.None,
    files: LessonFilesState = LessonFilesState(),
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) = Unit
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable

@Composable
internal fun QuestionTitle(text: String, modifier: Modifier = Modifier) = Unit

@Composable
internal fun AnswerOptions(
    question: Question<*>,
    modifier: Modifier = Modifier,
    option: @Composable (optionId: String) -> Unit,
) = Unit

internal val Word.toneSyllables: List<ToneSyllable> get() = emptyList()
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên bản sao của nhánh chính ở `0b8a5b4` (có T-003, T-004, T-006, T-008), cộng code của plan T-009 và plan T-011, cộng code của task này. Lần chạy này làm lại từ đầu sau rà soát độc lập: khung, code, 40 đột biến, `scripts/check.sh` và build release. Ba dòng của bảng dưới là kết quả trước rà soát, không chạy lại riêng: ghi ảnh, test riêng của `:core:designsystem` (`check.sh` đã chạy trọn module này) và Hilt.
- **Nền đã đối chiếu:** code T-009 và T-011 trên bản sao trùng từng byte với code đã dùng để viết hai plan đó.
- **Phải chạy lại** cả mục 4 khi bắt đầu task, sau khi T-009 và T-011 merge, trên nhánh chính: lệnh test trên khung và trên code, ghi và so ảnh, các đột biến ghi "chạy lại", và `scripts/check.sh`. Code đã merge của T-009 hay T-011 khác code đã dùng ở đây thì chạy lại cả bảng đột biến. Hai ticket đó có thể đổi trong lúc làm, và ảnh của task này vẽ các thành phần của T-009.
- **Chưa kiểm:** TalkBack trên máy thật; ảnh vẽ trên CI Linux; bản release chưa cài lên máy, và chưa màn nào dùng khung nên R8 có thể bỏ hết code của nó.

| Lệnh (`./gradlew ...`) | Trên | Kết quả |
| --- | --- | --- |
| `:core:exercise:testDebugUnitTest --tests '*.question.*' --continue` | khung | 55 test, 46 đỏ, 9 xanh; không có lỗi biên dịch |
| `:core:exercise:ktlintCheck` | khung | xanh |
| `:core:exercise:recordRoborazziDebug :core:exercise:testDebugUnitTest --rerun` | code | xanh, chín ảnh. Chạy trước rà soát; code sửa sau đó vẽ ra đúng các ảnh này (dòng dưới) |
| `:core:exercise:verifyRoborazziDebug :core:exercise:testDebugUnitTest :core:exercise:ktlintCheck :core:exercise:lintDebug checkModuleDependencies` | code | xanh, 104 test (55 của T-012, 49 của T-011), lint không có mục nào |
| `:core:designsystem:testDebugUnitTest --tests '*HanVietNoteTest' --tests '*Feedback*' --tests '*BottomSheet*'` | T-008 thật cộng code T-009 | xanh |
| `:app:hiltJavaCompileStagingDebug` | code thử tạm, đã gỡ | xanh, khi chưa có dạng nào và khi có một dạng `internal` |
| `bash scripts/check.sh`, không phải lệnh Gradle | cả repo | QUA: 2932 test, 0 lỗi, 129 ảnh so khớp; riêng `:core:exercise` 104 test |
| `:app:assembleStagingRelease` | cả repo, R8 | xanh, ra APK chưa ký |

**Lỗi tìm ra khi chạy thử, đã sửa trong code và test của plan:**

- Vùng `liveRegion` rỗng cỡ 0 thì Android không biết nó trước khi bảng mở, nên bảng không được đọc. Code cho vùng rỗng cao 1 px (đột biến q33).
- Ở 360 x 640 chữ 200%, câu hỏi gần vừa khung nên test "câu sau bắt đầu ở đầu trang" không bắt được q16. Test đó chạy ở khung ngang 640 x 360.
- Rà soát độc lập tìm ra, đã sửa: dạng bài không có đường lấy hình đã tải (thêm `files`, `imageOf`; đột biến q38, q39), và từ ghi hai lần trong `wordIds` bị giải thích hai lần (đột biến q40).
- `PanelSpeechTest` chờ các sự kiện lúc mở màn phát xong rồi mới đếm, vì Compose gom sự kiện theo nhịp 100 ms.

**Hilt.** `:app` phụ thuộc tạm `:core:exercise`, một `@EntryPoint` lấy `ExerciseTypeRegistry`. Tập rỗng và tập có một dạng gắn bằng `@Binds @IntoSet` trả `ExerciseType<*>` đều nối đúng. Trên nhánh chính `:app` chỉ có `:core:exercise` qua `:feature:lesson`; đường đó chưa thử.

**So với ảnh thiết kế** (năm ảnh cùng tên, điểm ảnh lệch quá 40/255 mỗi vùng). Cả chín ảnh đều đã được mở xem.

| Vùng | Điểm ảnh khác rõ |
| --- | --- |
| Thanh trên | 1,1% |
| Loa | 0,0% |
| Các lựa chọn | 0,7 tới 0,9%, lệch 2 px ảnh |
| Bảng, sai lần đầu | 2,1% |
| Bảng, đúng | 5,6% |
| Bảng, sai lần cuối | 6,6%, lệch tới 4 px ảnh (khoảng 1,3 dp) |

Nhìn bằng mắt thì bố cục khớp. Ngoài các khác biệt ở mục 3.1, chữ thân mảnh hơn ảnh thiết kế một chút, có thể do bộ vẽ; chưa kiểm chứng.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Nhiều phần trong một module, thêm API công khai |
| B. Độ rõ của yêu cầu | 1 | Spec và thiết kế rõ; AI tự chọn khoảng chặn bấm hai lần, giới hạn cao của bảng |
| C. Khả năng kiểm chứng tự động | 1 | Mọi tiêu chí đều có test; việc TalkBack thật đọc ra sao phải nghe trên máy |
| D. Ảnh hưởng chéo | 2 | Chỉ thêm file, nhưng T-013, T-014, T-015, T-017, T-021, T-022 dựng trên các chữ ký này |
| E. Độ mới của kỹ thuật | 2 | Lần đầu dùng `liveRegion`, và lần đầu mỗi dạng giao diện tự đăng ký bằng `@IntoSet` |
| **Tổng** | 8 | **Mức: Cao**, do điểm chặn |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: không sửa file nào, chỉ thêm vào `:core:exercise`.
- **T-009 và T-011** phải merge trước: khung dùng các thành phần của T-009 và `LessonStage`, `LessonProgress`, `AnswerFeedback`, `isRight` của T-011; test dùng `LessonRunFixture.kt`.
- **T-010** sửa `ProgressBar`, nên đổi hình thanh trên của cả chín ảnh. Ticket nào merge sau thì ghi lại chín ảnh đó: T-010 chạy sau thì chín ảnh phải có trong mục 3.2 của nó.
- T-010 có hàm `hanziInText` trong `:core:designsystem`, công khai, làm gần giống `markChinese`. Bản của T-012 gắn thêm dấu câu toàn khổ, xử lý chữ ngoài BMP và có cỡ `hanziInline`. Không gộp ở task này.
- Đề xuất thứ tự chạy: T-009 và T-011, rồi T-010 nếu kịp, rồi T-012; sau đó T-021, T-013, T-014, T-022.
- Chưa đề xuất về dự án mẫu: khung này là của màn bài học.

**Cho ticket sau:**

- T-013, T-014, T-022, cách thêm một dạng: mỗi dạng một file, gồm `internal class ... @Inject constructor() : ExerciseType<E>` và một module `@Binds @IntoSet` trả `ExerciseType<*>`.
- T-013, T-014, T-022, phần dùng lại: `QuestionTitle`, `AnswerOptions` (đã có nhóm chọn, trạng thái và khóa chạm khi bảng mở), `SoundButton`, `Word.toneSyllables`. Mở phần giấu (chữ Hán của câu nghe, nghĩa lượt thoại) theo `question.isOver`. Truyền `feedbackOpen = question.feedback != null` cho `ToneWordHeadline`.
- T-013, T-014, T-022: dạng không có một đáp án thì `rightAnswer` trả `null`, bảng khi đó chỉ nói "Chưa đúng".
- T-014: năm ảnh `LessonScreen_correct_*`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_*` đã có trong `core/exercise/src/test/screenshots/`, vẽ bằng dạng bài giả. T-014 cũng phải chụp đúng các tên này; cách xử lý ở mục 8, câu 8.
- T-022: hai từ đầy đủ bằng `ToneWordHeadline` cỡ lớn chiếm hết phần trên bảng ở khung 411 x 891, phải cuộn mới thấy lựa chọn. Câu đúng sai nên dùng cỡ chữ của thiết kế cho câu, không xếp nhiều `ToneWordHeadline`.
- T-015: lấy `ExerciseTypeRegistry.supportedTypes` truyền vào `loadLesson`. Khung trả `QuestionAction` kèm mã câu đang vẽ; chuyển mã đó vào `LessonRun.answer` và `next`. `retry()` không nhận mã.
- T-015, T-017: test bấm nút đáy phải cho đồng hồ qua 500 ms trước mỗi lần bấm; test trên emulator chờ thật.
- T-017: `QuestionFrame` tự chừa `WindowInsets.safeDrawing`, nơi gọi không cộng thêm.
- T-017: công cụ so ảnh với thiết kế không thấy ảnh của `:core:exercise`, chỉ thấy ảnh của `:feature:lesson`.
- T-017: `:app` chưa khai phụ thuộc trực tiếp `:core:exercise`, chỉ có qua `:feature:lesson`. Xem Hilt có gom được các dạng bài qua đường đó không; không được thì thêm phụ thuộc trực tiếp vào `app/build.gradle.kts`.
- T-017: kiểm bằng TalkBack trên máy thật ba điều ở dòng "Trình đọc màn hình thật" của mục 4, khi có bản mở được màn bài học.
- **T-021 sẽ sửa khung** (`QuestionFrame.kt`, `Question.kt`), nên phải merge trước T-013, T-014 và T-022. Ba ticket đó đã ghi `depends_on: T-021`.
- T-021: cài `QuestionAudio` (`stateOf`, `onTap`, `Sound(file, slow)`) rồi truyền vào `QuestionFrame`. `stateOf` trả `null` thì không có loa. `stateOf` không phải `@Composable`: nó phải đọc trạng thái mà Compose theo dõi (`mutableStateOf`), hoặc nơi gọi truyền một `QuestionAudio` mới mỗi khi trạng thái đổi. Đọc `StateFlow.value` thì nút loa đứng ở trạng thái cũ. Cần test đổi trạng thái khi câu đang mở; `ReadyAudio` của T-012 cố định nên không kiểm điều này.
- T-021: đưa `isBlocked` vào khung để khóa "Kiểm tra". Hiện nút bật ngay khi có lựa chọn, nên câu nghe chưa có tiếng vẫn kiểm tra được và bị tính sai. Khung đã nhận `files`, dùng `files.isBlocked(exercise)`. Mặc định của `files` là chưa có file nào, tức câu nghe bị chặn, nên bỏ giá trị mặc định khi thêm phần này.
- T-021: trạng thái chờ khi file của câu đang tải, khác với trạng thái thiếu file có nút thử lại.
- T-021: thêm `QuestionAction.Skip` và chỗ cho "Bỏ qua câu này" trên nút đáy, hiện theo `files.canSkip(exercise)`. `pinyinShown = null` thì không có công tắc Pinyin.
- T-013: lấy hình của thẻ từ bằng `question.imageOf(path)`; `null` thì bỏ hình, thẻ vẫn dùng được. Không gọi `RemoteAssets` trong giao diện.
- T-015, T-017: truyền `LessonFiles.state` đã `collectAsState` vào `files` của `QuestionFrame`.
- Lát 3, 4, câu hỏi cách đọc: câu đó truyền `pinyinShown = null`, và `question.showPinyin` khi đó vẫn là `true`. Dạng bài phải tự giấu pinyin tới khi `question.isOver`, không thì lộ đáp án.
- Dạng điền nhiều ô ở lát sau: "Kiểm tra" bật khi danh sách đã chọn không rỗng. Dạng đó cần thêm cách báo "đã điền đủ" vào `ExerciseType`.
- Trình đọc màn hình: test chỉ chứng minh Android nhận đúng một báo đổi, không chứng minh TalkBack đọc cả bảng.

## 7. Điều kiện dừng riêng

- T-009 hay T-011 chưa merge: không bắt đầu. Đã merge thì việc đầu tiên của task là chạy lại mục 4 (mục 4, bước 1); lần chạy lại này đỏ vì lý do khác với plan ghi thì dừng.
- Trên code đã merge, một số đo ở mục 3.1 chỉ đạt được bằng cách đổi số trong test: dừng. Hàm của T-009 hay T-011 chỉ đổi tên hay chữ ký thì sửa lời gọi, không dừng.
- `PanelSpeechTest` chỉ xanh được khi nới câu kiểm: dừng, vì bảng khi đó có thể không được đọc.

## 8. Câu hỏi cho người duyệt

1. Khoảng bỏ qua lần chạm thứ hai là 500 ms? Trả lời (AI theo ADR-1008): đồng ý, lý do ở mục 3.1.
2. Sai lần cuối mà câu không có giải thích chung thì hiện gì? Trả lời (AI theo ADR-1008): hiện lời giải thích riêng của lựa chọn đã chọn; không có cả hai thì bỏ dòng. Spec KB-4 đã ghi.
3. Câu có từ hai từ trở lên có Hán Việt thì ghi thế nào? Trả lời (AI theo ADR-1008): mỗi khối ghi rõ của từ nào bằng chữ Hán, cả khối cùng nghĩa lẫn khối cảnh báo. Chỉ một từ có Hán Việt thì giữ như thiết kế. Spec KB-3 đã ghi, plan T-009 đã có tham số `word`.
4. Đăng ký dạng bài bằng `@Binds @IntoSet` ngay trong file của từng dạng, hai dạng trùng `type` thì app báo lỗi khi tạo danh sách? Trả lời (AI theo ADR-1008): đồng ý. Thêm dạng mới không sửa file nào của dạng khác.
5. Cho bảng tự đọc bằng vùng `liveRegion` luôn có sẵn, cao 1 px khi rỗng? Trả lời (AI theo ADR-1008): đồng ý. Các cách khác đã loại ở mục 3.1; còn phải nghe trên máy thật.
6. Bảng cao nhất 2/3 phần dưới thanh trên? Trả lời (AI theo ADR-1008): đồng ý. Thiết kế không vẽ trường hợp chữ rất lớn; không giới hạn thì câu hỏi bị che hết.
7. Có gộp `markChinese` với `hanziInText` của T-010 không? Trả lời (AI theo ADR-1008): không gộp ở T-012, có thể gộp sau, vì hai hàm khác nhau ở dấu câu, chữ ngoài BMP và cỡ chữ.
8. Năm ảnh cùng tên ảnh thiết kế ở task này vẽ bằng dạng bài giả, còn T-014 cũng phải chụp đúng năm tên đó trong cùng module. Đề xuất: T-012 giữ năm ảnh; T-014 đổi năm test đó sang dạng chọn nghĩa thật rồi ghi lại ảnh, và ghi năm ảnh vào mục 3.2 của plan T-014. Trả lời (AI theo ADR-1008): đồng ý.
9. Tiêu chí E là 2 nên phải chạy thử bằng `scripts/check.sh` trước khi duyệt, mà T-009 và T-011 chưa merge. Duyệt theo kết quả trên bản sao, hay chờ hai ticket đó? Trả lời (AI theo ADR-1008): duyệt theo kết quả `scripts/check.sh` và `:app:assembleStagingRelease` trên bản sao đã ghép T-008 (đã merge), T-009, T-011 và T-012 (mục 4.1). Vẫn phải chạy lại mục 4 khi bắt đầu task, sau khi T-009 và T-011 merge; đó là việc đầu tiên của task, không phải điều kiện để bắt đầu.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-03.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-03, phiên bản plan 1

- **Kết quả:** đã merge (887411f)
- **Nhánh, PR:** `claude/T-012-khung-cau-hoi`, PR #23
- **Đã làm:** khung câu hỏi, bảng phản hồi và chỗ cắm dạng câu (`ExerciseType` qua Hilt). 33 file, đúng mục 3.2; 24 file chữ trùng khối code của plan, trừ một dòng của `FeedbackPanel.kt` và một test ở lượt sửa
- **Test viết trước:** 55 test ở e7f35b6, 46 đỏ đúng lý do, 9 test ảnh xanh. Code kèm ảnh ở 1d95282, không sửa test
- **Rà soát độc lập:** 0 chặn, 1 nên sửa, 5 ghi chú. Điểm nên sửa: máy chủ trả `explanation` là chuỗi trắng thì bảng bỏ luôn lời giải thích riêng `whyWrong` khi sai lần cuối, trái KB-4. Đã sửa ở 758dee6, test viết trước và đỏ đúng lý do; rà lại phần sửa không còn điểm nào
- **Kết quả CI:** xanh, ảnh vẽ trên macOS khớp với Linux; trên máy `scripts/check.sh` qua, 3048 test, 137 ảnh, `:app:assembleStagingRelease` qua; 17/17 đột biến mà mục 4 yêu cầu chạy lại đều đỏ đúng test
- **Lệch so với plan:** dòng chọn lời giải thích của `FeedbackPanel.kt` khác khối code ở mục 3 (lỗi của plan); đột biến áp bằng bản vá trong một script, trả lại bằng `git checkout`
- **Việc còn lại:** T-021 chặn nút "Kiểm tra" khi câu nghe chưa có file, phải xong trước khi mở màn bài học; T-015 truyền đúng danh sách dạng câu đã đăng ký và có test, vì dạng chưa đăng ký làm app dừng; T-017 nghe TalkBack trên máy thật khi bảng phản hồi mở; nút cờ báo lỗi và màu thanh của pinyin trong lời giải thích chưa có
- **Cần người xem:** 9 ảnh chuẩn mới `LessonScreen_*` ở `core/exercise/src/test/screenshots/`
