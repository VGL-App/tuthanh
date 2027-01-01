---
id: ADR-1006
title: Bản 1 giữ module `:core:ads` trong build nhưng không khởi động SDK quảng cáo, UMP và AppsFlyer
status: proposed             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [Nhật]
supersedes:
superseded_by:
---

# ADR-1006: BẢN 1 KHÔNG QUẢNG CÁO

## Bối cảnh

Đề xuất đã chốt: bản 1 không có quảng cáo. Code từ dự án mẫu thì vẫn:

- gọi hộp thoại đồng ý UMP mỗi lần mở app và khởi động AdMob, MAX (`MainActivity`, `TemplateApplication`), kể cả khi mọi vị trí tắt;
- xin quyền mã quảng cáo (`AD_ID`, `ACCESS_ADSERVICES_*`);
- có năm thành phần của SDK quảng cáo tự chạy khi tiến trình khởi động: `MobileAdsInitProvider`, hai provider của ironSource, một của Mintegral, và `AdsSdkInitializer` của Unity (manifest gộp `stagingDebug`).

Không bỏ hẳn được `:core:ads`: plugin `template.android.feature` trong `build-logic/` thêm module này vào mọi feature, và app không sửa `build-logic/` hay `:core:ads`.

## Quyết định

**1. Giữ module, không khởi động.**

- `:core:ads` giữ nguyên code của dự án mẫu để nhận đồng bộ.
- Vỏ app không gọi `ads.start(...)` và `ads.gatherConsent(...)`. Không hiện hộp thoại UMP, không có `PrivacyOptionsButton`.
- `AdFreeModule` luôn trả "không quảng cáo", làm lớp chặn thứ hai khi có người bật nhầm khóa trên Remote Config.
- `AdPlacement` không có vị trí nào của app. Mọi khóa quảng cáo giữ mặc định tắt.

**2. Gỡ phần tự chạy ở manifest của `:app`.** Dùng `tools:node="remove"` cho năm thành phần trên và cho bốn quyền `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`. Giữ `InitializationProvider` của AndroidX, chỉ gỡ mục con của Unity. `MergedManifestTest` đổi theo, kiểm cả danh sách provider.

**3. Firebase Analytics.** Giữ để đo việc học. Tắt phần quảng cáo bằng manifest: `google_analytics_adid_collection_enabled`, `google_analytics_default_allow_ad_storage`, `google_analytics_default_allow_ad_user_data`, `google_analytics_default_allow_ad_personalization_signals` đều là `false` ([cấu hình](https://firebase.google.com/docs/analytics/android/configure-data-collection), [đồng ý](https://developers.google.com/tag-platform/security/guides/app-consent?platform=android&hl=en)).

**4. AppsFlyer không có ở bản 1.** Bỏ thư viện `com.appsflyer` khỏi `:core:analytics`, giữ khung và dùng bản không gửi gì. ADR-0027 đã cho phép app chưa bật AppsFlyer, và khi đó phát hành không cần khóa dev. Lý do: app không có doanh thu quảng cáo để đo, chưa có chiến dịch.

**5. Vùng phát hành.** Không có hộp thoại đồng ý thì bản 1 không phát ở EEA, Anh và Thụy Sĩ, vì [chính sách đồng ý của Google](https://www.google.com/about/company/user-consent-policy/) áp cho người dùng ở đó, kể cả với Analytics. Muốn mở thì làm phần xin đồng ý trước.

**6. Play Console.** Khai "không có quảng cáo". Data safety khai theo phần thực chạy.

**7. Trước bản production đầu tiên.** `scripts/release.sh` và `app/build.gradle.kts` vẫn đòi mã ứng dụng AdMob thật. Đề xuất dự án mẫu thêm chế độ "app không quảng cáo" chính thức: không đòi mã, và không kéo SDK quảng cáo vào app. Chưa có chế độ đó thì dev tạo app trên AdMob chỉ để lấy mã, không tạo đơn vị quảng cáo.

ADR này tạm không dùng mục 3.1, 3.2 và 3.5 của ADR-0045. Mọi mục khác còn nguyên. Khi muốn có quảng cáo thì viết ADR thay ADR này, trả vỏ app về như dự án mẫu, rồi áp ADR-0045 đầy đủ.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Giữ module, không khởi động, gỡ phần tự chạy (đã chọn) | Chỉ sửa `:app` và `:core:analytics`, là các phần app được sửa; đồng bộ với mẫu như cũ; bật lại dễ | SDK quảng cáo vẫn nằm trong app, làm app nặng hơn |
| Để nguyên như mẫu, chỉ tắt khóa | Không phải sửa gì | Vẫn hỏi đồng ý quảng cáo trong app không có quảng cáo; SDK vẫn chạy và phải khai báo |
| Chỉ dùng `AdFreeStatus` | Có sẵn | Theo luật MC-11, hộp thoại và SDK vẫn chạy như thường |
| Xóa `:core:ads` | App nhẹ nhất | Phải sửa `build-logic/`, `feature/loading`; mỗi lần đồng bộ đều xung đột |
| Loại các SDK khỏi bản build bằng `exclude` | App nhẹ, giữ code | `AdsController` gọi lớp không còn, dễ dừng app; R8 báo thiếu lớp |

## Hệ quả

- **Tích cực:** người học không gặp hộp thoại quảng cáo; ít dữ liệu phải khai; vẫn nhận cập nhật từ dự án mẫu.
- **Phải chấp nhận:**
  - Chưa đo SDK quảng cáo làm app nặng thêm bao nhiêu.
  - Chưa chạy thử: cần xem trên máy rằng gỡ các provider không làm dừng app, và không có kết nối nào tới mạng quảng cáo.
  - Không đo được chiến dịch kéo người dùng bằng AppsFlyer. Chạy quảng cáo kéo người dùng thì quyết lại mục 4 trước.
  - Mỗi lần đồng bộ phải kiểm vỏ app không bị trả lại các lời gọi khởi động.
- **Việc AI phải tuân thủ:** không gọi `ads.start`, `ads.gatherConsent` hay hiện hộp thoại UMP ở bản 1, có test kiểm vỏ app không gọi; không thêm vị trí quảng cáo; `AdFreeStatus` của app luôn bật; không sửa `:core:ads` và `build-logic/`; manifest gộp không có bốn quyền mã quảng cáo và không có provider của SDK quảng cáo, `MergedManifestTest` kiểm điều này; không thêm thư viện `com.appsflyer` khi chưa có ADR mới; tín hiệu quảng cáo của Firebase Analytics mặc định tắt; màn hình mới không chừa chỗ cho quảng cáo; sau mỗi đợt đồng bộ từ dự án mẫu, kiểm lại các điều trên.
