package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.api.AttemptResult
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Duration

/** The calls of the fake server, each can fail on its own. */
enum class FakeCall { LOAD_PATH, LOAD_LESSON, SUBMIT }

sealed interface FakeFailure {
    /** No connection or a timeout: also told to `NetworkFailureReporter` (ADR-1001, section 7). */
    data object Network : FakeFailure

    /** The server answered with an error. Never told to `NetworkFailureReporter`. */
    data class Server(val code: String? = null) : FakeFailure
}

/** How the fake server behaves. A test may change it at any time, from any thread. */
class FakeConditions(delay: Duration = Duration.ZERO) {
    /** Time before every answer, failures too. */
    @Volatile
    var delay: Duration = delay

    private val failures = ConcurrentHashMap<FakeCall, PlannedFailure>()
    private val refusals = ConcurrentHashMap<Pair<String, Int>, String>()
    private val withholdsResult = AtomicBoolean()

    /**
     * Every [call] fails until [recover]. By default the server does nothing for a failed call. With [afterWork] it does
     * the work and only its answer is lost: results sent again with the same ids are then duplicates.
     */
    fun fail(call: FakeCall, failure: FakeFailure, afterWork: Boolean = false) {
        failures[call] = PlannedFailure(failure, afterWork)
    }

    fun recover(call: FakeCall) {
        failures.remove(call)
    }

    /** From now on, new answers to [exerciseId] are refused for good; by default only the first try. */
    fun reject(exerciseId: String, tryNumber: Int = 1, errorCode: String = UNKNOWN_EXERCISE) {
        refusals[exerciseId to tryNumber] = errorCode
    }

    /**
     * The next submission the server handles is recorded but gets no `lessonResult`, as if the server had not received
     * the whole session yet. The one after it gets the result. For a session without a result so far: the contract never
     * takes a result back.
     */
    fun withholdNextResult() {
        withholdsResult.set(true)
    }

    internal fun failureOf(call: FakeCall): PlannedFailure? = failures[call]

    internal fun refusalOf(result: AttemptResult): String? = refusals[result.exerciseId to result.tryNumber]

    /** True once for each [withholdNextResult]. */
    internal fun takeWithheldResult(): Boolean = withholdsResult.getAndSet(false)
}

internal data class PlannedFailure(val failure: FakeFailure, val afterWork: Boolean)

/** Error code of the contract, section 5. */
internal const val UNKNOWN_EXERCISE = "unknown_exercise"
