package org.openui.calculator.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.openui.calculator.ui.theme.CalcColors

/**
 * A key that lights up with a soft violet glow: springy press, expanding halo
 * ring and haptics. Themes that opt out of liquid-glass effects get a flat
 * Material surface with a pressed state layer instead.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlowKey(
    modifier: Modifier = Modifier,
    baseColor: Color = CalcColors.Key,
    pressedColor: Color = CalcColors.KeyPressedTint,
    accent: Color = CalcColors.Accent,
    accentBright: Color = CalcColors.AccentBright,
    contentColor: Color = CalcColors.TextPrimary,
    shape: Shape = CircleShape,
    glowScale: Float = 1f,
    backgroundBrush: Brush? = null,
    baseGradient: List<Color>? = null,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    breathing: Boolean = false,
    /** When false the key is a flat Material surface: no halo, no wave, no gradient. */
    effects: Boolean = true,
    haptic: Int = HapticFeedbackConstants.KEYBOARD_TAP,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    val press by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = if (effects) {
            spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessHigh)
        } else {
            tween(durationMillis = 110)
        },
        label = "keyPress",
    )
    val glow by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = if (pressed) {
            tween(durationMillis = 80, easing = LinearOutSlowInEasing)
        } else {
            tween(durationMillis = 640, easing = LinearOutSlowInEasing)
        },
        label = "keyGlow",
    )
    val wave = remember { Animatable(1f) }
    val breathe = if (breathing && effects) {
        val transition = rememberInfiniteTransition(label = "equalsBreath")
        transition.animateFloat(
            initialValue = 0.06f,
            targetValue = 0.16f,
            animationSpec = infiniteRepeatable(
                animation = tween(1700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "equalsGlow",
        ).value
    } else {
        0f
    }
    val glowAlpha = maxOf(glow, breathe) * glowScale

    val clickAction: () -> Unit = {
        view.performHapticFeedback(haptic)
        if (effects) {
            scope.launch {
                wave.snapTo(0f)
                wave.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
            }
        }
        onClick()
    }

    val gestureModifier = if (onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            onLongClick = {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                onLongClick()
            },
            onClick = clickAction,
        )
    } else {
        Modifier.clickable(
            interactionSource = interaction,
            indication = null,
            onClick = clickAction,
        )
    }

    val pressedTop = lerp(baseColor, pressedColor, press)
    val pressedBottom = if (baseColor.alpha == 0f) {
        lerp(Color.Transparent, pressedColor, press)
    } else {
        lerp(lerp(baseColor, Color.Black, 0.16f), pressedColor, press)
    }
    val gradientColors = when {
        baseGradient != null && baseGradient.size > 1 -> baseGradient.map { lerp(it, pressedColor, press * 0.8f) }
        else -> listOf(pressedTop, pressedBottom)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                val scale = if (effects) 1f - 0.05f * press else 1f
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (!effects) return@drawBehind
                if (glowAlpha > 0.01f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0f to accent.copy(alpha = 0.42f * glowAlpha),
                            0.5f to accent.copy(alpha = 0.18f * glowAlpha),
                            1f to Color.Transparent,
                            center = center,
                            radius = size.minDimension * 1.15f,
                        ),
                        radius = size.minDimension * 0.95f,
                    )
                }
                val progress = wave.value
                if (progress < 1f) {
                    drawCircle(
                        color = accent.copy(alpha = 0.6f * (1f - progress) * glowScale),
                        radius = size.minDimension * 0.5f * (1f + 0.7f * progress),
                        style = Stroke(width = (2.4f * (1f - progress)).dp.toPx().coerceAtLeast(0.5f)),
                    )
                }
            }
            .clip(shape)
            .background(
                backgroundBrush ?: if (effects) {
                    Brush.verticalGradient(gradientColors)
                } else {
                    SolidColor(pressedTop)
                },
            )
            .then(
                if (!effects && press > 0.001f) {
                    Modifier.background(contentColor.copy(alpha = 0.16f * press))
                } else {
                    Modifier
                },
            )
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(
                        width = borderWidth,
                        color = when {
                            effects && glowAlpha > 0.05f -> accent.copy(alpha = 0.55f * glowAlpha)
                            borderColor != null -> borderColor
                            baseColor.alpha == 0f -> Color.Transparent
                            else -> Color.White.copy(alpha = 0.035f)
                        },
                        shape = shape,
                    )
                } else {
                    Modifier
                },
            )
            .then(gestureModifier)
            .padding(horizontal = 2.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (effects) {
                lerp(contentColor, accentBright, press * 0.45f)
            } else {
                contentColor
            },
        ) {
            content()
        }
    }
}

/** Compact transparent icon button that shares the same violet glow. */
@Composable
fun GlowIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    active: Boolean = false,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    val design = org.openui.calculator.ui.theme.LocalDesign.current
    val background by animateColorAsState(
        targetValue = if (active) design.accentDim.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = tween(240),
        label = "iconButtonBackground",
    )
    val foreground by animateColorAsState(
        targetValue = if (active) design.accentBright else (tint ?: design.textPrimary),
        animationSpec = tween(240),
        label = "iconButtonTint",
    )
    GlowKey(
        modifier = modifier.size(size),
        baseColor = background,
        pressedColor = design.accentDim.copy(alpha = 0.8f),
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = foreground,
        glowScale = 0.75f,
        shape = design.iconShape,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
        )
    }
}
