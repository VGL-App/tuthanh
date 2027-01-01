# SỐ LIỆU THIẾT KẾ: CheckpointScreen_failed_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1500
- Frame: `1:1500`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `surfaceVariant` #E6E9F3, `outline` #747A96, `onSurface` #12152B, `onBackground` #12152B, `tone3Container` #AC92FF, `onToneContainer` #12152B, `tone3` #5F3FD3, `tone1` #006A88, `onSurfaceVariant` #505672, `tone1Container` #4FC9F2, `tone5` #505672, `primary` #2338DB, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `displayMedium` 45/52, 800, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [flat tone1] {0,24 · 411x228}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 89x80}, màu outline
    - Đường thanh 2 {113,48 · 89x80}, màu outline
    - Đường thanh 3 {210,48 · 89x80}, màu outline
    - Đường thanh 4 {306,48 · 89x80}, màu outline
  - Hàng `k` {16,144 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon flag 24 {16,144 · 24x24}, màu onSurface
    - Chữ “Chưa vượt chặng 2”: titleMedium, onSurface
  - ScoreLine {16,176 · 379x52}: “5”, “câu sai”, “Được sai tối đa 4 câu” (ghi đè: phần `b` màu chữ onSurface; phần `span` màu chữ onSurface; phần `small` màu chữ onSurface)
- Cột `stack` {0,252 · 411x280}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,272 · 379x24} “Nên học lại hai bài này”: titleMedium, onBackground
  - WordRow {16,312 · 379x64}: đường thanh 3, 1, “老师”, “lǎoshī”, “Bài 2: Bạn là giáo viên à?”, “Sai 3 câu”
  - WordRow {16,392 · 379x64}: đường thanh 1, 5, “东西”, “dōngxi”, “Bài 3: Đây là cái gì?”, “Sai 2 câu”
  - Chữ {16,472 · 379x40} “Học xong hai bài rồi thi lại. Tiến độ cũ của bạn vẫn giữ nguyên.”: bodyMedium, onBackground

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Về lộ trình”
  - AppButton [text] {16,807 · 379x52}: “Thi lại”

## 4. Code tham khảo

Không có.
