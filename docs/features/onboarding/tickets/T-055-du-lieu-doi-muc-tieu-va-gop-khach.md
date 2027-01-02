---
id: T-055
title: Dữ liệu đổi mục tiêu và gộp khách
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-4, KB-5]
owner: Nhật
status: backlog
risk: high
size: S
depends_on: [T-040]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-055: DỮ LIỆU ĐỔI MỤC TIÊU VÀ GỘP KHÁCH

## Mô tả

Làm phần dữ liệu của `onboarding` lát 4: đổi mục tiêu ngày, và biết tài khoản vừa đăng nhập đã xong phần mở đầu chưa. Người học chưa thấy gì; feature `profile` cũng dùng phần này.

## Phạm vi

- Lời gọi e, đổi mục tiêu ngày.
- Trường `onboardingCompleted` trong câu trả lời đăng nhập Google.
- Bản giả: tài khoản đã xong và chưa xong; gộp khách theo mục 6 của spec, chặng đã vượt ở bên nào cũng được giữ.

**Không bao gồm:**

- Màn đăng nhập, màn Cài đặt (feature `profile`).
- Lối đăng nhập và phần mở đầu sau đăng xuất (T-056).

## File chính

- `core/api/`, `core/api-fake/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-4, KB-5, mục 6 (phần e, "Khi gộp khách vào tài khoản Google") và câu hỏi 3 ở mục 9.
- ADR-1003, mục 4; plan T-040, phần cho ticket sau.

## Rủi ro sơ bộ

Cao: tài khoản và dữ liệu cá nhân; gộp sai thì mất mục tiêu hay tiến độ của người học. Báo dev trước khi duyệt plan. Lời gọi đăng nhập có thể chưa có ở `:core:api` lúc làm; khi đó plan chỉ thêm model và bản giả, `profile` nối sau.

## Định nghĩa hoàn thành

- [ ] Lời gọi e đổi mục tiêu, lộ trình giả trả mục tiêu mới; `invalid_goal` được phân biệt.
- [ ] Gộp vào tài khoản đã xong thì giữ mục tiêu của tài khoản; chưa xong thì nhận mục tiêu và chỗ bắt đầu của khách; cả hai có test.
- [ ] Chặng đã vượt ở hai bên đều còn sau khi gộp.
