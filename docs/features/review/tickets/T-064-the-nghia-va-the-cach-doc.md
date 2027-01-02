---
id: T-064
title: Thẻ nghĩa, thẻ cách đọc, hộp dừng ôn
feature: review
spec: features/review/spec.md
scenarios: [KB-4, KB-5, KB-6, KB-7, KB-8, KB-9, KB-17, KB-18]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-037, T-039, T-061]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-064: THẺ NGHĨA, THẺ CÁCH ĐỌC, HỘP DỪNG ÔN

## Mô tả

Người học lật từng thẻ, tự nhớ nghĩa hay đọc lên rồi so với giọng mẫu, và bấm "Quên" hay "Nhớ".

## Phạm vi

- `ReviewDeck`, `ReviewCard`, `SkillTag`; mặt trước, mặt sau của hai loại thẻ, chữ có nhiều cách đọc, khối Hán Việt.
- Thanh đầu có nút thoát và tiến độ, "Hỏi lại 1/3"; màn tải lượt và không tải được lượt.
- Các trạng thái thiếu tiếng của KB-7; hộp "Dừng ôn?".
- Nút ghim đáy, thẻ cuộn bên trong, cỡ chữ Hán tự thu nhỏ hay xuống dòng (KB-17).
- Lời đọc của mặt trước, mặt sau và chuyển con trỏ đọc khi lật (KB-18).

**Không bao gồm:**

- Phần xử lý (T-061); màn kết quả (T-065); thẻ viết (T-076).

## File chính

- `feature/review/`

## Tài liệu cần đọc

- Spec `review`, KB-4 tới KB-9, KB-17, KB-18.
- `docs/features/review/design/README.md`: mục 1, 2.1, 3, 6.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/review/design/`: `ReviewScreen_card-front_light`, `ReviewScreen_card-front_dark`, `ReviewScreen_card-back_light`, `ReviewScreen_card-back_dark`, `ReviewScreen_card-reading_light`, `ReviewScreen_card-reading-back_light`.

## Rủi ro sơ bộ

Trung bình: "Quên", "Nhớ" nằm cùng chỗ với "Lật thẻ" nên phải chặn chạm đúp; trình đọc màn hình dễ làm lộ đáp án ở mặt trước.

## Định nghĩa hoàn thành

- [ ] Phần giao diện của các tiêu chí ở KB-4 tới KB-9 đạt.
- [ ] Screenshot test cùng tên từng ảnh thiết kế đã dẫn, kèm khung 360 x 640 và bản tối; chữ 200% cùng cỡ chữ Hán lớn nhất, từ bốn chữ và nghĩa dài không bị cắt hay tràn.
- [ ] Xoay máy giữ đúng thẻ, mặt, hộp đang hỏi và vị trí cuộn (KB-17), có test.
- [ ] TalkBack: mặt trước không đọc phần của mặt sau, thẻ cách đọc đọc đề bằng nghĩa, chữ Hán ở chỗ khác đọc bằng giọng tiếng Trung nếu máy có (KB-18).
