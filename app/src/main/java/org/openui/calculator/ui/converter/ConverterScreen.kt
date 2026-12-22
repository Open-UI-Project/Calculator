package org.openui.calculator.ui.converter

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R
import org.openui.calculator.math.NumberFormatter
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.GlowIconButton
import org.openui.calculator.ui.components.GlowKey
import org.openui.calculator.ui.theme.CalcColors
import org.openui.calculator.ui.theme.CalcText
import org.openui.calculator.ui.theme.LocalDesign
import org.openui.calculator.units.UnitCatalog
import org.openui.calculator.units.UnitCategory
import org.openui.calculator.units.UnitDef

@Composable
fun ConverterScreen(onBack: () -> Unit) {
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var fromIndex by rememberSaveable { mutableIntStateOf(0) }
    var toIndex by rememberSaveable { mutableIntStateOf(1) }
    var input by rememberSaveable { mutableStateOf("1") }

    val units = UnitCatalog.categories[categoryIndex].units
    val safeTo = toIndex.coerceIn(0, units.lastIndex)
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    BoxWithConstraints(
        Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize(),
    ) {
        val horizontal = 14.dp
        val gap = 9.dp
        val keyWidth = (maxWidth - horizontal * 2 - gap * 3) / 4
        val usableHeight = maxHeight - insets.calculateTopPadding() - insets.calculateBottomPadding()
        val keyHeight = minOf(keyWidth, usableHeight * 0.115f).coerceAtLeast(44.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontal),
        ) {
            ConverterHeader(onBack = onBack)

            CategoryTabs(
                categories = UnitCatalog.categories,
                selectedIndex = categoryIndex,
                onSelect = { index ->
                    categoryIndex = index
                    fromIndex = 0
                    toIndex = if (UnitCatalog.categories[index].units.size > 1) 1 else 0
                    input = "1"
                },
            )

            Spacer(Modifier.height(6.dp))

            AnimatedContent(
                targetState = categoryIndex,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                transitionSpec = {
                    val forward = targetState > initialState
                    val enter = fadeIn(tween(240)) + slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
                    ) { width -> if (forward) width / 5 else -width / 5 }
                    val exit = fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { width ->
                        if (forward) -width / 8 else width / 8
                    }
                    (enter togetherWith exit)
                },
                label = "converterCategory",
            ) { index ->
                val pane = UnitCatalog.categories[index]
                val paneFrom = pane.units[fromIndex.coerceIn(0, pane.units.lastIndex)]
                val paneTo = pane.units[toIndex.coerceIn(0, pane.units.lastIndex)]
                val value = input.toDoubleOrNull() ?: 0.0
                val result = UnitCatalog.convert(value, paneFrom, paneTo)
                CategoryPane(
                    category = pane,
                    from = paneFrom,
                    to = paneTo,
                    input = input,
                    resultText = NumberFormatter.format(result),
                    onFromSelect = { fromIndex = it },
                    onToSelect = { toIndex = it },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            ConverterKeypad(
                keyWidth = keyWidth,
                keyHeight = keyHeight,
                onDigit = { digit -> input = appendConverterDigit(input, digit) },
                onDecimal = { input = appendConverterDecimal(input) },
                onClear = { input = "0" },
                onBackspace = { input = backspaceConverter(input) },
                onToggleSign = { input = toggleConverterSign(input) },
                onUp = { toIndex = (safeTo - 1 + units.size) % units.size },
                onDown = { toIndex = (safeTo + 1) % units.size },
            )

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ConverterHeader(onBack: () -> Unit) {
    val design = LocalDesign.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlowIconButton(
            icon = AppIcons.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            onClick = onBack,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.converter_title),
            color = design.textPrimary,
            fontSize = 24.sp,
            style = design.titleStyle,
        )
    }
}

@Composable
private fun CategoryTabs(
    categories: List<UnitCategory>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val design = LocalDesign.current
    val listState = rememberLazyListState()
    LaunchedEffect(selectedIndex) {
        runCatching { listState.animateScrollToItem(selectedIndex) }
    }
    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 4.dp),
    ) {
        itemsIndexed(categories) { index, category ->
            val active = index == selectedIndex
            val background by animateColorAsState(
                targetValue = if (active) design.accentDim.copy(alpha = 0.85f) else Color.Transparent,
                animationSpec = tween(220),
                label = "tabBackground",
            )
            val foreground by animateColorAsState(
                targetValue = if (active) Color.White else design.textSecondary,
                animationSpec = tween(220),
                label = "tabForeground",
            )
            val scale by animateFloatAsState(
                targetValue = if (active) 1f else 0.95f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 520f),
                label = "tabScale",
            )
            GlowKey(
                modifier = Modifier
                    .height(38.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                baseColor = background,
                pressedColor = design.accentDim,
                accent = design.accent,
                accentBright = design.accentBright,
                contentColor = foreground,
                shape = design.tabShape,
                borderColor = design.keyBorder,
                borderWidth = design.keyBorderWidth,
                glowScale = 0.7f,
                effects = design.keyEffects,
                onClick = { onSelect(index) },
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = stringResource(category.nameRes), fontSize = 15.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun CategoryPane(
    category: UnitCategory,
    from: UnitDef,
    to: UnitDef,
    input: String,
    resultText: String,
    onFromSelect: (Int) -> Unit,
    onToSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val design = LocalDesign.current
    Column(modifier = modifier) {
        Spacer(Modifier.weight(0.38f))
        UnitSection(
            name = stringResource(from.nameRes),
            symbol = from.symbol,
            value = NumberFormatter.formatInput(input),
            units = category.units,
            selectedIndex = category.units.indexOf(from),
            onSelect = onFromSelect,
            showCaret = true,
            big = false,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(design.divider),
        )
        UnitSection(
            name = stringResource(to.nameRes),
            symbol = to.symbol,
            value = resultText,
            units = category.units,
            selectedIndex = category.units.indexOf(to),
            onSelect = onToSelect,
            showCaret = false,
            big = true,
        )
        Spacer(Modifier.weight(0.62f))
    }
}

@Composable
private fun UnitSection(
    name: String,
    symbol: String,
    value: String,
    units: List<UnitDef>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    showCaret: Boolean,
    big: Boolean,
) {
    val design = LocalDesign.current
    var expanded by remember { mutableStateOf(false) }
    val valueSize by animateFloatAsState(
        targetValue = when {
            value.length <= 8 -> if (big) 40f else 32f
            value.length <= 12 -> if (big) 34f else 30f
            value.length <= 16 -> 28f
            else -> 24f
        },
        animationSpec = tween(170),
        label = "unitValueSize",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Box {
            UnitSelector(
                name = name,
                expanded = expanded,
                onClick = { expanded = !expanded },
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                units.forEachIndexed { index, unit ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${stringResource(unit.nameRes)}  (${unit.symbol})",
                                color = if (index == selectedIndex) {
                                    design.accentBright
                                } else {
                                    design.textPrimary
                                },
                                fontSize = 16.sp,
                            )
                        },
                        onClick = {
                            onSelect(index)
                            expanded = false
                        },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Bottom,
        ) {
            val valueBoxModifier = if (showCaret) {
                Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(design.accent.copy(alpha = 0.16f))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            } else {
                Modifier
            }
            Box(modifier = valueBoxModifier) {
                AnimatedContent(
                    targetState = value,
                    transitionSpec = {
                        val enter = fadeIn(tween(170)) + slideInVertically(tween(220)) { it / 4 }
                        val exit = fadeOut(tween(110)) + slideOutVertically(tween(120)) { -it / 4 }
                        enter togetherWith exit
                    },
                    label = "unitValue",
                ) { text ->
                    Text(
                        text = text,
                        color = design.textPrimary,
                        fontSize = valueSize.sp,
                        style = design.numberStyle,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
            if (showCaret) {
                Spacer(Modifier.width(4.dp))
                ConverterCaret()
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = symbol,
                color = design.textSecondary,
                fontSize = 18.sp,
            )
        }
    }
}

@Composable
private fun UnitSelector(name: String, expanded: Boolean, onClick: () -> Unit) {
    val design = LocalDesign.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 520f),
        label = "chevronRotation",
    )
    GlowKey(
        modifier = Modifier.height(38.dp),
        baseColor = Color.Transparent,
        pressedColor = design.accentDim.copy(alpha = 0.45f),
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = design.textPrimary,
        shape = design.tabShape,
        borderColor = Color.Transparent,
        borderWidth = design.keyBorderWidth,
        glowScale = 0.6f,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = name, fontSize = 16.sp, style = design.bodyStyle)
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = AppIcons.ChevronDown,
                contentDescription = null,
                tint = design.textSecondary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(rotation),
            )
        }
    }
}

@Composable
private fun ConverterCaret() {
    val design = LocalDesign.current
    val transition = rememberInfiniteTransition(label = "converterCaret")
    val alpha by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(640),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "converterCaretAlpha",
    )
    Spacer(
        modifier = Modifier
            .width(3.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(design.accent.copy(alpha = alpha * 0.9f)),
    )
}

private fun appendConverterDigit(input: String, digit: Char): String {
    val negative = input.startsWith("-")
    val body = if (negative) input.drop(1) else input
    val dot = body.indexOf('.')
    val integerPart = if (dot >= 0) body.substring(0, dot) else body
    val prefix = if (negative) "-" else ""
    if (dot < 0 && integerPart == "0") return prefix + digit
    return input + digit
}

private fun appendConverterDecimal(input: String): String {
    if ('.' in input) return input
    return when (input) {
        "", "-" -> "${input}0."
        else -> "$input."
    }
}

private fun backspaceConverter(input: String): String {
    if (input.length <= 1) return "0"
    val next = input.dropLast(1)
    return if (next.isEmpty() || next == "-") "0" else next
}

private fun toggleConverterSign(input: String): String =
    if (input.startsWith("-")) input.drop(1) else "-$input"

