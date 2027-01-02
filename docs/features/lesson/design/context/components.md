# THÀNH PHẦN DÙNG CHUNG: PATH VÀ LESSON

Sinh bằng script từ HTML nguồn của bản thiết kế, ngày 2027-01-01. Không sửa tay. File `context/<màn>.md` chỉ ghi tên thành phần, chữ và phần khác ("ghi đè") so với bảng ở đây.

Cách đọc: tên thành phần là tên đề xuất cho code, plan có thể đổi. Trạng thái trong ngoặc vuông là lớp của HTML nguồn. Số theo dp, tên token trong ngoặc tròn. Giá trị của mỗi phần là giá trị gặp nhiều nhất trên các màn. Màu `toneN` là màu của thanh 1 tới 5. Chữ Hán và pinyin ở trạng thái bình thường theo kiểu chữ ghi ở từng thành phần. "Chiếm phần cao còn lại": phần cao thừa của khung dồn vào thành phần đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

## 1. Token của thiết kế chưa có trong code

So `tokens.json` của bản thiết kế với `docs/design-system/tokens.json`: mọi màu (trừ `scrim`), kiểu chữ, pinyin, chữ Hán đã có và trùng giá trị. Còn thiếu:

| Nhóm | Token |
| --- | --- |
| Khoảng cách | `xxs` 2, `smd` 12, `mdl` 20, `xxl` 48 |
| Bán kính | `xs` 4, `sm` 8, `md` 16, `lg` 24, `full` 999 |
| Nét | `hair` 1, `thin` 2, `thick` 4 |
| Cỡ | `goal` 136, `topBar` 56, `navBar` 64, `navPillWidth` 60, `navPillHeight` 32, `touch` 48, `button` 52, `chip` 36, `answer` 56, `audio` 56, `iconSm` 18, `icon` 24, `iconLg` 32, `iconXl` 48, `badge` 28, `progress` 8, `pathRail` 96, `marker` 56, `markerWidth` 72, `markerGlyph` 36, `contourInline` 14, `contourLarge` 24, `contourDisplay` 52, `contourDisplayCompact` 36, `syllableLarge` 72, `record` 80, `recordRing` 112, `waveform` 32, `waveformBar` 4, `blankWidth` 80, `chart` 144, `pad` 280, `flashcard` 320, `toggleWidth` 52, `toggleHeight` 32, `toggleThumb` 24, `sheetHandle` 32, `keyRow` 52 |
| Màu | `scrim` #12152B độ mờ 0,6 (sáng), #05070F độ mờ 0,7 (tối) |
| Phông | Noto Sans SC cho chữ Hán (ADR-1007); code đang dùng phông của máy |

Thành phần đã có trong `:core:designsystem` nhưng khác thiết kế, phải đổi ở core:

- `ProgressBar`: nền đang là `surfaceVariant`, thiết kế là `outlineVariant`. Chiều cao cố định 8; `ScoreGauge` cần 12 (smd), nên thêm tham số chiều cao.
- `PrimaryButton`: biểu tượng đang 18, thiết kế là 24. Nút mờ đang dùng màu mặc định của Material 3, thiết kế là nền `surfaceContainerHighest`, chữ và biểu tượng `onSurfaceVariant`.

## 2. Hình vẽ cần số liệu riêng

Đường thanh vẽ bằng nét tròn đầu, không tô; thanh 5 là chấm tô đặc. Màu mặc định `toneNLine`; trên nền `focus` là `toneNOnFocus`.

| Thanh | Dạng rộng, khung 120 x 46, nét 15 | Dạng ô, khung 40 x 30, nét 6 (một thanh) hay 7 (nhiều thanh) |
| --- | --- | --- |
| 1 | `M10 12H110` | `M7 7H33` |
| 2 | `M10 38L110 8` | `M8 23L32 6` |
| 3 | `M10 14C34 45 76 45 110 8` | `M6 9C11 29 24 29 34 5` |
| 4 | `M10 8L110 38` | `M8 6L32 23` |
| 5 (nhẹ) | chấm tròn tâm 60,30 bán kính 9 | chấm tròn tâm 20,16 bán kính 5 |

- Bề rộng đường thanh giữ tỷ lệ khung 120 x 46 theo chiều cao, không kéo giãn: cao 52 rộng 135,7; cao 36 rộng 93,9; cao 24 rộng 62,6. Dạng ô giữ tỷ lệ 40 x 30.
- Ô mốc của bài: 1 tới 3 thanh xếp một hàng, 4 thanh xếp lưới 2 x 2, màu theo chữ của ô. Hình cao 36, rộng tối đa 80% ô. Nền ô đã xong là `tone{N}Container` theo thanh của âm tiết đầu, kể cả từ nhiều âm tiết; các thanh sau chỉ hiện ở đường vẽ.
- Đường nối các mốc: rộng 4, giữa cột 96, chạy từ mép trên tới mép dưới dòng, nằm sau mốc; `primary` ở phía đã xong, `outline` ở phía chưa xong, `onFocusVariant` trong thẻ bài đang học. Mốc đầu không có đoạn trên, mốc cuối không có đoạn dưới.
- Vòng chờ chấm: cung 90 độ, khung 112, bán kính 50, nét 6, `primary`.
- Ô viết chữ: khung 1024, lưới ngang, dọc, hai đường chéo nét đứt 18/18 rộng 5 `outlineVariant`; chữ mờ `outline`, nét đã viết `onSurface`, nét đang hướng dẫn `primary`, nét sai `error`. Hình nét lấy từ dữ liệu nét của nội dung, không nằm trong gói này.
- Mọi biểu tượng là Material Symbols Rounded (Apache 2.0), tên ghi sau chữ "icon"; hậu tố `_fill` là bản tô đặc.

## 3. Trạng thái không màn nào vẽ nhưng nguồn có kiểu

`WordTile`, `PairCard`, `BlankSlot` ở trạng thái `selected`, `correct`, `wrong` dùng cùng nền, viền, màu chữ với `AnswerOption` cùng trạng thái; đúng, sai kèm biểu tượng `check`, `close`. `BlankSlot` đã điền: viền 2 `outline`, nền `surface`. `WordTile` đã dùng giữ chỗ: nền, viền và chữ đều `surfaceVariant`. Phím tắt của `PinyinKeyboard`: nền `surfaceVariant`, chữ `onSurfaceVariant`.

## 4. Các thành phần

### LessonTopBar

Thanh đầu bài học: thoát, tiến độ, số câu, nút pinyin. Lớp trong HTML nguồn: `topbar`. Dùng ở 1 màn lộ trình, 50 màn bài học.

Cỡ theo token: `size.topBar` 56.

- **mặc định**:
  - gốc: rộng 411, cao 56, đệm trên 0, phải 16 (md), dưới 0, trái 4 (xs), xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
  - `count`: cao 16, lề ngoài dọc 0, ngang 8 (sm), chữ labelMedium, màu chữ onSurfaceVariant
  - `touch`: rộng 86, cao 48, căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, rộng tối thiểu 48

### TopBar

Thanh đầu: nút đóng hay quay lại, tiến độ hoặc tiêu đề, phần bên phải. Lớp trong HTML nguồn: `topbar`. Dùng ở 1 màn lộ trình, 5 màn bài học.

Cỡ theo token: `size.topBar` 56.

- **mặc định**:
  - gốc: rộng 411, cao 56, đệm trên 0, phải 16 (md), dưới 0, trái 4 (xs), xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
  - `grow`: chữ titleLarge, màu chữ onBackground

### HomeTopBar

Thanh đầu trang học: chuỗi ngày, mục tiêu ngày. Lớp trong HTML nguồn: `homebar`. Dùng ở 7 màn lộ trình, 0 màn bài học.

Cỡ theo token: `size.topBar` 56.

- **mặc định**:
  - gốc: rộng 411, cao 56, đệm dọc 0, ngang 16 (md), xếp ngang, căn trục chính hai đầu, trục phụ giữa
  - `streak`: rộng 85, cao 48, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onBackground
  - `streak > icon`: rộng 24, cao 24, màu onBackground
  - `goal`: rộng 136, cao 28, xếp dọc, cách 4 (xs)
  - `goal > span`: rộng 136, cao 16, chữ labelMedium, màu chữ onBackground

### BottomNav

Bốn tab dưới. Lớp trong HTML nguồn: `nav`. Dùng ở 7 màn lộ trình, 0 màn bài học.

Cỡ theo token: `size.navBar` 64, `size.gestureBar` 24, `size.navPillWidth` 60, `size.navPillHeight` 32.

- **mặc định**:
  - gốc: rộng 411, cao 88, nền surface, viền trên 1 (hair) outlineVariant, đệm trên 0, phải 0, dưới 24 (lg), trái 0, xếp ngang
  - `on`: rộng 103, cao 63, xếp dọc, cách 2 (xxs), căn trục chính giữa, trục phụ giữa, chữ labelMedium, màu chữ primary
  - `on > span`: rộng 60, cao 32, nền primary, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `on > span > icon`: rộng 24, cao 24, màu onPrimary
  - `div`: rộng 103, cao 63, xếp dọc, cách 2 (xxs), căn trục chính giữa, trục phụ giữa, chữ labelMedium, màu chữ onSurfaceVariant
  - `div > span`: rộng 60, cao 32, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `div > span > icon`: rộng 24, cao 24, màu onSurfaceVariant

### AppButton

Nút. Lớp trong HTML nguồn: `button`. Dùng ở 10 màn lộ trình, 60 màn bài học.

Cỡ theo token: `size.button` 52.

- **[primary]**:
  - gốc: cao 52, nền primary, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), căn trục chính giữa, trục phụ giữa, cao tối thiểu 52, chữ labelLarge, màu chữ onPrimary
  - `icon`: rộng 24, cao 24, màu onPrimary
- **[text]** (phần khác so với [primary]):
  - gốc: màu chữ primary, không nền
- **[secondary]** (phần khác so với [primary]):
  - gốc: nền primaryContainer, màu chữ onPrimaryContainer
  - `icon`: màu onPrimaryContainer
- **[primary disabled]** (phần khác so với [primary]):
  - gốc: nền surfaceContainerHighest, màu chữ onSurfaceVariant
- **[focus]** (phần khác so với [primary]):
  - gốc: nền focusAction, lề ngoài trên 12 (smd), phải 0, dưới 0, trái 0, màu chữ onFocusAction
- **[text hug]** (phần khác so với [primary]):
  - gốc: màu chữ primary, không nền
  - `icon`: màu primary
- **[secondary hug]** (phần khác so với [primary]):
  - gốc: nền primaryContainer, màu chữ onPrimaryContainer
- **[primary hug]** (phần khác so với [primary]):
  - gốc: lề ngoài trên 16 (md), phải 0, dưới 0, trái 0
- Nhấn: ripple mặc định của Material, áp cho mọi phần chạm được; thiết kế không vẽ trạng thái nhấn.

### AppIconButton

Nút chỉ có biểu tượng. Lớp trong HTML nguồn: `iconbutton`. Dùng ở 2 màn lộ trình, 55 màn bài học.

Cỡ theo token: `size.touch` 48.

- **mặc định**:
  - gốc: rộng 48, cao 48, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
  - `icon`: rộng 24, cao 24, màu onBackground
- Nút cờ (báo lỗi câu): `icon` màu onSurfaceVariant.

### AppChip

Chip, gồm nút bật tắt pinyin; vùng chạm 48 bọc ngoài. Lớp trong HTML nguồn: `chip`. Dùng ở 1 màn lộ trình, 47 màn bài học.

Cỡ theo token: `size.chip` 36.

- **[on]**:
  - gốc: cao 36, nền primaryContainer, viền 1 (hair) primaryContainer, bo góc tròn hết, đệm dọc 0, ngang 12 (smd), xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ onPrimaryContainer
  - `icon.sm`: rộng 18, cao 18, màu onPrimaryContainer
- **mặc định** (phần khác so với [on]):
  - gốc: viền 1 (hair) outline, màu chữ onSurface, không nền
  - `icon.sm`: màu onSurface

### ProgressBar

Thanh tiến độ. Lớp trong HTML nguồn: `progress`. Dùng ở 7 màn lộ trình, 52 màn bài học.

Cỡ theo token: `size.progress` 8.

- **mặc định**:
  - gốc: nền outlineVariant, bo góc tròn hết
  - `i`: nền primary, bo góc tròn hết

### SegmentedProgress

Tiến độ chia đoạn theo bài. Lớp trong HTML nguồn: `segments`. Dùng ở 5 màn lộ trình, 0 màn bài học.

Cỡ theo token: `size.progress` 8.

- **mặc định**:
  - gốc: rộng 379, cao 20, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, cao tối thiểu 20
  - `on`: rộng 61, cao 8, nền primary, bo góc tròn hết
  - `i`: rộng 61, cao 8, nền outlineVariant, bo góc tròn hết
  - `span`: cao 16, lề ngoài trên 0, phải 0, dưới 0, trái 8 (sm), chữ labelMedium, màu chữ onSurfaceVariant

### ToneWord

Chữ Hán kèm pinyin và đường thanh. Lớp trong HTML nguồn: `word`. Dùng ở 1 màn lộ trình, 38 màn bài học.

Cỡ theo token: `size.contourLarge` 24, `size.syllableLarge` 72, `size.contourDisplay` 52.

- **[large]**:
  - gốc: xếp ngang, cách 8 (sm)
  - `syl`: xếp dọc, căn trục chính đầu, trục phụ giữa, rộng tối thiểu 72
  - `syl > contour`: màu toneNLine
  - `syl > p.tN`: chữ pinyinMedium, màu chữ toneN
  - `syl > h`: chữ hanziLarge, màu chữ onBackground
- **[display]** (phần khác so với [large]):
  - gốc: cách 16 (md)
  - `syl`: không rộng tối thiểu
  - `syl > p.tN`: chữ pinyinLarge
  - `syl > h`: chữ hanziDisplay
- **[small]** (phần khác so với [large]):
  - gốc: cách 4 (xs)
  - `syl`: rộng tối thiểu 32
  - `syl > p.tN`: chữ labelSmall
  - `syl > h`: chữ hanziSmall
- **[run medium]** (phần khác so với [large]):
  - gốc: cách 4 (xs)
  - `syl.said`: rộng 28, cao 60, xếp dọc, căn trục chính đầu, trục phụ giữa
  - `syl.said > p.tN`: cao 20, chữ pinyinSmall, màu chữ toneN
  - `syl.said > h`: rộng 28, cao 40, viền dưới 4 (thick) primary, chữ hanziMedium, màu chữ primary
  - `syl`: không rộng tối thiểu
  - `syl > p.tN`: chữ pinyinSmall
  - `syl > h`: viền dưới 4 (thick) outlineVariant, chữ hanziMedium, màu chữ onSurfaceVariant
- **Ẩn pinyin** (`showPinyin = false` của `ToneWord` trong `:core:designsystem`): bỏ cả pinyin lẫn đường thanh, không chừa chỗ cho chúng. Không âm tiết nào có bề rộng tối thiểu; khoảng cách giữa hai âm tiết là 0, riêng hai cỡ lớn và gọn của [display] (`Display`, `DisplayCompact`) giữ 16 (md). Từ 东西 khi đó, rộng x cao: `Display` 288 x 144, `DisplayCompact` 192 x 96, `Large` 112 x 64, `Medium` 56 x 36, `Small` 40 x 28. Đang hiện pinyin mà một âm tiết không rõ cách đọc thì chỉ âm tiết đó mất pinyin và đường thanh, còn bề rộng tối thiểu và khoảng cách giữ nguyên.
- Bề rộng của [display] theo số chữ, đo với pinyin dài nhất ("zhuāng"), chữ hệ thống 100%. Quy tắc chọn cỡ ở README của bài học, mục 6:

| Cỡ | Chữ Hán, pinyin, đường thanh | Cách giữa hai chữ | 1 chữ | 2 chữ | 3 chữ | 4 chữ | Cao |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Lớn | `hanziDisplay`, `pinyinLarge`, cao 52 | 16 (md) | 136 | 288 | 440 | 592 | 236 |
| Gọn | `hanziDisplayCompact`, `pinyinMedium`, cao 36 | 16 (md) | 94 | 204 | 314 | 424 | 160 |
| Nhỏ, tức [large] | `hanziLarge`, `pinyinMedium`, cao 24 | 8 (sm) | 72 | 152 | 232 | 312 | 116 |

  Chữ hệ thống 200%: Compose phóng chữ không tuyến tính trên mọi bản Android, đường thanh giữ nguyên dp. Số ước tính từ bảng 2.0 của `FontScaleConverterFactory` trong SDK 36, mới có số 294 (lớn, 2 chữ) được test đo: 20sp thành 34dp, 32sp khoảng 40dp, 56sp khoảng 61dp, 88sp khoảng 89dp, từ 100sp giữ nguyên. Bề rộng 1, 2, 3 chữ: lớn khoảng 139, 294, 449; gọn khoảng 119, 254, 389; nhỏ khoảng 119, 246, 373. Ở cả ba cỡ, pinyin rộng hơn chữ Hán nên quyết định bề rộng.

  Hàng có `AudioButton` còn bề rộng khung trừ 32 lề, trừ 56 nút và 8 khoảng cách: 315 ở khung 411, 264 ở khung 360.

### PinyinText

Pinyin trong dòng, mỗi âm tiết một màu thanh. Lớp trong HTML nguồn: `pin`. Dùng ở 6 màn lộ trình, 18 màn bài học.

- **mặc định**:
  - `tN`: chữ pinyinSmall, màu chữ toneN

### AnswerOption

Một lựa chọn trả lời. Lớp trong HTML nguồn: `answer`. Dùng ở 1 màn lộ trình, 11 màn bài học.

Cỡ theo token: `size.answer` 56.

- **[default]**:
  - gốc: nền surface, viền 1 (hair) outline, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), căn trục chính hai đầu, trục phụ giữa, cao tối thiểu 56
  - `span`: chữ titleSmall, màu chữ onSurface
  - `span > opt-pin`: rộng 67, cao 30, chữ headlineSmall, màu chữ onSurface
- **[correct]** (phần khác so với [default]):
  - gốc: nền successContainer, viền 2 (thin) success, xếp ngang, cách 12 (smd)
  - `span`: màu chữ onSuccessContainer
  - `mark`: cao 24, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ onSuccessContainer
  - `mark > icon`: rộng 24, cao 24, màu onSuccessContainer
- **[faded]** (phần khác so với [default]):
  - gốc: nền surfaceVariant, viền 1 (hair) surfaceVariant
  - `span`: màu chữ onSurfaceVariant
- **[wrong]** (phần khác so với [default]):
  - gốc: nền errorContainer, viền 2 (thin) error, xếp ngang, cách 12 (smd)
  - `span`: màu chữ onErrorContainer
  - `mark`: rộng 90, cao 24, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ onErrorContainer
  - `mark > icon`: rộng 24, cao 24, màu onErrorContainer
- **[selected]** (phần khác so với [default]):
  - gốc: nền primaryContainer, viền 2 (thin) primary
  - `span`: màu chữ onPrimaryContainer
- **[big]** (phần khác so với [default]):
  - gốc: đệm dọc 16 (md), ngang 8 (sm), căn trục chính giữa, trục phụ giữa
  - `span`: không chữ, không màu chữ
  - `span > i`: rộng 56, cao 28, chữ pinyinMedium, màu chữ onSurface
  - `span > b`: rộng 56, cao 64, chữ hanziLarge, màu chữ onSurface
  - `span > small`: cao 21, chữ bodyLarge, màu chữ onSurfaceVariant

### WordTile

Mảnh từ để xếp hay chọn. Lớp trong HTML nguồn: `tile`. Dùng ở 0 màn lộ trình, 3 màn bài học.

Cỡ theo token: `size.touch` 48, `size.markerWidth` 72.

- **[default]**:
  - gốc: nền surface, viền 1 (hair) outline, bo góc 16 (md), đệm dọc 12 (smd), ngang 4 (xs), xếp dọc, căn trục chính giữa, trục phụ giữa, cao tối thiểu 80, rộng tối thiểu 72
  - `p`: cao 20, chữ pinyinSmall, màu chữ onSurfaceVariant
  - `span`: cao 48, chữ hanziLarge chỉnh thành 40/48, đậm 900, màu chữ onSurface

### AnswerLine

Hàng đặt các mảnh đã chọn. Lớp trong HTML nguồn: `answerline`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.answer` 56, `size.syllableLarge` 72.

- **mặc định**:
  - gốc: viền dưới 2 (thin) outline, đệm trên 0, phải 0, dưới 8 (sm), trái 0, cao tối thiểu 88

### BlankSlot

Chỗ trống trong câu. Lớp trong HTML nguồn: `blank`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.blankWidth` 80, `size.touch` 48.

- **[active]**:
  - gốc: nền primaryContainer, viền 2 (thin) primary, bo góc 8 (sm), đệm dọc 0, ngang 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, rộng tối thiểu 80

### PairCard

Một thẻ trong câu ghép cặp. Lớp trong HTML nguồn: `pair`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.answer` 56.

- **[default]**:
  - gốc: rộng 186, cao 127, nền surface, viền 1 (hair) outline, bo góc 16 (md), đệm dọc 4 (xs), ngang 12 (smd), căn trục chính giữa, trục phụ giữa, cao tối thiểu 56
  - `span > p`: cao 18, chữ pinyinSmall, màu chữ onSurfaceVariant
  - `span > h`: cao 40, chữ hanziMedium, màu chữ onSurface

### AudioButton

Nút nghe. Lớp trong HTML nguồn: `audio`. Dùng ở 1 màn lộ trình, 40 màn bài học.

Cỡ theo token: `size.audio` 56, `size.pad` 280.

- **mặc định**:
  - gốc: nền primaryContainer, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `icon`: rộng 24, cao 24, màu onPrimaryContainer
  - `icon.xl`: màu onPrimaryContainer
- **[playing]** (phần khác so với mặc định):
  - gốc: nền primary
  - `icon`: màu onPrimary

### AudioRow

Hàng nghe: nút, sóng âm, nghe chậm. Lớp trong HTML nguồn: `audiorow`. Dùng ở 0 màn lộ trình, 4 màn bài học.

- **mặc định**:
  - gốc: nền surface, bo góc 16 (md), đệm 8 (sm), xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
  - `count`: chữ labelMedium, màu chữ onSurfaceVariant

### Waveform

Sóng âm tĩnh, phần đã phát đổi màu. Lớp trong HTML nguồn: `wave`. Dùng ở 0 màn lộ trình, 12 màn bài học.

Cỡ theo token: `size.waveform` 32, `size.waveformBar` 4.

- **mặc định**:
  - gốc: cao 32, xếp ngang, căn trục chính hai đầu, trục phụ giữa
  - `i`: rộng 4, nền outline, bo góc tròn hết
  - `on`: rộng 4, nền primary, bo góc tròn hết
- Chiều cao 24 vạch, theo % của 32, từ trái sang, căn giữa dọc: 30, 55, 80, 45, 95, 70, 40, 60, 100, 75, 50, 85, 35, 65, 90, 45, 70, 30, 55, 80, 40, 60, 35, 50. Hàng có nhãn dùng 16 vạch đầu. Số vạch đã phát = phần đã phát x số vạch.

### BottomSheetPanel

Bảng đáy: phản hồi đúng sai (ghim đáy) hoặc bảng nổi trên lớp phủ. Lớp trong HTML nguồn: `sheet`. Dùng ở 3 màn lộ trình, 5 màn bài học.

Cỡ theo token: `size.sheetHandle` 32.

- **mặc định**:
  - gốc: rộng 411, nền surface, bo góc hai góc trên 24 (lg), đệm trên 20 (mdl), phải 16 (md), dưới 40 (ngoài thang), trái 16 (md), xếp dọc, cách 16 (md)
  - `handle`: rộng 32, cao 4, nền outline, bo góc tròn hết, lề ngoài trên -8 (sm), phải 0, dưới 0, trái 0
  - `title`: rộng 379, căn trục chính đầu, trục phụ giữa, chữ titleLarge, màu chữ onSurface
  - `body`: rộng 379, xếp dọc, cách 12 (smd)
  - `body > p`: rộng 379, cao 20, chữ bodyMedium, màu chữ onSurface
  - `body > col.gap-smd`: xếp dọc, cách 12 (smd)
  - `body > mean`: chữ headlineSmall, màu chữ onSurface
- **[feedback-wrong-final]** (phần khác so với mặc định):
  - gốc: đệm trên 20 (mdl), phải 16 (md), dưới 8 (sm), trái 16 (md)
  - `title`: lề ngoài trên 0, phải -12 (smd), dưới 0, trái 0, xếp ngang, cách 8 (sm), không chữ, không màu chữ
  - `title > span`: rộng 282, cao 28, chữ titleLarge, màu chữ onSurface
  - `body > p > zh`: rộng 16, cao 24, chữ hanziInline, màu chữ onSurface
- **[feedback-correct]** (phần khác so với mặc định):
  - gốc: đệm trên 20 (mdl), phải 16 (md), dưới 8 (sm), trái 16 (md)
  - `title`: lề ngoài trên 0, phải -12 (smd), dưới 0, trái 0, xếp ngang, cách 8 (sm), không chữ, không màu chữ
  - `title > span`: rộng 56, cao 28, chữ titleLarge, màu chữ onSurface
  - `body > p > zh`: rộng 16, cao 24, chữ hanziInline, màu chữ onSurface
- **[feedback-wrong-first]** (phần khác so với mặc định):
  - gốc: đệm trên 20 (mdl), phải 16 (md), dưới 8 (sm), trái 16 (md)
  - `title`: lề ngoài trên 0, phải -12 (smd), dưới 0, trái 0, xếp ngang, cách 8 (sm), không chữ, không màu chữ
  - `title > span`: chữ titleLarge, màu chữ onSurface
  - `body`: không xếp, không cách

### StatusBadge

Dấu tròn đúng, sai. Lớp trong HTML nguồn: `badge`. Dùng ở 0 màn lộ trình, 4 màn bài học.

Cỡ theo token: `size.badge` 28.

- **[bad]**:
  - gốc: rộng 28, cao 28, nền error, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
  - `icon`: rộng 20, cao 20, màu onError
- **[good]** (phần khác so với [bad]):
  - gốc: nền success
  - `icon`: màu onSuccess

### HanVietNote

Khối Hán Việt. Lớp trong HTML nguồn: `hanviet`. Dùng ở 0 màn lộ trình, 5 màn bài học.

- **[differs]**:
  - gốc: rộng 379, cao 102, nền primaryContainer, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), xếp dọc, cách 4 (xs)
  - `k`: rộng 347, cao 18, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ onPrimaryContainer
  - `k > icon.sm`: rộng 18, cao 18, màu onPrimaryContainer
  - `span`: rộng 347, cao 56, chữ titleLarge, màu chữ onSurface
  - `span > no`: cao 28, chữ titleLarge, màu chữ onErrorContainer
  - `span > yes`: cao 28, chữ titleLarge, màu chữ onSuccessContainer
- Câu có hai tham số màu riêng, kể cả dấu ngoặc kép: âm Hán Việt (`no`) onErrorContainer, nghĩa đúng (`yes`) onSuccessContainer. Tham số là đoạn chữ có kiểu, không nối chuỗi thường.

### StageHeader

Đầu chặng: khóa, tên chặng, tiến độ. Lớp trong HTML nguồn: `stagehead`. Dùng ở 5 màn lộ trình, 0 màn bài học.

- **mặc định**:
  - gốc: rộng 411, cao 96, đệm trên 4 (xs), phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc
  - `p`: rộng 379, cao 20, chữ bodyMedium, màu chữ onSurfaceVariant
  - `h1`: rộng 379, cao 36, chữ headlineMedium, màu chữ onBackground

### Milestone

Một bài trên lộ trình. Lớp trong HTML nguồn: `ms`. Dùng ở 6 màn lộ trình, 0 màn bài học.

Cỡ theo token: `size.pathRail` 96, `size.touch` 48, `size.markerWidth` 72, `size.marker` 56.

- **[locked]**:
  - gốc: rộng 411, đệm trên 0, phải 16 (md), dưới 0, trái 4 (xs), lưới 96 / 295, cao tối thiểu 48
  - `rail.in-todo.out-todo`: rộng 96, cao 88, căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-todo > marker.tone2`: rộng 72, cao 56, nền surface, viền 2 (thin) outline, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-todo > marker.tone2 > svg`: cao 36, màu outline
  - `info`: rộng 295, đệm dọc 12 (smd), ngang 0, xếp dọc, căn trục chính giữa, trục phụ giãn
  - `info > k`: rộng 295, cao 20, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `info > k > zh`: cao 20, chữ hanziInline, màu chữ onSurfaceVariant
  - `info > k > span`: cao 20, chữ pinyinSmall, màu chữ onSurfaceVariant
  - `info > h2`: rộng 295, cao 24, chữ titleMedium, màu chữ onSurfaceVariant
  - `info > m`: rộng 295, cao 20, xếp ngang, cách 4 (xs)
  - `info > m > icon.sm`: rộng 18, cao 18, màu onSurfaceVariant
  - `info > m > span`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant
  - `rail.in-none.out-todo`: rộng 96, căn trục chính giữa, trục phụ giữa
  - `rail.in-none.out-todo > marker.tone1`: rộng 72, cao 56, nền surface, viền 2 (thin) outline, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-none.out-todo > marker.tone1 > svg`: rộng 48, cao 36, màu outline
  - `rail.in-todo.out-none`: rộng 96, căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-none > marker.tone4`: rộng 72, cao 56, nền surface, viền 2 (thin) outline, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-none > marker.tone4 > svg`: rộng 48, cao 36, màu outline
  - `rail.in-todo.out-todo > marker.tone1`: nền surface, viền 2 (thin) outline, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-todo > marker.tone1 > svg`: màu outline
  - `rail.in-todo.out-todo > marker.tone3`: nền surface, viền 2 (thin) outline, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-todo > marker.tone3 > svg`: màu outline
  - `rail.in-todo.out-none > marker.tone1`: nền surface, viền 2 (thin) outline, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-todo.out-none > marker.tone1 > svg`: màu outline
- **[done]** (phần khác so với [locked]):
  - `rail.in-none.out-done`: rộng 96, cao 80, căn trục chính giữa, trục phụ giữa
  - `rail.in-none.out-done > marker.tone2`: rộng 72, cao 56, nền tone2Container, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-none.out-done > marker.tone2 > svg`: rộng 58, cao 36, màu onToneContainer
  - `info`: đệm dọc 8 (sm), ngang 0
  - `info > k > zh`: màu chữ onBackground
  - `info > h2`: màu chữ onBackground
  - `info > m > icon.sm`: màu success
  - `info > m > span`: màu chữ success
  - `rail.in-done.out-done`: rộng 96, cao 80, căn trục chính giữa, trục phụ giữa
  - `rail.in-done.out-done > marker.tone3`: rộng 72, cao 56, nền tone3Container, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-done.out-done > marker.tone3 > svg`: rộng 58, cao 36, màu onToneContainer
- **[current]** (phần khác so với [locked]):
  - gốc: nền focus
  - `rail.in-done.out-todo`: rộng 96, cao 160, căn trục chính giữa, trục phụ giữa
  - `rail.in-done.out-todo > marker.tone1`: rộng 72, cao 56, nền focusAction, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `rail.in-done.out-todo > marker.tone1 > svg`: rộng 58, cao 36, màu onFocusAction
  - `info`: đệm dọc 16 (md), ngang 0
  - `info > k > zh`: màu chữ onFocus
  - `info > h2`: màu chữ onFocus
  - `info > m`: không xếp, không cách
  - `info > m > span`: màu chữ onFocusVariant
- **[exam]** (phần khác so với [locked]):
  - `rail.in-todo.out-none > marker.tone1`: viền 2 (thin) primary
  - `rail.in-todo.out-none > marker.tone1 > svg`: màu toneNLine
  - `info > h2`: xếp ngang, căn trục chính hai đầu, trục phụ giữa, màu chữ primary
  - `info > h2 > icon`: rộng 24, cao 24, màu primary
  - `info > m`: không xếp, không cách
- **[available]** (phần khác so với [locked]):
  - `rail.in-none.out-todo > marker.tone1`: viền 2 (thin) primary
  - `rail.in-none.out-todo > marker.tone1 > svg`: màu primary
  - `info > k > zh`: màu chữ onBackground
  - `info > h2`: màu chữ onBackground
  - `info > m`: không xếp, không cách
- Nền `marker` của [done] là `tone{N}Container` theo thanh của âm tiết đầu.

### StagePeek

Chặng kế tiếp đang khóa. Lớp trong HTML nguồn: `stagepeek`. Dùng ở 4 màn lộ trình, 0 màn bài học.

Cỡ theo token: `size.topBar` 56, `size.pathRail` 96, `size.touch` 48.

- **[full]**:
  - gốc: rộng 411, cao 204, nền surfaceVariant, đệm trên 12 (smd), phải 0, dưới 8 (sm), trái 0, xếp dọc, căn trục chính hai đầu, trục phụ giãn, chiếm phần cao còn lại, phần đầu ở trên, phần cuối ở đáy, cao tối thiểu 64
  - `top`: rộng 411, cao 48, đệm trên 0, phải 16 (md), dưới 0, trái 100 (ngoài thang), xếp ngang, căn trục chính hai đầu, trục phụ giãn, cao tối thiểu 48
  - `top > span`: rộng 135, cao 44, chữ bodyMedium, màu chữ onSurfaceVariant
  - `top > span > b`: rộng 135, cao 24, chữ titleMedium, màu chữ onSurfaceVariant
  - `top > icon`: rộng 24, cao 24, màu onSurfaceVariant
  - `path`: rộng 411, cao 136

### RecordButton

Nút ghi âm và lời bên dưới. Lớp trong HTML nguồn: `record`. Dùng ở 0 màn lộ trình, 10 màn bài học.

Cỡ theo token: `size.recordRing` 112, `size.record` 80.

- **[idle]**:
  - gốc: rộng 379, xếp dọc, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `ring`: rộng 112, cao 112, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
  - `ring > disc`: rộng 80, cao 80, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
  - `ring > disc > icon.lg`: rộng 32, cao 32, màu onPrimary
  - `span`: chữ titleSmall, màu chữ onBackground
  - `span > small`: cao 18, chữ bodyMedium, màu chữ onSurfaceVariant
- **[wait]** (phần khác so với [idle]):
  - `ring > disc`: nền surfaceContainerHighest
  - `ring > disc > icon.lg`: màu onSurfaceVariant
- **[recording]** (phần khác so với [idle]):
  - `ring`: nền primaryContainer
- **[scoring]** (phần khác so với [idle]):
  - `ring`: xếp ngang
  - `ring > spin`: màu primary
  - `ring > disc`: nền surfaceVariant
  - `ring > disc > icon.lg`: màu onSurfaceVariant

### AppDialog

Hộp thoại. Lớp trong HTML nguồn: `dialog`. Dùng ở 0 màn lộ trình, 5 màn bài học.

- **mặc định**:
  - gốc: rộng 363, nền surface, bo góc 24 (lg), đệm trên 24 (lg), phải 24 (lg), dưới 8 (sm), trái 24 (lg), xếp dọc, cách 8 (sm)
  - `h2`: rộng 315, cao 28, chữ titleLarge, màu chữ onSurface
  - `p`: rộng 315, chữ bodyLarge, màu chữ onSurfaceVariant
  - `col.gap-xs`: rộng 315, cao 108, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, xếp dọc, cách 4 (xs)

### PinyinField

Ô gõ pinyin. Lớp trong HTML nguồn: `field`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.answer` 56.

- **[focused]**:
  - gốc: xếp dọc, cách 4 (xs)
  - `label`: chữ labelMedium, màu chữ primary
  - `box`: nền surface, viền 2 (thin) primary, bo góc 16 (md), đệm dọc 0, ngang 16 (md), xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa, cao tối thiểu 56
  - `box > hint`: chữ bodyLarge, màu chữ onSurfaceVariant
  - `box > caret`: nền primary, lề ngoài trên 0, phải -8 (sm), dưới 0, trái 0

### PinyinKeyboard

Bàn phím pinyin của app. Lớp trong HTML nguồn: `keyboard`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.keyRow` 52, `size.contourLarge` 24.

- **[dock]**:
  - gốc: nền surfaceContainerHighest
  - `go`: nền background, đệm dọc 8 (sm), ngang 16 (md)
- **mặc định** (phần khác so với [dock]):
  - gốc: đệm dọc 8 (sm), ngang 4 (xs)
  - `keys`: rộng 403, cao 52, xếp ngang

### PinyinKey

Một phím. Lớp trong HTML nguồn: `key`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.keyRow` 52, `size.contourLarge` 24.

- **[vowel]**:
  - gốc: rộng 58, cao 52, đệm 2 (xxs)
  - `span`: rộng 54, cao 48, nền primaryContainer, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, chữ pinyinMedium, màu chữ onPrimaryContainer
- **[util]** (phần khác so với [vowel]):
  - `span`: không nền, không chữ, không màu chữ
  - `span > icon`: màu onSurface
- **mặc định** (phần khác so với [vowel]):
  - `span`: nền surface, màu chữ onSurface
  - `span > contour`: rộng 32, cao 24, màu toneNLine

### WritingPad

Ô viết chữ và lời bên dưới. Lớp trong HTML nguồn: `writing`. Dùng ở 0 màn lộ trình, 6 màn bài học.

Cỡ theo token: `size.pad` 280, `size.touch` 48.

- **mặc định**:
  - gốc: rộng 379, cao 384, xếp dọc, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `pad`: rộng 328, cao 328, nền surface, viền 2 (thin) outline, bo góc 16 (md)
  - `pad > svg`: rộng 324, cao 324, màu theo từng nét: outlineVariant, outline, onSurface, primary, surface, onPrimary
  - `p`: rộng 328, cao 48, cao tối thiểu 48
  - `p > span`: cao 44, chữ titleSmall, màu chữ onBackground
  - `p > span > small`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant
- **[wrongstroke]** (phần khác so với mặc định):
  - `pad`: viền 2 (thin) error
  - `pad > svg`: màu theo từng nét: outlineVariant, outline, onSurface, error, primary, onPrimary
  - `bad`: rộng 328, cao 48, xếp ngang, cách 8 (sm), cao tối thiểu 48
  - `bad > icon`: rộng 24, cao 24, màu error
  - `bad > span`: cao 44, chữ titleSmall, màu chữ error
  - `bad > span > small`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant

### StateMessage

Trạng thái lỗi hay trống. Lớp trong HTML nguồn: `state`. Dùng ở 1 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.record` 80, `size.contourLarge` 24.

- **[bad]**:
  - gốc: rộng 411, đệm dọc 32 (xl), ngang 24 (lg), xếp dọc, cách 8 (sm), căn trục chính giữa, trục phụ giữa
  - `art`: rộng 80, cao 80, nền errorContainer, bo góc 24 (lg), lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, căn trục chính giữa, trục phụ giữa
  - `art > icon.lg`: rộng 32, cao 32, màu onErrorContainer
  - `h2`: cao 28, chữ titleLarge, màu chữ onBackground
  - `p`: rộng 350, cao 24, chữ bodyLarge, màu chữ onSurfaceVariant

### Skeleton

Khối khung chờ. Lớp trong HTML nguồn: `skel`. Dùng ở 1 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.marker` 56, `size.markerWidth` 72, `size.contourDisplay` 52, `size.answer` 56.

- **mặc định**:
  - gốc: cao 16, nền surfaceContainerHighest, bo góc 8 (sm)
- **[title]:** như mặc định.
- **[marker]** (phần khác so với mặc định):
  - gốc: bo góc 16 (md)
- **[line]** (phần khác so với mặc định):
  - gốc: lề ngoài trên 4 (xs), phải 0, dưới 0, trái 0
- **[asked]** (phần khác so với mặc định):
  - gốc: bo góc 24 (lg)
- **[choice]** (phần khác so với mặc định):
  - gốc: bo góc 16 (md)

### SettingGroup

Nhóm dòng cài đặt. Lớp trong HTML nguồn: `group`. Dùng ở 0 màn lộ trình, 1 màn bài học.

- **mặc định**:
  - gốc: nền surface, bo góc 16 (md)

### SettingRow

Dòng cài đặt. Lớp trong HTML nguồn: `setting`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.answer` 56.

- **mặc định**:
  - gốc: đệm dọc 8 (sm), ngang 16 (md), xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa, cao tối thiểu 56
  - `icon`: màu onSurface
  - `grow`: chữ titleSmall, màu chữ onSurface
  - `value`: căn trục chính đầu, trục phụ giữa
  - `value > icon`: màu onSurfaceVariant

### ResultBand

Dải kết quả tràn ngang, có đường thanh lớn. Lớp trong HTML nguồn: `band`. Dùng ở 3 màn lộ trình, 8 màn bài học.

Cỡ theo token: `size.record` 80.

- **[focus]**:
  - gốc: rộng 411, nền focus, đệm dọc 24 (lg), ngang 16 (md), xếp dọc, cách 8 (sm)
  - `line4`: rộng 379, cao 80, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `line4 > contour`: rộng 89, cao 80, màu toneNOnFocus
  - `h1`: rộng 379, chữ headlineLarge, màu chữ onFocus
  - `p`: rộng 379, chữ bodyLarge, màu chữ onFocus
  - `k`: rộng 379, cao 24, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ titleMedium, màu chữ onFocus
  - `k > icon`: rộng 24, cao 24, màu onFocus
- **[good tone1]** (phần khác so với [focus]):
  - gốc: nền tone1Container
  - `line4 > contour`: màu onToneContainer
  - `k`: màu chữ onToneContainer
  - `k > icon`: màu onToneContainer
- **[flat tone1]** (phần khác so với [focus]):
  - gốc: nền surfaceVariant
  - `line4 > contour`: màu outline
  - `k`: màu chữ onSurface
  - `k > icon`: màu onSurface
  - `h1`: màu chữ onSurface
- **[flat]** (phần khác so với [focus]):
  - gốc: nền surfaceVariant
  - `icon.xl`: màu onSurface
  - `h1`: màu chữ onSurface
  - `p`: màu chữ onSurface
- `line4` chia đều bề rộng cho các ô đường thanh, cách 8 (sm), cao 80: hai thanh thì mỗi ô 186 x 80, bốn thanh thì 89 x 80. Đường thanh giữ tỷ lệ 120 x 46 và căn giữa ô (186 x 71 và 89 x 34), không kéo giãn cho đầy ô.

### ScoreLine

Con số lớn và chú thích. Lớp trong HTML nguồn: `score`. Dùng ở 2 màn lộ trình, 4 màn bài học.

- **mặc định**:
  - gốc: rộng 379, cao 52, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
  - `b`: cao 52, chữ displayMedium, màu chữ onToneContainer
  - `span`: cao 44, chữ titleSmall, màu chữ onToneContainer
  - `span > small`: cao 20, chữ bodyMedium, màu chữ onToneContainer

### WordRow

Một từ kèm ô thanh. Lớp trong HTML nguồn: `wordrow`. Dùng ở 1 màn lộ trình, 6 màn bài học.

- **mặc định**:
  - gốc: rộng 379, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
  - `ms.done`: rộng 72, cao 56, cao tối thiểu 48
  - `ms.done > marker.tone3`: rộng 72, cao 56, nền tone3Container, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `ms.done > marker.tone3 > svg`: cao 36, màu onToneContainer
  - `grow`: rộng 291
  - `grow > k`: rộng 291, cao 20, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `grow > k > zh`: cao 20, chữ hanziInline, màu chữ onBackground
  - `grow > b`: rộng 291, cao 24, chữ titleSmall, màu chữ onBackground
  - `grow > small`: rộng 291, cao 20, chữ bodyMedium, màu chữ onSurfaceVariant
  - `ms.done > marker.tone1`: rộng 72, cao 56, nền tone1Container, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `ms.done > marker.tone1 > svg`: cao 36, màu onToneContainer
  - `ms.done > marker.tone2`: rộng 72, cao 56, nền tone2Container, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `ms.done > marker.tone2 > svg`: cao 36, màu onToneContainer
  - `ms.done > marker.tone4`: nền tone4Container, bo góc 16 (md), căn trục chính giữa, trục phụ giữa
  - `ms.done > marker.tone4 > svg`: màu onToneContainer
- Nền `marker` là `tone{N}Container` theo thanh của âm tiết đầu, kể cả từ nhiều âm tiết.

### FactRow

Biểu tượng, tiêu đề, chi tiết. Lớp trong HTML nguồn: `fact`. Dùng ở 3 màn lộ trình, 4 màn bài học.

- **mặc định**:
  - gốc: rộng 379, xếp ngang, cách 16 (md)
  - `icon`: rộng 24, cao 24, màu primary
  - `span`: chữ titleSmall, màu chữ onBackground
  - `span > small`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant

### InfoCard

Thẻ thông tin ngang. Lớp trong HTML nguồn: `card`. Dùng ở 1 màn lộ trình, 5 màn bài học.

- **mặc định**:
  - gốc: rộng 379, nền surface, bo góc 16 (md), đệm 16 (md), xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
  - `icon.lg`: rộng 32, cao 32, màu onBackground
  - `grow > b`: cao 24, chữ titleSmall, màu chữ onBackground
  - `grow > small`: chữ bodyMedium, màu chữ onSurfaceVariant
  - `row.gap-smd`: xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
  - `row.gap-smd > icon.lg`: màu onBackground
  - `row.gap-smd > grow > b`: chữ titleSmall, màu chữ onBackground
  - `row.gap-smd > grow > small`: chữ bodyMedium, màu chữ onSurfaceVariant
  - `count`: chữ labelMedium, màu chữ onSurfaceVariant

### ScoreGauge

Thanh điểm có vạch ngưỡng. Lớp trong HTML nguồn: `gauge`. Dùng ở 1 màn lộ trình, 1 màn bài học.

- **mặc định**:
  - gốc: rộng 379, cao 36, đệm trên 24 (lg), phải 0, dưới 0, trái 0, lề ngoài trên 0, phải 0, dưới 4 (xs), trái 0
  - `lab`: cao 16, chữ labelMedium, màu chữ onSurface
  - `need`: rộng 4, cao 40, nền primary, bo góc tròn hết, lề ngoài trên 0, phải 0, dưới 0, trái -2 (xxs)
- `ProgressBar` cao 12 (smd), phần đầy màu onSurfaceVariant, nền outlineVariant, nằm dưới vùng nhãn cao 24.
- Vạch ngưỡng `need`: tâm ở `passScore`% bề rộng (ví dụ 80%), mép trên trùng mép trên của gauge, mép dưới thấp hơn thanh 4 (xs).
- Nhãn "Bạn được" sát mép trái. Nhãn "Cần" nằm bên trái vạch: mép phải của chữ cách vị trí ngưỡng 8 (sm). Test đo vị trí nhãn này với dung sai 1 dp.

### MistakesLeft

Chấm số câu còn được sai. Lớp trong HTML nguồn: `pips`. Dùng ở 1 màn lộ trình, 0 màn bài học.

- **mặc định**:
  - gốc: xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `i`: rộng 12, cao 12, nền primary, bo góc tròn hết
  - `out`: viền 2 (thin) outline, bo góc tròn hết
  - `span`: chữ labelMedium, màu chữ onSurfaceVariant

### StreakWeek

Bảy ngày của chuỗi. Lớp trong HTML nguồn: `days`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.touch` 48.

- **mặc định**:
  - gốc: lưới 50,7 / 50,7 / 50,7 / 50,7 / 50,7 / 50,7 / 50,7, cách 4 (xs)
  - `div`: rộng 51, cao 68, xếp dọc, cách 4 (xs), chữ labelMedium, màu chữ onSurfaceVariant
  - `div > on.tN`: rộng 51, cao 48, nền tone1Container, bo góc 12, căn trục chính giữa, trục phụ giữa
  - `div > on.tN > svg`: rộng 32, cao 24, màu onToneContainer
  - `now`: xếp dọc, cách 4 (xs), chữ labelMedium chỉnh thành 13/16, đậm 800, màu chữ onSurface
  - `now > on.tN`: nền tone5Container, bo góc 12, căn trục chính giữa, trục phụ giữa
  - `now > on.tN > svg`: màu onToneContainer
  - `div > i`: rộng 51, cao 48, viền 2 (thin) outline, bo góc 12, căn trục chính giữa, trục phụ giữa

### TappableSentence

Câu chạm được từng từ. Lớp trong HTML nguồn: `words`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.touch` 48.

- **mặc định**:
  - gốc: xếp ngang, tự xuống hàng, cách 4 (xs)
  - `end`: đệm trên 0, phải 0, dưới 8 (sm), trái 0, chữ hanziMedium, màu chữ onBackground

### TappableWord

Một từ chạm được. Lớp trong HTML nguồn: `w`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.touch` 48.

- **[asked]**:
  - gốc: nền primaryContainer, bo góc 8 (sm), đệm dọc 4 (xs), ngang 8 (sm), xếp dọc, căn trục chính đầu, trục phụ giữa, cao tối thiểu 48, rộng tối thiểu 48
  - `h`: viền dưới 2 (thin) trong suốt nét chấm, chữ hanziMedium, màu chữ onPrimaryContainer
- **mặc định** (phần khác so với [asked]):
  - gốc: không nền
  - `h`: viền dưới 2 (thin) outline nét chấm, màu chữ onBackground
- **[open]** (phần khác so với [asked]):
  - gốc: nền surface, viền ngoài 2 primary
  - `h`: viền dưới 2 (thin) outline nét chấm, màu chữ onBackground

### RadioRow

Dòng chọn một. Lớp trong HTML nguồn: `radio`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.touch` 48.

- **mặc định**:
  - gốc: rộng 315, cao 48, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa, cao tối thiểu 48, chữ bodyLarge, màu chữ onSurface
  - `i`: rộng 20, cao 20, viền 2 (thin) outline, bo góc tròn hết
- **[on]** (phần khác so với mặc định):
  - gốc: chữ titleSmall
  - `i`: viền 6 primary

### RedoRow

Dòng câu cần làm lại. Lớp trong HTML nguồn: `redo`. Dùng ở 0 màn lộ trình, 1 màn bài học.

- **mặc định**:
  - gốc: rộng 379, nền surface, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
  - `span`: cao 32, chữ labelMedium, màu chữ onSurfaceVariant
  - `b`: chữ titleMedium, màu chữ onBackground

### ExamTopBar

Thanh đầu phần kiểu đề và bản đồ câu. Lớp trong HTML nguồn: `examtop`. Dùng ở 0 màn lộ trình, 3 màn bài học.

- **mặc định**:
  - gốc: rộng 411, cao 118, viền dưới 2 (thin) onSurface, đệm trên 0, phải 0, dưới 12 (smd), trái 0

### QuestionMap

Bản đồ câu. Lớp trong HTML nguồn: `qmap`. Dùng ở 0 màn lộ trình, 3 màn bài học.

Cỡ theo token: `size.touch` 48.

- **mặc định**:
  - gốc: rộng 411, cao 48, đệm dọc 0, ngang 16 (md), xếp ngang, cách 8 (sm)
  - `filled`: rộng 69, cao 48, nền secondary, viền 1 (hair) secondary, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onSecondary
  - `filled.now`: rộng 69, cao 48, nền secondary, viền 1 (hair) secondary, viền ngoài 2 primary, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onSecondary
  - `div`: rộng 69, cao 48, nền surface, viền 1 (hair) outline, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onSurface
  - `good`: rộng 69, cao 48, nền successContainer, viền 1 (hair) success, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onSuccessContainer
  - `good > icon.sm`: rộng 18, cao 18, màu onSuccessContainer
  - `bad.now`: nền errorContainer, viền 1 (hair) error, viền ngoài 2 primary, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onErrorContainer
  - `bad.now > icon.sm`: màu onErrorContainer
  - `skip`: nền surface, viền 1 (hair) outline nét đứt, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ onSurfaceVariant
  - `skip > icon.sm`: màu onSurfaceVariant

### ExamOption

Lựa chọn A, B, C của phần kiểu đề. Lớp trong HTML nguồn: `opt`. Dùng ở 0 màn lộ trình, 3 màn bài học.

Cỡ theo token: `size.answer` 56.

- **mặc định**:
  - gốc: rộng 379, cao 80, viền dưới 1 (hair) outlineVariant, đệm dọc 8 (sm), ngang 0, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa, cao tối thiểu 80
  - `b`: rộng 32, cao 32, viền 2 (thin) outline, bo góc tròn hết, căn trục chính giữa, trục phụ giữa, chữ titleSmall, màu chữ onBackground
- **[picked]** (phần khác so với mặc định):
  - `b`: nền primary, viền 2 (thin) primary, màu chữ onPrimary
- **[good]** (phần khác so với mặc định):
  - `b`: nền success, viền 2 (thin) success, màu chữ onSuccess
  - `mark`: đẩy về cuối hàng, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ success
  - `mark > icon`: màu success
- **[bad]** (phần khác so với mặc định):
  - `b`: nền error, viền 2 (thin) error, màu chữ onError
  - `mark`: đẩy về cuối hàng, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ error
  - `mark > icon`: màu error

### ExamText

Chữ Hán có pinyin, không màu thanh. Lớp trong HTML nguồn: `plainzh`. Dùng ở 0 màn lộ trình, 3 màn bài học.

- **[big]**:
  - gốc: rộng 379, cao 92, xếp dọc
  - `p`: rộng 379, cao 28, chữ pinyinMedium, màu chữ onSurfaceVariant
  - `h`: rộng 379, cao 64, chữ hanziLarge, màu chữ onBackground
- **mặc định** (phần khác so với [big]):
  - `p`: chữ pinyinSmall
  - `h`: chữ hanziSmall

### ExplanationCard

Khối giải thích ở phần xem lại. Lớp trong HTML nguồn: `why`. Dùng ở 0 màn lộ trình, 1 màn bài học.

- **mặc định**:
  - gốc: nền surfaceVariant, bo góc 16 (md), đệm 16 (md), xếp dọc, cách 8 (sm)
  - `h2`: lề ngoài trên 0, phải -12 (smd), dưới 0, trái 0, xếp ngang, căn trục chính hai đầu, trục phụ giữa, chữ titleSmall, màu chữ onBackground
  - `p`: rộng 347, chữ bodyLarge, màu chữ onBackground
  - `p > zh`: chữ hanziInline, màu chữ onBackground

### SyllableScores

Điểm dưới từng chữ. Lớp trong HTML nguồn: `sp-marks`. Dùng ở 0 màn lộ trình, 16 màn bài học.

Cỡ theo token: `size.syllableLarge` 72.

- **mặc định**:
  - gốc: rộng 379, cao 24, lề ngoài trên -4 (xs), phải 0, dưới 0, trái 0
  - `good`: rộng 72, cao 24, xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, chữ labelLarge, màu chữ success
  - `good > icon.sm`: rộng 18, cao 18, màu success
  - `bad`: rộng 72, cao 24, xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, chữ labelLarge, màu chữ error
  - `bad > icon.sm`: rộng 18, cao 18, màu error
  - `again`: xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, chữ labelLarge, màu chữ primary
  - `again > icon.sm`: màu primary

### SpeechCard

Thẻ lớn giữa màn câu nói. Lớp trong HTML nguồn: `sp-card`. Dùng ở 0 màn lộ trình, 20 màn bài học.

Cỡ theo token: `size.syllableLarge` 72.

- **[mid]**:
  - gốc: rộng 379, nền surface, bo góc 24 (lg), đệm 16 (md), lề ngoài trên 8 (sm), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 12 (smd), căn trục chính giữa, trục phụ giãn, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
  - `sp-msg`: rộng 347, xếp dọc, cách 8 (sm)
  - `sp-msg > h2`: rộng 347, cao 28, chữ titleLarge, màu chữ onSurface
  - `sp-msg > p`: rộng 347, chữ bodyLarge, màu chữ onSurfaceVariant
  - `sp-link`: lề ngoài trên 0, phải 0, dưới -8 (sm), trái 0, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, cao tối thiểu 48, chữ titleSmall, màu chữ primary
  - `sp-link > icon.sm`: màu primary
  - `sp-msg > p > zh`: chữ hanziInline, màu chữ onSurfaceVariant
  - `sp-compare`: xếp dọc, cách 8 (sm)
- **mặc định** (phần khác so với [mid]):
  - gốc: chiếm phần cao còn lại, nội dung bắt đầu từ trên, không căn

### SpeechVerdict

Kết luận của thẻ câu nói. Lớp trong HTML nguồn: `sp-head`. Dùng ở 0 màn lộ trình, 6 màn bài học.

- **mặc định**:
  - gốc: rộng 347, cao 58, xếp dọc, cách 2 (xxs)
  - `k.bad`: rộng 347, cao 24, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
  - `k.bad > icon.sm`: rộng 18, cao 18, màu error
  - `k.bad > span`: cao 24, chữ titleSmall, màu chữ error
  - `k.bad > span > zh`: rộng 16, cao 24, chữ hanziInline, màu chữ onSurface
  - `h2`: rộng 347, cao 32, chữ headlineSmall, màu chữ onSurface
  - `k.good`: xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
  - `k.good > icon.sm`: màu success
  - `k.good > span`: chữ titleSmall, màu chữ success
  - `k.good > who`: đẩy về cuối hàng
  - `k.bad > who`: cao 24, đẩy về cuối hàng
  - `k.bad > who > zh`: rộng 16, cao 24, chữ hanziInline, màu chữ onSurface
  - `h2 > tN`: chữ headlineSmall, màu chữ toneN

### SpeechPartTable

Bảng âm đầu, vần. Lớp trong HTML nguồn: `sp-table`. Dùng ở 0 màn lộ trình, 5 màn bài học.

Cỡ theo token: `size.marker` 56, `size.audio` 56, `size.syllableLarge` 72.

- **mặc định**:
  - gốc: rộng 347, lưới 56 / 137,5 / 137,5, cách hàng 4 (xs), cột 8 (sm), chiếm phần cao còn lại, các hàng cao đều nhau
  - `span`: rộng 56, cao 16
  - `th`: rộng 138, cao 16, chữ labelMedium, màu chữ onSurfaceVariant
  - `who`: rộng 56, căn trục chính giữa, trục phụ giữa, chữ hanziMedium, màu chữ onSurface
  - `c.good`: rộng 138, nền surfaceVariant, bo góc 8 (sm), xếp dọc, cách 2 (xxs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 56
  - `c.good > span`: cao 24, chữ titleMedium, màu chữ onSurface
  - `c.good > small`: cao 18, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ success
  - `c.good > small > icon.sm`: rộng 18, cao 18, màu success
  - `c.bad`: rộng 138, nền errorContainer, viền 2 (thin) error, bo góc 8 (sm), xếp dọc, cách 2 (xxs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 56
  - `c.bad > span`: cao 24, chữ titleMedium, màu chữ onErrorContainer
  - `c.bad > small`: cao 18, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelMedium, màu chữ onErrorContainer
  - `c.bad > small > icon.sm`: rộng 18, cao 18, màu onErrorContainer

### ToneChart

Hai đường cao độ. Lớp trong HTML nguồn: `sp-chart`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.chart` 144.

- **mặc định**:
  - gốc: xếp ngang, cách 8 (sm), chiếm phần cao còn lại, nội dung bắt đầu từ trên, cao tối thiểu 144
  - `axis`: xếp dọc, căn trục chính hai đầu, trục phụ giãn
  - `axis > span`: rộng 28, cao 16, chữ labelSmall, màu chữ onSurfaceVariant
  - `area > svg`: màu theo từng nét: outlineVariant, toneNLine, surface, onSurface
  - `names > tN`: chữ labelLarge, màu chữ toneN
  - `names > span`: chữ labelLarge, màu chữ onSurface

### CompareRow

Nghe giọng bạn, giọng mẫu. Lớp trong HTML nguồn: `sp-row`. Dùng ở 0 màn lộ trình, 8 màn bài học.

Cỡ theo token: `size.audio` 56, `size.markerWidth` 72.

- **mặc định**:
  - gốc: cao 56, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa, cao tối thiểu 56
  - `b`: rộng 84, cao 24, chữ labelLarge, màu chữ onBackground

### LiveWaveform

Sóng âm khi ghi, khi chấm. Lớp trong HTML nguồn: `sp-live`. Dùng ở 0 màn lộ trình, 9 màn bài học.

Cỡ theo token: `size.recordRing` 112, `size.waveformBar` 4.

- **[still]**:
  - gốc: rộng 347, cao 112, xếp ngang, căn trục chính hai đầu, trục phụ giữa
  - `i`: rộng 4, nền outline, bo góc tròn hết
  - `to`: rộng 4, cao 7, nền outlineVariant, bo góc tròn hết
- **mặc định** (phần khác so với [still]):
  - `i`: nền primary
- Mẫu 36 vạch ở `recording`, `scoring`, theo % của 112, căn giữa dọc: 8, 12, 10, 24, 45, 70, 92, 78, 60, 84, 66, 40, 22, 14, 30, 58, 88, 100, 76, 52, 34, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6. Khi chạy thật, chiều cao theo âm lượng.

### QuotaNote

Dòng nói có trừ lượt hay không. Lớp trong HTML nguồn: `sp-cost`. Dùng ở 0 màn lộ trình, 4 màn bài học.

- **mặc định**:
  - gốc: rộng 347, nền surfaceVariant, bo góc 16 (md), đệm 12 (smd), xếp ngang, cách 8 (sm)
  - `icon`: rộng 24, cao 24, màu onSurface
  - `span`: chữ titleSmall, màu chữ onSurface

### TipRow

Lời khuyên. Lớp trong HTML nguồn: `sp-tip`. Dùng ở 0 màn lộ trình, 6 màn bài học.

- **mặc định**:
  - gốc: rộng 347, xếp ngang, cách 8 (sm)
  - `icon`: rộng 24, cao 24, màu primary
  - `span`: chữ titleSmall, màu chữ onSurface
  - `span > zh`: chữ hanziInline, màu chữ onSurface

### SentenceScores

Điểm từng chữ của câu dài. Lớp trong HTML nguồn: `sp-chars`. Dùng ở 0 màn lộ trình, 2 màn bài học.

Cỡ theo token: `size.syllableLarge` 72.

- **mặc định**:
  - gốc: rộng 379, cao 132, lưới 88,8 / 88,8 / 88,8 / 88,8, cách 8 (sm)
  - `div`: cao 132, nền surface, viền 2 (thin) surface, bo góc 16 (md), đệm trên 4 (xs), phải 0, dưới 8 (sm), trái 0, xếp dọc, căn trục chính đầu, trục phụ giữa
  - `div > b`: rộng 56, cao 64, chữ hanziLarge, màu chữ onBackground
  - `div > good`: cao 24, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelLarge, màu chữ success
  - `div > good > icon.sm`: rộng 18, cao 18, màu success
  - `on`: cao 132, nền primaryContainer, viền 2 (thin) primary, bo góc 16 (md), đệm trên 4 (xs), phải 0, dưới 8 (sm), trái 0, xếp dọc, căn trục chính đầu, trục phụ giữa
  - `on > b`: rộng 56, cao 64, chữ hanziLarge, màu chữ onBackground
  - `on > bad`: cao 24, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ labelLarge, màu chữ error
  - `on > bad > icon.sm`: rộng 18, cao 18, màu error

### SentenceSummary

Điểm cả câu và nghe mẫu. Lớp trong HTML nguồn: `sp-sum`. Dùng ở 0 màn lộ trình, 2 màn bài học.

- **mặc định**:
  - gốc: rộng 379, cao 56, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
  - `span`: rộng 307, cao 48
  - `span > b`: rộng 307, cao 24, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa, chữ titleMedium, màu chữ success
  - `span > b > icon.sm`: rộng 18, cao 18, màu success
  - `span > p`: rộng 307, cao 24, chữ bodyLarge, màu chữ onSurfaceVariant

### StateArt

Ô biểu tượng lớn. Lớp trong HTML nguồn: `sp-art`. Dùng ở 0 màn lộ trình, 4 màn bài học.

Cỡ theo token: `size.record` 80.

- **mặc định**:
  - gốc: rộng 80, cao 80, nền primaryContainer, bo góc 24 (lg), lề ngoài trên 0, phải 0, dưới 4 (xs), trái 0, căn trục chính giữa, trục phụ giữa
  - `icon.lg`: rộng 32, cao 32, màu onPrimaryContainer

### FactList

Danh sách điểm cần biết. Lớp trong HTML nguồn: `sp-points`. Dùng ở 0 màn lộ trình, 3 màn bài học.

- **mặc định**:
  - gốc: rộng 347, xếp dọc, cách 16 (md)
  - `div`: rộng 347, xếp ngang, cách 12 (smd)
  - `div > icon`: rộng 24, cao 24, màu primary
  - `div > span`: chữ bodyLarge, màu chữ onSurface

### PictureOption

Một hình để chọn. Lớp trong HTML nguồn: `pic`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.pad` 280.

- **mặc định**:
  - gốc: rộng 186, cao 166, nền surface, viền 1 (hair) outline, bo góc 16 (md), đệm 12 (smd), căn trục chính giữa, trục phụ giãn
  - `pict`: rộng 140, cao 140, màu theo bảng vai trò màu của hình mẫu ở README của bài học, mục 3

### MeaningCard

Thẻ nghĩa kèm hình. Lớp trong HTML nguồn: `meancard`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.pad` 280.

- **mặc định**:
  - gốc: nền surface, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), lưới 140 / 191, cách 16 (md)
  - `art`: bo góc 8 (sm)
  - `art > pict`: màu theo bảng vai trò màu của hình mẫu ở README của bài học, mục 3
  - `mean`: chữ headlineSmall, màu chữ onBackground

### ListenPrompt

Loa lớn và nút nghe chậm. Lớp trong HTML nguồn: `listen`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.pad` 280.

- **mặc định**:
  - gốc: xếp dọc, cách 16 (md), căn trục chính đầu, trục phụ giữa

### GlossTable

Bảng chữ, pinyin, nghĩa. Lớp trong HTML nguồn: `gloss`. Dùng ở 0 màn lộ trình, 1 màn bài học.

Cỡ theo token: `size.markerWidth` 72, `size.touch` 48, `size.syllableLarge` 72.

- **mặc định**:
  - gốc: nền surface, bo góc 16 (md), đệm dọc 4 (xs), ngang 16 (md)
  - `div`: rộng 347, cao 64, viền trên 1 (hair) outlineVariant, lưới 72 / 125,5 / 125,5, cách 12 (smd), cao tối thiểu 64
  - `div > b`: rộng 72, cao 36, chữ hanziMedium, màu chữ onBackground
  - `div > span`: rộng 126, cao 24, chữ titleMedium, màu chữ onBackground

### GrammarCard

Thẻ công thức ngữ pháp. Lớp trong HTML nguồn: `gram`. Dùng ở 0 màn lộ trình, 1 màn bài học.

- **mặc định**:
  - gốc: nền surface, bo góc 16 (md), đệm 16 (md), lưới 97,3 / 97,4 / 136,3, cách 8 (sm)
  - `head`: cao 16, chữ labelMedium, màu chữ onSurfaceVariant
  - `cell`: rộng 97, cao 72, nền surfaceVariant, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs), chữ hanziMedium, màu chữ onBackground
  - `cell > span`: rộng 89, cao 20, chữ pinyinSmall, màu chữ onBackground
  - `cell.verb`: rộng 97, cao 72, nền tertiaryContainer, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs), chữ hanziMedium, màu chữ onTertiaryContainer
  - `cell.verb > span`: rộng 89, cao 20, chữ pinyinSmall, màu chữ onTertiaryContainer
  - `cell.ask`: nền primaryContainer, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs), chữ hanziMedium, màu chữ onPrimaryContainer
  - `cell.ask > span`: chữ pinyinSmall, màu chữ onPrimaryContainer
  - `full`: rộng 347, cao 24, chữ bodyLarge, màu chữ onBackground
  - `full.next.muted`: viền trên 1 (hair) outlineVariant, đệm trên 16 (md), phải 0, dưới 0, trái 0, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, chữ bodyLarge, màu chữ onSurfaceVariant
  - `full.next.muted > zh`: cao 24, chữ hanziInline, màu chữ onSurfaceVariant
  - `cell.new`: nền primary, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs), chữ hanziMedium, màu chữ onPrimary
  - `cell.new > span`: chữ pinyinSmall, màu chữ onPrimary

### DialogueTurn

Một lượt thoại. Lớp trong HTML nguồn: `turn`. Dùng ở 0 màn lộ trình, 5 màn bài học.

Cỡ theo token: `size.touch` 48.

- **mặc định**:
  - gốc: rộng 379, xếp ngang, cách 8 (sm)
  - `face`: rộng 48, cao 48, nền surfaceContainerHighest, bo góc tròn hết
  - `face > pict`: rộng 48, cao 48, màu theo bảng vai trò màu của hình mẫu ở README của bài học, mục 3
  - `say`: nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - `say > who > zh`: rộng 32, cao 24, chữ hanziInline, màu chữ onSurfaceVariant
  - `say > small`: chữ bodyMedium, màu chữ onSurfaceVariant
- **[me]** (phần khác so với mặc định):
  - gốc: xếp ngang, đảo chiều
  - `say`: nền primaryContainer
  - `say > who`: chữ labelMedium, màu chữ onPrimaryContainer
  - `say > small`: màu chữ onPrimaryContainer
- **[old]:** như mặc định.
- **[me old]** (phần khác so với mặc định):
  - gốc: xếp ngang, đảo chiều
  - `say`: nền primaryContainer
  - `say > who`: chữ labelMedium, màu chữ onPrimaryContainer
  - `say > small`: màu chữ onPrimaryContainer

### SpeakingTurnCard

Lượt đang phát của nhân vật kia. Lớp trong HTML nguồn: `nowcard`. Dùng ở 0 màn lộ trình, 1 màn bài học.

- **mặc định**:
  - gốc: nền surface, bo góc 24 (lg), đệm 16 (md), xếp dọc, cách 12 (smd)
  - `who`: căn trục chính đầu, trục phụ giữa
  - `who > span`: chữ labelMedium, màu chữ onSurfaceVariant
  - `who > span > zh`: chữ hanziInline, màu chữ onSurfaceVariant
  - `p`: chữ bodyLarge, màu chữ onBackground

### HiddenWord

Từ bị ẩn. Lớp trong HTML nguồn: `hide`. Dùng ở 0 màn lộ trình, 2 màn bài học.

Cỡ theo token: `size.syllableLarge` 72.

- **mặc định**:
  - gốc: rộng 88, cao 88, nền surface, viền 2 (thin) outline nét đứt, bo góc 16 (md), lề ngoài trên 0, phải 0, dưới 0, trái 8 (sm), căn trục chính giữa, trục phụ giữa
  - `icon`: rộng 24, cao 24, màu onSurfaceVariant

### SentenceLine

Câu chữ Hán kèm dấu câu. Lớp trong HTML nguồn: `line-zh`. Dùng ở 0 màn lộ trình, 9 màn bài học.

- **[large]**:
  - gốc: xếp ngang
  - `end`: rộng 56, cao 64, chữ hanziLarge, màu chữ onBackground
- **[small]** (phần khác so với [large]):
  - `end`: chữ hanziSmall
- **[medium]** (phần khác so với [large]):
  - `end`: chữ hanziMedium
