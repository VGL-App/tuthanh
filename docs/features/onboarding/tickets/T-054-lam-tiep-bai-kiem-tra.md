---
id: T-054
title: Làm tiếp bài kiểm tra sau khi hệ thống đóng app
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-10, KB-12]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-053]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-054: LÀM TIẾP BÀI KIỂM TRA SAU KHI HỆ THỐNG ĐÓNG APP

## Mô tả

Làm `onboarding` lát 3: hệ thống đóng app giữa bài kiểm tra thì người học mở lại từ danh sách app gần đây và làm tiếp đúng câu đó. Bộ câu không còn thì app nói rõ và cho làm lại.

## Phạm vi

- Giữ trong trạng thái tạm của màn: mã bộ câu, các câu đã trả lời, đáp án đang chọn, kết quả xếp chặng, mã của các lần lưu chưa rõ kết quả.
- Mở lại thì lấy lại đúng bộ câu theo mã, làm tiếp; đang chờ kết quả thì gửi lại được.
- Màn "Bài kiểm tra đã hết hạn" cho `placement_expired`, thay cách xử lý tạm của T-050.
- Tắt hẳn app rồi mở lại từ đầu thì lần làm dở mất, như spec.

**Không bao gồm:**

- Lưu lần làm dở xuống máy: spec không làm.

## File chính

- `feature/onboarding/`

## Tài liệu cần đọc

- Spec `onboarding`, KB-10, KB-12, mục 6 (dữ liệu trên máy, phần c và d) và bảng để lại ở mục 9.
- `docs/features/onboarding/design/README.md`, mục 1 và 2.1, trạng thái hết hạn.
- Phần "Cho ticket sau" của plan T-047, T-050, T-053.

## Rủi ro sơ bộ

Cao: câu trả lời của người học nằm trong trạng thái tạm của hệ thống, và khôi phục sai có thể nộp hai lần hay vào chặng đang khóa; báo dev trước khi duyệt plan.

## Định nghĩa hoàn thành

- [ ] Các tiêu chí của KB-10 và KB-12 về hệ thống đóng app, tắt hẳn app và bộ câu hết hạn đạt.
- [ ] Khôi phục ở màn kết quả vẫn giữ luật xác nhận lại chặng của KB-11.
- [ ] Làm tiếp không ghi lại `placement_started`, không ghi `placement_completed` hai lần.
- [ ] Ảnh màn hết hạn ở bản sáng, bản tối, khung 360 x 640 và chữ 200%; TalkBack tự đọc dòng đầu.
