package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.AnalyticsCompositionChart
import com.example.ui.components.CategoryWearFestiveBreakdownCard
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.WardrobeEcoSummaryCard
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WardrobeAnalyticsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenGarment: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val tokens = LocalAtelierTokens.current
    val analytics by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val ecoProfile by viewModel.wardrobeEcoProfile.collectAsStateWithLifecycle()
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val garments = remember(garmentsUi) {
        (garmentsUi as? UiState.Success)?.data.orEmpty().filter { !it.archived }
    }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }
    val filteredLedgerGarments = remember(garments, selectedCategoryFilter) {
        val base = if (selectedCategoryFilter == null) {
            garments
        } else {
            garments.filter { it.category.equals(selectedCategoryFilter, ignoreCase = true) }
        }
        base.sortedByDescending { it.wearCount }
    }
    val unwornList = remember(garments) {
        garments.filter { it.wearCount == 0L }.take(8)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = "ARCHIVE INTELLIGENCE",
                title = "Wardrobe Analytics",
                onBack = onBack,
                backTestTag = "analytics_back_btn"
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "analytics_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        EditorialSectionHeader(
                            eyebrow = "WARDROBE INTELLIGENCE",
                            title = "Utilization & Value",
                            useCampaignAccent = true
                        )
                        Text(
                            text = "Based on ${analytics.pricedGarmentsCount} of ${analytics.totalGarments} archived piece(s) with recorded purchase prices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item(key = "analytics_metrics") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AnalyticsStatTile(
                            label = "RECORDED VALUE",
                            value = formatInr(analytics.totalWardrobeValueInr),
                            subtitle = "${analytics.pricedGarmentsCount}/${analytics.totalGarments} priced items",
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsStatTile(
                            label = "AVG COST / WEAR",
                            value = if (analytics.averageCostPerWearInr > 0) formatInr(analytics.averageCostPerWearInr) else "—",
                            subtitle = "${analytics.unwornGemsCount} unworn piece(s)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (ecoProfile.totalEvaluated > 0) {
                    item(key = "analytics_eco_index") {
                        WardrobeEcoSummaryCard(
                            profile = ecoProfile,
                            onTopGarmentClick = onOpenGarment
                        )
                    }
                }

                val topPiece = analytics.mostWornGarment
                if (topPiece != null) {
                    item(key = "analytics_mvp") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.large)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                                .clickable { onOpenGarment(topPiece.id) }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentVisualThumbnail(garment = topPiece, modifier = Modifier.size(72.dp), cornerRadius = 10.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("MOST WORN ARCHIVE PIECE", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                                Text(topPiece.name, style = MaterialTheme.typography.titleMedium)
                                val cpwText = if (topPiece.priceInr > 0 && topPiece.wearCount > 0) {
                                    " · ${formatInr(topPiece.priceInr / topPiece.wearCount)} / wear"
                                } else ""
                                Text(
                                    text = "${topPiece.wearCount} wears$cpwText",
                                    style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                                    color = tokens.cobaltAccent
                                )
                            }
                        }
                    }
                }

                item(key = "analytics_wear_festive_chart") {
                    CategoryWearFestiveBreakdownCard(
                        metrics = analytics.categoryWearFestiveMetrics,
                        inspectActionLabel = if (selectedCategoryFilter == null) "Filter Ledger" else "Toggle Filter",
                        onSelectCategory = { category ->
                            selectedCategoryFilter = if (selectedCategoryFilter.equals(category, ignoreCase = true)) {
                                null
                            } else {
                                category
                            }
                        }
                    )
                }

                if (analytics.categoryBreakdown.isNotEmpty()) {
                    item(key = "analytics_balance") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("CATEGORY COMPOSITION", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                            AnalyticsCompositionChart(categoryCounts = analytics.categoryBreakdown)
                        }
                    }
                }

                if (unwornList.isNotEmpty()) {
                    item(key = "analytics_unworn") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("UNWORN GEMS TO STYLE NEXT", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(unwornList, key = { it.id }) { g ->
                                    Column(
                                        modifier = Modifier
                                            .width(96.dp)
                                            .clickable { onOpenGarment(g.id) }
                                    ) {
                                        GarmentVisualThumbnail(
                                            garment = g,
                                            modifier = Modifier.size(96.dp),
                                            cornerRadius = 10.dp
                                        )
                                        Text(
                                            text = g.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                        Text(
                                            text = g.category,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "analytics_cpw_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedCategoryFilter == null) {
                                "COST-PER-WEAR LEDGER"
                            } else {
                                "COST-PER-WEAR · ${selectedCategoryFilter!!.uppercase()}"
                            },
                            style = EditorialEyebrowStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedCategoryFilter != null) {
                            EditorialTagPill(
                                text = "Clear Filter",
                                containerColor = tokens.zariGoldContainer,
                                contentColor = tokens.onZariGoldContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedCategoryFilter = null }
                            )
                        }
                    }
                }

                items(filteredLedgerGarments, key = { it.id }) { g ->
                    val cpw = if (g.priceInr > 0) formatInr(g.priceInr / g.wearCount.coerceAtLeast(1L)) else "—"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenGarment(g.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GarmentVisualThumbnail(garment = g, modifier = Modifier.size(50.dp), cornerRadius = 8.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${g.wearCount} wears · CPW $cpw",
                                    style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (g.wearCount == 0L) {
                                EditorialTagPill(
                                    text = "Unworn",
                                    containerColor = tokens.vermilionContainer,
                                    contentColor = tokens.onVermilionContainer
                                )
                            }
                        }
                        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStatTile(
    label: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(0.75.dp, LocalAtelierTokens.current.hairlineBorder, MaterialTheme.shapes.medium)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(label, style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.merge(TabularNumericStyle),
            color = LocalAtelierTokens.current.cobaltAccent
        )
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
