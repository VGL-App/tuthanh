---
package: org.sinamon.duchinese
name: "Du Chinese"
version: 3.7.3
surveyed_at: 2027-01-01
surveyed_on: máy thật, 1080x2400, mật độ 440; thêm chuỗi chữ trong APK
network: có mạng
status: draft
---

# APP MẪU: DU CHINESE (chỉ đọc bài phân cấp và chạm tra từ)

Nguồn của mỗi ý:

- **[MÁY]** thấy trên máy, kèm số ảnh trong `captures/org.sinamon.duchinese/`.
- **[APK]** chuỗi chữ trong `base.apk`, chưa thấy chạy.

## 1. Danh sách bài

[MÁY] Tab Read có ô tìm, ba loại Stories, Articles, Courses, rồi các hàng cuộn ngang: Top Picks for You, Currently Free, Popular (06).

- **Cấp:** sáu cấp riêng của app, mỗi cấp một màu: Newbie, Elementary, Intermediate, Upper Intermediate, Advanced, Master. Không thấy chỗ nào ghi cấp bài ứng với HSK mấy.
- **HSK:** gắn ở từng từ, ghi rõ "HSK 1, 3.0" (20). [APK] App vừa chuyển từ HSK 2.0 sang 3.0; từ lưu trước đó mất nhãn HSK.
- **Thẻ bài:** ảnh, chấm màu và tên cấp, tên bộ, tên bài, dấu hiệu truyện nhiều chương, hạn miễn phí nếu có (06, 07). Không có số từ, số từ mới hay độ dài.
- **Lọc:** chip cấp và công tắc "Hide marked as read" (07, 08). Không thấy lọc theo chủ đề hay HSK ở màn này.
- **Trang truyện:** ảnh, cấp, "0/12 chapters read", tóm tắt, Bookmark, Download (trả phí), Audiobook, danh sách chương (09).

## 2. Màn đọc

[MÁY]

- **Bố trí:** khung trên cố định hiện bản dịch tiếng Anh của câu đang chọn; giữa là bài chữ Hán với pinyin trên từng chữ; dưới là thanh điều khiển: lật trang, tốc độ, phát, nút 拼, menu (10).
- **Chạm một câu:** câu có nền xám, khung trên đổi sang bản dịch câu đó; không tự phát tiếng (11).
- **Pinyin:** bật tắt bằng một chạm ở nút 拼, dòng chữ không nhảy chỗ (23).
- **Tiếng:** phát từ câu đang chọn; nền xám theo câu, từ đang đọc đổi sang màu xanh (22, 24). Tám tốc độ từ 0,5 đến 2,2 và ô "Remember my choice" (18).
- **Lặp:** không thấy nút lặp câu ở màn đọc. [APK] Lặp và nghe nền thuộc gói trả phí.
- **Tô ngữ pháp:** điểm ngữ pháp bằng hoặc trên cấp của bài có nền xanh lá, bật sẵn (10, 19).
- **Cuối bài:** hai nút Read again và Mark Read (25).

Preferences (19): sáng/tối, cỡ chữ Hán và cỡ pinyin chỉnh riêng bằng hai thanh trượt, phông, hiện bản dịch, gạch chân từ HSK (tắt sẵn), giữ sáng màn, giản thể/phồn thể, "Difficult characters only" (chỉ hiện pinyin ở chữ khó; không áp cho cấp Newbie), kiểu phiên âm. [APK] Kiểu phiên âm: Pinyin, Bopomofo, chỉ dấu thanh.

## 3. Tra từ, lưu, ôn tập

**Tra từ** [MÁY]: chạm một cái chỉ chọn câu, không tra từ. Phải giữ tay trên từ; menu có Dictionary và Save nằm ngay trên từ. Muốn lưu thì vẫn giữ tay, kéo lên Save rồi thả. App dạy cử chỉ này ở tab Flashcards khi chưa có từ nào (26, 27). Đã lưu thử một từ, hiện thông báo "Saved" (28).

Chưa chụp được menu lúc đang giữ tay: nó biến mất khi thả, mà công cụ chỉ chụp sau khi thả (13, 14, 16). Hình dạng menu lấy từ hình hướng dẫn của app.

**Mục từ điển đầy đủ** [MÁY]: giản thể, phồn thể, nút chép, pinyin có loa, nghĩa tiếng Anh, nhãn HSK 3.0, tab Stroke Order (21). Mở từ menu > Keywords > từ. Không thấy nút lưu ở màn này.

**Keywords của chương** [MÁY]: danh sách từ chính với pinyin, nghĩa ngắn, nhãn HSK; có tab Grammar bên cạnh (20).

**Ôn tập** [MÁY]:

- Từ vừa lưu vào ngay My Words, nhóm Not studied; có Strong, Weak và mục tiêu ngày (29).
- Thẻ học lần đầu: chữ, pinyin, nghĩa, loa, cả câu gốc trong truyện với từ in đậm và bản dịch câu (30).
- Ngay sau đó thẻ hỏi lại, che đáp án: Reveal, Pinyin, Undo, ba mức Forgot, Almost, Got it (chỉ đọc cây giao diện, không có ảnh).
- [APK] Gợi ý khoảng 20 từ mỗi ngày; xuất Anki, Pleco, CSV cần đăng nhập; mở lại bài từ thẻ cần trả phí.

**Từ đã biết:** không thấy cách đánh dấu từ đã biết, cũng không thấy từ đã lưu được tô trong bài (28).

## 4. Ngôn ngữ

- [MÁY] Giao diện, nghĩa từ, bản dịch đều tiếng Anh. Máy đang đặt tiếng Trung, chưa thử máy đặt tiếng Việt.
- [APK] `split_config.vi.apk` không có chuỗi nào trong các nhóm chữ của app đã kiểm (từ vựng, cài đặt, màn đọc, flashcard, cấp); phần xem được là chữ của thư viện.
- Khớp với đánh giá Play đã ghi ở `web-play.md` ("toàn tiếng anh").

## 5. Từ mở app tới bài đầu tiên

[MÁY] 10 chạm: Get started, cấp, Next, bộ chữ, Next, Skip thông báo, Read, Stories, truyện, chương 1 (01 đến 10). Đường đã đi, chưa chắc ngắn nhất. Không bắt đăng nhập; đọc, nghe, lưu và ôn từ đều dùng được khi chưa có tài khoản.

- **Miễn phí:** nhóm Free Stories (truyện Newbie đã xem: cả 12 chương không có vương miện); nhóm Currently Free có hạn ngày (06); chương 1 của truyện trả phí đã xem không có vương miện, các chương 2 đến 12 có (32).
- **Khóa:** chạm chương khóa hiện hộp thoại Premium Reading, mời thử 7 ngày, có No thanks (33). Không hiện giá; đã không bấm Learn more.
- Không thấy quảng cáo.

## 6. Nên học, nên tránh (suy ra)

Nên học:

- Khung dịch cố định theo câu đang chọn: có nghĩa mà không che bài.
- Tô từ theo tiếng đọc, phát từ câu đang chọn.
- Nút pinyin một chạm, và chế độ chỉ hiện pinyin ở chữ khó.
- Thẻ ôn giữ nguyên câu gốc trong truyện.
- Từ chính theo chương, kèm nhãn HSK 3.0.
- Cho đọc, lưu và ôn trước khi hỏi tài khoản; chương 1 mở miễn phí.

Nên tránh:

- Giấu tra từ sau cử chỉ giữ và kéo. Nên: chạm từ là ra nghĩa và nút Lưu.
- Cấp riêng không nói tương ứng HSK mấy.
- Thẻ bài thiếu số từ mới và độ dài.
- Sáu chạm giới thiệu rồi vào Home trống, thay vì vào thẳng một truyện đúng cấp.

Khoảng trống cho app Việt: nghĩa và bản dịch tiếng Việt, âm Hán Việt, đánh dấu từ đã biết.

Dùng ý tưởng, không chép bài, bản dịch, tiếng hay hình của Du Chinese.

## 7. Chưa xem và sự cố

- Chưa xem: menu lúc đang giữ tay, trang giá, Articles, Audiobook, tab Grammar, Stroke Order, màn sau Mark Read, gạch chân HSK khi bật, lịch ôn các ngày sau.
- Không lần chạm nào bị chặn, không rời app, không có file mới trên máy. Đã dừng app.
- Màn từ điển một lần xoay ngang rồi tự về dọc; không rõ nguyên nhân.
- 33 ảnh, vượt mức khoảng 25, phần lớn do thử cử chỉ giữ từ.
- Còn lại trong app: một từ đã lưu (睡觉) và lựa chọn Newbie, giản thể.
