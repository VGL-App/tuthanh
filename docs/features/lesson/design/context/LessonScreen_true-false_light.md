# SỐ LIỆU THIẾT KẾ: LessonScreen_true-false_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7876
- Frame: `1:7876`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surfaceContainerHighest` #DDE1EE, `surface` #FFFFFF, `tone3` #5F3FD3, `tone4` #B0107A, `tone1` #006A88, `tone5` #505672, `tone2` #8C5000, `outline` #747A96, `onSurface` #12152B |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `labelSmall` 12/16, 600, `hanziSmall` 20/28, 700, `titleLarge` 22/28, 700, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 64,3%, “9/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Đọc hội thoại, câu dưới đúng hay sai?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage` {16,124 · 379x551}, xếp dọc, cách 16 (md), căn trục chính giữa, trục phụ giãn, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
    - Cột `talk` {16,270 · 379x172}, xếp dọc, cách 12 (smd)
      - DialogueTurn {16,270 · 379x80}
        - Khối `face` {16,302 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
          - Hình vẽ {16,302 · 48x48}
        - Cột `say` {72,270 · 228x80}, nền surface, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
          - Chữ {88,278 · 196x16} “Người hỏi”: labelMedium, onSurfaceVariant
          - SentenceLine [small] {88,298 · 196x44}: ToneWord [small] {88,298 · 176x44}: 你 nǐ (thanh 3), 是 shì (thanh 4), 老 lǎo (thanh 3), 师 shī (thanh 1), 吗 ma (thanh 5); không có đường thanh, “？”
      - DialogueTurn [me] {16,362 · 379x80}
        - Khối `face` {347,394 · 48x48}, nền surfaceContainerHighest, bo góc tròn hết
          - Hình vẽ {347,394 · 48x48}
        - Cột `say` {144,362 · 195x80}, nền primaryContainer, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
          - Chữ {160,370 · 163x16} “Người trả lời”: labelMedium, onPrimaryContainer
          - SentenceLine [small] {160,390 · 163x44}: ToneWord [small] {160,390 · 143x44}: 我 wǒ (thanh 3), 是 shì (thanh 4), 学 xué (thanh 2), 生 sheng (thanh 5); không có đường thanh, “。”
    - AudioRow {16,458 · 379x72}: AudioButton {24,466 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”), Waveform {92,478 · 235x32}: 24 vạch, 0 vạch đã phát, AppIconButton {339,470 · 48x48}: icon speed 24 (nhãn đọc “Nghe chậm”)
  - Chữ {16,691 · 379x28} “Người trả lời là giáo viên.”: titleLarge, onBackground
  - Lưới `duo` {16,735 · 379x56}, lưới 185,5 / 185,5, cách 8 (sm)
    - AnswerOption [default] {16,735 · 186x56}: “Đúng” (ghi đè: căn trục chính giữa, trục phụ giữa)
    - AnswerOption [default] {210,735 · 186x56}: “Sai” (ghi đè: căn trục chính giữa, trục phụ giữa)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
