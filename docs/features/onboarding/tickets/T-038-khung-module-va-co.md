---
id: T-038
title: Khung module mở đầu, ôn tập và ba cờ
feature: onboarding
spec: features/onboarding/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: S
depends_on: []
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-038: KHUNG MODULE MỞ ĐẦU, ÔN TẬP VÀ BA CỜ

## Mô tả

Tạo hai module rỗng cho phần mở đầu và ôn tập, cùng ba cờ tính năng, để các ticket sau không cùng sửa cấu hình build. Người học chưa thấy gì.

## Phạm vi

- Hai module rỗng, build được: `:feature:onboarding`, `:feature:review`. Khai sẵn phụ thuộc tới module core mà các ticket sau cần.
- Cờ `feature_onboarding_enabled`, `feature_placement_enabled` và cờ của ôn tập (spec `review`, mục 8), mặc định tắt.
- Staging bật sẵn cờ mở đầu và cờ ôn tập. Cờ bài kiểm tra đầu vào chưa bật, bật ở T-053.

**Không bao gồm:**

- Code trong hai module.
- Nối cờ vào điều hướng (T-044, T-053, T-066).

## File chính

- `settings.gradle.kts`, `app/build.gradle.kts`, `build.gradle.kts` của hai module.
- `FeatureFlag` ở `:core:config`, `StagingFeatureFlagsModule` ở `app/src/staging`.
- `docs/remote-config-keys.md`, `docs/remote-config-template.json`.

## Tài liệu cần đọc

- Spec `onboarding`, mục 8; spec `review`, mục 8.
- `docs/ops/remote-config.md`; ticket và plan T-001, làm theo cùng cách.

## Rủi ro sơ bộ

Cao: sửa cấu hình build và `:core:config`. Bản thân thay đổi nhỏ, không đổi hành vi của app.

## Định nghĩa hoàn thành

- [ ] Hai module build được, kiểm tra phụ thuộc module qua.
- [ ] Ba cờ mặc định tắt; staging bật đúng hai cờ nêu trên, có test.
- [ ] Bảng khóa và file mẫu Remote Config có ba cờ.
