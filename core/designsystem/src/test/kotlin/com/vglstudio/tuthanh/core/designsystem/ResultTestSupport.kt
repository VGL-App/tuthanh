package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue

/**
 * Sets [content] on the ground of a screen, in a column that scrolls, so a part that is higher than the frame keeps
 * its height. xxhdpi has 3 pixels for each dp.
 */
internal fun ComposeContentTestRule.setInFrame(fontScale: Float = 1f, content: @Composable () -> Unit) =
    setContent { InFrame(fontScale, content) }

@Composable
internal fun InFrame(fontScale: Float, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides Density(density = 3f, fontScale = fontScale)) {
        AppTheme(darkTheme = false) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) { content() }
            }
        }
    }
}

/** One text in the frame, also one that its component hides from screen readers. */
internal fun ComposeContentTestRule.frameText(text: String): SemanticsNodeInteraction =
    onNodeWithText(text, useUnmergedTree = true)

/** Every text that is drawn in the frame. */
internal fun ComposeContentTestRule.frameTexts(): List<SemanticsNode> = onAllNodes(
    SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
    useUnmergedTree = true,
).fetchSemanticsNodes()

/** Every drawn text is whole, inside the width of the frame, and no two texts overlap. */
internal fun ComposeContentTestRule.assertTextsFit() {
    val texts = frameTexts()
    val frameWidth = onRoot().fetchSemanticsNode().size.width
    assertTrue("there is text", texts.isNotEmpty())
    texts.forEach { node ->
        val name = node.string
        val results = mutableListOf<TextLayoutResult>()
        runOnIdle { node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results) }
        val layout = results.single()
        assertTrue("$name is cut at its bottom", layout.multiParagraph.height <= node.size.height)
        // On more lines the longest word has to fit: a narrower text breaks inside a word.
        val needed = layout.multiParagraph.intrinsics.run {
            if (layout.lineCount == 1) maxIntrinsicWidth else minIntrinsicWidth
        }
        assertTrue("$name needs $needed px, has ${node.size.width}", needed <= node.size.width)
        assertTrue("$name leaves the frame", node.rect.left >= 0f && node.rect.right <= frameWidth)
    }
    texts.forEachIndexed { index, node ->
        texts.drop(index + 1).forEach { other ->
            assertFalse("${node.string} and ${other.string} overlap", node.rect.overlaps(other.rect))
        }
    }
}
