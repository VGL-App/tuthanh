---
ticket: T-019
title: Màn lộ trình
status: done
version: 1
risk_score: 7
risk_level: medium
token_estimate: 15M
blocking_points: []
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-019: MÀN LỘ TRÌNH

## 1. Tóm tắt

Vẽ trang Học trong `:feature:path` từ các trạng thái mà `PathViewModel` của T-018 đã có: khung chờ, đã tải, lỗi, trống, lộ trình cũ kèm dòng báo, lý do khóa. Thêm `PathRoute` nối màn với ViewModel và `pathScreen(onOpenLesson)` để T-020 đăng ký. Toàn bộ code, test và khung rỗng nằm trong plan, đã chạy thử (mục 4.1). Kiểm bằng 84 test mới, trong đó 17 screenshot test.

**Nền.** Nhánh chính ở `b5d7986`, đã có mọi ticket mà màn cần: T-018 (`PathViewModel`) và T-010 (thành phần giao diện). Lần chạy thử ở mục 4.1 làm trên đúng nền này.

## 2. Hiểu yêu cầu

Ticket làm phần lát 1 của bốn kịch bản trong `features/path/spec.md`:

| Kịch bản | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| KB-1 | Khung chờ; chuỗi ngày, số phút, khóa, chặng, "2/5 bài"; bài nổi bật là bài duy nhất có nút; mỗi bài có chữ Hán, pinyin, tên, trạng thái; quá mục tiêu thì số phút vẫn tăng, thanh đầy | Nút chỉ có "Học" và "Học lại". Bài đang dở, kết quả chờ gửi, khóa thứ hai là lát sau |
| KB-1 | Tải xong thì trang tự cuộn tới bài nổi bật | Cuộn một lần cho mỗi bài nổi bật mới, và chỉ khi thẻ chưa nằm trọn trong khung |
| KB-3 | Bấm nút thì vào thẳng bài; quay về thì lộ trình cập nhật; chưa cập nhật được thì lộ trình cũ vẫn hiện kèm dòng báo và nút thử lại | Màn trả mã bài ra ngoài, T-020 nối với màn bài học |
| KB-7 | Lỗi lần đầu: thông báo, lời trấn an, "Thử lại"; ẩn chuỗi ngày và số phút | Theo spec, không theo ảnh. Tab bấm được khi lỗi là phần của T-020 |
| KB-12 | 360 x 640, chữ 200%, chữ Hán lớn nhất thì không chữ nào bị cắt hay đè; xoay máy giữ chỗ cuộn; chế độ tối; trình đọc nghe tên bài, trạng thái, lý do khóa | Hệ số chữ Hán lớn nhất là 1,3 |
| Ticket | `tones` rỗng thì ô mốc không có đường thanh; `featured` là `null` thì không nút, không cuộn; `Unknown` ghi "Chưa mở" | Như plan T-018, mục 3.1 |

Thiết kế tham chiếu: `features/path/design/README.md`, mục 2.1, 2.3 và 6; ảnh `PathScreen_default_light`, `PathScreen_default_dark`, `PathScreen_loading_light`, `PathScreen_error_light` trong `design/screens/` và file cùng tên trong `design/context/`.

ADR liên quan: ADR-0001, ADR-0008, ADR-0020, ADR-0024, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write. Không sửa file nào của T-018, không sửa `build.gradle.kts`, không sửa `:core:designsystem`.

**Cách các phần nối với nhau.**

- `PathRoute` lấy `PathViewModel` qua Hilt. Nó gọi `onScreenStarted()` trong `LifecycleStartEffect`, nên quay về từ bài học hay từ nền thì lộ trình tải lại.
- Mở bài bằng `LaunchedEffect(openLessonId)`: gọi `onOpenLesson`, rồi `onLessonOpened()`. Effect dùng mã đã có lúc dựng, không đọc lại trạng thái: xoay máy ngay sau khi chạm thì `onScreenStarted()` xóa yêu cầu trước khi effect kịp chạy.
- `PathScreen` không giữ trạng thái của lộ trình, chỉ nhận `uiState` và các callback.

**Quyết định đã chọn.**

- **Tự cuộn:** thẻ nổi bật được đặt vào giữa khung. Mã bài đã cuộn tới giữ bằng `rememberSaveable`, nên xoay máy và quay về không mất chỗ đang xem. Mã được ghi trước khi cuộn: nếu ngón tay đang kéo thì hệ thống hủy lần cuộn tự động, và lần xoay sau không được cuộn bù. Ảnh thiết kế đứng ở đầu trang, vì thẻ đã nằm trọn trong khung.
- **Danh sách không đặt khóa** (`key`): máy chủ trả trùng mã bài thì khóa trùng làm app dừng.
- **Chặng khóa** ghi lý do lấy từ bài đầu của chặng. Dòng bài trong chặng khóa không vẽ lý do, như thiết kế, nhưng có `stateDescription` để trình đọc đọc được.
- **Màu pinyin:** cắt âm tiết bằng quy tắc chính tả, màu theo `tones` của máy chủ. Số âm tiết không khớp số thanh thì để một màu. `tones` có số lạ thì bỏ cả ô, vì vẽ thiếu một thanh gây hiểu sai.
- **Lý do khóa** hiện bằng `Snackbar` của Material vài giây, hết thì gọi `onLockNoticeDismissed()`. Bảng giải thích là lát 2.
- **Chỗ của thẻ "Chưa cập nhật được lộ trình":** chọn bằng cách đo thanh đầu và thẻ trong khung hiện có, không theo loại máy. Danh sách phải còn ít nhất nửa chiều cao của khung. Thử lần lượt, lấy cách đầu tiên đạt:
  1. `BelowTopBar`: ghim dưới thanh đầu, vì trang có thể đang cuộn ở giữa. Mọi khung bình thường ở cách này.
  2. `InsteadOfTopBar`: thẻ ghim thay chỗ thanh đầu, lề trên dưới 4 dp. Cập nhật được thì thanh đầu trở lại.
  3. `InList`: thanh đầu giữ nguyên, thẻ là phần đầu của dòng đầu tiên trong danh sách. Thẻ không phải một dòng riêng, nên số thứ tự các dòng không đổi và chỗ cuộn không nhảy. Người đang cuộn ở giữa chưa thấy thẻ tới khi cuộn lên đầu; chỉ gặp ở khung rất thấp, như chia đôi màn hình với chữ 200%.
- **Đo thẻ:** `NoticeLayout` dựng thêm một bản của thanh đầu và thẻ chỉ để đo, không vẽ, trình đọc không thấy. Bản này chỉ có khi có thẻ.
- **Trong thẻ:** chữ và nút nằm cùng hàng; bề rộng trong thẻ chia cho hệ số chữ dưới 230 dp thì xếp dọc và bỏ biểu tượng. Khung ngang vì thế vẫn một hàng ở chữ 200%. Thẻ tự dựng trong feature: `InfoCard` chưa có chỗ đặt nút.
- **Khi thẻ hiện, đổi chỗ hay mất:** nút của bài nổi bật đang thấy thì vẫn thấy. Nếu thẻ báo đẩy nút ra ngoài, danh sách cuộn vừa đủ để cạnh dưới của thẻ nổi bật chạm đáy khung: thẻ nổi bật thấp hơn khung thì nằm trọn, cao hơn khung thì còn nút. Nút chưa thấy từ trước, tức người học đang xem chỗ khác, thì không cuộn.
- **Nút của thẻ đó là kiểu Secondary**, như thẻ "12 từ đến hạn ôn" trong thiết kế, để không tranh với nút "Học". `AppButton` chưa có trạng thái `loading`, nên khi đang thử lại thì nút tắt, và trình đọc nghe "Đang tải" qua `stateDescription`. Nút của trang lỗi và trang trống là nút duy nhất trên trang, nên vẫn là `PrimaryButton` có vòng chờ.
- **Lộ trình không có bài nào:** hiện "Chưa có bài học" và nút thử lại, không để trang trắng. Chặng rỗng nằm giữa các chặng khác thì bỏ qua.
- **Trình đọc màn hình:** thẻ báo, thông báo lỗi và thông báo trống có `liveRegion` lịch sự, để kết quả của "Thử lại" được đọc dù tiêu điểm ở chỗ khác. Hỏng lần nữa thì chữ vẫn như cũ, nên trong lúc thử lại, vùng báo của thẻ và trang trống có `contentDescription` "Đang tải", rồi trở lại câu báo; chữ vẽ ra không đổi. Test chỉ chứng minh ngữ nghĩa có đổi, còn TalkBack có đọc hay không thì phải nghe trên máy thật (mục 4). Hàng bài khóa có `onClickLabel` "Xem lý do chưa mở".
- **Số bài là `plurals`**, số lượng lấy theo tổng số bài của chặng: "1/1 lesson", "1/5 lessons". Bảng chữ của thiết kế ghi một chuỗi thường; tên khóa giữ nguyên, tiếng Việt không đổi.

**Khác thiết kế, có chủ ý:**

1. Bài nổi bật ghi "6 phút" và "Học", không phải "3 phút còn lại" và "Học tiếp": bài đang dở là lát sau.
2. Chưa có hàng "Thi vượt chặng" (lát 5), nên chặng khóa nằm cao hơn 68 dp.
3. Trang lỗi không có chuỗi ngày và số phút (KB-7). Chỗ của thanh đầu để trống 56 dp, nên vị trí thông báo giữ như thiết kế.
4. Ảnh không có thanh trạng thái và thanh tab: hai phần đó do vỏ app vẽ.
5. Thẻ báo chưa cập nhật được: thiết kế dùng `InfoCard`, plan tự dựng thẻ trong `RefreshNotice.kt`, vì `InfoCard` chưa có chỗ đặt nút. Thẻ này, trang trống và `Snackbar` không có ảnh thiết kế.

**Số đo và nguồn** (`design/context/PathScreen_default_light.md`, trừ 24 dp của thanh trạng thái):

| Phần | Giá trị (dp) |
| --- | --- |
| Thanh đầu | cao 56 |
| Bài đã xong | y 152 và 232, cao 80 |
| Bài nổi bật | y 312, cao 160 |
| Bài khóa | y 472 và 560, cao 88 |
| Bài đầu của chặng khóa | y 708, cao 68. Thiết kế 800, trừ 24 và trừ 68 của hàng "Thi vượt chặng" |

**Chữ hiển thị.** Khóa theo `design/README.md`, mục 2.1, kể cả `path_loading_description` ("Đang tải", "Loading"). Bốn khóa không có trên bản thiết kế: `path_lesson_locked` (ticket yêu cầu), `path_streak_description`, `path_empty_title`, `path_empty_message`; hai khóa sau đã thêm vào bảng chữ của `design/README.md`. Một khóa mới cho trình đọc: `path_action_why_locked`, "Xem lý do chưa mở", "See why it is locked".

`feature/path/src/main/res/values/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Keys and texts are those of docs/features/path/design/README.md, section 2.1. -->
    <plurals name="path_streak_days">
        <item quantity="one">%1$d day</item>
        <item quantity="other">%1$d days</item>
    </plurals>
    <string name="path_goal_today">Today %1$d/%2$d min</string>
    <string name="path_stage_label">%1$s · Stage %2$d</string>
    <!-- The quantity is the number of lessons of the stage, the second number. -->
    <plurals name="path_stage_lessons">
        <item quantity="one">%1$d/%2$d lesson</item>
        <item quantity="other">%1$d/%2$d lessons</item>
    </plurals>
    <string name="path_stage_number">Stage %1$d</string>
    <string name="path_stage_unlock">Finish stage %1$d to unlock</string>
    <string name="path_lesson_done">Completed</string>
    <plurals name="path_lesson_minutes">
        <item quantity="one">%1$d minute</item>
        <item quantity="other">%1$d minutes</item>
    </plurals>
    <string name="path_lesson_score">Scored %1$d%%, %2$d%% needed</string>
    <string name="path_lesson_unlock_previous">Finish lesson %1$d to unlock</string>
    <string name="path_lesson_unlock_score">Score %1$d%% in lesson %2$d to unlock</string>
    <string name="path_lesson_premium">Included in the paid plan</string>
    <string name="path_action_start">Start</string>
    <string name="path_action_retake">Retake</string>
    <string name="path_action_retry">Try again</string>
    <string name="path_error_title">Could not load your path</string>
    <string name="path_error_message">The server is not responding. Your progress is safe.</string>
    <string name="path_refresh_error">Could not update your path</string>
    <string name="path_loading_description">Loading</string>
    <string name="path_empty_title">No lessons yet</string>
    <string name="path_empty_message">Your path has no lessons right now. Try again in a few minutes.</string>

    <!-- Not in the design: a lock without a known reason, and words for screen readers. -->
    <string name="path_lesson_locked">Locked</string>
    <string name="path_action_why_locked">See why it is locked</string>
    <plurals name="path_streak_description">
        <item quantity="one">Streak: %1$d day</item>
        <item quantity="other">Streak: %1$d days</item>
    </plurals>
</resources>
```

`feature/path/src/main/res/values-vi/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <plurals name="path_streak_days">
        <item quantity="other">%1$d ngày</item>
    </plurals>
    <string name="path_goal_today">Hôm nay %1$d/%2$d phút</string>
    <string name="path_stage_label">%1$s · Chặng %2$d</string>
    <plurals name="path_stage_lessons">
        <item quantity="other">%1$d/%2$d bài</item>
    </plurals>
    <string name="path_stage_number">Chặng %1$d</string>
    <string name="path_stage_unlock">Xong chặng %1$d để mở</string>
    <string name="path_lesson_done">Đã xong</string>
    <plurals name="path_lesson_minutes">
        <item quantity="other">%1$d phút</item>
    </plurals>
    <string name="path_lesson_score">Được %1$d%%, cần %2$d%%</string>
    <string name="path_lesson_unlock_previous">Xong bài %1$d để mở</string>
    <string name="path_lesson_unlock_score">Cần %1$d%% ở bài %2$d</string>
    <string name="path_lesson_premium">Có trong gói trả phí</string>
    <string name="path_action_start">Học</string>
    <string name="path_action_retake">Học lại</string>
    <string name="path_action_retry">Thử lại</string>
    <string name="path_error_title">Không tải được lộ trình</string>
    <string name="path_error_message">Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn.</string>
    <string name="path_refresh_error">Chưa cập nhật được lộ trình</string>
    <string name="path_loading_description">Đang tải</string>
    <string name="path_empty_title">Chưa có bài học</string>
    <string name="path_empty_message">Lộ trình hiện chưa có bài nào. Thử lại sau ít phút.</string>

    <string name="path_lesson_locked">Chưa mở</string>
    <string name="path_action_why_locked">Xem lý do chưa mở</string>
    <plurals name="path_streak_description">
        <item quantity="other">Chuỗi %1$d ngày</item>
    </plurals>
</resources>
```

**Nối với ViewModel và điều hướng.**

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathRoute.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed

/** Stateful entry point used by navigation. [onOpenLesson] navigates to a lesson. */
@Composable
internal fun PathRoute(
    onOpenLesson: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PathViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnOpenLesson by rememberUpdatedState(onOpenLesson)
    val openLessonId = (uiState as? PathUiState.Ready)?.openLessonId
    // Opens the id this composition was made with. The phone may be turned right after the tap: the new screen starts,
    // and onScreenStarted() clears the request before this effect runs. So it must not read the state again.
    LaunchedEffect(openLessonId) {
        if (openLessonId != null) {
            currentOnOpenLesson(openLessonId)
            viewModel.onLessonOpened()
        }
    }
    // Each start, not only the first composition: back from a lesson or from another app, the path may have changed.
    LifecycleStartEffect(viewModel) {
        viewModel.onScreenStarted()
        onStopOrDispose {}
    }
    PathScreen(
        uiState = uiState,
        onRetry = viewModel::onRetry,
        onFeaturedLessonClick = dropUnlessResumed { viewModel.onFeaturedLessonClick() },
        onLockedLessonClick = viewModel::onLockedLessonClick,
        onLockNoticeDismissed = viewModel::onLockNoticeDismissed,
        modifier = modifier,
    )
}
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/navigation/PathNavigation.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.vglstudio.tuthanh.feature.path.PathRoute
import kotlinx.serialization.Serializable

/** Navigation destination of the Learn tab. */
@Serializable
data object PathDestination

/** [onOpenLesson] gets the id of the lesson to open. */
fun NavGraphBuilder.pathScreen(onOpenLesson: (lessonId: String) -> Unit) {
    composable<PathDestination> {
        PathRoute(onOpenLesson = onOpenLesson)
    }
}
```

**Màn.**

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathScreen.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import com.vglstudio.tuthanh.core.designsystem.component.StateMessage
import com.vglstudio.tuthanh.core.designsystem.component.StateMessageStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/**
 * The Learn tab, without the tabs below it: everything it shows comes from [uiState]. The bar at the top stays, the
 * rest scrolls.
 */
@Composable
internal fun PathScreen(
    uiState: PathUiState,
    onRetry: () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
    onLockNoticeDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize().testTag(PathTestTags.SCREEN),
        color = MaterialTheme.colorScheme.background,
    ) {
        when (uiState) {
            PathUiState.Loading -> PathSkeleton()

            PathUiState.LoadFailed -> Column {
                // No streak and no minutes to show, not even 0 (spec path, KB-7). Their place stays empty.
                Spacer(modifier = Modifier.height(Sizes.topBar))
                LoadFailedMessage(retrying = false, onRetry = onRetry)
            }

            is PathUiState.Ready -> Box {
                if (!uiState.path.isEmpty) {
                    LoadedPath(uiState, onRetry, onFeaturedLessonClick, onLockedLessonClick)
                } else {
                    Column {
                        HomeTopBar(today = uiState.path.today)
                        if (uiState.refreshFailed) {
                            LoadFailedMessage(uiState.refreshing, onRetry)
                        } else {
                            EmptyMessage(uiState.refreshing, onRetry)
                        }
                    }
                }
                LockReason(
                    notice = uiState.lockNotice,
                    onDismissed = onLockNoticeDismissed,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

/** The top bar, the list, and the notice at the place that [NoticeLayout] finds for it. */
@Composable
private fun LoadedPath(
    uiState: PathUiState.Ready,
    onRetry: () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
) {
    val topBar = @Composable { HomeTopBar(today = uiState.path.today) }
    val notice: @Composable (Modifier) -> Unit = { RefreshNotice(uiState.refreshing, onRetry, modifier = it) }
    NoticeLayout(
        topBar = topBar,
        notice = if (uiState.refreshFailed) ({ notice(Modifier) }) else null,
    ) { place ->
        if (place != NoticePlace.InsteadOfTopBar) topBar()
        if (place == NoticePlace.BelowTopBar || place == NoticePlace.InsteadOfTopBar) {
            notice(Modifier.noticeMargin(place))
        }
        PathList(
            path = uiState.path,
            noticePlace = place,
            notice = { notice(Modifier.noticeMargin(NoticePlace.InList)) },
            onFeaturedLessonClick = onFeaturedLessonClick,
            onLockedLessonClick = onLockedLessonClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun LoadFailedMessage(retrying: Boolean, onRetry: () -> Unit) = CenteredMessage {
    StateMessage(
        icon = painterResource(DesignSystemR.drawable.ic_cloud_off),
        title = stringResource(R.string.path_error_title),
        message = stringResource(R.string.path_error_message),
        modifier = Modifier.saidWhenItComes(retrying),
        action = { RetryButton(loading = retrying, onClick = onRetry) },
    )
}

/** The server answered, but there is no lesson in its path. */
@Composable
private fun EmptyMessage(retrying: Boolean, onRetry: () -> Unit) = CenteredMessage {
    StateMessage(
        icon = painterResource(DesignSystemR.drawable.ic_school_fill),
        title = stringResource(R.string.path_empty_title),
        message = stringResource(R.string.path_empty_message),
        modifier = Modifier.saidWhenItComes(retrying),
        style = StateMessageStyle.Notice,
        action = { RetryButton(loading = retrying, onClick = onRetry) },
    )
}

/**
 * The texts in it as one, for a screen reader to say without being sent there. A button in it stays on its own. The
 * same failure again has the same text, which is no change to say, so while [retrying] the description is another one.
 */
@Composable
internal fun Modifier.saidWhenItComes(retrying: Boolean): Modifier {
    val loading = stringResource(R.string.path_loading_description)
    return semantics(mergeDescendants = true) {
        liveRegion = LiveRegionMode.Polite
        if (retrying) contentDescription = loading
    }
}

/** In the middle of the space that is left; scrolls when it is higher than that. */
@Composable
private fun CenteredMessage(content: @Composable () -> Unit) = Box(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    contentAlignment = Alignment.Center,
) { content() }

/** The only button of a page without lessons. */
@Composable
private fun RetryButton(loading: Boolean, onClick: () -> Unit) = PrimaryButton(
    text = stringResource(R.string.path_action_retry),
    onClick = onClick,
    loading = loading,
)

/** Says for a few seconds why the lesson that was tapped is locked, then calls [onDismissed]. */
@Composable
private fun LockReason(notice: LockNotice?, onDismissed: () -> Unit, modifier: Modifier = Modifier) {
    val hostState = remember { SnackbarHostState() }
    val currentOnDismissed by rememberUpdatedState(onDismissed)
    val reason = notice?.hint?.text()
    LaunchedEffect(notice, reason) {
        if (reason != null) {
            hostState.showSnackbar(reason)
            currentOnDismissed()
        }
    }
    SnackbarHost(hostState = hostState, modifier = modifier)
}

/** The layout of the page while nothing is loaded yet. */
@Composable
private fun PathSkeleton() {
    val description = stringResource(R.string.path_loading_description)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .semantics(mergeDescendants = true) { contentDescription = description }
            .testTag(PathTestTags.LOADING),
    ) {
        HomeTopBarSkeleton()
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = Spacing.md, top = Spacing.sm, end = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Skeleton(modifier = Modifier.fillMaxWidth(SHORT_LINE))
            Skeleton(modifier = Modifier.fillMaxWidth(STAGE_TITLE).height(Spacing.xl))
            repeat(SKELETON_LESSONS) { LessonSkeleton() }
        }
    }
}

@Composable
private fun LessonSkeleton() = Row(
    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    verticalAlignment = Alignment.CenterVertically,
) {
    Skeleton(modifier = Modifier.size(width = Sizes.markerWidth, height = Sizes.marker), radius = Radius.md)
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Skeleton(modifier = Modifier.fillMaxWidth(SHORT_LINE))
        Skeleton(modifier = Modifier.fillMaxWidth(LONG_LINE))
    }
}

private const val SKELETON_LESSONS = 6

// Widths as parts of the space, so the blocks also fit a narrow screen.
private const val SHORT_LINE = 0.4f
private const val STAGE_TITLE = 0.7f
private const val LONG_LINE = 0.85f

internal object PathTestTags {
    const val SCREEN = "path_screen"
    const val TOP_BAR = "path_top_bar"
    const val LIST = "path_list"
    const val LOADING = "path_loading"
    const val SEGMENT = "path_segment"
    const val STATUS_ICON = "path_status_icon"
    const val REFRESH_NOTICE = "path_refresh_notice"

    fun lesson(id: String) = "path_lesson_$id"
}
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/RefreshNotice.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Where the notice is that the path could not be updated. The first place that leaves room for the list is taken. */
internal enum class NoticePlace {
    BelowTopBar,

    /** In view wherever the list is, like [BelowTopBar]. The top bar is back when the path is updated. */
    InsteadOfTopBar,

    /** Scrolls away with the first row, in a frame that is too low for anything above the list but the top bar. */
    InList,
}

/**
 * Calls [content] with the place of [notice], or with null when there is none. Both parts are measured in the real
 * frame, because their height depends on its width, on the font and on the language.
 */
@Composable
internal fun NoticeLayout(
    topBar: @Composable () -> Unit,
    notice: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.(NoticePlace?) -> Unit,
) = SubcomposeLayout { constraints ->
    val place = notice?.let {
        // A copy to measure: it is never placed, so it is not drawn, and a screen reader does not find it.
        val (barHeight, noticeHeight) = subcompose(NoticeSlot.Sizes) {
            MeasuredOnly(topBar)
            MeasuredOnly(notice)
        }.map { part -> part.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity)).height }
        val forList = constraints.maxHeight * LIST_SHARE
        when {
            constraints.maxHeight - barHeight - noticeHeight - Spacing.smd.roundToPx() >= forList ->
                NoticePlace.BelowTopBar

            constraints.maxHeight - noticeHeight - Spacing.xs.roundToPx() * 2 >= forList -> NoticePlace.InsteadOfTopBar

            else -> NoticePlace.InList
        }
    }
    val page = subcompose(NoticeSlot.Page) { Column { content(place) } }.single().measure(constraints)
    layout(page.width, page.height) { page.place(0, 0) }
}

@Composable
private fun MeasuredOnly(content: @Composable () -> Unit) = Box(Modifier.clearAndSetSemantics {}) { content() }

private enum class NoticeSlot { Sizes, Page }

/** The space around the notice. */
internal fun Modifier.noticeMargin(place: NoticePlace): Modifier = when (place) {
    NoticePlace.BelowTopBar -> padding(bottom = Spacing.smd)
    NoticePlace.InsteadOfTopBar, NoticePlace.InList -> padding(vertical = Spacing.xs)
}

/** Says that the path that is still shown could not be updated. */
@Composable
internal fun RefreshNotice(retrying: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) = Surface(
    modifier = modifier
        .fillMaxWidth()
        .padding(horizontal = Spacing.md)
        .testTag(PathTestTags.REFRESH_NOTICE),
    shape = RoundedCornerShape(Radius.md),
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onBackground,
) {
    val message: @Composable (Modifier) -> Unit = { textModifier ->
        Text(
            text = stringResource(R.string.path_refresh_error),
            modifier = textModifier.saidWhenItComes(retrying),
            style = MaterialTheme.typography.titleSmall,
        )
    }
    BoxWithConstraints {
        if (maxWidth / LocalDensity.current.fontScale < ONE_ROW_WIDTH) {
            Column(modifier = Modifier.padding(Spacing.smd), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                message(Modifier)
                NoticeRetryButton(retrying, onRetry, modifier = Modifier.fillMaxWidth())
            }
        } else {
            Row(
                modifier = Modifier.padding(Spacing.md),
                horizontalArrangement = Arrangement.spacedBy(Spacing.smd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(DesignSystemR.drawable.ic_error),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconLg),
                )
                message(Modifier.weight(1f))
                NoticeRetryButton(retrying, onRetry)
            }
        }
    }
}

/**
 * Secondary, so the button of the next lesson stays the main one. [AppButton] has no spinner: while [retrying] it is
 * disabled and a screen reader hears why.
 */
@Composable
private fun NoticeRetryButton(retrying: Boolean, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val loading = stringResource(R.string.path_loading_description)
    AppButton(
        text = stringResource(R.string.path_action_retry),
        onClick = onRetry,
        style = AppButtonStyle.Secondary,
        modifier = modifier.semantics { if (retrying) stateDescription = loading },
        enabled = !retrying,
    )
}

/** The part of the height that the list keeps when the notice is above it. */
private const val LIST_SHARE = 0.5f

/** Width in the notice, at the normal font, from which the text and the button fit next to each other. */
private val ONE_ROW_WIDTH = 230.dp
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathTexts.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/** The short reason why a lesson is locked. */
@Composable
internal fun LockHint.text(): String = when (this) {
    is LockHint.FinishLesson -> stringResource(R.string.path_lesson_unlock_previous, lessonNumber)
    is LockHint.FinishStage -> stringResource(R.string.path_stage_unlock, stageNumber)
    is LockHint.ScoreNeeded -> stringResource(R.string.path_lesson_unlock_score, neededPercent, lessonNumber)
    LockHint.PaidPlan -> stringResource(R.string.path_lesson_premium)
    LockHint.Unknown -> stringResource(R.string.path_lesson_locked)
}

/** The line under the title of a lesson. */
@Composable
internal fun LessonStatus.text(): String = when (this) {
    LessonStatus.Done -> stringResource(R.string.path_lesson_done)
    is LessonStatus.Open -> pluralStringResource(R.plurals.path_lesson_minutes, minutes, minutes)
    is LessonStatus.NotPassed -> stringResource(R.string.path_lesson_score, scorePercent, neededPercent)
    is LessonStatus.Locked -> hint.text()
}

@Composable
internal fun LessonAction.text(): String = when (this) {
    LessonAction.START -> stringResource(R.string.path_action_start)
    LessonAction.RETAKE -> stringResource(R.string.path_action_retake)
}
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/HomeTopBar.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.ProgressBar
import com.vglstudio.tuthanh.core.designsystem.component.Skeleton
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** The streak and the minutes of today. With a large font the minutes go below the streak. */
@Composable
internal fun HomeTopBar(today: TodayProgress, modifier: Modifier = Modifier) {
    BarRow(modifier.testTag(PathTestTags.TOP_BAR)) {
        val spokenStreak = pluralStringResource(R.plurals.path_streak_description, today.streakDays, today.streakDays)
        Row(
            modifier = Modifier
                .heightIn(min = Sizes.touch)
                .clearAndSetSemantics { contentDescription = spokenStreak },
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(DesignSystemR.drawable.ic_calendar_today_fill),
                contentDescription = null,
                modifier = Modifier.size(Sizes.icon),
                tint = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = pluralStringResource(R.plurals.path_streak_days, today.streakDays, today.streakDays),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        Column(
            modifier = Modifier.width(IntrinsicSize.Max).widthIn(min = Sizes.goal),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        ) {
            Text(
                text = stringResource(R.string.path_goal_today, today.minutes, today.goalMinutes),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.labelMedium,
            )
            ProgressBar(progress = { today.goalProgress })
        }
    }
}

/** What [HomeTopBar] will show, before its numbers are there. */
@Composable
internal fun HomeTopBarSkeleton(modifier: Modifier = Modifier) {
    BarRow(modifier) {
        Skeleton(modifier = Modifier.width(SKELETON_STREAK_WIDTH))
        Skeleton(modifier = Modifier.width(SKELETON_GOAL_WIDTH))
    }
}

@Composable
private fun BarRow(modifier: Modifier, content: @Composable () -> Unit) {
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.topBar)
            .padding(horizontal = Spacing.md, vertical = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) { content() }
}

private val SKELETON_STREAK_WIDTH = Spacing.xxl * 2 + Spacing.md + Spacing.xxs
private val SKELETON_GOAL_WIDTH = Sizes.goal - Spacing.sm
```

**Danh sách.**

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathList.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** One row of the list. */
private sealed interface PathRow {
    data class Header(val stage: PathStage) : PathRow

    data class Peek(val stage: PathStage) : PathRow

    data class Lesson(val lesson: PathLessonItem, val rail: Rail, val inLockedStage: Boolean) : PathRow

    /** Ground below the last lesson of a locked stage. */
    data object PeekEnd : PathRow
}

/** True when no stage has a lesson: a list would be a blank page. */
internal val PathContent.isEmpty: Boolean get() = stages.all { it.lessons.isEmpty() }

/**
 * The stages of the course below each other, scrolled to the lesson to learn next. [notice] is part of the first row
 * when [noticePlace] is [NoticePlace.InList]: as a row of its own it would move the learner to another lesson.
 */
@Composable
internal fun PathList(
    path: PathContent,
    noticePlace: NoticePlace?,
    notice: @Composable () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember(path.stages) { path.stages.filter { it.lessons.isNotEmpty() }.flatMap { it.rows() } }
    val featured = path.featured
    val listState = rememberLazyListState()
    if (featured != null) {
        val index = rows.indexOfFirst { it is PathRow.Lesson && it.lesson.id == featured.lessonId }
        ScrollToFeatured(listState, featured.lessonId, index)
        KeepButtonInView(listState, index, noticePlace)
    }
    // No keys: the same id twice in an answer of the server would crash the list.
    LazyColumn(modifier = modifier.testTag(PathTestTags.LIST), state = listState) {
        itemsIndexed(rows, contentType = { _, row -> row::class }) { index, row ->
            if (index == 0 && noticePlace == NoticePlace.InList) notice()
            when (row) {
                is PathRow.Header -> StageHeader(courseTitle = path.courseTitle, stage = row.stage)

                is PathRow.Peek -> StagePeek(stage = row.stage)

                is PathRow.Lesson -> if (featured != null && row.lesson.id == featured.lessonId) {
                    FeaturedMilestone(row.lesson, featured.action, row.rail, onClick = onFeaturedLessonClick)
                } else {
                    Milestone(
                        lesson = row.lesson,
                        rail = row.rail,
                        inLockedStage = row.inLockedStage,
                        onLockedClick = { onLockedLessonClick(row.lesson.id) },
                    )
                }

                PathRow.PeekEnd -> Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Spacing.sm)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            }
        }
    }
}

private fun PathStage.rows(): List<PathRow> {
    val locked = state == UnitState.LOCKED
    val lessonRows = lessons.mapIndexed { index, lesson ->
        val rail = Rail(
            above = lessons.getOrNull(index - 1)?.railPart ?: RailPart.None,
            below = if (index == lessons.lastIndex) RailPart.None else lesson.railPart,
        )
        PathRow.Lesson(lesson, rail, inLockedStage = locked)
    }
    return if (locked) {
        listOf(PathRow.Peek(this)) + lessonRows + PathRow.PeekEnd
    } else {
        listOf(PathRow.Header(this)) + lessonRows
    }
}

/** The line from this lesson to the next one. */
private val PathLessonItem.railPart: RailPart
    get() = if (status == LessonStatus.Done) RailPart.Done else RailPart.Todo

/**
 * Scrolls once for each lesson that becomes the next one. Turning the phone, or coming back with the same lesson
 * next, keeps the place where the learner was.
 */
@Composable
private fun ScrollToFeatured(listState: LazyListState, lessonId: String, index: Int) {
    var shownLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(lessonId) {
        if (lessonId == shownLessonId || index < 0) return@LaunchedEffect
        // The rows of this path are measured before the next frame.
        withFrameNanos {}
        // First, because a finger on the list ends the scroll, and this effect with it. It must not come later instead.
        shownLessonId = lessonId
        listState.showWhole(index)
    }
}

/**
 * The notice takes room from the list when it comes, moves or goes. When that hides the button of the next lesson,
 * scrolls as far as needed, which also leaves the card whole when it fits. Without the button in view before, the
 * learner looks at something else and stays there.
 */
@Composable
private fun KeepButtonInView(listState: LazyListState, index: Int, noticePlace: NoticePlace?) {
    val belowButton = with(LocalDensity.current) { FeaturedPadding.roundToPx() }
    // The list is not measured with its new height yet.
    val wasInView = remember(noticePlace) {
        Snapshot.withoutReadObservation { listState.showsEndOf(index, except = belowButton) }
    }
    LaunchedEffect(noticePlace) {
        if (!wasInView) return@LaunchedEffect
        withFrameNanos {}
        if (listState.showsEndOf(index)) return@LaunchedEffect
        listState.scrollToItem(index)
        val size = listState.item(index)?.size ?: return@LaunchedEffect
        listState.scrollToItem(index, size - listState.layoutInfo.viewportEndOffset)
    }
}

private fun LazyListState.item(index: Int) = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }

/** The button is at the end of the card, with only its padding below. [except] is how much may be out of view. */
private fun LazyListState.showsEndOf(index: Int, except: Int = 0): Boolean =
    item(index)?.let { it.offset + it.size - except <= layoutInfo.viewportEndOffset } ?: false

/** Does nothing when all of the item is in view. Else puts it in the middle, or at the top when it is too high. */
private suspend fun LazyListState.showWhole(index: Int) {
    val now = item(index)
    if (now != null && now.offset >= 0 && now.offset + now.size <= layoutInfo.viewportEndOffset) return
    scrollToItem(index)
    val free = layoutInfo.viewportEndOffset - (item(index)?.size ?: return)
    if (free > 0) scrollToItem(index, -free / 2)
}
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/StageHeader.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing

/** Top of a stage that is open: the course, the name of the stage, and how many lessons are passed. */
@Composable
internal fun StageHeader(courseTitle: String, stage: PathStage, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Spacing.md, top = Spacing.xs, end = Spacing.md, bottom = Spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.path_stage_label, courseTitle, stage.number),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = stage.title,
            modifier = Modifier.semantics { heading() },
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
        )
        SegmentedProgress(
            done = stage.doneCount,
            total = stage.lessons.size,
            modifier = Modifier.padding(top = Spacing.sm),
        )
    }
}

/** One segment for each lesson. The first [done] of [total] are filled, whichever lessons they are. */
@Composable
internal fun SegmentedProgress(done: Int, total: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().heightIn(min = Spacing.mdl),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(total) { index ->
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .height(Sizes.progress)
                    .background(
                        color = if (index < done) scheme.primary else scheme.outlineVariant,
                        shape = RoundedCornerShape(Radius.full),
                    )
                    .testTag(PathTestTags.SEGMENT),
            )
        }
        Text(
            text = pluralStringResource(R.plurals.path_stage_lessons, total, done, total),
            modifier = Modifier.padding(start = Spacing.sm),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/** Top of a stage that is still locked. Its lessons follow on the same ground. */
@Composable
internal fun StagePeek(stage: PathStage, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = Spacing.xs + Sizes.pathRail, top = Spacing.smd, end = Spacing.md)
            .heightIn(min = Sizes.touch),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Column(modifier = Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            Text(
                text = stringResource(R.string.path_stage_number, stage.number),
                color = color,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(text = stage.lockHint.text(), color = color, style = MaterialTheme.typography.bodyMedium)
        }
        Icon(
            painter = painterResource(DesignSystemR.drawable.ic_lock),
            contentDescription = null,
            modifier = Modifier.size(Sizes.icon),
            tint = color,
        )
    }
}

/** What opens this locked stage: what opens its first lesson, as the server says. */
private val PathStage.lockHint: LockHint
    get() {
        val firstLesson = lessons.firstOrNull()?.status as? LessonStatus.Locked
        return firstLesson?.hint ?: if (number > 1) LockHint.FinishStage(number - 1) else LockHint.Unknown
    }
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/Milestone.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.vglstudio.tuthanh.core.designsystem.R as DesignSystemR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.HanziText
import com.vglstudio.tuthanh.core.designsystem.component.PinyinText
import com.vglstudio.tuthanh.core.designsystem.component.ToneMarker
import com.vglstudio.tuthanh.core.designsystem.component.hanziInText
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

/** A part of the line that joins the lessons of a stage, above or below one marker. */
internal enum class RailPart { None, Done, Todo }

/** Place of a lesson on the line of its stage. */
internal data class Rail(val above: RailPart, val below: RailPart)

/**
 * One lesson on the path. Only a locked one can be tapped, which calls [onLockedClick]. In a locked stage
 * ([inLockedStage]) the reason is at the top of the stage, so the row only tells it to screen readers.
 */
@Composable
internal fun Milestone(
    lesson: PathLessonItem,
    rail: Rail,
    inLockedStage: Boolean,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val status = lesson.status
    val locked = status is LessonStatus.Locked
    val statusText = status.text()
    val statusShown = !(inLockedStage && locked)
    val whyLocked = stringResource(R.string.path_action_why_locked)
    MilestoneRow(
        lesson = lesson,
        rail = rail,
        modifier = modifier
            .background(if (inLockedStage) scheme.surfaceVariant else Color.Transparent)
            .then(if (locked) Modifier.clickable(onClickLabel = whyLocked, onClick = onLockedClick) else Modifier)
            .semantics(mergeDescendants = true) { if (!statusShown) stateDescription = statusText }
            .testTag(PathTestTags.lesson(lesson.id)),
        padding = if (status == LessonStatus.Done) Spacing.sm else Spacing.smd,
    ) {
        LessonWord(lesson, color = if (locked) scheme.onSurfaceVariant else scheme.onBackground, plainPinyin = locked)
        Text(
            text = hanziInText(lesson.title),
            color = if (locked) scheme.onSurfaceVariant else scheme.onBackground,
            style = MaterialTheme.typography.titleMedium,
        )
        if (statusShown) StatusLine(status, statusText)
    }
}

/** In the card of the next lesson, above the word and below the button. */
internal val FeaturedPadding = Spacing.md

/** The lesson to learn next, in a large card with the only button of the path. */
@Composable
internal fun FeaturedMilestone(
    lesson: PathLessonItem,
    action: LessonAction,
    rail: Rail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    MilestoneRow(
        lesson = lesson,
        rail = rail,
        modifier = modifier
            .background(colors.focus)
            .semantics(mergeDescendants = true) {}
            .testTag(PathTestTags.lesson(lesson.id)),
        padding = FeaturedPadding,
        featured = true,
    ) {
        LessonWord(lesson, color = colors.onFocus, onFocus = true)
        Text(text = hanziInText(lesson.title), color = colors.onFocus, style = MaterialTheme.typography.titleMedium)
        Text(
            text = lesson.status.text(),
            color = colors.onFocusVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        AppButton(
            text = action.text(),
            onClick = onClick,
            style = AppButtonStyle.Focus,
            modifier = Modifier.padding(top = Spacing.smd).fillMaxWidth(),
        )
    }
}

@Composable
private fun MilestoneRow(
    lesson: PathLessonItem,
    rail: Rail,
    modifier: Modifier,
    padding: Dp,
    featured: Boolean = false,
    content: @Composable () -> Unit,
) {
    val railColor: @Composable (RailPart) -> Color = { part ->
        when {
            part == RailPart.None -> Color.Transparent
            featured -> AppTheme.colors.onFocusVariant
            part == RailPart.Done -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.outline
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.touch)
            .rail(above = railColor(rail.above), below = railColor(rail.below))
            .padding(start = Spacing.xs, end = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.width(Sizes.pathRail), contentAlignment = Alignment.Center) {
            LessonMarker(lesson, featured)
        }
        Column(modifier = Modifier.weight(1f).padding(vertical = padding)) { content() }
    }
}

/** The line behind the marker, from the top to the bottom of the row, so the lines of two rows meet. */
private fun Modifier.rail(above: Color, below: Color): Modifier = drawBehind {
    val fromStart = (Spacing.xs + Sizes.pathRail / 2).toPx()
    val x = if (layoutDirection == LayoutDirection.Ltr) fromStart else size.width - fromStart
    val middle = size.height / 2
    val width = StrokeWidth.thick.toPx()
    drawLine(above, Offset(x, 0f), Offset(x, middle), width)
    drawLine(below, Offset(x, middle), Offset(x, size.height), width)
}

@Composable
private fun LessonMarker(lesson: PathLessonItem, featured: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val tones = lesson.knownTones
    when {
        featured -> ToneMarker(
            tones = tones,
            containerColor = AppTheme.colors.focusAction,
            color = AppTheme.colors.onFocusAction,
        )

        lesson.status == LessonStatus.Done -> ToneMarker(tones = tones)

        else -> {
            val color = if (lesson.status is LessonStatus.Locked) scheme.outline else scheme.primary
            ToneMarker(
                tones = tones,
                containerColor = scheme.surface,
                color = color,
                border = BorderStroke(StrokeWidth.thin, color),
            )
        }
    }
}

/** The main word and its pinyin, in the colors of its tones unless [plainPinyin]. */
@Composable
private fun LessonWord(lesson: PathLessonItem, color: Color, plainPinyin: Boolean = false, onFocus: Boolean = false) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        HanziText(text = lesson.hanzi, style = AppTheme.textStyles.hanziInline, color = color)
        val syllables = if (plainPinyin) emptyList() else lesson.coloredPinyin()
        if (syllables.isEmpty()) {
            Text(
                text = lesson.pinyin,
                color = if (onFocus) color else MaterialTheme.colorScheme.onSurfaceVariant,
                style = AppTheme.textStyles.pinyinSmall,
            )
        } else {
            PinyinText(syllables = syllables, onFocus = onFocus)
        }
    }
}

@Composable
private fun StatusLine(status: LessonStatus, text: String) {
    val color = if (status == LessonStatus.Done) {
        AppTheme.colors.success
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val icon = when (status) {
        LessonStatus.Done -> DesignSystemR.drawable.ic_check
        is LessonStatus.Locked -> DesignSystemR.drawable.ic_lock
        else -> null
    }
    val style = MaterialTheme.typography.bodyMedium
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        if (icon != null) {
            // As high as one line, so the icon is in the middle of the first one at every size of the font.
            val lineHeight = with(LocalDensity.current) { style.lineHeight.toDp() }
            Box(modifier = Modifier.height(lineHeight), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.iconSm).testTag(PathTestTags.STATUS_ICON),
                    tint = color,
                )
            }
        }
        Text(text = text, color = color, style = style)
    }
}
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/LessonSyllables.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import java.text.Normalizer

/** The tones to draw. Empty when the server sent none, or one this app does not know: a part of them would mislead. */
internal val PathLessonItem.knownTones: List<Tone>
    get() = tones.mapNotNull(Tone::of).takeIf { it.size == tones.size }.orEmpty()

/**
 * The pinyin cut into syllables, each with the tone the server sent, to color it. Empty when the pinyin does not have
 * as many syllables as there are tones: then it is shown in one color. No tone is ever read from the pinyin itself.
 */
internal fun PathLessonItem.coloredPinyin(): List<ToneSyllable> {
    val tones = knownTones
    val syllables = syllablesOf(pinyin)
    if (tones.isEmpty() || syllables.size != tones.size) return emptyList()
    return syllables.zip(tones) { syllable, tone -> ToneSyllable(hanzi = "", pinyin = syllable, tone = tone) }
}

/**
 * Pinyin needs no dictionary to be cut: a consonant before a vowel starts a syllable, and a syllable that starts with
 * a, o or e has an apostrophe before it. Empty when any part of [pinyin] is something else, such as a space.
 */
internal fun syllablesOf(pinyin: String): List<String> {
    val parts = Normalizer.normalize(pinyin, Normalizer.Form.NFC).split('\'', '’')
    return parts.flatMap { part ->
        val plain = part.map { Normalizer.normalize(it.toString(), Normalizer.Form.NFD).first() }.joinToString("")
        val ranges = Syllable.findAll(plain).map { it.range }.toList()
        if (part.isEmpty() || ranges.sumOf { it.count() } != part.length) return emptyList()
        ranges.map(part::substring)
    }
}

/** The r at the end is that of 儿, as in wánr. */
private val Syllable =
    Regex("(?:zh|ch|sh|[bpmfdtnlgkhjqxrzcsyw])?[aeiou]+(?:ng|n)?r?(?![aeiou])", RegexOption.IGNORE_CASE)
```

**Trả lại khi có lỗi.** Task chỉ thêm file, chưa nơi nào mở màn này: revert commit squash là đủ. Sau khi T-020 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `feature/path/src/main/res/values-vi/strings.xml` | Chữ hiển thị tiếng Việt |
| Tạo | `feature/path/src/main/res/values/strings.xml` | Chữ hiển thị tiếng Anh |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/HomeTopBar.kt` | `HomeTopBar`, chuỗi ngày và số phút |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/LessonSyllables.kt` | Cắt âm tiết, thanh của bài (khung ở commit test) |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/Milestone.kt` | `Milestone`, `FeaturedMilestone`, ô mốc, đường nối |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathList.kt` | `PathList`, tự cuộn |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathRoute.kt` | `PathRoute`, nối màn với ViewModel (khung ở commit test) |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathScreen.kt` | `PathScreen`, khung chờ, lý do khóa, `PathTestTags` (khung ở commit test) |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathTexts.kt` | Chữ của lý do khóa, trạng thái bài, nút |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/RefreshNotice.kt` | Thẻ báo chưa cập nhật được và chỗ của thẻ |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/StageHeader.kt` | `StageHeader`, `SegmentedProgress`, `StagePeek` |
| Tạo | `feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/navigation/PathNavigation.kt` | `PathDestination`, `pathScreen` |
| Tạo | `feature/path/src/test/resources/robolectric.properties` | `sdk=35`, như các module khác |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScreenSamples.kt` | Lộ trình mẫu, hàm đo điểm ảnh và chữ |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/LessonSyllablesTest.kt` | Test ở mục 4 |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathFrameTest.kt` | Test ở mục 4 |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathRouteTest.kt` | Test ở mục 4 |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScreenScreenshotTest.kt` | 17 ảnh chuẩn |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScreenTest.kt` | Test ở mục 4 |
| Tạo | `feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScrollTest.kt` | Test ở mục 4 |
| Tạo | `feature/path/src/test/screenshots/PathScreen_default_dark.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_default_en.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_default_large-font_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `feature/path/src/test/screenshots/PathScreen_default_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_default_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `feature/path/src/test/screenshots/PathScreen_empty_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_error_large-font_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `feature/path/src/test/screenshots/PathScreen_error_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_loading_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_loading_small.png` | Ảnh chuẩn mới: 360 x 640 |
| Tạo | `feature/path/src/test/screenshots/PathScreen_lock-reason_light.png` | Ảnh chuẩn mới, có bóng của `Snackbar` |
| Tạo | `feature/path/src/test/screenshots/PathScreen_refresh-failed_landscape.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_refresh-failed_large-font_short.png` | Ảnh chuẩn mới, chữ 200% |
| Tạo | `feature/path/src/test/screenshots/PathScreen_refresh-failed_large-font_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |
| Tạo | `feature/path/src/test/screenshots/PathScreen_refresh-failed_light.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_refresh-retrying_dark.png` | Ảnh chuẩn mới |
| Tạo | `feature/path/src/test/screenshots/PathScreen_retake_light.png` | Ảnh chuẩn mới |
| Tạo | `docs/features/path/design/review/summary.md` | Do `scripts/design-compare.sh path` sinh ra |
| Tạo | `docs/features/path/design/review/PathScreen_default_dark_compare.png` | Do `scripts/design-compare.sh path` sinh ra |
| Tạo | `docs/features/path/design/review/PathScreen_default_light_compare.png` | Do `scripts/design-compare.sh path` sinh ra |
| Tạo | `docs/features/path/design/review/PathScreen_error_light_compare.png` | Do `scripts/design-compare.sh path` sinh ra |
| Tạo | `docs/features/path/design/review/PathScreen_loading_light_compare.png` | Do `scripts/design-compare.sh path` sinh ra |

Không sửa file có sẵn nào.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có. `feature_path_enabled` do T-020 xét ở `:app`
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. Mọi thư viện màn dùng đã có từ plugin `template.android.feature`

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ. Chắc nhất là `PathScreen_lock-reason_light`, vì `Snackbar` có bóng mờ.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong 17 ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `feature/path/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code, chép về `feature/path/src/test/screenshots/<Tên>.png`. Chỉ làm khi đã mở `_compare.png` và thấy chỉ lệch quanh bóng của `Snackbar`, hay mép chữ không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code. Phiên chạy trên Linux thì ghi cả 17 ảnh ngay trong phiên. Thay một trong bốn ảnh cùng tên thiết kế (`PathScreen_default_light`, `PathScreen_default_dark`, `PathScreen_loading_light`, `PathScreen_error_light`) thì chạy lại `scripts/design-compare.sh path` và commit `docs/features/path/design/review/` cùng ảnh đó, vì ảnh ghép dựng từ ảnh chuẩn.

### 3.5. Hành vi đã có bị đổi

Không có. Plan chỉ tạo file mới, không sửa hay xóa file nào, nên 43 test của T-018 giữ nguyên. `scripts/existing-tests.py` không báo test nào phải xem.

## 4. Kiểm thử

Thứ tự làm:

1. Viết 7 file test, `robolectric.properties`, 3 file khung (cuối mục này), và bản thật của hai file chữ cùng `PathNavigation.kt`. Chưa viết `Milestone.kt`, `PathList.kt`, `StageHeader.kt`, `HomeTopBar.kt`, `PathTexts.kt`, `RefreshNotice.kt`. Chạy lệnh test bên dưới, phải thấy 127 test, 65 đỏ, 62 xanh. Commit test gồm các file đó.
2. Viết các file còn lại của mục 3.1, đè lên khung. Chạy lại: 127 test xanh.
3. Ghi ảnh, mở xem cả 17 ảnh, rồi chạy `scripts/check.sh`.
4. Chạy `scripts/design-compare.sh path`, mở xem bốn ảnh ghép. Commit code gồm code, 17 ảnh chuẩn và năm file của `docs/features/path/design/review/`; dán `summary.md` vào mô tả PR.

```bash
./gradlew :feature:path:testDebugUnitTest --rerun --continue
./gradlew :feature:path:ktlintCheck
```

**Test xanh ở khung là bình thường** với ba nhóm: 43 test của T-018; 17 screenshot test, vì `testDebugUnitTest` không so ảnh; và hai test kiểm "không có gì" của `LessonSyllablesTest`: `withoutOneToneForEachSyllable_thePinyinHasNoColor`, `anythingElse_isNotCut`. Các test còn lại đỏ vì không thấy node, không có chữ, danh sách rỗng hay chưa tải lộ trình. Lỗi biên dịch không tính là đỏ đúng lý do.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| KB-1, khung chờ | Compose UI test | `PathScreenTest.loading_saysSo_andShowsNoNumber` |
| KB-1, số liệu của ngày và của chặng | Compose UI test | `PathScreenTest.ready_showsTodayAndTheStage`, `pastTheGoal_minutesGrow_andTheBarIsFull`, `segments_areFilledForPassedLessonsOnly`, `lessonCount_inEnglish_followsTheNumberOfLessons` |
| KB-1, tự cuộn | Compose UI test | `PathScrollTest.loadedPath_scrollsToTheNextLesson`, `nextLessonInView_doesNotScroll`, `nextLessonPartlyInView_scrolls`, `refreshWithTheSameLesson_keepsThePlace`, `newNextLesson_isScrolledTo`, `newNextLesson_whileTheFingerScrolls_isNotScrolledToLater` |
| KB-1, một nút duy nhất | Compose UI test | `PathScreenTest.onlyTheNextLesson_hasAButton`, `failedLesson_hasItsScoreAndRetake`, `lockedLesson_canBeTapped_othersCannot` |
| KB-1, ô mốc và đường nối | Compose UI test đo điểm ảnh | `PathScreenTest.rail_isPrimaryWhereLessonsArePassed`, `markers_haveTheColorsOfTheirState`, `statusIcon_isInTheMiddleOfTheFirstLine` |
| `featured` là `null` | Compose UI test | `PathScrollTest.withoutNextLesson_staysAtTheTop` |
| `tones` rỗng hay lạ | Compose UI test và unit test | `PathScreenTest.withoutTones_theMarkerIsPlain`, `LessonSyllablesTest.unknownTone_hidesAllTones`, `tones_areThoseOfTheServer` |
| Pinyin có màu | Unit test | `LessonSyllablesTest.pinyin_isCutBeforeEachSyllable`, `apostrophe_startsASyllable`, `decomposedMarks_areTheSame`, `withoutOneToneForEachSyllable_thePinyinHasNoColor`, `anythingElse_isNotCut` |
| Lý do khóa | Compose UI test | `PathScreenTest.everyLockReason_hasItsText` (có `Unknown`), `lockedStage_saysWhatItsFirstLessonNeeds`, `lockNotice_isShownForAWhile_thenDismissed`, `secondLockNotice_replacesTheFirst`; `PathRouteTest.tapOnALockedLesson_saysWhy_andOpensNothing` |
| KB-3, mở bài đúng một lần | Compose UI test, dựng lại activity | `PathRouteTest.tap_opensTheLessonOnce`, `tapWhileLeaving_isIgnored`; `PathRouteRecreationTest.turningRightAfterATap_stillOpensTheLessonOnce` |
| KB-3, thẻ báo ở khung thấp và chữ lớn | Compose UI test, khung 360 x 536, 640 x 256, 360 x 300 | `PathFrameTest.smallPhone_largestText_keepsRoomForTheList`, `landscape_keepsRoomForTheList`, `landscape_largestText_keepsRoomForTheList`, `halfAScreen_largestText_keepsRoomForTheList`: danh sách còn ít nhất 96 dp, không chữ nào bị cắt, cuộn được tới trọn nút, chỗ cuộn không nhảy. `notice_isBelowTheTopBar_whenThereIsRoom`, `notice_takesThePlaceOfTheTopBar_inALowFrame`, `notice_isTheStartOfTheList_inTheLowestFrame` |
| KB-3, đang xem thì tải lại lỗi | Compose UI test | `PathFrameTest.nextLessonInView_staysWhole_whenTheNoticeComes`, `nextLessonInView_staysWhole_whenTheNoticeComes_largestText`, `button_staysInView_whenTheCardIsHigherThanTheList` |
| KB-3, cập nhật được: thẻ báo mất cùng lúc bài nổi bật đổi | Compose UI test | `PathFrameTest.newNextLesson_isWhole_whenTheNoticeGoes`, `newNextLesson_hasItsButtonInView_whenTheNoticeGoes_andTheCardIsHigherThanTheList` |
| KB-3, quay về thì tải lại | Compose UI test | `PathRouteTest.path_isLoadedEachTimeTheScreenStarts`: màn hiện lần đầu, rồi ra nền và trở lại |
| KB-3, chưa cập nhật được | Compose UI test | `PathScreenTest.refreshFailed_keepsThePath_andOffersRetry`, `refreshFailed_theButtonIsSecondary`, `refreshFailedAndRetrying_theButtonWaits`, `refreshing_aloneShowsNothing`, `refreshFailedAgain_changesWhatIsSaid_untilThePathIsUpdated` |
| KB-7 | Compose UI test | `PathScreenTest.loadFailed_offersRetry_withoutStreakAndMinutes` |
| KB-7, bấm "Thử lại" thì hiện khung chờ rồi tải lại | Unit test có sẵn của T-018, và Compose UI test | `PathViewModelTest.retry_showsLoadingThenThePath` (trạng thái), `PathScreenTest.loading_saysSo_andShowsNoNumber` (màn vẽ khung chờ) |
| Lộ trình không có bài | Compose UI test | `PathScreenTest.pathWithoutLessons_saysSo_andOffersRetry`, `pathWithoutLessons_showsARetry_andItsFailure`, `stageWithoutLessons_isLeftOut` |
| KB-12, máy nhỏ và chữ 200% | Compose UI test 360 x 640 | `PathScrollTest.largestText_isWholeOnTheSmallestScreen`, `largestText_isWholeOnTheSmallestScreen_inEnglish`, `lockReason_largestText_isWholeOnTheSmallestScreen`, `smallestScreen_hasTheButtonInView` |
| KB-12, xoay máy | Compose UI test, dựng lại trạng thái | `PathScrollTest.turningThePhone_keepsThePlace`; `PathFrameTest.turningThePhone_keepsThePlace_andTheButtonIsReached`: sang khung ngang 640 x 360 và ngược lại |
| KB-12, trình đọc màn hình | Compose UI test | `PathScreenTest.screenReader_hearsWordTitleAndState`, `chineseInALessonTitle_hasItsFontAndLanguage`, `failedOrEmptyPath_isSaidByAScreenReader`, `emptyPathAgain_changesWhatIsSaid`, `lockedLesson_canBeTapped_othersCannot` (nhãn của cú chạm) |
| Vị trí theo thiết kế | Compose UI test | `PathScreenTest.rows_areWhereTheDesignHasThem` |
| Ảnh cùng tên thiết kế | Screenshot test | `PathScreen_default_light`, `PathScreen_default_dark`, `PathScreen_loading_light`, `PathScreen_error_light` |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi` | `PathScreen_default_small`, `PathScreen_loading_small`; chữ 200%: `PathScreen_default_large-font_small`, `PathScreen_refresh-failed_large-font_small`, `PathScreen_error_large-font_small` |
| Ảnh thêm, thiết kế không vẽ | Screenshot test | `PathScreen_retake_light`, `PathScreen_refresh-failed_light`, `PathScreen_refresh-retrying_dark`, `PathScreen_lock-reason_light`, `PathScreen_empty_light`, `PathScreen_default_en`; thẻ báo ở khung thấp: `PathScreen_refresh-failed_landscape`, `PathScreen_refresh-failed_large-font_short` |
| Ảnh đúng ý thiết kế | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở 17 ảnh chuẩn và bốn ảnh ghép do `scripts/design-compare.sh path` sinh ra. Khác biệt được phép ở mục 3.1 |
| Trình đọc màn hình thật | Kiểm tra thủ công (máy thật: TalkBack) | Làm khi T-020 đã nối màn vào app: nghe một bài đã xong, bài nổi bật, bài khóa, và `Snackbar` khi chạm bài khóa. Nghe thẻ báo ở ba lúc: thẻ hiện khi tiêu điểm đang ở chỗ khác; bấm "Thử lại" mà hỏng lần nữa (phải nghe lại câu lỗi, ở cả thẻ và trang trống); thẻ thay chỗ thanh đầu lúc tiêu điểm đang ở thanh đầu (khung ngang) |

Tám ảnh còn lại của gói thiết kế do bốn ticket sau vẽ:

- Ảnh thiết kế của ticket khác (T-023): `PathScreen_locked-previous_light`, `PathScreen_locked-score_light`
- Ảnh thiết kế của ticket khác (T-024): `PathScreen_review-due_light`
- Ảnh thiết kế của ticket khác (T-025): `PathScreen_locked-premium_light`
- Ảnh thiết kế của ticket khác (T-026): `CheckpointScreen_failed_light`, `CheckpointScreen_intro_light`, `CheckpointScreen_passed_light`, `CheckpointScreen_question_light`

So với thiết kế, sau `scripts/check.sh`:

```bash
scripts/design-compare.sh path
```

Script ghi bốn ảnh ghép và `summary.md` vào `docs/features/path/design/review/`, commit cùng PR (`docs/ops/design-workflow.md`, mục 6). Kết quả phải có: bốn ảnh của ticket này có tỉ lệ khác, gần với bảng ở mục 4.1; tám ảnh trên ghi "thiếu ảnh chuẩn screenshot", đúng như dự kiến. Tỉ lệ khác không chặn merge. Nó cao hơn mức lệch thật, vì ảnh thiết kế có thanh trạng thái 24 dp và thanh tab, còn ảnh của màn thì không.

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ 17 ảnh mới được thêm:

```bash
./gradlew :feature:path:recordRoborazziDebug :feature:path:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
```

**Ngoại lệ viết test trước:** 17 screenshot test nói trên. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung rỗng: không commit các ảnh đó.

**Đột biến đối chứng.** Phiên làm task chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Đổi được nhiều dòng một lượt khi chúng nhắm test khác nhau.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| p01, chạy lại | `PathScreen.kt` | `if (!uiState.path.isEmpty) {` | `if (true) {` | `PathScreenTest.pathWithoutLessons_saysSo_andOffersRetry` |
| p02, chạy lại | `RefreshNotice.kt` | `enabled = !retrying,` | `enabled = true,` | `PathScreenTest.refreshFailedAndRetrying_theButtonWaits` |
| p03, chạy lại | `PathScreen.kt` | `Spacer(modifier = Modifier.height(Sizes.topBar))` | `HomeTopBar(today = TodayProgress(streakDays = 0, minutes = 0, goalMinutes = 10))` | `PathScreenTest.loadFailed_offersRetry_withoutStreakAndMinutes` |
| p04, chạy lại | `StageHeader.kt` | `if (index < done)` | `if (index <= done)` | `PathScreenTest.segments_areFilledForPassedLessonsOnly` |
| p05, chạy lại | `StageHeader.kt` | `R.plurals.path_stage_lessons, total, done, total` | `R.plurals.path_stage_lessons, done, done, total` | `PathScreenTest.lessonCount_inEnglish_followsTheNumberOfLessons` |
| p06, chạy lại | `PathScreen.kt` | `RefreshNotice(uiState.refreshing, onRetry, modifier = it)` | `RefreshNotice(false, onRetry, modifier = it)` | `PathScreenTest.refreshFailedAndRetrying_theButtonWaits` |
| p07, chạy lại | `RefreshNotice.kt` | `style = AppButtonStyle.Secondary,` | `style = AppButtonStyle.Text,` | `PathScreenTest.refreshFailed_theButtonIsSecondary` |
| p08, chạy lại | `PathScreen.kt` | `currentOnDismissed()` | bỏ dòng | `PathScreenTest.lockNotice_isShownForAWhile_thenDismissed` |
| p09, chạy lại | `StageHeader.kt` | `return firstLesson?.hint ?: if` | `return firstLesson?.hint?.takeIf { it is LockHint.FinishStage } ?: if` | `PathScreenTest.lockedStage_saysWhatItsFirstLessonNeeds` |
| p10, chạy lại | `RefreshNotice.kt` | `modifier.semantics { if (retrying) stateDescription = loading },` | `modifier,` | `PathScreenTest.refreshFailedAndRetrying_theButtonWaits` |
| p11, chạy lại | `PathScreen.kt` | `notice = if (uiState.refreshFailed) (` | `notice = if (uiState.refreshFailed \|\| uiState.refreshing) (` | `PathScreenTest.refreshing_aloneShowsNothing` |
| p12, chạy lại | `RefreshNotice.kt` | `ONE_ROW_WIDTH = 230.dp` | `ONE_ROW_WIDTH = 100.dp` | `PathScrollTest.largestText_isWholeOnTheSmallestScreen_inEnglish` |
| p13, chạy lại | `PathRoute.kt` | `LifecycleStartEffect(viewModel) {`<br>`viewModel.onScreenStarted()`<br>`onStopOrDispose {}`<br>`}` | `LaunchedEffect(viewModel) { viewModel.onScreenStarted() }` | `PathRouteTest.path_isLoadedEachTimeTheScreenStarts` |
| p14, chạy lại | `PathRoute.kt` | `dropUnlessResumed { viewModel.onFeaturedLessonClick() }` | `{ viewModel.onFeaturedLessonClick() }` | `PathRouteTest.tapWhileLeaving_isIgnored` |
| p15, chạy lại | `PathRoute.kt` | `if (openLessonId != null) {`<br>`currentOnOpenLesson(openLessonId)` | `val now = (viewModel.uiState.value as? PathUiState.Ready)?.openLessonId`<br>`if (now != null) {`<br>`currentOnOpenLesson(now)` | `PathRouteRecreationTest.turningRightAfterATap_stillOpensTheLessonOnce` |
| p16, chạy lại | `PathRoute.kt` | `viewModel.onLessonOpened()` | bỏ dòng | `PathRouteTest.tap_opensTheLessonOnce` |
| p17 | `PathList.kt` | `listState.showWhole(index)` | bỏ dòng | `PathScrollTest.loadedPath_scrollsToTheNextLesson` |
| p18, chạy lại | `PathList.kt` | `rememberSaveable { mutableStateOf<String?>(null) }` | `remember { mutableStateOf<String?>(null) }` | `PathScrollTest.turningThePhone_keepsThePlace` |
| p19 | `PathList.kt` | `now.offset >= 0 && now.offset + now.size <= layoutInfo.viewportEndOffset` | `now.offset >= 0` | `PathScrollTest.nextLessonPartlyInView_scrolls` |
| p20, chạy lại | `PathList.kt` | `if (now != null && now.offset >= 0 && now.offset + now.size <= layoutInfo.viewportEndOffset) return` | bỏ dòng | `PathScrollTest.nextLessonInView_doesNotScroll` |
| p21 | `PathList.kt` | `if (free > 0) scrollToItem(index, -free / 2)` | bỏ dòng | `PathScrollTest.loadedPath_scrollsToTheNextLesson` |
| p22 | `PathList.kt` | `path.stages.filter { it.lessons.isNotEmpty() }.flatMap` | `path.stages.flatMap` | `PathScreenTest.stageWithoutLessons_isLeftOut` |
| p23 | `PathList.kt` | `if (status == LessonStatus.Done) RailPart.Done else RailPart.Todo` | `RailPart.Todo` | `PathScreenTest.rail_isPrimaryWhereLessonsArePassed` |
| p24, chạy lại | `Milestone.kt` | `{ if (!statusShown) stateDescription = statusText }` | `{}` | `PathScreenTest.screenReader_hearsWordTitleAndState` |
| p25, chạy lại | `Milestone.kt` | `if (locked) Modifier.clickable` | `if (locked \|\| status == LessonStatus.Done) Modifier.clickable` | `PathScreenTest.lockedLesson_canBeTapped_othersCannot` |
| p26 | `Milestone.kt` | `if (lesson.status is LessonStatus.Locked) scheme.outline else scheme.primary` | `scheme.outline` | `PathScreenTest.markers_haveTheColorsOfTheirState` |
| p27 | `Milestone.kt` | `Text(text = hanziInText(lesson.title), color = colors.onFocus` | `Text(text = lesson.title, color = colors.onFocus` | `PathScreenTest.chineseInALessonTitle_hasItsFontAndLanguage` |
| p28 | `Milestone.kt` | `Modifier.height(lineHeight)` | `Modifier.heightIn(max = lineHeight)` | `PathScreenTest.statusIcon_isInTheMiddleOfTheFirstLine` |
| p29, chạy lại | `LessonSyllables.kt` | `tones.mapNotNull(Tone::of).takeIf { it.size == tones.size }.orEmpty()` | `tones.mapNotNull(Tone::of).takeIf { it.size == tones.size }.orEmpty().ifEmpty { listOf(Tone.First) }` | `PathScreenTest.withoutTones_theMarkerIsPlain` |
| p30, chạy lại | `RefreshNotice.kt` | `LIST_SHARE = 0.5f` | `LIST_SHARE = 0f` | `PathFrameTest.halfAScreen_largestText_keepsRoomForTheList` |
| p31, chạy lại | `RefreshNotice.kt` | `>= forList -> NoticePlace.InsteadOfTopBar` | `>= forList -> NoticePlace.InList` | `PathFrameTest.notice_takesThePlaceOfTheTopBar_inALowFrame` |
| p32, chạy lại | `RefreshNotice.kt` | `else -> NoticePlace.InList` | `else -> NoticePlace.InsteadOfTopBar` | `PathFrameTest.notice_isTheStartOfTheList_inTheLowestFrame` |
| p33, chạy lại | `PathList.kt` | `if (!wasInView) return@LaunchedEffect` | bỏ dòng | `PathFrameTest.landscape_keepsRoomForTheList` |
| p34, chạy lại | `PathList.kt` | `listState.scrollToItem(index, size - listState.layoutInfo.viewportEndOffset)` | bỏ dòng | `PathFrameTest.button_staysInView_whenTheCardIsHigherThanTheList` |
| p35, chạy lại | `PathList.kt` | `KeepButtonInView(listState, index, noticePlace)` | bỏ dòng | `PathFrameTest.nextLessonInView_staysWhole_whenTheNoticeComes` |
| p36, chạy lại | `PathList.kt` | `KeepButtonInView(listState, index, noticePlace)` | bỏ dòng | `PathFrameTest.nextLessonInView_staysWhole_whenTheNoticeComes_largestText` |
| p37, chạy lại | `PathList.kt` | `shownLessonId = lessonId`<br>`listState.showWhole(index)` | `listState.showWhole(index)`<br>`shownLessonId = lessonId` | `PathScrollTest.newNextLesson_whileTheFingerScrolls_isNotScrolledToLater` |
| p38, chạy lại | `RefreshNotice.kt` | `textModifier.saidWhenItComes(retrying)` | `textModifier` | `PathScreenTest.failedOrEmptyPath_isSaidByAScreenReader` |
| p39, chạy lại | `PathScreen.kt` | `message = stringResource(R.string.path_error_message),`<br>`modifier = Modifier.saidWhenItComes(retrying),` | `message = stringResource(R.string.path_error_message),` | `PathScreenTest.failedOrEmptyPath_isSaidByAScreenReader` |
| p40, chạy lại | `PathScreen.kt` | `message = stringResource(R.string.path_empty_message),`<br>`modifier = Modifier.saidWhenItComes(retrying),` | `message = stringResource(R.string.path_empty_message),` | `PathScreenTest.failedOrEmptyPath_isSaidByAScreenReader` |
| p41, chạy lại | `Milestone.kt` | `onClickLabel = whyLocked` | `onClickLabel = null` | `PathScreenTest.lockedLesson_canBeTapped_othersCannot` |
| p42, chạy lại | `PathList.kt` | `rememberLazyListState()` | `remember { LazyListState() }` | `PathFrameTest.turningThePhone_keepsThePlace_andTheButtonIsReached` |
| p43, chạy lại | `PathScreen.kt` | `SnackbarHost(hostState = hostState, modifier = modifier)` | `SnackbarHost(hostState = hostState, modifier = modifier.height(Sizes.touch))` | `PathScrollTest.lockReason_largestText_isWholeOnTheSmallestScreen` |
| p44, chạy lại | `PathScreen.kt` | `modifier = Modifier.saidWhenItComes(retrying),`<br>`style = StateMessageStyle.Notice,` | `modifier = Modifier.saidWhenItComes(retrying).height(Sizes.touch),`<br>`style = StateMessageStyle.Notice,` | `PathScrollTest.largestText_isWholeOnTheSmallestScreen` |
| p45, chạy lại | `RefreshNotice.kt` | `Box(Modifier.clearAndSetSemantics {})` | `Box(Modifier)` | `PathScreenTest.refreshFailed_keepsThePath_andOffersRetry` |
| p46, chạy lại | `PathList.kt` | `except = belowButton` | `except = 0` | `PathFrameTest.button_staysInView_whenTheCardIsHigherThanTheList` |
| p47, chạy lại | `RefreshNotice.kt` | `saidWhenItComes(retrying)` | `saidWhenItComes(false)` | `PathScreenTest.refreshFailedAgain_changesWhatIsSaid_untilThePathIsUpdated` |
| p48, chạy lại | `PathScreen.kt` | `if (retrying) contentDescription = loading` | bỏ dòng | `PathScreenTest.refreshFailedAgain_changesWhatIsSaid_untilThePathIsUpdated` |
| p49, chạy lại | `PathScreen.kt` | `message = stringResource(R.string.path_error_message),`<br>`modifier = Modifier.saidWhenItComes(retrying),` | `message = stringResource(R.string.path_error_message),`<br>`modifier = Modifier.saidWhenItComes(false),` | `PathScreenTest.emptyPathAgain_changesWhatIsSaid` |
| p50, chạy lại | `PathScreen.kt` | `message = stringResource(R.string.path_empty_message),`<br>`modifier = Modifier.saidWhenItComes(retrying),` | `message = stringResource(R.string.path_empty_message),`<br>`modifier = Modifier.saidWhenItComes(false),` | `PathScreenTest.emptyPathAgain_changesWhatIsSaid` |
| p51, chạy lại | `PathList.kt` | `listState.showWhole(index)` | bỏ dòng | `PathFrameTest.newNextLesson_isWhole_whenTheNoticeGoes` |
| p52, chạy lại | `PathList.kt` | `KeepButtonInView(listState, index, noticePlace)` | bỏ dòng | `PathFrameTest.newNextLesson_hasItsButtonInView_whenTheNoticeGoes_andTheCardIsHigherThanTheList` |

**File test.** Viết nguyên văn:

`feature/path/src/test/resources/robolectric.properties`:

```properties
sdk=35
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScreenSamples.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.LocalHanziScale
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

internal fun item(
    number: Int,
    status: LessonStatus,
    title: String = "Bài số $number",
    hanzi: String = "东西",
    pinyin: String = "dōngxi",
    tones: List<Int> = listOf(1, 5),
    id: String = "l$number",
) = PathLessonItem(id, number, title, hanzi, pinyin, tones, status)

internal fun lockedAfter(lessonNumber: Int) = LessonStatus.Locked(LockHint.FinishLesson(lessonNumber))

/** Stage 2 and the locked stage 3 of `PathScreen_default`. In slice 1 the next lesson was not started yet. */
internal val DesignPath = PathContent(
    today = TodayProgress(streakDays = 5, minutes = 6, goalMinutes = 10),
    courseTitle = "HSK 1 (HSK 3.0)",
    stages = listOf(
        PathStage(
            id = "s2",
            number = 2,
            title = "Hỏi và trả lời",
            state = UnitState.CURRENT,
            lessons = listOf(
                item(1, LessonStatus.Done, "Tôi là học sinh", "学生", "xuésheng", listOf(2, 5)),
                item(2, LessonStatus.Done, "Bạn là giáo viên à?", "老师", "lǎoshī", listOf(3, 1)),
                item(3, LessonStatus.Open(minutes = 6), "Đây là cái gì?"),
                item(4, lockedAfter(3), "Người Trung Quốc", "人", "rén", listOf(2)),
                item(5, lockedAfter(4), "Hỏi về đồ vật", "什么", "shénme", listOf(2, 5)),
            ),
        ),
        PathStage(
            id = "s3",
            number = 3,
            title = "Cuộc sống quanh ta",
            state = UnitState.LOCKED,
            lessons = listOf(
                item(1, LessonStatus.Locked(LockHint.FinishStage(2)), "Ở trường", "书", "shū", listOf(1), id = "p1"),
                item(2, LessonStatus.Locked(LockHint.FinishStage(2)), "To và nhỏ", "大", "dà", listOf(4), id = "p2"),
            ),
        ),
    ),
    featured = FeaturedLesson("l3", LessonAction.START),
)

/** [DesignPath] with the next lesson failed once. */
internal val RetakePath = DesignPath.withLesson("l3") {
    it.copy(status = LessonStatus.NotPassed(scorePercent = 69, neededPercent = 80))
}.withLesson("l4") {
    it.copy(status = LessonStatus.Locked(LockHint.ScoreNeeded(lessonNumber = 3, neededPercent = 80)))
}.copy(featured = FeaturedLesson("l3", LessonAction.RETAKE))

/** One stage of [count] lessons; those before [next] are passed, those after it locked. */
internal fun longPath(next: Int?, count: Int = 30) = PathContent(
    today = DesignPath.today,
    courseTitle = DesignPath.courseTitle,
    stages = listOf(
        PathStage(
            id = "s1",
            number = 1,
            title = "Chặng dài",
            state = UnitState.CURRENT,
            lessons = (1..count).map { number ->
                when {
                    next == null || number < next -> item(number, LessonStatus.Done)
                    number == next -> item(number, LessonStatus.Open(minutes = 6))
                    else -> item(number, lockedAfter(number - 1))
                }
            },
        ),
    ),
    featured = next?.let { FeaturedLesson("l$it", LessonAction.START) },
)

internal fun PathContent.withLesson(id: String, change: (PathLessonItem) -> PathLessonItem) = copy(
    stages = stages.map { stage ->
        stage.copy(lessons = stage.lessons.map { if (it.id == id) change(it) else it })
    },
)

/** What the screen is drawn in. xxhdpi has 3 pixels for each dp. */
@Composable
internal fun PathFrame(
    darkTheme: Boolean = false,
    fontScale: Float = 1f,
    hanziScale: Float = 1f,
    content: @Composable () -> Unit,
) = CompositionLocalProvider(
    LocalDensity provides Density(density = 3f, fontScale = fontScale),
    LocalHanziScale provides hanziScale,
) { AppTheme(darkTheme = darkTheme, content = content) }

@Composable
internal fun StillPathScreen(uiState: PathUiState) = PathScreen(
    uiState = uiState,
    onRetry = {},
    onFeaturedLessonClick = {},
    onLockedLessonClick = {},
    onLockNoticeDismissed = {},
)

/** The window as it is drawn. Points are in dp from its top left corner. */
internal class Pixels(private val bitmap: Bitmap) {
    operator fun get(x: Float, y: Float): String =
        String.format("#%06X", bitmap.getPixel((x * 3).toInt(), (y * 3).toInt()) and 0xFFFFFF)

    /** Every color inside [bounds], which is in pixels. */
    fun colorsIn(bounds: Rect): Set<Int> = buildSet {
        for (x in bounds.left.toInt() until bounds.right.toInt()) {
            for (y in bounds.top.toInt() until bounds.bottom.toInt()) add(bitmap.getPixel(x, y))
        }
    }
}

internal fun ComposeContentTestRule.pixels(): Pixels {
    waitForIdle()
    val view = (this as AndroidComposeTestRule<*, *>).activity.let { (it as ComponentActivity).window.decorView }
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    runOnUiThread { view.draw(Canvas(bitmap).apply { drawColor(Color.WHITE) }) }
    return Pixels(bitmap)
}

/** [only], or every text in view, is whole, and no two of them overlap. */
internal fun ComposeContentTestRule.assertTextsFit(only: String? = null) {
    val matcher = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)
    // A text without any height is not out of view, but squeezed to nothing.
    val texts = onAllNodes(matcher, useUnmergedTree = true).fetchSemanticsNodes()
        .filter { it.layoutInfo.isPlaced && (it.boundsInRoot.height > 0 || it.size.height == 0) }
        .filter { only == null || it.name == only }
    val frameWidth = onRoot().fetchSemanticsNode().size.width
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("${node.name} is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        val needed = layout.multiParagraph.intrinsics.run {
            if (layout.lineCount == 1) maxIntrinsicWidth else minIntrinsicWidth
        }
        assertTrue("${node.name} needs $needed px, has ${node.size.width}", needed <= node.size.width)
        val left = node.positionInRoot.x
        assertTrue("${node.name} leaves the frame", left >= 0f && left + node.size.width <= frameWidth)
    }
    texts.forEachIndexed { index, node ->
        texts.drop(index + 1).forEach { other ->
            assertFalse("${node.name} and ${other.name} overlap", node.boundsInRoot.overlaps(other.boundsInRoot))
        }
    }
}

private val SemanticsNode.name: String get() = config.getOrNull(SemanticsProperties.Text)?.joinToString().orEmpty()
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/LessonSyllablesTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.designsystem.component.Tone
import org.junit.Assert.assertEquals
import org.junit.Test

class LessonSyllablesTest {
    private fun split(pinyin: String) = syllablesOf(pinyin).joinToString("|")

    @Test
    fun pinyin_isCutBeforeEachSyllable() {
        val words = listOf(
            "rén", "dōng|xi", "lǎo|shī", "xué|sheng", "Zhōng|guó", "shén|me", "kě|néng", "èr|shí", "nǚ|rén", "lǜ|sè",
            "xiàn|zài", "fàn|guǎn", "fāng|biàn", "wánr", "diàn|yǐng|yuàn", "duì|bu|qǐ",
        )
        words.forEach { assertEquals(it, split(it.replace("|", ""))) }
    }

    @Test
    fun apostrophe_startsASyllable() {
        assertEquals("Xī|ān", split("Xī'ān"))
        assertEquals("nǚ|ér", split("nǚ’ér"))
    }

    @Test
    fun decomposedMarks_areTheSame() {
        assertEquals("dōng|xi", split("do\u0304ngxi"))
    }

    @Test
    fun anythingElse_isNotCut() {
        listOf("", "nǐ hǎo", "东西", "ng", "dōngxi?", "'").forEach { assertEquals("", split(it)) }
    }

    @Test
    fun tones_areThoseOfTheServer() {
        // Not what the pinyin says: the app never reads a tone from it.
        val syllables = item(1, LessonStatus.Done, pinyin = "dōngxi", tones = listOf(4, 2)).coloredPinyin()

        assertEquals(listOf("dōng", "xi"), syllables.map { it.pinyin })
        assertEquals(listOf(Tone.Fourth, Tone.Second), syllables.map { it.tone })
    }

    @Test
    fun withoutOneToneForEachSyllable_thePinyinHasNoColor() {
        listOf(emptyList(), listOf(1), listOf(1, 5, 5), listOf(1, 6), listOf(0, 1)).forEach { tones ->
            assertEquals("$tones", 0, item(1, LessonStatus.Done, tones = tones).coloredPinyin().size)
        }
    }

    @Test
    fun unknownTone_hidesAllTones() {
        assertEquals(emptyList<Tone>(), item(1, LessonStatus.Done, tones = listOf(1, 6)).knownTones)
        assertEquals(listOf(Tone.First, Tone.Neutral), item(1, LessonStatus.Done).knownTones)
    }
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathFrameTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The page in the space that the bars of the system and the tabs leave, and what the notice does to the list. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w640dp-h891dp-xxhdpi")
class PathFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val uiState = mutableStateOf<PathUiState>(PathUiState.Loading)
    private val frame = mutableStateOf(NORMAL)
    private val fontScale = mutableStateOf(1f)

    private val content = @Composable {
        PathFrame(fontScale = fontScale.value, hanziScale = if (fontScale.value > 1f) 1.3f else 1f) {
            Box(modifier = Modifier.size(frame.value)) { StillPathScreen(uiState.value) }
        }
    }

    private fun show(path: PathContent, size: DpSize, font: Float = 1f) {
        frame.value = size
        fontScale.value = font
        uiState.value = PathUiState.Ready(path)
        composeRule.setContent(content)
        composeRule.waitForIdle()
    }

    /** As the phone does it: loads again behind the path, then fails. */
    private fun failToRefresh() {
        val ready = uiState.value as PathUiState.Ready
        listOf(ready.copy(refreshing = true), ready.copy(refreshFailed = true)).forEach {
            uiState.value = it
            composeRule.waitForIdle()
        }
    }

    private fun scrollTo(index: Int) = composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(index)

    private fun top(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.y

    private fun heightOf(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().size.height

    private fun topInList(lessonId: String) = top(PathTestTags.lesson(lessonId)) - top(PathTestTags.LIST)

    private val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
    private val lessonButton get() = composeRule.onNode(button and hasText("Thử lại").not())

    private fun assertWholeInList(what: String, node: SemanticsNode) {
        val list = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode()
        val (top, bottom) = node.positionInRoot.y to node.positionInRoot.y + node.size.height
        val (listTop, listBottom) = list.positionInRoot.y to list.positionInRoot.y + list.size.height
        // Places are rounded to whole pixels.
        val whole = top >= listTop - 1 && bottom <= listBottom + 1
        assertTrue("$what: $top to $bottom, list: $listTop to $listBottom", whole)
    }

    private fun assertButtonWhole() = assertWholeInList("button", lessonButton.fetchSemanticsNode())

    private fun assertCardWhole(id: String) =
        assertWholeInList("card", composeRule.onNodeWithTag(PathTestTags.lesson(id)).fetchSemanticsNode())

    /** What must hold in every frame, however low. */
    private fun assertUsableWithNotice(size: DpSize, font: Float) {
        show(RetakePath, size, font)
        failToRefresh()

        val listHeight = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode().size.height / 3
        assertTrue("list is $listHeight dp high", listHeight >= 96)
        // Header and 5 lessons, then header, 2 lessons and end of the locked stage.
        repeat(10) { index ->
            scrollTo(index)
            composeRule.assertTextsFit()
        }
        scrollTo(3)
        lessonButton.performScrollTo()
        assertButtonWhole()

        // The reader of another lesson stays there.
        uiState.value = PathUiState.Ready(longPath(next = 20))
        composeRule.waitForIdle()
        scrollTo(3)
        val before = topInList("l3")
        failToRefresh()
        assertEquals(before, topInList("l3"), 1f)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        composeRule.waitForIdle()
        assertEquals(before, topInList("l3"), 1f)
    }

    @Test
    fun smallPhone_largestText_keepsRoomForTheList() {
        assertUsableWithNotice(SMALL, font = 2f)
    }

    @Test
    fun landscape_keepsRoomForTheList() {
        assertUsableWithNotice(LANDSCAPE, font = 1f)
    }

    @Test
    fun landscape_largestText_keepsRoomForTheList() {
        assertUsableWithNotice(LANDSCAPE, font = 2f)
    }

    @Test
    fun halfAScreen_largestText_keepsRoomForTheList() {
        assertUsableWithNotice(HALF, font = 2f)
    }

    @Test
    fun notice_isBelowTheTopBar_whenThereIsRoom() {
        show(DesignPath, NORMAL)
        failToRefresh()

        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.REFRESH_NOTICE).assertIsDisplayed()
        assertTrue(top(PathTestTags.TOP_BAR) < top(PathTestTags.REFRESH_NOTICE))
        assertTrue(top(PathTestTags.REFRESH_NOTICE) < top(PathTestTags.LIST))
    }

    @Test
    fun notice_takesThePlaceOfTheTopBar_inALowFrame() {
        show(longPath(next = 20), LANDSCAPE)
        failToRefresh()

        // In view while the list is far from its start.
        composeRule.onNodeWithTag(PathTestTags.REFRESH_NOTICE).assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.TOP_BAR).assertCountEquals(0)

        uiState.value = PathUiState.Ready(longPath(next = 20))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
    }

    @Test
    fun notice_isTheStartOfTheList_inTheLowestFrame() {
        show(longPath(next = null), HALF, font = 2f)
        failToRefresh()

        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.REFRESH_NOTICE).assertIsDisplayed()
        scrollTo(5)
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
    }

    @Test
    fun nextLessonInView_staysWhole_whenTheNoticeComes() {
        // Lesson 8 ends at 96 + 7 * 80 + 160 = 816 in a list of 835, so the notice would cover the end of it.
        show(longPath(next = 8), NORMAL)
        assertCardWhole("l8")
        assertEquals(96f + 7 * 80, topInList("l8") / 3, 1f)

        failToRefresh()
        assertCardWhole("l8")
        assertButtonWhole()
    }

    @Test
    fun nextLessonInView_staysWhole_whenTheNoticeComes_largestText() {
        show(longPath(next = 12), NORMAL, font = 2f)
        // To the end of the list, where the notice takes its room.
        val list = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode().size.height
        val card = composeRule.onNodeWithTag(PathTestTags.lesson("l12")).fetchSemanticsNode().size.height
        scrollBy(topInList("l12") - (list - card))
        assertCardWhole("l12")

        failToRefresh()
        assertCardWhole("l12")
        assertButtonWhole()
    }

    @Test
    fun button_staysInView_whenTheCardIsHigherThanTheList() {
        show(longPath(next = 12), LANDSCAPE, font = 2f)
        // No farther than needed: the ground below the button stays out of view.
        lessonButton.performScrollTo()
        assertButtonWhole()
        val before = heightOf(PathTestTags.LIST)

        failToRefresh()
        val list = heightOf(PathTestTags.LIST)
        val card = heightOf(PathTestTags.lesson("l12"))
        assertTrue("list: $before, with the notice $list, card: $card", list < before && list < card)
        assertButtonWhole()
    }

    /** The path is updated and has a new next lesson: the notice goes, and the card of that lesson comes, at once. */
    private fun updateTo(next: Int) {
        uiState.value = PathUiState.Ready(longPath(next = next))
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
    }

    @Test
    fun newNextLesson_isWhole_whenTheNoticeGoes() {
        show(longPath(next = 12), NORMAL)
        failToRefresh()

        updateTo(next = 20)
        assertCardWhole("l20")
        assertButtonWhole()
    }

    /** The row was in view, so the scroll to the new card and the one that keeps its button in view both run. */
    @Test
    fun newNextLesson_hasItsButtonInView_whenTheNoticeGoes_andTheCardIsHigherThanTheList() {
        show(longPath(next = 12), LANDSCAPE, font = 2f)
        failToRefresh()
        scrollTo(13)
        assertCardWhole("l13")

        updateTo(next = 13)
        val list = heightOf(PathTestTags.LIST)
        val card = heightOf(PathTestTags.lesson("l13"))
        assertTrue("list: $list, card: $card", list < card)
        assertButtonWhole()
    }

    /** From the portrait frame to the landscape one and back, as the same composition and as a new one. */
    @Test
    fun turningThePhone_keepsThePlace_andTheButtonIsReached() {
        val tester = StateRestorationTester(composeRule)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        tester.setContent(content)
        composeRule.waitForIdle()
        scrollTo(3)
        val before = topInList("l3")

        listOf(WIDE, NORMAL).forEach { size ->
            frame.value = size
            composeRule.waitForIdle()
            assertEquals(before, topInList("l3"), 1f)
        }
        frame.value = WIDE
        tester.emulateSavedInstanceStateRestore()
        assertEquals(before, topInList("l3"), 1f)

        scrollTo(20)
        lessonButton.performScrollTo()
        assertButtonWhole()
    }

    private fun scrollBy(pixels: Float) {
        val scroll = composeRule.onNodeWithTag(PathTestTags.LIST).fetchSemanticsNode()
            .config[SemanticsActions.ScrollBy].action!!
        composeRule.runOnUiThread { scroll(0f, pixels) }
        composeRule.waitForIdle()
    }

    private companion object {
        /** 411 x 891 without the bar at the top and the tabs, as good as. */
        val NORMAL = DpSize(411.dp, 891.dp)

        /** 360 x 640 without the bar at the top (24) and the tabs (80). */
        val SMALL = DpSize(360.dp, 536.dp)
        val WIDE = DpSize(640.dp, 360.dp)

        /** [WIDE] without the bar at the top and the tabs. */
        val LANDSCAPE = DpSize(640.dp, 256.dp)

        /** Two apps below each other. */
        val HALF = DpSize(360.dp, 300.dp)
    }
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathRouteTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import android.os.Bundle
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.LearningPath
import com.vglstudio.tuthanh.core.api.PathRepository
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import java.time.Duration
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** [PathRoute] with the real [PathViewModel], on a lifecycle that the test moves. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathRouteTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val server = CountingPathRepository()
    private val viewModel = PathViewModel(server, NetworkAlwaysThere, RecordingAppLogger())
    private val owner = object : LifecycleOwner {
        override val lifecycle = LifecycleRegistry(this)
    }
    private val opened = mutableListOf<String>()

    private fun moveTo(state: Lifecycle.State) {
        composeRule.runOnUiThread { owner.lifecycle.currentState = state }
        composeRule.waitForIdle()
    }

    private fun show() = composeRule.setContent {
        CompositionLocalProvider(LocalLifecycleOwner provides owner) {
            AppTheme { PathRoute(onOpenLesson = { opened += it }, viewModel = viewModel) }
        }
    }

    private val openLessonId get() = (viewModel.uiState.value as PathUiState.Ready).openLessonId

    @Test
    fun path_isLoadedEachTimeTheScreenStarts() {
        moveTo(Lifecycle.State.CREATED)
        show()
        composeRule.waitForIdle()
        assertEquals(0, server.loads)

        moveTo(Lifecycle.State.RESUMED)
        assertEquals(1, server.loads)

        // Behind a dialog of another app the screen is paused, not stopped: nothing could have changed.
        moveTo(Lifecycle.State.STARTED)
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(1, server.loads)

        // To the background and back.
        moveTo(Lifecycle.State.CREATED)
        assertEquals(1, server.loads)
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(2, server.loads)
    }

    @Test
    fun tap_opensTheLessonOnce() {
        moveTo(Lifecycle.State.RESUMED)
        show()

        composeRule.onNodeWithText("Học").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("l1"), opened)
        assertNull(openLessonId)

        // Back from the lesson.
        moveTo(Lifecycle.State.CREATED)
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(listOf("l1"), opened)

        composeRule.onNodeWithText("Học").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("l1", "l1"), opened)
    }

    @Test
    fun tapWhileLeaving_isIgnored() {
        moveTo(Lifecycle.State.RESUMED)
        show()
        moveTo(Lifecycle.State.STARTED)

        composeRule.onNodeWithText("Học").performClick()
        composeRule.waitForIdle()
        moveTo(Lifecycle.State.RESUMED)
        assertEquals(emptyList<String>(), opened)
    }

    @Test
    fun tapOnALockedLesson_saysWhy_andOpensNothing() {
        moveTo(Lifecycle.State.RESUMED)
        show()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Xong bài 2 để mở").performClick()
        composeRule.mainClock.advanceTimeBy(1_000)
        assertEquals(LockHint.FinishLesson(2), (viewModel.uiState.value as PathUiState.Ready).lockNotice?.hint)

        composeRule.mainClock.advanceTimeBy(10_000)
        assertNull((viewModel.uiState.value as PathUiState.Ready).lockNotice)
        assertEquals(emptyList<String>(), opened)
    }
}

/**
 * The phone is turned right after a tap, before the screen could navigate. In real activities, because the order of
 * the effects of the new one is what matters. They share the [PathViewModel], as its store does.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathRouteRecreationTest {
    @After
    fun tearDown() = RouteHost.opened.clear()

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))

    @Test
    fun turningRightAfterATap_stillOpensTheLessonOnce() {
        val server = CountingPathRepository()
        RouteHost.viewModel = PathViewModel(server, NetworkAlwaysThere, RecordingAppLogger())
        val controller = Robolectric.buildActivity(PathRouteTestActivity::class.java).setup()
        idle()
        val first = controller.get()

        RouteHost.viewModel.onFeaturedLessonClick()
        // Control: the first activity had no time to open it.
        assertEquals(emptyList<String>(), RouteHost.opened)
        controller.recreate()
        idle()

        assertNotSame(first, controller.get())
        assertEquals(2, server.loads)
        assertEquals(listOf("l1"), RouteHost.opened)
        assertNull((RouteHost.viewModel.uiState.value as PathUiState.Ready).openLessonId)
    }
}

/** What the activities of [PathRouteRecreationTest] share. */
private object RouteHost {
    lateinit var viewModel: PathViewModel
    val opened = mutableListOf<String>()
}

/** Not in the manifest: Robolectric builds it all the same. */
class PathRouteTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme { PathRoute(onOpenLesson = { RouteHost.opened += it }, viewModel = RouteHost.viewModel) }
        }
    }
}

private class CountingPathRepository : PathRepository {
    var loads = 0
        private set

    override suspend fun loadPath(): ApiResult<LearningPath> {
        loads++
        return ApiResult.Success(pathBeforeLesson1())
    }
}

private object NetworkAlwaysThere : NetworkStatus {
    override val dialogShown = MutableStateFlow(false)
    override val recovered = MutableSharedFlow<Unit>()
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScreenScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images (Roborazzi). `default`, `loading` and `error` have the name of a design image in
 * docs/features/path/design/screens/ (ADR-0020). They differ from it where README.md of the design says so: the
 * button and the minutes of slice 1, no row that skips the stage yet, no streak on an error; the tabs belong to the
 * app. Skeleton and spinner move forever, so the clock stands still at a fixed time.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathScreenScreenshotTest {
    @Test
    fun default_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_light.png")
    }

    @Test
    fun default_dark() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath), darkTheme = true)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_dark.png")
    }

    @Test
    fun loading_light() = runComposeUiTest {
        showStill(PathUiState.Loading)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_loading_light.png")
    }

    @Test
    fun error_light() = runComposeUiTest {
        showStill(PathUiState.LoadFailed)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_error_light.png")
    }

    @Test
    fun retake_light() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_retake_light.png")
    }

    @Test
    fun refreshFailed_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath, refreshFailed = true))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_light.png")
    }

    @Test
    fun refreshRetrying_dark() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath, refreshing = true, refreshFailed = true), darkTheme = true)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-retrying_dark.png")
    }

    @Test
    fun lockReason_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath, lockNotice = LockNotice("l4", LockHint.FinishLesson(3))))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_lock-reason_light.png")
    }

    @Test
    fun empty_light() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null)))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_empty_light.png")
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun default_en() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_en.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun default_small() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_small.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun loading_small() = runComposeUiTest {
        showStill(PathUiState.Loading)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_loading_small.png")
    }

    /** The most that is on the page at once, at the largest font of Android and of the Chinese characters. */
    @Test
    @Config(qualifiers = SMALL)
    fun refreshFailed_largeFont_small() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath, refreshFailed = true), fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_large-font_small.png")
    }

    /** [SMALL] without the bar at the top of the phone and the tabs: the notice is in place of the top bar. */
    @Test
    @Config(qualifiers = "vi-w360dp-h536dp-xxhdpi")
    fun refreshFailed_largeFont_short() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath, refreshFailed = true), fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_large-font_short.png")
    }

    /** The same on a phone of 640 x 360. */
    @Test
    @Config(qualifiers = "vi-w640dp-h256dp-land-xxhdpi")
    fun refreshFailed_landscape() = runComposeUiTest {
        showStill(PathUiState.Ready(RetakePath, refreshFailed = true))
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_refresh-failed_landscape.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun default_largeFont_small() = runComposeUiTest {
        showStill(PathUiState.Ready(DesignPath), fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_default_large-font_small.png")
    }

    @Test
    @Config(qualifiers = SMALL)
    fun error_largeFont_small() = runComposeUiTest {
        showStill(PathUiState.LoadFailed, fontScale = 2f)
        onRoot().captureRoboImage("src/test/screenshots/PathScreen_error_large-font_small.png")
    }

    private fun ComposeUiTest.showStill(uiState: PathUiState, darkTheme: Boolean = false, fontScale: Float = 1f) {
        mainClock.autoAdvance = false
        setContent {
            PathFrame(darkTheme, fontScale, hanziScale = if (fontScale > 1f) 1.3f else 1f) {
                StillPathScreen(uiState)
            }
        }
        mainClock.advanceTimeBy(CLOCK_MILLIS)
    }

    private companion object {
        const val SMALL = "vi-w360dp-h640dp-xxhdpi"

        /** The skeleton is in its full color then. */
        const val CLOCK_MILLIS = 800L
    }
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.UnitState
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButtonTestTags
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val uiState = mutableStateOf<PathUiState>(PathUiState.Loading)
    private val calls = mutableListOf<String>()

    private fun show(state: PathUiState) {
        uiState.value = state
        composeRule.setContent {
            PathFrame {
                PathScreen(
                    uiState = uiState.value,
                    onRetry = { calls += "retry" },
                    onFeaturedLessonClick = { calls += "featured" },
                    onLockedLessonClick = { calls += "locked $it" },
                    onLockNoticeDismissed = { calls += "dismissed" },
                )
            }
        }
    }

    /**
     * With the clock stopped, a new state is seen only after the main thread ran, and a layout that changed waits for
     * the next frame of the window.
     */
    private fun advance(millis: Long) {
        ShadowLooper.idleMainLooper()
        composeRule.mainClock.advanceTimeBy(millis)
        ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS)
    }

    private fun change(state: PathUiState) = composeRule.runOnIdle { uiState.value = state }

    private fun lesson(id: String) = composeRule.onNodeWithTag(PathTestTags.lesson(id))

    private val buttons = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    @Test
    fun loading_saysSo_andShowsNoNumber() {
        composeRule.mainClock.autoAdvance = false
        show(PathUiState.Loading)

        composeRule.onNodeWithContentDescription("Đang tải").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.TOP_BAR).assertCountEquals(0)
    }

    @Test
    fun loadFailed_offersRetry_withoutStreakAndMinutes() {
        show(PathUiState.LoadFailed)

        composeRule.onNodeWithText("Không tải được lộ trình").assertIsDisplayed()
        composeRule.onNodeWithText("Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn.").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.TOP_BAR).assertCountEquals(0)
        composeRule.onAllNodesWithText("ngày", substring = true).assertCountEquals(0)
        composeRule.onAllNodesWithText("phút", substring = true).assertCountEquals(0)

        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(listOf("retry"), calls)
    }

    @Test
    fun ready_showsTodayAndTheStage() {
        show(PathUiState.Ready(DesignPath))

        composeRule.onNodeWithContentDescription("Chuỗi 5 ngày").assertIsDisplayed()
        composeRule.onNodeWithText("5 ngày", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Hôm nay 6/10 phút").assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(0.6f, 0f..1f))).assertIsDisplayed()
        composeRule.onNodeWithText("HSK 1 (HSK 3.0) · Chặng 2").assertIsDisplayed()
        composeRule.onNodeWithText("Hỏi và trả lời").assertIsDisplayed().assert(isHeading())
        composeRule.onNodeWithText("2/5 bài").assertIsDisplayed()
    }

    @Test
    fun pastTheGoal_minutesGrow_andTheBarIsFull() {
        show(PathUiState.Ready(DesignPath.copy(today = TodayProgress(streakDays = 0, minutes = 12, goalMinutes = 10))))

        composeRule.onNodeWithText("Hôm nay 12/10 phút").assertIsDisplayed()
        composeRule.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo(1f, 0f..1f))).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Chuỗi 0 ngày").assertIsDisplayed()
    }

    @Test
    fun rows_areWhereTheDesignHasThem() {
        show(PathUiState.Ready(DesignPath))

        // The design has a status bar of 24 above, which the app adds outside of the screen.
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertHeightIsEqualTo(56.dp)
        listOf("l1" to (152 to 80), "l2" to (232 to 80), "l3" to (312 to 160), "l4" to (472 to 88), "l5" to (560 to 88))
            .forEach { (id, place) ->
                lesson(id).assertTopPositionInRootIsEqualTo(place.first.dp).assertHeightIsEqualTo(place.second.dp)
            }
        // The row that skips a stage comes with a later slice, so the locked stage is 68 higher.
        lesson("p1").assertTopPositionInRootIsEqualTo(708.dp).assertHeightIsEqualTo(68.dp)
    }

    @Test
    fun segments_areFilledForPassedLessonsOnly() {
        show(PathUiState.Ready(RetakePath))

        val pixels = composeRule.pixels()
        val colors = composeRule.onAllNodesWithTag(PathTestTags.SEGMENT).fetchSemanticsNodes().map {
            val center = it.boundsInRoot.center
            pixels[center.x / 3, center.y / 3]
        }
        assertEquals(listOf(PRIMARY, PRIMARY, TRACK, TRACK, TRACK), colors)
    }

    @Test
    fun screenReader_hearsWordTitleAndState() {
        show(PathUiState.Ready(DesignPath))

        lesson("l1").assertTextEquals("学生", "xuésheng", "Tôi là học sinh", "Đã xong")
        lesson("l3").assertTextEquals("东西", "dōngxi", "Đây là cái gì?", "6 phút")
        lesson("l4").assertTextEquals("人", "rén", "Người Trung Quốc", "Xong bài 3 để mở")
        // The reason is only drawn at the top of a locked stage, so its lessons say it.
        lesson("p1").assertTextEquals("书", "shū", "Ở trường")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Xong chặng 2 để mở"))
        composeRule.onNodeWithText("Chặng 3").assertTextEquals("Chặng 3", "Xong chặng 2 để mở").assert(isHeading())
    }

    /** Else a screen reader says the Chinese characters in Vietnamese. */
    @Test
    fun chineseInALessonTitle_hasItsFontAndLanguage() {
        val title = "Chữ 人 và 口"
        val path = listOf("l1", "l3").fold(DesignPath) { path, id -> path.withLesson(id) { it.copy(title = title) } }
        show(PathUiState.Ready(path))

        listOf("l1", "l3").forEach { id ->
            val spoken = lesson(id).fetchSemanticsNode().config[SemanticsProperties.Text].single { it.text == title }
            val chinese = spoken.spanStyles
                .filter { it.item.localeList == LocaleList("zh-Hans") && it.item.fontFamily != null }
                .map { title.substring(it.start, it.end) }
            assertEquals(id, listOf("人", "口"), chinese)
        }
    }

    @Test
    fun everyLockReason_hasItsText() {
        val hints = listOf(
            LockHint.FinishLesson(3) to "Xong bài 3 để mở",
            LockHint.FinishStage(2) to "Xong chặng 2 để mở",
            LockHint.ScoreNeeded(lessonNumber = 3, neededPercent = 80) to "Cần 80% ở bài 3",
            LockHint.PaidPlan to "Có trong gói trả phí",
            LockHint.Unknown to "Chưa mở",
        )
        show(PathUiState.Ready(DesignPath))

        hints.forEach { (hint, text) ->
            val path = DesignPath.withLesson("l4") { it.copy(status = LessonStatus.Locked(hint)) }
            change(PathUiState.Ready(path))
            lesson("l4").assertTextEquals("人", "rén", "Người Trung Quốc", text)
        }
    }

    @Test
    fun lockedStage_saysWhatItsFirstLessonNeeds() {
        val paid = DesignPath.withLesson("p1") { it.copy(status = LessonStatus.Locked(LockHint.PaidPlan)) }
        show(PathUiState.Ready(paid))
        composeRule.onNodeWithText("Chặng 3").assertTextEquals("Chặng 3", "Có trong gói trả phí")

        // Never the title of a stage that is open.
        composeRule.onAllNodesWithText("Cuộc sống quanh ta").assertCountEquals(0)
    }

    @Test
    fun onlyTheNextLesson_hasAButton() {
        show(PathUiState.Ready(DesignPath))

        composeRule.onAllNodes(buttons).assertCountEquals(1)
        composeRule.onNode(buttons).assertTextEquals("Học").performClick()
        assertEquals(listOf("featured"), calls)
    }

    @Test
    fun failedLesson_hasItsScoreAndRetake() {
        show(PathUiState.Ready(RetakePath))

        lesson("l3").assertTextEquals("东西", "dōngxi", "Đây là cái gì?", "Được 69%, cần 80%")
        composeRule.onNode(buttons).assertTextEquals("Học lại")
        lesson("l4").assertTextEquals("人", "rén", "Người Trung Quốc", "Cần 80% ở bài 3")
    }

    @Test
    fun lockedLesson_canBeTapped_othersCannot() {
        val path = DesignPath.withLesson("l2") { it.copy(status = LessonStatus.Open(minutes = 4)) }
        show(PathUiState.Ready(path))

        lesson("l1").assertHasNoClickAction()
        lesson("l2").assertHasNoClickAction()
        lesson("l3").assertHasNoClickAction()
        // A screen reader says what the tap is for, not only that there is one.
        listOf("l4", "p1").forEach { id ->
            val click = lesson(id).fetchSemanticsNode().config[SemanticsActions.OnClick]
            assertEquals("Xem lý do chưa mở", click.label)
        }
        lesson("l4").assertHasClickAction().performClick()
        lesson("p1").assertHasClickAction().performClick()
        assertEquals(listOf("locked l4", "locked p1"), calls)
    }

    @Test
    fun lockNotice_isShownForAWhile_thenDismissed() {
        show(PathUiState.Ready(DesignPath))
        composeRule.mainClock.autoAdvance = false
        uiState.value = PathUiState.Ready(DesignPath, lockNotice = LockNotice("p1", LockHint.PaidPlan))
        advance(1_000)

        composeRule.onNodeWithText("Có trong gói trả phí").assertIsDisplayed()
        assertEquals(emptyList<String>(), calls)

        advance(10_000)
        assertEquals(listOf("dismissed"), calls)
        composeRule.onAllNodesWithText("Có trong gói trả phí").assertCountEquals(0)
    }

    @Test
    fun secondLockNotice_replacesTheFirst() {
        show(PathUiState.Ready(DesignPath))
        composeRule.mainClock.autoAdvance = false
        uiState.value = PathUiState.Ready(DesignPath, lockNotice = LockNotice("p1", LockHint.PaidPlan))
        advance(1_000)
        uiState.value = PathUiState.Ready(DesignPath, lockNotice = LockNotice("p2", LockHint.Unknown))
        advance(1_000)

        composeRule.onNodeWithText("Chưa mở").assertIsDisplayed()
        composeRule.onAllNodesWithText("Có trong gói trả phí").assertCountEquals(0)
        assertEquals(emptyList<String>(), calls)
    }

    @Test
    fun refreshing_aloneShowsNothing() {
        show(PathUiState.Ready(DesignPath, refreshing = true))

        lesson("l3").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
        composeRule.onAllNodesWithTag(PrimaryButtonTestTags.SPINNER, useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun refreshFailed_keepsThePath_andOffersRetry() {
        show(PathUiState.Ready(DesignPath, refreshFailed = true))

        composeRule.onNodeWithText("Chưa cập nhật được lộ trình").assertIsDisplayed()
        lesson("l3").assertIsDisplayed()
        composeRule.onNodeWithText("Thử lại").performClick()
        assertEquals(listOf("retry"), calls)
    }

    @Test
    fun refreshFailedAndRetrying_theButtonWaits() {
        show(PathUiState.Ready(DesignPath, refreshing = true, refreshFailed = true))

        val waits = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Đang tải")
        composeRule.onNodeWithText("Thử lại").assertIsDisplayed().assertIsNotEnabled().assert(waits).performClick()
        assertEquals(emptyList<String>(), calls)

        change(PathUiState.Ready(DesignPath, refreshFailed = true))
        val noState = SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription)
        composeRule.onNodeWithText("Thử lại").assertIsEnabled().assert(noState)
    }

    /** The answer to "Thử lại" comes where the focus of a screen reader is not. */
    @Test
    fun failedOrEmptyPath_isSaidByAScreenReader() {
        val empty = PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null))
        show(PathUiState.Ready(DesignPath, refreshFailed = true))
        composeRule.onNodeWithText("Chưa cập nhật được lộ trình").assert(saidWhenItComes)

        listOf(
            PathUiState.LoadFailed to "Không tải được lộ trình",
            empty to "Chưa có bài học",
            empty.copy(refreshFailed = true) to "Không tải được lộ trình",
        ).forEach { (state, title) ->
            change(state)
            composeRule.onNodeWithText(title).assert(saidWhenItComes)
        }
    }

    private val saidWhenItComes =
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)

    /** The description, or else the first text, of the only part that a screen reader says when it changes. */
    private fun said(): String = composeRule.onNode(saidWhenItComes).fetchSemanticsNode().config.run {
        getOrNull(SemanticsProperties.ContentDescription)?.single() ?: this[SemanticsProperties.Text].first().text
    }

    /** What [said] is at [state] and after two more tries, and while each of them runs. */
    private fun saidInTwoTries(state: PathUiState.Ready): List<String> {
        // The button of a page without lessons has a spinner that never rests.
        composeRule.mainClock.autoAdvance = false
        return listOf(false, true, false, true, false).map { refreshing ->
            uiState.value = state.copy(refreshing = refreshing)
            advance(100)
            said()
        }
    }

    /** The same failure twice: a text that does not change in between gives a screen reader nothing new to say. */
    @Test
    fun refreshFailedAgain_changesWhatIsSaid_untilThePathIsUpdated() {
        val failed = PathUiState.Ready(DesignPath, refreshFailed = true)
        show(failed)

        val error = "Chưa cập nhật được lộ trình"
        assertEquals(listOf(error, "Đang tải", error, "Đang tải", error), saidInTwoTries(failed))
        // Only what is said changes, not what is drawn.
        uiState.value = failed.copy(refreshing = true)
        advance(100)
        composeRule.onNodeWithText(error).assertIsDisplayed()

        uiState.value = PathUiState.Ready(DesignPath)
        advance(100)
        lesson("l3").assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.REFRESH_NOTICE).assertCountEquals(0)
        composeRule.onAllNodes(saidWhenItComes).assertCountEquals(0)
    }

    @Test
    fun emptyPathAgain_changesWhatIsSaid() {
        val empty = PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null))
        show(empty)

        listOf(
            empty to "Chưa có bài học",
            empty.copy(refreshFailed = true) to "Không tải được lộ trình",
        ).forEach { (state, title) ->
            assertEquals(listOf(title, "Đang tải", title, "Đang tải", title), saidInTwoTries(state))
        }
    }

    /** As in the card of the design that has a button: it does not compete with the button of the next lesson. */
    @Test
    fun refreshFailed_theButtonIsSecondary() {
        show(PathUiState.Ready(DesignPath, refreshFailed = true))

        // Between the left side of the button and its text.
        val button = composeRule.onNodeWithText("Thử lại").fetchSemanticsNode().boundsInRoot
        assertEquals(PRIMARY_CONTAINER, composeRule.pixels()[button.left / 3 + 6f, button.center.y / 3])
    }

    @Test
    @Config(qualifiers = "en-w411dp-h891dp-xxhdpi")
    fun lessonCount_inEnglish_followsTheNumberOfLessons() {
        show(PathUiState.Ready(longPath(next = 2, count = 5)))
        composeRule.onNodeWithText("1/5 lessons").assertIsDisplayed()

        change(PathUiState.Ready(longPath(next = null, count = 1)))
        composeRule.onNodeWithText("1/1 lesson").assertIsDisplayed()
    }

    @Test
    fun pathWithoutLessons_saysSo_andOffersRetry() {
        val emptyStage = DesignPath.stages.first().copy(lessons = emptyList())
        listOf(emptyList(), listOf(emptyStage)).forEachIndexed { index, stages ->
            val path = PathUiState.Ready(DesignPath.copy(stages = stages, featured = null))
            if (index == 0) show(path) else change(path)

            composeRule.onNodeWithText("Chưa có bài học").assertIsDisplayed()
            composeRule.onNodeWithText("5 ngày", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText("Thử lại").performClick()
            assertEquals(index + 1, calls.size)
        }
        assertEquals(setOf("retry"), calls.toSet())
    }

    @Test
    fun pathWithoutLessons_showsARetry_andItsFailure() {
        val path = PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null))
        show(path.copy(refreshFailed = true))
        composeRule.onNodeWithText("Không tải được lộ trình").assertIsDisplayed()
        composeRule.onAllNodesWithText("Thử lại").assertCountEquals(1)

        composeRule.mainClock.autoAdvance = false
        uiState.value = path.copy(refreshing = true)
        advance(100)
        composeRule.onNodeWithText("Chưa có bài học").assertIsDisplayed()
        composeRule.onNodeWithTag(PrimaryButtonTestTags.SPINNER, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun stageWithoutLessons_isLeftOut() {
        val empty = PathStage("s9", number = 1, title = "Chặng rỗng", state = UnitState.CURRENT, lessons = emptyList())
        show(PathUiState.Ready(DesignPath.copy(stages = listOf(empty) + DesignPath.stages)))

        composeRule.onAllNodesWithText("Chặng rỗng").assertCountEquals(0)
        composeRule.onNodeWithText("Hỏi và trả lời").assertIsDisplayed()
    }

    @Test
    fun rail_isPrimaryWhereLessonsArePassed() {
        show(PathUiState.Ready(DesignPath))

        // Points on the line, in the gaps between two markers.
        val pixels = composeRule.pixels()
        assertEquals("above the first", BACKGROUND, pixels[52f, 156f])
        assertEquals("l1 to l2", PRIMARY, pixels[52f, 228f])
        assertEquals("l1 to l2", PRIMARY, pixels[52f, 238f])
        assertEquals("l2 to l3", PRIMARY, pixels[52f, 308f])
        assertEquals("in the card, above", ON_FOCUS_VARIANT, pixels[52f, 330f])
        assertEquals("in the card, below", ON_FOCUS_VARIANT, pixels[52f, 460f])
        assertEquals("l3 to l4", OUTLINE, pixels[52f, 480f])
        assertEquals("l4 to l5", OUTLINE, pixels[52f, 555f])
        assertEquals("below the last", BACKGROUND, pixels[52f, 642f])
        assertEquals("above the first of the next stage", SURFACE_VARIANT, pixels[52f, 711f])
        assertEquals("p1 to p2", OUTLINE, pixels[52f, 774f])
    }

    @Test
    fun markers_haveTheColorsOfTheirState() {
        show(PathUiState.Ready(DesignPath.withLesson("l2") { it.copy(status = LessonStatus.Open(minutes = 4)) }))

        // The tile is 56 high, in the middle of its row: its border is 27.5 above the middle, and 20 above is between
        // the border and the lines of the tones.
        fun middle(id: String) = lesson(id).fetchSemanticsNode().boundsInRoot.center.y / 3
        val pixels = composeRule.pixels()
        assertEquals("passed: second tone", "#FFB52E", pixels[30f, middle("l1") - 20f])
        assertEquals("next", "#FFFFFF", pixels[30f, middle("l3") - 20f])
        assertEquals("open, border", PRIMARY, pixels[40f, middle("l2") - 27.5f])
        assertEquals("open", "#FFFFFF", pixels[30f, middle("l2") - 20f])
        assertEquals("locked, border", OUTLINE, pixels[40f, middle("l4") - 27.5f])
        assertEquals("locked", "#FFFFFF", pixels[30f, middle("l4") - 20f])
    }

    /** With a large font the icon would stay at the top of the line. */
    @Test
    fun statusIcon_isInTheMiddleOfTheFirstLine() {
        composeRule.setContent { PathFrame(fontScale = 2f) { StillPathScreen(PathUiState.Ready(DesignPath)) } }

        val icon = composeRule.onAllNodesWithTag(PathTestTags.STATUS_ICON, useUnmergedTree = true).onFirst()
        val text = composeRule.onAllNodesWithText("Đã xong", useUnmergedTree = true).onFirst()
        val (iconMiddle, textMiddle) = listOf(icon, text).map { it.fetchSemanticsNode().boundsInRoot.center.y }
        assertEquals(textMiddle, iconMiddle, 6f)
    }

    @Test
    fun withoutTones_theMarkerIsPlain() {
        // Inside of the border and of the round corners.
        fun marker(id: String) = lesson(id).fetchSemanticsNode().boundsInRoot.let { row ->
            val top = row.center.y - 20 * 3
            androidx.compose.ui.geometry.Rect(left = 24f * 3, top = top, right = 80f * 3, bottom = top + 40 * 3)
        }
        show(PathUiState.Ready(DesignPath))
        listOf("l1", "l3", "l4").forEach { id ->
            assertEquals("$id has lines", true, composeRule.pixels().colorsIn(marker(id)).size > 1)
        }

        val plain = listOf("l1", "l3", "l4").fold(DesignPath) { path, id ->
            path.withLesson(id) { it.copy(tones = emptyList()) }
        }
        change(PathUiState.Ready(plain))
        listOf("l1", "l3", "l4").forEach { id ->
            assertEquals("$id is plain", 1, composeRule.pixels().colorsIn(marker(id)).size)
        }
        lesson("l1").assertTextEquals("学生", "xuésheng", "Tôi là học sinh", "Đã xong")
    }

    private companion object {
        const val PRIMARY = "#2338DB"
        const val PRIMARY_CONTAINER = "#DFE4FF"
        const val TRACK = "#D0D5E4"
        const val OUTLINE = "#747A96"
        const val BACKGROUND = "#F3F5FA"
        const val SURFACE_VARIANT = "#E6E9F3"
        const val ON_FOCUS_VARIANT = "#DCE1FF"
    }
}
```

`feature/path/src/test/kotlin/com/vglstudio/tuthanh/feature/path/PathScrollTest.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

/** Where the list is, on a path that is longer than the screen. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PathScrollTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val uiState = mutableStateOf<PathUiState>(PathUiState.Loading)
    private val fontScale = mutableStateOf(1f)
    private val hanziScale = mutableStateOf(1f)

    private val content = @androidx.compose.runtime.Composable {
        PathFrame(fontScale = fontScale.value, hanziScale = hanziScale.value) { StillPathScreen(uiState.value) }
    }

    /** From the skeleton to [state], as on the phone. */
    private fun load(state: PathUiState) {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent(content)
        composeRule.mainClock.advanceTimeByFrame()
        change(state)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()
    }

    private fun change(state: PathUiState) {
        uiState.value = state
        composeRule.mainClock.advanceTimeBy(100)
    }

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag).fetchSemanticsNode().let { node ->
        node.positionInRoot.y to node.positionInRoot.y + node.size.height
    }

    private fun assertInTheMiddle(lessonId: String) {
        val (listTop, listBottom) = bounds(PathTestTags.LIST)
        val (top, bottom) = bounds(PathTestTags.lesson(lessonId))
        assertEquals((listTop + listBottom) / 2, (top + bottom) / 2, 2f)
    }

    private val button = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    @Test
    fun loadedPath_scrollsToTheNextLesson() {
        load(PathUiState.Ready(longPath(next = 20)))

        assertInTheMiddle("l20")
        composeRule.onNode(button).assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
    }

    @Test
    fun nextLessonInView_doesNotScroll() {
        // Lesson 6 starts at 96 + 5 * 80 = 496 in a list of 835, which could scroll it up to the middle.
        load(PathUiState.Ready(longPath(next = 6)))

        composeRule.onNode(button).assertIsDisplayed()
        composeRule.onNodeWithText("Chặng dài").assertIsDisplayed()
    }

    @Test
    fun nextLessonPartlyInView_scrolls() {
        // Lesson 9 starts at 96 + 8 * 80 = 736 in the list, so its 160 end below the 835 of the list.
        load(PathUiState.Ready(longPath(next = 9)))

        assertInTheMiddle("l9")
    }

    @Test
    fun withoutNextLesson_staysAtTheTop() {
        load(PathUiState.Ready(longPath(next = null)))

        composeRule.onNodeWithText("Chặng dài").assertIsDisplayed()
        composeRule.onNodeWithTag(PathTestTags.lesson("l1")).assertIsDisplayed()
        composeRule.onAllNodes(button).assertCountEquals(0)
    }

    @Test
    fun refreshWithTheSameLesson_keepsThePlace() {
        load(PathUiState.Ready(longPath(next = 20)))
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(3)

        val sameLesson = longPath(next = 20).copy(today = TodayProgress(streakDays = 6, minutes = 8, goalMinutes = 10))
        change(PathUiState.Ready(sameLesson))

        composeRule.onNodeWithTag(PathTestTags.lesson("l3")).assertIsDisplayed()
        composeRule.onAllNodesWithTag(PathTestTags.lesson("l20")).assertCountEquals(0)
    }

    @Test
    fun newNextLesson_isScrolledTo() {
        load(PathUiState.Ready(longPath(next = 12)))
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(0)

        change(PathUiState.Ready(longPath(next = 13)))

        assertInTheMiddle("l13")
    }

    @Test
    fun turningThePhone_keepsThePlace() {
        val tester = StateRestorationTester(composeRule)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        tester.setContent(content)
        composeRule.waitForIdle()
        assertInTheMiddle("l20")
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(3)
        val before = bounds(PathTestTags.lesson("l3"))

        tester.emulateSavedInstanceStateRestore()

        assertEquals(before, bounds(PathTestTags.lesson("l3")))
    }

    /** KB-12: the smallest screen, the largest font of Android and the largest Chinese characters of the app. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun largestText_isWholeOnTheSmallestScreen() = assertLargestTextFits()

    @Test
    @Config(qualifiers = "en-w360dp-h640dp-xxhdpi")
    fun largestText_isWholeOnTheSmallestScreen_inEnglish() = assertLargestTextFits()

    private fun assertLargestTextFits() {
        fontScale.value = 2f
        hanziScale.value = 1.3f
        load(PathUiState.LoadFailed)
        composeRule.assertTextsFit()
        change(PathUiState.Ready(DesignPath.copy(stages = emptyList(), featured = null)))
        composeRule.onNodeWithTag(PathTestTags.TOP_BAR).assertIsDisplayed()
        composeRule.assertTextsFit()

        change(PathUiState.Ready(RetakePath, refreshFailed = true))
        composeRule.onNodeWithTag(PathTestTags.lesson("l3")).assertIsDisplayed()
        // Header and 5 lessons, then header, 2 lessons and end of the locked stage.
        repeat(10) { index ->
            composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(index)
            composeRule.assertTextsFit()
        }
    }

    /** The reason lies over the list, so only its own text is looked at. */
    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun lockReason_largestText_isWholeOnTheSmallestScreen() {
        fontScale.value = 2f
        load(PathUiState.Ready(DesignPath))
        composeRule.mainClock.autoAdvance = false
        uiState.value =
            PathUiState.Ready(DesignPath, lockNotice = LockNotice("l4", LockHint.ScoreNeeded(3, neededPercent = 80)))
        ShadowLooper.idleMainLooper()
        composeRule.mainClock.advanceTimeBy(1_000)
        ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS)

        composeRule.onNodeWithText("Cần 80% ở bài 3").assertIsDisplayed()
        composeRule.assertTextsFit(only = "Cần 80% ở bài 3")
    }

    /** The finger wins over the scroll to the new lesson, which must not come later instead. */
    @Test
    fun newNextLesson_whileTheFingerScrolls_isNotScrolledToLater() {
        val tester = StateRestorationTester(composeRule)
        uiState.value = PathUiState.Ready(longPath(next = 20))
        tester.setContent(content)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PathTestTags.LIST).performScrollToIndex(3)

        composeRule.onNodeWithTag(PathTestTags.LIST).performTouchInput {
            down(center)
            moveBy(Offset(0f, -150f))
        }
        uiState.value = PathUiState.Ready(longPath(next = 21))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(PathTestTags.LIST).performTouchInput {
            advanceEventTime(500)
            up()
        }
        composeRule.waitForIdle()
        val before = bounds(PathTestTags.lesson("l5"))

        tester.emulateSavedInstanceStateRestore()

        assertEquals(before, bounds(PathTestTags.lesson("l5")))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun smallestScreen_hasTheButtonInView() {
        load(PathUiState.Ready(DesignPath))

        val (_, listBottom) = bounds(PathTestTags.LIST)
        val (_, cardBottom) = bounds(PathTestTags.lesson("l3"))
        composeRule.onNode(button).assertIsDisplayed()
        assertTrue("card ends at $cardBottom, list at $listBottom", cardBottom <= listBottom)
    }
}
```

**Khung cho commit test.** Ba file này bị bản thật ở mục 3.1 đè lên khi viết code:

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/LessonSyllables.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable

/** The tones to draw. Empty when the server sent none, or one this app does not know: a part of them would mislead. */
internal val PathLessonItem.knownTones: List<Tone> get() = emptyList()

/**
 * The pinyin cut into syllables, each with the tone the server sent, to color it. Empty when the pinyin does not have
 * as many syllables as there are tones: then it is shown in one color. No tone is ever read from the pinyin itself.
 */
internal fun PathLessonItem.coloredPinyin(): List<ToneSyllable> = emptyList()

/**
 * Pinyin needs no dictionary to be cut: a consonant before a vowel starts a syllable, and a syllable that starts with
 * a, o or e has an apostrophe before it. Empty when any part of [pinyin] is something else, such as a space.
 */
@Suppress("UNUSED_PARAMETER")
internal fun syllablesOf(pinyin: String): List<String> = emptyList()
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathRoute.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel

/** Stateful entry point used by navigation. [onOpenLesson] navigates to a lesson. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun PathRoute(
    onOpenLesson: (lessonId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PathViewModel = hiltViewModel(),
) = Unit
```

`feature/path/src/main/kotlin/com/vglstudio/tuthanh/feature/path/PathScreen.kt`:

```kotlin
package com.vglstudio.tuthanh.feature.path

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The Learn tab, without the tabs below it: everything it shows comes from [uiState]. The bar at the top stays, the
 * rest scrolls.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun PathScreen(
    uiState: PathUiState,
    onRetry: () -> Unit,
    onFeaturedLessonClick: () -> Unit,
    onLockedLessonClick: (lessonId: String) -> Unit,
    onLockNoticeDismissed: () -> Unit,
    modifier: Modifier = Modifier,
) = Unit

internal object PathTestTags {
    const val SCREEN = "path_screen"
    const val TOP_BAR = "path_top_bar"
    const val LIST = "path_list"
    const val LOADING = "path_loading"
    const val SEGMENT = "path_segment"
    const val STATUS_ICON = "path_status_icon"
    const val REFRESH_NOTICE = "path_refresh_notice"

    fun lesson(id: String) = "path_lesson_$id"
}
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code, test và khung của plan, ngày 2027-01-02, máy macOS, trên nhánh chính `b5d7986` cộng đúng các file ở mục 3.2.

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| `./gradlew :feature:path:testDebugUnitTest --rerun --continue` | khung | 127 test, 65 đỏ, 62 xanh |
| Lệnh trên | code | 127 test xanh |
| `./gradlew :feature:path:verifyRoborazziDebug :feature:path:testDebugUnitTest --rerun --continue` | code, 17 ảnh ghi ở lần chạy trước | xanh, không ảnh nào phải ghi lại |
| `./gradlew :feature:path:ktlintCheck` | code | xanh |
| `bash scripts/check.sh` trọn bộ | code, kèm 17 ảnh | QUA: 3158 test, 0 lỗi, 154 ảnh; `:feature:path` 127 test |
| `./gradlew :app:assembleStagingRelease` | code | xanh. Chưa nơi nào mở màn này, nên lúc chạy thật sau R8 chưa được kiểm |
| `scripts/design-compare.sh path` | code, kèm 17 ảnh | chạy xong, kết quả ở cuối mục này |

- **Test đỏ đúng lý do** trên khung: không thấy node, không có chữ, danh sách rỗng, chưa tải lộ trình (`expected 1 but was 0`). Không có lỗi biên dịch.
- **Đột biến:** mỗi đột biến chạy riêng một lượt với đúng test của nó.
  - Trên `b5d7986`, 37 dòng đều đỏ: mọi dòng của `PathScreen.kt` và `RefreshNotice.kt`, cùng p17, p18, p19, p21, p22, p23, p24, p26, p27, p28, p35, p41, p46, p51, p52.
  - 15 dòng còn lại (p04, p05, p09, p13, p14, p15, p16, p20, p25, p29, p33, p34, p36, p37, p42) chỉ đỏ trên bản ghép trước đó (`408b343` cộng code của đợt 3, trước khi đợt 3 merge), chưa chạy lại trên `b5d7986`. Năm tệp của các dòng này không đổi từ đó.
- **Chưa chạy:** máy ảo, máy thật, Linux. 17 ảnh ghi trên macOS (mục 3.4). Vì vậy `\p{IsHan}` của `hanziInText` chưa được thử với bộ regex của Android (mục 6, việc của T-020).

**Lỗi tìm ra khi chạy thử, đã sửa trong plan:**

1. Chữ 200%: dấu đã xong và ổ khóa nằm lệch lên đầu dòng chữ. Biểu tượng nay nằm trong khung cao bằng một dòng; test `statusIcon_isInTheMiddleOfTheFirstLine` giữ việc này.
2. Chữ Hán trong tên bài không có phông và ngôn ngữ riêng. Nay dùng `hanziInText`, có test cho bài thường và bài nổi bật. Tên chặng và tên khóa học chưa dùng.
3. `nextLessonInView_doesNotScroll` luôn xanh vì lộ trình mẫu ngắn hơn khung. Đổi sang lộ trình dài, test bắt được đột biến p20.
4. `refreshing_aloneShowsNothing` xanh cả trên khung rỗng. Nay kiểm thêm là danh sách bài còn hiện.
5. Điểm đo của `markers_haveTheColorsOfTheirState` tính sai, nay tính từ giữa dòng. Câu kiểm giữ nguyên.
6. `scripts/check.sh` từ chối test ảnh vì đường dẫn đi qua một hàm phụ. Nay mỗi test gọi `captureRoboImage` với đường dẫn viết thẳng; 15 ảnh không đổi.

**Sửa sau rà soát độc lập,** mỗi điểm có test đỏ trên code cũ trước khi sửa:

1. Thẻ "Chưa cập nhật được lộ trình" chiếm chỗ của danh sách: chữ 200% thì danh sách chỉ còn 56 dp ở khung 640 x 256 và 13 dp ở khung 360 x 300. Nay chỗ của thẻ chọn theo số đo (mục 3.1).
2. Thẻ báo hiện lên đẩy thẻ bài nổi bật ra ngoài khung. Nay danh sách cuộn vừa đủ để nút còn thấy.
3. Lần tự cuộn bị ngón tay hủy thì lần xoay sau cuộn nhầm. Nay mã bài được ghi trước khi cuộn.
4. Thông báo lỗi và thông báo trống chưa có `liveRegion`; hàng bài khóa chưa có nhãn cho cú chạm.
5. `path_loading_description` nay dùng đúng chữ thiết kế.

**Sửa sau rà soát lần hai:**

1. Bấm "Thử lại" mà hỏng lần nữa thì vùng báo không đổi gì, ở cả thẻ và trang trống. Nay trong lúc thử lại, vùng báo có `contentDescription` "Đang tải" (mục 3.1). `refreshFailedAgain_changesWhatIsSaid_untilThePathIsUpdated` và `emptyPathAgain_changesWhatIsSaid` đỏ trên code cũ.
2. Thêm hai test cho lúc thẻ báo mất cùng lúc bài nổi bật đổi: `newNextLesson_isWhole_whenTheNoticeGoes` và `newNextLesson_hasItsButtonInView_whenTheNoticeGoes_andTheCardIsHigherThanTheList`. Cả hai xanh ngay trên code cũ, nên không tìm ra lỗi; đột biến p51, p52 làm chúng đỏ.

Không ảnh chuẩn nào đổi sau lần sửa này.

**Lỗi do đột biến tìm ra,** đã sửa trong plan:

1. p34 xanh: `button_staysInView_whenTheCardIsHigherThanTheList` dùng khung mà thẻ báo không lấy chỗ của danh sách. Nay dùng khung 640 x 256, chữ 200%, và kiểm trước là danh sách thấp đi và thẻ cao hơn danh sách. Test mới đỏ trên code cũ: 16 dp đệm dưới nút nằm ngoài khung thì code coi như nút chưa thấy, nên thẻ báo đẩy nút ra ngoài. Nay phần đệm đó không tính (`FeaturedPadding`, đột biến p46).
2. p44 xanh: `assertTextsFit` bỏ qua chữ bị ép còn cao 0. Nay chữ đó làm test đỏ.

15 ảnh cũ không đổi sau các sửa này. Hai ảnh mới là `PathScreen_refresh-failed_landscape` và `PathScreen_refresh-failed_large-font_short`.

**So với thiết kế.** `scripts/design-compare.sh path` cho kết quả dưới đây; đã mở cả bốn ảnh ghép. Tám ảnh của T-023 tới T-026 được ghi "thiếu ảnh chuẩn screenshot", đúng như dự kiến.

| Ảnh | Điểm ảnh khác | Nhìn thấy trên ảnh ghép |
| --- | --- | --- |
| `PathScreen_default_light` | 20,6% | Cùng bố cục, chữ và màu. Lệch vì ảnh thiết kế thấp hơn 24 dp (thanh trạng thái), có thanh tab, và các khác biệt 1, 2 ở mục 3.1 |
| `PathScreen_default_dark` | 22,3% | Như trên |
| `PathScreen_loading_light` | 0,9% | Cùng bố cục, lệch 24 dp. Khung chờ nhạt hơn ngưỡng của script nên hầu như không được đếm |
| `PathScreen_error_light` | 4,4% | Ảnh thiết kế có chuỗi ngày và số phút, màn thì ẩn (KB-7). Thông báo của màn thấp hơn 32 dp: 56 dp vì không có thanh tab, trừ 24 dp của thanh trạng thái |

- Để bỏ phần lệch do hai thanh, một script tạm ngoài repo (`~/.local/share/tuthanh/drafts/t019-tools/cmp.py`) dời ảnh rồi so từng vùng: ở hai ảnh `default`, mỗi vùng lệch 1 tới 3% điểm ảnh, nhìn thấy là nét chữ mảnh hơn một chút; thông báo lỗi lệch 1,36%.
- Câu "Máy chủ chưa trả lời. Tiến độ của bạn vẫn còn." nằm trọn một dòng ở khung 411 dp, như thiết kế (ảnh `PathScreen_error_light`).
- Thẻ "Chưa cập nhật được lộ trình" so với thẻ "12 từ đến hạn ôn" ở `PathScreen_review-due_light`: lề, góc bo, cỡ biểu tượng và kiểu nút giống. Câu báo ngắt thành hai dòng ở khung 411 dp.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** Không có.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Nhiều phần trong một module feature, thêm hàm điều hướng công khai |
| B. Độ rõ của yêu cầu | 1 | Spec, ticket và thiết kế rõ; AI tự chọn cách hiện lý do khóa, trang trống và vị trí thẻ báo |
| C. Khả năng kiểm chứng tự động | 1 | Mọi tiêu chí của lát 1 có test; TalkBack phải nghe trên máy thật |
| D. Ảnh hưởng chéo | 1 | Dùng thành phần của `:core:designsystem`, không sửa; T-020 dựng trên `pathScreen` |
| E. Độ mới của kỹ thuật | 2 | Lần đầu dự án dùng `LifecycleStartEffect`, `dropUnlessResumed` và `Snackbar`; đều phổ biến, đã chạy thử |
| **Tổng** | 7 | **Mức: Trung bình** |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: không sửa file nào, chỉ thêm vào `:feature:path`.
- Màn dùng `ToneMarker`, `Skeleton`, `StateMessage`, `hanziInText` và `ProgressBar` của T-010, đã có trên nhánh chính.
- Đổi sau này ở `ToneMarker`, `AppButton`, `ProgressBar`, `StateMessage` hay `Skeleton` làm lệch ảnh của màn này: ticket đổi chúng phải ghi lại ảnh và đưa ảnh vào mục 3.2 của mình.
- Đề xuất thứ tự chạy: T-019 trước T-020, và trước T-023 tới T-026.
- Chưa đề xuất về dự án mẫu: màn này là của riêng app.

**Cho ticket sau:**

- T-020, đăng ký màn: gọi `pathScreen(onOpenLesson = ...)` với đích `PathDestination`, cả hai trong `feature.path.navigation`. Đích bài học mở với `launchSingleTop`.
- T-020, lề hệ thống: màn không tự chừa thanh trạng thái hay thanh điều hướng, vỏ app phải chừa. Màn nằm trên thanh tab, không nằm dưới nó, để `Snackbar` và bài cuối không bị che.
- T-020, kiểm màn trong vỏ app, có thanh trạng thái và thanh tab: 360 x 640 chữ 200%, và khung ngang 640 x 360 chữ 100% và 200%. Ở mỗi khung, cuộn tới được trọn nút "Học", kể cả khi có thẻ "Chưa cập nhật được lộ trình"; `Snackbar` khi chạm bài khóa không bị thanh tab che. Test của plan này chỉ dùng khung đã trừ hai thanh.
- T-020, máy chủ từ chối mở bài: màn chỉ gọi `onOpenLesson(lessonId)`, không biết kết quả. T-020 phải chốt và có test cho việc này: màn bài học báo lý do và có lối về, quay về thì lộ trình tải lại (`onScreenStarted()`), không tự mở lại bài đó.
- T-020, test còn thiếu: chưa test nào chạy qua `pathScreen` với Hilt và `NavHost`. T-020 cần một test như vậy ở mức app.
- T-020, lý do khóa còn trong ViewModel khi rời tab giữa chừng, nên quay lại tab thì `Snackbar` hiện lại một lần. Không muốn vậy thì gọi `onLockNoticeDismissed()` khi đổi tab.
- T-020, vị trí cuộn giữ bằng `rememberSaveable`: đổi tab phải dùng `saveState` và `restoreState`, không thì trang cuộn lại từ đầu.
- T-020: thử trên bản staging release và nghe TalkBack trên máy thật (mục 4), gồm ba lúc của thẻ báo:
  - Thẻ hiện khi tiêu điểm đang ở chỗ khác, ví dụ ở một bài: có nghe câu báo không.
  - Bấm "Thử lại" mà hỏng lần nữa, ở cả thẻ và trang trống: có nghe "Đang tải" rồi nghe lại câu lỗi không, và "Đang tải" có bị đọc hai lần không (vùng báo và nút cùng đổi).
  - Khung ngang, tiêu điểm đang ở thanh đầu thì thẻ thay chỗ thanh đầu: tiêu điểm đi đâu, có nghe câu báo không.
- T-020, chữ Hán trong tên bài trên Android thật: `hanziInText` của T-010 tìm chữ Hán bằng `\p{IsHan}`, và tới nay chỉ chạy trên JVM của Robolectric, không phải bộ regex của Android. Mở thử trên emulator, hoặc đưa vào kịch bản máy của T-020: lộ trình có một tên bài lẫn chữ Hán hiện ra, app không dừng, chữ Hán đúng phông.
- Ticket nào thêm `loading` cho `AppButton` hay chỗ đặt nút cho `InfoCard`: thay thẻ `RefreshNotice` tự dựng trong `RefreshNotice.kt`.
- T-023 (lát 2): bảng giải thích lý do khóa thay cho `Snackbar`, và dòng bài đã xong bấm được.
- T-026 (lát 5): hàng "Thi vượt chặng" đẩy chặng khóa xuống 68 dp, phải sửa số ở `rows_areWhereTheDesignHasThem`.

## 7. Điều kiện dừng riêng

- Số đo ở mục 3.1 chỉ đạt được bằng cách đổi số trong test: dừng. Hàm của `:core:designsystem` chỉ đổi tên hay chữ ký thì sửa lời gọi, không dừng.

## 8. Câu hỏi cho người duyệt

1. Nút của thẻ "Chưa cập nhật được lộ trình" là Secondary, lúc đang thử lại thì tắt và trình đọc nghe "Đang tải"? Trả lời (AI theo ADR-1008): đồng ý, lý do ở mục 3.1.
2. Số bài tiếng Anh dùng `plurals`, khác bảng chữ của thiết kế? Trả lời (AI theo ADR-1008): đồng ý. Tiếng Việt giữ nguyên.
3. Bốn khóa chữ ngoài thiết kế (`path_lesson_locked`, `path_empty_title`, `path_empty_message`, `path_streak_description`) và khóa mới cho trình đọc `path_action_why_locked` ("Xem lý do chưa mở", "See why it is locked") dùng nguyên văn như mục 3.1? Trả lời (AI theo ADR-1008): duyệt nguyên văn. `path_loading_description` dùng đúng chữ thiết kế "Đang tải", "Loading".
4. Lý do khóa hiện bằng `Snackbar` mặc định của Material, không có trong thiết kế? Đề xuất: đồng ý ở lát 1, lát 2 thay bằng bảng. Trả lời (AI theo ADR-1008): đồng ý.
5. Thẻ "Chưa cập nhật được lộ trình" ghim dưới thanh đầu, không cuộn theo danh sách? Đề xuất: đồng ý, vì trang thường đang cuộn ở giữa. Trả lời (AI theo ADR-1008): đồng ý ở khung bình thường. Khung thấp hay chữ lớn thì thẻ thay chỗ thanh đầu, vẫn không đủ thì vào đầu danh sách (mục 3.1).
6. Chỉ tự cuộn khi thẻ nổi bật chưa nằm trọn trong khung? Spec ghi trang tự cuộn tới bài nổi bật, còn ảnh thiết kế đứng ở đầu trang với thẻ nằm trọn trong khung. Đề xuất: đồng ý, hai bên khi đó cùng đúng. Trả lời (AI theo ADR-1008): đồng ý. Đây là cách duy nhất khớp cả spec lẫn ảnh thiết kế.
7. Lộ trình không có bài nào thì hiện trang "Chưa có bài học" kèm nút thử lại? Đề xuất: đồng ý. Trả lời (AI theo ADR-1008): đồng ý, đã thêm tiêu chí vào spec `path`, KB-7.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-04.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-04, phiên bản plan 1

- **Kết quả:** đã merge (96439cc)
- **Nhánh, PR:** `claude/T-019-man-lo-trinh`, PR #29
- **Đã làm:** màn lộ trình với mọi trạng thái của lát 1, `PathRoute` và `pathScreen(onOpenLesson)`; chưa nối vào app (T-020). 42 file mới, đúng mục 3.2; các file chữ trùng từng byte khối code của plan
- **Test viết trước:** 7432420, 127 test ở `:feature:path`, 65 đỏ đúng lý do. Code kèm 17 ảnh và `design/review` ở c408de1, không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 6 ghi chú
- **Kết quả CI:** xanh ngay lần đầu, ảnh vẽ trên macOS khớp với Linux, gồm `PathScreen_lock-reason_light` có bóng; trên máy `scripts/check.sh` qua, 3205 test, 159 ảnh, `:app:assembleStagingRelease` qua; 44/44 đột biến mà mục 4 ghi chạy lại đều đỏ đúng test
- **Lệch so với plan:** chỉ cách làm: chép file từ bản nháp rồi so với plan; `scripts/design-compare.sh path` chạy trước `check.sh` để `design/review` nằm cùng commit code
- **Việc còn lại:** T-020 nối màn vào app và nghe TalkBack trên máy thật; T-023 cho chạm bài mở không nổi bật, và giữ "x/y bài" trong mép khi chặng nhiều bài (đã ghi vào ticket); máy chủ không được trả trùng mã bài, số phút 0 hay mục tiêu ngày 0
- **Cần người xem:** 17 ảnh `PathScreen_*` ở `feature/path/src/test/screenshots/`, ảnh so với thiết kế ở `docs/features/path/design/review/`
