---
id: T-073
title: Màn sổ lỗi sai và lối vào
feature: review
spec: features/review/spec.md
scenarios: [KB-1, KB-11, KB-13, KB-14, KB-17, KB-18]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-066, T-068, T-072]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-073: MÀN SỔ LỖI SAI VÀ LỐI VÀO

## Mô tả

Từ trang Ôn tập, người học mở sổ lỗi sai, thấy câu đã sai chia theo kỹ năng, của bài nào, và khi nào câu rời sổ.

## Phạm vi

- ViewModel và giao diện: danh sách, trống, khung chờ, lỗi; `SkillHeader`, `MistakeRow`.
- Dòng của câu từ bài thi vượt chặng, của sổ có hai khóa, của dạng bài chưa biết.
- Số câu làm được trên nút "Luyện lại", nhiều nhất 20; không câu nào làm được thì thay nút bằng lời (KB-14).
- Dòng "Sổ lỗi sai" ở trang Ôn tập, số 0 vẫn hiện; vào được cả khi kết quả ôn chờ gửi (KB-11); đích điều hướng của màn.

**Không bao gồm:**

- Màn luyện lại (T-075). Trước khi T-075 xong thì nút "Luyện lại" chỉ có trong test và ảnh, không hiện trong app.
- Nút chính theo KB-2 ở `MistakesScreen_empty` khi bài tiếp đang dở hay có kết quả chưa gửi được (T-067). T-067 đã xong thì nối vào phần dùng chung của nó.

## File chính

- `feature/review/`, `app/`

## Tài liệu cần đọc

- Spec `review`, KB-1 (lối vào), KB-2 (nút chính), KB-11, KB-13, KB-14, KB-17, KB-18.
- `docs/features/review/design/README.md`: mục 1, 2.1, 2.3, 3.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/review/design/`: `MistakesScreen_list_light`, `MistakesScreen_empty_light`.

## Rủi ro sơ bộ

Trung bình: ảnh lệch spec ở nhiều chỗ, làm theo mục 2.3 của README thiết kế (ví dụ nút ở lát 4 là "Luyện lại 5 câu").

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-13, ý về lối vào sổ của KB-1 và ý về số câu làm được của KB-14 đạt, trừ hai ý của KB-2 về bài đang dở và "Gửi lại" khi T-067 chưa xong.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640, chữ 200% và bản tối.
- [ ] TalkBack: mỗi dòng đọc đủ tên, dạng bài và bài gốc trong một lần (KB-18).
