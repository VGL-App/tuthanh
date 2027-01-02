---
id: T-074
title: Luyện lại câu sai, phần xử lý
feature: review
spec: features/review/spec.md
scenarios: [KB-9, KB-11, KB-14]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-038, T-060, T-061, T-072]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-074: LUYỆN LẠI CÂU SAI, PHẦN XỬ LÝ

## Mô tả

Làm phần xử lý của một lượt luyện lại: làm đúng các câu đã sai, mỗi câu trả lời một lần, rồi gửi kết quả. Giao diện ở T-075.

## Phạm vi

- Cách chạy "trả lời một lần là biết đúng sai" ở `:core:exercise`; cách chạy của bài học giữ nguyên.
- Tải lượt với `supportedTypes`; câu hỏng bị bỏ, lượt toàn câu hỏng xử lý như KB-4.
- Gửi kết quả qua phần gửi của T-060, hàng riêng với kết quả ôn từ: cái này chờ gửi không chặn cái kia (KB-11).
- Thoát giữa chừng, gửi lỗi theo KB-9, KB-11; kết quả có số đúng, số sai, số câu đã rời sổ.
- Sự kiện `mistakes_practiced`.
- Nếu T-067 đã xong thì dùng luôn hàng chờ trên máy và mốc "hôm nay đã học"; chưa xong thì T-067 làm phần đó.

**Không bao gồm:**

- Giao diện (T-075); câu nói, câu viết (T-077).

## File chính

- `core/exercise/`, `core/api/`, `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-4, KB-9, KB-11, KB-14, và mục 6: `mistakes/session`, `mistakes/results`, sự kiện phân tích.
- Plan T-011, phần chạy lượt học của `:core:exercise`.

## Rủi ro sơ bộ

Cao: sửa `:core:exercise` mà bài học đang dùng; thêm một sự kiện phân tích. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Phần xử lý của các tiêu chí ở KB-14 đạt, trừ ý về câu nói.
- [ ] Kết quả luyện chờ gửi thì vẫn ôn từ được, có test (KB-11).
- [ ] Test sẵn có của lượt học trong `:core:exercise` vẫn qua.
- [ ] `mistakes_practiced` ghi đúng lúc, đúng tham số, có test.
