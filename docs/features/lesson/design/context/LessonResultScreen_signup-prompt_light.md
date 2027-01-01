# SỐ LIỆU THIẾT KẾ: LessonResultScreen_signup-prompt_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3470
- Frame: `1:3470`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `onFocus` #FFFFFF, `onBackground` #12152B, `tone3Container` #AC92FF, `onToneContainer` #12152B, `tone3` #5F3FD3, `tone4Container` #FF8ACB, `tone4` #B0107A, `primary` #2338DB, `onSurfaceVariant` #505672, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `headlineLarge` 32/40, 800, `bodyLarge` 16/24, 500, `titleMedium` 18/24, 700, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [focus] {0,24 · 411x240}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 89x80}, màu tone1OnFocus
    - Đường thanh 2 {113,48 · 89x80}, màu tone2OnFocus
    - Đường thanh 3 {210,48 · 89x80}, màu tone3OnFocus
    - Đường thanh 4 {306,48 · 89x80}, màu tone4OnFocus
  - Tiêu đề {16,144 · 379x40} “Giữ tiến độ của bạn”: headlineLarge, onFocus
  - Chữ {16,192 · 379x48} “Tiến độ đang gắn với máy này. Đăng nhập để học tiếp trên máy khác.”: bodyLarge, onFocus
- Cột `stack` {0,264 · 411x400}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,284 · 379x24} “Bạn đang có”: titleMedium, onBackground
  - WordRow {16,324 · 379x56}: đường thanh 3, “你”, “nǐ”, “bạn”
  - WordRow {16,396 · 379x56}: đường thanh 3, “好”, “hǎo”, “tốt”
  - WordRow {16,468 · 379x56}: đường thanh 4, “是”, “shì”, “là”
  - FactRow {16,540 · 379x44}: icon check 24, “1 bài đã đạt”, “Điểm bài 92%”
  - FactRow {16,600 · 379x44}: icon schedule 24, “Để sau vẫn học tiếp được”, “Đăng nhập lúc nào cũng được trong mục Tôi”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Đăng nhập bằng Google”
  - AppButton [text] {16,807 · 379x52}: “Để sau”

## 4. Code tham khảo

Không có.
