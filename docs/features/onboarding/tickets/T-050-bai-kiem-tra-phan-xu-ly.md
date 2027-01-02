---
id: T-050
title: Bài kiểm tra đầu vào, phần xử lý
feature: onboarding
spec: features/onboarding/spec.md
scenarios: [KB-6, KB-8, KB-9, KB-10, KB-11, KB-12]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-045, T-047]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-050: BÀI KIỂM TRA ĐẦU VÀO, PHẦN XỬ LÝ

## Mô tả

Làm toàn bộ phần xử lý của bài kiểm tra: tải, làm, thoát, nộp, nhận chặng được xếp và chọn học từ đâu. Giao diện ở T-051 và T-052.

## Phạm vi

- Tải bộ câu và mọi file trước khi vào câu 1; thử lại chỉ tải phần còn thiếu; lỗi kết nối thì tự tải lại một lần sau khi thông báo mất mạng đóng.
- Thoát: hỏi lại khi đã qua ít nhất một câu; không gửi gì.
- Nộp bài, "Gửi lại" đúng bài đó, tự gửi lại một lần sau khi thông báo mất mạng đóng.
- Chọn chặng được xếp hay bắt đầu từ chặng 1. Còn lần lưu chưa rõ kết quả thì xác nhận lại chặng với máy chủ trước khi vào bài; giữ đủ danh sách `supersedes`.
- Người học đã có tiến độ thì về trang Học, không qua màn kết quả.
- `placement_expired` tạm xử như `incomplete_placement`: "Chưa xếp được chặng" với nút "Làm lại bài kiểm tra", không hỏi lại khi rời màn.
- Hộp "Bỏ bài kiểm tra này?" (KB-12): hỏi khi đóng hay quay lại ở màn chờ xếp chặng, và khi đóng, quay lại hay bấm "Học từ bài 1" ở màn "Chưa xếp được chặng" mà bài còn gửi lại được. Xác nhận thì gọi lời gọi b, `supersedes` có `placementId` đang chờ, và bỏ qua kết quả xếp chặng về sau, trong lúc lưu không đóng được hộp; lưu lỗi thì sang "Chưa xếp được chặng", bài vừa làm vẫn gửi lại được.
- Sự kiện `placement_started`, `placement_exited`, `placement_completed`; giá trị `placement`, `placement_from_start` của `onboarding_completed`.

**Không bao gồm:**

- Giao diện (T-051, T-052), nối vào vỏ app (T-053).
- Làm tiếp sau khi hệ thống đóng app, màn "Bài kiểm tra đã hết hạn" (T-054).

## File chính

- `feature/onboarding/`: ViewModel và trạng thái của bài kiểm tra.

## Tài liệu cần đọc

- Spec `onboarding`, KB-6, KB-8 tới KB-12, mục 6 (phần b, c, d, lỗi riêng, sự kiện) và bảng để lại ở mục 9.
- Phần "Cho ticket sau" của plan T-015, T-045, T-047.

## Rủi ro sơ bộ

Cao: quyết định chỗ học của người học, thêm ba sự kiện phân tích; báo dev trước khi duyệt plan. Khó nhất là xác nhận lại chặng khi mất câu trả lời: làm sai thì app mở bài của chặng đang khóa. Plan ước số test; gần 80 thì tách phần nộp bài thành ticket riêng.

## Định nghĩa hoàn thành

- [ ] Tiêu chí của KB-8 tới KB-12 đạt ở phần xử lý, trừ các ý của T-054.
- [ ] Các trường hợp đặc biệt của KB-11 về đã có tiến độ, quay lại, không lưu được và xác nhận lại chặng, mỗi ý có test.
- [ ] Chạm "Kiểm tra đầu vào" lần đầu tạo khách đúng một lần (KB-6).
- [ ] Xoay máy, mất mạng giữa bài: giữ đúng câu, đáp án đang chọn và hộp đang mở.
- [ ] Sự kiện ghi đúng số lần ở mục 6, không kèm mã người học hay câu trả lời; log cũng vậy.
