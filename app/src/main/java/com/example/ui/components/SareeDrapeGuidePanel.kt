package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogData
import com.example.data.model.DrapeVisualDiagramType
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.SareeDrapeGuideData
import com.example.data.model.SareeDrapeStep
import com.example.data.model.SareeDrapeStyle
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SareeDrapeGuidePanel(
    wardrobeGarments: List<Garment>,
    onOpenGarmentDetail: (String) -> Unit,
    onOpenAddSaree: () -> Unit,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialStyleId: String? = null,
    onDesignMatchingBlouse: ((String) -> Unit)? = null
) {
    val tokens = LocalAtelierTokens.current
    val styles = SareeDrapeGuideData.styles
    var selectedStyleId by remember(initialStyleId) {
        mutableStateOf(
            styles.firstOrNull { it.id == initialStyleId }?.id ?: styles.first().id
        )
    }
    val selectedStyle = remember(selectedStyleId) {
        styles.firstOrNull { it.id == selectedStyleId } ?: styles.first()
    }

    var activeStepIndex by remember(selectedStyle.id) { mutableIntStateOf(0) }
    var showAllSteps by remember { mutableStateOf(false) }
    val completedSteps = remember(selectedStyle.id) { mutableStateMapOf<Int, Boolean>() }

    val safeStepIndex = activeStepIndex.coerceIn(0, (selectedStyle.steps.size - 1).coerceAtLeast(0))
    val currentStep = selectedStyle.steps[safeStepIndex]
    val completedCount = selectedStyle.steps.count { completedSteps[it.stepNumber] == true }

    val ownedSarees = remember(wardrobeGarments) {
        wardrobeGarments.filter { g ->
            val searchable = "${g.name} ${g.subcategory} ${g.fabric}".lowercase()
            val isExplicitSaree = listOf("saree", "sari", "nauvari", "atpoure", "patola", "kanjeevaram", "banarasi", "paithani", "jamdani", "garad", "kasavu")
                .any { kw -> searchable.contains(kw) }
            val isNonSareeGarment = listOf("kurta", "kurti", "shirt", "blazer", "bandhgala", "trouser", "pant", "loafer", "shoe", "jutti", "mojri")
                .any { kw -> searchable.contains(kw) }
            !g.archived && !isNonSareeGarment &&
                (isExplicitSaree || g.category.equals(GarmentCategory.SETS.label, ignoreCase = true))
        }
    }

    val matchedCatalogPieces = remember(selectedStyle.id) {
        val byId = CatalogData.products.associateBy { it.id }
        selectedStyle.matchedCatalogProductIds.mapNotNull { byId[it] }
    }

    LazyColumn(
        modifier = modifier.testTag("drape_guide_scroll"),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Masthead
        item(key = "drape_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                EditorialSectionHeader(
                    eyebrow = "HERITAGE DRAPE ATELIER",
                    title = "Regional Saree Draping Guide",
                    useCampaignAccent = true
                )
                Text(
                    text = "Visual step-by-step folding, pleating, and pinning blueprints for regional Indian saree traditions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Regional Style Selector Carousel
        item(key = "drape_style_selector") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.testTag("drape_style_selector_row")
            ) {
                items(styles, key = { it.id }) { style ->
                    val isSelected = style.id == selectedStyle.id
                    Surface(
                        onClick = {
                            selectedStyleId = style.id
                            activeStepIndex = 0
                        },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected) tokens.zariGoldContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 0.75.dp,
                            color = if (isSelected) tokens.zariGold else tokens.hairlineBorder
                        ),
                        modifier = Modifier
                            .width(194.dp)
                            .defaultMinSize(minHeight = 72.dp)
                            .testTag("drape_style_card_${style.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = style.illustrationRes),
                                contentDescription = "${style.name} illustration",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 44.dp, height = 58.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(0.75.dp, tokens.goldHairlineBorder, RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = style.sareeLength.substringBefore(" (").uppercase(),
                                    style = EditorialEyebrowStyle,
                                    color = if (isSelected) tokens.onZariGoldContainer else tokens.cobaltAccent
                                )
                                Text(
                                    text = style.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = style.regionLabel.substringBefore(" ·"),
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

        // Hero Regional Style Card with Custom 3:4 Illustration
        item(key = "drape_hero_showcase") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                    .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                    .padding(16.dp)
                    .testTag("drape_hero_showcase_card"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(168.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.medium)
                    ) {
                        Image(
                            painter = painterResource(id = selectedStyle.illustrationRes),
                            contentDescription = "${selectedStyle.name} full drape look",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.62f))
                                    )
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = selectedStyle.sareeLength,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = selectedStyle.regionLabel.uppercase(),
                            style = EditorialEyebrowStyle,
                            color = tokens.vermilionCampaign
                        )
                        Text(
                            text = selectedStyle.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = selectedStyle.heritageStory,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EditorialTagPill(
                                text = selectedStyle.difficulty,
                                containerColor = tokens.zariGoldContainer,
                                contentColor = tokens.onZariGoldContainer
                            )
                            EditorialTagPill(
                                text = selectedStyle.estimatedMinutes,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = tokens.cobaltAccent
                            )
                        }
                    }
                }

                // Quick Preparation Specs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Straighten, contentDescription = null, tint = tokens.cobaltAccent, modifier = Modifier.size(14.dp))
                            Text("SAREE LENGTH", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                        }
                        Text(selectedStyle.sareeLength, style = MaterialTheme.typography.labelLarge)
                    }
                    Column(modifier = Modifier.weight(1.25f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = tokens.zariGold, modifier = Modifier.size(14.dp))
                            Text("BASE UNDERGARMENT", style = EditorialEyebrowStyle, color = tokens.zariGold)
                        }
                        Text(selectedStyle.baseWear, style = MaterialTheme.typography.labelMedium)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedStyle.idealFabrics.forEach { fabric ->
                        EditorialTagPill(text = fabric)
                    }
                }

                if (onDesignMatchingBlouse != null) {
                    val targetWeaveId = when (selectedStyle.id) {
                        "drape_bengali" -> "weave_bengali_garad"
                        "drape_nauvari" -> "weave_paithani"
                        "drape_gujarati" -> "weave_patola"
                        else -> "weave_kanjeevaram"
                    }
                    OutlinedButton(
                        onClick = { onDesignMatchingBlouse(targetWeaveId) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                        border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("drape_design_blouse_btn")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Customize Matching Blouse with AI")
                    }
                }
            }
        }

        // Interactive Visual Step-by-Step Header & Mode Switch
        item(key = "drape_steps_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "STEP-BY-STEP BLUEPRINT",
                            style = EditorialEyebrowStyle,
                            color = tokens.cobaltAccent
                        )
                        Text(
                            text = "${selectedStyle.name} (${selectedStyle.steps.size} Steps · $completedCount done)",
                            style = MaterialTheme.typography.titleMedium.merge(TabularNumericStyle)
                        )
                    }
                    TextButton(
                        onClick = { showAllSteps = !showAllSteps },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("drape_view_mode_toggle")
                    ) {
                        Text(if (showAllSteps) "Guided Stepper" else "Show All Steps")
                    }
                }

                LinearProgressIndicator(
                    progress = {
                        if (showAllSteps) {
                            completedCount.toFloat() / selectedStyle.steps.size.coerceAtLeast(1).toFloat()
                        } else {
                            (safeStepIndex + 1).toFloat() / selectedStyle.steps.size.coerceAtLeast(1).toFloat()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = tokens.zariGold,
                    trackColor = tokens.hairlineBorder
                )

                if (!showAllSteps) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(selectedStyle.steps, key = { idx, s -> "${selectedStyle.id}_chip_${s.stepNumber}_$idx" }) { idx, step ->
                            val isCurrent = idx == safeStepIndex
                            val isDone = completedSteps[step.stepNumber] == true
                            EditorialSelectableChip(
                                label = if (isDone) "✓ Step ${step.stepNumber}" else "Step ${step.stepNumber}",
                                selected = isCurrent,
                                onClick = { activeStepIndex = idx },
                                modifier = Modifier.testTag("drape_step_chip_${step.stepNumber}")
                            )
                        }
                    }
                }
            }
        }

        if (!showAllSteps) {
            item(key = "drape_active_step_card") {
                val isDone = completedSteps[currentStep.stepNumber] == true
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DrapeStepVisualCard(
                        style = selectedStyle,
                        step = currentStep,
                        isCompleted = isDone,
                        onToggleComplete = {
                            completedSteps[currentStep.stepNumber] = !isDone
                        },
                        modifier = Modifier.testTag("drape_step_player_card")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (safeStepIndex > 0) activeStepIndex = safeStepIndex - 1 },
                            enabled = safeStepIndex > 0,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("drape_prev_step_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Previous")
                        }
                        Button(
                            onClick = {
                                completedSteps[currentStep.stepNumber] = true
                                if (safeStepIndex < selectedStyle.steps.lastIndex) {
                                    activeStepIndex = safeStepIndex + 1
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("drape_next_step_btn")
                        ) {
                            Text(
                                if (safeStepIndex < selectedStyle.steps.lastIndex) "Done · Next Step"
                                else "Complete Drape"
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        } else {
            items(selectedStyle.steps, key = { "${selectedStyle.id}_all_${it.stepNumber}" }) { step ->
                val isDone = completedSteps[step.stepNumber] == true
                DrapeStepVisualCard(
                    style = selectedStyle,
                    step = step,
                    isCompleted = isDone,
                    onToggleComplete = { completedSteps[step.stepNumber] = !isDone },
                    modifier = Modifier.testTag("drape_all_step_card_${step.stepNumber}")
                )
            }
        }

        // Owned Sarees & Suggested Heritage Drapes from Catalog
        item(key = "drape_wardrobe_sarees") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    eyebrow = "TRY WITH YOUR WARDROBE",
                    title = if (ownedSarees.isNotEmpty()) "Your Sarees & Drapes (${ownedSarees.size})" else "No Sarees Logged Yet"
                )
                if (ownedSarees.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ownedSarees, key = { "drape_own_${it.id}" }) { garment ->
                            Surface(
                                onClick = { onOpenGarmentDetail(garment.id) },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                                modifier = Modifier.width(180.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    GarmentVisualThumbnail(garment = garment, modifier = Modifier.size(46.dp), cornerRadius = 8.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = garment.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = garment.fabric.ifBlank { garment.category },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onOpenAddSaree,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("drape_add_saree_btn")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Saree / Heritage Drape to Wardrobe")
                    }
                }

                if (matchedCatalogPieces.isNotEmpty()) {
                    Text(
                        text = "ATELIER PAIRINGS FOR ${selectedStyle.name.uppercase()}",
                        style = EditorialEyebrowStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(matchedCatalogPieces, key = { "${selectedStyle.id}_cat_${it.id}" }) { product ->
                            val bestOffer = product.variants.firstOrNull()?.lowestPriceOffer
                            Surface(
                                onClick = { onOpenProduct(product.id) },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                                modifier = Modifier.width(200.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = product.imageRes),
                                        contentDescription = product.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = bestOffer?.let { formatInr(it.totalPayableInr) } ?: product.craftOrigin,
                                            style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                            color = tokens.cobaltAccent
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
}

@Composable
private fun DrapeStepVisualCard(
    style: SareeDrapeStyle,
    step: SareeDrapeStep,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val accentColor = Color(style.accentColorHex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(
                width = if (isCompleted) 1.25.dp else 0.75.dp,
                color = if (isCompleted) tokens.ecoAccent else tokens.goldHairlineBorder,
                shape = MaterialTheme.shapes.large
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (isCompleted) tokens.ecoContainer else tokens.zariGoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = step.stepNumber.toString(),
                        style = MaterialTheme.typography.labelLarge.merge(TabularNumericStyle).copy(fontWeight = FontWeight.Bold),
                        color = if (isCompleted) tokens.onEcoContainer else tokens.onZariGoldContainer
                    )
                }
                Column {
                    Text(
                        text = "STEP ${step.stepNumber} OF ${style.steps.size}",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Surface(
                onClick = onToggleComplete,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = if (isCompleted) "Step completed" else "Mark step completed",
                        tint = if (isCompleted) tokens.ecoAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Visual Drape Schematic Canvas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.medium)
                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SareeStepVisualDiagram(
                diagramType = step.diagramType,
                accentColor = accentColor,
                zariGold = tokens.zariGold,
                cobaltColor = tokens.cobaltAccent,
                modifier = Modifier.size(width = 104.dp, height = 132.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, tint = tokens.zariGold, modifier = Modifier.size(15.dp))
                    Text("VISUAL CUE", style = EditorialEyebrowStyle, color = tokens.zariGold)
                }
                Text(
                    text = step.visualCue,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(thickness = 0.5.dp, color = tokens.hairlineBorder)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Outlined.PushPin, contentDescription = null, tint = tokens.cobaltAccent, modifier = Modifier.size(14.dp))
                    Text("FOLD & PIN TIP", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                }
                Text(
                    text = step.pinOrFoldTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = step.instruction,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SareeStepVisualDiagram(
    diagramType: DrapeVisualDiagramType,
    accentColor: Color,
    zariGold: Color,
    cobaltColor: Color,
    modifier: Modifier = Modifier
) {
    val outlineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val dashStroke = Stroke(
        width = 2.4f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
    )

    Canvas(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(Color.White.copy(alpha = 0.55f))
            .border(0.5.dp, outlineColor.copy(alpha = 0.3f), MaterialTheme.shapes.small)
    ) {
        val w = size.width
        val h = size.height

        // 1. Minimalist couture torso/skirt wireframe guide
        val centerX = w * 0.5f
        val shoulderY = h * 0.19f
        val waistY = h * 0.42f
        val hipY = h * 0.53f
        val ankleY = h * 0.89f

        // Head circle
        drawCircle(
            color = outlineColor,
            radius = w * 0.085f,
            center = Offset(centerX, h * 0.095f),
            style = Stroke(width = 2f)
        )
        // Torso & skirt frame
        val bodyPath = Path().apply {
            moveTo(w * 0.30f, shoulderY)
            lineTo(w * 0.70f, shoulderY)
            lineTo(w * 0.62f, waistY)
            lineTo(w * 0.68f, hipY)
            lineTo(w * 0.68f, ankleY)
            lineTo(w * 0.32f, ankleY)
            lineTo(w * 0.32f, hipY)
            lineTo(w * 0.38f, waistY)
            close()
        }
        drawPath(bodyPath, color = outlineColor, style = Stroke(width = 2f, join = StrokeJoin.Round))

        // Waistline reference
        drawLine(
            color = outlineColor.copy(alpha = 0.45f),
            start = Offset(w * 0.36f, waistY),
            end = Offset(w * 0.64f, waistY),
            strokeWidth = 1.8f
        )

        // 2. Step-specific visual saree fold / drape schematic
        when (diagramType) {
            DrapeVisualDiagramType.WRAP_BASE -> {
                // Counter-clockwise waist wrap arc + ankle hem line
                drawArc(
                    color = accentColor,
                    startAngle = 15f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(w * 0.28f, waistY - h * 0.05f),
                    size = Size(w * 0.44f, h * 0.12f),
                    style = Stroke(width = 4.2f, cap = StrokeCap.Round)
                )
                drawLine(
                    color = zariGold,
                    start = Offset(w * 0.32f, ankleY - 4f),
                    end = Offset(w * 0.68f, ankleY - 4f),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round
                )
                // Tuck point at right waist
                drawCircle(color = cobaltColor, radius = 6f, center = Offset(w * 0.38f, waistY))
            }

            DrapeVisualDiagramType.CENTER_PLEATS -> {
                // Crisp vertical accordion pleats at center front
                for (i in -2..2) {
                    val x = centerX + i * (w * 0.042f)
                    drawLine(
                        color = if (i % 2 == 0) accentColor else zariGold,
                        start = Offset(x, waistY),
                        end = Offset(x, ankleY - 4f),
                        strokeWidth = 3.2f,
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(color = cobaltColor, radius = 6f, center = Offset(centerX, waistY))
            }

            DrapeVisualDiagramType.BOX_PLEATS -> {
                // Broad flat Bengali architectural pleats
                val boxXs = listOf(w * 0.36f, w * 0.45f, w * 0.55f, w * 0.64f)
                boxXs.forEachIndexed { idx, x ->
                    drawLine(
                        color = if (idx == 0 || idx == boxXs.lastIndex) accentColor else zariGold,
                        start = Offset(x, waistY + 2f),
                        end = Offset(x, ankleY - 4f),
                        strokeWidth = 4.2f,
                        cap = StrokeCap.Round
                    )
                }
                drawLine(
                    color = accentColor,
                    start = Offset(w * 0.33f, ankleY - 6f),
                    end = Offset(w * 0.67f, ankleY - 6f),
                    strokeWidth = 5.5f
                )
            }

            DrapeVisualDiagramType.KACHCHA_TUCK -> {
                // Divided Nauvari leg contours + front-to-back center curve
                drawLine(
                    color = accentColor,
                    start = Offset(centerX, h * 0.56f),
                    end = Offset(centerX, ankleY - 6f),
                    strokeWidth = 3.8f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = zariGold,
                    start = Offset(w * 0.36f, waistY),
                    end = Offset(centerX - 4f, ankleY - 8f),
                    strokeWidth = 3.5f
                )
                drawLine(
                    color = zariGold,
                    start = Offset(w * 0.64f, waistY),
                    end = Offset(centerX + 4f, ankleY - 8f),
                    strokeWidth = 3.5f
                )
                // Back tuck loop indicator
                drawPath(
                    Path().apply {
                        moveTo(centerX, ankleY - 12f)
                        quadraticTo(w * 0.78f, h * 0.70f, w * 0.63f, waistY)
                    },
                    color = cobaltColor,
                    style = dashStroke
                )
                drawCircle(color = cobaltColor, radius = 6f, center = Offset(w * 0.63f, waistY))
            }

            DrapeVisualDiagramType.PALLU_PLEATS -> {
                // Diagonal rise from right waist to left shoulder
                val palluPath = Path().apply {
                    moveTo(w * 0.38f, waistY)
                    lineTo(w * 0.64f, shoulderY)
                    lineTo(w * 0.72f, h * 0.64f)
                }
                drawPath(palluPath, color = accentColor, style = Stroke(width = 4.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawLine(
                    color = zariGold,
                    start = Offset(w * 0.42f, waistY + 4f),
                    end = Offset(w * 0.67f, shoulderY + 3f),
                    strokeWidth = 3f
                )
                drawCircle(color = cobaltColor, radius = 6.5f, center = Offset(w * 0.64f, shoulderY))
            }

            DrapeVisualDiagramType.SEEDHA_PALLU -> {
                // Back-to-front Gujarati pallu sweeping over right shoulder to left hip
                drawLine(
                    color = accentColor,
                    start = Offset(w * 0.34f, shoulderY),
                    end = Offset(w * 0.63f, waistY),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round
                )
                val fanPath = Path().apply {
                    moveTo(w * 0.34f, shoulderY)
                    lineTo(w * 0.25f, h * 0.56f)
                    lineTo(w * 0.56f, waistY + 6f)
                    close()
                }
                drawPath(fanPath, color = zariGold.copy(alpha = 0.28f))
                drawPath(fanPath, color = zariGold, style = Stroke(width = 2.8f, join = StrokeJoin.Round))
                drawCircle(color = cobaltColor, radius = 6.5f, center = Offset(w * 0.34f, shoulderY))
            }

            DrapeVisualDiagramType.ATPORE_SHOULDER_KEY -> {
                // Twin-shoulder Bengali Atpoure drape + key ring accent on right shoulder
                drawLine(
                    color = accentColor,
                    start = Offset(w * 0.38f, waistY),
                    end = Offset(w * 0.64f, shoulderY),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
                val keyLoop = Path().apply {
                    moveTo(w * 0.64f, shoulderY)
                    quadraticTo(w * 0.80f, h * 0.36f, w * 0.35f, shoulderY)
                }
                drawPath(keyLoop, color = accentColor, style = dashStroke)
                // Brass key ring highlight on right shoulder
                drawCircle(color = zariGold, radius = 7.5f, center = Offset(w * 0.34f, shoulderY + h * 0.05f), style = Stroke(width = 3.2f))
                drawCircle(color = cobaltColor, radius = 4f, center = Offset(w * 0.35f, shoulderY))
            }

            DrapeVisualDiagramType.PIN_FINISH -> {
                // Completed balanced silhouette with golden pin accents
                drawLine(
                    color = accentColor,
                    start = Offset(w * 0.38f, waistY),
                    end = Offset(w * 0.64f, shoulderY),
                    strokeWidth = 4.4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accentColor,
                    start = Offset(centerX, waistY),
                    end = Offset(centerX, ankleY - 4f),
                    strokeWidth = 4f
                )
                drawLine(
                    color = zariGold,
                    start = Offset(w * 0.32f, ankleY - 4f),
                    end = Offset(w * 0.68f, ankleY - 4f),
                    strokeWidth = 4.4f
                )
                // Pin indicators
                drawCircle(color = cobaltColor, radius = 5.5f, center = Offset(w * 0.64f, shoulderY))
                drawCircle(color = cobaltColor, radius = 5.5f, center = Offset(centerX, waistY))
            }
        }
    }
}
