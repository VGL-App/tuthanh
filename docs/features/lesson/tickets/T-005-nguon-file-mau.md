---
id: T-005
title: Nguồn file mẫu cho staging
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-004]
sprint:
plan: features/lesson/plans/T-005-nguon-file-mau-staging.md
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
- File tiếng mẫu cho mọi câu và từ trong JSON của T-004, định dạng `.m4a`, đường dẫn theo thư mục phiên bản, ví dụ `audio/v1/w_nihao.m4a`.
- Ít nhất một hình tự vẽ cho thẻ từ, tạo từ `picture_*.svg` của gói thiết kế, và một từ không có hình.

**Tiếng mẫu chỉ cho staging và test, không vào bản phát hành.** Nguồn tiếng theo thứ tự:

1. Bộ tổng hợp giọng nói có giấy phép mở chạy trên máy dev, ưu tiên Kokoro-82M (Apache 2.0, có giọng tiếng Trung). Plan kiểm giấy phép của cả mô hình lẫn giọng được dùng, có cho đóng file tạo ra vào repo không, và ghi đường dẫn nguồn.
2. Không đạt, hay không xác định được, thì không đóng file tiếng vào repo: bản staging sinh tiếng lúc chạy bằng `TextToSpeech` của máy thử.

Không dùng giọng hệ thống của Apple: điều khoản khả năng cao chỉ cho dùng cá nhân, phi thương mại.

**Không bao gồm:**

- Giọng thật cho bản phát hành, file trên R2, nét chữ (lát 10).
- Phát tiếng (T-006).

## File chính

- `core/assets/` (`AssetsModule`), `core/api-fake/`, `app/src/staging/`.

## Tài liệu cần đọc

- Spec `lesson`, mục 9, đoạn "File mẫu của ticket e"; mục 7.
- ADR-0015; cách làm của `LocallyEnabledFlags` trong `:core:config`.
- `docs/features/lesson/design/handoff/`, các file `picture_*.svg`.
- `docs/ops/from-app.md`.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core chung với dự án mẫu). Tạo file tiếng thì làm ở phiên trên máy dev, vì phải tải và chạy mô hình; mô hình và công cụ không đưa vào repo.

## Định nghĩa hoàn thành

- [ ] Plan có kết quả kiểm giấy phép của mô hình và của giọng, kèm nguồn; file tiếng trong repo có ghi chú nguồn và giấy phép cạnh nó.
- [ ] Tập rỗng thì `RemoteAssets` chạy như cũ; có test kiểm tập rỗng ở production.
- [ ] Mọi đường dẫn file trong JSON mẫu qua được `AssetPath` và có file hay nguồn sinh tiếng, có test.
- [ ] Có ít nhất một từ có hình và một từ không có hình.
- [ ] Bản production không chứa tiếng mẫu hay hình mẫu.
- [ ] Ba lý do lỗi giả lập được, có test.
- [ ] PR ghi đề xuất thay đổi của `:core:assets` về dự án mẫu.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
