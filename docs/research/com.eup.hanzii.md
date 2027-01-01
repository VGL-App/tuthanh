---
package: com.eup.hanzii
name: "Hanzii"
version: 6.33.0
surveyed_at: 2027-01-01
surveyed_on: máy thật, 1080x2400, mật độ 440, phiên đầu máy nằm ngang (ảnh 01 đến 27), phiên sau máy đứng dọc (ảnh 29 đến 47); thêm chuỗi chữ trong APK
network: có mạng
status: partial
---

# APP MẪU: HANZII (chỉ tra từ)

**Chưa đủ:** trang 困难, 老师, 你好 và chữ 困 đã cuộn hết. Trang 东西 cách đọc dōngxi còn vài khoảng chưa đọc (mục 8). Chưa mở phần sau khóa trả phí.

Nguồn của mỗi ý:

- **[MÁY]** thấy trên máy, kèm số ảnh trong `captures/com.eup.hanzii/`. "Cây" là chỉ đọc cây giao diện, không có ảnh.
- **[APK]** chuỗi chữ trong `base.apk`, chưa thấy chạy.
- **[SUY RA]** nhận định của người khảo sát.

## 1. Cách nhập

[MÁY] Một ô tìm, kết quả hiện ngay khi gõ, không cần bấm nút tìm. Công tắc cn/vi cạnh ô tìm; mọi lần thử để ở cn mà gõ tiếng Việt vẫn ra kết quả. Dưới ô tìm có năm nút: máy ảnh, giọng nói, viết tay, bộ thủ, dịch màn hình (02).

Máy dùng Gboard, đang gõ kiểu Telex. Kết quả thử:

| Gõ phím | Ô tìm nhận | Kết quả |
| --- | --- | --- |
| zaijian | zạiian (hỏng) | "Có phải bạn muốn tìm?" ra đúng 再见; dưới là "Dịch tự động" của chuỗi hỏng (04) |
| laoshi | láohi (hỏng) | Gợi ý đúng 老师, rồi 老实 (cây) |
| dongxi | dõngi (hỏng) | Gợi ý 懂 trước, 东西 sau (cây) |
| nihao, kunnan | nguyên vẹn | Ra đúng 你好, 困难 (07) |
| lao3shi1, ni3hao3 | nguyên vẹn | Ra đúng trang từ (13, 14) |
| giaos vieen | giáo viên | 老师 đứng đầu (cây) |
| laxo suw | lão sư | Gợi ý đúng 老师 (cây) |
| ddoong taay | đông tây | Mở thẳng trang 东西, tô đỏ âm Hán Việt khớp (12) |
| khoons nan | khốn nan | Gợi ý đúng 困难 (20) |
| khoons nanj | khốn nạn | 混蛋, 混账, 无赖; không thấy 困难 trong phần nhìn được (cây) |

- Telex làm hỏng ba trên năm pinyin không số đã thử. App không chặn được việc hỏng, nhưng tìm gần đúng nên cả ba vẫn ra từ cần tìm.
- Pinyin có dấu: màn gợi ý ghi nhận `xióngmāo`, `xiong2mao1` và mẫu `熊%` (03); chưa tự gõ dạng có dấu. Chữ Hán chưa gõ trực tiếp được vì công cụ chỉ nhập ASCII.
- Viết tay: bảng "Nhận dạng nét vẽ" (25). Bộ thủ: chọn bộ theo số nét để ghép chữ (cây). Giọng nói: cần quyền micro; không có tiếng thì báo "Hanzii chưa nghe rõ" (cây). Chưa thử nhận dạng thật ở cả ba.
- Kết quả chia tab: Từ vựng, Hán tự, Ngữ pháp, Mẫu câu, Kết hợp từ.
- Lịch sử tra gần đây và "Từ khoá hót" hiện khi ô tìm trống (03, cây).

## 2. Trang một từ

[MÁY] Thứ tự từ trên xuống (07, 12, 13, 14):

1. Chữ lớn, dấu xác nhận xanh, loa, nút lưu.
2. Một dòng `[pinyin] [HÁN VIỆT]`, Hán Việt viết hoa. Phần khớp với chữ đã gõ tô đỏ.
3. Nút AI, hàng chip Phát âm, Tin tức, Video và các chủ đề của từ.
4. Bộ của từng chữ, kèm tên Hán Việt, và nút sơ đồ chữ.
5. Cấp độ HSK và TOCFL.
6. Thanh công cụ: cờ ngôn ngữ nghĩa, Ôn tập, Tuỳ chỉnh.
7. Nghĩa, chia theo loại từ kèm số nghĩa. Mỗi nghĩa: dòng tiếng Việt, giải thích tiếng Trung, một câu ví dụ có loa, pinyin, bản dịch. Nghĩa đầu hiện ngay ở màn đầu khi máy đứng (32, 35, 37).
8. Lượng từ: danh sách chữ kèm pinyin, Hán Việt, một cụm mẫu (ví dụ 一种困难) và ghi chú "số + lượng từ + danh từ".
9. Từ cận nghĩa, Từ trái nghĩa, Từ ghép: thẻ cuộn ngang, mỗi thẻ có Hán Việt (38).
10. Phân biệt: so từ này với một từ gần nghĩa (38).
11. Hình ảnh (Ảnh gốc, Tranh vẽ), Độ phổ biến (thứ hạng, số lần tra), Góp ý của người dùng (33, 42).
12. Thẻ "Văn hoá" hoặc "Hiểu ý" (42), tin tức có từ đó, thẻ "Cách dùng" gắn nhãn VIP (40), game luyện chữ.
13. Danh sách từ khác chứa từ này (34). Chỉ thấy ở 东西, mở từ danh sách gợi ý.

Khối nào không có dữ liệu thì không hiện:

| Từ | Loại từ (số nghĩa) | Lượng từ | Cận nghĩa | Trái nghĩa | Phân biệt | Thẻ thêm |
| --- | --- | --- | --- | --- | --- | --- |
| 东西 dōngxī | Danh từ (2) | không thấy | 4 | không thấy | không thấy | không thấy |
| 东西 dōngxi | Danh từ (2) | có cụm mẫu 一个东西 | 5 | không thấy | không thấy | không thấy |
| 困难 | Tính từ (2), Danh từ (1) | 种 | 10 | 7 | với 艰难 | không |
| 老师 | Danh từ (1) | 个, 位, 名, 些 | 8 | có 学生, 徒弟, 弟子 và 1 từ khóa | với 先生 | Văn hoá; Cách dùng (VIP) |
| 你好 | Câu (1) | không | không | không | không | Hiểu ý |

Hai dòng 东西 ghi "không thấy" chứ không ghi "không", vì lần cuộn đó có thể bỏ sót khối.

| Từ | Pinyin | Hán Việt | HSK | TOCFL |
| --- | --- | --- | --- | --- |
| 你好 | nǐhǎo | NHĨ HẢO | không ghi | không ghi |
| 老师 | lǎoshī | LÃO SƯ | 1 | 1 |
| 东西 | dōngxī | ĐÔNG TÂY | 1 | 1 |
| 困难 | kùnnan | KHỐN NAN | 3 | 3 |

- **Phiên bản HSK:** nhãn chỉ ghi "HSK 3", không nói 2.0 hay 3.0; chạm nhãn không mở gì (16). [SUY RA] Có vẻ theo 3.0, vì 困难 ở HSK 2.0 là cấp 4. Cần đối chiếu danh sách gốc.
- **Cảnh báo Hán Việt khác nghĩa: không thấy.** 困难, 老师, 你好 đã cuộn hết trang: không có câu nào nói nghĩa lệch với âm Hán Việt, không có mục "Dễ nhầm" hay "Từ cùng Hán Việt". 东西 cũng không thấy, nhưng trang này còn khoảng chưa đọc.
  - Gần nhất là khối "Phân biệt", nhưng nó so hai từ tiếng Trung gần nghĩa, không so với tiếng Việt. Thẻ "Văn hoá" của 老师 nói cách xưng hô, phần nhìn được không nhắc "lão sư".
  - [APK] "Dễ nhầm" thuộc nhóm chuỗi của thẻ Cách dùng và Nguồn gốc (`deepexp_`), hai thẻ gắn nhãn VIP trên máy. "Từ cùng Hán Việt" có một công tắc bật tắt (`switch_same_hanviet`). [SUY RA] Công tắc nằm trong "Tuỳ chỉnh", nơi đòi đăng nhập, và là danh sách từ đồng âm Hán Việt chứ không phải cảnh báo. "Cặp dễ nhầm" thuộc bảng pinyin.
- **东西 có hai cách đọc, mỗi cách một thẻ:** dōngxī (1. đông tây; 2. từ đông sang tây) và dōngxi (1. đồ, vật, thứ; 2. đồ, thá, chỉ người hay vật kèm yêu ghét) (32, 35). "Đồ vật" là nghĩa số 1 của dōngxi, nhưng dōngxi là thẻ thứ hai.
  - Gõ "dong1xi5" ra đúng dōngxi, nghĩa "đồ; vật; thứ" đứng đầu danh sách (31). Bấm vào dòng đó thì trang lại mở ở thẻ dōngxī, nghĩa phương hướng (32). Lần khác, gõ lại khi đang ở trang kết quả thì mở thẳng dōngxi (43).
  - Cả hai cách đọc đều gắn HSK 1, TOCFL 1 và cùng âm ĐÔNG TÂY, không có lời giải thích. Một góp ý của người dùng nói nghĩa phổ biến nhất là "đồ vật" (33); nội dung biên soạn không nói vậy.
- **Khóa trả phí:** nút "Mở khoá" có ổ khóa nằm dưới ví dụ của nghĩa đầu (cả bốn từ; thẻ dōngxī có ở cả hai nghĩa), mỗi nghĩa chỉ thấy một ví dụ. Cận nghĩa, trái nghĩa cho xem ba từ, phần còn lại khóa (38). Thẻ "Cách dùng" gắn VIP, chỉ cho xem đoạn đầu (40). Loại từ, mọi nghĩa, lượng từ và Phân biệt xem được không cần trả tiền. Chưa bấm "Mở khoá".
- **困难:** đầu mục ghi kùnnan, còn một câu mẫu ghi kùnnán (cây).
- **Mẫu câu:** chữ Hán, pinyin, bản dịch tiếng Việt (cây).
- [APK] Có câu mời nâng cấp để xem thêm ví dụ, mẹo, từ ghép, đồng nghĩa, trái nghĩa. Thẻ Văn hoá, Hiểu ý còn hai loại khác là Điển cố và Hai bờ eo biển; đọc trọn cần "gói AI".

## 3. Trang một chữ

[MÁY] Tab Hán tự, tra "khốn" ra 困, 睏, 梱 (18). Phần đầu của 困: hình chữ tô bộ thủ màu đỏ, pinyin có loa, hình thái `⿴,囗,木`, lục thư (hội ý), bộ VI 囗, 7 nét, nút lưu, nút Tập viết.

Cuộn tiếp trang 困, thứ tự các khối (45, 46, cây):

1. Mẹo hán tự: chỉ thấy vài chữ đầu, còn lại khóa.
2. Hán Việt KHỐN, nghĩa theo ba từ điển: Từ điển phổ thông (có nút "Mở khoá"), Từ điển trích dẫn, Từ điển Thiều Chửu. Nghĩa và ví dụ thiên về chữ cổ.
3. Từ ghép: 濟困, 圍困, 貧困, viết phồn thể, chỉ ghi âm Hán Việt, không có nghĩa.
4. Bộ thành phần: 囗 VI + 木 MỘC, kèm pinyin. Đây là phần chiết tự.
5. Thành phần của: 捆, 阃, 悃. Biến thể: 睏.
6. Ví dụ: 他从不惮困难, có pinyin và bản dịch.
7. Độ phổ biến ("rất cao"), Tự Hình (chữ cổ kèm niên đại), Góp ý, thẻ "Nguồn gốc" gắn VIP.

- Tập viết: nét tự chạy lần lượt trên ô mễ tự, bộ thủ màu đỏ; ba nút dưới là hoàn tác, xóa, ẩn hiện; có công tắc "Viết tự do" (47). Ảnh 47 chụp giữa lúc chạy: nét cuối của khung 囗 vẽ sau 木. Không thấy số thứ tự nét.
- Gõ "kun4" ở tab này ra 坤 (kūn), sai thanh (44).
- Danh sách chữ hiện âm Hán Việt, kể cả chữ nhiều âm, ví dụ 南 ghi "NA, NAM" (11).
- Gõ pinyin "kunnan" ở tab này ra 昆 và 南, không phải 困 và 难 (11): tab tách pinyin rồi lấy chữ đồng âm, không lấy chữ của từ vừa tra.
- Sơ đồ chữ là tính năng trả phí: bấm là hiện lời mời nâng cấp (17).
- [APK] Diễn biến chữ, nghĩa gốc và nghĩa mở rộng thuộc gói VIP.

## 4. Lưu và ôn

[MÁY]

- Nút dấu trang mở bảng chọn sổ tay: Tự tạo, Miễn phí, Cao cấp (21). Chưa có sổ nào thì phải tự bấm dấu cộng, đặt tên, rồi chọn sổ (22, 23). Từ lần sau chọn sổ có sẵn.
- Lưu từ đầu tiên hiện màn danh hiệu toàn màn hình, có nút Chia sẻ (24).
- Tab Học tập: biểu đồ "Spaced Repetition" năm mức, mức cuối là "Nhớ sâu", và số từ cần ôn (26). Ngay sau khi lưu, cả năm mức vẫn là 0.
- Nút Ôn tập trên trang từ mở bảng cài đặt luyện tập: chọn đáp án bật sẵn; sắp xếp và phát âm có ổ khóa; có tùy chọn viết, hiện hình, hiện pinyin (27). Chưa làm bài ôn nào.

## 5. Đăng nhập, quảng cáo, giá

- Không bắt đăng nhập khi mở app, tra từ, tạo sổ tay, lưu từ. Nút "Tuỳ chỉnh" trên trang từ đòi đăng nhập (15).
- Không thấy quảng cáo của bên thứ ba trong cả hai phiên. Có biểu tượng sự kiện và nút AI nổi, che mép phải ở mọi màn tra từ (07). [APK] Có lời mời nâng cấp "không quảng cáo", nên có thể có quảng cáo ở chỗ hay thời điểm khác.
- Khi mở app, hai hộp nối nhau: xin quyền thông báo (29), rồi xin hiển thị trên ứng dụng khác cho bong bóng dịch (30). Đã từ chối cả hai. Trang đầu có thẻ "Hanzii VIP, Nâng cấp", không ghi giá (30).
- Không màn giá nào tự hiện. Lời mời nâng cấp ở sơ đồ chữ bị cắt ở dưới, không thấy giá (17).

## 6. Nên học (suy ra)

- Tìm gần đúng cho pinyin bị Telex bóp méo. Nên làm tốt hơn: khôi phục đúng chuỗi phím gốc.
- Một ô nhận mọi kiểu gõ: pinyin, pinyin số, tiếng Việt, âm Hán Việt.
- Hán Việt đứng ngay cạnh pinyin ở mọi danh sách, tô màu phần khớp.
- Khối Phân biệt ngắn: mỗi từ một, hai gạch đầu dòng. Cùng khuôn này dùng được cho cặp "Hán Việt và nghĩa thật".
- Cụm mẫu cho lượng từ (一种困难) thay vì chỉ liệt kê chữ.
- Ghi tên Hán Việt của bộ thủ; tô màu bộ thủ trong chữ.
- Cho lưu từ trước khi hỏi tài khoản.

## 7. Nên tránh (suy ra)

- Đẩy nghĩa xuống sau hàng chip, bộ thủ và cấp độ; khi máy đứng, nghĩa đầu nằm khoảng giữa màn. Người tra cần nghĩa trước.
- Mở 东西 ở cách đọc ít dùng, dù người dùng đã bấm đúng dòng dōngxi. Nên mở đúng cách đọc đã chọn, và mặc định là nghĩa thường gặp.
- Ghi HSK mà không nói phiên bản.
- Hiện Hán Việt mà không chú thích khi lệch nghĩa. Với 东西, 困难, 老师 nên có một dòng "Hán Việt là X, nhưng nghĩa là Y".
- Dịch máy chuỗi gõ hỏng rồi đặt dưới kết quả như một mục từ.
- Biểu tượng sự kiện che nội dung, danh hiệu toàn màn hình khi vừa lưu từ.
- Bắt tạo sổ tay trước khi lưu từ đầu tiên. Nên có sổ mặc định.

Dùng ý tưởng, không chép nội dung từ điển của Hanzii.

## 8. Chưa xem và sự cố

**Chưa xem:** trang 东西 cách đọc dōngxi, khoảng giữa nghĩa số 2 và cụm mẫu lượng từ, và khoảng giữa Độ phổ biến và tin tức; nội dung sau "Mở khoá", "Xem thêm" và VIP; màn "Tuỳ chỉnh" (đòi đăng nhập); giá; nhận dạng viết tay, giọng nói, ảnh; gõ chữ Hán và pinyin có dấu; bài ôn.

**Sự cố, phiên máy đứng dọc:**

- Bộ chặn từ chối một lần `drag` trên trang 东西 (dōngxi): điểm đặt tay rơi vào câu dịch "Anh ấy đi mua chút đồ rồi", bị nhận nhầm là nút mua. Đã dừng cuộn trang này, không thử điểm khác. Góp ý cho công cụ: chữ "mua" trong một câu dài, ở phần tử không bấm được, không nên tính là nút mua.
- Hai lần cuộn khi bàn phím còn mở: Gboard hiểu thành vuốt gõ và nhập chữ rác vào ô tìm (khoảng 35 lần vuốt). Cây giao diện không báo bàn phím, nên phải `back` để ẩn trước khi cuộn. Một lần chạm theo tọa độ cũng rơi nhầm vào tab Ngữ pháp. Không có gì được gửi đi.
- `scrollcollect` cuộn gần trọn màn nên bỏ sót khối ở chỗ nối (sót "Phân biệt" của 困难 lần đầu). Ba từ còn lại và chữ 困 đọc bằng `drag` có phần chồng nhau.

**Sự cố, phiên máy nằm ngang:**

- Máy nằm ngang, còn `ax.sh` lấy kích thước dọc 1080x2400 từ `wm size`. Hậu quả: `swipe` không cuộn được; `drag` bị từ chối một lần ("quá sát mép") và đã dừng, không thử tọa độ khác. Góp ý cho công cụ: lấy kích thước theo hướng xoay hiện tại.
- Mục lục của trang từ mở ra trống ở hai lần chụp (09, 10), nên không dùng thay cho cuộn được.
- Bàn phím nổi của Gboard che nút xóa mà cây giao diện không báo. Bảy lần chạm đầu rơi vào bàn phím, nên vài chuỗi gõ thử bị nối nhau; các kết quả đó không dùng ở mục 1.
- Một lần `back` thừa làm app về trang đầu, vẫn trong app.

**Còn lại trong app:** sổ tay "thu" chứa từ 困难, một danh hiệu, lịch sử tra (có thể có vài chuỗi rác từ phiên sau). Quyền micro cấp loại "Chỉ lần này". Không có file mới trên máy. Đã dừng app. Không chia sẻ, không đăng nhập, không mua.
