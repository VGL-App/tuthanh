# SỐ LIỆU THIẾT KẾ: LessonScreen_report-dialog_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-6849
- Frame: `1:6849`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1Line` #0089B5, `tone1` #006A88, `tone5Line` #747A96, `tone5` #505672, `errorContainer` #FFE6DE, `error` #B52A0B, `onErrorContainer` #7F1B04, `successContainer` #DDF5E1, `success` #1B7438, `onSuccessContainer` #0B4F22, `surfaceVariant` #E6E9F3, `surface` #FFFFFF, `onError` #FFFFFF, `onSurface` #12152B, `onPrimary` #FFFFFF, `scrim` #12152B99, `outline` #747A96 |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplay` 136/144, 900, `titleSmall` 16/24, 600, `titleLarge` 22/28, 700, `bodyMedium` 14/20, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700, `bodyLarge` 16/24, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 42,9%, “6/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x507}; vừa khung, không phải cuộn)

Giống hệt phần này của `LessonScreen_wrong-final_light`.

### Ghim đáy (vùng {0,587 · 411x304}, nền surface, bo góc hai góc trên 24 (lg), đệm trên 0, phải 0, dưới 24 (lg), trái 0)

Giống hệt phần này của `LessonScreen_wrong-final_light`.

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim, đệm 24 (lg), căn trục chính giữa, trục phụ giãn)

- AppDialog {24,230 · 363x432}
  - Tiêu đề {48,254 · 315x28} “Câu này có lỗi gì?”: titleLarge, onSurface
  - Khối {48,290 · 315x240}
    - RadioRow {48,290 · 315x48}: “Đáp án sai”
    - RadioRow [on] {48,338 · 315x48}: “Nghĩa hoặc giải thích sai”
    - RadioRow {48,386 · 315x48}: “Pinyin sai”
    - RadioRow {48,434 · 315x48}: “Âm thanh lỗi”
    - RadioRow {48,482 · 315x48}: “Lỗi khác”
  - Cột {48,546 · 315x108}, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, xếp dọc, cách 4 (xs)
    - AppButton [primary] {48,546 · 315x52}: “Gửi”
    - AppButton [text] {48,602 · 315x52}: “Hủy”

## 4. Code tham khảo

Không có.
