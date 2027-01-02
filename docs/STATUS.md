# TIẾN ĐỘ DỰ ÁN

<!-- Sinh bởi scripts/status.py từ trạng thái trong các tài liệu. Không sửa tay: sửa tài liệu gốc rồi chạy lại script (docs/CLAUDE.md, mục Trang tiến độ). -->

## 1. Đang chờ người

- Plan `draft` chờ duyệt: [T-013-the-tu-va-the-cau.md](features/lesson/plans/T-013-the-tu-va-the-cau.md)
- Plan `draft` chờ duyệt: [T-016-man-ket-qua-bai.md](features/lesson/plans/T-016-man-ket-qua-bai.md)
- Plan `draft` chờ duyệt: [T-022-dung-sai.md](features/lesson/plans/T-022-dung-sai.md)
- Bài học `proposed` chờ retro: L-001 (Mở PR trước khi có commit ảnh chuẩn làm CI chạy một lần thừa)
- Bài học `proposed` chờ retro: L-002 (Plan chứa nguyên văn một file mà task trước vừa sửa thì làm theo sẽ xóa mất phần mới)
- Bài học `proposed` chờ retro: L-003 (Công cụ so ảnh thiết kế không đọc được ảnh chuẩn nằm ở module core)

## 2. Yêu cầu

| Yêu cầu | Ngày | Feature | Trạng thái | Ticket xong |
| --- | --- | --- | --- | --- |
| Bài học, chấm phát âm và kết quả bài ([2027-01-01-bai-hoc.md](features/lesson/requests/2027-01-01-bai-hoc.md)) | 2027-01-01 | lesson | `specified` đã có spec | 15/31 |
| Lần mở đầu ([2027-01-02-mo-dau.md](features/onboarding/requests/2027-01-02-mo-dau.md)) | 2027-01-02 | onboarding | `specified` đã có spec | 0/19 |
| Lộ trình và thi vượt chặng ([2027-01-01-lo-trinh.md](features/path/requests/2027-01-01-lo-trinh.md)) | 2027-01-01 | path | `specified` đã có spec | 2/6 |
| Ôn tập, sổ lỗi sai, từ đã lưu ([2027-01-02-on-tap.md](features/review/requests/2027-01-02-on-tap.md)) | 2027-01-02 | review | `specified` đã có spec | 0/21 |

## 3. Feature

### ads

Spec: [spec.md](features/ads/spec.md) `confirmed`. Ticket: chưa có.

Phản hồi: chưa có.

### lesson

Spec: [spec.md](features/lesson/spec.md) `confirmed`. Ticket: 16 `backlog`, 15 `on-staging`.

| Ticket | Tên | Trạng thái | Plan | Ước tính token | Phiên chạy |
| --- | --- | --- | --- | --- | --- |
| [T-001](features/lesson/tickets/T-001-khung-module-va-co.md) | Khung module và cờ tính năng | `on-staging` | `done` (bản 1) | 5M | RUN-20270102-01 |
| [T-002](features/lesson/tickets/T-002-vo-app-khong-quang-cao.md) | Vỏ app không quảng cáo | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-01 |
| [T-003](features/lesson/tickets/T-003-core-api-model-doc-json.md) | Module core:api, model, interface và đọc JSON | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-02 |
| [T-004](features/lesson/tickets/T-004-may-chu-gia-va-json-mau.md) | Module core:api-fake, máy chủ giả và JSON mẫu | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-02 |
| [T-005](features/lesson/tickets/T-005-nguon-file-mau.md) | Nguồn file mẫu cho staging | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-03 |
| [T-006](features/lesson/tickets/T-006-core-audio-phat-tieng.md) | Module core:audio, phát tiếng | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-02 |
| [T-007](features/lesson/tickets/T-007-token-nut-bieu-tuong.md) | Token, nút và biểu tượng | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-01 |
| [T-008](features/lesson/tickets/T-008-phong-han-va-chu-kem-thanh.md) | Phông chữ Hán và chữ kèm thanh | `on-staging` | `done` (bản 2) | 15M | RUN-20270102-02 |
| [T-009](features/lesson/tickets/T-009-thanh-phan-cau-hoi.md) | Thành phần của màn câu hỏi | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-03 |
| [T-010](features/lesson/tickets/T-010-thanh-phan-ket-qua-va-tab.md) | Thành phần kết quả, trạng thái và thanh tab | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-03 |
| [T-011](features/lesson/tickets/T-011-exercise-xu-ly-luot-hoc.md) | Module core:exercise, xử lý lượt học | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-03 |
| [T-012](features/lesson/tickets/T-012-exercise-khung-cau-hoi.md) | Module core:exercise, khung câu hỏi | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-03 |
| [T-013](features/lesson/tickets/T-013-the-tu-va-the-cau.md) | Thẻ từ và thẻ câu | `backlog` | `draft` (bản 1) | 15M | - |
| [T-014](features/lesson/tickets/T-014-chon-nghia.md) | Chọn nghĩa | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-05 |
| [T-015](features/lesson/tickets/T-015-bai-hoc-phan-xu-ly.md) | Bài học, phần xử lý | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-06 |
| [T-016](features/lesson/tickets/T-016-man-ket-qua-bai.md) | Màn kết quả bài | `backlog` | `draft` (bản 1) | 15M | - |
| [T-017](features/lesson/tickets/T-017-man-bai-hoc-va-dieu-huong.md) | Màn bài học và điều hướng | `backlog` | chưa có | - | - |
| [T-020](features/lesson/tickets/T-020-khung-tab-noi-lo-trinh-voi-bai.md) | Khung bốn tab, nối lộ trình với bài học | `backlog` | chưa có | - | - |
| [T-021](features/lesson/tickets/T-021-exercise-loa-thieu-file-pinyin.md) | Module core:exercise, loa, thiếu file và công tắc Pinyin | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-04 |
| [T-022](features/lesson/tickets/T-022-dung-sai.md) | Đúng sai | `backlog` | `draft` (bản 1) | 15M | - |
| [T-027](features/lesson/tickets/T-027-luu-cho-do-va-hang-cho-ket-qua.md) | Lưu chỗ dở, hàng chờ kết quả | `backlog` | chưa có | - | - |
| [T-028](features/lesson/tickets/T-028-dang-chon-xep-va-the-ngu-phap.md) | Các dạng chọn, xếp còn lại và thẻ ngữ pháp | `backlog` | chưa có | - | - |
| [T-029](features/lesson/tickets/T-029-ban-phim-pinyin.md) | Bàn phím pinyin | `backlog` | chưa có | - | - |
| [T-030](features/lesson/tickets/T-030-tra-tu-bao-loi-on-cau-sai.md) | Tra từ, báo lỗi câu, vòng ôn câu sai | `backlog` | chưa có | - | - |
| [T-031](features/lesson/tickets/T-031-phan-kieu-de.md) | Phần làm như đề thi | `backlog` | chưa có | - | - |
| [T-032](features/lesson/tickets/T-032-ghi-am-va-cau-noi.md) | Quyền micro, ghi âm, câu nói | `backlog` | chưa có | - | - |
| [T-033](features/lesson/tickets/T-033-loi-cham-het-luot-bo-cau-noi.md) | Lỗi chấm, hết lượt, bỏ câu nói, phản hồi thanh | `backlog` | chưa có | - | - |
| [T-034](features/lesson/tickets/T-034-dong-vai-hoi-thoai.md) | Đóng vai hội thoại | `backlog` | chưa có | - | - |
| [T-035](features/lesson/tickets/T-035-viet-chu-han.md) | Viết chữ Hán | `backlog` | chưa có | - | - |
| [T-036](features/lesson/tickets/T-036-chuoi-ngay-dang-nhap-nhac-hoc.md) | Chuỗi ngày, mời đăng nhập, mời nhắc học | `backlog` | chưa có | - | - |
| [T-037](features/lesson/tickets/T-037-hop-thoai-va-sua-khung-cau-hoi.md) | Hộp thoại và ba chỗ sửa ở khung câu hỏi | `backlog` | chưa có | - | - |

Phản hồi: chưa có.

### loading

Spec: [spec.md](features/loading/spec.md) `confirmed`. Ticket: chưa có.

Phản hồi: chưa có.

### network

Spec: [spec.md](features/network/spec.md) `confirmed`. Ticket: chưa có.

Phản hồi: chưa có.

### onboarding

Spec: [spec.md](features/onboarding/spec.md) `confirmed`. Ticket: 19 `backlog`.

| Ticket | Tên | Trạng thái | Plan | Ước tính token | Phiên chạy |
| --- | --- | --- | --- | --- | --- |
| [T-038](features/onboarding/tickets/T-038-khung-module-va-co.md) | Khung module mở đầu, ôn tập và ba cờ | `backlog` | chưa có | - | - |
| [T-039](features/onboarding/tickets/T-039-factrow-nut-dang-xu-ly-bieu-tuong.md) | FactRow, nút đang xử lý và biểu tượng | `backlog` | chưa có | - | - |
| [T-040](features/onboarding/tickets/T-040-loi-goi-mo-dau-va-may-chu-gia.md) | Lời gọi mở đầu và máy chủ giả cho người mới | `backlog` | chưa có | - | - |
| [T-041](features/onboarding/tickets/T-041-quyet-dinh-vao-phan-mo-dau.md) | Quyết định khi nào vào phần mở đầu | `backlog` | chưa có | - | - |
| [T-042](features/onboarding/tickets/T-042-loading-cho-cau-hinh.md) | Màn loading chờ cấu hình ở lần mở đầu | `backlog` | chưa có | - | - |
| [T-043](features/onboarding/tickets/T-043-man-muc-tieu.md) | Màn mục tiêu mỗi ngày | `backlog` | chưa có | - | - |
| [T-044](features/onboarding/tickets/T-044-noi-mo-dau-vao-app.md) | Nối phần mở đầu vào app | `backlog` | chưa có | - | - |
| [T-045](features/onboarding/tickets/T-045-model-bai-kiem-tra.md) | Model và lời gọi của bài kiểm tra đầu vào | `backlog` | chưa có | - | - |
| [T-046](features/onboarding/tickets/T-046-may-chu-gia-bai-kiem-tra.md) | Máy chủ giả cho bài kiểm tra đầu vào | `backlog` | chưa có | - | - |
| [T-047](features/onboarding/tickets/T-047-exercise-cach-chay-bai-kiem-tra.md) | Cách chạy bài kiểm tra đầu vào | `backlog` | chưa có | - | - |
| [T-048](features/onboarding/tickets/T-048-khung-cau-hoi-bai-kiem-tra.md) | Khung câu hỏi của bài kiểm tra đầu vào | `backlog` | chưa có | - | - |
| [T-049](features/onboarding/tickets/T-049-man-diem-bat-dau.md) | Màn điểm bắt đầu | `backlog` | chưa có | - | - |
| [T-050](features/onboarding/tickets/T-050-bai-kiem-tra-phan-xu-ly.md) | Bài kiểm tra đầu vào, phần xử lý | `backlog` | chưa có | - | - |
| [T-051](features/onboarding/tickets/T-051-man-lam-bai-kiem-tra.md) | Màn làm bài kiểm tra đầu vào | `backlog` | chưa có | - | - |
| [T-052](features/onboarding/tickets/T-052-man-ket-qua-xep-chang.md) | Màn kết quả xếp chặng | `backlog` | chưa có | - | - |
| [T-053](features/onboarding/tickets/T-053-noi-bai-kiem-tra-vao-app.md) | Nối bài kiểm tra đầu vào vào app | `backlog` | chưa có | - | - |
| [T-054](features/onboarding/tickets/T-054-lam-tiep-bai-kiem-tra.md) | Làm tiếp bài kiểm tra sau khi hệ thống đóng app | `backlog` | chưa có | - | - |
| [T-055](features/onboarding/tickets/T-055-du-lieu-doi-muc-tieu-va-gop-khach.md) | Dữ liệu đổi mục tiêu và gộp khách | `backlog` | chưa có | - | - |
| [T-056](features/onboarding/tickets/T-056-dang-nhap-va-mo-dau-lai.md) | Đăng nhập ở màn đầu và mở đầu lại | `backlog` | chưa có | - | - |

Phản hồi: chưa có.

### path

Spec: [spec.md](features/path/spec.md) `confirmed`. Ticket: 4 `backlog`, 2 `on-staging`.

| Ticket | Tên | Trạng thái | Plan | Ước tính token | Phiên chạy |
| --- | --- | --- | --- | --- | --- |
| [T-018](features/path/tickets/T-018-lo-trinh-phan-xu-ly.md) | Lộ trình, phần xử lý | `on-staging` | `done` (bản 1) | 5M | RUN-20270102-02 |
| [T-019](features/path/tickets/T-019-man-lo-trinh.md) | Màn lộ trình | `on-staging` | `done` (bản 1) | 15M | RUN-20270102-04 |
| [T-023](features/path/tickets/T-023-bang-ly-do-khoa.md) | Bảng lý do khóa và bài đang dở | `backlog` | chưa có | - | - |
| [T-024](features/path/tickets/T-024-the-tu-den-han.md) | Thẻ từ đến hạn ôn trên lộ trình | `backlog` | chưa có | - | - |
| [T-025](features/path/tickets/T-025-khoa-vi-goi.md) | Khóa vì gói trả phí trên lộ trình | `backlog` | chưa có | - | - |
| [T-026](features/path/tickets/T-026-thi-vuot-chang.md) | Thi vượt chặng | `backlog` | chưa có | - | - |

Phản hồi: chưa có.

### review

Spec: [spec.md](features/review/spec.md) `confirmed`. Ticket: 21 `backlog`.

| Ticket | Tên | Trạng thái | Plan | Ước tính token | Phiên chạy |
| --- | --- | --- | --- | --- | --- |
| [T-057](features/review/tickets/T-057-skills-lo-trinh-va-ket-qua-bai.md) | Thêm skills vào lời gọi lộ trình và kết quả bài | `backlog` | chưa có | - | - |
| [T-058](features/review/tickets/T-058-model-json-on-tap.md) | Model và JSON ba lời gọi ôn tập | `backlog` | chưa có | - | - |
| [T-059](features/review/tickets/T-059-may-chu-gia-on-tap.md) | Máy chủ giả cho ôn tập | `backlog` | chưa có | - | - |
| [T-060](features/review/tickets/T-060-gui-ket-qua-on.md) | Gửi kết quả ôn và trạng thái gửi | `backlog` | chưa có | - | - |
| [T-061](features/review/tickets/T-061-luot-on-phan-xu-ly.md) | Lượt ôn, phần xử lý | `backlog` | chưa có | - | - |
| [T-062](features/review/tickets/T-062-trang-on-tap-phan-xu-ly.md) | Trang Ôn tập, phần xử lý | `backlog` | chưa có | - | - |
| [T-063](features/review/tickets/T-063-trang-on-tap-giao-dien.md) | Trang Ôn tập, giao diện | `backlog` | chưa có | - | - |
| [T-064](features/review/tickets/T-064-the-nghia-va-the-cach-doc.md) | Thẻ nghĩa, thẻ cách đọc, hộp dừng ôn | `backlog` | chưa có | - | - |
| [T-065](features/review/tickets/T-065-man-ket-qua-luot-on.md) | Màn kết quả lượt ôn | `backlog` | chưa có | - | - |
| [T-066](features/review/tickets/T-066-mo-tab-on-tap.md) | Mở tab Ôn tập trong app | `backlog` | chưa có | - | - |
| [T-067](features/review/tickets/T-067-giu-ket-qua-tu-gui-lai.md) | Giữ kết quả ôn trên máy, tự gửi lại | `backlog` | chưa có | - | - |
| [T-068](features/review/tickets/T-068-dong-cai-dat-va-bieu-tuong.md) | SettingGroup, SettingRow và biểu tượng lát 3, 4 | `backlog` | chưa có | - | - |
| [T-069](features/review/tickets/T-069-tu-da-luu-du-lieu.md) | Từ đã lưu, phần dữ liệu | `backlog` | chưa có | - | - |
| [T-070](features/review/tickets/T-070-man-tu-da-luu.md) | Màn từ đã lưu | `backlog` | chưa có | - | - |
| [T-071](features/review/tickets/T-071-on-tu-da-luu.md) | Ôn từ đã lưu và lối vào | `backlog` | chưa có | - | - |
| [T-072](features/review/tickets/T-072-so-loi-sai-du-lieu.md) | Sổ lỗi sai, phần dữ liệu | `backlog` | chưa có | - | - |
| [T-073](features/review/tickets/T-073-man-so-loi-sai.md) | Màn sổ lỗi sai và lối vào | `backlog` | chưa có | - | - |
| [T-074](features/review/tickets/T-074-luyen-lai-phan-xu-ly.md) | Luyện lại câu sai, phần xử lý | `backlog` | chưa có | - | - |
| [T-075](features/review/tickets/T-075-man-luyen-lai.md) | Màn luyện lại và màn luyện xong | `backlog` | chưa có | - | - |
| [T-076](features/review/tickets/T-076-the-hoi-cach-viet.md) | Thẻ hỏi cách viết | `backlog` | chưa có | - | - |
| [T-077](features/review/tickets/T-077-luyen-lai-cau-noi-cau-viet.md) | Luyện lại câu nói và câu viết | `backlog` | chưa có | - | - |

Phản hồi: chưa có.

## 4. Phiên tự chạy

| Phiên | Trạng thái | Bắt đầu | Ticket | Bản staging |
| --- | --- | --- | --- | --- |
| [RUN-20270102-06](runs/RUN-20270102-06.md) | `finished` | 2027-01-02 12:08 UTC | T-015 | 0.1.0-staging.7 (7) |
| [RUN-20270102-05](runs/RUN-20270102-05.md) | `finished` | 2027-01-02 09:35 UTC | T-014 | 0.1.0-staging.6 (6) |
| [RUN-20270102-04](runs/RUN-20270102-04.md) | `finished` | 2027-01-02 05:58 UTC | T-021, T-019 | 0.1.0-staging.5 (5) |
| [RUN-20270102-03](runs/RUN-20270102-03.md) | `finished` | 2027-01-02 01:23 UTC | T-011, T-009, T-010, T-012, T-005 | 0.1.0-staging.4 (4) |
| [RUN-20270102-02](runs/RUN-20270102-02.md) | `finished` | 2027-01-01 21:44 UTC | T-003, T-006, T-008, T-004, T-018 | 0.1.0-staging.3 (3) |
| [RUN-20270102-01](runs/RUN-20270102-01.md) | `finished` | 2027-01-01 18:42 UTC | T-001, T-002, T-007 | 0.1.0-staging.2 (2) |

## 5. Bài học và ADR

- Bài học ([lessons.md](lessons.md)): 3 bài; 3 `proposed`.
- ADR: 40; 40 `accepted`.

## 6. Sẵn sàng phát hành

<!-- Chỉ từ tài liệu trong repo. Mã quảng cáo thật, cấu hình production và tình trạng trên Google Play
không nằm trong repo: người phát hành kiểm theo docs/ops/release.md. -->

### Quảng cáo

- Bản production cần một mã quảng cáo thật cho mỗi khóa dưới đây (docs/ops/release.md, mục 1.2): `sample_native_small` (native_small), `open_app` (app_open), `open_app_inter` (interstitial), `native_combo` (native_full_screen), `resume` (app_open), `resume_inter` (interstitial), `banner` (khe thanh đáy), `native_collap` (khe thanh đáy).

### Kiểm thủ công chưa đánh dấu

27 mục trong 6 phiên. Người kiểm xong thì đánh dấu [x] trong báo cáo phiên.
- [RUN-20270102-06](runs/RUN-20270102-06.md): Tiêu chí kiểm tra thủ công (máy thật, người): chưa làm được ở bản này vì chưa có màn. Làm ở T-020
- [RUN-20270102-06](runs/RUN-20270102-06.md): Quyết định AI đã tự làm: 3, xem mục trên
- [RUN-20270102-06](runs/RUN-20270102-06.md): Điểm rà soát mức ghi chú: cả năm điểm kèm cách xử lý ở dòng "Rà soát độc lập" của nhật ký plan
- [RUN-20270102-05](runs/RUN-20270102-05.md): Ảnh chuẩn screenshot mới: 12 ảnh của câu chọn nghĩa và `LessonScreen_correct-two-words_light` ghi lại, ở `core/exercise/src/test/screenshots/`
- [RUN-20270102-05](runs/RUN-20270102-05.md): Ảnh so sánh với thiết kế: sáu ảnh, khác 4,6% tới 6,8%, số từng ảnh ở nhật ký của plan. Script so ảnh chưa nhận ảnh ở module core (L-003), nên ảnh ghép không...
- [RUN-20270102-05](runs/RUN-20270102-05.md): Tiêu chí kiểm tra thủ công (máy thật, người): chưa làm được ở bản này vì dạng bài chưa nối vào app. Nghe tiếng và TalkBack làm ở T-017, T-020
- [RUN-20270102-05](runs/RUN-20270102-05.md): Quyết định AI đã tự làm: 2, xem mục trên
- [RUN-20270102-05](runs/RUN-20270102-05.md): Điểm rà soát mức ghi chú: cả năm điểm kèm cách xử lý ở dòng "Rà soát độc lập" của nhật ký plan
- [RUN-20270102-04](runs/RUN-20270102-04.md): Ảnh chuẩn screenshot mới: T-021, `LessonScreen_sound-*` ở `core/exercise/src/test/screenshots/`; T-019, `PathScreen_*` ở `feature/path/src/test/screenshots/`
- [RUN-20270102-04](runs/RUN-20270102-04.md): Ảnh so sánh với thiết kế: T-019, `docs/features/path/design/review/`. Khác 20,6% và 22,3% ở hai ảnh `default`, 0,9% ở `loading`, 4,4% ở `error`; rà soát độc...
- [RUN-20270102-04](runs/RUN-20270102-04.md): Tiêu chí kiểm tra thủ công (máy thật, người): chưa làm được ở bản này vì hai phần chưa nối vào app. Nghe tiếng, TalkBack và mạng chậm làm ở T-017, T-020
- [RUN-20270102-04](runs/RUN-20270102-04.md): Câu khẳng định cũ viết lại (ADR-0031): T-021, `AudioButtonTest` (PR #28). Câu cũ: mọi trạng thái của loa nhận chạm. Câu mới: mọi trạng thái nhận chạm, trừ đang...
- [RUN-20270102-04](runs/RUN-20270102-04.md): Quyết định AI đã tự làm: 3, xem mục trên
- [RUN-20270102-04](runs/RUN-20270102-04.md): Điểm rà soát mức ghi chú: ghi ở mục "Việc còn lại" của nhật ký từng plan
- [RUN-20270102-03](runs/RUN-20270102-03.md): T-005: nghe đủ 17 file tiếng trước khi đưa bản staging cho người học thử, kỹ 东西, 学生, 书, 什么, 这, 你. Làm được trong app khi có màn bài học (T-020).
- [RUN-20270102-03](runs/RUN-20270102-03.md): T-005: ba điểm chưa chắc về giấy phép ở mục 3.1 của plan.
- [RUN-20270102-03](runs/RUN-20270102-03.md): Ảnh chuẩn screenshot mới của T-009, T-010 (`core/designsystem/src/test/screenshots/`) và T-012 (`core/exercise/src/test/screenshots/`).
- [RUN-20270102-03](runs/RUN-20270102-03.md): Quyết định AI đã tự làm: 3, xem mục trên
- [RUN-20270102-03](runs/RUN-20270102-03.md): Điểm rà soát mức ghi chú: ghi ở mục "Việc còn lại" của nhật ký từng plan
- [RUN-20270102-02](runs/RUN-20270102-02.md): T-006, máy thật: giọng chậm, cuộc gọi đến và chế độ rung, theo các bước ở mô tả PR #14. Chỉ làm được khi có bản staging có loa (sau T-021).
- [RUN-20270102-02](runs/RUN-20270102-02.md): T-004: nghĩa, Hán Việt và câu tiếng Trung của hai bài mẫu do AI soạn, cần giáo viên tiếng Trung xem trước khi dùng cho người học thật.
- [RUN-20270102-02](runs/RUN-20270102-02.md): Ảnh chuẩn screenshot mới của T-008 ở `core/designsystem/src/test/screenshots/`: danh sách ở PR #15.
- [RUN-20270102-02](runs/RUN-20270102-02.md): Điểm rà soát mức ghi chú: ghi ở mục "Việc còn lại" của nhật ký từng plan.
- [RUN-20270102-01](runs/RUN-20270102-01.md): T-002, máy thật: cài bản staging của phiên này, mở app tới màn chính. App không dừng; `adb logcat -v threadtime` không có dòng `Ads started`; không có kết nối...
- [RUN-20270102-01](runs/RUN-20270102-01.md): Ảnh chuẩn screenshot mới: trang nút, biểu tượng, cỡ (sáng và tối), `core/designsystem/src/test/screenshots/DesignSystem_buttons_*.png`,...
- [RUN-20270102-01](runs/RUN-20270102-01.md): Câu khẳng định cũ viết lại (ADR-0031), đều theo mục 3.5 của plan đã duyệt: T-002 năm câu (danh sách ở nhật ký plan T-002, PR #9); T-007 một câu,...
- [RUN-20270102-01](runs/RUN-20270102-01.md): Điểm rà soát mức ghi chú: T-007, khe nhỏ ở chỗ nối của `ProgressBar` (xem lại ở T-010), `AppChip` chưa dùng cho nhãn dài; T-002, service của SDK quảng cáo còn...

### Ticket chưa lên staging

60 ticket.
- lesson: T-013 `backlog`, T-016 `backlog`, T-017 `backlog`, T-020 `backlog`, T-022 `backlog`, T-027 `backlog`, T-028 `backlog`, T-029 `backlog`, T-030 `backlog`, T-031 `backlog`, T-032 `backlog`, T-033 `backlog`, T-034 `backlog`, T-035 `backlog`, T-036 `backlog`, T-037 `backlog`
- onboarding: T-038 `backlog`, T-039 `backlog`, T-040 `backlog`, T-041 `backlog`, T-042 `backlog`, T-043 `backlog`, T-044 `backlog`, T-045 `backlog`, T-046 `backlog`, T-047 `backlog`, T-048 `backlog`, T-049 `backlog`, T-050 `backlog`, T-051 `backlog`, T-052 `backlog`, T-053 `backlog`, T-054 `backlog`, T-055 `backlog`, T-056 `backlog`
- path: T-023 `backlog`, T-024 `backlog`, T-025 `backlog`, T-026 `backlog`
- review: T-057 `backlog`, T-058 `backlog`, T-059 `backlog`, T-060 `backlog`, T-061 `backlog`, T-062 `backlog`, T-063 `backlog`, T-064 `backlog`, T-065 `backlog`, T-066 `backlog`, T-067 `backlog`, T-068 `backlog`, T-069 `backlog`, T-070 `backlog`, T-071 `backlog`, T-072 `backlog`, T-073 `backlog`, T-074 `backlog`, T-075 `backlog`, T-076 `backlog`, T-077 `backlog`

### Phản hồi đang mở

Không có.

### Issue đang mở

- [Mọi issue đang mở](https://github.com/VGL-App/tuthanh/issues?q=is%3Aissue+is%3Aopen), [issue main-broken](https://github.com/VGL-App/tuthanh/issues?q=is%3Aissue+is%3Aopen+label%3Amain-broken)
