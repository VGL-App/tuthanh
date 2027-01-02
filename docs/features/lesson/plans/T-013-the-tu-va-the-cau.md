---
ticket: T-013
title: Module core:exercise, thẻ từ và thẻ câu
status: draft
version: 1
risk_score: 9
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer:
cross_reviewer:
approved_at:
lane:
---

# PLAN T-013: THẺ TỪ VÀ THẺ CÂU

## 1. Tóm tắt

Thêm dạng `intro` vào `:core:exercise`: `IntroCard` vẽ thẻ từ và thẻ câu, với hai thành phần mới là `MeaningCard` (nghĩa kèm hình) và `GlossTable` (nghĩa từng từ). Ở `:core:designsystem`, `ToneWordHeadline` có thêm hai tham số `largest` và `smallest`, để từ dài nhỏ lại thay vì bị ngắt. Toàn bộ code, test và khung nằm trong plan, đã chạy thử (mục 4.1). Kiểm bằng 62 test mới và 11 ảnh chuẩn mới; không ảnh có sẵn nào đổi.

**Nền và điều kiện chạy.** Plan viết cho `origin/main` sau khi **cả T-014 và T-022 đã merge**; thứ tự chạy là T-014, T-022, T-013. T-014 merge (`b478376`, #32) đúng lúc plan được viết xong, T-022 thì chưa, nên đã thử trên bản sao: `0f1227b` cộng code thử của T-014 (`693d983`) và của T-022 (`10ce0b9`). Hai mã commit sau chỉ có trong bản sao; `core/` và `app/` của `693d983` giống hệt `b478376`. Thiếu một trong hai task thì không bắt đầu. Plan cần:

| Cần có trên nhánh chính | Từ | Dùng ở |
| --- | --- | --- |
| `centeredPart` của `ExerciseType`; `wordLengths` của `ToneWordHeadline`; câu ngắt dòng giữa hai từ | T-014 | `IntroCard.kt`, `ToneWordHeadline.kt` |
| `StillFrame` có `types` và `pinyinShown`; `types` của `SoundTestBase` ghi đè được; `assertNoWordIsBroken` | T-014 | Các file test |
| Tham số `current: Int = 6` của `StillFrame` trong `FrameFixture.kt` | T-022 | `IntroCardFixture.kt` |

T-022 merge với tên khác cho tham số `current` thì chỉ sửa một dòng trong `CardFrame` của `IntroCardFixture.kt`, không thêm tham số thứ hai vào `StillFrame`.

## 2. Hiểu yêu cầu

Ticket xử lý các kịch bản sau trong `features/lesson/spec.md`:

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-12 | Thẻ từ: chữ, pinyin, loa, nghĩa, hình nếu có, Hán Việt kèm dòng lệch nghĩa nếu có | Phần nào không có dữ liệu thì bỏ hẳn, không để chỗ trống. Hình chưa tải xong, tải lỗi hay không đọc được thì chỉ còn nghĩa |
| KB-12 | Thẻ câu: cả câu, pinyin, nghĩa, nghĩa từng từ, nghe thường và chậm | Bảng nghĩa có một hàng cho mỗi từ khác nhau. Dấu câu và chữ không có từ trong bài thì không có hàng |
| KB-12 | Nút "Tiếp tục" bấm được ngay, thẻ không tính điểm | Khung và `LessonRun` đã làm (T-011, T-012). Task này kiểm lại bằng thẻ thật |
| KB-43 | 360 x 640, chữ 200%, cỡ chữ Hán lớn nhất, xoay ngang, chế độ tối, trình đọc màn hình | Phần của hai thẻ. Bảng phản hồi và dấu đúng sai không có ở thẻ, do test có sẵn kiểm |

Ngoài phạm vi, theo ticket: thẻ ngữ pháp của KB-12 (lát 3); lưu từ và tra từ từ thẻ (lát 5).

Thiết kế tham chiếu: `features/lesson/design/README.md`, mục 2.1, 3 và 6; `features/lesson/design/context/`: `LessonScreen_intro-word_light.md`, `LessonScreen_intro-sentence_light.md`, `components.md`, mục 4, phần `MeaningCard`, `GlossTable`. Ảnh trong `design/screens/`: `LessonScreen_intro-word_light`, `LessonScreen_intro-sentence_light`. Hai thẻ không có ảnh thiết kế tối, ảnh khung nhỏ hay ảnh chữ lớn.

ADR liên quan: ADR-0001, ADR-0008, ADR-0020, ADR-0024, ADR-0031, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write, kể cả các file ghi "Sửa" ở mục 3.2: khối code là toàn bộ nội dung mới của file.

**So nền trước khi ghi đè.** Với mỗi file "Sửa", chạy `git rev-parse --short=10 HEAD:<tệp>` và so với bảng này. Khớp thì ghi đè. Không khớp thì nhánh chính khác nền đã thử: giữ phần của nhánh chính, chỉ đưa phần thay đổi của T-013 vào, rồi chạy lại mọi dòng đột biến của file đó (mục 4).

| File "Sửa" | Mã nội dung ở nền đã thử |
| --- | --- |
| `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWordHeadline.kt` | `39f14053a5` |
| `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordHeadlineTest.kt` | `ef0dfb7108` |

**Dạng bài.**

- `IntroCard` và module Hilt (`@Binds @IntoSet`) ở cùng file, theo lời dặn của plan T-012, mục 6. `ExerciseTypeRegistry` không phải sửa.
- `centeredPart = 1`: phần ngay sau tiêu đề (từ kèm loa, hay cả thẻ câu) đứng giữa chỗ trống, các phần sau sát đáy như thiết kế.
- Thẻ không tự phát tiếng: `openingSound` của `IntroExercise` là `null` từ T-011, tiếng chỉ phát khi chạm.
- Dòng cuối của thẻ từ trong thiết kế là `explanation` của câu, vẽ một lần sau mọi khối. Rỗng hay toàn khoảng trắng thì bỏ. Ghi chú Hán Việt (`sinoVietnamese.note`) nằm trong `HanVietNote`.
- Một câu `intro` có nhiều khối thì mỗi khối có tiêu đề riêng. Từ hai thẻ từ trở lên, mỗi từ vẽ tối đa cỡ Large để còn chỗ; một thẻ từ đi cùng thẻ câu thì vẫn cỡ như khi đứng một mình.
- Mỗi chỗ có loa nằm trong một `SoundsWithNotice` (plan T-021, mục 6).
- Thẻ câu dựng `SentencePiece` thẳng từ `tokens`, vì `tokens` đã có ranh giới từ (plan T-014, mục 6). Hai nút nghe rộng bằng nhau; một nút không đủ chỗ cho một dòng thì hai nút xếp dọc.

**`MeaningCard`.**

- Hình 140 x 140 bên trái, nghĩa bên phải. Từ dài nhất của nghĩa không vừa cạnh hình thì nghĩa xuống dưới hình. Nghĩa tiếng Việt dài nhất đã thử ("đường nghiêng") vẫn vừa ở khung 360, chữ 200%; chỉ tên nước ngoài như "Singapore" mới phải xuống.
- Hình lấy bằng `question.imageOf(path)`, không gọi `RemoteAssets` trong giao diện (plan T-012, mục 6). `null` thì thẻ chỉ có nghĩa.
- File đã có thì giữ chỗ cho hình trong lúc đọc, để nghĩa không nhảy. Đọc không được thì bỏ chỗ đó.
- `readPicture` là hàm `suspend`, đọc bằng `BitmapFactory` trên `Dispatchers.IO`, vì repo không có thư viện tải ảnh và plan không thêm. Nó đọc cỡ trước, kiểm thẻ còn trên màn không (`ensureActive`), rồi đọc điểm ảnh ở cỡ nhỏ hơn (`inSampleSize`). Lần đọc điểm ảnh đang chạy dở thì không ngắt giữa chừng được, chỉ bỏ kết quả.
- Chế độ tối: hình có nền `onSurfaceVariant` (README thiết kế, mục 3), vì nét tối của hình chìm vào thẻ tối.
- Hình không có chữ cho trình đọc màn hình: nghĩa ngay bên cạnh đã nói điều đó.

**`GlossTable`.**

- Ba cột chữ, pinyin, nghĩa. Cột chữ rộng ít nhất 72 dp như thiết kế, rộng hơn theo từ dài nhất; mọi hàng dùng chung cột.
- Một ô nào đó phải ngắt giữa từ thì mọi hàng xếp dọc, không chỉ hàng đó.
- Tắt Pinyin thì cột pinyin để trống, không dồn cột, nên bảng không nhảy khi bật tắt.
- Trình đọc màn hình đọc mỗi hàng thành một mục: chữ, pinyin, nghĩa.

**Sửa `ToneWordHeadline` (`:core:designsystem`, module core).** Trước đây thành phần này chỉ chọn trong ba cỡ Display, DisplayCompact, Large; từ không vừa ở Large thì bị ngắt làm hai dòng. Ở khung 360, chữ 200%, `公共汽车` bị ngắt như vậy. Thay đổi:

| Phần | Đổi gì | Mặc định |
| --- | --- | --- |
| `largest: ToneWordSize` | Không chọn cỡ nào lớn hơn cỡ này. Cửa sổ thấp vẫn có thể ép xuống nhỏ hơn | `Display`: như cũ |
| `smallest: ToneWordSize` | Cho phép xuống dưới Large. Khi loa đã xuống dòng riêng, từ lấy cỡ lớn nhất còn vừa một dòng | `Large`: như cũ |
| `HeadlineLayout.BelowSmaller(size)` (nội bộ) | Loa ở dòng riêng, từ nhỏ hơn Large. `Below` giữ nghĩa cũ | |
| `chooseHeadline` (nội bộ) | Nhận hai tham số trên | Như trên |

Nơi gọi có sẵn (`ChooseMeaning`, `ToneWordCatalog`, dạng giả trong test) không truyền hai tham số nên vẽ như cũ. Thẻ từ dùng `smallest = Small`. Từ không vừa một dòng cả ở Small (đã thử `中华人民共和国`, bảy âm tiết, khung 360, chữ 200%) thì ngắt thành hai dòng ở Small, không bị cắt.

**Chữ hiển thị.** File `strings_intro_card.xml`, hai khóa, đúng bảng chữ ở `design/README.md`, mục 2.1. Chữ của hai nút nghe đã có từ T-021.

| Khóa | en | vi |
| --- | --- | --- |
| `exercise_intro_word_title` | New word | Từ mới |
| `exercise_intro_sentence_title` | New sentence | Câu mới |

**Khác thiết kế, có chủ ý.**

| Chỗ khác | Nguyên nhân | Vì sao để nguyên |
| --- | --- | --- |
| Nội dung cao hơn khoảng 4 tới 8 dp | Vùng cuộn của khung có đệm đáy 16, thiết kế 8 (T-012) | Đổi thì mọi dạng bài đổi theo. T-017 xem lại khi ghép màn |
| Chữ Hán lớn gần pinyin hơn | Thành phần chữ kèm thanh của `:core:designsystem` (T-008) | Dùng chung cho mọi màn |
| Pinyin trong lời giải thích không tô màu thanh | Dữ liệu không đánh dấu đoạn nào là pinyin | Phải thêm trường vào hợp đồng dữ liệu trước. Chưa có ticket |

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
 * No size is over [largest]. [smallest] may be under [ToneWordSize.Large] for a word that should rather get smaller than
 * break: with [trailing] on its own line, it then has the largest size that fits on one line.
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
    largest: ToneWordSize = ToneWordSize.Display,
    smallest: ToneWordSize = ToneWordSize.Large,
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
            largest = largest,
            smallest = smallest,
            wordWidth = { toneWordWidth(measurer, syllables, it.metrics(hanziScale), showPinyin) },
        )
        val beside = layout is HeadlineLayout.Beside
        val room = if (beside && constraints.hasBoundedWidth) {
            loose.copy(maxWidth = constraints.maxWidth - sideWidth)
        } else {
            loose
        }
        val word = subcompose(HeadlineSlot.Word) {
            ToneWord(
                syllables = syllables,
                size = layout.size,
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
    val size: ToneWordSize

    data class Beside(override val size: ToneWordSize) : HeadlineLayout

    /** The trailing part is on its own line. */
    data object Below : HeadlineLayout {
        override val size = ToneWordSize.Large
    }

    /** [Below], with a word that would break in the large size. */
    data class BelowSmaller(override val size: ToneWordSize) : HeadlineLayout
}

/** Widths are in px. [sideWidth] is the trailing part with the gap before it, 0 without a trailing part. */
internal fun chooseHeadline(
    windowHeight: Dp,
    feedbackOpen: Boolean,
    available: Int,
    sideWidth: Int,
    largest: ToneWordSize = ToneWordSize.Display,
    smallest: ToneWordSize = ToneWordSize.Large,
    wordWidth: (ToneWordSize) -> Int,
): HeadlineLayout {
    val largestHere = when {
        windowHeight >= TallWindow -> ToneWordSize.Display
        feedbackOpen -> ToneWordSize.Large
        else -> ToneWordSize.DisplayCompact
    }
    // The sizes are declared from the largest to the smallest.
    val sizes = ToneWordSize.entries
    sizes.filter { it in maxOf(largestHere, largest)..ToneWordSize.Large }
        .firstOrNull { wordWidth(it) + sideWidth <= available }
        ?.let { return HeadlineLayout.Beside(it) }
    val size = sizes.filter { it in ToneWordSize.Large..smallest }.firstOrNull { wordWidth(it) <= available }
        ?: smallest
    return if (size == ToneWordSize.Large) HeadlineLayout.Below else HeadlineLayout.BelowSmaller(size)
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

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/GlossTable.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/**
 * What each of [words] is read like and means, in three columns. When one cell would have to break inside a word, every
 * row puts its parts under each other. Without [showPinyin] the column stays empty, so nothing moves with the switch. A
 * screen reader reads a row as one.
 */
@Composable
internal fun GlossTable(words: List<Word>, modifier: Modifier = Modifier, showPinyin: Boolean = true) {
    val columns = columnsOf(words)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
    ) {
        words.forEachIndexed { index, word ->
            Box {
                GlossRow(word, columns, showPinyin)
                if (index > 0) {
                    HorizontalDivider(thickness = StrokeWidth.hair, color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun GlossRow(word: Word, columns: GlossColumns, showPinyin: Boolean) {
    Layout(
        content = {
            HanziText(word.hanzi, color = MaterialTheme.colorScheme.onSurface)
            Box { if (showPinyin) PinyinText(word.toneSyllables, style = AppTheme.textStyles.pinyinMedium) }
            Text(
                text = withChinese(word.meaning),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .heightIn(min = Sizes.touch + Spacing.md)
            .padding(vertical = Spacing.sm),
    ) { parts, constraints ->
        val gap = Spacing.smd.roundToPx()
        val share = (constraints.maxWidth - columns.hanzi - 2 * gap) / 2
        val isBeside = share >= maxOf(columns.pinyin, columns.meaning)
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val cells = parts.mapIndexed { index, part ->
            part.measure(if (isBeside && index > 0) loose.copy(maxWidth = share) else loose)
        }
        val content = if (isBeside) cells.maxOf { it.height } else cells.sumOf { it.height }
        val height = maxOf(content, constraints.minHeight)
        layout(constraints.maxWidth, height) {
            if (isBeside) {
                val starts = listOf(0, columns.hanzi + gap, columns.hanzi + share + 2 * gap)
                cells.forEachIndexed { index, cell -> cell.placeRelative(starts[index], (height - cell.height) / 2) }
            } else {
                var top = (height - content) / 2
                cells.forEach { cell ->
                    cell.placeRelative(0, top)
                    top += cell.height
                }
            }
        }
    }
}

/** What the cells of each column need in px, the same for every row. [meaning] is its longest word. */
private data class GlossColumns(val hanzi: Int, val pinyin: Int, val meaning: Int)

@Composable
private fun columnsOf(words: List<Word>): GlossColumns {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val hanziScale = LocalHanziScale.current.coerceIn(1f, MAX_HANZI_SCALE)
    val pinyinStyle = AppTheme.textStyles.pinyinMedium
    val meaningStyle = MaterialTheme.typography.titleMedium
    val hanziStyle = AppTheme.textStyles.hanziMedium.let { it.copy(fontSize = it.fontSize * hanziScale) }

    fun widthOf(text: String, style: TextStyle) =
        measurer.measure(text, style, softWrap = false, maxLines = 1).size.width

    return GlossColumns(
        hanzi = maxOf(density.minHanziWidth, words.maxOf { widthOf(it.hanzi, hanziStyle) }),
        // Each syllable is a text of its own, and any but the first may get an apostrophe.
        pinyin = words.maxOf { word -> word.syllables.sumOf { widthOf("'" + it.pinyin, pinyinStyle) } },
        meaning = words.maxOf { word -> word.meaning.split(' ').maxOf { widthOf(it, meaningStyle) } },
    )
}

private val Density.minHanziWidth: Int get() = Sizes.markerWidth.roundToPx()
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.HanVietNote
import com.vglstudio.tuthanh.core.designsystem.component.SentenceLine
import com.vglstudio.tuthanh.core.designsystem.component.SentencePiece
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject

/** A new word or a new sentence to look at, without anything to answer (spec lesson, KB-12). */
internal class IntroCard @Inject constructor() : ExerciseType<IntroExercise> {
    override val type = ExerciseTypes.INTRO

    override val centeredPart = 1

    @Composable
    override fun Content(question: Question<IntroExercise>) {
        val blocks = question.exercise.blocks
        val isOnlyWord = blocks.count { it is IntroBlock.WordCard } == 1
        blocks.forEach { block ->
            when (block) {
                is IntroBlock.WordCard -> WordCard(question, block, isOnlyWord)
                is IntroBlock.SentenceCard -> SentenceCard(question, block)
            }
        }
        question.exercise.explanation?.takeIf { it.isNotBlank() }?.let { explanation ->
            Text(
                text = withChinese(explanation, inlineSize = true),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
internal interface IntroCardModule {
    @Binds
    @IntoSet
    fun introCard(type: IntroCard): ExerciseType<*>
}

/** A word that is not the [isOnlyWord] of the question is smaller, to leave room for the others. */
@Composable
private fun WordCard(question: Question<*>, card: IntroBlock.WordCard, isOnlyWord: Boolean) {
    val word = card.word
    val sound = word.audio?.let { Sound(it) }
    QuestionTitle(stringResource(R.string.exercise_intro_word_title))
    SoundsWithNotice(question.audio, listOfNotNull(sound)) {
        ToneWordHeadline(
            syllables = word.toneSyllables,
            showPinyin = question.showPinyin,
            largest = if (isOnlyWord) ToneWordSize.Display else ToneWordSize.Large,
            smallest = ToneWordSize.Small,
            trailing = { if (sound != null) SoundButton(question.audio, sound) },
        )
    }
    MeaningCard(meaning = word.meaning, picture = card.image?.let { question.imageOf(it) })
    word.sinoVietnamese?.let { reading ->
        HanVietNote(
            reading = reading.reading,
            misleadingMeaning = word.meaning.takeUnless { reading.sameMeaning },
            note = reading.note?.let { withChinese(it, inlineSize = true) },
        )
    }
}

@Composable
private fun SentenceCard(question: Question<*>, card: IntroBlock.SentenceCard) {
    val sounds = listOf(Sound(card.audio), Sound(card.audio, slow = true))
    val words = card.tokens.mapNotNull { question.words[it.wordId] }.distinctBy { it.id }
    QuestionTitle(stringResource(R.string.exercise_intro_sentence_title))
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        SentenceLine(pieces = card.piecesWith(question.words), showPinyin = question.showPinyin)
        Text(
            text = withChinese(card.meaning),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
        )
        SoundsWithNotice(question.audio, sounds) {
            EqualWidths { sounds.forEach { SoundTextButton(question.audio, it) } }
        }
        if (words.isNotEmpty()) GlossTable(words, showPinyin = question.showPinyin)
    }
}

private fun IntroBlock.SentenceCard.piecesWith(words: Map<String, Word>): List<SentencePiece> = tokens.map { token ->
    words[token.wordId]?.let { SentencePiece.Word(it.toneSyllables) } ?: SentencePiece.Plain(token.text)
}

/** The parts share the width, or go under each other when one of them would need a second line. */
@Composable
private fun EqualWidths(content: @Composable () -> Unit) {
    Layout(content) { parts, constraints ->
        val gap = Spacing.sm.roundToPx()
        val share = (constraints.maxWidth - gap * (parts.size - 1).coerceAtLeast(0)) / parts.size.coerceAtLeast(1)
        val isBeside = parts.all { it.maxIntrinsicWidth(Constraints.Infinity) <= share }
        val placeables = parts.map { it.measure(Constraints.fixedWidth(if (isBeside) share else constraints.maxWidth)) }
        val height = when {
            placeables.isEmpty() -> 0
            isBeside -> placeables.maxOf { it.height }
            else -> placeables.sumOf { it.height } + gap * (placeables.size - 1)
        }
        layout(constraints.maxWidth, height) {
            var offset = 0
            placeables.forEach { part ->
                if (isBeside) part.placeRelative(offset, 0) else part.placeRelative(0, offset)
                offset += gap + if (isBeside) part.width else part.height
            }
        }
    }
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/MeaningCard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private val PictureSize: Dp = Sizes.pad / 2

/** Finds the picture in a test, once it is drawn. */
internal const val PICTURE_TAG = "picture"

/**
 * What a word means, beside its [picture], or under it when a word of the meaning is too wide for the rest of the line.
 * Without a file, or with one that is no picture, only the meaning shows. The picture says nothing to a screen reader:
 * the meaning does. [read] gives up when the card leaves the screen.
 */
@Composable
internal fun MeaningCard(
    meaning: String,
    picture: File?,
    modifier: Modifier = Modifier,
    read: suspend (File, Int) -> ImageBitmap? = { file, sizePx -> readPicture(file, sizePx) },
) {
    Layout(
        content = {
            Text(
                text = withChinese(meaning),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall,
            )
            if (picture != null) key(picture) { Picture(picture, read) }
        },
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.md))
            .padding(horizontal = Spacing.md, vertical = Spacing.smd),
    ) { parts, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val image = parts.drop(1).map { it.measure(loose) }.singleOrNull()
        val gap = Spacing.md.roundToPx()
        val side = if (image == null) 0 else image.width + gap
        val isBeside = image == null || parts.first().longestWord() <= constraints.maxWidth - side
        val text = parts.first().measure(
            if (isBeside) loose.copy(maxWidth = constraints.maxWidth - side) else loose,
        )
        val imageHeight = image?.height ?: 0
        val height = if (isBeside) maxOf(imageHeight, text.height) else imageHeight + gap + text.height
        layout(constraints.maxWidth, height) {
            if (isBeside) {
                image?.placeRelative(0, (height - imageHeight) / 2)
                text.placeRelative(side, (height - text.height) / 2)
            } else {
                image?.placeRelative(0, 0)
                text.placeRelative(0, height - text.height)
            }
        }
    }
}

private fun Measurable.longestWord() = minIntrinsicWidth(Constraints.Infinity)

private sealed interface PictureState {
    data object Opening : PictureState

    data class Open(val bitmap: ImageBitmap) : PictureState

    data object Broken : PictureState
}

/** Keeps its place while the file is being read. Nothing is left of it when that fails. */
@Composable
private fun Picture(file: File, read: suspend (File, Int) -> ImageBitmap?) {
    val sizePx = with(LocalDensity.current) { PictureSize.roundToPx() }
    val state by produceState<PictureState>(PictureState.Opening, file) {
        value = read(file, sizePx)?.let { PictureState.Open(it) } ?: PictureState.Broken
    }
    if (state == PictureState.Broken) return
    Box(
        modifier = Modifier
            .size(PictureSize)
            .clip(RoundedCornerShape(Radius.sm))
            .background(pictureBackground()),
    ) {
        (state as? PictureState.Open)?.let { open ->
            Image(
                bitmap = open.bitmap,
                contentDescription = null,
                modifier = Modifier.size(PictureSize).testTag(PICTURE_TAG),
            )
        }
    }
}

/** The pictures are drawn for a light page, with dark lines that a dark card would swallow. */
@Composable
private fun pictureBackground(): Color {
    val colors = MaterialTheme.colorScheme
    return if (colors.surface.luminance() < 0.5f) colors.onSurfaceVariant else Color.Transparent
}

/**
 * Null when [file] is no picture. Runs in the background. A picture much larger than [sizePx] is made smaller while
 * reading, to save memory. Its pixels are not read anymore once the caller is cancelled.
 */
internal suspend fun readPicture(
    file: File,
    sizePx: Int,
    decode: (
        File,
        BitmapFactory.Options,
    ) -> Bitmap? = { from, options -> BitmapFactory.decodeFile(from.path, options) },
): ImageBitmap? = withContext(Dispatchers.IO) {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    decode(file, options)
    ensureActive()
    val times = maxOf(options.outWidth, options.outHeight) / sizePx
    options.inJustDecodeBounds = false
    options.inSampleSize = Integer.highestOneBit(times.coerceAtLeast(1))
    decode(file, options)?.asImageBitmap()
}
```

`core/exercise/src/main/res/values-vi/strings_intro_card.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_intro_word_title">Từ mới</string>
    <string name="exercise_intro_sentence_title">Câu mới</string>
</resources>
```

`core/exercise/src/main/res/values/strings_intro_card.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_intro_word_title">New word</string>
    <string name="exercise_intro_sentence_title">New sentence</string>
</resources>
```

**Trả lại khi có lỗi.** Chưa màn nào dùng hai thẻ: revert commit squash là đủ. Sau khi T-017 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneWordHeadline.kt` | Tham số `largest`, `smallest`; `HeadlineLayout.BelowSmaller` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/GlossTable.kt` | Bảng chữ, pinyin, nghĩa |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCard.kt` | Dạng bài, module Hilt, thẻ từ, thẻ câu |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/MeaningCard.kt` | Nghĩa kèm hình, `readPicture` |
| Tạo | `core/exercise/src/main/res/values-vi/strings_intro_card.xml` | Chữ tiếng Việt |
| Tạo | `core/exercise/src/main/res/values/strings_intro_card.xml` | Chữ tiếng Anh |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardFixture.kt` | Từ, câu, hình mẫu; `CardFrame` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardLessonTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardScreenshotTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardSmallScreenTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/MeaningCardTest.kt` | Test ở mục 4 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordHeadlineTest.kt` | Bốn test mới; tách thân của `measuredWidth_isTheDrawnWidth` (mục 3.5) |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-sentence-long_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-sentence_dark.png` | Ảnh chuẩn mới: chế độ tối |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-sentence_large-text.png` | Ảnh chuẩn mới: chữ 200%, cỡ chữ Hán lớn nhất |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-sentence_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-sentence_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-word-plain_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-word_dark.png` | Ảnh chuẩn mới: chế độ tối |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-word_large-text.png` | Ảnh chuẩn mới: chữ 200%, cỡ chữ Hán lớn nhất |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-word_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-word_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_intro-words_large-text.png` | Ảnh chuẩn mới: chữ 200%, cỡ chữ Hán lớn nhất |

Không sửa `FrameFixture.kt`: thẻ dùng tham số `current` mà T-022 thêm.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm đường dẫn nào; tiếng và hình của thẻ vẫn tải qua `LessonFiles` như T-011
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ. Không ảnh nào có bóng mờ nên không dự kiến lệch, nhưng chưa kiểm trên Linux.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong 11 ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `core/exercise/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code (không phải commit test), chép về `core/exercise/src/test/screenshots/<Tên>.png`, bỏ hậu tố `_actual`. Chỉ làm khi đã mở ảnh `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

Từ `scripts/existing-tests.py`, chạy trên bản sao nói ở mục 1, có sẵn code của plan: 11 test dùng tên của file "Sửa" duy nhất trong code chính, `ToneWordHeadline.kt`. Bảng dưới kể các test khẳng định hành vi của nó. `NativeAdCardTest.small_heightIs106dp_everyWindow_landscape360` chỉ trùng tên chung `Below`. Mọi test có sẵn xanh ở lần chạy `scripts/check.sh` của mục 4.1.

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| `ToneWordHeadline` chọn trong ba cỡ, từ quá dài thì ngắt ở Large | Như cũ khi không truyền `largest`, `smallest` | `ToneWordHeadlineTest.window700_isDisplay`, `window699_isCompact`, `narrowWindow_isCompact`, `threeSyllables_areLarge`, `feedbackOpen_onShortWindow_isLarge`, `fontScale2_belowOn360`, `wrappedWord_withoutTrailing_hasNoGapBelow` (T-008) | Giữ nguyên mọi câu |
| `chooseHeadline` nhận bốn số đo và trả `Beside` hay `Below` | Như cũ khi không truyền hai tham số mới; `BelowSmaller` chỉ trả về khi `smallest` nhỏ hơn Large | `ToneTest.chooseHeadline_start`, `ToneTest.chooseHeadline_width` (T-008) | Giữ nguyên mọi câu |
| Bề rộng đo trước của từ bằng bề rộng vẽ ra, ở ba cỡ lớn | Cũng đúng ở Medium và Small, vì giờ hai cỡ đó được chọn theo số đo này | `ToneWordHeadlineTest.measuredWidth_isTheDrawnWidth` (T-008) | Giữ tên và mọi câu. Phần thân tách thành hàm `assertMeasuredAsDrawn`, số lần đo ghi `4 * sizes.size * 2 * 2 * 2` thay cho `4 * 3 * 2 * 2 * 2`, với ba cỡ cũ vẫn là 96. Thêm `measuredWidth_isTheDrawnWidth_inTheSmallSizes` |
| Khung vẽ dạng `intro` bằng dạng giả `FakeCard` | Test của khung vẫn dùng `FakeCard`; thẻ thật có test riêng | `QuestionFrameTest.card_goesOnWithoutAnAnswer`, `QuestionFrameTest.picture_showsOnceItsFileIsHere` (T-012) | Giữ nguyên |

Không ảnh chuẩn có sẵn nào đổi, ở cả hai module.

## 4. Kiểm thử

Thứ tự làm:

1. Kiểm T-014 và T-022 đã merge, rồi so các file "Sửa" với bảng mã ở mục 3.1.
2. Viết các file test và bốn file khung (cuối mục này). Chưa viết hai file chữ. Chạy lệnh test bên dưới, phải thấy: 592 test, 53 đỏ (3 ở `:core:designsystem`, 50 ở `:core:exercise`), không có lỗi biên dịch. Commit test gồm các file đó.
3. Viết các file của mục 3.1, đè lên khung. Chạy lại: mọi test xanh.
4. Ghi ảnh, mở xem cả 11 ảnh, chạy lệnh so ảnh với thiết kế (dưới bảng), rồi chạy `scripts/check.sh`. Commit code gồm code, chữ và 11 ảnh.

```bash
./gradlew :core:designsystem:testDebugUnitTest :core:exercise:testDebugUnitTest --continue
./gradlew :core:designsystem:ktlintCheck :core:exercise:ktlintCheck
```

**Chạy `ktlintFormat` thành một lệnh Gradle riêng**, không gộp với lệnh biên dịch hay test. Lần thử đầu gộp hai việc, `kspDebugKotlin` dừng với `KotlinIllegalArgumentExceptionWithAttachments: Error while resolving FirDefaultPropertyGetter`. Nguyên nhân chưa rõ: trong log, task định dạng đang sửa chính các file đó lúc KSP đọc, nhưng bốn lượt chạy gộp có chủ ý sau đó đều qua, và đúng code ấy chạy riêng cũng qua. Gặp lại lỗi này thì chạy lại riêng lệnh test, chưa vội sửa code.

**Xanh ngay trên khung.** 9 trong 62 test mới, không phải dấu hiệu sai:

- 7 test của `IntroCardScreenshotTest` (mọi test trừ bốn test chờ hình hiện ra): lệnh test không so ảnh, và commit test chưa có ảnh chuẩn.
- `ToneWordHeadlineTest.measuredWidth_isTheDrawnWidth_inTheSmallSizes`: hàm đo đã đúng ở hai cỡ nhỏ từ trước, chỉ chưa có test giữ.
- `MeaningCardTest.fileThatIsNoPicture_isNotRead`: khung luôn trả `null`. `largePicture_isMadeSmallerWhileReading` cùng lớp đòi kết quả thật nên đỏ trên khung.

Một test mới khác mà xanh trên khung, hay một trong 53 test kia xanh, thì dừng và tìm nguyên nhân. Tổng số test có thể khác 592 nếu bản merge của T-014 hay T-022 có số test khác bản thử; số đỏ thì phải đúng 53.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-12, thẻ từ: chữ, pinyin, loa, nghĩa | Compose UI test | `IntroCardTest.word_showsItsReadingMeaningAndSound`, `IntroCardTest.word_pinyinFollowsTheSwitch`, `IntroCardTest.word_withoutASound_hasNoButton` |
| KB-12, thẻ từ: hình nếu có | Compose UI test, đo màu điểm ảnh; đổi trạng thái file | `IntroCardTest.picture_isDrawnBesideTheMeaning`, `IntroCardTest.picture_thatIsNotHere_leavesTheMeaningAlone`, `IntroCardTest.picture_thatCannotBeRead_leavesTheMeaningAlone` |
| KB-12, thẻ từ: Hán Việt, dòng lệch nghĩa, không có Hán Việt | Compose UI test | `IntroCardTest.word_withAMisleadingReading_isWarnedAbout`, `IntroCardTest.word_withAPlainReading_showsItWithItsNote`, `IntroCardTest.word_withoutAReading_saysNothingAboutIt`. Có sẵn cho chính `HanVietNote`: `HanVietNoteTest.misleading_warnsInWordsIconAndColors` (T-009) |
| KB-12, thẻ từ: lời giải thích | Compose UI test | `IntroCardTest.explanation_hasItsChineseMarked`, `IntroCardTest.blankExplanation_takesNoRoom` |
| KB-12, thẻ câu: câu, pinyin, nghĩa, hai tốc độ nghe | Compose UI test | `IntroCardTest.sentence_showsItsMeaningAndBothSounds`, `IntroCardTest.sentence_pinyinFollowsTheSwitch_andNothingInTheTableMoves`, `IntroCardTest.sentence_breaksBetweenWords` |
| KB-12, thẻ câu: nghĩa từng từ | Compose UI test | `IntroCardTest.sentence_tellsWhatEachWordMeans_oneRowAtATime`, `IntroCardTest.sentence_tellsEachKnownWordOnce`, `IntroCardTest.sentence_withoutAnyKnownWord_hasNoTable` |
| KB-12, tiếng chỉ phát khi chạm, đúng tốc độ | Compose UI test với `LessonRun`, `LessonFiles`, `LessonSounds` thật | `IntroCardLessonTest.cards_areSilentUntilTapped_andGoOnWithoutAScore` |
| KB-12, nút "Tiếp tục" bấm được ngay, kể cả khi file chưa có | Compose UI test | `IntroCardTest.card_offersToGoOnAtOnce`, `IntroCardLessonTest.word_withoutItsFiles_canBeLeft`. Có sẵn từ T-012, không đổi: `QuestionFrameTest.card_goesOnWithoutAnAnswer`, `TapGuardTest.doubleTapOnContinue_doesNotPassTheNextCard` |
| KB-12, thẻ không tính điểm | Compose UI test; test có sẵn của lượt học từ T-011, không đổi | `IntroCardLessonTest.cards_areSilentUntilTapped_andGoOnWithoutAScore`. Có sẵn: `LessonRunTest.score_hasNoCardsAndNoDroppedQuestions`, `LessonRunTest.cardsOnly_settleAtTheEnd_withoutScore` |
| KB-12, một câu có nhiều khối | Compose UI test | `IntroCardTest.twoBlocks_eachHaveTheirTitle`, `IntroCardSmallScreenTest.twoWords_areSmaller_andStayOnTheScreen` |
| KB-12, loa lỗi có dòng chữ, mỗi chỗ một lần | Compose UI test | `IntroCardTest.missingSound_isSaidOnceUnderItsButtons` |
| KB-12, đọc hình ở nền, không giữ máy khi thẻ đã đi | Compose UI test và unit test | `MeaningCardTest.largePicture_isMadeSmallerWhileReading`, `MeaningCardTest.fileThatIsNoPicture_isNotRead`, `MeaningCardTest.picture_isReadOffTheMainThread`, `MeaningCardTest.pixels_areNotReadForACallerThatIsGone`, `MeaningCardTest.place_isKeptWhileReading_andGivenUpWithoutAPicture`, `MeaningCardTest.reading_isGivenUpWhenTheCardLeaves_orHasAnotherPicture` |
| Vị trí các phần như thiết kế | Compose UI test; số lấy từ `LessonScreen_intro-word_light.md`, `LessonScreen_intro-sentence_light.md` và `components.md`, mục 4, trừ chỗ lệch ở mục 3.1 | `IntroCardTest.word_partsStandWhereTheDesignHasThem`, `IntroCardTest.sentence_partsStandWhereTheDesignHasThem`, `IntroCardTest.table_hasTheColumnsOfTheDesign` |
| Cột của bảng theo từ dài và cỡ chữ Hán | Compose UI test | `IntroCardTest.table_withALongWord_movesEveryRow`, `IntroCardTest.table_withLargerCharacters_keepsTheColumnsApart` |
| `ToneWordHeadline`: hai tham số mới, mặc định như cũ | Compose UI test và unit test | `ToneWordHeadlineTest.smallerSizes_keepALongWordOnOneLine`, `ToneWordHeadlineTest.largest_keepsAShortWordSmall`, `ToneWordHeadlineTest.size_isTheLargestThatFits`, `ToneWordHeadlineTest.measuredWidth_isTheDrawnWidth_inTheSmallSizes`; các test có sẵn kể ở mục 3.5 |
| KB-43, tiêu chí 1: 360 x 640, cuộn được, nút chính không bị che | Compose UI test | `IntroCardSmallScreenTest.word`, `IntroCardSmallScreenTest.sentence`, `IntroCardSmallScreenTest.english`, `IntroCardSmallScreenTest.normalText_keepsTheColumns` |
| KB-43, tiêu chí 2: chữ 200%, cỡ chữ Hán lớn nhất, 360 x 640, không chữ nào bị cắt hay đè nhau | Compose UI test | Mọi test của `IntroCardSmallScreenTest`, trừ `normalText_keepsTheColumns`; riêng từ dài: `IntroCardSmallScreenTest.longWord_isSmallerRatherThanBroken`, `IntroCardSmallScreenTest.wordTooLongForOneLine_breaksAndStaysOnTheScreen`; hình, bảng, hai nút nghe: `IntroCardSmallScreenTest.meaning_inVietnamese_fitsBesideThePicture`, `IntroCardSmallScreenTest.meaning_thatDoesNotFitBesideThePicture_goesUnder`, `IntroCardSmallScreenTest.table_withLargeText_putsTheMeaningUnderTheWord`, `IntroCardSmallScreenTest.sounds_withLargeText_goUnderEachOther` |
| KB-43, tiêu chí 2: pinyin nằm đúng trên chữ của nó | Test có sẵn của thành phần chữ kèm thanh, từ T-008, không đổi | `ToneWordTest.pinyinIsAboveItsOwnCharacter`, `ToneWordTest.fontScale2_scale13_isNotCut`, `SentenceLineTest.pinyin_staysAboveItsCharacter_besidePunctuation`, `SentenceLineTest.fontScale2_scale13_isNotCut` |
| KB-43, tiêu chí 3: chế độ tối | Compose UI test đo màu, và screenshot test. Hai thẻ không nằm trong bốn màn có bản thiết kế tối | `IntroCardTest.picture_inTheDark_hasALightBackground`, `LessonScreen_intro-word_dark`, `LessonScreen_intro-sentence_dark` |
| KB-43, tiêu chí 4: có dấu hay chữ đi kèm màu | Compose UI test có sẵn từ T-008, T-009, không đổi. Thẻ không có đúng sai; thanh điệu luôn có dấu trên pinyin, dòng lệch nghĩa có biểu tượng và chữ | `HanVietNoteTest.misleading_warnsInWordsIconAndColors`, `ToneWordTest.pinyin_usesTheToneColor` |
| KB-43, tiêu chí 5: trình đọc màn hình đọc chữ, pinyin, nghĩa, Hán Việt, nghĩa từng từ; chữ Hán bằng giọng tiếng Trung | Compose UI test | `IntroCardTest.word_showsItsReadingMeaningAndSound`, `IntroCardTest.word_withAPlainReading_showsItWithItsNote`, `IntroCardTest.sentence_tellsWhatEachWordMeans_oneRowAtATime`, `IntroCardTest.explanation_hasItsChineseMarked`. Có sẵn: `ToneWordTest.screenReader_readsOneChineseWord`, `SentenceLineTest.screenReader_readsTheSentence`, `HanVietNoteTest.word_isNamedInChinese_inBothLooks` |
| KB-43, tiêu chí 6: bảng phản hồi tự đọc | Test có sẵn từ T-012, không đổi. Thẻ không có bảng phản hồi | `PanelSpeechTest.panel_isReadByItself` |
| KB-43, tiêu chí 7: xoay ngang | Compose UI test, khung `w640dp-h360dp-land`, chữ 200% | `IntroCardSmallScreenTest.word_turned`, `IntroCardSmallScreenTest.sentence_turned` |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi` | `LessonScreen_intro-word_small.png`, `LessonScreen_intro-sentence_small.png` |
| Chữ lớn, nhiều nội dung | Screenshot test | `LessonScreen_intro-word_large-text.png`, `LessonScreen_intro-words_large-text.png`, `LessonScreen_intro-sentence_large-text.png`, `LessonScreen_intro-sentence-long_light.png` |
| Từ không có hình và Hán Việt | Screenshot test | `LessonScreen_intro-word-plain_light.png` |
| Đúng thiết kế | Screenshot test cùng tên từng ảnh thiết kế | `LessonScreen_intro-word_light`, `LessonScreen_intro-sentence_light`. Lệnh so ở dưới bảng |
| Ảnh đúng ý | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở 11 ảnh của mục 3.2, và hai ảnh ghép của lệnh so ảnh |
| Trình đọc thật, tiếng thật | Kiểm tra thủ công (máy thật: TalkBack) | Chưa làm được ở task này vì chưa màn nào mở được thẻ. Danh sách ở mục 6, phần T-017 |

**So ảnh với thiết kế.** Ảnh của thẻ nằm ở `core/exercise/src/test/screenshots/`, mà script shell so ảnh của quy trình chỉ đọc `feature/lesson/src/test/screenshots/`, thư mục chưa có. Vì vậy phiên gọi thẳng chương trình lõi của script đó, truyền hai thư mục, kết quả ghi ra ngoài repo:

```bash
java -Djava.awt.headless=true scripts/design-compare/DesignCompare.java docs/features/lesson/design/screens core/exercise/src/test/screenshots "${TMPDIR:-/tmp}/t013-review"
```

Chỉ xem hai dòng `LessonScreen_intro-word_light` và `LessonScreen_intro-sentence_light`: tỉ lệ gần bằng bảng ở mục 4.1 (lệch không quá 0,5 điểm phần trăm). Các dòng có tỉ lệ khác là ảnh của T-014, T-022. Mở hai ảnh `_compare.png`: chỉ được thấy các chỗ khác đã kể ở mục 3.1, thanh trạng thái mà ảnh chụp không vẽ, và viền mảnh quanh chữ. Ghi hai tỉ lệ vào mục 10. Không commit thư mục kết quả.

Các ảnh còn lại trong `design/screens/` không thuộc task này:

- Ảnh thiết kế của ticket khác (T-014): `LessonScreen_choose-meaning_light`, `LessonScreen_correct_light`, `LessonScreen_correct_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `LessonScreen_wrong-final_dark`
- Ảnh thiết kế của ticket khác (T-022): `LessonScreen_true-false_light`
- Ảnh thiết kế của ticket khác (T-017): `LessonScreen_loading_light`, `LessonScreen_error_light`, `LessonScreen_exit-dialog_light`
- Ảnh thiết kế của ticket khác (T-016): `LessonResultScreen_passed_light`, `LessonResultScreen_passed_dark`, `LessonResultScreen_failed_light`, `LessonResultScreen_submit-error_light`
- Các ảnh khác, gồm `LessonScreen_intro-grammar_light`, là của lát 2 trở đi, chưa có ticket.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ 11 ảnh được thêm, không ảnh nào được đổi:

```bash
./gradlew :core:exercise:recordRoborazziDebug :core:exercise:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
./gradlew :core:designsystem:verifyRoborazziDebug :core:exercise:verifyRoborazziDebug
```

**Ngoại lệ viết test trước:** 11 screenshot test. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Đã thử 51 đột biến, tất cả có test đỏ, trên code cuối và nền của mục 1. Phiên chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Cột cuối là số test đỏ đã thấy và một test trong số đó. Tên lớp ghi kèm gói đầy đủ là để không phải thêm dòng `import`.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| m01 | `ExerciseRules.kt` | `is IntroExercise -> null`<br>`is ChooseMeaningExercise -> (prompt` | `is IntroExercise -> blocks.firstNotNullOfOrNull { (it as? com.vglstudio.tuthanh.core.api.IntroBlock.WordCard)?.word?.audio }`<br>`is ChooseMeaningExercise -> (prompt` | 1, `IntroCardLessonTest.cards_areSilentUntilTapped_andGoOnWithoutAScore` |
| m02 | `IntroCard.kt` | `centeredPart = 1` | `centeredPart = null` | 4, `IntroCardTest.sentence_partsStandWhereTheDesignHasThem` |
| m03, chạy lại | `IntroCard.kt` | `?.takeIf { it.isNotBlank() }` | bỏ | 1, `IntroCardTest.blankExplanation_takesNoRoom` |
| m04 | `IntroCard.kt` | `withChinese(explanation, inlineSize = true)` | `androidx.compose.ui.text.AnnotatedString(explanation)` | 1, `IntroCardTest.explanation_hasItsChineseMarked` |
| m05 | `IntroCard.kt` | `syllables = word.toneSyllables,`<br>`showPinyin = question.showPinyin` | `syllables = word.toneSyllables,`<br>`showPinyin = true` | 1, `IntroCardTest.word_pinyinFollowsTheSwitch` |
| m06 | `IntroCard.kt` | `if (isOnlyWord) ToneWordSize.Display else ToneWordSize.Large` | `ToneWordSize.Display` | 1, `IntroCardSmallScreenTest.twoWords_areSmaller_andStayOnTheScreen` |
| m07 | `IntroCard.kt` | `if (isOnlyWord) ToneWordSize.Display else ToneWordSize.Large` | `ToneWordSize.Large` | 2, `IntroCardSmallScreenTest.twoWords_areSmaller_andStayOnTheScreen` |
| m08, chạy lại | `IntroCard.kt` | `smallest = ToneWordSize.Small` | `smallest = ToneWordSize.Large` | 2, `IntroCardSmallScreenTest.wordTooLongForOneLine_breaksAndStaysOnTheScreen` |
| m09, chạy lại | `IntroCard.kt` | `blocks.count { it is IntroBlock.WordCard } == 1` | `blocks.size == 1` | 1, `IntroCardTest.twoBlocks_eachHaveTheirTitle` |
| m10 | `IntroCard.kt` | `listOfNotNull(sound)) {` | `emptyList()) {` | 2, `IntroCardLessonTest.word_withoutItsFiles_canBeLeft` |
| m11 | `IntroCard.kt` | `if (sound != null) SoundButton(question.audio, sound)` | `SoundButton(question.audio, sound ?: Sound(com.vglstudio.tuthanh.core.assets.AssetPath("a/v2/b.mp3")))` | 1, `IntroCardTest.word_withoutASound_hasNoButton` |
| m12, chạy lại | `IntroCard.kt` | `word.meaning.takeUnless { reading.sameMeaning }` | `null` | 4, `IntroCardTest.picture_thatIsNotHere_leavesTheMeaningAlone` |
| m13 | `IntroCard.kt` | `word.meaning.takeUnless { reading.sameMeaning }` | `word.meaning` | 1, `IntroCardTest.word_withAPlainReading_showsItWithItsNote` |
| m14 | `IntroCard.kt` | `reading.note?.let { withChinese(it, inlineSize = true) }` | `null` | 1, `IntroCardTest.word_withAPlainReading_showsItWithItsNote` |
| m15 | `IntroCard.kt` | `withChinese(it, inlineSize = true)` | `androidx.compose.ui.text.AnnotatedString(it)` | 1, `IntroCardTest.word_withAPlainReading_showsItWithItsNote` |
| m16 | `IntroCard.kt` | `card.image?.let { question.imageOf(it) }` | `null` | 12, `IntroCardScreenshotTest.word_largeText` |
| m17, chạy lại | `IntroCard.kt` | `Sound(card.audio, slow = true)` | `Sound(card.audio)` | 10, `IntroCardLessonTest.cards_areSilentUntilTapped_andGoOnWithoutAScore` |
| m18, chạy lại | `IntroCard.kt` | `.distinctBy { it.id }` | bỏ | 1, `IntroCardTest.sentence_tellsEachKnownWordOnce` |
| m19 | `IntroCard.kt` | `words), showPinyin = question.showPinyin)`<br>`Text` | `words), showPinyin = true)`<br>`Text` | 1, `IntroCardTest.sentence_pinyinFollowsTheSwitch_andNothingInTheTableMoves` |
| m20 | `IntroCard.kt` | `GlossTable(words, showPinyin = question.showPinyin)` | `GlossTable(words)` | 1, `IntroCardTest.sentence_pinyinFollowsTheSwitch_andNothingInTheTableMoves` |
| m21 | `IntroCard.kt` | `if (words.isNotEmpty()) GlossTable` | `GlossTable` | 3, `IntroCardLessonTest.word_withoutItsFiles_canBeLeft` |
| m22 | `IntroCard.kt` | `SoundsWithNotice(question.audio, sounds)` | `SoundsWithNotice(question.audio, emptyList())` | 1, `IntroCardTest.missingSound_isSaidOnceUnderItsButtons` |
| m23, chạy lại | `IntroCard.kt` | `val isBeside = parts.all { it.maxIntrinsicWidth(Constraints.Infinity) <= share }` | `val isBeside = true` | 1, `IntroCardSmallScreenTest.sounds_withLargeText_goUnderEachOther` |
| m24 | `IntroCard.kt` | `val isBeside = parts.all { it.maxIntrinsicWidth(Constraints.Infinity) <= share }` | `val isBeside = false` | 3, `IntroCardSmallScreenTest.normalText_keepsTheColumns` |
| m25 | `IntroCard.kt` | `words[token.wordId]?.let { SentencePiece.Word(it.toneSyllables) } ?: SentencePiece.Plain(token.text)` | `SentencePiece.Plain(token.text)` | 2, `IntroCardTest.sentence_breaksBetweenWords` |
| m30, chạy lại | `MeaningCard.kt` | `image == null \|\| parts.first().longestWord() <= constraints.maxWidth - side` | `true` | 1, `IntroCardSmallScreenTest.meaning_thatDoesNotFitBesideThePicture_goesUnder` |
| m31 | `MeaningCard.kt` | `image == null \|\| parts.first().longestWord() <= constraints.maxWidth - side` | `image == null` | 6, `IntroCardSmallScreenTest.meaning_inVietnamese_fitsBesideThePicture` |
| m32, chạy lại | `MeaningCard.kt` | `if (state == PictureState.Broken) return` | bỏ | 2, `IntroCardTest.picture_thatCannotBeRead_leavesTheMeaningAlone` |
| m33 | `MeaningCard.kt` | `if (state == PictureState.Broken) return` | `if (state !is PictureState.Open) return` | 1, `MeaningCardTest.place_isKeptWhileReading_andGivenUpWithoutAPicture` |
| m34 | `MeaningCard.kt` | `if (colors.surface.luminance() < 0.5f) colors.onSurfaceVariant else Color.Transparent` | `Color.Transparent` | 1, `IntroCardTest.picture_inTheDark_hasALightBackground` |
| m35, chạy lại | `MeaningCard.kt` | `if (colors.surface.luminance() < 0.5f) colors.onSurfaceVariant else Color.Transparent` | `colors.onSurfaceVariant` | 1, `IntroCardTest.picture_isDrawnBesideTheMeaning` |
| m36, chạy lại | `MeaningCard.kt` | `withContext(Dispatchers.IO)` | `withContext(kotlin.coroutines.EmptyCoroutineContext)` | 1, `MeaningCardTest.picture_isReadOffTheMainThread` |
| m37, chạy lại | `MeaningCard.kt` | `ensureActive()` | bỏ | 1, `MeaningCardTest.pixels_areNotReadForACallerThatIsGone` |
| m38 | `MeaningCard.kt` | `Integer.highestOneBit(times.coerceAtLeast(1))` | `1` | 1, `MeaningCardTest.largePicture_isMadeSmallerWhileReading` |
| m39 | `MeaningCard.kt` | `Integer.highestOneBit(times.coerceAtLeast(1))` | `Integer.highestOneBit(times.coerceAtLeast(1)) * 2` | 1, `MeaningCardTest.largePicture_isMadeSmallerWhileReading` |
| m40 | `MeaningCard.kt` | `Sizes.pad / 2` | `Sizes.pad / 3` | 7, `IntroCardSmallScreenTest.meaning_thatDoesNotFitBesideThePicture_goesUnder` |
| m41 | `MeaningCard.kt` | `text.placeRelative(side, (height - text.height) / 2)` | `text.placeRelative(side, 0)` | 3, `IntroCardTest.picture_isDrawnBesideTheMeaning` |
| m42 | `MeaningCard.kt` | `value = read(file, sizePx)` | `value = withContext(kotlinx.coroutines.NonCancellable) { kotlinx.coroutines.withTimeoutOrNull(3_000) { read(file, sizePx) } }` | 1, `MeaningCardTest.reading_isGivenUpWhenTheCardLeaves_orHasAnotherPicture` |
| m50, chạy lại | `GlossTable.kt` | `val isBeside = share >= maxOf(columns.pinyin, columns.meaning)` | `val isBeside = true` | 2, `IntroCardSmallScreenTest.table_withLargeText_putsTheMeaningUnderTheWord` |
| m51 | `GlossTable.kt` | `val isBeside = share >= maxOf(columns.pinyin, columns.meaning)` | `val isBeside = false` | 5, `IntroCardSmallScreenTest.normalText_keepsTheColumns` |
| m52 | `GlossTable.kt` | `maxOf(density.minHanziWidth, words.maxOf { widthOf(it.hanzi, hanziStyle) })` | `density.minHanziWidth` | 2, `IntroCardTest.table_withLargerCharacters_keepsTheColumnsApart` |
| m53 | `GlossTable.kt` | `maxOf(density.minHanziWidth, words.maxOf { widthOf(it.hanzi, hanziStyle) })` | `words.maxOf { widthOf(it.hanzi, hanziStyle) }` | 1, `IntroCardTest.table_hasTheColumnsOfTheDesign` |
| m54 | `GlossTable.kt` | `.semantics(mergeDescendants = true) {}` | bỏ | 2, `IntroCardTest.sentence_tellsWhatEachWordMeans_oneRowAtATime` |
| m55 | `GlossTable.kt` | `.heightIn(min = Sizes.touch + Spacing.md)` | bỏ | 1, `IntroCardTest.sentence_partsStandWhereTheDesignHasThem` |
| m56, chạy lại | `GlossTable.kt` | `it.fontSize * hanziScale` | `it.fontSize * 1f` | 1, `IntroCardTest.table_withLargerCharacters_keepsTheColumnsApart` |
| m57, chạy lại | `GlossTable.kt` | `share + 2 * gap)` | `(if (showPinyin) share else 0) + 2 * gap)` | 1, `IntroCardTest.sentence_pinyinFollowsTheSwitch_andNothingInTheTableMoves` |
| m60, chạy lại | `ToneWordHeadline.kt` | `maxOf(largestHere, largest)` | `largestHere` | 3, `ToneWordHeadlineTest.largest_keepsAShortWordSmall` |
| m61, chạy lại | `ToneWordHeadline.kt` | `maxOf(largestHere, largest)` | `largest` | 3, `ToneWordHeadlineTest.window699_isCompact` |
| m62, chạy lại | `ToneWordHeadline.kt` | `..smallest }` | `..ToneWordSize.Small }` | 2, `ToneWordHeadlineTest.wrappedWord_withoutTrailing_hasNoGapBelow` |
| m63 | `ToneWordHeadline.kt` | `firstOrNull { wordWidth(it) <= available }` | `firstOrNull { wordWidth(it) + sideWidth <= available }` | 1, `ToneWordHeadlineTest.size_isTheLargestThatFits` |
| m64, chạy lại | `ToneWordHeadline.kt` | `?: smallest` | `?: ToneWordSize.Large` | 2, `ToneWordHeadlineTest.size_isTheLargestThatFits` |

**Test.** `IntroCardFixture.kt` có các từ và câu mẫu, `CardFrame` vẽ một thời điểm của thẻ bằng dạng thật, `charactersOf` đo từng chữ Hán trên màn, `pictureOfThings` vẽ lại hình mẫu của thiết kế thành một file thật. `FakeCard` giữ lại cho test của khung.

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.DpRect
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import java.io.File

internal val introTypes = ExerciseTypeRegistry(setOf(IntroCard()))

internal val picturePath = AssetPath("images/w_dongxi.b2c3d4e5.webp")

internal val zhe = wordOf("这", "đây", Syllable("这", "zhè", "zh", "e", 4))
internal val shi = wordOf("是", "là", Syllable("是", "shì", "sh", "i", 4))
internal val shenme =
    wordOf("什么", "cái gì", Syllable("什", "shén", "sh", "en", 2), Syllable("么", "me", "m", "e", 5))

internal val sentenceWords = listOf(zhe, shi, shenme)

internal fun wordOf(hanzi: String, meaning: String, vararg syllables: Syllable) = Word(
    id = "w_$hanzi",
    hanzi = hanzi,
    syllables = syllables.toList(),
    meaning = meaning,
    sinoVietnamese = null,
    audio = null,
    hskLevel = 1,
)

/** The card of the design, `LessonScreen_intro-word_light.md`. */
internal fun wordCard(
    word: Word = thing,
    image: AssetPath? = picturePath,
    explanation: String? = EXPLANATION,
    id: String = "e01",
) = IntroExercise(
    id = id,
    wordIds = listOf(word.id),
    explanation = explanation,
    blocks = listOf(IntroBlock.WordCard(word, image)),
)

/** The card of the design, `LessonScreen_intro-sentence_light.md`. */
internal fun sentenceCard(
    tokens: List<SentenceToken> = sentenceWords.map { it.token } + mark("？"),
    meaning: String = "Đây là cái gì?",
    id: String = "e03",
) = IntroExercise(
    id = id,
    wordIds = tokens.mapNotNull { it.wordId },
    explanation = null,
    blocks = listOf(IntroBlock.SentenceCard(tokens, meaning, audioOf("sentence"))),
)

internal val Word.token get() = SentenceToken(hanzi, id)

internal fun mark(text: String) = SentenceToken(text, wordId = null)

/** A word with everything a card can have, all of it long. */
internal val longWord = wordOf(
    "图书馆",
    "thư viện của trường đại học, nơi yên tĩnh nghiên cứu",
    Syllable("图", "tú", "t", "u", 2),
    Syllable("书", "shū", "sh", "u", 1),
    Syllable("馆", "guǎn", "g", "uan", 3),
).copy(
    audio = audioOf("tushuguan"),
    sinoVietnamese = SinoVietnamese("đồ thư quán", note = "图书 là sách và tranh.", sameMeaning = true),
)

/** Four syllables: too wide for one line of the large size on the smallest screen at the largest text. */
internal val bus = wordOf(
    "公共汽车",
    "xe buýt",
    Syllable("公", "gōng", "g", "ong", 1),
    Syllable("共", "gòng", "g", "ong", 4),
    Syllable("汽", "qì", "q", "i", 4),
    Syllable("车", "chē", "ch", "e", 1),
)

/** Seven syllables: too wide for one line in any size there. */
internal val china = wordOf(
    "中华人民共和国",
    "Cộng hòa Nhân dân Trung Hoa",
    Syllable("中", "zhōng", "zh", "ong", 1),
    Syllable("华", "huá", "h", "ua", 2),
    Syllable("人", "rén", "r", "en", 2),
    Syllable("民", "mín", "m", "in", 2),
    Syllable("共", "gòng", "g", "ong", 4),
    Syllable("和", "hé", "h", "e", 2),
    Syllable("国", "guó", "g", "uo", 2),
)

internal val longSentence = sentenceCard(
    tokens = listOf(zhe.token, shi.token, longWord.token, mark("，"), thing.token, shi.token, shenme.token, mark("？")),
    meaning = "Đây là thư viện của trường, còn đồ vật kia là cái gì?",
)

@Composable
internal fun CardFrame(
    exercise: IntroExercise,
    fontScale: Float = 1f,
    hanziScale: Float = 1f,
    darkTheme: Boolean = false,
    image: FileState? = null,
    audio: QuestionAudio = ReadyAudio,
    pinyinShown: Boolean = true,
    number: Int = 1,
) = CompositionLocalProvider(LocalHanziScale provides hanziScale) {
    StillFrame(
        stage = asking(exercise = exercise, optionIds = emptyList()),
        fontScale = fontScale,
        darkTheme = darkTheme,
        words = sentenceWords + listOf(thing, longWord),
        types = introTypes,
        files = LessonFilesState(files = listOfNotNull(image?.let { picturePath to it }).toMap()),
        audio = audio,
        pinyinShown = pinyinShown,
        current = number,
    )
}

/** Where each character of [hanzi] is drawn with its pinyin, in the order on the screen, also outside the window. */
internal fun ComposeTestRule.charactersOf(hanzi: String): List<DpRect> {
    fun SemanticsNode.all(): List<SemanticsNode> = listOf(this) + children.flatMap { it.all() }
    return onRoot(useUnmergedTree = true).fetchSemanticsNode().all()
        .filter { node -> node.texts().singleOrNull()?.text?.singleOrNull()?.let { it in hanzi } == true }
        .map { node ->
            with(node.layoutInfo.density) {
                val start = node.positionInRoot
                DpRect(
                    left = start.x.toDp(),
                    top = start.y.toDp(),
                    right = (start.x + node.size.width).toDp(),
                    bottom = (start.y + node.size.height).toDp(),
                )
            }
        }
}

/** The picture is read in the background, which the rule does not wait for by itself. */
internal fun ComposeTestRule.waitForPicture() {
    waitUntil(5_000) { onAllNodesWithTag(PICTURE_TAG).fetchSemanticsNodes().isNotEmpty() }
    waitForIdle()
}

/** `picture_things.svg` of the design as a file, [side] px wide. */
internal fun pictureOfThings(side: Int = 420): File {
    val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap).apply { scale(side / 120f, side / 120f) }
    listOf(
        "M33 42V33A14 14 0 0 1 61 33V42H55V33A8 8 0 0 0 39 33V42Z" to 0xFF12152B,
        "M22 40H72L78 104H16Z" to 0xFF2338DB,
        "M20 62H74L75 71H19Z" to 0xFFB4BEFF,
        "M98 76H102A11 11 0 0 1 102 98H98V92H102A5 5 0 0 0 102 82H98Z" to 0xFF12152B,
        "M64 70H99V96Q99 104 91 104H72Q64 104 64 96Z" to 0xFF747A96,
    ).forEach { (path, color) ->
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color.toInt() }
        canvas.drawPath(PathParser().parsePathString(path).toPath().asAndroidPath(), paint)
    }
    return File.createTempFile("things", ".png").apply {
        deleteOnExit()
        outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardLessonTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.settled
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The real cards in a running lesson with its files and sounds. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class IntroCardLessonTest : SoundTestBase() {
    override val types = introTypes

    @Test
    fun cards_areSilentUntilTapped_andGoOnWithoutAScore() {
        open(wordCard(id = "e1"), sentenceCard(id = "e2"), wordCard(id = "e3"))
        arrive("dongxi")
        composeRule.onNodeWithText("Từ mới").assertExists()
        assertEquals(0, lesson.plays.size)
        tap("Nghe")
        assertEquals(listOf(normal("dongxi")), lesson.plays)

        press("Tiếp tục")
        assertEquals("e2", lesson.run.askedId)
        arrive("sentence")
        tap("Nghe chậm")
        tap("Nghe")
        assertEquals(listOf(normal("dongxi"), slow("sentence"), normal("sentence")), lesson.plays)

        press("Tiếp tục")
        assertEquals("e3", lesson.run.askedId)
        press("Tiếp tục")
        assertEquals(emptyList<Any>(), lesson.run.settled!!.submission.results)
    }

    /** Neither the sound nor the picture has come, and the card can still be left. */
    @Test
    fun word_withoutItsFiles_canBeLeft() {
        open(wordCard(id = "e1"), sentenceCard(id = "e2"))
        fail("dongxi")

        composeRule.onNodeWithText("Chưa tải được tiếng").assertExists()
        composeRule.onNodeWithText("đồ vật").assertExists()
        assertTrue(audioOf("dongxi") in lesson.assets.asked && picturePath in lesson.assets.asked)
        press("Tiếp tục")

        assertEquals("e2", lesson.run.askedId)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.exercise.run.FileState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `LessonScreen_intro-word_light` and `LessonScreen_intro-sentence_light` of the design, and what it does not draw. The
 * picture is read in the background, so every test waits for it before it takes its screenshot.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class IntroCardScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(
        exercise: IntroExercise,
        darkTheme: Boolean = false,
        fontScale: Float = 1f,
        hanziScale: Float = 1f,
        number: Int = 1,
    ) {
        val image = FileState.Ready(pictureOfThings())
        composeRule.setContent {
            CardFrame(exercise, fontScale, hanziScale, darkTheme, image, number = number)
        }
        val cards = exercise.blocks.filterIsInstance<IntroBlock.WordCard>()
        if (cards.any { it.image != null }) composeRule.waitForPicture()
    }

    @Test
    fun word_light() {
        show(wordCard())
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-word_light.png")
    }

    @Test
    fun word_dark() {
        show(wordCard(), darkTheme = true)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-word_dark.png")
    }

    /** No picture, and a reading that means the same. */
    @Test
    fun word_plain_light() {
        val reading = SinoVietnamese("đông tây", note = "东 là phía đông, 西 là phía tây.", sameMeaning = true)
        show(wordCard(thing.copy(sinoVietnamese = reading), image = null))
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-word-plain_light.png")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun word_small() {
        show(wordCard())
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-word_small.png")
    }

    @Test
    fun sentence_light() {
        show(sentenceCard(), number = 3)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-sentence_light.png")
    }

    @Test
    fun sentence_dark() {
        show(sentenceCard(), darkTheme = true, number = 3)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-sentence_dark.png")
    }

    @Test
    fun sentence_long_light() {
        show(longSentence, number = 3)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-sentence-long_light.png")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun sentence_small() {
        show(sentenceCard(), number = 3)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-sentence_small.png")
    }

    /** Tall enough to see the whole card at the largest text, as if it were scrolled. */
    @Test
    @Config(qualifiers = "vi-w360dp-h1400dp-xxhdpi")
    fun sentence_largeText() {
        show(sentenceCard(), fontScale = 2f, hanziScale = 1.3f, number = 3)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-sentence_large-text.png")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h1400dp-xxhdpi")
    fun word_largeText() {
        show(wordCard(), fontScale = 2f, hanziScale = 1.3f)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-word_large-text.png")
    }

    /** The second word only fits on one line in a smaller size. */
    @Test
    @Config(qualifiers = "vi-w360dp-h1400dp-xxhdpi")
    fun words_largeText() {
        val first = wordCard(thing.copy(sinoVietnamese = null), image = null)
        show(first.copy(blocks = first.blocks + wordCard(bus, image = null).blocks), fontScale = 2f, hanziScale = 1.3f)
        composeRule.onRoot().captureRoboImage("src/test/screenshots/LessonScreen_intro-words_large-text.png")
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardSmallScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.exercise.run.FileState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Both cards on the smallest screen with the largest text of Android and of the app (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class IntroCardSmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(exercise: IntroExercise, fontScale: Float = 2f, hanziScale: Float = 1.3f) {
        val image = FileState.Ready(pictureOfThings())
        composeRule.setContent { CardFrame(exercise, fontScale, hanziScale, image = image) }
        if ((exercise.blocks.single() as? IntroBlock.WordCard)?.image != null) composeRule.waitForPicture()
    }

    private fun assertAllCanBeRead(vararg texts: String, button: String = "Tiếp tục") {
        composeRule.assertNoTextIsCut()
        composeRule.assertNoWordIsBroken()
        texts.forEach { text ->
            val shown = composeRule.onAllNodes(hasText(text, substring = true))
            val count = shown.fetchSemanticsNodes().size
            assertTrue("$text is there", count > 0)
            repeat(count) { shown[it].performScrollTo().assertIsDisplayed() }
        }
        val main = composeRule.onNodeWithText(button).assertIsDisplayed()
        assertEquals(main.getUnclippedBoundsInRoot(), main.getBoundsInRoot())
        assertTrue(main.getUnclippedBoundsInRoot().height.value >= 52f)
    }

    private fun assertSoundCanBeReached(name: String) {
        val button = composeRule.onNodeWithContentDescription(name).performScrollTo().assertIsDisplayed()
        assertEquals(button.getUnclippedBoundsInRoot().height.value, button.getBoundsInRoot().height.value, 0.5f)
        assertTrue(button.getUnclippedBoundsInRoot().height.value >= 52f)
    }

    /** The table is the last part, so a character of the sentence above it comes first. */
    private fun boundsOfCell(text: String) =
        composeRule.onAllNodesWithText(text, useUnmergedTree = true).onLast().getUnclippedBoundsInRoot()

    private fun assertWord() {
        show(wordCard(longWord))
        assertAllCanBeRead("图书馆, túshūguǎn", "thư viện", "đồ thư quán", EXPLANATION)
        assertSoundCanBeReached("Nghe")
    }

    private fun assertSentence() {
        show(longSentence)
        assertAllCanBeRead("这是图书馆，东西是什么？", "Đây là thư viện", "đây", "nghiên cứu", "đồ vật", "cái gì")
        assertSoundCanBeReached("Nghe")
        assertSoundCanBeReached("Nghe chậm")
    }

    @Test
    fun word() = assertWord()

    @Test
    fun sentence() = assertSentence()

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun word_turned() = assertWord()

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun sentence_turned() = assertSentence()

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun english() {
        show(sentenceCard())
        assertAllCanBeRead("New sentence", "cái gì", button = "Continue")
        assertSoundCanBeReached("Listen slowly")
    }

    /** Smaller characters are easier to read than a word in two halves. */
    @Test
    fun longWord_isSmallerRatherThanBroken() {
        show(wordCard(bus, image = null))

        assertAllCanBeRead("公共汽车, gōnggòngqìchē", "xe buýt")
        val characters = composeRule.charactersOf(bus.hanzi)
        assertEquals(4, characters.size)
        assertEquals("one line", 1, characters.map { it.bottom }.distinct().size)
        characters.assertInsideTheScreen()
    }

    @Test
    fun wordTooLongForOneLine_breaksAndStaysOnTheScreen() {
        show(wordCard(china, image = null))

        assertAllCanBeRead(china.hanzi, "Nhân dân")
        val characters = composeRule.charactersOf(china.hanzi)
        assertEquals(7, characters.size)
        assertEquals("lines", 2, characters.map { it.bottom }.distinct().size)
        characters.assertInsideTheScreen()
    }

    /** Two words of a question are both smaller than one alone. */
    @Test
    fun twoWords_areSmaller_andStayOnTheScreen() {
        val cards = mutableStateOf(wordCard(image = null))
        composeRule.setContent { CardFrame(cards.value, fontScale = 2f, hanziScale = 1.3f) }
        val alone = composeRule.charactersOf("东西").first()

        cards.value = wordCard(image = null).run { copy(blocks = blocks + wordCard(longWord, image = null).blocks) }
        composeRule.waitForIdle()
        assertAllCanBeRead("东西, dōngxi", "图书馆, túshūguǎn", "thư viện", EXPLANATION)
        val first = composeRule.charactersOf("东西")
        val second = composeRule.charactersOf(longWord.hanzi)
        assertEquals(listOf(2, 3), listOf(first.size, second.size))
        listOf(first, second).forEach { word ->
            assertEquals("one line", 1, word.map { it.bottom }.distinct().size)
            word.assertInsideTheScreen()
        }
        assertTrue("smaller than alone", first.first().height < alone.height)
    }

    private fun List<DpRect>.assertInsideTheScreen() {
        forEach { assertTrue("$it", it.left >= 16.dp && it.right <= 344.dp) }
    }

    /** "nghiêng" is as long as a syllable of Vietnamese gets. */
    @Test
    fun meaning_inVietnamese_fitsBesideThePicture() {
        show(wordCard(thing.copy(meaning = "đường nghiêng")))

        assertAllCanBeRead("đường nghiêng")
        val meaning = composeRule.onNodeWithText("đường nghiêng").getUnclippedBoundsInRoot()
        assertEquals(188f, meaning.left.value, 0.5f)
    }

    /** Only a name from another language is that long. */
    @Test
    fun meaning_thatDoesNotFitBesideThePicture_goesUnder() {
        show(wordCard(thing.copy(meaning = "nước Singapore")))

        assertAllCanBeRead("nước Singapore")
        val meaning = composeRule.onNodeWithText("nước Singapore").getUnclippedBoundsInRoot()
        assertEquals(32f, meaning.left.value, 0.5f)
        val picture = composeRule.onNodeWithTag(PICTURE_TAG).getUnclippedBoundsInRoot()
        assertEquals(140f, picture.width.value, 0.5f)
        assertEquals(140f, picture.height.value, 0.5f)
        assertEquals(16f, (meaning.top - picture.bottom).value, 0.5f)
    }

    /** Side by side would leave too little room for a word, so all rows go under each other, not only the long one. */
    @Test
    fun table_withLargeText_putsTheMeaningUnderTheWord() {
        show(sentenceCard())

        listOf("这" to "đây", "是" to "là", "什么" to "cái gì").forEach { (hanzi, meaning) ->
            val word = boundsOfCell(hanzi)
            val under = boundsOfCell(meaning)
            assertEquals(word.left, under.left)
            assertTrue("$meaning is under $hanzi", under.top >= word.bottom)
        }
    }

    @Test
    fun sounds_withLargeText_goUnderEachOther() {
        show(sentenceCard())

        val sound = composeRule.onNodeWithContentDescription("Nghe").getUnclippedBoundsInRoot()
        val slow = composeRule.onNodeWithContentDescription("Nghe chậm").getUnclippedBoundsInRoot()
        assertEquals(8f, (slow.top - sound.bottom).value, 0.5f)
        assertEquals(328f, sound.width.value, 0.5f)
        assertEquals(328f, slow.width.value, 0.5f)
    }

    /** The screen without larger text keeps the layout of the design. */
    @Test
    fun normalText_keepsTheColumns() {
        show(sentenceCard(), fontScale = 1f, hanziScale = 1f)

        assertEquals(boundsOfCell("什么").top.value, boundsOfCell("cái gì").top.value, 10f)
        val sound = composeRule.onNodeWithContentDescription("Nghe").getUnclippedBoundsInRoot()
        val slow = composeRule.onNodeWithContentDescription("Nghe chậm").getUnclippedBoundsInRoot()
        assertEquals(sound.top, slow.top)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCardTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class IntroCardTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val taps = mutableListOf<Sound>()
    private var soundState = AudioButtonState.Idle
    private val image = mutableStateOf<FileState?>(null)
    private val pinyinShown = mutableStateOf(true)
    private val audio = object : QuestionAudio {
        override fun stateOf(sound: Sound) = soundState

        override fun onTap(sound: Sound) {
            taps += sound
        }
    }

    private fun show(exercise: IntroExercise, darkTheme: Boolean = false) = composeRule.setContent {
        CardFrame(
            exercise = exercise,
            darkTheme = darkTheme,
            image = image.value,
            audio = audio,
            pinyinShown = pinyinShown.value,
        )
    }

    private fun boundsOf(text: String) = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot()

    private fun boundsOfSound(name: String) = composeRule.onNodeWithContentDescription(name).getUnclippedBoundsInRoot()

    /**
     * Where the cell [text] of the table is. Its row is read as one, so it has no node of its own in the merged tree. The
     * table is the last part, so a character of the sentence above it comes first.
     */
    private fun boundsOfCell(text: String) =
        composeRule.onAllNodesWithText(text, useUnmergedTree = true).onLast().getUnclippedBoundsInRoot()

    /** The color on screen at [x], [y] in dp. */
    private fun colorAt(x: Int, y: Float): Int {
        composeRule.waitForIdle()
        val view = composeRule.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        composeRule.runOnUiThread { view.draw(Canvas(bitmap)) }
        return bitmap.getPixel(x * 3, (y * 3).toInt())
    }

    /** The meaning starts beside the picture, and at the left of the card without one. */
    private val meaningLeft get() = boundsOf("đồ vật").left.value

    private fun waitForMeaningAt(left: Float) = composeRule.waitUntil(5_000) { meaningLeft == left }

    private val besidePicture = 188f
    private val alone = 32f

    private fun assertIsHeading(text: String) = assertNotNull(
        composeRule.onNodeWithText(text).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Heading),
    )

    private fun chineseIn(text: String): List<String> {
        val shown = composeRule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().texts().single()
        return shown.spanStyles.filter { it.item.localeList == LocaleList("zh-Hans") }
            .map { shown.text.substring(it.start, it.end) }
    }

    @Test
    fun word_showsItsReadingMeaningAndSound() {
        show(wordCard())

        assertIsHeading("Từ mới")
        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        composeRule.onNodeWithText("đồ vật").assertIsDisplayed()
        composeRule.onNodeWithText(EXPLANATION).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nghe").performClick()

        assertEquals(listOf(Sound(audioOf("dongxi"))), taps)
    }

    @Test
    fun word_pinyinFollowsTheSwitch() {
        show(wordCard())
        pinyinShown.value = false

        composeRule.onNodeWithText("东西").assertIsDisplayed()
        composeRule.onNodeWithText("dōng", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun word_withAMisleadingReading_isWarnedAbout() {
        show(wordCard())

        composeRule.onNode(
            hasText("Hán Việt lệch nghĩa") and hasText("Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”."),
        )
            .assertIsDisplayed()
    }

    @Test
    fun word_withAPlainReading_showsItWithItsNote() {
        val reading = SinoVietnamese("đông tây", note = "东 là phía đông.", sameMeaning = true)
        show(wordCard(thing.copy(sinoVietnamese = reading)))

        composeRule.onNode(
            hasText("Hán Việt") and hasText("đông tây") and hasText("东 là phía đông."),
        ).assertIsDisplayed()
        composeRule.onNodeWithText("lệch nghĩa", substring = true).assertDoesNotExist()
        assertEquals(listOf("东"), chineseIn("东 là phía đông."))
    }

    @Test
    fun word_withoutAReading_saysNothingAboutIt() {
        show(wordCard(thing.copy(sinoVietnamese = null)))

        composeRule.onNodeWithText("đồ vật").assertIsDisplayed()
        composeRule.onNodeWithText("Hán Việt", substring = true).assertDoesNotExist()
    }

    @Test
    fun word_withoutASound_hasNoButton() {
        show(wordCard(thing.copy(audio = null)))

        composeRule.onNodeWithText("东西, dōngxi").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nghe").assertDoesNotExist()
    }

    @Test
    fun explanation_hasItsChineseMarked() {
        show(wordCard())

        assertEquals(listOf("西"), chineseIn(EXPLANATION))
    }

    /** An empty line would still push everything above it up. */
    @Test
    fun blankExplanation_takesNoRoom() {
        show(wordCard(explanation = " "))

        val note = composeRule.onNode(hasText("Hán Việt lệch nghĩa")).getUnclippedBoundsInRoot()
        assertEquals(783f, note.bottom.value, 0.5f)
    }

    /** Places of `LessonScreen_intro-word_light.md`; the frame leaves 8 dp more above the button. */
    @Test
    fun word_partsStandWhereTheDesignHasThem() {
        image.value = FileState.Ready(pictureOfThings())
        show(wordCard())
        waitForMeaningAt(besidePicture)

        val title = boundsOf("Từ mới")
        val word = boundsOf("东西, dōngxi")
        val meaning = boundsOf("đồ vật")
        val note = composeRule.onNode(hasText("Hán Việt lệch nghĩa")).getUnclippedBoundsInRoot()
        val explanation = boundsOf(EXPLANATION)
        assertEquals(84f, title.top.value, 0.5f)
        assertEquals("explanation ends above the button", 783f, explanation.bottom.value, 0.5f)
        assertEquals(16f, (explanation.top - note.bottom).value, 0.5f)
        val cardTop = note.top.value - 16 - 164
        assertEquals("in the middle of the card", cardTop + 82, (meaning.top + meaning.height / 2).value, 0.5f)
        assertEquals("word in the middle", (word.top - title.bottom).value, cardTop - word.bottom.value, 1f)
        assertTrue("there is room", word.top - title.bottom > 24.dp)
    }

    @Test
    fun picture_isDrawnBesideTheMeaning() {
        image.value = FileState.Ready(pictureOfThings())
        show(wordCard())
        waitForMeaningAt(besidePicture)
        val middle = boundsOf("đồ vật").run { top + height / 2 }.value

        composeRule.waitUntil(5_000) { colorAt(x = 32 + 50, y = middle) == 0xFF2338DB.toInt() }
        assertEquals("the card", 0xFFFFFFFF.toInt(), colorAt(x = 32 + 10, y = middle - 60))
    }

    /** The dark lines of a picture would not show on a dark card. */
    @Test
    fun picture_inTheDark_hasALightBackground() {
        image.value = FileState.Ready(pictureOfThings())
        show(wordCard(), darkTheme = true)
        waitForMeaningAt(besidePicture)
        val middle = boundsOf("đồ vật").run { top + height / 2 }.value

        assertEquals(0xFFB1B7D0.toInt(), colorAt(x = 32 + 10, y = middle - 60))
    }

    @Test
    fun picture_thatIsNotHere_leavesTheMeaningAlone() {
        show(wordCard())
        fun assertAlone() {
            composeRule.waitForIdle()
            assertEquals(alone, meaningLeft, 0f)
            val note = composeRule.onNode(hasText("Hán Việt lệch nghĩa")).getUnclippedBoundsInRoot()
            assertEquals("no gap of a picture", 28f, (note.top - boundsOf("đồ vật").bottom).value, 0.5f)
        }

        assertAlone()
        image.value = FileState.Loading
        assertAlone()
        image.value = FileState.Missing(AssetFailureReason.NOT_FOUND)
        assertAlone()
        image.value = FileState.Ready(pictureOfThings())
        waitForMeaningAt(besidePicture)
    }

    @Test
    fun picture_thatCannotBeRead_leavesTheMeaningAlone() {
        val broken = File.createTempFile("broken", ".webp").apply { writeText("no picture") }
        image.value = FileState.Ready(broken)
        show(wordCard())

        waitForMeaningAt(alone)
        composeRule.onNodeWithText("Tiếp tục").assertIsEnabled()
    }

    @Test
    fun sentence_showsItsMeaningAndBothSounds() {
        show(sentenceCard())

        assertIsHeading("Câu mới")
        composeRule.onNodeWithText("这是什么？").assertIsDisplayed()
        composeRule.onNodeWithText("Đây là cái gì?").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nghe").performClick()
        composeRule.onNodeWithContentDescription("Nghe chậm").performClick()

        assertEquals(listOf(Sound(audioOf("sentence")), Sound(audioOf("sentence"), slow = true)), taps)
    }

    @Test
    fun sentence_tellsWhatEachWordMeans_oneRowAtATime() {
        show(sentenceCard())

        listOf(listOf("这", "zhè", "đây"), listOf("是", "shì", "là"), listOf("什么", "shénme", "cái gì")).forEach { row ->
            val read = composeRule.onNode(hasText(row[0]) and hasText(row[2])).assertIsDisplayed().fetchSemanticsNode()
            assertEquals(row, read.config[SemanticsProperties.Text].map { it.text })
        }
        assertEquals(listOf("什么"), chineseIn("什么"))
        composeRule.onNodeWithText("？").assertDoesNotExist()
    }

    @Test
    fun sentence_pinyinFollowsTheSwitch_andNothingInTheTableMoves() {
        show(sentenceCard())
        // In the sentence and in the table.
        composeRule.onAllNodesWithText("shén", useUnmergedTree = true).assertCountEquals(2)
        val before = boundsOfCell("cái gì").left
        pinyinShown.value = false

        composeRule.onNodeWithText("shén", useUnmergedTree = true).assertDoesNotExist()
        composeRule.onNodeWithText("shénme", substring = true, useUnmergedTree = true).assertDoesNotExist()
        assertEquals(before, boundsOfCell("cái gì").left)
    }

    /** The lesson may use a word twice, or one that it does not explain. */
    @Test
    fun sentence_tellsEachKnownWordOnce() {
        show(sentenceCard(listOf(zhe.token, shi.token, mark("书"), mark("，"), zhe.token, shi.token, shenme.token)))

        composeRule.onNodeWithText("这是书，这是什么").assertIsDisplayed()
        composeRule.onAllNodesWithText("đây").assertCountEquals(1)
        composeRule.onAllNodesWithText("là").assertCountEquals(1)
        composeRule.onAllNodesWithText("书").assertCountEquals(0)
    }

    @Test
    fun sentence_withoutAnyKnownWord_hasNoTable() {
        show(sentenceCard(listOf(mark("书"), mark("。"))))

        composeRule.onNodeWithText("书。").assertIsDisplayed()
        val sound = boundsOfSound("Nghe")
        val under = composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
            .fetchSemanticsNodes()
            .filter { it.boundsInRoot.top / 3 >= sound.bottom.value }
        assertEquals(listOf("Tiếp tục"), under.flatMap { it.texts() }.map { it.text })
        assertEquals("centered without a table", 783f - sound.bottom.value, boundsOf("书。").top.value - 124, 1f)
    }

    /** Places of `LessonScreen_intro-sentence_light.md`, without the 8 dp the frame adds above the button. */
    @Test
    fun sentence_partsStandWhereTheDesignHasThem() {
        show(sentenceCard())

        val sentence = boundsOf("这是什么？")
        val meaning = boundsOf("Đây là cái gì?")
        val sound = boundsOfSound("Nghe")
        val slow = boundsOfSound("Nghe chậm")
        assertEquals(24f, (meaning.top - sentence.bottom).value, 0.5f)
        assertEquals(24f, (sound.top - meaning.bottom).value, 0.5f)
        assertEquals(sound.top.value, slow.top.value, 0f)
        assertEquals(185.5f, sound.width.value, 0.5f)
        assertEquals(185.5f, slow.width.value, 0.5f)
        assertEquals(8f, (slow.left - sound.right).value, 0.5f)
        val rows = listOf("đây", "là", "cái gì").map(::boundsOf)
        rows.forEach { assertEquals(64f, it.height.value, 0.5f) }
        assertEquals("table under the sounds", 24f + 4, (rows.first().top - sound.bottom).value, 0.5f)
        val below = 783f - rows.last().bottom.value - 4
        assertEquals("in the middle", sentence.top.value - 124, below, 1f)
    }

    @Test
    fun table_hasTheColumnsOfTheDesign() {
        show(sentenceCard())

        listOf("这", "是", "什么").forEach { assertEquals(32f, boundsOfCell(it).left.value, 0.5f) }
        listOf("zhè", "shì", "shénme").map {
            composeRule.onAllNodesWithText(it, useUnmergedTree = true)
        }.forEach { all ->
            assertEquals(116f, all.fetchSemanticsNodes().last().boundsInRoot.left / 3, 0.5f)
        }
        listOf("đây", "là", "cái gì").forEach { assertEquals(253.5f, boundsOfCell(it).left.value, 0.5f) }
    }

    /** 图书馆 needs 84 dp, more than the 72 of the design. */
    @Test
    fun table_withALongWord_movesEveryRow() {
        show(longSentence)

        assertEquals(1, boundsOfCell("图书馆").run { (height.value / 36).toInt() })
        assertTrue(boundsOfCell("图书馆").width.value >= 84)
        val meanings = listOf("đây", "là", longWord.meaning, "cái gì").map { boundsOfCell(it).left }
        assertEquals(1, meanings.distinct().size)
        assertTrue(meanings.first() > 254.dp)
    }

    /** The app has a size of its own for the characters. */
    @Test
    fun table_withLargerCharacters_keepsTheColumnsApart() {
        val welcome = wordOf(
            "不客气",
            "không có gì",
            Syllable("不", "bú", "b", "u", 2),
            Syllable("客", "kè", "k", "e", 4),
            Syllable("气", "qi", "q", "i", 5),
        )
        composeRule.setContent {
            CompositionLocalProvider(LocalHanziScale provides 1.3f) {
                AppTheme { GlossTable(listOf(zhe, welcome)) }
            }
        }

        assertEquals(12f, (boundsOfCell("bú").left - boundsOfCell("不客气").right).value, 0.5f)
        assertEquals(boundsOfCell("không có gì").left, boundsOfCell("đây").left)
    }

    /** 什 alone would fit at the end of the first line. */
    @Test
    fun sentence_breaksBetweenWords() {
        show(sentenceCard(listOf(zhe.token, shi.token, zhe.token, shenme.token, mark("？"))))

        val (first, last) = composeRule.charactersOf("什么").also { assertEquals(2, it.size) }
        assertEquals("什么 is on one line", first.bottom, last.bottom)
        assertTrue("under the first line", first.top > composeRule.charactersOf("是").first().bottom)
    }

    @Test
    fun missingSound_isSaidOnceUnderItsButtons() {
        soundState = AudioButtonState.Failed
        val card = mutableStateOf(wordCard())
        composeRule.setContent { CardFrame(card.value, audio = audio) }
        fun assertSaidUnder(part: DpRect) {
            val notice = boundsOf("Chưa tải được tiếng")
            assertEquals(8f, (notice.top - part.bottom).value, 0.5f)
            assertEquals(16f, notice.left.value, 0.5f)
        }

        assertSaidUnder(boundsOf("东西, dōngxi"))
        card.value = sentenceCard()
        composeRule.waitForIdle()
        assertSaidUnder(boundsOfSound("Thử lại, Nghe chậm"))
    }

    @Test
    fun twoBlocks_eachHaveTheirTitle() {
        show(wordCard().copy(blocks = wordCard().blocks + sentenceCard().blocks))

        assertIsHeading("Từ mới")
        assertIsHeading("Câu mới")
        val word = boundsOf("đồ vật")
        assertTrue(boundsOf("Câu mới").top > word.bottom)
        assertTrue(boundsOf(EXPLANATION).top > boundsOf("cái gì").bottom)
        assertEquals("the only word is as large as alone", 288f, boundsOf("东西, dōngxi").width.value, 0.5f)
    }

    /** There is nothing to answer, so no panel and nothing to check. */
    @Test
    fun card_offersToGoOnAtOnce() {
        show(wordCard())

        composeRule.onNodeWithText("Từ mới").assertIsDisplayed()
        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed().assertIsEnabled()
        composeRule.onNodeWithText("Kiểm tra").assertDoesNotExist()
        assertTrue(composeRule.onNode(panelRegion).fetchSemanticsNode().texts().isEmpty())
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/MeaningCardTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.os.Looper
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** How the picture of a meaning is read from its file. How it looks is in [IntroCardTest]. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class MeaningCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val meaningLeft
        get() = composeRule.onNodeWithText("đồ vật").getUnclippedBoundsInRoot().left.value

    /** 16 of the card, 140 of the picture and 16 between. */
    private val besidePicture = 172f

    @Test
    fun largePicture_isMadeSmallerWhileReading() = runBlocking {
        suspend fun widthOf(side: Int) = readPicture(pictureOfThings(side), sizePx = 420)?.width

        assertEquals(420, widthOf(420))
        assertEquals("never smaller than it is drawn", 800, widthOf(800))
        assertEquals(500, widthOf(2_000))
    }

    @Test
    fun fileThatIsNoPicture_isNotRead() = runBlocking {
        val broken = File.createTempFile("broken", ".webp").apply { writeText("no picture") }
        val gone = File.createTempFile("gone", ".webp").apply { delete() }

        assertNull(readPicture(broken, sizePx = 420))
        assertNull(readPicture(gone, sizePx = 420))
    }

    @Test
    fun picture_isReadOffTheMainThread() = runBlocking {
        val onMain = mutableListOf<Boolean>()

        readPicture(File("any.webp"), sizePx = 420) { _, _ ->
            onMain += Looper.getMainLooper().isCurrentThread
            null
        }

        assertTrue("it was read", onMain.isNotEmpty())
        assertFalse(onMain.any { it })
    }

    /** The size is known by then, and the pixels are what takes the time. */
    @Test
    fun pixels_areNotReadForACallerThatIsGone() = runBlocking {
        var reads = 0
        val reading = launch {
            val caller = coroutineContext.job
            readPicture(File("any.webp"), sizePx = 420) { _, _ ->
                reads++
                caller.cancel()
                null
            }
        }
        reading.join()

        assertEquals(1, reads)
    }

    @Test
    fun place_isKeptWhileReading_andGivenUpWithoutAPicture() {
        val answer = CompletableDeferred<Nothing?>()
        composeRule.setContent {
            AppTheme { MeaningCard("đồ vật", File("any.webp"), read = { _, _ -> answer.await() }) }
        }
        composeRule.onNodeWithText("đồ vật").assertIsDisplayed()
        assertEquals(besidePicture, meaningLeft, 0.5f)

        answer.complete(null)
        composeRule.waitUntil(5_000) { meaningLeft == 16f }
    }

    @Test
    fun reading_isGivenUpWhenTheCardLeaves_orHasAnotherPicture() {
        val given = mutableListOf<String>()
        val picture = mutableStateOf<File?>(File("first.webp"))
        composeRule.setContent {
            AppTheme {
                picture.value?.let { file ->
                    MeaningCard(
                        meaning = "đồ vật",
                        picture = file,
                        read = { from, _ ->
                            try {
                                awaitCancellation()
                            } finally {
                                given += from.name
                            }
                        },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(emptyList<String>(), given)

        picture.value = File("second.webp")
        composeRule.waitForIdle()
        assertEquals(listOf("first.webp"), given)

        picture.value = null
        composeRule.waitForIdle()
        assertEquals(listOf("first.webp", "second.webp"), given)
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneWordHeadlineTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.HeadlineLayout
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.ToneWord
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordSize
import com.vglstudio.tuthanh.core.designsystem.component.chooseHeadline
import com.vglstudio.tuthanh.core.designsystem.component.metrics
import com.vglstudio.tuthanh.core.designsystem.component.toneWordWidth
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class ToneWordHeadlineTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val holder get() = composeRule.word("holder").rect
    private val side get() = composeRule.word("side").rect

    @Test
    @Config(qualifiers = "w411dp-h700dp-xxhdpi")
    fun window700_isDisplay() {
        setHeadline(Dongxi, width = 379.dp)

        drawn(Dongxi).assertSize(width = 288f, height = 236.7f)
    }

    @Test
    @Config(qualifiers = "w411dp-h699dp-xxhdpi")
    fun window699_isCompact() {
        setHeadline(Dongxi, width = 379.dp)

        drawn(Dongxi).assertSize(width = 204f, height = 160f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun narrowWindow_isCompact() {
        setHeadline(Dongxi, width = 328.dp)

        drawn(Dongxi).assertSize(width = 204f, height = 160f)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xxhdpi")
    fun threeSyllables_areLarge() {
        setHeadline(Chuzuche, width = 328.dp)

        drawn(Chuzuche).assertSize(width = 232f, height = 116f)
    }

    @Test
    @Config(qualifiers = "w411dp-h640dp-xxhdpi")
    fun feedbackOpen_onShortWindow_isLarge() {
        setHeadline(Dongxi, width = 379.dp, feedbackOpen = true)

        drawn(Dongxi).assertSize(width = 152f, height = 116f)
    }

    @Test
    fun trailing_isAtTheRight_centered() {
        setHeadline(Dongxi, width = 379.dp)

        val word = drawn(Dongxi).rect
        assertEquals("left of the word", holder.left, word.left, 0f)
        assertEquals("right of the trailing part", holder.right, side.right, 0f)
        assertEquals("center", word.center.y / DENSITY, side.center.y / DENSITY, 0.5f)
    }

    @Test
    fun fontScale2_besideOn411() {
        val word = listOf(Zhuang, Zhuang)
        setHeadline(word, width = 379.dp, density = Density(DENSITY, 2f))

        drawn(word).assertSize(width = 294f, height = 247f)
        assertBeside(word)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_belowOn360() {
        val word = listOf(Zhuang) + Dongxi
        setHeadline(word, width = 328.dp, density = Density(DENSITY, 2f))

        drawn(word).assertSize(width = 291f, height = 141.6f)
        val rect = drawn(word).rect
        assertEquals("top of the trailing part", rect.bottom + 8 * DENSITY, side.top, 0f)
        assertEquals("left of the trailing part", rect.left, side.left, 0f)
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun fontScale2_hiddenPinyin_besideOn360() {
        val word = listOf(Zhuang) + Dongxi
        setHeadline(word, width = 328.dp, density = Density(DENSITY, 2f), showPinyin = false)

        drawn(word).assertSize(width = 183f, height = 70f)
        assertBeside(word)
    }

    @Test
    fun wrappedWord_withoutTrailing_hasNoGapBelow() {
        val word = List(5) { Zhuang }
        composeRule.setContent {
            AppTheme {
                Box(Modifier.width(379.dp)) { ToneWordHeadline(word, Modifier.testTag("headline")) }
            }
        }

        drawn(word).assertSize(height = 116f + 8f + 116f)
        composeRule.word("headline").assertSize(width = 379f, height = 116f + 8f + 116f)
    }

    @Test
    fun smallerSizes_keepALongWordOnOneLine() {
        val word = List(5) { Zhuang }
        composeRule.setContent {
            AppTheme {
                Box(Modifier.width(379.dp)) { ToneWordHeadline(word, smallest = ToneWordSize.Small) }
            }
        }

        val drawn = drawn(word).rect
        assertTrue("one line: $drawn", drawn.height / DENSITY < 70f)
        assertTrue("as large as it can be: $drawn", drawn.width / DENSITY > 200f)
    }

    @Test
    fun largest_keepsAShortWordSmall() {
        composeRule.setContent {
            AppTheme {
                Box(Modifier.width(379.dp)) { ToneWordHeadline(Dongxi, largest = ToneWordSize.Large) }
            }
        }

        drawn(Dongxi).assertSize(width = 152f, height = 116f)
    }

    /** With 100 px free and 20 of them for the trailing part. */
    @Test
    fun size_isTheLargestThatFits() {
        fun choose(
            widthOfLarge: Int,
            largest: ToneWordSize = ToneWordSize.Display,
            smallest: ToneWordSize = ToneWordSize.Small,
            windowHeight: Dp = 800.dp,
        ) = chooseHeadline(
            windowHeight = windowHeight,
            feedbackOpen = false,
            available = 100,
            sideWidth = 20,
            largest = largest,
            smallest = smallest,
            wordWidth = {
                when (it) {
                    ToneWordSize.Display -> widthOfLarge * 3 / 2
                    ToneWordSize.DisplayCompact -> widthOfLarge * 5 / 4
                    ToneWordSize.Large -> widthOfLarge
                    ToneWordSize.Medium -> widthOfLarge / 2
                    ToneWordSize.Small -> widthOfLarge / 4
                }
            },
        )

        assertEquals(HeadlineLayout.Beside(ToneWordSize.Display), choose(40))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.DisplayCompact), choose(40, windowHeight = 640.dp))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Large), choose(40, largest = ToneWordSize.Large))
        assertEquals(HeadlineLayout.Beside(ToneWordSize.Large), choose(80))
        assertEquals(HeadlineLayout.Below, choose(81))
        assertEquals(HeadlineLayout.Below, choose(100))
        assertEquals(HeadlineLayout.BelowSmaller(ToneWordSize.Medium), choose(102))
        assertEquals("below, so up to 100 px", HeadlineLayout.BelowSmaller(ToneWordSize.Medium), choose(200))
        assertEquals(HeadlineLayout.BelowSmaller(ToneWordSize.Small), choose(204))
        assertEquals("breaks", HeadlineLayout.BelowSmaller(ToneWordSize.Small), choose(1_000))
        assertEquals("breaks", HeadlineLayout.Below, choose(102, smallest = ToneWordSize.Large))
    }

    @Test
    fun measuredWidth_isTheDrawnWidth() =
        assertMeasuredAsDrawn(ToneWordSize.Display, ToneWordSize.DisplayCompact, ToneWordSize.Large)

    @Test
    fun measuredWidth_isTheDrawnWidth_inTheSmallSizes() = assertMeasuredAsDrawn(ToneWordSize.Medium, ToneWordSize.Small)

    private fun assertMeasuredAsDrawn(vararg sizes: ToneWordSize) {
        val words = listOf(
            Dongxi,
            Chuzuche,
            listOf(Zhuang, Zhuang),
            listOf(Zhuang, Zhuang.copy(tone = null)),
        )
        val measured = mutableMapOf<String, Int>()
        composeRule.setContent {
            AppTheme {
                Unlimited {
                    Column {
                        listOf(1f, 2f).forEach { fontScale ->
                            CompositionLocalProvider(LocalDensity provides Density(DENSITY, fontScale)) {
                                val measurer = rememberTextMeasurer()
                                val density = LocalDensity.current
                                for (case in cases(words, sizes.toList())) {
                                    val tag = "$fontScale $case"
                                    measured[tag] = density.toneWordWidth(
                                        measurer,
                                        case.word,
                                        case.size.metrics(case.hanziScale),
                                        case.showPinyin,
                                    )
                                    ToneWord(
                                        syllables = case.word,
                                        modifier = Modifier.testTag(tag),
                                        size = case.size,
                                        showPinyin = case.showPinyin,
                                        hanziScale = case.hanziScale,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        assertEquals(4 * sizes.size * 2 * 2 * 2, measured.size)
        val drawn = measured.keys.associateWith { composeRule.word(it).fetchSemanticsNode().size.width }
        assertEquals(drawn, measured)
        assertTrue(drawn.values.all { it > 0 })
    }

    @Test
    fun exactWidth_keepsTheWordOnOneLine() = assertExactWidth(Density(DENSITY))

    /** 16 dp is 44.2 px here: a line breaks when 45 px are not free, and the gap is drawn 44 px wide. */
    @Test
    fun exactWidth_keepsTheWordOnOneLine_atAnOddDensity() = assertExactWidth(Density(2.7625f))

    private fun assertExactWidth(density: Density) {
        var spare by mutableIntStateOf(0)
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides density) {
                    val word = density.toneWordWidth(
                        rememberTextMeasurer(),
                        Dongxi,
                        ToneWordSize.Display.metrics(1f),
                        showPinyin = true,
                    )
                    val width = with(density) { (word + 8.dp.roundToPx() + 56.dp.roundToPx() + spare).toDp() }
                    Box(Modifier.width(width)) { ToneWordHeadline(Dongxi, trailing = { Side() }) }
                }
            }
        }

        drawn(Dongxi).assertSize(height = 236.7f)
        spare = -1
        composeRule.waitForIdle()
        drawn(Dongxi).assertSize(height = 160f)
    }

    private fun setHeadline(
        word: List<ToneSyllable>,
        width: Dp,
        density: Density = Density(DENSITY),
        showPinyin: Boolean = true,
        feedbackOpen: Boolean = false,
    ) {
        composeRule.setContent {
            AppTheme {
                CompositionLocalProvider(LocalDensity provides density) {
                    Box(Modifier.width(width).testTag("holder")) {
                        ToneWordHeadline(
                            syllables = word,
                            showPinyin = showPinyin,
                            feedbackOpen = feedbackOpen,
                            trailing = { Side() },
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun Side() {
        Box(Modifier.size(56.dp).testTag("side"))
    }

    /** The [ToneWord] inside the headline: the only node a screen reader gets for the word. */
    private fun drawn(word: List<ToneSyllable>): SemanticsNodeInteraction =
        composeRule.onNode(hasText(word.string, substring = true))

    private fun assertBeside(word: List<ToneSyllable>) {
        val rect = drawn(word).rect
        assertEquals("center", rect.center.y / DENSITY, side.center.y / DENSITY, 0.5f)
        assertEquals("right of the trailing part", holder.right, side.right, 0f)
        assertTrue("$side should be right of $rect", side.left >= rect.right + 8 * DENSITY)
    }

    private data class Case(
        val word: List<ToneSyllable>,
        val size: ToneWordSize,
        val hanziScale: Float,
        val showPinyin: Boolean,
    )

    private fun cases(words: List<List<ToneSyllable>>, sizes: List<ToneWordSize>): List<Case> = words.flatMap { word ->
        sizes.flatMap { size ->
            listOf(1f, 1.3f).flatMap { scale -> listOf(true, false).map { Case(word, size, scale, it) } }
        }
    }

    private companion object {
        /** Px in a dp at xxhdpi. */
        const val DENSITY = 3f
    }
}
```

**Khung cho commit test.** Bốn file. `IntroCard.kt`, `MeaningCard.kt` và `GlossTable.kt` có chữ ký cuối, nội dung rỗng; `ToneWordHeadline.kt` nhận hai tham số mới mà chưa dùng. Khung đã qua `ktlintCheck`.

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
 * No size is over [largest]. [smallest] may be under [ToneWordSize.Large] for a word that should rather get smaller than
 * break: with [trailing] on its own line, it then has the largest size that fits on one line.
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
    largest: ToneWordSize = ToneWordSize.Display,
    smallest: ToneWordSize = ToneWordSize.Large,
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
            largest = largest,
            smallest = smallest,
            wordWidth = { toneWordWidth(measurer, syllables, it.metrics(hanziScale), showPinyin) },
        )
        val beside = layout is HeadlineLayout.Beside
        val room = if (beside && constraints.hasBoundedWidth) {
            loose.copy(maxWidth = constraints.maxWidth - sideWidth)
        } else {
            loose
        }
        val word = subcompose(HeadlineSlot.Word) {
            ToneWord(
                syllables = syllables,
                size = layout.size,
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
    val size: ToneWordSize

    data class Beside(override val size: ToneWordSize) : HeadlineLayout

    /** The trailing part is on its own line. */
    data object Below : HeadlineLayout {
        override val size = ToneWordSize.Large
    }

    /** [Below], with a word that would break in the large size. */
    data class BelowSmaller(override val size: ToneWordSize) : HeadlineLayout
}

/** Widths are in px. [sideWidth] is the trailing part with the gap before it, 0 without a trailing part. */
internal fun chooseHeadline(
    windowHeight: Dp,
    feedbackOpen: Boolean,
    available: Int,
    sideWidth: Int,
    largest: ToneWordSize = ToneWordSize.Display,
    smallest: ToneWordSize = ToneWordSize.Large,
    wordWidth: (ToneWordSize) -> Int,
): HeadlineLayout {
    val largestHere = when {
        windowHeight >= TallWindow -> ToneWordSize.Display
        feedbackOpen -> ToneWordSize.Large
        else -> ToneWordSize.DisplayCompact
    }
    return listOf(ToneWordSize.Display, ToneWordSize.DisplayCompact, ToneWordSize.Large)
        .filter { it >= largestHere }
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

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/GlossTable.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.api.Word

/** What each of [words] is read like and means. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun GlossTable(words: List<Word>, modifier: Modifier = Modifier, showPinyin: Boolean = true) = Unit
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/IntroCard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroExercise
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Inject

/** A new word or a new sentence to look at, without anything to answer (spec lesson, KB-12). */
internal class IntroCard @Inject constructor() : ExerciseType<IntroExercise> {
    override val type = ExerciseTypes.INTRO

    @Composable
    override fun Content(question: Question<IntroExercise>) = Unit
}

@Module
@InstallIn(SingletonComponent::class)
internal interface IntroCardModule {
    @Binds
    @IntoSet
    fun introCard(type: IntroCard): ExerciseType<*>
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/MeaningCard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import java.io.File

/** Finds the picture in a test, once it is drawn. */
internal const val PICTURE_TAG = "picture"

/** What a word means, beside its [picture]. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun MeaningCard(
    meaning: String,
    picture: File?,
    modifier: Modifier = Modifier,
    read: suspend (File, Int) -> ImageBitmap? = { file, sizePx -> readPicture(file, sizePx) },
) = Unit

/** Null when [file] is no picture. A picture much larger than [sizePx] is made smaller while reading, to save memory. */
@Suppress("UNUSED_PARAMETER", "RedundantSuspendModifier")
internal suspend fun readPicture(
    file: File,
    sizePx: Int,
    decode: (File, BitmapFactory.Options) -> Bitmap? = { _, _ -> null },
): ImageBitmap? = null
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên bản sao nói ở mục 1, có code thử của T-014 và T-022.
- **Phải chạy lại:** mục 4 theo đúng thứ tự khi làm task. Bản merge thật của T-014 hay T-022 có thể khác bản thử: bảng mã ở mục 3.1 cho biết điều đó với file "Sửa"; các file khác thì lần chạy test ở bước 2 và 3 cho biết.
- **Chưa kiểm:** ảnh vẽ trên CI Linux; TalkBack và tiếng thật; hình thật từ R2 (test dùng hình PNG tự vẽ, và một file `.webp` hỏng); R8 với dạng bài thật. Bản release qua được, nhưng `mapping.txt` không có lớp nào của `core.exercise`: chưa màn nào dùng module nên R8 bỏ hết. Bản release này không chứng minh gì về hai thẻ.

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| `:core:designsystem:testDebugUnitTest :core:exercise:testDebugUnitTest` | Khung, trước khi có code | 592 test (274 và 318), 53 đỏ (3 và 50). Biên dịch qua |
| `:core:designsystem:ktlintCheck :core:exercise:ktlintCheck` | Khung, rồi code cuối | Qua |
| `testDebugUnitTest`, `verifyRoborazziDebug` của hai module | Code cuối | 274 và 318 test, 0 đỏ; ảnh khớp |
| `scripts/check.sh` | Code cuối, đã commit trong bản sao | Qua: cả repo 3387 test, 0 lỗi, 191 ảnh |
| `:app:assembleStagingRelease` | Code cuối | Qua; xem "Chưa kiểm" |
| `DesignCompare.java`, như mục 4 | Ảnh của code cuối | Hai cặp ảnh, 7,5% và 4,9%, bảng ở dưới |
| 51 đột biến của mục 4 | Code cuối | Cả 51 có test đỏ, không lỗi biên dịch |

**Hilt.** `:app` phụ thuộc tạm `:core:exercise`, một `@EntryPoint` lấy `ExerciseTypeRegistry`, `:app:hiltJavaCompileStagingDebug` xanh. Đồ thị sinh ra có cả ba module `ChooseMeaningModule`, `IntroCardModule`, `TrueFalseModule`. Đã gỡ.

**So với thiết kế.** Lệnh so ảnh ở trên, chạy thật trên ảnh của code cuối. Phiên chính đã mở xem cả 11 ảnh ngày 2027-01-02; lượt ghi lại trên nền mới, sau khi có T-022, ra đúng từng byte 11 ảnh đó, nên kết quả xem vẫn đúng. Ảnh nào đổi sau lượt này thì so và xem lại. Cột giữa là tỉ lệ điểm ảnh khác mà chương trình in ra:

| Ảnh | Điểm ảnh khác | Khác ở đâu |
| --- | --- | --- |
| `LessonScreen_intro-word_light` | 7,5% | Nội dung dời lên (đệm đáy); chữ Hán gần pinyin; pinyin trong lời giải thích không tô màu |
| `LessonScreen_intro-sentence_light` | 4,9% | Nội dung dời lên (đệm đáy); chữ Hán gần pinyin |

Cả hai ảnh còn khác ở giờ, pin và vạch điều hướng của hệ thống, mà ảnh chụp không vẽ, và ở viền chữ. Lệch một, hai điểm ảnh cũng bị tính, nên tỉ lệ cao hơn cái mắt thấy.

**Lỗi tìm ra khi chạy thử, đã sửa trong code và test của plan:**

- `公共汽车` bị ngắt làm hai dòng ở khung 360, chữ 200%. Sửa bằng `smallest` ở `ToneWordHeadline`.
- Bản nháp đọc hết điểm ảnh của hình cả khi thẻ đã rời màn. Sửa ở `readPicture`, test ở `MeaningCardTest`.
- Ba đột biến sống sót ở lượt đầu: từ nhỏ lại dù chỉ có thẻ câu đi cùng (m09), nền hình có cả ở chế độ sáng (m35), bảng quên cỡ chữ Hán của app (m56). Đã siết test, và cả ba đỏ ở lượt cuối.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Hai module core; phần sửa có sẵn chỉ là hai tham số mặc định của `ToneWordHeadline` |
| B. Độ rõ của yêu cầu | 1 | Spec và hợp đồng dữ liệu rõ; nhiều khối trong một câu không có ảnh thiết kế, AI tự quyết |
| C. Khả năng kiểm chứng tự động | 2 | Mọi tiêu chí có test, nhưng trình đọc thật, hình thật và R8 phải chờ T-017 |
| D. Ảnh hưởng chéo | 2 | Dựng trên T-014 và T-022, T-022 chưa merge lúc viết plan; `ChooseMeaning` dùng `ToneWordHeadline` |
| E. Độ mới của kỹ thuật | 2 | Lần đầu đọc file hình bằng `BitmapFactory` trong giao diện; đã chạy thử |
| **Tổng** | 9 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `ToneWordHeadline.kt` của `:core:designsystem` và test của nó. Không chạm `FrameFixture.kt`, `SoundFixture.kt`, `QuestionAudio.kt`.
- **T-014** sửa cùng file `ToneWordHeadline.kt` (thêm `wordLengths`), **T-022** sửa `FrameFixture.kt` (thêm `current`): cả hai phải merge trước, không chạy song song với task này.
- Đề xuất thứ tự chạy: T-014, T-022, T-013.

**Cho ticket sau:**

- T-017: **kiểm lại R8.** Khi màn bài học dùng `ExerciseTypeRegistry`, chạy `:app:assembleStagingRelease`, tìm `core.exercise.question.IntroCard` trong `app/build/outputs/mapping/stagingRelease/mapping.txt`, rồi mở bản release trên máy và xem một thẻ từ, một thẻ câu.
- T-017: kiểm trên máy thật: TalkBack đọc thẻ từ theo thứ tự tiêu đề, từ, loa, nghĩa, Hán Việt, lời giải thích; đọc bảng của thẻ câu từng hàng; hình `.webp` thật từ R2 hiện đúng ở chế độ sáng và tối.
- Lát 3, thẻ ngữ pháp: thêm một nhánh vào `when (block)` của `IntroCard`. `when` không có `else`, nên khối mới của `IntroBlock` mà chưa vẽ thì không biên dịch được.
- Dạng bài nào cần từ dài nhỏ lại thay vì ngắt thì truyền `smallest` cho `ToneWordHeadline`. Câu chọn nghĩa hiện vẫn ngắt ở Large; đổi hay không là việc của ticket khác.
- T-015, người soạn nội dung: từ của `tokens` mà bài không có trong `words` thì câu vẫn hiện chữ đó, nhưng không có pinyin và không có hàng trong bảng nghĩa.

## 7. Điều kiện dừng riêng

- T-014 hay T-022 chưa có trên nhánh chính: dừng, không tự ghép code của hai task đó.
- Nhánh chính đã đổi `ToneWordHeadline.kt`, và không ghép được mà giữ nguyên cả hai phần: dừng.
- Một ảnh ngoài mục 3.2 đổi mà không phải do nhiễu vẽ, nhất là ảnh của câu chọn nghĩa và trang mẫu chữ kèm thanh: dừng.

## 8. Câu hỏi cho người duyệt

1. Từ dài nhỏ lại (tới cỡ Small) thay vì bị ngắt, và `ToneWordHeadline` của module core có thêm `largest`, `smallest`. Duyệt không? Đề xuất: đồng ý. Mặc định giữ hành vi cũ, và người mới học đọc một từ nguyên dòng dễ hơn một từ bị ngắt.
2. Câu `intro` có từ hai thẻ từ trở lên thì mỗi từ nhỏ hơn. Thiết kế không vẽ trường hợp này. Đề xuất: đồng ý.
3. Hình chưa tải xong hay lỗi thì bỏ hình, không có nút tải lại hình. Đề xuất: đồng ý, ticket ghi thẻ vẫn dùng được khi thiếu hình; `LessonFiles` tự lo việc tải.
4. Tắt Pinyin thì cột pinyin của bảng để trống, không dồn lại. Đề xuất: đồng ý, để bảng không nhảy.
5. Ba chỗ khác thiết kế để nguyên, như mục 3.1 ghi. Đề xuất: đồng ý.
6. **`scripts/plan-check.py` không kiểm phần ảnh thiết kế của plan này.** Quy tắc 4 của nó chỉ chạy khi plan nhắc tên script shell so ảnh, và khi chạy thì chỉ nhận ảnh chuẩn ở `feature/lesson/src/test/screenshots/`. Hai ảnh của T-013 nằm ở `core/exercise/src/test/screenshots/`, nên quy tắc sẽ báo thiếu cả hai dù ảnh có thật. Plan không nhắc tên script đó, nên "plan-check qua" không nói gì về hai ảnh này. Chúng được kiểm bằng: hai screenshot test cùng tên trong `:core:exercise` (`verifyRoborazziDebug`, chạy trong `check.sh` và CI); lệnh `DesignCompare.java` ở mục 4, tỉ lệ ở mục 4.1; và người duyệt mở hai cặp ảnh. Đồng ý cách kiểm này không? Đề xuất: đồng ý, như plan T-014.

## 9. Quyết định duyệt

- **Quyết định:**
- **Người duyệt:** , **duyệt chéo:**
- **Ghi chú:**

## 10. Nhật ký thực hiện
