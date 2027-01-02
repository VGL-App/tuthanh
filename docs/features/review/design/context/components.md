# THÀNH PHẦN THÊM: ÔN TẬP, SỔ LỖI SAI, TỪ ĐÃ LƯU

Sinh bằng script từ HTML nguồn của bản thiết kế, ngày 2027-01-02. Không sửa tay. Cách đọc và các thành phần đã có: [components.md của bài học](../../../lesson/design/context/components.md). File này chỉ ghi thành phần chưa có ở đó, và phần thêm của thành phần đã có. Tên là đề xuất, plan có thể đổi. Cỡ "chiếm phần cao còn lại" chỉ đúng khi khung còn thừa chỗ.

Các đường thanh trang trí là hình của `ToneContour`, giữ tỷ lệ 120 x 46, căn giữa ô, không kéo giãn.

### DuePanel

Khối nền focus ở đầu trang ôn và màn ôn xong. Lớp trong HTML nguồn: `due`. Dùng ở: `ReviewScreen_done`, `ReviewScreen_due`.

- **mặc định**:
  - gốc: rộng 411, nền focus, đệm dọc 20 (mdl), ngang 16 (md)
  - `row.gap-sm`: xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ titleMedium, màu chữ onFocus
  - `row.gap-sm > icon`: màu onFocus
  - `row.gap-xl`: xếp ngang, cách 32 (xl), căn trục chính đầu, trục phụ giữa

### WordCells

Mỗi từ của lượt một ô. Lớp trong HTML nguồn: `cells`. Dùng ở: `ReviewScreen_done`.

- **mặc định**:
  - gốc: xếp ngang, cách 4 (xs)
  - `i`: rộng 27, cao 24, nền onFocus, bo góc 4 (xs)
  - `out`: rộng 31, cao 24, viền 2 (thin) onFocusVariant, bo góc 4 (xs)

### SkillRow

Một kỹ năng và số từ của lượt. Lớp trong HTML nguồn: `ask`. Dùng ở: `ReviewScreen_due`.

- **mặc định**:
  - gốc: rộng 379, viền trên 1 (hair) outlineVariant, đệm dọc 12 (smd), ngang 0, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
  - `icon`: rộng 24, cao 24, màu primary
  - `grow`: cao 44, chữ titleSmall, màu chữ onBackground
  - `grow > small`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant
  - `b`: cao 28, chữ titleLarge, màu chữ onBackground

### SkillTag

Nhãn kỹ năng của thẻ. Lớp trong HTML nguồn: `skill`. Dùng ở: `ReviewScreen_card-back`, `ReviewScreen_card-front`, `ReviewScreen_card-reading-back`, `ReviewScreen_card-reading`, `ReviewScreen_card-writing`.

- **mặc định**:
  - gốc: cao 40, nền primaryContainer, bo góc tròn hết, đệm trên 8 (sm), phải 16 (md), dưới 8 (sm), trái 12 (smd), xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ labelLarge, màu chữ onPrimaryContainer
  - `icon.sm`: rộng 18, cao 18, màu onPrimaryContainer

### ReviewDeck

Vùng thẻ, có mép thẻ sau lộ ra ở dưới. Lớp trong HTML nguồn: `deck`. Dùng ở: `ReviewScreen_card-back`, `ReviewScreen_card-front`, `ReviewScreen_card-reading-back`, `ReviewScreen_card-reading`, `ReviewScreen_card-writing`.

- **mặc định**:
  - gốc: rộng 379, cao 707, lề ngoài trên 0, phải 16 (md), dưới 12 (smd), trái 16 (md), chiếm phần cao còn lại, nội dung bắt đầu từ trên

### ReviewCard

Thẻ ôn, chiếm hết phần cao còn lại. Lớp trong HTML nguồn: `deckcard`. Dùng ở: `ReviewScreen_card-back`, `ReviewScreen_card-front`, `ReviewScreen_card-reading-back`, `ReviewScreen_card-reading`, `ReviewScreen_card-writing`.

- **mặc định**:
  - gốc: rộng 379, cao 707, nền surface, bo góc 24 (lg), đệm 16 (md), xếp dọc, cách 16 (md), căn trục chính đầu, trục phụ giữa, chiếm phần cao còn lại, nội dung bắt đầu từ trên
  - `h1`: cao 24, chữ titleMedium, màu chữ onSurface
  - `mid`: rộng 347, cao 579, xếp dọc, cách 16 (md), căn trục chính giữa, trục phụ giữa, chiếm phần cao còn lại, nội dung căn giữa theo chiều dọc
  - `mid > muted`: cao 24, chữ bodyLarge, màu chữ onSurfaceVariant
  - `mid > said`: xếp ngang, cách 24 (lg), căn trục chính giữa, trục phụ giữa
  - `mid > mean`: chữ headlineLarge, màu chữ onSurface
  - `mid > said > mean.sub`: chữ titleLarge, màu chữ onSurface
- **[write]** (phần khác so với mặc định):
  - `mid > cue`: xếp ngang, cách 16 (md), căn trục chính hai đầu, trục phụ giữa
  - `mid > cue > k`: xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ theo dòng chữ
  - `mid > cue > k > tN`: chữ pinyinLarge, màu chữ toneN
  - `mid > cue > k > span`: chữ titleMedium, màu chữ onSurface
  - `mid > cue > row.gap-sm`: xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
  - `mid > cue > row.gap-sm > touch`: cao 48, căn trục chính giữa, trục phụ giữa, cao tối thiểu 48, rộng tối thiểu 48

### DueWeek

Số từ đến hạn bảy ngày tới. Lớp trong HTML nguồn: `week`. Dùng ở: `ReviewScreen_empty`.

- **mặc định**:
  - gốc: lưới 47,3 / 47,3 / 47,3 / 47,3 / 47,3 / 47,3 / 47,3, cách 8 (sm)
  - `next`: chữ labelMedium, màu chữ onSurface
  - `next > b`: chữ titleSmall, màu chữ onSurface
  - `next > i`: nền primary, bo góc 4 (xs), lề ngoài dọc 4 (xs), ngang 0
  - `div`: rộng 47, chữ labelMedium, màu chữ onSurfaceVariant
  - `div > b`: rộng 47, cao 24, chữ titleSmall, màu chữ onSurface
  - `div > i`: rộng 47, nền outline, bo góc 4 (xs), lề ngoài dọc 4 (xs), ngang 0

### SkillHeader

Đầu nhóm câu sai theo kỹ năng. Lớp trong HTML nguồn: `skillhead`. Dùng ở: `MistakesScreen_list`.

- **mặc định**:
  - gốc: rộng 379, cao 48, đệm trên 16 (md), phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ titleMedium, màu chữ onBackground
  - `icon`: rộng 24, cao 24, màu primary
  - `span`: cao 16, đẩy về cuối hàng, chữ labelMedium, màu chữ onSurfaceVariant

### MistakeRow

Một câu sai. Lớp trong HTML nguồn: `miss`. Dùng ở: `MistakesScreen_list`.

- **mặc định**:
  - gốc: rộng 379, cao 56, đệm dọc 8 (sm), ngang 16 (md), xếp ngang, cách 16 (md), căn trục chính hai đầu, trục phụ giữa, cao tối thiểu 56
  - `span > zh`: cao 29, chữ hanziSmall, màu chữ onBackground
  - `small`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant

### SavedWordRow

Một từ đã lưu. Lớp trong HTML nguồn: `saved`. Dùng ở: `SavedWordsScreen_list`.

- **mặc định**:
  - gốc: rộng 379, viền trên 1 (hair) outlineVariant, đệm dọc 8 (sm), ngang 0, xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa
- **[gone]:** như mặc định.

### HowToSave

Hướng dẫn lưu từ. Lớp trong HTML nguồn: `how`. Dùng ở: `SavedWordsScreen_empty`.

- **mặc định**:
  - gốc: nền surface, bo góc 24 (lg), đệm 16 (md), xếp dọc, cách 16 (md)
  - `h2`: rộng 347, cao 28, xếp ngang, cách 12 (smd), căn trục chính đầu, trục phụ giữa, chữ titleSmall, màu chữ onBackground
  - `h2 > b`: rộng 28, cao 28, nền primary, bo góc tròn hết, căn trục chính giữa, trục phụ giữa, chữ labelMedium, màu chữ onPrimary
  - `demo`: nền surfaceVariant, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md)
  - `demo.row`: nền surfaceVariant, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), xếp ngang, căn trục chính hai đầu, trục phụ giữa
  - `demo.row > span`: chữ titleSmall, màu chữ onBackground
  - `demo.row > savekey`: nền primaryContainer, bo góc 16 (md), đệm dọc 12 (smd), ngang 16 (md), xếp ngang, cách 8 (sm), căn trục chính đầu, trục phụ giữa, chữ titleSmall, màu chữ onPrimaryContainer
  - `demo.row > savekey > icon`: màu onPrimaryContainer

### StateMessage (bổ sung)

Đã có ở bảng của bài học; dưới đây là phần và trạng thái thêm. Lớp trong HTML nguồn: `state`. Dùng ở: `MistakesScreen_empty`, `ReviewScreen_error`.

- **mặc định** (phần khác so với [bad]):
  - `art`: nền primaryContainer
  - `art > icon.lg`: màu onPrimaryContainer

### SettingRow (bổ sung)

Đã có ở bảng của bài học; dưới đây là phần và trạng thái thêm. Lớp trong HTML nguồn: `setting`. Dùng ở: `ReviewScreen_due`, `ReviewScreen_empty`.

- **mặc định**:
  - `grow > small`: cao 20, chữ bodyMedium, màu chữ onSurfaceVariant
