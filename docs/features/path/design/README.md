---
feature: path
status: approved             # draft | approved
spec: features/path/spec.md
tool: figma
link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y
designer: AI
approved_by: AI theo ADR-1008
approved_at: 2027-01-01
---

# THIẾT KẾ: LỘ TRÌNH VÀ THI VƯỢT CHẶNG

<!--
Quy trình: docs/ops/design-workflow.md. Quyết định: ADR-0008, ADR-0020.
screens/ và context/ do script sinh từ HTML nguồn của bản thiết kế, không sửa tay. Thành phần dùng chung với bài học
nằm ở ../../lesson/design/context/components.md. handoff/ là biểu tượng SVG chép nguyên từ nguồn.
Phiên tự chạy chỉ đọc thư mục này, không mở Figma.
-->

**Duyệt.** AI tự duyệt theo ADR-1008, dựa trên lời giao chung của dev ngày 2027-01-01, nguyên văn: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Dev chưa xem riêng gói này. ADR-1008 được viết ở nhánh khác, chưa có trong nhánh này lúc lập gói.

**Chỗ thiết kế lệch spec thì làm theo spec.** Danh sách ở mục 2.3. Ảnh trong `screens/` giữ nguyên như thiết kế, nên ảnh so sánh sẽ lệch ở đúng các chỗ đó.

## 1. Các màn hình và trạng thái

Mỗi dòng có ảnh `screens/<tên>.png` và số liệu `context/<tên>.md`.

| Màn hình (composable) | Trạng thái | Tên ảnh và số liệu | Node Figma | Kịch bản |
| --- | --- | --- | --- | --- |
| `PathScreen` | Khung chờ | `PathScreen_loading_light` | `1:2` | KB-1 |
| `PathScreen` | Chặng đang học và bài tiếp theo | `PathScreen_default_light` | `1:69` | KB-1, KB-3, KB-12 |
| `PathScreen` | Như trên, chế độ tối | `PathScreen_default_dark` | `1:14918` | KB-1, KB-12 |
| `PathScreen` | Có từ đến hạn ôn | `PathScreen_review-due_light` | `1:292` | KB-2 |
| `PathScreen` | Bảng bài khóa vì chưa xong bài trước | `PathScreen_locked-previous_light` | `1:526` | KB-4 |
| `PathScreen` | Bảng bài khóa vì điểm bài trước | `PathScreen_locked-score_light` | `1:764` | KB-5 |
| `PathScreen` | Bảng bài cần gói trả phí | `PathScreen_locked-premium_light` | `1:1009` | KB-6 |
| `PathScreen` | Không tải được | `PathScreen_error_light` | `1:1204` | KB-7 |
| `CheckpointScreen` | Giới thiệu bài thi vượt | `CheckpointScreen_intro_light` | `1:1261` | KB-8 |
| `CheckpointScreen` | Một câu thi | `CheckpointScreen_question_light` | `1:1332` | KB-9 |
| `CheckpointScreen` | Đã vượt | `CheckpointScreen_passed_light` | `1:1406` | KB-10 |
| `CheckpointScreen` | Chưa vượt | `CheckpointScreen_failed_light` | `1:1500` | KB-11 |

Tổng cộng 12 ảnh: 11 sáng, 1 tối.

- **Node Figma chưa được xác nhận.** Các mã node, cả trong `context/`, được ghép theo thứ tự các lô đẩy lên Figma, chưa mở Figma để kiểm. Mở link thấy khác tên màn thì tin tên màn, ảnh và số liệu trong gói.
- **Khung thấp 360 x 640:** ảnh `_small` không thuộc gói này, nhưng screenshot test ở khung `w360dp-h640dp-xxhdpi` vẫn bắt buộc cho mỗi màn, ở trạng thái nhiều nội dung nhất (`CLAUDE.md`, mục Viết một feature mới).
- **Điện thoại gập:** không dựng frame `_unfolded` ở bản 1 (`docs/research/proposal.md`, mục 7).

**Trạng thái có trong spec mà chưa có thiết kế** (spec, mục 4). Dựng bằng thành phần có sẵn. Chữ cần cho lát 1 nằm ở mục 2.1, phần còn lại do plan chốt theo lời trong kịch bản:

| Trạng thái | Cách dựng |
| --- | --- |
| Đang tải bài thi; không tải được bài thi | Như `LessonScreen_loading`, `LessonScreen_error`. Nút "Bắt đầu thi" mờ kèm dòng "Đang tải bài thi" |
| Hỏi lại khi thoát bài thi | Như `LessonScreen_exit-dialog`, lời nói lần thi này không được lưu |
| Đúng, sai của câu thi; báo sai thêm một câu là dừng | Như `LessonScreen_correct`, `LessonScreen_wrong-final` |
| Vượt chặng nhưng chưa gửi được kết quả | Như `LessonResultScreen_submit-error` |
| Vượt chặng cuối của HSK 1 mà chưa có gói | Như `CheckpointScreen_passed`, lời khác |
| Chặng đã vượt (nhãn "Đã vượt"); đã học hết bài; nút của bài nổi bật là "Học" hay "Gửi lại" ("Học lại" có ở `PathScreen_locked-score`) | `StageHeader`, `Milestone`, thẻ bài nổi bật |
| Chưa cập nhật được lộ trình; dòng "Gửi lại" ở đầu trang | `InfoCard` |
| Chưa có bài học: máy chủ trả lộ trình không có bài nào (KB-7) | `StateMessage` kiểu báo tin, biểu tượng `ic_school_fill`, nút "Thử lại"; thanh đầu vẫn hiện |
| Đã xong HSK 1, mời xem gói HSK 2 | Thẻ bài nổi bật, nút "Xem gói", lối phụ "Ôn tập" |
| Cần cập nhật app để thi | Như `LessonScreen_error`, có lối mở Google Play |
| "Thi tiếp từ câu 8"; tới từ một chặng khóa khác | Như `CheckpointScreen_intro`, thêm nút hay câu giải thích |
| "Sắp có" của tab chưa làm, chỉ trong thời gian phát triển | Một dòng chữ giữa màn |

## 2. Bảng chữ

Quy ước:

- Cột Chữ là bản tiếng Việt, đặt ở `values-vi/`; cột Tiếng Anh đặt ở `values/`. Con số và tên trong cột Chữ là ví dụ của thiết kế; chỗ thay đổi là tham số `%1$d`, `%1$s` như ở cột Tiếng Anh, cùng số thứ tự ở hai ngôn ngữ.
- Dấu (p) sau khóa: dùng `plurals`. Bản tiếng Anh ghi dạng `other`; dạng `one` bỏ "s", trừ các khóa ghi riêng. Dạng `one` luôn giữ tham số con số, để lint không báo `ImpliedQuantity`. Ngoại lệ: `checkpoint_score_wrong` không có con số ở dạng nào (`one`: mistake, `other`: mistakes), vì con số là chữ riêng của `ScoreLine`. Tiếng Việt chỉ có `other`.
- Tên khóa là đề xuất. Khóa bắt đầu bằng `home_` thuộc khung bốn tab, `exercise_` thuộc phần làm câu hỏi dùng chung với bài học và ghi ở bảng chữ của [bài học](../../lesson/design/README.md).
- Cột Màn bỏ tiền tố `PathScreen_`, `CheckpointScreen_`.

### 2.1. Chữ cố định của giao diện

**Trang học (`PathScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| mọi màn | `BottomNav` | Học | `home_tab_learn` | Learn | `labelMedium` |
| mọi màn | `BottomNav` | Ôn tập | `home_tab_review` | Review | `labelMedium` |
| mọi màn | `BottomNav` | Luyện | `home_tab_practice` | Practice | `labelMedium` |
| mọi màn | `BottomNav` | Tôi | `home_tab_profile` | Me | `labelMedium` |
| mọi màn trừ loading, error | `HomeTopBar` | 5 ngày | `path_streak_days` (p) | %1$d days | `titleSmall` |
| mọi màn trừ loading, error | `HomeTopBar` | Hôm nay 6/10 phút | `path_goal_today` | Today %1$d/%2$d min | `labelMedium` |
| default, review-due, locked-* | `StageHeader` | HSK 1 (HSK 3.0) · Chặng 2 | `path_stage_label` | %1$s · Stage %2$d | `bodyMedium` |
| default, review-due, locked-* | `SegmentedProgress` | 2/5 bài | `path_stage_lessons` | %1$d/%2$d lessons | `labelMedium` |
| default, review-due, locked-previous, locked-score | `Milestone` | Đã xong | `path_lesson_done` | Completed | `bodyMedium` |
| default, review-due, locked-previous | `Milestone` | 3 phút còn lại | `path_lesson_minutes_left` (p) | %1$d minutes left | `bodyMedium` |
| default, review-due, locked-previous | `AppButton` | Học tiếp | `path_action_continue` | Continue | `labelLarge` |
| default, review-due, locked-previous, locked-score | `Milestone` | Xong bài 4 để mở | `path_lesson_unlock_previous` | Finish lesson %1$d to unlock | `bodyMedium` |
| locked-score | `Milestone` | Được 69%, cần 80% | `path_lesson_score` | Scored %1$d%%, %2$d%% needed | `bodyMedium` |
| locked-score | `AppButton` | Học lại | `path_action_retake` | Retake | `labelLarge` |
| locked-score | `Milestone` | Cần 80% ở bài 3 | `path_lesson_unlock_score` | Score %1$d%% in lesson %2$d to unlock | `bodyMedium` |
| locked-premium | `Milestone` | Có trong gói trả phí | `path_lesson_premium` | Included in the paid plan | `bodyMedium` |
| default, review-due, locked-previous, locked-score | `Milestone` | Thi vượt chặng | `path_checkpoint_title` | Skip this stage | `titleMedium` |
| default, review-due, locked-previous, locked-score | `Milestone` | Đã biết rồi? Thi để bỏ qua chặng này | `path_checkpoint_hint` | Know this already? Take a test to skip it | `bodyMedium` |
| default, review-due, locked-previous, locked-score | `StagePeek` | Chặng 3 | `path_stage_number` | Stage %1$d | `titleMedium` |
| default, review-due, locked-previous, locked-score | `StagePeek` | Xong chặng 2 để mở | `path_stage_unlock` | Finish stage %1$d to unlock | `bodyMedium` |
| review-due | `InfoCard` | 12 từ đến hạn ôn | `path_review_due_title` (p) | %1$d words due for review | `titleSmall` |
| review-due | `InfoCard`, chi tiết | Ôn trước khi học bài mới | `path_review_due_message` | Review before starting a new lesson | `bodyMedium` |
| review-due | `AppButton` | Ôn | `path_action_review` | Review | `labelLarge` |
| locked-previous | `BottomSheetPanel`, tiêu đề | Bài 4 chưa mở | `path_locked_previous_title` | Lesson %1$d is locked | `titleLarge` |
| locked-previous | `BottomSheetPanel` | Học xong bài 3 “Đây là cái gì?” để mở bài này. | `path_locked_previous_message` | Finish lesson %1$d “%2$s” to unlock this one. | `bodyMedium` |
| locked-previous | `BottomSheetPanel` | Nếu đã biết phần này, bạn có thể thi để bỏ qua cả chặng. | `path_locked_previous_checkpoint` | If you already know this, you can take a test to skip the whole stage. | `bodyMedium` |
| locked-previous | `AppButton` | Học bài 3 | `path_action_open_lesson` | Go to lesson %1$d | `labelLarge` |
| locked-previous | `AppButton` | Thi vượt chặng | `path_checkpoint_title` | (đã có ở trên) | `labelLarge` |
| locked-score | `BottomSheetPanel`, tiêu đề | Bài 4 cần điểm bài 3 cao hơn | `path_locked_score_title` | Lesson %1$d needs a higher score in lesson %2$d | `titleLarge` |
| locked-score | `ScoreGauge` | Bạn được 69% | `path_score_yours` | You scored %1$d%% | `labelMedium` |
| locked-score | `ScoreGauge` | Cần 80% | `path_score_required` | %1$d%% needed | `labelMedium` |
| locked-score | `BottomSheetPanel` | Đạt 80% ở bài 3 “Đây là cái gì?” thì bài 4 mở. | `path_locked_score_message` | Score %1$d%% in lesson %2$d “%3$s” to unlock lesson %4$d. | `bodyMedium` |
| locked-score | `AppButton` | Học lại bài 3 | `path_action_retake_lesson` | Retake lesson %1$d | `labelLarge` |
| locked-score, locked-premium | `AppButton` | Để sau | `path_action_later` | Not now | `labelLarge` |
| locked-premium | `BottomSheetPanel`, tiêu đề | HSK 2 có trong gói trả phí | `path_premium_title` | %1$s is in the paid plan | `titleLarge` |
| locked-premium | `FactRow` | Mọi bài học HSK 2 | `path_premium_lessons` | All %1$s lessons | `titleSmall` |
| locked-premium | `FactRow` | Viết chữ của HSK 2 | `path_premium_writing` | %1$s character writing | `titleSmall` |
| locked-premium | `FactRow` | 20 lượt chấm phát âm mỗi ngày | `path_premium_scoring` (p) | %1$d pronunciation checks a day | `titleSmall` |
| locked-premium | `FactRow`, chi tiết | Miễn phí có 5 lượt | `path_premium_scoring_free` | %1$d on the free plan | `bodyMedium` |
| locked-premium | `BottomSheetPanel` | 149.000 đ/tháng. | `path_premium_price` | %1$s/month. | `bodyMedium` |
| locked-premium | `BottomSheetPanel` | HSK 1, ôn tập và pinyin vẫn miễn phí. | `path_premium_free_note` | HSK 1, review and pinyin stay free. | `bodyMedium` |
| locked-premium | `AppButton` | Xem gói | `path_action_view_plan` | View plan | `labelLarge` |
| error | `StateMessage`, tiêu đề | Không tải được lộ trình | `path_error_title` | Could not load your path | `titleLarge` |
| error | `StateMessage` | Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn. | `path_error_message` | The server is not responding. Your progress is safe. | `bodyLarge` |
| error | `AppButton` | Thử lại | `path_action_retry` | Try again | `labelLarge` |
| chưa có thiết kế: bài nổi bật chưa học | `AppButton` | Học | `path_action_start` | Start | `labelLarge` |
| chưa có thiết kế: bài nổi bật chưa học | `Milestone` | 6 phút | `path_lesson_minutes` (p) | %1$d minutes; `one`: %1$d minute | `bodyMedium` |
| chưa có thiết kế: chưa cập nhật được lộ trình | `InfoCard`, nút dùng `path_action_retry` | Chưa cập nhật được lộ trình | `path_refresh_error` | Could not update your path | `titleSmall` |
| chưa có thiết kế: chưa có bài học | `StateMessage`, tiêu đề | Chưa có bài học | `path_empty_title` | No lessons yet | `titleLarge` |
| chưa có thiết kế: chưa có bài học | `StateMessage`, nút dùng `path_action_retry` | Lộ trình hiện chưa có bài nào. Thử lại sau ít phút. | `path_empty_message` | Your path has no lessons right now. Try again in a few minutes. | `bodyLarge` |

Lát 1 (spec, bảng lát) chụp các trạng thái: khung chờ; lỗi; trang đã tải với nút "Học" và số phút của bài, không phải "Học tiếp" và "3 phút còn lại" như ảnh `PathScreen_default` (hai chữ này thuộc lát 2); bài nổi bật với nút "Học lại"; dòng chưa cập nhật được lộ trình.

**Thi vượt chặng (`CheckpointScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| intro | `ResultBand`, tiêu đề | Thi vượt chặng 2 | `checkpoint_intro_title` | Skip stage %1$d | `headlineLarge` |
| intro | `ResultBand` | Qua bài thi thì mở chặng 3 ngay, không cần học 5 bài của chặng này. | `checkpoint_intro_message` | Pass the test to unlock stage %1$d right away, without the %2$d lessons of this stage. | `bodyLarge` |
| intro | `FactRow` | 20 câu | `checkpoint_question_count` (p) | %1$d questions | `titleSmall` |
| intro | `FactRow`, chi tiết | Nghe, đọc và ghép câu của chặng 2 | `checkpoint_question_types` | Listening, reading and sentence building from stage %1$d | `bodyMedium` |
| intro, failed | `FactRow`, `ScoreLine` | Được sai tối đa 4 câu | `checkpoint_mistakes_allowed` (p) | Up to %1$d mistakes allowed | `titleSmall`, `bodyMedium` |
| intro | `FactRow`, chi tiết | Sai câu thứ 5 thì bài thi dừng | `checkpoint_mistakes_stop` | The test stops at mistake number %1$d | `bodyMedium` |
| intro | `FactRow` | Khoảng 6 phút | `checkpoint_duration` (p) | About %1$d minutes | `titleSmall` |
| intro | `FactRow`, chi tiết | Biết kết quả từng câu ngay, không làm lại | `checkpoint_no_retry` | See each result right away, no second tries | `bodyMedium` |
| intro | `FactRow` | Chưa qua thì không mất gì | `checkpoint_no_loss_title` | Nothing to lose if you do not pass | `titleSmall` |
| intro | `FactRow`, chi tiết | Tiến độ giữ nguyên, thi lại lúc nào cũng được | `checkpoint_no_loss_message` | Your progress stays, and you can retake it anytime | `bodyMedium` |
| intro | `AppButton` | Bắt đầu thi | `checkpoint_action_start` | Start test | `labelLarge` |
| question | `LessonTopBar` | 8/20 | `exercise_progress` | (bảng chữ bài học) | `labelMedium` |
| question | `AppChip` | Pinyin | `exercise_pinyin` | (bảng chữ bài học) | `labelMedium` |
| question | `MistakesLeft` | Còn được sai 3 câu | `checkpoint_mistakes_left` (p) | %1$d mistakes left | `labelMedium` |
| question | Tiêu đề | Từ này nghĩa là gì? | `exercise_choose_meaning_title` | (bảng chữ bài học) | `titleMedium` |
| question | `AppButton` | Kiểm tra | `exercise_action_check` | (bảng chữ bài học) | `labelLarge` |
| passed | `ResultBand` | Đã vượt chặng 2 | `checkpoint_passed_title` | Stage %1$d skipped | `titleMedium` |
| passed | `ScoreLine` | 18/20 | `checkpoint_score` | %1$d/%2$d | `displayMedium` |
| passed | `ScoreLine` | câu đúng | `checkpoint_score_correct` | correct | `titleSmall` |
| passed | `ScoreLine`, chi tiết | Cần đúng từ 16 câu | `checkpoint_score_required` | %1$d correct needed | `bodyMedium` |
| passed | Tiêu đề phụ | Chặng 3 đã mở | `checkpoint_stage_unlocked` | Stage %1$d is unlocked | `titleMedium` |
| passed | `Milestone` | Bài 1, 6 phút | `checkpoint_lesson_minutes` | Lesson %1$d, %2$d min | `bodyMedium` |
| passed | `Milestone` | Xong bài 1 để mở | `path_lesson_unlock_previous` | (đã có ở trên) | `bodyMedium` |
| passed | `FactRow` | 2 câu sai đã vào ôn tập | `checkpoint_mistakes_saved` (p) | %1$d mistakes added to review | `titleSmall` |
| passed | `FactRow`, chi tiết | Các bài của chặng 2 vẫn mở để xem lại | `checkpoint_stage_still_open` | Stage %1$d lessons stay open for you | `bodyMedium` |
| passed | `AppButton` | Học chặng 3 | `checkpoint_action_next_stage` | Start stage %1$d | `labelLarge` |
| passed, failed | `AppButton` | Về lộ trình | `checkpoint_action_back_to_path` | Back to path | `labelLarge` |
| failed | `ResultBand` | Chưa vượt chặng 2 | `checkpoint_failed_title` | Stage %1$d not skipped yet | `titleMedium` |
| failed | `ScoreLine` | câu sai | `checkpoint_score_wrong` (p) | mistakes; `one`: mistake | `titleSmall` |
| failed | Tiêu đề phụ | Nên học lại hai bài này | `checkpoint_relearn_title` (p) | Study these %1$d lessons again; `one`: Study this %1$d lesson again | `titleMedium` |
| failed | `WordRow` | Bài 2: Bạn là giáo viên à? | `checkpoint_relearn_lesson` | Lesson %1$d: %2$s | `titleSmall` |
| failed | `WordRow`, chi tiết | Sai 3 câu | `checkpoint_relearn_mistakes` (p) | %1$d mistakes | `bodyMedium` |
| failed | Nội dung | Học xong hai bài rồi thi lại. Tiến độ cũ của bạn vẫn giữ nguyên. | `checkpoint_failed_message` | Study them, then retake the test. Your progress has not changed. | `bodyMedium` |
| failed | `AppButton` | Thi lại | `checkpoint_action_retake` | Retake test | `labelLarge` |

Số bài nên học lại thay đổi theo đề, nên bản tiếng Việt viết bằng số ("Nên học lại %1$d bài này") và câu dưới không nêu số ("Học lại các bài này rồi thi lại. Tiến độ cũ của bạn vẫn giữ nguyên."). Con số lớn "5" của `CheckpointScreen_failed` là số thường, không cần khóa.

**Nhãn đọc cho trình đọc màn hình**, lấy từ HTML nguồn:

| Màn | Phần tử | Chữ | Khóa | Tiếng Anh |
| --- | --- | --- | --- | --- |
| loading | Khung chờ | Đang tải | `path_loading_description` | Loading |
| locked-score | `ScoreGauge` | Được 69%, cần 80% | `path_lesson_score` | (đã có ở trên) |
| `CheckpointScreen_intro` | Nút quay lại | Quay lại | `checkpoint_back_description` | Back |
| `CheckpointScreen_question` | Nút đóng | Thoát bài | `exercise_exit_description` | (bảng chữ bài học) |
| `CheckpointScreen_question` | `AudioButton` | Nghe | `exercise_listen_description` | (bảng chữ bài học) |

### 2.2. Nội dung mẫu, không đưa vào strings.xml

Các chữ này là dữ liệu do máy chủ trả (ADR-1001). Chúng chỉ nằm trong dữ liệu giả và screenshot test:

- Tên khóa: "HSK 1 (HSK 3.0)", "HSK 2 (HSK 3.0)", và tên ngắn "HSK 1", "HSK 2".
- Tên chặng: "Hỏi và trả lời", "Cuộc sống quanh ta".
- Tên bài: "Tôi là học sinh", "Bạn là giáo viên à?", "Đây là cái gì?", "Người Trung Quốc", "Hỏi về đồ vật", "Ở trường", "To và nhỏ", "Ở thư viện", "Đồ vật quanh ta", "Người và nghề", "Hỏi thăm", "Nước và người".
- Chữ Hán chính và pinyin của từng bài (书 shū, 东西 dōngxi, 人 rén, 好 hǎo, 中国 Zhōngguó, 什么 shénme, 大 dà...).
- Câu thi: chữ Hán, pinyin và bốn lựa chọn "học sinh", "giáo viên", "người già", "bạn".
- Mọi con số: chuỗi ngày, số phút, mục tiêu, số bài, điểm, ngưỡng, số câu, số câu được sai, số lượt chấm, giá gói.

### 2.3. Chỗ thiết kế lệch spec, làm theo spec

| Màn | Thiết kế | Làm theo spec |
| --- | --- | --- |
| `PathScreen_locked-premium` | Ghi sẵn "149.000 đ/tháng. HSK 1, ôn tập và pinyin vẫn miễn phí." | Giá lấy từ Google Play lúc chạy (ADR-1004), nên câu tách thành hai khóa. Chưa có giá thì bỏ phần giá, không hiện giá mặc định; câu sau vẫn hiện (KB-6) |
| `PathScreen_error` | Còn hiện "5 ngày" và "Hôm nay 6/10 phút" | Chưa có số thì ẩn cả hai phần này và thanh tiến độ; không hiện số 0 hay số đoán (KB-7) |

Screenshot test của `PathScreen_error` chụp theo spec (không có hai phần trên), của `PathScreen_locked-premium` chụp với giá giả "149.000 đ".

## 3. Ánh xạ sang hệ thống thiết kế

Số liệu, trạng thái, màu, kiểu chữ của từng thành phần nằm ở [components.md](../../lesson/design/context/components.md). `context/<màn>.md` chỉ ghi vị trí và phần khác với bảng đó. Tên thành phần là đề xuất, plan có thể đổi.

| Phần tử trên thiết kế | Thành phần trong code | Màu (vai trò) chính | Kiểu chữ |
| --- | --- | --- | --- |
| Thanh đầu trang học | `HomeTopBar` (mới), `ProgressBar` (có sẵn, kiểm lại cỡ) | `onBackground`, `primary`, `outlineVariant` | `titleSmall`, `labelMedium` |
| Bốn tab dưới | `BottomNav` (mới) | xem components.md | `labelMedium` |
| Đầu chặng, tiến độ chặng | `StageHeader`, `SegmentedProgress` (mới) | xem components.md | `headlineMedium`, `bodyMedium`, `labelMedium` |
| Dòng bài, thẻ bài nổi bật, dòng thi vượt | `Milestone` (mới); đường nối và ô thanh ở components.md, mục 2 | `focus`, `onFocus`, `primary`, `outline`, màu thanh | `titleMedium`, `bodyMedium`, `pinyinSmall` |
| Chặng kế tiếp đang khóa | `StagePeek` (mới) | xem components.md | `titleMedium`, `bodyMedium` |
| Thẻ từ đến hạn | `InfoCard` (mới) | xem components.md | `titleSmall`, `bodyMedium` |
| Ba bảng bài khóa | `BottomSheetPanel`, `FactRow`, `ScoreGauge` (mới) | `surface`, `scrim` | `titleLarge`, `bodyMedium` |
| Nút | `AppButton`; nút chính hiện có là `PrimaryButton` | `primary`, `onPrimary`; trong thẻ nổi bật `focusAction`, `onFocusAction` | `labelLarge` |
| Khung chờ, màn lỗi | `Skeleton`, `StateMessage` (mới) | xem components.md | `titleLarge`, `bodyLarge` |
| Đầu màn thi, kết quả thi | `TopBar`, `ResultBand`, `ScoreLine`, `WordRow` (mới) | xem components.md | `headlineLarge`, `displayMedium`, `titleMedium` |
| Câu thi | `LessonTopBar`, `MistakesLeft`, `ToneWord`, `AnswerOption`, `AudioButton`, `AppChip` (mới, chung với bài học) | xem components.md | `titleMedium`, `titleSmall` |

- **Thành phần mới cần thêm vào hệ thống thiết kế:** các tên ghi "mới" ở trên, cộng token khoảng cách, bán kính, cỡ và màu `scrim` ở components.md, mục 1. Thêm vào module core là thay đổi rủi ro cao. Phần làm câu hỏi dự kiến nằm ở `:core:exercise` (spec, mục 9).

**Tài nguyên trong `handoff/`:** 6 biểu tượng chỉ lộ trình và khung tab dùng. Biểu tượng dùng chung nằm ở [handoff của bài học](../../lesson/design/handoff/), không chép hai bản.

| File | Dùng ở |
| --- | --- |
| `ic_school_fill.svg` | Tab Học (đang chọn); bảng gói trả phí |
| `ic_draw.svg` | Tab Luyện; bảng gói trả phí |
| `ic_person.svg` | Tab Tôi |
| `ic_lock.svg` | Dòng bài, chặng đang khóa |
| `ic_workspace_premium.svg` | Dòng bài cần gói |
| `ic_arrow_back.svg` | Nút quay lại của `CheckpointScreen_intro` |
| `LICENSE-Apache-2.0.txt` | Giấy phép của cả 6 biểu tượng |

- Từ handoff của bài học, lộ trình dùng thêm: `ic_arrow_forward`, `ic_calendar_today_fill`, `ic_check`, `ic_close`, `ic_cloud_off`, `ic_error`, `ic_flag`, `ic_history`, `ic_mic`, `ic_replay`, `ic_schedule`, `ic_style`, `ic_visibility`, `ic_volume_up`.
- **Nguồn và giấy phép:** Material Symbols Rounded của Google, Apache 2.0, theo ghi chép và tệp giấy phép của bộ HTML nguồn. File chép nguyên, không sửa; app chỉ đổi màu bằng `tint` từ vai trò màu.
- Khung nhìn của biểu tượng là `0 -960 960 960`. VectorDrawable không nhận gốc âm, nên khi chuyển phải bọc `path` trong `group` có `translateY="960"`, `viewportWidth` và `viewportHeight` là 960 (công cụ Vector Asset của Android Studio tự làm việc này).
- Tab chưa chọn Học và các tab đang chọn khác chưa có màn nào vẽ, nên bản tô hay bản nét của chúng không có trong gói. Ô thanh và đường nối là hình vẽ bằng code theo components.md, mục 2, không có file SVG.

## 4. Luồng thao tác

- `PathScreen_loading` tải xong thì sang `PathScreen_default` (hoặc `review-due`); lỗi ở lần đầu thì sang `PathScreen_error`, bấm "Thử lại" thì quay lại khung chờ.
- Bấm nút của bài nổi bật thì vào `LessonScreen`; bấm "Ôn" thì sang ôn tập.
- Chạm bài khóa thì mở một trong ba bảng `locked-*`; "Để sau" hay chạm ra ngoài thì đóng. "Học bài 3", "Học lại bài 3" vào bài 3; "Xem gói" sang màn gói.
- Chạm "Thi vượt chặng" hay chặng đang khóa thì sang `CheckpointScreen_intro`. "Bắt đầu thi" sang `question`; hết bài thì sang `passed` hoặc `failed`; "Về lộ trình" về `PathScreen`; "Thi lại" bắt đầu bài thi mới với bộ câu khác.

## 5. Vị trí quảng cáo

Không có. Bản 1 không có quảng cáo (ADR-1006).

## 6. Chuyển sang Compose

- **Phải giống bản mẫu:** bố cục, thứ tự thành phần, chữ (mục 2.1, trừ chỗ lệch ở mục 2.3), vai trò màu và kiểu chữ.
- **Được phép khác:** cách vẽ chữ và bóng của hệ thống, hiệu ứng chuyển động, chênh lệch nhỏ theo lưới 4 dp.
- **Màn hình thấp và chữ lớn:** thanh đầu và `BottomNav` ghim, phần giữa cuộn. Ở `CheckpointScreen`, nút dưới đáy ghim, phần trên cuộn. Bảng `locked-*` cao hơn khung thì nội dung bảng cuộn, nút vẫn thấy.
- **Cỡ của từ hỏi lớn:** `CheckpointScreen_question` dùng `ToneWord` [display], theo quy tắc chọn cỡ ở [README của bài học](../../lesson/design/README.md), mục 6, kể cả ca biên 699 và 700 dp và cách test chữ 200%.
- **Trạng thái nhấn:** ripple mặc định của Material cho mọi phần chạm được; thiết kế không vẽ trạng thái này.

## 7. Tiêu chí khi duyệt

AI soát gói khi lập; ô chưa đánh dấu là phần chưa kiểm được ở bước thiết kế.

- [x] Đủ các màn mà spec mục 4 liệt kê, kể cả bản tối của `PathScreen_default`.
- [x] Vùng quảng cáo: không có.
- [x] Giao diện và nội dung không được thiết kế để thu hút chủ yếu trẻ em.
- [ ] Dùng đúng màu, chữ, khoảng cách, thành phần của hệ thống thiết kế (token và thành phần còn thiếu ở mục 3).
- [ ] Chữ đúng bảng chữ, không bị cắt hay tràn.
- [ ] Bố cục và thứ tự thành phần giống bản mẫu; lệch về vị trí không quá một bước lưới 4 dp.
- [ ] Vùng chạm đủ lớn (ít nhất 48 dp), chữ dễ đọc.
- [ ] Dùng được ở màn hình thấp (360 x 640): nội dung cuộn được, chữ không chồng nhau, nút chính không bị che hay cắt.

## 8. Kết quả đối chiếu

Chưa có. Chạy `scripts/design-compare.sh path` khi đã có ảnh chuẩn screenshot.
