package org.openui.calculator.ui.settings

import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R
import org.openui.calculator.ui.components.GlowKey
import org.openui.calculator.ui.components.ScreenHeader
import org.openui.calculator.ui.theme.LocalDesign
import java.math.BigInteger

private enum class NumBase(val radix: Int, val label: String, val titleRes: Int) {
    Hex(16, "HEX", R.string.base_hex),
    Dec(10, "DEC", R.string.base_dec),
    Oct(8, "OCT", R.string.base_oct),
    Bin(2, "BIN", R.string.base_bin),
}

@Composable
fun BaseConverterScreen(onBack: () -> Unit) {
    val design = LocalDesign.current
    val context = LocalContext.current
    var base by rememberSaveable { mutableStateOf(NumBase.Dec) }
    var input by rememberSaveable { mutableStateOf("0") }
    val value = parseValue(input, base.radix)

    BoxWithConstraints(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize(),
    ) {
        val gap = 7.dp
        val keyWidth = ((maxWidth - 36.dp - gap * 3) / 4).coerceAtMost(70.dp)
        val keyHeight = keyWidth

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
        ) {
            ScreenHeader(title = stringResource(R.string.base_title), onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = stringResource(R.string.base_intro),
                    color = design.textSecondary,
                    style = design.bodyStyle,
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumBase.entries.forEach { item ->
                        BaseChip(
                            label = item.label,
                            selected = base == item,
                            onClick = {
                                input = formatPlain(value, item.radix)
                                base = item
                            },
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(design.panel, design.cardShape)
                        .padding(14.dp),
                ) {
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(base.titleRes),
                            color = design.textSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = displayInput(input, base.radix),
                                color = design.textPrimary,
                                style = design.numberStyle,
                                fontSize = 30.sp,
                                maxLines = 1,
                            )
                            CursorBlink()
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = stringResource(
                                R.string.base_bits,
                                value.abs().bitLength(),
                                value.bitLength(),
                            ),
                            color = design.textTertiary,
                            fontSize = 12.sp,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                NumBase.entries.forEach { item ->
                    OutputRow(
                        base = item,
                        value = value,
                        selected = item == base,
                        onClick = {
                            copyToClipboard(context, item.label + " " + displayValue(value, item.radix))
                        },
                    )
                    Spacer(Modifier.height(4.dp))
                }
                Spacer(Modifier.height(6.dp))
            }

            BaseKeypad(
                base = base,
                keyWidth = keyWidth,
                keyHeight = keyHeight,
                onDigit = { digit -> input = appendDigit(input, digit, base.radix) },
                onClear = { input = "0" },
                onBackspace = { input = backspace(input) },
                onSign = { input = toggleSign(input) },
                onDoubleZero = { input = appendDoubleZero(input, base.radix) },
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun BaseChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val design = LocalDesign.current
    GlowKey(
        modifier = Modifier.height(38.dp),
        baseColor = if (selected) design.accent else design.panel,
        pressedColor = design.surfacePressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = if (selected) design.equalsText else design.textSecondary,
        shape = design.tabShape,
        borderColor = design.keyBorder,
        borderWidth = design.keyBorderWidth,
        glowScale = 0.7f,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
            Text(text = label, style = design.labelStyle, maxLines = 1)
        }
    }
}

@Composable
private fun OutputRow(
    base: NumBase,
    value: BigInteger,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val design = LocalDesign.current
    GlowKey(
        modifier = Modifier.fillMaxWidth(),
        baseColor = if (selected) design.accentDim.copy(alpha = 0.45f) else design.panel,
        pressedColor = design.surfacePressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = design.textPrimary,
        shape = design.cardShape,
        borderColor = if (selected) design.accent.copy(alpha = 0.55f) else design.keyBorder,
        borderWidth = if (selected) 1.5.dp else design.keyBorderWidth,
        glowScale = 0.7f,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = base.label,
                color = if (selected) design.accentBright else design.textSecondary,
                style = design.labelStyle,
                modifier = Modifier.width(42.dp),
            )
            Text(
                text = displayValue(value, base.radix),
                color = design.textPrimary,
                style = design.numberStyle,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(text = stringResource(R.string.base_copy), color = design.textTertiary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun CursorBlink() {
    val design = LocalDesign.current
    val transition = rememberInfiniteTransition(label = "baseCursor")
    val alpha by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(620), RepeatMode.Reverse),
        label = "baseCursorAlpha",
    )
    Spacer(
        modifier = Modifier
            .width(3.dp)
            .height(28.dp)
            .padding(start = 4.dp)
            .background(design.accent.copy(alpha = alpha)),
    )
}

private enum class BaseKeyKind { Digit, Clear, Backspace, Sign, DoubleZero }

private data class BaseKeySpec(
    val kind: BaseKeyKind,
    val label: String,
    val digit: Char? = null,
)

@Composable
private fun BaseKeypad(
    base: NumBase,
    keyWidth: Dp,
    keyHeight: Dp,
    onDigit: (Char) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onSign: () -> Unit,
    onDoubleZero: () -> Unit,
) {
    val gap = 7.dp
    val clear = BaseKeySpec(BaseKeyKind.Clear, "AC")
    val backspace = BaseKeySpec(BaseKeyKind.Backspace, "⌫")
    val sign = BaseKeySpec(BaseKeyKind.Sign, "±")
    val doubleZero = BaseKeySpec(BaseKeyKind.DoubleZero, "00")

    fun digit(value: Char) = BaseKeySpec(BaseKeyKind.Digit, value.toString(), value)

    val rows: List<List<BaseKeySpec>> = if (base == NumBase.Hex) {
        listOf(
            listOf(digit('A'), digit('B'), digit('C'), clear),
            listOf(digit('D'), digit('E'), digit('F'), backspace),
            listOf(digit('7'), digit('8'), digit('9'), sign),
            listOf(digit('4'), digit('5'), digit('6'), digit('0')),
            listOf(digit('1'), digit('2'), digit('3'), doubleZero),
        )
    } else {
        listOf(
            listOf(digit('7'), digit('8'), digit('9'), clear),
            listOf(digit('4'), digit('5'), digit('6'), backspace),
            listOf(digit('1'), digit('2'), digit('3'), sign),
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        rows.forEachIndexed { index, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { spec ->
                    BaseKeyView(
                        spec = spec,
                        width = keyWidth,
                        height = keyHeight,
                        enabled = spec.kind != BaseKeyKind.Digit ||
                            spec.digit?.let { Character.digit(it, base.radix) >= 0 } == true,
                        onDigit = onDigit,
                        onClear = onClear,
                        onBackspace = onBackspace,
                        onSign = onSign,
                        onDoubleZero = onDoubleZero,
                    )
                }
            }
            if (index != rows.lastIndex || base != NumBase.Hex) {
                Spacer(Modifier.height(gap))
            }
        }
        if (base != NumBase.Hex) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                BaseKeyView(
                    spec = digit('0'),
                    width = keyWidth * 3 + gap * 2,
                    height = keyHeight,
                    enabled = true,
                    onDigit = onDigit,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onSign = onSign,
                    onDoubleZero = onDoubleZero,
                )
                BaseKeyView(
                    spec = doubleZero,
                    width = keyWidth,
                    height = keyHeight,
                    enabled = true,
                    onDigit = onDigit,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onSign = onSign,
                    onDoubleZero = onDoubleZero,
                )
            }
        }
    }
}

@Composable
private fun BaseKeyView(
    spec: BaseKeySpec,
    width: Dp,
    height: Dp,
    enabled: Boolean,
    onDigit: (Char) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onSign: () -> Unit,
    onDoubleZero: () -> Unit,
) {
    val design = LocalDesign.current
    val isDigit = spec.kind == BaseKeyKind.Digit || spec.kind == BaseKeyKind.DoubleZero
    val contentColor = when (spec.kind) {
        BaseKeyKind.Clear, BaseKeyKind.Backspace -> design.onDanger
        BaseKeyKind.Sign -> design.operatorText
        else -> design.digitText
    }
    val action = {
        if (enabled) {
            when (spec.kind) {
                BaseKeyKind.Digit -> spec.digit?.let(onDigit)
                BaseKeyKind.Clear -> onClear()
                BaseKeyKind.Backspace -> onBackspace()
                BaseKeyKind.Sign -> onSign()
                BaseKeyKind.DoubleZero -> onDoubleZero()
            }
        }
    }
    GlowKey(
        modifier = Modifier
            .width(width)
            .height(height)
            .alpha(if (enabled) 1f else 0.28f),
        baseColor = if (isDigit) design.surface else design.scientificSurface,
        pressedColor = if (isDigit) design.surfacePressed else design.scientificPressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = contentColor,
        shape = design.keyShape,
        baseGradient = if (isDigit) design.surfaceGradient else design.scientificGradient,
        borderColor = design.keyBorder,
        borderWidth = design.keyBorderWidth,
        glowScale = 0.85f,
        effects = design.keyEffects,
        onClick = action,
    ) {
        if (spec.kind == BaseKeyKind.Backspace) {
            androidx.compose.material3.Icon(
                imageVector = org.openui.calculator.ui.components.AppIcons.Backspace,
                contentDescription = stringResource(R.string.action_delete),
                modifier = Modifier.size((height.value * 0.4f).coerceIn(15f, 24f).dp),
                tint = LocalContentColor.current,
            )
        } else {
            Text(
                text = spec.label,
                color = LocalContentColor.current,
                fontSize = (height.value * 0.36f).coerceIn(15f, 28f).sp,
                style = if (isDigit) design.digitStyle else design.operatorStyle,
                maxLines = 1,
            )
        }
    }
}

internal fun allowedDigit(char: Char, radix: Int): Boolean =
    Character.digit(char, radix) >= 0

internal fun parseValue(input: String, radix: Int): BigInteger {
    val clean = input.replace("−", "-").trim()
    if (clean.isEmpty() || clean == "-") return BigInteger.ZERO
    return runCatching { BigInteger(clean, radix) }.getOrDefault(BigInteger.ZERO)
}

internal fun appendDigit(input: String, digit: Char, radix: Int): String {
    if (!allowedDigit(digit, radix)) return input
    val negative = input.startsWith("-")
    var body = if (negative) input.drop(1) else input
    if (body == "0") body = digit.uppercaseChar().toString() else body += digit.uppercaseChar()
    if (body.length > 64) return input
    return if (negative) "-$body" else body
}

internal fun appendDoubleZero(input: String, radix: Int): String {
    val negative = input.startsWith("-")
    val body = if (negative) input.drop(1) else input
    if (body == "0") return input
    if (!allowedDigit('0', radix)) return input
    val next = body + "00"
    if (next.length > 64) return input
    return if (negative) "-$next" else next
}

internal fun backspace(input: String): String {
    if (input.length <= 1) return "0"
    val next = input.dropLast(1)
    return if (next.isEmpty() || next == "-") "0" else next
}

internal fun toggleSign(input: String): String {
    if (input == "0" || input.isEmpty()) return input
    return if (input.startsWith("-")) input.drop(1) else "-$input"
}

internal fun formatPlain(value: BigInteger, radix: Int): String {
    if (value == BigInteger.ZERO) return "0"
    val negative = value.signum() < 0
    val digits = value.abs().toString(radix).uppercase()
    return if (negative) "-$digits" else digits
}

internal fun displayInput(input: String, radix: Int): String {
    if (input.isEmpty() || input == "-") return "0"
    val negative = input.startsWith("-")
    val body = if (negative) input.drop(1) else input
    val grouped = groupDigits(body, groupSize(radix))
    return (if (negative) "−" else "") + grouped
}

internal fun displayValue(value: BigInteger, radix: Int): String {
    if (value == BigInteger.ZERO) return "0"
    val negative = value.signum() < 0
    val digits = value.abs().toString(radix).uppercase()
    val grouped = groupDigits(digits, groupSize(radix))
    return (if (negative) "−" else "") + grouped
}

internal fun groupSize(radix: Int): Int = when (radix) {
    16, 2 -> 4
    8 -> 3
    else -> 3
}

internal fun groupDigits(digits: String, size: Int): String {
    if (digits.length <= size) return digits
    val builder = StringBuilder(digits.length + digits.length / size)
    for (index in digits.indices) {
        if (index > 0 && (digits.length - index) % size == 0) builder.append('\u202F')
        builder.append(digits[index])
    }
    return builder.toString()
}

private fun copyToClipboard(context: android.content.Context, text: String) {
    val clipboard = context.getSystemService(android.content.ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(
        android.content.ClipData.newPlainText(context.getString(R.string.base_title), text),
    )
    Toast.makeText(context, context.getString(R.string.toast_copied), Toast.LENGTH_SHORT).show()
}


