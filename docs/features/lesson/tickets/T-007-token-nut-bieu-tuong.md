---
id: T-007
title: Token, nút và biểu tượng
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: []
sprint:
plan: features/lesson/plans/T-007-token-nut-bieu-tuong.md
auto_run:
created: 2027-01-02
---

# T-007: TOKEN, NÚT VÀ BIỂU TƯỢNG

## Mô tả

Bổ sung vào `:core:designsystem` các giá trị và nút cơ bản mà thiết kế của `path` và `lesson` dùng. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- Token còn thiếu: khoảng cách, bán kính, nét, cỡ, màu `scrim` sáng và tối.
- Sửa `ProgressBar` (màu nền, tham số chiều cao) và `PrimaryButton` (cỡ biểu tượng, màu khi mờ).
- Thành phần mới: `AppButton` (chữ, phụ, trên nền `focus`), `AppIconButton`, `AppChip`.
- Biểu tượng mà các màn của lát 1 dùng, kèm giấy phép Apache 2.0.
- Tách mỗi trang catalog ra một file và tạo sẵn điểm đăng ký trang cho T-008, T-009 và T-010, để ba ticket đó chỉ thêm file của mình, không sửa chung một chỗ.
- Trong lát 0, chỉ ticket này được ghi lại ảnh chuẩn đã có.

**Không bao gồm:**

- Phông chữ Hán và đường thanh (T-008), thành phần câu hỏi (T-009), thành phần kết quả và tab (T-010).
- Biểu tượng chỉ dùng ở lát sau.

## File chính

- `core/designsystem/`, `docs/design-system/tokens.json`.

## Tài liệu cần đọc

- `docs/features/lesson/design/context/components.md`: mục 1; mục 4, các phần `AppButton`, `AppIconButton`, `AppChip`, `ProgressBar`.
- `docs/features/lesson/design/README.md`, mục 3; biểu tượng ở `handoff/` của hai feature.
- ADR-0008.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Sửa `ProgressBar` và `PrimaryButton` làm đổi ảnh chuẩn của màn đã có; plan phải liệt kê từng ảnh được ghi lại. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Giá trị token khớp bảng ở `components.md`, có test.
- [ ] Mỗi thành phần có trang catalog sáng và tối, có test vừa khung.
- [ ] Vùng chạm ít nhất 48 dp; thành phần không bị cắt ở chữ hệ thống 200%.
- [ ] Chỉ ảnh chuẩn mà plan nêu bị đổi.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
