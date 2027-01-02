---
id: T-056
title: Đăng nhập ở màn đầu và mở đầu lại
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-2, KB-4, KB-5, KB-13]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-044, T-055]
sprint:
plan:
auto_run: false
created: 2027-01-02
---

# T-056: ĐĂNG NHẬP Ở MÀN ĐẦU VÀ MỞ ĐẦU LẠI

## Mô tả

Làm `onboarding` lát 4: người đã có tài khoản đăng nhập ngay ở màn đầu và về đúng chỗ đang học. Người đăng xuất hay xóa tài khoản thấy lại phần mở đầu như người mới.

## Phạm vi

- Lối "Đã có tài khoản? Đăng nhập" ở màn mục tiêu, và xử lý khi đăng nhập xong, hủy hay lỗi.
- Các dòng còn lại của bảng KB-4: đăng nhập từ màn mục tiêu và từ mục Tôi, đăng xuất, xóa tài khoản, khách xóa dữ liệu, khách mất hẳn phiên. Xóa mốc trên máy ở các trường hợp hiện lại phần mở đầu.
- Dòng "Đổi lúc nào cũng được trong Cài đặt" khi Cài đặt đã có chỗ sửa mục tiêu.
- Người đã đăng nhập không thấy câu về mã khách và lối đăng nhập.
- Giá trị `signed_in` của `onboarding_completed`.

**Không bao gồm:**

- Màn đăng nhập, màn Cài đặt, xóa tài khoản: feature `profile`.
- Mời đăng nhập sau bài học (T-036).

## File chính

- `feature/onboarding/`, `app/`, chỗ giữ mốc của T-041.

## Tài liệu cần đọc

- Spec `onboarding`, KB-2, KB-4, KB-5, KB-13, bảng để lại và Phụ thuộc ở mục 9.
- `docs/features/onboarding/design/README.md`, mục 2.1 và 2.3; `design/context/GoalScreen_default_*.md`.
- ADR-1003, mục 4, 5, 6; spec `profile` khi đã có.

## Rủi ro sơ bộ

Cao: đăng nhập, dữ liệu cá nhân và tiến độ của tài khoản; báo dev trước khi duyệt plan.

Cần phần đăng nhập và Cài đặt của feature `profile` có trước, feature đó chưa có spec hay ticket. Vì vậy tạm ghi `auto_run: false` để ticket không vào hàng chờ plan quá sớm. Khi `profile` có ticket thì thêm chúng vào `depends_on` và bỏ giá trị này. Cờ mở đầu chưa được mở cho người dùng thật khi ticket này chưa xong (spec, Điều kiện phát hành).

## Định nghĩa hoàn thành

- [ ] Mỗi dòng của bảng KB-4 thuộc ticket này có test riêng; phần mở đầu không chen vào sau khi đăng nhập từ mục Tôi.
- [ ] KB-5 đạt: mức đang chọn dở không ghi đè mục tiêu của tài khoản đã xong phần mở đầu; chưa có feature đăng nhập thì lối này không hiện.
- [ ] KB-2: hai tiêu chí về dòng Cài đặt và câu mã khách đạt.
- [ ] Screenshot test của màn mục tiêu có lối đăng nhập, sáng và tối, kèm khung 360 x 640 và chữ 200%; TalkBack đọc được lối này.
