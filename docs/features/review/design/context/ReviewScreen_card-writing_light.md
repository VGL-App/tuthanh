# SỐ LIỆU THIẾT KẾ: ReviewScreen_card-writing_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9194
- Frame: `1:9194`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onSurface` #12152B, `tone3` #5F3FD3, `outline` #747A96, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `labelLarge` 16/24, 700, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd` 12, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát lượt ôn”), ProgressBar {56,48 · 295x8}: đầy 83,3%, “10/12” (ghi đè: đệm trên 0, phải 8 (sm), dưới 0, trái 4 (xs))

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- ReviewDeck {16,80 · 379x707}
  - ReviewCard [write] {16,80 · 379x707}
    - SkillTag {143,96 · 126x40}: icon draw 18, “Cách viết”
    - Tiêu đề {150,152 · 112x24} “Viết chữ này”: titleMedium, onSurface, căn giữa
    - Cột `mid` {32,192 · 347x579}, xếp dọc, cách 16 (md), căn trục chính giữa, trục phụ giữa, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
      - Hàng `cue` {32,284 · 347x48}, xếp ngang, cách 16 (md), căn trục chính hai đầu, trục phụ giữa
        - Hàng `k` {32,288 · 93x40}, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ theo dòng chữ
          - Chữ {32,288 · 57x40} “hǎo”: pinyinLarge, tone3, căn giữa
          - Chữ {101,300 · 24x24} “tốt”: titleMedium, onSurface, căn giữa
        - Hàng {201,284 · 178x48}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
          - AppChip {201,290 · 80x36}: icon lightbulb 18, “Gợi ý”
          - AppChip {289,290 · 90x36}: icon replay 18, “Viết lại”
      - WritingPad {40,348 · 330x332}: lưới và nét chữ theo mẫu (xem components.md), “Nét 5/6”, “Đủ nét, app đề xuất Quên hay Nhớ. Bạn sửa được.” (ghi đè: phần `svg` màu theo từng nét: outlineVariant, onSurface; phần `p` căn trục chính đầu, trục phụ giữa, không cao tối thiểu; phần `span` màu chữ onSurface)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Quên”
    - AppButton [primary disabled] {210,807 · 186x52}: “Nhớ”

## 4. Code tham khảo

Không có.
