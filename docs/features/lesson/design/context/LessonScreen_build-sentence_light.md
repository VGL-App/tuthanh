# SỐ LIỆU THIẾT KẾ: LessonScreen_build-sentence_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8030
- Frame: `1:8030`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `outline` #747A96, `surface` #FFFFFF, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `headlineMedium` 28/36, 800, `pinyinSmall` 14/20, 600, `hanziLarge` 56/64, 900, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 71,4%, “10/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Xếp thành câu tiếng Trung”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage.block` {16,124 · 379x667}, xếp dọc, cách 24 (lg), căn trục chính giữa, trục phụ giãn, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
    - Chữ {16,274 · 379x36} “Anh ấy là giáo viên.”: headlineMedium, onBackground
    - AnswerLine {16,334 · 379x88}
    - Lưới `tiles` {16,446 · 379x196}, lưới 121 / 121 / 121, cách 8 (sm)
      - WordTile [default] {16,446 · 121x94}: “xuésheng”, “学生”
      - WordTile [default] {145,446 · 121x94}: “shì”, “是”
      - WordTile [default] {274,446 · 121x94}: “tā”, “他”
      - WordTile [default] {16,548 · 121x94}: “shénme”, “什么”
      - WordTile [default] {145,548 · 121x94}: “lǎoshī”, “老师”
      - WordTile [default] {274,548 · 121x94}: “shū”, “书”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
