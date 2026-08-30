package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

data class AppBentoColors(
    val background: Color,
    val cardSurface: Color,
    val cardSurfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTitle: Color,
    val cardBlue: Color,
    val cardBlueAccent: Color,
    val cardBlueText: Color,
    val cardOrange: Color,
    val cardOrangeAccent: Color,
    val cardOrangeText: Color,
    val cardEmerald: Color,
    val cardEmeraldAccent: Color,
    val cardEmeraldText: Color,
    val cardPurple: Color,
    val cardPurpleAccent: Color,
    val cardPurpleText: Color,
    val isDark: Boolean
)

val LightBentoColors = AppBentoColors(
    background = Color(0xFFF3F6FB),
    cardSurface = Color.White,
    cardSurfaceVariant = Color(0xFFF8FAFC),
    border = Color(0xFFE2E8F0),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    textTitle = Color(0xFF1E1B4B),
    cardBlue = Color(0xFFE7F0FF),
    cardBlueAccent = Color(0xFF2563EB),
    cardBlueText = Color(0xFF1E40AF),
    cardOrange = Color(0xFFFFF4E7),
    cardOrangeAccent = Color(0xFFEA580C),
    cardOrangeText = Color(0xFF9A3412),
    cardEmerald = Color(0xFFE7FFE9),
    cardEmeraldAccent = Color(0xFF16A34A),
    cardEmeraldText = Color(0xFF166534),
    cardPurple = Color(0xFFF1E7FF),
    cardPurpleAccent = Color(0xFF7E22CE),
    cardPurpleText = Color(0xFF581C87),
    isDark = false
)

val DarkBentoColors = AppBentoColors(
    background = Color(0xFF0B0F19),
    cardSurface = Color(0xFF161E2E),
    cardSurfaceVariant = Color(0xFF1E293B),
    border = Color(0xFF2A374A),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    textTitle = Color(0xFFF1F5F9),
    cardBlue = Color(0xFF172554),
    cardBlueAccent = Color(0xFF60A5FA),
    cardBlueText = Color(0xFFBFDBFE),
    cardOrange = Color(0xFF3B1E08),
    cardOrangeAccent = Color(0xFFFB923C),
    cardOrangeText = Color(0xFFFED7AA),
    cardEmerald = Color(0xFF063319),
    cardEmeraldAccent = Color(0xFF4ADE80),
    cardEmeraldText = Color(0xFFBBF7D0),
    cardPurple = Color(0xFF2E1065),
    cardPurpleAccent = Color(0xFFC084FC),
    cardPurpleText = Color(0xFFE9D5FF),
    isDark = true
)

val LocalAppBentoColors = staticCompositionLocalOf { LightBentoColors }

object AppTheme {
    val colors: AppBentoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppBentoColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFF60A5FA),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFF93C5FD),
    tertiary = Color(0xFFC084FC),
    background = Color(0xFF0B0F19),
    surface = Color(0xFF161E2E),
    surfaceVariant = Color(0xFF1E293B),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF2A374A)
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimaryIndigo,
    onPrimary = Color.White,
    primaryContainer = BentoCardBlue,
    onPrimaryContainer = BentoNavyDark,
    secondary = BentoPrimaryIndigoLight,
    onSecondary = Color.White,
    secondaryContainer = BentoCardPurple,
    onSecondaryContainer = BentoCardPurpleText,
    tertiary = BentoCardEmeraldAccent,
    background = BentoBackground,
    surface = SurfaceCard,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFEDF2F7),
    onSurfaceVariant = TextSecondary,
    outline = BentoBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val bentoColors = if (darkTheme) DarkBentoColors else LightBentoColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    // When in light theme (light background), icons must be dark so battery/wifi/signal are clearly visible
                    // When in dark theme (dark background), icons must be white/light
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    CompositionLocalProvider(LocalAppBentoColors provides bentoColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
