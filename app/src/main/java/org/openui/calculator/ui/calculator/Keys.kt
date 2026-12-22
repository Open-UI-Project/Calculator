package org.openui.calculator.ui.calculator

import androidx.compose.ui.graphics.vector.ImageVector
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.theme.AppTheme

sealed interface CalcAction {
    data class Digit(val digit: Char) : CalcAction
    data class Operator(val symbol: Char) : CalcAction
    data class Function(val name: String) : CalcAction
    data class Constant(val symbol: Char) : CalcAction
    data object Clear : CalcAction
    data object Backspace : CalcAction
    data object Percent : CalcAction
    data object Equals : CalcAction
    data object Parentheses : CalcAction
    data object DoubleZero : CalcAction
    data object ToggleSign : CalcAction
    data object Square : CalcAction
    data object Power : CalcAction
    data object Reciprocal : CalcAction
    data object Absolute : CalcAction
    data object ToggleAngle : CalcAction
    data object SwitchMode : CalcAction
}

enum class KeyStyle { Digit, Operator, Function, Danger, Equals }

data class KeySpec(
    val action: CalcAction,
    val label: String? = null,
    val superscript: String? = null,
    val icon: ImageVector? = null,
    val style: KeyStyle = KeyStyle.Digit,
)

private fun digit(value: Char) = KeySpec(action = CalcAction.Digit(value), label = value.toString())

private fun operatorKey(symbol: String) =
    KeySpec(action = CalcAction.Operator(symbol[0]), label = symbol, style = KeyStyle.Operator)

private fun function(action: CalcAction, label: String, superscript: String? = null) =
    KeySpec(action = action, label = label, superscript = superscript, style = KeyStyle.Function)

fun basicRows(theme: AppTheme): List<List<KeySpec>> {
    val clear = KeySpec(
        action = CalcAction.Clear,
        label = if (theme == AppTheme.OpenUI) "C" else "AC",
        style = KeyStyle.Danger,
    )
    val backspace = KeySpec(
        action = CalcAction.Backspace,
        icon = AppIcons.Backspace,
        // In Nothing the red key is only AC, backspace stays in the dark group.
        style = if (theme == AppTheme.Nothing) KeyStyle.Digit else KeyStyle.Danger,
    )
    val divide = operatorKey("÷")
    val equals = KeySpec(action = CalcAction.Equals, label = "=", style = KeyStyle.Equals)
    // Nothing keeps only ÷ × − + in the white operator column, the rest stay dark.
    val softStyle = if (theme == AppTheme.Nothing) KeyStyle.Digit else KeyStyle.Operator
    val percent = KeySpec(action = CalcAction.Percent, label = "%", style = softStyle)
    val parentheses = KeySpec(action = CalcAction.Parentheses, label = "( )", style = softStyle)
    val decimal = KeySpec(action = CalcAction.Digit(','), label = ",", style = softStyle)
    val topRow = when (theme) {
        AppTheme.OnePlus -> listOf(clear, percent, backspace, divide)
        AppTheme.Nothing -> listOf(clear, parentheses, percent, divide)
        else -> listOf(clear, backspace, percent, divide)
    }
    val bottomRow = when (theme) {
        AppTheme.OnePlus -> listOf(parentheses, digit('0'), decimal, equals)
        AppTheme.Nothing -> listOf(decimal, digit('0'), backspace, equals)
        else -> listOf(parentheses, digit('0'), decimal, equals)
    }
    return listOf(
        topRow,
        listOf(digit('7'), digit('8'), digit('9'), operatorKey("×")),
        listOf(digit('4'), digit('5'), digit('6'), operatorKey("−")),
        listOf(digit('1'), digit('2'), digit('3'), operatorKey("+")),
        bottomRow,
    )
}

fun scientificRows(theme: AppTheme, angleLabel: String): List<List<KeySpec>> {
    val clear = KeySpec(
        action = CalcAction.Clear,
        label = if (theme == AppTheme.OpenUI) "C" else "AC",
        style = KeyStyle.Danger,
    )
    val softStyle = if (theme == AppTheme.Nothing) KeyStyle.Digit else KeyStyle.Operator
    val percent = KeySpec(action = CalcAction.Percent, label = "%", style = softStyle)
    val bottomRow = listOf(
        KeySpec(action = CalcAction.Parentheses, label = "( )", style = softStyle),
        digit('0'),
        KeySpec(action = CalcAction.Digit(','), label = ",", style = softStyle),
        KeySpec(action = CalcAction.Equals, label = "=", style = KeyStyle.Equals),
    )
    return listOf(
        listOf(
            KeySpec(action = CalcAction.SwitchMode, icon = AppIcons.Swap, style = KeyStyle.Function),
            function(CalcAction.ToggleAngle, angleLabel),
            function(CalcAction.Function("sqrt"), "√"),
            function(CalcAction.Absolute, "|x|"),
        ),
        listOf(
            function(CalcAction.Function("sin"), "sin"),
            function(CalcAction.Function("cos"), "cos"),
            function(CalcAction.Function("tan"), "tan"),
            function(CalcAction.Constant('π'), "π"),
        ),
        listOf(
            function(CalcAction.Function("ln"), "ln"),
            function(CalcAction.Function("log"), "log"),
            function(CalcAction.Reciprocal, "1/x"),
            function(CalcAction.Constant('e'), "e"),
        ),
        listOf(
            function(CalcAction.Function("exp"), "e", "x"),
            function(CalcAction.Square, "x", "2"),
            function(CalcAction.Power, "x", "y"),
            function(CalcAction.ToggleSign, "±"),
        ),
        listOf(
            clear,
            KeySpec(
                action = CalcAction.Backspace,
                icon = AppIcons.Backspace,
                style = if (theme == AppTheme.Nothing) KeyStyle.Digit else KeyStyle.Danger,
            ),
            percent,
            operatorKey("÷"),
        ),
        listOf(digit('7'), digit('8'), digit('9'), operatorKey("×")),
        listOf(digit('4'), digit('5'), digit('6'), operatorKey("−")),
        listOf(digit('1'), digit('2'), digit('3'), operatorKey("+")),
        bottomRow,
    )
}
