---
id: T-071
title: Ôn từ đã lưu và lối vào
feature: review
spec: features/review/spec.md
scenarios: [KB-1, KB-11, KB-16]
owner: Nhật
status: backlog
risk: medium
size: S
depends_on: [T-066, T-070]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-071: ÔN TỪ ĐÃ LƯU VÀ LỐI VÀO

## Mô tả

Trang Ôn tập có dòng "Từ đã lưu" kèm số từ. Từ đó người học mở danh sách và ôn riêng các từ này, kể cả khi chưa đến hạn. Xong ticket này là xong lát 3.

## Phạm vi

- Dòng "Từ đã lưu" ở trang Ôn tập, số 0 vẫn hiện; đích điều hướng của màn.
- "Ôn từ đã lưu" chạy lượt ôn sẵn có với nguồn `saved`; lời hộp dừng và nút phụ "Về từ đã lưu" theo KB-16.
- Ẩn nút khi mọi từ đã bỏ lưu, khi kết quả ôn đang gửi hay chờ gửi; màn từ đã lưu vẫn vào được (KB-11).

**Không bao gồm:**

- Dòng "Sổ lỗi sai" (T-073).

## File chính

- `feature/review/`, `app/`

## Tài liệu cần đọc

- Spec `review`, KB-1 (lối vào và số cũ), KB-9, KB-11, KB-16.
- `docs/features/review/design/README.md`, mục 2.1, 2.3 và 4.

## Rủi ro sơ bộ

Trung bình: đổi lời và nút của lượt ôn theo nguồn, không được làm đổi lượt từ đến hạn.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-16 và ý về lối vào từ đã lưu của KB-1 đạt.
- [ ] Nút "Ôn từ đã lưu" ẩn hay là khung chờ đúng lúc theo KB-1, KB-9, KB-11, có test.
- [ ] Ba sự kiện của lượt ôn ghi `source` là `saved`, có test.
