---
ticket: T-021
title: Module core:exercise, loa, thiếu file và công tắc Pinyin
status: done
version: 1
risk_score:
risk_level: high
token_estimate: 15M
blocking_points: [core]
run_order:
reviewer: AI theo ADR-1008
cross_reviewer: AI theo ADR-1008
approved_at: 2027-01-02
lane:
---

# PLAN T-021: `:CORE:EXERCISE`: LOA, THIẾU FILE VÀ CÔNG TẮC PINYIN

## 1. Tóm tắt

Nối loa của câu hỏi với `:core:audio` (chạm để nghe, nghe chậm, tự phát một lần), thêm trạng thái đang tải và thiếu file có dòng chữ nói lý do, khóa "Kiểm tra" khi câu phải nghe chưa có tiếng, nút "Bỏ qua câu này", và chỗ lưu công tắc Pinyin. Toàn bộ code, test và khung nằm trong plan, đã chạy thử (mục 4.1). Kiểm bằng 47 test mới trong `:core:exercise`, test sửa của T-009 và T-012 (mục 3.5), năm ảnh chuẩn mới và hai ảnh ghi lại.

**Nền.** Nhánh chính ở `b5d7986`: T-005, T-006, T-008 tới T-012 đã merge. Task này không dùng code của T-005. Lần chạy thử trên nền này chỉ thêm đúng các file ở mục 3.2 (mục 4.1).

## 2. Hiểu yêu cầu

Ticket thuộc lát 0, chưa trọn kịch bản nào. Tiêu chí lấy từ định nghĩa hoàn thành của ticket, cùng phần của KB-1, KB-2, KB-43 thuộc về khung:

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| DOD-1 | Tự phát đúng một lần, nghe chậm, xoay máy không phát lại | Quay lại app cũng không phát lại. Tiếng về lúc app ở nền thì chờ người học quay lại rồi mới phát lần đầu. Xác nhận thoát bài thì tiếng dừng ngay, không kêu trên màn sau |
| DOD-2 | Thiếu file: thử lại được; thử lại không được thì bỏ qua câu; câu không cần file không bị chặn | Nút thử lại nằm ở chính loa |
| DOD-3 | Câu nghe mà file đang tải hay thiếu: "Kiểm tra" khóa dù đã chọn đáp án, mở khi file về; đang tải thì thấy trạng thái chờ | `LessonFilesState.isBlocked` của T-011 |
| DOD-4 | Nút loa đổi trạng thái khi câu đang mở | Theo cả trạng thái file lẫn trạng thái bộ phát |
| DOD-5 | Công tắc Pinyin giữ qua lần mở sau; ghi DataStore lỗi thì app không dừng | Chưa chọn bao giờ thì hiện pinyin |
| DOD-6 | Trình đọc màn hình đọc được nhãn và trạng thái của các nút | Hai nút cùng một file có tên khác nhau |
| DOD-7 | 360 x 640, chữ 200%: các nút không bị che hay cắt | Thêm khung xoay ngang 640 x 360 |
| KB-1 | File đã tải mà máy không phát được thì coi như thiếu file | Tiêu chí thêm vào spec cùng plan này |
| KB-1 | Loa lỗi thì có dòng chữ "Chưa tải được tiếng" ngay dưới hàng loa | Hai nút chỉ có hình mũi tên thì người học không hiểu vì sao. Dòng chữ có ở mọi câu có loa lỗi, kể cả câu không bị khóa |

Thiết kế tham chiếu: `features/lesson/design/context/components.md`, mục 4, phần `AudioButton`, `LessonTopBar`; `features/lesson/design/README.md`, mục 2.1, 2.3 và 6. Thiết kế không có ảnh nào cho loa đang tải, loa lỗi và "Bỏ qua câu này"; `README.md`, mục 2.3, chỉ nói bằng chữ.

ADR liên quan: ADR-0001, ADR-0008, ADR-0015, ADR-0019, ADR-0020, ADR-0024, ADR-0029, ADR-0031, ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Viết các file dưới đây đúng nguyên văn bằng Write, kể cả các file ghi "Sửa" ở mục 3.2: khối code là toàn bộ nội dung mới của file. Trước khi ghi đè một file "Sửa", xem nhánh chính có đổi file đó từ `b5d7986` không (`git diff b5d7986 -- <tệp>`). Có đổi thì giữ phần mới của nhánh chính và chỉ đưa vào phần thay đổi của T-021, không chép đè.

**Loa và tự phát.**

- `LessonSounds` nằm cạnh `LessonRun` trong ViewModel, mỗi lượt học một cái mới. Nó nhớ câu nào đã tự phát, nên xoay máy không cắt tiếng và không phát lại. Nó theo dõi `run.state`: câu đổi hay bài kết thúc thì dừng tiếng của câu cũ.
- **Thoát bài thì nơi gọi dừng tiếng bằng `LessonSounds.stop()`**, ngay ở hành động xác nhận thoát (T-015, T-017), đúng lời dặn của plan T-006, mục 6. `viewModelScope` chỉ bị hủy sau khi hiệu ứng chuyển màn xong (khoảng 700 ms), nên nếu chỉ dựa vào đó thì tiếng còn kêu trên màn lộ trình. Việc `scope` bị hủy cũng dừng tiếng, nhưng chỉ là lưới an toàn. Sau `stop()`, câu đang mở không tự phát nữa, kể cả khi file về sau đó. Chạm loa vẫn phát được và câu sau vẫn tự phát, phòng khi người học ở lại bài.
- **Chạm loa đang phát chỉ dừng tiếng** (`silence()`, nội bộ module), không gọi `stop()`. `stop()` lấy lượt tự phát của câu mà `LessonRun` đang hỏi. Ngay sau "Tiếp tục", màn còn vẽ loa của câu cũ trong một khung hình; chạm đúng lúc đó mà gọi `stop()` thì câu nghe kế tiếp im lặng.
- `rememberQuestionAudio` trả một `QuestionAudio` mới mỗi khi trạng thái bộ phát hay file đổi, nên loa luôn vẽ lại. `QuestionFrame` vẫn không giữ trạng thái nào của tiếng.
- **Tự phát chờ `withResumed`.** File về lúc app ở nền thì bộ phát từ chối; phát ngay thì lần tự phát duy nhất bị mất. Plan T-006, mục 6, từng đề xuất tính lượt đó là đã phát; ở đây chọn chờ, vì câu phải nghe mới làm được. Đã tự phát rồi mà rời app thì quay lại không phát.
- Câu được tự phát là câu có `Exercise.openingSound`; `requiredFiles` giờ suy ra từ nó, nên "phải nghe" và "tự phát" không thể lệch nhau. Câu đúng sai có lời thoại trên màn thì không tự phát. Làm lại lần hai không tự phát.
- `AUDIO_BUSY` (đang có cuộc gọi) không phải lỗi của file: loa về bình thường. Lượt tự phát gặp `AUDIO_BUSY` coi như đã dùng và không lặp lại khi máy hết bận; người học chạm loa để nghe.

**Trạng thái của loa.**

| Trạng thái | Khi nào | Hình | Chạm |
| --- | --- | --- | --- |
| `Loading` | File chưa hỏi hay đang tải | Nền như nghỉ, vòng chờ thay hình; nút có chữ thì mờ đi | Không nhận |
| `Idle` | File đã có, không phát | Loa, hay hình tốc độ ở nút nghe chậm | Phát |
| `Playing` | Bộ phát đang phát đúng file, đúng tốc độ | Hình dừng | Dừng |
| `Failed` | File thiếu hay không phát được | Mũi tên tải lại, dòng chữ dưới hàng loa | Thử lại |

**Dòng chữ khi loa lỗi.** `SoundsWithNotice` bọc hàng loa, hiện một dòng "Chưa tải được tiếng" dưới hàng khi ít nhất một tiếng ở trạng thái `Failed`.

- Dùng lại khóa `exercise_listen_failed` của `:core:designsystem`, chữ `bodyMedium`, màu `onSurfaceVariant`, cách hàng loa `Spacing.sm`. Không dùng màu lỗi: màu đó đang có nghĩa "trả lời sai", còn đây không phải lỗi của người học.
- Dòng chữ nằm trong vùng `liveRegion = Polite` có sẵn từ trước, cao 1 px khi rỗng và không chiếm chỗ, cùng cách với bảng phản hồi của T-012. Vì vậy câu không lỗi giữ nguyên bố cục và ảnh chuẩn.
- Vùng đó rộng bằng bề rộng tối đa khi bề rộng có giới hạn, không thì theo bề rộng của chữ; chiều cao tối đa khi đo ít nhất là 1 px. Nhờ vậy hàng cuộn ngang, cha dùng `IntrinsicSize` hay khung vừa đúng chiều cao của loa không làm app dừng. Ở khung quá thấp, dòng chữ bị cắt.
- Trình đọc màn hình chỉ gặp câu này một lần: `AudioButton` và `audioSemantics` có tham số `failureInView`, bật thì loa lỗi không đọc trạng thái nữa, chỉ đọc "Thử lại, Nghe". Mặc định tắt: loa dùng ngoài khung câu hỏi vẫn tự nói trạng thái như T-009.

**Thiếu file và bỏ qua câu.**

- `QuestionFrame` bỏ giá trị mặc định của `files` và `audio`, để nơi gọi không thể quên truyền. "Kiểm tra" khóa khi `files.isBlocked(câu)`.
- "Bỏ qua câu này" (`AppButton`, kiểu Secondary) nằm trên "Kiểm tra", xếp dọc để vừa chữ 200%, hiện theo `files.canSkip(câu)`, bỏ qua lần chạm trong 500 ms đầu như nút chính, gửi `QuestionAction.Skip`.
- **File tải rồi mà không phát được thì coi như thiếu file.** Bộ phát báo `UNPLAYABLE_FILE` thì `LessonSounds` gọi `LessonFiles.reject(path)`, file chuyển sang `Missing(OTHER)`. Khóa "Kiểm tra", thử lại, "Bỏ qua câu này" và màn của KB-11 dùng lại nguyên luật của file thiếu. Lỗi chỉ ở tốc độ chậm cũng tính là file lỗi.

**Hạn chế đã biết: "Thử lại" không tải lại được file hỏng.** `DefaultRemoteAssets.load` của `:core:assets` trả ngay bản đã có trên máy. File hỏng từ lúc tải về thì mỗi lần thử lại chỉ phát lại đúng file đó, và lỗi tới khi xóa dữ liệu app. Người học không bị kẹt: câu phải nghe có "Bỏ qua câu này" sau một lần thử lại, câu khác vẫn trả lời được. Muốn tải lại thật thì `:core:assets` cần một hàm bỏ bản trên máy. Đó là module dùng chung nên không sửa ở task này; đề xuất về dự án mẫu sau (`docs/ops/from-app.md`), phiên ghi điều này vào mô tả PR.

**Hạn chế đã biết: mạng nhỏ giọt.** Trong lúc file đang tải, kể cả lần thử lại, câu phải nghe có loa không nhận chạm, "Kiểm tra" khóa và không có "Bỏ qua câu này". Nút bỏ qua chỉ hiện sau khi lần thử lại đã báo lỗi. Mạng chậm mà không đứt hẳn thì người học phải chờ tới khi lần tải kết thúc, hoặc thoát bài. Task này không thêm hạn chờ riêng; T-017 thử trên mạng chậm (mục 6).

**Công tắc Pinyin.** `PinyinPreference` (`shown`, `setShown`) lưu khóa DataStore `exercise_pinyin_shown`, mặc định hiện. Lựa chọn giữ trong bộ nhớ trước nên đổi ngay, và vẫn giữ tới khi đóng app dù ghi lỗi. `IOException` lúc đọc thì thử lại, lúc ghi thì ghi log. Khóa mới, không có dữ liệu cũ phải chuyển.

**Chữ hiển thị.**

| Khóa | en | vi | Module | Trạng thái |
| --- | --- | --- | --- | --- |
| `exercise_listen_loading` | Loading | Đang tải | `:core:designsystem` | Mới, lời đọc trạng thái của loa; đã thêm vào `design/README.md`, mục 2.1 |
| `exercise_action_listen` | Listen | Nghe | `:core:exercise` | Mới, theo `design/README.md`, mục 2.1 |
| `exercise_action_listen_slow` | Listen slowly | Nghe chậm | `:core:exercise` | Mới, theo `design/README.md`, mục 2.1 |
| `exercise_action_skip_question` | Skip this question | Bỏ qua câu này | `:core:exercise` | Mới, theo `design/README.md`, mục 2.1 |
| `exercise_listen_failed` | Audio could not be loaded | Chưa tải được tiếng | `:core:designsystem` | Có từ T-009, giờ cũng hiện trên màn |

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

enum class AudioButtonState {
    /** The sound file is still being loaded. The button takes no taps. */
    Loading,
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart. Set [failureInView] when `exercise_listen_failed` is shown next to the button.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
    failureInView: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Loading -> null
        AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    Surface(
        onClick = onClick,
        modifier = modifier.size(Sizes.audio).audioSemantics(state, contentDescription, failureInView),
        enabled = state != AudioButtonState.Loading,
        shape = RoundedCornerShape(Radius.md),
        color = container,
        contentColor = content,
        border = if (state == AudioButtonState.Failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon == null) {
                // The state of the button already says it is loading, so the spinner itself stays silent.
                Box(modifier = Modifier.clearAndSetSemantics {}) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(Sizes.icon),
                        color = content,
                        strokeWidth = StrokeWidth.thin,
                    )
                }
            } else {
                Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
            }
        }
    }
}

/**
 * What a screen reader says for a button that plays [name], the same for every look such a button has. After a failed
 * load the name becomes "Try again, [name]". With [failureInView] the words on screen say what went wrong, so the button
 * does not say it a second time.
 */
@Composable
fun Modifier.audioSemantics(state: AudioButtonState, name: String, failureInView: Boolean = false): Modifier {
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenState = when (state) {
        AudioButtonState.Loading -> stringResource(R.string.exercise_listen_loading)
        AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> if (failureInView) null else stringResource(R.string.exercise_listen_failed)
    }
    return semantics {
        role = Role.Button
        contentDescription = if (state == AudioButtonState.Failed) "$retry, $name" else name
        if (spokenState != null) stateDescription = spokenState
    }
}
```

`core/designsystem/src/main/res/values-vi/strings_exercise.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_progress_description">Câu %1$d trên %2$d</string>
    <string name="exercise_exit_description">Thoát bài</string>
    <string name="exercise_listen_description">Nghe</string>
    <string name="exercise_listen_loading">Đang tải</string>
    <string name="exercise_listen_playing">Đang phát</string>
    <string name="exercise_listen_failed">Chưa tải được tiếng</string>
    <string name="exercise_listen_retry">Thử lại</string>
    <string name="exercise_feedback_correct">Đúng</string>
    <string name="exercise_answer_yours">Bạn chọn</string>
    <string name="exercise_answer_wrong_description">Chưa đúng</string>
    <string name="exercise_answer_correct">Đáp án</string>
    <string name="exercise_hanviet_label">Hán Việt</string>
    <string name="exercise_hanviet_mismatch_label">Hán Việt lệch nghĩa</string>
    <string name="exercise_hanviet_mismatch">Hán Việt là “%1$s”, nhưng nghĩa là “%2$s”.</string>
</resources>
```

`core/designsystem/src/main/res/values/strings_exercise.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Texts of the parts that every question shares. Keys are those of docs/features/lesson/design/README.md. -->
    <string name="exercise_progress" translatable="false">%1$d/%2$d</string>
    <string name="exercise_progress_description">Question %1$d of %2$d</string>
    <string name="exercise_pinyin" translatable="false">Pinyin</string>
    <string name="exercise_exit_description">Exit</string>
    <string name="exercise_listen_description">Listen</string>
    <string name="exercise_listen_loading">Loading</string>
    <string name="exercise_listen_playing">Playing</string>
    <string name="exercise_listen_failed">Audio could not be loaded</string>
    <string name="exercise_listen_retry">Try again</string>
    <string name="exercise_feedback_correct">Correct</string>
    <string name="exercise_answer_yours">Your answer</string>
    <string name="exercise_answer_wrong_description">Not correct</string>
    <string name="exercise_answer_correct">Answer</string>
    <string name="exercise_hanviet_label">Sino-Vietnamese reading</string>
    <string name="exercise_hanviet_mismatch_label">Misleading Sino-Vietnamese reading</string>
    <string name="exercise_hanviet_of_word" translatable="false">%1$s: %2$s</string>
    <string name="exercise_hanviet_mismatch">The Sino-Vietnamese reading is “%1$s”, but it means “%2$s”.</string>
</resources>
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/di/PinyinModule.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.di

import com.vglstudio.tuthanh.core.exercise.pinyin.DataStorePinyinPreference
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface PinyinModule {
    @Binds
    fun bindPinyinPreference(impl: DataStorePinyinPreference): PinyinPreference
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/pinyin/PinyinPreference.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.pinyin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

/** The "Pinyin" switch of a question. The choice holds for every question and every lesson after it (KB-2). */
interface PinyinPreference {
    /** True until the learner switches it off. Comes after the first read from the device, and never fails. */
    val shown: Flow<Boolean>

    /** [shown] changes at once. Never throws: a choice that cannot be saved still holds until the app is closed. */
    suspend fun setShown(shown: Boolean)
}

@Singleton
internal class DataStorePinyinPreference @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val logger: AppLogger,
) : PinyinPreference {
    /** What was chosen since the app started. Null while only the saved choice counts. */
    private val chosen = MutableStateFlow<Boolean?>(null)

    private val saved: Flow<Boolean> = dataStore.data
        .retryWhen { cause, attempt ->
            if (cause !is IOException) return@retryWhen false
            if (attempt == 0L) logger.warn(TAG, "Could not read the switch", cause)
            emit(emptyPreferences())
            delay(min(1_000L shl attempt.coerceAtMost(5).toInt(), MAX_RETRY_DELAY_MILLIS))
            true
        }
        .map { it[SHOWN_KEY] ?: true }

    @OptIn(ExperimentalCoroutinesApi::class)
    override val shown: Flow<Boolean> =
        chosen.flatMapLatest { choice -> if (choice == null) saved else flowOf(choice) }.distinctUntilChanged()

    override suspend fun setShown(shown: Boolean) {
        chosen.value = shown
        logger.info(TAG, "Pinyin shown: $shown")
        try {
            dataStore.edit { it[SHOWN_KEY] = shown }
        } catch (error: IOException) {
            logger.warn(TAG, "Could not save the switch", error)
        }
    }

    private companion object {
        const val TAG = "exercise"
        val SHOWN_KEY = booleanPreferencesKey("exercise_pinyin_shown")
        const val MAX_RETRY_DELAY_MILLIS = 30_000L
    }
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/LessonSounds.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.audio.AudioFailure
import com.vglstudio.tuthanh.core.audio.AudioHandle
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonRunState
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.openingSound
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Plays the sounds of one [run]. Keep it next to the run, in the ViewModel, and make a new one with each new run: it
 * remembers which questions have played their sound by themselves. Turning the device then neither cuts a sound nor
 * starts it again. Main thread only.
 *
 * A sound stops when its question leaves the screen. Call [stop] as soon as the learner confirms leaving the lesson:
 * [scope], the `viewModelScope` of the lesson, is only cancelled once the next screen has come in, and that end is no
 * more than a safety net. The player itself stops the sound when the app goes to background.
 *
 * A file that cannot be played becomes a missing file in [files], so that the question offers the same ways out.
 */
@Stable
class LessonSounds(
    private val player: AudioPlayer,
    private val files: LessonFiles,
    private val run: LessonRun,
    private val scope: CoroutineScope,
) {
    private class Turn(val exerciseId: String, val path: AssetPath, val file: File, val handle: AudioHandle)

    private var turn: Turn? = null
    private val opened = mutableSetOf<String>()

    internal val state: StateFlow<AudioState> get() = player.state

    init {
        scope.launch {
            try {
                run.state.collect { if (it.asking?.exercise?.id != turn?.exerciseId) silence() }
            } finally {
                silence()
            }
        }
        scope.launch { player.state.collect { rejectBrokenFile() } }
    }

    /** The sound a question starts with. Does nothing the second time, unless the file turned out to be broken. */
    internal fun open(exercise: Exercise, path: AssetPath) {
        if (opened.add(exercise.id)) play(exercise, Sound(path))
    }

    /** A screen or a question that is on its way out must not start a sound that nobody would stop. */
    internal fun play(exercise: Exercise, sound: Sound) {
        if (!scope.isActive || run.state.value.asking?.exercise?.id != exercise.id) return
        val file = (files.state.value.of(sound.file) as? FileState.Ready)?.file ?: return
        turn = Turn(exercise.id, sound.file, file, player.play(file, sound.speed))
        // The same file failing twice in a row is one state of the player, so the second time has to be asked for.
        rejectBrokenFile()
    }

    /** Another app holding the sound, as in a call, is no fault of the file. */
    private fun rejectBrokenFile() {
        val broken = turn?.takeIf { player.state.value == AudioState.Failed(it.file, AudioFailure.UNPLAYABLE_FILE) }
            ?: return
        turn = null
        // It has not been heard: once it is back it plays by itself, like a file that came late.
        opened -= broken.exerciseId
        files.reject(broken.path)
    }

    /**
     * Silences the lesson at once. The question on screen does not start by itself any more, also when its file is
     * still on the way. A tap still plays, for a learner who stays after all. Only for leaving the lesson.
     */
    fun stop() {
        run.state.value.asking?.let { opened += it.exercise.id }
        silence()
    }

    /** Only ends the sound. No question loses its turn: the run may already be at the next one when a tap comes. */
    internal fun silence() {
        turn?.handle?.stop()
        turn = null
    }

    internal fun loadAgain(exercise: Exercise) = files.retry(exercise)
}

private val LessonRunState.asking: LessonStage.Asking? get() = stage as? LessonStage.Asking

/**
 * The sounds of [exercise], the question on screen, for [QuestionFrame]. [files] is the same state the frame gets.
 *
 * A question that has to be heard plays its sound once, as soon as the file is here and the screen is in front: while
 * the app is in background the player refuses, and the learner would come back to a question that stays silent.
 */
@Composable
fun rememberQuestionAudio(sounds: LessonSounds, exercise: Exercise, files: LessonFilesState): QuestionAudio {
    val playing by sounds.state.collectAsState()
    val opening = exercise.openingSound?.takeIf { files.of(it) is FileState.Ready }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(sounds, exercise.id, opening, lifecycle) {
        if (opening != null) lifecycle.withResumed { sounds.open(exercise, opening) }
    }
    return remember(sounds, exercise, files, playing) { DrawnAudio(sounds, exercise, files, playing) }
}

/** One moment of the sounds. A tap does what the button showed, also when the sound has ended since. */
private class DrawnAudio(
    private val sounds: LessonSounds,
    private val exercise: Exercise,
    private val files: LessonFilesState,
    private val playing: AudioState,
) : QuestionAudio {
    /** A file nobody asked for yet is about to be: `LessonFiles.enter` comes with the question. */
    override fun stateOf(sound: Sound): AudioButtonState = when (val file = files.of(sound.file)) {
        null, FileState.Loading -> AudioButtonState.Loading
        is FileState.Missing -> AudioButtonState.Failed
        is FileState.Ready -> when (playing) {
            AudioState.Playing(file.file, sound.speed) -> AudioButtonState.Playing
            else -> AudioButtonState.Idle
        }
    }

    override fun onTap(sound: Sound) {
        when (stateOf(sound)) {
            AudioButtonState.Loading -> Unit
            AudioButtonState.Idle -> sounds.play(exercise, sound)
            AudioButtonState.Playing -> sounds.silence()
            AudioButtonState.Failed -> sounds.loadAgain(exercise)
        }
    }
}

private val Sound.speed: AudioSpeed get() = if (slow) AudioSpeed.SLOW else AudioSpeed.NORMAL
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Question.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.isRight
import java.io.File

/** One question as it is on screen now, for the look of its type. */
data class Question<out E : Exercise>(
    val exercise: E,
    /** Every word of the lesson by id. */
    val words: Map<String, Word>,
    /** In the order to show. */
    val optionIds: List<String>,
    /** What the learner has chosen. Once there is [feedback] it is what was checked. */
    val chosen: List<String>,
    /** Null while the learner can still choose. */
    val feedback: AnswerFeedback?,
    /**
     * What the learner chose with the switch. Also true when the question has no switch because its pinyin is the
     * answer: a type that asks for the reading must keep the pinyin back itself until the question [isOver].
     */
    val showPinyin: Boolean,
    val audio: QuestionAudio,
    /** The files of the lesson as they are now. */
    val files: LessonFilesState,
    /** Replaces [chosen]. Choosing is not answering: that is the main button. */
    val onChoose: (List<String>) -> Unit,
) {
    /** No try is left, so the question may show everything it kept back. */
    val isOver: Boolean
        get() = feedback == AnswerFeedback.CORRECT || feedback == AnswerFeedback.WRONG_FINAL

    /** Null until the picture is here. The question is drawn again when that changes. */
    fun imageOf(path: AssetPath): File? = (files.of(path) as? FileState.Ready)?.file
}

/** How to draw one option. After a first wrong try the right one looks like any other. */
internal fun Question<*>.stateOf(optionId: String): AnswerState {
    val isChosen = optionId in chosen
    return when {
        feedback == null -> if (isChosen) AnswerState.Selected else AnswerState.Default
        isChosen -> if (feedback == AnswerFeedback.CORRECT) AnswerState.Correct else AnswerState.Wrong
        !isOver -> AnswerState.Default
        exercise.isRight(listOf(optionId)) -> AnswerState.Solution
        else -> AnswerState.Faded
    }
}

/** What a button at the bottom asks for. Each names the question the button was drawn for, see `LessonRun`. */
sealed interface QuestionAction {
    val exerciseId: String

    data class Check(override val exerciseId: String, val answer: List<String>) : QuestionAction

    data class Retry(override val exerciseId: String) : QuestionAction

    data class Next(override val exerciseId: String) : QuestionAction

    /** "Bỏ qua câu này": give it to `LessonRun.skipForMissingFile`. */
    data class Skip(override val exerciseId: String) : QuestionAction
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.R as DesignR
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.audioSemantics
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself. The real one comes from
 * [rememberQuestionAudio].
 *
 * [stateOf] is called while drawing but is no composable. Read it from Compose state (`mutableStateOf`), or give the
 * frame a new [QuestionAudio] for each change. With `StateFlow.value` the button would keep its old state.
 */
interface QuestionAudio {
    /** Null when there is nothing to offer: then no button shows. */
    fun stateOf(sound: Sound): AudioButtonState?

    /** Plays, stops or loads again, depending on the state. */
    fun onTap(sound: Sound)

    /** A question without sound. */
    object None : QuestionAudio {
        override fun stateOf(sound: Sound): AudioButtonState? = null

        override fun onTap(sound: Sound) = Unit
    }
}

/** "Nghe" or "Nghe chậm": two buttons for the same file must not have the same name. */
internal val Sound.defaultName: String
    @Composable get() =
        stringResource(if (slow) R.string.exercise_action_listen_slow else R.string.exercise_action_listen)

/**
 * Puts one line of words under [buttons] while one of their [sounds] is missing or broken. An icon alone does not tell
 * why there is nothing to hear. Every [SoundButton] and [SoundTextButton] goes inside one of these: they leave it to the
 * words to say what went wrong.
 */
@Composable
internal fun SoundsWithNotice(
    audio: QuestionAudio,
    sounds: List<Sound>,
    modifier: Modifier = Modifier,
    buttons: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        buttons()
        // Always here, also while empty: a screen reader only reads what is added to a live region it already knows.
        Box(
            modifier = Modifier
                .then(NoticeHeight)
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            if (sounds.any { audio.stateOf(it) == AudioButtonState.Failed }) {
                Text(
                    text = stringResource(DesignR.string.exercise_listen_failed),
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/**
 * No height while empty, except for one pixel over the buttons: Android does not know a node without a size. A row that
 * scrolls sideways has no width to fill, and the buttons may have taken all the height there is.
 */
private val NoticeHeight = Modifier.layout { measurable, constraints ->
    val room = constraints.copy(
        minWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth,
        minHeight = 1,
        maxHeight = constraints.maxHeight.coerceAtLeast(1),
    )
    val placeable = measurable.measure(room)
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** [name] says what is heard, for screen readers. */
@Composable
internal fun SoundButton(
    audio: QuestionAudio,
    sound: Sound,
    modifier: Modifier = Modifier,
    name: String = sound.defaultName,
) {
    val state = audio.stateOf(sound) ?: return
    AudioButton(
        state = state,
        onClick = { audio.onTap(sound) },
        modifier = modifier,
        contentDescription = name,
        failureInView = true,
    )
}

/** The wide form of [SoundButton], with its name in view. */
@Composable
internal fun SoundTextButton(audio: QuestionAudio, sound: Sound, modifier: Modifier = Modifier) {
    val state = audio.stateOf(sound) ?: return
    val icon = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle ->
            if (sound.slow) DesignR.drawable.ic_speed else DesignR.drawable.ic_volume_up
        AudioButtonState.Playing -> DesignR.drawable.ic_stop_fill
        AudioButtonState.Failed -> DesignR.drawable.ic_replay
    }
    AppButton(
        text = sound.defaultName,
        onClick = { audio.onTap(sound) },
        style = AppButtonStyle.Secondary,
        modifier = modifier.audioSemantics(state, sound.defaultName, failureInView = true),
        enabled = state != AudioButtonState.Loading,
        icon = painterResource(icon),
    )
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AppButton
import com.vglstudio.tuthanh.core.designsystem.component.AppButtonStyle
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage

/**
 * The screen around every question: the bar on top and the main button stay in place, the question scrolls between
 * them, and the panel with the feedback takes the place of the button once an answer is checked.
 *
 * [stage] and [progress] come from `LessonRun`, [words] from the lesson. Only what is chosen and not checked yet is
 * kept here. Give each [QuestionAction] to the function of `LessonRun` with its name. [pinyinShown] is null when the
 * question must not offer the switch. [files] is the state of `LessonFiles`, collected: give the new one on each change.
 * While a file the question needs is not here, its answer cannot be checked. [audio] comes from [rememberQuestionAudio].
 * [windowInsets] is the part of the window this screen must not draw content in.
 */
@Composable
fun QuestionFrame(
    stage: LessonStage.Asking,
    progress: LessonProgress,
    words: Map<String, Word>,
    types: ExerciseTypeRegistry,
    onAction: (QuestionAction) -> Unit,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    files: LessonFilesState,
    audio: QuestionAudio,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    val exercise = stage.exercise
    val type = types.of(exercise)
    var choice by rememberChoice(exercise.id, stage.tryNumber)
    val question = Question(
        exercise = exercise,
        words = words,
        optionIds = stage.optionIds,
        chosen = if (stage.feedback == null) choice else stage.answer,
        feedback = stage.feedback,
        showPinyin = pinyinShown ?: true,
        audio = audio,
        files = files,
        onChoose = { choice = it },
    )
    val sides = windowInsets.only(WindowInsetsSides.Horizontal)
    val top = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val bottom = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            LessonTopBar(
                current = progress.current,
                total = progress.total,
                onExit = onExit,
                pinyinShown = pinyinShown,
                onPinyinShownChange = onPinyinShownChange,
                modifier = Modifier.windowInsetsPadding(top),
            )
            Column(modifier = Modifier.weight(1f)) {
                // A new question starts at its top, and its look starts with nothing remembered from the one before.
                key(exercise.id) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(sides)
                            .padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        type.Content(question)
                    }
                }
                if (stage.feedback == null) {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(bottom)
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        if (files.canSkip(exercise)) {
                            AppButton(
                                text = stringResource(R.string.exercise_action_skip_question),
                                onClick = guardedTap(exercise.id) { onAction(QuestionAction.Skip(exercise.id)) },
                                style = AppButtonStyle.Secondary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        MainButton(question, stage.tryNumber, onAction)
                    }
                }
                // Always here, also while empty: a screen reader only reads what is added to a live region it already
                // knows. It then reads the panel from its title on, in the order on screen.
                Box(
                    modifier = Modifier
                        .then(PanelHeight)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                ) {
                    stage.feedback?.let { feedback ->
                        FeedbackPanel(
                            question = question,
                            feedback = feedback,
                            type = type,
                            action = { MainButton(question, stage.tryNumber, onAction) },
                            windowInsets = bottom,
                        )
                    }
                }
            }
        }
    }
}

/** The next step of the question. Until an answer is checked that is "Kiểm tra", or "Tiếp tục" on a card. */
@Composable
private fun MainButton(question: Question<*>, tryNumber: Int, onAction: (QuestionAction) -> Unit) {
    val exerciseId = question.exercise.id
    val (text, action) = when {
        question.optionIds.isEmpty() || question.isOver ->
            R.string.exercise_action_continue to QuestionAction.Next(exerciseId)

        question.feedback == AnswerFeedback.WRONG_FIRST ->
            R.string.exercise_action_retry to QuestionAction.Retry(exerciseId)

        else -> R.string.exercise_action_check to QuestionAction.Check(exerciseId, question.chosen)
    }
    PrimaryButton(
        text = stringResource(text),
        onClick = guardedTap(exerciseId, tryNumber, question.feedback) { onAction(action) },
        modifier = Modifier.fillMaxWidth(),
        // Without the sound it asks about, an answer would be a guess and would count as wrong.
        enabled = action !is QuestionAction.Check ||
            (action.answer.isNotEmpty() && !question.files.isBlocked(question.exercise)),
    )
}

/**
 * At most [PANEL_MAX_SHARE] of the height there is, so the question never disappears behind a long explanation. An empty
 * panel takes no height either, but it keeps one pixel that lies over the margin of the button: Android does not know a
 * node without a size.
 */
private val PanelHeight = Modifier.layout { measurable, constraints ->
    val maxHeight = (constraints.maxHeight * PANEL_MAX_SHARE).toInt().coerceAtLeast(1)
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth, minHeight = 1, maxHeight = maxHeight),
    )
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** The panels of the design take less than half. Large text on a low screen needs the limit. */
private const val PANEL_MAX_SHARE = 2f / 3
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/ExerciseRules.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import kotlin.random.Random

/** What the learner picks from, as sent in `answer` (contract, section 3). Empty for a card. */
internal val Exercise.optionIds: List<String>
    get() = when (this) {
        is IntroExercise -> emptyList()
        is ChooseMeaningExercise -> options.map { it.id }
        is TrueFalseExercise -> listOf("true", "false")
    }

internal fun Exercise.isRight(answer: List<String>): Boolean = when (this) {
    is IntroExercise -> false
    is ChooseMeaningExercise -> answer == listOf(answerId)
    is TrueFalseExercise -> answer == listOf(this.answer.toString())
}

/** With two options a second try would give the answer away (spec lesson, KB-4). */
internal val Exercise.hasSecondTry: Boolean get() = optionIds.size > 2

/** Every file the question shows or plays, also those heard only once it is over. */
internal fun Exercise.files(words: Map<String, Word>): List<AssetPath> = when (this) {
    is IntroExercise -> blocks.flatMap { block ->
        when (block) {
            is IntroBlock.WordCard -> listOfNotNull(block.word.audio, block.image)
            is IntroBlock.SentenceCard -> listOf(block.audio)
        }
    }

    is ChooseMeaningExercise -> when (val prompt = prompt) {
        is MeaningPrompt.Hanzi -> listOf(prompt.audio)
        is MeaningPrompt.Listen -> listOf(prompt.audio)
        is MeaningPrompt.Text -> wordIds.mapNotNull { words[it]?.audio }
    }

    is TrueFalseExercise -> listOfNotNull(context?.audio)
}

/** Files without which the question cannot be answered. A card, or a question with its text in view, needs none. */
internal val Exercise.requiredFiles: List<AssetPath>
    get() = listOfNotNull(openingSound)

/** What has to be heard to answer. It plays by itself once, when the question opens (spec lesson, KB-2). */
internal val Exercise.openingSound: AssetPath?
    get() = when (this) {
        is IntroExercise -> null
        is ChooseMeaningExercise -> (prompt as? MeaningPrompt.Listen)?.audio
        is TrueFalseExercise -> context?.takeIf { it.lines.isEmpty() }?.audio
    }

/** A random order in which every item has moved (Sattolo's algorithm), so a second try never looks the same. */
internal fun List<String>.reordered(random: Random): List<String> {
    val items = toMutableList()
    for (last in items.lastIndex downTo 1) {
        val other = random.nextInt(last)
        items[last] = items[other].also { items[other] = items[last] }
    }
    return items
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonFiles.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.run

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.File
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Files of one lesson (spec lesson, KB-1, KB-11). Downloads run in [scope], the `viewModelScope` of the lesson:
 * they stop when it is cancelled. Call from the main thread only.
 *
 * [RemoteAssets] itself reports a lost connection, which opens the common network dialog. Here the reason is only
 * passed on in [FileState.Missing].
 */
class LessonFiles(
    private val lesson: Lesson,
    private val assets: RemoteAssets,
    private val logger: AppLogger,
    private val scope: CoroutineScope,
) {
    private val downloads = mutableMapOf<AssetPath, Job>()
    private val mutableState = MutableStateFlow(LessonFilesState())
    val state: StateFlow<LessonFilesState> = mutableState.asStateFlow()

    /** Downloads every file. Returns when all have an outcome, after 10 seconds at most; the rest goes on. */
    suspend fun preload() {
        val jobs = lesson.exercises.flatMap { it.files(lesson.words) }.distinct().mapNotNull(::download)
        withTimeoutOrNull(PRELOAD_LIMIT) { jobs.joinAll() }
        val ready = state.value.files.values.count { it is FileState.Ready }
        logger.info(TAG, "Lesson ${lesson.id} opens with $ready of ${state.value.files.size} files")
    }

    /** Call when a question comes on screen: what it still lacks is downloaded, once. */
    fun enter(exercise: Exercise) {
        exercise.files(lesson.words).forEach(::download)
    }

    /** The retry button of a question. Failing again for a file it needs lets the learner skip the question. */
    fun retry(exercise: Exercise) {
        val missing = exercise.files(lesson.words).filter { state.value.of(it) is FileState.Missing }
        if (missing.isEmpty()) return
        logger.info(TAG, "Question ${exercise.id}: retry ${missing.size} files")
        mutableState.update { it.copy(retriedIds = it.retriedIds + exercise.id) }
        missing.forEach(::download)
    }

    /**
     * The file is here but cannot be played. For the learner that is the same as a file that did not come, so from now
     * on it is missing: [retry] asks [RemoteAssets] for it again.
     */
    internal fun reject(path: AssetPath) {
        if (state.value.of(path) !is FileState.Ready) return
        logger.warn(TAG, "Lesson ${lesson.id}: a file cannot be played")
        set(path, FileState.Missing(AssetFailureReason.OTHER))
    }

    /** "Tải lại bài": downloads only what [questions] still need. Returns the ids of those that can be asked now. */
    suspend fun reload(questions: List<Exercise>): Set<String> {
        questions.flatMap { it.requiredFiles }.distinct().mapNotNull(::download).joinAll()
        return questions.filterNot { state.value.isBlocked(it) }.map { it.id }.toSet()
    }

    /** Null when the file is here. A download already running is joined, not started again. */
    private fun download(path: AssetPath): Job? {
        if (state.value.of(path) is FileState.Ready) return null
        downloads[path]?.takeIf { it.isActive }?.let { return it }
        set(path, FileState.Loading)
        val job = scope.launch {
            val outcome = when (val result = assets.load(path)) {
                is AssetResult.Ready -> FileState.Ready(result.file)
                is AssetResult.Unavailable -> FileState.Missing(result.reason)
            }
            set(path, outcome)
        }
        downloads[path] = job
        return job
    }

    private fun set(path: AssetPath, file: FileState) {
        mutableState.update { it.copy(files = it.files + (path to file)) }
    }

    private companion object {
        const val TAG = "lesson-files"
        val PRELOAD_LIMIT = 10.seconds
    }
}

data class LessonFilesState(
    internal val files: Map<AssetPath, FileState> = emptyMap(),
    /** Questions whose retry button was used. */
    internal val retriedIds: Set<String> = emptySet(),
) {
    /** Null when nothing asked for this file yet. */
    fun of(path: AssetPath): FileState? = files[path]

    /** The question cannot be answered yet. Never true for a card, or for a question with its text in view. */
    fun isBlocked(exercise: Exercise): Boolean = exercise.requiredFiles.any { of(it) !is FileState.Ready }

    /** Show "Bỏ qua câu này": a file the question needs is still missing after one retry. */
    fun canSkip(exercise: Exercise): Boolean {
        val files = exercise.requiredFiles.map(::of)
        return exercise.id in retriedIds && files.any { it is FileState.Missing } && FileState.Loading !in files
    }
}

sealed interface FileState {
    data object Loading : FileState

    data class Ready(val file: File) : FileState

    /** Not here, or here but broken. [reason] is `NETWORK` for a lost connection; any other reason opens no dialog. */
    data class Missing(val reason: AssetFailureReason) : FileState
}
```

`core/exercise/src/main/res/values-vi/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="exercise_action_check">Kiểm tra</string>
    <string name="exercise_action_continue">Tiếp tục</string>
    <string name="exercise_action_retry">Làm lại</string>
    <string name="exercise_action_listen">Nghe</string>
    <string name="exercise_action_listen_slow">Nghe chậm</string>
    <string name="exercise_action_skip_question">Bỏ qua câu này</string>
    <string name="exercise_feedback_wrong_first">Chưa đúng, thử lại nhé</string>
    <string name="exercise_feedback_wrong_final">Chưa đúng. Đáp án: %1$s</string>
</resources>
```

`core/exercise/src/main/res/values/strings.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Keys are those of docs/features/lesson/design/README.md. Texts of single components are in :core:designsystem. -->
    <string name="exercise_action_check">Check</string>
    <string name="exercise_action_continue">Continue</string>
    <string name="exercise_action_retry">Try again</string>
    <string name="exercise_action_listen">Listen</string>
    <string name="exercise_action_listen_slow">Listen slowly</string>
    <string name="exercise_action_skip_question">Skip this question</string>
    <string name="exercise_feedback_wrong_first">Not quite, try again</string>
    <string name="exercise_feedback_wrong_final">Not quite. Answer: %1$s</string>
</resources>
```

**Trả lại khi có lỗi.** Chưa màn nào dùng phần này: revert commit squash là đủ. Sau khi T-013, T-014 hay T-022 đã merge thì sửa tiến.

### 3.2. Danh sách file

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Sửa | `core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt` | Trạng thái `Loading`, `audioSemantics`, `failureInView` |
| Sửa | `core/designsystem/src/main/res/values-vi/strings_exercise.xml` | Chữ tiếng Việt |
| Sửa | `core/designsystem/src/main/res/values/strings_exercise.xml` | Chữ tiếng Anh |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/di/PinyinModule.kt` | Hilt: `PinyinPreference` |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/pinyin/PinyinPreference.kt` | Lựa chọn ẩn, hiện pinyin, lưu bằng DataStore |
| Tạo | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/LessonSounds.kt` | `LessonSounds`, `rememberQuestionAudio` |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Question.kt` | Thêm `QuestionAction.Skip` |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt` | `SoundsWithNotice`, `SoundButton`, `SoundTextButton` |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt` | Khóa "Kiểm tra", nút "Bỏ qua câu này", bỏ giá trị mặc định |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/ExerciseRules.kt` | `openingSound` |
| Sửa | `core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/run/LessonFiles.kt` | `reject` |
| Sửa | `core/exercise/src/main/res/values-vi/strings.xml` | Chữ tiếng Việt |
| Sửa | `core/exercise/src/main/res/values/strings.xml` | Chữ tiếng Anh |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt` | Câu nghe giả, tham số `files`, `audio` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundFixture.kt` | File, bộ phát và bài học giả |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundTestBase.kt` | Mở câu trong một activity |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/pinyin/PinyinPreferenceTest.kt` | Test ở mục 4 |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanelTest.kt` | Tìm bảng bằng `panelRegion` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/MissingFileScreenTest.kt` | Test ở mục 4 |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/MissingFileTest.kt` | Test ở mục 4 |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/PanelSpeechTest.kt` | Tìm bảng bằng `panelRegion` |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameTest.kt` | Truyền `files`, `audio` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionSoundTest.kt` | Test ở mục 4 |
| Sửa | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SmallScreenTest.kt` | Tìm bảng bằng `panelRegion` |
| Tạo | `core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundsWithNoticeTest.kt` | Test ở mục 4 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AudioButtonTest.kt` | Mục 3.5 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogLayoutTest.kt` | Số nút "Nghe": 3 |
| Sửa | `core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogScreenshotTest.kt` | Chụp với đồng hồ đứng |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_top_bars_dark.png` | Ghi lại ảnh chuẩn, thêm loa đang tải |
| Sửa | `core/designsystem/src/test/screenshots/DesignSystem_top_bars_light.png` | Ghi lại ảnh chuẩn, thêm loa đang tải |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_sound-loading_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_sound-missing_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_sound-skip_dark.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_sound-skip_light.png` | Ảnh chuẩn mới |
| Tạo | `core/exercise/src/test/screenshots/LessonScreen_sound-skip_small.png` | Ảnh chuẩn mới: 360 x 640, chữ 200% |

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm đường dẫn nào; file của bài vẫn tải qua `RemoteAssets` như T-011
- **Quyền truy cập:** Không thêm
- **Thư viện và SDK:** Không thêm. `LocalLifecycleOwner` và `withResumed` đã có trên classpath của module

### 3.4. Phương án dự phòng

- **Điểm chưa chắc:** ảnh chuẩn vẽ trên macOS có thể lệch ảnh do CI Linux vẽ. Không ảnh nào có bóng mờ nên không dự kiến lệch, nhưng chưa kiểm trên Linux. Vòng chờ của loa đang tải được chụp ở thời điểm cố định 600 ms.
- **Điều kiện chuyển:** `pr-check` đỏ ở một trong bảy ảnh của mục 3.2, mọi test khác xanh.
- **Cách làm thay:** lấy `<module>/build/outputs/roborazzi/<Tên>_actual.png` trong artifact `build-and-test-reports` của lần chạy trên commit code (không phải commit test), chép về `<module>/src/test/screenshots/<Tên>.png`, bỏ hậu tố `_actual`. Chỉ làm khi đã mở ảnh `_compare.png` và thấy mép chữ hay nét lệch không quá 1 điểm ảnh. Lệch nhiều hơn thì là lỗi, sửa code.

### 3.5. Hành vi đã có bị đổi

Từ `scripts/existing-tests.py`, chạy trên bản sao của `b5d7986` có sẵn code của plan. Script còn kể 113 test mà plan chưa nhắc tên, trùng các tên chung `Loading`, `files`, `reject`, `LessonFiles`. Trong đó chỉ `LessonFilesTest` chạm code của plan, đã có ở bảng dưới; các test khác là của module và lớp không liên quan. Tất cả xanh ở lần chạy `scripts/check.sh` của mục 4.1.

| Hành vi cũ | Hành vi mới (câu của mục 3.1) | Test có sẵn khẳng định hành vi cũ | Giữ, hay câu khẳng định mới |
| --- | --- | --- | --- |
| Loa có ba trạng thái, mọi trạng thái nhận chạm | Thêm `Loading`, không nhận chạm | `AudioButtonTest.everyState_takesTaps` (T-009) | Viết lại theo ADR-0031, tên mới `everyState_takesTaps_exceptLoading`: các lần chạm nhận được là `listOf(Idle, Playing, Failed)`, và nút `Loading` có `assertIsNotEnabled()`. Ý định giữ nguyên: mọi loa dùng được đều nhận chạm |
| Ba hình khác nhau | Bốn hình | `AudioButtonTest.everyState_hasItsSizeColorsAndIcon` (T-009) | Chỉ thêm dữ liệu của trạng thái mới (ADR-0029): màu nền của `Loading`, `assertEquals("four different icons", 4, ...)` |
| Lời đọc của ba trạng thái | Thêm lời "Đang tải"; loa lỗi có `failureInView` thì không đọc trạng thái | `AudioButtonTest.everyState_isAButtonWithANameAndAState` (T-009) | Giữ mọi câu cũ, kể cả "Chưa tải được tiếng" khi `failureInView` tắt; thêm câu cho hai trường hợp mới |
| Trang mẫu có hai nút tên "Nghe" | Ba nút, vì trang vẽ mọi giá trị của `AudioButtonState` | `TopBarCatalogLayoutTest.topBarCatalog_fitsFrame` (T-009) | Cập nhật số đếm từ 2 thành 3, theo ADR-0029, quyết định 2 (test đỏ chỉ vì dữ liệu chưa có dòng enum mới). Vẫn đếm đúng số; các câu khác giữ nguyên |
| Trang mẫu không có gì chạy mãi | Có vòng chờ | `TopBarCatalogScreenshotTest.light`, `dark` (T-009) | Giữ trang, khung và tên ảnh; chụp với đồng hồ đứng ở 600 ms. Ghi lại hai ảnh |
| `files`, `audio` của `QuestionFrame` có giá trị mặc định | Bắt buộc truyền | `QuestionFrameTest` và `FrameFixture.kt` (T-012) | Chỉ thêm tham số vào lời gọi; câu khẳng định giữ nguyên |
| Khung có đúng một vùng `liveRegion`, là bảng phản hồi | Mỗi hàng loa có thêm một vùng cho dòng chữ | 11 test của `FeedbackPanelTest`, bốn test của `SmallScreenTest`, `PanelSpeechTest.panel_isReadByItself` (T-012): đỏ vì tìm bảng bằng "vùng `liveRegion` duy nhất" | Chỉ đổi cách tìm: `panelRegion` trong `FrameFixture.kt` là vùng `liveRegion` nằm ngoài phần cuộn của câu hỏi, vẫn đòi đúng một vùng như vậy. Mọi câu khẳng định giữ nguyên, và `FeedbackPanelTest` giữ test `wrongFinal_withABlankExplanation_saysWhyTheChoiceIsWrong` mà T-012 thêm sau rà soát. Đột biến s48 (bảng mất `liveRegion`) cho thấy các test này vẫn bắt được lỗi |
| Nút chính bật ngay khi có lựa chọn | Khóa khi câu phải nghe chưa có tiếng | `QuestionFrameTest.check_waitsForAChoiceThatCanStillChange` (T-012) | Giữ: câu của test không cần nghe |
| `requiredFiles` tự liệt kê | Suy ra từ `openingSound`, cùng kết quả | `LessonFilesTest` (T-011) | Giữ nguyên |

Chín ảnh chuẩn của T-012 và mọi ảnh khác của hai module không đổi byte nào.

## 4. Kiểm thử

Thứ tự làm:

1. So các file "Sửa" với `b5d7986` như mục 3.1 nói.
2. Viết các file test và khung (cuối mục này). Chưa viết `PinyinModule.kt`, bốn file chữ, `ExerciseRules.kt` và `LessonFiles.kt`. Chạy lệnh test bên dưới, phải thấy: `:core:exercise` 152 test, 42 đỏ; `AudioButtonTest` và `*TopBar*` 15 test, 3 đỏ; không có lỗi biên dịch. Commit test gồm các file đó.
3. Viết các file của mục 3.1, đè lên khung. Chạy lại: mọi test xanh.
4. Ghi ảnh, mở xem cả bảy ảnh, rồi chạy `scripts/check.sh`. Commit code gồm code, chữ và bảy ảnh.

```bash
./gradlew :core:exercise:testDebugUnitTest :core:designsystem:testDebugUnitTest --tests '*AudioButtonTest' --tests '*TopBar*' --continue
./gradlew :core:exercise:ktlintCheck :core:designsystem:ktlintCheck
```

`--tests` chỉ áp cho task đứng ngay trước nó, nên `:core:exercise` chạy hết test của module.

**Năm screenshot test mới và hai test ảnh của trang mẫu xanh ở khung là bình thường:** `testDebugUnitTest` không so ảnh. Lỗi biên dịch không tính là đỏ đúng lý do.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| DOD-1, tự phát | Compose UI test | `QuestionSoundTest.listeningQuestion_playsOnceByItself`, `questionWithItsTextInView_onlyPlaysOnATap`, `secondTry_staysSilent`, `nextListeningQuestion_playsItsOwnSound` |
| DOD-1, nghe chậm | Compose UI test | `QuestionSoundTest.slowButton_playsTheSameFileSlowly` |
| DOD-1, xoay máy, rời app | Compose UI test, dựng lại activity và đưa ra nền | `QuestionSoundTest.turning_neitherCutsNorRepeatsTheSound`, `comingBack_doesNotRepeatTheSound`, `fileThatComesInBackground_playsOnReturn` |
| KB-2, tiếng dừng khi rời câu | Compose UI test | `QuestionSoundTest.nextQuestion_stopsTheSoundBefore`, `questionThatIsGone_staysSilent`, `endOfTheLesson_stopsTheSound`, `leavingTheLesson_stopsTheSoundForGood` |
| KB-2, tiếng dừng ngay khi xác nhận thoát | Compose UI test | `QuestionSoundTest.exitConfirmed_stopsTheSoundAtOnce`, `exitConfirmed_beforeTheFileIsHere_staysSilent`, `exitConfirmed_thenFileComesInBackground_staysSilentOnReturn`; ở lại bài: `stayingAfterAll_canStillBeHeard` |
| KB-2, chạm dừng loa của câu cũ không lấy lượt tự phát của câu sau | Compose UI test, đồng hồ đứng | `QuestionSoundTest.tapThatStopsTheQuestionBefore_leavesTheNextOneItsTurn` |
| DOD-2 | Compose UI test | `MissingFileTest.missing_canBeLoadedAgain`, `missingAgain_canBeSkipped`, `skip_ignoresATapTheMomentItAppears`, `questionThatCanDoWithoutItsSound_isNotHeldUp` |
| DOD-3, DOD-4 | Compose UI test | `MissingFileTest.loading_isShownAndLocksCheck`, `missing_canBeLoadedAgain` |
| KB-1, file không phát được | Compose UI test | `MissingFileTest.brokenFile_isLikeAMissingOne`, `brokenAgain_canBeSkipped`, `fileThatBreaksWhilePlaying_isLikeAMissingOne`, `fileThatBreaksAfterTheAnswer_doesNotHoldUpTheLesson`, `questionThatCanDoWithoutItsSound_isNotHeldUpByABrokenFile`; máy bận ở `QuestionSoundTest.soundThatIsRefused_isNotAMissingFile` |
| KB-1, dòng chữ khi loa lỗi | Compose UI test | `assertSaysWhy` trong mọi test thiếu file ở hai dòng trên: có một dòng, nằm dưới các loa, loa không đọc lại câu đó. Không có dòng khi đang tải hay đã tải xong: `MissingFileTest.loading_isShownAndLocksCheck`, `missing_canBeLoadedAgain` |
| Dòng chữ tự đọc | Compose UI test | `MissingFileTest.words_areReadOutWhenTheyAppear`: vùng `liveRegion` có trước khi có chữ, và chữ nằm trong vùng đó. `SoundsWithNoticeTest.ordinaryPlace_emptyRegionHasASize`: vùng rỗng vẫn có cỡ |
| Hàng loa ở nơi bố cục chật hay không giới hạn | Compose UI test, loa thường và loa lỗi | `SoundsWithNoticeTest.scrollingRow_idle`, `scrollingRow_failed`, `intrinsicWidth_idle`, `intrinsicWidth_failed`, `heightOfTheButton_idle`, `heightOfTheButton_failed`: không ném lỗi, loa giữ cỡ tự nhiên |
| DOD-5 | Unit test | `PinyinPreferenceTest.choice_isKeptForTheNextStart`, `choiceThatCannotBeSaved_stillHoldsAndIsLogged`, `choice_showsBeforeItIsSaved`, `savedChoice_comesOnceItCanBeRead` |
| DOD-6 | Compose UI test | Loa: `AudioButtonTest.everyState_isAButtonWithANameAndAState`; tên và trạng thái đọc qua `spokenState` ở `MissingFileTest`, `QuestionSoundTest`. Công tắc Pinyin, test có sẵn của T-009: `AppChipTest.isASwitch` (vai trò, bật tắt, nhãn), `TopBarTest.lessonTopBar_isReadInWords`, `TopBarTest.lessonTopBar_withoutPinyinSwitch`. "Bỏ qua câu này", tìm và bấm bằng chính nhãn: `MissingFileTest.missingAgain_canBeSkipped`, `MissingFileSmallScreenTest.upright_everythingCanBeReached` |
| DOD-7 | Compose UI test, chữ 200% | `MissingFileSmallScreenTest.upright_everythingCanBeReached`, `turned_everythingCanBeReached`: cuộn tới được hai loa, dòng chữ và lựa chọn cuối; hai nút đáy hiện đủ; không chữ nào bị cắt |
| Màn hình thấp | Screenshot test khung `w360dp-h640dp-xxhdpi`, trạng thái nhiều nội dung nhất | `LessonScreen_sound-skip_small.png` |
| Ảnh của các trạng thái | Screenshot test | `LessonScreen_sound-loading_light`, `LessonScreen_sound-missing_light`, `LessonScreen_sound-skip_light`, `LessonScreen_sound-skip_dark`. Thiết kế không có ảnh để so |
| Trang mẫu | Screenshot test | `DesignSystem_top_bars_light`, `DesignSystem_top_bars_dark` ghi lại vì có thêm loa đang tải |
| Ảnh đúng ý | Kiểm tra thủ công (người: xem ảnh chuẩn) | Mở bảy ảnh |
| Tiếng thật, trình đọc thật | Kiểm tra thủ công (máy thật: TalkBack) | Chưa làm được ở task này vì chưa màn nào mở được khung. Danh sách ở mục 6, phần T-017 |

Ghi ảnh, rồi trả mọi ảnh ngoài mục 3.2 bằng `git checkout -- <ảnh>`. Chỉ năm ảnh được thêm và hai ảnh được đổi:

```bash
./gradlew :core:exercise:recordRoborazziDebug :core:exercise:testDebugUnitTest --rerun
./gradlew :core:designsystem:recordRoborazziDebug :core:designsystem:testDebugUnitTest --rerun
git status --short -- '*/src/test/screenshots/*'
```

**Ngoại lệ viết test trước:** năm screenshot test mới. `PinyinModule.kt` chỉ là phần nối Hilt, đã thử ở mục 4.1. Ở commit test, `scripts/check.sh` có thể tự ghi ảnh từ khung: không commit các ảnh đó, xóa trước khi làm tiếp.

**Đột biến đối chứng.** Đã thử 54 đột biến, tất cả có test đỏ. Tất cả chạy trên code cuối, nền `b5d7986`. Phiên chạy lại các dòng ghi "chạy lại"; file nào phải sửa khác plan thì chạy lại mọi dòng của file đó. Mỗi lần đổi bằng Edit trên code đã commit, xem `git diff --stat -- <tệp>`, thấy test đỏ rồi trả bằng `git checkout -- <tệp>`. Cột cuối là số test đỏ đã thấy và một test trong số đó.

| Mã | Tệp | Chữ cũ | Chữ mới | Test đỏ |
| --- | --- | --- | --- | --- |
| s01, chạy lại | `LessonSounds.kt` | `if (opened.add(exercise.id)) play` | `play` | 4, `QuestionSoundTest.turning_neitherCutsNorRepeatsTheSound` |
| s02, chạy lại | `LessonSounds.kt` | `lifecycle.withResumed { sounds.open(exercise, opening) }` | `sounds.open(exercise, opening)` | 1, `QuestionSoundTest.fileThatComesInBackground_playsOnReturn` |
| s05, chạy lại | `LessonSounds.kt` | `if (it.asking?.exercise?.id != turn?.exerciseId) silence()` | `Unit` | 3, `QuestionSoundTest.nextQuestion_stopsTheSoundBefore` |
| s06 | `LessonSounds.kt` | `} finally {`<br>`silence()`<br>`}` | `} finally {`<br>`}` | 1, `QuestionSoundTest.leavingTheLesson_stopsTheSoundForGood` |
| s49, chạy lại | `LessonSounds.kt` | `run.state.value.asking?.let { opened += it.exercise.id }` | bỏ | 2, `QuestionSoundTest.exitConfirmed_beforeTheFileIsHere_staysSilent` |
| s50, chạy lại | `LessonSounds.kt` | `run.state.value.asking?.let { opened += it.exercise.id }`<br>`silence()` | `run.state.value.asking?.let { opened += it.exercise.id }` | 2, `QuestionSoundTest.stayingAfterAll_canStillBeHeard` |
| s51, chạy lại | `LessonSounds.kt` | `!= turn?.exerciseId) silence()` | `!= turn?.exerciseId) stop()` | 19, `MissingFileTest.missing_canBeLoadedAgain` |
| s52 | `LessonSounds.kt` | `run.state.value.asking?.let { opened += it.exercise.id }`<br>`silence()` và `import kotlinx.coroutines.flow.StateFlow` | `silence()`<br>`scope.cancel()` và `import kotlinx.coroutines.cancel`<br>`import kotlinx.coroutines.flow.StateFlow` | 3, `QuestionSoundTest.stayingAfterAll_canStillBeHeard` |
| s07 | `LessonSounds.kt` | `!scope.isActive \|\|` | bỏ | 1, `QuestionSoundTest.leavingTheLesson_stopsTheSoundForGood` |
| s08 | `LessonSounds.kt` | `\|\| run.state.value.asking?.exercise?.id != exercise.id) return`<br>`val file` | `) return`<br>`val file` | 1, `QuestionSoundTest.questionThatIsGone_staysSilent` |
| s40 | `LessonFiles.kt` | `set(path, FileState.Missing(AssetFailureReason.OTHER))` | bỏ | 5, `MissingFileTest.brokenFile_isLikeAMissingOne` |
| s09 | `LessonSounds.kt` | `player.play(file, sound.speed)` | `player.play(file, AudioSpeed.NORMAL)` | 1, `QuestionSoundTest.slowButton_playsTheSameFileSlowly` |
| s10 | `LessonSounds.kt` | `AudioState.Playing(file.file, sound.speed) ->` | `(playing as? AudioState.Playing)?.takeIf { it.file == file.file } ->` | 2, `QuestionSoundTest.slowButton_playsTheSameFileSlowly` |
| s11 | `LessonSounds.kt` | `remember(sounds, exercise, files, playing)` | `remember(sounds, exercise, files)` | 4, `QuestionSoundTest.slowButton_playsTheSameFileSlowly` |
| s12, chạy lại | `LessonSounds.kt` | `remember(sounds, exercise, files, playing)` | `remember(sounds, exercise, playing)` | 9, `MissingFileTest.missing_canBeLoadedAgain` |
| s13 | `LessonSounds.kt` | `player.state.value == AudioState.Failed(it.file, AudioFailure.UNPLAYABLE_FILE)` | `(player.state.value as? AudioState.Failed)?.file == it.file` | 1, `QuestionSoundTest.soundThatIsRefused_isNotAMissingFile` |
| s14, chạy lại | `LessonSounds.kt` | `files.reject(broken.path)` | bỏ | 5, `MissingFileTest.brokenFile_isLikeAMissingOne` |
| s15 | `LessonSounds.kt` | `opened -= broken.exerciseId` | bỏ | 3, `MissingFileTest.brokenFile_isLikeAMissingOne` |
| s16, chạy lại | `LessonSounds.kt` | `rejectBrokenFile()`<br>`}`<br>``<br>`/** Another` | `}`<br>``<br>`/** Another` | 3, `MissingFileTest.brokenFile_isLikeAMissingOne` |
| s17 | `LessonSounds.kt` | `scope.launch { player.state.collect { rejectBrokenFile() } }` | bỏ | 2, `MissingFileTest.fileThatBreaksWhilePlaying_isLikeAMissingOne` |
| s18 | `LessonSounds.kt` | `null, FileState.Loading -> AudioButtonState.Loading` | `null, FileState.Loading -> AudioButtonState.Idle` | 2, `MissingFileTest.missing_canBeLoadedAgain` |
| s19 | `LessonSounds.kt` | `AudioButtonState.Playing -> sounds.silence()` | `AudioButtonState.Playing -> sounds.play(exercise, sound)` | 1, `QuestionSoundTest.questionWithItsTextInView_onlyPlaysOnATap` |
| s53, chạy lại | `LessonSounds.kt` | `AudioButtonState.Playing -> sounds.silence()` | `AudioButtonState.Playing -> sounds.stop()` | 1, `QuestionSoundTest.tapThatStopsTheQuestionBefore_leavesTheNextOneItsTurn` |
| s20, chạy lại | `LessonSounds.kt` | `AudioButtonState.Failed -> sounds.loadAgain(exercise)` | `AudioButtonState.Failed -> Unit` | 8, `MissingFileTest.missing_canBeLoadedAgain` |
| s21, chạy lại | `QuestionFrame.kt` | `&& !question.files.isBlocked(question.exercise)` | bỏ | 6, `MissingFileTest.missing_canBeLoadedAgain` |
| s22, chạy lại | `QuestionFrame.kt` | `if (files.canSkip(exercise)) {` | `if (true) {` | 6, `MissingFileTest.missing_canBeLoadedAgain` |
| s23 | `QuestionFrame.kt` | `if (files.canSkip(exercise)) {` | `if (false) {` | 5, `MissingFileSmallScreenTest.turned_everythingCanBeReached` |
| s24, chạy lại | `QuestionFrame.kt` | `onClick = guardedTap(exercise.id) { onAction(QuestionAction.Skip(exercise.id)) }` | `onClick = { onAction(QuestionAction.Skip(exercise.id)) }` | 1, `MissingFileTest.skip_ignoresATapTheMomentItAppears` |
| s25 | `QuestionFrame.kt` | `verticalArrangement = Arrangement.spacedBy(Spacing.sm),` | `verticalArrangement = Arrangement.spacedBy((-Spacing.md)),` | 2, `MissingFileSmallScreenTest.turned_everythingCanBeReached` |
| s26 | `ExerciseRules.kt` | `get() = listOfNotNull(openingSound)` | `get() = files(emptyMap())` | 16, `MissingFileTest.questionThatCanDoWithoutItsSound_isNotHeldUpByABrokenFile` |
| s27 | `ExerciseRules.kt` | `context?.takeIf { it.lines.isEmpty() }?.audio` | `context?.audio` | 1, `LessonFilesTest.fileNotNeededToAnswer_doesNotBlock` |
| s28, chạy lại | `AudioButton.kt` | `enabled = state != AudioButtonState.Loading` | `enabled = true` | 2, `MissingFileTest.loading_isShownAndLocksCheck` |
| s29 | `AudioButton.kt` | `Box(modifier = Modifier.clearAndSetSemantics {})` | `Box` | 1, `AudioButtonTest.everyState_isAButtonWithANameAndAState` |
| s30 | `AudioButton.kt` | `AudioButtonState.Loading -> stringResource(R.string.exercise_listen_loading)` | `AudioButtonState.Loading -> null` | 3, `MissingFileTest.missing_canBeLoadedAgain` |
| s31 | `PinyinPreference.kt` | `chosen.value = shown` và `dataStore.edit { it[SHOWN_KEY] = shown }` | bỏ và `dataStore.edit { it[SHOWN_KEY] = shown }`<br>`chosen.value = shown` | 2, `PinyinPreferenceTest.choiceThatCannotBeSaved_stillHoldsAndIsLogged` |
| s32, chạy lại | `PinyinPreference.kt` | `catch (error: IOException)` | `catch (error: IllegalStateException)` | 1, `PinyinPreferenceTest.choiceThatCannotBeSaved_stillHoldsAndIsLogged` |
| s33 | `PinyinPreference.kt` | `if (cause !is IOException) return@retryWhen false` | `return@retryWhen false` | 1, `PinyinPreferenceTest.savedChoice_comesOnceItCanBeRead` |
| s34 | `PinyinPreference.kt` | `if (attempt == 0L)` | bỏ | 1, `PinyinPreferenceTest.savedChoice_comesOnceItCanBeRead` |
| s35 | `PinyinPreference.kt` | `"exercise_pinyin_shown"` | `"pinyin"` | 1, `PinyinPreferenceTest.savedChoice_comesOnceItCanBeRead` |
| s36 | `PinyinPreference.kt` | `?: true }` | `?: false }` | 3, `PinyinPreferenceTest.savedChoice_comesOnceItCanBeRead` |
| s37 | `QuestionAudio.kt` | `if (slow) R.string.exercise_action_listen_slow else R.string.exercise_action_listen` | `R.string.exercise_action_listen` | 20, `MissingFileSmallScreenTest.turned_everythingCanBeReached` |
| s38 | `QuestionAudio.kt` | `enabled = state != AudioButtonState.Loading` | `enabled = true` | 1, `MissingFileTest.loading_isShownAndLocksCheck` |
| s39 | `QuestionAudio.kt` | `modifier = modifier.audioSemantics(state, sound.defaultName, failureInView = true)` | `modifier = modifier` | 7, `MissingFileSmallScreenTest.turned_everythingCanBeReached` |
| s41, chạy lại | `QuestionAudio.kt` | `if (sounds.any { audio.stateOf(it) == AudioButtonState.Failed }) {` | `if (false) {` | 12, `MissingFileSmallScreenTest.turned_everythingCanBeReached` |
| s42 | `QuestionAudio.kt` | `if (sounds.any { audio.stateOf(it) == AudioButtonState.Failed }) {` | `if (sounds.any { audio.stateOf(it) != AudioButtonState.Idle }) {` | 2, `MissingFileTest.missing_canBeLoadedAgain` |
| s43, chạy lại | `QuestionAudio.kt` | `.semantics { liveRegion = LiveRegionMode.Polite },` | `,` | 8, `MissingFileTest.words_areReadOutWhenTheyAppear` |
| s44, chạy lại | `QuestionAudio.kt` | `.semantics { liveRegion = LiveRegionMode.Polite },` | `.semantics { if (sounds.any { audio.stateOf(it) == AudioButtonState.Failed }) liveRegion = LiveRegionMode.Polite },` | 5, `MissingFileTest.words_areReadOutWhenTheyAppear` |
| s45 | `AudioButton.kt` | `if (failureInView) null else stringResource(R.string.exercise_listen_failed)` | `stringResource(R.string.exercise_listen_failed)` | 7, `MissingFileTest.missing_canBeLoadedAgain` |
| s46, chạy lại | `QuestionAudio.kt` | `sound.defaultName, failureInView = true)` | `sound.defaultName)` | 2, `MissingFileTest.missing_canBeLoadedAgain` |
| s48, chạy lại | `QuestionFrame.kt` | `.then(PanelHeight)`<br>`.semantics { liveRegion = LiveRegionMode.Polite },` | `.then(PanelHeight),` | 19, `FeedbackPanelTest.typeWithoutOneAnswer_onlySaysWrong` |
| s47, chạy lại | `QuestionAudio.kt` | `failureInView = true,` | bỏ | 6, `MissingFileTest.missing_canBeLoadedAgain` |
| s54, chạy lại | `QuestionAudio.kt` | `if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth` | `constraints.maxWidth` | 4, `SoundsWithNoticeTest.intrinsicWidth_failed` |
| s55, chạy lại | `QuestionAudio.kt` | `maxHeight = constraints.maxHeight.coerceAtLeast(1),` | bỏ | 3, `SoundsWithNoticeTest.intrinsicWidth_idle` |
| s56 | `QuestionAudio.kt` | `if (constraints.hasBoundedWidth) constraints.maxWidth else constraints.minWidth` | `constraints.minWidth` | 1, `SoundsWithNoticeTest.ordinaryPlace_emptyRegionHasASize` |

**Test.** `SoundFixture.kt` có file giả chờ tới khi test cho về (`WaitingAssets`), bộ phát giả từ chối lúc ở nền (`ForegroundPlayer`, luật mà `FakeAudioPlayer` bỏ qua), và `LessonInViewModel` ghép `LessonFiles`, `LessonRun`, `LessonSounds` thật. `SoundTestBase.kt` mở câu trong một activity riêng, xoay và đưa ra nền được.

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FrameFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.component.ToneWordHeadline
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/** The word, options and texts of the design, `LessonScreen_wrong-first_light.md` and its neighbours. */
internal val thing = Word(
    id = "w_dongxi",
    hanzi = "东西",
    syllables = listOf(Syllable("东", "dōng", "d", "ong", 1), Syllable("西", "xi", "x", "i", 5)),
    meaning = "đồ vật",
    sinoVietnamese = SinoVietnamese("đông tây", note = null, sameMeaning = false),
    audio = audioOf("dongxi"),
    hskLevel = 1,
)

internal val teacher = Word(
    id = "w_laoshi",
    hanzi = "老师",
    syllables = listOf(Syllable("老", "lǎo", "l", "ao", 3), Syllable("师", "shī", "sh", "i", 1)),
    meaning = "thầy cô giáo",
    sinoVietnamese = SinoVietnamese("lão sư", note = null, sameMeaning = true),
    audio = null,
    hskLevel = 1,
)

internal const val RIGHT = "right"
internal const val WRONG = "wrong"
internal const val OTHER = "other"
internal const val WHY_WRONG = "“Đông” và “tây” là nghĩa của từng chữ. Ghép lại thành một từ khác."
internal const val EXPLANATION = "Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật."

/** [OTHER] is wrong and the lesson does not say why. */
internal fun meaningOfThing(id: String = "q6", explanation: String? = EXPLANATION) = ChooseMeaningExercise(
    id = id,
    wordIds = listOf(thing.id),
    explanation = explanation,
    prompt = MeaningPrompt.Hanzi(thing.hanzi, audioOf("dongxi")),
    options = listOf(
        MeaningOption(RIGHT, OptionLabel.Meaning("đồ vật"), whyWrong = null),
        MeaningOption(WRONG, OptionLabel.Meaning("đông và tây"), whyWrong = WHY_WRONG),
        MeaningOption(OTHER, OptionLabel.Meaning("phía đông"), whyWrong = null),
    ),
    answerId = RIGHT,
)

/** Stands in for the type of T-014, close enough to compare the frame with the design. */
internal open class FakeChoice : ExerciseType<ChooseMeaningExercise> {
    override val type = ExerciseTypes.CHOOSE_MEANING

    @Composable
    override fun Content(question: Question<ChooseMeaningExercise>) {
        (question.exercise.prompt as? MeaningPrompt.Listen)?.let { return Listening(question, it) }
        QuestionTitle("Từ này nghĩa là gì?")
        question.exercise.wordIds.mapNotNull { question.words[it] }.forEach { word ->
            SoundsWithNotice(question.audio, listOfNotNull(word.audio?.let { Sound(it) })) {
                ToneWordHeadline(
                    syllables = word.toneSyllables,
                    showPinyin = question.showPinyin,
                    feedbackOpen = question.feedback != null,
                    trailing = { word.audio?.let { SoundButton(question.audio, Sound(it), name = "Nghe") } },
                )
            }
        }
        AnswerOptions(question) { Text(question.exercise.labelOf(it)) }
    }

    /** Both buttons a question can have for one file. */
    @Composable
    private fun Listening(question: Question<ChooseMeaningExercise>, prompt: MeaningPrompt.Listen) {
        QuestionTitle("Nghe rồi chọn nghĩa")
        val sounds = listOf(Sound(prompt.audio), Sound(prompt.audio, slow = true))
        SoundsWithNotice(question.audio, sounds) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                SoundButton(question.audio, sounds.first())
                SoundTextButton(question.audio, sounds.last())
            }
        }
        AnswerOptions(question) { Text(question.exercise.labelOf(it)) }
    }

    @Composable
    override fun rightAnswer(exercise: ChooseMeaningExercise): String? = exercise.labelOf(exercise.answerId)

    override fun whyWrong(exercise: ChooseMeaningExercise, answer: List<String>): String? =
        exercise.options.firstOrNull { it.id in answer }?.whyWrong
}

private fun ChooseMeaningExercise.labelOf(optionId: String): String =
    when (val label = options.first { it.id == optionId }.label) {
        is OptionLabel.Meaning -> label.text
        is OptionLabel.Hanzi -> label.hanzi
    }

internal class FakeCard : ExerciseType<IntroExercise> {
    override val type = ExerciseTypes.INTRO

    @Composable
    override fun Content(question: Question<IntroExercise>) {
        QuestionTitle("Thẻ ${question.exercise.id}")
        question.exercise.blocks.filterIsInstance<IntroBlock.WordCard>().forEach { card ->
            card.image?.let { question.imageOf(it) }?.let { Text("Hình ${it.name}") }
        }
    }
}

internal val fakeTypes = ExerciseTypeRegistry(setOf(FakeChoice(), FakeCard()))

internal object ReadyAudio : QuestionAudio {
    override fun stateOf(sound: Sound) = AudioButtonState.Idle

    override fun onTap(sound: Sound) = Unit
}

/** What the lesson screen does with a run. Every action is also kept in [actions]. */
@Composable
internal fun RunningFrame(
    run: LessonRun,
    words: Map<String, Word> = mapOf(thing.id to thing),
    actions: MutableList<QuestionAction> = mutableListOf(),
    fontScale: Float = 1f,
    files: LessonFilesState = LessonFilesState(),
    audioOf: @Composable (Exercise) -> QuestionAudio = { QuestionAudio.None },
) {
    val state by run.state.collectAsState()
    val stage = state.stage as? LessonStage.Asking ?: return
    var pinyinShown by remember { mutableStateOf(true) }
    CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
        AppTheme(darkTheme = false) {
            QuestionFrame(
                stage = stage,
                progress = state.progress,
                words = words,
                types = fakeTypes,
                onAction = { action ->
                    actions += action
                    when (action) {
                        is QuestionAction.Check -> run.answer(action.exerciseId, action.answer)
                        is QuestionAction.Retry -> run.retry()
                        is QuestionAction.Next -> run.next(action.exerciseId)
                        is QuestionAction.Skip -> run.skipForMissingFile(action.exerciseId)
                    }
                },
                onExit = {},
                pinyinShown = pinyinShown,
                onPinyinShownChange = { pinyinShown = it },
                files = files,
                audio = audioOf(stage.exercise),
            )
        }
    }
}

internal fun asking(
    feedback: AnswerFeedback? = null,
    answer: String? = null,
    exercise: Exercise = meaningOfThing(),
    optionIds: List<String> = listOf(RIGHT, WRONG, OTHER),
) = LessonStage.Asking(
    exercise = exercise,
    tryNumber = if (feedback == AnswerFeedback.WRONG_FINAL) 2 else 1,
    optionIds = optionIds,
    answer = listOfNotNull(answer),
    feedback = feedback,
)

/** One moment of question 6 of 14, with the system bars of the design. */
@Composable
internal fun StillFrame(
    stage: LessonStage.Asking,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
    words: List<Word> = listOf(thing),
    types: ExerciseTypeRegistry = fakeTypes,
    files: LessonFilesState = LessonFilesState(),
    audio: QuestionAudio = ReadyAudio,
    windowInsets: WindowInsets = WindowInsets(top = 24.dp, bottom = 24.dp),
) {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = darkTheme) {
            QuestionFrame(
                stage = stage,
                progress = LessonProgress(current = 6, total = 14),
                words = words.associateBy { it.id },
                types = types,
                onAction = {},
                onExit = {},
                pinyinShown = true,
                onPinyinShownChange = {},
                files = files,
                audio = audio,
                windowInsets = windowInsets,
            )
        }
    }
}

/** The live region of the answer. The other ones, under the buttons to listen, scroll with the question. */
internal val panelRegion =
    SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
        !hasAnyAncestor(hasScrollAction())

/** Waits until the main button takes taps again. */
internal fun ComposeTestRule.passTapGuard() = mainClock.advanceTimeBy(600)

/** Texts under this node, in the order a screen reader goes through them. */
internal fun SemanticsNode.texts(): List<AnnotatedString> =
    config.getOrNull(SemanticsProperties.Text).orEmpty() + children.flatMap { it.texts() }

/** Every drawn text has the room it needs, on as many lines as it takes. */
internal fun ComposeTestRule.assertNoTextIsCut() {
    val nodes = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
        .fetchSemanticsNodes()
    assertTrue("there is text", nodes.isNotEmpty())
    nodes.forEach { node ->
        val name = node.texts().joinToString()
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        repeat(layout.lineCount) { assertFalse("$name line $it has an ellipsis", layout.isLineEllipsized(it)) }
        if (layout.lineCount == 1) {
            val needed = layout.multiParagraph.intrinsics.maxIntrinsicWidth
            assertTrue("$name needs $needed px", needed <= node.size.width)
        }
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundFixture.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.AudioHandle
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.audio.FakeAudioPlayer
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Every download waits until the test ends it. */
internal class WaitingAssets : RemoteAssets {
    private val waiting = mutableMapOf<AssetPath, CompletableDeferred<AssetResult>>()

    /** Every call, in order. */
    val asked = mutableListOf<AssetPath>()

    override suspend fun load(path: AssetPath): AssetResult {
        asked += path
        return CompletableDeferred<AssetResult>().also { waiting[path] = it }.await()
    }

    fun arrive(name: String) = end(name, AssetResult.Ready(soundFile(name)))

    fun fail(name: String) = end(name, AssetResult.Unavailable(AssetFailureReason.NOT_FOUND))

    private fun end(name: String, result: AssetResult) {
        checkNotNull(waiting.remove(audioOf(name))) { "$name is not being loaded" }.complete(result)
    }
}

internal fun soundFile(name: String) = File("$name.ogg")

/** [FakeAudioPlayer] with the one rule it leaves out: in background the real player stops and refuses to play. */
internal class ForegroundPlayer(val fake: FakeAudioPlayer = FakeAudioPlayer()) : AudioPlayer by fake {
    var refusals = 0
        private set

    var inForeground = true
        set(value) {
            field = value
            if (!value && state.value is AudioState.Playing) fake.interrupt()
        }

    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        if (inForeground) return fake.play(file, speed)
        refusals++
        return AudioHandle {}
    }
}

/** What the ViewModel of the lesson keeps, with real files, run and sounds around a fake player. */
internal class LessonInViewModel(vararg exercises: Exercise) {
    private val lesson = lessonOf(*exercises)
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val assets = WaitingAssets()
    val player = ForegroundPlayer()
    val files = LessonFiles(lesson, assets, RecordingAppLogger(), scope)
    val run = runOf(lesson)
    val sounds = LessonSounds(player, files, run, scope)

    val plays: List<AudioState.Playing> get() = player.fake.plays
    val playing: AudioState get() = player.state.value

    init {
        scope.launch {
            run.state.map { (it.stage as? LessonStage.Asking)?.exercise }.distinctUntilChanged()
                .collect { if (it != null) files.enter(it) }
        }
    }
}

@Composable
internal fun SoundingFrame(lesson: LessonInViewModel) {
    val files by lesson.files.state.collectAsState()
    RunningFrame(
        run = lesson.run,
        files = files,
        audioOf = { rememberQuestionAudio(lesson.sounds, it, files) },
    )
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundTestBase.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.audio.AudioSpeed
import com.vglstudio.tuthanh.core.audio.AudioState
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Before
import org.junit.Rule

/** A question on screen in an activity of its own, which can turn, leave and come back. */
abstract class SoundTestBase {
    @get:Rule
    val composeRule = createEmptyComposeRule()

    protected lateinit var scenario: ActivityScenario<ComponentActivity>
    internal lateinit var lesson: LessonInViewModel

    @Before
    fun openActivity() {
        scenario = ActivityScenario.launch(ComponentActivity::class.java)
    }

    @After
    fun closeActivity() {
        if (::lesson.isInitialized) lesson.scope.cancel()
        scenario.close()
    }

    internal fun open(vararg exercises: Exercise) {
        lesson = LessonInViewModel(*exercises)
        show()
    }

    protected fun show() {
        scenario.onActivity { activity ->
            activity.setContentView(ComposeView(activity).apply { setContent { SoundingFrame(lesson) } })
        }
        composeRule.waitForIdle()
    }

    protected fun arrive(name: String) {
        lesson.assets.arrive(name)
        composeRule.waitForIdle()
    }

    protected fun fail(name: String) {
        lesson.assets.fail(name)
        composeRule.waitForIdle()
    }

    protected fun tap(button: String) {
        composeRule.onNodeWithContentDescription(button).assertIsEnabled().performClick()
        composeRule.waitForIdle()
    }

    /** Presses a button at the bottom the way a learner who has looked at it does. */
    protected fun press(text: String) {
        composeRule.passTapGuard()
        composeRule.onNodeWithText(text).assertIsEnabled().performClick()
        composeRule.waitForIdle()
    }

    protected fun choose(text: String) {
        composeRule.onNodeWithText(text).performClick()
    }

    /** What a screen reader says after the name of the button. */
    protected fun spokenState(button: String): String? =
        composeRule.onNodeWithContentDescription(button).fetchSemanticsNode().config
            .getOrNull(SemanticsProperties.StateDescription)

    protected fun normal(name: String) = AudioState.Playing(soundFile(name), AudioSpeed.NORMAL)

    protected fun slow(name: String) = AudioState.Playing(soundFile(name), AudioSpeed.SLOW)
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/pinyin/PinyinPreferenceTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.pinyin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PinyinPreferenceTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val logger = RecordingAppLogger()

    private val warnings get() = logger.entries.count { it.level == LogLevel.WARN }

    /** One start of the app, with a store of its own on the same file. */
    private suspend fun <T> start(file: File, use: suspend (PinyinPreference) -> T): T {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        return try {
            use(DataStorePinyinPreference(store, logger))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun choice_isKeptForTheNextStart() = runTest {
        val file = File(folder.root, "test.preferences_pb")
        assertTrue("shown at first", start(file) { it.shown.first() })

        start(file) { it.setShown(false) }
        assertFalse(start(file) { it.shown.first() })

        start(file) { it.setShown(true) }
        assertTrue(start(file) { it.shown.first() })
    }

    @Test
    fun choiceThatCannotBeSaved_stillHoldsAndIsLogged() = runTest {
        val preference = DataStorePinyinPreference(BrokenStore { }, logger)
        val seen = mutableListOf<Boolean>()
        backgroundScope.launch { preference.shown.collect { seen += it } }
        runCurrent()

        preference.setShown(false)
        runCurrent()

        assertEquals(listOf(true, false), seen)
        assertEquals(1, warnings)
    }

    /** The switch must not wait for the disk. */
    @Test
    fun choice_showsBeforeItIsSaved() = runTest {
        val preference = DataStorePinyinPreference(BrokenStore { awaitCancellation() }, logger)
        backgroundScope.launch { preference.setShown(false) }
        runCurrent()

        assertFalse(preference.shown.first())
    }

    @Test
    fun savedChoice_comesOnceItCanBeRead() = runTest {
        val preference = DataStorePinyinPreference(LateStore(failures = 2), logger)

        assertEquals(listOf(true, false), preference.shown.take(2).toList())
        assertEquals("not one line for each try", 1, warnings)
    }
}

/** Reads nothing; a write runs [beforeWrite] and fails. */
private class BrokenStore(private val beforeWrite: suspend () -> Unit) : DataStore<Preferences> {
    override val data: Flow<Preferences> = flow {
        emit(preferencesOf())
        awaitCancellation()
    }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        beforeWrite()
        throw IOException("disk write failed")
    }
}

/** Holds the choice "hidden", but the first [failures] reads fail. */
private class LateStore(private var failures: Int) : DataStore<Preferences> {
    private val stored = preferencesOf(booleanPreferencesKey("exercise_pinyin_shown") to false)

    override val data: Flow<Preferences> = flow {
        if (failures-- > 0) throw IOException("disk read failed")
        emit(stored)
    }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = transform(stored)
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/FeedbackPanelTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Everything the panel says, in order, in each state. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class FeedbackPanelTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun panelTexts() = composeRule.onNode(panelRegion, useUnmergedTree = true).fetchSemanticsNode().texts()

    private fun assertPanelSays(vararg texts: String) = assertEquals(texts.toList(), panelTexts().map { it.text })

    private fun panelHeight() = composeRule.onNode(panelRegion).getUnclippedBoundsInRoot().height.value

    @Test
    fun correct_explains() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT)) }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wrongFirst_saysWhyButNotTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)) }

        assertPanelSays("Chưa đúng, thử lại nhé", WHY_WRONG, "Làm lại")
        assertEquals(184f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun wrongFirst_withoutAReason_leavesNoGap() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = OTHER)) }

        assertPanelSays("Chưa đúng, thử lại nhé", "Làm lại")
        assertEquals(128f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun wrongFinal_tellsTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wrongFinal_withoutAnExplanation_saysWhyTheChoiceIsWrong() {
        val exercise = meaningOfThing(explanation = null)
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = exercise), words = emptyList())
        }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", WHY_WRONG, "Tiếp tục")
    }

    @Test
    fun wrongFinal_withABlankExplanation_saysWhyTheChoiceIsWrong() {
        val exercise = meaningOfThing(explanation = "")
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG, exercise = exercise), words = emptyList())
        }

        assertPanelSays("Chưa đúng. Đáp án: đồ vật", WHY_WRONG, "Tiếp tục")
    }

    @Test
    fun sameMeaning_onlyShowsTheReading() {
        val teacher = thing.withReading(SinoVietnamese("lão sư", note = "老师 là thầy cô giáo.", sameMeaning = true))
        composeRule.setContent {
            StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT), words = listOf(teacher))
        }

        assertPanelSays("Đúng", "Hán Việt", "lão sư", "老师 là thầy cô giáo.", EXPLANATION, "Tiếp tục")
        assertEquals(listOf("老师"), chineseIn("老师 là thầy cô giáo."))
    }

    @Test
    fun twoWordsWithAReading_eachSaysWhoseItIs() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher),
            )
        }

        val ofThing = "Hán Việt lệch nghĩa: 东西"
        val ofTeacher = "Hán Việt: 老师"
        assertPanelSays("Đúng", ofThing, MISMATCH, ofTeacher, "lão sư", EXPLANATION, "Tiếp tục")
        assertEquals(listOf("东西"), chineseIn(ofThing))
        assertEquals(listOf("老师"), chineseIn(ofTeacher))
    }

    @Test
    fun twoWordsOneReading_namesNoWord() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, teacher.id))
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing, teacher.withReading(null)),
            )
        }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun wordListedTwice_isExplainedOnce() {
        val exercise = meaningOfThing().copy(wordIds = listOf(thing.id, thing.id))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise)) }

        assertPanelSays("Đúng", "Hán Việt lệch nghĩa", MISMATCH, EXPLANATION, "Tiếp tục")
    }

    @Test
    fun withoutReadingAndExplanation_onlySaysRight() {
        val exercise = meaningOfThing(explanation = null)
        composeRule.setContent {
            StillFrame(
                stage = asking(AnswerFeedback.CORRECT, answer = RIGHT, exercise = exercise),
                words = listOf(thing.withReading(null)),
            )
        }

        assertPanelSays("Đúng", "Tiếp tục")
        assertEquals(128f + NAVIGATION_BAR, panelHeight(), 0.5f)
    }

    @Test
    fun chineseInTheTitleAndTheExplanation_isReadAsChinese() {
        val types = ExerciseTypeRegistry(setOf(ChineseAnswer()))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG), types = types) }

        assertEquals(listOf("老师"), chineseIn("Chưa đúng. Đáp án: 老师"))
        assertEquals(listOf("西"), chineseIn(EXPLANATION))
    }

    @Test
    fun typeWithoutOneAnswer_onlySaysWrong() {
        val types = ExerciseTypeRegistry(setOf(NoSingleAnswer()))
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG), types = types) }

        assertEquals("Chưa đúng", panelTexts().first().text)
    }

    private fun chineseIn(text: String): List<String> {
        val shown = panelTexts().single { it.text == text }
        return shown.spanStyles
            .filter { it.item.localeList == LocaleList("zh-Hans") }
            .map { shown.text.substring(it.start, it.end) }
    }

    private class ChineseAnswer : FakeChoice() {
        @Composable
        override fun rightAnswer(exercise: ChooseMeaningExercise) = "老师"
    }

    private class NoSingleAnswer : FakeChoice() {
        @Composable
        override fun rightAnswer(exercise: ChooseMeaningExercise): String? = null
    }

    private companion object {
        const val MISMATCH = "Hán Việt là “đông tây”, nhưng nghĩa là “đồ vật”."
        const val NAVIGATION_BAR = 24f

        fun Word.withReading(reading: SinoVietnamese?) = copy(sinoVietnamese = reading)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/MissingFileScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private val question = meaningOfThing().copy(prompt = MeaningPrompt.Listen(audioOf("dongxi"), thing.hanzi))
private val missing = FileState.Missing(AssetFailureReason.NOT_FOUND)

private class StillAudio(private val state: AudioButtonState) : QuestionAudio {
    override fun stateOf(sound: Sound) = state

    override fun onTap(sound: Sound) = Unit
}

@Composable
private fun ListenFrame(
    state: AudioButtonState,
    file: FileState = missing,
    retried: Boolean = false,
    fontScale: Float = 1f,
    darkTheme: Boolean = false,
) = StillFrame(
    stage = asking(exercise = question),
    files = LessonFilesState(mapOf(audioOf("dongxi") to file), if (retried) setOf(question.id) else emptySet()),
    audio = StillAudio(state),
    fontScale = fontScale,
    darkTheme = darkTheme,
)

/** The design has no image of these. The spinner never rests, so the clock stands still at a fixed moment. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class MissingFileScreenshotTest {
    private fun ComposeUiTest.draw(content: @Composable () -> Unit) {
        mainClock.autoAdvance = false
        setContent(content)
        mainClock.advanceTimeBy(600)
    }

    @Test
    fun loading_light() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Loading, FileState.Loading) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-loading_light.png")
    }

    @Test
    fun missing_light() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-missing_light.png")
    }

    @Test
    fun skip_light() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed, retried = true) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-skip_light.png")
    }

    @Test
    fun skip_dark() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed, retried = true, darkTheme = true) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-skip_dark.png")
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun skip_smallWithLargeText() = runComposeUiTest {
        draw { ListenFrame(AudioButtonState.Failed, retried = true, fontScale = 2f) }
        onRoot().captureRoboImage("src/test/screenshots/LessonScreen_sound-skip_small.png")
    }
}

/** The smallest screen with the largest text of Android (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class MissingFileSmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun assertEverythingCanBeReached() {
        composeRule.setContent { ListenFrame(AudioButtonState.Failed, retried = true, fontScale = 2f) }

        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        val buttons = listOf("Bỏ qua câu này", "Kiểm tra").map { text ->
            val button = composeRule.onNodeWithText(text).assertIsDisplayed().assertHasClickAction()
            val whole = button.getUnclippedBoundsInRoot()
            assertEquals("$text is seen whole", whole, button.getBoundsInRoot())
            assertTrue("$text is ${whole.height} high", whole.height.value >= 52f)
            whole
        }
        assertTrue("one under the other", buttons[0].bottom <= buttons[1].top)
        assertTrue("above the navigation bar", buttons[1].bottom.value <= screen.bottom.value - 24f)
        composeRule.assertNoTextIsCut()
        listOf("Thử lại, Nghe", "Thử lại, Nghe chậm").forEach { name ->
            val button = composeRule.onNodeWithContentDescription(name).performScrollTo().assertIsDisplayed()
            val seen = button.getBoundsInRoot()
            assertEquals("$name is seen whole", button.getUnclippedBoundsInRoot().height.value, seen.height.value, 0.5f)
            assertTrue("$name is ${seen.height} high", seen.height.value >= 52f)
        }
        val notice = composeRule.onNodeWithText("Chưa tải được tiếng").performScrollTo().assertIsDisplayed()
        val words = notice.getUnclippedBoundsInRoot().height.value
        assertEquals("the words are seen whole", words, notice.getBoundsInRoot().height.value, 0.5f)
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun upright_everythingCanBeReached() = assertEverythingCanBeReached()

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun turned_everythingCanBeReached() = assertEverythingCanBeReached()
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/MissingFileTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.audio.AudioFailure
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.listen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A question whose sound is late or does not come, or cannot be played (spec lesson, KB-1). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class MissingFileTest : SoundTestBase() {
    private fun assertCheckIsLocked() {
        composeRule.onNodeWithText("Kiểm tra").assertIsDisplayed().assertIsNotEnabled()
    }

    private fun assertNoSkip() = composeRule.onNodeWithText("Bỏ qua câu này").assertDoesNotExist()

    /** Words say it once, under all [buttons]. The buttons themselves do not say it again. */
    private fun assertSaysWhy(vararg buttons: String) {
        val words = composeRule.onNodeWithText(FAILED).assertIsDisplayed().getUnclippedBoundsInRoot()
        buttons.forEach {
            val name = "Thử lại, $it"
            assertNull("$name leaves it to the words", spokenState(name))
            val button = composeRule.onNodeWithContentDescription(name).getUnclippedBoundsInRoot()
            assertTrue("the words are under $name", button.bottom <= words.top)
        }
    }

    private fun assertNothingIsWrong() = composeRule.onNodeWithText(FAILED).assertDoesNotExist()

    @Test
    fun loading_isShownAndLocksCheck() {
        open(listen("q1"))
        choose("nghĩa a")

        listOf("Nghe", "Nghe chậm").forEach {
            assertEquals("Đang tải", spokenState(it))
            composeRule.onNodeWithContentDescription(it).assertIsNotEnabled()
        }
        assertCheckIsLocked()
        assertNoSkip()
        assertNothingIsWrong()

        arrive("q1")
        assertNothingIsWrong()
        composeRule.onNodeWithText("nghĩa a").assertIsSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
    }

    @Test
    fun missing_canBeLoadedAgain() {
        open(listen("q1"))
        choose("nghĩa a")
        fail("q1")

        assertSaysWhy("Nghe", "Nghe chậm")
        assertCheckIsLocked()
        assertNoSkip()

        tap("Thử lại, Nghe")
        assertEquals("Đang tải", spokenState("Nghe"))
        assertNothingIsWrong()
        assertEquals(listOf(audioOf("q1"), audioOf("q1")), lesson.assets.asked.filter { it == audioOf("q1") })

        arrive("q1")
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
        assertNoSkip()
        assertEquals("plays by itself, late", listOf(normal("q1")), lesson.plays)
    }

    /** The region has to be there before its words: a screen reader says nothing about one that is new itself. */
    @Test
    fun words_areReadOutWhenTheyAppear() {
        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        open(listen("q1"))
        composeRule.onAllNodes(polite).assertCountEquals(2)

        fail("q1")
        composeRule.onAllNodes(polite).assertCountEquals(2)
        composeRule.onNode(hasText(FAILED) and hasAnyAncestor(polite)).assertIsDisplayed()
    }

    @Test
    fun missingAgain_canBeSkipped() {
        open(listen("q1"), card("c2"))
        choose("nghĩa a")
        fail("q1")
        tap("Thử lại, Nghe")
        fail("q1")

        assertCheckIsLocked()
        press("Bỏ qua câu này")

        assertEquals("c2", lesson.run.askedId)
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertNoSkip()
    }

    /** It moves the buttons, so a tap meant for what was there before must not skip the question. */
    @Test
    fun skip_ignoresATapTheMomentItAppears() {
        open(listen("q1"), card("c2"))
        fail("q1")
        tap("Thử lại, Nghe")
        composeRule.mainClock.autoAdvance = false
        lesson.assets.fail("q1")
        composeRule.mainClock.advanceTimeBy(50)

        composeRule.onNodeWithText("Bỏ qua câu này").performClick()
        composeRule.mainClock.advanceTimeBy(50)

        assertEquals("q1", lesson.run.askedId)
    }

    @Test
    fun questionThatCanDoWithoutItsSound_isNotHeldUp() {
        open(meaningOfThing("q1"))
        choose("đồ vật")
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()

        fail("dongxi")
        tap("Thử lại, Nghe")
        fail("dongxi")

        assertSaysWhy("Nghe")
        assertNoSkip()
        press("Kiểm tra")
        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed()
    }

    /** The file is here but damaged, or in a format the device cannot play. */
    @Test
    fun brokenFile_isLikeAMissingOne() {
        open(listen("q1"))
        choose("nghĩa a")
        lesson.player.fake.failure = AudioFailure.UNPLAYABLE_FILE
        arrive("q1")

        assertSaysWhy("Nghe", "Nghe chậm")
        assertCheckIsLocked()
        assertNoSkip()

        lesson.player.fake.failure = null
        tap("Thử lại, Nghe")
        arrive("q1")
        assertEquals("plays by itself, as it was not heard yet", normal("q1"), lesson.playing)
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
        assertNoSkip()
    }

    @Test
    fun brokenAgain_canBeSkipped() {
        open(listen("q1"), card("c2"))
        choose("nghĩa a")
        lesson.player.fake.failure = AudioFailure.UNPLAYABLE_FILE
        arrive("q1")
        tap("Thử lại, Nghe")
        arrive("q1")

        assertSaysWhy("Nghe")
        assertCheckIsLocked()
        press("Bỏ qua câu này")

        assertEquals("c2", lesson.run.askedId)
    }

    /** The real player mostly finds out only after it has started. */
    @Test
    fun fileThatBreaksWhilePlaying_isLikeAMissingOne() {
        open(listen("q1"))
        choose("nghĩa a")
        arrive("q1")
        assertEquals(normal("q1"), lesson.playing)

        lesson.player.fake.fail(AudioFailure.UNPLAYABLE_FILE)
        composeRule.waitForIdle()

        assertSaysWhy("Nghe")
        assertCheckIsLocked()
    }

    @Test
    fun fileThatBreaksAfterTheAnswer_doesNotHoldUpTheLesson() {
        open(listen("q1"), card("c2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        lesson.player.fake.fail(AudioFailure.UNPLAYABLE_FILE)
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Tiếp tục").assertIsEnabled()
        assertNoSkip()
        tap("Thử lại, Nghe")
        arrive("q1")
        assertEquals(normal("q1"), lesson.playing)

        press("Tiếp tục")
        assertEquals("c2", lesson.run.askedId)
    }

    @Test
    fun questionThatCanDoWithoutItsSound_isNotHeldUpByABrokenFile() {
        open(meaningOfThing("q1"))
        choose("đồ vật")
        lesson.player.fake.failure = AudioFailure.UNPLAYABLE_FILE
        arrive("dongxi")
        repeat(2) {
            tap("Nghe")
            assertSaysWhy("Nghe")
            composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()
            assertNoSkip()
            tap("Thử lại, Nghe")
            arrive("dongxi")
            assertNull("ready for another tap", spokenState("Nghe"))
        }

        press("Kiểm tra")
        composeRule.onNodeWithText("Tiếp tục").assertIsDisplayed()
    }

    private companion object {
        const val FAILED = "Chưa tải được tiếng"
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/PanelSpeechTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.text.Spanned
import android.text.style.LocaleSpan
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** What Android tells a screen reader when an answer is checked (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class PanelSpeechTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val changedNodes = mutableListOf<Int>()

    @Before
    fun turnOnAScreenReader() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        shadowOf(context.getSystemService(AccessibilityManager::class.java)).apply {
            setEnabled(true)
            setTouchExplorationEnabled(true)
            setEnabledAccessibilityServiceList(listOf(AccessibilityServiceInfo()))
        }
    }

    private fun composeView() = (composeRule.onRoot().fetchSemanticsNode().root as ViewRootForTest).view

    private fun listen() {
        (composeView().parent as ViewGroup).accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onRequestSendAccessibilityEvent(
                host: ViewGroup,
                child: View,
                event: AccessibilityEvent,
            ): Boolean {
                if (event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
                    changedNodes += shadowOf(event).virtualDescendantId
                }
                return true
            }
        }
    }

    private fun settle() {
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()
    }

    /** A screen reader reads a live region when Android reports a change in a node it already knew as one. */
    @Test
    fun panel_isReadByItself() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }
        listen()
        // What the screen itself sends when it opens.
        settle()
        changedNodes.clear()
        composeRule.onNodeWithText("đông và tây").performClick()
        settle()
        val before = composeRule.onNode(panelRegion).fetchSemanticsNode().id
        val info = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(before)
        assertEquals(View.ACCESSIBILITY_LIVE_REGION_POLITE, info!!.liveRegion)
        assertTrue("choosing says nothing: $changedNodes", before !in changedNodes)
        changedNodes.clear()

        composeRule.onNodeWithText("Kiểm tra").performClick()
        settle()

        val panel = composeRule.onNode(panelRegion).fetchSemanticsNode()
        assertEquals("the same node", before, panel.id)
        assertEquals("changes of the panel in $changedNodes", 1, changedNodes.count { it == panel.id })
        assertEquals(listOf("Chưa đúng, thử lại nhé", WHY_WRONG, "Làm lại"), panel.texts().map { it.text })

        changedNodes.clear()
        composeRule.onNodeWithText("Pinyin").performClick()
        settle()
        assertTrue("the switch does not read the panel again", panel.id !in changedNodes)
    }

    @Test
    fun chineseInTheExplanation_hasItsLanguage() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }
        composeRule.onNodeWithText("đồ vật").performClick()
        settle()
        composeRule.onNodeWithText("Kiểm tra").performClick()
        settle()

        val id = composeRule.onNodeWithText(EXPLANATION).fetchSemanticsNode().id
        val spoken = composeView().accessibilityNodeProvider.createAccessibilityNodeInfo(id)!!.text as Spanned
        val span = spoken.getSpans(0, spoken.length, LocaleSpan::class.java).single()
        assertEquals("zh-Hans", span.locale!!.toLanguageTag())
        assertEquals("西", spoken.substring(spoken.getSpanStart(span), spoken.getSpanEnd(span)))
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrameTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionFrameTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val actions = mutableListOf<QuestionAction>()

    /** Presses the main button the way a learner who has looked at it does. */
    private fun press(text: String) {
        composeRule.passTapGuard()
        composeRule.onNodeWithText(text).assertIsEnabled().performClick()
    }

    private fun choose(text: String) = composeRule.onNodeWithText(text).performClick()

    @Test
    fun question_goesFromChoosingToTheNextOne() {
        val run = runOf(lessonOf(meaningOfThing("q1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        composeRule.onNodeWithContentDescription("Câu 1 trên 2").assertIsDisplayed()
        choose("đông và tây")
        press("Kiểm tra")
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertIsDisplayed()
        press("Làm lại")
        choose("đồ vật")
        press("Kiểm tra")
        composeRule.onNode(hasText("đồ vật") and hasText("Đúng")).assertIsSelected()
        press("Tiếp tục")
        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Câu 2 trên 2").assertIsDisplayed()

        val expected = listOf(
            QuestionAction.Check("q1", listOf(WRONG)),
            QuestionAction.Retry("q1"),
            QuestionAction.Check("q1", listOf(RIGHT)),
            QuestionAction.Next("q1"),
        )
        assertEquals(expected, actions)
    }

    @Test
    fun check_waitsForAChoiceThatCanStillChange() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        composeRule.onNodeWithText("Kiểm tra").assertIsDisplayed().assertIsNotEnabled()
        listOf("đông và tây", "phía đông", "đồ vật").forEach { choose(it) }
        composeRule.onNodeWithText("đồ vật").assertIsSelected()
        composeRule.onNodeWithText("phía đông").assertIsNotSelected()
        assertTrue("choosing is not answering: $actions", actions.isEmpty())
        press("Kiểm tra")
        assertEquals(listOf(QuestionAction.Check("q1", listOf(RIGHT))), actions)
    }

    @Test
    fun retry_startsWithNothingChosen() {
        val run = runOf(lessonOf(meaningOfThing("q1")))
        composeRule.setContent { RunningFrame(run) }

        choose("phía đông")
        press("Kiểm tra")
        press("Làm lại")

        composeRule.onNodeWithText("phía đông").assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
        composeRule.onNodeWithText("Chưa đúng, thử lại nhé").assertDoesNotExist()
    }

    @Test
    fun nextQuestion_startsWithNothingChosen() {
        val run = runOf(lessonOf(meaningOfThing("q1"), meaningOfThing("q2")))
        composeRule.setContent { RunningFrame(run) }

        choose("đồ vật")
        press("Kiểm tra")
        press("Tiếp tục")

        composeRule.onNodeWithText("đồ vật").assertIsNotSelected()
        composeRule.onNodeWithText("Kiểm tra").assertIsNotEnabled()
    }

    @Test
    fun card_goesOnWithoutAnAnswer() {
        val run = runOf(lessonOf(card("c1"), card("c2")))
        composeRule.setContent { RunningFrame(run, actions = actions) }

        press("Tiếp tục")

        composeRule.onNodeWithText("Thẻ c2").assertIsDisplayed()
        assertEquals(listOf(QuestionAction.Next("c1")), actions)
    }

    /** The file of a card can come while the card is on screen. */
    @Test
    fun picture_showsOnceItsFileIsHere() {
        val path = AssetPath("images/v1/c1.webp")
        val files = mutableStateOf(LessonFilesState())
        val stage = asking(exercise = card("c1"), optionIds = emptyList())
        composeRule.setContent { StillFrame(stage, files = files.value) }

        listOf(null, FileState.Loading, FileState.Missing(AssetFailureReason.NETWORK)).forEach { state ->
            files.value = LessonFilesState(listOfNotNull(state).associateBy { path })
            composeRule.onNodeWithText("Thẻ c1").assertIsDisplayed()
            composeRule.onNodeWithText("Hình c1.webp").assertDoesNotExist()
        }
        files.value = LessonFilesState(mapOf(path to FileState.Ready(File("c1.webp"))))
        composeRule.onNodeWithText("Hình c1.webp").assertIsDisplayed()
    }

    @Test
    fun firstWrongTry_marksOnlyTheChoice() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)) }

        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNodeWithText("đồ vật").assertIsNotEnabled()
        composeRule.onAllNodesWithText("Đáp án", substring = true).fetchSemanticsNodes().let {
            assertTrue("the answer is not told", it.isEmpty())
        }
    }

    @Test
    fun lastWrongTry_marksTheChoiceAndTheAnswer() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        composeRule.onNode(hasText("đông và tây") and hasText("Bạn chọn")).assertIsNotEnabled()
        composeRule.onNode(hasText("đồ vật") and hasText("Đáp án")).assertIsNotEnabled()
        composeRule.onNodeWithText("phía đông").assertIsNotEnabled()
    }

    @Test
    fun bar_leavesAndSwitchesPinyin() {
        var exits = 0
        val switched = mutableListOf<Boolean>()
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                QuestionFrame(
                    stage = asking(),
                    progress = LessonProgress(6, 14),
                    words = mapOf(thing.id to thing),
                    types = fakeTypes,
                    onAction = {},
                    onExit = { exits++ },
                    pinyinShown = false,
                    onPinyinShownChange = { switched += it },
                    files = LessonFilesState(),
                    audio = QuestionAudio.None,
                )
            }
        }

        composeRule.onNodeWithContentDescription("Thoát bài").performClick()
        composeRule.onNodeWithText("Pinyin").performClick()

        assertEquals(1, exits)
        assertEquals(listOf(true), switched)
        composeRule.onNodeWithText("dōng", useUnmergedTree = true).assertDoesNotExist()
    }

    /** Numbers of the design: the button has the same place in every state, and the panel is 280 high. */
    @Test
    fun parts_areWhereTheDesignHasThem() {
        composeRule.setContent { StillFrame(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG)) }

        assertBounds("Tiếp tục", left = 16f, top = 807f, right = 395f, bottom = 859f)
        assertEquals(84f, composeRule.onNodeWithText("Từ này nghĩa là gì?").getUnclippedBoundsInRoot().top.value, 0.5f)
        val title = composeRule.onNodeWithText("Chưa đúng. Đáp án: đồ vật").getUnclippedBoundsInRoot()
        assertEquals("panel title", 609f, title.top.value, 2f)
    }

    @Test
    fun checkButton_isWhereTheDesignHasIt() {
        composeRule.setContent { StillFrame(asking()) }

        assertBounds("Kiểm tra", left = 16f, top = 807f, right = 395f, bottom = 859f)
    }

    /** A phone turned on its side with the camera at the left. */
    @Test
    fun everyPart_staysOutOfTheSideInset() {
        val stage = mutableStateOf(asking())
        composeRule.setContent { StillFrame(stage.value, windowInsets = WindowInsets(left = 48.dp)) }
        fun leftOf(text: String) = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot().left.value

        val exit = composeRule.onNodeWithContentDescription("Thoát bài").getUnclippedBoundsInRoot().left.value
        assertTrue("exit at $exit", exit >= 48f)
        assertEquals(64f, leftOf("Từ này nghĩa là gì?"), 0.5f)
        assertEquals(64f, leftOf("Kiểm tra"), 0.5f)

        stage.value = asking(AnswerFeedback.WRONG_FIRST, answer = WRONG)
        assertEquals(64f, leftOf(WHY_WRONG), 0.5f)
        assertEquals(64f, leftOf("Làm lại"), 0.5f)
    }

    private fun assertBounds(text: String, left: Float, top: Float, right: Float, bottom: Float) {
        val bounds = composeRule.onNodeWithText(text).getUnclippedBoundsInRoot()
        assertEquals("left", left, bounds.left.value, 0.5f)
        assertEquals("top", top, bounds.top.value, 0.5f)
        assertEquals("right", right, bounds.right.value, 0.5f)
        assertEquals("bottom", bottom, bounds.bottom.value, 0.5f)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionSoundTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.audio.AudioFailure
import com.vglstudio.tuthanh.core.audio.AudioState
import com.vglstudio.tuthanh.core.exercise.run.askedId
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import com.vglstudio.tuthanh.core.exercise.run.card
import com.vglstudio.tuthanh.core.exercise.run.listen
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** When a question makes a sound, and when it must not (spec lesson, KB-2). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class QuestionSoundTest : SoundTestBase() {
    private fun turn() {
        RuntimeEnvironment.setQualifiers("+w891dp-h411dp-land")
        scenario.recreate()
        show()
    }

    /** In the order of the real player: it knows first that the app is visible again. */
    private fun leave() {
        scenario.moveToState(Lifecycle.State.CREATED)
        lesson.player.inForeground = false
    }

    private fun comeBack() {
        lesson.player.inForeground = true
        scenario.moveToState(Lifecycle.State.RESUMED)
        composeRule.waitForIdle()
    }

    @Test
    fun listeningQuestion_playsOnceByItself() {
        open(listen("q1"))
        assertEquals(emptyList<AudioState>(), lesson.plays)

        arrive("q1")
        assertEquals(listOf(normal("q1")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe"))
        assertNull("the slow button is another sound", spokenState("Nghe chậm"))

        lesson.player.fake.complete()
        composeRule.waitForIdle()
        assertNull(spokenState("Nghe"))
        assertEquals(listOf(normal("q1")), lesson.plays)
    }

    @Test
    fun questionWithItsTextInView_onlyPlaysOnATap() {
        open(meaningOfThing("q1"))
        arrive("dongxi")
        assertEquals(emptyList<AudioState>(), lesson.plays)

        tap("Nghe")
        assertEquals(listOf(normal("dongxi")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe"))

        tap("Nghe")
        assertEquals("a second tap stops it", AudioState.Idle, lesson.playing)
        assertEquals(1, lesson.plays.size)
    }

    @Test
    fun slowButton_playsTheSameFileSlowly() {
        open(listen("q1"))
        arrive("q1")

        tap("Nghe chậm")

        assertEquals(listOf(normal("q1"), slow("q1")), lesson.plays)
        assertEquals("Đang phát", spokenState("Nghe chậm"))
        assertNull(spokenState("Nghe"))
    }

    @Test
    fun turning_neitherCutsNorRepeatsTheSound() {
        open(listen("q1"))
        arrive("q1")

        turn()
        assertEquals("still playing", normal("q1"), lesson.playing)
        assertEquals("Đang phát", spokenState("Nghe"))

        lesson.player.fake.complete()
        turn()
        assertEquals(listOf(normal("q1")), lesson.plays)
    }

    @Test
    fun comingBack_doesNotRepeatTheSound() {
        open(listen("q1"))
        arrive("q1")

        leave()
        comeBack()

        assertEquals(AudioState.Idle, lesson.playing)
        assertEquals(listOf(normal("q1")), lesson.plays)
        tap("Nghe")
        assertEquals("from the beginning", listOf(normal("q1"), normal("q1")), lesson.plays)
    }

    /** The player would refuse, and the one time the sound plays by itself would be lost. */
    @Test
    fun fileThatComesInBackground_playsOnReturn() {
        open(listen("q1"))
        leave()
        arrive("q1")
        assertEquals(0, lesson.plays.size + lesson.player.refusals)

        comeBack()

        assertEquals(listOf(normal("q1")), lesson.plays)
        assertEquals(0, lesson.player.refusals)
    }

    @Test
    fun nextQuestion_stopsTheSoundBefore() {
        open(listen("q1"), card("c2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        assertEquals("checking does not stop it", normal("q1"), lesson.playing)

        press("Tiếp tục")

        assertEquals(AudioState.Idle, lesson.playing)
        assertEquals(1, lesson.plays.size)
    }

    @Test
    fun nextListeningQuestion_playsItsOwnSound() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        press("Tiếp tục")

        arrive("q2")

        assertEquals(listOf(normal("q1"), normal("q2")), lesson.plays)
        assertEquals(normal("q2"), lesson.playing)
    }

    /** The run is already at the next question, but the screen still shows the button of the one before. */
    @Test
    fun tapThatStopsTheQuestionBefore_leavesTheNextOneItsTurn() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        composeRule.passTapGuard()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Tiếp tục").performSemanticsAction(SemanticsActions.OnClick)
        assertEquals("q2", lesson.run.askedId)
        assertEquals("the old button is still there", "Đang phát", spokenState("Nghe"))
        composeRule.onNodeWithContentDescription("Nghe").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.autoAdvance = true
        arrive("q2")

        assertEquals(listOf(normal("q1"), normal("q2")), lesson.plays)
    }

    /** A question can stay in view for a moment after the next one has come. */
    @Test
    fun questionThatIsGone_staysSilent() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        press("Tiếp tục")

        lesson.sounds.play(listen("q1"), Sound(audioOf("q1")))

        assertEquals(AudioState.Idle, lesson.playing)
        assertEquals(1, lesson.plays.size)
    }

    /** The lesson ends, and no question comes to replace the sound. */
    @Test
    fun endOfTheLesson_stopsTheSound() {
        open(listen("q1"))
        arrive("q1")
        choose("nghĩa a")
        press("Kiểm tra")
        assertEquals(normal("q1"), lesson.playing)

        press("Tiếp tục")

        assertEquals(AudioState.Idle, lesson.playing)
    }

    @Test
    fun secondTry_staysSilent() {
        open(listen("q1"))
        arrive("q1")
        lesson.player.fake.complete()
        choose("nghĩa b")
        press("Kiểm tra")

        press("Làm lại")

        assertEquals(listOf(normal("q1")), lesson.plays)
    }

    /** The screen can stay in view for a moment after its ViewModel is gone. */
    @Test
    fun leavingTheLesson_stopsTheSoundForGood() {
        open(listen("q1"))
        arrive("q1")

        lesson.scope.cancel()
        composeRule.waitForIdle()
        assertEquals(AudioState.Idle, lesson.playing)

        tap("Nghe")
        assertEquals(1, lesson.plays.size)
    }

    /** The ViewModel lives on until the screen has slid away, so the sound cannot wait for its end. */
    @Test
    fun exitConfirmed_stopsTheSoundAtOnce() {
        open(listen("q1"))
        arrive("q1")
        assertEquals(normal("q1"), lesson.playing)

        lesson.sounds.stop()

        assertEquals(AudioState.Idle, lesson.playing)
        turn()
        assertEquals("nor does it start again", listOf(normal("q1")), lesson.plays)
    }

    @Test
    fun exitConfirmed_beforeTheFileIsHere_staysSilent() {
        open(listen("q1"))

        lesson.sounds.stop()
        arrive("q1")

        assertEquals(emptyList<AudioState>(), lesson.plays)
        assertNull("ready for a tap", spokenState("Nghe"))
    }

    /** The app goes to background while the next screen comes in, and the lesson is still there on return. */
    @Test
    fun exitConfirmed_thenFileComesInBackground_staysSilentOnReturn() {
        open(listen("q1"))
        lesson.sounds.stop()
        leave()
        arrive("q1")

        comeBack()

        assertEquals(emptyList<AudioState>(), lesson.plays)
        assertEquals(0, lesson.player.refusals)
        assertNull("ready for a tap", spokenState("Nghe"))
    }

    /** The learner may stay after all: only the question on screen has lost its turn to play by itself. */
    @Test
    fun stayingAfterAll_canStillBeHeard() {
        open(listen("q1"), listen("q2"))
        arrive("q1")
        lesson.sounds.stop()

        tap("Nghe")
        assertEquals(listOf(normal("q1"), normal("q1")), lesson.plays)
        assertEquals(normal("q1"), lesson.playing)

        choose("nghĩa a")
        press("Kiểm tra")
        press("Tiếp tục")
        arrive("q2")
        assertEquals(normal("q2"), lesson.playing)
    }

    @Test
    fun soundThatIsRefused_isNotAMissingFile() {
        open(listen("q1"))
        lesson.player.fake.failure = AudioFailure.AUDIO_BUSY
        arrive("q1")
        assertNull("a call is on: the learner taps later", spokenState("Nghe"))
        choose("nghĩa a")
        composeRule.onNodeWithText("Kiểm tra").assertIsEnabled()

        lesson.player.fake.failure = null
        tap("Nghe")
        assertEquals(normal("q1"), lesson.playing)
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SmallScreenTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.height
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonStage
import com.vglstudio.tuthanh.core.exercise.run.lessonOf
import com.vglstudio.tuthanh.core.exercise.run.runOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The smallest screen with the largest text of Android (spec lesson, KB-43). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
class SmallScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun show(stage: LessonStage.Asking) = composeRule.setContent { StillFrame(stage, fontScale = 2f) }

    /** All of the button is on screen, above the navigation bar, and not pressed flat. */
    private fun assertButtonIsInSight(text: String) {
        val button = composeRule.onNodeWithText(text).assertIsDisplayed().assertHasClickAction()
        val whole = button.getUnclippedBoundsInRoot()
        assertEquals("seen", whole, button.getBoundsInRoot())
        assertTrue("height ${whole.height}", whole.height.value >= 52f)
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        assertTrue("ends at ${whole.bottom}", whole.bottom.value <= screen.bottom.value - NAVIGATION_BAR)
    }

    /** At least a third of the room between the bar and the bottom is left to scroll the question in. */
    private fun assertQuestionHasRoom() {
        val screen = composeRule.onRoot().getUnclippedBoundsInRoot()
        val panelTop = composeRule.onNode(panelRegion).getUnclippedBoundsInRoot().top.value
        val room = panelTop - BARS_ON_TOP
        assertTrue("room is $room", room >= (screen.bottom.value - BARS_ON_TOP) / 3 - 1)
    }

    @Test
    fun choosing_everythingCanBeReached() {
        show(asking())

        assertButtonIsInSight("Kiểm tra")
        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed().performClick().assertIsSelected()
        assertButtonIsInSight("Kiểm tra")
    }

    @Test
    fun wrongFirst_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FIRST, answer = WRONG))

        assertPanelCanBeRead("Làm lại", last = WHY_WRONG)
    }

    @Test
    fun wrongFinal_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    @Test
    fun correct_everythingCanBeReached() {
        show(asking(AnswerFeedback.CORRECT, answer = RIGHT))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun turned_everythingCanBeReached() {
        show(asking(AnswerFeedback.WRONG_FINAL, answer = WRONG))

        assertPanelCanBeRead("Tiếp tục", last = EXPLANATION)
    }

    /** The question before was scrolled to its end. */
    @Test
    @Config(qualifiers = "vi-w640dp-h360dp-land-xxhdpi")
    fun nextQuestion_startsAtItsTop() {
        val run = runOf(lessonOf(meaningOfThing("q1"), meaningOfThing("q2")))
        composeRule.setContent { RunningFrame(run, fontScale = 2f) }
        val title = composeRule.onNodeWithText("Từ này nghĩa là gì?")
        val top = title.getUnclippedBoundsInRoot().top.value

        composeRule.onNodeWithText("đồ vật").performScrollTo().performClick()
        composeRule.passTapGuard()
        composeRule.onNodeWithText("Kiểm tra").performClick()
        composeRule.onNodeWithText("phía đông").performScrollTo()
        composeRule.passTapGuard()
        assertTrue("scrolled", title.getUnclippedBoundsInRoot().top.value < top - 50)
        composeRule.onNodeWithText("Tiếp tục").performClick()

        composeRule.onNodeWithContentDescription("Câu 2 trên 2").assertExists()
        assertEquals(top, title.getUnclippedBoundsInRoot().top.value, 0.5f)
    }

    private fun assertPanelCanBeRead(button: String, last: String) {
        assertButtonIsInSight(button)
        assertQuestionHasRoom()
        composeRule.assertNoTextIsCut()
        composeRule.onNodeWithText(last).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("phía đông").performScrollTo().assertIsDisplayed()
        assertButtonIsInSight(button)
    }

    private companion object {
        const val NAVIGATION_BAR = 24f

        /** Status bar and `LessonTopBar`. */
        const val BARS_ON_TOP = 80f
    }
}
```

`core/exercise/src/test/kotlin/com/vglstudio/tuthanh/core/exercise/question/SoundsWithNoticeTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.exercise.run.audioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private class OneStateAudio(private val state: AudioButtonState) : QuestionAudio {
    override fun stateOf(sound: Sound) = state

    override fun onTap(sound: Sound) = Unit
}

/** Places a look may put its buttons in that give no width, or no height, for the words. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class SoundsWithNoticeTest {
    @get:Rule
    val composeRule = createComposeRule()

    /** The button keeps its size, and the words have their region, in view or not. */
    private fun assertHolds(state: AudioButtonState, place: @Composable (@Composable () -> Unit) -> Unit) {
        val audio = OneStateAudio(state)
        val sound = Sound(audioOf("q1"))
        composeRule.setContent {
            AppTheme(darkTheme = false) {
                place { SoundsWithNotice(audio, listOf(sound)) { SoundButton(audio, sound) } }
            }
        }

        val failed = state == AudioButtonState.Failed
        val button = composeRule.onNodeWithContentDescription(if (failed) "Thử lại, Nghe" else "Nghe")
            .getUnclippedBoundsInRoot()
        assertEquals("width", Sizes.audio.value, button.width.value, 0.5f)
        assertEquals("height", Sizes.audio.value, button.height.value, 0.5f)
        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        composeRule.onAllNodes(polite).assertCountEquals(1)
        composeRule.onAllNodes(hasText("Chưa tải được tiếng") and hasAnyAncestor(polite))
            .assertCountEquals(if (failed) 1 else 0)
    }

    private fun assertHoldsInScrollingRow(state: AudioButtonState) = assertHolds(state) { buttons ->
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) { buttons() }
    }

    private fun assertHoldsInIntrinsicWidth(state: AudioButtonState) = assertHolds(state) { buttons ->
        Box(modifier = Modifier.width(IntrinsicSize.Max)) { buttons() }
    }

    private fun assertHoldsInHeightOfTheButton(state: AudioButtonState) = assertHolds(state) { buttons ->
        Box(modifier = Modifier.height(Sizes.audio)) { buttons() }
    }

    /** Android does not know a node without a size, and would not read out the words that come into it later. */
    @Test
    fun ordinaryPlace_emptyRegionHasASize() {
        assertHolds(AudioButtonState.Idle) { buttons -> Box { buttons() } }

        val polite = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
        val region = composeRule.onNode(polite).fetchSemanticsNode().size
        assertTrue("region of $region", region.width > 0 && region.height > 0)
    }

    @Test
    fun scrollingRow_idle() = assertHoldsInScrollingRow(AudioButtonState.Idle)

    @Test
    fun scrollingRow_failed() = assertHoldsInScrollingRow(AudioButtonState.Failed)

    @Test
    fun intrinsicWidth_idle() = assertHoldsInIntrinsicWidth(AudioButtonState.Idle)

    @Test
    fun intrinsicWidth_failed() = assertHoldsInIntrinsicWidth(AudioButtonState.Failed)

    @Test
    fun heightOfTheButton_idle() = assertHoldsInHeightOfTheButton(AudioButtonState.Idle)

    @Test
    fun heightOfTheButton_failed() = assertHoldsInHeightOfTheButton(AudioButtonState.Failed)
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/AudioButtonTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Colors are those of the design, `components.md`, section AudioButton; the design does not draw a failed load. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class AudioButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val clicks = mutableListOf<AudioButtonState>()

    @Before
    fun setButtons() = composeRule.setOnGround {
        AudioButtonState.entries.forEach { AudioButton(it, { clicks += it }, Modifier.testTag(it.name)) }
        AudioButton(AudioButtonState.Idle, {}, Modifier.testTag(SAMPLE), contentDescription = "Nghe giọng mẫu")
        AudioButton(AudioButtonState.Failed, {}, Modifier.testTag(SLOW), contentDescription = "Nghe chậm")
        AudioButton(AudioButtonState.Failed, {}, Modifier.testTag(EXPLAINED), failureInView = true)
    }

    @Test
    fun everyState_hasItsSizeColorsAndIcon() {
        val window = composeRule.drawWindow()
        val expected = mapOf(
            AudioButtonState.Loading to "#DFE4FF",
            AudioButtonState.Idle to "#DFE4FF",
            AudioButtonState.Playing to "#2338DB",
            AudioButtonState.Failed to "#FFFFFF",
        )
        val shapes = expected.map { (state, ground) ->
            val button = composeRule.onNodeWithTag(state.name)
            button.assertSize(width = 56f, height = 56f)
            assertEquals("$state ground", ground, hexOf(button.pixelAt(window, 8.dp, 28.dp)))
            // Where the icon, 24 dp in the middle, differs from the ground.
            (16..39).flatMap { y -> (16..39).map { x -> hexOf(button.pixelAt(window, x.dp, y.dp)) != ground } }
        }
        assertEquals("four different icons", 4, shapes.toSet().size)
        // The stop icon is a filled square.
        assertEquals("#FFFFFF", hexOf(composeRule.onNodeWithTag("Playing").pixelAt(window, 28.dp, 28.dp)))
    }

    @Test
    fun everyState_isAButtonWithANameAndAState() {
        fun check(tag: String, name: String, state: String?) {
            val button = composeRule.onNodeWithTag(tag)
            button.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            button.assertContentDescriptionEquals(name)
            assertEquals("$tag state", state, button.spokenState())
        }
        check("Loading", "Nghe", "Đang tải")
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
            .assertDoesNotExist()
        check("Idle", "Nghe", null)
        check("Playing", "Nghe", "Đang phát")
        check("Failed", "Thử lại, Nghe", "Chưa tải được tiếng")
        check(SLOW, "Thử lại, Nghe chậm", "Chưa tải được tiếng")
        check(EXPLAINED, "Thử lại, Nghe", null)
        check(SAMPLE, "Nghe giọng mẫu", null)
    }

    @Test
    fun everyState_takesTaps_exceptLoading() {
        AudioButtonState.entries.forEach { composeRule.onNodeWithTag(it.name).performClick() }
        assertEquals(listOf(AudioButtonState.Idle, AudioButtonState.Playing, AudioButtonState.Failed), clicks)
        composeRule.onNodeWithTag("Loading").assertIsNotEnabled()
    }

    private companion object {
        const val SAMPLE = "sample"
        const val SLOW = "slow"
        const val EXPLAINED = "explained"
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogLayoutTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.TopBarCatalog
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarCatalogLayoutTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun topBarCatalog_fitsFrame() {
        composeRule.assertCatalogPageFitsFrame { TopBarCatalog() }

        composeRule.assertNoTextIsCut()
        mapOf("Câu 6 trên 14" to 3, "Thoát bài" to 6, "Nghe" to 3, "Thử lại, Nghe" to 1).forEach { (name, count) ->
            composeRule.onAllNodesWithContentDescription(name).assertCountEquals(count)
        }
        composeRule.onAllNodesWithText("Pinyin").assertCountEquals(2)
    }
}
```

`core/designsystem/src/test/kotlin/com/vglstudio/tuthanh/core/designsystem/TopBarCatalogScreenshotTest.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vglstudio.tuthanh.core.designsystem.catalog.TopBarCatalog
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Reference images of the top bars and the audio button (ADR-0020), in the standard design frame. The button that is
 * loading never stops moving, so the clock stands still at a fixed moment.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class TopBarCatalogScreenshotTest {
    @Test
    fun light() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { AppTheme(darkTheme = false) { TopBarCatalog() } }
        mainClock.advanceTimeBy(SPINNER_IN_VIEW_MILLIS)
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_top_bars_light.png")
    }

    @Test
    fun dark() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { AppTheme(darkTheme = true) { TopBarCatalog() } }
        mainClock.advanceTimeBy(SPINNER_IN_VIEW_MILLIS)
        onRoot().captureRoboImage("src/test/screenshots/DesignSystem_top_bars_dark.png")
    }

    private companion object {
        const val SPINNER_IN_VIEW_MILLIS = 600L
    }
}
```

**Khung cho commit test.** `Question.kt` giống hệt bản cuối. Các file khác là bản ở `b5d7986` (T-009, T-012) cộng chữ ký mới, hay chữ ký với thân rỗng. Khung đã qua `ktlintCheck`.

`core/designsystem/src/main/kotlin/com/vglstudio/tuthanh/core/designsystem/component/AudioButton.kt`:

```kotlin
package com.vglstudio.tuthanh.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.vglstudio.tuthanh.core.designsystem.R
import com.vglstudio.tuthanh.core.designsystem.theme.Radius
import com.vglstudio.tuthanh.core.designsystem.theme.Sizes
import com.vglstudio.tuthanh.core.designsystem.theme.StrokeWidth

enum class AudioButtonState {
    /** The sound file is still being loaded. The button takes no taps. */
    Loading,
    Idle,
    Playing,

    /** The sound file could not be loaded. A tap asks for it again. */
    Failed,
}

/**
 * Button that plays one sound. The caller plays, stops or loads again in [onClick], depending on [state].
 * [contentDescription] says what is played; after a failed load "Try again" comes before it, so that
 * two buttons that failed can be told apart.
 */
@Composable
fun AudioButton(
    state: AudioButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = stringResource(R.string.exercise_listen_description),
    failureInView: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> colors.primaryContainer to colors.onPrimaryContainer
        AudioButtonState.Playing -> colors.primary to colors.onPrimary
        AudioButtonState.Failed -> colors.surface to colors.onSurface
    }
    val icon = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> R.drawable.ic_volume_up
        AudioButtonState.Playing -> R.drawable.ic_stop_fill
        AudioButtonState.Failed -> R.drawable.ic_replay
    }
    val failed = state == AudioButtonState.Failed
    val retry = stringResource(R.string.exercise_listen_retry)
    val spokenName = if (failed) "$retry, $contentDescription" else contentDescription
    val spokenState = when (state) {
        AudioButtonState.Loading, AudioButtonState.Idle -> null
        AudioButtonState.Playing -> stringResource(R.string.exercise_listen_playing)
        AudioButtonState.Failed -> stringResource(R.string.exercise_listen_failed)
    }
    Surface(
        onClick = onClick,
        modifier = modifier.size(Sizes.audio).semantics {
            role = Role.Button
            this.contentDescription = spokenName
            if (spokenState != null) stateDescription = spokenState
        },
        shape = RoundedCornerShape(Radius.md),
        color = container,
        contentColor = content,
        border = if (failed) BorderStroke(StrokeWidth.hair, colors.outline) else null,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(Sizes.icon))
        }
    }
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/pinyin/PinyinPreference.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.pinyin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The "Pinyin" switch of a question. The choice holds for every question and every lesson after it (KB-2). */
interface PinyinPreference {
    /** True until the learner switches it off. Comes after the first read from the device, and never fails. */
    val shown: Flow<Boolean>

    /** [shown] changes at once. Never throws: a choice that cannot be saved still holds until the app is closed. */
    suspend fun setShown(shown: Boolean)
}

@Suppress("UNUSED_PARAMETER")
internal class DataStorePinyinPreference(dataStore: DataStore<Preferences>, logger: AppLogger) : PinyinPreference {
    override val shown: Flow<Boolean> = flowOf(true)

    override suspend fun setShown(shown: Boolean) = Unit
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/LessonSounds.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.audio.AudioPlayer
import com.vglstudio.tuthanh.core.exercise.run.LessonFiles
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonRun
import kotlinx.coroutines.CoroutineScope

/** Plays the sounds of one lesson run. */
@Suppress("UNUSED_PARAMETER")
class LessonSounds(player: AudioPlayer, files: LessonFiles, run: LessonRun, scope: CoroutineScope) {
    fun stop() = Unit

    internal fun play(exercise: Exercise, sound: Sound) = Unit
}

/** The sounds of [exercise], the question on screen, for [QuestionFrame]. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun rememberQuestionAudio(sounds: LessonSounds, exercise: Exercise, files: LessonFilesState): QuestionAudio =
    QuestionAudio.None
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/Question.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AnswerState
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.FileState
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.isRight
import java.io.File

/** One question as it is on screen now, for the look of its type. */
data class Question<out E : Exercise>(
    val exercise: E,
    /** Every word of the lesson by id. */
    val words: Map<String, Word>,
    /** In the order to show. */
    val optionIds: List<String>,
    /** What the learner has chosen. Once there is [feedback] it is what was checked. */
    val chosen: List<String>,
    /** Null while the learner can still choose. */
    val feedback: AnswerFeedback?,
    /**
     * What the learner chose with the switch. Also true when the question has no switch because its pinyin is the
     * answer: a type that asks for the reading must keep the pinyin back itself until the question [isOver].
     */
    val showPinyin: Boolean,
    val audio: QuestionAudio,
    /** The files of the lesson as they are now. */
    val files: LessonFilesState,
    /** Replaces [chosen]. Choosing is not answering: that is the main button. */
    val onChoose: (List<String>) -> Unit,
) {
    /** No try is left, so the question may show everything it kept back. */
    val isOver: Boolean
        get() = feedback == AnswerFeedback.CORRECT || feedback == AnswerFeedback.WRONG_FINAL

    /** Null until the picture is here. The question is drawn again when that changes. */
    fun imageOf(path: AssetPath): File? = (files.of(path) as? FileState.Ready)?.file
}

/** How to draw one option. After a first wrong try the right one looks like any other. */
internal fun Question<*>.stateOf(optionId: String): AnswerState {
    val isChosen = optionId in chosen
    return when {
        feedback == null -> if (isChosen) AnswerState.Selected else AnswerState.Default
        isChosen -> if (feedback == AnswerFeedback.CORRECT) AnswerState.Correct else AnswerState.Wrong
        !isOver -> AnswerState.Default
        exercise.isRight(listOf(optionId)) -> AnswerState.Solution
        else -> AnswerState.Faded
    }
}

/** What a button at the bottom asks for. Each names the question the button was drawn for, see `LessonRun`. */
sealed interface QuestionAction {
    val exerciseId: String

    data class Check(override val exerciseId: String, val answer: List<String>) : QuestionAction

    data class Retry(override val exerciseId: String) : QuestionAction

    data class Next(override val exerciseId: String) : QuestionAction

    /** "Bỏ qua câu này": give it to `LessonRun.skipForMissingFile`. */
    data class Skip(override val exerciseId: String) : QuestionAction
}
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionAudio.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.designsystem.component.AudioButton
import com.vglstudio.tuthanh.core.designsystem.component.AudioButtonState

/** One thing to hear. The same [file] at normal speed and slowly are two sounds, each with its own button. */
data class Sound(val file: AssetPath, val slow: Boolean = false)

/**
 * The sounds of a question, for the looks of every type. A look never plays anything itself.
 *
 * [stateOf] is called while drawing but is no composable. Read it from Compose state (`mutableStateOf`), or give the
 * frame a new [QuestionAudio] for each change. With `StateFlow.value` the button would keep its old state.
 */
interface QuestionAudio {
    /** Null when there is nothing to offer: then no button shows. */
    fun stateOf(sound: Sound): AudioButtonState?

    /** Plays, stops or loads again, depending on the state. */
    fun onTap(sound: Sound)

    /** A question without sound. */
    object None : QuestionAudio {
        override fun stateOf(sound: Sound): AudioButtonState? = null

        override fun onTap(sound: Sound) = Unit
    }
}

/** [name] says what is heard, for screen readers. */
@Composable
internal fun SoundButton(audio: QuestionAudio, sound: Sound, modifier: Modifier = Modifier, name: String = "") {
    val state = audio.stateOf(sound) ?: return
    AudioButton(state = state, onClick = { audio.onTap(sound) }, modifier = modifier, contentDescription = name)
}

/** The wide form of [SoundButton], with its name in view. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun SoundTextButton(audio: QuestionAudio, sound: Sound, modifier: Modifier = Modifier) = Unit

/** Puts one line of words under [buttons] while one of their [sounds] is missing or broken. */
@Suppress("UNUSED_PARAMETER")
@Composable
internal fun SoundsWithNotice(
    audio: QuestionAudio,
    sounds: List<Sound>,
    modifier: Modifier = Modifier,
    buttons: @Composable () -> Unit,
) = buttons()
```

`core/exercise/src/main/kotlin/com/vglstudio/tuthanh/core/exercise/question/QuestionFrame.kt`:

```kotlin
package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.designsystem.component.LessonTopBar
import com.vglstudio.tuthanh.core.designsystem.component.PrimaryButton
import com.vglstudio.tuthanh.core.designsystem.theme.Spacing
import com.vglstudio.tuthanh.core.exercise.R
import com.vglstudio.tuthanh.core.exercise.run.AnswerFeedback
import com.vglstudio.tuthanh.core.exercise.run.LessonFilesState
import com.vglstudio.tuthanh.core.exercise.run.LessonProgress
import com.vglstudio.tuthanh.core.exercise.run.LessonStage

/**
 * The screen around every question: the bar on top and the main button stay in place, the question scrolls between
 * them, and the panel with the feedback takes the place of the button once an answer is checked.
 *
 * [stage] and [progress] come from `LessonRun`, [words] from the lesson. Only what is chosen and not checked yet is
 * kept here. Give each [QuestionAction] to the function of `LessonRun` with its name. [pinyinShown] is null when the
 * question must not offer the switch. [files] is the state of `LessonFiles`, collected: give the new one on each change.
 * [windowInsets] is the part of the window this screen must not draw content in.
 */
@Composable
fun QuestionFrame(
    stage: LessonStage.Asking,
    progress: LessonProgress,
    words: Map<String, Word>,
    types: ExerciseTypeRegistry,
    onAction: (QuestionAction) -> Unit,
    onExit: () -> Unit,
    pinyinShown: Boolean?,
    onPinyinShownChange: (Boolean) -> Unit,
    files: LessonFilesState,
    audio: QuestionAudio,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.safeDrawing,
) {
    val exercise = stage.exercise
    val type = types.of(exercise)
    var choice by rememberChoice(exercise.id, stage.tryNumber)
    val question = Question(
        exercise = exercise,
        words = words,
        optionIds = stage.optionIds,
        chosen = if (stage.feedback == null) choice else stage.answer,
        feedback = stage.feedback,
        showPinyin = pinyinShown ?: true,
        audio = audio,
        files = files,
        onChoose = { choice = it },
    )
    val sides = windowInsets.only(WindowInsetsSides.Horizontal)
    val top = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    val bottom = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            LessonTopBar(
                current = progress.current,
                total = progress.total,
                onExit = onExit,
                pinyinShown = pinyinShown,
                onPinyinShownChange = onPinyinShownChange,
                modifier = Modifier.windowInsetsPadding(top),
            )
            Column(modifier = Modifier.weight(1f)) {
                // A new question starts at its top, and its look starts with nothing remembered from the one before.
                key(exercise.id) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(sides)
                            .padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        type.Content(question)
                    }
                }
                if (stage.feedback == null) {
                    MainButton(
                        question = question,
                        tryNumber = stage.tryNumber,
                        onAction = onAction,
                        modifier = Modifier
                            .windowInsetsPadding(bottom)
                            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    )
                }
                // Always here, also while empty: a screen reader only reads what is added to a live region it already
                // knows. It then reads the panel from its title on, in the order on screen.
                Box(
                    modifier = Modifier
                        .then(PanelHeight)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                ) {
                    stage.feedback?.let { feedback ->
                        FeedbackPanel(
                            question = question,
                            feedback = feedback,
                            type = type,
                            action = { MainButton(question, stage.tryNumber, onAction) },
                            windowInsets = bottom,
                        )
                    }
                }
            }
        }
    }
}

/** The next step of the question. Until an answer is checked that is "Kiểm tra", or "Tiếp tục" on a card. */
@Composable
private fun MainButton(
    question: Question<*>,
    tryNumber: Int,
    onAction: (QuestionAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val exerciseId = question.exercise.id
    val (text, action) = when {
        question.optionIds.isEmpty() || question.isOver ->
            R.string.exercise_action_continue to QuestionAction.Next(exerciseId)

        question.feedback == AnswerFeedback.WRONG_FIRST ->
            R.string.exercise_action_retry to QuestionAction.Retry(exerciseId)

        else -> R.string.exercise_action_check to QuestionAction.Check(exerciseId, question.chosen)
    }
    PrimaryButton(
        text = stringResource(text),
        onClick = guardedTap(exerciseId, tryNumber, question.feedback) { onAction(action) },
        modifier = modifier.fillMaxWidth(),
        enabled = action !is QuestionAction.Check || action.answer.isNotEmpty(),
    )
}

/**
 * At most [PANEL_MAX_SHARE] of the height there is, so the question never disappears behind a long explanation. An empty
 * panel takes no height either, but it keeps one pixel that lies over the margin of the button: Android does not know a
 * node without a size.
 */
private val PanelHeight = Modifier.layout { measurable, constraints ->
    val maxHeight = (constraints.maxHeight * PANEL_MAX_SHARE).toInt().coerceAtLeast(1)
    val placeable = measurable.measure(
        constraints.copy(minWidth = constraints.maxWidth, minHeight = 1, maxHeight = maxHeight),
    )
    val height = if (placeable.height > 1) placeable.height else 0
    layout(placeable.width, height) { placeable.place(0, height - placeable.height) }
}

/** The panels of the design take less than half. Large text on a low screen needs the limit. */
private const val PANEL_MAX_SHARE = 2f / 3
```

### 4.1. Chạy thử

- **Đã chạy thử** toàn bộ code và test của plan, ngày 2027-01-02, máy macOS, trên bản sao của nhánh chính ở `b5d7986`.
- **Ảnh** được ghi ở một nền trước đó và khớp trên nền này, không phải ghi lại.
- **Phải chạy lại** cả mục 4 khi bắt đầu task. File nào của mục 3.2 đã đổi trên nhánh chính từ `b5d7986` thì chạy lại mọi dòng đột biến của file đó.
- **Chưa kiểm:** ảnh vẽ trên CI Linux; bộ phát thật, TalkBack và bản release trên máy. Chưa màn nào dùng khung nên R8 có thể bỏ hết code của nó.

| Lệnh | Trên | Kết quả |
| --- | --- | --- |
| Lệnh test của mục 4 | Khung, trước khi có code | `:core:exercise` 152 test, 42 đỏ; `:core:designsystem` 15 test, 3 đỏ, đều là câu kiểm của `AudioButtonTest`. Biên dịch qua |
| `:core:exercise:ktlintCheck :core:designsystem:ktlintCheck` | Khung, rồi code cuối | Qua |
| `:core:exercise:testDebugUnitTest :core:exercise:verifyRoborazziDebug` | Code cuối | 152 test, 0 đỏ; ảnh khớp |
| `:core:designsystem:testDebugUnitTest :core:designsystem:verifyRoborazziDebug` | Code cuối | 258 test, 0 đỏ; ảnh khớp |
| `:core:exercise:testDebugUnitTest`, ba file test của T-012 giữ cách tìm bảng cũ | Code cuối | 152 test, 16 đỏ, đúng các test kể ở mục 3.5 |
| `scripts/check.sh` | Code cuối, đã commit trong bản sao | Qua: cả repo 3121 test, 0 lỗi, 142 ảnh |
| `:app:assembleStagingRelease` | Code cuối | Qua |
| 54 đột biến của mục 4 | Code cuối | Cả 54 có test đỏ, không lỗi biên dịch |

**Hilt.** `:app` phụ thuộc tạm `:core:exercise`, một `@EntryPoint` lấy `PinyinPreference`, `:app:hiltJavaCompileStagingDebug` xanh; code sinh ra có một `DataStorePinyinPreference` dùng chung, nối với DataStore của `:core:data`. Chạy trên nền `b5d7986` với code cuối. Đã gỡ.

**Lỗi tìm ra khi chạy thử, đã sửa trong code và test của plan:**

- Cùng một file lỗi hai lần liên tiếp là một giá trị của `StateFlow`, nên lần hai không có tin báo. `LessonSounds.play` hỏi lại trạng thái ngay sau khi phát (đột biến s16).
- Loa báo lỗi mà "Kiểm tra" vẫn mở khi file đã tải nhưng hỏng, nên thêm `LessonFiles.reject`.
- Tiếng chỉ dừng khi `viewModelScope` bị hủy, tức còn kêu trong lúc chuyển màn, nên thêm `LessonSounds.stop()` công khai (đột biến s49 đến s52).
- Chạm loa đang phát từng gọi `stop()`, nên có thể lấy mất lượt tự phát của câu kế tiếp. Giờ gọi `silence()` (đột biến s53).
- `NoticeHeight` từng ném `IllegalArgumentException` ở hàng cuộn ngang, trong cha dùng `IntrinsicSize` và ở khung vừa đúng chiều cao của loa (đột biến s54, s55).
- Ảnh của loa lỗi chỉ có hai hình mũi tên, không nói vì sao, nên thêm dòng chữ dưới hàng loa.
- Vùng `liveRegion` của dòng chữ làm 16 test của T-012 đỏ, vì chúng tìm bảng phản hồi bằng vùng duy nhất đó. Cách tìm mới ở mục 3.5.

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm chặn 7, module core dùng chung. Điểm chặn 9 không chạm: khóa DataStore mới, không có dữ liệu cũ phải chuyển.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 3 | Hai module core, đổi giao diện công khai của `QuestionFrame` và `AudioButton` |
| B. Độ rõ của yêu cầu | 1 | Spec rõ; thiết kế không vẽ loa đang tải và loa lỗi, AI tự quyết |
| C. Khả năng kiểm chứng tự động | 2 | Mọi tiêu chí có test, nhưng tiếng thật và trình đọc thật phải nghe trên máy |
| D. Ảnh hưởng chéo | 2 | Sửa khung mà T-013, T-014, T-015, T-017, T-022 dựng lên |
| E. Độ mới của kỹ thuật | 2 | Lần đầu nối bộ phát với vòng đời của màn |
| **Tổng** | 10 | **Mức: Cao** |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: `AudioButton.kt`, chữ và trang mẫu của `:core:designsystem`; khung câu hỏi, `ExerciseRules.kt`, `LessonFiles.kt` của `:core:exercise`.
- T-005 và T-009 tới T-012 đã merge, nên không còn phải chờ task nào. T-005 không sửa file nào của mục 3.2.
- **T-013, T-014, T-022** chạy sau, không cùng đợt song song: chúng dùng các chữ ký mới và cùng sửa phần của khung.
- Đề xuất thứ tự chạy: T-021, rồi T-013, T-014, T-022.
- Đề xuất về dự án mẫu, làm sau: hàm bỏ bản trên máy của `:core:assets` (mục 3.1, hạn chế về file hỏng).
- `design/README.md` của `lesson`, mục 2.1, có thêm dòng cho `exercise_listen_loading` cùng plan này. Ticket sau không đặt khóa khác cho "Đang tải" của loa.

**Cho ticket sau:**

- T-013, T-014, T-022: bọc mỗi hàng có loa bằng `SoundsWithNotice(question.audio, sounds) { ... }`, `sounds` là mọi tiếng trong hàng đó. `SoundButton`, `SoundTextButton` không tự nói lý do lỗi nữa, nên loa đặt ngoài phần bọc này là lỗi: người học chỉ thấy mũi tên. Loa nằm cạnh chữ (`trailing` của `ToneWordHeadline`) thì bọc cả `ToneWordHeadline`. Một phần bọc cho cả nhóm loa gần nhau, để dòng chữ không lặp lại.
- T-013, T-022: không đặt `SoundsWithNotice` trong hàng cuộn ngang, trong cha dùng `IntrinsicSize`, hay trong khung có chiều cao cố định vừa bằng loa. Các chỗ đó không làm app dừng (`SoundsWithNoticeTest`), nhưng khung quá thấp thì dòng "Chưa tải được tiếng" bị cắt, người học lại chỉ thấy mũi tên; trong hàng cuộn ngang, dòng chữ không xuống dòng và vùng rỗng có bề rộng 0 nên trình đọc có thể không tự đọc dòng chữ khi nó hiện ra. Hàng loa luôn nằm trong bề rộng của câu hỏi, chiều cao để tự do.
- T-013: thẻ từ dùng `SoundButton(question.audio, Sound(file))`; thẻ câu dùng hai `SoundTextButton`. Nút có chữ lúc đang tải chỉ mờ đi, không có vòng chờ.
- T-014: kiểu `listen` dùng `SoundButton`. Không tự gọi phát: khung lo phần tự phát.
- T-022: nút tốc độ dạng hình (`AppIconButton`) tự gọi `question.audio.stateOf` và `onTap` với `Sound(file, slow = true)`, lời đọc qua `Modifier.audioSemantics(state, name, failureInView = true)`, và cũng nằm trong `SoundsWithNotice`.
- T-013, T-014, T-022: test tìm bảng phản hồi bằng `panelRegion` của `FrameFixture.kt`, vì màn có thêm vùng `liveRegion` ở mỗi hàng loa.
- T-015: dùng `LessonSounds` và `PinyinPreference`; `depends_on` của ticket đã thêm T-021.
- T-015: tạo `LessonSounds` sau `LessonRun`, mỗi lượt học một cái mới, dùng đúng `LessonFiles` của lượt đó và `viewModelScope`.
- T-015: gọi `files.enter(câu)` khi câu đổi; không gọi thì loa quay mãi. `QuestionAction.Skip` gọi `run.skipForMissingFile(mã câu)`.
- T-015, T-017: gọi `LessonSounds.stop()` ngay ở hành động xác nhận thoát bài, trước khi điều hướng; không chờ `onCleared`. `onCleared` và việc hủy `viewModelScope` chỉ là lưới an toàn. Mở hộp thoại hỏi thoát thì chưa gọi: chỉ gọi khi người học đã xác nhận.
- T-017: khi đã xác nhận thoát và màn đang trượt đi thì chặn chạm loa. Sau `stop()`, chạm loa vẫn phát (để dùng được khi người học ở lại bài), nên một lần chạm trong khoảng 700 ms đó làm tiếng kêu lại trên màn lộ trình.
- T-015: gọi `PinyinPreference.setShown(...)` từ ViewModel khi người học chạm công tắc Pinyin. Khung chỉ báo lần chạm ra ngoài, không tự lưu.
- T-015: đọc `PinyinPreference.shown` trước khi rời màn chờ. Không dùng `null` cho "chưa biết", vì `pinyinShown = null` là giấu công tắc.
- T-017: truyền `audio = rememberQuestionAudio(sounds, câu, files)` và `files` đã `collectAsState`, cùng một giá trị cho cả hai.
- T-017, kiểm trên máy thật với TalkBack: tiếng tự phát có chồng lên lời đọc đề không; trạng thái của loa đổi lúc con trỏ đọc đang ở loa có làm lời đọc đè lên tiếng không; dòng "Chưa tải được tiếng" có tự đọc đúng một lần không, kể cả khi thử lại mà vẫn lỗi.
- T-017, kiểm trên máy thật với mạng chậm (giới hạn băng thông, không ngắt hẳn): chờ bao lâu thì loa thôi quay, cả lần đầu lẫn lần thử lại, và người học có thoát bài được trong lúc đó không. Chờ quá lâu thì mở việc sửa riêng (mục 3.1, hạn chế về mạng nhỏ giọt).
- T-017, kiểm trên máy thật lỗi chỉ xảy ra ở tốc độ chậm: file phát được bình thường mà "Nghe chậm" báo lỗi thì cả câu bị coi là thiếu file. Xem có máy nào như vậy không, và thử lại có đưa câu về dùng được không.
- T-017, kiểm trên máy thật lúc thoát bài khi tiếng đang phát và khi file đang tải: màn lộ trình phải im lặng ngay.
- T-017, kiểm trên máy thật với một file hỏng: nút "Kiểm tra" có nháy không. Lúc thử lại, nút mở ngay khi file về và khóa lại khi bộ phát báo lỗi; với bộ phát thật, lỗi về sau khi bắt đầu phát nên nút có thể mở rồi khóa rất nhanh. Dòng chữ dưới loa cũng biến mất rồi hiện lại theo. Thấy nháy thì mở việc sửa riêng.

## 7. Điều kiện dừng riêng

- Nhánh chính đã đổi một file "Sửa" của mục 3.2 từ `b5d7986`, và không ghép được mà giữ nguyên cả hai phần: dừng.
- Ảnh ngoài mục 3.2 đổi, nhất là chín ảnh của T-012, và không phải do nhiễu vẽ: dừng. Phần chữ dưới loa không được chiếm chỗ khi loa không lỗi.
- Test "tự phát đúng một lần" chỉ xanh được khi nới câu kiểm: dừng.

## 8. Câu hỏi cho người duyệt

1. Loa lỗi có dòng chữ "Chưa tải được tiếng" ngay dưới hàng loa, ở mọi câu có loa lỗi? Trả lời (AI theo ADR-1008): có. Hai hình mũi tên không nói vì sao. Màu `onSurfaceVariant`, không dùng màu lỗi; loa khi đó không đọc lại trạng thái, để trình đọc nói câu này một lần.
2. File đã tải mà máy không phát được thì sao? Trả lời (AI theo ADR-1008): coi như thiếu file. Spec KB-1 đã ghi.
3. "Thử lại" không tải lại được file hỏng. Có chờ `:core:assets` sửa xong rồi mới làm task này không? Trả lời (AI theo ADR-1008): không chờ. Người học vẫn có "Bỏ qua câu này"; ghi là hạn chế đã biết, đề xuất về dự án mẫu sau.
4. Tiếng về lúc app ở nền thì mất lượt tự phát, hay chờ người học quay lại? Trả lời (AI theo ADR-1008): chờ. Lý do ở mục 3.1; đây là chỗ khác lời dặn trong plan T-006.
5. Số nút "Nghe" trong `TopBarCatalogLayoutTest` đổi từ 2 thành 3 theo ADR nào? Trả lời (AI theo ADR-1008): ADR-0029, vì số đếm đổi chỉ do enum có thêm một dòng. Riêng `everyState_takesTaps` đổi câu khẳng định nên theo ADR-0031.
6. Khóa mới `exercise_listen_loading` ("Đang tải", "Loading") không có trong bảng chữ thiết kế. Duyệt chữ này không? Trả lời (AI theo ADR-1008): đồng ý. Đã thêm một dòng vào `design/README.md` của `lesson`, mục 2.1, cùng plan này.
7. Tiêu chí E là 2. Duyệt theo kết quả chạy thử nào? Trả lời (AI theo ADR-1008): theo mục 4.1, chạy trên nhánh chính ở `b5d7986`, gồm cả 54 đột biến.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008, **duyệt chéo:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-04.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-04, phiên bản plan 1

- **Kết quả:** đã merge (66f9d6a)
- **Nhánh, PR:** `claude/T-021-loa-thieu-file`, PR #28
- **Đã làm:** loa phát được tiếng, tự phát một lần, dòng báo và thử lại khi thiếu file, bỏ qua câu, nhớ công tắc Pinyin. 35 file, đúng mục 3.2; các file chữ trùng từng byte khối code của plan
- **Test viết trước:** 15c4882, 45 test đỏ đúng lý do (42 ở `:core:exercise`, 3 ở `:core:designsystem`). Code kèm 7 ảnh ở 0787c7b, không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú
- **Kết quả CI:** xanh ngay lần đầu, ảnh vẽ trên macOS khớp với Linux; trên máy `scripts/check.sh` qua, 3121 test, 142 ảnh, `:app:assembleStagingRelease` qua; 24/24 đột biến mà mục 4 ghi chạy lại đều đỏ đúng test
- **Câu khẳng định cũ viết lại (ADR-0031):** `AudioButtonTest.everyState_takesTaps` thành `everyState_takesTaps_exceptLoading`, đúng mục 3.5
- **Lệch so với plan:** chỉ cách làm: chép file từ bản nháp rồi so với plan; đột biến áp bằng bản vá trong một script, trả lại bằng `git checkout`
- **Việc còn lại:** T-017 sửa ca câu tự phát thêm một lần khi "Nghe chậm" gặp file hỏng rồi "Thử lại"; T-022 thêm test tự phát cho câu đúng sai (cả hai đã ghi vào ticket); "Thử lại" không tải lại được file hỏng, chờ hàm mới của `:core:assets` ở dự án mẫu; T-014 căn giữa nút loa và nút "Nghe chậm"
- **Cần người xem:** 5 ảnh mới `LessonScreen_sound-*` ở `core/exercise/src/test/screenshots/`, 2 ảnh ghi lại `DesignSystem_top_bars_*`; nghe trên máy thật khi có màn (T-017, T-020)
