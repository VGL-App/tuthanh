---
ticket: T-001
title: Khung module và cờ tính năng
status: done
version: 1
risk_score:
risk_level: high
token_estimate: 5M
blocking_points: [core, build]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-001: KHUNG MODULE VÀ CỜ TÍNH NĂNG

## 1. Tóm tắt

Thêm sáu module chưa có code, khai sẵn phụ thuộc giữa chúng, và hai cờ `feature_path_enabled`, `feature_lesson_enabled` (mặc định tắt, staging bật). Một unit test đọc classpath chạy thật của từng biến thể, nên cổng chất lượng báo đỏ khi `:core:api-fake` lọt vào production, kể cả khi đi vòng qua module khác. Toàn bộ thay đổi đã chạy thử trên một bản sao của repo (mục 4.1).

## 2. Hiểu yêu cầu

Ticket không thực hiện kịch bản nào (`scenarios: []`). Tiêu chí lấy từ phạm vi và Định nghĩa hoàn thành của ticket:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| TC-1 | Sáu module có trong build, phụ thuộc đúng bảng của ticket, `checkModuleDependencies` qua | Module chỉ có `build.gradle.kts` và `consumer-rules.pro` rỗng, không có file Kotlin |
| TC-2 | Production không phụ thuộc `:core:api-fake`, có cách kiểm tự động | Tính cả phụ thuộc gián tiếp, ở `productionDebug` và `productionRelease`; chạy trong `scripts/check.sh` |
| TC-3 | Hai cờ tắt ở mặc định | Khóa đúng tên ở mục 8 của hai spec |
| TC-4 | Hai cờ bật ở staging | Thêm vào `StagingFeatureFlagsModule` |
| TC-5 | Danh sách khóa Remote Config khớp code | Sinh lại hai file bằng lệnh, không sửa tay |

Người dùng chưa thấy gì: chưa code nào đọc hai cờ (T-020 nối vào điều hướng).

Thiết kế tham chiếu: không có thiết kế riêng. Không ảnh chuẩn nào đổi.

ADR liên quan: ADR-1001 (mục 2), ADR-0001, ADR-0003, ADR-0046, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Làm theo thứ tự. Bước 1 và 2 vào commit test, bước 3 tới 6 vào commit code.

**Bước 1 (commit test). Ba file test** ở mục 4.

**Bước 2 (commit test). `app/build.gradle.kts` đưa danh sách module cho test.** Production không build trên CI, nên file build phân giải classpath chạy của bốn biến thể rồi truyền cho `ProductionModulesTest`. Phần này là khung của test: thiếu nó thì test đỏ vì thiếu dữ liệu chứ không phải vì thiếu module.

Thêm ba import. `import java.util.Properties` hiện là dòng đầu, đổi thành:

```kotlin
import java.util.Properties
import org.gradle.api.artifacts.component.ProjectComponentIdentifier
import org.gradle.api.artifacts.result.ResolvedComponentResult
import org.gradle.api.artifacts.result.ResolvedDependencyResult
```

Chèn khối sau ngay trước dòng `// Screenshot tests of the app shell, such as the network dialog over a screen (ADR-0020).`:

```kotlin
// ProductionModulesTest checks that :core:api-fake never reaches production (ADR-1001, section 2). Production is not
// built on CI, so the runtime classpath of each variant is resolved here, direct and transitive modules.
fun runtimeModules(variant: String): Provider<String> = configurations.named("${variant}RuntimeClasspath")
    .flatMap { it.incoming.resolutionResult.rootComponent }
    .map { root ->
        val seen = mutableSetOf<String>()
        fun visit(component: ResolvedComponentResult) {
            val id = component.id as? ProjectComponentIdentifier ?: return
            if (!seen.add(id.projectPath)) return
            component.dependencies.filterIsInstance<ResolvedDependencyResult>().forEach { visit(it.selected) }
        }
        visit(root)
        seen.sorted().joinToString(",")
    }
tasks.withType<Test>().configureEach {
    listOf("stagingDebug", "stagingRelease", "productionDebug", "productionRelease").forEach { variant ->
        val name = "runtimeModules.$variant"
        val modules = runtimeModules(variant)
        inputs.property(name, modules)
        doFirst { systemProperty(name, modules.get()) }
    }
}
```

`inputs.property` làm test chạy lại khi phụ thuộc đổi, không lấy kết quả cũ trong cache. Phân giải classpath không build production và không cần tham số `-P` nào: bước chặn production nằm ở task `preProduction...Build`, không chạy ở đây.

**Bước 3. Sáu module.** Mỗi module có `consumer-rules.pro` rỗng (0 byte, như các module sẵn có) và `build.gradle.kts` dưới đây. Không tạo `src/`: `configureKotlinAndroid` chỉ cho task test rỗng đi qua khi module chưa có `src/test`, nên đừng thêm `.gitkeep` ở đó.

`core/api/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vglstudio.tuthanh.core.api"
}

dependencies {
    implementation(project(":core:assets"))
    implementation(project(":core:logging"))

    implementation(libs.kotlinx.serialization.json)
}
```

`core/api-fake/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.hilt)
}

android {
    namespace = "com.vglstudio.tuthanh.core.api.fake"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:assets"))
    implementation(project(":core:network"))

    testImplementation(project(":core:logging"))
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
}
```

`core/audio/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.hilt)
}

android {
    namespace = "com.vglstudio.tuthanh.core.audio"
}

dependencies {
    implementation(project(":core:logging"))

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
}
```

`core/exercise/build.gradle.kts` (phần Roborazzi theo `core/designsystem/build.gradle.kts`, vì T-012 trở đi chụp ảnh màn ở module này):

```kotlin
import io.github.takahirom.roborazzi.RoborazziExtension

plugins {
    alias(libs.plugins.template.android.library)
    alias(libs.plugins.template.android.compose)
    alias(libs.plugins.template.hilt)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.vglstudio.tuthanh.core.exercise"
}

// The question frame and the exercise types are checked by screenshot tests, like feature screens (ADR-0020).
extensions.configure<RoborazziExtension> {
    outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:assets"))
    implementation(project(":core:audio"))
    implementation(project(":core:data"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:logging"))

    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
}
```

`feature/path/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.template.android.feature)
}

android {
    namespace = "com.vglstudio.tuthanh.feature.path"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:network"))
}
```

`feature/lesson/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.template.android.feature)
}

android {
    namespace = "com.vglstudio.tuthanh.feature.lesson"
}

dependencies {
    implementation(project(":core:api"))
    implementation(project(":core:audio"))
    implementation(project(":core:exercise"))
    implementation(project(":core:network"))
}
```

Phụ thuộc `implementation` giữa các module đúng bảng của ticket. Các dòng `testImplementation` chỉ dùng cho test, không vào app: ba thư viện Robolectric theo mẫu `core/network/build.gradle.kts`, và `:core:logging` ở `:core:api-fake`, để test của các ticket sau không phải sửa file build. Plugin `template.android.feature` đã tự thêm `:core:designsystem`, `config`, `analytics`, `ads`, `assets`, `logging` cho hai feature, nên không ghi lại.

**Bước 4. Khai module vào build.**

`settings.gradle.kts`: ngay sau `include(":core:network")` thêm bốn dòng:

```kotlin
include(":core:api")
include(":core:api-fake")
include(":core:audio")
include(":core:exercise")
```

Ngay sau `include(":feature:loading")` thêm:

```kotlin
include(":feature:path")
include(":feature:lesson")
```

`app/build.gradle.kts`, khối `dependencies`: ngay sau `implementation(project(":core:network"))` thêm:

```kotlin
    implementation(project(":core:api"))
    // The fake server and its sample content, never in production (ADR-1001; checked by ProductionModulesTest).
    stagingImplementation(project(":core:api-fake"))
```

Ngay sau `implementation(project(":feature:loading"))` thêm:

```kotlin
    implementation(project(":feature:path"))
    implementation(project(":feature:lesson"))
```

`:app` không khai `:core:audio`, `:core:exercise`, theo bảng của ticket: chúng vào app qua `:feature:lesson`.

**Bước 5. Hai cờ.**

`FeatureFlag.kt`, sau dòng `LOADING(...)`, trước dòng `;`:

```kotlin
    PATH("feature_path_enabled", "Shows the Learn tab with the learning path and the unit skip test."),
    LESSON("feature_lesson_enabled", "Lets learners open and take a lesson from the learning path."),
```

`StagingFeatureFlagsModule.kt`, sau hàm `loading()`:

```kotlin

    @Provides
    @IntoSet
    @LocallyEnabledFlags
    fun path(): FeatureFlag = FeatureFlag.PATH

    @Provides
    @IntoSet
    @LocallyEnabledFlags
    fun lesson(): FeatureFlag = FeatureFlag.LESSON
```

**Bước 6. Sinh lại danh sách khóa:** `./gradlew :app:testStagingDebugUnitTest -PremoteConfigKeys.update=true`. Mỗi file chỉ được thêm hai khóa mới: `docs/remote-config-keys.md` thêm 2 dòng, `docs/remote-config-template.json` thêm 10 dòng, không dòng nào bị xóa.

**Quay lui.** Revert PR của task là đủ khi chưa ticket nào dùng module: không có dữ liệu trên máy, không có giá trị nào trên Firebase phải đổi. Khi T-003 hay T-006 đã merge thì không revert; sửa tiếp bằng PR mới.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `app/src/test/kotlin/com/vglstudio/tuthanh/ProductionModulesTest.kt` | Bước 1, commit test |
| Tạo | `app/src/testStaging/kotlin/com/vglstudio/tuthanh/di/StagingFeatureFlagsModuleTest.kt` | Bước 1, commit test |
| Sửa | `core/config/src/test/kotlin/com/vglstudio/tuthanh/core/config/DefaultFeatureFlagsTest.kt` | Bước 1, commit test: thêm một test |
| Sửa | `app/build.gradle.kts` | Bước 2 (commit test) và bước 4 (commit code) |
| Sửa | `settings.gradle.kts` | Bước 4 |
| Tạo | `core/api/build.gradle.kts` | Bước 3 |
| Tạo | `core/api/consumer-rules.pro` | Rỗng |
| Tạo | `core/api-fake/build.gradle.kts` | Bước 3 |
| Tạo | `core/api-fake/consumer-rules.pro` | Rỗng |
| Tạo | `core/audio/build.gradle.kts` | Bước 3 |
| Tạo | `core/audio/consumer-rules.pro` | Rỗng |
| Tạo | `core/exercise/build.gradle.kts` | Bước 3 |
| Tạo | `core/exercise/consumer-rules.pro` | Rỗng |
| Tạo | `feature/path/build.gradle.kts` | Bước 3 |
| Tạo | `feature/path/consumer-rules.pro` | Rỗng |
| Tạo | `feature/lesson/build.gradle.kts` | Bước 3 |
| Tạo | `feature/lesson/consumer-rules.pro` | Rỗng |
| Sửa | `core/config/src/main/kotlin/com/vglstudio/tuthanh/core/config/FeatureFlag.kt` | Bước 5 |
| Sửa | `app/src/staging/kotlin/com/vglstudio/tuthanh/di/StagingFeatureFlagsModule.kt` | Bước 5 |
| Sửa | `docs/remote-config-keys.md` | Bước 6, sinh bằng lệnh |
| Sửa | `docs/remote-config-template.json` | Bước 6, sinh bằng lệnh |

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: `feature_path_enabled`, `feature_lesson_enabled`, mặc định tắt, staging bật sẵn. Chưa code nào đọc
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm thư viện mới, không sửa `gradle/libs.versions.toml`. `:core:api` dùng plugin `kotlin-serialization` và `kotlinx-serialization-json` đã có trong catalog; `:core:exercise` dùng plugin và ba thư viện test `roborazzi` đã có. Phụ thuộc chỉ cho test, cũng đã có trong catalog: `:core:api-fake` và `:core:audio` thêm `robolectric`, `androidx.test.core`, `androidx.test.ext.junit`; `:core:api-fake` thêm module `:core:logging`

### 3.4. Phương án dự phòng

Không có. Mọi bước đã chạy thử (mục 4.1).

### 3.5. Hành vi đã có bị đổi

Không có câu khẳng định nào phải đổi. Đã chạy `scripts/existing-tests.py`: nhóm "Cần xem trước" có 0 test, nhóm "Nên xem" có 9 test. Plan chỉ thêm hai dòng vào `FeatureFlag` và hai hàm vào `StagingFeatureFlagsModule`; `SAMPLE`, `LOADING` giữ nguyên.

| Hành vi cũ | Hành vi mới | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Mọi cờ tắt ở mặc định, khóa theo mẫu tên | Thêm hai cờ, cùng luật (bước 5) | `DefaultFeatureFlagsTest`: `everyFlag_isOffByDefault`, `withoutLocalOrRemoteValues_everyFlagIsOff`, `everyFlag_remoteKeyMatchesKeyAndDefault`, `everyFlagKey_followsNamingRule` | Giữ; tự duyệt cả hai cờ mới |
| Cờ `SAMPLE` theo giá trị cục bộ và từ xa | Không đổi | `DefaultFeatureFlagsTest`: `locallyEnabledFlag_isOn`, `locallyEnabledFlag_staysOnWhenRemoteSaysOff`, `remoteValueTrue_turnsFlagOn`, `remoteValueActivatedLater_reachesCollectors`; `SampleViewModelTest.whenFlagTurnsOnLater_thenScreenBecomesReady` | Giữ |
| Cờ `LOADING` | Không đổi | `LoadingRouteTest.finishFromBackgroundThread_navigatesOnMainThread`, `LoadingViewModelTest.awaitThrows_finishesWithoutAd` | Giữ |
| Hai file khóa khớp code | Thêm hai khóa (bước 6) | `RemoteConfigKeysTest`: `keysFile_matchesCode`, `templateFile_matchesCode`, `everyFeatureFlagAndPlacement_isListed` | Giữ; đỏ sau bước 5 cho tới khi chạy lệnh ở bước 6 |

## 4. Kiểm thử

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| TC-1, module có trong build | Unit test | `ProductionModulesTest.everyVariant_hasLessonModules`: cả bốn biến thể có `:core:api`, `:core:audio`, `:core:exercise`, `:feature:path`, `:feature:lesson` |
| TC-1, luật phụ thuộc | Task Gradle của cổng | `checkModuleDependencies` in `Module dependency rule OK.` |
| TC-1, phụ thuộc đúng bảng | Kiểm tra thủ công (người: đối chiếu hai bảng chữ) | Rà soát độc lập so `build.gradle.kts` của sáu module và khối `dependencies` của `:app` với bảng trong ticket |
| TC-2 | Unit test | `ProductionModulesTest.production_hasNoFakeApi`: `productionDebug`, `productionRelease` không có `:core:api-fake`; đối chứng trong test là danh sách có `:core:api` |
| TC-2, đối chứng | Unit test | `ProductionModulesTest.staging_hasFakeApi`: cùng cách tra tìm thấy `:core:api-fake` ở `stagingDebug`, `stagingRelease` |
| TC-3, tên khóa | Unit test | `DefaultFeatureFlagsTest.pathAndLessonFlags_useKeysOfSpec`: mỗi khóa có đúng một cờ |
| TC-3, mặc định tắt | Unit test có sẵn | `DefaultFeatureFlagsTest.everyFlag_isOffByDefault`, `withoutLocalOrRemoteValues_everyFlagIsOff` tự duyệt mọi cờ |
| TC-4 | Unit test | `StagingFeatureFlagsModuleTest.stagingTurnsOn_sampleLoadingPathAndLesson`: đúng bốn khóa, không thừa không thiếu |
| TC-4, cờ vào đúng tập | Unit test | `StagingFeatureFlagsModuleTest.everyProvider_isQualified`: mọi hàm `@Provides` có `@LocallyEnabledFlags`. Thiếu nó thì build vẫn qua mà cờ vẫn tắt |
| TC-5 | Unit test có sẵn | `RemoteConfigKeysTest.keysFile_matchesCode`, `templateFile_matchesCode` |

Không có giao diện nên không có screenshot test hay kịch bản máy.

`ProductionModulesTest.kt`:

```kotlin
package com.vglstudio.tuthanh

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The fake server and its sample content never reach users (ADR-1001, section 2): `:core:api-fake` is on the runtime
 * classpath of staging builds only. Production is not built on CI, so app/build.gradle.kts resolves the runtime
 * classpath of each variant, direct and transitive modules, and passes the module paths to this test.
 */
class ProductionModulesTest {
    private fun modules(variant: String): List<String> {
        val value = System.getProperty("runtimeModules.$variant")
        assertNotNull("app/build.gradle.kts passes no modules of $variant", value)
        return value.orEmpty().split(",")
    }

    @Test
    fun production_hasNoFakeApi() {
        listOf("productionDebug", "productionRelease").forEach { variant ->
            val modules = modules(variant)
            // Control: the list is the real classpath of the app.
            assertTrue("$variant: $modules", ":core:api" in modules)
            assertFalse("$variant: $modules", FAKE_API in modules)
        }
    }

    @Test
    fun staging_hasFakeApi() {
        // Control of the test above: the same lookup finds the module where it is expected.
        listOf("stagingDebug", "stagingRelease").forEach { variant ->
            val modules = modules(variant)
            assertTrue("$variant: $modules", FAKE_API in modules)
        }
    }

    @Test
    fun everyVariant_hasLessonModules() {
        listOf("stagingDebug", "stagingRelease", "productionDebug", "productionRelease").forEach { variant ->
            val modules = modules(variant)
            LESSON_MODULES.forEach { assertTrue("$it not in $variant: $modules", it in modules) }
        }
    }

    private companion object {
        const val FAKE_API = ":core:api-fake"
        val LESSON_MODULES = listOf(":core:api", ":core:audio", ":core:exercise", ":feature:path", ":feature:lesson")
    }
}
```

`StagingFeatureFlagsModuleTest.kt`. `LocallyEnabledFlags` có retention `BINARY` nên không đọc được bằng reflection; test thứ hai đọc mã nguồn:

```kotlin
package com.vglstudio.tuthanh.di

import com.vglstudio.tuthanh.core.config.FeatureFlag
import dagger.Provides
import dagger.multibindings.IntoSet
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The flags staging builds turn on without Remote Config (ADR-0003; section 8 of the path and lesson specs). */
class StagingFeatureFlagsModuleTest {
    private val providers = StagingFeatureFlagsModule::class.java.declaredMethods
        .filter { it.isAnnotationPresent(Provides::class.java) }

    @Test
    fun stagingTurnsOn_sampleLoadingPathAndLesson() {
        assertTrue(providers.toString(), providers.all { it.isAnnotationPresent(IntoSet::class.java) })
        val keys = providers.map { (it.invoke(StagingFeatureFlagsModule) as FeatureFlag).key }
        assertEquals(
            listOf(
                "feature_lesson_enabled",
                "feature_loading_enabled",
                "feature_path_enabled",
                "feature_sample_enabled",
            ),
            keys.sorted(),
        )
    }

    @Test
    fun everyProvider_isQualified() {
        // LocallyEnabledFlags is not kept at run time, so this reads the source. Without the qualifier Hilt builds
        // another set that nobody reads, and the flag silently stays off.
        val source = File("src/staging/kotlin/com/vglstudio/tuthanh/di/StagingFeatureFlagsModule.kt").readText()
        val qualified = Regex("@Provides\\s+@IntoSet\\s+@LocallyEnabledFlags\\s+fun ").findAll(source).count()
        // Control: providers were found.
        assertTrue(providers.isNotEmpty())
        assertEquals(providers.size, qualified)
    }
}
```

`DefaultFeatureFlagsTest.kt`, thêm ngay trước `everyFlagKey_followsNamingRule`:

```kotlin
    @Test
    fun pathAndLessonFlags_useKeysOfSpec() {
        val keys = FeatureFlag.entries.map { it.key }
        // Section 8 of the path and lesson specs; both off by default (everyFlag_isOffByDefault).
        listOf("feature_path_enabled", "feature_lesson_enabled").forEach { key ->
            assertEquals("$key in $keys", 1, keys.count { it == key })
        }
    }

```

**Kết quả mong đợi ở commit test** (đã thấy khi chạy thử): năm test mới đỏ ở câu khẳng định, không phải lỗi biên dịch.

| Test | Lý do đỏ đã thấy |
| --- | --- |
| `production_hasNoFakeApi` | Câu đối chứng: danh sách chưa có `:core:api` |
| `staging_hasFakeApi` | Danh sách chưa có `:core:api-fake` |
| `everyVariant_hasLessonModules` | `:core:api not in stagingDebug` |
| `stagingTurnsOn_sampleLoadingPathAndLesson` | Mong bốn khóa, chỉ có `feature_loading_enabled`, `feature_sample_enabled` |
| `pathAndLessonFlags_useKeysOfSpec` | `expected:<1> but was:<0>` |

`everyProvider_isQualified` xanh ngay từ commit test vì hai cờ cũ đã đúng; đối chứng của nó là đột biến 3.

**Đột biến đối chứng**, sau commit code. Mỗi lần: sửa bằng công cụ sửa tệp, `git diff --stat -- <tệp>`, chạy `./gradlew :app:testStagingDebugUnitTest --tests '*ProductionModulesTest' --tests '*StagingFeatureFlagsModuleTest'`, rồi `git checkout -- <tệp>`.

| Số | Tệp, chữ cũ | Chữ mới | Phải đỏ |
| --- | --- | --- | --- |
| 1 | `app/build.gradle.kts`: `stagingImplementation(project(":core:api-fake"))` | `implementation(project(":core:api-fake"))` | `production_hasNoFakeApi` |
| 2 | `feature/path/build.gradle.kts`: `implementation(project(":core:network"))` | thêm một dòng `implementation(project(":core:api-fake"))` ngay dưới | `production_hasNoFakeApi` (đường gián tiếp) |
| 3 | `StagingFeatureFlagsModule.kt`: dòng `@LocallyEnabledFlags` ngay trên `fun path()` | bỏ dòng đó | `everyProvider_isQualified` |

**Ngoại lệ viết test trước:** Khối `runtimeModules` ở `app/build.gradle.kts` (bước 2) đi cùng commit test vì nó là nguồn dữ liệu của test. Ngoài ra không có.

### 4.1. Chạy thử

E dưới 2 nhưng plan thêm module, nên vẫn chạy thử.

- **Đã chạy thử:** toàn bộ mục 3.1 và ba file test, ngày 2027-01-02, trên một bản sao của repo tách từ commit f7bd35a, không commit vào repo này. Máy dev macOS.
- **Lệnh và kết quả:**

| Lệnh | Kết quả |
| --- | --- |
| Test ở trạng thái commit test (`:core:config:testDebugUnitTest`, hai lớp test mới của `:app`) | Năm test đỏ đúng lý do như bảng ở mục 4, `everyProvider_isQualified` xanh |
| `./gradlew :app:testStagingDebugUnitTest -PremoteConfigKeys.update=true checkModuleDependencies` | Qua, `Module dependency rule OK.` Hai file khóa đổi đúng như bước 6 |
| `scripts/check.sh`, chạy trọn một lần trên bản cuối, đã có phụ thuộc test của `:core:api-fake` và `:core:audio` | Qua, mã thoát 0: `Module dependency rule OK.`, 2524 test JVM không lỗi, 102 ảnh chuẩn không ảnh nào đổi, lint và build staging qua. Hai module này chưa có test nên lần chạy chỉ cho thấy các phụ thuộc test không làm hỏng build, chưa có test Robolectric nào chạy trong chúng |
| `./gradlew :app:assembleStagingRelease` | Qua, R8 không cần thêm luật |
| Ba đột biến ở mục 4 và `debugImplementation` thay cho `stagingImplementation` | Đều đỏ đúng test nêu ở mục 4; `checkModuleDependencies` vẫn qua ở cả bốn, nên không dựa vào nó để kiểm TC-2 |
| Code tạm: lớp `@Serializable` ở `:core:api`, Hilt module `internal` ở `:core:audio`, ViewModel ở `:feature:lesson` nhận lớp đó; `:app:assembleStagingDebug` | Qua. `:app` không cần khai `:core:audio` để Hilt dựng đủ |

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 7, module core dùng chung và cấu hình build. Mức Cao, không tính tổng.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Sáu module mới, thêm `:app` và `:core:config` |
| B. Độ rõ của yêu cầu | 0 | Ticket có bảng phụ thuộc đầy đủ; tên khóa có trong spec |
| C. Khả năng kiểm chứng tự động | 1 | Mọi tiêu chí có test, trừ việc so bảng phụ thuộc do rà soát độc lập làm |
| D. Ảnh hưởng chéo | 2 | Sửa `app/build.gradle.kts`, `settings.gradle.kts`, `FeatureFlag`; các ticket sau dựng trên khung này |
| E. Độ mới của kỹ thuật | 1 | Theo mẫu module sẵn có. Đọc classpath là biến thể của cách `app/build.gradle.kts` đang tìm `com.appsflyer` |
| **Tổng** | 7 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- **File dùng chung bị chạm:** `app/build.gradle.kts`, `settings.gradle.kts`, `FeatureFlag.kt`, `StagingFeatureFlagsModule.kt`, hai file khóa Remote Config.
- **Nơi đọc các file này:**
  - `app/src/test/kotlin/com/vglstudio/tuthanh/ProductionPropertiesTest.kt` đọc chữ của `app/build.gradle.kts`, từ `named("staging")` tới khối kiểm tham số production. Plan thêm code ngoài vùng đó; test vẫn qua.
  - `app/src/test/kotlin/com/vglstudio/tuthanh/config/RemoteConfigKeysTest.kt` so hai file khóa với code; bước 6 sinh lại chúng.
  - `app/src/test/kotlin/com/vglstudio/tuthanh/network/NetworkDialogLanguageTest.kt`, `core/ads/src/test/kotlin/com/vglstudio/tuthanh/core/ads/AdsTestThemeMatchTest.kt`, `feature/loading/src/test/kotlin/com/vglstudio/tuthanh/feature/loading/LoadingScreenLanguageTest.kt` chỉ tìm thư mục có `settings.gradle.kts`, không đọc nội dung.
  - `scripts/release.sh`, `scripts/setup-check.sh`, `scripts/ui-test-verdict.sh` đọc `applicationId`, phiên bản và `ASSETS_BASE_URL` trong `app/build.gradle.kts`; plan không chạm các dòng đó.
  - `scripts/tests/run.sh` kiểm tham số production trong `app/build.gradle.kts` và kiểm mọi module của `settings.gradle.kts` nằm trong vùng của `ui-test`; `core/` và `feature/` đã bao sáu module mới.
  - `scripts/plan-check.py`, `scripts/main-guard-verified.sh`, `.github/workflows/pr-check.yml` nhận ra file build theo mẫu đường dẫn, không theo nội dung. `pr-check` sẽ tự build thêm bản staging release.
  - `scripts/check.sh` tự duyệt `core/*/`, `feature/*/`; module không có `src/test` thì nó bỏ qua phần ảnh.
  - `scripts/ads-plan.py` đọc hai file khóa Remote Config theo định dạng; định dạng không đổi.
- **Task có thể chạy song song:**

| File | T-001 | T-002 (vỏ app không quảng cáo) | T-007 (designsystem) | Cách tránh |
| --- | --- | --- | --- | --- |
| `app/build.gradle.kts` | Sửa | Không sửa (ADR-1006 mục 9 giữ khung build) | Không | Chỉ T-001 sửa |
| `settings.gradle.kts` | Sửa | Không | Không | Chỉ T-001 sửa |
| `gradle/libs.versions.toml` | Không sửa | Xóa hai dòng `appsflyer` | Không cần cho T-001 | Chỉ T-002 sửa |
| `docs/remote-config-*` | Thêm hai cờ | Không đổi: 11 khóa `is_log_af_*` giữ nguyên | Không | Nếu vẫn xung đột thì sinh lại bằng lệnh ở bước 6, không gộp tay |
| `app/src/test/` | `ProductionModulesTest.kt`, file mới | Các file khác | Không | Không trùng file |

- **Đề xuất thứ tự chạy:** T-001 code song song được với T-002 và T-007, merge trước hay sau hai task đó đều được. Câu này chỉ nói về T-001; thứ tự giữa T-002 và T-007 theo mục 6 của plan T-007. Nên merge T-001 trước, vì T-003 và T-006 đang chờ nó.
- **Cho ticket sau:**
  - Phụ thuộc test Robolectric của `:core:api-fake` và `:core:audio` đã khai sẵn ở bước 3. Ticket cần thêm thư viện khác thì chỉ sửa `build.gradle.kts` của module nó sở hữu.
  - `ProductionModulesTest` là lớp chặn duy nhất giữ `:core:api-fake` ngoài production: `checkModuleDependencies` vẫn qua khi module này lọt vào (mục 4.1). Ticket sau không được bỏ hay nới test này, kể cả khối `runtimeModules` cấp dữ liệu cho nó.

## 7. Điều kiện dừng riêng

- Phải sửa `build-logic/` hay `gradle/libs.versions.toml` mới build được: dừng, vì bản chạy thử không cần.
- Ảnh chuẩn bất kỳ bị lệch, nghĩa là `verifyRoborazzi...` đỏ với ảnh đã có trong repo: dừng, vì plan không đổi giao diện.

## 8. Câu hỏi cho người duyệt

Hai câu đã được trả lời ở lần rà soát:

1. Bảng module trong `CLAUDE.md` chưa có sáu module mới, có sửa trong task này không? Trả lời: không sửa `CLAUDE.md`; lời giao của ticket sau nêu module mới.
2. Ngoài bảng của ticket, plan thêm `kotlinx-serialization-json` cho `:core:api`, phần Roborazzi cho `:core:exercise`, và phụ thuộc chỉ cho test ở `:core:api-fake` (`:core:logging`, ba thư viện Robolectric) và `:core:audio` (ba thư viện Robolectric), để ticket sau không phải sửa file build. Mọi thư viện đã có trong catalog. Trả lời: đồng ý.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập bằng agent `reviewer` ngữ cảnh mới: lần đầu 0 chặn, 1 nên sửa (đã sửa); các lần rà phần đổi và rà cả danh sách chạy đều 0 chặn, lần cuối không còn điểm nên sửa.

## 10. Nhật ký thực hiện

### RUN-20270102-01, phiên bản plan 1

- **Kết quả:** đã merge (4eb08be)
- **Nhánh, PR:** `claude/T-001-khung-module`, PR #8
- **Đã làm:** sáu module rỗng, hai cờ tính năng, test chặn `:core:api-fake` lọt vào production
- **Test viết trước:** 5 test mới đỏ đúng lý do ở 219174a, trước khi viết code (3f9e713)
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 3 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2524 test, 102 ảnh không đổi, `:app:assembleStagingRelease` qua; ba đột biến đỏ đúng test
- **Lệch so với plan:** Không có
- **Việc còn lại:** bảng module trong `CLAUDE.md` chưa có sáu module mới, làm ở một PR tài liệu riêng
- **Cần người xem:** Không có
