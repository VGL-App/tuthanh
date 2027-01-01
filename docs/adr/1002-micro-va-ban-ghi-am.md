---
id: ADR-1002
title: Xin micro ở lần ghi đầu, từ chối vẫn học được; bản ghi chỉ ở bộ nhớ riêng và xóa khi rời câu
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes:
superseded_by:
---

# ADR-1002: MICRO VÀ BẢN GHI ÂM

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

Ba dạng bài cần giọng nói: `read_aloud`, `speak_hidden`, `dialogue`. Giọng nói là dữ liệu cá nhân. Đề xuất đã chốt: chấm xong thì xóa, nói rõ trước lần ghi đầu, lời nói về thanh nằm sau cờ ([proposal.md](../research/proposal.md), mục 9 và 12).

Chính sách của Google Play yêu cầu lời giải thích trong app ngay trước khi xin quyền, và người dùng phải chủ động đồng ý ([User Data](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en)). Người dùng từ chối hai lần thì hệ thống không hiện hộp thoại nữa, và app vẫn phải dùng được phần còn lại ([xin quyền](https://developer.android.com/training/permissions/requesting?hl=en)).

## Quyết định

**1. Quyền.** Khai báo `RECORD_AUDIO`, kèm `android.hardware.microphone` với `required="false"`, vì quyền này ngầm đòi máy có micro và Play sẽ ẩn app với máy không có ([uses-feature](https://developer.android.com/guide/topics/manifest/uses-feature-element?hl=en)). Không ghi âm khi app ở nền.

**2. Lúc xin.** Chỉ khi người học chạm nút ghi âm lần đầu. Thứ tự: màn giải thích của app, người học bấm đồng ý, rồi hộp thoại hệ thống. Màn giải thích nói đủ: bản ghi được gửi đi để chấm, có bên chấm thứ ba xử lý, chấm xong thì xóa, bản trên máy xóa khi rời câu. Bấm quay lại không phải là đồng ý.

**3. Từ chối, hay máy không có micro.** Bài vẫn học tới hết: người học nghe mẫu rồi bỏ qua câu nói, ghi `skipped`. Từ chối hẳn thì app nói cách bật và có nút mở cài đặt của app, không hỏi lặp. Kiểm quyền trước mỗi lần ghi, vì người dùng có thể chỉ cho một lần.

**Hết lượt chấm trong ngày** thì khác: người học vẫn ghi âm, nghe lại giọng mình cạnh giọng mẫu rồi tự so. Bản ghi chỉ ở trên máy, không gửi đi. Ghi `self_checked`, không ghi `skipped`.

**Bị ngắt giữa chừng.** App vào nền, mất quyền, hay micro bị app khác chiếm thì dừng ghi ngay, xóa file dở, và đưa câu về trạng thái chưa ghi.

**4. Bản ghi.**

- Ghi và phát lại nằm ở module `:core:audio`. Định dạng WAV, 16 kHz, 1 kênh, 16 bit, khoảng 32 KB mỗi giây. Tối đa 15 giây, khoảng 480 KB; 15 giây là số đề xuất, chốt ở spec. Định dạng chốt lại khi chọn xong hãng chấm.
- File nằm trong thư mục cache riêng của app, tên ngẫu nhiên. Không đưa ra bộ nhớ chung, không chia sẻ, không sao lưu.
- Xóa khi: rời câu, thoát bài, hay ghi lại. Mỗi lần mở app xóa nốt file còn sót.
- Khi máy chủ lỗi, app gửi lại đúng file đó với cùng `attemptId` trong lúc người học còn ở câu. Không giữ file để gửi sau.

**5. Gửi đi chấm.** Chỉ gửi tới backend qua `:core:api`; app không gọi thẳng hãng chấm. Backend và hãng chấm xóa âm thanh ngay sau khi chấm. Hãng phải xác nhận việc này bằng văn bản trước khi ký.

**6. Kết quả.** App theo trường `passed`, không tự so điểm. Cờ `feature_tone_feedback_enabled` mặc định tắt. Cờ tắt thì che `heardTone`, `pitchCurve`, `tone.score` và các `tipCode` dạng `toneX_as_toneY`. Chỉ bật khi phép thử ở [pronunciation-service.md](../research/pronunciation-service.md), mục 5, đạt. Cờ bật mà giá trị là `null` thì không khẳng định thanh.

**7. Data safety.** Khai "Voice or sound recordings": có thu, mục đích là chức năng của app. Không khai "xử lý tạm thời" (ephemeral) trừ khi backend và hãng xác nhận âm thanh chỉ nằm trong bộ nhớ, vì Google định nghĩa như vậy. Hãng chấm chỉ xử lý thay cho app thì không tính là "chia sẻ", nhưng chính sách riêng tư vẫn nêu rõ có bên thứ ba ([Data safety](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)).

**8. Việc của người trước khi phát hành.** Rà luật bảo vệ dữ liệu cá nhân của Việt Nam cho bản ghi giọng nói, gồm cả việc chuyển dữ liệu ra nước ngoài khi máy chủ hay hãng chấm đặt ở nước ngoài. ADR này chưa tra phần luật đó.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Xin ở lần ghi đầu, có màn giải thích (đã chọn) | Người học hiểu vì sao; đúng chính sách | Thêm một màn giữa bài |
| Xin ngay ở phần mở đầu | Không chen giữa bài | Chưa có lý do thấy được, dễ bị từ chối |
| WAV 16 kHz (đã chọn) | Không mất chi tiết cao độ; lọc được im lặng trên máy | File lớn hơn |
| AAC trong M4A | Nhỏ hơn nhiều lần | Nén có thể ảnh hưởng chấm thanh; chưa kiểm |
| Giữ bản ghi để người học nghe lại sau | Thấy tiến bộ | Trái lời hứa xóa; thêm dữ liệu phải bảo vệ |

## Hệ quả

- **Tích cực:** từ chối micro không chặn việc học; ít dữ liệu cá nhân nằm lại.
- **Phải chấp nhận:** rời câu là mất bản ghi; câu nói chưa gửi được thì phải đọc lại.
- **Việc AI phải tuân thủ:** chỉ ghi âm qua `:core:audio`, feature không gọi API ghi âm của Android; chỉ xin `RECORD_AUDIO` sau khi người học chạm nút ghi và đồng ý ở màn giải thích; khai báo micro là phần cứng không bắt buộc; từ chối quyền hay không có micro thì bài vẫn học tới hết, có test cho trường hợp này; hết lượt chấm thì vẫn ghi âm để tự so, bản ghi không gửi đi, ghi `self_checked` chứ không ghi `skipped`, có test; không ghi âm khi app ở nền, app vào nền hay mất quyền giữa chừng thì dừng ghi và xóa file dở, có test; file ghi âm chỉ nằm trong thư mục cache riêng của app; xóa file khi rời câu, thoát bài, ghi lại, và xóa file sót khi mở app, mỗi trường hợp có test; không ghi log đường dẫn file, nội dung âm thanh, chữ nghe được hay điểm từng âm; không gửi âm thanh tới đâu ngoài backend qua `:core:api`; thanh nghe được, đường cao độ, điểm thanh và lời khuyên nói tên thanh nằm sau `feature_tone_feedback_enabled`, mặc định tắt, không tự bật; màn kết quả phải dùng được khi `heardTone` và `pitchCurve` là `null`.
