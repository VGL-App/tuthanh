# SỐ LIỆU THIẾT KẾ: LessonScreen_write-character-wrong-order_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-4311
- Frame: `1:4311`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone3` #5F3FD3, `surface` #FFFFFF, `error` #B52A0B, `outline` #747A96, `onSurface` #12152B, `onError` #FFFFFF, `onPrimary` #FFFFFF, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 197x8}: đầy 85,7%, “12/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task.ink` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Viết đè lên chữ mờ”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage` {16,124 · 379x667}, xếp dọc, cách 16 (md), căn trục chính chia đều, trục phụ giãn, chiếm phần cao còn lại, khoảng trống chia đều trước, giữa và sau các phần
    - Hàng `cue` {16,161 · 379x56}, xếp ngang, cách 16 (md), căn trục chính hai đầu, trục phụ giữa
      - Hàng {16,169 · 93x40}, xếp ngang, tự xuống hàng, cách 12 (smd), căn trục chính đầu, trục phụ theo dòng chữ
        - Chữ {16,169 · 57x40} “hǎo”: pinyinLarge, tone3
        - Chữ {85,181 · 24x24} “tốt”: titleMedium, onBackground
      - AudioButton {339,161 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
    - WritingPad [wrongstroke] {16,270 · 379x384}: lưới và nét chữ theo mẫu (xem components.md), icon error 24, “Chưa tới nét 5”, “Viết nét 3 trước, bắt đầu ở chấm xanh.” (ghi đè: phần `svg` màu theo từng nét: outlineVariant, outline, onSurface, error, onError, primary, onPrimary)
    - Hàng `tools` {16,706 · 379x48}, xếp ngang, cách 8 (sm), căn trục chính giữa, trục phụ giãn
      - AppChip {116,712 · 80x36}: icon lightbulb 18, “Gợi ý”
      - AppChip {204,712 · 90x36}: icon replay 18, “Viết lại”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
