---
id: T-015
title: Bài học, phần xử lý
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-1, KB-2, KB-11, KB-36, KB-37]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-003, T-011]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-015: BÀI HỌC: PHẦN XỬ LÝ

## Mô tả

Làm ViewModel và các trạng thái của một bài, từ lúc tải tới khi có kết quả từ máy chủ. Chưa có màn hình; T-016 và T-017 vẽ các trạng thái này.

## Phạm vi

- `LessonUiState` gồm đang tải, lỗi, đang học, ba màn của KB-11 và kết quả.
- Tải bài; lỗi kết nối thì chờ thông báo mất mạng chung đóng (`NetworkStatus.recovered`) rồi tự tải lại đúng một lần.
- Chốt bài rồi gửi kết quả ngay; trong lúc chờ thì có điểm app tự tính; máy chủ trả lời thì theo máy chủ.
- Gửi lỗi thì giữ điểm và cho "Gửi lại" với cùng mã chống gửi trùng; không nói bài sau đã mở.
- Máy chủ trả `score` là `null` và `passed` là `false` thì vào trạng thái chưa tính được điểm.
- Thoát: chưa làm câu nào hay bài đã chốt thì ra ngay; còn lại thì hỏi.
- Ba sự kiện `lesson_started`, `lesson_completed`, `lesson_exited` theo spec, mục 6.

**Không bao gồm:**

- Giao diện (T-016, T-017).
- Lưu chỗ dở, mở lại đúng câu sau khi hệ thống đóng app, hàng chờ kết quả, giữ điểm cao nhất khi học lại (lát 2). Thoát khỏi màn khi gửi lỗi thì kết quả mất, theo lát 1 của spec.
- Các tiêu chí khác của KB-2 và KB-36 để lại cho lát sau, theo bảng ở mục 9 của spec.
- `speech_scored`, `speech_quota_reached`, `word_saved` (lát sau).

## File chính

- `feature/lesson/`: `LessonViewModel`, `LessonUiState`.

## Tài liệu cần đọc

- Spec `lesson`, KB-1, KB-2, KB-11, KB-36, KB-37, mục 6 và mục 9 (lát 1 và bảng để lại).
- ADR-1001, mục 7; ADR-0024; ADR-0019.
- `docs/research/lesson-contract.md`, mục 5.

## Rủi ro sơ bộ

Cao, do điểm chặn 4 (thêm ba sự kiện phân tích). Sự kiện không kèm dữ liệu cá nhân hay chữ người học.

## Định nghĩa hoàn thành

- [ ] Phần xử lý của các tiêu chí thuộc lát 1 đạt, có unit test cho từng trạng thái.
- [ ] Test tự tải lại chỉ một lần; gửi lại dùng cùng mã; `score` là `null` ở cả hai trường hợp `passed`.
- [ ] Mỗi sự kiện ghi đúng lúc, đúng một lần, đúng tham số, có test.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
