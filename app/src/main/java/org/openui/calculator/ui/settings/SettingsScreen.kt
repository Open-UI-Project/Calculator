package org.openui.calculator.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.openui.calculator.CalculatorViewModel
import org.openui.calculator.R
import org.openui.calculator.data.BackgroundKind
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.InfoCard
import org.openui.calculator.ui.components.ScreenHeader
import org.openui.calculator.ui.components.SettingCard
import org.openui.calculator.ui.components.SettingsGroup
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun SettingsScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenMonet: () -> Unit,
    onOpenBackground: () -> Unit,
) {
    val design = LocalDesign.current
    val backgroundLabel = when (viewModel.backgroundKind) {
        BackgroundKind.None -> stringResource(R.string.bg_none)
        BackgroundKind.Image -> stringResource(R.string.bg_image)
        BackgroundKind.Gif -> stringResource(R.string.bg_gif)
        BackgroundKind.Video -> stringResource(R.string.bg_video)
    }
    val themeModeLabel = stringResource(viewModel.themeMode.titleRes)
    Column(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        ScreenHeader(title = stringResource(R.string.settings_title), onBack = onBack)

        SettingsGroup(title = stringResource(R.string.settings_customization)) {
            SettingCard(
                icon = AppIcons.Palette,
                title = stringResource(R.string.settings_theme),
                subtitle = "${viewModel.appTheme.title} · $themeModeLabel",
                onClick = onOpenAppearance,
            )
            SettingCard(
                icon = AppIcons.Settings,
                title = "Monet",
                subtitle = if (viewModel.monetEnabled) {
                    stringResource(R.string.settings_monet_on)
                } else {
                    stringResource(R.string.settings_monet_off)
                },
                onClick = onOpenMonet,
            )
            SettingCard(
                icon = AppIcons.Wallpaper,
                title = stringResource(R.string.settings_background),
                subtitle = backgroundLabel,
                onClick = onOpenBackground,
            )
        }

        Spacer(Modifier.height(20.dp))
        InfoCard {
            Text(
                text = stringResource(R.string.settings_info),
                color = design.textSecondary,
                style = design.bodyStyle,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
