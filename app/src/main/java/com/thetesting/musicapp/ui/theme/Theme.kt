package com.thetesting.musicapp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.thetesting.musicapp.model.AppThemeId

data class ThemeGradientPalette(
    val start: Color,
    val end: Color,
    val isLight: Boolean,
    val isGlassTheme: Boolean = false,
    val bgTop: Color = Color(0xFF0B0F17),
    val bgMid: Color = Color(0xFF0B0F17),
    val bgBottom: Color = Color(0xFF0B0F17),
    val orbPrimary: Color = Color(0xFF8B5CF6),
    val orbSecondary: Color = Color(0xFFEC4899),
    val isY2kHolographic: Boolean = false
)

val LocalThemeExtras = staticCompositionLocalOf {
    ThemeGradientPalette(
        start = Color(0xFF7C6CF6),
        end = Color(0xFFEC4899),
        isLight = false,
        isGlassTheme = true,
        bgTop = Color(0xFF8689EC),
        bgMid = Color(0xFF8C7EE8),
        bgBottom = Color(0xFF7685EA),
        orbPrimary = Color(0xFFC4B5FD),
        orbSecondary = Color(0xFFF472B6)
    )
}

fun paletteForTheme(themeId: AppThemeId): Pair<ColorScheme, ThemeGradientPalette> {
    return when (themeId) {
        AppThemeId.DREAMY_GLASS -> darkColorScheme(
            primary = Color(0xFF6D5DF6),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0x52FFFFFF),
            onPrimaryContainer = Color(0xFFFFFFFF),
            secondary = Color(0xFFF472B6),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFF8583EA),
            onBackground = Color(0xFFFFFFFF),
            surface = Color(0x2EFFFFFF),
            onSurface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0x24FFFFFF),
            onSurfaceVariant = Color(0xE6F3F0FF),
            error = Color(0xFFFCA5A5),
            onError = Color(0xFF450A0A)
        ) to ThemeGradientPalette(
            start = Color(0xFF6D5DF6),
            end = Color(0xFFF472B6),
            isLight = false,
            isGlassTheme = true,
            bgTop = Color(0xFF8B93F2),
            bgMid = Color(0xFF8C7AE6),
            bgBottom = Color(0xFF7283EC),
            orbPrimary = Color(0xFFE9D5FF),
            orbSecondary = Color(0xFFF9A8D4)
        )

        AppThemeId.MIDNIGHT_EMERALD -> darkColorScheme(
            primary = Color(0xFF10B981),
            onPrimary = Color(0xFF052E1E),
            primaryContainer = Color(0xFF064E3B),
            onPrimaryContainer = Color(0xFFA7F3D0),
            secondary = Color(0xFF22D3EE),
            onSecondary = Color(0xFF083344),
            background = Color(0xFF0B0F17),
            onBackground = Color(0xFFF3F4F6),
            surface = Color(0xFF131A26),
            onSurface = Color(0xFFF3F4F6),
            surfaceVariant = Color(0xFF1C2536),
            onSurfaceVariant = Color(0xFF9CA3AF),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A)
        ) to ThemeGradientPalette(
            start = Color(0xFF10B981),
            end = Color(0xFF06B6D4),
            isLight = false,
            isGlassTheme = false,
            bgTop = Color(0xFF0F172A),
            bgMid = Color(0xFF0B0F17),
            bgBottom = Color(0xFF091318),
            orbPrimary = Color(0xFF10B981),
            orbSecondary = Color(0xFF06B6D4)
        )

        AppThemeId.CYBER_VIOLET -> darkColorScheme(
            primary = Color(0xFF8B5CF6),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF4C1D95),
            onPrimaryContainer = Color(0xFFEDE9FE),
            secondary = Color(0xFFEC4899),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFF0C0818),
            onBackground = Color(0xFFF5F3FF),
            surface = Color(0xFF16102A),
            onSurface = Color(0xFFF5F3FF),
            surfaceVariant = Color(0xFF231A3F),
            onSurfaceVariant = Color(0xFFC4B5FD),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519)
        ) to ThemeGradientPalette(
            start = Color(0xFF6D28D9),
            end = Color(0xFFEC4899),
            isLight = false,
            isGlassTheme = false,
            bgTop = Color(0xFF1A1038),
            bgMid = Color(0xFF0C0818),
            bgBottom = Color(0xFF160B24),
            orbPrimary = Color(0xFF8B5CF6),
            orbSecondary = Color(0xFFEC4899)
        )

        AppThemeId.GLASS_AURORA -> darkColorScheme(
            primary = Color(0xFF60A5FA),
            onPrimary = Color(0xFF082F49),
            primaryContainer = Color(0xFF1E3A8A),
            onPrimaryContainer = Color(0xFFDBEAFE),
            secondary = Color(0xFFA78BFA),
            onSecondary = Color(0xFF2E1065),
            background = Color(0xFF091124),
            onBackground = Color(0xFFF1F5F9),
            surface = Color(0x331E293B),
            onSurface = Color(0xFFF1F5F9),
            surfaceVariant = Color(0x28334155),
            onSurfaceVariant = Color(0xFFCBD5E1),
            error = Color(0xFFF87171),
            onError = Color(0xFF450A0A)
        ) to ThemeGradientPalette(
            start = Color(0xFF3B82F6),
            end = Color(0xFF8B5CF6),
            isLight = false,
            isGlassTheme = true,
            bgTop = Color(0xFF172554),
            bgMid = Color(0xFF0F172A),
            bgBottom = Color(0xFF1E1B4B),
            orbPrimary = Color(0xFF60A5FA),
            orbSecondary = Color(0xFFA78BFA)
        )

        AppThemeId.SUNSET_BOLD -> darkColorScheme(
            primary = Color(0xFFF97316),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFF7C2D12),
            onPrimaryContainer = Color(0xFFFFEDD5),
            secondary = Color(0xFFF43F5E),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFF140B0E),
            onBackground = Color(0xFFFFF7ED),
            surface = Color(0xFF211218),
            onSurface = Color(0xFFFFF7ED),
            surfaceVariant = Color(0xFF331B24),
            onSurfaceVariant = Color(0xFFFDBA74),
            error = Color(0xFFEF4444),
            onError = Color(0xFF450A0A)
        ) to ThemeGradientPalette(
            start = Color(0xFFF97316),
            end = Color(0xFFEC4899),
            isLight = false,
            isGlassTheme = false,
            bgTop = Color(0xFF2D1216),
            bgMid = Color(0xFF140B0E),
            bgBottom = Color(0xFF240D1B),
            orbPrimary = Color(0xFFF97316),
            orbSecondary = Color(0xFFF43F5E)
        )

        AppThemeId.ROSE_VELVET -> darkColorScheme(
            primary = Color(0xFFF472B6),
            onPrimary = Color(0xFF500724),
            primaryContainer = Color(0xFF831843),
            onPrimaryContainer = Color(0xFFFCE7F3),
            secondary = Color(0xFFFBBF24),
            onSecondary = Color(0xFF451A03),
            background = Color(0xFF140C12),
            onBackground = Color(0xFFFDF2F8),
            surface = Color(0xFF21141E),
            onSurface = Color(0xFFFDF2F8),
            surfaceVariant = Color(0xFF321E2D),
            onSurfaceVariant = Color(0xFFF9A8D4),
            error = Color(0xFFFB7185),
            onError = Color(0xFF4C0519)
        ) to ThemeGradientPalette(
            start = Color(0xFFDB2777),
            end = Color(0xFFF59E0B),
            isLight = false,
            isGlassTheme = false,
            bgTop = Color(0xFF2B1124),
            bgMid = Color(0xFF140C12),
            bgBottom = Color(0xFF1F130B),
            orbPrimary = Color(0xFFF472B6),
            orbSecondary = Color(0xFFFBBF24)
        )

        AppThemeId.Y2K_CHROME -> darkColorScheme(
            primary = Color(0xFFE2E8F0),
            onPrimary = Color(0xFF06070B),
            primaryContainer = Color(0xFF1E2436),
            onPrimaryContainer = Color(0xFFF8FAFC),
            secondary = Color(0xFF67E8F9),
            onSecondary = Color(0xFF06070B),
            tertiary = Color(0xFFA78BFA),
            background = Color(0xFF06070B),
            onBackground = Color(0xFFF8FAFC),
            surface = Color(0xCC0D111C),
            onSurface = Color(0xFFF8FAFC),
            surfaceVariant = Color(0xFF161B2B),
            onSurfaceVariant = Color(0xFFCBD5E1),
            error = Color(0xFFF472B6),
            onError = Color(0xFF06070B)
        ) to ThemeGradientPalette(
            start = Color(0xFF67E8F9),
            end = Color(0xFFA78BFA),
            isLight = false,
            isGlassTheme = true,
            bgTop = Color(0xFF07080E),
            bgMid = Color(0xFF0B0E18),
            bgBottom = Color(0xFF06070B),
            orbPrimary = Color(0xFF67E8F9),
            orbSecondary = Color(0xFFF472B6),
            isY2kHolographic = true
        )

        AppThemeId.MINIMAL_LIGHT -> lightColorScheme(
            primary = Color(0xFF5B4FE9),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFEDE9FE),
            onPrimaryContainer = Color(0xFF312E81),
            secondary = Color(0xFF0EA5E9),
            onSecondary = Color(0xFFFFFFFF),
            background = Color(0xFFF6F7FB),
            onBackground = Color(0xFF111827),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111827),
            surfaceVariant = Color(0xFFE5E7EB),
            onSurfaceVariant = Color(0xFF6B7280),
            error = Color(0xFFDC2626),
            onError = Color(0xFFFFFFFF)
        ) to ThemeGradientPalette(
            start = Color(0xFF5B4FE9),
            end = Color(0xFFEC4899),
            isLight = true,
            isGlassTheme = false,
            bgTop = Color(0xFFF6F7FB),
            bgMid = Color(0xFFF6F7FB),
            bgBottom = Color(0xFFEEF2FF),
            orbPrimary = Color(0xFFC7D2FE),
            orbSecondary = Color(0xFFFBCFE8)
        )
    }
}

@Composable
fun MusikKuTheme(
    themeId: AppThemeId = AppThemeId.DREAMY_GLASS,
    content: @Composable () -> Unit
) {
    val (colorScheme, extras) = paletteForTheme(themeId)
    CompositionLocalProvider(LocalThemeExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}
