# SỐ LIỆU THIẾT KẾ: SavedWordsScreen_list_light

Sinh bằng script từ HTML nguồn của bản thiết kế (ADR-0020). Không sửa tay.

## 1. Nguồn

- Link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y?node-id=1-9579
- Frame: `1:9579`, giao diện sáng, khung 411 x 891
- Ngày lấy: 2027-01-02

## 2. Giá trị dùng

Mọi token đã có trong code. Thành phần: [bảng của bài học](../../../lesson/design/context/components.md), phần thêm ở [components.md](components.md).

| Loại | Token và giá trị |
| --- | --- |
| Màu | `background` #F3F5FA, `onBackground` #12152B, `onSurfaceVariant` #505672, `tone1Container` #4FC9F2, `onToneContainer` #12152B, `tone1` #006A88, `tone5` #505672, `primary` #2338DB, `outlineVariant` #D0D5E4, `tone2Container` #FFB52E, `tone2` #8C5000, `tone4Container` #FF8ACB, `tone4` #B0107A, `onSurface` #12152B, `tone3Container` #AC92FF, `tone3` #5F3FD3, `onPrimary` #FFFFFF |
| Kiểu chữ (cỡ/dòng, đậm) | `titleLarge` 22/28, 700, `bodyLarge` 16/24, 500, `hanziInline` 16/20, 700, `pinyinSmall` 14/20, 600, `titleSmall` 16/24, 600, `bodyMedium` 14/20, 500, `labelLarge` 16/24, 700 |
| Khoảng cách | `xs` 4, `sm` 8, `md` 16, `lg` 24 |
| Bán kính | `md` 16, `full` 999 |

## 3. Cấu trúc và số liệu

Vị trí và cỡ theo dp: `{x,y · rộng x cao}`, gốc ở góc trên trái của khung. Bỏ qua thanh trạng thái (cao 24) và vạch cử chỉ (vùng cao 24).

### Thanh đầu

- TopBar {0,24 · 411x56}: AppIconButton {4,28 · 48x48}: icon arrow_back 24 (nhãn đọc “Quay lại”), “Từ đã lưu”

### Nội dung (vùng {0,80 · 411x719}; vừa khung, không phải cuộn)

- Khối {0,80 · 411x428}, đệm dọc 0, ngang 16 (md)
  - Chữ {16,80 · 379x24} “4 từ trong lịch ôn, mới lưu ở trên cùng”: bodyLarge, onSurfaceVariant
  - SavedWordRow {16,104 · 379x80} (ghi đè: không viền)
    - WordRow {16,112 · 323x64}: đường thanh 1, 5, “东西”, “dōngxi”, “đồ vật”, “Ôn tới: thứ Hai”
    - AppIconButton {347,120 · 48x48}: icon bookmark_fill 24 (ghi đè: phần `icon` màu primary) (nhãn đọc “Bỏ lưu”)
  - SavedWordRow {16,184 · 379x81}
    - WordRow {16,193 · 323x64}: đường thanh 2, 5, “学生”, “xuésheng”, “học sinh, sinh viên”, “Ôn tới: ngày mai”
    - AppIconButton {347,201 · 48x48}: icon bookmark_fill 24 (ghi đè: phần `icon` màu primary) (nhãn đọc “Bỏ lưu”)
  - SavedWordRow [gone] {16,265 · 379x81}
    - WordRow {16,274 · 323x64}: đường thanh 4, “是”, “shì”, “là”, “Đã bỏ lưu. Vẫn ôn thứ Tư” (ghi đè: phần `small` màu chữ onSurface)
    - AppIconButton {347,282 · 48x48}: icon bookmark 24 (ghi đè: phần `icon` màu primary) (nhãn đọc “Lưu lại”)
  - SavedWordRow {16,346 · 379x81}
    - WordRow {16,355 · 323x64}: đường thanh 3, 1, “老师”, “lǎoshī”, “giáo viên”, “Ôn tới: ngày mai”
    - AppIconButton {347,363 · 48x48}: icon bookmark_fill 24 (ghi đè: phần `icon` màu primary) (nhãn đọc “Bỏ lưu”)
  - SavedWordRow {16,427 · 379x81}
    - WordRow {16,436 · 323x64}: đường thanh 1, 2, “中国”, “Zhōngguó”, “Trung Quốc”, “Ôn tới: thứ Tư”
    - AppIconButton {347,444 · 48x48}: icon bookmark_fill 24 (ghi đè: phần `icon` màu primary) (nhãn đọc “Bỏ lưu”)

### Ghim đáy (vùng {0,799 · 411x92}, đệm trên 0, phải 0, dưới 24 (lg), trái 0)

- Cột `actions.col.gap-xs` {0,799 · 411x68}, đệm dọc 8 (sm), ngang 16 (md)
  - AppButton [primary] {16,807 · 379x52}: “Ôn từ đã lưu”

## 4. Code tham khảo

Không có.
