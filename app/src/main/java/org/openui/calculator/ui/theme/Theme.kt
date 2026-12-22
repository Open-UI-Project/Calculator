package org.openui.calculator.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R

enum class AppTheme(val storageKey: String, val title: String) {
    OpenUI("openui", "Open UI"),
    Expressive("expressive", "Material 3 Expressive"),
    OnePlus("oneplus", "OnePlus"),
    Nothing("nothing", "Nothing");

    companion object {
        /** Maps persisted keys to a theme; `"oneui"` is the legacy pre-rename key. */
        fun fromKey(key: String?): AppTheme = when (key) {
            "oneui" -> OpenUI
            else -> entries.firstOrNull { it.storageKey == key } ?: OpenUI
        }
    }
}

enum class DisplayEmphasis { ResultFirst, ExpressionFirst }

/** Dark / light / follow-system preference, persisted in SharedPreferences. */
enum class ThemeMode(val storageKey: String, val titleRes: Int) {
    System("system", R.string.theme_mode_system),
    Dark("dark", R.string.theme_mode_dark),
    Light("light", R.string.theme_mode_light);

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: System
    }
}

/**
 * Every visual decision the app makes is represented here. Switching themes
 * swaps this object, so colours, key shapes, fonts, surfaces, borders and even
 * the display layout change everywhere at once.
 */
data class DesignTokens(
    val theme: AppTheme,
    val monet: Boolean,
    val isDark: Boolean,
    val background: Color,
    val backgroundGradient: List<Color>,
    val surface: Color,
    val surfacePressed: Color,
    val surfaceGradient: List<Color>,
    val panel: Color,
    val scientificSurface: Color,
    val scientificPressed: Color,
    val scientificGradient: List<Color>,
    val operatorSurface: Color,
    val operatorPressed: Color,
    val operatorGradient: List<Color>,
    val dangerSurface: Color,
    val dangerPressed: Color,
    val dangerGradient: List<Color>,
    /** Text/icon colour on clear/backspace keys. */
    val onDanger: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val digitText: Color,
    val operatorText: Color,
    val scientificText: Color,
    val accent: Color,
    val accentBright: Color,
    val accentDim: Color,
    val danger: Color,
    val divider: Color,
    val keyBorder: Color,
    val keyBorderWidth: Dp,
    val equalsBrush: Brush,
    val equalsText: Color,
    val keyShape: Shape,
    val functionShape: Shape,
    val equalsShape: Shape,
    val iconShape: Shape,
    val cardShape: Shape,
    val menuShape: Shape,
    val tabShape: Shape,
    val numberStyle: TextStyle,
    val expressionStyle: TextStyle,
    val digitStyle: TextStyle,
    val operatorStyle: TextStyle,
    val functionStyle: TextStyle,
    val titleStyle: TextStyle,
    val bodyStyle: TextStyle,
    val labelStyle: TextStyle,
    val displayEmphasis: DisplayEmphasis,
    val displayPrimaryMax: Float,
    val displaySecondaryMax: Float,
    val dotGrid: Boolean,
    val scrimAlpha: Float,
    /** Liquid-glass press glow, halo ring and gradient fill on keys. */
    val keyEffects: Boolean,
)

val LocalDesign = staticCompositionLocalOf<DesignTokens> {
    error("DesignTokens were not provided")
}

/** Builds the complete design language for the selected theme (+ optional Monet). */
fun buildDesign(context: Context, theme: AppTheme, monet: Boolean, dark: Boolean = true): DesignTokens {
    val dynamic = if (monet && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }.getOrNull()
    } else {
        null
    }

    val base = if (dark) {
        when (theme) {
            AppTheme.OpenUI -> openUiDesign()
            AppTheme.Expressive -> expressiveDesign()
            AppTheme.OnePlus -> onePlusDesign()
            AppTheme.Nothing -> nothingDesign()
        }
    } else {
        when (theme) {
            AppTheme.OpenUI -> openUiLight()
            AppTheme.Expressive -> expressiveLight()
            AppTheme.OnePlus -> onePlusLight()
            AppTheme.Nothing -> nothingLight()
        }
    }
    if (dynamic == null) return base

    val gradient = when (theme) {
        AppTheme.Expressive, AppTheme.OnePlus -> listOf(
            dynamic.surfaceContainerLow,
            dynamic.background,
        )
        else -> emptyList()
    }
    val surfaceGradient = when (theme) {
        AppTheme.Expressive, AppTheme.OnePlus -> listOf(
            dynamic.surfaceContainerHigh,
            dynamic.surfaceContainer,
        )
        AppTheme.Nothing -> emptyList()
        else -> emptyList()
    }
    return base.copy(
        monet = true,
        isDark = dark,
        background = dynamic.background,
        backgroundGradient = gradient,
        surface = dynamic.surfaceContainerHigh,
        surfacePressed = dynamic.surfaceContainerHighest,
        surfaceGradient = surfaceGradient,
        panel = dynamic.surfaceContainerHigh,
        scientificSurface = dynamic.surfaceContainer,
        scientificPressed = dynamic.surfaceContainerHighest,
        scientificGradient = surfaceGradient,
        operatorSurface = dynamic.secondaryContainer,
        operatorPressed = dynamic.secondaryContainer,
        operatorGradient = emptyList(),
        dangerSurface = dynamic.surfaceContainerHigh,
        dangerPressed = dynamic.surfaceContainerHighest,
        dangerGradient = emptyList(),
        onDanger = dynamic.onSurface,
        textPrimary = dynamic.onBackground,
        textSecondary = dynamic.onSurfaceVariant,
        textTertiary = dynamic.outline,
        digitText = dynamic.onSurface,
        operatorText = dynamic.onSecondaryContainer,
        scientificText = dynamic.onSurfaceVariant,
        accent = dynamic.primary,
        accentBright = dynamic.tertiary,
        accentDim = dynamic.primaryContainer,
        danger = dynamic.error,
        divider = dynamic.outlineVariant,
        keyBorder = dynamic.outline.copy(alpha = 0.35f),
        equalsBrush = Brush.linearGradient(listOf(dynamic.primary, dynamic.tertiary)),
        equalsText = dynamic.onPrimary,
        numberStyle = base.numberStyle,
        expressionStyle = base.expressionStyle,
    )
}

@Composable
fun OpenUICalculatorTheme(
    theme: AppTheme,
    monet: Boolean,
    dark: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val design = remember(theme, monet, dark, context) { buildDesign(context, theme, monet, dark) }
    val scheme = remember(design) {
        if (design.isDark) {
            darkColorScheme(
                primary = design.accent,
                onPrimary = design.equalsText,
                secondary = design.accentBright,
                onSecondary = contrastOn(design.accentBright),
                background = design.background,
                onBackground = design.textPrimary,
                surface = if (design.surface.alpha == 0f) design.panel else design.surface,
                onSurface = design.textPrimary,
                surfaceVariant = design.panel,
                onSurfaceVariant = design.textSecondary,
                surfaceContainer = design.panel,
                surfaceContainerHigh = design.panel,
                outline = design.divider,
                error = design.danger,
                onError = Color.White,
            )
        } else {
            lightColorScheme(
                primary = design.accent,
                onPrimary = design.equalsText,
                secondary = design.accentBright,
                onSecondary = contrastOn(design.accentBright),
                background = design.background,
                onBackground = design.textPrimary,
                surface = if (design.surface.alpha == 0f) design.panel else design.surface,
                onSurface = design.textPrimary,
                surfaceVariant = design.panel,
                onSurfaceVariant = design.textSecondary,
                surfaceContainer = design.panel,
                surfaceContainerHigh = design.panel,
                outline = design.divider,
                error = design.danger,
                onError = Color.White,
            )
        }
    }
    // Keep the status/navigation bar icons in sync with the resolved palette.
    val activity = context.findActivity()
    SideEffect {
        if (activity is ComponentActivity) {
            val style = if (design.isDark) {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT,
                )
            }
            activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        }
    }
    CompositionLocalProvider(LocalDesign provides design) {
        MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
    }
}

private fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

private fun openUiDesign(): DesignTokens {
    val sans = FontFamily.SansSerif
    return DesignTokens(
        theme = AppTheme.OpenUI,
        monet = false,
        isDark = true,
        background = Color.Black,
        backgroundGradient = emptyList(),
        surface = Color(0xFF1C1C1E),
        surfacePressed = Color(0xFF2A2238),
        surfaceGradient = emptyList(),
        panel = Color(0xFF232327),
        scientificSurface = Color(0xFF1A2030),
        scientificPressed = Color(0xFF2A2440),
        scientificGradient = emptyList(),
        operatorSurface = Color(0xFF1C1C1E),
        operatorPressed = Color(0xFF2A2238),
        operatorGradient = emptyList(),
        dangerSurface = Color(0xFF1C1C1E),
        dangerPressed = Color(0xFF2A2238),
        dangerGradient = emptyList(),
        onDanger = Color(0xFFFF7A7A),
        textPrimary = Color.White,
        textSecondary = Color(0xFF9A9AA0),
        textTertiary = Color(0xFF6E6E73),
        digitText = Color.White,
        operatorText = Color.White,
        scientificText = Color(0xFFD4D8E6),
        accent = Color(0xFF9B6CFF),
        accentBright = Color(0xFFC9B2FF),
        accentDim = Color(0xFF3A2A5C),
        danger = Color(0xFFFF7A7A),
        divider = Color(0xFF2C2C2E),
        keyBorder = Color.White.copy(alpha = 0.035f),
        keyBorderWidth = 1.dp,
        equalsBrush = Brush.verticalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))),
        equalsText = Color.White,
        keyShape = CircleShape,
        functionShape = RoundedCornerShape(percent = 50),
        equalsShape = CircleShape,
        iconShape = CircleShape,
        cardShape = RoundedCornerShape(20.dp),
        menuShape = RoundedCornerShape(20.dp),
        tabShape = RoundedCornerShape(percent = 50),
        numberStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light, letterSpacing = (-1.5).sp),
        expressionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
        digitStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light),
        operatorStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light),
        functionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal),
        titleStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 24.sp),
        bodyStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        labelStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 14.sp),
        displayEmphasis = DisplayEmphasis.ResultFirst,
        displayPrimaryMax = 64f,
        displaySecondaryMax = 20f,
        dotGrid = false,
        scrimAlpha = 0.62f,
        keyEffects = true,
    )
}

private fun expressiveDesign(): DesignTokens {
    val sans = FontFamily.SansSerif
    return DesignTokens(
        theme = AppTheme.Expressive,
        monet = false,
        isDark = true,
        background = Color(0xFF141218),
        backgroundGradient = emptyList(),
        surface = Color(0xFF2B2930),
        surfacePressed = Color(0xFF3B383E),
        surfaceGradient = emptyList(),
        panel = Color(0xFF211F26),
        scientificSurface = Color(0xFF211F26),
        scientificPressed = Color(0xFF2B2930),
        scientificGradient = emptyList(),
        operatorSurface = Color(0xFF4A4458),
        operatorPressed = Color(0xFF5D576B),
        operatorGradient = emptyList(),
        dangerSurface = Color(0xFF2B2930),
        dangerPressed = Color(0xFF3B383E),
        dangerGradient = emptyList(),
        onDanger = Color(0xFFE6E1E5),
        textPrimary = Color(0xFFE6E1E5),
        textSecondary = Color(0xFFCAC4D0),
        textTertiary = Color(0xFF938F99),
        digitText = Color(0xFFE6E1E5),
        operatorText = Color(0xFFE8DEF8),
        scientificText = Color(0xFFCAC4D0),
        accent = Color(0xFFD0BCFF),
        accentBright = Color(0xFFEADDFF),
        accentDim = Color(0xFF4F378B),
        danger = Color(0xFFF2B8B5),
        divider = Color(0xFF49454F),
        keyBorder = Color.Transparent,
        keyBorderWidth = 0.dp,
        equalsBrush = Brush.linearGradient(listOf(Color(0xFFD0BCFF), Color(0xFFD0BCFF))),
        equalsText = Color(0xFF381E72),
        keyShape = CircleShape,
        functionShape = CircleShape,
        equalsShape = CircleShape,
        iconShape = CircleShape,
        cardShape = RoundedCornerShape(28.dp),
        menuShape = RoundedCornerShape(16.dp),
        tabShape = CircleShape,
        numberStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light, letterSpacing = (-1.4).sp),
        expressionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
        digitStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = (-0.2).sp),
        operatorStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
        functionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
        titleStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 22.sp),
        bodyStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        labelStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 14.sp),
        displayEmphasis = DisplayEmphasis.ResultFirst,
        displayPrimaryMax = 72f,
        displaySecondaryMax = 22f,
        dotGrid = false,
        scrimAlpha = 0.68f,
        keyEffects = false,
    )
}

private fun onePlusDesign(): DesignTokens {
    val sans = FontFamily.SansSerif
    val surfaceGradient = listOf(Color(0xFF303030), Color(0xFF222222))
    return DesignTokens(
        theme = AppTheme.OnePlus,
        monet = false,
        isDark = true,
        background = Color(0xFF111111),
        backgroundGradient = listOf(Color(0xFF1B1B1B), Color(0xFF0D0D0D)),
        surface = Color(0xFF262626),
        surfacePressed = Color(0xFF343434),
        surfaceGradient = surfaceGradient,
        panel = Color(0xFF2A2A2A),
        scientificSurface = Color(0xFF262626),
        scientificPressed = Color(0xFF343434),
        scientificGradient = surfaceGradient,
        operatorSurface = Color(0xFF262626),
        operatorPressed = Color(0xFF343434),
        operatorGradient = surfaceGradient,
        dangerSurface = Color(0xFF262626),
        dangerPressed = Color(0xFF343434),
        dangerGradient = surfaceGradient,
        onDanger = Color(0xFFFF6B6B),
        textPrimary = Color(0xFFF5F5F5),
        textSecondary = Color(0xFF9A9A9A),
        textTertiary = Color(0xFF6F6F6F),
        digitText = Color(0xFFF5F5F5),
        operatorText = Color(0xFFF5F5F5),
        scientificText = Color(0xFFD0D0D0),
        accent = Color(0xFFFF8A66),
        accentBright = Color(0xFFFFB49B),
        accentDim = Color(0xFF4A2C24),
        danger = Color(0xFFFF6B6B),
        divider = Color(0xFF2E2E2E),
        keyBorder = Color.White.copy(alpha = 0.05f),
        keyBorderWidth = 1.dp,
        equalsBrush = Brush.linearGradient(listOf(Color(0xFFFFA184), Color(0xFFF27455))),
        equalsText = Color.White,
        keyShape = CircleShape,
        functionShape = CircleShape,
        equalsShape = CircleShape,
        iconShape = CircleShape,
        cardShape = RoundedCornerShape(18.dp),
        menuShape = RoundedCornerShape(22.dp),
        tabShape = RoundedCornerShape(percent = 50),
        numberStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light, letterSpacing = (-1.0).sp),
        expressionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light, letterSpacing = (-0.8).sp),
        digitStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light),
        operatorStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Light),
        functionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal),
        titleStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 24.sp),
        bodyStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        labelStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 14.sp),
        displayEmphasis = DisplayEmphasis.ExpressionFirst,
        displayPrimaryMax = 46f,
        displaySecondaryMax = 24f,
        dotGrid = false,
        scrimAlpha = 0.68f,
        keyEffects = true,
    )
}

private fun nothingDesign(): DesignTokens {
    val sans = FontFamily.SansSerif
    val serif = FontFamily.Serif
    return DesignTokens(
        theme = AppTheme.Nothing,
        monet = false,
        isDark = true,
        background = Color.Black,
        backgroundGradient = emptyList(),
        surface = Color(0xFF1C1C1C),
        surfacePressed = Color(0xFF2B2B2B),
        surfaceGradient = emptyList(),
        panel = Color(0xFF141414),
        scientificSurface = Color(0xFF1C1C1C),
        scientificPressed = Color(0xFF2B2B2B),
        scientificGradient = emptyList(),
        operatorSurface = Color(0xFFEDEDED),
        operatorPressed = Color(0xFFD6D6D6),
        operatorGradient = emptyList(),
        dangerSurface = Color(0xFFD71921),
        dangerPressed = Color(0xFFB3151C),
        dangerGradient = emptyList(),
        onDanger = Color.White,
        textPrimary = Color.White,
        textSecondary = Color(0xFF9E9E9E),
        textTertiary = Color(0xFF6B6B6B),
        digitText = Color.White,
        operatorText = Color.Black,
        scientificText = Color(0xFFEDEDED),
        accent = Color(0xFFD71921),
        accentBright = Color(0xFFFF3B30),
        accentDim = Color(0xFF3A0C0E),
        danger = Color(0xFFFF453A),
        divider = Color(0xFF242424),
        keyBorder = Color.Transparent,
        keyBorderWidth = 0.dp,
        equalsBrush = Brush.linearGradient(listOf(Color(0xFFD71921), Color(0xFFD71921))),
        equalsText = Color.White,
        keyShape = CircleShape,
        functionShape = CircleShape,
        equalsShape = CircleShape,
        iconShape = CircleShape,
        cardShape = RoundedCornerShape(26.dp),
        menuShape = RoundedCornerShape(24.dp),
        tabShape = CircleShape,
        numberStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = (-1.2).sp),
        expressionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
        digitStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
        operatorStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
        functionStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
        titleStyle = TextStyle(fontFamily = serif, fontWeight = FontWeight.Normal, fontSize = 26.sp),
        bodyStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp),
        labelStyle = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 14.sp),
        displayEmphasis = DisplayEmphasis.ResultFirst,
        displayPrimaryMax = 76f,
        displaySecondaryMax = 22f,
        dotGrid = false,
        scrimAlpha = 0.68f,
        keyEffects = false,
    )
}

private fun openUiLight(): DesignTokens = openUiDesign().copy(
    isDark = false,
    background = Color(0xFFF7F7F9),
    backgroundGradient = emptyList(),
    surface = Color(0xFFECECEF),
    surfacePressed = Color(0xFFE0DDF5),
    surfaceGradient = emptyList(),
    panel = Color(0xFFFFFFFF),
    scientificSurface = Color(0xFFE6EBF7),
    scientificPressed = Color(0xFFD5DDF2),
    scientificGradient = emptyList(),
    operatorSurface = Color(0xFFECECEF),
    operatorPressed = Color(0xFFE0DDF5),
    operatorGradient = emptyList(),
    dangerSurface = Color(0xFFECECEF),
    dangerPressed = Color(0xFFE0DDF5),
    dangerGradient = emptyList(),
    onDanger = Color(0xFFE5484D),
    textPrimary = Color(0xFF111113),
    textSecondary = Color(0xFF6A6A70),
    textTertiary = Color(0xFF9A9AA0),
    digitText = Color(0xFF111113),
    operatorText = Color(0xFF111113),
    scientificText = Color(0xFF2A3142),
    accent = Color(0xFF7C4DFF),
    accentBright = Color(0xFF5B2FD6),
    accentDim = Color(0xFFE9E0FF),
    danger = Color(0xFFD93A3A),
    divider = Color(0xFFE2E2E6),
    keyBorder = Color.Black.copy(alpha = 0.04f),
    equalsBrush = Brush.verticalGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))),
    equalsText = Color.White,
    scrimAlpha = 0.72f,
)

private fun expressiveLight(): DesignTokens = expressiveDesign().copy(
    isDark = false,
    background = Color(0xFFFEF7FF),
    backgroundGradient = emptyList(),
    surface = Color(0xFFECE6F0),
    surfacePressed = Color(0xFFE0D8E9),
    surfaceGradient = emptyList(),
    panel = Color(0xFFF3EDF7),
    scientificSurface = Color(0xFFF3EDF7),
    scientificPressed = Color(0xFFE8DEF8),
    scientificGradient = emptyList(),
    operatorSurface = Color(0xFFE8DEF8),
    operatorPressed = Color(0xFFDACFEA),
    operatorGradient = emptyList(),
    dangerSurface = Color(0xFFECE6F0),
    dangerPressed = Color(0xFFE0D8E9),
    dangerGradient = emptyList(),
    onDanger = Color(0xFF1D1B20),
    textPrimary = Color(0xFF1D1B20),
    textSecondary = Color(0xFF49454F),
    textTertiary = Color(0xFF79747E),
    digitText = Color(0xFF1D1B20),
    operatorText = Color(0xFF1D192B),
    scientificText = Color(0xFF49454F),
    accent = Color(0xFF6750A4),
    accentBright = Color(0xFF625B71),
    accentDim = Color(0xFFEADDFF),
    danger = Color(0xFFB3261E),
    divider = Color(0xFFCAC4D0),
    keyBorder = Color.Transparent,
    equalsBrush = Brush.linearGradient(listOf(Color(0xFF6750A4), Color(0xFF6750A4))),
    equalsText = Color(0xFFFFFFFF),
    scrimAlpha = 0.78f,
)

private fun contrastOn(color: Color): Color =
    if (color.luminance() > 0.45f) Color(0xFF1A151C) else Color.White

private fun onePlusLight(): DesignTokens {
    val gradient = listOf(Color(0xFFFFFFFF), Color(0xFFF0F0F0))
    return onePlusDesign().copy(
        isDark = false,
        background = Color(0xFFF3F3F3),
        backgroundGradient = emptyList(),
        surface = Color(0xFFFFFFFF),
        surfacePressed = Color(0xFFE9E9E9),
        surfaceGradient = gradient,
        panel = Color(0xFFFFFFFF),
        scientificSurface = Color(0xFFFFFFFF),
        scientificPressed = Color(0xFFE9E9E9),
        scientificGradient = gradient,
        operatorSurface = Color(0xFFFFFFFF),
        operatorPressed = Color(0xFFE9E9E9),
        operatorGradient = gradient,
        dangerSurface = Color(0xFFFFFFFF),
        dangerPressed = Color(0xFFE9E9E9),
        dangerGradient = gradient,
        onDanger = Color(0xFFE5484D),
        textPrimary = Color(0xFF161616),
        textSecondary = Color(0xFF6B6B6B),
        textTertiary = Color(0xFF9A9A9A),
        digitText = Color(0xFF161616),
        operatorText = Color(0xFF161616),
        scientificText = Color(0xFF3A3A3A),
        accent = Color(0xFFF27455),
        accentBright = Color(0xFFD95B3C),
        accentDim = Color(0xFFFFE3D9),
        danger = Color(0xFFD93A3A),
        divider = Color(0xFFE2E2E2),
        keyBorder = Color.Black.copy(alpha = 0.05f),
        equalsBrush = Brush.linearGradient(listOf(Color(0xFFFFA184), Color(0xFFF27455))),
        equalsText = Color.White,
        scrimAlpha = 0.72f,
    )
}

private fun nothingLight(): DesignTokens = nothingDesign().copy(
    isDark = false,
    background = Color(0xFFF7F7F7),
    backgroundGradient = emptyList(),
    surface = Color(0xFFE9E9E9),
    surfacePressed = Color(0xFFDBDBDB),
    surfaceGradient = emptyList(),
    panel = Color(0xFFFFFFFF),
    scientificSurface = Color(0xFFE9E9E9),
    scientificPressed = Color(0xFFDBDBDB),
    scientificGradient = emptyList(),
    operatorSurface = Color(0xFF111111),
    operatorPressed = Color(0xFF000000),
    operatorGradient = emptyList(),
    dangerSurface = Color(0xFFD71921),
    dangerPressed = Color(0xFFB3151C),
    dangerGradient = emptyList(),
    onDanger = Color.White,
    textPrimary = Color(0xFF111111),
    textSecondary = Color(0xFF6E6E6E),
    textTertiary = Color(0xFF9A9A9A),
    digitText = Color(0xFF111111),
    operatorText = Color.White,
    scientificText = Color(0xFF111111),
    accent = Color(0xFFD71921),
    accentBright = Color(0xFFB3151C),
    accentDim = Color(0xFFF7D9DB),
    danger = Color(0xFFD71921),
    divider = Color(0xFFDDDDDD),
    keyBorder = Color.Transparent,
    equalsBrush = Brush.linearGradient(listOf(Color(0xFFD71921), Color(0xFFD71921))),
    equalsText = Color.White,
    scrimAlpha = 0.78f,
)
