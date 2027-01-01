# SỐ LIỆU THIẾT KẾ: PathScreen_locked-premium_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1009
- Frame: `1:1009`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `outline` #747A96, `onPrimary` #FFFFFF, `scrim` #12152B99, `onSurface` #12152B |
| Kiểu chữ (cỡ/dòng, đậm) | `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `bodyMedium` 14/20, 500, `headlineMedium` 28/36, 800, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleMedium` 18/24, 700, `titleLarge` 22/28, 700, `labelLarge` 16/24, 700 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- HomeTopBar {0,24 · 411x56}: icon calendar_today_fill 24, “5 ngày”, “Hôm nay 6/10 phút”, ProgressBar {259,58 · 136x8}: đầy 60%

### Nội dung (vùng {0,80 · 411x723}; vừa khung, không phải cuộn)

- StageHeader {0,80 · 411x96}
  - Chữ {16,84 · 379x20} “HSK 2 (HSK 3.0) · Chặng 1”: bodyMedium, onSurfaceVariant
  - Tiêu đề {16,104 · 379x36} “Cuộc sống quanh ta”: headlineMedium, onBackground
  - SegmentedProgress {16,148 · 379x20}: “0/5 bài”
- Khối `path` {0,176 · 411x440}
  - Milestone [locked] {0,176 · 411x88}: đường thanh 1, “书”, “shū”, “Ở thư viện”, icon workspace_premium 18, “Có trong gói trả phí”
  - Milestone [locked] {0,264 · 411x88}: đường thanh 1, 5, “东西”, “dōngxi”, “Đồ vật quanh ta”, icon workspace_premium 18, “Có trong gói trả phí”
  - Milestone [locked] {0,352 · 411x88}: đường thanh 2, “人”, “rén”, “Người và nghề”, icon workspace_premium 18, “Có trong gói trả phí”
  - Milestone [locked] {0,440 · 411x88}: đường thanh 3, “好”, “hǎo”, “Hỏi thăm”, icon workspace_premium 18, “Có trong gói trả phí”
  - Milestone [locked] {0,528 · 411x88}: đường thanh 1, 2, “中国”, “Zhōngguó”, “Nước và người”, icon workspace_premium 18, “Có trong gói trả phí”

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim)

- BottomSheetPanel {0,491 · 411x400}
  - Khối `handle` {190,503 · 32x4}, nền outline, bo góc tròn hết, lề ngoài trên -8 (sm), phải 0, dưới 0, trái 0
  - Chữ {16,523 · 379x28} “HSK 2 có trong gói trả phí”: titleLarge, onSurface, căn trục chính đầu, trục phụ giữa
  - Cột `body` {16,567 · 379x148}, xếp dọc, cách 12 (smd)
    - Cột {16,567 · 379x116}, xếp dọc, cách 12 (smd)
      - FactRow {16,567 · 379x24}: icon school_fill 24, “Mọi bài học HSK 2” (ghi đè: phần `span` màu chữ onSurface)
      - FactRow {16,603 · 379x24}: icon draw 24, “Viết chữ của HSK 2” (ghi đè: phần `span` màu chữ onSurface)
      - FactRow {16,639 · 379x44}: icon mic 24, “20 lượt chấm phát âm mỗi ngày”, “Miễn phí có 5 lượt” (ghi đè: phần `span` màu chữ onSurface)
    - Chữ {16,695 · 379x20} “149.000 đ/tháng. HSK 1, ôn tập và pinyin vẫn miễn phí.”: bodyMedium, onSurface
  - AppButton [primary] {16,731 · 379x52}: “Xem gói”
  - AppButton [text] {16,799 · 379x52}: “Để sau”

## 4. Code tham khảo

Không có.
