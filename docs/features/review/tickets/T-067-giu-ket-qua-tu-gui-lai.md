---
id: T-067
title: Giữ kết quả ôn trên máy, tự gửi lại
feature: review
spec: features/review/spec.md
scenarios: [KB-2, KB-9, KB-10, KB-11, KB-13, KB-15]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-023, T-027, T-066]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-067: GIỮ KẾT QUẢ ÔN TRÊN MÁY, TỰ GỬI LẠI

## Mô tả

Làm `review` lát 2. Mất mạng hay đóng app giữa lượt thì phần đã ôn không mất: app tự gửi khi có mạng hay ở lần mở sau.

## Phạm vi

- Dùng hàng chờ của T-027 cho kết quả ôn, gắn mã người học đã tạo ra nó.
- App bị đóng giữa lượt: lần mở sau gửi các thẻ đã trả lời, không mở lại lượt dở (KB-9).
- Lời "Kết quả đã giữ trên máy." ở trang và màn kết quả (KB-11).
- Mốc "hôm nay đã học", ghi khi ôn đủ một lượt.
- Nút chính theo KB-2 của bài tiếp, ở cả bốn màn: trang trống, `MistakesScreen_empty`, `SavedWordsScreen_empty` và màn kết quả ôn. Bài tiếp có kết quả chưa gửi được thì nút là "Gửi lại"; bài đang dở thì app hỏi học tiếp hay làm lại. Làm ở một chỗ dùng chung; T-070 hay T-073 chưa xong thì ticket đó nối màn của mình vào chỗ này.
- Nếu T-074 đã xong thì kết quả luyện câu sai cũng vào hàng chờ và ghi mốc này.

**Không bao gồm:**

- Nhắc học dựa trên mốc (T-036); hàng chờ của bài học (T-027).

## File chính

- `core/api/`, `core/data/`, `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-2, KB-9, KB-11, ý về nút chính của KB-10, KB-13, KB-15, và mục 6, bảng dữ liệu lưu trên máy.
- Spec `path`, KB-3; spec `lesson`, KB-5.
- ADR-1001, mục 1, 7 và 8; ADR-1005.
- Plan của T-027.

## Rủi ro sơ bộ

Cao: lưu dữ liệu học trên máy, gắn với người học; sai thì gửi nhầm cho tài khoản khác hay mất kết quả. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Các tiêu chí của KB-9, KB-11 để lại cho lát 2 đạt, có test đóng app giữa lượt và lúc chưa gửi được.
- [ ] Hai ý của KB-2 về bài đang dở và "Gửi lại" đạt ở từng màn đã có trong bốn màn trên, có test cho mỗi màn.
- [ ] Đổi người học thì kết quả chờ gửi không bị gửi dưới mã của người mới, có test.
- [ ] Ôn đủ một lượt ghi mốc "hôm nay đã học"; dừng giữa lượt thì không, có test.
