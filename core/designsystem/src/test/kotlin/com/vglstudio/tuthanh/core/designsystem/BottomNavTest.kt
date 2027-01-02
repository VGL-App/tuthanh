package com.vglstudio.tuthanh.core.designsystem

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vglstudio.tuthanh.core.designsystem.catalog.SampleTabs
import com.vglstudio.tuthanh.core.designsystem.component.BottomNav
import com.vglstudio.tuthanh.core.designsystem.component.BottomNavItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Numbers are those of the design, `components.md`, part BottomNav, in the frame 411 wide. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "vi-w411dp-h891dp-xxhdpi")
class BottomNavTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val taps = mutableListOf<Int>()

    @Test
    fun bar_hasTheSizeOfTheDesign_aboveTheNavigationBar() {
        setNav(windowInsets = WindowInsets(bottom = 24.dp))

        nav().assertSize(width = 411f, height = 88f)
        composeRule.onAllNodes(isSelectable()).fetchSemanticsNodes().forEach { tab ->
            assertEquals("tab width", 411f / 4, tab.size.width / 3f, 0.5f)
            assertEquals("tab height", 63f, tab.size.height / 3f, 0.5f)
        }
        val window = composeRule.drawWindow()
        assertEquals("line", "#D0D5E4", hexOf(nav().pixelAt(window, 200.dp, 0.5.dp)))
        assertEquals("ground under the system bar", "#FFFFFF", hexOf(nav().pixelAt(window, 200.dp, 80.dp)))
    }

    @Test
    fun selectedTab_isToldByTheScreenReader_andByAPill() {
        setNav(selectedIndex = 1)

        composeRule.onAllNodes(isSelectable()).assertCountEquals(4)
        composeRule.onNodeWithText("Ôn tập").assertIsSelected().assert(isTab())
        listOf("Học", "Luyện", "Tôi").forEach { composeRule.onNodeWithText(it).assertIsNotSelected().assert(isTab()) }
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertExists()
        // The pill is 60 wide in the middle of its tab, and the other tabs have none.
        val window = composeRule.drawWindow()
        listOf("#FFFFFF", "#2338DB", "#FFFFFF", "#FFFFFF").forEachIndexed { index, color ->
            val middle = 411f / 4 * (index + 0.5f)
            assertEquals("tab $index", color, hexOf(nav().pixelAt(window, (middle - 24).dp, 24.dp)))
        }
    }

    @Test
    fun pill_isWhereTheDesignHasIt() {
        setNav()

        // Down the pill, 13 left of its middle: between its round corner, until 14, and its icon, from 12.
        val window = composeRule.drawWindow()
        val x = (411f / 8 - 13).dp
        val rows = (0 until 64 * 3).filter { hexOf(nav().pixelAt(window, x, (it / 3f + 0.1f).dp)) == "#2338DB" }
        assertEquals("height", 32f, rows.size / 3f, 0.01f)
        assertEquals("top", 8f, rows.first() / 3f, 0.5f)
    }

    @Test
    fun tap_tellsWhichTab() {
        setNav()

        composeRule.onNodeWithText("Tôi").performClick()
        composeRule.onNodeWithText("Học").performClick()
        assertEquals(listOf(3, 0), taps)
    }

    @Test
    fun onlyTheSelectedTab_usesItsSelectedIcon() {
        val item = BottomNavItem("A", icon = R.drawable.ic_close, selectedIcon = R.drawable.ic_stop_fill)
        setNav(items = listOf(item, item.copy(label = "B")))

        // Beside the middle of the icon ic_stop_fill is filled and ic_close is empty. With the other icon these would
        // be the color of the pill and that of a plain icon.
        val window = composeRule.drawWindow()
        assertEquals("selected", "#FFFFFF", hexOf(nav().pixelAt(window, (411f / 4 + 5).dp, 23.dp)))
        assertEquals("other", "#FFFFFF", hexOf(nav().pixelAt(window, (411f * 3 / 4 + 5).dp, 23.dp)))
    }

    @Test
    @Config(qualifiers = "vi-w360dp-h640dp-xxhdpi")
    fun fontScale2_labelsFit_atOneSize() {
        setNav(fontScale = 2f, items = SampleTabs.dropLast(1) + SampleTabs.last().copy(label = "Practice"))

        composeRule.assertTextsFit()
        val labels = composeRule.frameTexts().map { composeRule.frameText(it.string).textLayout() }
        labels.forEach { assertEquals("one line", 1, it.lineCount) }
        // 13 is the size of the design, which the font scale of 2 would make 26.
        val size = labels.map { it.layoutInput.style.fontSize.value * 2 }.distinct().single()
        assertTrue("$size is larger than without the font scale", size > 13f)
    }

    @Test
    fun fontScale1_keepsTheSizeOfTheDesign() {
        setNav()

        assertEquals(13f, composeRule.frameText("Ôn tập").textLayout().layoutInput.style.fontSize.value, 0.01f)
    }

    private fun setNav(
        selectedIndex: Int = 0,
        items: List<BottomNavItem> = SampleTabs,
        fontScale: Float = 1f,
        windowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    ) = composeRule.setInFrame(fontScale) {
        BottomNav(
            items = items,
            selectedIndex = selectedIndex,
            onSelect = { taps += it },
            modifier = Modifier.testTag(NAV),
            windowInsets = windowInsets,
        )
    }

    private fun nav() = composeRule.onNodeWithTag(NAV)

    private fun isTab() = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private companion object {
        const val NAV = "nav"
    }
}
