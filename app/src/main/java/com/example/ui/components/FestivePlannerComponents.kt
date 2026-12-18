package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CanonicalProduct
import com.example.data.model.FestiveEventCategory
import com.example.data.model.FestiveWardrobeSuggestion
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FestiveEventSuggestionCard(
    suggestion: FestiveWardrobeSuggestion,
    isScheduledOnCalendar: Boolean,
    onScheduleLook: (FestiveWardrobeSuggestion) -> Unit,
    onPreviewOutfit: (FestiveWardrobeSuggestion) -> Unit,
    onOpenStudio: (FestiveWardrobeSuggestion) -> Unit,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val event = suggestion.event
    val isWedding = event.category == FestiveEventCategory.WEDDING_FUNCTION
    val accentBg = if (isWedding) tokens.vermilionContainer else tokens.zariGoldContainer
    val accentFg = if (isWedding) tokens.onVermilionContainer else tokens.onZariGoldContainer
    val borderColor = if (isWedding) tokens.goldHairlineBorder else tokens.hairlineBorder

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accentBg.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(1.dp, borderColor, MaterialTheme.shapes.large)
            .padding(16.dp)
            .testTag("festive_event_card_${event.id}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Event Header + Date Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${event.category.eyebrow} · ${event.regionOrTradition}".uppercase(),
                    style = EditorialEyebrowStyle,
                    color = if (isWedding) tokens.vermilionCampaign else tokens.zariGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = event.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                EditorialTagPill(
                    text = event.monthDayLabel.uppercase(),
                    containerColor = accentBg,
                    contentColor = accentFg
                )
                Text(
                    text = event.dateKey,
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Dress Code & Color Palette Swatches
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.medium)
                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DRESS CODE & CRAFT",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = event.dressCodeLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    event.recommendedColors.forEach { (colorName, hex) ->
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(0.75.dp, tokens.goldHairlineBorder, CircleShape)
                        )
                        Text(
                            text = colorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
            Text(
                text = event.craftSuggestion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Wardrobe Readiness & Curated Matched Pieces
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CURATED WARDROBE LOOK",
                    style = EditorialEyebrowStyle,
                    color = tokens.zariGold
                )
                EditorialTagPill(
                    text = "${suggestion.readinessPercent}% Closet Ready",
                    containerColor = if (suggestion.readinessPercent >= 75) tokens.ecoContainer else tokens.zariGoldContainer,
                    contentColor = if (suggestion.readinessPercent >= 75) tokens.onEcoContainer else tokens.onZariGoldContainer
                )
            }
            LinearProgressIndicator(
                progress = { (suggestion.readinessPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = if (suggestion.readinessPercent >= 75) tokens.ecoAccent else tokens.zariGold,
                trackColor = tokens.hairlineBorder
            )
            Text(
                text = suggestion.curatedTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (suggestion.matchedGarments.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestion.matchedGarments, key = { "${event.id}_${it.id}" }) { garment ->
                        Column(
                            modifier = Modifier
                                .width(78.dp)
                                .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                                .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.small)
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GarmentVisualThumbnail(
                                garment = garment,
                                modifier = Modifier.size(52.dp),
                                cornerRadius = 8.dp
                            )
                            Text(
                                text = garment.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (suggestion.laundryBlockedMatches.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.vermilionContainer.copy(alpha = 0.7f), MaterialTheme.shapes.small)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = "Laundry readiness alert",
                        tint = tokens.onVermilionContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Prep ahead: ${suggestion.laundryBlockedMatches.joinToString { it.name }} currently in laundry.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.onVermilionContainer
                    )
                }
            }

            Text(
                text = event.stylingTip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Suggested Artisan Completions from Catalog
        if (suggestion.recommendedCatalogPieces.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (suggestion.missingCategories.isNotEmpty()) {
                        "COMPLETE THE LOOK · MISSING PIECES"
                    } else {
                        "ARTISAN PAIRINGS TO ELEVATE"
                    },
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestion.recommendedCatalogPieces, key = { "${event.id}_prod_${it.id}" }) { product ->
                        FestiveCatalogCompletionChip(
                            product = product,
                            onClick = { onOpenProduct(product.id) },
                            modifier = Modifier.testTag("festive_product_${event.id}_${product.id}")
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)

        // Actions
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onScheduleLook(suggestion) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("festive_schedule_${event.id}")
            ) {
                Icon(
                    imageVector = if (isScheduledOnCalendar) Icons.Outlined.CheckCircle else Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isScheduledOnCalendar) "Scheduled · Update" else "Schedule Look",
                    maxLines = 1,
                    softWrap = false
                )
            }

            OutlinedButton(
                onClick = { onPreviewOutfit(suggestion) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                border = BorderStroke(1.dp, tokens.goldHairlineBorder),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("festive_preview_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Preview Look", maxLines = 1, softWrap = false)
            }

            OutlinedButton(
                onClick = { onOpenStudio(suggestion) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                border = BorderStroke(1.dp, tokens.hairlineBorder),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("festive_studio_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Palette,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Studio", maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun FestiveCatalogCompletionChip(
    product: CanonicalProduct,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val bestOffer = product.variants.firstOrNull()?.lowestPriceOffer
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, tokens.hairlineBorder),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Column(modifier = Modifier.width(142.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = bestOffer?.let { "${product.brand} · ${formatInr(it.totalPayableInr)}" }
                        ?: product.craftOrigin,
                    style = MaterialTheme.typography.labelSmall.merge(TabularNumericStyle),
                    color = tokens.cobaltAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomWeddingSuiteDialog(
    initialDateKey: String,
    onDismiss: () -> Unit,
    onCreateWeddingSuite: (weddingTitle: String, weddingDateKey: String) -> Unit,
    onCreateSingleFestival: (festivalTitle: String, festivalDateKey: String, category: FestiveEventCategory) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val today = remember { fmt.format(Date()) }

    var isWeddingSuiteMode by remember { mutableStateOf(true) }
    var eventTitle by remember { mutableStateOf("Aarav & Meera Wedding") }
    var dateKey by remember(initialDateKey) { mutableStateOf(initialDateKey.ifBlank { today }) }

    val quickFestivalNames = listOf(
        "Diwali Taash & Puja",
        "Navratri Garba Night",
        "Durga Puja Ashtami",
        "Eid-ul-Fitr Dawat",
        "Onam Sadya",
        "Makar Sankranti"
    )

    fun shiftDate(deltaDays: Int) {
        val parsed = runCatching { fmt.parse(dateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        dateKey = fmt.format(cal.time)
    }

    EditorialDialog(
        onDismissRequest = onDismiss,
        eyebrow = "FESTIVE & WEDDING PLANNER",
        title = if (isWeddingSuiteMode) "Plan Indian Wedding Suite" else "Schedule Cultural Festival",
        confirmAction = {
            Button(
                onClick = {
                    val safeDate = dateKey.trim().ifBlank { today }
                    if (isWeddingSuiteMode) {
                        onCreateWeddingSuite(eventTitle.trim().ifBlank { "Family Wedding" }, safeDate)
                    } else {
                        onCreateSingleFestival(
                            eventTitle.trim().ifBlank { "Cultural Festival" },
                            safeDate,
                            FestiveEventCategory.CULTURAL_FESTIVAL
                        )
                    }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("festive_dialog_confirm_btn")
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isWeddingSuiteMode) "Schedule 4 Rituals" else "Schedule Festival")
            }
        },
        dismissAction = {
            OutlinedButton(
                onClick = onDismiss,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                border = BorderStroke(1.dp, tokens.hairlineBorder),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Cancel")
            }
        }
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EditorialSelectableChip(
                label = "4-Ritual Wedding Suite",
                selected = isWeddingSuiteMode,
                onClick = {
                    isWeddingSuiteMode = true
                    if (eventTitle in quickFestivalNames) eventTitle = "Aarav & Meera Wedding"
                },
                modifier = Modifier.testTag("festive_dialog_mode_wedding")
            )
            EditorialSelectableChip(
                label = "Single Cultural Festival",
                selected = !isWeddingSuiteMode,
                onClick = {
                    isWeddingSuiteMode = false
                    if (eventTitle.contains("Wedding", ignoreCase = true)) {
                        eventTitle = "Diwali Taash & Puja"
                    }
                },
                modifier = Modifier.testTag("festive_dialog_mode_festival")
            )
        }

        if (!isWeddingSuiteMode) {
            Text(
                text = "POPULAR INDIAN FESTIVALS",
                style = EditorialEyebrowStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickFestivalNames.forEach { preset ->
                    EditorialSelectableChip(
                        label = preset,
                        selected = eventTitle == preset,
                        onClick = { eventTitle = preset }
                    )
                }
            }
        } else {
            Text(
                text = "Automatically creates curated looks for Haldi (-2d), Sangeet (-1d), Wedding Pheras (wedding date), and Reception (+1d).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = eventTitle,
            onValueChange = { eventTitle = it },
            label = { Text(if (isWeddingSuiteMode) "Wedding Name" else "Festival / Ceremony Name") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("festive_dialog_title_input")
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = { shiftDate(-1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous day", tint = tokens.cobaltAccent)
            }
            OutlinedTextField(
                value = dateKey,
                onValueChange = { dateKey = it },
                label = { Text(if (isWeddingSuiteMode) "Main Wedding Date" else "Festival Date (YYYY-MM-DD)") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("festive_dialog_date_input")
            )
            IconButton(onClick = { shiftDate(1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Next day", tint = tokens.cobaltAccent)
            }
        }
    }
}
