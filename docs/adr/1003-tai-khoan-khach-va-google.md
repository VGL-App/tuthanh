---
id: ADR-1003
title: Học ngay bằng tài khoản khách, đăng nhập Google để giữ tiến độ, xóa tài khoản được trong app
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes: ADR-0027         # chỉ giả định "app không có tài khoản", và chỉ trong app này; xem mục 7
superseded_by:
---

# ADR-1003: TÀI KHOẢN KHÁCH VÀ GOOGLE

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

Đề xuất đã chốt: bản 1 có khách hoặc Google, không có cách đăng nhập khác. Tiến độ nằm ở máy chủ (ADR-1001), nên khách cũng cần mã. ADR-0027 viết "app không có tài khoản nên không đặt mã khách hàng"; giả định đó không còn đúng ở app này.

App cho tạo tài khoản thì Google Play bắt buộc có đường xóa tài khoản trong app **và** một trang web nhận yêu cầu xóa ([yêu cầu xóa tài khoản](https://support.google.com/googleplay/android-developer/answer/13327111?hl=en)).

## Quyết định

**1. Khách.** Máy chủ cấp mã khách và phiên ở lần gọi API đầu. Lời gọi tạo khách kèm một khóa chống trùng ngẫu nhiên, lưu xuống máy trước khi gọi, nên mất mạng giữa chừng thì gọi lại vẫn ra đúng khách đó. Ai có khóa này lấy được phiên của khách, nên coi nó là bí mật như mã phiên, và xóa khi đã nhận phiên. Gỡ app hay xóa dữ liệu là mất tiến độ của khách; màn Tôi nói rõ điều này cạnh lời mời đăng nhập.

**2. Phiên trên máy.**

- Phiên gồm mã truy cập sống ngắn và mã làm mới sống lâu. Mỗi lần làm mới thì backend đổi cả mã làm mới, và vẫn nhận mã vừa bị đổi trong một khoảng ngắn để mất mạng giữa chừng không làm mất phiên.
- Chỉ `:core:api` đọc và ghi phiên, trong một DataStore riêng đặt ở `noBackupFilesDir`. Tên và email của tài khoản Google nằm cùng chỗ, chỉ để hiện ở tab Tôi.
- Không mã hóa thêm bằng Keystore: bộ nhớ riêng của app và mã hóa của hệ điều hành đã chặn app khác; máy đã bị chiếm quyền root thì Keystore cũng không ngăn được việc dùng mã; còn mất khóa Keystore là khách mất luôn tiến độ.
- `allowBackup="false"` không chặn hết việc chuyển dữ liệu sang máy mới từ Android 12. `:app` tự khai báo `dataExtractionRules` và `fullBackupContent`, loại mọi dữ liệu. Hai file luật đang có là của AppsFlyer, mất theo khi bỏ thư viện này (ADR-1006).
- **Mất hẳn phiên** (làm mới cũng bị 401): app nói rõ, giữ nguyên hàng chờ kết quả, và không lặng lẽ tạo khách mới. Tài khoản Google thì mời đăng nhập lại; đúng tài khoản cũ thì gửi tiếp hàng chờ. Khách thì nói tiến độ cũ không lấy lại được, cho chọn đăng nhập hay bắt đầu lại; chọn xong, hàng chờ gửi bằng phiên mới. Người dùng Google muốn vào tài khoản khác hay làm khách thì hỏi trước khi bỏ hàng chờ, như khi đăng xuất.

**3. Đăng nhập Google.**

- Dùng Credential Manager với nút "Sign in with Google" (`GetSignInWithGoogleOption`). Không tự bật bảng chọn tài khoản khi mở app.
- Thư viện, kiểm ngày 2027-01-01: `androidx.credentials` 1.6.0 và `credentials-play-services-auth` 1.6.0 (bản ổn định mới nhất; 1.7.0 còn alpha), `googleid` 1.2.1.
- Nonce do backend cấp. App gửi ID token cho backend rồi bỏ, không lưu. Backend kiểm token và dùng trường `sub` làm khóa tài khoản, không dùng email ([xác minh ở máy chủ](https://developers.google.com/identity/sign-in/android/backend-auth)). Sau đó app chỉ dùng phiên của backend.
- **Mã client OAuth của backend** (loại Web) đưa vào như địa chỉ máy chủ. Staging khai báo `GOOGLE_WEB_CLIENT_ID` trong `app/build.gradle.kts`, để rỗng tới khi dev tạo mã; mã này không phải bí mật. Production là tham số `-PgoogleWebClientId`, thiếu thì build dừng. Không lấy từ `google-services.json`: file giả của staging không có mã client, nên tài nguyên `default_web_client_id` không được sinh ra. Mã rỗng thì app vẫn build được, và nút đăng nhập dùng bản giả hay báo chưa cấu hình.

**4. Gộp tiến độ.**

- App gửi hàng chờ của khách trước, rồi mới xin gộp. Chỉ lỗi tạm thời mới hoãn việc gộp. Kết quả bị từ chối hẳn thì ghi log rồi xóa (ADR-1001, mục 8), không chặn gộp.
- Backend gộp trong một giao dịch, gọi lại bao nhiêu lần cũng ra một kết quả. Tài khoản Google mới thì nhận nguyên tiến độ của khách. Tài khoản đã có tiến độ thì: bài giữ kết quả tốt hơn, từ đã lưu lấy cả hai, lịch ôn của một từ lấy lần ôn gần nhất, chuỗi ngày tính lại từ các ngày có học.
- Gộp xong thì mã khách cũ hết dùng. Gộp lỗi thì người học vẫn là khách, không mất gì.

**5. Đăng xuất.** Hỏi lại trước, rồi gửi hàng chờ. Còn kết quả chưa gửi được vì lỗi tạm thời thì báo và hỏi lại: ở lại để gửi sau, hay đăng xuất và mất các kết quả đó. Đăng xuất thì xóa phiên và dữ liệu của người đó trên máy, gọi `clearCredentialState()`, rồi tạo khách mới. Giờ nhắc học giữ lại, vì là cài đặt của máy.

**6. Xóa tài khoản.**

- Nằm ở Cài đặt, cho cả khách và tài khoản Google. Màn xác nhận nói dữ liệu nào bị xóa, rằng **gói trên Google Play không tự hủy**, kèm link tới trang quản lý gói, và rằng phần còn lại của gói không dùng được nữa.
- Backend xóa dữ liệu học và gỡ liên kết của gói, để giao dịch đó gắn được với tài khoản mới (ADR-1004). Phần phải giữ theo luật, ví dụ chứng từ giao dịch, nêu trong chính sách riêng tư.
- Backend báo xong thì app mới dọn máy: bỏ hàng chờ, xóa phiên, dữ liệu của người đó và bản ghi âm, hủy lịch nhắc học, gọi `clearCredentialState()`, rồi tạo khách mới. Backend báo lỗi thì không xóa gì trên máy và cho thử lại.
- Dev chuẩn bị trang web xóa tài khoản và điền vào Play Console.

**7. Mã người dùng trong số liệu.** Giữ quy tắc của ADR-0027 là không gửi mã người dùng. Có tài khoản cũng không đặt mã người dùng cho Firebase Analytics hay Crashlytics, và không gửi email hay tên. Chỉ lý do thay đổi: trước là vì không có tài khoản, nay là lựa chọn của app. Cần nối số liệu với tài khoản thì viết ADR mới.

**8. Yêu cầu với backend.** Giới hạn tốc độ tạo khách, và một trần tổng chi cho chấm phát âm, vì ai cũng tạo được khách mới để lấy thêm lượt miễn phí. Play Integrity để một ADR sau, khi thấy có lạm dụng.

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
- **Phải chấp nhận:**
  - Khách đổi máy hay mất hẳn phiên là mất tiến độ.
  - Dev phải cấu hình Google Auth Platform cho cả staging và production: một mã client Web cho backend, một mã client Android cho mỗi `applicationId` và khóa ký.
  - `scripts/release.sh` chưa biết `googleWebClientId`: đề xuất về dự án mẫu cùng `apiBaseUrl` (ADR-1001).
  - Data safety khai thêm mã người dùng, email, tên.
  - Thêm thư viện là plan rủi ro cao.
- **Việc AI phải tuân thủ:** không chặn bài học HSK 1 bằng đăng nhập; đăng nhập Google chỉ qua Credential Manager và chỉ khi người dùng bấm nút; không lưu ID token; mã phiên, mã làm mới, khóa của lời gọi tạo khách, tên và email chỉ lưu ở `:core:api`, trong DataStore riêng ở `noBackupFilesDir`; không ghi log ID token, mã phiên, mã làm mới, khóa tạo khách, email hay tên; manifest của `:app` tự khai báo luật sao lưu loại mọi dữ liệu, có test trên manifest gộp; khóa chống trùng của lời gọi tạo khách là ngẫu nhiên, lưu trước khi gọi, có test gọi lại sau khi mất mạng; mất hẳn phiên thì báo người dùng và giữ hàng chờ, không lặng lẽ tạo khách mới, có test; gửi hàng chờ trước khi gộp, chỉ lỗi tạm thời mới hoãn gộp, gộp lỗi thì giữ nguyên trạng thái khách, có test cho từng nhánh; đăng xuất mà còn kết quả chưa gửi được thì báo và hỏi lại, kết quả bị từ chối hẳn không chặn đăng xuất, có test cho cả hai; đăng xuất phải xóa phiên và dữ liệu của người đó trên máy và gọi `clearCredentialState()`; xóa tài khoản chỉ dọn máy sau khi backend báo xong, dọn đủ hàng chờ, phiên, dữ liệu, bản ghi âm, lịch nhắc và trạng thái đăng nhập, có test; màn xóa tài khoản luôn nói gói trên Google Play phải hủy riêng và phần còn lại của gói không dùng được nữa; mã client OAuth của production không viết vào repo, build staging không có mã vẫn phải qua; giả định "app không có tài khoản" của ADR-0027 không áp dụng ở app này, nhưng vẫn không đặt mã người dùng cho Firebase Analytics hay Crashlytics; không thêm cách đăng nhập khác ngoài spec đã duyệt.
