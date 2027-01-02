# SỐ LIỆU THIẾT KẾ: MistakesScreen_empty_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9547
- Frame: `1:9547`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onSurfaceVariant` #505672, `primary` #2338DB, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `bodyLarge` 16/24, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `lg` 24, `xl` 32 |
| Bán kính | `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon arrow_back 24 (nhãn đọc “Quay lại”), “Sổ lỗi sai”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- StateMessage {0,318 · 411x244} (trong vùng {0,80 · 411x719} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc)
  - Hàng `art` {166,350 · 80x80}, nền primaryContainer, bo góc 24 (lg), lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, căn trục chính giữa, trục phụ giữa
    - Icon inbox 32 {190,374 · 32x32}, màu onPrimaryContainer
  - Tiêu đề {121,446 · 169x28} “Chưa có câu sai”: titleLarge, onBackground, căn giữa
  - Chữ {24,482 · 363x48} “Câu trả lời sai và câu nói bạn bỏ qua sẽ nằm ở đây, chia theo kỹ năng, để luyện lại.”: bodyLarge, onSurfaceVariant, căn giữa

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Học bài 3: Đây là cái gì?”

## 4. Code tham khảo

Không có.
