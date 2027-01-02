---
id: T-031
title: Phần làm như đề thi
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-8, KB-9, KB-36, KB-37, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-027, T-030]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-031: PHẦN LÀM NHƯ ĐỀ THI

## Mô tả

Làm `lesson` lát 6. Phần cuối bài làm như đề: nộp cả bộ rồi mới biết đúng sai.

## Phạm vi

- Làm, sửa, nộp (KB-8) và xem lại (KB-9).
- Dòng phần kiểu đề trên màn kết quả, đã để lại ở T-016.
- Chốt khi nộp phần kiểu đề và gộp điểm phần này (KB-36); câu sai của phần này gộp một dòng ở màn kết quả (KB-37). Lát 1 để lại.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/exercise/`, `feature/lesson/`

## Tài liệu cần đọc

- Spec `lesson`, KB-8, KB-9, KB-36, KB-37, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_exam-question_light`, `LessonScreen_exam-submit-dialog_light`, `LessonScreen_exam-review_light`.

## Rủi ro sơ bộ

Cao: đổi cách tính điểm của lượt học.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 6 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
