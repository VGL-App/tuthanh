# SỐ LIỆU THIẾT KẾ: MistakesScreen_list_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9437
- Frame: `1:9437`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `primary` #2338DB, `onSurfaceVariant` #505672, `surface` #FFFFFF, `outlineVariant` #D0D5E4, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `titleMedium` 18/24, 700, `labelMedium` 13/16, 600, `hanziSmall` 20/28, 700, `bodyMedium` 14/20, 500, `titleSmall` 16/24, 600, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon arrow_back 24 (nhãn đọc “Quay lại”), “Sổ lỗi sai”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Khối {0,80 · 411x704}, đệm trên 0, phải 16 (md), dưới 16 (md), trái 16 (md)
  - Khối {16,80 · 379x160}
    - SkillHeader {16,80 · 379x48}: icon menu_book 24, “Đọc hiểu”, “2 câu”
    - SettingGroup {16,128 · 379x112}
      - MistakeRow {16,128 · 379x56}: “东西”, “Chọn nghĩa, bài 3”
      - MistakeRow {16,184 · 379x56}: “这是书。”, “Đúng hay sai, bài 3” (ghi đè: viền trên 1 (hair) outlineVariant)
  - Khối {16,240 · 379x160}
    - SkillHeader {16,240 · 379x48}: icon headphones 24, “Nghe”, “2 câu”
    - SettingGroup {16,288 · 379x112}
      - MistakeRow {16,288 · 379x56}: “Nghe câu, chọn nghĩa”, “Bài 1” (ghi đè: phần `span` chữ titleSmall, màu chữ onBackground)
      - MistakeRow {16,344 · 379x56}: “买 hay 卖”, “Nghe thanh, bài 2” (ghi đè: viền trên 1 (hair) outlineVariant; phần `span` chữ titleSmall, màu chữ onBackground)
  - Khối {16,400 · 379x104}
    - SkillHeader {16,400 · 379x48}: icon record_voice_over 24, “Cách đọc”, “1 câu”
    - SettingGroup {16,448 · 379x56}
      - MistakeRow {16,448 · 379x56}: “学生”, “Gõ pinyin, bài 2”
  - Khối {16,504 · 379x104}
    - SkillHeader {16,504 · 379x48}: icon draw 24, “Cách viết”, “1 câu”
    - SettingGroup {16,552 · 379x56}
      - MistakeRow {16,552 · 379x56}: “Chữ có nghĩa “tốt””, “Viết chữ, bài 2” (ghi đè: phần `span` chữ titleSmall, màu chữ onBackground)
  - Khối {16,608 · 379x160}
    - SkillHeader {16,608 · 379x48}: icon mic 24, “Nói”, “2 câu đã bỏ qua”
    - SettingGroup {16,656 · 379x112}
      - MistakeRow {16,656 · 379x56}: “你是老师吗？”, “Đọc to, bài 2”
      - MistakeRow {16,712 · 379x56}: “中国”, “Đọc to, bài 3” (ghi đè: viền trên 1 (hair) outlineVariant)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Luyện lại 8 câu”

## 4. Code tham khảo

Không có.
