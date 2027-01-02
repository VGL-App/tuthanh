---
feature: onboarding
status: approved             # draft | approved
spec: features/onboarding/spec.md
tool: figma
link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y
designer: AI
approved_by: AI theo ADR-1008
approved_at: 2027-01-02
---

# THIẾT KẾ: LẦN MỞ ĐẦU VÀ KIỂM TRA ĐẦU VÀO

<!--
Quy trình: docs/ops/design-workflow.md. Quyết định: ADR-0008, ADR-0020.
screens/ và context/ do script sinh từ HTML nguồn của bản thiết kế, không sửa tay.
Thành phần dùng chung nằm ở ../../lesson/design/context/components.md, phần thêm ở context/components.md.
Phiên tự chạy chỉ đọc thư mục này, không mở Figma.
-->

**Duyệt.** AI tự duyệt theo ADR-1008. Dev chưa xem riêng gói này.

**Chỗ thiết kế lệch spec thì làm theo spec.** Danh sách ở mục 2.3. Ảnh trong `screens/` giữ nguyên như thiết kế, nên ảnh so sánh sẽ lệch ở đúng các chỗ đó.

## 1. Các màn hình và trạng thái

Mỗi màn có ảnh `screens/<tên>_light.png`, `screens/<tên>_dark.png` và số liệu cùng tên trong `context/`.

| Màn hình (composable) | Trạng thái | Tên, bỏ `_light`, `_dark` | Node Figma (bản sáng) | Kịch bản |
| --- | --- | --- | --- | --- |
| `GoalScreen` | Sẵn mức 10 phút | `GoalScreen_default` | `1:3706` | KB-1, KB-2, KB-5 |
| `GoalScreen` | Đã đổi sang 20 phút | `GoalScreen_selected` | `1:3793` | KB-2 |
| `StartPointScreen` | Mới bắt đầu hay kiểm tra đầu vào | `StartPointScreen_default` | `1:3880` | KB-1, KB-3, KB-6 |
| `PlacementScreen` | Đang tải bài kiểm tra | `PlacementScreen_loading` | `1:3968` | KB-8 |
| `PlacementScreen` | Một câu hỏi | `PlacementScreen_question` | `1:4000` | KB-9 |
| `PlacementScreen` | Chặng được xếp và lý do | `PlacementScreen_result` | `1:4084` | KB-11 |
| `PlacementScreen` | Không tải được bài kiểm tra | `PlacementScreen_error` | `1:8631` | KB-8 |

Tổng cộng 14 ảnh: 7 sáng, 7 tối.

- **Bản tối:** đề xuất (mục 7.6) không đòi bản tối, nhưng KB-13 đòi bảy màn khớp bản tối, nên gói có đủ. Bản tối giống hệt bản sáng về bố cục, chỉ khác giá trị màu.
- **Node Figma:** chỉ bản sáng có node. Bản tối chưa được đẩy lên Figma, ảnh và số liệu lấy từ HTML nguồn. Mã node ghép theo thứ tự các lô đẩy, chưa mở Figma để kiểm; thấy khác tên màn thì tin tên màn, ảnh và số liệu trong gói.
- **Khung thấp 360 x 640:** ảnh `_small` không thuộc gói này, nhưng screenshot test ở khung `w360dp-h640dp-xxhdpi` vẫn bắt buộc cho mỗi màn, ở trạng thái nhiều nội dung nhất (`CLAUDE.md`, mục Viết một feature mới).
- **Điện thoại gập:** không dựng frame `_unfolded` ở bản 1 (`docs/research/proposal.md`, mục 7).

**Trạng thái có trong spec mà chưa có thiết kế.** Dựng bằng thành phần có sẵn; chữ ở mục 2.1, cột Màn ghi cùng tên trạng thái.

| Trạng thái | Cách dựng |
| --- | --- |
| Một màn, khi tắt bài kiểm tra (KB-1) | Như `GoalScreen_default`, bỏ "Bước 1/2", nút chính là "Học bài 1" |
| Dòng mã khách và chính sách (KB-2) | Sau `FactRow` trong vùng `aside` của `GoalScreen`, cách 8 (sm), lề ngang 16 (md): chữ `bodyMedium`, `onSurfaceVariant`; lối mở chính sách là `AppButton` kiểu `Text`, cao ít nhất 48 |
| Đang lưu lựa chọn (KB-6) | Nút vừa chạm ở trạng thái đang xử lý, các nút khác của màn không nhận chạm |
| Chưa lưu được lựa chọn (KB-6) | Một dòng chữ `bodyMedium` màu `error` ngay trên nút vừa chạm, trong vùng nút; nút đổi thành "Thử lại". Ở nền `focus` của thẻ "Mới bắt đầu" thì chữ màu `onFocus`, kèm biểu tượng `ic_error`, vì `error` không đủ tương phản trên `focus` |
| Hỏi lại khi thoát bài kiểm tra (KB-10) | `AppDialog` như `LessonScreen_exit-dialog` |
| Câu cần nghe, không phát được tiếng (KB-9) | Như câu nghe của bài học: `ListenPrompt`, `AudioButton` ở trạng thái `Failed`, rồi nút "Bỏ qua câu này" |
| Câu hỏi về cách đọc (KB-9) | `LessonTopBar` không có nút "Pinyin", không có loa |
| Đang xếp chặng (KB-12) | Như `PlacementScreen_loading`, dòng "Đang xếp chặng", không có lối "Bỏ qua, học từ bài 1" |
| Chưa xếp được chặng, còn gửi lại được (KB-12) | Như `PlacementScreen_error`, nút chính "Gửi lại" |
| Chưa xếp được chặng, chỉ làm lại được (KB-12) | Như `PlacementScreen_error`, lời riêng, nút chính "Làm lại bài kiểm tra". Dùng cho `incomplete_placement`, ở lát 2 cả `placement_expired` |
| Hỏi lại khi bỏ bài đang chờ xếp chặng (KB-12) | `AppDialog` như `LessonScreen_exit-dialog`, hiện trên màn đang xếp chặng hay màn chưa xếp được chặng mà còn gửi lại được. Chỉ làm lại được thì không hỏi |
| Bài kiểm tra đã hết hạn (KB-10, KB-12) | `StateMessage` kiểu `Notice`, biểu tượng `ic_schedule` |
| Chưa có bài kiểm tra (KB-8) | `StateMessage` kiểu `Notice`, biểu tượng `ic_info`, một nút chính |
| Xếp vào chặng 1, chưa đủ câu (KB-11) | Như `PlacementScreen_result`, một nút "Học chặng 1", lời ở mục 2.1. Không đúng câu nào thì thẻ chỉ có tên chặng và câu lý do, bỏ số câu và dãy vạch |
| Đạt hết phần đã kiểm, hết chặng miễn phí (KB-11) | Như `PlacementScreen_result`, nhưng `FocusBand` chỉ có tiêu đề "Bạn đã vượt các chặng được kiểm", không có dòng nhỏ ở trên; tiêu đề phụ là "Phần đã kiểm" |

## 2. Bảng chữ

Quy ước như mục 2 của [lộ trình](../../path/design/README.md): cột Chữ vào `values-vi/`, cột Tiếng Anh vào `values/`; dấu (p) là `plurals`; con số và tên trong cột Chữ là ví dụ. Khóa `exercise_` ghi ở bảng chữ của [bài học](../../lesson/design/README.md). Chữ trong bảng đã theo spec; chỗ khác ảnh ghi ở mục 2.3.

### 2.1. Chữ cố định của giao diện

**Màn mục tiêu (`GoalScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| default, selected | `FocusBand`, dòng nhỏ | Tứ Thanh | `app_name` (có sẵn) | (có sẵn) | `titleSmall` |
| default, selected, start-point | `FocusBand`, `TopBar` | Bước 1/2 | `onboarding_step` | Step %1$d/%2$d | `titleSmall`, `labelMedium` |
| default, selected | `FocusBand`, tiêu đề | Mỗi ngày học bao lâu? | `onboarding_goal_title` | How long each day? | `headlineLarge` |
| default, selected | `GoalOption`, con số | 10 | (số thường) | | `headlineMedium` |
| default, selected | `GoalOption`, đơn vị | phút | `onboarding_goal_unit` | min | `titleSmall` |
| default, selected | `GoalOption` 5 phút | Gần 1 bài | `onboarding_goal_lessons_5` | Almost 1 lesson | `bodyLarge` |
| default, selected | `GoalOption` 10 phút | 1 tới 2 bài | `onboarding_goal_lessons_10` | 1 to 2 lessons | `bodyLarge` |
| default, selected | `GoalOption` 15 phút | 2 tới 3 bài | `onboarding_goal_lessons_15` | 2 to 3 lessons | `bodyLarge` |
| default, selected | `GoalOption` 20 phút | Hơn 3 bài | `onboarding_goal_lessons_20` | Over 3 lessons | `bodyLarge` |
| default, selected | `FactRow` | Một bài khoảng 6 phút | `onboarding_goal_lesson_length` (p) | A lesson takes about %1$d minutes | `titleSmall` |
| default, selected, khi Cài đặt có mục này | `FactRow`, chi tiết | Đổi lúc nào cũng được trong Cài đặt | `onboarding_goal_change_later` | Change it anytime in Settings | `bodyMedium` |
| dòng mã khách | Nội dung | Tiến độ lưu bằng mã khách, không cần tên hay email. | `onboarding_guest_note` | Your progress is saved under a guest ID. No name or email needed. | `bodyMedium` |
| dòng mã khách | `AppButton` | Chính sách riêng tư | `onboarding_privacy_policy` | Privacy policy | `labelLarge` |
| default, selected | `AppButton` | Tiếp tục | `onboarding_action_continue` | Continue | `labelLarge` |
| một màn, start-point | `AppButton` | Học bài 1 | `onboarding_action_first_lesson` | Start lesson 1 | `labelLarge` |
| default, selected, khi có đăng nhập | `AppButton` | Đã có tài khoản? Đăng nhập | `onboarding_action_sign_in` | Have an account? Sign in | `labelLarge` |
| chưa lưu được lựa chọn | Dòng trên nút | Chưa lưu được lựa chọn. Bạn thử lại nhé. | `onboarding_save_error` | Your choice was not saved. Please try again. | `bodyMedium` |
| chưa lưu được lựa chọn, error | `AppButton` | Thử lại | `onboarding_action_retry` | Try again | `labelLarge` |
| đã có tiến độ, hiện ở trang Học | Câu báo ngắn | Bạn đã học từ trước nên app giữ nguyên chỗ đang học. | `onboarding_progress_kept` | You already have progress, so you continue where you left off. | `bodyMedium` |

**Màn điểm bắt đầu (`StartPointScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| default | Tiêu đề | Bạn bắt đầu từ đâu? | `start_point_title` | Where do you want to start? | `headlineMedium` |
| default | `RouteCard` [test], tiêu đề | Đã biết một ít | `start_point_test_title` | I know some Chinese | `headlineSmall` |
| default | `RouteCard` [test] | Tối đa 12 câu, khoảng 3 phút, để biết nên học từ chặng nào. | `start_point_test_message` | Up to %1$d questions, about %2$d minutes, to find the right stage for you. | `bodyLarge` |
| default | `FactRow` | Chỉ nghe, đọc và nghĩa | `start_point_test_skills` | Only listening, reading and meaning | `titleSmall` |
| default | `FactRow`, chi tiết | Có câu cần nghe, bạn bật tiếng hay đeo tai nghe nhé | `start_point_test_sound` | Some questions have audio, so turn up the sound or use headphones | `bodyMedium` |
| default | `FactRow` | Làm xong vẫn chọn học từ đầu được | `start_point_test_choice` | You can still start from the beginning afterwards | `titleSmall` |
| default | `AppButton` | Kiểm tra đầu vào | `placement_title` | Placement test | `labelLarge` |
| default | `RouteCard` [new], tiêu đề | Mới bắt đầu | `start_point_new_title` | I am new to Chinese | `headlineSmall` |
| default | `RouteCard` [new] | Học từ bài 1, mỗi bài khoảng 6 phút. | `start_point_new_message` (p) | Start with lesson 1. Each lesson takes about %1$d minutes. | `bodyLarge` |

**Bài kiểm tra đầu vào (`PlacementScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| loading, error | `TopBar` | Kiểm tra đầu vào | `placement_title` | (đã có ở trên) | `titleLarge` |
| loading | Dòng trên nút | Đang tải câu hỏi | `placement_loading` | Loading questions | `bodyMedium` |
| loading | `AppButton` | Bỏ qua, học từ bài 1 | `placement_action_skip` | Skip and start with lesson 1 | `labelLarge` |
| question | `LessonTopBar` | 6/12 | `exercise_progress` | (bảng chữ bài học) | `labelMedium` |
| question | `AppChip` | Pinyin | `exercise_pinyin` | (bảng chữ bài học) | `labelMedium` |
| question | Tiêu đề | Câu này nghĩa là gì? | `exercise_choose_meaning_sentence_title` | (bảng chữ bài học) | `titleMedium` |
| question | Dòng dưới tiêu đề | Chưa học thì chọn “Tôi chưa học”. | `placement_unknown_hint` | Not learned yet? Choose “I have not learned this”. | `bodyMedium` |
| question | `AppButton` | Tôi chưa học | `placement_action_unknown` | I have not learned this | `labelLarge` |
| question | `AppButton` | Tiếp tục | `exercise_action_continue` | (bảng chữ bài học) | `labelLarge` |
| question, không phát được tiếng | `AppButton` | Bỏ qua câu này | `exercise_action_skip_question` | (bảng chữ bài học) | `labelLarge` |
| hỏi lại khi thoát | `AppDialog`, tiêu đề | Thoát bài kiểm tra? | `placement_exit_title` | Exit the placement test? | `titleLarge` |
| hỏi lại khi thoát | `AppDialog` | Các câu đã làm sẽ không được lưu. | `placement_exit_message` | Your answers so far will not be saved. | `bodyLarge` |
| hỏi lại khi thoát | `AppButton` | Làm tiếp | `placement_exit_stay` | Keep going | `labelLarge` |
| hỏi lại khi thoát | `AppButton` | Thoát | `placement_exit_confirm` | Exit | `labelLarge` |
| đang xếp chặng | Dòng giữa vùng nút | Đang xếp chặng | `placement_submitting` | Finding your stage | `bodyMedium` |
| result | `FocusBand`, dòng nhỏ | Nên bắt đầu từ chặng 2 | `placement_result_start` | We suggest starting at stage %1$d | `titleSmall` |
| result | Tiêu đề phụ | Vì sao là chặng 2 | `placement_result_why` | Why stage %1$d | `titleMedium` |
| result | `StageEvidence`, tên | Chặng 1 | `placement_result_stage` | Stage %1$d | `titleSmall` |
| result | `StageEvidence`, số câu | Đúng 5/6 câu | `placement_result_score` | %1$d/%2$d correct | `titleSmall` |
| result, chặng đạt | `StageEvidence`, lý do | Bạn đã biết phần lớn chặng này, không cần học lại. | `placement_reason_known` | You know most of this stage, so you can skip it. | `bodyMedium` |
| result, chặng được xếp | `StageEvidence`, lý do | Chặng này còn phần bạn chưa nắm, nên học từ đây. | `placement_reason_start_here` | There is still more to learn here, so start from this stage. | `bodyMedium` |
| result, chặng được xếp từ 2, không đúng câu nào | `StageEvidence`, lý do | Chặng này còn mới với bạn, nên học từ đây. | `placement_reason_new` | This stage is new to you, so start here. | `bodyMedium` |
| xếp vào chặng 1 | `StageEvidence`, lý do | Bạn đã biết 2/6 câu. Học từ đầu để nắm chắc phần còn lại. | `placement_reason_first_some` | You knew %1$d of %2$d. Start from the beginning to fill in the rest. | `bodyMedium` |
| xếp vào chặng 1, không đúng câu nào | `StageEvidence`, lý do | Chặng này đều là phần mới với bạn. Học từ đầu là vừa sức. | `placement_reason_first_none` | Everything in this stage is new to you. Starting from the beginning is just right. | `bodyMedium` |
| chưa đủ câu | `StageEvidence`, lý do | Chưa đủ câu để xét chặng này, nên học từ đây cho chắc. | `placement_reason_not_enough` | There were not enough questions to judge this stage, so start here to be safe. | `bodyMedium` |
| đạt mọi chặng đã kiểm | Dòng sau các thẻ | Chặng 3 chưa kiểm. | `placement_result_next_untested` | Stage %1$d was not tested. | `bodyMedium` |
| đạt mọi chặng đã kiểm, có thi vượt | Cùng dòng | Thấy dễ thì bạn thi vượt. | `placement_result_try_checkpoint` | If it feels easy, take a test to skip it. | `bodyMedium` |
| hết chặng miễn phí | `FocusBand`, tiêu đề | Bạn đã vượt các chặng được kiểm | `placement_result_all_title` | You passed every stage we tested | `headlineLarge` |
| hết chặng miễn phí | Tiêu đề phụ | Phần đã kiểm | `placement_result_tested` | What we tested | `titleMedium` |
| hết chặng miễn phí | Dòng sau các thẻ | Bạn đạt hết phần đã kiểm, nên mọi bài của chặng 1 và 2 đều mở. Ôn lại chặng 2, hay chọn bài bất kỳ của hai chặng này ở trang Học. | `placement_result_all_message` | You passed everything we tested, so all lessons in stages %1$d and %2$d are open. Review stage %2$d, or pick any of these lessons on the Learn tab. | `bodyMedium` |
| hết chặng miễn phí | `AppButton` | Ôn lại chặng 2 | `placement_action_review_stage` | Review stage %1$d | `labelLarge` |
| result | `FactRow` | Bài này chưa kiểm nói và viết chữ | `placement_result_untested_skills` | Speaking and writing were not tested | `titleSmall` |
| result, trừ khi lý do là `no_next_unit`, khóa không có chặng đó, hay đã hiện "Chặng 3 chưa kiểm." | `FactRow`, chi tiết | Từ chặng 3 trở đi cũng chưa kiểm. | `placement_result_untested_stages` | Stage %1$d and later were not tested either. | `bodyMedium` |
| result | `AppButton` | Học chặng 2 | `placement_action_start_stage` | Start stage %1$d | `labelLarge` |
| result | Dòng trên nút phụ | Các chặng sau sẽ khóa lại, rồi mở dần khi bạn học xong từng chặng. | `placement_restart_note` | Later stages will lock again and open as you finish each one. | `bodyMedium` |
| result, có thi vượt | Cùng dòng | Các chặng sau sẽ khóa lại, rồi mở dần khi bạn học xong hay thi vượt từng chặng. | `placement_restart_note_checkpoint` | Later stages will lock again and open as you finish each one or pass its test. | `bodyMedium` |
| result | `AppButton` | Bắt đầu từ chặng 1 | `placement_action_restart` | Start from stage 1 | `labelLarge` |
| error | `StateMessage`, tiêu đề | Không tải được bài kiểm tra | `placement_error_title` | Could not load the placement test | `titleLarge` |
| error | `StateMessage` | Bạn thử lại, hoặc học từ bài 1. | `placement_error_message` | Try again, or start with lesson 1. | `bodyLarge` |
| error, có thi vượt | `StateMessage` | Bạn thử lại, hoặc học từ bài 1 rồi thi vượt các chặng đã biết. | `placement_error_message_checkpoint` | Try again, or start with lesson 1 and take tests to skip stages you know. | `bodyLarge` |
| error, chưa xếp được, hết hạn, chưa có bài | `AppButton` | Học từ bài 1 | `placement_action_first_lesson` | Start with lesson 1 | `labelLarge` |
| chưa xếp được chặng | `StateMessage`, tiêu đề | Chưa xếp được chặng | `placement_submit_error_title` | Could not find your stage | `titleLarge` |
| chưa xếp được chặng, còn gửi lại được | `StateMessage` | Các câu trả lời của bạn vẫn còn. Bạn gửi lại nhé. | `placement_submit_error_message` | Your answers are still here. Please send them again. | `bodyLarge` |
| chưa xếp được chặng, còn gửi lại được | `AppButton` | Gửi lại | `exercise_action_resend` | (bảng chữ bài học) | `labelLarge` |
| chưa xếp được chặng, chỉ làm lại được | `StateMessage` | Bài vừa làm không dùng được nữa. Bạn làm lại nhé, khoảng 3 phút. | `placement_retake_message` (p) | The test you just took can no longer be used. Please take it again. It takes about %1$d minutes. | `bodyLarge` |
| chưa xếp được chặng, chỉ làm lại được | `AppButton` | Làm lại bài kiểm tra | `placement_action_retake` | Retake the test | `labelLarge` |
| hỏi lại khi bỏ bài đang chờ xếp chặng | `AppDialog`, tiêu đề | Bỏ bài kiểm tra này? | `placement_abandon_title` | Give up this test? | `titleLarge` |
| hỏi lại khi bỏ bài đang chờ xếp chặng | `AppDialog` | Bạn sẽ học từ bài 1. Muốn được xếp chặng thì phải làm lại bài kiểm tra. | `placement_abandon_message` | You will start with lesson 1. To find your stage, you would have to take the test again. | `bodyLarge` |
| hỏi lại, trên màn đang xếp chặng | `AppButton` | Chờ tiếp | `placement_abandon_wait` | Keep waiting | `labelLarge` |
| hỏi lại, trên màn chưa xếp được chặng | `AppButton` | Ở lại | `placement_abandon_stay` | Stay | `labelLarge` |
| hỏi lại khi bỏ bài đang chờ xếp chặng | `AppButton` | Học từ bài 1 | `placement_action_first_lesson` | (đã có ở trên) | `labelLarge` |
| hết hạn | `StateMessage`, tiêu đề | Bài kiểm tra đã hết hạn | `placement_expired_title` | This test has expired | `titleLarge` |
| hết hạn | `StateMessage` | Bạn làm lại từ câu 1, hoặc học từ bài 1. | `placement_expired_message` | Take a new test from question 1, or start with lesson 1. | `bodyLarge` |
| hết hạn | `AppButton` | Làm lại từ câu 1 | `placement_action_restart_test` | Take a new test | `labelLarge` |
| chưa có bài kiểm tra | `StateMessage`, tiêu đề | Chưa làm được bài kiểm tra lúc này | `placement_unavailable_title` | The placement test is not available right now | `titleLarge` |
| chưa có bài kiểm tra | `StateMessage` | Bạn học từ bài 1 nhé. | `placement_unavailable_message` | Start with lesson 1 for now. | `bodyLarge` |
| chưa có bài kiểm tra, có thi vượt | `StateMessage` | Bạn học từ bài 1, thấy dễ thì thi vượt chặng. | `placement_unavailable_message_checkpoint` | Start with lesson 1. If it feels easy, take a test to skip the stage. | `bodyLarge` |

Số câu đúng nằm ở góc phải của thẻ, nên câu lý do không lặp lại "Đúng 5/6 câu." (KB-11). TalkBack đọc cả thẻ thành một câu: "Chặng 1. Đúng 5/6 câu. Bạn đã biết...". Số trong "Đúng 5/6 câu" chỉ đếm câu được tính; câu bỏ qua vì không có tiếng không nằm trong mẫu số.

**Nhãn đọc cho trình đọc màn hình**

| Màn | Phần tử | Chữ | Khóa | Tiếng Anh |
| --- | --- | --- | --- | --- |
| GoalScreen | `GoalOption`, trạng thái chọn do hệ thống đọc | 10 phút, 1 tới 2 bài | `onboarding_goal_option_description` (p) | %1$d minutes, %2$s |
| GoalScreen, StartPointScreen | Số bước | Bước 1 trên 2 | `onboarding_step_description` | Step %1$d of %2$d |
| StartPointScreen | Nút quay lại | Quay lại | `onboarding_back_description` | Back |
| PlacementScreen loading, error | Nút đóng | Thoát bài kiểm tra | `placement_exit_description` | Exit the placement test |
| PlacementScreen loading | Khung chờ | Đang tải | `placement_loading` | (đã có ở trên) |
| PlacementScreen question | Nút đóng | Thoát bài | `exercise_exit_description` | (bảng chữ bài học) |

### 2.2. Nội dung mẫu, không đưa vào strings.xml

Dữ liệu do máy chủ trả (ADR-1001), chỉ nằm trong dữ liệu giả và screenshot test: tên chặng "Hỏi và trả lời"; câu hỏi 这是什么？ (zhè shì shénme) và ba lựa chọn "Đây là sách.", "Đây là cái gì?", "Bạn là ai?"; số câu, số câu đúng, số chặng; số phút của một bài. "12 câu" ở màn điểm bắt đầu là mức tối đa app biết trước (spec, mục 9), vì bộ câu chưa tải.

### 2.3. Chỗ thiết kế lệch spec, làm theo spec

Bảng chữ ở mục 2.1 đã ghi chữ theo cột bên phải. Screenshot test chụp theo cột bên phải.

| Màn | Thiết kế | Làm theo spec |
| --- | --- | --- |
| `GoalScreen` | Luôn có "Đổi lúc nào cũng được trong Cài đặt" | Chỉ hiện khi Cài đặt đã có chỗ sửa mục tiêu; chưa có thì `FactRow` chỉ có dòng đầu (KB-2, lát 4) |
| `GoalScreen` | Luôn có "Đã có tài khoản? Đăng nhập" | Chỉ hiện khi feature đăng nhập đã có và người học chưa đăng nhập (KB-5, lát 4) |
| `GoalScreen` | Không có dòng về mã khách và chính sách | Thêm trong phần cuộn được (KB-2). Đã đăng nhập thì bỏ câu mã khách; chưa có địa chỉ trang chính sách thì bỏ lối mở |
| `GoalScreen`, khung nhỏ | Nút đáy cắt ngang dòng "Đổi lúc nào..." | Phần trên cuộn được, cuộn hết thì đọc đủ (KB-13) |
| `StartPointScreen` | "12 câu, khoảng 3 phút" | "Tối đa 12 câu, khoảng 3 phút", vì bài có thể dừng sớm |
| `StartPointScreen` | "Vẫn chọn được chặng thấp hơn" | "Làm xong vẫn chọn học từ đầu được". Không có bảng chọn chặng |
| `StartPointScreen` | Không nói có câu cần nghe | Thêm dòng chi tiết về bật tiếng (KB-3); thẻ cao thêm |
| `StartPointScreen`, khung nhỏ | Bỏ hai dòng "Chỉ nghe, đọc và nghĩa" và "Vẫn chọn được chặng thấp hơn" | Giữ hai dòng, màn cuộn |
| `StartPointScreen`, khung nhỏ | Nút "Học bài 1" nằm trong thẻ, cuộn theo thẻ | Ghim ở đáy khi nội dung không vừa khung (KB-13, mục 6) |
| `StartPointScreen` | Dãy bốn ô chặng | Hình trang trí, không phải số chặng thật; TalkBack không đọc |
| `PlacementScreen_loading` | "Đang tải 12 câu hỏi" | "Đang tải câu hỏi" |
| `PlacementScreen_question` | "Không chắc thì chọn “Tôi chưa học”" | "Chưa học thì chọn “Tôi chưa học”", để người biết lờ mờ không tự hạ bậc |
| `PlacementScreen_question` | Nút "Pinyin" đang bật, pinyin hiện sẵn | Câu hỏi về nghĩa: pinyin ẩn lúc vào câu, người học bấm mới hiện (KB-9). Ảnh là lúc đã bấm; cần thêm ảnh chuẩn cho lúc vào câu |
| `PlacementScreen_result` | "Còn 4 câu sai hoặc chưa học." | Lời theo bảng ở KB-11, không có chữ "sai" |
| `PlacementScreen_result` | "Bạn đã biết phần lớn chặng này." | Thêm "không cần học lại" (KB-11) |
| `PlacementScreen_result` | "Bắt đầu từ chặng 1" không nói hệ quả | Thêm câu nói trước việc các chặng sau khóa lại (KB-11); vùng nút cao thêm |
| `PlacementScreen_result` | Luôn có "Bắt đầu từ chặng 1" | Bỏ khi được xếp vào chặng 1 |
| `PlacementScreen_result` | Luôn có "Từ chặng 3 trở đi cũng chưa kiểm." | Ẩn khi lý do là `no_next_unit`, khi khóa không có chặng đó, hay khi đã có dòng "Chặng 3 chưa kiểm." để không nói hai lần |
| `PlacementScreen_error` | "rồi thi vượt chặng sau" | Chỉ nói khi bài thi vượt đã có |
| `PlacementScreen_error` | "Máy chủ chưa trả lời." | Bỏ câu này: màn hiện cả khi chỉ một file không tải được hay mất mạng (KB-8), lúc đó câu này sai |
| Mọi màn, bản tối | Đề xuất mục 7.6 ghi không dựng | Dùng bản tối trong gói để đối chiếu (KB-13) |

Hai dòng "Pinyin" và "Máy chủ chưa trả lời" là chỗ lệch tìm thấy khi lập gói, chưa có ở mục 4 của spec.

## 3. Ánh xạ sang hệ thống thiết kế

Số liệu ở [components.md của bài học](../../lesson/design/context/components.md) và [phần thêm](context/components.md). Tên thành phần mới là đề xuất, plan có thể đổi.

| Phần tử trên thiết kế | Thành phần trong code | Lát |
| --- | --- | --- |
| Dải đầu nền xanh, bốn đường thanh | `FocusBand` (mới, trong feature), `ToneContour` (có sẵn) cao 32, màu `toneNOnFocus` | 1 |
| Bốn mức mục tiêu | `GoalOption` (mới, trong feature); là nhóm chọn một. Dấu chọn 24 dp nền `primary` là biến thể [info], `StatusBadge` có sẵn chưa có | 1 |
| Biểu tượng kèm một, hai dòng chữ | `FactRow` (mới, `:core:designsystem`; lộ trình, bài học và ôn tập cũng dùng) | 1 |
| Hai lựa chọn điểm bắt đầu | `RouteCard`, `StageStops` (mới, trong feature); nút trong thẻ xanh là `AppButton` kiểu `Focus` | 2 |
| Thẻ lý do | `StageEvidence` (mới, trong feature) | 2 |
| Câu hỏi | `LessonTopBar`, `ToneWord`, `AnswerOption`, `AppChip`, `ListenPrompt` (có sẵn) | 2 |
| Khung chờ, màn lỗi | `TopBar`, `Skeleton`, `StateMessage` (có sẵn) | 2 |
| Hộp hỏi lại | `AppDialog` (`:core:designsystem`, ticket T-037) | 2 |
| Nút | `PrimaryButton`, `AppButton` (có sẵn) | 1 |

- **Cần thêm vào `:core:designsystem`:** chỉ `FactRow`, và trạng thái đang xử lý của nút chính, nút phụ nếu lúc làm lát 1 vẫn chưa có. Đổi module core là thay đổi rủi ro cao.
- Màu, kiểu chữ, khoảng cách, bán kính của bảy màn đều đã có trong code.

**Tài nguyên trong `handoff/`:** 2 biểu tượng chỉ màn điểm bắt đầu dùng. Hình minh họa: không có, mọi hình do app vẽ.

| Biểu tượng | Nơi lấy | Đã có trong `:core:designsystem` |
| --- | --- | --- |
| `ic_headphones`, `ic_swap_horiz` | [handoff/](handoff/) | Chưa |
| `ic_schedule`, `ic_info` | [handoff của bài học](../../lesson/design/handoff/) | Chưa |
| `ic_arrow_back` | [handoff của lộ trình](../../path/design/handoff/) | Chưa |
| `ic_check`, `ic_close`, `ic_cloud_off`, `ic_error`, `ic_visibility` | | Rồi |

Nguồn, giấy phép và cách chuyển sang VectorDrawable: như mục 3 của [lộ trình](../../path/design/README.md).

## 4. Luồng thao tác

- `GoalScreen`: "Tiếp tục" sang `StartPointScreen`; quay lại thì đóng app. Khi tắt bài kiểm tra, "Học bài 1" vào thẳng bài.
- `StartPointScreen`: "Học bài 1" lưu rồi vào bài 1; "Kiểm tra đầu vào" sang `PlacementScreen_loading`, tải xong tự vào câu 1, lỗi thì sang `_error`.
- `PlacementScreen_question`: hết bài hay hết một nhóm dưới 80% thì nộp, rồi sang `_result`. Nút đóng về `StartPointScreen`, hỏi lại khi đã qua ít nhất một câu.
- `PlacementScreen_result`: "Học chặng 2" vào bài đầu của chặng 2; "Bắt đầu từ chặng 1" vào bài 1; quay lại thì về trang Học.

## 5. Vị trí quảng cáo

Không có. Bản 1 không có quảng cáo (ADR-1006).

## 6. Chuyển sang Compose

Quy tắc chung (phải giống, được phép khác, trạng thái nhấn) như mục 6 của [lộ trình](../../path/design/README.md). Quy tắc chọn cỡ của từ hỏi lớn như mục 6 của [bài học](../../lesson/design/README.md). Riêng feature này:

- **Khung nhỏ và chữ lớn:** vùng nút ghim đáy, phần trên cuộn. Phần cao thừa ở thẻ "Mới bắt đầu" (hàng bốn đường thanh) co về 0 trước, rồi màn mới cuộn. Ảnh `StartPointScreen` không có vùng ghim. Đã chốt (AI theo ADR-1008, 2027-01-02): khi nội dung không vừa khung thì nút chính "Học bài 1" tách khỏi thẻ "Mới bắt đầu", ghim ở đáy trên nền `focus`, hai thẻ cuộn phía trên; dòng báo chưa lưu được nằm ngay trên nút ghim (KB-6, KB-13). Khung vừa nội dung thì giữ như ảnh.
- **Hai nút cạnh nhau** ở câu hỏi xếp chồng khi không đủ chỗ.
- **Trang trí:** bốn đường thanh và dãy ô chặng không có ngữ nghĩa.

## 7. Tiêu chí khi duyệt

AI soát gói khi lập; ô chưa đánh dấu là phần chưa kiểm được ở bước thiết kế.

- [x] Đủ các màn mà spec mục 4 liệt kê, cả sáng và tối.
- [x] Vùng quảng cáo: không có.
- [x] Giao diện và nội dung không được thiết kế để thu hút chủ yếu trẻ em.
- [ ] Dùng đúng màu, chữ, khoảng cách, thành phần của hệ thống thiết kế.
- [ ] Chữ đúng bảng chữ, không bị cắt hay tràn.
- [ ] Bố cục và thứ tự thành phần giống bản mẫu; lệch về vị trí không quá một bước lưới 4 dp, trừ các chỗ ở mục 2.3.
- [ ] Vùng chạm đủ lớn (ít nhất 48 dp), chữ dễ đọc.
- [ ] Dùng được ở màn hình thấp (360 x 640): nội dung cuộn được, chữ không chồng nhau, nút chính không bị che hay cắt.

## 8. Kết quả đối chiếu

Chưa có. Chạy `scripts/design-compare.sh onboarding` khi đã có ảnh chuẩn screenshot.
