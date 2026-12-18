package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.localizedCopy
import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.SmartBuyAnalysis
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialBottomSheet
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialErrorState
import com.example.ui.components.EditorialHero
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSkeletonLoading
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.OutfitCompositionStrip
import com.example.ui.components.ZariOrnamentalDivider
import com.example.ui.components.ZariWordmark
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    viewModel: MainViewModel,
    onOpenStyleStudio: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenAddGarment: () -> Unit,
    onOpenAiSaathi: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenWardrobe: () -> Unit,
    onOpenLookbook: (String?) -> Unit = {},
    onOpenOutfitPreview: () -> Unit = {}
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val copy = localizedCopy(prefs.language)
    val tokens = LocalAtelierTokens.current
    val haptics = LocalHapticFeedback.current

    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val plannerUi by viewModel.plannerState.collectAsStateWithLifecycle()
    val dailyOutfits by viewModel.dailyRecommendations.collectAsStateWithLifecycle()
    val selectedIdx by viewModel.selectedTodayIndex.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsSummary.collectAsStateWithLifecycle()
    val smartCatalog by viewModel.smartCatalogAnalyses.collectAsStateWithLifecycle()
    val festiveSuggestions by viewModel.festiveSuggestions.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val profile = (profileUi as? UiState.Success)?.data
    val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
    val plannerEntries = (plannerUi as? UiState.Success)?.data.orEmpty()

    var inspectedGarment by remember { mutableStateOf<Garment?>(null) }
    var inspectedOutfit by remember { mutableStateOf<SavedOutfit?>(null) }

    val city = profile?.climateCity?.takeIf { it.isNotBlank() } ?: "Bengaluru"
    val dateLine = remember {
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()).uppercase()
    }

    if (inspectedGarment != null && inspectedOutfit != null) {
        val g = inspectedGarment!!
        val o = inspectedOutfit!!
        EditorialBottomSheet(
            onDismissRequest = { inspectedGarment = null },
            eyebrow = g.category,
            title = g.name
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GarmentVisualThumbnail(garment = g, modifier = Modifier.size(76.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${g.color} · ${g.fabric.ifBlank { g.category }}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Worn ${g.wearCount}× · Look: ${o.title}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.swapTodayOutfitPiece(o, g)
                        inspectedGarment = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Swap Piece")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.setStudioDraft(o.garmentIds, o.title, o.occasion)
                        inspectedGarment = null
                        onOpenStyleStudio()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    border = BorderStroke(1.dp, tokens.hairlineBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Edit in Studio")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (banner != null) {
                item(key = "banner") {
                    EditorialBannerCard(message = banner.orEmpty(), onDismiss = viewModel::clearBanner)
                }
            }

            // Compact Branded Header
            item(key = "masthead") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZariWordmark(
                            subtitle = "$dateLine · DAILY EDIT",
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, tokens.goldHairlineBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WbSunny,
                                    contentDescription = "Climate context",
                                    modifier = Modifier.size(14.dp),
                                    tint = tokens.zariGold
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = city,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    ZariOrnamentalDivider()
                }
            }

            // Dominant Editorial Outfit Composition + Visual Alternative Previews
            item(key = "daily_edit") {
                when (val gState = garmentsUi) {
                    is UiState.Loading -> EditorialSkeletonLoading()
                    is UiState.Error -> EditorialErrorState(message = gState.message)
                    is UiState.Success -> {
                        if (dailyOutfits.isEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                EditorialHero(
                                    imageRes = R.drawable.img_zari_atelier,
                                    eyebrow = "ZARI ATELIER",
                                    campaignTag = "NEW SEASON",
                                    headline = "Your daily edition awaits",
                                    subtitle = "Add pieces from your wardrobe or load our 6-piece Indian & contemporary capsule.",
                                    height = 190.dp
                                )
                                EditorialEmptyState(
                                    title = "Build your personal archive",
                                    subtitle = "Every daily outfit is composed strictly from clean, non-laundered items you own.",
                                    primaryLabel = "Add Garment",
                                    onPrimaryClick = onOpenAddGarment,
                                    secondaryLabel = "Load Capsule",
                                    onSecondaryClick = viewModel::seedStarterCapsule
                                )
                            }
                        } else {
                            val safeIndex = selectedIdx.coerceIn(0, dailyOutfits.lastIndex)
                            val activeOutfit = dailyOutfits[safeIndex]
                            val outfitGarments = activeOutfit.garmentIds.mapNotNull { id -> garments.firstOrNull { it.id == id } }

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                AnimatedContent(
                                    targetState = activeOutfit,
                                    transitionSpec = {
                                        val dur = if (tokens.reducedMotion) 0 else 180
                                        fadeIn(tween(dur)) togetherWith fadeOut(tween(dur))
                                    },
                                    label = "today_hero_outfit"
                                ) { outfit ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                                            .border(1.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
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
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 8.dp)
                                            ) {
                                                EditorialTagPill(
                                                    text = outfit.occasion.uppercase(),
                                                    containerColor = tokens.zariGoldContainer,
                                                    contentColor = tokens.onZariGoldContainer,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Text(
                                                    text = "${outfitGarments.size} PCS",
                                                    style = EditorialEyebrowStyle,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                            Surface(
                                                onClick = {
                                                    viewModel.setStudioDraft(outfit.garmentIds, outfit.title, outfit.occasion)
                                                    onOpenStyleStudio()
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.background,
                                                border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                                    Text(
                                                        text = "Open Studio",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = tokens.cobaltAccent,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = outfit.title,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        OutfitCompositionStrip(
                                            garments = outfitGarments,
                                            onItemClick = { garment ->
                                                inspectedOutfit = outfit
                                                inspectedGarment = garment
                                            },
                                            onSwapItemClick = { garment ->
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                viewModel.swapTodayOutfitPiece(outfit, garment)
                                            }
                                        )

                                        // Concise Styling Rationale Row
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
                                                    text = copy.whyThisWorks.uppercase(),
                                                    style = EditorialEyebrowStyle,
                                                    color = tokens.zariGold
                                                )
                                                Text(
                                                    text = outfit.explanation,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.openOutfitPreview(outfit)
                                                onOpenOutfitPreview()
                                            },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                                            border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("today_preview_outfit_btn"),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Icon(Icons.Outlined.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Outfit Preview · Cost & Provenance", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }

                                        // Prominent Action Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    viewModel.markOutfitWornToday(outfit)
                                                },
                                                contentPadding = PaddingValues(horizontal = 4.dp),
                                                modifier = Modifier
                                                    .weight(1.62f)
                                                    .height(48.dp)
                                                    .testTag("today_wore_it_btn"),
                                                shape = MaterialTheme.shapes.medium
                                            ) {
                                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text(copy.woreItToday, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                            }
                                            FilledTonalButton(
                                                onClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    viewModel.saveOutfit(outfit)
                                                },
                                                contentPadding = PaddingValues(horizontal = 4.dp),
                                                modifier = Modifier
                                                    .weight(0.92f)
                                                    .height(48.dp)
                                                    .testTag("today_save_outfit_btn"),
                                                shape = MaterialTheme.shapes.medium
                                            ) {
                                                Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text("Save", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.rejectOutfitRecommendation(outfit, dailyOutfits.size) },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                                contentPadding = PaddingValues(0.dp),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("today_reject_btn"),
                                                shape = MaterialTheme.shapes.medium
                                            ) {
                                                Icon(Icons.Outlined.Close, contentDescription = "Skip this outfit", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }

                                // Visual Alternative Outfits Preview Strip
                                if (dailyOutfits.size > 1) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "ALTERNATIVE LOOKS",
                                                style = EditorialEyebrowStyle,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "${safeIndex + 1} / ${dailyOutfits.size}",
                                                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                                color = tokens.cobaltAccent
                                            )
                                        }
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            itemsIndexed(dailyOutfits, key = { idx, item -> "${item.id}_$idx" }) { idx, look ->
                                                val lookGarments = remember(look.garmentIds, garments) {
                                                    look.garmentIds.mapNotNull { id -> garments.firstOrNull { it.id == id } }.take(2)
                                                }
                                                AlternativeOutfitPreviewCard(
                                                    look = look,
                                                    previewGarments = lookGarments,
                                                    selected = idx == safeIndex,
                                                    onClick = { viewModel.selectTodayRecommendation(idx) }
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

            // Studio & Tool Bar
            item(key = "quick_actions") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        QuickStudioActionChip(
                            icon = Icons.Outlined.Palette,
                            label = copy.styleStudio,
                            onClick = onOpenStyleStudio,
                            testTag = "today_style_studio_btn"
                        )
                    }
                    item {
                        QuickStudioActionChip(
                            icon = Icons.Outlined.CalendarMonth,
                            label = copy.planner,
                            onClick = onOpenPlanner,
                            testTag = "today_planner_btn"
                        )
                    }
                    item {
                        QuickStudioActionChip(
                            icon = Icons.Outlined.Add,
                            label = copy.addGarment,
                            onClick = onOpenAddGarment,
                            testTag = "today_add_garment_btn"
                        )
                    }
                    item {
                        QuickStudioActionChip(
                            icon = Icons.Outlined.AutoStories,
                            label = "Lookbook",
                            onClick = { onOpenLookbook(null) },
                            testTag = "today_lookbook_btn"
                        )
                    }
                    item {
                        QuickStudioActionChip(
                            icon = Icons.Outlined.AutoAwesome,
                            label = copy.askAiSaathi,
                            onClick = onOpenAiSaathi,
                            testTag = "today_ai_saathi_btn"
                        )
                    }
                }
            }

            // Artisan Monograph Lookbook Gallery Entry
            item(key = "today_lookbook_monograph") {
                Surface(
                    onClick = { onOpenLookbook(null) },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_lookbook_teaser")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_lookbook_banarasi),
                            contentDescription = "Zari Artisan Lookbook Monograph",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 68.dp, height = 84.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(0.75.dp, tokens.goldHairlineBorder, RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "ARTISAN LOOKBOOK GALLERY",
                                style = EditorialEyebrowStyle,
                                color = tokens.zariGold
                            )
                            Text(
                                text = "5 Curated Craft Monographs",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Inspect Chanderi zari, Banarasi kadwa silk & Kutch indigo with zoom and share.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Open Artisan Lookbook",
                            tint = tokens.zariGold
                        )
                    }
                }
            }

            // Archive Pulse Ledger
            item(key = "wardrobe_pulse") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EditorialSectionHeader(
                        eyebrow = "ARCHIVE PULSE",
                        title = "Rotation & readiness",
                        actionLabel = "Wardrobe",
                        onActionClick = onOpenWardrobe
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                            .padding(vertical = 16.dp, horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PulseMetric(label = "READY", value = "${analytics.readyToWearCount}", sub = "Clean pieces", modifier = Modifier.weight(1f))
                        VerticalDivider(modifier = Modifier.height(44.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                        PulseMetric(label = "LAUNDRY", value = "${analytics.inLaundryCount}", sub = "Resting", modifier = Modifier.weight(1f).padding(start = 12.dp))
                        VerticalDivider(modifier = Modifier.height(44.dp), thickness = 0.75.dp, color = tokens.hairlineBorder)
                        PulseMetric(
                            label = "AVG CPW",
                            value = if (analytics.averageCostPerWearInr > 0) formatInr(analytics.averageCostPerWearInr) else "—",
                            sub = "Per wear",
                            modifier = Modifier.weight(1f).padding(start = 12.dp)
                        )
                    }
                }
            }

            // Calendar Agenda & Festive Horizon
            item(key = "agenda") {
                val nextFestive = festiveSuggestions.firstOrNull()
                if (plannerEntries.isNotEmpty() || nextFestive != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        EditorialSectionHeader(
                            eyebrow = "CALENDAR & FESTIVE AGENDA",
                            title = "Upcoming celebrations & looks",
                            actionLabel = "Planner",
                            onActionClick = onOpenPlanner
                        )
                        if (nextFestive != null) {
                            Surface(
                                onClick = onOpenPlanner,
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("today_festive_planner_card")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${nextFestive.event.monthDayLabel} · ${nextFestive.event.category.eyebrow}".uppercase(),
                                            style = EditorialEyebrowStyle,
                                            color = tokens.zariGold
                                        )
                                        Text(
                                            text = nextFestive.event.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Suggested: ${nextFestive.curatedTitle} (${nextFestive.readinessPercent}% closet ready)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    EditorialTagPill(
                                        text = "Plan Look",
                                        containerColor = tokens.zariGoldContainer,
                                        contentColor = tokens.onZariGoldContainer
                                    )
                                }
                            }
                        }
                        plannerEntries.take(2).forEach { entry ->
                            AgendaRow(entry = entry, onClick = onOpenPlanner)
                            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                        }
                    }
                }
            }

            // Curated Completions
            item(key = "smart_picks") {
                val gapMatches = smartCatalog.filter { it.fillsGapMessage != null || it.unlockedOutfitsCount >= 2 }.take(2)
                if (gapMatches.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        EditorialSectionHeader(
                            eyebrow = "CURATED COMPLETIONS",
                            title = copy.smartBuyTitle
                        )
                        gapMatches.forEach { analysis ->
                            SmartGapFlatRow(
                                analysis = analysis,
                                onClick = { onOpenProduct(analysis.product.id) }
                            )
                            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlternativeOutfitPreviewCard(
    look: SavedOutfit,
    previewGarments: List<Garment>,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.75.dp,
            color = if (selected) tokens.zariGold else tokens.hairlineBorder
        ),
        modifier = Modifier
            .width(196.dp)
            .defaultMinSize(minHeight = 68.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                previewGarments.forEach { garment ->
                    GarmentVisualThumbnail(
                        garment = garment,
                        modifier = Modifier.size(width = 36.dp, height = 46.dp),
                        cornerRadius = 6.dp
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = look.occasion.substringBefore(" &").uppercase(),
                    style = EditorialEyebrowStyle,
                    color = if (selected) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = look.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickStudioActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, tokens.hairlineBorder),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tokens.cobaltAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun PulseMetric(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.headlineMedium.merge(TabularNumericStyle), color = tokens.cobaltAccent)
        Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AgendaRow(entry: PlannerEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${entry.dateKey} · ${entry.occasion}".uppercase(),
                style = EditorialEyebrowStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(2.dp))
            Text(entry.outfitTitle, style = MaterialTheme.typography.titleMedium)
        }
        EditorialTagPill(text = if (entry.worn) "Worn" else "Planned")
    }
}

@Composable
private fun SmartGapFlatRow(
    analysis: SmartBuyAnalysis,
    onClick: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val bestOffer = analysis.product.variants.firstOrNull()?.lowestPriceOffer
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = analysis.product.imageRes),
            contentDescription = analysis.product.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(70.dp)
                .clip(MaterialTheme.shapes.small)
                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.small)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(analysis.product.brand.uppercase(), style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(analysis.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = analysis.fillsGapMessage ?: "Unlocks ${analysis.unlockedOutfitsCount} outfits with your archive",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.cobaltAccent
            )
            if (bestOffer != null) {
                Text(
                    text = "From ${formatInr(bestOffer.totalPayableInr)} · Demo Catalog",
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
