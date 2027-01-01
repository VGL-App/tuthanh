# SỐ LIỆU THIẾT KẾ: CheckpointScreen_question_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1332
- Frame: `1:1332`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `outline` #747A96, `tone3Line` #7F57F5, `tone3` #5F3FD3, `tone1Line` #0089B5, `tone1` #006A88, `surface` #FFFFFF, `onSurface` #12152B, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplay` 136/144, 900, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 198x8}: đầy 40%, “8/20”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `stack` {0,80 · 411x596}, đệm trên 4 (xs), phải 16 (md), dưới 20 (mdl), trái 16 (md), xếp dọc, cách 16 (md)
  - MistakesLeft {16,84 · 379x16}: “Còn được sai 3 câu”
  - Tiêu đề {16,116 · 379x24} “Từ này nghĩa là gì?”: titleMedium, onBackground
  - Hàng {16,156 · 379x236}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - ToneWord [display] {16,156 · 288x236}: 老 lǎo (thanh 3), 师 shī (thanh 1)
    - AudioButton {339,246 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
  - Cột `answers` {16,408 · 379x248}, xếp dọc, cách 8 (sm)
    - AnswerOption [default] {16,408 · 379x56}: “học sinh”
    - AnswerOption [selected] {16,472 · 379x56}: “giáo viên”
    - AnswerOption [default] {16,536 · 379x56}: “người già”
    - AnswerOption [default] {16,600 · 379x56}: “bạn”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
