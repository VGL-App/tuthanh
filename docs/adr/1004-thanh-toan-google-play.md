---
id: ADR-1004
title: Bán gói tháng qua Google Play Billing, đăng nhập Google rồi mới mua; backend xác minh, acknowledge và quyết quyền dùng
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes:
superseded_by:
---

# ADR-1004: THANH TOÁN QUA GOOGLE PLAY

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

Bản 1 chỉ bán gói tháng 149.000 đ, tự gia hạn, mở thêm HSK 2 và nhiều lượt chấm hơn ([proposal.md](../research/proposal.md), mục 5 và 12). Mua gói cần đăng nhập Google (proposal.md, mục 7). Backend do dev làm.

Điều Google quy định, tra ngày 2027-01-01:

- Giao dịch mới phải được **acknowledge trong 3 ngày**, nếu không người dùng tự động được hoàn tiền và quyền bị thu hồi ([tích hợp](https://developer.android.com/google/play/billing/integrate?hl=en), [vòng đời gói](https://developer.android.com/google/play/billing/lifecycle/subscriptions?hl=en)).
- Giao dịch `PENDING` chưa được mở quyền và chưa được acknowledge. Chỉ xử lý khi đã thành `PURCHASED`.
- Google khuyên xác minh và acknowledge ở backend. Giao dịch bị từ chối thì backend chủ động thu hồi và hoàn tiền, không chờ hết 3 ngày.
- App phải nói rõ giá, chu kỳ, việc tự gia hạn, và có đường hủy gói ([Subscriptions](https://support.google.com/googleplay/android-developer/answer/9900533?hl=en)).

## Quyết định

**1. Thư viện.** `com.android.billingclient:billing` 9.2.1 (2026-12-08), chỉ nằm trong module `:core:billing`. Không dùng `billing-ktx`, vì bản này cần kotlin-stdlib 2.3.0 còn dự án ở Kotlin 2.2.10. Bản 9 được nhận tới 31/08/2028 ([lịch hỗ trợ](https://developer.android.com/google/play/billing/deprecation-faq?hl=en)).

**2. Nguồn đúng về quyền là backend.** App không tự mở khóa từ kết quả của Play. Bài HSK 2 chỉ mở khi backend trả `access` cho phép. Backend dùng `purchases.subscriptionsv2.get` và thông báo thời gian thực của Play (RTDN) để biết gia hạn, hủy, ân hạn, tạm giữ, hoàn tiền.

**3. Luồng mua.**

1. App lấy giá từ `ProductDetails`, không viết cứng 149.000 đ. Khách vẫn xem được màn gói.
2. Khách chạm mua thì đăng nhập Google và gộp tiến độ trước (ADR-1003), rồi mua tiếp. Hủy đăng nhập thì về màn gói, chưa mua gì. Tài khoản vừa vào đã có gói thì không mở màn mua.
3. App mở màn mua, kèm `obfuscatedAccountId` do backend cấp cho tài khoản đó. Mã này không chứa email hay tên.
4. Nhận `PURCHASED`: app gửi purchase token cho backend. Backend xác minh, ghi quyền, rồi acknowledge.
5. App hỏi lại quyền từ backend, có quyền thì báo mua xong và quay lại bài đang mở.

**4. Gói thuộc về ai.** Backend gắn gói theo `obfuscatedAccountId` ghi lúc mua, không theo phiên đang gửi token.

| Chủ của gói | Backend làm | App làm |
| --- | --- | --- |
| Đúng tài khoản của phiên | Xác minh, acknowledge, cấp quyền | Mở quyền theo backend |
| Tài khoản khác còn tồn tại | Vẫn xác minh và acknowledge cho chủ của gói; không cấp quyền cho phiên đang gửi | Khi người dùng bấm Khôi phục: nói đăng nhập đúng tài khoản đã mua, kèm lối liên hệ hỗ trợ. Không tự chuyển gói |
| Tài khoản đã xóa | Liên kết đã gỡ. Gắn cho tài khoản Google đang đăng nhập khi người đó bấm Khôi phục | Khách thì mời đăng nhập trước |
| Không có mã, ví dụ mua lại từ trang gói của Google Play | Theo chủ của giao dịch trước nếu Google trả kèm; không có thì như tài khoản đã xóa | Như trên |

Cách Google trả thông tin cho dòng cuối cần đối chiếu lại tài liệu khi viết spec.

**5. Không để lỡ 3 ngày.** Mỗi lần app vào foreground, app gọi `queryPurchasesAsync()` và gửi lại mọi token `PURCHASED` chưa acknowledge, kể cả khi đang là khách hay tài khoản khác. Backend nhận cùng token nhiều lần thì chỉ xử lý một lần. RTDN là đường thứ hai khi người dùng không mở lại app. App không tự acknowledge.

**6. Các trạng thái.**

| Trạng thái | App làm |
| --- | --- |
| `PENDING` | Nói giao dịch đang chờ, không mở quyền, không mời mua lần nữa |
| Đã trả, backend chưa xác minh được | Nói đã nhận tiền, tự thử lại, không mời mua lần nữa |
| Ân hạn | Giữ quyền, nhắc sửa cách thanh toán |
| Tạm giữ, hết hạn | Theo backend: hết quyền, mời sửa thanh toán hay mua lại |
| Đã hủy, còn hạn | Giữ quyền tới ngày ghi rõ |

**7. Khôi phục.** Cần đăng nhập Google. App gửi mọi token đang có trên tài khoản Play cho backend, kết quả theo bảng ở mục 4.

**8. Hủy gói.** Màn quản lý gói có link tới trang gói của Google Play.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Backend xác minh và acknowledge (đã chọn) | Đúng khuyến nghị của Google; khó giả; quyền giống nhau trên mọi máy | Backend hỏng quá 3 ngày thì giao dịch bị hoàn |
| App tự acknowledge, báo backend sau | Không lỡ hạn khi backend hỏng | Người dùng mất tiền mà không có quyền khi backend không ghi được |
| App tự mở khóa từ Play | Không cần backend | Dễ giả; lệch với `access` của bài |
| Dịch vụ ngoài như RevenueCat | Ít code | Thêm SDK, phí, và một bên giữ dữ liệu; dev đã nhận làm backend |
| Đăng nhập Google rồi mới mua (đã chọn) | Gói gắn với tài khoản, dùng được ở máy khác; không có gói của khách phải chuyển | Thêm một bước ngay lúc mua |
| Khách mua được, mời đăng nhập sau | Ít bước lúc mua | Khách mất phiên là gói mất chủ; phải có luật chuyển gói |
| Gắn gói theo phiên đang gửi token | Đơn giản cho backend | Hai người dùng chung máy thì gói rơi sang người khác |

## Hệ quả

- **Tích cực:** một nơi quyết quyền; đổi gói hay giá không phải phát hành app.
- **Phải chấp nhận:**
  - Backend phải có cảnh báo khi còn giao dịch chưa acknowledge sau 24 giờ.
  - Staging có `applicationId` riêng và không phát qua Play, nên staging dùng bộ thanh toán giả. Mua thử thật cần một track thử nghiệm của bản production trên Play, do người làm.
  - Thêm quyền `com.android.vending.BILLING` do thư viện kéo vào. Thêm thư viện và quyền là plan rủi ro cao.
  - Dev phải có một lối liên hệ hỗ trợ trước khi bán gói.
- **Việc AI phải tuân thủ:** chỉ gọi Play Billing trong `:core:billing`; khách xem được màn gói nhưng phải đăng nhập Google rồi mới mở màn mua hay khôi phục, hủy đăng nhập thì không mua, có test; màn mua luôn kèm `obfuscatedAccountId` do backend cấp; app không bao giờ tự mở quyền từ kết quả của Play, quyền chỉ theo backend; app không acknowledge giao dịch; giao dịch `PENDING` không mở quyền và không gửi để acknowledge; gửi lại token chưa acknowledge mỗi lần app vào foreground dù đang là ai, gửi được không có nghĩa là phiên đó có quyền, có test; gói gắn với tài khoản khác thì báo đăng nhập đúng tài khoản đã mua kèm lối liên hệ hỗ trợ, không tự chuyển, có test; gói của tài khoản đã xóa chỉ gắn lại khi người dùng đã đăng nhập bấm Khôi phục; không mời mua lần nữa khi có giao dịch đang chờ hay chưa xác minh; giá luôn lấy từ Google Play, không viết cứng trong code hay chuỗi; màn gói luôn nói giá, chu kỳ, tự gia hạn và cách hủy; không ghi log purchase token hay mã đơn hàng; không thêm gói hay sản phẩm ngoài spec đã duyệt.
