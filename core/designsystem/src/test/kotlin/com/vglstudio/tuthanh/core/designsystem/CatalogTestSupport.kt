package com.vglstudio.tuthanh.core.designsystem

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import com.vglstudio.tuthanh.core.designsystem.catalog.CATALOG_CONTENT_TAG
import com.vglstudio.tuthanh.core.designsystem.theme.AppTheme
import org.junit.Assert.assertTrue

/**
 * Sets [page] in [AppTheme] and checks the bottom of its content is inside the frame. The page content keeps its
 * natural height, so its bottom edge shows whether every row fits.
 */
internal fun ComposeContentTestRule.assertCatalogPageFitsFrame(page: @Composable () -> Unit) {
    setContent { AppTheme { page() } }

    val frame = onRoot().getUnclippedBoundsInRoot()
    val content = onNodeWithTag(CATALOG_CONTENT_TAG).getUnclippedBoundsInRoot()
    assertTrue(
        "catalog content bottom ${content.bottom} should be inside the frame bottom ${frame.bottom}",
        content.bottom <= frame.bottom,
    )
}

/** Draws the decor view of the activity into a bitmap. */
internal fun ComposeContentTestRule.drawWindow(): Bitmap {
    waitForIdle()
    val view = (this as AndroidComposeTestRule<*, *>).activity.window.decorView
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    runOnIdle { view.draw(Canvas(bitmap)) }
    return bitmap
}

/** The ARGB color of [window] at [x], [y] from the top left corner of this node. */
internal fun SemanticsNodeInteraction.pixelAt(window: Bitmap, x: Dp, y: Dp): Int {
    val node = fetchSemanticsNode()
    val bounds = node.boundsInWindow
    val density = node.layoutInfo.density
    return with(density) { window.getPixel((bounds.left + x.toPx()).toInt(), (bounds.top + y.toPx()).toInt()) }
}

/** How the text of this node is laid out. Use the unmerged tree, so the node is the text itself. */
internal fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
    val results = mutableListOf<TextLayoutResult>()
    performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
    return results.single()
}

/** A pixel as `#RRGGBB`, the form of the design files, so a failing test prints a colour that can be looked up. */
internal fun hexOf(pixel: Int): String = "#%06X".format(pixel and 0xFFFFFF)
