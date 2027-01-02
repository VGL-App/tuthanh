---
id: T-010
title: Thành phần kết quả, trạng thái và thanh tab
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-007, T-008, T-009]
sprint:
plan: features/lesson/plans/T-010-thanh-phan-ket-qua-va-tab.md
auto_run:
created: 2027-01-02
---

# T-010: THÀNH PHẦN KẾT QUẢ, TRẠNG THÁI VÀ THANH TAB

## Mô tả

Làm các thành phần của màn kết quả, màn lỗi, khung chờ và thanh bốn tab trong `:core:designsystem`. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- Kết quả: `ResultBand`, `ScoreLine`, `ScoreGauge`, `WordRow`, `InfoCard`.
- Trạng thái: `StateMessage` (lỗi, thông báo kèm nút), `Skeleton` (khung chờ).
- `BottomNav` bốn tab, nhận danh sách tab từ nơi gọi.
- Sửa `ProgressBar` của T-007 cho khớp thiết kế: bỏ khấc nhỏ ở chỗ nối giữa phần đã làm và nền, và phần đã làm đang dài hơn khoảng 4 dp. Giữ `ProgressBarRangeInfo`. Ảnh chuẩn cũ nào đổi vì việc này thì ghi lại, gồm ảnh của T-009 có thanh tiến độ.

**Không bao gồm:**

- Màn kết quả (T-016), màn lộ trình (T-019), khung tab của app (T-020).
- Thẻ điểm nói, chuỗi ngày, các dòng của phần kiểu đề (lát sau).

## File chính

- `core/designsystem/`; chữ hiển thị ở file tài nguyên riêng, không chung với T-009.

## Tài liệu cần đọc

- `docs/features/lesson/design/context/components.md`, mục 4, phần của từng thành phần trên.
- `docs/features/lesson/design/context/`: `LessonResultScreen_passed_light.md`, `LessonResultScreen_failed_light.md`.
- `docs/features/path/design/context/`: `PathScreen_loading_light.md`, `PathScreen_error_light.md`.
- Spec `lesson`, KB-43; spec `path`, KB-12.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). `Skeleton` có hiệu ứng chạy mãi, nên ảnh chụp phải dừng đồng hồ. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Mỗi thành phần có trang catalog sáng và tối, có test vừa khung.
- [ ] `ScoreGauge` đúng ở 0%, mức ngay dưới ngưỡng, đúng ngưỡng và 100%.
- [ ] Ở khung 360 x 640 với chữ hệ thống 200%, chữ không bị cắt hay đè.
- [ ] Trình đọc màn hình đọc được điểm, từng từ và tab đang chọn.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
