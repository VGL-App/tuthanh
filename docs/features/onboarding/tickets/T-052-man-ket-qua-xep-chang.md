---
id: T-052
title: Màn kết quả xếp chặng
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-11, KB-12, KB-13]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-037, T-039, T-050]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-052: MÀN KẾT QUẢ XẾP CHẶNG

## Mô tả

Làm xong bài kiểm tra, người học thấy nên bắt đầu từ chặng nào, vì sao, và chọn học từ đó hay từ đầu. Chưa có kết quả thì gửi lại được.

## Phạm vi

- Màn kết quả với đủ các dòng của bảng ở KB-11, gồm xếp vào chặng 1, đạt hết phần đã kiểm, hết chặng miễn phí, chưa đủ câu và `reason` lạ.
- Câu nói trước hậu quả của "Bắt đầu từ chặng 1"; xếp vào chặng 1 thì chỉ có một nút.
- Nút đang xử lý và dòng báo khi chưa lưu được.
- "Đang xếp chặng" và "Chưa xếp được chặng" với "Gửi lại" hoặc "Làm lại bài kiểm tra", và "Học từ bài 1"; trường hợp chỉ làm lại được có lời riêng, không nói câu trả lời vẫn còn.
- Hộp "Bỏ bài kiểm tra này?" của KB-12, dùng `AppDialog`: nút ở lại là "Chờ tiếp" ở màn chờ, "Ở lại" ở màn chưa xếp được.

**Không bao gồm:**

- "Bài kiểm tra đã hết hạn" (T-054).
- Mở bài và trang Học thật (T-053).

## File chính

- `feature/onboarding/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-11, KB-12, KB-13.
- `docs/features/onboarding/design/README.md`, mục 1, 2, 3, 6; `design/context/PlacementScreen_result_*.md`, `components.md`.

## Rủi ro sơ bộ

Trung bình: nhiều tổ hợp lời; lời sai làm người học hiểu ngược kết quả. Câu về thi vượt chỉ hiện khi bài thi vượt đã có.

## Định nghĩa hoàn thành

- [ ] Mỗi dòng của bảng KB-11 có một test về lời; không có "trượt", "kém", "chưa đạt", "sai", không có màu báo lỗi, không mời mua gói.
- [ ] Màn nói rõ phần chưa kiểm: nói, viết chữ và từ chặng nào trở đi (ngoại lệ ở KB-11).
- [ ] KB-12 đạt ở phần giao diện, trừ các ý của T-054.
- [ ] Screenshot test cùng tên `PlacementScreen_result`, sáng và tối; thêm ảnh xếp vào chặng 1, chưa xếp được, khung 360 x 640 và chữ 200%.
- [ ] KB-13: TalkBack tự đọc dòng đầu, số đúng đọc bằng số chứ không đọc từng ô; xoay ngang vẫn dùng được.
