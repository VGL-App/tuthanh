---
feature: lesson
status: approved             # draft | approved
spec: features/lesson/spec.md
tool: figma
link: https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y
designer: AI
approved_by: AI theo ADR-1008
approved_at: 2027-01-01
---

# THIẾT KẾ: BÀI HỌC, CHẤM PHÁT ÂM VÀ KẾT QUẢ BÀI

<!--
Quy trình: docs/ops/design-workflow.md. Quyết định: ADR-0008, ADR-0020.
screens/ và context/ do script sinh từ HTML nguồn của bản thiết kế, không sửa tay. context/components.md là bảng thành
phần dùng chung với lộ trình. handoff/ là biểu tượng SVG chép nguyên từ nguồn và hình mẫu của prototype.
Phiên tự chạy chỉ đọc thư mục này, không mở Figma.
-->

**Duyệt.** AI tự duyệt theo ADR-1008, dựa trên lời giao chung của dev ngày 2027-01-01, nguyên văn: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Dev chưa xem riêng gói này. ADR-1008 được viết ở nhánh khác, chưa có trong nhánh này lúc lập gói.

**Chỗ thiết kế lệch spec thì làm theo spec.** Danh sách ở mục 2.3. Ảnh trong `screens/` giữ nguyên như thiết kế, nên ảnh so sánh sẽ lệch ở đúng các chỗ đó.

## 1. Các màn hình và trạng thái

Mỗi dòng có ảnh `screens/<tên>.png` và số liệu `context/<tên>.md`. Ba bảng đầu là `LessonScreen`, bảng cuối là `LessonResultScreen`.

**Khung chung của bài (`LessonScreen`)**

| Trạng thái | Tên ảnh và số liệu | Node Figma | Kịch bản |
| --- | --- | --- | --- |
| Đang tải bài | `LessonScreen_loading_light` | `1:1582` | KB-1 |
| Không tải được bài | `LessonScreen_error_light` | `1:1611` | KB-1 |
| Trả lời đúng | `LessonScreen_correct_light` | `1:1824` | KB-3 |
| Như trên, chế độ tối | `LessonScreen_correct_dark` | `1:15237` | KB-3, KB-43 |
| Sai lần đầu | `LessonScreen_wrong-first_light` | `1:1643` | KB-4 |
| Sai lần hai, hiện đáp án | `LessonScreen_wrong-final_light` | `1:1728` | KB-4 |
| Như trên, chế độ tối | `LessonScreen_wrong-final_dark` | `1:15141` | KB-4, KB-43 |
| Hỏi lại khi thoát | `LessonScreen_exit-dialog_light` | `1:1916` | KB-5 |
| Hỏi học tiếp bài dở | `LessonScreen_resume-dialog_light` | `1:1994` | KB-5 |
| Bảng nghĩa của một từ | `LessonScreen_word-sheet_light` | `1:2133` | KB-6 |
| Báo lỗi một câu | `LessonScreen_report-dialog_light` | `1:6849` | KB-7 |
| Một câu kiểu đề | `LessonScreen_exam-question_light` | `1:6972` | KB-8 |
| Hỏi lại khi nộp bài | `LessonScreen_exam-submit-dialog_light` | `1:7054` | KB-8 |
| Xem lại bài kiểu đề | `LessonScreen_exam-review_light` | `1:7147` | KB-9 |
| Mời làm lại câu sai | `LessonScreen_review-mistakes_light` | `1:2072` | KB-10 |

**Từng dạng bài (`LessonScreen`)**

| Trạng thái | Tên ảnh và số liệu | Node Figma | Kịch bản |
| --- | --- | --- | --- |
| Thẻ từ | `LessonScreen_intro-word_light` | `1:7259` | KB-12 |
| Thẻ câu | `LessonScreen_intro-sentence_light` | `1:7335` | KB-12 |
| Thẻ ngữ pháp | `LessonScreen_intro-grammar_light` | `1:7437` | KB-12 |
| Chọn nghĩa | `LessonScreen_choose-meaning_light` | `1:7554` | KB-13 |
| Chọn hình | `LessonScreen_choose-image_light` | `1:7619` | KB-14 |
| Chọn pinyin | `LessonScreen_choose-pinyin_light` | `1:7704` | KB-15 |
| Phân biệt hai thanh | `LessonScreen_tone-contrast_light` | `1:7755` | KB-16 |
| Ghép cặp | `LessonScreen_match-pairs_light` | `1:7811` | KB-17 |
| Đúng hay sai | `LessonScreen_true-false_light` | `1:7876` | KB-18 |
| Xếp câu | `LessonScreen_build-sentence_light` | `1:8030` | KB-19 |
| Điền chỗ trống | `LessonScreen_fill-blank_light` | `1:8101` | KB-20 |
| Bỏ từ thừa | `LessonScreen_remove-extra_light` | `1:4396` | KB-21 |
| Gõ pinyin | `LessonScreen_type-pinyin_light` | `1:5209` | KB-22 |
| Viết chữ, mức gợi ý 3 | `LessonScreen_write-character-hint-3_light` | `1:8404` | KB-23 |
| Viết chữ, mức gợi ý 2 | `LessonScreen_write-character-hint-2_light` | `1:8483` | KB-23 |
| Viết chữ, mức gợi ý 1 | `LessonScreen_write-character-hint-1_light` | `1:8558` | KB-23 |
| Viết chữ, không gợi ý | `LessonScreen_write-character-hint-0_light` | `1:4162` | KB-23 |
| Viết ngược hướng | `LessonScreen_write-character-wrong-direction_light` | `1:4232` | KB-24 |
| Viết sai thứ tự nét | `LessonScreen_write-character-wrong-order_light` | `1:4311` | KB-24 |
| Đọc to một từ | `LessonScreen_read-aloud_light` | `1:8187` | KB-25 |
| Nói câu có từ ẩn | `LessonScreen_speak-hidden_light` | `1:8294` | KB-25 |
| Hội thoại, lượt nhân vật kia | `LessonScreen_dialogue-partner-turn_light` | `1:4460` | KB-26 |
| Hội thoại, lượt người học | `LessonScreen_dialogue-user-turn_light` | `1:4627` | KB-26 |
| Hội thoại, lượt vừa chấm | `LessonScreen_dialogue-scored_light` | `1:4811` | KB-26 |
| Hội thoại, hết đoạn | `LessonScreen_dialogue-last-turn_light` | `1:5011` | KB-26 |

**Ghi âm và chấm phát âm (`LessonScreen`)**

| Trạng thái | Tên ảnh và số liệu | Node Figma | Kịch bản |
| --- | --- | --- | --- |
| Giải thích trước lần ghi đầu | `LessonScreen_mic-rationale_light` | `1:5363` | KB-27 |
| Vừa từ chối quyền micro | `LessonScreen_mic-denied_light` | `1:5461` | KB-28 |
| Quyền micro bị chặn | `LessonScreen_mic-blocked_light` | `1:5545` | KB-28 |
| Đang ghi | `LessonScreen_recording_light` | `1:5634` | KB-29 |
| Đang chấm | `LessonScreen_scoring_light` | `1:5741` | KB-29 |
| Đạt | `LessonScreen_speech-passed_light` | `1:5846` | KB-30 |
| Chưa đạt | `LessonScreen_speech-failed_light` | `1:6023` | KB-30 |
| Như trên, chế độ tối | `LessonScreen_speech-failed_dark` | `1:15329` | KB-30, KB-43 |
| Kết quả của cả câu | `LessonScreen_speech-sentence_light` | `1:6559` | KB-30 |
| Nói rõ thanh nghe được | `LessonScreen_speech-tone-named_light` | `1:6208` | KB-31 |
| Không rõ thanh, hay phần thanh đang tắt | `LessonScreen_speech-tone-unknown_light` | `1:6374` | KB-31 |
| Không nghe thấy giọng | `LessonScreen_no-speech_light` | `1:6731` | KB-32 |
| Quá ồn | `LessonScreen_too-noisy_light` | `1:2249` | KB-32 |
| Đọc sang từ khác | `LessonScreen_wrong-text_light` | `1:2367` | KB-32 |
| Máy chủ lỗi khi chấm | `LessonScreen_scoring-error_light` | `1:2503` | KB-32 |
| Hết lượt, trước khi ghi | `LessonScreen_quota-before-recording_light` | `1:2746` | KB-33 |
| Hết lượt, tự so giọng | `LessonScreen_quota-exceeded_light` | `1:2615` | KB-33 |
| Hỏi tắt câu nói tới hết bài | `LessonScreen_speaking-off-dialog_light` | `1:2859` | KB-34 |

**Kết quả bài (`LessonResultScreen`)**

| Trạng thái | Tên ảnh và số liệu | Node Figma | Kịch bản |
| --- | --- | --- | --- |
| Đạt | `LessonResultScreen_passed_light` | `1:2983` | KB-36 |
| Như trên, chế độ tối | `LessonResultScreen_passed_dark` | `1:15514` | KB-36, KB-43 |
| Chưa đạt | `LessonResultScreen_failed_light` | `1:3076` | KB-37 |
| Đạt, đã bỏ câu nói | `LessonResultScreen_speaking-skipped_light` | `1:3171` | KB-38 |
| Chưa gửi được kết quả | `LessonResultScreen_submit-error_light` | `1:3269` | KB-39 |
| Chuỗi ngày tăng | `LessonResultScreen_streak_light` | `1:3370` | KB-40 |
| Mời đăng nhập | `LessonResultScreen_signup-prompt_light` | `1:3470` | KB-41 |
| Mời bật nhắc học | `LessonResultScreen_reminder-prompt_light` | `1:3566` | KB-42 |
| Máy chưa cho gửi thông báo | `LessonResultScreen_reminder-denied_light` | `1:3643` | KB-42 |

Tổng cộng 67 ảnh: 63 sáng, 4 tối.

- **Node Figma chưa được xác nhận.** Các mã node, cả trong `context/`, được ghép theo thứ tự các lô đẩy lên Figma, chưa mở Figma để kiểm. Mở link thấy khác tên màn thì tin tên màn, ảnh và số liệu trong gói.
- **Khung thấp 360 x 640:** ảnh `_small` không thuộc gói này, nhưng screenshot test ở khung `w360dp-h640dp-xxhdpi` vẫn bắt buộc cho mỗi màn, ở trạng thái nhiều nội dung nhất (`CLAUDE.md`, mục Viết một feature mới).
- **Điện thoại gập:** không dựng frame `_unfolded` ở bản 1 (`docs/research/proposal.md`, mục 7).

**Trạng thái có trong spec mà chưa có thiết kế** (spec, cuối mục 4). Dựng bằng thành phần có sẵn. Chữ mà spec đã nêu nằm ở cuối mục 2.1, phần còn lại do plan chốt theo lời trong kịch bản:

| Trạng thái | Cách dựng |
| --- | --- |
| Âm thanh, hình hay nét chữ của một câu không tải được | Nút thử lại tại chỗ dùng file; thử lại một lần vẫn lỗi thì thêm `AppButton` "Bỏ qua câu này" |
| Chọn nghĩa, đề tiếng Việt, lựa chọn chữ Hán (KB-13) | Như `LessonScreen_choose-meaning`, đề là một dòng `headlineMedium`, không có loa để khỏi lộ đáp án; lựa chọn là `AnswerOption` [default], cao tối thiểu 56: chữ Hán kiểu `hanziMedium` (28/36), màu như chữ của [default]; dưới chữ Hán, cách 4, căn trái là pinyin kiểu `pinyinSmall`, màu `onSurfaceVariant`. Nút Pinyin tắt thì chỉ còn chữ Hán. Trạng thái chọn, đúng, sai: nền, viền, màu chữ Hán, dấu đúng sai như `AnswerOption` cùng trạng thái; pinyin giữ `onSurfaceVariant` (tương phản từ 5,5 trên mọi nền đó, cả bản tối) |
| Chọn nghĩa, đề chỉ nghe (KB-13) | `ListenPrompt` và `AnswerOption` ghi nghĩa tiếng Việt; `ToneWord` chỉ hiện khi câu đã xong |
| Ô ghép cặp đúng và sai | `PairCard` trạng thái `correct`, `wrong` (components.md, mục 3) |
| Viết xong một chữ; nét mẫu sau hai lần sai | Theo `WritingScreen_done`, `WritingScreen_hint` của bản thiết kế luyện viết, chưa có trong gói này |
| Từ đã lưu | Nút "Lưu từ" đổi thành "Đã lưu", biểu tượng `ic_bookmark_fill` |
| Báo lỗi đã gửi hay chưa gửi được | Đã gửi: đóng hộp, báo một dòng. Chưa gửi được: hộp vẫn mở, thêm một dòng báo lỗi trong hộp |
| Máy không có micro | Như `LessonScreen_mic-denied`, lời khác, nút chính là bỏ qua |
| Thẻ điểm nói khi mọi câu đều tự so | `InfoCard` như `LessonResultScreen_speaking-skipped`, nói chưa có điểm vì hết lượt chấm |
| Bài cần cập nhật app; chưa tính được điểm vì không tải được câu hỏi | Như `LessonScreen_error`, lời khác; nút mở Google Play hay "Tải lại bài" |
| Kết quả của bài chỉ có thẻ và câu nói | Như `LessonResultScreen_passed`, bỏ phần trăm |

## 2. Bảng chữ

Quy ước:

- Cột Chữ là bản tiếng Việt, đặt ở `values-vi/`; cột Tiếng Anh đặt ở `values/`. Con số, chữ Hán và tên trong cột Chữ là ví dụ của thiết kế; chỗ thay đổi là tham số `%1$d`, `%1$s` như ở cột Tiếng Anh, cùng số thứ tự ở hai ngôn ngữ.
- Dấu (p) sau khóa: dùng `plurals`. Bản tiếng Anh ghi dạng `other`; dạng `one` bỏ "s", trừ các khóa ghi riêng. Dạng `one` luôn giữ tham số con số, để lint không báo `ImpliedQuantity`. Tiếng Việt chỉ có `other`.
- Khóa `exercise_progress` và `exercise_pinyin` ghi `translatable="false"`, chỉ đặt ở `values/`.
- Tên khóa là đề xuất. Khóa `exercise_` thuộc phần làm câu hỏi dùng chung (bài học, [thi vượt chặng](../../path/design/README.md), ôn tập, luyện viết); `lesson_` thuộc riêng `LessonScreen`; `lesson_result_` thuộc `LessonResultScreen`.
- Cột Màn bỏ tiền tố `LessonScreen_`, ở nhóm kết quả bỏ `LessonResultScreen_`. `write-*` là sáu màn viết chữ, `speech-*` là năm màn kết quả chấm, `dialogue-*` là bốn màn hội thoại.

### 2.1. Chữ cố định của giao diện

**Khung câu hỏi và bảng phản hồi, dùng chung**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| mọi câu của phần học | `LessonTopBar`, số đếm | 6/14 | `exercise_progress` | %1$d/%2$d | `labelMedium` |
| mọi câu, trừ choose-pinyin, tone-contrast, type-pinyin và phần kiểu đề | `AppChip` | Pinyin | `exercise_pinyin` | Pinyin | `labelMedium` |
| mọi câu có chọn hay điền | `AppButton` | Kiểm tra | `exercise_action_check` | Check | `labelLarge` |
| correct, wrong-final, intro-*, match-pairs, write-*, dialogue-scored, dialogue-last-turn, speech-passed, speech-sentence, quota-exceeded | `AppButton` | Tiếp tục | `exercise_action_continue` | Continue | `labelLarge` |
| correct | `BottomSheetPanel`, tiêu đề; `AnswerOption` | Đúng | `exercise_feedback_correct` | Correct | `titleLarge`, `labelMedium` |
| wrong-first | `BottomSheetPanel`, tiêu đề | Chưa đúng, thử lại nhé | `exercise_feedback_wrong_first` | Not quite, try again | `titleLarge` |
| wrong-first | `AppButton` | Làm lại | `exercise_action_retry` | Try again | `labelLarge` |
| wrong-final | `BottomSheetPanel`, tiêu đề | Chưa đúng. Đáp án: đồ vật | `exercise_feedback_wrong_final` | Not quite. Answer: %1$s | `titleLarge` |
| wrong-first, wrong-final, exam-review | `AnswerOption`, `ExamOption` | Bạn chọn | `exercise_answer_yours` | Your answer | `labelMedium` |
| wrong-final, exam-review | `AnswerOption`, `ExamOption` | Đáp án | `exercise_answer_correct` | Answer | `labelMedium` |
| correct, wrong-final, word-sheet, intro-word | `HanVietNote` | Hán Việt lệch nghĩa | `exercise_hanviet_mismatch_label` | Misleading Sino-Vietnamese reading | `labelMedium` |
| correct, wrong-final, word-sheet, intro-word | `HanVietNote` | Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”. | `exercise_hanviet_mismatch` | The Sino-Vietnamese reading is “%1$s”, but it means “%2$s”. | `titleLarge` |
| word-sheet | `AppButton` | Lưu từ | `exercise_action_save_word` | Save word | `labelLarge` |
| report-dialog | `AppDialog`, tiêu đề | Câu này có lỗi gì? | `exercise_report_title` | What is wrong with this question? | `titleLarge` |
| report-dialog | `RadioRow` | Đáp án sai | `exercise_report_answer` | Wrong answer | `bodyLarge` |
| report-dialog | `RadioRow` | Nghĩa hoặc giải thích sai | `exercise_report_meaning` | Wrong meaning or explanation | `bodyLarge`, đang chọn `titleSmall` |
| report-dialog | `RadioRow` | Pinyin sai | `exercise_report_pinyin` | Wrong pinyin | `bodyLarge` |
| report-dialog | `RadioRow` | Âm thanh lỗi | `exercise_report_audio` | Audio problem | `bodyLarge` |
| report-dialog | `RadioRow` | Lỗi khác | `exercise_report_other` | Something else | `bodyLarge` |
| report-dialog | `AppButton` | Gửi | `exercise_action_send` | Send | `labelLarge` |
| report-dialog, recording | `AppButton` | Hủy | `exercise_action_cancel` | Cancel | `labelLarge` |

**Từng dạng bài, dùng chung**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| choose-meaning, correct, wrong-first, wrong-final | Tiêu đề | Từ này nghĩa là gì? | `exercise_choose_meaning_title` | What does this word mean? | `titleMedium` |
| word-sheet | Tiêu đề | 你 trong câu này nghĩa là gì? | `exercise_choose_meaning_in_sentence_title` | What does %1$s mean in this sentence? | `titleMedium` |
| intro-word | Tiêu đề | Từ mới | `exercise_intro_word_title` | New word | `titleMedium` |
| intro-sentence | Tiêu đề | Câu mới | `exercise_intro_sentence_title` | New sentence | `titleMedium` |
| intro-grammar | Tiêu đề | Ngữ pháp | `exercise_intro_grammar_title` | Grammar | `titleMedium` |
| intro-sentence | `AppButton` | Nghe | `exercise_action_listen` | Listen | `labelLarge` |
| intro-sentence, tone-contrast | `AppButton` | Nghe chậm | `exercise_action_listen_slow` | Listen slowly | `labelLarge` |
| choose-image | Tiêu đề | Chọn hình đúng với từ này | `exercise_choose_image_title` | Choose the picture for this word | `titleMedium` |
| choose-pinyin | Tiêu đề | Từ này đọc thế nào? | `exercise_choose_pinyin_title` | How do you read this word? | `titleMedium` |
| tone-contrast | Tiêu đề | Bạn nghe thấy từ nào? | `exercise_tone_contrast_title` | Which word do you hear? | `titleMedium` |
| match-pairs | Tiêu đề | Chạm hai ô để ghép từ với nghĩa | `exercise_match_pairs_title` | Tap two tiles to match each word with its meaning | `titleMedium` |
| true-false | Tiêu đề | Đọc hội thoại, câu dưới đúng hay sai? | `exercise_true_false_title` | Read the dialogue. Is the statement true or false? | `titleMedium` |
| true-false | `AnswerOption` | Đúng | `exercise_answer_true` | True | `titleSmall` |
| true-false | `AnswerOption` | Sai | `exercise_answer_false` | False | `titleSmall` |
| true-false, trả lời đúng (chưa có ảnh) | `BottomSheetPanel`, tiêu đề | Chính xác | `exercise_true_false_correct` | Correct | `titleLarge` |
| true-false, trả lời đúng (chưa có ảnh) | `AnswerOption`, nhãn | Đáp án, không dùng "Đúng" (mục 2.3) | `exercise_answer_correct` | Answer | `labelMedium` |
| build-sentence | Tiêu đề | Xếp thành câu tiếng Trung | `exercise_build_sentence_title` | Build the Chinese sentence | `titleMedium` |
| fill-blank | Tiêu đề | Chọn từ điền vào chỗ trống | `exercise_fill_blank_title` | Choose the word for the blank | `titleMedium` |
| remove-extra | Tiêu đề | Chạm để gạch từ thừa | `exercise_remove_extra_title` | Tap the extra word to cross it out | `titleMedium` |
| type-pinyin | Tiêu đề | Gõ pinyin của chữ này | `exercise_type_pinyin_title` | Type the pinyin for this character | `titleMedium` |
| type-pinyin | `PinyinField`, nhãn | Có dấu thanh hay không đều được | `exercise_type_pinyin_label` | Tone marks are optional | `labelMedium` |
| type-pinyin | `PinyinField`, gợi ý | Ví dụ: shi hoặc shì | `exercise_type_pinyin_placeholder` | Example: shi or shì | `bodyLarge` |
| write-character-hint-3 | Tiêu đề | Tô theo mẫu | `exercise_write_trace_title` | Trace the character | `titleMedium` |
| write-character-hint-2 | Tiêu đề | Viết theo mũi tên | `exercise_write_arrow_title` | Follow the arrow | `titleMedium` |
| write-character-hint-1, wrong-direction, wrong-order | Tiêu đề | Viết đè lên chữ mờ | `exercise_write_faded_title` | Write over the faded character | `titleMedium` |
| write-character-hint-0 | Tiêu đề | Tự viết chữ này | `exercise_write_free_title` | Write this character yourself | `titleMedium` |
| write-character-hint-* | `WritingPad` | Nét 2/3 | `exercise_write_stroke_progress` | Stroke %1$d/%2$d | `titleSmall` |
| write-character-hint-3 | `WritingPad`, chi tiết | Bắt đầu ở chấm xanh, tô theo mũi tên. | `exercise_write_trace_hint` | Start at the blue dot and trace along the arrow. | `bodyMedium` |
| write-character-hint-2 | `WritingPad`, chi tiết | Bắt đầu ở chấm xanh, viết theo mũi tên. | `exercise_write_arrow_hint` | Start at the blue dot and follow the arrow. | `bodyMedium` |
| write-character-hint-1 | `WritingPad`, chi tiết | Viết nét tiếp theo lên chữ mờ. | `exercise_write_faded_hint` | Write the next stroke over the faded character. | `bodyMedium` |
| write-character-hint-0 | `WritingPad`, chi tiết | Viết nét đầu tiên vào ô. | `exercise_write_first_stroke_hint` | Write the first stroke in the box. | `bodyMedium` |
| write-character-wrong-direction | `WritingPad` | Nét 2 viết ngược hướng | `exercise_write_wrong_direction` | Stroke %1$d goes the other way | `titleSmall` |
| write-character-wrong-direction | `WritingPad`, chi tiết | Bắt đầu ở chấm xanh, viết từ trên xuống. | `exercise_write_direction_down` | Start at the blue dot and write from top to bottom. | `bodyMedium` |
| write-character-wrong-order | `WritingPad` | Chưa tới nét 5 | `exercise_write_wrong_order` | Not stroke %1$d yet | `titleSmall` |
| write-character-wrong-order | `WritingPad`, chi tiết | Viết nét 3 trước, bắt đầu ở chấm xanh. | `exercise_write_wrong_order_hint` | Write stroke %1$d first, starting at the blue dot. | `bodyMedium` |
| write-character-hint-3 | `AppChip` | Xem viết mẫu | `exercise_action_write_demo` | Watch demo | `labelMedium` |
| write-* | `AppChip` | Viết lại | `exercise_action_write_again` | Start over | `labelMedium` |
| write-*, trừ hint-3 | `AppChip` | Gợi ý | `exercise_action_hint` | Hint | `labelMedium` |
| read-aloud và mọi màn ghi âm của một từ | Tiêu đề | Đọc to từ này | `exercise_read_aloud_title` | Read this word aloud | `titleMedium` |
| speech-sentence | Tiêu đề | Nói cả câu | `exercise_speak_sentence_title` | Say the whole sentence | `titleMedium` |
| speak-hidden, speaking-off-dialog | Tiêu đề | Nói cả câu, kể cả từ bị ẩn | `exercise_speak_hidden_title` | Say the whole sentence, including the hidden word | `titleMedium` |
| dialogue-partner-turn | Tiêu đề | Nghe câu hỏi | `exercise_dialogue_partner_title` | Listen to the question | `titleMedium` |
| dialogue-user-turn | Tiêu đề | Tới lượt bạn trả lời | `exercise_dialogue_user_title` | Your turn to answer | `titleMedium` |
| dialogue-scored | Tiêu đề | Câu bạn vừa nói | `exercise_dialogue_scored_title` | What you just said | `titleMedium` |
| dialogue-last-turn | Tiêu đề | Bạn đã nói hết đoạn hội thoại | `exercise_dialogue_done_title` | You finished the dialogue | `titleMedium` |
| dialogue-partner-turn, user-turn, last-turn; speech-tone-named | `DialogueTurn`, người nói; `ToneChart`, chú thích | Bạn | `exercise_speaker_you` | You | `labelMedium`, `labelLarge` |
| dialogue-partner-turn | `SpeakingTurnCard` | 小明 đang nói | `exercise_dialogue_speaking` | %1$s is speaking | `labelMedium` |
| dialogue-last-turn | `AudioRow` | Cả đoạn | `exercise_dialogue_full_audio` | Full dialogue | `labelMedium` |
| dialogue-scored | `AppButton` | Nói lại | `exercise_action_speak_again` | Say it again | `labelLarge` |

**Ghi âm và chấm phát âm, dùng chung**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| read-aloud, speak-hidden, dialogue-user-turn, speaking-off-dialog | `RecordButton` | Chạm để nói | `exercise_record_start` | Tap to speak | `titleSmall` |
| read-aloud, speak-hidden, dialogue-*, speech-*, wrong-text | `RecordButton`, chi tiết; Nội dung | Còn 4 lượt chấm hôm nay | `exercise_quota_left` (p) | %1$d checks left today | `bodyMedium` |
| dialogue-partner-turn | `RecordButton` | Nghe xong tới lượt bạn | `exercise_record_wait` | Your turn after this | `titleSmall` |
| recording | `RecordButton` | Đang ghi, chạm để dừng | `exercise_record_recording` | Recording, tap to stop | `titleSmall` |
| recording | `RecordButton`, chi tiết | 0:02 | `exercise_record_time` | %1$d:%2$02d | `bodyMedium` |
| scoring | `RecordButton` | Đang chấm | `exercise_record_scoring` | Checking | `titleSmall` |
| scoring | `RecordButton`, chi tiết | Đang so với giọng mẫu | `exercise_record_scoring_detail` | Comparing with the sample voice | `bodyMedium` |
| no-speech, too-noisy | `RecordButton` | Chạm để ghi lại | `exercise_record_again` | Tap to record again | `titleSmall` |
| quota-before-recording | `RecordButton` | Chạm để ghi | `exercise_record_unscored` | Tap to record | `titleSmall` |
| quota-before-recording | `RecordButton`, chi tiết | Lần ghi này không chấm điểm | `exercise_record_unscored_detail` | This recording will not be scored | `bodyMedium` |
| read-aloud, speak-hidden, dialogue-user-turn, no-speech, too-noisy, quota-before-recording, speaking-off-dialog | `AppButton` | Bỏ qua | `exercise_action_skip` | Skip | `labelLarge` |
| mic-denied, mic-blocked, scoring-error | `AppButton` | Bỏ qua câu này | `exercise_action_skip_question` | Skip this question | `labelLarge` |
| mic-rationale | `SpeechCard`, tiêu đề | Ghi âm để chấm phát âm | `exercise_mic_rationale_title` | Record yourself to check your pronunciation | `titleLarge` |
| mic-rationale | `SpeechCard` | Bạn đọc, app chỉ ra chỗ cần sửa. | `exercise_mic_rationale_message` | You read, the app shows what to fix. | `bodyLarge` |
| mic-rationale | `FactList` | File ghi âm được gửi tới máy chủ của app và một dịch vụ chấm bên ngoài, chấm xong là xóa. | `exercise_mic_rationale_upload` | Your recording is sent to our server and an outside scoring service, then deleted once it is scored. | `bodyLarge` |
| mic-rationale | `FactList` | Bản ghi trên máy chỉ để nghe lại hoặc gửi lại, rời câu này là xóa. | `exercise_mic_rationale_local` | The copy on your phone is only for replaying or resending, and is deleted when you leave this question. | `bodyLarge` |
| mic-rationale | `FactList` | Micro chỉ ghi khi bạn chạm nút nói. | `exercise_mic_rationale_when` | The microphone only records after you tap the speak button. | `bodyLarge` |
| mic-rationale | `SpeechCard` | Chính sách riêng tư | `exercise_privacy_policy` | Privacy policy | `titleSmall` |
| mic-rationale | Nội dung | Bước tiếp theo, Android sẽ hỏi quyền dùng micro | `exercise_mic_rationale_next` | Next, Android will ask for microphone access | `bodyMedium` |
| mic-rationale | `AppButton` | Đồng ý | `exercise_action_agree` | Agree | `labelLarge` |
| mic-rationale | `AppButton` | Để sau | `exercise_action_later` | Not now | `labelLarge` |
| mic-denied | `SpeechCard`, tiêu đề | Chưa có quyền dùng micro | `exercise_mic_denied_title` | No microphone access yet | `titleLarge` |
| mic-denied | `SpeechCard` | Không có micro thì app không nghe được bạn đọc để chấm. | `exercise_mic_denied_message` | Without the microphone, the app cannot hear you to check your reading. | `bodyLarge` |
| mic-denied | `FactList` | Chạm “Cho phép” để Android hỏi lại. | `exercise_mic_denied_allow` | Tap “Allow” and Android will ask again. | `bodyLarge` |
| mic-denied | `FactList` | Hoặc bỏ qua câu này. Các câu khác vẫn học bình thường. | `exercise_mic_denied_skip` | Or skip this question. The others work as usual. | `bodyLarge` |
| mic-denied | `AppButton` | Cho phép | `exercise_action_allow` | Allow | `labelLarge` |
| mic-blocked | `SpeechCard`, tiêu đề | Micro đang bị chặn | `exercise_mic_blocked_title` | The microphone is blocked | `titleLarge` |
| mic-blocked | `SpeechCard` | Android không hỏi lại nữa, nên bạn cần tự bật trong cài đặt máy. | `exercise_mic_blocked_message` | Android will not ask again, so you need to turn it on in your phone settings. | `bodyLarge` |
| mic-blocked | `FactList` | Mở cài đặt, chọn mục Quyền. | `exercise_mic_blocked_step_open` | Open settings and choose Permissions. | `bodyLarge` |
| mic-blocked | `FactList` | Chọn Micro, rồi cho phép khi dùng app. | `exercise_mic_blocked_step_allow` | Choose Microphone, then allow it while using the app. | `bodyLarge` |
| mic-blocked | `FactList` | Quay lại đây, bài vẫn ở câu này. | `exercise_mic_blocked_step_return` | Come back here. You will still be on this question. | `bodyLarge` |
| mic-blocked | `AppButton` | Mở cài đặt | `exercise_action_open_settings` | Open settings | `labelLarge` |
| speech-passed, speech-sentence, dialogue-scored | `SpeechVerdict`, `SentenceSummary` | Đạt, 91 điểm | `exercise_speech_passed` | Passed, %1$d points | `titleSmall`, cả câu `titleMedium` |
| speech-failed, speech-tone-* | `SpeechVerdict` | Chưa đạt, 64 điểm | `exercise_speech_failed` | Not passed yet, %1$d points | `titleSmall` |
| speech-passed | `SpeechVerdict`, tiêu đề | Cả hai chữ đều rõ | `exercise_speech_all_clear` | All characters were clear | `headlineSmall` |
| speech-failed, speech-sentence | `SpeechVerdict`, tiêu đề | Âm đầu zh, nghe như z | `exercise_speech_initial_heard` | Initial %1$s sounded like %2$s | `headlineSmall` |
| dialogue-scored | `SpeechVerdict`, tiêu đề | Vần üe, nghe như ie | `exercise_speech_final_heard` | Final %1$s sounded like %2$s | `headlineSmall` |
| speech-tone-named | `SpeechVerdict`, tiêu đề | Thanh 2, nghe như thanh 4 | `exercise_speech_tone_heard` | Tone %1$d sounded like tone %2$d | `headlineSmall` |
| speech-tone-unknown | `SpeechVerdict`, tiêu đề | Chữ này cần đọc lại | `exercise_speech_read_again` | Read this character again | `headlineSmall` |
| speech-tone-unknown | `TipRow` | Nghe giọng mẫu, rồi nghe giọng bạn. Để ý chữ 国. | `exercise_speech_compare_tip` | Play the sample, then your voice. Listen for %1$s. | `titleSmall` |
| speech-passed, speech-failed, speech-tone-unknown, speech-sentence, dialogue-scored | `SpeechPartTable` | Âm đầu | `exercise_speech_initial` | Initial | `labelMedium` |
| như trên | `SpeechPartTable` | Vần | `exercise_speech_final` | Final | `labelMedium` |
| speech-tone-named | `ToneChart`, trục | Cao | `exercise_tone_chart_high` | High | `labelSmall` |
| speech-tone-named | `ToneChart`, trục | Thấp | `exercise_tone_chart_low` | Low | `labelSmall` |
| speech-tone-named | `ToneChart`, chú thích | Mẫu | `exercise_tone_chart_sample` | Sample | `labelLarge` |
| speech-sentence | Nội dung | Chạm một chữ để xem âm đầu và vần | `exercise_speech_tap_character` | Tap a character to see its initial and final | `bodyMedium` |
| speech-*, wrong-text, quota-exceeded, dialogue-scored | `CompareRow` | Giọng bạn | `exercise_voice_yours` | Your voice | `labelLarge` |
| speech-*, wrong-text, quota-exceeded | `CompareRow` | Giọng mẫu | `exercise_voice_sample` | Sample voice | `labelLarge` |
| speech-*, wrong-text, quota-exceeded | `AppButton` | Đọc lại | `exercise_action_read_again` | Read again | `labelLarge` |
| speech-failed, speech-tone-*, wrong-text | `AppButton` | Đi tiếp | `exercise_action_move_on` | Move on | `labelLarge` |
| no-speech | `SpeechCard`, tiêu đề | Chưa nghe thấy giọng bạn | `exercise_no_speech_title` | We could not hear you | `titleLarge` |
| no-speech | `SpeechCard` | Đưa máy lại gần hơn, rồi đọc to sau khi chạm nút. | `exercise_no_speech_message` | Hold the phone closer, then read aloud after tapping the button. | `bodyLarge` |
| no-speech, too-noisy, scoring-error | `QuotaNote` | Không trừ lượt, vẫn còn 4 lượt. | `exercise_quota_not_used` (p) | No check used. You still have %1$d checks. | `titleSmall` |
| too-noisy | `SpeechCard`, tiêu đề | Xung quanh đang ồn | `exercise_too_noisy_title` | It is noisy around you | `titleLarge` |
| too-noisy | `SpeechCard` | Tìm chỗ yên hơn, hoặc đưa máy lại gần miệng rồi đọc lại. | `exercise_too_noisy_message` | Find a quieter place, or hold the phone closer and read again. | `bodyLarge` |
| wrong-text | `SpeechCard`, tiêu đề | Có vẻ bạn đọc từ khác | `exercise_wrong_text_title` | That sounded like a different word | `titleLarge` |
| wrong-text | `SpeechCard` | Từ cần đọc là 中国Zhōngguó. Nghe giọng mẫu rồi đọc lại. | `exercise_wrong_text_message` | The word to read is %1$s. Play the sample, then read again. | `bodyLarge` |
| wrong-text | `QuotaNote` | Lần này trừ 1 lượt, vì file ghi âm đã được chấm. | `exercise_quota_used` | This used 1 check because the recording was scored. | `titleSmall` |
| scoring-error | `SpeechCard`, tiêu đề | Chưa chấm được | `exercise_scoring_error_title` | Could not check your recording | `titleLarge` |
| scoring-error | `SpeechCard` | Máy chủ đang lỗi. Bản ghi còn trên máy tới khi bạn rời câu này, gửi lại mà không cần đọc lại. | `exercise_scoring_error_message` | The server has a problem. Your recording stays on this phone until you leave this question, so you can resend it without reading again. | `bodyLarge` |
| scoring-error | `AppButton` | Gửi lại | `exercise_action_resend` | Resend | `labelLarge` |
| quota-before-recording | `SpeechCard`, tiêu đề | Hết lượt chấm hôm nay | `exercise_quota_empty_title` | No checks left today | `titleLarge` |
| quota-before-recording | `SpeechCard` | Có 5 lượt mới lúc 0:00. Bạn vẫn ghi âm được, rồi nghe cạnh giọng mẫu để tự so. | `exercise_quota_empty_message` (p) | You get %1$d new checks at %2$s. You can still record and compare yourself with the sample. | `bodyLarge` |
| quota-exceeded | `SpeechCard`, tiêu đề | Nghe và tự so giọng | `exercise_self_compare_title` | Listen and compare | `titleLarge` |
| quota-exceeded | `SpeechCard` | Hết lượt chấm hôm nay, có 5 lượt mới lúc 0:00. Bạn vẫn học tiếp bình thường. | `exercise_self_compare_message` (p) | No checks left today. You get %1$d new checks at %2$s. You can keep learning as usual. | `bodyLarge` |
| quota-exceeded | `TipRow` | So xem giọng lên xuống ở từng chữ có giống mẫu không. | `exercise_self_compare_tip` | Check whether your pitch rises and falls like the sample on each character. | `titleSmall` |
| quota-exceeded | Nội dung | Gói trả phí có 20 lượt mỗi ngày | `exercise_quota_paid_plan` (p) | The paid plan has %1$d checks a day | `bodyMedium` |

**Riêng của bài học (`LessonScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| loading | Nội dung | Đang tải bài và âm thanh | `lesson_loading_message` | Loading the lesson and audio | `bodyMedium` |
| error | `StateMessage`, tiêu đề | Không tải được bài | `lesson_error_title` | Could not load the lesson | `titleLarge` |
| error | `StateMessage` | Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn. | `lesson_error_message` | The server is not responding. Your progress is safe. | `bodyLarge` |
| error | `AppButton` | Thử lại | `lesson_action_retry` | Try again | `labelLarge` |
| exit-dialog | `AppDialog`, tiêu đề | Thoát bài? | `lesson_exit_title` | Exit the lesson? | `titleLarge` |
| exit-dialog | `AppDialog` | Đã lưu tới câu 6/14. Lần sau bạn học tiếp từ câu này. | `lesson_exit_message` | Saved up to question %1$d/%2$d. You will continue from here next time. | `bodyLarge` |
| exit-dialog | `AppButton` | Thoát | `lesson_exit_confirm` | Exit | `labelLarge` |
| exit-dialog | `AppButton` | Học tiếp | `lesson_exit_stay` | Keep learning | `labelLarge` |
| resume-dialog | `AppDialog`, tiêu đề | Học tiếp bài này? | `lesson_resume_title` | Continue this lesson? | `titleLarge` |
| resume-dialog | `AppDialog` | Lần trước bạn dừng ở câu 6/14. Làm lại từ đầu thì các câu đã làm trong lần đó bị xóa. | `lesson_resume_message` | You stopped at question %1$d/%2$d. Starting over clears the answers from that attempt. | `bodyLarge` |
| resume-dialog | `AppButton` | Học tiếp từ câu 6 | `lesson_resume_continue` | Continue from question %1$d | `labelLarge` |
| resume-dialog | `AppButton` | Làm lại từ đầu | `lesson_resume_restart` | Start over | `labelLarge` |
| review-mistakes | Tiêu đề | Còn 2 câu cần làm lại | `lesson_redo_title` (p) | %1$d questions to redo | `headlineMedium` |
| review-mistakes | Nội dung | Làm lại ngay hay để sau đều được, điểm bài không đổi. Các câu này vẫn có trong Ôn tập. | `lesson_redo_message` | Redo them now or later. Your score stays the same, and these questions will also be in Review. | `bodyLarge` |
| review-mistakes | `RedoRow`, nhãn | Câu 6 | `lesson_question_number` | Question %1$d | `labelMedium` |
| review-mistakes | `RedoRow`, nhãn | Chọn nghĩa | `lesson_type_choose_meaning` | Choose the meaning | `labelMedium` |
| review-mistakes | `RedoRow`, nhãn | Xếp câu | `lesson_type_build_sentence` | Build the sentence | `labelMedium` |
| review-mistakes | `AppButton` | Làm lại 2 câu | `lesson_redo_start` (p) | Redo %1$d questions | `labelLarge` |
| review-mistakes | `AppButton` | Để ôn sau | `lesson_redo_later` | Review later | `labelLarge` |
| exam-question, exam-submit-dialog | `ExamTopBar`, tiêu đề | Kiểu đề HSK | `lesson_exam_title` | HSK-style test | `titleLarge` |
| exam-question, exam-submit-dialog | `ExamTopBar`, hộp hỏi | Nộp bài | `lesson_exam_submit` | Submit | `labelLarge` |
| exam-question, exam-submit-dialog, exam-review | Dòng đầu câu | Câu 3/5 | `lesson_exam_question_number` | Question %1$d/%2$d | `labelMedium` |
| exam-question, exam-submit-dialog | Dòng đầu câu | Chấm điểm sau khi nộp | `lesson_exam_scored_later` | Scored after you submit | `labelMedium` |
| exam-question, exam-submit-dialog | Tiêu đề | Chọn câu trả lời phù hợp | `lesson_exam_choose_reply_title` | Choose the best reply | `titleMedium` |
| exam-* | `AppButton` | Câu trước | `lesson_exam_previous` | Previous | `labelLarge` |
| exam-question, exam-review | `AppButton` | Câu sau | `lesson_exam_next` | Next | `labelLarge` |
| exam-submit-dialog | `AppDialog`, tiêu đề | Nộp bài? | `lesson_exam_submit_title` | Submit the test? | `titleLarge` |
| exam-submit-dialog | `AppDialog` | Còn 1 câu chưa làm: câu 4. | `lesson_exam_submit_unanswered` (p) | %1$d questions not answered: %2$s. | `bodyLarge` |
| exam-submit-dialog | `AppDialog` | Nộp rồi thì không sửa được nữa. | `lesson_exam_submit_final` | You cannot change your answers after submitting. | `bodyLarge` |
| exam-submit-dialog | `AppButton` | Làm câu 4 | `lesson_exam_go_to_question` | Go to question %1$d | `labelLarge` |
| exam-review | `ExamTopBar`, tiêu đề | Đúng 3/5 câu | `lesson_exam_review_title` | %1$d/%2$d correct | `titleLarge` |
| exam-review | `AppButton` | Xong | `lesson_exam_review_done` | Done | `labelLarge` |
| exam-review | Dòng đầu câu | Chưa đúng | `lesson_exam_review_wrong` | Incorrect | `labelMedium` |
| exam-review | `ExplanationCard` | Vì sao | `lesson_exam_review_why` | Why | `titleSmall` |
| speaking-off-dialog | `AppDialog`, tiêu đề | Tắt câu nói tới hết bài? | `lesson_speaking_off_title` | Turn off speaking for this lesson? | `titleLarge` |
| speaking-off-dialog | `AppDialog` | Bạn vừa bỏ qua câu nói thứ hai. Các câu đã bỏ qua nằm ở nhóm Nói trong sổ lỗi sai. Bài sau vẫn có câu nói. | `lesson_speaking_off_message` | You just skipped a second speaking question. Skipped ones are in the Speaking group of your mistakes list. The next lesson will still have speaking. | `bodyLarge` |
| speaking-off-dialog | `AppButton` | Tắt tới hết bài | `lesson_speaking_off_confirm` | Turn off for this lesson | `labelLarge` |
| speaking-off-dialog | `AppButton` | Giữ câu nói | `lesson_speaking_off_keep` | Keep speaking | `labelLarge` |

**Kết quả bài (`LessonResultScreen`)**

| Màn | Vị trí | Chữ | Khóa | Tiếng Anh | Kiểu chữ |
| --- | --- | --- | --- | --- | --- |
| passed, speaking-skipped, submit-error | `ResultBand` | Đạt bài 3 | `lesson_result_passed_title` | Lesson %1$d passed | `titleMedium` |
| passed, speaking-skipped, submit-error | `ScoreLine` | 92% | `lesson_result_score` | %1$d%% | `displayMedium` |
| passed, speaking-skipped, submit-error | `ScoreLine` | điểm bài | `lesson_result_score_label` | lesson score | `titleSmall` |
| passed, speaking-skipped, submit-error | `ScoreLine`, chi tiết | Cần đạt từ 80% | `lesson_result_score_required` | %1$d%% or more needed | `bodyMedium` |
| passed, failed, submit-error | `InfoCard` | Điểm nói: 78% | `lesson_result_speaking_score` | Speaking score: %1$d%% | `titleSmall` |
| passed, failed, submit-error | `InfoCard`, chi tiết | 3 câu nói, không tính vào điểm bài | `lesson_result_speaking_note` (p) | %1$d speaking questions, not part of the lesson score | `bodyMedium` |
| passed, speaking-skipped, submit-error | Tiêu đề phụ | 3 từ mới | `lesson_result_new_words` (p) | %1$d new words | `titleMedium` |
| passed, speaking-skipped, streak | `AppButton`; `WordRow` ở streak | Học bài 4: Người Trung Quốc | `lesson_result_next_lesson` | Start lesson %1$d: %2$s | `labelLarge`, `titleSmall` |
| passed, failed, speaking-skipped, submit-error | `AppButton` | Về lộ trình | `lesson_result_back_to_path` | Back to path | `labelLarge` |
| failed | `ResultBand` | Chưa đạt bài 3 | `lesson_result_failed_title` | Lesson %1$d not passed yet | `titleMedium` |
| failed | `ResultBand`, tiêu đề | Cần thêm 11% | `lesson_result_failed_gap` | %1$d%% more to go | `headlineLarge` |
| failed | `ScoreGauge` | Bạn được 69% | `lesson_result_gauge_yours` | You scored %1$d%% | `labelMedium` |
| failed | `ScoreGauge` | Cần 80% | `lesson_result_gauge_required` | %1$d%% needed | `labelMedium` |
| failed | Tiêu đề phụ | 4 câu sai | `lesson_result_mistakes` (p) | %1$d mistakes | `titleMedium` |
| failed | `WordRow`, chi tiết | Câu 6, chọn nghĩa | `lesson_result_mistake_source` | Question %1$d, %2$s | `bodyMedium` |
| failed | `FactRow` | 2 câu ở phần kiểu đề | `lesson_result_exam_mistakes` (p) | %1$d questions in the HSK-style test | `titleSmall` |
| failed | `FactRow`, chi tiết | Câu 3 chọn sai, câu 4 bỏ trống | `lesson_result_exam_detail` | Wrong: %1$s. Left blank: %2$s | `bodyMedium` |
| failed | `AppButton` | Học lại bài 3 | `lesson_result_retake` | Retake lesson %1$d | `labelLarge` |
| speaking-skipped | `InfoCard` | Đã bỏ 3 câu nói | `lesson_result_skipped_title` (p) | %1$d speaking questions skipped | `titleSmall` |
| speaking-skipped | `InfoCard`, chi tiết | Chưa có điểm nói. 3 câu này nằm ở nhóm Nói của sổ lỗi sai. | `lesson_result_skipped_message` (p) | No speaking score yet. These %1$d questions are in the Speaking group of your mistakes list. `one`: No speaking score yet. This %1$d question is in the Speaking group of your mistakes list. | `bodyMedium` |
| speaking-skipped | `AppButton` | Nói 3 câu này | `lesson_result_skipped_action` (p) | Do these %1$d questions; `one`: Do this %1$d question | `labelLarge` |
| submit-error | `InfoCard` | Chưa gửi được kết quả | `lesson_result_submit_error_title` | Your result has not been sent | `titleSmall` |
| submit-error | `InfoCard`, chi tiết | Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở. | `lesson_result_submit_error_message` | It is saved on this phone. Lesson %1$d unlocks once it is sent. | `bodyMedium` |
| submit-error | `AppButton` | Gửi lại | `lesson_result_resend` | Resend | `labelLarge` |
| streak | `ResultBand` | Chuỗi ngày học | `lesson_result_streak_title` | Learning streak | `titleMedium` |
| streak | `ScoreLine` | 6 ngày | `lesson_result_streak_days` (p) | %1$d days | `displayMedium` |
| streak | `ResultBand` | Tính từ Chủ nhật tuần trước, gồm cả hôm nay. | `lesson_result_streak_since_last_week` | Since %1$s last week, including today. | `bodyLarge` |
| streak | Tiêu đề phụ | Tuần này | `lesson_result_streak_week` | This week | `titleMedium` |
| streak | `StreakWeek` | T2 | `lesson_result_weekday_mon` | Mon | `labelMedium` |
| streak | `StreakWeek` | T3 | `lesson_result_weekday_tue` | Tue | `labelMedium` |
| streak | `StreakWeek` | T4 | `lesson_result_weekday_wed` | Wed | `labelMedium` |
| streak | `StreakWeek` | T5 | `lesson_result_weekday_thu` | Thu | `labelMedium` |
| streak | `StreakWeek` | T6 | `lesson_result_weekday_fri` | Fri | `labelMedium`; hôm nay đậm 800 |
| streak | `StreakWeek` | T7 | `lesson_result_weekday_sat` | Sat | `labelMedium` |
| streak | `StreakWeek` | CN | `lesson_result_weekday_sun` | Sun | `labelMedium` |
| streak | Tiêu đề phụ | Mục tiêu hôm nay | `lesson_result_goal_title` | Goal for today | `titleMedium` |
| streak | Nội dung | 10/10 phút | `lesson_result_goal_minutes` | %1$d/%2$d min | `labelMedium` |
| streak | Tiêu đề phụ | Để giữ chuỗi ngày mai | `lesson_result_streak_tomorrow` | To keep your streak tomorrow | `titleMedium` |
| streak | `WordRow`, chi tiết | Khoảng 6 phút | `lesson_result_next_duration` (p) | About %1$d minutes | `bodyMedium` |
| streak | `FactRow` | Hoặc ôn 12 từ đến hạn | `lesson_result_streak_review` (p) | Or review %1$d words that are due; `one`: Or review %1$d word that is due | `titleSmall` |
| streak | `FactRow`, chi tiết | Một trong hai là đủ | `lesson_result_streak_either` | Either one is enough | `bodyMedium` |
| streak | `AppButton` | Tiếp tục | `lesson_result_continue` | Continue | `labelLarge` |
| signup-prompt | `ResultBand`, tiêu đề | Giữ tiến độ của bạn | `lesson_result_signup_title` | Keep your progress | `headlineLarge` |
| signup-prompt | `ResultBand` | Tiến độ đang gắn với máy này. Đăng nhập để học tiếp trên máy khác. | `lesson_result_signup_message` | Your progress is tied to this phone. Sign in to continue on another one. | `bodyLarge` |
| signup-prompt | Tiêu đề phụ | Bạn đang có | `lesson_result_signup_have` | What you have so far | `titleMedium` |
| signup-prompt | `FactRow` | 1 bài đã đạt | `lesson_result_signup_lessons` (p) | %1$d lessons passed | `titleSmall` |
| signup-prompt | `FactRow`, chi tiết | Điểm bài 92% | `lesson_result_signup_score` | Lesson score %1$d%% | `bodyMedium` |
| signup-prompt | `FactRow` | Để sau vẫn học tiếp được | `lesson_result_signup_later_title` | You can keep learning without it | `titleSmall` |
| signup-prompt | `FactRow`, chi tiết | Đăng nhập lúc nào cũng được trong mục Tôi | `lesson_result_signup_later_message` | Sign in anytime from the Me tab | `bodyMedium` |
| signup-prompt | `AppButton` | Đăng nhập bằng Google | `lesson_result_signup_google` | Sign in with Google | `labelLarge` |
| signup-prompt, reminder-prompt, reminder-denied | `AppButton` | Để sau | `lesson_result_later` | Not now | `labelLarge` |
| reminder-prompt | `ResultBand`, tiêu đề | Nhắc bạn học mỗi ngày? | `lesson_result_reminder_title` | Get a daily reminder? | `headlineLarge` |
| reminder-prompt | `ResultBand` | Mỗi ngày một thông báo, vào giờ bạn chọn. | `lesson_result_reminder_message` | One notification a day, at the time you choose. | `bodyLarge` |
| reminder-prompt | Tiêu đề phụ | Giờ nhắc | `lesson_result_reminder_time` | Reminder time | `titleMedium` |
| reminder-prompt | `SettingRow` | Giờ khác | `lesson_result_reminder_other_time` | Another time | `titleSmall` |
| reminder-prompt | Tiêu đề phụ | Thông báo sẽ như thế này | `lesson_result_reminder_preview` | It will look like this | `titleMedium` |
| reminder-prompt | `InfoCard` | Tứ Thanh | `app_name` | (đã có ở `:app`) | `titleSmall` |
| reminder-prompt | Nội dung | Đổi giờ hoặc tắt trong mục Tôi. | `lesson_result_reminder_change` | Change the time or turn it off in the Me tab. | `bodyMedium` |
| reminder-prompt | `AppButton` | Bật nhắc khoảng 20:00 | `lesson_result_reminder_enable` | Remind me around %1$s | `labelLarge` |
| reminder-denied | `ResultBand`, tiêu đề | Chưa nhắc học được | `lesson_result_reminder_denied_title` | Reminders are not on yet | `headlineLarge` |
| reminder-denied | `ResultBand` | Máy chưa cho phép app gửi thông báo. | `lesson_result_reminder_denied_message` | Your phone does not let the app send notifications. | `bodyLarge` |
| reminder-denied | Tiêu đề phụ | Cách bật | `lesson_result_reminder_steps` | How to turn it on | `titleMedium` |
| reminder-denied | Nội dung | Chạm “Mở cài đặt thông báo”. | `lesson_result_reminder_step_open` | Tap “Open notification settings”. | `bodyLarge` |
| reminder-denied | Nội dung | Bật thông báo cho Tứ Thanh. | `lesson_result_reminder_step_allow` | Turn on notifications for %1$s. | `bodyLarge` |
| reminder-denied | Nội dung | Quay lại app. Lời nhắc khoảng 20:00 tự bật. | `lesson_result_reminder_step_return` | Come back to the app. Your reminder around %1$s turns on by itself. | `bodyLarge` |
| reminder-denied | `FactRow` | Giờ nhắc vẫn là khoảng 20:00 | `lesson_result_reminder_kept` | Your reminder is still set for around %1$s | `titleSmall` |
| reminder-denied | `FactRow`, chi tiết | Mỗi ngày một thông báo | `lesson_result_reminder_daily` | One notification a day | `bodyMedium` |
| reminder-denied | `FactRow` | Không bật vẫn học bình thường | `lesson_result_reminder_optional` | You can learn without it | `titleSmall` |
| reminder-denied | `FactRow`, chi tiết | Muốn bật sau thì vào Tôi, Cài đặt, Nhắc học | `lesson_result_reminder_later_path` | To turn it on later, go to Me, Settings, Reminders | `bodyMedium` |
| reminder-denied | `AppButton` | Mở cài đặt thông báo | `lesson_result_reminder_open_settings` | Open notification settings | `labelLarge` |

Ghi chú cho các khóa trên:

- `exercise_speech_all_clear`: số chữ thay đổi theo từ, nên bản tiếng Việt viết "Mọi chữ đều rõ". "Cả hai chữ đều rõ" trên ảnh chỉ đúng với từ hai chữ.
- `exercise_wrong_text_message`: chữ Hán và pinyin trong câu có kiểu chữ riêng (`hanziInline`), nên tham số được thay bằng đoạn chữ có kiểu, không nối chuỗi thường.
- `exercise_write_direction_down` là câu cho một hướng. Plan thêm một khóa cho mỗi hướng nét cần nói (trái sang phải, dưới lên...), không ghép câu từ các mảnh.
- `lesson_exam_submit_unanswered`: `%2$s` là danh sách số câu, ví dụ "câu 4" hay "câu 2, câu 4". Đã làm đủ câu thì bỏ khóa này, chỉ còn `lesson_exam_submit_final`.
- `lesson_result_exam_detail`: chỉ có câu sai hoặc chỉ có câu trống thì dùng `lesson_result_exam_wrong_only` ("Câu %1$s chọn sai" / "Wrong: %1$s") hoặc `lesson_result_exam_blank_only` ("Câu %1$s bỏ trống" / "Left blank: %1$s").
- `lesson_result_mistake_source`: `%2$s` là tên dạng bài `lesson_result_type_*`, viết thường chữ đầu, khác nhãn `lesson_type_*` của màn ôn câu sai. Các dạng chưa có trên ảnh cần thêm khóa cùng kiểu: chọn hình, chọn pinyin, phân biệt thanh, ghép cặp, đúng hay sai, điền chỗ trống, bỏ từ thừa, gõ pinyin, viết chữ.
- Số 1, 2, 3 trước các bước của `reminder-denied`, và chữ A, B, C của `ExamOption`, là ký hiệu thứ tự, không cần khóa. Giờ (7:00, 12:00, 20:00, 21:30, 0:00) định dạng theo cài đặt giờ của máy.

**Nhãn đọc cho trình đọc màn hình**, lấy từ HTML nguồn:

| Màn | Phần tử | Chữ | Khóa | Tiếng Anh |
| --- | --- | --- | --- | --- |
| mọi câu của phần học, loading, error | Nút đóng | Thoát bài | `exercise_exit_description` | Exit |
| exam-* | Nút đóng | Thoát | `lesson_exit_confirm` | (đã có ở trên) |
| loading | Khung chờ | Đang tải | `lesson_loading_description` | Loading |
| mọi câu có loa | `AudioButton` | Nghe | `exercise_listen_description` | Listen |
| intro-grammar, true-false, dialogue-partner-turn, dialogue-last-turn | Nút tốc độ | Nghe chậm | `exercise_action_listen_slow` | (đã có ở trên) |
| dialogue-user-turn | `AudioButton` | Nghe mẫu | `exercise_listen_model_description` | Listen to the sample |
| read-aloud và các màn ghi âm | `AudioButton` | Nghe giọng mẫu | `exercise_listen_sample_description` | Play the sample voice |
| speech-*, wrong-text, quota-exceeded, dialogue-scored | `CompareRow` | Nghe giọng bạn | `exercise_listen_yours_description` | Play your voice |
| correct, wrong-first, wrong-final, exam-review | Nút cờ | Báo lỗi câu này | `exercise_report_description` | Report this question |
| choose-image | `PictureOption` | Hình 1 (tới Hình 4) | `exercise_picture_description` | Picture %1$d |
| speak-hidden | `HiddenWord` | Từ bị ẩn | `exercise_hidden_word_description` | Hidden word |
| type-pinyin | `PinyinKey` | Xóa | `exercise_key_delete_description` | Delete |
| type-pinyin | `PinyinKey` | Thanh 1 (tới Thanh 5) | `exercise_key_tone_description` | Tone %1$d |
| read-aloud, speak-hidden, dialogue-user-turn | `RecordButton` | Chạm để nói | `exercise_record_start` | (đã có ở trên) |
| recording | `RecordButton` | Đang ghi, chạm để dừng | `exercise_record_recording` | (đã có ở trên) |
| scoring | `RecordButton` | Đang chấm | `exercise_record_scoring` | (đã có ở trên) |
| failed | `ScoreGauge` | Được 69%, cần 80% | `lesson_result_gauge_description` | Scored %1$d%%, %2$d%% needed |

Nhãn đọc mà HTML nguồn không có, do plan T-009 đặt:

| Màn | Phần tử | Chữ | Khóa | Tiếng Anh |
| --- | --- | --- | --- | --- |
| mọi câu của phần học | `LessonTopBar`, thanh tiến độ và số đếm | Câu 6 trên 14 | `exercise_progress_description` | Question %1$d of %2$d |
| mọi câu có loa | `AudioButton`, trạng thái đang tải, do plan T-021 đặt | Đang tải | `exercise_listen_loading` | Loading |
| mọi câu có loa | `AudioButton`, trạng thái đang phát | Đang phát | `exercise_listen_playing` | Playing |
| mọi câu có loa | `AudioButton`, trạng thái lỗi tải | Chưa tải được tiếng | `exercise_listen_failed` | Audio could not be loaded |
| mọi câu có loa | `AudioButton`, lỗi tải, đọc trước tên loa: "Thử lại, Nghe chậm" | Thử lại | `exercise_listen_retry` | Try again |
| wrong-first, wrong-final | `AnswerOption`, dấu chéo, đọc sau "Bạn chọn" | Chưa đúng | `exercise_answer_wrong_description` | Not correct |

Ở các câu hỏi cách đọc, nhãn đọc còn phải theo KB-15, KB-16, KB-22 để không lộ đáp án. Chữ cho phần này thiết kế chưa có, plan viết theo lời trong kịch bản.

**Chữ của trạng thái chưa có thiết kế**, spec đã nêu lời:

| Kịch bản | Chữ | Khóa | Tiếng Anh |
| --- | --- | --- | --- |
| KB-3, Hán Việt cùng nghĩa; nhãn do plan T-009 đặt | Hán Việt | `exercise_hanviet_label` | Sino-Vietnamese reading |
| KB-3, câu có từ hai từ có Hán Việt; do plan T-009 đặt, không dịch | Hán Việt: 老师 | `exercise_hanviet_of_word` | `%1$s: %2$s` |
| KB-6 | Đã lưu | `exercise_word_saved` | Saved |
| KB-13, đề tiếng Việt | Từ nào có nghĩa này? | `exercise_choose_hanzi_title` | Which word has this meaning? |
| KB-13, đề chỉ nghe | Từ bạn nghe có nghĩa là gì? | `exercise_choose_meaning_listen_title` | What does the word you hear mean? |
| KB-13, đề là cả câu | Câu này nghĩa là gì? | `exercise_choose_meaning_sentence_title` | What does this sentence mean? |
| KB-13, đề chỉ nghe, là cả câu | Câu bạn nghe có nghĩa là gì? | `exercise_choose_meaning_listen_sentence_title` | What does the sentence you hear mean? |
| KB-18, đề là đoạn không có người nói | Đọc đoạn này, câu dưới đúng hay sai? | `exercise_true_false_passage_title` | Read the text. Is the statement true or false? |
| KB-18, đề chỉ nghe | Nghe rồi cho biết câu dưới đúng hay sai | `exercise_true_false_listen_title` | Listen. Is the statement true or false? |
| KB-18, không có đoạn | Câu này đúng hay sai? | `exercise_true_false_statement_title` | Is this statement true or false? |
| KB-30 | chưa rõ | `exercise_speech_unclear` | unclear |
| KB-36 | Tải lại bài | `lesson_result_reload` | Reload lesson |
| KB-36, trình đọc màn hình | Kết quả bài | `lesson_result_description` | Lesson result |
| KB-37, câu sai | Câu %1$d | `lesson_result_mistake_number` | Question %1$d |
| KB-37, câu sai | chọn nghĩa | `lesson_result_type_choose_meaning` | choose the meaning |
| KB-37, câu sai | đúng hay sai | `lesson_result_type_true_false` | true or false |
| KB-37, chưa tính được điểm | Chưa tính được điểm | `lesson_result_not_scored_title` | No score yet |
| KB-37, chưa tính được điểm | Máy chủ chưa ghi nhận được câu trả lời của lượt này. Học lại bài để có điểm nhé. | `lesson_result_not_scored_message` | The server could not record your answers this time. Retake the lesson to get a score. |
| KB-36, đang chờ máy chủ | Đang gửi kết quả | `lesson_result_sending` | Sending your result |
| KB-36, trình đọc màn hình | Đã gửi kết quả | `lesson_result_sent` | Your result has been sent |

### 2.2. Nội dung mẫu, không đưa vào bảng chữ

Các chữ này là dữ liệu do máy chủ trả (ADR-1001) hay nội dung soạn sẵn. Chúng chỉ nằm trong dữ liệu giả và screenshot test:

- Tên bài: "Đây là cái gì?", "Người Trung Quốc".
- Chữ Hán, pinyin và nghĩa của từ, kể cả lựa chọn sai: "đồ vật", "đông và tây", "phía đông", "sách", "học sinh", "giáo viên", "Trung Quốc", "cái gì", "đây", "là", "tôi", "bạn", "người", "mua", "bán", "to, lớn", "tốt"; các cách đọc láoshī, lǎoshí, làoshī, lǎoshī, mǎi, mài, shū, dà, hǎo, wǒ, tā, zhè, shì, shénme, xuésheng, dōngxi, Zhōngguó.
- Câu và nghĩa của câu: "Đây là sách.", "Tôi là học sinh.", "Anh ấy là giáo viên.", "Bạn là giáo viên à?", "Xin chào."; câu kiểu đề "Zhè shì shénme?", "Zhè shì shū.", "Tā shì lǎoshī.", "Nǐ hǎo!", "Nǐ shì lǎoshī ma?", "Wǒ shì xuésheng.".
- Hội thoại: tên 小明, vai "Người hỏi", "Người trả lời", câu cần xét "Người trả lời là giáo viên.".
- Âm Hán Việt và ghi chú Hán Việt: "Hán Việt là “lão sư”, nhưng nghĩa là “giáo viên”." (theo khóa `exercise_hanviet_mismatch`), "“Lão” ở đây không có nghĩa là già.".
- Lời giải thích: "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác.", "Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật.", "什么 hỏi “cái gì”, nên câu trả lời phải nói tên đồ vật: “Đây là sách.”", "Câu bạn chọn nghĩa là “Anh ấy là giáo viên.”", "Viết nǐ hǎo, đọc ní hǎo, vì hai thanh 3 liền nhau.".
- Thẻ ngữ pháp, cả nhãn cột: "Hỏi bằng 什么", "Giữ nguyên trật tự câu. Chỉ thay chỗ cần hỏi bằng 什么.", "Chủ ngữ", "“là”", "Chỗ cần hỏi", "Thay 书 bằng 什么".
- Kết quả chấm: âm đầu, vần (zh, ong, g, uo, x, üe, sh, u) và điểm.
- **Lời khuyên phát âm theo `tipCode`:** "Chu môi khi bắt đầu vần này.", "Cong đầu lưỡi lên khi bắt đầu chữ này.", "Bắt đầu ở giọng vừa rồi lên cao dần.". Đây là nội dung soạn sẵn, mỗi `tipCode` một câu, phải được người biết tiếng Trung duyệt (spec, mục 9, Điều kiện phát hành). Mã lạ hay không có mã thì bỏ dòng này.
- Chữ của thông báo nhắc học: "Bài 2 đang chờ, khoảng 6 phút." Spec `profile` quyết định chữ này; màn mời chỉ hiện lại đúng mẫu đó.
- Mọi con số: số câu, điểm, ngưỡng, số lượt chấm, giờ có lượt mới, chuỗi ngày, số phút, số từ.

### 2.3. Chỗ thiết kế lệch spec, làm theo spec

Bảng chữ ở mục 2.1 đã ghi chữ theo spec, trừ các dòng của `LessonResultScreen_passed`, `_failed`, `_submit-error`: mục 2.1 giữ chữ trên ảnh, code theo cột bên phải dưới đây.

| Màn | Thiết kế | Làm theo spec |
| --- | --- | --- |
| `LessonScreen_mic-rationale` | "File ghi âm được gửi tới dịch vụ chấm phát âm, chấm xong là xóa." | "File ghi âm được gửi tới máy chủ của app và một dịch vụ chấm bên ngoài, chấm xong là xóa." (ADR-1002, KB-27). Câu dài hơn, thẻ cao thêm |
| `LessonResultScreen_passed`, `_failed`, `_submit-error` | "Đạt bài 3", "Chưa đạt bài 3", "Học lại bài 3", "Học bài 4: Người Trung Quốc" | Hợp đồng dữ liệu không có số bài, nên dùng tên bài: "Đạt bài: %1$s" / "Lesson passed: %1$s"; "Chưa đạt bài: %1$s" / "Lesson not passed yet: %1$s"; "Học lại bài" / "Retake lesson"; "Học bài tiếp: %1$s" / "Next lesson: %1$s" (KB-36, KB-37) |
| `LessonResultScreen_submit-error` | "Kết quả đã giữ trên máy này. Gửi được thì bài 4 mở." | Tới khi có hàng chờ kết quả (lát 2): "Hãy gửi lại trước khi rời màn này, nếu không kết quả lượt này sẽ mất." / "Resend it before you leave this screen, or this result will be lost." (spec, mục 9, lát 1). Lát 2 đổi về chữ theo ảnh |
| Câu đúng sai, trả lời đúng (chưa có ảnh) | Nhãn "Đúng" ở lựa chọn và ở tiêu đề bảng phản hồi, như các dạng khác | "Đúng" cũng là tên một lựa chọn, nên "Sai" kèm nhãn "Đúng" đọc ngược đáp án. Lựa chọn dùng nhãn "Đáp án" (`exercise_answer_correct`), tiêu đề là "Chính xác" (KB-18) |
| `LessonResultScreen_passed`, `_failed` | Luôn có dòng ngưỡng hay thước điểm | Điểm của máy chủ trái với ngưỡng của bài trên máy thì bỏ dòng ngưỡng, thước và "Cần thêm", vì số sẽ mâu thuẫn với kết luận đạt hay chưa đạt |
| `LessonResultScreen_reminder-prompt` | "Bật nhắc lúc 20:00" | "Bật nhắc khoảng 20:00" (ADR-1005, KB-42) |
| `LessonResultScreen_reminder-denied` | "Quay lại app. Lời nhắc lúc 20:00 tự bật."; "Giờ nhắc vẫn là 20:00" | "Lời nhắc khoảng 20:00 tự bật."; "Giờ nhắc vẫn là khoảng 20:00" (KB-42) |
| `LessonScreen_wrong-first` | Luôn có dòng giải thích vì sao sai | Lựa chọn sai không có lời giải thích riêng thì bỏ dòng này và khoảng cách của nó, chỉ còn tiêu đề "Chưa đúng, thử lại nhé" và nút "Làm lại" (KB-4) |
| `LessonScreen_review-mistakes` | "Làm lại là xong bài, điểm bài không đổi. Để ôn sau thì các câu này vào Ôn tập." | Dễ hiểu là làm lại ngay thì câu không vào ôn tập, trong khi câu sai lần đầu luôn vào sổ lỗi sai (spec, mục 9). Đề xuất: "Làm lại ngay hay để sau đều được, điểm bài không đổi. Các câu này vẫn có trong Ôn tập." |

Screenshot test của các màn này chụp theo cột bên phải. `LessonScreen_wrong-first` vẫn chụp bản có giải thích như ảnh, thêm một test cho bản không có.

`LessonScreen_speech-tone-named` chỉ hiện khi phần thanh điệu được bật; bản phát hành đầu tắt phần này và dùng `LessonScreen_speech-tone-unknown` (KB-31). Đây không phải chỗ lệch.

### 2.4. Chỗ thiết kế còn thiếu

| Màn | Thiếu | Cách xử lý |
| --- | --- | --- |
| `LessonResultScreen_signup-prompt` | Nút "Đăng nhập bằng Google" chưa có logo Google, gói cũng không có file logo | Trước khi viết plan màn này, lấy logo từ bộ nhận diện chính thức của Google và theo quy định của họ về nút đăng nhập. Không tự vẽ, không đổi màu logo |
| `LessonResultScreen_streak` | "Tính từ Chủ nhật tuần trước" chỉ nói được chuỗi bắt đầu trong tuần trước | Ngày bắt đầu nằm trong tuần trước thì dùng câu trên ảnh. Còn lại, cả chuỗi dài hơn lẫn chuỗi bắt đầu trong tuần này, dùng khóa `lesson_result_streak_since_date`: "Tính từ ngày %1$s, gồm cả hôm nay." / "Since %1$s, including today."; `%1$s` là ngày và tháng, thêm năm khi khác năm nay |

## 3. Ánh xạ sang hệ thống thiết kế

Số liệu, trạng thái, màu, kiểu chữ của từng thành phần nằm ở [components.md](context/components.md). `context/<màn>.md` chỉ ghi vị trí và phần khác với bảng đó. Tên thành phần là đề xuất, plan có thể đổi.

| Phần tử trên thiết kế | Thành phần trong code |
| --- | --- |
| Thanh đầu bài, thanh tiến độ | `LessonTopBar`, `TopBar` (loading, error, phần kiểu đề), `AppIconButton`, `AppChip` (mới); `ProgressBar` (có sẵn, kiểm lại cỡ) |
| Nút | `AppButton`; nút chính hiện có là `PrimaryButton` |
| Từ, pinyin, câu chạm được | `ToneWord`, `PinyinText`, `TappableSentence`, `TappableWord`, `SentenceLine`, `HiddenWord` (mới) |
| Ô trả lời của các dạng bài | `AnswerOption`, `PictureOption`, `PairCard`, `WordTile`, `AnswerLine`, `BlankSlot` (mới) |
| Loa và sóng âm | `AudioButton`, `AudioRow`, `Waveform`, `ListenPrompt` (mới) |
| Bảng phản hồi, bảng nghĩa | `BottomSheetPanel`, `StatusBadge`, `HanVietNote`, `MeaningCard` (mới) |
| Hộp hỏi | `AppDialog`, `RadioRow` (mới) |
| Thẻ giới thiệu | `MeaningCard`, `GlossTable`, `GrammarCard` (mới) |
| Gõ pinyin, viết chữ | `PinyinField`, `PinyinKeyboard`, `PinyinKey`, `WritingPad` (mới) |
| Phần kiểu đề | `ExamTopBar`, `QuestionMap`, `ExamOption`, `ExamText`, `ExplanationCard` (mới) |
| Ghi âm | `RecordButton`, `LiveWaveform`, `SpeechCard`, `FactList`, `QuotaNote` (mới) |
| Kết quả chấm | `SpeechVerdict`, `SyllableScores`, `SentenceScores`, `SentenceSummary`, `SpeechPartTable`, `ToneChart`, `CompareRow`, `TipRow` (mới) |
| Hội thoại | `DialogueTurn`, `SpeakingTurnCard` (mới) |
| Vòng ôn câu sai | `RedoRow` (mới) |
| Kết quả bài | `ResultBand`, `ScoreLine`, `ScoreGauge`, `InfoCard`, `WordRow`, `FactRow`, `StreakWeek`, `SettingGroup`, `SettingRow` (mới) |
| Đang tải, lỗi | `Skeleton`, `StateMessage`, `StateArt` (mới) |

- **`WordTile`:** chữ Hán dùng `hanziLarge` chỉnh cỡ thành 40/48, không phải 56/64 của token (components.md, mục WordTile).
- **Thành phần mới cần thêm vào hệ thống thiết kế:** các tên ghi "mới" ở trên, cộng token khoảng cách, bán kính, cỡ và màu `scrim` ở components.md, mục 1. Thêm vào module core là thay đổi rủi ro cao. Phần làm câu hỏi dự kiến nằm ở `:core:exercise`, phần ghi âm ở `:core:audio` (spec, mục 9).

**Tài nguyên trong `handoff/`:** 32 biểu tượng và 5 hình mẫu. Lộ trình và bài thi vượt dùng chung các biểu tượng ở đây.

| File | Dùng ở |
| --- | --- |
| `ic_close.svg` | Nút thoát; dấu sai |
| `ic_check.svg` | Dấu đúng, đạt, việc đã xong |
| `ic_error.svg` | Cảnh báo Hán Việt lệch nghĩa; nét viết sai |
| `ic_info.svg` | Ghi chú đã trừ lượt (`wrong-text`) |
| `ic_flag.svg` | Nút báo lỗi câu |
| `ic_remove.svg` | Câu bỏ trống ở hàng số câu (`exam-review`) |
| `ic_visibility.svg`, `ic_visibility_off.svg` | Nút Pinyin; từ bị ẩn |
| `ic_volume_up.svg`, `ic_speed.svg` | Nghe; nghe chậm |
| `ic_play_arrow.svg`, `ic_stop_fill.svg` | Xem viết mẫu; dừng tiếng, dừng ghi |
| `ic_mic.svg`, `ic_mic_fill.svg` | Thẻ nói về micro, điểm nói; nút ghi âm |
| `ic_hearing.svg` | Đọc sang từ khác |
| `ic_lightbulb.svg` | Gợi ý viết chữ; lời khuyên phát âm |
| `ic_replay.svg` | Viết lại; nghe so ở `speech-tone-unknown`; học lại |
| `ic_backspace.svg` | Phím xóa của bàn phím pinyin |
| `ic_bookmark.svg`, `ic_bookmark_fill.svg` | "Lưu từ"; "Đã lưu" (chưa có màn vẽ) |
| `ic_delete.svg`, `ic_language.svg` | Hai ý trong `mic-rationale` |
| `ic_settings.svg`, `ic_undo.svg`, `ic_arrow_forward.svg` | Các bước ở `mic-blocked`, `mic-denied` |
| `ic_cloud_off.svg` | Không tải được bài; chưa gửi được kết quả |
| `ic_style.svg` | Câu kiểu đề ở kết quả chưa đạt |
| `ic_calendar_today_fill.svg`, `ic_history.svg` | Chuỗi ngày; từ đến hạn |
| `ic_notifications.svg`, `ic_schedule.svg`, `ic_chevron_right.svg` | Mời nhắc học |
| `LICENSE-Apache-2.0.txt` | Giấy phép của 32 biểu tượng, không áp cho `picture_*.svg` |
| `picture_student.svg`, `picture_book.svg`, `picture_teacher.svg`, `picture_person.svg`, `picture_things.svg` | Hình mẫu của câu chọn hình và thẻ từ |

- **Nguồn và giấy phép của biểu tượng:** Material Symbols Rounded của Google, Apache 2.0, theo ghi chép và tệp giấy phép của bộ HTML nguồn. File chép nguyên, không sửa; app chỉ đổi màu bằng `tint` từ vai trò màu.
- Khung nhìn của biểu tượng là `0 -960 960 960`. VectorDrawable không nhận gốc âm, nên khi chuyển phải bọc `path` trong `group` có `translateY="960"`, `viewportWidth` và `viewportHeight` là 960 (công cụ Vector Asset của Android Studio tự làm việc này).
- **Hình `picture_*.svg`** do AI của dự án tự vẽ cho prototype này, không lấy từ thư viện nào. Chúng là nội dung mẫu: hình thật của bài tải từ R2 qua `RemoteAssets`, nên các file này chỉ dùng cho dữ liệu giả và screenshot test, không đóng vào bản phát hành.
- Ảnh đại diện trong hội thoại là `picture_person.svg` và `picture_student.svg` cắt theo `viewBox` `34 4 52 52`.
- Màu trong `picture_*.svg` là màu sáng. Phần đầu của `id` mỗi `path` cho biết vai trò màu:

| Tiền tố `id` | Sáng | Tối |
| --- | --- | --- |
| `ink` | `onSurface` | `surfaceContainerLowest` |
| `skin` | `inversePrimary` | `onSurface` |
| `cloth` | `primary` | `inversePrimary` |
| `coat` | `outline` | `surfaceContainerHighest` |
| `trim` | `inversePrimary` | `primary` |
| `paper` | `surface` | `onSurface` |
| `board` | `surfaceVariant` | `onSurface` |

- Ở bản tối, nền của khung hình là `onSurfaceVariant`.
- **Nét chữ Hán** của màn viết chữ lấy từ Hanzi Writer Data (giấy phép Arphic), không có trong gói này. Đó là dữ liệu của nội dung; giấy phép phải được người xem lại trước khi phát hành (ADR-1007).
- Đường thanh, vòng chờ chấm, đường giọng, sóng âm và lưới ô viết là hình vẽ bằng code theo components.md, mục 2, không có file SVG.

## 4. Luồng thao tác

- `loading` tải xong thì vào câu đầu; máy chủ lỗi thì sang `error`, "Thử lại" quay về `loading`. Mở bài đang dở bằng lối khác nút "Học tiếp" thì hiện `resume-dialog`.
- Một câu: chọn, bấm "Kiểm tra", sang `correct` hoặc `wrong-first`; "Làm lại" rồi sai lần nữa thì sang `wrong-final`. Câu hai lựa chọn sai là sang thẳng `wrong-final`. "Tiếp tục" sang câu sau.
- Chạm từ trong đề mở `word-sheet`; nút cờ mở `report-dialog`; nút thoát mở `exit-dialog`. Đóng thì về đúng câu.
- Câu nói: lần đầu chưa có quyền thì `mic-rationale`, từ chối thì `mic-denied` hoặc `mic-blocked`. Có quyền thì `recording`, `scoring`, rồi một màn kết quả `speech-*`, hay `no-speech`, `too-noisy`, `wrong-text`, `scoring-error`. Hết lượt thì `quota-before-recording`, ghi xong sang `quota-exceeded`. Bỏ qua lần thứ hai trong bài thì hiện `speaking-off-dialog`.
- Hội thoại: `dialogue-partner-turn` và `dialogue-user-turn` luân phiên, lượt có chấm qua `dialogue-scored`, hết đoạn thì `dialogue-last-turn`.
- Cuối bài: phần kiểu đề nếu có (`exam-question`, `exam-submit-dialog`, `exam-review`), vòng ôn câu sai nếu có (`review-mistakes`), rồi `LessonResultScreen`.
- Kết quả: một trong `passed`, `speaking-skipped`, `failed`, `submit-error`. Sau đó `streak` nếu chuỗi vừa tăng. Lần đạt bài đầu tiên thì thay `streak` bằng `signup-prompt` (chỉ với khách) rồi `reminder-prompt`; máy chưa cho gửi thông báo thì `reminder-denied`.

## 5. Vị trí quảng cáo

Không có. Bản 1 không có quảng cáo (ADR-1006).

## 6. Chuyển sang Compose

- **Phải giống bản mẫu:** bố cục, thứ tự thành phần, chữ (mục 2.1), vai trò màu và kiểu chữ, trừ chỗ lệch ở mục 2.3.
- **Được phép khác:** cách vẽ chữ và bóng của hệ thống, hiệu ứng chuyển động, chênh lệch nhỏ theo lưới 4 dp.
- **Màn hình thấp và chữ lớn:** thanh đầu và nút đáy ghim, phần giữa cuộn. Bảng phản hồi cao hơn chỗ còn lại thì nội dung bảng cuộn, nút vẫn thấy. Bàn phím pinyin và ô viết chữ phải dùng được ở khung 360 x 640 (KB-43).
- **Cỡ của từ hỏi lớn** (`ToneWord` [display]; số đo ở components.md, mục ToneWord). Chiều cao khung là chiều cao cửa sổ app, gồm cả thanh hệ thống; test ca biên 699 dp (cách 2) và 700 dp (cách 1). Nó chọn cách bắt đầu trong danh sách dưới: khung cao từ 700 dp bắt đầu từ cách 1; khung cao dưới 700 dp bắt đầu từ cách 2 (`hanziDisplayCompact`); khung cao dưới 700 dp mà bảng phản hồi đang mở thì bắt đầu từ cách 3 (`hanziLarge`). Sau đó xét bề rộng: đo bề rộng thật của cả hàng, gồm từ, khoảng cách 8 và `AudioButton` nếu có, ở cỡ chữ đang dùng (cỡ chữ hệ thống, và cỡ chữ Hán trong Cài đặt của app khi có màn đó), rồi từ cách bắt đầu đó lấy cách đầu tiên vừa bề rộng nội dung:
  1. `hanziDisplay`, pinyin `pinyinLarge`, đường thanh cao 52.
  2. `hanziDisplayCompact`, pinyin `pinyinMedium`, đường thanh cao 36. Từ hai chữ ở khung 360 dùng cỡ này: 204 + 8 + 56 = 268, vừa 328.
  3. `hanziLarge`, pinyin `pinyinMedium`, đường thanh cao 24. Ở chữ hệ thống 100%, nếu chỉ vì bề rộng thì từ ba chữ trở lên mới tới cỡ này.
  4. Vẫn `hanziLarge`, nút loa xuống dòng dưới, sát mép trái.
  5. Từ một mình một dòng mà vẫn không vừa thì xuống dòng giữa hai âm tiết; chữ Hán, pinyin và đường thanh của một âm tiết luôn đi cùng nhau.

  Không co chữ theo tỷ lệ tự do. Mọi âm tiết của một từ cùng một cỡ. Đã chọn cỡ theo hai điều kiện trên mà vẫn thiếu chiều cao thì cuộn.

  Ẩn pinyin (`showPinyin = false`) thì đường thanh cũng ẩn và bề rộng của từ chỉ tính theo chữ Hán, nên từ có thể vừa ở cỡ lớn hơn; khoảng cách và bề rộng tối thiểu khi đó ở components.md, mục ToneWord.

  Chữ hệ thống 200% theo đúng thứ tự này. Compose phóng chữ không tuyến tính trên mọi bản Android. Ví dụ từ có nút loa; hàng còn 315 cho từ ở khung 411, 264 ở khung 360:

  | Từ | Khung 411 x 891 | Khung 360 x 640 |
  | --- | --- | --- |
  | Hai chữ, pinyin dài nhất (`zhuāng` hai lần) | Cách 1: `hanziDisplay` rộng 294, nút loa cùng hàng | Cách 2: `hanziDisplayCompact` rộng khoảng 254 (ước tính, chưa đo), nút loa cùng hàng |
  | Ba chữ (`zhuāng`, `dōng`, `xi`) | Chưa đo | Cách 4: `hanziLarge` rộng 291, nút loa xuống dòng dưới |

  Code luôn đo bề rộng thật, không chọn theo phiên bản Android hay theo bảng này. Test đặt cỡ chữ bằng `Density(density, fontScale = 2f)`: cách này cũng phóng không tuyến tính, đúng cỡ người dùng thấy.
- **Trạng thái nhấn:** ripple mặc định của Material cho mọi phần chạm được; thiết kế không vẽ trạng thái này.
- **Hiệu ứng chạy mãi** (`loading`, `scoring`, sóng âm ở `recording`): screenshot test dừng đồng hồ và chụp ở thời điểm cố định (`CLAUDE.md`, mục Viết một feature mới).

## 7. Tiêu chí khi duyệt

AI soát gói khi lập; ô chưa đánh dấu là phần chưa kiểm được ở bước thiết kế.

- [x] Đủ các màn mà spec mục 4 liệt kê, kể cả bốn bản tối.
- [x] Vùng quảng cáo: không có.
- [x] Giao diện và nội dung không được thiết kế để thu hút chủ yếu trẻ em.
- [ ] Đủ tài nguyên: còn thiếu logo Google (mục 2.4).
- [ ] Dùng đúng màu, chữ, khoảng cách, thành phần của hệ thống thiết kế (token và thành phần còn thiếu ở mục 3).
- [ ] Chữ đúng bảng chữ, không bị cắt hay tràn.
- [ ] Bố cục và thứ tự thành phần giống bản mẫu; lệch về vị trí không quá một bước lưới 4 dp.
- [ ] Vùng chạm đủ lớn (ít nhất 48 dp), chữ dễ đọc.
- [ ] Dùng được ở màn hình thấp (360 x 640): nội dung cuộn được, chữ không chồng nhau, nút chính không bị che hay cắt.

## 8. Kết quả đối chiếu

Chưa có. Chạy `scripts/design-compare.sh lesson` khi đã có ảnh chuẩn screenshot.
