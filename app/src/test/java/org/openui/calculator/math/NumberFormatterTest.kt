package org.openui.calculator.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberFormatterTest {

    @Test
    fun groupsThousandsWithNarrowSpaceAndComma() {
        assertEquals("4${NumberFormatter.GROUP}046,8564224", NumberFormatter.format(4046.8564224))
        assertEquals("1${NumberFormatter.GROUP}234${NumberFormatter.GROUP}567", NumberFormatter.format(1_234_567.0))
    }

    @Test
    fun usesTypographicMinus() {
        assertEquals("${NumberFormatter.MINUS}0,5", NumberFormatter.format(-0.5))
    }

    @Test
    fun formatsTypedInputWithTrailingSeparator() {
        assertEquals("1${NumberFormatter.GROUP}234${NumberFormatter.GROUP}567,89", NumberFormatter.formatInput("1234567.89"))
        assertEquals("0,", NumberFormatter.formatInput("0."))
        assertEquals("0,5", NumberFormatter.formatInput("0.5"))
    }

    @Test
    fun formatsWholeExpressions() {
        assertEquals(
            "1${NumberFormatter.GROUP}234+56×7",
            NumberFormatter.formatExpression("1234+56×7"),
        )
        assertEquals("2−3", NumberFormatter.formatExpression("2-3"))
    }

    @Test
    fun roundsToOneThird() {
        assertEquals("0,333333333333", NumberFormatter.format(1.0 / 3.0))
    }

    @Test
    fun fallsBackToScientificForHugeValues() {
        assertTrue(NumberFormatter.format(1e16).contains("e+16"))
    }

    @Test
    fun detectsNumberLiterals() {
        assertTrue(NumberFormatter.isNumberLiteral("1234.5"))
        assertTrue(NumberFormatter.isNumberLiteral("-12"))
        assertFalse(NumberFormatter.isNumberLiteral("12+3"))
        assertFalse(NumberFormatter.isNumberLiteral(""))
    }
}
