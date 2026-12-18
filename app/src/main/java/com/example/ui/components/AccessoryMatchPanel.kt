package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Garment
import com.example.domain.AccessoryMatchRecommendation
import com.example.domain.AccessorySlotType
import com.example.domain.OutfitAccessoryPairingPlan
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

enum class AccessoryFilterOption(val label: String, val slotType: AccessorySlotType?) {
    ALL("All Trio", null),
    JHUMKAS("Jhumkas", AccessorySlotType.JHUMKAS),
    POTLI("Potli Bags", AccessorySlotType.POTLI),
    MOJRIS("Mojris", AccessorySlotType.MOJRIS)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccessoryMatchPanel(
    plans: List<OutfitAccessoryPairingPlan>,
    isStudioContext: Boolean,
    onApplyOwnedToBoard: (Garment, AccessorySlotType) -> Unit,
    onOpenOutfitInStudio: (OutfitAccessoryPairingPlan) -> Unit,
    onOpenAddGarmentForCategory: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onEmptyAddGarment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    var selectedPlanId by remember(plans) {
        mutableStateOf(plans.firstOrNull()?.outfitId)
    }
    var selectedFilter by remember { mutableStateOf(AccessoryFilterOption.ALL) }

    val activePlan = remember(plans, selectedPlanId) {
        plans.firstOrNull { it.outfitId == selectedPlanId } ?: plans.firstOrNull()
    }

    if (activePlan == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            EditorialEmptyState(
                eyebrow = "ACCESSORY ATELIER",
                title = "Add an outfit piece to match Jhumkas, Potli & Mojris",
                subtitle = "Log a saree, kurta, dress, or tailored set first so Zari can curate complementary gold jhumkas, zardozi potlis, and hand-embroidered mojris.",
                primaryLabel = "Add First Garment",
                onPrimaryClick = onEmptyAddGarment
            )
        }
        return
    }

    val visibleRecommendations = remember(activePlan, selectedFilter) {
        val filterSlot = selectedFilter.slotType
        if (filterSlot == null) activePlan.allRecommendations
        else activePlan.allRecommendations.filter { it.slotType == filterSlot }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("accessory_match_list"),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "acc_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    eyebrow = "INDIAN ACCENT PAIRING",
                    title = "Jhumkas, Potli Bags & Mojris",
                    useCampaignAccent = true
                )
                Text(
                    text = "Matched to your outfit's weave, metal warmth, and celebration palette.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("accessory_outfit_selector_row")
                ) {
                    items(plans, key = { it.outfitId }) { plan ->
                        val isSelected = plan.outfitId == activePlan.outfitId
                        Surface(
                            onClick = { selectedPlanId = plan.outfitId },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) tokens.zariGoldContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) tokens.zariGold else tokens.hairlineBorder
                            ),
                            modifier = Modifier
                                .width(206.dp)
                                .defaultMinSize(minHeight = 68.dp)
                                .testTag("accessory_target_${plan.outfitId}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val thumb = plan.baseGarments.firstOrNull()
                                if (thumb != null) {
                                    GarmentVisualThumbnail(
                                        garment = thumb,
                                        modifier = Modifier.size(46.dp),
                                        cornerRadius = 8.dp
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${plan.wearStyleLabel.uppercase()} · ${plan.harmonyScore}%",
                                        style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                                        color = if (isSelected) tokens.onZariGoldContainer else tokens.zariGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = plan.outfitTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelected) tokens.onZariGoldContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = plan.occasion,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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

        item(key = "acc_active_look_summary") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp)
                    .testTag("accessory_active_outfit_card"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "STYLING ACCESSORIES FOR",
                            style = EditorialEyebrowStyle,
                            color = tokens.cobaltAccent
                        )
                        Text(
                            text = activePlan.outfitTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    EditorialTagPill(
                        text = "${activePlan.harmonyScore}% HARMONY",
                        containerColor = tokens.zariGoldContainer,
                        contentColor = tokens.onZariGoldContainer
                    )
                }

                if (activePlan.baseGarments.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activePlan.baseGarments.take(4).forEach { g ->
                            EditorialTagPill(
                                text = "${g.name} (${g.color})",
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!isStudioContext) {
                    OutlinedButton(
                        onClick = { onOpenOutfitInStudio(activePlan) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("accessory_match_open_studio_btn"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open This Outfit in Style Studio")
                    }
                }
            }
        }

        item(key = "acc_slot_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("accessory_slot_filter_row")
            ) {
                items(AccessoryFilterOption.entries, key = { it.name }) { option ->
                    EditorialSelectableChip(
                        label = option.label,
                        selected = selectedFilter == option,
                        onClick = { selectedFilter = option },
                        modifier = Modifier.testTag("accessory_filter_${option.name.lowercase()}")
                    )
                }
            }
        }

        items(visibleRecommendations, key = { "${activePlan.outfitId}_${it.slotType.name}" }) { rec ->
            AccessoryMatchSuggestionCard(
                recommendation = rec,
                isStudioContext = isStudioContext,
                onApplyOwned = { garment -> onApplyOwnedToBoard(garment, rec.slotType) },
                onAddMissing = { onOpenAddGarmentForCategory(rec.slotType.targetCategory.label) },
                onShopProduct = { onOpenProduct(rec.catalogProduct.id) }
            )
        }
    }
}

@Composable
private fun AccessoryMatchSuggestionCard(
    recommendation: AccessoryMatchRecommendation,
    isStudioContext: Boolean,
    onApplyOwned: (Garment) -> Unit,
    onAddMissing: () -> Unit,
    onShopProduct: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val owned = recommendation.ownedGarment
    val catalog = recommendation.catalogProduct
    val lowestPrice = remember(catalog) {
        catalog.variants.mapNotNull { it.lowestPriceOffer?.totalPayableInr }.minOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(14.dp)
            .testTag("accessory_card_${recommendation.slotType.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = tokens.zariGold
                )
                Text(
                    text = "${recommendation.slotType.eyebrow} · ${recommendation.slotType.label.uppercase()}",
                    style = EditorialEyebrowStyle,
                    color = tokens.zariGold
                )
            }
            EditorialTagPill(
                text = "MATCH ${recommendation.compatibilityScore}%",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = tokens.cobaltAccent
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Image(
                painter = painterResource(id = catalog.imageRes),
                contentDescription = recommendation.recommendedTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .border(0.75.dp, tokens.hairlineBorder, RoundedCornerShape(10.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = recommendation.recommendedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = recommendation.finishBadge,
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.cobaltAccent
                )
                Text(
                    text = recommendation.craftReason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = tokens.hairlineBorder)

        if (owned != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), MaterialTheme.shapes.medium)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "In closet",
                    tint = tokens.cobaltAccent,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "READY IN YOUR WARDROBE",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = "${owned.name} · ${owned.color}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (owned != null) {
                Button(
                    onClick = { onApplyOwned(owned) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("accessory_apply_${recommendation.slotType.name.lowercase()}"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (isStudioContext) "Pair on Board" else "Style in Studio", maxLines = 1)
                }
            } else {
                OutlinedButton(
                    onClick = onAddMissing,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("accessory_add_${recommendation.slotType.name.lowercase()}"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log Yours", maxLines = 1)
                }
            }

            Button(
                onClick = onShopProduct,
                colors = if (owned != null) {
                    ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold)
                } else {
                    ButtonDefaults.buttonColors()
                },
                border = if (owned != null) BorderStroke(0.75.dp, tokens.goldHairlineBorder) else null,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("accessory_shop_${recommendation.slotType.name.lowercase()}"),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (lowestPrice != null) "Shop ${formatInr(lowestPrice)}" else "Shop Craft",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
