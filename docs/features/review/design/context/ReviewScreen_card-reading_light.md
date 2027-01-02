# SỐ LIỆU THIẾT KẾ: ReviewScreen_card-reading_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9083
- Frame: `1:9083`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onSurface` #12152B, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `labelLarge` 16/24, 700, `titleMedium` 18/24, 700, `hanziDisplay` 136/144, 900, `bodyLarge` 16/24, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd` 12, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát lượt ôn”), ProgressBar {56,48 · 302x8}: đầy 58,3%, “7/12” (ghi đè: đệm trên 0, phải 8 (sm), dưới 0, trái 4 (xs))

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- ReviewDeck {16,80 · 379x707}
  - ReviewCard {16,80 · 379x707}
    - SkillTag {142,96 · 126x40}: icon record_voice_over 18, “Cách đọc”
    - Tiêu đề {117,152 · 178x24} “Từ này đọc thế nào?”: titleMedium, onSurface, căn giữa
    - Cột `mid` {32,192 · 347x579}, xếp dọc, cách 16 (md), căn trục chính giữa, trục phụ giữa, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
      - ToneWord [display] {62,390 · 288x144}: 学, 生; không có đường thanh (ghi đè: phần `h` màu chữ onSurface)
      - Chữ {86,550 · 239x24} “Đọc lên rồi lật thẻ để nghe mẫu.”: bodyLarge, onSurfaceVariant, căn giữa

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Lật thẻ”

## 4. Code tham khảo

Không có.
