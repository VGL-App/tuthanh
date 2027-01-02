---
id: T-025
title: Khóa vì gói trả phí trên lộ trình
feature: path
spec: features/path/spec.md
scenarios: [KB-1, KB-6]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-023]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-025: KHÓA VÌ GÓI TRẢ PHÍ TRÊN LỘ TRÌNH

## Mô tả

Làm `path` lát 4: bảng cho bài cần gói, quay lại sau khi mua, thẻ mời khi xong HSK 1 và trạng thái gói hết hạn.

## Phạm vi

- KB-6, và tiêu chí xong HSK 1, gói hết hạn của KB-1.

**Không bao gồm:**

- Màn gói trả phí và thanh toán.

## File chính

- `feature/path/`

## Tài liệu cần đọc

- Spec `path`, KB-1, KB-6 và bảng lát ở mục 9.
- `docs/features/path/design/context/PathScreen_locked-premium_light.md`.

## Rủi ro sơ bộ

Cao: liên quan tới quyền đã mua. Cần feature gói trả phí có trước, feature đó chưa có spec.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 4 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên ảnh thiết kế đã dẫn, kèm khung 360 x 640.
