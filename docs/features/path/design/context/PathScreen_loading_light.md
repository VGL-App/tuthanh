# SỐ LIỆU THIẾT KẾ: PathScreen_loading_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-2
- Frame: `1:2`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `outlineVariant` #D0D5E4, `primary` #2338DB, `onPrimary` #FFFFFF, `onSurfaceVariant` #505672 |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600 |
| Khoảng cách | `xxs`* 2, `sm` 8, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- HomeTopBar {0,24 · 411x56}: Skeleton {16,44 · 114x16}, Skeleton {266,44 · 129x16}

### Nội dung (vùng {0,80 · 411x723}; vừa khung, không phải cuộn)

- Khối {0,80 · 411x504}, đệm trên 8 (sm), phải 16 (md), dưới 0, trái 16 (md)
  - Cột `loading` {16,88 · 379x496}, xếp dọc, cách 16 (md)
    - Skeleton {16,88 · 152x16}
    - Skeleton [title] {16,120 · 265x32}
    - Hàng {16,168 · 379x56}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Skeleton [marker] {16,168 · 72x56}
      - Cột {104,176 · 291x40}, xếp dọc, cách 8 (sm)
        - Skeleton {104,176 · 116x16}
        - Skeleton {104,200 · 247x16}
    - Hàng {16,240 · 379x56}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Skeleton [marker] {16,240 · 72x56}
      - Cột {104,248 · 291x40}, xếp dọc, cách 8 (sm)
        - Skeleton {104,248 · 116x16}
        - Skeleton {104,272 · 247x16}
    - Hàng {16,312 · 379x56}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Skeleton [marker] {16,312 · 72x56}
      - Cột {104,320 · 291x40}, xếp dọc, cách 8 (sm)
        - Skeleton {104,320 · 116x16}
        - Skeleton {104,344 · 247x16}
    - Hàng {16,384 · 379x56}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Skeleton [marker] {16,384 · 72x56}
      - Cột {104,392 · 291x40}, xếp dọc, cách 8 (sm)
        - Skeleton {104,392 · 116x16}
        - Skeleton {104,416 · 247x16}
    - Hàng {16,456 · 379x56}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Skeleton [marker] {16,456 · 72x56}
      - Cột {104,464 · 291x40}, xếp dọc, cách 8 (sm)
        - Skeleton {104,464 · 116x16}
        - Skeleton {104,488 · 247x16}
    - Hàng {16,528 · 379x56}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
      - Skeleton [marker] {16,528 · 72x56}
      - Cột {104,536 · 291x40}, xếp dọc, cách 8 (sm)
        - Skeleton {104,536 · 116x16}
        - Skeleton {104,560 · 247x16}

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

## 4. Code tham khảo

Không có.
