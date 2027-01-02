---
id: T-033
title: Lỗi chấm, hết lượt, bỏ câu nói, phản hồi thanh
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-31, KB-32, KB-33, KB-34, KB-36, KB-38, KB-43]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-032]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-033: LỖI CHẤM, HẾT LƯỢT, BỎ CÂU NÓI, PHẢN HỒI THANH

## Mô tả

Làm `lesson` lát 8. Mọi đường không thuận lợi của câu nói, và phản hồi về thanh sau cờ tính năng.

## Phạm vi

- Phản hồi thanh sau cờ, mặc định tắt (KB-31); chưa chấm được (KB-32); hết lượt (KB-33); tắt câu nói (KB-34); kết quả có câu nói bị bỏ (KB-38).
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.
- Thẻ điểm nói khi mọi câu đều tự so (KB-36, lát 1 để lại).

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/config/`, `core/exercise/`, `feature/lesson/`

## Tài liệu cần đọc

- Spec `lesson`, KB-31, KB-32, KB-33, KB-34, KB-36, KB-38, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_speech-tone-named_light`, `LessonScreen_speech-tone-unknown_light`, `LessonScreen_no-speech_light`, `LessonScreen_too-noisy_light`, `LessonScreen_wrong-text_light`, `LessonScreen_scoring-error_light`, `LessonScreen_quota-before-recording_light`, `LessonScreen_quota-exceeded_light`, `LessonScreen_speaking-off-dialog_light`, `LessonResultScreen_speaking-skipped_light`.

## Rủi ro sơ bộ

Cao: cờ tính năng mới và giới hạn lượt do máy chủ giữ.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 8 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
