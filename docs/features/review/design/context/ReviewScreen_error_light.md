# SỐ LIỆU THIẾT KẾ: ReviewScreen_error_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9387
- Frame: `1:9387`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `errorContainer` #FFE6DE, `onErrorContainer` #7F1B04, `onSurfaceVariant` #505672, `primary` #2338DB, `onPrimary` #FFFFFF, `surface` #FFFFFF, `outlineVariant` #D0D5E4 |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `bodyLarge` 16/24, 500, `labelLarge` 16/24, 700, `labelMedium` 13/16, 600 |
| Khoảng cách | `xxs` 2, `xs` 4, `sm` 8, `md` 16, `lg` 24, `xl` 32 |
| Bán kính | `md` 16, `lg` 24 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- TopBar {0,24 · 411x56}: “Ôn tập” (ghi đè: đệm dọc 0, ngang 16 (md))

### Nội dung (vùng {0,80 · 411x655}; vừa khung, không phải cuộn)

- StateMessage [bad] {0,298 · 411x220} (trong vùng {0,80 · 411x655} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc)
  - Hàng `art` {166,330 · 80x80}, nền errorContainer, bo góc 24 (lg), lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, căn trục chính giữa, trục phụ giữa
    - Icon cloud_off 32 {190,354 · 32x32}, màu onErrorContainer
  - Tiêu đề {79,426 · 254x28} “Không tải được phần ôn”: titleLarge, onBackground, căn giữa
  - Chữ {31,462 · 349x24} “Máy chủ chưa trả lời. Lịch ôn của bạn vẫn còn.”: bodyLarge, onSurfaceVariant, căn giữa

### Ghim đáy (vùng {0,735 · 411x68})

- Cột `actions.col.gap-xs` {0,735 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,743 · 379x52}: “Thử lại”

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

## 4. Code tham khảo

Không có.
