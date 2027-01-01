# Đọc APK 5 app học tiếng Trung

Ngày đọc: 2026-12-30. Phân tích tĩnh: manifest, bảng tài nguyên (`aapt2`), assets, thư viện native, tên lớp và chuỗi trong mã giải biên dịch (`jadx --no-res`). Không chạy app, không gọi máy chủ của app.

**Trạng thái: chưa đủ.** Phần công nghệ, tài nguyên, dạng bài và bản dịch đã đọc cả 5 app. Phần đọc mã sâu mới làm một phần; xem mục 9.

Quy ước mức chắc chắn:

- **[Thấy]**: có trực tiếp trong APK (tên file, layout, lớp, chuỗi).
- **[Suy ra]**: đoán từ tên hoặc từ hiểu biết chung về SDK, chưa kiểm bằng cách chạy app hay đọc luồng xử lý.
- **Chưa xác định**: chưa tìm, hoặc tìm chưa thấy. Không có nghĩa là app không có.

Lớp của một SDK nằm trong APK không chứng minh app đang dùng SDK đó.

## 1. Bảng so sánh

| | SuperChinese | HelloChinese | Chinesia | ChineseSkill | HeyChina |
| --- | --- | --- | --- | --- | --- |
| Package | com.superchinese | com.hellochinese | com.zysd.chinesia | com.chineseskill | com.eup.heychina |
| Phiên bản | 6.10.2 | 7.13.5 | 3.0.3 | 6.6.88 | 3.0.3 |
| Giao diện | View (1013 layout), có thư viện Compose | View (1184 layout) | View (835 layout) | View cũ (563 layout) cộng Compose mới | Compose Multiplatform, 1 activity |
| Số activity | 261 | 227 | 108 | 97 | 1 |
| minSdk / targetSdk của bản kéo về | 32 / 36 | 32 / 36 | 32 / 37 | 26 / 36 | 24 / 36 |
| Tổng base và split | 187,5 MB | 48,5 MB | 147,4 MB | 101,7 MB | 35,9 MB |
| Phần nặng nhất | native 73,4 MB; dex 39,7; res 30,1 | dex 19,1 MB; res 14,0 | native 64,1 MB (hai kiến trúc); dex 39,9; res 26,9 | res 32,2 MB; native 29,8; dex 27,8 | dex 15,4 MB; native 8,4; tài nguyên Compose 5,7 |
| Chấm phát âm | Microsoft Speech, `libskegn`; dấu vết ChiVox và iFlytek | Mô hình trên máy, dạng PocketSphinx | Microsoft Speech, `libssound` | Microsoft Speech, `libskegn` | Gửi máy chủ của app (`v2/speech/score`) |
| Hoạt ảnh | Lottie, PAG | Lottie | Rive, PAG, Lottie | Rive, Lottie | Rive, Lottie |
| Ôn ngắt quãng | Mức thành thạo, máy chủ quyết định [Suy ra] | Có màn SRS, chưa rõ thuật toán | Có bộ thẻ ôn, chưa rõ thuật toán | Flashcard 4 mức nhớ, chưa rõ thuật toán | Hàng đợi từ máy chủ, có `stability` |
| Chuỗi tiếng Việt | 1553 / 1810 | 1919 / 2162 | 2017 / 2250 | 2269 / 2645 | Nằm trong code, chưa đếm được độ đủ |

Ghi chú:

- minSdk 32 ở ba app có thể chỉ là của biến thể Play giao cho máy này, không phải mức thấp nhất app hỗ trợ [Suy ra].
- Số chuỗi gồm cả chuỗi của thư viện. Chuỗi tiếng Việt thiếu so với tổng không có nghĩa là giao diện thiếu bản dịch (mục 6).

## 2. Công nghệ, quyền và SDK

| | SuperChinese | HelloChinese | Chinesia | ChineseSkill | HeyChina |
| --- | --- | --- | --- | --- | --- |
| Quyền đáng chú ý | micro, camera, vẽ đè, vị trí phụ, Bluetooth, trạng thái máy, dịch vụ nền micro và phát nhạc | micro, bộ nhớ, dịch vụ phát nhạc | micro, camera, lịch, ảnh/âm thanh/video, vẽ đè, đọc log, trạng thái máy | micro, báo thức chính xác | micro, sinh trắc học |
| Phát audio, video | Media3 | Media3, dịch vụ phát nền | Media3 | Media3 | Media3 hoặc ExoPlayer (tên bị rút gọn) |
| Nhận dạng, TTS | Có gói provider `azure`, `doubao`, `microsoft`; có mô hình dữ liệu cấu hình tổng hợp giọng | Chưa xác định TTS | Microsoft Speech SDK | Microsoft Speech SDK | `SpeechRecognizer` và `TextToSpeech` của Android |
| Phân tích, đo lường | Adjust, Aliyun SLS, Crashlytics, Facebook; có `io.appmetrica` | Firebase | Adjust, Facebook, Firebase | Adjust, Facebook, Firebase | Firebase Analytics, Crashlytics, Messaging |
| Đăng nhập | Facebook, LINE, Naver, VK, WeChat | Chưa xác định đủ | LINE, Kakao, Naver, QQ, X, Weibo, WeChat, điện thoại, email | Email; phần còn lại chưa xác định | Ẩn danh, email, Google, Apple |
| Thanh toán | Play Billing, Alipay, WeChat, PayPal, Braintree | Play Billing | Play Billing, Alipay, WeChat | Play Billing | Play Billing, chuyển khoản ngân hàng |
| Khác | Agora (nói chuyện trực tiếp) [Suy ra], ML Kit quét mã, Geetest, nhiều SDK đẩy tin của hãng máy Trung Quốc | MMKV, Room, okdownload | MMKV, Room, Logan, Qiniu | MMKV, Room, FileDownloader, kiểm giấy phép | Ktor, WorkManager, Play Integrity kiểu PairIP |

Chi tiết đáng chú ý:

- **SuperChinese** gộp rất nhiều nhà cung cấp. Riêng `libagora-rtc-sdk.so` 28,1 MB, `libskegn.so` 9,4 MB, Microsoft Speech khoảng 12 MB [Thấy]. Có layout `dialog_ad_fill` và model `AdInfo*`, có thể là quảng cáo; chưa rõ nguồn.
- **HelloChinese** có `assets/score` (5,5 MB: `mdef`, `sendump`, `means`, `variances`, `transition_matrices`). Đây là dạng mô hình âm học của PocketSphinx [Suy ra], đi cùng `libvoice.so`. `assets/recognition/gf.bin` và `libcharacterhmm.so` nhiều khả năng là nhận dạng chữ viết tay [Suy ra].
- `libskegn` là engine của STKouyu (thương hiệu quốc tế SpeechSuper) và `libssound` là của SingSound [Suy ra từ tên thư viện và gói `com.stkouyu`, `com.xs`].
- **HeyChina** trước đây là app Flutter, nay viết lại bằng Kotlin Multiplatform và Compose Multiplatform. README đóng nhầm trong APK nói rõ việc chép dữ liệu từ app Flutter cũ [Thấy]. Có lớp quảng cáo AdMob banner, interstitial, rewarded; có API đổi lượt xem quảng cáo lấy thưởng (`v2/rewards/ad`).
- Gói `com.google.android.gms.ads` có trong SuperChinese, Chinesia, ChineseSkill, nhưng gói này cũng chứa phần lấy mã quảng cáo. Ba app này có hiện AdMob hay không: chưa xác định.

## 3. Trình chạy bài học

### 3.1. SuperChinese

Mỗi dạng là một lớp trong `course/template` cộng một layout; dữ liệu câu hỏi có trường `template`. Tên lớp viết tắt pinyin, nên cột nghĩa phần lớn là suy ra.

| Dạng | Bằng chứng |
| --- | --- |
| Chọn đáp án (XZT) | `LayoutXZT`, `LayoutXZTCharacter`, `LayoutXZTFlashCard`, `OptionsLayoutGrid`, `OptionsLayoutLinear` |
| Phán đoán đúng sai (PDT) | `LayoutPDT`, `layout_pdt_answer`; biến thể `LayoutPDTZC` |
| Điền vào chỗ trống (TKT) | `LayoutTKT`, `LayoutTKTSimple`, `LayoutSortTKTWord`, `drag_word_tkt` |
| Sắp xếp câu | `LayoutSortSentence`, `adapter_sort_sentence`, `drag_word` |
| Ghi âm, đọc theo (LYT) | `LayoutLYT`, `LayoutLYTCharacter`, `recording_panel` |
| Hội thoại, đóng vai (DHT) | `LayoutDHT`, `adapter_dht_sys`, `adapter_dht_user` |
| Dịch (FY) | `LayoutFy` |
| Đọc bài khóa (KeWen) | `LayoutKeWen`, `LayoutKeWenSentence`, có `mEvaluatorListener` (chấm điểm) |
| Viết chữ | `LayoutWriting`, `LayoutXHZ`, `LayoutXHZWord`, `LayoutCharacterWrite`, `adapter_hanzi_write` |
| Gõ chữ | `LayoutCharacterInput` |
| Pinyin | `LayoutPinyinCard`, `LayoutPinyinGrid`, `LayoutPinyinList`, `LayoutPinyinIntro` |
| Thẻ từ, ngữ pháp, hình | `LayoutWord`, `LayoutWordReview`, `LayoutGrammar`, `LayoutGrammarExplain`, `LayoutGraphic` |
| Chưa rõ nghĩa | `LayoutDCT`, `LayoutDWTK`, `LayoutZCT`, `LayoutXSD`, `LayoutCHZC` |

App còn có màn `DebugExerciseTypeActivity` lấy danh sách dạng bài từ máy chủ [Thấy].

### 3.2. HelloChinese

Dạng bài đánh số: 104 layout `fragment_q<số>` (39 thuộc dải q3001 trở lên, nhiều khả năng của khóa mới "HC3" [Suy ra]) và 9 layout `fragment_tone1` đến `fragment_tone9`. Số thứ tự không cho biết nghĩa; muốn biết từng mã phải đọc lớp fragment tương ứng, chưa làm.

| Dạng | Bằng chứng |
| --- | --- |
| Chọn đáp án có hình hoặc audio | `layout_lesson_pic_option`, `layout_lesson_item_with_pic`, `layout_lesson_item_audio` |
| Ghép cặp | `MatchingPairActivity`, `layout_item_matching`, `item_matching_question_layout` |
| Gõ chữ, gõ pinyin | `HC3TypingActivity`, `input_mode_check_button`, `layout_custom_keyboard` |
| Nói, đọc theo | `HC3SpeakingLessonActivity`, `layout_speaking_controller`, `layout_speak_result_card` |
| Đóng vai hội thoại | `DialogLessonRolePlayActivity`, `ImmerseRolePlayActivity` |
| Viết chữ | `CharacterWritingActivity`, `FastWritingActivity`, `character_wiringting_view` |
| Thanh điệu | `ToneLessonActivity`, `fragment_tone1` đến `9`, ngân hàng câu `tone/question_bank.json` |
| Dịch từng từ | `HC3LiteralTransActivity`, `layout_literal_trans_cell` |
| Câu hỏi trong video | `layout_video_question_view` |
| Nghe hiểu, đọc hiểu | `ImmerseListeningExerciseActivity`, `ReadingQuizActivity` |
| Trò chơi (9) | `game_versions.json`: nghe hiểu, nhớ từ, nhận chữ, ngữ pháp, lưu loát, dịch, nhớ âm, phân loại, ghép cặp |
| Chat với AI | `AIChatActivity`, `AIChatFinishActivity` |

### 3.3. Chinesia

| Dạng | Bằng chứng |
| --- | --- |
| Chọn đáp án theo hình hoặc audio | `hsk3_subject_base_img_choose_option_view`, `hsk3_subject_base_audio_choose_option_view` |
| Nối cặp | `hsk_subject_conn_options_view`, `adaptive_pair_options_view` |
| Sắp xếp | `hsk3_subject_sort_options_view`, `adaptive_sort_answer_view`, `scene_question_sort_words_view` |
| Ghép từ, chính tả | `hsk_subject_word_spell_view`, `common_spell_word_view` |
| Điền chỗ trống | `adaptive_fill_blank_input_view`, `pinyin_subject_listen_and_fill_blanks_view` |
| Nghe rồi nói | `hsk3_subject_listen_and_speech_view`, `speak_subject_read_sentences_view` |
| Hội thoại nói | `speak_subject_speech_dialog_view`, `scene_ai_dialogue_view` |
| Đúng sai | `speak_judge_right_error_item_view`, `scene_subject_opt_judge_options`, `pinyin_subject_judge_audio_view` |
| Chọn thanh điệu, đọc theo thanh | `pinyin_subject_listen_audio_chose_pinyin_tone_view`, `pinyin_tone_follow_read_tone_view` |
| Viết chữ | `hsk_subject_write_word_view` |
| Viết câu, viết bài luận | `adaptive_write_sentence_input_view`, `adaptive_write_an_essay_view` |
| Đọc hiểu nhiều câu hỏi con | `adaptive_main_with_subquestions_subject_view` |
| Xem video rồi trả lời | `scene_question_watch_video_view`, `base_video_choose_option_view` |

App có nhiều trình chạy song song (`hsk_`, `hsk3_`, `scene_`, `speak_`, `adaptive_`, `pinyin_`), nên cùng một dạng bài được dựng lại nhiều lần [Suy ra].

### 3.4. ChineseSkill

Dạng bài đánh số theo nhóm: 19 layout câu (`cn_sentence_model_view_*`, một cái tên `not_use`), 11 layout từ (`cn_word_model_view_*`), 8 layout thử thách, 4 layout pinyin.

| Dạng | Bằng chứng |
| --- | --- |
| Chọn từ theo hình | `cn_word_model_view_*`, `include_word_model_01_card_elem` |
| Ghép cặp | `include_card_match_elem`, `item_phrase_match` |
| Kéo thả sắp xếp câu | `item_sentence_drag_top_item`, `item_sentence_drag_btm_item` |
| Hỏi đáp, hội thoại | `cn_sentence_model_view_qa`, `include_sentence_ab_a`, `include_sentence_ab_b` |
| Video | `cn_word_model_view_3_video`, `abs_sentence_exam_model_02_video` |
| Pinyin | `cn_pinyin_test_model_01`, `_02`, `_04` |
| Chính tả | `fragment_pd_learn_dictation` |
| Nói | `SpeakTestActivity`, `fragment_speak_try` |
| Đóng vai | `fragment_role_play_ab`, `fragment_role_play_auto` |
| Viết chữ | `cn_character_stroke_view_new`, `HandWriteGroupActivity` |
| Trò chơi | `plus_fragment_*`: xếp gạch, chọn từ, nghe từ, ghép từ, ngữ pháp, câu, thanh điệu và nhóm khác |

Nghĩa của từng mã số chưa xác định.

### 3.5. HeyChina

14 mẫu bài, đọc thẳng từ khóa chuỗi `player_tpl_*`. Câu hỏi còn có mã loại `player_q_k1` đến `k27` (thiếu `k17`). Đây là app có danh mục dạng bài rõ nhất.

| Dạng | Bằng chứng |
| --- | --- |
| Giới thiệu | `player_tpl_intro` |
| Chọn một | `player_tpl_choice` |
| Chọn nhiều | `player_tpl_multi_choice` |
| Chọn hình | `player_tpl_picture_choice` |
| Ghép cặp | `player_tpl_match` |
| Sắp xếp | `player_tpl_order` |
| Dựng câu, dựng từ | `player_tpl_build` |
| Bỏ phần thừa | `player_tpl_remove_extra` |
| Điền | `player_tpl_fill` |
| Nói | `player_tpl_speak` |
| Viết chữ | `player_tpl_write` |
| Thanh điệu | `player_tpl_tone` |
| Chính tả | `player_tpl_dictation` |
| Ghép âm (thanh mẫu, vận mẫu) | `player_tpl_blend` |

Phần nói trả về kết quả từng chữ và đường cao độ: `SpeechVerdict` có `accuracy`, `fluency`, `coverage`, `chars`, `syllables`, `pitch`; `PitchContour` có đường của người học và đường mẫu [Thấy].

### 3.6. Gộp cả 5 app

"Có" nghĩa là thấy dấu vết. "?" nghĩa là chưa xác định, không phải là không có.

| Dạng bài | SuperChinese | HelloChinese | Chinesia | ChineseSkill | HeyChina |
| --- | --- | --- | --- | --- | --- |
| Chọn đáp án | Có | Có | Có | Có | Có |
| Chọn hình | Có | Có | Có | Có | Có |
| Đúng sai | Có | ? | Có | ? | Phần thi có |
| Ghép cặp | ? | Có | Có | Có | Có |
| Sắp xếp câu | Có | Có [Suy ra] | Có | Có | Có |
| Điền chỗ trống | Có | Có [Suy ra] | Có | ? | Có |
| Gõ chữ hoặc pinyin | Có | Có | Có | Có | ? |
| Chính tả | ? | ? | Có | Có | Có |
| Đọc theo, chấm giọng | Có | Có | Có | Có | Có |
| Hội thoại, đóng vai | Có | Có | Có | Có | Có (HeyAI) |
| Viết chữ theo nét | Có | Có | Có | Có | Có |
| Thanh điệu, pinyin | Có | Có | Có | Có | Có |
| Dịch | Có | Có | ? | ? | ? |
| Viết đoạn, bài luận | Có (AI) | ? | Có | ? | Sửa ngữ pháp bằng AI |
| Câu hỏi trong video | ? | Có | Có | Có | ? |
| Trò chơi riêng | ? | Có (9) | ? | Có (khoảng 10) | Có (đèn lồng) |
| Chat AI | Có | Có | Có | ? | Có |

## 4. Nội dung và dữ liệu

| | Đóng gói trong APK | Dấu vết tải về |
| --- | --- | --- |
| SuperChinese | Âm hiệu, hoạt ảnh, phông chữ, dữ liệu của engine chấm giọng (`native_cn.res`, 23,7 MB, có bảng 121.718 từ sang pinyin) | `DownloadActivity`, model `LessonGuideZip`, `LessonOfflineDirectory`, `Cdn`; cơ sở dữ liệu GreenDAO |
| HelloChinese | Mục lục khóa học theo từng ngôn ngữ, bài pinyin, bài thanh điệu, 138 hoạt ảnh `u1` đến `u138` | okdownload; nội dung chi tiết từng bài không thấy trong APK, nhiều khả năng tải về [Suy ra] |
| Chinesia | Hoạt ảnh, âm hiệu, nét của 3 chữ mẫu | `CommonDownloadResActivity`; nội dung bài nhiều khả năng tải về [Suy ra] |
| ChineseSkill | Mục lục bài (`unit_info/cn`), cơ sở dữ liệu trò chơi SQLite, bảng tách bộ phận chữ | `OfflineAllActivity`, `fragment_download_materials`, FileDownloader |
| HeyChina | 1.939 file nét chữ, 755 mẹo học, bảng giản sang phồn | `ContentPack`, `PackManifest` (có phiên bản, mã băm, đường tải); tải bài để học khi mất mạng |

Cấu trúc bài học thấy được:

- **HelloChinese** (`newhsk/course.txt`): 6 phần ở bản tiếng Anh (A1 trở lên, gắn HSK), phần đầu 20 unit; mỗi unit có `stages`, danh sách ngữ pháp `gs` và từ vựng `ws` theo chặng A1, A2, B1, B2, cờ `premium`, bài giảng nghe `ttInfo`, truyện `storyInfo`, và "skill" ghép từ nhiều unit. Hai khóa cũ (`cat1_main`, `cat2_main`) mã hóa một phần.
- **HeyChina**: khóa học, chương, bài, unit, câu hỏi. Câu hỏi có `template`, `instruction`, `Prompt`, `Option`; đáp án có `type`, `value`, `values`, `accepted`, `pairs`, `slots`. Kết quả gửi lên theo lô (`AttemptBatch`) và có hàng đợi gửi lại (`OutboxWorker`).
- **SuperChinese**: `Lesson` gồm từ, ngữ pháp, bài khóa, câu hỏi, tổng kết; câu hỏi có `template`, `config`, `countdown` và nội dung JSON (`subject`, `pinyin`, `audio`, `image`, `items`, `answers`, `children`).
- **ChineseSkill**, cơ sở dữ liệu trò chơi: 3.137 từ, 1.200 câu ngữ pháp, 300 điểm ngữ pháp, 302 cụm từ; mỗi ngôn ngữ dịch là một cột.

Dữ liệu nét chữ:

- **HeyChina**: JSON `strokes` (đường SVG) và `medians` (đường giữa nét), lấy từ hanzi-writer-data và Make Me a Hanzi, giấy phép Arphic Public License; README ghi rõ `medians` dùng để chấm nét viết [Thấy].
- **ChineseSkill**: có giấy phép animCJK và `graphicsJaKana.txt`; bảng tách chữ có mã kiểm của nét. Nguồn nét chữ Hán chưa xác định.
- **Chinesia**: file nét của 3 chữ (中, 人, 木) dạng điểm theo tỉ lệ. Nguồn cho các chữ khác chưa xác định.
- **SuperChinese, HelloChinese**: chưa xác định định dạng. HelloChinese có `svg/d3.js` và `svg.html`.

## 5. Ôn ngắt quãng

- **HeyChina** [Thấy]: API `v2/review/queue`; `ReviewItem` có `dueAt`, `stability`, `intervals`; người học chấm 3 mức: quên, khó, tốt; lý do ôn gồm đến hạn, từ mới, từ yếu. Trường `stability` giống mô hình FSRS [Suy ra]; máy chủ tính khoảng cách [Suy ra].
- **SuperChinese** [Thấy]: module `review2` với 5 trạng thái: yếu, đang củng cố, quen, tự đánh dấu quen, thành thạo; hệ số theo lượt làm lại 1, 2, 3, từ 4; có "ôn sâu", sổ câu sai, báo cáo. Không thấy tên thuật toán.
- **ChineseSkill**: âm thanh và hoạt ảnh `srs_*` cho 4 mức (quên, khó, tốt, hoàn hảo). Thuật toán chưa xác định.
- **HelloChinese**: `layout_srs_info`, `AIReviewActivity`, `DifficultKpListActivity`. Thuật toán chưa xác định.
- **Chinesia**: `review_deck_guide`, `review_goals_config_view`, sổ câu sai. Thuật toán chưa xác định.

## 6. Ngôn ngữ và bản tiếng Việt

Danh sách ngôn ngữ của APK dài hơn thực tế vì thư viện mang theo bản dịch riêng. Số chuỗi cho thấy app tự dịch chừng 11 đến 17 ngôn ngữ, đều có tiếng Việt.

- **SuperChinese**: tiếng Việt 1553 chuỗi, ngang các ngôn ngữ khác (1440 đến 1571).
- **HelloChinese**: tiếng Việt 1919 chuỗi, cao nhất là tiếng Ý 1980. **Khóa HSK mới bản tiếng Việt có 4 phần, bản tiếng Anh có 6 phần**; số "skill" là 19 so với 21.
- **Chinesia**: tiếng Việt 2017, ngang các ngôn ngữ chính (khoảng 2019).
- **ChineseSkill**: tiếng Việt 2269, nhiều nhất trong các ngôn ngữ ngoài mặc định.
- **HeyChina**: có 7 lá cờ ngôn ngữ (Việt, Anh, Indonesia, Nhật, Hàn, Nga, Thái). Chuỗi nằm trong code. Có phần học riêng cho người Việt: cầu Hán Việt (`han_viet_drill`), theo nhóm gốc Hán Việt.

Chất lượng câu dịch chưa đánh giá.

## 7. Trả phí, thử nghiệm và cấu hình từ xa

- **SuperChinese**: nhiều tầng: VIP, VIP có gói học, gói "Chao" cho luyện nói AI, quà, ví, kim cương, phiếu giảm giá, rút thăm thẻ. Không thấy gói Firebase Remote Config dưới tên gốc; model `Config`, `UserAppConfig` cho thấy cấu hình lấy từ máy chủ riêng [Suy ra].
- **HelloChinese**: Premium và Premium Plus (`PremiumIntroActivity`, `PremiumPlusIntroActivity`, `PremiumPurchaseActivity2New`), khuyến mãi `SpecialSaleActivity`, đếm ngược, bán xu. Có Firebase Remote Config và ABT.
- **Chinesia**: hướng dẫn dùng thử 7 ngày, màn trả phí khi hết thử (`free_trial_over_guide_paywall`), gói giữ chân người sắp rời, hệ năng lượng (`hsk3_energy_*`). Có Remote Config và ABT.
- **ChineseSkill**: `Subscription2Activity`, `include_tips_billing_wall`, quà mua (`dialog_prompt_purchase_gift`). Có Remote Config, ABT và file mặc định `remote_config_defaults`, chưa đọc.
- **HeyChina**: gói 6 tháng, 1 năm, trọn đời; gói HeyAI bán riêng hoặc kèm; bảng so sánh miễn phí với trả phí; mở khóa theo kỹ năng; dùng thử; khuyến mãi tự động cho người mới. Các chuỗi giống khóa cấu hình từ xa: `ads_banner_enabled_android`, `bank_transfer_enabled_android`, `sale_android`, `force_update` [Suy ra].

Có thư viện ABT chỉ cho biết app có thể chạy thử nghiệm A/B. Chưa tìm được tên thử nghiệm nào ở cả 5 app.

## 8. Quan hệ mã nguồn

- **ChineseSkill chung mã với họ LingoDeer** [Thấy]: gói gốc là `com.lingo.lingoskill` và `com.lingodeer`, APK mang mục lục và huy hiệu của hàng chục ngôn ngữ khác.
- Năm app không thấy dấu hiệu chung mã nguồn với nhau: gói gốc, cách đặt tên và khung giao diện đều khác.
- SuperChinese và ChineseSkill cùng dùng `libskegn` và Microsoft Speech, tức là chung nhà cung cấp, không phải chung mã.

## 9. Chưa làm

1. Nghĩa từng mã dạng bài của HelloChinese (104 layout `q`) và ChineseSkill.
2. Nghĩa 5 lớp viết tắt của SuperChinese: DCT, DWTK, ZCT, XSD, CHZC.
3. Engine chấm giọng nào thật sự được gọi, khi nào chuyển engine (SuperChinese, Chinesia, ChineseSkill).
4. Thuật toán ôn của 4 app ngoài HeyChina.
5. Khóa Remote Config cụ thể và thử nghiệm A/B; file `remote_config_defaults` của ChineseSkill.
6. Quảng cáo ở SuperChinese, Chinesia, ChineseSkill.
7. Định dạng nét chữ của SuperChinese, HelloChinese, và nguồn đầy đủ của Chinesia, ChineseSkill.
8. Phạm vi học khi mất mạng của từng app; bảng dữ liệu của Room và GreenDAO.
9. Đăng nhập của HelloChinese và ChineseSkill; phần Compose của SuperChinese dùng ở đâu.

## 10. Gợi ý cho app của nhóm

1. **Một trình chạy bài, khoảng 14 mẫu.** Danh mục của HeyChina là điểm xuất phát tốt: mỗi câu hỏi có `template`, đề bài, lựa chọn, đáp án và cấu hình riêng. Tránh nhiều trình chạy song song như Chinesia, hay mã số không tên như HelloChinese và ChineseSkill.
2. **Chấm phát âm qua máy chủ của nhóm.** HeyChina làm vậy và app nhẹ hơn nhiều (35,9 MB); SDK chấm giọng trên máy cộng khoảng 9 đến 21 MB. Cần thiết kế trước trạng thái chờ, lỗi mạng và nút bỏ qua không trừ điểm. Kết quả nên có điểm từng chữ và đường thanh điệu.
3. **Gói bài học có phiên bản và mã băm**, tải theo bài, kết quả gửi theo lô có gửi lại. Mẫu dự án hiện yêu cầu app luôn có mạng (ADR-0024), trong khi các app này có phần tải bài; muốn học khi mất mạng thì phải quyết định lại điều đó.
4. **Nét chữ: hanzi-writer-data**, có sẵn đường nét và đường giữa để chấm. Phải kiểm và ghi công theo giấy phép Arphic trước khi phát hành.
5. **Ôn tập do máy chủ xếp lịch**, app chỉ gửi mức nhớ và hiện lý do ôn. Ba đến bốn mức nhớ là đủ.
6. **Lợi thế cho người Việt:** HeyChina có phần Hán Việt (`han_viet_drill`; trên máy chỉ thấy trang đọc, không có bài luyện), HelloChinese có mục "Từ Hán Việt" (chuỗi `han_viet`, chưa rõ hiện ở màn nào); ba app còn lại không thấy trong bảng tài nguyên; khóa HSK mới của HelloChinese bản tiếng Việt ít phần hơn bản tiếng Anh. Đây là khoảng trống nên kiểm lại trên máy.
7. **Hoạt ảnh:** Lottie có ở cả 5 app; Rive có ở 3 app, dùng nhiều cho nhân vật và phản hồi. Chọn một công cụ chính để giữ dung lượng thấp.
8. **Quyền:** chỉ micro và thông báo là đủ cho phần lõi. SuperChinese và Chinesia xin nhiều quyền không gắn với việc học.
