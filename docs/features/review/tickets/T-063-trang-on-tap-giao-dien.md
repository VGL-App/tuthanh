---
id: T-063
title: Trang Ôn tập, giao diện
feature: review
spec: features/review/spec.md
scenarios: [KB-1, KB-2, KB-3, KB-9, KB-11, KB-17, KB-18]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-039, T-062]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-063: TRANG ÔN TẬP, GIAO DIỆN

## Mô tả

Người học thấy hôm nay có bao nhiêu từ đến hạn, lượt này hỏi gì và mất bao lâu. Không có từ đến hạn thì thấy lần ôn tới và bảy ngày tới.

## Phạm vi

- Bốn màn khung chờ, có từ đến hạn, trống, lỗi; `DuePanel`, `WordCells`, `SkillRow`, `DueWeek`.
- Các trạng thái chưa có ảnh: nhiều hơn một lượt, chưa cập nhật được, đang gửi, chưa gửi được, chưa có từ để ôn, lần ôn tới xa hơn bảy ngày.
- Chỗ cho lối vào sổ lỗi sai và từ đã lưu, chưa có màn thì không hiện.

**Không bao gồm:**

- Đăng ký vào `:app` (T-066); `SettingRow` của lối vào (T-068); lời "Kết quả đã giữ trên máy." (T-067).

## File chính

- `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-1, KB-2, KB-3, KB-9, KB-11, KB-17, KB-18.
- `docs/features/review/design/README.md`: mục 1 (trạng thái chưa có thiết kế), 2.1, 2.3, 3, 6.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/review/design/`: `ReviewScreen_loading_light`, `ReviewScreen_due_light`, `ReviewScreen_due_dark`, `ReviewScreen_empty_light`, `ReviewScreen_error_light`.

## Rủi ro sơ bộ

Trung bình: nhiều trạng thái và lời khác nhau. Ảnh `due` và `empty` có dòng "Cách viết" và hai lối vào mà lát 1 chưa có: làm theo mục 2.3 của README thiết kế.

## Định nghĩa hoàn thành

- [ ] Phần giao diện của KB-1 (trừ các ý về lộ trình và lối vào), KB-2 (trừ "Gửi lại"), KB-3, và phần trang Ôn tập của KB-9, KB-11 đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640, chữ 200% và bản tối.
- [ ] Biểu đồ với số 1 và 200 không cắt, không đè số (KB-17).
- [ ] TalkBack: mỗi dòng và mỗi cột biểu đồ đọc trọn trong một lần (KB-18).
