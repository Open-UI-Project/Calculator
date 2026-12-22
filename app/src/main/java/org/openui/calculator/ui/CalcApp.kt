package org.openui.calculator.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.openui.calculator.CalculatorViewModel
import org.openui.calculator.ui.calculator.CalculatorScreen
import org.openui.calculator.ui.components.BackgroundLayer
import org.openui.calculator.ui.converter.ConverterScreen
import org.openui.calculator.ui.history.HistoryScreen
import org.openui.calculator.ui.settings.AboutScreen
import org.openui.calculator.ui.settings.AppearanceScreen
import org.openui.calculator.ui.settings.BackgroundScreen
import org.openui.calculator.ui.settings.BaseConverterScreen
import org.openui.calculator.ui.settings.MonetScreen
import org.openui.calculator.ui.settings.SettingsScreen
import org.openui.calculator.ui.theme.AppTheme
import org.openui.calculator.ui.theme.LocalDesign
import org.openui.calculator.ui.theme.OpenUICalculatorTheme
import org.openui.calculator.ui.theme.ThemeMode

enum class AppScreen(val depth: Int) {
    Calculator(0),
    Converter(1),
    History(1),
    Settings(1),
    About(1),
    BaseConverter(1),
    Appearance(2),
    Monet(2),
    Background(2),
}

private fun parentOf(screen: AppScreen): AppScreen = when (screen) {
    AppScreen.Appearance, AppScreen.Monet, AppScreen.Background -> AppScreen.Settings
    AppScreen.Calculator -> AppScreen.Calculator
    else -> AppScreen.Calculator
}

private data class ThemeSnapshot(
    val theme: AppTheme,
    val monet: Boolean,
    val dark: Boolean,
)

@Composable
fun CalculatorApp(viewModel: CalculatorViewModel) {
    var screenKey by rememberSaveable { mutableIntStateOf(0) }
    val screen = AppScreen.entries.getOrElse(screenKey) { AppScreen.Calculator }
    val navigate: (AppScreen) -> Unit = { target -> screenKey = target.ordinal }
    val goBack: () -> Unit = { screenKey = parentOf(screen).ordinal }
    val systemDark = isSystemInDarkTheme()
    val dark = when (viewModel.themeMode) {
        ThemeMode.System -> systemDark
        ThemeMode.Dark -> true
        ThemeMode.Light -> false
    }

    BackHandler(enabled = screen != AppScreen.Calculator) {
        goBack()
    }

    Crossfade(
        targetState = ThemeSnapshot(viewModel.appTheme, viewModel.monetEnabled, dark),
        animationSpec = tween(450),
        label = "themeSwitch",
    ) { themeState ->
        OpenUICalculatorTheme(
            theme = themeState.theme,
            monet = themeState.monet,
            dark = themeState.dark,
        ) {
            val design = LocalDesign.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(design.background),
            ) {
                BackgroundLayer(
                    kind = viewModel.backgroundKind,
                    uri = viewModel.backgroundUri,
                    design = design,
                )
                AnimatedContent(
                    targetState = screen,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        val forward = targetState.depth >= initialState.depth
                        val direction = if (forward) 1 else -1
                        val enter = fadeIn(tween(300)) +
                            slideInHorizontally(
                                animationSpec = spring(dampingRatio = 0.88f, stiffness = 380f),
                            ) { width -> direction * width / 3 } +
                            scaleIn(
                                initialScale = 0.94f,
                                animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f),
                            )
                        val exit = fadeOut(tween(190)) +
                            slideOutHorizontally(tween(260)) { width -> -direction * width / 5 } +
                            scaleOut(targetScale = 0.97f, animationSpec = tween(260))
                        enter togetherWith exit
                    },
                    label = "appScreens",
                ) { target ->
                    when (target) {
                        AppScreen.Calculator -> CalculatorScreen(
                            viewModel = viewModel,
                            onOpenConverter = { navigate(AppScreen.Converter) },
                            onOpenHistory = { navigate(AppScreen.History) },
                            onOpenSettings = { navigate(AppScreen.Settings) },
                            onOpenAbout = { navigate(AppScreen.About) },
                            onOpenBaseConverter = { navigate(AppScreen.BaseConverter) },
                        )

                        AppScreen.Converter -> ConverterScreen(
                            onBack = { navigate(AppScreen.Calculator) },
                        )

                        AppScreen.History -> HistoryScreen(
                            history = viewModel.history,
                            onBack = { navigate(AppScreen.Calculator) },
                            onUse = { entry ->
                                viewModel.restoreHistory(entry)
                                navigate(AppScreen.Calculator)
                            },
                            onDelete = viewModel::deleteHistory,
                            onClearAll = viewModel::clearHistory,
                        )

                        AppScreen.Settings -> SettingsScreen(
                            viewModel = viewModel,
                            onBack = { navigate(AppScreen.Calculator) },
                            onOpenAppearance = { navigate(AppScreen.Appearance) },
                            onOpenMonet = { navigate(AppScreen.Monet) },
                            onOpenBackground = { navigate(AppScreen.Background) },
                        )

                        AppScreen.Appearance -> AppearanceScreen(
                            viewModel = viewModel,
                            onBack = { navigate(AppScreen.Settings) },
                        )

                        AppScreen.Monet -> MonetScreen(
                            viewModel = viewModel,
                            onBack = { navigate(AppScreen.Settings) },
                        )

                        AppScreen.Background -> BackgroundScreen(
                            viewModel = viewModel,
                            onBack = { navigate(AppScreen.Settings) },
                        )

                        AppScreen.About -> AboutScreen(
                            onBack = { navigate(AppScreen.Calculator) },
                        )

                        AppScreen.BaseConverter -> BaseConverterScreen(
                            onBack = { navigate(AppScreen.Calculator) },
                        )
                    }
                }
            }
        }
    }
}
