---
id: T-003
title: Module core:api, model, interface và đọc JSON
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-001]
sprint:
plan: features/lesson/plans/T-003-core-api-model-json.md
auto_run:
created: 2027-01-02
---

# T-003: `:CORE:API`: MODEL, INTERFACE, ĐỌC JSON

## Mô tả

Làm phần app nhìn thấy của backend: interface repository, model và phần đọc JSON theo hợp đồng dữ liệu. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- Interface repository và model cho lộ trình, bài học, gửi kết quả; model có đủ trạng thái từng câu (`recorded`, `duplicate`, `rejected`), `omitted`, `exerciseCount` và `lessonResult` với `score` có thể `null`.
- Đọc JSON: trường lạ thì bỏ qua; câu thuộc dạng lạ hay hỏng nội dung thì bỏ đúng câu đó, giữ lý do (`unsupported_type`, `invalid_content`), ghi log dạng câu và mã câu.
- Model cho các dạng của lát 1: thẻ từ, thẻ câu, chọn nghĩa (ba `promptMode`), đúng sai. Dạng khác hiện coi là chưa biết.
- Hàm lấy bài nhận danh sách dạng bài app hiểu. Danh sách lấy từ phần đăng ký ở T-012, T-015 truyền vào; `:core:api` không tự giữ danh sách này.
- Kiểm đường dẫn file bằng `AssetPath` (ADR-1001, mục 6). Đường dẫn sai trong câu, hay trong từ mà câu đó hỏi, thì câu hỏng nội dung. Đường dẫn sai ở từ chỉ để tra nghĩa thì bỏ file đó, giữ câu.
- Production có Hilt module riêng ở `app/src/production`, mọi lời gọi trả lỗi "chưa có máy chủ", để đồ thị Hilt đủ binding.

**Không bao gồm:**

- Retrofit, phiên khách, xử lý 401 (khi có backend).
- Bản giả và JSON mẫu (T-004).
- Chấm phát âm, thi vượt, các dạng bài của lát 3 trở đi.

## File chính

- `core/api/`, `app/src/production/`.

## Tài liệu cần đọc

- ADR-1001, mục 2, 3, 6, 7, 8.
- `docs/research/lesson-contract.md`, mục 1, 2, 3 (chỉ các dạng của lát 1), 5, 6 và 8.1.
- Spec `lesson`, KB-11.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Hợp đồng còn là đề xuất với backend, nên DTO để `internal`, tách khỏi model.

## Định nghĩa hoàn thành

- [ ] Mẫu JSON của hợp đồng cho lộ trình, bài học và kết quả đọc được, có test.
- [ ] Test có bài chứa dạng lạ, câu hỏng, trường lạ, đường dẫn file sai: chỉ câu đó bị bỏ.
- [ ] Test có từ chỉ để tra nghĩa mà đường dẫn file sai: từ mất file đó, câu vẫn còn.
- [ ] Test cho `lessonResult` là `null`, `score` là `null` với `passed` đúng và sai.
- [ ] Cả staging và production build được.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
