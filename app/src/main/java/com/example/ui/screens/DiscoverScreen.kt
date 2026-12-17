package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.CatalogData
import com.example.data.model.CatalogSort
import com.example.data.model.MarketplaceCategory
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.EditorialBottomSheet
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialHero
import com.example.ui.components.EditorialSearchField
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.FashionCollectionTile
import com.example.ui.components.ProductEditorialCard
import com.example.ui.components.ProductGridTile
import com.example.ui.components.formatInr
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle

private val aestheticsFilterList = listOf("Quiet Luxury", "Indo-Western", "Minimalist", "Streetwear", "Heritage Ethnic")
private val commonSizeChips = listOf("S", "M", "L", "UK 9", "38", "40", "Free")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    viewModel: MainViewModel,
    onOpenProduct: (String) -> Unit,
    onOpenWishlist: () -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val filter by viewModel.discoverFilter.collectAsStateWithLifecycle()
    val smartCatalog by viewModel.smartCatalogAnalyses.collectAsStateWithLifecycle()
    val recentIds by viewModel.recentlyViewedProductIds.collectAsStateWithLifecycle()
    val wishlistUi by viewModel.wishlistState.collectAsStateWithLifecycle()
    val wishlistCount = (wishlistUi as? UiState.Success)?.data?.size ?: 0

    var showFiltersSheet by remember { mutableStateOf(false) }

    val availableBrands = remember { CatalogData.products.map { it.brand }.distinct().sorted() }
    val activeFilterCount = listOfNotNull(
        filter.aesthetic,
        filter.brand,
        filter.sizeQuery,
        filter.collectionId,
        filter.maxPriceInr?.let { "price" },
        if (filter.sustainableOnly) "sust" else null,
        if (filter.directToConsumerOnly) "d2c" else null,
        if (filter.trendingOnly) "trend" else null,
        if (filter.category != MarketplaceCategory.ALL) "cat" else null
    ).size

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val columnCount = when {
            maxWidth >= 720.dp -> 3
            maxWidth >= 360.dp -> 2
            else -> 1
        }
        val productRows = remember(smartCatalog, columnCount) {
            if (columnCount > 1) smartCatalog.chunked(columnCount) else emptyList()
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Controls: Title + Wishlist + Search + Filters + Category Navigation
            item(key = "discover_top_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SMART BUY",
                                style = EditorialEyebrowStyle,
                                color = tokens.vermilionCampaign
                            )
                            Text(
                                text = "Discover",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Surface(
                            onClick = onOpenWishlist,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.75.dp, tokens.hairlineBorder),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Wishlist",
                                    modifier = Modifier.size(16.dp),
                                    tint = tokens.cobaltAccent
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Tracked ($wishlistCount)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditorialSearchField(
                            value = filter.query,
                            onValueChange = { q ->
                                viewModel.updateDiscoverFilter { it.copy(query = q) }
                            },
                            placeholder = "Search kurtas, sneakers, watches...",
                            modifier = Modifier
                                .weight(1f)
                                .testTag("discover_search_input")
                        )
                        OutlinedButton(
                            onClick = { showFiltersSheet = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                            border = BorderStroke(1.dp, if (activeFilterCount > 0) tokens.cobaltAccent else tokens.hairlineBorder),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("discover_filters_btn"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = "Open catalog filters", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (activeFilterCount > 0) "Filters ($activeFilterCount)" else "Filters")
                        }
                    }

                    if (activeFilterCount > 0) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            filter.collectionId?.let { colId ->
                                val colTitle = CatalogData.collections.firstOrNull { it.id == colId }?.tag ?: "Curated Edit"
                                item("active_collection") {
                                    ActiveRemovablePill(colTitle) {
                                        viewModel.updateDiscoverFilter { it.copy(collectionId = null) }
                                    }
                                }
                            }
                            if (filter.trendingOnly) {
                                item("active_trending") {
                                    ActiveRemovablePill("Trending Drops") {
                                        viewModel.updateDiscoverFilter { it.copy(trendingOnly = false) }
                                    }
                                }
                            }
                            if (filter.directToConsumerOnly) {
                                item("active_d2c") {
                                    ActiveRemovablePill("D2C Direct Brands") {
                                        viewModel.updateDiscoverFilter { it.copy(directToConsumerOnly = false) }
                                    }
                                }
                            }
                            filter.brand?.let { brand ->
                                item("active_brand") {
                                    ActiveRemovablePill("Brand: $brand") {
                                        viewModel.updateDiscoverFilter { it.copy(brand = null) }
                                    }
                                }
                            }
                            filter.maxPriceInr?.let { cap ->
                                item("active_price") {
                                    ActiveRemovablePill("Under ${formatInr(cap)}") {
                                        viewModel.updateDiscoverFilter { it.copy(maxPriceInr = null) }
                                    }
                                }
                            }
                            filter.sizeQuery?.let { size ->
                                item("active_size") {
                                    ActiveRemovablePill("Size: $size") {
                                        viewModel.updateDiscoverFilter { it.copy(sizeQuery = null) }
                                    }
                                }
                            }
                            filter.aesthetic?.let { aes ->
                                item("active_aes") {
                                    ActiveRemovablePill(aes) {
                                        viewModel.updateDiscoverFilter { it.copy(aesthetic = null) }
                                    }
                                }
                            }
                            if (filter.sustainableOnly) {
                                item("active_sust") {
                                    ActiveRemovablePill("Artisan & Eco") {
                                        viewModel.updateDiscoverFilter { it.copy(sustainableOnly = false) }
                                    }
                                }
                            }
                            item("clear_all") {
                                TextButton(
                                    onClick = viewModel::clearDiscoverFilters,
                                    colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Reset all")
                                }
                            }
                        }
                    }

                    // One-Tap Smart Marketplace Discovery Pills (Trending, Artisan Craft, D2C)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("discover_quick_pills_row")
                    ) {
                        item("pill_trending") {
                            EditorialSelectableChip(
                                label = "Trending",
                                selected = filter.trendingOnly,
                                onClick = {
                                    viewModel.updateDiscoverFilter { it.copy(trendingOnly = !it.trendingOnly) }
                                },
                                modifier = Modifier.testTag("discover_pill_trending")
                            )
                        }
                        item("pill_sustainable") {
                            EditorialSelectableChip(
                                label = "Artisan & Eco",
                                selected = filter.sustainableOnly,
                                onClick = {
                                    viewModel.updateDiscoverFilter { it.copy(sustainableOnly = !it.sustainableOnly) }
                                },
                                modifier = Modifier.testTag("discover_pill_sustainable")
                            )
                        }
                        item("pill_d2c") {
                            EditorialSelectableChip(
                                label = "D2C Brands",
                                selected = filter.directToConsumerOnly,
                                onClick = {
                                    viewModel.updateDiscoverFilter {
                                        it.copy(directToConsumerOnly = !it.directToConsumerOnly)
                                    }
                                },
                                modifier = Modifier.testTag("discover_pill_d2c")
                            )
                        }
                        item("pill_under8k") {
                            EditorialSelectableChip(
                                label = "Under ₹8,000",
                                selected = filter.maxPriceInr == 8000L,
                                onClick = {
                                    viewModel.updateDiscoverFilter {
                                        it.copy(maxPriceInr = if (it.maxPriceInr == 8000L) null else 8000L)
                                    }
                                },
                                modifier = Modifier.testTag("discover_pill_under8k")
                            )
                        }
                    }

                    // Category Navigation right at top
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MarketplaceCategory.entries, key = { it.name }) { cat ->
                            EditorialSelectableChip(
                                label = cat.label,
                                selected = filter.category == cat,
                                onClick = { viewModel.updateDiscoverFilter { it.copy(category = cat) } }
                            )
                        }
                    }
                }
            }

            // Single Compact Editorial Campaign Banner
            item(key = "discover_campaign_banner") {
                EditorialHero(
                    imageRes = R.drawable.img_hero_ethnic,
                    eyebrow = "WARDROBE COMPATIBILITY EDIT",
                    campaignTag = "SEASONAL DROP",
                    headline = "Tailored for Your Archive",
                    subtitle = "Ranked by outfits unlocked across your existing pieces.",
                    height = 148.dp,
                    cornerRadius = 14.dp
                )
            }

            // Compact Results Bar with Subtle Honest Demo Catalog & Affiliate Disclosure
            item(key = "discover_results_count") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${smartCatalog.size} PERSONALIZED MATCHES",
                            style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                            color = tokens.cobaltAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Text(
                            text = "Demo · Affiliate",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                }
            }

            // Personalized 2-Column Product Grid Immediately After Banner
            if (smartCatalog.isEmpty()) {
                item(key = "discover_empty") {
                    EditorialEmptyState(
                        title = "No catalog matches",
                        subtitle = "No demo catalog listings match your current search, brand, size, or budget filter.",
                        primaryLabel = "Reset Filters",
                        onPrimaryClick = viewModel::clearDiscoverFilters
                    )
                }
            } else if (columnCount == 1) {
                items(smartCatalog, key = { it.product.id }) { analysis ->
                    ProductEditorialCard(
                        analysis = analysis,
                        onClick = {
                            if (filter.query.isNotBlank()) {
                                viewModel.recordDiscoverSearch(filter.query)
                            }
                            onOpenProduct(analysis.product.id)
                        },
                        modifier = Modifier.testTag("discover_product_${analysis.product.id}")
                    )
                }
            } else {
                items(productRows, key = { row -> row.joinToString("_") { it.product.id } }) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { analysis ->
                            ProductGridTile(
                                analysis = analysis,
                                onClick = {
                                    if (filter.query.isNotBlank()) {
                                        viewModel.recordDiscoverSearch(filter.query)
                                    }
                                    onOpenProduct(analysis.product.id)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("discover_product_${analysis.product.id}")
                            )
                        }
                        repeat(columnCount - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Curated Indian Apparel, Artisan Craft & D2C Spotlights
            item(key = "discover_curated_collections") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .testTag("discover_collections_section")
                ) {
                    EditorialSectionHeader(
                        eyebrow = "CURATED SPOTLIGHTS",
                        title = "Artisan & Trending Edits"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("discover_collections_row")
                    ) {
                        items(CatalogData.collections, key = { it.id }) { collection ->
                            FashionCollectionTile(
                                collection = collection,
                                onClick = {
                                    viewModel.updateDiscoverFilter { prev ->
                                        val nextCollection = if (prev.collectionId == collection.id) null else collection.id
                                        prev.copy(
                                            collectionId = nextCollection,
                                            category = if (nextCollection != null) MarketplaceCategory.ALL else prev.category
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("discover_collection_${collection.id}")
                            )
                        }
                    }
                }
            }

            // Recently Viewed at Bottom (if any)
            if (recentIds.isNotEmpty()) {
                item(key = "discover_recent_viewed") {
                    val recents = recentIds.mapNotNull { id -> CatalogData.products.firstOrNull { it.id == id } }
                    if (recents.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("RECENTLY VIEWED", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(recents, key = { it.id }) { prod ->
                                    Row(
                                        modifier = Modifier
                                            .width(192.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                                            .clickable { onOpenProduct(prod.id) }
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = prod.imageRes),
                                            contentDescription = prod.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(prod.brand, style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                            Text(
                                                text = prod.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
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
            }

            item(key = "discover_disclosure_footer") {
                Text(
                    text = "Demo catalog pricing and external affiliate links are informational; no checkout occurs in-app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )
            }
        }
    }

    if (showFiltersSheet) {
        EditorialBottomSheet(
            onDismissRequest = { showFiltersSheet = false },
            eyebrow = "ATELIER FILTERS",
            title = "Refine Catalog",
            headerAction = {
                TextButton(
                    onClick = viewModel::clearDiscoverFilters,
                    colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent)
                ) {
                    Text("Clear All")
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SORT ORDER", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CatalogSort.entries.forEach { sort ->
                            val label = when (sort) {
                                CatalogSort.SMART_MATCH -> "Smart Match"
                                CatalogSort.PRICE_LOW_HIGH -> "Price Low–High"
                                CatalogSort.PRICE_HIGH_LOW -> "Price High–Low"
                            }
                            EditorialSelectableChip(
                                label = label,
                                selected = filter.sort == sort,
                                onClick = { viewModel.updateDiscoverFilter { it.copy(sort = sort) } }
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("BUDGET CEILING", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf<Long?>(null, 5000L, 8000L, 10000L, 15000L).forEach { cap ->
                            val label = if (cap == null) "Any Price" else "Under ${formatInr(cap)}"
                            EditorialSelectableChip(
                                label = label,
                                selected = filter.maxPriceInr == cap,
                                onClick = { viewModel.updateDiscoverFilter { it.copy(maxPriceInr = cap) } }
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DESIGNER / BRAND", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            EditorialSelectableChip(
                                label = "All Brands",
                                selected = filter.brand == null,
                                onClick = { viewModel.updateDiscoverFilter { it.copy(brand = null) } }
                            )
                        }
                        items(availableBrands) { brand ->
                            EditorialSelectableChip(
                                label = brand,
                                selected = filter.brand == brand,
                                onClick = {
                                    viewModel.updateDiscoverFilter {
                                        it.copy(brand = if (it.brand == brand) null else brand)
                                    }
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SIZE AVAILABILITY", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        commonSizeChips.forEach { size ->
                            EditorialSelectableChip(
                                label = size,
                                selected = filter.sizeQuery.equals(size, true),
                                onClick = {
                                    viewModel.updateDiscoverFilter {
                                        it.copy(sizeQuery = if (it.sizeQuery.equals(size, true)) null else size)
                                    }
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AESTHETIC", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        aestheticsFilterList.forEach { aes ->
                            EditorialSelectableChip(
                                label = aes,
                                selected = filter.aesthetic == aes,
                                onClick = {
                                    viewModel.updateDiscoverFilter {
                                        it.copy(aesthetic = if (it.aesthetic == aes) null else aes)
                                    }
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Artisanal / Sustainable Only", style = MaterialTheme.typography.titleSmall)
                        Text("Handloom weaves & low-impact fabrics", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = filter.sustainableOnly,
                        onCheckedChange = { checked -> viewModel.updateDiscoverFilter { it.copy(sustainableOnly = checked) } }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Direct-to-Consumer (D2C) Only", style = MaterialTheme.typography.titleSmall)
                        Text("Homegrown Indian ateliers & direct labels", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = filter.directToConsumerOnly,
                        onCheckedChange = { checked -> viewModel.updateDiscoverFilter { it.copy(directToConsumerOnly = checked) } }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Trending Drops Only", style = MaterialTheme.typography.titleSmall)
                        Text("Seasonal Indian festive, street & craft edits", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(10.dp))
                    Switch(
                        checked = filter.trendingOnly,
                        onCheckedChange = { checked -> viewModel.updateDiscoverFilter { it.copy(trendingOnly = checked) } }
                    )
                }
            }

            HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
            Button(
                onClick = { showFiltersSheet = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Show ${smartCatalog.size} Result(s)")
            }
        }
    }
}

@Composable
private fun ActiveRemovablePill(
    label: String,
    onRemove: () -> Unit
) {
    Surface(
        onClick = onRemove,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(0.75.dp, LocalAtelierTokens.current.hairlineBorder),
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Icon(Icons.Outlined.Close, contentDescription = "Remove $label filter", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
