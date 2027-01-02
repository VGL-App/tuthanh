---
id: T-061
title: Lượt ôn, phần xử lý
feature: review
spec: features/review/spec.md
scenarios: [KB-4, KB-5, KB-6, KB-7, KB-8, KB-9, KB-10, KB-11, KB-17, KB-18]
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

# T-061: LƯỢT ÔN, PHẦN XỬ LÝ

## Mô tả

Làm phần xử lý của một lượt ôn: tải lượt, lật thẻ, tự chấm, hỏi lại từ quên, dừng giữa chừng và kết quả. Giao diện ở T-064, T-065.

## Phạm vi

- Tải lượt, lượt rỗng, lượt ít thẻ hơn số trên nút, lượt toàn thẻ hỏng và tải lại một lần (KB-4).
- Lật thẻ, "Quên", "Nhớ", chặn chạm đúp, sang thẻ sau không chờ mạng (KB-5, KB-6).
- Tiếng tải phía sau, trạng thái loa từng thẻ, tải lại, mất mạng thì giữ đúng thẻ và mặt; thẻ hỏng bị bỏ và được báo (KB-7). Giọng mẫu tự phát một lần ở thẻ cách đọc.
- Gửi khi mọi thẻ có lần trả lời đầu, hỏi lại từ quên một lần (KB-8); dừng, thoát ngay, báo thẻ hỏng (KB-9).
- Trạng thái của màn kết quả: chờ, đã ghi, qua nửa đêm, còn từ đến hạn, gửi lỗi (KB-10, KB-11).
- Giữ thẻ, mặt, câu đã trả lời và hộp đang hỏi khi xoay máy; không tự phát lại tiếng (KB-17).
- Sự kiện `review_started`, `review_completed`, `review_exited`. Nguồn của lượt là một tham số, để T-071 dùng lại.

**Không bao gồm:**

- Giao diện (T-064, T-065); trang Ôn tập (T-062); app bị đóng giữa lượt (T-067); thẻ viết (T-076).

## File chính

- `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-4 tới KB-11, KB-17, KB-18, và mục 6: sự kiện phân tích, mẫu B, C, D.

## Rủi ro sơ bộ

Cao: nhiều trạng thái nối nhau, quyết định dữ liệu học gửi đi, thêm ba sự kiện phân tích. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Phần xử lý của các tiêu chí ở KB-4 tới KB-10 đạt, trừ tiêu chí app bị đóng đột ngột của KB-9.
- [ ] Kết quả gửi đi đúng lần trả lời đầu, không có lần hỏi lại; không đổi khi trình đọc màn hình bật (KB-18), có test.
- [ ] Ba sự kiện ghi đúng lúc, đúng tham số, gửi lại không ghi thêm, có test.
