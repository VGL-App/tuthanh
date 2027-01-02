---
id: T-016
title: Màn kết quả bài
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-36, KB-37, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-010, T-015, T-022, T-013]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-016: MÀN KẾT QUẢ BÀI

## Mô tả

Làm màn người học thấy khi xong bài: điểm, đạt hay chưa, câu sai, từ mới và bài tiếp theo.

## Phạm vi

- Đang chờ máy chủ: điểm app tự tính, chưa có nút vào bài sau, "Về lộ trình" bấm được.
- Đạt: điểm, từ mới, nút ghi tên bài tiếp theo; không còn bài hay bài sau cần gói thì nút chính là "Về lộ trình".
- Chưa đạt: điểm, ngưỡng, còn thiếu bao nhiêu, câu sai, "Học lại bài".
- Gửi lỗi, hay máy chủ trả `lessonResult` là `null` (chưa gửi xong): vẫn thấy điểm và nút "Gửi lại" dùng cùng mã, không nói bài sau đã mở.
- **Chưa tính được điểm:** máy chủ trả `score` là `null` và `passed` là `false` (không còn câu tính điểm nào sau khi trừ `omitted` và câu bị từ chối, và có ít nhất một câu bị từ chối) thì báo chưa tính được điểm, không ghi phần trăm, có nút làm lại bài, không có lối vào bài sau (KB-37, tiêu chí cuối). Thiết kế chưa vẽ màn này; dùng `StateMessage`.

**Không bao gồm:**

- Thẻ điểm nói (lát 7, 8), câu phần kiểu đề gộp một dòng (lát 6), giữ điểm cao nhất (lát 2), chuỗi ngày và các lời mời (lát 11), theo bảng ở mục 9 của spec.
- Lời "đã giữ trên máy" của ảnh `LessonResultScreen_submit-error`: lát này chưa có hàng chờ nên không được nói vậy. Plan chốt câu chữ và ghi chỗ lệch với ảnh; KB-39 trọn vẹn ở lát 2.
- Ba màn của KB-11 (T-017).

## File chính

- `feature/lesson/`: `LessonResultScreen`, chữ hiển thị ở file tài nguyên riêng để không đụng T-017.

## Tài liệu cần đọc

- Plan `plans/T-015-bai-hoc-phan-xu-ly.md`, mục 6, phần "Cho ticket sau".
- Plan `plans/T-010-thanh-phan-ket-qua-va-tab.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-016.
- Spec `lesson`, KB-36, KB-37, KB-43 và mục 9 (lát 1 và bảng để lại).
- `docs/features/lesson/design/context/`: `LessonResultScreen_passed_light.md`, `LessonResultScreen_passed_dark.md`, `LessonResultScreen_failed_light.md`, `LessonResultScreen_submit-error_light.md`.
- `docs/features/lesson/design/README.md`, mục 2.1 và 6.
- `docs/research/lesson-contract.md`, mục 5, ý không còn câu tính điểm nào và ý `lessonResult` là `null`.

## Rủi ro sơ bộ

Trung bình: một màn nhiều trạng thái, chỉ sửa trong `:feature:lesson`. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 1 của các kịch bản trên đạt, gồm tiêu chí `score` là `null`.
- [ ] Screenshot test cùng tên ảnh đạt (sáng, tối), chưa đạt và gửi lỗi; thêm trạng thái đang chờ, chưa tính được điểm và khung 360 x 640.
- [ ] Có test `lessonResult` là `null`: thấy điểm app tự tính và "Gửi lại", không có nút vào bài sau.
- [ ] Có test 79,9% không ghi thành 80%.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
