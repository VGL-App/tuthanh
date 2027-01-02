---
feature: review
status: confirmed                # draft | confirmed | changed
owner: Nhật
product_owner: Nhật
requests:
  - requests/2027-01-02-on-tap.md
design: design/README.md
created: 2027-01-02
confirmed: 2027-01-02
---

# SPEC: ÔN TẬP, SỔ LỖI SAI, TỪ ĐÃ LƯU

<!--
Nguồn: docs/research/proposal.md (mục 5, 6, 7, 7.7, 9), docs/research/lesson-contract.md, ADR-1001, 1003, 1006, 1007, 1008.
Đi cùng spec path (thẻ từ đến hạn, KB-2) và spec lesson (câu sai, lưu từ, hàng chờ kết quả).
Tên dạng `ReviewScreen_due` trong kịch bản là tên màn trong thiết kế.
-->

## 1. Mục tiêu

- **Người dùng được gì:** từ đã học tự quay lại đúng lúc sắp quên, mỗi lượt vài phút, không phải tự nghĩ hôm nay ôn gì. Câu đã sai và từ đã lưu có chỗ để luyện lại.
- **Vì sao làm bây giờ:** học xong mà không gặp lại thì quên, và lộ trình đã có thẻ "từ đến hạn ôn" dẫn sang đây. Đây cũng là một trong bốn tab phải có màn thật trước khi phát hành.
- **Đo kết quả bằng gì:** tỷ lệ người mở trang Ôn tập lúc có từ đến hạn mà ôn hết một lượt trong ngày, tỷ lệ từ nhớ ngay ở lần hỏi đầu, tỷ lệ quay lại ngày thứ 7 của người có ôn so với người không ôn. Chưa có số liệu để đặt mức; đặt mức sau bốn tuần đầu phát hành.

## 2. Phạm vi

**Trong phạm vi:**

- Trang Ôn tập: số từ đến hạn, lượt này hỏi gì, lần ôn tới, số từ đến hạn bảy ngày tới, lối vào sổ lỗi sai và từ đã lưu.
- Lượt ôn bằng thẻ lật: hỏi nghĩa, hỏi cách đọc, tự chấm Quên hay Nhớ, hỏi lại từ quên, kết quả lượt ôn.
- Thẻ hỏi cách viết, làm sau cùng feature luyện viết.
- Sổ lỗi sai chia theo kỹ năng, luyện lại câu sai.
- Từ đã lưu: xem, bỏ lưu, ôn từ đã lưu.
- Miễn phí cho mọi người học, kể cả từ HSK 2 đã học khi còn gói.

**Ngoài phạm vi lần này:**

- Nút "Lưu từ" và bảng nghĩa trong bài: spec `lesson`, KB-6. Thẻ báo từ đến hạn trên lộ trình: spec `path`, KB-2.
- Cách nhận nét chữ: spec `lesson`, KB-23, KB-24. Cách ghi âm và chấm câu nói: spec `lesson`, nhóm C.
- Biểu đồ năm kỹ năng, từ điển, tự tạo thẻ, bốn mức nhớ, chỉnh số từ mỗi lượt, ôn không cần mạng, thiết kế riêng cho máy gập.

## 3. Kịch bản sử dụng

Ví dụ lấy từ nội dung mẫu của thiết kế: hôm nay thứ Sáu, 12 từ đến hạn, 8 câu trong sổ lỗi sai, 4 từ đã lưu, bài học tiếp là bài 3 "Đây là cái gì?".

**Cách gọi dùng trong mọi kịch bản:**

- **Từ đến hạn:** từ đã tới ngày ôn hay quá ngày, chưa ôn hôm nay. Mỗi từ có lịch riêng cho từng kỹ năng, nhưng mỗi ngày chỉ hỏi một kỹ năng của một từ, nên số từ bằng số thẻ.
- **Kỹ năng của thẻ:** nghĩa, cách đọc, cách viết. Lượt ôn chỉ hỏi kỹ năng mà bản app này làm được và người học không tắt; số từ đến hạn cũng chỉ đếm theo các kỹ năng đó.
- **Lượt ôn:** một bộ thẻ máy chủ chọn, nhiều nhất 20 từ. Lượt **đủ** khi có ít nhất một thẻ và mọi thẻ đã có lần trả lời đầu.
- **Lần trả lời đầu** quyết định nhớ hay quên và lịch ôn. Lần hỏi lại chỉ để luyện, không gửi đi.
- **Ngày** tính theo giờ Việt Nam. Kết quả tính cho ngày trả lời, không phải ngày gửi.
- **Lỗi kết nối** và **máy chủ lỗi** hiểu như spec `lesson`, mục 3.

Máy chủ tính từ nào đến hạn, khi nào ôn tiếp, chuỗi ngày và số phút. App không tự tính các số này.

### Nhóm A. Trang Ôn tập

### KB-1. Mở trang và thấy từ đến hạn

Người học mở tab Ôn tập, hay bấm "Ôn" trên lộ trình. Màn: `ReviewScreen_loading`, `ReviewScreen_due`.

Tiêu chí chấp nhận:

- [ ] Khi trang đang tải lần đầu thì thấy khung chờ, bốn tab vẫn bấm được (`ReviewScreen_loading`).
- [ ] Khi có từ đến hạn và một lượt là đủ thì thấy "12 từ đến hạn", "Khoảng 3 phút" và nút "Ôn 12 từ" (`ReviewScreen_due`).
- [ ] Khi từ đến hạn nhiều hơn một lượt thì số lớn là của lượt, tổng nằm ở dòng phụ để người nghỉ lâu không nản: "Lượt này 20 từ", "Khoảng 5 phút. Tổng cộng 45 từ đến hạn", nút "Ôn 20 từ".
- [ ] Khi xem phần "Lượt này hỏi gì" thì mỗi kỹ năng một dòng kèm số từ; tổng các dòng bằng số trên nút. Kỹ năng có 0 từ thì không có dòng.
- [ ] Khi sổ lỗi sai hay từ đã lưu có trong bản app này thì có dòng dẫn vào, kèm "8 câu", "4 từ". Số là 0 thì dòng vẫn còn và ghi "0 câu", "0 từ".
- [ ] Khi bấm "Ôn" trên lộ trình thì tới trang này, không vào thẳng lượt ôn.

Trường hợp đặc biệt:

- [ ] Khi quay lại tab, hay mở lại app vào ngày khác, thì trang tự tải lại; nội dung cũ vẫn hiện trong lúc chờ, không nháy khung chờ.
- [ ] Khi tải lại không được thì nội dung cũ vẫn hiện, kèm dòng "Chưa cập nhật được phần ôn" và nút "Thử lại". Trừ lúc vừa gửi xong kết quả ôn: số cũ không được hiện lại, phần số, nút "Ôn" và "Ôn từ đã lưu" là khung chờ tới khi tải được; tải lỗi thì chỉ có dòng này và "Thử lại".
- [ ] Khi gửi xong kết quả ôn rồi về lộ trình thì lộ trình tải lại, số trên thẻ từ đến hạn khớp với trang này. Chưa tải lại được thì ẩn thẻ, không hiện số cũ.
- [ ] Khi kết quả ôn đang gửi hay chờ gửi, hoặc `feature_review_enabled` tắt, thì lộ trình ẩn thẻ từ đến hạn.

### KB-2. Chưa có từ đến hạn

Màn: `ReviewScreen_empty`.

Tiêu chí chấp nhận:

- [ ] Khi không có từ đến hạn mà lịch ôn có từ thì thấy "Chưa có từ đến hạn", lần ôn tới kèm số từ, và số từ đến hạn của bảy ngày tới tính từ ngày mai.
- [ ] Khi lần ôn tới là ngày mai thì ghi "ngày mai"; từ hai tới sáu ngày nữa thì ghi thứ; từ bảy ngày trở đi thì ghi ngày và tháng, ví dụ "ngày 20/1".
- [ ] Khi có bài học được tiếp thì nút chính là "Học bài 3: Đây là cái gì?", bấm là vào bài đó. Bài đang dở thì app hỏi học tiếp hay làm lại (spec `lesson`, KB-5).
- [ ] Khi bài đó có kết quả chưa gửi được thì nói như lộ trình: "Chưa gửi được kết quả", nút chính là "Gửi lại" (spec `path`, KB-3).
- [ ] Khi không còn bài nào học được thì câu "Giờ bạn có thể học bài mới." bỏ đi và nút chính là "Về trang Học".

Trường hợp đặc biệt:

- [ ] Khi chưa học từ nào thì tiêu đề là "Chưa có từ để ôn", lời "Học xong một bài, từ mới của bài sẽ vào lịch ôn."; không có dòng lần ôn tới, không có biểu đồ toàn số 0.
- [ ] Khi bảy ngày tới không có từ nào nhưng xa hơn thì có thì biểu đồ ẩn, dòng lần ôn tới vẫn hiện.

### KB-3. Không tải được phần ôn

Màn: `ReviewScreen_error`.

Tiêu chí chấp nhận:

- [ ] Khi máy chủ lỗi ở lần tải đầu thì hiện "Không tải được phần ôn", lời "Lịch ôn của bạn vẫn còn." và nút "Thử lại"; bốn tab vẫn bấm được.
- [ ] Khi bấm "Thử lại" thì hiện khung chờ rồi tải lại.
- [ ] Khi lỗi kết nối thì thông báo mất mạng chung hiện trước; đóng rồi mà vẫn chưa tải được thì thấy màn này.
- [ ] Khi trang đang lỗi thì không hiện số từ nào, kể cả số 0.

### Nhóm B. Lượt ôn

### KB-4. Bắt đầu một lượt

Tiêu chí chấp nhận:

- [ ] Khi bấm "Ôn 12 từ" thì vào thẳng thẻ đầu sau khi tải xong lượt; trong lúc tải thấy khung chờ và nút thoát.
- [ ] Khi vào lượt thì không còn bốn tab; trên đầu có nút thoát, thanh tiến độ và "1/12".
- [ ] Khi không tải được lượt thì hiện "Không tải được lượt ôn", nút "Thử lại" và nút thoát.
- [ ] Khi lượt trả về ít từ hơn số trên nút thì tiến độ theo số thẻ thật.

Trường hợp đặc biệt:

- [ ] Khi lượt không còn thẻ nào vì các từ vừa được ôn ở máy khác thì về trang Ôn tập và trang tải lại, không báo lỗi.
- [ ] Khi lượt có thẻ mà không thẻ nào đọc được thì app báo máy chủ các thẻ hỏng rồi tự tải lượt khác một lần, vẫn ở khung chờ. Báo không được, hay lượt mới cũng hỏng hết, thì hiện "Không tải được lượt ôn", không nói là hết từ; "Thử lại" làm lại cả hai bước. Lượt như vậy không tính vào chuỗi ngày.
- [ ] Khi tiếng của thẻ chưa tải xong thì vẫn vào thẻ đầu ngay; tiếng tải tiếp phía sau.

### KB-5. Thẻ hỏi nghĩa

Màn: `ReviewScreen_card-front` (có bản tối), `ReviewScreen_card-back`.

Tiêu chí chấp nhận:

- [ ] Khi ở mặt trước thì thấy nhãn "Nghĩa", câu "Từ này nghĩa là gì?", chữ Hán lớn và nút "Lật thẻ"; không có pinyin, nghĩa, Hán Việt hay loa.
- [ ] Khi chữ có nhiều cách đọc thì mặt trước có thêm pinyin, ví dụ 长 kèm "cháng", để biết đang hỏi nghĩa nào.
- [ ] Khi bấm "Lật thẻ" hay chạm vào thẻ thì thấy pinyin, chữ, loa, nghĩa, Hán Việt, và hai nút "Quên", "Nhớ". Đã lật thì không lật lại.
- [ ] Khi từ có Hán Việt lệch nghĩa thì có dòng cảnh báo như trong bài; cùng nghĩa hay gần nghĩa thì chỉ hiện âm Hán Việt; không có dữ liệu thì không có khối này.
- [ ] Khi bấm "Quên" hay "Nhớ" thì sang thẻ sau ngay, không chờ mạng.

Trường hợp đặc biệt:

- [ ] Khi chạm đúp vào "Lật thẻ" thì chỉ lật, không tính luôn là "Quên" hay "Nhớ", vì các nút nằm cùng chỗ.
- [ ] Khi chạm đúp vào "Quên" hay "Nhớ" thì chỉ tính cho một thẻ.

### KB-6. Thẻ hỏi cách đọc

Màn: `ReviewScreen_card-reading`, `ReviewScreen_card-reading-back`.

Tiêu chí chấp nhận:

- [ ] Khi ở mặt trước thì thấy nhãn "Cách đọc", câu "Từ này đọc thế nào?", chữ Hán, lời "Đọc lên rồi lật thẻ để nghe mẫu." và nút "Lật thẻ"; không có pinyin, đường thanh hay loa.
- [ ] Khi lật thì giọng mẫu tự phát một lần, thấy pinyin, đường thanh, nghĩa, loa để nghe lại, và hai nút "Quên", "Nhớ".
- [ ] Khi chữ có nhiều cách đọc thì mặt trước có thêm nghĩa đang hỏi, ví dụ 长 kèm "dài", để biết đọc cách nào.
- [ ] Khi đọc thì app không ghi âm, không xin quyền micro và không trừ lượt chấm phát âm.

### KB-7. Thẻ thiếu file tiếng

Tiêu chí chấp nhận:

- [ ] Khi chưa tải được tiếng của thẻ cách đọc thì mặt trước ghi "Đọc lên rồi lật thẻ để so."; mặt sau ghi "Chưa tải được giọng mẫu. So pinyin với cách bạn vừa đọc.", loa thành nút tải lại.
- [ ] Khi tiếng đang tải lúc lật thẻ thì loa ở trạng thái chờ, tải xong thì bấm nghe được; "Quên" và "Nhớ" bấm được ngay.
- [ ] Khi thẻ hỏi nghĩa thiếu tiếng thì chỉ loa thành nút tải lại, không đổi gì khác.
- [ ] Khi từ vốn không có file tiếng thì không có loa và không có nút tải lại; lời trên thẻ không nhắc tới giọng mẫu.
- [ ] Khi thiếu tiếng thì thẻ vẫn được tự chấm và tính như thường, không bị bỏ.
- [ ] Khi lỗi kết nối lúc tải tiếng thì thông báo mất mạng chung hiện; đóng rồi thì vẫn ở đúng thẻ, đúng mặt.

Trường hợp đặc biệt:

- [ ] Khi một thẻ hỏng nội dung hay thuộc loại app chưa biết thì thẻ đó không xuất hiện, tổng số thẻ giảm theo, và máy chủ được báo.

### KB-8. Hỏi lại từ quên

Tiêu chí chấp nhận:

- [ ] Khi mọi thẻ đã có lần trả lời đầu thì kết quả được gửi ngay, trước phần hỏi lại; máy chủ lỗi thì không ngắt phần hỏi lại, màn kết quả mới báo. Mất mạng thì popup chung hiện như mọi màn (ADR-0024), có mạng lại, popup đóng thì hỏi lại tiếp.
- [ ] Khi hết các thẻ mà có từ quên thì từng từ đó được hỏi lại một lần, cùng kỹ năng; đầu màn ghi "Hỏi lại 1/3" thay cho "12/12".
- [ ] Khi hỏi lại mà vẫn quên thì không hỏi thêm lần nữa.
- [ ] Khi hỏi lại mà nhớ thì số nhớ ngay, số quên không đổi và từ vẫn ra lại ngày mai.
- [ ] Khi không có từ quên thì tới thẳng kết quả.

### KB-9. Thoát giữa lượt

Tiêu chí chấp nhận:

- [ ] Khi bấm nút thoát hay nút quay lại của máy mà đã trả lời ít nhất một thẻ thì app hỏi "Dừng ôn?", nói "Đã ôn 5 trong 12 từ. 7 từ còn lại vẫn đến hạn.", với nút "Ôn tiếp" và "Dừng".
- [ ] Khi chọn "Ôn tiếp" thì ở lại đúng thẻ, đúng mặt.
- [ ] Khi chọn "Dừng" thì về trang Ôn tập; các thẻ đã trả lời được gửi đi. Trong lúc gửi, kể cả khi rời màn kết quả sớm, phần số từ đến hạn là khung chờ và không có nút "Ôn" hay "Ôn từ đã lưu"; gửi xong trang mới tải lại, không đếm lại các từ đó.
- [ ] Khi chưa trả lời thẻ nào thì thoát ngay, không hỏi; có thẻ hỏng thì vẫn báo máy chủ.
- [ ] Khi đang hỏi lại từ quên thì thoát ngay, không hỏi; lượt đã đủ nên vẫn tính vào chuỗi ngày. Kết quả chưa gửi xong thì theo KB-11.

Trường hợp đặc biệt:

- [ ] Khi app bị đóng đột ngột giữa lượt thì lần mở sau các thẻ đã trả lời được gửi, từ chưa trả lời vẫn đến hạn. App không mở lại lượt dở.

### KB-10. Xem kết quả lượt ôn

Màn: `ReviewScreen_done`.

Tiêu chí chấp nhận:

- [ ] Khi xong lượt thì thấy "Đã ôn xong 12 từ", số từ nhớ ngay và số từ quên theo lần trả lời đầu; hai số cộng lại bằng 12.
- [ ] Khi máy chủ đã nhận và hôm nay không còn từ đến hạn thì thấy "Lần ôn tới: ngày mai, 5 từ", cùng chuỗi ngày và lời "Lượt ôn này đã tính cho hôm nay." Lượt ôn trước nửa đêm mà máy chủ nhận sau nửa đêm thì tính cho ngày hôm trước, và không hiện chuỗi ngày cùng lời này.
- [ ] Khi có từ quên thì có danh sách từ quên; mỗi từ ghi kỹ năng kèm "hỏi lại đã nhớ" hay "hỏi lại vẫn quên". Không quên từ nào thì không có danh sách.
- [ ] Khi có từ quên và đang hiện "Lần ôn tới: ngày mai" thì ngay dưới có dòng "Có cả 3 từ quên."; mọi trường hợp khác, kể cả đang chờ hay gửi lỗi, không có dòng này.
- [ ] Khi vẫn còn từ đến hạn hôm nay thì dòng lần ôn tới thay bằng "Hôm nay còn 25 từ đến hạn" và nút chính là "Ôn tiếp 20 từ".
- [ ] Khi không còn từ đến hạn thì nút chính theo KB-2. Nút phụ luôn là "Về trang ôn tập".
- [ ] Khi đang chờ máy chủ thì số nhớ, số quên hiện ngay; lần ôn tới và chuỗi ngày ở trạng thái chờ, không hiện số đoán.
- [ ] Khi bấm nút quay lại của máy thì về trang Ôn tập, không quay lại thẻ cuối.

### KB-11. Chưa gửi được kết quả ôn

Tiêu chí chấp nhận:

- [ ] Khi gửi lỗi ở màn kết quả thì số nhớ, số quên vẫn còn, có dòng "Chưa gửi được kết quả ôn" và nút chính "Gửi lại". Không hiện lần ôn tới, chuỗi ngày hay lời đã tính cho hôm nay.
- [ ] Khi kết quả đã được giữ trên máy (lát 2) thì có thêm lời "Kết quả đã giữ trên máy."; trước lát đó không được ghi lời này.
- [ ] Khi gửi lại được thì màn trở thành kết quả bình thường.
- [ ] Khi đã rời màn mà chưa gửi được thì trang Ôn tập có dòng "Chưa gửi được kết quả ôn" và nút chính là "Gửi lại"; số từ đến hạn, nút "Ôn" và nút "Ôn từ đã lưu" ẩn tới khi gửi xong, để không mời ôn lại từ vừa ôn. Sổ lỗi sai và từ đã lưu vẫn vào được.
- [ ] Khi kết quả luyện câu sai đang chờ gửi thì vẫn ôn từ được; chỉ nút "Luyện lại" ẩn.
- [ ] Khi đóng app lúc chưa gửi được thì app tự gửi khi có mạng hay ở lần mở sau (lát 2).
- [ ] Khi một kết quả được gửi hai lần thì chỉ tính một lần.
- [ ] Khi máy chủ từ chối hẳn kết quả của một từ thì app ghi log mã lỗi, không báo người học, không gửi lại từ đó, và người học không bị kẹt ở nút "Gửi lại".

### KB-12. Thẻ hỏi cách viết

Chỉ có từ lát 5. Màn: `ReviewScreen_card-writing`.

Tiêu chí chấp nhận:

- [ ] Khi gặp thẻ này thì thấy nhãn "Cách viết", pinyin, nghĩa, ô viết, nút "Gợi ý", "Viết lại" và số nét; không thấy chữ cần viết.
- [ ] Khi chưa viết đủ nét thì "Quên" bấm được, "Nhớ" mờ, và lời dưới ô ghi "Viết đủ nét thì app đề xuất Quên hay Nhớ. Bạn sửa được."
- [ ] Khi viết đủ nét mà không xin gợi ý và không nét nào sai hai lần thì app ghi "App đề xuất: Nhớ"; có một trong hai điều đó thì ghi "App đề xuất: Quên". Cả hai nút đều bấm được.
- [ ] Khi người học chọn khác đề xuất thì theo người học, và kết quả gửi đi ghi là đã tự sửa.
- [ ] Khi bấm "Quên" lúc chưa viết xong thì chữ mẫu hiện ra, kèm nút "Tiếp tục".
- [ ] Khi bấm "Viết lại" thì ô trống lại; việc đã xin gợi ý hay đã sai nét vẫn được tính.
- [ ] Khi từ có nhiều chữ thì viết lần lượt từng chữ trong cùng một thẻ; một chữ bị đề xuất Quên thì cả từ là Quên.
- [ ] Khi ở thẻ viết thì ai cũng có nút "Bỏ qua thẻ này"; bỏ qua thì từ không tính là nhớ hay quên, tổng số thẻ của lượt giảm một và từ ra lại ngày mai; từ chưa đến hạn thì giữ nguyên lịch. Bỏ qua hết mà chưa trả lời thẻ nào thì app báo máy chủ rồi về trang Ôn tập, không hiện màn kết quả. Không tải được nét của chữ thì có thêm nút thử lại.
- [ ] Khi tắt "Hỏi cách viết" trong Cài đặt (mặc định bật) thì không có thẻ viết, và số từ đến hạn không đếm phần viết.

### Nhóm C. Sổ lỗi sai

### KB-13. Xem sổ lỗi sai

Màn: `MistakesScreen_list`, `MistakesScreen_empty`.

Tiêu chí chấp nhận:

- [ ] Khi mở sổ thì câu sai chia theo năm nhóm: Đọc hiểu, Nghe, Cách đọc, Cách viết, Nói; mỗi nhóm ghi số câu, nhóm không có câu thì ẩn.
- [ ] Khi xem một dòng thì thấy đề rút gọn, dạng bài và bài gốc đủ để không nhầm, ví dụ "Chọn nghĩa, chặng 2, bài 3"; sổ có câu của cả hai khóa thì thêm "HSK 1" hay "HSK 2". Câu sai từ bài thi vượt chặng không thuộc bài nào thì ghi "Chọn nghĩa, bài thi chặng 1". Dòng không được lộ đáp án.
- [ ] Khi sổ có câu ngoài nhóm Nói thì đầu danh sách ghi "Câu rời sổ khi bạn làm đúng ở hai ngày khác nhau."
- [ ] Khi nhóm Nói có câu thì ghi "2 câu đã bỏ qua", không gọi là câu sai, kèm lời "Câu nói rời sổ sau khi bạn nói một lần."
- [ ] Khi sổ trống thì thấy "Không có câu sai nào", lời nói câu nào sẽ vào đây và nút theo KB-2 (`MistakesScreen_empty`).
- [ ] Khi đang tải hay tải lỗi thì có khung chờ, "Không tải được sổ lỗi sai" và nút "Thử lại"; không hiện màn trống.

### KB-14. Luyện lại câu sai

Tiêu chí chấp nhận:

- [ ] Khi bấm "Luyện lại 8 câu" thì làm lần lượt đúng các câu đó bằng cách làm như trong bài; mỗi câu trả lời một lần là biết đúng sai, kèm đáp án và giải thích.
- [ ] Khi sổ có hơn 20 câu làm được thì nút ghi "Luyện lại 20 câu", lấy câu lâu chưa luyện nhất trước. Câu hỏng bị bỏ thì xếp như vừa luyện, không tính là làm đúng, để không chặn các câu sau; lượt toàn câu hỏng xử lý như KB-4.
- [ ] Khi có câu thuộc dạng bản app này chưa làm được thì câu vẫn nằm trong sổ nhưng không tính vào số trên nút. Không câu nào làm được thì thay nút bằng lời "Bản app này chưa luyện lại được các câu trên."
- [ ] Khi xong thì thấy "Đã luyện 8 câu", số đúng, số sai, số câu đã rời sổ; có câu đúng mà chưa rời sổ thì nhắc lại quy tắc hai ngày. Nút chính là "Về sổ lỗi sai", không có nút phụ.
- [ ] Khi làm đúng lần đầu thì câu vẫn ở trong sổ; đúng lần nữa ở ngày khác thì rời sổ; sai lại thì đếm lại từ đầu.
- [ ] Khi câu nói đã bỏ qua được nói một lần, có kết quả chấm hay tự so giọng, thì rời sổ; nói bù ngay trong bài (spec `lesson`, KB-38) cũng vậy.
- [ ] Khi luyện hết các câu của lượt thì hôm đó được tính vào chuỗi ngày, như ôn đủ một lượt từ.
- [ ] Khi luyện lại thì điểm của bài gốc và lịch ôn của từ không đổi.
- [ ] Khi thoát giữa chừng hay gửi lỗi thì theo KB-9 và KB-11, lời đổi từ "từ" sang "câu" và bỏ câu nói về đến hạn.

### Nhóm D. Từ đã lưu

### KB-15. Xem và bỏ lưu

Màn: `SavedWordsScreen_list`, `SavedWordsScreen_empty`.

Tiêu chí chấp nhận:

- [ ] Khi mở danh sách thì thấy "4 từ đã lưu, mới lưu ở trên cùng"; mỗi từ có chữ, pinyin, đường thanh, nghĩa và lần ôn tới theo cách ghi ngày ở KB-2. Từ đã tới hạn thì ghi "Đến hạn hôm nay".
- [ ] Khi bấm dấu lưu thì bỏ lưu ngay, dòng vẫn ở lại tới khi rời màn để lưu lại được, và số từ đã lưu giảm một.
- [ ] Khi bỏ lưu một từ đã học trong bài thì dòng ghi "Đã bỏ lưu. Vẫn ôn thứ Tư", phần ngày theo KB-2 ("Vẫn ôn ngày mai", "Vẫn ôn ngày 20/1"); đã tới hạn thì ghi "Đã bỏ lưu. Vẫn đến hạn hôm nay"; từ chưa học trong bài nào thì ghi "Đã bỏ lưu. Không còn trong lịch ôn".
- [ ] Khi bấm lại dấu lưu thì từ được lưu lại với lịch ôn như trước khi bỏ.
- [ ] Khi bấm dấu lưu nhiều lần liền thì kết quả cuối ở cả app và máy chủ theo lần bấm cuối cùng.
- [ ] Khi bỏ lưu hay lưu lại không được thì dấu trở về như cũ và có dòng "Chưa bỏ lưu được" hay "Chưa lưu lại được".
- [ ] Khi danh sách trống, kể cả khi đã bỏ lưu hết, thì thấy "Không có từ nào đã lưu", hai bước lưu từ trong bài và nút theo KB-2 (`SavedWordsScreen_empty`).
- [ ] Khi đang tải hay tải lỗi thì có khung chờ, "Không tải được từ đã lưu" và nút "Thử lại"; không hiện màn trống.

### KB-16. Ôn từ đã lưu

Tiêu chí chấp nhận:

- [ ] Khi bấm "Ôn từ đã lưu" thì vào một lượt như nhóm B, nhiều nhất 20 từ, từ đến hạn trước rồi tới từ lâu chưa ôn nhất; từ vừa báo hỏng xếp cuối. Mọi từ đều đã bỏ lưu thì nút ẩn.
- [ ] Khi từ chưa đến hạn mà chọn "Nhớ" thì lịch của từ không đổi; chọn "Quên" thì từ ra lại ngày mai.
- [ ] Khi dừng giữa lượt này thì hộp hỏi ghi "Đã ôn 5 trong 12 từ.", không nói từ còn lại vẫn đến hạn.
- [ ] Khi xong lượt thì màn kết quả như KB-10; nút phụ là "Về từ đã lưu".

### Nhóm E. Chung

### KB-17. Dùng được trên máy nhỏ, chữ lớn, khi xoay máy và ở chế độ tối

Tiêu chí chấp nhận:

- [ ] Khi dùng máy màn hình nhỏ (360 x 640) thì "Lật thẻ", "Quên", "Nhớ" và nút chính luôn nằm trọn trong khung; cuộn hết thì phần cuối của nội dung nằm trên các nút đó.
- [ ] Khi đặt cỡ chữ của máy ở 200% và cỡ chữ Hán ở mức lớn nhất, trên máy 360 x 640, thì không chữ nào bị cắt hay đè nhau; nội dung thẻ cuộn được bên trong thẻ.
- [ ] Khi từ có bốn chữ hay nghĩa dài thì chữ Hán tự thu nhỏ hay xuống dòng theo từng chữ, không tràn khỏi thẻ.
- [ ] Khi xoay máy thì giữ đúng thẻ, mặt đang mở, các câu đã trả lời, hộp đang hỏi và vị trí cuộn; giọng mẫu không tự phát lại.
- [ ] Khi bật chế độ tối thì mọi màn dùng màu tối; `ReviewScreen_card-front` khớp bản thiết kế tối.
- [ ] Khi biểu đồ bảy ngày có số rất lệch nhau, ví dụ 1 và 200, thì số trên từng cột không bị cắt và không đè nhau.

### KB-18. Dùng được với trình đọc màn hình

Tiêu chí chấp nhận:

- [ ] Khi trình đọc màn hình bật thì số từ, loại thẻ và dữ liệu gửi đi vẫn như với mọi người; app không báo máy chủ là trình đọc đang bật.
- [ ] Khi ở mặt trước thẻ cách đọc thì trình đọc đọc đề bằng nghĩa, "Từ có nghĩa 'học sinh, sinh viên' đọc thế nào?", không đọc chữ Hán vì như vậy là lộ cách đọc; lật thì nghe giọng mẫu như KB-6, pinyin đọc theo cách của spec `lesson`, KB-15.
- [ ] Khi gặp thẻ viết thì dùng nút "Bỏ qua thẻ này" hay tắt "Hỏi cách viết" như mọi người (KB-12).
- [ ] Khi ở mặt trước thì trình đọc không đọc phần chỉ có ở mặt sau, trừ nghĩa trong đề của thẻ cách đọc; lật xong thì con trỏ đọc chuyển sang nội dung mặt sau.
- [ ] Khi đọc chữ Hán ở các chỗ khác thì dùng giọng tiếng Trung nếu máy có.
- [ ] Khi đọc mỗi dòng của trang, sổ lỗi sai và từ đã lưu thì nghe đủ tên, số và trạng thái trong một lần; mỗi cột biểu đồ đọc là "Thứ Bảy, 5 từ".
- [ ] Khi trạng thái chỉ khác nhau bằng màu hay hình, như ô nhớ và ô quên, dấu đã lưu và chưa lưu, thì vẫn có chữ hay lời đọc nói rõ.

## 4. Giao diện

- **Thiết kế:** đã có trong repo, [design/README.md](design/README.md): đủ 14 màn sáng và 4 màn tối (`card-front`, `card-back`, `due`, `done`), kèm số liệu và bảng chữ. Bản gốc ở [file Figma](https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y).
- **Các màn hình:**

| Màn hình | Mục đích | Kịch bản liên quan |
| --- | --- | --- |
| `ReviewScreen_loading` | Khung chờ | KB-1 |
| `ReviewScreen_due` | Từ đến hạn, lượt này hỏi gì | KB-1 |
| `ReviewScreen_empty` | Chưa có từ đến hạn, bảy ngày tới | KB-2 |
| `ReviewScreen_error` | Không tải được | KB-3 |
| `ReviewScreen_card-front` (có bản tối) | Mặt trước, hỏi nghĩa | KB-5, KB-17 |
| `ReviewScreen_card-back` | Mặt sau, tự chấm | KB-5 |
| `ReviewScreen_card-reading` | Mặt trước, hỏi cách đọc | KB-6 |
| `ReviewScreen_card-reading-back` | Mặt sau, nghe mẫu rồi tự chấm | KB-6 |
| `ReviewScreen_card-writing` | Viết chữ rồi tự chấm | KB-12 |
| `ReviewScreen_done` | Kết quả lượt ôn | KB-10 |
| `MistakesScreen_list` | Câu sai theo kỹ năng | KB-13, KB-14 |
| `MistakesScreen_empty` | Sổ trống | KB-13 |
| `SavedWordsScreen_list` | Từ đã lưu, bỏ lưu | KB-15, KB-16 |
| `SavedWordsScreen_empty` | Không có từ nào đã lưu | KB-15 |

Trạng thái có trong kịch bản mà chưa có màn thiết kế, dựng bằng thành phần có sẵn:

| Trạng thái | Cách dựng |
| --- | --- |
| Tải lượt ôn, không tải được lượt ôn | Như `LessonScreen_loading`, `LessonScreen_error` của spec `lesson` |
| Đến hạn nhiều hơn một lượt | `ReviewScreen_due`, số lớn và dòng phụ khác lời |
| Kết quả ôn đang gửi | `ReviewScreen_due`, khung chờ ở chỗ số từ đến hạn |
| Chưa học từ nào; lần ôn tới xa hơn bảy ngày | `ReviewScreen_empty` bỏ biểu đồ |
| Chưa cập nhật được phần ôn; chưa gửi được kết quả ở trang | Dòng báo như ở lộ trình |
| Hỏi lại từ quên | Thẻ như cũ, chữ "Hỏi lại 1/3" ở chỗ số tiến độ |
| Dừng ôn? | Như `LessonScreen_exit-dialog`, lời khác |
| Chưa gửi được kết quả; còn từ đến hạn hôm nay | `ReviewScreen_done`, đổi dòng thông tin và nút chính |
| Thiếu giọng mẫu | Loa ở trạng thái tải lại của khung câu hỏi |
| Làm câu sai | Khung câu hỏi của bài học, như `LessonScreen_review-mistakes` |
| Luyện xong câu sai | Như `ReviewScreen_done`, lời khác, một nút "Về sổ lỗi sai" |
| Khung chờ và lỗi của sổ lỗi sai, từ đã lưu | Như `ReviewScreen_loading`, `ReviewScreen_error`, không có bốn tab |
| Đề xuất Quên hay Nhớ khi viết xong; không tải được nét | Dòng chữ dưới ô viết; như câu viết chữ của bài |

Phần dùng lại: nút, thanh tab, thanh tiến độ, khung chờ, chữ Hán kèm pinyin và đường thanh, khối Hán Việt, dòng từ, dải kết quả và màn báo lỗi của `:core:designsystem`; loa, phần chống chạm đúp và khung câu hỏi của `:core:exercise`. Phần mới: thẻ lật, biểu đồ bảy ngày, dòng có dấu lưu.

### Chỗ thiết kế lệch với spec

| Chỗ lệch | Spec theo |
| --- | --- |
| `card-writing` ở nét 5/6 đã ghi "Đủ nét, app đề xuất Quên hay Nhớ", dễ hiểu là đã viết đủ | "Viết đủ nét thì app đề xuất Quên hay Nhớ. Bạn sửa được." |
| `SavedWordsScreen_list` ghi "4 từ trong lịch ôn" nhưng có năm dòng, và từ vừa bỏ lưu cũng ghi vẫn còn ôn | "4 từ đã lưu, mới lưu ở trên cùng" |
| `SavedWordsScreen_empty` ghi "Chưa lưu từ nào", sai với người đã bỏ lưu hết | "Không có từ nào đã lưu" |
| `MistakesScreen_empty` ghi "Chưa có câu sai", sai với người vừa luyện hết sổ | "Không có câu sai nào" |
| `MistakesScreen_list` chỉ ghi "bài 3", mà chặng nào cũng có bài 3 | Ghi cả chặng, có hai khóa thì ghi cả khóa |
| `MistakesScreen_list` không nói khi nào câu rời sổ, nên làm đúng rồi mà số câu không giảm thì tưởng lỗi | Thêm một dòng nêu quy tắc hai ngày |
| `ReviewScreen_due` để "Khoảng 3 phút" ngay cạnh tổng số từ, không có trường hợp nhiều hơn một lượt | Số lớn là "Lượt này 20 từ", tổng ở dòng phụ (KB-1) |
| `ReviewScreen_done` ghi "Có cả 3 từ quên, dù hỏi lại đã nhớ." trong khi có từ hỏi lại vẫn quên | "Có cả 3 từ quên." |
| `ReviewScreen_done` luôn nói lần ôn tới và chuỗi ngày, không có trạng thái chờ hay gửi lỗi | Chỉ hiện sau khi máy chủ nhận (KB-10, KB-11) |
| `ReviewScreen_due` có dòng "Cách viết", lát 1 chưa làm được | Dòng chỉ hiện khi lượt có thẻ viết. Ảnh so thiết kế dùng dữ liệu có đủ ba dòng |
| `card-reading-back` không có Hán Việt, trong khi đề xuất ghi Hán Việt có ở mọi thẻ từ | Theo thiết kế: thẻ này hỏi cách đọc, thêm một âm tiếng Việt dễ gây nhiễu |

## 5. Quảng cáo

**Màn hình không có quảng cáo (nếu spec muốn giữ):** mọi màn. Bản 1 không có quảng cáo (ADR-1006).

| Vị trí | Định dạng | Màn hình | Khi nào hiển thị | Giới hạn tần suất | Khóa bật tắt |
| --- | --- | --- | --- | --- | --- |
| Không có | | | | | |

## 6. Dữ liệu và phân tích

**Dữ liệu lưu trên máy:** không thêm loại nào ngoài bảng ở ADR-1001, mục 1.

| Dữ liệu | Mục đích | Giữ trong bao lâu |
| --- | --- | --- |
| Kết quả ôn và luyện lại chưa gửi được, gắn mã người học đã tạo ra nó (từ lát 2) | Gửi lại khi có mạng hay khi mở app | Tới khi máy chủ nhận hoặc từ chối hẳn |
| Mốc "hôm nay đã học", ghi khi ôn đủ hay luyện câu sai đủ một lượt | Chỉ để không nhắc khi đã học (ADR-1005) | Tới ngày sau |
| Cài đặt "Hỏi cách viết" (từ lát 5) | Giữ lựa chọn của người học | Tới khi xóa dữ liệu app |

Lịch ôn, sổ lỗi sai, từ đã lưu lấy từ máy chủ mỗi lần; app không lưu bản sao.

**Dữ liệu cá nhân đi qua:** từ nào nhớ hay quên và lúc trả lời, câu nào sai, từ nào đã lưu, kỹ năng app đang hỏi được. Tất cả gắn với mã khách hay tài khoản, chỉ gửi tới máy chủ của app, xóa cùng tài khoản (ADR-1003, mục 6); dữ liệu của khách bỏ hoang xóa khi máy chủ dọn tài khoản khách đó (ADR-1003). Không gửi đáp án đã gõ, thời gian nghĩ của từng thẻ hay việc trình đọc màn hình đang bật, vì lịch ôn không cần. Luyện lại câu nói dùng ghi âm theo đúng quy tắc của spec `lesson`. Log chỉ ghi mã từ, mã lỗi và số lượng.

**Sự kiện phân tích:** đây là đề xuất; `review_completed` lấy từ mục 9 của bản đề xuất app và thêm `source`, các sự kiện khác là mới. Chỉ có hiệu lực khi spec được xác nhận. Không kèm mã từ, chữ hay mã người học.

| Tên sự kiện | Khi nào ghi | Tham số | Dùng để trả lời câu hỏi gì |
| --- | --- | --- | --- |
| `review_due_viewed` (đề xuất) | Trang Ôn tập hiện số từ đến hạn lớn hơn 0; mỗi lần vào trang một lần, tải lại không ghi thêm | `due_count` | Mẫu số của `review_started` |
| `review_started` (đề xuất) | Hiện thẻ đầu của lượt | `source` (`due`, `saved`), `card_count` | Bao nhiêu người thấy từ đến hạn mà vào ôn |
| `review_completed` (đề xuất) | Lúc lượt đủ, trước phần hỏi lại; gửi lại không ghi thêm | `source`, `card_count`, `forgot_count` | Lượt có vừa sức không, lịch có quá thưa không |
| `review_exited` (đề xuất) | Xác nhận dừng khi lượt chưa đủ | `source`, `card_count`, `answered_count` | 20 từ một lượt có quá dài không |
| `mistakes_practiced` (đề xuất) | Luyện xong các câu sai | `question_count`, `correct_count` | Sổ lỗi sai có được dùng không |

**Quyền của app và dịch vụ bên ngoài:** Không có quyền mới. Luyện lại câu nói (lát 6) dùng quyền micro đã có ở spec `lesson`. Lịch sử học nằm ở máy chủ nên phải có trong phần khai Data safety của app; dev chọn mục khai khi phát hành.

### Phần app và phần máy chủ

| Việc | App | Máy chủ |
| --- | --- | --- |
| Chọn từ, xếp thứ tự, giới hạn số từ | Hiện đúng thứ tự nhận được | Chọn từ quá hạn lâu và dễ quên nhất trước, mỗi từ một kỹ năng mỗi ngày |
| Nhớ hay quên | Ghi điều người học chọn; hỏi lại từ quên | Tính lịch từ lần trả lời đầu |
| Lần ôn tới, chuỗi ngày, số phút | Hiện số nhận được | Tính theo giờ Việt Nam |
| Sổ lỗi sai | Hiện, chấm câu trên máy như trong bài | Đưa câu vào và ra khỏi sổ |
| Từ đã lưu | Hiện, gửi lưu hay bỏ lưu | Giữ danh sách, đưa từ vào lịch ôn |
| Gửi lỗi | Giữ, gửi lại với cùng mã | Chống ghi trùng theo mã |

**Gợi ý cách tính lịch cho máy chủ.** App không phụ thuộc cách tính, nên dev đổi được mà không cần bản app mới.

- Thuật toán đề xuất: FSRS, mỗi cặp từ và kỹ năng một lịch. "Nhớ" ứng với mức Good, "Quên" ứng với mức Again. Dùng bộ tham số mặc định, khi có đủ số liệu mới chỉnh. Dev kiểm giấy phép của thư viện trước khi dùng.
- Mức nhắm nhớ 90%, khoảng cách ít nhất 1 ngày, nhiều nhất 365 ngày, xê dịch ngẫu nhiên một ít để từ cùng bài không dồn vào một ngày. Không dùng khoảng cách tính bằng phút; app đã hỏi lại trong lượt.
- **Ngày của kết quả** là ngày Việt Nam của `answeredAt`; **ngày của lượt** là ngày của lần trả lời đầu muộn nhất trong lượt. Kết quả tới muộn vẫn cộng chuỗi ngày và số phút cho ngày của lượt.
- Quên thì kỹ năng đó đến hạn vào ngày kế tiếp ngày của kết quả; ngày đó đã tới hay đã qua thì là đến hạn hôm nay. "Ngày mai" trong các ý dưới hiểu như vậy.
- Từ còn kỹ năng khác quá hạn sau khi đã ôn hôm nay thì kỹ năng đó chuyển sang ngày mai. Hôm sau kỹ năng vừa quên được hỏi trước.
- Chốt bài thì từ mới của bài vào lịch: nghĩa vào ngày hôm sau, cách đọc sau đó một ngày. Lịch viết chỉ tạo khi người học đã làm câu viết chữ của từ đó, để lúc mở thẻ viết không có hàng trăm từ đến hạn cùng lúc. Lưu một từ chưa có lịch thì tạo lịch nghĩa và cách đọc như vậy.
- Trong bài, sai câu hỏi về một từ đã có lịch thì kỹ năng tương ứng đến hạn ngày mai; làm đúng thì không đổi lịch.
- Cùng một từ và kỹ năng có nhiều kết quả trong một ngày thì chỉ kết quả đầu, theo giờ trả lời, được kéo dài lịch; "Quên" ở lần nào cũng đưa về ngày mai. Kết quả của ngày trước ngày ôn mới nhất của cùng từ và kỹ năng thì chỉ lưu lịch sử, không đổi lịch.
- Đồng hồ máy sai: giờ nhận và `sentAt` lệch hơn 5 phút thì máy chủ cộng độ lệch vào `answeredAt` trước khi áp các luật trên; lệch ít hơn thì coi là độ trễ mạng, không cộng. Đồng hồ được chỉnh giữa lúc trả lời và lúc gửi thì không bù được, chấp nhận; kết quả vẫn ở tương lai thì lấy giờ nhận.
- Số phút: 15 giây cho mỗi thẻ hay câu đã trả lời, không tính lần hỏi lại; cộng hết rồi làm tròn lên, đã có thẻ thì ít nhất 1 phút. Dùng cho cả số phút ước chừng và số phút hôm nay. Lượt dừng giữa chừng vẫn cộng phần đã làm, nhưng chỉ lượt đủ mới giữ chuỗi ngày.

### Hợp đồng dữ liệu, bản đầu

Theo cách của [lesson-contract.md](../../research/lesson-contract.md): tên trường là đề xuất, dev góp ý được; trường có thể `null` vẫn phải có mặt; trường lạ thì app bỏ qua. Xác nhận spec xong thì chép phần này sang file đó và sửa ở một chỗ. Bản giả ở `:core:api-fake` chạy bằng đúng các mẫu dưới.

| Lời gọi | Gửi | Nhận | Lát |
| --- | --- | --- | --- |
| `GET review/overview` | `skills` | Mẫu A | 1 |
| `POST review/session` | `source` (`due`, `saved`), `skills` | Mẫu B | 1, `saved` ở lát 3 |
| `POST review/results` | Mẫu C | Mẫu D | 1 |
| `GET saved-words` | `skills` | Mẫu E | 3 |
| `PUT saved-words/{wordId}` | `saved` (`true`, `false`), `skills` | Một phần tử của mẫu E | 3; `lesson` KB-6 dùng chung |
| `GET mistakes` | Không có | Mẫu F | 4 |
| `POST mistakes/session` | `supportedTypes` | Như mẫu B, khác ở dưới | 4 |
| `POST mistakes/results` | Như mẫu C, khác ở dưới | Như mẫu D, khác ở dưới | 4 |

`skills` là các kỹ năng app hỏi: `meaning`, `pinyin`, `writing`. Lát 1 luôn gửi `["meaning", "pinyin"]` cho mọi người; từ lát 5 thêm `writing` khi "Hỏi cách viết" đang bật. Danh sách không bao giờ đổi theo trình đọc màn hình. Mọi số từ và ngày đến hạn đều tính theo danh sách này. Vì vậy lời gọi lấy lộ trình và gửi kết quả bài, hai nơi cũng trả `dueWordCount`, phải nhận thêm `skills`; thiếu thì lộ trình mời "Ôn 12 từ" mà sang đây chỉ có 10.

Kỹ năng hỏi cách đọc có mã `pinyin`, không phải `reading`: ở bài học, `skill` là `reading` nghĩa là đọc hiểu.

**Mẫu A. Trang Ôn tập**

```json
{
  "today": "2027-01-01",
  "dueWordCount": 12,
  "session": {
    "cardCount": 12,
    "estimatedMinutes": 3,
    "countBySkill": { "meaning": 7, "pinyin": 5 }
  },
  "nextReview": { "date": "2027-01-02", "wordCount": 5 },
  "forecast": [
    { "date": "2027-01-02", "wordCount": 5 },
    { "date": "2027-01-03", "wordCount": 0 },
    { "date": "2027-01-04", "wordCount": 4 },
    { "date": "2027-01-05", "wordCount": 0 },
    { "date": "2027-01-06", "wordCount": 8 },
    { "date": "2027-01-07", "wordCount": 0 },
    { "date": "2027-01-08", "wordCount": 2 }
  ],
  "mistakeCount": 8,
  "savedWordCount": 4,
  "featuredLesson": { "lessonId": "hsk1-u02-l03", "lessonNumber": 3, "title": "Đây là cái gì?" }
}
```

- `today` là ngày Việt Nam theo máy chủ. App so với trường này để ghi "ngày mai", thứ hay "Đến hạn hôm nay", không dùng ngày của máy.
- `session` là `null` khi `dueWordCount` là 0. Tổng `countBySkill` bằng `cardCount`; `cardCount` không quá 20 và không quá `dueWordCount`.
- `nextReview` là ngày gần nhất sau hôm nay có từ đến hạn, kể cả phần quá hạn chuyển sang ngày mai của từ đã ôn hôm nay; `null` khi lịch ôn không có từ nào sau hôm nay. `dueWordCount` là 0 và `nextReview` là `null` thì app hiểu là chưa có từ để ôn.
- `forecast` có đúng bảy ngày từ ngày mai, tính theo lịch hiện có, chưa kể các từ sẽ ôn hôm nay.
- `featuredLesson` là bài nổi bật của lộ trình (spec `path`, mục 3), `null` khi không còn bài học được. Bài này luôn đã mở. Khác `nextLesson` ở kết quả bài, là bài đứng sau bài vừa học.

**Mẫu B. Một lượt ôn.** Dùng lại `words` và khung câu hỏi của bài học, dạng `flashcard`. Mẫu rút gọn còn hai thẻ:

```json
{
  "schemaVersion": 1,
  "words": [
    {
      "id": "w_dongxi",
      "hanzi": "东西",
      "syllables": [
        { "hanzi": "东", "pinyin": "dōng", "initial": "d", "final": "ong", "tone": 1 },
        { "hanzi": "西", "pinyin": "xi", "initial": "x", "final": "i", "tone": 5 }
      ],
      "meaning": "đồ vật",
      "sinoVietnamese": { "reading": "đông tây", "note": null, "sameMeaning": false },
      "audio": "audio/w_dongxi.b2c3d4e5.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_xuesheng",
      "hanzi": "学生",
      "syllables": [
        { "hanzi": "学", "pinyin": "xué", "initial": "x", "final": "üe", "tone": 2 },
        { "hanzi": "生", "pinyin": "sheng", "initial": "sh", "final": "eng", "tone": 5 }
      ],
      "meaning": "học sinh, sinh viên",
      "sinoVietnamese": { "reading": "học sinh", "note": null, "sameMeaning": true },
      "audio": "audio/w_xuesheng.c3d4e5f6.m4a",
      "hskLevel": 1
    }
  ],
  "exercises": [
    {
      "id": "c01",
      "type": "flashcard",
      "wordIds": ["w_dongxi"],
      "payload": {
        "skill": "meaning",
        "front": ["hanzi"],
        "back": ["pinyin", "hanzi", "audio", "meaning", "sinoVietnamese"]
      }
    },
    {
      "id": "c02",
      "type": "flashcard",
      "wordIds": ["w_xuesheng"],
      "payload": {
        "skill": "pinyin",
        "front": ["hanzi"],
        "back": ["pinyin", "hanzi", "meaning", "audio"]
      }
    }
  ]
}
```

- Mỗi thẻ đúng một từ; thứ tự trong `exercises` là thứ tự hỏi. Không có `sections`, `passScore` hay điểm. Bỏ "kèm lý do ôn" của hợp đồng, mục 6: không màn nào dùng.
- Chữ có nhiều cách đọc thì `front` của thẻ `pinyin` thêm `meaning`, của thẻ `meaning` thêm `pinyin`. `front` không được có phần làm lộ đáp án: thẻ `meaning` không có `meaning`, `sinoVietnamese`, `audio`; thẻ `pinyin` không có `pinyin`, `audio`, `sinoVietnamese`; thẻ `writing` không có `hanzi`. Trái điều này là `invalid_content`.
- Lời gọi này không đổi gì ở máy chủ, gọi lại bao nhiêu lần cũng được. Không có từ nào thì `words` và `exercises` rỗng, không phải lỗi.

**Mẫu C. Gửi kết quả** của lượt hai thẻ trên: 东西 nhớ ngay, 学生 quên.

```json
{
  "sessionId": "0c9f6b1e-5a52-4b0e-9a53-6f1f0f7a2d10",
  "source": "due",
  "skills": ["meaning", "pinyin"],
  "cardCount": 2,
  "sentAt": "2027-01-01T08:15:45Z",
  "results": [
    {
      "attemptId": "1a7e0c52-8c1b-4f5e-9a0d-2b3c4d5e6f70",
      "wordId": "w_dongxi",
      "skill": "meaning",
      "outcome": "correct",
      "hintUsed": false,
      "selfOverride": false,
      "answeredAt": "2027-01-01T08:15:30Z"
    },
    {
      "attemptId": "2b8f1d63-9d2c-4a6f-8b1e-3c4d5e6f7081",
      "wordId": "w_xuesheng",
      "skill": "pinyin",
      "outcome": "wrong",
      "hintUsed": false,
      "selfOverride": false,
      "answeredAt": "2027-01-01T08:15:44Z"
    }
  ],
  "omitted": []
}
```

- `sessionId` và `attemptId` do app tạo, gửi lại thì giữ nguyên; `sentAt` là giờ của máy lúc gọi, mỗi lần gửi ghi lại. Máy chủ không cần nhớ đã phát lượt nào.
- App gửi một lần: khi mọi thẻ có lần trả lời đầu, hay khi dừng. Mỗi thẻ nhiều nhất một kết quả, nên không có `tryNumber`; phần hỏi lại không gửi.
- `cardCount` là số thẻ app đưa ra hỏi, đã trừ `omitted`. Lượt đủ khi số thẻ đã có kết quả, kể cả kết quả bị `rejected`, bằng `cardCount`, và ít nhất một kết quả được ghi. `cardCount` bằng 0 không bao giờ là lượt đủ.
- `omitted`: `{ "wordId", "skill", "reason" }`, `reason` là `unsupported_type`, `invalid_content`, `asset_unavailable`, `rejected` như bài học, hoặc `learner_skipped` (bấm "Bỏ qua thẻ này"). Với mọi lý do, máy chủ dời từ đang đến hạn hay quá hạn sang ngày mai và không đổi lịch nhớ; từ chưa đến hạn thì giữ nguyên hạn. Làm vậy để từ hỏng không đến hạn mãi; `invalid_content` thì ghi thêm lỗi nội dung.
- Không thẻ nào đọc được, hay thoát hoặc bỏ qua hết khi chưa trả lời thẻ nào mà có `omitted`, thì app gửi ngay `results` rỗng kèm `omitted`. Lúc thoát mà gửi lỗi thì bỏ, không báo người học.

**Mẫu D. Trả lời**

```json
{
  "sessionId": "0c9f6b1e-5a52-4b0e-9a53-6f1f0f7a2d10",
  "attempts": [
    { "attemptId": "1a7e0c52-8c1b-4f5e-9a0d-2b3c4d5e6f70", "status": "recorded" },
    { "attemptId": "2b8f1d63-9d2c-4a6f-8b1e-3c4d5e6f7081", "status": "recorded" }
  ],
  "reviewResult": {
    "today": "2027-01-01",
    "countedToday": true,
    "streakDays": 6,
    "minutesToday": 12,
    "dailyGoalMinutes": 10,
    "dueWordCount": 0,
    "nextSessionCardCount": 0,
    "nextReview": { "date": "2027-01-02", "wordCount": 5 },
    "featuredLesson": { "lessonId": "hsk1-u02-l03", "lessonNumber": 3, "title": "Đây là cái gì?" }
  }
}
```

- `status` là `recorded`, `duplicate` hay `rejected` kèm `errorCode`, xử lý theo ADR-1001, mục 8. Cả lời gọi bị từ chối thì app gửi lại từng kết quả, mỗi lời gọi vẫn kèm `cardCount` và `omitted` của cả lượt; máy chủ gộp theo `sessionId`, lấy `cardCount` và `omitted` của lời gọi mới nhất. Kết quả nào làm cả lời gọi bị 400 thì các lời gọi sau đưa thẻ đó vào `omitted` với lý do `rejected` và giảm `cardCount` một; không còn kết quả nào thì gửi `results` rỗng (như hợp đồng, mục 5).
- `reviewResult` luôn có mặt. `countedToday` chỉ là `true` khi lượt đủ và ngày của lượt là `today`; `false` thì app không hiện dòng chuỗi ngày.
- `nextSessionCardCount` là số từ của lượt kế tiếp, cho nút "Ôn tiếp 20 từ".
- Từ trả lời `wrong` trong ngày `today` phải nằm trong `nextReview` của ngày mai; màn kết quả nói với người học điều này. Trả lời `wrong` từ ngày trước thì từ nằm trong `dueWordCount`, trừ khi đã có kết quả mới hơn.

**Mẫu E. Từ đã lưu**

```json
{
  "today": "2027-01-01",
  "savedWords": [
    { "wordId": "w_dongxi", "saved": true, "nextReviewDate": "2027-01-04" }
  ],
  "words": []
}
```

- `words` có đủ dữ liệu của mọi `wordId`, cùng dạng mẫu B; ở đây để rỗng cho gọn, bản giả phải có đủ. Thứ tự là mới lưu trước. Bản 1 trả hết một lần, không chia trang.
- `nextReviewDate` là ngày ôn tới của từ theo `skills` và theo đúng định nghĩa từ đến hạn ở mục 3: bằng `today` hay đã qua là đến hạn và có trong `dueWordCount`; từ đã ôn hôm nay thì sớm nhất là ngày mai; `null` là không có trong lịch. App gửi lần lượt từng lời gọi `PUT` của một từ, để lần bấm cuối thắng. `PUT` gọi lại nhiều lần ra một kết quả, trả về phần tử đó với `saved` và `nextReviewDate` mới. Bỏ lưu từ chưa học trong bài nào thì lịch ngừng, không xóa, để lưu lại thì dùng tiếp.
- Lời gọi lấy bài học cần thêm `savedWordIds`, để bảng nghĩa biết từ nào đã lưu từ trước.

**Mẫu F. Sổ lỗi sai**

```json
{
  "mistakes": [
    {
      "mistakeId": "m_01",
      "group": "reading",
      "type": "choose_meaning",
      "title": "东西",
      "hskLevel": 1,
      "unitNumber": 2,
      "lessonNumber": 3,
      "correctDays": 0
    }
  ]
}
```

- `group`: `reading` (đọc hiểu), `listening`, `pinyin`, `writing`, `speaking`. `title` do máy chủ soạn và không lộ đáp án, ví dụ "Chữ có nghĩa “tốt”". `correctDays` là 0 hay 1.
- Câu sai từ bài thi vượt chặng: `lessonNumber` là `null`, `unitNumber` là số của chặng đã thi; dòng ghi "bài thi chặng 1" ở chỗ "chặng 2, bài 3". Bản giả có ít nhất một câu như vậy.
- Câu vào sổ khi lần trả lời đầu trong bài hay bài thi vượt là `wrong`. Cùng một câu sai nhiều lần chỉ có một dòng. Nhóm `speaking` chỉ có câu `skipped`; câu `self_checked` hay chấm chưa đạt không vào sổ. Câu nói làm bù trong bài, gửi bổ sung theo hợp đồng, mục 8.2, cũng rời sổ.
- `mistakes/session` chỉ trả câu thuộc `supportedTypes`, nhiều nhất 20. `exercises` là câu gốc với `id` mới, không trùng trong lượt, và thêm `mistakeId`; `words` có đủ từ của các câu.
- `mistakes/results` thay `wordId` và `skill` bằng `mistakeId`, không có `source`, `skills`; `omitted` cũng theo `mistakeId`, câu bị bỏ vẫn ở trong sổ và xếp như vừa luyện. Trả lời có `mistakeCount` và `removedCount` thay cho `dueWordCount`, `nextSessionCardCount` và `nextReview`; luyện đủ lượt cũng giữ chuỗi ngày.

**Lỗi**

| Tình huống | Máy chủ trả | App làm |
| --- | --- | --- |
| Từ đã bị gỡ khỏi nội dung | `rejected`, `unknown_word` | Ghi log, xóa kết quả đó khỏi hàng chờ |
| Câu sai đã rời sổ từ máy khác | `rejected`, `unknown_mistake` | Như trên |
| Bỏ lưu một từ không còn | 404, `unknown_word` | Dấu lưu trở về như cũ, ghi log |
| `source` hay `skills` lạ | 400, `invalid_request` | Màn lỗi kèm nút thử lại |
| 401, 429, 5xx, không kết nối được | Theo ADR-1001, mục 7 | Theo ADR-1001, mục 7 |

**Bản giả phải dựng được:** 12 từ đến hạn; 45 từ đến hạn; không có từ đến hạn; người mới chưa có từ nào; lượt rỗng; một thẻ hỏng; cả lượt toàn thẻ hỏng, báo xong thì lượt sau có thẻ lành; kết quả trả lời trước nửa đêm gửi sau nửa đêm; từ không có tiếng và từ có tiếng nhưng tải lỗi; chữ có nhiều cách đọc; lỗi ở từng lời gọi; gửi lỗi rồi gửi lại được; gửi trùng; một kết quả bị từ chối. Ôn xong thì số từ đến hạn phải giảm theo; lộ trình và phần ôn của bản giả dùng chung một số đếm.

## 7. File tĩnh trên R2

| Nhóm file | Dung lượng ước tính | Khi nào tải | Khi không tải được |
| --- | --- | --- | --- |
| Tiếng của từ, chung với bài học | Khoảng 0,5 MB cho 20 từ (ước lượng, chưa đo); phần lớn đã có trên máy từ lúc học | Lúc mở lượt, không chờ tải xong mới cho ôn | Vẫn ôn được, theo KB-7 |
| Nét chữ của thẻ viết (ADR-1007), từ lát 5 | Vài KB mỗi chữ | Lúc mở lượt có thẻ viết | Thử lại hay bỏ qua thẻ đó (KB-12) |
| File của câu sai | Như bài học | Lúc mở lượt luyện lại | Như câu trong bài: thử lại rồi bỏ qua |

## 8. Cờ tính năng

| Tên cờ | Mặc định | Ý nghĩa |
| --- | --- | --- |
| `feature_review_enabled` | tắt | Bật để mở tab Ôn tập. Bản staging bật sẵn |

App không có khóa Remote Config khác. Các số sau do máy chủ giữ và đổi được từ xa, app chỉ hiện theo câu trả lời:

| Tham số ở máy chủ | Mức đầu đề xuất |
| --- | --- |
| Số từ nhiều nhất mỗi lượt, số câu nhiều nhất mỗi lượt luyện lại | 20 |
| Mức nhắm nhớ | 90% |
| Khoảng cách dài nhất giữa hai lần ôn | 365 ngày |
| Số giây tính cho mỗi thẻ | 15 |
| Số ngày làm đúng để câu rời sổ lỗi sai | 2. Đổi số này thì phải đổi cả lời trên màn |

## 9. Câu hỏi còn mở

Câu hỏi nằm ở cuối mục, sau phần AI đề xuất chốt.

### Việc AI đề xuất chốt

| Việc | Quyết định | Lý do |
| --- | --- | --- |
| Kết quả gửi khi nào | Một lần khi mọi thẻ có lần trả lời đầu hay khi dừng; phần hỏi lại không gửi | Lật thẻ không phải chờ mạng; app bị đóng lúc hỏi lại không mất lượt; cùng cách với bài học nên dùng lại hàng chờ |
| Dừng giữa lượt | Giữ các thẻ đã trả lời, không giữ chỗ dở | Từ chưa hỏi vẫn đến hạn, lượt sau tự có lại |
| Chuỗi ngày | Chỉ lượt đủ mới tính; lượt một từ cũng tính. Luyện câu sai đủ một lượt cũng tính | Theo đề xuất, mục 7: xong một lượt ôn là giữ được chuỗi. Phần câu sai là thêm mới: cũng là ôn bài cũ |
| Hộp "Dừng ôn?" và chuỗi ngày | Không nhắc chuỗi ngày | Người vừa học xong bài sẽ tưởng hôm nay chưa được tính |
| Biểu đồ bảy ngày | Giữ ở lát 1 | Mẫu A trả sẵn bảy số, app chỉ vẽ; lùi lại thì phải hoãn cả ảnh so `ReviewScreen_empty`. Dev không trả được `forecast` thì lùi |
| Trình đọc màn hình | Cùng thẻ, cùng dữ liệu gửi đi với mọi người; thẻ viết có nút bỏ qua và cài đặt chung | Thẻ cách đọc vẫn dùng được khi đề đọc bằng nghĩa; không lộ ai dùng trình đọc |
| Nhiều từ đến hạn sau khi nghỉ lâu | Mỗi lượt 20 từ, xong thì mời ôn tiếp, không ép | Lượt dài dễ bỏ giữa chừng; mức 20 là đầu trên của đề xuất |
| Kỹ năng app chưa làm được | App khai kỹ năng, máy chủ chỉ đếm và trả theo đó | Không bao giờ mời ôn số từ nhiều hơn số ôn được |
| Giọng mẫu | Thẻ cách đọc tự phát khi lật, thẻ nghĩa thì không | Lời trên thẻ cách đọc nói lật để nghe mẫu |
| Hai mức Quên và Nhớ | Giữ hai mức, không có nút hoàn tác | Theo đề xuất; chấm nhầm "Quên" thì mai gặp lại, chấm nhầm "Nhớ" thì lần sau sửa |
| Hàng chờ chưa gửi được | Ẩn nút "Ôn" tới khi gửi xong | Số từ đến hạn lúc đó đã cũ, ôn nữa là ôn lại từ vừa ôn |
| Ôn sớm từ đã lưu | "Nhớ" không đổi lịch, "Quên" đưa về ngày mai | Bấm ôn nhiều lần liền không đẩy từ đi quá xa |
| Câu nói trong sổ | Chỉ câu đã bỏ qua, nói một lần là rời sổ | Bỏ qua không phải là sai, và câu nói tốn lượt chấm |
| Gói hết hạn | Từ và câu sai của HSK 2 vẫn ôn được | Ôn tập miễn phí, và đây là phần người học đã học |

### Thứ tự làm đề xuất

Mỗi lát chạy được trên bản staging với dữ liệu giả. Lát 1 là một lượt ôn trọn vẹn, không cần nét chữ, sổ lỗi sai hay từ đã lưu.

| Lát | Nội dung | Kịch bản | Cần có trước |
| --- | --- | --- | --- |
| 1 | Trang Ôn tập, lượt ôn hai loại thẻ nghĩa và cách đọc, hỏi lại từ quên, kết quả, gửi lên máy chủ giả. Gửi lỗi thì giữ trong lúc app còn mở, có "Gửi lại" | KB-1 tới KB-8 (trừ "Gửi lại" của bài tiếp ở KB-2), KB-9 và KB-11 (trừ phần đóng app), KB-10 (trừ hai ý của bài tiếp ở KB-2) | Khung bốn tab (T-020), loa khi thiếu tiếng (T-021), `lesson` lát 1 |
| 2 | Giữ kết quả trên máy, tự gửi lại; "Gửi lại" của bài tiếp và hỏi học tiếp hay làm lại khi bài đang dở, ở mọi màn có nút của bài tiếp (T-067) | Phần còn lại của KB-2, KB-9, KB-10, KB-11 | `review` lát 1, `path` lát 2 (T-023), `lesson` lát 2 (T-027) |
| 3 | Từ đã lưu | KB-15, KB-16 | `review` lát 1. Dùng thật thì cần `lesson` lát 5 để lưu được từ |
| 4 | Sổ lỗi sai, luyện lại các dạng chọn, ghép, xếp, gõ đã có | KB-13, KB-14 (trừ câu nói, câu viết) | `review` lát 1; dạng bài có tới đâu luyện được tới đó |
| 5 | Thẻ viết chữ | KB-12 | `review` lát 1, `lesson` lát 10 (T-035) và spec luyện viết |
| 6 | Luyện lại câu nói và câu viết trong sổ | Phần còn lại của KB-14 | `review` lát 4; `lesson` lát 7 và 8 cho câu nói, lát 10 cho câu viết |

KB-17, KB-18 áp cho mọi lát có giao diện. Lát 2, 3, 4, 5 làm song song được. Lối vào chưa có màn thì không hiện trên trang, không dẫn tới màn "Sắp có".

Lát 1 tách ticket: a. model, đọc JSON và bản giả; b. thêm `skills` vào lời gọi lấy lộ trình và gửi kết quả bài đã có, bản giả dùng chung số đếm; c. phần xử lý lượt ôn; d. trang Ôn tập; e. thẻ và hai mặt; f. màn kết quả. Ticket b là một ticket riêng và phải xong trước T-024. Xong lát 1 thì làm được thẻ từ đến hạn trên lộ trình (`path` lát 3, T-024), gồm cả hai tiêu chí về lộ trình ở KB-1.

Mở cho người dùng thật được sau lát 1 tới 4; lát 5 và 6 không chặn. Điều kiện về giọng thật và nội dung đã duyệt theo spec `lesson`, mục 9.

### Phụ thuộc

- ADR-1001, ADR-1003, ADR-1006, ADR-1007: đã `accepted` ngày 2027-01-01 (ADR-1008).
- Spec `path`, `lesson` và hợp đồng dữ liệu cần thêm `skills` ở lời gọi lấy lộ trình và gửi kết quả bài, `savedWordIds` ở bài học. Cập nhật hợp đồng sau khi spec này được xác nhận; code của `skills` ở ticket b của lát 1.
- ADR-1003 nói cần dọn tài khoản khách bỏ hoang nhưng chưa ghi sau bao lâu. AI đề xuất 12 tháng kể từ lần dùng cuối, dev đặt ở máy chủ. Phải có con số này trước khi mở cho người dùng thật (câu hỏi 5).

### Câu hỏi

1. **Máy chủ có nhận tám lời gọi và phần thêm ở mục 6 không?**
   - Đề xuất của AI: có. Không lời gọi nào có sẵn trả đủ số từ theo kỹ năng, lần ôn tới và bảy ngày tới mà thiết kế cần. App làm trước với dữ liệu giả; dev làm khác thì sửa hợp đồng rồi sửa spec.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, với hợp đồng đã sửa sau rà soát (luật ngày của kết quả, báo thẻ hỏng, `today`, `sentAt`, không gửi phần hỏi lại).
2. **Dùng FSRS hay một bảng khoảng cách cố định?**
   - Đề xuất của AI: FSRS, tham số mặc định. Nó hợp với hai mức Quên và Nhớ, và chỉnh được theo số liệu thật sau này. Dev muốn làm nhanh thì dùng tạm bảng 1, 3, 7, 16, 35, 80 ngày, quên thì về đầu; app không phải đổi.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, FSRS; bảng cố định là phương án tạm.
3. **Lượt ôn mấy từ?**
   - Đề xuất của AI: nhiều nhất 20, khoảng 5 phút, bằng nửa mục tiêu ngày mặc định. Xem `review_exited` sau bốn tuần rồi chỉnh ở máy chủ.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, nhiều nhất 20 từ.
4. **(Đụng dữ liệu cá nhân) Làm sao để máy chủ không đoán được ai dùng trình đọc màn hình?**
   - Đề xuất của AI: `skills` không đổi theo trình đọc; lát 1 luôn khai nghĩa và cách đọc cho mọi người, thẻ cách đọc đọc đề bằng nghĩa (KB-18). Thẻ viết ở lát 5 có cài đặt chung "Hỏi cách viết" và nút "Bỏ qua thẻ này" cho mọi người, gửi lý do chung `learner_skipped`.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất này, thay đề xuất đầu là chỉ khai kỹ năng nghĩa khi trình đọc bật. Đã báo dev, không chờ trả lời.
5. **(Đụng dữ liệu cá nhân) Máy chủ giữ lịch sử từng lần trả lời bao lâu?**
   - Đề xuất của AI: giữ tới khi người học xóa tài khoản hay dữ liệu khách, vì FSRS chỉnh tham số từ lịch sử này; khách bỏ hoang thì xóa cùng tài khoản khách theo ADR-1003. Không gửi thời gian nghĩ của từng thẻ. Nêu trong chính sách riêng tư và Data safety.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, gồm hạn xóa của khách bỏ hoang. Đã báo dev, không chờ trả lời.
6. **Có ghi năm sự kiện phân tích ở mục 6 không?**
   - Đề xuất của AI: có. Chúng chỉ có số lượng và nguồn của lượt, không có từ hay câu nào, và trả lời được câu hỏi về độ dài lượt ôn.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, thêm `review_due_viewed` để có mẫu số.
7. **Thẻ viết của từ nhiều chữ: viết cả từ hay chỉ một chữ?**
   - Đề xuất của AI: viết lần lượt cả từ trong một thẻ, vì lịch tính theo từ. Chốt lại khi có spec luyện viết; không chặn lát 1 tới 4.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, chốt lại ở spec luyện viết.

## 10. Lịch sử

| Ngày | Người | Nội dung |
| --- | --- | --- |
| 2027-01-02 | AI | Tạo bản đầu từ yêu cầu, đề xuất đã duyệt, hợp đồng dữ liệu và 14 màn thiết kế |
| 2027-01-02 | AI theo ADR-1008 | Sửa sau rà soát độc lập (3 điểm chặn, 15 điểm nên sửa): lượt toàn thẻ hỏng, luật ngày khi qua nửa đêm hay gửi muộn, trình đọc màn hình dùng chung thẻ với mọi người, gửi trước phần hỏi lại; trả lời bảy câu hỏi mở. Đã rà lại phần đã đổi |
| 2027-01-02 | AI theo ADR-1008 | Chuyển `confirmed` sau ba lượt rà soát độc lập, không còn điểm chặn |
| 2027-01-02 | AI theo ADR-1008 | Sửa nhỏ khi tách ticket, giữ `confirmed`: lời lúc không còn từ đã lưu (KB-15), câu sai từ bài thi vượt chặng (KB-13, mẫu F), nút ở màn luyện xong (KB-14), thiết kế đã có trong repo với 4 màn tối |
| 2027-01-02 | AI theo ADR-1008 | Bảng lát: "Gửi lại" của bài tiếp và lời hỏi khi bài đang dở ở KB-2 chuyển từ lát 1 sang lát 2 (T-067), vì cần T-023 và T-027; giữ `confirmed` |
