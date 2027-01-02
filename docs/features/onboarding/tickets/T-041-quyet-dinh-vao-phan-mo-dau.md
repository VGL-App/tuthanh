---
id: T-041
title: Quyết định khi nào vào phần mở đầu
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-4, KB-14]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-040]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-041: QUYẾT ĐỊNH KHI NÀO VÀO PHẦN MỞ ĐẦU

## Mô tả

Làm phần xử lý trả lời một câu: lần mở app này vào phần mở đầu hay vào trang Học. Người học chưa thấy gì cho tới T-044.

## Phạm vi

- Mốc "đã xong phần mở đầu" trên máy, gắn với người học; có mốc thì không hỏi máy chủ.
- `:core:config` phân biệt cờ "chưa biết" với "tắt".
- Máy có phiên mà chưa có mốc thì hỏi máy chủ, chờ tối đa 10 giây; hết giờ hay lỗi thì vào trang Học và không ghi mốc.
- Đọc bốn cờ một lần lúc quyết định. Cờ mở đầu, trang Học hay bài học tắt thì không vào phần mở đầu và không gọi máy chủ.
- Đặt ở module core để màn loading và `:app` cùng dùng.

**Không bao gồm:**

- Chờ cấu hình ở màn loading (T-042).
- Nối vào điều hướng (T-044).
- Các dòng đăng nhập, đăng xuất, xóa tài khoản, xóa dữ liệu, mất hẳn phiên của bảng KB-4 (T-056).

## File chính

- `core/config/`: `FeatureFlags` và phần cài đặt.
- Một module trong `core/` cho mốc và quyết định, plan chọn.

## Tài liệu cần đọc

- Spec `onboarding`, KB-4, KB-14, mục 6 (dữ liệu trên máy) và bảng lát ở mục 9.
- ADR-0003; ADR-1001, mục 1; ADR-1003.

## Rủi ro sơ bộ

Cao: sửa `:core:config` mà mọi feature dùng, thêm dữ liệu lưu trên máy chưa có trong bảng của ADR-1001; báo dev trước khi duyệt plan. Quyết định sai thì người đã học bị bắt làm lại từ đầu.

## Định nghĩa hoàn thành

- [ ] Ba dòng của bảng KB-4 thuộc ticket này (mới cài, đã có mốc, có phiên chưa có mốc), mỗi dòng một test.
- [ ] Tiêu chí hỏi máy chủ tối đa 10 giây của KB-4 đạt, kiểm bằng thời gian giả.
- [ ] KB-14: cờ tắt hay chưa biết, trang Học hay bài học tắt, và người đã có tiến độ khi cờ bật lại, đều có test; trường hợp tắt thì không có lời gọi máy chủ nào của phần mở đầu.
- [ ] Các feature đang đọc cờ vẫn chạy như cũ.
