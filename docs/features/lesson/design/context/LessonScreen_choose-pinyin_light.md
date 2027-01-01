# SỐ LIỆU THIẾT KẾ: LessonScreen_choose-pinyin_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7704
- Frame: `1:7704`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `hanziDisplay` 136/144, 900, `headlineSmall` 24/32, 700, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 291x8}: đầy 35,7%, “5/14”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Từ này đọc thế nào?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - ToneWord [display] {16,222 · 288x144} (trong vùng {16,124 · 379x339} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc): 老, 师; không có đường thanh
  - Cột `answers` {16,479 · 379x312}, xếp dọc, cách 8 (sm)
    - AnswerOption [default] {16,479 · 379x72}: “láoshī” (ghi đè: cao tối thiểu 72)
    - AnswerOption [default] {16,559 · 379x72}: “lǎoshí” (ghi đè: cao tối thiểu 72)
    - AnswerOption [default] {16,639 · 379x72}: “làoshī” (ghi đè: cao tối thiểu 72)
    - AnswerOption [default] {16,719 · 379x72}: “lǎoshī” (ghi đè: cao tối thiểu 72)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
