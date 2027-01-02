# THÀNH PHẦN THÊM: MỞ ĐẦU VÀ KIỂM TRA ĐẦU VÀO

Sinh bằng script từ HTML nguồn của bản thiết kế, ngày 2027-01-02. Không sửa tay. Cách đọc và các thành phần đã có: [components.md của bài học](../../../lesson/design/context/components.md). File này chỉ ghi thành phần chưa có ở đó, và phần thêm của thành phần đã có. Tên là đề xuất, plan có thể đổi. Cỡ "chiếm phần cao còn lại" chỉ đúng khi khung còn thừa chỗ.

Các đường thanh trang trí là hình của `ToneContour`, giữ tỷ lệ 120 x 46, căn giữa ô, không kéo giãn.

### FocusBand

Dải đầu màn nền focus, có bốn đường thanh trang trí. Lớp trong HTML nguồn: `hero`. Dùng ở: `GoalScreen_default`, `GoalScreen_selected`, `PlacementScreen_result`.

- **mặc định**:
  - gốc: rộng 411, cao 240, nền focus, đệm dọc 24 (lg), ngang 16 (md), xếp dọc, cách 8 (sm)
  - `line4`: rộng 379, cao 104, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa
  - `line4 > contour`: rộng 83, cao 104, màu toneNOnFocus
  - `k`: rộng 379, cao 24, xếp ngang, căn trục chính hai đầu, trục phụ giãn
  - `k > span`: cao 24, chữ titleSmall, màu chữ onFocusVariant
  - `h1`: rộng 379, cao 40, chữ headlineLarge, màu chữ onFocus

### GoalOption

Một mức mục tiêu: số phút, khoảng mấy bài, chấm chọn. Lớp trong HTML nguồn: `choice`. Dùng ở: `GoalScreen_default`, `GoalScreen_selected`.

- **[amount]**:
  - gốc: rộng 379, cao 72, nền surface, viền 1 (hair) outline, bo góc 16 (md), đệm dọc 8 (sm), ngang 16 (md), xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa, cao tối thiểu 72
  - `b`: cao 36, xếp ngang, cách 4 (xs), căn trục chính đầu, trục phụ theo dòng chữ, rộng tối thiểu 72, chữ headlineMedium, màu chữ onSurface
  - `b > small`: rộng 35, cao 24, chữ titleSmall, màu chữ onSurface
  - `span`: cao 24, chữ bodyLarge, màu chữ onSurface
  - `i`: rộng 24, cao 24, viền 2 (thin) outline, bo góc tròn hết, đẩy về cuối hàng
- **[amount on]** (phần khác so với [amount]):
  - gốc: nền primaryContainer, viền 2 (thin) primary
  - `b`: màu chữ onPrimaryContainer
  - `b > small`: màu chữ onPrimaryContainer
  - `span`: màu chữ onPrimaryContainer

### StageStops

Dãy ô chặng trang trí. Lớp trong HTML nguồn: `stops`. Dùng ở: `StartPointScreen_default`.

- **mặc định**:
  - gốc: cao 32, lề ngoài trên 0, phải 0, dưới 8 (sm), trái 0, xếp ngang, căn trục chính đầu, trục phụ giữa
  - `b`: rộng 48, cao 32, viền 2 (thin) outline nét đứt, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, chữ titleSmall, màu chữ onSurfaceVariant
  - `s`: cao 2, nền outline
  - `here`: nền focusAction, viền 2 (thin) focusAction, bo góc 8 (sm), căn trục chính giữa, trục phụ giữa, chữ titleSmall, màu chữ onFocusAction

### RouteCard

Một lựa chọn điểm bắt đầu. Lớp trong HTML nguồn: `route`. Dùng ở: `StartPointScreen_default`.

- **[new]**:
  - gốc: nền focus, bo góc hai góc trên 24 (lg), đệm trên 24 (lg), phải 16 (md), dưới 32 (xl), trái 16 (md), xếp dọc, cách 8 (sm), chiếm phần cao còn lại, nội dung bắt đầu từ trên
  - `line4`: xếp ngang, cách 16 (md), căn trục chính đầu, trục phụ giữa, chiếm phần cao còn lại, nội dung bắt đầu từ trên
  - `line4 > contour`: rộng 83, cao 32, màu toneNOnFocus
  - `h2`: chữ headlineSmall, màu chữ onFocus
  - `p`: chữ bodyLarge, màu chữ onFocus
- **[test]** (phần khác so với [new]):
  - gốc: nền surface, bo góc 24 (lg), đệm trên 20 (mdl), phải 16 (md), dưới 16 (md), trái 16 (md), lề ngoài dọc 0, ngang 16 (md), không chiếm
  - `h2`: màu chữ onBackground
  - `p`: màu chữ onSurfaceVariant
  - `facts`: đệm dọc 8 (sm), ngang 0, xếp dọc, cách 8 (sm)

### StageEvidence

Một chặng đã kiểm: số câu đúng, thanh từng câu, lời giải thích. Lớp trong HTML nguồn: `evidence`. Dùng ở: `PlacementScreen_result`.

- **mặc định**:
  - gốc: rộng 379, cao 104, nền surface, bo góc 16 (md), đệm 16 (md), xếp dọc, cách 8 (sm)
  - `top`: rộng 347, cao 24, xếp ngang, căn trục chính hai đầu, trục phụ giãn
  - `top > span`: cao 24, chữ titleSmall, màu chữ onBackground
  - `bar`: rộng 347, cao 12, xếp ngang, cách 4 (xs)
  - `bar > on`: rộng 54, cao 12, nền primary, viền 2 (thin) primary, bo góc tròn hết
  - `bar > i`: rộng 54, cao 12, viền 2 (thin) outline, bo góc tròn hết
  - `p`: rộng 347, cao 20, chữ bodyMedium, màu chữ onSurfaceVariant

### TopBar (bổ sung)

Đã có ở bảng của bài học; dưới đây là phần và trạng thái thêm. Lớp trong HTML nguồn: `topbar`. Dùng ở: `PlacementScreen_error`, `PlacementScreen_loading`, `StartPointScreen_default`.

- **mặc định**:
  - `count`: chữ labelMedium, màu chữ onSurfaceVariant

### StatusBadge (bổ sung)

Đã có ở bảng của bài học; dưới đây là phần và trạng thái thêm. Lớp trong HTML nguồn: `badge`. Dùng ở: `GoalScreen_default`, `GoalScreen_selected`.

- **[info]** (phần khác so với [good]):
  - gốc: nền primary, đẩy về cuối hàng
  - `icon`: màu onPrimary
