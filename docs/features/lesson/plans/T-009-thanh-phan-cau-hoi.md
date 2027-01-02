---
ticket: T-009
title: Thành phần của màn câu hỏi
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

# PLAN T-009: THÀNH PHẦN CỦA MÀN CÂU HỎI

## 1. Tóm tắt

Thêm vào `:core:designsystem` bảy thành phần không có phần xử lý: `LessonTopBar`, `TopBar`, `AudioButton`, `AnswerOption`, `BottomSheetPanel`, `StatusBadge`, `HanVietNote`, kèm ba trang catalog và chữ Anh, Việt. Toàn bộ code và test nằm trong plan, đã chạy thử trên code T-008 ở commit `ed2721a` (mục 4.1). Kiểm bằng test đo cỡ, vị trí, màu điểm ảnh, ngữ nghĩa, và bảy ảnh chuẩn mới.

## 2. Hiểu yêu cầu

Plan viết theo trạng thái sau khi T-007 và T-008 đã merge. Ticket thuộc lát 0, không trọn kịch bản nào; tiêu chí lấy từ định nghĩa hoàn thành của ticket và phần liên quan của KB-3, KB-4, KB-43:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| DOD-1 | Mỗi thành phần có trang catalog sáng và tối, đủ trạng thái, có test vừa khung | Ba trang theo quy tắc ba file của plan T-007, mục 3.1 |
| DOD-2 | Khung 360 x 640, chữ 200%: nút của bảng phản hồi không bị che | Nút hiện đủ và bấm được, trước và sau khi cuộn nội dung; thêm một ca xoay ngang 640 x 360 |
| DOD-3 | Trình đọc màn hình đọc được nhãn và trạng thái của từng thành phần | Tên, vai trò, trạng thái trong cây ngữ nghĩa |
| KB-43 | Phân biệt đúng sai thì luôn có dấu hay chữ đi kèm màu | Lựa chọn có kết quả luôn có một từ và dấu tích hay dấu chéo |
| KB-43 | Chữ 200% không bị cắt hay đè; xoay ngang thì nút chính vẫn bấm được | Áp cho từng thành phần, chưa phải cả màn |
| KB-3 | Hán Việt lệch nghĩa có dòng cảnh báo; cùng nghĩa thì chỉ hiện âm | Hai dạng của `HanVietNote` |
| KB-3 | Câu có từ hai từ trở lên có âm Hán Việt thì mỗi phần ghi rõ là của từ nào, bằng chữ Hán | `HanVietNote` có tham số `word`, hiện chữ Hán sau nhãn. Nơi gọi (T-012) quyết định khi nào truyền |
| KB-4 | Không có lời giải thích riêng thì bảng không để trống chỗ | `body = null` thì bảng thấp đi, không còn khoảng trống |

Thiết kế tham chiếu: `features/lesson/design/context/components.md`, mục 4, phần của bảy thành phần; `LessonScreen_correct_light.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_light.md` cùng thư mục; `features/lesson/design/README.md`, mục 2.1, 3 và 6. Ticket không vẽ màn nào.

ADR liên quan: ADR-0008, ADR-0020, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write. Gốc Kotlin: `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/`. Mọi cỡ, màu, kiểu chữ lấy từ token của T-007 và `HanziText` của T-008; không thêm token.

**Quyết định đã chọn.**

- `AnswerState` có sáu giá trị. `Correct` là đã chọn và đúng, ghi "Đúng". `Solution` là đáp án nhưng người học không chọn, ghi "Đáp án". Hai trạng thái cùng màu, khác chữ. `Wrong` ghi "Bạn chọn" kèm dấu chéo. Dấu chéo có nhãn đọc "Chưa đúng", vì "Bạn chọn" không nói là sai: ở câu đúng hay sai, ô "Đúng" bị chọn nhầm mà chỉ đọc "Đúng, Bạn chọn" thì hiểu ngược. Trạng thái đang chọn vẫn giữ riêng.
- Viền của `AnswerOption` cộng thêm vào đệm, như `AppChip`, vì thiết kế cộng viền ra ngoài đệm còn Compose vẽ viền vào trong.
- `AnswerOption` chỉ nhận chạm ở `Default` và `Selected`. Khi bảng phản hồi mở, nơi gọi truyền `enabled = false`; hình không đổi.
- Loa đang phát: biểu tượng `ic_stop_fill`, trạng thái "Đang phát". Trạng thái chờ tải không thuộc ticket này, T-021 lo.
- Loa lỗi tải, thiết kế không vẽ: nền `surface`, viền `outline`, biểu tượng `ic_replay`. Không dùng đỏ vì dễ hiểu nhầm là trả lời sai. Trình đọc màn hình đọc "Thử lại" (đã chốt ở plan T-007, mục 8), rồi tên riêng của loa, kèm trạng thái "Chưa tải được tiếng". Thẻ câu có loa thường và loa chậm cùng lỗi thì hai nút đọc khác nhau: "Thử lại, Nghe" và "Thử lại, Nghe chậm".
- Hán Việt cùng nghĩa, thiết kế không vẽ: nền `surfaceVariant`, nhãn "Hán Việt", không có biểu tượng cảnh báo. `note` là câu ghi chú tùy chọn (spec, mục 9).
- `HanVietNote` nhận `word`, chữ Hán của từ, mặc định `null`. Có `word` thì nhãn thành "Hán Việt: 老师" hay "Hán Việt lệch nghĩa: 东西", phần chữ Hán mang phông và ngôn ngữ zh. Không có thì hình như thiết kế. Tham số này thêm sau rà soát của plan, theo tiêu chí mới của KB-3 (spec, ngày 2027-01-02).
- Chữ Hán của `word` giữ cỡ 16 của `hanziInline`, và nhãn có `word` dùng chiều cao dòng 20 của `hanziInline` thay cho 16 của `labelMedium`. Thiết kế cũng đặt `hanziInline` trong dòng `labelMedium` và dòng cao thành 21 ("小明 đang nói", `LessonScreen_dialogue-partner-turn_light.md`). Đã dựng ảnh tạm ở 360 dp, chữ 100% và 200%, tiếng Anh và tiếng Việt, cả hai dạng, để so: giữ dòng 16 thì hai dòng chạm nhau; cho chữ Hán nhỏ bằng nhãn (13) thì hai dòng chỉ cách khoảng 1 dp và chữ Hán khó đọc hơn. Nhãn một dòng có `word` vì thế cao 20 thay vì 16. Nhãn không có `word` không đổi.
- Tiêu đề của `BottomSheetPanel` và `note` của `HanVietNote` nhận `AnnotatedString`, vì có thể có chữ Hán ("Chưa đúng. Đáp án: 老师"): phông và ngôn ngữ zh phải nằm trên chính các chữ đó. Mỗi hàm có thêm bản nhận `String` cho câu không có chữ Hán. Trong bản này, `note` đứng ngay sau `reading`, nên truyền `modifier` bằng tên.
- `coloredArguments` tô màu từng tham số của chuỗi kèm dấu ngoặc kép. Nó đọc chuỗi chưa điền tham số, nên bản dịch đổi thứ tự tham số vẫn đúng.
- Trong `LessonTopBar`, thanh tiến độ và số câu đọc một lần bằng lời: "Câu 6 trên 14".
- `BottomSheetPanel`: tiêu đề và nội dung cuộn chung, nút nằm ngoài vùng cuộn. Bảng tự chừa thanh điều hướng qua `windowInsets`. Nơi gọi phải giới hạn chiều cao, vì bảng có vùng cuộn.
- Khi còn nội dung để cuộn xuống, bảng vẽ một đường kẻ 1 dp màu `outlineVariant` ở mép trên vùng nút; cuộn tới hết thì đường này mất. Đường chỉ được vẽ đè, không chiếm chỗ, nên các số đo không đổi. Thiết kế không vẽ trường hợp này; không có đường kẻ thì bảng ở chữ 200% trông như đã hết nội dung.

**Để lát sau, không làm ở đây:** biến thể `[big]` của `AnswerOption`, loa cỡ 48 (`ListenPrompt`), bảng nổi có tay nắm, nút cờ báo lỗi.

**Hai khác biệt với thiết kế, biết trước, không phải lỗi của task này:**

1. **Thanh tiến độ.** `ProgressBar` có sẵn vẽ nền bắt đầu sau phần đã làm, nên thấy một khấc nhỏ, và phần đã làm dài hơn khoảng 4 dp. Thiết kế vẽ phần đã làm đè lên nền liền. T-010 sửa `ProgressBar`; task này không chạm file đó.
2. **Nút cờ báo lỗi** ở hàng tiêu đề của bảng (KB-7) để lát sau. Hàng tiêu đề vẫn cao ít nhất 32 như thiết kế, đủ chỗ cho nút đó.

**Số đo và nguồn:**

| Phần | Giá trị | Nguồn |
| --- | --- | --- |
| Thanh trên | cao 56, đệm trái 4, phải 16, cách 4 | `components.md`, `LessonTopBar`, `TopBar` |
| `AnswerOption` | cao tối thiểu 56, đệm 16 và 8 cộng viền 1 hay 2, biểu tượng 24, chữ cách biểu tượng 8 | `components.md`, `AnswerOption` |
| `AudioButton` | 56 x 56, biểu tượng 24 | `components.md`, `AudioButton` |
| `StatusBadge` | 28, biểu tượng 20 (không có token, là hằng riêng) | `components.md`, `StatusBadge` |
| `HanVietNote` lệch nghĩa | 379 x 102 | `components.md`, `HanVietNote` |
| Bảng, sai lần đầu | cao 184 | `LessonScreen_wrong-first_light.md`, mục 3 |
| Bảng, có Hán Việt | cao 280 ở thiết kế; 278 ở test | `LessonScreen_wrong-final_light.md`, mục 3. Dòng cuối của thiết kế cao 22 vì có chữ Hán, câu thử không có nên cao 20 |
| Bảng, không có giải thích | cao 128 | 184 trừ 40 của câu chữ và 16 khoảng cách |

Mọi số trong bảng đã đo đúng trên code chạy thử (mục 4.1).

**Chữ hiển thị.** Chín khóa có từ gói thiết kế (`design/README.md`, mục 2.1). Sáu khóa do plan này đặt, đã ghi thêm vào mục 2.1 đó để T-012 và T-021 không đặt trùng; chữ nằm ở mục 8 để duyệt: `exercise_progress_description`, `exercise_listen_playing`, `exercise_listen_failed`, `exercise_listen_retry`, `exercise_hanviet_label`, `exercise_answer_wrong_description`. `exercise_progress` và `exercise_pinyin` không dịch nên không có ở bản tiếng Việt. Thêm một khóa định dạng không dịch, `exercise_hanviet_of_word` ("%1$s: %2$s"), ghép nhãn Hán Việt với chữ Hán của từ; không có chữ cần duyệt nên không nằm ở mục 8.

`core/designsystem/src/main/res/values/strings_exercise.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Texts of the parts that every question shares. Keys are those of docs/features/lesson/design/README.md. -->
    <string name="exercise_progress" translatable="false">%1$d/%2$d</string>
    <string name="exercise_progress_description">Question %1$d of %2$d</string>
    <string name="exercise_pinyin" translatable="false">Pinyin</string>
    <string name="exercise_exit_description">Exit</string>
    <string name="exercise_listen_description">Listen</string>
    <string name="exercise_listen_playing">Playing</string>
    <string name="exercise_listen_failed">Audio could not be loaded</string>
    <string name="exercise_listen_retry">Try again</string>
    <string name="exercise_feedback_correct">Correct</string>
    <string name="exercise_answer_yours">Your answer</string>
    <string name="exercise_answer_wrong_description">Not correct</string>
    <string name="exercise_answer_correct">Answer</string>
    <string name="exercise_hanviet_label">Sino-Vietnamese reading</string>
    <string name="exercise_hanviet_mismatch_label">Misleading Sino-Vietnamese reading</string>
    <string name="exercise_hanviet_of_word" translatable="false">%1$s: %2$s</string>
    <string name="exercise_hanviet_mismatch">The Sino-Vietnamese reading is “%1$s”, but it means “%2$s”.</string>
</resources>
```

`core/designsystem/src/main/res/values-vi/strings_exercise.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_progress_description">Câu %1$d trên %2$d</string>
    <string name="exercise_exit_description">Thoát bài</string>
    <string name="exercise_listen_description">Nghe</string>
    <string name="exercise_listen_playing">Đang phát</string>
    <string name="exercise_listen_failed">Chưa tải được tiếng</string>
    <string name="exercise_listen_retry">Thử lại</string>
    <string name="exercise_feedback_correct">Đúng</string>
    <string name="exercise_answer_yours">Bạn chọn</string>
    <string name="exercise_answer_wrong_description">Chưa đúng</string>
    <string name="exercise_answer_correct">Đáp án</string>
    <string name="exercise_hanviet_label">Hán Việt</string>
    <string name="exercise_hanviet_mismatch_label">Hán Việt lệch nghĩa</string>
    <string name="exercise_hanviet_mismatch">Hán Việt là “%1$s”, nhưng nghĩa là “%2$s”.</string>
</resources>
```

**Thành phần.**

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/TopBar.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * Bar at the top of a screen: a button that leaves it, the [title], and [actions] at the end. A long title goes on
 * to more lines and makes the bar higher. The bar has no ground and no space for the status bar.
 */
@Composable
fun TopBar(
    title: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: Painter = painterResource(R.drawable.ic_close),
    navigationDescription: String = stringResource(R.string.exercise_exit_description),
    actions: @Composable RowScope.() -> Unit = {},
) {
    BarRow(modifier) {
        AppIconButton(icon = navigationIcon, contentDescription = navigationDescription, onClick = onNavigate)
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
        )
        actions()
    }
}

/**
 * Bar at the top of every question of a lesson: leave, how far the lesson is, and the switch that shows pinyin.
 * [current] counts from 1. [pinyinShown] is null for a question that must not offer the switch.
 */
@Composable
fun LessonTopBar(
    current: Int,
    total: Int,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spokenProgress = stringResource(R.string.exercise_progress_description, current, total)
    BarRow(modifier) {
        AppIconButton(
            icon = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.exercise_exit_description),
            onClick = onExit,
        )
        // The bar and the count say the same thing, so a screen reader gets it once, in words.
        Row(
            modifier = Modifier.weight(1f).clearAndSetSemantics { contentDescription = spokenProgress },
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressBar(
                progress = { if (total > 0) current.toFloat() / total else 0f },
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.exercise_progress, current, total),
                modifier = Modifier.padding(horizontal = Spacing.sm),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (pinyinShown != null) {
            AppChip(
                text = stringResource(R.string.exercise_pinyin),
                selected = pinyinShown,
                onSelectedChange = onPinyinShownChange,
                icon = painterResource(if (pinyinShown) R.drawable.ic_visibility else R.drawable.ic_visibility_off),
            )
        }
    }
}

@Composable
private fun BarRow(modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Sizes.topBar).padding(start = Spacing.xs, end = Spacing.md),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

enum class AudioButtonState {
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    val failed = state == AudioButtonState.Failed
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenName = if (failed) "$retry, $contentDescription" else contentDescription
    val spokenState = when (state) {
        AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> stringResource(R.string.exercise_listen_failed)
    }
    Surface(
        onClick = onClick,
        modifier = modifier.size(Sizes.audio).semantics {
            role = Role.Button
            this.contentDescription = spokenName
            if (spokenState != null) stateDescription = spokenState
        },
        shape = RoundedCornerShape(Radius.md),
        color = container,
        contentColor = content,
        border = if (failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
        }
    }
}
```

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
    Row(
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
        horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides look.content) {
            Box(modifier = Modifier.weight(1f)) {
                ProvideTextStyle(MaterialTheme.typography.titleSmall, content)
            }
            state.mark?.let { ResultMark(it) }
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

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/StatusBadge.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes

/**
 * Round mark for right or wrong. [contentDescription] is null next to a text that says the same, as in
 * [BottomSheetPanel].
 */
@Composable
fun StatusBadge(correct: Boolean, modifier: Modifier = Modifier, contentDescription: String? = null) {
    val scheme = MaterialTheme.colorScheme
    val app = AppTheme.colors
    Box(
        modifier = modifier
            .size(Sizes.badge)
            .background(if (correct) app.success else scheme.error, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (correct) R.drawable.ic_check else R.drawable.ic_close),
            contentDescription = contentDescription,
            modifier = Modifier.size(BadgeIconSize),
            tint = if (correct) app.onSuccess else scheme.onError,
        )
    }
}

/** Size of the icon in the design, which has no token. */
private val BadgeIconSize = 20.dp
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/BottomSheetPanel.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/**
 * Panel pinned to the bottom of a question that tells whether the answer is right. [body] is null when there is
 * nothing to explain, and then takes no space. When the panel is higher than the space it gets, the title and the
 * body scroll together and [action], a button as wide as the panel, stays in sight; a line above it tells that there
 * is more to scroll to. Chinese in [title] needs its font and language on the characters themselves.
 *
 * The parent must limit the height. The ground goes on under the navigation bar, [windowInsets] keeps the content
 * above it.
 */
@Composable
fun BottomSheetPanel(
    title: AnnotatedString,
    correct: Boolean,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val scrollState = rememberScrollState()
    val moreLine = MaterialTheme.colorScheme.outlineVariant
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(scrollState)
                    .padding(start = Spacing.md, top = Spacing.mdl, end = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = TitleHeight),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadge(correct = correct)
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                if (body != null) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.smd), content = body)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        if (scrollState.canScrollForward) {
                            drawRect(moreLine, size = Size(size.width, StrokeWidth.hair.toPx()))
                        }
                    }
                    .padding(start = Spacing.md, top = Spacing.md, end = Spacing.md, bottom = Spacing.sm),
                propagateMinConstraints = true,
            ) {
                action()
            }
        }
    }
}

/** A panel whose [title] has no Chinese. */
@Composable
fun BottomSheetPanel(
    title: String,
    correct: Boolean,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
    BottomSheetPanel(
        title = AnnotatedString(title),
        correct = correct,
        action = action,
        modifier = modifier,
        windowInsets = windowInsets,
        body = body,
    )
}

/** Height of the title line in the design, which leaves room for a button at its end. */
private val TitleHeight = 32.dp
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanVietNote.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The Sino-Vietnamese [reading] of a word. When it does not mean what the word means, [misleadingMeaning] is the real
 * meaning and the block warns about it; otherwise it is null and the block only shows the reading. [note] is an extra
 * sentence of the lesson; Chinese in it needs its font and language on the characters themselves. [word] is the word in
 * Chinese characters, for a question with the reading of more than one. A screen reader reads the block as one.
 */
@Composable
fun HanVietNote(
    reading: String,
    modifier: Modifier = Modifier,
    misleadingMeaning: String? = null,
    note: AnnotatedString? = null,
    word: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val warns = misleadingMeaning != null
    val labelColor = if (warns) colors.onPrimaryContainer else colors.onSurfaceVariant
    val labelStyle = MaterialTheme.typography.labelMedium
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .background(if (warns) colors.primaryContainer else colors.surfaceVariant, RoundedCornerShape(Radius.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.smd),
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (warns) {
                Icon(
                    painter = painterResource(R.drawable.ic_error),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSm),
                    tint = labelColor,
                )
            }
            Text(
                text = labelOf(
                    word = word,
                    label = stringResource(
                        if (warns) R.string.exercise_hanviet_mismatch_label else R.string.exercise_hanviet_label,
                    ),
                ),
                color = labelColor,
                // The Chinese characters are larger than the label; in its own line height two lines would touch.
                style = if (word == null) {
                    labelStyle
                } else {
                    labelStyle.copy(lineHeight = AppTheme.textStyles.hanziInline.lineHeight)
                },
            )
        }
        Text(
            text = if (misleadingMeaning == null) {
                AnnotatedString(reading)
            } else {
                coloredArguments(
                    template = stringResource(R.string.exercise_hanviet_mismatch),
                    arguments = listOf(
                        reading to colors.onErrorContainer,
                        misleadingMeaning to AppTheme.colors.onSuccessContainer,
                    ),
                )
            },
            color = colors.onSurface,
            style = MaterialTheme.typography.titleLarge,
        )
        if (note != null) {
            Text(text = note, color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** A block whose [note] has no Chinese. */
@Composable
fun HanVietNote(
    reading: String,
    note: String,
    modifier: Modifier = Modifier,
    misleadingMeaning: String? = null,
    word: String? = null,
) {
    HanVietNote(
        reading = reading,
        modifier = modifier,
        misleadingMeaning = misleadingMeaning,
        note = AnnotatedString(note),
        word = word,
    )
}

@Composable
private fun labelOf(word: String?, label: String): AnnotatedString {
    if (word == null) return AnnotatedString(label)
    val text = stringResource(R.string.exercise_hanviet_of_word, label, word)
    val start = text.lastIndexOf(word)
    val hanzi = AppTheme.textStyles.hanziInline.toSpanStyle()
    return AnnotatedString(text, spanStyles = listOf(AnnotatedString.Range(hanzi, start, start + word.length)))
}

/**
 * Fills `%1$s`, `%2$s`... of an unformatted string resource, each argument in its color together with the quotes
 * around it. The order of the arguments may differ between languages.
 */
internal fun coloredArguments(template: String, arguments: List<Pair<String, Color>>): AnnotatedString =
    buildAnnotatedString {
        var end = 0
        QuotedArgument.findAll(template).forEach { match ->
            append(template.substring(end, match.range.first))
            val (open, number, close) = match.destructured
            val (argument, color) = arguments[number.toInt() - 1]
            withStyle(SpanStyle(color = color)) { append(open + argument + close) }
            end = match.range.last + 1
        }
        append(template.substring(end))
    }

private val QuotedArgument = Regex("""(“?)%(\d)\${'$'}s(”?)""")
```

**Catalog**, theo quy tắc ba file của T-007. Chữ mẫu viết thẳng trong code như các trang đã có.

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/TopBarCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.AppIconButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.TopBar
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun TopBarCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Top bars, audio button", modifier = modifier) {
        listOf(true, false, null).forEach { pinyinShown ->
            LessonTopBar(
                current = CURRENT,
                total = TOTAL,
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = {},
            )
        }
        TopBar(title = "Đây là cái gì?", onNavigate = {})
        TopBar(title = "Kiểu đề HSK", onNavigate = {}) {
            AppButton(text = "Nộp bài", onClick = {}, style = AppButtonStyle.Text)
        }
        TopBar(title = "Một tên bài dài, phải xuống dòng thứ hai", onNavigate = {}) {
            AppIconButton(icon = painterResource(R.drawable.ic_speed), contentDescription = "Slow", onClick = {})
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            AudioButtonState.entries.forEach { AudioButton(state = it, onClick = {}) }
        }
    }
}

private const val CURRENT = 6
private const val TOTAL = 14
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/AnswerCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

@Composable
fun AnswerCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Answer options", modifier = modifier) {
        AnswerState.entries.forEach { AnswerOption(text = it.name, state = it, onClick = {}) }
        AnswerOption(
            text = "một câu trả lời dài, phải xuống dòng thứ hai",
            state = AnswerState.Wrong,
            onClick = {},
        )
        listOf(AnswerState.Default, AnswerState.Solution).forEach { state ->
            AnswerOption(state = state, onClick = {}) {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    HanziText(text = "老师")
                    Text(
                        text = "lǎoshī",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = AppTheme.textStyles.pinyinSmall,
                    )
                }
            }
        }
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/FeedbackCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.component.BottomSheetPanel
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.StatusBadge
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** A panel scrolls, so it needs a limit that the page does not give. Every panel here is lower than this. */
private val PanelMaxHeight = 320.dp

@Composable
fun FeedbackCatalog(modifier: Modifier = Modifier) {
    val panel = Modifier.heightIn(max = PanelMaxHeight)
    CatalogPage(title = "Feedback", modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatusBadge(correct = true)
            StatusBadge(correct = false)
        }
        HanVietNote(reading = "lão sư", note = "“Lão” ở đây không có nghĩa là già.")
        FinalFeedbackPanel(panel)
        BottomSheetPanel(
            title = "Chưa đúng, thử lại nhé",
            correct = false,
            action = { PrimaryButton(text = "Làm lại", onClick = {}) },
            modifier = panel,
        ) {
            Text(text = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác.")
        }
        BottomSheetPanel(
            title = "Đúng",
            correct = true,
            action = { PrimaryButton(text = "Tiếp tục", onClick = {}) },
            modifier = panel,
        )
    }
}

/** The panel with the most content, as in the design `LessonScreen_wrong-final_light`. */
@Composable
internal fun FinalFeedbackPanel(modifier: Modifier = Modifier) {
    BottomSheetPanel(
        title = "Chưa đúng. Đáp án: đồ vật",
        correct = false,
        action = { PrimaryButton(text = "Tiếp tục", onClick = {}) },
        modifier = modifier,
    ) {
        HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật")
        Text(text = "Từ này đọc nhẹ ở chữ thứ hai, chỉ đồ vật.")
    }
}
```

**Trả lại khi có lỗi.** Task chỉ thêm file, chưa màn nào dùng: revert commit squash là đủ. Sau khi T-012 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/designsystem/src/main/res/values-vi/strings_exercise.xml` | Chữ hiển thị tiếng Việt |
| Tạo | `core/designsystem/src/main/res/values/strings_exercise.xml` | Chữ hiển thị tiếng Anh |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt` | `AnswerOption`, `AnswerState` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt` | `AudioButton`, `AudioButtonState` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/BottomSheetPanel.kt` | `BottomSheetPanel` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanVietNote.kt` | `HanVietNote`, `coloredArguments` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/StatusBadge.kt` | `StatusBadge` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/TopBar.kt` | `TopBar`, `LessonTopBar` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/AnswerCatalog.kt` | Trang lựa chọn |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/FeedbackCatalog.kt` | Trang bảng phản hồi, dấu đúng sai, Hán Việt |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/TopBarCatalog.kt` | Trang thanh trên và loa |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/QuestionTestSupport.kt` | `setOnGround`, `assertNoTextIsCut`, `spokenState` |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AudioButtonTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/BottomSheetPanelTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/HanVietNoteTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerCatalogLayoutTest.kt` | Trang vừa khung, đủ phần |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerCatalogScreenshotTest.kt` | Ảnh chuẩn của trang catalog |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/FeedbackCatalogLayoutTest.kt` | Trang vừa khung, đủ phần |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/FeedbackCatalogScreenshotTest.kt` | Ảnh chuẩn của trang catalog |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogLayoutTest.kt` | Trang vừa khung, đủ phần |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogScreenshotTest.kt` | Ảnh chuẩn của trang catalog |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_answers_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_answers_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_feedback_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_feedback_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_feedback_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_top_bars_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_top_bars_light.png` | Ảnh chuẩn mới |

Không sửa file có sẵn nào. Mọi ảnh chuẩn cũ giữ nguyên.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong bảy ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `core/designsystem/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code, chép về `src/test/screenshots/<Tên>.png`. Chỉ làm khi đã mở ảnh `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

Không có: plan chỉ tạo file mới, không sửa hay xóa code Kotlin nào. `scripts/existing-tests.py` không tìm thấy file nguồn nào bị sửa hay xóa, nên không có test nào phải xem. Lần chạy thử cả module xác nhận: 138 test có sẵn (gồm test của T-008) vẫn xanh, 20 ảnh cũ giữ nguyên mã băm.

## 4. Kiểm thử

Thứ tự làm:

1. Chắc rằng T-008 đã có trên nhánh đang làm (merge ở `f96b4d1`). Chạy thử của plan dùng commit `ed2721a` của nhánh T-008; thư mục `core/designsystem` của hai commit giống hệt nhau. `git diff --stat f96b4d1 HEAD -- core/designsystem` rỗng thì số của mục 4.1 còn đúng; có khác thì làm theo mục 4.1, ý "Nền là code thật của T-008", và mục 7. Các bước dưới đây vẫn làm đủ.
2. Viết 12 file test, hai file chữ (mục 3.1) và 9 file khung (cuối mục này). Chạy lệnh test bên dưới, phải thấy 48 test, 41 đỏ, 7 xanh. Commit test gồm các file đó.
3. Viết 9 file code của mục 3.1 đè lên khung. Chạy lại: 48 test xanh.
4. Ghi ảnh, mở xem cả bảy ảnh, rồi chạy `scripts/check.sh`. Commit code gồm code và bảy ảnh.

```bash
./gradlew :core:designsystem:testDebugUnitTest --continue --tests '*TopBar*' --tests '*Answer*' --tests '*AudioButton*' --tests '*Feedback*' --tests '*BottomSheet*' --tests '*HanViet*'
./gradlew :core:designsystem:ktlintCheck
```

Hai lệnh chạy riêng: `--tests` đi cùng `ktlintCheck` thì Gradle báo "Unknown command-line option".

**Bảy screenshot test xanh ở khung là bình thường.** `testDebugUnitTest` không so ảnh, nên `TopBarCatalogScreenshotTest` (`light`, `dark`), `AnswerCatalogScreenshotTest` (`light`, `dark`) và `FeedbackCatalogScreenshotTest` (`light`, `dark`, `small`) xanh dù trang còn rỗng. 41 test kia đỏ vì không tìm thấy node, không có chữ nào ("there is text", "no text is drawn"), hay `coloredArguments` trả chuỗi rỗng. Lỗi biên dịch không tính là đỏ đúng lý do.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| DOD-1, vừa khung | Compose UI test | `TopBarCatalogLayoutTest.topBarCatalog_fitsFrame`, `AnswerCatalogLayoutTest.answerCatalog_fitsFrame`, `FeedbackCatalogLayoutTest.feedbackCatalog_fitsFrame`: trang vừa khung 411 x 891, đủ số phần, không chữ nào bị cắt |
| DOD-1, ảnh | Screenshot test | `TopBarCatalogScreenshotTest`, `AnswerCatalogScreenshotTest`, `FeedbackCatalogScreenshotTest`: `light`, `dark` |
| DOD-2 | Compose UI test | `BottomSheetPanelTest.fontScale2_longContentScrolls_buttonStaysInSight` (360 x 640, chữ 200%): bảng cao hết khung, nút hiện đủ và bấm được, nút cao đủ 52 dp, cuộn tới hết thì dòng cuối nằm trên nút 16 dp |
| DOD-2, xoay ngang | Compose UI test | `BottomSheetPanelTest.landscape_fontScale2_buttonStaysInSight` (640 x 360, chữ 200%): các câu kiểm như trên, chữ không bị cắt |
| DOD-2, biết còn nội dung | Compose UI test | `BottomSheetPanelTest.lineAboveTheButton_isThereUntilTheEnd`, `lineAboveTheButton_isNotThereWhenAllIsShown`: đo màu điểm ảnh, có đường kẻ khi còn cuộn được, không có khi đã hết hay khi nội dung vừa bảng |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi`, chữ 200% | `FeedbackCatalogScreenshotTest.small`, ảnh `DesignSystem_feedback_small.png` |
| DOD-3, lựa chọn | Compose UI test | `AnswerOptionTest.screenReader_knowsWhichOneIsChosen`: vai trò nút chọn, đang chọn hay không, chỉ `Wrong` có nhãn "Chưa đúng" |
| DOD-3, loa | Compose UI test | `AudioButtonTest.everyState_isAButtonWithANameAndAState`: "Nghe"; "Nghe" kèm "Đang phát"; "Thử lại, Nghe" kèm "Chưa tải được tiếng"; tên riêng do nơi gọi truyền, cả khi lỗi: "Thử lại, Nghe chậm" |
| DOD-3, thanh trên | Compose UI test | `TopBarTest.lessonTopBar_isReadInWords`; tiêu đề là heading ở `topBar_isWhereTheDesignHasIt` |
| DOD-3, bảng và Hán Việt | Compose UI test | Tiêu đề bảng là heading ở `BottomSheetPanelTest.withExplanation_hasTheSizesOfTheDesign`; khối Hán Việt đọc thành một mục ở `HanVietNoteTest.misleading_warnsInWordsIconAndColors` |
| KB-43, chữ Hán đọc bằng giọng tiếng Trung | Compose UI test | `BottomSheetPanelTest.title_keepsTheFontAndLanguageOfItsChinese`, `HanVietNoteTest.note_keepsTheFontAndLanguageOfItsChinese`: đoạn 老师 giữ ngôn ngữ zh-Hans và phông chữ Hán, cả ở chữ vẽ ra lẫn chữ đưa cho trình đọc |
| KB-43, không chỉ dựa vào màu | Compose UI test | `AnswerOptionTest.results_haveAWordAndAnIcon`: đúng từ, có biểu tượng, chỉ `Wrong` có dấu chéo; `BottomSheetPanelTest.badge_isATickOrACross` |
| KB-43, chữ 200% ở 360 x 640 | Compose UI test | `TopBarTest.lessonTopBar_fontScale2_keepsAProgressBar` (thanh tiến độ còn ít nhất 48 dp), `TopBarTest.topBar_fontScale2_longTitleWraps`, `AnswerOptionTest.fontScale2_longAnswerWrapsBesideItsMark`, `HanVietNoteTest.fontScale2_isNotCut` |
| KB-3, lệch nghĩa | Compose UI test | `HanVietNoteTest.misleading_warnsInWordsIconAndColors`, `english_fillsBothArguments`, `coloredArguments_colorsEachArgumentWithItsQuotes` |
| KB-3, cùng nghĩa | Compose UI test | `HanVietNoteTest.sameMeaning_showsTheReadingWithoutAWarning` |
| KB-3, ghi rõ của từ nào | Compose UI test | `HanVietNoteTest.word_isNamedInChinese_inBothLooks`: cả hai dạng, đoạn chữ Hán giữ ngôn ngữ zh-Hans và phông chữ Hán. `HanVietNoteTest.word_onTwoLines_linesDoNotTouch` (chữ 100%, hai dạng) và `fontScale2_isNotCut` (chữ 200%): nhãn xuống dòng thì không nét nào nằm trong 1 dp quanh ranh giới hai dòng |
| KB-4, không để trống chỗ | Compose UI test | `BottomSheetPanelTest.withoutExplanation_leavesNoGap` |
| Cỡ, màu theo thiết kế | Compose UI test | `AnswerOptionTest.everyState_hasItsColors`, `everyState_hasTheSizeOfTheDesign`, `hanziContent_takesTheColorOfTheState`; `AudioButtonTest.everyState_hasItsSizeColorsAndIcon`; `TopBarTest.lessonTopBar_isWhereTheDesignHasIt`, `topBar_isWhereTheDesignHasIt`; `BottomSheetPanelTest.withHanVietNote_isAsHighAsTheDesign` |
| Thanh điều hướng | Compose UI test | `BottomSheetPanelTest.navigationBar_isUnderTheGroundNotTheContent`: nền bảng xuống dưới thanh, nội dung thì không |
| Hành động | Compose UI test | `AnswerOptionTest.onlyAnOpenOption_takesTaps`, `enabledFalse_keepsTheLookButTakesNoTaps`; `AudioButtonTest.everyState_takesTaps`; `TopBarTest.lessonTopBar_callsBack`, `topBar_otherNavigationAndActions` |
| Nút Pinyin, bài chưa có câu | Compose UI test | `TopBarTest.lessonTopBar_withoutPinyinSwitch`, `lessonTopBar_noQuestions_isEmpty` |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở bảy ảnh: chữ không bị cắt, ba trạng thái có kết quả phân biệt được không cần màu. Ở `DesignSystem_feedback_small`, đường kẻ trên nút báo còn nội dung; một vệt chữ ngay trên đường đó là nội dung đang cuộn, không phải lỗi |

Các ảnh `LessonScreen_*` trong `design/screens/` là của ticket khác (T-012, T-014 và các ticket của lát sau): task này không vẽ màn nào, nên không có screenshot test cùng tên và không chạy bước so ảnh với thiết kế. Trong trang catalog, bảng hẹp hơn màn 32 dp nên câu Hán Việt ngắt dòng khác thiết kế; ở bề rộng 411 thì ngắt đúng (mục 4.1).

TalkBack trên máy thật chưa kiểm được vì chưa màn nào dùng các thành phần này; T-012 và T-021 kiểm.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ bảy ảnh mới được thêm:

```bash
./gradlew :core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
```

**Ngoại lệ viết test trước:** bảy screenshot test nói trên. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung rỗng: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Cả 29 đột biến đã chạy trên đúng code của file bị đổi, cái nào cũng có test đỏ (mục 4.1). Phiên làm task chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi một chỗ bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Test ghi ở cột cuối là ít nhất.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| m01, chạy lại | `AnswerOption.kt` | cả lệnh `Icon(...)` trong `ResultMark` | bỏ | `results_haveAWordAndAnIcon` |
| m02 | `AnswerOption.kt` | `else R.drawable.ic_close` | `else R.drawable.ic_check` | `results_haveAWordAndAnIcon` |
| m18 | `AnswerOption.kt` | `R.drawable.ic_check else` | `R.drawable.ic_close else` | `results_haveAWordAndAnIcon` |
| m03 | `StatusBadge.kt` | `else R.drawable.ic_close` | `else R.drawable.ic_check` | `badge_isATickOrACross` |
| m19 | `StatusBadge.kt` | `R.drawable.ic_check else` | `R.drawable.ic_close else` | `badge_isATickOrACross` |
| m04, chạy lại | `BottomSheetPanel.kt` | dòng `.weight(1f, fill = false)` | bỏ | `fontScale2_longContentScrolls_buttonStaysInSight`, `landscape_fontScale2_buttonStaysInSight` |
| m05, chạy lại | `BottomSheetPanel.kt` | dòng `.verticalScroll(scrollState)` | bỏ | `fontScale2_longContentScrolls_buttonStaysInSight`, `landscape_fontScale2_buttonStaysInSight` |
| m06, chạy lại | `BottomSheetPanel.kt` | `Box` bọc `action()` nằm sau `Column` cuộn | chuyển vào cuối `Column` cuộn | bảy test của `BottomSheetPanelTest`, gồm hai test `..._buttonStaysInSight` |
| m07 | `BottomSheetPanel.kt` | `if (body != null) {` và `content = body)` | `run {` và `content = body ?: {})` | `withoutExplanation_leavesNoGap` |
| m11, chạy lại | `BottomSheetPanel.kt` | `Modifier.windowInsetsPadding(windowInsets)` | `Modifier` | `navigationBar_isUnderTheGroundNotTheContent` |
| m12 | `BottomSheetPanel.kt` | `weight(1f, fill = false)` | `weight(1f)` | bốn test của `BottomSheetPanelTest`, `feedbackCatalog_fitsFrame` |
| m08, chạy lại | `AudioButton.kt` | dòng `if (spokenState != null) stateDescription = spokenState` | bỏ | `everyState_isAButtonWithANameAndAState` |
| m15 | `AudioButton.kt` | `if (failed) "$retry, $contentDescription" else contentDescription` | `contentDescription` | `everyState_isAButtonWithANameAndAState`, `topBarCatalog_fitsFrame` |
| m09 | `TopBar.kt` | `.clearAndSetSemantics { contentDescription = spokenProgress }` | `.semantics { contentDescription = spokenProgress }` | `lessonTopBar_isReadInWords` |
| m10 | `HanVietNote.kt` | `withStyle(SpanStyle(color = color))` | `withStyle(SpanStyle())` | `coloredArguments_colorsEachArgumentWithItsQuotes`, `misleading_warnsInWordsIconAndColors` |
| m16, chạy lại | `HanVietNote.kt` | `val warns = misleadingMeaning != null` | `val warns = true` | `sameMeaning_showsTheReadingWithoutAWarning`, `feedbackCatalog_fitsFrame` |
| m13 | `AnswerOption.kt` | `R.string.exercise_feedback_correct` và `R.string.exercise_answer_correct` | đổi chỗ cho nhau | `results_haveAWordAndAnIcon`, `answerCatalog_fitsFrame` |
| m14 | `AnswerOption.kt` | `horizontal = Spacing.md + look.borderWidth, vertical = Spacing.sm + look.borderWidth` | `horizontal = Spacing.md, vertical = Spacing.sm` | `everyState_hasTheSizeOfTheDesign` |
| m17, chạy lại | `AnswerOption.kt` | `enabled = enabled,` trong `.selectable(...)` | `enabled = true,` | `onlyAnOpenOption_takesTaps`, `enabledFalse_keepsTheLookButTakesNoTaps` |
| m20, chạy lại | `BottomSheetPanel.kt` | `text = title,` | `text = title.text,` | `title_keepsTheFontAndLanguageOfItsChinese` |
| m21 | `HanVietNote.kt` | `text = note,` | `text = note.text,` | `note_keepsTheFontAndLanguageOfItsChinese` |
| m22, chạy lại | `AnswerOption.kt` | `if (mark.right) null else stringResource(R.string.exercise_answer_wrong_description)` | `null` | `screenReader_knowsWhichOneIsChosen` |
| m23, chạy lại | `BottomSheetPanel.kt` | `if (scrollState.canScrollForward) {` | `if (false) {` | `lineAboveTheButton_isThereUntilTheEnd` |
| m24 | `BottomSheetPanel.kt` | `if (scrollState.canScrollForward) {` | `if (true) {` | `lineAboveTheButton_isThereUntilTheEnd`, `lineAboveTheButton_isNotThereWhenAllIsShown` |
| m25 | `AudioButton.kt` | `"$retry, $contentDescription"` | `retry` | `everyState_isAButtonWithANameAndAState`, `topBarCatalog_fitsFrame` |
| m26, chạy lại | `HanVietNote.kt` | trong `labelOf`: `AnnotatedString(text, spanStyles = listOf(AnnotatedString.Range(hanzi, start, start + word.length)))` | `AnnotatedString(text)` | `word_isNamedInChinese_inBothLooks` |
| m27 | `HanVietNote.kt` | dòng `word = word,` cuối bản nhận `String` | bỏ | `word_isNamedInChinese_inBothLooks` |
| m28, chạy lại | `HanVietNote.kt` | `labelStyle.copy(lineHeight = AppTheme.textStyles.hanziInline.lineHeight)` | `labelStyle` | `word_onTwoLines_linesDoNotTouch`, `fontScale2_isNotCut` |
| m29 | `HanVietNote.kt` | `if (word == null) {` | `if (false) {` | `misleading_warnsInWordsIconAndColors` |

**Test.** Gốc: `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/`. Ngoài `QuestionTestSupport.kt`, test dùng hàm có sẵn: `assertCatalogPageFitsFrame`, `drawWindow`, `pixelAt`, `textLayout`, `hexOf` của `CatalogTestSupport.kt` (T-007); `part(tag, text)`, `string`, `rect`, `assertSize`, `Bitmap.shows(color, rect)`, `assertTextsAreWhole(texts, holder)` của `ToneTestSupport.kt` (T-008, không sửa). `drawnTexts(tag)` của T-008 chỉ tìm trong một thành phần, nên `QuestionTestSupport.kt` có thêm `allDrawnTexts()`: mọi chữ vẽ trên màn.

`assertNoTextIsCut` so bề rộng thật của dòng (`getLineRight` trừ `getLineLeft`), vì chữ canh giữa được dựng theo cả bề rộng cha cho. Dòng không bắt đầu từ 0 được thêm 1 px, do hai đầu dòng đều làm tròn.

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/QuestionTestSupport.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.HanziFamily
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/** Sets [content] on the ground of a screen. xxhdpi has 3 pixels for each dp. */
internal fun ComposeContentTestRule.setOnGround(fontScale: Float = 1f, content: @Composable () -> Unit) = setContent {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = false) {
            Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
        }
    }
}

/** Every text that is drawn on the screen, in any component. */
internal fun ComposeContentTestRule.allDrawnTexts(): List<SemanticsNode> = onAllNodes(
    SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
    useUnmergedTree = true,
).fetchSemanticsNodes(atLeastOneRootRequired = false)

/** Every drawn text has the room it needs, on as many lines as it takes. */
internal fun ComposeContentTestRule.assertNoTextIsCut() {
    val texts = allDrawnTexts()
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val name = node.string
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        repeat(layout.lineCount) { line ->
            assertFalse("$name line $line has an ellipsis", layout.isLineEllipsized(line))
            // Centered text is laid out in all the width it was offered, so its line starts away from 0, and both ends
            // are rounded to a whole pixel.
            val left = layout.getLineLeft(line)
            val room = if (left > 0f) node.size.width + 1 else node.size.width
            assertTrue("$name line $line is cut at its side", layout.getLineRight(line) - left <= room)
        }
        // A text on one line may not need more width than it has.
        val needed = layout.multiParagraph.intrinsics.maxIntrinsicWidth
        if (layout.lineCount == 1) assertTrue("$name needs $needed px", needed <= node.size.width)
    }
}

/** [before] and a Chinese word that has its font and language, built the way a caller outside this module has to. */
@Composable
internal fun withTeacherInChinese(before: String): AnnotatedString {
    val hanzi = AppTheme.textStyles.hanziInline.toSpanStyle().copy(fontSize = TextUnit.Unspecified)
    return buildAnnotatedString {
        append(before)
        withStyle(hanzi) { append("老师") }
    }
}

/** The text is drawn and read aloud with the Chinese font and language on exactly [hanzi]. */
internal fun SemanticsNodeInteraction.assertChineseKeepsItsStyle(hanzi: String) {
    val spoken = fetchSemanticsNode().config[SemanticsProperties.Text].single()
    val drawn = textLayout().layoutInput.text
    listOf("spoken" to spoken, "drawn" to drawn).forEach { (name, text) ->
        val span = text.spanStyles.single { it.item.localeList == HanziLocale }
        assertEquals("$name characters", hanzi, text.text.substring(span.start, span.end))
        assertEquals("$name font", HanziFamily, span.item.fontFamily)
    }
}

internal fun SemanticsNodeInteraction.spokenState(): String? =
    fetchSemanticsNode().config.getOrElseNullable(SemanticsProperties.StateDescription) { null }
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerOptionTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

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
import org.junit.Assert.assertEquals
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
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import org.junit.Assert.assertEquals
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
    }

    @Test
    fun everyState_hasItsSizeColorsAndIcon() {
        val window = composeRule.drawWindow()
        val expected = mapOf(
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
        assertEquals("three different icons", 3, shapes.toSet().size)
        // The stop icon is a filled square.
        assertEquals("#FFFFFF", hexOf(composeRule.onNodeWithTag("Playing").pixelAt(window, 28.dp, 28.dp)))
    }

    @Test
    fun everyState_isAButtonWithANameAndAState() {
        fun check(tag: String, name: String, state: String?) {
            val button = composeRule.onNodeWithTag(tag)
            button.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            button.assertContentDescriptionEquals(name)
            assertEquals("$tag state", state, button.spokenState())
        }
        check("Idle", "Nghe", null)
        check("Playing", "Nghe", "Đang phát")
        check("Failed", "Thử lại, Nghe", "Chưa tải được tiếng")
        check(SLOW, "Thử lại, Nghe chậm", "Chưa tải được tiếng")
        check(SAMPLE, "Nghe giọng mẫu", null)
    }

    @Test
    fun everyState_takesTaps() {
        AudioButtonState.entries.forEach { composeRule.onNodeWithTag(it.name).performClick() }
        assertEquals(AudioButtonState.entries.toList(), clicks)
    }

    private companion object {
        const val SAMPLE = "sample"
        const val SLOW = "slow"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/BottomSheetPanelTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.BottomSheetPanel
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.StatusBadge
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, section 3 of the files `LessonScreen_wrong-first_light.md` and `-final_light.md`. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class BottomSheetPanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var clicks = 0

    @Test
    fun withExplanation_hasTheSizesOfTheDesign() {
        composeRule.setOnGround {
            Panel("Chưa đúng, thử lại nhé") { Text(WRONG_FIRST, Modifier.testTag(BODY)) }
        }

        composeRule.onNodeWithTag(PANEL).assertSize(width = 411f, height = 184f)
        val title = composeRule.onNodeWithText("Chưa đúng, thử lại nhé")
        title.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals("title left", 52f, title.getUnclippedBoundsInRoot().left.value, 0.5f)
        assertEquals("title top", 22f, title.getUnclippedBoundsInRoot().top.value, 0.5f)
        val body = composeRule.onNodeWithTag(BODY).getUnclippedBoundsInRoot()
        assertEquals("body top", 68f, body.top.value, 0.5f)
        assertEquals("body height", 40f, body.height.value, 0.5f)
        val button = composeRule.onNodeWithTag(BUTTON).getUnclippedBoundsInRoot()
        assertEquals("button top", 124f, button.top.value, 0.5f)
        assertEquals("button width", 379f, button.width.value, 0.5f)
    }

    @Test
    fun withHanVietNote_isAsHighAsTheDesign() {
        composeRule.setOnGround {
            Panel("Chưa đúng. Đáp án: đồ vật") {
                HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật")
                Text("Từ này chỉ đồ vật.")
            }
        }

        // 280 in the design, whose last line is 22 high because of a Chinese character; this one has none.
        composeRule.onNodeWithTag(PANEL).assertSize(height = 278f)
    }

    @Test
    fun withoutExplanation_leavesNoGap() {
        composeRule.setOnGround { Panel("Chưa đúng, thử lại nhé", body = null) }

        // 184 without the 40 of the text and the 16 before it.
        composeRule.onNodeWithTag(PANEL).assertSize(height = 128f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_longContentScrolls_buttonStaysInSight() {
        composeRule.setOnGround(fontScale = 2f) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Panel("Chưa đúng. Đáp án: đồ vật") {
                    HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật", note = WRONG_FIRST)
                    Text(WRONG_FIRST + WRONG_FIRST, Modifier.testTag(BODY))
                }
            }
        }

        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithTag(PANEL).assertSize(height = 640f)
        assertButtonIsWhole(bottom = 632f)
        assertScrollsToTheLastLine()
        assertButtonIsWhole(bottom = 632f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun lineAboveTheButton_isThereUntilTheEnd() {
        composeRule.setOnGround(fontScale = 2f) {
            Panel("Chưa đúng. Đáp án: đồ vật") {
                HanVietNote(reading = "đông tây", misleadingMeaning = "đồ vật", note = WRONG_FIRST)
                Text(WRONG_FIRST + WRONG_FIRST, Modifier.testTag(BODY))
            }
        }

        assertEquals("more to read", listOf("#FFFFFF", "#D0D5E4", "#FFFFFF"), colorsAboveTheButton())
        composeRule.onNodeWithTag(BODY).performScrollTo()
        assertEquals("at the end", listOf("#FFFFFF", "#FFFFFF", "#FFFFFF"), colorsAboveTheButton())
    }

    @Test
    fun lineAboveTheButton_isNotThereWhenAllIsShown() {
        composeRule.setOnGround { Panel("Chưa đúng, thử lại nhé") { Text(WRONG_FIRST) } }

        assertEquals(listOf("#FFFFFF", "#FFFFFF", "#FFFFFF"), colorsAboveTheButton())
    }

    @Test
    fun title_keepsTheFontAndLanguageOfItsChinese() {
        composeRule.setOnGround {
            BottomSheetPanel(withTeacherInChinese("Đáp án: "), correct = false, action = {}, Modifier.testTag(PANEL))
        }

        composeRule.part(PANEL, "Đáp án: 老师").assertChineseKeepsItsStyle("老师")
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-xxhdpi")
    fun landscape_fontScale2_buttonStaysInSight() {
        composeRule.setOnGround(fontScale = 2f) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Panel("Chưa đúng. Đáp án: đồ vật") {
                    Text(WRONG_FIRST + WRONG_FIRST + WRONG_FIRST + WRONG_FIRST, Modifier.testTag(BODY))
                }
            }
        }

        composeRule.assertNoTextIsCut()
        assertButtonIsWhole(bottom = 352f)
        assertScrollsToTheLastLine()
        assertButtonIsWhole(bottom = 352f)
    }

    @Test
    fun navigationBar_isUnderTheGroundNotTheContent() {
        composeRule.setOnGround {
            Panel("Đúng", correct = true, windowInsets = WindowInsets(bottom = 24.dp), body = null)
        }

        composeRule.onNodeWithTag(PANEL).assertSize(height = 152f)
        val window = composeRule.drawWindow()
        val panel = composeRule.onNodeWithTag(PANEL)
        assertEquals("#FFFFFF", hexOf(panel.pixelAt(window, 200.dp, 150.dp)))
        assertEquals("the corner is round", "#F3F5FA", hexOf(panel.pixelAt(window, 2.dp, 2.dp)))
    }

    @Test
    fun badge_isATickOrACross() {
        composeRule.setOnGround {
            StatusBadge(correct = true, modifier = Modifier.testTag("good"), contentDescription = "Đúng")
            StatusBadge(correct = false, modifier = Modifier.testTag("bad"))
            Panel("Đúng", correct = true, body = null)
        }

        val window = composeRule.drawWindow()
        fun check(tag: String, ground: String, hasCross: Boolean) {
            val badge = composeRule.onNodeWithTag(tag)
            badge.assertSize(width = 28f, height = 28f)
            assertEquals("$tag ground", ground, hexOf(badge.pixelAt(window, 3.dp, 14.dp)))
            val ink = (4..23).sumOf { y -> (4..23).count { x -> hexOf(badge.pixelAt(window, x.dp, y.dp)) != ground } }
            assertTrue("$tag has an icon", ink > 0)
            assertEquals("$tag has a cross", hasCross, hexOf(badge.pixelAt(window, 14.dp, 14.dp)) != ground)
        }
        check("good", "#1B7438", hasCross = false)
        check("bad", "#B52A0B", hasCross = true)
        val panel = composeRule.onNodeWithTag(PANEL)
        // The badge of the panel is 16 from its side and 22 from its top.
        assertEquals("panel badge", "#1B7438", hexOf(panel.pixelAt(window, 19.dp, 36.dp)))
    }

    /** Just above, on and just below the line that starts 16 above the button, left of every text. */
    private fun colorsAboveTheButton(): List<String> {
        composeRule.waitForIdle()
        val window = composeRule.drawWindow()
        val panel = composeRule.onNodeWithTag(PANEL)
        val line = composeRule.onNodeWithTag(BUTTON).getUnclippedBoundsInRoot().top -
            panel.getUnclippedBoundsInRoot().top - 16.dp
        return listOf((-0.5).dp, 0.5.dp, 1.5.dp).map { hexOf(panel.pixelAt(window, 4.dp, line + it)) }
    }

    private fun assertScrollsToTheLastLine() {
        val text = composeRule.onNodeWithTag(BODY)
        val button = composeRule.onNodeWithTag(BUTTON).getUnclippedBoundsInRoot()
        val hidden = text.getUnclippedBoundsInRoot().bottom > button.top - 16.dp
        assertTrue("the end of the text is out of sight", hidden)
        text.performScrollTo()
        val end = text.fetchSemanticsNode().boundsInRoot.bottom / 3
        assertEquals("the last line is shown above the button", button.top.value - 16, end, 0.5f)
    }

    private fun assertButtonIsWhole(bottom: Float) {
        val button = composeRule.onNodeWithTag(BUTTON).assertIsDisplayed()
        val whole = button.getUnclippedBoundsInRoot()
        assertTrue("button height ${whole.height}", whole.height >= 51.5.dp)
        assertEquals("button bottom", bottom, whole.bottom.value, 0.5f)
        assertEquals("shown part", whole.height.value, button.fetchSemanticsNode().boundsInRoot.height / 3, 0.5f)
        val before = clicks
        button.performClick()
        assertEquals("button takes a tap", before + 1, clicks)
    }

    @Composable
    private fun Panel(
        title: String,
        correct: Boolean = false,
        windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
        body: (@Composable ColumnScope.() -> Unit)?,
    ) = BottomSheetPanel(
        title = title,
        correct = correct,
        action = { PrimaryButton("Làm lại", { clicks++ }, Modifier.testTag(BUTTON)) },
        modifier = Modifier.testTag(PANEL),
        windowInsets = windowInsets,
        body = body,
    )

    private companion object {
        const val PANEL = "panel"
        const val BODY = "body"
        const val BUTTON = "button"
        const val WRONG_FIRST = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác."
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/HanVietNoteTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.coloredArguments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors and sizes are those of the design, `components.md`, section HanVietNote. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class HanVietNoteTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun misleading_warnsInWordsIconAndColors() {
        composeRule.setOnGround { HanVietNote("đông tây", Modifier.width(379.dp).testTag(NOTE), "đồ vật") }

        val note = composeRule.onNodeWithTag(NOTE)
        note.assertSize(width = 379f, height = 102f)
        note.assertTextEquals("Hán Việt lệch nghĩa", SENTENCE)
        val window = composeRule.drawWindow()
        assertEquals("#DFE4FF", hexOf(note.pixelAt(window, 8.dp, 50.dp)))
        val icon = (16..33).flatMap { x -> (12..29).map { y -> hexOf(note.pixelAt(window, x.dp, y.dp)) } }
        assertTrue("warning icon", "#14208A" in icon)
        val sentence = composeRule.part(NOTE, SENTENCE).rect
        listOf(0xFF12152B, 0xFF7F1B04, 0xFF0B4F22).forEach {
            assertTrue("sentence has ${it.toString(16)}", window.shows(Color(it), sentence))
        }
    }

    @Test
    fun sameMeaning_showsTheReadingWithoutAWarning() {
        composeRule.setOnGround { HanVietNote("lão sư", note = "Ghi chú của bài.", Modifier.testTag(NOTE)) }

        val note = composeRule.onNodeWithTag(NOTE)
        note.assertTextEquals("Hán Việt", "lão sư", "Ghi chú của bài.")
        val window = composeRule.drawWindow()
        assertEquals("#E6E9F3", hexOf(note.pixelAt(window, 8.dp, 50.dp)))
        assertTrue(window.shows(Color(0xFF12152B), composeRule.part(NOTE, "lão sư").rect))
        assertFalse("no warning color", window.shows(Color(0xFF7F1B04), note.rect))
    }

    @Test
    fun note_keepsTheFontAndLanguageOfItsChinese() {
        composeRule.setOnGround {
            HanVietNote("lão sư", Modifier.testTag(NOTE), note = withTeacherInChinese("Viết là "))
        }

        composeRule.part(NOTE, "Viết là 老师").assertChineseKeepsItsStyle("老师")
    }

    @Test
    fun word_isNamedInChinese_inBothLooks() {
        composeRule.setOnGround {
            HanVietNote("lão sư", Modifier.testTag(NOTE), word = "老师")
            HanVietNote("đông tây", "Ghi chú của bài.", Modifier.testTag(WARNING), "đồ vật", word = "东西")
        }

        composeRule.onNodeWithTag(NOTE).assertTextEquals("Hán Việt: 老师", "lão sư")
        composeRule.part(NOTE, "Hán Việt: 老师").assertChineseKeepsItsStyle("老师")
        composeRule.part(WARNING, "Hán Việt lệch nghĩa: 东西").assertChineseKeepsItsStyle("东西")
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun word_onTwoLines_linesDoNotTouch() {
        composeRule.setOnGround {
            HanVietNote("xuất tô xa tư cơ", Modifier.width(240.dp).testTag(NOTE), word = "出租车司机")
            HanVietNote("xuất tô xa tư cơ", Modifier.width(320.dp).testTag(WARNING), "tài xế taxi", word = "出租车司机")
        }

        assertLinesDoNotTouch(NOTE, "Sino-Vietnamese reading: 出租车司机")
        assertLinesDoNotTouch(WARNING, "Misleading Sino-Vietnamese reading: 出租车司机")
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun english_fillsBothArguments() {
        composeRule.setOnGround { HanVietNote("đông tây", Modifier.testTag(NOTE), "đồ vật") }

        composeRule.onNodeWithTag(NOTE).assertTextEquals(
            "Misleading Sino-Vietnamese reading",
            "The Sino-Vietnamese reading is “đông tây”, but it means “đồ vật”.",
        )
    }

    @Test
    fun coloredArguments_colorsEachArgumentWithItsQuotes() {
        val text = coloredArguments("%2\$s là “%1\$s”.", listOf("a%2\$s" to Color.Red, "b" to Color.Green))

        assertEquals("b là “a%2\$s”.", text.text)
        fun colored(color: Color): List<String> =
            text.spanStyles.filter { it.item.color == color }.map { it.textIn(text) }
        assertEquals(listOf("“a%2\$s”"), colored(Color.Red))
        assertEquals(listOf("b"), colored(Color.Green))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_isNotCut() {
        composeRule.setOnGround(fontScale = 2f) {
            HanVietNote("đông tây", "Chữ thứ hai đọc nhẹ.", Modifier.width(328.dp).testTag(NOTE), "đồ vật", "东西")
        }

        composeRule.assertNoTextIsCut()
        assertLinesDoNotTouch(NOTE, "Hán Việt lệch nghĩa: 东西")
    }

    /** No stroke is drawn within 1 dp of the edge between two lines of [text]. The box of a line does not show that. */
    private fun assertLinesDoNotTouch(tag: String, text: String) {
        val label = composeRule.part(tag, text)
        val layout = label.textLayout()
        assertTrue("$text is on more than one line", layout.lineCount > 1)
        val rect = label.rect
        val columns = rect.left.toInt() until rect.right.toInt()
        val window = composeRule.drawWindow()
        val ground = window.getPixel(columns.first, rect.top.toInt() - 6)
        repeat(layout.lineCount - 1) { line ->
            val edge = (rect.top + layout.getLineBottom(line)).toInt()
            val drawn = (edge - 3 until edge + 3).filter { y -> columns.any { x -> window.getPixel(x, y) != ground } }
            assertEquals("$text, rows drawn at the end of line $line", emptyList<Int>(), drawn.map { it - edge })
        }
    }

    private fun AnnotatedString.Range<*>.textIn(text: AnnotatedString): String = text.text.substring(start, end)

    private companion object {
        const val NOTE = "note"
        const val WARNING = "warning"
        const val SENTENCE = "Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”."
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AppChipTestTags
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.TopBar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `LessonScreen_correct_light.md`, section 3, in the frame 411 wide. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun lessonTopBar_isWhereTheDesignHasIt() {
        composeRule.setOnGround { LessonTopBar(6, 14, {}, true, {}, Modifier.testTag(BAR)) }

        composeRule.onNodeWithTag(BAR).assertHeightIsEqualTo(56.dp)
        val exit = composeRule.onNodeWithContentDescription("Thoát bài").getUnclippedBoundsInRoot()
        assertEquals("exit", 4f, exit.left.value, 0.5f)
        val progress = composeRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(6f / 14, 0f..1f)), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals("progress left", 56f, progress.left.value, 0.5f)
        assertEquals("progress width", 201f, progress.width.value, 1f)
        val chip = composeRule
            .onNodeWithTag(AppChipTestTags.CONTAINER, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertEquals("chip left", 309f, chip.left.value, 1f)
        assertEquals("chip right", 395f, chip.right.value, 0.5f)
    }

    @Test
    fun lessonTopBar_isReadInWords() {
        composeRule.setOnGround { LessonTopBar(6, 14, {}, true, {}) }

        composeRule.onNodeWithContentDescription("Câu 6 trên 14").assertExists()
        composeRule.onAllNodesWithText("6/14").assertCountEquals(0)
        composeRule.onAllNodesWithText("6/14", useUnmergedTree = true).assertCountEquals(1)
        composeRule.onNode(isToggleable()).assertIsOn()
    }

    @Test
    fun lessonTopBar_withoutPinyinSwitch() {
        composeRule.setOnGround {
            LessonTopBar(6, 14, {}, null, {})
            LessonTopBar(7, 14, {}, false, {})
        }

        composeRule.onAllNodesWithText("Pinyin").assertCountEquals(1)
    }

    @Test
    fun lessonTopBar_callsBack() {
        val calls = mutableListOf<Any>()
        composeRule.setOnGround { LessonTopBar(6, 14, { calls += "exit" }, false, { calls += it }) }

        composeRule.onNodeWithContentDescription("Thoát bài").performClick()
        composeRule.onNodeWithText("Pinyin").performClick()
        assertEquals(listOf("exit", true), calls)
    }

    @Test
    fun lessonTopBar_noQuestions_isEmpty() {
        composeRule.setOnGround { LessonTopBar(0, 0, {}, null, {}) }

        composeRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0f, 0f..1f)), useUnmergedTree = true)
            .assertExists()
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun lessonTopBar_fontScale2_keepsAProgressBar() {
        composeRule.setOnGround(fontScale = 2f) { LessonTopBar(13, 14, {}, true, {}) }

        assertTextsAreWhole(composeRule.allDrawnTexts(), holder = Rect(0f, 0f, 1080f, 1920f))
        val progress = composeRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(13f / 14, 0f..1f)), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue("progress is ${progress.width} wide", progress.width >= 48.dp)
    }

    @Test
    fun topBar_isWhereTheDesignHasIt() {
        composeRule.setOnGround { TopBar("Đây là cái gì?", {}, Modifier.testTag(BAR)) }

        composeRule.onNodeWithTag(BAR).assertHeightIsEqualTo(56.dp)
        val title = composeRule.onNodeWithText("Đây là cái gì?")
        title.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals("title left", 56f, title.getUnclippedBoundsInRoot().left.value, 0.5f)
    }

    @Test
    fun topBar_otherNavigationAndActions() {
        var back = 0
        composeRule.setOnGround {
            TopBar(
                title = "Tên bài",
                onNavigate = { back++ },
                navigationIcon = painterResource(R.drawable.ic_history),
                navigationDescription = "Quay lại",
            ) { Text("Nộp bài", Modifier.width(80.dp)) }
        }

        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, back)
        assertEquals(395f, composeRule.onNodeWithText("Nộp bài").getUnclippedBoundsInRoot().right.value, 0.5f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun topBar_fontScale2_longTitleWraps() {
        composeRule.setOnGround(fontScale = 2f) {
            TopBar("Một tên bài rất dài, phải xuống dòng", {}, Modifier.testTag(BAR))
        }

        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithTag(BAR).assertHeightIsAtLeast(80.dp)
    }

    private companion object {
        const val BAR = "bar"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.AnswerCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AnswerCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun answerCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { AnswerCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Bạn chọn" to 2, "Đáp án" to 2, "Đúng" to 1, "老师" to 2).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text).assertCountEquals(count)
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AnswerCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.AnswerCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the answer options (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AnswerCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_answers_light.png") {
            AppTheme(darkTheme = false) { AnswerCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_answers_dark.png") {
            AppTheme(darkTheme = true) { AnswerCatalog() }
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/FeedbackCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.FeedbackCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feedbackCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { FeedbackCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Hán Việt" to 1, "Hán Việt lệch nghĩa" to 1, "Tiếp tục" to 2, "Làm lại" to 1).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text).assertCountEquals(count)
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/FeedbackCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.FeedbackCatalog
import com.vglstudio.tuthanh.core.designsystem.catalog.FinalFeedbackPanel
import com.vglstudio.tuthanh.core.designsystem.component.AnswerOption
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the feedback panel and its parts (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_feedback_light.png") {
            AppTheme(darkTheme = false) { FeedbackCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_feedback_dark.png") {
            AppTheme(darkTheme = true) { FeedbackCatalog() }
        }
    }

    /** A question with its feedback on the smallest screen, at the largest font size of Android. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun small() {
        captureRoboImage("src/test/screenshots/DesignSystem_feedback_small.png") {
            CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = 2f)) {
                AppTheme(darkTheme = false) { FeedbackOnSmallScreen() }
            }
        }
    }

    @Composable
    private fun FeedbackOnSmallScreen() = Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            LessonTopBar(current = 6, total = 14, onExit = {}, pinyinShown = true, onPinyinShownChange = {})
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(Spacing.md)) {
                AnswerOption(text = "đông và tây", state = AnswerState.Wrong, onClick = {})
            }
            FinalFeedbackPanel(modifier = Modifier.heightIn(max = PanelMaxHeight))
        }
    }

    private companion object {
        val PanelMaxHeight = 420.dp
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.TopBarCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun topBarCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { TopBarCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Câu 6 trên 14" to 3, "Thoát bài" to 6, "Nghe" to 2, "Thử lại, Nghe" to 1).forEach { (name, count) ->
            composeRule.onAllNodesWithContentDescription(name).assertCountEquals(count)
        }
        composeRule.onAllNodesWithText("Pinyin").assertCountEquals(2)
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.TopBarCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the top bars and the audio button (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_top_bars_light.png") {
            AppTheme(darkTheme = false) { TopBarCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_top_bars_dark.png") {
            AppTheme(darkTheme = true) { TopBarCatalog() }
        }
    }
}
```

**Khung cho commit test.** Cùng chữ ký với mục 3.1, thân rỗng; `enabled` mặc định là `true`, `coloredArguments` trả chuỗi rỗng, trang catalog chỉ có tiêu đề. Khung đã qua `ktlintCheck`.

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/AnswerCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AnswerCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Answer options", modifier = modifier) {
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/FeedbackCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun FeedbackCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Feedback", modifier = modifier) {
    }
}

/** The panel with the most content, as in the design `LessonScreen_wrong-final_light`. */
@Composable
internal fun FinalFeedbackPanel(modifier: Modifier = Modifier) {
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/TopBarCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TopBarCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Top bars, audio button", modifier = modifier) {
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AnswerOption.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
    enabled: Boolean = true,
) {
}

/**
 * One answer to choose from. Text in [content] takes the color and the style of the option unless it sets its own.
 * While feedback is shown an option keeps its state but takes no taps, so the caller sets [enabled] to false for
 * [AnswerState.Default] too. Put `Modifier.selectableGroup()` on the parent of the options of a question.
 */
@Composable
fun AnswerOption(
    state: AnswerState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import com.vglstudio.tuthanh.core.designsystem.R

enum class AudioButtonState {
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
) {
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/BottomSheetPanel.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString

/**
 * Panel pinned to the bottom of a question that tells whether the answer is right. [body] is null when there is
 * nothing to explain, and then takes no space. When the panel is higher than the space it gets, the title and the
 * body scroll together and [action], a button as wide as the panel, stays in sight; a line above it tells that there
 * is more to scroll to. Chinese in [title] needs its font and language on the characters themselves.
 *
 * The parent must limit the height. The ground goes on under the navigation bar, [windowInsets] keeps the content
 * above it.
 */
@Composable
fun BottomSheetPanel(
    title: AnnotatedString,
    correct: Boolean,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
}

/** A panel whose [title] has no Chinese. */
@Composable
fun BottomSheetPanel(
    title: String,
    correct: Boolean,
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
    body: (@Composable ColumnScope.() -> Unit)? = null,
) {
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanVietNote.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString

/**
 * The Sino-Vietnamese [reading] of a word. When it does not mean what the word means, [misleadingMeaning] is the real
 * meaning and the block warns about it; otherwise it is null and the block only shows the reading. [note] is an extra
 * sentence of the lesson; Chinese in it needs its font and language on the characters themselves. [word] is the word in
 * Chinese characters, for a question with the reading of more than one. A screen reader reads the block as one.
 */
@Composable
fun HanVietNote(
    reading: String,
    modifier: Modifier = Modifier,
    misleadingMeaning: String? = null,
    note: AnnotatedString? = null,
    word: String? = null,
) {
}

/** A block whose [note] has no Chinese. */
@Composable
fun HanVietNote(
    reading: String,
    note: String,
    modifier: Modifier = Modifier,
    misleadingMeaning: String? = null,
    word: String? = null,
) {
}

/**
 * Fills `%1$s`, `%2$s`... of an unformatted string resource, each argument in its color together with the quotes
 * around it. The order of the arguments may differ between languages.
 */
internal fun coloredArguments(template: String, arguments: List<Pair<String, Color>>): AnnotatedString =
    AnnotatedString("")
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/StatusBadge.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Round mark for right or wrong. [contentDescription] is null next to a text that says the same, as in
 * [BottomSheetPanel].
 */
@Composable
fun StatusBadge(correct: Boolean, modifier: Modifier = Modifier, contentDescription: String? = null) {
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/TopBar.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.vglstudio.tuthanh.core.designsystem.R

/**
 * Bar at the top of a screen: a button that leaves it, the [title], and [actions] at the end. A long title goes on
 * to more lines and makes the bar higher. The bar has no ground and no space for the status bar.
 */
@Composable
fun TopBar(
    title: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: Painter = painterResource(R.drawable.ic_close),
    navigationDescription: String = stringResource(R.string.exercise_exit_description),
    actions: @Composable RowScope.() -> Unit = {},
) {
}

/**
 * Bar at the top of every question of a lesson: leave, how far the lesson is, and the switch that shows pinyin.
 * [current] counts from 1. [pinyinShown] is null for a question that must not offer the switch.
 */
@Composable
fun LessonTopBar(
    current: Int,
    total: Int,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
}
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên bản sao của nhánh T-008 ở commit `ed2721a` (gồm T-003, T-006 đã merge) cộng code của task này.
- **Nền là code thật của T-008.** T-008 đã merge ở `f96b4d1`, `core/designsystem` giống hệt `ed2721a`, nên không phải chạy thử lại. Nhánh chính đổi `core/designsystem` sau đó thì phải chạy lại cả bảng dưới và mọi đột biến.
- **Chưa chạy:** `scripts/check.sh`, `checkModuleDependencies`, test của module khác. Phiên làm task chạy.

| Lệnh (`./gradlew ...`) | Trên | Kết quả |
| --- | --- | --- |
| `:core:designsystem:testDebugUnitTest --continue` kèm bộ lọc ở mục 4 | khung | 48 test, 41 đỏ, 7 xanh |
| `:core:designsystem:ktlintCheck` | khung | xanh |
| như dòng đầu | code của bản plan trước rà soát, chỉ đổi kiểu tham số cho biên dịch được; chạy trên code nháp của T-008, trước khi có `word`, không chạy lại | 46 test, 6 đỏ: đúng các câu về nhãn "Chưa đúng", tên loa lỗi (2 test), đường kẻ, chữ Hán ở tiêu đề và ở ghi chú |
| như dòng đầu | code | 48 test xanh |
| `:core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun` | code, trước khi sửa chiều cao dòng của nhãn có `word` | 185 test xanh, thêm đúng 7 ảnh, 20 ảnh cũ giữ nguyên mã băm |
| `:core:designsystem:verifyRoborazziDebug :core:designsystem:testDebugUnitTest :core:designsystem:ktlintCheck :core:designsystem:lintDebug` | code | xanh, 186 test; 27 ảnh qua phép so ảnh, không ghi lại ảnh nào |

- **Đối chứng:** 29 đột biến đều đỏ. Bảy đột biến của `HanVietNote.kt` (m10, m16, m21, m26 tới m29) chạy trên code và test cuối cùng. 22 đột biến còn lại chạy trước lượt sửa chiều cao dòng của nhãn có `word`; từ đó chỉ `HanVietNote.kt` và `HanVietNoteTest.kt` đổi, nên không chạy lại.
- **Ảnh:** cả bảy đều đã được mở xem, gồm hai bản tối (ở lượt rà soát). So với bản plan trước rà soát chỉ `DesignSystem_feedback_small` đổi, thêm đường kẻ trên nút. Bảy ảnh vẽ trên code T-008 thật trùng từng byte với bảy ảnh đã xem.
- **So với ảnh thiết kế:** dựng tạm màn `correct` (sáng, tối), `wrong-first` (sáng), `wrong-final` (sáng, tối) từ các thành phần này ở khung 411 x 891 rồi so điểm ảnh; test tạm đã xóa. Việc so này làm trước lượt sửa sau rà soát và không làm lại, vì lượt sửa chỉ đổi hình của bảng khi còn nội dung phải cuộn. Vị trí, cỡ, màu, chỗ ngắt dòng khớp.

| Vùng | Điểm ảnh khác rõ |
| --- | --- |
| Thanh bài học | 1,1% |
| Loa | tối đa 0,01% |
| Ba lựa chọn | 0,7 tới 0,9% |
| Bảng phản hồi | 2,1 tới 4,2%, gồm nút cờ và câu có chữ Hán mà bản dựng tạm không có |

- Ngoài hai khác biệt ở mục 3.1, chữ của code mảnh hơn ảnh thiết kế một chút và khoảng cách trong "Hán Việt" rộng hơn khoảng 1 dp. Cỡ và độ đậm khai báo khớp `components.md`; có thể do trình duyệt và Robolectric vẽ chữ khác nhau, chưa kiểm chứng.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Nhiều phần trong một module, thêm API công khai |
| B. Độ rõ của yêu cầu | 1 | Thiết kế có đủ số liệu; AI tự chọn hình của loa lỗi tải và Hán Việt cùng nghĩa |
| C. Khả năng kiểm chứng tự động | 1 | Cỡ, màu, ngữ nghĩa, cuộn đều có test; TalkBack thật phải chờ màn dùng nó |
| D. Ảnh hưởng chéo | 1 | Chỉ thêm file; dùng thành phần của T-007, T-008 mà không sửa |
| E. Độ mới của kỹ thuật | 1 | Lặp lại cách làm của T-007; mới ở chỗ bảng có vùng cuộn và nút ghim |
| **Tổng** | 6 | **Mức: Cao**, do điểm chặn |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: không sửa file nào, chỉ thêm vào `:core:designsystem`.
- **T-008** phải merge trước: code dùng `HanziText`, test dùng `ToneTestSupport.kt`, và ảnh `DesignSystem_answers_*` có chữ Hán vẽ bằng phông của T-008.
- **T-010** cùng module, khác file. Mỗi trang catalog là một file riêng, không có danh sách trang chung; mỗi ticket có file chữ riêng. T-010 sửa `ProgressBar`, nên làm đổi hình của `LessonTopBar`: ticket merge sau ghi lại `DesignSystem_top_bars_light`, `DesignSystem_top_bars_dark`, `DesignSystem_feedback_small`. T-010 chạy sau thì ba ảnh này phải có trong mục 3.2 của nó. `TopBarTest` tìm thanh tiến độ bằng `ProgressBarRangeInfo`, nên `ProgressBar` mới phải giữ thông tin đó.
- Đề xuất thứ tự chạy: T-008, T-009, T-010.
- Chưa đề xuất về dự án mẫu: các thành phần này là của màn bài học.

**Cho ticket sau:**

- T-012: đặt `BottomSheetPanel` trong cha có giới hạn chiều cao; trong cha cao vô hạn thì vùng cuộn báo lỗi. Bảng tự chừa thanh điều hướng, nơi gọi không cộng thêm.
- T-012: bảng mở thì truyền `enabled = false` cho mọi lựa chọn; đặt `Modifier.selectableGroup()` ở cha của các lựa chọn; tự làm phần trình đọc màn hình tự đọc khi bảng hiện (KB-43); dùng lại khóa `exercise_feedback_correct`.
- T-012: `WindowInsets.navigationBars` không gồm tai thỏ. Khi xoay ngang, truyền `windowInsets` rộng hơn cho bảng nếu cần, ví dụ gộp thêm `WindowInsets.displayCutout`.
- T-012, T-014: chữ Hán trong chữ của bài thì dựng `AnnotatedString`, đặt kiểu chữ trên đúng đoạn chữ Hán. Có hai trường hợp:
  - Câu giải thích và `note` (`bodyMedium`, `bodyLarge`): dùng nguyên `AppTheme.textStyles.hanziInline.toSpanStyle()`, cỡ 16. Thiết kế ghi 西 trong câu `bodyMedium` là `hanziInline` (`LessonScreen_correct_light.md`, `BottomSheetPanel`).
  - Tiêu đề của bảng (`titleLarge`, "Chưa đúng. Đáp án: 老师"): thêm `.copy(fontSize = TextUnit.Unspecified)` để chữ Hán to bằng tiêu đề, như `withTeacherInChinese` trong `QuestionTestSupport.kt`. Thiết kế không vẽ tiêu đề có chữ Hán; 16 trong dòng chữ 22 thì đáp án nhỏ hơn chữ quanh nó.
  - Chữ Hán cỡ 16 trong chữ có dòng thấp hơn 20 (`labelMedium`, `labelSmall`, `bodySmall`) thì đặt `lineHeight` của `hanziInline` cho cả đoạn, như nhãn của `HanVietNote`, không thì hai dòng chạm nhau.
- T-012: `SinoVietnamese.note` của `:core:api` là `String?`, còn `HanVietNote` có một bản nhận `AnnotatedString?` và một bản nhận `String` không null. Đổi sang `AnnotatedString?` trước khi truyền, đánh dấu đoạn chữ Hán. Không đổi bản `String` thành `String?`: `note = null` khi đó nhập nhằng.
- T-012: câu có từ hai từ trở lên có âm Hán Việt thì truyền `word` (chữ Hán của từ) cho mỗi `HanVietNote`; chỉ một từ thì để `null`. Không truyền chuỗi rỗng: nhãn khi đó thành "Hán Việt: " mà không có chữ nào sau.
- T-013, T-021: truyền tên riêng cho từng loa (`contentDescription`), ví dụ "Nghe chậm"; loa lỗi tự đọc "Thử lại, Nghe chậm". Chữ "Nghe chậm" đã có khóa `exercise_action_listen_slow` trong `design/README.md`, không tạo khóa mới.
- T-021: thêm trạng thái chờ tải vào `AudioButton` ở `:core:designsystem`; đã ghi vào mục File chính của ticket.
- T-021: `stateDescription` của loa đổi khi con trỏ đọc đang ở loa có thể làm trình đọc nói đè lên tiếng; kiểm trên máy thật.

## 7. Điều kiện dừng riêng

- T-008 chưa merge: không bắt đầu.
- Trên code T-008 đã merge, một số đo ở mục 3.1 chỉ đạt được bằng cách đổi số trong test hay đổi token: dừng. Hàm phụ trợ của T-008 đổi tên hay chữ ký thì chỉ sửa lời gọi, không dừng.
- Một ảnh chuẩn cũ đổi quá ngưỡng so ảnh: dừng.

## 8. Câu hỏi cho người duyệt

1. Loa lỗi tải: nền `surface`, viền `outline`, biểu tượng `ic_replay`, không dùng đỏ? Thiết kế không vẽ trạng thái này. Đề xuất: đồng ý, vì đỏ dễ hiểu nhầm là trả lời sai. Trả lời (AI theo ADR-1008): đồng ý.
2. Hán Việt cùng nghĩa: nền `surfaceVariant`, không biểu tượng? Thiết kế không vẽ. Đề xuất: đồng ý, để phân biệt rõ với dạng cảnh báo. Trả lời (AI theo ADR-1008): đồng ý.
3. Ở chữ 200%, bảng phản hồi cuộn được: có cần dấu hiệu báo còn nội dung không? Trả lời (AI theo ADR-1008): có, vẽ đường kẻ trên vùng nút khi còn cuộn được. Lý do: trong ảnh `DesignSystem_feedback_small` trước đó, phần chữ bị cắt chỉ còn một chấm nhỏ, người học dễ bỏ lỡ cả lời giải thích.
4. Chữ của sáu khóa mới. Trả lời (AI theo ADR-1008): duyệt cả sáu khóa.

| Khóa | Tiếng Việt | Tiếng Anh |
| --- | --- | --- |
| `exercise_progress_description` | Câu %1$d trên %2$d | Question %1$d of %2$d |
| `exercise_listen_playing` | Đang phát | Playing |
| `exercise_listen_failed` | Chưa tải được tiếng | Audio could not be loaded |
| `exercise_listen_retry` | Thử lại | Try again |
| `exercise_hanviet_label` | Hán Việt | Sino-Vietnamese reading |
| `exercise_answer_wrong_description` | Chưa đúng | Not correct |

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-03.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-03, phiên bản plan 1

- **Kết quả:** đã merge (aaa4c19)
- **Nhánh, PR:** `claude/T-009-thanh-phan-cau-hoi`, PR #21
- **Đã làm:** sáu thành phần của màn câu hỏi, ba trang catalog, chữ hai ngôn ngữ; 30 file mới, đúng mục 3.2, file chữ trùng từng chữ với khối code của plan
- **Test viết trước:** 48 test ở 2b10cc6, 41 đỏ đúng lý do, 7 xanh sẵn như plan ghi. Code ở 820389e không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú; đã mở cả 7 ảnh
- **Kết quả CI:** xanh ngay vòng đầu, ảnh vẽ trên macOS khớp với Linux; trên máy `scripts/check.sh` qua, 2920 test, 120 ảnh, `:app:assembleStagingRelease` qua; 13/13 đột biến mà mục 4 yêu cầu chạy lại đều đỏ đúng test
- **Lệch so với plan:** Không có
- **Việc còn lại:** trang catalog chưa có dạng "Hán Việt: 老师", ảnh của T-012 dùng dạng đó; câu trả lời dài ở chữ 200% mới kiểm với nhãn tiếng Việt, T-014 kiểm thêm nhãn tiếng Anh "Your answer"
- **Cần người xem:** 7 ảnh chuẩn mới `DesignSystem_answers_*`, `DesignSystem_feedback_*`, `DesignSystem_top_bars_*`
