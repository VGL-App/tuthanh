---
id: T-022
title: Đúng sai
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-4, KB-18, KB-43]
owner: Nhật
status: approved
risk: high
size: M
depends_on: [T-012, T-021, T-014]
sprint:
plan: features/lesson/plans/T-022-dung-sai.md
auto_run:
created: 2027-01-02
---

# T-022: ĐÚNG SAI

## Mô tả

Làm dạng câu đúng sai trong khung câu hỏi. Người học đọc và nghe một đoạn hội thoại ngắn, xét câu bên dưới rồi bấm "Kiểm tra".

## Phạm vi

- Đoạn hội thoại nghe thường và nghe chậm, câu cần xét bên dưới; câu không có đoạn hội thoại thì chỉ có câu cần xét.
- Hai lựa chọn "Đúng" và "Sai", bấm "Kiểm tra" mới tính là trả lời. Sai thì thấy đáp án và giải thích ngay, không có làm lại (KB-4, tiêu chí câu hai lựa chọn).
- Nghĩa của từng lượt thoại chỉ hiện khi câu đã xong.
- Thành phần `AudioRow`, `Waveform`, `DialogueTurn`.
- Nút loa và nút "Nghe chậm" nằm cùng hàng thì căn giữa theo chiều dọc với nhau (rà soát PR #28).
- Trình đọc màn hình, phần của dạng này: từng lượt thoại kèm người nói, câu cần xét và hai lựa chọn.
- Thêm test câu đúng sai kiểu nghe tự phát một lần qua `rememberQuestionAudio`; T-021 mới kiểm đường này bằng câu chọn nghĩa.

**Không bao gồm:**

- Chọn nghĩa (T-014).
- Đóng vai hội thoại (lát 9).

## File chính

- `core/exercise/`: một file riêng cho dạng này, chữ hiển thị ở file tài nguyên riêng.

## Tài liệu cần đọc

- Plan `plans/T-012-khung-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-022.
- Plan `plans/T-021-loa-thieu-file-pinyin.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-022.
- Spec `lesson`, KB-4 (câu hai lựa chọn), KB-18, KB-43.
- `docs/features/lesson/design/context/`: `LessonScreen_true-false_light.md`; `components.md`, mục 4, phần của ba thành phần trên.
- `docs/features/lesson/design/README.md`, mục 2.1, 2.3 và 6.
- `docs/research/lesson-contract.md`, mục 3, dạng `true_false`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cùng module với T-013 và T-014, nên chữ và phần đăng ký để ở file riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-18, tiêu chí câu hai lựa chọn của KB-4, và của KB-43 cho dạng này, đạt.
- [ ] Screenshot test cùng tên ảnh thiết kế đã dẫn, kèm chế độ tối và khung 360 x 640.
- [ ] Test cho câu không có đoạn hội thoại và câu cần xét là tiếng Trung.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
