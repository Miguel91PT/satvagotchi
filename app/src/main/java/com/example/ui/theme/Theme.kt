package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SatvagotchiExtendedColors(
    val physical: Color,
    val physicalTrack: Color,
    val psychic: Color,
    val psychicTrack: Color,
    val spiritual: Color,
    val spiritualTrack: Color,
    val gold: Color,
    val shellTop: Color,
    val shellBottom: Color,
    val bezel: Color,
    val cardBorder: Color,
    val upavasaAccent: Color
)

val LightExtendedColors = SatvagotchiExtendedColors(
    physical = PhysicalEmerald,
    physicalTrack = PhysicalEmeraldSoft,
    psychic = PsychicSky,
    psychicTrack = PsychicSkySoft,
    spiritual = SpiritualAmethyst,
    spiritualTrack = SpiritualAmethystSoft,
    gold = MarigoldGold,
    shellTop = ShellCoralLight,
    shellBottom = ShellTerracottaDeep,
    bezel = BezelWarmCream,
    cardBorder = SandstoneBorder,
    upavasaAccent = CosmicIndigo
)

val DarkExtendedColors = SatvagotchiExtendedColors(
    physical = Color(0xFF34D399),
    physicalTrack = Color(0xFF134E4A),
    psychic = Color(0xFF38BDF8),
    psychicTrack = Color(0xFF0C4A6E),
    spiritual = Color(0xFFC084FC),
    spiritualTrack = Color(0xFF4C1D95),
    gold = Color(0xFFFBBF24),
    shellTop = ShellIndigoTop,
    shellBottom = ShellIndigoBottom,
    bezel = BezelDarkSlate,
    cardBorder = CosmicBorder,
    upavasaAccent = UpavasaGlow
)

val LocalSatvagotchiColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = SunriseSaffron,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    secondary = MarigoldGold,
    onSecondary = WarmEspresso,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = CosmicIndigo,
    onTertiary = StarlightCream,
    tertiaryContainer = Color(0xFFE0E7FF),
    onTertiaryContainer = CosmicIndigo,
    background = LotusCream,
    onBackground = WarmEspresso,
    surface = LotusCream,
    onSurface = WarmEspresso,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = MutedCocoa,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFBF5),
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = Color(0xFFF2E2CD),
    outline = SandstoneBorder,
    outlineVariant = Color(0xFFEDE0CE),
    error = LotusRose,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SunriseSaffron,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5A250C),
    onPrimaryContainer = Color(0xFFFFDCC2),
    secondary = Color(0xFFFBBF24),
    onSecondary = DeepCosmicVoid,
    secondaryContainer = Color(0xFF4B370C),
    onSecondaryContainer = SoftMarigold,
    tertiary = UpavasaGlow,
    onTertiary = DeepCosmicVoid,
    tertiaryContainer = Color(0xFF312E81),
    onTertiaryContainer = Color(0xFFE0E7FF),
    background = DeepCosmicVoid,
    onBackground = StarlightCream,
    surface = CosmicIndigo,
    onSurface = StarlightCream,
    surfaceVariant = CosmicCard,
    onSurfaceVariant = MoonlitLavender,
    surfaceContainerLowest = Color(0xFF0D0B26),
    surfaceContainerLow = Color(0xFF191640),
    surfaceContainer = CosmicCard,
    surfaceContainerHigh = CosmicCardElevated,
    outline = CosmicBorder,
    outlineVariant = Color(0xFF332E6E),
    error = Color(0xFFFB7185),
    onError = DeepCosmicVoid
)

@Composable
fun SatvagotchiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSatvagotchiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SatvagotchiTypography,
            content = content
        )
    }
}
