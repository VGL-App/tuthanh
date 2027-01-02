---
id: T-075
title: Màn luyện lại và màn luyện xong
feature: review
spec: features/review/spec.md
scenarios: [KB-9, KB-11, KB-14, KB-17, KB-18]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-037, T-065, T-073, T-074]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-075: MÀN LUYỆN LẠI VÀ MÀN LUYỆN XONG

## Mô tả

Người học bấm "Luyện lại 8 câu", làm lại đúng các câu đã sai, rồi thấy đúng bao nhiêu và mấy câu đã rời sổ. Xong ticket này là xong lát 4.

## Phạm vi

- Màn làm câu bằng khung câu hỏi của bài học; đang tải, không tải được lượt luyện.
- Hộp "Dừng luyện?" theo lời của KB-14.
- Màn luyện xong, dựng lại từ màn kết quả của T-065: lời khác, một nút "Về sổ lỗi sai"; chờ máy chủ, gửi lỗi.
- Nối nút "Luyện lại" của sổ; nút ẩn khi kết quả luyện đang chờ gửi, có dòng báo và "Gửi lại" (KB-11).

**Không bao gồm:**

- Phần xử lý (T-074); câu nói, câu viết (T-077).

## File chính

- `feature/review/`, `app/`

## Tài liệu cần đọc

- Spec `review`, KB-9, KB-11, KB-14, KB-17, KB-18.
- `docs/features/review/design/README.md`: mục 1 (trạng thái chưa có thiết kế), 2.1, 4. Hai màn này không có ảnh riêng.
- `docs/features/review/design/context/ReviewScreen_done_light.md`, `docs/features/lesson/design/context/LessonScreen_review-mistakes_light.md` để tham khảo bố cục.

## Rủi ro sơ bộ

Trung bình: không có ảnh thiết kế để so, dựng theo thành phần có sẵn.

## Định nghĩa hoàn thành

- [ ] Phần giao diện của KB-14 đạt, trừ ý về câu nói; ý ẩn nút "Luyện lại" của KB-11 đạt.
- [ ] Screenshot test màn làm câu và màn luyện xong, kèm khung 360 x 640, chữ 200% và bản tối.
- [ ] Xoay máy giữ đúng câu và phần đang chọn (KB-17); TalkBack đọc đủ từng dòng (KB-18).
