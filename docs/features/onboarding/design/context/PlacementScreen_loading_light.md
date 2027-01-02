# SỐ LIỆU THIẾT KẾ: PlacementScreen_loading_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3968
- Frame: `1:3968`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `outline` #747A96, `onSurfaceVariant` #505672, `primary` #2338DB |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `lg` 24 |
| Bán kính | `sm` 8, `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài kiểm tra”), “Kiểm tra đầu vào”

### Nội dung (vùng {0,80 · 411x695}; vừa khung, không phải cuộn)

- Cột {0,80 · 411x504}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 16 (md)
  - Skeleton [line] {16,84 · 190x24}
  - Skeleton [asked] {16,124 · 303x236}
  - Cột `answers` {16,376 · 379x208}, xếp dọc, cách 8 (sm)
    - Skeleton [choice] {16,376 · 379x64} (ghi đè: nền surface, viền 1 (hair) outline, đệm dọc 8 (sm), ngang 16 (md), căn trục chính đầu, trục phụ giữa, cao tối thiểu 64)
    - Skeleton [choice] {16,448 · 379x64} (ghi đè: nền surface, viền 1 (hair) outline, đệm dọc 8 (sm), ngang 16 (md), căn trục chính đầu, trục phụ giữa, cao tối thiểu 64)
    - Skeleton [choice] {16,520 · 379x64} (ghi đè: nền surface, viền 1 (hair) outline, đệm dọc 8 (sm), ngang 16 (md), căn trục chính đầu, trục phụ giữa, cao tối thiểu 64)

### Ghim đáy (vùng {0,775 · 411x116}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,775 · 411x92}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - Chữ {16,783 · 379x20} “Đang tải 12 câu hỏi”: bodyMedium, onSurfaceVariant, căn giữa
  - AppButton [text] {16,807 · 379x52}: “Bỏ qua, học từ bài 1”

## 4. Code tham khảo

Không có.
