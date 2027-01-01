---
package: com.chineseskill
name: ChineseSkill
version: 6.6.88
surveyed_at: 2026-12-31, 2027-01-01
surveyed_on: máy thật 23021RAAEG, Android 15, 1080x2400, mật độ 440
network: có mạng
status: draft
---

# APP MẪU: CHINESESKILL

Ảnh nằm ở `captures/com.chineseskill/`. "Suy ra" là điều không thấy trực tiếp.

## 1. Thông tin

Chung mã với họ LingoDeer (`apk-analysis.md`). Số liệu Play: xem `web-play.md`.

## 2. Lần mở đầu

App ở trạng thái chưa đăng nhập, chưa có tiến độ, nên không cần `pm clear`.

1. Màn chào: "BẮT ĐẦU" và "TÔI CÓ TÀI KHOẢN" (01).
2. Chọn khóa "dành cho người nói tiếng Việt": Quan thoại đại lục, Quan thoại Đài Loan, Quảng Đông (02). Thẻ đầu ghi "Lộ trình học chuẩn HSK 4 - chữ giản thể".
3. Hệ thống xin quyền thông báo, đã từ chối (03).
4. Vào thẳng cây bài học (04).

Hai chạm trong app cộng một hộp thoại quyền là tới màn chính. Không thấy kiểm tra đầu vào, mời đăng nhập, màn trả phí hay quảng cáo trong các bước này.

## 3. Bản đồ màn hình

| Màn hình | Mục đích | Vào từ đâu | Ảnh |
| --- | --- | --- | --- |
| Chào | Bắt đầu hay đăng nhập | Mở app | 01 |
| Chọn khóa | Ba khóa | Bắt đầu | 02 |
| Học | Cây bài học | Tab HỌC | 04 |
| Pinyin | 7 bài và bảng pinyin | Nút Pinyin ở tab HỌC | chỉ có cây giao diện |
| Luyện tập HSK | Đọc, hội thoại, từ, chữ, nói với AI, trò chơi | Tab LUYỆN TẬP | 05, 06 |
| Luyện Thanh điệu | 5 phần và kiểm tra | Nút Tone ở tab HỌC | 07 |

## 4. Tính năng

- Lộ trình: một đường dài 75 chủ điểm, đếm qua cây giao diện, mỗi chủ điểm 2 đến 4 bài, từ "Xin chào" tới "Kinh doanh" (04, 91). Không có nhãn cấp HSK trên đường này. Thẻ khóa ghi "chuẩn HSK 4" (97); màn trả phí ghi "HSK 3.0, Levels 1-4" (87-tra-phi-02).
- Chủ điểm về sau màu xám, chạm không mở gì (93).
- VƯỢT CẤP: 11 điểm trên đường học. Điểm đầu ở sau "Tuổi & Số đếm" (92). Bài kiểm tra cho dưới 4 lỗi, hiện bằng 4 đầu gấu trúc; mở được khi chưa trả phí (94, 95). Chưa làm hết bài nào. Không thấy kiểm tra đầu vào chung.
- Ba khóa cho người Việt: Đại lục, Đài Loan, Quảng Đông (97). Màn trả phí còn kể khóa Mân Nam nhưng danh sách này không có.
- Tab LUYỆN TẬP ghi "HSK 3.0 · Cấp độ 1-9": bài đọc theo cấp độ, hội thoại theo tình huống, kho từ vựng HSK, kho chữ Hán HSK, luyện nói với AI, trò chơi, sổ tay du lịch (05, 06).

## 5. Chức năng chính: luyện thanh điệu

Màn chính có Thanh điệu Căn bản, Luyện tập Một âm tiết, Luyện tập Hai âm tiết, Biến điệu, Thanh nhẹ, KIỂM TRA (07).

Phần Căn bản: trang giới thiệu 4 thanh và thanh nhẹ (08), rồi trang thanh 1 có hình đường ngang, lời tả cách phát âm và 6 nguyên âm nghe được (09), rồi luyện tập.

Dạng bài đã gặp ở thanh 1:

| Dạng | Người học làm gì | Ảnh |
| --- | --- | --- |
| Nghe, chọn pinyin | Hai lựa chọn khác thanh (bǎ, bā) | 10, 11 |
| Nhìn pinyin, chọn âm thanh | Hai ô âm thanh, chữ chỉ hiện sau khi kiểm tra | 14 |
| Đây có phải là thanh 1 không | Đúng hay sai; đáp án nói âm vừa nghe là thanh mấy | 15 |
| Từ nào có thanh không giống | Bốn ô âm thanh, chọn một | 16 |
| Nối âm thanh với pinyin | 4 cặp | 17, 18 |
| Đọc thành tiếng | Ghi âm và chấm | 19, 20, 21 |
| Nối âm thanh với âm thanh | 3 cặp, không có chữ | 22, 23 |
| Sửa lỗi sai | Làm lại câu đã sai | chỉ có cây giao diện |

Các phần còn lại (xem vài câu mỗi phần, mọi phần mở được khi chưa trả phí):

| Phần | Nội dung | Ảnh |
| --- | --- | --- |
| Biến điệu | Ba nhóm: thanh 3, 不, 一; mỗi nhóm có Giới thiệu và Bài 1. Giới thiệu nêu quy tắc và ví dụ đổi thanh | 100, 101, 107, 108 |
| Biến điệu, câu hỏi | Nhìn pinyin gốc, chọn giữa bản đọc đã biến điệu và bản "thanh điệu không đổi"; đọc thành tiếng; nối âm với pinyin | 102, 103, 105, 106 |
| Hai âm tiết | Bốn bài theo thanh đầu: thanh 1 tới 4 ghép thanh sau | 109 |
| Hai âm tiết, câu hỏi | Chọn 1 trong 4 âm khác cả hai thanh; "Đây có phải là thanh 1 + 2 không?"; tìm từ khác thanh | 110 tới 116 |
| KIỂM TRA | Vào thẳng câu hỏi trộn một và hai âm tiết, vẫn báo đúng sai và có "TẠI SAO?" từng câu. Đã làm 5 câu, chưa xem màn kết quả | 117 tới 120 |

Đáp án câu hai âm tiết nói rõ cặp thanh vừa nghe, ví dụ "Đây là thanh 2 + 3: xín wěn" (114).

Giải thích lỗi: câu chọn sai có nút "TẠI SAO?" (11). Bảng giải thích nêu câu trả lời của mình, đáp án đúng, "Nhầm lẫn thanh 1 và thanh 3", mẹo, nghĩa hai từ và ví dụ, bằng tiếng Việt, ghi "TẠO BỞI AI" (12). Sau 5 giây vẫn còn "Đang tải...".

Chấm giọng: sau khi ghi, app hiện điểm riêng cho thanh, âm đầu và vần (20). Không thấy đường cao độ của người học và không thấy lời nói đã đọc thành thanh nào. Có nghe mẫu, nghe chậm và nút hình người, có vẻ để nghe lại giọng mình (suy ra, chưa bấm).

Hai lần thử: thanh 30, b 1, a 0; rồi thanh 31, b 23, a 3. Lần hai có phát âm "八" từ máy Mac. Không kết luận được độ chính xác.

"Không thể nói bây giờ" mở lời hỏi "Bỏ qua bài tập nói trong 15 phút?".

## 5b. Bài học chính: "Xin chào", Bài 1

Mỗi bài trong cây là một chủ điểm gồm Bài 1 tới 3, Mẹo (ngữ pháp, mở tự do), rồi Luyện tập Đối thoại, Nói, Từ ngữ mở rộng (28, 29, 30). Phần khóa mở dần theo thứ tự: xong Bài 1 thì Bài 2 mở (89), Bài 2 vào được mà không trả phí (90).

| Dạng | Người học làm gì | Ảnh |
| --- | --- | --- |
| Chọn hình | Đọc nghĩa Việt, chọn 1 trong 4 hình có pinyin và chữ | 31, 39, 41, 53 |
| Mẫu câu mới | Xem, nghe (có bản chậm), có thể ghi âm nghe lại; không chấm | 34, 43, 51, 54 |
| Nghe, chọn từ | 4 ô chữ, mỗi ô nghe được | 42 |
| Điền chỗ trống | 2 hoặc 3 lựa chọn; có câu hai chỗ trống | 44, 48, 52, 55 |
| Bỏ từ thừa | Gạch từ không thuộc về câu, theo câu dịch | 49, 50 |
| Xếp câu | Xếp mảnh, có mảnh nhiễu | 56, 57 |
| Viết chữ 中 | 4 mức gợi ý: mũi tên và chữ mờ, chỉ mũi tên, chỉ chữ mờ, không gợi ý; có nút bỏ qua | 59 tới 65 |
| Đọc thành tiếng | Ghi âm, nền là video người bản ngữ | 66, 67 |
| Nối cặp | 4 cặp chữ và nghĩa; cặp đúng nhảy lên đầu | 70, 71, 72 |
| Câu khó | Ghép từng chữ, hoặc tự gõ bằng bàn phím máy; có nút bỏ qua | 74, 75 |
| Sửa lỗi sai | Cuối bài làm lại các câu sai | 78, 79, 80 |

Phản hồi: bảng xanh hoặc đỏ kèm đáp án, nghĩa, lưu, báo lỗi (32, 40). Xếp câu sai thì chỉ mảnh sai tô đỏ (57). Câu sai có "TẠI SAO?", giải thích tiếng Việt theo đúng câu trả lời (33, 58). "Xem bản dịch nguyên văn" dịch từng từ (50). Không thấy tim hay lượt: sai vẫn học tiếp.

Nút góc phải đổi cách hiện: đủ pinyin, chỉ dấu thanh trên chữ, chỉ chữ Hán (34, 36; kiểu thứ ba chỉ có cây giao diện). Chạm từ mở thẻ từ (35). Chi tiết chữ Hán ghi số nét, HSK, nghĩa có âm Hán Việt "trung", ví dụ (64).

Thoát giữa bài: có hỏi lại và báo "Chỉ còn 2 phút" (45). Vào lại được chọn BẮT ĐẦU LẠI hoặc TIẾP TỤC; TIẾP TỤC về đúng câu đang dở (47).

Kết quả: XP, phần trăm chính xác, thời gian, danh sách chữ, từ, câu tô xanh hay đỏ (82, 83), chuỗi ngày (84), mời đăng nhập nhận 10 đá quý (85), rồi màn trả phí (86). Lần thử: 19 XP, 71%, 11:10.

Bỏ qua câu nói: "Không thể nói bây giờ" tắt bài nói 15 phút (68). Chữ 中 đã bỏ qua hiện màu xám ở kết quả (82). Chưa tách được câu bỏ qua có tính vào 71% hay không.

Gõ pinyin ở câu khó: "zaijian" bị bàn phím tiếng Việt (Telex) đổi thành "zạiian" và bị chấm sai (77). App nhận pinyin không dấu thanh: gõ "ba" cho 八 được chấm đúng (137), nên "zaijian" nhiều khả năng cũng đúng nếu không bị Telex đổi (suy ra).

## 5c. Ôn tập và kho từ

Tab ÔN TẬP (121): thẻ lặp lại ngắt quãng, luyện riêng chữ, từ, từ mở rộng, cách diễn đạt, thẻ kiến thức, và kiểm tra nhanh. Sau Bài 1 có 10 thẻ mới. Chữ 中 đã bỏ qua không vào mục Chữ cái (đang ghi 0).

- Cách ôn SRS: thẻ ghi nhớ miễn phí; tổng hợp, nghe, nói, chính tả có biểu tượng vương miện (124). Chọn 5 tới 100 thẻ mỗi phần (123); có lịch và nhắc.
- Thẻ câu: mặt trước chỉ có video người bản ngữ, tự nhớ rồi bấm hiện đáp án (125, 126). Bốn mức bằng mặt gấu: 1 phút, 10 phút, 2 ngày, 5 ngày. Chữ bị lặp đơn vị: "1min phút", "2d ngày".
- Kiểm tra nhanh: bản âm thanh và bản video (128); đếm ngược khoảng 3 phút, tính XP (129).
- Kho từ HSK: theo chủ đề (130) hoặc cấp HSK 1 tới 6 với 112, 121, 274, 551, 1.230, 2.395 từ (131, 132). Cỡ này gần HSK 2.0 và chỉ có 6 cấp, khác câu "HSK 3.0, Cấp độ 1-9" ở tab LUYỆN TẬP (suy ra). Nhóm 10 từ xếp theo vần ABC, không theo nghĩa.
- HSK 1 Nhóm 1 mở miễn phí (134); các nhóm HSK 3 và nhóm chủ đề đã thấy đều có vương miện. Bốn cách luyện: tổng hợp, nghe, ghép từ, chính tả (135). Chính tả: nghe và đọc nghĩa rồi gõ (136, 137). Từ loại để tiếng Anh ("verb", "noun").

- Kho chữ HSK: xem theo bộ thủ (138), chủ đề, cấp HSK 1 tới 6 và 7-9 với 246, 125, 284, 441, 431, 413, 1.148 chữ (140, phần sau chỉ có cây giao diện). Bộ "一" (17 chữ) mở miễn phí, các bộ khác thấy trên màn có vương miện (138, 139).

## 5d. Màn khác, chỉ xem màn đầu

- Luyện nói với AI: danh sách tình huống theo chủ đề (142); mỗi tình huống có bối cảnh và câu mẫu, nút bắt đầu là "ĐĂNG KÝ / ĐĂNG NHẬP" (143).
- Trò chơi: Nghĩa của từ, Nghe và Ghép từ, Cuộc thi đánh vần, Giai điệu ngữ pháp, Không gian của lượng từ, và nhóm Cụm từ (145).
- Tab TÔI: thành tựu, kết quả học, xếp hạng, XP, chuỗi ngày, đá quý, lịch (146).

## 6. Kiếm tiền

Chưa gặp quảng cáo. Màn trả phí đầu tiên tự hiện sau Bài 1, đóng được và học tiếp được (86, 89, 90).

Giá gói Premium (86): 1 năm 789.000đ (gạch giá 1.972.501đ, thử 7 ngày), 3 tháng 342.000đ (thử 7 ngày), 1 tháng 158.000đ (không ghi thử). Giá Premium+ chưa xem được, xem mục 10.

| Quyền lợi (87-tra-phi-01 tới 03) | Premium | Premium+ |
| --- | --- | --- |
| 4 khóa: Đại lục (HSK 3.0, cấp 1-4), Đài Loan, Quảng Đông, Mân Nam | Có | Có |
| Ôn tập SRS, video bản ngữ, pinyin, thanh điệu | Có | Có |
| Luyện tập HSK 3.0 cấp 1-9: bài đọc, hội thoại, kho từ, kho chữ, hướng dẫn AI | Không | Có |
| Trò chơi, sổ tay du lịch | Không | Có |

## 7. Giao diện

Nền `#F4F5F9`, nút chính `#39C488` (01). Trả lời sai: nút `#FF4D4D`, nền bảng `#FFE3E3` (11).

- Nút chính 361x48dp, lề ngang 16dp.
- Ô chọn hai cột 172x172dp; ô nối 169x82dp.
- Thanh đáy 4 tab, mỗi tab 92x68dp.

## 8. Điểm mạnh, điểm yếu

Mạnh:

- Vào học nhanh, Bài 1 trộn nghe, chọn, điền, xếp câu, viết, nói trong khoảng 19 câu, cộng phần sửa lỗi.
- Giải thích lỗi bằng tiếng Việt theo đúng câu trả lời, kể cả lỗi trật tự từ và lỗi thanh (12, 33, 58).
- Xếp câu chỉ tô đỏ mảnh sai; có bản dịch từng từ (50, 57).
- Tập viết bốn mức gợi ý ngay trong bài (59 tới 63).
- Nút đổi pinyin có mức giữa: chỉ dấu thanh trên chữ (36).
- Khu thanh điệu đi từ một âm, cặp thanh tới biến điệu, có cặp đối chiếu "đã biến điệu" và "không đổi" (103, 114).
- Thẻ ôn bằng video người bản ngữ (125). Giữ tiến độ khi thoát giữa bài (47).
- Tên riêng dịch theo âm Hán Việt: 林红 là Lâm Hồng, 李洋 là Lý Dương (51, 143).

Yếu:

- Không vẽ đường cao độ của người học; điểm thanh không kèm cách sửa. Giải thích lỗi phải chờ tải.
- Gõ pinyin dễ hỏng vì bàn phím Telex, app không cảnh báo (77).
- Lời giữ chân "Chỉ còn 2 phút thôi!" hiện giống nhau ở mọi bài đã thử thoát, kể cả ở câu đầu bài vượt cấp (45, 96): có vẻ là chữ cố định (suy ra).
- Câu sửa lỗi làm sai lần nữa thì không được làm lại, bài kết thúc luôn (81, 82).
- Chữ dịch lỗi: "1min phút", "Đầu đề", "Nhấp vào cụm từ không thuộc về"; từ loại để tiếng Anh (49, 126, 130, 134).
- Nhãn HSK không thống nhất: đường học ghi HSK 4, màn trả phí ghi HSK 3.0 cấp 1-4, kho từ có 6 cấp, kho chữ có cấp 7-9.
- Lộ trình không cho thấy đang ở cấp HSK nào; không thấy kiểm tra đầu vào chung.
- Màn trả phí hiện ngay sau bài đầu (86).

## 9. Chưa xem được

- Bài học chính đầu tiên bị chặn vì trả phí: mới biết Bài 1 và Bài 2 của chủ điểm đầu mở được; các chủ điểm sau khóa theo tiến độ nên chưa phân biệt được khóa trả phí.
- Giá Premium+.
- Bài 2, 3, Luyện tập Đối thoại, Nói, Từ ngữ mở rộng của "Xin chào".
- Kết quả bài VƯỢT CẤP, kết quả KIỂM TRA thanh điệu, phần Một âm tiết và Thanh nhẹ.
- Câu bỏ qua có tính vào phần trăm chính xác hay không.
- Bên trong từng trò chơi, bài đọc, hội thoại tình huống, sổ tay du lịch; cuộc nói chuyện với AI (cần đăng nhập).

## 10. Sự cố trong lúc khảo sát

- Hai lần gửi hai loạt lệnh cùng lúc xuống máy, loạt sau không đọc được cây giao diện. Không thấy chạm nhầm ra ngoài app.
- Máy mất kết nối adb giữa bài thanh 1, chờ hơn 12 phút không nối lại (`adb devices` trống). Khảo sát dừng ở đây.
- Quyền micro của app đang ở mức "Trong khi dùng ứng dụng"; quyền thông báo đã từ chối.
- Không thấy ảnh nào có tên hay mã người dùng khác trong các ảnh đã mở.
- Phiên 2027-01-01: mở lại app thì màn thanh điệu trắng, nút back không thoát được; phải dừng app rồi mở lại (24, 25).
- App xin lại quyền thông báo, đã từ chối lần nữa (26).
- Bộ chặn từ chối chạm tab Premium+ trên màn trả phí, không thử lại; vì vậy thiếu giá gói này.
- `seq` chỉ gửi "zai" khi gõ "zai jian" (81), nên câu đó không dùng để kết luận về app.
- Đã chạy `ax.sh newfiles` và `ax.sh stop com.chineseskill`.
