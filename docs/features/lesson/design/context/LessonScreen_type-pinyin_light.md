# SỐ LIỆU THIẾT KẾ: LessonScreen_type-pinyin_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-5209
- Frame: `1:5209`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `surfaceContainerHighest` #DDE1EE, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onSurface` #12152B, `tone1Line` #0089B5, `tone2Line` #C26F00, `tone3Line` #7F57F5, `tone4Line` #D9308F, `tone5Line` #747A96 |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `hanziDisplay` 136/144, 900, `bodyLarge` 16/24, 500, `pinyinMedium` 20/28, 700, `labelLarge` 16/24, 700 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 290x8}: đầy 91,7%, “11/12”

### Nội dung (vùng {0,80 · 411x443}; vừa khung, không phải cuộn)

- Cột `task.typing` {0,80 · 411x443}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Gõ pinyin của chữ này”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - ToneWord [display] {138,202 · 136x144} (trong vùng {16,124 · 379x299} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc): 好; không có đường thanh
  - PinyinField [focused] {16,439 · 379x76}
    - Chữ {16,439 · 379x16} “Có dấu thanh hay không đều được”: labelMedium, primary
    - Hàng `box` {16,459 · 379x56}, nền surface, viền 2 (thin) primary, bo góc 16 (md), đệm dọc 0, ngang 16 (md), xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa, cao tối thiểu 56
      - Chữ {40,475 · 135x24} “Ví dụ: shi hoặc shì”: bodyLarge, onSurfaceVariant
      - Khối `caret` {34,477 · 2x20}, nền primary, lề ngoài trên 0, phải -8 (sm), dưới 0, trái 0

### Ghim đáy (vùng {0,523 · 411x368}, nền background, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- PinyinKeyboard [dock] {0,523 · 411x344}
  - PinyinKeyboard {0,523 · 411x276}
    - Hàng `keys` {4,531 · 403x52}, xếp ngang
      - PinyinKey [vowel] {4,531 · 58x52}: “a”
      - PinyinKey [vowel] {62,531 · 58x52}: “o”
      - PinyinKey [vowel] {119,531 · 58x52}: “e”
      - PinyinKey [vowel] {177,531 · 58x52}: “i”
      - PinyinKey [vowel] {234,531 · 58x52}: “u”
      - PinyinKey [vowel] {292,531 · 58x52}: “ü”
      - PinyinKey [util] {349,531 · 58x52}: icon backspace 24 (nhãn đọc “Xóa”)
    - Hàng `keys` {4,583 · 403x52}, xếp ngang
      - PinyinKey {4,583 · 58x52}: “b”
      - PinyinKey {62,583 · 58x52}: “p”
      - PinyinKey {119,583 · 58x52}: “m”
      - PinyinKey {177,583 · 58x52}: “f”
      - PinyinKey {234,583 · 58x52}: “d”
      - PinyinKey {292,583 · 58x52}: “t”
      - PinyinKey {349,583 · 58x52}: “n”
    - Hàng `keys` {4,635 · 403x52}, xếp ngang
      - PinyinKey {4,635 · 58x52}: “l”
      - PinyinKey {62,635 · 58x52}: “g”
      - PinyinKey {119,635 · 58x52}: “k”
      - PinyinKey {177,635 · 58x52}: “h”
      - PinyinKey {234,635 · 58x52}: “j”
      - PinyinKey {292,635 · 58x52}: “q”
      - PinyinKey {349,635 · 58x52}: “x”
    - Hàng `keys` {4,687 · 403x52}, xếp ngang
      - PinyinKey {4,687 · 58x52}: “z”
      - PinyinKey {62,687 · 58x52}: “c”
      - PinyinKey {119,687 · 58x52}: “s”
      - PinyinKey {177,687 · 58x52}: “r”
      - PinyinKey {234,687 · 58x52}: “y”
      - PinyinKey {292,687 · 58x52}: “w”
      - PinyinKey [util] {349,687 · 58x52}: “Cách” (ghi đè: phần `span` chữ labelMedium, màu chữ onSurface)
    - Hàng `keys` {4,739 · 403x52}, xếp ngang
      - PinyinKey {4,739 · 81x52}: đường thanh 1 (nhãn đọc “Thanh 1”)
      - PinyinKey {85,739 · 81x52}: đường thanh 2 (nhãn đọc “Thanh 2”)
      - PinyinKey {165,739 · 81x52}: đường thanh 3 (nhãn đọc “Thanh 3”)
      - PinyinKey {246,739 · 81x52}: đường thanh 4 (nhãn đọc “Thanh 4”)
      - PinyinKey {326,739 · 81x52}: đường thanh 5 (nhãn đọc “Thanh 5”)
  - Khối `go` {0,799 · 411x68}, nền background, đệm dọc 8 (sm), ngang 16 (md)
    - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
