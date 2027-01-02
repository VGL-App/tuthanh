---
id: T-021
title: Module core:exercise, loa, thiếu file và công tắc Pinyin
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-006, T-012]
sprint:
plan: features/lesson/plans/T-021-loa-thieu-file-pinyin.md
auto_run:
created: 2027-01-02
---

# T-021: `:CORE:EXERCISE`: LOA, THIẾU FILE VÀ CÔNG TẮC PINYIN

## Mô tả

Thêm vào khung câu hỏi của T-012 phần nghe, phần xử lý khi thiếu file và công tắc Pinyin. Ticket thuộc lát 0, chưa trọn kịch bản nào: các dạng bài ở T-013, T-014 và T-022 dùng các phần này.

## Phạm vi

- Nối loa với `:core:audio`: phát khi chạm, tự phát một lần khi câu cần nghe, nghe chậm. Xoay máy thì không tự phát lại.
- Thiếu file: nút thử lại ở câu dùng file; thử lại một lần vẫn không được thì có nút "Bỏ qua câu này". Câu không cần file đó vẫn trả lời được thì không bị chặn.
- Câu bị chặn vì thiếu file (`LessonFilesState.isBlocked`): đưa vào khung để khóa "Kiểm tra", dù đã chọn đáp án. Khung của T-012 hiện bật nút ngay khi có lựa chọn, nên câu nghe chưa có tiếng vẫn kiểm tra được và bị tính sai. Bỏ giá trị mặc định của tham số `files` ở `QuestionFrame`, để nơi gọi không thể quên truyền.
- Trạng thái chờ khi file của câu đang tải, khác với trạng thái thiếu file.
- Nút loa đổi theo trạng thái khi câu đang mở: `QuestionAudio.stateOf` đọc trạng thái mà Compose theo dõi, không đọc `StateFlow.value`.
- Công tắc Pinyin, lưu bằng DataStore, giữ qua câu sau và bài sau.
- Trình đọc màn hình, phần của ticket này: nhãn và trạng thái của loa, nút thử lại, nút "Bỏ qua câu này" và công tắc Pinyin.

**Không bao gồm:**

- Luật tải file, thử lại và `omitted` (T-011), bộ phát tiếng (T-006).
- Nội dung từng dạng bài (T-013, T-014, T-022).
- Ẩn nút "Pinyin" và loa ở câu hỏi cách đọc (lát 3, 4).

## File chính

- `core/exercise/`.
- `core/designsystem/`, file `component/AudioButton.kt`: thêm trạng thái chờ tải, mà T-009 chưa làm (plan T-009, mục 3.1), kèm khóa chữ, test, trang catalog và ảnh chuẩn của trang đó.

## Tài liệu cần đọc

- Plan `plans/T-009-thanh-phan-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-021.
- Plan `plans/T-012-khung-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-021.
- Spec `lesson`, KB-1 (phần file thiếu), KB-2, KB-43.
- `docs/features/lesson/design/context/components.md`, mục 4, phần `AudioButton`, `LessonTopBar`.
- `docs/features/lesson/design/README.md`, mục 2.3 và 6.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Tự phát đúng một lần dễ sai khi xoay máy hay quay lại app. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

Ticket này sửa khung của T-012 (`QuestionFrame.kt`, `Question.kt`), nên phải merge trước T-013, T-014 và T-022, không chạy cùng đợt song song với ba ticket đó.

## Định nghĩa hoàn thành

- [ ] Test tự phát đúng một lần, nghe chậm, xoay máy không phát lại.
- [ ] Test thiếu file, thử lại được, thử lại không được rồi bỏ qua câu, và câu không cần file thì không bị chặn.
- [ ] Test câu nghe mà file đang tải hay bị thiếu: "Kiểm tra" khóa dù đã chọn đáp án, mở khi file tải xong; đang tải thì thấy trạng thái chờ.
- [ ] Test nút loa đổi trạng thái khi câu đang mở.
- [ ] Công tắc Pinyin giữ qua lần mở sau, có test; ghi DataStore lỗi thì app không dừng.
- [ ] Trình đọc màn hình đọc được nhãn và trạng thái của các nút trên.
- [ ] Ở khung 360 x 640 với chữ hệ thống 200%, các nút trên không bị che hay cắt.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
