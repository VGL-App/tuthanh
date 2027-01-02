---
feature: path
status: confirmed            # draft | confirmed | changed
owner: Nhật
product_owner: Nhật
requests:
  - requests/2027-01-01-lo-trinh.md
design: design/README.md     # chưa có trong repo, xem mục 4
created: 2027-01-01
confirmed: 2027-01-01
---

# SPEC: LỘ TRÌNH VÀ THI VƯỢT CHẶNG

<!--
Nguồn: docs/research/proposal.md (mục 5, 6, 7, 7.1, 9, 12), docs/research/lesson-contract.md, ADR-1001.
Đi cùng spec lesson: lộ trình mở bài, bài thi vượt dùng chung cách làm câu hỏi với bài học.
Tên dạng `PathScreen_default` trong kịch bản là tên màn trong thiết kế.
-->

## 1. Mục tiêu

- **Người dùng được gì:** mở app là biết hôm nay học bài nào và vào học bằng một chạm. Bài nào đang khóa thì biết vì sao và làm gì để mở. Ai đã biết một phần thì thi để bỏ qua, không phải học lại.
- **Vì sao làm bây giờ:** đây là trang đầu của app, mọi bài học đi qua nó. Các app mẫu bị chê vì khóa bài không rõ lý do, bắt học lại phần đã biết và thu phí sớm.
- **Đo kết quả bằng gì:** tỷ lệ người mới học xong bài 5, tỷ lệ quay lại ngày thứ 7, tỷ lệ vượt được chặng trong số người làm bài thi vượt. Chưa có số liệu để đặt mức; đặt mức sau bốn tuần đầu phát hành.

## 2. Phạm vi

**Trong phạm vi:**

- Trang Học: khóa, chặng, bài, bài tiếp theo, chuỗi ngày, mục tiêu hôm nay, thẻ báo từ đến hạn ôn.
- Ba lý do khóa bài, mỗi lý do có lời giải thích và lối đi tiếp: chưa xong bài trước, điểm bài trước chưa đủ, cần gói trả phí.
- Bài thi vượt chặng: giới thiệu, làm bài, qua, chưa qua.
- Nội dung bản 1: HSK 1 miễn phí trọn bộ, HSK 2 trong gói trả phí. Mọi nhãn ghi rõ "HSK 3.0".

**Ngoài phạm vi lần này:**

- Cách làm từng dạng câu hỏi, chấm phát âm, màn kết quả bài: spec `lesson`.
- Chọn mục tiêu ngày và kiểm tra đầu vào (mở đầu), phiên ôn tập, màn gói trả phí, đăng nhập: feature khác. Spec này chỉ dẫn tới chúng.
- Khóa từ HSK 3, bảng xếp hạng, học không cần mạng, thiết kế riêng cho máy gập.

## 3. Kịch bản sử dụng

Ví dụ trong các kịch bản lấy từ nội dung mẫu: chặng 2 "Hỏi và trả lời" có 5 bài, người học đã xong bài 1 và 2, đang dở bài 3 "Đây là cái gì?".

**Cách gọi dùng trong mọi kịch bản:**

- **Chặng đang học** tính riêng cho từng khóa: là chặng đầu tiên chưa xong và chưa vượt của khóa đó.
- **Bài cần học tiếp** cũng tính riêng cho từng khóa: là bài đầu tiên đã mở mà chưa đạt trong chặng đang học.
- **Bài nổi bật** chỉ có một trên cả trang: là bài cần học tiếp của khóa vừa học gần nhất. Khóa đó không còn bài học được (đã xong hết, hay cần gói mà gói đã hết hạn) thì lấy của khóa kia. Cả hai khóa đều không còn thì hiện thẻ mời gói; người đang có gói thì thẻ nói đã học hết bài hiện có.
- **Số phút còn lại** của bài đang dở = số phút ước chừng của bài × số câu chưa xong ÷ tổng số câu, làm tròn lên, ít nhất 1 phút. Tính từ chỗ dở lưu trên máy này.

Máy chủ cho biết chặng đang học, bài cần học tiếp và khóa vừa học gần nhất; app không tự suy ra.

### Nhóm A. Trang học

### KB-1. Mở trang học và thấy bài tiếp theo

Người học mở app mỗi ngày, muốn học tiếp ngay. Màn: `PathScreen_loading`, `PathScreen_default`.

Tiêu chí chấp nhận:

- [ ] Khi lộ trình đang tải thì thấy khung chờ đúng bố cục của trang, bốn tab Học, Ôn tập, Luyện, Tôi vẫn bấm được (`PathScreen_loading`).
- [ ] Khi tải xong thì thấy số ngày của chuỗi, "Hôm nay 6/10 phút" kèm thanh tiến độ, tên khóa "HSK 1 (HSK 3.0)", số và tên chặng, số bài đã xong "2/5 bài" (`PathScreen_default`).
- [ ] Khi tải xong thì trang tự cuộn tới bài nổi bật; bài này nằm trong thẻ lớn và là bài duy nhất có nút.
- [ ] Khi có nhiều điều cùng đúng với bài nổi bật thì nút theo điều đứng trước: kết quả chưa gửi được thì "Gửi lại", đang dở thì "Học tiếp" kèm số phút còn lại, đã học mà chưa đạt thì "Học lại" kèm "Được 69%, cần 80%", còn lại là "Học".
- [ ] Khi khóa kia cũng có bài học được thì cuộn tới khóa đó và chạm dòng bài để vào; dòng bài này không có nút.
- [ ] Khi vừa học một bài của khóa kia thì lần sau mở trang, bài nổi bật là bài của khóa đó.
- [ ] Khi xem một bài trong danh sách thì thấy chữ Hán chính, pinyin, tên bài tiếng Việt và trạng thái: "Đã xong", số phút, hoặc điều kiện để mở.
- [ ] Khi một bài đã làm nhưng chưa đạt thì bài đó không được tính vào số bài đã xong của chặng.
- [ ] Khi đã học quá mục tiêu ngày thì số phút vẫn tăng (ví dụ "12/10 phút") và thanh tiến độ đầy.
- [ ] Khi một bài còn bỏ dở thì số phút của nó chưa tính vào hôm nay; học xong bài thì số phút của cả bài được cộng vào ngày học xong.

Trường hợp đặc biệt:

- [ ] Khi người mới vào lần đầu thì thấy chuỗi 0 ngày, 0 phút, và bài nổi bật là bài được xếp ở phần mở đầu.
- [ ] Khi người mới được xếp vào chặng 3 thì chặng 1 và 2 ghi "Đã vượt" như vượt bằng thi, mọi bài trong đó mở.
- [ ] Khi gói hết hạn lúc đang học HSK 2 mà HSK 1 còn bài thì bài nổi bật chuyển về HSK 1; HSK 1 cũng đã xong thì hiện thẻ mời gói.
- [ ] Khi chưa có gói mà đã xong hết HSK 1 thì thẻ nổi bật nói đã xong HSK 1, mời xem gói HSK 2 bằng nút "Xem gói", kèm một lối phụ "Ôn tập". Không có bảng mời mua nào tự hiện.
- [ ] Khi cuộn qua hết chặng cuối của HSK 1 thì thấy tiếp các chặng của HSK 2, tên khóa ghi "HSK 2 (HSK 3.0)".
- [ ] Khi có gói và đã xong mọi bài hiện có thì trang nói đã học hết bài hiện có và có lối sang Ôn tập.
- [ ] Khi mất mạng thì thông báo mất mạng chung của app hiện lên; có mạng lại thì trang tự tải tiếp.

### KB-2. Được nhắc ôn từ đến hạn

Màn: `PathScreen_review-due`.

Tiêu chí chấp nhận:

- [ ] Khi có từ đến hạn ôn thì trên đầu lộ trình có thẻ ghi số từ, ví dụ "12 từ đến hạn ôn", kèm nút "Ôn".
- [ ] Khi bấm "Ôn" thì vào phần ôn tập.
- [ ] Khi có thẻ này thì bài nổi bật vẫn học được ngay, không bắt ôn trước.
- [ ] Khi không còn từ nào đến hạn thì thẻ không hiện và không để lại khoảng trống.

### KB-3. Vào bài và quay về lộ trình

Tiêu chí chấp nhận:

- [ ] Khi bấm "Học", "Học tiếp" hay "Học lại" của bài nổi bật thì vào thẳng bài, không qua màn nào khác. "Học tiếp" vào đúng câu đang dở, không hỏi lại.
- [ ] Khi chạm một dòng bài đang dở, hay vào bài đang dở từ một bảng, thì app hỏi học tiếp hay làm lại từ đầu (spec `lesson`, KB-5).
- [ ] Khi chạm một bài đã xong thì học lại được từ đầu; điểm cao nhất được giữ.
- [ ] Khi học xong và quay về thì lộ trình cập nhật: số bài đã xong, bài mới mở, chuỗi ngày, số phút hôm nay.
- [ ] Khi thoát giữa bài và quay về thì bài đó ghi "Học tiếp" kèm số phút còn lại.

Trường hợp đặc biệt:

- [ ] Khi quay về mà chưa cập nhật được thì lộ trình cũ vẫn hiện kèm một dòng báo và nút thử lại, không thay cả trang bằng màn lỗi.
- [ ] Khi kết quả của bài nổi bật chưa gửi được thì bài sau vẫn khóa, dòng trạng thái ghi "Chưa gửi được kết quả" và nút chính của thẻ là "Gửi lại". Muốn học lại ngay thì chạm dòng bài.
- [ ] Khi kết quả chưa gửi được là của bài khác hay của bài thi vượt thì đầu trang có một dòng nêu tên bài hay chặng đó kèm chữ "Gửi lại" chạm được; nút chính của bài nổi bật không đổi.
- [ ] Khi gửi lại được thì dòng báo mất đi và lộ trình cập nhật như học xong bình thường.

### KB-4. Chạm bài khóa vì chưa xong bài trước

Màn: `PathScreen_locked-previous`.

Tiêu chí chấp nhận:

- [ ] Khi chạm bài 4 lúc chưa xong bài 3 thì hiện bảng "Bài 4 chưa mở", nói cần học xong bài 3 và nêu tên bài 3.
- [ ] Khi bấm "Học bài 3" trong bảng thì vào bài 3.
- [ ] Khi bấm "Thi vượt chặng" trong bảng thì tới màn giới thiệu bài thi của chặng này (KB-8).
- [ ] Khi chạm ra ngoài bảng hay bấm nút quay lại của máy thì bảng đóng, lộ trình giữ nguyên vị trí.

Trường hợp đặc biệt:

- [ ] Khi chạm bài 5, tức là còn nhiều bài ở giữa chưa học, thì bảng nói bài 5 mở sau khi xong bài 4, còn nút đưa tới bài đang học được là bài 3.

### KB-5. Chạm bài khóa vì điểm bài trước chưa đủ

Màn: `PathScreen_locked-score`.

Tiêu chí chấp nhận:

- [ ] Khi bài 3 đạt 69% mà cần 80% thì bài 4 ghi "Cần 80% ở bài 3" ngay trên lộ trình.
- [ ] Khi chạm bài 4 thì bảng hiện điểm của người học và ngưỡng cạnh nhau: "Bạn được 69%", "Cần 80%".
- [ ] Khi bấm "Học lại bài 3" thì vào bài 3 từ đầu; bài 3 đang dở thì app hỏi như ở KB-3. Bấm "Để sau" thì đóng bảng.
- [ ] Khi ngưỡng của bài khác 80% thì mọi chỗ ghi đúng ngưỡng của bài đó.

### KB-6. Chạm bài cần gói trả phí

Màn: `PathScreen_locked-premium`.

Tiêu chí chấp nhận:

- [ ] Khi chưa có gói thì mọi bài HSK 2 ghi "Có trong gói trả phí" từ trước khi chạm.
- [ ] Khi chạm một bài HSK 2 thì bảng nói gói có gì (mọi bài HSK 2, viết chữ của HSK 2, số lượt chấm phát âm mỗi ngày so với bản miễn phí) và nói rõ HSK 1, ôn tập, pinyin vẫn miễn phí.
- [ ] Khi bấm "Xem gói" thì tới màn gói; mua xong thì về lộ trình, trang đứng ở đúng bài vừa chạm. Bấm "Để sau" thì đóng bảng.
- [ ] Khi vừa có gói thì bài đầu của HSK 2 mở ngay dù chưa xong HSK 1; các bài sau trong HSK 2 mở lần lượt.
- [ ] Khi vừa có gói mà chưa học bài HSK 2 nào thì bài nổi bật vẫn ở HSK 1, nếu HSK 1 còn bài; bài đầu HSK 2 vào bằng cách chạm dòng bài. Học xong một bài HSK 2 thì bài nổi bật chuyển sang HSK 2.
- [ ] Khi đang ở HSK 1 thì không có bảng mời mua nào tự hiện. Xong hết HSK 1 thì lời mời nằm ở thẻ nổi bật (KB-1).

Trường hợp đặc biệt:

- [ ] Khi chưa lấy được giá từ Google Play thì bảng bỏ dòng giá, các phần khác vẫn đủ.
- [ ] Khi gói hết hạn thì bài HSK 2 khóa lại với lý do gói, kết quả các bài đã học vẫn hiện. Kết quả HSK 2 còn chờ gửi vẫn được gửi và được ghi; bài HSK 2 đang dở giữ nguyên chỗ dở, có gói lại thì ghi "Học tiếp".

### KB-7. Không tải được lộ trình

Màn: `PathScreen_error`.

Tiêu chí chấp nhận:

- [ ] Khi máy chủ lỗi ở lần tải đầu thì hiện "Không tải được lộ trình", lời trấn an tiến độ vẫn còn và nút "Thử lại".
- [ ] Khi bấm "Thử lại" thì hiện khung chờ rồi tải lại; được thì vào trang bình thường.
- [ ] Khi trang đang lỗi thì bốn tab vẫn bấm được.
- [ ] Khi chưa có số chuỗi ngày và số phút để hiện thì hai phần này ẩn, không hiện số 0 hay số đoán.
- [ ] Khi máy chủ trả lộ trình không có bài nào thì hiện "Chưa có bài học", lời giải thích ngắn và nút "Thử lại", không để trang trống.

### Nhóm B. Thi vượt chặng

### KB-8. Xem giới thiệu bài thi vượt

Người học thấy chặng này dễ, muốn bỏ qua. Màn: `CheckpointScreen_intro`.

Tiêu chí chấp nhận:

- [ ] Khi bấm dòng "Thi vượt chặng" của chặng đang học thì tới màn giới thiệu.
- [ ] Khi chạm một chặng đang khóa thì cũng tới màn giới thiệu, và bài thi là của chặng đang học trong cùng khóa với chặng vừa chạm. Mỗi lần thi bỏ qua đúng một chặng.
- [ ] Khi tới từ một chặng khóa thì màn có một câu giải thích vì sao không phải chặng vừa chạm: "Mỗi lần thi vượt một chặng. Bạn đang ở chặng 2, nên thi chặng 2 trước."
- [ ] Khi xem giới thiệu thì thấy: thi chặng nào và qua thì mở chặng nào, số câu, số câu được sai, thời gian ước chừng, và lời nói rõ chưa qua thì không mất gì.
- [ ] Khi đề và mọi âm thanh, hình của đề đã tải xong thì nút "Bắt đầu thi" mới bấm được; đang tải thì nút mờ kèm dòng "Đang tải bài thi".
- [ ] Khi bấm "Bắt đầu thi" thì vào câu 1; bấm quay lại thì về lộ trình.

Trường hợp đặc biệt:

- [ ] Khi đề có câu thuộc dạng app chưa biết hay câu hỏng nên không đủ số câu thì không cho thi; màn nói cần cập nhật app để thi và có lối mở trang app trên Google Play. Không thi với đề thiếu câu.
- [ ] Khi một file của đề vẫn không tải được thì không cho thi, có nút "Thử lại". Lỗi kết nối thì thông báo mất mạng chung hiện trước, như spec `lesson`, KB-1.
- [ ] Khi chưa có gói mà chạm một chặng của HSK 2 thì hiện bảng gói trả phí (KB-6), không hiện giới thiệu bài thi.
- [ ] Khi không tải được bài thi thì hiện màn lỗi có nút "Thử lại" và lối về lộ trình.

### KB-9. Làm bài thi vượt

Màn: `CheckpointScreen_question`.

Tiêu chí chấp nhận:

- [ ] Khi đang thi thì luôn thấy câu thứ mấy trên tổng số, ví dụ "8/20", và số câu còn được sai, ví dụ "Còn được sai 3 câu".
- [ ] Khi trả lời xong một câu thì biết ngay đúng hay sai, thấy đáp án và giải thích, rồi đi tiếp. Không có làm lại.
- [ ] Khi trả lời sai thì số câu còn được sai giảm một.
- [ ] Khi đã sai 4 câu thì màn báo sai thêm một câu là bài thi dừng.
- [ ] Khi sai câu thứ 5 thì người học xem xong giải thích của câu đó rồi tới màn chưa vượt (KB-11), không phải làm các câu còn lại.
- [ ] Khi làm bài thi thì không gặp câu nói hay câu viết chữ.
- [ ] Khi chưa trả lời thì chạm vào từ không mở bảng nghĩa; trả lời xong thì mở được.

Trường hợp đặc biệt:

- [ ] Khi bấm nút thoát hay nút quay lại của máy thì app hỏi lại và nói lần thi này sẽ không được lưu; đồng ý thì về lộ trình và lần thi đó mất.
- [ ] Khi hệ thống đóng app giữa bài thi mà người học quay lại trong 30 phút kể từ câu trả lời cuối thì thi tiếp được: cùng bộ câu, đúng câu đang làm, số câu đã sai giữ nguyên. Mở app từ đầu thì màn giới thiệu có nút "Thi tiếp từ câu 8", kèm lối "Thi lại từ đầu".
- [ ] Khi chọn "Thi lại từ đầu" thì lần thi dở mất, không gửi gì, và thi từ câu 1 với bộ câu mới.
- [ ] Khi thi tiếp mà máy chủ không còn bộ câu đó thì lần thi coi như mất; app nói vậy và cho thi lại từ câu 1.
- [ ] Khi quá 30 phút thì lần thi đó mất, thi lại từ câu 1.
- [ ] Khi gặp câu ghép cặp thì ghép sai từ hai lần mới tính là sai một câu, như trong bài học.
- [ ] Khi xoay máy giữa bài thi thì câu đang làm và phần đã chọn giữ nguyên.
- [ ] Khi chặng khác có số câu hay số câu được sai khác thì mọi con số trên màn theo đúng chặng đó.

### KB-10. Vượt được chặng

Màn: `CheckpointScreen_passed`.

Tiêu chí chấp nhận:

- [ ] Khi làm hết bài thi mà sai không quá 4 câu thì hiện "Đã vượt chặng 2", số câu đúng "18/20" và mức cần đạt "Cần đúng từ 16 câu".
- [ ] Khi vượt thì chặng sau mở, và màn cho thấy các bài đầu của chặng đó.
- [ ] Khi có câu sai thì màn ghi số câu sai sẽ có trong ôn tập, và kết quả gửi đi ghi các câu đó là sai; không sai câu nào thì không có dòng này.
- [ ] Khi bấm "Học chặng 3" thì vào bài 1 của chặng 3; bấm "Về lộ trình" thì về trang học, chặng 2 ghi là đã vượt.
- [ ] Khi vượt chặng 2 lúc mới học xong 2 bài thì lộ trình vẫn ghi số bài thật "2/5 bài" kèm nhãn "Đã vượt". Học thêm một bài đạt thì thành "3/5 bài", nhãn giữ nguyên.
- [ ] Khi đã vượt thì mọi bài của chặng đó mở: bài đã xong thì học lại được, bài chưa học thì học tự do theo thứ tự nào cũng được. Học chưa đạt cũng không khóa lại bài hay chặng nào.

Trường hợp đặc biệt:

- [ ] Khi chưa gửi được kết quả thì màn nói kết quả đã giữ trên máy, chặng sau mở khi gửi được, và có nút "Gửi lại". Không báo chặng đã mở khi máy chủ chưa xác nhận.
- [ ] Khi vượt chặng cuối của HSK 1 mà chưa có gói thì màn nói đã xong HSK 1, lối chính là về lộ trình, và nói HSK 2 nằm trong gói. Lộ trình khi đó hiện thẻ mời như ở KB-1.

### KB-11. Chưa vượt được chặng

Màn: `CheckpointScreen_failed`.

Tiêu chí chấp nhận:

- [ ] Khi sai quá số câu cho phép thì hiện "Chưa vượt chặng 2", số câu sai và số câu được sai.
- [ ] Khi xem màn này thì thấy các bài nên học lại, kèm số câu sai của từng bài, nhiều câu sai đứng trước.
- [ ] Khi bấm "Về lộ trình" thì tiến độ cũ nguyên vẹn, không bài nào bị khóa lại.
- [ ] Khi bấm "Thi lại" thì bắt đầu lại từ câu 1 với đủ số câu được sai và một bộ câu khác do máy chủ chọn. Thi lại bao nhiêu lần cũng được; chỉ phải chờ tải xong đề mới (KB-8).
- [ ] Khi tới màn này thì app gửi kết quả các câu đã trả lời lên máy chủ; câu sai vào ôn tập như câu sai trong bài học. Câu chưa làm tới không được gửi và không tính là sai.

Trường hợp đặc biệt:

- [ ] Khi gửi kết quả bị lỗi thì màn này vẫn hiện đủ và vẫn bấm "Thi lại" được. Kết quả vào hàng chờ trên máy, tự gửi lại khi có mạng hay khi mở app; trong lúc chờ, đầu trang học có dòng "Gửi lại" như ở KB-3. Lỗi kết nối thì thông báo mất mạng chung hiện trước, đóng rồi thì thấy màn này.
- [ ] Khi đã thi lại và vượt rồi mà kết quả của lần trượt trước mới gửi được thì chặng vẫn là đã vượt; các câu sai của lần trượt vẫn vào ôn tập.

### Nhóm C. Chung

### KB-12. Dùng được trên máy nhỏ, chữ lớn và chế độ tối

Tiêu chí chấp nhận:

- [ ] Khi dùng máy màn hình nhỏ (360 x 640) thì mọi màn cuộn được tới hết, nút chính không bị che.
- [ ] Khi đặt cỡ chữ của máy ở 200% và cỡ chữ Hán ở mức lớn nhất trong Cài đặt, trên máy 360 x 640, thì không chữ nào bị cắt hay đè nhau.
- [ ] Khi xoay máy thì màn hình xoay theo, vị trí đang cuộn và bảng đang mở giữ nguyên.
- [ ] Khi bật chế độ tối thì mọi màn dùng màu tối; `PathScreen_default` khớp bản thiết kế tối.
- [ ] Khi dùng trình đọc màn hình thì mỗi bài đọc được tên bài và trạng thái, kể cả lý do khóa.

## 4. Giao diện

- **Thiết kế:** đủ 11 màn sáng và 1 màn tối trong [file Figma](https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y). Chưa xuất ảnh và số liệu vào `design/` của feature; phải xuất theo `docs/ops/design-workflow.md` trước khi viết plan giao diện.
- **Các màn hình:**

| Màn hình | Mục đích | Kịch bản liên quan |
| --- | --- | --- |
| `PathScreen_loading` | Khung chờ | KB-1 |
| `PathScreen_default` (có bản tối) | Chặng đang học và bài tiếp theo | KB-1, KB-3, KB-12 |
| `PathScreen_review-due` | Thẻ báo từ đến hạn | KB-2 |
| `PathScreen_locked-previous` | Khóa vì chưa xong bài trước | KB-4 |
| `PathScreen_locked-score` | Khóa vì điểm bài trước | KB-5 |
| `PathScreen_locked-premium` | Khóa vì cần gói | KB-6 |
| `PathScreen_error` | Không tải được | KB-7 |
| `CheckpointScreen_intro` | Giới thiệu bài thi vượt | KB-8 |
| `CheckpointScreen_question` | Một câu thi | KB-9 |
| `CheckpointScreen_passed` | Đã vượt | KB-10 |
| `CheckpointScreen_failed` | Chưa vượt | KB-11 |

Trạng thái có trong kịch bản mà chưa có màn thiết kế, dựng bằng thành phần có sẵn:

| Trạng thái | Cách dựng |
| --- | --- |
| Đang tải bài thi, không tải được bài thi | Như `LessonScreen_loading`, `LessonScreen_error` của spec `lesson` |
| Hỏi lại khi thoát bài thi | Như `LessonScreen_exit-dialog`, lời khác |
| Đúng, sai của câu thi | Như `LessonScreen_correct`, `LessonScreen_wrong-final` |
| Vượt chặng nhưng chưa gửi được kết quả | Như `LessonResultScreen_submit-error` |
| Chặng đã vượt, đã học hết bài hiện có, dòng báo chưa cập nhật được, dòng "Gửi lại" ở đầu trang | Thành phần dòng và thẻ của lộ trình |
| Đã xong HSK 1, mời xem gói HSK 2 | Thẻ bài nổi bật, lời khác, thêm lối phụ "Ôn tập" |
| Cần cập nhật app để thi | Như `LessonScreen_error`, lời khác |
| "Thi tiếp từ câu 8" và "Thi lại từ đầu" | Như `CheckpointScreen_intro`, nút khác, thêm lối phụ |
| "Sắp có" của tab chưa làm, chỉ trong thời gian phát triển (mục 9) | Một dòng chữ giữa màn |

## 5. Quảng cáo

**Màn hình không có quảng cáo (nếu spec muốn giữ):** mọi màn. Bản 1 không có quảng cáo (ADR-1006).

| Vị trí | Định dạng | Màn hình | Khi nào hiển thị | Giới hạn tần suất | Khóa bật tắt |
| --- | --- | --- | --- | --- | --- |
| Không có | | | | | |

## 6. Dữ liệu và phân tích

**Dữ liệu lưu trên máy:** không thêm loại nào ngoài bảng ở ADR-1001, mục 1.

| Dữ liệu | Mục đích | Giữ trong bao lâu |
| --- | --- | --- |
| Kết quả bài thi vượt chưa gửi được, cả lần vượt lẫn lần chưa vượt | Gửi lại khi có mạng hay khi mở app | Tới khi máy chủ nhận hoặc từ chối hẳn |
| Chỗ đang thi dở: mã bộ câu, câu đang làm, các câu đã trả lời, giờ trả lời cuối | Thi tiếp khi hệ thống đóng app | 30 phút từ câu trả lời cuối, hoặc tới khi thi xong hay chủ động thoát |

Lộ trình, chuỗi ngày, số phút và trạng thái mở khóa lấy từ máy chủ mỗi lần, app không tự tính và không lưu bản sao. Chỗ đang làm dở của bài học do spec `lesson` lưu; lộ trình chỉ đọc để biết bài nào đang dở và tính số phút còn lại. Bài dở trên máy khác thì máy này không biết, vẫn ghi "Học".

**Sự kiện phân tích:** đây là đề xuất, lấy từ mục 9 của bản đề xuất app, thêm `checkpoint_started`; chỉ có hiệu lực khi spec được xác nhận.

| Tên sự kiện | Khi nào ghi | Tham số | Dùng để trả lời câu hỏi gì |
| --- | --- | --- | --- |
| `checkpoint_started` (đề xuất) | Vào câu 1 của bài thi vượt; thi tiếp lần dở thì không ghi lại | `unit_id` | Bao nhiêu người bắt đầu thi mà bỏ giữa chừng |
| `checkpoint_completed` (đề xuất) | Bài thi vượt kết thúc, qua hay chưa qua. Thoát giữa chừng thì không ghi | `unit_id`, `passed` | Bài thi của chặng nào quá khó hay quá dễ |

Lượt xem gói từ bài khóa đo bằng `paywall_viewed` của feature gói trả phí, với `source` cho biết mở từ lộ trình.

**Quyền của app và dịch vụ bên ngoài:** Không có.

## 7. File tĩnh trên R2

Không có. Chữ Hán dùng phông trong app, hình trên lộ trình do app vẽ. File của câu thi theo spec `lesson`, mục 7, khác một điểm: tải đủ hết mới cho thi (KB-8).

## 8. Cờ tính năng

| Tên cờ | Mặc định | Ý nghĩa |
| --- | --- | --- |
| `feature_path_enabled` | tắt | Bật để mở trang Học và thi vượt chặng. Bản staging bật sẵn |

## 9. Câu hỏi còn mở

Câu hỏi nêu cho dev, đã có trả lời, nằm ở cuối mục, sau phần đã chốt.

### Việc AI đã tự chốt

Dev giao AI tự quyết ngày 2027-01-01. Đổi dòng nào thì ghi vào đây trước khi xác nhận spec.

| Việc | Quyết định | Lý do |
| --- | --- | --- |
| Thi vượt chặng nào | Luôn là chặng đang học, mỗi lần một chặng, kể cả khi chạm một chặng khóa ở xa | Lời của màn giới thiệu nói qua chặng 2 thì mở chặng 3; nhảy nhiều chặng đã có kiểm tra đầu vào |
| Dạng câu trong bài thi | Không có câu nói, câu viết chữ và thẻ giới thiệu | Màn giới thiệu ghi "nghe, đọc và ghép câu"; câu nói tốn lượt chấm và không tính điểm |
| Bài nổi bật khi học hai khóa | Một bài duy nhất, ở khóa vừa học gần nhất; khóa đó không còn bài học được (xong hết hay gói hết hạn) thì ở khóa kia | Mở app là biết học gì; hai nút chính thì người học lại phải chọn |
| Chặng trước chỗ được xếp ở phần mở đầu | Coi như đã vượt, các bài mở | Người học đã chứng tỏ biết phần đó, và vẫn quay lại học được |
| Thứ tự của nút chính | Gửi lại, Học tiếp, Học lại, Học | Chưa gửi được thì bài sau chưa mở nên phải xong trước; bài đang dở tốn ít công nhất để xong |
| Số phút của bài bỏ dở | Chưa tính vào hôm nay tới khi xong bài | Máy chủ tính số phút từ kết quả, mà kết quả chỉ gửi khi bài xong |
| Người miễn phí xong HSK 1 | Thẻ nổi bật mời xem gói, kèm lối ôn tập | Trang không được trống việc để làm, và không bắt mua |
| Thoát giữa bài thi | Chủ động thoát thì mất, có hỏi trước. Hệ thống đóng app thì giữ 30 phút | Lưu khi chủ động thoát thì có thể ra tra đáp án; bị đóng app vì một cuộc gọi thì không phải lỗi người học |
| Đề thi thiếu câu hay thiếu file | Không cho thi | Số câu được sai tính theo đủ số câu; thiếu câu thì kết quả không còn đúng mức |
| Thi lại | Máy chủ đổi bộ câu mỗi lần | Câu thi có hiện đáp án, thi lại đề cũ là học thuộc |
| Tra từ khi thi | Chỉ sau khi trả lời | Tra trước là lộ đáp án |
| Nút hiện pinyin khi thi | Giữ như bài học | Thiết kế có nút này |
| Chặng vượt bằng thi | Ghi "Đã vượt", các bài vẫn mở; chỉ câu sai vào ôn tập, từ của chặng không tự vào lịch ôn | Người học chưa học các từ đó trong app, đưa hết vào sẽ dồn nhiều từ đến hạn |
| Số bài của chặng đã vượt | Ghi số bài thật, ví dụ "2/5 bài", kèm nhãn "Đã vượt"; không ghi thành 5/5 | Số bài luôn là số bài đã học đạt; người học thấy còn bài nào chưa học để quay lại |
| Câu sai của lần thi trượt | Gửi lên máy chủ để vào ôn tập, như câu sai trong bài | Đây là chỗ người học còn yếu, bỏ đi thì ôn tập thiếu đúng phần cần ôn. Không làm mất tiến độ |
| Gửi kết quả trượt bị lỗi | Vào hàng chờ gửi lại, không chặn màn kết quả hay việc thi lại | Lần trượt không mở khóa gì nên người học không cần chờ máy chủ |
| Lần thi chủ động thoát hay quá 30 phút | Không gửi gì | Hộp hỏi lại đã nói lần thi này không được lưu |
| Chuyển giữa HSK 1 và HSK 2 | Cùng một trang, cuộn liền nhau | Thiết kế không có nút chọn khóa; bản 1 chỉ có hai khóa |
| Học lại bài đã xong | Làm lại từ đầu, giữ điểm cao nhất | Theo cách gộp kết quả ở bản đề xuất, mục 7 |
| Phần dùng chung để làm câu hỏi | Đặt ở một module core mới, tên đề xuất `:core:exercise`; lộ trình, bài học, mở đầu, ôn tập cùng dùng | Feature không được phụ thuộc feature khác (ADR-0001), nên lộ trình không gọi thẳng `:feature:lesson` được |

### Mâu thuẫn đã thấy và cách xử lý trong spec này

| Chỗ lệch | Spec theo |
| --- | --- |
| Đề xuất mục 6 nói chạm chặng bị khóa để thi vượt; thiết kế đặt lối thi ở dòng "Thi vượt chặng" của chặng đang học, chặng khóa chỉ ghi "Xong chặng 2 để mở" | Cả hai lối đều tới cùng một bài thi, của chặng đang học |
| Đề xuất mục 5 ghi thi vượt nằm ở `:feature:path` và dùng trình chạy của lesson; ADR-0001 không cho feature phụ thuộc nhau | Phần dùng chung vào module core |
| Hợp đồng nói phần báo đúng sai từng câu thì có làm lại; màn giới thiệu bài thi ghi "biết kết quả từng câu ngay, không làm lại" | Bài thi không làm lại |
| Màn khóa vì gói ghi sẵn 149.000 đ; ADR-1004 bắt giá luôn lấy từ Google Play | Lấy giá từ Google Play, chưa có thì bỏ dòng giá |
| Màn lỗi vẫn hiện chuỗi ngày và số phút; ADR-1001 không cho giữ bản sao trên máy | Chưa có số thì ẩn hai phần này |

### Thứ tự làm đề xuất

Số lát ở đây là của `path`; lát của `lesson` theo spec `lesson`, mục 9.

| Lát | Nội dung | Kịch bản | Cần có trước |
| --- | --- | --- | --- |
| 1 | Khung bốn tab, lộ trình tối thiểu một chặng, vào bài và về lộ trình, bài sau mở theo trả lời của máy chủ giả; màn lỗi. Chạm bài khóa thì hiện lý do ngắn gọn, ví dụ "Học xong bài 3 để mở"; bảng đầy đủ ở lát 2 | KB-1 (khung chờ, trang đã tải, nút "Học" và "Học lại"), KB-3 (vào bài, học xong quay về, chưa cập nhật được), KB-7 | `lesson` lát 0; làm cùng `lesson` lát 1 |
| 2 | Bài đang dở, số phút còn lại, kết quả chưa gửi, hai lý do khóa, hai khóa trên một trang | Phần còn lại của KB-1 (trừ thẻ mời gói và gói hết hạn) và KB-3, KB-4 (trừ nút thi vượt), KB-5 | `path` lát 1, `lesson` lát 2 |
| 3 | Thẻ từ đến hạn và lối sang ôn tập | KB-2 | `path` lát 1, feature ôn tập |
| 4 | Khóa vì gói, mua xong quay lại, thẻ mời khi xong HSK 1 | KB-6, tiêu chí xong HSK 1 và gói hết hạn của KB-1 | `path` lát 2, màn gói trả phí |
| 5 | Thi vượt chặng và lối vào từ KB-4 | KB-8, KB-9, KB-10, KB-11 | `path` lát 2; `lesson` lát 2, 3, 4 và 5 (lát 4 có câu gõ pinyin, lát 5 có bảng tra từ). Trường hợp liên quan tới gói cần thêm `path` lát 4 |

KB-12 áp cho mọi lát. Lát 3, 4, 5 không phụ thuộc nhau, trừ trường hợp đã ghi.

**Tab và lối đi chưa làm.** Trong thời gian phát triển, tab Ôn tập, Luyện, Tôi chưa có feature, hay lối tới màn gói, mở một màn đơn giản ghi "Sắp có". Màn này không có trong bản phát hành: `feature_path_enabled` chỉ bật cho người dùng thật khi cả bốn tab và mọi lối đi trên trang đã có màn thật, và bản phát hành có test kiểm không còn lối nào tới màn "Sắp có".

### Phụ thuộc

- ADR-1001, ADR-1004, ADR-1006, ADR-1007: đã `accepted` ngày 2027-01-01 (ADR-1008).

### Câu hỏi cho dev

1. **Máy chủ có nhận phần thêm cho lộ trình và thi vượt ở [hợp đồng dữ liệu](../../research/lesson-contract.md), mục 8.1 và 8.3, không?** Gồm số phút, chữ chính, chuỗi ngày, mục tiêu, từ đến hạn, khóa vừa học; số câu được sai, bài gốc của từng câu, đổi bộ câu mỗi lần thi, nhận kết quả của lần thi chưa vượt.
   - Đề xuất của AI: có. App làm trước với dữ liệu giả có đủ các trường này. Thiếu bài gốc của từng câu thì app bỏ phần bài nên học lại.
   - Trả lời: có. AI chọn ngày 2027-01-01 theo lời dev giao AI tự quyết (ADR-1008), vì thiết kế cần các trường này. Backend do dev làm sau; làm khác thì sửa hợp đồng rồi sửa spec theo.

## 10. Lịch sử

| Ngày | Người | Nội dung |
| --- | --- | --- |
| 2027-01-01 | AI | Tạo bản đầu từ yêu cầu và đề xuất đã duyệt |
| 2027-01-01 | AI | Sửa sau rà soát độc lập: bảng lát, bài nổi bật khi học hai khóa, thứ tự của nút chính, xong HSK 1 khi chưa có gói, thi vượt chỉ khi đủ đề và giữ chỗ dở 30 phút; gộp hai câu hỏi thành một |
| 2027-01-01 | AI | Chốt số bài của chặng đã vượt (KB-10) và việc gửi câu sai của lần thi trượt (KB-11) |
| 2027-01-01 | AI theo ADR-1008 | Xác nhận spec và trả lời câu hỏi 1. AI xin dev (anh Nhật) duyệt spec này cùng các tài liệu khác; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Đây là lời giao chung, không phải lời duyệt riêng cho nội dung spec này |
| 2027-01-01 | AI theo ADR-1008 | Rà soát độc lập lần hai: không có điểm chặn, 11 điểm nên sửa, đã sửa. Ở spec này: bài nổi bật khi gói hết hạn, chặng trước chỗ được xếp, thi lại từ đầu khi có lần thi dở, mất bộ câu, chạm bài khóa ở lát 1, lát 5 cần `lesson` lát 5 |
| 2027-01-02 | AI theo ADR-1008 | Rà soát độc lập lần ba: không có điểm chặn, 6 điểm nên sửa, đã sửa; phần lớn ở spec `lesson` và hợp đồng dữ liệu. Ở spec này: kết quả và chỗ dở của bài HSK 2 khi gói hết hạn, lát 5 cần thêm `lesson` lát 4 |
| 2027-01-02 | AI theo ADR-1008 | Thêm một tiêu chí vào KB-7 khi soạn plan T-019, giữ `confirmed`: lộ trình không có bài nào thì hiện "Chưa có bài học" kèm nút thử lại |
