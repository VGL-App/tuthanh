# SỐ LIỆU THIẾT KẾ: LessonScreen_tone-contrast_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7755
- Frame: `1:7755`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `labelLarge` 16/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `bodyLarge` 16/24, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 292x8}: đầy 41,7%, “5/12”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Bạn nghe thấy từ nào?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - ListenPrompt {16,270 · 379x208} (trong vùng {16,124 · 379x501} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc)
    - AudioButton {136,270 · 140x140}: icon volume_up 48 (ghi đè: bo góc 24 (lg)) (nhãn đọc “Nghe”)
    - AppButton [text hug] {130,426 · 151x52}: icon speed 24, “Nghe chậm” (ghi đè: xếp ngang, cách 8 (sm))
  - Lưới `duo` {16,641 · 379x150}, lưới 185,5 / 185,5, cách 8 (sm)
    - AnswerOption [big] {16,641 · 186x150}: “mǎi”, “买”, “mua”
    - AnswerOption [big] {210,641 · 186x150}: “mài”, “卖”, “bán”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
