---
feature: lesson
status: confirmed            # draft | confirmed | changed
owner: Nhật
product_owner: Nhật
requests:
  - requests/2027-01-01-bai-hoc.md
design: design/README.md     # chưa có trong repo, xem mục 4
created: 2027-01-01
confirmed: 2027-01-02
---

# SPEC: BÀI HỌC, CHẤM PHÁT ÂM VÀ KẾT QUẢ BÀI

<!--
Nguồn: docs/research/proposal.md (mục 5, 6, 7, 7.2 tới 7.5, 9, 12), docs/research/lesson-contract.md, ADR-1001, ADR-1002, ADR-1005, ADR-1007.
Kịch bản chia bốn nhóm để tách ticket: A khung chung, B từng dạng bài, C ghi âm và chấm, D kết quả bài.
Tên dạng `LessonScreen_correct` trong kịch bản là tên màn trong thiết kế. Nội dung tiếng Trung chỉ lấy từ docs/research/design-screens.md.
-->

## 1. Mục tiêu

- **Người dùng được gì:** học một bài ngắn, biết ngay đúng sai và vì sao, nói được thành tiếng và biết chỗ cần sửa. Dừng lúc nào cũng được, quay lại đúng câu đang làm.
- **Vì sao làm bây giờ:** bài học là lõi của app. Ba điểm khác biệt nằm ở đây: giải thích cho từng đáp án sai, âm Hán Việt có cảnh báo khi lệch nghĩa, và phản hồi phát âm chỉ ra chỗ sai bằng tiếng Việt.
- **Đo kết quả bằng gì:** tỷ lệ bài bắt đầu được học tới hết, tỷ lệ bài có ít nhất một câu nói được chấm, thời gian từ lúc dừng ghi tới lúc có điểm (mong đợi dưới 2 giây), tỷ lệ học xong bài 5. Các tỷ lệ chưa có số liệu để đặt mức; đặt mức sau bốn tuần đầu phát hành.

## 2. Phạm vi

**Trong phạm vi:**

- Khung chung của bài: tải bài, trả lời, đúng sai, làm lại, thoát và học tiếp, tra từ, báo lỗi câu, phần kiểu đề, vòng ôn câu sai.
- 15 dạng bài: thẻ giới thiệu, chọn nghĩa, chọn hình, chọn pinyin, phân biệt thanh, ghép cặp, đúng sai, xếp câu, điền từ, bỏ từ thừa, gõ pinyin, viết chữ, đọc theo, nói câu có từ ẩn, hội thoại.
- Xin quyền micro, ghi âm, chấm phát âm, hết lượt chấm, bỏ qua câu nói.
- Kết quả bài, chuỗi ngày, lời mời đăng nhập và lời mời nhắc học sau bài đầu.

**Ngoài phạm vi lần này:**

- Thẻ lật Quên và Nhớ: feature ôn tập.
- Lộ trình và các màn của bài thi vượt: spec `path`.
- Đăng nhập, cài đặt giờ nhắc và việc gửi thông báo mỗi ngày, màn gói trả phí: feature khác. Spec này chỉ có lời mời dẫn tới chúng.
- Hội thoại tự do với AI, đề thi thử có giờ, video trong bài, học không cần mạng, thiết kế riêng cho máy gập.

## 3. Kịch bản sử dụng

Ví dụ lấy từ nội dung mẫu: bài 3 "Đây là cái gì?" của chặng 2, 14 câu, rồi 5 câu kiểu đề.

**Cách gọi dùng trong mọi kịch bản:**

- **Câu đã xong:** đã trả lời đúng, hoặc đã hiện đáp án. Câu nói đã xong khi có kết quả chấm, đã tự so, hay đã bỏ qua. Câu của phần kiểu đề đã xong khi nộp bài. Sai lần đầu mà còn được làm lại thì câu **chưa** xong.
- Loa, chữ Hán đang che, pinyin và bảng nghĩa nào làm lộ đáp án thì chỉ mở khi câu đã xong.
- **Câu tính điểm:** mọi câu trừ thẻ giới thiệu, câu nói, và câu bị bỏ.
- **Bài đã chốt:** kết quả đã tính xong và được gửi đi (KB-36). Bài chốt ngay khi không còn câu tính điểm nào chờ làm **và** có ít nhất một câu tính điểm đã xong. Các trường hợp không có câu tính điểm nào đã xong:
  - Bài vốn chỉ có thẻ và câu nói, hay mọi câu tính điểm đều được bỏ bằng nút dành cho trình đọc màn hình: chốt khi tới hết bài.
  - Mọi câu tính điểm đều bị bỏ mà có câu vì lý do khác (không tải được file, dạng app chưa biết, nội dung hỏng): không chốt, không gửi kết quả, chỗ dở được giữ. Màn hiện ra theo KB-11.
- **Lỗi kết nối:** không kết nối được tới máy chủ hay nơi chứa file, hoặc đứt giữa chừng. **Máy chủ lỗi:** kết nối được nhưng máy chủ trả lời là lỗi.

### Nhóm A. Khung chung của bài

### KB-1. Mở một bài

Màn: `LessonScreen_loading`, `LessonScreen_error`.

Tiêu chí chấp nhận:

- [ ] Khi mở bài thì thấy tên bài và dòng "Đang tải bài và âm thanh"; nút thoát bấm được ngay (`LessonScreen_loading`).
- [ ] Khi tải xong thì vào câu đầu tiên, không có màn nào chen giữa.
- [ ] Khi máy chủ lỗi thì thấy "Không tải được bài", lời nói tiến độ vẫn còn và nút "Thử lại" (`LessonScreen_error`).
- [ ] Khi bài đã tải nhưng một vài âm thanh hay hình chưa về sau 10 giây thì vẫn vào bài, phần thiếu tải tiếp khi tới câu đó.

Trường hợp đặc biệt:

- [ ] Khi lỗi kết nối lúc tải bài thì thông báo mất mạng chung của app hiện lên; thông báo đóng thì app tự tải lại một lần, vẫn không được thì hiện `LessonScreen_error`.
- [ ] Khi lỗi kết nối lúc tải âm thanh, hình hay nét chữ thì cũng hiện thông báo mất mạng chung; thông báo đóng thì về đúng câu, và file còn thiếu có nút thử lại tại câu dùng nó.
- [ ] Khi máy chủ lỗi hay không có file đó thì không có thông báo mất mạng, chỉ có nút thử lại tại câu dùng file.
- [ ] Khi thử lại một lần mà file vẫn không tải được thì câu đó có nút "Bỏ qua câu này", câu đó không tính vào điểm. Câu không cần file đó vẫn trả lời được thì không bị chặn. Câu đã trả lời sai lần đầu rồi mới thiếu file ở lần làm lại thì vẫn tính là sai, vì điểm theo lần đầu (KB-4).
- [ ] Khi file âm thanh đã tải về nhưng máy không phát được thì coi như thiếu file: loa thành nút thử lại; câu phải nghe mới trả lời được thì khóa "Kiểm tra", và thử lại một lần vẫn không phát được thì có nút "Bỏ qua câu này", câu đó không tính vào điểm. Câu không cần nghe vẫn trả lời được thì không bị chặn.
- [ ] Khi loa thành nút thử lại thì thấy dòng "Chưa tải được tiếng" ngay dưới hàng loa, ở mọi câu có loa đó.
- [ ] Khi mất mạng giữa bài thì thông báo mất mạng chung hiện lên; có mạng lại thì vẫn ở đúng câu, đúng phần đang chọn.

### KB-2. Trả lời một câu trong khung chung

Mọi dạng bài dùng chung thanh trên cùng và nút chính ở đáy.

Tiêu chí chấp nhận:

- [ ] Khi đang làm bài thì luôn thấy nút thoát, thanh tiến độ và số câu, ví dụ "6/14".
- [ ] Khi chưa chọn hay chưa điền gì thì nút "Kiểm tra" mờ và không bấm được.
- [ ] Khi đã chọn thì đổi lựa chọn bao nhiêu lần cũng được tới lúc bấm "Kiểm tra"; chọn chưa phải là trả lời.
- [ ] Khi bấm nút "Pinyin" thì pinyin trên chữ Hán ẩn hoặc hiện ngay, và giữ nguyên lựa chọn này ở câu sau, bài sau.
- [ ] Khi câu hỏi về cách đọc (chọn pinyin, phân biệt thanh, gõ pinyin) thì không có nút "Pinyin".
- [ ] Khi câu hiện chữ để hỏi cách đọc thì không có loa tới khi câu đã xong.
- [ ] Khi câu cần nghe mới làm được thì âm thanh tự phát một lần lúc vào câu; các câu khác chỉ phát khi chạm loa.
- [ ] Khi chọn nghe chậm thì nghe đúng tiếng đó ở tốc độ 0,7 lần, giọng không bị trầm đi.

Trường hợp đặc biệt:

- [ ] Khi tiếng đang phát mà có cuộc gọi, app khác phát tiếng hay app vào nền thì tiếng dừng. Tiếng báo ngắn, lời chỉ đường hay lời của trình đọc màn hình, loại chỉ xin app khác nhỏ tiếng, thì không làm dừng. Quay lại thì tiếng không tự phát tiếp, chạm loa thì nghe lại từ đầu.
- [ ] Khi xoay máy thì màn hình xoay theo, và câu đang làm, phần đã chọn hay đã gõ, nét đã viết, hộp đang mở đều giữ nguyên.
- [ ] Khi hệ thống đóng app ở nền rồi người học mở lại từ danh sách app gần đây thì vẫn ở câu đó, với đủ các phần kể trên.
- [ ] Khi đang ghi âm mà xoay máy hay hệ thống đóng app thì dừng ghi và xóa bản dở, câu về trạng thái chưa ghi.

### KB-3. Trả lời đúng

Màn: `LessonScreen_correct`.

Tiêu chí chấp nhận:

- [ ] Khi trả lời đúng thì ô đã chọn được đánh dấu đúng, và bảng phản hồi hiện ngay, không phải chờ mạng.
- [ ] Khi câu có từ với âm Hán Việt lệch nghĩa thì bảng có dòng cảnh báo, ví dụ: Hán Việt là "đông tây", nhưng nghĩa là "đồ vật".
- [ ] Khi từ có âm Hán Việt cùng nghĩa hay gần nghĩa thì hiện âm Hán Việt, không có dòng cảnh báo; từ không có dữ liệu Hán Việt thì không có phần này.
- [ ] Khi câu có từ hai từ trở lên có âm Hán Việt thì mỗi phần Hán Việt ghi rõ nó là của từ nào, bằng chữ Hán.
- [ ] Khi câu có giải thích thì giải thích hiện cả khi trả lời đúng, chữ Hán trong giải thích giữ nguyên.
- [ ] Khi bấm "Tiếp tục" thì sang câu sau.

### KB-4. Trả lời sai

Màn: `LessonScreen_wrong-first`, `LessonScreen_wrong-final`.

Tiêu chí chấp nhận:

- [ ] Khi sai lần đầu thì thấy vì sao lựa chọn đó sai và nút "Làm lại"; app chưa nói đáp án, loa và bảng nghĩa của đáp án vẫn đóng (`LessonScreen_wrong-first`).
- [ ] Khi bấm "Làm lại" thì các lựa chọn đổi thứ tự, phần đã chọn được xóa.
- [ ] Khi sai lần hai thì thấy đáp án đúng, lựa chọn của mình, giải thích và nút "Tiếp tục" (`LessonScreen_wrong-final`).
- [ ] Khi câu chỉ có hai lựa chọn thì sai lần đầu là thấy đáp án ngay, không có làm lại.
- [ ] Khi sai lần cuối mà câu không có giải thích chung thì hiện lời giải thích riêng của lựa chọn đã chọn, nếu có; không có cả hai thì bỏ dòng đó.
- [ ] Khi đáp án sai đó không có lời giải thích riêng thì bảng chỉ nói chưa đúng và mời thử lại, không để trống chỗ.
- [ ] Khi làm lại và đúng thì câu đó vẫn tính là sai ở điểm bài, vì điểm lấy theo lần trả lời đầu.

### KB-5. Thoát giữa bài và học tiếp

Màn: `LessonScreen_exit-dialog`, `LessonScreen_resume-dialog`.

Tiêu chí chấp nhận:

- [ ] Khi bấm nút thoát hay nút quay lại của máy thì app hỏi "Thoát bài?" và nói đã lưu tới câu nào (`LessonScreen_exit-dialog`).
- [ ] Khi bấm "Học tiếp" trong hộp hỏi thì ở lại đúng câu, phần đang chọn còn nguyên. Bấm "Thoát" thì về lộ trình.
- [ ] Khi bấm "Học tiếp" ở lộ trình thì vào thẳng câu đang dở, không hỏi; các câu đã làm và điểm giữ nguyên.
- [ ] Khi mở bài đang dở bằng lối khác, ví dụ chạm dòng bài, thì app hỏi học tiếp từ câu đang dở hay làm lại từ đầu (`LessonScreen_resume-dialog`).
- [ ] Khi chọn làm lại từ đầu thì các câu đã làm trong lần dở bị xóa; kết quả đã gửi của các lần trước không bị đụng tới.

Trường hợp đặc biệt:

- [ ] Khi app bị đóng đột ngột giữa bài thì lần sau vẫn học tiếp được từ đúng câu đang làm.
- [ ] Khi thoát sau lúc bài đã chốt, ví dụ ở vòng ôn câu sai, thì về lộ trình ngay, không hỏi; bài tính là đã học xong và không còn dở.
- [ ] Khi đã sai lần đầu rồi thoát thì quay lại câu đó vẫn là lần làm lại, không được tính lại từ đầu.
- [ ] Khi thoát lúc chưa trả lời câu nào và chưa qua thẻ nào thì về lộ trình ngay, không hỏi.
- [ ] Khi thoát lúc đang ở một trong ba màn của KB-11 thì về lộ trình ngay, không hỏi; chỗ dở vẫn được giữ (KB-36).
- [ ] Khi bài đã có nội dung mới mà người học đang dở bản cũ thì vẫn học tiếp bản cũ; máy chủ không còn bản cũ thì app nói bài đã được cập nhật và bắt đầu từ câu 1.

### KB-6. Tra một từ và lưu từ

Màn: `LessonScreen_word-sheet`.

Tiêu chí chấp nhận:

- [ ] Khi chạm một từ ở đề bài thì bảng nghĩa hiện từ dưới lên: chữ, pinyin, loa, nghĩa, Hán Việt kèm dòng lệch nghĩa nếu có, nút "Lưu từ".
- [ ] Khi từ đó chính là từ đang được hỏi, hay nằm trong ô đáp án, thì chỉ tra được khi câu đã xong.
- [ ] Khi bấm "Lưu từ" và máy chủ đã nhận thì nút đổi thành "Đã lưu"; bấm lần nữa thì bỏ lưu.
- [ ] Khi tra một từ khác trước lúc trả lời thì vẫn được điểm bình thường, và kết quả gửi đi ghi là có dùng gợi ý.
- [ ] Khi đóng bảng thì câu đang làm giữ nguyên.

Trường hợp đặc biệt:

- [ ] Khi lưu không được thì nút trở về "Lưu từ" và có một dòng báo chưa lưu được.
- [ ] Khi đang ở phần kiểu đề chưa nộp thì chạm từ không mở bảng.

### KB-7. Báo lỗi một câu

Màn: `LessonScreen_report-dialog`.

Tiêu chí chấp nhận:

- [ ] Khi đã trả lời thì bảng phản hồi có nút cờ; phần xem lại bài kiểu đề cũng có nút này.
- [ ] Khi bấm nút cờ thì chọn được một trong năm loại: đáp án sai, nghĩa hoặc giải thích sai, pinyin sai, âm thanh lỗi, lỗi khác.
- [ ] Khi chưa chọn loại nào thì nút "Gửi" mờ. Gửi xong thì hộp đóng, có lời báo đã nhận, và câu đang làm giữ nguyên.
- [ ] Khi gửi không được thì hộp vẫn mở, giữ loại đã chọn và cho gửi lại.
- [ ] Khi báo lỗi thì app không hỏi thêm thông tin cá nhân và không có ô gõ chữ.

### KB-8. Làm phần kiểu đề

Sau phần học, một số bài có phần làm như đề thi: nộp cả bộ rồi mới biết đúng sai. Màn: `LessonScreen_exam-question`, `LessonScreen_exam-submit-dialog`.

Tiêu chí chấp nhận:

- [ ] Khi vào phần này thì thấy nhãn "Kiểu đề HSK", số câu đánh riêng "Câu 3/5" và dòng "Chấm điểm sau khi nộp" (`LessonScreen_exam-question`).
- [ ] Khi chọn một đáp án thì app không báo đúng sai, và sửa lại được tới lúc nộp.
- [ ] Khi bấm "Câu trước", "Câu sau" hay số câu ở trên thì tới đúng câu đó, đáp án đã chọn còn nguyên.
- [ ] Khi nhìn hàng số câu thì phân biệt được câu đã làm và câu còn trống.
- [ ] Khi bấm "Nộp bài" thì app hỏi lại, nêu số câu chưa làm và là câu nào (`LessonScreen_exam-submit-dialog`).
- [ ] Khi bấm "Làm câu 4" trong hộp hỏi thì về đúng câu 4. Khi bấm "Nộp bài" thì không sửa được nữa.
- [ ] Khi đã làm đủ câu thì hộp hỏi không có phần câu chưa làm.
- [ ] Khi làm phần này thì không có giờ đếm ngược và không có làm lại.
- [ ] Khi là bài HSK 1 thì chữ Hán có pinyin, bài HSK 2 thì không. Phần này không có nút "Pinyin" và không theo lựa chọn ẩn hiện pinyin của phần học.
- [ ] Khi câu hỏi về cách đọc thì không có pinyin và không có loa ở mọi cấp, tới khi nộp bài.

Trường hợp đặc biệt:

- [ ] Khi thoát giữa phần này rồi quay lại thì các đáp án đã chọn còn nguyên và vẫn chưa nộp.

### KB-9. Xem lại bài kiểu đề

Màn: `LessonScreen_exam-review`.

Tiêu chí chấp nhận:

- [ ] Khi nộp xong thì thấy số câu đúng "Đúng 3/5 câu" và từng câu đúng hay sai trên hàng số.
- [ ] Khi mở một câu sai thì thấy đáp án đúng, đáp án đã chọn và giải thích vì sao.
- [ ] Khi một câu bỏ trống thì câu đó tính là sai và ghi là chưa làm.
- [ ] Khi bấm "Xong" thì đi tiếp tới vòng ôn câu sai nếu có, không thì tới kết quả bài.

### KB-10. Ôn lại câu sai cuối bài

Màn: `LessonScreen_review-mistakes`.

Tiêu chí chấp nhận:

- [ ] Khi phần học có câu sai ở lần trả lời đầu thì cuối bài app mời làm lại, ghi số câu và liệt kê từng câu.
- [ ] Khi bấm làm lại thì làm lần lượt các câu đó; trả lời xong là biết đúng sai kèm đáp án, mỗi câu một lần.
- [ ] Khi bấm "Để ôn sau" thì tới thẳng kết quả bài.
- [ ] Khi làm trong vòng này thì điểm bài không đổi, vì bài đã chốt trước đó.
- [ ] Khi thoát giữa vòng này thì bài vẫn tính là đã học xong, đạt hay chưa theo điểm đã chốt; lần sau không quay lại vòng này.
- [ ] Khi không có câu sai trong phần học thì vòng này không hiện.
- [ ] Khi câu sai nằm ở phần kiểu đề hay là câu nói thì không có trong vòng này; câu kiểu đề đã xem lại ở KB-9, câu nói làm lại được ở màn kết quả (KB-38).

### KB-11. Bài có câu mà app chưa hiểu

Người học dùng bản app cũ, bài mới có dạng câu mới.

Tiêu chí chấp nhận:

- [ ] Khi bài có một câu thuộc dạng app chưa biết thì câu đó không xuất hiện, các câu khác học bình thường và app không dừng.
- [ ] Khi một câu bị hỏng nội dung thì app cũng bỏ đúng câu đó.
- [ ] Khi có câu bị bỏ thì số câu trên thanh tiến độ và điểm chỉ tính các câu còn lại.
- [ ] Khi bài vốn có câu tính điểm mà mọi câu đó đều bị bỏ, và có câu bị bỏ không phải nhờ nút dành cho trình đọc màn hình, thì app không nói đạt hay chưa đạt, và hiện đúng một màn theo lý do đứng trước trong bảng dưới.
- [ ] Khi mọi câu đó bị bỏ ngay lúc mở bài thì màn này hiện ngay; không thì hiện khi tới hết bài.

| Thứ tự | Trong các câu tính điểm bị bỏ | Người học thấy |
| --- | --- | --- |
| 1 | Có câu không tải được file (`asset_unavailable`) | Chưa tính được điểm, nút "Tải lại bài" (KB-36) |
| 2 | Không có loại trên, có câu thuộc dạng app chưa biết (`unsupported_type`) | Cần cập nhật app để học bài này, kèm lối mở trang app trên Google Play và nút "Thử lại" (ADR-1001, mục 6) |
| 3 | Chỉ còn câu hỏng nội dung (`invalid_content`) | Màn không tải được bài, nút "Thử lại" |

Bài không còn câu nào dùng được, kể cả thẻ và câu nói, cũng theo bảng này. Bài vốn không có câu tính điểm và không còn câu nào dùng được thì xét mọi câu bị bỏ.

### Nhóm B. Từng dạng bài

### KB-12. Xem thẻ từ, thẻ câu, thẻ ngữ pháp

Màn: `LessonScreen_intro-word`, `LessonScreen_intro-sentence`, `LessonScreen_intro-grammar`.

Tiêu chí chấp nhận:

- [ ] Khi gặp thẻ từ thì thấy chữ, pinyin, loa, nghĩa, hình nếu có, và Hán Việt kèm dòng lệch nghĩa nếu có (`LessonScreen_intro-word`).
- [ ] Khi gặp thẻ câu thì thấy cả câu, pinyin, nghĩa, nghĩa từng từ, và nghe được ở tốc độ thường hoặc chậm (`LessonScreen_intro-sentence`).
- [ ] Khi gặp thẻ ngữ pháp thì thấy quy tắc ngắn và ví dụ tô màu theo thành phần; mỗi màu có tên thành phần đi kèm, không chỉ dựa vào màu (`LessonScreen_intro-grammar`).
- [ ] Khi xem thẻ thì nút "Tiếp tục" bấm được ngay, và thẻ không tính điểm.

### KB-13. Chọn nghĩa

Màn: `LessonScreen_choose-meaning`.

Tiêu chí chấp nhận:

Ba kiểu đề phân biệt bằng trường `promptMode` ([hợp đồng dữ liệu](../../research/lesson-contract.md), mục 3, có mẫu cho cả ba).

- [ ] Khi đề là chữ Hán (`hanzi`) thì có loa và các lựa chọn là nghĩa tiếng Việt.
- [ ] Khi đề là nghe (`listen`) thì tiếng tự phát một lần lúc vào câu, chỉ thấy loa, các lựa chọn là nghĩa tiếng Việt; chữ Hán hiện khi câu đã xong.
- [ ] Khi đề là tiếng Việt (`text`) thì các lựa chọn là chữ Hán kèm pinyin; pinyin ẩn hay hiện theo nút "Pinyin" (KB-2).
- [ ] Khi đề chữ Hán hay đề chỉ nghe gồm từ hai từ trở lên thì tiêu đề gọi là "câu" ("Câu này nghĩa là gì?", "Câu bạn nghe có nghĩa là gì?"), không gọi là "từ".
- [ ] Khi chọn 东西 là "đông và tây" thì lời giải thích nói đây là nghĩa của từng chữ, ghép lại là từ khác.

### KB-14. Chọn hình

Màn: `LessonScreen_choose-image`.

Tiêu chí chấp nhận:

- [ ] Khi gặp câu này thì thấy từ hay câu cần hỏi và bốn hình cùng cỡ.
- [ ] Khi chọn một hình thì hình đó được đánh dấu rõ bằng viền và dấu, không chỉ bằng màu.
- [ ] Khi dùng trình đọc màn hình thì các hình đọc là "Hình 1" tới "Hình 4" tới khi câu đã xong, không đọc lộ đáp án.

### KB-15. Chọn pinyin

Màn: `LessonScreen_choose-pinyin`.

Tiêu chí chấp nhận:

- [ ] Khi gặp chữ 老师 thì thấy chữ không kèm pinyin, không có loa, và các lựa chọn chỉ khác nhau ở dấu thanh hay âm.
- [ ] Khi câu đã xong thì có loa để nghe cách đọc đúng.
- [ ] Khi dùng trình đọc màn hình thì đề đọc bằng nghĩa tiếng Việt, không đọc chữ Hán; mỗi lựa chọn đọc từng âm tiết bằng chữ cái và số thanh, ví dụ "lao thanh 3, shi thanh 1", không dùng giọng tiếng Trung.

### KB-16. Phân biệt hai thanh, hai âm gần giống

Màn: `LessonScreen_tone-contrast`.

Tiêu chí chấp nhận:

- [ ] Khi vào câu thì âm thanh tự phát, có nút nghe lại và "Nghe chậm".
- [ ] Khi câu đã xong, dù đúng hay sai, thì app nói rõ vừa nghe thanh nào, ví dụ 买 là thanh 3, 卖 là thanh 4, và nghe lại được cả hai.
- [ ] Khi dùng trình đọc màn hình thì ô có pinyin đọc bằng chữ cái và số thanh, ô chỉ có chữ Hán đọc là "Lựa chọn 1" kèm nghĩa; không dùng giọng tiếng Trung tới khi câu đã xong.
- [ ] Khi câu có hai lựa chọn mà chọn sai thì thấy đáp án ngay (KB-4).
- [ ] Khi câu hỏi về biến điệu thì giải thích nói rõ viết thế nào và đọc thế nào, ví dụ viết nǐ hǎo, đọc ní hǎo.

### KB-17. Ghép cặp

Màn: `LessonScreen_match-pairs`.

Tiêu chí chấp nhận:

- [ ] Khi chạm một ô rồi chạm ô ở cột kia mà đúng cặp thì hai ô được đánh dấu xong và không chạm lại được.
- [ ] Khi ghép sai thì hai ô báo sai trong 0,8 giây rồi trở về bình thường, không có bảng phản hồi.
- [ ] Khi chạm ô khác cùng cột thì đổi lựa chọn sang ô đó.
- [ ] Khi chưa ghép hết thì nút "Tiếp tục" mờ; ghép hết thì bấm được.
- [ ] Khi ghép hết mà ghép sai không quá một lần thì câu này tính là đúng; ghép sai từ hai lần thì tính là sai.
- [ ] Khi dùng trình đọc màn hình thì mỗi ô đọc nội dung, cột và trạng thái (chưa ghép, đang chọn, đã ghép); chạm hai lần vào một ô rồi một ô ở cột kia là ghép, và kết quả được đọc lên.

### KB-18. Đúng hay sai

Màn: `LessonScreen_true-false`.

Tiêu chí chấp nhận:

- [ ] Khi câu có đoạn hội thoại thì thấy đoạn đó, nghe được ở tốc độ thường hoặc chậm, và một câu cần xét bên dưới.
- [ ] Khi chọn "Đúng" hay "Sai" thì phải bấm "Kiểm tra" mới tính là trả lời.
- [ ] Khi chọn sai thì thấy đáp án và giải thích ngay, không có làm lại.

### KB-19. Xếp câu

Màn: `LessonScreen_build-sentence`.

Tiêu chí chấp nhận:

- [ ] Khi chạm một mảnh thì mảnh đó vào cuối hàng trả lời; chạm mảnh ở hàng trả lời thì nó về chỗ cũ.
- [ ] Khi có mảnh thừa thì bỏ mảnh đó lại vẫn bấm "Kiểm tra" được.
- [ ] Khi câu có nhiều cách xếp đúng thì cách nào trong số đó cũng tính là đúng.
- [ ] Khi đề là nghe thì có loa thay cho câu tiếng Việt.
- [ ] Khi sai lần đầu rồi làm lại thì các mảnh về chỗ và đổi thứ tự.
- [ ] Khi sai lần hai thì thấy câu đúng đầy đủ kèm pinyin và nghĩa.
- [ ] Khi dùng trình đọc màn hình thì mảnh đã xếp đọc kèm vị trí, ví dụ "mảnh 2 trên 4", và có ba thao tác: chuyển sang trái, chuyển sang phải, bỏ ra. Không thao tác nào cần kéo.

### KB-20. Điền chỗ trống

Màn: `LessonScreen_fill-blank`.

Tiêu chí chấp nhận:

- [ ] Khi chọn một từ thì từ đó hiện ngay trong chỗ trống; chọn từ khác thì thay vào.
- [ ] Khi dạng câu là đặt một từ vào đúng vị trí thì các vị trí có thể đặt hiện rõ và chạm được.
- [ ] Khi câu đã xong thì đọc được cả câu hoàn chỉnh kèm nghĩa.

### KB-21. Bỏ từ thừa

Màn: `LessonScreen_remove-extra`.

Tiêu chí chấp nhận:

- [ ] Khi chạm một từ thì từ đó bị gạch; chạm lần nữa thì bỏ gạch; chạm từ khác thì gạch chuyển sang từ đó.
- [ ] Khi câu đã xong thì thấy câu đúng sau khi bỏ từ thừa và vì sao từ đó thừa.

### KB-22. Gõ pinyin

Màn: `LessonScreen_type-pinyin`.

Tiêu chí chấp nhận:

- [ ] Khi vào câu thì bàn phím pinyin của app có sẵn trên màn, bàn phím của máy không hiện. Máy đang bật kiểu gõ Telex cũng không ảnh hưởng.
- [ ] Khi gõ pinyin không dấu, ví dụ "hao" cho 好, thì tính là đúng, và phản hồi cho thấy cách viết có dấu "hǎo".
- [ ] Khi chỉ gõ dấu ở một phần, ví dụ "zàijian" cho 再见, thì tính là đúng nếu mọi dấu đã gõ đều đúng thanh.
- [ ] Khi có một dấu đã gõ sai thanh thì tính là sai.
- [ ] Khi bấm một phím thanh thì dấu đặt đúng nguyên âm của âm tiết đang gõ; bấm thanh khác thì đổi dấu; bấm thanh nhẹ thì bỏ dấu.
- [ ] Khi gõ chữ hoa hay chữ thường, có hay không có dấu cách giữa các âm tiết, thì kết quả như nhau: "zai jian" và "zaijian" đều đúng.
- [ ] Khi đề là nghe thì chỉ thấy loa, không thấy chữ Hán tới khi câu đã xong.
- [ ] Khi dùng trình đọc màn hình thì đề đọc bằng nghĩa tiếng Việt, không đọc chữ Hán; đề là nghe thì đọc "Nghe rồi gõ pinyin". Cách đọc đúng chỉ được đọc lên khi câu đã xong.

### KB-23. Viết chữ theo bốn mức gợi ý

Màn: `LessonScreen_write-character-hint-3`, `LessonScreen_write-character-hint-2`, `LessonScreen_write-character-hint-1`, `LessonScreen_write-character-hint-0`.

Tiêu chí chấp nhận:

- [ ] Khi ở mức 3 thì thấy chữ mờ, điểm bắt đầu và mũi tên, và có nút "Xem viết mẫu" (`LessonScreen_write-character-hint-3`).
- [ ] Khi ở mức 2 thì chỉ thấy điểm bắt đầu và mũi tên (`LessonScreen_write-character-hint-2`).
- [ ] Khi ở mức 1 thì chỉ thấy chữ mờ (`LessonScreen_write-character-hint-1`).
- [ ] Khi ở mức 0 thì ô trống, chỉ thấy pinyin và nghĩa (`LessonScreen_write-character-hint-0`).
- [ ] Khi viết đúng một nét thì nét đó hiện theo mẫu và số nét tăng, ví dụ "Nét 2/3". Nhận nét ngay, không phải chờ mạng.
- [ ] Khi bấm "Gợi ý" ở mức 0 tới 2 thì tăng thêm một mức cho chữ đó, và kết quả gửi đi ghi là có dùng gợi ý.
- [ ] Khi bấm "Viết lại" thì xóa các nét và viết từ nét 1; kết quả đã tính không đổi.
- [ ] Khi viết đủ nét thì nút "Tiếp tục" mới bấm được.

Trường hợp đặc biệt:

- [ ] Khi không tải được nét của chữ thì theo KB-1: thử lại, rồi có nút "Bỏ qua câu này", câu đó không tính vào điểm.
- [ ] Khi máy đang bật trình đọc màn hình thì câu này có nút "Bỏ qua câu này" ngay từ đầu, câu đó không tính vào điểm.

### KB-24. Viết sai nét

Màn: `LessonScreen_write-character-wrong-direction`, `LessonScreen_write-character-wrong-order`.

Tiêu chí chấp nhận:

- [ ] Khi viết ngược hướng thì app nói nét nào viết ngược và phải viết từ đâu tới đâu (`LessonScreen_write-character-wrong-direction`).
- [ ] Khi viết nét của lượt sau thì app nói chưa tới nét đó và cần viết nét nào trước (`LessonScreen_write-character-wrong-order`).
- [ ] Khi nét không giống nét nào thì app nói chưa nhận ra nét và chỉ điểm bắt đầu.
- [ ] Khi nét bị từ chối thì nét đó biến mất, các nét đúng trước đó giữ nguyên.
- [ ] Khi sai hai lần ở cùng một nét thì nét mẫu hiện ra, và câu này tính là sai.
- [ ] Khi nét mẫu đã hiện mà lần viết tiếp vẫn không được nhận thì app tự điền nét đó theo mẫu và cho viết nét kế tiếp. Không ai bị kẹt ở một nét.
- [ ] Khi viết xong mà không nét nào sai tới hai lần thì câu này tính là đúng.

### KB-25. Đọc theo và nói câu có từ ẩn

Màn: `LessonScreen_read-aloud`, `LessonScreen_speak-hidden`.

Tiêu chí chấp nhận:

- [ ] Khi gặp câu đọc theo thì thấy từ hay câu cần đọc, nghĩa, nút nghe giọng mẫu, nút nói và số lượt chấm còn lại hôm nay (`LessonScreen_read-aloud`).
- [ ] Khi gặp câu có từ bị ẩn thì chỗ đó có dấu che, nghĩa cả câu vẫn hiện, và không có nút nghe mẫu trước khi nói vì sẽ lộ từ (`LessonScreen_speak-hidden`).
- [ ] Khi nói xong câu có từ ẩn thì từ đó hiện ra cùng kết quả.
- [ ] Khi vào câu nói thì nút "Bỏ qua" có ngay từ đầu.
- [ ] Khi không tải được tiếng mẫu thì vẫn nói và được chấm; chỗ nghe mẫu có nút thử lại.

### KB-26. Đóng vai hội thoại

Màn: `LessonScreen_dialogue-partner-turn`, `LessonScreen_dialogue-user-turn`, `LessonScreen_dialogue-scored`, `LessonScreen_dialogue-last-turn`.

Tiêu chí chấp nhận:

- [ ] Khi tới lượt nhân vật kia (小明) thì tiếng tự phát, chữ sáng dần theo tiếng, và nút nói mờ tới khi nghe xong (`LessonScreen_dialogue-partner-turn`).
- [ ] Khi tới lượt mình thì thấy câu cần nói, nghĩa, nút nghe mẫu, nút nói và "Bỏ qua" (`LessonScreen_dialogue-user-turn`).
- [ ] Khi lượt đó có chấm thì thấy điểm từng chữ, chữ cần sửa, và chọn nói lại hay đi tiếp (`LessonScreen_dialogue-scored`).
- [ ] Khi lượt đó là câu chào ngắn không chấm thì nói xong là đi tiếp, không trừ lượt chấm và bản ghi không gửi đi.
- [ ] Khi hết lượt cuối thì thấy cả đoạn hội thoại, nghe lại được cả đoạn ở tốc độ thường hoặc chậm, rồi bấm "Tiếp tục" (`LessonScreen_dialogue-last-turn`).
- [ ] Khi đang trong hội thoại thì các lượt trước vẫn cuộn lên xem được, và số câu của bài không đổi theo từng lượt.

Trường hợp đặc biệt:

- [ ] Khi tiếng của nhân vật kia bị ngắt theo luật của KB-2 (cuộc gọi, app khác phát tiếng, app vào nền) thì tiếng dừng; quay lại thì thấy đủ chữ của câu đó, nghe lại được, và nút nói bấm được ngay, không phải nghe hết.
- [ ] Khi không tải được tiếng của nhân vật kia thì thấy đủ chữ, có nút thử lại, và nút nói bấm được ngay.
- [ ] Khi bỏ qua một lượt thì hội thoại vẫn đi tiếp; cả đoạn chỉ tính là một câu nói bị bỏ.
- [ ] Khi hết lượt chấm giữa đoạn thì các lượt nói còn lại ghi để tự so như KB-33. Điểm của đoạn lấy theo các lượt đã chấm, và đoạn này không tính là bỏ qua.
- [ ] Khi thoát giữa hội thoại thì lần sau bắt đầu lại từ lượt đầu của đoạn đó.

### Nhóm C. Ghi âm và chấm phát âm

### KB-27. Lần ghi âm đầu tiên

Màn: `LessonScreen_mic-rationale`.

Tiêu chí chấp nhận:

- [ ] Khi chạm nút nói lần đầu mà app chưa có quyền micro thì thấy lời giải thích của app trước, chưa thấy hộp hỏi của Android.
- [ ] Khi đọc lời giải thích thì biết đủ bốn điều: bản ghi được gửi đi để chấm, có một dịch vụ chấm bên ngoài xử lý, chấm xong là xóa, bản trên máy xóa khi rời câu. Có lối mở chính sách riêng tư.
- [ ] Khi bấm "Đồng ý" thì Android mới hỏi quyền; được phép thì về đúng câu, người học chạm nút nói để ghi.
- [ ] Khi bấm "Để sau" hay nút quay lại của máy thì về câu, không hỏi quyền; lần chạm nút nói sau lại thấy lời giải thích.
- [ ] Khi chưa tới câu nói nào thì app không hỏi quyền micro.

### KB-28. Không cho dùng micro

Màn: `LessonScreen_mic-denied`, `LessonScreen_mic-blocked`.

Tiêu chí chấp nhận:

- [ ] Khi vừa từ chối thì thấy vì sao cần micro, nút "Cho phép" để hỏi lại và nút "Bỏ qua câu này" (`LessonScreen_mic-denied`).
- [ ] Khi Android không hỏi lại nữa thì thấy cách bật từng bước, nút "Mở cài đặt" và nút "Bỏ qua câu này" (`LessonScreen_mic-blocked`).
- [ ] Khi bật quyền trong cài đặt rồi quay lại thì bài vẫn ở câu đó và ghi âm được ngay.
- [ ] Khi bỏ qua mọi câu nói thì bài vẫn học tới hết và vẫn đạt được.

Trường hợp đặc biệt:

- [ ] Khi máy không có micro thì câu nói ghi rõ máy này không có micro, vẫn nghe mẫu được, và nút chính là bỏ qua.
- [ ] Khi chỉ cho phép một lần thì lần ghi sau Android hỏi lại, app không báo lỗi.

### KB-29. Ghi âm và chờ chấm

Màn: `LessonScreen_recording`, `LessonScreen_scoring`.

Tiêu chí chấp nhận:

- [ ] Khi đang ghi thì thấy sóng âm theo giọng, số giây, nút dừng và nút "Hủy" (`LessonScreen_recording`).
- [ ] Khi bắt đầu ghi thì tiếng đang phát dừng lại.
- [ ] Khi bấm dừng thì app gửi đi chấm ngay và hiện "Đang chấm" (`LessonScreen_scoring`).
- [ ] Khi bấm "Hủy" thì bản ghi bị xóa, về trạng thái chưa ghi và không trừ lượt.
- [ ] Khi ghi tới 15 giây thì app tự dừng và gửi chấm.
- [ ] Khi chờ quá 15 giây mà chưa có điểm và máy vẫn có mạng thì chuyển sang `LessonScreen_scoring-error` (KB-32), không hiện thông báo mất mạng (ADR-1001, mục 7). Lúc đó máy không có mạng thì thông báo mất mạng hiện như ở KB-32.

Trường hợp đặc biệt:

- [ ] Khi người học rời câu hay thoát bài lúc đang chờ chấm thì lần đó không trừ lượt, dù dịch vụ đã chấm hay chưa; bản ghi bị xóa.
- [ ] Khi đang ghi mà có cuộc gọi, chuyển sang app khác hay tắt màn hình thì app dừng ghi, xóa bản dở, và quay lại thì câu ở trạng thái chưa ghi. Không trừ lượt.

### KB-30. Xem kết quả chấm

Màn: `LessonScreen_speech-passed`, `LessonScreen_speech-failed`, `LessonScreen_speech-sentence`.

Tiêu chí chấp nhận:

- [ ] Khi đạt thì thấy "Đạt", điểm cả câu, điểm từng chữ, âm đầu và vần; nghe lại được giọng mình và giọng mẫu (`LessonScreen_speech-passed`).
- [ ] Khi chưa đạt thì chữ sai được đánh dấu bằng màu và dấu, nói rõ sai ở âm đầu hay vần, ví dụ "Âm đầu zh, nghe như z", kèm một lời khuyên tiếng Việt nếu có (`LessonScreen_speech-failed`).
- [ ] Khi chưa đạt thì chọn được "Đọc lại" hay "Đi tiếp". Không bắt đọc tới khi đạt.
- [ ] Khi là cả câu thì thấy điểm từng chữ; chạm một chữ thì xem âm đầu và vần của chữ đó, lúc đầu chọn sẵn chữ điểm thấp nhất (`LessonScreen_speech-sentence`).
- [ ] Khi có kết quả thì số lượt còn lại cập nhật ngay.
- [ ] Khi không xác định được âm nghe thấy thì ghi "chưa rõ", không đoán.
- [ ] Khi đọc lại thì mỗi lần được chấm tốn một lượt; điểm của câu lấy lần cao nhất.
- [ ] Khi điểm câu nói thấp thì điểm bài không đổi.

### KB-31. Phản hồi về thanh điệu

Lời nói "đọc thành thanh mấy" tắt ở bản phát hành đầu tới khi thử xong độ chính xác. Màn: `LessonScreen_speech-tone-named`, `LessonScreen_speech-tone-unknown`.

Tiêu chí chấp nhận:

- [ ] Khi phần này tắt thì không màn nào hiện tên thanh nghe được, đường giọng, điểm thanh hay lời khuyên nói tên thanh.
- [ ] Khi phần này tắt mà một chữ điểm thấp trong khi âm đầu và vần đều tốt thì app chỉ nói "Chữ này cần đọc lại" và mời nghe so giọng (`LessonScreen_speech-tone-unknown`).
- [ ] Khi phần này bật và xác định được thanh thì app nói rõ, ví dụ "Thanh 2, nghe như thanh 4", kèm hai đường giọng và cách sửa (`LessonScreen_speech-tone-named`).
- [ ] Khi phần này bật mà không xác định được thanh, hoặc là cả câu dài, thì app không khẳng định thanh nào và hiện như lúc tắt.
- [ ] Khi có thanh nghe được nhưng không có đường giọng thì vẫn hiện lời, bỏ phần hình.

### KB-32. Chưa chấm được

Màn: `LessonScreen_no-speech`, `LessonScreen_too-noisy`, `LessonScreen_wrong-text`, `LessonScreen_scoring-error`.

Tiêu chí chấp nhận:

- [ ] Khi không nghe thấy giọng thì app nói vậy, chỉ cách khắc phục, ghi rõ không trừ lượt và cho ghi lại. Im lặng không bao giờ có điểm (`LessonScreen_no-speech`).
- [ ] Khi xung quanh quá ồn thì app nói vậy, ghi rõ không trừ lượt và cho ghi lại (`LessonScreen_too-noisy`).
- [ ] Khi đọc sang từ khác thì app hiện lại từ cần đọc, cho nghe lại giọng mình và giọng mẫu, và ghi rõ lần này trừ một lượt (`LessonScreen_wrong-text`).
- [ ] Khi máy chủ lỗi thì có nút "Gửi lại" dùng đúng bản ghi vừa rồi, không phải đọc lại, không trừ lượt; cũng bỏ qua được (`LessonScreen_scoring-error`).
- [ ] Khi lỗi kết nối lúc gửi chấm thì thông báo mất mạng chung của app hiện lên. Thông báo đóng thì câu ở `LessonScreen_scoring-error`, bản ghi còn nguyên và "Gửi lại" vẫn tính là cùng một lần đọc.
- [ ] Khi gửi lại mà lần trước thật ra đã chấm xong thì nhận đúng kết quả đó và không mất thêm lượt.

### KB-33. Hết lượt chấm trong ngày

Miễn phí 5 lượt, trả phí 20 lượt mỗi ngày. Màn: `LessonScreen_quota-before-recording`, `LessonScreen_quota-exceeded`.

Tiêu chí chấp nhận:

- [ ] Khi đã biết hết lượt từ trước thì câu nói ghi rõ lần ghi này không chấm điểm, lúc nào có lượt mới, và chọn ghi để tự so hay bỏ qua (`LessonScreen_quota-before-recording`).
- [ ] Khi ghi xong lúc hết lượt thì nghe được giọng mình cạnh giọng mẫu để tự so, rồi đọc lại hay đi tiếp (`LessonScreen_quota-exceeded`).
- [ ] Khi tự so thì bản ghi không được gửi đi, câu này không có điểm nói và không tính là bỏ qua.
- [ ] Khi chưa có gói thì có một dòng nói số lượt của gói trả phí, chạm vào thì tới màn gói, quay lại vẫn ở câu này. Người đã có gói không thấy dòng này.
- [ ] Khi số lượt mỗi ngày đổi từ xa thì mọi con số trên màn đổi theo.
- [ ] Khi qua giờ có lượt mới thì câu nói tiếp theo chấm bình thường, không phải mở lại app.

### KB-34. Bỏ qua câu nói

Màn: `LessonScreen_speaking-off-dialog`.

Tiêu chí chấp nhận:

- [ ] Khi bỏ qua câu nói lần đầu trong bài thì sang câu sau ngay, không hỏi.
- [ ] Khi bỏ qua lần thứ hai trong cùng bài thì app hỏi có tắt câu nói tới hết bài không.
- [ ] Khi chọn "Tắt tới hết bài" thì không gặp câu nói nào nữa trong bài; các câu đó tính là đã bỏ qua. Bài sau vẫn có câu nói.
- [ ] Khi chọn "Giữ câu nói" thì các câu nói sau vẫn hiện, và app không hỏi lại trong bài này.
- [ ] Khi bỏ qua câu nói thì kết quả gửi đi ghi câu đó là bỏ qua.

### KB-35. Bản ghi không để lại trên máy

Tiêu chí chấp nhận:

- [ ] Khi sang câu khác, thoát bài hay ghi lại thì bản ghi cũ bị xóa khỏi máy.
- [ ] Khi app bị đóng đột ngột lúc còn bản ghi thì lần mở app sau bản ghi đó bị xóa.
- [ ] Khi mở thư viện nhạc hay trình quản lý file của máy thì không thấy bản ghi nào của app.

### Nhóm D. Kết quả bài

### KB-36. Đạt bài

Màn: `LessonResultScreen_passed`.

Tiêu chí chấp nhận:

- [ ] Khi không còn câu tính điểm nào chờ làm và có ít nhất một câu tính điểm đã xong thì bài chốt và kết quả được gửi ngay, trước vòng ôn câu sai. Câu tính điểm cuối bị bỏ vì không tải được mà trước đó đã có câu xong thì bài cũng chốt. Bài có phần kiểu đề thì chốt lúc nộp bài.
- [ ] Khi bài vốn chỉ có thẻ và câu nói thì bài chốt khi tới hết bài.
- [ ] Khi còn câu nói nằm sau câu tính điểm cuối thì lúc chốt các câu đó được gửi luôn là bỏ qua, rồi người học vẫn làm tiếp; làm câu nào thì kết quả mới gửi bổ sung và thay cho "bỏ qua". Thoát lúc này thì không mất gì, câu chưa làm vẫn là bỏ qua.
- [ ] Khi máy chủ đã trả lời thì điểm, đạt hay chưa và bài tiếp theo trên màn theo máy chủ.
- [ ] Khi đang chờ máy chủ trả lời thì màn hiện điểm app tự tính, chưa có nút vào bài tiếp theo và chưa báo lỗi; "Về lộ trình" bấm được. Gửi lỗi thì theo KB-39.
- [ ] Khi trả lời đúng ngay lần đầu từ 80% số câu tính điểm thì bài đạt. Ví dụ đúng 12 trên 13 câu thì ghi 92%.
- [ ] Khi tính điểm thì gộp câu của phần học và phần kiểu đề; không tính thẻ giới thiệu, câu nói và câu bị bỏ.
- [ ] Khi xem kết quả thì điểm nói nằm ở thẻ riêng, ghi rõ không tính vào điểm bài.
- [ ] Khi bài có từ mới thì liệt kê từng từ với chữ, pinyin, nghĩa.
- [ ] Khi bấm nút chính thì vào bài tiếp theo, nút ghi tên bài đó; "Về lộ trình" thì về trang học.

Trường hợp đặc biệt:

- [ ] Khi mọi câu nói đều tự so vì hết lượt thì thẻ điểm nói ghi chưa có điểm vì hết lượt chấm, không ghi là đã bỏ.
- [ ] Khi bài không có câu nói nào thì không có thẻ điểm nói.
- [ ] Khi bài vốn chỉ có thẻ và câu nói thì học tới hết là đạt; màn kết quả không ghi phần trăm.
- [ ] Khi bài có câu tính điểm nhưng mọi câu đó đều bị bỏ, trong đó có câu không tải được file, thì bài không chốt và không gửi kết quả; màn không nói đạt hay chưa đạt mà nói chưa tính được điểm, có nút "Tải lại bài". Tải được thì làm các câu còn thiếu. Thoát ở màn này thì chỗ dở vẫn còn. Các lý do bỏ khác theo bảng ở KB-11.
- [ ] Khi mọi câu tính điểm đều được bỏ qua bằng nút dành cho trình đọc màn hình (KB-23) thì học tới hết là đạt và chốt lúc đó, như bài chỉ có thẻ.
- [ ] Khi bài tiếp theo cần gói trả phí hay không còn bài nào thì nút chính là "Về lộ trình".
- [ ] Khi học lại bài đã đạt mà điểm thấp hơn thì bài vẫn là đã đạt, điểm cao nhất được giữ.

### KB-37. Chưa đạt bài

Màn: `LessonResultScreen_failed`.

Tiêu chí chấp nhận:

- [ ] Khi dưới ngưỡng thì thấy điểm, ngưỡng và còn thiếu bao nhiêu, ví dụ "Bạn được 69%", "Cần 80%", "Cần thêm 11%".
- [ ] Khi xem màn này thì thấy các câu sai; câu của phần kiểu đề gộp một dòng, nói câu nào sai, câu nào bỏ trống.
- [ ] Khi bấm "Học lại bài" thì bắt đầu lại từ câu 1; "Về lộ trình" thì về trang học, bài sau vẫn khóa.
- [ ] Khi điểm là 79,9% thì bài chưa đạt và màn không ghi 80%.
- [ ] Khi máy chủ trả `score` là `null` và `passed` là `false` (không còn câu tính điểm nào sau khi trừ câu bị bỏ và câu bị từ chối, và có ít nhất một câu bị từ chối) thì màn báo chưa tính được điểm, không ghi phần trăm, có nút làm lại bài; lượt này không đổi trạng thái và điểm cao nhất của bài, không mở bài sau ([hợp đồng dữ liệu](../../research/lesson-contract.md), mục 5).

### KB-38. Đạt bài nhưng đã bỏ câu nói

Màn: `LessonResultScreen_speaking-skipped`.

Tiêu chí chấp nhận:

- [ ] Khi đã bỏ ít nhất một câu nói thì kết quả ghi số câu đã bỏ và nói các câu này nằm ở nhóm Nói của sổ lỗi sai.
- [ ] Khi vẫn có câu nói được chấm thì điểm nói của các câu đó hiện cùng số câu đã bỏ.
- [ ] Khi bấm "Nói 3 câu này" thì làm lần lượt các câu đó rồi quay lại kết quả; điểm nói cập nhật, điểm bài không đổi. Kết quả mới gửi bổ sung như một lần trả lời mới, không sửa kết quả đã gửi.
- [ ] Khi thoát giữa lúc nói lại thì các câu đã nói được giữ, các câu còn lại vẫn là bỏ qua.
- [ ] Khi đã bỏ câu nói thì bài vẫn đạt và bài sau vẫn mở.

Trường hợp đặc biệt:

- [ ] Khi đã hết lượt chấm thì nút "Nói 3 câu này" vẫn bấm được và có dòng nói lần này chỉ để tự so; mỗi câu làm theo KB-33, số câu đã bỏ giảm, điểm nói không đổi.

### KB-39. Chưa gửi được kết quả

Màn: `LessonResultScreen_submit-error`.

Tiêu chí chấp nhận:

- [ ] Khi máy chủ lỗi lúc gửi thì người học vẫn thấy điểm, lời báo kết quả đã giữ trên máy và nút "Gửi lại". Lỗi kết nối thì thông báo mất mạng chung hiện trước, đóng rồi thì thấy màn này.
- [ ] Khi đang ở vòng ôn câu sai hay câu nói cuối mà máy chủ lỗi lúc gửi thì app không ngắt người học, chỉ báo ở màn kết quả.
- [ ] Khi đang ở các chỗ đó mà lỗi kết nối thì thông báo mất mạng chung hiện lên; đóng rồi thì về đúng câu đang làm, và màn kết quả báo chưa gửi được nếu lúc đó vẫn chưa gửi xong.
- [ ] Khi chưa gửi được thì app không nói bài sau đã mở và không nói chuỗi ngày đã tăng.
- [ ] Khi gửi lại được thì màn trở thành kết quả bình thường.
- [ ] Khi về lộ trình hay đóng app lúc chưa gửi được thì app tự gửi lại khi có mạng hoặc ở lần mở sau.
- [ ] Khi một kết quả được gửi hai lần thì chỉ tính một lần.
- [ ] Khi máy chủ từ chối hẳn kết quả của một câu thì câu đó không tính vào điểm; app ghi log mã lỗi, không báo cho người học (trừ khi không còn câu tính điểm nào theo KB-37) và không gửi lại câu đó.
- [ ] Khi gói hết hạn lúc kết quả của bài HSK 2 còn chờ gửi thì kết quả vẫn được gửi và máy chủ vẫn ghi. Chỗ dở của bài HSK 2 được giữ, có gói lại thì học tiếp được.

### KB-40. Chuỗi ngày tăng

Màn: `LessonResultScreen_streak`.

Tiêu chí chấp nhận:

- [ ] Khi bài vừa xong làm chuỗi ngày tăng thì sau màn kết quả có màn chuỗi ngày: số ngày, tuần này, mục tiêu hôm nay, và việc nên làm ngày mai.
- [ ] Khi học thêm bài trong cùng ngày thì màn này không hiện nữa.
- [ ] Khi bấm "Tiếp tục" thì đi tới nơi người học đã chọn ở màn kết quả.
- [ ] Khi học tới hết bài nhưng chưa đạt thì chuỗi ngày vẫn được giữ.
- [ ] Khi không có từ đến hạn thì dòng mời ôn không hiện.

Trường hợp đặc biệt:

- [ ] Khi đây là lần đạt bài đầu tiên thì màn này không hiện dù chuỗi vừa tăng; thay vào đó là các lời mời ở KB-41 và KB-42.

### KB-41. Được mời đăng nhập để giữ tiến độ

Màn: `LessonResultScreen_signup-prompt`.

Tiêu chí chấp nhận:

- [ ] Khi khách đạt bài đầu tiên thì sau màn kết quả có lời mời đăng nhập Google, nói rõ tiến độ đang gắn với máy này.
- [ ] Khi bấm "Để sau" thì học tiếp bình thường, và lời mời này không tự hiện lại; đăng nhập được trong mục Tôi.
- [ ] Khi bấm đăng nhập rồi xong thì đi tiếp; hủy hay lỗi thì quay lại lời mời, vẫn để sau được.
- [ ] Khi đã đăng nhập từ trước thì không thấy màn này, đi thẳng tới lời mời nhắc học (KB-42).
- [ ] Khi người học thoát trước khi tới màn kết quả của lần đạt đầu tiên thì lời mời này và lời mời nhắc học hiện sau màn kết quả đạt kế tiếp.

### KB-42. Được mời bật nhắc học

Màn: `LessonResultScreen_reminder-prompt`, `LessonResultScreen_reminder-denied`.

Tiêu chí chấp nhận:

- [ ] Khi đạt bài đầu tiên thì sau lời mời đăng nhập (người đã đăng nhập thì ngay sau màn kết quả) có lời mời nhắc học, chọn sẵn 20:00, chọn được giờ khác, và thấy trước thông báo với tên app "Tứ Thanh" (`LessonResultScreen_reminder-prompt`). Chữ của thông báo theo spec `profile`, spec này không đặt riêng.
- [ ] Khi bấm bật nhắc thì máy mới hỏi quyền gửi thông báo; máy không cần hỏi thì bật luôn.
- [ ] Khi nói về giờ nhắc thì ghi "khoảng 20:00", vì thông báo có thể trễ ít phút.
- [ ] Khi bấm "Để sau" thì không bật, không hỏi quyền, và app không tự mời lại; bật được trong Cài đặt.
- [ ] Khi máy chưa cho gửi thông báo thì thấy cách bật, nút mở cài đặt thông báo và nút "Để sau" (`LessonResultScreen_reminder-denied`).
- [ ] Khi bật trong cài đặt rồi quay lại thì lời nhắc tự bật với giờ đã chọn và đi tiếp.

### KB-43. Dùng được trên máy nhỏ, chữ lớn và chế độ tối

Tiêu chí chấp nhận:

- [ ] Khi dùng máy màn hình nhỏ (360 x 640) thì mọi dạng bài làm được tới hết: nội dung dài cuộn được, nút chính không bị che.
- [ ] Khi đặt cỡ chữ của máy ở 200% và cỡ chữ Hán ở mức lớn nhất trong Cài đặt, trên máy 360 x 640, thì không chữ nào bị cắt hay đè nhau và pinyin vẫn nằm đúng trên chữ của nó.
- [ ] Khi bật chế độ tối thì mọi màn dùng màu tối; bốn màn có bản thiết kế tối thì khớp thiết kế.
- [ ] Khi phân biệt đúng sai, thanh điệu hay thành phần câu thì luôn có dấu hay chữ đi kèm màu.
- [ ] Khi dùng trình đọc màn hình thì đọc được đề bài, các lựa chọn, trạng thái đang ghi và kết quả, chữ Hán đọc bằng giọng tiếng Trung nếu máy có. Ngoại lệ là các câu hỏi cách đọc (KB-15, KB-16, KB-22), để không lộ đáp án.
- [ ] Khi bảng phản hồi hiện lên thì trình đọc màn hình tự đọc đúng hay sai rồi tới lời giải thích, không cần người học tìm tới bảng.
- [ ] Khi xoay ngang máy thì mọi màn cuộn được tới hết, nút chính vẫn bấm được.

## 4. Giao diện

- **Thiết kế:** đủ 63 màn sáng và 4 màn tối trong [file Figma](https://www.figma.com/design/pmxRnMoPYkfKwfzjxVng8Y). Chưa xuất ảnh và số liệu vào `design/` của feature; phải xuất theo `docs/ops/design-workflow.md` trước khi viết plan giao diện.
- **Các màn hình:** cột đầu bỏ tiền tố `LessonScreen_` ở ba nhóm đầu và `LessonResultScreen_` ở nhóm cuối.

| Màn hình | Mục đích | Kịch bản liên quan |
| --- | --- | --- |
| **Khung chung, 13 màn** | | |
| `loading`, `error` | Tải bài, lỗi tải | KB-1 |
| `correct` (có bản tối) | Trả lời đúng | KB-3 |
| `wrong-first`, `wrong-final` (có bản tối) | Sai lần đầu, sai lần hai | KB-4 |
| `exit-dialog`, `resume-dialog` | Thoát, học tiếp | KB-5 |
| `word-sheet` | Bảng nghĩa nhỏ | KB-6 |
| `report-dialog` | Báo lỗi câu | KB-7 |
| `exam-question`, `exam-submit-dialog` | Làm và nộp phần kiểu đề | KB-8 |
| `exam-review` | Xem lại phần kiểu đề | KB-9 |
| `review-mistakes` | Vòng ôn câu sai | KB-10 |
| **Từng dạng bài, 25 màn** | | |
| `intro-word`, `intro-sentence`, `intro-grammar` | Thẻ giới thiệu | KB-12 |
| `choose-meaning` | Chọn nghĩa | KB-13 |
| `choose-image` | Chọn hình | KB-14 |
| `choose-pinyin` | Chọn pinyin | KB-15 |
| `tone-contrast` | Phân biệt thanh | KB-16 |
| `match-pairs` | Ghép cặp | KB-17 |
| `true-false` | Đúng hay sai | KB-18 |
| `build-sentence` | Xếp câu | KB-19 |
| `fill-blank` | Điền chỗ trống | KB-20 |
| `remove-extra` | Bỏ từ thừa | KB-21 |
| `type-pinyin` | Gõ pinyin | KB-22 |
| `write-character-hint-3`, `-hint-2`, `-hint-1`, `-hint-0` | Viết chữ, bốn mức gợi ý | KB-23 |
| `write-character-wrong-direction`, `-wrong-order` | Báo nét sai | KB-24 |
| `read-aloud`, `speak-hidden` | Câu nói | KB-25 |
| `dialogue-partner-turn`, `dialogue-user-turn`, `dialogue-scored`, `dialogue-last-turn` | Hội thoại | KB-26 |
| **Ghi âm, 17 màn** | | |
| `mic-rationale` | Giải thích trước lần ghi đầu | KB-27 |
| `mic-denied`, `mic-blocked` | Không có quyền micro | KB-28 |
| `recording`, `scoring` | Đang ghi, đang chấm | KB-29 |
| `speech-passed`, `speech-failed` (có bản tối), `speech-sentence` | Kết quả chấm | KB-30 |
| `speech-tone-named`, `speech-tone-unknown` | Phản hồi về thanh | KB-31 |
| `no-speech`, `too-noisy`, `wrong-text`, `scoring-error` | Chưa chấm được | KB-32 |
| `quota-before-recording`, `quota-exceeded` | Hết lượt | KB-33 |
| `speaking-off-dialog` | Tắt câu nói tới hết bài | KB-34 |
| **Kết quả bài, 8 màn** | | |
| `passed` (có bản tối) | Đạt | KB-36 |
| `failed` | Chưa đạt | KB-37 |
| `speaking-skipped` | Đạt, đã bỏ câu nói | KB-38 |
| `submit-error` | Chưa gửi được kết quả | KB-39 |
| `streak` | Chuỗi ngày tăng | KB-40 |
| `signup-prompt` | Mời đăng nhập | KB-41 |
| `reminder-prompt`, `reminder-denied` | Mời nhắc học | KB-42 |

Trạng thái có trong kịch bản mà chưa có màn thiết kế, dựng bằng thành phần có sẵn: âm thanh hay hình của một câu không tải được; ô ghép cặp đúng và sai; viết xong một chữ, nét mẫu sau hai lần sai (theo `WritingScreen_hint`, `WritingScreen_done`); từ đã lưu; báo lỗi đã gửi hay chưa gửi được; máy không có micro; thẻ điểm nói khi mọi câu đều tự so; bài cần cập nhật app, chưa tính được điểm vì không tải được câu hỏi (cả hai theo `LessonScreen_error`, lời khác); kết quả của bài chỉ có thẻ và câu nói (theo `LessonResultScreen_passed`, bỏ phần trăm).

## 5. Quảng cáo

**Màn hình không có quảng cáo (nếu spec muốn giữ):** mọi màn. Bản 1 không có quảng cáo (ADR-1006).

| Vị trí | Định dạng | Màn hình | Khi nào hiển thị | Giới hạn tần suất | Khóa bật tắt |
| --- | --- | --- | --- | --- | --- |
| Không có | | | | | |

## 6. Dữ liệu và phân tích

**Dữ liệu lưu trên máy:** theo bảng ở ADR-1001, mục 1. Thêm một mốc chưa có trong bảng đó là "đã mời đăng nhập", để lời mời chỉ tự hiện một lần; plan phải nêu lại.

| Dữ liệu | Mục đích | Giữ trong bao lâu |
| --- | --- | --- |
| Chỗ đang làm dở: mã và phiên bản bài, số phút của bài, câu đang làm, phần đã chọn hay nét đã viết ở câu đó, các câu đã trả lời, đáp án phần kiểu đề chưa nộp, đã tắt câu nói hay chưa | Học tiếp đúng chỗ; lộ trình tính số phút còn lại | Tới khi bài chốt hoặc làm lại từ đầu; gói hết hạn không xóa |
| Kết quả chưa gửi được | Gửi lại | Tới khi máy chủ nhận hoặc từ chối hẳn |
| Bản ghi âm tạm, trong bộ nhớ riêng của app | Nghe lại, gửi lại khi máy chủ lỗi | Tới khi rời câu, thoát bài hay ghi lại; file sót thì xóa ở lần mở app sau |
| Cài đặt: hiện pinyin, giờ nhắc, mốc đã mời đăng nhập và đã mời nhắc | Giữ lựa chọn của người học | Tới khi xóa dữ liệu app |
| Mốc "hôm nay đã học" | Chỉ để không nhắc khi đã học (ADR-1005) | Tới ngày sau |

**Dữ liệu gửi đi:** bản ghi giọng nói gửi tới máy chủ của app rồi tới dịch vụ chấm, chấm xong thì xóa ở cả hai nơi. Kết quả từng lần trả lời, gồm cả lần làm lại, gửi tới máy chủ một lần khi bài chốt, kèm danh sách câu bị bỏ và lý do; câu nói chưa làm lúc đó gửi là bỏ qua, làm sau thì gửi bổ sung. Kết quả của vòng ôn câu sai không gửi. Báo lỗi chỉ gồm mã bài, phiên bản, mã câu, loại lỗi.

**Sự kiện phân tích:** đây là đề xuất, lấy từ mục 9 của bản đề xuất app, thêm `passed` ở `lesson_completed` và `lesson_id` ở ba sự kiện cuối; chỉ có hiệu lực khi spec được xác nhận. Sự kiện bắt đầu thi vượt nằm ở spec `path`. Không kèm dữ liệu cá nhân, chữ người dùng gõ, âm thanh hay điểm từng âm.

| Tên sự kiện | Khi nào ghi | Tham số | Dùng để trả lời câu hỏi gì |
| --- | --- | --- | --- |
| `lesson_started` (đề xuất) | Vào câu đầu của bài, mỗi lượt học một lần, gồm cả lượt "Học lại"; học tiếp bài dở hay "Tải lại bài" thì không ghi lại | `lesson_id` | Bao nhiêu người bắt đầu từng bài |
| `lesson_completed` (đề xuất) | Một lần mỗi lượt học đã chốt: khi đã ở màn kết quả và lượt gửi đầu có kết cục, theo điểm của máy chủ, gửi lỗi thì theo điểm app tính; rời màn hay học lại trước lúc đó thì ghi lúc ấy, theo điểm của máy chủ nếu máy chủ đã trả lời, chưa thì theo điểm app tính. Gửi lại sau đó không ghi thêm và không sửa | `lesson_id`, `passed`, `score` (bỏ trống khi bài không có câu tính điểm, hay khi chưa tính được điểm vì câu bị từ chối theo KB-37, lúc đó `passed` là `false`; là số nguyên làm tròn xuống, như số trên màn), `speaking_skipped` (số câu nói bị bỏ qua) | Bài nào quá khó, bao nhiêu người bỏ câu nói |
| `lesson_exited` (đề xuất) | Xác nhận thoát khi bài chưa chốt | `lesson_id`, `exercise_index` (số thứ tự câu đang làm, đếm từ 1 như số trên thanh tiến độ, không tính câu bị bỏ vì thiếu file) | Người học bỏ ở câu nào |
| `speech_scored` (đề xuất) | Có kết quả chấm hoặc lỗi | `lesson_id`, `status`, `wait_ms` | Chấm có nhanh và ổn định không |
| `speech_quota_reached` (đề xuất) | Lần đầu hết lượt trong ngày | `lesson_id`, `is_premium` | 5 lượt miễn phí có đủ không, hết ở bài nào |
| `word_saved` (đề xuất) | Lưu một từ trong bài | `lesson_id`, `hsk_level` | Nút Lưu có được dùng không |

`paywall_viewed`, `sign_in_completed` do feature gói trả phí và đăng nhập ghi, với `source` là bài học.

**Quyền của app và dịch vụ bên ngoài:**

| Quyền hay dịch vụ | Khi nào hỏi | Khi bị từ chối |
| --- | --- | --- |
| Micro (`RECORD_AUDIO`), mọi phiên bản Android | Lần chạm nút nói đầu tiên, sau lời giải thích của app | Bỏ qua câu nói, bài vẫn học tới hết |
| Gửi thông báo (`POST_NOTIFICATIONS`), Android 13 trở lên | Sau khi người học bấm bật nhắc | Chỉ cách bật trong cài đặt, app không tự mời lại |
| Dịch vụ chấm phát âm bên ngoài, máy chủ gọi | Không hỏi riêng; nói rõ ở lời giải thích trước lần ghi đầu | Không đồng ý thì không ghi, không gửi |

Play Console: khai "Voice or sound recordings" trong Data safety, mục đích là chức năng của app (ADR-1002, mục 7). Micro khai là phần cứng không bắt buộc.

## 7. File tĩnh trên R2

| Nhóm file | Dung lượng ước tính | Khi nào tải | Khi không tải được |
| --- | --- | --- | --- |
| Âm thanh của bài | Khoảng 1 MB mỗi bài (ước lượng, chưa đo) | Lúc mở bài, tải trước cho cả bài | Vào bài sau 10 giây, câu thiếu có nút thử lại rồi bỏ qua |
| Hình của thẻ từ và câu chọn hình | Khoảng 0,5 MB mỗi bài (ước lượng, chưa đo) | Lúc mở bài | Thẻ từ bỏ hình; câu chọn hình thì thử lại rồi bỏ qua |
| Nét chữ, mỗi chữ một file (ADR-1007) | Vài KB mỗi chữ | Lúc mở bài có câu viết chữ | Thử lại rồi bỏ qua câu đó |

Không có file riêng cho tiếng chậm: app phát chậm chính file thường. Lỗi kết nối lúc tải file thì theo KB-1.

File giấy phép của dữ liệu nét nằm cạnh dữ liệu trên R2 và trong màn giấy phép của app.

## 8. Cờ tính năng

| Tên cờ | Mặc định | Ý nghĩa |
| --- | --- | --- |
| `feature_lesson_enabled` | tắt | Bật để học được bài. Bản staging bật sẵn |
| `feature_tone_feedback_enabled` | tắt | Bật lời nói về thanh, đường giọng và điểm thanh (KB-31). Chỉ bật khi phép thử độ chính xác đạt (ADR-1002, mục 6). Staging cũng để tắt, test bật riêng |

Số lượt chấm mỗi ngày và ngưỡng đạt của câu nói do máy chủ giữ và trả về, app không có khóa riêng.

## 9. Câu hỏi còn mở

Câu hỏi nêu cho dev, đã có trả lời, nằm ở cuối mục, sau phần đã chốt.

### Việc AI đã tự chốt

Dev giao AI tự quyết ngày 2027-01-01. Đổi dòng nào thì ghi vào đây trước khi xác nhận spec.

| Việc | Quyết định | Lý do |
| --- | --- | --- |
| Thứ tự trong bài | Phần học, phần kiểu đề, vòng ôn câu sai, kết quả | Màn ôn câu sai ghi "làm lại là xong bài", nên nó đứng cuối |
| Lúc bài chốt | Ngay khi không còn câu tính điểm nào chờ làm và có ít nhất một câu tính điểm đã xong (bài có phần kiểu đề thì là lúc nộp), trước vòng ôn câu sai. Bài chỉ có thẻ và câu nói, hay mọi câu tính điểm đều bỏ bằng nút dành cho trình đọc màn hình, thì chốt khi tới hết bài. Mọi câu tính điểm đều bị bỏ mà có câu vì lý do khác thì không chốt, không gửi, giữ chỗ dở | Vòng ôn và các câu nói cuối không đổi điểm bài, nên thoát ở đó không được làm mất bài đã học. Không có câu nào được trả lời thì không có gì để kết luận |
| Mọi câu tính điểm bị bỏ vì nhiều lý do | Có câu không tải được file thì "Tải lại bài"; không có mà có dạng app chưa biết thì báo cập nhật app, kèm "Thử lại"; chỉ còn câu hỏng nội dung thì màn không tải được bài kèm "Thử lại" | Đưa ra việc dễ làm nhất mà có thể giúp học được bài |
| Vòng ôn câu sai | Chỉ câu của phần học, mỗi câu một lần, không tính câu nói | Câu kiểu đề đã xem lại sau khi nộp; câu nói tốn lượt chấm |
| Ghép cặp tính điểm | Ghép sai từ hai lần là câu sai | Cần một kết quả đúng hay sai cho cả câu; một lần chạm nhầm trong nhiều cặp chưa phải là không biết |
| Viết chữ tính điểm | Sai khi một nét sai hai lần. Xin gợi ý không trừ điểm bài, chỉ ghi vào kết quả gửi đi | Điểm bài không nên phạt người xin gợi ý; máy chủ vẫn biết để tính lịch ôn |
| Kẹt ở một nét | Nét mẫu đã hiện mà vẫn không nhận thì app điền nét đó | Không để việc nhận nét chặn cả bài |
| Bật trình đọc màn hình ở câu viết chữ | Có nút bỏ qua, không tính điểm | Viết theo nét cần nhìn màn hình |
| Gõ pinyin | Không dấu hay dấu một phần thì đúng, có một dấu sai thanh thì sai; bỏ qua dấu cách và chữ hoa | Gõ dấu là chủ động trả lời về thanh; thiếu dấu không phải là trả lời sai |
| Nghe chậm | App phát chậm trên máy, 0,7 lần | Không phải làm và tải thêm một file cho mỗi tiếng |
| Xoay màn hình | Không khóa hướng | Người dùng máy tính bảng hay giá đỡ vẫn học được; phần đang làm được giữ |
| Làm tròn điểm | So với ngưỡng bằng số thật, hiện số làm tròn xuống | Không bao giờ hiện 80% mà lại chưa đạt |
| Điểm nói | Mỗi câu lấy lần chấm cao nhất, điểm nói là trung bình các câu có chấm | Khuyến khích đọc lại |
| Đọc lại câu nói | Không giới hạn số lần ngoài lượt chấm trong ngày; quy tắc sai hai lần không áp cho câu nói | Hội thoại và màn kết quả đều có nút đọc lại |
| Lượt hội thoại không chấm | Vẫn ghi âm, không gửi đi, tự đi tiếp | Giữ nhịp hội thoại mà không tốn lượt |
| Thời gian ghi tối đa | 15 giây, rồi tự dừng và gửi | Số đề xuất ở ADR-1002, đủ cho câu HSK 1-2 |
| Chờ chấm tối đa | 15 giây | Đích là dưới 2 giây; quá 15 giây thì cho gửi lại. Máy vẫn có mạng thì không hiện thông báo mất mạng, theo ngoại lệ ở ADR-1001, mục 7 |
| Rời câu khi đang chờ chấm | Không trừ lượt; máy chủ chịu chi phí nếu dịch vụ đã chấm | Bản đề xuất đã duyệt (mục 4) ghi thoát giữa chừng thì số lượt không đổi |
| Gửi kết quả | Lưu trên máy sau từng câu, gửi một lần khi bài chốt, câu nói chưa làm gửi luôn là bỏ qua. Câu nói làm sau đó gửi bổ sung bằng mã mới, máy chủ lấy kết quả mới thay cho "bỏ qua" | "Làm lại từ đầu" phải xóa được các câu của lần dở; thoát sau lúc chốt không phải gửi gì thêm; kết quả đã gửi thì không sửa |
| Điểm trên màn kết quả | Theo máy chủ khi có trả lời; app và máy chủ dùng cùng một luật tính điểm ([hợp đồng dữ liệu](../../research/lesson-contract.md), mục 5) | Bài sau mở theo máy chủ, nên điểm trên màn không được nói khác |
| Học tiếp bài dở | Nút "Học tiếp" vào thẳng câu dở; lối khác mới hỏi | Nút đã nói rõ ý định, hỏi nữa là thừa một chạm |
| Bài không có câu tính điểm | Bài vốn chỉ có thẻ và câu nói: học hết là đạt. Mọi câu tính điểm mất vì lỗi tải, dạng app chưa biết hay nội dung hỏng: không kết luận | Lỗi của app hay của nội dung không được thành một bài đạt |
| Sau bài đầu đạt | Kết quả, mời đăng nhập, mời nhắc học. Bỏ màn chuỗi ngày ở lần này | Chuỗi 1 ngày chưa có gì để xem; không để bốn màn nối nhau |
| Lời mời đăng nhập | Tự hiện một lần | Giống lời mời nhắc học, tránh làm phiền |
| Chuỗi ngày khi chưa đạt | Học tới hết bài là giữ được chuỗi | Đề xuất ghi "xong một bài", người học đã bỏ công. Máy chủ tính |
| Phần dùng chung | Khung câu hỏi và các dạng bài ở module core mới `:core:exercise` (tên đề xuất); ghi âm ở `:core:audio` | Bài thi vượt, kiểm tra đầu vào, ôn tập và luyện viết cùng dùng; feature không được phụ thuộc nhau (ADR-0001) |
| Dạng bài chưa làm xong | App không khai với máy chủ là hiểu dạng đó | Làm được từng lát mà bài vẫn chạy |

### Mâu thuẫn đã thấy và cách xử lý trong spec này

| Chỗ lệch | Spec theo |
| --- | --- |
| App không được tự so điểm câu nói (ADR-1002), nhưng thiết kế đánh dấu đạt hay không cho từng chữ, âm đầu, vần, mà hợp đồng chỉ có `passed` cho cả câu | Đề xuất thêm ở mục 8 của hợp đồng, xem câu hỏi 1 |
| Màn câu nói hiện số lượt còn lại trước lần ghi đầu, nhưng hợp đồng chỉ trả `remaining` sau khi chấm | Đề xuất thêm ở mục 8 của hợp đồng, xem câu hỏi 1 |
| Hán Việt trong hợp đồng chỉ có cùng nghĩa hay không; nội dung mẫu có ba mức lệch, gần, trùng | Dùng hai mức: lệch thì cảnh báo; gần và trùng thì hiện âm, kèm `note` nếu có |
| Lời giải thích vì sao sai chỉ có ở dạng có `options`; màn sai lần đầu áp cho cả xếp câu, bỏ từ thừa, gõ pinyin | Không có lời riêng thì chỉ mời thử lại |
| Đề xuất mục 4 nói lượt chỉ trừ khi có kết quả chấm; hợp đồng và thiết kế trừ lượt khi đọc sang từ khác | Trừ, vì dịch vụ đã chấm, và ghi rõ trên màn |
| Đề xuất mục 4 nói thoát giữa chừng thì số lượt không đổi; bản ghi đã gửi thì máy chủ vẫn có thể chấm | Theo đề xuất: không trừ lượt. Máy chủ chịu chi phí của lần chấm đó |
| ADR-1002 bắt nói có bên thứ ba chấm; chữ trên `mic-rationale` chỉ ghi "dịch vụ chấm phát âm" | Đổi thành: "File ghi âm được gửi tới máy chủ của app và một dịch vụ chấm bên ngoài, chấm xong là xóa." |
| ADR-1005 ghi "khoảng 20:00"; thiết kế ghi "Bật nhắc lúc 20:00" và "Lời nhắc lúc 20:00 tự bật" | Thêm chữ "khoảng" |
| Sổ lỗi sai chỉ bỏ câu khi đúng ở hai ngày khác nhau; màn `review-mistakes` dễ hiểu là làm lại ngay thì câu không vào ôn tập | Câu sai lần đầu luôn vào sổ lỗi sai, làm lại trong bài không gỡ ra |
| Phần kiểu đề HSK 1 hiện pinyin, nhưng hợp đồng không có trường nói phần nào hiện | HSK 1 hiện, HSK 2 ẩn, app suy ra từ cấp của bài, trường `hskLevel` trong JSON bài |

### Thứ tự làm đề xuất

Lát 0 là phần nền, chưa có màn nào. Từ lát 1, mỗi lát chạy được trên bản staging với dữ liệu giả; lát 1 là một bài trọn vẹn từ lộ trình tới kết quả rồi bài sau mở. Khi tách ticket, lát lớn chia tiếp thành phần xử lý và phần giao diện.

| Lát | Nội dung | Kịch bản |
| --- | --- | --- |
| 0 | Phần nền, sáu ticket ở bảng dưới | Chưa trọn kịch bản nào |
| 1 | Lộ trình tối thiểu (spec `path`, lát 1), mở bài, làm thẻ từ, thẻ câu, chọn nghĩa, đúng sai, xem điểm. Kết quả gửi một lần khi bài chốt, máy chủ giả trả trạng thái mở khóa. Bài giả có ít nhất 5 câu tính điểm. Thoát giữa bài thì về lộ trình, chưa lưu chỗ dở. Gửi kết quả bị lỗi thì vẫn giữ điểm trên màn, có nút "Gửi lại", không nói bài sau đã mở; thoát khỏi màn thì kết quả mất, vì chưa có hàng chờ | KB-1, KB-2, KB-3, KB-4, KB-11, KB-12 (trừ thẻ ngữ pháp), KB-13, KB-18, KB-36, KB-37, trừ các tiêu chí ở bảng dưới |
| 2 | Lưu chỗ dở, hàng chờ kết quả, gửi lại | KB-5, KB-39, và phần còn lại của KB-2, KB-36 theo bảng dưới |
| 3 | Các dạng chọn và xếp còn lại, thẻ ngữ pháp | KB-12, KB-14, KB-15, KB-16, KB-17, KB-19, KB-20, KB-21 |
| 4 | Bàn phím pinyin | KB-22 |
| 5 | Tra từ, báo lỗi, vòng ôn câu sai | KB-6, KB-7, KB-10 |
| 6 | Phần kiểu đề | KB-8, KB-9 |
| 7 | Quyền micro, ghi âm, chấm bằng bộ chấm giả, câu đọc theo và câu có từ ẩn | KB-25, KB-27, KB-28, KB-29, KB-30, KB-35 |
| 8 | Lỗi chấm, hết lượt, bỏ qua câu nói, phản hồi thanh sau cờ | KB-31, KB-32, KB-33, KB-34, KB-38 |
| 9 | Hội thoại | KB-26 |
| 10 | Viết chữ, làm cùng feature luyện viết | KB-23, KB-24 |
| 11 | Chuỗi ngày, lời mời đăng nhập, lời mời nhắc học | KB-40, KB-41, KB-42 |

Lát 0 tách thành sáu ticket:

| Ticket | Nội dung |
| --- | --- |
| a. Vỏ app | Không quảng cáo, không gọi UMP, gỡ AppsFlyer, `:app` tự khai báo luật sao lưu (ADR-1006; ADR-1003, mục 2) |
| b. `:core:api` và `:core:api-fake` | `:core:api` chỉ gồm interface repository, model, phần đọc JSON và kiểm `AssetPath`; bản giả chạy bằng JSON mẫu theo hợp đồng. Retrofit, phiên khách và xử lý 401 để tới khi có backend (ADR-1001) |
| c. `:core:designsystem` | Token và thành phần dùng chung còn thiếu so với thiết kế, cùng phông chữ Hán (ADR-1007) |
| d. `:core:exercise` | Khung câu hỏi kèm khung đăng ký dạng bài; mỗi dạng tự khai trong file riêng để các lát sau ít sửa chung một chỗ |
| e. `:core:audio` và file mẫu | Phát tiếng, có nghe chậm. File mẫu (tiếng, hình) đóng sẵn cho staging và test, đọc qua `RemoteAssets`, giả lập được lỗi tải; cách nối ở dưới. Tiếng mẫu là tiếng tổng hợp bằng bộ giọng nói có giấy phép mở chạy trên máy dev, không dùng giọng hệ thống của Apple; không có bộ nào đạt giấy phép thì sinh lúc chạy bằng `TextToSpeech` của máy thử. Cần ticket b xong trước |
| f. Gói thiết kế | Xuất ảnh và số liệu của `path`, `lesson` vào `design/`; đang làm ở nhánh `claude/thiet-ke-path-lesson` |

**File mẫu của ticket e.** Tiếng và hình mẫu đóng trong `:core:api-fake`, cạnh JSON mẫu dùng chúng, không đưa lên R2. Chỉ staging và test phụ thuộc module này nên bản production không có file mẫu. Trước khi phát hành phải thay bằng giọng thật. Feature vẫn chỉ gọi `RemoteAssets.load`, không biết file tới từ đâu.

`AssetsModule` của `:core:assets` đã cung cấp `RemoteAssets` bằng `@Provides`. Khai thêm một `RemoteAssets` ở staging thì Hilt báo trùng và build hỏng; `@TestInstallIn` chỉ thay được trong test, và module này là `internal` nên module khác không dẫn tới được. Vì vậy ticket sửa `:core:assets` theo cách `LocallyEnabledFlags` của `:core:config` đang làm:

- `:core:assets` khai một interface nguồn file trên máy (tên đề xuất `LocalAssetSource`) và một tập `@Multibinds` các nguồn đó, mặc định rỗng. `AssetsModule` bọc `DefaultRemoteAssets`: hỏi các nguồn trong tập trước, nguồn nào không có file đó thì tải từ R2 như cũ. Tập rỗng thì hành vi không đổi.
- `:core:api-fake` có lớp đọc file đóng sẵn theo `AssetPath`, trả `Ready`, hay trả `Unavailable` với lý do đặt trước (`NETWORK`, `NOT_FOUND`, `OTHER`) cho từng đường dẫn. Lý do `NETWORK` cũng được báo tới `NetworkFailureReporter` như lỗi tải thật, để thử được thông báo mất mạng ở KB-1.
- Một Hilt module trong `app/src/staging` thêm lớp đó vào tập bằng `@IntoSet`. Production không có module này, và có test kiểm tập rỗng ở production.
- Unit test của feature dựng thẳng lớp giả, không cần Hilt.

`:core:assets` là phần chung với dự án mẫu, nên PR đề xuất thay đổi này về đó (`docs/ops/from-app.md`).

Tiêu chí của lát 1 để lại cho lát sau:

| Kịch bản | Tiêu chí | Lát |
| --- | --- | --- |
| KB-1 | Tải nét chữ, lỗi kết nối lúc tải nét chữ | 10 |
| KB-4 | Bảng nghĩa của đáp án vẫn đóng khi sai lần đầu | 5 (lát 1 chưa có bảng nghĩa) |
| KB-2 | Câu hỏi cách đọc không có nút "Pinyin", không có loa tới khi câu đã xong | 3 (chọn pinyin, phân biệt thanh), 4 (gõ pinyin) |
| KB-2 | Hệ thống đóng app rồi mở lại vẫn ở câu đó | 2 |
| KB-2 | Giữ nét đã viết khi xoay máy | 10 |
| KB-2 | Đang ghi âm mà xoay máy hay hệ thống đóng app | 7 |
| KB-36 | Chốt khi nộp phần kiểu đề, gộp điểm phần kiểu đề | 6 |
| KB-36 | Chốt trước vòng ôn câu sai | 5 (lát 1 chốt rồi tới thẳng kết quả) |
| KB-36 | Thẻ điểm nói, câu nói sau câu tính điểm cuối, bài chỉ có thẻ và câu nói | 7 |
| KB-36 | Thẻ điểm nói khi mọi câu đều tự so | 8 |
| KB-36 | Mọi câu tính điểm được bỏ qua nhờ nút của trình đọc màn hình | 10 |
| KB-36 | Học lại bài đã đạt giữ điểm cao nhất | 2 |
| KB-36 | Giữ chỗ dở khi mọi câu tính điểm đều bị bỏ | 2 |
| KB-37 | Câu phần kiểu đề gộp một dòng | 6 |

KB-43 áp cho mọi lát có giao diện. Mọi lát cần lát 0. Lát 3 tới 7, 10 và 11 cần thêm lát 1 và 2, rồi làm song song được; lát 8 cần lát 7; lát 9 cần lát 7 và 8, vì hội thoại có bỏ qua câu nói và hết lượt giữa đoạn. Lát 11 cần feature đăng nhập và phần gửi nhắc học.

Phụ thuộc quyết định: ADR-1001, ADR-1002, ADR-1003, ADR-1005, ADR-1006, ADR-1007, đã `accepted` ngày 2027-01-01 (ADR-1008).

### Điều kiện phát hành

Không chặn việc viết code với dữ liệu giả, nhưng thiếu một điều thì không mở `feature_lesson_enabled` cho người dùng thật:

- Tiếng trong bài là giọng thật, không còn tiếng tổng hợp của bản staging.
- Có người biết tiếng Trung và Hán Việt duyệt xong nội dung bài, âm Hán Việt, giải thích đáp án sai và lời khuyên phát âm của ít nhất một chặng HSK 1 (5 bài). Nội dung mẫu do AI soạn không đưa vào bản phát hành.
- Đã chọn hãng chấm phát âm, và hãng cam kết bằng văn bản là xóa bản ghi ngay sau khi chấm (ADR-1002, mục 5). Lời giải thích ở KB-27 hứa điều này với người học.
- Các việc của người ở ADR-1002, mục 7 và 8, và ở ADR-1007 (xem lại giấy phép dữ liệu nét) đã xong.
- App có màn giấy phép, trong đó có giấy phép OFL của phông chữ Hán (ADR-1007, mục 2).

### Câu hỏi cho dev

1. **Máy chủ có nhận phần thêm cho bài học ở [hợp đồng dữ liệu](../../research/lesson-contract.md), mục 8.2, không?** Gồm lượt chấm còn lại khi mở bài, `passed` của từng chữ, âm đầu, vần, lấy lại phiên bản cũ của bài đang dở, và hoàn lượt khi người học rời câu.
   - Đề xuất của AI: có. App làm trước với dữ liệu giả có đủ các trường này.
   - Trả lời: có. AI chọn ngày 2027-01-01 theo lời dev giao AI tự quyết (ADR-1008), vì thiết kế cần các trường này. Backend do dev làm sau; làm khác thì sửa hợp đồng rồi sửa spec theo.

## 10. Lịch sử

| Ngày | Người | Nội dung |
| --- | --- | --- |
| 2027-01-01 | AI | Tạo bản đầu từ yêu cầu và đề xuất đã duyệt |
| 2027-01-01 | AI | Sửa sau rà soát độc lập: thêm lát 0, chốt bài trước vòng ôn câu sai, luật lỗi kết nối, định nghĩa câu đã xong, trình đọc màn hình, trường hợp ngắt giữa chừng; chuyển hai câu hỏi sang điều kiện phát hành |
| 2027-01-01 | AI | Bỏ câu hỏi về chờ chấm quá 15 giây, vì ADR-1001, mục 7, đã có ngoại lệ |
| 2027-01-01 | AI theo ADR-1008 | Xác nhận spec và trả lời câu hỏi 1. AI xin dev (anh Nhật) duyệt spec này cùng các tài liệu khác; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Đây là lời giao chung, không phải lời duyệt riêng cho nội dung spec này |
| 2027-01-01 | AI theo ADR-1008 | Rà soát độc lập lần hai: không có điểm chặn, 11 điểm nên sửa, đã sửa. Ở spec này: tách lát 0 thành sáu ticket, lúc bài chốt, câu nói chưa làm gửi là bỏ qua, điểm theo máy chủ, lỗi kết nối ở KB-39, gửi lỗi ở lát 1, lát 9 cần lát 8 |
| 2027-01-02 | AI theo ADR-1008 | Rà soát độc lập lần ba: không có điểm chặn, 6 điểm nên sửa, đã sửa. Ở spec này: bài chỉ chốt khi có câu tính điểm đã xong, thứ tự lý do khi mọi câu bị bỏ (KB-11), ba kiểu đề của chọn nghĩa (KB-13), màn kết quả lúc chờ máy chủ, gói hết hạn và câu bị từ chối (KB-39), file mẫu qua `RemoteAssets` ở lát 0 |
| 2027-01-02 | AI theo ADR-1008 | Sửa nhỏ khi tách ticket, giữ `confirmed` vì chỉ làm khớp với ADR-1001, mục 6, không thêm yêu cầu: KB-11, màn cần cập nhật app có thêm nút "Thử lại". Hợp đồng dữ liệu, mục 5, nói rõ trường hợp mọi câu tính điểm bị máy chủ từ chối |
| 2027-01-02 | AI theo ADR-1008 | Thêm một tiêu chí vào KB-37, giữ `confirmed` vì chỉ khớp với hợp đồng dữ liệu, mục 5: máy chủ trả `score` là `null` thì màn báo chưa tính được điểm, có nút làm lại, bài sau không mở. Tách 20 ticket của lát 0 và lát 1 |
| 2027-01-02 | AI theo ADR-1008 | Sửa sau rà soát ticket, giữ `confirmed` vì chỉ làm rõ và khớp hợp đồng dữ liệu: điều kiện chưa tính được điểm ở KB-37, KB-39 và sự kiện `lesson_completed`; tiếng mẫu không dùng giọng hệ thống của Apple; điều kiện phát hành có màn giấy phép OFL. Tách thêm T-021 (từ T-012) và T-022 (từ T-014), tổng 22 ticket |
| 2027-01-02 | AI theo ADR-1008 | Giữ `confirmed` vì chỉ làm rõ: nút "Học lại bài" không có số bài (hợp đồng dữ liệu không có số này); cách đếm `exercise_index` |
| 2027-01-02 | AI theo ADR-1008 | Đổi một tiêu chí của KB-2 khi viết plan T-006: trước đây app khác phát tiếng là dừng, nay tiếng báo ngắn, lời chỉ đường hay lời của trình đọc màn hình, loại chỉ xin app khác nhỏ tiếng, không làm dừng. Lý do: các tiếng này ngắn, không nên cắt ngang từ đang đọc. KB-26 theo KB-2. Rà soát độc lập: không có điểm chặn. AI theo ADR-1008 xác nhận lại, trạng thái `confirmed` |
| 2027-01-02 | AI theo ADR-1008 | Làm rõ ba chỗ khi viết plan T-011, sau rà soát độc lập của plan, giữ `confirmed`. KB-1: câu đã sai lần đầu rồi mới thiếu file ở lần làm lại thì vẫn tính là sai, vì điểm theo lần đầu (KB-4). KB-5: thoát ngay không hỏi khi chưa trả lời câu nào và chưa qua thẻ nào, và khi đang ở một màn của KB-11. KB-11: chọn màn theo lý do của các câu tính điểm bị bỏ; bài vốn không có câu tính điểm thì xét mọi câu bị bỏ |
| 2027-01-02 | AI theo ADR-1008 | Hai tiêu chí mới khi soạn T-012, giữ `confirmed`: câu có nhiều từ có Hán Việt thì mỗi phần ghi rõ là của từ nào (KB-3); sai lần cuối mà câu không có giải thích chung thì hiện lời giải thích của lựa chọn đã chọn (KB-4). Đã rà soát độc lập cùng plan T-012, không có điểm chặn |
| 2027-01-02 | AI theo ADR-1008 | Hai tiêu chí mới ở KB-1 khi viết plan T-021, giữ `confirmed`: file âm thanh đã tải mà máy không phát được thì coi như thiếu file; loa lỗi thì có dòng "Chưa tải được tiếng" ngay dưới hàng loa |
| 2027-01-02 | AI theo ADR-1008 | Làm rõ mục 6 khi chạy thử T-015, giữ `confirmed`, không thêm sự kiện hay tham số: `lesson_completed` ghi khi lượt gửi đầu có kết cục, vì chỉ máy chủ biết câu nào bị từ chối; cách làm tròn `score`; `speaking_skipped` là số câu; `lesson_started` ghi cho cả lượt "Học lại" |
| 2027-01-02 | AI theo ADR-1008 | Làm rõ mục 6 sau khi chạy thử T-015, giữ `confirmed`: rời bài ở thẻ cuối mà máy chủ đã trả lời thì `lesson_completed` ghi điểm của máy chủ, cùng nguồn với trường hợp đã tới màn kết quả |
| 2027-01-02 | AI theo ADR-1008 | Thêm một tiêu chí vào KB-13 khi chạy thử T-014, giữ `confirmed`: đề là cả câu thì tiêu đề gọi là "câu" |
