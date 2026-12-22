package org.openui.calculator.units

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitCatalogTest {

    private fun unit(categoryId: String, unitId: String): UnitDef {
        val category = UnitCatalog.categories.first { it.id == categoryId }
        val unit = category.units.firstOrNull { it.id == unitId }
        assertNotNull("Unit $unitId not found in $categoryId", unit)
        return unit!!
    }

    private fun convert(categoryId: String, fromId: String, toId: String, value: Double): Double =
        UnitCatalog.convert(value, unit(categoryId, fromId), unit(categoryId, toId))

    @Test
    fun acresToSquareMeters() {
        assertEquals(4046.8564224, convert("area", "acre", "m2", 1.0), 1e-9)
    }

    @Test
    fun celsiusToFahrenheit() {
        assertEquals(212.0, convert("temperature", "c", "f", 100.0), 1e-9)
    }

    @Test
    fun fahrenheitToCelsius() {
        assertEquals(0.0, convert("temperature", "f", "c", 32.0), 1e-9)
    }

    @Test
    fun kelvinToCelsius() {
        assertEquals(0.0, convert("temperature", "k", "c", 273.15), 1e-9)
    }

    @Test
    fun kilometersToMiles() {
        assertEquals(1.0, convert("length", "km", "mi", 1.609344), 1e-9)
    }

    @Test
    fun megabytesToMebibytes() {
        assertEquals(1_000_000.0 / 1_048_576.0, convert("data", "mb", "mib", 1.0), 1e-12)
    }

    @Test
    fun piRadiansIsHalfTurn() {
        assertEquals(180.0, convert("angle", "rad", "deg", Math.PI), 1e-9)
    }

    @Test
    fun roundTripLengthConversion() {
        val meters = convert("length", "mi", "m", 3.5)
        assertEquals(3.5, convert("length", "m", "mi", meters), 1e-12)
    }

    @Test
    fun categoriesAreWellFormedAndRoundTrip() {
        UnitCatalog.categories.forEach { category ->
            assertTrue("Category ${category.id} needs at least two units", category.units.size >= 2)
            assertEquals(
                "Duplicate unit ids in ${category.id}",
                category.units.size,
                category.units.map { it.id }.toSet().size,
            )
            category.units.forEach { unit ->
                val base = unit.toBase(12.5)
                assertEquals(12.5, unit.fromBase(base), 1e-9)
            }
        }
    }

    @Test
    fun acreFormattingMatchesSamsungExample() {
        val value = convert("area", "acre", "m2", 1.0)
        assertEquals("4${'\u202F'}046,8564224", org.openui.calculator.math.NumberFormatter.format(value))
    }
}
