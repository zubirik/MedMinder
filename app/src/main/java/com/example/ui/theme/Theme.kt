package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MedDarkPrimary,
    secondary = MedDarkSecondary,
    tertiary = MedDarkTertiary,
    background = ClinicalDarkBg,
    surface = ClinicalDarkSurface,
    onBackground = ClinicalLightSurface,
    onSurface = ClinicalLightSurface
)

private val LightColorScheme = lightColorScheme(
    primary = MedTealPrimary,
    secondary = MedTealSecondary,
    tertiary = MedTealTertiary,
    background = ClinicalLightBg,
    surface = ClinicalLightSurface,
    onBackground = ClinicalDarkBg,
    onSurface = ClinicalDarkBg
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable dynamic colors to ensure our specialized medical palette displays consistently
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
