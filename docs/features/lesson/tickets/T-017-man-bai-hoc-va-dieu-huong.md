---
id: T-017
title: Màn bài học và điều hướng
feature: lesson
spec: features/lesson/spec.md
scenarios: [KB-1, KB-2, KB-11, KB-43]
owner: Nhật
status: backlog
risk: high
size: M
depends_on: [T-012, T-015, T-016, T-021]
sprint:
plan:
auto_run:
created: 2027-01-02
---

# T-017: MÀN BÀI HỌC VÀ ĐIỀU HƯỚNG

## Mô tả

Ghép khung câu hỏi, phần xử lý và màn kết quả thành một màn bài học mở được bằng mã bài.

## Phạm vi

- `LessonScreen` và `LessonRoute`: đang tải, lỗi tải, đang học, kết quả.
- Ba màn của KB-11: chưa tính được điểm kèm "Tải lại bài"; cần cập nhật app, mở trang app trên Google Play, kèm "Thử lại"; không tải được bài.
- Hộp hỏi khi thoát (`AppDialog`), dùng một phần của KB-5. Lát này chưa lưu chỗ dở nên hộp nói thoát thì mất phần đang làm, không nói "đã lưu"; plan ghi chỗ lệch với ảnh.
- Đích điều hướng `@Serializable` và hàm mở rộng `NavGraphBuilder`, trả ra ngoài: về lộ trình, mở bài tiếp theo.
- Giữ câu và lựa chọn khi xoay máy; có mạng lại thì vẫn ở đúng câu.
- Sửa kèm test ở `LessonSounds.rejectBrokenFile()`: câu đã tự phát trọn rồi "Nghe chậm" báo file hỏng, hay người học ở lại sau `stop()` rồi chạm loa gặp file hỏng, thì "Thử lại" không được làm câu tự phát lần nữa (KB-2: tự phát một lần; rà soát PR #28).
- Khung ngang: câu chọn nghĩa đề chữ Hán mở ra chưa thấy lựa chọn nào, chữ Hán bị mép vùng cuộn cắt (`LessonScreen_choose-meaning_turned`). Cho thấy ít nhất một phần của lựa chọn đầu để người học biết còn cuộn được, thêm test chữ 200% xoay ngang cho kiểu đề này (rà soát PR #32).
- Câu hai từ mà chỉ một từ có file tiếng thì loa còn lại ghi rõ là của từ nào (`MeaningInWords`, rà soát PR #32).

**Không bao gồm:**

- Đăng ký vào `AppNavHost`, lối vào từ lộ trình (T-020).
- Các tiêu chí của KB-1 và KB-2 để lại cho lát sau: nét chữ (lát 10), câu hỏi cách đọc (lát 3, 4), mở lại đúng câu sau khi hệ thống đóng app (lát 2), đang ghi âm (lát 7).
- Học tiếp và phần còn lại của KB-5 (lát 2).

## File chính

- `feature/lesson/`: `LessonScreen`, `LessonRoute`, `navigation/`.
- `core/designsystem/`: `AppDialog`.

## Tài liệu cần đọc

- Plan `plans/T-010-thanh-phan-ket-qua-va-tab.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-017.
- Plan `plans/T-012-khung-cau-hoi.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-017.
- Plan `plans/T-021-loa-thieu-file-pinyin.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-017.
- Plan `plans/T-014-chon-nghia.md` và `plans/T-015-bai-hoc-phan-xu-ly.md`, mục 6, phần "Cho ticket sau": các ý ghi cho T-017.
- Spec `lesson`, KB-1, KB-2, KB-5 (phần thoát), KB-11, KB-43 và mục 9.
- `docs/features/lesson/design/context/`: `LessonScreen_loading_light.md`, `LessonScreen_error_light.md`, `LessonScreen_exit-dialog_light.md`; `components.md`, mục 4, phần `AppDialog`, `StateMessage`, `LessonTopBar`.
- `docs/features/lesson/design/README.md`, mục 2.1, 4 và 6.
- ADR-1001, mục 6; ADR-0024.

## Rủi ro sơ bộ

Cao, do điểm chặn 6 (mở trang app trên Google Play) và 7 (`AppDialog` ở module core). Cần gói thiết kế (PR #6) trong nhánh chính trước khi viết plan.

## Định nghĩa hoàn thành

- [ ] Tiêu chí thuộc lát 1 của các kịch bản trên đạt.
- [ ] Test giao diện học trọn một bài giả từ câu đầu tới kết quả.
- [ ] Mở Google Play lỗi (máy không có) thì app không dừng, có test.
- [ ] Screenshot test cùng tên ảnh đang tải và lỗi; thêm hộp thoát, ba màn của KB-11 và khung 360 x 640.
- [ ] CI qua toàn bộ, đã merge vào nhánh chính.
