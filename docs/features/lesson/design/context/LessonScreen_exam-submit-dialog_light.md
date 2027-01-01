# SỐ LIỆU THIẾT KẾ: LessonScreen_exam-submit-dialog_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7054
- Frame: `1:7054`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `surface` #FFFFFF, `onSurface` #12152B, `onBackground` #12152B, `secondary` #505672, `onSecondary` #FFFFFF, `outline` #747A96, `onSurfaceVariant` #505672, `outlineVariant` #D0D5E4, `primary` #2338DB, `onPrimary` #FFFFFF, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `scrim` #12152B99 |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `pinyinSmall` 14/20, 600, `hanziSmall` 20/28, 700, `labelLarge` 16/24, 700, `bodyLarge` 16/24, 500 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- ExamTopBar {0,24 · 411x118}
  - TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát”), “Kiểu đề HSK”
  - QuestionMap {0,80 · 411x48}
    - Chữ {16,80 · 69x48} “1”: titleSmall, onSecondary, nền secondary, viền 1 (hair) secondary, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
    - Chữ {93,80 · 69x48} “2”: titleSmall, onSecondary, nền secondary, viền 1 (hair) secondary, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
    - Chữ {171,80 · 69x48} “3”: titleSmall, onSecondary, nền secondary, viền 1 (hair) secondary, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
    - Chữ {248,80 · 69x48} “4”: titleSmall, onSurface, nền surface, viền 1 (hair) outline, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
    - Chữ {326,80 · 69x48} “5”: titleSmall, onSecondary, nền secondary, viền 1 (hair) secondary, viền ngoài 2 primary, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48

### Nội dung (vùng {0,142 · 411x657}; vừa khung, không phải cuộn)

- Cột {0,142 · 411x440}, đệm trên 16 (md), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 16 (md)
  - Hàng `examline` {16,158 · 379x16}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giãn
    - Chữ {16,158 · 51x16} “Câu 5/5”: labelMedium, onSurfaceVariant
    - Chữ {253,158 · 142x16} “Chấm điểm sau khi nộp”: labelMedium, onSurfaceVariant
  - Tiêu đề {16,190 · 379x28} “Chọn câu trả lời phù hợp”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - ExamText [big] {16,234 · 379x92}: “Nǐ shì lǎoshī ma?”, “你是老师吗？”
  - Cột `opts` {16,342 · 379x240}, xếp dọc
    - ExamOption {16,342 · 379x80}: “A”, ExamText {64,358 · 80x48}: “Zhè shì shū.”, “这是书。”
    - ExamOption {16,422 · 379x80}: “B”, ExamText {64,438 · 60x48}: “Nǐ hǎo!”, “你好！”
    - ExamOption [picked] {16,502 · 379x80}: “C”, ExamText {64,518 · 117x48}: “Wǒ shì xuésheng.”, “我是学生。”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Câu trước”
    - AppButton [primary] {210,807 · 186x52}: “Nộp bài”

### Lớp phủ (vùng {0,0 · 411x891}, nền scrim, đệm 24 (lg), căn trục chính giữa, trục phụ giãn)

- AppDialog {24,326 · 363x240}
  - Tiêu đề {48,350 · 315x28} “Nộp bài?”: titleLarge, onSurface
  - Chữ {48,386 · 315x48} “Còn 1 câu chưa làm: câu 4. Nộp rồi thì không sửa được nữa.”: bodyLarge, onSurfaceVariant
  - Cột {48,450 · 315x108}, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, xếp dọc, cách 4 (xs)
    - AppButton [primary] {48,450 · 315x52}: “Làm câu 4”
    - AppButton [text] {48,506 · 315x52}: “Nộp bài”

## 4. Code tham khảo

Không có.
