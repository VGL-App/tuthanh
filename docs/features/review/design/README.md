---
feature: review
status: approved             # draft | approved
spec: features/review/spec.md
tool: figma
link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y
designer: AI
approved_by: AI theo ADR-1008
approved_at: 2027-01-02
---

# THIẾT KẾ: ÔN TẬP, SỔ LỖI SAI, TỪ ĐÃ LƯU

<!--
Quy trình: docs/ops/design-workflow.md. Quyết định: ADR-0008, ADR-0020.
screens/ và context/ do script sinh từ HTML nguồn của bản thiết kế, không sửa tay.
Thành phần dùng chung nằm ở ../../lesson/design/context/components.md, phần thêm ở context/components.md.
Phiên tự chạy chỉ đọc thư mục này, không mở Figma.
-->

**Duyệt.** AI tự duyệt theo ADR-1008. Dev chưa xem riêng gói này.

**Chỗ thiết kế lệch spec thì làm theo spec.** Danh sách ở mục 2.3. Ảnh trong `screens/` giữ nguyên như thiết kế, nên ảnh so sánh sẽ lệch ở đúng các chỗ đó.

## 1. Các màn hình và trạng thái

Mỗi màn có ảnh `screens/<tên>_light.png` và số liệu cùng tên trong `context/`; bốn màn ghi "có" ở cột Bản tối có thêm `_dark`.

| Màn hình (composable) | Trạng thái | Tên, bỏ `_light`, `_dark` | Node Figma (bản sáng) | Bản tối | Kịch bản | Lát |
| --- | --- | --- | --- | --- | --- | --- |
| `ReviewScreen` | Khung chờ | `ReviewScreen_loading` | `1:8665` | | KB-1 | 1 |
| `ReviewScreen` | Chưa có từ đến hạn, bảy ngày tới | `ReviewScreen_empty` | `1:8727` | | KB-2 | 1 |
| `ReviewScreen` | Có từ đến hạn | `ReviewScreen_due` | `1:8855` | có | KB-1 | 1 |
| `ReviewScreen` | Mặt trước, hỏi nghĩa | `ReviewScreen_card-front` | `1:8967` | có, node `1:15607` | KB-4, KB-5, KB-17 | 1 |
| `ReviewScreen` | Mặt sau, tự chấm nghĩa | `ReviewScreen_card-back` | `1:9013` | có | KB-5 | 1 |
| `ReviewScreen` | Mặt trước, hỏi cách đọc | `ReviewScreen_card-reading` | `1:9083` | | KB-6, KB-7 | 1 |
| `ReviewScreen` | Mặt sau, nghe mẫu rồi tự chấm | `ReviewScreen_card-reading-back` | `1:9129` | | KB-6, KB-7 | 1 |
| `ReviewScreen` | Viết chữ rồi tự chấm | `ReviewScreen_card-writing` | `1:9194` | | KB-12 | 5 |
| `ReviewScreen` | Kết quả lượt ôn | `ReviewScreen_done` | `1:9270` | có | KB-8, KB-10 | 1 |
| `ReviewScreen` | Không tải được phần ôn | `ReviewScreen_error` | `1:9387` | | KB-3 | 1 |
| `MistakesScreen` | Câu sai theo kỹ năng | `MistakesScreen_list` | `1:9437` | | KB-13, KB-14 | 4 |
| `MistakesScreen` | Sổ trống | `MistakesScreen_empty` | `1:9547` | | KB-13 | 4 |
| `SavedWordsScreen` | Từ đã lưu, bỏ lưu | `SavedWordsScreen_list` | `1:9579` | | KB-15, KB-16 | 3 |
| `SavedWordsScreen` | Không có từ nào đã lưu | `SavedWordsScreen_empty` | `1:9707` | | KB-15 | 3 |

Tổng cộng 18 ảnh: 14 sáng, 4 tối.

- **Bản tối:** KB-17 chỉ đòi `ReviewScreen_card-front` khớp bản thiết kế tối; ba ảnh tối còn lại để đối chiếu thêm. Bản tối giống hệt bản sáng về bố cục, chỉ khác giá trị màu. Màn không có ảnh tối vẫn phải dùng màu tối của theme.
- **Node Figma:** ngoài `ReviewScreen_card-front`, bản tối không có node; ảnh và số liệu lấy từ HTML nguồn. Mã node ghép theo thứ tự các lô đẩy, chưa mở Figma để kiểm; thấy khác tên màn thì tin tên màn, ảnh và số liệu trong gói.
- **Khung thấp 360 x 640:** ảnh `_small` không thuộc gói này, nhưng screenshot test ở khung `w360dp-h640dp-xxhdpi` vẫn bắt buộc cho mỗi màn, ở trạng thái nhiều nội dung nhất (`CLAUDE.md`, mục Viết một feature mới).
- **Điện thoại gập:** không dựng frame `_unfolded` ở bản 1 (`docs/research/proposal.md`, mục 7).

**Trạng thái có trong spec mà chưa có thiết kế.** Dựng bằng thành phần có sẵn; chữ ở mục 2.1, cột Màn ghi cùng tên trạng thái.

| Trạng thái | Cách dựng |
| --- | --- |
| Đến hạn nhiều hơn một lượt (KB-1) | `ReviewScreen_due`; `ScoreLine` là "Lượt này", số lớn, "từ"; dòng phụ nói tổng số từ |
| Chưa cập nhật được phần ôn (KB-1) | `InfoCard` như dòng báo ở lộ trình, đầu phần nội dung, kèm nút "Thử lại"; nội dung cũ vẫn hiện. Vừa gửi xong kết quả ôn mà tải lỗi thì chỉ có dòng này |
| Kết quả ôn đang gửi, hay vừa gửi xong và đang tải lại (KB-1, KB-9) | `ReviewScreen_due`, `Skeleton` ở chỗ `DuePanel` và phần "Lượt này hỏi gì", không có nút "Ôn" |
| Chưa gửi được kết quả, ở trang (KB-11) | `InfoCard` thay `DuePanel` và phần "Lượt này hỏi gì", nút chính "Gửi lại"; vẫn có lối vào sổ lỗi sai và từ đã lưu |
| Chưa có từ để ôn (KB-2) | `ReviewScreen_empty`, bỏ câu lần ôn tới và biểu đồ |
| Lần ôn tới xa hơn bảy ngày (KB-2) | `ReviewScreen_empty`, bỏ tiêu đề và biểu đồ, giữ câu lần ôn tới |
| Bài tiếp có kết quả chưa gửi được (KB-2) | `ReviewScreen_empty`, bỏ câu "Giờ bạn có thể học bài mới.", thêm `InfoCard` dưới câu mở đầu, nút chính "Gửi lại" |
| Tải lượt ôn (KB-4) | Như `LessonScreen_loading`: nút thoát và khung chờ, không có bốn tab |
| Không tải được lượt ôn, lượt luyện (KB-4, KB-14) | Như `LessonScreen_error`: nút thoát, `StateMessage` kiểu lỗi, nút "Thử lại" |
| Chữ có nhiều cách đọc (KB-5, KB-6) | Mặt trước thêm pinyin (`pinyinLarge`) hay nghĩa (`titleLarge`) dưới chữ Hán, cách 16 (md) |
| Thiếu giọng mẫu (KB-7) | `AudioButton` ở trạng thái đang tải hay lỗi tải; lời trên thẻ đổi theo mục 2.1. Từ vốn không có file tiếng thì bỏ hẳn `AudioButton` |
| Hỏi lại từ quên (KB-8) | Thẻ như cũ; "Hỏi lại 1/3" ở chỗ số tiến độ, thanh tiến độ giữ đầy |
| Dừng ôn? (KB-9, KB-14, KB-16) | `AppDialog` như `LessonScreen_exit-dialog`, lời khác |
| Kết quả đang chờ máy chủ (KB-10) | `ReviewScreen_done`, `Skeleton` ở chỗ hai dòng lần ôn tới và chuỗi ngày, nút chính cũng là khung chờ |
| Còn từ đến hạn hôm nay (KB-10) | `ReviewScreen_done`, dòng lần ôn tới và nút chính khác lời |
| Chưa gửi được kết quả, ở màn kết quả (KB-11) | `ReviewScreen_done`, `InfoCard` thay hai dòng lần ôn tới và chuỗi ngày, nút chính "Gửi lại" |
| Viết đủ nét, có đề xuất (KB-12) | Dòng dưới ô viết đổi lời; cả hai nút bấm được |
| "Quên" lúc chưa viết xong (KB-12) | Chữ mẫu đầy đủ trong `WritingPad`, một nút "Tiếp tục" thay hai nút |
| Bỏ qua thẻ viết (KB-12) | `AppButton` kiểu `Text` dưới hai nút "Quên", "Nhớ", cao 52 |
| Không tải được nét của chữ (KB-12) | `InfoCard` ở chỗ `WritingPad`, kèm "Thử lại"; "Bỏ qua thẻ này" vẫn ở đáy, "Nhớ" mờ |
| Khung chờ và lỗi của sổ lỗi sai, từ đã lưu (KB-13, KB-15) | Như `ReviewScreen_loading`, `ReviewScreen_error`, không có bốn tab, `TopBar` có nút quay lại |
| Không câu nào luyện lại được (KB-14) | `MistakesScreen_list`, dòng chữ `bodyMedium` ở chỗ nút |
| Làm câu sai (KB-14) | Khung câu hỏi của bài học, như `LessonScreen_review-mistakes`; mọi chữ là khóa `exercise_` |
| Luyện xong câu sai (KB-14) | Như `ReviewScreen_done`, không có danh sách từ quên; một nút chính "Về sổ lỗi sai", không có nút phụ |
| Chưa bỏ lưu được, chưa lưu lại được (KB-15) | Dòng nhỏ của chính từ đó đổi lời, màu `error` |

## 2. Bảng chữ

Quy ước như mục 2 của [lộ trình](../../path/design/README.md): cột Chữ vào `values-vi/`, cột Tiếng Anh vào `values/`; dấu (p) là `plurals`; con số và tên trong cột Chữ là ví dụ. Khóa `exercise_` ghi ở bảng chữ của [bài học](../../lesson/design/README.md), khóa `home_tab_` ở bảng chữ của [lộ trình](../../path/design/README.md). Chữ trong bảng đã theo spec; chỗ khác ảnh ghi ở mục 2.3. Cột Màn bỏ tiền tố tên màn.

### 2.1. Chữ cố định của giao diện

**Trang Ôn tập (`ReviewScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| loading, due, empty, error | `BottomNav` | Học | `home_tab_learn` | (bảng chữ lộ trình) | `labelMedium` |
| loading, due, empty, error | `BottomNav` | Ôn tập | `home_tab_review` | (bảng chữ lộ trình) | `labelMedium` |
| loading, due, empty, error | `BottomNav` | Luyện | `home_tab_practice` | (bảng chữ lộ trình) | `labelMedium` |
| loading, due, empty, error | `BottomNav` | Tôi | `home_tab_profile` | (bảng chữ lộ trình) | `labelMedium` |
| loading, due, empty, error | `TopBar` | Ôn tập | `review_title` | Review | `titleLarge` |
| due | `DuePanel`, số lớn | 12 | (số thường) | | `displayLarge` |
| due | `DuePanel`, cạnh số | từ đến hạn | `review_due_label` (p) | words due; `one`: word due | `titleSmall` |
| due | `DuePanel`, dòng phụ | Khoảng 3 phút | `review_due_minutes` (p) | About %1$d minutes | `bodyMedium` |
| nhiều hơn một lượt | `DuePanel`, trước số | Lượt này | `review_session_label` | This session | `titleSmall` |
| nhiều hơn một lượt | `DuePanel`, sau số | từ | `review_session_unit` (p) | words; `one`: word | `titleSmall` |
| nhiều hơn một lượt | `DuePanel`, dòng phụ | Khoảng 5 phút. Tổng cộng 45 từ đến hạn | `review_due_total` (p) | %1$s. %2$d words due in total | `bodyMedium` |
| due | Tiêu đề phụ | Lượt này hỏi gì | `review_skills_title` | In this session | `titleMedium` |
| due, card-front, card-back, done | `SkillRow`, `SkillTag` | Nghĩa | `review_skill_meaning` | Meaning | `titleSmall`, `labelLarge` |
| due | `SkillRow`, chi tiết | Thấy chữ, nhớ nghĩa | `review_skill_meaning_detail` | See the word, recall its meaning | `bodyMedium` |
| due, card-reading, done, sổ lỗi sai | `SkillRow`, `SkillTag`, `SkillHeader` | Cách đọc | `review_skill_pinyin` | Pronunciation | `titleSmall`, `labelLarge`, `titleMedium` |
| due | `SkillRow`, chi tiết | Thấy chữ, đọc ra tiếng | `review_skill_pinyin_detail` | See the word, say it aloud | `bodyMedium` |
| due, card-writing, done, sổ lỗi sai | `SkillRow`, `SkillTag`, `SkillHeader` | Cách viết | `review_skill_writing` | Writing | `titleSmall`, `labelLarge`, `titleMedium` |
| due | `SkillRow`, chi tiết | Thấy nghĩa, viết chữ | `review_skill_writing_detail` | See the meaning, write the word | `bodyMedium` |
| due, empty, sổ lỗi sai | `SettingRow`, `TopBar` | Sổ lỗi sai | `mistakes_title` | Mistakes | `titleSmall`, `titleLarge` |
| due, empty | `SettingRow`, chi tiết | Chia theo kỹ năng | `review_entry_mistakes_detail` | Grouped by skill | `bodyMedium` |
| due, empty, sổ lỗi sai | `SettingRow`, `SkillHeader` | 8 câu | `mistakes_count` (p) | %1$d questions | `bodyMedium`, `labelMedium` |
| due, empty, từ đã lưu | `SettingRow`, `TopBar` | Từ đã lưu | `saved_title` | Saved words | `titleSmall`, `titleLarge` |
| due, empty | `SettingRow`, chi tiết | Từ bạn lưu trong bài học | `review_entry_saved_detail` | Words you saved in lessons | `bodyMedium` |
| due, empty | `SettingRow` | 4 từ | `review_word_count` (p) | %1$d words | `bodyMedium` |
| due | `AppButton` | Ôn 12 từ | `review_action_start` (p) | Review %1$d words | `labelLarge` |
| chưa cập nhật được phần ôn | `InfoCard` | Chưa cập nhật được phần ôn | `review_refresh_error` | Could not update your reviews | `titleSmall` |
| chưa cập nhật được phần ôn, error, không tải được nét và mọi màn lỗi | `AppButton` | Thử lại | `review_action_retry` | Try again | `labelLarge` |
| chưa gửi được kết quả ôn, ở trang và màn kết quả | `InfoCard` | Chưa gửi được kết quả ôn | `review_unsent_title` | Your review results have not been sent | `titleSmall` |
| chưa gửi được kết quả, từ lát 2 | `InfoCard`, chi tiết | Kết quả đã giữ trên máy. | `review_unsent_kept` | They are saved on this phone. | `bodyMedium` |
| chưa gửi được kết quả, của lượt ôn, lượt luyện và bài học | `AppButton` | Gửi lại | `exercise_action_resend` | (bảng chữ bài học) | `labelLarge` |
| empty | Tiêu đề | Chưa có từ đến hạn | `review_empty_title` | No words due yet | `headlineMedium` |
| empty | Dòng dưới tiêu đề, câu đầu | Lần ôn tới là ngày mai, 5 từ. | `review_empty_next` (p) | Your next review is %1$s, with %2$d words. | `bodyLarge` |
| empty, khi có bài học được và bài đó không có kết quả chờ gửi | Cùng dòng, câu sau | Giờ bạn có thể học bài mới. | `review_empty_can_learn` | You can take a lesson now. | `bodyLarge` |
| empty | Tiêu đề phụ | Từ đến hạn trong 7 ngày tới | `review_week_title` | Words due in the next 7 days | `titleMedium` |
| empty, done, sổ lỗi sai trống, từ đã lưu trống | `AppButton` | Học bài 3: Đây là cái gì? | `review_action_lesson` | Start lesson %1$d: %2$s | `labelLarge` |
| như trên, không còn bài học được | `AppButton` | Về trang Học | `review_action_learn_tab` | Go to the Learn tab | `labelLarge` |
| bài tiếp có kết quả chưa gửi được | `InfoCard` | Chưa gửi được kết quả | `review_lesson_unsent_title` | Your lesson result has not been sent | `titleSmall` |
| chưa có từ để ôn | Tiêu đề | Chưa có từ để ôn | `review_none_title` | No words to review yet | `headlineMedium` |
| chưa có từ để ôn | Dòng dưới tiêu đề | Học xong một bài, từ mới của bài sẽ vào lịch ôn. | `review_none_message` | Finish a lesson and its new words will join your review schedule. | `bodyLarge` |
| error | `StateMessage`, tiêu đề | Không tải được phần ôn | `review_error_title` | Could not load your reviews | `titleLarge` |
| error, không tải được lượt ôn | `StateMessage` | Lịch ôn của bạn vẫn còn. | `review_error_message` | Your review schedule is safe. | `bodyLarge` |

**Ngày và thứ, dùng ở cả ba màn**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| empty, done, từ đã lưu | Tham số ngày trong câu | ngày mai | `review_date_tomorrow` | tomorrow | theo câu |
| như trên, từ bảy ngày trở đi | Tham số ngày trong câu | ngày 20/1 | `review_date_day_month` | %1$s | theo câu |
| như trên, hai tới sáu ngày; `DueWeek` cho trình đọc | Tham số ngày trong câu | thứ Hai | `review_weekday_mon` | Monday | theo câu |
| như trên | Tham số ngày trong câu | thứ Ba | `review_weekday_tue` | Tuesday | theo câu |
| như trên | Tham số ngày trong câu | thứ Tư | `review_weekday_wed` | Wednesday | theo câu |
| như trên | Tham số ngày trong câu | thứ Năm | `review_weekday_thu` | Thursday | theo câu |
| như trên | Tham số ngày trong câu | thứ Sáu | `review_weekday_fri` | Friday | theo câu |
| như trên | Tham số ngày trong câu | thứ Bảy | `review_weekday_sat` | Saturday | theo câu |
| như trên | Tham số ngày trong câu | Chủ nhật | `review_weekday_sun` | Sunday | theo câu |
| empty | `DueWeek` | T2 | `review_weekday_short_mon` | Mon | `labelMedium` |
| empty | `DueWeek` | T3 | `review_weekday_short_tue` | Tue | `labelMedium` |
| empty | `DueWeek` | T4 | `review_weekday_short_wed` | Wed | `labelMedium` |
| empty | `DueWeek` | T5 | `review_weekday_short_thu` | Thu | `labelMedium` |
| empty | `DueWeek` | T6 | `review_weekday_short_fri` | Fri | `labelMedium` |
| empty | `DueWeek` | T7 | `review_weekday_short_sat` | Sat | `labelMedium` |
| empty | `DueWeek` | CN | `review_weekday_short_sun` | Sun | `labelMedium` |

Tham số của `review_date_day_month` là ngày và tháng đã định dạng theo ngôn ngữ: "20/1", "Jan 20".

**Lượt ôn (`ReviewScreen_card-*`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| card-* | `LessonTopBar` | 5/12 | `exercise_progress` | (bảng chữ bài học) | `labelMedium` |
| hỏi lại từ quên | `LessonTopBar` | Hỏi lại 1/3 | `review_repeat_progress` | Again %1$d/%2$d | `labelMedium` |
| card-front | Tiêu đề thẻ | Từ này nghĩa là gì? | `exercise_choose_meaning_title` | (bảng chữ bài học) | `titleMedium` |
| card-front | Dưới chữ Hán | Nhớ nghĩa rồi lật thẻ. | `review_card_meaning_hint` | Recall the meaning, then flip the card. | `bodyLarge` |
| card-front, card-reading | `AppButton` | Lật thẻ | `review_action_flip` | Flip card | `labelLarge` |
| card-back | Tiêu đề thẻ | Bạn có nhớ đúng nghĩa không? | `review_card_meaning_check` | Did you recall the meaning correctly? | `titleMedium` |
| card-back, Hán Việt lệch nghĩa | `HanVietNote` | Hán Việt lệch nghĩa | `exercise_hanviet_mismatch_label` | (bảng chữ bài học) | `labelMedium` |
| card-back, Hán Việt lệch nghĩa | `HanVietNote` | Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”. | `exercise_hanviet_mismatch` | (bảng chữ bài học) | `titleLarge` |
| card-back, Hán Việt cùng hay gần nghĩa | `HanVietNote` | Hán Việt | `exercise_hanviet_label` | (bảng chữ bài học) | `labelMedium` |
| card-back, card-reading-back, card-writing | `AppButton` | Quên | `review_action_forgot` | Forgot | `labelLarge` |
| card-back, card-reading-back, card-writing | `AppButton` | Nhớ | `review_action_remembered` | Remembered | `labelLarge` |
| card-reading | Tiêu đề thẻ | Từ này đọc thế nào? | `exercise_choose_pinyin_title` | (bảng chữ bài học) | `titleMedium` |
| card-reading | Dưới chữ Hán | Đọc lên rồi lật thẻ để nghe mẫu. | `review_card_reading_hint` | Say it aloud, then flip the card to hear the sample. | `bodyLarge` |
| card-reading, chưa tải được tiếng hay từ không có tiếng | Dưới chữ Hán | Đọc lên rồi lật thẻ để so. | `review_card_reading_hint_no_audio` | Say it aloud, then flip the card to compare. | `bodyLarge` |
| card-reading-back | Tiêu đề thẻ | Bạn có đọc đúng không? | `review_card_reading_check` | Did you say it correctly? | `titleMedium` |
| card-reading-back | Dưới nghĩa | Nghe mẫu rồi so với cách bạn vừa đọc. | `review_card_reading_compare` | Listen to the sample and compare it with how you said it. | `bodyLarge` |
| card-reading-back, chưa tải được tiếng | Dưới nghĩa | Chưa tải được giọng mẫu. So pinyin với cách bạn vừa đọc. | `review_card_reading_audio_failed` | The sample could not be loaded. Compare the pinyin with how you said it. | `bodyLarge` |
| card-reading-back, từ không có tiếng | Dưới nghĩa | So pinyin với cách bạn vừa đọc. | `review_card_reading_compare_pinyin` | Compare the pinyin with how you said it. | `bodyLarge` |
| card-writing | Tiêu đề thẻ | Viết chữ này | `review_card_writing_title` | Write this character | `titleMedium` |
| card-writing | `AppChip` | Gợi ý | `exercise_action_hint` | (bảng chữ bài học) | `labelMedium` |
| card-writing | `AppChip` | Viết lại | `exercise_action_write_again` | (bảng chữ bài học) | `labelMedium` |
| card-writing | `WritingPad` | Nét 5/6 | `exercise_write_stroke_progress` | (bảng chữ bài học) | `titleSmall` |
| card-writing | `WritingPad`, chi tiết | Viết đủ nét thì app đề xuất Quên hay Nhớ. Bạn sửa được. | `review_write_hint` | Write every stroke and the app suggests Forgot or Remembered. You can change it. | `bodyMedium` |
| viết đủ nét | `WritingPad`, chi tiết | App đề xuất: Nhớ | `review_write_suggest_remembered` | Suggested: Remembered | `bodyMedium` |
| viết đủ nét | `WritingPad`, chi tiết | App đề xuất: Quên | `review_write_suggest_forgot` | Suggested: Forgot | `bodyMedium` |
| "Quên" lúc chưa viết xong | `AppButton` | Tiếp tục | `exercise_action_continue` | (bảng chữ bài học) | `labelLarge` |
| card-writing | `AppButton` | Bỏ qua thẻ này | `review_action_skip_card` | Skip this card | `labelLarge` |
| không tải được nét | `InfoCard` | Chưa tải được nét chữ | `review_write_load_error` | Strokes could not be loaded | `titleSmall` |
| không tải được lượt ôn | `StateMessage`, tiêu đề | Không tải được lượt ôn | `review_session_error_title` | Could not load this session | `titleLarge` |
| dừng ôn | `AppDialog`, tiêu đề | Dừng ôn? | `review_exit_title` | Stop reviewing? | `titleLarge` |
| dừng ôn | `AppDialog`, câu đầu | Đã ôn 5 trong 12 từ. | `review_exit_progress` (p) | You reviewed %1$d of %2$d words. | `bodyLarge` |
| dừng ôn, lượt từ đến hạn | `AppDialog`, câu sau | 7 từ còn lại vẫn đến hạn. | `review_exit_remaining` (p) | The other %1$d words are still due. `one`: The other %1$d word is still due. | `bodyLarge` |
| dừng ôn | `AppButton` | Ôn tiếp | `review_exit_stay` | Keep reviewing | `labelLarge` |
| dừng ôn, dừng luyện | `AppButton` | Dừng | `review_exit_confirm` | Stop | `labelLarge` |
| cài đặt, từ lát 5 | `SettingRow` trong Cài đặt | Hỏi cách viết | `review_setting_writing` | Ask me to write words | `titleSmall` |

**Kết quả lượt ôn (`ReviewScreen_done`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| done | `DuePanel`, dòng đầu | Đã ôn xong 12 từ | `review_done_title` (p) | %1$d words reviewed | `titleMedium` |
| done | `ScoreLine`, số lớn | 9 | (số thường) | | `displayLarge` |
| done | `ScoreLine` | nhớ ngay | `review_done_remembered` | remembered right away | `titleSmall` |
| done | `ScoreLine` | quên | `review_done_forgotten` | forgotten | `titleSmall` |
| done | `FactRow` | Lần ôn tới: ngày mai, 5 từ | `review_done_next` (p) | Next review: %1$s, %2$d words | `titleSmall` |
| done, có từ quên và lần ôn tới là ngày mai | `FactRow`, chi tiết | Có cả 3 từ quên. | `review_done_next_forgotten` (p) | Includes all %1$d words you forgot. `one`: Includes the %1$d word you forgot. | `bodyMedium` |
| done | `FactRow` | Chuỗi 6 ngày | `review_done_streak` | %1$d-day streak | `titleSmall` |
| done | `FactRow`, chi tiết | Lượt ôn này đã tính cho hôm nay. | `review_done_counted` | This session counts for today. | `bodyMedium` |
| done, có từ quên | Tiêu đề phụ | 3 từ quên, đã hỏi lại ở cuối lượt | `review_done_forgotten_title` (p) | %1$d forgotten words, asked again at the end | `titleMedium` |
| done | `WordRow`, chi tiết | Nghĩa: hỏi lại đã nhớ | `review_done_repeat_remembered` | %1$s: remembered when asked again | `bodyMedium` |
| done | `WordRow`, chi tiết | Cách viết: hỏi lại vẫn quên | `review_done_repeat_forgotten` | %1$s: still forgotten when asked again | `bodyMedium` |
| còn từ đến hạn hôm nay | `FactRow` | Hôm nay còn 25 từ đến hạn | `review_done_still_due` (p) | %1$d words still due today | `titleSmall` |
| còn từ đến hạn hôm nay | `AppButton` | Ôn tiếp 20 từ | `review_action_next_session` (p) | Review %1$d more words | `labelLarge` |
| done | `AppButton` | Về trang ôn tập | `review_action_back` | Back to reviews | `labelLarge` |
| done của lượt từ đã lưu | `AppButton` | Về từ đã lưu | `saved_action_back` | Back to saved words | `labelLarge` |

**Sổ lỗi sai (`MistakesScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| list, có câu ngoài nhóm Nói; luyện xong mà có câu đúng chưa rời sổ | Đầu danh sách | Câu rời sổ khi bạn làm đúng ở hai ngày khác nhau. | `mistakes_rule` | A question leaves the list once you answer it correctly on two different days. | `bodyMedium` |
| list | `SkillHeader` | Đọc hiểu | `mistakes_group_reading` | Reading | `titleMedium` |
| list | `SkillHeader` | Nghe | `mistakes_group_listening` | Listening | `titleMedium` |
| list | `SkillHeader` | Nói | `mistakes_group_speaking` | Speaking | `titleMedium` |
| list | `SkillHeader` của nhóm Nói | 2 câu đã bỏ qua | `mistakes_skipped_count` (p) | %1$d questions skipped | `labelMedium` |
| list | Dưới `SkillHeader` của nhóm Nói | Câu nói rời sổ sau khi bạn nói một lần. | `mistakes_speaking_rule` | Speaking questions leave the list after you say them once. | `bodyMedium` |
| list | `MistakeRow`, chi tiết | Chọn nghĩa, chặng 2, bài 3 | `mistakes_row_detail` | %1$s, stage %2$d, lesson %3$d | `bodyMedium` |
| list, sổ có câu của hai khóa | `MistakeRow`, chi tiết | Chọn nghĩa, HSK 1, chặng 2, bài 3 | `mistakes_row_detail_course` | %1$s, HSK %2$d, stage %3$d, lesson %4$d | `bodyMedium` |
| list, câu từ bài thi vượt chặng | `MistakeRow`, chi tiết | Chọn nghĩa, bài thi chặng 1 | `mistakes_row_detail_checkpoint` | %1$s, stage %2$d test | `bodyMedium` |
| list, như trên, sổ có câu của hai khóa | `MistakeRow`, chi tiết | Chọn nghĩa, HSK 1, bài thi chặng 1 | `mistakes_row_detail_checkpoint_course` | %1$s, HSK %2$d, stage %3$d test | `bodyMedium` |
| list | Dạng bài `choose_meaning` | Chọn nghĩa | `mistakes_type_choose_meaning` | Choose the meaning | `bodyMedium` |
| list | `choose_image` | Chọn hình | `mistakes_type_choose_image` | Choose the picture | `bodyMedium` |
| list | `choose_pinyin` | Chọn pinyin | `mistakes_type_choose_pinyin` | Choose the pinyin | `bodyMedium` |
| list | `tone_contrast` | Nghe thanh | `mistakes_type_tone_contrast` | Hear the tone | `bodyMedium` |
| list | `match_pairs` | Ghép cặp | `mistakes_type_match_pairs` | Match pairs | `bodyMedium` |
| list | `true_false` | Đúng hay sai | `mistakes_type_true_false` | True or false | `bodyMedium` |
| list | `build_sentence` | Xếp câu | `mistakes_type_build_sentence` | Build a sentence | `bodyMedium` |
| list | `fill_blank` | Điền từ | `mistakes_type_fill_blank` | Fill in the blank | `bodyMedium` |
| list | `remove_extra` | Gạch từ thừa | `mistakes_type_remove_extra` | Cross out the extra word | `bodyMedium` |
| list | `type_pinyin` | Gõ pinyin | `mistakes_type_type_pinyin` | Type the pinyin | `bodyMedium` |
| list | `write_character` | Viết chữ | `mistakes_type_write_character` | Write the character | `bodyMedium` |
| list | `read_aloud` | Đọc to | `mistakes_type_read_aloud` | Read aloud | `bodyMedium` |
| list | `speak_hidden` | Nói cả câu | `mistakes_type_speak_hidden` | Say the whole sentence | `bodyMedium` |
| list | `dialogue` | Hội thoại | `mistakes_type_dialogue` | Dialogue | `bodyMedium` |
| list, dạng app chưa biết | Thay tên dạng bài | Dạng bài khác | `mistakes_type_other` | Other question type | `bodyMedium` |
| list | `AppButton` | Luyện lại 8 câu | `mistakes_action_practice` (p) | Practice %1$d questions | `labelLarge` |
| không câu nào luyện lại được | Ở chỗ nút | Bản app này chưa luyện lại được các câu trên. | `mistakes_unsupported` | This version of the app cannot practice these questions yet. | `bodyMedium` |
| empty | `StateMessage`, tiêu đề | Không có câu sai nào | `mistakes_empty_title` | No mistakes here | `titleLarge` |
| empty | `StateMessage` | Câu trả lời sai và câu nói bạn bỏ qua sẽ nằm ở đây, chia theo kỹ năng, để luyện lại. | `mistakes_empty_message` | Wrong answers and speaking questions you skip will appear here, grouped by skill, for you to practice. | `bodyLarge` |
| lỗi của sổ lỗi sai | `StateMessage`, tiêu đề | Không tải được sổ lỗi sai | `mistakes_error_title` | Could not load your mistakes | `titleLarge` |
| không tải được lượt luyện | `StateMessage`, tiêu đề | Không tải được lượt luyện | `mistakes_session_error_title` | Could not load this practice | `titleLarge` |
| dừng luyện | `AppDialog`, tiêu đề | Dừng luyện? | `mistakes_exit_title` | Stop practicing? | `titleLarge` |
| dừng luyện | `AppDialog` | Đã luyện 5 trong 8 câu. | `mistakes_exit_progress` (p) | You practiced %1$d of %2$d questions. | `bodyLarge` |
| dừng luyện | `AppButton` | Luyện tiếp | `mistakes_exit_stay` | Keep practicing | `labelLarge` |
| luyện xong | `DuePanel`, dòng đầu | Đã luyện 8 câu | `mistakes_done_title` (p) | %1$d questions practiced | `titleMedium` |
| luyện xong | `ScoreLine` | đúng | `mistakes_done_correct` | correct | `titleSmall` |
| luyện xong | `ScoreLine` | sai | `mistakes_done_wrong` | wrong | `titleSmall` |
| luyện xong | `FactRow` | 3 câu đã rời sổ | `mistakes_done_removed` (p) | %1$d questions left the list | `titleSmall` |
| luyện xong | `FactRow`, chi tiết của chuỗi ngày | Lượt luyện này đã tính cho hôm nay. | `mistakes_done_counted` | This practice counts for today. | `bodyMedium` |
| luyện xong, gửi lỗi; sổ lỗi sai khi còn kết quả chờ gửi | `InfoCard` | Chưa gửi được kết quả luyện | `mistakes_unsent_title` | Your practice results have not been sent | `titleSmall` |
| luyện xong | `AppButton` | Về sổ lỗi sai | `mistakes_action_back` | Back to mistakes | `labelLarge` |

**Từ đã lưu (`SavedWordsScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| list | Đầu danh sách | 4 từ đã lưu, mới lưu ở trên cùng | `saved_count` (p) | %1$d saved words, newest first | `bodyLarge` |
| list | `WordRow`, chi tiết | Ôn tới: thứ Hai | `saved_next_review` | Next review: %1$s | `bodyMedium` |
| list, từ đã tới hạn | `WordRow`, chi tiết | Đến hạn hôm nay | `saved_due_today` | Due today | `bodyMedium` |
| list, vừa bỏ lưu, đã học trong bài | `WordRow`, chi tiết | Đã bỏ lưu. Vẫn ôn thứ Tư | `saved_removed_next` | Removed. Still due %1$s | `bodyMedium` |
| list, vừa bỏ lưu, đã tới hạn | `WordRow`, chi tiết | Đã bỏ lưu. Vẫn đến hạn hôm nay | `saved_removed_due_today` | Removed. Still due today | `bodyMedium` |
| list, vừa bỏ lưu, chưa học trong bài nào | `WordRow`, chi tiết | Đã bỏ lưu. Không còn trong lịch ôn | `saved_removed_unscheduled` | Removed. No longer in your review schedule | `bodyMedium` |
| chưa bỏ lưu được | `WordRow`, chi tiết | Chưa bỏ lưu được | `saved_remove_error` | Could not remove this word | `bodyMedium` |
| chưa lưu lại được | `WordRow`, chi tiết | Chưa lưu lại được | `saved_restore_error` | Could not save this word again | `bodyMedium` |
| list | `AppButton` | Ôn từ đã lưu | `saved_action_review` | Review saved words | `labelLarge` |
| empty | Tiêu đề | Không có từ nào đã lưu | `saved_empty_title` | No saved words | `headlineMedium` |
| empty | Dòng dưới tiêu đề | Gặp từ muốn nhớ trong bài học thì lưu lại. Từ đó vào lịch ôn và nằm ở đây. | `saved_empty_message` | Save words you want to remember during a lesson. They join your review schedule and appear here. | `bodyLarge` |
| empty | `HowToSave`, số bước | 1, 2 | (số thường) | | `labelMedium` |
| empty | `HowToSave`, bước 1 | Chạm vào từ trong câu | `saved_how_tap_word` | Tap a word in a sentence | `titleSmall` |
| empty | `HowToSave`, bước 2 | Chạm “Lưu từ” ở bảng nghĩa | `saved_how_save` | Tap “Save word” in the meaning panel | `titleSmall` |
| empty | `HowToSave`, nút minh họa | Lưu từ | `exercise_action_save_word` | (bảng chữ bài học) | `titleSmall` |
| empty | `HowToSave`, nghĩa minh họa | giáo viên | `saved_how_example_meaning` | teacher | `titleSmall` |
| lỗi của từ đã lưu | `StateMessage`, tiêu đề | Không tải được từ đã lưu | `saved_error_title` | Could not load your saved words | `titleLarge` |

Cách ghép chữ:

- `review_due_label`, `review_session_unit`: con số là chữ riêng của `ScoreLine`, nên cả hai dạng `one`, `other` đều không có con số, như `checkpoint_score_wrong` của lộ trình.
- `review_due_total`: tham số đầu là chữ của `review_due_minutes`; số lượng để chọn dạng là tổng số từ.
- `review_empty_next`, `review_done_next`, `saved_next_review`, `saved_removed_next`: tham số ngày là một trong các khóa của bảng Ngày và thứ. Dạng của hai khóa đầu chọn theo số từ. `review_exit_progress` và `mistakes_exit_progress` chọn theo tổng số.
- Câu đầu và câu sau ở cùng một dòng (màn trống, hộp dừng ôn) là hai câu trọn, nối bằng một dấu cách.
- Màn không tải được lượt luyện, sổ lỗi sai và từ đã lưu chỉ có tiêu đề và nút, không có lời phụ: spec không nêu.
- Dòng chuỗi ngày ở màn luyện xong dùng lại `review_done_streak`.

**Nhãn đọc cho trình đọc màn hình**

| Màn | Phần tử | Chữ | Khóa | Tiếng Anh |
| --- | --- | --- | --- | --- |
| mọi khung chờ | `Skeleton` | Đang tải | `review_loading_description` | Loading |
| card-*, tải lượt | Nút đóng | Thoát lượt ôn | `review_exit_description` | Exit the review |
| làm câu sai | Nút đóng | Thoát lượt luyện | `mistakes_exit_description` | Exit the practice |
| card-* | `LessonTopBar` | Thẻ 5 trên 12 | `review_progress_description` | Card %1$d of %2$d |
| hỏi lại từ quên | `LessonTopBar` | Hỏi lại từ 1 trên 3 | `review_repeat_progress_description` | Asking again, word %1$d of %2$d |
| card-reading | Tiêu đề thẻ, thay cả chữ Hán | Từ có nghĩa “học sinh, sinh viên” đọc thế nào? | `review_card_reading_description` | How do you say the word that means “%1$s”? |
| card-back, card-reading-back | `AudioButton` | Nghe | `exercise_listen_description` | (bảng chữ bài học) |
| như trên | `AudioButton`, đang tải | Đang tải | `exercise_listen_loading` | (bảng chữ bài học) |
| như trên | `AudioButton`, đang phát | Đang phát | `exercise_listen_playing` | (bảng chữ bài học) |
| như trên | `AudioButton`, lỗi tải | Chưa tải được tiếng | `exercise_listen_failed` | (bảng chữ bài học) |
| như trên | `AudioButton`, lỗi tải | Thử lại | `exercise_listen_retry` | (bảng chữ bài học) |
| empty | Một cột của `DueWeek` | Thứ Bảy, 5 từ | `review_week_day_description` (p) | %1$s, %2$d words |
| sổ lỗi sai, từ đã lưu | Nút quay lại | Quay lại | `review_back_description` | Back |
| từ đã lưu | Dấu lưu, đang lưu | Bỏ lưu | `saved_remove_description` | Remove from saved words |
| từ đã lưu | Dấu lưu, đã bỏ lưu | Lưu lại | `saved_restore_description` | Save again |

Mỗi dòng đọc trọn trong một lần (KB-18): `SkillRow` đọc "Nghĩa. Thấy chữ, nhớ nghĩa. 6 từ", số dùng `review_word_count`. Cột biểu đồ dùng tên thứ của bảng Ngày và thứ, viết hoa chữ đầu. `WordCells` không có ngữ nghĩa vì hai số ở trên đã nói đủ.

### 2.2. Nội dung mẫu, không đưa vào strings.xml

Dữ liệu do máy chủ trả (ADR-1001), chỉ nằm trong dữ liệu giả và screenshot test: từ, pinyin, nghĩa, âm Hán Việt; tên bài "Đây là cái gì?"; đề rút gọn của câu sai (trường `title`), ví dụ "东西", "买 hay 卖", "Chữ có nghĩa “tốt”"; mọi số từ, số câu, số phút, chuỗi ngày và ngày ôn.

Câu 你是老师吗？ và từ "giáo viên" trong `HowToSave` là hình minh họa cố định, không phải dữ liệu máy chủ: chữ Hán và pinyin đặt trong code của thành phần, nghĩa là khóa `saved_how_example_meaning`.

### 2.3. Chỗ thiết kế lệch spec, làm theo spec

Bảng chữ ở mục 2.1 đã ghi chữ theo cột bên phải. Screenshot test chụp theo cột bên phải.

| Màn | Thiết kế | Làm theo spec |
| --- | --- | --- |
| `ReviewScreen_due` | Không có trường hợp nhiều hơn một lượt | Số lớn là của lượt, tổng ở dòng phụ (KB-1) |
| `ReviewScreen_due` | Luôn có dòng "Cách viết" | Dòng chỉ hiện khi lượt có thẻ viết, từ lát 5. Ảnh so thiết kế dùng dữ liệu có đủ ba dòng |
| `ReviewScreen_due`, `_empty` | Luôn có hai lối vào sổ lỗi sai và từ đã lưu | Lối vào chỉ hiện khi màn đã có: từ đã lưu từ lát 3, sổ lỗi sai từ lát 4. Không có lối nào thì bỏ cả nhóm |
| `ReviewScreen_empty` | Luôn có "Giờ bạn có thể học bài mới." | Bỏ khi không còn bài học được (KB-2). Cũng bỏ khi bài tiếp có kết quả chưa gửi được: nút lúc đó là "Gửi lại", chưa vào bài mới được |
| `ReviewScreen_error` | "Máy chủ chưa trả lời. Lịch ôn của bạn vẫn còn." | Bỏ câu đầu: màn hiện cả khi mất mạng, lúc đó câu này sai. Màn không tải được lượt ôn cũng không dùng câu đó, vì lượt có thể lỗi do mọi thẻ đều hỏng (KB-4). Giữ "Lịch ôn của bạn vẫn còn." (KB-3) |
| `ReviewScreen_card-reading-back` | Không có Hán Việt, trong khi đề xuất ghi mọi thẻ từ đều có | Theo thiết kế: thêm một âm tiếng Việt dễ gây nhiễu khi hỏi cách đọc |
| `ReviewScreen_card-writing` | Ở nét 5/6 đã ghi "Đủ nét, app đề xuất Quên hay Nhớ. Bạn sửa được." | "Viết đủ nét thì app đề xuất Quên hay Nhớ. Bạn sửa được." |
| `ReviewScreen_card-writing` | Không có nút "Bỏ qua thẻ này" | Ai cũng có nút này (KB-12); vùng nút cao thêm, thẻ thấp lại |
| `ReviewScreen_done` | "Có cả 3 từ quên, dù hỏi lại đã nhớ." trong khi có từ vẫn quên | "Có cả 3 từ quên.", chỉ khi lần ôn tới là ngày mai (KB-10) |
| `ReviewScreen_done` | Luôn có lần ôn tới và chuỗi ngày | Chỉ hiện sau khi máy chủ nhận; có trạng thái chờ và gửi lỗi (KB-10, KB-11) |
| `ReviewScreen_done` | Có từ quên ở cách viết | Chỉ có từ lát 5; trước đó dữ liệu test thay bằng nghĩa hay cách đọc |
| `MistakesScreen_list` | Chỉ ghi "bài 3" | Ghi cả chặng; sổ có hai khóa thì ghi cả khóa (KB-13) |
| `MistakesScreen_list` | Câu "Nghe câu, chọn nghĩa" chỉ ghi "Bài 1", không có dạng bài ở dòng dưới | Dòng dưới luôn có dạng bài, chặng và bài: "Chọn nghĩa, chặng 1, bài 1" (KB-13). App không đoán dạng bài từ đề |
| `MistakesScreen_list` | Không nói khi nào câu rời sổ | Thêm một dòng đầu danh sách, và một dòng ở nhóm Nói (KB-13); danh sách cao thêm nên phải cuộn |
| `MistakesScreen_list` | "Luyện lại 8 câu" gồm cả câu nói và câu viết | Nút chỉ đếm câu app làm được (KB-14): với dữ liệu trên ảnh, ở lát 4 là "Luyện lại 5 câu" |
| `MistakesScreen_empty` | "Chưa có câu sai" | "Không có câu sai nào", đúng cả với người vừa luyện hết sổ |
| `SavedWordsScreen_list` | "4 từ trong lịch ôn, mới lưu ở trên cùng" | "4 từ đã lưu, mới lưu ở trên cùng" |
| `SavedWordsScreen_empty` | "Chưa lưu từ nào" | "Không có từ nào đã lưu", đúng cả với người đã bỏ lưu hết (KB-15) |

Năm chỗ tìm thấy khi lập gói, chưa có ở mục 4 của spec: câu "Giờ bạn có thể học bài mới." khi kết quả chưa gửi được, câu "Máy chủ chưa trả lời.", thẻ viết thiếu nút bỏ qua, dòng nghe thiếu dạng bài, số câu trên nút luyện lại ở lát 4.

## 3. Ánh xạ sang hệ thống thiết kế

Số liệu ở [components.md của bài học](../../lesson/design/context/components.md) và [phần thêm](context/components.md). Tên thành phần mới là đề xuất, plan có thể đổi.

| Phần tử trên thiết kế | Thành phần trong code | Lát |
| --- | --- | --- |
| Khối xanh đầu trang ôn và màn ôn xong | `DuePanel` (mới, trong feature), `ScoreLine` (có sẵn) với số `displayLarge`, màu `onFocus` | 1 |
| Mỗi từ của lượt một ô | `WordCells` (mới, trong feature) | 1 |
| Kỹ năng và số từ của lượt | `SkillRow` (mới, trong feature) | 1 |
| Nhãn kỹ năng trên thẻ | `SkillTag` (mới, trong feature) | 1 |
| Vùng thẻ và thẻ lật | `ReviewDeck`, `ReviewCard` (mới, trong feature) | 1 |
| Biểu đồ bảy ngày | `DueWeek` (mới, trong feature) | 1 |
| Lần ôn tới, chuỗi ngày | `FactRow` (chưa có trong code; gói [lần mở đầu](../../onboarding/design/README.md) đề xuất đặt ở `:core:designsystem`) | 1 |
| Hộp dừng ôn | `AppDialog` (`:core:designsystem`, ticket T-037) | 1 |
| Từ và dấu lưu | `SavedWordRow` (mới, trong feature): `WordRow` và `AppIconButton` (có sẵn) | 3 |
| Hướng dẫn lưu từ | `HowToSave` (mới, trong feature). Câu minh họa theo hình của `TappableSentence`, chưa có trong code | 3 |
| Lối vào sổ lỗi sai, từ đã lưu | `SettingGroup`, `SettingRow` (chưa có trong `:core:designsystem`) | lối vào đầu tiên: 3 hoặc 4 |
| Đầu nhóm câu sai, một câu sai | `SkillHeader`, `MistakeRow` (mới, trong feature); nhóm bọc bằng `SettingGroup` | 4 |
| Ô viết | `WritingPad` (chưa có trong code, làm cùng câu viết chữ của bài học) | 5 |
| Chữ Hán, pinyin, đường thanh, Hán Việt | `ToneWord`, `PinyinText`, `HanVietNote`, `WordRow` (có sẵn) | 1 |
| Loa | `AudioButton` (có sẵn) | 1 |
| Thanh đầu, thanh tab, tiến độ | `TopBar`, `BottomNav`, `LessonTopBar` (có sẵn) | 1 |
| Khung chờ, màn lỗi, dòng báo | `Skeleton`, `StateMessage`, `InfoCard` (có sẵn) | 1 |
| Nút | `PrimaryButton`, `AppButton`, `AppChip` (có sẵn) | 1 |

- **Mép thẻ sau của `ReviewDeck`** (`context/` không có số này): cách hai bên thẻ 16, thò xuống dưới thẻ 8, cao 32, bo 24 (lg), màu `outlineVariant`, nằm sau thẻ. Chỉ để trang trí, không có ngữ nghĩa.
- **Cần thêm vào `:core:designsystem`:** `FactRow` và `AppDialog` nếu lúc làm lát 1 vẫn chưa có; `SettingGroup`, `SettingRow` ở lát 3 hoặc 4. Đổi module core là thay đổi rủi ro cao.
- Màu, kiểu chữ, khoảng cách, bán kính của các màn đều đã có trong code.

**Tài nguyên trong `handoff/`:** 4 biểu tượng chỉ gói này có. Hình minh họa: không có, mọi hình do app vẽ.

| Biểu tượng | Nơi lấy | Đã có trong `:core:designsystem` |
| --- | --- | --- |
| `ic_translate`, `ic_record_voice_over`, `ic_menu_book`, `ic_inbox` | [handoff/](handoff/) | Chưa |
| `ic_bookmark`, `ic_bookmark_fill`, `ic_chevron_right`, `ic_lightbulb`, `ic_mic`, `ic_schedule` | [handoff của bài học](../../lesson/design/handoff/) | Chưa |
| `ic_arrow_back` | [handoff của lộ trình](../../path/design/handoff/) | Chưa |
| `ic_headphones` | [handoff của lần mở đầu](../../onboarding/design/handoff/) | Chưa |
| `ic_calendar_today_fill`, `ic_check`, `ic_close`, `ic_cloud_off`, `ic_draw`, `ic_error`, `ic_history`, `ic_person`, `ic_replay`, `ic_school_fill`, `ic_volume_up` | | Rồi |

Lát 1 cần `ic_translate`, `ic_record_voice_over`, `ic_schedule`. Nguồn, giấy phép và cách chuyển sang VectorDrawable: như mục 3 của [lộ trình](../../path/design/README.md).

## 4. Luồng thao tác

- `ReviewScreen_due`: "Ôn 12 từ" tải lượt rồi vào thẻ đầu; hai dòng lối vào sang `MistakesScreen`, `SavedWordsScreen`. `ReviewScreen_empty`: nút chính vào bài học.
- Thẻ: "Lật thẻ" hay chạm thẻ sang mặt sau; "Quên", "Nhớ" sang thẻ sau ngay. Hết thẻ thì hỏi lại từ quên một lần, rồi sang `_done`. Nút đóng hỏi lại khi đã trả lời ít nhất một thẻ và chưa vào phần hỏi lại.
- `ReviewScreen_done`: nút chính vào bài học hay lượt kế tiếp; nút phụ và nút quay lại của máy về trang Ôn tập, lượt từ đã lưu thì nút phụ về `SavedWordsScreen`.
- `MistakesScreen_list`: "Luyện lại" vào khung câu hỏi của bài học, xong thì sang màn kết quả; nút "Về sổ lỗi sai" và nút quay lại của máy về `MistakesScreen`.
- `SavedWordsScreen_list`: dấu lưu đổi ngay tại chỗ; "Ôn từ đã lưu" vào một lượt thẻ.

## 5. Vị trí quảng cáo

Không có. Bản 1 không có quảng cáo (ADR-1006).

## 6. Chuyển sang Compose

Quy tắc chung (phải giống, được phép khác, trạng thái nhấn) như mục 6 của [lộ trình](../../path/design/README.md). Quy tắc chọn cỡ của từ hỏi lớn như mục 6 của [bài học](../../lesson/design/README.md). Riêng feature này:

- **Khung nhỏ và chữ lớn:** vùng nút ghim đáy. Thẻ chiếm phần cao còn lại, nội dung dài thì cuộn bên trong thẻ, thẻ không đẩy nút (KB-17).
- **Hai nút "Quên", "Nhớ"** nằm cùng chỗ với "Lật thẻ": chặn chạm đúp (KB-5). Xếp chồng khi không đủ chỗ.
- **`DueWeek`:** cột cao nhất 82, số 0 cao 2, các cột khác theo tỷ lệ; cột nhấn là ngày mai. Số nằm trên đầu cột, không bị cắt khi số lệch nhau nhiều (KB-17).
- **`WordCells`:** lượt tối đa 20 ô, các ô chia đều bề ngang, cách 4 (xs); ô nhớ tô đặc đứng trước, ô quên chỉ có viền.
- **Trang trí:** đường thanh trong `WordRow`, mép thẻ sau, `WordCells` và hình minh họa của `HowToSave` không có ngữ nghĩa; nút "Lưu từ" trong hình không bấm được.

## 7. Tiêu chí khi duyệt

AI soát gói khi lập; ô chưa đánh dấu là phần chưa kiểm được ở bước thiết kế.

- [x] Đủ 14 màn sáng và màn tối mà spec mục 4 liệt kê.
- [x] Vùng quảng cáo: không có.
- [x] Giao diện và nội dung không được thiết kế để thu hút chủ yếu trẻ em.
- [ ] Dùng đúng màu, chữ, khoảng cách, thành phần của hệ thống thiết kế.
- [ ] Chữ đúng bảng chữ, không bị cắt hay tràn.
- [ ] Bố cục và thứ tự thành phần giống bản mẫu; lệch về vị trí không quá một bước lưới 4 dp, trừ các chỗ ở mục 2.3.
- [ ] Vùng chạm đủ lớn (ít nhất 48 dp), chữ dễ đọc.
- [ ] Dùng được ở màn hình thấp (360 x 640): nội dung cuộn được, chữ không chồng nhau, nút chính không bị che hay cắt.

## 8. Kết quả đối chiếu

Chưa có. Chạy `scripts/design-compare.sh review` khi đã có ảnh chuẩn screenshot.
