---
package: com.inkren.skritter.chinese
name: "Skritter: Write Chinese"
surveyed_at: 2027-01-01
surveyed_on: máy thật, 1080x2400, mật độ 440; thêm phần đọc APK và tài liệu công khai
network: có mạng
status: draft
---

# APP MẪU: SKRITTER (chỉ viết chữ và ôn tập)

App chặn ở màn tạo tài khoản ngay sau một lần viết thử, nên chưa thấy màn ôn tập nào trên máy. Mỗi ý ghi nguồn:

- **[MÁY]** thấy trên máy, kèm số ảnh trong `captures/com.inkren.skritter.chinese/`.
- **[APK]** đọc từ mã JavaScript trong `base.apk` (`assets/public/js/entry.web.20261201...`). Là điều code ghi, chưa thấy chạy.
- **[WEB]** tài liệu của Skritter, có thể cũ hơn bản app này.

## 1. Lần mở đầu

[MÁY] Màn chào "Get started" / "Log in" (01), ba trang giới thiệu (02), rồi màn viết thử chữ 字 (03). **4 chạm là viết được nét đầu, chưa cần tài khoản.** Chạm "Continue" tiếp theo (chạm thứ 5) là màn "Create your account": Google, email, đăng nhập; không có nút bỏ qua (12). Đã dừng ở đây.

[APK] Có cờ từ xa `allowGuest` và `maybeLater`, mặc định tắt: app có sẵn đường cho khách nhưng lần này không mở. Chưa thấy màn giá; không ghi giá.

## 2. Viết chữ theo nét

### Thấy trên máy (màn viết thử, chế độ có chữ mờ)

| Thử | App phản hồi | Ảnh |
| --- | --- | --- |
| Mở màn | Chữ mờ xám, nét kế tiếp tự chạy màu xanh, lưới chữ 米 | 03 |
| Viết nét ngang cuối trước (sai thứ tự) | Không nhận, không có lời báo còn lại trên màn | 04 |
| Nét 1, nét 2 kéo ngược hướng | Không nhận | 05, 07 |
| Nét 1, nét 2 đúng | Nét thành nét bút lông trắng đúng vị trí, nét sau chạy xanh | 06, 08 |
| Nét 3 (ngang có móc) kéo thẳng, thiếu móc | Vẫn nhận | 09 |
| Nét 4 (ngang phẩy) kéo thẳng; rồi thử nét 5, 6 | Không nhận; sau 6 lần hỏng vẫn chỉ có nét xanh chạy lại, không thêm gợi ý | 10, 11 |

Chưa viết hết chữ: lệnh kéo của công cụ chỉ vẽ đường thẳng, nét 4 cần gập. Ảnh chụp sau khi kéo một lúc, nên phản hồi thoáng qua (rung, tiếng, nét tan) có thể có mà không thấy.

### Code ghi thế nào [APK]

**Nhận nét.** So từng nét với các mẫu góc gãy của nét đang chờ, không dùng mô hình học máy. Loại nếu một trong các điều sau đúng:

- lệch hướng đoạn đầu quá 60 độ;
- tâm nét lệch quá 0,3 bề rộng khung;
- ít góc gãy hơn mẫu;
- độ dài ngoài 0,5 đến 2 lần mẫu (nét thẳng: 0,25 đến 4 lần).

Mỗi nét có nhiều mẫu, gồm mẫu viết tắt. Qua hết thì chọn mẫu có điểm phạt thấp nhất.

**Thứ tự.** Chỉ so với nét ở vị trí kế tiếp, nên ép thứ tự. Một chữ có thể có nhiều biến thể thứ tự được chấp nhận.

**Gợi ý.**

| Cách kích hoạt | Hiện gì | Ảnh hưởng điểm |
| --- | --- | --- |
| Hỏng 3 lần liền ở một nét | Nét kế tiếp hiện rồi mờ dần (1 giây với chữ dưới 10 nét, 1,8 giây với chữ từ 10 nét) | Tính vào tổng lần hỏng |
| Giữ một ngón khoảng 0,3 giây | Nét kế tiếp hiện rồi mờ | Chấm sai |
| Giữ hai ngón, hay nút con mắt | Cả chữ | Chấm sai |
| Nút dạy | Nét chạy từng nét để đồ theo | Chấm sai |

**Tự chấm.** Chữ 1 đến 2 nét: hỏng từ 2 lần là sai. Chữ từ 3 nét: hỏng từ 3 lần là sai. Đếm tổng cả chữ. Code có nhánh riêng cho chữ trên 6 và trên 11 nét nhưng điều kiện chung đã phủ, nên ngưỡng thực tế như nhau. Chế độ học mới không tự chấm sai theo cách này. Người học sửa được điểm.

**Các nấc khi học chữ mới.** Đồ theo nét chạy (`teach`), viết trên chữ mờ (`snap`), viết không chữ mờ.

**Viết lại.** Vuốt lên hay nút tẩy. Bộ đếm hỏng về 0.

### Tài liệu [WEB]

- Ba kiểu viết: mặc định (nét được nắn), Raw squigs (giữ nét tay, vẫn nhận nét), Rawest squigs (không gợi ý, không tự chấm). [Nguồn](https://docs.skritter.com/article/281-writing-modes)
- Nút dạy phát âm thanh, xem cấu tạo và thứ tự nét, và đánh sai, sửa lại được; nút lùi để viết lại. [Nguồn](https://docs.skritter.com/article/267-mobile-writing-canvas-and-study-screen-buttons)

## 3. Ôn tập ngắt quãng (chưa thấy trên máy)

**Loại thẻ** [APK, WEB]: viết, đọc, nghĩa, thanh; bật tắt từng loại. Thẻ đọc và nghĩa: nghĩ rồi chạm để lật. [Nguồn cài đặt](https://docs.skritter.com/article/266-mobile-settings)

**Thẻ thanh điệu** [APK]: chữ hiện trên khung, người học vẽ đường thanh (ngang, lên, xuống rồi lên, xuống), chạm một cái là thanh nhẹ. Nhiều cách đọc được chấp nhận thì thanh nào cũng đúng. Vẽ sai: chấm sai ngay, hiện thanh đúng, không cho thử lại trong lượt. Đây là bài nhớ thanh, không thu âm.

**Mức nhớ** [WEB]: mặc định hai nút Forgot và Got it; bật nâng cao thì bốn nút Forgot, Hard, Got it, Easy. Skritter khuyên dùng hai nút. [Nút](https://docs.skritter.com/article/263-grading-buttons-mobile-app), [lời khuyên](https://docs.skritter.com/article/250-spaced-repetition-system)

**Khoảng cách.** Có hai bộ lịch trong app:

- Cũ [WEB]: thẻ mới trả lời đúng liên tiếp cách 1; 3,5; 12,3; 41,9; 132; 293,6 ngày, trần 365 ngày; lệch ngẫu nhiên 7,5%. [Nguồn](https://docs.skritter.com/article/250-spaced-repetition-system)
- FSRS [APK]: giá trị mặc định trong code là nhắm nhớ 92%, trần 3650 ngày, sai thì 5 phút, đúng thì ít nhất 1 ngày. Cài đặt mặc định của người dùng ghi `fsrs`; có cờ từ xa bật và đổi tham số. Không biết tài khoản thật đang chạy bộ nào.

**Số thẻ một phiên** [APK]: ôn tập mặc định tối đa 100, kiểm tra 10. Có chế độ ôn liên tục.

**Màn kết quả** [APK]: 1 đến 3 sao (trên 90% là 3, trên 70% là 2), tỷ lệ đúng, tổng thẻ, số sai, thời gian, thẻ mỗi phút; câu hỏi về số thẻ "Too few / Just right / Too many"; nút "Keep reviewing" và "Return to home".

## 4. Nên học, nên tránh (suy ra)

Nên học:

- Cho viết thử một chữ trước khi hỏi tài khoản.
- Nhận nét bằng luật hình học với nét kế tiếp: chạy trên máy, không cần mô hình. Các ngưỡng ở mục 2 là điểm bắt đầu để đo, không phải số đã kiểm.
- Gợi ý theo nấc, gợi ý chủ động thì tính là chưa nhớ.
- Hai nút chấm mặc định; app tự chấm trước, người học sửa được.
- Tách bốn loại thẻ, mỗi loại một lịch nhớ.

Nên tránh:

- Từ chối nét mà không nói lý do. Nên nói rõ "sai hướng" hay "chưa tới nét này".
- Bắt tài khoản ngay sau một chữ.
- 100 thẻ một phiên cho người mới; nên bắt đầu nhỏ hơn.
- Coi thẻ vẽ thanh là luyện phát âm.

Dùng ý tưởng, không chép code, dữ liệu nét hay hình của Skritter.

## 5. Chưa xem và sự cố

- Chưa xem: mọi màn sau đăng nhập, gồm ôn tập, kết quả, bảng giá.
- Chưa xem: hoàn thành một chữ.
- Sự cố: không lần chạm nào bị chặn, không rời app. Không có file mới trên máy. Đã dừng app.
