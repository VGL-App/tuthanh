---
id: T-026
title: Thi vượt chặng
feature: path
spec: features/path/spec.md
scenarios: [KB-4, KB-8, KB-9, KB-10, KB-11]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-023]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-026: THI VƯỢT CHẶNG

## Mô tả

Làm `path` lát 5: giới thiệu bài thi vượt, làm bài, kết quả vượt được và chưa vượt được, kèm lối vào từ bảng khóa của KB-4.

## Phạm vi

- KB-8, KB-9, KB-10, KB-11 và nút thi vượt của KB-4.
- Trước khi viết plan phải tách nhỏ ticket này, và chốt cách máy chủ trả kết quả bài thi (hợp đồng dữ liệu, mục 8.3).

**Không bao gồm:**

- Trường hợp liên quan tới gói trả phí khi T-025 chưa xong.

## File chính

- `feature/path/`

## Tài liệu cần đọc

- Spec `path`, các kịch bản trên và bảng lát ở mục 9.
- `docs/features/path/design/context/`: `CheckpointScreen_intro_light.md`, `CheckpointScreen_question_light.md`, `CheckpointScreen_passed_light.md`, `CheckpointScreen_failed_light.md`.

## Rủi ro sơ bộ

Cao: luồng nhiều màn, kết quả do máy chủ quyết định. Cần `lesson` lát 2, 3, 4 và 5 xong trước, các lát đó chưa có ticket.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên bốn ảnh thiết kế đã dẫn, kèm khung 360 x 640.
