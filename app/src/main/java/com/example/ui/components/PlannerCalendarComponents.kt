package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DailyWeatherForecast
import com.example.data.model.FestiveCalendarEvent
import com.example.data.model.FestiveEventCategory
import com.example.data.model.Garment
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class PlannerOccasionFilter(val label: String) {
    ALL("All"),
    FESTIVAL("Festivals"),
    WORK("Work Events"),
    WEDDING("Weddings")
}

fun PlannerEntry.matchesOccasionFilter(filter: PlannerOccasionFilter): Boolean {
    if (filter == PlannerOccasionFilter.ALL) return true
    val haystack = "${occasion.lowercase()} ${outfitTitle.lowercase()} ${notes.lowercase()} ${tripName.lowercase()}"
    return when (filter) {
        PlannerOccasionFilter.ALL -> true
        PlannerOccasionFilter.FESTIVAL -> listOf(
            "festiv", "diwali", "puja", "pooja", "holi", "navratri", "garba", "eid", "onam",
            "pongal", "makar", "sankranti", "vasant", "lohri", "baisakhi", "ganesh", "karva",
            "durg", "ethnic"
        ).any { haystack.contains(it) }
        PlannerOccasionFilter.WORK -> listOf(
            "work", "office", "interview", "meeting", "client", "board", "conference", "gallery", "presentation", "formal", "travel"
        ).any { haystack.contains(it) }
        PlannerOccasionFilter.WEDDING -> listOf(
            "wed", "sangeet", "haldi", "mehendi", "baraat", "phera", "reception", "cocktail", "engagement", "bride", "groom"
        ).any { haystack.contains(it) }
    }
}

private data class CalendarDayCell(
    val dateKey: String,
    val dayNumber: Int,
    val isCurrentMonth: Boolean
)

private val weekdayHeaders = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

@Composable
fun MonthlyOutfitCalendarCard(
    year: Int,
    monthZeroBased: Int,
    selectedDateKey: String,
    todayDateKey: String,
    entriesByDate: Map<String, List<PlannerEntry>>,
    occasionFilter: PlannerOccasionFilter,
    onSelectDate: (String) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier,
    festiveEventsByDate: Map<String, List<FestiveCalendarEvent>> = emptyMap(),
    weatherByDate: Map<String, DailyWeatherForecast> = emptyMap()
) {
    val tokens = LocalAtelierTokens.current
    val monthTitle = remember(year, monthZeroBased) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.time)
    }

    val weeks = remember(year, monthZeroBased) {
        buildCalendarWeeks(year, monthZeroBased)
    }

    val monthPrefix = remember(year, monthZeroBased) {
        String.format(Locale.US, "%04d-%02d-", year, monthZeroBased + 1)
    }
    val scheduledInMonthCount = remember(entriesByDate, monthPrefix) {
        entriesByDate.entries
            .filter { it.key.startsWith(monthPrefix) }
            .sumOf { it.value.size }
    }
    val todayCal = remember(todayDateKey) {
        val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(todayDateKey) }.getOrNull() ?: Date()
        Calendar.getInstance().apply { time = parsed }
    }
    val isViewingCurrentMonth =
        year == todayCal.get(Calendar.YEAR) && monthZeroBased == todayCal.get(Calendar.MONTH)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.large)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("OUTFIT CALENDAR", style = EditorialEyebrowStyle, color = tokens.vermilionCampaign)
                Text(
                    text = "$scheduledInMonthCount look(s) planned",
                    style = MaterialTheme.typography.bodySmall.merge(TabularNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isViewingCurrentMonth || selectedDateKey != todayDateKey) {
                TextButton(
                    onClick = onJumpToToday,
                    colors = ButtonDefaults.textButtonColors(contentColor = tokens.cobaltAccent),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Today")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPreviousMonth,
                modifier = Modifier.testTag("planner_prev_month_btn")
            ) {
                Icon(
                    Icons.Outlined.ChevronLeft,
                    contentDescription = "Previous month",
                    tint = tokens.cobaltAccent
                )
            }
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = onNextMonth,
                modifier = Modifier.testTag("planner_next_month_btn")
            ) {
                Icon(
                    Icons.Outlined.ChevronRight,
                    contentDescription = "Next month",
                    tint = tokens.cobaltAccent
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            weekdayHeaders.forEach { day ->
                Text(
                    text = day,
                    style = EditorialEyebrowStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        weeks.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { cell ->
                    val isSelected = cell.dateKey == selectedDateKey
                    val isToday = cell.dateKey == todayDateKey
                    val dayEntries = entriesByDate[cell.dateKey].orEmpty()
                    val filteredEntries = dayEntries.filter { it.matchesOccasionFilter(occasionFilter) }
                    val dayFestiveEvents = festiveEventsByDate[cell.dateKey].orEmpty().filter { ev ->
                        when (occasionFilter) {
                            PlannerOccasionFilter.ALL -> true
                            PlannerOccasionFilter.FESTIVAL -> ev.category == FestiveEventCategory.CULTURAL_FESTIVAL
                            PlannerOccasionFilter.WEDDING -> ev.category == FestiveEventCategory.WEDDING_FUNCTION
                            PlannerOccasionFilter.WORK -> false
                        }
                    }
                    val dayWeather = weatherByDate[cell.dateKey]

                    val containerColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        isToday -> MaterialTheme.colorScheme.primaryContainer
                        dayFestiveEvents.isNotEmpty() && cell.isCurrentMonth -> tokens.zariGoldContainer.copy(alpha = 0.28f)
                        else -> Color.Transparent
                    }
                    val textColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        isToday -> tokens.cobaltAccent
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    val borderColor = when {
                        isSelected -> MaterialTheme.colorScheme.primary
                        filteredEntries.isNotEmpty() && occasionFilter != PlannerOccasionFilter.ALL ->
                            tokens.vermilionCampaign.copy(alpha = 0.65f)
                        dayFestiveEvents.isNotEmpty() -> tokens.goldHairlineBorder
                        isToday -> tokens.cobaltAccent.copy(alpha = 0.55f)
                        else -> Color.Transparent
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(containerColor)
                            .then(
                                if (borderColor != Color.Transparent) {
                                    Modifier.border(1.dp, borderColor, RoundedCornerShape(10.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectDate(cell.dateKey) }
                            .testTag("planner_day_${cell.dateKey}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = cell.dayNumber.toString(),
                                style = MaterialTheme.typography.labelLarge.merge(TabularNumericStyle).copy(
                                    fontWeight = if (isSelected || isToday || dayEntries.isNotEmpty() || dayFestiveEvents.isNotEmpty()) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Normal
                                    }
                                ),
                                color = textColor
                            )
                            if (filteredEntries.isNotEmpty() || dayFestiveEvents.isNotEmpty() || dayWeather?.needsRainGear == true) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    filteredEntries.take(2).forEach { entry ->
                                        val isCelebration = entry.matchesOccasionFilter(PlannerOccasionFilter.WEDDING) ||
                                            entry.matchesOccasionFilter(PlannerOccasionFilter.FESTIVAL)
                                        val dotColor = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            entry.worn -> MaterialTheme.colorScheme.onSurfaceVariant
                                            isCelebration -> tokens.vermilionCampaign
                                            else -> tokens.cobaltAccent
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                    if (dayFestiveEvents.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else tokens.zariGold)
                                        )
                                    }
                                    if (dayWeather?.needsRainGear == true) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFF2D6DA3))
                                        )
                                    }
                                }
                            } else {
                                Spacer(Modifier.height(5.dp))
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalendarLegendDot(color = tokens.vermilionCampaign, label = "Scheduled Event")
            CalendarLegendDot(color = tokens.zariGold, label = "Wedding / Festival")
            CalendarLegendDot(color = tokens.cobaltAccent, label = "Work")
            CalendarLegendDot(color = MaterialTheme.colorScheme.onSurfaceVariant, label = "Worn")
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PlannerEntryCard(
    entry: PlannerEntry,
    garments: List<Garment>,
    onToggleWorn: (PlannerEntry) -> Unit,
    onEdit: (PlannerEntry) -> Unit,
    onDelete: (PlannerEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAtelierTokens.current
    val linkedGarments = remember(entry.garmentIds, garments) {
        entry.garmentIds.mapNotNull { id -> garments.firstOrNull { it.id == id } }
    }
    val laundryConflicts = remember(linkedGarments) {
        linkedGarments.filter { it.inLaundry }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
            .clickable { onEdit(entry) }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${entry.dateKey} · ${entry.occasion}".uppercase(),
                    style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                    color = tokens.cobaltAccent
                )
                Text(entry.outfitTitle, style = MaterialTheme.typography.titleMedium)
                if (entry.tripName.isNotBlank()) {
                    Text(
                        text = "${entry.tripName} (${entry.destinationCity})",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.cobaltAccent
                    )
                }
            }
            val isCelebration = entry.matchesOccasionFilter(PlannerOccasionFilter.WEDDING) ||
                entry.matchesOccasionFilter(PlannerOccasionFilter.FESTIVAL)
            EditorialTagPill(
                text = if (entry.worn) "Worn" else "Planned",
                containerColor = if (!entry.worn && isCelebration) tokens.vermilionContainer else MaterialTheme.colorScheme.surfaceContainer,
                contentColor = if (!entry.worn && isCelebration) tokens.onVermilionContainer else MaterialTheme.colorScheme.onSurface
            )
        }

        if (linkedGarments.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(linkedGarments, key = { it.id }) { g ->
                    GarmentVisualThumbnail(garment = g, modifier = Modifier.size(58.dp), cornerRadius = 8.dp)
                }
            }
        }

        if (laundryConflicts.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tokens.vermilionContainer, MaterialTheme.shapes.small)
                    .border(0.5.dp, tokens.vermilionCampaign.copy(alpha = 0.4f), MaterialTheme.shapes.small)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.WarningAmber,
                    contentDescription = "Laundry conflict",
                    tint = tokens.onVermilionContainer,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Laundry conflict: ${laundryConflicts.joinToString { it.name }} in laundry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.onVermilionContainer
                )
            }
        }

        if (entry.notes.isNotBlank()) {
            Text(
                text = entry.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { onToggleWorn(entry) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.cobaltAccent),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (entry.worn) "Worn" else "Mark Worn")
            }
            IconButton(onClick = { onDelete(entry) }) {
                Icon(
                    Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete planner entry",
                    tint = tokens.vermilionCampaign
                )
            }
        }
    }
}

private val plannerOccasionPresets = listOf(
    "festival" to "Festival / Puja",
    "work" to "Work Event",
    "wedding" to "Wedding",
    "sangeet" to "Sangeet / Mehendi",
    "office" to "Office & Client"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannerEditDialog(
    initial: PlannerEntry?,
    availableOutfits: List<SavedOutfit>,
    garments: List<Garment>,
    onDismiss: () -> Unit,
    onSave: (PlannerEntry) -> Unit
) {
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val today = remember { fmt.format(Date()) }
    var dateKey by remember(initial) { mutableStateOf(initial?.dateKey?.ifBlank { today } ?: today) }
    var occasion by remember(initial) { mutableStateOf(initial?.occasion?.ifBlank { "Work Event" } ?: "Work Event") }
    var outfitTitle by remember(initial) { mutableStateOf(initial?.outfitTitle ?: "") }
    var selectedGarmentIds by remember(initial) {
        mutableStateOf(
            initial?.garmentIds?.takeIf { it.isNotEmpty() }
                ?: garments.filter { !it.archived && !it.inLaundry }.take(2).map { it.id }
        )
    }
    var notes by remember(initial) { mutableStateOf(initial?.notes ?: "") }

    fun shiftDate(deltaDays: Int) {
        val parsed = runCatching { fmt.parse(dateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, deltaDays)
        }
        dateKey = fmt.format(cal.time)
    }

    val tokens = LocalAtelierTokens.current
    EditorialDialog(
        onDismissRequest = onDismiss,
        eyebrow = "PLANNER ENTRY",
        title = if (initial?.id.isNullOrBlank()) "Schedule Daily Look" else "Edit / Reschedule",
        confirmAction = {
            Button(
                onClick = {
                    val fallbackIds = if (selectedGarmentIds.isNotEmpty()) selectedGarmentIds else garments.take(2).map { it.id }
                    val resolvedOccasion = occasion.trim().ifBlank { "Daily Plan" }
                    val resolvedTitle = outfitTitle.trim().ifBlank { "$resolvedOccasion Look" }
                    onSave(
                        (initial ?: PlannerEntry()).copy(
                            dateKey = dateKey.trim().ifBlank { today },
                            occasion = resolvedOccasion,
                            outfitTitle = resolvedTitle,
                            garmentIds = fallbackIds,
                            notes = notes.trim()
                        )
                    )
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("planner_dialog_save_btn")
            ) {
                Text("Save Look")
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
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = { shiftDate(-1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous day", tint = tokens.cobaltAccent)
            }
            OutlinedTextField(
                value = dateKey,
                onValueChange = { dateKey = it },
                label = { Text("Date (YYYY-MM-DD)") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("planner_dialog_date_input")
            )
            IconButton(onClick = { shiftDate(1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Next day", tint = tokens.cobaltAccent)
            }
        }

        Text("EVENT TYPE", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.testTag("planner_dialog_occasion_chips")
        ) {
            plannerOccasionPresets.forEach { (key, label) ->
                EditorialSelectableChip(
                    label = label,
                    selected = occasion.equals(label, ignoreCase = true),
                    onClick = { occasion = label },
                    modifier = Modifier.testTag("planner_occasion_chip_$key")
                )
            }
        }

        OutlinedTextField(
            value = occasion,
            onValueChange = { occasion = it },
            label = { Text("Occasion / Event") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("planner_dialog_occasion_input")
        )
        OutlinedTextField(
            value = outfitTitle,
            onValueChange = { outfitTitle = it },
            label = { Text("Outfit Title") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("planner_dialog_title_input")
        )

        if (availableOutfits.isNotEmpty()) {
            Text("QUICK-FILL FROM LOOKBOOK", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                availableOutfits.take(4).forEach { outfit ->
                    EditorialSelectableChip(
                        label = outfit.title,
                        selected = outfitTitle == outfit.title,
                        onClick = {
                            outfitTitle = outfit.title
                            selectedGarmentIds = outfit.garmentIds
                            if (occasion.isBlank()) occasion = outfit.occasion
                        }
                    )
                }
            }
        }

        val selectableGarments = remember(garments) { garments.filter { !it.archived } }
        if (selectableGarments.isNotEmpty()) {
            Text("SELECT PIECES (${selectedGarmentIds.size})", style = EditorialEyebrowStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(selectableGarments, key = { it.id }) { g ->
                    val isPicked = g.id in selectedGarmentIds
                    Surface(
                        onClick = {
                            selectedGarmentIds = if (isPicked) {
                                selectedGarmentIds - g.id
                            } else {
                                selectedGarmentIds + g.id
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPicked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isPicked) 1.5.dp else 0.75.dp,
                            color = if (isPicked) tokens.cobaltAccent else tokens.hairlineBorder
                        ),
                        modifier = Modifier.testTag("planner_dialog_garment_${g.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .width(78.dp)
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box {
                                GarmentVisualThumbnail(garment = g, modifier = Modifier.size(54.dp), cornerRadius = 8.dp)
                                if (isPicked) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = "Selected piece",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = g.name,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Styling notes (optional)") },
            maxLines = 2,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun buildCalendarWeeks(year: Int, monthZeroBased: Int): List<List<CalendarDayCell>> {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val firstOfMonth = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, monthZeroBased)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    // Convert Calendar.DAY_OF_WEEK (Sun=1..Sat=7) into Monday-first offset (Mon=0..Sun=6)
    val dayOfWeek = firstOfMonth.get(Calendar.DAY_OF_WEEK)
    val leadingDays = (dayOfWeek + 5) % 7
    val cursor = (firstOfMonth.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, -leadingDays)
    }
    val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalCells = if (leadingDays + daysInMonth > 35) 42 else 35

    val cells = (0 until totalCells).map {
        val cell = CalendarDayCell(
            dateKey = fmt.format(cursor.time),
            dayNumber = cursor.get(Calendar.DAY_OF_MONTH),
            isCurrentMonth = cursor.get(Calendar.MONTH) == monthZeroBased && cursor.get(Calendar.YEAR) == year
        )
        cursor.add(Calendar.DAY_OF_YEAR, 1)
        cell
    }
    return cells.chunked(7)
}
