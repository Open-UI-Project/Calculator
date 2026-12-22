package org.openui.calculator.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R
import org.openui.calculator.data.HistoryEntry
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.GlowIconButton
import org.openui.calculator.ui.components.GlowKey
import org.openui.calculator.ui.theme.LocalDesign
import org.openui.calculator.ui.theme.CalcText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<HistoryEntry>,
    onBack: () -> Unit,
    onUse: (HistoryEntry) -> Unit,
    onDelete: (Long) -> Unit,
    onClearAll: () -> Unit,
) {
    val design = LocalDesign.current
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .padding(horizontal = 14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlowIconButton(
                    icon = AppIcons.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    onClick = onBack,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.history_title),
                    color = design.textPrimary,
                    fontSize = 24.sp,
                    style = design.titleStyle,
                )
            }
            AnimatedVisibility(
                visible = history.isNotEmpty(),
                enter = fadeIn(tween(220)) + scaleIn(spring(dampingRatio = 0.6f, stiffness = 400f)),
                exit = fadeOut(tween(140)) + scaleOut(tween(140)),
            ) {
                GlowIconButton(
                    icon = AppIcons.Delete,
                    contentDescription = stringResource(R.string.history_clear),
                    onClick = { showClearDialog = true },
                    tint = design.textSecondary,
                )
            }
        }

        if (history.isEmpty()) {
            EmptyHistory(modifier = Modifier.fillMaxSize())
        } else {
            HistoryList(
                history = history,
                onUse = onUse,
                onDelete = onDelete,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = design.panel,
            titleContentColor = design.textPrimary,
            textContentColor = design.textSecondary,
            shape = design.menuShape,
            title = { Text(text = stringResource(R.string.history_clear_title)) },
            text = { Text(text = stringResource(R.string.history_clear_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                ) {
                    Text(text = stringResource(R.string.action_clear), color = design.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = stringResource(R.string.action_cancel), color = design.accentBright)
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HistoryList(
    history: List<HistoryEntry>,
    onUse: (HistoryEntry) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val design = LocalDesign.current
    val grouped = history.groupBy { entry ->
        Instant.ofEpochMilli(entry.timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
    }
    val formatter = remember { DateTimeFormatter.ofPattern("d MMMM", Locale.getDefault()) }
    val today = LocalDate.now()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        grouped.forEach { (date, entries) ->
            item(key = "header-$date") {
                Text(
                    text = when (date) {
                        today -> stringResource(R.string.history_today)
                        today.minusDays(1) -> stringResource(R.string.history_yesterday)
                        else -> formatter.format(date)
                    },
                    color = design.textSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp, top = 12.dp, bottom = 2.dp),
                )
            }
            items(entries, key = { entry -> entry.id }) { entry ->
                HistoryItem(
                    entry = entry,
                    onUse = { onUse(entry) },
                    onDelete = { onDelete(entry.id) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun HistoryItem(
    entry: HistoryEntry,
    onUse: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val design = LocalDesign.current
    GlowKey(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp),
        baseColor = design.surface.copy(alpha = 0.92f),
        pressedColor = design.surfacePressed,
        accent = design.accent,
        accentBright = design.accentBright,
        shape = design.cardShape,
        borderColor = design.keyBorder,
        borderWidth = design.keyBorderWidth,
        glowScale = 0.85f,
        effects = design.keyEffects,
        onClick = onUse,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End,
            ) {
                Text(
                    text = entry.expression,
                    color = design.textSecondary,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = entry.result,
                    color = design.textPrimary,
                    fontSize = 26.sp,
                    style = design.numberStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(6.dp))
            GlowIconButton(
                icon = AppIcons.Close,
                contentDescription = stringResource(R.string.action_delete_entry),
                onClick = onDelete,
                tint = design.textTertiary,
                size = 34.dp,
                iconSize = 16.dp,
            )
        }
    }
}

@Composable
private fun EmptyHistory(modifier: Modifier = Modifier) {
    val design = LocalDesign.current
    val transition = rememberInfiniteTransition(label = "emptyHistory")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "emptyPulse",
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(154.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    design.accent.copy(alpha = 0.22f + 0.18f * pulse),
                                    Color.Transparent,
                                ),
                                center = center,
                                radius = size.minDimension * 0.5f,
                            ),
                            radius = size.minDimension * 0.5f,
                        )
                    }
                    .graphicsLayer {
                        val scale = 0.96f + 0.04f * pulse
                        scaleX = scale
                        scaleY = scale
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.History,
                    contentDescription = null,
                    tint = design.accent.copy(alpha = 0.75f + 0.25f * pulse),
                    modifier = Modifier.size(62.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.history_empty),
                color = design.textPrimary,
                fontSize = 20.sp,
                style = design.titleStyle,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.history_empty_hint),
                color = design.textSecondary,
                fontSize = 15.sp,
            )
        }
    }
}
