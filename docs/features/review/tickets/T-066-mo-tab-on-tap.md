---
id: T-066
title: Mở tab Ôn tập trong app
feature: review
spec: features/review/spec.md
scenarios: [KB-1, KB-2, KB-3, KB-4, KB-10]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-020, T-059, T-063, T-064, T-065]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-066: MỞ TAB ÔN TẬP TRONG APP

## Mô tả

Tab Ôn tập mở trang thật thay cho "Sắp có". Người học ôn trọn một lượt trên bản staging rồi vào thẳng bài học tiếp theo. Xong ticket này là xong lát 1.

## Phạm vi

- Đích điều hướng của trang và lượt ôn, đăng ký trong `:app` theo `feature_review_enabled`; cờ tắt thì giữ như hiện nay.
- Lượt ôn che bốn tab; nút quay lại từ màn kết quả về trang, không về thẻ cuối (KB-10).
- "Học bài ..." mở đúng bài, "Về trang Học" đổi tab.
- `ScreenName` cho các màn mới; `AppLaunchTest` và kịch bản máy nếu bị ảnh hưởng.
- Mở thử bản staging release: ôn trọn một lượt, nghe được giọng mẫu.

**Không bao gồm:**

- Thẻ từ đến hạn và nút "Ôn" trên lộ trình (T-024).
- Hỏi học tiếp hay làm lại khi bài đang dở: cần T-027, kiểm ở T-067.

## File chính

- `app/`, `feature/review/` (`navigation/`)

## Tài liệu cần đọc

- Spec `review`, KB-1, KB-2, KB-3, KB-4, KB-10 và mục 8.
- Spec `path`, mục 9, đoạn "Tab và lối đi chưa làm".
- Ticket T-020 và plan của nó.

## Rủi ro sơ bộ

Trung bình: lần đầu code ôn tập chạy trong bản release đã rút gọn, R8 có thể bỏ lớp đọc JSON.

## Định nghĩa hoàn thành

- [ ] Bốn tab bấm được khi trang đang tải và khi lỗi (KB-1, KB-3), có test ở mức app.
- [ ] Ôn trọn một lượt rồi về trang thì số từ đến hạn giảm, có test ở mức app.
- [ ] Từ trang trống vào đúng bài học tiếp (KB-2, trừ bài đang dở và "Gửi lại").
- [ ] Cờ tắt thì không có lối vào trang ôn, có test.
- [ ] Đã thử trên bản staging release.
