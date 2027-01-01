# SỐ LIỆU THIẾT KẾ: LessonScreen_intro-word_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7259
- Frame: `1:7259`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1Line` #0089B5, `tone1` #006A88, `tone5Line` #747A96, `tone5` #505672, `surface` #FFFFFF, `onSurface` #12152B, `onErrorContainer` #7F1B04, `onSuccessContainer` #0B4F22, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplay` 136/144, 900, `headlineSmall` 24/32, 700, `titleLarge` 22/28, 700, `bodyMedium` 14/20, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 204x8}: đầy 7,1%, “1/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x719}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Từ mới”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Hàng {16,172 · 379x236} (trong vùng {16,124 · 379x331} chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc), xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - ToneWord [display] {16,172 · 288x236}: 东 dōng (thanh 1), 西 xi (thanh 5)
    - AudioButton {339,262 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
  - MeaningCard {16,471 · 379x164}
    - Hình vẽ {32,483 · 140x140}
    - Chữ {188,537 · 191x32} “đồ vật”: headlineSmall, onBackground
  - HanVietNote [differs] {16,651 · 379x102}: icon error 18, “Hán Việt lệch nghĩa”, “Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”.”
  - Chữ {16,769 · 379x22} “Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật.”: bodyMedium, onBackground; trong đó “西” hanziInline; “dōngxi” pinyinSmall

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Tiếp tục”

## 4. Code tham khảo

Không có.
