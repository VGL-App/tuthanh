# SỐ LIỆU THIẾT KẾ: LessonScreen_speak-hidden_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-8294
- Frame: `1:8294`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone4Line` #D9308F, `tone4` #B0107A, `surface` #FFFFFF, `outline` #747A96, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplayCompact` 88/96, 900, `hanziLarge` 56/64, 900, `headlineSmall` 24/32, 700, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 196x8}: đầy 92,9%, “13/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x595}; vừa khung, không phải cuộn)

- Cột `task` {0,80 · 411x595}, đệm trên 0, phải 16 (md), dưới 8 (sm), trái 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Nói cả câu, kể cả từ bị ẩn”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Cột `stage.top` {16,124 · 379x543}, xếp dọc, cách 16 (md), chiếm phần cao còn lại, nội dung bắt đầu từ trên
    - Hàng {16,124 · 379x172}, xếp ngang
      - SentenceLine [large] {16,124 · 192x172}: ToneWord [large] {16,124 · 192x172}: 这 zhè (thanh 4), 是 shì (thanh 4) (ghi đè: cách 4 (xs); phần `syl` không rộng tối thiểu; phần `p.tN` chữ pinyinLarge; phần `h` chữ hanziDisplayCompact)
      - HiddenWord {216,208 · 88x88}: icon visibility_off 24 (nhãn đọc “Từ bị ẩn”)
      - Chữ {304,232 · 56x64} “。”: hanziLarge, onBackground
    - Chữ {16,312 · 379x32} “Đây là sách.”: headlineSmall, onBackground
    - SpeechCard [mid] {16,360 · 379x307} (ghi đè: không lề ngoài)
      - LiveWaveform [still] {32,458 · 347x112}: 36 vạch

### Ghim đáy (vùng {0,675 · 411x216}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,675 · 411x192}, đệm dọc 8 (sm), ngang 16 (md)
  - Khối `sp-dock` {16,683 · 379x176}, đệm trên 8 (sm), phải 0, dưới 0, trái 0
    - RecordButton [idle] {16,691 · 379x168}: icon mic_fill 32, “Chạm để nói / Còn 3 lượt chấm hôm nay”
    - AppButton [text] {310,721 · 85x52}: “Bỏ qua”

## 4. Code tham khảo

Không có.
