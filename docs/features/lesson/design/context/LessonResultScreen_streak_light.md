# SỐ LIỆU THIẾT KẾ: LessonResultScreen_streak_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3370
- Frame: `1:3370`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `onFocus` #FFFFFF, `onBackground` #12152B, `onSurfaceVariant` #505672, `tone1Container` #4FC9F2, `onToneContainer` #12152B, `tone2Container` #FFB52E, `tone3Container` #AC92FF, `tone4Container` #FF8ACB, `onSurface` #12152B, `tone5Container` #C3C9DC, `outline` #747A96, `outlineVariant` #D0D5E4, `primary` #2338DB, `tone2` #8C5000, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `displayMedium` 45/52, 800, `bodyLarge` 16/24, 500, `labelMedium` 13/16, 600, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `ngoài thang`* 12, `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x775}; vừa khung, không phải cuộn)

- ResultBand [focus] {0,24 · 411x164}
  - Hàng `k` {16,48 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon calendar_today_fill 24 {16,48 · 24x24}, màu onFocus
    - Chữ “Chuỗi ngày học”: titleMedium, onFocus
  - ScoreLine {16,80 · 379x52}: “6 ngày” (ghi đè: phần `b` màu chữ onFocus)
  - Chữ {16,140 · 379x24} “Tính từ Chủ nhật tuần trước, gồm cả hôm nay.”: bodyLarge, onFocus
- Cột `stack` {0,188 · 411x392}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,208 · 379x24} “Tuần này”: titleMedium, onBackground
  - StreakWeek {16,248 · 379x68}: đường thanh 1, “T2”, đường thanh 2, “T3”, đường thanh 3, “T4”, đường thanh 4, “T5”, đường thanh 5, “T6”, “T7”, “CN” (ghi đè: phần `on.tN` nền tone2Container; phần `on.tN` nền tone3Container; phần `on.tN` nền tone4Container)
  - Cột {16,332 · 379x48}, xếp dọc, cách 8 (sm)
    - Tiêu đề {16,332 · 379x24} “Mục tiêu hôm nay”: titleMedium, onBackground
    - Hàng {16,364 · 379x16}, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
      - ProgressBar {16,368 · 302x8}: đầy 100%
      - Chữ {330,364 · 65x16} “10/10 phút”: labelMedium, onSurfaceVariant
  - Tiêu đề {16,396 · 379x24} “Để giữ chuỗi ngày mai”: titleMedium, onBackground
  - WordRow {16,436 · 379x64}: đường thanh 2, “人”, “rén”, “Học bài 4: Người Trung Quốc”, “Khoảng 6 phút”
  - FactRow {16,516 · 379x44}: icon history 24, “Hoặc ôn 12 từ đến hạn”, “Một trong hai là đủ”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
