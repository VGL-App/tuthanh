---
id: T-039
title: FactRow, nút đang xử lý và biểu tượng
feature: onboarding
spec: features/onboarding/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: []
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-039: FACTROW, NÚT ĐANG XỬ LÝ VÀ BIỂU TƯỢNG

## Mô tả

Thêm vào `:core:designsystem` các thành phần mà phần mở đầu và ôn tập cùng dùng. Người học chưa thấy gì.

## Phạm vi

- `FactRow`: biểu tượng kèm một hoặc hai dòng chữ.
- Trạng thái đang xử lý của `AppButton`, và của `PrimaryButton` nếu lúc làm vẫn chưa có: không nhận chạm, trình đọc màn hình biết nút đang bận.
- Biểu tượng `ic_schedule`, `ic_info`, `ic_headphones`, `ic_swap_horiz`, `ic_arrow_back`, `ic_translate`, `ic_record_voice_over`; cái nào đã có thì bỏ qua.
- Trang catalog cho các phần mới.

**Không bao gồm:**

- `AppDialog` (T-037).
- `FocusBand`, `GoalOption`, `RouteCard`, `StageStops`, `StageEvidence`: nằm trong feature (T-043, T-049, T-052).
- `SettingGroup`, `SettingRow` (T-068).

## File chính

- `core/designsystem/`: thành phần, biểu tượng, catalog.

## Tài liệu cần đọc

- `docs/features/onboarding/design/README.md`, mục 3; `design/context/components.md` của `onboarding` và `lesson`.
- `docs/features/review/design/README.md`, mục 3, cho hai biểu tượng của ôn tập.
- `docs/features/path/design/README.md`, mục 3: nguồn, giấy phép và cách chuyển biểu tượng.

## Rủi ro sơ bộ

Cao: sửa module core dùng chung. Chỉ thêm, không đổi hình của nút ở các trạng thái đang có; ảnh chuẩn cũ phải giữ nguyên.

## Định nghĩa hoàn thành

- [ ] Thành phần khớp số liệu thiết kế ở bản sáng, bản tối và chữ 200%, có screenshot test.
- [ ] Nút đang xử lý không gọi hành động khi chạm, có test.
- [ ] Trang catalog mới vừa khung theo `CatalogPageLayoutTest`; ảnh chuẩn cũ không đổi.
