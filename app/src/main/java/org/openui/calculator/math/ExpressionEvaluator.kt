package org.openui.calculator.math

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleMode { DEG, RAD }

enum class EvalError { GENERIC, DIVISION_BY_ZERO }

sealed interface EvalResult {
    data class Value(val value: Double) : EvalResult
    data object Incomplete : EvalResult
    data class Error(val kind: EvalError) : EvalResult
}

/**
 * Small, dependency-free recursive-descent evaluator.
 *
 * Supports: + − × ÷ ^ %, parentheses, sin cos tan ln log √ abs exp, π, e,
 * postfix square (²) and contextual percent
 * (200 + 10% → 220, 200 × 10% → 20).
 */
class ExpressionEvaluator {

    fun evaluate(expression: String, angleMode: AngleMode = AngleMode.DEG): EvalResult {
        if (expression.isBlank()) return EvalResult.Incomplete
        val parser = Parser(tokenize(expression), angleMode)
        return try {
            val result = parser.parseExpression()
            if (!parser.atEnd()) {
                EvalResult.Error(EvalError.GENERIC)
            } else {
                val value = result.normalized()
                if (value.isNaN()) EvalResult.Error(EvalError.GENERIC) else EvalResult.Value(value)
            }
        } catch (_: IncompleteExpression) {
            EvalResult.Incomplete
        } catch (_: ArithmeticException) {
            EvalResult.Error(EvalError.DIVISION_BY_ZERO)
        } catch (_: IllegalArgumentException) {
            EvalResult.Error(EvalError.GENERIC)
        }
    }

    /** Appends the missing closing parentheses. */
    fun balance(expression: String): String {
        var open = 0
        for (c in expression) {
            if (c == '(') open++
            if (c == ')') open--
        }
        return if (open > 0) expression + ")".repeat(open) else expression
    }

    /** Drops trailing operators so "5+" behaves like "5" on "=". */
    fun trimTrailingOperators(expression: String): String {
        var end = expression.length
        while (end > 0) {
            val c = expression[end - 1]
            if (c == '+' || c == '−' || c == '-' || c == '×' || c == '÷' || c == '*' || c == '/' || c == '^') {
                end--
            } else {
                break
            }
        }
        return expression.substring(0, end)
    }

    private enum class Type {
        NUMBER, PLUS, MINUS, MUL, DIV, POWER, LPAREN, RPAREN, FUNCTION, CONSTANT, PERCENT, SQUARE, END
    }

    private data class Token(val type: Type, val text: String = "", val number: Double = 0.0)

    private fun tokenize(expression: String): List<Token> {
        val tokens = ArrayList<Token>(expression.length)
        var i = 0
        while (i < expression.length) {
            val c = expression[i]
            when {
                c.isWhitespace() || c == NumberFormatter.GROUP -> i++

                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < expression.length && (expression[i].isDigit() || expression[i] == '.')) i++
                    // Scientific exponent, e.g. 1.5E18 produced by Double.toString().
                    if (i < expression.length && (expression[i] == 'E' || expression[i] == 'e') &&
                        i + 1 < expression.length &&
                        (expression[i + 1].isDigit() || expression[i + 1] == '+' ||
                            expression[i + 1] == '-' || expression[i + 1] == NumberFormatter.MINUS)
                    ) {
                        val save = i
                        i++
                        if (expression[i] == '+' || expression[i] == '-' || expression[i] == NumberFormatter.MINUS) i++
                        if (i < expression.length && expression[i].isDigit()) {
                            while (i < expression.length && expression[i].isDigit()) i++
                        } else {
                            i = save
                        }
                    }
                    val raw = expression.substring(start, i).replace(NumberFormatter.MINUS, '-')
                    val normalized = if (raw.startsWith('.')) "0$raw" else raw
                    val value = normalized.toDoubleOrNull() ?: throw IllegalArgumentException("bad number")
                    tokens += Token(Type.NUMBER, number = value)
                }

                c == 'π' -> { tokens += Token(Type.CONSTANT, "pi"); i++ }
                c == '√' -> { tokens += Token(Type.FUNCTION, "sqrt"); i++ }

                c.isLetter() -> {
                    val start = i
                    while (i < expression.length && expression[i].isLetter()) i++
                    when (val word = expression.substring(start, i).lowercase()) {
                        "sin", "cos", "tan", "ln", "log", "abs", "exp" -> tokens += Token(Type.FUNCTION, word)
                        "e" -> tokens += Token(Type.CONSTANT, "e")
                        else -> throw IllegalArgumentException("unknown symbol $word")
                    }
                }

                c == '+' -> { tokens += Token(Type.PLUS); i++ }
                c == '-' || c == NumberFormatter.MINUS -> { tokens += Token(Type.MINUS); i++ }
                c == '×' || c == '*' -> { tokens += Token(Type.MUL); i++ }
                c == '÷' || c == '/' -> { tokens += Token(Type.DIV); i++ }
                c == '^' -> { tokens += Token(Type.POWER); i++ }
                c == '(' -> { tokens += Token(Type.LPAREN); i++ }
                c == ')' -> { tokens += Token(Type.RPAREN); i++ }
                c == '%' -> { tokens += Token(Type.PERCENT); i++ }
                c == '²' -> { tokens += Token(Type.SQUARE); i++ }
                else -> throw IllegalArgumentException("unknown char $c")
            }
        }
        tokens += Token(Type.END)
        return tokens
    }

    private class IncompleteExpression : RuntimeException()

    private data class Value(val value: Double, val isPercent: Boolean = false) {
        fun normalized(): Double = if (isPercent) value / 100.0 else value
    }

    private class Parser(private val tokens: List<Token>, private val angleMode: AngleMode) {
        private var index = 0

        private fun peek(): Token = tokens[index]

        private fun next(): Token = tokens[index++]

        fun atEnd(): Boolean = peek().type == Type.END

        fun parseExpression(): Value {
            var left = parseTerm()
            while (true) {
                val token = peek()
                if (token.type != Type.PLUS && token.type != Type.MINUS) break
                next()
                val right = parseTerm()
                val leftValue = left.normalized()
                val rightValue = if (right.isPercent) leftValue * right.value / 100.0 else right.normalized()
                left = Value(if (token.type == Type.PLUS) leftValue + rightValue else leftValue - rightValue)
            }
            return left
        }

        private fun parseTerm(): Value {
            var left = parsePower()
            while (true) {
                val token = peek()
                if (token.type != Type.MUL && token.type != Type.DIV) {
                    if (startsPrimary(token)) {
                        val right = parsePower()
                        left = Value(left.normalized() * right.normalized())
                        continue
                    }
                    break
                }
                next()
                val right = parsePower()
                val leftValue = left.normalized()
                val rightValue = right.normalized()
                left = if (token.type == Type.MUL) {
                    Value(leftValue * rightValue)
                } else {
                    if (rightValue == 0.0) throw ArithmeticException("division by zero")
                    Value(leftValue / rightValue)
                }
            }
            return left
        }

        private fun parsePower(): Value {
            val base = parseUnary()
            if (peek().type == Type.POWER) {
                next()
                val exponent = parsePower()
                return Value(Math.pow(base.normalized(), exponent.normalized()))
            }
            return base
        }

        private fun parseUnary(): Value {
            val token = peek()
            if (token.type == Type.MINUS) {
                next()
                val value = parseUnary()
                return Value(-value.value, value.isPercent)
            }
            if (token.type == Type.PLUS) {
                next()
                return parseUnary()
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Value {
            var value = parsePrimary()
            while (true) {
                when (peek().type) {
                    Type.SQUARE -> {
                        next()
                        val normalized = value.normalized()
                        value = Value(normalized * normalized)
                    }
                    Type.PERCENT -> {
                        next()
                        value = Value(value.value, true)
                    }
                    else -> return value
                }
            }
        }

        private fun parsePrimary(): Value {
            val token = next()
            return when (token.type) {
                Type.NUMBER -> Value(token.number)
                Type.CONSTANT -> Value(if (token.text == "pi") PI else Math.E)
                Type.LPAREN -> {
                    val value = parseExpression()
                    if (peek().type == Type.RPAREN) next()
                    Value(value.normalized())
                }
                Type.FUNCTION -> parseFunction(token.text)
                Type.END, Type.RPAREN -> throw IncompleteExpression()
                else -> throw IllegalArgumentException("unexpected token")
            }
        }

        private fun parseFunction(name: String): Value {
            if (peek().type != Type.LPAREN) {
                val argument = parsePower().normalized()
                return Value(applyFunction(name, argument))
            }
            next()
            val argument = parseExpression().normalized()
            if (peek().type == Type.RPAREN) next()
            return Value(applyFunction(name, argument))
        }

        private fun applyFunction(name: String, argument: Double): Double = when (name) {
            "sin" -> sin(toRadians(argument))
            "cos" -> cos(toRadians(argument))
            "tan" -> tan(toRadians(argument))
            "ln" -> ln(argument)
            "log" -> log10(argument)
            "abs" -> abs(argument)
            "sqrt" -> sqrt(argument)
            "exp" -> Math.exp(argument)
            else -> throw IllegalArgumentException("unknown function")
        }

        private fun toRadians(value: Double): Double =
            if (angleMode == AngleMode.DEG) value * PI / 180.0 else value

        private fun startsPrimary(token: Token): Boolean = when (token.type) {
            Type.NUMBER, Type.CONSTANT, Type.FUNCTION, Type.LPAREN -> true
            else -> false
        }
    }
}
