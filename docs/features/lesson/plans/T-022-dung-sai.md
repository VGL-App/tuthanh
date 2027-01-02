---
ticket: T-022
title: Đúng sai
status: approved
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

# PLAN T-022: ĐÚNG SAI

## 1. Tóm tắt

Thêm dạng bài `TrueFalse` vào `:core:exercise`: đoạn hội thoại nghe được ở hai tốc độ, câu cần xét, hai lựa chọn "Đúng" và "Sai" cạnh nhau. Kèm ba thành phần `DialogueTurn`, `AudioRow`, `Waveform`, và sửa đổi nhỏ ở `AnswerOption` và khung câu hỏi: hai lựa chọn cạnh nhau cao bằng nhau, và trả lời đúng thì không chỗ nào dùng chữ "Đúng" để nói kết quả, vì "Đúng" là tên một lựa chọn. Toàn bộ code, test và khung nằm trong plan, đã chạy thử (mục 4.1). Kiểm bằng 67 test mới, trong đó có 11 ảnh chuẩn mới.

**Nền: nhánh chính ở `b478376`,** là commit merge của T-014 (PR #32). Plan được thử trên chính commit đó:

- Plan dùng `centeredPart`, `ListenPrompt`, tham số `types` và `pinyinShown` của các file test, và cách ngắt dòng giữa hai từ của `SentenceLine`. Cả bốn đều do T-014 thêm.
- Plan sửa tiếp năm file mà T-014 sửa: `AnswerOption.kt`, `AnswerOptionTest.kt`, `ExerciseType.kt`, `QuestionAudio.kt`, `FrameFixture.kt`. Khối code của năm file này đã gồm phần của T-014.

## 2. Hiểu yêu cầu

Ticket xử lý các kịch bản sau trong `features/lesson/spec.md`:

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-18 | Câu có đoạn hội thoại thì thấy đoạn đó, nghe được ở tốc độ thường hoặc chậm, và một câu cần xét bên dưới | Tiếng của đoạn có chữ không tự phát, chờ người học chạm. Thiếu file tiếng thì vẫn đọc và trả lời được |
| KB-18 | Chọn "Đúng" hay "Sai" thì phải bấm "Kiểm tra" mới tính là trả lời | Khung T-012 đã làm; task này kiểm bằng dạng thật |
| KB-18, KB-4 | Sai thì thấy đáp án và giải thích ngay, không có làm lại | `LessonRun` coi sai lần đầu của câu hai lựa chọn là sai lần cuối. Bảng ghi đáp án là "Đúng" hay "Sai" |
| Ticket | Nghĩa của từng lượt thoại chỉ hiện khi câu đã xong | Trước đó nghĩa không có trong cây giao diện, nên trình đọc màn hình cũng không gặp |
| Ticket | Câu không có đoạn hội thoại | `context` là `null`: chỉ có câu cần xét, đứng giữa chỗ trống |
| Ticket | Câu nghe tự phát một lần | `context` có tiếng mà `lines` rỗng: dùng `ListenPrompt` của T-014, khung tự phát một lần |
| KB-43 | 360 x 640, chữ 200%, xoay ngang, chế độ tối, trình đọc màn hình | Mỗi lượt thoại là một điểm dừng: tên người nói, câu, nghĩa. Hai lựa chọn là một nhóm chọn |

Ngoài phạm vi, theo ticket: chọn nghĩa (T-014), đóng vai hội thoại (lát 9).

Thiết kế tham chiếu: `features/lesson/design/README.md`, mục 2.1 (bốn tiêu đề của dạng này), 2.3 và 6; `features/lesson/design/context/`: `LessonScreen_true-false_light.md`; `components.md`, mục 4, phần `AudioRow`, `Waveform`, `DialogueTurn`. Ảnh trong `design/screens/`: `LessonScreen_true-false_light`. Các trạng thái khác (đã trả lời, chỉ nghe, đoạn không có người nói, câu cần xét tiếng Trung, chế độ tối) không có ảnh thiết kế.

ADR liên quan: ADR-0001, ADR-0008, ADR-0020, ADR-0029, ADR-0031, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write, kể cả các file ghi "Sửa" ở mục 3.2: khối code là toàn bộ nội dung mới của file.

**So nền trước khi ghi đè.** Với mỗi file "Sửa", chạy `git rev-parse --short=10 HEAD:<tệp>` và so với bảng này. Khớp thì ghi đè. Không khớp thì nhánh chính có bản khác: giữ phần của nhánh chính, chỉ đưa phần thay đổi của T-022 vào, rồi chạy lại mọi dòng đột biến của file đó (mục 4). Mã trong bảng lấy từ `b478376`.

| File "Sửa" | Mã nội dung ở `b478376` | T-014 |
| --- | --- | --- |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt` | `b75ed6a15d` | T-014 đã sửa |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt` | `d15496a072` | T-014 đã sửa |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanel.kt` | `e62d241041` | T-014 không chạm |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt` | `eb34ad344a` | T-014 đã sửa |
| `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt` | `8d3ee441cb` | T-014 không chạm |
| `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt` | `0ec90fb462` | T-014 đã sửa |
| `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt` | `7e73295fb0` | T-014 đã sửa |

**Dạng bài (`TrueFalse.kt`).**

- `TrueFalse` và module Hilt (`@Binds @IntoSet`) ở cùng file, theo lời dặn của plan T-012, mục 6. `ExerciseTypeRegistry` không phải sửa.
- `centeredPart = 1`: cả đoạn hội thoại cùng hàng nghe là một phần, đứng giữa chỗ trống; câu cần xét và hai lựa chọn sát đáy. Không có `context` thì phần số 1 là chính câu cần xét.
- Câu cần xét tiếng Việt vẽ bằng `titleLarge` qua `withChinese`, để chữ Hán trong câu được đọc bằng giọng tiếng Trung. Câu tiếng Trung vẽ bằng `SentenceLine` cỡ Medium, pinyin theo công tắc.
- Mảnh câu dựng thẳng từ `tokens` của dữ liệu. Từ có trong `words` và viết giống `token.text` thì có pinyin; không thì vẫn hiện chữ, không có pinyin, không đoán.

**Tiêu đề theo nội dung.** Chữ lấy nguyên từ `design/README.md`, mục 2.1. File `strings_true_false.xml`, bảy khóa: bốn tiêu đề, hai lựa chọn, và tiêu đề bảng phản hồi:

| Khóa | en | vi | Khi nào |
| --- | --- | --- | --- |
| `exercise_true_false_title` | Read the dialogue. Is the statement true or false? | Đọc hội thoại, câu dưới đúng hay sai? | Có ít nhất một lượt có người nói |
| `exercise_true_false_passage_title` | Read the text. Is the statement true or false? | Đọc đoạn này, câu dưới đúng hay sai? | Có lượt, không lượt nào có người nói |
| `exercise_true_false_listen_title` | Listen. Is the statement true or false? | Nghe rồi cho biết câu dưới đúng hay sai | `context` không có lượt nào |
| `exercise_true_false_statement_title` | Is this statement true or false? | Câu này đúng hay sai? | Không có `context` |
| `exercise_answer_true` | True | Đúng | Lựa chọn và đáp án |
| `exercise_answer_false` | False | Sai | Lựa chọn và đáp án |
| `exercise_true_false_correct` | Correct | Chính xác | Tiêu đề bảng phản hồi khi trả lời đúng |

**Người nói (`DialogueTurn.kt`).** Hai điều đã chọn, vì thiết kế và hợp đồng dữ liệu không nói:

- Tên người nói hiện đúng chữ của dữ liệu. Dữ liệu ghi "A" thì app hiện "A", không đổi thành "Người hỏi".
- Bên trái hay bên phải theo thứ tự người nói xuất hiện: người thứ nhất, thứ ba bên trái; người thứ hai, thứ tư bên phải. Một người nói hai lượt liền vẫn ở một bên.
- Tên trống hay không có thì coi là không có người nói: chỉ có bong bóng bên trái, không mặt, không tên.
- Mặt là biểu tượng `ic_person` cho mọi người. `design/README.md`, mục 3, cấm đóng hình `picture_*.svg` vào bản phát hành, và hợp đồng dữ liệu không có ảnh người nói.

**Hàng nghe (`AudioRow.kt`).**

- Loa thường, sóng âm, nút "Nghe chậm", cả hàng nằm trong một `SoundsWithNotice` theo plan T-021, mục 6. Một trong hai file hỏng thì có dòng "Chưa tải được tiếng".
- Nút chậm là `SoundIconButton` mới trong `QuestionAudio.kt`, dựng bằng `IconButton`, không bằng `AppIconButton` như plan T-021 gợi ý: `AppIconButton` tự đặt tên cho hình, mà `audioSemantics` cũng đặt tên, nên tên có thể bị đọc hai lần.
- Sóng âm là 24 vạch tĩnh của thiết kế, không có hiệu ứng chạy. Đang phát ở một trong hai tốc độ thì cả hàng vạch đổi màu, vì `AudioPlayer` không cho biết vị trí đang phát.
- `stateOf` trả `null` cho cả hai tiếng thì không vẽ hàng nào.

**Hai lựa chọn.** Cạnh nhau, mỗi bên một nửa, cao bằng nhau. Một lựa chọn cần rộng hơn nửa màn (chữ rất lớn, hay nhãn kết quả) thì cả hai xếp dọc, hết bề rộng. Thứ tự lấy từ `question.optionIds`.

- **Trả lời đúng (C1).** Các dạng khác ghi "Đúng" ở lựa chọn và ở tiêu đề bảng phản hồi. Ở dạng này "Đúng" là tên một lựa chọn: chọn đúng đáp án "Sai" thì màn hình đọc thành "Sai, Đúng". Vì vậy, chỉ ở dạng này, lựa chọn đúng dùng nhãn "Đáp án" (khóa có sẵn `exercise_answer_correct`) kèm dấu tích, và tiêu đề bảng là "Chính xác" (`exercise_true_false_correct`; `design/README.md`, mục 2.1 và bảng chỗ thiết kế khác spec). Khóa chung `exercise_feedback_correct` giữ nguyên.
- **Nhãn kết quả nằm dưới chữ (S1).** Ở 360 chữ thường, hay 411 chữ 115%, nhãn không đứng vừa cạnh chữ nên xuống dưới. Chữ của dạng này căn giữa nên nhãn cũng căn giữa. Hai lựa chọn vẫn cao bằng nhau; lựa chọn có nhãn vừa cạnh chữ thì chữ và nhãn đứng giữa theo chiều dọc.

**Sửa code có sẵn.**

| Thành phần | Đổi gì | Nơi đang dùng |
| --- | --- | --- |
| `AnswerOption` (`:core:designsystem`) | Trả lời đúng khi nơi chứa hỏi trước chiều cao và bề rộng (bốn hàm đo trước, intrinsic). Trước đây Compose tự suy ra và sai: báo 72 cho lựa chọn cao 56, vì không biết nhãn kết quả đứng được bên cạnh. Cách đo thật không đổi. Thêm hai tham số: `correctLabel` là chữ của nhãn ở trạng thái `Correct`, mặc định `exercise_feedback_correct`; `markAlignmentUnder` là chỗ đứng theo chiều ngang của nhãn khi nó nằm dưới chữ, mặc định `Alignment.Start`. Không truyền thì hình như cũ | `QuestionParts` (mọi dạng có lựa chọn), `AnswerCatalog`. Trước T-022 không nơi nào hỏi trước |
| `QuestionParts.kt` | Tách phần vẽ một lựa chọn thành `QuestionOption`, có hai tham số trên với cùng mặc định; `AnswerOptions` gọi lại nó, không truyền hai tham số đó | `ChooseMeaning`, dạng giả của test khung |
| `ExerciseType.kt` | Thêm `correctTitle`, tiêu đề bảng khi trả lời đúng, mặc định `exercise_feedback_correct`. Chỉ `TrueFalse` đặt khác | Mọi dạng bài |
| `FeedbackPanel.kt` | Lấy tiêu đề khi trả lời đúng từ `type.correctTitle` | `QuestionFrame` |
| `QuestionAudio.kt` | Thêm `SoundIconButton`; phần chọn hình theo trạng thái thành hàm `iconFor`, `SoundTextButton` gọi lại nó | `ListenPrompt`, `AudioRow` |

Giới hạn của T-014 còn nguyên: nội dung của `AnswerOption` không được chứa `SubcomposeLayout`.

**Khác thiết kế, để nguyên:**

| Chỗ khác | Nguyên nhân |
| --- | --- |
| Mặt người là biểu tượng, thiết kế là hình vẽ | Xem phần Người nói ở trên |
| Câu cần xét và hai lựa chọn cao hơn 8 dp, hội thoại cao hơn khoảng 4 tới 5 dp | Vùng cuộn của khung có đệm đáy 16, thiết kế 8 (T-012). T-014 có cùng chỗ lệch |
| Mỗi bong bóng cao hơn 0,67 dp | Compose không cho dòng `labelMedium` thấp hơn font |
| Lựa chọn bên phải hụt 1 điểm ảnh ở mép phải khung 411 | Bề rộng lẻ chia đôi |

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
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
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
 *
 * [correctLabel] is the word beside the tick in [AnswerState.Correct], for a question where "Đúng" is the name of an
 * answer. [markAlignmentUnder] is where the mark stands when it has no room beside [content] and goes under it: pass
 * the alignment of the content.
 */
@Composable
fun AnswerOption(
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = state.canBeChosen,
    @StringRes correctLabel: Int = R.string.exercise_feedback_correct,
    markAlignmentUnder: Alignment.Horizontal = Alignment.Start,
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
            mark = { state.mark(correctLabel)?.let { ResultMark(it) } },
            markAlignment = markAlignmentUnder,
        )
    }
}

/**
 * [mark] at the right of [content]. With large text a mark can leave so little room that a word of the content would
 * break in the middle; then it goes under the content, which gets the whole width, and stands at [markAlignment].
 */
@Composable
private fun BesideOrAbove(
    content: @Composable () -> Unit,
    mark: @Composable () -> Unit,
    markAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Layout(
        content = {
            Box { content() }
            Box { mark() }
        },
        modifier = modifier,
        measurePolicy = BesideOrAbovePolicy(markAlignment),
    )
}

/**
 * Says how high and how narrow it can be without being measured, so a parent can give two options beside each other the
 * same height. What Compose works out by itself is too high: it does not know that the mark can stand beside.
 */
private data class BesideOrAbovePolicy(private val markAlignment: Alignment.Horizontal) : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val (contentPart, markPart) = measurables
        val side = markPart.measure(constraints.copy(minWidth = 0, minHeight = 0))
        val widthBeside = widthBeside(constraints.maxWidth, side.width)
        val isBeside = contentPart.minIntrinsicWidth(Constraints.Infinity) <= widthBeside
        val width = if (isBeside) widthBeside else constraints.maxWidth
        val main = contentPart.measure(Constraints(minWidth = width, maxWidth = width))
        val height = maxOf(constraints.minHeight, heightOf(main.height, side.height, isBeside))
        return layout(constraints.maxWidth, height) {
            if (isBeside) {
                main.placeRelative(0, Alignment.CenterVertically.align(main.height, height))
                val sideLeft = constraints.maxWidth - side.width
                side.placeRelative(sideLeft, Alignment.CenterVertically.align(side.height, height))
            } else {
                main.placeRelative(0, 0)
                // Already turned around for a language written from right to left.
                val sideLeft = markAlignment.align(side.width, constraints.maxWidth, layoutDirection)
                side.place(sideLeft, topOfMarkUnder(main.height))
            }
        }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int {
        val (contentPart, markPart) = measurables
        return maxOf(
            contentPart.minIntrinsicWidth(Constraints.Infinity),
            markPart.maxIntrinsicWidth(Constraints.Infinity),
        )
    }

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int): Int {
        val (contentPart, markPart) = measurables
        val side = markPart.maxIntrinsicWidth(Constraints.Infinity)
        return contentPart.maxIntrinsicWidth(Constraints.Infinity) + widthOfSide(side)
    }

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int {
        val (contentPart, markPart) = measurables
        val side = markPart.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(width)
        val widthBeside = widthBeside(width, side)
        val isBeside = contentPart.minIntrinsicWidth(Constraints.Infinity) <= widthBeside
        val main = contentPart.minIntrinsicHeight(if (isBeside) widthBeside else width)
        return heightOf(main, markPart.minIntrinsicHeight(side), isBeside)
    }

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int): Int =
        minIntrinsicHeight(measurables, width)

    /** The mark with the space before it. Nothing without a mark. */
    private fun Density.widthOfSide(side: Int): Int = if (side > 0) side + Spacing.smd.roundToPx() else 0

    private fun Density.widthBeside(width: Int, side: Int): Int = (width - widthOfSide(side)).coerceAtLeast(0)

    private fun Density.topOfMarkUnder(main: Int): Int = main + Spacing.xs.roundToPx()

    private fun Density.heightOf(main: Int, side: Int, isBeside: Boolean): Int =
        if (isBeside) maxOf(main, side) else topOfMarkUnder(main) + side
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

private fun AnswerState.mark(@StringRes correctLabel: Int): Mark? = when (this) {
    AnswerState.Correct -> Mark(correctLabel, right = true)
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

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/AudioRow.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import kotlin.math.roundToInt

/** One recording to hear at normal speed or slowly, with the sound wave between the two buttons. */
@Composable
internal fun AudioRow(audio: QuestionAudio, file: AssetPath, modifier: Modifier = Modifier) {
    val sounds = listOf(Sound(file), Sound(file, slow = true))
    val states = sounds.mapNotNull { audio.stateOf(it) }
    if (states.isEmpty()) return
    SoundsWithNotice(audio, sounds, modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radius.md),
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier.padding(Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SoundButton(audio, sounds.first())
                // The player does not tell how far it is, so the whole wave has the color of a sound that plays.
                Waveform(
                    played = if (AudioButtonState.Playing in states) 1f else 0f,
                    modifier = Modifier.weight(1f).height(Sizes.waveform),
                )
                SoundIconButton(audio, sounds.last())
            }
        }
    }
}

/** A still picture of sound. The bars of the part that was [played], from 0 to 1, have another color. */
@Composable
internal fun Waveform(played: Float, modifier: Modifier = Modifier) {
    val playedColor = MaterialTheme.colorScheme.primary
    val restColor = MaterialTheme.colorScheme.outline
    Canvas(modifier) {
        val barWidth = Sizes.waveformBar.toPx()
        val step = (size.width - barWidth) / (WaveformBars.size - 1)
        val playedBars = (played * WaveformBars.size).roundToInt()
        WaveformBars.forEachIndexed { index, percent ->
            val barHeight = size.height * percent / 100
            drawRoundRect(
                color = if (index < playedBars) playedColor else restColor,
                // On whole pixels, so every bar is as sharp and as wide as the others.
                topLeft = Offset((index * step).roundToInt().toFloat(), (size.height - barHeight) / 2),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2),
            )
        }
    }
}

/** Height of each bar of the design, in percent. */
private val WaveformBars =
    listOf(30, 55, 80, 45, 95, 70, 40, 60, 100, 75, 50, 85, 35, 65, 90, 45, 70, 30, 55, 80, 40, 60, 35, 50)
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/DialogueTurn.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * What one person says in a dialogue: a face and a bubble, at the right side for a reply. Without a [speaker] nobody
 * says it, as in a text to read, and only the bubble shows. A screen reader reads the turn as one: the name, the
 * sentence, then the [meaning].
 */
@Composable
internal fun DialogueTurn(
    pieces: List<SentencePiece>,
    speaker: String?,
    isReply: Boolean,
    meaning: String?,
    showPinyin: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm, if (isReply) Alignment.End else Alignment.Start),
        verticalAlignment = Alignment.Bottom,
    ) {
        if (speaker != null && !isReply) Face()
        Bubble(pieces, speaker, isReply, meaning, showPinyin, Modifier.weight(1f, fill = false))
        if (speaker != null && isReply) Face()
    }
}

@Composable
private fun Bubble(
    pieces: List<SentencePiece>,
    speaker: String?,
    isReply: Boolean,
    meaning: String?,
    showPinyin: Boolean,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val quietColor = if (isReply) scheme.onPrimaryContainer else scheme.onSurfaceVariant
    Column(
        modifier = modifier
            .background(if (isReply) scheme.primaryContainer else scheme.surface, RoundedCornerShape(Radius.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        if (speaker != null) {
            Text(
                text = withChinese(speaker, inlineSize = true),
                color = quietColor,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        SentenceLine(pieces = pieces, size = ToneWordSize.Small, showPinyin = showPinyin)
        if (meaning != null) {
            Text(
                text = withChinese(meaning, inlineSize = true),
                color = quietColor,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** The same for everyone: a lesson has no pictures of its speakers, and the name is in the bubble. */
@Composable
private fun Face() {
    Box(
        modifier = Modifier
            .size(Sizes.touch)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(DesignR.drawable.ic_person),
            contentDescription = null,
            modifier = Modifier.size(Sizes.iconLg),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.designsystem.R as DesignR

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

    /** What the panel opens with after a right answer. Not "Đúng" for a type where that is the name of an answer. */
    @get:StringRes
    val correctTitle: Int get() = DesignR.string.exercise_feedback_correct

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

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanel.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.StringRes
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
        AnswerFeedback.WRONG_FINAL -> exercise.explanation?.takeIf { it.isNotBlank() } ?: whyWrong
    }?.takeIf { it.isNotBlank() }
    val readings = if (question.isOver) {
        exercise.wordIds.distinct().mapNotNull { question.words[it]?.withReading() }
    } else {
        emptyList()
    }
    BottomSheetPanel(
        title = withChinese(feedbackTitle(feedback, type.correctTitle, type.rightAnswer(exercise))),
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
private fun feedbackTitle(feedback: AnswerFeedback, @StringRes correctTitle: Int, rightAnswer: String?): String = when {
    feedback == AnswerFeedback.CORRECT -> stringResource(correctTitle)
    feedback == AnswerFeedback.WRONG_FIRST -> stringResource(R.string.exercise_feedback_wrong_first)
    rightAnswer == null -> stringResource(DesignR.string.exercise_answer_wrong_description)
    else -> stringResource(R.string.exercise_feedback_wrong_final, rightAnswer)
}

private fun Word.withReading(): Pair<Word, SinoVietnamese>? = sinoVietnamese?.let { this to it }
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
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
    AppButton(
        text = sound.defaultName,
        onClick = { audio.onTap(sound) },
        style = style,
        modifier = modifier.audioSemantics(state, sound.defaultName, failureInView = true),
        enabled = state != AudioButtonState.Loading,
        icon = painterResource(sound.iconFor(state)),
    )
}

/** [SoundButton] as an icon without a ground of its own, for a row that has one. */
@Composable
internal fun SoundIconButton(audio: QuestionAudio, sound: Sound, modifier: Modifier = Modifier) {
    val state = audio.stateOf(sound) ?: return
    IconButton(
        onClick = { audio.onTap(sound) },
        modifier = modifier.size(Sizes.touch).audioSemantics(state, sound.defaultName, failureInView = true),
        enabled = state != AudioButtonState.Loading,
    ) {
        Icon(
            painter = painterResource(sound.iconFor(state)),
            contentDescription = null,
            modifier = Modifier.size(Sizes.icon),
        )
    }
}

/** What a tap does now. While loading that is what it will do, and the button is pale. */
@DrawableRes
private fun Sound.iconFor(state: AudioButtonState): Int = when (state) {
    AudioButtonState.Loading, AudioButtonState.Idle ->
        if (slow) DesignR.drawable.ic_speed else DesignR.drawable.ic_volume_up
    AudioButtonState.Playing -> DesignR.drawable.ic_stop_fill
    AudioButtonState.Failed -> DesignR.drawable.ic_replay
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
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
                QuestionOption(question, optionId) { option(optionId) }
            }
        }
    }
}

/**
 * One of the options of [question], for a type that does not put them under each other as [AnswerOptions] does.
 * [correctLabel] and [markAlignmentUnder] are those of [AnswerOption].
 */
@Composable
internal fun QuestionOption(
    question: Question<*>,
    optionId: String,
    @StringRes correctLabel: Int = DesignR.string.exercise_feedback_correct,
    markAlignmentUnder: Alignment.Horizontal = Alignment.Start,
    content: @Composable () -> Unit,
) {
    AnswerOption(
        state = question.stateOf(optionId),
        onClick = { question.onChoose(listOf(optionId)) },
        enabled = question.feedback == null,
        correctLabel = correctLabel,
        markAlignmentUnder = markAlignmentUnder,
        content = content,
    )
}

internal val Word.toneSyllables: List<ToneSyllable>
    get() = syllables.map { ToneSyllable(hanzi = it.hanzi, pinyin = it.pinyin, tone = Tone.of(it.tone)) }
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalse.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject

/** Is a statement true, often about a short dialogue above it (spec lesson, KB-18). */
internal class TrueFalse @Inject constructor() : ExerciseType<TrueFalseExercise> {
    override val type = ExerciseTypes.TRUE_FALSE

    /** What the statement is about, or the statement itself when it is about nothing. */
    override val centeredPart = 1

    override val correctTitle = R.string.exercise_true_false_correct

    @Composable
    override fun Content(question: Question<TrueFalseExercise>) {
        val context = question.exercise.context
        QuestionTitle(stringResource(context.title))
        if (context != null) Context(question, context)
        when (val statement = question.exercise.statement) {
            is Statement.Vietnamese -> Text(
                text = withChinese(statement.text),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge,
            )

            is Statement.Chinese -> SentenceLine(
                pieces = question.piecesOf(statement.tokens),
                size = ToneWordSize.Medium,
                showPinyin = question.showPinyin,
            )
        }
        BothAnswers(question)
    }

    @Composable
    override fun rightAnswer(exercise: TrueFalseExercise): String = stringResource(nameOf(exercise.answer))
}

@Module
@InstallIn(SingletonComponent::class)
internal interface TrueFalseModule {
    @Binds
    @IntoSet
    fun trueFalse(type: TrueFalse): ExerciseType<*>
}

@get:StringRes
private val TrueFalseContext?.title: Int
    get() = when {
        this == null -> R.string.exercise_true_false_statement_title
        lines.isEmpty() -> R.string.exercise_true_false_listen_title
        lines.all { it.speakerName == null } -> R.string.exercise_true_false_passage_title
        else -> R.string.exercise_true_false_title
    }

@StringRes
private fun nameOf(answer: Boolean): Int = if (answer) R.string.exercise_answer_true else R.string.exercise_answer_false

/** A lesson may leave the name out or empty. */
private val DialogueLine.speakerName: String?
    get() = speaker?.takeIf { it.isNotBlank() }

/** The dialogue with its recording, as one part of the question. Without lines it is only heard. */
@Composable
private fun Context(question: Question<*>, context: TrueFalseContext) {
    val file = context.audio
    if (context.lines.isEmpty()) {
        if (file != null) ListenPrompt(question.audio, file)
        return
    }
    val speakers = context.lines.mapNotNull { it.speakerName }.distinct()
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.smd)) {
            context.lines.forEach { line ->
                DialogueTurn(
                    pieces = question.piecesOf(line.tokens),
                    speaker = line.speakerName,
                    // Everyone keeps one side: the first speaker the left one, the next one the right one.
                    isReply = speakers.indexOf(line.speakerName) % 2 == 1,
                    // Before that the meaning would give the answer away.
                    meaning = line.meaning?.takeIf { question.isOver && it.isNotBlank() },
                    showPinyin = question.showPinyin,
                )
            }
        }
        if (file != null) AudioRow(question.audio, file)
    }
}

/** The word of a token has its reading, unless the lesson does not have it or writes it in another way. */
private fun Question<*>.piecesOf(tokens: List<SentenceToken>): List<SentencePiece> = tokens.map { token ->
    words[token.wordId]?.takeIf { it.hanzi == token.text }?.let { SentencePiece.Word(it.toneSyllables) }
        ?: SentencePiece.Plain(token.text)
}

/**
 * The two answers side by side and equally high, or under each other when one of them is wider than half of the screen
 * because of large text or its mark.
 */
@Composable
private fun BothAnswers(question: Question<*>) {
    Layout(
        content = {
            question.optionIds.forEach { optionId ->
                key(optionId) {
                    QuestionOption(
                        question = question,
                        optionId = optionId,
                        // "Đúng" is the name of an answer here: "Sai Đúng" would say the opposite of what is right.
                        correctLabel = DesignR.string.exercise_answer_correct,
                        // The names are centered too.
                        markAlignmentUnder = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(nameOf(optionId.toBoolean())),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        },
        modifier = Modifier.selectableGroup(),
    ) { options, constraints ->
        val gap = Spacing.sm.roundToPx()
        val half = (constraints.maxWidth - gap) / 2
        val areBeside = options.all { it.minIntrinsicWidth(Constraints.Infinity) <= half }
        val width = if (areBeside) half else constraints.maxWidth
        val minHeight = if (areBeside) options.maxOf { it.maxIntrinsicHeight(half) } else 0
        val placeables = options.map {
            it.measure(Constraints(minWidth = width, maxWidth = width, minHeight = minHeight))
        }
        val height = if (areBeside) {
            placeables.maxOf { it.height }
        } else {
            placeables.sumOf { it.height } + gap * (placeables.size - 1)
        }
        layout(constraints.maxWidth, height) {
            var x = 0
            var y = 0
            placeables.forEach {
                it.placeRelative(x, y)
                if (areBeside) x += half + gap else y += it.height + gap
            }
        }
    }
}
```

`core/exercise/src/main/res/values-vi/strings_true_false.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_true_false_title">Đọc hội thoại, câu dưới đúng hay sai?</string>
    <string name="exercise_true_false_passage_title">Đọc đoạn này, câu dưới đúng hay sai?</string>
    <string name="exercise_true_false_listen_title">Nghe rồi cho biết câu dưới đúng hay sai</string>
    <string name="exercise_true_false_statement_title">Câu này đúng hay sai?</string>
    <string name="exercise_answer_true">Đúng</string>
    <string name="exercise_answer_false">Sai</string>
    <string name="exercise_true_false_correct">Chính xác</string>
</resources>
```

`core/exercise/src/main/res/values/strings_true_false.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_true_false_title">Read the dialogue. Is the statement true or false?</string>
    <string name="exercise_true_false_passage_title">Read the text. Is the statement true or false?</string>
    <string name="exercise_true_false_listen_title">Listen. Is the statement true or false?</string>
    <string name="exercise_true_false_statement_title">Is this statement true or false?</string>
    <string name="exercise_answer_true">True</string>
    <string name="exercise_answer_false">False</string>
    <string name="exercise_true_false_correct">Correct</string>
</resources>
```

**Trả lại khi có lỗi.** Chưa màn nào dùng dạng này: revert commit squash là đủ. `AnswerOption` trở lại bản của T-014, không mất gì của T-014.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt` | Bốn hàm đo trước của `BesideOrAbove`; tham số `correctLabel`, `markAlignmentUnder`, mặc định giữ hình cũ |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/AudioRow.kt` | `AudioRow`, `Waveform` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/DialogueTurn.kt` | Một lượt thoại: mặt, bong bóng, nghĩa |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/ExerciseType.kt` | `correctTitle`, mặc định "Đúng" |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanel.kt` | Lấy tiêu đề khi đúng từ dạng bài |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt` | `SoundIconButton`, hàm `iconFor` dùng chung |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionParts.kt` | Tách `QuestionOption` khỏi `AnswerOptions`, có hai tham số trên |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalse.kt` | Dạng bài, module Hilt, tiêu đề, bên của người nói, hai lựa chọn cạnh nhau |
| Tạo | `core/exercise/src/main/res/values-vi/strings_true_false.xml` | Chữ tiếng Việt |
| Tạo | `core/exercise/src/main/res/values/strings_true_false.xml` | Chữ tiếng Anh |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt` | Tham số `current` của `StillFrame` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseFixture.kt` | Câu mẫu, `StatementFrame` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/AudioRowTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseLessonTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseScreenshotTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseSmallScreenTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseTest.kt` | Test ở mục 4 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-chinese_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-correct_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-listen_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-missing_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-wrong-final_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-wrong-final_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-wrong-final_small-large-text.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false-wrong-final_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_true-false_small.png` | Ảnh chuẩn mới: 360 x 640 |

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm đường dẫn nào; tiếng của câu vẫn tải qua `LessonFiles` như T-011
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ. Không ảnh nào có bóng mờ nên không dự kiến lệch, nhưng chưa kiểm trên Linux.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong 11 ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `core/exercise/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code (không phải commit test), chép về `core/exercise/src/test/screenshots/<Tên>.png`, bỏ hậu tố `_actual`. Chỉ làm khi đã mở ảnh `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

Từ `scripts/existing-tests.py`, chạy trên bản sao có sẵn T-014 và code của plan: 39 test, gồm cả test mới của plan. Các test có từ trước mà script xếp lên đầu đều giữ nguyên, không câu nào đổi:

- `AnswerOptionTest.fontScale2_longAnswerWrapsBesideItsMark`, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder`, `AnswerOptionTest.fontScale2_markThatWouldSplitAChineseWord_goesUnder`, `AnswerOptionTest.fontScale2_chineseWiderThanTheOption_wraps`: đo chỗ của nhãn kết quả khi vẽ thật. Phép tính cỡ trong `measure` giữ nguyên, chỉ chuyển vào `BesideOrAbovePolicy`; nhãn nằm dưới vẫn ở bên trái khi nơi gọi không truyền `markAlignmentUnder`.
- `AnswerOptionTest.contentThatComposesWhileItIsMeasured_isNotAllowed`: giới hạn còn nguyên.
- `AnswerOptionTest.enabledFalse_keepsTheLookButTakesNoTaps`, `AnswerOptionTest.hanziContent_takesTheColorOfTheState`: không đo cỡ.
- `ChooseMeaningScreenshotTest.listen_missing_light`: dùng `SoundTextButton` ở trạng thái lỗi; `iconFor` trả cùng hình, ảnh không đổi.

17 test khác chỉ trùng tên chung. Tất cả xanh ở lần chạy `scripts/check.sh` của mục 4.1.

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Nơi chứa hỏi trước chiều cao của `AnswerOption` thì nhận số quá cao | Nhận đúng chiều cao sẽ vẽ | Không có test nào hỏi trước. Các test đo lựa chọn: `AnswerOptionTest` (T-009, T-014) | Giữ nguyên mọi câu: cách đo thật không đổi. Chỉ thêm hai test |
| Lựa chọn đúng ghi "Đúng", bảng mở bằng "Đúng", ở mọi dạng | Dạng đúng sai ghi "Đáp án" và "Chính xác"; mọi dạng khác như cũ | `AnswerOptionTest`, `QuestionFrameTest`, `FeedbackPanelTest` (T-009, T-012) | Giữ nguyên: chúng dùng giá trị mặc định |
| `AnswerOptions` tự vẽ từng lựa chọn | Gọi `QuestionOption`, tham số như cũ | `QuestionFrameTest`, `ChooseMeaningTest` (T-012, T-014) | Giữ nguyên |
| `SoundTextButton` tự chọn hình | Gọi `iconFor`, hình như cũ | `ChooseMeaningTest.listen_hasTheSoundAtTwoSpeeds` (T-014) và ảnh `LessonScreen_choose-meaning-listen_small` | Giữ nguyên, ảnh không đổi |
| `StillFrame` luôn vẽ câu 6 trên 14 | Nhận `current`, mặc định 6 | Mọi test dùng `StillFrame` (T-012, T-014) | Giữ nguyên |

Không ảnh chuẩn có sẵn nào đổi, ở cả hai module.

## 4. Kiểm thử

Thứ tự làm:

1. So các file "Sửa" với bảng mã ở mục 3.1.
2. Viết các file test và khung (cuối mục này). Chưa sửa `AnswerOption.kt`, `ExerciseType.kt`, `FeedbackPanel.kt`, `QuestionParts.kt`, `QuestionAudio.kt`. Chạy lệnh test bên dưới, phải thấy: 538 test, 58 đỏ (2 ở `:core:designsystem`, 56 ở `:core:exercise`), không có lỗi biên dịch. 56 test đỏ vì câu khẳng định hay không thấy node. Hai test đỏ vì ngoại lệ, đúng như mong đợi trên khung: `AnswerOptionTest.widestOption_hasRoomForItsMark` với `IllegalArgumentException` ("Can't represent a width of 2147483283"), do `AnswerOption` chưa trả lời được bề rộng lớn nhất; `AudioRowTest.slowButton_showsWhatATapDoes` với `NoSuchElementException` ("List is empty."), do khung chưa vẽ nút nên không có hình nào để lấy. Một test thứ ba đỏ vì ngoại lệ thì dừng và tìm nguyên nhân. Commit test gồm các file đó.
3. Viết các file của mục 3.1, đè lên khung. Chạy lại: mọi test xanh.
4. Ghi ảnh, mở xem cả 11 ảnh, chạy lệnh so ảnh với thiết kế (dưới bảng), rồi chạy `scripts/check.sh`. Commit code gồm code và 11 ảnh.

```bash
./gradlew :core:designsystem:testDebugUnitTest :core:exercise:testDebugUnitTest --continue
./gradlew :core:designsystem:ktlintCheck :core:exercise:ktlintCheck
```

**Xanh ngay trên khung.** 9 trong 67 test mới, đều của `TrueFalseScreenshotTest`: lệnh test không so ảnh, và commit test chưa có ảnh chuẩn. Hai test chụp còn lại của lớp đó (`wrongFinal_small`, `wrongFinal_smallWithLargeText`) đỏ trên khung vì không có lựa chọn nào để cuộn tới. Một test mới khác mà xanh trên khung thì dừng và tìm nguyên nhân.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-18, thấy đoạn hội thoại và câu cần xét | Compose UI test | `TrueFalseTest.dialogue_showsTheTurnsTheStatementAndBothAnswers`, `TrueFalseTest.speakers_keepTheirSides`, `TrueFalseTest.aTextWithoutSpeaker_hasNoFace`, `TrueFalseTest.aTokenWithoutItsWord_stillShows` |
| KB-18, nghe ở tốc độ thường hoặc chậm | Compose UI test; test thứ hai dùng `LessonRun`, `LessonFiles`, `LessonSounds` thật | `TrueFalseTest.dialogue_canBeHeardAtTwoSpeeds`, `TrueFalseLessonTest.dialogue_isSilentUntilTapped_atEitherSpeed`, `TrueFalseTest.loadingSound_takesNoTaps` |
| KB-18, phải bấm "Kiểm tra"; KB-4, sai là thấy đáp án và giải thích, không có làm lại | Compose UI test với `LessonRun` thật | `TrueFalseLessonTest.wrongAnswer_endsTheQuestionAtOnce`, `TrueFalseLessonTest.rightAnswer_isRight`, `TrueFalseTest.wrongAnswer_tellsTheRightOneAndWhy`, `TrueFalseTest.aTrueStatement_isCalledTrue` |
| KB-18, trả lời đúng thì không chữ nào đọc ngược nghĩa: lựa chọn đọc là "Sai, Đáp án", bảng mở bằng "Chính xác", chữ "Đúng" chỉ còn là tên lựa chọn | Compose UI test đọc mọi chữ của cả cây, tiếng Việt và tiếng Anh; screenshot test | `TrueFalseTest.rightAnswer_whenItIsFalse_isNotCalledTrue`, `TrueFalseTest.rightAnswer_whenItIsTrue_isNotCalledTrueTwice`, `TrueFalseTest.rightAnswer_inEnglish_isCalledTheAnswer`, `LessonScreen_true-false-correct_light.png` |
| Nghĩa của lượt thoại chỉ hiện khi câu đã xong, kể cả với trình đọc màn hình | Compose UI test, đọc mọi chữ, nhãn, trạng thái của cả cây | `TrueFalseTest.meanings_waitUntilTheQuestionIsOver`, `TrueFalseTest.aTurnWithoutMeaning_staysAsItIs` |
| Câu không có đoạn hội thoại | Compose UI test | `TrueFalseTest.withoutDialogue_onlyTheStatementAndBothAnswersShow`, `TrueFalseTest.withoutDialogue_theStatementIsInTheMiddle` |
| Câu cần xét là tiếng Trung | Compose UI test và screenshot test | `TrueFalseTest.chineseStatement_isOneChineseSentence`, `LessonScreen_true-false-chinese_light.png` |
| Câu nghe tự phát một lần | Compose UI test với `LessonSounds` thật | `TrueFalseLessonTest.listening_playsByItselfOnce`, `TrueFalseTest.listening_hasTheLargeButtonAndTheSlowOne` |
| Tiêu đề đúng bảng chữ của thiết kế | Compose UI test, bốn kiểu nội dung | `TrueFalseTest.title_saysWhatToDo` |
| Pinyin theo công tắc, nằm trên chữ của nó | Compose UI test | `TrueFalseTest.pinyin_followsTheSwitch`, `TrueFalseTest.pinyin_isAboveEveryCharacter` |
| KB-1, thiếu file tiếng: có dòng chữ, vẫn trả lời được | Compose UI test | `TrueFalseTest.missingSound_isSaidOnceInWords_andLoadsAgain`, `TrueFalseTest.missingSlowSound_isSaidToo`, `TrueFalseLessonTest.dialogueWithoutItsFile_canBeAnswered`, `TrueFalseTest.dialogueWithoutSound_hasNoButtons`, `TrueFalseTest.soundThatIsNotOffered_leavesNoRow` |
| Câu chỉ nghe mà thiếu file tiếng: "Kiểm tra" khóa, tải lại được, thiếu tiếp thì bỏ qua được | Dựa vào test khung của T-021, chạy trên dạng giả: phần này nằm trong `QuestionFrame` và `LessonFiles`, `TrueFalse` không có code riêng. Task này chỉ kiểm rằng câu chỉ nghe của dạng thật có khóa "Kiểm tra" tới khi file về | T-021: `MissingFileTest.loading_isShownAndLocksCheck`, `MissingFileTest.missing_canBeLoadedAgain`, `MissingFileTest.missingAgain_canBeSkipped`. Dạng thật: `TrueFalseLessonTest.listening_playsByItselfOnce` |
| KB-43, trình đọc màn hình: lượt thoại kèm người nói, chữ Hán đọc giọng tiếng Trung, hai lựa chọn là một nhóm | Compose UI test | `TrueFalseTest.aTurn_isReadAsOne_withItsSpeaker`, `TrueFalseTest.chineseInsideAVietnameseStatement_isReadAsChinese`, `TrueFalseTest.answers_areOneGroup`, `TrueFalseTest.slowButton_saysItsNameOnce_andWhatItIsDoing` |
| `AudioRow`, `Waveform` | Compose UI test đo màu và khung từng vạch trên ảnh vẽ ra | `AudioRowTest.waveform_hasTheBarsOfTheDesign`, `AudioRowTest.waveform_colorsThePartThatWasPlayed`, `AudioRowTest.row_isGreyWhileSilent`, `AudioRowTest.row_isColoredWhilePlaying`, `AudioRowTest.row_isColoredWhilePlayingSlowly`; hình của nút chậm lúc im, lúc phát, lúc lỗi: `AudioRowTest.slowButton_showsWhatATapDoes` |
| Vị trí các phần như thiết kế | Compose UI test; số lấy từ `LessonScreen_true-false_light.md`, trừ chỗ lệch ở mục 3.1 | `TrueFalseTest.dialogue_standsWhereTheDesignHasIt`, `TrueFalseTest.answers_standSideBySideAtTheBottom`, `TrueFalseTest.aLongTurn_breaksBetweenWords` |
| Hai lựa chọn cạnh nhau, cao bằng nhau | Compose UI test | `TrueFalseTest.answers_staySideBySideAndEquallyHigh`, `AnswerOptionTest.optionsInARow_canShareTheirHeight`, `AnswerOptionTest.widestOption_hasRoomForItsMark` |
| Nhãn kết quả nằm dưới chữ thì căn giữa như chữ, ở 360 chữ thường (vi, en) và 411 chữ 115%; hai lựa chọn cao bằng nhau, chữ giữa theo chiều dọc | Compose UI test đo mép nét chữ (`getLineLeft`, `getLineRight`), không đo hộp chữ vì hộp rộng bằng lựa chọn | `TrueFalseSmallScreenTest.dialogue_wrongFinal_normalText`, `TrueFalseSmallScreenTest.english_wrongFinal_normalText`, `TrueFalseSmallScreenTest.dialogue_wrongFinal_slightlyLargerText` |
| KB-43, 360 x 640 và xoay ngang, chữ 200% cùng cỡ chữ Hán lớn nhất (`MAX_HANZI_SCALE`), và chữ thường: cuộn tới được mọi phần, không chữ nào bị cắt, không từ nào bị tách, nút giữ cỡ | Compose UI test | `TrueFalseSmallScreenTest`: `dialogue`, `dialogue_normalText`, `dialogue_wrongFinal`, `dialogue_wrongFinal_normalText`, `english_wrongFinal_normalText`, `dialogue_wrongFinal_slightlyLargerText`, `english_wrongFinal`, `chineseStatement_besideNoDialogue`, `listening`, `dialogue_turned`, `dialogue_turned_wrongFinal` |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi`, trạng thái nhiều nội dung nhất | `LessonScreen_true-false_small.png`; đã trả lời, cuộn tới hai lựa chọn: `LessonScreen_true-false-wrong-final_small.png` (chữ thường), `LessonScreen_true-false-wrong-final_small-large-text.png` (chữ 200%) |
| Chế độ tối | Screenshot test | `LessonScreen_true-false_dark.png`, `LessonScreen_true-false-wrong-final_dark.png` |
| Đúng thiết kế | Screenshot test cùng tên ảnh thiết kế | `LessonScreen_true-false_light`. Lệnh so ở dưới bảng |
| Ảnh đúng ý | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở 11 ảnh của mục 3.2, và ảnh ghép của lệnh so ảnh |
| Trình đọc thật, tiếng thật | Kiểm tra thủ công (máy thật: TalkBack) | Chưa làm được ở task này vì chưa màn nào mở được dạng bài. Danh sách ở mục 6, phần T-020 |

**So ảnh với thiết kế.** Ảnh của dạng bài nằm ở `core/exercise/src/test/screenshots/`, mà script shell so ảnh của quy trình chỉ đọc `feature/lesson/src/test/screenshots/`, thư mục chưa có. Vì vậy phiên gọi thẳng chương trình lõi của script đó, kết quả ghi ra ngoài repo:

```bash
java -Djava.awt.headless=true scripts/design-compare/DesignCompare.java docs/features/lesson/design/screens core/exercise/src/test/screenshots "${TMPDIR:-/tmp}/t022-review"
```

Phải thấy `LessonScreen_true-false_light` với tỉ lệ gần bằng mục 4.1 (lệch không quá 0,5 điểm phần trăm), và sáu dòng của T-014 như cũ; mọi dòng khác ghi "thiếu ảnh chuẩn screenshot". Mở ảnh `_compare.png` của dạng này: chỉ được thấy các chỗ khác đã kể ở mục 3.1 và viền mảnh quanh chữ. Ghi tỉ lệ vào mục 10. Không commit thư mục kết quả.

Các ảnh còn lại trong `design/screens/` không thuộc task này:

- Ảnh thiết kế của ticket khác (T-014): `LessonScreen_choose-meaning_light`, `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`
- Ảnh thiết kế của ticket khác (T-013): `LessonScreen_intro-word_light`, `LessonScreen_intro-sentence_light`
- Ảnh thiết kế của ticket khác (T-017): `LessonScreen_loading_light`, `LessonScreen_error_light`, `LessonScreen_exit-dialog_light`
- Ảnh thiết kế của ticket khác (T-016): `LessonResultScreen_passed_light`, `LessonResultScreen_passed_dark`, `LessonResultScreen_failed_light`, `LessonResultScreen_submit-error_light`
- Ảnh thiết kế của ticket khác (T-027): `LessonScreen_resume-dialog_light`
- Ảnh thiết kế của ticket khác (T-028): `LessonScreen_build-sentence_light`, `LessonScreen_choose-image_light`, `LessonScreen_choose-pinyin_light`, `LessonScreen_fill-blank_light`, `LessonScreen_intro-grammar_light`, `LessonScreen_match-pairs_light`, `LessonScreen_remove-extra_light`, `LessonScreen_tone-contrast_light`
- Ảnh thiết kế của ticket khác (T-029): `LessonScreen_type-pinyin_light`
- Ảnh thiết kế của ticket khác (T-030): `LessonScreen_report-dialog_light`, `LessonScreen_review-mistakes_light`, `LessonScreen_word-sheet_light`
- Ảnh thiết kế của ticket khác (T-031): `LessonScreen_exam-question_light`, `LessonScreen_exam-review_light`, `LessonScreen_exam-submit-dialog_light`
- Ảnh thiết kế của ticket khác (T-032): `LessonScreen_mic-blocked_light`, `LessonScreen_mic-denied_light`, `LessonScreen_mic-rationale_light`, `LessonScreen_read-aloud_light`, `LessonScreen_recording_light`, `LessonScreen_scoring_light`, `LessonScreen_speak-hidden_light`, `LessonScreen_speech-failed_dark`, `LessonScreen_speech-failed_light`, `LessonScreen_speech-passed_light`, `LessonScreen_speech-sentence_light`
- Ảnh thiết kế của ticket khác (T-033): `LessonResultScreen_speaking-skipped_light`, `LessonScreen_no-speech_light`, `LessonScreen_quota-before-recording_light`, `LessonScreen_quota-exceeded_light`, `LessonScreen_scoring-error_light`, `LessonScreen_speaking-off-dialog_light`, `LessonScreen_speech-tone-named_light`, `LessonScreen_speech-tone-unknown_light`, `LessonScreen_too-noisy_light`, `LessonScreen_wrong-text_light`
- Ảnh thiết kế của ticket khác (T-034): `LessonScreen_dialogue-last-turn_light`, `LessonScreen_dialogue-partner-turn_light`, `LessonScreen_dialogue-scored_light`, `LessonScreen_dialogue-user-turn_light`
- Ảnh thiết kế của ticket khác (T-035): `LessonScreen_write-character-hint-0_light`, `LessonScreen_write-character-hint-1_light`, `LessonScreen_write-character-hint-2_light`, `LessonScreen_write-character-hint-3_light`, `LessonScreen_write-character-wrong-direction_light`, `LessonScreen_write-character-wrong-order_light`
- Ảnh thiết kế của ticket khác (T-036): `LessonResultScreen_reminder-denied_light`, `LessonResultScreen_reminder-prompt_light`, `LessonResultScreen_signup-prompt_light`, `LessonResultScreen_streak_light`

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ 11 ảnh được thêm, không ảnh nào được đổi:

```bash
./gradlew :core:exercise:recordRoborazziDebug :core:exercise:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
./gradlew :core:designsystem:verifyRoborazziDebug :core:exercise:verifyRoborazziDebug
```

**Ngoại lệ viết test trước:** 11 screenshot test mới, trong đó 9 test xanh trên khung (trên đây). Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Đã thử 71 đột biến, tất cả có test đỏ, trên code cuối và nền của mục 1. Phiên chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Lệnh chạy là `./gradlew :core:designsystem:testDebugUnitTest :core:exercise:verifyRoborazziDebug --continue`: các dòng ghi "chỉ ảnh chuẩn" (m32, m33, m37, m38, m39) chỉ làm đỏ `TrueFalseScreenshotTest`, không câu khẳng định nào bắt, nên xanh với lệnh không so ảnh. Cả năm là hình của lượt trả lời hay mặt người nói (thứ tự, màu, căn); `verifyRoborazziDebug` trong `scripts/check.sh` giữ chúng. Cột cuối là số test đỏ đã thấy và một test trong số đó.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| m01, chạy lại | `TrueFalse.kt` | `override val centeredPart = 1` | bỏ | 8, `TrueFalseTest.answers_standSideBySideAtTheBottom` |
| m02 | `TrueFalse.kt` | `centeredPart = 1` | `centeredPart = 2` | 9, `TrueFalseTest.answers_standSideBySideAtTheBottom` |
| m03, chạy lại | `TrueFalse.kt` | `nameOf(exercise.answer)` | `nameOf(!exercise.answer)` | 7, `TrueFalseLessonTest.wrongAnswer_endsTheQuestionAtOnce` |
| m04 | `TrueFalse.kt` | `this == null -> R.string.exercise_true_false_statement_title` | `this == null -> R.string.exercise_true_false_title` | 3, `TrueFalseTest.title_saysWhatToDo` |
| m05 | `TrueFalse.kt` | `lines.isEmpty() -> R.string.exercise_true_false_listen_title` | `lines.isEmpty() -> R.string.exercise_true_false_title` | 2, `TrueFalseTest.title_saysWhatToDo` |
| m06, chạy lại | `TrueFalse.kt` | `lines.all {` | `lines.any {` | 1, `TrueFalseTest.title_saysWhatToDo` |
| m07 | `TrueFalse.kt` | `speaker?.takeIf { it.isNotBlank() }` | `speaker` | 1, `TrueFalseTest.title_saysWhatToDo` |
| m08 | `TrueFalse.kt` | `text = withChinese(statement.text)` | `text = androidx.compose.ui.text.AnnotatedString(statement.text)` | 1, `TrueFalseTest.chineseInsideAVietnameseStatement_isReadAsChinese` |
| m09 | `TrueFalse.kt` | `size = ToneWordSize.Medium` | `size = ToneWordSize.Small` | 2, `TrueFalseTest.chineseStatement_isOneChineseSentence` |
| m10 | `TrueFalse.kt` | `size = ToneWordSize.Medium,`<br>`showPinyin = question.showPinyin` | `size = ToneWordSize.Medium,`<br>`showPinyin = true` | 1, `TrueFalseTest.pinyin_followsTheSwitch` |
| m11 | `TrueFalse.kt` | `showPinyin = question.showPinyin,`<br>`)`<br>`}`<br>`}`<br>`if` | `showPinyin = true,`<br>`)`<br>`}`<br>`}`<br>`if` | 1, `TrueFalseTest.pinyin_followsTheSwitch` |
| m12, chạy lại | `TrueFalse.kt` | `ListenPrompt(question.audio, file)` | `AudioRow(question.audio, file)` | 3, `TrueFalseSmallScreenTest.listening` |
| m13, chạy lại | `TrueFalse.kt` | `if (file != null) AudioRow(question.audio, file)` | bỏ | 19, `TrueFalseLessonTest.dialogueWithoutItsFile_canBeAnswered` |
| m14, chạy lại | `TrueFalse.kt` | `speakers.indexOf(line.speakerName) % 2` | `context.lines.indexOf(line) % 2` | 1, `TrueFalseTest.speakers_keepTheirSides` |
| m15 | `TrueFalse.kt` | `speakers.indexOf(line.speakerName) % 2 == 1` | `speakers.indexOf(line.speakerName) >= 1` | 1, `TrueFalseTest.speakers_keepTheirSides` |
| m16 | `TrueFalse.kt` | `% 2 == 1` | `% 2 == 7` | 10, `TrueFalseTest.speakers_keepTheirSides` |
| m17, chạy lại | `TrueFalse.kt` | `question.isOver && it.isNotBlank()` | `it.isNotBlank()` | 9, `TrueFalseSmallScreenTest.dialogue_normalText` |
| m18 | `TrueFalse.kt` | `question.isOver && it.isNotBlank()` | `question.isOver` | 1, `TrueFalseTest.aTurnWithoutMeaning_staysAsItIs` |
| m19, chạy lại | `TrueFalse.kt` | `?.takeIf { it.hanzi == token.text }` | bỏ | 1, `TrueFalseTest.aTokenWithoutItsWord_stillShows` |
| m20 | `TrueFalse.kt` | `it.hanzi == token.text` | `false` | 11, `TrueFalseTest.pinyin_isAboveEveryCharacter` |
| m21 | `TrueFalse.kt` | `spacedBy(Spacing.smd)` | `spacedBy(Spacing.md)` | 8, `TrueFalseTest.dialogue_standsWhereTheDesignHasIt` |
| m22 | `TrueFalse.kt` | `spacedBy(Spacing.md)` | `spacedBy(Spacing.sm)` | 9, `TrueFalseTest.dialogue_standsWhereTheDesignHasIt` |
| m23 | `TrueFalse.kt` | `modifier = Modifier.fillMaxWidth(),`<br>`textAlign` | `textAlign` | 12, `TrueFalseTest.answers_standSideBySideAtTheBottom` |
| m24, chạy lại | `TrueFalse.kt` | `options.all { it.minIntrinsicWidth(Constraints.Infinity) <= half }` | `true` | 2, `TrueFalseSmallScreenTest.dialogue_wrongFinal` |
| m25 | `TrueFalse.kt` | `options.all { it.minIntrinsicWidth(Constraints.Infinity) <= half }` | `false` | 17, `TrueFalseSmallScreenTest.dialogue_normalText` |
| m26, chạy lại | `TrueFalse.kt` | `if (areBeside) options.maxOf { it.maxIntrinsicHeight(half) } else 0` | `0` | 4, `TrueFalseSmallScreenTest.dialogue_wrongFinal_slightlyLargerText` |
| m27 | `TrueFalse.kt` | `Spacing.sm.roundToPx()` | `0` | 12, `TrueFalseTest.answers_standSideBySideAtTheBottom` |
| m28, chạy lại | `TrueFalse.kt` | `modifier = Modifier.selectableGroup(),` | bỏ | 1, `TrueFalseTest.answers_areOneGroup` |
| m29 | `TrueFalse.kt` | `nameOf(optionId.toBoolean())` | `nameOf(!optionId.toBoolean())` | 24, `TrueFalseLessonTest.dialogueWithoutItsFile_canBeAnswered` |
| m30, chạy lại | `DialogueTurn.kt` | `.semantics(mergeDescendants = true) {}` | bỏ | 6, `TrueFalseTest.aTurnWithoutMeaning_staysAsItIs` |
| m31 | `DialogueTurn.kt` | `if (isReply) Alignment.End else Alignment.Start` | `Alignment.Start` | 10, `TrueFalseTest.speakers_keepTheirSides` |
| m32 | `DialogueTurn.kt` | `if (speaker != null && !isReply) Face()` | `if (speaker != null) Face()` | 8, chỉ ảnh chuẩn |
| m33 | `DialogueTurn.kt` | `if (speaker != null && isReply) Face()` | bỏ | 8, chỉ ảnh chuẩn |
| m34, chạy lại | `DialogueTurn.kt` | `if (speaker != null && !isReply) Face()` | `if (!isReply) Face()` | 1, `TrueFalseTest.aTextWithoutSpeaker_hasNoFace` |
| m35 | `DialogueTurn.kt` | `weight(1f, fill = false)` | `weight(1f)` | 10, `TrueFalseTest.speakers_keepTheirSides` |
| m36 | `DialogueTurn.kt` | `if (speaker != null) {` | `if (speaker != null && speaker == "") {` | 12, `TrueFalseTest.speakers_keepTheirSides` |
| m37 | `DialogueTurn.kt` | `Alignment.Bottom` | `Alignment.Top` | 8, chỉ ảnh chuẩn |
| m38 | `DialogueTurn.kt` | `if (isReply) scheme.primaryContainer else scheme.surface` | `scheme.surface` | 8, chỉ ảnh chuẩn |
| m39 | `DialogueTurn.kt` | `if (isReply) scheme.onPrimaryContainer else scheme.onSurfaceVariant` | `scheme.onSurfaceVariant` | 8, chỉ ảnh chuẩn |
| m40 | `DialogueTurn.kt` | `ToneWordSize.Small` | `ToneWordSize.Medium` | 9, `TrueFalseTest.dialogue_standsWhereTheDesignHasIt` |
| m41, chạy lại | `AudioRow.kt` | `if (states.isEmpty()) return` | bỏ | 1, `TrueFalseTest.soundThatIsNotOffered_leavesNoRow` |
| m42 | `AudioRow.kt` | `AudioButtonState.Playing in states` | `false` | 2, `AudioRowTest.row_isColoredWhilePlaying` |
| m43, chạy lại | `AudioRow.kt` | `AudioButtonState.Playing in states` | `states.first() == AudioButtonState.Playing` | 1, `AudioRowTest.row_isColoredWhilePlayingSlowly` |
| m44, chạy lại | `AudioRow.kt` | `SoundIconButton(audio, sounds.last())` | `SoundIconButton(audio, sounds.first())` | 18, `AudioRowTest.slowButton_showsWhatATapDoes` |
| m45, chạy lại | `AudioRow.kt` | `SoundsWithNotice(audio, sounds, modifier)` | `SoundsWithNotice(audio, sounds.take(1), modifier)` | 1, `TrueFalseTest.missingSlowSound_isSaidToo` |
| m46, chạy lại | `AudioRow.kt` | `SoundsWithNotice(audio, sounds, modifier)` | `SoundsWithNotice(audio, emptyList(), modifier)` | 4, `TrueFalseLessonTest.dialogueWithoutItsFile_canBeAnswered` |
| m47 | `AudioRow.kt` | `(size.height - barHeight) / 2` | `0f` | 13, `AudioRowTest.waveform_hasTheBarsOfTheDesign` |
| m48 | `AudioRow.kt` | `(size.width - barWidth) / (WaveformBars.size - 1)` | `size.width / WaveformBars.size` | 9, `AudioRowTest.waveform_hasTheBarsOfTheDesign` |
| m49 | `AudioRow.kt` | `index < playedBars` | `index < playedBars - 1` | 3, `AudioRowTest.row_isColoredWhilePlaying` |
| m50, chạy lại | `QuestionAudio.kt` | `enabled = state != AudioButtonState.Loading,`<br>`) {` | `enabled = true,`<br>`) {` | 1, `TrueFalseTest.loadingSound_takesNoTaps` |
| m51 | `QuestionAudio.kt` | `size(Sizes.touch).audioSemantics(state, sound.defaultName, failureInView = true)` | `size(Sizes.touch)` | 7, `TrueFalseLessonTest.dialogue_isSilentUntilTapped_atEitherSpeed` |
| m52 | `QuestionAudio.kt` | `contentDescription = null,`<br>`modifier = Modifier.size(Sizes.icon)` | `contentDescription = sound.defaultName,`<br>`modifier = Modifier.size(Sizes.icon)` | 1, `TrueFalseTest.slowButton_saysItsNameOnce_andWhatItIsDoing` |
| m53, chạy lại | `QuestionAudio.kt` | `AudioButtonState.Failed -> DesignR.drawable.ic_replay` | `AudioButtonState.Failed -> DesignR.drawable.ic_speed` | 7, `AudioRowTest.slowButton_showsWhatATapDoes` |
| m54, chạy lại | `AnswerOption.kt` | `return maxOf(`<br>`contentPart.minIntrinsicWidth(Constraints.Infinity),`<br>`markPart.maxIntrinsicWidth(Constraints.Infinity),`<br>`)` | `return contentPart.minIntrinsicWidth(Constraints.Infinity)` | 2, `TrueFalseSmallScreenTest.dialogue_wrongFinal` |
| m55 | `AnswerOption.kt` | `return maxOf(`<br>`contentPart.minIntrinsicWidth(Constraints.Infinity),`<br>`markPart.maxIntrinsicWidth(Constraints.Infinity),`<br>`)` | `return contentPart.minIntrinsicWidth(Constraints.Infinity) + widthOfSide(markPart.maxIntrinsicWidth(Constraints.Infinity))` | 5, `TrueFalseSmallScreenTest.dialogue_wrongFinal_slightlyLargerText` |
| m56, chạy lại | `AnswerOption.kt` | `return heightOf(main, markPart.minIntrinsicHeight(side), isBeside)` | `return heightOf(main, markPart.minIntrinsicHeight(side), false)` | 4, `AnswerOptionTest.optionsInARow_canShareTheirHeight` |
| m57 | `AnswerOption.kt` | `return heightOf(main, markPart.minIntrinsicHeight(side), isBeside)` | `return heightOf(main, markPart.minIntrinsicHeight(side), true)` | 5, `AnswerOptionTest.optionsInARow_canShareTheirHeight` |
| m58, chạy lại | `AnswerOption.kt` | `contentPart.maxIntrinsicWidth(Constraints.Infinity) + widthOfSide(side)` | `contentPart.maxIntrinsicWidth(Constraints.Infinity)` | 1, `AnswerOptionTest.widestOption_hasRoomForItsMark` |
| m59, chạy lại | `TrueFalse.kt` | `correctLabel = DesignR.string.exercise_answer_correct,` | bỏ | 4, `TrueFalseTest.rightAnswer_whenItIsTrue_isNotCalledTrueTwice` |
| m60, chạy lại | `TrueFalse.kt` | `R.string.exercise_true_false_correct` | `DesignR.string.exercise_feedback_correct` | 3, `TrueFalseTest.rightAnswer_whenItIsTrue_isNotCalledTrueTwice` |
| m61, chạy lại | `TrueFalse.kt` | `markAlignmentUnder = Alignment.CenterHorizontally` | `markAlignmentUnder = Alignment.Start` | 4, `TrueFalseSmallScreenTest.dialogue_wrongFinal_slightlyLargerText` |
| m62 | `QuestionParts.kt` | `correctLabel = correctLabel,` | bỏ | 4, `TrueFalseTest.rightAnswer_whenItIsTrue_isNotCalledTrueTwice` |
| m63 | `QuestionParts.kt` | `markAlignmentUnder = markAlignmentUnder,` | bỏ | 4, `TrueFalseSmallScreenTest.dialogue_wrongFinal_slightlyLargerText` |
| m64 | `QuestionParts.kt` | `enabled = question.feedback == null,` | bỏ | 1, `QuestionFrameTest.firstWrongTry_marksOnlyTheChoice` |
| m65 | `QuestionParts.kt` | `@StringRes correctLabel: Int = DesignR.string.exercise_feedback_correct` | `@StringRes correctLabel: Int = DesignR.string.exercise_answer_correct` | 4, `QuestionFrameTest.question_goesFromChoosingToTheNextOne` |
| m66, chạy lại | `AnswerOption.kt` | `AnswerState.Correct -> Mark(correctLabel, right = true)` | `AnswerState.Correct -> Mark(R.string.exercise_feedback_correct, right = true)` | 4, `TrueFalseTest.rightAnswer_whenItIsTrue_isNotCalledTrueTwice` |
| m67 | `AnswerOption.kt` | `@StringRes correctLabel: Int = R.string.exercise_feedback_correct` | `@StringRes correctLabel: Int = R.string.exercise_answer_correct` | 2, `AnswerCatalogLayoutTest.answerCatalog_fitsFrame` |
| m68, chạy lại | `AnswerOption.kt` | `markAlignmentUnder: Alignment.Horizontal = Alignment.Start` | `markAlignmentUnder: Alignment.Horizontal = Alignment.CenterHorizontally` | 1, `AnswerOptionTest.fontScale2_markThatWouldBreakAWord_goesUnder` |
| m69, chạy lại | `AnswerOption.kt` | `markAlignment.align(side.width, constraints.maxWidth, layoutDirection)` | `0` | 4, `TrueFalseSmallScreenTest.dialogue_wrongFinal_slightlyLargerText` |
| m70, chạy lại | `FeedbackPanel.kt` | `stringResource(correctTitle)` | `stringResource(DesignR.string.exercise_feedback_correct)` | 3, `TrueFalseTest.rightAnswer_whenItIsTrue_isNotCalledTrueTwice` |
| m71, chạy lại | `ExerciseType.kt` | `get() = DesignR.string.exercise_feedback_correct` | `get() = com.vglstudio.tuthanh.core.exercise.R.string.exercise_true_false_correct` | 9, `FeedbackPanelTest.withoutReadingAndExplanation_onlySaysRight` |

**Test.** `TrueFalseFixture.kt` có câu mẫu của thiết kế và ba biến thể (chỉ nghe, không có đoạn, câu tiếng Trung), `StatementFrame` vẽ một thời điểm của câu, `option` tìm nút lựa chọn khi bảng cũng có chữ đó.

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

/** One moment of question [current] of 14, with the system bars of the design. */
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
    current: Int = 6,
) {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = darkTheme) {
            QuestionFrame(
                stage = stage,
                progress = LessonProgress(current = current, total = 14),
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

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onRoot
import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf

internal val trueFalseTypes = ExerciseTypeRegistry(setOf(TrueFalse()))

internal const val TRUE = "true"
internal const val FALSE = "false"
internal const val ASKED = "你是老师吗？"
internal const val ANSWERED = "我是学生。"
internal const val MEANING_ASKED = "Bạn là giáo viên à?"
internal const val MEANING_ANSWERED = "Tôi là học sinh."
internal const val STATEMENT = "Người trả lời là giáo viên."
internal const val WHY_FALSE = "Người trả lời nói 我是学生, tức là học sinh."

private fun wordOf(hanzi: String, pinyin: String, tone: Int) = Word(
    id = "w_$hanzi",
    hanzi = hanzi,
    syllables = listOf(Syllable(hanzi, pinyin, "", "", tone)),
    meaning = "",
    sinoVietnamese = null,
    audio = null,
    hskLevel = 1,
)

internal val dialogueWords = listOf(
    teacher,
    student,
    wordOf("你", "nǐ", 3),
    wordOf("我", "wǒ", 3),
    wordOf("他", "tā", 1),
    wordOf("是", "shì", 4),
    wordOf("吗", "ma", 5),
)

/** One token for each of [texts], with its word when the lesson has one. */
internal fun tokensOf(vararg texts: String) =
    texts.map { text -> SentenceToken(text, dialogueWords.firstOrNull { it.hanzi == text }?.id) }

internal val asked = DialogueLine("Người hỏi", tokensOf("你", "是", "老师", "吗", "？"), MEANING_ASKED)
internal val answered = DialogueLine("Người trả lời", tokensOf("我", "是", "学生", "。"), MEANING_ANSWERED)

/** The dialogue of the design, `LessonScreen_true-false_light.md`. The statement is false. */
internal fun aboutDialogue(vararg lines: DialogueLine = arrayOf(asked, answered), id: String = "q9") =
    TrueFalseExercise(
        id = id,
        wordIds = listOf(teacher.id, student.id),
        explanation = WHY_FALSE,
        context = TrueFalseContext(audioOf("dialogue"), lines.toList()),
        statement = Statement.Vietnamese(STATEMENT),
        answer = false,
    )

/** Only a recording: nothing of it is on screen. */
internal fun aboutSound(id: String = "q9") = aboutDialogue(lines = emptyArray(), id = id)

internal fun aboutNothing() = aboutDialogue().copy(context = null)

/** "He is a student." */
internal val chineseStatement = Statement.Chinese(tokensOf("他", "是", "学生", "。"))

internal fun judging(
    exercise: TrueFalseExercise = aboutDialogue(),
    feedback: AnswerFeedback? = null,
    answer: String? = null,
) = LessonStage.Asking(
    exercise = exercise,
    tryNumber = 1,
    optionIds = listOf(TRUE, FALSE),
    answer = listOfNotNull(answer),
    feedback = feedback,
)

/** One moment of question 9 of 14, as on the design. */
@Composable
internal fun StatementFrame(
    stage: LessonStage.Asking,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
    words: List<Word> = dialogueWords,
    audio: QuestionAudio = ReadyAudio,
    pinyinShown: Boolean = true,
) = StillFrame(
    stage = stage,
    fontScale = fontScale,
    darkTheme = darkTheme,
    words = words,
    types = trueFalseTypes,
    audio = audio,
    pinyinShown = pinyinShown,
    current = 9,
)

/** The button to choose [text], which the panel or a mark may also say. */
internal fun ComposeTestRule.option(text: String): SemanticsNodeInteraction = onNode(isSelectable() and hasText(text))

/** Every character of [word] that is drawn on its own, with its place. */
internal fun ComposeTestRule.placesOf(word: String): List<Pair<String, Rect>> {
    fun SemanticsNode.all(): List<SemanticsNode> = listOf(this) + children.flatMap { it.all() }
    return onRoot(useUnmergedTree = true).fetchSemanticsNode().all().mapNotNull { node ->
        node.config.getOrNull(SemanticsProperties.Text)?.singleOrNull()?.text
            ?.takeIf { it.length == 1 && it in word }
            ?.let { it to node.boundsInRoot }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/AudioRowTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import kotlin.math.abs
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What is drawn, pixel by pixel. Numbers and colors are those of `components.md`, sections AudioRow and Waveform. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class AudioRowTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private class Bar(val left: Int, val width: Int, val top: Int, val height: Int, val color: Int)

    private fun draw(content: @Composable () -> Unit): Bitmap {
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) { Box { content() } }
            }
        }
        return capture()
    }

    private fun capture(): Bitmap {
        composeRule.waitForIdle()
        val view = composeRule.activity.window.decorView
        return Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            .also { bitmap -> composeRule.runOnIdle { view.draw(Canvas(bitmap)) } }
    }

    /** The bars between [fromX] and [toX], 3 pixels to a dp. Each is measured in its middle, away from round ends. */
    private fun Bitmap.bars(fromX: Int, toX: Int, fromY: Int, toY: Int): List<Bar> {
        val middle = (fromY + toY) / 2
        val inked = (fromX until toX).filter { getPixel(it, middle) in BAR_COLORS }
        val starts = inked.filter { it - 1 !in inked }
        return starts.map { left ->
            val width = (left until toX).takeWhile { it in inked }.size
            val x = left + width / 2
            val column = (fromY until toY).filter { getPixel(x, it) != WHITE }
            Bar(left, width, column.first() - fromY, column.size, getPixel(x, middle))
        }
    }

    private fun waveform(played: Float) =
        draw { Waveform(played, Modifier.size(width = 235.dp, height = 32.dp)) }.bars(0, 235 * 3, 0, 32 * 3)

    @Test
    fun waveform_hasTheBarsOfTheDesign() {
        val bars = waveform(played = 0f)

        assertEquals(HEIGHTS.size, bars.size)
        assertEquals("from edge to edge", 0, bars.first().left)
        assertEquals("from edge to edge", 235 * 3f, (bars.last().left + bars.last().width).toFloat(), 1f)
        bars.forEachIndexed { index, bar ->
            assertEquals("width of $index", 12f, bar.width.toFloat(), 1f)
            assertEquals("height of $index", HEIGHTS[index] * 0.96f, bar.height.toFloat(), 2f)
            assertEquals("$index is in the middle", 48f, bar.top + bar.height / 2f, 1.5f)
            assertEquals("color of $index", OUTLINE, bar.color)
        }
        val gaps = bars.zipWithNext { one, next -> next.left - one.left }
        assertTrue("equal gaps: $gaps", gaps.max() - gaps.min() <= 1)
    }

    @Test
    fun waveform_colorsThePartThatWasPlayed() {
        val colors = waveform(played = 14 / 24f).map { it.color }

        assertEquals(List(14) { PRIMARY } + List(10) { OUTLINE }, colors)
    }

    private fun rowWith(stateOf: (Sound) -> AudioButtonState): List<Int> {
        val audio = object : QuestionAudio {
            override fun stateOf(sound: Sound) = stateOf(sound)

            override fun onTap(sound: Sound) = Unit
        }
        // The wave is between the two buttons: 8 + 56 + 12 from the left, 8 + 48 + 12 from the right.
        return draw { AudioRow(audio, audioOf("dialogue")) }
            .bars(fromX = 76 * 3, toX = (411 - 68) * 3, fromY = 20 * 3, toY = 52 * 3)
            .map { it.color }
    }

    @Test
    fun row_isGreyWhileSilent() {
        assertEquals(List(24) { OUTLINE }, rowWith { AudioButtonState.Idle })
    }

    @Test
    fun row_isColoredWhilePlaying() {
        assertEquals(List(24) { PRIMARY }, rowWith { if (it.slow) AudioButtonState.Idle else AudioButtonState.Playing })
    }

    @Test
    fun row_isColoredWhilePlayingSlowly() {
        assertEquals(List(24) { PRIMARY }, rowWith { if (it.slow) AudioButtonState.Playing else AudioButtonState.Idle })
    }

    /** How light each pixel is, from 0 to 255, in the 24 dp in the middle of [bounds]. */
    private fun Bitmap.iconIn(bounds: Rect): List<Int> {
        val left = bounds.center.x.roundToInt() - 36
        val top = bounds.center.y.roundToInt() - 36
        return List(72 * 72) { Color.green(getPixel(left + it % 72, top + it / 72)) }
    }

    @Test
    fun slowButton_showsWhatATapDoes() {
        var state by mutableStateOf(AudioButtonState.Idle)
        val audio = object : QuestionAudio {
            override fun stateOf(sound: Sound) = if (sound.slow) state else AudioButtonState.Idle

            override fun onTap(sound: Sound) = Unit
        }
        val icons = mapOf(
            AudioButtonState.Idle to DesignR.drawable.ic_speed,
            AudioButtonState.Playing to DesignR.drawable.ic_stop_fill,
            AudioButtonState.Failed to DesignR.drawable.ic_replay,
        )
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Column {
                        AudioRow(audio, audioOf("dialogue"))
                        Icon(painterResource(icons.getValue(state)), null, Modifier.size(24.dp).testTag("expected"))
                    }
                }
            }
        }
        icons.keys.forEach { next ->
            composeRule.runOnIdle { state = next }
            val drawn = capture()
            val slowButton = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().last()
            val expected = drawn.iconIn(composeRule.onNodeWithTag("expected").fetchSemanticsNode().boundsInWindow)
            assertTrue("the icon to compare with is drawn", expected.min() < 64)
            // The same icon at another place differs by one at its edges, where colors are rounded.
            val difference = expected.zip(drawn.iconIn(slowButton.boundsInWindow)) { one, other -> abs(one - other) }
            assertTrue("icon when $next: ${difference.max()}", difference.max() <= 8)
        }
    }

    private companion object {
        /** In percent of the height, from left to right. */
        val HEIGHTS =
            listOf(30, 55, 80, 45, 95, 70, 40, 60, 100, 75, 50, 85, 35, 65, 90, 45, 70, 30, 55, 80, 40, 60, 35, 50)
        const val WHITE = 0xFFFFFFFF.toInt()
        const val OUTLINE = 0xFF747A96.toInt()
        const val PRIMARY = 0xFF2338DB.toInt()
        val BAR_COLORS = setOf(OUTLINE, PRIMARY)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseLessonTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.asking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The real type in a running lesson with its files and sounds. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TrueFalseLessonTest : SoundTestBase() {
    override val types = trueFalseTypes

    /** With two answers a second try would give the right one away (spec lesson, KB-4). */
    @Test
    fun wrongAnswer_endsTheQuestionAtOnce() {
        open(aboutDialogue(id = "q1"), aboutDialogue(id = "q2"))

        composeRule.option("Đúng").performClick()
        composeRule.waitForIdle()
        assertEquals("choosing is not answering", null, lesson.run.asking.feedback)
        press("Kiểm tra")

        assertEquals(AnswerFeedback.WRONG_FINAL, lesson.run.asking.feedback)
        composeRule.onNodeWithText("Chưa đúng. Đáp án: Sai").assertExists()
        composeRule.onNodeWithText(WHY_FALSE).assertExists()
        composeRule.onNodeWithText("Làm lại").assertDoesNotExist()
        press("Tiếp tục")
        assertEquals("q2", lesson.run.askedId)
    }

    @Test
    fun rightAnswer_isRight() {
        open(aboutDialogue(id = "q1"))

        composeRule.option("Sai").performClick()
        press("Kiểm tra")

        assertEquals(AnswerFeedback.CORRECT, lesson.run.asking.feedback)
    }

    /** Nothing of the recording is in view, so it has to be heard before the question can be answered. */
    @Test
    fun listening_playsByItselfOnce() {
        open(aboutSound("q1"), aboutDialogue(id = "q2"))
        composeRule.option("Sai").performClick()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()

        arrive("dialogue")
        assertEquals(listOf(normal("dialogue")), lesson.plays)
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
        press("Kiểm tra")

        assertEquals(AnswerFeedback.CORRECT, lesson.run.asking.feedback)
        assertEquals("not again with the panel", 1, lesson.plays.size)
        press("Tiếp tục")
        assertEquals("the next one can be read, so it stays silent", 1, lesson.plays.size)
        assertEquals(AudioState.Idle, lesson.playing)
    }

    @Test
    fun dialogue_isSilentUntilTapped_atEitherSpeed() {
        open(aboutDialogue(id = "q1"))
        arrive("dialogue")
        assertEquals(0, lesson.plays.size)

        tap("Nghe chậm")
        assertEquals("Đang phát", spokenState("Nghe chậm"))
        assertEquals(null, spokenState("Nghe"))
        tap("Nghe chậm")
        assertEquals("a second tap stops it", AudioState.Idle, lesson.playing)
        tap("Nghe")

        assertEquals(listOf(slow("dialogue"), normal("dialogue")), lesson.plays)
    }

    /** What is said can be read too, so a missing recording does not stand in the way. */
    @Test
    fun dialogueWithoutItsFile_canBeAnswered() {
        open(aboutDialogue(id = "q1"))
        fail("dialogue")

        composeRule.onNodeWithText("Chưa tải được tiếng").assertExists()
        composeRule.option("Sai").performClick()
        press("Kiểm tra")

        assertEquals(AnswerFeedback.CORRECT, lesson.run.asking.feedback)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `LessonScreen_true-false_light` of the design, and the moments and kinds of question it does not draw. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TrueFalseScreenshotTest {
    private val wrong = judging(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE)

    @Test
    fun dialogue_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false_light.png") { StatementFrame(judging()) }
    }

    @Test
    fun dialogue_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false_dark.png") {
            StatementFrame(judging(), darkTheme = true)
        }
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun dialogue_small() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false_small.png") { StatementFrame(judging()) }
    }

    @Test
    fun wrongFinal_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false-wrong-final_light.png") {
            StatementFrame(wrong)
        }
    }

    @Test
    fun wrongFinal_dark() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false-wrong-final_dark.png") {
            StatementFrame(wrong, darkTheme = true)
        }
    }

    /** The answer is "Sai", so neither its mark nor the panel may say "Đúng". */
    @Test
    fun correct_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false-correct_light.png") {
            StatementFrame(judging(feedback = AnswerFeedback.CORRECT, answer = FALSE))
        }
    }

    /** Scrolled down to both answers. The marks go under them. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun wrongFinal_small() = runComposeUiTest {
        setContent { StatementFrame(wrong) }
        onNode(isSelectable() and hasText("Sai")).performScrollTo()
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_true-false-wrong-final_small.png")
    }

    /** Scrolled down to both answers, which go under each other. */
    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun wrongFinal_smallWithLargeText() = runComposeUiTest {
        setContent { StatementFrame(wrong, fontScale = 2f) }
        onNode(isSelectable() and hasText("False")).performScrollTo()
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_true-false-wrong-final_small-large-text.png")
    }

    @Test
    fun missingSound_light() {
        val audio = object : QuestionAudio {
            override fun stateOf(sound: Sound) = AudioButtonState.Failed

            override fun onTap(sound: Sound) = Unit
        }
        captureRoboImage("src/test/screenshots/LessonScreen_true-false-missing_light.png") {
            StatementFrame(judging(), audio = audio)
        }
    }

    @Test
    fun chineseStatement_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false-chinese_light.png") {
            StatementFrame(judging(aboutNothing().copy(statement = chineseStatement)))
        }
    }

    @Test
    fun listening_light() {
        captureRoboImage("src/test/screenshots/LessonScreen_true-false-listen_light.png") {
            StatementFrame(judging(aboutSound()))
        }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseSmallScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every kind of question on the smallest screen, also with the largest text of Android and the largest Chinese
 * characters of the app at once (spec lesson, KB-43).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class TrueFalseSmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(
        exercise: TrueFalseExercise = aboutDialogue(),
        feedback: AnswerFeedback? = null,
        answer: String? = null,
        fontScale: Float = 2f,
        hanziScale: Float = MAX_HANZI_SCALE,
    ) = composeRule.setContent {
        CompositionLocalProvider(LocalHanziScale provides hanziScale) {
            StatementFrame(judging(exercise, feedback, answer), fontScale = fontScale)
        }
    }

    private fun assertAllCanBeRead(vararg texts: String, button: String) {
        composeRule.assertNoTextIsCut()
        composeRule.assertNoWordIsBroken()
        texts.forEach { composeRule.onNode(hasText(it)).performScrollTo().assertIsDisplayed() }
        val main = composeRule.onNodeWithText(button).assertIsDisplayed()
        assertEquals(main.getUnclippedBoundsInRoot(), main.getBoundsInRoot())
        assertTrue(main.getUnclippedBoundsInRoot().height.value >= 52f)
    }

    private fun assertAnswersCanBeReached(vararg names: String) = names.forEach { name ->
        val option = composeRule.option(name).performScrollTo().assertIsDisplayed()
        assertEquals(option.getUnclippedBoundsInRoot(), option.getBoundsInRoot())
        assertTrue(option.getUnclippedBoundsInRoot().height.value >= 56f)
    }

    private fun assertButtonKeepsItsSize(name: String, size: Float) {
        val button = composeRule.onNodeWithContentDescription(name).performScrollTo().assertIsDisplayed()
        assertEquals(size, button.getBoundsInRoot().height.value, 0.5f)
        assertEquals(size, button.getBoundsInRoot().width.value, 0.5f)
    }

    private fun boundsOf(option: String) = composeRule.option(option).getUnclippedBoundsInRoot()

    /** Where the letters of [text] in [option] are drawn. Its box can be wider than they are. */
    private fun lettersOf(option: String, text: String): DpRect {
        val node = composeRule.onNode(
            hasText(text) and hasAnyAncestor(isSelectable() and hasAnyDescendant(hasText(option))),
            useUnmergedTree = true,
        )
        val results = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        val line = results.single()
        assertEquals("$text is on one line", 1, line.lineCount)
        val box = node.getUnclippedBoundsInRoot()
        return with(composeRule.density) {
            DpRect(box.left + line.getLineLeft(0).toDp(), box.top, box.left + line.getLineRight(0).toDp(), box.bottom)
        }
    }

    private fun assertMarkIsInTheMiddleUnder(option: String, mark: String) {
        val box = boundsOf(option)
        val word = lettersOf(option, option)
        val label = lettersOf(option, mark)
        assertTrue("$mark is under $option", label.top >= word.bottom)
        val middle = (box.left + box.right).value / 2
        assertEquals("the middle of $option", middle, (word.left + word.right).value / 2, 0.5f)
        val iconRight = label.right + Spacing.sm + Sizes.icon
        assertEquals("the middle of $mark and its icon", middle, (label.left + iconRight).value / 2, 0.5f)
        // The icon is higher than the label beside it.
        val markBottom = (label.top + label.bottom + Sizes.icon) / 2
        assertEquals("as much room above as below", (word.top - box.top).value, (box.bottom - markBottom).value, 0.5f)
    }

    private fun assertWordIsHalfwayDown(option: String) {
        val box = boundsOf(option)
        val word = lettersOf(option, option)
        assertEquals("$option", (word.top - box.top).value, (box.bottom - word.bottom).value, 0.5f)
    }

    @Test
    fun dialogue() {
        show()
        assertAllCanBeRead(ASKED, ANSWERED, STATEMENT, button = "Kiểm tra")
        assertAnswersCanBeReached("Đúng", "Sai")
        assertButtonKeepsItsSize("Nghe", 56f)
        assertButtonKeepsItsSize("Nghe chậm", 48f)
        assertEquals("side by side", boundsOf("Đúng").top, boundsOf("Sai").top)
    }

    /** At the normal size nothing of this question needs scrolling. */
    @Test
    fun dialogue_normalText() {
        show(fontScale = 1f, hanziScale = 1f)
        listOf(ASKED, ANSWERED, STATEMENT).forEach {
            val node = composeRule.onNode(hasText(it))
            assertEquals(it, node.getUnclippedBoundsInRoot(), node.getBoundsInRoot())
        }
        listOf("Đúng", "Sai").forEach {
            assertEquals(it, boundsOf(it), composeRule.option(it).getBoundsInRoot())
        }
    }

    /** The marks leave no room beside each other, so the answers go under each other. */
    @Test
    fun dialogue_wrongFinal() {
        show(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE)
        assertAllCanBeRead(ASKED, ANSWERED, MEANING_ASKED, MEANING_ANSWERED, STATEMENT, button = "Tiếp tục")
        assertAnswersCanBeReached("Đúng", "Sai")
        assertTrue("under each other", boundsOf("Sai").top >= boundsOf("Đúng").bottom)
        assertEquals("with the whole width", 328f, boundsOf("Đúng").width.value, 0.5f)
    }

    @Test
    fun dialogue_wrongFinal_normalText() {
        show(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE, fontScale = 1f, hanziScale = 1f)
        assertAllCanBeRead(ASKED, ANSWERED, MEANING_ASKED, MEANING_ANSWERED, STATEMENT, button = "Tiếp tục")
        assertEquals("side by side", boundsOf("Đúng").top, boundsOf("Sai").top)
        assertEquals(boundsOf("Đúng").bottom, boundsOf("Sai").bottom)
        assertMarkIsInTheMiddleUnder("Đúng", "Bạn chọn")
        assertWordIsHalfwayDown("Sai")
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_wrongFinal_normalText() {
        show(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE, fontScale = 1f, hanziScale = 1f)
        assertEquals("side by side", boundsOf("True").top, boundsOf("False").top)
        assertEquals(boundsOf("True").bottom, boundsOf("False").bottom)
        assertMarkIsInTheMiddleUnder("True", "Your answer")
        assertMarkIsInTheMiddleUnder("False", "Answer")
    }

    /** The screen of the design, with the text a little larger. */
    @Test
    @Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
    fun dialogue_wrongFinal_slightlyLargerText() {
        show(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE, fontScale = 1.15f, hanziScale = 1f)
        assertEquals("side by side", boundsOf("Đúng").top, boundsOf("Sai").top)
        assertEquals(boundsOf("Đúng").bottom, boundsOf("Sai").bottom)
        assertMarkIsInTheMiddleUnder("Đúng", "Bạn chọn")
        assertWordIsHalfwayDown("Sai")
    }

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english_wrongFinal() {
        show(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE)
        assertAllCanBeRead(ASKED, ANSWERED, MEANING_ASKED, STATEMENT, button = "Continue")
        assertAnswersCanBeReached("True", "False")
    }

    @Test
    fun chineseStatement_besideNoDialogue() {
        show(aboutNothing().copy(statement = chineseStatement))
        assertAllCanBeRead("他是学生。", button = "Kiểm tra")
        assertAnswersCanBeReached("Đúng", "Sai")
    }

    @Test
    fun listening() {
        show(aboutSound())
        assertAllCanBeRead(STATEMENT, button = "Kiểm tra")
        assertAnswersCanBeReached("Đúng", "Sai")
        assertButtonKeepsItsSize("Nghe", 140f)
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun dialogue_turned() {
        show()
        assertAllCanBeRead(ASKED, ANSWERED, STATEMENT, button = "Kiểm tra")
        assertAnswersCanBeReached("Đúng", "Sai")
        assertButtonKeepsItsSize("Nghe", 56f)
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun dialogue_turned_wrongFinal() {
        show(feedback = AnswerFeedback.WRONG_FINAL, answer = TRUE)
        assertAllCanBeRead(ASKED, ANSWERED, MEANING_ANSWERED, STATEMENT, button = "Tiếp tục")
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalseTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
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
class TrueFalseTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val taps = mutableListOf<Sound>()
    private var stateOf: (Sound) -> AudioButtonState? = { AudioButtonState.Idle }
    private val audio = object : QuestionAudio {
        override fun stateOf(sound: Sound) = stateOf.invoke(sound)

        override fun onTap(sound: Sound) {
            taps += sound
        }
    }

    /** Shows [exercise] and gives the way to go on to another moment of it. */
    private fun show(
        exercise: TrueFalseExercise = aboutDialogue(),
        pinyinShown: Boolean = true,
    ): (AnswerFeedback?, String?) -> Unit {
        val stage = mutableStateOf(judging(exercise))
        composeRule.setContent { StatementFrame(stage.value, audio = audio, pinyinShown = pinyinShown) }
        return { feedback, answer ->
            stage.value = judging(exercise, feedback, answer)
            composeRule.waitForIdle()
        }
    }

    /** The node a screen reader stops at for the turn that says [hanzi]. */
    private fun turn(hanzi: String) = composeRule.onNode(hasText(hanzi))

    private fun textsOf(hanzi: String) =
        turn(hanzi).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text }

    private fun boundsOf(text: String): DpRect =
        composeRule.onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun boundsOfButton(name: String): DpRect =
        composeRule.onNodeWithContentDescription(name).getUnclippedBoundsInRoot()

    private fun boundsOfOption(text: String): DpRect = composeRule.option(text).getUnclippedBoundsInRoot()

    @Test
    fun dialogue_showsTheTurnsTheStatementAndBothAnswers() {
        show()

        composeRule.onNodeWithText("Đọc hội thoại, câu dưới đúng hay sai?").assertIsDisplayed()
        turn(ASKED).assertIsDisplayed()
        turn(ANSWERED).assertIsDisplayed()
        composeRule.onNodeWithText(STATEMENT).assertIsDisplayed()
        composeRule.option("Đúng").performClick().assertIsSelected()
        composeRule.option("Sai").performClick().assertIsSelected()
        assertEquals("no answer yet", null, composeRule.everythingSaid().lines().find { "Đáp án" in it })
    }

    @Test
    fun aTurn_isReadAsOne_withItsSpeaker() {
        show()

        assertEquals(listOf("Người hỏi", ASKED), textsOf(ASKED))
        assertEquals(listOf("Người trả lời", ANSWERED), textsOf(ANSWERED))
        val sentence = turn(ASKED).fetchSemanticsNode().config[SemanticsProperties.Text].last()
        assertEquals(LocaleList("zh-Hans"), sentence.spanStyles.single().item.localeList)
    }

    @Test
    fun meanings_waitUntilTheQuestionIsOver() {
        val goOn = show()
        fun isSaid() = listOf(MEANING_ASKED, MEANING_ANSWERED).any { it in composeRule.everythingSaid() }

        assertFalse("while choosing", isSaid())
        goOn(AnswerFeedback.CORRECT, FALSE)
        assertEquals(listOf("Người hỏi", ASKED, MEANING_ASKED), textsOf(ASKED))
        assertEquals(listOf("Người trả lời", ANSWERED, MEANING_ANSWERED), textsOf(ANSWERED))
        goOn(null, null)
        assertFalse("at the next question", isSaid())
        goOn(AnswerFeedback.WRONG_FINAL, TRUE)
        assertEquals(listOf("Người hỏi", ASKED, MEANING_ASKED), textsOf(ASKED))
    }

    @Test
    fun aTurnWithoutMeaning_staysAsItIs() {
        val goOn = show(aboutDialogue(asked.copy(meaning = null), answered.copy(meaning = " ")))

        goOn(AnswerFeedback.CORRECT, FALSE)

        assertEquals(listOf("Người hỏi", ASKED), textsOf(ASKED))
        assertEquals(listOf("Người trả lời", ANSWERED), textsOf(ANSWERED))
    }

    @Test
    fun wrongAnswer_tellsTheRightOneAndWhy() {
        val goOn = show()

        goOn(AnswerFeedback.WRONG_FINAL, TRUE)

        composeRule.onNodeWithText("Chưa đúng. Đáp án: Sai").assertIsDisplayed()
        composeRule.onNodeWithText(WHY_FALSE).assertIsDisplayed()
        composeRule.onNode(hasText("Đúng") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNode(hasText("Sai") and hasText("Đáp án")).assertIsNotEnabled()
    }

    @Test
    fun aTrueStatement_isCalledTrue() {
        val goOn = show(aboutDialogue().copy(answer = true))

        goOn(AnswerFeedback.WRONG_FINAL, FALSE)

        composeRule.onNodeWithText("Chưa đúng. Đáp án: Đúng").assertIsDisplayed()
    }

    /** The chosen option is read as [texts], the panel opens with [title], and nothing but an answer says [nameOfTrue]. */
    private fun assertRightAnswerSays(vararg texts: String, title: String, nameOfTrue: String) {
        val option = composeRule.option(texts.first()).assertIsSelected().assertIsNotEnabled()
        assertEquals(texts.toList(), option.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
        val said = composeRule.everythingSaid().lines()
        assertEquals("the panel", 1, said.count { it == title })
        assertEquals("only the name of the answer", listOf(nameOfTrue), said.filter { nameOfTrue in it })
    }

    /** "Sai Đúng" would say the opposite of what the learner did. */
    @Test
    fun rightAnswer_whenItIsFalse_isNotCalledTrue() {
        val goOn = show()

        goOn(AnswerFeedback.CORRECT, FALSE)

        assertRightAnswerSays("Sai", "Đáp án", title = "Chính xác", nameOfTrue = "Đúng")
    }

    @Test
    fun rightAnswer_whenItIsTrue_isNotCalledTrueTwice() {
        val goOn = show(aboutDialogue().copy(answer = true))

        goOn(AnswerFeedback.CORRECT, TRUE)

        assertRightAnswerSays("Đúng", "Đáp án", title = "Chính xác", nameOfTrue = "Đúng")
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun rightAnswer_inEnglish_isCalledTheAnswer() {
        val goOn = show()

        goOn(AnswerFeedback.CORRECT, FALSE)

        assertRightAnswerSays("False", "Answer", title = "Correct", nameOfTrue = "True")
    }

    @Test
    fun dialogue_canBeHeardAtTwoSpeeds() {
        show()

        composeRule.onNodeWithContentDescription("Nghe").performClick()
        composeRule.onNodeWithContentDescription("Nghe chậm").performClick()

        assertEquals(listOf(Sound(audioOf("dialogue")), Sound(audioOf("dialogue"), slow = true)), taps)
    }

    @Test
    fun slowButton_saysItsNameOnce_andWhatItIsDoing() {
        stateOf = { if (it.slow) AudioButtonState.Playing else AudioButtonState.Idle }
        show()

        val slow = composeRule.onNodeWithContentDescription("Nghe chậm").fetchSemanticsNode().config
        assertEquals(listOf("Nghe chậm"), slow[SemanticsProperties.ContentDescription])
        assertEquals("Đang phát", slow[SemanticsProperties.StateDescription])
    }

    @Test
    fun loadingSound_takesNoTaps() {
        stateOf = { AudioButtonState.Loading }
        composeRule.mainClock.autoAdvance = false
        show()
        composeRule.mainClock.advanceTimeBy(500)

        composeRule.onNodeWithContentDescription("Nghe").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Nghe chậm").assertIsNotEnabled()
    }

    @Test
    fun missingSound_isSaidOnceInWords_andLoadsAgain() {
        stateOf = { AudioButtonState.Failed }
        show()

        composeRule.onNodeWithText("Chưa tải được tiếng").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Thử lại, Nghe chậm").performClick()

        assertEquals(listOf(Sound(audioOf("dialogue"), slow = true)), taps)
    }

    /** The two speeds are two files to play, so one can break without the other. */
    @Test
    fun missingSlowSound_isSaidToo() {
        stateOf = { if (it.slow) AudioButtonState.Failed else AudioButtonState.Idle }
        show()

        composeRule.onNodeWithText("Chưa tải được tiếng").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nghe").assertIsDisplayed()
    }

    /** Nothing to offer, so no empty card either: the turns alone are in the middle. */
    @Test
    fun soundThatIsNotOffered_leavesNoRow() {
        stateOf = { null }
        show()

        val title = boundsOf("Đọc hội thoại, câu dưới đúng hay sai?")
        val above = turn(ASKED).getUnclippedBoundsInRoot().top - title.bottom
        val below = boundsOf(STATEMENT).top - turn(ANSWERED).getUnclippedBoundsInRoot().bottom
        assertEquals(above.value, below.value, 1f)
    }

    /** A screen reader then counts them: "1 of 2". */
    @Test
    fun answers_areOneGroup() {
        show()

        val isGroup = SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)
        composeRule.onAllNodes(isSelectable() and hasParent(isGroup)).assertCountEquals(2)
    }

    @Test
    fun dialogueWithoutSound_hasNoButtons() {
        show(aboutDialogue().copy(context = TrueFalseContext(audio = null, lines = listOf(asked, answered))))

        turn(ASKED).assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("Nghe", substring = true).fetchSemanticsNodes()
            .let { assertEquals(0, it.size) }
    }

    @Test
    fun pinyin_followsTheSwitch() {
        show(aboutDialogue().copy(statement = chineseStatement), pinyinShown = false)

        turn(ASKED).assertIsDisplayed()
        listOf("nǐ", "xué", "tā").forEach {
            composeRule.onNodeWithText(it, useUnmergedTree = true).assertDoesNotExist()
        }
    }

    @Test
    fun pinyin_isAboveEveryCharacter() {
        show(aboutDialogue().copy(statement = chineseStatement))

        listOf("nǐ", "wǒ", "tā").forEach { composeRule.onNodeWithText(it, useUnmergedTree = true).assertExists() }
        val reading = boundsOf("nǐ")
        val character = boundsOf("你")
        assertTrue(reading.bottom <= character.top)
        val off = (reading.left + reading.right - character.left - character.right) / 2
        assertEquals("in the middle", 0f, off.value, 0.5f)
    }

    @Test
    fun chineseStatement_isOneChineseSentence() {
        show(aboutNothing().copy(statement = chineseStatement))

        val text = composeRule.onNodeWithText("他是学生。").assertIsDisplayed()
            .fetchSemanticsNode().config[SemanticsProperties.Text].single()
        assertEquals(LocaleList("zh-Hans"), text.spanStyles.single().item.localeList)
        // hanziMedium of the design: larger than a turn of the dialogue.
        assertEquals(36f, boundsOf("他").height.value, 1f)
    }

    @Test
    fun chineseInsideAVietnameseStatement_isReadAsChinese() {
        show(aboutNothing().copy(statement = Statement.Vietnamese("学生 là giáo viên.")))

        val text = composeRule.onNodeWithText("学生 là giáo viên.")
            .fetchSemanticsNode().config[SemanticsProperties.Text].single()
        val chinese = text.spanStyles.single { it.item.localeList == LocaleList("zh-Hans") }
        assertEquals("学生", text.text.substring(chinese.start, chinese.end))
    }

    /** A lesson may name a word it does not have, or write it in another way than the word itself. */
    @Test
    fun aTokenWithoutItsWord_stillShows() {
        val line = DialogueLine("A", tokensOf("你", "买", "书") + tokensOf("老师").map { it.copy(text = "老") }, null)

        show(aboutDialogue(line))

        turn("你买书老").assertIsDisplayed()
        composeRule.onNodeWithText("lǎo", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun title_saysWhatToDo() {
        val stage = mutableStateOf(judging())
        composeRule.setContent { StatementFrame(stage.value, audio = audio) }

        mapOf(
            aboutNothing() to "Câu này đúng hay sai?",
            aboutSound() to "Nghe rồi cho biết câu dưới đúng hay sai",
            aboutDialogue(asked.copy(speaker = null)) to "Đọc đoạn này, câu dưới đúng hay sai?",
            aboutDialogue(asked.copy(speaker = "")) to "Đọc đoạn này, câu dưới đúng hay sai?",
            aboutDialogue(asked.copy(speaker = null), answered) to "Đọc hội thoại, câu dưới đúng hay sai?",
        ).forEach { (exercise, title) ->
            stage.value = judging(exercise)
            composeRule.onNodeWithText(title).assertIsDisplayed()
        }
    }

    @Test
    fun withoutDialogue_onlyTheStatementAndBothAnswersShow() {
        show(aboutNothing())

        composeRule.onNodeWithText(STATEMENT).assertIsDisplayed()
        composeRule.option("Đúng").assertIsDisplayed()
        composeRule.option("Sai").assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("Nghe", substring = true).fetchSemanticsNodes()
            .let { assertEquals(0, it.size) }
        assertTrue("nothing Chinese", "你" !in composeRule.everythingSaid())
    }

    @Test
    fun listening_hasTheLargeButtonAndTheSlowOne() {
        show(aboutSound())

        assertEquals(140f, boundsOfButton("Nghe").width.value, 0.5f)
        composeRule.onNodeWithContentDescription("Nghe chậm").performClick()

        assertEquals(listOf(Sound(audioOf("dialogue"), slow = true)), taps)
    }

    /** Numbers of `LessonScreen_true-false_light.md`. */
    @Test
    fun dialogue_standsWhereTheDesignHasIt() {
        show()

        val first = boundsOf("Người hỏi")
        assertEquals("past the face, in the bubble", 88f, first.left.value, 0.5f)
        // 16 in the design. Compose never makes a line lower than its font, which is 1.28 times 13.
        assertEquals(16.64f, first.height.value, 0.1f)
        val reply = turn(ANSWERED).getUnclippedBoundsInRoot()
        assertEquals(80f, reply.height.value, 1f)
        assertEquals("at the right edge", 395f, reply.right.value, 0.5f)
        assertTrue("away from the left edge", boundsOf("Người trả lời").left.value > 120f)
        assertEquals("12 between turns", 12f, (reply.top - turn(ASKED).getUnclippedBoundsInRoot().bottom).value, 0.5f)
        val normal = boundsOfButton("Nghe")
        assertEquals("16 and the padding of the card", 24f, (normal.top - reply.bottom).value, 0.5f)
        assertEquals(24f, normal.left.value, 0.5f)
        assertEquals(56f, normal.width.value, 0.5f)
        val slow = boundsOfButton("Nghe chậm")
        assertEquals(387f, slow.right.value, 0.5f)
        assertEquals(48f, slow.height.value, 0.5f)
        assertEquals(48f, slow.width.value, 0.5f)
    }

    @Test
    fun answers_standSideBySideAtTheBottom() {
        show()

        val yes = boundsOfOption("Đúng")
        val no = boundsOfOption("Sai")
        assertEquals(16f, yes.left.value, 0.5f)
        assertEquals(185.5f, yes.width.value, 0.5f)
        assertEquals(185.5f, no.width.value, 0.5f)
        assertEquals(8f, (no.left - yes.right).value, 0.5f)
        assertEquals(yes.top, no.top)
        assertEquals(56f, yes.height.value, 0.5f)
        val word = composeRule.onNodeWithText("Đúng", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("its box is as wide as the option", yes.width.value - 34f, word.width.value, 0.5f)
        val button = composeRule.onNodeWithText("Kiểm tra").getUnclippedBoundsInRoot()
        assertEquals("near the button", 24f, (button.top - yes.bottom).value, 1f)
        val statement = boundsOf(STATEMENT)
        assertEquals(16f, (yes.top - statement.bottom).value, 0.5f)
        // The dialogue and its sound are one part, in the middle of the room between the title and the statement.
        val title = boundsOf("Đọc hội thoại, câu dưới đúng hay sai?")
        val above = turn(ASKED).getUnclippedBoundsInRoot().top - title.bottom
        val below = statement.top - boundsOfButton("Nghe").bottom
        assertEquals("in the middle", above.value, below.value - 8f, 1f)
    }

    @Test
    fun withoutDialogue_theStatementIsInTheMiddle() {
        show(aboutNothing())

        val statement = boundsOf(STATEMENT)
        val above = statement.top - boundsOf("Câu này đúng hay sai?").bottom
        val below = boundsOfOption("Đúng").top - statement.bottom
        assertEquals(above.value, below.value, 1f)
        assertTrue(above.value > 100f)
    }

    /** In English "Your answer" needs a line of its own, so that option grows; the other one grows with it. */
    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun answers_staySideBySideAndEquallyHigh() {
        val goOn = show()

        goOn(AnswerFeedback.WRONG_FINAL, FALSE)

        val yes = boundsOfOption("True")
        val no = boundsOfOption("False")
        assertEquals(yes.top, no.top)
        assertEquals(yes.bottom, no.bottom)
        assertTrue("grown to ${yes.height}", yes.height.value > 60f)
        composeRule.assertNoTextIsCut()
    }

    @Test
    fun speakers_keepTheirSides() {
        val lines = listOf("甲", "乙", "甲", "丙").mapIndexed { index, name ->
            DialogueLine(name, tokensOf("你".repeat(index + 1)), null)
        }
        show(aboutDialogue(*lines.toTypedArray()))

        val first = composeRule.placesOf("甲")
        assertEquals(2, first.size)
        assertEquals("the same person on the same side", first[0].second.left, first[1].second.left, 0.5f)
        assertTrue("the second one at the right", boundsOf("乙").left.value > 200f)
        assertEquals("a third one at the left again", first[0].second.left / 3, boundsOf("丙").left.value, 0.5f)
    }

    /** Nobody speaks in a text to read, so there is no face either. */
    @Test
    fun aTextWithoutSpeaker_hasNoFace() {
        show(aboutDialogue(asked.copy(speaker = null)))

        assertEquals(listOf(ASKED), textsOf(ASKED))
        // The edge of the screen and the padding of the bubble, then half of what is left of 32 beside the character.
        assertTrue("${boundsOf("你").left}", boundsOf("你").left.value < 48f)
    }

    /** The bubble grows with a long sentence, up to the edge of the screen, and its words stay whole. */
    @Test
    fun aLongTurn_breaksBetweenWords() {
        val long = tokensOf("你", "是", "老师", "吗", "？", "我", "是", "他", "老师", "，", "你", "是", "学生", "。")
        show(aboutDialogue(asked.copy(tokens = long), answered.copy(tokens = long)))

        mapOf("老师" to 4, "学生" to 2).forEach { (word, times) ->
            val places = composeRule.placesOf(word).chunked(2)
            assertEquals(times, places.size)
            places.forEach { (first, second) ->
                assertEquals(word, first.first + second.first)
                assertEquals("$word is on one line", first.second.bottom, second.second.bottom, 0.5f)
            }
        }
        composeRule.assertNoTextIsCut()
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.height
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

    /** As wide as it wants to be, an option has its mark beside it. */
    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun widestOption_hasRoomForItsMark() {
        composeRule.setOnGround {
            AnswerOption("False", AnswerState.Wrong, {}, Modifier.width(IntrinsicSize.Max).testTag("option"))
        }

        assertEquals(56f, composeRule.onNodeWithTag("option").getUnclippedBoundsInRoot().height.value, 0.5f)
    }

    /** Two short answers can stand side by side. The one without a mark is as high as the other one needs. */
    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun optionsInARow_canShareTheirHeight() {
        composeRule.setOnGround {
            listOf(AnswerState.Default, AnswerState.Solution, AnswerState.Wrong).forEach {
                Row(Modifier.width(360.dp).height(IntrinsicSize.Min)) {
                    AnswerOption("False", it, {}, Modifier.weight(1f).fillMaxHeight().testTag(it.name))
                    AnswerOption("True", AnswerState.Faded, {}, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }

        // Only "Your answer" has no room beside the word, so it goes under it.
        mapOf("Default" to 56f, "Solution" to 56f, "Wrong" to 72f).forEach { (tag, height) ->
            composeRule.onNodeWithTag(tag).assertSize(width = 180f, height = height)
        }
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

**Khung cho commit test.** Ba file Kotlin và hai file chữ. `TrueFalse.kt` có nội dung rỗng và module Hilt; `AudioRow.kt`, `DialogueTurn.kt` chỉ có chữ ký; hai file chữ đã là bản cuối. Khung đã qua `ktlintCheck`.

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/AudioRow.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.assets.AssetPath

/** One recording to hear at normal speed or slowly, with the sound wave between the two buttons. */
@Composable
internal fun AudioRow(audio: QuestionAudio, file: AssetPath, modifier: Modifier = Modifier) = Spacer(modifier)

/** A still picture of sound. The bars of the part that was [played], from 0 to 1, have another color. */
@Composable
internal fun Waveform(played: Float, modifier: Modifier = Modifier) = Spacer(modifier)
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/DialogueTurn.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece

/** What one person says in a dialogue. */
@Composable
internal fun DialogueTurn(
    pieces: List<SentencePiece>,
    speaker: String?,
    isReply: Boolean,
    meaning: String?,
    showPinyin: Boolean,
    modifier: Modifier = Modifier,
) = Spacer(modifier)
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/TrueFalse.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject

/** Is a statement true, often about a short dialogue above it (spec lesson, KB-18). */
internal class TrueFalse @Inject constructor() : ExerciseType<TrueFalseExercise> {
    override val type = ExerciseTypes.TRUE_FALSE

    @Composable
    override fun Content(question: Question<TrueFalseExercise>) = Unit
}

@Module
@InstallIn(SingletonComponent::class)
internal interface TrueFalseModule {
    @Binds
    @IntoSet
    fun trueFalse(type: TrueFalse): ExerciseType<*>
}
```

`core/exercise/src/main/res/values-vi/strings_true_false.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_true_false_title">Đọc hội thoại, câu dưới đúng hay sai?</string>
    <string name="exercise_true_false_passage_title">Đọc đoạn này, câu dưới đúng hay sai?</string>
    <string name="exercise_true_false_listen_title">Nghe rồi cho biết câu dưới đúng hay sai</string>
    <string name="exercise_true_false_statement_title">Câu này đúng hay sai?</string>
    <string name="exercise_answer_true">Đúng</string>
    <string name="exercise_answer_false">Sai</string>
    <string name="exercise_true_false_correct">Chính xác</string>
</resources>
```

`core/exercise/src/main/res/values/strings_true_false.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_true_false_title">Read the dialogue. Is the statement true or false?</string>
    <string name="exercise_true_false_passage_title">Read the text. Is the statement true or false?</string>
    <string name="exercise_true_false_listen_title">Listen. Is the statement true or false?</string>
    <string name="exercise_true_false_statement_title">Is this statement true or false?</string>
    <string name="exercise_answer_true">True</string>
    <string name="exercise_answer_false">False</string>
    <string name="exercise_true_false_correct">Correct</string>
</resources>
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên `b478376`. Bảng dưới là số của lượt chạy cuối, sau khi sửa C1 và S1: mọi lệnh và mọi đột biến đều chạy lại trên code cuối.
- **Phải chạy lại:** mục 4 theo đúng thứ tự khi làm task.
- **Chưa kiểm:** ảnh vẽ trên CI Linux; TalkBack và tiếng thật; R8 với dạng bài thật. Bản release qua được, nhưng `mapping.txt` không có lớp nào của `core.exercise`: chưa màn nào dùng module nên R8 bỏ hết. Bản release này không chứng minh gì về dạng bài.

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| `:core:designsystem:testDebugUnitTest :core:exercise:testDebugUnitTest` | Khung, trước khi có code | 538 test, 58 đỏ (2 và 56). Biên dịch qua |
| `:core:designsystem:ktlintCheck :core:exercise:ktlintCheck` | Khung, rồi code cuối | Qua |
| `testDebugUnitTest`, `verifyRoborazziDebug` của hai module | Code cuối | 270 và 268 test, 0 đỏ; ảnh khớp. Ghi lại ảnh không đổi byte nào |
| `scripts/check.sh` | Code cuối, đã commit trong bản sao | Qua: cả repo 3333 test, 0 lỗi, 182 ảnh |
| `:app:assembleStagingRelease` | Code cuối | Qua; xem "Chưa kiểm" |
| `:app:hiltJavaCompileStagingDebug`, `:app` phụ thuộc tạm `:core:exercise` và một `@EntryPoint` lấy `ExerciseTypeRegistry` | Code cuối | Qua; code sinh ra có `ImmutableSet.<ExerciseType<?>>of(new ChooseMeaning(), new TrueFalse())`. Đã gỡ |
| `DesignCompare.java`, như mục 4 | Ảnh của code cuối | `LessonScreen_true-false_light` khác 3,9% điểm ảnh, chỉ ở các chỗ của mục 3.1, viền chữ, thanh trạng thái và vạch điều hướng. Sáu ảnh của T-014 như cũ |
| Xem ảnh | 11 ảnh của code cuối | Phiên chính đã xem 9 ảnh của bản thử trước ngày 2027-01-02; 8 ảnh trong đó không đổi byte nào. Ba ảnh mới hay đổi (`LessonScreen_true-false-correct_light`, `LessonScreen_true-false-wrong-final_small`, `LessonScreen_true-false-wrong-final_small-large-text`) đã mở xem khi chạy thử, chờ người duyệt xem |
| 71 đột biến của mục 4 | Code cuối | Cả 71 có test đỏ, không lỗi biên dịch: 66 có câu khẳng định bắt, 5 chỉ có ảnh chuẩn bắt |

**Tương phản.** Pinyin 12 sp trên bong bóng bên phải, thanh 1 tới 5: bản sáng 4,88 / 5,11 / 5,31 / 5,21 / 5,72; bản tối 6,38 / 6,72 / 5,39 / 5,42 / 5,50. Bong bóng bên trái từ 6,15. Đều qua 4,5:1. Số tính từ mã màu, không đo trên ảnh.

**Lỗi tìm ra khi chạy thử.** Cả hai do rà soát độc lập thấy trên ảnh của bản thử trước; test viết trước, đỏ trên code của bản đó, xanh sau khi sửa (cách sửa ở mục 3.1):

- **C1, chặn:** chọn đúng đáp án "Sai" thì lựa chọn đọc "Sai, Đúng" và bảng mở bằng "Đúng", ngược nghĩa. Không test nào của bản trước đọc nhãn ở trạng thái trả lời đúng của dạng này, và không ảnh nào chụp trạng thái đó. Ba test `rightAnswer_...` của `TrueFalseTest` và ảnh `LessonScreen_true-false-correct_light.png` giữ chỗ này.
- **S1:** nhãn rơi xuống dưới chữ thì nằm sát trái trong khi chữ căn giữa. Tâm nhãn lệch tâm lựa chọn 17 dp ở 360 (vi), 7,5 dp ở 360 (en), 25 dp ở 411 chữ 115%. Ba test ở dòng "Nhãn kết quả nằm dưới chữ" của bảng mục 4 giữ chỗ này, tới 0,5 dp.
- Ảnh `LessonScreen_true-false-wrong-final_small-large-text.png` của bản trước chụp đầu câu nên không thấy lựa chọn nào. Test chụp giờ cuộn tới hai lựa chọn.

**Số trong test đã chỉnh khi có code thật:**

- Mã ngôn ngữ của chữ Hán là `zh-Hans`, không phải `zh-CN`: app dùng `HanziLocale`, mọi test cũ cũng so `zh-Hans`.
- Dòng tên người nói cao 16,64 thay vì 16: Compose không cho dòng thấp hơn font (1,28 x 13). Sai số của test siết từ 0,5 còn 0,1.
- Lựa chọn "Wrong" trong `optionsInARow_canShareTheirHeight` cao 72: chữ 24, cách 4, nhãn 24 (cao bằng biểu tượng), đệm 2 x (8 + 2).

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Hai module core |
| B. Độ rõ của yêu cầu | 1 | Spec rõ; AI tự quyết bên của người nói và các trạng thái không có ảnh thiết kế |
| C. Khả năng kiểm chứng tự động | 2 | Mọi tiêu chí có test, nhưng trình đọc thật và R8 phải chờ T-020 |
| D. Ảnh hưởng chéo | 2 | Sửa `AnswerOption.kt`, `QuestionParts.kt`, `QuestionAudio.kt` mà T-014 và T-013 cũng dùng; sửa `ExerciseType.kt`, `FeedbackPanel.kt` mà mọi dạng bài dùng |
| E. Độ mới của kỹ thuật | 1 | Cùng mẫu với T-014; phần bố cục riêng đã chạy thử |
| **Tổng** | 9 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `AnswerOption.kt` và `AnswerOptionTest.kt` của `:core:designsystem`; `ExerciseType.kt`, `FeedbackPanel.kt`, `QuestionParts.kt`, `QuestionAudio.kt`, `FrameFixture.kt` của `:core:exercise`.
- **T-014** đã merge (mục 1).
- **T-022 chạy trước T-013.** Plan T-013 dựng trên code của T-022 (`depends_on` của ticket T-013 đã ghi T-022), nên hai task không chạy song song: T-022 merge xong, phiên T-013 mới so bảng mã của plan mình rồi bắt đầu. T-022 merge khác plan này thì T-013 phải ghép lại.

**Cho ticket sau:**

- T-013: muốn một nút nghe chỉ có hình, không có nền riêng thì dùng `SoundIconButton`; muốn vẽ lựa chọn theo bố cục khác hàng dọc thì dùng `QuestionOption`.
- Dạng bài sau này có lựa chọn tên "Đúng", hay có chữ lựa chọn căn giữa: đặt `correctTitle` của `ExerciseType`, `correctLabel` và `markAlignmentUnder` của `QuestionOption`, như `TrueFalse`. Dạng khác không đặt gì.
- T-015, người soạn nội dung: `speaker` hiện đúng như dữ liệu ghi. Bài mẫu của hợp đồng ghi "A", "B"; muốn người học thấy "Người hỏi" như thiết kế thì dữ liệu phải ghi như vậy. Người nói đầu tiên đứng bên trái. Một người phải ghi cùng một tên ở mọi lượt, không thì đổi bên.
- T-020: **kiểm lại R8.** Khi `:app` mở được màn bài học, chạy `:app:assembleStagingRelease`, tìm `core.exercise.question.TrueFalse` trong `app/build/outputs/mapping/stagingRelease/mapping.txt`, rồi mở bản release trên máy và làm một câu đúng sai.
- T-020: kiểm trên máy thật với TalkBack: mỗi lượt thoại đọc tên, câu, rồi nghĩa; tên đọc bằng giọng tiếng Việt, câu bằng giọng tiếng Trung; hai lựa chọn đọc là một nhóm; nút chậm chỉ đọc tên một lần.
- T-017: script so ảnh với thiết kế không thấy ảnh của `:core:exercise`; dùng lệnh `DesignCompare.java` ở mục 4.

## 7. Điều kiện dừng riêng

- T-014 đã bị trả lại khỏi nhánh chính: dừng, không tự đưa code của T-014 vào.
- Nhánh chính đã đổi một file "Sửa" của mục 3.2, và không ghép được mà giữ nguyên cả hai phần, nhất là cách `AnswerOption` giữ từ nguyên một dòng của T-014: dừng.
- Một ảnh chuẩn có sẵn đổi mà không phải do nhiễu vẽ: dừng.
- Nghĩa của lượt thoại chỉ giấu được bằng cách nới câu kiểm của `meanings_waitUntilTheQuestionIsOver`: dừng.

## 8. Câu hỏi cho người duyệt

1. Tên người nói hiện đúng dữ liệu. Duyệt không? Đề xuất: đồng ý. App đổi "A" thành "Người hỏi" là đoán vai.
2. Người nói xếp trái, phải theo thứ tự xuất hiện. Đề xuất: đồng ý. Khớp ảnh thiết kế, và một người luôn ở một bên.
3. Mặt người nói là một biểu tượng chung. Đề xuất: đồng ý, tới khi hợp đồng dữ liệu có ảnh người nói.
4. Sóng âm đổi màu cả hàng khi đang phát, không chạy theo tiếng. Đề xuất: đồng ý. Muốn chạy theo tiếng thì `:core:audio` phải báo vị trí đang phát, là ticket khác.
5. Đoạn có chữ thì tiếng không tự phát; chỉ câu không có chữ mới tự phát một lần. Đề xuất: đồng ý, theo T-021.
6. Với chữ rất lớn, bố cục hai lựa chọn đổi giữa chừng: lúc đang chọn thì cạnh nhau, tới khi có nhãn kết quả thì chuyển sang xếp dọc, vì nhãn cần rộng hơn nửa màn. Ví dụ 360 x 640, chữ 200%: `TrueFalseSmallScreenTest.dialogue` thấy cạnh nhau, `TrueFalseSmallScreenTest.dialogue_wrongFinal` thấy xếp dọc. Thiết kế không vẽ trường hợp này. Đề xuất: đồng ý. Lúc đổi thì câu đã khóa nên không chạm nhầm được; cách khác là xếp dọc ngay từ đầu, hai lựa chọn khi đó tốn thêm một hàng trên màn thấp.
7. **`scripts/plan-check.py` không kiểm phần ảnh thiết kế của plan này.** Quy tắc 4 của nó chỉ chạy khi plan nhắc tên script shell so ảnh, và khi chạy thì chỉ nhận ảnh chuẩn ở `feature/lesson/src/test/screenshots/`. Ảnh `LessonScreen_true-false_light` nằm ở `core/exercise/src/test/screenshots/`, nên quy tắc sẽ báo thiếu dù ảnh có thật. Plan không nhắc tên script đó, nên "plan-check qua" không nói gì về ảnh này. Ảnh được kiểm bằng: screenshot test cùng tên trong `:core:exercise` (`verifyRoborazziDebug`, chạy trong `check.sh` và CI); lệnh `DesignCompare.java` ở mục 4, tỉ lệ ở mục 4.1; và người duyệt mở cặp ảnh. Đồng ý cách kiểm này không? Đề xuất: đồng ý.
8. Trả lời đúng ở dạng này: lựa chọn ghi "Đáp án" kèm dấu tích, bảng mở bằng "Chính xác", khác các dạng còn lại (đều ghi "Đúng"). Đề xuất: đồng ý. Giữ "Đúng" thì chọn đúng đáp án "Sai" sẽ đọc thành "Sai, Đúng". Chữ đã có trong `design/README.md`, mục 2.1.
9. Nhãn kết quả nằm dưới chữ thì căn giữa, chỉ ở dạng này. Các dạng khác vẫn căn trái, như chữ lựa chọn của chúng. Đề xuất: đồng ý.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Hai lượt rà soát độc lập, ghi ở `docs/runs/RUN-20270102-07.md`, mục 1. Các câu ở mục 8: theo đề xuất. Câu 7: đồng ý; người rà soát đã tự đối chiếu ảnh thiết kế `LessonScreen_true-false_light` với mục 3.2 và với test cùng tên, thay cho quy tắc 4 của `plan-check.py`; chỗ hở của script đã báo dev. Ba ảnh mới hay đổi ở mục 4.1 đã được phiên chính và người rà soát mở xem.

## 10. Nhật ký thực hiện
