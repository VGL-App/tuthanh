# SỐ LIỆU THIẾT KẾ: LessonScreen_intro-grammar_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7437
- Frame: `1:7437`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surface` #FFFFFF, `surfaceVariant` #E6E9F3, `tertiaryContainer` #CDF0FB, `onTertiaryContainer` #003A4B, `onPrimary` #FFFFFF, `outline` #747A96 |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `headlineSmall` 24/32, 700, `bodyLarge` 16/24, 500, `hanziInline` 16/20, 700, `hanziMedium` 28/36, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 28,6%, “4/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Ngữ pháp”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage.top` {16,124 · 379x579}, xếp dọc, cách 16 (md), chiếm phần cao còn lại, nội dung bắt đầu từ trên
    - Chữ {16,124 · 379x34} “Hỏi bằng 什么”: headlineSmall, onBackground; trong đó “什么” 24px
    - Chữ {16,174 · 379x48} “Giữ nguyên trật tự câu. Chỉ thay chỗ cần hỏi bằng 什么.”: bodyLarge, onBackground; trong đó “什么” hanziInline
    - GrammarCard {16,238 · 379x329}
      - Chữ {32,254 · 97x16} “Chủ ngữ”: labelMedium, onSurfaceVariant, căn giữa
      - Chữ {137,254 · 97x16} ““là””: labelMedium, onSurfaceVariant, căn giữa
      - Chữ {243,254 · 136x16} “Chỗ cần hỏi”: labelMedium, onSurfaceVariant, căn giữa
      - Khối `cell` {32,278 · 97x72}, nền surfaceVariant, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs)
        - Chữ {36,286 · 89x20} “zhè”: pinyinSmall, onBackground, căn giữa
        - Chữ “这”: hanziMedium, onBackground
      - Khối `cell.verb` {137,278 · 97x72}, nền tertiaryContainer, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs)
        - Chữ {141,286 · 89x20} “shì”: pinyinSmall, onTertiaryContainer, căn giữa
        - Chữ “是”: hanziMedium, onTertiaryContainer
      - Khối `cell.ask` {243,278 · 136x72}, nền primaryContainer, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs)
        - Chữ {247,286 · 128x20} “shū”: pinyinSmall, onPrimaryContainer, căn giữa
        - Chữ “书”: hanziMedium, onPrimaryContainer
      - Chữ {32,358 · 347x24} “Đây là sách.”: bodyLarge, onBackground
      - Chữ {32,398 · 347x41} “Thay 书 bằng 什么”: bodyLarge, onSurfaceVariant, viền trên 1 (hair) outlineVariant, đệm trên 16 (md), phải 0, dưới 0, trái 0, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0; trong đó “书” hanziInline; “什么” hanziInline
      - Khối `cell` {32,447 · 97x72}, nền surfaceVariant, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs)
        - Chữ {36,455 · 89x20} “zhè”: pinyinSmall, onBackground, căn giữa
        - Chữ “这”: hanziMedium, onBackground
      - Khối `cell.verb` {137,447 · 97x72}, nền tertiaryContainer, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs)
        - Chữ {141,455 · 89x20} “shì”: pinyinSmall, onTertiaryContainer, căn giữa
        - Chữ “是”: hanziMedium, onTertiaryContainer
      - Khối `cell.new` {243,447 · 136x72}, nền primary, bo góc 8 (sm), đệm dọc 8 (sm), ngang 4 (xs)
        - Chữ {247,455 · 128x20} “shénme”: pinyinSmall, onPrimary, căn giữa
        - Chữ “什么”: hanziMedium, onPrimary
      - Chữ {32,527 · 347x24} “Đây là cái gì?”: bodyLarge, onBackground
  - AudioRow {16,719 · 379x72}: AudioButton {24,727 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”), Waveform {92,739 · 235x32}: 24 vạch, 0 vạch đã phát, AppIconButton {339,731 · 48x48}: icon speed 24 (nhãn đọc “Nghe chậm”)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
