package org.openui.calculator.ui.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.openui.calculator.CalculatorUiState
import org.openui.calculator.CalculatorViewModel
import org.openui.calculator.R
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.GlowIconButton
import org.openui.calculator.ui.components.NeverSettleCard
import org.openui.calculator.ui.display.CalculatorDisplay
import org.openui.calculator.ui.theme.AppTheme
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onOpenConverter: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenBaseConverter: () -> Unit,
) {
    val state = viewModel.uiState
    val design = LocalDesign.current
    val context = LocalContext.current
    val view = LocalView.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event -> handleHardwareKey(event, viewModel) },
    ) {
        // The outer Box already consumes the system bars, so the visible height
        // is exactly maxHeight — subtracting the insets a second time used to
        // squeeze the keypad.
        val horizontalPadding = 20.dp
        val gap = KeyGap
        val rows = if (state.scientific) 9 else 5
        val widthForKeys = (maxWidth - horizontalPadding * 2 - gap * 3) / 4
        val heightBudget = maxHeight * (if (state.scientific) 0.62f else 0.60f)
        val heightForKeys = (heightBudget - gap * (rows - 1)) / rows
        val keyWidth = if (state.scientific) {
            widthForKeys.coerceAtMost(96.dp)
        } else {
            minOf(widthForKeys, heightForKeys)
        }
        val keyHeight = if (state.scientific) {
            heightForKeys.coerceAtMost(keyWidth).coerceAtLeast(30.dp)
        } else {
            keyWidth
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding),
        ) {
            CalculatorTopBar(
                state = state,
                onOpenHistory = onOpenHistory,
                onOpenConverter = onOpenConverter,
                onOpenSettings = onOpenSettings,
                onOpenAbout = onOpenAbout,
                onOpenBaseConverter = onOpenBaseConverter,
                onToggleScientific = viewModel::toggleScientific,
            )

            Spacer(Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                CopyableDisplay(
                    state = state,
                    modifier = Modifier.fillMaxWidth(),
                    onCopy = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        copyResult(context, state.display)
                    },
                )
                NeverSettleCard(
                    tick = viewModel.neverSettleTick,
                    active = viewModel.appTheme == AppTheme.OnePlus,
                    onFinished = viewModel::consumeNeverSettle,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.weight(1f))

            Spacer(Modifier.height(if (state.scientific) 10.dp else 18.dp))

            CalculatorKeypad(
                state = state,
                onAction = viewModel::dispatch,
                keyWidth = keyWidth,
                keyHeight = keyHeight,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CalculatorTopBar(
    state: CalculatorUiState,
    onOpenHistory: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenBaseConverter: () -> Unit,
    onToggleScientific: () -> Unit,
) {
    val design = LocalDesign.current
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlowIconButton(
            icon = AppIcons.History,
            contentDescription = stringResource(R.string.calc_history),
            onClick = onOpenHistory,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlowIconButton(
                icon = AppIcons.Ruler,
                contentDescription = stringResource(R.string.calc_converter),
                onClick = onOpenConverter,
            )
            GlowIconButton(
                icon = AppIcons.Grid,
                contentDescription = stringResource(R.string.calc_num_systems),
                onClick = onOpenBaseConverter,
            )
            GlowIconButton(
                icon = AppIcons.Scientific,
                contentDescription = stringResource(R.string.calc_scientific),
                onClick = onToggleScientific,
                active = state.scientific,
            )
            Box {
                GlowIconButton(
                    icon = AppIcons.Overflow,
                    contentDescription = stringResource(R.string.calc_more),
                    onClick = { menuOpen = true },
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    modifier = Modifier.background(design.panel, design.menuShape),
                ) {
                    AppMenuItem(
                        icon = AppIcons.Settings,
                        label = stringResource(R.string.menu_settings),
                        accent = design.accent,
                        textColor = design.textPrimary,
                        style = design.bodyStyle,
                        onClick = {
                            menuOpen = false
                            onOpenSettings()
                        },
                    )
                    AppMenuItem(
                        icon = AppIcons.Info,
                        label = stringResource(R.string.menu_about),
                        accent = design.accent,
                        textColor = design.textPrimary,
                        style = design.bodyStyle,
                        onClick = {
                            menuOpen = false
                            onOpenAbout()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    style: androidx.compose.ui.text.TextStyle,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(text = label, color = textColor, style = style) },
        leadingIcon = { Icon(imageVector = icon, contentDescription = null, tint = accent) },
        onClick = onClick,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CopyableDisplay(
    state: CalculatorUiState,
    modifier: Modifier,
    onCopy: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    CalculatorDisplay(
        state = state,
        modifier = modifier.combinedClickable(
            interactionSource = interaction,
            indication = null,
            onClick = {},
            onLongClick = onCopy,
        ),
    )
}

private fun copyResult(context: Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.result), text))
    Toast.makeText(context, context.getString(R.string.copied_value, text), Toast.LENGTH_SHORT).show()
}

internal fun CalculatorViewModel.dispatch(action: CalcAction) {
    when (action) {
        is CalcAction.Digit -> if (action.digit == ',') onDecimal() else onDigit(action.digit)
        is CalcAction.Operator -> onOperator(action.symbol)
        is CalcAction.Function -> onFunction(action.name)
        is CalcAction.Constant -> onConstant(action.symbol)
        CalcAction.Clear -> onClear()
        CalcAction.Backspace -> onBackspace()
        CalcAction.Percent -> onPercent()
        CalcAction.Equals -> onEquals()
        CalcAction.Parentheses -> onParen()
        CalcAction.DoubleZero -> onDoubleZero()
        CalcAction.ToggleSign -> onToggleSign()
        CalcAction.Square -> onSquare()
        CalcAction.Power -> onPower()
        CalcAction.Reciprocal -> onReciprocal()
        CalcAction.Absolute -> onAbsolute()
        CalcAction.ToggleAngle -> toggleAngleMode()
        CalcAction.SwitchMode -> toggleScientific()
    }
}

private fun handleHardwareKey(event: KeyEvent, viewModel: CalculatorViewModel): Boolean {
    if (event.type != KeyEventType.KeyDown) return false
    when (event.key) {
        Key.Backspace -> {
            viewModel.onBackspace()
            return true
        }
        Key.Enter -> {
            viewModel.onEquals()
            return true
        }
        Key.Escape -> {
            viewModel.onClear()
            return true
        }
    }
    return when (val char = event.utf16CodePoint.toChar()) {
        in '0'..'9' -> {
            viewModel.onDigit(char)
            true
        }
        ',', '.' -> {
            viewModel.onDecimal()
            true
        }
        '+' -> {
            viewModel.onOperator('+')
            true
        }
        '-', '−' -> {
            viewModel.onOperator('−')
            true
        }
        '*', 'x', 'X', '×' -> {
            viewModel.onOperator('×')
            true
        }
        '/', '÷' -> {
            viewModel.onOperator('÷')
            true
        }
        '=', '\n', '\r' -> {
            viewModel.onEquals()
            true
        }
        '%' -> {
            viewModel.onPercent()
            true
        }
        '(', ')' -> {
            viewModel.onParen()
            true
        }
        else -> false
    }
}
