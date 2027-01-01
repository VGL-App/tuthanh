---
id: ADR-1003
title: Học ngay bằng tài khoản khách, đăng nhập Google để giữ tiến độ, xóa tài khoản được trong app
status: proposed             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [Nhật]
supersedes:
superseded_by:
---

# ADR-1003: TÀI KHOẢN KHÁCH VÀ GOOGLE

## Bối cảnh

Đề xuất đã chốt: bản 1 có khách hoặc Google, không có cách đăng nhập khác. Tiến độ nằm ở máy chủ (ADR-1001), nên khách cũng cần mã. ADR-0027 viết "app không có tài khoản nên không đặt mã khách hàng"; giả định đó không còn đúng ở app này.

App cho tạo tài khoản thì Google Play bắt buộc có đường xóa tài khoản trong app **và** một trang web nhận yêu cầu xóa ([yêu cầu xóa tài khoản](https://support.google.com/googleplay/android-developer/answer/13327111?hl=en)).

## Quyết định

**1. Khách.** Máy chủ cấp mã khách và mã phiên ở lần gọi API đầu, lời gọi có mã chống trùng. Mã phiên lưu trong bộ nhớ riêng của app, không sao lưu. Gỡ app hay xóa dữ liệu là mất tiến độ của khách; màn Tôi nói rõ điều này cạnh lời mời đăng nhập.

**2. Đăng nhập Google.**

- Dùng Credential Manager với nút "Sign in with Google" (`GetSignInWithGoogleOption`). Không tự bật bảng chọn tài khoản khi mở app.
- Thư viện, kiểm ngày 2027-01-01: `androidx.credentials` 1.6.0 và `credentials-play-services-auth` 1.6.0 (bản ổn định mới nhất; 1.7.0 còn alpha), `googleid` 1.2.1.
- Nonce do backend cấp. App gửi ID token cho backend rồi bỏ, không lưu. Backend kiểm token và dùng trường `sub` làm khóa tài khoản, không dùng email ([xác minh ở máy chủ](https://developers.google.com/identity/sign-in/android/backend-auth)).
- Sau đó app chỉ dùng mã phiên của backend.

**3. Gộp tiến độ.**

- App gửi hết kết quả còn chờ của khách trước, rồi mới xin gộp. Chưa gửi hết thì chưa gộp.
- Backend gộp trong một giao dịch, gọi lại bao nhiêu lần cũng ra một kết quả. Tài khoản Google mới thì nhận nguyên tiến độ của khách. Tài khoản đã có tiến độ thì: bài giữ kết quả tốt hơn, từ đã lưu lấy cả hai, lịch ôn của một từ lấy lần ôn gần nhất, chuỗi ngày tính lại từ các ngày có học.
- Gộp xong thì mã khách cũ hết dùng. Gộp lỗi thì người học vẫn là khách, không mất gì.

**4. Đăng xuất.** Hỏi lại trước. Gửi kết quả còn chờ, xóa mã phiên và dữ liệu của người đó trên máy, gọi `clearCredentialState()`, rồi bắt đầu một khách mới.

**5. Xóa tài khoản.** Nằm ở Cài đặt, cho cả khách và tài khoản Google. Màn xác nhận nói dữ liệu nào bị xóa, và rằng **gói trên Google Play không tự hủy**, kèm link tới trang quản lý gói. Backend xóa dữ liệu học; phần phải giữ theo luật, ví dụ chứng từ giao dịch, nêu trong chính sách riêng tư. Dev chuẩn bị trang web xóa tài khoản và điền vào Play Console.

**6. Mã người dùng trong số liệu.** Giữ nguyên quy tắc của ADR-0027: không gửi mã người dùng. Có tài khoản cũng không đặt mã người dùng cho Firebase Analytics, Crashlytics hay AppsFlyer, và không gửi email hay tên. Chỉ lý do thay đổi: trước là vì không có tài khoản, nay là lựa chọn của app. Cần nối số liệu với tài khoản thì viết ADR mới.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Khách trên máy chủ, Google tùy chọn (đã chọn) | Học được ngay; tiến độ một chỗ; gộp được | Backend có nhiều tài khoản khách bỏ hoang, cần dọn |
| Bắt buộc đăng nhập | Không phải gộp | Mất người học ở màn đầu |
| Khách chỉ lưu trên máy | Ít việc cho backend | Phải làm lịch ôn và mở khóa hai nơi |
| Firebase Authentication | Có sẵn khách và Google | Thêm một SDK và một nơi giữ danh tính, trong khi backend của dev đã lo việc này |
| Google Sign-In cũ | Nhiều ví dụ | Google hướng dẫn dùng Credential Manager |

## Hệ quả

- **Tích cực:** vào học không cần tài khoản; đổi máy vẫn giữ tiến độ khi đã đăng nhập.
- **Phải chấp nhận:** khách đổi máy là mất tiến độ; dev phải cấu hình Google Auth Platform cho cả staging và production, và làm trang web xóa tài khoản; Data safety khai thêm mã người dùng, email hay tên nếu backend lưu.
- **Việc AI phải tuân thủ:** không chặn bài học HSK 1 bằng đăng nhập; đăng nhập Google chỉ qua Credential Manager và chỉ khi người dùng bấm nút; không lưu và không ghi log ID token, mã phiên, email hay tên; gửi hết kết quả còn chờ trước khi gộp, gộp lỗi thì giữ nguyên trạng thái khách, có test cho cả hai; đăng xuất phải xóa dữ liệu của người đó trên máy và gọi `clearCredentialState()`; màn xóa tài khoản luôn nói gói trên Google Play phải hủy riêng; không đặt mã người dùng cho Firebase Analytics, Crashlytics hay AppsFlyer; không thêm cách đăng nhập khác ngoài spec đã duyệt.
