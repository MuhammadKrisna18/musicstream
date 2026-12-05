package com.example.p5.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.p5.domain.model.AppThemeId

object DefaultThemePalettes {

    val defaultDark = AppColorScheme(
        id = AppThemeId.DEFAULT_DARK,
        isDark = true,
        background = Color(0xFF000000),
        surface = Color(0xFF0E0E0E),
        surfaceVariant = Color(0xFF181818),
        card = Color(0xFF121212),
        cardHigh = Color(0xFF202020),
        floatingDock = Color(0xEB0A0A0A),
        accent = Color(0xFF1ED760),
        accentSecondary = Color(0xFF1DB954),
        accentLight = Color(0xFF6EE7B7),
        accentDark = Color(0xFF15803D),
        accentGlow = Color(0x4D1ED760),
        onAccent = Color(0xFF000000),
        glassFillSubtle = Color(0x0AFFFFFF),
        glassFillLight = Color(0x14FFFFFF),
        glassFillMedium = Color(0x1FFFFFFF),
        glassBorderSubtle = Color(0x1AFFFFFF),
        glassBorderBright = Color(0x3DFFFFFF),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFB3B3B3),
        textTertiary = Color(0xFF8C8C8C),
        textMuted = Color(0xFF5E5E5E),
        backgroundImageRes = null
    )

    val defaultLight = AppColorScheme(
        id = AppThemeId.DEFAULT_LIGHT,
        isDark = false,
        background = Color(0xFFF6F6F7),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFECECEE),
        card = Color(0xFFFFFFFF),
        cardHigh = Color(0xFFF0F0F2),
        floatingDock = Color(0xF0FFFFFF),
        accent = Color(0xFF16A34A),
        accentSecondary = Color(0xFF1DB954),
        accentLight = Color(0xFF86EFAC),
        accentDark = Color(0xFF15803D),
        accentGlow = Color(0x3316A34A),
        onAccent = Color(0xFFFFFFFF),
        glassFillSubtle = Color(0x08000000),
        glassFillLight = Color(0x0F000000),
        glassFillMedium = Color(0x17000000),
        glassBorderSubtle = Color(0x14000000),
        glassBorderBright = Color(0x2E000000),
        textPrimary = Color(0xFF121212),
        textSecondary = Color(0xFF535353),
        textTertiary = Color(0xFF757575),
        textMuted = Color(0xFFA3A3A3),
        backgroundImageRes = null
    )
}
