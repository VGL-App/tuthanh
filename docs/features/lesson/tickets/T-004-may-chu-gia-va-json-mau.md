---
id: T-004
title: Module core:api-fake, máy chủ giả và JSON mẫu
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-003]
sprint:
plan: features/lesson/plans/T-004-may-chu-gia-json-mau.md
auto_run:
created: 2027-01-02
---

# T-004: `:CORE:API-FAKE`: MÁY CHỦ GIẢ VÀ JSON MẪU

## Mô tả

Làm máy chủ giả chạy trong app staging và test, để học được trọn một bài khi chưa có backend. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- JSON mẫu: lộ trình một chặng, ít nhất hai bài, mỗi bài ít nhất 5 câu tính điểm, đủ các dạng của lát 1; một bài chứa câu thuộc dạng lạ. Có ít nhất một thẻ từ có hình và một thẻ từ không có hình.
- Đường dẫn file theo thư mục phiên bản, ví dụ `audio/v1/w_nihao.m4a`, `images/v1/w_laoshi.webp`; mọi đường dẫn qua được `AssetPath`.
- Nhận kết quả: chấm lại điểm theo luật của hợp đồng, mở bài sau khi đạt, trả trạng thái từng câu, gửi trùng thì `duplicate`, từ chối được câu chọn trước.
- Không còn câu tính điểm nào sau khi trừ `omitted` và câu bị từ chối, và có ít nhất một câu bị từ chối, thì trả `score` là `null`, `passed` là `false`; `state` và `bestScore` của bài không đổi, bài sau không mở.
- Chưa nhận đủ lượt học thì trả `lessonResult` là `null`, gửi lại đủ thì có kết quả.
- Độ trễ và lỗi giả lập đặt được trong test, tách hai loại: lỗi mạng thì báo `NetworkFailureReporter` và trả lỗi mạng; lỗi máy chủ thì chỉ trả lỗi máy chủ, không báo.
- Hilt module ở `app/src/staging` nối các interface của `:core:api` với bản giả.

**Không bao gồm:**

- File tiếng, hình và cách đọc chúng (T-005). JSON dùng sẵn đường dẫn mà T-005 sẽ tạo file; từ có hình chọn trong các từ đã có `picture_*.svg` ở gói thiết kế.
- Kết quả giữ qua lần đóng app, phần kiểu đề, thi vượt, chấm phát âm.

## File chính

- `core/api-fake/`, `app/src/staging/`.

## Tài liệu cần đọc

- ADR-1001, mục 2, 7 (dòng đầu của bảng) và 8.
- `docs/research/lesson-contract.md`, mục 2, 3 (các dạng của lát 1), 5 và 8.1.
- Spec `lesson`, KB-36, KB-37 và mục 9, bảng các lát.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Nội dung tiếng Trung của bài mẫu chỉ để thử, phải đúng chữ và pinyin nhưng không dùng để phát hành.

## Định nghĩa hoàn thành

- [ ] JSON mẫu đọc được bằng phần đọc của T-003, chỉ câu dạng lạ bị bỏ.
- [ ] Test cho: đạt đúng 80%, chưa đạt, mở bài sau, gửi trùng, một câu bị từ chối, mọi câu bị từ chối, một phần `omitted` và phần còn lại bị từ chối, `omitted`, `lessonResult` là `null`.
- [ ] Test lỗi mạng giả lập có báo `NetworkFailureReporter`, lỗi máy chủ thì không.
- [ ] Bản production không chứa JSON mẫu hay lớp giả.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
