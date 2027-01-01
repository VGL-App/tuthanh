---
package: com.eup.heychina
name: HeyChina
version: 3.0.3
surveyed_at: 2026-12-31
surveyed_on: máy thật 23021RAAEG, Android 15, 1080x2400, mật độ 440 (393x873 dp)
network: có mạng
status: draft
---

# APP MẪU: HEYCHINA

Quy ước: số trong ngoặc là ảnh `NN-ten` trong `captures/com.eup.heychina/`. "cây" là đọc từ cây giao diện, không chụp. **[Suy ra]** là chưa thấy trực tiếp. **[APK]** là đọc từ mã đã giải nén, không thấy trên máy.

Khảo sát dừng khi còn dở vì ngữ cảnh của agent tới giới hạn; phần còn lại ở mục 9.

## 1. Thông tin

- Nhà phát triển, lượt cài, điểm: xem `web-play.md`. Cùng nhóm với Hanzii: màn Tra từ có dòng "Tra sâu hơn với Hanzii", nút "Mở Hanzii" (58).
- Compose Multiplatform, 1 activity. Kỹ thuật: xem `apk-analysis.md`.
- Trước khi khảo sát app chưa đăng nhập, nên đã `pm clear`. Toàn bộ phiên dùng tài khoản khách.

## 2. Lần mở đầu

| Bước | Màn | Nội dung | Ảnh |
| --- | --- | --- | --- |
| 1 | Splash | Linh vật Ngao, "Ngao đang chuẩn bị lộ trình…" | 01 |
| 2 | Chào | Câu 大家好，我是小獒 có pinyin; Bắt đầu học, Tôi đã có tài khoản; đổi ngôn ngữ ở góc | 02 |
| 3 | 1/6 Mục tiêu | Du lịch, Công việc, Thi HSK, Du học, Ẩm thực, Sở thích | 03 |
| 4 | 2/6 Mỗi ngày | 5, 10, 15, 20 phút | cây |
| 5 | 3/6 Màn 1/3 | 12 từ HSK 1–2, chạm từ đã biết nghĩa | 04 |
| 6 | 4/6 Màn 2/3 | 12 từ HSK 3, cùng cách làm | cây |
| 7 | 6/6 Kết quả | "Bạn biết khoảng ≈ 100 từ", thanh HSK 1–4, chỗ bắt đầu, mời làm bài kiểm tra 2 phút | 05 |
| 8 | Kiểm tra 2 phút (tùy chọn) | 8 câu, khó dần, có nút "Tôi chưa học cái này" | 06 |
| 9 | Lộ trình | HSK 1 "Bạn ở đây", HSK 2 ~29 tuần, HSK 3 ~33 tuần với 5 phút/ngày, đích HSK 4; nút "Dễ quá, lên cấp" | 07 |
| 10 | Mời tài khoản | Apple, Google, email; "Để sau" ở góc | 08 |
| 11 | Trả phí | Ba gói, nút phụ "Học miễn phí trước" | 09 |
| 12 | Màn chính | | 10 |

- Đầu vào hỏi "biết từ nào" thay vì hỏi "trình độ nào". Chọn 4 từ, bỏ trống màn 2 thì app bỏ qua màn 3.
- Bấm "Tôi chưa học cái này" ở câu 2/8 là bài kiểm tra kết thúc ngay. Bốn đáp án của câu 1 và câu 2 giống hệt nhau.
- Không quảng cáo, không hộp thoại đồng ý quảng cáo, không xin quyền thông báo. Micro chỉ xin khi bấm ghi âm lần đầu.
- Trả phí hiện một lần, trước bài học đầu tiên.

## 3. Bản đồ màn hình

| Màn hình | Mục đích | Vào từ đâu | Ảnh |
| --- | --- | --- | --- |
| Học tập | Đường học của khóa đang chọn, mục tiêu ngày, Ôn tập | Tab 1 | 10, 27, 35 |
| Chọn hành trình | 5 khóa | Nút tên khóa | 28 |
| Bộ thủ | 214 bộ, chữ Hán hôm nay | Tab 2 | 11, 13 |
| Chi tiết chữ | Âm, Hán Việt, nghĩa, ví dụ | Chữ Hán hôm nay | 12 |
| Luyện tập | Mọi công cụ luyện riêng | Tab 3 | 14 |
| Cầu Hán Việt | Theo từ, Theo chữ | Luyện tập | 15, 16, 17 |
| Lý thuyết ngữ pháp | Thẻ theo bài, HSK1–4 | Luyện tập | 18, 19 |
| Thi thử HSK | 200 đề | Luyện tập | cây |
| HeyAI, Hội thoại nhập vai | Tình huống nói với AI | Luyện tập | 53, cây |
| Tra từ | Từ điển có Hán Việt | Luyện tập | 58 |
| Trình chạy bài | Làm bài | Nút trên đường học | 20 tới 47 |
| Lý thuyết của bài | Từ vựng, ngữ pháp, thẻ từ | Nút Lý thuyết | 48, 49 |
| Luyện viết | Viết theo nét | Nút Luyện viết | 50 |
| Ôn tập | Thẻ lật, chấm 3 mức | Màn chính | 51 |
| Vượt cấp | Chọn đích, thi 40 câu | Hộp "Bài này nằm sau…", Luyện tập | 52 |
| Nâng cấp | Premium, Hey AI | Tab 4 | 55, 56 |
| Tài khoản, Cài đặt | Số liệu, hiển thị | Tab 5 | 25, 26 |

Luồng chính: `Học tập > nút phần > trình chạy bài > kết quả > phần tiếp theo`.

## 4. Tính năng

### 4.1. Phần cho người Việt

**Cầu Hán Việt** (15, 16, 17). Vào từ tab Luyện tập, "Nhớ chữ qua âm Việt quen thuộc".

- Theo từ: thẻ "BẠN ĐÃ BIẾT: Học sinh", tách HỌC → 学 (học hành) + SINH → 生 (sinh đẻ), ghép thành 学生 xuéshēng, có loa. Bên dưới là "Cùng gốc 学, học một được ba": 学生, 学习, 学会, 学业.
- Theo chữ: 10 chữ gốc 学 生 国 大 家 文 人 心 电 时. Mở 5 chữ, mỗi chữ có 2 tới 4 từ cùng gốc.
- Nút "Thêm 4 từ vào Ôn tập" chạy thật (màn chính sau đó báo "4 từ cần ôn"), nhưng bấm xong màn hình không báo gì (17).

Độ sâu: chỉ là trang xem.

- **Không có bài luyện nào**, dù mã nguồn gọi nó là "drill". Theo từ chỉ thấy một từ, không thấy nút sang từ khác.
- Từ cùng gốc chỉ có chữ, âm Hán Việt và pinyin, **không có nghĩa**. Chạm dòng từ không mở gì (thử với 文件).
- Âm Hán Việt có vẻ ghép máy từng chữ **[Suy ra]**: 时代 "Thì đại", 时事 "Thì sự", 时世 "Thì thế" (người Việt nói thời đại, thời sự, thời thế); 学会 "Học hội", 学乖 "Học quai".
- Chọn từ chưa hợp người mới: 文丑 "Văn sửu", 人丛 "Nhân tùng", 人丁, 心下. Chữ 心 chỉ có 心中 và 心下.
- Không cảnh báo từ Hán Việt khác nghĩa. Lỗi nặng nhất: 学会 trong thẻ Từ mới và Tra từ ghi nghĩa "hội học thuật" (54, cây), không có nghĩa thường gặp là "học được, biết làm".

**Hán Việt ở chỗ khác:**

| Chỗ | Có Hán Việt không |
| --- | --- |
| Tab Bộ thủ: tên bộ (nhân, khẩu, nữ…), chữ hôm nay 安 = 宀 miên + 女 nữ, "phụ nữ ở dưới mái nhà là yên ổn" (11) | Có, làm tốt |
| Tra từ và chi tiết chữ (58, 12) | Có, ở mọi mục đã xem |
| Phản hồi trong bài, "Từ trong câu", thẻ từ của bài (38, 42, 49) | **Không** |
| Thẻ Ôn tập, kể cả 学生 thêm từ Cầu Hán Việt (cây) | **Không** |

Có chuỗi "Hiện âm Hán Việt" cho phần cài đặt **[APK]**, nhưng không thấy trong Tài khoản hay Cài đặt trên máy.

**So sánh với tiếng Việt:** không thấy trong hai bài đã làm, thẻ ngữ pháp bài 3 (19), bảng pinyin, Thanh điệu AI. Chỉ có trong 625 "Mẹo học": khoảng 15 mẹo nhắc tới tiếng Việt hay Hán Việt **[APK]**, ví dụ họ đứng trước tên, thứ tự ngày tháng năm ngược tiếng Việt, cách nói giảm giá.

**Chất lượng tiếng Việt:** tự nhiên, thân thiện, giọng của linh vật nhất quán ở giao diện. Điểm trừ: xưng "bạn" ở giao diện nhưng "cậu" ở phần Mẹo; pinyin 中国 lúc "Zhōngguó" lúc "ZhōngGuó" (38, 48); nghĩa dài và khác nhau giữa các màn cho cùng một từ 您, 好.

### 4.2. Lộ trình

| Khóa | Số bài | Ghi chú |
| --- | --- | --- |
| Cơ bản (Chính) | 167 | HSK 1–4 |
| Hán tự | 167 | HSK1–4, song song khóa Cơ bản |
| Ẩm thực | 10 | |
| Du lịch | 10 | |
| Từ vựng HSK hệ 3.0 | 78 | Nhãn "Level 1"; chỉ từ vựng, theo chủ đề |

- Khóa chính theo **HSK 2.0**: thang 150, 150, 300, 600 từ mới cho HSK 1 tới 4 (05). HSK 3.0 chỉ là khóa từ vựng riêng. Từ điển lại gắn nhãn "HSK 7-9", tức có dùng thang 3.0 (58).
- Một bài gồm nhiều phần: Bài 1 (pinyin) có 9 phần Luyện tập; Bài 2 có Lý thuyết, Luyện tập, Luyện nói, Luyện viết, Ôn tập.
- **Không khóa cứng theo thứ tự.** Chạm bài phía sau hiện hộp "Bài này nằm sau bài đang học" với ba lựa chọn: Học Bài 1 trước, Học bài này luôn, Vượt cấp bằng bài kiểm tra (36). Hộp này hiện lại mỗi lần.
- Vượt cấp "Nhảy cóc": 40 câu, 3 tim, 16 phút, chọn đích trên bản đồ; hai đích xa hơn ghi "Cần Premium" (52). Chưa làm bài.
- Khóa trả phí: ở HSK 1, từ Bài 4 có nhãn PRO (27). Bảng quyền lợi ghi "3 bài đầu/cấp"; chưa kiểm từng bài ở HSK 2 và 4.

### 4.3. Ôn tập (51)

- Thẻ lật, ba nút ghi rõ khoảng cách: Quên 10 phút, Mang máng 1 ngày, Nhớ rõ 4 ngày.
- Ba ngăn: Đến hạn, Sổ tay, Điểm yếu (từ hay sai, có nhãn). Câu trả lời sai trong bài tự vào đây.
- Khác HelloChinese, danh sách điểm yếu có nội dung ngay sau bài đầu.

### 4.4. Viết chữ (50)

- Dải thứ tự nét ở trên, ô mễ, đếm "Nét 1/7". Sai lần hai thì tô sáng nét và ghi "Gợi ý: viết theo nét đang sáng". Đúng thì sang nét 2/7.
- Có "Bỏ qua, lúc khác viết".

### 4.5. Pinyin và thanh điệu

- Bảng pinyin: chạm để nghe; có 5 thanh. Không thấy hướng dẫn khẩu hình.
- Thanh điệu AI: cặp dễ nhầm 买/卖, 妈/马, 十/是, 你/泥; giọng mẫu và ô ghi âm để xem đường giọng (cây).

### 4.6. Thi thử

200 đề, HSK1 có 100 đề. Đề 1 và Đề 2 của HSK1 ghi "Miễn phí", từ Đề 3 khóa (bảng quyền lợi lại chỉ ghi "Đề 1"). Đề HSK1: 40 câu, 20 nghe, 20 đọc, 35 phút, có đồng hồ và lưới câu. Thoát thì mất bài làm (cây).

### 4.7. HeyAI

Tình huống theo chủ đề Đời sống, Công việc, Thi nói; mỗi chủ đề có dải HSK. Góc phải ghi "Đăng nhập" (53). Hội thoại nhập vai: tình huống đầu miễn phí, năm tình huống sau trên màn cần Premium. Không gửi gì.

### 4.8. Nội dung khác

- Truyện của Ngao: 8 cảnh mỗi tập, mở dần theo bài, "Học câu nào, nói câu đó".
- Đọc hiểu: HSK1 có 7 bài, ghi rõ nên đọc sau bài nào.
- Bài học bộ thủ: theo nhóm nghĩa (tự nhiên, sinh mệnh, cơ thể), 40 tới 65 câu mỗi bài.
- Mẹo học tiếng Trung: 625 mẹo.

### 4.9. Động lực học

Chuỗi ngày, EXP, mục tiêu phút mỗi ngày, tỉ lệ Nói và Viết theo tuần (25). Chuỗi lên 1 dù chưa xong phần nào, trong khi hộp thoát bài ghi "chuỗi hôm nay chưa tính". Giải đấu tuần, bạn bè nằm ở Tài khoản; Danh hiệu và Nuôi Ngao đòi đăng nhập.

## 5. Chức năng chính: học một bài

Làm trọn hai phần: Bài 1 phần 1 (pinyin, 16 câu, thành 21 vì hỏi lại câu sai) và Bài 2 "Luyện tập" (25 câu, thành 32).

### 5.1. Bảng dạng bài

SC là SuperChinese, HC là HelloChinese. "Không" nghĩa là không có trong bảng dạng bài của hai báo cáo kia.

| # | Dạng (đề bài trong app) | Thao tác | SC, HC có không | Ảnh |
| --- | --- | --- | --- | --- |
| 1 | Nghe và ghép âm | Xem p + ai = pai, nghe | **Không** | 20 |
| 2 | Bạn nghe thấy âm nào? | Chọn 1 trong 2 hay 4 âm tiết | Gần giống HC 15 (HC hỏi thanh) | 21 |
| 3 | Nghe rồi chọn âm còn thiếu | Ô ÂM ĐẦU + VẦN, chọn phần thiếu | **Không** | 32 |
| 4 | Nói theo mình nhé! | Ghi âm; có đường thanh điệu mẫu và nghe người học khác | Có nói theo; **đường thanh và giọng người học khác: không** | 22, 39 |
| 5 | Nghe rồi ghép âm đầu với vần | Chạm mảnh n, l, f, a, ai, an | **Không** | 33 |
| 6 | Bạn nghe thấy từ nào? | Chọn 1 trong 4 từ | HC 2 (có video) | 37 |
| 7 | Ghép chữ thành từ đúng nghĩa | Xếp chữ 你 好 | **Không** ở mức chữ | cây |
| 8 | Chọn tranh đúng với nghĩa | Nghĩa Việt, 4 tranh có chữ | Gần giống SC 6 | 41 |
| 9 | Chọn chữ Hán đúng với nghĩa | 1 trong 4 | HC 3 | 42 |
| 10 | Xếp nghĩa theo thứ tự câu | Xếp mảnh tiếng Việt | HC 4 | cây |
| 11 | Chọn câu đúng với nghĩa | 1 trong 4 câu Trung | SC 4, HC 5 | cây |
| 12 | Câu này nghĩa là gì? | 1 trong 4 nghĩa; có câu kèm nút Giải thích | SC 3; **nút Giải thích trước khi trả lời: không** | 45 |
| 13 | Nối từ với nghĩa | 3 hay 4 cặp, đánh số | SC 8, HC 10 | 43 |
| 14 | Chọn tranh đúng với câu vừa nghe | 4 tranh, không chữ | SC 7 | 44 |
| 15 | Từ vừa nghe nghĩa là gì? | 1 trong 4 nghĩa | SC 5 | cây |
| 16 | Nghe rồi xếp từ thành câu | Mảnh từ, có mảnh nhiễu | SC 11, 12 | cây |
| 17 | Chọn từ đúng cho chỗ trống | 1 trong 4 | SC 14 | cây |
| 18 | Đặt từ vào đúng chỗ trống | Chạm chỗ trống | SC 15 | 46 |
| 19 | Khóa HSK 3.0: Xem ảnh và chọn từ, phiên âm, nghĩa | 1 trong 4 | Gần giống SC 6 | 29 |
| 20 | Phần Luyện nói: Nghe rồi nói lại | Không hiện chữ, chỉ nghe | Gần giống SC 19 | cây |
| 21 | Phần Luyện viết | Viết theo nét | HC 6 | 50 |

Thứ tự trong Bài 2: 6, 4, 6, 7, 8, 9, 10, 6, 4, 11, 12, 6, 13, 14, 15, 8, 10, 16, 12, 8, 17, 18, 8, 11, 13, rồi 7 câu sai.

### 5.2. Phản hồi

- Bảng trượt từ dưới. Đúng: "Chính xác!". Sai: "Chưa đúng rồi", ô chọn đỏ, ô đúng xanh, đáp án kèm pinyin, nghĩa, loa, lưu từ, cờ báo lỗi (21, 38). Có câu "Câu này sẽ có trong Ôn tập". Dạng ghép âm ghi "l + ang = lang".
- Không giải thích vì sao sai và không so với đáp án đã chọn, ví dụ 你 với 们.
- Nút "Giải thích" mở thẻ ngữ pháp 们 với 5 ví dụ có loa, ngay trong câu hỏi (45). Không phải câu nào cũng có.
- "Từ trong câu" mở bảng nghĩa của mọi từ trong câu (42). **[APK]** ghi rằng gợi ý không trừ điểm.
- Câu sai được hỏi lại ở cuối, tổng số câu tăng theo.

### 5.3. Kết quả

Điểm, EXP, thời gian, số câu cần sửa, nút Ôn lại và nút phần tiếp theo (34, 47). Đạt 38 điểm vẫn mở phần tiếp theo. Hai lần đạt 38 và 64 điểm. Tên phần quá dài nên bị cắt ba chấm ở cả nhãn lẫn nút (34).

### 5.4. Thoát giữa chừng (24)

"Nghỉ chút nhé? Đã lưu 4/16 câu, học tiếp từ câu 5". Vào lại đúng câu đang dở. Bảng này còn có "Không nghe được lúc này" và "Không nói được lúc này": bỏ loại câu đó trong 15 phút. Hai app kia không ghi nhận điều này.

### 5.5. Chấm phát âm

Đã thấy:

- Trước khi ghi: biểu đồ đường thanh điệu 5 bậc, đường Mẫu và chỗ cho đường Bạn; pinyin dưới biểu đồ đã biến thanh: "Ní hǎo" cho 你好 (22, cây).
- Bấm để ghi, tự dừng, "Đang chấm…".
- Hai lần không có tiếng: thẻ "Cách sửa: Nói to hơn một chút, để micro gần miệng…", không cho điểm bừa, không bật Tiếp tục (31, 40). SuperChinese từng cho 75 điểm khi không phát gì.
- Nút Giọng mẫu, Giọng bạn để nghe so sánh.
- "Bỏ qua câu này, không mất điểm".
- Nghe bản ghi của người học khác, chỉ có ảnh linh vật và cờ, không tên.

**Chưa thấy điểm âm đầu, vần, thanh**: loa máy Mac không phát được nên chưa có lần đọc nào được chấm (mục 10). **[APK]** kết quả có trường cho từng chữ, từng âm tiết và đường cao độ.

Chia sẻ giọng: mặc định tắt; câu đạt từ 85 điểm thì app hỏi trước khi cho người khác nghe **[APK]**. Trong phiên không gặp hộp hỏi này và không bật chia sẻ.

## 6. Kiếm tiền

| Loại quảng cáo | Vị trí | Thời điểm | Tần suất | Thời gian chờ đóng | Ảnh |
| --- | --- | --- | --- | --- | --- |
| Không gặp quảng cáo của bên thứ ba | | Khoảng 100 phút dùng, xong 2 phần học, mở và thoát đề thi | 0 | | |
| Banner tự quảng cáo "Giá siêu hời 50% OFF" | Đầu màn chính | Lúc đầu, về sau không còn | | Không có nút đóng trong cây | 10, 27 |

App có mã quảng cáo (`apk-analysis.md`) và bảng quyền lợi Premium ghi "Không quảng cáo" (57). **[Suy ra]** quảng cáo đang tắt từ xa, hoặc chỉ hiện với người dùng cũ hơn hay theo điều kiện chưa gặp.

**Chỗ đòi trả phí:** màn trả phí trong lần mở đầu (09); sau đó chỉ khi chạm Bài 4 (57), đề thi, đích vượt cấp hay tình huống nhập vai bị khóa. Hai lần xong bài không bị chen màn trả phí.

| Gói | Giá lúc mở đầu (09) | Giá ở tab Nâng cấp (56) | Giá gạch | Nhãn giảm | Giảm thật theo giá gạch |
| --- | --- | --- | --- | --- | --- |
| Premium 6 tháng | 499.000đ | 419.000đ | 499.000đ | −30% | 16% |
| Premium 12 tháng | 599.000đ | 499.000đ | 599.000đ | −30% | 17% |
| Premium trọn đời | 839.000đ | 599.000đ | 839.000đ | −50% | 29% |
| Hey AI 3 tháng | | 499.000đ | | | |
| Hey AI 6 tháng | | 699.000đ | 999.000đ | −30% | 30% |
| Hey AI 12 tháng | | 1.500.000đ | 1.799.000đ | không ghi lại | 17% |

- Hey AI gồm Premium cộng trò chuyện AI không giới hạn. Không thấy gói dùng thử.
- Giá giảm ngay trong phiên đầu, kèm "Ưu đãi bạn mới" đếm ngược 24 giờ (57). Trọn đời chỉ hơn 12 tháng 100.000đ.
- Màn trả phí của Bài 4 có lối ra "Ôn tập miễn phí trong lúc chờ".
- Miễn phí: 3 bài đầu mỗi cấp, đề thi đầu, Cầu Hán Việt, Bộ thủ, Tra từ, bảng pinyin, ngữ pháp (đã mở được, chưa kiểm hết giới hạn).

## 7. Giao diện

- Nền trắng #FFFFFF và xám #F5F5F7. Nút chính chuyển màu #8ECB3C sang #69AC27. Đúng #EFFCE3, sai #FFF1F2, ô đáp án #FCF6E3, thẻ bài #EDF2FB. Điểm nhấn vàng của linh vật. Có chế độ tối.
- Chữ giao diện dạng tròn, giống Nunito **[Suy ra]**. Chữ Hán không chân.
- Cỡ chữ ước theo chiều cao khung trong cây:

| Phần | Khung chữ (dp) |
| --- | --- |
| Chữ Hán ở câu nói 你好 | 81 cao, pinyin 24 |
| Chữ Hán ở lựa chọn | 43 cao, pinyin 23 |
| Chữ Hán ở phản hồi | 29 cao, pinyin 16 |
| Thẻ từ | 93 cao, pinyin 24, nghĩa 30 |
| Đề bài | 24 |

- Số đo: lề ngang 16; nút chính 361x52; ô chọn âm 174x144; ô tranh 174x139; khoảng cách ô 12; nút phần học 68x68; thẻ bài thu gọn 361x62; nút micro 84x82; thanh tab là khối bo tròn, tab đang chọn giãn ra kèm chữ, tab khác 48x48 không chữ; ô viết chữ khoảng 314x314.
- Hiển thị tùy chỉnh trong bài: pinyin, chữ Hán, giản hay phồn thể, cỡ chữ 3 mức, tốc độ (23).
- Linh vật Ngao có mặt ở gần mọi màn và mang câu nhắc theo ngữ cảnh.
- Độ mượt: không thấy giật hay văng. Lấy cây giao diện có lúc rất chậm, một phần do công cụ.

## 8. Điểm mạnh, điểm yếu

Mạnh, so với hai app kia:

- Đầu vào bằng cách chọn từ đã biết, ra ước lượng số từ và chỗ bắt đầu; có kiểm tra 2 phút và nút tự lên cấp.
- Không khóa cứng: "Học bài này luôn" và thi vượt nằm cạnh nhau.
- Dạy pinyin theo âm đầu + vần, có ba dạng bài mà hai app kia không có.
- Đường thanh điệu mẫu có biến thanh; báo "Cách sửa" khi không nghe rõ.
- Nghe giọng người học khác, có hỏi trước khi chia sẻ.
- Thoát giữa bài lưu đúng câu; tắt tạm câu nghe hay câu nói 15 phút.
- Ôn tập ghi rõ khoảng cách và có ngăn Điểm yếu dùng được ngay.
- Giải thích ngữ pháp mở được ngay trong câu hỏi.
- Bộ thủ theo tên Hán Việt, có câu ghép nghĩa.
- Không bị chen quảng cáo hay trả phí khi học trong phiên này.

Yếu, có thể vượt:

- **Cầu Hán Việt chỉ là trang xem**: 10 chữ gốc, không bài luyện, không nghĩa, âm sai với cách nói thật, từ hiếm. Cơ hội: bộ dữ liệu do người soạn, chọn từ theo HSK 3.0, có dạng đoán nghĩa từ âm, nối từ Việt với chữ, và cảnh báo từ khác nghĩa.
- **Hán Việt không vào bài học và Ôn tập**, đúng hai chỗ người học ở lâu nhất.
- Lộ trình chính theo HSK 2.0, dừng ở HSK 4. HSK 3.0 mới có 78 bài từ vựng của Level 1.
- Không so thanh điệu hay âm khó với tiếng Việt, dù app có bài phân biệt b và p.
- Không nói vì sao sai.
- Bài đầu là 9 phần pinyin: phần đầu 16 câu toàn âm tiết rời, chưa có từ hay câu chào nào. Dễ nản **[Suy ra]**.
- 38 điểm vẫn qua, và không nhắc nên làm lại ngoài nút Ôn lại.
- Nghĩa từ có lỗi (学会); pinyin viết hoa không thống nhất.
- Nhãn giảm giá không khớp phép tính, giá đổi ngay trong phiên đầu: dễ mất lòng tin.
- Tab Luyện tập có khoảng 17 mục, nhiều mục gần nhau (Bộ thủ ở hai nơi; HeyAI, Hội thoại nhập vai, Truyện).

## 9. Chưa xem được

- **Điểm phát âm, đường giọng của người học, điểm âm đầu, vần, thanh.** Cần loa máy Mac chạy lại, hoặc người đọc thử.
- Phần 2 tới 9 của Bài 1, gồm phần dạy thanh điệu: chưa rõ có so với thanh tiếng Việt không.
- Khóa Hán tự: chỉ thấy đường học, chưa mở bài nào. Bài học bộ thủ cũng vậy.
- Phần Ngữ pháp trong Lý thuyết của Bài 2, phần Ôn tập của Bài 2.
- Vượt cấp: chưa làm 40 câu. Thi thử: chưa xem phần Đọc và kết quả.
- Số bài của từng cấp; bài nào có nhãn PRO ở HSK 2 và HSK 4 (danh sách gom khi cuộn không đủ rõ).
- HeyAI, Danh hiệu, Nuôi Ngao, Bạn bè: cần tài khoản. Sửa câu với Ngao: chưa mở.
- Quảng cáo: không gặp; cần dùng thêm vài ngày.

## 10. Sự cố trong lúc khảo sát

- Loa máy Mac không phát được: `afplay` báo `AudioQueueStart failed (-66681)`, thử lại bốn lần vẫn lỗi; `say` phát trực tiếp thì treo, đã dừng. Vì vậy cả ba lần ghi âm đều không có giọng đọc: hai lần có kết quả "Cách sửa" (31, 40); lần còn lại (câu "fa" đầu tiên) app đã chấm nhưng kết quả bị lượt ghi sau thay mất.
- Đã cấp quyền micro "Trong khi dùng ứng dụng".
- 58 ảnh, quá trần 50.
- Không mở nhầm quảng cáo, Play hay app khác; không có `incidents.log`. App không văng.
- `newfiles`: không có file mới trên máy. App đã dừng.
- Trên máy còn tiến độ khách của HeyChina: 2 phần đã học, 4 từ thêm vào Ôn tập.
- Ảnh có dữ liệu người dùng khác: 22, 30, 39 có thể hiện hàng "Nghe người khác đọc", chỉ ảnh linh vật và cờ, không tên (22 đã mở xem; 30, 39 chưa mở).
- Một lệnh gõ thừa tạo file rỗng `/private/tmp/x` ngoài thư mục làm việc; đã xóa ngay.
