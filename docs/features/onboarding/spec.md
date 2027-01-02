---
feature: onboarding
status: confirmed                # draft | confirmed | changed
owner: Nhật
product_owner: Nhật
requests:
  - requests/2027-01-02-mo-dau.md
design: design/README.md
created: 2027-01-02
confirmed: 2027-01-02
---

# SPEC: LẦN MỞ ĐẦU VÀ KIỂM TRA ĐẦU VÀO

<!--
Nguồn: docs/research/proposal.md (mục 5, 6, 7, 7.6, 9), docs/research/lesson-contract.md, ADR-1001, ADR-1003, ADR-1005, ADR-1006.
Đi cùng spec path (trang học, chặng được xếp), spec lesson (bài 1, mời đăng nhập, mời nhắc học).
Tên dạng `GoalScreen_default` trong kịch bản là tên màn trong thiết kế.
-->

## 1. Mục tiêu

- **Người dùng được gì:** mở app lần đầu, ba chạm là vào học bài 1. Ai đã biết một ít thì làm bài kiểm tra khoảng 3 phút để học từ chỗ vừa sức, không phải học lại từ đầu.
- **Vì sao làm bây giờ:** đây là những phút đầu của mọi người học. Hiện app đặt sẵn mục tiêu và luôn bắt đầu từ bài 1. Có app mẫu bắt qua hơn mười bước mới được học.
- **Đo kết quả bằng gì:** tỷ lệ người mới vào được bài đầu trong lần mở đầu tiên, tỷ lệ làm hết bài kiểm tra trong số người bắt đầu làm, tỷ lệ đạt bài đầu của người được xếp vào chặng 2 trở lên. Chưa có số liệu để đặt mức; đặt mức sau bốn tuần đầu phát hành.

## 2. Phạm vi

**Trong phạm vi:**

- Chọn mục tiêu mỗi ngày: 5, 10, 15 hoặc 20 phút, chọn sẵn 10.
- Chọn điểm bắt đầu: "Mới bắt đầu" hoặc "Đã biết một ít".
- Bài kiểm tra đầu vào: tải, làm tối đa 12 câu, xếp chặng, chọn học từ đầu thay cho chặng được xếp.
- Lối "Đã có tài khoản? Đăng nhập" ở màn đầu.
- Quy tắc khi nào phần mở đầu hiện, hiện lại hay được bỏ qua.

**Ngoài phạm vi lần này:**

- Màn đăng nhập Google, màn Cài đặt, nơi sửa mục tiêu sau này: feature `profile`. Spec này chỉ dẫn tới chúng và nêu lời gọi máy chủ dùng chung.
- Mời đăng nhập và mời nhắc học sau bài đầu: spec `lesson`, KB-41 và KB-42. Phần mở đầu không hỏi hai việc này.
- Hỏi lý do học, tên, tuổi; xin quyền; mời mua gói.
- Kiểm tra nói và viết chữ. Làm lại bài kiểm tra sau khi đã vào học: lúc đó dùng thi vượt chặng (spec `path`, nhóm B).
- Học không cần mạng, thiết kế riêng cho máy gập.

## 3. Kịch bản sử dụng

Ví dụ lấy từ nội dung mẫu: bài kiểm tra 12 câu, 6 câu của chặng 1 và 6 câu của chặng 2 "Hỏi và trả lời".

**Cách gọi dùng trong mọi kịch bản:**

- **Đã xong phần mở đầu:** máy chủ đã lưu mục tiêu và điểm bắt đầu của người học này. Ba việc làm cho phần mở đầu xong: lưu được lựa chọn học từ bài 1, nộp được bài kiểm tra đầu vào, hoặc đã có tiến độ.
- **Đã có tiến độ:** đã có kết quả của ít nhất một bài, hoặc đã vượt ít nhất một chặng bằng thi.
- **Nhóm câu:** các câu kiểm một chặng, đi liền nhau trong bài kiểm tra. Chặng thấp đứng trước.
- **Lỗi kết nối** và **máy chủ lỗi:** như spec `lesson`, mục 3.

### Nhóm A. Chọn mục tiêu và điểm bắt đầu

### KB-1. Người mới bắt đầu vào học bằng ba chạm

Màn: `GoalScreen_default`, `StartPointScreen_default`.

Tiêu chí chấp nhận:

- [ ] Khi mở app lần đầu thì sau màn hình loading thấy ngay màn mục tiêu, không có màn chào hay màn giới thiệu chen giữa.
- [ ] Khi cài mới mà cờ chỉ bật từ xa thì lần mở đầu tiên vẫn thấy màn mục tiêu, theo cách chờ ở KB-4.
- [ ] Khi chạm "Tiếp tục", rồi chạm "Học bài 1", rồi không chạm gì nữa thì vào câu đầu của bài 1. Với mức 20 phút thì thêm đúng một chạm để đổi mức.
- [ ] Khi đi hết luồng này thì không thấy màn đăng nhập, hộp thoại xin quyền nào của máy, hay lời mời mua gói.
- [ ] Khi vào bài 1 rồi thoát bài thì về trang Học, không về phần mở đầu. Bấm quay lại ở trang Học thì app đóng.
- [ ] Khi tới trang Học thì mục tiêu ngày là mức vừa chọn, ví dụ "Hôm nay 0/20 phút", và bài nổi bật là bài 1.

Trường hợp đặc biệt:

- [ ] Khi bài kiểm tra đầu vào đang tắt từ xa (mục 8) thì bỏ hẳn màn chọn điểm bắt đầu: màn mục tiêu không ghi "Bước 1/2" và nút chính là "Học bài 1". Một màn, một chạm là vào học.

### KB-2. Chọn mục tiêu mỗi ngày

Màn: `GoalScreen_default`, `GoalScreen_selected`.

Tiêu chí chấp nhận:

- [ ] Khi mở màn thì thấy bốn mức 5, 10, 15, 20 phút, mức 10 phút đã chọn và nút "Tiếp tục" bấm được ngay.
- [ ] Khi xem một mức thì thấy mức đó là khoảng mấy bài: "Gần 1 bài", "1 tới 2 bài", "2 tới 3 bài", "Hơn 3 bài".
- [ ] Khi chạm mức khác thì chỉ mức đó được chọn, có dấu tích đi kèm màu.
- [ ] Khi Cài đặt đã có chỗ sửa mục tiêu thì màn có dòng "Đổi lúc nào cũng được trong Cài đặt". Chưa có chỗ sửa thì không hiện dòng này.
- [ ] Khi kéo xem hết màn thì thấy một dòng nói tiến độ được lưu bằng mã khách, không cần tên hay email, kèm lối mở chính sách riêng tư (câu hỏi 1). Người đã đăng nhập thì không thấy câu về mã khách, chỉ còn lối mở chính sách.
- [ ] Khi app chưa có địa chỉ trang chính sách thì ẩn lối mở. Địa chỉ do nhóm cung cấp, khai một chỗ trong app, dùng chung với lời giải thích về micro của spec `lesson`.
- [ ] Khi bấm nút quay lại của máy ở màn này thì app đóng.

### KB-3. Chọn điểm bắt đầu

Màn: `StartPointScreen_default`.

Tiêu chí chấp nhận:

- [ ] Khi tới màn này thì thấy hai lựa chọn: "Đã biết một ít" với nút "Kiểm tra đầu vào", và "Mới bắt đầu" với nút "Học bài 1".
- [ ] Khi đọc phần "Đã biết một ít" thì biết trước: tối đa 12 câu, khoảng 3 phút, chỉ nghe, đọc và nghĩa, có câu cần nghe nên hãy bật tiếng hay đeo tai nghe, làm xong vẫn chọn học từ đầu được.
- [ ] Khi chạm "Kiểm tra đầu vào" thì tới bài kiểm tra (KB-8).
- [ ] Khi bấm mũi tên hay nút quay lại của máy thì về màn mục tiêu, mức đã chọn còn nguyên; đi tiếp lại thì dùng mức mới nhất.

### KB-4. Khi nào thấy phần mở đầu

Tiêu chí chấp nhận:

| Tình huống | App làm |
| --- | --- |
| Mới cài, xóa dữ liệu app, cài lại app, hay đổi sang máy mới | Hiện phần mở đầu. Tiến độ của khách ở máy cũ không lấy lại được (ADR-1003) |
| Đã xong phần mở đầu trên máy này | Vào thẳng trang Học ở mọi lần mở sau, không hỏi máy chủ thêm câu nào |
| Đăng nhập vào tài khoản đã xong phần mở đầu | Vào thẳng trang Học, dùng mục tiêu và tiến độ của tài khoản |
| Từ màn mục tiêu, đăng nhập vào tài khoản Google chưa xong phần mở đầu | Nhận lựa chọn khách đã lưu; chưa có khách hay khách chưa lưu gì thì làm tiếp phần mở đầu |
| Từ mục Tôi, đăng nhập vào tài khoản Google chưa xong phần mở đầu | Ở lại trang chính, phần mở đầu không chen vào; lần mở sau xét theo dòng cuối bảng |
| Đăng xuất, xóa tài khoản, khách xóa dữ liệu trong Cài đặt, hay khách mất hẳn phiên rồi chọn bắt đầu lại | Hiện phần mở đầu như người mới |
| Máy đã có phiên mà chưa có mốc đã xong, ví dụ thoát giữa phần mở đầu, hay đã học từ trước khi bật tính năng | Hỏi máy chủ một lần: đã xong thì vào trang Học, chưa thì hiện phần mở đầu từ màn mục tiêu |

- [ ] Khi ở một tình huống trong bảng thì app làm đúng cột bên phải. Mỗi dòng là một tiêu chí riêng, có test riêng.
- [ ] Khi máy chưa có mốc mà chưa biết cờ mở đầu bật hay tắt (bản build không bật sẵn, máy chưa có giá trị Remote Config nào) thì app phải chờ cấu hình rồi mới xét cờ. Bản build đã bật sẵn cờ thì không chờ vì cờ này.
- [ ] Khi `feature_loading_enabled` đang bật thì việc chờ theo nguyên spec `loading`: lỗi thì báo và có "Thử lại", không có mốc 5 giây; xong màn loading mới xét phần mở đầu.
- [ ] Khi `feature_loading_enabled` tắt hay chưa biết thì app hiện màn loading chỉ để chờ cấu hình, tối đa 5 giây. Lần chờ này không tải file, không có thời gian tối thiểu 2 giây, không ghi sự kiện `loading_completed`, không hiện popup. Cấu hình về mà cho biết cờ loading bật thì lần mở này vẫn không chuyển sang màn loading đầy đủ.
- [ ] Khi lần chờ riêng đó hết 5 giây hay lỗi thì app vào trang Học và không ghi mốc. Lần mở sau mà người học chưa có tiến độ thì xét lại từ đầu.
- [ ] Khi phải hỏi máy chủ thì app vẫn ở màn loading, chờ tối đa 10 giây. Hết giờ hay máy chủ lỗi thì vào trang Học, không ghi mốc, lần mở sau hỏi lại. Popup mất mạng chung không hiện trên màn loading (spec `network`, KB-1); nó hiện trên trang Học khi máy mất mạng, hay khi chính trang Học tải lỗi kết nối. Trang Học tải được thì không có popup. Khi `feature_loading_enabled` tắt hay chưa biết, người học chờ lâu nhất 15 giây, chỉ ở lần đầu khi mạng rất chậm.
- [ ] Khi trang Học đã hiện thì phần mở đầu không tự chen vào trong lần mở đó, trừ các việc người học tự làm ở dòng đăng xuất, xóa tài khoản của bảng.

### KB-5. Người đã có tài khoản đăng nhập ở màn đầu

Tiêu chí chấp nhận:

- [ ] Khi chạm "Đã có tài khoản? Đăng nhập" ở màn mục tiêu thì tới màn đăng nhập của feature `profile`. Bảng chọn tài khoản Google không tự bật.
- [ ] Khi đăng nhập vào tài khoản đã xong phần mở đầu thì về thẳng trang Học ở đúng chỗ đang học. Mức đang chọn dở ở màn mục tiêu bị bỏ, không ghi đè mục tiêu của tài khoản.
- [ ] Khi tài khoản chưa xong phần mở đầu thì về màn mục tiêu, mức đang chọn còn nguyên, đi tiếp như người mới; lối đăng nhập không còn hiện.
- [ ] Khi hủy hay đăng nhập lỗi thì về màn mục tiêu, vẫn đi tiếp làm khách được.
- [ ] Khi feature đăng nhập chưa có thì lối này không hiện. Không mở màn "Sắp có".

### KB-6. Lưu lựa chọn và tạo tài khoản khách

Người học không thấy chữ "tài khoản khách" như một bước; app tự tạo khi cần.

Tiêu chí chấp nhận:

- [ ] Khi mới xem màn mục tiêu hay màn điểm bắt đầu thì app chưa gọi máy chủ cho phần mở đầu và chưa tạo khách.
- [ ] Khi chạm "Học bài 1" hay "Kiểm tra đầu vào" lần đầu thì app tạo khách nếu máy chưa có phiên, rồi làm tiếp việc người học vừa chọn.
- [ ] Khi đang lưu lựa chọn thì nút vừa chạm hiện đang xử lý; chạm thêm không gửi hai lần.
- [ ] Khi lưu được thì vào bài 1 ngay.

Trường hợp đặc biệt:

- [ ] Khi lỗi kết nối thì thông báo mất mạng chung của app hiện lên; thông báo đóng thì vẫn ở màn đó, lựa chọn còn nguyên, nút bấm lại được.
- [ ] Khi máy chủ lỗi lúc lưu lựa chọn thì hiện dòng "Chưa lưu được lựa chọn. Bạn thử lại nhé." ngay trên nút, nút thành "Thử lại". Không vào bài, không nói là đã lưu.
- [ ] Khi mất mạng đúng lúc đang tạo khách rồi thử lại thì vẫn ra một khách, không thành hai.
- [ ] Khi máy chủ cho biết người học này đã có tiến độ thì app vào trang Học ở chỗ đang học, không đưa về bài 1, kèm câu "Bạn đã học từ trước nên app giữ nguyên chỗ đang học."; mục tiêu mới vẫn được lưu.
- [ ] Khi lưu được lựa chọn mà bài 1 không tải được thì thấy màn lỗi của bài (spec `lesson`, KB-1), và phần mở đầu tính là đã xong.

### KB-7. Bỏ dở hay bị ngắt ở hai màn đầu

Tiêu chí chấp nhận:

- [ ] Khi xoay máy thì mức đã chọn, màn đang xem và chỗ đang kéo giữ nguyên; lời gọi đang chạy không gửi lại từ đầu.
- [ ] Khi hệ thống đóng app rồi người học mở lại từ danh sách app gần đây thì về đúng màn, đúng mức đã chọn.
- [ ] Khi người học tắt hẳn app rồi mở lại từ đầu mà chưa xong phần mở đầu thì bắt đầu lại ở màn mục tiêu, mức 10 phút chọn sẵn.

### Nhóm B. Bài kiểm tra đầu vào

### KB-8. Mở bài kiểm tra

Màn: `PlacementScreen_loading`, `PlacementScreen_error`.

Tiêu chí chấp nhận:

- [ ] Khi bài kiểm tra đang tải thì thấy khung chờ, dòng "Đang tải câu hỏi", nút thoát và lối "Bỏ qua, học từ bài 1" bấm được ngay.
- [ ] Khi câu hỏi và mọi âm thanh, hình của bài đã tải xong thì tự vào câu 1.
- [ ] Khi máy chủ lỗi hay một file của bài không tải được thì thấy "Không tải được bài kiểm tra", nút "Thử lại" và lối "Học từ bài 1".
- [ ] Khi bấm "Thử lại" thì chỉ tải lại phần còn thiếu.
- [ ] Khi chọn học từ bài 1 ở hai màn này thì như chạm "Học bài 1" ở KB-3, kể cả khi gặp lỗi.

Trường hợp đặc biệt:

- [ ] Khi lỗi kết nối thì thông báo mất mạng chung hiện trước; thông báo đóng thì app tự tải lại một lần, vẫn không được thì hiện màn lỗi.
- [ ] Khi máy chủ chưa có bài kiểm tra, hay bài có câu hỏng hoặc câu app chưa hiểu, thì không cho làm với đề thiếu: màn nói "Chưa làm được bài kiểm tra lúc này. Bạn học từ bài 1, thấy dễ thì thi vượt chặng." Nút chính là "Học từ bài 1", không có "Thử lại". Câu về thi vượt chỉ hiện khi bài thi vượt đã có.

### KB-9. Làm bài kiểm tra

Màn: `PlacementScreen_question`.

Tiêu chí chấp nhận:

- [ ] Khi đang làm thì luôn thấy nút thoát, thanh tiến độ và số câu, ví dụ "6/12".
- [ ] Khi chưa chọn đáp án thì "Tiếp tục" mờ; chọn rồi thì đổi được tới lúc bấm "Tiếp tục".
- [ ] Khi bấm "Tiếp tục" thì sang câu sau ngay. App không báo đúng hay sai, không hiện đáp án, không cho làm lại và không có lối quay về câu trước.
- [ ] Khi bấm "Tôi chưa học" thì sang câu sau ngay, kể cả khi đã chọn một đáp án; đáp án đó bị bỏ. Nút này luôn bấm được.
- [ ] Khi xếp chặng thì "Tôi chưa học" tính là chưa biết câu đó, như trả lời chưa đúng, nhưng được ghi riêng. Nó không nghĩa là bỏ qua và không làm mẫu số giảm.
- [ ] Khi hết một nhóm câu mà nhóm đó đúng dưới 80% thì bài kiểm tra dừng ở đó, không bắt làm nhóm khó hơn. Nhóm đạt thì sang nhóm sau. App không dừng giữa một nhóm.
- [ ] Khi làm bài kiểm tra thì không gặp câu nói, câu viết chữ hay thẻ giới thiệu từ, và không có đồng hồ đếm giờ.
- [ ] Khi chạm vào từ thì không mở bảng nghĩa.
- [ ] Khi câu hỏi về nghĩa thì pinyin ẩn lúc vào câu, có nút "Pinyin" để xem; sang câu sau lại ẩn, và không đổi lựa chọn pinyin của bài học. Câu hỏi về cách đọc thì không có nút này và không có loa, như spec `lesson`, KB-2. Câu cần nghe thì tự phát một lần lúc vào câu.

Trường hợp đặc biệt:

- [ ] Khi chạm nhanh hai lần vào "Tiếp tục" hay "Tôi chưa học" thì chỉ qua một câu.
- [ ] Khi âm thanh đã tải mà máy không phát được thì loa thành nút thử lại; thử một lần vẫn không được thì có nút "Bỏ qua câu này". Câu đó không tính, không bị coi là chưa biết.
- [ ] Khi mất mạng giữa bài thì thông báo mất mạng chung hiện lên; có mạng lại thì vẫn ở đúng câu, đúng đáp án đang chọn.

### KB-10. Thoát hay bị ngắt giữa bài kiểm tra

Tiêu chí chấp nhận:

- [ ] Khi bấm nút thoát hay nút quay lại của máy sau khi đã qua ít nhất một câu thì app hỏi "Thoát bài kiểm tra?", nói các câu đã làm sẽ không được lưu, có nút "Làm tiếp" và "Thoát".
- [ ] Khi bấm "Thoát" thì về màn điểm bắt đầu; không gửi gì, không xếp chặng. Bấm "Làm tiếp" thì ở lại đúng câu, đáp án đang chọn còn nguyên.
- [ ] Khi thoát lúc chưa qua câu nào thì về màn điểm bắt đầu ngay, không hỏi.
- [ ] Khi vào lại bài kiểm tra sau khi thoát thì làm từ câu 1, với bộ câu do máy chủ chọn, có thể khác lần trước.

Trường hợp đặc biệt:

- [ ] Khi xoay máy giữa bài thì câu đang làm, đáp án đang chọn và hộp đang mở giữ nguyên.
- [ ] Khi hệ thống đóng app rồi người học mở lại từ danh sách app gần đây thì làm tiếp đúng câu đó, cùng bộ câu. Máy chủ không còn bộ câu đó thì app nói "Bài kiểm tra đã hết hạn" và cho làm lại từ câu 1 hay học từ bài 1.
- [ ] Khi người học tắt hẳn app rồi mở lại từ đầu thì lần làm dở mất, phần mở đầu bắt đầu lại từ màn mục tiêu.

### KB-11. Xem kết quả xếp chặng

Máy chủ xếp chặng; app hiện đúng chặng máy chủ trả về, không tự đoán. Màn: `PlacementScreen_result`.

Tiêu chí chấp nhận:

- [ ] Khi có kết quả thì dòng đầu nói việc nên làm: "Nên bắt đầu từ chặng 2", kèm tên chặng. Mọi chữ trên màn không dùng "trượt", "kém", "chưa đạt", "sai", và không dùng màu báo lỗi.
- [ ] Khi đọc phần lý do thì mỗi chặng đã kiểm có một câu nói rõ nghĩa của con số, theo bảng dưới, để không hiểu ngược rằng đúng 2/6 câu ở chặng 2 là giỏi chặng 2.
- [ ] Khi bấm "Học chặng 2" thì vào thẳng bài đầu của chặng 2. Trang Học ghi chặng 1 là "Đã vượt" và mọi bài của chặng 1 mở (spec `path`, KB-1).
- [ ] Khi bấm "Bắt đầu từ chặng 1" thì vào bài 1, và lộ trình như của người mới: chặng 2 mở khi học xong hay thi vượt chặng 1. Cạnh nút này có câu nói trước điều đó: "Các chặng sau sẽ khóa lại, rồi mở dần khi bạn học xong từng chặng." Bài thi vượt đã có thì câu này thêm "hay thi vượt". Không hỏi lại.
- [ ] Khi xem màn này thì thấy bài kiểm tra chưa kiểm nói và viết chữ, và chưa kiểm từ chặng nào trở đi; khóa không còn chặng nào chưa kiểm, hay màn đã ghi chặng kế chưa kiểm, thì bỏ ý sau.

Kết quả khớp nhiều dòng thì dòng "Chưa đủ câu" được ưu tiên. Số câu đúng, ví dụ "Đúng 5/6 câu", nằm ở góc thẻ của chặng, nên câu lý do không nhắc lại số đó; riêng chặng 1 được xếp giữ "Bạn đã biết 2/6 câu" vì số nằm trong ý của câu.

| Kết quả | Dòng đầu | Câu lý do |
| --- | --- | --- |
| Chặng đạt từ 80% | | "Bạn đã biết phần lớn chặng này, không cần học lại." |
| Chặng dưới 80%, là chặng được xếp, từ chặng 2 | "Nên bắt đầu từ chặng 2" | "Chặng này còn phần bạn chưa nắm, nên học từ đây." Không đúng câu nào thì "Chặng này còn mới với bạn, nên học từ đây." |
| Được xếp vào chặng 1, đúng ít nhất một câu | "Nên bắt đầu từ chặng 1" | "Bạn đã biết 2/6 câu. Học từ đầu để nắm chắc phần còn lại." |
| Được xếp vào chặng 1, không đúng câu nào | "Nên bắt đầu từ chặng 1" | "Chặng này đều là phần mới với bạn. Học từ đầu là vừa sức." Không hiện 0/6 và thanh trống |
| Đạt mọi chặng đã kiểm | "Nên bắt đầu từ chặng 3" | Mỗi chặng đã kiểm một câu như dòng đầu bảng, thêm "Chặng 3 chưa kiểm." Khi bài thi vượt đã có thì thêm "Thấy dễ thì bạn thi vượt." |
| Đạt mọi chặng đã kiểm, nhưng không còn chặng miễn phí nào sau đó | "Bạn đã vượt các chặng được kiểm" | "Bạn đạt hết phần đã kiểm, nên mọi bài của chặng 1 và 2 đều mở. Ôn lại chặng 2, hay chọn bài bất kỳ của hai chặng này ở trang Học." Nút chính ghi "Ôn lại chặng 2", vào bài đầu của chặng đó |
| Chưa đủ câu, vì quá nhiều câu không phát được tiếng | "Nên bắt đầu từ chặng 1", hoặc chặng đang kiểm dở | "Chưa đủ câu để xét chặng này, nên học từ đây cho chắc." |

Trường hợp đặc biệt:

- [ ] Khi được xếp vào chặng 1 thì chỉ có một nút "Học chặng 1", không có lối "Bắt đầu từ chặng 1" trùng nghĩa.
- [ ] Khi xếp chặng thì không bao giờ rơi vào chặng cần gói trả phí, và màn này không mời mua gói.
- [ ] Khi bấm nút quay lại của máy ở màn này thì vào trang Học theo chặng được xếp. Tắt app thì lần mở sau cũng vậy, không phải làm lại.
- [ ] Khi máy chủ cho biết người học đã có tiến độ thì không hiện màn kết quả: app vào trang Học kèm câu giải thích như KB-6.
- [ ] Khi bấm "Bắt đầu từ chặng 1" mà không lưu được thì như KB-6; "Học chặng 2" vẫn bấm được.
- [ ] Khi còn một lần lưu "học từ bài 1" không rõ máy chủ đã lưu hay chưa (lỗi kết nối, hết giờ, máy chủ lỗi), dù bấm ở màn kết quả, màn "Đang xếp chặng" hay màn "Chưa xếp được chặng" (KB-12), rồi người học bấm "Học chặng 2", thì app xác nhận lại chặng được xếp với máy chủ trước khi vào bài. Nút hiện đang xử lý; lỗi thì như KB-6. Bấm quay lại thì vào trang Học theo chỗ máy chủ đang giữ. Không bao giờ mở bài của chặng đang khóa. Các trường hợp khác "Học chặng 2" vào bài ngay, không chờ.
- [ ] Khi làm xong bài kiểm tra thì số phút hôm nay vẫn là 0, chuỗi ngày không tăng, và không có câu nào vào ôn tập hay sổ lỗi sai.

### KB-12. Chưa xếp được chặng

Người học đã làm xong, app gửi bài mà chưa có kết quả.

Tiêu chí chấp nhận:

- [ ] Khi đang chờ thì thấy "Đang xếp chặng"; không có lối nào làm mất bài vừa làm nếu chưa hỏi lại.
- [ ] Khi đang chờ mà bấm nút đóng hay nút quay lại của máy thì app hỏi "Bỏ bài kiểm tra này?", lời "Bạn sẽ học từ bài 1, không được xếp chặng theo bài vừa làm.", có nút "Chờ tiếp" và "Học từ bài 1". Hộp này thay cho hộp "Thoát bài kiểm tra?" của KB-10, vì mọi câu đã làm xong. Kết quả hay lỗi về trong lúc hộp đang mở mà chưa bấm gì thì hộp đóng và app hiện kết quả hay lỗi đó.
- [ ] Khi máy chủ lỗi thì thấy "Chưa xếp được chặng", nói các câu trả lời vẫn còn, nút "Gửi lại" và lối "Học từ bài 1". App không tự đưa ra chặng.
- [ ] Khi bài còn gửi lại được mà bấm nút đóng, nút quay lại của máy hay "Học từ bài 1" ở màn "Chưa xếp được chặng" thì app hỏi bằng cùng hộp đó, nút ở lại ghi "Ở lại".
- [ ] Khi bấm nút ở lại thì hộp đóng, bài vừa làm còn nguyên. Khi bấm "Học từ bài 1" trong hộp thì app lưu chỗ bắt đầu là bài 1 (lời gọi b, mục 6, `supersedes` có `placementId` đang chờ) rồi vào bài 1; từ lúc bấm, kết quả xếp chặng về sau bị bỏ qua, hộp giữ nguyên, nút hiện đang xử lý, nút ở lại và nút quay lại của máy không bấm được. Lưu lỗi thì hộp đóng, app ở màn "Chưa xếp được chặng" với dòng báo như KB-6 (nút vẫn ghi "Học từ bài 1", không đổi thành "Thử lại"), và bài vừa làm vẫn gửi lại được. Người học đã có tiến độ thì về trang Học như KB-6.
- [ ] Khi chỉ còn cách làm lại (`incomplete_placement`, ở lát 2 cả `placement_expired`) thì màn "Chưa xếp được chặng" nói bài vừa làm không dùng được nữa, không nói câu trả lời vẫn còn; nút chính là "Làm lại bài kiểm tra", vẫn có lối "Học từ bài 1". Lúc này không hỏi lại, vì không còn gì để mất; bấm nút đóng hay quay lại thì về màn điểm bắt đầu.
- [ ] Khi bấm "Gửi lại" thì gửi đúng bài đó, không phải làm lại; gửi nhiều lần cũng ra một kết quả.
- [ ] Khi lỗi kết nối thì thông báo mất mạng chung hiện trước; thông báo đóng thì app tự gửi lại một lần. Chỉ áp cho lần nộp bài, không áp khi lỗi là của lần lưu "Học từ bài 1".
- [ ] Khi máy chủ không còn bộ câu đó thì như "Bài kiểm tra đã hết hạn" ở KB-10; rời màn đó không hỏi lại.
- [ ] Khi hệ thống đóng app lúc này rồi mở lại từ danh sách app gần đây thì vẫn gửi lại được.

### Nhóm C. Chung

### KB-13. Dùng được trên máy nhỏ, chữ lớn, chế độ tối và với trình đọc màn hình

Tiêu chí chấp nhận:

- [ ] Khi dùng máy màn hình nhỏ (360 x 640) thì mọi màn cuộn được tới hết, nút chính luôn thấy và không che chữ nào sau khi cuộn hết.
- [ ] Khi đặt cỡ chữ của máy ở 200% trên máy 360 x 640 thì không chữ nào bị cắt hay đè nhau; hai nút cạnh nhau ở câu hỏi xếp chồng lên nhau khi không đủ chỗ.
- [ ] Khi xoay ngang máy thì mọi màn cuộn được tới hết, nút chính vẫn bấm được.
- [ ] Khi bật chế độ tối thì bảy màn khớp bản thiết kế tối.
- [ ] Khi dùng TalkBack ở màn mục tiêu thì mỗi mức đọc thành một câu, ví dụ "10 phút, 1 tới 2 bài, đã chọn", và bốn mức là một nhóm chọn một.
- [ ] Khi dùng TalkBack thì các hình trang trí (bốn đường thanh, dãy ô chặng) không được đọc; "Bước 1/2" đọc là "Bước 1 trên 2".
- [ ] Khi sang câu sau thì TalkBack đọc số câu rồi đề bài, và không lộ câu trước đúng hay sai. Câu hỏi về cách đọc theo ngoại lệ ở spec `lesson`, KB-43.
- [ ] Khi có kết quả xếp chặng hay hiện lỗi thì TalkBack tự đọc dòng đầu. Thanh đúng của mỗi chặng đọc bằng số, không đọc từng ô.

### KB-14. Tắt phần mở đầu từ xa

Tiêu chí chấp nhận:

- [ ] Khi cờ `feature_onboarding_enabled` tắt, hay chưa biết sau thời gian chờ ở KB-4, thì app vào thẳng trang Học như hiện nay: mục tiêu 10 phút, bắt đầu từ bài 1, không có lời gọi máy chủ nào của phần mở đầu.
- [ ] Khi trang Học hay bài học đang tắt thì phần mở đầu cũng không hiện.
- [ ] Khi bật cờ sau một thời gian tắt thì người đã có tiến độ không thấy phần mở đầu.
- [ ] Khi `feature_onboarding_enabled`, `feature_placement_enabled`, `feature_path_enabled` hay `feature_lesson_enabled` tắt lúc người học đang ở giữa phần mở đầu thì mọi nút vẫn chạy và họ làm tới hết. App đọc bốn cờ một lần lúc quyết định có vào phần mở đầu; giá trị mới áp từ lần mở sau. Ra khỏi phần mở đầu thì trang Học và bài học tự theo cờ của chúng.

## 4. Giao diện

- **Thiết kế:** đã có trong repo, [design/README.md](design/README.md): đủ 7 màn, mỗi màn có bản sáng và bản tối, kèm số liệu và bảng chữ. Khung nhỏ không có ảnh trong gói, dựng theo mục 6 của gói.
- **Các màn hình:**

| Màn hình | Mục đích | Kịch bản liên quan |
| --- | --- | --- |
| `GoalScreen_default` | Chọn mục tiêu, sẵn 10 phút | KB-1, KB-2, KB-5 |
| `GoalScreen_selected` | Đã đổi sang mức khác | KB-2 |
| `StartPointScreen_default` | Mới bắt đầu hay kiểm tra đầu vào | KB-1, KB-3, KB-6 |
| `PlacementScreen_loading` | Đang tải bài kiểm tra | KB-8 |
| `PlacementScreen_question` | Một câu hỏi | KB-9 |
| `PlacementScreen_result` | Chặng được xếp và lý do | KB-11 |
| `PlacementScreen_error` | Không tải được bài kiểm tra | KB-8 |

Trạng thái có trong kịch bản mà chưa có màn thiết kế, dựng bằng thành phần có sẵn:

| Trạng thái | Cách dựng |
| --- | --- |
| Một màn khi tắt bài kiểm tra | Như `GoalScreen_default`, bỏ "Bước 1/2", nút "Học bài 1" |
| Đang lưu, chưa lưu được lựa chọn | Nút ở trạng thái đang xử lý; dòng báo trên nút |
| Hỏi lại khi thoát bài kiểm tra | Như `LessonScreen_exit-dialog`, lời khác |
| Câu cần nghe, không phát được tiếng | Như câu nghe của bài học (`LessonScreen_sound-missing`, `LessonScreen_sound-skip`) |
| Đang xếp chặng, chưa xếp được, hết hạn, chưa có bài kiểm tra | Như `PlacementScreen_loading` và `PlacementScreen_error`, lời khác |
| Xếp vào chặng 1, đạt hết phần đã kiểm, không đủ câu | Như `PlacementScreen_result`, lời theo bảng ở KB-11 |

**Chỗ thiết kế lệch spec:**

| Thiết kế | Spec theo |
| --- | --- |
| "Đổi lúc nào cũng được trong Cài đặt", nhưng danh sách mục của `SettingsScreen_default` không có mục tiêu ngày | Spec `profile` phải thêm mục này; chưa có thì ẩn dòng chữ (KB-2) |
| `GoalScreen` khung nhỏ: nút đáy cắt ngang dòng "Đổi lúc nào..." | Phần trên cuộn được, cuộn hết thì đọc đủ (KB-13) |
| Không có dòng về mã khách và chính sách riêng tư | Thêm vào phần cuộn được của màn mục tiêu (KB-2, câu hỏi 1) |
| "Không chắc thì chọn 'Tôi chưa học'" | "Chưa học thì chọn 'Tôi chưa học'", để người biết lờ mờ không tự hạ bậc |
| "12 câu", "Đang tải 12 câu hỏi" | "Tối đa 12 câu", "Đang tải câu hỏi", vì bài có thể dừng sớm |
| "Vẫn chọn được chặng thấp hơn", nhưng màn kết quả chỉ có "Bắt đầu từ chặng 1" | Chữ ở màn điểm bắt đầu đổi thành "Làm xong vẫn chọn học từ đầu được". Các chặng trước chặng được xếp vốn đã mở, nên không cần bảng chọn chặng |
| Khung nhỏ bỏ hai dòng "Chỉ nghe, đọc và nghĩa" và "Vẫn chọn được chặng thấp hơn" | Giữ hai dòng, màn cuộn; người học cần biết sẽ có câu nghe |
| Kết quả ghi "Còn 4 câu sai hoặc chưa học" | Lời theo bảng ở KB-11, không có chữ "sai" |
| Màn kết quả luôn có "Bắt đầu từ chặng 1" | Bỏ khi được xếp vào chặng 1 |
| Lời lỗi nói "rồi thi vượt chặng sau" | Chỉ nói khi bài thi vượt đã có |
| Dãy bốn ô chặng ở `StartPointScreen` | Hình trang trí, không phải số chặng thật |
| Đề xuất, mục 7.6, ghi không dựng bản tối; gói thiết kế có đủ bản tối | Dùng bản tối để đối chiếu |

## 5. Quảng cáo

**Màn hình không có quảng cáo (nếu spec muốn giữ):** mọi màn. Bản 1 không có quảng cáo (ADR-1006).

| Vị trí | Định dạng | Màn hình | Khi nào hiển thị | Giới hạn tần suất | Khóa bật tắt |
| --- | --- | --- | --- | --- | --- |
| Không có | | | | | |

## 6. Dữ liệu và phân tích

**Dữ liệu lưu trên máy:** thêm một mốc chưa có trong bảng ở ADR-1001, mục 1; plan phải nêu lại.

| Dữ liệu | Mục đích | Giữ trong bao lâu |
| --- | --- | --- |
| Mốc "đã xong phần mở đầu", gắn với người học | Không hỏi máy chủ ở mỗi lần mở app | Tới khi đăng xuất, xóa tài khoản, mất hẳn phiên hay xóa dữ liệu app |
| Mức đang chọn, mã bộ câu, các câu đã trả lời, kết quả xếp chặng, mã của mọi lần lưu chỗ bắt đầu chưa rõ kết quả | Trở lại đúng chỗ khi hệ thống đóng app | Chỉ trong trạng thái tạm mà hệ thống giữ cho màn hình; tắt hẳn app là mất |
| Phiên khách và khóa chống trùng khi tạo khách | Theo ADR-1003 | Theo ADR-1003 |

**Dữ liệu cá nhân đi qua:** mục tiêu ngày, câu trả lời bài kiểm tra và chặng được xếp, gắn với mã khách hay tài khoản. Không hỏi tên, tuổi, email, lý do học, vị trí, danh bạ. Không ghi câu trả lời, mã khách hay mã bộ câu vào log. Xóa dữ liệu hay xóa tài khoản thì máy chủ xóa cả ba thứ trên (ADR-1003). Data safety khai phần này cùng tiến độ học.

**Sự kiện phân tích:** đây là đề xuất; `goal_selected` và `placement_completed` lấy từ mục 9 của bản đề xuất app, phần còn lại do AI thêm (câu hỏi 5). Chỉ có hiệu lực khi spec được xác nhận. Không kèm mã người học hay câu trả lời.

| Tên sự kiện | Khi nào ghi | Tham số | Dùng để trả lời câu hỏi gì |
| --- | --- | --- | --- |
| `goal_selected` (đề xuất) | Lưu được mục tiêu ở phần mở đầu, một lần | `goal` (5, 10, 15, 20) | Mức chọn sẵn có hợp không |
| `placement_started` (đề xuất) | Vào câu 1; làm tiếp sau khi hệ thống đóng app thì không ghi lại | Không có | Bao nhiêu người mới đã biết một ít |
| `placement_exited` (đề xuất) | Xác nhận thoát giữa bài | `question_index`, đếm từ 1 | Bỏ ở câu nào |
| `placement_completed` (đề xuất) | Có kết quả xếp chặng, một lần mỗi bộ câu | `start_unit`, `answered_count`, `not_learned_count` | Bài kiểm tra xếp có hợp không, dừng sớm nhiều không |
| `onboarding_completed` (đề xuất) | Rời phần mở đầu để vào bài hay trang Học, một lần | `start`: `beginner`, `placement`, `placement_from_start` (được xếp cao hơn mà chọn học từ đầu), `signed_in` | Bao nhiêu người đi hết phần mở đầu, theo lối nào |

Người mở app lần đầu đếm bằng sự kiện `first_open` sẵn có của Firebase.

**Quyền của app và dịch vụ bên ngoài:** Không có. Phần mở đầu không xin quyền thông báo (ADR-1005) hay micro (ADR-1002).

### Ranh giới giữa app và máy chủ

| Phần | App làm | Máy chủ (dev) làm |
| --- | --- | --- |
| Khi nào hiện | Đọc mốc trên máy; không có mốc mà có phiên thì hỏi máy chủ | Cho biết người học đã xong phần mở đầu chưa |
| Mục tiêu | Hiện bốn mức, gửi mức đã chọn | Lưu, trả trong lộ trình; người chưa chọn thì là 10 |
| Bộ câu kiểm tra | Tải, kiểm đủ câu đủ file, hiện | Chọn câu theo chặng, từ các dạng app hiểu; đổi bộ câu mỗi lần lấy |
| Chấm từng câu | Chấm trên máy như bài học | Không tin riêng kết quả của app khi có đáp án gửi kèm: chấm lại theo đáp án |
| Dừng sớm | Dừng ở cuối nhóm câu dưới mức cần đạt, theo số trong bộ câu | Kiểm các nhóm gửi lên đủ câu, đúng thứ tự; chấm lệch với app thì vẫn xếp chặng |
| Xếp chặng | Chỉ hiện | Tính, lưu, đánh dấu các chặng trước là đã vượt |
| Tạo khách | `:core:api` tự làm ở lời gọi đầu cần phiên, feature không gọi riêng. Lấy nonce và đăng nhập Google không cần phiên, không tạo khách | Cấp mã khách và phiên (ADR-1003); nhận hai lời gọi lấy nonce, đăng nhập khi chưa có khách |

### Hợp đồng dữ liệu, bản đầu

Viết theo nguyên tắc của [lesson-contract.md](../../research/lesson-contract.md), đủ để làm bản giả ở `:core:api-fake`. Spec này là bản gốc của năm lời gọi; mục 8.4 của tài liệu đó dẫn tới đây, không chép lại. Trường có thể `null` thì vẫn phải có mặt. Trường lạ thì app bỏ qua.

Năm lời gọi mới. Cột lỗi chỉ ghi lỗi riêng; lỗi mạng, 401, 429, 5xx theo ADR-1001, mục 7.

| Lời gọi | Gửi | Trả | Lỗi riêng |
| --- | --- | --- | --- |
| a. Hỏi trạng thái mở đầu | Không có | `completed`, `dailyGoalMinutes` | Không có |
| b. Lưu chỗ bắt đầu: bài 1, hay chặng đã xếp | `requestId`, `dailyGoalMinutes`, `placementId`, `supersedes` | Chỗ bắt đầu | `invalid_goal`, `placement_expired` |
| c. Lấy bài kiểm tra | `supportedTypes`; thêm `placementId` khi lấy lại bộ câu cũ | Bộ câu | `placement_unavailable`, `placement_expired` |
| d. Nộp bài kiểm tra | `placementId`, `dailyGoalMinutes`, `results`, `omitted`, `supersedes` | Chỗ bắt đầu, kèm lý do | `placement_expired`, `incomplete_placement`, `invalid_goal` |
| e. Đổi mục tiêu ngày, cho Cài đặt của `profile` | `requestId`, `dailyGoalMinutes` | `dailyGoalMinutes` | `invalid_goal` |

Câu trả lời của lời gọi đăng nhập Google (ADR-1003) thêm trường `onboardingCompleted`, để app biết về trang Học hay làm tiếp phần mở đầu.

**a. Hỏi trạng thái mở đầu.** `{ "completed": false, "dailyGoalMinutes": 10 }`. `completed` là `true` khi đã có lời gọi b hay d thành công, hoặc người học đã có tiến độ: có kết quả của ít nhất một bài, hay đã vượt ít nhất một chặng bằng thi.

**b. Lưu chỗ bắt đầu.**

```json
{ "requestId": "0c9f5a52-5f0e-4c57-9d5e-7f6f0a8a1b11", "dailyGoalMinutes": 10, "placementId": null, "supersedes": [] }
```

```json
{
  "startApplied": true,
  "dailyGoalMinutes": 10,
  "startUnitId": "hsk1-u01",
  "startLessonId": "hsk1-u01-l01"
}
```

- `placementId` là `null`: học từ bài 1. Dùng cho "Học bài 1", "Bỏ qua, học từ bài 1" và "Bắt đầu từ chặng 1" ở màn kết quả. Gọi sau lời gọi d thì thay chặng đã xếp.
- `placementId` có giá trị: chọn lại chặng mà lời gọi d đã xếp cho mã đó, kể cả khi bộ câu đã hết hạn. Chỉ dùng để xác nhận lại khi một lần lưu "học từ bài 1" lỗi không rõ kết quả (KB-11, KB-12). Mã chưa có kết quả thì trả `placement_expired`.
- Lời gọi b và d chỉ đặt hay bỏ trạng thái vượt do chính bài kiểm tra đầu vào tạo ra, không đụng chặng đã vượt bằng thi (spec `path`, KB-10).
- Người học đã có tiến độ: lưu mục tiêu, không đổi chỗ học, trả `startApplied` là `false`. App vào trang Học kèm câu giải thích (KB-6).
- `supersedes` là danh sách mọi lần chọn trước mà app chưa biết kết quả: `requestId` của lời gọi b, `placementId` của lời gọi d. Không có thì danh sách rỗng. Lời gọi d cũng có trường này. Lời gọi đã bị nêu tên mà tới máy chủ sau thì máy chủ không áp nữa và trả chỗ bắt đầu hiện tại, nên lựa chọn sau cùng luôn thắng. Riêng lời gọi d tới sau vẫn được chấm và giữ kết quả, chỉ không đổi chỗ học; câu trả lời của nó luôn là chặng đã chấm, và `startApplied` chỉ là `false` khi người học đã có tiến độ.
- Gửi lại cùng `requestId` thì trả đúng câu trả lời cũ. Người học đổi mức rồi chạm lại thì app dùng `requestId` mới.

**c. Lấy bài kiểm tra.** `words` và `exercises` đúng dạng ở mục 2 và 3 của `lesson-contract.md`. Mẫu rút gọn còn một câu mỗi chặng; bộ thật có 6 câu mỗi chặng:

```json
{
  "schemaVersion": 1,
  "placementId": "pl_5d2c9b7e",
  "hskLevel": 1,
  "passPercent": 80,
  "minCountedQuestions": 1,
  "units": [
    { "unitId": "hsk1-u01", "number": 1, "title": "Chào hỏi", "exerciseIds": ["p01"] },
    { "unitId": "hsk1-u02", "number": 2, "title": "Hỏi và trả lời", "exerciseIds": ["p07"] }
  ],
  "words": [
    {
      "id": "w_nihao",
      "hanzi": "你好",
      "syllables": [
        { "hanzi": "你", "pinyin": "nǐ", "initial": "n", "final": "i", "tone": 3 },
        { "hanzi": "好", "pinyin": "hǎo", "initial": "h", "final": "ao", "tone": 3 }
      ],
      "meaning": "xin chào",
      "sinoVietnamese": null,
      "audio": "audio/w_nihao.a1b2c3d4.m4a",
      "hskLevel": 1
    },
    {
      "id": "w_shenme",
      "hanzi": "什么",
      "syllables": [
        { "hanzi": "什", "pinyin": "shén", "initial": "sh", "final": "en", "tone": 2 },
        { "hanzi": "么", "pinyin": "me", "initial": "m", "final": "e", "tone": 5 }
      ],
      "meaning": "cái gì",
      "sinoVietnamese": null,
      "audio": "audio/w_shenme.c3d4e5f6.m4a",
      "hskLevel": 1
    }
  ],
  "exercises": [
    {
      "id": "p01",
      "type": "choose_meaning",
      "wordIds": ["w_nihao"],
      "skill": "listening",
      "prompt": { "audio": "audio/w_nihao.a1b2c3d4.m4a", "hanzi": "你好" },
      "payload": {
        "promptMode": "listen",
        "options": [
          { "id": "a", "text": "xin chào" },
          { "id": "b", "text": "tạm biệt" },
          { "id": "c", "text": "cảm ơn" }
        ],
        "answer": ["a"]
      }
    },
    {
      "id": "p07",
      "type": "choose_meaning",
      "wordIds": ["w_shenme"],
      "skill": "reading",
      "prompt": { "audio": "audio/w_shenme.c3d4e5f6.m4a", "hanzi": "什么" },
      "payload": {
        "promptMode": "hanzi",
        "options": [
          { "id": "a", "text": "ai" },
          { "id": "b", "text": "cái gì" },
          { "id": "c", "text": "ở đâu" }
        ],
        "answer": ["b"]
      }
    }
  ]
}
```

- `units` theo thứ tự trên lộ trình, bắt đầu từ chặng 1, liền nhau, chỉ gồm chặng miễn phí. Tổng số câu không quá 12. Bản 1: hai chặng, mỗi chặng 6 câu, `passPercent` là 80, `minCountedQuestions` là 4.
- Mỗi câu thuộc đúng một chặng. Dạng được dùng: `choose_meaning`, `true_false`, `choose_image`, `choose_pinyin`, `tone_contrast`. Mọi câu có ít nhất ba lựa chọn, trừ tối đa một câu hai lựa chọn ở mỗi chặng, tính gộp `true_false` và `tone_contrast`, để đoán bừa khó đạt.
- Khác bài học: máy chủ chỉ chọn câu thuộc `supportedTypes`, không đủ câu thì trả `placement_unavailable`. Có câu app không đọc được thì app coi cả bộ câu là không dùng được.
- `placementId` giữ ít nhất 24 giờ từ lúc lấy, chỉ người học đã lấy mới dùng được. Lấy lại theo mã thì trả đúng bộ câu cũ; không còn thì `placement_expired`.

**d. Nộp bài kiểm tra.** Ví dụ của bộ đủ 12 câu, rút gọn phần `results`:

```json
{
  "placementId": "pl_5d2c9b7e",
  "dailyGoalMinutes": 10,
  "results": [
    { "exerciseId": "p01", "outcome": "correct", "answer": ["a"] },
    { "exerciseId": "p07", "outcome": "not_learned", "answer": [] }
  ],
  "omitted": [],
  "supersedes": []
}
```

```json
{
  "placementId": "pl_5d2c9b7e",
  "startApplied": true,
  "dailyGoalMinutes": 10,
  "startUnitId": "hsk1-u02",
  "startUnitNumber": 2,
  "startUnitTitle": "Hỏi và trả lời",
  "startLessonId": "hsk1-u02-l01",
  "reason": "below_threshold",
  "units": [
    { "unitId": "hsk1-u01", "number": 1, "title": "Chào hỏi", "correct": 5, "counted": 6 },
    { "unitId": "hsk1-u02", "number": 2, "title": "Hỏi và trả lời", "correct": 2, "counted": 6 }
  ]
}
```

- `outcome`: `correct`, `wrong`, `not_learned`. `not_learned` là "Tôi chưa học", chỉ có ở bài kiểm tra này, `answer` rỗng.
- `omitted`: như mục 5 của `lesson-contract.md`, chỉ dùng lý do `asset_unavailable`, cho câu người học bỏ qua vì không phát được tiếng. Câu này ra khỏi cả tử và mẫu.
- App gửi đủ câu của các nhóm đã làm, không gửi câu của nhóm chưa tới. Chỉ khi thiếu câu trong một nhóm hay nhảy nhóm thì máy chủ trả `incomplete_placement`. Máy chủ chấm lệch với app thì vẫn xếp luôn theo luật dưới, chỉ trên các nhóm đã nhận: nhóm cuối đạt mà còn nhóm chưa làm thì xếp vào chặng kế, `reason` là `all_passed`. `units` trong câu trả lời chỉ gồm các chặng đã xét.
- **Luật xếp chặng:** đi từ chặng thấp. Chặng có ít hơn `minCountedQuestions` câu được tính thì dừng, xếp vào chặng đó, `reason` là `not_enough_answers`. Số câu đúng chia số câu được tính, chưa làm tròn, dưới `passPercent` thì dừng, xếp vào chặng đó, `reason` là `below_threshold`. Đạt hết thì xếp vào chặng miễn phí ngay sau, `reason` là `all_passed`; không có chặng nào như vậy thì chỗ bắt đầu là bài đầu của chặng cuối đã kiểm, chặng này cũng coi là đã vượt, `reason` là `no_next_unit`. Với 6 câu thì 5 câu đúng là đạt, 4 câu là chưa.
- App dừng sớm theo đúng hai phép so đầu của luật này, trên số đúng mà app chấm. Kết quả hiện ra luôn là của máy chủ.
- `reason` lạ thì app vẫn hiện chặng được xếp, bỏ câu lý do riêng.
- `placementId` là mã chống trùng: nộp lại cùng mã thì trả đúng kết quả cũ, kể cả khi người học đã chọn học từ đầu, và không đổi chỗ học lần nữa; muốn chọn lại chặng đã xếp thì dùng lời gọi b. Bộ câu hết hạn, câu trả lời từng câu đã xóa, thì vẫn trả kết quả đó.
- Người học đã có tiến độ thì như lời gọi b: `startApplied` là `false`, không đổi chỗ học.
- Nộp thành công là xong phần mở đầu. Các chặng trước chặng được xếp, và cả chặng cuối khi `no_next_unit`, có `state` là `skipped` (mục 8.1 của `lesson-contract.md`). Không tính phút học, không tính chuỗi ngày, không thêm lịch ôn.

**App xử lý lỗi riêng:**

| Mã lỗi | App làm |
| --- | --- |
| `invalid_goal` | Ghi log, hiện như máy chủ lỗi. Chỉ xảy ra khi hai bên lệch danh sách mức |
| `placement_unavailable` | Màn "Chưa làm được bài kiểm tra lúc này" (KB-8) |
| `placement_expired` | "Bài kiểm tra đã hết hạn", làm lại hay học từ bài 1 (KB-10) |
| `incomplete_placement` | Ghi log, hiện "Chưa xếp được chặng" như KB-12 nhưng nút chính là "Làm lại bài kiểm tra", vì gửi lại cũng không được. Chỉ xảy ra khi app gửi thiếu |

**Khi gộp khách vào tài khoản Google** (ADR-1003, mục 4): tài khoản đã xong phần mở đầu thì giữ mục tiêu của tài khoản; chưa xong thì nhận mục tiêu và chỗ bắt đầu của khách. Chặng đã vượt ở bên nào cũng được giữ là đã vượt.

**Bản giả phải làm được:** người mới chưa có tiến độ, khác với lộ trình mẫu đang có sẵn vài bài đã xong; nhớ mục tiêu và chỗ bắt đầu qua các lần mở app; từng `reason` ở trên; tài khoản đã xong và chưa xong; lỗi mạng, lỗi máy chủ và từng mã lỗi riêng; `startApplied` là `false`; người chỉ mới vượt chặng bằng thi; mất câu trả lời sau khi máy chủ đã lưu. Phải có test cho ba chuỗi: mất câu trả lời của "Bắt đầu từ chặng 1" rồi bấm "Học chặng 2"; mất câu trả lời của bài nộp, rồi của "Học từ bài 1", rồi "Gửi lại" và "Học chặng 2"; bài nộp tới máy chủ sau khi "Học từ bài 1" đã lưu.

## 7. File tĩnh trên R2

| Nhóm file | Dung lượng ước tính | Khi nào tải | Khi không tải được |
| --- | --- | --- | --- |
| Âm thanh và hình của bài kiểm tra | Dưới 1 MB (ước lượng, chưa đo) | Khi mở bài kiểm tra, tải đủ mới cho làm | Màn lỗi, thử lại hoặc học từ bài 1 (KB-8) |

Hai màn đầu không tải file nào; hình do app vẽ.

## 8. Cờ tính năng

| Tên cờ | Mặc định | Ý nghĩa |
| --- | --- | --- |
| `feature_onboarding_enabled` | tắt | Bật để hiện phần mở đầu ở lần đầu. Tắt thì vào thẳng trang Học. Bản staging bật sẵn |
| `feature_placement_enabled` | tắt | Bật để có màn điểm bắt đầu và bài kiểm tra đầu vào. Tắt thì phần mở đầu chỉ còn chọn mục tiêu rồi "Học bài 1". Chỉ có tác dụng khi cờ trên bật. Bản staging bật từ lát 2 |

Không thêm tham số từ xa. Số câu, số chặng, mức 80% nằm trong bộ câu do máy chủ trả; bốn mức mục tiêu và mức chọn sẵn nằm trong app vì đi cùng chữ "khoảng mấy bài".

## 9. Câu hỏi còn mở

Câu hỏi nằm ở cuối mục, sau phần đã chốt.

### Việc AI đã tự chốt

Dev giao AI tự quyết (ADR-1008). Đổi dòng nào thì ghi vào đây trước khi xác nhận spec.

| Việc | Quyết định | Lý do |
| --- | --- | --- |
| Lúc tạo khách | Ở lời gọi máy chủ đầu tiên, tức khi chạm "Học bài 1" hay "Kiểm tra đầu vào" | Hai màn đầu hiện ngay, không chờ mạng; người chỉ mở xem rồi thoát hay người đăng nhập tài khoản cũ không để lại khách bỏ hoang |
| Không lưu được lựa chọn | Ở lại màn đó, cho thử lại; không cho vào bài với lựa chọn chưa lưu | Bài học cũng cần chính máy chủ đó, nên vào tiếp cũng không học được |
| Biết đã xong phần mở đầu | Máy chủ giữ sự thật, máy giữ một mốc để khỏi hỏi lại mỗi ngày | Mở app hằng ngày không chậm thêm; đổi máy hay đăng nhập vẫn đúng |
| Hỏi máy chủ mà không được | Vào trang Học | Người đã học không bị bắt làm lại từ đầu vì một lỗi mạng |
| Chưa có cấu hình từ xa ở lần mở đầu | Chờ ở màn loading tối đa 5 giây; hết giờ thì vào trang Học, không ghi mốc | Không chờ thì bản production coi cờ là tắt ở lần mở đầu, và người mới không bao giờ thấy phần mở đầu |
| Ai xếp chặng | Máy chủ. App chỉ dùng cùng luật để biết lúc nào dừng | Chỗ mở khóa do máy chủ giữ (ADR-1001); đổi luật không phải cập nhật app |
| Dừng sớm | Dừng ở cuối nhóm câu đầu tiên dưới 80% | Kết quả đã rõ; người mới không phải qua sáu câu khó hơn nữa mới được học. Dừng cuối nhóm để con số ở màn kết quả trọn vẹn |
| "Tôi chưa học" | Tính như chưa biết, ghi riêng, sang câu sau ngay | Không phải đoán bừa; đoán trúng thì bị xếp cao hơn sức |
| Báo đúng sai trong lúc làm | Không báo | Đây là bài đo, không phải bài học; báo sai liên tiếp ở phút đầu dễ làm nản. Nhờ vậy không cần đáp án và giải thích |
| Quay về câu trước | Không có | Ít nút, bài ngắn |
| Câu chưa biết của bài kiểm tra | Không vào ôn tập hay sổ lỗi sai | Người học chưa học các từ đó trong app; ngày đầu không nên có thẻ "từ đến hạn". Khác bài thi vượt, nơi người học đang học chính chặng đó |
| Phút học, chuỗi ngày | Bài kiểm tra không tính | Chuỗi ngày tính theo bài học và lượt ôn |
| Nộp bài là xong phần mở đầu | Xếp ngay vào chặng được đề nghị; chọn học từ đầu thì mới gọi thêm một lần | Tắt app ở màn kết quả không mất ba phút vừa làm; nút chính vào bài ngay, không phải lưu thêm, trừ khi cần xác nhận lại (KB-11) |
| Thoát giữa bài kiểm tra | Không lưu, có hỏi khi đã qua ít nhất một câu | Theo đề xuất là không lưu; một lần chạm nhầm nút quay lại không nên làm mất 10 câu |
| Hệ thống đóng app giữa bài | Mở lại từ danh sách app gần đây thì làm tiếp; mở từ đầu thì làm lại | Không phải lưu thêm loại dữ liệu nào xuống máy; bài chỉ khoảng 3 phút |
| Xếp cao nhất tới đâu | Chặng ngay sau các chặng đã kiểm, chỉ trong phần miễn phí | Không xếp vào chỗ chưa kiểm; không biến bài kiểm tra thành lời mời mua |
| Làm lại bài kiểm tra sau khi vào học | Không có ở bản 1 | Thi vượt chặng đã lo việc này |
| Tắt bài kiểm tra thì bỏ màn điểm bắt đầu | Còn một màn | Câu hỏi chỉ có một câu trả lời là một chạm thừa |
| Cờ riêng cho bài kiểm tra | Có | Phát hành được phần chọn mục tiêu trước; bài kiểm tra xếp sai hàng loạt thì tắt được ngay mà không mất phần mở đầu |
| Nơi sửa mục tiêu | Cài đặt của feature `profile`, dùng lời gọi e. Mục tiêu mới áp ngay cho hôm nay, không đụng chuỗi ngày | Đề xuất ghi "Đổi được trong Cài đặt"; chuỗi ngày tính theo bài đã xong, không theo mục tiêu |
| Câu hỏi dùng phần nào của app | Dùng lại dạng câu, cách phát tiếng và cách chấm của `:core:exercise`; thêm một cách chạy mới: chọn, đi tiếp, không báo đúng sai, không làm lại, dừng theo nhóm | Feature không phụ thuộc nhau (ADR-0001); câu hỏi trông và chấm giống bài học |

### Mâu thuẫn đã thấy và cách xử lý trong spec này

Chỗ lệch của thiết kế nằm ở bảng cuối mục 4.

| Chỗ lệch | Spec theo |
| --- | --- |
| `lesson-contract.md`, mục 6, ghi lời gọi lấy bài kiểm tra "trả thêm chỗ bắt đầu"; lúc lấy bài thì chưa ai trả lời | Chỗ bắt đầu trả ở lời gọi nộp bài (d) |
| `lesson-contract.md`, mục 1, ghi máy chủ không lọc câu theo dạng app hiểu | Bài kiểm tra là ngoại lệ: thiếu câu thì con số 80% không còn đúng, mà máy chủ thay được câu khác cùng chặng |
| Đề xuất, mục 7, ghi thoát giữa chừng thì về màn chọn điểm bắt đầu, không nói có hỏi lại không | Có hỏi, khi đã qua ít nhất một câu |
| Đề xuất ghi lần đầu "chọn mục tiêu, Tiếp tục, Mới bắt đầu: ba chạm"; mức 10 phút đã chọn sẵn nên thực ra chỉ cần hai chạm | Ba chạm là mức tối đa, tính cả một lần đổi mức |
| ADR-0003 ghi khi cờ tắt thì ViewModel bỏ qua mọi hành động | Ngoại lệ có chủ ý, như màn loading: cờ chỉ quyết định lúc vào phần mở đầu, đọc một lần. Bỏ qua hành động giữa chừng thì nút chết và người mới kẹt (KB-14) |
| ADR-1003, mục 5 và 6, ghi đăng xuất hay xóa tài khoản xong thì "tạo khách mới" | Hiểu là máy trở về lúc chưa có phiên; khách mới tạo ở lời gọi đầu cần phiên, đúng mục 1 của ADR đó |

### Thứ tự làm đề xuất

Số lát ở đây là của `onboarding`. Mỗi lát chạy được trên bản staging với máy chủ giả.

| Lát | Nội dung | Kịch bản | Cần có trước |
| --- | --- | --- | --- |
| 1 | Một màn: chọn mục tiêu rồi "Học bài 1" vào thẳng bài. Lời gọi a và b, mốc trên máy, hai cờ, máy chủ giả cho người mới. Chờ cấu hình từ xa ở màn loading: đổi `LoadingViewModel` của `:feature:loading`, chỗ `:app` chọn màn sau loading, và `:core:config` để phân biệt "chưa biết" với "tắt". Chưa có lối đăng nhập và dòng "Đổi trong Cài đặt" | KB-1, KB-2, KB-4, KB-6, KB-7, KB-14, trừ các tiêu chí ở bảng dưới | `path` lát 1 và `lesson` lát 1 đã nối với nhau (T-020) |
| 2 | Màn điểm bắt đầu; bài kiểm tra từ tải tới xếp chặng, lời gọi c và d, cách chạy mới trong `:core:exercise`; thoát có hỏi lại | KB-3, KB-8, KB-9, KB-10, KB-11, KB-12 và phần lát 1 để lại, trừ các tiêu chí ở bảng dưới | `onboarding` lát 1; dạng chọn nghĩa và đúng sai (T-014, T-022); `path` lát 2 (T-023) để có lộ trình nhiều chặng và chặng "Đã vượt", mà T-023 cần `lesson` lát 2 |
| 3 | Làm tiếp sau khi hệ thống đóng app, bộ câu hết hạn | Phần lát 2 để lại ở KB-10 và KB-12 | `onboarding` lát 2 |
| 4 | Lối đăng nhập ở màn đầu, phần mở đầu sau đăng xuất và xóa tài khoản, dòng "Đổi trong Cài đặt" | KB-5, phần còn lại của KB-4 và KB-2 | `onboarding` lát 1; phần đăng nhập và Cài đặt của feature `profile` |

Tiêu chí để lại cho lát sau:

| Kịch bản | Tiêu chí | Lát |
| --- | --- | --- |
| KB-1 | "Tiếp tục" rồi "Học bài 1" qua hai màn; lát 1 chỉ có trường hợp tắt bài kiểm tra | 2 |
| KB-6, KB-7 | Phần của màn điểm bắt đầu và nút "Kiểm tra đầu vào" | 2 |
| KB-14 | `feature_placement_enabled` tắt giữa chừng | 2 |
| KB-10 | Hệ thống đóng app giữa bài | 3 |
| KB-12 | Hệ thống đóng app lúc chờ kết quả; bộ câu hết hạn. Ở lát 2, `placement_expired` xử như `incomplete_placement` | 3 |
| KB-2 | Dòng "Đổi lúc nào cũng được trong Cài đặt"; ẩn câu mã khách khi đã đăng nhập | 4 |
| KB-4 | Các dòng đăng nhập, đăng xuất, xóa tài khoản, xóa dữ liệu, mất hẳn phiên | 4 |

KB-13 áp cho mọi lát. Lát 2 và lát 4 làm song song được. Câu chọn hình và câu hỏi về cách đọc (chọn pinyin, phân biệt thanh) chỉ có trong bộ câu sau `lesson` lát 3; trước đó app không khai là hiểu các dạng này. Khi tách ticket, lát 2 chia thành: hợp đồng và máy chủ giả, cách chạy trong `:core:exercise`, màn điểm bắt đầu và các màn bài kiểm tra.

### Phụ thuộc

- ADR-1001, ADR-1003, ADR-1005, ADR-1006: đã `accepted`. Chưa thấy cần ADR mới.
- Spec `profile`, chưa viết: màn đăng nhập trả về kết quả cho phần mở đầu, mục sửa mục tiêu ngày trong Cài đặt.
- Spec `loading`, KB-4 ("mở thẳng vào màn hình chính" khi cờ tắt): thêm lần chờ cấu hình riêng của phần mở đầu, khi làm lát 1. Spec `network`, KB-1, ghi thêm là popup không hiện trong lần chờ này.
- Lộ trình đọc mục tiêu và chặng đã vượt từ máy chủ, nên spec `path` không phải đổi.

### Điều kiện phát hành

Không chặn việc viết code với dữ liệu giả. Thiếu một điều thì chưa mở cờ cho người dùng thật:

- Chốt màn đích khi cấu hình từ xa chưa tải được ở lần mở đầu: `feature_path_enabled` lúc đó cũng chưa biết, nên bản production không được rơi về màn mẫu.
- `feature_onboarding_enabled`: máy chủ thật có lời gọi a và b; lát 4 đã xong, để người đổi máy đăng nhập được ngay; có trang chính sách riêng tư và địa chỉ của nó đã khai trong app; người rành luật đã xem dòng báo về dữ liệu (câu hỏi 1); đã thử bản cài mới với cờ chỉ bật từ xa, thấy màn mục tiêu ở lần mở đầu tiên.
- `feature_placement_enabled`: máy chủ thật có lời gọi c và d; thi vượt chặng đã có và đang bật, để người bị xếp thấp có lối đi tiếp; có nội dung thật của ít nhất hai chặng; kho câu kiểm tra đã được người biết tiếng Trung duyệt. Mốc nội dung đầu tiên mới có một chặng, nên cờ này có thể mở sau cờ trên.

### Câu hỏi cho dev

1. **[Dữ liệu cá nhân] Màn đầu có nói về mã khách và chính sách riêng tư không?** Thiết kế chưa có.
   - Đề xuất của AI: có, một dòng ngắn trong phần cuộn được: "Tiến độ lưu bằng mã khách, không cần tên hay email. Chính sách riêng tư". Không thêm ô đánh dấu hay chạm nào. Lý do: app bắt đầu lưu dữ liệu học ở máy chủ ngay sau màn này, người học nên biết trước khi bắt đầu. Dòng này có đủ theo luật Việt Nam về dữ liệu cá nhân hay chưa thì cần người rành luật xem trước khi phát hành; AI không tự kết luận.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, kèm sửa đổi: người đã đăng nhập không thấy câu về mã khách, chưa có địa chỉ thì ẩn lối mở chính sách. Người rành luật phải xem trước khi phát hành. Đã báo dev, không chờ trả lời.
2. **[Dữ liệu cá nhân] Máy chủ giữ gì từ bài kiểm tra đầu vào?**
   - Đề xuất của AI: giữ chặng được xếp và số câu đúng theo chặng; xóa câu trả lời từng câu cùng lúc bộ câu hết hạn. Lý do: các phần sau chỉ cần chỗ bắt đầu, giữ ít thì ít phải bảo vệ. Muốn biết câu nào quá khó thì máy chủ cộng số đếm theo câu, không gắn với người học.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, kèm sửa đổi: kết quả xếp chặng vẫn giữ sau khi xóa câu trả lời, để nộp lại hay xác nhận lại vẫn đúng; xóa dữ liệu hay tài khoản thì xóa cả kết quả. Đã báo dev, không chờ trả lời.
3. **[Dữ liệu cá nhân] Khách đã chọn mục tiêu rồi đăng nhập vào tài khoản có sẵn tiến độ: giữ mục tiêu nào?**
   - Đề xuất của AI: giữ của tài khoản, không hỏi; chặng đã vượt ở bên nào cũng giữ. Lý do: đề xuất đã chốt là gộp không hỏi, và mục tiêu cũ là thứ người học đã quen; đổi lại chỉ mất một chạm trong Cài đặt.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất. Đã báo dev, không chờ trả lời.
4. **Máy chủ có nhận năm lời gọi ở mục 6 không, và bài kiểm tra có giữ hai chặng, mỗi chặng 6 câu không?**
   - Đề xuất của AI: có. App làm trước với máy chủ giả. Lý do: 6 câu mỗi chặng thì sai một câu do lỡ tay vẫn đạt; nhiều chặng hơn mà vẫn 12 câu thì mỗi chặng quá ít câu để tin. Người đã biết nhiều hơn thì vào chặng 3 rồi thi vượt tiếp. Số chặng và số câu là dữ liệu của bộ câu, đổi được mà không cập nhật app, miễn là không quá 12 câu.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất, kèm sửa đổi: lời gọi b nhận thêm `placementId` để xác nhận lại chặng đã xếp và `supersedes` để lựa chọn sau cùng thắng, chặng vượt bằng thi không bị bỏ, máy chủ chấm lệch với app thì vẫn xếp chặng.
5. **Có ghi thêm `placement_started`, `placement_exited`, `onboarding_completed` và hai tham số đếm câu của `placement_completed` không?** Bản đề xuất app chỉ có `goal_selected` và `placement_completed`.
   - Đề xuất của AI: có. Lý do: thiếu chúng thì không đo được hai trong ba chỉ số ở mục 1. Không sự kiện nào kèm mã người học hay câu trả lời.
   - Trả lời: AI theo ADR-1008, 2027-01-02: theo đề xuất. Đã báo dev, không chờ trả lời.

## 10. Lịch sử

| Ngày | Người | Nội dung |
| --- | --- | --- |
| 2027-01-02 | AI | Tạo bản đầu từ yêu cầu và đề xuất đã duyệt |
| 2027-01-02 | AI theo ADR-1008 | Sửa sau rà soát độc lập: chờ cấu hình từ xa ở lần mở đầu, xác nhận lại chặng khi mất câu trả lời, giữ chặng vượt bằng thi, chữ ở màn kết quả, bảng lát; trả lời năm câu hỏi. Đã rà lại phần đổi |
| 2027-01-02 | AI theo ADR-1008 | Chuyển `confirmed` sau ba lượt rà soát độc lập, không còn điểm chặn |
| 2027-01-02 | AI theo ADR-1008 | Sửa nhỏ khi tách ticket, giữ `confirmed`: thiết kế đã có trong repo; câu lý do ở KB-11 không lặp số câu đã có ở góc thẻ, nghĩa giữ nguyên |
| 2027-01-02 | AI theo ADR-1008 | KB-12, giữ `confirmed`: nói rõ lúc nào hỏi trước khi bỏ bài vừa làm, lời của hộp hỏi, và màn "Chưa xếp được chặng" khi chỉ làm lại được. Mục 6: spec là bản gốc của hợp đồng, `lesson-contract.md` mục 8.4 dẫn tới |
