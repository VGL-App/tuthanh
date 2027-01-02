# SỐ LIỆU THIẾT KẾ: PlacementScreen_question_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-4000
- Frame: `1:4000`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone4Line` #D9308F, `tone4` #B0107A, `tone2Line` #C26F00, `tone2` #8C5000, `tone5Line` #747A96, `tone5` #505672, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `bodyMedium` 14/20, 500, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd` 12, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 202x8}: đầy 50%, “6/12”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột {0,80 · 411x400}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 24 (lg)
  - Cột {16,80 · 379x52}, xếp dọc, cách 4 (xs)
    - Tiêu đề {16,80 · 379x28} “Câu này nghĩa là gì?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
    - Chữ {16,112 · 379x20} “Không chắc thì chọn “Tôi chưa học”.”: bodyMedium, onSurfaceVariant
  - Hàng `ask4` {16,156 · 379x116}, xếp ngang
    - ToneWord [large] {16,156 · 312x116}: 这 zhè (thanh 4), 是 shì (thanh 4), 什 shén (thanh 2), 么 me (thanh 5)
    - Chữ {328,208 · 30x64} “?”: hanziLarge, onBackground
  - Cột `answers` {16,296 · 379x184}, xếp dọc, cách 8 (sm)
    - AnswerOption [default] {16,296 · 379x56}: “Đây là sách.”
    - AnswerOption [default] {16,360 · 379x56}: “Đây là cái gì?”
    - AnswerOption [default] {16,424 · 379x56}: “Bạn là ai?”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Tôi chưa học”
    - AppButton [primary disabled] {210,807 · 186x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
