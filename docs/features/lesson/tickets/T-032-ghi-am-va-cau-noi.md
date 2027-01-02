---
id: T-032
title: Quyền micro, ghi âm, câu nói
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-2, KB-25, KB-27, KB-28, KB-29, KB-30, KB-35, KB-36, KB-43]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-017, T-027]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-032: QUYỀN MICRO, GHI ÂM, CÂU NÓI

## Mô tả

Làm `lesson` lát 7. Câu đọc theo và câu có từ ẩn, ghi âm rồi chấm bằng bộ chấm giả.

## Phạm vi

- Xin quyền micro đúng lúc (KB-27, KB-28), ghi và chấm (KB-29), kết quả chấm (KB-30), và KB-35.
- Trong lúc ghi âm, không tiếng nào của app phát ra.
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.
- Đang ghi âm mà xoay máy hay hệ thống đóng app (KB-2); thẻ điểm nói, câu nói sau câu tính điểm cuối, bài chỉ có thẻ và câu nói (KB-36). Lát 1 để lại.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/audio/`, `core/exercise/`, `feature/lesson/`

## Tài liệu cần đọc

- Spec `lesson`, KB-2, KB-25, KB-27, KB-28, KB-29, KB-30, KB-35, KB-36, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_read-aloud_light`, `LessonScreen_speak-hidden_light`, `LessonScreen_mic-rationale_light`, `LessonScreen_mic-denied_light`, `LessonScreen_mic-blocked_light`, `LessonScreen_recording_light`, `LessonScreen_scoring_light`, `LessonScreen_speech-passed_light`, `LessonScreen_speech-failed_dark`, `LessonScreen_speech-failed_light`, `LessonScreen_speech-sentence_light`.

## Rủi ro sơ bộ

Cao: điểm chặn về quyền `RECORD_AUDIO` và dữ liệu giọng nói. Plan phải báo dev trước khi chạy (ADR-1008).

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 7 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
