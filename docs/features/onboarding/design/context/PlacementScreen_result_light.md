# SỐ LIỆU THIẾT KẾ: PlacementScreen_result_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-4084
- Frame: `1:4084`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `onFocusVariant` #DCE1FF, `onFocus` #FFFFFF, `onBackground` #12152B, `surface` #FFFFFF, `primary` #2338DB, `outline` #747A96, `onSurfaceVariant` #505672, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleSmall` 16/24, 600, `headlineLarge` 32/40, 800, `titleMedium` 18/24, 700, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `mdl` 20, `lg` 24 |
| Bán kính | `md` 16, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- FocusBand {0,24 · 411x240}
  - Hàng `line4` {16,48 · 379x104}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 83x104}, màu tone1OnFocus
    - Đường thanh 2 {115,48 · 83x104}, màu tone2OnFocus
    - Đường thanh 3 {214,48 · 83x104}, màu tone3OnFocus
    - Đường thanh 4 {312,48 · 83x104}, màu tone4OnFocus
  - Chữ {16,168 · 180x24} “Nên bắt đầu từ chặng 2”: titleSmall, onFocusVariant
  - Tiêu đề {16,200 · 379x40} “Hỏi và trả lời”: headlineLarge, onFocus
- Cột `stack` {0,264 · 411x352}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 8 (sm)
  - Tiêu đề {16,284 · 379x24} “Vì sao là chặng 2”: titleMedium, onBackground
  - StageEvidence {16,316 · 379x104}: “Chặng 1”, “Đúng 5/6 câu”, 6 vạch, 5 vạch tô đặc, “Bạn đã biết phần lớn chặng này.”
  - StageEvidence {16,428 · 379x104}: “Chặng 2”, “Đúng 2/6 câu”, 6 vạch, 2 vạch tô đặc, “Còn 4 câu sai hoặc chưa học.”
  - FactRow {16,552 · 379x44}: icon info 24, “Bài này chưa kiểm nói và viết chữ”, “Từ chặng 3 trở đi cũng chưa kiểm.”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Học chặng 2”
  - AppButton [text] {16,807 · 379x52}: “Bắt đầu từ chặng 1”

## 4. Code tham khảo

Không có.
