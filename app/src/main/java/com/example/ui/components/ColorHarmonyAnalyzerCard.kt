package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ColorHarmonyResult
import com.example.data.model.Garment
import com.example.data.model.IndianSkinToneProfile
import com.example.data.model.SeasonalColorPalette
import com.example.ui.ColorHarmonyUiState
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorHarmonyAnalyzerCard(
    topGarment: Garment?,
    bottomGarment: Garment?,
    harmonyState: ColorHarmonyUiState,
    onAnalyze: (IndianSkinToneProfile, SeasonalColorPalette) -> Unit,
    onPickTop: () -> Unit,
    onPickBottom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    var selectedSkinTone by remember { mutableStateOf(IndianSkinToneProfile.WHEATISH_NEUTRAL) }
    var selectedSeason by remember { mutableStateOf(SeasonalColorPalette.FESTIVE_JEWEL) }

    val hasPair = topGarment != null && bottomGarment != null
    val isAnalyzing = harmonyState is ColorHarmonyUiState.Analyzing
    val currentPairKey = remember(topGarment?.id, bottomGarment?.id, selectedSkinTone, selectedSeason) {
        if (topGarment != null && bottomGarment != null) {
            "${topGarment.id}|${bottomGarment.id}|${selectedSkinTone.id}|${selectedSeason.id}"
        } else {
            ""
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
            .padding(16.dp)
            .testTag("studio_color_harmony_card"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.color_harmony_eyebrow),
                    style = EditorialEyebrowStyle,
                    color = tokens.vermilionCampaign
                )
                Text(
                    text = stringResource(R.string.color_harmony_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(0.5.dp, tokens.goldHairlineBorder),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = stringResource(R.string.color_harmony_eyebrow),
                        tint = tokens.cobaltAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Top x Bottom Swatch Bridge Preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(0.5.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PairSwatchPill(
                label = "TOP",
                garment = topGarment,
                onClick = onPickTop,
                testTag = "harmony_pick_top_slot",
                modifier = Modifier.weight(1f)
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val bridgeBrush = if (topGarment != null && bottomGarment != null) {
                    Brush.horizontalGradient(listOf(Color(topGarment.colorHex), Color(bottomGarment.colorHex)))
                } else {
                    Brush.horizontalGradient(listOf(tokens.hairlineBorder, tokens.hairlineBorder))
                }
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(bridgeBrush)
                )
                Icon(
                    imageVector = Icons.Outlined.SwapHoriz,
                    contentDescription = stringResource(R.string.color_harmony_swap_cd),
                    tint = tokens.zariGold,
                    modifier = Modifier.size(16.dp)
                )
            }
            PairSwatchPill(
                label = "BOTTOM",
                garment = bottomGarment,
                onClick = onPickBottom,
                testTag = "harmony_pick_bottom_slot",
                modifier = Modifier.weight(1f)
            )
        }

        if (!hasPair) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.color_harmony_need_pair),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (topGarment == null) {
                    TextButton(
                        onClick = onPickTop,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(stringResource(R.string.color_harmony_pick_top))
                    }
                } else if (bottomGarment == null) {
                    TextButton(
                        onClick = onPickBottom,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(stringResource(R.string.color_harmony_pick_bottom))
                    }
                }
            }
        }

        // Indian Skin Tone Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "INDIAN SKIN TONE & UNDERTONE",
                style = EditorialEyebrowStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("harmony_skin_tone_row")
            ) {
                items(IndianSkinToneProfile.entries, key = { it.id }) { tone ->
                    val selected = tone == selectedSkinTone
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSkinTone = tone
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.75.dp,
                            color = if (selected) tokens.cobaltAccent else tokens.hairlineBorder
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                contentDescription = "${tone.displayLabel}, ${tone.undertoneDescription}"
                            }
                            .testTag("harmony_skin_tone_${tone.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(tone.swatchHex))
                                    .border(
                                        width = if (selected) 1.5.dp else 0.75.dp,
                                        color = if (selected) tokens.zariGold else Color.Black.copy(alpha = 0.18f),
                                        shape = CircleShape
                                    )
                            )
                            Text(
                                text = tone.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Text(
                text = "${selectedSkinTone.displayLabel} · ${selectedSkinTone.undertoneDescription}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Seasonal Color Palette Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "SEASONAL PALETTE",
                style = EditorialEyebrowStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("harmony_season_row")
            ) {
                items(SeasonalColorPalette.entries, key = { it.id }) { season ->
                    val selected = season == selectedSeason
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedSeason = season
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.75.dp,
                            color = if (selected) tokens.cobaltAccent else tokens.hairlineBorder
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                contentDescription = "${season.displayLabel}, ${season.moodSummary}"
                            }
                            .testTag("harmony_season_${season.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                season.swatchHexes.take(3).forEach { hex ->
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(0.4.dp, Color.Black.copy(alpha = 0.14f), CircleShape)
                                    )
                                }
                            }
                            Text(
                                text = season.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Text(
                text = "${selectedSeason.displayLabel} · ${selectedSeason.moodSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Primary Analyze Action Button
        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onAnalyze(selectedSkinTone, selectedSeason)
            },
            enabled = hasPair && !isAnalyzing,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("harmony_analyze_btn")
        ) {
            if (isAnalyzing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text("Analyzing…")
            } else {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (harmonyState is ColorHarmonyUiState.Success) {
                        stringResource(R.string.color_harmony_reanalyze)
                    } else {
                        stringResource(R.string.color_harmony_analyze)
                    }
                )
            }
        }

        // State Panels
        AnimatedVisibility(
            visible = isAnalyzing,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = tokens.zariGold
                )
                Text(
                    text = stringResource(R.string.color_harmony_analyzing),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (harmonyState) {
            is ColorHarmonyUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(tokens.vermilionContainer.copy(alpha = 0.55f))
                        .border(0.75.dp, tokens.vermilionCampaign.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                        .padding(12.dp)
                        .testTag("harmony_error_card"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Color harmony error",
                            tint = tokens.vermilionCampaign,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = harmonyState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.onVermilionContainer
                        )
                    }
                    OutlinedButton(
                        onClick = { onAnalyze(selectedSkinTone, selectedSeason) },
                        enabled = hasPair,
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.vermilionCampaign),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("harmony_retry_btn")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.color_harmony_retry))
                    }
                }
            }

            is ColorHarmonyUiState.Success -> {
                ColorHarmonyResultSection(
                    result = harmonyState.result,
                    isStale = currentPairKey.isNotEmpty() && harmonyState.pairKey != currentPairKey
                )
            }

            ColorHarmonyUiState.Idle, ColorHarmonyUiState.Analyzing -> Unit
        }
    }
}

@Composable
private fun PairSwatchPill(
    label: String,
    garment: Garment?,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.5.dp, tokens.hairlineBorder),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (garment != null) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(garment.colorHex))
                        .border(0.75.dp, tokens.goldHairlineBorder, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(0.75.dp, tokens.hairlineBorder, CircleShape)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.cobaltAccent,
                    maxLines = 1
                )
                Text(
                    text = garment?.color ?: "Select",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (garment != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorHarmonyResultSection(
    result: ColorHarmonyResult,
    isStale: Boolean
) {
    val tokens = LocalAtelierTokens.current
    val animatedProgress by animateFloatAsState(
        targetValue = (result.harmonyScore / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "harmony_score_progress"
    )
    val accentColor = when {
        result.harmonyScore >= 85 -> tokens.cobaltAccent
        result.harmonyScore >= 70 -> tokens.zariGold
        else -> tokens.vermilionCampaign
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.medium)
            .padding(14.dp)
            .testTag("harmony_result_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isStale) {
            EditorialTagPill(
                text = stringResource(R.string.color_harmony_stale_hint),
                containerColor = tokens.vermilionContainer,
                contentColor = tokens.onVermilionContainer
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.14f),
                        modifier = Modifier.testTag("harmony_verdict_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Verified,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = result.verdict.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = accentColor
                            )
                        }
                    }
                    EditorialTagPill(
                        text = result.bestMetalFinish,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Best for ${result.occasionFit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${result.harmonyScore}%",
                style = MaterialTheme.typography.headlineSmall.merge(TabularNumericStyle),
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                modifier = Modifier.testTag("harmony_score_badge")
            )
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = accentColor,
            trackColor = tokens.hairlineBorder
        )

        HorizontalDivider(thickness = 0.5.dp, color = tokens.hairlineBorder)

        HarmonyInsightRow("TOP × BOTTOM BALANCE", result.topToBottomAnalysis)
        HarmonyInsightRow("SKIN TONE GLOW", result.skinToneHarmony)
        HarmonyInsightRow("SEASONAL LIGHT FIT", result.seasonalAlignment)
        HarmonyInsightRow("ACCENT BRIDGE", result.bridgeAccentTip)

        if (result.recommendedSwapColors.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "FLATTERING ALTERNATIVE SHADES",
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    result.recommendedSwapColors.forEach { shade ->
                        EditorialTagPill(
                            text = shade,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = tokens.cobaltAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HarmonyInsightRow(eyebrow: String, body: String) {
    val tokens = LocalAtelierTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = eyebrow,
            style = EditorialEyebrowStyle,
            color = tokens.vermilionCampaign
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
