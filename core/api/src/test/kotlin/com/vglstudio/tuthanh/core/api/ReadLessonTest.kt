package com.vglstudio.tuthanh.core.api

import com.vglstudio.tuthanh.core.api.ContractSamples.ALL_TYPES
import com.vglstudio.tuthanh.core.api.ContractSamples.CARDS_AND_TRUE_FALSE
import com.vglstudio.tuthanh.core.api.ContractSamples.CHOOSE_MEANING
import com.vglstudio.tuthanh.core.api.ContractSamples.LESSON
import com.vglstudio.tuthanh.core.api.ContractSamples.WORDS
import com.vglstudio.tuthanh.core.api.ContractSamples.lesson
import com.vglstudio.tuthanh.core.api.ContractSamples.parse
import com.vglstudio.tuthanh.core.api.ContractSamples.word
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.logging.LogEntry
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadLessonTest {
    private val logger = RecordingAppLogger()
    private val reader = ContractReader(logger)

    private val dongxi = CHOOSE_MEANING[0]
    private val shu = CHOOSE_MEANING[2]
    private val trueFalse = CARDS_AND_TRUE_FALSE[2]

    private fun read(vararg questions: JsonElement, words: List<JsonObject> = WORDS): Lesson =
        reader.readLesson(lesson(questions.toList(), words), ALL_TYPES).value()

    private fun Lesson.ids() = exercises.map { it.id }

    /** [broken] sits between two good questions, which must stay. */
    private fun assertSkipped(name: String, broken: JsonElement, reason: OmitReason, words: List<JsonObject> = WORDS) {
        val lesson = read(dongxi, broken, shu, words = words)
        assertEquals(name, listOf("e06", "e16"), lesson.ids())
        assertEquals(name, listOf(reason), lesson.skipped.map { it.reason })
    }

    @Test
    fun contractLesson_isRead() {
        val lesson = reader.readLesson(LESSON, ALL_TYPES).value()
        assertEquals("hsk1-u01-l01", lesson.id)
        assertEquals(3, lesson.version)
        assertEquals("Xin chào", lesson.title)
        assertEquals(1, lesson.hskLevel)
        assertEquals(80.0, lesson.passScore, 0.0)
        assertEquals(listOf("w_nihao"), lesson.newWordIds)
        val audio = AssetPath("audio/w_nihao.a1b2c3d4.mp3")
        val nihao = Word(
            id = "w_nihao",
            hanzi = "你好",
            syllables = listOf(Syllable("你", "nǐ", "n", "i", 3), Syllable("好", "hǎo", "h", "ao", 3)),
            meaning = "xin chào",
            sinoVietnamese = SinoVietnamese("nhĩ hảo", "Tiếng Việt không dùng từ này để chào.", sameMeaning = false),
            audio = audio,
            hskLevel = 1,
        )
        assertEquals(mapOf("w_nihao" to nihao), lesson.words)
        val question = ChooseMeaningExercise(
            id = "e01",
            wordIds = listOf("w_nihao"),
            explanation = "你 là bạn, 好 là tốt.",
            prompt = MeaningPrompt.Listen(audio, "你好"),
            options = listOf(
                MeaningOption("a", OptionLabel.Meaning("xin chào"), whyWrong = null),
                MeaningOption("b", OptionLabel.Meaning("tạm biệt"), "Tạm biệt là 再见."),
                MeaningOption("c", OptionLabel.Meaning("cảm ơn"), "Cảm ơn là 谢谢."),
            ),
            answerId = "a",
        )
        assertEquals(listOf(LessonSection("learn", SectionFeedback.IMMEDIATE, listOf(question))), lesson.sections)
        assertEquals(emptyList<SkippedExercise>(), lesson.skipped)
        assertEquals(emptyList<LogEntry>(), logger.entries)
    }

    @Test
    fun contractCardsAndTrueFalse_areRead() {
        val lesson = read(*CARDS_AND_TRUE_FALSE.toTypedArray())
        assertEquals(listOf("e01", "e03", "e09"), lesson.ids())
        assertEquals(emptyList<SkippedExercise>(), lesson.skipped)

        val card = lesson.exercises[0] as IntroExercise
        val image = AssetPath("images/w_dongxi.b2c3d4e5.webp")
        assertEquals(listOf(IntroBlock.WordCard(lesson.words.getValue("w_dongxi"), image)), card.blocks)
        assertFalse(card.isScored)

        val sentence = lesson.exercises[1] as IntroExercise
        val tokens = listOf(
            SentenceToken("这", "w_zhe"),
            SentenceToken("是", "w_shi"),
            SentenceToken("什么", "w_shenme"),
            SentenceToken("？", wordId = null),
        )
        val audio = AssetPath("audio/s_zheshishenme.c3d4e5f6.mp3")
        assertEquals(listOf(IntroBlock.SentenceCard(tokens, "Đây là cái gì?", audio)), sentence.blocks)

        val question = lesson.exercises[2] as TrueFalseExercise
        val context = requireNotNull(question.context)
        assertEquals(AssetPath("audio/d_nishilaoshima.d4e5f6a7.mp3"), context.audio)
        assertEquals(listOf("A", "B"), context.lines.map { it.speaker })
        assertEquals(listOf("Bạn là giáo viên à?", "Tôi là học sinh."), context.lines.map { it.meaning })
        assertEquals(listOf("我", "是", "学生", "。"), context.lines[1].tokens.map { it.text })
        assertEquals(Statement.Vietnamese("B là giáo viên."), question.statement)
        assertFalse(question.answer)
        assertTrue(question.isScored)
    }

    @Test
    fun cardAndTrueFalse_optionalParts() {
        val wordBlock = parse("""{"kind": "word", "wordId": "w_dongxi", "image": null}""")
        val card = CARDS_AND_TRUE_FALSE[0].change("payload") { it.with("blocks", JsonArray(listOf(wordBlock))) }
        val chinese = parse("""{"tokens": [{"text": "书", "wordId": "w_shu"}, {"text": "。"}]}""")
        val question = trueFalse.with("wordIds", strings())
            .change("payload") { it.with("context", JsonNull).with("statement", chinese) }
        val sentence = CARDS_AND_TRUE_FALSE[1].with("wordIds", strings())
        val lesson = read(card, sentence, question)
        assertEquals(listOf("e01", "e03", "e09"), lesson.ids())
        val readCard = (lesson.exercises[0] as IntroExercise).blocks.single() as IntroBlock.WordCard
        assertNull(readCard.image)
        assertEquals(emptyList<String>(), lesson.exercises[1].wordIds)
        val readQuestion = lesson.exercises[2] as TrueFalseExercise
        assertEquals(emptyList<String>(), readQuestion.wordIds)
        assertNull(readQuestion.context)
        val tokens = listOf(SentenceToken("书", "w_shu"), SentenceToken("。", wordId = null))
        assertEquals(Statement.Chinese(tokens), readQuestion.statement)
    }

    @Test
    fun contractChooseMeaning_readsThreePromptModes() {
        val lesson = read(*CHOOSE_MEANING.toTypedArray())
        assertEquals(listOf("e06", "e15", "e16"), lesson.ids())
        val questions = lesson.exercises.map { it as ChooseMeaningExercise }
        assertEquals(MeaningPrompt.Hanzi("东西", AssetPath("audio/w_dongxi.e5f6a7b8.mp3")), questions[0].prompt)
        assertEquals(OptionLabel.Meaning("đồ vật"), questions[0].options[0].label)
        assertEquals(MeaningPrompt.Listen(AssetPath("audio/w_laoshi.f6a7b8c9.mp3"), "老师"), questions[1].prompt)
        assertEquals(MeaningPrompt.Text("sách"), questions[2].prompt)
        assertEquals(OptionLabel.Hanzi("书", "shū"), questions[2].options[0].label)
    }

    @Test
    fun unknownType_dropsOnlyThatQuestion() {
        // The rest of the question has a shape this app cannot decode: it is still unsupported, not broken.
        val unknown = parse("""{"id": "x1", "type": "odd_one_out", "prompt": [1, 2], "wordIds": "none"}""")
        val lesson = read(dongxi, unknown, shu)
        assertEquals(listOf("e06", "e16"), lesson.ids())
        val expected = SkippedExercise("x1", "odd_one_out", OmitReason.UNSUPPORTED_TYPE, scored = true)
        assertEquals(listOf(expected), lesson.skipped)
        // A speaking question of a later version does not count for the score.
        val speaking = parse("""{"id": "x2", "type": "read_aloud", "payload": {}}""")
        assertEquals(listOf(false), read(dongxi, speaking).skipped.map { it.scored })
    }

    @Test
    fun unknownPromptModeOrBlockKind_isUnsupported() {
        // In each case the rest of the question is also unreadable: the unknown mode or kind comes first.
        val picture = CHOOSE_MEANING[1].change("payload") { it.with("promptMode", "picture") }
        val grammar = JsonArray(listOf(parse("""{"kind": "grammar", "rule": 1}""")))
        val card = CARDS_AND_TRUE_FALSE[0].change("payload") { it.with("blocks", grammar) }
        val newer = mapOf(
            "mode" to picture,
            "mode, other options" to picture.change("payload") { it.with("options", "a") },
            "mode, other prompt" to picture.with("prompt", JsonArray(listOf(JsonPrimitive(1)))),
            "mode, no word ids" to picture.without("wordIds"),
            "mode, unknown word" to picture.with("wordIds", strings("w_none")),
            "kind" to card,
            "kind, unknown word" to card.with("wordIds", strings("w_none")),
        )
        newer.forEach { (name, element) -> assertSkipped(name, element, OmitReason.UNSUPPORTED_TYPE) }
        val silent = WORDS.filterNot { it["id"] == JsonPrimitive("w_laoshi") } + word("w_laoshi", "老师").without("audio")
        assertSkipped("mode, word without audio", picture, OmitReason.UNSUPPORTED_TYPE, silent)
    }

    @Test
    fun brokenQuestion_dropsOnlyThatQuestion() {
        val question = CHOOSE_MEANING[1]
        val textQuestion = shu.with("id", "x16")
        val broken = mapOf(
            "no type" to question.without("type"),
            "no payload" to question.without("payload"),
            "no prompt" to question.without("prompt"),
            "no prompt text" to question.change("prompt") { it.without("hanzi") },
            "blank prompt text" to question.change("prompt") { it.with("hanzi", " ") },
            "listen without audio" to question.change("prompt") { it.without("audio") },
            "text without text" to textQuestion.change("prompt") { it.without("text") },
            "option without pinyin" to textQuestion.changeOption(1) { it.without("pinyin") },
            "two options with one id" to question.changeOption(1) { it.with("id", "a") },
            "no word ids" to question.without("wordIds"),
            "empty word ids" to question.with("wordIds", strings()),
            "true or false without word ids" to trueFalse.without("wordIds"),
            "card without word ids" to CARDS_AND_TRUE_FALSE[0].without("wordIds"),
            "no prompt mode" to question.change("payload") { it.without("promptMode") },
            "answer not an option" to question.change("payload") { it.with("answer", strings("z")) },
            "no answer" to question.change("payload") { it.with("answer", strings()) },
            "two answers" to question.change("payload") { it.with("answer", strings("a", "b")) },
            "options of a wrong type" to question.change("payload") { it.with("options", "a") },
            "unknown asked word" to question.with("wordIds", strings("w_none")),
            "statement without text" to trueFalse.change("payload") { it.with("statement", JsonObject(emptyMap())) },
            "card without block" to CARDS_AND_TRUE_FALSE[0].change("payload") { it.with("blocks", strings()) },
        )
        broken.forEach { (name, element) -> assertSkipped(name, element, OmitReason.INVALID_CONTENT) }
        assertSkipped("null question", JsonNull, OmitReason.INVALID_CONTENT)
        // Control: the same question unchanged is kept.
        assertEquals(listOf("e06", "e15", "e16"), read(dongxi, question, shu).ids())
    }

    @Test
    fun badPathInQuestion_dropsThatQuestion() {
        val sentence = CARDS_AND_TRUE_FALSE[1]
        val block = (sentence.getValue("payload") as JsonObject).getValue("blocks") as JsonArray
        val badSentence = (block.single() as JsonObject).with("audio", BAD_PATH)
        val wordCard = CARDS_AND_TRUE_FALSE[0]
        val badImage = parse("""{"kind": "word", "wordId": "w_dongxi", "image": "$BAD_PATH"}""")
        val broken = mapOf(
            "prompt audio" to CHOOSE_MEANING[1].change("prompt") { it.with("audio", BAD_PATH) },
            "sentence audio" to sentence.change("payload") { it.with("blocks", JsonArray(listOf(badSentence))) },
            "card image" to wordCard.change("payload") { it.with("blocks", JsonArray(listOf(badImage))) },
            "dialogue audio" to trueFalse.change("payload") { payload ->
                payload.change("context") { it.with("audio", BAD_PATH) }
            },
        )
        broken.forEach { (name, element) -> assertSkipped(name, element, OmitReason.INVALID_CONTENT) }
    }

    @Test
    fun badPathOfAskedWord_dropsQuestionsAskingIt() {
        val words = WORDS.filterNot { it["id"] == JsonPrimitive("w_shu") } + word("w_shu", "书", BAD_PATH)
        val lesson = read(dongxi, shu, words = words)
        assertEquals(listOf("e06"), lesson.ids())
        val expected = SkippedExercise("e16", "choose_meaning", OmitReason.INVALID_CONTENT, scored = true)
        assertEquals(listOf(expected), lesson.skipped)
    }

    @Test
    fun askedWordWithoutAudio_dropsQuestionsAskingIt() {
        val others = WORDS.filterNot { it["id"] == JsonPrimitive("w_laoshi") }
        val laoshi = word("w_laoshi", "老师")
        val question = CHOOSE_MEANING[1]
        assertSkipped("no audio", question, OmitReason.INVALID_CONTENT, others + laoshi.without("audio"))
        assertSkipped("audio null", question, OmitReason.INVALID_CONTENT, others + laoshi.with("audio", JsonNull))
    }

    @Test
    fun brokenWord_isDroppedAndLoggedById() {
        fun wordsWithBroken(id: String) = WORDS.map { if (it["id"] == JsonPrimitive(id)) it.without("meaning") else it }

        // Only looked up: the question stays, and the word becomes plain text.
        val lesson = read(trueFalse, words = wordsWithBroken("w_ma"))
        assertEquals(listOf("e09"), lesson.ids())
        assertNull(lesson.words["w_ma"])
        val tokens = (lesson.exercises.single() as TrueFalseExercise).context!!.lines[0].tokens
        assertEquals(SentenceToken("吗", wordId = null), tokens[3])
        val message = "dropped word: id=w_ma missing=meaning"
        assertEquals(listOf(LogEntry(LogLevel.WARN, "api", message)), logger.entries)
        // Asked about: the question goes with it.
        assertSkipped("asked word", CHOOSE_MEANING[1], OmitReason.INVALID_CONTENT, wordsWithBroken("w_laoshi"))
    }

    @Test
    fun toneOutsideContract_dropsTheWord() {
        fun syllables(vararg items: String) = JsonArray(items.map { parse(it) })

        fun wordsWith(id: String, syllables: JsonArray) =
            WORDS.map { if (it["id"] == JsonPrimitive(id)) it.with("syllables", syllables) else it }

        fun syllable(tone: Int) = """{"hanzi": "吗", "pinyin": "ma", "tone": $tone}"""

        fun readWith(syllables: JsonArray, ownLogger: RecordingAppLogger): Lesson {
            val text = lesson(listOf(trueFalse), wordsWith("w_ma", syllables))
            return ContractReader(ownLogger).readLesson(text, ALL_TYPES).value()
        }

        fun Lesson.maToken() = (exercises.single() as TrueFalseExercise).context!!.lines[0].tokens[3]

        val broken = mapOf(
            "tone 0" to syllables(syllable(0)),
            "tone 6" to syllables(syllable(6)),
            "tone -1" to syllables(syllable(-1)),
            "second tone 6" to syllables(syllable(1), syllable(6)),
            "no syllable" to syllables(),
            "blank pinyin" to syllables("""{"hanzi": "吗", "pinyin": " ", "tone": 1}"""),
            "blank hanzi" to syllables("""{"hanzi": " ", "pinyin": "ma", "tone": 1}"""),
        )
        broken.forEach { (name, syllables) ->
            val ownLogger = RecordingAppLogger()
            val lesson = readWith(syllables, ownLogger)
            assertEquals(name, listOf("e09"), lesson.ids())
            assertEquals(name, emptyList<SkippedExercise>(), lesson.skipped)
            assertNull(name, lesson.words["w_ma"])
            assertEquals(name, SentenceToken("吗", wordId = null), lesson.maToken())
            val warning = LogEntry(LogLevel.WARN, "api", "dropped word: id=w_ma", error = null)
            assertEquals(name, listOf(warning), ownLogger.entries)
        }
        // Asked about: the question goes with the word.
        val badLaoshi = wordsWith("w_laoshi", syllables(syllable(0)))
        assertSkipped("asked word", CHOOSE_MEANING[1], OmitReason.INVALID_CONTENT, badLaoshi)
        // Control: every tone of the contract is kept.
        (1..5).forEach { tone ->
            val ownLogger = RecordingAppLogger()
            val lesson = readWith(syllables(syllable(tone)), ownLogger)
            assertEquals(listOf(tone), lesson.words["w_ma"]?.syllables?.map { it.tone })
            assertEquals("w_ma", lesson.maToken().wordId)
            assertEquals(emptyList<LogEntry>(), ownLogger.entries)
        }
    }

    @Test
    fun badPathOfLookedUpWord_keepsQuestion() {
        // w_ma is in the dialogue of the question, but the question does not ask about it.
        val words = WORDS.filterNot { it["id"] == JsonPrimitive("w_ma") } + word("w_ma", "吗", BAD_PATH)
        val lesson = read(trueFalse, words = words)
        assertEquals(listOf("e09"), lesson.ids())
        assertEquals(emptyList<SkippedExercise>(), lesson.skipped)
        val word = lesson.words["w_ma"]
        assertNotNull("the word can still be looked up", word)
        assertEquals("吗", word?.hanzi)
        assertNull(word?.audio)
        assertNotNull("other words keep their audio", lesson.words["w_wo"]?.audio)
        val exercise = lesson.exercises.single() as TrueFalseExercise
        assertTrue(exercise.context!!.lines[0].tokens.any { it.wordId == "w_ma" })
    }

    @Test
    fun unknownFields_areIgnored() {
        val later = parse("""{"a": [1]}""")
        fun JsonObject.withLater() = with("later", later)

        fun JsonObject.changeEach(key: String, change: (JsonObject) -> JsonObject) =
            with(key, JsonArray(getValue(key).jsonArray.map { change(it.jsonObject) }))

        val extended = parse(LESSON).withLater()
            .changeEach("words") { it.withLater() }
            .changeEach("sections") { it.withLater() }
            .changeEach("exercises") { question ->
                question.withLater()
                    .change("prompt") { it.withLater() }
                    .change("payload") { payload -> payload.withLater().changeEach("options") { it.withLater() } }
            }
        val expected = reader.readLesson(LESSON, ALL_TYPES).value()
        assertEquals(expected, reader.readLesson(extended.toString(), ALL_TYPES).value())
    }

    @Test
    fun questionWithoutUsableId_isSkippedWithoutId() {
        val lesson = read(dongxi, CHOOSE_MEANING[1].without("id"), shu.with("id", "e06"))
        assertEquals(listOf("e06"), lesson.ids())
        val first = lesson.exercises.single() as ChooseMeaningExercise
        assertTrue("the first question with the id stays", first.prompt is MeaningPrompt.Hanzi)
        val expected = SkippedExercise(null, "choose_meaning", OmitReason.INVALID_CONTENT, scored = true)
        assertEquals(listOf(expected, expected), lesson.skipped)
    }

    @Test
    fun questionInNoSection_isInvalid() {
        val text = lesson(listOf(dongxi, shu), placed = listOf("e06"))
        val lesson = reader.readLesson(text, ALL_TYPES).value()
        assertEquals(listOf("e06"), lesson.ids())
        val expected = SkippedExercise("e16", "choose_meaning", OmitReason.INVALID_CONTENT, scored = true)
        assertEquals(listOf(expected), lesson.skipped)
    }

    @Test
    fun idWithoutQuestion_isInvalid() {
        val text = lesson(listOf(dongxi), placed = listOf("e99", "e06", " "))
        val lesson = reader.readLesson(text, ALL_TYPES).value()
        assertEquals(listOf("e06"), lesson.ids())
        val expected = listOf(
            SkippedExercise("e99", null, OmitReason.INVALID_CONTENT, scored = true),
            SkippedExercise(null, null, OmitReason.INVALID_CONTENT, scored = true),
        )
        assertEquals(expected, lesson.skipped)
        val message = "skipped question: id=e99 type=null reason=invalid_content"
        assertEquals(LogEntry(LogLevel.WARN, "api", message), logger.entries.first())
    }

    @Test
    fun noQuestionLeft_isStillSuccess() {
        val lesson = read(parse("""{"id": "x1", "type": "odd_one_out"}"""))
        assertEquals(emptyList<Exercise>(), lesson.exercises)
        assertEquals(listOf("x1"), lesson.skipped.map { it.id })
    }

    @Test
    fun lessonWithoutAnyQuestion_isInvalid() {
        // Control: the same lesson with a question is read.
        assertEquals(listOf("e06"), read(dongxi).ids())
        val result = reader.readLesson(lesson(emptyList()), ALL_TYPES)
        assertEquals(ApiResult.Failure(ApiError.InvalidResponse), result)
    }

    @Test
    fun typeOutsideSupportedTypes_isUnsupported() {
        val onlyMeaning = reader.readLesson(lesson(listOf(dongxi, trueFalse)), setOf("choose_meaning")).value()
        assertEquals(listOf("e06"), onlyMeaning.ids())
        val skippedTrueFalse = SkippedExercise("e09", "true_false", OmitReason.UNSUPPORTED_TYPE, scored = true)
        assertEquals(listOf(skippedTrueFalse), onlyMeaning.skipped)
        // A type the caller can show but the reader cannot read yet.
        val pairs = parse("""{"id": "x1", "type": "match_pairs", "wordIds": [], "payload": {"pairs": []}}""")
        val types = setOf("choose_meaning", "match_pairs")
        val withPairs = reader.readLesson(lesson(listOf(dongxi, trueFalse, pairs)), types).value()
        assertEquals(listOf("e06"), withPairs.ids())
        val skippedPairs = SkippedExercise("x1", "match_pairs", OmitReason.UNSUPPORTED_TYPE, scored = true)
        assertEquals(listOf(skippedTrueFalse, skippedPairs), withPairs.skipped)
    }

    @Test
    fun skippedQuestion_logsIdAndTypeOnly() {
        read(dongxi, CHOOSE_MEANING[1].change("payload") { it.without("promptMode") })
        val message = "skipped question: id=e15 type=choose_meaning reason=invalid_content"
        assertEquals(listOf(LogEntry(LogLevel.WARN, "api", message, error = null)), logger.entries)

        val longId = "0123456789".repeat(20)
        read(dongxi, CHOOSE_MEANING[1].with("id", longId).without("wordIds"))
        val longMessage = "skipped question: id=${longId.take(64)} type=choose_meaning reason=invalid_content " +
            "missing=wordIds"
        assertEquals(LogEntry(LogLevel.WARN, "api", longMessage, error = null), logger.entries.last())
        assertEquals(2, logger.entries.size)
    }

    @Test
    fun everyFeedbackCode_isRead() {
        val codes = mapOf("immediate" to SectionFeedback.IMMEDIATE, "on_submit" to SectionFeedback.ON_SUBMIT)
        assertEquals(SectionFeedback.entries, codes.values.toList())
        codes.forEach { (code, feedback) ->
            val lesson = reader.readLesson(lessonWithFeedback(code), ALL_TYPES).value()
            assertEquals(code, feedback, lesson.sections.single().feedback)
        }
    }

    @Test
    fun unreadableLesson_isInvalidAndLogsNoContent() {
        // Control: the unchanged lesson is read.
        reader.readLesson(LESSON, ALL_TYPES).value()
        assertEquals(emptyList<LogEntry>(), logger.entries)
        val unreadable = listOf(parse(LESSON).without("sections").toString(), "{", lessonWithFeedback("later"))
        unreadable.forEach { text ->
            assertEquals(ApiResult.Failure(ApiError.InvalidResponse), reader.readLesson(text, ALL_TYPES))
        }
        val messages = listOf(
            "unreadable answer: lesson missing=sections",
            "unreadable answer: lesson",
            "unreadable answer: lesson",
        )
        assertEquals(messages.map { LogEntry(LogLevel.ERROR, "api", it, error = null) }, logger.entries)
    }

    private fun lessonWithFeedback(code: String): String {
        val lesson = parse(LESSON)
        val section = lesson.getValue("sections").jsonArray.single().jsonObject.with("feedback", code)
        return lesson.with("sections", JsonArray(listOf(section))).toString()
    }

    private fun strings(vararg values: String) = JsonArray(values.map { JsonPrimitive(it) })

    private fun JsonObject.changeOption(index: Int, change: (JsonObject) -> JsonObject) = change("payload") { payload ->
        val options = payload.getValue("options").jsonArray.map { it.jsonObject }
        val changed = options.mapIndexed { i, option -> if (i == index) change(option) else option }
        payload.with("options", JsonArray(changed))
    }

    private companion object {
        /** The hash has 7 digits, `AssetPath` needs 8. */
        const val BAD_PATH = "audio/x.a1b2c3d.mp3"
    }
}
