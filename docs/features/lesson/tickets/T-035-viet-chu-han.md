---
id: T-035
title: Viết chữ Hán
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-1, KB-2, KB-23, KB-24, KB-36, KB-43]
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

# T-035: VIẾT CHỮ HÁN

## Mô tả

Làm `lesson` lát 10. Viết chữ theo nét, làm cùng feature luyện viết.

## Phạm vi

- Bốn mức gợi ý (KB-23), báo nét sai hướng, sai thứ tự (KB-24), và phần nét chữ của KB-1.
- Lát này lớn: tách thành nhiều ticket trước khi viết plan, mỗi ảnh dưới đây giữ đúng một ticket.
- Tải nét chữ và lỗi kết nối lúc tải nét chữ (KB-1); giữ nét đã viết khi xoay máy (KB-2); mọi câu tính điểm được bỏ qua nhờ nút của trình đọc màn hình (KB-36). Lát 1 để lại.

**Không bao gồm:**

- Các lát khác ở mục 9 của spec.

## File chính

- `core/exercise/`

## Tài liệu cần đọc

- Spec `lesson`, KB-1, KB-2, KB-23, KB-24, KB-36, KB-43, bảng lát và bảng "Tiêu chí của lát 1 để lại" ở mục 9.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/lesson/design/`: `LessonScreen_write-character-hint-3_light`, `LessonScreen_write-character-hint-2_light`, `LessonScreen_write-character-hint-1_light`, `LessonScreen_write-character-hint-0_light`, `LessonScreen_write-character-wrong-direction_light`, `LessonScreen_write-character-wrong-order_light`.

## Rủi ro sơ bộ

Cao: dữ liệu nét chữ có giấy phép Arphic, chờ người rành luật xem trước khi phát hành. Cần spec luyện viết.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 10 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640.
