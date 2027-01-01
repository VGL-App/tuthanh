# SỐ LIỆU THIẾT KẾ: LessonScreen_review-mistakes_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-2072
- Frame: `1:2072`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `tone1Line` #0089B5, `tone1` #006A88, `tone5Line` #747A96, `tone5` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `headlineMedium` 28/36, 800, `bodyLarge` 16/24, 500, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `titleMedium` 18/24, 700, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 286x8}: đầy 100%, “14/14”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột {0,80 · 411x328}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 24 (lg)
  - Cột {16,80 · 379x100}, xếp dọc, cách 8 (sm)
    - Tiêu đề {16,80 · 379x44} “Còn 2 câu cần làm lại”: headlineMedium, onBackground, đệm trên 8 (sm), phải 0, dưới 0, trái 0
    - Chữ {16,132 · 379x48} “Làm lại là xong bài, điểm bài không đổi. Để ôn sau thì các câu này vào Ôn tập.”: bodyLarge, onSurfaceVariant
  - Cột {16,204 · 379x204}, xếp dọc, cách 8 (sm)
    - RedoRow {16,204 · 379x140}: ToneWord [large] {32,216 · 152x116}: 东 dōng (thanh 1), 西 xi (thanh 5), “Chọn nghĩa / Câu 6”
    - RedoRow {16,352 · 379x56}: “Anh ấy là giáo viên.”, “Xếp câu / Câu 10”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Để ôn sau”
    - AppButton [primary] {210,807 · 186x52}: “Làm lại 2 câu”

## 4. Code tham khảo

Không có.
