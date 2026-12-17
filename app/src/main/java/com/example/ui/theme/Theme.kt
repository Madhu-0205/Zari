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

private val StyleSaathiLightScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = PrimarySurfaceLight,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = EditorialVermilion,
    onSecondary = PrimarySurfaceLight,
    secondaryContainer = VermilionContainerLight,
    onSecondaryContainer = OnVermilionContainerLight,
    tertiary = PrimaryTextLight,
    onTertiary = PrimarySurfaceLight,
    tertiaryContainer = SecondarySurfaceLight,
    onTertiaryContainer = PrimaryTextLight,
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

private val StyleSaathiDarkScheme = darkColorScheme(
    primary = CobaltPrimaryAction,
    onPrimary = PrimarySurfaceLight,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = VermilionSoftDark,
    onSecondary = GalleryBackgroundDark,
    secondaryContainer = VermilionContainerDark,
    onSecondaryContainer = OnVermilionContainerDark,
    tertiary = PrimaryTextDark,
    onTertiary = GalleryBackgroundDark,
    tertiaryContainer = HighestSurfaceDark,
    onTertiaryContainer = PrimaryTextDark,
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

val StyleSaathiShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Immutable
data class AtelierTokens(
    val vermilionCampaign: Color,
    val vermilionContainer: Color,
    val onVermilionContainer: Color,
    val cobaltAccent: Color,
    val primaryAction: Color,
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
        editorialScrimTop = Color.Transparent,
        editorialScrimBottom = PrimaryTextLight.copy(alpha = 0.84f),
        hairlineBorder = BorderHairlineLight,
        strongBorder = BorderStrongLight,
        reducedMotion = false
    )
}

@Composable
fun StyleSaathiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.ENGLISH,
    reducedMotion: Boolean = false,
    compactWidth: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) StyleSaathiDarkScheme else StyleSaathiLightScheme
    val typography = styleSaathiTypography(language = language, compactScale = compactWidth)
    val tokens = if (darkTheme) {
        AtelierTokens(
            vermilionCampaign = VermilionSoftDark,
            vermilionContainer = VermilionContainerDark,
            onVermilionContainer = OnVermilionContainerDark,
            cobaltAccent = CobaltPrimaryDark,
            primaryAction = CobaltPrimaryAction,
            editorialScrimTop = Color.Transparent,
            editorialScrimBottom = GalleryBackgroundDark.copy(alpha = 0.92f),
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
            editorialScrimTop = Color.Transparent,
            editorialScrimBottom = PrimaryTextLight.copy(alpha = 0.86f),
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
            shapes = StyleSaathiShapes,
            content = content
        )
    }
}
