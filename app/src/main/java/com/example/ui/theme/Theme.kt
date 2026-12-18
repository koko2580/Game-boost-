package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.Update13AccentPreset
import com.example.data.WallpaperTheme

data class TurboAccentPalette(
    val accent: Color = CrimsonTurbo,
    val accentBright: Color = CrimsonBright,
    val accentDeep: Color = CrimsonDeep,
    val secondaryGlow: Color = ElectricCyan,
    val glassAlpha: Float = 0.86f,
    val glowIntensity: Float = 0.85f
)

val LocalTurboAccent = staticCompositionLocalOf { TurboAccentPalette() }

val TurboShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun accentPaletteForTheme(
    theme: WallpaperTheme,
    v13Preset: Update13AccentPreset = Update13AccentPreset.CRIMSON,
    customAccentHex: Long = 0xFFFF2438L,
    glassAlpha: Float = 0.86f,
    glowIntensity: Float = 0.85f
): TurboAccentPalette {
    val base = if (v13Preset != Update13AccentPreset.CRIMSON || theme == WallpaperTheme.OBSIDIAN_CRIMSON) {
        when (v13Preset) {
            Update13AccentPreset.CRIMSON -> when (theme) {
                WallpaperTheme.CYBER_AMBER -> TurboAccentPalette(
                    accent = CyberAmber,
                    accentBright = Color(0xFFFFD54F),
                    accentDeep = CyberAmberDeep,
                    secondaryGlow = CrimsonTurbo
                )
                WallpaperTheme.ELECTRIC_CYAN -> TurboAccentPalette(
                    accent = ElectricCyan,
                    accentBright = Color(0xFF6EFFFF),
                    accentDeep = ElectricCyanDeep,
                    secondaryGlow = Color(0xFF536DFE)
                )
                WallpaperTheme.STEALTH_CARBON -> TurboAccentPalette(
                    accent = Color(0xFFD9E3F5),
                    accentBright = Color(0xFFFFFFFF),
                    accentDeep = Color(0xFF475470),
                    secondaryGlow = ElectricCyan
                )
                else -> TurboAccentPalette(
                    accent = CrimsonTurbo,
                    accentBright = CrimsonBright,
                    accentDeep = CrimsonDeep,
                    secondaryGlow = ElectricCyan
                )
            }
            Update13AccentPreset.ELECTRIC_CYAN -> TurboAccentPalette(
                accent = ElectricCyan,
                accentBright = Color(0xFF70FFFF),
                accentDeep = ElectricCyanDeep,
                secondaryGlow = Color(0xFF536DFE)
            )
            Update13AccentPreset.ROG_PURPLE -> TurboAccentPalette(
                accent = Color(0xFFB366FF),
                accentBright = Color(0xFFD2A6FF),
                accentDeep = Color(0xFF4B1E80),
                secondaryGlow = ElectricCyan
            )
            Update13AccentPreset.NEON_EMERALD -> TurboAccentPalette(
                accent = Color(0xFF00E676),
                accentBright = Color(0xFF69F0AE),
                accentDeep = Color(0xFF0A4D2B),
                secondaryGlow = ElectricCyan
            )
            Update13AccentPreset.GOLD_MECHA -> TurboAccentPalette(
                accent = Color(0xFFFFB300),
                accentBright = Color(0xFFFFE082),
                accentDeep = Color(0xFF5E3F00),
                secondaryGlow = CrimsonTurbo
            )
            Update13AccentPreset.CUSTOM_RGB -> {
                val custom = Color(customAccentHex)
                TurboAccentPalette(
                    accent = custom,
                    accentBright = custom.copy(alpha = 0.92f),
                    accentDeep = Color(
                        red = (custom.red * 0.45f).coerceIn(0f, 1f),
                        green = (custom.green * 0.45f).coerceIn(0f, 1f),
                        blue = (custom.blue * 0.45f).coerceIn(0f, 1f),
                        alpha = 1f
                    ),
                    secondaryGlow = ElectricCyan
                )
            }
        }
    } else {
        when (theme) {
            WallpaperTheme.CYBER_AMBER -> TurboAccentPalette(CyberAmber, Color(0xFFFFD54F), CyberAmberDeep, CrimsonTurbo)
            WallpaperTheme.ELECTRIC_CYAN -> TurboAccentPalette(ElectricCyan, Color(0xFF6EFFFF), ElectricCyanDeep, Color(0xFF536DFE))
            WallpaperTheme.STEALTH_CARBON -> TurboAccentPalette(Color(0xFFD9E3F5), Color(0xFFFFFFFF), Color(0xFF475470), ElectricCyan)
            else -> TurboAccentPalette(CrimsonTurbo, CrimsonBright, CrimsonDeep, ElectricCyan)
        }
    }
    return base.copy(
        glassAlpha = glassAlpha.coerceIn(0.45f, 0.98f),
        glowIntensity = glowIntensity.coerceIn(0f, 1.5f)
    )
}

@Composable
fun TurboGameXTheme(
    wallpaperTheme: WallpaperTheme = WallpaperTheme.OBSIDIAN_CRIMSON,
    v13AccentPreset: Update13AccentPreset = Update13AccentPreset.CRIMSON,
    customAccentHex: Long = 0xFFFF2438L,
    glassAlpha: Float = 0.86f,
    glowIntensity: Float = 0.85f,
    content: @Composable () -> Unit
) {
    val target = accentPaletteForTheme(
        theme = wallpaperTheme,
        v13Preset = v13PresetResolve(v13AccentPreset),
        customAccentHex = customAccentHex,
        glassAlpha = glassAlpha,
        glowIntensity = glowIntensity
    )
    val animSpec = tween<Color>(durationMillis = 360)
    val accent by animateColorAsState(target.accent, animSpec, label = "theme_accent")
    val accentBright by animateColorAsState(target.accentBright, animSpec, label = "theme_accent_bright")
    val accentDeep by animateColorAsState(target.accentDeep, animSpec, label = "theme_accent_deep")
    val secondaryGlow by animateColorAsState(target.secondaryGlow, animSpec, label = "theme_secondary")

    val palette = TurboAccentPalette(
        accent = accent,
        accentBright = accentBright,
        accentDeep = accentDeep,
        secondaryGlow = secondaryGlow,
        glassAlpha = target.glassAlpha,
        glowIntensity = target.glowIntensity
    )

    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = Color.White,
        primaryContainer = palette.accentDeep,
        onPrimaryContainer = TextPrimary,
        secondary = palette.secondaryGlow,
        onSecondary = ObsidianVoid,
        tertiary = EmeraldActive,
        onTertiary = Color.White,
        background = ObsidianVoid,
        onBackground = TextPrimary,
        surface = MidnightSurface,
        onSurface = TextPrimary,
        surfaceVariant = CyberSlate,
        onSurfaceVariant = TextSecondary,
        outline = CyberBorder,
        error = CrimsonBright,
        onError = Color.White
    )

    CompositionLocalProvider(LocalTurboAccent provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TurboTypography,
            shapes = TurboShapes,
            content = content
        )
    }
}

private fun v13PresetResolve(preset: Update13AccentPreset): Update13AccentPreset = preset
