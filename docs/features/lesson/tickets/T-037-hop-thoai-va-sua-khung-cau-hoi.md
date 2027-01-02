---
id: T-037
title: Hộp thoại và ba chỗ sửa ở khung câu hỏi
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-2, KB-13, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-014, T-021, T-022, T-013]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-037: HỘP THOẠI VÀ BA CHỖ SỬA Ở KHUNG CÂU HỎI

## Mô tả

Làm trước các phần ở module core mà màn bài học (T-017) cần: hộp thoại chung và ba chỗ sửa đã được rà soát nêu ra. Tách khỏi T-017 để mỗi plan nhỏ hơn.

## Phạm vi

- `AppDialog` ở `:core:designsystem` theo thiết kế, kèm trang catalog và test.
- Sửa kèm test ở `LessonSounds.rejectBrokenFile()`: câu đã tự phát trọn rồi "Nghe chậm" báo file hỏng, hay người học ở lại sau `stop()` rồi chạm loa gặp file hỏng, thì "Thử lại" không được làm câu tự phát lần nữa (KB-2: tự phát một lần; rà soát PR #28).
- Khung ngang: câu chọn nghĩa đề chữ Hán mở ra chưa thấy lựa chọn nào, chữ Hán bị mép vùng cuộn cắt (`LessonScreen_choose-meaning_turned`). Cho thấy ít nhất một phần của lựa chọn đầu để người học biết còn cuộn được, thêm test chữ 200% xoay ngang cho kiểu đề này (rà soát PR #32). Ảnh chuẩn đó được ghi lại.
- Câu hai từ mà chỉ một từ có file tiếng thì loa còn lại ghi rõ là của từ nào (`MeaningInWords`, rà soát PR #32).

**Không bao gồm:**

- Hộp hỏi khi thoát và chữ của nó, màn bài học (T-017).

## File chính

- `core/designsystem/`: `AppDialog`, catalog.
- `core/exercise/`: `LessonSounds`, khung câu hỏi, `ChooseMeaning`.

## Tài liệu cần đọc

- `docs/features/lesson/design/context/LessonScreen_exit-dialog_light.md`, chỉ để lấy số liệu cho `AppDialog`, ảnh cùng tên thuộc T-017; `components.md`, mục 4, phần `AppDialog`.
- Plan `plans/T-010-thanh-phan-ket-qua-va-tab.md`, `plans/T-012-khung-cau-hoi.md`, `plans/T-021-loa-thieu-file-pinyin.md`, mục 6, phần "Cho ticket sau".
- Spec `lesson`, KB-2, KB-13, KB-43.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (hai module core).

## Định nghĩa hoàn thành

- [ ] Bốn ý ở phạm vi có test đỏ trước, xanh sau.
- [ ] Ảnh chuẩn khác không đổi, trừ ảnh khung ngang đã nêu.
