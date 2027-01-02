---
id: T-051
title: Màn làm bài kiểm tra đầu vào
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-8, KB-9, KB-10, KB-13]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-037, T-048, T-050]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-051: MÀN LÀM BÀI KIỂM TRA ĐẦU VÀO

## Mô tả

Người học thấy bài kiểm tra từ lúc tải tới câu cuối: khung chờ, câu hỏi, màn lỗi và hộp hỏi lại khi thoát.

## Phạm vi

- Trạng thái đang tải, có lối "Bỏ qua, học từ bài 1".
- Trạng thái lỗi, và "Chưa làm được bài kiểm tra lúc này" không có "Thử lại". Câu về thi vượt chỉ hiện khi bài thi vượt đã có.
- Trạng thái câu hỏi, dùng khung của T-048.
- Hộp "Thoát bài kiểm tra?", dùng `AppDialog`.

**Không bao gồm:**

- Đang xếp chặng, chưa xếp được, màn kết quả (T-052).
- "Bài kiểm tra đã hết hạn" (T-054).

## File chính

- `feature/onboarding/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-8, KB-9, KB-10, KB-13.
- `docs/features/onboarding/design/README.md`, mục 1, 2, 6; `design/context/PlacementScreen_loading_*.md`, `PlacementScreen_error_*.md`, `PlacementScreen_question_*.md`.

## Rủi ro sơ bộ

Trung bình: nhiều trạng thái, khung chờ nhấp nháy phải chụp ảnh với đồng hồ dừng.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-8, KB-9, KB-10 đạt ở phần giao diện, trừ các ý của T-054.
- [ ] Screenshot test cùng tên `PlacementScreen_loading`, `PlacementScreen_error`, `PlacementScreen_question`, sáng và tối; thêm ảnh lúc mới vào câu (pinyin ẩn), hộp thoát, khung 360 x 640 và chữ 200%.
- [ ] KB-13: TalkBack tự đọc dòng đầu khi hiện lỗi; xoay ngang vẫn cuộn hết và bấm được nút chính.
