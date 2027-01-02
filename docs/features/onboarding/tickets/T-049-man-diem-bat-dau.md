---
id: T-049
title: Màn điểm bắt đầu
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-1, KB-3, KB-6, KB-7, KB-13, KB-14]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-043]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-049: MÀN ĐIỂM BẮT ĐẦU

## Mô tả

Sau khi chọn mục tiêu, người học chọn "Mới bắt đầu" để vào bài 1, hoặc "Đã biết một ít" để làm bài kiểm tra đầu vào.

## Phạm vi

- `StartPointScreen` với hai thẻ lựa chọn và lời báo trước về bài kiểm tra.
- Màn mục tiêu có "Bước 1/2" và nút "Tiếp tục" khi bài kiểm tra đang bật; tắt thì giữ trường hợp một màn của T-043.
- Chuyển phần lưu sang màn này: đang lưu, chưa lưu được, thử lại, đã có tiến độ.
- Quay lại màn mục tiêu giữ nguyên mức; đi tiếp dùng mức mới nhất.
- Nút "Học bài 1" ghim ở đáy khi nội dung không vừa khung.

**Không bao gồm:**

- Bài kiểm tra (T-050, T-051); chạm "Kiểm tra đầu vào" chỉ gọi callback.
- Nối vào vỏ app và bật cờ ở staging (T-053).

## File chính

- `feature/onboarding/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-1, KB-3, KB-6, KB-7, KB-13, KB-14.
- `docs/features/onboarding/design/README.md`, mục 1, 2, 3, 6; `design/context/StartPointScreen_default_*.md`, `components.md`.

## Rủi ro sơ bộ

Cao: dời phần lưu dữ liệu cá nhân (mục tiêu gắn với mã khách) và các sự kiện phân tích ghi lúc lưu sang màn khác; báo dev trước khi duyệt plan. Trường hợp một màn phải vẫn chạy như cũ.

## Định nghĩa hoàn thành

- [ ] KB-3 đạt, trừ việc mở bài kiểm tra thật (T-053).
- [ ] KB-6, KB-7 đạt ở phần của màn này; chỉ xem hai màn đầu thì không có lời gọi máy chủ nào.
- [ ] KB-14: cờ tắt giữa chừng thì mọi nút vẫn chạy.
- [ ] Screenshot test cùng tên `StartPointScreen_default`, sáng và tối; thêm khung 360 x 640 và chữ 200%, có ảnh nút ghim.
- [ ] KB-13: "Bước 1/2" đọc là "Bước 1 trên 2", hình trang trí không được đọc; xoay ngang vẫn dùng được.
