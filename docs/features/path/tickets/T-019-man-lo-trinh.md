---
id: T-019
title: Màn lộ trình
feature: path
spec: features/path/spec.md
scenarios: [KB-1, KB-3, KB-7, KB-12]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-010, T-018]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-019: MÀN LỘ TRÌNH

## Mô tả

Làm trang Học: chuỗi ngày, số phút hôm nay, chặng và danh sách bài với bài nổi bật trong thẻ lớn.

## Phạm vi

- `PathScreen` ở các trạng thái khung chờ, đã tải, lỗi, và lộ trình cũ kèm dòng báo.
- Thành phần chỉ `path` dùng, để trong feature: `HomeTopBar`, `StageHeader`, `SegmentedProgress`, `Milestone`, `StagePeek`.
- Tự cuộn tới bài nổi bật sau khi tải; bài nổi bật là bài duy nhất có nút.
- Chạm bài khóa thì hiện lý do ngắn.
- Lỗi ở lần tải đầu thì ẩn chuỗi ngày và số phút, theo spec chứ không theo ảnh.
- Trình đọc màn hình đọc tên bài, trạng thái và lý do khóa; xoay máy giữ chỗ cuộn.
- Hàm điều hướng của feature, trả ra ngoài: mở bài theo mã.

**Không bao gồm:**

- Khung bốn tab và đăng ký vào `AppNavHost` (T-020).
- Chạm bài đã xong để học lại (`path` lát 2); ở lát này dòng bài đã xong không bấm được.
- Các phần của KB-1 và KB-3 thuộc `path` lát 2 tới 5, như đã liệt kê ở T-018.

## File chính

- `feature/path/`: `PathScreen`, `PathRoute`, `navigation/`.

## Tài liệu cần đọc

- Spec `path`, KB-1, KB-3, KB-7, KB-12.
- `docs/features/path/design/context/`: `PathScreen_default_light.md`, `PathScreen_default_dark.md`, `PathScreen_loading_light.md`, `PathScreen_error_light.md`.
- `docs/features/path/design/README.md`, mục 2.1, 2.3 và 6.
- `docs/features/lesson/design/context/components.md`: mục 2; mục 4, phần của năm thành phần trên.

## Rủi ro sơ bộ

Trung bình: một màn mới trong một feature, có đường nối và ô mốc vẽ riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 1 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên bốn ảnh thiết kế đã dẫn, kèm khung 360 x 640; ảnh lỗi chụp theo spec.
- [ ] Ở chữ hệ thống 200%, khung 360 x 640, hệ số chữ Hán 1,3: chữ không bị cắt hay đè.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
