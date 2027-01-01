---
package: com.hellochinese
name: HelloChinese
version: 7.13.5
surveyed_at: 2026-12-30
surveyed_on: máy thật 23021RAAEG, Android 15, 1080x2400, mật độ 440
network: có mạng
status: draft
---

# APP MẪU: HELLOCHINESE

Quy ước: không ghi gì là thấy trên máy, kèm số ảnh trong `captures/com.hellochinese/`; "(cây)" là đọc từ cây giao diện, không chụp; **[APK]** là đọc từ file trong APK, chưa thấy trên máy; **[Suy ra]** là suy luận.

Trước khi khảo sát app chưa đăng nhập (01), nên đã `pm clear` và làm từ lần mở đầu.

## 1. Thông tin

- Lượt cài khoảng 12 triệu, 87 nghìn đánh giá, 4,79 điểm (nguồn: [web-play.md](web-play.md)).
- Không thấy quảng cáo của bên thứ ba trong cả buổi. Có banner nhà cho app YuSpeak ở tab Tôi (cây).
- App cùng nhóm phát triển: YuSpeak, học tiếng Nhật và tiếng Hàn. **[Suy ra]** từ banner và gói `com.yuspeak` trong mã.

## 2. Lần mở đầu

1. Màn đầu có đúng hai nút: Bắt đầu, Đăng nhập (01).
2. Một chạm vào thẳng lộ trình (02). Không hỏi ngôn ngữ, mục tiêu, trình độ, không kiểm tra đầu vào, không xin quyền, không hiện trả phí. Giao diện tự là tiếng Việt.
3. Nút đầu là bài "Giới thiệu", 7 trang (09, 10): chữ Hán, pinyin, thanh điệu, trật tự từ, có cần học chữ Hán không.
4. Quyền micro chỉ xin khi chạm micro ở bài nói đầu tiên, và app bắt đầu thu ngay sau khi cho phép (31).

Đăng nhập: không bị mời khi mở app hay sau bài đầu. Tab Tôi có thẻ "Đăng ký tài khoản để lưu lại ngay tiến trình" (cây).

Trả phí: chỉ hiện khi tự chạm vào phần khóa (06).

Tiếng Việt: tự nhiên, và nội dung được viết riêng cho người Việt:

- "Giống với tiếng Việt, tiếng Trung cũng có thanh điệu", "trật tự từ ... về cơ bản là giống với tiếng Việt" (cây, bài Giới thiệu).
- Tranh Cầu Vàng và cờ Việt Nam cho từ "Việt Nam" (11, 14).
- Bài hội thoại "Tên tiếng Trung" mở đầu: "Tên của người Việt chúng ta nhiều khi được lấy từ những chữ Hán Việt" (cây).
- Lỗi: đề bài "Nghe câu và phần dịch đúng" thiếu chữ "chọn" (37). Nhãn còn lẫn tiếng Anh: "Check-in", "Click", "test".

## 3. Bản đồ màn hình

| Màn hình | Mục đích | Vào từ đâu | Ảnh |
| --- | --- | --- | --- |
| Màn đầu | Bắt đầu, Đăng nhập | Mở app | 01 |
| Học (khóa 2.0) | Lộ trình uốn khúc theo unit | Tab Học | 02, 05, 08 |
| Học (khóa 1.0) | Cây chủ đề | Chọn khóa | 04, 18 |
| Chọn khóa học | Khóa và phần | Biểu tượng sách góc trái | 03 |
| Trả phí | Premium, Premium+ | Phần khóa | 06, 07 |
| Bài học | Làm bài | Nút trên lộ trình | 11 tới 39 |
| Kết quả | KN, thời gian, độ chính xác | Hết bài | 40, 41 |
| Luyện tập | Phát âm, Chữ Hán, Kiến thức khó, Video | Tab | 42 |
| Phát âm, Chữ Hán | Khóa chuyên đề | Luyện tập | 43 tới 46 |
| Những điểm đã học | Từ và ngữ pháp đã học, mức thuộc | Luyện tập | 47, 48 |
| Truyện | Thư viện đọc | Tab | 49, 51, 52 |
| Hội thoại | Bài video theo chủ đề, tuần | Tab | 50 |
| Tôi | Thống kê, cài đặt | Tab | (cây) |

Luồng chính: `Màn đầu > Lộ trình > popup bài > Bài học > Kết quả > Chuỗi ngày > Nhiệm vụ ngày > Lộ trình`.

## 4. Tính năng

### 4.1. Lộ trình

Hai khóa chính song song, đổi qua lại ở "Chọn khóa học" (03):

- **Bản 2.0, theo HSK 3.0:** 276 điểm ngữ pháp, 1484 từ. Bản tiếng Việt có đúng 4 phần:

| Phần | Số unit | Ngữ pháp | Từ | Cấp ghi trong APK |
| --- | --- | --- | --- | --- |
| Sơ cấp 1 | 20 | 42 | 168 | HSK1 - I |
| Sơ cấp 2 | 46 | 93 | 477 | HSK1 - II |
| Trung cấp 1 | 46 | 75 | 421 | HSK2 - I |
| Trung cấp 2 | 46 | 66 | 418 | HSK2 - II |

- **Bản 1.0, theo HSK 2.0:** 236 ngữ pháp, 1018 từ, cây khoảng 70 chủ đề đời sống, có các nút "Mở khóa tắt" (04, cây).

**Nghi vấn từ APK: đúng.** Máy hiện 4 phần. Bản tiếng Anh có thêm hai phần 60 unit, gắn HSK3 **[APK]**. Người Việt học hết khóa 2.0 mới tới HSK 2.

Cấu trúc unit khóa 2.0 **[APK]**: mỗi unit chính có hai cặp học và luyện, một phần tổng hợp, bài giảng nghe (`tt`) và một tình huống kết. Xen giữa là unit phụ: nhập môn chữ Hán, truyện, luyện nói, ôn tập, trò chuyện. Một nửa số unit trong bảng trên là unit phụ, nên Sơ cấp 1 có 10 unit chính.

Trạng thái: nút đang học có khung nháy, nút chưa tới màu xám (02). Unit đầu của phần sau có nhãn "Nhảy tới bài này?" (05). Chạm nhãn đó hay một nút khóa ở Sơ cấp 2 đều mở màn trả phí (06), nên người dùng miễn phí không thi vượt qua phần được. Chưa thử thi vượt trong Sơ cấp 1.

### 4.2. Tính năng khác

- **Từ Hán Việt:** hiện trong khung phản hồi sau mỗi câu về từ, ở khóa 2.0: "(Từ Hán Việt) nhĩ hảo", "(Từ Hán Việt) ngã" (14). Khóa 1.0 không có, cả trong bài lẫn trang chi tiết từ (48). Mã có dùng trường này ở trang chi tiết từ của khóa 2.0 và thẻ ngữ pháp **[APK]**. Chỉ là một dòng chữ xám, không giải thích từng chữ, không có bài luyện.
- **Khóa Phát âm:** Giới thiệu, ba bài âm tiết, Thanh điệu, Thử sức (43). Bài Thanh điệu có một trang cho mỗi thanh, kèm độ cao 55, 35, 214, 51 và thanh nhẹ (44), rồi bài nghe chọn thanh ù/ú/ū/ǔ (45). Không thấy so sánh với thanh tiếng Việt trong bài này.
- **Khóa Chữ Hán:** tab Học và tab Cơ bản; tab Cơ bản có Giới thiệu, Nét chữ, sáu nhóm bộ thủ theo chủ đề (46). Khóa thuộc gói Premium+ (07).
- **Mức thuộc từng từ:** "Những điểm đã học" ghi 5/1018 từ, 2/236 ngữ pháp (cây). Mỗi từ có phần trăm thuộc; lọc Yếu, Trung bình, Mạnh; chọn chủ đề rồi Luyện tập (47, 48). Không ghi khi nào cần ôn lại.
- **Kiến thức khó:** danh sách riêng trong Luyện tập, đang là 0 dù đã sai nhiều câu (42).
- **Truyện:** lọc theo sáu mức từ HSK1 tới HSK3-II và sáu thể loại: đời sống 380, truyện cười 172, văn hóa 106, cổ tích 68, ngôn ngữ 60, truyện nhiều chương 67 bộ gồm 831 mục (51). Có mục truyện miễn phí. Mỗi truyện ghi số chữ và thời lượng (227 chữ, 1:56 phút), có phần đọc và phần làm test (cây).
- **Trình đọc:** gạch chân từng từ theo màu; có mục cài đặt lọc theo cấp HSK 1 tới 7~9 (52, cây). Gạch sóng nhiều khả năng là từ nhiều nghĩa, vì cài đặt có mục "Đánh dấu từ nhiều nghĩa" **[Suy ra]**. Bốn cách hiện chữ: chỉ pinyin, chỉ chữ Hán, cả hai, chữ Hán kèm riêng dấu thanh. Có ba cỡ chữ và màu pinyin.
- **Hội thoại:** bài theo chủ đề và cấp độ, có "Chủ đề tuần này" (50). Một bài gồm Xem video, Từ và ngữ pháp, Học hội thoại, Luyện tập (cây).
- **Cài đặt học:** bật tắt riêng bài chữ Hán, bài nói, bài nghe; tốc độ ghi âm; giản thể hay phồn thể; nhắc học; tiện ích màn hình; chế độ ban đêm (cây).
- **Tải bài khi mất mạng:** không thấy nút tải ở màn chính, danh sách bài, cài đặt. Trang truyện và hội thoại có biểu tượng góc phải không có nhãn, chưa chạm.
- **Trò chơi:** có trong bảng quyền lợi trả phí (07), chưa thấy lối vào.

### 4.3. Động lực học

- Chuỗi ngày có lịch tháng, khiên giữ chuỗi có sẵn 1 trên tối đa 2 (cây).
- Xu: có sẵn 100, lên 102 sau bài đầu. Cửa hàng bán khiên và đồ riêng cho Premium (cây).
- Nhiệm vụ ngày: ngày đầu một nhiệm vụ, hai nhiệm vụ nữa mở vào ngày mai (cây).
- Sau bài: kết quả, chuỗi ngày, nhiệm vụ ngày (40, 41). Trong bài: "Đúng liền 10 câu!" (28), nhãn Combo và thanh tiến độ đổi từ xanh sang vàng rồi cam (32).
- Không thấy bảng xếp hạng, tim hay giới hạn số lần sai.

## 5. Chức năng chính: học một bài

### 5.1. Hai bài đã vào

- **Khóa 2.0, "Xin chào" bài 1/2:** làm được hai câu. Tới câu 3, lớp phủ "Ngữ pháp mới" có hoạt ảnh chạy mãi nên công cụ không chạm được (15). Đã thử lại hai lần rồi dừng.
- **Khóa 1.0, "Xin chào" bài 1:** làm trọn. Kết quả 23 KN, 71%, 11:47 (40). Bảng dưới lấy từ bài này, trừ dòng ghi 2.0.

### 5.2. Bảng dạng bài

| # | Dạng (đề bài trong app) | Thao tác | Âm thanh, gợi ý | SuperChinese có không | Ảnh |
| --- | --- | --- | --- | --- | --- |
| 1 | Đâu là "xin chào"? | Chọn 1 trong 4 từ có pinyin | Nút loa ở phần phản hồi | Gần giống dạng 4 | 19 |
| 2 | Chọn từ bạn nghe được | **Video người thật nói** làm nền; chọn 1 trong 4 (có lúc 2) | Phát chậm, phát lại, thu gọn thẻ để xem video | **Không** (video chỉ ở bài khóa) | 20 |
| 3 | Chọn phiên dịch đúng: Việt sang từ | Chọn 1 trong 4 | Pinyin | Gần giống dạng 4 | cây |
| 4 | Dịch câu: Trung sang Việt | **Xếp mảnh từ tiếng Việt** | Loa; chạm từ để xem nghĩa | **Không** | 21 |
| 5 | Chọn phiên dịch đúng: câu Việt sang câu Trung | Chọn 1 trong 4 | Pinyin | Có (4) | 22 |
| 6 | Thẻ chiết tự rồi viết chữ | Xem tranh và câu nhớ, viết từng nét; Bỏ qua được | Nét mẫu động | Có tập viết, nhưng không phải một bước của bài và không có câu nhớ | 24 tới 27 |
| 7 | Chọn phiên dịch đúng: chữ sang nghĩa | Chọn 1 trong 4 | Pinyin | Có (3) | cây |
| 8 | Như 3, **bỏ pinyin**, chữ lớn | Chọn 1 trong 4 | Không có pinyin | **Không** | 29 |
| 9 | Đọc câu | Ghi âm, chấm điểm; Tạm bỏ qua được | Loa, nghe lại giọng mình | Có (17) | 30 tới 35 |
| 10 | Nhấn vào các cặp tương ứng | Ghép 4 từ với 4 nghĩa | Pinyin | Có (8) | 36 |
| 11 | Nghe câu, chọn phần dịch | Video người thật; chọn 1 trong 4 câu Việt, không hiện chữ Trung | Phát chậm, phát lại | Có dạng nghe (5), **không có video** | 37 |
| 12 | Dịch câu: Việt sang Trung | Xếp mảnh từ, hoặc gõ pinyin hay chữ Hán | Loa; hướng dẫn gõ số thanh (ni3hao3) | Có xếp câu (13); **chấm thanh khi gõ là mới** | 38, 39 |
| 13 | Khóa 2.0: Chọn tranh đúng | Chọn 1 trong 4 tranh có nghĩa Việt | Loa, pinyin, từ mới tô tím | Có (6) | 13, 14 |
| 14 | Khóa 2.0: Hoàn thành câu dịch | **Điền mảnh từ tiếng Việt** vào chỗ trống của câu dịch | Loa, từ mới tô tím | **Không** (SuperChinese điền từ Trung) | 15 |
| 15 | Khóa Phát âm: Chọn câu mà bạn nghe được | Chọn 1 trong 4 thanh của cùng một âm | Loa | Không có trong bảng dạng bài của SuperChinese | 45 |

Cách dạy khác hẳn SuperChinese: không có thẻ từ mới để xem trước. Từ mới xuất hiện ngay trong câu hỏi đầu, gắn nhãn "Từ mới" và tô tím; người học đoán, rồi khung phản hồi dạy từ (13, 14).

### 5.3. Phản hồi

- Trả lời xong bấm Kiểm tra; khung trượt lên từ dưới. Đúng thì có lời khen đổi luân phiên, sai thì nền đỏ và "Đáp án đúng:" (14). Khung có pinyin, chữ, Hán Việt (khóa 2.0), nghĩa, loa hoặc video, và nút cờ (góp ý câu hỏi **[Suy ra]**).
- Không giải thích vì sao sai.
- Câu sai được hỏi lại xen vào các câu sau, đảo thứ tự lựa chọn, tới khi đúng.
- Gõ sai một thanh vẫn tính đúng: "Chú ý thanh điệu.", đáp án chuẩn đặt cạnh đáp án của người học (39).
- Viết sai nét: nét mẫu được diễn lại (26). Viết sai thứ tự thì không nhận. Tốt hơn SuperChinese, app không báo gì khi sai.

### 5.4. Chấm phát âm

Phát giọng máy Mac, ba lần thử; phòng ồn nên không kết luận độ chính xác.

| Thử | Điểm | Hiển thị | Ảnh |
| --- | --- | --- | --- |
| Đọc đúng câu | 4.2 | Khung xanh, mọi chữ xanh | 32 |
| Đọc một câu khác | 0.3 | Khung đỏ, từng từ đỏ; chữ 我 vẫn xanh dù không được đọc | 34 |
| Im lặng | 0.0 | Phải chờ hơn 10 giây | 35 |

- Thang điểm nhiều khả năng là 0 tới 5 **[Suy ra]**. Tự dừng khi nói xong, hoặc chạm để dừng (31).
- Chỉ tô màu theo từ, không nói sai âm đầu, vần hay thanh.
- Điểm 0 vẫn bấm Tiếp tục được.

### 5.5. Thoát giữa chừng

Hộp "Phải đi rồi sao? Đừng mà!", báo sẽ mất tiến độ (16). Vào lại thì làm từ đầu. SuperChinese lưu được câu đang dở, nên hơn ở điểm này.

## 6. Kiếm tiền

Không có quảng cáo của bên thứ ba.

| Gói | 1 tháng | Kỳ giữa | 1 năm | Ảnh |
| --- | --- | --- | --- | --- |
| Premium | 159.000 đ | 3 tháng 349.000 đ | 899.000 đ (giá gạch 1.908.000 đ) | 06 |
| Premium+ | 349.000 đ **[Suy ra]** | 6 tháng 1.399.000 đ | 1.999.000 đ (giá gạch 4.188.000 đ) | 07 |

Giá tháng của Premium+ suy ra từ giá gạch chia 12; chưa đọc trực tiếp. Không thấy dòng nào nói về dùng thử.

Quyền lợi (07): Premium mở khóa học chính, "Mở khóa tiếng Trung", video bản địa, bài luyện nói, trò chơi. Premium+ thêm truyện, bài hội thoại, khóa chữ Hán, hỗ trợ đặc biệt.

Chỗ đầu tiên đòi trả phí: chỉ khi tự chạm phần khóa. Theo lộ trình khóa 2.0, unit 1, 2 và hai unit phụ của chúng miễn phí, từ unit 3 trở đi trả phí **[APK]**; chưa đi tới unit 3 trên máy.

## 7. Giao diện

Nền sáng, bo tròn, nhân vật ông đồ mặc áo xanh. Mã màu lấy mẫu từ ảnh:

| Vai trò | Mã | Ảnh |
| --- | --- | --- |
| Nút chính, đúng | `#00d592` | 40 |
| Tiêu đề kết quả | `#00af78` | 40 |
| Nền khung đọc đúng | `#cdf7ea` | 32 |
| Sai, nút khi sai | `#e24646` | 14 |
| Nền khung sai | `#fbdfdf` | 14 |
| Nền lộ trình unit 1, thẻ tiêu đề | `#fef7fc`, `#fcdef2` | 02 |
| Nút mua, từ trái sang phải | `#7900fe` tới `#f700f3` | 07 |

Số đo từ cây giao diện:

- Lề ngang 20dp. Nút chính 353x54dp, cách đáy màn khoảng 36dp. Nút biểu tượng 44x44dp.
- Thanh tab nổi 372x64dp, năm mục, biểu tượng 32dp.
- Nút trên lộ trình 75x70dp trong vùng chạm 96x90dp, cách nhau 100dp theo chiều dọc.
- Thẻ tranh 169x207dp, hai cột, khe 15dp. Nút loa 50x50dp. Ô viết khoảng 353x353dp.
- Chữ Hán trong đề và khung phản hồi cao 35dp mỗi dòng, pinyin 19 tới 21dp. **[Ước lượng]** chữ Hán khoảng 24sp, pinyin khoảng 16sp. Tiêu đề câu hỏi cao 30dp, khoảng 22sp.
- Pinyin nằm trên từng từ, không phải trên từng chữ.

## 8. Điểm mạnh, điểm yếu

Mạnh, so với SuperChinese:

- Vào học sau một chạm, không khảo sát, không trả phí chen ngang.
- Từ Hán Việt ngay trong phản hồi; nội dung viết riêng cho người Việt.
- Câu nhớ chữ: "Có vợ (女) có con (子) đời ắt sẽ tốt (好)!" kèm tranh (24).
- Video nhiều người bản địa ngay trong câu hỏi nghe.
- Dịch hai chiều; gỡ dần pinyin về cuối bài; chấm riêng lỗi thanh khi gõ.
- Mức thuộc theo phần trăm cho từng từ.
- Thư viện truyện lớn, trình đọc đánh dấu cấp từ và bốn cách hiện chữ.
- Khóa mới theo HSK 3.0.

Yếu, có thể vượt:

- Bản tiếng Việt của khóa HSK 3.0 dừng ở HSK 2, thiếu hai phần so với bản tiếng Anh.
- Không có kiểm tra đầu vào; nhảy phần thì phải trả phí. Người đã biết một ít phải học từ đầu.
- Hai khóa chính song song, chỉ khác nhãn "Bản 2.0" và "Bản 1.0"; Hán Việt chỉ có ở một khóa.
- Hán Việt chỉ là một dòng chữ: chưa nối với nghĩa từng chữ, chưa cảnh báo từ Hán Việt khác nghĩa, chưa có bài luyện.
- Chấm phát âm chỉ tới mức từ, không nói lỗi thanh; điểm 0 vẫn qua.
- Bài thanh điệu không so với thanh tiếng Việt.
- Không giải thích vì sao sai.
- Thoát giữa bài là mất hết.
- Danh sách "Kiến thức khó" trống dù đã sai nhiều câu; không ghi lịch ôn.
- Hai gói trả phí; truyện, hội thoại và chữ Hán nằm ở gói đắt hơn.
- Khóa 1.0 dùng cấp "HSK-1" của HSK 2.0 (48), còn truyện dùng HSK1 tới HSK3-II, dễ lẫn.

## 9. Chưa xem được

- Phần sau câu 3 của bài khóa 2.0, thẻ ngữ pháp mới và dạng bài riêng của khóa này. Người chạm một lần vào thẻ "Ngữ pháp mới" trên máy là agent đi tiếp được.
- Bài giảng nghe, luyện nói, trò chuyện AI, ôn tập của khóa 2.0; thi vượt trong Sơ cấp 1; unit 3.
- Trò chơi, video người bản địa, đóng vai hội thoại, bài test của truyện.
- Tra từ trong trình đọc: chạm một lần chưa thấy khung nghĩa trong cây.
- Nút tải khi mất mạng; trang chi tiết từ của khóa 2.0.
- Đồng bộ và những gì cần tài khoản.

## 10. Sự cố trong lúc khảo sát

- Lớp phủ hướng dẫn, câu ghép cặp khi combo cao và màn nhiệm vụ ngày có hoạt ảnh chạy mãi, công cụ không lấy được cây (11, 15, 23, 36, 41). Đã `back` theo quy tắc, không vượt bộ chặn. Để hoàn thành câu ghép cặp, đã làm lại bài với vài câu sai để thanh tiến độ không có tia lửa.
- Bài khóa 1.0 được làm bằng một vòng lặp nhỏ đọc lại cây ở từng câu và chạm qua `ax.sh`. Vì có câu cố ý sai, 71% không phản ánh độ khó.
- Một lần `back` thoát ra màn hình chính của máy; ảnh chụp nhầm đã xóa. Đã xóa thêm hai ảnh trùng (12, 17).
- Công cụ từ chối một lần kéo quá sát mép màn hình. Không có `incidents.log`.
- App còn quyền micro và tiến độ khách (chuỗi 1 ngày). Không mua, không dùng thử, không đăng nhập.
- Không thấy tên hay mã người dùng khác trong ảnh. Tab Tôi không chụp.
- `ax.sh newfiles`: không có file mới trên máy. Đã `ax.sh stop`.
- Hai file giọng máy `nihao.aiff`, `zaijian.aiff` nằm trong `captures/com.hellochinese/`.
