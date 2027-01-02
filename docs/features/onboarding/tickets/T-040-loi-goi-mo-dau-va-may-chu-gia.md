---
id: T-040
title: Lời gọi mở đầu và máy chủ giả cho người mới
feature: onboarding
spec: features/onboarding/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-038]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-040: LỜI GỌI MỞ ĐẦU VÀ MÁY CHỦ GIẢ CHO NGƯỜI MỚI

## Mô tả

Làm lớp dữ liệu cho phần mở đầu: hỏi đã xong chưa và lưu chỗ bắt đầu, chạy được với máy chủ giả. Người học chưa thấy gì.

## Phạm vi

- Lời gọi a và b ở `:core:api`: model, đọc và ghi JSON, lỗi riêng `invalid_goal`, `placement_expired`. Lời gọi b có đủ `requestId`, `placementId`, `supersedes`.
- Cho biết máy đã có phiên hay chưa mà không tạo khách.
- Lời gọi đầu cần phiên tự tạo khách; mất mạng lúc đang tạo rồi thử lại vẫn ra một khách (tiêu chí của KB-6).
- Bản giả: người mới chưa có tiến độ, khác lộ trình mẫu đang có; nhớ mục tiêu và chỗ bắt đầu qua các lần mở app; `startApplied` là `false`; người chỉ mới vượt chặng bằng thi; lỗi mạng, lỗi máy chủ, mất câu trả lời sau khi đã lưu.
- Lộ trình giả trả mục tiêu và chỗ bắt đầu đã lưu.

**Không bao gồm:**

- Lời gọi c, d (T-045, T-046) và e, `onboardingCompleted`, gộp khách (T-055).
- Mốc trên máy và quyết định có hiện phần mở đầu (T-041).

## File chính

- `core/api/`, `core/api-fake/`; chỗ nối ở `app/src/staging` nếu cần.

## Tài liệu cần đọc

- Spec `onboarding`, mục 6: bảng năm lời gọi, phần a, b và "Bản giả phải làm được"; KB-6.
- ADR-1001, mục 7; ADR-1003, mục 1.
- Plan T-003 và T-004, phần cho ticket sau.

## Rủi ro sơ bộ

Cao: định hình hợp đồng dữ liệu, tài khoản khách và tiến độ người học; báo dev trước khi duyệt plan. Không ghi mã khách vào log. Tránh xếp cùng đợt với T-057, vì cả hai sửa `core/api/` và `core/api-fake/`.

## Định nghĩa hoàn thành

- [ ] Đọc được JSON mẫu của spec; trường lạ bị bỏ qua, mã lỗi riêng được phân biệt.
- [ ] Gửi lại cùng `requestId` trả đúng câu trả lời cũ; lời gọi đã bị `supersedes` nêu tên mà tới sau thì không được áp.
- [ ] Tiêu chí "vẫn ra một khách" của KB-6 có test; xem trạng thái phiên không tạo khách.
- [ ] Từng trường hợp của bản giả nêu trên có test.
