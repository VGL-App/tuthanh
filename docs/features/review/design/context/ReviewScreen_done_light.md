# SỐ LIỆU THIẾT KẾ: ReviewScreen_done_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9270
- Frame: `1:9270`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `onFocus` #FFFFFF, `onFocusVariant` #DCE1FF, `primary` #2338DB, `onBackground` #12152B, `onSurfaceVariant` #505672, `tone3Container` #AC92FF, `onToneContainer` #12152B, `tone3` #5F3FD3, `tone1` #006A88, `tone2Container` #FFB52E, `tone2` #8C5000, `tone5` #505672, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `displayLarge` 57/64, 800, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd` 12, `md` 16, `mdl` 20, `lg` 24, `xl` 32 |
| Bán kính | `xs` 4, `md` 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- DuePanel {0,24 · 411x184} (ghi đè: xếp dọc, cách 16 (md))
  - Hàng {16,44 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon check 24 {16,44 · 24x24}, màu onFocus
    - Chữ “Đã ôn xong 12 từ”: titleMedium, onFocus
  - Hàng {16,84 · 379x64}, xếp ngang, cách 32 (xl), căn trục chính đầu, trục phụ giữa
    - ScoreLine {16,84 · 119x64}: “9”, “nhớ ngay” (ghi đè: phần `b` chữ displayLarge, màu chữ onFocus; phần `span` màu chữ onFocus)
    - ScoreLine {167,84 · 85x64}: “3”, “quên” (ghi đè: phần `b` chữ displayLarge, màu chữ onFocus; phần `span` màu chữ onFocus)
  - WordCells {16,164 · 379x24}: 12 ô, 9 ô tô đặc
- Cột `stack` {0,208 · 411x424}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - FactRow {16,228 · 379x44}: icon schedule 24, “Lần ôn tới: ngày mai, 5 từ”, “Có cả 3 từ quên, dù hỏi lại đã nhớ.”
  - FactRow {16,288 · 379x44}: icon calendar_today_fill 24, “Chuỗi 6 ngày”, “Lượt ôn này đã tính cho hôm nay.”
  - Tiêu đề {16,348 · 379x24} “3 từ quên, đã hỏi lại ở cuối lượt”: titleMedium, onBackground
  - WordRow {16,388 · 379x64}: đường thanh 3, 1, “老师”, “lǎoshī”, “giáo viên”, “Nghĩa: hỏi lại đã nhớ”
  - WordRow {16,468 · 379x64}: đường thanh 2, 5, “学生”, “xuésheng”, “học sinh, sinh viên”, “Cách đọc: hỏi lại đã nhớ”
  - WordRow {16,548 · 379x64}: đường thanh 3, “好”, “hǎo”, “tốt”, “Cách viết: hỏi lại vẫn quên”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Học bài 3: Đây là cái gì?”
  - AppButton [text] {16,807 · 379x52}: “Về trang ôn tập”

## 4. Code tham khảo

Không có.
