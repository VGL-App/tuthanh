# Chọn dịch vụ chấm phát âm

Ngày: 01/01/2027. Chỉ dựa trên tài liệu công khai và một phép thử vẽ cao độ trên máy Mac. **Chưa gọi API nào, chưa đo độ chính xác với người Việt.**

## 1. Kết luận

- **Đọc thành thanh mấy:** có dịch vụ trả.
- **Đường cao độ:** không thấy trong tài liệu API nào đã đọc. Tự tính từ file ghi âm được.
- **Đề xuất:** thử SpeechSuper trước, TonePerfect để đối chiếu; đường cao độ tự tính. Backend bọc dịch vụ sau API của mình để đổi hãng mà không phải sửa app.

## 2. So sánh

| Dịch vụ | Cho biết đọc thành thanh mấy | Giá công bố | Ghi chú |
| --- | --- | --- | --- |
| [SpeechSuper](https://docs.speechsuper.com/#/Languages/Mandarin%20Chinese/word.eval.cn) | Từ đơn (`word.eval.cn`): có, `tone_confidence` là độ tin của 5 thanh. Câu (`sent.eval.cn`): tài liệu chỉ có điểm thanh từng chữ | [0,004 USD mỗi từ, 0,006 USD mỗi câu, tối thiểu 20 USD/tháng](https://www.speechsuper.com/pricing.html) | Dùng thử 14 ngày; danh sách vùng máy chủ có Việt Nam, Singapore; ghi là xóa âm thanh sau khi chấm; có SDK chạy trên máy |
| [TonePerfect](https://api.toneperfect.app/languages/mandarin-chinese/) | Có cả trong câu: `expected`, `heard`, kèm mức chắc chắn | [Từ 10 USD/tháng cho 2.500 lượt, tặng 50 lượt](https://toneperfect.app/developers) | Ghi là xóa âm thanh sau khi chấm. Thanh nhẹ hay lẫn với thanh 1 theo chính hãng. Chưa rõ quy mô và độ ổn định của hãng |
| [Chivox](https://www.chivox.com/en/products/mandarin-chinese-assessment) | Ví dụ trên trang có `tone_ref`, `tone_detected` | Không công bố | Phải liên hệ; chưa đọc được tài liệu API |
| [Alibaba Cloud](https://help.aliyun.com/en/document_detail/2996317.html) | Từ đơn: có, `confidence` của 5 thanh | Chưa tìm thấy | Tài liệu chủ yếu cho thị trường Trung Quốc |
| [iFlytek ISE](https://www.xfyun.cn/doc/Ise/IseAPI.html) | Tài liệu chỉ báo đúng hay sai thanh, không nói thành thanh nào | Chưa tra | |
| [Azure](https://learn.microsoft.com/en-us/azure/ai-services/speech-service/how-to-pronunciation-assessment) | Không thấy trong trang hướng dẫn | Chưa tra | |
| Tencent SOE | Chưa xác định, các trang đã đọc không có từ "声调" | Chưa tra | |

## 3. Đường cao độ

Thử SwiftF0 với giọng đọc máy của macOS: 妈 đi ngang, 麻 xuống nhẹ rồi lên, 马 thấp, 骂 đi xuống rõ; tính mất vài mili giây mỗi từ. Có điểm nhiễu ở khung đầu, cần lọc. Đây là giọng máy sạch, chưa phải giọng người học.

- **Giấy phép:** mã SwiftF0 là MIT, nhưng tác giả ghi một phần dữ liệu huấn luyện không cho dùng thương mại và để người dùng tự quyết ([README](https://github.com/lars76/swift-f0)). Nên chọn thuật toán cổ điển đã kiểm chứng. Bản YIN tự viết nhanh để thử bị mất đoạn xuống của thanh 4, nên không dùng bản đó.
- **Cách hiện:** đổi cao độ sang nửa cung so với giọng trung bình của chính người học, kéo cùng độ dài với mẫu. Không so Hz trực tiếp, vì giọng nam và nữ khác nhau.
- Tính ở máy chủ cho bản 1: app chỉ nhận hai dãy số.

## 4. Chi phí

Giới hạn lượt chấm mỗi ngày: miễn phí 5, trả phí 20. Đây là tham số từ xa, backend giữ số đếm. Tính theo 0,006 USD mỗi câu, tháng 30 ngày, dùng hết lượt mọi ngày:

| Người dùng | Lượt mỗi ngày | Trần chi phí mỗi người mỗi tháng |
| --- | --- | --- |
| Miễn phí | 5 | 0,9 USD |
| Trả phí | 20 | 3,6 USD |

- **So với giá bán:** gói tháng 149.000 đ, khoảng 5,7 USD trước phí Play. Tỷ giá 26.000 đ là ước. Người trả phí dùng hết lượt vẫn chưa lỗ, nhưng phần còn lại mỏng.
- **Người miễn phí không có doanh thu** bù lại, nên đông người dùng thì đây là khoản chi lớn nhất. Backend cần một trần tổng chi: chạm trần thì trả `quota_exceeded`, app cho tự so giọng, bài vẫn học tiếp.
- **Gói năm 799.000 đ** (khoảng 30,7 USD) chưa bán ở bản 1. Trước khi mở phải tính lại: trần 20 lượt mỗi ngày là khoảng 43,8 USD mỗi năm, cao hơn giá gói.
- **Lượt không trừ của người học có thể vẫn bị hãng tính tiền**, ví dụ file im lặng hay quá ồn. Nên lọc im lặng trước khi gọi dịch vụ, và hỏi hãng cách tính.

Khi đông người dùng, cần hỏi SDK chạy trên máy. SpeechSuper bán [SDK chạy trên máy từ 1 USD mỗi thiết bị mỗi năm](https://www.speechsuper.com/pricing.html), bậc 2.000 thiết bị, có tiếng Trung và điểm thanh. Rẻ hơn nhiều khi đông người dùng. Phải hỏi: SDK có trả `tone_confidence` không; SDK thu mã thiết bị nào ([chính sách](https://www.speechsuper.com/privacy.html) có nhắc mã thiết bị), vì phải khai trên Google Play.

## 5. Phép thử trước khi chọn

1. Khoảng 5 người Việt, mỗi người đọc 40 từ đơn và 10 câu, có cả câu cố ý đọc sai thanh; thêm file im lặng và file ồn. Cần người tham gia đồng ý.
2. Một giáo viên tiếng Trung nghe và ghi thanh thực sự nghe được, không nhìn kết quả máy.
3. Gửi cùng bộ file cho SpeechSuper và TonePerfect.
4. Đo: tỷ lệ trùng với giáo viên về thanh; **tỷ lệ báo sai oan**, quan trọng hơn vì làm người học nản; thời gian chờ từ Việt Nam; cách xử lý file im lặng.

Ngưỡng đề xuất: báo oan không quá 5%, chờ dưới 2 giây.

**Trạng thái 01/01/2027: hoãn.** Dev chưa xin được khóa dùng thử, chưa có người đọc mẫu và giáo viên. Trong lúc chờ:

- App code với bộ chấm giả trả đủ các trường ở [lesson-contract.md](lesson-contract.md), mục 4.
- Màn kết quả phải dùng được khi `heardTone` và `pitchCurve` là `null`.
- Lời "đọc thành thanh mấy" nằm sau một cờ tính năng, mặc định tắt, chỉ bật khi phép thử này đạt. Cờ tắt thì app che cả `heardTone`, `pitchCurve` và mọi `tipCode` nói tên thanh nghe được.
- Chưa chốt hãng, chưa đưa điểm này vào mô tả trên Play.

Cần có khóa dùng thử khi backend bắt đầu nối phần chấm; cần người đọc và giáo viên trước khi bật cờ.

## 6. Nếu kết quả thử không đạt

- **Không đạt:** giữ cờ tắt. App hiện điểm âm đầu, vần, thanh và cho nghe lại giọng mình cạnh giọng mẫu; không hiện đường cao độ, không nói tên thanh.
- **Đạt, cờ bật:** chỉ nói "thanh 4, nghe như thanh 2" khi độ tin cao. Lần nào độ tin thấp thì `heardTone` là `null`, app hiện điểm và đường cao độ, không khẳng định thanh.

## 7. Dữ liệu giọng nói

- Màn giải thích trước lần ghi đầu nói rõ file ghi âm được gửi đi để chấm điểm rồi xóa.
- Khai trong Data safety của Play và chính sách riêng tư: thu giọng nói, mục đích chấm điểm, có bên thứ ba xử lý, không giữ lại.
- Trước khi ký với hãng, lấy xác nhận bằng văn bản rằng hãng xóa âm thanh sau khi chấm. Hiện mới đọc thấy trên trang của hãng.
