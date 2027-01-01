# SỐ LIỆU THIẾT KẾ: LessonScreen_speech-failed_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-6023
- Frame: `1:6023`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1Line` #0089B5, `tone1` #006A88, `tone2Line` #C26F00, `tone2` #8C5000, `error` #B52A0B, `success` #1B7438, `surface` #FFFFFF, `onSurface` #12152B, `errorContainer` #FFE6DE, `onErrorContainer` #7F1B04, `surfaceVariant` #E6E9F3, `outline` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `bodyLarge` 16/24, 500, `labelLarge` 16/24, 700, `titleSmall` 16/24, 600, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `headlineSmall` 24/32, 700, `hanziMedium` 28/36, 700, `bodyMedium` 14/20, 500 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 57,1%, “8/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x695}; vừa khung, không phải cuộn)

- Cột `sp-prompt` {0,80 · 411x180}, đệm trên 4 (xs), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 8 (sm)
  - Tiêu đề {16,84 · 379x24} “Đọc to từ này”: titleMedium, onBackground
  - Hàng `sp-line` {16,116 · 379x116}, xếp ngang, cách 16 (md)
    - ToneWord [large] {16,116 · 152x116}: 中 zhōng (thanh 1), 国 guó (thanh 2)
    - Chữ {184,176 · 139x56} “Trung Quốc”: bodyLarge, onSurfaceVariant, căn trục chính đầu, trục phụ giữa, cao tối thiểu 56
    - AudioButton {339,176 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng mẫu”)
  - SyllableScores {16,236 · 379x24}: icon close 18, “46”, icon check 18, “82” (ghi đè: xếp ngang, cách 8 (sm))
- SpeechCard {16,268 · 379x379}
  - SpeechVerdict {32,284 · 347x58}
    - Hàng `k.bad` {32,284 · 347x24}, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
      - Icon close 18 {32,287 · 18x18}, màu error
      - Chữ {54,284 · 140x24} “Chưa đạt, 64 điểm”: titleSmall, error
      - Chữ {318,284 · 61x24} “中zhōng”, đẩy về cuối hàng; trong đó “中” hanziInline; “zhōng” pinyinSmall
    - Tiêu đề {32,310 · 347x32} “Âm đầu zh, nghe như z”: headlineSmall, onSurface
  - SpeechPartTable {32,354 · 347x241}: “Âm đầu”, “Vần”, “中”, “zh”, icon close 18, “24”, “ong”, icon check 18, “80”, “国”, “g”, icon check 18, “86”, “uo”, icon check 18, “80”
  - TipRow {32,607 · 347x24}: icon lightbulb 24, “Cong đầu lưỡi lên khi bắt đầu chữ này.”
- Cột `sp-compare` {16,655 · 379x120}, lề ngoài trên 8 (sm), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 8 (sm)
  - CompareRow {16,655 · 379x56}: AudioButton {16,655 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng bạn”), “Giọng bạn”, Waveform {180,667 · 215x32}: 18 vạch, 0 vạch đã phát
  - CompareRow {16,719 · 379x56}: AudioButton {16,719 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng mẫu”), “Giọng mẫu”, Waveform {180,731 · 215x32}: 18 vạch, 0 vạch đã phát

### Ghim đáy (vùng {0,775 · 411x116}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,775 · 411x92}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - Chữ {16,783 · 379x20} “Còn 3 lượt chấm hôm nay”: bodyMedium, onSurfaceVariant, căn giữa
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Đi tiếp”
    - AppButton [primary] {210,807 · 186x52}: icon mic_fill 24, “Đọc lại” (ghi đè: xếp ngang, cách 8 (sm))

## 4. Code tham khảo

Không có.
