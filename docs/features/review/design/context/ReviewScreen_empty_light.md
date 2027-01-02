# SỐ LIỆU THIẾT KẾ: ReviewScreen_empty_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8727
- Frame: `1:8727`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `onSurfaceVariant` #505672, `onSurface` #12152B, `primary` #2338DB, `outline` #747A96, `surface` #FFFFFF, `outlineVariant` #D0D5E4, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `headlineMedium` 28/36, 800, `bodyLarge` 16/24, 500, `titleMedium` 18/24, 700, `labelMedium` 13/16, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xxs` 2, `xs` 4, `sm` 8, `smd` 12, `md` 16, `mdl` 20, `lg` 24 |
| Bán kính | `xs` 4, `md` 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: “Ôn tập” (ghi đè: đệm dọc 0, ngang 16 (md))

### Nội dung (vùng {0,80 · 411x655}; vừa khung, không phải cuộn)

- Cột `stack` {0,80 · 411x455}, đệm trên 8 (sm), phải 16 (md), dưới 20 (mdl), trái 16 (md), xếp dọc, cách 24 (lg)
  - Cột {16,88 · 379x92}, xếp dọc, cách 8 (sm)
    - Tiêu đề {16,88 · 379x36} “Chưa có từ đến hạn”: headlineMedium, onBackground
    - Chữ {16,132 · 379x48} “Lần ôn tới là ngày mai, 5 từ. Giờ bạn có thể học bài mới.”: bodyLarge, onSurfaceVariant
  - Cột {16,204 · 379x166}, xếp dọc, cách 12 (smd)
    - Tiêu đề {16,204 · 379x24} “Từ đến hạn trong 7 ngày tới”: titleMedium, onBackground
    - DueWeek {16,240 · 379x130}: bảy cột số từ, cột cao, ngày: 5, cao 51,6, T7 (cột nhấn); 0, cao 2, CN; 4, cao 42, T2; 0, cao 2, T3; 8, cao 82, T4; 0, cao 2, T5; 2, cao 22, T6
  - SettingGroup {16,394 · 379x121}
    - SettingRow {16,394 · 379x60}: icon error 24, “Sổ lỗi sai”, “Chia theo kỹ năng”, “8 câu”, icon chevron_right 24 (ghi đè: phần `value` xếp ngang, cách 4 (xs), chữ bodyMedium, màu chữ onSurfaceVariant)
    - SettingRow {16,454 · 379x61}: icon bookmark 24, “Từ đã lưu”, “Từ bạn lưu trong bài học”, “4 từ”, icon chevron_right 24 (ghi đè: viền trên 1 (hair) outlineVariant; phần `value` xếp ngang, cách 4 (xs), chữ bodyMedium, màu chữ onSurfaceVariant)

### Ghim đáy (vùng {0,735 · 411x68})

- Cột `actions.col.gap-xs` {0,735 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,743 · 379x52}: “Học bài 3: Đây là cái gì?”

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

## 4. Code tham khảo

Không có.
