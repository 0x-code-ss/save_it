package com.geekhaven.saveit.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ── Dark scheme: deep black + Phi-blue accents (HypeLauncher feel) ───────────
private val DarkColorScheme = darkColorScheme(
    primary                = CarbonAccent,
    onPrimary              = Color(0xFF003258),
    primaryContainer       = CardBackground,
    onPrimaryContainer     = PhiBlueLight,
    secondary              = PhiBlueLight,
    onSecondary            = Color(0xFF003258),
    secondaryContainer     = Color(0xFF1E3A52),
    onSecondaryContainer   = PhiShimmer,
    tertiary               = PhiShimmer,
    onTertiary             = Color(0xFF00344A),
    tertiaryContainer      = Color(0xFF0A2840),
    onTertiaryContainer    = PhiBlueLight,
    error                  = ExpenseRedDark,
    onError                = Color(0xFF690005),
    errorContainer         = Color(0xFF93000A),
    onErrorContainer       = ExpenseRedDark,
    background             = DeepBlack,
    onBackground           = Color(0xFFE2E8F0),
    surface                = CardBlack,
    onSurface              = Color(0xFFE2E8F0),
    surfaceVariant         = Color(0xFF1A2433),
    onSurfaceVariant       = Color(0xFFA0B4C8),
    outline                = Color(0xFF2A3A4A),
    outlineVariant         = Color(0xFF1A2A3A),
    surfaceContainerLowest = Color(0xFF050A0F),
    surfaceContainerLow    = Color(0xFF0A1017),
    surfaceContainer       = CardBlack,
    surfaceContainerHigh   = Color(0xFF152030),
    surfaceContainerHighest = CardBackground,
    inverseSurface         = Color(0xFFE2E8F0),
    inverseOnSurface       = DeepBlack,
    inversePrimary         = PhiBlueAccent,
    scrim                  = Color(0xFF000000)
)

// ── Light scheme: clean white + blue primary ──────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary                = PhiBlueAccent,
    onPrimary              = Color.White,
    primaryContainer       = PhiShimmer,
    onPrimaryContainer     = PhiBlueDeep,
    secondary              = PhiBlue,
    onSecondary            = Color.White,
    secondaryContainer     = Color(0xFFDDEFFD),
    onSecondaryContainer   = PhiBlueDeep,
    tertiary               = Color(0xFF0277BD),
    onTertiary             = Color.White,
    background             = Color(0xFFF6F9FF),
    onBackground           = Color(0xFF0F1A2A),
    surface                = Color(0xFFFFFFFF),
    onSurface              = Color(0xFF0F1A2A),
    surfaceVariant         = Color(0xFFDDE8F5),
    onSurfaceVariant       = Color(0xFF3A5068),
    outline                = Color(0xFF90A8C0),
    outlineVariant         = Color(0xFFCCDBE8),
    surfaceContainerLow    = Color(0xFFF0F5FF),
    surfaceContainer       = Color(0xFFE8F0FA),
    surfaceContainerHigh   = Color(0xFFDDE8F5),
    surfaceContainerHighest = Color(0xFFD0DFEE),
    error                  = ExpenseRed,
    onError                = Color.White,
    errorContainer         = Color(0xFFFFDAD6),
    onErrorContainer       = Color(0xFF410002),
    inverseSurface         = Color(0xFF1A2A3A),
    inverseOnSurface       = Color(0xFFECF2FA),
    inversePrimary         = CarbonAccent
)

@Composable
fun SaveItTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    selectedFont: String = "default",
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}
