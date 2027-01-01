# SỐ LIỆU THIẾT KẾ: LessonResultScreen_reminder-prompt_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3566
- Frame: `1:3566`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `onFocus` #FFFFFF, `onBackground` #12152B, `outline` #747A96, `onSurface` #12152B, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surface` #FFFFFF, `onSurfaceVariant` #505672, `primary` #2338DB, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `headlineLarge` 32/40, 800, `bodyLarge` 16/24, 500, `titleMedium` 18/24, 700, `labelMedium` 13/16, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [focus] {0,24 · 411x256}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 89x80}, màu tone1OnFocus
    - Đường thanh 2 {113,48 · 89x80}, màu tone2OnFocus
    - Đường thanh 3 {210,48 · 89x80}, màu tone3OnFocus
    - Đường thanh 4 {306,48 · 89x80}, màu tone4OnFocus
  - Tiêu đề {16,144 · 379x80} “Nhắc bạn học mỗi ngày?”: headlineLarge, onFocus
  - Chữ {16,232 · 379x24} “Mỗi ngày một thông báo, vào giờ bạn chọn.”: bodyLarge, onFocus
- Cột `stack` {0,280 · 411x368}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,300 · 379x24} “Giờ nhắc”: titleMedium, onBackground
  - Hàng {16,340 · 379x48}, xếp ngang, tự xuống hàng, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - AppChip {16,346 · 53x36}: “7:00”
    - AppChip {77,346 · 59x36}: “12:00”
    - AppChip [on] {144,346 · 85x36}: icon check 18, “20:00”
    - AppChip {237,346 · 58x36}: “21:30”
  - SettingGroup {16,404 · 379x56}
    - SettingRow {16,404 · 379x56}: icon schedule 24, “Giờ khác”, icon chevron_right 24
  - Tiêu đề {16,476 · 379x24} “Thông báo sẽ như thế này”: titleMedium, onBackground
  - InfoCard {16,516 · 379x76}
    - Icon notifications 32 {32,538 · 32x32}, màu onBackground
    - Khối `grow` {76,532 · 254x44}
      - Chữ {76,532 · 254x24} “Tứ Thanh”: titleSmall, onBackground
      - Chữ {76,556 · 254x20} “Bài 2 đang chờ, khoảng 6 phút.”: bodyMedium, onSurfaceVariant
    - Chữ {342,546 · 37x16} “20:00”: labelMedium, onSurfaceVariant
  - Chữ {16,608 · 379x20} “Đổi giờ hoặc tắt trong mục Tôi.”: bodyMedium, onBackground

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Bật nhắc lúc 20:00”
  - AppButton [text] {16,807 · 379x52}: “Để sau”

## 4. Code tham khảo

Không có.
