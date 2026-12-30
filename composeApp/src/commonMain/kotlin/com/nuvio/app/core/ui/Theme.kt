package com.nuvio.app.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

val LocalAppTheme = staticCompositionLocalOf { AppTheme.WHITE }
val LocalThemePalette = staticCompositionLocalOf { ThemeColors.White }

val MaterialTheme.themePalette: ThemeColorPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalThemePalette.current

val MaterialTheme.appTheme: AppTheme
    @Composable
    @ReadOnlyComposable
    get() = LocalAppTheme.current

/** The Material 3 type scale is used as is; Nuvio's own scale maps onto it. */
private val NuvioTypography = Typography()

private val NuvioTypeTokens = NuvioTypeScale(
    labelXs = NuvioTypography.labelSmall,
    labelSm = NuvioTypography.labelMedium,
    bodySm = NuvioTypography.bodySmall,
    bodyMd = NuvioTypography.bodyMedium,
    bodyLg = NuvioTypography.bodyLarge,
    titleSm = NuvioTypography.titleMedium,
    titleMd = NuvioTypography.titleLarge,
    titleLg = NuvioTypography.headlineMedium,
    displaySm = NuvioTypography.headlineLarge,
    displayMd = NuvioTypography.displayMedium,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val NuvioMotionScheme = MotionScheme.expressive()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NuvioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: AppTheme = AppTheme.WHITE,
    amoled: Boolean = false,
    customThemeColors: CustomThemeColors = CustomThemeColors.Default,
    content: @Composable () -> Unit,
) {
    val palette = remember(appTheme, customThemeColors) {
        ThemeColors.getColorPalette(appTheme, customThemeColors)
    }
    val colorScheme = remember(palette, amoled) { buildMaterialColorScheme(palette.secondary, amoled) }
    val tokens = remember(colorScheme) { defaultNuvioThemeTokens(colorScheme) }
    // Solid accents follow the generated primary; gradient themes keep their own colors.
    val localPalette = remember(palette, colorScheme) {
        if (palette.accentGradient.size >= 2) {
            palette
        } else {
            palette.copy(
                secondary = colorScheme.primary,
                onSecondary = colorScheme.onPrimary,
                accentGradient = listOf(colorScheme.primary),
            )
        }
    }

    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = 1f,
        ),
        LocalNuvioThemeTokens provides tokens,
        LocalNuvioTypeScale provides NuvioTypeTokens,
        LocalAppTheme provides appTheme,
        LocalThemePalette provides localPalette,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            motionScheme = NuvioMotionScheme,
            typography = NuvioTypography,
        ) {
            SkeletonAnimationProvider(content = content)
        }
    }
}
