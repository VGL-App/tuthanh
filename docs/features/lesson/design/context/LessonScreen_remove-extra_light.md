# SỐ LIỆU THIẾT KẾ: LessonScreen_remove-extra_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-4396
- Frame: `1:4396`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `headlineMedium` 28/36, 800, `pinyinSmall` 14/20, 600, `hanziLarge` 56/64, 900, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 83,3%, “10/12”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Chạm để gạch từ thừa”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage.block` {16,124 · 379x667}, xếp dọc, cách 24 (lg), căn trục chính giữa, trục phụ giãn, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
    - Chữ {16,358 · 379x36} “Tôi là học sinh.”: headlineMedium, onBackground
    - Lưới `tiles` {16,418 · 379x140}, lưới 76,8 / 76,8 / 76,8 / 124,8, cách 8 (sm)
      - WordTile [default] {16,418 · 77x140}: “wǒ”, “我” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), cao tối thiểu 140, không rộng tối thiểu; phần `p` lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0; phần `span` chữ hanziLarge chỉnh thành 48/48, đậm 900)
      - WordTile [default] {101,418 · 77x140}: “hǎo”, “好” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), cao tối thiểu 140, không rộng tối thiểu; phần `p` lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0; phần `span` chữ hanziLarge chỉnh thành 48/48, đậm 900)
      - WordTile [default] {186,418 · 77x140}: “shì”, “是” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), cao tối thiểu 140, không rộng tối thiểu; phần `p` lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0; phần `span` chữ hanziLarge chỉnh thành 48/48, đậm 900)
      - WordTile [default] {270,418 · 125x140}: “xuésheng”, “学生” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), cao tối thiểu 140, không rộng tối thiểu; phần `p` lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0; phần `span` chữ hanziLarge chỉnh thành 48/48, đậm 900)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
