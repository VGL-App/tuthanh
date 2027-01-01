# SỐ LIỆU THIẾT KẾ: LessonScreen_mic-blocked_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-5545
- Frame: `1:5545`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-01

## 2. Giá trị dùng

Dấu * là token chưa có trong code. Thành phần: [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `tone1Line` #0089B5, `tone1` #006A88, `tone2Line` #C26F00, `tone2` #8C5000, `surface` #FFFFFF, `onSurface` #12152B, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `bodyLarge` 16/24, 500, `titleLarge` 22/28, 700, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd`* 12, `md` 16, `lg` 24 |
| Bán kính | `md`* 16, `lg`* 24, `full`* 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát bài”), ProgressBar {56,48 · 201x8}: đầy 57,1%, “8/14”, AppChip [on] {309,34 · 86x36}: icon visibility 18, “Pinyin”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Cột `sp-prompt` {0,80 · 411x180}, đệm trên 4 (xs), phải 16 (md), dưới 0, trái 16 (md), xếp dọc, cách 8 (sm)
  - Tiêu đề {16,84 · 379x24} “Đọc to từ này”: titleMedium, onBackground
  - Hàng `sp-line` {16,116 · 379x116}, xếp ngang, cách 16 (md)
    - ToneWord [large] {16,116 · 152x116}: 中 zhōng (thanh 1), 国 guó (thanh 2)
    - Chữ {184,176 · 139x56} “Trung Quốc”: bodyLarge, onSurfaceVariant, căn trục chính đầu, trục phụ giữa, cao tối thiểu 56
    - AudioButton {339,176 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe giọng mẫu”)
  - SyllableScores {16,236 · 379x24}
- SpeechCard [mid] {16,268 · 379x531}
  - StateArt {32,386 · 80x80}: icon settings 32
  - Cột `sp-msg` {32,482 · 347x84}, xếp dọc, cách 8 (sm)
    - Tiêu đề {32,482 · 347x28} “Micro đang bị chặn”: titleLarge, onSurface
    - Chữ {32,518 · 347x48} “Android không hỏi lại nữa, nên bạn cần tự bật trong cài đặt máy.”: bodyLarge, onSurfaceVariant
  - FactList {32,578 · 347x104}
    - Hàng {32,578 · 347x24}, xếp ngang, cách 12 (smd)
      - Icon settings 24 {32,578 · 24x24}, màu primary
      - Chữ {68,578 · 219x24} “Mở cài đặt, chọn mục Quyền.”: bodyLarge, onSurface
    - Hàng {32,618 · 347x24}, xếp ngang, cách 12 (smd)
      - Icon mic 24 {32,618 · 24x24}, màu primary
      - Chữ {68,618 · 295x24} “Chọn Micro, rồi cho phép khi dùng app.”: bodyLarge, onSurface
    - Hàng {32,658 · 347x24}, xếp ngang, cách 12 (smd)
      - Icon undo 24 {32,658 · 24x24}, màu primary
      - Chữ {68,658 · 238x24} “Quay lại đây, bài vẫn ở câu này.”: bodyLarge, onSurface

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Bỏ qua câu này”
    - AppButton [primary] {210,807 · 186x52}: “Mở cài đặt”

## 4. Code tham khảo

Không có.
