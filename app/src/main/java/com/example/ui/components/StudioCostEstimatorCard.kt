package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CostEstimateSource
import com.example.domain.OutfitEngine
import com.example.domain.OutfitProvenanceAndCostSummary
import com.example.domain.StudioOutfitCostEstimate
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.ProductPriceTextStyle
import com.example.ui.theme.TabularNumericStyle

@Composable
fun StudioOutfitCostEstimateCard(
    estimate: StudioOutfitCostEstimate,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = remember(estimate) {
        OutfitEngine.analyzeOutfitCostAndProvenance(estimate.pieceEstimates.map { it.garment })
    }
    OutfitCostAndProvenanceCard(
        summary = summary,
        onOpenProduct = onOpenProduct,
        cardTag = "studio_cost_estimator_card",
        totalValueTag = "studio_cost_total_value",
        toggleTag = "studio_cost_breakdown_toggle",
        pieceTagPrefix = "studio_cost_piece_",
        provenanceTag = "studio_provenance_summary",
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OutfitCostAndProvenanceCard(
    summary: OutfitProvenanceAndCostSummary,
    onOpenProduct: (String) -> Unit,
    cardTag: String = "outfit_preview_cost_provenance_card",
    totalValueTag: String = "outfit_preview_cost_total",
    toggleTag: String = "outfit_preview_cost_toggle",
    pieceTagPrefix: String = "outfit_preview_piece_",
    provenanceTag: String = "outfit_preview_provenance_summary",
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val estimate = summary.costEstimate
    var expanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
            .padding(16.dp)
            .testTag(cardTag),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: Total Look Valuation + Tier + Projected 10-Wear CPW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "COST & ARTISAN PROVENANCE",
                        style = EditorialEyebrowStyle,
                        color = tokens.vermilionCampaign
                    )
                }
                if (estimate.pieceEstimates.isNotEmpty()) {
                    EditorialTagPill(
                        text = estimate.tierLabel.uppercase(),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = tokens.cobaltAccent
                    )
                }
                Text(
                    text = if (estimate.pieceEstimates.isEmpty()) {
                        "Select pieces to unlock cost valuation & craft provenance"
                    } else {
                        "${estimate.marketplaceMatchedCount}/${estimate.pieceEstimates.size} matched to live catalog · Est. ${formatInr(summary.projectedCostPerWear10xInr)}/wear (10×)"
                    },
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatInr(estimate.totalEstimatedInr),
                    style = ProductPriceTextStyle.copy(fontSize = 22.sp, lineHeight = 26.sp)
                        .merge(TabularNumericStyle),
                    color = tokens.cobaltAccent,
                    modifier = Modifier.testTag(totalValueTag)
                )
                Text(
                    text = "${estimate.pieceEstimates.size} piece(s)",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Artisan Provenance Summary Box
        if (summary.pieceDetails.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                    .padding(12.dp)
                    .testTag(provenanceTag),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = null,
                            tint = tokens.zariGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = summary.provenanceHeadline,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    EditorialTagPill(
                        text = "ECO ${summary.averageEcoScore}/100",
                        containerColor = tokens.ecoContainer,
                        contentColor = tokens.onEcoContainer
                    )
                }

                // 3-Column Provenance Metrics Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProvenanceStatPill(
                        eyebrow = "ARTISAN SHARE",
                        value = "${summary.artisanSharePercent}%",
                        subtitle = "${summary.artisanPieceCount}/${summary.pieceDetails.size} craft",
                        accentColor = tokens.zariGold,
                        modifier = Modifier.weight(1f)
                    )
                    ProvenanceStatPill(
                        eyebrow = "INDIAN D2C",
                        value = "${summary.directToConsumerCount}",
                        subtitle = "traceable studios",
                        accentColor = tokens.cobaltAccent,
                        modifier = Modifier.weight(1f)
                    )
                    ProvenanceStatPill(
                        eyebrow = "ARCHIVE VALUE",
                        value = formatInr(summary.ownedValueInr),
                        subtitle = "piece baseline",
                        accentColor = tokens.ecoAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = summary.provenanceNarrative,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (summary.craftRegions.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        summary.craftRegions.forEach { region ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = tokens.zariGoldContainer.copy(alpha = 0.55f),
                                border = BorderStroke(0.5.dp, tokens.goldHairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = tokens.onZariGoldContainer,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = region,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.onZariGoldContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Expandable Piece-by-Piece Valuation & Craft Ledger
        if (summary.pieceDetails.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        tint = tokens.cobaltAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Itemized cost & craft breakdown",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag(toggleTag)
                ) {
                    Text(if (expanded) "Hide" else "Show breakdown")
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.KeyboardArrowUp else Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                    summary.pieceDetails.forEach { piece ->
                        val matched = piece.matchedProduct
                        val isClickableProduct = matched != null &&
                            piece.costSource == CostEstimateSource.MARKETPLACE_MATCH
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .then(
                                    if (isClickableProduct) {
                                        Modifier
                                            .clickable { onOpenProduct(matched.id) }
                                            .testTag("$pieceTagPrefix${piece.garment.id}")
                                    } else {
                                        Modifier.testTag("$pieceTagPrefix${piece.garment.id}")
                                    }
                                )
                                .padding(vertical = 5.dp, horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentVisualThumbnail(
                                garment = piece.garment,
                                modifier = Modifier.size(44.dp),
                                cornerRadius = 8.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = piece.garment.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${piece.craftOrigin} · ${piece.materialCraftLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = piece.costSourceBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (piece.costSource == CostEstimateSource.MARKETPLACE_MATCH) {
                                            tokens.cobaltAccent
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(tokens.ecoContainer, MaterialTheme.shapes.extraSmall)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (piece.isArtisanCraft) Icons.Outlined.AutoAwesome else Icons.Outlined.Eco,
                                                contentDescription = null,
                                                tint = tokens.onEcoContainer,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = piece.ecoBadgeText,
                                                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                                color = tokens.onEcoContainer
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = formatInr(piece.estimatedCostInr),
                                    style = MaterialTheme.typography.labelLarge.merge(TabularNumericStyle),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isClickableProduct) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = "Open marketplace listing",
                                        tint = tokens.cobaltAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProvenanceStatPill(
    eyebrow: String,
    value: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.small)
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = eyebrow,
            style = EditorialEyebrowStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.merge(TabularNumericStyle),
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
