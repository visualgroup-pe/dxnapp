package pe.confluencia.dxnbody.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val LightColors = lightColorScheme(
    primary = DxnBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE4E1FB),
    onPrimaryContainer = DxnBlueDeep,
    secondary = DxnRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE2DA),
    onSecondaryContainer = Color(0xFF5C1406),
    tertiary = Color(0xFF9A6E17),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCEFCF),
    onTertiaryContainer = Color(0xFF4A3300),
    background = Color(0xFFF5F6FB),
    onBackground = Color(0xFF15152A),
    surface = Color.White,
    onSurface = Color(0xFF15152A),
    surfaceVariant = Color(0xFFECEEF7),
    onSurfaceVariant = Color(0xFF4A4C63),
    surfaceContainerLow = Color(0xFFF9F9FD),
    surfaceContainer = Color(0xFFF1F2F9),
    surfaceContainerHigh = Color(0xFFEAEBF5),
    outline = Color(0xFF7A7C96),
    outlineVariant = Color(0xFFD5D7E6),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB4ADFF),
    onPrimary = Color(0xFF1B126A),
    primaryContainer = Color(0xFF2E2690),
    onPrimaryContainer = Color(0xFFE4E1FF),
    secondary = Color(0xFFFF9677),
    onSecondary = Color(0xFF5C1406),
    secondaryContainer = Color(0xFF7D2410),
    onSecondaryContainer = Color(0xFFFFDBD1),
    tertiary = GoldLight,
    onTertiary = Color(0xFF3F2C00),
    tertiaryContainer = Color(0xFF5B4210),
    onTertiaryContainer = Color(0xFFFCEFCF),
    background = Color(0xFF0B0B1F),
    onBackground = Color(0xFFE6E5F5),
    surface = Color(0xFF131430),
    onSurface = Color(0xFFE6E5F5),
    surfaceVariant = Color(0xFF262844),
    onSurfaceVariant = Color(0xFFC6C6DC),
    surfaceContainerLow = Color(0xFF15162F),
    surfaceContainer = Color(0xFF1A1B37),
    surfaceContainerHigh = Color(0xFF222443),
    outline = Color(0xFF8F90AA),
    outlineVariant = Color(0xFF3A3C5A),
)

@Composable
fun DxnBodyTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
