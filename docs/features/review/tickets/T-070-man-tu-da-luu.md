---
id: T-070
title: Màn từ đã lưu
feature: review
spec: features/review/spec.md
scenarios: [KB-15, KB-17, KB-18]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-039, T-062, T-068, T-069]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-070: MÀN TỪ ĐÃ LƯU

## Mô tả

Người học xem các từ đã lưu, biết khi nào ôn từng từ, bỏ lưu và lưu lại ngay tại chỗ.

## Phạm vi

- ViewModel và giao diện: danh sách, trống, khung chờ, lỗi.
- Bỏ lưu, lưu lại, bấm nhiều lần liền, lỗi thì trả dấu về như cũ.
- `SavedWordRow`, `HowToSave`; ngày ghi theo phần dùng chung của T-062.

**Không bao gồm:**

- Nút "Ôn từ đã lưu" chạy được và lối vào từ trang Ôn tập (T-071). Trước đó màn chưa mở được từ app.
- Nút chính theo KB-2 ở `SavedWordsScreen_empty` khi bài tiếp đang dở hay có kết quả chưa gửi được (T-067). T-067 đã xong thì nối vào phần dùng chung của nó.

## File chính

- `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-2 (cách ghi ngày, nút chính), KB-15, KB-17, KB-18.
- `docs/features/review/design/README.md`: mục 1, 2.1, 2.3, 3.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/review/design/`: `SavedWordsScreen_list_light`, `SavedWordsScreen_empty_light`.

## Rủi ro sơ bộ

Trung bình: dấu lưu đổi trước khi máy chủ trả lời, nên bấm nhanh hay lỗi mạng dễ làm lệch giữa màn và máy chủ.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-15 đạt, trừ hai ý của KB-2 về bài đang dở và "Gửi lại" khi T-067 chưa xong.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640, chữ 200% và bản tối.
- [ ] TalkBack: mỗi dòng đọc đủ trong một lần, dấu lưu nói rõ đang lưu hay đã bỏ lưu (KB-18).
