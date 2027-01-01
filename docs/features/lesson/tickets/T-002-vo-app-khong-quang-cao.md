---
id: T-002
title: Vỏ app không quảng cáo
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: []
sprint:
plan: features/lesson/plans/T-002-vo-app-khong-quang-cao.md
auto_run:
created: 2027-01-02
---

# T-002: VỎ APP KHÔNG QUẢNG CÁO

## Mô tả

Đưa vỏ app về đúng ADR-1006: không khởi động quảng cáo, không hỏi đồng ý, không có AppsFlyer. Ticket thuộc lát 0, chưa trọn kịch bản nào. Người dùng mở app không còn gặp hộp thoại đồng ý.

## Phạm vi

- Vỏ app không gọi `ads.start`, `ads.gatherConsent`; gỡ `PrivacyOptionsButton` khỏi `SampleScreen`; `AdFreeModule` luôn trả "không quảng cáo" (ADR-1006, mục 1).
- Gỡ các thành phần tự chạy và bốn quyền mã quảng cáo ở manifest của `:app` (mục 3); tắt phần quảng cáo của Firebase Analytics (mục 4).
- Bỏ thư viện `com.appsflyer`, giữ khung và dùng bản không gửi gì (mục 5).
- `:app` tự khai báo `dataExtractionRules` và `fullBackupContent`, loại mọi dữ liệu (ADR-1003, mục 2).
- Sửa và thêm test theo bảng ở ADR-1006, mục 9.
- Gỡ kịch bản máy `T-024-mo-app-tu-choi-dong-y.txt` của dự án mẫu: nó kiểm hộp thoại đồng ý không còn nữa, và mã của nó sẽ trùng khi app đánh số tới T-024. Thay bằng một kịch bản mang mã T-002: mở app mới cài, không có hộp thoại đồng ý, tới màn chính. `scripts/device-scenario.py` đọc mọi file trong `deviceScenarios/`, không gọi tên file này; plan tìm lại mọi chỗ dẫn trước khi gỡ.

**Không bao gồm:**

- Ghi lại ảnh chuẩn đã có: trong lát 0 chỉ T-007 được làm việc này.
- Ad gallery ở staging, giữ nguyên (ADR-1006, mục 2).
- Gỡ module `:core:ads`, sửa `scripts/release.sh`, khai báo Play Console (ADR-1006, mục 6 và 7).

## File chính

- `TemplateApplication`, `MainActivity`, `AdFreeModule`, manifest và luật sao lưu của `:app`.
- `:core:analytics`, `gradle/libs.versions.toml`, `SampleScreen`.
- `MergedManifestTest`, `AppsFlyerSdkUseTest`, `AdFreeModuleTest`, `app/src/deviceScenarios/`.

## Tài liệu cần đọc

- ADR-1006, mục 1 tới 5 và 9; ADR-1003, mục 2.
- `docs/ops/test-sessions.md`, phần kịch bản máy.

## Rủi ro sơ bộ

Cao, do điểm chặn 1, 4, 5 và 7. Plan phải nêu rõ `gradle/libs.versions.toml`, vì file này nằm trong danh sách không được sửa nếu plan không nêu. T-020 chờ ticket này, vì cả hai đổi vỏ app; các ticket khác không chờ.

## Định nghĩa hoàn thành

- [ ] Mọi test ở ADR-1006, mục 9, đã đổi hay thêm và qua.
- [ ] Không file nào import `com.appsflyer`; `app/src/main` không gọi UMP hay khởi động SDK quảng cáo.
- [ ] Luật sao lưu là của `:app`, có test.
- [ ] Không còn file nào mang mã T-024 trong `app/src/deviceScenarios/`.
- [ ] CI qua toàn bộ, đã merge; bản staging mở không có hộp thoại đồng ý.
