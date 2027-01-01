# SỐ LIỆU THIẾT KẾ: CheckpointScreen_intro_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1261
- Frame: `1:1261`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `onFocus` #FFFFFF, `primary` #2338DB, `onSurfaceVariant` #505672, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `headlineLarge` 32/40, 800, `bodyLarge` 16/24, 500, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon arrow_back 24 (nhãn đọc “Quay lại”)

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [focus] {0,80 · 411x240}
  - Hàng `line4` {16,104 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,104 · 89x80}, màu tone1OnFocus
    - Đường thanh 2 {113,104 · 89x80}, màu tone2OnFocus
    - Đường thanh 3 {210,104 · 89x80}, màu tone3OnFocus
    - Đường thanh 4 {306,104 · 89x80}, màu tone4OnFocus
  - Tiêu đề {16,200 · 379x40} “Thi vượt chặng 2”: headlineLarge, onFocus
  - Chữ {16,248 · 379x48} “Qua bài thi thì mở chặng 3 ngay, không cần học 5 bài của chặng này.”: bodyLarge, onFocus
- Cột `stack` {0,320 · 411x264}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - FactRow {16,340 · 379x44}: icon style 24, “20 câu”, “Nghe, đọc và ghép câu của chặng 2”
  - FactRow {16,400 · 379x44}: icon error 24, “Được sai tối đa 4 câu”, “Sai câu thứ 5 thì bài thi dừng”
  - FactRow {16,460 · 379x44}: icon schedule 24, “Khoảng 6 phút”, “Biết kết quả từng câu ngay, không làm lại”
  - FactRow {16,520 · 379x44}: icon replay 24, “Chưa qua thì không mất gì”, “Tiến độ giữ nguyên, thi lại lúc nào cũng được”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Bắt đầu thi”

## 4. Code tham khảo

Không có.
