package com.example.p5.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.p5.domain.model.AppThemeId

object DefaultThemePalettes {

    val defaultDark = AppColorScheme(
        id = AppThemeId.DEFAULT_DARK,
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF08070B),
        surfaceVariant = Color(0xFF100E16),
        card = Color(0xFF0D0C12),
        cardHigh = Color(0xFF15131E),
        floatingDock = Color(0xEB050408),
        accent = Color(0xFFB388FF),
        accentSecondary = Color(0xFFC084FC),
        accentLight = Color(0xFFE9D5FF),
        accentDark = Color(0xFF7C3AED),
        accentGlow = Color(0x4DB388FF),
        onAccent = Color(0xFF0A0614),
        glassFillSubtle = Color(0x0AFFFFFF),
        glassFillLight = Color(0x14FFFFFF),
        glassFillMedium = Color(0x1FFFFFFF),
        glassBorderSubtle = Color(0x1AB388FF),
        glassBorderBright = Color(0x40C084FC),
        textPrimary = Color(0xFFFAF5FF),
        textSecondary = Color(0xFFB4A9C8),
        textTertiary = Color(0xFF817796),
        textMuted = Color(0xFF524A63),
        backgroundImageRes = null
    )

    val defaultLight = AppColorScheme(
        id = AppThemeId.DEFAULT_LIGHT,
        isDark = false,
        background = Color(0xFFFAF8FF),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF2EDFC),
        card = Color(0xFFFFFFFF),
        cardHigh = Color(0xFFF6F2FE),
        floatingDock = Color(0xF0FFFFFF),
        accent = Color(0xFF7C3AED),
        accentSecondary = Color(0xFF9333EA),
        accentLight = Color(0xFFD8B4FE),
        accentDark = Color(0xFF5B21B6),
        accentGlow = Color(0x337C3AED),
        onAccent = Color(0xFFFFFFFF),
        glassFillSubtle = Color(0x08000000),
        glassFillLight = Color(0x0F000000),
        glassFillMedium = Color(0x17000000),
        glassBorderSubtle = Color(0x147C3AED),
        glassBorderBright = Color(0x2E7C3AED),
        textPrimary = Color(0xFF120B21),
        textSecondary = Color(0xFF564B6E),
        textTertiary = Color(0xFF7A6F94),
        textMuted = Color(0xFFA69CB8),
        backgroundImageRes = null
    )
}
