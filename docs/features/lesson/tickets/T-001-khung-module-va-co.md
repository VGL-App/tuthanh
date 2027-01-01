---
id: T-001
title: Khung module và cờ tính năng
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: S
depends_on: []
sprint:
plan: features/lesson/plans/T-001-khung-module-va-co.md
auto_run:
created: 2027-01-02
---

# T-001: KHUNG MODULE VÀ CỜ TÍNH NĂNG

## Mô tả

Tạo sáu module rỗng và hai cờ tính năng để các ticket sau không cùng sửa cấu hình build. Ticket thuộc lát 0, chưa trọn kịch bản nào; người dùng chưa thấy gì.

## Phạm vi

- Sáu module rỗng, build được: `:core:api`, `:core:api-fake`, `:core:audio`, `:core:exercise`, `:feature:path`, `:feature:lesson`.
- `:app` phụ thuộc `:core:api-fake` chỉ ở staging (`stagingImplementation`); production không có module này.
- Khai sẵn mọi phụ thuộc giữa các module của lát 0 và 1, để ticket sau không sửa `build.gradle.kts`. Hai dòng `:feature:*` ghi phần ngoài các core plugin `template.android.feature` đã thêm:

  | Module | Phụ thuộc |
  | --- | --- |
  | `:app` | `:core:api`, `:feature:path`, `:feature:lesson`; thêm `:core:api-fake` ở staging |
  | `:core:api` | `:core:assets` (kiểm `AssetPath`), `:core:logging` |
  | `:core:audio` | `:core:logging` |
  | `:core:exercise` | `:core:api`, `:core:audio`, `:core:assets`, `:core:designsystem`, `:core:data`, `:core:logging` |
  | `:core:api-fake` | `:core:api`, `:core:assets`, `:core:network` |
  | `:feature:path` | `:core:api`, `:core:network` |
  | `:feature:lesson` | `:core:api`, `:core:network`, `:core:exercise`, `:core:audio` |

- `:core:api` áp dụng plugin serialization của Kotlin.
- Hai cờ `feature_path_enabled` và `feature_lesson_enabled`, mặc định tắt, staging bật sẵn.

**Không bao gồm:**

- Code bên trong các module (T-003 tới T-006, T-011, T-015, T-018).
- Nối cờ vào điều hướng (T-020).
- `feature_tone_feedback_enabled` (lát 8).

## File chính

- `settings.gradle.kts`, `app/build.gradle.kts`, `build.gradle.kts` của sáu module.
- `FeatureFlag` ở `:core:config`, `StagingFeatureFlagsModule` ở `app/src/staging`.
- `docs/remote-config-keys.md`, `docs/remote-config-template.json`.

## Tài liệu cần đọc

- ADR-1001, mục 2; spec `lesson`, mục 8; spec `path`, mục 8.
- `CLAUDE.md`, mục Cấu trúc module; `docs/ops/remote-config.md`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core, cấu hình build).

## Định nghĩa hoàn thành

- [ ] Sáu module có trong build, phụ thuộc đúng bảng trên, `checkModuleDependencies` qua.
- [ ] Production không phụ thuộc `:core:api-fake`, có cách kiểm tự động.
- [ ] Hai cờ tắt ở mặc định, bật ở staging, có test; danh sách khóa Remote Config khớp code.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
