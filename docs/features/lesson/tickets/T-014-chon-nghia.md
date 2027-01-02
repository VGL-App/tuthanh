---
id: T-014
title: Chọn nghĩa
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-3, KB-4, KB-13, KB-43]
owner: Nhật
status: planned
risk: high
size: M
depends_on: [T-012, T-021]
sprint:
plan: features/lesson/plans/T-014-chon-nghia.md
auto_run:
created: 2027-01-02
---

# T-014: CHỌN NGHĨA

## Mô tả

Làm dạng câu chọn nghĩa trong khung câu hỏi. Người học chọn đáp án, bấm "Kiểm tra" và thấy phản hồi ngay.

## Phạm vi

- Chọn nghĩa với ba `promptMode`: `hanzi`, `listen` (tự phát một lần, chữ Hán hiện khi câu đã xong), `text` (lựa chọn là chữ Hán kèm pinyin theo công tắc).
- Thành phần `ListenPrompt`.
- Phản hồi đúng, sai lần đầu, sai lần cuối với nội dung thật của dạng này.
- Trình đọc màn hình, phần của dạng này: đề bài và các lựa chọn; kiểu `listen` không đọc chữ Hán trước khi câu xong.
- Nút loa và nút "Nghe chậm" nằm cùng hàng thì căn giữa theo chiều dọc với nhau (rà soát PR #28).

**Không bao gồm:**

- Đúng sai, kể cả tiêu chí câu hai lựa chọn của KB-4 (T-022).
- Tiêu chí "bảng nghĩa của đáp án vẫn đóng khi sai lần đầu" của KB-4 (lát 5, lát này chưa có bảng nghĩa).
- Các dạng chọn khác: hình, pinyin, phân biệt thanh (lát 3).

**Ảnh chuẩn có sẵn:** T-012 đã chụp `LessonScreen_correct_light`, `_dark`, `LessonScreen_wrong-first_light`, `LessonScreen_wrong-final_light`, `_dark` bằng dạng bài giả. Ticket này đổi năm test đó sang dạng chọn nghĩa thật rồi ghi lại ảnh; plan ghi năm ảnh vào mục 3.2 (plan T-012, mục 8, câu 8).

## File chính

- `core/exercise/`: một file riêng cho dạng này, chữ hiển thị ở file tài nguyên riêng.

## Tài liệu cần đọc

- Plan `plans/T-009-thanh-phan-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-014.
- Plan `plans/T-012-khung-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-014.
- Plan `plans/T-021-loa-thieu-file-pinyin.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-014.
- Spec `lesson`, KB-3, KB-4, KB-13, KB-43.
- `docs/features/lesson/design/context/`: `LessonScreen_choose-meaning_light.md`, `LessonScreen_correct_*.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_*.md`; `components.md`, mục 4, phần `ListenPrompt`.
- `docs/features/lesson/design/README.md`, mục 2.1, 2.3 và 6.
- `docs/research/lesson-contract.md`, mục 3, dạng `choose_meaning`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cùng module với T-013 và T-022, nên chữ và phần đăng ký để ở file riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của các kịch bản trên đạt, trừ hai tiêu chí của KB-4 để lại ở trên.
- [ ] Screenshot test cùng tên các ảnh thiết kế đã dẫn, kèm khung 360 x 640; thêm bản sai lần đầu không có lời giải thích.
- [ ] Kiểu `listen` không lộ chữ Hán trước khi câu xong, kể cả với trình đọc màn hình.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
