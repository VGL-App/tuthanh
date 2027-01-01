# SỐ LIỆU THIẾT KẾ: PathScreen_error_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1204
- Frame: `1:1204`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `errorContainer` #FFE6DE, `onErrorContainer` #7F1B04, `onSurfaceVariant` #505672, `onPrimary` #FFFFFF, `surface` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `titleLarge` 22/28, 700, `bodyLarge` 16/24, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `md` 16, `lg` 24, `xl` 32 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- HomeTopBar {0,24 · 411x56}: icon calendar_today_fill 24, “5 ngày”, “Hôm nay 6/10 phút”, ProgressBar {259,58 · 136x8}: đầy 60%

### Nội dung (vùng {0,80 · 411x723}; vừa khung, không phải cuộn)

- StateMessage [bad] {0,294 · 411x296} (trong vùng {0,80 · 411x723} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc)
  - Hàng `art` {166,326 · 80x80}, nền errorContainer, bo góc 24 (lg), lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, căn trục chính giữa, trục phụ giữa
    - Icon cloud_off 32 {190,350 · 32x32}, màu onErrorContainer
  - Tiêu đề {84,422 · 242x28} “Không tải được lộ trình”: titleLarge, onBackground, căn giữa
  - Chữ {31,458 · 350x24} “Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn.”: bodyLarge, onSurfaceVariant, căn giữa
  - AppButton [primary hug] {163,506 · 84x52}: “Thử lại”

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

## 4. Code tham khảo

Không có.
