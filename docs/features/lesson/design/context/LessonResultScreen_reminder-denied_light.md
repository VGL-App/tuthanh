# SỐ LIỆU THIẾT KẾ: LessonResultScreen_reminder-denied_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3643
- Frame: `1:3643`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `surfaceVariant` #E6E9F3, `onSurface` #12152B, `onBackground` #12152B, `surface` #FFFFFF, `primary` #2338DB, `onPrimary` #FFFFFF, `onSurfaceVariant` #505672 |
| Kiểu chữ (cỡ/dòng, đậm) | `headlineLarge` 32/40, 800, `bodyLarge` 16/24, 500, `titleMedium` 18/24, 700, `labelMedium` 13/16, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [flat] {0,24 · 411x176}
  - Icon notifications 48 {16,48 · 48x48}, màu onSurface
  - Tiêu đề {16,104 · 379x40} “Chưa nhắc học được”: headlineLarge, onSurface
  - Chữ {16,152 · 379x24} “Máy chưa cho phép app gửi thông báo.”: bodyLarge, onSurface
- Cột `stack` {0,200 · 411x348}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,220 · 379x24} “Cách bật”: titleMedium, onBackground
  - Cột {16,260 · 379x148}, nền surface, bo góc 16 (md), đệm 16 (md), xếp dọc, cách 16 (md)
    - Hàng {32,276 · 347x28}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Chữ {32,276 · 28x28} “1”: labelMedium, onPrimary, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
      - Chữ {76,278 · 303x24} “Chạm “Mở cài đặt thông báo”.”: bodyLarge, onBackground
    - Hàng {32,320 · 347x28}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Chữ {32,320 · 28x28} “2”: labelMedium, onPrimary, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
      - Chữ {76,322 · 303x24} “Bật thông báo cho Tứ Thanh.”: bodyLarge, onBackground
    - Hàng {32,364 · 347x28}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Chữ {32,364 · 28x28} “3”: labelMedium, onPrimary, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
      - Chữ {76,366 · 303x24} “Quay lại app. Lời nhắc lúc 20:00 tự bật.”: bodyLarge, onBackground
  - FactRow {16,424 · 379x44}: icon schedule 24, “Giờ nhắc vẫn là 20:00”, “Mỗi ngày một thông báo”
  - FactRow {16,484 · 379x44}: icon check 24, “Không bật vẫn học bình thường”, “Muốn bật sau thì vào Tôi, Cài đặt, Nhắc học”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Mở cài đặt thông báo”
  - AppButton [text] {16,807 · 379x52}: “Để sau”

## 4. Code tham khảo

Không có.
