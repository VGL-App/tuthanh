---
id: T-045
title: Model và lời gọi của bài kiểm tra đầu vào
feature: onboarding
spec: features/onboarding/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-040]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-045: MODEL VÀ LỜI GỌI CỦA BÀI KIỂM TRA ĐẦU VÀO

## Mô tả

Làm lớp dữ liệu để lấy bộ câu kiểm tra và nộp bài. Người học chưa thấy gì.

## Phạm vi

- Lời gọi c: gửi `supportedTypes`, lấy lại bộ câu theo `placementId`; đọc `units`, `words`, `exercises`.
- Lời gọi d: gửi `results`, `omitted`, `supersedes`; đọc chỗ bắt đầu, lý do và số câu theo chặng.
- Kiểm bộ câu theo mục 6: có câu không đọc được, câu không thuộc đúng một chặng, quá 12 câu hay thiếu dữ liệu thì cả bộ không dùng được.
- Lỗi riêng: `placement_unavailable`, `placement_expired`, `incomplete_placement`, `invalid_goal`.
- `reason` lạ không làm hỏng câu trả lời.

**Không bao gồm:**

- Máy chủ giả (T-046).
- Chấm và dừng sớm (T-047).

## File chính

- `core/api/`: model, JSON, repository.

## Tài liệu cần đọc

- Spec `onboarding`, mục 6, phần c, d và bảng lỗi riêng.
- `docs/research/lesson-contract.md`, mục 2, 3, 5 và 8.4.
- Plan T-003 và T-040, phần cho ticket sau.

## Rủi ro sơ bộ

Cao: định hình hợp đồng dữ liệu với máy chủ; báo dev trước khi duyệt plan. Câu trả lời và mã bộ câu không được vào log.

## Định nghĩa hoàn thành

- [ ] Đọc và ghi đúng hai mẫu JSON của spec, trường lạ bị bỏ qua.
- [ ] Mỗi kiểu bộ câu hỏng và mỗi mã lỗi riêng có một test.
- [ ] Bài nộp chứa đủ câu của nhóm đã làm, không có câu của nhóm chưa tới.
