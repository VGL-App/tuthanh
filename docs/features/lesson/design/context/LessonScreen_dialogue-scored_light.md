# SỐ LIỆU THIẾT KẾ: LessonScreen_dialogue-scored_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-4811
- Frame: `1:4811`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `tone3` #5F3FD3, `tone4` #B0107A, `tone1` #006A88, `tone5` #505672, `success` #1B7438, `tone2` #8C5000, `error` #B52A0B, `onSurface` #12152B, `surfaceVariant` #E6E9F3, `errorContainer` #FFE6DE, `onErrorContainer` #7F1B04, `outline` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `hanziInline` 16/20, 700, `labelSmall` 12/16, 600, `hanziSmall` 20/28, 700, `bodyMedium` 14/20, 500, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `labelLarge` 16/24, 700, `bodyLarge` 16/24, 500, `pinyinSmall` 14/20, 600, `headlineSmall` 24/32, 700, `hanziMedium` 28/36, 700, `titleSmall` 16/24, 600 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 100%, “14/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x695}; vừa khung, không phải cuộn)

- Cột `talk.pad` {0,80 · 411x109}, đệm dọc 0, ngang 16 (md)
  - DialogueTurn {16,80 · 379x109}
    - Khối `face` {16,141 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
      - Hình vẽ {16,141 · 48x48}
    - Cột `say` {72,80 · 228x109}, nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
      - Chữ {88,88 · 196x21} “小明”; trong đó “小明” hanziInline
      - SentenceLine [small] {88,113 · 196x44}: ToneWord [small] {88,113 · 176x44}: 你 nǐ (thanh 3), 是 shì (thanh 4), 老 lǎo (thanh 3), 师 shī (thanh 1), 吗 ma (thanh 5); không có đường thanh, “？”
      - Chữ {88,161 · 196x20} “Bạn là giáo viên à?”: bodyMedium, onSurfaceVariant
- Cột `sp-prompt` {0,189 · 411x232}, đệm trên 4 (xs), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 8 (sm)
  - Tiêu đề {16,193 · 379x24} “Câu bạn vừa nói”: titleMedium, onBackground
  - SentenceScores {16,225 · 379x132}: “wǒ”, “我”, icon check 18, “90”, “shì”, “是”, icon check 18, “91”, “xué”, “学”, icon close 18, “62”, “sheng”, “生”, icon check 18, “89” (ghi đè: phần `tN` chữ pinyinMedium)
  - SentenceSummary {16,365 · 379x56}
    - Khối {16,369 · 307x48}
      - Hàng {16,369 · 307x24}, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
        - Icon check 18 {16,372 · 18x18}, màu success
        - Chữ “Đạt, 83 điểm”: titleMedium, success
      - Chữ {16,393 · 307x24} “Tôi là học sinh.”: bodyLarge, onSurfaceVariant
    - AudioButton {339,365 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng mẫu”)
- SpeechCard {16,429 · 379x282} (ghi đè: căn trục chính chia đều, trục phụ giãn, chiếm phần cao còn lại, khoảng trống chia đều trước, giữa và sau các phần)
  - SpeechVerdict {32,458 · 347x58}
    - Hàng `k.bad` {32,458 · 347x24}, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ giữa
      - Icon close 18 {32,461 · 18x18}, màu error
      - Chữ {54,458 · 44x24} “学xué”; trong đó “学” hanziInline, onSurface; “xué” pinyinSmall
    - Tiêu đề {32,484 · 347x32} “Vần üe, nghe như ie”: headlineSmall, onSurface
  - SpeechPartTable {32,541 · 347x92}: “Âm đầu”, “Vần”, “学”, “x”, icon check 18, “92”, “üe”, icon close 18, “41” (ghi đè: không chiếm phần cao còn lại)
  - TipRow {32,658 · 347x24}: icon lightbulb 24, “Chu môi khi bắt đầu vần này.”
- Cột `sp-compare` {16,719 · 379x56}, lề ngoài trên 8 (sm), phải 16 (md), dưới 0, trái 16 (md)
  - CompareRow {16,719 · 379x56}: AudioButton {16,719 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng bạn”), “Giọng bạn”, Waveform {180,731 · 215x32}: 18 vạch, 0 vạch đã phát

### Ghim đáy (vùng {0,775 · 411x116}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,775 · 411x92}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - Chữ {16,783 · 379x20} “Còn 1 lượt chấm hôm nay”: bodyMedium, onSurfaceVariant, căn giữa
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Nói lại”
    - AppButton [primary] {210,807 · 186x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
