---
id: T-065
title: Màn kết quả lượt ôn
feature: review
spec: features/review/spec.md
scenarios: [KB-8, KB-10, KB-11, KB-17, KB-18]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-039, T-061]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-065: MÀN KẾT QUẢ LƯỢT ÔN

## Mô tả

Ôn xong, người học thấy nhớ ngay bao nhiêu, quên từ nào, khi nào ôn tiếp và hôm nay đã được tính vào chuỗi ngày chưa.

## Phạm vi

- Số nhớ, số quên, danh sách từ quên kèm kết quả hỏi lại, lần ôn tới, chuỗi ngày.
- Các trạng thái: chờ máy chủ, còn từ đến hạn hôm nay kèm "Ôn tiếp", không tính cho hôm nay, không quên từ nào, chưa gửi được kèm "Gửi lại".
- Nút chính theo KB-2, nút phụ "Về trang ôn tập"; lời của nút phụ là tham số để T-071 đổi.
- Bố cục dùng lại được cho màn luyện xong (T-075).

**Không bao gồm:**

- Phần xử lý (T-061); lời "Kết quả đã giữ trên máy." (T-067); kỹ năng cách viết (T-076).
- Nút chính theo KB-2 khi bài tiếp đang dở hay có kết quả bài chưa gửi được (T-067). "Gửi lại" của chính lượt ôn vẫn thuộc ticket này.

## File chính

- `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-2 (nút chính), KB-8, KB-10, KB-11, KB-17, KB-18.
- `docs/features/review/design/README.md`: mục 1, 2.1, 2.3, 3.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/review/design/`: `ReviewScreen_done_light`, `ReviewScreen_done_dark`.

## Rủi ro sơ bộ

Trung bình: nói sớm "đã tính cho hôm nay" hay "đã giữ trên máy" là nói sai với người học. Ảnh có từ quên ở cách viết: dữ liệu test thay bằng nghĩa hay cách đọc (README thiết kế, mục 2.3).

## Định nghĩa hoàn thành

- [ ] Phần giao diện của KB-10 và phần màn kết quả của KB-8, KB-11 đạt, trừ lời đã giữ trên máy và hai ý của KB-2 về bài đang dở, "Gửi lại" của bài tiếp (T-067).
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640 ở trạng thái nhiều từ quên nhất, chữ 200% và bản tối.
- [ ] TalkBack: mỗi dòng đọc đủ trong một lần; nhớ và quên không chỉ phân biệt bằng màu (KB-18).
