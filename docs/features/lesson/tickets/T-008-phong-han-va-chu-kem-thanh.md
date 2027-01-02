---
id: T-008
title: Phông chữ Hán và chữ kèm thanh
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-007]
sprint:
plan: features/lesson/plans/T-008-phong-han-va-chu-kem-thanh.md
auto_run:
created: 2027-01-02
---

# T-008: PHÔNG CHỮ HÁN VÀ CHỮ KÈM THANH

## Mô tả

Đóng gói phông chữ Hán và làm các thành phần hiện chữ Hán kèm pinyin, màu thanh và đường thanh. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- Hai file Noto Sans SC 700 và 900, tập con theo ADR-1007, mục 2; script và danh sách chữ nằm trong repo để tạo lại được; giấy phép OFL.
- `Type.kt`: mọi kiểu chữ Hán trỏ đúng 700 hoặc 900, khai báo ngôn ngữ `zh-Hans`, có test kiểm độ đậm.
- Đường thanh 1 tới 5, `ToneWord`, `PinyinText`, `SentenceLine`; pinyin ẩn hay hiện theo tham số.
- Chọn cỡ của `ToneWord` theo thứ tự ở thiết kế, không co chữ tự do.
- **Hệ số cỡ chữ Hán:** các thành phần chữ Hán nhận một hệ số, mặc định 1, mức lớn nhất 1,3. Chưa có màn Cài đặt nên app luôn dùng 1; test chạy cả 1,3.

**Không bao gồm:**

- Màn Cài đặt để đổi hệ số, và màn giấy phép của app.
- Dữ liệu nét chữ (ADR-1007, mục 1; lát 10), chữ chạm được để tra từ (lát 5).

## File chính

- `core/designsystem/` (`Type.kt`, `res/font/`), script tạo tập con trong `scripts/`.

## Tài liệu cần đọc

- ADR-1007, mục 2.
- `docs/features/lesson/design/context/components.md`: mục 2; mục 4, các phần `ToneWord`, `PinyinText`, `SentenceLine`.
- `docs/features/lesson/design/README.md`, mục 6, ý "Cỡ của từ hỏi lớn".
- Spec `lesson`, KB-43.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Phông làm app nặng thêm; plan ghi dung lượng thật của hai file. Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Chạy lại script ra cùng tập chữ; có test kiểm phông chứa mọi chữ của danh sách.
- [ ] Test kiểm độ đậm thật của phông ở từng kiểu chữ Hán.
- [ ] Ở khung 360 x 640, chữ hệ thống 200%, hệ số 1,3: chữ không bị cắt, không đè, pinyin đúng trên chữ của nó.
- [ ] Ca biên 699 dp và 700 dp của `ToneWord` có test.
- [ ] Mỗi thành phần có trang catalog sáng và tối.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
