package org.openui.calculator.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) {
    val design = LocalDesign.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlowIconButton(
            icon = AppIcons.ArrowBack,
            contentDescription = stringResource(R.string.action_back),
            onClick = onBack,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            color = design.textPrimary,
            style = design.titleStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    val design = LocalDesign.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = design.textSecondary,
            style = design.labelStyle,
            modifier = Modifier.padding(start = 8.dp, top = 18.dp, bottom = 8.dp),
        )
        content()
    }
}

@Composable
fun SettingCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: String? = null,
) {
    val design = LocalDesign.current
    GlowKey(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        baseColor = design.panel,
        pressedColor = design.surfacePressed,
        accent = design.accent,
        accentBright = design.accentBright,
        contentColor = design.textPrimary,
        shape = design.cardShape,
        borderColor = design.keyBorder,
        borderWidth = design.keyBorderWidth,
        glowScale = 0.8f,
        effects = design.keyEffects,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(design.accentDim.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = design.accentBright,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, color = design.textPrimary, style = design.bodyStyle)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = design.textSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                Text(text = trailing, color = design.accentBright, style = design.labelStyle)
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = AppIcons.ArrowForward,
                contentDescription = null,
                tint = design.textTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun SwitchSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val design = LocalDesign.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(design.panel, design.cardShape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(design.accentDim.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = design.accentBright,
                modifier = Modifier.size(21.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = design.textPrimary, style = design.bodyStyle)
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = design.textSecondary,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(12.dp))
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = design.equalsText,
                checkedTrackColor = design.accent,
                uncheckedThumbColor = design.textSecondary,
                uncheckedTrackColor = design.surfacePressed,
            ),
        )
    }
}

@Composable
fun InfoCard(content: @Composable () -> Unit) {
    val design = LocalDesign.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(design.panel.copy(alpha = 0.85f), design.cardShape)
            .padding(16.dp),
    ) {
        content()
    }
}
