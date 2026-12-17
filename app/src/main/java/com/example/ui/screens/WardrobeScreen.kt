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
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Palette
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localizedCopy
import com.example.data.model.GarmentCategory
import com.example.data.model.WearStyleCategory
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialErrorState
import com.example.ui.components.EditorialSearchField
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialSkeletonLoading
import com.example.ui.components.GarmentArchiveCard
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

private enum class WearStyleFilter(val testTag: String, val styleCategory: WearStyleCategory?) {
    ALL("wardrobe_style_filter_all", null),
    ETHNIC("wardrobe_style_filter_ethnic", WearStyleCategory.ETHNIC),
    WESTERN("wardrobe_style_filter_western", WearStyleCategory.WESTERN),
    FUSION("wardrobe_style_filter_fusion", WearStyleCategory.FUSION)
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
    PRICE_DESC("Value High-Low")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardrobeScreen(
    viewModel: MainViewModel,
    onOpenAddGarment: () -> Unit,
    onOpenGarmentDetail: (String) -> Unit,
    onOpenStyleStudio: () -> Unit,
    onOpenAnalytics: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val copy = localizedCopy(prefs.language)
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var selectedWearStyle by remember { mutableStateOf(WearStyleFilter.ALL) }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedShelf by remember { mutableStateOf(WardrobeShelf.ALL) }
    var selectedSeason by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf(WardrobeSort.RECENT) }

    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (!selectionMode) {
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
        when (val state = garmentsUi) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    EditorialSkeletonLoading()
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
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
                val filtered = remember(shelfScoped, query, selectedWearStyle, selectedCategory, selectedSeason, sortBy) {
                    shelfScoped
                        .filter { g ->
                            val matchesWearStyle = selectedWearStyle.styleCategory == null ||
                                g.wearStyleCategory() == selectedWearStyle.styleCategory
                            val matchesCat = selectedCategory == "All" || g.category == selectedCategory
                            val matchesSeason = selectedSeason == "All" || g.seasons.any { it.equals(selectedSeason, true) }
                            val matchesQuery = query.isBlank() ||
                                g.name.contains(query, true) ||
                                g.color.contains(query, true) ||
                                g.brand.contains(query, true) ||
                                g.fabric.contains(query, true) ||
                                g.subcategory.contains(query, true) ||
                                g.wearStyleCategory().label.contains(query, true)
                            matchesWearStyle && matchesCat && matchesSeason && matchesQuery
                        }
                        .let { list ->
                            when (sortBy) {
                                WardrobeSort.RECENT -> list
                                WardrobeSort.MOST_WORN -> list.sortedByDescending { it.wearCount }
                                WardrobeSort.LEAST_WORN -> list.sortedBy { it.wearCount }
                                WardrobeSort.PRICE_DESC -> list.sortedByDescending { it.priceInr }
                            }
                        }
                }

                val hasActiveFilters = query.isNotBlank() ||
                    selectedWearStyle != WearStyleFilter.ALL ||
                    selectedCategory != "All" ||
                    selectedShelf != WardrobeShelf.ALL ||
                    selectedSeason != "All"

                fun resetFilters() {
                    query = ""
                    selectedWearStyle = WearStyleFilter.ALL
                    selectedCategory = "All"
                    selectedShelf = WardrobeShelf.ALL
                    selectedSeason = "All"
                }

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 152.dp),
                        modifier = Modifier
                            .widthIn(max = 960.dp)
                            .fillMaxSize()
                            .padding(innerPadding)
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
                                    Text("Add Dress, Saree or Garment")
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

                                EditorialSearchField(
                                    value = query,
                                    onValueChange = { query = it },
                                    placeholder = "Search garment, ethnic, fusion, fabric, brand...",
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

