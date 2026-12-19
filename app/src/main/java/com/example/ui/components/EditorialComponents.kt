package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalLaundryService
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import com.example.R
import com.example.core.ZariImageLoader
import com.example.core.isAllowedGarmentImageUri
import com.example.data.model.Garment
import com.example.data.model.WearStyleCategory
import com.example.domain.SustainabilityEngine
import com.example.ui.theme.BodoniModaFamily
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.NumberFormat
import java.util.Locale

private val ScrimHeadlineColor = Color(0xFFF8F7F5)
private val ScrimSubtitleColor = Color(0xFFE0E0EA)

fun formatInr(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    return "₹${formatter.format(amount)}"
}

fun drawableResForKey(key: String): Int? = when (key) {
    "img_hero_ethnic" -> R.drawable.img_hero_ethnic
    "img_zari_atelier" -> R.drawable.img_zari_atelier
    "img_welcome_editorial" -> R.drawable.img_welcome_editorial
    "img_discover_street" -> R.drawable.img_discover_street
    "img_discover_office" -> R.drawable.img_discover_office
    "img_product_accessories" -> R.drawable.img_product_accessories
    "img_prod_loafer" -> R.drawable.img_prod_loafer
    "img_prod_bag" -> R.drawable.img_prod_bag
    "img_prod_jutti" -> R.drawable.img_prod_jutti
    "img_prod_jhumka" -> R.drawable.img_prod_jhumka_1797506306394
    "img_prod_potli" -> R.drawable.img_prod_potli_1797506306483
    "img_prod_mojri" -> R.drawable.img_prod_mojri_1797506306212
    "img_prod_sneaker" -> R.drawable.img_prod_sneaker
    "img_prod_watch" -> R.drawable.img_prod_watch
    "img_prod_saree" -> R.drawable.img_prod_saree
    "img_prod_bandhgala" -> R.drawable.img_prod_bandhgala
    "img_prod_bandhgala_ivory" -> R.drawable.img_prod_bandhgala_ivory
    "img_prod_indoblazer" -> R.drawable.img_prod_indoblazer
    "img_prod_blazer" -> R.drawable.img_prod_blazer
    "img_prod_blazer_charcoal" -> R.drawable.img_prod_blazer_charcoal
    "img_prod_kurta_ivory" -> R.drawable.img_prod_kurta_ivory
    "img_prod_trouser_navy" -> R.drawable.img_prod_trouser_navy
    "img_prod_mandarin_shirt" -> R.drawable.img_prod_mandarin_shirt
    "img_lookbook_banarasi" -> R.drawable.img_lookbook_banarasi
    "img_lookbook_chanderi" -> R.drawable.img_lookbook_chanderi
    "img_lookbook_khadi_craft" -> R.drawable.img_lookbook_khadi_craft
    else -> null
}

fun Modifier.editorialPressScale(
    interactionSource: MutableInteractionSource,
    reducedMotion: Boolean
): Modifier = composed {
    if (reducedMotion) return@composed this
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "editorial_press"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun ZariWordmark(
    modifier: Modifier = Modifier,
    subtitle: String = "DIGITAL WARDROBE · INDIAN HERITAGE"
) {
    val tokens = LocalAtelierTokens.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF090909),
            border = BorderStroke(1.dp, tokens.goldHairlineBorder)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.ic_zari_emblem),
                    contentDescription = "Zari Indian Heritage Emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "ZARI",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = BodoniModaFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .graphicsLayer { rotationZ = 45f }
                        .background(tokens.zariGold)
                )
            }
            Text(
                text = subtitle,
                style = EditorialEyebrowStyle,
                color = tokens.zariGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ZariOrnamentalDivider(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalAtelierTokens.current.zariGold
) {
    val tokens = LocalAtelierTokens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.75.dp,
            color = tokens.hairlineBorder
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .graphicsLayer { rotationZ = 45f }
                .background(accentColor.copy(alpha = 0.85f))
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.75.dp,
            color = tokens.hairlineBorder
        )
    }
}

@Composable
fun EditorialSectionHeader(
    eyebrow: String,
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    useCampaignAccent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.dp)
                            .background(if (useCampaignAccent) tokens.vermilionCampaign else tokens.cobaltAccent)
                    )
                    Text(
                        text = eyebrow.uppercase(),
                        style = EditorialEyebrowStyle,
                        color = if (useCampaignAccent) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (actionLabel != null && onActionClick != null) {
                Surface(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.hairlineBorder),
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.cobaltAccent
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
    }
}

@Composable
fun EditorialHero(
    imageRes: Int,
    eyebrow: String,
    headline: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    campaignTag: String? = null,
    imageContentDescription: String = headline,
    height: Dp = 256.dp,
    cornerRadius: Dp = 14.dp
) {
    val tokens = LocalAtelierTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(0.75.dp, tokens.goldHairlineBorder, shape)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = imageContentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to tokens.editorialScrimTop,
                        0.38f to Color(0xFF101014).copy(alpha = 0.28f),
                        0.72f to Color(0xFF101014).copy(alpha = 0.78f),
                        1.0f to Color(0xFF101014).copy(alpha = 0.94f)
                    )
                )
        )
        val compactBanner = height < 185.dp
        if (!campaignTag.isNullOrBlank() && !compactBanner) {
            Surface(
                color = tokens.vermilionCampaign,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = campaignTag.uppercase(),
                    style = EditorialEyebrowStyle,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(if (compactBanner) 14.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactBanner) 4.dp else 5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!campaignTag.isNullOrBlank() && compactBanner) {
                    Surface(
                        color = tokens.vermilionCampaign,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = campaignTag.uppercase(),
                            style = EditorialEyebrowStyle,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(2.dp)
                            .background(tokens.vermilionCampaign)
                    )
                }
                Text(
                    text = eyebrow.uppercase(),
                    style = EditorialEyebrowStyle,
                    color = ScrimHeadlineColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = headline,
                style = MaterialTheme.typography.displaySmall,
                color = ScrimHeadlineColor,
                maxLines = if (compactBanner) 2 else 3,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ScrimSubtitleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GarmentVisualThumbnail(
    garment: Garment,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    decodeSizePx: Int = 480
) {
    val context = LocalContext.current
    val tokens = LocalAtelierTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    val swatchColor = Color(garment.colorHex.toInt())
    val staticRes = drawableResForKey(garment.drawableKey)

    val validImageUri = remember(garment.imageUri) {
        garment.imageUri.takeIf { isAllowedGarmentImageUri(it, context.filesDir) }
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(0.75.dp, tokens.hairlineBorder, shape),
        contentAlignment = Alignment.Center
    ) {
        when {
            validImageUri != null -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(Uri.parse(validImageUri))
                        .size(decodeSizePx)
                        .scale(Scale.FILL)
                        .crossfade(true)
                        .build(),
                    imageLoader = ZariImageLoader.get(context),
                    contentDescription = garment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            staticRes != null -> {
                Image(
                    painter = painterResource(id = staticRes),
                    contentDescription = garment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    swatchColor.copy(alpha = 0.22f),
                                    swatchColor.copy(alpha = 0.08f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                                .border(0.75.dp, tokens.hairlineBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            )
                        }
                        Spacer(Modifier.height(7.dp))
                        Icon(
                            imageVector = Icons.Outlined.Checkroom,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GarmentArchiveCard(
    garment: Garment,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .editorialPressScale(interactionSource, tokens.reducedMotion)
            .clip(MaterialTheme.shapes.medium)
            .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple(), onClick = onClick)
            .padding(bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.80f)
        ) {
            GarmentVisualThumbnail(
                garment = garment,
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 10.dp
            )
            val ecoRating = remember(garment) { SustainabilityEngine.evaluateGarment(garment) }
            SustainabilityBadgePill(
                rating = ecoRating,
                compact = true,
                overlaySurface = true,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .testTag("wardrobe_eco_badge_${garment.id}")
            )
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .border(2.5.dp, tokens.cobaltAccent, RoundedCornerShape(10.dp))
                        .background(tokens.cobaltAccent.copy(alpha = 0.14f))
                )
            }
            if (selectionMode) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = if (isSelected) "Selected" else "Select item",
                    tint = if (isSelected) tokens.cobaltAccent else Color.White.copy(alpha = 0.90f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(24.dp)
                )
            } else {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(0.5.dp, tokens.hairlineBorder)
                    ) {
                        Icon(
                            imageVector = if (garment.favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (garment.favorite) "Remove favorite" else "Mark favorite",
                            tint = if (garment.favorite) tokens.vermilionCampaign else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(6.dp)
                                .size(17.dp)
                        )
                    }
                }
            }
            if (garment.inLaundry) {
                Surface(
                    color = tokens.vermilionCampaign,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocalLaundryService,
                            contentDescription = "In laundry",
                            modifier = Modifier.size(12.dp),
                            tint = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "LAUNDRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        val wearStyle = remember(garment) { garment.wearStyleCategory() }
        val secondaryTag = if (garment.category.equals(wearStyle.label, ignoreCase = true)) {
            garment.subcategory.ifBlank { garment.category }
        } else {
            garment.category
        }
        Text(
            text = "${wearStyle.label.uppercase()} · ${secondaryTag.uppercase()}",
            style = EditorialEyebrowStyle,
            color = when (wearStyle) {
                WearStyleCategory.ETHNIC -> tokens.vermilionCampaign
                WearStyleCategory.FUSION -> tokens.cobaltAccent
                WearStyleCategory.WESTERN -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = garment.name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(garment.colorHex.toInt()))
                        .border(0.5.dp, tokens.strongBorder, CircleShape)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "${garment.color} · ${garment.fabric.ifBlank { garment.category }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${garment.wearCount}×",
                style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle),
                color = tokens.cobaltAccent
            )
        }
    }
}

@Composable
fun OutfitCompositionStrip(
    garments: List<Garment>,
    onItemClick: (Garment) -> Unit,
    onSwapItemClick: ((Garment) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(garments, key = { _, g -> g.id }) { index, garment ->
            val interactionSource = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .width(114.dp)
                    .editorialPressScale(interactionSource, tokens.reducedMotion)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(interactionSource = interactionSource, indication = androidx.compose.material3.ripple()) {
                        onItemClick(garment)
                    }
            ) {
                Box {
                    GarmentVisualThumbnail(
                        garment = garment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(138.dp),
                        cornerRadius = 10.dp
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(0.5.dp, tokens.hairlineBorder),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "0${index + 1}",
                            style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (onSwapItemClick != null) {
                        IconButton(
                            onClick = { onSwapItemClick(garment) },
                            modifier = Modifier.align(Alignment.BottomEnd)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                border = BorderStroke(0.75.dp, tokens.hairlineBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapHoriz,
                                    contentDescription = "Swap ${garment.name}",
                                    tint = tokens.cobaltAccent,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(16.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    text = garment.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${garment.color} · ${garment.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StyleRecommendationBlock(
    eyebrow: String,
    body: String,
    note: String? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(48.dp)
                .background(tokens.cobaltAccent, RoundedCornerShape(2.dp))
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = eyebrow.uppercase(),
                style = EditorialEyebrowStyle,
                color = tokens.cobaltAccent
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!note.isNullOrBlank()) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EditorialTagPill(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = containerColor,
        border = BorderStroke(0.5.dp, tokens.hairlineBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun EditorialSelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else tokens.hairlineBorder
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EditorialBannerCard(
    message: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, tokens.cobaltAccent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(tokens.cobaltAccent)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                onClick = onDismiss,
                color = Color.Transparent,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        text = "Dismiss",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.cobaltAccent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorialTopBar(
    title: String,
    onBack: () -> Unit,
    eyebrow: String? = null,
    backTestTag: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalAtelierTokens.current
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentColor = MaterialTheme.colorScheme.onBackground,
                navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                actionIconContentColor = tokens.cobaltAccent
            ),
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    if (!eyebrow.isNullOrBlank()) {
                        Text(
                            text = eyebrow.uppercase(),
                            style = EditorialEyebrowStyle,
                            color = tokens.vermilionCampaign,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = if (backTestTag != null) Modifier.testTag(backTestTag) else Modifier
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            actions = actions
        )
        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorialBottomSheet(
    onDismissRequest: () -> Unit,
    eyebrow: String? = null,
    title: String? = null,
    headerAction: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(tokens.strongBorder.copy(alpha = 0.7f))
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!eyebrow.isNullOrBlank() || !title.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (!eyebrow.isNullOrBlank()) {
                            Text(
                                text = eyebrow.uppercase(),
                                style = EditorialEyebrowStyle,
                                color = tokens.vermilionCampaign
                            )
                        }
                        if (!title.isNullOrBlank()) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    headerAction?.invoke()
                }
                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
            }
            content()
        }
    }
}

@Composable
fun EditorialDialog(
    onDismissRequest: () -> Unit,
    eyebrow: String,
    title: String,
    useCampaignAccent: Boolean = false,
    confirmAction: @Composable () -> Unit,
    dismissAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalAtelierTokens.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(0.75.dp, tokens.hairlineBorder),
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .background(if (useCampaignAccent) tokens.vermilionCampaign else tokens.cobaltAccent)
                        )
                        Text(
                            text = eyebrow.uppercase(),
                            style = EditorialEyebrowStyle,
                            color = if (useCampaignAccent) tokens.vermilionCampaign else tokens.cobaltAccent
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    content = content
                )
                HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissAction != null) {
                        dismissAction()
                        Spacer(Modifier.width(8.dp))
                    }
                    confirmAction()
                }
            }
        }
    }
}

@Composable
fun EditorialEmptyState(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    eyebrow: String = "ATELIER ARCHIVE",
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val strokeColor = MaterialTheme.colorScheme.onBackground
    val accentColor = tokens.cobaltAccent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(62.dp)) {
            val w = size.width
            val h = size.height
            drawArc(
                color = accentColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.14f, h * 0.08f),
                size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.84f),
                style = Stroke(width = 3.5f)
            )
            val hangerPath = Path().apply {
                moveTo(w * 0.5f, h * 0.34f)
                lineTo(w * 0.22f, h * 0.66f)
                lineTo(w * 0.78f, h * 0.66f)
                close()
            }
            drawPath(hangerPath, color = strokeColor, style = Stroke(width = 4f, cap = StrokeCap.Round))
            drawCircle(color = accentColor, radius = 5f, center = Offset(w * 0.5f, h * 0.26f))
        }
        Text(
            text = eyebrow.uppercase(),
            style = EditorialEyebrowStyle,
            color = tokens.vermilionCampaign,
            textAlign = TextAlign.Center
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onPrimaryClick,
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(primaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (secondaryLabel != null && onSecondaryClick != null) {
                OutlinedButton(
                    onClick = onSecondaryClick,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                    border = BorderStroke(1.dp, tokens.hairlineBorder),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(secondaryLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun EditorialSkeletonLoading(modifier: Modifier = Modifier) {
    val tokens = LocalAtelierTokens.current
    val alpha = if (tokens.reducedMotion) {
        0.72f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val anim by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "skeleton_alpha"
        )
        anim
    }
    val blockColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial Masthead Skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(blockColor))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.width(120.dp).height(12.dp).clip(RoundedCornerShape(4.dp)).background(blockColor))
                    Box(modifier = Modifier.width(86.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(blockColor))
                }
            }
            Box(modifier = Modifier.width(88.dp).height(28.dp).clip(RoundedCornerShape(50)).background(blockColor))
        }
        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

        // Hero Look Frame Skeleton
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
                Box(modifier = Modifier.width(110.dp).height(22.dp).clip(RoundedCornerShape(4.dp)).background(blockColor))
                Box(modifier = Modifier.width(92.dp).height(34.dp).clip(RoundedCornerShape(50)).background(blockColor))
            }
            Box(modifier = Modifier.fillMaxWidth(0.72f).height(26.dp).clip(RoundedCornerShape(6.dp)).background(blockColor))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(3) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(10.dp)).background(blockColor))
                        Box(modifier = Modifier.fillMaxWidth(0.8f).height(10.dp).clip(RoundedCornerShape(4.dp)).background(blockColor))
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(46.dp).clip(MaterialTheme.shapes.medium).background(blockColor))
        }

        // Archive Pulse Skeleton
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.width(52.dp).height(8.dp).clip(RoundedCornerShape(4.dp)).background(blockColor))
                    Box(modifier = Modifier.width(40.dp).height(20.dp).clip(RoundedCornerShape(4.dp)).background(blockColor))
                }
            }
        }
    }
}

@Composable
fun EditorialErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.vermilionContainer, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.vermilionCampaign.copy(alpha = 0.55f), MaterialTheme.shapes.large)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = tokens.onVermilionContainer)
            Text(
                text = "ATELIER NOTICE",
                style = EditorialEyebrowStyle,
                color = tokens.onVermilionContainer
            )
        }
        Text("Unable to load", style = MaterialTheme.typography.headlineSmall, color = tokens.onVermilionContainer)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = tokens.onVermilionContainer)
        if (onRetry != null) {
            OutlinedButton(
                onClick = onRetry,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.onVermilionContainer),
                border = BorderStroke(1.dp, tokens.onVermilionContainer.copy(alpha = 0.55f)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Retry")
            }
        }
    }
}
