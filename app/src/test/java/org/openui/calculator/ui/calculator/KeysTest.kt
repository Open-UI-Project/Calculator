package org.openui.calculator.ui.calculator

import org.junit.Assert.assertEquals
import org.junit.Test
import org.openui.calculator.ui.theme.AppTheme

class KeysTest {

    @Test
    fun openUiStorageKeyAndLegacyMigration() {
        assertEquals("openui", AppTheme.OpenUI.storageKey)
        assertEquals(AppTheme.OpenUI, AppTheme.fromKey("openui"))
        // Older builds stored the same theme under "oneui".
        assertEquals(AppTheme.OpenUI, AppTheme.fromKey("oneui"))
        assertEquals("Open UI", AppTheme.OpenUI.title)
        assertEquals(AppTheme.OpenUI, AppTheme.fromKey(null))
    }

    @Test
    fun everyThemeHasFourKeysPerRow() {
        AppTheme.entries.forEach { theme ->
            val basic = basicRows(theme)
            assertEquals("basic rows for $theme", 5, basic.size)
            basic.forEach { row -> assertEquals("row width for $theme", 4, row.size) }

            val scientific = scientificRows(theme, "Rad")
            assertEquals("scientific rows for $theme", 9, scientific.size)
            scientific.forEach { row -> assertEquals("row width for $theme", 4, row.size) }
        }
    }

    @Test
    fun nothingUsesItsOwnLayout() {
        val rows = basicRows(AppTheme.Nothing)
        assertEquals(
            listOf(CalcAction.Clear, CalcAction.Parentheses, CalcAction.Percent, CalcAction.Operator('÷')),
            rows.first().map { it.action },
        )
        val bottom = rows.last()
        assertEquals(
            listOf(
                CalcAction.Digit(','),
                CalcAction.Digit('0'),
                CalcAction.Backspace,
                CalcAction.Equals,
            ),
            bottom.map { it.action },
        )
        // Only the red AC key is "Danger"; backspace stays in the dark group.
        assertEquals(KeyStyle.Danger, rows.first().first().style)
        assertEquals(KeyStyle.Digit, bottom[2].style)
        // The ÷ × − + column keeps the Operator style.
        assertEquals(KeyStyle.Operator, rows.first().last().style)
        assertEquals(KeyStyle.Operator, rows[1].last().style)
    }

    @Test
    fun openUiKeepsClearOnTheLeftOfBackspace() {
        val top = basicRows(AppTheme.OpenUI).first()
        assertEquals("C", top[0].label)
        assertEquals(CalcAction.Backspace, top[1].action)
        assertEquals(CalcAction.Percent, top[2].action)
    }

    @Test
    fun onePlusKeepsParenthesesInTheBottomRow() {
        val bottom = basicRows(AppTheme.OnePlus).last()
        assertEquals(CalcAction.Parentheses, bottom[0].action)
        assertEquals("( )", bottom[0].label)
        assertEquals(CalcAction.Digit('0'), bottom[1].action)
        assertEquals(KeyStyle.Equals, bottom[3].style)
    }
}
