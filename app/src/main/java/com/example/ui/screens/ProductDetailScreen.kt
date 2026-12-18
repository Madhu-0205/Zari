package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.isSafeExternalHttpsUrl
import com.example.data.model.CatalogData
import com.example.data.model.SmartBuyVerdict
import com.example.domain.OutfitEngine
import com.example.domain.SustainabilityEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.PriceHistoryCanvasChart
import com.example.ui.components.SellerOfferRow
import com.example.ui.components.StyleRecommendationBlock
import com.example.ui.components.SustainabilityBadgePill
import com.example.ui.components.SustainabilityScorecard
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.ProductPriceTextStyle
import com.example.ui.theme.TabularNumericStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tokens = LocalAtelierTokens.current
    val context = LocalContext.current
    val product = remember(productId) { CatalogData.products.firstOrNull { it.id == productId } }
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val wishlistUi by viewModel.wishlistState.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(productId) {
        if (product != null) viewModel.markProductViewed(product.id)
    }

    val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
    val profile = (profileUi as? UiState.Success)?.data
    val wishlistEntry = (wishlistUi as? UiState.Success)?.data?.firstOrNull { it.productId == productId }

    var selectedVariantIndex by remember { mutableIntStateOf(0) }
    var zoomExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = "SMART BUY CATALOG",
                title = product?.brand ?: "Catalog Piece",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                EditorialEmptyState(
                    eyebrow = "CATALOG REFERENCE",
                    title = "Catalog piece not found",
                    subtitle = "This demo catalog item is unavailable or no longer listed.",
                    primaryLabel = "Back to Discover",
                    onPrimaryClick = onBack,
                    modifier = Modifier.widthIn(max = 480.dp)
                )
            }
            return@Scaffold
        }

        val galleryImages = remember(product) {
            product.galleryRes.ifEmpty { listOf(product.imageRes) }
        }
        val pagerState = rememberPagerState(pageCount = { galleryImages.size })

        val variant = product.variants[selectedVariantIndex.coerceIn(0, product.variants.lastIndex)]
        val lowestOffer = variant.lowestPriceOffer
        val bestOverallOffer = variant.bestOverallOffer
        val smartAnalysis = remember(product, garments, profile) {
            OutfitEngine.analyzeSmartBuy(product, garments, profile)
        }
        val ecoRating = remember(product) {
            SustainabilityEngine.evaluateProduct(product)
        }

        val defaultTargetPrice = (lowestOffer?.totalPayableInr ?: 5000L) - 500L
        var targetPriceInput by remember(wishlistEntry, lowestOffer) {
            mutableStateOf((wishlistEntry?.targetPriceInr ?: defaultTargetPrice.coerceAtLeast(500L)).toString())
        }
        var alertEnabled by remember(wishlistEntry) { mutableStateOf(wishlistEntry?.alertEnabled ?: false) }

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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (banner != null) {
                    item(key = "product_banner") {
                        EditorialBannerCard(message = banner.orEmpty(), onDismiss = viewModel::clearBanner)
                    }
                }

                // Multi-angle Image Gallery with Pager & Inspect Toggle
                item(key = "product_gallery") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (zoomExpanded) 410.dp else 296.dp)
                                    .clip(MaterialTheme.shapes.large)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                            ) { page ->
                                Image(
                                    painter = painterResource(id = galleryImages[page]),
                                    contentDescription = "${product.name} editorial view ${page + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { zoomExpanded = !zoomExpanded }
                                )
                            }

                            EditorialTagPill(
                                text = "${pagerState.currentPage + 1} / ${galleryImages.size}",
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            )

                            Surface(
                                onClick = { zoomExpanded = !zoomExpanded },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.ZoomIn, contentDescription = "Toggle image zoom", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(if (zoomExpanded) "Compact" else "Inspect", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (galleryImages.size > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                repeat(galleryImages.size) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp)
                                            .size(if (pagerState.currentPage == idx) 8.dp else 6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (pagerState.currentPage == idx) tokens.cobaltAccent
                                                else tokens.hairlineBorder
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // Editorial Specifications + Demo Catalog Disclosure
                item(key = "product_specs") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(product.brand.uppercase(), style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                            if (product.verifiedBrand) {
                                Icon(Icons.Outlined.Verified, contentDescription = "Demo verified reference", tint = tokens.cobaltAccent, modifier = Modifier.size(15.dp))
                            }
                            EditorialTagPill(
                                text = "DEMO CATALOG · AFFILIATE",
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(product.name, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.testTag("product_provenance_pills")
                        ) {
                            SustainabilityBadgePill(rating = ecoRating)
                            if (product.isSustainable) {
                                EditorialTagPill(
                                    text = "ARTISAN & SUSTAINABLE",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = tokens.cobaltAccent
                                )
                            }
                            if (product.isDirectToConsumer) {
                                EditorialTagPill(
                                    text = "INDIAN D2C LABEL",
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (product.craftOrigin.isNotBlank()) {
                                EditorialTagPill(
                                    text = product.craftOrigin.uppercase(),
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(product.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Material: ${product.material}", style = MaterialTheme.typography.bodySmall)
                        Text("Size Guide: ${product.sizeGuide}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(Modifier.height(6.dp))
                        Text("SELECT SIZE & CONDITION", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            product.variants.forEachIndexed { idx, v ->
                                EditorialSelectableChip(
                                    label = "${v.sizeLabel} · ${v.condition.label}",
                                    selected = selectedVariantIndex == idx,
                                    onClick = { selectedVariantIndex = idx }
                                )
                            }
                        }
                    }
                }

                // Lowest Price vs Best Overall Summary
                if (lowestOffer != null || bestOverallOffer != null) {
                    item(key = "product_price_summary") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (lowestOffer != null) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("LOWEST PRICE", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = formatInr(lowestOffer.totalPayableInr),
                                        style = ProductPriceTextStyle,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(lowestOffer.sellerName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (bestOverallOffer != null) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.medium)
                                        .border(1.5.dp, tokens.cobaltAccent, MaterialTheme.shapes.medium)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("BEST OVERALL", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                                    Text(
                                        text = formatInr(bestOverallOffer.totalPayableInr),
                                        style = ProductPriceTextStyle,
                                        color = tokens.cobaltAccent
                                    )
                                    Text(
                                        text = "${bestOverallOffer.sellerName} · ${bestOverallOffer.deliveryDaysMin}–${bestOverallOffer.deliveryDaysMax}d",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // Multi-Seller Offers Comparison
                item(key = "product_offers_header") {
                    EditorialSectionHeader(
                        eyebrow = "EXTERNAL AFFILIATE SELLERS",
                        title = "Compare Offers (${variant.offers.size})"
                    )
                }

                items(variant.offers, key = { it.offerId }) { offer ->
                    SellerOfferRow(
                        offer = offer,
                        isBestOverall = offer.offerId == bestOverallOffer?.offerId,
                        isLowest = offer.offerId == lowestOffer?.offerId,
                        onOpenAffiliate = {
                            if (!isSafeExternalHttpsUrl(offer.affiliateUrl)) {
                                viewModel.showBanner("Blocked unsafe external link for ${offer.sellerName}.")
                            } else {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(offer.affiliateUrl.trim()))
                                    context.startActivity(intent)
                                }.onFailure {
                                    viewModel.showBanner("Unable to open ${offer.sellerName} in external browser.")
                                }
                            }
                        }
                    )
                }

                // Price History Chart
                if (product.priceHistory.size >= 2) {
                    item(key = "product_price_history") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            EditorialSectionHeader(
                                eyebrow = "MARKETPLACE TREND",
                                title = "4-Month Price History"
                            )
                            PriceHistoryCanvasChart(
                                points = product.priceHistory,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(144.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                product.priceHistory.forEach { pt ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(pt.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatInr(pt.priceInr), style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle))
                                    }
                                }
                            }
                        }
                    }
                }

                // Smart Buy Wardrobe Engine Verdict & Compatibility
                item(key = "product_smart_buy") {
                    val verdictPillContainer = when (smartAnalysis.verdict) {
                        SmartBuyVerdict.WORTH_BUYING -> MaterialTheme.colorScheme.primary
                        SmartBuyVerdict.CONSIDER_WAIT -> MaterialTheme.colorScheme.surfaceContainer
                        SmartBuyVerdict.SKIP_DUPLICATE -> tokens.vermilionCampaign
                    }
                    val verdictPillContent = when (smartAnalysis.verdict) {
                        SmartBuyVerdict.WORTH_BUYING -> MaterialTheme.colorScheme.onPrimary
                        SmartBuyVerdict.CONSIDER_WAIT -> MaterialTheme.colorScheme.onSurface
                        SmartBuyVerdict.SKIP_DUPLICATE -> Color.White
                    }
                    val verdictLabel = when (smartAnalysis.verdict) {
                        SmartBuyVerdict.WORTH_BUYING -> "WORTH BUYING · ${smartAnalysis.utilityScore}"
                        SmartBuyVerdict.CONSIDER_WAIT -> "CONSIDER / WAIT · ${smartAnalysis.utilityScore}"
                        SmartBuyVerdict.SKIP_DUPLICATE -> "SKIP / DUPLICATE · ${smartAnalysis.utilityScore}"
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SMART BUY VERDICT", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                            EditorialTagPill(
                                text = verdictLabel,
                                containerColor = verdictPillContainer,
                                contentColor = verdictPillContent
                            )
                        }

                        StyleRecommendationBlock(
                            eyebrow = smartAnalysis.verdictHeadline,
                            body = smartAnalysis.verdictDetail.ifBlank {
                                "Unlocks ${smartAnalysis.unlockedOutfitsCount} outfit combination(s) with ${smartAnalysis.compatibleGarments.size} owned piece(s)."
                            },
                            note = smartAnalysis.fillsGapMessage
                        )

                        if (smartAnalysis.duplicateWarning != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = tokens.vermilionCampaign, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(smartAnalysis.duplicateWarning, style = MaterialTheme.typography.bodySmall, color = tokens.vermilionCampaign)
                            }
                        }

                        if (smartAnalysis.preferenceMatchReasons.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                smartAnalysis.preferenceMatchReasons.forEach { reason ->
                                    Text("• $reason", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        if (smartAnalysis.compatibleGarments.isNotEmpty()) {
                            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                            Text("PAIRS WITH YOUR ARCHIVE", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(smartAnalysis.compatibleGarments.take(6), key = { it.id }) { g ->
                                    Column(modifier = Modifier.width(84.dp)) {
                                        GarmentVisualThumbnail(garment = g, modifier = Modifier.size(84.dp), cornerRadius = 10.dp)
                                        Spacer(Modifier.height(4.dp))
                                        Text(g.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // Sustainability Rating & Traceability Audit
                item(key = "product_eco_audit") {
                    SustainabilityScorecard(
                        rating = ecoRating,
                        eyebrow = "APPAREL ECO AUDIT",
                        testTagPrefix = "product"
                    )
                }

                // Wishlist & Price-Drop Alert
                item(key = "product_wishlist") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = tokens.cobaltAccent)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Price-Drop Alert", style = MaterialTheme.typography.titleMedium)
                                    Text("Save to wishlist & monitor target price", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Switch(
                                checked = alertEnabled,
                                onCheckedChange = { alertEnabled = it }
                            )
                        }

                        OutlinedTextField(
                            value = targetPriceInput,
                            onValueChange = { targetPriceInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Target Alert Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )

                        val isWishlisted = wishlistEntry != null
                        Button(
                            onClick = {
                                val target = targetPriceInput.toLongOrNull() ?: defaultTargetPrice
                                viewModel.toggleWishlist(
                                    product = product,
                                    variantLabel = "${variant.sizeLabel} · ${variant.colorName}",
                                    currentBestPriceInr = lowestOffer?.totalPayableInr ?: 0L,
                                    targetPriceInr = target,
                                    alertEnabled = if (isWishlisted && !alertEnabled) false else true
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("product_wishlist_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (isWishlisted) "Update Wishlist & Alert" else "Save to Wishlist & Track Price")
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
