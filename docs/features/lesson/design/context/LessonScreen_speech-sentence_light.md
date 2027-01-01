# SỐ LIỆU THIẾT KẾ: LessonScreen_speech-sentence_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-6559
- Frame: `1:6559`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surface` #FFFFFF, `tone4` #B0107A, `success` #1B7438, `tone1` #006A88, `error` #B52A0B, `onSurface` #12152B, `errorContainer` #FFE6DE, `onErrorContainer` #7F1B04, `surfaceVariant` #E6E9F3, `outline` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `labelLarge` 16/24, 700, `bodyLarge` 16/24, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `headlineSmall` 24/32, 700, `hanziMedium` 28/36, 700, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 92,9%, “13/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x695}; vừa khung, không phải cuộn)

- Cột `sp-prompt` {0,80 · 411x232}, đệm trên 4 (xs), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 8 (sm)
  - Tiêu đề {16,84 · 379x24} “Nói cả câu”: titleMedium, onBackground
  - SentenceScores {16,116 · 379x132}: “zhè”, “这”, icon check 18, “92”, “shì”, “是”, icon check 18, “90”, “shū”, “书”, icon close 18, “61” (ghi đè: phần `tN` chữ pinyinMedium)
  - SentenceSummary {16,256 · 379x56}
    - Khối {16,260 · 307x48}
      - Hàng {16,260 · 307x24}, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
        - Icon check 18 {16,263 · 18x18}, màu success
        - Chữ “Đạt, 81 điểm”: titleMedium, success
      - Chữ {16,284 · 307x24} “Đây là sách.”: bodyLarge, onSurfaceVariant
    - AudioButton {339,256 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng mẫu”)
- SpeechCard {16,320 · 379x327} (ghi đè: căn trục chính chia đều, trục phụ giãn, chiếm phần cao còn lại, khoảng trống chia đều trước, giữa và sau các phần)
  - SpeechVerdict {32,360 · 347x58}
    - Hàng `k.bad` {32,360 · 347x24}, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
      - Icon close 18 {32,363 · 18x18}, màu error
      - Chữ {54,360 · 44x24} “书shū”; trong đó “书” hanziInline, onSurface; “shū” pinyinSmall
    - Tiêu đề {32,386 · 347x32} “Âm đầu sh, nghe như s”: headlineSmall, onSurface
  - SpeechPartTable {32,454 · 347x92}: “Âm đầu”, “Vần”, “书”, “sh”, icon close 18, “41”, “u”, icon check 18, “88” (ghi đè: không chiếm phần cao còn lại)
  - TipRow {32,583 · 347x24}: icon lightbulb 24, “Cong đầu lưỡi lên khi bắt đầu chữ này.”
- Cột `sp-compare` {16,655 · 379x120}, lề ngoài trên 8 (sm), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 8 (sm)
  - CompareRow {16,655 · 379x56}: AudioButton {16,655 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng bạn”), “Giọng bạn”, Waveform {180,667 · 215x32}: 18 vạch, 0 vạch đã phát
  - CompareRow {16,719 · 379x56}: AudioButton {16,719 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng mẫu”), “Giọng mẫu”, Waveform {180,731 · 215x32}: 18 vạch, 0 vạch đã phát

### Ghim đáy (vùng {0,775 · 411x116}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,775 · 411x92}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - Chữ {16,783 · 379x20} “Chạm một chữ để xem âm đầu và vần”: bodyMedium, onSurfaceVariant, căn giữa
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Đọc lại”
    - AppButton [primary] {210,807 · 186x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
