---
id: T-005
title: Nguồn file mẫu cho staging
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: backlog
risk: high
size: S
depends_on: [T-004]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-005: NGUỒN FILE MẪU CHO STAGING

## Mô tả

Cho bản staging đọc tiếng và hình mẫu đóng sẵn qua đúng `RemoteAssets`, không cần đưa lên R2. Ticket thuộc lát 0, chưa trọn kịch bản nào. Sau ticket này bài mẫu có tiếng thật để phát.

## Phạm vi

- `:core:assets` có interface nguồn file trên máy (tên đề xuất `LocalAssetSource`) và tập `@Multibinds` mặc định rỗng; `AssetsModule` hỏi các nguồn trong tập trước, không có thì tải từ R2 như cũ.
- `:core:api-fake` có lớp đọc file đóng sẵn theo `AssetPath`, giả lập được `Unavailable` với lý do `NETWORK`, `NOT_FOUND`, `OTHER` cho từng đường dẫn; `NETWORK` cũng báo tới `NetworkFailureReporter`.
- Hilt module ở `app/src/staging` thêm lớp đó vào tập bằng `@IntoSet`.
- File tiếng mẫu cho mọi câu và từ trong JSON của T-004, định dạng `.m4a`, tạo bằng giọng hệ thống trên máy dev.

**Tiếng mẫu chỉ cho staging và test, không vào bản phát hành.** Khi viết plan phải kiểm điều khoản sử dụng giọng hệ thống của Apple: có được tạo file và đóng vào repo không. Kết quả kiểm ghi vào plan kèm đường dẫn nguồn. Không được phép, hay không xác định được, thì không đóng file vào repo; bản staging sinh tiếng lúc chạy bằng `TextToSpeech` của máy thử, và cỡ ticket phải ước lại.

**Không bao gồm:**

- Giọng thật cho bản phát hành, file trên R2, nét chữ (lát 10).
- Phát tiếng (T-006).

## File chính

- `core/assets/` (`AssetsModule`), `core/api-fake/`, `app/src/staging/`.

## Tài liệu cần đọc

- Spec `lesson`, mục 9, đoạn "File mẫu của ticket e"; mục 7.
- ADR-0015; cách làm của `LocallyEnabledFlags` trong `:core:config`.
- `docs/ops/from-app.md`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core chung với dự án mẫu). Nếu tạo file thì phải làm ở phiên trên máy dev có giọng tiếng Trung, phiên cloud không làm được.

## Định nghĩa hoàn thành

- [ ] Plan có kết quả kiểm điều khoản giọng hệ thống của Apple.
- [ ] Tập rỗng thì `RemoteAssets` chạy như cũ; có test kiểm tập rỗng ở production.
- [ ] Mọi đường dẫn file trong JSON mẫu đều có file hay nguồn sinh tiếng, có test.
- [ ] Ba lý do lỗi giả lập được, có test.
- [ ] PR ghi đề xuất thay đổi của `:core:assets` về dự án mẫu.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
