# SỐ LIỆU THIẾT KẾ: LessonScreen_intro-sentence_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7335
- Frame: `1:7335`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone4Line` #D9308F, `tone4` #B0107A, `tone2Line` #C26F00, `tone2` #8C5000, `tone5Line` #747A96, `tone5` #505672, `surface` #FFFFFF, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `headlineMedium` 28/36, 800, `labelLarge` 16/24, 700, `hanziMedium` 28/36, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 21,4%, “3/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Câu mới”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage.block` {16,124 · 379x667}, xếp dọc, cách 24 (lg), căn trục chính giữa, trục phụ giãn, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
    - SentenceLine [large] {16,220 · 379x116}: ToneWord [large] {16,220 · 262x116}: 这 zhè (thanh 4), 是 shì (thanh 4), 什 shén (thanh 2), 么 me (thanh 5) (ghi đè: cách 4 (xs); phần `syl` không rộng tối thiểu), “？”
    - Chữ {16,360 · 379x36} “Đây là cái gì?”: headlineMedium, onBackground
    - Hàng `buttons` {16,420 · 379x52}, xếp ngang, cách 8 (sm)
      - AppButton [secondary] {16,420 · 186x52}: icon volume_up 24, “Nghe” (ghi đè: xếp ngang, cách 8 (sm))
      - AppButton [secondary] {210,420 · 186x52}: icon speed 24, “Nghe chậm” (ghi đè: xếp ngang, cách 8 (sm))
    - GlossTable {16,496 · 379x200}
      - Lưới {32,500 · 347x64}, lưới 72 / 125,5 / 125,5, cách 12 (smd), cao tối thiểu 64
        - Chữ {32,514 · 72x36} “这”: hanziMedium, onBackground
        - PinyinText {116,518 · 126x28}: “zhè” (ghi đè: phần `tN` chữ pinyinMedium)
        - Chữ {254,520 · 126x24} “đây”: titleMedium, onBackground
      - Lưới {32,564 · 347x64}, viền trên 1 (hair) outlineVariant, lưới 72 / 125,5 / 125,5, cách 12 (smd), cao tối thiểu 64
        - Chữ {32,578 · 72x36} “是”: hanziMedium, onBackground
        - PinyinText {116,582 · 126x28}: “shì” (ghi đè: phần `tN` chữ pinyinMedium)
        - Chữ {254,584 · 126x24} “là”: titleMedium, onBackground
      - Lưới {32,628 · 347x64}, viền trên 1 (hair) outlineVariant, lưới 72 / 125,5 / 125,5, cách 12 (smd), cao tối thiểu 64
        - Chữ {32,642 · 72x36} “什么”: hanziMedium, onBackground
        - PinyinText {116,646 · 126x28}: “shénme” (ghi đè: phần `tN` chữ pinyinMedium)
        - Chữ {254,648 · 126x24} “cái gì”: titleMedium, onBackground

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
