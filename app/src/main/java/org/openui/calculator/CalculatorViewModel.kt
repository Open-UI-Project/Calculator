package org.openui.calculator

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import org.openui.calculator.data.BackgroundKind
import org.openui.calculator.data.HistoryEntry
import org.openui.calculator.data.HistoryRepository
import org.openui.calculator.math.AngleMode
import org.openui.calculator.math.EvalError
import org.openui.calculator.math.EvalResult
import org.openui.calculator.math.ExpressionEvaluator
import org.openui.calculator.math.NumberFormatter
import org.openui.calculator.ui.theme.AppTheme
import org.openui.calculator.ui.theme.ThemeMode
import java.math.BigDecimal
import kotlin.math.abs

data class CalculatorUiState(
    val expression: String = "",
    val expressionLine: String = "",
    val display: String = "0",
    val editing: Boolean = true,
    val error: Boolean = false,
    val scientific: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val equalsTick: Int = 0,
    val errorTick: Int = 0,
    val resultValue: Double? = null,
)

/**
 * Single source of truth for the calculator. Survives configuration changes
 * through ViewModel, keeps everything in memory except the (local) history.
 */
class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences(PREFS, 0)
    private val repository = HistoryRepository(preferences)
    private val evaluator = ExpressionEvaluator()

    var uiState by mutableStateOf(CalculatorUiState())
        private set

    val history = mutableStateListOf<HistoryEntry>()

    var appTheme by mutableStateOf(AppTheme.OpenUI)
        private set
    var themeMode by mutableStateOf(ThemeMode.System)
        private set
    var monetEnabled by mutableStateOf(false)
        private set
    var backgroundKind by mutableStateOf(BackgroundKind.None)
        private set
    var backgroundUri by mutableStateOf<String?>(null)
        private set
    var neverSettleTick by mutableStateOf(0)
        private set

    private var expression = ""
    private var expressionLine = ""
    private var displayText = "0"
    private var editing = true
    private var evaluated = false
    private var errorState = false
    private var angleMode = AngleMode.DEG
    private var scientific = false
    private var lastValue: Double? = null
    private var repeatOperator: Char? = null
    private var repeatOperand: String? = null

    init {
        history.addAll(repository.load())
        angleMode = if (preferences.getString(KEY_ANGLE, null) == "RAD") AngleMode.RAD else AngleMode.DEG
        scientific = preferences.getBoolean(KEY_SCIENTIFIC, false)
        appTheme = AppTheme.fromKey(preferences.getString(KEY_THEME, null))
        themeMode = ThemeMode.fromKey(preferences.getString(KEY_THEME_MODE, null))
        monetEnabled = preferences.getBoolean(KEY_MONET, false)
        backgroundKind = BackgroundKind.fromKey(preferences.getString(KEY_BACKGROUND_KIND, null))
        backgroundUri = preferences.getString(KEY_BACKGROUND_URI, null)
        publish()
    }

    // ---------------------------------------------------------- customization

    fun setTheme(theme: AppTheme) {
        if (appTheme == theme) return
        appTheme = theme
        preferences.edit().putString(KEY_THEME, theme.storageKey).apply()
    }

    fun updateThemeMode(mode: ThemeMode) {
        if (themeMode == mode) return
        themeMode = mode
        preferences.edit().putString(KEY_THEME_MODE, mode.storageKey).apply()
    }

    private fun errorText(kind: EvalError): String = when (kind) {
        EvalError.DIVISION_BY_ZERO -> getApplication<Application>().getString(R.string.error_division_by_zero)
        EvalError.GENERIC -> getApplication<Application>().getString(R.string.error)
    }

    fun updateMonetEnabled(enabled: Boolean) {
        if (monetEnabled == enabled) return
        monetEnabled = enabled
        preferences.edit().putBoolean(KEY_MONET, enabled).apply()
    }

    fun setBackground(kind: BackgroundKind, uri: String?) {
        backgroundKind = kind
        backgroundUri = uri
        preferences.edit()
            .putString(KEY_BACKGROUND_KIND, kind.storageKey)
            .putString(KEY_BACKGROUND_URI, uri)
            .apply()
    }

    fun clearBackground() = setBackground(BackgroundKind.None, null)

    /** Called once the Never Settle card is done so it can never re-appear. */
    fun consumeNeverSettle() {
        if (neverSettleTick != 0) neverSettleTick = 0
    }

    // ------------------------------------------------------------- plumbing

    private fun publish(equalsTick: Int = 0, errorTick: Int = 0) {
        uiState = uiState.copy(
            expression = expression,
            expressionLine = expressionLine,
            display = displayText,
            editing = editing,
            error = errorState,
            scientific = scientific,
            angleMode = angleMode,
            equalsTick = uiState.equalsTick + equalsTick,
            errorTick = uiState.errorTick + errorTick,
            resultValue = lastValue,
        )
    }

    private fun refresh() {
        expressionLine = if (expression.isEmpty()) "" else NumberFormatter.formatExpression(expression)
        errorState = false
        if (expression.isEmpty()) {
            displayText = "0"
            lastValue = null
            publish()
            return
        }
        if (NumberFormatter.isNumberLiteral(expression)) {
            displayText = NumberFormatter.formatInput(expression)
            lastValue = expression.replace('−', '-').toDoubleOrNull()
            expressionLine = ""
            publish()
            return
        }
        when (val result = evaluator.evaluate(evaluator.balance(expression), angleMode)) {
            is EvalResult.Value -> {
                displayText = NumberFormatter.format(result.value)
                lastValue = result.value
            }
            is EvalResult.Error -> {
                errorState = true
                displayText = errorText(result.kind)
            }
            EvalResult.Incomplete -> Unit // keep the last sensible preview
        }
        publish()
    }

    private fun startNewExpression() {
        expression = ""
        expressionLine = ""
        displayText = "0"
        editing = true
        evaluated = false
        errorState = false
        lastValue = null
        repeatOperator = null
        repeatOperand = null
    }

    private fun prepareForContinuation() {
        val value = lastValue ?: return
        expression = internalNumber(value)
        expressionLine = ""
        editing = true
        evaluated = false
        errorState = false
        repeatOperator = null
        repeatOperand = null
    }

    private fun internalNumber(value: Double): String {
        if (!value.isFinite()) return "0"
        val magnitude = abs(value)
        if (magnitude != 0.0 && (magnitude >= 1e15 || magnitude < 1e-9)) return value.toString()
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
    }

    private fun trailingNumberLiteral(): String? {
        var index = expression.length
        while (index > 0 && (expression[index - 1].isDigit() || expression[index - 1] == '.')) index--
        if (index == expression.length) return null
        return expression.substring(index)
    }

    private fun lastCharacterNeedsMultiply(): Boolean {
        val last = expression.lastOrNull() ?: return false
        return last.isDigit() || last == ')' || last == 'π' || last == 'e' ||
            last == '²' || last == '%'
    }

    /** Multiplication is implicit when a new number follows a closing group/constant. */
    private fun lastCharacterNeedsMultiplyBeforeNumber(): Boolean {
        val last = expression.lastOrNull() ?: return false
        return last == ')' || last == 'π' || last == 'e' || last == '²' || last == '%'
    }

    private fun dropLastToken(): String {
        if (expression.isEmpty()) return expression
        for (suffix in MULTI_CHAR_TOKENS) {
            if (expression.endsWith(suffix)) return expression.dropLast(suffix.length)
        }
        return expression.dropLast(1)
    }

    // ----------------------------------------------------------- user input

    fun onDigit(digit: Char) {
        if (evaluated || errorState) startNewExpression()
        if (lastCharacterNeedsMultiplyBeforeNumber()) expression += "×"
        val literal = trailingNumberLiteral()
        when {
            literal == null -> expression += digit
            literal == "0" && digit == '0' -> return
            literal == "0" -> expression = expression.dropLast(1) + digit
            else -> expression += digit
        }
        refresh()
    }

    /** OnePlus-style "00" key: after a number it appends two zeros. */
    fun onDoubleZero() {
        if (evaluated || errorState) startNewExpression()
        when {
            expression.isEmpty() -> expression = "0"
            lastCharacterNeedsMultiplyBeforeNumber() -> expression += "×0"
            trailingNumberLiteral() == "0" -> Unit
            trailingNumberLiteral() == null -> expression += "0"
            else -> expression += "00"
        }
        refresh()
    }

    fun onDecimal() {
        if (evaluated || errorState) startNewExpression()
        if (lastCharacterNeedsMultiplyBeforeNumber()) {
            expression += "×0."
            refresh()
            return
        }
        val literal = trailingNumberLiteral()
        when {
            literal == null -> expression += "0."
            '.' in literal -> return
            else -> expression += "."
        }
        refresh()
    }

    fun onOperator(operator: Char) {
        if (errorState) {
            startNewExpression()
            if (operator == '−') expression = "−"
            refresh()
            return
        }
        if (expression.isEmpty()) {
            if (operator == '−') {
                expression = "−"
                refresh()
            }
            return
        }
        if (evaluated) prepareForContinuation()
        val last = expression.last()
        val previous = expression.getOrNull(expression.length - 2)
        when {
            last == '+' || last == '−' || last == '×' || last == '÷' -> {
                val unaryMinus = last == '−' && (previous == null || previous in "+−×÷(")
                when {
                    unaryMinus && operator == '−' -> expression += '−'
                    (last == '×' || last == '÷') && operator == '−' -> expression += '−'
                    else -> expression = expression.dropLast(1) + operator
                }
            }
            last == '(' -> if (operator == '−') expression += '−'
            else -> expression += operator
        }
        refresh()
    }

    fun onPercent() {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        val last = expression.lastOrNull() ?: return
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '²' || last == '%') {
            expression += '%'
            refresh()
        }
    }

    fun onParen() {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        val open = expression.count { it == '(' }
        val close = expression.count { it == ')' }
        val last = expression.lastOrNull()
        val endsWithOperand = last != null && (
            last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '²' || last == '%'
            )
        when {
            expression.isEmpty() || last == '(' -> expression += "("
            open > close && endsWithOperand -> expression += ")"
            last == '+' || last == '−' || last == '×' || last == '÷' -> Unit
            open > close -> expression += ")"
            else -> expression += "×("
        }
        refresh()
    }

    fun onToggleSign() {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        val end = lastOperandEnd()
        val start = lastOperandStart(end) ?: return
        val before = start - 1
        if (before >= 0 && expression[before] == '−' &&
            (before == 0 || expression[before - 1] in "+−×÷(")
        ) {
            expression = expression.removeRange(before, before + 1)
        } else {
            expression = expression.substring(0, start) + "−" + expression.substring(start)
        }
        refresh()
    }

    fun onSquare() {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        val last = expression.lastOrNull() ?: return
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '²' || last == '%') {
            expression += "²"
            refresh()
        }
    }

    fun onPower() {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        val last = expression.lastOrNull() ?: return
        if (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '²') {
            expression += "^"
            refresh()
        }
    }

    fun onReciprocal() = wrapTrailingOperand("1÷(", ")")

    fun onAbsolute() = wrapTrailingOperand("abs(", ")")

    private fun wrapTrailingOperand(prefix: String, suffix: String) {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        val end = lastOperandEnd()
        val start = lastOperandStart(end) ?: return
        val operand = expression.substring(start, end)
        expression = expression.substring(0, start) + prefix + operand + suffix + expression.substring(end)
        refresh()
    }

    fun onFunction(name: String) {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        if (lastCharacterNeedsMultiply()) expression += "×"
        expression += when (name) {
            "sqrt" -> "√("
            "exp" -> "e^("
            else -> "$name("
        }
        refresh()
    }

    fun onConstant(constant: Char) {
        if (errorState) startNewExpression()
        if (evaluated) prepareForContinuation()
        if (lastCharacterNeedsMultiply()) expression += "×"
        expression += constant
        refresh()
    }

    // ----------------------------------------------------------- operands

    private fun lastOperandEnd(): Int {
        var end = expression.length
        while (end > 0 && (expression[end - 1] == '²' || expression[end - 1] == '%')) end--
        return end
    }

    private fun lastOperandStart(end: Int): Int? {
        if (end <= 0) return null
        val last = expression[end - 1]
        if (last == ')') {
            var depth = 0
            var index = end - 1
            while (index >= 0) {
                when (expression[index]) {
                    ')' -> depth++
                    '(' -> {
                        depth--
                        if (depth == 0) break
                    }
                }
                index--
            }
            if (index < 0) return null
            var start = index
            while (start > 0 && (expression[start - 1].isLetter() || expression[start - 1] == '√')) start--
            return start
        }
        if (last.isDigit() || last == '.' || last == 'E' || last == 'e') {
            var index = end
            var seenExponent = false
            while (index > 0) {
                val c = expression[index - 1]
                when {
                    c.isDigit() || c == '.' -> index--
                    (c == 'E' || c == 'e') && !seenExponent && index >= 2 && expression[index - 2].isDigit() -> {
                        seenExponent = true
                        index--
                    }
                    (c == '+' || c == '−' || c == '-') && seenExponent &&
                        index >= 2 && (expression[index - 2] == 'E' || expression[index - 2] == 'e') -> index--
                    else -> return index
                }
            }
            return index
        }
        if (last == 'π' || last == '²') return end - 1
        return null
    }

    // ------------------------------------------------------------- commands

    fun onClear() {
        startNewExpression()
        publish()
    }

    fun onBackspace() {
        if (evaluated || errorState) {
            onClear()
            return
        }
        expression = dropLastToken()
        refresh()
    }

    fun onEquals() {
        if (expression.isEmpty()) return
        if (appTheme == AppTheme.OnePlus && expression.trimEnd() == "1+") {
            neverSettleTick += 1
        }
        if (evaluated) {
            repeatLastOperation()
            return
        }
        val prepared = evaluator.balance(evaluator.trimTrailingOperators(expression))
        if (prepared.isEmpty()) return
        when (val result = evaluator.evaluate(prepared, angleMode)) {
            is EvalResult.Value -> commitResult(prepared, result.value, saveToHistory = true)
            is EvalResult.Error -> {
                errorState = true
                displayText = errorText(result.kind)
                editing = true
                publish(errorTick = 1)
            }
            EvalResult.Incomplete -> Unit
        }
    }

    private fun repeatLastOperation() {
        val operator = repeatOperator ?: return
        val operand = repeatOperand ?: return
        val value = lastValue ?: return
        val nextExpression = internalNumber(value) + operator + operand
        when (val result = evaluator.evaluate(nextExpression, angleMode)) {
            is EvalResult.Value -> commitResult(nextExpression, result.value, saveToHistory = true)
            else -> {
                errorState = true
                publish(errorTick = 1)
            }
        }
    }

    private fun commitResult(expressionToStore: String, value: Double, saveToHistory: Boolean) {
        val line = NumberFormatter.formatExpression(expressionToStore)
        displayText = NumberFormatter.format(value)
        expressionLine = line
        expression = internalNumber(value)
        lastValue = value
        editing = false
        evaluated = true
        errorState = false
        repeatOperator = findLastTopLevelOperator(expressionToStore)
        repeatOperand = repeatOperator?.let { operator ->
            val index = expressionToStore.lastIndexOf(operator)
            expressionToStore.substring(index + 1)
        }
        if (saveToHistory) {
            addHistory(line, displayText, value)
        }
        publish(equalsTick = 1)
    }

    private fun findLastTopLevelOperator(source: String): Char? {
        var depth = 0
        var found: Char? = null
        for (index in source.indices) {
            val c = source[index]
            when (c) {
                '(' -> depth++
                ')' -> depth--
                '+', '−', '×', '÷' -> if (depth == 0) {
                    val previous = source.getOrNull(index - 1)
                    val unaryMinus = c == '−' && (previous == null || previous in "+−×÷(")
                    if (!unaryMinus) found = c
                }
            }
        }
        return found
    }

    // --------------------------------------------------------------- history

    private var historySequence = System.nanoTime()

    private fun addHistory(expressionText: String, resultText: String, rawValue: Double) {
        if (!rawValue.isFinite()) return
        val entry = HistoryEntry(
            id = historySequence++,
            expression = expressionText,
            result = resultText,
            rawValue = rawValue,
            timestamp = System.currentTimeMillis(),
        )
        history.add(0, entry)
        while (history.size > 250) history.removeAt(history.lastIndex)
        repository.save(history.toList())
    }

    fun deleteHistory(id: Long) {
        val index = history.indexOfFirst { it.id == id }
        if (index >= 0) {
            history.removeAt(index)
            repository.save(history.toList())
        }
    }

    fun clearHistory() {
        history.clear()
        repository.save(emptyList())
    }

    fun restoreHistory(entry: HistoryEntry) {
        expression = internalNumber(entry.rawValue)
        displayText = entry.result.ifBlank { NumberFormatter.format(entry.rawValue) }
        expressionLine = entry.expression
        lastValue = entry.rawValue
        editing = false
        evaluated = true
        errorState = false
        repeatOperator = findLastTopLevelOperator(entry.expression)
        repeatOperand = repeatOperator?.let { operator ->
            val index = entry.expression.lastIndexOf(operator)
            entry.expression.substring(index + 1)
        }
        publish()
    }

    // -------------------------------------------------------------- settings

    fun toggleAngleMode() {
        angleMode = if (angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        preferences.edit().putString(KEY_ANGLE, angleMode.name).apply()
        if (!evaluated && expression.isNotEmpty()) refresh() else publish()
    }

    fun toggleScientific() {
        scientific = !scientific
        preferences.edit().putBoolean(KEY_SCIENTIFIC, scientific).apply()
        publish()
    }

    companion object {
        private const val PREFS = "openui_calculator"
        private const val KEY_ANGLE = "angle_mode"
        private const val KEY_SCIENTIFIC = "scientific"
        private const val KEY_THEME = "app_theme"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_MONET = "monet_enabled"
        private const val KEY_BACKGROUND_KIND = "background_kind"
        private const val KEY_BACKGROUND_URI = "background_uri"

        private val MULTI_CHAR_TOKENS = listOf(
            "sin(", "cos(", "tan(", "log(", "ln(", "abs(", "e^(", "√(", "1÷",
        )
    }
}
