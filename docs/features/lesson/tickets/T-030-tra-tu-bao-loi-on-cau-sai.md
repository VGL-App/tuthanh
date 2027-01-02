---
id: T-030
title: Tra từ, báo lỗi câu, vòng ôn câu sai
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-4, KB-6, KB-7, KB-10, KB-36, KB-43]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-017, T-027, T-069]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-030: TRA TỪ, BÁO LỖI CÂU, VÒNG ÔN CÂU SAI

## Mô tả

Làm `lesson` lát 5. Chạm vào từ để xem nghĩa, báo lỗi một câu, và ôn lại câu sai trong phiên.

## Phạm vi

- Bảng nghĩa nhỏ (KB-6), nút cờ ở bảng phản hồi và hộp báo lỗi (KB-7), vòng ôn câu sai (KB-10).
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.
- Bảng nghĩa của đáp án vẫn đóng khi sai lần đầu (KB-4); bài chốt trước vòng ôn câu sai (KB-36). Lát 1 để lại.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/exercise/`, `feature/lesson/`

## Tài liệu cần đọc

- Spec `lesson`, KB-4, KB-6, KB-7, KB-10, KB-36, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_word-sheet_light`, `LessonScreen_report-dialog_light`, `LessonScreen_review-mistakes_light`.

## Rủi ro sơ bộ

Cao: sửa khung câu hỏi của `:core:exercise`; báo lỗi gửi dữ liệu lên máy chủ, không kèm dữ liệu cá nhân. Phụ thuộc T-069 vì nút "Lưu từ" ở bảng nghĩa dùng lời gọi lưu từ và `savedWordIds` làm ở đó.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 5 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
