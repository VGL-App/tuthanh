# SỐ LIỆU THIẾT KẾ: CheckpointScreen_passed_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1406
- Frame: `1:1406`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `onFocus` #FFFFFF, `onBackground` #12152B, `surface` #FFFFFF, `primary` #2338DB, `tone1` #006A88, `onSurfaceVariant` #505672, `outline` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `displayMedium` 45/52, 800, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [focus] {0,24 · 411x228}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 89x80}, màu tone1OnFocus
    - Đường thanh 2 {113,48 · 89x80}, màu tone2OnFocus
    - Đường thanh 3 {210,48 · 89x80}, màu tone3OnFocus
    - Đường thanh 4 {306,48 · 89x80}, màu tone4OnFocus
  - Hàng `k` {16,144 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon check 24 {16,144 · 24x24}, màu onFocus
    - Chữ “Đã vượt chặng 2”: titleMedium, onFocus
  - ScoreLine {16,176 · 379x52}: “18/20”, “câu đúng”, “Cần đúng từ 16 câu” (ghi đè: phần `b` màu chữ onFocus; phần `span` màu chữ onFocus; phần `small` màu chữ onFocus)
- Khối {0,252 · 411x220}, đệm trên 20 (mdl), phải 0, dưới 0, trái 0
  - Tiêu đề {0,272 · 411x24} “Chặng 3 đã mở”: titleMedium, onBackground, đệm dọc 0, ngang 16 (md)
  - Khối `path` {0,296 · 411x176}
    - Milestone [available] {0,296 · 411x88}: đường thanh 1, “书”, “shū”, “Ở trường”, “Bài 1, 6 phút”
    - Milestone [locked] {0,384 · 411x88}: đường thanh 4, “大”, “dà”, “To và nhỏ”, icon lock 18, “Xong bài 1 để mở”
- Cột `stack` {0,472 · 411x72}, đệm trên 8 (sm), phải 16 (md), dưới 20 (mdl), trái 16 (md)
  - FactRow {16,480 · 379x44}: icon history 24, “2 câu sai đã vào ôn tập”, “Các bài của chặng 2 vẫn mở để xem lại”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Học chặng 3”
  - AppButton [text] {16,807 · 379x52}: “Về lộ trình”

## 4. Code tham khảo

Không có.
