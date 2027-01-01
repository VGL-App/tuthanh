---
id: ADR-1005
title: Nhắc học bằng thông báo trên máy, chỉ mời sau bài đầu, đặt lịch bằng WorkManager không cần báo thức chính xác
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes:
superseded_by:
---

# ADR-1005: NHẮC HỌC

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

Bản 1 có nhắc học mỗi ngày. Đề xuất đã chốt: lời mời chỉ hiện sau bài đầu. Từ Android 13, app phải xin `POST_NOTIFICATIONS`, và với app mới cài thì thông báo mặc định tắt ([tài liệu](https://developer.android.com/develop/ui/compose/notifications/notification-permission?hl=en)). Google chỉ dành báo thức chính xác cho app như đồng hồ hay lịch ([báo thức](https://developer.android.com/develop/background-work/services/alarms?hl=en)).

## Quyết định

**1. Mời.** Học xong bài đầu, app hiện lời mời của mình, có chọn giờ. Người học bấm đồng ý thì mới gọi hộp thoại hệ thống (Android 13 trở lên). Từ chối thì không mời lại; vẫn bật được trong Cài đặt. Quyền đã bị tắt hẳn thì Cài đặt có nút mở phần thông báo của hệ thống.

**2. Nội dung.** Một thông báo mỗi ngày, một kênh riêng. Hôm đó đã học trên máy này thì không nhắc, theo mốc "hôm nay đã học" lưu ở máy. Chữ lấy từ danh sách đã duyệt trong spec, không trách móc hay dọa mất chuỗi ngày. Chạm vào thì mở app. Xóa tài khoản thì hủy lịch nhắc (ADR-1003).

**3. Đặt lịch.** Dùng WorkManager, mỗi lần đặt một việc cho lần nhắc kế tiếp, chạy xong thì đặt lần sau. Giờ nhắc theo giờ của máy và có thể trễ; app ghi "khoảng 20:00", không hứa đúng phút. Mỗi lần mở app, hay đổi giờ nhắc, thì tính lại lịch, nhờ vậy đổi múi giờ cũng đúng. Không khai báo `SCHEDULE_EXACT_ALARM` hay `USE_EXACT_ALARM`.

**4. Sau khi khởi động lại máy.** Khai báo `RECEIVE_BOOT_COMPLETED` trong `:app`. WorkManager có khai quyền này, nhưng manifest của SDK quảng cáo Google (`play-services-ads-api` 25.5.0) gỡ nó, và manifest gộp của app hiện không còn. Đây là quyền thường, không hiện hộp thoại.

**5. Nhắc hoàn toàn trên máy.** Không dùng thông báo đẩy từ máy chủ ở bản 1.

WorkManager đã có trong app qua thư viện khác, ở bản cũ. Plan khai báo rõ phiên bản; bản ổn định mới nhất ngày 2027-01-01 là 2.12.0 ([Google Maven](https://dl.google.com/dl/android/maven2/androidx/work/work-runtime/maven-metadata.xml)).

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| WorkManager, một việc mỗi lần (đã chọn) | Tự giữ lịch qua lần mở lại; có thư viện test; không thêm quyền phải hỏi | Có thể trễ khi máy ngủ sâu |
| `AlarmManager` loại không chính xác (`setAndAllowWhileIdle`) | Google gợi ý cho việc sau một giờ nhất định; ít trễ hơn | Tự viết phần khởi động lại máy. Chuyển sang cách này nếu thử trên máy thấy WorkManager trễ quá 1 giờ |
| Báo thức chính xác | Đúng phút | Quyền đặc biệt, không đúng loại app |
| Thông báo đẩy (FCM) | Nội dung đổi từ máy chủ | Thêm SDK, thêm mã máy gửi lên máy chủ |

## Hệ quả

- **Tích cực:** chỉ thêm một quyền phải hỏi, hỏi đúng lúc người học đã thấy ích lợi.
- **Phải chấp nhận:** một số hãng máy chặn việc chạy nền nên có ngày không nhắc; học trên máy khác thì máy này vẫn nhắc, vì nhắc học không hỏi máy chủ; chưa thử trên máy thật; khai báo WorkManager và thêm quyền là plan rủi ro cao.
- **Việc AI phải tuân thủ:** chỉ mời bật nhắc sau khi học xong bài đầu, không mời lúc mở app; chỉ gọi hộp thoại `POST_NOTIFICATIONS` sau khi người học bấm đồng ý ở lời mời của app hay bật trong Cài đặt; từ chối thì không tự mời lại; không khai báo `SCHEDULE_EXACT_ALARM` hay `USE_EXACT_ALARM`; tối đa một thông báo nhắc mỗi ngày, hôm đó đã học trên máy này thì không nhắc, có test với đồng hồ giả; mốc "hôm nay đã học" không dùng vào việc khác; chữ thông báo đúng nguyên văn đã duyệt trong spec, không trách móc, không dọa mất chuỗi ngày; không thêm thông báo đẩy hay loại thông báo khác ngoài spec đã duyệt.
