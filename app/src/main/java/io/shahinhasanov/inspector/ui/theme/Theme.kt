package io.shahinhasanov.inspector.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Navy700,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = Amber600,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = Surface,
    onBackground = Grey900,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = Grey900,
    error = Red600,
    onError = androidx.compose.ui.graphics.Color.White,
    outline = Grey200
)

private val DarkColors = darkColorScheme(
    primary = Navy500,
    onPrimary = Navy900,
    secondary = Amber400,
    onSecondary = Navy900,
    background = Navy900,
    onBackground = androidx.compose.ui.graphics.Color.White,
    surface = Navy900,
    onSurface = androidx.compose.ui.graphics.Color.White,
    error = Red600,
    onError = androidx.compose.ui.graphics.Color.White,
    outline = Navy700
)

@Composable
fun InspectorTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (useDarkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = InspectorTypography,
        content = content
    )
}
