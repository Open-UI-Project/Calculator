package org.openui.calculator.ui.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.openui.calculator.R
import org.openui.calculator.ui.components.AppIcons
import org.openui.calculator.ui.components.InfoCard
import org.openui.calculator.ui.components.ScreenHeader
import org.openui.calculator.ui.components.SettingCard
import org.openui.calculator.ui.theme.LocalDesign

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val design = LocalDesign.current
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .padding(WindowInsets.safeDrawing.asPaddingValues())
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
    ) {
        ScreenHeader(title = stringResource(R.string.about_title), onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF4F4F6), design.cardShape)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                painter = painterResource(id = R.drawable.openui_logo),
                contentDescription = stringResource(R.string.about_logo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                contentScale = ContentScale.Fit,
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "OpenUI Calculator",
            color = design.textPrimary,
            style = design.titleStyle,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.about_version, "1.0.0"),
            color = design.textSecondary,
            style = design.bodyStyle,
        )

        Spacer(Modifier.height(18.dp))
        InfoCard {
            Column {
                Text(
                    text = stringResource(R.string.about_tagline),
                    color = design.textPrimary,
                    style = design.bodyStyle,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.about_privacy),
                    color = design.textSecondary,
                    style = design.bodyStyle,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.about_built_with),
                    color = design.textSecondary,
                    style = design.bodyStyle,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        SettingCard(
            icon = AppIcons.OpenInNew,
            title = stringResource(R.string.about_repo),
            subtitle = "github.com/Open-UI-Project/Calculator",
            onClick = {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://github.com/Open-UI-Project/Calculator"),
                )
                runCatching { context.startActivity(intent) }.onFailure {
                    Toast.makeText(context, context.getString(R.string.about_browser_error), Toast.LENGTH_SHORT).show()
                }
            },
        )

        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.about_footer),
            color = design.textTertiary,
            fontSize = 12.sp,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }
}
