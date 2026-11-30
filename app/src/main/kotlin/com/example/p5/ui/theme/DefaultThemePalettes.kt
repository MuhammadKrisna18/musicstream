package com.example.p5.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.p5.domain.model.AppThemeId

object DefaultThemePalettes {

    val defaultDark = AppColorScheme(
        id = AppThemeId.DEFAULT_DARK,
        isDark = true,
        background = Color(0xFF0A090C),
        surface = Color(0xFF141218),
        surfaceVariant = Color(0xFF1D1A23),
        card = Color(0xFF18151D),
        cardHigh = Color(0xFF231E2A),
        floatingDock = Color(0xEB100E14),
        accent = Color(0xFFFA2D48),
        accentSecondary = Color(0xFFFF5E7E),
        accentLight = Color(0xFFFFB3C1),
        accentDark = Color(0xFFBE123C),
        accentGlow = Color(0x4DFA2D48),
        onAccent = Color(0xFFFFFFFF),
        glassFillSubtle = Color(0x0AFFFFFF),
        glassFillLight = Color(0x14FFFFFF),
        glassFillMedium = Color(0x1FFFFFFF),
        glassBorderSubtle = Color(0x1FFFB3C1),
        glassBorderBright = Color(0x59FF5E7E),
        textPrimary = Color(0xFFFFFFFF),
        textSecondary = Color(0xFFC8C2D0),
        textTertiary = Color(0xFF938B9E),
        textMuted = Color(0xFF60586B),
        backgroundImageRes = null
    )

    val defaultLight = AppColorScheme(
        id = AppThemeId.DEFAULT_LIGHT,
        isDark = false,
        background = Color(0xFFFAF8F9),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF3EDF0),
        card = Color(0xFFFFFFFF),
        cardHigh = Color(0xFFF7F2F4),
        floatingDock = Color(0xF0FFFFFF),
        accent = Color(0xFFE11D48),
        accentSecondary = Color(0xFFFB7185),
        accentLight = Color(0xFFFDA4AF),
        accentDark = Color(0xFF9F1239),
        accentGlow = Color(0x33E11D48),
        onAccent = Color(0xFFFFFFFF),
        glassFillSubtle = Color(0x08000000),
        glassFillLight = Color(0x0F000000),
        glassFillMedium = Color(0x17000000),
        glassBorderSubtle = Color(0x14E11D48),
        glassBorderBright = Color(0x2EE11D48),
        textPrimary = Color(0xFF181114),
        textSecondary = Color(0xFF5C4D53),
        textTertiary = Color(0xFF847179),
        textMuted = Color(0xFFACA0A5),
        backgroundImageRes = null
    )
}
