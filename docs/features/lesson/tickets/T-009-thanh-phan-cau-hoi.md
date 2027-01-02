---
id: T-009
title: Thành phần của màn câu hỏi
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-007, T-008]
sprint:
plan: features/lesson/plans/T-009-thanh-phan-cau-hoi.md
auto_run:
created: 2027-01-02
---

# T-009: THÀNH PHẦN CỦA MÀN CÂU HỎI

## Mô tả

Làm các thành phần dùng chung của mọi câu hỏi trong `:core:designsystem`, chưa có phần xử lý. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- `LessonTopBar`, `TopBar`.
- `AudioButton` (nghỉ, đang phát, lỗi tải kèm thử lại).
- `AnswerOption` ở mọi trạng thái; đúng và sai luôn có biểu tượng, không chỉ dựa vào màu.
- `BottomSheetPanel`, bản phản hồi ghim ở đáy: nội dung dài thì cuộn trong bảng, nút luôn thấy.
- `StatusBadge`, `HanVietNote` (cùng nghĩa, lệch nghĩa).

**Không bao gồm:**

- Nối với câu hỏi (T-012), với loa và công tắc Pinyin (T-021).
- `ListenPrompt` (T-014); `AudioRow`, `Waveform`, `DialogueTurn` (T-022); `MeaningCard`, `GlossTable` (T-013).
- Hộp thoại `AppDialog` (T-017); `WordTile`, `PairCard`, `BlankSlot` và các thành phần của lát sau.

## File chính

- `core/designsystem/`; chữ hiển thị ở file tài nguyên riêng, không chung với T-010.

## Tài liệu cần đọc

- `docs/features/lesson/design/context/components.md`, mục 4, phần của từng thành phần trên.
- `docs/features/lesson/design/context/`: `LessonScreen_correct_light.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_light.md`.
- `docs/features/lesson/design/README.md`, mục 3 và 6.
- Spec `lesson`, KB-3, KB-4, KB-43.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cùng module với T-010; hai ticket ít đụng nhau vì T-007 đã tách mỗi trang catalog ra một file, không có danh sách trang chung (mỗi ticket thêm trang theo quy tắc ba file ở plan T-007, mục 3.1), và mỗi ticket dùng file chữ riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Mỗi thành phần có trang catalog sáng và tối, đủ trạng thái, có test vừa khung.
- [ ] Test ở khung 360 x 640 với chữ hệ thống 200%: nút của bảng phản hồi không bị che.
- [ ] Trình đọc màn hình đọc được nhãn và trạng thái của từng thành phần.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
