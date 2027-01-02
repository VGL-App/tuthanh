---
id: T-024
title: Thẻ từ đến hạn ôn trên lộ trình
feature: path
spec: features/path/spec.md
scenarios: [KB-2]
owner: Nhật
status: backlog
risk: medium
size: S
depends_on: [T-019, T-020]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-024: THẺ TỪ ĐẾN HẠN ÔN TRÊN LỘ TRÌNH

## Mô tả

Làm `path` lát 3: thẻ nhắc số từ đến hạn ôn trên trang Học và lối sang ôn tập.

## Phạm vi

- Thẻ từ đến hạn và hành động của nó, theo KB-2.

**Không bao gồm:**

- Màn ôn tập, thuộc feature ôn tập.

## File chính

- `feature/path/`

## Tài liệu cần đọc

- Spec `path`, KB-2 và bảng lát ở mục 9.
- `docs/features/path/design/context/PathScreen_review-due_light.md`.

## Rủi ro sơ bộ

Trung bình: cần feature ôn tập có trước, feature đó chưa có spec. Thẻ dùng chung chỗ với thẻ "Chưa cập nhật được lộ trình" của T-019.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-2 đạt.
- [ ] Screenshot test cùng tên ảnh thiết kế đã dẫn, kèm khung 360 x 640.
