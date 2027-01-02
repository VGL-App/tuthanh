---
id: T-077
title: Luyện lại câu nói và câu viết
feature: review
spec: features/review/spec.md
scenarios: [KB-14]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-032, T-033, T-035, T-075]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-077: LUYỆN LẠI CÂU NÓI VÀ CÂU VIẾT

## Mô tả

Làm `review` lát 6. Người học nói bù các câu đã bỏ qua và viết lại các chữ đã sai ngay từ sổ lỗi sai. Câu nói rời sổ sau một lần nói.

## Phạm vi

- Thêm dạng câu nói và câu viết vào `supportedTypes`, số trên nút "Luyện lại" tính cả hai.
- Câu nói có kết quả chấm hay tự so giọng thì rời sổ; nói bù trong bài cũng vậy (KB-14).
- Bản giả theo hai luật đó.

**Không bao gồm:**

- Ghi âm, chấm câu nói (T-032, T-033), cách nhận nét (T-035); thẻ hỏi cách viết (T-076).

## File chính

- `feature/review/`, `core/exercise/`, `core/api-fake/`

## Tài liệu cần đọc

- Spec `review`, KB-13, KB-14, và mục 6: dữ liệu cá nhân, ghi chú dưới mẫu F.
- Spec `lesson`, KB-27 tới KB-35 và KB-38 (câu nói), KB-23, KB-24 (câu viết).

## Rủi ro sơ bộ

Cao: dùng micro và gửi ghi âm, theo đúng quy tắc của spec `lesson`, không thêm quyền mới. Lượt chấm phát âm dùng chung với bài học. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Phần còn lại của KB-14 đạt: câu nói rời sổ sau một lần nói, từ sổ lẫn từ bài, có test.
- [ ] Hết lượt chấm, không cho quyền micro hay không tải được nét thì vẫn luyện tiếp được các câu sau, có test.
- [ ] Ảnh chụp câu nói và câu viết trong lượt luyện ở khung chuẩn và khung 360 x 640.
