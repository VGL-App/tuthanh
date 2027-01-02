---
id: T-047
title: Cách chạy bài kiểm tra đầu vào
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-9]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-045]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-047: CÁCH CHẠY BÀI KIỂM TRA ĐẦU VÀO

## Mô tả

Thêm vào `:core:exercise` một cách chạy khác bài học: trả lời rồi đi tiếp, không báo đúng sai, không làm lại, dừng khi đã đủ biết. Chỉ là phần xử lý, chưa có giao diện.

## Phạm vi

- Đi qua câu theo nhóm; chấm trên máy bằng luật chấm có sẵn của từng dạng câu.
- "Tôi chưa học" tính như trả lời chưa đúng, ghi riêng, bỏ đáp án đang chọn.
- Câu bỏ qua vì không phát được tiếng ra khỏi cả tử và mẫu.
- Dừng ở cuối nhóm đầu tiên chưa đạt hoặc không đủ câu được tính, theo số trong bộ câu; không dừng giữa nhóm.
- Tạo phần `results` và `omitted` của bài nộp; trạng thái lưu lại và dựng lại được.

**Không bao gồm:**

- Khung câu hỏi trên màn (T-048).
- Tải, nộp, sự kiện (T-050).

## File chính

- `core/exercise/`, phần `run/`.

## Tài liệu cần đọc

- Spec `onboarding`, KB-9 và mục 6, phần d (luật xếp chặng).
- Plan T-011 và T-045, phần cho ticket sau.

## Rủi ro sơ bộ

Cao: sửa module core mà bài học đang dùng. Cách chạy của bài học phải giữ nguyên.

## Định nghĩa hoàn thành

- [ ] Các tiêu chí của KB-9 về "Tôi chưa học", dừng theo nhóm và bỏ câu thiếu tiếng đạt, có test ở mức biên 80%.
- [ ] Bộ câu có dạng ngoài danh sách cho phép (câu nói, câu viết, thẻ giới thiệu từ) không chạy được, có test.
- [ ] Bài nộp chứa đủ câu của nhóm đã làm, không có câu của nhóm chưa tới, có test.
- [ ] Test cũ của `:core:exercise` vẫn qua.
