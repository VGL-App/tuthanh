---
id: T-048
title: Khung câu hỏi của bài kiểm tra đầu vào
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-9, KB-13]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-022, T-037, T-047]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-048: KHUNG CÂU HỎI CỦA BÀI KIỂM TRA ĐẦU VÀO

## Mô tả

Câu hỏi của bài kiểm tra trông như câu hỏi của bài học, nhưng có nút "Tôi chưa học" và không bao giờ cho biết đúng hay sai. Làm trong `:core:exercise`, màn hoàn chỉnh ở T-051.

## Phạm vi

- Khung cho câu chọn nghĩa và đúng sai: thanh tiến độ, số câu, "Tôi chưa học", "Tiếp tục".
- Đổi được đáp án tới lúc bấm "Tiếp tục"; không có lối quay về câu trước; chạm đúp chỉ qua một câu.
- Nút "Pinyin" ở câu hỏi về nghĩa, ẩn lại ở mỗi câu, không đổi lựa chọn pinyin của bài học. Câu hỏi về cách đọc không có nút này và không có loa.
- Câu nghe tự phát một lần; không phát được thì thử lại, rồi "Bỏ qua câu này".
- Chạm vào từ không mở bảng nghĩa; không có đồng hồ đếm giờ.

**Không bao gồm:**

- Màn tải, màn lỗi, hộp hỏi lại và ảnh `PlacementScreen_question` (T-051).
- Dạng chọn hình (`choose_image`), chọn pinyin và phân biệt thanh: có sau lát 3 của `lesson` (T-028).

## File chính

- `core/exercise/`, phần `question/`.

## Tài liệu cần đọc

- Spec `onboarding`, KB-9, KB-13; spec `lesson`, KB-2, KB-43.
- `docs/features/onboarding/design/README.md`, mục 1, 2, 6; `design/context/PlacementScreen_question_*.md`.
- Phần "Cho ticket sau" của plan T-012, T-014, T-021, T-022, T-037, T-047.

## Rủi ro sơ bộ

Cao: sửa khung câu hỏi dùng chung với bài học. Ảnh chuẩn của bài học phải giữ nguyên.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-9 về nút, pinyin, tiếng và chạm đúp đạt.
- [ ] KB-13: hai nút xếp chồng khi không đủ chỗ ở chữ 200%; TalkBack đọc số câu rồi đề bài, không lộ câu trước đúng hay sai.
- [ ] Có screenshot test ở bản sáng, bản tối, khung 360 x 640; test và ảnh cũ của bài học không đổi.
