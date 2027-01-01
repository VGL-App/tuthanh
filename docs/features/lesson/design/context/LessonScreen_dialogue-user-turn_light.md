# SỐ LIỆU THIẾT KẾ: LessonScreen_dialogue-user-turn_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-4627
- Frame: `1:4627`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `tone3` #5F3FD3, `tone4` #B0107A, `tone1` #006A88, `tone5` #505672, `tone3Line` #7F57F5, `tone4Line` #D9308F, `tone2Line` #C26F00, `tone2` #8C5000, `tone5Line` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `hanziInline` 16/20, 700, `labelSmall` 12/16, 600, `hanziSmall` 20/28, 700, `bodyMedium` 14/20, 500, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `headlineSmall` 24/32, 700, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 100%, “14/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x595}; nội dung cao 602, cuộn được)

- Cột `task` {0,80 · 411x602}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Tới lượt bạn trả lời”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `talk` {16,124 · 379x346} (trong vùng {16,124 · 379x346} chiếm phần cao còn lại, nội dung bắt đầu từ trên), xếp dọc, cách 12 (smd)
    - DialogueTurn [old] {16,124 · 379x109}
      - Khối `face` {16,185 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {16,185 · 48x48}
      - Cột `say` {72,124 · 120x109}, nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {88,132 · 88x21} “小明”; trong đó “小明” hanziInline
        - SentenceLine [small] {88,157 · 88x44}: ToneWord [small] {88,157 · 68x44}: 你 nǐ (thanh 3), 好 hǎo (thanh 3); không có đường thanh, “！”
        - Chữ {88,205 · 88x20} “Xin chào.”: bodyMedium, onSurfaceVariant
    - DialogueTurn [me old] {16,245 · 379x104}
      - Khối `face` {347,301 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {347,301 · 48x48}
      - Cột `say` {219,245 · 120x104}, nền primaryContainer, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {235,253 · 88x16} “Bạn”: labelMedium, onPrimaryContainer
        - SentenceLine [small] {235,273 · 88x44}: ToneWord [small] {235,273 · 68x44}: 你 nǐ (thanh 3), 好 hǎo (thanh 3); không có đường thanh, “！”
        - Chữ {235,321 · 88x20} “Xin chào.”: bodyMedium, onPrimaryContainer
    - DialogueTurn {16,361 · 379x109}
      - Khối `face` {16,422 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
        - Hình vẽ {16,422 · 48x48}
      - Cột `say` {72,361 · 228x109}, nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
        - Chữ {88,369 · 196x21} “小明”; trong đó “小明” hanziInline
        - SentenceLine [small] {88,394 · 196x44}: ToneWord [small] {88,394 · 176x44}: 你 nǐ (thanh 3), 是 shì (thanh 4), 老 lǎo (thanh 3), 师 shī (thanh 1), 吗 ma (thanh 5); không có đường thanh, “？”
        - Chữ {88,442 · 196x20} “Bạn là giáo viên à?”: bodyMedium, onSurfaceVariant
  - SentenceLine [large] {16,486 · 318x116}: ToneWord [large] {16,486 · 262x116}: 我 wǒ (thanh 3), 是 shì (thanh 4), 学 xué (thanh 2), 生 sheng (thanh 5) (ghi đè: cách 4 (xs); phần `syl` không rộng tối thiểu), “。”
  - Hàng {16,618 · 379x56}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - Chữ {16,630 · 170x32} “Tôi là học sinh.”: headlineSmall, onBackground
    - AudioButton {339,618 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe mẫu”)

### Ghim đáy (vùng {0,675 · 411x216}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,675 · 411x192}, đệm dọc 8 (sm), ngang 16 (md)
  - Khối `sp-dock` {16,683 · 379x176}, đệm trên 8 (sm), phải 0, dưới 0, trái 0
    - RecordButton [idle] {16,691 · 379x168}: icon mic_fill 32, “Chạm để nói / Còn 2 lượt chấm hôm nay”
    - AppButton [text] {310,721 · 85x52}: “Bỏ qua”

## 4. Code tham khảo

Không có.
