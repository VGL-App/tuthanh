---
ticket: T-002
title: Vỏ app không quảng cáo
status: done
version: 1
risk_score:
risk_level: high
token_estimate: 15M
blocking_points: [ads, sdk, data, consent, core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-002: VỎ APP KHÔNG QUẢNG CÁO

## 1. Tóm tắt

Vỏ app thôi khởi động SDK quảng cáo, thôi hỏi đồng ý và bỏ thư viện AppsFlyer, theo ADR-1006. Manifest của `:app` gỡ phần quảng cáo tự chạy và tự khai báo luật sao lưu loại mọi dữ liệu (ADR-1003, mục 2). Kết quả kiểm bằng test trên manifest gộp, test quét mã nguồn, một test dựng `MainActivity` với Hilt thật, và một kịch bản trên emulator.

## 2. Hiểu yêu cầu

Ticket không thực hiện trọn kịch bản nào của `features/lesson/spec.md` (`scenarios: []`). Tiêu chí lấy từ Định nghĩa hoàn thành của ticket:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| TC-1 | `app/src/main` không gọi UMP hay khởi động SDK quảng cáo | Không còn `ads.start(...)`, `ads.gatherConsent(...)`. Chỉ `AdGalleryActivity` ở staging được gọi `gatherConsent` |
| TC-2 | Luôn ở trạng thái không quảng cáo | `AdFreeModule` trả `adFree = true` |
| TC-3 | Màn loading không treo | `StartupAds.awaitStartupAd()` trả `null` ngay khi chưa ai gọi `start` |
| TC-4 | Không có phần quảng cáo tự chạy và quyền quảng cáo | Manifest gộp đúng các danh sách ở mục 3.1, bước 3 |
| TC-5 | Tín hiệu quảng cáo của Firebase Analytics tắt | Bốn khóa của ADR-1006, mục 4, là `false` |
| TC-6 | Luật sao lưu là của `:app`, loại mọi dữ liệu | Hai file XML của `:app`, mỗi file loại đủ chín vùng dữ liệu |
| TC-7 | Không còn AppsFlyer | Không file nào import `com.appsflyer`, không file build nào khai báo nó |
| TC-8 | Mở app mới cài không có hộp thoại đồng ý | Kịch bản máy mang mã T-002, thay T-024 |

Thiết kế tham chiếu: không có thiết kế riêng. Không ảnh chuẩn nào đổi: `scripts/check.sh` trên bản thử so đủ 102 ảnh và qua (mục 4.1).

ADR liên quan: ADR-1006 (mục 1 tới 5 và 9), ADR-1003 (mục 2), ADR-1008, ADR-0045, ADR-0027.

## 3. Giải pháp

### 3.1. Cách làm

**Bước 1. Vỏ app.**

- `TemplateApplication`: còn `@HiltAndroidApp class TemplateApplication : Application()`. Bỏ hai trường `ads`, `appsFlyer`, hàm `onCreate` và các import thừa. Không còn lời gọi `appsFlyer.prepare()`. Thêm một dòng KDoc dẫn ADR-1006, mục 1.
- `MainActivity`: bỏ dòng `ads.gatherConsent(this)` và chú thích ngay trên nó. Giữ trường `ads`, `AdsHost`, `FullScreenAdHost` và phần nối `fullScreenAdShowing` với popup mất mạng: chúng không khởi động gì, và giữ lại thì đồng bộ từ dự án mẫu ít xung đột.
- `AdFreeModule`: một `AdFreeStatus` riêng, `private val` của object, có `adFree = MutableStateFlow(true).asStateFlow()`; `adFreeStatus()` trả đúng đối tượng đó mọi lần. Không sửa `AdFreeStatus` của `:core:ads`.
- `SampleScreen`: bỏ `PrivacyOptionsButton()`, chú thích trên nó và import. Nút không vẽ gì khi chưa có kết quả đồng ý, nên bố cục và ảnh chuẩn giữ nguyên. Giữ `BottomAdBarScaffold`: thanh không hiện vì `canRequestAds` luôn là `false`.

**Bước 2. Vì sao màn loading không treo.** `LoadingViewModel` gọi `startupAds.awaitStartupAd()` sau khi chuẩn bị xong. Trong `AdsController`, hàm này xét `startedAtMillis` trước mọi bước chờ: chưa gọi `start` thì ghi log `startup ad: ads not started` và trả `null` ngay, không tới dòng `startupChoiceKnown.first { it }` (dòng này sẽ chờ mãi nếu chưa `start`). `LoadingViewModel` nhận `null` thì kết thúc (`LoadingViewModelTest.noStartupAd_finishesAtTwoSecondsAsBefore` đã kiểm). Không sửa `:feature:loading` hay `:core:ads`.

Đã đọc code: `AdsHost` và `FullScreenAdHost` dựng giao diện được khi chưa ai gọi `ads.start`, vì chúng chỉ đọc các `StateFlow` mà `AdsController` tạo ngay lúc khởi tạo (`FullScreenAdHostAttachTest` có sẵn cũng dựng cả hai mà không gọi `start`); `PrivacyOptionsButton` không vẽ gì khi thiếu `AdsController`, vì `PrivacyOptionsEntry` trả về ngay khi `LocalAdsController` là `null`.

**Bước 3. Manifest của `:app`** (`app/src/main/AndroidManifest.xml`).

- Bốn `uses-permission` có `tools:node="remove"`: `com.google.android.gms.permission.AD_ID`, `android.permission.ACCESS_ADSERVICES_AD_ID`, `android.permission.ACCESS_ADSERVICES_ATTRIBUTION`, `android.permission.ACCESS_ADSERVICES_TOPICS`.
- Bốn provider có `tools:node="remove"`, `android:authorities` lấy đúng như manifest gộp hiện nay:

| Provider | `android:authorities` |
| --- | --- |
| `com.google.android.gms.ads.MobileAdsInitProvider` | `${applicationId}.mobileadsinitprovider` |
| `com.ironsource.lifecycle.IronsourceLifecycleProvider` | `${applicationId}.IronsourceLifecycleProvider` |
| `com.ironsource.lifecycle.LevelPlayActivityLifecycleProvider` | `${applicationId}.LevelPlayActivityLifecycleProvider` |
| `com.mbridge.msdk.config.component.status.MBComponentLifecycleProvider` | `${applicationId}.mbcomponentlifcycleprovider` |

- `androidx.startup.InitializationProvider` với `android:authorities="${applicationId}.androidx-startup"`, `android:exported="false"`, `tools:node="merge"`, bên trong có `<meta-data android:name="com.unity3d.services.core.configuration.AdsSdkInitializer" tools:node="remove" />`.
- Cả năm thẻ `provider` trên (bốn thẻ `remove` và `androidx.startup.InitializationProvider`) có thêm `tools:ignore="MissingClass"`. Lý do: `:app` không thấy các lớp này trên classpath biên dịch, vì SDK là `implementation` của module khác. Chỉ đặt trên đúng năm thẻ này, không sửa `app/lint.xml`. Số đo: không có thuộc tính này thì `lintStagingDebug` báo 5 lỗi; có thì `lintStagingDebug` và `assembleStagingRelease` (R8) qua.
- Bốn `meta-data` giá trị `false`: `google_analytics_adid_collection_enabled`, `google_analytics_default_allow_ad_storage`, `google_analytics_default_allow_ad_user_data`, `google_analytics_default_allow_ad_personalization_signals`.
- Thẻ `application`: giữ `android:allowBackup="false"`, thêm `android:dataExtractionRules="@xml/data_extraction_rules"` và `android:fullBackupContent="@xml/backup_rules"`. Bỏ `tools:replace="android:allowBackup"` cùng chú thích về AppsFlyer: không còn thư viện nào khai báo ba thuộc tính này, và khi bỏ nó thì một thư viện sau này mang giá trị khác sẽ làm bước gộp manifest báo lỗi thay vì bị đè im lặng.
- Giữ `meta-data` `com.google.android.gms.ads.APPLICATION_ID`: ADR-1006, mục 7, và ad gallery còn cần.

Manifest gộp `stagingDebug` sau thay đổi, đã đo ở mục 4.1:

| Phần | Danh sách đúng |
| --- | --- |
| Provider (3) | `androidx.startup.InitializationProvider`, `com.google.firebase.provider.FirebaseInitProvider`, `com.squareup.picasso.PicassoProvider` |
| Mục con của `InitializationProvider` (4) | `androidx.lifecycle.ProcessLifecycleInitializer`, `androidx.work.WorkManagerInitializer`, `androidx.emoji2.text.EmojiCompatInitializer`, `androidx.profileinstaller.ProfileInstallerInitializer` |
| Quyền (7) | `android.permission.ACCESS_NETWORK_STATE`, `android.permission.FOREGROUND_SERVICE`, `android.permission.INTERNET`, `android.permission.VIBRATE`, `android.permission.WAKE_LOCK`, `com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE`, `com.vglstudio.tuthanh.staging.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` |
| Gói trong `queries` (14) | 16 gói hiện nay, bớt `com.instagram.android`, `com.facebook.lite` |
| Hành động trong `queries` (8) | 9 hành động hiện nay, bớt `com.appsflyer.referrer.INSTALL_PROVIDER` |

**Bước 4. Luật sao lưu.** Hai file mới ở `app/src/main/res/xml/`:

- `backup_rules.xml`: `<full-backup-content>` có chín dòng `<exclude domain="..." path="." />` với các vùng `root`, `file`, `database`, `sharedpref`, `external`, `device_root`, `device_file`, `device_database`, `device_sharedpref`. Ghi đủ chín vùng, không dựa vào việc `root` có bao các vùng con hay không.
- `data_extraction_rules.xml`: `<data-extraction-rules>` có `<cloud-backup>` và `<device-transfer>`, mỗi phần đủ chín dòng như trên. Cần cả hai phần: theo tài liệu Android, phần nào thiếu thì kiểu chuyển đó được bật cho mọi nội dung.

**Bước 5. AppsFlyer.**

- `gradle/libs.versions.toml`: xóa đúng hai dòng `appsflyer = "6.18.1"` và `appsflyer = { group = "com.appsflyer", name = "af-android-sdk", version.ref = "appsflyer" }`. Plan này nêu rõ file, theo `CLAUDE.md`, mục Không được làm.
- `core/analytics/build.gradle.kts`: xóa dòng `implementation(libs.appsflyer)`, và thêm đoạn dưới đây ngay trước khối `dependencies`. `noFile_importsTheSdk` và `noBuildFile_declaresTheSdk` đọc file của cả repo; không khai báo chúng làm input thì Gradle giữ kết quả cũ (`UP-TO-DATE` hay lấy từ cache) khi module khác đổi. Mẫu: phần `inputs.file("build.gradle.kts")` cho `ProductionPropertiesTest` trong `app/build.gradle.kts`.

```kotlin
// AppsFlyerSdkUseTest scans these files of the whole repo: without them as inputs, an up-to-date or cached result
// hides a change in another module.
val sdkUseScannedFiles = rootProject.fileTree(rootProject.projectDir) {
    include("**/*.gradle.kts", "gradle/libs.versions.toml", "**/src/main/**/*.kt")
    exclude("**/build/**", "**/.gradle/**", "**/.git/**", "**/.idea/**", "**/node_modules/**")
}
tasks.withType<Test>().configureEach {
    inputs.files(sdkUseScannedFiles)
        .withPropertyName("sdkUseScannedFiles")
        .withPathSensitivity(PathSensitivity.RELATIVE)
}
```

  Đối chứng, phiên làm lại và ghi vào nhật ký: chạy `./gradlew :core:analytics:testDebugUnitTest --tests '*AppsFlyerSdkUseTest'` cho xanh; thêm dòng `// implementation(libs.appsflyer)` vào khối `dependencies` của `feature/sample/build.gradle.kts` bằng Edit; chạy lại đúng lệnh đó thì task phải chạy lại và `noBuildFile_declaresTheSdk` đỏ, không được `UP-TO-DATE`; trả lại bằng `git checkout -- feature/sample/build.gradle.kts`.
- `AppsFlyerSink.kt`: giữ interface `AppsFlyerSink`; thay `AppsFlyerLibSink` bằng `internal class NoAppsFlyerSink @Inject constructor() : AppsFlyerSink` có ba hàm `= Unit`. `di/AnalyticsModule.kt` gắn `NoAppsFlyerSink`.
- Giữ nguyên `AppsFlyerTracker`, `AppsFlyerStartup`, `AppsFlyerConfig`, `AppsFlyerSettings` (11 khóa), `APPSFLYER_DEV_KEY` trong `app/build.gradle.kts`, và `core/analytics/src/main/AndroidManifest.xml`. Các dòng `remove` trong file cuối giờ chỉ sinh cảnh báo "no other declaration present", không hại; giữ để đồng bộ với dự án mẫu.

**Bước 6. Kịch bản máy.** `git mv` file T-024 sang tên T-002 rồi viết lại nội dung bằng công cụ sửa tệp (không cần lệnh xóa). Nội dung:

```text
ticket: T-002
criterion: Mở app mới cài thì không có hộp thoại đồng ý quảng cáo, app qua màn loading tới màn chính
timeout: 180
# No "consent decline" here on purpose: that step would close a consent form and hide the failure. The two rotations
# give a late form time to show over the start screen (it was gathered asynchronously before ADR-1006). The fake
# Firebase config can time out once and stop loading with a retry button.
fresh
wait id=sample_screen | id=loading_retry 60
tap_if id=loading_retry
wait id=sample_screen 60
device rotate landscape
device rotate portrait
expect id=sample_screen
expect_no text="Do not consent" | text="Không đồng ý" | desc="Do not consent" | desc="Không đồng ý"
expect_no id=loading_screen
shot main
```

Đã tìm mọi chỗ dẫn T-024 (`git grep -n 'T-024'`): chỉ ticket này dẫn tên file. Các chỗ khác (chú thích trong `:core:ads`, `StagingRemoteValuesModule`, test, ADR-0018, ADR-0029) nói tới plan T-024 của dự án mẫu, giữ nguyên. `scripts/tests/run.sh` chạy `check` trên mọi file trong `deviceScenarios/`, không gọi tên file.

**Quay lui.** Revert PR của task là đủ: không có dữ liệu trên máy phải chuyển đổi, không có khóa Remote Config nào đổi. Revert thì hộp thoại đồng ý, SDK quảng cáo và AppsFlyer trở lại, trái ADR-1006, nên chỉ dùng khi app hỏng và chưa sửa được ngay.

Khi gỡ một provider làm app dừng:

- Lộ trước merge: dừng task, không merge.
- Lộ sau merge, nhánh chính đỏ (`main-broken`): revert cả PR theo `docs/auto-run.md`, mục 3, Khi nhánh chính đỏ vì task của phiên, rồi làm tiếp T-007, vì T-007 không phụ thuộc task này.
- Lộ ở `device-session` cuối phiên hay trên máy thật, nhánh chính vẫn xanh: theo `docs/auto-run.md`, mục 4, ý 1: không phát staging, soạn phản hồi mức `chan`; phiên không tự revert, người quyết định.
- Mọi trường hợp: revert cả PR thì được. Không trả riêng provider đó trong PR sửa hay lần làm lại khi ADR-1006 chưa sửa.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `app/src/main/kotlin/com/vglstudio/tuthanh/TemplateApplication.kt` | Bước 1 |
| Sửa | `app/src/main/kotlin/com/vglstudio/tuthanh/MainActivity.kt` | Bước 1 |
| Sửa | `app/src/main/kotlin/com/vglstudio/tuthanh/di/AdFreeModule.kt` | Bước 1 |
| Sửa | `feature/sample/src/main/kotlin/com/vglstudio/tuthanh/feature/sample/SampleScreen.kt` | Bước 1, bỏ `PrivacyOptionsButton` |
| Sửa | `app/src/main/AndroidManifest.xml` | Bước 3 |
| Tạo | `app/src/main/res/xml/backup_rules.xml` | Bước 4 |
| Tạo | `app/src/main/res/xml/data_extraction_rules.xml` | Bước 4 |
| Sửa | `gradle/libs.versions.toml` | Bước 5, xóa hai dòng `appsflyer` |
| Sửa | `core/analytics/build.gradle.kts` | Bước 5, xóa một dòng, khai báo input cho task `Test` |
| Sửa | `core/analytics/src/main/kotlin/com/vglstudio/tuthanh/core/analytics/AppsFlyerSink.kt` | Bước 5 |
| Sửa | `core/analytics/src/main/kotlin/com/vglstudio/tuthanh/core/analytics/di/AnalyticsModule.kt` | Bước 5 |
| Sửa | `core/analytics/src/test/kotlin/com/vglstudio/tuthanh/core/analytics/AppsFlyerSdkUseTest.kt` | Mục 3.5 |
| Sửa | `app/src/test/kotlin/com/vglstudio/tuthanh/MergedManifestTest.kt` | Mục 3.5 và test mới ở mục 4 |
| Sửa | `app/src/test/kotlin/com/vglstudio/tuthanh/di/AdFreeModuleTest.kt` | Mục 3.5 |
| Tạo | `app/src/test/kotlin/com/vglstudio/tuthanh/AppShellNoAdsSourceTest.kt` | Test quét mã nguồn, mục 4 |
| Tạo | `app/src/test/kotlin/com/vglstudio/tuthanh/AppShellAdsNotStartedTest.kt` | Test dựng `MainActivity`, mục 4 |
| Tạo | `app/src/test/kotlin/com/vglstudio/tuthanh/BackupRulesTest.kt` | Test đọc hai file XML, mục 4 |
| Sửa | `app/src/androidTest/kotlin/com/vglstudio/tuthanh/AppLaunchTest.kt` | Chỉ sửa KDoc: bỏ câu nói bản staging mới cài hiện hộp thoại đồng ý. Không đổi câu khẳng định |
| Xóa | `app/src/deviceScenarios/T-024-mo-app-tu-choi-dong-y.txt` | Bước 6, bằng `git mv` |
| Tạo | `app/src/deviceScenarios/T-002-mo-app-khong-hop-thoai-dong-y.txt` | Bước 6 |

Không sửa: `.github/`, `scripts/` (gồm `check.sh`, `release.sh`), `build-logic/`, `:core:ads`, `:feature:loading`, `app/build.gradle.kts`, `app/src/staging/`.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có.
- Quảng cáo: không thêm vị trí. Vỏ app ngừng khởi động SDK và ngừng hỏi đồng ý (ADR-1006, mục 1). Ad gallery ở staging giữ nguyên code, nhưng không hiện quảng cáo vì SDK không được khởi động và `adFree = true`; đây là chủ ý, không phải lỗi phải sửa.
- Sự kiện phân tích: không thêm, không đổi sự kiện nào. Firebase Analytics ngừng thu mã quảng cáo; AppsFlyer không còn.
- File R2: Không chạm.
- **Quyền truy cập:** Không thêm. Plan chỉ gỡ bốn quyền mã quảng cáo khỏi manifest gộp; không thêm: `AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, và bảy quyền thư viện đã mang vào từ trước, vẫn còn trong manifest gộp: `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `VIBRATE`, `WAKE_LOCK`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- **Thư viện và SDK:** Không thêm. Gỡ thư viện AppsFlyer (bản 6.18.1) khỏi `gradle/libs.versions.toml` và `:core:analytics`.

### 3.4. Phương án dự phòng

Không có. Phần chưa chắc về kỹ thuật (gộp manifest, dựng `MainActivity` với Hilt thật trên Robolectric) đã chạy thử, mục 4.1.

### 3.5. Hành vi đã có bị đổi

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| App không bao giờ ở trạng thái không quảng cáo | `AdFreeModule` trả `adFree = true` (bước 1) | `AdFreeModuleTest.default_neverAdFree` | Viết lại thành `always_adFree`: `assertTrue(AdFreeModule.adFreeStatus().adFree.value)` và `assertSame(AdFreeModule.adFreeStatus(), AdFreeModule.adFreeStatus())`. Đối chứng trong cùng test: `assertFalse(AdFreeStatus.NONE.adFree.value)` |
| Manifest gộp có bốn quyền mã quảng cáo | Gỡ bốn quyền (bước 3) | `MergedManifestTest.mergedManifest_permissionsAreExactlyTheAllowedSet` | Giữ `assertEquals(expected, names("uses-permission").sorted())`; `expected` là đúng bảy quyền ở bảng của bước 3 |
| `queries` có 16 gói, 9 hành động | 14 gói, 8 hành động (bước 3, bước 5) | `MergedManifestTest.mergedManifest_queriesAreExactlyTheAllowedSet` | `assertEquals(14, expectedPackages.size)`; bỏ `com.instagram.android`, `com.facebook.lite` và chú thích về AppsFlyer; bỏ `com.appsflyer.referrer.INSTALL_PROVIDER`. Giữ hai câu `assertEquals` trên tập gói và tập hành động |
| Đúng một file import SDK AppsFlyer | Không file nào (bước 5) | `AppsFlyerSdkUseTest.onlyAppsFlyerSink_importsTheSdk` | Đổi tên thành `noFile_importsTheSdk`: `assertEquals(emptyList<String>(), importing.map { it.name })`. Giữ câu đối chứng thấy được mã nguồn của module |
| `AppsFlyerLibSink` bật TCF trước `init`, không đặt mã người dùng | Lớp này không còn (bước 5) | `AppsFlyerSdkUseTest.sink_noUserIdNoDebugLog_tcfBeforeInit` | ADR-1006, mục 9, cho bỏ. Viết lại tại chỗ thành `noBuildFile_declaresTheSdk`: quét mọi `*.gradle.kts` (bỏ các thư mục `SKIPPED_DIRS`) và `gradle/libs.versions.toml`, không file nào khớp `Regex("com\\.appsflyer:\|libs\\.appsflyer\|group = \"com\\.appsflyer\"")`. Đối chứng: tập file quét có `core/analytics/build.gradle.kts` và `libs.versions.toml`, và biểu thức khớp chuỗi `implementation(libs.appsflyer)` |
| Vỏ app gọi `ads.start`, `ads.gatherConsent`, `appsFlyer.prepare` | Không gọi (bước 1) | Không có test JVM nào; `AppLaunchTest` chỉ kiểm tới được màn chính | Giữ `AppLaunchTest`; test mới ở mục 4 |
| `SampleScreen` có nút mở lại hộp thoại đồng ý | Không có nút (bước 1) | Không có: test của `:feature:sample` không có `AdsController` nên nút không vẽ gì | Giữ mọi test và ảnh chuẩn |

Đã chạy thử (mục 4.1): áp code mà chưa sửa test thì đúng năm test ở bảng trên đỏ, không test nào khác của `:app`, `:core:analytics`, `:feature:sample` đỏ; sửa xong thì cả `scripts/check.sh` qua. Khi làm task mà có test khác đỏ thì sửa code theo `docs/auto-run.md`, bước 5, không nới test; chỉ dừng khi muốn xanh phải đổi câu khẳng định của test đó.

Giữ nguyên: `noAdRevenueApi`, `hasNoAppsFlyerStorePermissions`, `hasNoAppsFlyerStartupComponent`, `keepsBackupOff`, `keepsVibratePermission`, `containsActivityOfEveryNetwork`, `ProductionPropertiesTest`, `AppsFlyerStagingKeyTest`, `RemoteConfigKeysTest`, `AppsFlyerTrackerTest`. KDoc của `MergedManifestTest` và `AppsFlyerSdkUseTest` sửa cho khớp ADR-1006.

`scripts/existing-tests.py` liệt kê thêm nhiều test của `:core:ads` và ad gallery chỉ vì plan nhắc từ `start` và `adFreeStatus`. Chúng không chạy code bị sửa: test của `:core:ads` tự dựng `AdsController` với bản giả, và plan không sửa `:core:ads` hay `app/src/staging`. `SampleScreenTest` có trong danh sách vì plan sửa `SampleScreen`; mọi câu đo vị trí giữ nguyên, vì nút bị bỏ vốn không vẽ gì trong test.

## 4. Kiểm thử

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| TC-1 | Unit test (quét mã nguồn) | `AppShellNoAdsSourceTest.appMain_neverStartsAdsNorAsksConsent`: bỏ chú thích khỏi mọi file `.kt` của `app/src/main`, rồi không file nào khớp `\bgatherConsent\s*\(`, `\bshowPrivacyOptionsForm\s*\(`, `\bads\s*\.\s*start\s*\(`, `\bAppActivityFilter\b`, `\bAppsFlyerStartup\b`, hay dòng import bắt đầu bằng `com.google.android.ump`, `com.google.android.gms.ads`. Đối chứng: tập file có `MainActivity.kt` và `TemplateApplication.kt` |
| TC-1, ngoại lệ staging | Unit test (quét mã nguồn) | `AppShellNoAdsSourceTest.onlyAdGallery_gathersConsent`: trong các thư mục `main`, `staging`, `production` của `app/src`, danh sách tên file khớp `\bgatherConsent\s*\(` bằng đúng `listOf("AdGalleryActivity.kt")` |
| TC-1, nút quyền riêng tư | Unit test (quét mã nguồn) | `AppShellNoAdsSourceTest.noScreenOfTheApp_hasThePrivacyOptionsEntry`: trong `app/src/main` và `feature/*/src/main`, không file nào có `import com.vglstudio.tuthanh.core.ads.PrivacyOptionsButton` hay `...PrivacyOptionsEntry`. Đối chứng: tập file có `SampleScreen.kt` |
| TC-2 | Unit test | `AdFreeModuleTest.always_adFree` (mục 3.5) |
| TC-3, phần của vỏ app | Robolectric, `@Config(application = TemplateApplication::class)` | `AppShellAdsNotStartedTest.startupAd_isNullAtOnce`: dựng `MainActivity` bằng `Robolectric.buildActivity(...).create()`, gọi `activity.ads.awaitStartupAd()` trong một coroutine ở `Dispatchers.Main.immediate`, không chạy đồng hồ. Có câu trả lời ngay (`assertEquals(1, answers)`), giá trị `null`, `canRequestAds.value` là `false` |
| TC-3, phần của màn loading | Unit test có sẵn | `LoadingViewModelTest.noStartupAd_finishesAtTwoSecondsAsBefore` giữ nguyên |
| TC-4, provider | Unit test | `MergedManifestTest.mergedManifest_providersAreExactlyTheAllowedSet`: `assertEquals` giữa danh sách ba tên đã sắp xếp và `names("provider").sorted()` |
| TC-4, Unity | Unit test | `MergedManifestTest.mergedManifest_startupHasNoAdsSdkInitializer`: các `meta-data` con của `androidx.startup.InitializationProvider` không có `com.unity3d.services.core.configuration.AdsSdkInitializer`. Đối chứng: có `androidx.work.WorkManagerInitializer`. Không so cả danh sách, để thư viện AndroidX sau này không làm đỏ test |
| TC-4, quyền và `queries` | Unit test | Hai test sửa ở mục 3.5 |
| TC-5 | Unit test | `MergedManifestTest.mergedManifest_firebaseAdSignalsAreOff`: đọc `meta-data` là con trực tiếp của `application`, mỗi khóa trong bốn khóa có đúng một dòng và giá trị `"false"` |
| TC-6, manifest | Unit test | `MergedManifestTest.mergedManifest_backupRulesAreTheAppsOwn`: `dataExtractionRules` bằng `@xml/data_extraction_rules`, `fullBackupContent` bằng `@xml/backup_rules`. `keepsBackupOff` giữ nguyên |
| TC-6, nội dung | Unit test | `BackupRulesTest.fullBackup_excludesEveryDomain` và `BackupRulesTest.dataExtraction_excludesEveryDomainInBothSections`: đọc file XML trong `src/main/res/xml/`; với `full-backup-content`, `cloud-backup` và `device-transfer`, tập `domain` của các `exclude` có `path="."` bằng đúng chín vùng ở bước 4; không có thẻ `include` nào |
| TC-7 | Unit test | `AppsFlyerSdkUseTest.noFile_importsTheSdk`, `noBuildFile_declaresTheSdk` (mục 3.5), `noAdRevenueApi` |
| TC-8 | Kiểm tra thủ công (emulator: `app/src/deviceScenarios/T-002-mo-app-khong-hop-thoai-dong-y.txt`) | Kịch bản ở bước 6; `device-session` cuối phiên chạy |
| App tới được màn chính | Test trên emulator có sẵn, sau merge | `AppLaunchTest.appStarts_andReachesStartScreen`, job `ui-test` của `main-guard` |
| Không dừng khi mở bản release, không có kết nối tới mạng quảng cáo | Kiểm tra thủ công (máy thật: khác, cần bản staging đã rút gọn và công cụ xem lưu lượng mạng) | Cài bản staging mới, mở app, tới màn chính; xem log bằng `adb logcat -v threadtime`, không có dòng `Ads started`; xem lưu lượng không có tên miền `googleads`, `doubleclick`, `applovin`, `unity3d`, `is.com`, `mtgglobals`. Phiên không làm được việc này, nên đưa nó vào mục Cần người kiểm tra của báo cáo phiên, một dòng `- [ ]` |

Bằng chứng đỏ trước khi viết code: trên code hiện tại, manifest gộp có bảy provider, 11 quyền, 16 gói, luật sao lưu của AppsFlyer và chưa có bốn khóa Firebase (đo ở mục 4.1), nên các test manifest đỏ đúng lý do. Hai file XML chưa có nên `BackupRulesTest` đỏ. `AppShellAdsNotStartedTest` đã chạy trên code cũ: đỏ với `expected:<1> but was:<0>` ở `assertEquals(1, answers)`, vì `awaitStartupAd()` còn chờ khi SDK đã được khởi động; áp plan thì xanh.

**Giới hạn của `AppShellNoAdsSourceTest`:** test đọc cả `app/src/production`, mà biến thể staging không biên dịch thư mục này, nên sửa riêng ở đó thì Gradle trên máy dev có thể báo `UP-TO-DATE` và không chạy lại test. Không khai báo thêm input vì T-001 sửa `app/build.gradle.kts`. CI chạy sạch nên vẫn bắt được; trên máy dev thì chạy test với `--rerun`.

`AppShellAdsNotStartedTest` không cho activity hiện lên (`create()`, không `visible()`), nên không dựng màn loading và không gọi mạng.

**Ngoại lệ viết test trước:** kịch bản máy T-002 (chạy ở `device-session` cuối phiên, không thất bại trước được; `scripts/device-scenario.py check` kiểm cú pháp) và phần sửa KDoc của `AppLaunchTest`.

### 4.1. Chạy thử

- **Đã chạy thử:** ngày 2027-01-02, trên một bản sao tạm của commit `f7bd35a`, không commit: áp các bước 1, 3, 4, 5 và viết tạm `AppShellAdsNotStartedTest`.
- **Lệnh:** `./gradlew :app:processStagingDebugMainManifest`; rồi `./gradlew :core:analytics:testDebugUnitTest :app:testStagingDebugUnitTest --tests '*AppShellAdsNotStartedTest' --tests '*MergedManifestTest' --tests '*ProductionPropertiesTest' --tests '*AdFreeModuleTest' --tests '*AppsFlyerStagingKeyTest' --tests '*RemoteConfigKeysTest' --continue`; và `python3 scripts/device-scenario.py check` trên kịch bản của bước 6.
- **Kết quả:**
  - Manifest gộp đúng các danh sách ở bảng của bước 3. Lần đầu có `tools:replace` thì AGP cảnh báo không có khai báo nào để thay; bỏ đi thì vẫn build qua.
  - Trước thay đổi, đọc từ manifest gộp đã build sẵn ở nhánh chính: 7 provider, 11 quyền, 16 gói, 9 hành động.
  - `AppShellAdsNotStartedTest` xanh: `MainActivity` dựng được với Hilt và Firebase thật trên Robolectric, `awaitStartupAd()` trả `null` ngay.
  - Đúng năm test có sẵn đỏ, trùng năm test phải đổi ở mục 3.5: hai của `AppsFlyerSdkUseTest`, hai của `MergedManifestTest`, một của `AdFreeModuleTest`. `ProductionPropertiesTest`, `AppsFlyerStagingKeyTest`, `RemoteConfigKeysTest` xanh.
  - `device-scenario.py check` trả 0.
  - `AppShellAdsNotStartedTest` trên code cũ: đỏ, `expected:<1> but was:<0>` ở `assertEquals(1, answers)`.
  - Manifest gộp `productionRelease`: đúng ba provider, bảy quyền (quyền `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` mang mã ứng dụng của bản production), luật sao lưu là của `:app`, không có ad gallery.
  - `lintStagingDebug`: không có `tools:ignore="MissingClass"` thì báo 5 lỗi, có thì qua. `assembleStagingRelease` (R8) qua.
  - Input của task `Test` ở `:core:analytics` (bước 5): chưa khai báo thì thêm `// implementation(libs.appsflyer)` vào `feature/sample/build.gradle.kts` xong, task vẫn `UP-TO-DATE` và lệnh báo thành công. Có khai báo thì task chạy lại và `noBuildFile_declaresTheSdk` đỏ. Bỏ dòng đó thì xanh lại, chạy lần nữa thì `UP-TO-DATE`. Chạy cùng `:app:assembleStagingDebug` không có lỗi phụ thuộc ngầm giữa các task.
  - Lần chạy trọn sau cùng, bản thử có đủ code bước 1 tới 6 và mọi test mới trừ bốn test mới của `MergedManifestTest`, năm test cũ chưa sửa: `./gradlew --continue :app:testStagingDebugUnitTest :core:analytics:testDebugUnitTest :feature:sample:testDebugUnitTest`. Chỉ đúng năm test trên đỏ (3 trên 177 test của `:app`, 2 trên 45 test của `:core:analytics`); `:feature:sample` xanh.
  - Sửa năm test theo mục 3.5, thêm bốn test còn lại, rồi chạy trọn `scripts/check.sh` trên macOS: qua, mã thoát 0, khoảng 9 phút. 2528 test JVM không lỗi, 102 ảnh chuẩn không ảnh nào đổi, ktlint, lint và build staging qua. Nhánh "repo không có AppsFlyer" của `scripts/tests/run.sh` qua.
- **Chưa chạy thử:** kịch bản trên emulator, và mở bản staging đã rút gọn trên máy (dòng cuối của bảng mục 4, vẫn phải làm). `pr-check` build bản release vì PR đổi thư viện.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** 1 (quảng cáo: ngừng khởi động SDK), 4 (dữ liệu gửi ra khỏi máy: tắt tín hiệu quảng cáo, bỏ AppsFlyer), 5 (hộp thoại đồng ý, thứ tự khởi tạo SDK), 7 (`:core:analytics`, `gradle/libs.versions.toml`). Ghi thêm `sdk` vì gỡ một SDK.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Ba module: `:app`, `:core:analytics`, `:feature:sample` |
| B. Độ rõ của yêu cầu | 0 | ADR-1006 và ADR-1003 đã quyết, kèm bảng test |
| C. Khả năng kiểm chứng tự động | 1 | Phần lớn có test; việc gỡ provider có làm dừng app không và lưu lượng mạng phải xem trên emulator và máy |
| D. Ảnh hưởng chéo | 2 | T-020 sửa cùng `AppLaunchTest` và thư mục kịch bản máy; `libs.versions.toml` là file chung |
| E. Độ mới của kỹ thuật | 1 | `tools:node="remove"` đã có trong dự án; test dựng `MainActivity` với Hilt thật là biến thể mới, đã chạy thử |
| **Tổng** | 7 | **Mức: Cao** (chạm điểm chặn) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `gradle/libs.versions.toml`, `:core:analytics`, manifest của `:app`.
- Nơi khác đọc `gradle/libs.versions.toml`, không bị ảnh hưởng vì plan chỉ xóa hai dòng `appsflyer` mà không nơi nào trong số này dùng:
  - `.github/workflows/pr-check.yml`: chỉ dùng đường dẫn file để quyết định có build bản release hay không.
  - `build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt`: chỉ nhắc tên file trong chú thích.
  - `build-logic/settings.gradle.kts`: nạp cả file làm danh mục thư viện; `build-logic` không dùng `libs.appsflyer`.
  - `scripts/cloud-env-check.sh`: đọc phiên bản nền tảng, không đọc dòng `appsflyer`.
- Task khác trong sprint có thể xung đột, kể cả khi code song song ở worktree khác:

| Task | File có thể đụng | Cách tránh |
| --- | --- | --- |
| T-001 (module và cờ) | Không đụng file đã biết. T-001 sửa `app/build.gradle.kts`, `settings.gradle.kts`, `:core:config`, `StagingFeatureFlagsModule`; plan này không sửa các file đó | Giữ nguyên `APPSFLYER_DEV_KEY` và phần kiểm production. T-001 thêm dòng vào `libs.versions.toml` thì không đặt cạnh hai dòng `appsflyer`. Module mới của T-001 không mang provider, quyền hay `queries`, nên danh sách của `MergedManifestTest` không đổi |
| T-007 (designsystem) | `feature/sample`: plan này sửa `SampleScreen.kt`; T-007 có thể ghi lại ảnh chuẩn của màn mẫu và loading vì đổi `PrimaryButton`, `ProgressBar` | Plan này không ghi lại ảnh nào. T-007 chỉ đổi ảnh, không sửa `SampleScreen.kt`. Nếu T-007 phải sửa `SampleScreen.kt` thì phần sửa ở `ReadyContent`, xa dòng bị xóa |
| T-020 (khung tab) | `AppNavHost`, `AppLaunchTest`, `app/src/deviceScenarios/` | T-020 làm sau. Khi màn đầu không còn là `sample_screen`, T-020 sửa kịch bản T-002 theo `testTag` mới |

- Đề xuất thứ tự chạy: trước T-020. T-001 merge trước hay sau đều được; PR nào merge sau thì cập nhật nhánh và chạy lại `scripts/check.sh`. T-007 chạy sau task này, theo mục 6 của plan T-007.
- Test mới quét mã nguồn theo ký hiệu đã bỏ chú thích, nên task khác nhắc tên hàm trong KDoc không làm đỏ test.
- Đề xuất về dự án mẫu (`docs/ops/from-app.md`), không làm trong task này: chế độ "app không quảng cáo" chính thức (ADR-1006, mục 7), và chú thích trong `scripts/device-scenario.py` nói `MainActivity` luôn gọi `gatherConsent`.

## 7. Điều kiện dừng riêng

- Manifest gộp có provider, quyền hay `queries` ngoài danh sách ở bước 3 thì dừng, không thêm vào danh sách của test.
- App dừng khi mở vì thiếu một provider đã gỡ: lộ trước merge thì dừng task; lộ sau merge (`main-broken`) thì revert theo `docs/auto-run.md` rồi làm tiếp T-007; lộ ở `device-session` cuối phiên hay trên máy thật khi nhánh chính vẫn xanh thì không phát staging, soạn phản hồi mức `chan`, phiên không tự revert (mục 3.1, Quay lui). Revert cả PR thì được; không trả riêng provider đó trong PR sửa hay lần làm lại khi ADR-1006, mục 3, chưa sửa.
- Ảnh chuẩn của bất kỳ màn nào lệch, nghĩa là `verifyRoborazzi...` đỏ với ảnh đã có trong repo, thì dừng.
- Phải sửa `:core:ads` hay `:feature:loading` để màn loading không treo thì dừng: trái ADR-1006, mục 1.

## 8. Câu hỏi cho người duyệt

Phiên chính đồng ý đề xuất của cả ba câu. Không còn câu nào chờ trả lời.

1. Giữ `AdsHost` và `FullScreenAdHost` trong `MainActivity`? Đề xuất: giữ. Chúng không khởi động gì, và popup mất mạng đang đọc `fullScreenAdShowing` từ `AdsController`.
2. Viết lại `sink_noUserIdNoDebugLog_tcfBeforeInit` thành test chặn khai báo thư viện, thay vì bỏ như ADR-1006, mục 9? Đề xuất: viết lại. Ý của ADR không đổi, và test mới chặn thư viện quay lại khi đồng bộ từ dự án mẫu.
3. Chuyển dữ liệu từ Android sang iPhone (Android 16 QPR2 trở lên): khai báo `<cross-platform-transfer>` đòi mã của app iOS, mà app này chưa có bản iOS. Đề xuất: chưa khai báo, chỉ giữ `allowBackup="false"` và hai phần ở bước 4. Tài liệu Android nói thiếu phần của một kiểu chuyển thì kiểu đó được bật, nhưng chưa kiểm được điều này có áp dụng khi không có app iOS hay không. Chỉ phiên đăng nhập nằm ở `noBackupFilesDir` (ADR-1003) nên không bị chuyển; dữ liệu khác của app không có bảo vệ này. **Việc theo dõi, không chặn plan:** kiểm lại kiểu chuyển này khi app có bản iOS, hoặc khi tài liệu Android nói rõ trường hợp không có app iOS.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập bằng agent `reviewer` ngữ cảnh mới: lần đầu 1 chặn (lint `MissingClass`), 2 nên sửa, đều đã sửa; các lần rà phần đổi và rà cả danh sách chạy đều 0 chặn, lần cuối không còn điểm nên sửa. Plan chạm quảng cáo, dữ liệu và hộp thoại đồng ý: báo dev trước khi duyệt, không chờ trả lời (ADR-1008, mục 5). Phiên chính đã báo dev trong phiên ngày 2027-01-02 về việc ngừng SDK quảng cáo và hộp thoại đồng ý, gỡ AppsFlyer, chặn sao lưu.

## 10. Nhật ký thực hiện

### RUN-20270102-01, phiên bản plan 1

- **Kết quả:** đã merge (e845e27)
- **Nhánh, PR:** `claude/T-002-vo-app-khong-quang-cao`, PR #9
- **Đã làm:** vỏ app không khởi động SDK quảng cáo và không hỏi đồng ý; gỡ AppsFlyer; gỡ bốn provider quảng cáo; chặn sao lưu; tắt bốn khóa quảng cáo của Firebase
- **Test viết trước:** 15 test đỏ đúng lý do ở 31bf6e9, trước khi viết code (6781180)
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2534 test, 102 ảnh không đổi, `:app:assembleStagingRelease` qua
- **Đối chứng của bước 5 (input của task `Test` ở `:core:analytics`):** thêm `// implementation(libs.appsflyer)` vào `feature/sample/build.gradle.kts` thì task chạy lại và `noBuildFile_declaresTheSdk` đỏ. Ba đột biến thêm ngoài plan (bỏ dòng `remove` của Unity, đặt một khóa Firebase thành `true`, bỏ một vùng trong `device-transfer`) đều đỏ đúng test
- **Lệch so với plan:** không lệch về hành vi. `AppShellNoAdsSourceTest` giữ nguyên chuỗi ký tự khi bỏ chú thích, để `//` trong URL không che code phía sau. Năm câu khẳng định cũ viết lại đúng mục 3.5 (ADR-0031): `always_adFree`, `permissionsAreExactlyTheAllowedSet`, `queriesAreExactlyTheAllowedSet`, `noFile_importsTheSdk`, `noBuildFile_declaresTheSdk`
- **Việc còn lại:** câu về hộp thoại đồng ý quảng cáo trong `CLAUDE.md` không còn đúng, sửa ở PR tài liệu riêng
- **Cần người xem:** mở bản staging đã rút gọn trên máy thật (mục 4, dòng cuối của bảng)
