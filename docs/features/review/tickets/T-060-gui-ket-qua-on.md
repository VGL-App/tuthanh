---
id: T-060
title: Gửi kết quả ôn và trạng thái gửi
feature: review
spec: features/review/spec.md
scenarios: [KB-9, KB-11]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-058]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-060: GỬI KẾT QUẢ ÔN VÀ TRẠNG THÁI GỬI

## Mô tả

Kết quả ôn được gửi kể cả khi người học đã rời màn, và các màn khác biết nó đang gửi, chờ gửi hay đã ghi. Trang Ôn tập và lộ trình dựa vào đây để không hiện số từ đến hạn đã cũ.

## Phạm vi

- Giữ kết quả trong lúc app còn mở; gửi lại dùng cùng `sessionId`, `attemptId`, ghi lại `sentAt` mỗi lần.
- Trạng thái đang gửi, chờ gửi lại, và tín hiệu đã ghi, đặt ở `:core:api` để `:feature:path` và `:feature:review` cùng nghe.
- Cả lời gọi bị từ chối thì gửi lại từng kết quả; kết quả bị từ chối hẳn thì ghi log mã lỗi, không gửi lại và không làm kẹt người học (KB-11).
- Báo thẻ hỏng bằng `results` rỗng kèm `omitted`; báo lúc thoát mà lỗi thì bỏ.

**Không bao gồm:**

- Giữ trên máy khi đóng app và tự gửi lại (T-067); kết quả luyện câu sai (T-074); lời và nút trên màn (T-063, T-065).

## File chính

- `core/api/`

## Tài liệu cần đọc

- Spec `review`, KB-9, KB-11, ghi chú dưới mẫu C và D, bảng Lỗi.
- ADR-1001, mục 7 và 8.
- Plan T-015, phần tín hiệu kết quả đã ghi.

## Rủi ro sơ bộ

Cao: module core, dữ liệu học của người dùng; làm sai thì mất kết quả hay tính hai lần. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Ba tiêu chí của KB-11 về gửi lại được, gửi hai lần và bị từ chối hẳn đạt ở phần gửi, có test.
- [ ] Rời màn lúc đang gửi thì việc gửi vẫn chạy tới cùng; trạng thái và tín hiệu có test (KB-9).
- [ ] Log chỉ có mã từ, mã lỗi và số lượng.
