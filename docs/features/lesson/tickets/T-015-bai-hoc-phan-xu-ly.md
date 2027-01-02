---
id: T-015
title: Bài học, phần xử lý
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-1, KB-2, KB-11, KB-36, KB-37]
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-003, T-005, T-011, T-012, T-021]
sprint:
plan: features/lesson/plans/T-015-bai-hoc-phan-xu-ly.md
auto_run: RUN-20270102-06
created: 2027-01-02
---

# T-015: BÀI HỌC: PHẦN XỬ LÝ

## Mô tả

Làm ViewModel và các trạng thái của một bài, từ lúc tải tới khi có kết quả từ máy chủ. Chưa có màn hình; T-016 và T-017 vẽ các trạng thái này.

## Phạm vi

- `LessonUiState` gồm đang tải, lỗi, đang học, ba màn của KB-11 và kết quả.
- Tải bài, truyền vào danh sách dạng bài app hiểu lấy từ phần đăng ký của T-012; lỗi kết nối thì chờ thông báo mất mạng chung đóng (`NetworkStatus.recovered`) rồi tự tải lại đúng một lần.
- Chốt bài rồi gửi kết quả ngay; trong lúc chờ thì có điểm app tự tính; máy chủ trả lời thì theo máy chủ.
- Gửi lỗi thì giữ điểm và cho "Gửi lại" với cùng mã chống gửi trùng; không nói bài sau đã mở. Máy chủ trả lời mà `lessonResult` là `null` thì coi là chưa gửi xong: cùng trạng thái đó, gửi lại với cùng `sessionId` và `attemptId`.
- Máy chủ trả `score` là `null` và `passed` là `false` (không còn câu tính điểm nào sau khi trừ `omitted` và câu bị từ chối, và có ít nhất một câu bị từ chối) thì vào trạng thái chưa tính được điểm.
- Ghi log mã lỗi và mã câu của từng câu `rejected` trong câu trả lời của máy chủ; không ghi nội dung câu hay câu trả lời của người học (`docs/research/lesson-contract.md`, mục 5).
- Lượt gửi kết quả chạy tiếp khi người học rời màn kết quả (không nằm trong `viewModelScope`); xong thì phát tín hiệu kết quả đã ghi ở một chỗ trong core mà feature khác nghe được. Plan T-015 chọn chỗ. T-020 nối tín hiệu này vào lộ trình.
- "Tải lại bài" (KB-11, KB-36): trạng thái đang tải lại, rồi về đang học với các câu thiếu khi có file về, hay ở lại màn đó khi vẫn thiếu. Luật chọn câu ở T-011.
- Thoát: chưa trả lời câu nào và chưa qua thẻ nào, bài đã chốt, hay đang ở một màn của KB-11 thì ra ngay; còn lại thì hỏi.
- Ba sự kiện `lesson_started`, `lesson_completed`, `lesson_exited` theo spec, mục 6. Lượt chưa tính được điểm vì câu bị từ chối thì `lesson_completed` bỏ trống `score`, `passed` là `false`.

**Không bao gồm:**

- Giao diện (T-016, T-017).
- Gửi lại từng kết quả khi cả lời gọi bị 4xx, và tự thử lại khi 5xx (ADR-1001, mục 7 và 8): để tới khi có backend.
- Lưu chỗ dở, mở lại đúng câu sau khi hệ thống đóng app, hàng chờ kết quả, giữ điểm cao nhất khi học lại (lát 2). Thoát khỏi màn khi gửi lỗi thì kết quả mất, theo lát 1 của spec.
- Các tiêu chí khác của KB-2 và KB-36 để lại cho lát sau, theo bảng ở mục 9 của spec.
- `speech_scored`, `speech_quota_reached`, `word_saved` (lát sau).

## File chính

- `feature/lesson/`: `LessonViewModel`, `LessonUiState`.
- Một module trong `core/`: chỗ phát tín hiệu kết quả đã ghi, plan chọn.

## Tài liệu cần đọc

- Plan `plans/T-012-khung-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-015.
- Plan `plans/T-021-loa-thieu-file-pinyin.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-015.
- Spec `lesson`, KB-1, KB-2, KB-11, KB-36, KB-37, mục 6 và mục 9 (lát 1 và bảng để lại).
- ADR-1001, mục 7; ADR-0024; ADR-0019.
- `docs/research/lesson-contract.md`, mục 5.

## Rủi ro sơ bộ

Cao, do điểm chặn 4 (thêm ba sự kiện phân tích) và điểm chặn 7 (chỗ phát tín hiệu nằm trong core). Sự kiện không kèm dữ liệu cá nhân hay chữ người học.

## Định nghĩa hoàn thành

- [ ] Phần xử lý của các tiêu chí thuộc lát 1 đạt, có unit test cho từng trạng thái.
- [ ] Test tự tải lại chỉ một lần; gửi lại dùng cùng mã; `score` là `null` ở cả hai trường hợp `passed`.
- [ ] Test `lessonResult` là `null`: có "Gửi lại", gửi lại cùng mã, lần sau có kết quả thì theo máy chủ.
- [ ] Test rời màn kết quả khi đang gửi: lượt gửi vẫn chạy tới khi xong, và tín hiệu kết quả đã ghi phát đúng một lần; gửi lỗi thì không phát.
- [ ] Test "Tải lại bài": tải được thì học các câu thiếu, vẫn thiếu thì ở lại màn đó.
- [ ] Test hàm lấy bài nhận đúng danh sách dạng bài đã đăng ký.
- [ ] Mỗi sự kiện ghi đúng lúc, đúng một lần, đúng tham số, có test.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
