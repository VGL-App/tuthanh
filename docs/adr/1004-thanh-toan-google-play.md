---
id: ADR-1004
title: Bán gói tháng qua Google Play Billing; backend xác minh, acknowledge và quyết quyền dùng
status: proposed             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [Nhật]
supersedes:
superseded_by:
---

# ADR-1004: THANH TOÁN QUA GOOGLE PLAY

## Bối cảnh

Bản 1 chỉ bán gói tháng 149.000 đ, tự gia hạn, mở thêm HSK 2 và nhiều lượt chấm hơn ([proposal.md](../research/proposal.md), mục 5 và 12). Backend do dev làm.

Điều Google quy định, tra ngày 2027-01-01:

- Giao dịch mới phải được **acknowledge trong 3 ngày**, nếu không người dùng tự động được hoàn tiền và quyền bị thu hồi ([tích hợp](https://developer.android.com/google/play/billing/integrate?hl=en), [vòng đời gói](https://developer.android.com/google/play/billing/lifecycle/subscriptions?hl=en)).
- Giao dịch `PENDING` chưa được mở quyền và chưa được acknowledge. Chỉ xử lý khi đã thành `PURCHASED`.
- Google khuyên xác minh và acknowledge ở backend. Giao dịch bị từ chối thì backend chủ động thu hồi và hoàn tiền, không chờ hết 3 ngày.
- App phải nói rõ giá, chu kỳ, việc tự gia hạn, và có đường hủy gói ([Subscriptions](https://support.google.com/googleplay/android-developer/answer/9900533?hl=en)).

## Quyết định

**1. Thư viện.** `com.android.billingclient:billing` 9.2.1 (2026-12-08), chỉ nằm trong module `:core:billing`. Không dùng `billing-ktx`, vì bản này cần kotlin-stdlib 2.3.0 còn dự án ở Kotlin 2.2.10. Bản 9 được nhận tới 31/08/2028 ([lịch hỗ trợ](https://developer.android.com/google/play/billing/deprecation-faq?hl=en)).

**2. Nguồn đúng về quyền là backend.** App không tự mở khóa từ kết quả của Play. Bài HSK 2 chỉ mở khi backend trả `access` cho phép. Backend dùng `purchases.subscriptionsv2.get` và thông báo thời gian thực của Play (RTDN) để biết gia hạn, hủy, ân hạn, tạm giữ, hoàn tiền.

**3. Luồng mua.**

1. App lấy giá từ `ProductDetails`, không viết cứng 149.000 đ.
2. App mở màn mua, kèm `obfuscatedAccountId` do backend cấp. Mã này không chứa email hay tên.
3. Nhận `PURCHASED`: app gửi purchase token cho backend. Backend xác minh, ghi quyền, rồi acknowledge.
4. App hỏi lại quyền từ backend, có quyền thì báo mua xong và quay lại bài đang mở.

**4. Không để lỡ 3 ngày.** Mỗi lần app vào foreground, app gọi `queryPurchasesAsync()` và gửi lại mọi token `PURCHASED` chưa acknowledge. Backend nhận cùng token nhiều lần thì chỉ xử lý một lần. RTDN là đường thứ hai khi người dùng không mở lại app. App không tự acknowledge.

**5. Các trạng thái.**

| Trạng thái | App làm |
| --- | --- |
| `PENDING` | Nói giao dịch đang chờ, không mở quyền, không mời mua lần nữa |
| Đã trả, backend chưa xác minh được | Nói đã nhận tiền, tự thử lại, không mời mua lần nữa |
| Ân hạn | Giữ quyền, nhắc sửa cách thanh toán |
| Tạm giữ, hết hạn | Theo backend: hết quyền, mời sửa thanh toán hay mua lại |
| Đã hủy, còn hạn | Giữ quyền tới ngày ghi rõ |

**6. Khách mua được gói.** Không bắt đăng nhập trước khi mua, nhưng mời đăng nhập sau khi mua.

**7. Khôi phục.** App gửi token đang có trên tài khoản Play cho backend. Chủ cũ của gói là khách, hay tài khoản đã xóa, thì gói chuyển sang người đang dùng. Chủ cũ là một tài khoản Google khác thì app báo gói đã gắn với tài khoản khác, không tự chuyển.

**8. Hủy gói.** Màn quản lý gói có link tới trang gói của Google Play.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Backend xác minh và acknowledge (đã chọn) | Đúng khuyến nghị của Google; khó giả; quyền giống nhau trên mọi máy | Backend hỏng quá 3 ngày thì giao dịch bị hoàn |
| App tự acknowledge, báo backend sau | Không lỡ hạn khi backend hỏng | Người dùng mất tiền mà không có quyền khi backend không ghi được |
| App tự mở khóa từ Play | Không cần backend | Dễ giả; lệch với `access` của bài |
| Dịch vụ ngoài như RevenueCat | Ít code | Thêm SDK, phí, và một bên giữ dữ liệu; dev đã nhận làm backend |
| Bắt đăng nhập trước khi mua | Không phải chuyển gói của khách | Thêm một bước ngay lúc mua |

## Hệ quả

- **Tích cực:** một nơi quyết quyền; đổi gói hay giá không phải phát hành app.
- **Phải chấp nhận:**
  - Backend phải có cảnh báo khi còn giao dịch chưa acknowledge sau 24 giờ.
  - Staging có `applicationId` riêng và không phát qua Play, nên staging dùng bộ thanh toán giả. Mua thử thật cần một track thử nghiệm của bản production trên Play, do người làm.
  - Thêm quyền `com.android.vending.BILLING` do thư viện kéo vào.
- **Việc AI phải tuân thủ:** chỉ gọi Play Billing trong `:core:billing`; app không bao giờ tự mở quyền từ kết quả của Play, quyền chỉ theo backend; app không acknowledge giao dịch; giao dịch `PENDING` không mở quyền và không gửi để acknowledge; gửi lại token chưa acknowledge mỗi lần app vào foreground, có test; không mời mua lần nữa khi có giao dịch đang chờ hay chưa xác minh; giá luôn lấy từ Google Play, không viết cứng trong code hay chuỗi; màn gói luôn nói giá, chu kỳ, tự gia hạn và cách hủy; không ghi log purchase token hay mã đơn hàng; không thêm gói hay sản phẩm ngoài spec đã duyệt.
