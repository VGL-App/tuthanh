---
package: com.hskonline
name: SuperTest (HSK Online)
version: 6.1.2
surveyed_at: 2027-01-01
surveyed_on: máy thật, 1080x2400 (393x873 dp)
network: có mạng
status: draft, CHƯA vào được đề thi
---

# APP MẪU: SUPERTEST, PHẦN THI THỬ HSK

Quy ước: số trong ngoặc là ảnh trong `captures/com.hskonline/`. **[Cây]** đọc từ cây giao diện, không có ảnh. **[APK]** đọc từ chuỗi, layout, mã trong `decoded/com.hskonline/`, không thấy trên máy. **[Suy ra]** là đoán.

Giới hạn: lần này dừng ở màn chủ. Màn chủ không đọc được cây giao diện (một lần đọc, hai lần thử lại) nên bộ chặn từ chối chạm. Danh sách đề, màn làm bài, màn kết quả đều **chưa thấy trên máy**.

## 1. Đường vào

- Không bắt đăng nhập tới màn chủ: nút "Bắt đầu" nằm dưới "Đăng nhập / Đăng ký" (01).
- Bảy câu hỏi: nghề nghiệp (02), mục đích thi [Cây], ngày thi, bỏ qua được bằng "Chưa xác định" [Cây], HSK 2.0 hay 3.0 (03), trình độ hiện tại (04), cấp muốn thi (05), nhắc học (06). Sau đó là màn kế hoạch (07), màn giá (08), rồi màn chủ (09).
- Phiên bản HSK: 2.0 ghi "Tiêu chuẩn cũ", 3.0 ghi "Tiêu chuẩn mới" và có nhãn "Đề xuất" (03).
- Chọn trình độ hiện tại HSK 1 thì cấp muốn thi bắt đầu từ HSK 2; chạm HSK 1 không đổi lựa chọn (05). Thang chọn hiện cấp 1 tới 6.
- Kế hoạch hứa đạt HSK 2 sau 100 ngày, 30 phút mỗi ngày (07).
- Màn chủ ghi "HSK 1, 3.0", có hai lối vào đề riêng: "Đề mô phỏng đề thi thật" và "Đề mô phỏng", cùng "Các câu trả lời sai". Khóa "Bao đỗ HSK" hiện nút "Sắp ra mắt". Thi nói là một tab riêng ở thanh đáy (09).

## 2. Giá và quảng cáo

- Màn giá tự hiện trước màn chủ, đóng bằng mũi tên quay lại (08). PLUS 1 tháng 118 CNY; 12 tháng 288 CNY (gạch giá 718); trọn đời 798 CNY. Có tab MAX, chưa xem. Giá hiện bằng CNY dù giao diện tiếng Việt.
- Đồng hồ "Ưu đãi kết thúc trong" gần 12 giờ, còn chạy tiếp ở đầu màn chủ (08, 09). Có dòng chạy báo người khác vừa mua.
- Không gặp quảng cáo của bên thứ ba ở các màn đã xem.

## 3. Đề thi, chỉ từ APK

- Danh sách đề lấy từ máy chủ (`v4/exam/list`), nên số đề và đề miễn phí không có trong APK. Mỗi đề có cờ mở khóa; đề khóa dẫn tới màn mua hoặc hộp thoại chia sẻ tùy loại khóa. Thẻ đề có chỗ cho số câu, thời gian, tiến độ; tải đề về làm khi mất mạng được.
- Bảng giới thiệu đóng sẵn, không ghi là 2.0 hay 3.0:

| Bảng | Nghe | Đọc | Thời gian chung |
| --- | --- | --- | --- |
| Cấp 1 | 4 phần x 5 câu, 18 phút | 4 phần x 5 câu, 17 phút | 35 phút, 40 câu |
| Cấp 2 | 10 + 10 + 10 + 5 câu, 28 phút | 5 + 5 + 5 + 10 câu, 22 phút | 50 phút, 60 câu |

  Mã đã đọc không thấy chỗ dùng các layout này, và có một bảng khác dựng từ dữ liệu máy chủ. Cấu trúc khớp HSK 2.0 [Suy ra]; **không dùng làm cấu trúc đề HSK 3.0**.
- Từng phần thi có màn giới thiệu riêng và thời lượng riêng. Hết giờ một phần thì đếm ngược rồi sang phần sau; nộp phần Nghe hay Đọc rồi không quay lại sửa.
- Màn làm bài có đồng hồ, nút dừng, phiếu trả lời (chạm số câu để nhảy tới), lưu câu, cài đặt, vuốt giữa các câu. Hộp thoại dừng có "Nghỉ một lát" và nhắc thi thật không được dừng.
- Lưu dở: bản ghi giữ phần đang làm, câu đang làm và thời gian; có chuỗi "Tiếp tục làm bài", "Bắt đầu thi lại". Thi lại thì kết quả cũ vào lịch sử.
- Hộp thoại nộp báo số câu chưa làm của phần đó.
- Kết quả: tổng số câu, câu đúng, tỉ lệ đúng, thời gian; "Giải thích toàn bộ" và "Phân tích câu trả lời sai". Dữ liệu có điểm khách quan, chủ quan, tổng. Chưa tìm thấy thang điểm hay ngưỡng đạt.
- Nhãn của phần giải thích có tiếng Việt. Nội dung giải thích tải từ máy chủ, chưa biết ngôn ngữ.

## 4. Chưa biết

Số đề, cấp có đề 3.0, đề miễn phí; dạng câu hỏi thật của HSK 1; audio phát mấy lần, có tua hay không; thang điểm, ngưỡng đạt; ngôn ngữ của lời giải; có bắt đăng nhập khi mở đề hay nộp bài không.
