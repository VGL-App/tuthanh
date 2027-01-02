---
id: T-072
title: Sổ lỗi sai, phần dữ liệu
feature: review
spec: features/review/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-059]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-072: SỔ LỖI SAI, PHẦN DỮ LIỆU

## Mô tả

Làm ba lời gọi của sổ lỗi sai và bản giả: câu sai trong bài tự vào sổ, làm đúng ở hai ngày khác nhau thì rời sổ.

## Phạm vi

- `GET mistakes` (mẫu F), `POST mistakes/session`, `POST mistakes/results` cùng phần khác với mẫu B, C, D; lỗi `unknown_mistake`.
- Bản giả: câu thuộc cả năm nhóm, câu của hai khóa, câu từ bài thi vượt chặng, sổ hơn 20 câu, câu hỏng, lượt toàn câu hỏng, dạng app chưa biết, sổ trống, lỗi ở từng lời gọi.
- Luật của bản giả: thứ tự lâu chưa luyện nhất trước, câu bị bỏ xếp như vừa luyện, quy tắc hai ngày, sai lại thì đếm từ đầu, luyện đủ lượt giữ chuỗi ngày, không đổi điểm bài gốc và lịch ôn của từ (KB-14).

**Không bao gồm:**

- Màn (T-073), phần xử lý luyện lại (T-074), câu nói rời sổ sau một lần nói (T-077).

## File chính

- `core/api/`, `core/api-fake/`

## Tài liệu cần đọc

- Spec `review`, KB-13, KB-14, và mục 6: bảng lời gọi, mẫu F cùng ghi chú, bảng Lỗi.

## Rủi ro sơ bộ

Cao: thêm hợp đồng dữ liệu ở `:core:api`. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Đọc đúng mẫu F và phần khác của hai lời gọi kia, gồm câu có `lessonNumber` là `null`, có test.
- [ ] Mỗi luật và trường hợp của bản giả ở trên có test.
- [ ] Trả lời sai một câu trong bài của bản giả thì câu đó vào sổ, sai nhiều lần vẫn một dòng, có test.
