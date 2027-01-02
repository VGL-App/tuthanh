# SỐ LIỆU THIẾT KẾ: ReviewScreen_loading_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8665
- Frame: `1:8665`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `outlineVariant` #D0D5E4, `onSurfaceVariant` #505672, `primary` #2338DB, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `labelMedium` 13/16, 600 |
| Khoảng cách | `xxs` 2, `xs` 4, `sm` 8, `md` 16, `mdl` 20, `lg` 24 |
| Bán kính | `sm` 8, `md` 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: “Ôn tập” (ghi đè: đệm dọc 0, ngang 16 (md))

### Nội dung (vùng {0,80 · 411x723}; vừa khung, không phải cuộn)

- Skeleton {0,80 · 411x140} (ghi đè: không bo góc)
- Cột `stack` {0,220 · 411x384}, đệm dọc 20 (mdl), ngang 16 (md)
  - Cột `loading` {16,240 · 379x344}, xếp dọc, cách 16 (md)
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
