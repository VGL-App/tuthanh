package com.vglstudio.tuthanh.core.api.json

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/** Words and exercises stay raw, so each is decoded on its own and a broken one does not break the lesson. */
@Serializable
internal data class LessonDto(
    val lessonId: String,
    val version: Int,
    val title: String,
    val hskLevel: Int,
    val passScore: Double,
    val newWordIds: List<String> = emptyList(),
    val words: List<JsonElement>,
    val sections: List<SectionDto>,
    val exercises: List<JsonElement>,
)

@Serializable
internal data class SectionDto(val id: String, val feedback: String, val exerciseIds: List<String>)

@Serializable
internal data class WordDto(
    val id: String,
    val hanzi: String,
    val syllables: List<SyllableDto>,
    val meaning: String,
    val sinoVietnamese: SinoVietnameseDto? = null,
    val audio: String? = null,
    val hskLevel: Int,
)

@Serializable
internal data class SyllableDto(
    val hanzi: String,
    val pinyin: String,
    @SerialName("initial") val initialSound: String? = null,
    @SerialName("final") val finalSound: String? = null,
    val tone: Int,
)

@Serializable
internal data class SinoVietnameseDto(val reading: String, val note: String? = null, val sameMeaning: Boolean)

/** [prompt] stays raw until the kind of question is known. */
@Serializable
internal data class ExerciseDto(
    val id: String,
    val type: String,
    val wordIds: List<String>,
    val prompt: JsonElement? = null,
    val payload: JsonObject,
    val explanation: String? = null,
)

@Serializable
internal data class PromptDto(val hanzi: String? = null, val audio: String? = null, val text: String? = null)

@Serializable
internal data class IntroPayloadDto(val blocks: List<JsonElement>)

@Serializable
internal data class WordBlockDto(val wordId: String, val image: String? = null)

@Serializable
internal data class SentenceBlockDto(val tokens: List<TokenDto>, val meaning: String, val audio: String)

@Serializable
internal data class TokenDto(val text: String, val wordId: String? = null)

@Serializable
internal data class ChooseMeaningPayloadDto(val options: List<OptionDto>, val answer: List<String>)

@Serializable
internal data class OptionDto(
    val id: String,
    val text: String? = null,
    val hanzi: String? = null,
    val pinyin: String? = null,
    val whyWrong: String? = null,
)

@Serializable
internal data class TrueFalsePayloadDto(
    val context: ContextDto? = null,
    val statement: StatementDto,
    val answer: Boolean,
)

@Serializable
internal data class ContextDto(val audio: String? = null, val lines: List<LineDto> = emptyList())

@Serializable
internal data class LineDto(val speaker: String? = null, val tokens: List<TokenDto>, val meaning: String? = null)

@Serializable
internal data class StatementDto(val text: String? = null, val tokens: List<TokenDto>? = null)
