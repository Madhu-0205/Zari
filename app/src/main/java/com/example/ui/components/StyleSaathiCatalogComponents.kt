package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EditorialCollection
import com.example.data.model.PricePoint
import com.example.data.model.SellerOffer
import com.example.data.model.SmartBuyAnalysis
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.ProductPriceTextStyle
import com.example.ui.theme.TabularNumericStyle

@Composable
fun EditorialSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = tokens.cobaltAccent,
            unfocusedBorderColor = tokens.hairlineBorder
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun FashionCollectionTile(
    collection: EditorialCollection,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .width(280.dp)
            .height(214.dp)
            .editorialPressScale(interactionSource, tokens.reducedMotion)
            .clip(MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = collection.imageRes),
            contentDescription = collection.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to tokens.editorialScrimTop,
                        0.40f to Color(0xFF101014).copy(alpha = 0.25f),
                        0.72f to Color(0xFF101014).copy(alpha = 0.78f),
                        1.0f to Color(0xFF101014).copy(alpha = 0.94f)
                    )
                )
        )
        Surface(
            color = tokens.vermilionCampaign,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
        ) {
            Text(
                text = collection.tag.uppercase(),
                style = EditorialEyebrowStyle,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = collection.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color(0xFFF8F7F5),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = collection.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE0E0EA),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PriceDisplay(
    amountInr: Long,
    label: String? = null,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label.uppercase(),
                style = EditorialEyebrowStyle,
                color = if (highlight) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = formatInr(amountInr),
            style = if (highlight) ProductPriceTextStyle else MaterialTheme.typography.titleLarge.merge(TabularNumericStyle),
            color = if (highlight) tokens.cobaltAccent else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ProductGridTile(
    analysis: SmartBuyAnalysis,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val product = analysis.product
    val lowestOffer = product.variants.firstOrNull()?.lowestPriceOffer
    val offerCount = product.variants.sumOf { it.offers.size }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .editorialPressScale(interactionSource, tokens.reducedMotion)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.84f)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(0.5.dp, tokens.hairlineBorder),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = "FIT ${analysis.utilityScore}",
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                    color = tokens.cobaltAccent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
            if (product.isSustainable) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(0.5.dp, tokens.cobaltAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "ECO CRAFT",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.cobaltAccent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            } else if (product.isTrending) {
                Surface(
                    color = tokens.vermilionCampaign.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "TRENDING",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
            if (analysis.duplicateWarning != null) {
                Surface(
                    color = tokens.vermilionCampaign,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "SIMILAR OWNED",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                        contentDescription = "Demo catalog verified reference",
                        tint = tokens.cobaltAccent,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+${analysis.unlockedOutfitsCount} outfits · $offerCount offer(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (lowestOffer != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatInr(lowestOffer.totalPayableInr),
                    style = ProductPriceTextStyle.copy(fontSize = 18.sp, lineHeight = 22.sp),
                    color = tokens.cobaltAccent
                )
            }
        }
    }
}

@Composable
fun ProductEditorialCard(
    analysis: SmartBuyAnalysis,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val product = analysis.product
    val lowestOffer = product.variants.firstOrNull()?.lowestPriceOffer
    val offerCount = product.variants.sumOf { it.offers.size }
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .editorialPressScale(interactionSource, tokens.reducedMotion)
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(106.dp)
                    .height(132.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                            contentDescription = "Demo catalog verified reference",
                            tint = tokens.cobaltAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (product.isSustainable) {
                        EditorialTagPill(
                            text = "ECO CRAFT",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = tokens.cobaltAccent
                        )
                    } else if (product.isDirectToConsumer) {
                        EditorialTagPill(
                            text = "D2C",
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (product.craftOrigin.isNotBlank()) {
                        "${product.craftOrigin} · ${product.material}"
                    } else {
                        product.material
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (lowestOffer != null) {
                        Text(
                            text = formatInr(lowestOffer.totalPayableInr),
                            style = ProductPriceTextStyle.copy(fontSize = 19.sp, lineHeight = 23.sp),
                            color = tokens.cobaltAccent
                        )
                        Text(
                            text = "$offerCount offer(s)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                .border(0.75.dp, tokens.hairlineBorder, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = tokens.cobaltAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (analysis.duplicateWarning != null) {
                        analysis.duplicateWarning
                    } else {
                        "Pairs with ${analysis.compatibleGarments.size} owned · Unlocks ${analysis.unlockedOutfitsCount} outfits"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (analysis.duplicateWarning != null) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.width(8.dp))
            EditorialTagPill(text = "FIT ${analysis.utilityScore}")
        }
        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
    }
}

@Composable
fun SellerOfferRow(
    offer: SellerOffer,
    isBestOverall: Boolean,
    isLowest: Boolean,
    onOpenAffiliate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(
                width = if (isBestOverall) 1.5.dp else 0.75.dp,
                color = if (isBestOverall) tokens.cobaltAccent else tokens.hairlineBorder,
                shape = MaterialTheme.shapes.medium
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(offer.sellerName, style = MaterialTheme.typography.titleMedium)
                    val isDirectSeller = offer.sellerName.endsWith("Official") ||
                        offer.sellerName.endsWith("Atelier") ||
                        offer.sellerName.endsWith("Direct") ||
                        offer.sellerName.endsWith("House")
                    if (isBestOverall) {
                        EditorialTagPill(
                            text = "BEST OVERALL",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    } else if (isLowest) {
                        EditorialTagPill(text = "LOWEST")
                    }
                    if (isDirectSeller) {
                        EditorialTagPill(
                            text = "D2C DIRECT",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = tokens.cobaltAccent
                        )
                    }
                    if (offer.sponsored) {
                        EditorialTagPill(
                            text = "SPONSORED",
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = "${offer.listingFreshness} · Delivery ${offer.deliveryDaysMin}–${offer.deliveryDaysMax} days · ${offer.returnPolicy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            PriceDisplay(
                amountInr = offer.totalPayableInr,
                label = if (offer.shippingFeeInr == 0L) "Free Ship" else "+${formatInr(offer.shippingFeeInr)}",
                highlight = isBestOverall || isLowest
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Star,
                    contentDescription = null,
                    tint = tokens.cobaltAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("${offer.sellerReliability}", style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle))
                Text(
                    text = if (offer.inStock) " · In Stock · Affiliate" else " · Out of Stock",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isBestOverall) {
                Button(
                    onClick = onOpenAffiliate,
                    enabled = offer.inStock,
                    modifier = Modifier.height(48.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Visit Seller")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open external seller link", modifier = Modifier.size(16.dp))
                }
            } else {
                OutlinedButton(
                    onClick = onOpenAffiliate,
                    enabled = offer.inStock,
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    modifier = Modifier.height(48.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Visit Seller")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open external seller link", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun PriceHistoryCanvasChart(
    points: List<PricePoint>,
    modifier: Modifier = Modifier
) {
    val lineColor = LocalAtelierTokens.current.cobaltAccent
    val dotColor = LocalAtelierTokens.current.vermilionCampaign
    val gridColor = LocalAtelierTokens.current.hairlineBorder

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minPrice = points.minOf { it.priceInr }.toFloat()
        val maxPrice = points.maxOf { it.priceInr }.toFloat()
        val range = (maxPrice - minPrice).coerceAtLeast(100f)

        val leftPad = 16f
        val rightPad = size.width - 16f
        val topPad = 16f
        val bottomPad = size.height - 16f
        val chartW = (rightPad - leftPad).coerceAtLeast(1f)
        val chartH = (bottomPad - topPad).coerceAtLeast(1f)

        drawLine(color = gridColor, start = Offset(leftPad, bottomPad), end = Offset(rightPad, bottomPad), strokeWidth = 2f)
        drawLine(color = gridColor.copy(alpha = 0.55f), start = Offset(leftPad, topPad + chartH / 2f), end = Offset(rightPad, topPad + chartH / 2f), strokeWidth = 1.5f)

        val coords = points.mapIndexed { index, pt ->
            val x = leftPad + (index.toFloat() / (points.size - 1).coerceAtLeast(1)) * chartW
            val norm = (pt.priceInr.toFloat() - minPrice) / range
            val y = bottomPad - (norm * chartH)
            Offset(x, y)
        }
        val path = Path().apply {
            coords.forEachIndexed { idx, offset ->
                if (idx == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
            }
        }
        drawPath(path = path, color = lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
        coords.forEach { pt ->
            drawCircle(color = dotColor, radius = 9f, center = pt)
        }
    }
}

@Composable
fun AnalyticsCompositionChart(
    categoryCounts: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val entries = categoryCounts.entries.sortedByDescending { it.value }
    val total = entries.sumOf { it.value }.coerceAtLeast(1)
    val palette = listOf(
        LocalAtelierTokens.current.cobaltAccent,
        LocalAtelierTokens.current.vermilionCampaign,
        MaterialTheme.colorScheme.onBackground,
        MaterialTheme.colorScheme.onSurfaceVariant,
        MaterialTheme.colorScheme.outline
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            entries.forEachIndexed { idx, (_, count) ->
                val weight = (count.toFloat() / total.toFloat()).coerceAtLeast(0.03f)
                Box(
                    modifier = Modifier
                        .weight(weight)
                        .height(14.dp)
                        .background(palette[idx % palette.size])
                )
            }
        }
        entries.forEachIndexed { idx, (label, count) ->
            val pct = ((count.toFloat() / total.toFloat()) * 100f).toInt()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(palette[idx % palette.size], RoundedCornerShape(2.dp))
                    )
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = "$count pcs ($pct%)",
                    style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
