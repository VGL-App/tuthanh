# SỐ LIỆU THIẾT KẾ: LessonScreen_wrong-first_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-1643
- Frame: `1:1643`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1Line` #0089B5, `tone1` #006A88, `tone5Line` #747A96, `tone5` #505672, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `errorContainer` #FFE6DE, `error` #B52A0B, `onErrorContainer` #7F1B04, `onError` #FFFFFF, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinLarge` 32/40, 700, `hanziDisplay` 136/144, 900, `titleSmall` 16/24, 600, `titleLarge` 22/28, 700, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `mdl`* 20, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 42,9%, “6/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x603}; vừa khung, không phải cuộn)

- Cột `q.col.gap-md.pad` {0,80 · 411x480}, đệm dọc 0, ngang 16 (md), xếp dọc, cách 16 (md)
  - Tiêu đề {16,80 · 379x28} “Từ này nghĩa là gì?”: titleMedium, onBackground, đệm trên 4 (xs), phải 0, dưới 0, trái 0
  - Hàng {16,124 · 379x236}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giữa
    - ToneWord [display] {16,124 · 288x236}: 东 dōng (thanh 1), 西 xi (thanh 5)
    - AudioButton {339,214 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
  - Cột `answers` {16,376 · 379x184}, xếp dọc, cách 8 (sm)
    - AnswerOption [default] {16,376 · 379x56}: “đồ vật”
    - AnswerOption [wrong] {16,440 · 379x56}: “đông và tây”, “Bạn chọn”, icon close 24
    - AnswerOption [default] {16,504 · 379x56}: “phía đông”

### Ghim đáy (vùng {0,683 · 411x208}, nền surface, bo góc hai góc trên 24 (lg), đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- BottomSheetPanel [feedback-wrong-first] {0,683 · 411x184}
  - Hàng `title` {16,703 · 391x32}, lề ngoài trên 0, phải -12 (smd), dưới 0, trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
    - StatusBadge [bad] {16,705 · 28x28}: icon close 20
    - Chữ {52,705 · 242x28} “Chưa đúng, thử lại nhé”: titleLarge, onSurface
    - AppIconButton {359,695 · 48x48}: icon flag 24 (ghi đè: đẩy về cuối hàng, lề ngoài dọc -8 (sm), ngang 0; phần `icon` màu onSurfaceVariant) (nhãn đọc “Báo lỗi câu này”)
  - Chữ {16,751 · 379x40} ““Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác.”: bodyMedium, onSurface
  - AppButton [primary] {16,807 · 379x52}: “Làm lại”

## 4. Code tham khảo

Không có.
