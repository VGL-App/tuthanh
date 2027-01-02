# SỐ LIỆU THIẾT KẾ: SavedWordsScreen_empty_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9707
- Frame: `1:9707`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `onSurfaceVariant` #505672, `surface` #FFFFFF, `primary` #2338DB, `onPrimary` #FFFFFF, `surfaceVariant` #E6E9F3, `tone3` #5F3FD3, `outline` #747A96, `tone4` #B0107A, `tone1` #006A88, `tone5` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `headlineMedium` 28/36, 800, `bodyLarge` 16/24, 500, `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `pinyinSmall` 14/20, 600, `titleMedium` 18/24, 700, `hanziMedium` 28/36, 700, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd` 12, `md` 16, `mdl` 20, `lg` 24 |
| Bán kính | `sm` 8, `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon arrow_back 24 (nhãn đọc “Quay lại”), “Từ đã lưu”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `stack` {0,80 · 411x430}, đệm trên 8 (sm), phải 16 (md), dưới 20 (mdl), trái 16 (md), xếp dọc, cách 24 (lg)
  - Cột {16,88 · 379x92}, xếp dọc, cách 8 (sm)
    - Tiêu đề {16,88 · 379x36} “Chưa lưu từ nào”: headlineMedium, onBackground
    - Chữ {16,132 · 379x48} “Gặp từ muốn nhớ trong bài học thì lưu lại. Từ đó vào lịch ôn và nằm ở đây.”: bodyLarge, onSurfaceVariant
  - HowToSave {16,204 · 379x286}
    - Hàng {32,220 · 347x28}, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
      - Chữ {32,220 · 28x28} “1”: labelMedium, onPrimary, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
      - Chữ “Chạm vào từ trong câu”: titleSmall, onBackground
    - Khối `demo` {32,264 · 347x78}, nền surfaceVariant, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md)
      - TappableSentence {48,276 · 315x54}
        - TappableWord {48,276 · 48x54}: “nǐ”, “你” (ghi đè: phần `h` chữ titleMedium)
        - TappableWord {100,276 · 48x54}: “shì”, “是” (ghi đè: phần `h` chữ titleMedium)
        - TappableWord [open] {152,276 · 55x54}: “lǎoshī”, “老师” (ghi đè: phần `h` chữ titleMedium)
        - TappableWord {211,276 · 48x54}: “ma”, “吗” (ghi đè: phần `h` chữ titleMedium)
        - Chữ {263,286 · 28x44} “？”: hanziMedium, onBackground, đệm trên 0, phải 0, dưới 8 (sm), trái 0
    - Hàng {32,358 · 347x28}, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
      - Chữ {32,358 · 28x28} “2”: labelMedium, onPrimary, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa
      - Chữ “Chạm “Lưu từ” ở bảng nghĩa”: titleSmall, onBackground
    - Hàng `demo.row` {32,402 · 347x72}, nền surfaceVariant, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), xếp ngang, căn trục chính hai đầu, trục phụ giữa
      - Chữ {48,426 · 68x24} “giáo viên”: titleSmall, onBackground
      - Hàng `savekey` {247,414 · 116x48}, nền primaryContainer, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
        - Icon bookmark 24 {263,426 · 24x24}, màu onPrimaryContainer
        - Chữ “Lưu từ”: titleSmall, onPrimaryContainer

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Học bài 3: Đây là cái gì?”

## 4. Code tham khảo

Không có.
