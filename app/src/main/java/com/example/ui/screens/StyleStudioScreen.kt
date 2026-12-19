package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.OutfitSource
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.WearStyleCategory
import com.example.domain.AccessorySlotType
import com.example.domain.OutfitEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.AccessoryMatchPanel
import com.example.ui.components.BlouseCustomizerPanel
import com.example.ui.components.ColorHarmonyAnalyzerCard
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialBottomSheet
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.InteractiveCollageCanvas
import com.example.ui.components.OutfitCompositionStrip
import com.example.ui.components.SavedOutfitBoardCard
import com.example.ui.components.StudioBoardBackdrop
import com.example.ui.components.StudioCanvasTransform
import com.example.ui.components.StudioOutfitCostEstimateCard
import com.example.ui.components.defaultStudioTransform
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class StudioSlot(val label: String, val acceptedCategories: Set<String>) {
    TOP_OR_KURTA("Top / Kurta / Set", setOf(GarmentCategory.TOPS.label, GarmentCategory.ETHNIC.label, GarmentCategory.SETS.label)),
    LAYER("Outer Layer", setOf(GarmentCategory.OUTERWEAR.label, GarmentCategory.ETHNIC.label)),
    BOTTOM("Trousers / Bottom", setOf(GarmentCategory.BOTTOMS.label)),
    FOOTWEAR("Footwear", setOf(GarmentCategory.FOOTWEAR.label)),
    ACCESSORY("Watch & Bag", setOf(GarmentCategory.ACCESSORIES.label))
}

private enum class StudioViewMode { COLLAGE, STRIP, ACCESSORIES, BLOUSE }

private val studioOccasionPresets = listOf(
    "Festive & Puja",
    "Wedding & Sangeet",
    "Office & Interview",
    "Indo-Western",
    "Weekend Casual"
)

private fun targetSlotForGarment(
    garment: Garment,
    currentSelections: Map<StudioSlot, Garment>
): StudioSlot = when (garment.category) {
    GarmentCategory.BOTTOMS.label -> StudioSlot.BOTTOM
    GarmentCategory.OUTERWEAR.label -> StudioSlot.LAYER
    GarmentCategory.FOOTWEAR.label -> StudioSlot.FOOTWEAR
    GarmentCategory.ACCESSORIES.label -> StudioSlot.ACCESSORY
    GarmentCategory.ETHNIC.label -> {
        val top = currentSelections[StudioSlot.TOP_OR_KURTA]
        if (top != null && top.id != garment.id && garment.subcategory.contains("dupatta", true)) {
            StudioSlot.LAYER
        } else {
            StudioSlot.TOP_OR_KURTA
        }
    }
    else -> StudioSlot.TOP_OR_KURTA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleStudioScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenProduct: (String) -> Unit = {},
    onOpenAddGarment: (String?) -> Unit = {},
    onOpenOutfitPreview: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val outfitsUi by viewModel.outfitsState.collectAsStateWithLifecycle()
    val savedAccessoryPlans by viewModel.accessoryPairingPlans.collectAsStateWithLifecycle()
    val blouseAiState by viewModel.blouseAiState.collectAsStateWithLifecycle()
    val colorHarmonyState by viewModel.colorHarmonyState.collectAsStateWithLifecycle()
    val draftIds by viewModel.studioDraftIds.collectAsStateWithLifecycle()
    val draftTitle by viewModel.studioDraftTitle.collectAsStateWithLifecycle()
    val draftOccasion by viewModel.studioDraftOccasion.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()
    var localAccessoryBanner by remember { mutableStateOf<String?>(null) }

    val activeGarments = remember(garmentsUi) {
        ((garmentsUi as? UiState.Success)?.data.orEmpty()).filter { !it.archived }
    }
    val savedBoards = remember(outfitsUi) {
        ((outfitsUi as? UiState.Success)?.data.orEmpty())
            .sortedByDescending { OutfitSource.fromWire(it.source) == OutfitSource.STYLE_STUDIO }
    }

    val slotOrder = remember {
        mutableStateListOf(
            StudioSlot.TOP_OR_KURTA,
            StudioSlot.LAYER,
            StudioSlot.BOTTOM,
            StudioSlot.FOOTWEAR,
            StudioSlot.ACCESSORY
        )
    }
    val slotSelections = remember { mutableStateMapOf<StudioSlot, Garment>() }
    val pieceTransforms = remember { mutableStateMapOf<String, StudioCanvasTransform>() }

    var viewMode by remember { mutableStateOf(StudioViewMode.COLLAGE) }
    var backdrop by remember { mutableStateOf(StudioBoardBackdrop.ATELIER_PAPER) }
    var selectedCanvasGarmentId by remember { mutableStateOf<String?>(null) }
    var trayStyleFilter by remember { mutableStateOf<WearStyleCategory?>(null) }
    var remixCounter by remember { mutableIntStateOf(0) }

    var lookTitle by remember { mutableStateOf("Atelier Layered Edit") }
    var lookOccasion by remember { mutableStateOf("Festive & Puja") }
    var styleNote by remember { mutableStateOf("Layered proportions with balanced color weight.") }
    var activePickerSlot by remember { mutableStateOf<StudioSlot?>(null) }

    fun assignGarmentToSlot(slot: StudioSlot, garment: Garment) {
        val otherSlots = slotSelections.entries
            .filter { it.key != slot && it.value.id == garment.id }
            .map { it.key }
        otherSlots.forEach { slotSelections.remove(it) }
        slotSelections[slot] = garment
        if (garment.id !in pieceTransforms) {
            pieceTransforms[garment.id] = defaultStudioTransform(slot.name)
        }
        selectedCanvasGarmentId = garment.id
    }

    fun applyOutfitPiecesToBoard(
        garmentsToPlace: List<Garment>,
        title: String? = null,
        occasion: String? = null
    ) {
        slotSelections.clear()
        garmentsToPlace.forEach { g ->
            val slot = when (g.category) {
                GarmentCategory.BOTTOMS.label -> StudioSlot.BOTTOM
                GarmentCategory.OUTERWEAR.label -> StudioSlot.LAYER
                GarmentCategory.FOOTWEAR.label -> StudioSlot.FOOTWEAR
                GarmentCategory.ACCESSORIES.label -> StudioSlot.ACCESSORY
                else -> if (slotSelections[StudioSlot.TOP_OR_KURTA] == null) StudioSlot.TOP_OR_KURTA else StudioSlot.LAYER
            }
            assignGarmentToSlot(slot, g)
        }
        if (!title.isNullOrBlank()) lookTitle = title
        if (!occasion.isNullOrBlank()) lookOccasion = occasion
        selectedCanvasGarmentId = garmentsToPlace.firstOrNull()?.id
    }

    LaunchedEffect(draftIds, activeGarments) {
        if (draftIds.isNotEmpty() && activeGarments.isNotEmpty()) {
            val resolved = draftIds.mapNotNull { id -> activeGarments.firstOrNull { it.id == id } }
            applyOutfitPiecesToBoard(resolved, draftTitle, draftOccasion)
            viewModel.clearStudioDraft()
        } else if (slotSelections.isEmpty() && activeGarments.isNotEmpty()) {
            val topDefault = activeGarments.firstOrNull {
                !it.inLaundry && it.category in StudioSlot.TOP_OR_KURTA.acceptedCategories
            }
            val layerDefault = activeGarments.firstOrNull {
                !it.inLaundry && it.id != topDefault?.id && it.category == GarmentCategory.OUTERWEAR.label
            } ?: activeGarments.firstOrNull {
                !it.inLaundry && it.id != topDefault?.id && it.category in StudioSlot.LAYER.acceptedCategories
            }
            val bottomDefault = activeGarments.firstOrNull {
                !it.inLaundry && it.id != topDefault?.id && it.category in StudioSlot.BOTTOM.acceptedCategories
            }
            val footwearDefault = activeGarments.firstOrNull {
                !it.inLaundry && it.category in StudioSlot.FOOTWEAR.acceptedCategories
            }
            listOfNotNull(
                topDefault?.let { StudioSlot.TOP_OR_KURTA to it },
                layerDefault?.let { StudioSlot.LAYER to it },
                bottomDefault?.let { StudioSlot.BOTTOM to it },
                footwearDefault?.let { StudioSlot.FOOTWEAR to it }
            ).forEach { (slot, garment) -> assignGarmentToSlot(slot, garment) }
        }
    }

    val canvasPieces = slotOrder.mapNotNull { slot -> slotSelections[slot]?.let { slot.name to it } }
    val selectedList = canvasPieces.map { it.second }
    val selectedIdsSet = selectedList.map { it.id }.toSet()
    val harmonyScore = remember(selectedList) { OutfitEngine.calculateColorHarmonyScore(selectedList) }
    val costEstimate = remember(selectedList) { OutfitEngine.estimateOutfitMarketplaceCost(selectedList) }
    val hasLaundryWarning = selectedList.any { it.inLaundry }

    val trayGarments = remember(activeGarments, trayStyleFilter) {
        val cleanFirst = activeGarments.sortedBy { it.inLaundry }
        if (trayStyleFilter == null) cleanFirst
        else cleanFirst.filter { it.wearStyleCategory() == trayStyleFilter }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = "COLLAGE & MIX STUDIO",
                title = "Style Studio",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("Zari Outfit Board: $lookTitle ($lookOccasion)")
                                appendLine("Estimated Marketplace Value: ${formatInr(costEstimate.totalEstimatedInr)}")
                                selectedList.forEach { appendLine("• ${it.name} — ${it.color} (${it.fabric})") }
                                appendLine("Notes: $styleNote")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Outfit Board"))
                        },
                        enabled = selectedList.isNotEmpty(),
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share outfit board")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .testTag("studio_workspace_tabs"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "tab_collage") {
                            EditorialSelectableChip(
                                label = "Collage",
                                selected = viewMode == StudioViewMode.COLLAGE,
                                onClick = { viewMode = StudioViewMode.COLLAGE },
                                modifier = Modifier.testTag("studio_mode_collage")
                            )
                        }
                        item(key = "tab_strip") {
                            EditorialSelectableChip(
                                label = "Strip",
                                selected = viewMode == StudioViewMode.STRIP,
                                onClick = { viewMode = StudioViewMode.STRIP },
                                modifier = Modifier.testTag("studio_mode_strip")
                            )
                        }
                        item(key = "tab_accessories") {
                            EditorialSelectableChip(
                                label = "Accessory Match",
                                selected = viewMode == StudioViewMode.ACCESSORIES,
                                onClick = { viewMode = StudioViewMode.ACCESSORIES },
                                modifier = Modifier.testTag("studio_mode_accessories")
                            )
                        }
                        item(key = "tab_blouse") {
                            EditorialSelectableChip(
                                label = "Blouse Craft",
                                selected = viewMode == StudioViewMode.BLOUSE,
                                onClick = { viewMode = StudioViewMode.BLOUSE },
                                modifier = Modifier.testTag("studio_mode_blouse")
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                }
            }

            if (viewMode == StudioViewMode.ACCESSORIES) {
                val activeStudioPlan = remember(selectedList, activeGarments, lookTitle, lookOccasion) {
                    if (selectedList.isEmpty()) null
                    else OutfitEngine.recommendAccessoriesForOutfit(
                        outfitId = "active_studio_board",
                        outfitTitle = "Current Board: $lookTitle",
                        occasion = lookOccasion,
                        baseGarments = selectedList,
                        wardrobe = activeGarments
                    )
                }
                val combinedPlans = remember(activeStudioPlan, savedAccessoryPlans) {
                    listOfNotNull(activeStudioPlan) + savedAccessoryPlans.filter { it.outfitId != "active_studio_board" }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("studio_accessory_match_tab"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AccessoryMatchPanel(
                        plans = combinedPlans,
                        isStudioContext = true,
                        onApplyOwnedToBoard = { garment, slotType ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val targetSlot = if (slotType == AccessorySlotType.MOJRIS) StudioSlot.FOOTWEAR else StudioSlot.ACCESSORY
                            assignGarmentToSlot(targetSlot, garment)
                            localAccessoryBanner = "Paired ${garment.name} onto your Studio board."
                            viewMode = StudioViewMode.COLLAGE
                        },
                        onOpenOutfitInStudio = { plan ->
                            pieceTransforms.clear()
                            applyOutfitPiecesToBoard(plan.baseGarments, plan.outfitTitle, plan.occasion)
                            viewMode = StudioViewMode.COLLAGE
                        },
                        onOpenAddGarmentForCategory = { cat -> onOpenAddGarment(cat) },
                        onOpenProduct = onOpenProduct,
                        onEmptyAddGarment = { onOpenAddGarment(null) },
                        modifier = Modifier
                            .widthIn(max = 820.dp)
                            .fillMaxSize()
                    )
                }
            } else if (viewMode == StudioViewMode.BLOUSE) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("studio_blouse_craft_tab"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val activeBanner = localAccessoryBanner ?: banner
                    if (activeBanner != null) {
                        EditorialBannerCard(
                            message = activeBanner,
                            onDismiss = {
                                localAccessoryBanner = null
                                viewModel.clearBanner()
                            },
                            modifier = Modifier
                                .widthIn(max = 820.dp)
                                .padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                    BlouseCustomizerPanel(
                        wardrobeGarments = activeGarments,
                        aiState = blouseAiState,
                        onRequestAiMatch = { weave, occasion, userReq, ownedName, onApply ->
                            viewModel.generateAiBlouseMatch(
                                weave = weave,
                                occasion = occasion,
                                userRequest = userReq,
                                ownedSareeName = ownedName,
                                onRecommendationReady = onApply
                            )
                        },
                        onResetAiState = viewModel::resetBlouseAiState,
                        onSaveBlouseToWardrobe = { selection, aiTitle, aiCareTip ->
                            viewModel.saveCustomBlouseToWardrobe(
                                selection = selection,
                                aiTitle = aiTitle,
                                aiCareTip = aiCareTip
                            )
                        },
                        modifier = Modifier
                            .widthIn(max = 820.dp)
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 820.dp)
                        .fillMaxWidth()
                        .testTag("studio_scroll_list"),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    val activeBanner = localAccessoryBanner ?: banner
                    if (activeBanner != null) {
                        item(key = "studio_banner") {
                            EditorialBannerCard(
                                message = activeBanner,
                                onDismiss = {
                                    localAccessoryBanner = null
                                    viewModel.clearBanner()
                                }
                            )
                        }
                    }

                item(key = "studio_canvas") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("ATELIER MOODBOARD", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    EditorialTagPill(
                                        text = "HARMONY $harmonyScore%",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = tokens.cobaltAccent
                                    )
                                    if (costEstimate.totalEstimatedInr > 0L) {
                                        EditorialTagPill(
                                            text = "EST. ${formatInr(costEstimate.totalEstimatedInr)}",
                                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    selectedList.take(4).forEach { g ->
                                        Box(
                                            modifier = Modifier
                                                .size(11.dp)
                                                .clip(CircleShape)
                                                .background(Color(g.colorHex))
                                                .border(0.5.dp, tokens.hairlineBorder, CircleShape)
                                        )
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        remixCounter += 1
                                        val remixed = OutfitEngine.remixStudioSelection(
                                            garments = activeGarments,
                                            currentIds = selectedIdsSet,
                                            preferredStyle = trayStyleFilter,
                                            seedStep = remixCounter
                                        )
                                        if (remixed.isNotEmpty()) {
                                            pieceTransforms.clear()
                                            applyOutfitPiecesToBoard(
                                                garmentsToPlace = remixed,
                                                title = "${trayStyleFilter?.label ?: "Curated"} Remix #$remixCounter"
                                            )
                                        }
                                    },
                                    enabled = activeGarments.any { !it.inLaundry },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("studio_remix_btn"),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Remix")
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { harmonyScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = tokens.cobaltAccent,
                            trackColor = tokens.hairlineBorder
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { viewMode = StudioViewMode.ACCESSORIES },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("studio_quick_accessories_btn")
                            ) {
                                Text("Match Jhumkas, Potli & Mojris", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (selectedList.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            viewModel.openOutfitPreview(
                                                SavedOutfit(
                                                    id = "studio_preview_draft",
                                                    title = lookTitle.trim().ifBlank { "Curated Outfit Board" },
                                                    occasion = lookOccasion.trim().ifBlank { "Everyday" },
                                                    garmentIds = selectedList.map { it.id },
                                                    explanation = "Color harmony score $harmonyScore% composed in Style Studio.",
                                                    styleNotes = styleNote,
                                                    source = OutfitSource.STYLE_STUDIO.wireValue
                                                )
                                            )
                                            onOpenOutfitPreview()
                                        },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("studio_open_preview_btn")
                                    ) {
                                        Text("Preview", maxLines = 1)
                                    }
                                }
                                if (viewMode == StudioViewMode.COLLAGE && selectedList.isNotEmpty()) {
                                    TextButton(
                                        onClick = {
                                            slotOrder.forEach { slot ->
                                                val g = slotSelections[slot] ?: return@forEach
                                                pieceTransforms[g.id] = defaultStudioTransform(slot.name)
                                            }
                                        },
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("studio_reset_layout_btn")
                                    ) {
                                        Icon(Icons.Outlined.GridView, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Snap Grid", maxLines = 1)
                                    }
                                }
                            }
                        }

                        if (viewMode == StudioViewMode.COLLAGE) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(StudioBoardBackdrop.entries, key = { it.id }) { option ->
                                    EditorialSelectableChip(
                                        label = option.label,
                                        selected = backdrop == option,
                                        onClick = { backdrop = option },
                                        modifier = Modifier.testTag("studio_backdrop_${option.id}")
                                    )
                                }
                            }

                            InteractiveCollageCanvas(
                                pieces = canvasPieces,
                                transforms = pieceTransforms,
                                selectedGarmentId = selectedCanvasGarmentId,
                                backdrop = backdrop,
                                onSelectPiece = { g -> selectedCanvasGarmentId = g.id },
                                onMovePiece = { gid, nextX, nextY ->
                                    val prev = pieceTransforms[gid] ?: defaultStudioTransform("OTHER")
                                    pieceTransforms[gid] = prev.copy(xFrac = nextX, yFrac = nextY)
                                },
                                onScalePiece = { gid, delta ->
                                    val prev = pieceTransforms[gid] ?: defaultStudioTransform("OTHER")
                                    pieceTransforms[gid] = prev.copy(scale = (prev.scale + delta).coerceIn(0.75f, 1.35f))
                                },
                                onTiltPiece = { gid, deltaDeg ->
                                    val prev = pieceTransforms[gid] ?: defaultStudioTransform("OTHER")
                                    pieceTransforms[gid] = prev.copy(rotationDeg = (prev.rotationDeg + deltaDeg).coerceIn(-20f, 20f))
                                },
                                onBringToFront = { gid ->
                                    val maxZ = (pieceTransforms.values.maxOfOrNull { it.zOrder } ?: 1) + 1
                                    val prev = pieceTransforms[gid] ?: defaultStudioTransform("OTHER")
                                    pieceTransforms[gid] = prev.copy(zOrder = maxZ)
                                },
                                onSwapPiece = { g ->
                                    val slot = slotOrder.firstOrNull { slotSelections[it]?.id == g.id }
                                    if (slot != null) activePickerSlot = slot
                                },
                                onRemovePiece = { g ->
                                    val slot = slotOrder.firstOrNull { slotSelections[it]?.id == g.id }
                                    if (slot != null) slotSelections.remove(slot)
                                    pieceTransforms.remove(g.id)
                                    if (selectedCanvasGarmentId == g.id) {
                                        selectedCanvasGarmentId = slotOrder.firstNotNullOfOrNull { slotSelections[it]?.id }
                                    }
                                }
                            )
                        } else {
                            if (selectedList.isEmpty()) {
                                Text(
                                    "Tap any garment in the archive tray below to compose your outfit strip.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                OutfitCompositionStrip(
                                    garments = selectedList,
                                    onItemClick = { g ->
                                        val slot = slotOrder.firstOrNull { slotSelections[it]?.id == g.id }
                                        if (slot != null) activePickerSlot = slot
                                    }
                                )
                            }
                        }

                        if (hasLaundryWarning) {
                            EditorialTagPill(
                                text = "Notice: One or more selected pieces are currently in laundry",
                                containerColor = tokens.vermilionContainer,
                                contentColor = tokens.onVermilionContainer
                            )
                        }
                    }
                }

                // AI Color Harmony Analyzer (Top × Bottom vs Indian Skin Tones & Seasonal Palettes)
                item(key = "studio_color_harmony") {
                    ColorHarmonyAnalyzerCard(
                        topGarment = slotSelections[StudioSlot.TOP_OR_KURTA],
                        bottomGarment = slotSelections[StudioSlot.BOTTOM],
                        harmonyState = colorHarmonyState,
                        onAnalyze = { skinTone, season ->
                            val top = slotSelections[StudioSlot.TOP_OR_KURTA]
                            val bottom = slotSelections[StudioSlot.BOTTOM]
                            if (top != null && bottom != null) {
                                viewModel.analyzeStudioColorHarmony(
                                    topGarment = top,
                                    bottomGarment = bottom,
                                    skinTone = skinTone,
                                    seasonPalette = season,
                                    occasion = lookOccasion
                                )
                            }
                        },
                        onPickTop = { activePickerSlot = StudioSlot.TOP_OR_KURTA },
                        onPickBottom = { activePickerSlot = StudioSlot.BOTTOM }
                    )
                }

                // Marketplace Outfit Cost Estimator
                item(key = "studio_cost_estimator") {
                    StudioOutfitCostEstimateCard(
                        estimate = costEstimate,
                        onOpenProduct = onOpenProduct
                    )
                }

                // Mix & Match Wardrobe Tray
                if (activeGarments.isNotEmpty()) {
                    item(key = "studio_wardrobe_tray") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.testTag("studio_wardrobe_tray")
                        ) {
                            EditorialSectionHeader(
                                eyebrow = "MIX & MATCH ARCHIVE",
                                title = "Tap pieces to style"
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item(key = "tray_all") {
                                    EditorialSelectableChip(
                                        label = "All",
                                        selected = trayStyleFilter == null,
                                        onClick = { trayStyleFilter = null },
                                        modifier = Modifier.testTag("studio_tray_filter_all")
                                    )
                                }
                                items(WearStyleCategory.entries, key = { it.name }) { style ->
                                    EditorialSelectableChip(
                                        label = style.label,
                                        selected = trayStyleFilter == style,
                                        onClick = { trayStyleFilter = style },
                                        modifier = Modifier.testTag("studio_tray_filter_${style.name.lowercase()}")
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(trayGarments, key = { "tray_${it.id}" }) { g ->
                                    val onBoard = g.id in selectedIdsSet
                                    Surface(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (onBoard) {
                                                selectedCanvasGarmentId = g.id
                                            } else {
                                                assignGarmentToSlot(targetSlotForGarment(g, slotSelections), g)
                                            }
                                        },
                                        shape = MaterialTheme.shapes.medium,
                                        color = if (onBoard) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            width = if (onBoard) 1.5.dp else 0.75.dp,
                                            color = if (onBoard) tokens.cobaltAccent else tokens.hairlineBorder
                                        ),
                                        modifier = Modifier
                                            .width(120.dp)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("studio_tray_garment_${g.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box {
                                                GarmentVisualThumbnail(
                                                    garment = g,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(84.dp),
                                                    cornerRadius = 8.dp
                                                )
                                                if (onBoard) {
                                                    Surface(
                                                        color = tokens.cobaltAccent,
                                                        shape = RoundedCornerShape(4.dp),
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "ON BOARD",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = g.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${g.wearStyleCategory().label} · ${g.category}",
                                                style = MaterialTheme.typography.bodySmall,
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

                item(key = "studio_slots_header") {
                    EditorialSectionHeader(
                        eyebrow = "ORDERED SILHOUETTE SLOTS",
                        title = "Compose & reorder layers"
                    )
                }

                items(slotOrder, key = { it.name }) { slot ->
                    val idx = slotOrder.indexOf(slot)
                    val chosen = slotSelections[slot]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                            .clickable { activePickerSlot = slot }
                            .padding(start = 12.dp, top = 12.dp, bottom = 6.dp, end = 6.dp)
                            .testTag("studio_slot_${slot.name.lowercase()}"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (chosen != null) {
                                GarmentVisualThumbnail(garment = chosen, modifier = Modifier.size(62.dp), cornerRadius = 8.dp)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                        .border(0.75.dp, tokens.hairlineBorder, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Pick ${slot.label}", tint = tokens.cobaltAccent)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "0${idx + 1} · ${slot.label}".uppercase(),
                                    style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                                    color = tokens.cobaltAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = chosen?.name ?: "Tap to choose piece",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (chosen != null) {
                                        "${chosen.color} · ${chosen.fabric.ifBlank { chosen.category }}" + if (chosen.inLaundry) " (Laundry)" else ""
                                    } else {
                                        "Optional silhouette layer"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (chosen != null) {
                                IconButton(
                                    onClick = {
                                        slotSelections.remove(slot)
                                        pieceTransforms.remove(chosen.id)
                                    },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = "Clear slot",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { activePickerSlot = slot },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.SwapHoriz,
                                        contentDescription = "Choose piece",
                                        tint = tokens.cobaltAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = tokens.hairlineBorder,
                            modifier = Modifier.padding(end = 6.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (chosen != null) "Tap card to swap piece" else "Tap card to browse archive",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (idx > 0) {
                                    IconButton(
                                        onClick = {
                                            val prev = slotOrder[idx - 1]
                                            slotOrder[idx - 1] = slot
                                            slotOrder[idx] = prev
                                        },
                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.ArrowUpward,
                                            contentDescription = "Move layer up",
                                            tint = tokens.cobaltAccent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                                if (idx < slotOrder.lastIndex) {
                                    IconButton(
                                        onClick = {
                                            val next = slotOrder[idx + 1]
                                            slotOrder[idx + 1] = slot
                                            slotOrder[idx] = next
                                        },
                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.ArrowDownward,
                                            contentDescription = "Move layer down",
                                            tint = tokens.cobaltAccent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "studio_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                        OutlinedTextField(
                            value = lookTitle,
                            onValueChange = { lookTitle = it },
                            label = { Text("Outfit Board Title") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_title_input")
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(studioOccasionPresets, key = { it }) { preset ->
                                EditorialSelectableChip(
                                    label = preset,
                                    selected = lookOccasion == preset,
                                    onClick = { lookOccasion = preset }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = lookOccasion,
                            onValueChange = { lookOccasion = it },
                            label = { Text("Occasion (e.g. Sangeet, Office, Brunch)") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = styleNote,
                            onValueChange = { styleNote = it },
                            label = { Text("Styling Notes") },
                            maxLines = 2,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.saveOutfit(
                                        SavedOutfit(
                                            title = lookTitle.trim().ifBlank { "Curated Outfit Board" },
                                            occasion = lookOccasion.trim().ifBlank { "Everyday" },
                                            garmentIds = selectedList.map { it.id },
                                            explanation = "Color harmony score $harmonyScore% composed in Style Studio (${backdrop.label}).",
                                            styleNotes = styleNote,
                                            source = OutfitSource.STYLE_STUDIO.wireValue
                                        )
                                    )
                                },
                                enabled = selectedList.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_save_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save Board", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = {
                                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                    viewModel.savePlannerEntry(
                                        PlannerEntry(
                                            dateKey = today,
                                            occasion = lookOccasion,
                                            outfitTitle = lookTitle,
                                            garmentIds = selectedList.map { it.id },
                                            notes = styleNote
                                        )
                                    ) {
                                        onOpenPlanner()
                                    }
                                },
                                enabled = selectedList.isNotEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("studio_plan_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add to Planner", maxLines = 1)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.saveOutfit(
                                    SavedOutfit(
                                        title = "${lookTitle.trim().ifBlank { "Board" }} (Variation)",
                                        occasion = lookOccasion,
                                        garmentIds = selectedList.map { it.id },
                                        explanation = "Duplicated studio variation ($harmonyScore% harmony).",
                                        styleNotes = styleNote,
                                        source = OutfitSource.STYLE_STUDIO.wireValue
                                    )
                                )
                            },
                            enabled = selectedList.isNotEmpty(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Duplicate Variation to Lookbook")
                        }
                    }
                }

                // Saved Outfit Boards Shelf
                item(key = "studio_saved_boards") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("studio_saved_boards_section")
                    ) {
                        EditorialSectionHeader(
                            eyebrow = "CURATED OUTFIT BOARDS",
                            title = "Saved Lookbook (${savedBoards.size})"
                        )
                        if (savedBoards.isEmpty()) {
                            EditorialEmptyState(
                                eyebrow = "NO SAVED BOARDS YET",
                                title = "Save your first curated look",
                                subtitle = "Arrange pieces on the collage canvas above and tap Save Board to store combinations here.",
                                primaryLabel = "Save Current Look",
                                onPrimaryClick = {
                                    if (selectedList.isNotEmpty()) {
                                        viewModel.saveOutfit(
                                            SavedOutfit(
                                                title = lookTitle.trim().ifBlank { "Curated Outfit Board" },
                                                occasion = lookOccasion.trim().ifBlank { "Everyday" },
                                                garmentIds = selectedList.map { it.id },
                                                explanation = "Color harmony score $harmonyScore% composed in Style Studio.",
                                                styleNotes = styleNote,
                                                source = OutfitSource.STYLE_STUDIO.wireValue
                                            )
                                        )
                                    }
                                }
                            )
                        } else {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(savedBoards, key = { it.id }) { board ->
                                    SavedOutfitBoardCard(
                                        outfit = board,
                                        garments = activeGarments,
                                        onLoadToCanvas = {
                                            val resolved = board.garmentIds.mapNotNull { gid ->
                                                activeGarments.firstOrNull { it.id == gid }
                                            }
                                            if (resolved.isNotEmpty()) {
                                                pieceTransforms.clear()
                                                applyOutfitPiecesToBoard(resolved, board.title, board.occasion)
                                                styleNote = board.styleNotes.ifBlank { board.explanation }
                                                viewMode = StudioViewMode.COLLAGE
                                            }
                                        },
                                        onToggleFavorite = { viewModel.toggleOutfitFavorite(board) },
                                        onDelete = { viewModel.deleteOutfit(board.id) }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
            }
        }
    }

    val pickerSlot = activePickerSlot
    if (pickerSlot != null) {
        val candidates = remember(activeGarments, pickerSlot) {
            val exact = activeGarments.filter { it.category in pickerSlot.acceptedCategories }
            if (exact.isNotEmpty()) exact else activeGarments
        }
        EditorialBottomSheet(
            onDismissRequest = { activePickerSlot = null },
            eyebrow = "ARCHIVE PICKER",
            title = "Select for ${pickerSlot.label}"
        ) {
            if (candidates.isEmpty()) {
                EditorialEmptyState(
                    eyebrow = "ARCHIVE EMPTY",
                    title = "No pieces yet",
                    subtitle = "Add garments to your wardrobe to populate this silhouette layer.",
                    primaryLabel = "Close",
                    onPrimaryClick = { activePickerSlot = null }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(candidates, key = { it.id }) { g ->
                        val isCurrentlySelected = slotSelections[pickerSlot]?.id == g.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(
                                    if (isCurrentlySelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.background
                                )
                                .border(
                                    width = if (isCurrentlySelected) 1.5.dp else 0.75.dp,
                                    color = if (isCurrentlySelected) tokens.cobaltAccent else tokens.hairlineBorder,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    assignGarmentToSlot(pickerSlot, g)
                                    activePickerSlot = null
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentVisualThumbnail(garment = g, modifier = Modifier.size(50.dp), cornerRadius = 8.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = g.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${g.color} · ${g.category}" + if (g.inLaundry) " · In Laundry" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isCurrentlySelected) {
                                EditorialTagPill(
                                    text = "SELECTED",
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
