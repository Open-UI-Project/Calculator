package org.openui.calculator.units

import androidx.annotation.StringRes
import org.openui.calculator.R
import kotlin.math.PI

/**
 * One measurable unit. Conversions go through a per-category base unit,
 * which keeps the model simple and branch-free at runtime.
 */
data class UnitDef(
    val id: String,
    @StringRes val nameRes: Int,
    val symbol: String,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double,
) {
    fun convertTo(value: Double, target: UnitDef): Double = target.fromBase(toBase(value))
}

data class UnitCategory(
    val id: String,
    @StringRes val nameRes: Int,
    val units: List<UnitDef>,
)

object UnitCatalog {

    private fun linear(
        id: String,
        @StringRes nameRes: Int,
        symbol: String,
        factor: Double,
        offset: Double = 0.0,
    ): UnitDef {
        require(factor != 0.0)
        return UnitDef(
            id = id,
            nameRes = nameRes,
            symbol = symbol,
            toBase = { value -> value * factor + offset },
            fromBase = { value -> (value - offset) / factor },
        )
    }

    val categories: List<UnitCategory> = listOf(
        UnitCategory(
            id = "area",
            nameRes = R.string.cat_area,
            units = listOf(
                linear("m2", R.string.unit_m2, "m²", 1.0),
                linear("km2", R.string.unit_km2, "km²", 1e6),
                linear("cm2", R.string.unit_cm2, "cm²", 1e-4),
                linear("mm2", R.string.unit_mm2, "mm²", 1e-6),
                linear("ha", R.string.unit_ha, "ha", 10_000.0),
                linear("acre", R.string.unit_acre, "ac", 4046.8564224),
                linear("ft2", R.string.unit_ft2, "ft²", 0.09290304),
                linear("in2", R.string.unit_in2, "in²", 0.00064516),
                linear("yd2", R.string.unit_yd2, "yd²", 0.83612736),
                linear("mi2", R.string.unit_mi2, "mi²", 2_589_988.110336),
            ),
        ),
        UnitCategory(
            id = "length",
            nameRes = R.string.cat_length,
            units = listOf(
                linear("m", R.string.unit_m, "m", 1.0),
                linear("km", R.string.unit_km, "km", 1000.0),
                linear("cm", R.string.unit_cm, "cm", 0.01),
                linear("mm", R.string.unit_mm, "mm", 0.001),
                linear("mi", R.string.unit_mi, "mi", 1609.344),
                linear("yd", R.string.unit_yd, "yd", 0.9144),
                linear("ft", R.string.unit_ft, "ft", 0.3048),
                linear("in", R.string.unit_in, "in", 0.0254),
                linear("nmi", R.string.unit_nmi, "nmi", 1852.0),
            ),
        ),
        UnitCategory(
            id = "temperature",
            nameRes = R.string.cat_temperature,
            units = listOf(
                linear("c", R.string.unit_c, "°C", 1.0),
                linear("f", R.string.unit_f, "°F", 5.0 / 9.0, -32.0 * 5.0 / 9.0),
                linear("k", R.string.unit_k, "K", 1.0, -273.15),
                linear("r", R.string.unit_r, "°R", 5.0 / 9.0, -273.15),
            ),
        ),
        UnitCategory(
            id = "volume",
            nameRes = R.string.cat_volume,
            units = listOf(
                linear("l", R.string.unit_l, "L", 0.001),
                linear("ml", R.string.unit_ml, "mL", 1e-6),
                linear("m3", R.string.unit_m3, "m³", 1.0),
                linear("cm3", R.string.unit_cm3, "cm³", 1e-6),
                linear("galus", R.string.unit_galus, "gal", 0.003785411784),
                linear("galuk", R.string.unit_galuk, "gal", 0.00454609),
                linear("qtus", R.string.unit_qtus, "qt", 0.000946352946),
                linear("ptus", R.string.unit_ptus, "pt", 0.000473176473),
                linear("flozus", R.string.unit_flozus, "fl oz", 2.95735295625e-5),
                linear("cupus", R.string.unit_cupus, "cup", 0.0002365882365),
            ),
        ),
        UnitCategory(
            id = "mass",
            nameRes = R.string.cat_mass,
            units = listOf(
                linear("kg", R.string.unit_kg, "kg", 1.0),
                linear("g", R.string.unit_g, "g", 0.001),
                linear("mg", R.string.unit_mg, "mg", 1e-6),
                linear("t", R.string.unit_t, "t", 1000.0),
                linear("lb", R.string.unit_lb, "lb", 0.45359237),
                linear("oz", R.string.unit_oz, "oz", 0.028349523125),
                linear("st", R.string.unit_st, "st", 6.35029318),
                linear("ct", R.string.unit_ct, "ct", 0.0002),
            ),
        ),
        UnitCategory(
            id = "time",
            nameRes = R.string.cat_time,
            units = listOf(
                linear("s", R.string.unit_s, "s", 1.0),
                linear("ms", R.string.unit_ms, "ms", 0.001),
                linear("min", R.string.unit_min, "min", 60.0),
                linear("h", R.string.unit_h, "h", 3600.0),
                linear("day", R.string.unit_day, "d", 86_400.0),
                linear("week", R.string.unit_week, "wk", 604_800.0),
                linear("month", R.string.unit_month, "mo", 2_629_800.0),
                linear("year", R.string.unit_year, "y", 31_557_600.0),
            ),
        ),
        UnitCategory(
            id = "speed",
            nameRes = R.string.cat_speed,
            units = listOf(
                linear("mps", R.string.unit_mps, "m/s", 1.0),
                linear("kmh", R.string.unit_kmh, "km/h", 1.0 / 3.6),
                linear("mph", R.string.unit_mph, "mph", 0.44704),
                linear("knot", R.string.unit_knot, "kn", 0.5144444444444445),
                linear("fps", R.string.unit_fps, "ft/s", 0.3048),
            ),
        ),
        UnitCategory(
            id = "pressure",
            nameRes = R.string.cat_pressure,
            units = listOf(
                linear("pa", R.string.unit_pa, "Pa", 1.0),
                linear("kpa", R.string.unit_kpa, "kPa", 1000.0),
                linear("bar", R.string.unit_bar, "bar", 100_000.0),
                linear("atm", R.string.unit_atm, "atm", 101_325.0),
                linear("mmhg", R.string.unit_mmhg, "mmHg", 133.322387415),
                linear("psi", R.string.unit_psi, "psi", 6894.757293168),
            ),
        ),
        UnitCategory(
            id = "data",
            nameRes = R.string.cat_data,
            units = listOf(
                linear("bit", R.string.unit_bit, "bit", 0.125),
                linear("byte", R.string.unit_byte, "B", 1.0),
                linear("kb", R.string.unit_kb, "KB", 1000.0),
                linear("mb", R.string.unit_mb, "MB", 1e6),
                linear("gb", R.string.unit_gb, "GB", 1e9),
                linear("tb", R.string.unit_tb, "TB", 1e12),
                linear("kib", R.string.unit_kib, "KiB", 1024.0),
                linear("mib", R.string.unit_mib, "MiB", 1_048_576.0),
                linear("gib", R.string.unit_gib, "GiB", 1_073_741_824.0),
                linear("tib", R.string.unit_tib, "TiB", 1_099_511_627_776.0),
            ),
        ),
        UnitCategory(
            id = "energy",
            nameRes = R.string.cat_energy,
            units = listOf(
                linear("j", R.string.unit_j, "J", 1.0),
                linear("kj", R.string.unit_kj, "kJ", 1000.0),
                linear("cal", R.string.unit_cal, "cal", 4.184),
                linear("kcal", R.string.unit_kcal, "kcal", 4184.0),
                linear("wh", R.string.unit_wh, "Wh", 3600.0),
                linear("kwh", R.string.unit_kwh, "kWh", 3.6e6),
                linear("ev", R.string.unit_ev, "eV", 1.602176634e-19),
                linear("btu", R.string.unit_btu, "BTU", 1055.05585262),
            ),
        ),
        UnitCategory(
            id = "power",
            nameRes = R.string.cat_power,
            units = listOf(
                linear("w", R.string.unit_w, "W", 1.0),
                linear("kw", R.string.unit_kw, "kW", 1000.0),
                linear("mw", R.string.unit_mw, "MW", 1e6),
                linear("hp", R.string.unit_hp, "hp", 745.6998715822702),
                linear("ps", R.string.unit_ps, "PS", 735.49875),
            ),
        ),
        UnitCategory(
            id = "angle",
            nameRes = R.string.cat_angle,
            units = listOf(
                linear("deg", R.string.unit_deg, "°", 1.0),
                linear("rad", R.string.unit_rad, "rad", 180.0 / PI),
                linear("grad", R.string.unit_grad, "grad", 0.9),
                linear("turn", R.string.unit_turn, "turn", 360.0),
            ),
        ),
    )

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double = from.convertTo(value, to)
}
