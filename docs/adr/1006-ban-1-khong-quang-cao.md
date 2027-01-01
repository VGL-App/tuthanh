---
id: ADR-1006
title: Bản 1 giữ module `:core:ads` trong build nhưng không khởi động SDK quảng cáo và UMP, không có AppsFlyer
status: accepted             # proposed | accepted | superseded
origin: app                  # template: ADR của dự án mẫu (mã dưới 1000) | app: ADR riêng của app (mã từ 1001)
date: 2027-01-01
deciders: [AI theo ADR-1008]
supersedes: ADR-0045, ADR-0027   # chỉ một phần, chỉ trong app này và ở bản 1; phạm vi ở mục 8
superseded_by:
---

# ADR-1006: BẢN 1 KHÔNG QUẢNG CÁO

**Chấp nhận:** 2027-01-01, AI ghi theo lời giao chung của dev (anh Nhật). AI xin duyệt bảy ADR, hai spec và phần backend trả thêm; dev trả lời: "Đối với app này, tôi muốn bạn tự động hoá hoàn toàn, không cần hỏi ý kiến của tôi." Lời này giao AI tự quyết, không phải lời duyệt riêng cho nội dung ADR này ([ADR-1008](1008-ai-tu-duyet-o-app-nay.md)).

## Bối cảnh

Đề xuất đã chốt: bản 1 không có quảng cáo. Ngày 2027-01-01, dev trả lời thêm hai câu: "Bản đầu có phát hành ở châu Âu không? -> không." và "Bạn có định chạy quảng cáo để kéo người dùng ngay từ bản đầu không? -> không."

Code từ dự án mẫu thì vẫn:

- gọi hộp thoại đồng ý UMP mỗi lần mở app và khởi động AdMob, MAX (`MainActivity`, `TemplateApplication`), kể cả khi mọi vị trí tắt;
- xin quyền mã quảng cáo (`AD_ID`, `ACCESS_ADSERVICES_*`);
- có năm thành phần của SDK quảng cáo tự chạy khi tiến trình khởi động: `MobileAdsInitProvider`, hai provider của ironSource, một của Mintegral, và `AdsSdkInitializer` của Unity (manifest gộp `stagingDebug`).

Không bỏ hẳn được `:core:ads`: plugin `template.android.feature` trong `build-logic/` thêm module này vào mọi feature, và app không sửa `build-logic/` hay `:core:ads`.

## Quyết định

**1. Giữ module, không khởi động.**

- `:core:ads` giữ nguyên code của dự án mẫu để nhận đồng bộ.
- Vỏ app (`TemplateApplication`, `MainActivity`) không gọi `ads.start(...)` và `ads.gatherConsent(...)`. Không hiện hộp thoại UMP. Gỡ `PrivacyOptionsButton` khỏi `SampleScreen`.
- `AdFreeModule` luôn trả "không quảng cáo", làm lớp chặn thứ hai khi có người bật nhầm khóa trên Remote Config.
- Không thêm vị trí nào của app vào `AdPlacement`; vị trí mẫu và vị trí của ad gallery giữ nguyên. Mọi khóa quảng cáo giữ mặc định tắt.

**2. Ngoại lệ: ad gallery ở staging giữ nguyên.** Đây là công cụ dev đồng bộ từ dự án mẫu, có biểu tượng mở riêng, không có ở production. Chỉ nó được gọi UMP hay SDK quảng cáo, và chỉ khi người mở nó. Nó có thể không hiện quảng cáo, vì app luôn ở trạng thái không quảng cáo, và vì `:core:ads` bỏ qua `gatherConsent` khi chưa có ai gọi `start`.

**3. Gỡ phần tự chạy ở manifest của `:app`.** Dùng `tools:node="remove"` cho năm thành phần trên và cho bốn quyền `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`. Giữ `InitializationProvider` của AndroidX, chỉ gỡ mục con của Unity. Provider được phép còn lại đúng ba: `androidx.startup.InitializationProvider`, `com.google.firebase.provider.FirebaseInitProvider`, và `com.squareup.picasso.PicassoProvider` (thư viện ảnh, không phải SDK quảng cáo). Thư viện mới thêm provider thì plan quyết.

**4. Firebase Analytics.** Giữ để đo việc học. Tắt phần quảng cáo bằng manifest: `google_analytics_adid_collection_enabled`, `google_analytics_default_allow_ad_storage`, `google_analytics_default_allow_ad_user_data`, `google_analytics_default_allow_ad_personalization_signals` đều là `false` ([cấu hình](https://firebase.google.com/docs/analytics/android/configure-data-collection), [đồng ý](https://developers.google.com/tag-platform/security/guides/app-consent?platform=android&hl=en)).

**5. AppsFlyer không có ở bản 1,** vì dev không chạy quảng cáo kéo người dùng và app không có doanh thu quảng cáo để đo. Bỏ thư viện `com.appsflyer` khỏi `:core:analytics`, giữ khung và dùng bản không gửi gì. Phát hành không có thư viện này thì không cần khóa dev. Bỏ thư viện thì mất hai file luật sao lưu của nó: `:app` tự khai báo (ADR-1003, mục 2), trong cùng plan.

**6. Vùng phát hành.** Theo lời dev, bản đầu không phát hành ở EU/EEA, Anh và Thụy Sĩ. Nhờ vậy không cần hộp thoại đồng ý, vì [chính sách đồng ý của Google](https://www.google.com/about/company/user-consent-policy/) áp cho người dùng ở đó, kể cả với Analytics. Người phát hành bỏ chọn các nước này trên Play Console. Muốn mở thì làm phần xin đồng ý trước.

**7. Play Console và bản production đầu tiên.** Khai "không có quảng cáo". Data safety khai theo phần thực chạy. `scripts/release.sh` và `app/build.gradle.kts` vẫn đòi mã ứng dụng AdMob thật: đề xuất dự án mẫu thêm chế độ "app không quảng cáo" chính thức, không đòi mã và không kéo SDK quảng cáo vào app. Chưa có chế độ đó thì dev tạo app trên AdMob chỉ để lấy mã, không tạo đơn vị quảng cáo.

**8. Phạm vi thay.** Mọi phần khác của hai ADR còn nguyên.

| ADR của dự án mẫu | Phần không áp dụng ở bản 1 |
| --- | --- |
| ADR-0045 | Mục 3.1, 3.2, 3.5, 3.8 và câu "khởi tạo SDK quảng cáo theo luật đồng ý": vỏ app không hỏi đồng ý và không khởi động SDK |
| ADR-0027 | Phần khởi động và gửi sự kiện AppsFlyer. Giả định "app không có tài khoản" do ADR-1003 thay |

Khi muốn có quảng cáo thì viết ADR thay ADR này, trả vỏ app về như dự án mẫu, rồi áp ADR-0045 đầy đủ.

**9. Test phải đổi trong plan thực hiện** (kiểm trong code ngày 2027-01-01).

| Test | Đổi gì |
| --- | --- |
| `MergedManifestTest`, quyền | Bỏ bốn quyền mã quảng cáo khỏi danh sách. Quyền `BIND_GET_INSTALL_REFERRER_SERVICE` còn, do Firebase kéo vào |
| `MergedManifestTest`, `queries` | Bỏ `com.instagram.android`, `com.facebook.lite` và hành động `com.appsflyer.referrer.INSTALL_PROVIDER`; số gói từ 16 còn 14. `com.facebook.katana` còn, do SDK của Meta |
| `MergedManifestTest`, thêm mới | Danh sách provider đúng ba mục; không có `AdsSdkInitializer`; bốn khóa tín hiệu quảng cáo của Firebase là `false`; luật sao lưu là của `:app` |
| `AppsFlyerSdkUseTest` | `onlyAppsFlyerSink_importsTheSdk` thành không file nào import `com.appsflyer`; bỏ `sink_noUserIdNoDebugLog_tcfBeforeInit`, vì không còn lời gọi SDK; giữ `noAdRevenueApi` |
| `AdFreeModuleTest` | `default_neverAdFree` thành luôn không quảng cáo |
| Test mới của vỏ app | `app/src/main` không gọi `ads.start`, `ads.gatherConsent`; ngoại lệ duy nhất là `app/src/staging/.../adgallery` |

`ProductionPropertiesTest`, `AppsFlyerStagingKeyTest` và `RemoteConfigKeysTest` không phải đổi, vì khung build và 11 khóa `is_log_af_*` giữ nguyên.

## Các phương án đã cân nhắc

| Phương án | Ưu điểm | Nhược điểm |
| --- | --- | --- |
| Giữ module, không khởi động, gỡ phần tự chạy (đã chọn) | Chỉ sửa `:app`, `:core:analytics` và màn mẫu, là các phần app được sửa; đồng bộ với mẫu như cũ; bật lại dễ | SDK quảng cáo vẫn nằm trong app, làm app nặng hơn |
| Để nguyên như mẫu, chỉ tắt khóa | Không phải sửa gì | Vẫn hỏi đồng ý quảng cáo trong app không có quảng cáo; SDK vẫn chạy và phải khai báo |
| Chỉ dùng `AdFreeStatus` | Có sẵn | Theo luật MC-11, hộp thoại và SDK vẫn chạy như thường |
| Xóa `:core:ads` | App nhẹ nhất | Phải sửa `build-logic/`, `feature/loading`; mỗi lần đồng bộ đều xung đột |
| Loại các SDK khỏi bản build bằng `exclude` | App nhẹ, giữ code | `AdsController` gọi lớp không còn, dễ dừng app; R8 báo thiếu lớp |
| Gỡ ad gallery khỏi staging | Không có ngoại lệ | Xung đột mỗi lần đồng bộ; khi bật quảng cáo lại phải thêm vào |

## Hệ quả

- **Tích cực:** người học không gặp hộp thoại quảng cáo; ít dữ liệu phải khai; vẫn nhận cập nhật từ dự án mẫu.
- **Phải chấp nhận:**
  - Chưa đo SDK quảng cáo làm app nặng thêm bao nhiêu.
  - Chưa chạy thử: cần xem trên máy rằng gỡ các provider không làm dừng app, và không có kết nối nào tới mạng quảng cáo.
  - Không đo được chiến dịch kéo người dùng bằng AppsFlyer. Muốn chạy quảng cáo kéo người dùng thì viết ADR mới thay mục 5 trước.
  - Mỗi lần đồng bộ phải kiểm vỏ app không bị trả lại các lời gọi khởi động.
- **Việc AI phải tuân thủ:** ở bản 1, quy tắc khởi động SDK và hỏi đồng ý của ADR-0045 và phần khởi động AppsFlyer của ADR-0027 không áp dụng, mọi quy tắc khác của hai ADR còn nguyên; vỏ app không gọi `ads.start`, `ads.gatherConsent` và không hiện hộp thoại UMP, có test kiểm `app/src/main`; ngoại lệ duy nhất là ad gallery ở staging, chỉ khi người mở nó, giữ nguyên code của dự án mẫu; không đặt `PrivacyOptionsButton` ở màn nào của app; không thêm vị trí quảng cáo; `AdFreeStatus` của app luôn bật; không sửa `:core:ads` và `build-logic/`; manifest gộp không có bốn quyền mã quảng cáo và chỉ có các provider trong danh sách ở mục 3 của ADR-1006, `MergedManifestTest` kiểm cả hai; không thêm thư viện `com.appsflyer` khi chưa có ADR mới; tín hiệu quảng cáo của Firebase Analytics mặc định tắt; không tự mở phát hành ở EU/EEA, Anh, Thụy Sĩ khi chưa có phần xin đồng ý; màn hình mới không chừa chỗ cho quảng cáo; sau mỗi đợt đồng bộ từ dự án mẫu, kiểm lại các điều trên.
