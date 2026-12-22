package org.openui.calculator.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigInteger

class BaseConverterTest {

    @Test
    fun parsesHexAndFormatsBack() {
        assertEquals(255, parseValue("FF", 16).toInt())
        assertEquals("FF", formatPlain(parseValue("FF", 16), 16))
        assertEquals("377", formatPlain(BigInteger.valueOf(255), 8))
        assertEquals("11111111", formatPlain(BigInteger.valueOf(255), 2))
    }

    @Test
    fun groupsBinaryAndHex() {
        assertEquals("1111\u202F1111", displayValue(BigInteger.valueOf(255), 2))
        assertEquals("FF", displayValue(BigInteger.valueOf(255), 16))
        assertEquals("1\u202F1111\u202F1111", displayValue(BigInteger.valueOf(511), 2))
    }

    @Test
    fun rejectsDigitsNotAllowedInBase() {
        assertEquals("1", appendDigit("1", '2', 2))
        assertEquals("1", appendDigit("1", '8', 8))
        assertEquals("A", appendDigit("0", 'A', 16))
        assertEquals("1A", appendDigit("1", 'A', 16))
    }

    @Test
    fun supportsNegativeAndBackspace() {
        assertEquals("-255", toggleSign("255"))
        assertEquals("255", toggleSign("-255"))
        assertEquals("25", backspace("255"))
        assertEquals("0", backspace("5"))
        assertEquals("0", backspace("-"))
    }

    @Test
    fun doubleZeroAppendsOnlyAfterNumber() {
        assertEquals("500", appendDoubleZero("5", 10))
        assertEquals("0", appendDoubleZero("0", 10))
        assertEquals("100", appendDoubleZero("1", 2))
    }

    @Test
    fun displayInputGroupsDigits() {
        assertEquals("1\u202F0000\u202F0000", displayInput("100000000", 2))
        assertEquals("255", displayInput("255", 10))
    }
}
