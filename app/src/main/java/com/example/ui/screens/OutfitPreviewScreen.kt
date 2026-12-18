package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.data.model.PlannerEntry
import com.example.domain.OutfitEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.OutfitCompositionStrip
import com.example.ui.components.OutfitCostAndProvenanceCard
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OutfitPreviewScreen(
    outfitId: String? = null,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenGarmentDetail: (String) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenStyleStudio: () -> Unit,
    onOpenPlanner: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val outfitsUi by viewModel.outfitsState.collectAsStateWithLifecycle()
    val dailyOutfits by viewModel.dailyRecommendations.collectAsStateWithLifecycle()
    val previewDraft by viewModel.previewOutfitDraft.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val allGarments = remember(garmentsUi) {
        (garmentsUi as? UiState.Success)?.data.orEmpty()
    }
    val savedOutfits = remember(outfitsUi) {
        (outfitsUi as? UiState.Success)?.data.orEmpty()
    }

    val resolvedOutfit = remember(outfitId, previewDraft, savedOutfits, dailyOutfits) {
        when {
            !outfitId.isNullOrBlank() -> {
                savedOutfits.firstOrNull { it.id == outfitId }
                    ?: dailyOutfits.firstOrNull { it.id == outfitId }
                    ?: previewDraft?.takeIf { it.id == outfitId }
                    ?: previewDraft
            }
            previewDraft != null -> previewDraft
            else -> dailyOutfits.firstOrNull() ?: savedOutfits.firstOrNull()
        }
    }

    val outfitGarments = remember(resolvedOutfit, allGarments) {
        resolvedOutfit?.garmentIds?.mapNotNull { gid ->
            allGarments.firstOrNull { it.id == gid }
        }.orEmpty()
    }

    val harmonyScore = remember(outfitGarments) {
        OutfitEngine.calculateColorHarmonyScore(outfitGarments)
    }

    val provenanceAndCostSummary = remember(outfitGarments) {
        OutfitEngine.analyzeOutfitCostAndProvenance(outfitGarments)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = "OUTFIT PREVIEW",
                title = resolvedOutfit?.title ?: "Look Preview",
                onBack = onBack,
                actions = {
                    if (resolvedOutfit != null && outfitGarments.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val summaryText = buildString {
                                    appendLine("Zari Outfit Preview: ${resolvedOutfit.title} (${resolvedOutfit.occasion})")
                                    appendLine("Total Look Valuation: ${formatInr(provenanceAndCostSummary.costEstimate.totalEstimatedInr)}")
                                    appendLine("Artisan Provenance: ${provenanceAndCostSummary.provenanceHeadline} · ${provenanceAndCostSummary.artisanSharePercent}% artisan craft")
                                    if (provenanceAndCostSummary.craftRegions.isNotEmpty()) {
                                        appendLine("Craft Regions: ${provenanceAndCostSummary.craftRegions.joinToString(", ")}")
                                    }
                                    provenanceAndCostSummary.pieceDetails.forEach { d ->
                                        appendLine("• ${d.garment.name} — ${d.craftOrigin} (${formatInr(d.estimatedCostInr)})")
                                    }
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Zari Look · ${resolvedOutfit.title}")
                                    putExtra(Intent.EXTRA_TEXT, summaryText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Outfit Preview"))
                            },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("outfit_preview_share_btn")
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share outfit preview")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (resolvedOutfit == null || outfitGarments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EditorialEmptyState(
                    eyebrow = "OUTFIT PREVIEW",
                    title = "No outfit selected yet",
                    subtitle = "Choose a curated look from Today or compose a board in Style Studio to inspect cost & craft provenance.",
                    primaryLabel = "Open Style Studio",
                    onPrimaryClick = onOpenStyleStudio,
                    secondaryLabel = "Back",
                    onSecondaryClick = onBack,
                    modifier = Modifier.widthIn(max = 480.dp)
                )
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .testTag("outfit_preview_scroll_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (banner != null) {
                    item(key = "preview_banner") {
                        EditorialBannerCard(message = banner.orEmpty(), onDismiss = viewModel::clearBanner)
                    }
                }

                // Visual Outfit Showcase Hero
                item(key = "preview_hero") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                            .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                            .padding(16.dp)
                            .testTag("outfit_preview_hero_card"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                EditorialTagPill(
                                    text = resolvedOutfit.occasion.uppercase(),
                                    containerColor = tokens.zariGoldContainer,
                                    contentColor = tokens.onZariGoldContainer
                                )
                                EditorialTagPill(
                                    text = "HARMONY $harmonyScore%",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = tokens.cobaltAccent
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                outfitGarments.take(4).forEach { g ->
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

                        Text(
                            text = resolvedOutfit.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        OutfitCompositionStrip(
                            garments = outfitGarments,
                            onItemClick = { garment -> onOpenGarmentDetail(garment.id) }
                        )

                        LinearProgressIndicator(
                            progress = { harmonyScore / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = tokens.cobaltAccent,
                            trackColor = tokens.hairlineBorder
                        )

                        val rationaleText = resolvedOutfit.explanation.ifBlank {
                            "Curated ${outfitGarments.size}-piece silhouette balancing color temperature and Indian textile weight."
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(34.dp)
                                    .background(tokens.zariGold, RoundedCornerShape(2.dp))
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "ATELIER STYLING NOTES",
                                    style = EditorialEyebrowStyle,
                                    color = tokens.zariGold
                                )
                                Text(
                                    text = rationaleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (resolvedOutfit.styleNotes.isNotBlank()) {
                                    Text(
                                        text = resolvedOutfit.styleNotes,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Detailed Cost Breakdown & Artisan Provenance Summary Card
                item(key = "preview_cost_provenance") {
                    OutfitCostAndProvenanceCard(
                        summary = provenanceAndCostSummary,
                        onOpenProduct = onOpenProduct,
                        cardTag = "outfit_preview_cost_provenance_card",
                        totalValueTag = "outfit_preview_cost_total",
                        toggleTag = "outfit_preview_cost_toggle",
                        pieceTagPrefix = "outfit_preview_piece_",
                        provenanceTag = "outfit_preview_provenance_summary"
                    )
                }

                // Action Bar
                item(key = "preview_actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.markOutfitWornToday(resolvedOutfit)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("outfit_preview_wear_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Wear Today", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            FilledTonalButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.saveOutfit(resolvedOutfit)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("outfit_preview_save_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save Look", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.setStudioDraft(
                                        resolvedOutfit.garmentIds,
                                        resolvedOutfit.title,
                                        resolvedOutfit.occasion
                                    )
                                    onOpenStyleStudio()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("outfit_preview_studio_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Style Studio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                                    viewModel.savePlannerEntry(
                                        PlannerEntry(
                                            dateKey = today,
                                            occasion = resolvedOutfit.occasion,
                                            outfitTitle = resolvedOutfit.title,
                                            garmentIds = resolvedOutfit.garmentIds,
                                            notes = resolvedOutfit.explanation
                                        )
                                    ) {
                                        onOpenPlanner()
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                                border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("outfit_preview_planner_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Plan Date", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
