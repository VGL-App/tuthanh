package com.vglstudio.tuthanh.core.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.toSize
import com.vglstudio.tuthanh.core.designsystem.component.Tone
import com.vglstudio.tuthanh.core.designsystem.component.ToneSyllable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

internal val Dongxi = listOf(ToneSyllable("东", "dōng", Tone.First), ToneSyllable("西", "xi", Tone.Neutral))

internal val Chuzuche = listOf(
    ToneSyllable("出", "chū", Tone.First),
    ToneSyllable("租", "zū", Tone.First),
    ToneSyllable("车", "chē", Tone.First),
)

/** Not a word. `zhuāng` is the longest pinyin, the one the design measures with. */
internal val Zhuang = ToneSyllable("装", "zhuāng", Tone.First)

internal val Nihao = listOf(ToneSyllable("你", "nǐ", Tone.Third), ToneSyllable("好", "hǎo", Tone.Third))

internal val Shenme = listOf(ToneSyllable("什", "shén", Tone.Second), ToneSyllable("么", "me", Tone.Neutral))

/** The characters of a word. */
internal val List<ToneSyllable>.string: String get() = joinToString("") { it.hanzi }

/** Lets [content] be as large as it wants, also larger than the window. */
@Composable
internal fun Unlimited(content: @Composable () -> Unit) {
    Box(Modifier.wrapContentSize(align = Alignment.TopStart, unbounded = true)) { content() }
}

/** The component under test that carries the test tag [tag]. */
internal fun ComposeContentTestRule.word(tag: String): SemanticsNodeInteraction = onNodeWithTag(tag)

/** The text [text] inside the component [tag]. A screen reader does not see it, so it is only in the unmerged tree. */
internal fun ComposeContentTestRule.part(tag: String, text: String): SemanticsNodeInteraction =
    onNode(hasText(text) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true)

/** Every text drawn inside the component [tag], in the order of the composition. */
internal fun ComposeContentTestRule.drawnTexts(tag: String): List<SemanticsNode> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text) and hasAnyAncestor(hasTestTag(tag)), true)
        .fetchSemanticsNodes(atLeastOneRootRequired = false)

/** Every text a screen reader gets, in order; an element is the list of texts of one node. */
internal fun ComposeContentTestRule.spokenTexts(): List<List<AnnotatedString>> =
    onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
        .fetchSemanticsNodes(atLeastOneRootRequired = false)
        .map { it.config[SemanticsProperties.Text] }

/** The only text of this node. */
internal val SemanticsNode.string: String
    get() = config.getOrNull(SemanticsProperties.Text).orEmpty().single().text

/** Place and size in px. Not clipped by the window or by a parent. */
internal val SemanticsNode.rect: Rect get() = Rect(positionInRoot, size.toSize())

internal val SemanticsNodeInteraction.rect: Rect get() = fetchSemanticsNode().rect

/** Checks the size in dp against the design: 1 dp for the width, 0.5 dp for the height. */
internal fun SemanticsNodeInteraction.assertSize(width: Float? = null, height: Float? = null) {
    val node = fetchSemanticsNode()
    val density = node.layoutInfo.density.density
    if (width != null) assertEquals("width", width, node.size.width / density, 1f)
    if (height != null) assertEquals("height", height, node.size.height / density, 0.5f)
}

/** True when [area] of this window has a pixel of exactly [color]. */
internal fun Bitmap.shows(color: Color, area: Rect): Boolean {
    val argb = color.toArgb()
    val columns = area.left.toInt().coerceAtLeast(0) until area.right.toInt().coerceAtMost(width)
    val rows = area.top.toInt().coerceAtLeast(0) until area.bottom.toInt().coerceAtMost(height)
    return rows.any { y -> columns.any { x -> getPixel(x, y) == argb } }
}

/** Checks no text of [texts] is cut, wrapped, outside [holder] from left to right, or over another one. */
internal fun assertTextsAreWhole(texts: List<SemanticsNode>, holder: Rect) {
    assertTrue("no text is drawn", texts.isNotEmpty())
    texts.forEach { node ->
        val name = node.string
        val rect = node.rect
        val layout = node.textLayout()
        assertTrue("$name $rect is outside $holder", rect.left >= holder.left && rect.right <= holder.right)
        assertEquals("lines of $name", 1, layout.lineCount)
        assertTrue("$name ends at ${layout.getLineRight(0)}, width ${rect.width}", layout.getLineRight(0) <= rect.width)
        // A text without enough room may move its last character to a second line that is never drawn.
        val natural = layout.multiParagraph.intrinsics.maxIntrinsicWidth
        assertTrue("$name needs $natural, width ${rect.width}", natural <= rect.width)
        val height = layout.multiParagraph.height
        assertTrue("$name is $height high, in ${rect.height}", height <= rect.height)
    }
    texts.forEachIndexed { index, first ->
        texts.drop(index + 1).forEach { second ->
            assertTrue("${first.string} is over ${second.string}", !first.rect.overlaps(second.rect))
        }
    }
}

private fun SemanticsNode.textLayout(): TextLayoutResult {
    val results = mutableListOf<TextLayoutResult>()
    config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
    return results.single()
}
