package com.vglstudio.tuthanh.core.api

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertTrue

/** JSON copied from docs/research/lesson-contract.md, and helpers to change one part of it. */
internal object ContractSamples {
    val LESSON = text("lesson.json")
    val PATH = text("path.json")
    val RECEIPT = text("receipt.json")
    val CARDS_AND_TRUE_FALSE: List<JsonObject> = questions("intro-and-true-false.json")
    val CHOOSE_MEANING: List<JsonObject> = questions("choose-meaning.json")

    val ALL_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

    /** Every word used by the sample questions. */
    val WORDS: List<JsonObject> = listOf(
        "w_dongxi" to "东西",
        "w_zhe" to "这",
        "w_shi" to "是",
        "w_shenme" to "什么",
        "w_ni" to "你",
        "w_wo" to "我",
        "w_ma" to "吗",
        "w_laoshi" to "老师",
        "w_xuesheng" to "学生",
        "w_shu" to "书",
    ).map { (id, hanzi) -> word(id, hanzi) }

    fun word(id: String, hanzi: String, audio: String = "audio/$id.a1b2c3d4.mp3", tone: Int = 1): JsonObject = parse(
        """
        {"id": "$id", "hanzi": "$hanzi", "meaning": "nghĩa", "audio": "$audio", "hskLevel": 1,
         "syllables": [{"hanzi": "$hanzi", "pinyin": "a", "tone": $tone}], "sinoVietnamese": null}
        """,
    )

    /** A lesson with [questions] in one section. */
    fun lesson(questions: List<JsonElement>, words: List<JsonElement> = WORDS, placed: List<String>? = null): String {
        val ids = placed ?: questions.mapNotNull { ((it as? JsonObject)?.get("id") as? JsonPrimitive)?.content }
        val section = parse("""{"id": "learn", "feedback": "immediate"}""")
            .with("exerciseIds", JsonArray(ids.distinct().map { JsonPrimitive(it) }))
        return parse("""{"lessonId": "l1", "version": 1, "title": "Bài", "hskLevel": 1, "passScore": 80}""")
            .with("words", JsonArray(words))
            .with("sections", JsonArray(listOf(section)))
            .with("exercises", JsonArray(questions))
            .toString()
    }

    fun parse(text: String): JsonObject = Json.parseToJsonElement(text).jsonObject

    private fun questions(name: String) = Json.parseToJsonElement(text(name)).jsonArray.map { it.jsonObject }

    private fun text(name: String): String =
        requireNotNull(ContractSamples::class.java.getResource("/contract/$name")) { name }.readText()
}

internal fun JsonObject.with(key: String, value: JsonElement): JsonObject = JsonObject(this + (key to value))

internal fun JsonObject.with(key: String, value: String): JsonObject = with(key, JsonPrimitive(value))

internal fun JsonObject.without(key: String): JsonObject = JsonObject(this - key)

/** Changes the object at [key]. */
internal fun JsonObject.change(key: String, change: (JsonObject) -> JsonObject): JsonObject =
    with(key, change(getValue(key).jsonObject))

internal fun <T> ApiResult<T>.value(): T {
    assertTrue("expected a readable answer, got $this", this is ApiResult.Success)
    return (this as ApiResult.Success).value
}
