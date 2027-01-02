---
id: T-053
title: Nối bài kiểm tra đầu vào vào app
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-1, KB-3, KB-6, KB-10, KB-11, KB-14]
owner: Nhật
status: backlog
risk: medium
size: S
depends_on: [T-023, T-044, T-046, T-049, T-051, T-052]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-053: NỐI BÀI KIỂM TRA ĐẦU VÀO VÀO APP

## Mô tả

Người học trên bản staging đi được trọn phần mở đầu: chọn mục tiêu, chọn điểm bắt đầu, làm bài kiểm tra, rồi vào bài đầu của chặng được xếp. Xong ticket này là xong lát 2.

## Phạm vi

- Điều hướng giữa màn mục tiêu, màn điểm bắt đầu, bài kiểm tra, màn kết quả, bài học và trang Học; `ScreenName` của các màn mới.
- Quay lại ở màn kết quả thì vào trang Học theo chặng được xếp.
- Người học đã có tiến độ thì vào trang Học kèm câu giải thích.
- Bật `feature_placement_enabled` ở staging.

**Không bao gồm:**

- Làm tiếp sau khi hệ thống đóng app (T-054).

## File chính

- `app/`: `AppNavHost`, `ScreenName`, `StagingFeatureFlagsModule`, `AppLaunchTest`.

## Tài liệu cần đọc

- Spec `onboarding`, KB-1, KB-3, KB-6, KB-10, KB-11, KB-14, mục 9 (lát 2, Điều kiện phát hành).
- `docs/features/onboarding/design/README.md`, mục 4.
- Phần "Cho ticket sau" của plan T-044, T-049, T-051, T-052.

## Rủi ro sơ bộ

Trung bình: ngăn xếp quay lại nhiều nhánh. Ở production chỉ mở cờ khi đủ Điều kiện phát hành của spec, trong đó có thi vượt chặng.

## Định nghĩa hoàn thành

- [ ] KB-1: "Tiếp tục" rồi "Học bài 1" là vào câu đầu của bài 1; không màn đăng nhập, xin quyền hay mời mua trên cả luồng.
- [ ] KB-3, KB-10: "Kiểm tra đầu vào" mở bài kiểm tra; thoát thì về màn điểm bắt đầu.
- [ ] KB-11: học chặng được xếp thì chặng trước ghi "Đã vượt" và mở; bắt đầu từ chặng 1 thì lộ trình như người mới; không lúc nào mở bài của chặng đang khóa. Mở lại app không phải làm lại bài kiểm tra.
- [ ] KB-14: tắt `feature_placement_enabled` giữa chừng thì vẫn làm tới hết, lần mở đầu sau chỉ còn một màn.
- [ ] Có trong bản staging, đã thử trên bản release.
