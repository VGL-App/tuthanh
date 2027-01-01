# SỐ LIỆU THIẾT KẾ: LessonScreen_fill-blank_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8101
- Frame: `1:8101`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone3` #5F3FD3, `tone2` #8C5000, `tone5` #505672, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `surfaceContainerHighest` #DDE1EE |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `headlineMedium` 28/36, 800, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 199x8}: đầy 78,6%, “11/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Chọn từ điền vào chỗ trống”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage.block` {16,124 · 379x667}, xếp dọc, cách 24 (lg), căn trục chính giữa, trục phụ giãn, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
    - Hàng {16,318 · 379x92}, xếp ngang, cách 8 (sm)
      - SentenceLine [large] {16,318 · 56x92}: ToneWord [large] {16,318 · 56x92}: 我 wǒ (thanh 3); không có đường thanh (ghi đè: phần `syl` không rộng tối thiểu)
      - BlankSlot [active] {80,346 · 80x64}
      - SentenceLine [large] {168,318 · 174x92}: ToneWord [large] {168,318 · 118x92}: 学 xué (thanh 2), 生 sheng (thanh 5); không có đường thanh (ghi đè: cách 4 (xs); phần `syl` không rộng tối thiểu), “。”
    - Chữ {16,434 · 379x36} “Tôi là học sinh.”: headlineMedium, onBackground
    - Lưới `tiles` {16,494 · 379x102}, lưới 88,8 / 88,8 / 88,8 / 88,8, cách 8 (sm)
      - WordTile [default] {16,494 · 89x102}: “dà”, “大” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), không rộng tối thiểu)
      - WordTile [default] {113,494 · 89x102}: “shì”, “是” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), không rộng tối thiểu)
      - WordTile [default] {210,494 · 89x102}: “shū”, “书” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), không rộng tối thiểu)
      - WordTile [default] {306,494 · 89x102}: “hǎo”, “好” (ghi đè: đệm dọc 16 (md), ngang 8 (sm), không rộng tối thiểu)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary disabled] {16,807 · 379x52}: “Kiểm tra”

## 4. Code tham khảo

Không có.
