package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import com.vglstudio.tuthanh.core.designsystem.theme.HanziFamily
import com.vglstudio.tuthanh.core.designsystem.theme.HanziLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/** Sets [content] on the ground of a screen. xxhdpi has 3 pixels for each dp. */
internal fun ComposeContentTestRule.setOnGround(fontScale: Float = 1f, content: @Composable () -> Unit) = setContent {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = false) {
            Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
        }
    }
}

/** Every text that is drawn on the screen, in any component. */
internal fun ComposeContentTestRule.allDrawnTexts(): List<SemanticsNode> = onAllNodes(
    SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
    useUnmergedTree = true,
).fetchSemanticsNodes(atLeastOneRootRequired = false)

/** Every drawn text has the room it needs, on as many lines as it takes. */
internal fun ComposeContentTestRule.assertNoTextIsCut() {
    val texts = allDrawnTexts()
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val name = node.string
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        repeat(layout.lineCount) { line ->
            assertFalse("$name line $line has an ellipsis", layout.isLineEllipsized(line))
            // Centered text is laid out in all the width it was offered, so its line starts away from 0, and both ends
            // are rounded to a whole pixel.
            val left = layout.getLineLeft(line)
            val room = if (left > 0f) node.size.width + 1 else node.size.width
            assertTrue("$name line $line is cut at its side", layout.getLineRight(line) - left <= room)
        }
        // A text on one line may not need more width than it has.
        val needed = layout.multiParagraph.intrinsics.maxIntrinsicWidth
        if (layout.lineCount == 1) assertTrue("$name needs $needed px", needed <= node.size.width)
    }
}

/** [before] and a Chinese word that has its font and language, built the way a caller outside this module has to. */
@Composable
internal fun withTeacherInChinese(before: String): AnnotatedString {
    val hanzi = AppTheme.textStyles.hanziInline.toSpanStyle().copy(fontSize = TextUnit.Unspecified)
    return buildAnnotatedString {
        append(before)
        withStyle(hanzi) { append("老师") }
    }
}

/** The text is drawn and read aloud with the Chinese font and language on exactly [hanzi]. */
internal fun SemanticsNodeInteraction.assertChineseKeepsItsStyle(hanzi: String) {
    val spoken = fetchSemanticsNode().config[SemanticsProperties.Text].single()
    val drawn = textLayout().layoutInput.text
    listOf("spoken" to spoken, "drawn" to drawn).forEach { (name, text) ->
        val span = text.spanStyles.single { it.item.localeList == HanziLocale }
        assertEquals("$name characters", hanzi, text.text.substring(span.start, span.end))
        assertEquals("$name font", HanziFamily, span.item.fontFamily)
    }
}

internal fun SemanticsNodeInteraction.spokenState(): String? =
    fetchSemanticsNode().config.getOrElseNullable(SemanticsProperties.StateDescription) { null }
