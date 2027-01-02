---
ticket: T-014
title: Module core:exercise, câu chọn nghĩa
status: done
version: 1
risk_score: 9
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-014: CÂU CHỌN NGHĨA

## 1. Tóm tắt

Thêm dạng bài thật đầu tiên vào `:core:exercise`: `ChooseMeaning`, với ba kiểu đề `hanzi`, `listen`, `text`, và thành phần `ListenPrompt`. Kèm theo là các sửa đổi nhỏ ở khung và ở `:core:designsystem` mà dạng này cần: đặt từ ở giữa chỗ trống, loa lớn, câu dài ngắt dòng giữa hai từ, nhãn kết quả không làm vỡ từ. Toàn bộ code, test và khung nằm trong plan, đã chạy thử (mục 4.1). Kiểm bằng 61 test mới, 12 ảnh chuẩn mới và một ảnh ghi lại.

**Nền.** Nhánh chính ở `0f1227b`, đã có T-021 (`66f9d6a`). Plan dùng `SoundsWithNotice`, `SoundTextButton`, `LessonSounds`, `panelRegion` và các file test của T-021. Nhánh chính đổi thêm sau commit đó thì làm theo bước so file ở mục 3.1.

## 2. Hiểu yêu cầu

Ticket xử lý các kịch bản sau trong `features/lesson/spec.md`:

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-13 | Đề `hanzi` có loa, lựa chọn là nghĩa tiếng Việt | Chỉ vẽ `prompt.hanzi`. Các từ khác trong `wordIds` chỉ vào phần Hán Việt của bảng |
| KB-13 | Đề `listen` tự phát một lần, chỉ thấy loa; chữ Hán hiện khi câu đã xong | Câu xong là trả lời đúng, hay sai lần cuối. Trước đó chữ Hán không có trong cây giao diện, nên trình đọc màn hình cũng không gặp |
| KB-13 | Đề `text`: lựa chọn là chữ Hán kèm pinyin, pinyin theo công tắc | Loa chỉ có khi câu đã xong, theo hợp đồng dữ liệu, mục 3: nghe được từ thì biết đáp án |
| KB-13 | Đề gồm từ hai từ trở lên thì tiêu đề gọi là "câu", không gọi là "từ" | Đếm từ trong chính `prompt.hanzi`, không đếm `wordIds`. Cách đếm ở mục 3.1 |
| KB-13 | Chọn "đông và tây" thì lời giải thích nói đó là nghĩa từng chữ | Lấy `whyWrong` của đúng lựa chọn đã chọn |
| KB-3, KB-4 | Phản hồi đúng, sai lần đầu, sai lần cuối | Bảng đã có ở T-012. Task này đưa nội dung thật vào và vẽ lại chín ảnh của khung bằng dạng thật |
| KB-43 | 360 x 640, chữ 200%, xoay ngang, chế độ tối, trình đọc màn hình | Phần của dạng này: đề và các lựa chọn |

Ngoài phạm vi, theo ticket: tiêu chí hai lựa chọn của KB-4 (T-022), tiêu chí bảng nghĩa vẫn đóng của KB-4 (lát 5).

Thiết kế tham chiếu: `features/lesson/design/README.md`, mục 2.1, 2.3 và 6; `features/lesson/design/context/`: `LessonScreen_choose-meaning_light.md`, `LessonScreen_correct_*.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_*.md`, `LessonScreen_tone-contrast_light.md` (số đo của `ListenPrompt`), `components.md`, mục 4. Ảnh trong `design/screens/`: `LessonScreen_choose-meaning_light`, `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`. Kiểu `listen`, kiểu `text` và đề là cả câu không có ảnh thiết kế.

ADR liên quan: ADR-0001, ADR-0008, ADR-0020, ADR-0029, ADR-0031, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write, kể cả các file ghi "Sửa" ở mục 3.2: khối code là toàn bộ nội dung mới của file.

**So nền trước khi ghi đè.** Với mỗi file "Sửa", chạy `git rev-parse --short=10 HEAD:<tệp>` và so với bảng này. Khớp thì ghi đè. Không khớp thì nhánh chính đã đổi file: giữ phần của nhánh chính, chỉ đưa phần thay đổi của T-014 vào, rồi chạy lại mọi dòng đột biến của file đó (mục 4). Nhất là `QuestionAudio.kt`: bản trong plan đã gồm cách đo của `NoticeHeight` mà T-021 sửa (bề rộng không giới hạn, chiều cao tối đa ít nhất 1 px), không được làm mất.

| File "Sửa" | Mã nội dung ở nền đã thử |
| --- | --- |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt` | `f2ead288b5` |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt` | `9bb1c4b65b` |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanziText.kt` | `caf43ac761` |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/SentenceLine.kt` | `b7d1e2f938` |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWord.kt` | `64b2328756` |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWordHeadline.kt` | `d6692e8bc4` |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt` | `7f77180a4e` |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt` | `432979237a` |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt` | `88986c016c` |
| `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt` | `010752938f` |
| `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundFixture.kt` | `c89251c946` |
| `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundTestBase.kt` | `80517cf395` |
| `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameScreenshotTest.kt` | `1c640f7ac1` |
| `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt` | `26d7467f97` |
| `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AudioButtonTest.kt` | `11296476bf` |
| `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SentenceLineTest.kt` | `7124781833` |
| `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordTest.kt` | `df659a0023` |

**Dạng bài.**

- `ChooseMeaning` và module Hilt (`@Binds @IntoSet`) ở cùng file, theo lời dặn của plan T-012, mục 6. `ExerciseTypeRegistry` không phải sửa.
- `piecesOf` cắt `prompt.hanzi` theo các từ trong `wordIds`, từ dài khớp trước. Từ khớp thì có pinyin; chữ không có từ vẫn hiện, không có pinyin, không đoán.
- Tối đa bốn chữ và không có dấu câu thì vẽ bằng `ToneWordHeadline`, tự chọn cỡ: bốn chữ cỡ Large còn vừa một dòng cạnh loa ở khung 411. Dài hơn, hay có dấu câu, thì vẽ bằng `SentenceLine` cỡ Medium, loa bên phải, để các lựa chọn không bị đẩy khỏi màn.
- Mỗi chỗ có loa nằm trong một `SoundsWithNotice`, theo plan T-021, mục 6. Ở kiểu `text`, loa và dòng báo lỗi chỉ có khi câu đã xong.
- Kiểu `text` có nhiều từ thì mỗi từ một loa, tên đọc "Nghe 谢谢", để hai loa không trùng tên.

**Tiêu đề: "từ" hay "câu".** `hasSeveralWords` đếm trên các mảnh của `piecesOf`:

- Mỗi từ khớp là một từ. Dấu câu không tính.
- Chữ Hán không có từ nào trong `wordIds` cũng tính, miễn là đề có ít nhất một từ khớp. Nhờ vậy `是老师` với `wordIds` chỉ có `老师` vẫn là câu.
- Từ hai trở lên thì dùng "Câu này nghĩa là gì?" hay "Câu bạn nghe có nghĩa là gì?". Một thì giữ chữ của thiết kế.
- Không từ nào khớp thì giữ "Từ này", kể cả khi đề dài: không có gì nói đề gồm mấy từ. Hợp đồng đòi câu có `wordIds`, nên chỉ gặp khi dữ liệu sai.
- Không dùng số phần tử của `wordIds`: hợp đồng cho phép `wordIds` có từ không nằm trong đề, nên câu hỏi về một từ có thể bị gọi là câu.
- Không dùng chung ngưỡng bốn chữ của phần vẽ: `谢谢老师` vẽ cỡ lớn như một từ nhưng là hai từ.

**Sửa khung (`:core:exercise`).**

- `ExerciseType.centeredPart`, mặc định `null` và không đổi gì: phần có số thứ tự đó đứng giữa chỗ trống, các phần sau sát đáy, khi người học còn chọn được. Bảng mở thì mọi phần ở trên. `Content` không biết chiều cao còn lại nên dạng bài không tự làm được.
- `SoundButton(large)`, `SoundTextButton(style)`, `SoundsWithNotice(noticeAlign)`: ba tham số có giá trị mặc định như cũ.

**Sửa `:core:designsystem`.**

| Thành phần | Đổi gì | Nơi đang dùng |
| --- | --- | --- |
| `SyllableFlow` (nội bộ, `ToneWord.kt`) | Ngắt dòng giữa hai từ. Trước đây ngắt giữa hai âm tiết bất kỳ, nên 东西 có thể bị tách làm hai dòng. Từ rộng hơn cả dòng vẫn ngắt trong từ | `ToneWord`, `SentenceLine` |
| `ToneWord`, `ToneWordHeadline` | Tham số `wordLengths`, mặc định một từ. Nơi gọi cũ không phải sửa | `ToneWordCatalog`, `SentenceCatalog`, `ChooseMeaning` |
| `SentenceLine` | Tự tính `wordLengths` từ các mảnh. Hành vi đổi cho mọi nơi gọi: ngắt giữa từ, dấu câu đi cùng từ trước nó | `SentenceCatalog`, `ChooseMeaning` |
| `AnswerOption` | Nhãn kết quả xuống dưới chữ khi để cạnh nhau làm một từ bị ngắt ở giữa. Đã thấy với "đường nghiêng" và với `出租车` cạnh "Your answer", chữ 200%, khung 360. Ở cỡ chữ thường (đo với lựa chọn rộng 328 dp, nhãn "Your answer", cỡ chữ Hán thường), từ 3 tới 6 chữ Hán vẫn có nhãn ở bên phải; từ 7 chữ Hán liền trong `HanziText` thì nhãn xuống dưới | `QuestionParts` (mọi dạng có lựa chọn), `AnswerCatalog` |
| `HanziText`, và mỗi từ trong `SyllableFlow` | Khi nơi chứa hỏi bề rộng nhỏ nhất thì trả lời bằng bề rộng của cả từ (`Modifier.keptWhole`). Chữ Hán ngắt được giữa hai chữ bất kỳ, nên trước đây câu trả lời là một chữ, và `AnswerOption` tưởng còn đủ chỗ. Cách đo và cách vẽ không đổi; chữ dài hơn cả lựa chọn vẫn xuống dòng | `AnswerOption` là nơi duy nhất hỏi bề rộng nhỏ nhất của chữ Hán |
| `AudioButton` | Tham số `large`, mặc định `false`: 140 x 140, bo `Radius.lg`, hình `Sizes.iconXl` (`LessonScreen_tone-contrast_light.md`) | `QuestionAudio`, `TopBarCatalog` |

**Giới hạn mới của `AnswerOption`.** Lựa chọn hỏi bề rộng nhỏ nhất của nội dung (`minIntrinsicWidth`) trước khi đo. Nội dung dựng trên `SubcomposeLayout` (`ToneWordHeadline`, `BoxWithConstraints`, `LazyRow`) không trả lời được, và Compose dừng app. KDoc của `AnswerOption` ghi điều này, `AnswerOptionTest.contentThatComposesWhileItIsMeasured_isNotAllowed` giữ nó. Lỗi xảy ra ở mọi trạng thái của lựa chọn, nên test đầu tiên của một dạng bài mới sẽ gặp ngay.

**Chữ hiển thị.** File `strings_choose_meaning.xml`, năm khóa, đúng bảng chữ ở `design/README.md`, mục 2.1:

| Khóa | en | vi | Khi nào |
| --- | --- | --- | --- |
| `exercise_choose_meaning_title` | What does this word mean? | Từ này nghĩa là gì? | `hanzi`, một từ |
| `exercise_choose_meaning_sentence_title` | What does this sentence mean? | Câu này nghĩa là gì? | `hanzi`, từ hai từ |
| `exercise_choose_meaning_listen_title` | What does the word you hear mean? | Từ bạn nghe có nghĩa là gì? | `listen`, một từ |
| `exercise_choose_meaning_listen_sentence_title` | What does the sentence you hear mean? | Câu bạn nghe có nghĩa là gì? | `listen`, từ hai từ |
| `exercise_choose_hanzi_title` | Which word has this meaning? | Từ nào có nghĩa này? | `text` |

**Khác thiết kế, có chủ ý.** Hai chỗ do khung và thành phần có sẵn, để nguyên:

| Chỗ khác | Nguyên nhân | Vì sao để nguyên |
| --- | --- | --- |
| `choose-meaning_light`: các lựa chọn cao hơn 8 dp, từ và loa cao hơn khoảng 4 dp | Vùng cuộn của khung có đệm đáy 16, thiết kế 8 (T-012) | Đổi thì mọi dạng bài đổi theo. T-017 xem lại khi ghép màn |
| Cả sáu ảnh: chữ Hán lớn gần pinyin hơn khoảng 7 dp | Thành phần chữ kèm thanh của `:core:designsystem` (T-008) | Dùng chung cho mọi màn. Chữ không đè nhau, kể cả ở chữ 200% |

**Chưa có, để lát sau:**

- Nút cờ báo lỗi ở góc bảng phản hồi: KB-7, lát 5. Chưa có ticket.
- Màu thanh và chữ đậm của pinyin nằm trong lời giải thích: dữ liệu không đánh dấu đoạn nào là pinyin, nên phải thêm trường vào hợp đồng dữ liệu trước. Chưa có ticket.

Kiểu `listen` xếp loa lớn trên, "Nghe chậm" dưới, cùng trục giữa, theo `components.md`, mục 4, phần `ListenPrompt`. Dạng này không có chỗ nào đặt loa và "Nghe chậm" cạnh nhau trên một hàng.

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** What an [AnswerOption] shows. The three states with a result also have a word and an icon, never only a color. */
enum class AnswerState {
    Default,

    /** Chosen, not checked yet. */
    Selected,

    /** Chosen, and right. */
    Correct,

    /** Right, but the learner chose another one. */
    Solution,

    /** Chosen, and wrong. */
    Wrong,

    /** Neither chosen nor right, once the question is over. */
    Faded,
}

/** One answer to choose from, as plain text. */
@Composable
fun AnswerOption(
    text: String,
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = state.canBeChosen,
) {
    AnswerOption(state = state, onClick = onClick, modifier = modifier, enabled = enabled) { Text(text = text) }
}

/**
 * One answer to choose from. Text in [content] takes the color and the style of the option unless it sets its own.
 * While feedback is shown an option keeps its state but takes no taps, so the caller sets [enabled] to false for
 * [AnswerState.Default] too. Put `Modifier.selectableGroup()` on the parent of the options of a question.
 *
 * [content] must not hold anything built on `SubcomposeLayout`: [ToneWordHeadline], `BoxWithConstraints`, `LazyRow`.
 * The option asks how narrow its content can get before it measures it, and Compose stops the app when such a layout is
 * asked. [HanziText], [ToneWord] and [SentenceLine] are fine, and keep a Chinese word whole beside the mark; a plain
 * `Text` with Chinese does not.
 */
@Composable
fun AnswerOption(
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = state.canBeChosen,
    content: @Composable () -> Unit,
) {
    val look = state.look()
    val shape = RoundedCornerShape(Radius.md)
    CompositionLocalProvider(LocalContentColor provides look.content) {
        BesideOrAbove(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.answer)
                .clip(shape)
                .background(look.container)
                .border(look.borderWidth, look.border, shape)
                .selectable(
                    selected = state.isChosen,
                    enabled = enabled,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                // Compose draws the border inside the option; the design adds it to the padding.
                .padding(horizontal = Spacing.md + look.borderWidth, vertical = Spacing.sm + look.borderWidth),
            content = { ProvideTextStyle(MaterialTheme.typography.titleSmall, content) },
            mark = { state.mark?.let { ResultMark(it) } },
        )
    }
}

/**
 * [mark] at the right of [content]. With large text a mark can leave so little room that a word of the content would
 * break in the middle; then it goes under the content, which gets the whole width.
 */
@Composable
private fun BesideOrAbove(
    content: @Composable () -> Unit,
    mark: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            Box { content() }
            Box { mark() }
        },
        modifier = modifier,
    ) { (contentPart, markPart), constraints ->
        val side = markPart.measure(constraints.copy(minWidth = 0, minHeight = 0))
        val sideWidth = if (side.width > 0) side.width + Spacing.smd.roundToPx() else 0
        val widthBeside = (constraints.maxWidth - sideWidth).coerceAtLeast(0)
        val isBeside = contentPart.minIntrinsicWidth(Constraints.Infinity) <= widthBeside
        val width = if (isBeside) widthBeside else constraints.maxWidth
        val main = contentPart.measure(Constraints(minWidth = width, maxWidth = width))
        val markTop = if (isBeside) 0 else main.height + Spacing.xs.roundToPx()
        val height = maxOf(constraints.minHeight, main.height, markTop + side.height)
        layout(constraints.maxWidth, height) {
            if (isBeside) {
                main.placeRelative(0, Alignment.CenterVertically.align(main.height, height))
                val sideLeft = constraints.maxWidth - side.width
                side.placeRelative(sideLeft, Alignment.CenterVertically.align(side.height, height))
            } else {
                main.placeRelative(0, 0)
                side.placeRelative(0, markTop)
            }
        }
    }
}

@Composable
private fun ResultMark(mark: Mark) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(mark.text), style = MaterialTheme.typography.labelMedium)
        Icon(
            painter = painterResource(if (mark.right) R.drawable.ic_check else R.drawable.ic_close),
            // "Your answer" alone does not say that it is wrong; the words of the other two do say they are right.
            contentDescription = if (mark.right) null else stringResource(R.string.exercise_answer_wrong_description),
            modifier = Modifier.size(Sizes.icon),
        )
    }
}

private class Mark(@param:StringRes val text: Int, val right: Boolean)

private class AnswerLook(val container: Color, val content: Color, val border: Color, val borderWidth: Dp)

private val AnswerState.canBeChosen: Boolean
    get() = this == AnswerState.Default || this == AnswerState.Selected

private val AnswerState.isChosen: Boolean
    get() = this == AnswerState.Selected || this == AnswerState.Correct || this == AnswerState.Wrong

private val AnswerState.mark: Mark?
    get() = when (this) {
        AnswerState.Correct -> Mark(R.string.exercise_feedback_correct, right = true)
        AnswerState.Solution -> Mark(R.string.exercise_answer_correct, right = true)
        AnswerState.Wrong -> Mark(R.string.exercise_answer_yours, right = false)
        AnswerState.Default, AnswerState.Selected, AnswerState.Faded -> null
    }

@Composable
private fun AnswerState.look(): AnswerLook {
    val scheme = MaterialTheme.colorScheme
    val app = AppTheme.colors
    return when (this) {
        AnswerState.Default -> AnswerLook(scheme.surface, scheme.onSurface, scheme.outline, StrokeWidth.hair)

        AnswerState.Selected ->
            AnswerLook(scheme.primaryContainer, scheme.onPrimaryContainer, scheme.primary, StrokeWidth.thin)

        AnswerState.Correct, AnswerState.Solution ->
            AnswerLook(app.successContainer, app.onSuccessContainer, app.success, StrokeWidth.thin)

        AnswerState.Wrong -> AnswerLook(scheme.errorContainer, scheme.onErrorContainer, scheme.error, StrokeWidth.thin)

        AnswerState.Faded ->
            AnswerLook(scheme.surfaceVariant, scheme.onSurfaceVariant, scheme.surfaceVariant, StrokeWidth.hair)
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

enum class AudioButtonState {
    /** The sound file is still being loaded. The button takes no taps. */
    Loading,
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart. Set [failureInView] when `exercise_listen_failed` is shown next to the button.
 * [large] is the look for a question that is only heard.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
    failureInView: Boolean = false,
    large: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Loading -> null
        AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    val iconSize = if (large) Sizes.iconXl else Sizes.icon
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(if (large) LargeAudio else Sizes.audio)
            .audioSemantics(state, contentDescription, failureInView),
        enabled = state != AudioButtonState.Loading,
        shape = RoundedCornerShape(if (large) Radius.lg else Radius.md),
        color = container,
        contentColor = content,
        border = if (state == AudioButtonState.Failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon == null) {
                // The state of the button already says it is loading, so the spinner itself stays silent.
                Box(modifier = Modifier.clearAndSetSemantics {}) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(iconSize),
                        color = content,
                        strokeWidth = StrokeWidth.thin,
                    )
                }
            } else {
                Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(iconSize))
            }
        }
    }
}

private val LargeAudio = Sizes.pad / 2

/**
 * What a screen reader says for a button that plays [name], the same for every look such a button has. After a failed
 * load the name becomes "Try again, [name]". With [failureInView] the words on screen say what went wrong, so the button
 * does not say it a second time.
 */
@Composable
fun Modifier.audioSemantics(state: AudioButtonState, name: String, failureInView: Boolean = false): Modifier {
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenState = when (state) {
        AudioButtonState.Loading -> stringResource(R.string.exercise_listen_loading)
        AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> if (failureInView) null else stringResource(R.string.exercise_listen_failed)
    }
    return semantics {
        role = Role.Button
        contentDescription = if (state == AudioButtonState.Failed) "$retry, $name" else name
        if (spokenState != null) stateDescription = spokenState
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanziText.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi

/**
 * Chinese text without pinyin, such as an answer. It wraps when it is wider than its room, but a parent that asks how
 * narrow it can get, such as [AnswerOption], is told the width of all of it.
 */
@Composable
fun HanziText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.textStyles.hanziMedium,
    color: Color = Color.Unspecified,
    hanziScale: Float = LocalHanziScale.current,
) {
    Text(
        text = spokenHanzi(text),
        modifier = modifier.keptWhole(),
        color = color,
        style = style.scaledHanzi(hanziScale),
    )
}

/**
 * Chinese may break between any two characters, so the narrowest a word can get is one character, and a parent that asks
 * would think that it fits nearly anywhere. With this it answers with the width of the whole word. Nothing else changes.
 */
internal fun Modifier.keptWhole(): Modifier = this then KeptWhole

private object KeptWhole : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurable: IntrinsicMeasurable, height: Int): Int =
        measurable.maxIntrinsicWidth(height)
}

/**
 * [hanzi] for a screen reader, then [reading] when there is one. The language must be in the text itself: the one in a
 * [TextStyle] does not reach the screen reader, and a content description is a plain string without a language.
 */
internal fun spokenHanzi(hanzi: String, reading: String = ""): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(localeList = HanziLocale)) { append(hanzi) }
    if (reading.isNotEmpty()) append(", $reading")
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/SentenceLine.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

sealed interface SentencePiece {
    data class Word(val syllables: List<ToneSyllable>) : SentencePiece

    /** Text without a word: punctuation, or characters whose word is missing. */
    data class Plain(val text: String) : SentencePiece
}

/**
 * A sentence with its punctuation. Breaks between two words, inside a word only when it is wider than the line; a mark
 * stays on the line of its character. Nothing says where a word in [SentencePiece.Plain] ends, so it breaks anywhere.
 *
 * [showContour] adds pitch lines to a size that has them; without [showPinyin] they do not show. A screen reader gets
 * the whole sentence as one Chinese text, without pinyin: find it in a test with `hasText("这是什么？")`.
 */
@Composable
fun SentenceLine(
    pieces: List<SentencePiece>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    showContour: Boolean = size == ToneWordSize.Large,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
) {
    val metrics = size.metrics(hanziScale)
    val spoken = spokenHanzi(pieces.joinToString("") { it.string })
    SyllableFlow(
        groups = groupPieces(pieces),
        wordLengths = pieces.flatMap { it.wordLengths },
        metrics = metrics.copy(
            contour = metrics.contour.takeIf { showContour },
            gap = Spacing.xs,
            bareGap = 0.dp,
            minWidth = if (size == ToneWordSize.Large) 0.dp else metrics.minWidth,
        ),
        showPinyin = showPinyin,
        color = color,
        modifier = modifier.clearAndSetSemantics { text = spoken },
    )
}

private val SentencePiece.string: String
    get() = when (this) {
        is SentencePiece.Word -> syllables.joinToString("") { it.hanzi }
        is SentencePiece.Plain -> text
    }

/** Syllables in each word of this piece. Every character outside a word counts as one. */
private val SentencePiece.wordLengths: List<Int>
    get() = when (this) {
        is SentencePiece.Word -> listOf(syllables.size)
        is SentencePiece.Plain -> text.symbols().filter { it.isCharacterOfAWord() }.map { 1 }
    }

/** Marks that open something, so they belong to the character after them. */
private const val OPENING_MARKS = "“‘《（「『【〈"

/**
 * The syllables of a sentence, each with the punctuation beside it, so no line starts with "。" or ends with "《".
 * Every letter, digit or character outside a word is a syllable without a reading.
 */
internal fun groupPieces(pieces: List<SentencePiece>): List<SyllableGroup> {
    val groups = mutableListOf<SyllableGroup>()
    var before = ""

    fun addSyllable(syllable: ToneSyllable) {
        groups += SyllableGroup(syllable, before = before)
        before = ""
    }

    fun attachToLast(mark: String) {
        val last = groups.removeAt(groups.lastIndex)
        groups += last.copy(after = last.after + mark)
    }

    fun addPlain(mark: String) {
        when {
            mark.isCharacterOfAWord() -> addSyllable(ToneSyllable(hanzi = mark, pinyin = "", tone = null))

            // A mark after one that still waits for its character waits too, which keeps their order.
            mark in OPENING_MARKS || before.isNotEmpty() || groups.isEmpty() -> before += mark

            else -> attachToLast(mark)
        }
    }

    pieces.forEach { piece ->
        when (piece) {
            is SentencePiece.Word -> piece.syllables.forEach(::addSyllable)
            is SentencePiece.Plain -> piece.text.symbols().forEach(::addPlain)
        }
    }
    when {
        before.isEmpty() -> Unit
        groups.isEmpty() -> groups += SyllableGroup(ToneSyllable(hanzi = before, pinyin = "", tone = null))
        else -> attachToLast(before)
    }
    return groups
}

/** The code points of this text, so a character of two [Char]s stays whole. */
private fun String.symbols(): List<String> = codePoints().toArray().map { String(Character.toChars(it)) }

/** 〇 is ideographic but not a letter. */
private fun String.isCharacterOfAWord(): Boolean = codePointAt(0).let {
    Character.isLetterOrDigit(it) || Character.isIdeographic(it)
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWord.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTypography
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi

enum class ToneWordSize { Display, DisplayCompact, Large, Medium, Small }

/**
 * A word in one fixed size. Breaks between syllables when it is wider than its parent. For several words in a row give
 * [wordLengths], the number of syllables of each: then it breaks between words first.
 *
 * Without [showPinyin] the pitch lines go too, because they also tell the reading. The same happens to one syllable
 * whose reading is not known.
 *
 * A screen reader gets the word as one text: the characters, in Chinese, then the pinyin while it shows. Find it in a
 * test with `hasText("东西", substring = true)`. Hiding pinyin does not hide the characters from a screen reader: a
 * question about the reading must wrap the word in a `Box` with its own `clearAndSetSemantics`.
 */
@Composable
fun ToneWord(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
    wordLengths: List<Int> = listOf(syllables.size),
) {
    val spoken = spokenHanzi(
        hanzi = syllables.joinToString("") { it.hanzi },
        reading = if (showPinyin) pinyinOf(syllables) else "",
    )
    SyllableFlow(
        groups = syllables.map { SyllableGroup(it) },
        wordLengths = wordLengths,
        metrics = size.metrics(hanziScale),
        showPinyin = showPinyin,
        color = color,
        modifier = modifier.clearAndSetSemantics { text = spoken },
    )
}

/** Styles and distances of a [ToneWordSize]. */
internal data class ToneWordMetrics(
    val hanzi: TextStyle,
    val pinyin: TextStyle,
    /** Height of the pitch line, null for a size without one. */
    val contour: Dp?,
    /** Between two syllables while pinyin shows. */
    val gap: Dp,
    /** Between two syllables while pinyin is hidden. */
    val bareGap: Dp = 0.dp,
    val minWidth: Dp = 0.dp,
)

internal fun ToneWordSize.metrics(hanziScale: Float): ToneWordMetrics {
    val styles = AppTextStyles
    val metrics = when (this) {
        ToneWordSize.Display -> ToneWordMetrics(
            hanzi = styles.hanziDisplay,
            pinyin = styles.pinyinLarge,
            contour = Sizes.contourDisplay,
            gap = Spacing.md,
            bareGap = Spacing.md,
        )

        ToneWordSize.DisplayCompact -> ToneWordMetrics(
            hanzi = styles.hanziDisplayCompact,
            pinyin = styles.pinyinMedium,
            contour = Sizes.contourDisplayCompact,
            gap = Spacing.md,
            bareGap = Spacing.md,
        )

        ToneWordSize.Large -> ToneWordMetrics(
            hanzi = styles.hanziLarge,
            pinyin = styles.pinyinMedium,
            contour = Sizes.contourLarge,
            gap = Spacing.sm,
            minWidth = Sizes.syllableLarge,
        )

        ToneWordSize.Medium -> ToneWordMetrics(
            hanzi = styles.hanziMedium,
            pinyin = styles.pinyinSmall,
            contour = null,
            gap = Spacing.xs,
        )

        ToneWordSize.Small -> ToneWordMetrics(
            hanzi = styles.hanziSmall,
            pinyin = AppTypography.labelSmall,
            contour = null,
            gap = Spacing.xs,
            minWidth = SmallSyllableWidth,
        )
    }
    return metrics.copy(hanzi = metrics.hanzi.scaledHanzi(hanziScale))
}

private val SmallSyllableWidth = 32.dp

/** These metrics without the room that only pinyin needs, when it is hidden: characters then stand as in plain text. */
internal fun ToneWordMetrics.spacedFor(showPinyin: Boolean): ToneWordMetrics =
    if (showPinyin) this else copy(gap = bareGap, minWidth = 0.dp)

/** One syllable with the punctuation that stays on its line: [before] opens, [after] closes. */
internal data class SyllableGroup(val syllable: ToneSyllable, val before: String = "", val after: String = "")

/**
 * Syllables side by side, with their characters on one line. The first of [wordLengths] is the number of [groups] in the
 * first word, and so on. Breaks between two words, and between two groups of a word that is wider than the line.
 */
@Composable
internal fun SyllableFlow(
    groups: List<SyllableGroup>,
    wordLengths: List<Int>,
    metrics: ToneWordMetrics,
    showPinyin: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val spaced = metrics.spacedFor(showPinyin)
    Lines(spaced.gap, modifier) {
        groups.inWords(wordLengths).forEach { word ->
            Lines(spaced.gap, Modifier.keptWhole()) {
                word.forEach { SyllableCell(it, spaced, showPinyin, color) }
            }
        }
    }
}

@Composable
private fun Lines(gap: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.Bottom,
    ) { content() }
}

/** What [lengths] do not cover stands alone. */
private fun List<SyllableGroup>.inWords(lengths: List<Int>): List<List<SyllableGroup>> {
    var rest = this
    val words = lengths.map { length -> rest.take(length).also { rest = rest.drop(length) } }
    return words.filter { it.isNotEmpty() } + rest.map { listOf(it) }
}

/** Punctuation stands beside the column of the syllable, so the pinyin stays above its own character. */
@Composable
private fun SyllableCell(group: SyllableGroup, metrics: ToneWordMetrics, showPinyin: Boolean, color: Color) {
    if (group.before.isEmpty() && group.after.isEmpty()) {
        SyllableColumn(group.syllable, metrics, showPinyin, color)
        return
    }
    // Not a Row, which would squeeze the last mark of a cell that is wider than the line.
    FlowRow(itemVerticalAlignment = Alignment.Bottom) {
        if (group.before.isNotEmpty()) CellText(group.before, metrics.hanzi, color)
        SyllableColumn(group.syllable, metrics, showPinyin, color)
        if (group.after.isNotEmpty()) CellText(group.after, metrics.hanzi, color)
    }
}

@Composable
private fun SyllableColumn(syllable: ToneSyllable, metrics: ToneWordMetrics, showPinyin: Boolean, color: Color) {
    Column(
        modifier = Modifier.widthIn(min = metrics.minWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val tone = syllable.knownTone
        if (showPinyin && tone != null) {
            metrics.contour?.let { ToneContour(tone = tone, height = it) }
            CellText(syllable.pinyin, metrics.pinyin, tone.textColor(onFocus = false))
        }
        CellText(syllable.hanzi, metrics.hanzi, color)
    }
}

@Composable
private fun CellText(text: String, style: TextStyle, color: Color) {
    Text(text = text, color = color, softWrap = false, maxLines = 1, style = style)
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWordHeadline.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import kotlin.math.ceil

/** A window from this height on has room for the largest word. */
private val TallWindow = 700.dp

/**
 * The word a question asks about: picks its size from the window and the width left beside [trailing], which is at the
 * right, or on its own line when no size leaves room for it. A lower window gives the word less height while
 * [feedbackOpen] says the answer is being shown. [wordLengths] is that of [ToneWord].
 *
 * Semantics are those of [ToneWord]. Do not put it in a parent that uses `IntrinsicSize`: it cannot be measured ahead.
 */
@Composable
fun ToneWordHeadline(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    showPinyin: Boolean = true,
    feedbackOpen: Boolean = false,
    hanziScale: Float = LocalHanziScale.current,
    wordLengths: List<Int> = listOf(syllables.size),
    trailing: @Composable () -> Unit = {},
) {
    val measurer = rememberTextMeasurer()
    val windowHeight = LocalWindowInfo.current.containerSize.height
    SubcomposeLayout(modifier) { constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = Spacing.sm.roundToPx()
        val side = subcompose(HeadlineSlot.Trailing) { Box { trailing() } }.single().measure(loose)
        val sideWidth = if (side.width > 0) side.width + gap else 0
        val sideHeight = if (side.width > 0) side.height + gap else 0
        val layout = chooseHeadline(
            windowHeight = windowHeight.toDp(),
            feedbackOpen = feedbackOpen,
            available = constraints.maxWidth,
            sideWidth = sideWidth,
            wordWidth = { toneWordWidth(measurer, syllables, it.metrics(hanziScale), showPinyin) },
        )
        val beside = layout is HeadlineLayout.Beside
        val size = when (layout) {
            is HeadlineLayout.Beside -> layout.size
            HeadlineLayout.Below -> ToneWordSize.Large
        }
        val room = if (beside && constraints.hasBoundedWidth) {
            loose.copy(maxWidth = constraints.maxWidth - sideWidth)
        } else {
            loose
        }
        val word = subcompose(HeadlineSlot.Word) {
            ToneWord(
                syllables = syllables,
                size = size,
                showPinyin = showPinyin,
                hanziScale = hanziScale,
                wordLengths = wordLengths,
            )
        }.single().measure(room)

        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else word.width + sideWidth
        val height = if (beside) maxOf(word.height, side.height) else word.height + sideHeight
        layout(constraints.constrainWidth(width), constraints.constrainHeight(height)) {
            if (beside) {
                word.placeRelative(0, (height - word.height) / 2)
                side.placeRelative(width - side.width, (height - side.height) / 2)
            } else {
                word.placeRelative(0, 0)
                side.placeRelative(0, word.height + gap)
            }
        }
    }
}

private enum class HeadlineSlot { Trailing, Word }

internal sealed interface HeadlineLayout {
    data class Beside(val size: ToneWordSize) : HeadlineLayout

    /** [ToneWordSize.Large] with the trailing part on its own line. */
    data object Below : HeadlineLayout
}

/** Widths are in px. [sideWidth] is the trailing part with the gap before it, 0 without a trailing part. */
internal fun chooseHeadline(
    windowHeight: Dp,
    feedbackOpen: Boolean,
    available: Int,
    sideWidth: Int,
    wordWidth: (ToneWordSize) -> Int,
): HeadlineLayout {
    val largest = when {
        windowHeight >= TallWindow -> ToneWordSize.Display
        feedbackOpen -> ToneWordSize.Large
        else -> ToneWordSize.DisplayCompact
    }
    return listOf(ToneWordSize.Display, ToneWordSize.DisplayCompact, ToneWordSize.Large)
        .filter { it >= largest }
        .firstOrNull { wordWidth(it) + sideWidth <= available }
        ?.let { HeadlineLayout.Beside(it) }
        ?: HeadlineLayout.Below
}

/**
 * The width in px that a [ToneWord] on one line needs. Every part is rounded as the layout rounds it: one px less moves
 * the last syllable to a second line.
 */
internal fun Density.toneWordWidth(
    measurer: TextMeasurer,
    syllables: List<ToneSyllable>,
    metrics: ToneWordMetrics,
    showPinyin: Boolean,
): Int {
    val spaced = metrics.spacedFor(showPinyin)
    val minWidth = spaced.minWidth.roundToPx()
    val widths = syllables.map { syllable ->
        val hanzi = textWidth(measurer, syllable.hanzi, spaced.hanzi)
        val reading = if (showPinyin && syllable.knownTone != null) {
            val contour = spaced.contour?.let { contourWidth(it).roundToPx() } ?: 0
            maxOf(contour, textWidth(measurer, syllable.pinyin, spaced.pinyin))
        } else {
            0
        }
        maxOf(minWidth, hanzi, reading)
    }
    // FlowRow rounds the gap up when it decides where a line breaks, and to the nearest px when it draws.
    val gap = ceil(spaced.gap.toPx()).toInt()
    return widths.sum() + gap * (syllables.size - 1).coerceAtLeast(0)
}

private fun Density.textWidth(measurer: TextMeasurer, text: String, style: TextStyle): Int =
    measurer.measure(text = text, style = style, softWrap = false, maxLines = 1, density = this).size.width
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaning.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject

/** Choose what a word means, or the word for a meaning (spec lesson, KB-13). */
internal class ChooseMeaning @Inject constructor() : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    override val centeredPart = 1

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) {
        when (val prompt = question.exercise.prompt) {
            is MeaningPrompt.Hanzi -> {
                PromptTitle(
                    question = question,
                    hanzi = prompt.hanzi,
                    ofWord = R.string.exercise_choose_meaning_title,
                    ofSentence = R.string.exercise_choose_meaning_sentence_title,
                )
                HanziPrompt(question, prompt.hanzi, prompt.audio)
            }

            is MeaningPrompt.Listen -> {
                PromptTitle(
                    question = question,
                    hanzi = prompt.hanzi,
                    ofWord = R.string.exercise_choose_meaning_listen_title,
                    ofSentence = R.string.exercise_choose_meaning_listen_sentence_title,
                )
                // Until then the characters are nowhere on screen, so a screen reader cannot find them either.
                if (question.isOver) {
                    HanziPrompt(question, prompt.hanzi, prompt.audio)
                } else {
                    ListenPrompt(question.audio, prompt.audio)
                }
            }

            is MeaningPrompt.Text -> {
                QuestionTitle(stringResource(R.string.exercise_choose_hanzi_title))
                MeaningInWords(question, prompt.text)
            }
        }
        AnswerOptions(question) { optionId ->
            when (val label = question.exercise.labelOf(optionId)) {
                is OptionLabel.Meaning -> Text(withChinese(label.text))
                is OptionLabel.Hanzi -> HanziOption(label, question.showPinyin)
            }
        }
    }

    @Composable
    override fun rightAnswer(exercise: ChooseMeaningExercise): String =
        when (val label = exercise.labelOf(exercise.answerId)) {
            is OptionLabel.Meaning -> label.text
            is OptionLabel.Hanzi -> label.hanzi
        }

    override fun whyWrong(exercise: ChooseMeaningExercise, answer: List<String>): String? =
        exercise.options.firstOrNull { it.id in answer }?.whyWrong
}

@Module
@InstallIn(SingletonComponent::class)
internal interface ChooseMeaningModule {
    @Binds
    @IntoSet
    fun chooseMeaning(type: ChooseMeaning): ExerciseType<*>
}

private fun ChooseMeaningExercise.labelOf(optionId: String): OptionLabel = options.first { it.id == optionId }.label

@Composable
private fun PromptTitle(question: Question<*>, hanzi: String, @StringRes ofWord: Int, @StringRes ofSentence: Int) {
    QuestionTitle(stringResource(if (question.piecesOf(hanzi).hasSeveralWords()) ofSentence else ofWord))
}

/** A word as large as the screen allows. Anything longer is a sentence, small enough to leave the options in sight. */
@Composable
private fun HanziPrompt(question: Question<*>, hanzi: String, audio: AssetPath) {
    val pieces = question.piecesOf(hanzi)
    val word = pieces.asOneWord()
    val sound = Sound(audio)
    SoundsWithNotice(question.audio, listOf(sound)) {
        if (word != null) {
            ToneWordHeadline(
                syllables = word,
                showPinyin = question.showPinyin,
                feedbackOpen = question.feedback != null,
                wordLengths = pieces.map { (it as? SentencePiece.Word)?.syllables?.size ?: 1 },
                trailing = { SoundButton(question.audio, sound) },
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SentenceLine(
                    pieces = pieces,
                    modifier = Modifier.weight(1f),
                    size = ToneWordSize.Medium,
                    showPinyin = question.showPinyin,
                )
                SoundButton(question.audio, sound)
            }
        }
    }
}

/** What the words sound like would tell which one is right, so they can only be heard once the question is over. */
@Composable
private fun MeaningInWords(question: Question<*>, text: String) {
    val heard = question.exercise.wordIds.distinct()
        .mapNotNull { id -> question.words[id]?.let { word -> word.audio?.let { word.hanzi to Sound(it) } } }
        .takeIf { question.isOver }
        .orEmpty()
    SoundsWithNotice(question.audio, heard.map { (_, sound) -> sound }) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = withChinese(text),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                heard.forEach { (hanzi, sound) ->
                    val name = if (heard.size > 1) "${sound.defaultName} $hanzi" else sound.defaultName
                    SoundButton(question.audio, sound, name = name)
                }
            }
        }
    }
}

@Composable
private fun HanziOption(label: OptionLabel.Hanzi, showPinyin: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        HanziText(label.hanzi)
        if (showPinyin) {
            Text(
                text = label.pinyin,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = AppTheme.textStyles.pinyinSmall,
            )
        }
    }
}

private fun Question<*>.piecesOf(hanzi: String) = piecesOf(hanzi, exercise.wordIds.mapNotNull { words[it] })

/** [hanzi] cut into the [words] the question asks about, which know their reading, and what is between them. */
internal fun piecesOf(hanzi: String, words: List<Word>): List<SentencePiece> {
    val longestFirst = words.filter { it.hanzi.isNotEmpty() }.sortedByDescending { it.hanzi.length }
    val pieces = mutableListOf<SentencePiece>()
    var start = 0
    while (start < hanzi.length) {
        val word = longestFirst.firstOrNull { hanzi.startsWith(it.hanzi, start) }
        val end = if (word != null) start + word.hanzi.length else hanzi.offsetByCodePoints(start, 1)
        pieces += word?.let { SentencePiece.Word(it.toneSyllables) } ?: SentencePiece.Plain(hanzi.substring(start, end))
        start = end
    }
    return pieces
}

/**
 * Counts what is in the prompt, since the question may also name words that are not. Characters without their word count
 * beside one that has it. Without any, nothing tells how many words there are.
 */
private fun List<SentencePiece>.hasSeveralWords() =
    any { it is SentencePiece.Word } && count { it is SentencePiece.Word || it.isPlainHanzi } > 1

private val SentencePiece.isPlainHanzi
    get() = this is SentencePiece.Plain && Character.isIdeographic(text.codePointAt(0))

/** Null when there is punctuation, or more characters than fit on one line in the size for a word. */
private fun List<SentencePiece>.asOneWord(): List<ToneSyllable>? = flatMap { piece ->
    when (piece) {
        is SentencePiece.Word -> piece.syllables

        is SentencePiece.Plain -> {
            if (!piece.isPlainHanzi) return null
            listOf(ToneSyllable(hanzi = piece.text, pinyin = "", tone = null))
        }
    }
}.takeIf { it.size <= LONGEST_WORD }

private const val LONGEST_WORD = 4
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
     * The part of [Content], counted from 0, that stands in the middle of the height left over while the learner can
     * still choose. The parts after it then stand at the bottom, near the thumb. Null keeps every part at the top, as
     * all of them are while the panel is open.
     */
    val centeredPart: Int? get() = null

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

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ListenPrompt.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** A question that is only heard: a large button, and the same file slowly. It plays by itself, see `LessonSounds`. */
@Composable
internal fun ListenPrompt(audio: QuestionAudio, file: AssetPath, modifier: Modifier = Modifier) {
    val sounds = listOf(Sound(file), Sound(file, slow = true))
    SoundsWithNotice(audio, sounds, modifier, noticeAlign = TextAlign.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SoundButton(audio, sounds.first(), large = true)
            SoundTextButton(audio, sounds.last(), style = AppButtonStyle.Text)
        }
    }
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.audioSemantics
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself. The real one comes from
 * [rememberQuestionAudio].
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

/** "Nghe" or "Nghe chậm": two buttons for the same file must not have the same name. */
internal val Sound.defaultName: String
    @Composable get() =
        stringResource(if (slow) R.string.exercise_action_listen_slow else R.string.exercise_action_listen)

/**
 * Puts one line of words under [buttons] while one of their [sounds] is missing or broken. An icon alone does not tell
 * why there is nothing to hear. Every [SoundButton] and [SoundTextButton] goes inside one of these: they leave it to the
 * words to say what went wrong. [noticeAlign] puts the words where the buttons are.
 */
@Composable
internal fun SoundsWithNotice(
    audio: QuestionAudio,
    sounds: List<Sound>,
    modifier: Modifier = Modifier,
    noticeAlign: TextAlign = TextAlign.Start,
    buttons: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        buttons()
        // Always here, also while empty: a screen reader only reads what is added to a live region it already knows.
        Box(
            modifier = Modifier
                .then(NoticeHeight)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            if (sounds.any { audio.stateOf(it) == AudioButtonState.Failed }) {
                Text(
                    text = stringResource(DesignR.string.exercise_listen_failed),
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = noticeAlign,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/**
 * No height while empty, except for one pixel over the buttons: Android does not know a node without a size. A row that
 * scrolls sideways has no width to fill, and the buttons may have taken all the height there is.
 */
private val NoticeHeight = Modifier.layout { measurable, constraints ->
    val room = constraints.copy(
        minWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth,
        minHeight = 1,
        maxHeight = constraints.maxHeight.coerceAtLeast(1),
    )
    val placeable = measurable.measure(room)
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** [name] says what is heard, for screen readers. [large] is for a question that is only heard. */
@Composable
internal fun SoundButton(
    audio: QuestionAudio,
    sound: Sound,
    modifier: Modifier = Modifier,
    name: String = sound.defaultName,
    large: Boolean = false,
) {
    val state = audio.stateOf(sound) ?: return
    AudioButton(
        state = state,
        onClick = { audio.onTap(sound) },
        modifier = modifier,
        contentDescription = name,
        failureInView = true,
        large = large,
    )
}

/** The wide form of [SoundButton], with its name in view. */
@Composable
internal fun SoundTextButton(
    audio: QuestionAudio,
    sound: Sound,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Secondary,
) {
    val state = audio.stateOf(sound) ?: return
    val icon = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle ->
            if (sound.slow) DesignR.drawable.ic_speed else DesignR.drawable.ic_volume_up
        AudioButtonState.Playing -> DesignR.drawable.ic_stop_fill
        AudioButtonState.Failed -> DesignR.drawable.ic_replay
    }
    AppButton(
        text = sound.defaultName,
        onClick = { audio.onTap(sound) },
        style = style,
        modifier = modifier.audioSemantics(state, sound.defaultName, failureInView = true),
        enabled = state != AudioButtonState.Loading,
        icon = painterResource(icon),
    )
}
```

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
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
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
 * While a file the question needs is not here, its answer cannot be checked. [audio] comes from [rememberQuestionAudio].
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
    files: LessonFilesState,
    audio: QuestionAudio,
    modifier: Modifier = Modifier,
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
                        verticalArrangement = type.centeredPart?.takeIf { stage.feedback == null }
                            ?.let { CenteredPart(it) }
                            ?: Arrangement.spacedBy(Spacing.md),
                    ) {
                        type.Content(question)
                    }
                }
                if (stage.feedback == null) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(bottom)
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        if (files.canSkip(exercise)) {
                            AppButton(
                                text = stringResource(R.string.exercise_action_skip_question),
                                onClick = guardedTap(exercise.id) { onAction(QuestionAction.Skip(exercise.id)) },
                                style = AppButtonStyle.Secondary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        MainButton(question, stage.tryNumber, onAction)
                    }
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

/** [Spacing.md] between parts, and half of the height left over on each side of the part at [index]. */
private class CenteredPart(private val index: Int) : Arrangement.Vertical {
    override val spacing = Spacing.md

    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        val gap = spacing.roundToPx()
        val spare = (totalSize - sizes.sum() - gap * (sizes.size - 1)).coerceAtLeast(0)
        var top = 0
        sizes.forEachIndexed { part, size ->
            if (part == index) top += spare / 2
            if (part == index + 1) top += spare - spare / 2
            outPositions[part] = top
            top += size + gap
        }
    }
}

/** The next step of the question. Until an answer is checked that is "Kiểm tra", or "Tiếp tục" on a card. */
@Composable
private fun MainButton(question: Question<*>, tryNumber: Int, onAction: (QuestionAction) -> Unit) {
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
        modifier = Modifier.fillMaxWidth(),
        // Without the sound it asks about, an answer would be a guess and would count as wrong.
        enabled = action !is QuestionAction.Check ||
            (action.answer.isNotEmpty() && !question.files.isBlocked(question.exercise)),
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

`core/exercise/src/main/res/values-vi/strings_choose_meaning.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_choose_meaning_title">Từ này nghĩa là gì?</string>
    <string name="exercise_choose_meaning_sentence_title">Câu này nghĩa là gì?</string>
    <string name="exercise_choose_meaning_listen_title">Từ bạn nghe có nghĩa là gì?</string>
    <string name="exercise_choose_meaning_listen_sentence_title">Câu bạn nghe có nghĩa là gì?</string>
    <string name="exercise_choose_hanzi_title">Từ nào có nghĩa này?</string>
</resources>
```

`core/exercise/src/main/res/values/strings_choose_meaning.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_choose_meaning_title">What does this word mean?</string>
    <string name="exercise_choose_meaning_sentence_title">What does this sentence mean?</string>
    <string name="exercise_choose_meaning_listen_title">What does the word you hear mean?</string>
    <string name="exercise_choose_meaning_listen_sentence_title">What does the sentence you hear mean?</string>
    <string name="exercise_choose_hanzi_title">Which word has this meaning?</string>
</resources>
```

**Trả lại khi có lỗi.** Chưa màn nào dùng dạng này: revert commit squash là đủ. Sau khi T-013 hay T-022 đã merge thì sửa tiến, vì hai ticket đó dùng `centeredPart` và cách ngắt dòng mới.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt` | Nhãn kết quả xuống dưới khi làm vỡ từ; KDoc về nội dung |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt` | Tham số `large` |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanziText.kt` | `keptWhole`: cả từ là bề rộng nhỏ nhất |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/SentenceLine.kt` | Ngắt dòng giữa hai từ |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWord.kt` | `wordLengths`, `SyllableFlow` ngắt giữa hai từ, giữ từ nguyên một dòng |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWordHeadline.kt` | Tham số `wordLengths` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaning.kt` | Dạng bài, module Hilt, `piecesOf`, tiêu đề từ hay câu |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt` | `centeredPart` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ListenPrompt.kt` | Loa lớn và "Nghe chậm" |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt` | `noticeAlign`, `large`, `style` |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt` | `CenteredPart` |
| Tạo | `core/exercise/src/main/res/values-vi/strings_choose_meaning.xml` | Chữ tiếng Việt |
| Tạo | `core/exercise/src/main/res/values/strings_choose_meaning.xml` | Chữ tiếng Anh |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningFixture.kt` | Ba kiểu câu mẫu, `ChoiceFrame` |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt` | Tham số `types`, `pinyinShown` |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundFixture.kt` | Tham số `types` |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundTestBase.kt` | `types` ghi đè được |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningLessonTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningScreenshotTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningSmallScreenTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningTest.kt` | Test ở mục 4 |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameScreenshotTest.kt` | Chín ảnh vẽ bằng dạng thật |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt` | Test ở mục 4 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AudioButtonTest.kt` | Test ở mục 4 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SentenceLineTest.kt` | Test ở mục 4 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-listen-missing_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-listen_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-listen_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-listen_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-sentence_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_small-large-text.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning-text_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_choose-meaning_turned.png` | Ảnh chuẩn mới: xoay ngang |
| Sửa | `core/exercise/src/test/screenshots/LessonScreen_correct-two-words_light.png` | Ghi lại ảnh chuẩn: dạng thật chỉ vẽ `prompt.hanzi` |

Tám ảnh kia của `QuestionFrameScreenshotTest` giờ vẽ bằng dạng thật mà ra đúng từng byte ảnh cũ, nên không nằm trong bảng: `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-first-no-reason_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`, `LessonScreen_wrong-final_small`, `LessonScreen_wrong-final_small-large-text`. Năm ảnh trong đó là năm ảnh thiết kế mà plan T-012, mục 8, câu 8, giao cho T-014.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm đường dẫn nào; tiếng của câu vẫn tải qua `LessonFiles` như T-011
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ. Không ảnh nào có bóng mờ nên không dự kiến lệch, nhưng chưa kiểm trên Linux.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong 13 ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `core/exercise/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code (không phải commit test), chép về `core/exercise/src/test/screenshots/<Tên>.png`, bỏ hậu tố `_actual`. Chỉ làm khi đã mở ảnh `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

Từ `scripts/existing-tests.py`, chạy trên bản sao của `0f1227b` có sẵn code của plan: 174 test, gồm cả test mới của plan. Bảng dưới kể các test khẳng định hành vi bị đổi. Bảy test còn lại mà script xếp lên đầu thì giữ nguyên, không câu nào đổi:

- `ToneWordHeadlineTest.exactWidth_keepsTheWordOnOneLine_atAnOddDensity`, `measuredWidth_isTheDrawnWidth`, `wrappedWord_withoutTrailing_hasNoGapBelow`: chỉ có một từ, `wordLengths` để mặc định nên vẽ như cũ.
- `ToneTest.groupPieces_attachesPunctuation`, `groupPieces_givesPlainCharactersTheirOwnCell`: kiểm `groupPieces`, plan không sửa hàm này.
- `QuestionFrameTest.bar_leavesAndSwitchesPinyin`, `ReadLessonTest.contractLesson_isRead`: chỉ trùng tên được nhắc.

116 test khác chỉ trùng tên chung như `Word`, `Below`, `metrics`. Tất cả xanh ở lần chạy `scripts/check.sh` của mục 4.1.

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Câu và từ ngắt dòng giữa hai âm tiết bất kỳ | Ngắt giữa hai từ, dấu câu đi cùng từ trước | `SentenceLineTest`, `ToneWordTest` (T-008) | Giữ nguyên mọi câu. Từ rộng hơn dòng vẫn ngắt trong từ, nên các test ngắt dòng ở chữ 200% vẫn đúng. Chỉ thêm test |
| Nhãn kết quả luôn ở bên phải chữ của lựa chọn | Xuống dưới khi để cạnh nhau làm vỡ một từ, kể cả từ chữ Hán | `AnswerOptionTest.fontScale2_longAnswerWrapsBesideItsMark`, `hanziContent_takesTheColorOfTheState` (T-009) | Giữ nguyên: câu của test đầu có các từ ngắn, `老师` ở chữ thường còn đủ chỗ, nhãn vẫn ở bên phải |
| `HanziText` và `SyllableFlow` trả lời bề rộng nhỏ nhất là một chữ | Trả lời bằng cả từ, nên nhãn kết quả xuống dưới thay vì tách từ | Không có test nào hỏi bề rộng nhỏ nhất. Các test đo `HanziText` và `ToneWord` ở `SentenceLineTest`, `ToneWordTest` (T-008) | Giữ nguyên: cách đo và cách vẽ không đổi |
| `AnswerOption` nhận mọi nội dung | Nội dung không được chứa `SubcomposeLayout` | Không có. `AnswerOptionTest.hanziContent_takesTheColorOfTheState` (T-009) dùng `HanziText` | Giữ nguyên |
| Loa có một cỡ | Thêm cỡ lớn, mặc định tắt | `AudioButtonTest.everyState_hasItsSizeColorsAndIcon` (T-009, T-021) | Giữ nguyên |
| Mọi phần của câu hỏi ở trên cùng | Như cũ khi `centeredPart` là `null` | `QuestionFrameTest`, `SmallScreenTest` (T-012) | Giữ nguyên: `FakeChoice` để mặc định |
| Chín ảnh của khung vẽ bằng `FakeChoice` | Vẽ bằng `ChooseMeaning` | `QuestionFrameScreenshotTest` (T-012) | Đổi `StillFrame` thành `ChoiceFrame`, giữ tên ảnh và khung, theo plan T-012, mục 8, câu 8. Tám ảnh không đổi byte nào; `correct-two-words_light` đổi vì dạng thật chỉ vẽ `prompt.hanzi` |
| `StillFrame`, `SoundingFrame`, `SoundTestBase` luôn dùng dạng giả | Nhận `types`, mặc định dạng giả; `StillFrame` nhận thêm `pinyinShown` | Mọi test dùng ba chỗ này (T-012, T-021) | Giữ nguyên: chỉ thêm tham số có giá trị mặc định |

Không ảnh chuẩn nào của `:core:designsystem` đổi, kể cả trang mẫu câu và trang mẫu lựa chọn.

## 4. Kiểm thử

Thứ tự làm:

1. So các file "Sửa" với bảng mã ở mục 3.1.
2. Viết các file test và khung (cuối mục này). Chưa viết `ListenPrompt.kt`, hai file chữ, và phần sửa của `AnswerOption.kt`, `HanziText.kt`, `SentenceLine.kt`, `ToneWordHeadline.kt`, `ExerciseType.kt`, `QuestionFrame.kt`, `QuestionAudio.kt`. Chạy lệnh test bên dưới, phải thấy: 471 test, 45 đỏ (8 ở `:core:designsystem`, 37 ở `:core:exercise`), không có lỗi biên dịch; mọi lỗi là câu khẳng định hay không thấy node. Commit test gồm các file đó.
3. Viết các file của mục 3.1, đè lên khung. Chạy lại: mọi test xanh.
4. Ghi ảnh, mở xem cả 13 ảnh, chạy lệnh so ảnh với thiết kế (dưới bảng), rồi chạy `scripts/check.sh`. Commit code gồm code, chữ và 13 ảnh.

```bash
./gradlew :core:designsystem:testDebugUnitTest :core:exercise:testDebugUnitTest --continue
./gradlew :core:designsystem:ktlintCheck :core:exercise:ktlintCheck
```

**Xanh ngay trên khung.** 16 trong 61 test mới, không phải dấu hiệu sai:

- 12 test của `ChooseMeaningScreenshotTest`: lệnh test không so ảnh, và commit test chưa có ảnh chuẩn.
- `ChooseMeaningTest.hanzi_otherWordsOfTheQuestionStayOut`, `ChooseMeaningTest.text_wordWithoutSound_hasNoButton`: khẳng định điều không có mặt. Đột biến m16 và m53 giữ chúng.
- `SentenceLineTest.charactersWithoutAWord_breakAnywhere`, `SentenceLineTest.aWordWiderThanTheLine_breaksBetweenSyllables`: giữ hành vi cũ. Đột biến m35 và m39 giữ chúng.

Một test mới khác mà xanh trên khung, hay một trong 45 test kia xanh, thì dừng và tìm nguyên nhân.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-13, đề `hanzi` | Compose UI test | `ChooseMeaningTest.hanzi_showsTheWordItsSoundAndTheMeanings`, `hanzi_otherWordsOfTheQuestionStayOut`, `hanzi_withoutItsWord_stillShows`, `pieces_areTheLongestWordsAndWhatIsBetween`; không tự phát: `ChooseMeaningLessonTest.hanzi_isSilentUntilTapped` |
| KB-13, đề `listen`, tiếng | Compose UI test với `LessonRun`, `LessonFiles`, `LessonSounds` thật | `ChooseMeaningLessonTest.listen_playsByItselfOnce_throughBothTries`, `ChooseMeaningLessonTest.listen_slowButtonPlaysSlowly` |
| KB-13, đề `listen`, chữ Hán che tới khi câu xong, kể cả với trình đọc màn hình | Compose UI test, đọc mọi chữ, nhãn, trạng thái của cả cây | `ChooseMeaningTest.listen_keepsTheWordBackUntilTheQuestionIsOver` |
| KB-13, `ListenPrompt` | Compose UI test | `ChooseMeaningTest.listen_hasTheSoundAtTwoSpeeds`, `listen_hasALargeButtonInTheMiddle`, `AudioButtonTest.large_isForAQuestionThatIsOnlyHeard` |
| KB-13, đề `text` | Compose UI test | `ChooseMeaningTest.text_offersWordsWithTheirReading`, `text_canOnlyBeHeardOnceItIsOver`, `text_ofTwoWords_namesEachSound`, `text_wordWithoutSound_hasNoButton` |
| KB-13, pinyin theo công tắc | Compose UI test | `ChooseMeaningTest.text_pinyinFollowsTheSwitch`, `hanzi_pinyinFollowsTheSwitch` |
| KB-13, tiêu đề gọi là "từ" hay "câu" | Compose UI test, hai kiểu đề, trước và sau khi câu xong | `ChooseMeaningTest.title_tellsAWordFromASentence` |
| KB-13, KB-4, lời giải thích của lựa chọn đã chọn; đáp án khi sai lần cuối | Compose UI test | `ChooseMeaningTest.wrongAnswer_saysWhyOfTheChosenOption`, `text_canOnlyBeHeardOnceItIsOver` |
| KB-3, trả lời đúng: ô đã chọn được đánh dấu, bảng có Hán Việt và lời giải thích | Screenshot test vẽ bằng dạng thật của task này; Compose UI test có sẵn của khung, từ T-012, không đổi | `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_correct-two-words_light`. Có sẵn: `FeedbackPanelTest.correct_explains`, `sameMeaning_onlyShowsTheReading`, `twoWordsWithAReading_eachSaysWhoseItIs`, `withoutReadingAndExplanation_onlySaysRight`, `LessonRunTest.rightAnswer_hasNoSecondTry` |
| KB-4, sai lần đầu không có lời giải thích | Compose UI test và screenshot test | `ChooseMeaningTest.wrongAnswer_saysWhyOfTheChosenOption`, `LessonScreen_wrong-first-no-reason_light` |
| KB-4, KB-43, tiêu chí của khung | Test có sẵn từ T-011, T-012, T-021, không đổi | `LessonRunTest.retry_movesEveryOption_forEverySeed`, `FeedbackPanelTest.wrongFinal_withoutAnExplanation_saysWhyTheChoiceIsWrong`, `PanelSpeechTest.panel_isReadByItself` |
| KB-1, loa lỗi có dòng chữ | Compose UI test | `ChooseMeaningTest.missingSound_isSaidInWords`, `listen_missingSound_isSaidInTheMiddle` |
| Vị trí các phần như thiết kế | Compose UI test; số lấy từ `LessonScreen_choose-meaning_light.md` và `LessonScreen_correct_light.md`, trừ chỗ lệch ở mục 3.1 | `ChooseMeaningTest.parts_standWhereTheDesignHasThem`, `hanzi_onALowWindow_isSmallerWhileThePanelIsOpen` |
| Đề dài vẫn thấy lựa chọn, không tách từ | Compose UI test | `ChooseMeaningTest.twoWords_leaveTheOptionsInSight`, `sentence_leavesTheOptionsInSight`, `sentence_breaksBetweenWords`, `twoWords_breakBetweenWords` |
| Ngắt dòng ở `:core:designsystem` | Compose UI test | `SentenceLineTest.aLine_breaksBetweenWords_notInsideOne`, `SentenceLineTest.marks_stayWithTheirWord`, `SentenceLineTest.charactersWithoutAWord_breakAnywhere`, `SentenceLineTest.aWordWiderThanTheLine_breaksBetweenSyllables`, `ToneWordTest.severalWords_breakBetweenWords` |
| Lựa chọn: nhãn kết quả không làm vỡ từ, tiếng Việt hay chữ Hán; chữ dài vẫn xuống dòng | Compose UI test | `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder`, `AnswerOptionTest.fontScale2_markThatWouldSplitAChineseWord_goesUnder`, `AnswerOptionTest.fontScale2_chineseWiderThanTheOption_wraps`, `AnswerOptionTest.contentThatComposesWhileItIsMeasured_isNotAllowed` |
| KB-43, chữ Hán đọc bằng giọng tiếng Trung | Compose UI test | `ChooseMeaningTest.text_optionsAreReadAsChinese` |
| KB-43, 360 x 640 và xoay ngang, chữ 200% cùng cỡ chữ Hán lớn nhất (`MAX_HANZI_SCALE`): cuộn tới được mọi phần, không chữ nào bị cắt, không từ nào bị tách, kể cả từ chữ Hán trong lựa chọn | Compose UI test | `ChooseMeaningSmallScreenTest`: `hanzi`, `hanzi_wrongFinal`, `twoWords`, `sentence`, `listen`, `listen_turned`, `text`, `text_wrongFinal`, `english_wrongFinal`, `english_text_wrongFinal`, `english_text_wordOfThreeCharacters`, `english_text_wordOfThreeCharacters_largestHanzi`. Riêng `english_text_wordOfThreeCharacters` chạy ở cỡ chữ Hán thường; hai test của từ ba chữ đều tắt pinyin |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi`, trạng thái nhiều nội dung nhất | `LessonScreen_choose-meaning_small.png`, `LessonScreen_choose-meaning-listen_small.png`, `LessonScreen_choose-meaning-text-wrong-final_small-large-text.png` |
| Đúng thiết kế | Screenshot test cùng tên từng ảnh thiết kế | `LessonScreen_choose-meaning_light`, `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`. Lệnh so ở dưới bảng |
| Ảnh đúng ý | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở 13 ảnh của mục 3.2, và sáu ảnh ghép của lệnh so ảnh |
| Trình đọc thật, tiếng thật | Kiểm tra thủ công (máy thật: TalkBack) | Chưa làm được ở task này vì chưa màn nào mở được dạng bài. Danh sách ở mục 6, phần T-017 |

**So ảnh với thiết kế.** Ảnh của dạng bài nằm ở `core/exercise/src/test/screenshots/`, mà script shell so ảnh của quy trình chỉ đọc `feature/lesson/src/test/screenshots/`, thư mục chưa có. Vì vậy phiên gọi thẳng chương trình lõi của script đó, truyền hai thư mục, kết quả ghi ra ngoài repo:

```bash
java -Djava.awt.headless=true scripts/design-compare/DesignCompare.java docs/features/lesson/design/screens core/exercise/src/test/screenshots "${TMPDIR:-/tmp}/t014-review"
```

Phải thấy sáu dòng có tỉ lệ, gần bằng bảng ở mục 4.1 (lệch không quá 0,5 điểm phần trăm); mọi dòng khác ghi "thiếu ảnh chuẩn screenshot". Mở cả sáu ảnh `_compare.png`: chỉ được thấy các chỗ khác đã kể ở mục 3.1 và viền mảnh quanh chữ. Ghi sáu tỉ lệ vào mục 10. Không commit thư mục kết quả.

Các ảnh còn lại trong `design/screens/` không thuộc task này:

- Ảnh thiết kế của ticket khác (T-013): `LessonScreen_intro-word_light`, `LessonScreen_intro-sentence_light`
- Ảnh thiết kế của ticket khác (T-022): `LessonScreen_true-false_light`
- Ảnh thiết kế của ticket khác (T-017): `LessonScreen_loading_light`, `LessonScreen_error_light`, `LessonScreen_exit-dialog_light`
- Ảnh thiết kế của ticket khác (T-016): `LessonResultScreen_passed_light`, `LessonResultScreen_passed_dark`, `LessonResultScreen_failed_light`, `LessonResultScreen_submit-error_light`
- Các ảnh khác là của lát 2 trở đi, chưa có ticket.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ 12 ảnh được thêm và một ảnh được đổi:

```bash
./gradlew :core:exercise:recordRoborazziDebug :core:exercise:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
./gradlew :core:designsystem:verifyRoborazziDebug :core:exercise:verifyRoborazziDebug
```

**Ngoại lệ viết test trước:** 12 screenshot test mới. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Đã thử 55 đột biến, tất cả có test đỏ, trên code cuối và nền của mục 1. Phiên chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Cột cuối là số test đỏ đã thấy và một test trong số đó.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| m01, chạy lại | `ChooseMeaning.kt` | `if (question.isOver) {`<br>`HanziPrompt` | `if (true) {`<br>`HanziPrompt` | 8, `ChooseMeaningLessonTest.listen_slowButtonPlaysSlowly` |
| m02 | `ChooseMeaning.kt` | `if (question.isOver) {`<br>`HanziPrompt` | `if (question.feedback != null) {`<br>`HanziPrompt` | 1, `ChooseMeaningTest.listen_keepsTheWordBackUntilTheQuestionIsOver` |
| m03 | `ChooseMeaning.kt` | `if (question.isOver) {`<br>`HanziPrompt` | `if (false) {`<br>`HanziPrompt` | 2, `ChooseMeaningLessonTest.listen_playsByItselfOnce_throughBothTries` |
| m04, chạy lại | `ChooseMeaning.kt` | `.takeIf { question.isOver }` | `.takeIf { true }` | 2, `ChooseMeaningTest.text_canOnlyBeHeardOnceItIsOver` |
| m05 | `ChooseMeaning.kt` | `.takeIf { question.isOver }` | `.takeIf { question.feedback != null }` | 1, `ChooseMeaningTest.text_canOnlyBeHeardOnceItIsOver` |
| m06 | `ChooseMeaning.kt` | `if (heard.size > 1) "${sound.defaultName} $hanzi" else sound.defaultName` | `sound.defaultName` | 1, `ChooseMeaningTest.text_ofTwoWords_namesEachSound` |
| m07 | `ChooseMeaning.kt` | `if (showPinyin) {` | `if (true) {` | 1, `ChooseMeaningTest.text_pinyinFollowsTheSwitch` |
| m08 | `ChooseMeaning.kt` | `syllables = word,`<br>`showPinyin = question.showPinyin` | `syllables = word,`<br>`showPinyin = true` | 1, `ChooseMeaningTest.hanzi_pinyinFollowsTheSwitch` |
| m09 | `ChooseMeaning.kt` | `HanziText(label.hanzi)` | `Text(label.hanzi)` | 1, `ChooseMeaningTest.text_optionsAreReadAsChinese` |
| m10, chạy lại | `ChooseMeaning.kt` | `firstOrNull { it.id in answer }?.whyWrong` | `firstNotNullOfOrNull { it.whyWrong }` | 1, `ChooseMeaningTest.wrongAnswer_saysWhyOfTheChosenOption` |
| m11 | `ChooseMeaning.kt` | `exercise.labelOf(exercise.answerId)` | `exercise.labelOf(exercise.options[1].id)` | 7, `ChooseMeaningSmallScreenTest.english_text_wordOfThreeCharacters` |
| m12 | `ChooseMeaning.kt` | `}.takeIf { it.size <= LONGEST_WORD }` và `if (!piece.isPlainHanzi) return null` | `}` và bỏ | 2, `ChooseMeaningTest.sentence_breaksBetweenWords` |
| m13 | `ChooseMeaning.kt` | `LONGEST_WORD = 4` | `LONGEST_WORD = 3` | 1, `ChooseMeaningTest.twoWords_leaveTheOptionsInSight` |
| m14 | `ChooseMeaning.kt` | `if (!piece.isPlainHanzi) return null` | `return null` | 1, `ChooseMeaningTest.hanzi_withoutItsWord_stillShows` |
| m15 | `ChooseMeaning.kt` | `sortedByDescending` | `sortedBy` | 1, `ChooseMeaningTest.pieces_areTheLongestWordsAndWhatIsBetween` |
| m16, chạy lại | `ChooseMeaning.kt` | `piecesOf(hanzi,` | `piecesOf(exercise.wordIds.mapNotNull { words[it]?.hanzi }.joinToString(""),` | 6, `ChooseMeaningSmallScreenTest.sentence` |
| m17, chạy lại | `ChooseMeaning.kt` | `centeredPart = 1` | `centeredPart = null` | 1, `ChooseMeaningTest.parts_standWhereTheDesignHasThem` |
| m18, chạy lại | `QuestionFrame.kt` | `type.centeredPart?.takeIf { stage.feedback == null }` | `type.centeredPart` | 1, `ChooseMeaningTest.parts_standWhereTheDesignHasThem` |
| m19 | `QuestionFrame.kt` | `if (part == index) top += spare / 2` và `if (part == index + 1) top += spare - spare / 2` | `if (part == index) top += spare` và bỏ | 1, `ChooseMeaningTest.parts_standWhereTheDesignHasThem` |
| m20, chạy lại | `ListenPrompt.kt` | `Sound(file, slow = true)` | `Sound(file)` | 6, `ChooseMeaningLessonTest.listen_slowButtonPlaysSlowly` |
| m21 | `ListenPrompt.kt` | `sounds.first(), large = true` | `sounds.first()` | 1, `ChooseMeaningTest.listen_hasALargeButtonInTheMiddle` |
| m22 | `ListenPrompt.kt` | `Alignment.CenterHorizontally` | `Alignment.Start` | 1, `ChooseMeaningTest.listen_hasALargeButtonInTheMiddle` |
| m23 | `AudioButton.kt` | `Sizes.pad / 2` | `Sizes.pad / 3` | 2, `AudioButtonTest.large_isForAQuestionThatIsOnlyHeard` |
| m24, chạy lại | `ChooseMeaning.kt` | `)`<br>`SoundButton(question.audio, sound)` | `)` | 4, `ChooseMeaningSmallScreenTest.sentence` |
| m25 | `ChooseMeaning.kt` | `Arrangement.spacedBy(Spacing.xs)` | `Arrangement.spacedBy(Spacing.md)` | 1, `ChooseMeaningTest.text_offersWordsWithTheirReading` |
| m26 | `ChooseMeaning.kt` | `feedbackOpen = question.feedback != null` | `feedbackOpen = false` | 1, `ChooseMeaningTest.hanzi_onALowWindow_isSmallerWhileThePanelIsOpen` |
| m27, chạy lại | `AnswerOption.kt` | `contentPart.minIntrinsicWidth(Constraints.Infinity) <= widthBeside` | `true` | 7, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m28, chạy lại | `AnswerOption.kt` | `contentPart.minIntrinsicWidth(Constraints.Infinity) <= widthBeside` | `side.width == 0` | 6, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m29 | `AnswerOption.kt` | `contentPart.minIntrinsicWidth` | `contentPart.maxIntrinsicWidth` | 2, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m30 | `AnswerOption.kt` | `if (isBeside) widthBeside else constraints.maxWidth` | `widthBeside` | 5, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m31 | `AnswerOption.kt` | `side.placeRelative(0, markTop)` | `side.placeRelative(0, 0)` | 4, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m32 | `AnswerOption.kt` | `maxOf(constraints.minHeight, main.height, markTop + side.height)` | `maxOf(constraints.minHeight, main.height)` | 1, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m33, chạy lại | `SentenceLine.kt` | `is SentencePiece.Word -> listOf(syllables.size)` | `is SentencePiece.Word -> syllables.map { 1 }` | 3, `SentenceLineTest.aLine_breaksBetweenWords_notInsideOne` |
| m34 | `SentenceLine.kt` | `.filter { it.isCharacterOfAWord() }.map { 1 }` | `.map { 1 }` | 2, `SentenceLineTest.marks_stayWithTheirWord` |
| m35 | `SentenceLine.kt` | `text.symbols().filter { it.isCharacterOfAWord() }.map { 1 }` | `listOf(text.symbols().count { it.isCharacterOfAWord() })` | 1, `SentenceLineTest.charactersWithoutAWord_breakAnywhere` |
| m36, chạy lại | `ToneWordHeadline.kt` | `wordLengths = wordLengths,` | bỏ | 1, `ChooseMeaningTest.twoWords_breakBetweenWords` |
| m37 | `ToneWord.kt` | `wordLengths = wordLengths,` | `wordLengths = emptyList(),` | 3, `AnswerOptionTest.fontScale2_markThatWouldSplitAChineseWord_goesUnder` |
| m38, chạy lại | `ChooseMeaning.kt` | `?.syllables?.size ?: 1` | `?.let { 1 } ?: 1` | 1, `ChooseMeaningTest.twoWords_breakBetweenWords` |
| m39 | `ToneWord.kt` | `Lines(spaced.gap, Modifier.keptWhole()) {`<br>`word.forEach` | `androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(spaced.gap), verticalAlignment = Alignment.Bottom) {`<br>`word.forEach` | 3, `SentenceLineTest.aWordWiderThanTheLine_breaksBetweenSyllables` |
| m40 | `ChooseMeaning.kt` | `SoundsWithNotice(question.audio, listOf(sound))` | `SoundsWithNotice(question.audio, emptyList())` | 1, `ChooseMeaningTest.missingSound_isSaidInWords` |
| m41 | `ChooseMeaning.kt` | `heard.map { (_, sound) -> sound }` | `emptyList()` | 1, `ChooseMeaningTest.missingSound_isSaidInWords` |
| m42, chạy lại | `ListenPrompt.kt` | `SoundsWithNotice(audio, sounds, modifier` | `SoundsWithNotice(audio, emptyList(), modifier` | 2, `ChooseMeaningTest.listen_missingSound_isSaidInTheMiddle` |
| m43 | `ListenPrompt.kt` | `, noticeAlign = TextAlign.Center` | bỏ | 1, `ChooseMeaningTest.listen_missingSound_isSaidInTheMiddle` |
| m44 | `AudioButton.kt` | `if (large) Sizes.iconXl else Sizes.icon` | `Sizes.icon` | 1, `AudioButtonTest.large_isForAQuestionThatIsOnlyHeard` |
| m45 | `AudioButton.kt` | `if (large) Radius.lg else Radius.md` | `Radius.md` | 1, `AudioButtonTest.large_isForAQuestionThatIsOnlyHeard` |
| m46, chạy lại | `ChooseMeaning.kt` | `R.string.exercise_choose_meaning_sentence_title` | `R.string.exercise_choose_meaning_title` | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m47, chạy lại | `ChooseMeaning.kt` | `R.string.exercise_choose_meaning_listen_sentence_title` | `R.string.exercise_choose_meaning_listen_title` | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m48 | `ChooseMeaning.kt` | `it is SentencePiece.Word \|\| it.isPlainHanzi` | `true` | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m49, chạy lại | `ChooseMeaning.kt` | `it is SentencePiece.Word \|\| it.isPlainHanzi` | `it is SentencePiece.Word` | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m50 | `ChooseMeaning.kt` | `any { it is SentencePiece.Word } &&` | bỏ | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m51, chạy lại | `ChooseMeaning.kt` | `question.piecesOf(hanzi).hasSeveralWords()` | `(question.exercise.wordIds.size > 1)` | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m52 | `ChooseMeaning.kt` | `question.piecesOf(hanzi).hasSeveralWords()` | `(question.piecesOf(hanzi).asOneWord() == null)` | 1, `ChooseMeaningTest.title_tellsAWordFromASentence` |
| m53 | `ChooseMeaning.kt` | `word.audio?.let { word.hanzi to Sound(it) }` | `word.hanzi to Sound(word.audio ?: AssetPath("audio/v2/none.mp3"))` | 1, `ChooseMeaningTest.text_wordWithoutSound_hasNoButton` |
| m54, chạy lại | `HanziText.kt` | `modifier = modifier.keptWhole(),` | `modifier = modifier,` | 4, `AnswerOptionTest.fontScale2_chineseWiderThanTheOption_wraps` |
| m55, chạy lại | `ToneWord.kt` | `Lines(spaced.gap, Modifier.keptWhole())` | `Lines(spaced.gap)` | 1, `AnswerOptionTest.fontScale2_markThatWouldSplitAChineseWord_goesUnder` |

**Test.** `ChooseMeaningFixture.kt` có ba kiểu câu mẫu, `ChoiceFrame` vẽ một thời điểm của câu bằng dạng thật, `everythingSaid` gom mọi thứ trình đọc màn hình có thể nói, `assertNoWordIsBroken` tìm từ bị ngắt giữa chữ cái. `FakeChoice` giữ lại cho test của khung, để khung không phụ thuộc hình dáng của một dạng thật.

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.TextLayoutResult
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertTrue

internal val chooseMeaningTypes = ExerciseTypeRegistry(setOf(ChooseMeaning()))

internal val thanks = Word(
    id = "w_xiexie",
    hanzi = "谢谢",
    syllables = listOf(Syllable("谢", "xiè", "x", "ie", 4), Syllable("谢", "xie", "x", "ie", 5)),
    meaning = "cảm ơn",
    sinoVietnamese = null,
    audio = audioOf("xiexie"),
    hskLevel = 1,
)

internal val student = Word(
    id = "w_xuesheng",
    hanzi = "学生",
    syllables = listOf(Syllable("学", "xué", "x", "üe", 2), Syllable("生", "sheng", "sh", "eng", 5)),
    meaning = "học sinh",
    sinoVietnamese = null,
    audio = audioOf("xuesheng"),
    hskLevel = 1,
)

internal val lessonWords = listOf(thing, teacher.copy(audio = audioOf("laoshi")), thanks, student)

/** The second kind of question: only heard. */
internal fun meaningOfSound(id: String = "q6") =
    meaningOfThing(id).copy(prompt = MeaningPrompt.Listen(audioOf("dongxi"), thing.hanzi))

/** The third kind: the options are Chinese. */
internal fun wordForMeaning(meaning: String = "học sinh", wordIds: List<String> = listOf(student.id)) =
    ChooseMeaningExercise(
        id = "q6",
        wordIds = wordIds,
        explanation = "学生 là học sinh.",
        prompt = MeaningPrompt.Text(meaning),
        options = listOf(
            MeaningOption(RIGHT, OptionLabel.Hanzi("学生", "xuésheng"), whyWrong = null),
            MeaningOption(WRONG, OptionLabel.Hanzi("老师", "lǎoshī"), whyWrong = "老师 là thầy cô giáo."),
            MeaningOption(OTHER, OptionLabel.Hanzi("书", "shū"), whyWrong = null),
        ),
        answerId = RIGHT,
    )

internal fun meaningOfPhrase(hanzi: String, vararg words: Word) =
    meaningOfThing().copy(wordIds = words.map { it.id }, prompt = MeaningPrompt.Hanzi(hanzi, audioOf("phrase")))

/** One moment of a question of the real type. */
@Composable
internal fun ChoiceFrame(
    stage: LessonStage.Asking,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
    words: List<Word> = lessonWords,
    audio: QuestionAudio = ReadyAudio,
    pinyinShown: Boolean = true,
) = StillFrame(
    stage = stage,
    fontScale = fontScale,
    darkTheme = darkTheme,
    words = words,
    types = chooseMeaningTypes,
    audio = audio,
    pinyinShown = pinyinShown,
)

/** Everything a screen reader could say on this screen, in any part of any node. */
internal fun ComposeTestRule.everythingSaid(): String {
    fun SemanticsNode.said(): List<String> = listOfNotNull(
        config.getOrNull(SemanticsProperties.Text)?.joinToString(),
        config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(),
        config.getOrNull(SemanticsProperties.StateDescription),
        config.getOrNull(SemanticsProperties.PaneTitle),
        config.getOrNull(SemanticsProperties.TestTag),
    ) + children.flatMap { it.said() }
    return onAllNodes(SemanticsMatcher("is a root") { it.isRoot }, useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.said() }.joinToString("\n")
}

/** A word that is too wide for its line goes on the next one in the middle of its letters. */
internal fun ComposeTestRule.assertNoWordIsBroken() {
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .forEach { node ->
            val results = mutableListOf<TextLayoutResult>()
            runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
            val layout = results.single()
            val text = layout.layoutInput.text.text
            for (line in 0 until layout.lineCount - 1) {
                val end = layout.getLineEnd(line)
                val broken = text[end - 1].isPartOfAWord() && text[end].isPartOfAWord()
                assertTrue("\"$text\" is broken before \"${text.substring(end)}\"", !broken)
            }
        }
}

private fun Char.isPartOfAWord() = isLetterOrDigit() && !Character.isIdeographic(code)
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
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
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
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

/** A type for the tests of the frame, which must not depend on how a real type looks. */
internal open class FakeChoice : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) {
        (question.exercise.prompt as? MeaningPrompt.Listen)?.let { return Listening(question, it) }
        QuestionTitle("Từ này nghĩa là gì?")
        question.exercise.wordIds.mapNotNull { question.words[it] }.forEach { word ->
            SoundsWithNotice(question.audio, listOfNotNull(word.audio?.let { Sound(it) })) {
                ToneWordHeadline(
                    syllables = word.toneSyllables,
                    showPinyin = question.showPinyin,
                    feedbackOpen = question.feedback != null,
                    trailing = { word.audio?.let { SoundButton(question.audio, Sound(it), name = "Nghe") } },
                )
            }
        }
        AnswerOptions(question) { Text(question.exercise.labelOf(it)) }
    }

    /** Both buttons a question can have for one file. */
    @Composable
    private fun Listening(question: Question<ChooseMeaningExercise>, prompt: MeaningPrompt.Listen) {
        QuestionTitle("Nghe rồi chọn nghĩa")
        val sounds = listOf(Sound(prompt.audio), Sound(prompt.audio, slow = true))
        SoundsWithNotice(question.audio, sounds) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                SoundButton(question.audio, sounds.first())
                SoundTextButton(question.audio, sounds.last())
            }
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
    files: LessonFilesState = LessonFilesState(),
    types: ExerciseTypeRegistry = fakeTypes,
    audioOf: @Composable (Exercise) -> QuestionAudio = { QuestionAudio.None },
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
                types = types,
                onAction = { action ->
                    actions += action
                    when (action) {
                        is QuestionAction.Check -> run.answer(action.exerciseId, action.answer)
                        is QuestionAction.Retry -> run.retry()
                        is QuestionAction.Next -> run.next(action.exerciseId)
                        is QuestionAction.Skip -> run.skipForMissingFile(action.exerciseId)
                    }
                },
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = { pinyinShown = it },
                files = files,
                audio = audioOf(stage.exercise),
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
    audio: QuestionAudio = ReadyAudio,
    windowInsets: WindowInsets = WindowInsets(top = 24.dp, bottom = 24.dp),
    pinyinShown: Boolean = true,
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
                pinyinShown = pinyinShown,
                onPinyinShownChange = {},
                files = files,
                audio = audio,
                windowInsets = windowInsets,
            )
        }
    }
}

/** The live region of the answer. The other ones, under the buttons to listen, scroll with the question. */
internal val panelRegion =
    SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
        !hasAnyAncestor(hasScrollAction())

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

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioHandle
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.audio.FakeAudioPlayer
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Every download waits until the test ends it. */
internal class WaitingAssets : RemoteAssets {
    private val waiting = mutableMapOf<AssetPath, CompletableDeferred<AssetResult>>()

    /** Every call, in order. */
    val asked = mutableListOf<AssetPath>()

    override suspend fun load(path: AssetPath): AssetResult {
        asked += path
        return CompletableDeferred<AssetResult>().also { waiting[path] = it }.await()
    }

    fun arrive(name: String) = end(name, AssetResult.Ready(soundFile(name)))

    fun fail(name: String) = end(name, AssetResult.Unavailable(AssetFailureReason.NOT_FOUND))

    private fun end(name: String, result: AssetResult) {
        checkNotNull(waiting.remove(audioOf(name))) { "$name is not being loaded" }.complete(result)
    }
}

internal fun soundFile(name: String) = File("$name.ogg")

/** [FakeAudioPlayer] with the one rule it leaves out: in background the real player stops and refuses to play. */
internal class ForegroundPlayer(val fake: FakeAudioPlayer = FakeAudioPlayer()) : AudioPlayer by fake {
    var refusals = 0
        private set

    var inForeground = true
        set(value) {
            field = value
            if (!value && state.value is AudioState.Playing) fake.interrupt()
        }

    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        if (inForeground) return fake.play(file, speed)
        refusals++
        return AudioHandle {}
    }
}

/** What the ViewModel of the lesson keeps, with real files, run and sounds around a fake player. */
internal class LessonInViewModel(vararg exercises: Exercise) {
    private val lesson = lessonOf(*exercises)
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val assets = WaitingAssets()
    val player = ForegroundPlayer()
    val files = LessonFiles(lesson, assets, RecordingAppLogger(), scope)
    val run = runOf(lesson)
    val sounds = LessonSounds(player, files, run, scope)

    val plays: List<AudioState.Playing> get() = player.fake.plays
    val playing: AudioState get() = player.state.value

    init {
        scope.launch {
            run.state.map { (it.stage as? LessonStage.Asking)?.exercise }.distinctUntilChanged()
                .collect { if (it != null) files.enter(it) }
        }
    }
}

@Composable
internal fun SoundingFrame(lesson: LessonInViewModel, types: ExerciseTypeRegistry = fakeTypes) {
    val files by lesson.files.state.collectAsState()
    RunningFrame(
        run = lesson.run,
        files = files,
        types = types,
        audioOf = { rememberQuestionAudio(lesson.sounds, it, files) },
    )
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundTestBase.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Before
import org.junit.Rule

/** A question on screen in an activity of its own, which can turn, leave and come back. */
abstract class SoundTestBase {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    protected lateinit var scenario: ActivityScenario<ComponentActivity>
    internal lateinit var lesson: LessonInViewModel

    internal open val types: ExerciseTypeRegistry = fakeTypes

    @Before
    fun openActivity() {
        scenario = ActivityScenario.launch(ComponentActivity::class.java)
    }

    @After
    fun closeActivity() {
        if (::lesson.isInitialized) lesson.scope.cancel()
        scenario.close()
    }

    internal fun open(vararg exercises: Exercise) {
        lesson = LessonInViewModel(*exercises)
        show()
    }

    protected fun show() {
        scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply { setContent { SoundingFrame(lesson, types) } })
        }
        composeRule.waitForIdle()
    }

    protected fun arrive(name: String) {
        lesson.assets.arrive(name)
        composeRule.waitForIdle()
    }

    protected fun fail(name: String) {
        lesson.assets.fail(name)
        composeRule.waitForIdle()
    }

    protected fun tap(button: String) {
        composeRule.onNodeWithContentDescription(button).assertIsEnabled().performClick()
        composeRule.waitForIdle()
    }

    /** Presses a button at the bottom the way a learner who has looked at it does. */
    protected fun press(text: String) {
        composeRule.passTapGuard()
        composeRule.onNodeWithText(text).assertIsEnabled().performClick()
        composeRule.waitForIdle()
    }

    protected fun choose(text: String) {
        composeRule.onNodeWithText(text).performClick()
    }

    /** What a screen reader says after the name of the button. */
    protected fun spokenState(button: String): String? =
        composeRule.onNodeWithContentDescription(button).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.StateDescription)

    protected fun normal(name: String) = AudioState.Playing(soundFile(name), AudioSpeed.NORMAL)

    protected fun slow(name: String) = AudioState.Playing(soundFile(name), AudioSpeed.SLOW)
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningLessonTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.asking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The real type in a running lesson with its files and sounds. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ChooseMeaningLessonTest : SoundTestBase() {
    override val types = chooseMeaningTypes

    @Test
    fun listen_playsByItselfOnce_throughBothTries() {
        open(meaningOfSound("q1"), meaningOfThing("q2"))
        arrive("dongxi")
        assertEquals(listOf(normal("dongxi")), lesson.plays)

        val before = lesson.run.asking.optionIds
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNodeWithText(WHY_WRONG).assertExists()
        press("Làm lại")
        assertNotEquals(before, lesson.run.asking.optionIds)
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNode(hasText("đồ vật") and hasText("Đáp án")).assertExists()
        composeRule.onNodeWithText("东西, dōngxi").assertExists()

        assertEquals(1, lesson.plays.size)
        press("Tiếp tục")
        assertEquals("q2", lesson.run.askedId)
    }

    /** The word is in view, so nothing has to be heard. */
    @Test
    fun hanzi_isSilentUntilTapped() {
        open(meaningOfThing("q1"))
        arrive("dongxi")
        assertEquals(0, lesson.plays.size)

        tap("Nghe")

        assertEquals(listOf(normal("dongxi")), lesson.plays)
    }

    @Test
    fun listen_slowButtonPlaysSlowly() {
        open(meaningOfSound("q1"))
        arrive("dongxi")

        tap("Nghe chậm")

        assertEquals(listOf(normal("dongxi"), slow("dongxi")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe chậm"))
        composeRule.onNodeWithContentDescription("Nghe").assertExists()
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `LessonScreen_choose-meaning_light` of the design, and the two kinds of question the design only describes. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ChooseMeaningScreenshotTest {
    private val sentence = meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student)

    @Test
    fun hanzi_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning_light.png") { ChoiceFrame(asking()) }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun hanzi_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning_small.png") { ChoiceFrame(asking()) }
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun hanzi_turned() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning_turned.png") { ChoiceFrame(asking()) }
    }

    @Test
    fun sentence_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-sentence_light.png") {
            ChoiceFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG, exercise = sentence))
        }
    }

    @Test
    fun listen_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen_light.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()))
        }
    }

    @Test
    fun listen_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen_dark.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()), darkTheme = true)
        }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun listen_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen_small.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()))
        }
    }

    @Test
    fun listen_missing_light() {
        val failed = object : QuestionAudio {
            override fun stateOf(sound: Sound) = AudioButtonState.Failed

            override fun onTap(sound: Sound) = Unit
        }
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-listen-missing_light.png") {
            ChoiceFrame(asking(exercise = meaningOfSound()), audio = failed)
        }
    }

    @Test
    fun text_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text_light.png") {
            ChoiceFrame(asking(exercise = wordForMeaning()))
        }
    }

    @Test
    fun text_wrongFinal_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_light.png") {
            ChoiceFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = wordForMeaning()))
        }
    }

    @Test
    fun text_wrongFinal_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_dark.png") {
            ChoiceFrame(
                asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = wordForMeaning()),
                darkTheme = true,
            )
        }
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun text_wrongFinal_smallWithLargeText() {
        captureRoboImage("src/test/screenshots/LessonScreen_choose-meaning-text-wrong-final_small-large-text.png") {
            ChoiceFrame(
                asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = wordForMeaning()),
                fontScale = 2f,
            )
        }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningSmallScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every kind of question on the smallest screen, with the largest text of Android and the largest Chinese characters of
 * the app at once (spec lesson, KB-43).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class ChooseMeaningSmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(
        exercise: ChooseMeaningExercise,
        feedback: AnswerFeedback? = null,
        answer: String? = null,
        hanziScale: Float = MAX_HANZI_SCALE,
        pinyinShown: Boolean = true,
    ) = composeRule.setContent {
        CompositionLocalProvider(LocalHanziScale provides hanziScale) {
            ChoiceFrame(asking(feedback, answer, exercise), fontScale = 2f, pinyinShown = pinyinShown)
        }
    }

    private fun assertAllCanBeRead(vararg options: String, button: String) {
        composeRule.assertNoTextIsCut()
        composeRule.assertNoWordIsBroken()
        options.forEach { composeRule.onNode(hasText(it, substring = true)).performScrollTo().assertIsDisplayed() }
        val main = composeRule.onNodeWithText(button).assertIsDisplayed()
        assertEquals(main.getUnclippedBoundsInRoot(), main.getBoundsInRoot())
        assertTrue(main.getUnclippedBoundsInRoot().height.value >= 52f)
    }

    /** For the words among the options: [assertNoWordIsBroken] lets any two characters part, as a sentence may. */
    private fun assertOnOneLine(vararg words: String) = words.forEach { word ->
        val nodes = composeRule.onAllNodes(hasTextExactly(word), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("\"$word\" is there", nodes.isNotEmpty())
        nodes.forEach { node ->
            val results = mutableListOf<TextLayoutResult>()
            composeRule.runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
            assertEquals("lines of \"$word\"", 1, results.single().lineCount)
        }
    }

    private fun assertSoundCanBeReached(name: String) {
        val button = composeRule.onNodeWithContentDescription(name).performScrollTo().assertIsDisplayed()
        assertEquals(button.getUnclippedBoundsInRoot().height.value, button.getBoundsInRoot().height.value, 0.5f)
    }

    @Test
    fun hanzi() {
        show(meaningOfThing())
        assertAllCanBeRead("đồ vật", "đông và tây", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
    }

    @Test
    fun hanzi_wrongFinal() {
        show(meaningOfThing(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("Bạn chọn", "phía đông", button = "Tiếp tục")
    }

    @Test
    fun twoWords() {
        show(meaningOfPhrase("谢谢老师", thanks, teacher))
        assertAllCanBeRead("谢谢老师", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
    }

    @Test
    fun sentence() {
        show(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student))
        assertAllCanBeRead("谢谢老师，学生买东西。", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
    }

    @Test
    fun listen() {
        show(meaningOfSound())
        assertAllCanBeRead("đồ vật", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
        assertSoundCanBeReached("Nghe chậm")
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun listen_turned() {
        show(meaningOfSound())
        assertAllCanBeRead("đồ vật", "phía đông", button = "Kiểm tra")
        assertSoundCanBeReached("Nghe")
        assertSoundCanBeReached("Nghe chậm")
    }

    @Test
    fun text() {
        show(wordForMeaning("đồ dùng học tập của học sinh"))
        assertAllCanBeRead("学生", "老师", "书", button = "Kiểm tra")
        assertOnOneLine("学生", "老师", "书")
    }

    @Test
    fun text_wrongFinal() {
        show(wordForMeaning(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("老师", "书", button = "Tiếp tục")
        assertOnOneLine("学生", "老师", "书")
        assertSoundCanBeReached("Nghe")
    }

    /** "Your answer" is the longest mark beside an option. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_wrongFinal() {
        show(meaningOfThing().withLongMeanings(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("đường nghiêng", "phía đông", button = "Continue")
        val answer = composeRule.onNodeWithText("đường nghiêng", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val mark = composeRule.onNodeWithText("Your answer", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("under the answer", mark.top >= answer.bottom)
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_text_wrongFinal() {
        show(wordForMeaning(), AnswerFeedback.WRONG_FINAL, WRONG)
        assertAllCanBeRead("老师", "书", button = "Continue")
        assertOnOneLine("学生", "老师", "书")
    }

    /**
     * At the usual size too: three characters and "Your answer" do not fit on one line with the largest text. Pinyin is
     * hidden because it cannot break, so it would move the mark by itself.
     */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_text_wordOfThreeCharacters() {
        show(taxiForStudent(), AnswerFeedback.WRONG_FINAL, WRONG, hanziScale = 1f, pinyinShown = false)
        assertAllCanBeRead("出租车", "书", button = "Continue")
        assertOnOneLine("学生", "出租车", "书")
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_text_wordOfThreeCharacters_largestHanzi() {
        show(taxiForStudent(), AnswerFeedback.WRONG_FINAL, WRONG, pinyinShown = false)
        assertAllCanBeRead("出租车", "书", button = "Continue")
        assertOnOneLine("学生", "出租车", "书")
    }

    /** The wrong option is a word of three characters. */
    private fun taxiForStudent() = wordForMeaning().let { question ->
        val taxi = MeaningOption(WRONG, OptionLabel.Hanzi("出租车", "chūzūchē"), whyWrong = "出租车 là xe taxi.")
        question.copy(options = question.options.map { if (it.id == WRONG) taxi else it })
    }

    /** "nghiêng" is as long as a syllable of Vietnamese gets. */
    private fun ChooseMeaningExercise.withLongMeanings() = copy(
        options = listOf(
            MeaningOption(RIGHT, OptionLabel.Meaning("nghiên cứu sinh ở trường đại học"), whyWrong = null),
            MeaningOption(WRONG, OptionLabel.Meaning("đường nghiêng"), whyWrong = WHY_WRONG),
            MeaningOption(OTHER, OptionLabel.Meaning("phía đông"), whyWrong = null),
        ),
    )
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaningTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ChooseMeaningTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val taps = mutableListOf<Sound>()
    private var soundState = AudioButtonState.Idle
    private val audio = object : QuestionAudio {
        override fun stateOf(sound: Sound) = soundState

        override fun onTap(sound: Sound) {
            taps += sound
        }
    }

    /** Shows [exercise] and gives the way to go on to another moment of it. */
    private fun show(exercise: ChooseMeaningExercise, pinyinShown: Boolean = true): (AnswerFeedback?, String?) -> Unit {
        val stage = mutableStateOf(asking(exercise = exercise))
        composeRule.setContent { ChoiceFrame(stage.value, audio = audio, pinyinShown = pinyinShown) }
        return { feedback, answer ->
            stage.value = asking(feedback, answer, exercise)
            composeRule.waitForIdle()
        }
    }

    private fun topOf(text: String) = boundsOf(text).top.value

    private fun boundsOf(text: String) =
        composeRule.onNode(hasText(text, substring = true) and isInTheQuestion).getUnclippedBoundsInRoot()

    private val isInTheQuestion = hasAnyAncestor(panelRegion).not()

    private val panelTop: Float get() = composeRule.onNode(panelRegion).getUnclippedBoundsInRoot().top.value

    /** The drawn characters [hanzi], in the order of the sentence, each with its place on screen. */
    private fun drawn(hanzi: String): List<Pair<Char, DpRect>> {
        fun SemanticsNode.all(): List<SemanticsNode> = listOf(this) + children.flatMap { it.all() }
        return composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode().all().mapNotNull { node ->
            val text = node.config.getOrNull(SemanticsProperties.Text)?.singleOrNull()?.text
            val character = text?.singleOrNull()?.takeIf { it in hanzi } ?: return@mapNotNull null
            val bounds = with(node.layoutInfo.density) {
                node.boundsInRoot.run { DpRect(left.toDp(), top.toDp(), right.toDp(), bottom.toDp()) }
            }
            character to bounds
        }
    }

    private fun assertOnOneLine(word: String) {
        val drawn = drawn(word)
        assertEquals(word, drawn.map { it.first }.joinToString(""))
        assertEquals("$word is on one line", 1, drawn.map { it.second.bottom }.distinct().size)
    }

    @Test
    fun hanzi_showsTheWordItsSoundAndTheMeanings() {
        show(meaningOfThing())

        composeRule.onNodeWithText("Từ này nghĩa là gì?").assertIsDisplayed()
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        listOf("đồ vật", "đông và tây", "phía đông").forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        composeRule.onNodeWithContentDescription("Nghe").performClick()

        assertEquals(listOf(Sound(audioOf("dongxi"))), taps)
    }

    @Test
    fun hanzi_pinyinFollowsTheSwitch() {
        show(meaningOfThing(), pinyinShown = false)

        composeRule.onNodeWithText("东西").assertIsDisplayed()
        assertFalse(composeRule.everythingSaid().contains("dōng"))
    }

    /** Only the prompt is asked about. The other words of the question are there for the panel. */
    @Test
    fun hanzi_otherWordsOfTheQuestionStayOut() {
        show(meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id)))

        assertFalse(composeRule.everythingSaid().contains("老师"))
    }

    /** A character the lesson has no word for still shows, without a reading. */
    @Test
    fun hanzi_withoutItsWord_stillShows() {
        show(meaningOfPhrase("买书", thing))

        composeRule.onNodeWithText("买书").assertIsDisplayed()
        assertTrue("large", boundsOf("买书").height > 100.dp)
    }

    /** "This word" over a sentence would be wrong, whether it is read or heard. */
    @Test
    fun title_tellsAWordFromASentence() {
        val stage = mutableStateOf(asking())
        composeRule.setContent { ChoiceFrame(stage.value, audio = audio) }
        fun assertTitles(read: String, heard: String, phrase: ChooseMeaningExercise) {
            val hanzi = (phrase.prompt as MeaningPrompt.Hanzi).hanzi
            stage.value = asking(exercise = phrase)
            composeRule.onNodeWithText(read).assertIsDisplayed()
            val listening = phrase.copy(prompt = MeaningPrompt.Listen(audioOf("phrase"), hanzi))
            stage.value = asking(exercise = listening)
            composeRule.onNodeWithText(heard).assertIsDisplayed()
            stage.value = asking(AnswerFeedback.CORRECT, RIGHT, listening)
            composeRule.onNodeWithText(heard).assertIsDisplayed()
        }

        listOf(
            meaningOfPhrase("谢谢老师", thanks, teacher),
            meaningOfPhrase("谢谢，老师！", thanks, teacher),
            // Only what is asked about has its word; 是 is a word of its own all the same.
            meaningOfPhrase("是老师", teacher),
        ).forEach { assertTitles("Câu này nghĩa là gì?", "Câu bạn nghe có nghĩa là gì?", it) }
        listOf(
            meaningOfPhrase("老师", teacher),
            meaningOfPhrase("老师！", teacher),
            meaningOfPhrase("老师", teacher, thing),
            // Without any word nothing tells how many there are.
            meaningOfPhrase("买书", thing),
            meaningOfPhrase("买书，买书！", thing),
        ).forEach { assertTitles("Từ này nghĩa là gì?", "Từ bạn nghe có nghĩa là gì?", it) }
    }

    @Test
    fun listen_keepsTheWordBackUntilTheQuestionIsOver() {
        val goOn = show(meaningOfSound())
        fun wordIsSaid() = listOf("东", "西", "dōng").any { it in composeRule.everythingSaid() }

        composeRule.onNodeWithText("Từ bạn nghe có nghĩa là gì?").assertIsDisplayed()
        listOf("đồ vật", "đông và tây", "phía đông").forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
        assertFalse("while choosing", wordIsSaid())
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        assertFalse("after a first wrong try", wordIsSaid())
        goOn(AnswerFeedback.WRONG_FINAL, WRONG)
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        goOn(null, null)
        assertFalse("at the next try", wordIsSaid())
        goOn(AnswerFeedback.CORRECT, RIGHT)
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nghe").assertIsDisplayed()
    }

    @Test
    fun listen_hasTheSoundAtTwoSpeeds() {
        show(meaningOfSound())

        composeRule.onNodeWithContentDescription("Nghe").performClick()
        composeRule.onNodeWithContentDescription("Nghe chậm").performClick()

        assertEquals(listOf(Sound(audioOf("dongxi")), Sound(audioOf("dongxi"), slow = true)), taps)
    }

    /** Numbers of `ListenPrompt` in the design, `LessonScreen_tone-contrast_light.md`. */
    @Test
    fun listen_hasALargeButtonInTheMiddle() {
        show(meaningOfSound())

        val large = composeRule.onNodeWithContentDescription("Nghe").getUnclippedBoundsInRoot()
        val slow = composeRule.onNodeWithContentDescription("Nghe chậm").getUnclippedBoundsInRoot()
        assertEquals(140f, large.width.value, 0.5f)
        assertEquals(140f, large.height.value, 0.5f)
        assertEquals(205.5f, (large.left + large.right).value / 2, 0.5f)
        assertEquals(205.5f, (slow.left + slow.right).value / 2, 0.5f)
        assertEquals(16f, (slow.top - large.bottom).value, 0.5f)
    }

    @Test
    fun text_offersWordsWithTheirReading() {
        show(wordForMeaning())

        composeRule.onNodeWithText("Từ nào có nghĩa này?").assertIsDisplayed()
        composeRule.onNodeWithText("học sinh").assertIsDisplayed()
        listOf("学生" to "xuésheng", "老师" to "lǎoshī", "书" to "shū").forEach { (hanzi, pinyin) ->
            composeRule.onNode(hasText(hanzi) and hasText(pinyin)).assertIsDisplayed()
            val upper = composeRule.onNodeWithText(hanzi, useUnmergedTree = true).getUnclippedBoundsInRoot()
            val lower = composeRule.onNodeWithText(pinyin, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals("$pinyin is under its word", 4f, (lower.top - upper.bottom).value, 0.5f)
            assertEquals(upper.left.value, lower.left.value, 0.5f)
        }
    }

    @Test
    fun text_pinyinFollowsTheSwitch() {
        show(wordForMeaning(), pinyinShown = false)

        composeRule.onNodeWithText("学生").assertIsDisplayed()
        val said = composeRule.everythingSaid()
        listOf("xuésheng", "lǎoshī", "shū").forEach { assertFalse(it, it in said) }
    }

    @Test
    fun text_optionsAreReadAsChinese() {
        show(wordForMeaning())

        val option = composeRule.onNodeWithText("学生", useUnmergedTree = true).fetchSemanticsNode().texts().single()
        assertTrue(option.spanStyles.any { it.item.localeList == LocaleList("zh-Hans") && it.end - it.start == 2 })
    }

    /** To hear the word while choosing would tell which one it is. */
    @Test
    fun text_canOnlyBeHeardOnceItIsOver() {
        val goOn = show(wordForMeaning())
        val speaker = composeRule.onNodeWithContentDescription("Nghe")

        speaker.assertDoesNotExist()
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        speaker.assertDoesNotExist()
        goOn(AnswerFeedback.WRONG_FINAL, WRONG)
        speaker.performClick()
        assertEquals(listOf(Sound(audioOf("xuesheng"))), taps)
        composeRule.onNodeWithText("Chưa đúng. Đáp án: 学生").assertIsDisplayed()
    }

    @Test
    fun text_ofTwoWords_namesEachSound() {
        val goOn = show(wordForMeaning("cảm ơn học sinh", listOf(thanks.id, student.id)))
        goOn(AnswerFeedback.CORRECT, RIGHT)

        composeRule.onNodeWithContentDescription("Nghe 谢谢").performClick()
        composeRule.onNodeWithContentDescription("Nghe 学生").performClick()

        assertEquals(listOf(Sound(audioOf("xiexie")), Sound(audioOf("xuesheng"))), taps)
    }

    @Test
    fun text_wordWithoutSound_hasNoButton() {
        val silent = student.copy(audio = null)
        composeRule.setContent {
            ChoiceFrame(asking(AnswerFeedback.CORRECT, RIGHT, wordForMeaning()), words = listOf(silent))
        }

        composeRule.onAllNodesWithContentDescription("Nghe").fetchSemanticsNodes().let { assertTrue(it.isEmpty()) }
    }

    @Test
    fun wrongAnswer_saysWhyOfTheChosenOption() {
        val goOn = show(meaningOfThing(explanation = null))

        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        composeRule.onNodeWithText(WHY_WRONG).assertIsDisplayed()
        goOn(AnswerFeedback.WRONG_FIRST, OTHER)
        composeRule.onNodeWithText(WHY_WRONG).assertDoesNotExist()
        goOn(AnswerFeedback.WRONG_FINAL, WRONG)
        composeRule.onNodeWithText("Chưa đúng. Đáp án: đồ vật").assertIsDisplayed()
        composeRule.onNodeWithText(WHY_WRONG).assertIsDisplayed()
    }

    /** The word stands in the middle of the room left over, and moves up when the panel needs that room. */
    @Test
    fun parts_standWhereTheDesignHasThem() {
        val goOn = show(meaningOfThing())

        val title = boundsOf("Từ này nghĩa là gì?")
        val word = boundsOf("东西")
        val first = boundsOf("đồ vật")
        assertEquals(84f, title.top.value, 0.5f)
        val above = word.top - title.bottom
        val below = first.top - word.bottom
        assertEquals("in the middle", above.value, below.value, 1f)
        assertTrue("there is room", above > 80.dp)
        assertEquals("options end above the button", 783f, boundsOf("phía đông").bottom.value, 0.5f)
        goOn(AnswerFeedback.CORRECT, RIGHT)
        assertEquals(124f, topOf("东西"), 0.5f)
        assertEquals(376f, topOf("đồ vật"), 1f)
    }

    private fun assertOptionsAreAboveThePanel() {
        val last = boundsOf("phía đông").bottom.value
        assertTrue("options end at $last, panel starts at $panelTop", last <= panelTop)
    }

    @Test
    fun twoWords_leaveTheOptionsInSight() {
        val goOn = show(meaningOfPhrase("谢谢老师", thanks, teacher))
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)

        composeRule.onNodeWithText("谢谢老师, xièxielǎoshī").assertIsDisplayed()
        assertOptionsAreAboveThePanel()
    }

    @Test
    fun sentence_leavesTheOptionsInSight() {
        val goOn = show(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student))
        val speaker = composeRule.onNodeWithContentDescription("Nghe").assertIsDisplayed()
        val sentence = boundsOf("谢谢老师")
        assertTrue("beside the sentence", sentence.right <= speaker.getUnclippedBoundsInRoot().left)

        goOn(AnswerFeedback.WRONG_FIRST, WRONG)

        composeRule.onNodeWithText("谢谢老师，学生买东西。").assertIsDisplayed()
        composeRule.onNodeWithText("lǎo", useUnmergedTree = true).assertExists()
        assertOptionsAreAboveThePanel()
        speaker.performClick()
        assertEquals(listOf(Sound(audioOf("phrase"))), taps)
    }

    /** 东 alone would fit at the end of the first line. */
    @Test
    fun sentence_breaksBetweenWords() {
        show(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student))

        listOf("老师，", "学生", "东西。").forEach(::assertOnOneLine)
        val (first, last) = drawn("老东").map { it.second }
        assertTrue("there are two lines", last.top > first.bottom)
    }

    /** With the largest text two of these wide syllables fit on a line, and the second one begins a word. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun twoWords_breakBetweenWords() {
        fun wordOf(vararg syllables: Syllable) =
            thing.copy(syllables[0].hanzi, syllables.joinToString("") { it.hanzi }, syllables.toList())
        val install = wordOf(Syllable("装", "zhuāng", "zh", "uang", 1))
        val window = wordOf(Syllable("窗", "chuāng", "ch", "uang", 1), Syllable("户", "hu", "h", "u", 5))
        composeRule.setContent {
            ChoiceFrame(
                stage = asking(exercise = meaningOfPhrase("装窗户", install, window)),
                fontScale = 2f,
                words = listOf(install, window),
            )
        }

        assertOnOneLine("窗户")
        val (first, last) = drawn("装窗").map { it.second }
        assertTrue("there are two lines", last.top > first.bottom)
    }

    /** The panel takes room from the word, not from the options. */
    @Test
    @Config(qualifiers = "vi-w411dp-h640dp-xxhdpi")
    fun hanzi_onALowWindow_isSmallerWhileThePanelIsOpen() {
        val goOn = show(meaningOfThing())
        val before = boundsOf("东西").height
        goOn(AnswerFeedback.WRONG_FIRST, WRONG)
        val after = boundsOf("东西").height

        assertTrue("$before before, $after after", after < before)
    }

    /** Every kind of question says why there is nothing to hear, and the kind in words only once it has a button. */
    @Test
    fun missingSound_isSaidInWords() {
        soundState = AudioButtonState.Failed
        val stage = mutableStateOf(asking(exercise = meaningOfThing()))
        composeRule.setContent { ChoiceFrame(stage.value, audio = audio) }
        fun underTheButton(exercise: ChooseMeaningExercise, name: String, feedback: AnswerFeedback? = null) {
            stage.value = asking(feedback, feedback?.let { RIGHT }, exercise)
            val notice = composeRule.onNodeWithText(NOTICE).assertIsDisplayed().getUnclippedBoundsInRoot()
            val button = composeRule.onNodeWithContentDescription(name).getUnclippedBoundsInRoot()
            assertTrue("$notice is under $button", notice.top >= button.bottom)
        }

        underTheButton(meaningOfThing(), "Thử lại, Nghe")
        underTheButton(meaningOfPhrase("谢谢老师，学生买东西。", thing, teacher, thanks, student), "Thử lại, Nghe")
        underTheButton(meaningOfSound(), "Thử lại, Nghe chậm")
        stage.value = asking(exercise = wordForMeaning())
        composeRule.onNodeWithText(NOTICE).assertDoesNotExist()
        underTheButton(wordForMeaning(), "Thử lại, Nghe", AnswerFeedback.CORRECT)
    }

    /** The buttons of this kind are in the middle, so the words are too. */
    @Test
    fun listen_missingSound_isSaidInTheMiddle() {
        soundState = AudioButtonState.Failed
        show(meaningOfSound())

        val results = mutableListOf<TextLayoutResult>()
        val notice = composeRule.onNodeWithText(NOTICE)
        notice.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        val layout = results.single()
        val middle = (layout.getLineLeft(0) + layout.getLineRight(0)) / 2
        assertEquals(layout.size.width / 2f, middle, 1f)
        assertEquals(205.5f, notice.getUnclippedBoundsInRoot().run { left + right }.value / 2, 0.5f)
    }

    @Test
    fun pieces_areTheLongestWordsAndWhatIsBetween() {
        val east = thing.copy(hanzi = "东", syllables = thing.syllables.take(1))

        val pieces = piecesOf("买东西，东！", listOf(east, thing))

        assertEquals(
            listOf(
                SentencePiece.Plain("买"),
                SentencePiece.Word(thing.toneSyllables),
                SentencePiece.Plain("，"),
                SentencePiece.Word(east.toneSyllables),
                SentencePiece.Plain("！"),
            ),
            pieces,
        )
    }

    private companion object {
        const val NOTICE = "Chưa tải được tiếng"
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

/** The design images whose subject is the panel under a question (ADR-0020), with "Chọn nghĩa" as the question. */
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
        captureRoboImage("src/test/screenshots/LessonScreen_correct_light.png") { ChoiceFrame(correct) }
    }

    @Test
    fun correct_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_correct_dark.png") {
            ChoiceFrame(correct, darkTheme = true)
        }
    }

    /** Two words with a Sino-Vietnamese reading: each block names its word (spec lesson, KB-3). */
    @Test
    fun correct_twoWords() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        captureRoboImage("src/test/screenshots/LessonScreen_correct-two-words_light.png") {
            ChoiceFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher),
            )
        }
    }

    @Test
    fun wrongFirst_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-first_light.png") { ChoiceFrame(wrongFirst) }
    }

    /** The lesson does not say why this option is wrong (design README, 2.3). */
    @Test
    fun wrongFirst_withoutReason() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-first-no-reason_light.png") {
            ChoiceFrame(asking(AnswerFeedback.WRONG_FIRST, answer = OTHER))
        }
    }

    @Test
    fun wrongFinal_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_light.png") { ChoiceFrame(wrongFinal) }
    }

    @Test
    fun wrongFinal_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_dark.png") {
            ChoiceFrame(wrongFinal, darkTheme = true)
        }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_small.png") { ChoiceFrame(wrongFinal) }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_smallWithLargeText() {
        captureRoboImage("src/test/screenshots/LessonScreen_wrong-final_small-large-text.png") {
            ChoiceFrame(wrongFinal, fontScale = 2f)
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors and sizes are those of the design, `components.md`, section AnswerOption. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AnswerOptionTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<AnswerState>()

    @Test
    fun everyState_hasItsColors() {
        setEveryState()

        val window = composeRule.drawWindow()
        val expected = mapOf(
            AnswerState.Default to listOf("#747A96", "#FFFFFF", "#12152B"),
            AnswerState.Selected to listOf("#2338DB", "#DFE4FF", "#14208A"),
            AnswerState.Correct to listOf("#1B7438", "#DDF5E1", "#0B4F22"),
            AnswerState.Solution to listOf("#1B7438", "#DDF5E1", "#0B4F22"),
            AnswerState.Wrong to listOf("#B52A0B", "#FFE6DE", "#7F1B04"),
            AnswerState.Faded to listOf("#E6E9F3", "#E6E9F3", "#505672"),
        )
        assertEquals(AnswerState.entries.toSet(), expected.keys)
        expected.forEach { (state, colors) ->
            val option = composeRule.onNodeWithTag(state.name)
            val (border, ground, text) = colors
            assertEquals("$state border", border, hexOf(option.pixelAt(window, 100.dp, 0.5.dp)))
            // 1.5 dp down is still the border of a thin line, and past that of a hair line.
            val thin = state != AnswerState.Default && state != AnswerState.Faded
            val second = if (thin) border else ground
            assertEquals("$state border width", second, hexOf(option.pixelAt(window, 100.dp, 1.5.dp)))
            assertEquals("$state ground", ground, hexOf(option.pixelAt(window, 200.dp, 28.dp)))
            val drawn = (17..60).flatMap { x -> (18..38).map { y -> hexOf(option.pixelAt(window, x.dp, y.dp)) } }
            assertTrue("$state text", text in drawn)
        }
    }

    @Test
    fun everyState_hasTheSizeOfTheDesign() {
        setEveryState()

        AnswerState.entries.forEach { composeRule.onNodeWithTag(it.name).assertSize(width = 411f, height = 56f) }
        // 16 of padding and the border, as on the design.
        assertEquals(17f, composeRule.part("Default", "Default").getUnclippedBoundsInRoot().left.value, 0.5f)
        assertEquals(18f, composeRule.part("Wrong", "Wrong").getUnclippedBoundsInRoot().left.value, 0.5f)
    }

    /** Right and wrong can be told apart without colors: a word, and a tick or a cross. */
    @Test
    fun results_haveAWordAndAnIcon() {
        setEveryState()

        val marks = mapOf(
            AnswerState.Correct to "Đúng",
            AnswerState.Solution to "Đáp án",
            AnswerState.Wrong to "Bạn chọn",
        )
        val window = composeRule.drawWindow()
        AnswerState.entries.forEach { state ->
            val option = composeRule.onNodeWithTag(state.name)
            val mark = marks[state]
            if (mark == null) option.assertTextEquals(state.name) else option.assertTextEquals(state.name, mark)
            val width = option.getUnclippedBoundsInRoot().width
            if (mark != null) {
                // The word ends 8 before the icon, so what the lines below measure is the icon.
                val word = composeRule.onNodeWithText(mark, useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertEquals("$state word", (width - 50.dp).value, word.right.value, 0.5f)
            }
            val ground = hexOf(option.pixelAt(window, 200.dp, 28.dp))

            // The icon is 24 dp, 16 and the border from the edge. A cross has ink in its middle, a tick has not.
            fun inkAt(x: Float, y: Float) = hexOf(option.pixelAt(window, width - 42.dp + x.dp, 16.dp + y.dp)) != ground
            val ink = (0..23).sumOf { y -> (0..23).count { x -> inkAt(x + 0.5f, y + 0.5f) } }
            assertEquals("$state has an icon", mark != null, ink > 0)
            assertEquals("$state has a cross", state == AnswerState.Wrong, inkAt(12f, 12f))
        }
    }

    @Test
    fun onlyAnOpenOption_takesTaps() {
        setEveryState()

        AnswerState.entries.forEach { composeRule.onNodeWithTag(it.name).performTouchInput { click() } }
        composeRule.waitForIdle()
        assertEquals(listOf(AnswerState.Default, AnswerState.Selected), clicks)
        listOf(AnswerState.Correct, AnswerState.Solution, AnswerState.Wrong, AnswerState.Faded).forEach {
            composeRule.onNodeWithTag(it.name).assertIsNotEnabled()
        }
    }

    @Test
    fun screenReader_knowsWhichOneIsChosen() {
        setEveryState()

        val chosen = setOf(AnswerState.Selected, AnswerState.Correct, AnswerState.Wrong)
        AnswerState.entries.forEach { state ->
            val option = composeRule.onNodeWithTag(state.name)
            option.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            if (state in chosen) option.assertIsSelected() else option.assertIsNotSelected()
            val spoken = option.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
            val expected = if (state == AnswerState.Wrong) listOf("Chưa đúng") else null
            assertEquals("$state is called wrong", expected, spoken)
        }
    }

    @Test
    fun enabledFalse_keepsTheLookButTakesNoTaps() {
        composeRule.setOnGround {
            AnswerOption("one", AnswerState.Default, { clicks += AnswerState.Default }, Modifier.testTag("off"), false)
            AnswerOption("two", AnswerState.Default, {}, Modifier.testTag("on"))
        }

        composeRule.onNodeWithTag("off").assertIsNotEnabled().performTouchInput { click() }
        composeRule.onNodeWithTag("on").assertIsEnabled().performClick()
        assertEquals(emptyList<AnswerState>(), clicks)
        val window = composeRule.drawWindow()
        listOf("off", "on").forEach { tag ->
            assertEquals(tag, "#747A96", hexOf(composeRule.onNodeWithTag(tag).pixelAt(window, 100.dp, 0.5.dp)))
        }
    }

    @Test
    fun hanziContent_takesTheColorOfTheState() {
        composeRule.setOnGround {
            AnswerOption(AnswerState.Wrong, {}, Modifier.testTag("hanzi")) { HanziText("老师") }
        }

        val window = composeRule.drawWindow()
        assertTrue(window.shows(Color(0xFF7F1B04), composeRule.part("hanzi", "老师").rect))
        composeRule.onNodeWithTag("hanzi").assertTextEquals("老师", "Bạn chọn")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_longAnswerWrapsBesideItsMark() {
        val long = "nghiêng người sang một bên rồi nhìn lên trời"
        composeRule.setOnGround(fontScale = 2f) { AnswerOption(long, AnswerState.Wrong, {}, Modifier.testTag("long")) }

        composeRule.assertNoTextIsCut()
        val answer = composeRule.part("long", long)
        val mark = composeRule.onNodeWithText("Bạn chọn", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("the mark is beside the answer", answer.getUnclippedBoundsInRoot().right <= mark.left)
        val layout = answer.textLayout()
        repeat(layout.lineCount - 1) { line ->
            assertEquals("line $line ends between words", ' ', long[layout.getLineEnd(line) - 1])
        }
    }

    /** "nghiêng" is as long as a syllable of Vietnamese gets, and "Your answer" is the longest mark. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_markThatWouldBreakAWord_goesUnder() {
        val long = "đường nghiêng"
        composeRule.setOnGround(fontScale = 2f) {
            AnswerOption(long, AnswerState.Wrong, {}, Modifier.width(328.dp).testTag("long"))
            AnswerOption("phía đông", AnswerState.Wrong, {}, Modifier.width(328.dp).testTag("short"))
        }

        composeRule.assertNoTextIsCut()
        val answer = composeRule.part("long", long)
        val mark = composeRule.part("long", "Your answer").getUnclippedBoundsInRoot()
        val bounds = answer.getUnclippedBoundsInRoot()
        assertEquals("under the answer", 4f, (mark.top - bounds.bottom).value, 0.5f)
        assertEquals("at its left", bounds.left.value, mark.left.value, 0.5f)
        assertTrue(mark.bottom < composeRule.onNodeWithTag("long").getUnclippedBoundsInRoot().bottom)
        assertEquals("with the whole width", 1, answer.textLayout().lineCount)
        val beside = composeRule.part("short", "Your answer").getUnclippedBoundsInRoot()
        assertTrue(beside.left >= composeRule.part("short", "phía đông").getUnclippedBoundsInRoot().right)
    }

    /** Chinese may break between any two characters, so nothing but the option keeps a word in one piece. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_markThatWouldSplitAChineseWord_goesUnder() {
        val word = Chuzuche.string
        composeRule.setOnGround(fontScale = 2f) {
            val width = Modifier.width(328.dp)
            AnswerOption(AnswerState.Wrong, {}, width.testTag("plain")) { HanziText(word) }
            AnswerOption(AnswerState.Wrong, {}, width.testTag("syllables")) {
                ToneWord(Chuzuche, Modifier.testTag("word"), ToneWordSize.Medium, showPinyin = false)
            }
            AnswerOption(AnswerState.Wrong, {}, width.testTag("short")) { HanziText("书") }
        }

        composeRule.assertNoTextIsCut()
        assertEquals("on one line", 1, composeRule.part("plain", word).textLayout().lineCount)
        val tops = Chuzuche.map { composeRule.part("word", it.hanzi).getUnclippedBoundsInRoot().top.value }
        assertEquals("on one line", 1, tops.distinct().size)
        fun markOf(tag: String) = composeRule.part(tag, "Your answer").getUnclippedBoundsInRoot()
        assertTrue(markOf("plain").top >= composeRule.part("plain", word).getUnclippedBoundsInRoot().bottom)
        assertTrue(markOf("syllables").top >= composeRule.part("word", "车").getUnclippedBoundsInRoot().bottom)
        assertTrue(markOf("short").left >= composeRule.part("short", "书").getUnclippedBoundsInRoot().right)
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_chineseWiderThanTheOption_wraps() {
        val long = "出租车出租车出租车"
        composeRule.setOnGround(fontScale = 2f) {
            AnswerOption(AnswerState.Wrong, {}, Modifier.width(328.dp).testTag("long")) { HanziText(long) }
        }

        composeRule.assertNoTextIsCut()
        assertTrue(composeRule.part("long", long).textLayout().lineCount > 1)
        val mark = composeRule.part("long", "Your answer").getUnclippedBoundsInRoot()
        assertTrue(mark.top >= composeRule.part("long", long).getUnclippedBoundsInRoot().bottom)
    }

    /**
     * The limit that the KDoc of [AnswerOption] tells. It stops an option of any state, so the first test of a new kind
     * of content finds it. When this test fails the limit is gone, and so can be those lines.
     */
    @Test
    fun contentThatComposesWhileItIsMeasured_isNotAllowed() {
        assertThrows(IllegalStateException::class.java) {
            composeRule.setOnGround { AnswerOption(AnswerState.Default, {}) { LazyRow { item { Text("one") } } } }
            composeRule.waitForIdle()
        }
    }

    private fun setEveryState() = composeRule.setOnGround {
        AnswerState.entries.forEach { AnswerOption(it.name, it, { clicks += it }, Modifier.testTag(it.name)) }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AudioButtonTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors are those of the design, `components.md`, section AudioButton; the design does not draw a failed load. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AudioButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<AudioButtonState>()

    @Before
    fun setButtons() = composeRule.setOnGround {
        AudioButtonState.entries.forEach { AudioButton(it, { clicks += it }, Modifier.testTag(it.name)) }
        AudioButton(AudioButtonState.Idle, {}, Modifier.testTag(SAMPLE), contentDescription = "Nghe giọng mẫu")
        AudioButton(AudioButtonState.Failed, {}, Modifier.testTag(SLOW), contentDescription = "Nghe chậm")
        AudioButton(AudioButtonState.Failed, {}, Modifier.testTag(EXPLAINED), failureInView = true)
        AudioButton(AudioButtonState.Idle, {}, Modifier.testTag(LARGE), large = true)
    }

    @Test
    fun everyState_hasItsSizeColorsAndIcon() {
        val window = composeRule.drawWindow()
        val expected = mapOf(
            AudioButtonState.Loading to "#DFE4FF",
            AudioButtonState.Idle to "#DFE4FF",
            AudioButtonState.Playing to "#2338DB",
            AudioButtonState.Failed to "#FFFFFF",
        )
        val shapes = expected.map { (state, ground) ->
            val button = composeRule.onNodeWithTag(state.name)
            button.assertSize(width = 56f, height = 56f)
            assertEquals("$state ground", ground, hexOf(button.pixelAt(window, 8.dp, 28.dp)))
            // Where the icon, 24 dp in the middle, differs from the ground.
            (16..39).flatMap { y -> (16..39).map { x -> hexOf(button.pixelAt(window, x.dp, y.dp)) != ground } }
        }
        assertEquals("four different icons", 4, shapes.toSet().size)
        // The stop icon is a filled square.
        assertEquals("#FFFFFF", hexOf(composeRule.onNodeWithTag("Playing").pixelAt(window, 28.dp, 28.dp)))
    }

    /** Numbers of `ListenPrompt` in the design: 140 wide, an icon of 48, corners of 24. */
    @Test
    fun large_isForAQuestionThatIsOnlyHeard() {
        val window = composeRule.drawWindow()
        val button = composeRule.onNodeWithTag(LARGE)

        button.assertSize(width = 140f, height = 140f)
        val ground = "#DFE4FF"
        fun isInk(x: Int, y: Int) = hexOf(button.pixelAt(window, x.dp, y.dp)) != ground
        val ink = (30..110).flatMap { y -> (30..110).filter { isInk(it, y) } }
        assertTrue("icon from ${ink.min()} to ${ink.max()}", ink.min() in 46..55 && ink.max() in 85..93)
        assertTrue("the corner is round", isInk(5, 5))
        assertEquals("not rounder than 24", ground, hexOf(button.pixelAt(window, 9.dp, 9.dp)))
    }

    @Test
    fun everyState_isAButtonWithANameAndAState() {
        fun check(tag: String, name: String, state: String?) {
            val button = composeRule.onNodeWithTag(tag)
            button.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            button.assertContentDescriptionEquals(name)
            assertEquals("$tag state", state, button.spokenState())
        }
        check("Loading", "Nghe", "Đang tải")
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertDoesNotExist()
        check("Idle", "Nghe", null)
        check("Playing", "Nghe", "Đang phát")
        check("Failed", "Thử lại, Nghe", "Chưa tải được tiếng")
        check(SLOW, "Thử lại, Nghe chậm", "Chưa tải được tiếng")
        check(EXPLAINED, "Thử lại, Nghe", null)
        check(SAMPLE, "Nghe giọng mẫu", null)
    }

    @Test
    fun everyState_takesTaps_exceptLoading() {
        AudioButtonState.entries.forEach { composeRule.onNodeWithTag(it.name).performClick() }
        assertEquals(listOf(AudioButtonState.Idle, AudioButtonState.Playing, AudioButtonState.Failed), clicks)
        composeRule.onNodeWithTag("Loading").assertIsNotEnabled()
    }

    private companion object {
        const val SAMPLE = "sample"
        const val SLOW = "slow"
        const val EXPLAINED = "explained"
        const val LARGE = "large"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SentenceLineTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** [SentenceLine], [PinyinText] and [HanziText]. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SentenceLineTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** 这是什么？ */
    private val whatIsThis = listOf(
        SentencePiece.Word(listOf(ToneSyllable("这", "zhè", Tone.Fourth))),
        SentencePiece.Word(listOf(ToneSyllable("是", "shì", Tone.Fourth))),
        SentencePiece.Word(Shenme),
        SentencePiece.Plain("？"),
    )

    /** 你好！ */
    private val hello = listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("！"))

    @Test
    fun sizes_matchTheDesign() {
        setColumn {
            SentenceLine(whatIsThis, Modifier.testTag("large"))
            SentenceLine(hello, Modifier.testTag("small"), size = ToneWordSize.Small)
        }

        composeRule.word("large").assertSize(width = 318f, height = 116f)
        composeRule.word("small").assertSize(width = 88f, height = 44f)
        val window = composeRule.drawWindow()
        assertTrue(window.shows(LightAppColors.tone4Line, composeRule.word("large").rect))
        assertFalse(window.shows(LightAppColors.tone3Line, composeRule.word("small").rect))
    }

    @Test
    fun hiddenPinyin_leavesOnlyCharacters() {
        setColumn { SentenceLine(whatIsThis, Modifier.testTag("line"), showPinyin = false, showContour = true) }

        composeRule.word("line").assertSize(height = 64f)
        assertEquals(listOf("这", "是", "什", "么", "？"), composeRule.drawnTexts("line").map { it.string })
        val window = composeRule.drawWindow()
        assertFalse(window.shows(LightAppColors.tone4Line, composeRule.word("line").rect))
    }

    @Test
    fun pinyin_staysAboveItsCharacter_besidePunctuation() {
        setColumn {
            SentenceLine(whatIsThis, Modifier.testTag("large"))
            SentenceLine(whatIsThis, Modifier.testTag("small"), size = ToneWordSize.Small)
        }

        listOf("large", "small").forEach { tag ->
            val pinyin = composeRule.part(tag, "me").rect
            val hanzi = composeRule.part(tag, "么").rect
            val mark = composeRule.part(tag, "？").rect
            assertEquals("$tag: center", hanzi.center.x / DENSITY, pinyin.center.x / DENSITY, 0.5f)
            assertTrue("$tag: $pinyin should be above $hanzi", pinyin.bottom <= hanzi.top)
            assertEquals("$tag: bottom of the mark", hanzi.bottom, mark.bottom, 0f)
            assertTrue("$tag: $mark should be right of $hanzi", mark.left >= hanzi.right)
        }
    }

    @Test
    fun hiddenPinyin_isAsWideAsPlainText() {
        val small = ToneWordSize.Small
        setColumn {
            HanziText("你是老师吗？", Modifier.testTag("text"), style = AppTextStyles.hanziSmall)
            SentenceLine(areYouATeacher(), Modifier.testTag("hidden"), size = small, showPinyin = false)
            SentenceLine(areYouATeacher(), Modifier.testTag("shown"), size = small)
            SentenceLine(areYouATeacher(maKnown = false), Modifier.testTag("unknown"), size = small)
        }

        composeRule.word("text").assertSize(width = 120f, height = 28f)
        val width = composeRule.word("text").rect.width / DENSITY
        composeRule.word("hidden").assertSize(width = width, height = 28f)
        composeRule.word("shown").assertSize(width = 196f, height = 44f)
        composeRule.word("unknown").assertSize(width = 196f, height = 44f)
    }

    @Test
    fun hiddenPinyin_breaksBetweenSyllables() {
        setColumn {
            Box(Modifier.width(110.dp)) {
                SentenceLine(
                    pieces = areYouATeacher(),
                    modifier = Modifier.testTag("line"),
                    size = ToneWordSize.Small,
                    showPinyin = false,
                )
            }
        }

        val rects = composeRule.drawnTexts("line").associate { it.string to it.rect }
        assertEquals(listOf("你", "是", "老", "师", "吗", "？"), rects.keys.toList())
        val first = rects.getValue("你")
        "是老师".forEach { assertEquals("$it", first.top, rects.getValue("$it").top, 0f) }
        val ma = rects.getValue("吗")
        val mark = rects.getValue("？")
        assertTrue("吗 should be on the second line", ma.top >= first.bottom)
        assertEquals("？ should be beside 吗", ma.top, mark.top, 0f)
        assertTrue("？ should be right of 吗", mark.left >= ma.right)
    }

    /** 买 and 东 would fit on the first line together. */
    @Test
    fun aLine_breaksBetweenWords_notInsideOne() {
        val buyThings = listOf(
            SentencePiece.Word(listOf(ToneSyllable("买", "mǎi", Tone.Third))),
            SentencePiece.Word(Dongxi),
            SentencePiece.Plain("。"),
        )

        assertEquals(listOf("买", "东西。"), linesOf(buyThings, width = 70.dp))
    }

    /** A word takes its marks along, those before it too. */
    @Test
    fun marks_stayWithTheirWord() {
        val quote = listOf(
            SentencePiece.Word(Nihao),
            SentencePiece.Plain("，“"),
            SentencePiece.Word(Dongxi),
            SentencePiece.Plain("”。"),
        )

        assertEquals(listOf("你好，", "“东西”。"), linesOf(quote, width = 105.dp))
    }

    /** Characters without a word are no word together: nothing says where one ends. */
    @Test
    fun charactersWithoutAWord_breakAnywhere() {
        val buyABook = listOf(SentencePiece.Word(Nihao), SentencePiece.Plain("买书"))

        assertEquals(listOf("你好买", "书"), linesOf(buyABook, width = 70.dp))
    }

    @Test
    fun aWordWiderThanTheLine_breaksBetweenSyllables() {
        val taxi = listOf(SentencePiece.Word(Nihao), SentencePiece.Word(Chuzuche), SentencePiece.Plain("！买书"))

        assertEquals(listOf("你好", "出租", "车！", "买书"), linesOf(taxi, width = 50.dp))
    }

    /** The characters on each line, in the small size without pinyin: 20 dp for each. */
    private fun linesOf(pieces: List<SentencePiece>, width: Dp): List<String> {
        setColumn {
            Box(Modifier.width(width).testTag("holder")) {
                SentenceLine(pieces, Modifier.testTag("line"), size = ToneWordSize.Small, showPinyin = false)
            }
        }
        val texts = composeRule.drawnTexts("line")
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
        return texts.groupBy { it.rect.bottom }.toSortedMap().values.map { line ->
            line.sortedBy { it.rect.left }.joinToString("") { it.string }
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_scale13_isNotCut() {
        setNarrow(whatIsThis)

        val holder = composeRule.word("holder").rect
        val texts = composeRule.drawnTexts("line")
        assertEquals("zhè 这 shì 是 shén 什 me 么 ？", texts.joinToString(" ") { it.string })
        assertTextsAreWhole(texts, holder)
        val (me, hanzi, mark) = texts.takeLast(3).map { it.rect }
        assertEquals("center", hanzi.center.x / DENSITY, me.center.x / DENSITY, 0.5f)
        assertEquals("？ should be on the line of 么", hanzi.bottom, mark.bottom, 0f)
        assertTrue("？ should not start a line", mark.left > holder.left)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun cellWiderThanTheLine_isNotCut() {
        setNarrow(
            listOf(
                SentencePiece.Plain("“《"),
                SentencePiece.Word(listOf(ToneSyllable("书", "shū", Tone.First))),
                SentencePiece.Plain("》”"),
            ),
        )

        val texts = composeRule.drawnTexts("line")
        assertEquals("“《书》”", texts.map { it.string }.filter { it != "shū" }.joinToString(""))
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
    }

    @Test
    fun screenReader_readsTheSentence() {
        setColumn { SentenceLine(whatIsThis) }

        assertChinese("这是什么？", composeRule.spokenTexts().single().single())
    }

    @Test
    fun pinyinText_colorsEachSyllable() {
        val style = AppTextStyles.pinyinMedium
        setColumn {
            PinyinText(Shenme, Modifier.testTag("page"), style = style)
            Box(Modifier.background(LightAppColors.focus)) {
                PinyinText(Shenme, Modifier.testTag("focus"), style = style, onFocus = true)
            }
        }

        val window = composeRule.drawWindow()
        val page = listOf("shén" to LightAppColors.tone2, "me" to LightAppColors.tone5)
        val focus = listOf("shén" to LightAppColors.tone2OnFocus, "me" to LightAppColors.tone5OnFocus)
        listOf("page" to page, "focus" to focus).forEach { (tag, colors) ->
            colors.forEach { (pinyin, color) ->
                assertTrue("$tag $pinyin", window.shows(color, composeRule.part(tag, pinyin).rect))
            }
        }
    }

    @Test
    fun pinyinText_breaksBetweenSyllables() {
        var limit by mutableStateOf<Dp?>(null)
        setColumn {
            Box(Modifier.testTag("holder").then(limit?.let { Modifier.width(it) } ?: Modifier)) {
                PinyinText(Shenme, Modifier.testTag("pinyin"))
            }
        }

        val (shen, me) = composeRule.drawnTexts("pinyin").map { it.rect }
        assertEquals("one line", shen.top, me.top, 0f)
        assertEquals("no gap", shen.right, me.left, 0f)
        limit = (composeRule.word("pinyin").rect.width / DENSITY).dp - 1.dp
        composeRule.waitForIdle()
        val texts = composeRule.drawnTexts("pinyin")
        assertEquals(listOf("shén", "me"), texts.map { it.string })
        assertTrue("me should be on the second line", texts[1].rect.top >= texts[0].rect.bottom)
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
    }

    @Test
    fun pinyinText_showsNothing_whenOneReadingIsMissing() {
        setColumn {
            Box(Modifier.testTag("known")) { PinyinText(Shenme) }
            Box(Modifier.testTag("no pinyin")) { PinyinText(listOf(Shenme[0], Shenme[1].copy(pinyin = ""))) }
            Box(Modifier.testTag("no tone")) { PinyinText(listOf(Shenme[0], Shenme[1].copy(tone = null))) }
        }

        // The word itself and its two syllables.
        assertEquals(3, composeRule.drawnTexts("known").size)
        assertEquals(0, composeRule.drawnTexts("no pinyin").size)
        assertEquals(0, composeRule.drawnTexts("no tone").size)
        assertEquals(1, composeRule.spokenTexts().size)
    }

    @Test
    fun pinyinText_readsTheWord() {
        setColumn { PinyinText(Shenme) }

        assertEquals(AnnotatedString("shénme"), composeRule.spokenTexts().single().single())
    }

    @Test
    fun hanziText_scales() {
        setColumn {
            HanziText("老师", Modifier.testTag("text"))
            HanziText("老师", Modifier.testTag("text 1.3"), hanziScale = 1.3f)
            CompositionLocalProvider(LocalHanziScale provides 1.3f) {
                HanziText("老师", Modifier.testTag("local"))
                ToneWord(Dongxi, Modifier.testTag("word"))
            }
        }

        composeRule.word("text").assertSize(width = 56f, height = 36f)
        composeRule.word("text 1.3").assertSize(width = 72.8f, height = 46.8f)
        composeRule.word("local").assertSize(width = 72.8f, height = 46.8f)
        composeRule.word("word").assertSize(height = 135.2f)
    }

    @Test
    fun hanziText_isChinese() {
        setColumn { HanziText("老师") }

        assertChinese("老师", composeRule.spokenTexts().single().single())
    }

    /** 你是老师吗？ */
    private fun areYouATeacher(maKnown: Boolean = true) = listOf(
        SentencePiece.Word(listOf(ToneSyllable("你", "nǐ", Tone.Third))),
        SentencePiece.Word(listOf(ToneSyllable("是", "shì", Tone.Fourth))),
        SentencePiece.Word(listOf(ToneSyllable("老", "lǎo", Tone.Third), ToneSyllable("师", "shī", Tone.First))),
        if (maKnown) {
            SentencePiece.Word(listOf(ToneSyllable("吗", "ma", Tone.Neutral)))
        } else {
            SentencePiece.Plain("吗")
        },
        SentencePiece.Plain("？"),
    )

    private fun assertChinese(expected: String, text: AnnotatedString) {
        assertEquals(expected, text.text)
        val span = text.spanStyles.single()
        assertEquals(LocaleList("zh-Hans"), span.item.localeList)
        assertEquals(0 to expected.length, span.start to span.end)
    }

    private fun setColumn(content: @Composable () -> Unit) {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    Unlimited { Column { content() } }
                }
            }
        }
    }

    /** The sentence at the largest text: font scale 200%, Chinese characters 1.3 times larger, on a 360 dp window. */
    private fun setNarrow(pieces: List<SentencePiece>) {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides Density(DENSITY, 2f)) {
                    Box(Modifier.width(328.dp).testTag("holder")) {
                        SentenceLine(pieces, Modifier.testTag("line"), hanziScale = 1.3f)
                    }
                }
            }
        }
    }

    private companion object {
        /** Px in a dp at xxhdpi. */
        const val DENSITY = 3f
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.AppColors
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.DarkAppColors
import com.vglstudio.tuthanh.core.designsystem.theme.LightAppColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneWordTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sizes_matchTheDesign() {
        setAllSizes(showPinyin = true)

        size(ToneWordSize.Display).assertSize(width = 288f, height = 236.7f)
        size(ToneWordSize.DisplayCompact).assertSize(width = 204f, height = 160f)
        size(ToneWordSize.Large).assertSize(width = 152f, height = 116f)
        size(ToneWordSize.Medium).assertSize(height = 56f)
        size(ToneWordSize.Small).assertSize(width = 68f, height = 44f)
    }

    @Test
    fun hiddenPinyin_needsNoRoomForPinyin() {
        setAllSizes(showPinyin = false)

        size(ToneWordSize.Display).assertSize(width = 288f, height = 144f)
        size(ToneWordSize.DisplayCompact).assertSize(width = 192f, height = 96f)
        size(ToneWordSize.Large).assertSize(width = 112f, height = 64f)
        size(ToneWordSize.Medium).assertSize(width = 56f, height = 36f)
        size(ToneWordSize.Small).assertSize(width = 40f, height = 28f)
    }

    @Test
    fun pinyinIsAboveItsOwnCharacter() {
        setAllSizes(showPinyin = true)

        ToneWordSize.entries.forEach { size ->
            val cells = Dongxi.map { syllable ->
                val pinyin = composeRule.part(size.name, syllable.pinyin).rect
                val hanzi = composeRule.part(size.name, syllable.hanzi).rect
                val name = "$size ${syllable.hanzi}"
                assertEquals("$name: center", hanzi.center.x / DENSITY, pinyin.center.x / DENSITY, 0.5f)
                assertTrue("$name: $pinyin should be above $hanzi", pinyin.bottom <= hanzi.top)
                minOf(pinyin.left, hanzi.left) to maxOf(pinyin.right, hanzi.right)
            }
            assertTrue("$size: $cells should not overlap", cells[0].second <= cells[1].first)
        }
    }

    @Test
    fun hiddenPinyin_leavesOnlyCharacters() {
        setColumn {
            ToneWord(Dongxi, Modifier.testTag("shown"), size = ToneWordSize.Display)
            ToneWord(Dongxi, Modifier.testTag("hidden"), size = ToneWordSize.Display, showPinyin = false)
        }

        composeRule.word("shown").assertSize(width = 288f, height = 236.7f)
        composeRule.word("hidden").assertSize(width = 288f, height = 144f)
        assertEquals(listOf("dōng", "东", "xi", "西"), composeRule.drawnTexts("shown").map { it.string })
        assertEquals(listOf("东", "西"), composeRule.drawnTexts("hidden").map { it.string })
        val window = composeRule.drawWindow()
        assertTrue(window.shows(LightAppColors.tone1Line, composeRule.word("shown").rect))
        assertFalse(window.shows(LightAppColors.tone1Line, composeRule.word("hidden").rect))
    }

    @Test
    fun pinyin_usesTheToneColor() {
        val onBackground = mutableMapOf<String, Color>()
        composeRule.setContent {
            Column {
                listOf("light", "dark").forEach { theme ->
                    AppTheme(darkTheme = theme == "dark") {
                        onBackground[theme] = MaterialTheme.colorScheme.onBackground
                        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
                            ToneWord(Dongxi, Modifier.testTag(theme), size = ToneWordSize.Display)
                        }
                    }
                }
            }
        }

        val window = composeRule.drawWindow()
        listOf("light" to LightAppColors, "dark" to DarkAppColors).forEach { (theme, colors: AppColors) ->
            val dong = composeRule.part(theme, "dōng").rect
            val xi = composeRule.part(theme, "xi").rect
            assertTrue("$theme dōng", window.shows(colors.tone1, dong))
            assertFalse("$theme dōng in the color of xi", window.shows(colors.tone5, dong))
            assertTrue("$theme xi", window.shows(colors.tone5, xi))
            Dongxi.forEach {
                val rect = composeRule.part(theme, it.hanzi).rect
                assertTrue("$theme ${it.hanzi}", window.shows(onBackground.getValue(theme), rect))
            }
        }
    }

    @Test
    fun missingPinyin_keepsTheCharacterAligned() {
        setColumn {
            ToneWord(Dongxi, Modifier.testTag("known"))
            ToneWord(listOf(Dongxi[0], ToneSyllable("西", "", Tone.Neutral)), Modifier.testTag("no pinyin"))
            ToneWord(listOf(Dongxi[0], ToneSyllable("西", "xi", null)), Modifier.testTag("no tone"))
        }

        val window = composeRule.drawWindow()
        assertTrue(window.shows(LightAppColors.tone5Line, composeRule.word("known").rect))
        listOf("no pinyin", "no tone").forEach { tag ->
            assertEquals(tag, listOf("dōng", "东", "西"), composeRule.drawnTexts(tag).map { it.string })
            val word = composeRule.word(tag)
            word.assertSize(width = 152f, height = 116f)
            assertFalse("$tag: a line", window.shows(LightAppColors.tone5Line, word.rect))
            val bottom = composeRule.part(tag, "东").rect.bottom
            assertEquals("$tag: bottom", bottom, composeRule.part(tag, "西").rect.bottom, 0f)
        }
        assertEquals(listOf("东西, dōngxi", "东西", "东西"), composeRule.spokenTexts().map { it.single().text })
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_scale13_isNotCut() {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides Density(DENSITY, 2f)) {
                    Box(Modifier.width(328.dp).testTag("holder")) {
                        ToneWord(List(3) { Zhuang }, Modifier.testTag("word"), hanziScale = 1.3f)
                    }
                }
            }
        }

        val texts = composeRule.drawnTexts("word")
        assertEquals(listOf("zhuāng", "装", "zhuāng", "装", "zhuāng", "装"), texts.map { it.string })
        assertTextsAreWhole(texts, composeRule.word("holder").rect)
        val (first, second, third) = texts.map { it.rect }.chunked(2)
        assertEquals("the second syllable is on the first line", first[1].bottom, second[1].bottom, 0f)
        assertTrue("the third syllable is on the second line", third[0].top >= first[1].bottom)
        listOf(first, second, third).forEach { (pinyin, hanzi) ->
            assertEquals("center", hanzi.center.x / DENSITY, pinyin.center.x / DENSITY, 0.5f)
            assertTrue("$pinyin should be above $hanzi", pinyin.bottom <= hanzi.top)
        }
    }

    /** 装 and 东 would fit on the first line together, and so would 西 and 好. */
    @Test
    fun severalWords_breakBetweenWords() {
        setColumn {
            Box(Modifier.width(200.dp)) {
                ToneWord(listOf(Zhuang) + Dongxi + Nihao, Modifier.testTag("words"), wordLengths = listOf(1, 2, 2))
            }
        }

        val lines = composeRule.drawnTexts("words").filter { it.string in "装东西你好" }.groupBy { it.rect.bottom }
        assertEquals(listOf("装", "东西", "你好"), lines.values.map { line -> line.joinToString("") { it.string } })
    }

    @Test
    fun screenReader_readsOneChineseWord() {
        var showPinyin by mutableStateOf(true)
        setColumn { ToneWord(Dongxi, showPinyin = showPinyin) }

        listOf(true to "东西, dōngxi", false to "东西").forEach { (shown, expected) ->
            showPinyin = shown
            composeRule.waitForIdle()
            val spoken = composeRule.spokenTexts()
            assertEquals("nodes with text", 1, spoken.size)
            assertEquals("texts of the node", 1, spoken.single().size)
            val text = spoken.single().single()
            assertEquals(expected, text.text)
            val span = text.spanStyles.single()
            assertEquals(SpanStyle(localeList = LocaleList("zh-Hans")), span.item)
            assertEquals(0 to 2, span.start to span.end)
        }
    }

    @Test
    fun caller_canHideTheReading() {
        setColumn {
            Box(Modifier.clearAndSetSemantics { contentDescription = "x" }) { ToneWord(Dongxi) }
            ToneWord(Chuzuche)
        }

        composeRule.onNodeWithContentDescription("x").assertExists()
        composeRule.onNode(hasText("出租车", substring = true)).assertExists()
        composeRule.onAllNodes(hasText("东", substring = true)).assertCountEquals(0)
    }

    private fun setColumn(content: @Composable () -> Unit) {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    Unlimited { Column { content() } }
                }
            }
        }
    }

    private fun setAllSizes(showPinyin: Boolean) = setColumn {
        ToneWordSize.entries.forEach { size ->
            ToneWord(Dongxi, Modifier.testTag(size.name), size = size, showPinyin = showPinyin)
        }
    }

    private fun size(size: ToneWordSize) = composeRule.word(size.name)

    private companion object {
        /** Px in a dp at xxhdpi. */
        const val DENSITY = 3f
    }
}
```

**Khung cho commit test.** Ba file. `ChooseMeaning.kt` có nội dung rỗng; `AudioButton.kt` có tham số `large` và `ToneWord.kt` có tham số `wordLengths`, chưa dùng tới. Khung đã qua `ktlintCheck`.

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

enum class AudioButtonState {
    /** The sound file is still being loaded. The button takes no taps. */
    Loading,
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart. Set [failureInView] when `exercise_listen_failed` is shown next to the button.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
    failureInView: Boolean = false,
    large: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Loading -> null
        AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    Surface(
        onClick = onClick,
        modifier = modifier.size(Sizes.audio).audioSemantics(state, contentDescription, failureInView),
        enabled = state != AudioButtonState.Loading,
        shape = RoundedCornerShape(Radius.md),
        color = container,
        contentColor = content,
        border = if (state == AudioButtonState.Failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon == null) {
                // The state of the button already says it is loading, so the spinner itself stays silent.
                Box(modifier = Modifier.clearAndSetSemantics {}) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(Sizes.icon),
                        color = content,
                        strokeWidth = StrokeWidth.thin,
                    )
                }
            } else {
                Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
            }
        }
    }
}

/**
 * What a screen reader says for a button that plays [name], the same for every look such a button has. After a failed
 * load the name becomes "Try again, [name]". With [failureInView] the words on screen say what went wrong, so the button
 * does not say it a second time.
 */
@Composable
fun Modifier.audioSemantics(state: AudioButtonState, name: String, failureInView: Boolean = false): Modifier {
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenState = when (state) {
        AudioButtonState.Loading -> stringResource(R.string.exercise_listen_loading)
        AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> if (failureInView) null else stringResource(R.string.exercise_listen_failed)
    }
    return semantics {
        role = Role.Button
        contentDescription = if (state == AudioButtonState.Failed) "$retry, $name" else name
        if (spokenState != null) stateDescription = spokenState
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWord.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.AppTextStyles
import com.vglstudio.tuthanh.core.designsystem.theme.AppTypography
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.scaledHanzi

enum class ToneWordSize { Display, DisplayCompact, Large, Medium, Small }

/**
 * A word in one fixed size. Breaks between syllables when it is wider than its parent.
 *
 * Without [showPinyin] the pitch lines go too, because they also tell the reading. The same happens to one syllable
 * whose reading is not known.
 *
 * A screen reader gets the word as one text: the characters, in Chinese, then the pinyin while it shows. Find it in a
 * test with `hasText("东西", substring = true)`. Hiding pinyin does not hide the characters from a screen reader: a
 * question about the reading must wrap the word in a `Box` with its own `clearAndSetSemantics`.
 */
@Composable
fun ToneWord(
    syllables: List<ToneSyllable>,
    modifier: Modifier = Modifier,
    size: ToneWordSize = ToneWordSize.Large,
    showPinyin: Boolean = true,
    color: Color = MaterialTheme.colorScheme.onBackground,
    hanziScale: Float = LocalHanziScale.current,
    wordLengths: List<Int> = listOf(syllables.size),
) {
    val spoken = spokenHanzi(
        hanzi = syllables.joinToString("") { it.hanzi },
        reading = if (showPinyin) pinyinOf(syllables) else "",
    )
    SyllableFlow(
        groups = syllables.map { SyllableGroup(it) },
        metrics = size.metrics(hanziScale),
        showPinyin = showPinyin,
        color = color,
        modifier = modifier.clearAndSetSemantics { text = spoken },
    )
}

/** Styles and distances of a [ToneWordSize]. */
internal data class ToneWordMetrics(
    val hanzi: TextStyle,
    val pinyin: TextStyle,
    /** Height of the pitch line, null for a size without one. */
    val contour: Dp?,
    /** Between two syllables while pinyin shows. */
    val gap: Dp,
    /** Between two syllables while pinyin is hidden. */
    val bareGap: Dp = 0.dp,
    val minWidth: Dp = 0.dp,
)

internal fun ToneWordSize.metrics(hanziScale: Float): ToneWordMetrics {
    val styles = AppTextStyles
    val metrics = when (this) {
        ToneWordSize.Display -> ToneWordMetrics(
            hanzi = styles.hanziDisplay,
            pinyin = styles.pinyinLarge,
            contour = Sizes.contourDisplay,
            gap = Spacing.md,
            bareGap = Spacing.md,
        )

        ToneWordSize.DisplayCompact -> ToneWordMetrics(
            hanzi = styles.hanziDisplayCompact,
            pinyin = styles.pinyinMedium,
            contour = Sizes.contourDisplayCompact,
            gap = Spacing.md,
            bareGap = Spacing.md,
        )

        ToneWordSize.Large -> ToneWordMetrics(
            hanzi = styles.hanziLarge,
            pinyin = styles.pinyinMedium,
            contour = Sizes.contourLarge,
            gap = Spacing.sm,
            minWidth = Sizes.syllableLarge,
        )

        ToneWordSize.Medium -> ToneWordMetrics(
            hanzi = styles.hanziMedium,
            pinyin = styles.pinyinSmall,
            contour = null,
            gap = Spacing.xs,
        )

        ToneWordSize.Small -> ToneWordMetrics(
            hanzi = styles.hanziSmall,
            pinyin = AppTypography.labelSmall,
            contour = null,
            gap = Spacing.xs,
            minWidth = SmallSyllableWidth,
        )
    }
    return metrics.copy(hanzi = metrics.hanzi.scaledHanzi(hanziScale))
}

private val SmallSyllableWidth = 32.dp

/** These metrics without the room that only pinyin needs, when it is hidden: characters then stand as in plain text. */
internal fun ToneWordMetrics.spacedFor(showPinyin: Boolean): ToneWordMetrics =
    if (showPinyin) this else copy(gap = bareGap, minWidth = 0.dp)

/** One syllable with the punctuation that stays on its line: [before] opens, [after] closes. */
internal data class SyllableGroup(val syllable: ToneSyllable, val before: String = "", val after: String = "")

/** Syllables side by side, with their characters on one line. Breaks between two groups. */
@Composable
internal fun SyllableFlow(
    groups: List<SyllableGroup>,
    metrics: ToneWordMetrics,
    showPinyin: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val spaced = metrics.spacedFor(showPinyin)
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spaced.gap),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.Bottom,
    ) {
        groups.forEach { SyllableCell(it, spaced, showPinyin, color) }
    }
}

/** Punctuation stands beside the column of the syllable, so the pinyin stays above its own character. */
@Composable
private fun SyllableCell(group: SyllableGroup, metrics: ToneWordMetrics, showPinyin: Boolean, color: Color) {
    if (group.before.isEmpty() && group.after.isEmpty()) {
        SyllableColumn(group.syllable, metrics, showPinyin, color)
        return
    }
    // Not a Row, which would squeeze the last mark of a cell that is wider than the line.
    FlowRow(itemVerticalAlignment = Alignment.Bottom) {
        if (group.before.isNotEmpty()) CellText(group.before, metrics.hanzi, color)
        SyllableColumn(group.syllable, metrics, showPinyin, color)
        if (group.after.isNotEmpty()) CellText(group.after, metrics.hanzi, color)
    }
}

@Composable
private fun SyllableColumn(syllable: ToneSyllable, metrics: ToneWordMetrics, showPinyin: Boolean, color: Color) {
    Column(
        modifier = Modifier.widthIn(min = metrics.minWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val tone = syllable.knownTone
        if (showPinyin && tone != null) {
            metrics.contour?.let { ToneContour(tone = tone, height = it) }
            CellText(syllable.pinyin, metrics.pinyin, tone.textColor(onFocus = false))
        }
        CellText(syllable.hanzi, metrics.hanzi, color)
    }
}

@Composable
private fun CellText(text: String, style: TextStyle, color: Color) {
    Text(text = text, color = color, softWrap = false, maxLines = 1, style = style)
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ChooseMeaning.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import javax.inject.Inject

/** Choose what a word means, or the word for a meaning (spec lesson, KB-13). */
internal class ChooseMeaning @Inject constructor() : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) = Unit
}

/** [hanzi] cut into the [words] the question asks about, which know their reading, and what is between them. */
@Suppress("UNUSED_PARAMETER")
internal fun piecesOf(hanzi: String, words: List<Word>): List<SentencePiece> = emptyList()
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên bản sao ở `0f1227b`, đã có T-021.
- **Phải chạy lại:** mục 4 theo đúng thứ tự khi làm task. Nhánh chính đổi file "Sửa" nào sau `0f1227b` thì theo bước so file ở mục 3.1.
- **Chưa kiểm:** ảnh vẽ trên CI Linux; TalkBack và tiếng thật; R8 với dạng bài thật. Bản release qua được, nhưng `mapping.txt` không có lớp nào của `core.exercise`: chưa màn nào dùng module nên R8 bỏ hết. Bản release này không chứng minh gì về dạng bài.

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| `:core:designsystem:testDebugUnitTest :core:exercise:testDebugUnitTest` | Khung, trước khi có code | 471 test, 45 đỏ (8 và 37). Biên dịch qua |
| `:core:designsystem:ktlintCheck :core:exercise:ktlintCheck` | Khung, rồi code cuối | Qua |
| `testDebugUnitTest`, `verifyRoborazziDebug` của hai module | Code cuối | 268 và 203 test, 0 đỏ; ảnh khớp |
| `scripts/check.sh` | Code cuối, đã commit trong bản sao | Qua: cả repo 3266 test, 0 lỗi, 171 ảnh |
| `:app:assembleStagingRelease` | Code cuối | Qua; xem "Chưa kiểm" |
| `DesignCompare.java`, như mục 4 | Ảnh của code cuối | Sáu cặp ảnh, 4,6 tới 6,8%, bảng ở dưới |
| 55 đột biến của mục 4 | Code cuối | Cả 55 có test đỏ, không lỗi biên dịch |

**Hilt.** `:app` phụ thuộc tạm `:core:exercise`, một `@EntryPoint` lấy `ExerciseTypeRegistry`, `:app:hiltJavaCompileStagingDebug` xanh; code sinh ra có `ImmutableSet.<ExerciseType<?>>of(new ChooseMeaning())`. Nhánh chính chưa màn nào lấy `ExerciseTypeRegistry`, nên đây là lần duy nhất đồ thị Hilt thật được dựng với dạng bài. Đã gỡ.

**So với thiết kế.** Lệnh so ảnh ở trên, chạy thật trên ảnh của code cuối. Cả sáu ảnh ghép đã được mở xem: bốn ảnh do người viết plan xem; hai ảnh `LessonScreen_correct_light` và `LessonScreen_wrong-final_dark` do phiên chính xem ngày 2027-01-02. Lượt chạy lại trên `0f1227b` không đổi byte nào của các ảnh chuẩn, nên kết quả xem vẫn đúng. Ảnh nào đổi sau lượt này thì so và xem lại. Cột giữa là tỉ lệ điểm ảnh khác mà chương trình in ra:

| Ảnh | Điểm ảnh khác | Khác ở đâu |
| --- | --- | --- |
| `LessonScreen_choose-meaning_light` | 6,8% | Từ, loa và lựa chọn dời lên (đệm đáy); chữ Hán gần pinyin |
| `LessonScreen_correct_light` | 5,1% | Chữ Hán gần pinyin; nút cờ; màu thanh trong lời giải thích; bảng thấp hơn khoảng 2 dp |
| `LessonScreen_correct_dark` | 5,5% | Như ảnh sáng |
| `LessonScreen_wrong-first_light` | 4,6% | Chữ Hán gần pinyin; nút cờ |
| `LessonScreen_wrong-final_light` | 6,0% | Như `correct` |
| `LessonScreen_wrong-final_dark` | 6,3% | Như `correct` |

Cả sáu ảnh còn khác ở giờ, pin và vạch điều hướng của hệ thống, mà ảnh chụp không vẽ, và ở viền chữ. Lệch một, hai điểm ảnh cũng bị tính, nên tỉ lệ cao hơn cái mắt thấy. Đo riêng từng phần, cho phép dời dọc: loa 0,0%; lựa chọn 0,7 tới 0,9%.

**Lỗi tìm ra khi chạy thử, đã sửa trong code và test của plan:**

- Câu dài ngắt giữa 东 và 西. Nguyên nhân ở `SyllableFlow`, nên sửa ở `:core:designsystem`, có test đỏ trước.
- "nghiêng" bị ngắt trước chữ "g" cạnh nhãn "Your answer" ở chữ 200%, nên `AnswerOption` đưa nhãn xuống dưới.
- `出租车` bị tách thành hai dòng cạnh nhãn "Your answer" ở chữ 200%: chữ Hán trả lời bề rộng nhỏ nhất là một chữ. Sửa ở `HanziText` và `SyllableFlow`, có test đỏ trước.
- Test ngắt từ đầu tiên dùng hai từ hai âm tiết, một dòng vừa đúng hai âm tiết nên ngắt ở đâu cũng trùng ranh giới từ. Đổi sang 装窗户 (đột biến m36, m38).
- Lint từ chối `BoxWithConstraints` không dùng scope trong test giới hạn của `AnswerOption` (`UnusedBoxWithConstraintsScope`): `scripts/check.sh` đỏ, đổi sang `LazyRow`, cũng dựng trên `SubcomposeLayout`.
- Tiêu đề gọi cả câu là "Từ này". Test `title_tellsAWordFromASentence` đỏ trước khi sửa.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Hai module core; `SentenceLine` và `AnswerOption` đổi hành vi cho mọi nơi gọi |
| B. Độ rõ của yêu cầu | 1 | Spec và hợp đồng dữ liệu rõ; ba trạng thái không có ảnh thiết kế, AI tự quyết |
| C. Khả năng kiểm chứng tự động | 2 | Mọi tiêu chí có test, nhưng trình đọc thật và R8 phải chờ T-017 |
| D. Ảnh hưởng chéo | 2 | T-013, T-022 dùng `centeredPart`, `AnswerOption` và cách ngắt dòng mới |
| E. Độ mới của kỹ thuật | 1 | Dùng lại mẫu của T-012, T-021; phần bố cục riêng đã chạy thử |
| **Tổng** | 9 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `AnswerOption.kt`, `AudioButton.kt`, `HanziText.kt`, `SentenceLine.kt`, `ToneWord.kt`, `ToneWordHeadline.kt` của `:core:designsystem`; `ExerciseType.kt`, `QuestionFrame.kt`, `QuestionAudio.kt` và bốn file test dùng chung của `:core:exercise`.
- **T-021** đã merge (`66f9d6a`), T-014 dùng code của nó.
- **T-013, T-022** không chạy cùng đợt song song với task này: cả ba dựng trên cùng khung và cùng các file test dùng chung.
- Đề xuất thứ tự chạy: T-014, rồi T-013, T-022. T-014 đi trước vì nó thêm `centeredPart` và cách ngắt dòng mà hai ticket kia dùng lại.

**Cho ticket sau:**

- T-013, T-022: nội dung đặt trong `AnswerOption` không được chứa `SubcomposeLayout`, tức không dùng `ToneWordHeadline`, `BoxWithConstraints`, `LazyRow`, `LazyColumn` ở trong lựa chọn. Chữ Hán trong lựa chọn dùng `HanziText`, `ToneWord` hay `SentenceLine`: ba thành phần này giữ từ nguyên một dòng khi có nhãn kết quả; `Text` thường thì không. Đặt sai thì app dừng ngay khi vẽ, ở mọi trạng thái của lựa chọn.
- T-013, T-022: muốn một phần đứng giữa chỗ trống và lựa chọn sát đáy thì ghi đè `centeredPart` bằng số thứ tự của phần đó, đếm từ 0. Số đếm theo các phần đặt trực tiếp trong `Content`, nên `Content` không bọc chúng trong một `Column`.
- T-013, T-022: câu chữ Hán truyền các mảnh qua `piecesOf(hanzi, words)` rồi vẽ bằng `SentenceLine`: câu tự ngắt giữa từ. `tokens` của hợp đồng đã có ranh giới từ thì dựng `SentencePiece` thẳng từ `tokens`, không ghép thành chuỗi rồi cắt lại.
- T-013, T-022: lựa chọn là cả câu chữ Hán thì dùng `SentenceLine`, nó chỉ giữ từng từ; `HanziText` coi cả chuỗi là một từ.
- T-013, T-022: gọi thẳng `ToneWord` hay `ToneWordHeadline` cho nhiều từ thì truyền `wordLengths`; bỏ quên thì cả chuỗi tính là một từ, và ngắt giữa từ khi hết chỗ.
- T-013, T-022: ảnh của màn dùng `ChoiceFrame` làm mẫu: truyền `types` thật vào `StillFrame`. Test có tiếng thì ghi đè `types` của `SoundTestBase`.
- T-017: **kiểm lại R8.** Khi màn bài học dùng `ExerciseTypeRegistry`, chạy `:app:assembleStagingRelease`, tìm `core.exercise.question.ChooseMeaning` trong `app/build/outputs/mapping/stagingRelease/mapping.txt`, rồi mở bản release trên máy và làm một câu chọn nghĩa. Bản release ở task này không kiểm được gì, vì R8 bỏ hết module.
- T-017: kiểm trên máy thật với TalkBack: thứ tự đọc ở kiểu `listen`; con trỏ đọc về đâu khi từ thay chỗ loa lớn lúc câu xong; mở kiểu `listen` mà trình đọc không đọc chữ Hán.
- T-013, T-022, T-017: script so ảnh với thiết kế không thấy ảnh của `:core:exercise`; dùng lệnh `DesignCompare.java` ở mục 4. Muốn script nhận thư mục của module core, và quy tắc 4 của `scripts/plan-check.py` theo cùng, thì đề xuất về dự án mẫu (`docs/ops/from-app.md`).
- T-015, người soạn nội dung: `wordIds` của câu chọn nghĩa phải có mọi từ trong `prompt.hanzi`. Thiếu từ thì từ đó không có pinyin, câu có thể ngắt giữa từ đó; không từ nào khớp thì tiêu đề gọi cả câu là "từ".
- T-015, người soạn nội dung: ở câu kiểu `listen`, `whyWrong` của mọi lựa chọn không được chứa `prompt.hanzi` (hay pinyin của nó). Lời giải thích hiện ngay sau lần sai đầu, khi câu chưa xong, nên chữ Hán sẽ lộ trước lần thử thứ hai. Code không che phần này. `explanation` chỉ hiện khi câu đã xong nên không bị giới hạn.

## 7. Điều kiện dừng riêng

- Nhánh chính đã đổi một file "Sửa" của mục 3.2, và không ghép được mà giữ nguyên cả hai phần, nhất là `NoticeHeight` và `LessonSounds.silence()` của T-021: dừng.
- Một ảnh ngoài mục 3.2 đổi mà không phải do nhiễu vẽ, nhất là tám ảnh của khung và các trang mẫu của `:core:designsystem`: dừng.
- Ở kiểu `listen`, chữ Hán chỉ giấu được bằng cách nới câu kiểm của `listen_keepsTheWordBackUntilTheQuestionIsOver`: dừng.

## 8. Câu hỏi cho người duyệt

1. Tiêu đề đếm từ trong `prompt.hanzi`, không đếm `wordIds`. Duyệt không? Đề xuất: đồng ý. `wordIds` có thể chứa từ không nằm trong đề, và câu một từ khi đó bị gọi là câu. Đề mà không từ nào khớp `wordIds` thì giữ "Từ này".
2. Nhãn kết quả xuống dưới chữ khi để cạnh nhau làm vỡ một từ. Thiết kế không vẽ trường hợp này. Đề xuất: đồng ý. Với từ thì chỉ gặp ở chữ rất lớn; một chuỗi từ 7 chữ Hán đặt trong `HanziText` thì gặp cả ở cỡ chữ thường (đo ở lựa chọn rộng 328 dp, nhãn "Your answer"), bố cục vẫn đúng và không cắt chữ.
3. Kiểu `text` chỉ có loa khi câu đã xong, và loa lỗi trước đó không được báo. Đề xuất: đồng ý, theo hợp đồng dữ liệu, mục 3.
4. Kiểu `listen` lấy số đo của loa lớn ở `LessonScreen_tone-contrast_light.md`, vì không có ảnh riêng. Đề xuất: đồng ý.
5. Hai chỗ khác thiết kế để nguyên, hai phần chưa có để lát sau, như mục 3.1 ghi. Đề xuất: đồng ý.
6. Đã đóng: T-021 đã merge (`66f9d6a`), mọi kết quả ở mục 4.1 là của lần chạy trên `0f1227b`. Không cần trả lời.
7. **`scripts/plan-check.py` không kiểm phần ảnh thiết kế của plan này.** Quy tắc 4 của nó chỉ chạy khi plan nhắc tên script shell so ảnh, và khi chạy thì chỉ nhận ảnh chuẩn ở `feature/lesson/src/test/screenshots/`. Sáu ảnh của T-014 nằm ở `core/exercise/src/test/screenshots/`, nên quy tắc sẽ báo thiếu cả sáu dù ảnh có thật. Plan không nhắc tên script đó, nên "plan-check qua" không nói gì về sáu ảnh này. Chúng được kiểm bằng: sáu screenshot test cùng tên trong `:core:exercise` (`verifyRoborazziDebug`, chạy trong `check.sh` và CI); lệnh `DesignCompare.java` ở mục 4, tỉ lệ ở mục 4.1; và người duyệt mở sáu cặp ảnh. Đồng ý cách kiểm này không? Đề xuất: đồng ý.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập hai lượt cho plan và một lượt cho cả danh sách, ghi ở `docs/runs/RUN-20270102-05.md`, mục 1. Các câu ở mục 8: theo đề xuất.

## 10. Nhật ký thực hiện

### RUN-20270102-05, phiên bản plan 1

- **Kết quả:** đã merge (b478376)
- **Nhánh, PR:** `claude/T-014-chon-nghia`, PR #32
- **Đã làm:** câu chọn nghĩa với ba kiểu đề, `ListenPrompt`, và các sửa ở `:core:designsystem` (ngắt dòng giữa từ, nhãn kết quả không làm vỡ từ, loa lớn). 39 file, đúng mục 3.2; các file chữ trùng từng byte khối code của plan
- **Test viết trước:** a54ce6b, 471 test ở hai module, 45 đỏ đúng lý do (8 ở `:core:designsystem`, 37 ở `:core:exercise`). Code kèm 13 ảnh ở 0536b11, không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 5 ghi chú: (1) khung ngang chưa thấy lựa chọn nào khi mới mở câu, ghi vào T-017; (2) tên loa không nói là của từ nào khi chỉ một trong hai từ có tiếng, ghi vào T-017; (3) `whyWrong` của câu chỉ nghe chứa chữ Hán của đề thì lộ đề, người soạn nội dung giữ như mục 6; (4) nhật ký còn trống, đã ghi ở đây; (5) chưa có bằng chứng về ảnh vẽ trên CI Linux, TalkBack và R8: ảnh nay đã khớp trên CI, hai phần kia làm ở T-020, khi `:app` gọi màn bài học
- **Kết quả CI:** xanh ngay lần đầu, ảnh vẽ trên macOS khớp với Linux; trên máy `scripts/check.sh` qua, 3266 test, 171 ảnh, `:app:assembleStagingRelease` qua nhưng R8 bỏ hết `:core:exercise` nên chưa chứng minh gì về dạng bài; 20/20 đột biến mà mục 4 ghi chạy lại đều đỏ đúng test
- **So với thiết kế** (`DesignCompare.java`, điểm ảnh khác): `choose-meaning_light` 6,8%; `correct_light` 5,1%; `correct_dark` 5,5%; `wrong-first_light` 4,6%; `wrong-final_light` 6,0%; `wrong-final_dark` 6,3%. Chỉ khác ở các chỗ đã ghi ở mục 3.1
- **Lệch so với plan:** chỉ cách làm: chép file từ bản nháp rồi so với plan
- **Việc còn lại:** hai ý đã ghi vào ticket T-017 ở nhánh `claude/batch-20270102-06`: khung ngang chưa thấy lựa chọn nào khi mới mở câu, và tên loa khi chỉ một trong hai từ có tiếng. Người soạn nội dung: `whyWrong` của câu chỉ nghe không chứa chữ Hán của đề
- **Cần người xem:** 12 ảnh mới và `LessonScreen_correct-two-words_light` ở `core/exercise/src/test/screenshots/`; TalkBack và tiếng thật khi có màn (T-017, T-020)
