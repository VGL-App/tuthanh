# SỐ LIỆU THIẾT KẾ: ReviewScreen_card-back_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9013
- Frame: `1:9013`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `outlineVariant` #D0D5E4, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `primaryContainer` #DFE4FF, `onPrimaryContainer` #14208A, `onSurface` #12152B, `tone1Line` #0089B5, `tone1` #006A88, `tone5Line` #747A96, `tone5` #505672, `onErrorContainer` #7F1B04, `onSuccessContainer` #0B4F22, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `labelMedium` 13/16, 600, `labelLarge` 16/24, 700, `titleMedium` 18/24, 700, `pinyinMedium` 20/28, 700, `hanziLarge` 56/64, 900, `headlineLarge` 32/40, 800, `titleLarge` 22/28, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `smd` 12, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `lg` 24, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24). Chỗ ghi "chiếm phần cao còn lại": phần cao thừa của khung dồn vào đó; thiếu chỗ thì phần thừa co về 0, nội dung giữ cỡ tự nhiên và cả vùng nội dung cuộn.

### Thanh đầu

- LessonTopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon close 24 (nhãn đọc “Thoát lượt ôn”), ProgressBar {56,48 · 300x8}: đầy 41,7%, “5/12” (ghi đè: đệm trên 0, phải 8 (sm), dưới 0, trái 4 (xs))

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- ReviewDeck {16,80 · 379x707}
  - ReviewCard {16,80 · 379x707}
    - SkillTag {156,96 · 99x40}: icon translate 18, “Nghĩa”
    - Tiêu đề {72,152 · 267x24} “Bạn có nhớ đúng nghĩa không?”: titleMedium, onSurface, căn giữa
    - Cột `mid` {32,192 · 347x579}, xếp dọc, cách 16 (md), căn trục chính giữa, trục phụ giữa, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
      - Hàng `said` {90,336 · 232x116}, xếp ngang, cách 24 (lg), căn trục chính giữa, trục phụ giữa
        - ToneWord [large] {90,336 · 152x116}: 东 dōng (thanh 1), 西 xi (thanh 5) (ghi đè: phần `h` màu chữ onSurface)
        - AudioButton {266,366 · 56x56}: icon volume_up 24 (nhãn đọc “Nghe”)
      - Chữ {157,468 · 97x40} “đồ vật”: headlineLarge, onSurface, căn giữa
      - HanVietNote [differs] {32,524 · 347x102}: icon error 18, “Hán Việt lệch nghĩa”, “Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”.”

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - Hàng `buttons` {16,807 · 379x52}, xếp ngang, cách 8 (sm)
    - AppButton [secondary] {16,807 · 186x52}: “Quên”
    - AppButton [primary] {210,807 · 186x52}: “Nhớ”

## 4. Code tham khảo

Không có.
