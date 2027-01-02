---
ticket: T-006
title: Module core:audio, phát tiếng
status: approved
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

# PLAN T-006: `:CORE:AUDIO`: PHÁT TIẾNG

## 1. Tóm tắt

Thêm `AudioPlayer` vào `:core:audio`: phát một `File` ở tốc độ 1,0 hoặc 0,7 lần giữ cao độ, báo trạng thái bằng `StateFlow`, tự dừng khi mất quyền phát tiếng hay app vào nền. Mỗi lần phát trả một tay cầm (`AudioHandle`) chỉ dừng được đúng lượt đó. Bên dưới dùng `MediaPlayer` của Android, không thêm thư viện hay quyền. Luật dừng, phát đè và lỗi nằm trong một lớp không gọi Android nên test bằng JUnit thường; ba lớp nối Android test bằng Robolectric. Giọng khi nghe chậm và cuộc gọi kiểm trên máy thật.

Plan viết cho trạng thái nhánh chính sau khi T-001 merge (module đã có `build.gradle.kts` và `consumer-rules.pro`). Code và test trong plan đã chạy thử trên trạng thái đó, xem mục 4.1.

## 2. Hiểu yêu cầu

Ticket chưa trọn kịch bản nào (`scenarios: []`). Nó làm phần xử lý cho hai tiêu chí của KB-2 trong `features/lesson/spec.md`; giao diện do T-009 và T-021 làm.

| Mã | Tiêu chí chấp nhận | Cách hiểu của AI |
| --- | --- | --- |
| TC-1 (KB-2) | Khi chọn nghe chậm thì nghe đúng tiếng đó ở tốc độ 0,7 lần, giọng không bị trầm đi | Cùng một file, `speed` 0,7 và `pitch` 1,0. Spec mục 7: không có file riêng cho tiếng chậm |
| TC-2 (KB-2) | Khi tiếng đang phát mà có cuộc gọi, app khác phát tiếng hay app vào nền thì tiếng dừng | Cuộc gọi và app khác nhận ra qua quyền phát tiếng (audio focus), không cần quyền đọc trạng thái điện thoại. Mất quyền hẳn (`LOSS`) hay tạm thời (`LOSS_TRANSIENT`) thì dừng. Loại chỉ xin app khác nhỏ tiếng (`LOSS_TRANSIENT_CAN_DUCK`: tiếng báo ngắn, lời chỉ đường, trình đọc màn hình) thì không dừng, đúng câu đã thêm vào KB-2 |
| TC-3 (KB-2) | Quay lại thì tiếng không tự phát tiếp, chạm loa thì nghe lại từ đầu | Dừng là bỏ hẳn lượt phát. `play()` luôn phát từ đầu; không có hàm phát tiếp |
| TC-4 (ticket) | Phát tiếng mới thì tiếng cũ dừng | Cả khi tiếng cũ còn đang chuẩn bị; sự kiện đến muộn của tiếng cũ (xong, lỗi, mất quyền) hay lệnh dừng của màn đã rời không chạm tới tiếng mới |
| TC-5 (ticket) | Trạng thái là một luồng: đang phát file nào, xong, lỗi | `StateFlow<AudioState>` |
| TC-6 (ticket) | Lớp giả cho test của module khác | `FakeAudioPlayer` |
| TC-7 (ticket) | Không thêm quyền truy cập | Module không có `AndroidManifest.xml` |

Giả định:

- App vào nền là không còn activity nào hiện. Xoay máy không phải vào nền, nên tiếng không bị ngắt khi xoay.
- Gọi `play()` lúc app đang ở nền (ví dụ bài tải xong khi người học đã rời app rồi mới tự phát) thì không có tiếng, trạng thái là `Idle`. Người học quay lại thì chạm loa.
- File tiếng của bài là `.m4a` (AAC), như JSON mẫu của plan T-004 và ticket T-005; ADR-1002 sẽ phát lại bản ghi WAV. `MediaPlayer` đọc được cả hai, plan không kiểm đuôi file. Tên `w_nihao.mp3` trong test ở mục 4, và các ví dụ `.mp3` trong `docs/research/lesson-contract.md`, là tên tùy ý: test không đọc nội dung file.

Các ticket dùng API này:

| Ticket | Cần gì | API |
| --- | --- | --- |
| T-009, `AudioButton` | Nghỉ, đang phát | Không phụ thuộc module này; T-021 đổi `AudioState` thành trạng thái của nút. Trạng thái "lỗi tải" của nút là lỗi của `RemoteAssets` |
| T-021 | Chạm loa, tự phát một lần, nghe chậm, sang câu khác | `play(file, speed)`, `state`, `AudioHandle.stop()` |
| T-015 | Thoát bài, sang màn kết quả | `AudioHandle.stop()` của lượt phát cuối |
| Lát 7, ghi âm | Im lặng trong lúc ghi | `AudioPlayer.stop()`, sau khi bộ ghi âm đã tự xin và giữ quyền phát tiếng (mục 6) |

Thiết kế tham chiếu: không có thiết kế riêng, không có giao diện.

ADR liên quan: ADR-0001, ADR-0019, ADR-1001 (mục 2), ADR-1002 (ghi âm cũng nằm ở module này, làm ở lát 7), ADR-1008.

## 3. Giải pháp

### 3.1. Cách làm

Mọi lớp nằm trong gói `com.vglstudio.tuthanh.core.audio`. Chỉ `AudioPlayer`, `AudioHandle`, `AudioSpeed`, `AudioState`, `AudioFailure`, `FakeAudioPlayer` là công khai; còn lại `internal`.

**Vì sao `MediaPlayer`:**

| Cách | Kết luận |
| --- | --- |
| `MediaPlayer` với `PlaybackParams` (API 23) | **Chọn.** Có sẵn trên mọi máy từ minSdk 26, đọc file nén, đổi tốc độ và cao độ riêng nhau |
| `SoundPool.setRate` | Loại: đổi tốc độ kéo theo cao độ, trái TC-1 |
| `MediaCodec` và `AudioTrack` | Loại: tự viết phần giải mã và hàng đợi, mà phần kéo giãn tiếng vẫn là của hệ thống như `MediaPlayer` |
| Media3 ExoPlayer | Để dành: bộ kéo giãn nằm trong thư viện nên giống nhau trên mọi máy, nhưng là thư viện mới (điểm chặn 2) cho những tiếng dài một hai giây |

**Luồng chạy.** Mọi lời gọi và mọi callback ở luồng chính; ghi trong KDoc "Main thread only", như `AdsActivityTracker`. Không có coroutine hay khóa nào trong module. Chuẩn bị file dùng `prepareAsync()` nên luồng chính không chờ giải mã. `setDataSource` mở một file nhỏ trên máy ngay ở luồng chính, chấp nhận được.

**Phạm vi sống.** `AudioPlayer` là `@Singleton`, vì cả app chỉ có một tiếng phát một lúc. Nó không giữ `MediaPlayer` lúc không phát: mỗi lượt phát tạo một cái và giải phóng ngay khi xong, lỗi, dừng hay bị đè. Rời màn hình trong app không phải vào nền, nên màn dùng tiếng phải tự dừng: gọi `stop()` của `AudioHandle` ngay ở hành động thoát. `onCleared()` của ViewModel chạy sau hiệu ứng chuyển màn, lúc màn mới có thể đã phát tiếng của nó, nên chỉ là lưới an toàn và cũng đi qua `AudioHandle` (mục 6).

**Bước 1. `AudioPlayer.kt`**

```kotlin
package com.vglstudio.tuthanh.core.audio

import java.io.File
import kotlinx.coroutines.flow.StateFlow

/**
 * Plays the short sounds of a lesson, one at a time for the whole app. Main thread only.
 *
 * A sound stops for good when another app takes the audio focus (a call, music) or the app goes to background: it
 * never resumes on its own, and [play] always starts from the beginning (spec lesson, KB-2). An app that only asks the
 * others to lower their volume (a notification sound, directions, a screen reader) does not stop it.
 *
 * Inject it from a screen (a ViewModel or an activity), never from Application, a Worker or a Service: it takes the
 * app to be in foreground at the moment it is created.
 */
interface AudioPlayer {
    /**
     * What the player is doing now. A state, not an event: it keeps its last value after the screen that asked for
     * the sound is gone, and two equal values in a row (the same file failing twice) are seen once. Do not show a
     * one-time message because of it.
     */
    val state: StateFlow<AudioState>

    /**
     * Plays [file] from the beginning; a sound already playing stops first. Never throws: a file that cannot be
     * played ends in [AudioState.Failed]. Does nothing but stop the current sound while the app is in background.
     *
     * The returned handle stops this sound only. It is safe to use in every case, a refused or failed call included.
     */
    fun play(file: File, speed: AudioSpeed = AudioSpeed.NORMAL): AudioHandle

    /**
     * Stops the sound, whoever started it, and returns to [AudioState.Idle]. It also gives the audio focus back, so
     * the music of another app may resume: what needs silence, such as a recording, takes and keeps the focus itself
     * before calling this. A screen that leaves uses its own [AudioHandle] instead.
     */
    fun stop()
}

/** One call to [AudioPlayer.play]. */
fun interface AudioHandle {
    /**
     * Stops the sound of that call and returns to [AudioState.Idle]. Does nothing when that sound has ended, failed,
     * was refused or was replaced by a newer one, so a screen that is leaving cannot cut the sound of the next one.
     */
    fun stop()
}

/** [rate] is relative to the recording. The pitch never changes. */
enum class AudioSpeed(val rate: Float) {
    NORMAL(1f),
    SLOW(0.7f),
}

sealed interface AudioState {
    /** Nothing played yet, or the last sound was stopped before its end. */
    data object Idle : AudioState

    /** From the call to [AudioPlayer.play], the short time needed to open the file included. */
    data class Playing(val file: File, val speed: AudioSpeed) : AudioState

    /** [file] was heard to its end. */
    data class Completed(val file: File) : AudioState

    data class Failed(val file: File, val reason: AudioFailure) : AudioState
}

enum class AudioFailure {
    /** The file is missing, damaged or in a format the device cannot read. */
    UNPLAYABLE_FILE,

    /** Another app keeps the audio focus, for example during a call. Trying again later may work. */
    AUDIO_BUSY,
}
```

`Completed` tách khỏi `Idle` để hội thoại ở lát sau (KB-26) phân biệt nghe hết với bị ngắt.

**Bước 2. `PlaybackEngine.kt`**, điểm nối để test luật mà không cần `MediaPlayer`:

```kotlin
/** Plays one file once. Main thread only. */
internal fun interface PlaybackEngine {
    /**
     * Starts [file] and returns the running playback. [onEnd] is never called before this function returns, nor
     * after [Playback.release]. Throws [IOException] when the file cannot be opened; nothing is left to release.
     */
    @Throws(IOException::class)
    fun start(file: File, speed: AudioSpeed, onEnd: (PlaybackEnd) -> Unit): Playback
}

internal fun interface Playback {
    /** Stops the sound and frees the decoder. */
    fun release()
}

internal sealed interface PlaybackEnd {
    data object Completed : PlaybackEnd

    /** [detail] goes to the log: error codes or an error type, never a path. */
    data class Failed(val detail: String) : PlaybackEnd
}
```

**Bước 3. `AudioFocus.kt`** gồm interface và lớp Android:

```kotlin
internal interface AudioFocus {
    /**
     * Asks for the focus for one sound; null when refused. [onLost] runs on the main thread when another app takes
     * the focus: at most once, and never after [FocusHold.abandon] or a refusal. An app that only asks the others to
     * lower their volume is not a loss.
     */
    fun request(onLost: () -> Unit): FocusHold?
}

/** The focus granted to one sound. */
internal fun interface FocusHold {
    fun abandon()
}

/** Shared by the player and the focus request. The system lowers the volume of speech only for a screen reader. */
internal val SPEECH_ATTRIBUTES: AudioAttributes by lazy {
    AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
}

internal class AndroidAudioFocus @Inject constructor(@ApplicationContext context: Context) : AudioFocus {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun request(onLost: () -> Unit): FocusHold? {
        val hold = Hold(onLost)
        return if (hold.ask()) hold else null
    }

    /** One request and one listener per sound, so that a late loss of an older sound cannot reach the new one. */
    private inner class Hold(private var onLost: (() -> Unit)?) :
        FocusHold,
        AudioManager.OnAudioFocusChangeListener {
        private val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(SPEECH_ATTRIBUTES)
            .setOnAudioFocusChangeListener(this, mainHandler)
            .build()

        fun ask(): Boolean {
            val granted = audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            if (!granted) abandon()
            return granted
        }

        override fun onAudioFocusChange(focusChange: Int) {
            val lost = focusChange == AudioManager.AUDIOFOCUS_LOSS ||
                focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT
            if (!lost) return
            val callback = onLost
            onLost = null
            callback?.invoke()
        }

        override fun abandon() {
            onLost = null
            audioManager.abandonAudioFocusRequest(request)
        }
    }
}
```

- Mỗi lượt phát có một `AudioFocusRequest` và một listener riêng. Dùng chung một listener thì lần mất quyền của lượt cũ, còn nằm trong hàng đợi của luồng chính, sẽ dừng nhầm lượt mới.
- Khi lượt mới xin quyền, hệ thống báo `LOSS_TRANSIENT` cho listener của lượt cũ. Listener đó không còn gắn với lượt đang phát nên không có tác dụng gì.
- Không đặt `setAcceptsDelayedFocusGain`, để không bao giờ được cấp quyền muộn. Kết quả khác `GRANTED`, kể cả `DELAYED`, là bị từ chối.
- `AUDIOFOCUS_GAIN` không làm gì: không tự phát lại.

`GAIN_TRANSIENT` để nhạc của app khác tạm dừng rồi tự phát lại khi tiếng của bài xong, thay vì tắt hẳn. Với `LOSS_TRANSIENT_CAN_DUCK` thì tiếng phát tiếp ở âm lượng cũ: không đặt `setWillPauseWhenDucked(true)`, và hệ thống không tự giảm âm lượng của tiếng khai `CONTENT_TYPE_SPEECH`, nên người học nghe đủ từ, thanh điệu không bị nhỏ đi giữa chừng. Trừ một trường hợp: dịch vụ trợ năng (như TalkBack) được phép ép app khác nhỏ tiếng, kể cả tiếng nói, mà không báo cho app; khi đó tiếng của bài nhỏ đi trong lúc nó đọc rồi trở lại, không dừng. Dừng hẳn vì một tiếng báo nửa giây, hay vì TalkBack đọc nhãn của chính nút loa, thì người học phải chạm lại mãi. App nhắm Android 15 trở lên chỉ được cấp quyền khi đang hiện trên cùng; điều này khớp luật vào nền.

**Bước 4. `AppForeground.kt`** gồm interface và lớp Android:

```kotlin
internal interface AppForeground {
    val isForeground: Boolean

    /** One listener, called on the main thread each time the last visible activity goes away. */
    fun setOnBackground(listener: () -> Unit)
}

/**
 * Follows the visible activities, for the whole life of the app. It must be created while an activity is visible:
 * that activity started before the registration, so the app is taken to be in foreground at first.
 */
internal class AndroidAppForeground @Inject constructor(application: Application) :
    AppForeground,
    Application.ActivityLifecycleCallbacks {
    private val visible = mutableSetOf<Activity>()
    private var onBackground: () -> Unit = {}

    override var isForeground = true
        private set

    init {
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun setOnBackground(listener: () -> Unit) {
        onBackground = listener
    }

    override fun onActivityStarted(activity: Activity) = show(activity)

    // An activity visible before the registration is only seen here, when one that covered it closes.
    override fun onActivityResumed(activity: Activity) = show(activity)

    override fun onActivityStopped(activity: Activity) {
        visible -= activity
        if (visible.isNotEmpty() || activity.isChangingConfigurations) return
        isForeground = false
        onBackground()
    }

    private fun show(activity: Activity) {
        visible += activity
        isForeground = true
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {}
}
```

Không dùng `ProcessLifecycleOwner`: thư viện `lifecycle-process` không có trong `gradle/libs.versions.toml`, cũng không khai ở module nào (nó chỉ theo thư viện khác vào app), nên dùng nó là thêm thư viện. `AndroidAppForeground` làm theo cách `AdsActivityTracker` của `:core:ads`, và không gỡ đăng ký vì sống cùng app:

- Giá trị đầu là `true`: lớp này chỉ được dựng khi một màn hình cần tiếng, lúc activity đã hiện, nên nó không nhận `onActivityStarted` của activity đó. Vì vậy KDoc của `AudioPlayer` cấm tiêm nó từ `Application`, `Worker` hay `Service`, nơi app có thể đang ở nền.
- Vì vậy phải nghe cả `onActivityResumed`: một activity khác hiện chồng lên rồi đóng thì activity gốc nhận `onActivityResumed` trước khi activity kia nhận `onActivityStopped`, nên app không bị coi là ở nền.

**Bước 5. `DefaultAudioPlayer.kt`**, toàn bộ luật:

```kotlin
/** The rules of [AudioPlayer], without Android so that plain unit tests cover them. */
@Singleton
internal class DefaultAudioPlayer @Inject constructor(
    private val engine: PlaybackEngine,
    private val focus: AudioFocus,
    private val foreground: AppForeground,
    private val logger: AppLogger,
) : AudioPlayer {
    /** One call to [play]. An event of an older turn is recognised because it is no longer [current]. */
    private inner class Turn(val file: File) : AudioHandle {
        var playback: Playback? = null
        var hold: FocusHold? = null

        override fun stop() = interrupt(this, "by its screen")

        fun free() {
            playback?.release()
            hold?.abandon()
        }
    }

    private var current: Turn? = null
    private val mutableState = MutableStateFlow<AudioState>(AudioState.Idle)
    override val state: StateFlow<AudioState> = mutableState.asStateFlow()

    init {
        foreground.setOnBackground { current?.let { interrupt(it, "app in background") } }
    }

    // The state is always written last: a collector may call play() or stop() right away.
    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        val turn = Turn(file)
        val previous = current
        current = null
        previous?.playback?.release()
        if (!foreground.isForeground) {
            previous?.hold?.abandon()
            logger.info(TAG, "Not played: app in background")
            mutableState.value = AudioState.Idle
            return turn
        }
        val hold = focus.request { interrupt(turn, "audio focus lost") }
        // Only after the new request, so that the music of another app does not come back between two sounds.
        previous?.hold?.abandon()
        if (hold == null) {
            logger.warn(TAG, "Not played: audio focus refused")
            mutableState.value = AudioState.Failed(file, AudioFailure.AUDIO_BUSY)
            return turn
        }
        turn.hold = hold
        current = turn
        try {
            turn.playback = engine.start(file, speed) { end -> onEnd(turn, end) }
        } catch (error: IOException) {
            current = null
            turn.free()
            // Only the type: the message of the error holds the path, and the file name tells the word being learnt.
            logger.warn(TAG, "Could not open the file: ${(error.cause ?: error).javaClass.simpleName}")
            mutableState.value = AudioState.Failed(file, AudioFailure.UNPLAYABLE_FILE)
            return turn
        }
        logger.info(TAG, "Playing, speed $speed")
        mutableState.value = AudioState.Playing(file, speed)
        return turn
    }

    override fun stop() {
        val turn = current
        if (turn == null) mutableState.value = AudioState.Idle else interrupt(turn, "asked")
    }

    private fun interrupt(turn: Turn, reason: String) {
        if (current !== turn) return
        current = null
        turn.free()
        logger.info(TAG, "Stopped: $reason")
        mutableState.value = AudioState.Idle
    }

    private fun onEnd(turn: Turn, end: PlaybackEnd) {
        if (current !== turn) return
        current = null
        turn.free()
        mutableState.value = when (end) {
            PlaybackEnd.Completed -> {
                logger.info(TAG, "Completed")
                AudioState.Completed(turn.file)
            }

            is PlaybackEnd.Failed -> {
                logger.warn(TAG, "Playback failed: ${end.detail}")
                AudioState.Failed(turn.file, AudioFailure.UNPLAYABLE_FILE)
            }
        }
    }

    private companion object {
        const val TAG = "Audio"
    }
}
```

- Phát đè thì xin quyền cho lượt mới trước, trả quyền của lượt cũ sau, để nhạc của app khác không bật lên rồi tắt ngay.
- `Turn` chính là `AudioHandle` trả cho nơi gọi. Lượt bị từ chối, lỗi hay đã xong không còn là `current`, nên `stop()` của nó không làm gì.
- Log theo ADR-0019: không ghi đường dẫn hay tên file, vì tên file cho biết từ đang học. Không truyền `Throwable` vào `warn`: `LogcatSink` in cả message của lỗi, mà message của `FileNotFoundException` là đường dẫn. Chỉ ghi tên loại lỗi, lấy của `cause` vì `MediaPlayerEngine` bọc lỗi không kiểm trong `IOException`.

**Bước 6. `MediaPlayerEngine.kt`**

```kotlin
internal class MediaPlayerEngine(private val newPlayer: () -> MediaPlayer) : PlaybackEngine {
    @Inject
    constructor() : this({ MediaPlayer() })

    override fun start(file: File, speed: AudioSpeed, onEnd: (PlaybackEnd) -> Unit): Playback {
        var playback: MediaPlayerPlayback? = null
        try {
            playback = MediaPlayerPlayback(newPlayer(), speed, onEnd)
            playback.prepare(file)
            return playback
        } catch (error: IOException) {
            playback?.release()
            throw error
        } catch (error: RuntimeException) {
            // Creating a player, setDataSource and prepareAsync also fail with unchecked exceptions.
            playback?.release()
            throw IOException("MediaPlayer refused the file", error)
        }
    }
}

private class MediaPlayerPlayback(
    private val player: MediaPlayer,
    private val speed: AudioSpeed,
    private val onEnd: (PlaybackEnd) -> Unit,
) : Playback {
    private var released = false

    fun prepare(file: File) {
        player.setAudioAttributes(SPEECH_ATTRIBUTES)
        player.setOnPreparedListener { if (!released) begin() }
        player.setOnCompletionListener { if (!released) onEnd(PlaybackEnd.Completed) }
        player.setOnErrorListener { _, what, extra ->
            if (!released) onEnd(PlaybackEnd.Failed("what=$what extra=$extra"))
            // Handled: otherwise MediaPlayer also reports a completion.
            true
        }
        player.setDataSource(file.path)
        player.prepareAsync()
    }

    private fun begin() {
        try {
            if (speed != AudioSpeed.NORMAL) {
                // Only once prepared: setPlaybackParams starts a prepared player. An explicit pitch keeps the voice.
                player.playbackParams = PlaybackParams().setSpeed(speed.rate).setPitch(1f)
            }
            player.start()
        } catch (error: RuntimeException) {
            onEnd(PlaybackEnd.Failed(error.javaClass.simpleName))
        }
    }

    override fun release() {
        if (released) return
        released = true
        player.release()
    }
}
```

`SPEECH_ATTRIBUTES` ở `AudioFocus.kt` dùng chung cho `MediaPlayer` và `AudioFocusRequest`. Không gọi `setWakeMode`, vì hàm đó cần thêm quyền; màn hình tắt thì app vào nền và tiếng dừng theo TC-2.

**Bước 7. `FakeAudioPlayer.kt`**, đặt trong `src/main` như `RecordingAppLogger` của `:core:logging`. Repo chưa module nào dùng `testFixtures`; bật nó phải đổi cấu hình build, trong khi R8 đã bỏ lớp không ai gọi khỏi bản release.

```kotlin
/** An [AudioPlayer] without sound, for the tests of other modules. The test decides how a sound ends. */
class FakeAudioPlayer : AudioPlayer {
    private inner class Handle : AudioHandle {
        override fun stop() {
            if (current === this) end(AudioState.Idle)
        }
    }

    /** The handle of the sound playing now; null when nothing plays. */
    private var current: AudioHandle? = null
    private val mutableState = MutableStateFlow<AudioState>(AudioState.Idle)
    override val state: StateFlow<AudioState> = mutableState.asStateFlow()

    private val recorded = mutableListOf<AudioState.Playing>()

    /** Every call to [play], in order, failed ones included. */
    val plays: List<AudioState.Playing> get() = recorded.toList()

    /** Calls to [AudioPlayer.stop] only. A stop through a handle shows in [state]. */
    var stopCalls = 0
        private set

    /** When set, the next calls to [play] fail with it. */
    var failure: AudioFailure? = null

    override fun play(file: File, speed: AudioSpeed): AudioHandle {
        val playing = AudioState.Playing(file, speed)
        val failed = failure?.let { AudioState.Failed(file, it) }
        val handle = Handle()
        recorded += playing
        current = if (failed == null) handle else null
        mutableState.value = failed ?: playing
        return handle
    }

    override fun stop() {
        stopCalls++
        end(AudioState.Idle)
    }

    /** The current sound reaches its end. */
    fun complete() = end(AudioState.Completed(playing().file))

    /** The current sound fails while playing, for example on a damaged file. For a refused call, set [failure]. */
    fun fail(reason: AudioFailure) = end(AudioState.Failed(playing().file, reason))

    /** A call, another app or the background stops the current sound. */
    fun interrupt() {
        playing()
        end(AudioState.Idle)
    }

    private fun end(state: AudioState) {
        current = null
        mutableState.value = state
    }

    private fun playing() = checkNotNull(mutableState.value as? AudioState.Playing) { "Nothing is playing" }
}
```

**Bước 8. `di/AudioModule.kt`**

```kotlin
/** Only the player is a singleton: the other three serve it alone. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class AudioModule {
    @Binds
    abstract fun audioPlayer(player: DefaultAudioPlayer): AudioPlayer

    @Binds
    abstract fun playbackEngine(engine: MediaPlayerEngine): PlaybackEngine

    @Binds
    abstract fun audioFocus(focus: AndroidAudioFocus): AudioFocus

    @Binds
    abstract fun appForeground(foreground: AndroidAppForeground): AppForeground
}
```

**Chia commit.** Commit test gồm bước 1 tới 4 phần interface, `FakeAudioPlayer`, các lớp cài đặt ở dạng khung (biên dịch được, thân hàm rỗng; `play` trả `AudioHandle {}`, `request` trả `null`, `isForeground` trả `true`, `engine.start` trả `Playback {}`), `di/` và mọi file test. `FakeAudioPlayer` ở commit này cũng có thân rỗng (`checkNotNull` chưa có). Commit code điền thân hàm.

### 3.2. Danh sách file

Các file nguồn đều ở `core/audio/src/`.

| Thao tác | Đường dẫn | Nội dung thay đổi |
| --- | --- | --- |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/AudioPlayer.kt` | Bước 1 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/PlaybackEngine.kt` | Bước 2 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/AudioFocus.kt` | Bước 3 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/AppForeground.kt` | Bước 4 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/DefaultAudioPlayer.kt` | Bước 5 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/MediaPlayerEngine.kt` | Bước 6 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/FakeAudioPlayer.kt` | Bước 7 |
| Tạo | `core/audio/src/main/kotlin/com/vglstudio/tuthanh/core/audio/di/AudioModule.kt` | Bước 8 |
| Tạo | `core/audio/src/test/kotlin/com/vglstudio/tuthanh/core/audio/Fakes.kt` | `FakePlaybackEngine`, `FakeAudioFocus`, `FakeAppForeground` |
| Tạo | `core/audio/src/test/kotlin/com/vglstudio/tuthanh/core/audio/DefaultAudioPlayerTest.kt` | Test luật, JUnit thường |
| Tạo | `core/audio/src/test/kotlin/com/vglstudio/tuthanh/core/audio/MediaPlayerEngineTest.kt` | Test Robolectric; phần dựng có hai cách, cách hai là (dự phòng) |
| Tạo | `core/audio/src/test/kotlin/com/vglstudio/tuthanh/core/audio/AndroidAudioFocusTest.kt` | Test Robolectric |
| Tạo | `core/audio/src/test/kotlin/com/vglstudio/tuthanh/core/audio/AndroidAppForegroundTest.kt` | Test Robolectric |
| Tạo | `core/audio/src/test/kotlin/com/vglstudio/tuthanh/core/audio/FakeAudioPlayerTest.kt` | Test lớp giả |
| Tạo | `core/audio/src/test/resources/robolectric.properties` | Một dòng `sdk=35`, như `:core:network` |

Không sửa file có sẵn nào. `build.gradle.kts` của module đã có `:core:logging` và ba thư viện test Robolectric từ T-001; coroutine, JUnit, `kotlinx-coroutines-test` do convention plugin thêm.

### 3.3. Cờ tính năng, quảng cáo, dữ liệu, quyền, thư viện

- Cờ tính năng: Không có. Chưa màn nào gọi module này; màn đầu tiên dùng nó đứng sau `feature_lesson_enabled`
- Quảng cáo: Không chạm
- Sự kiện phân tích: Không chạm
- File R2: Không chạm
- **Quyền truy cập:** Không thêm. `MediaPlayer` với file trong bộ nhớ riêng của app, `AudioFocusRequest` và `ActivityLifecycleCallbacks` không cần quyền nào từ API 26 tới 36. không thêm: `READ_PHONE_STATE` (cuộc gọi nhận ra qua audio focus), `WAKE_LOCK`
- **Thư viện và SDK:** Không thêm. Chỉ dùng API của Android, Hilt, coroutine và `:core:logging` đã có

### 3.4. Phương án dự phòng

Hai điểm chưa chắc, cách xử lý khác nhau:

**Điểm 1, phiên tự chuyển được: cách test đọc `PlaybackParams`.**

- **Điểm chưa chắc:** `ShadowMediaPlayer` của Robolectric 4.17 không có `setPlaybackParams` (đã xem danh sách hàm của lớp trong file jar), nên test không hỏi shadow được tốc độ. Plan dùng một lớp con của `MediaPlayer` trong test, ghi lại lời gọi. Lần chạy thử (mục 4.1) cho thấy lớp con dựng được và `shadowOf(player)` điều khiển được nó, nên chưa phải dùng cách thay.
- **Điều kiện chuyển:** lớp con không dựng được hay `shadowOf(player)` không điều khiển được nó, sau 2 lần sửa.
- **Cách làm thay:** trong `MediaPlayerEngineTest.kt`, thay lớp con bằng một shadow kế thừa `ShadowMediaPlayer`, có `@Implementation` cho `setPlaybackParams`, khai bằng `@Config(shadows = [...])`. Chỉ đổi phần dựng; mọi câu khẳng định và code chính giữ nguyên.

**Điểm 2, phiên không tự chuyển được: giọng thật khi phát chậm.** Không test JVM nào nghe được giọng. Việc nghe thử của người không chặn duyệt hay merge: làm trên bản staging đầu tiên có loa (bước A ở mục 4). Máy thật cho giọng méo, trầm hay không chậm lại thì đổi `MediaPlayerEngine` sang Media3 ExoPlayer bằng một plan mới, vì đó là thư viện mới. `AudioPlayer` và các nơi gọi không đổi, nhờ `PlaybackEngine` là điểm nối duy nhất.

### 3.5. Hành vi đã có bị đổi

Không có: plan chỉ tạo file mới trong một module chưa có code, không sửa hay xóa file Kotlin nào.

## 4. Kiểm thử

55 test. `Fakes.kt`:

- `FakePlaybackEngine(events)`: giữ danh sách `starts` (file, tốc độ, `onEnd`, `released`), ghi `"start <tên file>"`, `"release <tên file>"` vào `events`; `error: IOException?` thì ném. `end(i, PlaybackEnd)` gọi `onEnd` của lượt `i`, **kể cả khi lượt đó đã `release`**, để thử sự kiện đến muộn.
- `FakeAudioFocus(events)`: `granted = true`, `isHeld`, đánh số lần xin từ 0; ghi `"focus <số>"`, `"abandon <số>"` vào `events`. `lose(số)` gọi `onLost` của lần xin đó, mặc định lần cuối, **kể cả khi đã trả quyền**, để thử lần mất quyền đến muộn.
- `FakeAppForeground`: `isForeground` đổi được, `goToBackground()`, `comeBack()`.

`MediaPlayerEngineTest` dựng engine bằng `MediaPlayerEngine { RecordingMediaPlayer() }`. `RecordingMediaPlayer : MediaPlayer()` ghi đè `setPlaybackParams` (ghi `"params 0.7 1.0"` từ `speed` và `pitch`, hay ném lỗi đặt trước) và `start` (ghi `"start"` rồi gọi `super.start()`). `PlaybackParams.getPitch()` ném lỗi khi chưa đặt cao độ, nên quên `setPitch` thì test đỏ. File nhận diện bằng `ShadowMediaPlayer.addMediaInfo(DataSource.toDataSource(file.path), MediaInfo(1000, 50))`: dài 1000 ms, chuẩn bị 50 ms. Thời gian chạy bằng `shadowOf(Looper.getMainLooper()).idleFor(...)`.

| Tiêu chí chấp nhận | Loại test | Tên test hoặc cách kiểm tra |
| --- | --- | --- |
| TC-5, bắt đầu | Unit test | `DefaultAudioPlayerTest.play_startsFileAndReportsPlaying`: trạng thái đầu `Idle`; sau `play(a)` là `Playing(a, NORMAL)`, engine nhận `a`, quyền đang giữ |
| TC-5, xong | Unit test | `DefaultAudioPlayerTest.completion_reportsCompletedAndFreesEverything`: `Completed(a)`, lượt phát đã `release`, quyền đã trả |
| TC-1 | Unit test | `DefaultAudioPlayerTest.playSlow_passesSlowSpeedToEngine`; `AudioSpeed.SLOW.rate` bằng `0.7f` |
| TC-1 | Robolectric | `MediaPlayerEngineTest.slow_setsSpeedAndKeepsPitch_beforeStart`: ở 40 ms, chưa chuẩn bị xong, chuỗi lời gọi rỗng (không có cả `params`); ở 50 ms đúng bằng `["params 0.7 1.0", "start"]` |
| TC-1, tốc độ thường | Robolectric | `MediaPlayerEngineTest.normal_startsWithoutPlaybackParams`: đúng bằng `["start"]` |
| TC-4 | Unit test | `DefaultAudioPlayerTest.playAnother_releasesOldBeforeStartingNew`: `events` đúng bằng `["focus 0", "start a", "release a", "focus 1", "abandon 0", "start b"]`, quyền vẫn đang giữ |
| TC-4, phát lại cùng file | Unit test | `DefaultAudioPlayerTest.playSameFileAgain_startsFromBeginning`: hai lượt `start`, lượt đầu đã `release` |
| TC-4, sự kiện muộn | Unit test | `DefaultAudioPlayerTest.lateEndOfOldSound_isIgnored`: phát a, phát b, `end(0, Completed)` rồi `end(0, Failed)`: vẫn `Playing(b)`, b chưa `release`; đối chứng: `end(1, Completed)` thì `Completed(b)` |
| TC-4, mất quyền muộn | Unit test | `DefaultAudioPlayerTest.lateFocusLossOfOldSound_isIgnored`: phát a, phát b, `lose(0)`: vẫn `Playing(b)`; đối chứng: `lose(1)` thì `Idle` |
| TC-4, mất quyền muộn ở lớp Android | Robolectric | `AndroidAudioFocusTest.lateLossOfOldRequest_doesNotReachNewOne`: xin hai lần, trả lần đầu, gọi listener của lần đầu: không `onLost` nào chạy; đối chứng: listener của lần hai thì có |
| TC-4, màn đã rời | Unit test | `DefaultAudioPlayerTest.handleOfOldSound_doesNotStopNewOne`: phát a, phát b, dừng theo a: b vẫn phát, vẫn giữ quyền; đối chứng: dừng theo b thì `Idle`, đã `release`, đã trả quyền |
| Tay cầm của lượt đã hết | Unit test | `DefaultAudioPlayerTest.handleOfEndedSound_keepsCompleted`; `handleOfUnplayedSound_isHarmless`: tay cầm của lượt bị từ chối, lỗi mở file và gọi lúc ở nền đều không đổi trạng thái, không dừng lượt sau |
| TC-4, tiếng cũ đang chuẩn bị | Robolectric | `MediaPlayerEngineTest.releasedBeforePrepared_neverStarts`: giữ `onPreparedListener` của shadow, `release()`, gọi listener đó: không có lời gọi nào, không có `onEnd`; đối chứng trong test: lượt không `release` thì có `"start"` |
| TC-2, cuộc gọi, app khác | Unit test | `DefaultAudioPlayerTest.focusLost_stops`: `Idle`, đã `release`, đã trả quyền |
| TC-2, mất quyền | Robolectric | `AndroidAudioFocusTest.lossAndTransientLoss_callOnLost`: hai mã `LOSS`, `LOSS_TRANSIENT`, mỗi mã một lần xin mới; `gain_doesNotCallOnLost` |
| TC-2, app khác chỉ xin nhỏ tiếng | Robolectric | `AndroidAudioFocusTest.canDuck_keepsPlaying`: `LOSS_TRANSIENT_CAN_DUCK` thì `onLost` không chạy; rồi `LOSS_TRANSIENT` và `LOSS` trong cùng lượt thì `onLost` chạy đúng một lần |
| TC-2, cách xin quyền | Robolectric | `AndroidAudioFocusTest.request_asksForTransientSpeechFocus`: `focusGain`, `usage`, `contentType`, `willPauseWhenDucked()` là `false`, `acceptsDelayedFocusGain()` là `false`; `abandon_returnsSameRequest_andForgetsListener` |
| Bị từ chối quyền ở lớp Android | Robolectric | `AndroidAudioFocusTest.refused_returnsNull_andNeverCallsOnLost`: cả `AUDIOFOCUS_REQUEST_FAILED` và `AUDIOFOCUS_REQUEST_DELAYED` đều trả `null`; sau đó gọi listener với `LOSS` thì `onLost` không chạy; đối chứng: được cấp thì khác `null` |
| TC-2, vào nền | Unit test | `DefaultAudioPlayerTest.appToBackground_stops` |
| TC-2, nhận ra vào nền | Robolectric | `AndroidAppForegroundTest`: `lastActivityStopped_isBackground`; `activityShownBeforeRegistration_isFollowed` (dựng lớp sau khi activity đã hiện); `recreate_isNotBackground` (`controller.recreate()`, đối chứng: `pause().stop()` sau đó báo một lần); `secondActivityClosed_isNotBackground` (activity thứ hai hiện chồng, gốc nhận `resume()` rồi cái kia `stop()`); `comesBack_isForegroundAgain` |
| TC-3 | Unit test | `DefaultAudioPlayerTest.afterInterruption_nothingResumes`: mất quyền, rồi vào nền và quay lại: vẫn một lượt `start`, `Idle`; `play(a)` thì có lượt `start` thứ hai |
| Phát lúc ở nền | Unit test | `DefaultAudioPlayerTest.playInBackground_isRefused`: không có `start`, `Idle`, không giữ quyền; đối chứng: `comeBack()` rồi `play` thì phát |
| Không được cấp quyền | Unit test | `DefaultAudioPlayerTest.focusRefused_failsAsBusy`: `Failed(a, AUDIO_BUSY)`, không có `start`; được cấp lại thì phát |
| File hỏng, không mở được | Unit test | `DefaultAudioPlayerTest.engineThrows_failsAndNextFilePlays`: `Failed(a, UNPLAYABLE_FILE)`, đã trả quyền, `play(b)` phát được |
| TC-4, phát đè mà lượt mới bị từ chối | Unit test | `DefaultAudioPlayerTest.replacementRefused_freesOldSound`: phát a, `granted = false`, phát b: a đã `release`, `isHeld` là `false`, `Failed(b, AUDIO_BUSY)` |
| TC-4, phát đè mà file mới không mở được | Unit test | `DefaultAudioPlayerTest.replacementCannotOpen_freesOldSound`: phát a, `engine.error = IOException()`, phát b: a đã `release`, `isHeld` là `false`, `Failed(b, UNPLAYABLE_FILE)` |
| File hỏng, lỗi khi đọc | Unit test | `DefaultAudioPlayerTest.engineReportsFailure_failsAndFrees` |
| File hỏng | Robolectric | `MediaPlayerEngineTest.unknownFile_throwsIOExceptionAndReleases` (không khai `MediaInfo`, shadow ném `IllegalArgumentException`; so loại lỗi, trạng thái shadow là `END`); `missingFile_throwsIOExceptionAndReleases` (`addException` với `FileNotFoundException`); `playerCannotBeCreated_throwsIOException` (`newPlayer` ném `IllegalStateException`); `error_reportsFailureOnce` (`invokeErrorListener(1, -1007)`: đúng một `Failed("what=1 extra=-1007")`, không kèm `Completed`); `paramsRefused_reportsFailure` |
| Phát tới hết | Robolectric | `MediaPlayerEngineTest.completion_isReportedOnceAfterDuration`: ở 40 ms chưa có `"start"`, ở 950 ms chưa có sự kiện nào, ở 1950 ms có đúng một `Completed` |
| Loại tiếng | Robolectric | `MediaPlayerEngineTest.player_usesSpeechAttributes` |
| `stop()` | Unit test | `DefaultAudioPlayerTest.stop_freesAndReturnsToIdle`; `stopAfterCompletion_returnsToIdle` |
| Bị ngắt khi không phát | Unit test | `DefaultAudioPlayerTest.backgroundAfterCompletion_keepsCompleted` |
| Gọi lại từ nơi theo dõi | Unit test | `DefaultAudioPlayerTest.collectorPlaysNext_whenCompleted`: theo dõi `state` bằng `UnconfinedTestDispatcher`, thấy `Completed(a)` thì gọi `play(b)`: cuối cùng `Playing(b)`, b chưa `release`. `collectorStops_whenPlaying`: thấy `Playing` thì gọi `stop()`: `Idle`, a đã `release` |
| Log (ADR-0019) | Unit test | `DefaultAudioPlayerTest.openFailure_logsOnlyTheErrorType`: engine ném `FileNotFoundException("/x/w_nihao.mp3: open failed")`, rồi `IOException` có `cause` là `IllegalArgumentException`: message đúng bằng `Could not open the file: <tên loại lỗi>`, `error` của mục log là `null`. `logs_haveNoFileName`: phát, xong, lỗi, bị ngắt, bị từ chối, không mở được với file `w_nihao.mp3`; có mục `info` và `warn` thẻ `Audio`, không message nào chứa `nihao`, mọi `error` là `null` |
| TC-6 | Unit test | `FakeAudioPlayerTest`: `play_recordsCallsAndReportsPlaying`, `failure_failsPlay`, `completeAndInterrupt_changeState`, `fail_failsTheSoundBeingPlayed` (lỗi đến sau khi đã `Playing`), `completeWithoutSound_throws` (cả `interrupt` và `fail`), `handle_stopsItsOwnSoundOnly`, `stop_isCounted` |
| TC-7 | Kiểm tra thủ công (người: đối chiếu danh sách file) | Rà soát độc lập thấy `core/audio/` không có `AndroidManifest.xml` |
| TC-1, giọng khi nghe chậm | Kiểm tra thủ công (máy thật: khác, emulator không cho biết chất giọng) | Các bước A ở dưới |
| TC-2, TC-3, cuộc gọi và app khác | Kiểm tra thủ công (máy thật: khác, cần cuộc gọi và app nhạc thật) | Các bước B ở dưới |
| TC-2 khi bật TalkBack | Kiểm tra thủ công (máy thật: TalkBack) | Các bước C ở dưới |

**Ngoại lệ viết test trước:** `di/AudioModule.kt`, vì chưa code nào nhận `AudioPlayer` nên Hilt chưa dựng nó; lần chạy thử ở mục 4.1 kiểm phần nối này, và T-021 thiếu nối thì build hỏng. Ngoài ra không có.

**Kết quả mong đợi ở commit test:** mọi test đỏ ở câu khẳng định hay vì khung chưa tạo lượt phát nào (`starts[0]`, `players.single()`), không phải lỗi biên dịch. Test khẳng định "không xảy ra" có đối chứng ngay trong test nên cũng đỏ trên khung rỗng. Test nào xanh thì ghi tên và lý do vào nhật ký, và phải có đột biến ở bảng dưới làm nó đỏ.

**Các bước kiểm trên máy thật.** Ticket này chưa có màn nào phát tiếng, nên các bước A, B, C ghi ở mục "Cần người kiểm tra" của PR và làm trên bản staging đầu tiên có loa (sau T-021 và một dạng bài). Chúng không chặn duyệt plan hay merge. Giọng méo thì mở plan mới theo mục 3.4, điểm 2. Nên có hai máy khác hãng, một máy Android 8 tới 10 nếu có. Xem log: `adb logcat -v threadtime | grep ' VGL\.Audio'`.

A. Giọng:

1. Dùng file `.m4a` (AAC) của bài mẫu (T-005). Phát một từ có thanh 3 và một câu dài ở tốc độ thường, rồi nghe chậm. Giọng chậm đi rõ, cao độ như cũ, không rè hay lặp âm, vẫn phân biệt được bốn thanh.
2. Làm lại bước 1 với tai nghe Bluetooth. Không mất tiếng đầu câu, không mất đuôi từ.
3. Chạm loa liên tục mười lần, xen kẽ hai từ. Không có hai tiếng chồng nhau, app không dừng.

B. Cuộc gọi và app khác, dùng câu dài, nghe chậm:

1. Chuông bật tiếng, gọi vào máy khi tiếng đang phát. Tiếng dừng khi chuông reo; log có `Stopped: audio focus lost` hoặc `Stopped: app in background`. Từ chối cuộc gọi, quay lại: im lặng; chạm loa thì nghe từ đầu. Làm lại ở chế độ rung: lúc máy rung, hệ thống có thể không lấy quyền phát tiếng nên tiếng có thể phát tiếp, ghi lại máy làm thế nào; nhận cuộc gọi thì tiếng phải dừng.
2. Đang trong cuộc gọi thì mở app, chạm loa. Không có tiếng, log có `audio focus refused`, app không dừng.
3. Mở nhạc ở app khác, quay lại app, chạm loa. Nhạc tạm dừng, nghe rõ từ, xong thì nhạc phát tiếp.
4. Đang phát thì về màn hình chính, mở lại; rồi lặp lại với tắt màn hình. Tiếng dừng ngay, quay lại không tự phát.
5. Đang phát thì xoay máy. Tiếng không bị ngắt.
6. Đang phát thì có thông báo đến, có tiếng báo (ví dụ nhắn tin từ máy khác). Tiếng của bài phát hết câu, không nhỏ đi. Dừng giữa chừng mà log có `Stopped: audio focus lost` thì app gửi thông báo đã xin quyền thật, không phải xin nhỏ tiếng; ghi lại tên app.

C. TalkBack: bật TalkBack, chạm hai lần vào loa. Tiếng phát hết từ, không bị lời đọc của TalkBack cắt; ghi lại tiếng có nhỏ đi lúc TalkBack đọc không. Bị cắt mà log có `Stopped: audio focus lost` thì TalkBack trên máy đó xin quyền thật: ghi lại máy và bản TalkBack, mở ticket.

**Đột biến đối chứng**, sau commit code. Mỗi lần: sửa bằng công cụ sửa tệp, `git diff --stat -- <tệp>`, chạy `./gradlew :core:audio:testDebugUnitTest`, rồi `git checkout -- <tệp>`.

| Số | Tệp, chữ cũ | Chữ mới | Phải đỏ |
| --- | --- | --- | --- |
| 1 | `MediaPlayerEngine.kt`: `.setPitch(1f)` | `.setPitch(speed.rate)` | `slow_setsSpeedAndKeepsPitch_beforeStart` |
| 2 | `DefaultAudioPlayer.kt`, trong `onEnd`: `if (current !== turn) return` | bỏ dòng đó | `lateEndOfOldSound_isIgnored` |
| 3 | `MediaPlayerEngine.kt`: `if (!released) begin()` | `begin()` | `releasedBeforePrepared_neverStarts` |
| 4 | `MediaPlayerEngine.kt`: dòng `true` cuối listener lỗi | `false` | `error_reportsFailureOnce` |
| 5 | `AudioFocus.kt`: `if (!lost) return` | `if (!lost && focusChange != AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) return` | `canDuck_keepsPlaying` |
| 6 | `AppForeground.kt`: bỏ điều kiện `isChangingConfigurations` | | `recreate_isNotBackground` |
| 7 | `AppForeground.kt`: `onActivityResumed(activity: Activity) = show(activity)` | `onActivityResumed(activity: Activity) = Unit` | `secondActivityClosed_isNotBackground` |
| 8 | `DefaultAudioPlayer.kt`: `if (!foreground.isForeground) {` | `if (false) {` | `playInBackground_isRefused` |
| 9 | `DefaultAudioPlayer.kt`, đầu `play()`: `previous?.playback?.release()` | `previous?.free()` | `playAnother_releasesOldBeforeStartingNew` |
| 10 | `DefaultAudioPlayer.kt`, log không mở được file: `.javaClass.simpleName}")` | `.javaClass.simpleName}", error)` | `openFailure_logsOnlyTheErrorType`, `logs_haveNoFileName` |
| 11 | `DefaultAudioPlayer.kt`, trong `interrupt`: `if (current !== turn) return` | `if (current == null) return` | `lateFocusLossOfOldSound_isIgnored`, `handleOfOldSound_doesNotStopNewOne`, `handleOfUnplayedSound_isHarmless` |
| 12 | `MediaPlayerEngine.kt`: khối `if (speed != AudioSpeed.NORMAL) {...}` trong `begin()` | chuyển vào `prepare()`, ngay trước `player.prepareAsync()` | `slow_setsSpeedAndKeepsPitch_beforeStart`, `paramsRefused_reportsFailure` |
| 13 | `AudioFocus.kt`: `if (!granted) abandon()` | bỏ dòng đó | `refused_returnsNull_andNeverCallsOnLost` |
| 14 | `DefaultAudioPlayer.kt`, trong `play()`, sau khi xin quyền: `previous?.hold?.abandon()` | dời xuống sau khối `if (hold == null) {...}`, ngay trước `turn.hold = hold` | `replacementRefused_freesOldSound` |
| 15 | Như trên | dời xuống sau khối `try {...} catch {...}`, ngay trước `logger.info(TAG, "Playing, speed $speed")` | `replacementRefused_freesOldSound`, `replacementCannotOpen_freesOldSound`, `playAnother_releasesOldBeforeStartingNew` |

### 4.1. Chạy thử

- **Đã chạy thử:** rồi, ngày 2027-01-02, macOS, trên bản sao tạm của nhánh chính ở commit `4eb08be` (đã có T-001), không commit. Code và test ở mục 3.1 và mục 4 chạy đúng ngay lần đầu; chỉ sửa một chú thích (`SPEECH_ATTRIBUTES`) và cột "Phải đỏ" của đột biến 12.
- **Kết quả** của bản đầu, 52 test và 13 đột biến:

| Việc | Lệnh | Kết quả |
| --- | --- | --- |
| Test trên khung rỗng | `./gradlew :core:audio:testDebugUnitTest --continue` | Biên dịch được, cả 52 test đỏ, không test nào xanh: ở câu khẳng định, hay vì khung chưa tạo lượt phát (`starts[0]`, `players.single()`) hoặc chưa xin quyền (`lastAudioFocusRequest` là `null`, ở `lateLossOfOldRequest_doesNotReachNewOne` và `abandon_returnsSameRequest_andForgetsListener`) |
| Đủ code | `./gradlew :core:audio:testDebugUnitTest` | 52 test xanh. `RecordingMediaPlayer` dựng được trên Robolectric (`sdk=35`), không cần phương án dự phòng 1 |
| Độ ổn định | Như trên, thêm `--rerun`, ba lần liên tiếp | Ba lần đều 52 test xanh |
| Mười ba đột biến | Từng cái một, chạy trọn test của module | Cả 13 đỏ đúng test ở bảng, không test nào khác đỏ. Đột biến 12 làm đỏ thêm `paramsRefused_reportsFailure` (lỗi ném ngay trong `start()`), đã ghi vào bảng |
| Định dạng | `./gradlew :core:audio:ktlintCheck` | Qua |
| Hilt nối đủ | Tạm thêm `:core:audio` vào `app/build.gradle.kts`, tiêm `AudioPlayer` vào `MainActivity` và gọi `play(...).stop()`, rồi `:app:assembleStagingDebug`, `:app:assembleStagingRelease`; sau đó trả lại | Cả hai qua; bản release đã qua R8, không cần quy tắc giữ lớp. Chưa cài hai bản này lên máy |
| Cổng chất lượng | `scripts/check.sh` | Mã thoát 0, 2576 test JVM, 0 lỗi, không ảnh chuẩn nào đổi |

- **Chạy lại sau rà soát**, cùng ngày, cùng bản sao. Thêm ba test (`replacementRefused_freesOldSound`, `replacementCannotOpen_freesOldSound`, `fail_failsTheSoundBeingPlayed`), hàm `FakeAudioPlayer.fail`, đột biến 14 và 15, và sửa KDoc của `AudioPlayer.stop()`; code của `DefaultAudioPlayer` không đổi. Chỉ chạy các việc dưới đây; ba lần `--rerun`, hai bản app và `scripts/check.sh` ở bảng trên là của bản 52 test:

| Việc | Lệnh | Kết quả |
| --- | --- | --- |
| Đủ code | `./gradlew :core:audio:testDebugUnitTest`, rồi lần nữa với `--rerun` sau các đột biến | Cả hai lần 55 test xanh |
| Khung rỗng của `DefaultAudioPlayer` và `FakeAudioPlayer` | Như trên, thêm `--continue` | Mọi test của hai lớp đỏ, có cả ba test mới, ở câu khẳng định hay vì khung chưa tạo lượt phát |
| Mười lăm đột biến | Từng cái một, chạy trọn test của module | Cả 15 đỏ đúng test ở bảng, không test nào khác đỏ |
| Định dạng | `./gradlew :core:audio:ktlintCheck` | Qua |

- **Hai điều về audio focus mà mục 3.1 dựa vào.** `sources/android-36` của SDK chỉ có phần phía app, không có lớp của máy chủ hệ thống, nên đọc thêm mã biên dịch của `com.android.server.audio` trong `android-all` 15 và 16 mà Robolectric dùng:
  - Hệ thống không tự giảm âm lượng tiếng khai `CONTENT_TYPE_SPEECH`: **đúng**, ghi ở KDoc của `AudioFocusRequest`, mục "Pausing vs ducking". `PlaybackActivityMonitor.duckPlayers` bỏ qua tiếng nói và listener nhận `LOSS_TRANSIENT_CAN_DUCK`. **Ngoại lệ:** dịch vụ trợ năng xin với `setForceDucking(true)` thì tiếng nói cũng bị giảm, listener không được gọi. TalkBack có dùng cờ này không thì chưa biết, xem bước C.
  - Lượt xin mới của cùng app làm listener cũ nhận mất quyền: **đúng**. Mỗi listener là một khách riêng (`AudioManager` ghép `toString()` của listener vào mã khách); `FocusRequester` đổi lượt xin `GAIN_TRANSIENT` thành `LOSS_TRANSIENT` cho khách cũ và không bỏ qua khi cùng app.
  - **Chưa chắc:** Android 8 tới 14 và bản sửa riêng của hãng chưa đọc; các bước B và C trên máy thật kiểm phần này.
- **Đã kiểm bằng cách đọc**, ngày 2027-01-02:
  - `android.jar` của API 37: có các hàm `MediaPlayer`, `PlaybackParams`, `AudioFocusRequest.Builder` mà plan gọi; `MediaPlayer` không phải lớp `final`.
  - Mã nguồn `MediaPlayer` API 36: `setPlaybackParams` với tốc độ khác 0 trên máy phát đã chuẩn bị tương đương `start()`, và ném `IllegalStateException`, `IllegalArgumentException`.
  - `shadows-framework` 4.17: `ShadowMediaPlayer` không có `setPlaybackParams`, đặt nguồn lạ thì ném `IllegalArgumentException`, lỗi không được xử lý thì báo thêm một lần xong; `ShadowAudioManager` giữ `AudioFocusRequest` lần cuối và trả mã đặt trước.

**Chưa kiểm:** chưa phát tiếng thật nào, vì shadow của Robolectric không giải mã file. Giọng chậm, cuộc gọi, app khác và TalkBack do người làm trên bản staging đầu tiên có loa, không chặn duyệt (mục 8, câu 3).

## 5. Chấm rủi ro

**Điểm chặn bị chạm:** điểm 7, module core dùng chung. Mức Cao, không tính tổng.

| Tiêu chí | Điểm (0 đến 3) | Lý do |
| --- | --- | --- |
| A. Phạm vi thay đổi | 2 | Một module, toàn file mới, tạo giao diện công khai |
| B. Độ rõ của yêu cầu | 1 | Spec và ticket rõ; luật app khác xin nhỏ tiếng đã ghi vào KB-2; AI tự chốt việc phát lúc ở nền và lúc không được cấp quyền |
| C. Khả năng kiểm chứng tự động | 2 | Luật có test đủ, nhưng chất giọng và cuộc gọi chỉ kiểm chắc trên máy thật |
| D. Ảnh hưởng chéo | 1 | Không sửa file nào có sẵn; T-021 và mọi dạng bài sẽ dựa vào API này |
| E. Độ mới của kỹ thuật | 2 | `MediaPlayer`, `PlaybackParams` và audio focus lần đầu dùng trong dự án, nhưng phổ biến |
| **Tổng** | 8 | **Mức: Cao** (do điểm chặn) |

## 6. Ảnh hưởng chéo

- File hoặc thành phần dùng chung bị chạm: không có file sẵn có nào. Mọi file mới nằm trong `core/audio/src/`.
- Task khác có thể xung đột: không. T-003, T-004, T-005 và T-007 không chạm `core/audio/`.
- Đề xuất thứ tự chạy: sau T-001 (tạo module), trước T-021. Chạy song song được với T-002, T-003, T-007.
- Cho ticket sau:
  - **T-021:** gọi `play()` ở luồng chính; test dùng `FakeAudioPlayer`. Nút loa đang phát khi `state` là `Playing` với đúng file của nút. `AUDIO_BUSY` không phải lỗi tải, không hiện nút thử tải lại. Mốc "đã tự phát" do T-021 giữ: lượt tự phát bị từ chối lúc ở nền vẫn tính là đã phát, người học chạm loa để nghe. Giữ `AudioHandle` của lượt cuối; sang câu khác thì gọi `stop()` của nó.
  - **T-021, `state` là trạng thái, không phải sự kiện:** giá trị cuối còn lại sau khi màn đã rời, và hai lần lỗi liền nhau của cùng một file chỉ thấy một lần. Chỉ dùng nó để vẽ nút loa, không hiện thông báo một lần dựa vào nó.
  - **T-021, trình đọc màn hình:** mục tiêu là lời đọc không đè lên từ đang nghe lúc loa đổi sang đang phát, mà người học đưa con trỏ tới loa thì vẫn nghe được trạng thái của nó (T-009 và T-021 đòi điều này). Tiếng của bài không dừng khi TalkBack nói, và có thể nhỏ đi trong lúc đó. Plan T-021 chọn cách làm và kiểm trên máy thật.
  - **T-021, hàm dừng cho nơi gọi bên ngoài:** tay cầm nằm trong code của `:core:exercise`, nên T-021 mở một hàm dừng để T-015 và T-017 gọi được khi thoát bài.
  - **T-015, T-017:** gọi `AudioHandle.stop()`, qua hàm dừng nói trên, ngay ở hành động thoát hay sang màn kết quả, vì rời bài trong app không phải vào nền. `onCleared()` của ViewModel cũng gọi nó, chỉ làm lưới an toàn. Không gọi `AudioPlayer.stop()` ở `onCleared()`: lúc đó màn mới có thể đang phát tiếng của nó.
  - Không tiêm `AudioPlayer` từ `Application`, `Worker` hay `Service` (mục 3.1, bước 4).
  - **KB-26 (hội thoại dài):** plan của nó xét việc rút tai nghe lúc đang phát (`ACTION_AUDIO_BECOMING_NOISY`, không cần quyền nào), xem mục 8, câu 2. Chữ sáng dần theo tiếng cần vị trí phát và độ dài, API chưa có; thêm sau được mà không phá nơi gọi.
  - **KB-26 (nghe lại cả đoạn), và T-022 nếu đoạn thoại gồm nhiều file:** mỗi lượt xong là trả quyền phát tiếng rồi mới phát câu sau, nên nhạc của app khác có thể bật lên giữa hai câu. Luật xin trước, trả sau chỉ áp cho phát đè. Plan của hai việc đó xét cách giữ quyền qua cả đoạn.
  - **Lát 7 (ghi âm):** `AudioPlayer.stop()` trả quyền phát tiếng, nên nhạc của app khác đang tạm dừng có thể phát lại và lọt vào bản ghi. Bộ ghi âm tự xin quyền trước (dùng `AudioFocus` nội bộ của module), rồi mới gọi `AudioPlayer.stop()`, và giữ quyền tới khi ghi xong. API không phải đổi. Phát lại bản ghi bằng chính `play()`.
- `CLAUDE.md` chưa có `:core:audio` trong bảng module; theo câu trả lời ở plan T-001, không sửa trong ticket này. Lời giao của ticket sau nêu module mới.

## 7. Điều kiện dừng riêng

- Phải thêm quyền, thư viện hay sửa `core/audio/build.gradle.kts` mới chạy được.
- Cách dùng `PlaybackParams` hay quyền phát tiếng ở mục 3.1 không biên dịch được hay trái mã nguồn Android. Giọng trên máy thật không phải điều kiện dừng của task này (mục 3.4, điểm 2).

## 8. Câu hỏi cho người duyệt

AI trả lời cả ba câu ngày 2027-01-02, theo ADR-1008.

1. Tiếng thông báo, chỉ đường hay lời đọc của TalkBack chỉ xin app khác nhỏ tiếng. Có dừng tiếng của bài không? **Trả lời:** không dừng. Đã thêm câu này vào KB-2 của spec; KB-26 theo KB-2.
2. Rút tai nghe lúc đang phát thì tiếng chuyển ra loa ngoài. Có dừng không? **Trả lời:** không làm ở ticket này. Spec không nêu, và tiếng chỉ dài một hai giây. Ghi cho plan của hội thoại dài (KB-26) ở mục 6.
3. Ai nghe thử giọng chậm trước khi duyệt? **Trả lời:** không ai phải nghe trước; việc này không chặn duyệt. Bước A chuyển thành "Cần người kiểm tra" trên bản staging đầu tiên có loa. Giọng méo thì mở plan mới theo mục 3.4, điểm 2; API không đổi nên T-021 không phải làm lại.

## 9. Quyết định duyệt

- **Quyết định:** duyệt, 2027-01-02
- **Người duyệt:** AI theo ADR-1008
- **Ghi chú:** Rà soát độc lập của cả đợt ghi ở `docs/runs/RUN-20270102-02.md`, mục 1.

## 10. Nhật ký thực hiện

### RUN-20270102-02, phiên bản plan 1

- **Kết quả:** đã merge (12f4d10)
- **Nhánh, PR:** `claude/T-006-core-audio`, PR #14
- **Đã làm:** module phát tiếng, hai tốc độ; 15 file mới
- **Test viết trước:** 55 test ở 433299d, 55 đỏ đúng lý do. Code ở 0cf533e không sửa test
- **Rà soát độc lập:** 0 chặn, 0 nên sửa, 4 ghi chú
- **Kết quả CI:** xanh ngay vòng đầu; trên máy `scripts/check.sh` qua, 2668 test, 108 ảnh không đổi; 15/15 đột biến đỏ. Không build release vì `:app` chưa phụ thuộc module này
- **Lệch so với plan:** Không có
- **Việc còn lại:** nhánh `if (!released)` ở `MediaPlayerEngine.kt:40,42` và log lúc app ở nền chưa có test; `FakeAudioPlayer` không mô phỏng `play()` bị từ chối ở nền, T-021 cân nhắc
- **Cần người xem:** bước A, B, C trên máy thật (giọng chậm, cuộc gọi đến, rung) ở mô tả PR #14, làm khi có bản staging có loa
