package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val MedinaEmeraldColorScheme = lightColorScheme(
    primary = EmeraldPrimary, // 0xFF0D9488 instead of 10B981 but let's stick to AppleEmerald
    onPrimary = Color.White,
    primaryContainer = AppleEmeraldTrack,
    onPrimaryContainer = AppleEmeraldDark,
    
    secondary = AppleAmber,
    onSecondary = Color.White,
    secondaryContainer = AppleAmberTrack,
    onSecondaryContainer = AppleAmberDark,
    
    tertiary = AppleCyan,
    onTertiary = Color.White,
    tertiaryContainer = AppleCyanTrack,
    onTertiaryContainer = AppleCyanDark,
    
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurface = OnSurfaceLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outlineVariant = BorderLight
)

private val KaabaGoldColorScheme = darkColorScheme(
    primary = KaabaGoldPrimary,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF382D12),
    onPrimaryContainer = KaabaGoldSecondary,
    
    secondary = KaabaGoldSecondary,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF4B3C18),
    onSecondaryContainer = KaabaGoldPrimary,
    
    tertiary = Color(0xFFD4AF37),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF4A4021),
    onTertiaryContainer = Color(0xFFE5CC75),

    background = KaabaBlackBg,
    surface = KaabaBlackSurface,
    surfaceVariant = Color(0xFF282830),
    onSurface = Color(0xFFF9FAFB),
    onSurfaceVariant = Color(0xFFD1D5DB),
    outlineVariant = Color(0xFF333333)
)

private val NightNavyColorScheme = darkColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFBFDBFE),
    
    secondary = NavyCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0369A1),
    onSecondaryContainer = Color(0xFFBAE6FD),
    
    tertiary = Color(0xFF38BDF8),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF0C4A6E),
    onTertiaryContainer = Color(0xFFE0F2FE),

    background = NavyBg,
    surface = NavySurface,
    surfaceVariant = Color(0xFF243356),
    onSurface = Color(0xFFF8FAFC),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFF243356)
)

private val RoseAmberColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E6),
    onPrimaryContainer = Color(0xFF881337),
    
    secondary = RoseAmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    
    tertiary = Color(0xFFE11D48),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE7F3),
    onTertiaryContainer = Color(0xFF831843),

    background = RoseBg,
    surface = RoseSurface,
    surfaceVariant = Color(0xFFFDE8E8),
    onSurface = Color(0xFF1F2937),
    onSurfaceVariant = Color(0xFF6B7280),
    outlineVariant = Color(0xFFE5E7EB)
)

@Composable
fun MyApplicationTheme(
    selectedTheme: AppThemeOption = AppThemeOption.MEDINA_EMERALD,
    fontScale: AppFontScale = AppFontScale.NORMAL,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (selectedTheme) {
        AppThemeOption.MEDINA_EMERALD -> MedinaEmeraldColorScheme
        AppThemeOption.KAABA_GOLD -> KaabaGoldColorScheme
        AppThemeOption.NIGHT_NAVY -> NightNavyColorScheme
        AppThemeOption.ROSE_AMBER -> RoseAmberColorScheme
    }

    CompositionLocalProvider(
        LocalFontScale provides fontScale.scaleFactor,
        LocalAppTheme provides selectedTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
