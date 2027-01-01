---
ticket: T-007
title: Token, nút và biểu tượng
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

# PLAN T-007: TOKEN, NÚT VÀ BIỂU TƯỢNG

## 1. Tóm tắt

Thêm vào `:core:designsystem` các token khoảng cách, bán kính, nét, cỡ; ba thành phần `AppButton`, `AppIconButton`, `AppChip`; 16 biểu tượng của lát 1. Sửa `ProgressBar` và `PrimaryButton` theo thiết kế, tách mỗi trang catalog ra một file. Kiểm bằng test so token với file token của thiết kế, test đo cỡ và màu điểm ảnh, và ảnh chuẩn.

## 2. Hiểu yêu cầu

Ticket thuộc lát 0, không trọn kịch bản nào. Tiêu chí lấy từ định nghĩa hoàn thành của ticket:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| DOD-1 | Giá trị token khớp bảng ở `components.md`, có test | Khoảng cách 9, bán kính 5, nét 3, cỡ 38 giá trị. `scrim` đã có đúng trong `Color.kt` (sáng `0x9912152B`, tối `0xB305070F`) và `BrandTokensTest` đã kiểm; chỉ thiếu trong `tokens.json` |
| DOD-2 | Mỗi thành phần có trang catalog sáng và tối, có test vừa khung | Một trang chung cho nút, chip, thanh tiến độ; một trang biểu tượng; một trang bán kính, nét, cỡ |
| DOD-3 | Vùng chạm ít nhất 48 dp; không bị cắt ở chữ hệ thống 200% | Chip cao 36 nằm trong vùng chạm 48 |
| DOD-4 | Chỉ ảnh chuẩn mà plan nêu bị đổi | 31 ảnh cũ ở mục 3.2, đã chạy thử: 3 của `:core:designsystem`, 6 của `:feature:loading`, 14 của `:app`, 8 của `:feature:sample` |

Thiết kế tham chiếu: `features/lesson/design/context/components.md`, mục 1 và mục 4 (`AppButton`, `AppIconButton`, `AppChip`, `ProgressBar`); `features/lesson/design/README.md`, mục 3; `handoff/` của `lesson` và `path`. Ticket không vẽ màn nào.

ADR liên quan: ADR-0008, ADR-0020, ADR-0047, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

**Token.** Nguồn: `core/designsystem/src/test/resources/brand-tokens.json` (bản chép file token của thiết kế) và `components.md`, mục 1.

- `Spacing` thêm `xxs` 2, `smd` 12, `mdl` 20, `xxl` 48; `scale` có 9 bậc theo thứ tự tăng dần. Giá trị cũ không đổi.
- File mới `Dimens.kt`, ba object, mỗi giá trị là `Dp`, mỗi object có `val all: List<Pair<String, Dp>>` như `Spacing.scale`:

| Object | Giá trị |
| --- | --- |
| `Radius` | `xs` 4, `sm` 8, `md` 16, `lg` 24, `full` 999 |
| `StrokeWidth` (tránh trùng tên `Stroke` của Compose) | `hair` 1, `thin` 2, `thick` 4 |
| `Sizes` | `goal` 136, `topBar` 56, `navBar` 64, `navPillWidth` 60, `navPillHeight` 32, `touch` 48, `button` 52, `chip` 36, `answer` 56, `audio` 56, `iconSm` 18, `icon` 24, `iconLg` 32, `iconXl` 48, `badge` 28, `progress` 8, `pathRail` 96, `marker` 56, `markerWidth` 72, `markerGlyph` 36, `contourInline` 14, `contourLarge` 24, `contourDisplay` 52, `contourDisplayCompact` 36, `syllableLarge` 72, `record` 80, `recordRing` 112, `waveform` 32, `waveformBar` 4, `blankWidth` 80, `chart` 144, `pad` 280, `flashcard` 320, `toggleWidth` 52, `toggleHeight` 32, `toggleThumb` 24, `sheetHandle` 32, `keyRow` 52 |

- Mười khóa còn lại của `sizeDp` chỉ để vẽ khung máy trong bản mẫu, không đưa vào code: `frameWidth`, `frameHeight`, `frameWidthCompact`, `frameHeightCompact`, `statusBar`, `gestureBar`, `gestureWidth`, `gestureInset`, `batteryWidth`, `batteryHeight`.
- `docs/design-system/tokens.json` thêm `radiusDp`, `strokeDp`, `sizeDp` và mục riêng `"scrim": {"light": "#12152B99", "dark": "#05070FB3"}`, dạng `#RRGGBBAA` như file của thiết kế. Không đưa `scrim` vào `color`: `scripts/figma-export.py` tra màu sáu chữ số ở đó, và test hiện có cố ý loại `scrim` khỏi bảng màu.
- Nơi đọc `tokens.json`: `scripts/figma-export.py` chỉ đọc `color`, `typography`, `spacingDp`, nên mục mới bị bỏ qua và bốn bậc khoảng cách mới được gọi đúng tên; test của script dùng fixture riêng. `scripts/main-guard-verified.sh` và `scripts/plan-check.py` chỉ nhắc đường dẫn. `scripts/tests/run.sh` chỉ dùng đường dẫn đó làm dữ liệu thử hay dùng fixture, không đọc nội dung thật. `core/designsystem/build.gradle.kts` chỉ truyền đường dẫn cho test. `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/DesignSystemCatalogScreenshotTest.kt` chỉ nhắc tên file trong chú thích. Không file nào trong đó phải sửa.

**Sửa thành phần có sẵn.**

- `ProgressBar`: `trackColor` mặc định từ `surfaceVariant` thành `outlineVariant`; thêm tham số cuối `height`.
- `PrimaryButton`: biểu tượng 18 thành `Sizes.icon` (24). Nút mờ: nền `surfaceContainerHighest`, chữ và biểu tượng `onSurfaceVariant`. Vòng chờ giữ 18 (`Sizes.iconSm`), vì thiết kế không đổi vòng chờ. Chữ ký giữ nguyên.
- Đệm của `PrimaryButton`: `contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm)`, tức ngang 16, dọc 8, như thiết kế. Nút ôm chữ thấy rõ đệm này: nút "Thử lại" của `PathScreen_error` là 84 x 52, đo ở bản thử là 84,7 x 52.
- Chữ của `PrimaryButton` thêm `textAlign = TextAlign.Center`, để nút chữ dài hai dòng vẫn căn giữa. Việc này cũng dịch chữ một dòng khoảng 1 điểm ảnh ở một số nút, do làm tròn vị trí, nên 21 ảnh của `:app` và `:feature:sample` đổi theo (mục 4.1).

**Chữ ký.**

```kotlin
@Composable
fun ProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
    height: Dp = Sizes.progress,
)

/** The look of an [AppButton]. The main action of a screen is a [PrimaryButton]. */
enum class AppButtonStyle { Secondary, Text, Focus }

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    style: AppButtonStyle,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Painter? = null,
)

@Composable
fun AppIconButton(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onBackground,
)

@Composable
fun AppChip(
    text: String,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
)

object AppChipTestTags { const val CONTAINER = "app_chip_container" }
```

**Số liệu** (nguồn: `components.md`, mục 4, phần cùng tên):

| Thành phần | Cỡ | Nền | Chữ, biểu tượng |
| --- | --- | --- | --- |
| `AppButton` | cao ít nhất 52, bo 16, đệm ngang 16, dọc 8, biểu tượng 24, cách chữ 8 | theo kiểu | `labelLarge`, căn giữa |
| - `Secondary` | | `primaryContainer` | `onPrimaryContainer` |
| - `Text` | | trong suốt | `primary` |
| - `Focus` | | `focusAction` | `onFocusAction` |
| - mờ | | `surfaceContainerHighest`; `Text` vẫn trong suốt | `onSurfaceVariant` |
| `AppIconButton` | 48 x 48, biểu tượng 24 | trong suốt | `onBackground`, nơi gọi đổi được |
| `AppChip` bật | hình cao ít nhất 36, bo tròn hết, viền 1, đệm ngang 12 tính từ mép trong của viền, biểu tượng 18, cách 4; vùng chạm ít nhất 48 x 48 | `primaryContainer`, viền cùng màu | `labelMedium`, `onPrimaryContainer` |
| `AppChip` tắt | như trên | trong suốt, viền `outline` | `onSurface` |
| `ProgressBar` | cao 8, hay theo `height` (12 cho `ScoreGauge`) | `outlineVariant` | phần đầy `primary` |

- `AppButton` dùng `Button` của Material 3 với `ButtonDefaults.buttonColors`, `contentPadding` và `heightIn(min = Sizes.button)`. Thiết kế chỉ vẽ nút chính mờ; ba kiểu kia theo cùng cặp màu. Lề ngoài trên 12 của kiểu `focus` là việc của nơi gọi.
- `AppIconButton` dùng `IconButton` với `modifier.size(Sizes.touch)`. `contentDescription` không được `null`.
- `AppChip`: `Box` ngoài nhận `toggleable(role = Role.Switch, indication = null)` và `heightIn`, `widthIn` tối thiểu 48; `Row` trong mang hình, thẻ `AppChipTestTags.CONTAINER` và ripple qua cùng `interactionSource`. Đệm ngang là `Spacing.smd + StrokeWidth.hair`, vì `border` của Compose vẽ trong khung còn thiết kế cộng viền vào bề rộng. Chip hành động và chip chọn một (viết chữ, giờ nhắc) thuộc lát 10 và 11, chưa làm.
- Không thành phần nào có bóng (`Button` mặc định có độ nổi 0), nên ảnh ghi trên macOS dùng được trên CI Linux.

**Biểu tượng của lát 1** (16 file):

| Nguồn | Biểu tượng | Nơi dùng trong lát 1 |
| --- | --- | --- |
| `lesson/design/handoff/` | `close`, `check` | thoát bài, sai, đúng, bài đã xong |
| | `visibility`, `visibility_off` | nút Pinyin bật, tắt |
| | `volume_up`, `speed`, `stop_fill` | nghe, nghe chậm, đang phát |
| | `error` | Hán Việt lệch nghĩa |
| | `replay` | thử lại khi thiếu file tiếng (T-009); thiết kế chưa vẽ, chọn từ bộ có sẵn |
| | `cloud_off` | không tải được, gửi lỗi |
| | `calendar_today_fill`, `history` | chuỗi ngày ở thanh đầu lộ trình, tab Ôn tập |
| `path/design/handoff/` | `school_fill`, `draw`, `person` | tab Học, Luyện, Tôi |
| | `lock` | bài khóa |

Để lại cho lát sau: `flag` (báo lỗi câu, lát 5), `arrow_forward` (dòng thi vượt), `style`, `info`, `mic`, `mic_fill`, `hearing`, `lightbulb`, `play_arrow`, `backspace`, `bookmark`, `bookmark_fill`, `delete`, `language`, `settings`, `undo`, `remove`, `notifications`, `schedule`, `chevron_right`, `arrow_back`, `workspace_premium`. Hình `picture_*.svg` không đưa vào.

**Chuyển SVG sang VectorDrawable.** Khung nhìn của SVG là `0 -960 960 960`, mỗi file một `path`. Chép nguyên thuộc tính `d` vào `android:pathData`, bọc trong `group` dịch xuống 960. Viết bằng công cụ Write, mẫu:

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960">
    <!-- Material Symbols Rounded "check", Apache 2.0 (third_party/material-symbols/LICENSE.txt). Converted from
         docs/features/lesson/design/handoff/ic_check.svg: same path, moved into a 0..960 viewport. -->
    <group android:translateY="960">
        <path
            android:fillColor="@android:color/white"
            android:pathData="<nguyên văn d của SVG>" />
    </group>
</vector>
```

- Màu do `tint` đặt. Bản `_fill` ghi thêm `, filled` sau tên trong chú thích.
- Giấy phép: `core/designsystem/third_party/material-symbols/LICENSE.txt` đã có và trùng `LICENSE-Apache-2.0.txt` của hai gói (chỉ khác ký tự xuống dòng cuối), nên không thêm file. Chú thích ghi nguồn và việc đã chuyển đổi, đúng mục 4(b) của giấy phép.
- Sau khi tạo, chạy lệnh chỉ đọc sau; phải in `16 []`:

```bash
python3 -c '
import re, pathlib
bad, n = [], 0
for svg in pathlib.Path("docs/features").glob("*/design/handoff/ic_*.svg"):
    xml = pathlib.Path("core/designsystem/src/main/res/drawable") / (svg.stem + ".xml")
    if "960 960" not in svg.read_text() or not xml.exists(): continue
    n += 1
    d = re.search(r"<path d=\"([^\"]+)\"", svg.read_text()).group(1)
    if "android:pathData=\"" + d + "\"" not in xml.read_text(): bad.append(svg.name)
print(n, bad)'
```

**Catalog.**

- `DesignSystemCatalog.kt` chỉ còn `CatalogPage` và `CATALOG_CONTENT_TAG`. Năm trang cũ chuyển nguyên hàm sang file riêng, không đổi tên hàm hay gói, nên test cũ không phải sửa import. Hàm phụ `TypeSample` dùng ở hai file (`TypographyCatalog.kt`, `PinyinAndHanziCatalog.kt`) nên thành `internal`; `ColorSwatch`, `ToneRow`, `ToneSample`, `SpacingSample` mỗi hàm chỉ dùng trong một file, giữ `private`.
- **Quy tắc cho trang catalog mới, từ task này trở đi:** mỗi trang gồm ba file `<Ten>Catalog.kt`, `<Ten>CatalogScreenshotTest.kt`, `<Ten>CatalogLayoutTest.kt`. Quy tắc này thay cho "điểm đăng ký trang" mà ticket nêu: không có danh sách trang chung nào để đăng ký, nên T-008, T-009, T-010 chỉ thêm file của mình, đúng mục đích của ticket. Không sửa hai file test chung `CatalogPageLayoutTest.kt` và `DesignSystemCatalogScreenshotTest.kt`. Ba trang của task này theo đúng mẫu đó; T-009, T-010 làm theo. (Task này sửa `CatalogPageLayoutTest.kt` một lần, chỉ để gọi hàm chung.)
- `ButtonCatalog`, từ trên xuống, biểu tượng là `ic_volume_up`:
  1. `PrimaryButton` "Primary", có biểu tượng, rộng hết khung.
  2. `PrimaryButton` "Primary disabled", có biểu tượng, mờ.
  3. `AppButton` `Secondary`: "Secondary" có biểu tượng, "Disabled" mờ.
  4. `AppButton` `Text`: "Text" có biểu tượng, "Disabled" mờ.
  5. Trên nền `focus`, `AppButton` `Focus`: "Focus" có biểu tượng, "Disabled" mờ.
  6. `AppIconButton` "Close" (`ic_close`), "Slow" (`ic_speed`, màu `onSurfaceVariant`); `AppChip` "Pinyin" bật (`ic_visibility`) và tắt (`ic_visibility_off`).
  7. `ProgressBar` 0,68 cao mặc định.
  8. `ProgressBar` 0,68 cao `Spacing.smd`.
- `IconCatalog`: 16 hàng, mỗi hàng một biểu tượng ở cỡ 18, 24, 32 và tên. `SizeCatalog`: hàng năm ô bo góc cạnh 64, hàng ba ô viền, rồi 38 cỡ ở hai cột `bodySmall`. Ô cạnh 80 đã thử và không vừa bề rộng (ô cuối bị ép).
- `SpacingAndComponentCatalog` giữ nguyên nội dung, tự hiện 9 bậc.
- Hàm kiểm vừa khung chuyển sang `CatalogTestSupport.kt`, câu khẳng định giữ nguyên. Chữ ký của file này:

```kotlin
/** Sets [page] in [AppTheme] and checks the bottom of its content is inside the frame. */
internal fun ComposeContentTestRule.assertCatalogPageFitsFrame(page: @Composable () -> Unit)

/** Draws the decor view of the activity into a bitmap. */
internal fun ComposeContentTestRule.drawWindow(): Bitmap

/** The ARGB color of [window] at [x], [y] from the top left corner of this node. */
internal fun SemanticsNodeInteraction.pixelAt(window: Bitmap, x: Dp, y: Dp): Int
```

- `assertCatalogPageFitsFrame` gọi `setContent`, nên mỗi test gọi nó một lần rồi kiểm tiếp nội dung trên chính trang đó. `drawWindow` lấy activity bằng `(this as AndroidComposeTestRule<*, *>).activity`; `pixelAt` tính từ `boundsInWindow` của node (`CLAUDE.md`, bước 10).

**Trả lại khi có lỗi.** Không có dữ liệu lưu, quyền hay cờ. Revert một commit squash trả lại code, `tokens.json` và ảnh chuẩn. Sau khi T-008 tới T-010 đã merge thì chúng dùng token này, nên lúc đó sửa tiến thay vì revert.

### 3.2. Danh sách file

Tiền tố: `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/` là gốc code, `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/` là gốc test; bảng ghi đủ đường dẫn.

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/theme/Spacing.kt` | Thêm bốn bậc |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/theme/Dimens.kt` | `Radius`, `StrokeWidth`, `Sizes` |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/ProgressBar.kt` | Màu nền, tham số `height` |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/PrimaryButton.kt` | Biểu tượng 24, đệm 16 và 8, chữ căn giữa, màu khi mờ, dùng token |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AppButton.kt` | `AppButton`, `AppButtonStyle` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AppIconButton.kt` | `AppIconButton` |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AppChip.kt` | `AppChip`, `AppChipTestTags` |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/DesignSystemCatalog.kt` | Chỉ giữ `CatalogPage` và thẻ test |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ColorCatalog.kt` | `ColorCatalog`, `AppColorCatalog`, `ColorSwatch`, `ToneRow` (chuyển chỗ) |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/TypographyCatalog.kt` | `TypographyCatalog`, `TypeSample` (chuyển chỗ) |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/PinyinAndHanziCatalog.kt` | Chuyển chỗ; T-008 sửa trang này |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/SpacingAndComponentCatalog.kt` | Chuyển chỗ |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/BrandCatalog.kt` | Chuyển chỗ |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/ButtonCatalog.kt` | Trang nút, chip, thanh tiến độ |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/IconCatalog.kt` | Trang 16 biểu tượng ở cỡ 18, 24, 32 |
| Tạo | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/catalog/SizeCatalog.kt` | Trang bán kính, nét, cỡ |
| Tạo | `core/designsystem/src/main/res/drawable/ic_calendar_today_fill.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_check.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_close.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_cloud_off.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_error.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_history.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_replay.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_speed.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_stop_fill.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_visibility.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_visibility_off.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_volume_up.xml` | Từ gói `lesson` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_draw.xml` | Từ gói `path` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_lock.xml` | Từ gói `path` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_person.xml` | Từ gói `path` |
| Tạo | `core/designsystem/src/main/res/drawable/ic_school_fill.xml` | Từ gói `path` |
| Sửa | `docs/design-system/tokens.json` | Sinh lại bằng `./gradlew :core:designsystem:testDebugUnitTest -PdesignTokens.update=true` |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/BrandTokensTest.kt` | Test khoảng cách, bán kính, nét, cỡ; sửa KDoc nói các giá trị này chưa kiểm |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/DesignTokensTest.kt` | `tokensJson()` ghi bốn mục mới |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ComponentsTest.kt` | Câu 26 thành 32; test `ProgressBar` và `PrimaryButton` mới |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/CatalogPageLayoutTest.kt` | Chỉ thay hàm riêng `assertFitsFrame` bằng hàm chung; không thêm trang |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/CatalogTestSupport.kt` | `assertCatalogPageFitsFrame`, `drawWindow`, `pixelAt` |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AppButtonTest.kt` | Test nút |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AppIconButtonTest.kt` | Test nút biểu tượng |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AppChipTest.kt` | Test chip |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/IconsTest.kt` | Test 16 biểu tượng |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ButtonCatalogScreenshotTest.kt` | Ảnh trang nút |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/IconCatalogScreenshotTest.kt` | Ảnh trang biểu tượng |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SizeCatalogScreenshotTest.kt` | Ảnh trang cỡ |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/ButtonCatalogLayoutTest.kt` | Trang nút vừa khung, đủ hàng |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/IconCatalogLayoutTest.kt` | Trang biểu tượng vừa khung, đủ 16 |
| Tạo | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/SizeCatalogLayoutTest.kt` | Trang cỡ vừa khung, đủ giá trị, ô giữ cỡ |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_buttons_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_buttons_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_icons_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_icons_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_sizes_light.png` | Ảnh chuẩn mới |
| Tạo | `core/designsystem/src/test/screenshots/DesignSystem_sizes_dark.png` | Ảnh chuẩn mới |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_spacing_components_light.png` | Ghi lại: 9 bậc, đệm nút, màu nút mờ |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_brand_light.png` | Ghi lại: nền thanh tiến độ, biểu tượng 24, đệm nút |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_brand_dark.png` | Ghi lại: như trên |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_progress_light.png` | Ghi lại: nền thanh tiến độ |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_progress_dark.png` | Ghi lại: nền thanh tiến độ |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_progress_small.png` | Ghi lại: nền thanh tiến độ |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_failed_light.png` | Ghi lại: biểu tượng của nút "Thử lại" 24 |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_failed_dark.png` | Ghi lại: như trên |
| Sửa | `feature/loading/src/test/screenshots/LoadingScreen_failed_small.png` | Ghi lại: như trên |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_default_small.png` | Ghi lại: chữ nút hai dòng căn giữa |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_default_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_default_dark.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_default-more_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-card_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-card_small.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-full-page_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-full-page_small.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-full-page_landscape.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-full-page_landscape-phone.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/AdGalleryScreen_flow-full-page_too-short.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/NetworkLostScreen_default_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/NetworkLostScreen_default_dark.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `app/src/test/screenshots/NetworkLostScreen_stillOffline_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_ready_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_ready_dark.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_ready_small.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_ready_light_unfolded.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_ad-loading_light.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_bar-expanded_small.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_bar-expanded_split.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |
| Sửa | `feature/sample/src/test/screenshots/SampleScreen_bar-expanded_landscape.png` | Ghi lại: chữ nút dịch 1 điểm ảnh |

Ảnh khác của bốn module trên và mọi ảnh của `:core:ads` không được đổi.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm

### 3.4. Phương án dự phòng

`pr-check` chạy trên Linux có thể vẽ ảnh khác máy dev. Khi `pr-check` đỏ vì ảnh nằm trong 37 ảnh của mục 3.2 (31 ảnh cũ, 6 ảnh mới):

1. Tải artifact `build-and-test-reports` của lần chạy trên commit code, không lấy của commit test. Xem `<Tên>_compare.png` của từng ảnh đỏ.
2. Chỉ lệch do cách vẽ (mép chữ, mép nét, bóng), không lệch vị trí, cỡ, chữ hay màu phẳng: chép `<module>/build/outputs/roborazzi/<Tên>_actual.png` đè lên `src/test/screenshots/<Tên>.png`, rồi chạy lại bước so ảnh ở mục 4 (phần "So ảnh cũ sau khi ghi") và dán bảng mới vào mô tả PR. Cách này không tính là lệch so với plan.
   - Ngưỡng của "cách vẽ": mép chữ hay nét lệch không quá 1 điểm ảnh, khung và cỡ của phần tử trùng. Quá mức đó thì dừng.
   - Sáu ảnh mới: mở chính `_actual.png` để xem, vì script so với `origin/main` không xét chúng.
   - Script so với `origin/main` in ra vùng lệch thêm ở ảnh đã lấy từ CI: đã đối chiếu `_compare.png` là do cách vẽ thì ghi vào mô tả PR, không dừng.
   - Với ảnh đã lấy từ CI, `pr-check` là bên quyết định: `scripts/check.sh` trên máy đỏ ở đúng các ảnh đó thì không phải dừng. Ảnh khác đỏ vẫn theo mục 7.
3. Lệch kiểu khác, hay ảnh đỏ nằm ngoài 37 ảnh: dừng (mục 7).

### 3.5. Hành vi đã có bị đổi

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Chữ của `PrimaryButton` có biểu tượng lùi vào 18 + 8 = 26 dp | Biểu tượng 24, chữ lùi 32 dp | `ComponentsTest.primaryButton_withIcon_showsIconAndText_andClicks` | `assertEquals(32f, (withIconOffset - noIconOffset).value, 0.5f)`; chú thích thành 24 dp; câu bấm giữ nguyên |
| `PrimaryButton` đệm ngang 24 | Ngang 16, dọc 8 | Ảnh `AdGalleryScreen_default_small`, `DesignSystem_brand_*`, `DesignSystem_spacing_components_light`; câu 26 dp ở trên là hiệu hai vị trí chữ nên không phụ thuộc đệm | Ghi lại ảnh; thêm `primaryButton_width_isTextPlus32` |
| Chữ nút hai dòng căn trái | Căn giữa; chữ một dòng có thể dịch 1 điểm ảnh | 14 ảnh của `:app`, 8 ảnh của `:feature:sample` ở mục 3.2 | Ghi lại ảnh; thêm `primaryButton_longText_isCentered` |
| `tokens.json` chỉ có 5 bậc khoảng cách | Thêm bậc và bốn mục | `DesignTokensTest.tokensFile_matchesTheDesignSystem` | Giữ câu khẳng định; `tokensJson()` ghi thêm phần mới, ở commit code |
| Nền `ProgressBar` là `surfaceVariant` | `outlineVariant` | Ảnh `LoadingScreen_progress_*`, `DesignSystem_brand_*` | Ghi lại ảnh |
| `ProgressBar` cao 8 | Mặc định vẫn 8 | `ComponentsTest.progressBar_height_is8dp` | Giữ |
| `PrimaryButton` cao ít nhất 52, vòng chờ 18 | Không đổi | `ComponentsTest.primaryButton_height_isAtLeast52dp`, `PrimaryButtonLoadingTest` | Giữ |
| Nút mờ theo màu Material | Nền `surfaceContainerHighest`, chữ `onSurfaceVariant` | Ảnh `DesignSystem_spacing_components_light` | Ghi lại ảnh |
| Trang catalog ở một file | Mỗi trang một file, cùng tên hàm | `CatalogPageLayoutTest`, `DesignSystemCatalogScreenshotTest` | Giữ mọi câu khẳng định |
| Nút "Thử lại" của màn chờ có biểu tượng 18 | 24 | Ảnh `LoadingScreen_failed_*`; `LoadingScreenTest` chỉ đo chiều cao và vị trí, vẫn qua khi chạy thử | Ghi lại ảnh, giữ test |
| Các bậc cũ của `Spacing` (4, 8, 16, 24, 32) | Không đổi, chỉ thêm bậc | `NativeFlowStepTest`, `RewardedActionTest`, `NativeAdCardScreenshotTest`, `NetworkDialogTest` (do `scripts/existing-tests.py` liệt kê) | Giữ |

## 4. Kiểm thử

Viết trước code trên khung biên dịch được. Commit test chỉ thêm câu khẳng định, hàm ở `CatalogTestSupport.kt` và khung sau:

- Token mới đặt `0.dp`; bốn bậc mới của `Spacing` chưa vào `Spacing.scale`, để `tokensFile_matchesTheDesignSystem` và ảnh cũ chưa đổi.
- `AppButton`, `AppIconButton` là `Box(modifier)`, `AppChip` là `Box(modifier)` chứa một `Box` mang thẻ `CONTAINER`, nên node theo thẻ test vẫn có và test đỏ vì cỡ hay màu. Test đọc chữ thì đỏ vì chưa có chữ.
- `ProgressBar` nhận `height` nhưng chưa dùng. Trang catalog mới chỉ có `CatalogPage` với tiêu đề. Biểu tượng mới là vector 24 x 24 không có `path`.
- Phần sinh dữ liệu để commit code: `tokensJson()` trong `DesignTokensTest.kt` và `docs/design-system/tokens.json` đổi cùng nhau, cùng ảnh chuẩn và việc chuyển trang catalog cũ.

Mọi test mới phải đỏ, không vì lỗi biên dịch. Riêng câu "vừa khung" xanh với trang rỗng, nên ba test vừa khung kèm câu kiểm trang đủ nội dung, và đỏ ở câu đó.

Khung `@Config(qualifiers = "w411dp-h891dp-xxhdpi")`, `NATIVE`. Màu đọc từ ảnh vẽ `decorView` (`CLAUDE.md`, bước 10), theme đặt rõ sáng hay tối, nền thử là `background`. "Mép trái" là điểm cách mép trái 8 dp, giữa chiều cao.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| DOD-1 | Unit test | `BrandTokensTest.spacing_matchesTheDesign`, `radius_matchesTheDesign`, `stroke_matchesTheDesign`, `size_matchesTheDesign`: bảng tên và số của mỗi object bằng đúng `spacingDp` (9), `radiusDp` (5), `strokeDp` (3), `sizeDp` trừ mười khóa khung máy (38) |
| DOD-1 | Unit test | `DesignTokensTest.tokensFile_matchesTheDesignSystem` (có sẵn), `scrim_keepsItsOpacity`: `tokensJson()` chứa `#12152B99` và `#05070FB3` |
| `ProgressBar` | Compose UI test | `ComponentsTest.progressBar_track_isOutlineVariant`: tiến độ 0,5, cách mép phải 8 dp, sáng `#D0D5E4`, tối `#363C57`; `progressBar_height_isConfigurable`: `height = 12.dp` thì hộp bọc cao 12 |
| `PrimaryButton` | Compose UI test | `ComponentsTest.primaryButton_disabled_colors`: mép trái sáng `#DDE1EE`, tối `#30364F`; tâm biểu tượng `ic_stop_fill` sáng `#505672`, tối `#B1B7D0`; `assertIsNotEnabled()`, bấm không gọi `onClick` |
| `PrimaryButton`, đệm | Compose UI test | `ComponentsTest.primaryButton_width_isTextPlus32`: nút "Thử lại" không biểu tượng, không đặt bề rộng: rộng bằng bề rộng node chữ + 32, sai số 0,5, cao 52; chữ bắt đầu cách mép trái 16 |
| `PrimaryButton`, chữ dài | Compose UI test | `ComponentsTest.primaryButton_longText_isCentered`: nút rộng 158, chữ "Native full screen": kiểm `lineCount == 2` trước, để câu sau không xanh với chữ một dòng; rồi ở mỗi dòng, trung điểm của `getLineLeft` và `getLineRight` cách giữa bề rộng bố cục chữ không quá 1 điểm ảnh |
| `AppButton`, màu | Compose UI test | `AppButtonTest.secondary_colors`: mép trái `#DFE4FF`, tâm biểu tượng `#14208A`; `text_colors`: mép trái bằng nền `#F3F5FA`, tâm biểu tượng `#2338DB`; `focus_colors`: trên nền `focus`, mép trái `#FFFFFF`, tâm biểu tượng `#1B2CB8` |
| `AppButton`, màu chữ | Compose UI test | `AppButtonTest.label_usesTheContentColor`: mỗi kiểu, sáng và tối, trong khung của node chữ có điểm ảnh đúng màu chữ. Trước đó kiểm màu chữ mong đợi khác màu nền dưới chữ, để câu này không xanh nhờ nền. Màu chữ sáng / tối trên nền: `Secondary` `#14208A` / `#E0E4FF` trên `#DFE4FF` / `#2B357F`; `Text` `#2338DB` / `#B4BEFF`, nút đặt trên `background` `#F3F5FA` / `#0E1120`; `Focus` `#1B2CB8` trên `#FFFFFF` ở cả hai |
| `AppButton`, mờ | Compose UI test | `AppButtonTest.disabled_colors_andIgnoresClick`: `Secondary`, `Focus` mép trái `#DDE1EE`, `Text` bằng nền; biểu tượng `#505672`; `assertIsNotEnabled()`, số lần bấm 0, nút bật cạnh nó là 1 |
| `AppButton`, cỡ | Compose UI test | `AppButtonTest.size`: cao 52; chữ lùi 16 dp, có biểu tượng thì 48 dp (16 + 24 + 8); có vai trò `Button` |
| `AppIconButton` | Compose UI test | `AppIconButtonTest.size_is48_icon_is24`, `readsItsDescription_andClicks`, `tint`: `ic_stop_fill` ở tâm mặc định `#12152B`, đặt `onSurfaceVariant` thì `#505672` |
| `AppChip`, cỡ | Compose UI test | `AppChipTest.visual_is36_touch_is48` (mọi test chip tìm `CONTAINER` và chữ bằng `useUnmergedTree = true`, vì `toggleable` gộp cây ngữ nghĩa): nút cao 48, `CONTAINER` cao 36 và cách mép trên 6; chip "Pinyin" có biểu tượng rộng 85,7, sai số 0,5 (thiết kế 86); chip chữ "1" rộng ít nhất 48 |
| `AppChip`, chạm | Compose UI test | `AppChipTest.touchOutsideTheVisual_toggles`: chạm cách mép trên 2 dp, ngoài phần 36, gọi `onSelectedChange(false)` khi đang bật, `true` khi đang tắt |
| `AppChip`, màu | Compose UI test | `AppChipTest.selected_colors`: cách mép trái `CONTAINER` 8 dp `#DFE4FF`; `unselected_colors`: điểm đó bằng nền, điểm ảnh thứ hai từ mép trên ở giữa bề rộng `#747A96` |
| `AppChip`, ngữ nghĩa | Compose UI test | `AppChipTest.isASwitch`: `Role.Switch`, `ToggleableState.On` và `Off`, đọc chữ của chip |
| DOD-3, chữ 200% | Compose UI test | `fontScale2_isNotCut` ở ba lớp, `Density(3f, 2f)`: `multiParagraph.height` của `TextLayoutResult` không quá chiều cao phần chứa (không dùng `size.height`, vì số này bị ép theo phần chứa), không dòng nào bị ba chấm; `AppButton` một dòng cao 58 và hai nút chữ dài trong khung rộng 200 cao hơn 58; chip: nút 48, `CONTAINER` 36; nút biểu tượng vẫn 48 x 48 |
| Biểu tượng | Compose UI test | `IconsTest.everyIcon_isDrawnInsideItsFrame`: mỗi biểu tượng vẽ ở 48 dp, có điểm ảnh khác nền, và mọi điểm đó cách mép ít nhất 1 dp (đỏ khi thiếu `translateY`); cỡ gốc 24 x 24 |
| Biểu tượng đúng nguồn | Lệnh chỉ đọc | Lệnh `python3` ở mục 3.1 in `16 []`; dán kết quả vào PR |
| DOD-2, vừa khung | Compose UI test | `ButtonCatalogLayoutTest.buttonCatalog_fitsFrame`: vừa khung, đủ tám hàng ở mục 3.1 (chữ của mọi nút và chip, hai mô tả "Close", "Slow", hai thanh tiến độ). `IconCatalogLayoutTest.iconCatalog_fitsFrame`: vừa khung, đủ tên 16 biểu tượng. `SizeCatalogLayoutTest.sizeCatalog_fitsFrame`: vừa khung, đủ 5 bán kính, 3 nét, 38 cỡ; `sizeCatalog_boxesKeepTheirSize`: năm ô bo góc đều 64 x 64 |
| DOD-2, ảnh | Screenshot test | `ButtonCatalogScreenshotTest`, `IconCatalogScreenshotTest`, `SizeCatalogScreenshotTest`, mỗi lớp `light` và `dark`; không đặt `createComposeRule()` trong các lớp này |
| DOD-4 | `scripts/check.sh` và git | Chạy ba lệnh ghi ảnh dưới bảng, rồi `git status --short -- '*/src/test/screenshots/*'` chỉ có 6 ảnh mới và 31 ảnh cũ của mục 3.2; ảnh khác trả lại bằng `git checkout -- <ảnh>`. Sau đó so 31 ảnh cũ với `origin/main` theo phần "So ảnh cũ sau khi ghi" dưới bảng |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Xem 37 ảnh: biểu tượng không lệch hay cắt, nút mờ vẫn đọc được, chữ nút hai dòng căn giữa; 21 ảnh ghi "chữ nút dịch 1 điểm ảnh" không có khác biệt nào khác |

Lệnh ghi ảnh:

```bash
./gradlew :core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun
./gradlew :feature:loading:recordRoborazziDebug :feature:loading:testDebugUnitTest --rerun :feature:sample:recordRoborazziDebug :feature:sample:testDebugUnitTest --rerun
./gradlew :app:recordRoborazziStagingDebug :app:testStagingDebugUnitTest --rerun
```

`--rerun` chỉ áp cho task đứng ngay trước nó, nên dòng thứ hai ghi hai lần.

**So ảnh cũ sau khi ghi.** Khi chỉ còn 31 ảnh cũ được đổi, trước khi commit ảnh, phiên làm task:

1. Lưu script dưới đây thành `so-anh.py` ở scratchpad của phiên, không vào repo. Cần Pillow; thiếu thì cài vào một venv ở scratchpad.
2. `git fetch origin main`, rồi ở gốc repo chạy `python3 <scratchpad>/so-anh.py`. Script so từng ảnh với `origin/main` và in mọi vùng khác nhau; `(209, 1074, 438, 1112)` là mép trái, trên, phải, dưới, tính bằng điểm ảnh (3 điểm ảnh là 1 dp). Lệch 1 mỗi kênh màu coi là nhiễu vẽ.
3. Phải thấy `31 ảnh cũ đổi, 0 ảnh khác cỡ`. Mở từng ảnh, đối chiếu vùng in ra:
   - 22 ảnh của `:app` và `:feature:sample`: mọi vùng nằm trong chữ của một nút `PrimaryButton`, kể cả nút bị mép dưới của ảnh cắt.
   - 6 ảnh của `:feature:loading`: vùng nằm ở thanh tiến độ (`progress`) hay trong nút "Thử lại" (`failed`).
   - 3 ảnh catalog của `:core:designsystem`: mở xem cả ảnh, khác biệt đúng lý do ghi ở mục 3.2.
4. Dán bảng script in ra vào mô tả PR. Có vùng ngoài các chỗ trên, hay có ảnh khác cỡ, thì dừng (mục 7).

```python
import io, subprocess, sys
from PIL import Image, ImageChops

GAP = 24  # px; differing areas closer than this count as one


def git(*args):
    return subprocess.run(("git",) + args, check=True, capture_output=True).stdout


def spans(flags):
    found = []
    for i, on in enumerate(flags):
        if on and found and i - found[-1][1] < GAP:
            found[-1][1] = i + 1
        elif on:
            found.append([i, i + 1])
    return found


def areas(mask):
    for top, bottom in spans(mask.getprojection()[1]):
        band = mask.crop((0, top, mask.width, bottom))
        for left, right in spans(band.getprojection()[0]):
            box = band.crop((left, 0, right, band.height)).getbbox()
            yield left + box[0], top + box[1], left + box[2], top + box[3]


paths = git("diff", "--name-only", "--diff-filter=M", "origin/main", "--", "*/src/test/screenshots/*.png")
bad = 0
print("| Ảnh | Cỡ | Vùng khác: trái, trên, phải, dưới (px) |\n| --- | --- | --- |")
for path in paths.decode().split():
    old = Image.open(io.BytesIO(git("show", "origin/main:" + path))).convert("RGBA")
    new = Image.open(path).convert("RGBA")
    if old.size != new.size:
        bad += 1
        print(f"| {path} | KHÁC CỠ {old.size} {new.size} | |")
        continue
    channels = ImageChops.difference(old, new).split()
    mask = channels[0]
    for channel in channels[1:]:
        mask = ImageChops.lighter(mask, channel)
    mask = mask.point(lambda v: 255 if v > 1 else 0)  # 1 is drawing noise
    boxes = "; ".join(str(box) for box in areas(mask)) or "chỉ nhiễu vẽ"
    print(f"| {path} | {old.width} x {old.height} | {boxes} |")
print(f"\n{len(paths.split())} ảnh cũ đổi, {bad} ảnh khác cỡ")
sys.exit(bad > 0)
```

Script đã chạy với ảnh của bản thử (mục 4.1): 31 ảnh đổi, không ảnh nào khác cỡ.

Đối chứng, mỗi lần đổi một chỗ bằng Edit, thấy đúng test đỏ rồi trả bằng `git checkout -- <tệp>`:

1. `AppChip.kt`: `.heightIn(min = Sizes.touch)` thành `.heightIn(min = Sizes.chip)`; `visual_is36_touch_is48` đỏ.
2. `ic_check.xml`: `android:translateY="960"` thành `android:translateY="0"`; `IconsTest` đỏ.
3. `AppButton.kt`: `contentColor` của kiểu `Text` từ `primary` thành `onSurface`; `label_usesTheContentColor` đỏ (bản thử đo được chữ `#12152B` ở sáng, `#ECEEFA` ở tối).
4. `PrimaryButton.kt`: bỏ dòng `disabledContainerColor`; `primaryButton_disabled_colors` đỏ (bản thử đo được nền `#D8D9E1` ở sáng, `#292C3B` ở tối).
5. `AppChip.kt`: `.heightIn(min = Sizes.chip)` thành `.height(24.dp)`; `AppChipTest.fontScale2_isNotCut` đỏ (bản thử: `CONTAINER` cao 24, chữ cao 32,3).

**Ngoại lệ viết test trước:**

- Việc chuyển trang catalog sang file khác không đổi hành vi, do test và ảnh cũ giữ.
- Sáu screenshot test mới (`ButtonCatalogScreenshotTest`, `IconCatalogScreenshotTest`, `SizeCatalogScreenshotTest`, mỗi lớp hai ảnh) không đỏ trong `testDebugUnitTest`, vì task này không so ảnh; chúng chỉ đỏ ở `verifyRoborazziDebug` khi chưa có ảnh chuẩn. Ở commit test, `scripts/check.sh` trên máy tự ghi sáu ảnh này từ khung rỗng: không commit các ảnh đó, xóa chúng trước khi làm tiếp. Ảnh chuẩn chỉ ghi và commit cùng code.

### 4.1. Chạy thử

- **Đã chạy thử:** ngày 2027-01-02, trên bản sao tạm của commit `f7bd35a`, không commit. Bản thử có đủ token, ba thành phần, 16 biểu tượng, ba trang catalog; khác plan ở chỗ ô bo góc cạnh 80 và trang cũ chưa tách file.
- **Lệnh:** xóa mọi thư mục `build/outputs/roborazzi`, trả ảnh chuẩn về bản của commit, rồi `./gradlew --continue :app:verifyRoborazziStagingDebug :feature:loading:verifyRoborazziDebug :core:designsystem:verifyRoborazziDebug :feature:sample:verifyRoborazziDebug :core:ads:verifyRoborazziDebug --rerun`. Chưa chạy `scripts/check.sh` (E dưới 2 nên không bắt buộc).
- **Kết quả:**
  - Test cũ của `:core:designsystem` chỉ đỏ câu 26 dp. Ảnh cũ đổi: đúng ba ảnh ở mục 3.2.
  - `:feature:loading`: đúng sáu ảnh đổi, chỉ ở thanh tiến độ hay nút "Thử lại". `:core:ads` không đổi.
  - `:app` đổi 14 ảnh, `:feature:sample` đổi 8 ảnh, đúng danh sách ở mục 3.2. So từng điểm ảnh: khác biệt chỉ nằm ở chữ của nút. Tên và cỡ nút không đổi.
  - Tách nguyên nhân: đệm 24, không `textAlign` thì 28 test ảnh ad gallery đều qua; đệm 16 và 8, không `textAlign` thì chỉ `AdGalleryScreen_default_small` đổi (`:feature:sample` không đổi); thêm `textAlign = Center` thì có thêm 21 ảnh, chữ một dòng dịch khoảng 1 điểm ảnh.
  - Đã mở `AdGalleryScreen_default_small`: nút "Native full screen" hai dòng trước căn trái, nay căn giữa; cỡ nút giữ nguyên.
  - Đo ở bản sáng: `Secondary` 52 cao, mép trái `#DFE4FF`; `Text` bằng nền; `Focus` `#FFFFFF`; `PrimaryButton` mờ `#DDE1EE`; nền thanh tiến độ `#D0D5E4`; chip 85,7 x 48, hình cao 36. Chữ 200%: nút 58, chip 48, hình 36.
  - Trang nút cao 484, trang biểu tượng 700, trang cỡ 700, khung 891.
  - Đo ở sáng và tối: màu chữ và màu tâm biểu tượng `ic_stop_fill` của ba kiểu `AppButton` bật và của `PrimaryButton` mờ đúng các số ở mục 4. Nút "Thử lại": 84,7 x 52, chữ rộng 52,7.
  - Đối chứng 3, 4, 5 đã thử, số đo ghi cạnh từng đối chứng.
  - Chưa đo: `AppButton` mờ ở bản tối, viền chip, màu của `AppIconButton`, và `primaryButton_longText_isCentered` (mới xem trên ảnh). Các số màu lấy từ bảng màu của thiết kế.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Nhiều phần trong một module, thêm API công khai; module khác chỉ đổi ảnh |
| B. Độ rõ của yêu cầu | 1 | Có bảng số liệu; AI tự quyết màu mờ của ba kiểu nút và biểu tượng thử lại |
| C. Khả năng kiểm chứng tự động | 0 | Cỡ, màu, vùng chạm, ngữ nghĩa và ảnh đều có test |
| D. Ảnh hưởng chéo | 3 | Đổi hình của `ProgressBar`, `PrimaryButton` mà màn khác đang dùng |
| E. Độ mới của kỹ thuật | 1 | Như thành phần đã có; chip có vùng chạm lớn hơn hình là biến thể nhỏ |
| **Tổng** | 7 | **Mức: Cao**, do điểm chặn |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `ProgressBar` (màn chờ), `PrimaryButton` (màn chờ, màn mẫu, hộp thoại mất mạng, ad gallery), `tokens.json`. `:core:ads` không dùng hai thành phần này; `AdsTestTheme` có nút riêng.
- T-001 (cấu hình build, `:core:config`, staging): không trùng file nào với mục 3.2.
- T-002: đã đối chiếu mục 3.2 của hai plan, không trùng file nào. T-002 sửa `SampleScreen.kt` và code của `:app` nhưng không đổi hình của màn nào và không ghi lại ảnh nào; 22 ảnh của `:app` và `:feature:sample` chỉ task này ghi.
- **Nhánh của task này tách từ nhánh chính đã có commit merge của T-002**, để ảnh được ghi trên code cuối của `:app` và `:feature:sample`. T-002 dừng hay đã bị revert thì tách từ nhánh chính mới nhất, sau khi `main-guard` xanh: T-002 không đổi hình nên danh sách 31 ảnh cũ không đổi.
- T-001 và task này merge thứ tự nào cũng được; PR merge sau thì cập nhật nhánh và chạy lại `scripts/check.sh`.
- T-008, T-009, T-010: dùng token, `CatalogPage`, hàm ở `CatalogTestSupport.kt`, nên chạy sau task này. T-008 sửa `PinyinAndHanziCatalog.kt`. T-009, T-010 thêm trang theo quy tắc ba file ở mục 3.1, không sửa hai file test chung và không sửa `tokens.json`, vì task này đã đưa đủ token.
- Đề xuất thứ tự chạy: cùng phiên với T-001, T-002, sau T-002, trước T-008, T-009, T-010.

Thay đổi ở `:core:designsystem` là riêng của thương hiệu app này, không đề xuất về dự án mẫu.

## 7. Điều kiện dừng riêng

Dừng khi gặp một trong các điều sau. Ngoại lệ: ảnh đã lấy từ CI theo mục 3.4, bước 2, mà `scripts/check.sh` trên máy đỏ, hay có vùng lệch thêm do cách vẽ trong ngưỡng ở đó, thì không dừng.

- Ảnh chuẩn ngoài 31 ảnh cũ ở mục 3.2 đổi quá ngưỡng so ảnh, nghĩa là `verifyRoborazzi...` đỏ với ảnh đã có (lệch nhiễu vẽ thì trả ảnh cũ).
- Script so ảnh ở mục 4 không in `31 ảnh cũ đổi, 0 ảnh khác cỡ`: có ảnh khác cỡ, hay số ảnh đổi khác 31.
- Ảnh của `:app` hay `:feature:sample` đổi ở chỗ khác ngoài chữ của một nút `PrimaryButton`.
- Ảnh của `:feature:loading` đổi ở chỗ khác ngoài thanh tiến độ (`progress`) hay nút "Thử lại" (`failed`).
- Ảnh catalog cũ của `:core:designsystem` có khác biệt ngoài lý do ghi ở mục 3.2.
- `pr-check` đỏ vì ảnh mà không thuộc trường hợp ở mục 3.4.

Biểu tượng khớp SVG nguồn không cần xem bằng mắt để quyết định dừng: lệnh chỉ đọc ở mục 3.1 kiểm `pathData` trùng nguyên văn (phải in `16 []`), và `IconsTest` kiểm hình nằm trong khung. Một trong hai đỏ thì sửa file biểu tượng, không phải dừng.

## 8. Câu hỏi cho người duyệt

Năm câu đã được trả lời ở lần rà soát:

1. Đệm ngang của `PrimaryButton` là 24 hay 16? Trả lời: 16, theo thiết kế.
2. `AppButton` mờ ở ba kiểu chưa có trong thiết kế: dùng cùng cặp màu với nút chính mờ? Trả lời: đồng ý.
3. Biểu tượng của nút loa khi thiếu file tiếng: `replay`? Trả lời: đồng ý; loa thiếu file thì đọc là "Thử lại" (T-009 làm).
4. Đưa cả 38 cỡ vào code dù nhiều cỡ chỉ dùng ở lát sau? Trả lời: đồng ý.
5. Giữ `textAlign = TextAlign.Center` cho chữ của `PrimaryButton`, dù 21 ảnh đổi chỉ vì chữ một dòng dịch khoảng 1 điểm ảnh? Trả lời: giữ, để nút hai dòng căn giữa; ghi lại đủ 31 ảnh cũ ở mục 3.2, kèm bước so ảnh ở mục 4.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập bằng agent `reviewer` ngữ cảnh mới: lần đầu 2 chặn (đệm ngang của nút, test màu chữ kiểu `Text`), 4 nên sửa, đều đã sửa; các lần rà phần đổi và rà cả danh sách chạy đều 0 chặn, lần cuối không còn điểm nên sửa.

## 10. Nhật ký thực hiện

### RUN-20270102-01, phiên bản plan 1

- **Kết quả:** đã merge (c3891b1)
- **Nhánh, PR:** `claude/T-007-token-nut-bieu-tuong`, PR #10
- **Đã làm:** token khoảng cách, bán kính, nét, cỡ; `AppButton`, `AppIconButton`, `AppChip`; 16 biểu tượng; sửa `PrimaryButton`, `ProgressBar`; tách trang catalog
- **Test viết trước:** 33 test đỏ đúng lý do ở c9267ab, trước khi viết code (ae3f762); ảnh chuẩn ở 8a1893f
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2572 test, 108 ảnh (31 ảnh cũ ghi lại, 6 ảnh mới, không ảnh nào khác cỡ), `:app:assembleStagingRelease` qua. Lệnh so `pathData` in `16 []`
- **Đối chứng:** cả năm đỏ đúng test: vùng chạm chip cao 36 thay vì 48; `check` không vẽ gì; màu chữ nút `#12152B` thay vì `#2338DB`; nền nút mờ `#D8D9E1` thay vì `#DDE1EE`; chữ chip ở 200% cần 32,3 trong khung 24
- **Lệch so với plan:** không lệch về hành vi. `CatalogTestSupport.kt` có thêm hai hàm phụ `hexOf`, `textLayout`. Một câu khẳng định cũ viết lại đúng mục 3.5 (ADR-0031): `primaryButton_withIcon_showsIconAndText_andClicks`, 26 thành 32
- **Việc còn lại:** khe nhỏ ở chỗ nối của `ProgressBar`, xem lại khi làm `ScoreGauge` (T-010); `AppChip` chưa dùng cho nhãn dài
- **Cần người xem:** sáu ảnh chuẩn mới ở `core/designsystem/src/test/screenshots/`
