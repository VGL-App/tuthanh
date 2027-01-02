---
id: T-013
title: Thẻ từ và thẻ câu
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-12, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-012, T-021, T-014, T-022]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-013: THẺ TỪ VÀ THẺ CÂU

## Mô tả

Làm hai thẻ giới thiệu trong khung câu hỏi. Người học thấy từ mới hay câu mới kèm pinyin, nghĩa, loa, rồi bấm "Tiếp tục".

## Phạm vi

- Thẻ từ: chữ, pinyin, loa, nghĩa, hình nếu có, Hán Việt kèm dòng lệch nghĩa nếu có. Hình không tải được thì bỏ hình, thẻ vẫn dùng được.
- Thẻ câu: cả câu, pinyin, nghĩa, nghĩa từng từ, nghe thường và nghe chậm.
- Thành phần `MeaningCard`, `GlossTable`.
- Nút "Tiếp tục" bấm được ngay, thẻ không tính điểm.
- Trình đọc màn hình, phần của hai thẻ: chữ, pinyin, nghĩa, Hán Việt và nghĩa từng từ.

**Không bao gồm:**

- Thẻ ngữ pháp của KB-12 (lát 3).
- Lưu từ và tra từ từ thẻ (lát 5).

## File chính

- `core/exercise/`: file riêng cho hai thẻ, chữ hiển thị ở file tài nguyên riêng.

## Tài liệu cần đọc

- Plan `plans/T-009-thanh-phan-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-013.
- Plan `plans/T-012-khung-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-013.
- Plan `plans/T-021-loa-thieu-file-pinyin.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-013.
- Spec `lesson`, KB-12, KB-43.
- `docs/features/lesson/design/context/`: `LessonScreen_intro-word_light.md`, `LessonScreen_intro-sentence_light.md`; `components.md`, mục 4, phần `MeaningCard`, `GlossTable`.
- `docs/features/lesson/design/README.md`, mục 2.1 và 6.
- `docs/research/lesson-contract.md`, mục 3, dạng `intro`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cùng module với T-014 và T-022, nên chữ và phần đăng ký để ở file riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-12, trừ thẻ ngữ pháp, và KB-43 cho hai thẻ đạt.
- [ ] Screenshot test cùng tên hai ảnh thiết kế, kèm chế độ tối và khung 360 x 640.
- [ ] Test cho từ không có hình, không có Hán Việt, Hán Việt lệch nghĩa.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
