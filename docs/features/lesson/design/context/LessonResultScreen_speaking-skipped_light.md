# SỐ LIỆU THIẾT KẾ: LessonResultScreen_speaking-skipped_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3171
- Frame: `1:3171`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `tone1Container` #4FC9F2, `onToneContainer` #12152B, `surface` #FFFFFF, `onBackground` #12152B, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1` #006A88, `tone5` #505672, `tone2Container` #FFB52E, `tone2` #8C5000, `primary` #2338DB, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleMedium` 18/24, 700, `displayMedium` 45/52, 800, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- ResultBand [good tone1] {0,24 · 411x228}
  - Hàng `line4` {16,48 · 379x80}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 186x80}, màu onToneContainer
    - Đường thanh 5 {210,48 · 186x80}, màu onToneContainer
  - Hàng `k` {16,144 · 379x24}, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - Icon check 24 {16,144 · 24x24}, màu onToneContainer
    - Chữ “Đạt bài 3”: titleMedium, onToneContainer
  - ScoreLine {16,176 · 379x52}: “92%”, “điểm bài”, “Cần đạt từ 80%”
- Cột `stack` {0,252 · 411x456}, đệm dọc 20 (mdl), ngang 16 (md), xếp dọc, cách 16 (md)
  - InfoCard {16,272 · 379x160} (ghi đè: xếp dọc, không căn)
    - Hàng {32,288 · 347x64}, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa
      - Icon mic 32 {32,304 · 32x32}, màu onBackground
      - Khối `grow` {76,288 · 303x64}
        - Chữ {76,288 · 303x24} “Đã bỏ 3 câu nói”: titleSmall, onBackground
        - Chữ {76,312 · 303x40} “Chưa có điểm nói. 3 câu này nằm ở nhóm Nói của sổ lỗi sai.”: bodyMedium, onSurfaceVariant
    - AppButton [secondary] {32,364 · 347x52}: icon mic 24, “Nói 3 câu này” (ghi đè: xếp ngang, cách 8 (sm))
  - Tiêu đề {16,448 · 379x24} “3 từ mới”: titleMedium, onBackground
  - WordRow {16,488 · 379x56}: đường thanh 1, 5, “东西”, “dōngxi”, “đồ vật”
  - WordRow {16,560 · 379x56}: đường thanh 1, “书”, “shū”, “sách”
  - WordRow {16,632 · 379x56}: đường thanh 2, 5, “什么”, “shénme”, “cái gì”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Học bài 4: Người Trung Quốc”
  - AppButton [text] {16,807 · 379x52}: “Về lộ trình”

## 4. Code tham khảo

Không có.
