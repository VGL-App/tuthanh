package com.vglstudio.tuthanh.core.exercise.question

import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.intl.LocaleList
import org.junit.Assert.assertEquals
import org.junit.Test

class ChineseInTextTest {
    private val style = SpanStyle(localeList = LocaleList("zh-Hans"))

    private fun chineseIn(text: String): List<String> {
        val marked = markChinese(text, style)
        assertEquals("text is kept", text, marked.text)
        return marked.spanStyles.map { text.substring(it.start, it.end) }
    }

    @Test
    fun everyRunOfChinese_isMarked() {
        assertEquals(listOf("西"), chineseIn("Khi 西 đọc nhẹ (dōngxi), từ này chỉ đồ vật."))
        assertEquals(listOf("老师", "学生"), chineseIn("老师 là thầy cô, không phải 学生"))
        assertEquals(emptyList<String>(), chineseIn("“Đông” và “tây” là nghĩa của từng chữ."))
        assertEquals(emptyList<String>(), chineseIn(""))
    }

    @Test
    fun chinesePunctuation_goesWithTheCharactersBeforeIt() {
        assertEquals(listOf("你好，老师！"), chineseIn("Câu 你好，老师！ dùng để chào."))
        assertEquals(emptyList<String>(), chineseIn("Dấu 。 là dấu chấm."))
    }

    /** 𠮷 takes two places in a String. */
    @Test
    fun rareCharacter_isMarkedWhole() {
        assertEquals(listOf("𠮷"), chineseIn("Chữ 𠮷 hiếm"))
    }
}
