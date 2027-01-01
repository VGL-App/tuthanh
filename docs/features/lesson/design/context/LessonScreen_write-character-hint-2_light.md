# SỐ LIỆU THIẾT KẾ: LessonScreen_write-character-hint-2_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8483
- Frame: `1:8483`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone4` #B0107A, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `onPrimary` #FFFFFF, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 197x8}: đầy 85,7%, “12/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task.ink` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Viết theo mũi tên”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage` {16,124 · 379x667}, xếp dọc, cách 16 (md), căn trục chính chia đều, trục phụ giãn, chiếm phần cao còn lại, khoảng trống chia đều trước, giữa và sau các phần
    - Hàng `cue` {16,161 · 379x56}, xếp ngang, cách 16 (md), căn trục chính hai đầu, trục phụ giữa
      - Hàng {16,169 · 105x40}, xếp ngang, tự xuống hàng, cách 12 (smd), căn trục chính đầu, trục phụ theo dòng chữ
        - Chữ {16,169 · 38x40} “dà”: pinyinLarge, tone4
        - Chữ {66,181 · 54x24} “to, lớn”: titleMedium, onBackground
      - AudioButton {339,161 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
    - WritingPad {16,270 · 379x384}: lưới và nét chữ theo mẫu (xem components.md), “Nét 2/3”, “Bắt đầu ở chấm xanh, viết theo mũi tên.” (ghi đè: phần `svg` màu theo từng nét: outlineVariant, primary, onSurface, onPrimary)
    - Hàng `tools` {16,706 · 379x48}, xếp ngang, cách 8 (sm), căn trục chính giữa, trục phụ giãn
      - AppChip {116,712 · 80x36}: icon lightbulb 18, “Gợi ý”
      - AppChip {204,712 · 90x36}: icon replay 18, “Viết lại”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
