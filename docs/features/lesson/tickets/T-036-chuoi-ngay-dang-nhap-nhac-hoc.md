---
id: T-036
title: Chuỗi ngày, mời đăng nhập, mời nhắc học
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-40, KB-41, KB-42, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-016, T-017, T-027]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-036: CHUỖI NGÀY, MỜI ĐĂNG NHẬP, MỜI NHẮC HỌC

## Mô tả

Làm `lesson` lát 11. Các lời mời sau màn kết quả.

## Phạm vi

- Chuỗi ngày (KB-40), mời đăng nhập (KB-41), mời nhắc học và quyền thông báo (KB-42).

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `feature/lesson/`

## Tài liệu cần đọc

- Spec `lesson`, KB-40, KB-41, KB-42, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonResultScreen_streak_light`, `LessonResultScreen_signup-prompt_light`, `LessonResultScreen_reminder-prompt_light`, `LessonResultScreen_reminder-denied_light`.

## Rủi ro sơ bộ

Cao: quyền thông báo và đăng nhập. Logo Google phải theo hướng dẫn thương hiệu của Google. Cần spec hồ sơ và onboarding.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 11 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
