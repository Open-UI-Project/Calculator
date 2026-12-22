package org.openui.calculator.ui.calculator

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R
import org.openui.calculator.ui.components.GlowKey

@Composable
fun CalculatorKey(
    spec: KeySpec,
    width: Dp,
    height: Dp,
    pill: Boolean,
    onAction: (CalcAction) -> Unit,
) {
    val design = org.openui.calculator.ui.theme.LocalDesign.current
    val isEquals = spec.style == KeyStyle.Equals
    val isFunction = spec.style == KeyStyle.Function
    val shape = when {
        isEquals -> design.equalsShape
        isFunction -> design.functionShape
        else -> design.keyShape
    }
    val base = when (spec.style) {
        KeyStyle.Function -> design.scientificSurface
        KeyStyle.Danger -> design.dangerSurface
        KeyStyle.Operator -> design.operatorSurface
        else -> design.surface
    }
    val pressed = when (spec.style) {
        KeyStyle.Function -> design.scientificPressed
        KeyStyle.Danger -> design.dangerPressed
        KeyStyle.Operator -> design.operatorPressed
        else -> design.surfacePressed
    }
    val gradient = when (spec.style) {
        KeyStyle.Function -> design.scientificGradient
        KeyStyle.Danger -> design.dangerGradient
        KeyStyle.Operator -> design.operatorGradient
        else -> design.surfaceGradient
    }
    val contentColor = when (spec.style) {
        KeyStyle.Danger -> design.onDanger
        KeyStyle.Function -> design.scientificText
        KeyStyle.Operator -> design.operatorText
        KeyStyle.Equals -> design.equalsText
        KeyStyle.Digit -> design.digitText
    }
    GlowKey(
        modifier = Modifier.width(width).height(height),
        baseColor = base,
        pressedColor = pressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = contentColor,
        shape = shape,
        glowScale = if (isEquals) 1.05f else 1f,
        backgroundBrush = if (isEquals) design.equalsBrush else null,
        baseGradient = gradient,
        borderColor = design.keyBorder,
        borderWidth = design.keyBorderWidth,
        breathing = isEquals && design.keyEffects,
        effects = design.keyEffects,
        haptic = if (isEquals) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.KEYBOARD_TAP,
        onLongClick = if (spec.action == CalcAction.Backspace) {
            { onAction(CalcAction.Clear) }
        } else {
            null
        },
        onClick = { onAction(spec.action) },
    ) {
        KeyContent(spec = spec, pill = pill, width = width, height = height)
    }
}

@Composable
private fun KeyContent(spec: KeySpec, pill: Boolean, width: Dp, height: Dp) {
    val design = org.openui.calculator.ui.theme.LocalDesign.current
    val color = LocalContentColor.current
    val icon = spec.icon
    if (icon != null) {
        val iconSize = (minOf(width.value, height.value) * 0.5f).coerceIn(16f, 30f)
        Icon(
            imageVector = icon,
            contentDescription = stringResource(R.string.action_delete_char),
            tint = color,
            modifier = Modifier.size(iconSize.dp),
        )
        return
    }
    val baseSize = when (spec.style) {
        KeyStyle.Digit -> if (pill) {
            (height.value * 0.46f).coerceIn(16f, 23f).sp
        } else {
            (height.value * 0.44f).coerceIn(24f, 34f).sp
        }
        KeyStyle.Operator -> if (pill) 20.sp else 30.sp
        KeyStyle.Function -> if (pill) (height.value * 0.42f).coerceIn(11f, 15f).sp else 16.sp
        KeyStyle.Danger -> if (pill) 17.sp else 26.sp
        KeyStyle.Equals -> if (pill) 22.sp else 36.sp
    }
    val superscript = spec.superscript
    val label = spec.label.orEmpty()
    val adjustedSize = if (label == ",") baseSize * 1.5f else baseSize
    if (superscript != null) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = label,
                color = color,
                fontSize = adjustedSize,
                style = design.functionStyle,
            )
            Text(
                text = superscript,
                color = color,
                fontSize = baseSize * 0.55f,
                style = design.functionStyle,
                modifier = Modifier.offset(y = (-1).dp),
            )
        }
    } else {
        Text(
            text = label,
            color = color,
            fontSize = adjustedSize,
            style = when (spec.style) {
                KeyStyle.Digit -> design.digitStyle
                KeyStyle.Operator, KeyStyle.Danger, KeyStyle.Equals -> design.operatorStyle
                KeyStyle.Function -> design.functionStyle
            },
            maxLines = 1,
        )
    }
}
