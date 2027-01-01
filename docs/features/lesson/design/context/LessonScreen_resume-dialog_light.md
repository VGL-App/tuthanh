# SỐ LIỆU THIẾT KẾ: LessonScreen_resume-dialog_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1994
- Frame: `1:1994`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1Line` #0089B5, `tone1` #006A88, `tone5Line` #747A96, `tone5` #505672, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE, `scrim` #12152B99, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplay` 136/144, 900, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700, `titleLarge` 22/28, 700, `bodyLarge` 16/24, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 42,9%, “6/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `q.col.gap-md.pad` {0,80 · 411x480}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Từ này nghĩa là gì?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Hàng {16,124 · 379x236}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - ToneWord [display] {16,124 · 288x236}: 东 dōng (thanh 1), 西 xi (thanh 5)
    - AudioButton {339,214 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
  - Cột `answers` {16,376 · 379x184}, xếp dọc, cách 8 (sm)
    - AnswerOption [default] {16,376 · 379x56}: “đồ vật”
    - AnswerOption [default] {16,440 · 379x56}: “đông và tây”
    - AnswerOption [default] {16,504 · 379x56}: “phía đông”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim, đệm 24 (lg), căn trục chính giữa, trục phụ giãn)

- AppDialog {24,314 · 363x264}
  - Tiêu đề {48,338 · 315x28} “Học tiếp bài này?”: titleLarge, onSurface
  - Chữ {48,374 · 315x72} “Lần trước bạn dừng ở câu 6/14. Làm lại từ đầu thì các câu đã làm trong lần đó bị xóa.”: bodyLarge, onSurfaceVariant
  - Cột {48,462 · 315x108}, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, xếp dọc, cách 4 (xs)
    - AppButton [primary] {48,462 · 315x52}: “Học tiếp từ câu 6”
    - AppButton [text] {48,518 · 315x52}: “Làm lại từ đầu”

## 4. Code tham khảo

Không có.
