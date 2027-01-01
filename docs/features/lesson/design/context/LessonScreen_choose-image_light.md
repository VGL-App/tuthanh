# SỐ LIỆU THIẾT KẾ: LessonScreen_choose-image_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7619
- Frame: `1:7619`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone3Line` #7F57F5, `tone3` #5F3FD3, `tone1Line` #0089B5, `tone1` #006A88, `surface` #FFFFFF, `outline` #747A96, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 202x8}: đầy 14,3%, “2/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Chọn hình đúng với từ này”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Hàng {16,222 · 379x116} (trong vùng {16,124 · 379x311} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc), xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - ToneWord [large] {16,222 · 152x116}: 老 lǎo (thanh 3), 师 shī (thanh 1)
    - AudioButton {339,252 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
  - Lưới `pics` {16,451 · 379x340}, lưới 185,5 / 185,5, cách 8 (sm)
    - PictureOption {16,451 · 186x166} (nhãn đọc “Hình 1”)
    - PictureOption {210,451 · 186x166} (nhãn đọc “Hình 2”)
    - PictureOption {16,625 · 186x166} (nhãn đọc “Hình 3”)
    - PictureOption {210,625 · 186x166} (nhãn đọc “Hình 4”)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
