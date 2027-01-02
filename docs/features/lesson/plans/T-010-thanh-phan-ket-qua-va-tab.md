---
ticket: T-010
title: Thành phần kết quả, trạng thái và thanh tab
status: done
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

# PLAN T-010: THÀNH PHẦN KẾT QUẢ, TRẠNG THÁI VÀ THANH TAB

## 1. Tóm tắt

Thêm vào `:core:designsystem` chín thành phần không có phần xử lý: `ResultBand`, `ScoreLine`, `ScoreGauge`, `ToneMarker`, `WordRow`, `InfoCard`, `StateMessage`, `Skeleton`, `BottomNav`, kèm ba trang catalog và chữ Anh, Việt. Sửa `ProgressBar` để phần đã làm dừng đúng ở tiến độ và không còn khấc. Toàn bộ code và test nằm trong plan, đã chạy thử trên bản ghép của nhánh chính `0b8a5b4` với code của plan T-009 (mục 4.1). Kiểm bằng test đo cỡ, vị trí, màu điểm ảnh, ngữ nghĩa, và ảnh chuẩn: 8 ảnh mới, 13 ảnh ghi lại.

## 2. Hiểu yêu cầu

Plan viết theo trạng thái sau khi T-007, T-008 và T-009 đã merge. Ticket thuộc lát 0, không trọn kịch bản nào; tiêu chí lấy từ phạm vi, định nghĩa hoàn thành của ticket và phần liên quan của KB-43 (spec `lesson`), KB-12 (spec `path`):

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| DOD-1 | Mỗi thành phần có trang catalog sáng và tối, có test vừa khung | Ba trang theo quy tắc ba file của plan T-007, mục 3.1 |
| DOD-2 | `ScoreGauge` đúng ở 0%, mức ngay dưới ngưỡng, đúng ngưỡng và 100% | Đo màu điểm ảnh hai bên vạch ở 0, 79, 80, 100 với ngưỡng 80 |
| DOD-3 | Khung 360 x 640, chữ 200%: chữ không bị cắt hay đè | Áp cho từng thành phần, chưa phải cả màn |
| DOD-4 | Trình đọc màn hình đọc được điểm, từng từ và tab đang chọn | Nội dung, tiêu đề, vai trò, trạng thái trong cây ngữ nghĩa |
| PB | `ProgressBar` không có khấc, không dài quá, giữ `ProgressBarRangeInfo` | Nền liền, phần đã làm vẽ đè lên, dừng đúng ở tiến độ |
| KB-43 | Màu luôn có dấu hay chữ đi kèm; chữ Hán đọc bằng giọng tiếng Trung | `ResultBand` bắt buộc có chữ; đoạn chữ Hán trong câu tiếng Việt mang ngôn ngữ zh-Hans |
| KB-12 | Chế độ tối dùng màu tối; trình đọc đọc được lý do khóa | Màu lấy từ theme; `ScoreGauge` đọc cả hai con số |

Thiết kế tham chiếu: `features/lesson/design/context/components.md`, mục 4, phần của từng thành phần; `LessonResultScreen_passed_light.md`, `LessonResultScreen_failed_light.md` cùng thư mục; `PathScreen_loading_light.md`, `PathScreen_error_light.md` trong `features/path/design/context/`. Ticket không vẽ màn nào.

ADR liên quan: ADR-0008, ADR-0020, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write. `ProgressBar.kt` đã có: đọc rồi thay cả file. Cỡ, màu, kiểu chữ lấy từ token của T-007, chữ Hán và đường thanh từ T-008; không thêm token.

**Quyết định đã chọn.**

- **`ProgressBar` tự vẽ**, không dùng `LinearProgressIndicator`. Triệu chứng đã đo trên bản cũ: thanh 200 dp ở 50% thì điểm x = 101 vẫn là màu phần đã làm, và dọc mép trên có điểm ảnh màu nền màn (khấc). Hệ quả: ở `ScoreGauge`, 79% và 80% vẽ quá vạch. Chưa đọc mã nguồn thư viện, nên plan không khẳng định nguyên nhân bên trong nó; lời giải thích trong KDoc của file là suy từ triệu chứng. Giữ nguyên chữ ký, `ProgressBarRangeInfo`, và vùng chạm của trình đọc cao thêm 10 dp mỗi phía. Có chiều phải sang trái.
- **`ResultBand` là hai hàm cùng tên**, để dải không thể thiếu chữ: một hàm bắt buộc `label: String` (kèm `labelIcon`, `headline` tùy chọn), một hàm bắt buộc `headline: String`. Thiếu cả hai là lỗi biên dịch, không phải lỗi lúc chạy, áp cho mọi kiểu dải; mọi dải trong thiết kế đều có ít nhất một trong hai. Kiểu không chặn được chuỗi rỗng. Không gộp lại thành một hàm có hai tham số nullable.
- Tiêu đề cho trình đọc là `label`, không có thì là `headline`.
- `hanziInText` gắn phông Hán và zh-Hans cho đoạn chữ Hán trong một `String`. Các tham số chữ sau đi qua nó, nên nơi gọi không phải nhớ: `label`, `headline` của `ResultBand`; `label`, `detail` của `ScoreLine`; `title`, `detail` của `WordRow`, `InfoCard`; `title`, `message` của `StateMessage`. Không đi qua nó: `value` của `ScoreLine` (con số) và nhãn của `BottomNav`. Chỉ nhận ký tự Hán, kể cả chữ hiếm ngoài BMP; dấu câu toàn khổ (`，`, `。`) không thuộc đoạn chữ Hán, nên "你好，老师" thành hai đoạn và dấu dùng phông Latin. T-009 làm khác: nơi gọi dựng `AnnotatedString`.
- `exactLineHeight`: Compose không cho dòng đầu và dòng cuối thấp hơn mức phông đòi, nên dòng 52 của thiết kế thành 57,3. Modifier này trả đúng chiều cao thiết kế, chữ vẫn nguyên và tràn đều hai đầu. Nó tính theo tỉ lệ dòng trên cỡ chữ, vì ở chữ 200% Android phóng chữ không tuyến tính.
- **`hanziInText` và `exactLineHeight` là hàm công khai** của module. Lý do: lần chạy thử T-019 cho thấy màn của feature tự vẽ tên bài có chữ Hán, nên cần gắn phông và ngôn ngữ cho phần đó, và cần giữ đúng chiều cao dòng. Để `internal` thì feature phải chép lại hai hàm.
- **`InfoCard` có `style: InfoCardStyle`**, cùng cách với `StateMessageStyle`: `Plain` (mặc định) và `Error`. `Error` theo `LessonResultScreen_submit-error_light.md`: nền `errorContainer`; biểu tượng, tiêu đề và chữ phụ đều `onErrorContainer`. Mẫu là `SubmitErrorCard` ở cuối trang `ResultCatalog`, vì trang `ResultDetailCatalog` không còn đủ chỗ.
- `ProgressBar` nhận NaN (0 chia 0, ví dụ mục tiêu bằng 0) thì coi là 0. Một hàm `shownPart` dùng cho cả phần vẽ và `ProgressBarRangeInfo`; bản cũ ném `IllegalArgumentException: current must not be NaN`.
- `ScoreGauge(score, required)` nhận số nguyên: nơi gọi làm tròn điểm xuống, ngưỡng lên. Cao 40, gồm 4 phần vạch thò xuống. Nhãn "Cần" không đủ chỗ bên trái thì sang phải vạch; hai nhãn chạm nhau thì "Bạn được" lên hàng riêng.
- Ba khóa chữ là `result_gauge_yours`, `result_gauge_required`, `result_gauge_description`, khác tên trong hai `design/README.md` (`lesson_result_gauge_*`, `path_score_*`), vì hai feature dùng chung một thành phần. Chữ giữ nguyên của thiết kế.
- `ToneMarker` là ô 40 x 30 của đường thanh trong khung 72 x 56, dùng trong `WordRow` và ô mốc lộ trình nên để công khai. 1 tới 3 thanh một hàng, 4 thanh 2 x 2, từ 5 thanh ba cột. `tones` rỗng thì ô trơn `surfaceVariant`.
- `WordRow`: thiếu thanh hay pinyin của bất kỳ âm tiết nào thì không vẽ cả pinyin lẫn đường thanh, theo quy tắc của T-008.
- `ScoreLine` là `FlowRow`: chữ lớn thì phần chữ xuống dưới con số.
- `StateMessage` có `Error` (thiết kế vẽ) và `Notice` (thiết kế không vẽ, lấy `primaryContainer` như `StateArt`).
- `Skeleton`: nhịp 800 ms, độ mờ 0,5 tới 1; thiết kế không ghi hiệu ứng. Máy tắt hiệu ứng thì giữ màu đủ. Khối là `Box`, không phải `Spacer`: `Spacer` chỉ có chiều cao tối thiểu thì nền vẽ cao 0 dù test đo cỡ vẫn xanh.
- `BottomNav`: nhãn rộng hơn tab ở chữ lớn thì mọi nhãn cùng thu nhỏ một hệ số. Nhãn dùng `exactLineHeight`, nên viên nền gần đúng chỗ thiết kế nhất (mục 4.1). Viền trên tính trong 64; thanh tự chừa thanh điều hướng qua `windowInsets`.

**Không làm ở đây:** `FactRow`, thẻ điểm nói, chuỗi ngày, biến thể `[flat]` có biểu tượng 48 của `ResultBand`, `InfoCard` xếp dọc (`LessonResultScreen_speaking-skipped_light.md`, thẻ điểm nói thuộc lát sau), báo thông báo lỗi cho TalkBack khi nó hiện ra (`liveRegion`: màn dùng nó quyết định, mục 6), biểu tượng `ic_mic`, `ic_style`, `ic_school`. Thẻ điểm nói ở trang mẫu dùng hình loa vì chưa có `ic_mic`.

**Số đo và nguồn** (nguồn là `components.md`, phần cùng tên, trừ chỗ ghi khác):

| Phần | Giá trị ở khung 411 | Nguồn |
| --- | --- | --- |
| `ResultBand` đạt, có đường thanh | cao 228 | `LessonResultScreen_passed_light.md` |
| `ResultBand` chưa đạt, có thang điểm | cao 264 | `LessonResultScreen_failed_light.md` |
| `ResultBand` không đường thanh | cao 164 | 228 trừ 48 của đường thanh và 16 khoảng cách |
| `ScoreGauge` | 379 x 40, thanh cao 12, vạch rộng 4 | `ScoreGauge` |
| `WordRow` | cao 56; hai dòng chữ 64 | `WordRow` |
| `ToneMarker` | 72 x 56 | `WordRow`, `Milestone` |
| `InfoCard` | cao 76; không có `detail` 64 | `InfoCard` |
| `InfoCard` kiểu `Error` | 379 x 96, `detail` hai dòng | `LessonResultScreen_submit-error_light.md` |
| `StateMessage` lỗi | cao 296; không nút 220 | `PathScreen_error_light.md` |
| `Skeleton` | cao mặc định 16 | `Skeleton` |
| `BottomNav` | cao 64, cộng thanh điều hướng 24 thành 88; viên nền 60 x 32 | `BottomNav` |

Các số này đã đo trên code chạy thử (mục 4.1). Viên nền đúng cỡ 60 x 32 và nằm lệch lên 1 điểm ảnh (0,33 dp) so với ảnh thiết kế: câu hỏi 1 ở mục 8.

**Chữ hiển thị.** File riêng, không chung với T-009.

`core/designsystem/src/main/res/values-vi/strings_result.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="result_gauge_yours">Bạn được %1$d%%</string>
    <string name="result_gauge_required">Cần %1$d%%</string>
    <string name="result_gauge_description">Được %1$d%%, cần %2$d%%</string>
</resources>
```

`core/designsystem/src/main/res/values/strings_result.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Texts of ScoreGauge, on the result of a lesson and on a lesson locked by its score. Both are whole percents. -->
    <string name="result_gauge_yours">You scored %1$d%%</string>
    <string name="result_gauge_required">%1$d%% needed</string>
    <string name="result_gauge_description">Scored %1$d%%, %2$d%% needed</string>
</resources>
```

**Thành phần.**

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/BottomNav.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** One tab of [BottomNav]. [selectedIcon] is the filled form of [icon]. */
@Immutable
data class BottomNavItem(val label: String, @DrawableRes val icon: Int, @DrawableRes val selectedIcon: Int = icon)

/**
 * The tabs at the bottom of the app. The selected one has a filled pill behind its icon, and a screen reader says that
 * it is selected. The ground goes on under the navigation bar of the phone, [windowInsets] keeps the tabs above it.
 */
@Composable
fun BottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) {
    Column(modifier = modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        HorizontalDivider(thickness = StrokeWidth.hair, color = MaterialTheme.colorScheme.outlineVariant)
        BoxWithConstraints(modifier = Modifier.windowInsetsPadding(windowInsets)) {
            val labelStyle = fittingLabelStyle(items, room = maxWidth / items.size - Spacing.xs * 2)
            Row(modifier = Modifier.fillMaxWidth().selectableGroup()) {
                items.forEachIndexed { index, item ->
                    NavTab(
                        item = item,
                        selected = index == selectedIndex,
                        labelStyle = labelStyle,
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTab(
    item: BottomNavItem,
    selected: Boolean,
    labelStyle: TextStyle,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = Sizes.navBar - StrokeWidth.hair)
            .padding(vertical = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.xxs, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(width = Sizes.navPillWidth, height = Sizes.navPillHeight)
                .background(if (selected) scheme.primary else Color.Transparent, RoundedCornerShape(Radius.md)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (selected) item.selectedIcon else item.icon),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            )
        }
        Text(
            text = item.label,
            modifier = Modifier.exactLineHeight(labelStyle),
            color = if (selected) scheme.primary else scheme.onSurfaceVariant,
            style = labelStyle,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** The style of the labels, all smaller by the same factor when a large font makes one wider than its tab. */
@Composable
private fun fittingLabelStyle(items: List<BottomNavItem>, room: Dp): TextStyle {
    val style = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val widest = items.maxOf { measurer.measure(it.label, style, maxLines = 1, softWrap = false).size.width }
    return with(LocalDensity.current) {
        val factor = room.toPx() / widest
        if (factor >= 1f) style else style.copy(fontSize = (style.fontSize.toPx() * factor).toSp())
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ExactLineHeight.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.TextStyle
import kotlin.math.roundToInt

/**
 * Gives a text of [style] the height of its lines in the design. Compose never makes the first and the last line lower
 * than the font, which is 1.28 times its size: the 52 of `displayMedium` would be 57. The text itself stays whole and
 * goes over both ends by the same amount, so there has to be a little space above and below it.
 * Use it with the style of the text: `Text(text, Modifier.exactLineHeight(style), style = style)`.
 */
fun Modifier.exactLineHeight(style: TextStyle): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    // As Compose does it: with a large font scale a size grows less the larger it is, and the line keeps its ratio to
    // the size of the font.
    val lineHeight = style.fontSize.toPx() * (style.lineHeight.value / style.fontSize.value)
    val height = ((placeable.height / lineHeight).roundToInt() * lineHeight).roundToInt()
    layout(placeable.width, height) { placeable.place(0, (height - placeable.height) / 2) }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanziInText.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import com.vglstudio.tuthanh.core.designsystem.theme.HanziFamily
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale

/**
 * [text] with the font and the language of Chinese on its Chinese characters, so a screen reader says them in Chinese
 * also inside a Vietnamese sentence. A component that takes a plain String does this itself: no caller can forget it.
 * In a `Text` of a feature: `Text(text = hanziInText(lessonName))`.
 */
fun hanziInText(text: String): AnnotatedString {
    val style = SpanStyle(fontFamily = HanziFamily, localeList = HanziLocale)
    val parts = Hanzi.findAll(text).map { AnnotatedString.Range(style, it.range.first, it.range.last + 1) }
    return AnnotatedString(text = text, spanStyles = parts.toList())
}

private val Hanzi = Regex("""\p{IsHan}+""")
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/InfoCard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** What an [InfoCard] is about: a plain fact, or something that failed. */
enum class InfoCardStyle { Plain, Error }

/** Card with one fact: an [icon], a [title] and a [detail]. A screen reader says it as one and skips the icon. */
@Composable
fun InfoCard(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    style: InfoCardStyle = InfoCardStyle.Plain,
) {
    val scheme = MaterialTheme.colorScheme
    val isError = style == InfoCardStyle.Error
    Surface(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(Radius.md),
        color = if (isError) scheme.errorContainer else scheme.surface,
        contentColor = if (isError) scheme.onErrorContainer else scheme.onBackground,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.iconLg))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = hanziInText(title), style = MaterialTheme.typography.titleSmall)
                if (detail != null) {
                    Text(
                        text = hanziInText(detail),
                        color = if (isError) scheme.onErrorContainer else scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ProgressBar.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes

/**
 * Horizontal progress bar of the brand: the filled part lies on a track that is whole, and ends exactly at
 * [progress], between 0 and 1. `LinearProgressIndicator` cannot draw this: its round ends go past the progress, and
 * its track starts after the filled part, which leaves a notch.
 */
@Composable
fun ProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
    height: Dp = Sizes.progress,
) {
    Spacer(
        modifier = modifier
            .progressSemantics(progress)
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(Radius.full))
            .background(trackColor)
            .drawBehind {
                val filled = size.width * shownPart(progress)
                val start = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - filled
                drawRoundRect(
                    color = color,
                    topLeft = Offset(start, 0f),
                    size = Size(filled, size.height),
                    cornerRadius = CornerRadius(minOf(filled, size.height) / 2),
                )
            },
    )
}

/** [progress] between 0 and 1. A part of nothing, 0 / 0, is NaN: it counts as 0, where the range info would throw. */
private fun shownPart(progress: () -> Float): Float = progress().let { if (it.isNaN()) 0f else it.coerceIn(0f, 1f) }

/** Says how far the progress is. The bar is too thin for a screen reader to focus, so its focus area is higher. */
private fun Modifier.progressSemantics(progress: () -> Float): Modifier = this
    .layout { measurable, constraints ->
        val extra = FocusPadding.roundToPx()
        val placeable = measurable.measure(constraints.offset(vertical = 2 * extra))
        layout(placeable.width, placeable.height - 2 * extra) { placeable.place(0, -extra) }
    }
    .semantics(mergeDescendants = true) {
        progressBarRangeInfo = ProgressBarRangeInfo(shownPart(progress), 0f..1f)
    }
    .padding(vertical = FocusPadding)

/** The same as the indicators of Material 3. */
private val FocusPadding = 10.dp
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ResultBand.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The look of a [ResultBand]: [Good] for a pass, in the color of the first tone; [Flat] for a result that is not
 * there yet; [Focus] for news or an offer. The look alone says nothing to a screen reader, so a band cannot be made
 * without a label or a headline that says the result in words.
 */
enum class ResultBandStyle { Good, Flat, Focus }

/**
 * Band over the whole width at the top of a result: the pitch lines of [tones] in equal parts, a [label] with its
 * [labelIcon], a [headline], then [content], all in the color of the band. The label is the heading of the screen.
 */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    label: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    labelIcon: Painter? = null,
    headline: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Band(style, modifier, tones, label, labelIcon, headline, content)
}

/** The band without a label: the [headline] is the heading of the screen. */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    headline: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Band(style, modifier, tones, label = null, labelIcon = null, headline, content)
}

@Composable
private fun Band(
    style: ResultBandStyle,
    modifier: Modifier,
    tones: List<Tone>,
    label: String?,
    labelIcon: Painter?,
    headline: String?,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bandColor(style, tones),
        contentColor = bandContentColor(style),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            if (tones.isNotEmpty()) BandTones(tones, style)
            if (label != null) BandLabel(label, labelIcon)
            if (headline != null) {
                Text(
                    text = hanziInText(headline),
                    modifier = Modifier
                        .exactLineHeight(MaterialTheme.typography.headlineLarge)
                        .then(if (label == null) Modifier.semantics { heading() } else Modifier),
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
            ProvideTextStyle(MaterialTheme.typography.bodyLarge) { content() }
        }
    }
}

@Composable
private fun BandTones(tones: List<Tone>, style: ResultBandStyle) {
    Row(
        modifier = Modifier.padding(bottom = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        tones.forEach { tone ->
            BoxWithConstraints(
                modifier = Modifier.weight(1f).height(Sizes.record),
                contentAlignment = Alignment.Center,
            ) {
                // As wide as its part: a line keeps its shape, it is never stretched to fill the height.
                val height = Sizes.record * (maxWidth / contourWidth(Sizes.record)).coerceAtMost(1f)
                ToneContour(tone = tone, height = height, color = toneLineColor(tone, style))
            }
        }
    }
}

@Composable
private fun BandLabel(label: String, icon: Painter?) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.icon))
        Text(
            text = hanziInText(label),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun bandColor(style: ResultBandStyle, tones: List<Tone>): Color = when (style) {
    ResultBandStyle.Good -> (tones.firstOrNull() ?: Tone.First).containerColor()
    ResultBandStyle.Flat -> MaterialTheme.colorScheme.surfaceVariant
    ResultBandStyle.Focus -> AppTheme.colors.focus
}

@Composable
private fun bandContentColor(style: ResultBandStyle): Color = when (style) {
    ResultBandStyle.Good -> AppTheme.colors.onToneContainer
    ResultBandStyle.Flat -> MaterialTheme.colorScheme.onSurface
    ResultBandStyle.Focus -> AppTheme.colors.onFocus
}

@Composable
private fun toneLineColor(tone: Tone, style: ResultBandStyle): Color = when (style) {
    ResultBandStyle.Good -> AppTheme.colors.onToneContainer
    ResultBandStyle.Flat -> MaterialTheme.colorScheme.outline
    ResultBandStyle.Focus -> tone.textColor(onFocus = true)
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ScoreGauge.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Constraints
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth
import kotlin.math.roundToInt

object ScoreGaugeTestTags {
    const val BAR = "score_gauge_bar"
    const val REQUIRED_LINE = "score_gauge_required_line"
}

/**
 * How far [score] is from [required], both in whole percents: a bar with a line at the score that is needed. The
 * caller rounds [score] down and [required] up, so a score that is not enough never looks like one that is.
 * The bar has one color on both sides of the line; the words say both numbers, and a screen reader says them at once.
 */
@Composable
fun ScoreGauge(score: Int, required: Int, modifier: Modifier = Modifier) {
    val shownScore = score.coerceIn(0, 100)
    val shownRequired = required.coerceIn(0, 100)
    val description = stringResource(R.string.result_gauge_description, shownScore, shownRequired)
    Layout(
        content = {
            GaugeLabel(stringResource(R.string.result_gauge_yours, shownScore))
            GaugeLabel(stringResource(R.string.result_gauge_required, shownRequired))
            ProgressBar(
                progress = { shownScore / 100f },
                modifier = Modifier.testTag(ScoreGaugeTestTags.BAR),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                height = Spacing.smd,
            )
            Box(
                modifier = Modifier
                    .testTag(ScoreGaugeTestTags.REQUIRED_LINE)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(Radius.full)),
            )
        },
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        measurePolicy = gaugeMeasurePolicy(shownRequired / 100f),
    )
}

@Composable
private fun GaugeLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.exactLineHeight(MaterialTheme.typography.labelMedium),
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.labelMedium,
    )
}

/**
 * The label of the needed score ends just before the line, or starts just after it when there is no room before it.
 * When the other label would touch it or the line, that label gets a row of its own, above the line.
 */
private fun gaugeMeasurePolicy(required: Float) = MeasurePolicy { (yours, needed, bar, line), constraints ->
    val width = constraints.maxWidth
    val gap = Spacing.sm.roundToPx()
    val lineWidth = StrokeWidth.thick.roundToPx()
    val overhang = Spacing.xs.roundToPx()

    val threshold = (width * required).roundToInt()
    val lineX = (threshold - lineWidth / 2).coerceIn(0, width - lineWidth)
    val roomBefore = (threshold - gap).coerceAtLeast(0)
    val roomAfter = (width - threshold - gap).coerceAtLeast(0)
    val isBefore = roomBefore >= roomAfter || needed.naturalWidth() <= roomBefore

    val yoursPlaceable = yours.measure(Constraints(maxWidth = width))
    val neededPlaceable = needed.measure(Constraints(maxWidth = if (isBefore) roomBefore else roomAfter))
    val neededX = if (isBefore) threshold - gap - neededPlaceable.width else threshold + gap
    val sharesRow = yoursPlaceable.width + gap <= minOf(neededX, lineX)
    val neededY = if (sharesRow) 0 else yoursPlaceable.height + overhang

    val barPlaceable = bar.measure(Constraints.fixedWidth(width))
    val barY = maxOf(yoursPlaceable.height, neededY + neededPlaceable.height) + gap
    val bottom = barY + barPlaceable.height + overhang
    val linePlaceable = line.measure(Constraints.fixed(lineWidth, bottom - neededY))

    layout(width, bottom) {
        yoursPlaceable.placeRelative(0, 0)
        neededPlaceable.placeRelative(neededX, neededY)
        barPlaceable.placeRelative(0, barY)
        linePlaceable.placeRelative(lineX, neededY)
    }
}

private fun Measurable.naturalWidth(): Int = maxIntrinsicWidth(Constraints.Infinity)
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ScoreLine.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The one big number of a [ResultBand], in its color, such as "92%", with what it is ([label]) and a [detail]. With a
 * large font the words go below the number. A screen reader says all of it at once.
 */
@Composable
fun ScoreLine(value: String, modifier: Modifier = Modifier, label: String? = null, detail: String? = null) {
    FlowRow(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = value,
            modifier = Modifier.exactLineHeight(MaterialTheme.typography.displayMedium),
            style = MaterialTheme.typography.displayMedium,
        )
        if (label != null || detail != null) {
            Column {
                if (label != null) Text(text = hanziInText(label), style = MaterialTheme.typography.titleSmall)
                if (detail != null) Text(text = hanziInText(detail), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/Skeleton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * Block in place of content that is loading, as large as [modifier] says, 16 high by default. It pulses for as long
 * as it is there, so a test that draws it has to stop the clock. When the phone has animations turned off it stays in
 * its full color. Screen readers skip it: the container of the blocks says that the screen is loading.
 */
@Composable
fun Skeleton(modifier: Modifier = Modifier, radius: Dp = Radius.sm) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha = transition.animateFloat(
        initialValue = FAINT,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(PULSE_MILLIS), RepeatMode.Reverse),
        label = "skeleton alpha",
    )
    // Not a Spacer: with only a least height that one draws nothing.
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = Spacing.md)
            .graphicsLayer { this.alpha = alpha.value }
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(radius)),
    )
}

/** Time of one half of the pulse. */
internal const val PULSE_MILLIS = 800
private const val FAINT = 0.5f
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/StateMessage.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** What a [StateMessage] is about: something failed, or there is just something to know. */
enum class StateMessageStyle { Error, Notice }

/**
 * Message in place of the content of a screen: an [icon], a [title], a [message] and an [action], such as a button
 * that tries again. The caller puts it in the middle and lets it scroll on a small screen.
 */
@Composable
fun StateMessage(
    icon: Painter,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    style: StateMessageStyle = StateMessageStyle.Error,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StateArt(icon, style)
        Text(
            text = hanziInText(title),
            modifier = Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = hanziInText(message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (action != null) Box(modifier = Modifier.padding(top = Spacing.md)) { action() }
    }
}

@Composable
private fun StateArt(icon: Painter, style: StateMessageStyle) {
    val scheme = MaterialTheme.colorScheme
    val isError = style == StateMessageStyle.Error
    Surface(
        modifier = Modifier.padding(bottom = Spacing.sm).size(Sizes.record),
        shape = RoundedCornerShape(Radius.lg),
        color = if (isError) scheme.errorContainer else scheme.primaryContainer,
        contentColor = if (isError) scheme.onErrorContainer else scheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painter = icon, contentDescription = null, modifier = Modifier.size(Sizes.iconLg))
        }
    }
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneMarker.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import kotlin.math.ceil

/**
 * Tile that stands for a word: the pitch lines of its [tones] on the color of the first one. Without [tones] the
 * reading is not known, and the tile is plain. Screen readers skip it: the word next to it has the pinyin.
 */
@Composable
fun ToneMarker(
    tones: List<Tone>,
    modifier: Modifier = Modifier,
    containerColor: Color = tones.firstOrNull()?.containerColor() ?: MaterialTheme.colorScheme.surfaceVariant,
    color: Color = AppTheme.colors.onToneContainer,
    border: BorderStroke? = null,
) {
    Surface(
        modifier = modifier.size(width = Sizes.markerWidth, height = Sizes.marker),
        shape = RoundedCornerShape(Radius.md),
        color = containerColor,
        border = border,
    ) {
        if (tones.isNotEmpty()) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(Sizes.markerWidth * GLYPH_WIDTH, Sizes.markerGlyph)) {
                    drawTones(tones, color)
                }
            }
        }
    }
}

@Composable
@ReadOnlyComposable
internal fun Tone.containerColor(): Color {
    val colors = AppTheme.colors
    return when (this) {
        Tone.First -> colors.tone1Container
        Tone.Second -> colors.tone2Container
        Tone.Third -> colors.tone3Container
        Tone.Fourth -> colors.tone4Container
        Tone.Neutral -> colors.tone5Container
    }
}

/** Up to three tones are in one row and four are two by two, as large as the space allows, in its middle. */
private fun DrawScope.drawTones(tones: List<Tone>, color: Color) {
    val columns = if (tones.size == 4) 2 else minOf(tones.size, 3)
    val rows = ceil(tones.size / columns.toFloat())
    val factor = minOf(size.width / (columns * CELL_WIDTH), size.height / (rows * CELL_HEIGHT))
    val left = (size.width - columns * CELL_WIDTH * factor) / 2
    val top = (size.height - rows * CELL_HEIGHT * factor) / 2
    val lineWidth = if (tones.size == 1) SINGLE_LINE_WIDTH else LINE_WIDTH
    translate(left, top) {
        scale(factor, pivot = Offset.Zero) {
            tones.forEachIndexed { index, tone ->
                translate(index % columns * CELL_WIDTH, index / columns * CELL_HEIGHT) {
                    drawTone(tone, color, lineWidth)
                }
            }
        }
    }
}

private fun DrawScope.drawTone(tone: Tone, color: Color, lineWidth: Float) {
    fun line(start: Offset, end: Offset) = drawLine(color, start, end, lineWidth, StrokeCap.Round)
    when (tone) {
        Tone.First -> line(Offset(7f, 7f), Offset(33f, 7f))

        Tone.Second -> line(Offset(8f, 23f), Offset(32f, 6f))

        Tone.Third -> {
            val path = Path().apply {
                moveTo(6f, 9f)
                cubicTo(11f, 29f, 24f, 29f, 34f, 5f)
            }
            drawPath(path, color, style = Stroke(width = lineWidth, cap = StrokeCap.Round))
        }

        Tone.Fourth -> line(Offset(8f, 6f), Offset(32f, 23f))

        Tone.Neutral -> drawCircle(color, radius = DOT_RADIUS, center = Offset(20f, 16f))
    }
}

/** Widest the lines get, as a part of the tile. */
private const val GLYPH_WIDTH = 0.8f

/** The frame that the design draws one tone in. */
private const val CELL_WIDTH = 40f
private const val CELL_HEIGHT = 30f
private const val SINGLE_LINE_WIDTH = 6f
private const val LINE_WIDTH = 7f
private const val DOT_RADIUS = 5f
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/WordRow.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * A word in a list: its [ToneMarker], its characters with pinyin, a [title] such as its meaning, and a [detail]. When
 * the reading of any of [syllables] is not known, the row shows neither pinyin nor tones, because half a reading
 * would be a wrong one. A screen reader says the row as one.
 */
@Composable
fun WordRow(syllables: List<ToneSyllable>, title: String, modifier: Modifier = Modifier, detail: String? = null) {
    val tones = syllables.mapNotNull { it.knownTone }.takeIf { it.size == syllables.size }.orEmpty()
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToneMarker(tones = tones)
        Column(modifier = Modifier.weight(1f)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                HanziText(
                    text = syllables.joinToString("") { it.hanzi },
                    style = AppTheme.textStyles.hanziInline,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                PinyinText(syllables = syllables)
            }
            Text(
                text = hanziInText(title),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
            if (detail != null) {
                Text(
                    text = hanziInText(detail),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
```

**Catalog**, theo quy tắc ba file của T-007. Chữ mẫu viết thẳng trong code như các trang đã có.

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ResultCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.InfoCardStyle
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.Tone

@Composable
fun ResultCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Results", modifier = modifier) {
        ResultBand(
            style = ResultBandStyle.Good,
            tones = listOf(Tone.First, Tone.Neutral),
            label = "Đạt bài 3",
            labelIcon = painterResource(R.drawable.ic_check),
        ) {
            ScoreLine(value = "92%", label = "điểm bài", detail = "Cần đạt từ 80%")
        }
        FailedBand()
        ResultBand(
            style = ResultBandStyle.Focus,
            tones = Tone.entries.take(4),
            headline = "Giữ tiến độ của bạn",
        )
        SubmitErrorCard()
    }
}

/** The band with the most content, as in the design `LessonResultScreen_failed_light`. */
@Composable
internal fun FailedBand(modifier: Modifier = Modifier) {
    ResultBand(
        style = ResultBandStyle.Flat,
        modifier = modifier,
        tones = listOf(Tone.First, Tone.Neutral),
        label = "Chưa đạt bài 3",
        labelIcon = painterResource(R.drawable.ic_replay),
        headline = "Cần thêm 11%",
    ) {
        ScoreGauge(score = 69, required = 80)
    }
}

/** As in the design `LessonResultScreen_submit-error_light`. */
@Composable
internal fun SubmitErrorCard(modifier: Modifier = Modifier) {
    InfoCard(
        icon = painterResource(R.drawable.ic_cloud_off),
        title = "Chưa gửi được kết quả",
        modifier = modifier,
        detail = "Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở.",
        style = InfoCardStyle.Error,
    )
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ResultDetailCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.WordRow

@Composable
fun ResultDetailCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Gauge, word rows, info card", modifier = modifier) {
        listOf(0, 79, 80, 100).forEach { score -> ScoreGauge(score = score, required = 80) }
        WordRow(syllables = listOf(ToneSyllable("书", "shū", Tone.First)), title = "sách")
        WordRow(syllables = listOf(ToneSyllable("人", "rén", Tone.Second)), title = "người")
        WordRow(syllables = listOf(ToneSyllable("好", "hǎo", Tone.Third)), title = "tốt")
        WordRow(syllables = listOf(ToneSyllable("是", "shì", Tone.Fourth)), title = "là")
        WordRow(
            syllables = listOf(ToneSyllable("东", "dōng", Tone.First), ToneSyllable("西", "xi", Tone.Neutral)),
            title = "đồ vật",
            detail = "Câu 6, chọn nghĩa",
        )
        WordRow(
            syllables = listOf(
                ToneSyllable("图", "tú", Tone.Second),
                ToneSyllable("书", "shū", Tone.First),
                ToneSyllable("馆", "guǎn", Tone.Third),
            ),
            title = "thư viện",
        )
        WordRow(
            syllables = listOf(
                ToneSyllable("马", "mǎ", Tone.Third),
                ToneSyllable("马", "mǎ", Tone.Third),
                ToneSyllable("虎", "hū", Tone.First),
                ToneSyllable("虎", "hū", Tone.First),
            ),
            title = "qua loa",
        )
        WordRow(syllables = listOf(ToneSyllable("吗", "", null)), title = "chưa có cách đọc")
        SpeakingScoreCard()
    }
}

@Composable
internal fun SpeakingScoreCard(modifier: Modifier = Modifier) {
    InfoCard(
        icon = painterResource(R.drawable.ic_volume_up),
        title = "Điểm nói: 78%",
        modifier = modifier,
        detail = "3 câu nói, không tính vào điểm bài",
    )
}
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/StateCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.BottomNav
import com.vglstudio.tuthanh.core.designsystem.component.BottomNavItem
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** The blocks of [Skeleton] never stop moving: a test of this page stops the clock before it draws. */
@Composable
fun StateCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "States and tabs", modifier = modifier) {
        PathErrorMessage()
        StateMessage(
            icon = painterResource(R.drawable.ic_history),
            title = "Sắp có",
            message = "Phần ôn tập đang được làm.",
            style = StateMessageStyle.Notice,
        )
        Skeleton(modifier = Modifier.width(265.dp).height(Sizes.iconLg))
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Skeleton(modifier = Modifier.size(Sizes.markerWidth, Sizes.marker), radius = Radius.md)
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Skeleton(modifier = Modifier.width(116.dp))
                Skeleton(modifier = Modifier.width(247.dp))
            }
        }
        BottomNav(items = SampleTabs, selectedIndex = 0, onSelect = {}, windowInsets = WindowInsets(0, 0, 0, 0))
    }
}

/** As in the design `PathScreen_error_light`. */
@Composable
internal fun PathErrorMessage(modifier: Modifier = Modifier) {
    StateMessage(
        icon = painterResource(R.drawable.ic_cloud_off),
        title = "Không tải được lộ trình",
        message = "Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn.",
        modifier = modifier,
        action = { PrimaryButton(text = "Thử lại", onClick = {}) },
    )
}

internal val SampleTabs = listOf(
    BottomNavItem("Học", R.drawable.ic_school_fill),
    BottomNavItem("Ôn tập", R.drawable.ic_history),
    BottomNavItem("Luyện", R.drawable.ic_draw),
    BottomNavItem("Tôi", R.drawable.ic_person),
)
```

**Trả lại khi có lỗi.** Chưa màn nào dùng thành phần mới. Revert commit squash trả lại `ProgressBar` và 13 ảnh. Sau khi T-012, T-016 hay T-019 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/designsystem/src/main/res/values-vi/strings_result.xml` | Chữ hiển thị tiếng Việt |
| Tạo | `core/designsystem/src/main/res/values/strings_result.xml` | Chữ hiển thị tiếng Anh |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/BottomNav.kt` | `BottomNav`, `BottomNavItem` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ExactLineHeight.kt` | `exactLineHeight`, công khai |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/HanziInText.kt` | `hanziInText`, công khai |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/InfoCard.kt` | `InfoCard`, `InfoCardStyle` |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ProgressBar.kt` | Tự vẽ nền liền và phần đã làm |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ResultBand.kt` | `ResultBand` (hai hàm), `ResultBandStyle` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ScoreGauge.kt` | `ScoreGauge` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ScoreLine.kt` | `ScoreLine` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/Skeleton.kt` | `Skeleton` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/StateMessage.kt` | `StateMessage`, `StateMessageStyle` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneMarker.kt` | `ToneMarker` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/WordRow.kt` | `WordRow` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ResultCatalog.kt` | Trang kết quả |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ResultDetailCatalog.kt` | Trang thang điểm, dòng từ, thẻ |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/StateCatalog.kt` | Trang trạng thái và thanh tab |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultTestSupport.kt` | `setInFrame`, `frameText`, `assertTextsFit` |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/BottomNavTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ExactLineHeightTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/HanziInTextTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/InfoCardTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ProgressBarTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultBandTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultCatalogLayoutTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultCatalogScreenshotTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultDetailCatalogLayoutTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultDetailCatalogScreenshotTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ScoreGaugeTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SkeletonTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SkeletonWithoutMotionTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/StateCatalogLayoutTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/StateCatalogScreenshotTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/StateMessageTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneMarkerTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/WordRowTest.kt` | Test ở mục 4 |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_result_details_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_result_details_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_results_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_results_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_states_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_states_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_results_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_states_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_brand_dark.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_brand_light.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_buttons_dark.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_buttons_light.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_failed_dark.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_failed_light.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_failed_small.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_progress_dark.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_progress_light.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_progress_small.png` | Ghi lại: thanh tiến độ đổi hình |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_feedback_small.png` | Ảnh của T-009, ghi lại: thanh tiến độ đổi hình |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_top_bars_dark.png` | Ảnh của T-009, ghi lại: thanh tiến độ đổi hình |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_top_bars_light.png` | Ảnh của T-009, ghi lại: thanh tiến độ đổi hình |

**File trùng với T-009.** So mục 3.2 của hai plan: không file code, chữ hay test nào trùng; chỉ trùng ba ảnh ở cuối bảng, `DesignSystem_feedback_small`, `DesignSystem_top_bars_dark`, `DesignSystem_top_bars_light`. Đó là mọi ảnh của T-009 có `LessonTopBar`: trang `TopBarCatalog` và khung nhỏ của `FeedbackCatalogScreenshotTest`. Bốn ảnh còn lại của T-009 không có thanh tiến độ nên phải giữ nguyên. Hai plan cũng không khai báo trùng tên lớp hay hàm nào trong cùng gói.

**Cách ghép.** T-010 chạy sau T-009, nhánh tách từ nhánh chính đã có T-009, nên không có xung đột git. Ba ảnh trên do chính T-010 ghi lại sau khi sửa `ProgressBar`; không lấy ảnh cũ của T-009 và không chép ảnh từ lần chạy thử.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ.
- **Điều kiện chuyển:** `pr-check` đỏ chỉ vì so ảnh, ở ảnh có trong mục 3.2; mọi test khác xanh.
- **Cách làm thay:** lấy ảnh CI vẽ trong artifact `build-and-test-reports` của lần chạy trên commit code: `<module>/build/outputs/roborazzi/<Tên>_actual.png`, với module là `core/designsystem` hay `feature/loading`. Chép về `<module>/src/test/screenshots/<Tên>.png`, bỏ hậu tố `_actual`. Chỉ làm khi đã mở `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

`scripts/existing-tests.py` tìm thấy 4 test có sẵn dùng `ProgressBar`, đều ở `ComponentsTest`; không test nào ở nhóm "Cần xem trước" hay "Nên xem".

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Phần đã làm dài quá tiến độ, nền có khấc ở chỗ nối | Nền liền, phần đã làm dừng đúng ở tiến độ | Không test nào đo; chỉ 10 ảnh cũ ở mục 3.2 và ba ảnh của T-009 | Ghi lại ảnh; test mới là `ProgressBarTest` |
| Cao 8 dp, đổi được; nền `outlineVariant`; báo tiến độ cho trình đọc | Giữ nguyên | `ComponentsTest.progressBar_height_is8dp`, `ComponentsTest.progressBar_height_isConfigurable`, `ComponentsTest.progressBar_track_isOutlineVariant`, `ComponentsTest.progressBar_reportsProgress` | Giữ nguyên câu khẳng định; cả bốn xanh trên code mới |

## 4. Kiểm thử

Thứ tự làm:

1. Chắc rằng T-009 đã có trên nhánh đang làm. Lần chạy thử dùng bản ghép với code của plan T-009 (mục 4.1), nên mọi bước dưới đây vẫn chạy lại trên T-009 đã merge.
2. Viết 19 file test, hai file chữ (mục 3.1) và 13 file khung (cuối mục này). Chưa chạm `ProgressBar.kt`, chưa tạo `HanziInText.kt`. Chạy lệnh test bên dưới, phải thấy 82 test, 61 đỏ, 21 xanh. Commit test gồm các file đó.
3. Viết 15 file code của mục 3.1: 13 file đè lên khung, `HanziInText.kt` mới, `ProgressBar.kt` thay cả file. Chạy lại: 82 test xanh. Commit code trước khi làm đột biến.
4. Ghi ảnh của hai module, mở xem cả 21 ảnh của mục 3.2, rồi chạy `scripts/check.sh`. Commit ảnh.

```bash
./gradlew :core:designsystem:testDebugUnitTest --continue --tests '*ProgressBarTest' --tests '*ExactLineHeight*' --tests '*HanziInText*' --tests '*ScoreGauge*' --tests '*ToneMarker*' --tests '*ResultBand*' --tests '*WordRow*' --tests '*InfoCard*' --tests '*StateMessage*' --tests '*Skeleton*' --tests '*BottomNav*' --tests '*ResultCatalog*' --tests '*ResultDetail*' --tests '*StateCatalog*' --tests '*ComponentsTest'
./gradlew :core:designsystem:ktlintCheck
```

Hai lệnh chạy riêng: `--tests` đi cùng `ktlintCheck` thì Gradle báo "Unknown command-line option".

**82 test gồm 72 test mới và 10 test có sẵn của `ComponentsTest`.** 21 test xanh ở khung là bình thường:

- 10 test của `ComponentsTest`, không đổi;
- 8 screenshot test, vì `testDebugUnitTest` không so ảnh;
- 3 test của `ProgressBarTest` giữ hành vi đã đúng từ trước: `hundred_showsNoTrack`, `zero_showsOnlyTheTrack`, `focusArea_isHigherThanTheBar`. Đột biến p2 chứng minh cả ba có thể đỏ.

61 test kia đỏ vì không tìm thấy node, "there is text", danh sách đọc rỗng, hay chiều cao `[172, 122, 50]` thay vì `[156, 120, 48]`; ba test còn lại về cách vẽ của `ProgressBarTest` đỏ vì bản cũ vẽ sai, `partOfNothing_isZero` đỏ vì bản cũ ném lỗi với NaN. Lỗi biên dịch không tính là đỏ đúng lý do.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| DOD-1, vừa khung | Compose UI test | `ResultCatalogLayoutTest.resultCatalog_fitsFrame`, `ResultDetailCatalogLayoutTest.resultDetailCatalog_fitsFrame`, `StateCatalogLayoutTest.stateCatalog_fitsFrame` |
| DOD-1, ảnh | Screenshot test | `ResultCatalogScreenshotTest.light`, `ResultCatalogScreenshotTest.dark`; `ResultDetailCatalogScreenshotTest.light`, `ResultDetailCatalogScreenshotTest.dark`; `StateCatalogScreenshotTest.light`, `StateCatalogScreenshotTest.dark`. Ảnh có `Skeleton` chụp với đồng hồ dừng ở 800 ms |
| Màn hình thấp, chữ 200% | Screenshot test khung `w360dp-h640dp-xxhdpi` | `ResultCatalogScreenshotTest.small`, ảnh `DesignSystem_results_small.png`; `StateCatalogScreenshotTest.small`, ảnh `DesignSystem_states_small.png` |
| DOD-2 | Compose UI test | `ScoreGaugeTest.zero_hasAnEmptyBar`, `ScoreGaugeTest.justBelow_stopsBeforeTheLine`, `ScoreGaugeTest.exactlyEnough_reachesTheLine`, `ScoreGaugeTest.hundred_fillsTheBar_andKeepsTheLine`; ngưỡng 100: `ScoreGaugeTest.neededHundred_keepsTheLineInside` |
| DOD-3, chữ 200% ở 360 x 640 | Compose UI test | `ResultBandTest.fontScale2_textsFit`, `WordRowTest.fontScale2_largestHanzi_textsFit`, `InfoCardTest.fontScale2_textsFit`, `StateMessageTest.fontScale2_textsFit`, `BottomNavTest.fontScale2_labelsFit_atOneSize` |
| DOD-3, hai nhãn thang điểm | Compose UI test | `ScoreGaugeTest.fontScale2_labelsTouchNeitherEachOtherNorTheLine`, `ScoreGaugeTest.fontScale2_english_labelsTouchNeitherEachOtherNorTheLine`. Các thang xếp cách nhau 8 dp: xếp sát thì khung chữ, không phải nét chữ, chạm vạch của thang trên |
| DOD-3, ép chiều cao dòng không cắt dấu | Compose UI test | `ExactLineHeightTest.marksAndTails_areNotCut`, `ExactLineHeightTest.fontScale2_marksAndTails_areNotCut` so điểm ảnh từng hàng của "ẤẶỄ gyỵ" có và không có modifier; `ExactLineHeightTest.lines_haveTheHeightOfTheDesign` |
| DOD-4, điểm | Compose UI test | `ScoreGaugeTest.isReadOnce_inWords` ("Được 69%, cần 80%"); `ResultBandTest.isReadInOrder_withOneHeading` |
| DOD-4, từng từ | Compose UI test | `WordRowTest.row_isReadAsOne`; thẻ: `InfoCardTest.card_isWhereTheDesignHasIt_andIsReadAsOne` |
| DOD-4, tab đang chọn | Compose UI test | `BottomNavTest.selectedTab_isToldByTheScreenReader_andByAPill` |
| DOD-4, khung chờ im lặng | Compose UI test | `SkeletonTest.isNotRead` |
| PB, không dài quá, không khấc | Compose UI test | `ProgressBarTest.filledPart_endsAtTheProgress_onAWholeTrack`, `ProgressBarTest.track_hasNoNotchNextToTheFilledPart`, `ProgressBarTest.rightToLeft_startsAtTheRight`, `ProgressBarTest.zero_showsOnlyTheTrack`, `ProgressBarTest.hundred_showsNoTrack` |
| PB, NaN coi là 0 | Compose UI test | `ProgressBarTest.partOfNothing_isZero`, kiểm cả phần vẽ và ngữ nghĩa |
| PB, giữ ngữ nghĩa và cỡ | Compose UI test | Test có sẵn `ComponentsTest.progressBar_reportsProgress`, `ComponentsTest.progressBar_height_is8dp`, `ComponentsTest.progressBar_height_isConfigurable`, `ComponentsTest.progressBar_track_isOutlineVariant`; mới `ProgressBarTest.focusArea_isHigherThanTheBar` |
| KB-43, kết quả luôn có chữ | Compose UI test | `ResultBandTest.headlineAlone_saysTheResult_inEveryStyle`, `ResultBandTest.heading_isTheLabel_orTheHeadlineWithoutOne`; thiếu cả hai thì không biên dịch được |
| KB-43, chữ Hán đọc bằng giọng tiếng Trung | Compose UI test | `HanziInTextTest.chineseInASentence_hasItsFontAndLanguage_inEveryComponent`, `HanziInTextTest.textWithoutChinese_isLeftAlone` |
| Cỡ, màu dải kết quả | Compose UI test | `ResultBandTest.passed_isWhereTheDesignHasIt` (đo tâm con số, 178, không đo mép trên, vì khung chữ cao hơn dòng thiết kế đều hai phía), `ResultBandTest.failed_isWhereTheDesignHasIt`, `ResultBandTest.withoutTones_leavesNoGap`, `ResultBandTest.colors_followTheStyleAndTheFirstTone`, `ResultBandTest.fourTones_keepTheirShape` |
| Cỡ, vị trí phần khác | Compose UI test | `ScoreGaugeTest.gauge_isWhereTheDesignHasIt`, `WordRowTest.row_isWhereTheDesignHasIt`, `InfoCardTest.withoutDetail_leavesNoGap`, `InfoCardTest.errorCard_isWhereTheDesignHasIt`, `StateMessageTest.error_isWhereTheDesignHasIt`, `StateMessageTest.withoutAction_leavesNoGap`, `StateMessageTest.errorAndNotice_haveTheirOwnColor` |
| Màu hai kiểu thẻ: nền, biểu tượng, tiêu đề, chữ phụ | Compose UI test | `InfoCardTest.plainAndError_haveTheirOwnColors` |
| Đường thanh trong ô | Compose UI test | `ToneMarkerTest.oneTone_isDrawnInTheMiddle`, `ToneMarkerTest.twoTones_areSideBySide_onTheColorOfTheFirst`, `ToneMarkerTest.threeTones_areInOneRow`, `ToneMarkerTest.fourTones_areTwoByTwo`, `ToneMarkerTest.withoutTones_isAPlainTile` |
| Cách đọc chưa biết | Compose UI test | `WordRowTest.unknownReading_showsNoToneAtAll` |
| Thông báo: tiêu đề, nút | Compose UI test | `StateMessageTest.title_isTheHeading_andTheActionTakesTaps` |
| Khung chờ | Compose UI test | `SkeletonTest.size_isThatOfTheCaller_and16HighByDefault`, `SkeletonTest.blockOfTheDefaultHeight_isDrawnToItsEdges`, `SkeletonTest.pulsesForever_withinItsOwnColor`, `SkeletonWithoutMotionTest.staysInItsFullColor` |
| Thanh tab | Compose UI test | `BottomNavTest.bar_hasTheSizeOfTheDesign_aboveTheNavigationBar`, `BottomNavTest.pill_isWhereTheDesignHasIt`, `BottomNavTest.onlyTheSelectedTab_usesItsSelectedIcon`, `BottomNavTest.tap_tellsWhichTab`, `BottomNavTest.fontScale1_keepsTheSizeOfTheDesign` |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở 21 ảnh của mục 3.2: chữ không bị cắt hay đè, kết quả phân biệt được không cần màu. 13 ảnh ghi lại chỉ được khác ảnh trước đó ở dải của thanh tiến độ |

Các ảnh `LessonResultScreen_*` và `PathScreen_*` trong `design/screens/` là của ticket khác (T-016, T-019): task này không vẽ màn nào, nên không có screenshot test cùng tên và không chạy bước so ảnh với thiết kế. TalkBack trên máy thật chưa kiểm được vì chưa màn nào dùng; T-016, T-019, T-020 kiểm.

Ghi ảnh của hai module:

```bash
./gradlew :core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun
./gradlew :feature:loading:recordRoborazziDebug :feature:loading:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
```

Danh sách phải đúng 8 ảnh mới và 13 ảnh ghi lại của mục 3.2. Trả mọi ảnh khác bằng `git checkout -- <ảnh>`. Với mỗi ảnh ghi lại, so với bản ở `HEAD`: điểm khác nằm ngoài dải của thanh tiến độ thì theo mục 7.

**Ngoại lệ viết test trước:** tám screenshot test nói trên. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung rỗng: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Cả 43 đột biến có test đỏ, không cái nào đỏ vì lỗi biên dịch. Mọi dòng của `InfoCard.kt`, `BottomNav.kt`, `ProgressBar.kt`, `ExactLineHeight.kt`, `HanziInText.kt` chạy trên code cuối ở bản ghép với T-009; các dòng khác chạy ở nền `ed2721a`, và file của chúng từ đó không đổi. Phiên làm task chạy lại ít nhất các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi một dòng của bảng bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Dấu `<br>` là xuống dòng; nhiều chỗ đổi của một đột biến cách nhau bằng dấu chấm phẩy. Cột cuối là số test đỏ và tối đa hai ví dụ.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| g1 | `ScoreGauge.kt` | `{ shownScore / 100f }` | `{ (shownScore + 1) / 100f }` | 2: `ScoreGaugeTest.justBelow_stopsBeforeTheLine`, `ScoreGaugeTest.zero_hasAnEmptyBar` |
| g2 | `ScoreGauge.kt` | `threshold - lineWidth / 2` | `threshold` | 4: `ScoreGaugeTest.gauge_isWhereTheDesignHasIt`, `ScoreGaugeTest.exactlyEnough_reachesTheLine`, ... |
| g3, chạy lại | `ScoreGauge.kt` | `val sharesRow = yoursPlaceable.width + gap <= minOf(neededX, lineX)` | `val sharesRow = true` | 3: `ResultBandTest.fontScale2_textsFit`, `ScoreGaugeTest.fontScale2_labelsTouchNeitherEachOtherNorTheLine`, ... |
| g4 | `ScoreGauge.kt` | `val isBefore = roomBefore >= roomAfter \|\| needed.naturalWidth() <= roomBefore` | `val isBefore = true` | 2: `ScoreGaugeTest.fontScale2_labelsTouchNeitherEachOtherNorTheLine`, `ScoreGaugeTest.fontScale2_english_labelsTouchNeitherEachOtherNorTheLine` |
| g5, chạy lại | `ScoreGauge.kt` | `.clearAndSetSemantics { contentDescription = description }`; `import androidx.compose.ui.semantics.clearAndSetSemantics` | `.semantics { contentDescription = description }`; `import androidx.compose.ui.semantics.semantics` | 1: `ScoreGaugeTest.isReadOnce_inWords` |
| g6 | `ScoreGauge.kt` | `.coerceIn(0, width - lineWidth)` | bỏ | 1: `ScoreGaugeTest.neededHundred_keepsTheLineInside` |
| t1 | `ToneMarker.kt` | `Offset(8f, 23f), Offset(32f, 6f)` và `Offset(8f, 6f), Offset(32f, 23f)` | đổi chỗ cho nhau | 1: `ToneMarkerTest.oneTone_isDrawnInTheMiddle` |
| t2, chạy lại | `ToneMarker.kt` | `LINE_WIDTH = 7f` | `LINE_WIDTH = 6f` | 1: `ToneMarkerTest.twoTones_areSideBySide_onTheColorOfTheFirst` |
| t3 | `ToneMarker.kt` | `SINGLE_LINE_WIDTH = 6f` | `SINGLE_LINE_WIDTH = 7f` | 1: `ToneMarkerTest.oneTone_isDrawnInTheMiddle` |
| t4 | `ToneMarker.kt` | `if (tones.size == 4) 2 else minOf(tones.size, 3)` | `minOf(tones.size, 3)` | 1: `ToneMarkerTest.fourTones_areTwoByTwo` |
| t5 | `ToneMarker.kt` | `tones.firstOrNull()?.containerColor()` | `tones.lastOrNull()?.containerColor()` | 2: `ToneMarkerTest.threeTones_areInOneRow`, `ToneMarkerTest.twoTones_areSideBySide_onTheColorOfTheFirst` |
| b1 | `ResultBand.kt` | `(tones.firstOrNull() ?: Tone.First).containerColor()` | `Tone.First.containerColor()` | 1: `ResultBandTest.colors_followTheStyleAndTheFirstTone` |
| b2, chạy lại | `ResultBand.kt` | `Sizes.record * (maxWidth / contourWidth(Sizes.record)).coerceAtMost(1f)` | `Sizes.record` | 1: `ResultBandTest.fourTones_keepTheirShape` |
| b3 | `ResultBand.kt` | `modifier = Modifier.semantics { heading() },` | `modifier = Modifier,` | 2: `ResultBandTest.heading_isTheLabel_orTheHeadlineWithoutOne`, `ResultBandTest.isReadInOrder_withOneHeading` |
| b4 | `ResultBand.kt` | `if (label == null) Modifier.semantics` | `if (true) Modifier.semantics` | 1: `ResultBandTest.heading_isTheLabel_orTheHeadlineWithoutOne` |
| b5, chạy lại | `ResultBand.kt` | `if (label == null) Modifier.semantics` | `if (false) Modifier.semantics` | 2: `ResultBandTest.heading_isTheLabel_orTheHeadlineWithoutOne`, `ResultBandTest.headlineAlone_saysTheResult_inEveryStyle` |
| l1, chạy lại | `ScoreLine.kt` | `FlowRow(`; `verticalArrangement = Arrangement.spacedBy(Spacing.sm),`; `itemVerticalAlignment`; `layout.FlowRow` | `Row(`; bỏ; `verticalAlignment`; `layout.Row` | 1: `ResultBandTest.fontScale2_textsFit` |
| l2 | `ScoreLine.kt` | `modifier.semantics(mergeDescendants = true) {}` | `modifier` | 1: `ResultBandTest.isReadInOrder_withOneHeading` |
| e1, chạy lại | `ExactLineHeight.kt` | `layout(placeable.width, height) { placeable.place(0, (height - placeable.height) / 2) }` | `layout(placeable.width, placeable.height) { placeable.place(0, 0) }` | 8: `BottomNavTest.pill_isWhereTheDesignHasIt`, `ExactLineHeightTest.marksAndTails_areNotCut`, ... |
| e2, chạy lại | `ExactLineHeight.kt` | `style.fontSize.toPx() * (style.lineHeight.value / style.fontSize.value)` | `style.lineHeight.toPx()` | 3: `ResultBandTest.fontScale2_textsFit`, `ScoreGaugeTest.fontScale2_labelsTouchNeitherEachOtherNorTheLine`, ... |
| e3 | `ExactLineHeight.kt` | `val placeable = measurable.measure(constraints)` | `val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = style.lineHeight.toPx().roundToInt()))` | 10: `BottomNavTest.fontScale2_labelsFit_atOneSize`, `ExactLineHeightTest.marksAndTails_areNotCut`, ... |
| w1, chạy lại | `WordRow.kt` | `.takeIf { it.size == syllables.size }.orEmpty()` | bỏ | 1: `WordRowTest.unknownReading_showsNoToneAtAll` |
| w2 | `WordRow.kt` | `.semantics(mergeDescendants = true) {}` | bỏ | 1: `WordRowTest.row_isReadAsOne` |
| h1, chạy lại | `HanziInText.kt` | `SpanStyle(fontFamily = HanziFamily, localeList = HanziLocale)` | `SpanStyle(fontFamily = HanziFamily)` | 1: `HanziInTextTest.chineseInASentence_hasItsFontAndLanguage_inEveryComponent` |
| h2 | `HanziInText.kt` | `spanStyles = parts.toList()` | `spanStyles = parts.take(1).toList()` | 1: `HanziInTextTest.chineseInASentence_hasItsFontAndLanguage_inEveryComponent` |
| h3 | `WordRow.kt` | `hanziInText(title)` | `title` | 1: `HanziInTextTest.chineseInASentence_hasItsFontAndLanguage_inEveryComponent` |
| i1, chạy lại | `InfoCard.kt` | `.semantics(mergeDescendants = true) {}` | bỏ | 1: `InfoCardTest.card_isWhereTheDesignHasIt_andIsReadAsOne` |
| i2, chạy lại | `InfoCard.kt` | `color = if (isError) scheme.onErrorContainer else scheme.onSurfaceVariant` | `color = scheme.onSurfaceVariant` | 1: `InfoCardTest.plainAndError_haveTheirOwnColors` |
| i3 | `InfoCard.kt` | `color = if (isError) scheme.errorContainer else scheme.surface` | `color = scheme.surface` | 1: `InfoCardTest.plainAndError_haveTheirOwnColors` |
| m1, chạy lại | `StateMessage.kt` | `if (isError) scheme.errorContainer` | `if (!isError) scheme.errorContainer` | 1: `StateMessageTest.errorAndNotice_haveTheirOwnColor` |
| m2 | `StateMessage.kt` | `Box(modifier = Modifier.padding(top = Spacing.md))` | `Box(modifier = Modifier)` | 1: `StateMessageTest.error_isWhereTheDesignHasIt` |
| m3 | `StateMessage.kt` | `modifier = Modifier.semantics { heading() },` | `modifier = Modifier,` | 1: `StateMessageTest.title_isTheHeading_andTheActionTakesTaps` |
| k1, chạy lại | `Skeleton.kt` | `this.alpha = alpha.value` | `this.alpha = 1f` | 1: `SkeletonTest.pulsesForever_withinItsOwnColor` |
| k2 | `Skeleton.kt` | `.defaultMinSize(minHeight = Spacing.md)` | bỏ | 1: `SkeletonTest.size_isThatOfTheCaller_and16HighByDefault` |
| n1, chạy lại | `BottomNav.kt` | `.selectable(selected = selected,` | `.selectable(selected = false,` | 1: `BottomNavTest.selectedTab_isToldByTheScreenReader_andByAPill` |
| n2 | `BottomNav.kt` | `.background(if (selected) scheme.primary else Color.Transparent,` | `.background(Color.Transparent,` | 2: `BottomNavTest.selectedTab_isToldByTheScreenReader_andByAPill`, `BottomNavTest.pill_isWhereTheDesignHasIt` |
| n3 | `BottomNav.kt` | `if (selected) item.selectedIcon else item.icon` | `if (selected) item.icon else item.selectedIcon` | 1: `BottomNavTest.onlyTheSelectedTab_usesItsSelectedIcon` |
| n4, chạy lại | `BottomNav.kt` | `if (factor >= 1f) style` | `if (true) style` | 1: `BottomNavTest.fontScale2_labelsFit_atOneSize` |
| n5 | `BottomNav.kt` | `Modifier.windowInsetsPadding(windowInsets)` | `Modifier` | 1: `BottomNavTest.bar_hasTheSizeOfTheDesign_aboveTheNavigationBar` |
| n6, chạy lại | `BottomNav.kt` | `modifier = Modifier.exactLineHeight(labelStyle),` | bỏ | 1: `BottomNavTest.pill_isWhereTheDesignHasIt` |
| p1, chạy lại | `ProgressBar.kt` | `if (layoutDirection == LayoutDirection.Ltr) 0f else size.width - filled` | `0f` | 1: `ProgressBarTest.rightToLeft_startsAtTheRight` |
| p2, chạy lại | `ProgressBar.kt` | `.padding(vertical = FocusPadding)` | bỏ | 14: `ComponentsTest.progressBar_height_isConfigurable`, `ComponentsTest.progressBar_track_isOutlineVariant`, ... |
| p3, chạy lại | `ProgressBar.kt` | `if (it.isNaN()) 0f else it.coerceIn(0f, 1f)` | `it.coerceIn(0f, 1f)` | 1: `ProgressBarTest.partOfNothing_isZero` |

k2 chỉ bị test đo cỡ bắt, không bị test vẽ, vì điểm đo rơi vào khối bên dưới.

**Test.** Ngoài `ResultTestSupport.kt`, test dùng hàm có sẵn của `CatalogTestSupport.kt` (T-007) và `ToneTestSupport.kt` (T-008), không sửa hai file đó. Tên hàm ở `ResultTestSupport.kt` cố ý khác `QuestionTestSupport.kt` của T-009.

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultTestSupport.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/**
 * Sets [content] on the ground of a screen, in a column that scrolls, so a part that is higher than the frame keeps
 * its height. xxhdpi has 3 pixels for each dp.
 */
internal fun ComposeContentTestRule.setInFrame(fontScale: Float = 1f, content: @Composable () -> Unit) =
    setContent { InFrame(fontScale, content) }

@Composable
internal fun InFrame(fontScale: Float, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = false) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) { content() }
            }
        }
    }
}

/** One text in the frame, also one that its component hides from screen readers. */
internal fun ComposeContentTestRule.frameText(text: String): SemanticsNodeInteraction =
    onNodeWithText(text, useUnmergedTree = true)

/** Every text that is drawn in the frame. */
internal fun ComposeContentTestRule.frameTexts(): List<SemanticsNode> = onAllNodes(
    SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
    useUnmergedTree = true,
).fetchSemanticsNodes()

/** Every drawn text is whole, inside the width of the frame, and no two texts overlap. */
internal fun ComposeContentTestRule.assertTextsFit() {
    val texts = frameTexts()
    val frameWidth = onRoot().fetchSemanticsNode().size.width
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val name = node.string
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        // On more lines the longest word has to fit: a narrower text breaks inside a word.
        val needed = layout.multiParagraph.intrinsics.run {
            if (layout.lineCount == 1) maxIntrinsicWidth else minIntrinsicWidth
        }
        assertTrue("$name needs $needed px, has ${node.size.width}", needed <= node.size.width)
        assertTrue("$name leaves the frame", node.rect.left >= 0f && node.rect.right <= frameWidth)
    }
    texts.forEachIndexed { index, node ->
        texts.drop(index + 1).forEach { other ->
            assertFalse("${node.string} and ${other.string} overlap", node.rect.overlaps(other.rect))
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/BottomNavTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.SampleTabs
import com.vglstudio.tuthanh.core.designsystem.component.BottomNav
import com.vglstudio.tuthanh.core.designsystem.component.BottomNavItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `components.md`, part BottomNav, in the frame 411 wide. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class BottomNavTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val taps = mutableListOf<Int>()

    @Test
    fun bar_hasTheSizeOfTheDesign_aboveTheNavigationBar() {
        setNav(windowInsets = WindowInsets(bottom = 24.dp))

        nav().assertSize(width = 411f, height = 88f)
        composeRule.onAllNodes(isSelectable()).fetchSemanticsNodes().forEach { tab ->
            assertEquals("tab width", 411f / 4, tab.size.width / 3f, 0.5f)
            assertEquals("tab height", 63f, tab.size.height / 3f, 0.5f)
        }
        val window = composeRule.drawWindow()
        assertEquals("line", "#D0D5E4", hexOf(nav().pixelAt(window, 200.dp, 0.5.dp)))
        assertEquals("ground under the system bar", "#FFFFFF", hexOf(nav().pixelAt(window, 200.dp, 80.dp)))
    }

    @Test
    fun selectedTab_isToldByTheScreenReader_andByAPill() {
        setNav(selectedIndex = 1)

        composeRule.onAllNodes(isSelectable()).assertCountEquals(4)
        composeRule.onNodeWithText("Ôn tập").assertIsSelected().assert(isTab())
        listOf("Học", "Luyện", "Tôi").forEach { composeRule.onNodeWithText(it).assertIsNotSelected().assert(isTab()) }
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertExists()
        // The pill is 60 wide in the middle of its tab, and the other tabs have none.
        val window = composeRule.drawWindow()
        listOf("#FFFFFF", "#2338DB", "#FFFFFF", "#FFFFFF").forEachIndexed { index, color ->
            val middle = 411f / 4 * (index + 0.5f)
            assertEquals("tab $index", color, hexOf(nav().pixelAt(window, (middle - 24).dp, 24.dp)))
        }
    }

    @Test
    fun pill_isWhereTheDesignHasIt() {
        setNav()

        // Down the pill, 13 left of its middle: between its round corner, until 14, and its icon, from 12.
        val window = composeRule.drawWindow()
        val x = (411f / 8 - 13).dp
        val rows = (0 until 64 * 3).filter { hexOf(nav().pixelAt(window, x, (it / 3f + 0.1f).dp)) == "#2338DB" }
        assertEquals("height", 32f, rows.size / 3f, 0.01f)
        assertEquals("top", 8f, rows.first() / 3f, 0.5f)
    }

    @Test
    fun tap_tellsWhichTab() {
        setNav()

        composeRule.onNodeWithText("Tôi").performClick()
        composeRule.onNodeWithText("Học").performClick()
        assertEquals(listOf(3, 0), taps)
    }

    @Test
    fun onlyTheSelectedTab_usesItsSelectedIcon() {
        val item = BottomNavItem("A", icon = R.drawable.ic_close, selectedIcon = R.drawable.ic_stop_fill)
        setNav(items = listOf(item, item.copy(label = "B")))

        // Beside the middle of the icon ic_stop_fill is filled and ic_close is empty. With the other icon these would
        // be the color of the pill and that of a plain icon.
        val window = composeRule.drawWindow()
        assertEquals("selected", "#FFFFFF", hexOf(nav().pixelAt(window, (411f / 4 + 5).dp, 23.dp)))
        assertEquals("other", "#FFFFFF", hexOf(nav().pixelAt(window, (411f * 3 / 4 + 5).dp, 23.dp)))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_labelsFit_atOneSize() {
        setNav(fontScale = 2f, items = SampleTabs.dropLast(1) + SampleTabs.last().copy(label = "Practice"))

        composeRule.assertTextsFit()
        val labels = composeRule.frameTexts().map { composeRule.frameText(it.string).textLayout() }
        labels.forEach { assertEquals("one line", 1, it.lineCount) }
        // 13 is the size of the design, which the font scale of 2 would make 26.
        val size = labels.map { it.layoutInput.style.fontSize.value * 2 }.distinct().single()
        assertTrue("$size is larger than without the font scale", size > 13f)
    }

    @Test
    fun fontScale1_keepsTheSizeOfTheDesign() {
        setNav()

        assertEquals(13f, composeRule.frameText("Ôn tập").textLayout().layoutInput.style.fontSize.value, 0.01f)
    }

    private fun setNav(
        selectedIndex: Int = 0,
        items: List<BottomNavItem> = SampleTabs,
        fontScale: Float = 1f,
        windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    ) = composeRule.setInFrame(fontScale) {
        BottomNav(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = { taps += it },
            modifier = Modifier.testTag(NAV),
            windowInsets = windowInsets,
        )
    }

    private fun nav() = composeRule.onNodeWithTag(NAV)

    private fun isTab() = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private companion object {
        const val NAV = "nav"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ExactLineHeightTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.exactLineHeight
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
class ExactLineHeightTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var styles = emptyList<TextStyle>()
    private var style by mutableStateOf(TextStyle.Default)
    private var exact by mutableStateOf(false)
    private var height = 0

    @Test
    fun lines_haveTheHeightOfTheDesign() {
        setText()

        // In px, 3 for each dp: 52, 40 and 16.
        assertEquals(listOf(156, 120, 48), styles.map { heightOf(it) })
    }

    @Test
    fun marksAndTails_areNotCut() = assertNothingIsCut(fontScale = 1f)

    @Test
    fun fontScale2_marksAndTails_areNotCut() = assertNothingIsCut(fontScale = 2f)

    /** The text has the same pixels, row by row, as without the modifier. */
    private fun assertNothingIsCut(fontScale: Float) {
        setText(fontScale)

        styles.forEach { shown ->
            exact = false
            style = shown
            val natural = inkRows(composeRule.drawWindow())
            val naturalHeight = height
            exact = true
            val inked = inkRows(composeRule.drawWindow())
            assertTrue("${shown.fontSize} is lower than without the modifier", height < naturalHeight)
            assertTrue("there is text", natural.size > 10)
            assertEquals("${shown.fontSize}", natural, inked)
        }
    }

    private fun heightOf(shown: TextStyle): Int {
        style = shown
        exact = true
        composeRule.waitForIdle()
        return height
    }

    /** The number of pixels that are not the ground, in each row from the first to the last one that has any. */
    private fun inkRows(window: Bitmap): List<Int> {
        val ground = window.getPixel(1, 1)
        val row = IntArray(window.width)
        return List(window.height) { y ->
            window.getPixels(row, 0, window.width, 0, y, window.width, 1)
            row.count { it != ground }
        }.dropWhile { it == 0 }.dropLastWhile { it == 0 }
    }

    private fun setText(fontScale: Float = 1f) {
        composeRule.setInFrame(fontScale) {
            val typography = MaterialTheme.typography
            styles = listOf(typography.displayMedium, typography.headlineLarge, typography.labelMedium)
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    // Marks above marks, a mark below, and tails.
                    text = "\u1EA4\u1EB6\u1EC4 gy\u1EF5",
                    modifier = Modifier
                        .onSizeChanged { height = it.height }
                        .then(if (exact) Modifier.exactLineHeight(style) else Modifier),
                    style = style,
                )
            }
        }
        composeRule.waitForIdle()
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/HanziInTextTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.AnnotatedString
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.theme.HanziFamily
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Chinese inside a Vietnamese sentence, in every component of a result that takes one. */

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class HanziInTextTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun chineseInASentence_hasItsFontAndLanguage_inEveryComponent() {
        composeRule.setInFrame {
            ResultBand(style = ResultBandStyle.Flat, label = sentence("label"), headline = sentence("headline")) {
                ScoreLine(value = "5", label = sentence("score label"), detail = sentence("score detail"))
            }
            WordRow(syllables = Dongxi, title = sentence("row title"), detail = sentence("row detail"))
            val icon = painterResource(R.drawable.ic_history)
            InfoCard(icon = icon, title = sentence("card title"), detail = sentence("card detail"))
            StateMessage(icon = icon, title = sentence("state title"), message = sentence("state message"))
        }

        val drawn = composeRule.frameTexts().map { composeRule.frameText(it.string).textLayout().layoutInput.text }
        listOf("spoken" to composeRule.spokenTexts().flatten(), "drawn" to drawn).forEach { (name, texts) ->
            val sentences = texts.filter { it.text.startsWith("Ôn ") }
            assertEquals("$name sentences", 10, sentences.size)
            sentences.forEach { assertEquals("$name: ${it.text}", listOf("老师", "东西"), it.chineseParts()) }
        }
    }

    @Test
    fun textWithoutChinese_isLeftAlone() {
        composeRule.setInFrame { WordRow(syllables = Dongxi, title = "đồ vật, 92%") }

        assertEquals(0, composeRule.spokenTexts().flatten().single { it.text.startsWith("đồ") }.spanStyles.size)
    }

    private fun sentence(where: String) = "Ôn 老师 và 东西, $where"

    /** The parts with the font and the language of Chinese. */
    private fun AnnotatedString.chineseParts(): List<String> = spanStyles
        .filter { it.item.localeList == HanziLocale && it.item.fontFamily == HanziFamily }
        .map { text.substring(it.start, it.end) }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/InfoCardTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.SpeakingScoreCard
import com.vglstudio.tuthanh.core.designsystem.catalog.SubmitErrorCard
import com.vglstudio.tuthanh.core.designsystem.component.InfoCard
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class InfoCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun card_isWhereTheDesignHasIt_andIsReadAsOne() {
        composeRule.setInFrame { SpeakingScoreCard(modifier = Modifier.testTag(CARD)) }

        composeRule.onNodeWithTag(CARD).assertSize(height = 76f)
        val title = composeRule.frameText("Điểm nói: 78%").getUnclippedBoundsInRoot()
        assertEquals("title left", 60f, title.left.value, 0.5f)
        assertEquals("title top", 16f, title.top.value, 0.5f)
        composeRule
            .onNode(hasText("Điểm nói: 78%"))
            .assert(hasText(PLAIN_DETAIL))
    }

    @Test
    fun errorCard_isWhereTheDesignHasIt() {
        composeRule.setInFrame {
            SubmitErrorCard(modifier = Modifier.padding(horizontal = Spacing.md).testTag(CARD))
        }

        // The detail needs two lines in the width of the design.
        composeRule.onNodeWithTag(CARD).assertSize(width = 379f, height = 96f)
        assertEquals("detail top", 40f, composeRule.frameText(ERROR_DETAIL).getUnclippedBoundsInRoot().top.value, 0.5f)
    }

    @Test
    fun plainAndError_haveTheirOwnColors() {
        composeRule.setInFrame {
            SpeakingScoreCard(modifier = Modifier.testTag(CARD))
            SubmitErrorCard(modifier = Modifier.testTag(ERROR_CARD))
        }

        assertColors(CARD, "#FFFFFF", icon = 0xFF12152B, "Điểm nói: 78%" to 0xFF12152B, PLAIN_DETAIL to 0xFF505672)
        assertColors(
            ERROR_CARD,
            "#FFE6DE",
            icon = 0xFF7F1B04,
            "Chưa gửi được kết quả" to 0xFF7F1B04,
            ERROR_DETAIL to 0xFF7F1B04,
        )
    }

    @Test
    fun withoutDetail_leavesNoGap() {
        composeRule.setInFrame {
            InfoCard(
                icon = painterResource(R.drawable.ic_history),
                title = "7 từ đến hạn",
                modifier = Modifier.testTag(CARD),
            )
        }

        // The icon is 32 high, higher than the one line of text.
        composeRule.onNodeWithTag(CARD).assertSize(height = 64f)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_textsFit() {
        composeRule.setInFrame(fontScale = 2f) {
            SpeakingScoreCard()
            SubmitErrorCard()
        }

        composeRule.assertTextsFit()
    }

    /** Each part shows its own color and none of the other text colors. */
    private fun assertColors(tag: String, ground: String, icon: Long, vararg texts: Pair<String, Long>) {
        val window = composeRule.drawWindow()
        val card = composeRule.onNodeWithTag(tag)
        assertEquals("ground of $tag", ground, hexOf(card.pixelAt(window, 200.dp, 8.dp)))
        // The icon is 32 wide, after the padding of 16.
        val iconArea = card.rect.run { Rect(left + 48f, top, left + 144f, bottom) }
        val parts = texts.map { (text, color) -> Triple(text, composeRule.frameText(text).rect, color) }
        (parts + Triple("icon of $tag", iconArea, icon)).forEach { (name, area, color) ->
            val shown = TextColors.filter { window.shows(Color(it), area) }
            assertEquals(name, listOf(color), shown)
        }
    }

    private companion object {
        const val CARD = "card"
        const val ERROR_CARD = "error card"
        const val PLAIN_DETAIL = "3 câu nói, không tính vào điểm bài"
        const val ERROR_DETAIL = "Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở."

        /** onBackground, onSurfaceVariant, onErrorContainer. */
        val TextColors = listOf(0xFF12152B, 0xFF505672, 0xFF7F1B04)
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ProgressBarTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ProgressBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun filledPart_endsAtTheProgress_onAWholeTrack() {
        setBar(0.5f)

        // The bar is 200 wide and 12 high, so the filled part ends at 100.
        assertPixels(50f to FILLED, 99f to FILLED, 101f to TRACK, 103f to TRACK, 150f to TRACK)
        // The round end of the filled part lies on the track.
        assertPixels(99f to TRACK, 101f to TRACK, y = 0.5f)
    }

    @Test
    fun track_hasNoNotchNextToTheFilledPart() {
        setBar(0.5f)

        // Along the top edge, away from the ends of the bar. The ground, #F3F5FA, is lighter than both parts.
        val window = composeRule.drawWindow()
        val bar = composeRule.onNodeWithTag(BAR)
        val lightest = (20..180).maxOf { bar.pixelAt(window, it.dp, 0.5.dp) shr 16 and 0xFF }
        assertEquals("most red of any pixel", 0xD0, lightest)
    }

    @Test
    fun zero_showsOnlyTheTrack() {
        setBar(0f)

        assertFalse(composeRule.drawWindow().shows(Color(0xFF2338DB), composeRule.onNodeWithTag(BAR).rect))
        assertPixels(4f to TRACK, 196f to TRACK)
    }

    @Test
    fun partOfNothing_isZero() {
        setBar(0f / 0f)

        assertFalse(composeRule.drawWindow().shows(Color(0xFF2338DB), composeRule.onNodeWithTag(BAR).rect))
        composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertRangeInfoEquals(ProgressBarRangeInfo(0f, 0f..1f))
    }

    @Test
    fun hundred_showsNoTrack() {
        setBar(1f)

        assertPixels(4f to FILLED, 99f to FILLED, 196f to FILLED)
    }

    @Test
    fun rightToLeft_startsAtTheRight() {
        setBar(0.25f, LayoutDirection.Rtl)

        assertPixels(149f to TRACK, 151f to FILLED, 196f to FILLED)
    }

    @Test
    fun focusArea_isHigherThanTheBar() {
        setBar(0.5f)

        val node = composeRule
            .onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .fetchSemanticsNode()
        assertEquals("12 and 10 on both sides, in px", 96, node.size.height)
    }

    private fun setBar(progress: Float, direction: LayoutDirection = LayoutDirection.Ltr) = composeRule.setInFrame {
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Box(modifier = Modifier.padding(Spacing.lg).width(200.dp).testTag(BAR)) {
                ProgressBar(progress = { progress }, height = 12.dp)
            }
        }
    }

    private fun assertPixels(vararg expected: Pair<Float, String>, y: Float = 6f) {
        val window = composeRule.drawWindow()
        expected.forEach { (x, color) ->
            assertEquals("at $x", color, hexOf(composeRule.onNodeWithTag(BAR).pixelAt(window, x.dp, y.dp)))
        }
    }

    private companion object {
        const val BAR = "bar"
        const val FILLED = "#2338DB"
        const val TRACK = "#D0D5E4"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultBandTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.FailedBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBand
import com.vglstudio.tuthanh.core.designsystem.component.ResultBandStyle
import com.vglstudio.tuthanh.core.designsystem.component.ScoreLine
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Heights are those of the design, `LessonResultScreen_passed_light.md` and `_failed_light.md`, section 3. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultBandTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun passed_isWhereTheDesignHasIt() {
        composeRule.setInFrame { PassedBand() }

        composeRule.onNodeWithTag(BAND).assertSize(width = 411f, height = 228f)
        assertEquals("label left", 48f, left("Đạt bài 3"), 0.5f)
        assertEquals("label top", 120f, top("Đạt bài 3"), 0.5f)
        assertEquals("words top", 156f, top("điểm bài"), 0.5f)
        val number = composeRule.frameText("92%").getUnclippedBoundsInRoot()
        // The design has it from 152 to 204. The font needs more than that, by the same amount above and below.
        assertEquals("number middle", 178f, (number.top.value + number.bottom.value) / 2, 0.5f)
        assertEquals("words left", number.right.value + 12f, left("điểm bài"), 0.5f)
    }

    @Test
    fun failed_isWhereTheDesignHasIt() {
        composeRule.setInFrame { FailedBand(modifier = Modifier.testTag(BAND)) }

        composeRule.onNodeWithTag(BAND).assertSize(width = 411f, height = 264f)
        assertEquals("headline top", 152f, top("Cần thêm 11%"), 0.5f)
        assertEquals("gauge top", 200f, top("Bạn được 69%"), 0.5f)
    }

    @Test
    fun withoutTones_leavesNoGap() {
        composeRule.setInFrame {
            ResultBand(style = ResultBandStyle.Focus, modifier = Modifier.testTag(BAND), label = "Chuỗi ngày học") {
                ScoreLine(value = "6 ngày")
                Text(text = "Tính từ Chủ nhật tuần trước.")
            }
        }

        // As LessonResultScreen_streak_light.
        composeRule.onNodeWithTag(BAND).assertSize(height = 164f)
    }

    @Test
    fun colors_followTheStyleAndTheFirstTone() {
        val bands = listOf(
            Triple(ResultBandStyle.Good, Tone.First, "#4FC9F2" to "#12152B"),
            Triple(ResultBandStyle.Good, Tone.Fourth, "#FF8ACB" to "#12152B"),
            Triple(ResultBandStyle.Flat, Tone.First, "#E6E9F3" to "#747A96"),
            Triple(ResultBandStyle.Focus, Tone.First, "#2338DB" to "#8BE4FF"),
        )
        composeRule.setInFrame {
            bands.forEachIndexed { index, (style, tone) ->
                ResultBand(
                    style = style,
                    modifier = Modifier.testTag("$BAND $index"),
                    tones = listOf(tone),
                    label = "Bài $index",
                )
            }
        }

        val window = composeRule.drawWindow()
        bands.forEachIndexed { index, (style, tone, colors) ->
            val band = composeRule.onNodeWithTag("$BAND $index")
            assertEquals("$style $tone ground", colors.first, hexOf(band.pixelAt(window, 8.dp, 8.dp)))
            // One line is 80 high, in the middle. The first tone is at 12 of 46, the middle of the fourth at 23.
            val y = 24 + 80 * (if (tone == Tone.First) 12 else 23) / 46f
            assertEquals("$style $tone line", colors.second, hexOf(band.pixelAt(window, 205.5.dp, y.dp)))
        }
    }

    @Test
    fun fourTones_keepTheirShape() {
        composeRule.setInFrame {
            ResultBand(
                style = ResultBandStyle.Focus,
                modifier = Modifier.testTag(BAND),
                tones = Tone.entries.take(4),
                headline = "Giữ tiến độ của bạn",
            )
        }

        // Each part is 88.75 wide, so its line is 34 high, in the middle of 80: the first tone is at 47 + 8.9.
        // Stretched to the height of 80 it would be at 44.9.
        val window = composeRule.drawWindow()
        val band = composeRule.onNodeWithTag(BAND)
        assertEquals("#8BE4FF", hexOf(band.pixelAt(window, 60.dp, 55.9.dp)))
        assertEquals("#2338DB", hexOf(band.pixelAt(window, 60.dp, 44.9.dp)))
    }

    @Test
    fun isReadInOrder_withOneHeading() {
        composeRule.setInFrame { PassedBand() }

        assertEquals(
            listOf("Đạt bài 3", "92%", "điểm bài", "Cần đạt từ 80%"),
            composeRule.spokenTexts().flatten().map { it.text },
        )
        composeRule.onNode(isHeading()).assert(hasText("Đạt bài 3"))
        // One stop for the number and what it is.
        composeRule.onNode(hasText("92%")).assert(hasText("điểm bài")).assert(hasText("Cần đạt từ 80%"))
    }

    /** A band without words does not compile. With only a headline, every style still says it, as the heading. */
    @Test
    fun headlineAlone_saysTheResult_inEveryStyle() {
        composeRule.setInFrame {
            ResultBandStyle.entries.forEach { ResultBand(style = it, headline = "Kết quả ${it.name}") }
        }

        val headlines = ResultBandStyle.entries.map { "Kết quả ${it.name}" }
        assertEquals(headlines, composeRule.spokenTexts().flatten().map { it.text })
        headlines.forEach { composeRule.onNode(hasText(it)).assert(isHeading()) }
    }

    @Test
    fun heading_isTheLabel_orTheHeadlineWithoutOne() {
        composeRule.setInFrame {
            FailedBand()
            ResultBand(style = ResultBandStyle.Focus, headline = "Giữ tiến độ của bạn")
        }

        composeRule.onAllNodes(isHeading()).assertCountEquals(2)
        composeRule.onNode(hasText("Chưa đạt bài 3")).assert(isHeading())
        composeRule.onNode(hasText("Giữ tiến độ của bạn")).assert(isHeading())
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_textsFit() {
        composeRule.setInFrame(fontScale = 2f) {
            PassedBand()
            FailedBand()
            ResultBand(style = ResultBandStyle.Good, label = "Đã vượt chặng 2") {
                ScoreLine(value = "100%", label = "câu đúng", detail = "Cần đúng từ 16 câu")
            }
        }

        composeRule.assertTextsFit()
        // The number is so wide that the words go below it, where each of them has a line of its own.
        listOf("câu đúng", "Cần đúng từ 16 câu").forEach {
            assertEquals("$it on one line", 1, composeRule.frameText(it).textLayout().lineCount)
        }
    }

    @Composable
    private fun PassedBand() {
        ResultBand(
            style = ResultBandStyle.Good,
            modifier = Modifier.testTag(BAND),
            tones = listOf(Tone.First, Tone.Neutral),
            label = "Đạt bài 3",
            labelIcon = painterResource(R.drawable.ic_check),
        ) {
            ScoreLine(value = "92%", label = "điểm bài", detail = "Cần đạt từ 80%")
        }
    }

    private fun left(text: String): Float = composeRule.frameText(text).getUnclippedBoundsInRoot().left.value

    private fun top(text: String): Float = composeRule.frameText(text).getUnclippedBoundsInRoot().top.value

    private companion object {
        const val BAND = "band"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun resultCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { ResultCatalog() }

        composeRule.assertTextsFit()
        listOf("Đạt bài 3", "Cần thêm 11%", "Cần 80%", "Chưa gửi được kết quả").forEach { text ->
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(1)
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.FailedBand
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultCatalog
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the parts of a result (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_results_light.png") {
            AppTheme(darkTheme = false) { ResultCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_results_dark.png") {
            AppTheme(darkTheme = true) { ResultCatalog() }
        }
    }

    /** The top of a failed result on the smallest screen, at the largest font size of Android. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun small() {
        captureRoboImage("src/test/screenshots/DesignSystem_results_small.png") {
            InFrame(fontScale = 2f) {
                FailedBand()
                WordRow(syllables = Dongxi, title = "đồ vật", detail = "Câu 6, chọn nghĩa")
            }
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultDetailCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultDetailCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultDetailCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun resultDetailCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { ResultDetailCatalog() }

        composeRule.assertTextsFit()
        mapOf("Cần 80%" to 4, "东西" to 1, "dōng" to 1, "Điểm nói: 78%" to 1).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(count)
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ResultDetailCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.ResultDetailCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Reference images of the gauge, word rows and the info card (ADR-0020), in the standard design frame. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ResultDetailCatalogScreenshotTest {
    @Test
    fun light() {
        captureRoboImage("src/test/screenshots/DesignSystem_result_details_light.png") {
            AppTheme(darkTheme = false) { ResultDetailCatalog() }
        }
    }

    @Test
    fun dark() {
        captureRoboImage("src/test/screenshots/DesignSystem_result_details_dark.png") {
            AppTheme(darkTheme = true) { ResultDetailCatalog() }
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ScoreGaugeTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGauge
import com.vglstudio.tuthanh.core.designsystem.component.ScoreGaugeTestTags
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `LessonResultScreen_failed_light.md`, section 3: the gauge is 379 wide. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ScoreGaugeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun gauge_isWhereTheDesignHasIt() {
        setGauge(69, 80)

        // 36 of the design, and the 4 that the line goes below the bar.
        gauge().assertSize(width = 379f, height = 40f)
        val bar = bounds(ScoreGaugeTestTags.BAR)
        assertEquals("bar top, with its focus area", 24f - 10f, bar.top.value, 0.5f)
        assertEquals("bar bottom, with its focus area", 36f + 10f, bar.bottom.value, 0.5f)
        val line = bounds(ScoreGaugeTestTags.REQUIRED_LINE)
        assertEquals("line left", 0.8f * 379f - 2f, line.left.value, 0.5f)
        assertEquals("line right", 0.8f * 379f + 2f, line.right.value, 0.5f)
        assertEquals("line top", 0f, line.top.value, 0.1f)
        assertEquals("line bottom", 40f, line.bottom.value, 0.5f)
        val needed = composeRule.frameText("Cần 80%").getUnclippedBoundsInRoot()
        assertEquals("needed right", 0.8f * 379f - 8f, needed.right.value, 1f)
        assertEquals("needed top", 0f, needed.top.value, 1f)
        val yours = composeRule.frameText("Bạn được 69%").getUnclippedBoundsInRoot()
        assertEquals("score left", 0f, yours.left.value, 0.1f)
    }

    @Test
    fun zero_hasAnEmptyBar() {
        setGauge(0, 80)

        assertFalse(composeRule.drawWindow().shows(Color(0xFF505672), gauge().rect))
        composeRule.onNodeWithContentDescription("Được 0%, cần 80%").assertExists()
    }

    @Test
    fun justBelow_stopsBeforeTheLine() {
        setGauge(79, 80)

        // The bar ends at 299.4 and the line starts at 301.2.
        assertPixels(298.5f to FILLED, 300.5f to TRACK, 303f to LINE, 307f to TRACK)
        composeRule.onNodeWithContentDescription("Được 79%, cần 80%").assertExists()
    }

    @Test
    fun exactlyEnough_reachesTheLine() {
        setGauge(80, 80)

        assertPixels(300.5f to FILLED, 303f to LINE, 307f to TRACK)
        composeRule.onNodeWithContentDescription("Được 80%, cần 80%").assertExists()
    }

    @Test
    fun hundred_fillsTheBar_andKeepsTheLine() {
        setGauge(100, 80)

        assertPixels(300f to FILLED, 303f to LINE, 307f to FILLED, 372f to FILLED)
        composeRule.onNodeWithContentDescription("Được 100%, cần 80%").assertExists()
    }

    @Test
    fun neededHundred_keepsTheLineInside() {
        setGauge(100, 100)

        assertEquals(379f, bounds(ScoreGaugeTestTags.REQUIRED_LINE).right.value, 0.5f)
        composeRule.assertTextsFit()
    }

    @Test
    fun isReadOnce_inWords() {
        setGauge(69, 80)

        composeRule.onNodeWithContentDescription("Được 69%, cần 80%").assertExists()
        assertTrue("no other text is read", composeRule.spokenTexts().flatten().isEmpty())
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_labelsTouchNeitherEachOtherNorTheLine() = assertLabelsAreClear()

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun fontScale2_english_labelsTouchNeitherEachOtherNorTheLine() = assertLabelsAreClear()

    /** Also with a needed score so low that its label does not fit before the line. */
    private fun assertLabelsAreClear() {
        val required = listOf(0, 10, 45, 50, 60, 80, 100)
        composeRule.setInFrame(fontScale = 2f) {
            Column(
                modifier = Modifier.padding(horizontal = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                required.forEach { ScoreGauge(score = 69, required = it) }
            }
        }

        composeRule.assertTextsFit()
        val lines = composeRule
            .onAllNodes(hasTestTag(ScoreGaugeTestTags.REQUIRED_LINE), useUnmergedTree = true)
            .fetchSemanticsNodes()
        assertEquals(required.size, lines.size)
        composeRule.frameTexts().forEach { text ->
            lines.forEach { assertFalse("${text.string} is under a line", text.rect.overlaps(it.rect)) }
        }
    }

    private fun setGauge(score: Int, required: Int) = composeRule.setInFrame {
        ScoreGauge(score = score, required = required, modifier = Modifier.width(379.dp).testTag(GAUGE))
    }

    private fun gauge() = composeRule.onNodeWithTag(GAUGE)

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun assertPixels(vararg expected: Pair<Float, String>) {
        val window = composeRule.drawWindow()
        expected.forEach { (x, color) ->
            assertEquals("at $x", color, hexOf(gauge().pixelAt(window, x.dp, 30.dp)))
        }
    }

    private companion object {
        const val GAUGE = "gauge"
        const val FILLED = "#505672"
        const val TRACK = "#D0D5E4"
        const val LINE = "#2338DB"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SkeletonTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.PULSE_MILLIS
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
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
class SkeletonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun size_isThatOfTheCaller_and16HighByDefault() {
        setBlocks()

        composeRule.onNodeWithTag(LINE).assertSize(width = 116f, height = 16f)
        composeRule.onNodeWithTag(MARKER).assertSize(width = 72f, height = 56f)
    }

    @Test
    fun pulsesForever_withinItsOwnColor() {
        setBlocks()

        // #DDE1EE on #F3F5FA: half of it at the start of each pulse, all of it in the middle.
        val reds = List(5) { step ->
            if (step > 0) composeRule.mainClock.advanceTimeBy(PULSE_MILLIS.toLong())
            composeRule.onNodeWithTag(MARKER).pixelAt(composeRule.drawWindow(), 36.dp, 28.dp) shr 16 and 0xFF
        }
        listOf(0, 2, 4).forEach { assertTrue("faint at $it of $reds", reds[it] >= 0xE6) }
        listOf(1, 3).forEach { assertTrue("full at $it of $reds", reds[it] <= 0xDF) }
    }

    @Test
    fun blockOfTheDefaultHeight_isDrawnToItsEdges() {
        setBlocks()
        composeRule.mainClock.advanceTimeBy(PULSE_MILLIS.toLong())

        val window = composeRule.drawWindow()
        listOf(1f, 8f, 15f).forEach { y ->
            val red = composeRule.onNodeWithTag(LINE).pixelAt(window, 58.dp, y.dp) shr 16 and 0xFF
            assertTrue("$red at $y", red <= 0xDF)
        }
    }

    @Test
    fun isNotRead() {
        setBlocks()

        listOf(LINE, MARKER).forEach { tag ->
            val config = composeRule.onNodeWithTag(tag).fetchSemanticsNode().config
            assertEquals("only the tag of the test", listOf(SemanticsProperties.TestTag), config.map { it.key })
        }
    }

    private fun setBlocks() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setInFrame {
            Skeleton(modifier = Modifier.testTag(LINE).width(116.dp))
            Skeleton(modifier = Modifier.testTag(MARKER).size(72.dp, 56.dp), radius = 16.dp)
        }
        composeRule.mainClock.advanceTimeByFrame()
    }

    private companion object {
        const val LINE = "line"
        const val MARKER = "marker"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SkeletonWithoutMotionTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.PULSE_MILLIS
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A phone with animations turned off. */

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
@OptIn(ExperimentalTestApi::class)
class SkeletonWithoutMotionTest {
    @get:Rule
    val composeRule = createComposeRule(
        effectContext = object : MotionDurationScale {
            override val scaleFactor = 0f
        },
    )

    @Test
    fun staysInItsFullColor() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setInFrame { Skeleton(modifier = Modifier.testTag("block").size(72.dp, 56.dp)) }

        val block = composeRule.onNodeWithTag("block")
        // With animations it would be faint at the start of each of these pulses.
        repeat(3) {
            composeRule.mainClock.advanceTimeBy(2L * PULSE_MILLIS)
            assertEquals("#DDE1EE", hexOf(block.pixelAt(composeRule.drawWindow(), 36.dp, 28.dp)))
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/StateCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.StateCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class StateCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun stateCatalog_fitsFrame() {
        // The skeleton pulses forever, so the page is never idle.
        composeRule.mainClock.autoAdvance = false
        composeRule.assertCatalogPageFitsFrame { StateCatalog() }

        composeRule.assertTextsFit()
        mapOf("Thử lại" to 1, "Sắp có" to 1, "Học" to 1).forEach { (text, count) ->
            composeRule.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(count)
        }
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/StateCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.PathErrorMessage
import com.vglstudio.tuthanh.core.designsystem.catalog.SampleTabs
import com.vglstudio.tuthanh.core.designsystem.catalog.StateCatalog
import com.vglstudio.tuthanh.core.designsystem.component.BottomNav
import com.vglstudio.tuthanh.core.designsystem.component.PULSE_MILLIS
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images of states and tabs (ADR-0020), in the standard design frame. The skeleton pulses forever, so the
 * clock stands still at a fixed time.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class StateCatalogScreenshotTest {
    @Test
    fun light() = runComposeUiTest {
        showStill { AppTheme(darkTheme = false) { StateCatalog() } }
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_states_light.png")
    }

    @Test
    fun dark() = runComposeUiTest {
        showStill { AppTheme(darkTheme = true) { StateCatalog() } }
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_states_dark.png")
    }

    /** An error above the tabs on the smallest screen, at the largest font size of Android. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun small() = runComposeUiTest {
        showStill {
            CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = 2f)) {
                AppTheme(darkTheme = false) { ErrorAboveTabs() }
            }
        }
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_states_small.png")
    }

    @Composable
    private fun ErrorAboveTabs() = Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { PathErrorMessage() }
            BottomNav(items = SampleTabs, selectedIndex = 0, onSelect = {})
        }
    }

    private fun ComposeUiTest.showStill(content: @Composable () -> Unit) {
        mainClock.autoAdvance = false
        setContent(content)
        mainClock.advanceTimeBy(PULSE_MILLIS.toLong())
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/StateMessageTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.PathErrorMessage
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `PathScreen_error_light.md`, section 3, from the top of the message at 294. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class StateMessageTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun error_isWhereTheDesignHasIt() {
        composeRule.setInFrame { PathErrorMessage(modifier = Modifier.testTag(MESSAGE)) }

        composeRule.onNodeWithTag(MESSAGE).assertSize(width = 411f, height = 296f)
        assertEquals("title", 128f, top("Không tải được lộ trình"), 0.5f)
        assertEquals("message", 164f, top("Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn."), 0.5f)
        val button = composeRule.onNode(hasClickAction()).getUnclippedBoundsInRoot()
        assertEquals("button top", 212f, button.top.value, 0.5f)
        assertEquals("button left, as wide as its text", 163f, button.left.value, 1.5f)
        assertEquals("button right", 247f, button.right.value, 1.5f)
    }

    @Test
    fun withoutAction_leavesNoGap() {
        composeRule.setInFrame { Notice(modifier = Modifier.testTag(MESSAGE)) }

        // As LessonScreen_error_light, which has its button at the bottom of the screen.
        composeRule.onNodeWithTag(MESSAGE).assertSize(height = 220f)
    }

    @Test
    fun errorAndNotice_haveTheirOwnColor() {
        composeRule.setInFrame {
            PathErrorMessage(modifier = Modifier.testTag(MESSAGE))
            Notice(modifier = Modifier.testTag(NOTICE))
        }

        val window = composeRule.drawWindow()
        mapOf(MESSAGE to "#FFE6DE", NOTICE to "#DFE4FF").forEach { (tag, color) ->
            assertEquals(tag, color, hexOf(composeRule.onNodeWithTag(tag).pixelAt(window, 205.5.dp, 40.dp)))
        }
    }

    @Test
    fun title_isTheHeading_andTheActionTakesTaps() {
        var taps = 0
        composeRule.setInFrame {
            StateMessage(
                icon = painterResource(R.drawable.ic_cloud_off),
                title = "Không tải được lộ trình",
                message = "Máy chủ chưa trả lời.",
                action = { PrimaryButton(text = "Thử lại", onClick = { taps++ }) },
            )
        }

        composeRule.onNode(isHeading()).assert(hasText("Không tải được lộ trình"))
        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(1, taps)
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_textsFit() {
        composeRule.setInFrame(fontScale = 2f) { PathErrorMessage() }

        composeRule.assertTextsFit()
    }

    @Composable
    private fun Notice(modifier: Modifier) {
        StateMessage(
            icon = painterResource(R.drawable.ic_history),
            title = "Sắp có",
            message = "Phần ôn tập đang được làm.",
            modifier = modifier,
            style = StateMessageStyle.Notice,
        )
    }

    private fun top(text: String): Float = composeRule.frameText(text).getUnclippedBoundsInRoot().top.value

    private companion object {
        const val MESSAGE = "message"
        const val NOTICE = "notice"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ToneMarkerTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneMarker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of `components.md`, section 2: one tone is drawn in a frame of 40 by 30. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class ToneMarkerTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val shown = mutableStateListOf<Tone>()

    @Test
    fun oneTone_isDrawnInTheMiddle() {
        setMarker()

        // A frame of 40 by 30 is 48 by 36 in the tile, from 12 and 10.
        assertDrawn(listOf(Tone.First), "#4FC9F2", on = listOf(36f to 18.4f, 36f to 21.8f), off = listOf(36f to 22.2f))
        assertDrawn(listOf(Tone.Second), "#FFB52E", on = listOf(36f to 27.4f), off = listOf(24f to 20f))
        assertDrawn(listOf(Tone.Third), "#AC92FF", on = listOf(34.5f to 38.5f), off = listOf(36f to 20f))
        assertDrawn(listOf(Tone.Fourth), "#FF8ACB", on = listOf(36f to 27.4f), off = listOf(48f to 20f))
        assertDrawn(listOf(Tone.Neutral), "#C3C9DC", on = listOf(36f to 29.2f), off = listOf(24f to 29.2f))
    }

    @Test
    fun twoTones_areSideBySide_onTheColorOfTheFirst() {
        setMarker()

        // The two frames are 57.6 by 21.6 in the tile, from 7.2 and 17.2. The line is 5 wide, so it ends at 24.8.
        assertDrawn(
            listOf(Tone.First, Tone.Neutral),
            "#4FC9F2",
            on = listOf(21.6f to 22.2f, 21.6f to 24.5f, 50.4f to 28.7f),
            off = listOf(36f to 22.2f, 50.4f to 22.2f),
        )
    }

    @Test
    fun threeTones_areInOneRow() {
        setMarker()

        // Each frame is 19.2 by 14.4, from 7.2 and 20.8.
        assertDrawn(
            listOf(Tone.First, Tone.First, Tone.Neutral),
            "#4FC9F2",
            on = listOf(16.8f to 24.2f, 36f to 24.2f, 55.2f to 28.5f),
            off = listOf(26.4f to 24.2f, 55.2f to 23f),
        )
    }

    @Test
    fun fourTones_areTwoByTwo() {
        setMarker()

        // Each frame is 24 by 18, from 12 and 10.
        assertDrawn(
            listOf(Tone.First, Tone.Neutral, Tone.Neutral, Tone.First),
            "#4FC9F2",
            on = listOf(24f to 14.2f, 48f to 19.6f, 24f to 37.6f, 48f to 32.2f),
            off = listOf(48f to 14.2f, 24f to 32.2f),
        )
    }

    @Test
    fun withoutTones_isAPlainTile() {
        setMarker()

        val marker = composeRule.onNodeWithTag(MARKER)
        marker.assertSize(width = 72f, height = 56f)
        val window = composeRule.drawWindow()
        assertEquals("#E6E9F3", hexOf(marker.pixelAt(window, 36.dp, 28.dp)))
        assertFalse("lines", window.shows(Color(0xFF12152B), marker.rect))
    }

    private fun setMarker() = composeRule.setInFrame {
        ToneMarker(tones = shown.toList(), modifier = Modifier.testTag(MARKER))
    }

    private fun assertDrawn(
        tones: List<Tone>,
        ground: String,
        on: List<Pair<Float, Float>>,
        off: List<Pair<Float, Float>>,
    ) {
        composeRule.runOnIdle {
            shown.clear()
            shown.addAll(tones)
        }
        val window = composeRule.drawWindow()
        val marker = composeRule.onNodeWithTag(MARKER)
        marker.assertSize(width = 72f, height = 56f)
        on.forEach { (x, y) -> assertEquals("$tones at $x, $y", LINE, hexOf(marker.pixelAt(window, x.dp, y.dp))) }
        off.forEach { (x, y) -> assertEquals("$tones at $x, $y", ground, hexOf(marker.pixelAt(window, x.dp, y.dp))) }
    }

    private companion object {
        const val MARKER = "marker"
        const val LINE = "#12152B"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/WordRowTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import com.vglstudio.tuthanh.core.designsystem.component.WordRow
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import com.vglstudio.tuthanh.core.designsystem.theme.MAX_HANZI_SCALE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `LessonResultScreen_passed_light.md` and `_failed_light.md`, section 3. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class WordRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun row_isWhereTheDesignHasIt() {
        composeRule.setInFrame {
            WordRow(syllables = Dongxi, title = "đồ vật", modifier = Modifier.testTag(ROW))
            WordRow(syllables = Shenme, title = "cái gì", modifier = Modifier.testTag(LONG_ROW), detail = "Câu 6")
        }

        composeRule.onNodeWithTag(ROW).assertSize(height = 56f)
        composeRule.onNodeWithTag(LONG_ROW).assertSize(height = 64f)
        val title = composeRule.frameText("đồ vật").getUnclippedBoundsInRoot()
        assertEquals("text left", 88f, title.left.value, 0.5f)
        assertEquals("title top", 26f, title.top.value, 0.5f)
        val hanzi = composeRule.frameText("东西").getUnclippedBoundsInRoot()
        assertEquals("hanzi top", 6f, hanzi.top.value, 0.5f)
        val pinyin = composeRule.frameText("dōng").getUnclippedBoundsInRoot()
        assertEquals("pinyin left", hanzi.right.value + 8f, pinyin.left.value, 0.5f)
    }

    @Test
    fun row_isReadAsOne() {
        composeRule.setInFrame { WordRow(syllables = Dongxi, title = "đồ vật", detail = "Câu 6, chọn nghĩa") }

        composeRule
            .onNode(hasText("东西"))
            .assert(hasText("dōngxi"))
            .assert(hasText("đồ vật"))
            .assert(hasText("Câu 6, chọn nghĩa"))
        assertEquals(
            listOf("东西", "dōngxi", "đồ vật", "Câu 6, chọn nghĩa"),
            composeRule.spokenTexts().flatten().map { it.text },
        )
        val language = composeRule.spokenTexts().flatten().first().spanStyles.single().item.localeList
        assertEquals("zh", language?.first()?.language)
    }

    @Test
    fun unknownReading_showsNoToneAtAll() {
        val word = listOf(ToneSyllable("东", "dōng", Tone.First), ToneSyllable("西", "", null))
        composeRule.setInFrame { WordRow(syllables = word, title = "đồ vật", modifier = Modifier.testTag(ROW)) }

        assertEquals(listOf("东西", "đồ vật"), composeRule.spokenTexts().flatten().map { it.text })
        val row = composeRule.onNodeWithTag(ROW)
        row.assertSize(height = 56f)
        assertFalse("tone color", composeRule.drawWindow().shows(Color(0xFF4FC9F2), row.rect))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_largestHanzi_textsFit() {
        val long = List(4) { Zhuang }
        composeRule.setInFrame(fontScale = 2f) {
            CompositionLocalProvider(LocalHanziScale provides MAX_HANZI_SCALE) {
                WordRow(syllables = Dongxi, title = "đồ vật", detail = "Câu 6, chọn nghĩa")
                WordRow(syllables = long, title = "Học bài 4: Người Trung Quốc", detail = "Khoảng 6 phút")
            }
        }

        composeRule.assertTextsFit()
    }

    private companion object {
        const val ROW = "row"
        const val LONG_ROW = "long row"
    }
}
```

**Khung cho commit test.** Cùng chữ ký với mục 3.1, thân rỗng; trang catalog chỉ có tiêu đề. Khung đã qua `ktlintCheck`. Không có khung cho `ProgressBar.kt` (giữ bản đang có) và `HanziInText.kt` (chưa tạo).

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ResultCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ResultCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Results", modifier = modifier) {}
}

/** Empty until the commit with the code. */
@Composable
internal fun FailedBand(modifier: Modifier = Modifier) = Unit

/** Empty until the commit with the code. */
@Composable
internal fun SubmitErrorCard(modifier: Modifier = Modifier) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ResultDetailCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ResultDetailCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "Gauge, word rows, info card", modifier = modifier) {}
}

/** Empty until the commit with the code. */
@Composable
internal fun SpeakingScoreCard(modifier: Modifier = Modifier) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/StateCatalog.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.catalog

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.component.BottomNavItem

@Composable
fun StateCatalog(modifier: Modifier = Modifier) {
    CatalogPage(title = "States and tabs", modifier = modifier) {}
}

/** Empty until the commit with the code. */
@Composable
internal fun PathErrorMessage(modifier: Modifier = Modifier) = Unit

internal val SampleTabs = listOf(
    BottomNavItem("Học", R.drawable.ic_school_fill),
    BottomNavItem("Ôn tập", R.drawable.ic_history),
    BottomNavItem("Luyện", R.drawable.ic_draw),
    BottomNavItem("Tôi", R.drawable.ic_person),
)
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/BottomNav.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier

@Immutable
data class BottomNavItem(val label: String, @DrawableRes val icon: Int, @DrawableRes val selectedIcon: Int = icon)

/** Empty until the commit with the code. */
@Composable
fun BottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars,
) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ExactLineHeight.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle

/** Does nothing until the commit with the code. */
@Suppress("UnusedParameter")
fun Modifier.exactLineHeight(style: TextStyle): Modifier = this
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/InfoCard.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

/** What an [InfoCard] is about: a plain fact, or something that failed. */
enum class InfoCardStyle { Plain, Error }

/** Empty until the commit with the code. */
@Composable
fun InfoCard(
    icon: Painter,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    style: InfoCardStyle = InfoCardStyle.Plain,
) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ResultBand.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

enum class ResultBandStyle { Good, Flat, Focus }

/** Empty until the commit with the code. */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    label: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    labelIcon: Painter? = null,
    headline: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) = Unit

/** Empty until the commit with the code. */
@Composable
fun ResultBand(
    style: ResultBandStyle,
    headline: String,
    modifier: Modifier = Modifier,
    tones: List<Tone> = emptyList(),
    content: @Composable ColumnScope.() -> Unit = {},
) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ScoreGauge.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

object ScoreGaugeTestTags {
    const val BAR = "score_gauge_bar"
    const val REQUIRED_LINE = "score_gauge_required_line"
}

/** Empty until the commit with the code. */
@Composable
fun ScoreGauge(score: Int, required: Int, modifier: Modifier = Modifier) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ScoreLine.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Empty until the commit with the code. */
@Composable
fun ScoreLine(value: String, modifier: Modifier = Modifier, label: String? = null, detail: String? = null) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/Skeleton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.theme.Radius

/** Empty until the commit with the code. */
@Composable
fun Skeleton(modifier: Modifier = Modifier, radius: Dp = Radius.sm) = Unit

/** Time of one half of the pulse. */
internal const val PULSE_MILLIS = 800
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/StateMessage.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter

enum class StateMessageStyle { Error, Notice }

/** Empty until the commit with the code. */
@Composable
fun StateMessage(
    icon: Painter,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    style: StateMessageStyle = StateMessageStyle.Error,
    action: (@Composable () -> Unit)? = null,
) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ToneMarker.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** Empty until the commit with the code. */
@Composable
fun ToneMarker(
    tones: List<Tone>,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    color: Color = Color.Unspecified,
    border: BorderStroke? = null,
) = Unit
```

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/WordRow.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Empty until the commit with the code. */
@Composable
fun WordRow(syllables: List<ToneSyllable>, title: String, modifier: Modifier = Modifier, detail: String? = null) = Unit
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code, test và khung của plan, ngày 2027-01-02, máy macOS, trên **bản ghép**: nhánh chính `0b8a5b4` (T-004), cộng code và ảnh của plan T-009, cộng code của plan này. T-009 lúc đó chưa merge, nên task vẫn chạy lại cả mục 4 trên T-009 đã merge.

| Lệnh (`./gradlew ...`) | Trên | Kết quả |
| --- | --- | --- |
| lệnh test ở mục 4 | khung, `ProgressBar.kt` cũ | 82 test, 61 đỏ, 21 xanh |
| lệnh test ở mục 4 | code | 82 test xanh |
| `:core:designsystem:ktlintCheck` | khung; code | xanh cả hai |
| `:core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun` | code | 258 test xanh, trong đó 48 test của T-009 |
| `:feature:loading:recordRoborazziDebug :feature:loading:testDebugUnitTest --rerun` | code | xanh |
| một lệnh gồm: verifyRoborazzi, test, ktlint, lintDebug của `:core:designsystem`; `checkModuleDependencies` | code | xanh |
| `bash scripts/check.sh` trọn bộ | code, kèm ảnh | qua: 2900 test JVM, 0 lỗi, 128 ảnh |
| `:app:assembleStagingRelease` | code | xanh |

- **Ảnh:** lệnh ghi ảnh làm đổi đúng 21 ảnh của mục 3.2: 8 ảnh mới, 13 ảnh ghi lại, không ảnh nào khác. So từng điểm với bản trước: 13 ảnh ghi lại, kể cả ba ảnh của T-009, chỉ khác ở các hàng của thanh tiến độ. Đã mở xem cả 21 ảnh: chữ không cắt, không đè, thẻ lỗi đúng màu ở nền sáng và tối.
- **Đột biến:** 43 trên 43 đỏ. 18 đột biến (i1 tới i3, n1 tới n6, p1 tới p3, h1 tới h3, e1 tới e3) chạy trên bản ghép; 25 đột biến còn lại chạy ở `ed2721a`, file của chúng không đổi từ đó. Trên bản ghép, vài đột biến ở các file khác nhau chạy chung một lượt, test đỏ được chia theo lớp test của từng file.
- **Viên nền của tab**, đo điểm ảnh so với `PathScreen_error_light.png` (3 điểm ảnh mỗi dp, tính từ mép trên của thanh):

| | Hàng của viên nền | Cao |
| --- | --- | --- |
| Thiết kế | 24 tới 119 | 32 dp |
| Nhãn không có `exactLineHeight` | 22 tới 117 | 32 dp |
| Nhãn có `exactLineHeight` (bản của plan) | 23 tới 118 | 32 dp |

- **Số của các nền cũ**, không chạy lại trên bản ghép:
  - `ScoreGaugeTest` với `ProgressBar` cũ: 2 test đỏ, 79% và 80% vẽ quá vạch;
  - `:feature:loading:verifyRoborazziDebug` với `ProgressBar` cũ: xanh, tức ảnh loading chỉ đổi vì `ProgressBar`;
  - bảng so với thiết kế dưới đây, đo trước khi `ResultBand` tách thành hai hàm (việc tách không đổi cách vẽ) và trước khi sửa viên nền của tab.

| Màn dựng tạm từ các thành phần (nền cũ, test tạm đã xóa) | Tỉ lệ điểm ảnh lệch rõ |
| --- | --- |
| `LessonResultScreen_passed` sáng, tối | dải 0,76%; dòng từ 1,2%; thẻ 4,6 tới 4,7% (khác biểu tượng) |
| `LessonResultScreen_failed` sáng | dải 1,28%; thang điểm 2,13%; dòng từ 2,53% |
| `PathScreen_error` sáng | thông báo 1,36%; thanh tab 2,44% (bản của plan: 1,91%, đo trên bản ghép) |
| `PathScreen_loading` sáng | khung chờ 0% (ngưỡng 6/255) |

- Đã mở ảnh ghép `failed`, `error`, `loading` và `passed` sáng: vị trí, cỡ, màu, chỗ ngắt dòng khớp, nét chữ mảnh hơn một chút. Ảnh ghép `passed` tối chưa mở, mới có tỉ lệ lệch.

- Thẻ lỗi ở `DesignSystem_results_light.png` so với `LessonResultScreen_submit-error_light.png`, đã mở ảnh ghép: cỡ, màu, chỗ ngắt dòng khớp; lệch rõ 4,2%, do nét chữ mảnh hơn và dòng chữ dài hơn vài điểm ảnh.

**Chưa làm:** TalkBack trên máy thật chưa kiểm.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Code trong một module, thêm API công khai; `:feature:loading` chỉ đổi ảnh |
| B. Độ rõ của yêu cầu | 1 | Thiết kế có số liệu; AI tự chọn `Notice`, nhịp `Skeleton`, cách xếp ở chữ 200% |
| C. Khả năng kiểm chứng tự động | 1 | Cỡ, màu, ngữ nghĩa đều có test; TalkBack thật phải chờ màn dùng nó |
| D. Ảnh hưởng chéo | 3 | Đổi cách vẽ `ProgressBar` mà `:feature:loading` và T-009 đang dùng |
| E. Độ mới của kỹ thuật | 1 | Vẽ bằng Compose như T-008; mới ở phần tự xếp nhãn và ép chiều cao dòng |
| **Tổng** | 8 | **Mức: Cao**, do điểm chặn |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `ProgressBar.kt`. Nơi dùng: `BrandCatalog`, `ButtonCatalog`, `ScoreGauge`, `LoadingScreen`, và `LessonTopBar` của T-009.
- **T-009** merge trước: xem "File trùng với T-009" và "Cách ghép" ở mục 3.2. `TopBarTest` tìm thanh tiến độ bằng `ProgressBarRangeInfo`; `ProgressBar` mới giữ thông tin đó, và test của T-009 xanh trên bản ghép (mục 4.1).
- **T-012** có chín ảnh mang thanh trên. T-010 chạy trước T-012 thì T-012 ghi ảnh với thanh mới và plan này không phải đổi. T-012 merge trước thì phải thêm chín ảnh đó vào mục 3.2 trước khi bắt đầu.
- Đề xuất thứ tự chạy: T-009, T-010, T-012.
- Chưa đề xuất về dự án mẫu. `ProgressBar` của dự án mẫu có thể có cùng lỗi; chưa kiểm.

**Cho ticket sau:**

- T-016:
  - `ResultBand` là hai hàm: truyền `label` (có thể kèm `headline`) hoặc chỉ `headline`. Không truyền chuỗi rỗng. `label` là tiêu đề của màn cho trình đọc; chỉ có `headline` thì `headline` là tiêu đề.
  - `ScoreGauge` nhận số nguyên: làm tròn điểm xuống, ngưỡng lên, để 79,9% không thành 80%. Trình đọc chỉ nghe hai con số, không nghe đạt hay chưa: chữ của dải phải nói.
  - Dùng khóa `result_gauge_*` có sẵn trong thành phần, không khai báo `lesson_result_gauge_*`.
  - Thẻ "Chưa gửi được kết quả" dùng `InfoCard(..., style = InfoCardStyle.Error)`, không tự chép thẻ khác.
  - Thẻ lỗi và `StateMessage` không tự báo cho TalkBack khi hiện ra: màn quyết định có gắn `liveRegion` vào `modifier` không, và có test cho quyết định đó.
  - Cần thêm `ic_mic`, `ic_style` và `FactRow` nếu màn dùng. Trạng thái chưa tính được điểm dùng `StateMessage` kiểu `Notice`.
- T-017: màn đang tải dùng `Skeleton`, màn lỗi dùng `StateMessage`, theo các ý ghi cho T-019 dưới đây, kể cả ý về `liveRegion`.
- T-019:
  - Ô mốc dùng `ToneMarker` với `border`. Nó im lặng với trình đọc, nên trạng thái khóa, đang học, đã xong phải có chữ.
  - Vùng chứa `Skeleton` tự ghi mô tả "đang tải". Test có `Skeleton` phải dừng đồng hồ: `mainClock.autoAdvance = false`.
  - `StateMessage` do nơi gọi căn giữa và cho cuộn. Nó không tự báo cho TalkBack khi hiện ra: màn quyết định có gắn `liveRegion` vào `modifier` không.
  - Chữ do màn tự vẽ bằng `Text`, như tên bài có chữ Hán: `Text(text = hanziInText(tênBài), ...)`, và `Modifier.exactLineHeight(style)` cùng `style` của chữ khi cần đúng chiều cao dòng của thiết kế. Hai hàm này công khai, không chép lại.
  - Ở bài khóa vì điểm, lý do phải nằm trong chữ cạnh `ScoreGauge`. Dùng khóa `result_gauge_*`, không khai báo `path_score_*`.
- T-020: `BottomNavItem` có `selectedIcon`; chưa có `ic_school` bản viền cho tab Học khi không chọn, phải thêm. `BottomNav` tự chừa thanh điều hướng, nơi gọi không cộng thêm. Phần khuyết của màn khi máy nằm ngang do vỏ app lo.
- Mọi ticket: chữ Hán trong câu truyền vào năm thành phần có tham số `String` ở mục 3.1 tự có phông và ngôn ngữ, không dựng `AnnotatedString`. Chữ màn tự vẽ bằng `Text` thì gọi `hanziInText`.

## 7. Điều kiện dừng riêng

- T-009 chưa merge: không bắt đầu. T-012 đã merge: cập nhật mục 3.2 trước khi bắt đầu (mục 6).
- Một số đo ở mục 3.1 chỉ đạt được bằng cách đổi số trong test hay đổi token: dừng. Hàm phụ trợ của T-007, T-008 đổi tên hay chữ ký thì chỉ sửa lời gọi, không dừng.
- Một ảnh chuẩn có sẵn, trong hay ngoài mục 3.2, đổi ở chỗ không phải thanh tiến độ và không phải nhiễu vẽ dưới ngưỡng so ảnh: dừng. Ngoại lệ: ba ảnh của T-009 mà T-009 đã lấy từ CI Linux, nay ghi trên macOS chỉ lệch thêm ở mép chữ, không quá 1 điểm ảnh, thì không dừng; lấy ảnh CI theo mục 3.4.
- Giá trị hay vùng của `ProgressBarRangeInfo` phải đổi để test của T-009 hay `:feature:loading` xanh: dừng.

## 8. Câu hỏi cho người duyệt

**Đã quyết khi chạy thử, kèm lý do.** Người duyệt phản đối mục nào thì ghi ở mục 9.

| Quyết định | Lý do |
| --- | --- |
| `StateMessage` kiểu `Notice`, nền `primaryContainer` (AI quyết theo ADR-1008) | Thiết kế không vẽ thông báo kèm nút; `StateArt` dùng màu này |
| `Skeleton` nhịp 800 ms, độ mờ 0,5 tới 1 (AI quyết theo ADR-1008) | Thiết kế không ghi hiệu ứng |
| `ResultBand` là hai hàm, bắt buộc `label` hoặc `headline` bằng kiểu | Màu không được đứng một mình; thiếu chữ thì lỗi khi biên dịch, không ném lỗi khi người học đang dùng |
| `hanziInText` nằm trong thành phần | Nơi gọi không phải nhớ gắn ngôn ngữ cho chữ Hán |
| Giữ cách ép chiều cao dòng `exactLineHeight` | So điểm ảnh ở 100% và 200%, ba kiểu chữ: giống hệt, không cắt chữ |
| Chữ 200%: "Bạn được" lên hàng riêng, `ScoreLine` cho chữ xuống dưới số, nhãn tab cùng thu nhỏ | Thiết kế không vẽ chữ 200%; cách này không cắt, không đè chữ |
| Thẻ điểm nói ở trang mẫu dùng hình loa | Chưa có `ic_mic`; chỉ ảnh hưởng trang mẫu |

**Câu hỏi còn mở:**

1. Viên nền của tab đang chọn cao đúng 32 dp, nhưng nằm lệch lên so với ảnh thiết kế. Trước khi sửa lệch 2 điểm ảnh (0,67 dp); cho nhãn dùng `exactLineHeight` thì còn 1 điểm ảnh (0,33 dp), hàng chữ của nhãn trùng thiết kế, sai không quá 1 điểm ảnh. Có chấp nhận phần còn lại không? Đề xuất: chấp nhận, không thêm số bù riêng cho một điểm ảnh. Trả lời (AI theo ADR-1008): đồng ý, giữ `exactLineHeight`, giữ 32 dp.
2. `loading_footer` đang là "A private space for your work" ("Không gian riêng cho việc của bạn"), chữ của dự án mẫu, không hợp app học tiếng Trung. Task này đã ghi lại sáu ảnh loading. Có sửa chữ trong task này không? Đề xuất: không, làm ở ticket riêng. Sửa chữ cần câu mới được duyệt ở hai ngôn ngữ, đổi `strings.xml` và `LoadingScreenLanguageTest` của `:feature:loading` ngoài phạm vi ticket, và làm mất cách kiểm "ảnh chỉ đổi ở dải thanh tiến độ". Cái giá là các ảnh loading có dòng này phải ghi lại thêm một lần. Trả lời (AI theo ADR-1008): đồng ý, không sửa ở đây; ticket riêng sửa cả `loading_footer` và `loading_guidance`.
3. Duyệt ngay hay chờ T-009 merge? Trả lời (AI theo ADR-1008): không chờ merge. Duyệt khi `scripts/check.sh` và build release qua trên bản ghép T-009 với T-010; kết quả ở mục 4.1. Khi bắt đầu task vẫn chạy lại mục 4 trên T-009 đã merge.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-03.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-03, phiên bản plan 1

- **Kết quả:** đã merge (9940850)
- **Nhánh, PR:** `claude/T-010-ket-qua-va-tab`, PR #22
- **Đã làm:** thành phần của màn kết quả, trạng thái tải, lỗi, trống, thanh tab và trang catalog; `ProgressBar` dừng đúng ở phần đã qua. 57 file, đúng mục 3.2, code và test trùng từng byte với khối code của plan
- **Test viết trước:** 82 test trong bộ lọc (72 mới) ở a47980e, 61 đỏ đúng lý do, 21 xanh sẵn như plan ghi. Code ở 988f591 không sửa test; ảnh ở 0b541b1
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú; 13 ảnh ghi lại so từng điểm ảnh, chỉ khác ở thanh tiến độ
- **Kết quả CI:** xanh ngay vòng đầu, ảnh vẽ trên macOS khớp với Linux; trên máy `scripts/check.sh` qua, 2992 test, 128 ảnh, `:app:assembleStagingRelease` qua; 20/20 đột biến mà mục 4 yêu cầu chạy lại đều đỏ đúng test
- **Lệch so với plan:** commit ảnh trước khi chạy `check.sh`; đột biến áp bằng script, trả lại bằng `git checkout`
- **Việc còn lại:** `hanziInText` dùng `\p{IsHan}` mới chạy trên JVM, mở thử màn dùng nó trên emulator ở T-019; vạch ngưỡng của `ScoreGauge` có tương phản khoảng 1,1 khi điểm đã vượt ngưỡng, T-016 xem lại; T-020 truyền danh sách tab không rỗng; câu "Máy chủ chưa trả lời..." phải vừa một dòng ở khung 411 dp, T-019 kiểm
- **Cần người xem:** 8 ảnh chuẩn mới `DesignSystem_results_*`, `DesignSystem_result_details_*`, `DesignSystem_states_*`
