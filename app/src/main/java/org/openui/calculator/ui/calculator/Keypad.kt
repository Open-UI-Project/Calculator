package org.openui.calculator.ui.calculator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.openui.calculator.CalculatorUiState
import org.openui.calculator.math.AngleMode

internal val KeyGap = 11.dp

@Composable
fun CalculatorKeypad(
    state: CalculatorUiState,
    onAction: (CalcAction) -> Unit,
    keyWidth: Dp,
    keyHeight: Dp,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = state.scientific,
        modifier = modifier,
        transitionSpec = {
            val enter = fadeIn(tween(240, delayMillis = 20)) + slideInVertically(
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
                initialOffsetY = { it / 7 },
            )
            val exit = fadeOut(tween(120)) + slideOutVertically(tween(140)) { -it / 12 }
            (enter togetherWith exit)
        },
        label = "keypadMode",
    ) { scientific ->
        val design = org.openui.calculator.ui.theme.LocalDesign.current
        val angleLabel = if (state.angleMode == AngleMode.DEG) "Rad" else "Deg"
        val rows = if (scientific) scientificRows(design.theme, angleLabel) else basicRows(design.theme)
        KeyGrid(
            rows = rows,
            keyWidth = keyWidth,
            keyHeight = keyHeight,
            pill = scientific,
            trigger = scientific,
            onAction = onAction,
        )
    }
}

@Composable
private fun KeyGrid(
    rows: List<List<KeySpec>>,
    keyWidth: Dp,
    keyHeight: Dp,
    pill: Boolean,
    trigger: Boolean,
    onAction: (CalcAction) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) Spacer(Modifier.height(KeyGap))
            Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                row.forEachIndexed { columnIndex, spec ->
                    val order = rowIndex * 4 + columnIndex
                    StaggeredReveal(order = order, trigger = trigger) {
                        CalculatorKey(
                            spec = spec,
                            width = keyWidth,
                            height = keyHeight,
                            pill = pill,
                            onAction = onAction,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaggeredReveal(
    order: Int,
    trigger: Any,
    content: @Composable () -> Unit,
) {
    var shown by remember(trigger) { mutableStateOf(false) }
    LaunchedEffect(trigger) {
        delay(order * 11L)
        shown = true
    }
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "reveal",
    )
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 22.dp.toPx()
            val scale = 0.86f + 0.14f * progress
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}
