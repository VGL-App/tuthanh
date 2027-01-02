---
id: T-028
title: Các dạng chọn, xếp còn lại và thẻ ngữ pháp
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-2, KB-12, KB-14, KB-15, KB-16, KB-17, KB-19, KB-20, KB-21, KB-43]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-013, T-022, T-027]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-028: CÁC DẠNG CHỌN, XẾP CÒN LẠI VÀ THẺ NGỮ PHÁP

## Mô tả

Làm `lesson` lát 3. Tám dạng bài còn lại không cần bàn phím, micro hay bảng viết.

## Phạm vi

- Thẻ ngữ pháp, chọn hình, chọn pinyin, phân biệt thanh, ghép cặp, xếp câu, điền từ, bỏ từ thừa; mỗi dạng một file, đăng ký qua `ExerciseType`.
- Câu hỏi cách đọc thì ẩn pinyin theo KB-2.
- Bài kiểm tra đầu vào (spec `onboarding`, KB-9) cũng dùng chọn hình, chọn pinyin và phân biệt thanh, trong khung câu hỏi của T-048.
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/exercise/`, `core/designsystem/`

## Tài liệu cần đọc

- Spec `lesson`, KB-2, KB-12, KB-14, KB-15, KB-16, KB-17, KB-19, KB-20, KB-21, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_intro-grammar_light`, `LessonScreen_choose-image_light`, `LessonScreen_choose-pinyin_light`, `LessonScreen_tone-contrast_light`, `LessonScreen_match-pairs_light`, `LessonScreen_build-sentence_light`, `LessonScreen_fill-blank_light`, `LessonScreen_remove-extra_light`.

## Rủi ro sơ bộ

Cao: chạm `:core:exercise` và `:core:designsystem`.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 3 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
