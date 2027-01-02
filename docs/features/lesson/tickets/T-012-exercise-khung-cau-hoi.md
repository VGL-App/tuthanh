---
id: T-012
title: Module core:exercise, khung câu hỏi
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-009, T-011]
sprint:
plan: features/lesson/plans/T-012-khung-cau-hoi.md
auto_run:
created: 2027-01-02
---

# T-012: `:CORE:EXERCISE`: KHUNG CÂU HỎI

## Mô tả

Làm khung giao diện mà mọi dạng bài đặt nội dung vào: thanh trên, vùng câu hỏi, nút chính, bảng phản hồi. Ticket thuộc lát 0, chưa trọn kịch bản nào: các dạng bài ở T-013, T-014 và T-022 mới dùng khung này.

## Phạm vi

- Khung: thanh trên và nút đáy ghim, phần giữa cuộn; nút "Kiểm tra" mờ tới khi có câu trả lời.
- Đăng ký dạng bài: mỗi dạng khai giao diện trong một file riêng, thêm dạng mới không sửa file giao diện của dạng khác. Phần đăng ký chỉ lo giao diện; luật theo dạng câu (lựa chọn, đáp án, file cần có) ở `ExerciseRules.kt` của T-011, thêm dạng mới thì thêm một nhánh ở đó. Gợi ý `@IntoSet`, plan chốt. Từ phần đăng ký lấy ra được danh sách dạng bài app hiểu, để T-015 truyền vào hàm lấy bài của T-003.
- Bảng phản hồi: đúng, sai lần đầu, sai lần cuối; dòng Hán Việt và giải thích khi có; không có lời giải thích riêng thì bỏ dòng đó.
- Trình đọc màn hình, phần của khung: tự đọc đúng hay sai rồi lời giải thích khi bảng hiện; chữ Hán trong khung đọc bằng giọng tiếng Trung nếu máy có.
- Xoay máy giữ câu, lựa chọn và bảng đang mở.
- Bấm hai lần liền: nút đáy bỏ qua lần chạm trong một khoảng ngắn sau khi câu, lần làm hay bảng phản hồi đổi, để không trôi thẻ và không mất lời giải thích. Plan chốt khoảng này (plan T-011, "Cho ticket sau").

**Không bao gồm:**

- Loa, thiếu file và bỏ qua câu, công tắc Pinyin (T-021).
- Nội dung từng dạng bài (T-013, T-014, T-022), màn bài học và hộp hỏi khi thoát (T-017).
- Tra từ (lát 5), mở lại đúng câu sau khi hệ thống đóng app (lát 2).

## File chính

- `core/exercise/`.

## Tài liệu cần đọc

- Plan `plans/T-009-thanh-phan-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-012.
- Spec `lesson`, KB-2, KB-3, KB-4, KB-43.
- `docs/features/lesson/design/README.md`, mục 2.1, 2.3 (dòng `LessonScreen_wrong-first`) và 6.
- `docs/features/lesson/design/context/`: `LessonScreen_correct_light.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_light.md`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cách đăng ký dạng bài quyết định các lát sau có làm song song được không. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Một dạng bài giả trong test chạy trọn: chọn, kiểm tra, sai, làm lại, đúng, tiếp tục.
- [ ] Danh sách dạng bài app hiểu khớp các dạng đã đăng ký, có test.
- [ ] Test bấm hai lần liền ở nút "Kiểm tra" và "Tiếp tục".
- [ ] Test xoay máy, và test trình đọc màn hình đọc bảng phản hồi.
- [ ] Ở khung 360 x 640 với chữ hệ thống 200%, nút chính không bị che.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
