package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.api.ContractSamples.RECEIPT
import com.vglstudio.tuthanh.core.api.ContractSamples.parse
import com.vglstudio.tuthanh.core.logging.LogEntry
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.time.LocalDate
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ReadReceiptTest {
    private val logger = RecordingAppLogger()
    private val reader = ContractReader(logger)
    private val sample = parse(RECEIPT)

    private fun read(receipt: JsonObject): SubmissionReceipt = reader.readReceipt(receipt.toString()).value()

    private fun JsonObject.changeResult(change: (JsonObject) -> JsonObject) = change("lessonResult", change)

    private fun assertInvalid(name: String, receipt: JsonObject) =
        assertEquals(name, ApiResult.Failure(ApiError.InvalidResponse), reader.readReceipt(receipt.toString()))

    @Test
    fun contractReceipt_isRead() {
        val receipt = read(sample)
        assertEquals("5b0b7c0e-31c5-4f0b-8f0e-6a2f6f1f8a20", receipt.sessionId)
        val attemptIds = listOf(
            "7f7c1f3a-0b7a-4a0c-8a2e-2f1d7c9b1e44",
            "b1d2c3e4-5f60-4a7b-8c9d-0e1f2a3b4c5d",
            "c2e3d4f5-6071-4b8c-9dae-1f203b4c5d6e",
            "d3f4e5a6-7182-4c9d-8ebf-203a4c5d6e7f",
            "e4a5f6b7-8293-4dae-9fc0-314b5d6e7f80",
            "f5b6a7c8-93a4-4ebf-a0d1-425c6e7f8091",
            "a6c7b8d9-a4b5-4fc0-b1e2-536d7f8091a2",
        )
        assertEquals(attemptIds.map { AttemptReceipt(it, AttemptStatus.Recorded) }, receipt.attempts)
        val expected = LessonResult(
            score = 80.0,
            passed = true,
            nextLesson = NextLesson("hsk1-u02-l04", "Người Trung Quốc", Access.FREE, lockReason = null),
            streak = Streak(
                days = 6,
                increased = true,
                studiedDatesThisWeek = listOf(
                    LocalDate.of(2026, 12, 28),
                    LocalDate.of(2026, 12, 29),
                    LocalDate.of(2026, 12, 30),
                    LocalDate.of(2026, 12, 31),
                    LocalDate.of(2027, 1, 1),
                ),
            ),
            minutesToday = 12,
            dailyGoalMinutes = 10,
            dueWordCount = 12,
        )
        assertEquals(expected, receipt.lessonResult)
        assertEquals(emptyList<LogEntry>(), logger.entries)
    }

    @Test
    fun everyStatus_isRead() {
        val attempts = JsonArray(
            listOf(
                parse("""{"attemptId": "a1", "status": "recorded"}"""),
                parse("""{"attemptId": "a2", "status": "duplicate"}"""),
                parse("""{"attemptId": "a3", "status": "rejected", "errorCode": "unknown_exercise"}"""),
                parse("""{"attemptId": "a4", "status": "rejected"}"""),
            ),
        )
        val expected = listOf(
            AttemptReceipt("a1", AttemptStatus.Recorded),
            AttemptReceipt("a2", AttemptStatus.Duplicate),
            AttemptReceipt("a3", AttemptStatus.Rejected("unknown_exercise")),
            AttemptReceipt("a4", AttemptStatus.Rejected(null)),
        )
        assertEquals(expected, read(sample.with("attempts", attempts)).attempts)
    }

    @Test
    fun unknownStatus_leavesAttemptOut() {
        val attempts = JsonArray(
            listOf(
                parse("""{"attemptId": "a1", "status": "queued"}"""),
                parse("""{"attemptId": "a2"}"""),
                parse("""{"attemptId": "a3", "status": "recorded"}"""),
            ),
        )
        val receipt = read(sample.with("attempts", attempts))
        assertEquals(listOf(AttemptReceipt("a3", AttemptStatus.Recorded)), receipt.attempts)
        assertEquals(80.0, receipt.lessonResult?.score)
        val warning = LogEntry(LogLevel.WARN, "api", "attempt without a known status")
        assertEquals(listOf(warning, warning), logger.entries)
    }

    @Test
    fun lessonResultNull_isRead() {
        val receipt = read(sample.with("lessonResult", JsonNull))
        assertNull(receipt.lessonResult)
        assertEquals(7, receipt.attempts.size)
    }

    @Test
    fun scoreNull_keepsPassed() {
        listOf(true, false).forEach { passed ->
            val receipt = sample.changeResult { it.with("score", JsonNull).with("passed", JsonPrimitive(passed)) }
            val result = read(receipt).lessonResult
            assertNotNull("passed $passed", result)
            assertNull("passed $passed", result?.score)
            assertEquals(passed, result?.passed)
        }
    }

    @Test
    fun nextLesson_nullOrLocked() {
        val last = read(sample.changeResult { it.with("nextLesson", JsonNull) }).lessonResult
        assertNotNull(last)
        assertNull(last?.nextLesson)
        val locked = sample.changeResult { result ->
            result.change("nextLesson") { it.with("access", "premium").with("lockReason", "premium") }
        }
        val next = read(locked).lessonResult?.nextLesson
        assertEquals(Access.PREMIUM, next?.access)
        assertEquals(LockReason.PREMIUM, next?.lockReason)
    }

    @Test
    fun missingNullableField_isInvalid() {
        // Control: the same answer with every field is read.
        read(sample)
        assertInvalid("lessonResult", sample.without("lessonResult"))
        assertInvalid("score", sample.changeResult { it.without("score") })
        assertInvalid("nextLesson", sample.changeResult { it.without("nextLesson") })
        val noReason = sample.changeResult { result -> result.change("nextLesson") { it.without("lockReason") } }
        assertInvalid("nextLesson.lockReason", noReason)
    }

    @Test
    fun badDate_isInvalid() {
        fun withDate(date: String) = sample.changeResult { result ->
            result.change("streak") { it.with("studiedDatesThisWeek", JsonArray(listOf(JsonPrimitive(date)))) }
        }
        // Control: a good date at the same place is read.
        val streak = read(withDate("2027-01-02")).lessonResult?.streak
        assertEquals(listOf(LocalDate.of(2027, 1, 2)), streak?.studiedDatesThisWeek)
        assertInvalid("date", withDate("hôm qua"))
    }
}
