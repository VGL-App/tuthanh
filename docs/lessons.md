# SỔ BÀI HỌC

Sổ này ghi những điều nhóm và AI học được khi làm việc, và đã làm gì với chúng. Đây là đầu vào của buổi retro sau mỗi phiên tự chạy (auto-run.md, mục 6).

## Cách ghi

- Mỗi bài học một mục, mã `L-NNN` tăng dần. Chỉ thêm mục mới hoặc cập nhật dòng **Trạng thái**, **Áp dụng**, **Kiểm chứng** của mục cũ; không sửa phần mô tả.
- Trạng thái:
  - `proposed`: AI hoặc người vừa ghi, chưa ai quyết định.
  - `accepted`: retro đồng ý làm, chưa làm.
  - `applied`: đã làm, ghi PR ở dòng **Áp dụng**.
  - `verified`: phiên sau cho thấy cải tiến có hiệu quả, ghi bằng chứng ở dòng **Kiểm chứng**.
  - `rejected`: retro quyết định không làm, ghi lý do.
- Loại: `quy trình` (auto-run, docs/CLAUDE.md, mẫu tài liệu), `môi trường` (cloud, CI, script), `quy tắc code` (CLAUDE.md), `plan` (cách viết plan, test), `rủi ro` (thang điểm).
- Phạm vi: `chung` (đúng với mọi app, làm trong repo dự án mẫu trước), `app` (chỉ app này).
- Chỉ người chuyển trạng thái sang `accepted`, `rejected` hay `verified`. AI chỉ ghi `proposed`, và ghi `applied` khi PR cải tiến đã merge.

Bài học `chung` ghi ở app thì được đưa về dự án mẫu qua issue `from-app` (`docs/ops/from-app.md`). Ở dự án mẫu, bài học từ app ghi nguồn là app và số issue. Chiều ngược lại, các app đã tạo trước đó nhận cải tiến của dự án mẫu qua PR đồng bộ dựng bằng `scripts/template-sync.sh` (`docs/ops/to-app.md`, ADR-0030).

## Bài học

<!-- Các bài học ghi dưới dòng này. -->

Bài học trước ngày 2027-01-01 nằm trong sổ bài học của repo dự án mẫu (commit 061fe21).

### L-001. Mở PR trước khi có commit ảnh chuẩn làm CI chạy một lần thừa

- **Ngày, nguồn:** 2027-01-02, RUN-20270102-03, T-010
- **Loại, phạm vi:** quy trình, chung
- **Chuyện gì:** phiên kiểm trên máy mở PR khi ảnh chuẩn mới chưa được commit. Commit ảnh đẩy lên sau đó hủy lần chạy `pr-check` đang dở và bắt đầu lần khác. Từ T-012, ảnh nằm cùng commit code nên không còn lần chạy thừa vì ảnh.
- **Bằng chứng:** PR #22: code ở 988f591, ảnh ở commit riêng 0b541b1, một lần `pr-check` bị hủy giữa chừng. PR #23: ảnh nằm cùng commit code 1d95282.
- **Đề xuất sửa:** `docs/auto-run.md`, bước 7: khi kiểm trên máy, task có ảnh chuẩn mới hay ghi lại thì commit ảnh trước khi mở PR. Không áp cho phiên kiểm bằng CI, vì ở đó ảnh có thể lấy từ artifact của CI.
- **Trạng thái:** proposed

### L-002. Plan chứa nguyên văn một file mà task trước vừa sửa thì làm theo sẽ xóa mất phần mới

- **Ngày, nguồn:** 2027-01-02, RUN-20270102-03, plan T-021 soạn trong lúc phiên chạy
- **Loại, phạm vi:** plan, chung
- **Chuyện gì:** plan T-021 chứa nguyên văn `FeedbackPanelTest.kt`, soạn song song với T-012. Lượt sửa sau rà soát của T-012 thêm một test vào chính file đó, nên làm đúng theo plan T-021 sẽ xóa mất test mới. Phát hiện trước khi duyệt plan.
- **Bằng chứng:** commit 758dee6 (PR #23) thêm test vào `FeedbackPanelTest.kt`; plan T-021 được đưa lên nền mới ở 2d36c71, nhánh `claude/batch-20270102-04`.
- **Đề xuất sửa:** `docs/CLAUDE.md`, phần viết và duyệt plan: plan soạn song song với một phiên đang chạy phải ghép lại và chạy thử trên nhánh chính mới trước khi duyệt; file đã có thì ghi phần thay đổi, không chép nguyên văn cả file.
- **Trạng thái:** proposed
