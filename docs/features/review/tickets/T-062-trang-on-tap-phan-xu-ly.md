---
id: T-062
title: Trang Ôn tập, phần xử lý
feature: review
spec: features/review/spec.md
scenarios: [KB-1, KB-2, KB-3, KB-9, KB-11]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-038, T-060]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-062: TRANG ÔN TẬP, PHẦN XỬ LÝ

## Mô tả

Làm phần xử lý của trang Ôn tập: tải, tải lại, và quyết định khi nào được hiện số từ đến hạn để không mời ôn lại từ vừa ôn. Giao diện ở T-063.

## Phạm vi

- Trạng thái đang tải, có từ đến hạn, nhiều hơn một lượt, chưa có từ đến hạn, chưa có từ để ôn, lỗi.
- Tải lại khi quay lại tab, khi mở app vào ngày khác và khi kết quả ôn đã ghi; tải lại lỗi thì giữ nội dung cũ, trừ lúc vừa gửi xong kết quả ôn (KB-1).
- Kết quả ôn đang gửi hay chờ gửi: ẩn số và nút ôn, có "Gửi lại" (KB-9, KB-11).
- Cách ghi ngày của KB-2, tính từ `today` của máy chủ, dùng chung cho màn kết quả và từ đã lưu.
- Bài học tiếp cho nút chính của trang trống; không còn bài thì về trang Học.
- Sự kiện `review_due_viewed`.

**Không bao gồm:**

- Giao diện (T-063); lối vào từ đã lưu (T-071) và sổ lỗi sai (T-073); bài tiếp có kết quả chưa gửi được (T-067).

## File chính

- `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-1, KB-2, KB-3, KB-9, KB-11, và mục 6: mẫu A, sự kiện phân tích.

## Rủi ro sơ bộ

Cao: phải phối hợp với trạng thái gửi của T-060; sai thì hiện số cũ. Thêm một sự kiện phân tích. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Phần xử lý của các tiêu chí ở KB-1 (trừ ba ý về lộ trình và ý về lối vào), KB-2 (trừ "Gửi lại"), KB-3 đạt.
- [ ] Không có lúc nào hiện số cũ khi kết quả ôn đang gửi, chờ gửi hay vừa gửi xong, có test cho từng trạng thái.
- [ ] Cách ghi ngày có test cho ngày mai, hai, sáu, bảy ngày, và khi ngày của máy khác `today`.
- [ ] `review_due_viewed` ghi một lần mỗi lần vào trang, tải lại không ghi thêm, có test.
