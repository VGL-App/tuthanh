---
id: T-034
title: Đóng vai hội thoại
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-26, KB-43]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-032, T-033]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-034: ĐÓNG VAI HỘI THOẠI

## Mô tả

Làm `lesson` lát 9. Người học đóng một vai trong hội thoại và nói từng lượt.

## Phạm vi

- Bốn trạng thái lượt thoại của KB-26, dùng lại `DialogueTurn` của T-022.
- Chốt `attemptId` của từng lượt với hợp đồng dữ liệu trước khi viết plan.
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/exercise/`

## Tài liệu cần đọc

- Spec `lesson`, KB-26, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_dialogue-partner-turn_light`, `LessonScreen_dialogue-user-turn_light`, `LessonScreen_dialogue-scored_light`, `LessonScreen_dialogue-last-turn_light`.

## Rủi ro sơ bộ

Cao: chạm `:core:exercise` và hợp đồng dữ liệu.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 9 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
