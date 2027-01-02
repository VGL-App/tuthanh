---
id: T-027
title: Lưu chỗ dở, hàng chờ kết quả
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-2, KB-5, KB-36, KB-39, KB-43]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-017, T-020]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-027: LƯU CHỖ DỞ, HÀNG CHỜ KẾT QUẢ

## Mô tả

Làm `lesson` lát 2. Lưu câu đang làm trên máy để thoát rồi học tiếp; kết quả chưa gửi được thì vào hàng chờ và tự gửi lại.

## Phạm vi

- Lưu chỗ dở và hộp "Học tiếp" của KB-5; mở lại đúng câu sau khi hệ thống đóng app (KB-2).
- Học lại bài đã đạt giữ điểm cao nhất, và lần học lại điểm thấp thì màn kết quả không nói "Chưa đạt bài" (plan T-016, mục 6); giữ chỗ dở khi mọi câu tính điểm đều bị bỏ (KB-36, lát 1 để lại).
- Hàng chờ kết quả và gửi bù (KB-39, KB-36); giữ cùng `sessionId`, `attemptId` khi gửi lại. Lời ở thẻ gửi lỗi của T-016 đổi theo.
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/api/`, `core/data/`, `feature/lesson/`

## Tài liệu cần đọc

- Spec `lesson`, KB-2, KB-5, KB-36, KB-39, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_resume-dialog_light`.

## Rủi ro sơ bộ

Cao: dữ liệu lưu trên máy và gửi trùng. Xem plan T-015, mục 6, phần lát 2.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 2 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
