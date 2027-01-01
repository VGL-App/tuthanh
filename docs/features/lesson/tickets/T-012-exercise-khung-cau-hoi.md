---
id: T-012
title: Module core:exercise, khung câu hỏi
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-006, T-009, T-011]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-012: `:CORE:EXERCISE`: KHUNG CÂU HỎI

## Mô tả

Làm khung giao diện mà mọi dạng bài đặt nội dung vào: thanh trên, vùng câu hỏi, nút chính, bảng phản hồi. Ticket thuộc lát 0, chưa trọn kịch bản nào: các dạng bài ở T-013 và T-014 mới dùng khung này.

## Phạm vi

- Khung: thanh trên và nút đáy ghim, phần giữa cuộn; nút "Kiểm tra" mờ tới khi có câu trả lời.
- Đăng ký dạng bài: mỗi dạng khai trong một file riêng, thêm dạng mới không sửa file của dạng khác. Gợi ý `@IntoSet`, plan chốt.
- Bảng phản hồi: đúng, sai lần đầu, sai lần cuối; dòng Hán Việt và giải thích khi có; không có lời giải thích riêng thì bỏ dòng đó.
- Công tắc Pinyin, lưu bằng DataStore, giữ qua câu sau và bài sau.
- Nối loa với `:core:audio`: tự phát một lần khi câu cần nghe, nghe chậm, nút thử lại khi thiếu file và nút "Bỏ qua câu này".
- Trình đọc màn hình: tự đọc đúng hay sai rồi lời giải thích; chữ Hán đọc bằng giọng tiếng Trung nếu máy có.
- Xoay máy giữ câu, lựa chọn và bảng đang mở.

**Không bao gồm:**

- Nội dung từng dạng bài (T-013, T-014), màn bài học và hộp hỏi khi thoát (T-017).
- Ẩn nút "Pinyin" ở câu hỏi cách đọc (lát 3, 4), tra từ (lát 5), mở lại đúng câu sau khi hệ thống đóng app (lát 2).

## File chính

- `core/exercise/`.

## Tài liệu cần đọc

- Spec `lesson`, KB-1 (phần file thiếu), KB-2, KB-3, KB-4, KB-43.
- `docs/features/lesson/design/README.md`, mục 2.1, 2.3 (dòng `LessonScreen_wrong-first`) và 6.
- `docs/features/lesson/design/context/`: `LessonScreen_correct_light.md`, `LessonScreen_wrong-first_light.md`, `LessonScreen_wrong-final_light.md`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Cách đăng ký dạng bài quyết định các lát sau có làm song song được không. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Một dạng bài giả trong test chạy trọn: chọn, kiểm tra, sai, làm lại, đúng, tiếp tục.
- [ ] Công tắc Pinyin giữ qua lần mở sau, có test.
- [ ] Test xoay máy, thiếu file, thử lại, bỏ qua câu.
- [ ] Ở khung 360 x 640 với chữ hệ thống 200%, nút chính không bị che.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
