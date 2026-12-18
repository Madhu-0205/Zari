package com.example.ui.components

import android.content.Intent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.BlouseAiDesignRecommendation
import com.example.data.model.BlouseAtelierSelection
import com.example.data.model.BlouseCustomizerCatalog
import com.example.data.model.BlouseCutStyle
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.ui.BlouseAiUiState
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

private val blouseOccasionOptions = listOf(
    "Wedding & Muhurtham",
    "Festive & Puja",
    "Sangeet & Reception",
    "Daytime Heritage"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlouseCustomizerPanel(
    wardrobeGarments: List<Garment>,
    aiState: BlouseAiUiState,
    onRequestAiMatch: (
        weave: com.example.data.model.RegionalSareeWeave,
        occasion: String,
        userRequest: String,
        ownedSareeName: String?,
        onApply: (BlouseAiDesignRecommendation) -> Unit
    ) -> Unit,
    onResetAiState: () -> Unit,
    onSaveBlouseToWardrobe: (
        selection: BlouseAtelierSelection,
        aiTitle: String?,
        aiCareTip: String?
    ) -> Unit,
    onOpenDrapeGuide: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
    initialWeaveId: String? = null
) {
    val context = LocalContext.current
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    val initialSelection = remember(initialWeaveId) {
        BlouseCustomizerCatalog.defaultSelectionForWeave(
            initialWeaveId ?: BlouseCustomizerCatalog.sareeWeaves.first().id
        )
    }

    var selectedWeave by remember(initialWeaveId) { mutableStateOf(initialSelection.weave) }
    var selectedFabric by remember(initialWeaveId) { mutableStateOf(initialSelection.fabric) }
    var selectedColor by remember(initialWeaveId) { mutableStateOf(initialSelection.color) }
    var selectedEmbroidery by remember(initialWeaveId) { mutableStateOf(initialSelection.embroidery) }
    var selectedBorder by remember(initialWeaveId) { mutableStateOf(initialSelection.border) }
    var selectedCut by remember(initialWeaveId) { mutableStateOf(initialSelection.cut) }

    var selectedOccasion by remember { mutableStateOf(blouseOccasionOptions.first()) }
    var customAiPrompt by remember { mutableStateOf("") }
    var selectedOwnedSaree by remember { mutableStateOf<Garment?>(null) }

    val ownedSarees = remember(wardrobeGarments) {
        wardrobeGarments.filter { g ->
            val searchable = "${g.name} ${g.subcategory} ${g.fabric}".lowercase()
            val isExplicitSaree = listOf(
                "saree", "sari", "nauvari", "atpoure", "patola",
                "kanjeevaram", "banarasi", "paithani", "jamdani", "garad", "kasavu"
            ).any { kw -> searchable.contains(kw) }
            val isNonSareeGarment = listOf(
                "kurta", "kurti", "shirt", "blazer", "bandhgala",
                "trouser", "pant", "loafer", "shoe", "jutti", "mojri", "blouse"
            ).any { kw -> searchable.contains(kw) }
            !g.archived && !isNonSareeGarment &&
                (isExplicitSaree || g.category.equals(GarmentCategory.SETS.label, ignoreCase = true))
        }
    }

    val currentSelection = remember(
        selectedWeave, selectedFabric, selectedColor, selectedEmbroidery, selectedBorder, selectedCut
    ) {
        BlouseAtelierSelection(
            weave = selectedWeave,
            fabric = selectedFabric,
            color = selectedColor,
            embroidery = selectedEmbroidery,
            border = selectedBorder,
            cut = selectedCut
        )
    }

    val activeRecommendation = (aiState as? BlouseAiUiState.Success)?.recommendation
        ?.takeIf { it.weaveId == selectedWeave.id }

    fun applyAiRecommendation(rec: BlouseAiDesignRecommendation) {
        selectedFabric = rec.resolveFabric()
        selectedColor = rec.resolveColor()
        selectedEmbroidery = rec.resolveEmbroidery()
        selectedBorder = rec.resolveBorder()
        selectedCut = rec.resolveCut()
    }

    fun selectWeaveAndSyncDefaults(weave: com.example.data.model.RegionalSareeWeave) {
        val nextDefaults = BlouseCustomizerCatalog.defaultSelectionForWeave(weave.id)
        selectedWeave = nextDefaults.weave
        selectedFabric = nextDefaults.fabric
        selectedColor = nextDefaults.color
        selectedEmbroidery = nextDefaults.embroidery
        selectedBorder = nextDefaults.border
        selectedCut = nextDefaults.cut
        onResetAiState()
    }

    LazyColumn(
        modifier = modifier.testTag("blouse_customizer_scroll"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        item(key = "blouse_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EditorialSectionHeader(
                    eyebrow = "AI BLOUSE & HANDLOOM ATELIER",
                    title = "Bespoke Blouse Customizer",
                    useCampaignAccent = true
                )
                Text(
                    text = "Pair regional Indian saree weaves with handloom borders, embroidery crafts, and Gemini AI tailoring counsel.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Owned Wardrobe Sarees Quick Sync (when user has sarees logged)
        if (ownedSarees.isNotEmpty()) {
            item(key = "blouse_owned_sarees") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "MATCH AN OWNED SAREE FROM WARDROBE",
                        style = EditorialEyebrowStyle,
                        color = tokens.zariGold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("blouse_owned_saree_row")
                    ) {
                        items(ownedSarees, key = { it.id }) { saree ->
                            val active = selectedOwnedSaree?.id == saree.id
                            EditorialSelectableChip(
                                label = saree.name,
                                selected = active,
                                onClick = {
                                    selectedOwnedSaree = if (active) null else saree
                                    val inferredWeave = BlouseCustomizerCatalog.matchWeaveForGarment(saree)
                                    selectWeaveAndSyncDefaults(inferredWeave)
                                },
                                modifier = Modifier.testTag("blouse_owned_saree_chip_${saree.id}")
                            )
                        }
                    }
                }
            }
        }

        // Step 1: Regional Saree Weave Selector
        item(key = "blouse_weave_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1. REGIONAL SAREE WEAVE",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = "${BlouseCustomizerCatalog.sareeWeaves.size} Heritage Looms",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("blouse_weave_selector_row")
                ) {
                    items(BlouseCustomizerCatalog.sareeWeaves, key = { it.id }) { weave ->
                        val isSelected = weave.id == selectedWeave.id
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedOwnedSaree = null
                                selectWeaveAndSyncDefaults(weave)
                            },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) tokens.zariGoldContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) tokens.zariGold else tokens.hairlineBorder
                            ),
                            modifier = Modifier
                                .width(204.dp)
                                .defaultMinSize(minHeight = 76.dp)
                                .testTag("blouse_weave_card_${weave.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = weave.imageRes),
                                    contentDescription = "${weave.name} saree weave",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 46.dp, height = 58.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(0.75.dp, tokens.goldHairlineBorder, RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = weave.stateCluster.uppercase(),
                                        style = EditorialEyebrowStyle,
                                        color = if (isSelected) tokens.onZariGoldContainer else tokens.cobaltAccent,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = weave.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = weave.region,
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

        // Live Interactive Bespoke Preview Canvas
        item(key = "blouse_live_preview") {
            BlouseAtelierPreviewCard(
                selection = currentSelection,
                aiDesignTitle = activeRecommendation?.designTitle
            )
        }

        // AI-Powered Stylist Match Card (Firebase AI Logic / Gemini)
        item(key = "blouse_ai_matcher") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp)
                    .testTag("blouse_ai_card"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "ZARI AI MASTER TAILOR",
                            style = EditorialEyebrowStyle,
                            color = tokens.vermilionCampaign
                        )
                        Text(
                            text = "Let AI match fabric, embroidery & handloom border",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = tokens.zariGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(blouseOccasionOptions, key = { it }) { occ ->
                        EditorialSelectableChip(
                            label = occ,
                            selected = selectedOccasion == occ,
                            onClick = { selectedOccasion = occ },
                            modifier = Modifier.testTag("blouse_ai_occasion_${occ.lowercase().replace(" ", "_").replace("&", "")}")
                        )
                    }
                }

                OutlinedTextField(
                    value = customAiPrompt,
                    onValueChange = { customAiPrompt = it },
                    label = { Text("Optional styling note (e.g. contrast emerald for humid outdoor pheras)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = tokens.zariGold,
                        unfocusedBorderColor = tokens.hairlineBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blouse_ai_prompt_input")
                )

                val isGenerating = aiState is BlouseAiUiState.Generating
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRequestAiMatch(
                            selectedWeave,
                            selectedOccasion,
                            customAiPrompt.trim(),
                            selectedOwnedSaree?.name
                        ) { recommendation ->
                            applyAiRecommendation(recommendation)
                        }
                    },
                    enabled = !isGenerating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("blouse_ai_generate_btn")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Consulting Zari AI Loom Master...")
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Match Fabric & Borders with Zari AI")
                    }
                }

                when (aiState) {
                    is BlouseAiUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.vermilionContainer, MaterialTheme.shapes.medium)
                                .border(0.75.dp, tokens.vermilionCampaign.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                                .padding(12.dp)
                                .testTag("blouse_ai_error_card"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = tokens.onVermilionContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.onVermilionContainer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onRequestAiMatch(
                                        selectedWeave,
                                        selectedOccasion,
                                        customAiPrompt.trim(),
                                        selectedOwnedSaree?.name
                                    ) { recommendation ->
                                        applyAiRecommendation(recommendation)
                                    }
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("blouse_ai_retry_btn")
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Zari AI Match")
                            }
                        }
                    }

                    is BlouseAiUiState.Success -> {
                        val rec = aiState.recommendation
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium)
                                .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.medium)
                                .padding(12.dp)
                                .testTag("blouse_ai_result_card"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "AI ATELIER CURATION",
                                    style = EditorialEyebrowStyle,
                                    color = tokens.zariGold
                                )
                                EditorialTagPill(
                                    text = "${(rec.harmonyConfidence * 100).toInt()}% HARMONY",
                                    containerColor = tokens.ecoContainer,
                                    contentColor = tokens.onEcoContainer
                                )
                            }
                            Text(
                                text = rec.designTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = rec.craftRationale,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                            Text(
                                text = "Border Placement: ${rec.borderPlacementTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Drape & Styling: ${rec.stylingNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Lining & Care: ${rec.tailoringCareTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.cobaltAccent
                            )
                        }
                    }

                    else -> Unit
                }
            }
        }

        // Step 2: Blouse Base Fabric
        item(key = "blouse_fabric_selector") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("2. BLOUSE BASE FABRIC", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                    Text(
                        text = formatInr(selectedFabric.baseCostInr),
                        style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                        color = tokens.zariGold
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BlouseCustomizerCatalog.fabrics, key = { it.id }) { fabric ->
                        val isIdeal = fabric.id in selectedWeave.idealFabricIds
                        val isSelected = fabric.id == selectedFabric.id
                        Surface(
                            onClick = { selectedFabric = fabric },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) tokens.cobaltAccent else tokens.hairlineBorder
                            ),
                            modifier = Modifier
                                .width(178.dp)
                                .defaultMinSize(minHeight = 64.dp)
                                .testTag("blouse_fabric_chip_${fabric.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isIdeal) "IDEAL LOOM" else "HANDLOOM",
                                        style = EditorialEyebrowStyle,
                                        color = if (isIdeal) tokens.ecoAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = formatInr(fabric.baseCostInr),
                                        style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                        color = tokens.cobaltAccent
                                    )
                                }
                                Text(
                                    text = fabric.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = fabric.weaveOrigin,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "${selectedFabric.name}: ${selectedFabric.breathabilityNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Step 3: Dye Color Swatch Deck
        item(key = "blouse_color_selector") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3. SILK DYE PALETTE", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                    Text(
                        text = "${selectedColor.name} · ${selectedColor.toneLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(BlouseCustomizerCatalog.colorSwatches, key = { it.id }) { swatch ->
                        val isSelected = swatch.id == selectedColor.id
                        val isRecommended = swatch.id in selectedWeave.recommendedColorIds
                        Surface(
                            onClick = { selectedColor = swatch },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) tokens.zariGoldContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) tokens.zariGold else tokens.hairlineBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 56.dp)
                                .testTag("blouse_color_swatch_${swatch.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(swatch.hex))
                                        .border(1.dp, tokens.strongBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        val checkTint = if (swatch.hex == 0xFFF3ECE0L || swatch.hex == 0xFFC8A24CL) {
                                            Color(0xFF1A191E)
                                        } else Color.White
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Selected shade",
                                            tint = checkTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = swatch.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    if (isRecommended) {
                                        Text(
                                            text = "Recommended",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tokens.ecoAccent,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Step 4: Handloom Border Options
        item(key = "blouse_border_selector") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("4. HANDLOOM BORDER OPTIONS", style = EditorialEyebrowStyle, color = tokens.zariGold)
                    Text(
                        text = "+${formatInr(selectedBorder.addOnCostInr)}",
                        style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                        color = tokens.zariGold
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(BlouseCustomizerCatalog.borderOptions, key = { it.id }) { borderOpt ->
                        val isWeaveMatch = borderOpt.id in selectedWeave.idealBorderIds
                        val isSelected = borderOpt.id == selectedBorder.id
                        Surface(
                            onClick = { selectedBorder = borderOpt },
                            shape = MaterialTheme.shapes.medium,
                            color = if (isSelected) tokens.zariGoldContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 0.75.dp,
                                color = if (isSelected) tokens.zariGold else tokens.hairlineBorder
                            ),
                            modifier = Modifier
                                .width(206.dp)
                                .defaultMinSize(minHeight = 82.dp)
                                .testTag("blouse_border_chip_${borderOpt.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isWeaveMatch) "WEAVE PAIR" else borderOpt.loomCluster.uppercase(),
                                        style = EditorialEyebrowStyle,
                                        color = if (isWeaveMatch) tokens.ecoAccent else tokens.cobaltAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(borderOpt.borderToneHex))
                                            .border(0.75.dp, tokens.hairlineBorder, CircleShape)
                                    )
                                }
                                Text(
                                    text = borderOpt.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = borderOpt.borderDetail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Step 5: Regional Embroidery Craft
        item(key = "blouse_embroidery_selector") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("5. EMBROIDERY CRAFT", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                    Text(
                        text = if (selectedEmbroidery.addOnCostInr == 0L) "Included" else "+${formatInr(selectedEmbroidery.addOnCostInr)}",
                        style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                        color = tokens.zariGold
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BlouseCustomizerCatalog.embroideryOptions.forEach { emb ->
                        val isRecommended = emb.id in selectedWeave.idealEmbroideryIds
                        val chipLabel = if (isRecommended) "${emb.name} ★" else emb.name
                        EditorialSelectableChip(
                            label = chipLabel,
                            selected = emb.id == selectedEmbroidery.id,
                            onClick = { selectedEmbroidery = emb },
                            modifier = Modifier.testTag("blouse_embroidery_chip_${emb.id}")
                        )
                    }
                }
                Text(
                    text = "${selectedEmbroidery.craftRegion}: ${selectedEmbroidery.motifSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Step 6: Neckline & Sleeve Cut
        item(key = "blouse_cut_selector") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("6. NECKLINE & SLEEVE SILHOUETTE", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BlouseCutStyle.entries.forEach { cut ->
                        EditorialSelectableChip(
                            label = cut.label,
                            selected = cut == selectedCut,
                            onClick = { selectedCut = cut },
                            modifier = Modifier.testTag("blouse_cut_chip_${cut.id}")
                        )
                    }
                }
                Text(
                    text = "${selectedCut.sleeveLabel} · ${selectedCut.backNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tailor Action Deck
        item(key = "blouse_actions_deck") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("BESPOKE TAILORING ESTIMATE", style = EditorialEyebrowStyle, color = tokens.zariGold)
                        Text(
                            text = "${formatInr(currentSelection.estimatedCostInr)} · ${currentSelection.estimatedArtisanDays} artisan days",
                            style = MaterialTheme.typography.titleMedium.merge(TabularNumericStyle),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (onOpenDrapeGuide != null && selectedWeave.linkedDrapeStyleId != null) {
                        TextButton(
                            onClick = { onOpenDrapeGuide(selectedWeave.linkedDrapeStyleId!!) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("blouse_open_drape_btn")
                        ) {
                            Text("Drape Guide")
                        }
                    }
                }

                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSaveBlouseToWardrobe(
                            currentSelection,
                            activeRecommendation?.designTitle,
                            activeRecommendation?.tailoringCareTip
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("blouse_save_wardrobe_btn"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Bespoke Blouse to Wardrobe")
                }

                OutlinedButton(
                    onClick = {
                        val spec = BlouseCustomizerCatalog.buildTailorSpecShareText(
                            selection = currentSelection,
                            aiDesignTitle = activeRecommendation?.designTitle,
                            aiCraftNote = activeRecommendation?.craftRationale
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, spec)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Zari Tailor Spec"))
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("blouse_share_spec_btn"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Tailor Spec Sheet")
                }
            }
        }
    }
}
