# SỐ LIỆU THIẾT KẾ: PathScreen_review-due_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-292
- Frame: `1:292`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](../../../lesson/design/context/components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `surface` #FFFFFF, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone2Container` #FFB52E, `onToneContainer` #12152B, `tone2` #8C5000, `tone5` #505672, `success` #1B7438, `tone3Container` #AC92FF, `tone3` #5F3FD3, `tone1` #006A88, `focus` #2338DB, `focusAction` #FFFFFF, `onFocusAction` #1B2CB8, `onFocus` #FFFFFF, `tone1OnFocus` #8BE4FF, `tone5OnFocus` #DCE1FF, `onFocusVariant` #DCE1FF, `outline` #747A96, `tone1Line` #0089B5, `tone2Line` #C26F00, `tone3Line` #7F57F5, `tone4Line` #D9308F, `surfaceVariant` #E6E9F3, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700, `headlineMedium` 28/36, 800, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleMedium` 18/24, 700 |
| Khoảng cách | `xxs`* 2, `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- HomeTopBar {0,24 · 411x56}: icon calendar_today_fill 24, “5 ngày”, “Hôm nay 6/10 phút”, ProgressBar {259,58 · 136x8}: đầy 60%

### Nội dung (vùng {0,80 · 411x723}; nội dung cao 960, cuộn được)

- Khối {0,80 · 411x96}, đệm trên 0, phải 16 (md), dưới 12 (smd), trái 16 (md)
  - InfoCard {16,80 · 379x84}
    - Icon history 32 {32,106 · 32x32}, màu onBackground
    - Khối `grow` {76,100 · 237x44}
      - Chữ {76,100 · 237x24} “12 từ đến hạn ôn”: titleSmall, onBackground
      - Chữ {76,124 · 237x20} “Ôn trước khi học bài mới”: bodyMedium, onSurfaceVariant
    - AppButton [secondary hug] {325,96 · 54x52}: “Ôn”
- StageHeader {0,176 · 411x96}
  - Chữ {16,180 · 379x20} “HSK 1 (HSK 3.0) · Chặng 2”: bodyMedium, onSurfaceVariant
  - Tiêu đề {16,200 · 379x36} “Hỏi và trả lời”: headlineMedium, onBackground
  - SegmentedProgress {16,244 · 379x20}: “2/5 bài”
- Khối `path` {0,272 · 411x564}
  - Milestone [done] {0,272 · 411x80}: đường thanh 2, 5, “学生”, “xuésheng”, “Tôi là học sinh”, icon check 18, “Đã xong”
  - Milestone [done] {0,352 · 411x80}: đường thanh 3, 1, “老师”, “lǎoshī”, “Bạn là giáo viên à?”, icon check 18, “Đã xong”
  - Milestone [current] {0,432 · 411x160}: đường thanh 1, 5, “东西”, “dōngxi”, “Đây là cái gì?”, “3 phút còn lại”, AppButton [focus] {100,524 · 295x52}: “Học tiếp” (ghi đè: phần `tN` màu chữ toneNOnFocus)
  - Milestone [locked] {0,592 · 411x88}: đường thanh 2, “人”, “rén”, “Người Trung Quốc”, icon lock 18, “Xong bài 3 để mở”
  - Milestone [locked] {0,680 · 411x88}: đường thanh 2, 5, “什么”, “shénme”, “Hỏi về đồ vật”, icon lock 18, “Xong bài 4 để mở”
  - Milestone [exam] {0,768 · 411x68}: đường thanh 1, 2, 3, 4, “Thi vượt chặng”, icon arrow_forward 24, “Đã biết rồi? Thi để bỏ qua chặng này”
- StagePeek [full] {0,836 · 411x204}
  - Hàng `top` {0,848 · 411x48}, đệm trên 0, phải 16 (md), dưới 0, trái 100 (ngoài thang), xếp ngang, căn trục chính hai đầu, trục phụ giãn, cao tối thiểu 48
    - Khối {100,848 · 135x44}
      - Chữ {100,848 · 135x24} “Chặng 3”: titleMedium, onSurfaceVariant
      - Chữ “Xong chặng 2 để mở”: bodyMedium, onSurfaceVariant
    - Icon lock 24 {369,848 · 24x24}, màu onSurfaceVariant
  - Khối `path` {0,896 · 411x136}
    - Milestone [locked] {0,896 · 411x68}: đường thanh 1, “书”, “shū”, “Ở trường”
    - Milestone [locked] {0,964 · 411x68}: đường thanh 4, “大”, “dà”, “To và nhỏ”

### Thanh tab

- BottomNav {0,803 · 411x88}: icon school_fill 24, “Học”, icon history 24, “Ôn tập”, icon draw 24, “Luyện”, icon person 24, “Tôi”

## 4. Code tham khảo

Không có.
