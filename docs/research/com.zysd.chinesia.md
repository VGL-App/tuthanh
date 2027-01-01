---
package: com.zysd.chinesia
name: Chinesia
version: 3.0.3
surveyed_at: 2027-01-01
surveyed_on: máy thật 23021RAAEG, Android 15, 1080x2400, mật độ 440 (393x873 dp)
network: có mạng
status: draft
---

# APP MẪU: CHINESIA

Quy ước: số trong ngoặc là ảnh `NN-ten` trong `captures/com.zysd.chinesia/`. **[Cây]** là đọc từ cây giao diện, không có ảnh. **[Suy ra]** là chưa thấy trực tiếp. **[APK]** là đọc từ `apk-analysis.md`, không thấy trên máy.

Khảo sát hai lần: lần một dừng ở màn đăng nhập (01 tới 04); lần hai người dùng đã tự đăng nhập, đi từ câu hỏi đầu vào (05 trở đi). Gói miễn phí, chưa mua gì.

## 1. Thông tin

- 3.936.587 lượt cài, khoảng 123k mỗi tháng (lượt cài chia số tháng từ ngày phát hành, không phải tốc độ hiện tại), điểm 4,51, phát hành 04/2024. Nguồn: `web-play.md` mục 1, lấy từ trang Play của app.
- Ba lộ trình quảng bá trên Play (giao tiếp, HSK 3.0, công việc) có thật trong app, nhưng mỗi lộ trình mới làm xong phần đầu (mục 5.1).

## 2. Lần mở đầu

1. Mở app là màn đăng nhập, không có lối dùng thử như khách (01, 02). Năm cách đăng nhập ngoài Google: số điện thoại, email, LINE, X, WeChat (03). Ô đồng ý chính sách đánh dấu sẵn.
2. "Vì sao bạn học tiếng Trung?", chọn tối đa 3 trong 8 lý do (05).
3. Chọn "Luyện thi HSK và chuẩn bị du học" thì có câu hai: đã xác định mục tiêu thi hay mới tìm hiểu (06). Chọn "đã xác định" thì chỉ có **HSK 1 và HSK 2**, kèm câu "Các mục tiêu ôn thi HSK khác đang được phát triển" (07).
4. "AI đang tạo kế hoạch học tập cho bạn" (08), rồi màn kết quả: "Trình độ tiếng Trung: Khởi đầu HSK" và "Khóa học AI đề xuất: HSK 3.0, Nhập môn HSK" (09).
5. Nút "Bắt đầu bài 1" vào thẳng video bài đầu (11). Nút "Xem toàn bộ kế hoạch học" mở danh sách cấp và đơn vị (10).

Ghi nhận:

- Sau đăng nhập: **hai câu hỏi, không có kiểm tra trình độ, không có màn trả phí** trước bài đầu. Nhánh của các lý do khác chưa xem.
- App không hỏi trình độ, nhưng màn kết quả khẳng định "Hiện tại bạn biết một số từ tiếng Trung cơ bản và có hiểu biết sơ bộ về pinyin" (09). Câu này không dựa trên câu trả lời nào.
- Không hỏi giờ nhắc, mục tiêu ngày. Lời mời bật nhắc học chỉ hiện sau khi xong bài đầu (27), đúng lúc hơn ba app kia.

## 3. Bản đồ màn hình

| Màn hình | Mục đích | Vào từ đâu | Ảnh |
| --- | --- | --- | --- |
| Đăng nhập, cách đăng nhập khác | Bắt tài khoản | Mở app | 01 tới 04 |
| Câu hỏi đầu vào, kết quả | Chọn lộ trình | Sau đăng nhập | 05 tới 09 |
| Kế hoạch khóa học | Cấp và đơn vị của HSK 3.0 | Màn kết quả | 10 |
| Cơ bản (trang chủ) | Danh sách bài theo đơn vị | Thanh đáy | 28, 32, 36, 40 |
| Mục tiêu học | Đổi lộ trình, đổi cấp | Chạm tên cấp | 29, 30, 31 |
| Học (video, thẻ, câu kiểm) | Phần một của bài | Nút "Bắt đầu học" | 11 tới 13, 33, 34 |
| Tổng kết bài học | Từ, điểm ngôn ngữ, bài khóa | Cuối phần học | 14 |
| Thẻ từ | Nghĩa Trung và Việt, ví dụ | Chạm từ | 15 |
| Đọc theo, Sửa phát âm | Ghi âm, chấm, sửa | Thẻ từ | 16 tới 20 |
| Luyện tập | Phần hai của bài, kiểu đề thi | Nút "Luyện tập" | 21, 22, 35 |
| Nhận XP, báo cáo, xem lại câu | Kết quả | Nộp bài | 23 tới 25, 42 |
| Nâng cao | Biểu đồ năng lực, Ôn tập, Câu sai, luyện theo kỹ năng | Thanh đáy | 37, 38 |
| Trò chuyện AI | Hội thoại tự do, theo tình huống, giảng dạy | Thanh đáy | 39 |
| Hồ sơ | Cấp XP, chuỗi ngày, thống kê, gói | Thanh đáy | [Cây] |
| Trả phí | Giá, quyền lợi | Lần hai bấm "Ôn tập thông minh" | 41 |

Luồng chính: `Trang chủ > Học (video, thẻ, câu kiểm) > Tổng kết > Luyện tập (nộp cả bộ) > XP > Báo cáo > Bài tiếp theo`.

## 4. Tính năng

- **Đọc thử kế hoạch:** xem tên mọi đơn vị của Nhập môn, HSK 1, HSK 2 trước khi học (10).
- **Ôn tập:** bốn nhóm Cần ôn, Đã ôn, Vừa học, Đã nắm vững; đặt số từ và số điểm ngôn ngữ ôn mỗi ngày; mục mới học chưa đến hạn thì app báo không có gì để ôn **[Cây]**.
- **Câu sai:** đếm "Cần ôn", "Đã nắm vững" và chia theo sáu nhóm Nghe, Nói, Từ vựng, Đọc, Điểm ngôn ngữ, Viết (38). "Ôn tập thông minh" chạy lại đúng các câu đã sai.
- **Biểu đồ năng lực:** năm trục Nghe, Đọc, Từ vựng, Nói, Ngữ pháp, kèm đường trung bình của người cùng trình độ (42). Khóa tới khi xong một đơn vị; mở sau khi xong Đơn vị 1 của HSK 1.
- **Trò chuyện AI:** "Theo tình huống" có độ khó, vai của hai bên, ba nhiệm vụ phải đạt và giới hạn 6 phút; "Giảng dạy" chia 8 chủ đề ở cấp nhập môn, chủ đề 1 miễn phí **[Cây]**, (39). Không bắt đầu cuộc trò chuyện nào.
- **Nâng cao** còn có bốn tab Từ vựng, Pinyin, Nghe, Đọc (37).
- **Podcast, sách nói:** có trong bảng quyền lợi của màn trả phí, chưa tìm thấy lối vào ở tài khoản này.
- **Âm Hán Việt:** không thấy ở thẻ từ, thẻ bài học hay phần giải thích đã xem.
- Không có chế độ viết chữ theo nét trong các bài đã làm.

## 5. Chức năng chính

### 5.1. Ba lộ trình

Nguồn: màn "Mục tiêu học" (29, 31) và "Kế hoạch khóa học" (10), đọc bằng cuộn danh sách.

| Lộ trình | Đã có ở bản tiếng Việt | "Sắp ra mắt" |
| --- | --- | --- |
| HSK 3.0 | Nhập môn HSK; HSK 1 (23 đơn vị, khoảng 300 từ, 40 điểm ngữ pháp); HSK 2 (20 đơn vị, khoảng 200 từ, 45 điểm ngữ pháp) | HSK 3; HSK 4 phần 1 và 2; HSK 5 phần 1 và 2; HSK 6; HSK 7-9 |
| Tiếng Trung thiết thực | Nhập môn; Sơ cấp 1 (130 từ, 35 tình huống); Sơ cấp 2 (110 từ, 40 tình huống); Trung cấp 2 (80 từ, gắn nhãn HSK 2) | Nâng cao 1, Nâng cao 2 |
| Tiếng Trung thương mại | Sơ cấp 1 (190 từ, gắn nhãn HSK 4 phần 1) | Sơ cấp 2, Sơ cấp 3, Trung cấp 3, Nâng cao 1 tới 3 và một cấp nữa |

Danh sách đọc bằng cuộn có thể sót dòng (Tiếng Trung thiết thực nhảy từ Sơ cấp 2 sang Trung cấp 2).

- **Cấp cao nhất của HSK 3.0 bản tiếng Việt hiện là HSK 2.** Lời quảng bá nói cả ba lộ trình, trong app phần lớn là "Sắp ra mắt".
- HSK 1 có khoảng 60 bài, mỗi đơn vị 1 tới 4 bài, đặt tên bằng câu nói ("Bạn tên là gì?", "Bao nhiêu tiền một cái?"); hai bài cuối là kiểm tra tổng hợp. Đơn vị 1 là "Biểu đạt lịch sự hàng ngày", dạy câu chào dùng được ngay.
- Lộ trình chưa chọn thì ghi "Mục tiêu học đang khóa". Bấm "Mở khóa và lập kế hoạch" rồi "Mở khóa mục tiêu" là mở, miễn phí. Hộp thoại hứa "xác định điểm bắt đầu phù hợp với khả năng", nhưng không hỏi và không kiểm tra gì (31).
- Khóa tuần tự: bài chưa tới lượt báo "Hoàn thành bài trước để mở khóa" (36). Chuyển sang HSK 2 được, nhưng mọi bài của HSK 2 cũng khóa với đúng câu đó (40). **Không có thi vượt** ở các màn đã xem. Chưa thử chọn HSK 2 ngay ở câu hỏi đầu vào.
- Không cần điểm đạt: bài luyện tập 0% hay 33% vẫn mở bài sau.

### 5.2. "AI chọn bài" làm gì

Đã thấy: một màn chờ "AI đang tạo kế hoạch" và nhãn "Khóa học AI đề xuất" (08, 09). Kết quả trùng với lựa chọn HSK 1 của người dùng, cộng thêm khóa nhập môn. Sau đó thứ tự bài là danh sách cố định: trả lời sai nhiều hay ít, bài kế tiếp vẫn như cũ trong các bài đã làm. Phần thích ứng thật nằm ở "Câu sai" (chỉ ra lại câu đã sai) và lịch ôn tập.

**[Suy ra]** Với người mới, "AI" ở bước lập kế hoạch là nhãn cho một phép ánh xạ câu trả lời sang khóa. Chưa loại trừ được nhánh khác, ví dụ người chọn lý do khác hoặc đã học lâu.

### 5.3. Một bài học

Mỗi bài có ba phần hiện trên thẻ bài: Học, Luyện tập, Tổng kết (28).

**Phần Học** (bài "Chào CiCi!", HSK 1, khoảng 13 bước theo thanh tiến độ, bảng gộp thẻ với câu kiểm của nó):

| Thứ tự | Bước | `type` tương ứng |
| --- | --- | --- |
| 1 | Lời mở đầu của giáo viên, kèm bản dịch | `intro` |
| 2 | Video hội thoại, chữ Hán, pinyin, nghĩa; đổi tốc độ, xem lại | **chưa có** (video trong bài) |
| 3 | Nghe và chọn tranh phù hợp, 3 tranh (33) | `choose_image` |
| 4 | Thẻ từ 好 | `intro` |
| 5 | Chọn từ đúng để điền vào chỗ trống | `fill_blank` |
| 6, 7 | Thẻ từ 老师; nghe chọn tranh | `intro`, `choose_image` |
| 8, 9 | Thẻ từ 您; nghe và chọn đáp án đúng | `intro`, `fill_blank` có audio |
| 10, 11 | Thẻ cách dùng "您" theo ngữ cảnh; nghe và sắp xếp theo thứ tự nghe được | `intro`, `build_sentence` có audio |
| 12, 13 | Thẻ từ 你们; nghe và chọn đáp án đúng | như trên |
| 14, 15 | Video thứ hai; nghe và chọn đáp án; điền từ vào chỗ trống | như trên |

**Phần Luyện tập** của cùng bài, 3 câu: xác định từ có khớp với tranh không (✓ hay ×); kéo thả để ghép tranh với từ (35); sắp xếp từ thành câu.

Thêm từ các bài sau của HSK 1: nghe và xác định có khớp với tranh không; **đọc một đoạn hội thoại ngắn rồi xác định câu có dấu ★ là đúng hay sai**.

Nhịp chung: một thẻ, một câu kiểm ngay thẻ đó, rồi video. Không có câu nói nào bắt buộc; đọc theo là nút phụ trong thẻ từ.

**Hai cách phản hồi trong một bài:**

- Phần Học: bấm "Nộp bài" từng câu, hiện ngay Đúng hay Sai, câu trả lời của bạn, đáp án, và **Giải thích soạn sẵn**, cả khi đúng (34).
- Phần Luyện tập: làm như đề thi, không báo đúng sai giữa chừng, "Câu trước" và "Câu sau" để sửa, nộp cả bộ có hỏi lại. Xem từng câu sai từ phiếu đáp án ở báo cáo, có giải thích (25).
- Giải thích nói vì sao đáp án đúng. Không nói riêng vì sao lựa chọn của người học sai. Câu sai không được làm lại trong bài; nó vào "Câu sai".

**Kết quả:** 10 tới 16 XP, số câu, số đúng, phần trăm, phiếu đáp án, từ và điểm ngôn ngữ, biểu đồ năng lực (23, 24, 42). Làm sai hết vẫn được 10 XP.

**Thoát giữa chừng:** hỏi "Bước trước / Thoát bài học / Hủy". Vào lại thì hỏi "Tiếp tục" hay "Bắt đầu lại", tiếp tục đúng câu đang dở (thử ở mốc 92%). Riêng bộ ôn câu sai thoát ra là mất: "Nếu thoát, lần làm này sẽ không được lưu" **[Cây]**. Chưa thử thoát giữa phần Luyện tập của bài.

### 5.4. So với `lesson-contract.md`

Chưa có trong mục 3, đã thấy trên máy:

1. **Đoạn đọc hay hội thoại ngắn rồi xét câu ★ đúng hay sai.** `true_false` cần thêm trường ngữ cảnh (`passage` hoặc `turns`).
2. **Bước video trong bài**: video, phụ đề ba dòng, tốc độ, xem lại. `intro.blocks` cần loại khối video.
3. **Audio làm đề của `fill_blank` và `build_sentence`**: nghe rồi xếp theo thứ tự nghe được. Cần trường audio của đề, tách khỏi audio của mảnh.
4. **Chế độ bộ câu**: phản hồi ngay, hay nộp cả bộ như đề thi. Đây là thuộc tính của phần bài, không phải dạng bài mới.
5. `explanation` hiện cả khi trả lời đúng.

Chưa gặp trên máy: viết câu, bài luận, đọc hiểu nhiều câu hỏi con, điền chữ bằng bàn phím **[APK]**.

### 5.5. Chấm phát âm

Vào từ "Theo đọc" ở thẻ từ. App xin quyền micro kèm lời giải thích, rồi ghi ngay, đếm ngược 15 giây, chạm để dừng (16).

| Lần thử | Kết quả | Ảnh |
| --- | --- | --- |
| Im lặng 15 giây, từ 妈 | Mặt buồn, chữ đỏ, "Có 1 chữ phát âm chưa chuẩn", nút "Sửa phát âm" | 17 |
| Phát `nihao.aiff` hai lần, từ 你好 | "Rất tốt, phát âm của bạn rất chuẩn" | 20 |

- Không có điểm số. Chữ sai tô đỏ. Nghe lại giọng mình, thử lại.
- **Im lặng bị tính là đọc sai**, không báo là không nghe thấy gì.
- Màn "Sửa phát âm" (18): tách **âm đầu và vần** thành hai cột (`m`, `ā`); thanh gộp vào vần, không có cột riêng. Có hình động mặt cắt miệng và ảnh môi cho âm đang sai (19), lời khuyên bằng chữ, nghe mẫu, luyện lại.
- **Không nói người học đọc thành thanh nào, không có đường cao độ.** Lời khuyên viết "Bạn có thể đã phát âm sai /mā/", tức là cả âm tiết.
- Lời khuyên có so với tiếng Việt, ý hay nhưng nội dung đáng ngờ: bảo giữ giọng cao và bằng "tương tự như khi đọc từ 'má'" (18). Thanh sắc của tiếng Việt đi lên, gần thanh 2 hơn thanh 1. Cần người biết ngữ âm xác nhận trước khi dùng nhận xét này.
- "Sửa phát âm" ghi "Dùng thử miễn phí: 1"; gói VIP cũng chỉ 30 lượt mỗi ngày.

Mỗi kiểu chỉ thử một lần bằng loa máy tính, không kết luận độ chính xác.

## 6. Kiếm tiền

| Loại quảng cáo | Vị trí | Thời điểm | Tần suất | Thời gian chờ đóng | Ảnh |
| --- | --- | --- | --- | --- | --- |
| Không thấy | Các màn ở mục 3 | Suốt phiên hơn một giờ | - | - | - |

**Giá** (41), đọc trên máy ngày 2027-01-01, nhãn "Ưu đãi năm mới" ở Hồ sơ nên giá có thể là giá khuyến mại:

| Gói | Giá |
| --- | --- |
| Hàng tháng | 149.000 đ mỗi tháng |
| Hàng năm (chọn sẵn, "Phổ biến", "Tiết kiệm 49%") | 899.000 đ mỗi năm, hiện là 74.917 đ mỗi tháng, gạch giá 1.788.000 đ |

Không thấy gói trọn đời. Không thấy lời mời dùng thử 7 ngày hay gói giữ chân khi đóng màn trả phí.

**Chỗ đòi trả phí đầu tiên:** không phải bài học. Năm bài của HSK 1 (Đơn vị 1 và 2) và bài của Nhập môn làm trọn không gặp màn trả phí; bài đầu của Đơn vị 3 cũng vào được. Màn trả phí chỉ hiện khi bấm "Ôn tập thông minh" trong Câu sai lần thứ hai. Nhãn "Dùng thử" cạnh HSK 3.0 trong bảng quyền lợi cho biết có giới hạn, nhưng **chưa tìm được bài nào là bài đầu tiên bị chặn**.

**Lượt miễn phí tính không rõ:** mở bộ ôn rồi thoát ở câu 1 trên 4 là mất lượt, trong khi nút vẫn ghi "Dùng thử miễn phí: 1"; bấm tiếp thì ra màn trả phí.

**Gói VIP vẫn có trần** **[Cây]**: hội thoại AI 50 lượt mỗi ngày, hỏi đáp AI 20, sửa phát âm 30. Ngoài ra XP 1,2 lần và thêm 3 lượt bảo vệ chuỗi mỗi tháng.

**Năng lượng:** không thấy trên trang chủ, trong bài hay trong bảng quyền lợi, dù trả lời sai nhiều câu. Mã có `hsk3_energy_*` **[APK]**; có thể chưa bật cho tài khoản này **[Suy ra]**.

## 7. Giao diện

Số đo từ cây, màu lấy mẫu từ ảnh 20, 28, 34. Cỡ chữ sp không đọc được, chỉ có khung dp.

- **Màu:** nền `#FBF7F7`, thẻ trắng, nút chính `#180705` chữ trắng, sai `#FB575D` trên nền `#FFE7E2`, màn ghi âm nền `#353232` với khung đúng `#476E4D`.
- **Linh vật:** gấu trúc CiCi trong bài và trang chủ.
- **Nút chính** 292x52 dp, góc bo tròn hết; nút ở màn thưởng 313x56 dp, viền đậm. Lề ngang 20 dp. Nút góc 40x40 dp.
- **Trang chủ:** thẻ bài dạng viên thuốc, chữ 216x80 dp, cách nhau 107 dp từ đỉnh tới đỉnh. Thanh đáy bốn mục.
- **Chữ Hán:** mỗi chữ ở thẻ từ rộng khoảng 48 dp, khung cao 70 dp; trong đề câu hỏi khung cao 29 dp; trong ví dụ 32 dp; trong lựa chọn 26 dp. Pinyin đứng trên từng chữ, khung cao 16 dp ở đề và ví dụ, 24 dp ở thẻ từ.
- **Câu hỏi trong phần Học** nằm ở bảng dưới cao 770 dp, mở đè lên video; phần Luyện tập dùng cả màn.
- Bật tắt pinyin và "Báo lỗi câu hỏi" ở menu của từng câu (22).

Lỗi đã thấy: tên bài viền trắng đè lên ảnh, khó đọc (28); nút "Học trongCơ bản" thiếu dấu cách (37); ảnh minh họa bài đầu còn chữ tiếng Anh (12).

**Tiếng Việt:** nhìn chung hiểu được, nhưng nhiều chỗ dịch máy:

- "Số ngày liên thắng", "Chuỗi thắng hoàn hảo" cho chuỗi ngày học (26).
- "Theo đọc" và "Đọc theo" cho cùng một việc; "Bản nghe", "Bản ghi Nghe", "Nội dung nghe", "Nghe hiểu nguyên văn" cho cùng một nhãn **[Cây]**.
- 您 dịch là "Ngài", câu mẫu thành "Giáo viên, xin chào Ngài!" **[Cây]**.
- **Giải thích bị dịch cả chữ Hán:** câu chọn giữa 好 và 您 được giải thích là `Nên chọn "Ngài"`, nên không còn chỉ tới lựa chọn nào trên màn hình **[Cây]**.

## 8. Điểm mạnh, điểm yếu

**Mạnh, đáng học:**

- Vào bài nhanh sau đăng nhập: hai câu hỏi, không có màn trả phí, xin bật nhắc học sau bài đầu.
- Mỗi câu có giải thích soạn sẵn, hiện ngay, cả khi đúng.
- Một bài có hai nhịp: học có phản hồi ngay, rồi luyện kiểu đề HSK nộp cả bộ. Câu ★ và câu khớp tranh gần dạng đề thi HSK.
- Lưu đúng câu khi thoát phần Học, có "Bước trước".
- Câu sai chia theo kỹ năng; biểu đồ năm kỹ năng so với trung bình cùng trình độ.
- Hội thoại AI có vai, nhiệm vụ và thời gian.
- Sửa phát âm có hình động khẩu hình đúng âm đang sai và lời khuyên bằng tiếng Việt.
- Thu phí vào tính năng AI trước, không chặn bài sớm.

**Yếu, chỗ có thể vượt:**

| Yếu | Bằng chứng | Cách vượt |
| --- | --- | --- |
| HSK 3.0 tiếng Việt chỉ tới HSK 2 | 07, 10 | Có HSK 3 sớm; nói rõ trước cấp nào đã có |
| Không kiểm tra đầu vào, không thi vượt | 09, 36, 40 | Bài xếp lớp ngắn, thi vượt từng chặng |
| Nói "AI" nhưng kết luận trình độ không dựa vào dữ liệu | 09 | Chỉ kết luận từ câu đã làm, nói rõ lý do đề xuất |
| Không nói đọc thành thanh nào, không có đường cao độ; im lặng bị tính sai | 17, 18 | `heardTone`, `pitchCurve`, `no_speech` như hợp đồng bài học |
| Bài không bắt nói câu nào | mục 5.3 | Mỗi bài có ít nhất một câu nói, tính điểm riêng |
| Dịch máy, giải thích mất chữ Hán | mục 7 | Người Việt soạn; giữ chữ Hán và pinyin trong giải thích |
| Không có âm Hán Việt | 15 | Đưa vào thẻ từ: 老师 lão sư, 同学 đồng học |
| Không nói vì sao lựa chọn đã chọn là sai | 25, 34 | Giải thích theo từng đáp án sai |
| Câu sai không ra lại trong bài; 0% vẫn mở bài sau | 24 | Cho làm lại câu sai ở cuối bài |
| Bắt đăng nhập trước bài đầu | 01 | Học bài đầu không cần tài khoản |
| Lượt miễn phí mất khi thoát, nhãn vẫn ghi còn 1 | mục 6 | Chỉ trừ lượt khi làm xong, số đếm đúng |

**Vì sao tăng nhanh:** khảo sát không trả lời được. Các điểm thuận lợi ở trên (bài miễn phí dài, vào học nhanh) là giả thuyết **[Suy ra]**.

## 9. Chưa xem được

- Bài đầu tiên bị chặn trả phí trong lộ trình HSK 3.0. Đã làm tới Đơn vị 3, bài "Bạn là người nước nào?", đang dở.
- Hệ năng lượng: không thấy hoạt động.
- Nhánh câu hỏi của bảy lý do học khác, và việc chọn HSK 2 ở câu hỏi đầu vào có mở thẳng HSK 2 không.
- Bên trong lộ trình thiết thực và thương mại; bài học Pinyin; "Chữ Hán thú vị"; "Từ vựng HSK"; tab Nghe và Đọc của Nâng cao; bảng xếp hạng XP.
- Podcast và sách nói: chưa thấy lối vào.
- Trò chuyện AI: chỉ xem màn giới thiệu, không bắt đầu.
- Ôn tập theo lịch: chưa có mục đến hạn.
- Gói dùng thử 7 ngày và gói giữ chân: không gặp.

## 10. Sự cố trong lúc khảo sát

- App không văng, máy không mất kết nối. Không mua, không dùng thử gói, không gửi nội dung cho AI.
- Bộ chặn từ chối hai lần: nút "Đăng ký" ở Hồ sơ (đúng, không đi vòng) và ô đáp án số 1 ở báo cáo (`tvAnswerNumber`, không rõ lý do, ô này không phải nút mua; sau đó chạm ô số 3 bằng tọa độ, qua cùng bộ chặn, và được cho phép).
- Đã đổi trên tài khoản: trả lời câu hỏi đầu vào, mở khóa lộ trình thiết thực và thương mại (miễn phí), lưu mục tiêu ôn mặc định, dùng lượt miễn phí của Câu sai, cấp quyền micro. Năm bài HSK 1 và một bài Nhập môn đã xong; đáp án phần lớn do script chọn ô đầu tiên, nên điểm và biểu đồ năng lực không phản ánh người học thật.
- Tên tài khoản hiện ở tab Hồ sơ; không chụp ảnh màn đó. Không ảnh nào đã mở có tên hay email.
