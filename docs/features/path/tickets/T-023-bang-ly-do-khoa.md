---
id: T-023
title: Bảng lý do khóa và bài đang dở
feature: path
spec: features/path/spec.md
scenarios: [KB-1, KB-3, KB-4, KB-5]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-019, T-020]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-023: BẢNG LÝ DO KHÓA VÀ BÀI ĐANG DỞ

## Mô tả

Làm `path` lát 2: chạm bài khóa thì hiện bảng nói rõ lý do và lối đi tiếp; lộ trình cho thấy bài đang dở và kết quả chưa gửi.

## Phạm vi

- Bảng lý do khóa vì chưa xong bài trước (KB-4, trừ nút thi vượt) và vì điểm chưa đủ (KB-5).
- Phần còn lại của KB-1 và KB-3 thuộc lát 2: bài đang dở, số phút còn lại, kết quả chưa gửi, hai khóa trên một trang.
- Chạm bài đã xong để học lại.
- Chạm được cả bài đang mở mà không phải bài nổi bật (ví dụ bài trong chặng đã vượt), không chỉ bài đã xong (rà soát PR #29).
- Thanh đoạn của chặng nhiều bài (từ khoảng 35 bài, khung 360 dp, chữ 200%): "x/y bài" không bị đẩy ra ngoài mép, có test.

**Không bao gồm:**

- Thẻ từ đến hạn (T-024), khóa vì gói (T-025), thi vượt (T-026).

## File chính

- `feature/path/`

## Tài liệu cần đọc

- Spec `path`, KB-1, KB-3, KB-4, KB-5 và bảng lát ở mục 9.
- Plan T-018 và T-019, phần cho ticket sau.
- `docs/features/path/design/context/`: `PathScreen_locked-previous_light.md`, `PathScreen_locked-score_light.md`.

## Rủi ro sơ bộ

Trung bình: thêm bảng vào màn đã có. Cần `lesson` lát 2 xong trước, lát đó chưa có ticket.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 2 của các kịch bản trên đạt.
- [ ] Screenshot test cùng tên hai ảnh thiết kế đã dẫn, kèm khung 360 x 640.
