---
title: "Tứ Thanh: Học tiếng Trung"
date: 2026-12-30
author: AI, theo yêu cầu của anh Nhật
reference_apps: [com.superchinese, com.hellochinese, com.zysd.chinesia, com.chineseskill, com.eup.heychina, com.eup.hanzii, com.inkren.skritter.chinese, org.sinamon.duchinese, com.hskonline]
status: approved               # draft | approved. Chỉ dev ghi approved
approved_by: anh Nhật
approved_at: 2027-01-01
design_direction: "Bốn thanh"   # AI chọn ngày 2027-01-01 theo lời giao của dev
---

# ĐỀ XUẤT APP: TỨ THANH, HỌC TIẾNG TRUNG

Đã duyệt ngày 01/01/2027, sau một lần rà soát độc lập.

- **Khảo sát app khóa học:** xong năm app, gồm SuperChinese, HelloChinese, HeyChina, Chinesia, ChineseSkill. Phần chưa xem được của từng app ghi ở cuối báo cáo của app đó.
- **Khảo sát app mạnh một tính năng:** xong Hanzii (tra từ), Skritter (viết chữ), Du Chinese (đọc phân cấp). [SuperTest](com.hskonline.md) (luyện thi) chỉ tới màn chủ, chưa thấy đề nào chạy trên máy; chỉ ảnh hưởng phần thi thử của bản 2, khi đó lấy cấu trúc đề từ tài liệu HSK 3.0 chính thức.
- **Việc làm tiếp:** ngày 01/01/2027 dev giao AI tự quyết, nên phần thiết kế (mục 7, 10) được làm tiếp từ bản này.
- **Duyệt:** ngày 01/01/2027 dev trả lời trong phiên "Duyệt đề xuất", sau khi AI nêu các điểm chính: miễn phí trọn HSK 1, gói tháng 149.000 đ mở thêm HSK 2, không quảng cáo, chỉ giao diện tiếng Việt. AI ghi trạng thái theo lời này.

## 1. Thông tin dev cung cấp

- App học tiếng Trung đầy đủ: bài học, lộ trình, khóa học. Định hướng thành app học tiếng Trung tốt nhất thị trường.
- Phiên AI tập trung vào app mobile. Dev lo backend, gồm thanh toán, chấm phát âm và ghi âm, hệ thống soạn nội dung có dùng AI.

- Ngày 01/01/2027 dev giao AI tự ra quyết định, không cần hỏi. Các quyết định nằm ở mục 12; dev đổi lúc nào cũng được.

## 2. Tóm tắt thị trường

Xem [web-play.md](web-play.md). HelloChinese và SuperChinese dẫn đầu nhóm khóa học, đều không có quảng cáo. Chinesia có số lượt cài trung bình tháng cao nhất nhóm. [HelloChinese](com.hellochinese.md) đã có khóa HSK 3.0 tiếng Việt tới HSK 2, nên bản 1 của ta không hơn về phạm vi. [Chinesia](com.zysd.chinesia.md) cũng mới tới HSK 2, từ HSK 3 trở lên ghi "Sắp ra mắt". 

Khoảng trống cho bản 1:

- Hán Việt làm sâu: có trong bài học và ôn tập, có cảnh báo khi lệch nghĩa.
- Phát âm nói rõ đọc thành thanh mấy và cách sửa cho người Việt. Chưa thấy ở app nào đã xem; riêng HeyChina chưa chấm được lần nào nên chưa loại trừ.
- Giải thích soạn sẵn cho từng đáp án sai. Chinesia có giải thích soạn sẵn nhưng chỉ nói vì sao đáp án đúng; ChineseSkill giải thích theo câu trả lời nhưng do AI tạo lúc bấm.

Việc của bản 2: HSK 3 theo chuẩn 3.0, soạn cho người Việt. Đây là khoảng trống hẹp, không phải chưa ai làm. HelloChinese và Chinesia dừng ở HSK 2 trong khóa HSK 3.0 tiếng Việt, nhưng [SuperChinese](com.superchinese.md) có Level 3 tới 8 (HSK 3-5), [HeyChina](com.eup.heychina.md) có HSK 1-4 theo HSK 2.0, [ChineseSkill](com.chineseskill.md) ghi lộ trình tới HSK 4.

## 3. Tên và tên gói đề nghị

- **Tên:** Tứ Thanh: Học tiếng Trung. "Tứ thanh" là bốn thanh điệu, đọc bằng âm Hán Việt, nên nói được cả hai điểm khác biệt của app.
- **Tên gói:** `com.vglstudio.tuthanh`. Đổi được tới khi phát hành lên Play.
- **Kiểm trùng:** tìm "Tứ Thanh" trên Play Việt Nam ngày 01/01/2027, không thấy app nào trùng tên trong kết quả đọc được. Chưa tra nhãn hiệu; phải tra trước khi phát hành.
- Khi ra quốc tế cần một tên khác, vì người không biết tiếng Việt không hiểu tên này.

## 4. Bài học từ app mẫu và cải tiến

Cột Bản là bản phát hành đầu tiên có cải tiến đó.

| Bài học | Bằng chứng | Cải tiến | Cách đo | Bản |
| --- | --- | --- | --- | --- |
| Người đã biết một phần bị buộc học lại | [HelloChinese](com.hellochinese.md): không có kiểm tra đầu vào, nhảy phần thì phải trả phí (05, 06). [Chinesia](com.zysd.chinesia.md): không hỏi trình độ nhưng vẫn kết luận trình độ; chuyển sang HSK 2 thì mọi bài đều khóa (09, 40). [SuperChinese](com.superchinese.md): có kiểm tra trình độ lúc mở đầu, chưa biết có mở cấp cao không; ba nơi đã xem không có kiểm tra vượt cấp (90). Đã làm tốt hơn: [HeyChina](com.eup.heychina.md) có kiểm tra đầu vào và thi vượt 40 câu, hai đích xa cần Premium (05, 06, 52) | Kiểm tra đầu vào; mỗi chặng có bài thi vượt. Tham khảo [ChineseSkill](com.chineseskill.md): 11 điểm vượt cấp, dưới 4 lỗi là qua; mới mở bài ở điểm đầu, mở được khi chưa trả phí, chưa làm hết (92, 94, 95) | Người làm bài đầu vào bắt đầu đúng chặng được xếp; vượt chặng trong một bài thi | 1 |
| Điểm phát âm không nói đọc thành thanh mấy và sửa thế nào | [SuperChinese](com.superchinese.md): một điểm cho cả câu và màu từng chữ. [ChineseSkill](com.chineseskill.md): có điểm riêng cho thanh, âm đầu, vần, không nói đọc thành thanh nào. [Chinesia](com.zysd.chinesia.md): tách âm đầu và vần, không tách thanh. [HeyChina](com.eup.heychina.md): đã có biểu đồ thanh 5 bậc với đường mẫu và chỗ cho đường người học (22), nhưng khảo sát chưa chấm được lần nào; [APK](apk-analysis.md) có trường cho từng chữ, âm tiết và hai đường cao độ | Nói rõ "thanh 3, nghe như thanh 4" và cách sửa bằng tiếng Việt; nghe lại giọng mình cạnh giọng mẫu. Riêng việc vẽ đường cao độ không phải khác biệt, vì HeyChina đã có. Lời nói về thanh nằm sau cờ (mục 9) | Mỗi lần chấm có kết quả theo âm tiết; thời gian từ lúc dừng ghi tới lúc có kết quả | 1 |
| Thu phí quá sớm | [SuperChinese](com.superchinese.md): màn trả phí trước bài đầu, khóa từ bài kiểm tra của L1-2; HelloChinese (web), SuperTest (Play) | Phần miễn phí rõ ràng, báo trước bài nào cần trả phí | Tỷ lệ học xong bài 5; tỷ lệ quay lại ngày 7 | 1 |
| Trả tiền rồi vẫn bị khóa bài | HeyChina, đánh giá Play | Trạng thái gói luôn lấy lại được, có nút khôi phục mua hàng | Cài lại app, đăng nhập: bài trả phí mở mà không cần liên hệ hỗ trợ | 1 |
| Khó hủy gói | ChineseSkill, đánh giá Play | Mục quản lý gói có link thẳng tới trang hủy của Play | Từ tab Tôi tới trang hủy tối đa 3 lần chạm | 1 |
| Học chữ mà không hiểu thành phần chữ | Chinesia, đánh giá Play: "mấy bài đầu ko dậy dấu hiệu của một số từ" ([web-play.md](web-play.md)); hiểu "dấu hiệu" là thành phần chữ là suy ra | Thẻ chữ có bộ thủ, thành phần, âm Hán Việt | Mọi chữ mới của HSK 1 có đủ ba phần | 1 |
| Bỏ hết câu nói vẫn đạt 100%, hoặc bài không có câu nói | [SuperChinese](com.superchinese.md); [Chinesia](com.zysd.chinesia.md): năm bài HSK 1 đã làm không bắt nói câu nào | Mỗi bài có ít nhất một câu nói; điểm nói tách riêng; câu bỏ qua vào phần ôn | Kết quả bài ghi số câu nói đã bỏ | 1 |
| Điều kiện mở khóa không được nói rõ | [SuperChinese](com.superchinese.md): 57% vẫn khóa, 62% thì mở (58, 60) | Hiện ngưỡng ở màn kết quả và ở bài bị khóa | Bài bị khóa nào cũng có câu nói cần làm gì | 1 |
| Viết sai nét không có gợi ý | [SuperChinese](com.superchinese.md): bốn lần sai liền (78, 79) | Sai hai lần thì hiện nét mẫu; có 4 mức gợi ý như [ChineseSkill](com.chineseskill.md) (60 tới 63) | Test: lần sai thứ hai thì nét gợi ý hiện | 1 |
| Không nói vì sao đáp án đã chọn là sai, hoặc phải chờ AI | [HelloChinese](com.hellochinese.md), [HeyChina](com.eup.heychina.md) | Giải thích soạn sẵn theo từng đáp án sai, hiện ngay ([ChineseSkill](com.chineseskill.md) có nút "TẠI SAO?" do AI tạo, có lần sau 5 giây vẫn đang tải; [Chinesia](com.zysd.chinesia.md) có giải thích soạn sẵn nhưng chỉ nói vì sao đáp án đúng, và dịch mất chữ Hán) | Mọi câu chọn đáp án của HSK 1 có giải thích cho từng đáp án sai | 1 |
| Mất tiến độ khi thoát giữa bài | [HelloChinese](com.hellochinese.md) | Lưu sau từng câu | Đóng app giữa bài, mở lại: đúng câu đang làm | 1 |
| Bài đầu toàn âm tiết rời | [HeyChina](com.eup.heychina.md): 16 câu | Bài đầu dạy một câu chào dùng được | Xong bài đầu, người học nói được một câu chào | 1 |
| Hỏi nhiều, đòi trả phí trước khi học | [SuperChinese](com.superchinese.md), [HeyChina](com.eup.heychina.md); [HelloChinese](com.hellochinese.md) vào học sau một chạm | Tối đa hai bước trước bài đầu, không có màn trả phí | Đếm bước từ lúc mở app tới câu đầu tiên | 1 |
| Lượt miễn phí tính không rõ | [Chinesia](com.zysd.chinesia.md): thoát giữa chừng mất lượt, nút vẫn ghi còn 1 | Lượt chấm phát âm chỉ trừ khi có kết quả chấm; số lượt còn lại luôn hiện đúng | Thoát giữa chừng, im lặng, ồn hay lỗi máy chủ: số lượt không đổi | 1 |
| Nét bị từ chối mà không nói lý do | [Skritter](com.inkren.skritter.chinese.md): sai thứ tự, ngược hướng đều chỉ không nhận nét, không thấy lời báo còn lại trên màn (04, 05) | Báo rõ "sai hướng" hay "chưa tới nét này" | Test: mỗi loại lỗi nét có một lời báo riêng | 1 |
| Âm Hán Việt không kèm chú thích khi lệch nghĩa | [Hanzii](com.eup.hanzii.md): 东西 ghi ĐÔNG TÂY, 困难 ghi KHỐN NAN, không thấy cảnh báo nào ở bốn từ đã thử (trang 东西 còn một khoảng chưa đọc, phần VIP chưa xem) | Dòng "Hán Việt là X, nhưng nghĩa là Y" ngay dưới âm Hán Việt | Mọi từ HSK 1-2 lệch nghĩa có dòng này, do người duyệt | 1 |
| Tra từ phải giữ rồi kéo | [Du Chinese](org.sinamon.duchinese.md): chạm một cái không tra được (26, 27) | Chạm vào từ là ra bảng nghĩa nhỏ có nút Lưu; bản 1 trong bài học, bản 2 trong truyện | Từ câu đang xem tới lưu từ: hai chạm | 1 |
| Thẻ truyện không nói khó tới đâu | [Du Chinese](org.sinamon.duchinese.md): cấp riêng, không ghi HSK mấy, không có số từ mới và độ dài (06, 07) | Thẻ truyện ghi cấp HSK 3.0, số từ mới với người đó, thời gian đọc | Mọi thẻ truyện có đủ ba mục | 2 |
| Gõ pinyin bị bộ gõ Telex làm hỏng | [ChineseSkill](com.chineseskill.md): "zaijian" thành "zạiian" (77); [Hanzii](com.eup.hanzii.md): hỏng 3 trên 5 từ thử, nhưng tìm gần đúng vẫn gợi ý được từ cần tìm (04) | Ô gõ pinyin có bàn phím riêng trong app, nhận pinyin không dấu | Bật Telex, gõ zaijian: app nhận đúng | 1 |
| Nhãn HSK không thống nhất | [ChineseSkill](com.chineseskill.md): chỗ ghi HSK 4, chỗ ghi HSK 3.0 cấp 1-4 (87, 97) | Mọi nơi dùng một chuẩn HSK 3.0 | Danh sách từ của từng cấp khớp nguồn chính thức | 1 |
| Chữ nhỏ, bản dịch sai | SuperTest, đánh giá Play; [Chinesia](com.zysd.chinesia.md) (dịch máy) | Cỡ chữ Hán chỉnh được; nút báo lỗi ở từng câu | Màn bài học không vỡ ở cỡ chữ lớn nhất | 1 |

## 5. Tính năng

| Tính năng | Nhóm | Bản | Có ở app mẫu nào | Feature dự kiến |
| --- | --- | --- | --- | --- |
| Chọn mục tiêu, kiểm tra đầu vào | bắt buộc | 1 | Cả hai: SuperChinese, HeyChina. Chỉ hỏi mục tiêu: Chinesia | `:feature:onboarding` |
| Lộ trình: khóa, chặng, bài | bắt buộc | 1 | Cả năm app khóa học | `:feature:path` |
| Thi vượt chặng | bắt buộc | 1 | HeyChina, ChineseSkill. HelloChinese: nhảy phần phải trả phí | `:feature:path`, dùng trình chạy của lesson |
| Trình chạy bài học | bắt buộc | 1 | Cả năm app khóa học | `:feature:lesson` |
| Bảng nghĩa nhỏ trong bài, có nút Lưu | bắt buộc | 1 | SuperChinese (22). Thẻ từ hay bảng nghĩa tương tự: ChineseSkill (35), HeyChina (42) | `:feature:lesson` |
| Pinyin và thanh điệu | bắt buộc | 1 | Cả năm app khóa học | `:feature:pinyin` |
| Ôn ngắt quãng và sổ lỗi sai | bắt buộc | 1 | SuperChinese, HeyChina, Chinesia, ChineseSkill; Skritter và Hanzii chỉ có phần ôn. HelloChinese có danh sách kiến thức khó, không ghi lịch ôn | `:feature:review` |
| Từ đã lưu | bắt buộc | 1 | SuperChinese, HeyChina, Hanzii, Du Chinese | `:feature:review` |
| Viết chữ theo nét | bắt buộc | 1 | SuperChinese, HelloChinese, HeyChina, ChineseSkill, Skritter. Chinesia: không thấy trong các bài đã làm | `:feature:writing` |
| Tài khoản, tiến độ, mục tiêu ngày, chuỗi ngày học | bắt buộc | 1 | Chuỗi ngày: cả năm app khóa học. Mục tiêu phút mỗi ngày: SuperChinese, HeyChina | `:feature:profile` |
| Cài đặt: pinyin, cỡ chữ Hán, nhắc học, chế độ tối | bắt buộc | 1 | SuperChinese, HelloChinese có phần lớn các mục này | `:feature:profile` |
| Màn hình gói trả phí | bắt buộc | 1 | Cả năm app khóa học | `:feature:paywall` |
| Lỗi phát âm người Việt hay mắc | khác biệt | 1 | [Chinesia](com.zysd.chinesia.md) có lời khuyên so với tiếng Việt nhưng nội dung đáng ngờ, ví dụ tả thanh 1 giống từ "má" (18). [HelloChinese](com.hellochinese.md): không thấy so với thanh tiếng Việt trong bài thanh điệu, chấm nói không chỉ ra lỗi thanh | trong lesson, pinyin |
| Âm Hán Việt trong mọi thẻ từ và chữ | khác biệt nếu làm sâu | 1 | [HeyChina](com.eup.heychina.md): có ở trang Cầu Hán Việt, bộ thủ, tra từ; không có trong bài học và ôn tập; âm có vẻ ghép máy, có chỗ sai. [HelloChinese](com.hellochinese.md): một dòng chữ trong phản hồi, chỉ ở khóa 2.0. Hanzii: có ở trang từ | trong lesson, writing, review |
| Biểu đồ năm kỹ năng, câu sai chia theo kỹ năng | nên có | 2 | [Chinesia](com.zysd.chinesia.md) (38, 42) | `:feature:review` |
| Từ điển: ô tìm và trang từ | khác biệt | 2 | Hanzii, HeyChina, Du Chinese | `:feature:dictionary` |
| Truyện phân cấp dùng từ đã học | khác biệt | 2 | Truyện hay bài đọc có ở HelloChinese, HeyChina, ChineseSkill, Du Chinese; chưa thấy app nào chọn theo từ người học đã biết | `:feature:reader` |
| Hội thoại nói với AI, có vai, nhiệm vụ và thời gian | bắt buộc | 2 | SuperChinese, HeyChina, Chinesia, ChineseSkill | `:feature:conversation` |
| Thi thử HSK 3.0 | bắt buộc | 2 | HeyChina có đề thi thử (chưa rõ theo chuẩn nào); SuperTest, Migii HSK theo mô tả trên Play | `:feature:exam` |
| Bảng xếp hạng, bạn bè | sau | 3 | SuperChinese, HeyChina | |

Phạm vi nội dung: bản 1 HSK 1-2, bản 2 HSK 3-4, bản 3 từ HSK 5 và tiếng Trung công việc.

**Cách soạn nội dung bản 1.** Mốc đầu là một chặng HSK 1 (5 bài), có người biết tiếng Trung và Hán Việt duyệt, cho dùng thử rồi mới soạn tiếp. **Hiện chưa có người duyệt: đây là rủi ro lớn nhất của dự án.** AI chỉ soạn nháp, không tự duyệt.

### Miễn phí và trả phí ở bản 1

| Phần | Miễn phí | Trả phí, 149.000 đ/tháng |
| --- | --- | --- |
| Bài học HSK 1 | Trọn bộ | Trọn bộ |
| Bài học HSK 2 | Không | Trọn bộ |
| Ôn tập, sổ lỗi sai, từ đã lưu | Có | Có |
| Pinyin và thanh điệu | Có | Có |
| Viết chữ | Chữ của HSK 1 | Chữ của HSK 1 và HSK 2 |
| Chấm phát âm mỗi ngày | 5 lượt | 20 lượt |

- Bản 1 chỉ bán gói tháng. Gói năm 799.000 đ mở khi có HSK 3, vì bản 1 mới có HSK 1-2.
- Số lượt chấm là tham số từ xa, backend giữ số đếm. Im lặng, quá ồn hay lỗi máy chủ thì không trừ lượt.
- Hết lượt thì bài vẫn học tiếp: người học nghe lại giọng mình cạnh giọng mẫu rồi tự so. Câu đó ghi là `self_checked`, không tính là bỏ qua.

### Dạng bài tập của bản 1

Trình chạy bài học là lõi của app. Mỗi dạng là một bộ vẽ độc lập, bài học là danh sách bài tập do máy chủ trả về, nên nội dung mới không cần phát hành app.

Mã trong ngoặc là `type` ở [lesson-contract.md](lesson-contract.md), mục 3.

1. Thẻ giới thiệu từ, câu, ngữ pháp (`intro`)
2. Nghe hoặc nhìn, chọn nghĩa (`choose_meaning`)
3. Chọn hình (`choose_image`)
4. Nhìn chữ, chọn pinyin (`choose_pinyin`)
5. Phân biệt hai thanh điệu, hai âm gần giống (`tone_contrast`)
6. Ghép cặp (`match_pairs`)
7. Đúng hay sai, kể cả đọc hội thoại ngắn rồi xét một câu, gần dạng đề HSK, có ở Chinesia (`true_false`)
8. Xếp từ thành câu, từ nghĩa tiếng Việt hoặc từ câu nghe được, có mảnh gây nhiễu (`build_sentence`)
9. Điền chỗ trống, đặt từ vào đúng vị trí (`fill_blank`)
10. Đọc theo, chấm phát âm (`read_aloud`)
11. Nói câu có từ bị ẩn (`speak_hidden`)
12. Viết chữ theo nét (`write_character`)
13. Đóng vai hội thoại (`dialogue`)
14. Bỏ từ thừa trong câu, có ở ChineseSkill (`remove_extra`)
15. Gõ pinyin bằng bàn phím pinyin trong app, nhận pinyin không dấu (`type_pinyin`)
16. Thẻ lật có hai nút Quên và Nhớ, chỉ dùng trong ôn tập (`flashcard`)

Dạng 5 gồm cả chọn bản đọc đúng biến điệu (thanh 3, 不, 一).

SuperChinese dùng 20 dạng ngay trong unit đầu ([SuperChinese](com.superchinese.md), mục 5.2); danh sách trên gộp các biến thể của chúng, tách gõ pinyin thành dạng riêng (15), thêm các dạng 5, 12, 14 và 16.

Quy tắc chung:

- **Làm lại khi sai:** chỉ áp cho phần báo đúng sai từng câu (`immediate`). Sai lần đầu thì làm lại với thứ tự đáp án khác, sai lần hai thì hiện đáp án. Câu chỉ có hai lựa chọn thì sai là hiện đáp án ngay. Cuối bài có vòng ôn câu sai.
- **Phần nộp cả bộ (`on_submit`):** không báo đúng sai giữa chừng, không làm lại; xem lại từng câu sau khi nộp.
- **Thoát giữa chừng:** quay lại đúng câu đang làm.
- **Tra từ trong bài:** chạm một từ ở đề bài thì mở bảng nghĩa nhỏ lấy từ `words[]`, có nút Lưu. Từ nằm trong ô đáp án chỉ tra được sau khi đã trả lời.

**Viết chữ:** nhận nét ngay trên máy bằng so hình học với mẫu, không cần máy chủ. Các ngưỡng tự đo với người dùng, không lấy của Skritter. Nguồn dữ liệu nét: đã chọn Hanzi Writer Data, điều kiện giấy phép ở mục 12.

**Ôn tập:** mỗi từ có lịch nhớ riêng cho nghĩa, cách đọc, viết. Thẻ lật thì người học tự chấm bằng hai nút Quên và Nhớ; các dạng khác app tự chấm, người học sửa được. Tự xin gợi ý thì tính là chưa nhớ. Phiên đầu ngắn (đề xuất 10 tới 20 thẻ).

**Từ điển (bản 2), theo [Hanzii](com.eup.hanzii.md):** một ô nhận chữ Hán, pinyin, tiếng Việt và âm Hán Việt; Hán Việt cạnh pinyin; bộ thủ có tên Hán Việt; nghĩa nằm trên cùng, không bị chip đẩy xuống; từ nhiều cách đọc thì mở đúng cách đọc đã chọn (Hanzii mở nhầm dōngxī khi chọn dōngxi); có khối so sánh từ gần nghĩa; lưu từ bằng một chạm, không phải tạo sổ tay trước.

**Truyện phân cấp (bản 2), theo [Du Chinese](org.sinamon.duchinese.md):** khung dịch cố định theo câu đang chọn; tô từ theo tiếng đọc; nút pinyin một chạm, có chế độ chỉ hiện pinyin ở chữ chưa học; từ đã lưu vào ôn tập kèm câu gốc; chương đầu miễn phí.

Mỗi phần của bài có một trong hai cách phản hồi: báo đúng sai từng câu (phần học), hoặc nộp cả bộ như đề thi (phần luyện kiểu HSK). Giải thích hiện cả khi trả lời đúng. Lời mời bật nhắc học chỉ hiện sau bài đầu.

Bản app cũ gặp dạng bài chưa biết thì bỏ qua bài tập đó, không dừng app.

## 6. Luồng sử dụng

- **Lần đầu:** Mở app > chọn mục tiêu ngày > "mới bắt đầu" hoặc kiểm tra đầu vào > bài đầu tiên > kết quả > mời đăng nhập Google. Học được bài đầu trước khi phải đăng nhập.
- **Hằng ngày:** Trang học > bài tiếp theo hoặc phần ôn đến hạn > kết quả > cập nhật chuỗi ngày.
- **Vượt chặng:** Chạm chặng bị khóa > giới thiệu bài thi > làm bài > qua thì mở chặng, chưa qua thì về lộ trình.
- **Trả phí:** Chạm bài có khóa > màn hình gói > mua > quay lại đúng bài đó.

Số bước tới chức năng chính là học một bài, tính từ lúc mở app:

| Trường hợp | Các bước | Số màn trước bài |
| --- | --- | --- |
| Lần đầu, mới bắt đầu | Chọn mục tiêu, Tiếp tục, "Mới bắt đầu": ba chạm | 2 |
| Lần đầu, đã biết một phần | Chọn mục tiêu, Tiếp tục, "Kiểm tra đầu vào", làm bài, xem kết quả, vào học | 4 |
| Hằng ngày | Chạm bài tiếp theo ở trang học: một chạm | 1 |

Để so sánh, lần mở đầu: [HelloChinese](com.hellochinese.md) một chạm là vào lộ trình; [SuperChinese](com.superchinese.md) qua 13 bước, [HeyChina](com.eup.heychina.md) qua 11 bước mới tới màn chính, tính cả bước tùy chọn và màn trả phí.

## 7. Danh sách màn hình

Bốn tab: Học, Ôn tập, Luyện (pinyin, viết), Tôi.

**Cách đặt tên.** Bảng ghi tên dạng `<Ten>Screen_<trạng thái>`. Mọi frame có bản sáng, thêm hậu tố `_light`. Dòng ghi "Có" ở cột Bản tối có thêm một frame hậu tố `_dark`. Ví dụ: `PathScreen_default_light`, `PathScreen_default_dark`. Khung 411 x 891. Bản 1 không dựng frame `_unfolded` cho màn gập.

**Tổng: 148 frame**, gồm 140 bản sáng và 8 bản tối.

| Nhóm | Bản sáng | Bản tối | Thứ tự dựng |
| --- | --- | --- | --- |
| 7.1 Lộ trình | 11 | 1 | 1 |
| 7.2 Bài học, khung chung | 13 | 2 | 1 |
| 7.3 Bài học, từng dạng bài | 25 | 0 | 1 |
| 7.4 Bài học, ghi âm | 17 | 1 | 1 |
| 7.5 Kết quả bài | 8 | 1 | 1 |
| 7.6 Mở đầu | 7 | 0 | 2 |
| 7.7 Ôn tập | 14 | 1 | 2 |
| 7.8 Luyện | 18 | 0 | 2 |
| 7.9 Tôi | 15 | 1 | 3 |
| 7.10 Gói trả phí | 12 | 1 | 3 |

**Quy tắc bổ sung khi dựng màn bài học (01/01/2027):**

- Báo lỗi câu mở từ nút cờ trên bảng phản hồi và trong phần xem lại bài kiểu đề. Loại lỗi: đáp án, nghĩa hoặc giải thích, pinyin, âm thanh, khác.
- Vòng ôn câu sai không đổi điểm bài. Có nút “Để ôn sau”: các câu đó vào ôn tập.
- Phần kiểu đề tách khỏi phần học, đánh số riêng, không giới hạn giờ ở bản 1. Câu bỏ trống tính là sai. HSK 1 có hiện pinyin.
- Điểm bài là tỷ lệ đúng ở lần trả lời đầu, gộp phần học và phần kiểu đề, không tính câu nói.
- Ngưỡng đạt của bài là 80%. Bài chưa đạt không tính vào số bài đã xong của chặng.
- Thi vượt chặng: 20 câu, sai tối đa 4, sai câu thứ 5 thì dừng, thi lại không giới hạn. Số câu và số lỗi là dữ liệu của chặng, không viết cứng.
- Mục tiêu ngày mặc định 10 phút. Xong một bài hoặc một lượt ôn là giữ được chuỗi ngày.
- Câu hỏi về cách đọc (`choose_pinyin`, `tone_contrast`, `type_pinyin`) không có nút hiện pinyin; câu hiện chữ để hỏi cách đọc (`choose_pinyin`, `type_pinyin`) cũng không có loa trước khi trả lời, vì lộ đáp án. Câu hỏi về nghĩa vẫn có loa.
- `match_pairs` và viết chữ chấm ngay khi làm, nút đáy là “Tiếp tục” và mờ tới khi xong. Câu đúng sai cũng chọn rồi mới chạm Kiểm tra, như các dạng khác.
- Viết chữ có nút “Gợi ý” ở mức 0 tới 2; đã xin gợi ý thì tính là chưa nhớ.
- Mua gói cần đăng nhập Google: khách chạm mua thì đăng nhập rồi mua tiếp, để quyền gắn với tài khoản và dùng được ở máy khác. Khách vẫn xem được màn gói.
- Đăng nhập vào tài khoản đã có tiến độ: gộp hai bên, mỗi bài giữ kết quả cao hơn, mỗi từ giữ lịch ôn mới nhất, không hỏi người học.
- Gói đã hủy vẫn dùng tới hết kỳ, tab Tôi ghi rõ ngày hết.
- Gói của Google Play đã gắn với tài khoản Tứ Thanh khác thì không chuyển: app báo đăng nhập đúng tài khoản đã mua, kèm lối liên hệ hỗ trợ.
- Backend xác minh rồi mới xác nhận giao dịch với Google Play. Giao dịch không được xác nhận trong 3 ngày thì Google Play tự hoàn tiền; cần đối chiếu lại tài liệu Play Billing khi viết spec.
- Khách xóa được dữ liệu trên máy trong Cài đặt. Cần thêm trang web để xin xóa tài khoản, theo yêu cầu của Google Play.
- Mở đầu hỏi mục tiêu mỗi ngày (5, 10, 15 hoặc 20 phút, chọn sẵn 10), không hỏi lý do học, vì lý do không làm app thay đổi gì. Đổi được trong Cài đặt.
- Kiểm tra đầu vào: tối đa 12 câu, chỉ nghe, đọc và nghĩa. Xếp vào chặng đầu tiên có dưới 80% câu đúng. Thoát giữa chừng thì về màn chọn điểm bắt đầu, không lưu. Người học luôn được chọn bắt đầu thấp hơn.
- Ôn tập: mỗi từ có ba lịch (nghĩa, cách đọc, cách viết) nhưng mỗi ngày chỉ hỏi một kỹ năng của một từ, nên số từ bằng số thẻ. Từ quên được hỏi lại một lần ở cuối lượt và ra lại ngày mai.
- Sổ lỗi sai chia theo kỹ năng, mỗi dòng ghi số bài. Câu rời sổ khi làm đúng ở hai ngày khác nhau.
- Lưu một từ là đưa từ đó vào lịch ôn. Bỏ lưu không xóa lịch ôn của từ đã học trong bài.
- Luyện nghe thanh: 10 câu mỗi lượt, bốn lựa chọn thanh 1 tới 4; thanh nhẹ chỉ có trong bảng pinyin. Âm tiết thiếu thanh nào thì không hiện phím thanh đó.
- Màn viết trong bài học và trong tab Luyện dùng chung một thành phần.
- Chọn chữ để viết chỉ liệt kê chữ của bài đã mở, nên không có chữ khóa vì gói.
- Mọi câu nói có nút “Bỏ qua” ngay từ đầu. Bỏ qua lần thứ hai trong một bài thì app hỏi có tắt câu nói tới hết bài không. Câu nói đã bỏ vào nhóm Nói của sổ lỗi sai.
- Cờ thanh tắt (mặc định): mọi màn kết quả nói chỉ có cột âm đầu và vần. Cột thanh, tên thanh nghe được và đường cao độ chỉ có khi cờ bật. Mọi màn kết quả đều ghi đạt hay chưa và điểm cả câu.
- Thẻ ôn cách viết: nút Quên bật ngay từ đầu. Viết đủ nét thì app đề xuất kết quả (có xin gợi ý là Quên), người học sửa được.
- Tiến độ của khách lưu ở máy chủ, gắn với mã của máy này. “Xóa dữ liệu” xóa cả trên máy lẫn máy chủ, có hỏi lại.
- Màn đầu tiên có lối “Đã có tài khoản? Đăng nhập” cho người đổi máy.
- Đăng xuất khi còn kết quả chưa gửi: app gửi trước, không gửi được thì báo và hỏi lại.
- Gói mở bài đầu của HSK 2 ngay, không cần xong HSK 1. Trong HSK 2 vẫn học lần lượt.
- Xóa tài khoản: phần còn lại của gói không dùng được nữa; backend gỡ liên kết để giao dịch đó gắn được với tài khoản mới.
- “Học lại từ đầu” xóa chỗ đang dở của bài đó, giữ kết quả các lần trước và lịch ôn.

Dựng nhóm Lộ trình, Bài học, Kết quả trước, vì đó là lõi của app và quyết định các thành phần dùng chung.

### 7.1. Lộ trình (`:feature:path`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `PathScreen_loading` | Không | Khung chờ của lộ trình |
| `PathScreen_default` | Có | Chặng đang học, bài tiếp theo, chuỗi ngày, mục tiêu ngày |
| `PathScreen_review-due` | Không | Thêm thẻ báo số từ đến hạn ôn |
| `PathScreen_locked-previous` | Không | Chạm bài khóa: cần học xong bài trước, có lối thi vượt |
| `PathScreen_locked-score` | Không | Chạm bài khóa: điểm bài trước chưa tới ngưỡng, ghi rõ ngưỡng, nút học lại |
| `PathScreen_locked-premium` | Không | Chạm bài HSK 2: cần gói trả phí, nút xem gói |
| `PathScreen_error` | Không | Không tải được, nút thử lại |
| `CheckpointScreen_intro` | Không | Giới thiệu bài thi vượt: số câu, số lỗi cho phép |
| `CheckpointScreen_question` | Không | Một câu thi, tiến độ, số lỗi còn được phép |
| `CheckpointScreen_passed` | Không | Đã vượt, chặng mới mở |
| `CheckpointScreen_failed` | Không | Chưa vượt, phần nên học lại, nút về lộ trình |

### 7.2. Bài học, khung chung (`:feature:lesson`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `LessonScreen_loading` | Không | Đang tải bài và audio |
| `LessonScreen_error` | Không | Không tải được bài, nút thử lại |
| `LessonScreen_wrong-first` | Không | Sai lần đầu: vì sao sai, nút làm lại, chưa hiện đáp án |
| `LessonScreen_wrong-final` | Có | Sai lần hai, hoặc câu hai lựa chọn: đáp án và giải thích |
| `LessonScreen_correct` | Có | Đúng: pinyin, nghĩa, Hán Việt, giải thích |
| `LessonScreen_exit-dialog` | Không | Hỏi thoát, báo đã lưu tới câu nào |
| `LessonScreen_resume-dialog` | Không | Học tiếp câu đang dở hay làm lại từ đầu |
| `LessonScreen_review-mistakes` | Không | Mở vòng ôn câu sai cuối bài, số câu cần làm lại |
| `LessonScreen_word-sheet` | Không | Bảng nghĩa nhỏ: chữ, pinyin, Hán Việt kèm dòng lệch nghĩa, nghĩa, loa, nút Lưu |
| `LessonScreen_report-dialog` | Không | Báo lỗi câu: chọn loại lỗi, gửi |
| `LessonScreen_exam-question` | Không | Câu ở phần nộp cả bộ: câu trước, câu sau, không báo đúng sai |
| `LessonScreen_exam-submit-dialog` | Không | Hỏi lại trước khi nộp, số câu chưa làm |
| `LessonScreen_exam-review` | Không | Sau khi nộp: từng câu đúng sai, giải thích |

### 7.3. Bài học, từng dạng bài, lúc chưa trả lời (`:feature:lesson`)

Mỗi `type` có ít nhất một frame, trừ `flashcard` nằm ở nhóm Ôn tập.

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `LessonScreen_intro-word` | Không | Thẻ từ: chữ, pinyin, Hán Việt, nghĩa, loa, hình |
| `LessonScreen_intro-sentence` | Không | Thẻ câu: câu, pinyin, nghĩa, nghe thường và nghe chậm |
| `LessonScreen_intro-grammar` | Không | Thẻ ngữ pháp: công thức, ví dụ tô màu theo thành phần |
| `LessonScreen_choose-meaning` | Không | Chữ và loa, các lựa chọn nghĩa |
| `LessonScreen_choose-image` | Không | Đề và bốn hình |
| `LessonScreen_choose-pinyin` | Không | Chữ Hán, các lựa chọn pinyin |
| `LessonScreen_tone-contrast` | Không | Loa, hai lựa chọn khác thanh |
| `LessonScreen_match-pairs` | Không | Hai cột chữ và nghĩa |
| `LessonScreen_true-false` | Không | Hội thoại ngắn, một câu cần xét, hai nút đúng sai |
| `LessonScreen_build-sentence` | Không | Nghĩa tiếng Việt, hàng trả lời, các mảnh có mảnh nhiễu |
| `LessonScreen_fill-blank` | Không | Câu có chỗ trống, các từ để điền |
| `LessonScreen_read-aloud` | Không | Từ hoặc câu cần đọc (ảnh vẽ một từ), nghe mẫu, nút ghi âm, số lượt còn lại |
| `LessonScreen_speak-hidden` | Không | Câu có từ bị ẩn, nút ghi âm |
| `LessonScreen_write-character-hint-3` | Không | Mức 3: tô theo mẫu, có chữ mờ và mũi tên |
| `LessonScreen_write-character-hint-2` | Không | Mức 2: chỉ mũi tên |
| `LessonScreen_write-character-hint-1` | Không | Mức 1: chỉ chữ mờ |
| `LessonScreen_write-character-hint-0` | Không | Mức 0: ô trống, tự viết |
| `LessonScreen_write-character-wrong-direction` | Không | Lời báo nét viết sai hướng |
| `LessonScreen_write-character-wrong-order` | Không | Lời báo chưa tới nét này |
| `LessonScreen_remove-extra` | Không | Câu có một từ thừa, chạm để gạch |
| `LessonScreen_dialogue-partner-turn` | Không | Lượt của nhân vật kia: đang phát tiếng, câu chạy theo |
| `LessonScreen_dialogue-user-turn` | Không | Lượt của người học: câu cần nói, nút ghi âm |
| `LessonScreen_dialogue-scored` | Không | Vừa chấm lượt của người học: điểm từng chữ, nói lại hoặc đi tiếp |
| `LessonScreen_dialogue-last-turn` | Không | Lượt cuối: cả đoạn hội thoại đã nói, nút đi tiếp |
| `LessonScreen_type-pinyin` | Không | Chữ Hán hoặc loa, ô gõ, bàn phím pinyin của app |

### 7.4. Bài học, ghi âm (`:feature:lesson`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `LessonScreen_mic-rationale` | Không | Trước lần ghi đầu: file ghi âm được gửi đi để chấm điểm, chấm xong thì xóa; nút đồng ý và để sau |
| `LessonScreen_mic-denied` | Không | Vừa từ chối quyền: xin lại hoặc bỏ qua câu nói |
| `LessonScreen_mic-blocked` | Không | Android không hỏi lại nữa: nút mở cài đặt máy, hoặc bỏ qua |
| `LessonScreen_recording` | Không | Đang ghi, sóng âm, nút dừng |
| `LessonScreen_scoring` | Không | Đang chấm |
| `LessonScreen_speech-passed` | Không | Đạt: điểm từng âm tiết, nghe lại giọng mình và giọng mẫu |
| `LessonScreen_speech-failed` | Có | Chưa đạt: âm tiết sai tô rõ, sai âm đầu, vần hay thanh; đọc lại hoặc đi tiếp |
| `LessonScreen_speech-tone-named` | Không | Cờ thanh bật: "thanh 3, nghe như thanh 4", hai đường cao độ, cách sửa |
| `LessonScreen_speech-tone-unknown` | Không | Cờ thanh tắt, hoặc không xác định được thanh: chỉ điểm và nghe so sánh |
| `LessonScreen_speech-sentence` | Không | Kết quả của câu dài: điểm từng chữ trong câu, chạm một chữ để xem âm đầu và vần |
| `LessonScreen_no-speech` | Không | Không nghe thấy gì, không trừ lượt, ghi lại |
| `LessonScreen_too-noisy` | Không | Quá ồn, không trừ lượt, ghi lại |
| `LessonScreen_wrong-text` | Không | Có vẻ đọc câu khác, hiện lại câu cần đọc |
| `LessonScreen_scoring-error` | Không | Lỗi máy chủ, không trừ lượt, thử lại hoặc bỏ qua |
| `LessonScreen_quota-exceeded` | Không | Hết lượt hôm nay, giờ có lượt lại; nghe giọng mình cạnh mẫu rồi tự so |
| `LessonScreen_quota-before-recording` | Không | Hết lượt từ trước khi ghi: ghi để tự so, hoặc bỏ qua |
| `LessonScreen_speaking-off-dialog` | Không | Bỏ qua câu nói lần thứ hai: tắt câu nói tới hết bài hay không |

### 7.5. Kết quả bài (`:feature:lesson`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `LessonResultScreen_passed` | Có | Đạt: điểm, điểm nói tách riêng, từ đã học, bài tiếp theo |
| `LessonResultScreen_failed` | Không | Chưa đạt: ngưỡng cần đạt, câu sai, học lại |
| `LessonResultScreen_speaking-skipped` | Không | Đạt nhưng đã bỏ câu nói: số câu bỏ, sẽ có trong ôn tập |
| `LessonResultScreen_submit-error` | Không | Chưa gửi được kết quả, đã giữ trên máy, nút gửi lại |
| `LessonResultScreen_streak` | Không | Chuỗi ngày vừa tăng |
| `LessonResultScreen_signup-prompt` | Không | Mời đăng nhập Google để giữ tiến độ, có nút để sau |
| `LessonResultScreen_reminder-prompt` | Không | Mời bật nhắc học sau bài đầu, chọn giờ, có nút để sau |
| `LessonResultScreen_reminder-denied` | Không | Chưa được phép gửi thông báo: mở cài đặt hoặc để sau |

### 7.6. Mở đầu (`:feature:onboarding`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `GoalScreen_default` | Không | Mục tiêu mỗi ngày, chọn sẵn 10 phút, nút Tiếp tục bật |
| `GoalScreen_selected` | Không | Đổi sang mức khác, cho biết mức đó là khoảng mấy bài |
| `StartPointScreen_default` | Không | "Mới bắt đầu" hoặc "Kiểm tra đầu vào" |
| `PlacementScreen_loading` | Không | Đang tải bài kiểm tra |
| `PlacementScreen_question` | Không | Một câu hỏi, tiến độ, nút "Tôi chưa học" |
| `PlacementScreen_result` | Không | Chặng được xếp, lý do, nút vào học |
| `PlacementScreen_error` | Không | Không tải được, thử lại hoặc học từ đầu |

### 7.7. Ôn tập (`:feature:review`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `ReviewScreen_loading` | Không | Đang tải phiên ôn |
| `ReviewScreen_empty` | Không | Chưa có gì đến hạn, khi nào có, nút học bài mới |
| `ReviewScreen_due` | Không | Số từ đến hạn, lối vào sổ lỗi sai và từ đã lưu |
| `ReviewScreen_card-front` | Có | Mặt trước thẻ: chữ Hán, nút lật |
| `ReviewScreen_card-back` | Không | Mặt sau: pinyin, Hán Việt, nghĩa, loa; nút Quên và Nhớ |
| `ReviewScreen_card-reading` | Không | Mặt trước thẻ hỏi cách đọc: thấy chữ, tự đọc rồi lật nghe mẫu |
| `ReviewScreen_card-reading-back` | Không | Mặt sau thẻ cách đọc: pinyin, loa, Quên và Nhớ |
| `ReviewScreen_card-writing` | Không | Thẻ hỏi cách viết: thấy nghĩa và pinyin, viết vào ô |
| `ReviewScreen_done` | Không | Đã ôn xong, số từ nhớ và quên, lần ôn tới |
| `ReviewScreen_error` | Không | Không tải được, nút thử lại |
| `MistakesScreen_list` | Không | Câu sai theo bài, nút luyện lại |
| `MistakesScreen_empty` | Không | Chưa có câu sai |
| `SavedWordsScreen_list` | Không | Từ đã lưu: chữ, pinyin, nghĩa, bỏ lưu |
| `SavedWordsScreen_empty` | Không | Chưa lưu từ nào, chỉ cách lưu trong bài |

### 7.8. Luyện (`:feature:pinyin`, `:feature:writing`)

`PracticeScreen` là trang đầu của tab Luyện, nằm ở `:app` vì nối hai feature.

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `PracticeScreen_default` | Không | Hai lối vào: pinyin và viết chữ |
| `PinyinScreen_loading` | Không | Đang tải bảng âm |
| `PinyinScreen_table` | Không | Bảng âm đầu và vần, chạm để nghe năm thanh |
| `PinyinScreen_table-compound` | Không | Bảng nhóm vần kép, cuộn ngang được, cột âm đầu đứng yên |
| `PinyinScreen_tone-question` | Không | Nghe rồi chọn thanh |
| `PinyinScreen_tone-correct` | Không | Đúng, nói rõ vừa nghe thanh nào |
| `PinyinScreen_tone-wrong` | Không | Sai, so hai thanh, nghe lại cả hai |
| `PinyinScreen_tone-done` | Không | Xong lượt: số câu đúng, cặp thanh hay nhầm, luyện lại |
| `PinyinScreen_error` | Không | Không tải được, nút thử lại |
| `WritingScreen_pick-character` | Không | Chọn chữ để viết, theo bài đã học |
| `WritingScreen_character-card` | Không | Thẻ chữ: bộ thủ, thành phần, Hán Việt, thứ tự nét |
| `WritingScreen_trace` | Không | Tô theo mẫu |
| `WritingScreen_recall` | Không | Tự viết, không có mẫu |
| `WritingScreen_wrong-direction` | Không | Lời báo nét viết sai hướng |
| `WritingScreen_wrong-order` | Không | Lời báo chưa tới nét này |
| `WritingScreen_hint` | Không | Sai hai lần: nét mẫu hiện ra |
| `WritingScreen_done` | Không | Viết xong chữ, chữ tiếp theo |
| `WritingScreen_error` | Không | Không tải được dữ liệu nét, nút thử lại |

### 7.9. Tôi (`:feature:profile`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `ProfileScreen_guest` | Có | Khách: tiến độ, chuỗi ngày, mời đăng nhập Google |
| `ProfileScreen_signed-in` | Không | Đã đăng nhập, chưa có gói |
| `ProfileScreen_premium` | Không | Đã có gói tháng, ngày gia hạn |
| `ProfileScreen_manage-plan` | Không | Quản lý gói: link tới trang hủy của Play, khôi phục mua hàng |
| `ProfileScreen_plan-canceled` | Không | Gói đã hủy, dùng tới ngày ghi rõ, nút mua lại |
| `ProfileScreen_payment-issue` | Không | Google Play chưa thu được tiền gia hạn, nút sửa cách thanh toán |
| `ProfileScreen_sign-out-dialog` | Không | Hỏi lại trước khi đăng xuất |
| `SettingsScreen_default` | Không | Pinyin, cỡ chữ Hán, nhắc học, chế độ tối, chính sách riêng tư |
| `SettingsScreen_delete-data-dialog` | Không | Khách xóa dữ liệu: nói mất gì, không lấy lại được |
| `SignInScreen_default` | Không | Nút đăng nhập Google, hoặc tiếp tục là khách |
| `SignInScreen_processing` | Không | Đang đăng nhập, đang chuyển tiến độ khách |
| `SignInScreen_error` | Không | Không đăng nhập được, nút thử lại |
| `DeleteAccountScreen_confirm` | Không | Dữ liệu nào bị xóa, gói trên Play phải hủy riêng, xác nhận |
| `DeleteAccountScreen_processing` | Không | Đang xóa |
| `DeleteAccountScreen_error` | Không | Chưa xóa được, nút thử lại |

### 7.10. Gói trả phí (`:feature:paywall`)

| Frame | Bản tối | Nội dung chính |
| --- | --- | --- |
| `PaywallScreen_loading` | Không | Đang lấy giá từ Play |
| `PaywallScreen_default` | Có | Một gói tháng 149.000 đ, bảng miễn phí và trả phí, tự gia hạn, cách hủy |
| `PaywallScreen_purchasing` | Không | Đang mua |
| `PaywallScreen_pending` | Không | Giao dịch đang chờ thanh toán |
| `PaywallScreen_success` | Không | Mua xong, quay lại đúng bài đang mở |
| `PaywallScreen_already-owned` | Không | Tài khoản Play đã có gói, mở quyền |
| `PaywallScreen_restoring` | Không | Đang khôi phục mua hàng |
| `PaywallScreen_restore-empty` | Không | Không tìm thấy gói nào để khôi phục |
| `PaywallScreen_verify-error` | Không | Đã trả tiền nhưng chưa xác minh được, tự thử lại, không mua lần nữa |
| `PaywallScreen_error` | Không | Không lấy được giá hay mua lỗi, nút thử lại |
| `PaywallScreen_purchase-error` | Không | Lỗi khi mua: chưa biết đã mua xong chưa, kiểm tra lại |
| `PaywallScreen_owned-elsewhere` | Không | Gói đã gắn với tài khoản khác: đổi tài khoản hoặc liên hệ hỗ trợ |

## 8. Điểm nổi bật

- Học tiếng Trung bằng tiếng Việt, tận dụng âm Hán Việt bạn đã biết.
- Theo HSK 3.0 từ bài đầu tiên.
- Từ nào đã học sẽ quay lại đúng lúc trong ôn tập, viết chữ và truyện.
- Biết mình đã đọc thành thanh mấy và cách sửa, nói bằng tiếng Việt. Đường giọng cạnh giọng mẫu chỉ là phần minh họa, vì HeyChina đã có biểu đồ này. Chỉ quảng bá sau khi phép thử độ chính xác đạt.

## 9. Ranh giới giữa app và backend

| Phần | App làm | Backend (dev) làm |
| --- | --- | --- |
| Nội dung | Hiện khóa, chặng, bài; tải audio và ảnh bài học từ R2 qua `:core:assets`, tải trước và giữ trên máy | API khóa học có phiên bản, chỉ trả đường dẫn file; đưa audio, ảnh, dữ liệu nét chữ lên R2 |
| Tiến độ, ôn tập | Gửi kết quả từng câu kèm mã duy nhất, gửi lại được khi lỗi mạng | Lưu, chống ghi trùng, tính lịch ôn |
| Phát âm | Giải thích trước lần ghi đầu, xin quyền micro, ghi âm, gửi file, hiện kết quả và số lượt còn lại | Chấm, trả điểm theo âm tiết (âm đầu, vần, thanh) kèm `heardTone`, `pitchCurve`, `tipCode`; đếm lượt mỗi ngày; giữ trần tổng chi; xóa file sau khi chấm |
| Thanh toán | Gọi Google Play Billing, gửi purchase token | Xác minh token với Google, trả quyền sử dụng |
| Tài khoản | Khách, hoặc đăng nhập Google; giữ phiên, nút xóa tài khoản | Xác thực, chuyển tiến độ khách sang tài khoản, xóa dữ liệu |

Tải trước audio và gửi lại kết quả chỉ để chịu được mạng chập chờn, không phải chế độ ngoại tuyến. Mất mạng thì app vẫn hiện popup chặn chung (ADR-0024).

App viết theo interface repository, có bản giả chạy bằng dữ liệu mẫu, nên không phải chờ backend. Hai bên cần chốt sớm nhất: cấu trúc JSON của bài học và kết quả chấm phát âm, bản nháp ở [lesson-contract.md](lesson-contract.md).

### Quảng cáo và dữ liệu

- Các app khóa học lớn không có quảng cáo. Quyết định: bản 1 không có quảng cáo.
- Giọng nói của người dùng là dữ liệu cá nhân. Quyết định: chấm xong thì xóa, không giữ.
- Màn giải thích trước lần ghi đầu nói rõ: file ghi âm được gửi đi để chấm điểm rồi xóa. Khai việc này, kể cả bên chấm thứ ba, trong Data safety của Play và trong chính sách riêng tư.

Sự kiện phân tích đề xuất cho bản 1. Không kèm dữ liệu cá nhân, chữ người dùng gõ hay âm thanh; chốt ở spec.

| Sự kiện | Khi nào | Tham số |
| --- | --- | --- |
| `goal_selected` | Chọn xong mục tiêu | `goal` |
| `placement_completed` | Xong kiểm tra đầu vào | `start_unit` |
| `lesson_started` | Vào câu đầu của bài | `lesson_id` |
| `lesson_completed` | Xong bài | `lesson_id`, `score`, `speaking_skipped` |
| `lesson_exited` | Thoát giữa bài | `lesson_id`, `exercise_index` |
| `checkpoint_completed` | Xong bài thi vượt | `unit_id`, `passed` |
| `speech_scored` | Có kết quả chấm hay lỗi | `status`, `wait_ms` |
| `speech_quota_reached` | Hết lượt chấm trong ngày | `is_premium` |
| `review_completed` | Xong phiên ôn | `card_count`, `forgot_count` |
| `word_saved` | Lưu một từ trong bài | `hsk_level` |
| `paywall_viewed` | Mở màn gói | `source` |
| `subscription_activated` | Backend xác minh xong gói | `plan` |
| `sign_in_completed` | Đăng nhập xong | `source` |

### Dịch vụ chấm phát âm

Đề xuất ở [pronunciation-service.md](pronunciation-service.md): thử SpeechSuper, đối chiếu TonePerfect, đường cao độ tự tính. Lời nói "đọc thành thanh mấy" bắt đầu từ bài đọc từ đơn. Số lượt chấm mỗi ngày: miễn phí 5, trả phí 20. Trần chi phí mỗi người mỗi tháng là 0,9 USD và 3,6 USD; backend giữ thêm một trần tổng chi.

Việc thử dịch vụ đang hoãn (01/01/2027): app làm trước với bộ chấm giả, lời nói về thanh nằm sau cờ tính năng mặc định tắt. Cờ tắt thì app che cả `heardTone`, `pitchCurve` và mọi `tipCode` nói tên thanh nghe được.

## 10. Hướng thiết kế

Đã dựng ba hướng bằng HTML ở khung 411 x 891, rồi chọn **Bốn thanh**; lý do ở [design-decision.md](design-decision.md), quy tắc dựng màn và nội dung mẫu ở [design-screens.md](design-screens.md) (đường dẫn trong hai file này tính theo thư mục thiết kế gốc, nằm ngoài repo). Đủ 148 màn và prototype bấm được nằm ở [file Figma](https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y). App có chế độ tối, số frame tối cần dựng ở mục 7. Yêu cầu trước: chữ Hán lớn, rõ nét; pinyin bật tắt được; người dùng đích là người lớn, không theo phong cách trẻ em (ADR-0005).

## 11. Tài sản mượn tạm dự kiến

Không dự kiến. Bài mẫu để code sớm do nhóm tự soạn.

## 12. Quyết định

AI quyết ngày 01/01/2027 theo lời giao của dev.

| Việc | Quyết định | Lý do |
| --- | --- | --- |
| Thị trường | Người Việt trước, chỉ giao diện tiếng Việt ở bản 1 | Khác biệt của app nằm ở Hán Việt, lỗi phát âm của người Việt và nội dung tiếng Việt |
| Miễn phí | Trọn HSK 1, ôn tập, pinyin, viết chữ của HSK 1. Trả phí thêm HSK 2. Bảng ở mục 5 | Các app mẫu bị phàn nàn vì thu phí sớm |
| Lượt chấm phát âm mỗi ngày | Miễn phí 5, trả phí 20, là tham số từ xa, backend giữ số đếm. Hết lượt thì tự so giọng, ghi `self_checked` | Chấm phát âm tốn tiền theo lượt; hết lượt không được chặn việc học |
| Quảng cáo | Không có ở bản 1 | Các app khóa học mẫu không thấy quảng cáo trong phần đã khảo sát |
| Giá khởi điểm | Bản 1 chỉ bán gói tháng 149.000 đ. Gói năm 799.000 đ mở khi có HSK 3. Không có gói trọn đời | Chỉ so gói cơ bản của năm app khóa học: giá tháng bằng mức thấp nhất (149-199 nghìn; HeyChina không có gói tháng), giá năm ở mức giữa (499-999 nghìn). Bản 1 mới có HSK 1-2 nên chưa bán năm; trọn đời rủi ro vì có chi phí theo lượt |
| Chuẩn HSK | Chỉ HSK 3.0, mọi nhãn ghi rõ "HSK 3.0" | Nhiều app mẫu lẫn 2.0 và 3.0 |
| Mất mạng | Giữ ADR-0024, không làm ngoại tuyến ở bản 1 | Giảm phạm vi |
| Giọng nói | Chấm xong thì xóa; nói rõ trước lần ghi đầu; khai Data safety và chính sách riêng tư | Dữ liệu cá nhân |
| Chấm phát âm | Theo mục 9; lời nói về thanh, đường cao độ sau cờ, mặc định tắt | Chưa thử được độ chính xác |
| Chế độ tối | Có. Bản thiết kế tối chỉ dựng cho 8 frame đại diện | Đủ để chốt màu, các màn khác suy ra từ biến màu |
| Màn gập | Bản 1 không dựng `_unfolded` | Giảm phạm vi |
| Tra từ | Bản 1 có bảng nghĩa nhỏ trong bài, có nút Lưu. Bản 2 có ô tìm và trang từ điển | Dữ liệu đã có sẵn trong bài |
| Dạng bài | Thêm `type_pinyin` và `flashcard` | Cần cho gõ pinyin tránh Telex và cho ôn tập |
| Làm lại khi sai | Chỉ ở phần `immediate`; câu hai lựa chọn thì hiện đáp án ngay | Làm lại câu hai lựa chọn không kiểm được gì |
| Đăng nhập | Khách, hoặc Google | Học được ngay, ít màn |
| Audio và ảnh bài học | Ở R2, tải qua `:core:assets`; API chỉ trả đường dẫn | Dùng lại module có sẵn |
| Nội dung | Soạn và duyệt một chặng HSK 1 (5 bài), dùng thử rồi mới soạn tiếp | Chưa có người duyệt, phát hiện sai sớm thì đỡ tốn |
| Dữ liệu nét chữ | Hanzi Writer Data (Arphic Public License). Giữ tách riêng, kèm file giấy phép, công bố bản đã sửa nếu có sửa | Giấy phép cho phân phối lại với các điều kiện này; cần người rành luật xem lại trước khi phát hành |

### Việc còn phải làm trước khi viết code

1. Đã xong: dev duyệt đề xuất và tạo repo app ngày 01/01/2027.
2. Tìm người biết tiếng Trung và Hán Việt để duyệt nội dung. **Chưa có ai, là rủi ro lớn nhất.** Chưa có người duyệt thì không phát hành bài học nào.
3. Đối chiếu danh sách từ HSK 3.0 với tài liệu gốc trên chinesetest.cn.
4. Viết các ADR riêng của app:
   - Có backend: thay phần "không có backend" của ADR-0006; file tĩnh trên R2 vẫn giữ.
   - Quyền micro và cách xử lý file ghi âm.
   - Quyền thông báo, cho nhắc học.
   - Đăng nhập Google và tài khoản. ADR-0027 giả định app không có tài khoản nên phải xem lại phần mã người dùng.
   - Play Billing.
   - Thư viện gọi API.
   - UMP, AppsFlyer và quảng cáo khi bản 1 không có quảng cáo (ADR-0045, ADR-0027).
