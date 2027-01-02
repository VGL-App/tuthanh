package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.ChooseMeaningExercise
import com.vglstudio.tuthanh.core.api.DialogueLine
import com.vglstudio.tuthanh.core.api.Exercise
import com.vglstudio.tuthanh.core.api.ExerciseTypes
import com.vglstudio.tuthanh.core.api.IntroBlock
import com.vglstudio.tuthanh.core.api.IntroExercise
import com.vglstudio.tuthanh.core.api.MeaningOption
import com.vglstudio.tuthanh.core.api.MeaningPrompt
import com.vglstudio.tuthanh.core.api.OptionLabel
import com.vglstudio.tuthanh.core.api.SentenceToken
import com.vglstudio.tuthanh.core.api.Statement
import com.vglstudio.tuthanh.core.api.TrueFalseContext
import com.vglstudio.tuthanh.core.api.TrueFalseExercise
import com.vglstudio.tuthanh.core.api.Word
import com.vglstudio.tuthanh.core.assets.AssetPath
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Reads one question. Throws [UnsupportedContentException] for content of a newer app, [IllegalArgumentException]
 * for broken content, also from `AssetPath` for a path of a bad form.
 */
internal class ExerciseMapper(private val json: Json, private val words: Map<String, Word>) {
    fun map(type: String, element: JsonElement): Exercise {
        checkKnown(type, (element as? JsonObject)?.get("payload") as? JsonObject)
        val dto = json.decodeFromJsonElement(ExerciseDto.serializer(), element)
        dto.wordIds.forEach { askedWord(it) }
        return when (type) {
            ExerciseTypes.INTRO -> intro(dto)
            ExerciseTypes.CHOOSE_MEANING -> chooseMeaning(dto)
            ExerciseTypes.TRUE_FALSE -> trueFalse(dto)
            else -> throw UnsupportedContentException()
        }
    }

    /**
     * Comes before anything that can fail: the rest of a question made for a newer app may have any shape. A missing
     * mode or kind is broken content, found later.
     */
    private fun checkKnown(type: String, payload: JsonObject?) {
        val isKnown = when (type) {
            ExerciseTypes.CHOOSE_MEANING -> payload?.text("promptMode").let { it == null || it in PROMPT_MODES }

            ExerciseTypes.INTRO -> (payload?.get("blocks") as? JsonArray).orEmpty()
                .mapNotNull { it.text("kind") }
                .all { it in BLOCK_KINDS }

            else -> true
        }
        if (!isKnown) throw UnsupportedContentException()
    }

    /** A word the question asks about must be complete, with a usable audio file (ADR-1001, section 6). */
    private fun askedWord(id: String): Word {
        val word = requireNotNull(words[id]) { "unknown word" }
        requireNotNull(word.audio) { "word without audio" }
        return word
    }

    private fun intro(dto: ExerciseDto): IntroExercise {
        val payload = json.decodeFromJsonElement(IntroPayloadDto.serializer(), dto.payload)
        require(payload.blocks.isNotEmpty()) { "no block" }
        return IntroExercise(dto.id, dto.wordIds, dto.explanation, payload.blocks.map { introBlock(it) })
    }

    private fun introBlock(element: JsonElement): IntroBlock = when (element.text("kind").required()) {
        KIND_WORD -> {
            val block = json.decodeFromJsonElement(WordBlockDto.serializer(), element)
            IntroBlock.WordCard(askedWord(block.wordId), block.image?.let { AssetPath(it) })
        }

        KIND_SENTENCE -> {
            val block = json.decodeFromJsonElement(SentenceBlockDto.serializer(), element)
            IntroBlock.SentenceCard(tokens(block.tokens), block.meaning.required(), AssetPath(block.audio))
        }

        else -> throw UnsupportedContentException()
    }

    /** It always asks about a word: for the mode `text`, the audio comes from that word. */
    private fun chooseMeaning(dto: ExerciseDto): ChooseMeaningExercise {
        val mode = dto.payload.text("promptMode").required()
        require(dto.wordIds.isNotEmpty()) { "no word" }
        val rawPrompt = requireNotNull(dto.prompt) { "no prompt" }
        val prompt = json.decodeFromJsonElement(PromptDto.serializer(), rawPrompt)
        val payload = json.decodeFromJsonElement(ChooseMeaningPayloadDto.serializer(), dto.payload)
        val options = payload.options.map { option ->
            val label = if (mode == MODE_TEXT) {
                OptionLabel.Hanzi(option.hanzi.required(), option.pinyin.required())
            } else {
                OptionLabel.Meaning(option.text.required())
            }
            MeaningOption(option.id.required(), label, option.whyWrong)
        }
        val optionIds = options.map { it.id }
        require(options.size >= 2 && optionIds.toSet().size == options.size) { "bad options" }
        val answerId = requireNotNull(payload.answer.singleOrNull()) { "not one answer" }
        require(answerId in optionIds) { "answer is not an option" }
        return ChooseMeaningExercise(
            id = dto.id,
            wordIds = dto.wordIds,
            explanation = dto.explanation,
            prompt = meaningPrompt(mode, prompt),
            options = options,
            answerId = answerId,
        )
    }

    private fun meaningPrompt(mode: String, prompt: PromptDto): MeaningPrompt = when (mode) {
        MODE_HANZI -> MeaningPrompt.Hanzi(prompt.hanzi.required(), AssetPath(prompt.audio.required()))
        MODE_LISTEN -> MeaningPrompt.Listen(AssetPath(prompt.audio.required()), prompt.hanzi.required())
        else -> MeaningPrompt.Text(prompt.text.required())
    }

    private fun trueFalse(dto: ExerciseDto): TrueFalseExercise {
        val payload = json.decodeFromJsonElement(TrueFalsePayloadDto.serializer(), dto.payload)
        return TrueFalseExercise(
            id = dto.id,
            wordIds = dto.wordIds,
            explanation = dto.explanation,
            context = payload.context?.let { trueFalseContext(it) },
            statement = statement(payload.statement),
            answer = payload.answer,
        )
    }

    private fun trueFalseContext(dto: ContextDto): TrueFalseContext {
        require(dto.audio != null || dto.lines.isNotEmpty()) { "empty context" }
        val lines = dto.lines.map { DialogueLine(it.speaker, tokens(it.tokens), it.meaning) }
        return TrueFalseContext(dto.audio?.let { AssetPath(it) }, lines)
    }

    private fun statement(dto: StatementDto): Statement = if (dto.tokens != null) {
        Statement.Chinese(tokens(dto.tokens))
    } else {
        Statement.Vietnamese(dto.text.required())
    }

    /** A word that is only looked up may be missing: the token is then plain text. */
    private fun tokens(dtos: List<TokenDto>): List<SentenceToken> {
        require(dtos.isNotEmpty()) { "no token" }
        return dtos.map { token -> SentenceToken(token.text.required(), token.wordId?.takeIf { it in words }) }
    }

    companion object {
        val READABLE_TYPES = setOf(ExerciseTypes.INTRO, ExerciseTypes.CHOOSE_MEANING, ExerciseTypes.TRUE_FALSE)

        private const val MODE_HANZI = "hanzi"
        private const val MODE_LISTEN = "listen"
        private const val MODE_TEXT = "text"
        private val PROMPT_MODES = setOf(MODE_HANZI, MODE_LISTEN, MODE_TEXT)

        private const val KIND_WORD = "word"
        private const val KIND_SENTENCE = "sentence"
        private val BLOCK_KINDS = setOf(KIND_WORD, KIND_SENTENCE)
    }
}
