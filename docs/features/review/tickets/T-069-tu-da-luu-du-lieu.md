---
id: T-069
title: Từ đã lưu, phần dữ liệu
feature: review
spec: features/review/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-059]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-069: TỪ ĐÃ LƯU, PHẦN DỮ LIỆU

## Mô tả

Làm lời gọi lấy, lưu, bỏ lưu từ và lượt ôn từ đã lưu, kèm bản giả. Nút "Lưu từ" trong bài (T-030) và màn từ đã lưu (T-070) cùng dùng.

## Phạm vi

- `GET saved-words`, `PUT saved-words/{wordId}` (mẫu E), lỗi `unknown_word`.
- Lời gọi `PUT` của cùng một từ gửi lần lượt, để lần bấm cuối thắng (KB-15).
- `savedWordIds` ở lời gọi lấy bài học.
- `source` là `saved` ở `review/session`.
- Bản giả: danh sách có sẵn vài từ, mới lưu trước; bỏ lưu thì lịch ngừng, lưu lại thì dùng tiếp; từ chưa học trong bài nào; từ đã tới hạn. Lượt từ đã lưu xếp từ đến hạn trước, từ vừa báo hỏng sau cùng; ôn sớm theo luật của KB-16.

**Không bao gồm:**

- Màn (T-070), lối vào và lượt ôn (T-071), bảng nghĩa trong bài (T-030).

## File chính

- `core/api/`, `core/api-fake/`

## Tài liệu cần đọc

- Spec `review`, KB-15, KB-16, và mục 6: bảng lời gọi, mẫu E, bảng Lỗi, gợi ý cách tính lịch.
- Spec `lesson`, KB-6.

## Rủi ro sơ bộ

Cao: thêm hợp đồng dữ liệu ở `:core:api`, sửa lời gọi lấy bài học. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Đọc đúng mẫu E và `savedWordIds`, thiếu `savedWordIds` thì bài vẫn mở được, có test.
- [ ] Bấm lưu, bỏ lưu nhiều lần liền thì máy chủ giả giữ đúng lần cuối, có test.
- [ ] Bản giả theo đúng thứ tự từ và luật đổi lịch của KB-16, có test.
