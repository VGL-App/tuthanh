# SỐ LIỆU THIẾT KẾ: LessonScreen_dialogue-last-turn_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-5011
- Frame: `1:5011`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `tone3` #5F3FD3, `tone4` #B0107A, `tone1` #006A88, `tone5` #505672, `tone2` #8C5000, `outline` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `hanziInline` 16/20, 700, `labelSmall` 12/16, 600, `hanziSmall` 20/28, 700, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 100%, “14/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Bạn đã nói hết đoạn hội thoại”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `talk` {16,124 · 379x506} (trong vùng {16,124 · 379x579} chiếm phần cao còn lại, nội dung bắt đầu từ trên), xếp dọc, cách 12 (smd)
    - DialogueTurn {16,124 · 379x153}
      - Khối `face` {16,229 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {16,229 · 48x48}
      - Cột `say` {72,124 · 323x153}, nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {88,132 · 291x21} “小明”; trong đó “小明” hanziInline
        - SentenceLine [small] {88,157 · 291x44}: ToneWord [small] {88,157 · 68x44}: 你 nǐ (thanh 3), 好 hǎo (thanh 3); không có đường thanh, “！”
        - Chữ {88,205 · 291x20} “Xin chào.”: bodyMedium, onSurfaceVariant
        - Chữ {88,229 · 291x40} “Viết nǐ hǎo, đọc ní hǎo, vì hai thanh 3 liền nhau.”: bodyMedium, onSurfaceVariant
    - DialogueTurn [me] {16,289 · 379x104}
      - Khối `face` {347,345 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {347,345 · 48x48}
      - Cột `say` {219,289 · 120x104}, nền primaryContainer, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {235,297 · 88x16} “Bạn”: labelMedium, onPrimaryContainer
        - SentenceLine [small] {235,317 · 88x44}: ToneWord [small] {235,317 · 68x44}: 你 nǐ (thanh 3), 好 hǎo (thanh 3); không có đường thanh, “！”
        - Chữ {235,365 · 88x20} “Xin chào.”: bodyMedium, onPrimaryContainer
    - DialogueTurn {16,405 · 379x109}
      - Khối `face` {16,466 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {16,466 · 48x48}
      - Cột `say` {72,405 · 228x109}, nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {88,413 · 196x21} “小明”; trong đó “小明” hanziInline
        - SentenceLine [small] {88,438 · 196x44}: ToneWord [small] {88,438 · 176x44}: 你 nǐ (thanh 3), 是 shì (thanh 4), 老 lǎo (thanh 3), 师 shī (thanh 1), 吗 ma (thanh 5); không có đường thanh, “？”
        - Chữ {88,486 · 196x20} “Bạn là giáo viên à?”: bodyMedium, onSurfaceVariant
    - DialogueTurn [me] {16,526 · 379x104}
      - Khối `face` {347,582 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {347,582 · 48x48}
      - Cột `say` {144,526 · 195x104}, nền primaryContainer, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {160,534 · 163x16} “Bạn”: labelMedium, onPrimaryContainer
        - SentenceLine [small] {160,554 · 163x44}: ToneWord [small] {160,554 · 143x44}: 我 wǒ (thanh 3), 是 shì (thanh 4), 学 xué (thanh 2), 生 sheng (thanh 5); không có đường thanh, “。”
        - Chữ {160,602 · 163x20} “Tôi là học sinh.”: bodyMedium, onPrimaryContainer
  - AudioRow {16,719 · 379x72}: AudioButton {24,727 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”), “Cả đoạn”, Waveform {155,739 · 172x32}: 16 vạch, 0 vạch đã phát, AppIconButton {339,731 · 48x48}: icon speed 24 (nhãn đọc “Nghe chậm”)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
