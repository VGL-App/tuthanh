# SỐ LIỆU THIẾT KẾ: LessonScreen_word-sheet_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-2133
- Frame: `1:2133`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone3` #5F3FD3, `tone4` #B0107A, `outline` #747A96, `surface` #FFFFFF, `tone1` #006A88, `tone5` #505672, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE, `scrim` #12152B99, `tone3Line` #7F57F5, `tone1Line` #0089B5, `onErrorContainer` #7F1B04, `onSuccessContainer` #0B4F22 |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `hanziMedium` 28/36, 700, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `headlineSmall` 24/32, 700, `titleLarge` 22/28, 700, `bodyMedium` 14/20, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 202x8}: đầy 66,7%, “8/12”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột {0,80 · 411x326}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 24 (lg)
  - Tiêu đề {16,80 · 379x28} “你 trong câu này nghĩa là gì?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0; trong đó “你” hanziInline
  - Hàng {16,132 · 379x66}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - TappableSentence {16,132 · 260x66}
      - TappableWord [asked] {16,132 · 48x66}: “nǐ”, “你”
      - TappableWord {68,132 · 48x66}: “shì”, “是”
      - TappableWord [open] {120,132 · 72x66}: “lǎoshī”, “老师”
      - TappableWord {196,132 · 48x66}: “ma”, “吗”
      - Chữ {248,154 · 28x44} “？”: hanziMedium, onBackground, đệm trên 0, phải 0, dưới 8 (sm), trái 0
    - AudioButton {339,137 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
  - Cột `answers` {16,222 · 379x184}, xếp dọc, cách 8 (sm)
    - AnswerOption [default] {16,222 · 379x56}: “tôi”
    - AnswerOption [default] {16,286 · 379x56}: “bạn”
    - AnswerOption [default] {16,350 · 379x56}: “người”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim)

- BottomSheetPanel {0,441 · 411x450}
  - Khối `handle` {190,453 · 32x4}, nền outline, bo góc tròn hết, lề ngoài trên -8 (sm), phải 0, dưới 0, trái 0
  - Hàng `title` {16,473 · 379x116}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - ToneWord [large] {16,473 · 152x116}: 老 lǎo (thanh 3), 师 shī (thanh 1) (ghi đè: phần `h` màu chữ onSurface)
    - AudioButton {339,503 · 56x56}: icon volume_up 24 (ghi đè: đẩy về cuối hàng) (nhãn đọc “Nghe”)
  - Cột `body` {16,605 · 379x178}, xếp dọc, cách 12 (smd)
    - Chữ {16,605 · 379x32} “giáo viên”: headlineSmall, onSurface
    - HanVietNote [differs] {16,649 · 379x102}: icon error 18, “Hán Việt lệch nghĩa”, “Hán Việt là “lão sư”, nhưng nghĩa là “giáo viên”.”
    - Chữ {16,763 · 379x20} ““Lão” ở đây không có nghĩa là già.”: bodyMedium, onSurface
  - AppButton [secondary] {16,799 · 379x52}: icon bookmark 24, “Lưu từ” (ghi đè: xếp ngang, cách 8 (sm))

## 4. Code tham khảo

Không có.
