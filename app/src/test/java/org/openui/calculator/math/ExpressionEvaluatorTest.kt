package org.openui.calculator.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionEvaluatorTest {

    private val evaluator = ExpressionEvaluator()

    private fun value(expression: String, mode: AngleMode = AngleMode.DEG): Double {
        val result = evaluator.evaluate(expression, mode)
        assertTrue("Expected value for '$expression', got $result", result is EvalResult.Value)
        return (result as EvalResult.Value).value
    }

    @Test
    fun respectsMultiplicationPrecedence() {
        assertEquals(14.0, value("2+3×4"), 1e-9)
    }

    @Test
    fun handlesParentheses() {
        assertEquals(20.0, value("(2+3)×4"), 1e-9)
    }

    @Test
    fun contextualPercentWithAddition() {
        assertEquals(220.0, value("200+10%"), 1e-9)
    }

    @Test
    fun contextualPercentWithSubtraction() {
        assertEquals(180.0, value("200−10%"), 1e-9)
    }

    @Test
    fun contextualPercentWithMultiplication() {
        assertEquals(20.0, value("200×10%"), 1e-9)
    }

    @Test
    fun standalonePercent() {
        assertEquals(0.1, value("10%"), 1e-9)
    }

    @Test
    fun postfixSquare() {
        assertEquals(49.0, value("7²"), 1e-9)
    }

    @Test
    fun powerIsRightAssociative() {
        assertEquals(512.0, value("2^3^2"), 1e-9)
    }

    @Test
    fun squareRoot() {
        assertEquals(3.0, value("√(9)"), 1e-9)
    }

    @Test
    fun sineInDegrees() {
        assertEquals(0.5, value("sin(30)"), 1e-9)
    }

    @Test
    fun sineInRadians() {
        assertEquals(0.0, value("sin(0)", AngleMode.RAD), 1e-9)
        assertEquals(0.5, value("sin(π÷6)", AngleMode.RAD), 1e-9)
    }

    @Test
    fun reciprocalWrapping() {
        assertEquals(0.2, value("1÷(5)"), 1e-9)
    }

    @Test
    fun absoluteValue() {
        assertEquals(5.0, value("abs(−5)"), 1e-9)
    }

    @Test
    fun exponential() {
        assertEquals(Math.E, value("e^(1)"), 1e-9)
    }

    @Test
    fun implicitMultiplicationBeforeConstants() {
        assertEquals(2 * Math.PI, value("2π"), 1e-9)
    }

    @Test
    fun trailingOperatorIsIncomplete() {
        assertTrue(evaluator.evaluate("5+") is EvalResult.Incomplete)
        assertTrue(evaluator.evaluate("sin(") is EvalResult.Incomplete)
    }

    @Test
    fun divisionByZeroIsAnError() {
        assertTrue(evaluator.evaluate("5÷0") is EvalResult.Error)
    }

    @Test
    fun balancingClosesParentheses() {
        assertEquals("2×(3+2)", evaluator.balance("2×(3+2"))
        assertEquals(10.0, value(evaluator.balance("2×(3+2")), 1e-9)
    }

    @Test
    fun trimsTrailingOperators() {
        assertEquals("2+3", evaluator.trimTrailingOperators("2+3×"))
        assertEquals("2+3", evaluator.trimTrailingOperators("2+3−+×÷"))
    }
}
