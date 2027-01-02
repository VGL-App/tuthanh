---
id: T-018
title: Lộ trình, phần xử lý
feature: path
spec: features/path/spec.md
scenarios: [KB-1, KB-3, KB-7]
owner: Nhật
status: on-staging
risk: medium
size: S
depends_on: [T-003]
sprint:
plan: features/path/plans/T-018-lo-trinh-phan-xu-ly.md
auto_run:
created: 2027-01-02
---

# T-018: LỘ TRÌNH: PHẦN XỬ LÝ

## Mô tả

Làm ViewModel và các trạng thái của trang Học: tải lộ trình, chọn bài nổi bật theo máy chủ, tải lại khi người học quay về. Chưa có màn hình; T-019 vẽ các trạng thái này.

## Phạm vi

- `PathUiState`: khung chờ, đã tải, lỗi ở lần tải đầu, và đã tải nhưng lần cập nhật sau bị lỗi (giữ lộ trình cũ kèm dòng báo).
- Bài nổi bật và trạng thái mở khóa lấy từ máy chủ, app không tự tính; nút "Học" hay "Học lại" kèm điểm.
- Tải lại khi quay về từ bài học; lỗi kết nối thì tải lại khi có mạng.
- Chạm bài khóa thì có lý do ngắn, ví dụ "Học xong bài 3 để mở".
- Lần tải đầu lỗi thì không có số chuỗi ngày và số phút.

**Không bao gồm:**

- Giao diện (T-019), nối với bài học (T-020).
- Chạm bài đã xong để học lại (`path` lát 2).
- "Học tiếp", số phút còn lại, kết quả chưa gửi, hai khóa trên một trang, bảng lý do khóa (`path` lát 2); thẻ mời gói (lát 4); từ đến hạn (lát 3); thi vượt (lát 5).

## File chính

- `feature/path/`: `PathViewModel`, `PathUiState`.

## Tài liệu cần đọc

- Spec `path`, KB-1, KB-3, KB-7 và mục 9, bảng "Thứ tự làm đề xuất", lát 1.
- `docs/research/lesson-contract.md`, mục 8.1.
- ADR-1001, mục 7; ADR-0024.

## Rủi ro sơ bộ

Trung bình: chỉ sửa trong `:feature:path`, nhưng dữ liệu của lộ trình còn là đề xuất với backend.

## Định nghĩa hoàn thành

- [ ] Phần xử lý của các tiêu chí thuộc lát 1 đạt, có unit test cho từng trạng thái.
- [ ] Test quay về khi máy chủ lỗi: lộ trình cũ còn nguyên, có dòng báo và thử lại được.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
