package org.openui.calculator.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val NeverSettleRed = Color(0xFFDB3A2A)
private const val NeverSettleVisibleMillis = 2600L

/**
 * OnePlus easter egg (`1 + =`): a red "Never Settle" card shows up right in the
 * display block where the numbers live, then leaves on its own.
 *
 * It is built only from plain shapes and the system font — no proprietary
 * assets — and it always resets its trigger, so switching the theme or leaving
 * the screen never leaves it hanging around.
 */
@Composable
fun NeverSettleCard(
    tick: Int,
    active: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val currentTick by rememberUpdatedState(tick)
    val currentFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(tick, active) {
        if (active && tick > 0) {
            visible = true
            delay(NeverSettleVisibleMillis)
            visible = false
            currentFinished()
        } else if (tick > 0) {
            visible = false
            currentFinished()
        }
    }
    DisposableEffect(Unit) {
        onDispose { if (currentTick > 0) currentFinished() }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(200)) +
            scaleIn(
                initialScale = 0.9f,
                animationSpec = spring(dampingRatio = 0.66f, stiffness = 320f),
            ) +
            slideInVertically(
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
            ) { height -> -height / 5 },
        exit = fadeOut(tween(240)) + scaleOut(targetScale = 0.96f, animationSpec = tween(240)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(NeverSettleRed)
                .clickable(interactionSource = interaction, indication = null) { visible = false }
                .padding(horizontal = 26.dp, vertical = 18.dp),
        ) {
            Text(
                text = "Never\nSettle",
                color = Color.White,
                fontSize = 52.sp,
                lineHeight = 54.sp,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-1).sp,
            )
        }
    }
}
