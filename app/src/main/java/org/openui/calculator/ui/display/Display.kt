package org.openui.calculator.ui.display

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.openui.calculator.CalculatorUiState
import org.openui.calculator.ui.theme.DisplayEmphasis
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun CalculatorDisplay(
    state: CalculatorUiState,
    modifier: Modifier = Modifier,
) {
    val design = LocalDesign.current
    val primaryScroll = rememberScrollState()
    val secondaryScroll = rememberScrollState()
    val expressionFirst = design.displayEmphasis == DisplayEmphasis.ExpressionFirst

    val primaryText = if (expressionFirst) {
        state.expressionLine.ifEmpty { state.display }
    } else {
        state.display
    }
    val primaryIsExpression = expressionFirst && state.expressionLine.isNotEmpty()
    val secondaryText = when {
        expressionFirst && state.expressionLine.isNotEmpty() && state.expressionLine != state.display -> state.display
        !expressionFirst && state.expressionLine.isNotEmpty() && state.expressionLine != state.display -> state.expressionLine
        else -> ""
    }

    LaunchedEffect(primaryText) {
        withFrameNanos { }
        primaryScroll.scrollTo(primaryScroll.maxValue)
    }
    LaunchedEffect(secondaryText) {
        withFrameNanos { }
        secondaryScroll.scrollTo(secondaryScroll.maxValue)
    }

    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.errorTick) {
        if (state.errorTick > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 1f,
                animationSpec = androidx.compose.animation.core.keyframes {
                    durationMillis = 460
                    0f at 0
                    -1f at 55
                    1f at 145
                    -0.65f at 235
                    0.4f at 330
                    0f at 460
                },
            )
        }
    }

    val burst = remember { Animatable(0f) }
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(state.equalsTick) {
        if (state.equalsTick > 0) {
            launch {
                burst.snapTo(0f)
                burst.animateTo(1f, tween(720, easing = FastOutSlowInEasing))
            }
            pulse.snapTo(1f)
            pulse.animateTo(1.055f, tween(110))
            pulse.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 400f))
        }
    }

    val primarySize by animateFloatAsState(
        targetValue = scaledSize(primaryText.length, design.displayPrimaryMax),
        animationSpec = tween(180),
        label = "displayPrimarySize",
    )
    val secondarySize by animateFloatAsState(
        targetValue = scaledSize(secondaryText.length, design.displaySecondaryMax),
        animationSpec = tween(180),
        label = "displaySecondarySize",
    )
    val primaryColor = if (state.error && !primaryIsExpression) design.danger else design.textPrimary
    val secondaryColor = if (state.error) design.danger else design.textSecondary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        if (expressionFirst) {
            PrimaryDisplayBox(shake.value, pulse.value, burst.value, design.accent) {
                AnimatedTextValue(
                    text = primaryText,
                    fontSize = primarySize,
                    style = design.expressionStyle,
                    color = primaryColor,
                    scroll = primaryScroll,
                    showCaret = state.editing,
                    caretHeight = (primarySize * 0.82f).dp,
                )
            }
            AnimatedVisibility(
                visible = secondaryText.isNotEmpty(),
                enter = fadeIn(tween(170)) + slideInVertically(tween(210)) { it / 3 },
                exit = fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 3 },
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    Spacer(Modifier.height(2.dp))
                    AnimatedTextValue(
                        text = secondaryText,
                        fontSize = secondarySize,
                        style = design.numberStyle,
                        color = secondaryColor,
                        scroll = secondaryScroll,
                        showCaret = false,
                        caretHeight = 0.dp,
                    )
                }
            }
        } else {
            AnimatedVisibility(
                visible = secondaryText.isNotEmpty(),
                enter = fadeIn(tween(170)) + slideInVertically(tween(210)) { it / 3 },
                exit = fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 3 },
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    AnimatedTextValue(
                        text = secondaryText,
                        fontSize = secondarySize,
                        style = design.numberStyle,
                        color = secondaryColor,
                        scroll = secondaryScroll,
                        showCaret = false,
                        caretHeight = 0.dp,
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
            PrimaryDisplayBox(shake.value, pulse.value, burst.value, design.accent) {
                AnimatedTextValue(
                    text = primaryText,
                    fontSize = primarySize,
                    style = design.numberStyle,
                    color = primaryColor,
                    scroll = primaryScroll,
                    showCaret = state.editing,
                    caretHeight = (primarySize * 0.82f).dp,
                )
            }
        }
    }
}

private fun scaledSize(length: Int, max: Float): Float = when {
    length <= 7 -> max
    length <= 10 -> max * 0.84f
    length <= 14 -> max * 0.69f
    length <= 18 -> max * 0.56f
    else -> max * 0.44f
}

@Composable
private fun PrimaryDisplayBox(
    shake: Float,
    pulse: Float,
    burst: Float,
    accent: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = shake * 11.dp.toPx()
                val scale = pulse
                scaleX = scale
                scaleY = scale
            }
            .drawBehind {
                if (burst > 0f && burst < 1f) {
                    val alpha = (1f - burst) * 0.38f
                    val centerPoint = Offset(size.width * 0.72f, size.height * 0.62f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accent.copy(alpha = alpha),
                                accent.copy(alpha = alpha * 0.35f),
                                Color.Transparent,
                            ),
                            center = centerPoint,
                            radius = size.maxDimension * 0.8f,
                        ),
                        radius = size.maxDimension,
                        center = centerPoint,
                    )
                }
            },
    ) {
        content()
    }
}

@Composable
private fun AnimatedTextValue(
    text: String,
    fontSize: Float,
    style: TextStyle,
    color: Color,
    scroll: androidx.compose.foundation.ScrollState,
    showCaret: Boolean = false,
    caretHeight: Dp = 0.dp,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val minWidth = maxWidth
        Box(
            modifier = Modifier
                .widthIn(min = minWidth)
                .horizontalScroll(scroll),
            contentAlignment = Alignment.BottomEnd,
        ) {
            AnimatedContent(
                targetState = text,
                transitionSpec = {
                    val enter = fadeIn(tween(190)) + slideInVertically(
                        animationSpec = spring(dampingRatio = 0.8f, stiffness = 520f),
                        initialOffsetY = { it / 3 },
                    )
                    val exit = fadeOut(tween(110)) + slideOutVertically(tween(130)) { -it / 4 }
                    enter togetherWith exit
                },
                label = "displayText",
            ) { value ->
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        color = color,
                        fontSize = fontSize.sp,
                        style = style,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                    )
                    if (showCaret) {
                        BlinkingCaret(visible = true, height = caretHeight)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlinkingCaret(visible: Boolean, height: Dp) {
    val design = LocalDesign.current
    val transition = rememberInfiniteTransition(label = "caret")
    val alpha by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.keyframes {
                durationMillis = 1060
                0.08f at 0
                1f at 150
                1f at 620
                0.08f at 800
                0.08f at 1060
            },
            repeatMode = RepeatMode.Restart,
        ),
        label = "caretAlpha",
    )
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.padding(start = 5.dp),
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(100)),
    ) {
        Spacer(
            modifier = Modifier
                .width(3.dp)
                .height(height)
                .clip(RoundedCornerShape(2.dp))
                .background(design.accent.copy(alpha = alpha)),
        )
    }
}
