# SỐ LIỆU THIẾT KẾ: LessonScreen_exam-review_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-7147
- Frame: `1:7147`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `surface` #FFFFFF, `onSurface` #12152B, `onBackground` #12152B, `primary` #2338DB, `successContainer` #DDF5E1, `success` #1B7438, `onSuccessContainer` #0B4F22, `errorContainer` #FFE6DE, `error` #B52A0B, `onErrorContainer` #7F1B04, `outline` #747A96, `onSurfaceVariant` #505672, `outlineVariant` #D0D5E4, `onSuccess` #FFFFFF, `onError` #FFFFFF, `surfaceVariant` #E6E9F3, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `labelLarge` 16/24, 700, `titleSmall` 16/24, 600, `labelMedium` 13/16, 600, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `pinyinSmall` 14/20, 600, `hanziSmall` 20/28, 700, `bodyLarge` 16/24, 500, `hanziInline` 16/20, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `sm`* 8, `md`* 16, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- ExamTopBar {0,24 · 411x118}
  - TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát”), “Đúng 3/5 câu”, AppButton [text hug] {323,26 · 72x52}: “Xong”
  - QuestionMap {0,80 · 411x48}
    - Hàng `good` {16,80 · 69x48}, nền successContainer, viền 1 (hair) success, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
      - Chữ “1”: titleSmall, onSuccessContainer
      - Icon check 18 {47,95 · 18x18}, màu onSuccessContainer
    - Hàng `good` {93,80 · 69x48}, nền successContainer, viền 1 (hair) success, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
      - Chữ “2”: titleSmall, onSuccessContainer
      - Icon check 18 {126,95 · 18x18}, màu onSuccessContainer
    - Hàng `bad.now` {171,80 · 69x48}, nền errorContainer, viền 1 (hair) error, viền ngoài 2 primary, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
      - Chữ “3”: titleSmall, onErrorContainer
      - Icon close 18 {203,95 · 18x18}, màu onErrorContainer
    - Hàng `skip` {248,80 · 69x48}, nền surface, viền 1 (hair) outline nét đứt, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
      - Chữ “4”: titleSmall, onSurfaceVariant
      - Icon remove 18 {281,95 · 18x18}, màu onSurfaceVariant
    - Hàng `good` {326,80 · 69x48}, nền successContainer, viền 1 (hair) success, bo góc 8 (sm), xếp ngang, cách 4 (xs), căn trục chính giữa, trục phụ giữa, cao tối thiểu 48
      - Chữ “5”: titleSmall, onSuccessContainer
      - Icon check 18 {358,95 · 18x18}, màu onSuccessContainer

### Nội dung (vùng {0,142 · 411x657}; vừa khung, không phải cuộn)

- Cột {0,142 · 411x556}, đệm trên 16 (md), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 16 (md)
  - Hàng `examline` {16,158 · 379x16}, xếp ngang, cách 8 (sm), căn trục chính hai đầu, trục phụ giãn
    - Chữ {16,158 · 50x16} “Câu 3/5”: labelMedium, onSurfaceVariant
    - Chữ {326,158 · 69x16} “Chưa đúng”: labelMedium, onSurfaceVariant
  - ExamText [big] {16,190 · 379x92}: “Zhè shì shénme?”, “这是什么？”
  - Cột `opts` {16,298 · 379x240}, xếp dọc
    - ExamOption [good] {16,298 · 379x80}: “A”, ExamText {64,314 · 80x48}: “Zhè shì shū.”, “这是书。”, “Đáp án”, icon check 24
    - ExamOption [bad] {16,378 · 379x80}: “B”, ExamText {64,394 · 100x48}: “Tā shì lǎoshī.”, “他是老师。”, “Bạn chọn”, icon close 24
    - ExamOption {16,458 · 379x80}: “C”, ExamText {64,474 · 60x48}: “Nǐ hǎo!”, “你好！”
  - ExplanationCard {16,554 · 379x144}
    - Hàng {32,570 · 359x24}, lề ngoài trên 0, phải -12 (smd), dưới 0, trái 0, xếp ngang, căn trục chính hai đầu, trục phụ giữa
      - Chữ “Vì sao”: titleSmall, onBackground
      - AppIconButton {343,558 · 48x48}: icon flag 24 (ghi đè: lề ngoài dọc -12 (smd), ngang 0; phần `icon` màu onSurfaceVariant) (nhãn đọc “Báo lỗi câu này”)
    - Chữ {32,602 · 347x48} “什么 hỏi “cái gì”, nên câu trả lời phải nói tên đồ vật: “Đây là sách.””: bodyLarge, onBackground; trong đó “什么” hanziInline
    - Chữ {32,658 · 347x24} “Câu bạn chọn nghĩa là “Anh ấy là giáo viên.””: bodyLarge, onBackground

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Câu trước”
    - AppButton [primary] {210,807 · 186x52}: “Câu sau”

## 4. Code tham khảo

Không có.
