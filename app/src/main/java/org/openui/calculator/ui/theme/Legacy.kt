package org.openui.calculator.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Default Open UI palette, also used as safe fallback defaults. */
object CalcColors {
    val Background = Color(0xFF000000)
    val Key = Color(0xFF1C1C1E)
    val KeyPressedTint = Color(0xFF2A2238)
    val KeyScientific = Color(0xFF1A2030)
    val KeyScientificPressed = Color(0xFF2A2440)
    val Menu = Color(0xFF232327)
    val Divider = Color(0xFF2C2C2E)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9A9AA0)
    val TextTertiary = Color(0xFF6E6E73)
    val ScientificText = Color(0xFFD4D8E6)
    val Accent = Color(0xFF9B6CFF)
    val AccentBright = Color(0xFFC9B2FF)
    val AccentDeep = Color(0xFF6C3BF0)
    val AccentDim = Color(0xFF3A2A5C)
    val Danger = Color(0xFFFF7A7A)
    val EqualsStart = Color(0xFF8B5CF6)
    val EqualsEnd = Color(0xFF6D28D9)
}

object CalcText {
    val Number = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        letterSpacing = (-1.5).sp,
    )
    val KeyDigit = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
    )
    val KeyOperator = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
    )
    val Scientific = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
    )
    val UnitName = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
    )
}
