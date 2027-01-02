---
id: T-076
title: Thẻ hỏi cách viết
feature: review
spec: features/review/spec.md
scenarios: [KB-1, KB-7, KB-12, KB-17, KB-18]
owner: Nhật
status: backlog
risk: high
size: L
depends_on: [T-035, T-066]
sprint:
plan:
auto_run: false
created: 2027-01-02
---

# T-076: THẺ HỎI CÁCH VIẾT

## Mô tả

Làm `review` lát 5. Người học thấy nghĩa và pinyin, tự viết chữ; app đề xuất Quên hay Nhớ và người học sửa được. Ai không muốn viết thì bỏ qua thẻ hay tắt trong Cài đặt.

## Phạm vi

- Lát này lớn: tách thành nhiều ticket trước khi viết plan, ảnh dưới đây giữ đúng một ticket.
- Thẻ viết theo KB-12, dùng ô viết và nét chữ của T-035: gợi ý, viết lại, từ nhiều chữ, chữ mẫu khi quên, không tải được nét.
- "Bỏ qua thẻ này" và lý do `learner_skipped`; bỏ qua hết thì không hiện màn kết quả.
- Cài đặt "Hỏi cách viết", mặc định bật; `skills` có thêm `writing` ở mọi lời gọi khi đang bật.
- Dòng "Cách viết" ở trang Ôn tập và ở danh sách từ quên.
- Bản giả có lịch viết.

**Không bao gồm:**

- Cách nhận nét và ô viết (T-035); luyện lại câu viết trong sổ (T-077).

## File chính

- `feature/review/`, `core/api/`, `core/api-fake/`, `core/data/`

## Tài liệu cần đọc

- Spec `review`, KB-1, KB-7, KB-12, KB-17, KB-18, mục 6 (`skills`, mẫu B, C) và mục 7.
- Spec `lesson`, KB-23, KB-24; ADR-1007.
- `docs/features/review/design/README.md`: mục 1, 2.1, 2.3.
- Ảnh thiết kế và số liệu cùng tên ở `docs/features/review/design/`: `ReviewScreen_card-writing_light`.

## Rủi ro sơ bộ

Tạm ghi `auto_run: false` vì màn Cài đặt (`profile`) và spec luyện viết chưa có; có rồi thì thêm vào `depends_on` và bỏ giá trị này.

Cao: thêm dữ liệu lưu trên máy, đổi `skills` của mọi lời gọi. Màn Cài đặt thuộc feature `profile`, chưa có spec; spec luyện viết cũng chưa có. Chưa viết plan trước khi có hai phần này. Báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-12 và ý về thẻ viết của KB-18 đạt.
- [ ] Tắt cài đặt thì số từ đến hạn ở lộ trình và trang Ôn tập cùng không đếm phần viết, có test.
- [ ] Screenshot test cùng tên ảnh thiết kế đã dẫn, kèm khung 360 x 640, chữ 200% và bản tối.
- [ ] Xoay máy giữ nét đã viết và việc đã xin gợi ý (KB-17); dùng được nút bỏ qua với TalkBack.
