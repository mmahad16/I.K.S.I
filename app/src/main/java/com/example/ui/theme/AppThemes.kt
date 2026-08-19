package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemePreset(
    val id: String,
    val title: String,
    val description: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val fontColorPrimary: Color,
    val fontColorSecondary: Color,
    val fontColorMuted: Color,
    val screenBackground: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val headerGradient: List<Color>
) {
    ROYAL_NAVY(
        id = "ROYAL_NAVY",
        title = "Royal Navy & Amber Gold",
        description = "Official I.K.S.I Prestige Academy Blue & Amber Gold with Crisp Navy Fonts",
        primaryColor = Color(0xFF1E3A8A),
        secondaryColor = Color(0xFF0D9488),
        accentColor = Color(0xFFF59E0B),
        fontColorPrimary = Color(0xFF0F172A),
        fontColorSecondary = Color(0xFF334155),
        fontColorMuted = Color(0xFF64748B),
        screenBackground = Color(0xFFF8FAFC),
        cardBackground = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFE2E8F0),
        headerGradient = listOf(Color(0xFF0B192C), Color(0xFF1E3A8A), Color(0xFF1E40AF))
    ),
    EMERALD_ACADEMIC(
        id = "EMERALD_ACADEMIC",
        title = "Emerald & Forest Teal",
        description = "Fresh Academic Forest Green with Crisp Emerald Typography",
        primaryColor = Color(0xFF065F46),
        secondaryColor = Color(0xFF0D9488),
        accentColor = Color(0xFFD97706),
        fontColorPrimary = Color(0xFF06281E),
        fontColorSecondary = Color(0xFF134E3F),
        fontColorMuted = Color(0xFF335C4E),
        screenBackground = Color(0xFFF4FBF7),
        cardBackground = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFD1EBE1),
        headerGradient = listOf(Color(0xFF064E3B), Color(0xFF065F46), Color(0xFF047857))
    ),
    DEEP_VIOLET(
        id = "DEEP_VIOLET",
        title = "Imperial Violet & Indigo",
        description = "Royal Academic Purple & Indigo with Elegant Violet Typography",
        primaryColor = Color(0xFF6B21A8),
        secondaryColor = Color(0xFF4F46E5),
        accentColor = Color(0xFFF43F5E),
        fontColorPrimary = Color(0xFF281446),
        fontColorSecondary = Color(0xFF4C1D95),
        fontColorMuted = Color(0xFF6B429A),
        screenBackground = Color(0xFFFAF7FE),
        cardBackground = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFE9D8FD),
        headerGradient = listOf(Color(0xFF3B0764), Color(0xFF6B21A8), Color(0xFF7C3AED))
    ),
    CRIMSON_BURGUNDY(
        id = "CRIMSON_BURGUNDY",
        title = "Crimson Ruby & Warm Gold",
        description = "Classic Cambridge University Ruby with Warm Crimson Fonts",
        primaryColor = Color(0xFF991B1B),
        secondaryColor = Color(0xFFB45309),
        accentColor = Color(0xFFEAB308),
        fontColorPrimary = Color(0xFF361414),
        fontColorSecondary = Color(0xFF7F1D1D),
        fontColorMuted = Color(0xFF994444),
        screenBackground = Color(0xFFFEF8F8),
        cardBackground = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFFECACA),
        headerGradient = listOf(Color(0xFF450A0A), Color(0xFF881337), Color(0xFF991B1B))
    ),
    SUNSET_AMBER(
        id = "SUNSET_AMBER",
        title = "Sunset Bronze & Coral",
        description = "Warm Amber, Coral & Bronze Accents with High-Contrast Typography",
        primaryColor = Color(0xFFC2410C),
        secondaryColor = Color(0xFFD97706),
        accentColor = Color(0xFF0284C7),
        fontColorPrimary = Color(0xFF431407),
        fontColorSecondary = Color(0xFF7C2D12),
        fontColorMuted = Color(0xFF9A3412),
        screenBackground = Color(0xFFFFFBF7),
        cardBackground = Color(0xFFFFFFFF),
        cardBorder = Color(0xFFFFEDD5),
        headerGradient = listOf(Color(0xFF7C2D12), Color(0xFFC2410C), Color(0xFFEA580C))
    ),
    MIDNIGHT_DARK(
        id = "MIDNIGHT_DARK",
        title = "Midnight Slate & Electric Cyan (Dark Mode)",
        description = "Modern High-Tech Dark Mode with Bright Glowing Fonts & Cyan Accents",
        primaryColor = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF818CF8),
        accentColor = Color(0xFF34D399),
        fontColorPrimary = Color(0xFFF8FAFC),
        fontColorSecondary = Color(0xFFE2E8F0),
        fontColorMuted = Color(0xFF94A3B8),
        screenBackground = Color(0xFF0B1120),
        cardBackground = Color(0xFF131D31),
        cardBorder = Color(0xFF1E293B),
        headerGradient = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B))
    );

    companion object {
        fun fromId(id: String): ThemePreset {
            return entries.find { it.id.equals(id, ignoreCase = true) } ?: ROYAL_NAVY
        }
    }
}

val LocalThemePreset = compositionLocalOf { ThemePreset.ROYAL_NAVY }

fun getPresetLightColorScheme(preset: ThemePreset): ColorScheme {
    return when (preset) {
        ThemePreset.ROYAL_NAVY -> lightColorScheme(
            primary = Color(0xFF1E3A8A),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEFF6FF),
            onPrimaryContainer = Color(0xFF1E3A8A),
            secondary = Color(0xFF0D9488),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF0FDFA),
            onSecondaryContainer = Color(0xFF115E59),
            tertiary = Color(0xFFD97706),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFFBEB),
            onTertiaryContainer = Color(0xFF92400E),
            background = Color(0xFFF8FAFC),
            onBackground = Color(0xFF0F172A),
            surface = Color.White,
            onSurface = Color(0xFF1E293B),
            surfaceVariant = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF475569),
            outline = Color(0xFFCBD5E1)
        )
        ThemePreset.EMERALD_ACADEMIC -> lightColorScheme(
            primary = Color(0xFF065F46),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFECFDF5),
            onPrimaryContainer = Color(0xFF064E3B),
            secondary = Color(0xFF0D9488),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF0FDFA),
            onSecondaryContainer = Color(0xFF115E59),
            tertiary = Color(0xFFD97706),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFFBEB),
            onTertiaryContainer = Color(0xFF92400E),
            background = Color(0xFFF4FBF7),
            onBackground = Color(0xFF06281E),
            surface = Color.White,
            onSurface = Color(0xFF132E27),
            surfaceVariant = Color(0xFFE6F4EA),
            onSurfaceVariant = Color(0xFF335C4E),
            outline = Color(0xFFA7D7C5)
        )
        ThemePreset.DEEP_VIOLET -> lightColorScheme(
            primary = Color(0xFF6B21A8),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFAF5FF),
            onPrimaryContainer = Color(0xFF4A044E),
            secondary = Color(0xFF4F46E5),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFEEF2FF),
            onSecondaryContainer = Color(0xFF312E81),
            tertiary = Color(0xFFF43F5E),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFF1F2),
            onTertiaryContainer = Color(0xFF9F1239),
            background = Color(0xFFFAF7FE),
            onBackground = Color(0xFF281446),
            surface = Color.White,
            onSurface = Color(0xFF281446),
            surfaceVariant = Color(0xFFF3E8FF),
            onSurfaceVariant = Color(0xFF581C87),
            outline = Color(0xFFD8B4FE)
        )
        ThemePreset.CRIMSON_BURGUNDY -> lightColorScheme(
            primary = Color(0xFF991B1B),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFEF2F2),
            onPrimaryContainer = Color(0xFF7F1D1D),
            secondary = Color(0xFFB45309),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFFBEB),
            onSecondaryContainer = Color(0xFF78350F),
            tertiary = Color(0xFFEAB308),
            onTertiary = Color.Black,
            tertiaryContainer = Color(0xFFFEF9C3),
            onTertiaryContainer = Color(0xFF713F12),
            background = Color(0xFFFEF8F8),
            onBackground = Color(0xFF361414),
            surface = Color.White,
            onSurface = Color(0xFF361414),
            surfaceVariant = Color(0xFFFEE2E2),
            onSurfaceVariant = Color(0xFF7F1D1D),
            outline = Color(0xFFFECACA)
        )
        ThemePreset.SUNSET_AMBER -> lightColorScheme(
            primary = Color(0xFFC2410C),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFFFEDD5),
            onPrimaryContainer = Color(0xFF7C2D12),
            secondary = Color(0xFFD97706),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFEF3C7),
            onSecondaryContainer = Color(0xFF78350F),
            tertiary = Color(0xFF0284C7),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFE0F2FE),
            onTertiaryContainer = Color(0xFF0369A1),
            background = Color(0xFFFFFBF7),
            onBackground = Color(0xFF431407),
            surface = Color.White,
            onSurface = Color(0xFF431407),
            surfaceVariant = Color(0xFFFFEDD5),
            onSurfaceVariant = Color(0xFF9A3412),
            outline = Color(0xFFFED7AA)
        )
        ThemePreset.MIDNIGHT_DARK -> darkColorScheme(
            primary = Color(0xFF38BDF8),
            onPrimary = Color(0xFF082F49),
            primaryContainer = Color(0xFF0C4A6E),
            onPrimaryContainer = Color(0xFFE0F2FE),
            secondary = Color(0xFF818CF8),
            onSecondary = Color(0xFF1E1B4B),
            secondaryContainer = Color(0xFF312E81),
            onSecondaryContainer = Color(0xFFE0E7FF),
            tertiary = Color(0xFF34D399),
            onTertiary = Color(0xFF022C22),
            tertiaryContainer = Color(0xFF064E3B),
            onTertiaryContainer = Color(0xFFA7F3D0),
            background = Color(0xFF0B1120),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xFF131D31),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFFCBD5E1),
            outline = Color(0xFF334155)
        )
    }
}
