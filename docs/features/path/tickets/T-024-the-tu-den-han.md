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
depends_on: [T-019, T-020, T-057, T-060, T-066]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-024: THẺ TỪ ĐẾN HẠN ÔN TRÊN LỘ TRÌNH

## Mô tả

Làm `path` lát 3: thẻ nhắc số từ đến hạn ôn trên trang Học và lối sang ôn tập.

## Phạm vi

- Thẻ từ đến hạn và hành động của nó, theo KB-2. Bấm "Ôn" tới trang Ôn tập, không vào thẳng lượt ôn.
- Gửi xong kết quả ôn thì lộ trình tải lại; chưa tải lại được thì ẩn thẻ (spec `review`, KB-1).
- Kết quả ôn đang gửi hay chờ gửi, hoặc `feature_review_enabled` tắt, thì ẩn thẻ (spec `review`, KB-1).

**Không bao gồm:**

- Trang Ôn tập và lượt ôn (T-061 tới T-066); trạng thái gửi kết quả ôn (T-060).

## File chính

- `feature/path/`, `app/` (lối sang trang Ôn tập)

## Tài liệu cần đọc

- Spec `path`, KB-2 và bảng lát ở mục 9.
- Spec `review`, KB-1, ba ý về lộ trình.
- `docs/features/path/design/context/PathScreen_review-due_light.md`.

## Rủi ro sơ bộ

Trung bình: cần `review` lát 1 có trước; hiện số cũ thì người học bị mời ôn lại từ vừa ôn. Thẻ dùng chung chỗ với thẻ "Chưa cập nhật được lộ trình" của T-019.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-2 đạt.
- [ ] Ba tiêu chí về lộ trình ở KB-1 của spec `review` đạt: tới trang Ôn tập, tải lại sau khi gửi xong, ẩn thẻ khi đang gửi, chờ gửi, chưa tải lại được hay cờ tắt; có test cho từng trường hợp.
- [ ] Screenshot test cùng tên ảnh thiết kế đã dẫn, kèm khung 360 x 640.
