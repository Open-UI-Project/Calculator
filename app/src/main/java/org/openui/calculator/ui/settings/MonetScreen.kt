package org.openui.calculator.ui.settings

import android.os.Build
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.CalculatorViewModel
import org.openui.calculator.R
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.InfoCard
import org.openui.calculator.ui.components.ScreenHeader
import org.openui.calculator.ui.components.SettingsGroup
import org.openui.calculator.ui.components.SwitchSettingRow
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun MonetScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
) {
    val design = LocalDesign.current
    val context = LocalContext.current
    val available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dynamicScheme = remember(available, design.isDark, context) {
        if (available) {
            runCatching {
                if (design.isDark) {
                    androidx.compose.material3.dynamicDarkColorScheme(context)
                } else {
                    androidx.compose.material3.dynamicLightColorScheme(context)
                }
            }.getOrNull()
        } else {
            null
        }
    }
    Column(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        ScreenHeader(title = "Monet", onBack = onBack)
        Text(
            text = stringResource(R.string.monet_intro),
            color = design.textSecondary,
            style = design.bodyStyle,
        )
        Spacer(Modifier.height(18.dp))
        SwitchSettingRow(
            icon = AppIcons.Palette,
            title = stringResource(R.string.monet_switch_title),
            subtitle = if (available) {
                stringResource(R.string.monet_switch_available)
            } else {
                stringResource(R.string.monet_switch_unavailable)
            },
            checked = viewModel.monetEnabled,
            enabled = available,
            onCheckedChange = viewModel::updateMonetEnabled,
        )
        if (!available) {
            Spacer(Modifier.height(16.dp))
            InfoCard {
                Text(
                    text = stringResource(R.string.monet_unavailable_info),
                    color = design.textSecondary,
                    style = design.bodyStyle,
                )
            }
        }
        if (available && dynamicScheme != null) {
            SettingsGroup(stringResource(R.string.monet_palette_group)) {
                InfoCard {
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                dynamicScheme.primary,
                                dynamicScheme.secondary,
                                dynamicScheme.tertiary,
                                dynamicScheme.error,
                            ).forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(color),
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.monet_palette_labels),
                            color = design.textTertiary,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        InfoCard {
            Text(
                text = stringResource(R.string.monet_info),
                color = design.textSecondary,
                style = design.bodyStyle,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}
