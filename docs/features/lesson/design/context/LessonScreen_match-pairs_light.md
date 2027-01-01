# SỐ LIỆU THIẾT KẾ: LessonScreen_match-pairs_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7811
- Frame: `1:7811`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinSmall` 14/20, 600, `hanziMedium` 28/36, 700, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 202x8}: đầy 50%, “7/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task.even` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Chạm hai ô để ghép từ với nghĩa”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Lưới `pairs` {16,124 · 379x667}, lưới 185,5 / 185,5, cách 8 (sm), chiếm phần cao còn lại, các hàng cao đều nhau
    - PairCard [default] {16,124 · 186x127}: “shū / 书”
    - PairCard [default] {210,124 · 186x127}: “học sinh” (ghi đè: phần `span` chữ titleSmall, màu chữ onSurface)
    - PairCard [default] {16,259 · 186x127}: “lǎoshī / 老师”
    - PairCard [default] {210,259 · 186x127}: “sách” (ghi đè: phần `span` chữ titleSmall, màu chữ onSurface)
    - PairCard [default] {16,394 · 186x127}: “dōngxi / 东西”
    - PairCard [default] {210,394 · 186x127}: “Trung Quốc” (ghi đè: phần `span` chữ titleSmall, màu chữ onSurface)
    - PairCard [default] {16,529 · 186x127}: “xuésheng / 学生”
    - PairCard [default] {210,529 · 186x127}: “giáo viên” (ghi đè: phần `span` chữ titleSmall, màu chữ onSurface)
    - PairCard [default] {16,664 · 186x127}: “Zhōngguó / 中国”
    - PairCard [default] {210,664 · 186x127}: “đồ vật” (ghi đè: phần `span` chữ titleSmall, màu chữ onSurface)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
