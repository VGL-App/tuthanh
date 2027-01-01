# SỐ LIỆU THIẾT KẾ: LessonScreen_speaking-off-dialog_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-2859
- Frame: `1:2859`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone4Line` #D9308F, `tone4` #B0107A, `surface` #FFFFFF, `outline` #747A96, `onPrimary` #FFFFFF, `scrim` #12152B99, `onSurface` #12152B |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplayCompact` 88/96, 900, `hanziLarge` 56/64, 900, `headlineSmall` 24/32, 700, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700, `titleLarge` 22/28, 700, `bodyLarge` 16/24, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 92,9%, “13/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x595}; vừa khung, không phải cuộn)

Giống hệt phần này của `LessonScreen_speak-hidden_light`.

### Ghim đáy (vùng {0,675 · 411x216}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,675 · 411x192}, đệm dọc 8 (sm), ngang 16 (md)
  - Khối `sp-dock` {16,683 · 379x176}, đệm trên 8 (sm), phải 0, dưới 0, trái 0
    - RecordButton [idle] {16,691 · 379x168}: icon mic_fill 32, “Chạm để nói / Còn 4 lượt chấm hôm nay”
    - AppButton [text] {310,721 · 85x52}: “Bỏ qua”

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim, đệm 24 (lg), căn trục chính giữa, trục phụ giãn)

- AppDialog {24,314 · 363x264}
  - Tiêu đề {48,338 · 315x28} “Tắt câu nói tới hết bài?”: titleLarge, onSurface
  - Chữ {48,374 · 315x72} “Bạn vừa bỏ qua câu nói thứ hai. Các câu đã bỏ qua nằm ở nhóm Nói trong sổ lỗi sai. Bài sau vẫn có câu nói.”: bodyLarge, onSurfaceVariant
  - Cột {48,462 · 315x108}, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, xếp dọc, cách 4 (xs)
    - AppButton [primary] {48,462 · 315x52}: “Tắt tới hết bài”
    - AppButton [text] {48,518 · 315x52}: “Giữ câu nói”

## 4. Code tham khảo

Không có.
