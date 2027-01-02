---
id: T-058
title: Model và JSON ba lời gọi ôn tập
feature: review
spec: features/review/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-057]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-058: MODEL VÀ JSON BA LỜI GỌI ÔN TẬP

## Mô tả

Làm phần dữ liệu của lát 1: model, interface và đọc JSON cho trang Ôn tập, một lượt ôn và gửi kết quả. Chưa có gì trên màn.

## Phạm vi

- `GET review/overview` (mẫu A), `POST review/session` (mẫu B), `POST review/results` (mẫu C, D), và mã lỗi ở bảng Lỗi, mục 6 của spec.
- Dạng `flashcard` dùng lại `words` và khung câu hỏi của bài học. Luật `front` không lộ đáp án; trái luật là `invalid_content`.
- Thẻ hỏng hay thuộc loại chưa biết được tách ra kèm lý do, không làm hỏng cả lượt (phần đọc dữ liệu của KB-4, KB-7).
- Bản production chưa có máy chủ trả lỗi như các lời gọi sẵn có.

**Không bao gồm:**

- Máy chủ giả (T-059); giữ và gửi lại kết quả (T-060); `source` là `saved` (T-069); sổ lỗi sai (T-072).

## File chính

- `core/api/`

## Tài liệu cần đọc

- Spec `review`, mục 6: Hợp đồng dữ liệu, mẫu A tới D, bảng Lỗi.
- `docs/research/lesson-contract.md`, phần `words`, khung câu hỏi và cách đọc trường lạ.
- ADR-1001, mục 7 và 8.

## Rủi ro sơ bộ

Cao: thêm hợp đồng dữ liệu vào `:core:api`. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Đọc đúng từng mẫu JSON A, B, D và ghi đúng mẫu C của spec, có test trên chính các mẫu đó.
- [ ] Có test cho: lượt rỗng, trường `null`, trường lạ, loại thẻ lạ, và từng trường hợp `front` lộ đáp án của ba kỹ năng.
