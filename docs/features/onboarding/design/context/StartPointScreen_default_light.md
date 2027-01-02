# SỐ LIỆU THIẾT KẾ: StartPointScreen_default_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-3880
- Frame: `1:3880`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `onSurfaceVariant` #505672, `surface` #FFFFFF, `outline` #747A96, `primary` #2338DB, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `focus` #2338DB, `tone1OnFocus` #8BE4FF, `tone2OnFocus` #FFD27A, `tone3OnFocus` #D9CEFF, `tone4OnFocus` #FFC6E6, `focusAction` #FFFFFF, `onFocusAction` #1B2CB8, `onFocus` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `headlineMedium` 28/36, 800, `titleSmall` 16/24, 600, `headlineSmall` 24/32, 700, `bodyLarge` 16/24, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `mdl` 20, `lg` 24, `xl` 32 |
| Bán kính | `sm` 8, `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon arrow_back 24 (nhãn đọc “Quay lại”), “Bước 2/2”

### Nội dung (vùng {0,80 · 411x811}; vừa khung, không phải cuộn)

- Khối {0,80 · 411x52}, đệm trên 0, phải 16 (md), dưới 16 (md), trái 16 (md)
  - Tiêu đề {16,80 · 379x36} “Bạn bắt đầu từ đâu?”: headlineMedium, onBackground
- RouteCard [test] {16,132 · 379x320}
  - StageStops {32,152 · 347x32}: ô ?, ?, ?, ?
  - Tiêu đề {32,200 · 347x32} “Đã biết một ít”: headlineSmall, onBackground
  - Chữ {32,240 · 347x48} “12 câu, khoảng 3 phút, để biết nên học từ chặng nào.”: bodyLarge, onSurfaceVariant
  - Cột `facts` {32,296 · 347x72}, đệm dọc 8 (sm), ngang 0, xếp dọc, cách 8 (sm)
    - FactRow {32,304 · 347x24}: icon headphones 24, “Chỉ nghe, đọc và nghĩa”
    - FactRow {32,336 · 347x24}: icon swap_horiz 24, “Vẫn chọn được chặng thấp hơn”
  - AppButton [secondary] {32,384 · 347x52}: “Kiểm tra đầu vào” (ghi đè: lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0)
- RouteCard [new] {0,468 · 411x423}
  - Hàng `line4` {16,492 · 379x179}, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa, chiếm phần cao còn lại, nội dung bắt đầu từ trên
    - Đường thanh 1 {16,566 · 83x32}, màu tone1OnFocus
    - Đường thanh 2 {115,566 · 83x32}, màu tone2OnFocus
    - Đường thanh 3 {214,566 · 83x32}, màu tone3OnFocus
    - Đường thanh 4 {312,566 · 83x32}, màu tone4OnFocus
  - StageStops {16,679 · 379x32}: ô 1 (tô đặc), 2, 3, 4 (ghi đè: phần `s` nền onFocus; phần `b` viền 2 (thin) onFocus, màu chữ onFocus)
  - Tiêu đề {16,727 · 379x32} “Mới bắt đầu”: headlineSmall, onFocus
  - Chữ {16,767 · 379x24} “Học từ bài 1, mỗi bài khoảng 6 phút.”: bodyLarge, onFocus
  - AppButton [primary] {16,807 · 379x52}: “Học bài 1” (ghi đè: nền focusAction, lề ngoài trên 8 (sm), phải 0, dưới 0, trái 0, màu chữ onFocusAction)

## 4. Code tham khảo

Không có.
