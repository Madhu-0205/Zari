package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
    val tokens = LocalAtelierTokens.current
    var expanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(14.dp)
            .testTag("studio_cost_estimator_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MARKETPLACE LOOK ESTIMATE",
                        style = EditorialEyebrowStyle,
                        color = tokens.vermilionCampaign
                    )
                    if (estimate.pieceEstimates.isNotEmpty()) {
                        EditorialTagPill(
                            text = estimate.tierLabel.uppercase(),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = tokens.cobaltAccent
                        )
                    }
                }
                Text(
                    text = if (estimate.pieceEstimates.isEmpty()) {
                        "Select pieces on the board to estimate look cost"
                    } else {
                        "${estimate.marketplaceMatchedCount}/${estimate.pieceEstimates.size} matched to live Indian catalog offers"
                    },
                    style = MaterialTheme.typography.bodySmall,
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
                    modifier = Modifier.testTag("studio_cost_total_value")
                )
                Text(
                    text = "${estimate.pieceEstimates.size} piece(s)",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (estimate.pieceEstimates.isNotEmpty()) {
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
                        text = "Itemized valuation",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("studio_cost_breakdown_toggle")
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
                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    estimate.pieceEstimates.forEach { piece ->
                        val matched = piece.matchedProduct
                        val isClickableProduct = matched != null &&
                            piece.source == CostEstimateSource.MARKETPLACE_MATCH
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .then(
                                    if (isClickableProduct) {
                                        Modifier
                                            .clickable { onOpenProduct(matched!!.id) }
                                            .testTag("studio_cost_piece_${piece.garment.id}")
                                    } else {
                                        Modifier.testTag("studio_cost_piece_${piece.garment.id}")
                                    }
                                )
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentVisualThumbnail(
                                garment = piece.garment,
                                modifier = Modifier.size(38.dp),
                                cornerRadius = 6.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = piece.garment.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = piece.matchLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (piece.source == CostEstimateSource.MARKETPLACE_MATCH) {
                                        tokens.cobaltAccent
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = formatInr(piece.estimatedInr),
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
