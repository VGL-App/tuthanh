# SỐ LIỆU THIẾT KẾ: LessonScreen_loading_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1582
- Frame: `1:1582`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `surfaceContainerHighest` #DDE1EE, `onSurfaceVariant` #505672 |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `bodyMedium` 14/20, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), “Đây là cái gì?”

### Nội dung (vùng {0,80 · 411x751}; vừa khung, không phải cuộn)

- Cột {0,80 · 411x480}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 16 (md)
  - Skeleton [line] {16,84 · 190x24}
  - Skeleton [asked] {16,124 · 303x236}
  - Cột `answers` {16,376 · 379x184}, xếp dọc, cách 8 (sm)
    - Skeleton [choice] {16,376 · 379x56}
    - Skeleton [choice] {16,440 · 379x56}
    - Skeleton [choice] {16,504 · 379x56}

### Ghim đáy (vùng {0,831 · 411x60}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,831 · 411x36}, đệm dọc 8 (sm), ngang 16 (md)
  - Chữ {16,839 · 379x20} “Đang tải bài và âm thanh”: bodyMedium, onSurfaceVariant, căn giữa

## 4. Code tham khảo

Không có.
