package com.example.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class AppThemeOption(val displayName: String, val description: String) {
    MEDINA_EMERALD("Medine Yeşili", "Zümrüt yeşili ve nane tonları"),
    KAABA_GOLD("Kâbe Siyahı & Altın", "Asil siyah ve zengin altın sarısı"),
    NIGHT_NAVY("Gece Laciverti", "Derin gece mavisi ve starlight"),
    ROSE_AMBER("Gül Kurusu", "Huzur veren gül ve kehribar tonları");

    fun getLocalizedName(strings: AppStrings): String = when (this) {
        MEDINA_EMERALD -> strings.settingsThemeMedinaName
        KAABA_GOLD -> strings.settingsThemeKaabaName
        NIGHT_NAVY -> strings.settingsThemeNightName
        ROSE_AMBER -> strings.settingsThemeRoseName
    }

    fun getLocalizedDescription(strings: AppStrings): String = when (this) {
        MEDINA_EMERALD -> strings.settingsThemeMedinaDesc
        KAABA_GOLD -> strings.settingsThemeKaabaDesc
        NIGHT_NAVY -> strings.settingsThemeNightDesc
        ROSE_AMBER -> strings.settingsThemeRoseDesc
    }
}

enum class AppFontScale(val displayName: String, val scaleFactor: Float) {
    NORMAL("Normal", 1.0f),
    LARGE("Büyük", 1.15f),
    EXTRA_LARGE("Çok Büyük (Rahat Okuma)", 1.30f);

    fun getLocalizedName(strings: AppStrings): String = when (this) {
        NORMAL -> strings.settingsFontNormal
        LARGE -> strings.settingsFontLarge
        EXTRA_LARGE -> strings.settingsFontExtraLarge
    }
}

val LocalFontScale = compositionLocalOf { 1.0f }
val LocalAppTheme = compositionLocalOf { AppThemeOption.MEDINA_EMERALD }
