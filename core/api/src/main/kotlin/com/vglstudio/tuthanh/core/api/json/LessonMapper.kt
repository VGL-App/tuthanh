package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.API_LOG_TAG
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.Lesson
import com.vglstudio.tuthanh.core.api.LessonSection
import com.vglstudio.tuthanh.core.api.OmitReason
import com.vglstudio.tuthanh.core.api.SectionFeedback
import com.vglstudio.tuthanh.core.api.SinoVietnamese
import com.vglstudio.tuthanh.core.api.SkippedExercise
import com.vglstudio.tuthanh.core.api.Syllable
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/** Logs ids and types only, never an exception: messages of the JSON library quote the content (ADR-1001). */
internal class LessonMapper(
    private val json: Json,
    private val logger: AppLogger,
    private val supportedTypes: Set<String>,
) {
    fun map(dto: LessonDto): Lesson {
        val words = readWords(dto.words)
        val exerciseMapper = ExerciseMapper(json, words)
        val placedIds = dto.sections.flatMap { it.exerciseIds }.toSet()
        val kept = mutableMapOf<String, Exercise>()
        val skipped = mutableListOf<SkippedExercise>()
        val seenIds = mutableSetOf<String>()
        dto.exercises.forEach { element ->
            val writtenId = element.text("id")
            val type = element.text("type")
            val id = writtenId?.takeIf { seenIds.add(it) }
            try {
                val exercise = readExercise(element, exerciseMapper)
                // No usable id, or in no section: there is no place to show it.
                require(id != null && id in placedIds) { "misplaced question" }
                kept[id] = exercise
            } catch (e: UnsupportedContentException) {
                skipped += skip(id, type, OmitReason.UNSUPPORTED_TYPE, writtenId)
            } catch (e: IllegalArgumentException) {
                skipped += skip(id, type, OmitReason.INVALID_CONTENT, writtenId, missingFields(e))
            }
        }
        // A section may name a question that is not in the answer: the learner loses it like a broken one.
        (placedIds - seenIds).forEach { id ->
            skipped += skip(id.takeIf { it.isNotBlank() }, type = null, OmitReason.INVALID_CONTENT, id)
        }
        require(kept.isNotEmpty() || skipped.isNotEmpty()) { "no question" }
        return Lesson(
            id = dto.lessonId,
            version = dto.version,
            title = dto.title,
            hskLevel = dto.hskLevel,
            passScore = dto.passScore,
            newWordIds = dto.newWordIds.filter { it in words },
            words = words,
            sections = readSections(dto.sections, kept),
            skipped = skipped,
        )
    }

    /** The type is read before the rest: a question of an unknown type may have any other shape. */
    private fun readExercise(element: JsonElement, exerciseMapper: ExerciseMapper): Exercise {
        val type = element.text("type").required()
        if (type !in supportedTypes || type !in ExerciseMapper.READABLE_TYPES) throw UnsupportedContentException()
        return exerciseMapper.map(type, element)
    }

    /** [writtenId] is the id in the answer, logged also when it is not usable. */
    private fun skip(
        id: String?,
        type: String?,
        reason: OmitReason,
        writtenId: String?,
        details: String = "",
    ): SkippedExercise {
        val question = "id=${writtenId.forLog()} type=${type.forLog()}"
        logger.warn(API_LOG_TAG, "skipped question: $question reason=${reason.code}$details")
        return SkippedExercise(id, type, reason, ExerciseTypes.isScored(type))
    }

    /** A question named twice is shown once. Ids of skipped questions are simply not found. */
    private fun readSections(sections: List<SectionDto>, kept: Map<String, Exercise>): List<LessonSection> {
        val used = mutableSetOf<String>()
        return sections.map { section ->
            LessonSection(
                id = section.id,
                feedback = SectionFeedback.entries.withCode(section.feedback) { it.code },
                exercises = section.exerciseIds.filter { used.add(it) }.mapNotNull { kept[it] },
            )
        }
    }

    /** A broken word is left out like a missing one: questions asking about it are then skipped. */
    private fun readWords(elements: List<JsonElement>): Map<String, Word> {
        val words = linkedMapOf<String, Word>()
        elements.forEach { element ->
            try {
                val word = readWord(json.decodeFromJsonElement(WordDto.serializer(), element))
                if (word.id !in words) words[word.id] = word
            } catch (e: IllegalArgumentException) {
                logger.warn(API_LOG_TAG, "dropped word: id=${element.text("id").forLog()}${missingFields(e)}")
            }
        }
        return words
    }

    private fun readWord(dto: WordDto): Word = Word(
        id = dto.id.required(),
        hanzi = dto.hanzi.required(),
        syllables = readSyllables(dto.syllables),
        meaning = dto.meaning.required(),
        sinoVietnamese = dto.sinoVietnamese?.let { SinoVietnamese(it.reading, it.note, it.sameMeaning) },
        audio = audioOfWord(dto),
        hskLevel = dto.hskLevel,
    )

    /** A wrong tone would teach a wrong reading, so the whole word is dropped (lesson contract, section 2). */
    private fun readSyllables(dtos: List<SyllableDto>): List<Syllable> {
        require(dtos.isNotEmpty()) { "no syllable" }
        return dtos.map { dto ->
            require(dto.tone in 1..5) { "tone out of range" }
            Syllable(dto.hanzi.required(), dto.pinyin.required(), dto.initialSound, dto.finalSound, dto.tone)
        }
    }

    /** A bad path only removes the file here; [ExerciseMapper] skips the questions that need it. */
    private fun audioOfWord(dto: WordDto): AssetPath? = try {
        dto.audio?.let { AssetPath(it) }
    } catch (e: IllegalArgumentException) {
        logger.warn(API_LOG_TAG, "dropped audio with a bad path: word=${dto.id.forLog()}")
        null
    }
}
