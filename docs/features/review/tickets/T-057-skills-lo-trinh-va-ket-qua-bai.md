---
id: T-057
title: Thêm skills vào lời gọi lộ trình và kết quả bài
feature: review
spec: features/review/spec.md
scenarios: [KB-1]
owner: Nhật
status: backlog
risk: high
size: S
depends_on: [T-015, T-018]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-057: THÊM SKILLS VÀO LỜI GỌI LỘ TRÌNH VÀ KẾT QUẢ BÀI

## Mô tả

App khai các kỹ năng nó hỏi được khi lấy lộ trình và gửi kết quả bài, để số từ đến hạn ở lộ trình bằng số ở trang Ôn tập. Chưa có gì mới trên màn; đây là ticket b của lát 1, phải xong trước T-024.

## Phạm vi

- Thêm `skills` vào lời gọi lấy lộ trình và gửi kết quả bài. Lát 1 luôn gửi `["meaning", "pinyin"]` cho mọi người, không đổi theo trình đọc màn hình (KB-18).
- Danh sách kỹ năng khai ở một chỗ trong `:core:api`, các lời gọi ôn tập sau dùng lại.
- Bản giả tính `dueWordCount` theo `skills`, từ một số đếm chung mà lộ trình, kết quả bài và phần ôn cùng đọc.

**Không bao gồm:**

- Ba lời gọi ôn tập (T-058), kỹ năng `writing` (T-076), thẻ từ đến hạn trên lộ trình (T-024).

## File chính

- `core/api/`, `core/api-fake/`

## Tài liệu cần đọc

- Spec `review`, KB-1 và mục 6, đoạn nói về `skills`.
- `docs/research/lesson-contract.md`, phần lời gọi lấy lộ trình và gửi kết quả bài.

## Rủi ro sơ bộ

Cao: đổi hợp đồng dữ liệu và `PathRepository`, phần gửi kết quả bài ở `:core:api`. Không chạy cùng đợt với T-016, T-017, vì hai ticket đó dựa vào cùng phần code. Tránh xếp cùng đợt với T-040, vì cả hai sửa `core/api/` và `core/api-fake/`. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Hai lời gọi đều gửi `skills`, có test trên JSON gửi đi.
- [ ] Với bản giả, số từ đến hạn của lộ trình và của kết quả bài bằng nhau và đổi theo `skills`, có test.
- [ ] Test sẵn có của lộ trình và bài học vẫn qua.
