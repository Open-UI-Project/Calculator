package org.openui.calculator.ui.converter

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.openui.calculator.R
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.GlowKey
import org.openui.calculator.ui.theme.LocalDesign

private enum class ConvStyle { Digit, Function, Danger, Accent }

private data class ConvKeySpec(
    val label: String? = null,
    val icon: ImageVector? = null,
    val style: ConvStyle = ConvStyle.Digit,
    val onClick: () -> Unit,
)

@Composable
fun ConverterKeypad(
    keyWidth: Dp,
    keyHeight: Dp,
    onDigit: (Char) -> Unit,
    onDecimal: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onToggleSign: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
) {
    val rows = listOf(
        listOf(
            ConvKeySpec(label = "7", onClick = { onDigit('7') }),
            ConvKeySpec(label = "8", onClick = { onDigit('8') }),
            ConvKeySpec(label = "9", onClick = { onDigit('9') }),
            ConvKeySpec(label = "C", style = ConvStyle.Danger, onClick = onClear),
        ),
        listOf(
            ConvKeySpec(label = "4", onClick = { onDigit('4') }),
            ConvKeySpec(label = "5", onClick = { onDigit('5') }),
            ConvKeySpec(label = "6", onClick = { onDigit('6') }),
            ConvKeySpec(icon = AppIcons.Backspace, style = ConvStyle.Danger, onClick = onBackspace),
        ),
        listOf(
            ConvKeySpec(label = "1", onClick = { onDigit('1') }),
            ConvKeySpec(label = "2", onClick = { onDigit('2') }),
            ConvKeySpec(label = "3", onClick = { onDigit('3') }),
            ConvKeySpec(label = "↑", style = ConvStyle.Accent, onClick = onUp),
        ),
        listOf(
            ConvKeySpec(label = "±", style = ConvStyle.Function, onClick = onToggleSign),
            ConvKeySpec(label = "0", onClick = { onDigit('0') }),
            ConvKeySpec(label = ",", style = ConvStyle.Function, onClick = onDecimal),
            ConvKeySpec(label = "↓", style = ConvStyle.Accent, onClick = onDown),
        ),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                row.forEachIndexed { columnIndex, spec ->
                    val order = rowIndex * 4 + columnIndex
                    RevealKey(order) {
                        ConverterKey(spec = spec, width = keyWidth, height = keyHeight)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConverterKey(spec: ConvKeySpec, width: Dp, height: Dp) {
    val design = LocalDesign.current
    val accentKey = spec.style == ConvStyle.Accent
    val base = design.surface
    val contentColor = when (spec.style) {
        ConvStyle.Danger -> design.onDanger
        ConvStyle.Function -> design.textSecondary
        ConvStyle.Accent -> design.equalsText
        ConvStyle.Digit -> design.textPrimary
    }
    val labelSize = when (spec.style) {
        ConvStyle.Digit -> (height.value * 0.42f).coerceIn(18f, 32f).sp
        ConvStyle.Function -> (height.value * 0.32f).coerceIn(15f, 24f).sp
        ConvStyle.Danger -> (height.value * 0.36f).coerceIn(17f, 28f).sp
        ConvStyle.Accent -> (height.value * 0.4f).coerceIn(18f, 30f).sp
    }
    GlowKey(
        modifier = Modifier.width(width).height(height),
        baseColor = base,
        pressedColor = design.surfacePressed,
        contentColor = contentColor,
        shape = design.keyShape,
        glowScale = if (accentKey) 1.25f else 1f,
        backgroundBrush = if (accentKey) design.equalsBrush else null,
        baseGradient = design.surfaceGradient,
        borderColor = design.keyBorder,
        borderWidth = design.keyBorderWidth,
        accent = design.accent,
        accentBright = design.accentBright,
        effects = design.keyEffects,
        onClick = spec.onClick,
    ) {
        val icon = spec.icon
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.action_delete_char),
                tint = LocalContentColor.current,
                modifier = Modifier.size((height.value * 0.44f).coerceIn(18f, 28f).dp),
            )
        } else {
            Text(
                text = spec.label.orEmpty(),
                color = LocalContentColor.current,
                fontSize = labelSize,
                style = design.operatorStyle,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RevealKey(order: Int, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(order * 9L)
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "converterReveal",
    )
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 18.dp.toPx()
            val scale = 0.88f + 0.12f * progress
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}
