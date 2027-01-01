# SỐ LIỆU THIẾT KẾ: PathScreen_locked-previous_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-526
- Frame: `1:526`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `tone2Container` #FFB52E, `onToneContainer` #12152B, `tone2` #8C5000, `tone5` #505672, `success` #1B7438, `tone3Container` #AC92FF, `tone3` #5F3FD3, `tone1` #006A88, `focus` #2338DB, `focusAction` #FFFFFF, `onFocusAction` #1B2CB8, `onFocus` #FFFFFF, `tone1OnFocus` #8BE4FF, `tone5OnFocus` #DCE1FF, `onFocusVariant` #DCE1FF, `surface` #FFFFFF, `outline` #747A96, `tone1Line` #0089B5, `tone2Line` #C26F00, `tone3Line` #7F57F5, `tone4Line` #D9308F, `surfaceVariant` #E6E9F3, `onPrimary` #FFFFFF, `scrim` #12152B99, `onSurface` #12152B |
| Kiểu chữ (cỡ/dòng, đậm) | `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `bodyMedium` 14/20, 500, `headlineMedium` 28/36, 800, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleMedium` 18/24, 700, `labelLarge` 16/24, 700, `titleLarge` 22/28, 700 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- HomeTopBar {0,24 · 411x56}: icon calendar_today_fill 24, “5 ngày”, “Hôm nay 6/10 phút”, ProgressBar {259,58 · 136x8}: đầy 60%

### Nội dung (vùng {0,80 · 411x723}; nội dung cao 864, cuộn được)

Giống hệt phần này của `PathScreen_default_light`.

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim)

- BottomSheetPanel {0,587 · 411x304}
  - Khối `handle` {190,599 · 32x4}, nền outline, bo góc tròn hết, lề ngoài trên -8 (sm), phải 0, dưới 0, trái 0
  - Chữ {16,619 · 379x28} “Bài 4 chưa mở”: titleLarge, onSurface, căn trục chính đầu, trục phụ giữa
  - Cột `body` {16,663 · 379x52}, xếp dọc, cách 12 (smd)
    - Chữ {16,663 · 379x20} “Học xong bài 3 “Đây là cái gì?” để mở bài này.”: bodyMedium, onSurface
    - Chữ {16,695 · 379x20} “Nếu đã biết phần này, bạn có thể thi để bỏ qua cả chặng.”: bodyMedium, onSurface
  - AppButton [primary] {16,731 · 379x52}: “Học bài 3”
  - AppButton [text] {16,799 · 379x52}: “Thi vượt chặng”

## 4. Code tham khảo

Không có.
