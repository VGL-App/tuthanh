---
id: T-059
title: Máy chủ giả cho ôn tập
feature: review
spec: features/review/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-058]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-059: MÁY CHỦ GIẢ CHO ÔN TẬP

## Mô tả

Cho bản staging một lịch ôn chạy được: có từ đến hạn, ôn xong thì số giảm, từ quên ra lại ngày mai. Nhờ đó ôn thử được trọn một lượt khi chưa có máy chủ.

## Phạm vi

- Ba lời gọi của T-058, chạy bằng đúng các mẫu JSON của spec.
- Mọi trường hợp ở đoạn "Bản giả phải dựng được", cuối mục 6 của spec, chọn được trong test và khi thử trên máy.
- Các luật mà người học nhìn thấy: lần trả lời đầu quyết định, "Quên" ra lại ngày mai, lượt đủ mới tính chuỗi ngày, số phút, ngày của kết quả khi gửi qua nửa đêm, chống ghi trùng theo mã, `omitted`.
- Lộ trình và phần ôn dùng chung số đếm của T-057.

**Không bao gồm:**

- Thuật toán FSRS: bản giả dùng khoảng cách cố định.
- Từ đã lưu (T-069), sổ lỗi sai (T-072).

## File chính

- `core/api-fake/`

## Tài liệu cần đọc

- Spec `review`, mục 6: bảng phần app và phần máy chủ, gợi ý cách tính lịch, ghi chú dưới mẫu A tới D, đoạn "Bản giả phải dựng được".

## Rủi ro sơ bộ

Trung bình: chỉ chạy ở staging, nhưng giả sai luật ngày thì các màn sau được kiểm trên số sai.

## Định nghĩa hoàn thành

- [ ] Mỗi trường hợp ở đoạn "Bản giả phải dựng được" có ít nhất một test.
- [ ] Ôn xong một lượt thì số từ đến hạn của lộ trình và trang Ôn tập cùng giảm, có test.
- [ ] Gửi hai lần cùng mã chỉ tính một lần (KB-11), có test.
