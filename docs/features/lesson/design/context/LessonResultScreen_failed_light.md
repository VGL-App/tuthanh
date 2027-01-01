# SỐ LIỆU THIẾT KẾ: LessonResultScreen_failed_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3076
- Frame: `1:3076`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `surfaceVariant` #E6E9F3, `outline` #747A96, `onSurface` #12152B, `outlineVariant` #D0D5E4, `onSurfaceVariant` #505672, `primary` #2338DB, `onBackground` #12152B, `tone1Container` #4FC9F2, `onToneContainer` #12152B, `tone1` #006A88, `tone5` #505672, `tone3Container` #AC92FF, `tone3` #5F3FD3, `surface` #FFFFFF, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `headlineLarge` 32/40, 800, `labelMedium` 13/16, 600, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [flat tone1] {0,24 · 411x264}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 186x80}, màu outline
    - Đường thanh 5 {210,48 · 186x80}, màu outline
  - Hàng `k` {16,144 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon replay 24 {16,144 · 24x24}, màu onSurface
    - Chữ “Chưa đạt bài 3”: titleMedium, onSurface
  - Tiêu đề {16,176 · 379x40} “Cần thêm 11%”: headlineLarge, onSurface
  - ScoreGauge {16,224 · 379x36}: “Bạn được 69%”, “Cần 80%”, ProgressBar {16,248 · 379x12}: đầy 69% (ghi đè: phần `i` nền onSurfaceVariant) (nhãn đọc “Được 69%, cần 80%”)
- Cột `stack` {0,288 · 411x376}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,308 · 379x24} “4 câu sai”: titleMedium, onBackground
  - WordRow {16,348 · 379x64}: đường thanh 1, 5, “东西”, “dōngxi”, “đồ vật”, “Câu 6, chọn nghĩa”
  - WordRow {16,428 · 379x64}: đường thanh 3, 1, “老师”, “lǎoshī”, “giáo viên”, “Câu 10, xếp câu”
  - FactRow {16,508 · 379x44}: icon style 24, “2 câu ở phần kiểu đề”, “Câu 3 chọn sai, câu 4 bỏ trống”
  - InfoCard {16,568 · 379x76}
    - Icon mic 32 {32,590 · 32x32}, màu onBackground
    - Khối `grow` {76,584 · 303x44}
      - Chữ {76,584 · 303x24} “Điểm nói: 71%”: titleSmall, onBackground
      - Chữ {76,608 · 303x20} “3 câu nói, không tính vào điểm bài”: bodyMedium, onSurfaceVariant

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Học lại bài 3”
  - AppButton [text] {16,807 · 379x52}: “Về lộ trình”

## 4. Code tham khảo

Không có.
