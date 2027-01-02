---
id: T-042
title: Màn loading chờ cấu hình ở lần mở đầu
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-1, KB-4]
owner: Nhật
status: backlog
risk: medium
size: M
depends_on: [T-041]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-042: MÀN LOADING CHỜ CẤU HÌNH Ở LẦN MỞ ĐẦU

## Mô tả

Ở lần mở đầu trên máy mới cài, màn loading chờ cấu hình từ xa rồi mới xét phần mở đầu, để người mới không bị đưa thẳng vào trang Học chỉ vì app chưa kịp biết cờ.

## Phạm vi

- `feature_loading_enabled` bật: giữ nguyên cách chờ của spec `loading`, xong mới xét phần mở đầu.
- Cờ đó tắt hay chưa biết: màn loading chỉ chờ cấu hình, tối đa 5 giây, theo đúng các điều không làm ở KB-4. Hết giờ hay lỗi thì vào trang Học, không ghi mốc.
- Bản build bật sẵn cờ mở đầu, hay máy đã có mốc, thì không chờ vì cờ này.
- Ở lại màn loading trong lúc hỏi máy chủ (tối đa 10 giây, T-041), không hiện popup mất mạng.
- Sửa spec `loading`, KB-4, và spec `network`, KB-1, theo mục Phụ thuộc của spec `onboarding`.

**Không bao gồm:**

- Mở màn mục tiêu sau loading (T-044).

## File chính

- `feature/loading/`: `LoadingViewModel`, màn loading.
- `docs/features/loading/spec.md`, `docs/features/network/spec.md`.

## Tài liệu cần đọc

- Spec `onboarding`, KB-1 (tiêu chí cờ chỉ bật từ xa), KB-4, mục 9 (Phụ thuộc).
- Spec `loading`, KB-1 tới KB-4; spec `network`, KB-1.

## Rủi ro sơ bộ

Trung bình: chạm đường mở app của mọi người học. Chờ sai chỗ thì mọi lần mở app đều chậm thêm.

## Định nghĩa hoàn thành

- [ ] Các tiêu chí của KB-4 về chờ cấu hình và ở lại màn loading đạt, kiểm bằng thời gian giả; lâu nhất 15 giây.
- [ ] Cấu hình về muộn mà cho biết cờ loading bật thì lần mở này không đổi sang màn loading đầy đủ, có test.
- [ ] Test cũ của `loading` vẫn qua; hai spec đã cập nhật và ghi lịch sử.
