---
id: T-046
title: Máy chủ giả cho bài kiểm tra đầu vào
feature: onboarding
spec: features/onboarding/spec.md
scenarios: []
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

# T-046: MÁY CHỦ GIẢ CHO BÀI KIỂM TRA ĐẦU VÀO

## Mô tả

Máy chủ giả phát bộ câu, chấm và xếp chặng theo đúng luật của spec, để bài kiểm tra chạy được trên bản staging.

## Phạm vi

- Bộ câu mẫu hai chặng, mỗi chặng 6 câu, kèm file mẫu; chỉ gồm dạng có trong `supportedTypes`.
- Luật xếp chặng, đủ bốn `reason`; không bao giờ xếp vào chặng trả phí.
- Chặng trước chặng được xếp là "Đã vượt" trong lộ trình giả, kể cả chặng cuối khi hết chặng miễn phí. Chặng vượt bằng thi không bị bỏ.
- Nộp lại cùng mã ra cùng kết quả; `supersedes`; xác nhận lại chặng đã xếp bằng lời gọi b.
- Bài kiểm tra không cộng phút học, chuỗi ngày, lịch ôn hay sổ lỗi sai (KB-11).
- Giả được: từng mã lỗi riêng, `startApplied` là `false`, lỗi mạng, lỗi máy chủ, mất câu trả lời.

**Không bao gồm:**

- Nối vào màn (T-053).
- Câu hỏi về cách đọc: chỉ thêm khi app đã có hai dạng đó.

## File chính

- `core/api-fake/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-11, mục 6: phần b, c, d và "Bản giả phải làm được".
- Spec `path`, KB-1, KB-10, về chặng "Đã vượt".
- Plan T-004 và T-045, phần cho ticket sau.

## Rủi ro sơ bộ

Cao: là bản mẫu cho luật xếp chặng và chống trùng của máy chủ thật; báo dev trước khi duyệt plan. Chỉ có trong bản staging.

## Định nghĩa hoàn thành

- [ ] Mỗi `reason` có test, gồm mức biên 5/6 đạt, 4/6 chưa đạt và dưới `minCountedQuestions`.
- [ ] Ba chuỗi mất câu trả lời ở cuối mục 6 của spec, mỗi chuỗi một test.
- [ ] Nộp bài xong: số phút hôm nay vẫn 0, chuỗi ngày không tăng, không có câu nào vào ôn tập hay sổ lỗi sai, có test.
