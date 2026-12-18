package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localizedCopy
import com.example.data.model.GarmentCategory
import com.example.data.model.WearStyleCategory
import com.example.domain.SustainabilityEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.AccessoryMatchPanel
import com.example.ui.components.BlouseCustomizerPanel
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialErrorState
import com.example.ui.components.EditorialSearchField
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialSkeletonLoading
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.GarmentArchiveCard
import com.example.ui.components.SareeDrapeGuidePanel
import com.example.ui.components.WardrobeWearFestivePreviewCard
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

private enum class WearStyleFilter(val testTag: String, val styleCategory: WearStyleCategory?) {
    ALL("wardrobe_style_filter_all", null),
    ETHNIC("wardrobe_style_filter_ethnic", WearStyleCategory.ETHNIC),
    FUSION("wardrobe_style_filter_fusion", WearStyleCategory.FUSION),
    WESTERN("wardrobe_style_filter_western", WearStyleCategory.WESTERN)
}

private enum class WardrobeShelf(val label: String) {
    READY("Ready"),
    ALL("All Active"),
    FAVORITES("Favorites"),
    LAUNDRY("Laundry"),
    ARCHIVED("Archived")
}

private enum class WardrobeSort(val label: String) {
    RECENT("Recent"),
    MOST_WORN("Most Worn"),
    LEAST_WORN("Least Worn"),
    PRICE_DESC("Value High-Low"),
    ECO_DESC("Eco Rating")
}

private fun categoryOrganizerDisplayTitle(cat: GarmentCategory): String = when (cat) {
    GarmentCategory.ETHNIC -> "Indian Ethnic (Kurtas & Heritage)"
    GarmentCategory.SETS -> "Dresses, Sarees & Lehengas"
    GarmentCategory.TOPS -> "Tops & Shirts"
    GarmentCategory.BOTTOMS -> "Bottoms, Churidars & Trousers"
    GarmentCategory.OUTERWEAR -> "Bandhgalas, Dupattas & Layers"
    GarmentCategory.FOOTWEAR -> "Footwear (Juttis, Loafers & Sneakers)"
    GarmentCategory.ACCESSORIES -> "Accessories (Jhumkas, Bags & Watches)"
}

private enum class WardrobeScreenTab(val label: String, val tag: String) {
    ARCHIVE("Archive", "wardrobe_tab_archive"),
    ACCESSORIES("Accessory Match", "wardrobe_tab_accessories"),
    DRAPE_GUIDE("Drape Guide", "wardrobe_tab_drape_guide"),
    BLOUSE_STUDIO("Blouse Atelier", "wardrobe_tab_blouse_atelier")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardrobeScreen(
    viewModel: MainViewModel,
    onOpenAddGarment: () -> Unit,
    onOpenGarmentDetail: (String) -> Unit,
    onOpenStyleStudio: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenAddWithCategory: (String) -> Unit = { onOpenAddGarment() },
    onOpenAiSaathi: () -> Unit = {},
    onOpenDiscover: () -> Unit = {},
    onOpenProduct: (String) -> Unit = {}
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val copy = localizedCopy(prefs.language)
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val gapReport by viewModel.wardrobeGapReport.collectAsStateWithLifecycle()
    val accessoryPlans by viewModel.accessoryPairingPlans.collectAsStateWithLifecycle()
    val blouseAiState by viewModel.blouseAiState.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(WardrobeScreenTab.ARCHIVE) }
    var selectedDrapeStyleId by remember { mutableStateOf<String?>(null) }
    var selectedBlouseWeaveId by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var selectedWearStyle by remember { mutableStateOf(WearStyleFilter.ALL) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedShelf by remember { mutableStateOf(WardrobeShelf.ALL) }
    var selectedSeason by remember { mutableStateOf("All") }
    var ecoOnly by remember { mutableStateOf(false) }
    var sortBy by remember { mutableStateOf(WardrobeSort.RECENT) }
    var groupedByCategory by remember { mutableStateOf(true) }

    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (!selectionMode && activeTab == WardrobeScreenTab.ARCHIVE) {
                FloatingActionButton(
                    onClick = onOpenAddGarment,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("wardrobe_add_fab")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add garment")
                }
            }
        },
        bottomBar = {
            if (selectionMode && selectedIds.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, tokens.hairlineBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${selectedIds.size} selected",
                                style = MaterialTheme.typography.titleSmall.merge(TabularNumericStyle)
                            )
                            TextButton(
                                onClick = {
                                    selectionMode = false
                                    selectedIds = emptySet()
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent)
                            ) {
                                Text("Cancel")
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.batchSetLaundry(selectedIds, inLaundry = selectedShelf != WardrobeShelf.LAUNDRY)
                                    selectionMode = false
                                    selectedIds = emptySet()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.LocalLaundryService, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (selectedShelf == WardrobeShelf.LAUNDRY) "Clean" else "Laundry")
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.batchArchive(selectedIds)
                                    selectionMode = false
                                    selectedIds = emptySet()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.Archive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Archive")
                            }
                            Button(
                                onClick = {
                                    viewModel.setStudioDraft(selectedIds.toList(), "Custom Capsule", "Selected Pieces")
                                    selectionMode = false
                                    selectedIds = emptySet()
                                    onOpenStyleStudio()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Style")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wardrobe_tabs_row"),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(WardrobeScreenTab.entries, key = { it.name }) { tab ->
                            val selected = activeTab == tab
                            Surface(
                                onClick = {
                                    activeTab = tab
                                    if (tab != WardrobeScreenTab.ARCHIVE) {
                                        selectionMode = false
                                        selectedIds = emptySet()
                                    }
                                },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) tokens.zariGoldContainer else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    width = if (selected) 1.25.dp else 0.75.dp,
                                    color = if (selected) tokens.zariGold else tokens.hairlineBorder
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag(tab.tag)
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) tokens.onZariGoldContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                }
            }

            if (activeTab == WardrobeScreenTab.ACCESSORIES) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("wardrobe_accessory_match_tab"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AccessoryMatchPanel(
                        plans = accessoryPlans,
                        isStudioContext = false,
                        onApplyOwnedToBoard = { garment, _ ->
                            viewModel.setStudioDraft(
                                garmentIds = listOf(garment.id),
                                title = "Accessory Styling · ${garment.name}",
                                occasion = garment.occasions.firstOrNull() ?: "Festive & Occasion"
                            )
                            onOpenStyleStudio()
                        },
                        onOpenOutfitInStudio = { plan ->
                            val prefilled = (plan.baseGarments.map { it.id } +
                                listOfNotNull(
                                    plan.jhumkaMatch.ownedGarment?.id,
                                    plan.potliMatch.ownedGarment?.id,
                                    plan.mojriMatch.ownedGarment?.id
                                )).distinct()
                            viewModel.setStudioDraft(
                                garmentIds = prefilled,
                                title = plan.outfitTitle,
                                occasion = plan.occasion
                            )
                            onOpenStyleStudio()
                        },
                        onOpenAddGarmentForCategory = onOpenAddWithCategory,
                        onOpenProduct = onOpenProduct,
                        onEmptyAddGarment = onOpenAddGarment,
                        modifier = Modifier
                            .widthIn(max = 880.dp)
                            .fillMaxSize()
                    )
                }
            } else if (activeTab == WardrobeScreenTab.DRAPE_GUIDE) {
                val allGarments = (garmentsUi as? UiState.Success)?.data.orEmpty()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("wardrobe_drape_guide_tab"),
                    contentAlignment = Alignment.TopCenter
                ) {
                    SareeDrapeGuidePanel(
                        wardrobeGarments = allGarments,
                        onOpenGarmentDetail = onOpenGarmentDetail,
                        onOpenAddSaree = { onOpenAddWithCategory(GarmentCategory.SETS.label) },
                        onOpenProduct = onOpenProduct,
                        onDesignMatchingBlouse = { weaveId ->
                            selectedBlouseWeaveId = weaveId
                            activeTab = WardrobeScreenTab.BLOUSE_STUDIO
                        },
                        initialStyleId = selectedDrapeStyleId,
                        modifier = Modifier
                            .widthIn(max = 880.dp)
                            .fillMaxSize()
                    )
                }
            } else if (activeTab == WardrobeScreenTab.BLOUSE_STUDIO) {
                val allGarments = (garmentsUi as? UiState.Success)?.data.orEmpty()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("wardrobe_blouse_atelier_tab"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (banner != null) {
                        EditorialBannerCard(
                            message = banner.orEmpty(),
                            onDismiss = viewModel::clearBanner,
                            modifier = Modifier
                                .widthIn(max = 880.dp)
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    BlouseCustomizerPanel(
                        wardrobeGarments = allGarments,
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
                        onOpenDrapeGuide = { drapeStyleId ->
                            selectedDrapeStyleId = drapeStyleId
                            activeTab = WardrobeScreenTab.DRAPE_GUIDE
                        },
                        initialWeaveId = selectedBlouseWeaveId,
                        modifier = Modifier
                            .widthIn(max = 880.dp)
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            } else {
                when (val state = garmentsUi) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            EditorialSkeletonLoading()
                        }
                    }
                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            EditorialErrorState(message = state.message)
                        }
                    }
                    is UiState.Success -> {
                val allGarments = state.data
                val shelfScoped = remember(allGarments, selectedShelf) {
                    allGarments.filter { g ->
                        when (selectedShelf) {
                            WardrobeShelf.READY -> !g.archived && !g.inLaundry
                            WardrobeShelf.ALL -> !g.archived
                            WardrobeShelf.FAVORITES -> !g.archived && g.favorite
                            WardrobeShelf.LAUNDRY -> !g.archived && g.inLaundry
                            WardrobeShelf.ARCHIVED -> g.archived
                        }
                    }
                }
                val styleCounts = remember(shelfScoped) {
                    shelfScoped.groupingBy { it.wearStyleCategory() }.eachCount()
                }
                val ecoRatingsById = remember(shelfScoped) {
                    shelfScoped.associate { g -> g.id to SustainabilityEngine.evaluateGarment(g) }
                }
                val ecoCertifiedCount = remember(ecoRatingsById) {
                    ecoRatingsById.values.count { it.isEcoCertified }
                }
                val filtered = remember(shelfScoped, query, selectedWearStyle, selectedCategory, selectedSeason, ecoOnly, sortBy) {
                    shelfScoped
                        .filter { g ->
                            val matchesWearStyle = selectedWearStyle.styleCategory == null ||
                                g.wearStyleCategory() == selectedWearStyle.styleCategory
                            val matchesCat = selectedCategory == "All" || g.category == selectedCategory
                            val matchesSeason = selectedSeason == "All" || g.seasons.any { it.equals(selectedSeason, true) }
                            val matchesEco = !ecoOnly || (ecoRatingsById[g.id]?.isEcoCertified == true)
                            val matchesQuery = query.isBlank() ||
                                g.name.contains(query, true) ||
                                g.color.contains(query, true) ||
                                g.brand.contains(query, true) ||
                                g.fabric.contains(query, true) ||
                                g.subcategory.contains(query, true) ||
                                g.wearStyleCategory().label.contains(query, true)
                            matchesWearStyle && matchesCat && matchesSeason && matchesEco && matchesQuery
                        }
                        .let { list ->
                            when (sortBy) {
                                WardrobeSort.RECENT -> list
                                WardrobeSort.MOST_WORN -> list.sortedByDescending { it.wearCount }
                                WardrobeSort.LEAST_WORN -> list.sortedBy { it.wearCount }
                                WardrobeSort.PRICE_DESC -> list.sortedByDescending { it.priceInr }
                                WardrobeSort.ECO_DESC -> list.sortedByDescending { ecoRatingsById[it.id]?.score ?: 0 }
                            }
                        }
                }

                val hasActiveFilters = query.isNotBlank() ||
                    selectedWearStyle != WearStyleFilter.ALL ||
                    selectedCategory != "All" ||
                    selectedShelf != WardrobeShelf.ALL ||
                    selectedSeason != "All" ||
                    ecoOnly

                fun resetFilters() {
                    query = ""
                    selectedWearStyle = WearStyleFilter.ALL
                    selectedCategory = "All"
                    selectedShelf = WardrobeShelf.ALL
                    selectedSeason = "All"
                    ecoOnly = false
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 152.dp),
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxSize()
                            .testTag("wardrobe_grid"),
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 96.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "wardrobe_header") {
                            val favoritesCount = remember(allGarments) { allGarments.count { !it.archived && it.favorite } }
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (banner != null) {
                                    EditorialBannerCard(
                                        message = banner.orEmpty(),
                                        onDismiss = viewModel::clearBanner
                                    )
                                }

                                EditorialSectionHeader(
                                    eyebrow = "DIGITAL ARCHIVE",
                                    title = "${copy.wardrobeArchiveTitle} (${analytics.totalGarments})",
                                    actionLabel = if (selectionMode) "Done" else "Select",
                                    onActionClick = {
                                        selectionMode = !selectionMode
                                        if (!selectionMode) selectedIds = emptySet()
                                    },
                                    useCampaignAccent = true
                                )

                                // Interactive Archive Telemetry Strip
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clickable {
                                                selectedShelf = if (selectedShelf == WardrobeShelf.READY) WardrobeShelf.ALL else WardrobeShelf.READY
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            "READY",
                                            style = EditorialEyebrowStyle,
                                            color = if (selectedShelf == WardrobeShelf.READY) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "${analytics.readyToWearCount}",
                                            style = MaterialTheme.typography.titleLarge.merge(TabularNumericStyle),
                                            color = tokens.cobaltAccent
                                        )
                                    }
                                    VerticalDivider(modifier = Modifier.height(34.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clickable {
                                                selectedShelf = if (selectedShelf == WardrobeShelf.FAVORITES) WardrobeShelf.ALL else WardrobeShelf.FAVORITES
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            "FAVORITES",
                                            style = EditorialEyebrowStyle,
                                            color = if (selectedShelf == WardrobeShelf.FAVORITES) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "$favoritesCount",
                                            style = MaterialTheme.typography.titleLarge.merge(TabularNumericStyle),
                                            color = tokens.vermilionCampaign
                                        )
                                    }
                                    VerticalDivider(modifier = Modifier.height(34.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clickable {
                                                selectedShelf = if (selectedShelf == WardrobeShelf.LAUNDRY) WardrobeShelf.ALL else WardrobeShelf.LAUNDRY
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            "LAUNDRY",
                                            style = EditorialEyebrowStyle,
                                            color = if (selectedShelf == WardrobeShelf.LAUNDRY) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "${analytics.inLaundryCount}",
                                            style = MaterialTheme.typography.titleLarge.merge(TabularNumericStyle),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Button(
                                    onClick = onOpenAddGarment,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("wardrobe_add_dress_btn"),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Add Dress, Top, Bottom, Footwear or Accessory")
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onOpenStyleStudio,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Style Studio")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAnalytics,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Icon(Icons.Outlined.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (analytics.totalWardrobeValueInr > 0) formatInr(analytics.totalWardrobeValueInr) else "Analytics",
                                            style = MaterialTheme.typography.labelLarge.merge(TabularNumericStyle)
                                        )
                                    }
                                }

                                // Organized Category Shelf Map (Indian Ethnic -> Dresses & Sets -> Tops -> Bottoms -> Outerwear -> Footwear -> Accessories)
                                val shelfCountsByCat = remember(shelfScoped) {
                                    GarmentCategory.entries.associateWith { cat ->
                                        shelfScoped.count { it.category.equals(cat.label, ignoreCase = true) }
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                                        .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                                        .padding(14.dp)
                                        .testTag("wardrobe_category_organizer_card"),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "ORGANIZED CLOSET SHELVES",
                                                style = EditorialEyebrowStyle,
                                                color = tokens.zariGold
                                            )
                                            Text(
                                                text = "${gapReport.coveredCategories.size} of ${GarmentCategory.entries.size} categories ready",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Surface(
                                            onClick = { groupedByCategory = !groupedByCategory },
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.background,
                                            border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("wardrobe_view_grouped_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (groupedByCategory) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = tokens.cobaltAccent
                                                )
                                                Text(
                                                    text = if (groupedByCategory) "Grouped" else "Flat Grid",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = tokens.cobaltAccent
                                                )
                                            }
                                        }
                                    }

                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.testTag("wardrobe_organizer_row")
                                    ) {
                                        items(GarmentCategory.entries, key = { it.name }) { cat ->
                                            val count = shelfCountsByCat[cat] ?: 0
                                            val isSelected = selectedCategory == cat.label
                                            Surface(
                                                onClick = {
                                                    if (count == 0) {
                                                        onOpenAddWithCategory(cat.label)
                                                    } else {
                                                        selectedCategory = if (isSelected) "All" else cat.label
                                                    }
                                                },
                                                shape = MaterialTheme.shapes.medium,
                                                color = if (isSelected) tokens.zariGoldContainer else MaterialTheme.colorScheme.background,
                                                border = BorderStroke(
                                                    width = if (isSelected) 1.25.dp else 0.75.dp,
                                                    color = when {
                                                        isSelected -> tokens.zariGold
                                                        count == 0 -> tokens.vermilionCampaign.copy(alpha = 0.45f)
                                                        else -> tokens.hairlineBorder
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .defaultMinSize(minWidth = 108.dp, minHeight = 56.dp)
                                                    .testTag("wardrobe_organizer_cat_${cat.name.lowercase()}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = cat.label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (isSelected) tokens.onZariGoldContainer else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = if (count == 0) "+ Add" else "$count piece(s)",
                                                        style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                                        color = if (count == 0) tokens.vermilionCampaign else tokens.cobaltAccent,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                WardrobeWearFestivePreviewCard(
                                    metrics = analytics.categoryWearFestiveMetrics,
                                    onOpenAnalytics = onOpenAnalytics,
                                    onSelectCategory = { cat ->
                                        selectedCategory = if (selectedCategory == cat) "All" else cat
                                    }
                                )

                                if (gapReport.missingItems.isNotEmpty()) {
                                    val topGap = gapReport.missingItems.first()
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.medium)
                                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                            .padding(12.dp)
                                            .testTag("wardrobe_missing_gaps_card"),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "MISSING IN YOUR WARDROBE",
                                                style = EditorialEyebrowStyle,
                                                color = tokens.vermilionCampaign
                                            )
                                            EditorialTagPill(
                                                text = "${gapReport.missingItems.size} GAP(S)",
                                                containerColor = tokens.vermilionContainer,
                                                contentColor = tokens.onVermilionContainer
                                            )
                                        }
                                        Text(
                                            text = gapReport.headline,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onOpenAddWithCategory(topGap.category.label) },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("wardrobe_add_missing_btn"),
                                                shape = MaterialTheme.shapes.medium
                                            ) {
                                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Add ${topGap.category.label}",
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = onOpenAiSaathi,
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                                                border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("wardrobe_ask_zari_btn"),
                                                shape = MaterialTheme.shapes.medium
                                            ) {
                                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Ask Zari", maxLines = 1)
                                            }
                                            IconButton(
                                                onClick = onOpenDiscover,
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                                    .testTag("wardrobe_open_discover_btn")
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Explore,
                                                    contentDescription = "Browse missing pieces in Discover",
                                                    tint = tokens.cobaltAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                EditorialSearchField(
                                    value = query,
                                    onValueChange = { query = it },
                                    placeholder = "Search ethnic, dresses, tops, bottoms, footwear, accessories...",
                                    modifier = Modifier.testTag("wardrobe_search_input")
                                )

                                // Primary Wear Style Category Filter: All / Ethnic / Western / Fusion
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "WEAR CATEGORY",
                                            style = EditorialEyebrowStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${filtered.size} of ${shelfScoped.size} pieces",
                                            style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                                            color = tokens.cobaltAccent
                                        )
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("wardrobe_style_filter_row")
                                    ) {
                                        WearStyleFilter.entries.forEach { filter ->
                                            val count = if (filter.styleCategory == null) {
                                                shelfScoped.size
                                            } else {
                                                styleCounts[filter.styleCategory] ?: 0
                                            }
                                            val baseLabel = when (filter) {
                                                WearStyleFilter.ALL -> copy.filterAllStyles
                                                WearStyleFilter.ETHNIC -> copy.filterEthnicWear
                                                WearStyleFilter.WESTERN -> copy.filterWesternWear
                                                WearStyleFilter.FUSION -> copy.filterFusionWear
                                            }
                                            EditorialSelectableChip(
                                                label = "$baseLabel ($count)",
                                                selected = selectedWearStyle == filter,
                                                onClick = { selectedWearStyle = filter },
                                                modifier = Modifier.testTag(filter.testTag)
                                            )
                                        }
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item("eco_filter_chip") {
                                        EditorialSelectableChip(
                                            label = "Eco-Rated ($ecoCertifiedCount)",
                                            selected = ecoOnly,
                                            onClick = { ecoOnly = !ecoOnly },
                                            modifier = Modifier.testTag("wardrobe_filter_eco")
                                        )
                                    }
                                    items(WardrobeShelf.entries) { shelf ->
                                        EditorialSelectableChip(
                                            label = shelf.label,
                                            selected = selectedShelf == shelf,
                                            onClick = { selectedShelf = shelf }
                                        )
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val categories = listOf("All") + GarmentCategory.entries.map { it.label }
                                    items(categories) { cat ->
                                        EditorialSelectableChip(
                                            label = cat,
                                            selected = selectedCategory == cat,
                                            onClick = { selectedCategory = cat }
                                        )
                                    }
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("All", "Summer", "Monsoon", "Winter", "Festive")) { season ->
                                        EditorialSelectableChip(
                                            label = if (season == "All") "All Seasons" else season,
                                            selected = selectedSeason == season,
                                            onClick = { selectedSeason = season }
                                        )
                                    }
                                    items(WardrobeSort.entries) { s ->
                                        EditorialSelectableChip(
                                            label = "Sort: ${s.label}",
                                            selected = sortBy == s,
                                            onClick = { sortBy = s }
                                        )
                                    }
                                }

                                if (hasActiveFilters) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.small)
                                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.small)
                                            .padding(start = 12.dp, end = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val activeSummary = buildList {
                                            if (selectedWearStyle != WearStyleFilter.ALL) add(selectedWearStyle.styleCategory?.label.orEmpty())
                                            if (ecoOnly) add("Eco-Rated")
                                            if (selectedCategory != "All") add(selectedCategory)
                                            if (selectedShelf != WardrobeShelf.ALL) add(selectedShelf.label)
                                            if (selectedSeason != "All") add(selectedSeason)
                                            if (query.isNotBlank()) add("\"${query.trim()}\"")
                                        }.joinToString(" · ")
                                        Text(
                                            text = "Active: $activeSummary",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = ::resetFilters,
                                            colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent),
                                            modifier = Modifier.testTag("wardrobe_reset_filters_btn")
                                        ) {
                                            Text("Reset")
                                        }
                                    }
                                }

                                if (selectionMode) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                            .border(0.75.dp, tokens.cobaltAccent, MaterialTheme.shapes.small)
                                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Outlined.Checklist, contentDescription = null, modifier = Modifier.size(18.dp), tint = tokens.cobaltAccent)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Tap pieces to select for batch actions", style = MaterialTheme.typography.bodySmall)
                                        }
                                        IconButton(
                                            onClick = {
                                                selectionMode = false
                                                selectedIds = emptySet()
                                            },
                                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        ) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Exit selection", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }

                                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                            }
                        }

                        if (filtered.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }, key = "wardrobe_empty") {
                                val styleName = selectedWearStyle.styleCategory?.label?.lowercase()
                                EditorialEmptyState(
                                    title = if (styleName != null) "No matching $styleName pieces" else "No matching pieces",
                                    subtitle = if (allGarments.isEmpty()) {
                                        "Photograph a garment or load our starter Indian & contemporary capsule to unlock Styling & Analytics."
                                    } else {
                                        "Try clearing a wear category, shelf, or search filter."
                                    },
                                    primaryLabel = if (allGarments.isEmpty()) "Add Garment" else "Reset Filters",
                                    onPrimaryClick = {
                                        if (allGarments.isEmpty()) {
                                            onOpenAddGarment()
                                        } else {
                                            resetFilters()
                                        }
                                    },
                                    secondaryLabel = if (allGarments.isEmpty()) "Load Starter" else "Add Garment",
                                    onSecondaryClick = {
                                        if (allGarments.isEmpty()) viewModel.seedStarterCapsule() else onOpenAddGarment()
                                    }
                                )
                            }
                        } else if (groupedByCategory && selectedCategory == "All") {
                            val groupedSections = GarmentCategory.entries.mapNotNull { cat ->
                                val itemsInCat = filtered.filter { it.category.equals(cat.label, ignoreCase = true) }
                                if (itemsInCat.isEmpty()) null else cat to itemsInCat
                            }
                            groupedSections.forEach { (cat, catGarments) ->
                                item(
                                    span = { GridItemSpan(maxLineSpan) },
                                    key = "shelf_header_${cat.name}"
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                            .testTag("wardrobe_shelf_header_${cat.name.lowercase()}"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = cat.label.uppercase(),
                                                style = EditorialEyebrowStyle,
                                                color = tokens.zariGold
                                            )
                                            Text(
                                                text = categoryOrganizerDisplayTitle(cat),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            EditorialTagPill(text = "${catGarments.size}")
                                            TextButton(
                                                onClick = { onOpenAddWithCategory(cat.label) },
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("wardrobe_shelf_add_${cat.name.lowercase()}")
                                            ) {
                                                Text("+ Add")
                                            }
                                        }
                                    }
                                }
                                items(
                                    items = catGarments,
                                    key = { it.id },
                                    contentType = { "garment_archive_card" }
                                ) { garment ->
                                    val isSelected = garment.id in selectedIds
                                    GarmentArchiveCard(
                                        garment = garment,
                                        selectionMode = selectionMode,
                                        isSelected = isSelected,
                                        onClick = {
                                            if (selectionMode) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedIds = if (isSelected) selectedIds - garment.id else selectedIds + garment.id
                                            } else {
                                                onOpenGarmentDetail(garment.id)
                                            }
                                        },
                                        onToggleFavorite = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.toggleFavorite(garment)
                                        },
                                        modifier = Modifier.testTag("garment_card_${garment.id}")
                                    )
                                }
                            }
                        } else {
                            items(
                                items = filtered,
                                key = { it.id },
                                contentType = { "garment_archive_card" }
                            ) { garment ->
                                val isSelected = garment.id in selectedIds
                                GarmentArchiveCard(
                                    garment = garment,
                                    selectionMode = selectionMode,
                                    isSelected = isSelected,
                                    onClick = {
                                        if (selectionMode) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedIds = if (isSelected) selectedIds - garment.id else selectedIds + garment.id
                                        } else {
                                            onOpenGarmentDetail(garment.id)
                                        }
                                    },
                                    onToggleFavorite = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.toggleFavorite(garment)
                                    },
                                    modifier = Modifier.testTag("garment_card_${garment.id}")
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

