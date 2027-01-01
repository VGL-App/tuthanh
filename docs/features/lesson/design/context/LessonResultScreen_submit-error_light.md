# SỐ LIỆU THIẾT KẾ: LessonResultScreen_submit-error_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3269
- Frame: `1:3269`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `tone1Container` #4FC9F2, `onToneContainer` #12152B, `errorContainer` #FFE6DE, `onErrorContainer` #7F1B04, `surface` #FFFFFF, `onBackground` #12152B, `onSurfaceVariant` #505672, `tone1` #006A88, `tone5` #505672, `tone2Container` #FFB52E, `tone2` #8C5000, `primary` #2338DB, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `displayMedium` 45/52, 800, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [good tone1] {0,24 · 411x228}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 186x80}, màu onToneContainer
    - Đường thanh 5 {210,48 · 186x80}, màu onToneContainer
  - Hàng `k` {16,144 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon check 24 {16,144 · 24x24}, màu onToneContainer
    - Chữ “Đạt bài 3”: titleMedium, onToneContainer
  - ScoreLine {16,176 · 379x52}: “92%”, “điểm bài”, “Cần đạt từ 80%”
- Cột `stack` {0,252 · 411x484}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - InfoCard {16,272 · 379x96} (ghi đè: nền errorContainer)
    - Icon cloud_off 32 {32,304 · 32x32}, màu onErrorContainer
    - Khối `grow` {76,288 · 303x64}
      - Chữ {76,288 · 303x24} “Chưa gửi được kết quả”: titleSmall, onErrorContainer
      - Chữ {76,312 · 303x40} “Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở.”: bodyMedium, onErrorContainer
  - InfoCard {16,384 · 379x76}
    - Icon mic 32 {32,406 · 32x32}, màu onBackground
    - Khối `grow` {76,400 · 303x44}
      - Chữ {76,400 · 303x24} “Điểm nói: 78%”: titleSmall, onBackground
      - Chữ {76,424 · 303x20} “3 câu nói, không tính vào điểm bài”: bodyMedium, onSurfaceVariant
  - Tiêu đề {16,476 · 379x24} “3 từ mới”: titleMedium, onBackground
  - WordRow {16,516 · 379x56}: đường thanh 1, 5, “东西”, “dōngxi”, “đồ vật”
  - WordRow {16,588 · 379x56}: đường thanh 1, “书”, “shū”, “sách”
  - WordRow {16,660 · 379x56}: đường thanh 2, 5, “什么”, “shénme”, “cái gì”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Gửi lại”
  - AppButton [text] {16,807 · 379x52}: “Về lộ trình”

## 4. Code tham khảo

Không có.
