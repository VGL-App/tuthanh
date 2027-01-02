---
id: T-043
title: Màn mục tiêu mỗi ngày
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-1, KB-2, KB-6, KB-7, KB-13, KB-14]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-039, T-040]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-043: MÀN MỤC TIÊU MỖI NGÀY

## Mô tả

Người mới chọn học 5, 10, 15 hay 20 phút mỗi ngày rồi bấm "Học bài 1". Ticket làm trường hợp một màn, khi bài kiểm tra đầu vào đang tắt.

## Phạm vi

- `GoalScreen` và phần xử lý: chọn mức, lưu, lỗi, thử lại, người học đã có tiến độ.
- Chỉ gọi máy chủ khi chạm "Học bài 1"; đang lưu thì chạm thêm không gửi hai lần.
- Dòng mã khách và lối mở chính sách riêng tư; địa chỉ khai một chỗ trong app, chưa có thì ẩn lối mở.
- Giữ lựa chọn khi xoay máy hay hệ thống đóng app; mở lại từ đầu thì về mức 10 phút.
- Sự kiện `goal_selected`, `onboarding_completed` (giá trị `beginner`).

**Không bao gồm:**

- Mở màn từ vỏ app, vào bài, câu báo ở trang Học (T-044).
- "Bước 1/2", nút "Tiếp tục" và màn điểm bắt đầu (T-049).
- Lối đăng nhập, dòng "Đổi lúc nào cũng được trong Cài đặt", bỏ câu mã khách khi đã đăng nhập (T-056).

## File chính

- `feature/onboarding/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-1 (trường hợp đặc biệt), KB-2, KB-6, KB-7, KB-13, KB-14, mục 6 (sự kiện) và bảng để lại ở mục 9.
- `docs/features/onboarding/design/README.md`, mục 1, 2, 3, 6; `design/context/GoalScreen_default_*.md`, `GoalScreen_selected_*.md`, `components.md`.

## Rủi ro sơ bộ

Cao: dữ liệu cá nhân (mục tiêu gắn với mã khách), dòng báo về dữ liệu và hai sự kiện phân tích mới; báo dev trước khi duyệt plan. Dòng báo phải được người rành luật xem trước khi phát hành, không chặn viết code.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-1 (trường hợp một màn), KB-2, KB-6, KB-7 đạt ở phần của màn này, trừ các ý để lại cho T-049 và T-056.
- [ ] KB-14: cờ tắt giữa chừng thì mọi nút vẫn chạy.
- [ ] Hai sự kiện ghi đúng một lần, không kèm mã người học.
- [ ] Screenshot test cùng tên `GoalScreen_default`, `GoalScreen_selected`, sáng và tối; thêm khung 360 x 640 và chữ 200%.
- [ ] TalkBack đọc mỗi mức thành một câu, bốn mức là một nhóm chọn một, hình trang trí không được đọc (KB-13); xoay ngang vẫn cuộn hết và bấm được nút chính.
