---
id: T-020
title: Khung bốn tab, nối lộ trình với bài học
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-36]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-002, T-004, T-005, T-013, T-014, T-017, T-019, T-022]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-020: KHUNG BỐN TAB, NỐI LỘ TRÌNH VỚI BÀI HỌC

## Mô tả

Ghép mọi phần của lát 1 trong `:app`. Trên bản staging, người học mở app thấy lộ trình, học trọn một bài, xem kết quả, rồi bài sau mở. Ticket cũng hoàn tất phần nối của KB-1, KB-3 và KB-7 ở spec `path`; `scenarios` chỉ ghi được kịch bản của một spec.

## Phạm vi

- Khung bốn tab Học, Ôn tập, Luyện, Tôi; ba tab chưa làm mở màn "Sắp có".
- Bốn tab bấm được cả khi lộ trình đang tải (khung chờ) và khi tải lỗi (KB-1, KB-7 của spec `path`), có test cho từng trạng thái.
- Nối lộ trình với bài học: bấm "Học" vào thẳng bài; nút chính ở kết quả mở bài tiếp theo; "Về lộ trình" thì lộ trình cập nhật. Đích bài học mở với `launchSingleTop`.
- Test ở mức app: chạm bài khóa thì không vào bài. Máy chủ giả vẫn trả nội dung của bài khóa (plan T-004, mục 8, câu 2), nên app mở nhầm thì chỉ test này phát hiện.
- Mở thử bản staging release, thấy lộ trình và vào được bài đọc từ JSON. Đây là lần đầu có màn dùng code đọc JSON, và R8 chưa được kiểm với các lớp `@Serializable` (plan T-004, mục 4.1); build qua hay test trên bản debug không chứng minh được điều này.
- Cũng trên bản staging release đó: bài phát được tiếng mẫu và thẻ từ hiện được hình mẫu. Đây là lần đầu có màn gọi `RemoteAssets` trong app, và R8 chưa được kiểm với phần đọc file đóng sẵn của `:core:api-fake` (plan T-005, mục 4.1 và 6).
- Cũng trên bản staging release đó: làm được từng dạng bài của lát 1 (thẻ từ, thẻ câu, chọn nghĩa, đúng sai) tới màn kết quả, và `mapping.txt` còn các lớp `core.exercise.question`. Trước ticket này R8 bỏ hết `:core:exercise` vì `:app` chưa gọi (plan T-014, mục 4.1 và 6).
- TalkBack trên máy thật: thứ tự đọc của câu chỉ nghe, và màn kết quả không đọc kết quả hai lần.
- Trên emulator hay máy thật, mở màn lộ trình và một bài có chữ Hán lẫn trong câu tiếng Việt: chữ Hán hiện đúng phông và app không dừng. Hàm tách chữ Hán `hanziInText` dùng mẫu `\p{IsHan}`, mới chạy trên JVM, chưa chạy trên Android (plan T-019, mục 6).
- Tiếng mẫu cần một người nghe, vì AI không nghe được: đủ 17 file trong `core/api-fake/src/main/resources/fake-assets/audio/v1/`, kỹ nhất là 东西 (dōngxi, 西 thanh nhẹ), 书, 什么, 这, 你, 学生 (生 thanh nhẹ); bảng từng file ở plan T-005, mục 4.1. Việc này không chặn merge; phải xong trước khi đưa bản staging cho người học thử. File sai thì thay bằng file mới ở `audio/v2/`.
- Nối tín hiệu kết quả đã ghi của T-015 vào `PathViewModel` để lộ trình tải lại, kèm test: người học về lộ trình trước khi máy chủ ghi xong thì lộ trình vẫn tự cập nhật.
- Theo cờ: `feature_path_enabled` tắt thì giữ màn mẫu như hiện nay; `feature_lesson_enabled` tắt thì lộ trình không mở bài, plan chốt cách báo.
- `ScreenName` cho các màn mới.
- Sửa `AppLaunchTest` trên emulator: staging bật cờ nên chờ màn lộ trình thay cho `sample_screen`; kiểm lại các kịch bản máy đang chờ `sample_screen`.
- Test kiểm khi `feature_path_enabled` tắt (mặc định của production) thì không có lối tới màn "Sắp có".

**Không bao gồm:**

- Gỡ màn mẫu; feature cho ba tab còn lại.
- Test phát hành "không còn lối nào tới màn Sắp có" khi cờ bật cho người dùng thật (trước khi phát hành, spec `path`, mục 9).
- Các tiêu chí của KB-36 để lại cho lát sau, theo bảng ở mục 9 của spec `lesson`.

## File chính

- `app/`: `AppNavHost`, khung tab, màn "Sắp có", `ScreenName`, `app/src/androidTest/.../AppLaunchTest`, `app/src/deviceScenarios/`.
- `feature/path/`: `PathViewModel` và test của nó, chỉ để nối tín hiệu của T-015.

## Tài liệu cần đọc

- Plan `plans/T-010-thanh-phan-ket-qua-va-tab.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-020.
- Plan `docs/features/path/plans/T-019-man-lo-trinh.md`, mục 6, phần "Cho ticket sau": cách đăng ký màn, lề hệ thống, giữ vị trí cuộn khi đổi tab, test còn thiếu.
- Spec `path`, KB-1, KB-3, KB-7 và đoạn "Tab và lối đi chưa làm" ở mục 9; spec `lesson`, KB-36 và mục 9, lát 1.
- Đoạn "Cho ticket sau" của plan T-004 (cuối bước 5) và plan T-018 (mục 3.1).
- `docs/features/path/design/README.md`, mục 4; `docs/features/lesson/design/README.md`, mục 4; `components.md` của `lesson`, mục 4, phần `BottomNav`.
- `CLAUDE.md`, mục Viết một feature mới, ý 6 (điều hướng) và ý test trên emulator.

## Rủi ro sơ bộ

Trung bình: chỉ sửa `:app` và `PathViewModel`, nhưng đổi màn đầu của bản staging và chạm test trên emulator, loại test chỉ chạy sau merge. Chờ T-002 vì cả hai đổi vỏ app. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Trên staging: học trọn một bài từ lộ trình tới kết quả, bài sau mở; có test tự động với máy chủ giả.
- [ ] Test `PathViewModel`: có tín hiệu kết quả đã ghi thì lộ trình tải lại.
- [ ] Chưa đạt thì bài sau vẫn khóa; cờ tắt thì app như hiện nay; có test cho cả hai.
- [ ] Bốn tab bấm được khi lộ trình đang tải và khi tải lỗi; có test cho cả hai.
- [ ] Test ở mức app: chạm bài khóa không vào bài.
- [ ] Đã mở thử bản staging release: thấy lộ trình và một bài đọc được từ JSON, nghe được tiếng mẫu, thấy hình mẫu; ghi kết quả vào PR.
- [ ] Có kịch bản máy cho luồng trên, mang mã T-020.
- [ ] CI qua toàn bộ, đã merge; `ui-test` sau merge xanh.
- [ ] Đã được nghiệm thu chéo và nghiệm thu cuối trên bản staging.
