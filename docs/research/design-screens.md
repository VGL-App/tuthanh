# Quy tắc chung khi dựng màn bản 1

Danh sách frame: `research/proposal.md` mục 7. Thư viện: `app/lib/README.md`. Quyết định: `DECISION.md`. Dữ liệu mỗi câu: `research/lesson-contract.md`.

## Cách làm
- Mỗi nhóm một file `app/screens/<nhóm>.py`. Mỗi frame một `@screen_def("<Ten>Screen_<trạng thái>")`, tên đúng từng chữ như mục 7.
- **Chỉ agent được giao mới sửa `app/lib/`, `tokens.json`.** Cần thành phần mới thì đặt ở `app/screens/_<nhóm>_parts.py`, chỉ dùng biến có sẵn, và báo lại để đưa vào thư viện sau.
- Nhiều agent chạy cùng lúc: chỉ dựng frame của mình bằng `python3 build.py "<mẫu tên>"`, không chạy cả bộ, không sửa hay xóa file của nhóm khác.
- Chụp cả sáng và tối để soi; bản tối bắt buộc đúng chỉ với các frame mục 7 ghi có bản tối.
- Mở từng ảnh bằng Read (ghép 4 tới 6 ảnh một lần cho rẻ), soi và sửa ít nhất hai vòng. Script kiểm phải 0 lỗi ở 411 x 891 và 360 x 640.
- Mỗi màn có một việc chính rõ ràng. Nút chính ở đáy, cùng vị trí giữa các màn. Không có khoảng trống lớn vô nghĩa, không nhồi chữ.

## Giọng văn
Xưng hô "bạn". Ngắn, nói thẳng việc cần làm. Không reo hò, không đổ lỗi, không "Oops", không emoji, không dấu chấm than. Lỗi thì nói chuyện gì xảy ra và làm gì tiếp. Dấu ngoặc kép cong “ ”.

## Nội dung mẫu (chỉ dùng những từ này; thiếu thì báo, không tự thêm tiếng Trung)

Chặng 2 "Hỏi và trả lời", bài 3 "Đây là cái gì?", 14 câu.

| Chữ | Pinyin | Nghĩa | Hán Việt | Quan hệ nghĩa |
| --- | --- | --- | --- | --- |
| 东西 | dōngxi | đồ vật | đông tây | lệch |
| 书 | shū | sách | thư | gần: như trong “thư viện” |
| 学生 | xuésheng | học sinh, sinh viên | học sinh | trùng |
| 老师 | lǎoshī | giáo viên | lão sư | lệch: “lão” ở đây không có nghĩa là già |
| 什么 | shénme | cái gì | (không có từ dùng trong tiếng Việt) | bỏ khối Hán Việt |
| 这 | zhè | này, đây | | bỏ |
| 是 | shì | là | thị | bỏ |
| 我 | wǒ | tôi | ngã | bỏ |
| 你 | nǐ | bạn | nhĩ | bỏ |
| 人 | rén | người | nhân | gần: như trong “nhân loại” |
| 大 | dà | to, lớn | đại | trùng |
| 好 | hǎo | tốt | hảo | gần: như trong “hoàn hảo” |
| 中国 | Zhōngguó | Trung Quốc | Trung Quốc | trùng |

Câu: 这是什么？ Zhè shì shénme? Đây là cái gì? · 这是书。 Zhè shì shū. Đây là sách. · 我是学生。 Wǒ shì xuésheng. Tôi là học sinh. · 他是老师。 Tā shì lǎoshī. Anh ấy là giáo viên. · 你好！ Nǐ hǎo! Xin chào. · 你是老师吗？ Nǐ shì lǎoshī ma? Bạn là giáo viên à?

Ngữ pháp: câu hỏi với 什么 giữ nguyên trật tự câu, chỉ thay chỗ cần hỏi bằng 什么: 这是书。 thành 这是什么？

Biến điệu: 你好 viết nǐ hǎo, đọc ní hǎo (hai thanh 3 liền nhau, chữ trước đọc thành thanh 2).

Cặp dễ nhầm để luyện thanh: 买 mǎi (mua) và 卖 mài (bán).

Kết quả nói mẫu: từ 学生 hoặc 中国; sai điển hình "Thanh 2, nghe như thanh 4" ở 国 hoặc 学. Lời khuyên thanh 2: “Bắt đầu ở giọng vừa rồi lên cao dần.” Không so với thanh tiếng Việt, vì chưa có người duyệt.

Con số: chuỗi 5 ngày; 12 từ đến hạn; ngưỡng đạt 80%; miễn phí 5 lượt chấm mỗi ngày, trả phí 20; gói 149.000 đ/tháng.

Nội dung này do AI soạn để dựng thiết kế, chưa có giáo viên duyệt, không đưa vào app phát hành.

## Bài mẫu dùng chung cho mọi màn

Bài 3 của chặng 2, 14 câu: 1 thẻ từ 东西 · 2 chọn hình 老师 · 3 thẻ câu 这是什么？ · 4 thẻ ngữ pháp · 5 chọn pinyin 老师 · 6 chọn nghĩa 东西 · 7 ghép cặp · 8 đọc to 中国 · 9 đúng sai · 10 xếp câu · 11 điền từ · 12 viết chữ · 13 nói câu có từ ẩn · 14 hội thoại (mọi lượt đều ghi 14/14). Từ mới: 东西, 书, 什么.

`tone-contrast`, `type-pinyin`, `remove-extra`, `word-sheet` thuộc bài 2, 12 câu, đánh số trong 12.

- Câu tính điểm: 8 câu trong bài (2, 5, 6, 7, 9, 10, 11, 12) cộng 5 câu kiểu đề là 13. Đạt: 12/13, 92%. Chưa đạt: 9/13, 69%, thiếu 11%, gồm 2 câu trong bài (6 và 10) và 2 câu kiểu đề.
- Lượt chấm: trước câu 8 còn 4, sau còn 3; trước câu 14 còn 2, sau còn 1.
- 中国 là từ đã học ở chặng 1. Bài 4 “Người Trung Quốc” có từ chính là 人.
- Chuỗi ngày: trước khi học hôm nay là 5 (hôm nay, thứ Sáu, chưa tô); vừa xong bài là 6 (đã tô).
- Nhân vật kia trong hội thoại tên 小明 (Xiǎomíng, “Tiểu Minh”).
