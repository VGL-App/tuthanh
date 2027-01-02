---
id: T-019
title: Màn lộ trình
feature: path
spec: features/path/spec.md
scenarios: [KB-1, KB-3, KB-7, KB-12]
owner: Nhật
status: on-staging
risk: medium
size: M
depends_on: [T-010, T-018]
sprint:
plan: features/path/plans/T-019-man-lo-trinh.md
auto_run:
created: 2027-01-02
---

# T-019: MÀN LỘ TRÌNH

## Mô tả

Làm trang Học: chuỗi ngày, số phút hôm nay, chặng và danh sách bài với bài nổi bật trong thẻ lớn.

## Phạm vi

- `PathScreen` ở các trạng thái khung chờ, đã tải, lỗi, và lộ trình cũ kèm dòng báo.
- Thành phần chỉ `path` dùng, để trong feature: `HomeTopBar`, `StageHeader`, `SegmentedProgress`, `Milestone`, `StagePeek`.
- Tự cuộn tới bài nổi bật sau khi tải; bài nổi bật là bài duy nhất có nút.
- `featured` là `null` (gặp ngay trên staging khi đã đạt cả hai bài mẫu): vẽ danh sách không có nút và không tự cuộn. Thẻ cho trường hợp này thuộc lát sau.
- Chạm bài khóa thì hiện lý do ngắn: `FinishLesson` dùng `path_lesson_unlock_previous`, `FinishStage` dùng `path_stage_unlock`, `ScoreNeeded` dùng `path_lesson_unlock_score`, `PaidPlan` dùng `path_lesson_premium`. `Unknown` chưa có chữ trong thiết kế: thêm khóa `path_lesson_locked`, "Chưa mở", kèm bản tiếng Anh.
- Ô mốc vẽ đường thanh theo `PathLessonItem.tones`, mỗi âm tiết một số, 5 là thanh nhẹ. `tones` rỗng thì vẽ ô không có đường thanh, không suy thanh từ `pinyin`.
- `PathRoute` gọi `onScreenStarted()` từ `LifecycleStartEffect`, không từ `LaunchedEffect`, để quay về từ bài học hay từ nền thì lộ trình tải lại.
- Mở bài bằng `LaunchedEffect(openLessonId)`: gọi hàm điều hướng rồi gọi `onLessonOpened()`. Cú chạm của nút bọc trong `dropUnlessResumed`.
- Dòng báo chưa cập nhật được hiện theo `refreshFailed`, nút của nó ở trạng thái chờ khi `refreshing`; `refreshing` một mình thì không vẽ gì.
- Lỗi ở lần tải đầu thì ẩn chuỗi ngày và số phút, theo spec chứ không theo ảnh.
- Trình đọc màn hình đọc tên bài, trạng thái và lý do khóa; xoay máy giữ chỗ cuộn.
- Hàm điều hướng của feature, trả ra ngoài: mở bài theo mã.

**Không bao gồm:**

- Khung bốn tab và đăng ký vào `AppNavHost` (T-020).
- Chạm bài đã xong để học lại (`path` lát 2); ở lát này dòng bài đã xong không bấm được.
- Các phần của KB-1 và KB-3 thuộc `path` lát 2 tới 5, như đã liệt kê ở T-018.

## File chính

- `feature/path/`: `PathScreen`, `PathRoute`, `navigation/`.

## Tài liệu cần đọc

- Plan `docs/features/lesson/plans/T-010-thanh-phan-ket-qua-va-tab.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-019.
- Spec `path`, KB-1, KB-3, KB-7, KB-12.
- Plan T-018, mục 3.1, đoạn "Cho ticket sau".
- `docs/features/path/design/context/`: `PathScreen_default_light.md`, `PathScreen_default_dark.md`, `PathScreen_loading_light.md`, `PathScreen_error_light.md`.
- `docs/features/path/design/README.md`, mục 2.1, 2.3 và 6.
- `docs/features/lesson/design/context/components.md`: mục 2; mục 4, phần của năm thành phần trên.

## Rủi ro sơ bộ

Trung bình: một màn mới trong một feature, có đường nối và ô mốc vẽ riêng. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 1 của các kịch bản trên đạt.
- [ ] Test chỗ nối `onScreenStarted()`: màn hiện lần đầu thì tải; đưa ra nền rồi trở lại thì tải lại.
- [ ] Test `tones` rỗng: ô mốc không có đường thanh, màn không lỗi.
- [ ] Test `featured` là `null`: danh sách vẫn hiện, không có nút, không tự cuộn.
- [ ] Test lý do khóa `Unknown` hiện chữ của `path_lesson_locked`.
- [ ] Screenshot test cùng tên bốn ảnh thiết kế đã dẫn, kèm khung 360 x 640; ảnh lỗi chụp theo spec.
- [ ] Ở chữ hệ thống 200%, khung 360 x 640, hệ số chữ Hán 1,3: chữ không bị cắt hay đè.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
