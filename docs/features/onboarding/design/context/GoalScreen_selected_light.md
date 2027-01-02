# SỐ LIỆU THIẾT KẾ: GoalScreen_selected_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3793
- Frame: `1:3793`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `onFocusVariant` #DCE1FF, `onFocus` #FFFFFF, `surface` #FFFFFF, `outline` #747A96, `onSurface` #12152B, `primaryContainer` #DFE4FF, `primary` #2338DB, `onPrimaryContainer` #14208A, `onPrimary` #FFFFFF, `onBackground` #12152B, `onSurfaceVariant` #505672 |
| Kiểu chữ (cỡ/dòng, đậm) | `titleSmall` 16/24, 600, `headlineLarge` 32/40, 800, `headlineMedium` 28/36, 800, `bodyLarge` 16/24, 500, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Nội dung (vùng {0,24 · 411x719}; vừa khung, không phải cuộn)

- FocusBand {0,24 · 411x240}
  - Hàng `line4` {16,48 · 379x104}, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
    - Đường thanh 1 {16,48 · 83x104}, màu tone1OnFocus
    - Đường thanh 2 {115,48 · 83x104}, màu tone2OnFocus
    - Đường thanh 3 {214,48 · 83x104}, màu tone3OnFocus
    - Đường thanh 4 {312,48 · 83x104}, màu tone4OnFocus
  - Hàng `k` {16,168 · 379x24}, xếp ngang, căn trục chính hai đầu, trục phụ giãn
    - Chữ {16,168 · 72x24} “Tứ Thanh”: titleSmall, onFocusVariant
    - Chữ {327,168 · 68x24} “Bước 1/2”: titleSmall, onFocusVariant
  - Tiêu đề {16,200 · 379x40} “Mỗi ngày học bao lâu?”: headlineLarge, onFocus
- Cột `choices` {0,264 · 411x344}, đệm 16 (md), xếp dọc, cách 8 (sm)
  - GoalOption [amount] {16,280 · 379x72}: “5”, “phút”, “Gần 1 bài”
  - GoalOption [amount] {16,360 · 379x72}: “10”, “phút”, “1 tới 2 bài”
  - GoalOption [amount] {16,440 · 379x72}: “15”, “phút”, “2 tới 3 bài”
  - GoalOption [amount on] {16,520 · 379x72}: “20”, “phút”, “Hơn 3 bài”, StatusBadge [info] {353,544 · 24x24}: icon check 20
- Cột `aside` {0,608 · 411x60}, đệm trên 0, phải 16 (md), dưới 16 (md), trái 16 (md)
  - FactRow {16,608 · 379x44}: icon schedule 24, “Một bài khoảng 6 phút”, “Đổi lúc nào cũng được trong Cài đặt”

### Ghim đáy (vùng {0,743 · 411x148}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,743 · 411x124}, đệm dọc 8 (sm), ngang 16 (md), xếp dọc, cách 4 (xs)
  - AppButton [primary] {16,751 · 379x52}: “Tiếp tục”
  - AppButton [text] {16,807 · 379x52}: “Đã có tài khoản? Đăng nhập”

## 4. Code tham khảo

Không có.
