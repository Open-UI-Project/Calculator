package org.openui.calculator.math

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * Locale-independent formatting used by the calculator UI:
 * thousands are grouped with a narrow no-break space, the decimal separator
 * is a comma, minus is the typographic minus sign.
 *
 * Kept deliberately allocation-light (no DecimalFormat/ICU) so the app stays
 * tiny and fast even on low-end devices.
 */
object NumberFormatter {

    const val GROUP = '\u202F'
    const val DECIMAL = ','
    const val MINUS = '\u2212'

    /** Upper bound before switching to scientific notation. */
    private const val UPPER = 1e15

    /** Lower bound (absolute) before switching to scientific notation. */
    private const val LOWER = 1e-9

    fun format(value: Double, significantDigits: Int = 12): String {
        if (value.isNaN()) return "NaN"
        if (value.isInfinite()) return if (value > 0) "∞" else "${MINUS}∞"
        if (value == 0.0) return "0"
        val magnitude = abs(value)
        if (magnitude >= UPPER || magnitude < LOWER) return scientific(value)
        val plain = BigDecimal(value)
            .round(MathContext(significantDigits, RoundingMode.HALF_UP))
            .stripTrailingZeros()
            .toPlainString()
        return groupPlain(plain)
    }

    /** Formats a number that the user is typing (keeps a trailing separator). */
    fun formatInput(raw: String): String {
        if (raw.isEmpty()) return "0"
        if (raw == "-" || raw == MINUS.toString()) return MINUS.toString()
        if (raw.contains('e') || raw.contains('E')) {
            val parsed = raw.toDoubleOrNull() ?: return raw
            return format(parsed)
        }
        val negative = raw.startsWith("-") || raw.startsWith(MINUS)
        val body = if (negative) raw.substring(1) else raw
        val dot = body.indexOf('.')
        val intPart = if (dot >= 0) body.substring(0, dot) else body
        val fraction = if (dot >= 0) body.substring(dot + 1) else null
        val builder = StringBuilder()
        if (negative) builder.append(MINUS)
        builder.append(groupDigits(intPart.ifEmpty { "0" }))
        if (fraction != null) {
            builder.append(DECIMAL)
            builder.append(fraction)
        }
        return builder.toString()
    }

    /**
     * Formats a whole expression for the little preview line: every numeric
     * literal gets grouping and a comma decimal separator, operators become
     * the pretty × ÷ − glyphs.
     */
    fun formatExpression(expression: String): String {
        if (expression.isEmpty()) return ""
        val out = StringBuilder(expression.length + 8)
        var i = 0
        while (i < expression.length) {
            val c = expression[i]
            if (c.isDigit()) {
                val start = i
                while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) i++
                // Optional scientific exponent produced by Double.toString().
                if (i < expression.length && (expression[i] == 'E' || expression[i] == 'e') &&
                    i + 1 < expression.length && (expression[i + 1].isDigit() ||
                        expression[i + 1] == '+' || expression[i + 1] == MINUS || expression[i + 1] == '-')
                ) {
                    i++
                    if (i < expression.length && (expression[i] == '+' || expression[i] == MINUS || expression[i] == '-')) i++
                    while (i < expression.length && expression[i].isDigit()) i++
                }
                out.append(formatInput(expression.substring(start, i)))
                continue
            }
            when (c) {
                '-' -> out.append(MINUS)
                '*' -> out.append('×')
                '/' -> out.append('÷')
                else -> out.append(c)
            }
            i++
        }
        return out.toString()
    }

    /** Converts a displayed value back to the internal literal representation. */
    fun toInternal(display: String): String =
        display.replace(GROUP.toString(), "").replace(DECIMAL, '.').replace(MINUS, '-')

    fun isNumberLiteral(expression: String): Boolean {
        if (expression.isEmpty()) return false
        var i = 0
        if (expression[0] == '-' || expression[0] == MINUS) i = 1
        if (i >= expression.length) return false
        var digits = 0
        var dots = 0
        while (i < expression.length) {
            when {
                expression[i].isDigit() -> digits++
                expression[i] == '.' -> dots++
                else -> return false
            }
            i++
        }
        return digits > 0 && dots <= 1
    }

    private fun scientific(value: Double): String {
        val exponent = floor(log10(abs(value))).toInt()
        val mantissa = value / 10.0.pow(exponent)
        val mantissaText = BigDecimal(mantissa)
            .round(MathContext(6, RoundingMode.HALF_UP))
            .stripTrailingZeros()
            .toPlainString()
            .replace('.', DECIMAL)
        val sign = if (exponent >= 0) "+" else MINUS.toString()
        return "${mantissaText}e$sign${abs(exponent)}"
    }

    private fun groupPlain(plain: String): String {
        val negative = plain.startsWith("-")
        val body = if (negative) plain.substring(1) else plain
        val dot = body.indexOf('.')
        val intPart = if (dot >= 0) body.substring(0, dot) else body
        val fraction = if (dot >= 0) body.substring(dot + 1) else null
        val builder = StringBuilder()
        if (negative) builder.append(MINUS)
        builder.append(groupDigits(intPart))
        if (!fraction.isNullOrEmpty()) {
            builder.append(DECIMAL)
            builder.append(fraction)
        }
        return builder.toString()
    }

    private fun groupDigits(digits: String): String {
        if (digits.length <= 3) return digits
        val builder = StringBuilder(digits.length + digits.length / 3)
        for (index in digits.indices) {
            if (index > 0 && (digits.length - index) % 3 == 0) builder.append(GROUP)
            builder.append(digits[index])
        }
        return builder.toString()
    }
}
