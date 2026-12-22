package org.openui.calculator.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.CalculatorViewModel
import org.openui.calculator.R
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.GlowKey
import org.openui.calculator.ui.components.ScreenHeader
import org.openui.calculator.ui.components.SettingsGroup
import org.openui.calculator.ui.theme.AppTheme
import org.openui.calculator.ui.theme.DesignTokens
import org.openui.calculator.ui.theme.LocalDesign
import org.openui.calculator.ui.theme.ThemeMode
import org.openui.calculator.ui.theme.buildDesign

@Composable
fun AppearanceScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
) {
    val design = LocalDesign.current
    Column(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        ScreenHeader(title = stringResource(R.string.settings_theme), onBack = onBack)
        Text(
            text = stringResource(R.string.appearance_intro),
            color = design.textSecondary,
            style = design.bodyStyle,
        )
        SettingsGroup(title = stringResource(R.string.theme_mode_group)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    ThemeModeChip(
                        label = stringResource(mode.titleRes),
                        selected = viewModel.themeMode == mode,
                        onClick = { viewModel.updateThemeMode(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        AppTheme.entries.forEach { theme ->
            ThemeOptionCard(
                theme = theme,
                selected = viewModel.appTheme == theme,
                monet = viewModel.monetEnabled,
                onClick = { viewModel.setTheme(theme) },
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ThemeModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val design = LocalDesign.current
    GlowKey(
        modifier = modifier.height(42.dp),
        baseColor = if (selected) design.accent else design.panel,
        pressedColor = design.surfacePressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = if (selected) design.equalsText else design.textSecondary,
        shape = design.tabShape,
        borderColor = if (selected) design.accent else design.keyBorder,
        borderWidth = design.keyBorderWidth,
        glowScale = 0.7f,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = design.labelStyle.copy(fontSize = 12.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ThemeOptionCard(
    theme: AppTheme,
    selected: Boolean,
    monet: Boolean,
    onClick: () -> Unit,
) {
    val design = LocalDesign.current
    val context = LocalContext.current
    val dark = design.isDark
    val preview = remember(theme, monet, dark, context) { buildDesign(context, theme, monet, dark) }
    GlowKey(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        baseColor = design.panel,
        pressedColor = design.surfacePressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = design.textPrimary,
        shape = design.cardShape,
        borderColor = if (selected) design.accent else design.keyBorder,
        borderWidth = if (selected) 1.5.dp else design.keyBorderWidth,
        glowScale = 0.8f,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = theme.title,
                        color = design.textPrimary,
                        style = design.bodyStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = descriptionFor(theme),
                        color = design.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(design.accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = AppIcons.Check,
                            contentDescription = null,
                            tint = design.equalsText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            ThemePreviewStrip(preview)
        }
    }
}

@Composable
private fun ThemePreviewStrip(preview: DesignTokens) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PreviewKey(preview, preview.digitText, "7", background = preview.surface)
        PreviewKey(preview, preview.operatorText, "×", background = preview.operatorSurface)
        PreviewKey(
            preview,
            preview.onDanger,
            if (preview.theme == AppTheme.OpenUI) "C" else "AC",
            background = preview.dangerSurface,
        )
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 32.dp)
                .clip(preview.equalsShape)
                .background(preview.equalsBrush),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = "=", color = preview.equalsText, style = preview.operatorStyle, fontSize = 16.sp)
        }
        Spacer(Modifier.width(2.dp))
        listOf(preview.background, preview.accent, preview.accentBright, preview.danger).forEach { color ->
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
private fun PreviewKey(
    preview: DesignTokens,
    textColor: Color,
    label: String,
    background: Color,
) {
    Box(
        modifier = Modifier
            .size(width = 38.dp, height = 32.dp)
            .clip(preview.keyShape)
            .background(background)
            .border(preview.keyBorderWidth, preview.keyBorder, preview.keyShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, color = textColor, style = preview.digitStyle, fontSize = 14.sp)
    }
}

@Composable
private fun descriptionFor(theme: AppTheme): String = when (theme) {
    AppTheme.OpenUI -> stringResource(R.string.theme_desc_openui)
    AppTheme.Expressive -> stringResource(R.string.theme_desc_expressive)
    AppTheme.OnePlus -> stringResource(R.string.theme_desc_oneplus)
    AppTheme.Nothing -> stringResource(R.string.theme_desc_nothing)
}
