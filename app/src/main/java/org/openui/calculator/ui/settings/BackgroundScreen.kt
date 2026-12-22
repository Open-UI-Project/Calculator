package org.openui.calculator.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.CalculatorViewModel
import org.openui.calculator.R
import org.openui.calculator.data.BackgroundKind
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.BackgroundLayer
import org.openui.calculator.ui.components.InfoCard
import org.openui.calculator.ui.components.ScreenHeader
import org.openui.calculator.ui.components.SettingCard
import org.openui.calculator.ui.components.SettingsGroup
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun BackgroundScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit,
) {
    val design = LocalDesign.current
    val context = LocalContext.current

    fun persist(uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
    }

    val imageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            persist(uri)
            val mime = context.contentResolver.getType(uri)
            val isGif = mime?.contains("gif", ignoreCase = true) == true ||
                uri.toString().endsWith(".gif", ignoreCase = true)
            viewModel.setBackground(if (isGif) BackgroundKind.Gif else BackgroundKind.Image, uri.toString())
        }
    }
    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            persist(uri)
            viewModel.setBackground(BackgroundKind.Video, uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        ScreenHeader(title = stringResource(R.string.background_title), onBack = onBack)
        Text(
            text = stringResource(R.string.background_intro),
            color = design.textSecondary,
            style = design.bodyStyle,
        )
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(design.cardShape)
                .border(design.keyBorderWidth, design.keyBorder, design.cardShape),
            contentAlignment = Alignment.Center,
        ) {
            BackgroundLayer(
                kind = viewModel.backgroundKind,
                uri = viewModel.backgroundUri,
                design = design,
            )
            if (viewModel.backgroundKind == BackgroundKind.None) {
                Text(
                    text = stringResource(R.string.background_not_selected),
                    color = design.textSecondary,
                    style = design.bodyStyle,
                )
            }
        }

        SettingsGroup(title = stringResource(R.string.background_source_group)) {
            SettingCard(
                icon = AppIcons.Wallpaper,
                title = stringResource(R.string.background_image),
                subtitle = stringResource(R.string.background_image_subtitle),
                onClick = { imageLauncher.launch(arrayOf("image/*")) },
            )
            SettingCard(
                icon = AppIcons.Grid,
                title = stringResource(R.string.background_gif),
                subtitle = stringResource(R.string.background_gif_subtitle),
                onClick = { imageLauncher.launch(arrayOf("image/*")) },
            )
            SettingCard(
                icon = AppIcons.Wallpaper,
                title = stringResource(R.string.background_video),
                subtitle = stringResource(R.string.background_video_subtitle),
                onClick = { videoLauncher.launch(arrayOf("video/*")) },
            )
        }

        if (viewModel.backgroundKind != BackgroundKind.None) {
            Spacer(Modifier.height(4.dp))
            SettingCard(
                icon = AppIcons.Close,
                title = stringResource(R.string.background_remove),
                subtitle = stringResource(R.string.background_remove_subtitle),
                onClick = { viewModel.clearBackground() },
            )
        }

        Spacer(Modifier.height(16.dp))
        InfoCard {
            Column {
                Text(
                    text = stringResource(R.string.background_info),
                    color = design.textSecondary,
                    style = design.bodyStyle,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.background_no_permissions),
                    color = design.textTertiary,
                    fontSize = 12.sp,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
