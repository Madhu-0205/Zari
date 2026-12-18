package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage

private val ZariLightScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = PrimarySurfaceLight,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = EditorialVermilion,
    onSecondary = PrimarySurfaceLight,
    secondaryContainer = VermilionContainerLight,
    onSecondaryContainer = OnVermilionContainerLight,
    tertiary = ZariGoldLight,
    onTertiary = PrimarySurfaceLight,
    tertiaryContainer = ZariGoldContainerLight,
    onTertiaryContainer = OnZariGoldContainerLight,
    background = GalleryBackgroundLight,
    onBackground = PrimaryTextLight,
    surface = PrimarySurfaceLight,
    onSurface = PrimaryTextLight,
    surfaceVariant = SecondarySurfaceLight,
    onSurfaceVariant = SecondaryTextLight,
    surfaceBright = PrimarySurfaceLight,
    surfaceDim = WarmNeutralDimLight,
    surfaceContainerLowest = PrimarySurfaceLight,
    surfaceContainerLow = ElevatedSurfaceLight,
    surfaceContainer = WarmNeutralHighLight,
    surfaceContainerHigh = SecondarySurfaceLight,
    surfaceContainerHighest = WarmNeutralHighestLight,
    inverseSurface = PrimaryTextLight,
    inverseOnSurface = GalleryBackgroundLight,
    inversePrimary = CobaltPrimaryDark,
    outline = BorderStrongLight,
    outlineVariant = BorderHairlineLight,
    scrim = AtelierScrim,
    error = EditorialVermilionAccessible,
    onError = PrimarySurfaceLight,
    errorContainer = VermilionContainerLight,
    onErrorContainer = OnVermilionContainerLight
)

private val ZariDarkScheme = darkColorScheme(
    primary = CobaltPrimaryAction,
    onPrimary = PrimarySurfaceLight,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = VermilionSoftDark,
    onSecondary = GalleryBackgroundDark,
    secondaryContainer = VermilionContainerDark,
    onSecondaryContainer = OnVermilionContainerDark,
    tertiary = ZariGoldDark,
    onTertiary = GalleryBackgroundDark,
    tertiaryContainer = ZariGoldContainerDark,
    onTertiaryContainer = OnZariGoldContainerDark,
    background = GalleryBackgroundDark,
    onBackground = PrimaryTextDark,
    surface = ElevatedSurfaceDark,
    onSurface = PrimaryTextDark,
    surfaceVariant = HighestSurfaceDark,
    onSurfaceVariant = SecondaryTextDark,
    surfaceBright = SurfaceBrightDark,
    surfaceDim = SurfaceLowestDark,
    surfaceContainerLowest = SurfaceLowestDark,
    surfaceContainerLow = SurfaceLowDark,
    surfaceContainer = ElevatedSurfaceDark,
    surfaceContainerHigh = HighestSurfaceDark,
    surfaceContainerHighest = SurfaceBrightDark,
    inverseSurface = GalleryBackgroundLight,
    inverseOnSurface = PrimaryTextLight,
    inversePrimary = CobaltPrimaryDark,
    outline = BorderStrongDark,
    outlineVariant = BorderHairlineDark,
    scrim = AtelierScrim,
    error = VermilionSoftDark,
    onError = GalleryBackgroundDark,
    errorContainer = VermilionContainerDark,
    onErrorContainer = OnVermilionContainerDark
)

val ZariShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Immutable
data class AtelierTokens(
    val vermilionCampaign: Color,
    val vermilionContainer: Color,
    val onVermilionContainer: Color,
    val cobaltAccent: Color,
    val primaryAction: Color,
    val zariGold: Color,
    val zariGoldShimmer: Color,
    val zariGoldContainer: Color,
    val onZariGoldContainer: Color,
    val goldHairlineBorder: Color,
    val ecoAccent: Color,
    val ecoContainer: Color,
    val onEcoContainer: Color,
    val editorialScrimTop: Color,
    val editorialScrimBottom: Color,
    val hairlineBorder: Color,
    val strongBorder: Color,
    val reducedMotion: Boolean
)

val LocalAtelierTokens = staticCompositionLocalOf {
    AtelierTokens(
        vermilionCampaign = EditorialVermilion,
        vermilionContainer = VermilionContainerLight,
        onVermilionContainer = OnVermilionContainerLight,
        cobaltAccent = CobaltPrimaryLight,
        primaryAction = CobaltPrimaryLight,
        zariGold = ZariGoldLight,
        zariGoldShimmer = ZariGoldShimmerLight,
        zariGoldContainer = ZariGoldContainerLight,
        onZariGoldContainer = OnZariGoldContainerLight,
        goldHairlineBorder = ZariGoldShimmerLight.copy(alpha = 0.48f),
        ecoAccent = EcoLeafLight,
        ecoContainer = EcoContainerLight,
        onEcoContainer = OnEcoContainerLight,
        editorialScrimTop = Color.Transparent,
        editorialScrimBottom = PrimaryTextLight.copy(alpha = 0.86f),
        hairlineBorder = BorderHairlineLight,
        strongBorder = BorderStrongLight,
        reducedMotion = false
    )
}

@Composable
fun ZariTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.ENGLISH,
    reducedMotion: Boolean = false,
    compactWidth: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZariDarkScheme else ZariLightScheme
    val typography = zariTypography(language = language, compactScale = compactWidth)
    val tokens = if (darkTheme) {
        AtelierTokens(
            vermilionCampaign = VermilionSoftDark,
            vermilionContainer = VermilionContainerDark,
            onVermilionContainer = OnVermilionContainerDark,
            cobaltAccent = CobaltPrimaryDark,
            primaryAction = CobaltPrimaryAction,
            zariGold = ZariGoldDark,
            zariGoldShimmer = ZariGoldShimmerDark,
            zariGoldContainer = ZariGoldContainerDark,
            onZariGoldContainer = OnZariGoldContainerDark,
            goldHairlineBorder = ZariGoldDark.copy(alpha = 0.34f),
            ecoAccent = EcoLeafDark,
            ecoContainer = EcoContainerDark,
            onEcoContainer = OnEcoContainerDark,
            editorialScrimTop = Color.Transparent,
            editorialScrimBottom = GalleryBackgroundDark.copy(alpha = 0.94f),
            hairlineBorder = BorderHairlineDark,
            strongBorder = BorderStrongDark,
            reducedMotion = reducedMotion
        )
    } else {
        AtelierTokens(
            vermilionCampaign = EditorialVermilion,
            vermilionContainer = VermilionContainerLight,
            onVermilionContainer = OnVermilionContainerLight,
            cobaltAccent = CobaltPrimaryLight,
            primaryAction = CobaltPrimaryLight,
            zariGold = ZariGoldLight,
            zariGoldShimmer = ZariGoldShimmerLight,
            zariGoldContainer = ZariGoldContainerLight,
            onZariGoldContainer = OnZariGoldContainerLight,
            goldHairlineBorder = ZariGoldShimmerLight.copy(alpha = 0.45f),
            ecoAccent = EcoLeafLight,
            ecoContainer = EcoContainerLight,
            onEcoContainer = OnEcoContainerLight,
            editorialScrimTop = Color.Transparent,
            editorialScrimBottom = PrimaryTextLight.copy(alpha = 0.88f),
            hairlineBorder = BorderHairlineLight,
            strongBorder = BorderStrongLight,
            reducedMotion = reducedMotion
        )
    }

    CompositionLocalProvider(
        LocalAtelierTokens provides tokens,
        LocalContentColor provides colorScheme.onBackground
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = ZariShapes,
            content = content
        )
    }
}
