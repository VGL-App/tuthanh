# SỐ LIỆU THIẾT KẾ: ReviewScreen_due_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8855
- Frame: `1:8855`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `focus` #2338DB, `onFocus` #FFFFFF, `onFocusVariant` #DCE1FF, `primary` #2338DB, `onSurfaceVariant` #505672, `outlineVariant` #D0D5E4, `surface` #FFFFFF, `onSurface` #12152B, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `displayLarge` 57/64, 800, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `titleMedium` 18/24, 700, `labelLarge` 16/24, 700, `labelMedium` 13/16, 600 |
| Khoảng cách | `xxs` 2, `xs` 4, `sm` 8, `smd` 12, `md` 16, `mdl` 20, `lg` 24 |
| Bán kính | `md` 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: “Ôn tập” (ghi đè: đệm dọc 0, ngang 16 (md))

### Nội dung (vùng {0,80 · 411x655}; vừa khung, không phải cuộn)

- DuePanel {0,80 · 411x104}
  - ScoreLine {16,100 · 379x64}: “12”, “từ đến hạn”, “Khoảng 3 phút” (ghi đè: phần `b` chữ displayLarge, màu chữ onFocus; phần `span` màu chữ onFocus; phần `small` màu chữ onFocusVariant)
- Cột `stack` {0,184 · 411x407}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Khối {16,204 · 379x230}
    - Tiêu đề {16,204 · 379x24} “Lượt này hỏi gì”: titleMedium, onBackground
    - Cột `asks` {16,228 · 379x206}, xếp dọc
      - SkillRow {16,228 · 379x68}: icon translate 24, “Nghĩa”, “Thấy chữ, nhớ nghĩa”, “6” (ghi đè: không viền)
      - SkillRow {16,296 · 379x69}: icon record_voice_over 24, “Cách đọc”, “Thấy chữ, đọc ra tiếng”, “4”
      - SkillRow {16,365 · 379x69}: icon draw 24, “Cách viết”, “Thấy nghĩa, viết chữ”, “2”
  - SettingGroup {16,450 · 379x121}
    - SettingRow {16,450 · 379x60}: icon error 24, “Sổ lỗi sai”, “Chia theo kỹ năng”, “8 câu”, icon chevron_right 24 (ghi đè: phần `value` xếp ngang, cách 4 (xs), chữ bodyMedium, màu chữ onSurfaceVariant)
    - SettingRow {16,510 · 379x61}: icon bookmark 24, “Từ đã lưu”, “Từ bạn lưu trong bài học”, “4 từ”, icon chevron_right 24 (ghi đè: viền trên 1 (hair) outlineVariant; phần `value` xếp ngang, cách 4 (xs), chữ bodyMedium, màu chữ onSurfaceVariant)

### Ghim đáy (vùng {0,735 · 411x68})

- Cột `actions.col.gap-xs` {0,735 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,743 · 379x52}: “Ôn 12 từ”

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

## 4. Code tham khảo

Không có.
