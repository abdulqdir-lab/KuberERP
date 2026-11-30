package com.kubererp.app.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val KuberColorScheme = lightColorScheme(
    primary = Blue,
    onPrimary = White,
    primaryContainer = BlueLight,
    secondary = Amber,
    onSecondary = Navy,
    secondaryContainer = AmberLight,
    tertiary = Purple,
    onTertiary = White,
    tertiaryContainer = PurpleLight,
    background = LightGray,
    onBackground = Navy,
    surface = White,
    onSurface = Navy,
    surfaceVariant = LightGray,
    onSurfaceVariant = SlateGray,
    error = Rose,
    onError = White,
    errorContainer = RoseLight,
    outline = SlateGray
)

@Composable
fun KuberERPTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Navy.toArgb()
            window.navigationBarColor = Navy.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = KuberColorScheme,
        typography = KuberTypography,
        content = content
    )
}
