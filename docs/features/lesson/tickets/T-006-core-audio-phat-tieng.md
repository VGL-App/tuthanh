---
id: T-006
title: Module core:audio, phát tiếng
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-001]
sprint:
plan: features/lesson/plans/T-006-core-audio-phat-tieng.md
auto_run:
created: 2027-01-02
---

# T-006: `:CORE:AUDIO`: PHÁT TIẾNG

## Mô tả

Làm bộ phát tiếng dùng chung cho mọi câu hỏi, có nghe chậm. Ticket thuộc lát 0, chưa trọn kịch bản nào: nó làm phần xử lý cho các tiêu chí về tiếng của KB-2.

## Phạm vi

- Phát một `File` ở tốc độ thường hoặc 0,7 lần, giữ cao độ.
- Trạng thái phát là một luồng mà giao diện theo dõi được: đang phát file nào, xong, lỗi.
- Phát tiếng mới thì tiếng cũ dừng. Có cuộc gọi, app khác phát tiếng (theo KB-2) hay app vào nền thì dừng, không tự phát tiếp; phát lại thì từ đầu.
- Lớp giả cho test của module khác.

**Không bao gồm:**

- Tải file (đã có `RemoteAssets`), nút loa (T-009), tự phát khi vào câu (T-021).
- Ghi âm và quyền micro (lát 7).

## File chính

- `core/audio/`.

## Tài liệu cần đọc

- Spec `lesson`, KB-2, các tiêu chí về nghe chậm và tiếng dừng.
- ADR-0019 (ghi log).

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). `MediaPlayer` kèm `PlaybackParams` có thể đủ, không cần thư viện mới; plan chốt. Giữ cao độ và dừng khi có cuộc gọi chỉ kiểm chắc được trên máy thật.

## Định nghĩa hoàn thành

- [ ] Test cho phát, phát chậm, phát đè, mất quyền phát tiếng, vào nền, file hỏng.
- [ ] Không thêm quyền truy cập.
- [ ] Plan có các bước kiểm tay cho giọng khi nghe chậm và khi có cuộc gọi.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
