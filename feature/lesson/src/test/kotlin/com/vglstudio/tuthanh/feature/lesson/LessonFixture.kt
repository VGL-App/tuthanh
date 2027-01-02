package com.vglstudio.tuthanh.feature.lesson

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.vglstudio.tuthanh.core.analytics.Analytics
import com.vglstudio.tuthanh.core.analytics.AnalyticsEvent
import com.vglstudio.tuthanh.core.api.Access
import com.vglstudio.tuthanh.core.api.ApiError
import com.vglstudio.tuthanh.core.api.ApiResult
import com.vglstudio.tuthanh.core.api.AttemptReceipt
import com.vglstudio.tuthanh.core.api.AttemptStatus
import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonRepository
import com.vglstudio.tuthanh.core.api.LessonResult
import com.vglstudio.tuthanh.core.api.LessonResultSender
import com.vglstudio.tuthanh.core.api.LessonSection
import com.vglstudio.tuthanh.core.api.LessonSubmission
import com.vglstudio.tuthanh.core.api.LockReason
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.NextLesson
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SectionFeedback
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Streak
import com.vglstudio.tuthanh.core.api.SubmissionReceipt
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.api.fake.BundledAssetSource
import com.vglstudio.tuthanh.core.api.fake.FakeRemoteAssets
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import com.vglstudio.tuthanh.core.assets.RemoteAssets
import com.vglstudio.tuthanh.core.audio.FakeAudioPlayer
import com.vglstudio.tuthanh.core.exercise.pinyin.PinyinPreference
import com.vglstudio.tuthanh.core.exercise.question.ExerciseType
import com.vglstudio.tuthanh.core.exercise.question.ExerciseTypeRegistry
import com.vglstudio.tuthanh.core.exercise.question.Question
import com.vglstudio.tuthanh.core.exercise.question.QuestionAction
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import com.vglstudio.tuthanh.core.network.NetworkStatus
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher

internal const val LESSON = "hsk1-u02-l03"
internal const val TITLE = "Đây là sách"

/** Packed with the fake server, so [FakeRemoteAssets] finds them. */
internal val SHU = AssetPath("audio/v1/w_shu.m4a")
internal val DONGXI = AssetPath("audio/v1/w_dongxi.m4a")

internal fun word(id: String, audio: AssetPath? = SHU) =
    Word(id, hanzi = "书", syllables = emptyList(), meaning = "sách", sinoVietnamese = null, audio, hskLevel = 1)

internal fun card(id: String, audio: AssetPath = SHU) = IntroExercise(
    id = id,
    wordIds = listOf("w_shu"),
    explanation = null,
    blocks = listOf(IntroBlock.WordCard(word("w_shu", audio), image = null)),
)

/** The right option is `a`. With [sound], the question cannot be answered without that file. */
internal fun choose(id: String, sound: AssetPath? = null) = ChooseMeaningExercise(
    id = id,
    wordIds = listOf("w_shu"),
    explanation = null,
    prompt = if (sound == null) MeaningPrompt.Text("sách") else MeaningPrompt.Listen(sound, hanzi = "书"),
    options = listOf("a", "b", "c").map { MeaningOption(it, OptionLabel.Meaning("nghĩa $it"), whyWrong = null) },
    answerId = "a",
)

internal fun lessonOf(vararg exercises: Exercise, skipped: List<SkippedExercise> = emptyList()) = Lesson(
    id = LESSON,
    version = 3,
    title = TITLE,
    hskLevel = 1,
    passScore = 80.0,
    newWordIds = listOf("w_shu", "w_ren"),
    words = listOf("w_ren", "w_wo", "w_shu").associateWith { word(it) },
    sections = listOf(LessonSection("learn", SectionFeedback.IMMEDIATE, exercises.toList())),
    skipped = skipped,
)

internal fun skipped(id: String, reason: OmitReason) = SkippedExercise(id, type = null, reason, scored = true)

internal val NEXT = NextLesson("hsk1-u02-l04", "Người Trung Quốc", Access.FREE, lockReason = null)
internal val NEXT_LOCKED = NEXT.copy(lockReason = LockReason.PREMIUM)

internal fun result(score: Double?, passed: Boolean, next: NextLesson? = NEXT) = LessonResult(
    score = score,
    passed = passed,
    nextLesson = next,
    streak = Streak(days = 1, increased = true, studiedDatesThisWeek = emptyList()),
    minutesToday = 5,
    dailyGoalMinutes = 10,
    dueWordCount = 0,
)

/** Answers when the test says so. */
internal class ControlledLessonRepository : LessonRepository {
    val loads = mutableListOf<Pair<String, Set<String>>>()
    val submissions = mutableListOf<LessonSubmission>()
    private var loading = CompletableDeferred<ApiResult<Lesson>>()
    private var submitting = CompletableDeferred<ApiResult<SubmissionReceipt>>()

    override suspend fun loadLesson(lessonId: String, supportedTypes: Set<String>): ApiResult<Lesson> {
        loads += lessonId to supportedTypes
        return CompletableDeferred<ApiResult<Lesson>>().also { loading = it }.await()
    }

    override suspend fun submit(submission: LessonSubmission): ApiResult<SubmissionReceipt> {
        submissions += submission
        return CompletableDeferred<ApiResult<SubmissionReceipt>>().also { submitting = it }.await()
    }

    fun give(lesson: Lesson) = check(loading.complete(ApiResult.Success(lesson))) { "No load is waiting" }

    fun failLoad(error: ApiError) = check(loading.complete(ApiResult.Failure(error))) { "No load is waiting" }

    fun record(result: LessonResult?) {
        val submission = submissions.last()
        val attempts = submission.results.map { AttemptReceipt(it.attemptId, AttemptStatus.Recorded) }
        val receipt = SubmissionReceipt(submission.sessionId, attempts, result)
        check(submitting.complete(ApiResult.Success(receipt))) { "No submission is waiting" }
    }

    fun failSubmit() = check(submitting.complete(ApiResult.Failure(ApiError.Server()))) { "No submission is waiting" }
}

internal class FakeNetworkStatus : NetworkStatus {
    override val dialogShown = MutableStateFlow(false)
    override val recovered = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    fun comeBack() {
        dialogShown.value = false
        check(recovered.tryEmit(Unit)) { "Nobody took the event" }
    }
}

/** [saved] is null while the device has not answered yet. */
internal class FakePinyinPreference(saved: Boolean? = true) : PinyinPreference {
    val saved = MutableStateFlow(saved)
    override val shown: Flow<Boolean> = this.saved.filterNotNull()

    override suspend fun setShown(shown: Boolean) {
        saved.value = shown
    }
}

internal class RecordingAnalytics : Analytics {
    val events = mutableListOf<AnalyticsEvent>()

    override fun log(event: AnalyticsEvent) {
        events += event
    }
}

/** Counts what is asked for, and keeps every answer back while [gate] is set. */
internal class WatchedAssets(private val assets: RemoteAssets) : RemoteAssets {
    val asked = mutableListOf<AssetPath>()
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun load(path: AssetPath): AssetResult {
        asked += path
        gate?.await()
        return assets.load(path)
    }
}

private class NoLook(override val type: String) : ExerciseType<Exercise> {
    @Composable
    override fun Content(question: Question<Exercise>) = Unit
}

/** A lesson screen without its looks: everything around one [LessonViewModel]. */
@OptIn(ExperimentalCoroutinesApi::class)
internal class LessonHost(folder: File, repository: LessonRepository? = null, pinyinSaved: Boolean? = true) {
    val server = ControlledLessonRepository()
    val network = FakeNetworkStatus()
    val bundled = BundledAssetSource(folder, {}, UnconfinedTestDispatcher())
    val assets = WatchedAssets(FakeRemoteAssets(bundled))
    val player = FakeAudioPlayer()
    val pinyin = FakePinyinPreference(pinyinSaved)
    val analytics = RecordingAnalytics()
    val logger = RecordingAppLogger()

    /** Lessons told as recorded, as the learning path will hear it. */
    val recorded = mutableListOf<String>()

    private val lessons = repository ?: server
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val sender = LessonResultSender(lessons, logger, appScope)
    private val store = ViewModelStore()

    val viewModel = LessonViewModel(
        savedState = SavedStateHandle(mapOf("lessonId" to LESSON, "title" to "Title of the path")),
        exerciseTypes = ExerciseTypeRegistry(setOf(NoLook(ExerciseTypes.INTRO), NoLook(ExerciseTypes.CHOOSE_MEANING))),
        repository = lessons,
        sender = sender,
        assets = assets,
        player = player,
        pinyin = pinyin,
        network = network,
        analytics = analytics,
        logger = logger,
    )

    val state: LessonUiState get() = viewModel.uiState.value
    val learning: LessonUiState.Learning
        get() = state as? LessonUiState.Learning ?: throw AssertionError("not learning: $state")
    val finished: LessonUiState.Finished
        get() = state as? LessonUiState.Finished ?: throw AssertionError("not finished: $state")
    val askedId: String get() = learning.question.exercise.id
    val closed: Boolean get() = viewModel.closed.value
    val events: List<AnalyticsEvent> get() = analytics.events

    init {
        store.put("lesson", viewModel)
        appScope.launch { sender.recorded.collect { recorded += it } }
    }

    /** The screen is gone for good, as after navigating away. */
    fun clear() = store.clear()

    fun check(vararg answer: String) = viewModel.onQuestionAction(QuestionAction.Check(askedId, answer.toList()))

    fun next() = viewModel.onQuestionAction(QuestionAction.Next(askedId))

    fun retry() = viewModel.onQuestionAction(QuestionAction.Retry(askedId))

    fun skip() = viewModel.onQuestionAction(QuestionAction.Skip(askedId))

    fun answerAndNext(vararg answer: String) {
        check(*answer)
        next()
    }

    /** Wrong twice, so the question is over. */
    fun failAndNext() {
        check("b")
        retry()
        answerAndNext("b")
    }
}

internal fun started() = AnalyticsEvent("lesson_started", mapOf("lesson_id" to LESSON))

internal fun exited(index: Int) =
    AnalyticsEvent("lesson_exited", mapOf("lesson_id" to LESSON, "exercise_index" to "$index"))

internal fun completed(passed: Boolean, score: Int?) = AnalyticsEvent(
    "lesson_completed",
    listOfNotNull(
        "lesson_id" to LESSON,
        "passed" to "$passed",
        score?.let { "score" to "$it" },
        "speaking_skipped" to "0",
    ).toMap(),
)
