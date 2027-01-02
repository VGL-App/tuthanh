---
id: T-011
title: Module core:exercise, xử lý lượt học
feature: lesson
spec: features/lesson/spec.md
scenarios: []
owner: Nhật
status: on-staging
risk: high
size: M
depends_on: [T-003]
sprint:
plan: features/lesson/plans/T-011-xu-ly-luot-hoc.md
auto_run:
created: 2027-01-02
---

# T-011: `:CORE:EXERCISE`: XỬ LÝ LƯỢT HỌC

## Mô tả

Làm phần tính toán của một lượt học, không có giao diện, để bài học và sau này thi vượt dùng chung. Ticket thuộc lát 0, chưa trọn kịch bản nào.

## Phạm vi

- Thứ tự câu, câu hiện tại, số câu trên thanh tiến độ sau khi trừ câu bị bỏ.
- Trả lời, sai lần đầu thì làm lại và đổi thứ tự lựa chọn; câu hai lựa chọn không có làm lại; điểm lấy theo lần đầu.
- Tính điểm và ngưỡng 80%, cách làm tròn không đẩy 79,9% thành 80%.
- Lúc chốt bài; danh sách `omitted` kèm lý do; chọn màn theo bảng của KB-11 khi mọi câu tính điểm bị bỏ.
- Dựng kết quả gửi: mọi lần trả lời, `exerciseCount`, mã chống gửi trùng giữ nguyên khi gửi lại.
- Tải trước file của bài qua `RemoteAssets`, tối đa 10 giây rồi vào bài; file thiếu tải tiếp ở câu dùng nó, thử lại một lần rồi cho bỏ qua câu. Phân biệt lỗi kết nối với lỗi khác.
- "Tải lại bài" (KB-11, KB-36): chỉ tải các file còn thiếu; file về được thì chỉ đưa các câu thiếu file đó vào lượt và bỏ chúng khỏi `omitted`, câu đã xong và câu bị bỏ vì lý do khác giữ nguyên. Vẫn thiếu thì ở lại màn đó.

**Không bao gồm:**

- Giao diện (T-012, T-021), ViewModel và lời gọi máy chủ (T-015).
- Lưu chỗ dở, hàng chờ gửi lại (lát 2), vòng ôn câu sai (lát 5), phần kiểu đề (lát 6), câu nói (lát 7), nét chữ (lát 10).

## File chính

- `core/exercise/`.

## Tài liệu cần đọc

- Spec `lesson`, KB-1, KB-2, KB-4, KB-11, KB-36, KB-37 và bảng "Tiêu chí của lát 1 để lại cho lát sau" ở mục 9.
- `docs/research/lesson-contract.md`, mục 5.

## Rủi ro sơ bộ

Cao, do điểm chặn 7 (module core). Luật chốt bài và tính điểm dễ sai ở ca biên, nên phần này là Kotlin thuần và có bảng test.

## Định nghĩa hoàn thành

- [ ] Có test cho từng luật trên, gồm 80%, 79,9%, câu cuối bị bỏ, mọi câu bị bỏ theo đủ ba lý do và thứ tự ưu tiên.
- [ ] Test "Tải lại bài": tải được hết, tải được một phần, vẫn thiếu hết; chỉ câu thiếu được đưa vào lượt.
- [ ] Kết quả gửi khớp mẫu JSON của hợp đồng.
- [ ] Test tải file dùng thời gian ảo, không chờ thật.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
