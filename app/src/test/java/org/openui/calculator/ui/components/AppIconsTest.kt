package org.openui.calculator.ui.components

import org.junit.Assert.assertTrue
import org.junit.Test

class AppIconsTest {

    @Test
    fun buildsAllHandMadeIcons() {
        val icons = listOf(
            AppIcons.History,
            AppIcons.Ruler,
            AppIcons.Backspace,
            AppIcons.ArrowBack,
            AppIcons.Delete,
            AppIcons.Close,
            AppIcons.ChevronDown,
            AppIcons.Scientific,
            AppIcons.Swap,
            AppIcons.Overflow,
            AppIcons.Settings,
            AppIcons.Info,
            AppIcons.Grid,
            AppIcons.OpenInNew,
            AppIcons.ArrowForward,
            AppIcons.Palette,
            AppIcons.Wallpaper,
            AppIcons.Check,
        )
        icons.forEach { icon ->
            assertTrue("Icon ${icon.name} has no paths", icon.root.size > 0)
            assertTrue("Icon ${icon.name} has invalid width", icon.defaultWidth.value > 0f)
            assertTrue("Icon ${icon.name} has invalid height", icon.defaultHeight.value > 0f)
        }
    }
}
