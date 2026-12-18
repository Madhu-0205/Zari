package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.SustainabilityRating
import com.example.domain.SustainabilityTier
import com.example.domain.WardrobeEcoProfile
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

@Composable
fun sustainabilityColorsFor(tier: SustainabilityTier): Triple<Color, Color, Color> {
    val tokens = LocalAtelierTokens.current
    return when (tier) {
        SustainabilityTier.GOLD_ARTISAN -> Triple(tokens.ecoContainer, tokens.ecoAccent, tokens.onEcoContainer)
        SustainabilityTier.CONSCIOUS_CRAFT -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            tokens.cobaltAccent,
            MaterialTheme.colorScheme.onPrimaryContainer
        )
        SustainabilityTier.MINDFUL_BLEND -> Triple(
            MaterialTheme.colorScheme.surfaceContainer,
            tokens.strongBorder,
            MaterialTheme.colorScheme.onSurface
        )
        SustainabilityTier.CONVENTIONAL -> Triple(
            MaterialTheme.colorScheme.surfaceContainerLow,
            tokens.hairlineBorder,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SustainabilityBadgePill(
    rating: SustainabilityRating,
    compact: Boolean = false,
    overlaySurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    val (rawContainer, borderColor, contentColor) = sustainabilityColorsFor(rating.tier)
    val container = if (overlaySurface) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    } else {
        rawContainer
    }
    val textColor = if (overlaySurface) {
        when (rating.tier) {
            SustainabilityTier.GOLD_ARTISAN -> LocalAtelierTokens.current.ecoAccent
            SustainabilityTier.CONSCIOUS_CRAFT -> LocalAtelierTokens.current.cobaltAccent
            else -> MaterialTheme.colorScheme.onSurface
        }
    } else {
        contentColor
    }
    val badgeIcon = when (rating.tier) {
        SustainabilityTier.GOLD_ARTISAN -> Icons.Outlined.Eco
        SustainabilityTier.CONSCIOUS_CRAFT -> Icons.Outlined.Spa
        SustainabilityTier.MINDFUL_BLEND -> Icons.Outlined.Recycling
        SustainabilityTier.CONVENTIONAL -> Icons.Outlined.Verified
    }
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = container,
        border = BorderStroke(0.5.dp, borderColor),
        modifier = modifier.semantics {
            contentDescription = "${rating.tier.headline}, eco score ${rating.score} out of 100"
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = badgeIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
            Text(
                text = if (compact) rating.compactPillText else rating.pillText,
                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                color = textColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SustainabilityScorecard(
    rating: SustainabilityRating,
    eyebrow: String = "SUSTAINABILITY AUDIT",
    title: String = rating.tier.headline,
    testTagPrefix: String = "sustainability",
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val (containerTint, accentColor, _) = sustainabilityColorsFor(rating.tier)
    val barColor = when (rating.tier) {
        SustainabilityTier.GOLD_ARTISAN -> tokens.ecoAccent
        SustainabilityTier.CONSCIOUS_CRAFT -> tokens.cobaltAccent
        SustainabilityTier.MINDFUL_BLEND -> tokens.strongBorder
        SustainabilityTier.CONVENTIONAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(16.dp)
            .testTag("${testTagPrefix}_sustainability_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = eyebrow.uppercase(),
                    style = EditorialEyebrowStyle,
                    color = barColor
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${rating.score}/100",
                    style = MaterialTheme.typography.headlineSmall.merge(TabularNumericStyle),
                    color = barColor,
                    modifier = Modifier.testTag("${testTagPrefix}_eco_score_value")
                )
                SustainabilityBadgePill(
                    rating = rating,
                    modifier = Modifier.testTag("${testTagPrefix}_eco_badge_pill")
                )
            }
        }

        // Progress Meter Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(containerTint)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((rating.score / 100f).coerceIn(0.05f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
        }

        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

        // Pillar Breakdown
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rating.pillars.forEach { pillar ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = pillar.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${pillar.earnedPoints}/${pillar.maxPoints}",
                            style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                            color = barColor
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pillar.ratio.coerceAtLeast(0.04f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(3.dp))
                                .background(accentColor)
                        )
                    }
                    Text(
                        text = pillar.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (rating.highlights.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rating.highlights.forEach { item ->
                    EditorialTagPill(
                        text = item,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Text(
            text = rating.improvementTip,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun WardrobeEcoSummaryCard(
    profile: WardrobeEcoProfile,
    onTopGarmentClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(16.dp)
            .testTag("analytics_eco_summary"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "ARCHIVE ECO INDEX",
                    style = EditorialEyebrowStyle,
                    color = tokens.ecoAccent
                )
                Text(
                    text = profile.overallTier.headline,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "${profile.averageEcoScore}/100",
                style = MaterialTheme.typography.headlineMedium.merge(TabularNumericStyle),
                color = tokens.ecoAccent,
                modifier = Modifier.testTag("analytics_eco_average_score")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(tokens.ecoContainer, MaterialTheme.shapes.medium)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("ECO CERTIFIED", style = EditorialEyebrowStyle, color = tokens.onEcoContainer)
                Text(
                    text = "${profile.ecoRatedCount} of ${profile.totalEvaluated}",
                    style = MaterialTheme.typography.titleMedium.merge(TabularNumericStyle),
                    color = tokens.onEcoContainer
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("NATURAL FIBERS", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "${profile.naturalFiberPercent}% of closet",
                    style = MaterialTheme.typography.titleMedium.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        val topEco = profile.topEcoGarment
        if (topEco != null) {
            Surface(
                onClick = { onTopGarmentClick?.invoke(topEco.id) },
                enabled = onTopGarmentClick != null,
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.75.dp, tokens.hairlineBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Highest Eco Piece: ${topEco.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = tokens.ecoAccent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
