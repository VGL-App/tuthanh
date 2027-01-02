---
id: T-029
title: Bàn phím pinyin
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-22]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-022]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-029: BÀN PHÍM PINYIN

## Mô tả

Làm `lesson` lát 4. Dạng gõ pinyin với bàn phím riêng có phím thanh.

## Phạm vi

- Bàn phím trong app, ô nhập và chấm theo KB-22.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/exercise/`

## Tài liệu cần đọc

- Spec `lesson`, KB-22 và bảng lát ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_type-pinyin_light`.

## Rủi ro sơ bộ

Cao: chạm `:core:exercise`; trình đọc màn hình với bàn phím riêng.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 4 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
