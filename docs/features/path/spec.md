---
feature: path
status: draft                # draft | confirmed | changed
owner: Nhật
product_owner: Nhật
requests:
  - requests/2027-01-01-lo-trinh.md
design: design/README.md     # chưa có trong repo, xem mục 4
created: 2027-01-01
confirmed:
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

### Nhóm A. Trang học

### KB-1. Mở trang học và thấy bài tiếp theo

Người học mở app mỗi ngày, muốn học tiếp ngay. Màn: `PathScreen_loading`, `PathScreen_default`.

Tiêu chí chấp nhận:

- [ ] Khi lộ trình đang tải thì thấy khung chờ đúng bố cục của trang, bốn tab Học, Ôn tập, Luyện, Tôi vẫn bấm được (`PathScreen_loading`).
- [ ] Khi tải xong thì thấy số ngày của chuỗi, "Hôm nay 6/10 phút" kèm thanh tiến độ, tên khóa "HSK 1 (HSK 3.0)", số và tên chặng, số bài đã xong "2/5 bài" (`PathScreen_default`).
- [ ] Khi tải xong thì trang tự cuộn tới bài cần học tiếp, bài này nổi bật nhất trang và là bài duy nhất có nút.
- [ ] Khi bài tiếp theo chưa học lần nào thì nút ghi "Học"; đang làm dở thì ghi "Học tiếp" kèm số phút còn lại; đã làm mà chưa đạt thì ghi "Học lại" kèm "Được 69%, cần 80%".
- [ ] Khi xem một bài trong danh sách thì thấy chữ Hán chính, pinyin, tên bài tiếng Việt và trạng thái: "Đã xong", số phút, hoặc điều kiện để mở.
- [ ] Khi một bài đã làm nhưng chưa đạt thì bài đó không được tính vào số bài đã xong của chặng.
- [ ] Khi đã học quá mục tiêu ngày thì số phút vẫn tăng (ví dụ "12/10 phút") và thanh tiến độ đầy.

Trường hợp đặc biệt:

- [ ] Khi người mới vào lần đầu thì thấy chuỗi 0 ngày, 0 phút, và bài tiếp theo là bài được xếp ở phần mở đầu.
- [ ] Khi cuộn qua hết chặng cuối của HSK 1 thì thấy tiếp các chặng của HSK 2, tên khóa ghi "HSK 2 (HSK 3.0)".
- [ ] Khi đã xong mọi bài hiện có thì trang nói đã học hết bài hiện có và có lối sang Ôn tập.
- [ ] Khi mất mạng thì thông báo mất mạng chung của app hiện lên; có mạng lại thì trang tự tải tiếp.

### KB-2. Được nhắc ôn từ đến hạn

Màn: `PathScreen_review-due`.

Tiêu chí chấp nhận:

- [ ] Khi có từ đến hạn ôn thì trên đầu lộ trình có thẻ ghi số từ, ví dụ "12 từ đến hạn ôn", kèm nút "Ôn".
- [ ] Khi bấm "Ôn" thì vào phần ôn tập.
- [ ] Khi có thẻ này thì bài tiếp theo vẫn học được ngay, không bắt ôn trước.
- [ ] Khi không còn từ nào đến hạn thì thẻ không hiện và không để lại khoảng trống.

### KB-3. Vào bài và quay về lộ trình

Tiêu chí chấp nhận:

- [ ] Khi bấm nút của bài tiếp theo thì vào thẳng bài đó, không qua màn nào khác.
- [ ] Khi chạm một bài đã xong thì học lại được từ đầu; điểm cao nhất được giữ.
- [ ] Khi học xong và quay về thì lộ trình cập nhật: số bài đã xong, bài mới mở, chuỗi ngày, số phút hôm nay.
- [ ] Khi thoát giữa bài và quay về thì bài đó ghi "Học tiếp" kèm số phút còn lại.

Trường hợp đặc biệt:

- [ ] Khi quay về mà chưa cập nhật được thì lộ trình cũ vẫn hiện kèm một dòng báo và nút thử lại, không thay cả trang bằng màn lỗi.
- [ ] Khi kết quả bài chưa gửi được thì bài sau vẫn khóa, và dòng trạng thái của bài vừa học ghi "Chưa gửi được kết quả" kèm nút gửi lại.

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
- [ ] Khi bấm "Học lại bài 3" thì vào bài 3 từ đầu; bấm "Để sau" thì đóng bảng.
- [ ] Khi ngưỡng của bài khác 80% thì mọi chỗ ghi đúng ngưỡng của bài đó.

### KB-6. Chạm bài cần gói trả phí

Màn: `PathScreen_locked-premium`.

Tiêu chí chấp nhận:

- [ ] Khi chưa có gói thì mọi bài HSK 2 ghi "Có trong gói trả phí" từ trước khi chạm.
- [ ] Khi chạm một bài HSK 2 thì bảng nói gói có gì (mọi bài HSK 2, viết chữ của HSK 2, số lượt chấm phát âm mỗi ngày so với bản miễn phí) và nói rõ HSK 1, ôn tập, pinyin vẫn miễn phí.
- [ ] Khi bấm "Xem gói" thì tới màn gói; mua xong thì quay lại đúng bài vừa chạm. Bấm "Để sau" thì đóng bảng.
- [ ] Khi vừa có gói thì bài đầu của HSK 2 mở ngay dù chưa xong HSK 1; các bài sau trong HSK 2 mở lần lượt.
- [ ] Khi đang ở HSK 1 thì không có bảng mời mua nào tự hiện.

Trường hợp đặc biệt:

- [ ] Khi chưa lấy được giá từ Google Play thì bảng bỏ dòng giá, các phần khác vẫn đủ.
- [ ] Khi gói hết hạn thì bài HSK 2 khóa lại với lý do gói, kết quả các bài đã học vẫn hiện.

### KB-7. Không tải được lộ trình

Màn: `PathScreen_error`.

Tiêu chí chấp nhận:

- [ ] Khi máy chủ lỗi ở lần tải đầu thì hiện "Không tải được lộ trình", lời trấn an tiến độ vẫn còn và nút "Thử lại".
- [ ] Khi bấm "Thử lại" thì hiện khung chờ rồi tải lại; được thì vào trang bình thường.
- [ ] Khi trang đang lỗi thì bốn tab vẫn bấm được.
- [ ] Khi chưa có số chuỗi ngày và số phút để hiện thì hai phần này ẩn, không hiện số 0 hay số đoán.

### Nhóm B. Thi vượt chặng

### KB-8. Xem giới thiệu bài thi vượt

Người học thấy chặng này dễ, muốn bỏ qua. Màn: `CheckpointScreen_intro`.

Tiêu chí chấp nhận:

- [ ] Khi bấm dòng "Thi vượt chặng" của chặng đang học thì tới màn giới thiệu.
- [ ] Khi chạm một chặng đang khóa thì cũng tới màn giới thiệu, và bài thi là của chặng đang học. Mỗi lần thi bỏ qua đúng một chặng.
- [ ] Khi xem giới thiệu thì thấy: thi chặng nào và qua thì mở chặng nào, số câu, số câu được sai, thời gian ước chừng, và lời nói rõ chưa qua thì không mất gì.
- [ ] Khi bấm "Bắt đầu thi" thì vào câu 1; bấm quay lại thì về lộ trình.

Trường hợp đặc biệt:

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

- [ ] Khi bấm nút thoát hay nút quay lại của máy thì app hỏi lại và nói lần thi này sẽ không được lưu; đồng ý thì về lộ trình.
- [ ] Khi app bị đóng giữa bài thi thì lần sau phải thi lại từ câu 1.
- [ ] Khi chặng khác có số câu hay số câu được sai khác thì mọi con số trên màn theo đúng chặng đó.

### KB-10. Vượt được chặng

Màn: `CheckpointScreen_passed`.

Tiêu chí chấp nhận:

- [ ] Khi làm hết bài thi mà sai không quá 4 câu thì hiện "Đã vượt chặng 2", số câu đúng "18/20" và mức cần đạt "Cần đúng từ 16 câu".
- [ ] Khi vượt thì chặng sau mở, và màn cho thấy các bài đầu của chặng đó.
- [ ] Khi có câu sai thì màn ghi số câu đã vào ôn tập; không sai câu nào thì không có dòng này.
- [ ] Khi bấm "Học chặng 3" thì vào bài 1 của chặng 3; bấm "Về lộ trình" thì về trang học, chặng 2 ghi là đã vượt.
- [ ] Khi đã vượt thì các bài của chặng cũ vẫn mở để học lại.

Trường hợp đặc biệt:

- [ ] Khi chưa gửi được kết quả thì màn nói kết quả đã giữ trên máy, chặng sau mở khi gửi được, và có nút "Gửi lại". Không báo chặng đã mở khi máy chủ chưa xác nhận.
- [ ] Khi vượt chặng cuối của HSK 1 mà chưa có gói thì màn nói đã xong HSK 1, lối chính là về lộ trình, và nói HSK 2 nằm trong gói.

### KB-11. Chưa vượt được chặng

Màn: `CheckpointScreen_failed`.

Tiêu chí chấp nhận:

- [ ] Khi sai quá số câu cho phép thì hiện "Chưa vượt chặng 2", số câu sai và số câu được sai.
- [ ] Khi xem màn này thì thấy các bài nên học lại, kèm số câu sai của từng bài, nhiều câu sai đứng trước.
- [ ] Khi bấm "Về lộ trình" thì tiến độ cũ nguyên vẹn, không bài nào bị khóa lại.
- [ ] Khi bấm "Thi lại" thì bắt đầu lại từ câu 1 với đủ số câu được sai. Thi lại bao nhiêu lần cũng được, không phải chờ.

### Nhóm C. Chung

### KB-12. Dùng được trên máy nhỏ, chữ lớn và chế độ tối

Tiêu chí chấp nhận:

- [ ] Khi dùng máy màn hình nhỏ (360 x 640) thì mọi màn cuộn được tới hết, nút chính không bị che.
- [ ] Khi đặt cỡ chữ lớn nhất của app và của máy thì chữ không bị cắt mất.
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
| Chặng đã vượt, đã học hết bài hiện có, dòng báo chưa cập nhật được | Thành phần dòng và thẻ của lộ trình |

## 5. Quảng cáo

**Màn hình không có quảng cáo (nếu spec muốn giữ):** mọi màn. Bản 1 không có quảng cáo (ADR-1006).

| Vị trí | Định dạng | Màn hình | Khi nào hiển thị | Giới hạn tần suất | Khóa bật tắt |
| --- | --- | --- | --- | --- | --- |
| Không có | | | | | |

## 6. Dữ liệu và phân tích

**Dữ liệu lưu trên máy:** không thêm loại nào ngoài bảng ở ADR-1001, mục 1.

| Dữ liệu | Mục đích | Giữ trong bao lâu |
| --- | --- | --- |
| Kết quả bài thi vượt chưa gửi được | Gửi lại khi có mạng hay khi mở app | Tới khi máy chủ nhận hoặc từ chối hẳn |

Lộ trình, chuỗi ngày, số phút và trạng thái mở khóa lấy từ máy chủ mỗi lần, app không tự tính và không lưu bản sao. Chỗ đang làm dở của bài học do spec `lesson` lưu.

**Sự kiện phân tích:** đây là đề xuất, lấy từ mục 9 của bản đề xuất app; chỉ có hiệu lực khi spec được xác nhận.

| Tên sự kiện | Khi nào ghi | Tham số | Dùng để trả lời câu hỏi gì |
| --- | --- | --- | --- |
| `checkpoint_completed` (đề xuất) | Bài thi vượt kết thúc, qua hay chưa qua. Thoát giữa chừng thì không ghi | `unit_id`, `passed` | Bài thi của chặng nào quá khó hay quá dễ |

Lượt xem gói từ bài khóa đo bằng `paywall_viewed` của feature gói trả phí, với `source` cho biết mở từ lộ trình.

**Quyền của app và dịch vụ bên ngoài:** Không có.

## 7. File tĩnh trên R2

Không có. Chữ Hán dùng phông trong app, hình trên lộ trình do app vẽ. File của câu thi theo spec `lesson`, mục 7.

## 8. Cờ tính năng

| Tên cờ | Mặc định | Ý nghĩa |
| --- | --- | --- |
| `feature_path_enabled` | tắt | Bật để mở trang Học và thi vượt chặng. Bản staging bật sẵn |

## 9. Câu hỏi còn mở

Câu hỏi cần dev trả lời nằm ở cuối mục, sau phần đã chốt.

### Việc AI đã tự chốt

Dev giao AI tự quyết ngày 2027-01-01. Đổi dòng nào thì ghi vào đây trước khi xác nhận spec.

| Việc | Quyết định | Lý do |
| --- | --- | --- |
| Thi vượt chặng nào | Luôn là chặng đang học, mỗi lần một chặng, kể cả khi chạm một chặng khóa ở xa | Lời của màn giới thiệu nói qua chặng 2 thì mở chặng 3; nhảy nhiều chặng đã có kiểm tra đầu vào |
| Dạng câu trong bài thi | Không có câu nói, câu viết chữ và thẻ giới thiệu | Màn giới thiệu ghi "nghe, đọc và ghép câu"; câu nói tốn lượt chấm và không tính điểm |
| Thoát giữa bài thi | Không lưu, thi lại từ đầu | Giống kiểm tra đầu vào; lưu lại thì có thể thoát ra tra đáp án |
| Tra từ khi thi | Chỉ sau khi trả lời | Tra trước là lộ đáp án |
| Nút hiện pinyin khi thi | Giữ như bài học | Thiết kế có nút này |
| Chặng vượt bằng thi | Ghi "Đã vượt", các bài vẫn mở; chỉ câu sai vào ôn tập, từ của chặng không tự vào lịch ôn | Người học chưa học các từ đó trong app, đưa hết vào sẽ dồn nhiều từ đến hạn |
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

### Phụ thuộc

- ADR-1001, ADR-1004, ADR-1006 đang ở trạng thái `proposed`; cần dev duyệt trước khi duyệt plan.
- Làm cùng lát đầu của spec `lesson` (mục 9, Thứ tự làm đề xuất): lộ trình tối thiểu chỉ cần KB-1, KB-3 và KB-7 với dữ liệu giả để mở được một bài.

### Câu hỏi cho dev

1. **Máy chủ trả thêm được các thông tin này cho lộ trình không?** Thiết kế cần nhưng [hợp đồng dữ liệu](../../research/lesson-contract.md) chưa ghi: các giá trị của `state`, điểm và ngưỡng của bài, số phút ước chừng, chữ Hán chính kèm pinyin của bài, chuỗi ngày, số phút đã học hôm nay, mục tiêu ngày, số từ đến hạn.
   - Đề xuất của AI: có, gộp trong một lần lấy lộ trình để trang chỉ có một trạng thái tải. App làm trước với dữ liệu giả có đủ các trường này.
   - Trả lời:
2. **Bài thi vượt trả thêm được số câu được sai, và mỗi câu thuộc bài nào không?** Cần cho số câu còn được sai và phần "nên học lại hai bài này".
   - Đề xuất của AI: có, thêm `maxWrong` cho bài thi và `sourceLessonId` cho từng câu. Thiếu `sourceLessonId` thì app bỏ phần bài nên học lại.
   - Trả lời:

## 10. Lịch sử

| Ngày | Người | Nội dung |
| --- | --- | --- |
| 2027-01-01 | AI | Tạo bản đầu từ yêu cầu và đề xuất đã duyệt |
