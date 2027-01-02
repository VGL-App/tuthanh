---
id: T-068
title: SettingGroup, SettingRow và biểu tượng lát 3, 4
feature: review
spec: features/review/spec.md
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

# T-068: SETTINGGROUP, SETTINGROW VÀ BIỂU TƯỢNG LÁT 3, 4

## Mô tả

Thêm vào hệ thống thiết kế dòng dẫn sang màn khác và các biểu tượng mà từ đã lưu, sổ lỗi sai cần. Người học chưa thấy gì mới.

## Phạm vi

- `SettingGroup`, `SettingRow` ở `:core:designsystem`, có trang catalog.
- Biểu tượng `ic_bookmark`, `ic_bookmark_fill`, `ic_chevron_right`, `ic_menu_book`, `ic_inbox`, `ic_mic`. Plan kiểm lại biểu tượng nào đã có rồi thì bỏ ra.

**Không bao gồm:**

- Biểu tượng của lát 1 (T-039); `ic_lightbulb` và `WritingPad` của thẻ viết (T-035, T-076).
- Dùng các thành phần này ở màn (T-070, T-071, T-073).

## File chính

- `core/designsystem/`

## Tài liệu cần đọc

- `docs/features/review/design/README.md`, mục 3, và `docs/features/review/design/context/components.md`.
- `docs/features/lesson/design/context/components.md`, phần `SettingGroup`, `SettingRow`.

## Rủi ro sơ bộ

Cao theo quy định vì đổi module core; việc thật chỉ là thêm mới, không đổi thành phần có sẵn.

## Định nghĩa hoàn thành

- [ ] Hai thành phần đúng số liệu thiết kế, sáng và tối, vùng chạm ít nhất 48 dp, chữ 200% không bị cắt.
- [ ] Mỗi dòng được trình đọc màn hình đọc trọn trong một lần (KB-18), có test.
- [ ] Trang catalog có screenshot test và test vừa khung.
