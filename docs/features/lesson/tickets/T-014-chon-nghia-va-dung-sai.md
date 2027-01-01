---
id: T-014
title: Chọn nghĩa và đúng sai
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-3, KB-4, KB-13, KB-18, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-012]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-014: CHỌN NGHĨA VÀ ĐÚNG SAI

## Mô tả

Làm hai dạng câu tính điểm đầu tiên trong khung câu hỏi. Người học chọn đáp án, bấm "Kiểm tra" và thấy phản hồi ngay.

## Phạm vi

- Chọn nghĩa với ba `promptMode`: `hanzi`, `listen` (tự phát một lần, chữ Hán hiện khi câu đã xong), `text` (lựa chọn là chữ Hán kèm pinyin theo công tắc).
- Đúng sai: đoạn hội thoại nghe thường và chậm, câu cần xét; sai thì thấy đáp án ngay, không có làm lại.
- Thành phần `AudioRow`, `Waveform`, `DialogueTurn`, `ListenPrompt`.
- Phản hồi đúng, sai lần đầu, sai lần cuối với nội dung thật của hai dạng.

**Không bao gồm:**

- Tiêu chí "bảng nghĩa của đáp án vẫn đóng khi sai lần đầu" của KB-4 (lát 5, lát này chưa có bảng nghĩa).
- Các dạng chọn khác: hình, pinyin, phân biệt thanh (lát 3). Đóng vai hội thoại (lát 9).

## File chính

- `core/exercise/`: mỗi dạng một file, chữ hiển thị ở file tài nguyên riêng.

## Tài liệu cần đọc

- Spec `lesson`, KB-3, KB-4, KB-13, KB-18, KB-43.
- `docs/features/lesson/design/context/`: `LessonScreen_choose-meaning_light.md`, `LessonScreen_true-false_light.md`, `LessonScreen_correct_*.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_*.md`; `components.md`, mục 4, phần của bốn thành phần trên.
- `docs/features/lesson/design/README.md`, mục 2.1, 2.3 và 6.
- `docs/research/lesson-contract.md`, mục 3, hai dạng này.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cùng module với T-013, nên chữ và phần đăng ký để ở file riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của các kịch bản trên đạt, trừ tiêu chí của KB-4 để lại ở trên.
- [ ] Screenshot test cùng tên các ảnh thiết kế đã dẫn, kèm khung 360 x 640; thêm bản sai lần đầu không có lời giải thích.
- [ ] Kiểu `listen` không lộ chữ Hán trước khi câu xong, kể cả với trình đọc màn hình.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
