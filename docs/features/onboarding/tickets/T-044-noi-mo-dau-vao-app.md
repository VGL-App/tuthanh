---
id: T-044
title: Nối phần mở đầu vào app
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-1, KB-4, KB-6, KB-7, KB-14]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-020, T-042, T-043]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-044: NỐI PHẦN MỞ ĐẦU VÀO APP

## Mô tả

Người mới mở app trên bản staging thấy màn mục tiêu ngay sau loading, chạm "Học bài 1" là vào câu đầu của bài 1. Xong ticket này là xong lát 1.

## Phạm vi

- Chọn màn sau loading theo quyết định của T-041: màn mục tiêu hay trang Học.
- Lưu xong thì vào thẳng bài 1; thoát bài về trang Học, quay lại ở trang Học thì đóng app.
- Ghi mốc khi lưu được, kể cả khi bài 1 sau đó không tải được.
- Người học đã có tiến độ: vào trang Học kèm câu "Bạn đã học từ trước...".
- Trang Học đã hiện thì phần mở đầu không tự chen vào.
- `ScreenName` của màn mới; sửa `AppLaunchTest` theo màn đầu mới.

**Không bao gồm:**

- Màn điểm bắt đầu và bài kiểm tra (T-053).
- Đăng nhập, đăng xuất, xóa tài khoản (T-056).

## File chính

- `app/`: `AppNavHost`, `ScreenName`, `app/src/androidTest/.../AppLaunchTest`.
- `feature/path/`: chỉ để hiện câu báo, nếu plan không đặt được ở vỏ app.

## Tài liệu cần đọc

- Spec `onboarding`, KB-1, KB-4, KB-6, KB-7, KB-14, mục 9 (lát 1, bảng để lại).
- Phần "Cho ticket sau" của plan T-020, T-041, T-042, T-043.
- `CLAUDE.md`, mục Viết một feature mới, ý 6 và ý test trên emulator.

## Rủi ro sơ bộ

Trung bình: đổi màn đầu tiên của app và ngăn xếp quay lại. Trước khi mở cờ ở production còn phải chốt màn đích khi chưa tải được cấu hình (spec, Điều kiện phát hành).

## Định nghĩa hoàn thành

- [ ] KB-1 đạt ở trường hợp một màn: không màn chen giữa, không đăng nhập, không xin quyền, không mời mua; trang Học ghi đúng mục tiêu vừa chọn và bài nổi bật là bài 1.
- [ ] Cài mới với cờ chỉ bật từ xa vẫn thấy màn mục tiêu ở lần mở đầu tiên, có test với cấu hình giả.
- [ ] KB-4: ba dòng của bảng thuộc lát 1 chạy đúng qua vỏ app; popup mất mạng chỉ hiện ở trang Học.
- [ ] KB-6: bài 1 không tải được thì thấy màn lỗi của bài, mở lại app không gặp lại phần mở đầu.
- [ ] KB-7: hệ thống đóng app rồi mở lại thì về đúng màn; tắt hẳn rồi mở lại thì về màn mục tiêu.
- [ ] KB-14: cờ tắt thì app như hiện nay.
- [ ] Có trong bản staging, đã thử trên bản release.
