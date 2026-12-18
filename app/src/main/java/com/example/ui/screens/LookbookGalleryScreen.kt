package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.writeLookbookSpreadImageToCache
import com.example.data.model.ArtisanLookbookSpread
import com.example.data.model.CanonicalProduct
import com.example.data.model.CatalogData
import com.example.data.model.LookbookData
import com.example.domain.SustainabilityEngine
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.SustainabilityBadgePill
import com.example.ui.components.ZariOrnamentalDivider
import com.example.ui.components.ZoomableEditorialPlate
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.ProductPriceTextStyle
import com.example.ui.theme.TabularNumericStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LookbookGalleryScreen(
    initialSpreadId: String? = null,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenDiscoverCollection: (String) -> Unit = {},
    onOpenAiWithOccasion: (String) -> Unit = {}
) {
    val tokens = LocalAtelierTokens.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val spreads = remember { LookbookData.spreads }
    val initialIndex = remember(initialSpreadId) { LookbookData.indexForId(initialSpreadId) }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { spreads.size })

    var currentScale by remember { mutableFloatStateOf(1f) }
    var showNotes by remember { mutableStateOf(true) }
    var isSharing by remember { mutableStateOf(false) }
    var shareStatusBanner by remember { mutableStateOf<String?>(null) }

    val activeSpread = spreads[pagerState.currentPage.coerceIn(0, spreads.lastIndex)]
    val featuredProducts = remember(activeSpread.id) {
        activeSpread.featuredProductIds.mapNotNull { pid ->
            CatalogData.products.firstOrNull { it.id == pid }
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        currentScale = 1f
    }

    BackHandler(enabled = currentScale > 1.05f) {
        currentScale = 1f
    }

    fun launchSpreadShare(spread: ArtisanLookbookSpread, products: List<CanonicalProduct>) {
        if (isSharing) return
        isSharing = true
        scope.launch {
            val imageUri = withContext(Dispatchers.IO) {
                writeLookbookSpreadImageToCache(context, spread.imageRes, spread.id)
            }
            val caption = LookbookData.buildShareCaption(spread, products)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_SUBJECT, "Zari Monograph · ${spread.title}")
                putExtra(Intent.EXTRA_TEXT, caption)
                if (imageUri != null) {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, imageUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                }
            }
            val chooser = Intent.createChooser(sendIntent, "Share Artisan Spread")
            runCatching {
                context.startActivity(chooser)
                shareStatusBanner = "Prepared \"${spread.title}\" for sharing."
            }.onFailure { err ->
                shareStatusBanner = err.localizedMessage ?: "No sharing application available on device."
            }
            isSharing = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Editorial Monograph Masthead
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("lookbook_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back from Lookbook",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "ZARI MONOGRAPH · SPREAD ${activeSpread.spreadNumber} / 0${spreads.size}",
                            style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                            color = tokens.zariGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("lookbook_spread_counter")
                        )
                        Text(
                            text = activeSpread.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showNotes = !showNotes },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("lookbook_toggle_notes_btn")
                    ) {
                        Icon(
                            imageVector = if (showNotes) Icons.Outlined.Fullscreen else Icons.Outlined.FullscreenExit,
                            contentDescription = if (showNotes) "Enter pure exhibition view" else "Show artisan notes",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            launchSpreadShare(activeSpread, featuredProducts)
                        },
                        enabled = !isSharing,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("lookbook_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share artisan editorial spread",
                            tint = tokens.zariGold
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 0.75.dp, color = tokens.goldHairlineBorder)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("lookbook_scroll_container"),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (shareStatusBanner != null) {
                    EditorialBannerCard(
                        message = shareStatusBanner.orEmpty(),
                        onDismiss = { shareStatusBanner = null }
                    )
                }

                // Swipeable High-Resolution Zoomable Spread Pager
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val plateAspect = if (showNotes) 0.78f else 0.68f
                    val plateModifier = if (maxWidth > 540.dp) {
                        Modifier
                            .widthIn(max = 460.dp)
                            .aspectRatio(plateAspect)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(plateAspect)
                    }

                    HorizontalPager(
                        state = pagerState,
                        userScrollEnabled = currentScale <= 1.05f,
                        pageSpacing = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lookbook_pager")
                    ) { page ->
                        val spread = spreads[page]
                        val isCurrent = page == pagerState.currentPage
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(modifier = plateModifier) {
                                ZoomableEditorialPlate(
                                    imageRes = spread.imageRes,
                                    contentDescription = "${spread.title} — ${spread.artisanGuild}",
                                    spreadNumber = spread.spreadNumber,
                                    isActivePage = isCurrent,
                                    scale = if (isCurrent) currentScale else 1f,
                                    onScaleChange = { updated ->
                                        if (isCurrent) currentScale = updated
                                    },
                                    showBottomScrim = true,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("lookbook_plate_${spread.id}")
                                )

                                if (currentScale <= 1.05f) {
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(18.dp)
                                                    .height(2.dp)
                                                    .background(tokens.zariGoldShimmer)
                                            )
                                            Text(
                                                text = spread.chapterEyebrow,
                                                style = EditorialEyebrowStyle,
                                                color = tokens.zariGoldShimmer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = spread.title,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = Color(0xFFF9F6F0),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${spread.artisanGuild} · ${spread.craftRegion}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFE5DFD5),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Exhibition Filmstrip Thumbnail Rail
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MONOGRAPH PLATES · PINCH OR DOUBLE-TAP TO INSPECT WEAVE",
                            style = EditorialEyebrowStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${activeSpread.spreadNumber} / 0${spreads.size}",
                            style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                            color = tokens.zariGold
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                        modifier = Modifier.testTag("lookbook_filmstrip")
                    ) {
                        itemsIndexed(spreads, key = { _, s -> s.id }) { index, spread ->
                            val isSelected = index == pagerState.currentPage
                            Surface(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 0.75.dp,
                                    color = if (isSelected) tokens.zariGold else tokens.hairlineBorder
                                ),
                                modifier = Modifier
                                    .width(92.dp)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("lookbook_thumb_${spread.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                    ) {
                                        Image(
                                            painter = painterResource(id = spread.imageRes),
                                            contentDescription = spread.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            color = Color(0xFF0E0E12).copy(alpha = 0.80f),
                                            shape = RoundedCornerShape(3.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(4.dp)
                                        ) {
                                            Text(
                                                text = spread.spreadNumber,
                                                style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                                                color = if (isSelected) tokens.zariGoldShimmer else Color.White,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = spread.chapterEyebrow.substringBefore("&").trim(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) tokens.zariGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Collapsible Monograph Notes & Featured Catalog Pieces
                AnimatedVisibility(
                    visible = showNotes,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lookbook_monograph_panel")
                    ) {
                        ZariOrnamentalDivider()

                        // Artisan Guild & Craft Story Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                                .border(0.75.dp, tokens.goldHairlineBorder, MaterialTheme.shapes.large)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LocationOn,
                                        contentDescription = null,
                                        tint = tokens.zariGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = activeSpread.craftRegion.uppercase(),
                                        style = EditorialEyebrowStyle,
                                        color = tokens.zariGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                EditorialTagPill(
                                    text = activeSpread.weaveHours,
                                    containerColor = tokens.zariGoldContainer,
                                    contentColor = tokens.onZariGoldContainer
                                )
                            }

                            Text(
                                text = activeSpread.subtitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = activeSpread.editorialStory,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = tokens.cobaltAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Guild Credit: ${activeSpread.artisanGuild}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                activeSpread.craftMaterials.forEach { material ->
                                    EditorialTagPill(
                                        text = material,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Featured Catalog Pieces from this Spread
                        if (featuredProducts.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "FEATURED ARCHIVE PIECES (${featuredProducts.size})",
                                        style = EditorialEyebrowStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Tap to inspect",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.cobaltAccent
                                    )
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    itemsIndexed(featuredProducts, key = { _, p -> p.id }) { _, product ->
                                        LookbookFeaturedProductCard(
                                            product = product,
                                            onClick = { onOpenProduct(product.id) },
                                            modifier = Modifier.testTag("lookbook_product_${product.id}")
                                        )
                                    }
                                }
                            }
                        }

                        // Monograph Actions: Explore Collection + Style With Zari AI + Share Spread
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOpenDiscoverCollection(activeSpread.collectionId) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lookbook_explore_collection_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Shop Craft Edit", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenAiWithOccasion(activeSpread.suggestedOccasion) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                                border = BorderStroke(1.dp, tokens.goldHairlineBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("lookbook_style_ai_btn"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Style This Vibe", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LookbookFeaturedProductCard(
    product: CanonicalProduct,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val lowestOffer = product.variants.firstOrNull()?.lowestPriceOffer
    val ecoRating = remember(product) { SustainabilityEngine.evaluateProduct(product) }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, tokens.goldHairlineBorder),
        modifier = modifier.width(196.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
            ) {
                Image(
                    painter = painterResource(id = product.imageRes),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                SustainabilityBadgePill(
                    rating = ecoRating,
                    compact = true,
                    overlaySurface = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                )
            }
            Column(
                modifier = Modifier.padding(11.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = product.brand.uppercase(),
                        style = EditorialEyebrowStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (product.verifiedBrand) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = "Verified brand",
                            tint = tokens.zariGold,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (lowestOffer != null) {
                    Text(
                        text = formatInr(lowestOffer.totalPayableInr),
                        style = ProductPriceTextStyle.copy(fontSize = MaterialTheme.typography.titleSmall.fontSize),
                        color = tokens.cobaltAccent
                    )
                }
            }
        }
    }
}
