package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CityWeatherSnapshot
import com.example.data.model.FestiveEventCategory
import com.example.data.model.FestiveWardrobeSuggestion
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.PlannerEntry
import com.example.data.model.SmartDailyOutfitRecommendation
import com.example.data.model.UserProfile
import com.example.domain.SmartCalendarPlannerEngine
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.CalendarWeatherForecastBanner
import com.example.ui.components.CustomWeddingSuiteDialog
import com.example.ui.components.EditorialBannerCard
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EditorialSelectableChip
import com.example.ui.components.EditorialTagPill
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.FestiveEventSuggestionCard
import com.example.ui.components.GarmentVisualThumbnail
import com.example.ui.components.MonthlyOutfitCalendarCard
import com.example.ui.components.PlannerEditDialog
import com.example.ui.components.PlannerEntryCard
import com.example.ui.components.PlannerOccasionFilter
import com.example.ui.components.SmartDailyOutfitRecommendationCard
import com.example.ui.components.matchesOccasionFilter
import com.example.ui.theme.EditorialEyebrowStyle
import com.example.ui.theme.LocalAtelierTokens
import com.example.ui.theme.TabularNumericStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class PlannerMode(val label: String) {
    CALENDAR("Calendar"),
    FESTIVE("Festive"),
    AGENDA("Agenda"),
    HISTORY("History"),
    PACKING("Packing")
}

private enum class FestiveCategoryFilter(val label: String) {
    ALL("All Celebrations"),
    WEDDINGS("Indian Weddings"),
    FESTIVALS("Cultural Festivals")
}

private enum class TripClimate(val label: String, val tip: String) {
    HUMID("Warm & Humid (Mumbai/Goa)", "Prioritizes breathable cotton, linen & Chanderi silhouettes."),
    PLEASANT("Mild (Bengaluru/Pune)", "Light layering with overshirts and comfortable loafers."),
    WINTER("Cool / Hills (Delhi/Jaipur)", "Includes structured jackets, bandhgala & layered trousers."),
    WEDDING("Destination Wedding", "Curates ethnic focal pieces, outer layer & festive footwear.")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit = {},
    onOpenOutfitPreview: () -> Unit = {},
    onOpenStyleStudio: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val plannerUi by viewModel.plannerState.collectAsStateWithLifecycle()
    val garmentsUi by viewModel.garmentsState.collectAsStateWithLifecycle()
    val outfitsUi by viewModel.outfitsState.collectAsStateWithLifecycle()
    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val dailyOutfits by viewModel.dailyRecommendations.collectAsStateWithLifecycle()
    val festiveSuggestions by viewModel.festiveSuggestions.collectAsStateWithLifecycle()
    val weatherUi by viewModel.weatherState.collectAsStateWithLifecycle()
    val effectiveWeatherCity by viewModel.effectiveWeatherCity.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()

    LaunchedEffect(effectiveWeatherCity) {
        viewModel.ensureWeatherLoaded(effectiveWeatherCity)
    }

    val entries = (plannerUi as? UiState.Success)?.data.orEmpty().sortedBy { it.dateKey }
    val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
    val profile = (profileUi as? UiState.Success)?.data
    val savedOutfits = ((outfitsUi as? UiState.Success)?.data.orEmpty() + dailyOutfits).distinctBy { it.title }

    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val todayDateKey = remember { dateFormatter.format(Date()) }
    val initialCal = remember { Calendar.getInstance() }

    var displayYear by remember { mutableIntStateOf(initialCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(initialCal.get(Calendar.MONTH)) }
    var selectedDateKey by remember { mutableStateOf(todayDateKey) }
    var occasionFilter by remember { mutableStateOf(PlannerOccasionFilter.ALL) }
    var festiveCategoryFilter by remember { mutableStateOf(FestiveCategoryFilter.ALL) }

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showFestiveSuiteDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<PlannerEntry?>(null) }

    fun selectAndFocusDate(dateKey: String) {
        selectedDateKey = dateKey
        val parsed = runCatching { dateFormatter.parse(dateKey) }.getOrNull()
        if (parsed != null) {
            val cal = Calendar.getInstance().apply { time = parsed }
            displayYear = cal.get(Calendar.YEAR)
            displayMonth = cal.get(Calendar.MONTH)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                eyebrow = "ATELIER SCHEDULE",
                title = "Outfit & Festive Planner",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (selectedTab != PlannerMode.PACKING.ordinal) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == PlannerMode.FESTIVE.ordinal) {
                            showFestiveSuiteDialog = true
                        } else {
                            val defaultOccasion = when (occasionFilter) {
                                PlannerOccasionFilter.FESTIVAL -> "Festival / Puja"
                                PlannerOccasionFilter.WORK -> "Work Event"
                                PlannerOccasionFilter.WEDDING -> "Wedding"
                                PlannerOccasionFilter.ALL -> "Work Event"
                            }
                            editingEntry = PlannerEntry(
                                dateKey = selectedDateKey,
                                occasion = defaultOccasion
                            )
                            showAddDialog = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("planner_add_fab")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Schedule outfit")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val tokens = LocalAtelierTokens.current
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = tokens.cobaltAccent,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTab),
                        height = 2.dp,
                        color = tokens.cobaltAccent
                    )
                },
                divider = { HorizontalDivider(thickness = 0.75.dp, color = tokens.hairlineBorder) },
                modifier = Modifier.widthIn(max = 820.dp)
            ) {
                PlannerMode.entries.forEachIndexed { idx, mode ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        selectedContentColor = tokens.cobaltAccent,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("planner_tab_${mode.name.lowercase()}"),
                        text = {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            if (banner != null) {
                EditorialBannerCard(
                    message = banner.orEmpty(),
                    onDismiss = viewModel::clearBanner,
                    modifier = Modifier
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }

            when (PlannerMode.entries[selectedTab]) {
                PlannerMode.CALENDAR -> {
                    CalendarViewTab(
                        year = displayYear,
                        monthZeroBased = displayMonth,
                        selectedDateKey = selectedDateKey,
                        todayDateKey = todayDateKey,
                        entries = entries,
                        garments = garments,
                        profile = profile,
                        activeWeatherCity = effectiveWeatherCity,
                        weatherState = weatherUi,
                        festiveSuggestions = festiveSuggestions,
                        occasionFilter = occasionFilter,
                        onOccasionFilterChange = { occasionFilter = it },
                        onSelectDate = ::selectAndFocusDate,
                        onSelectWeatherCity = { city -> viewModel.selectWeatherCity(city) },
                        onRefreshWeather = { viewModel.refreshWeatherForecast(forceRefresh = true) },
                        onScheduleSmartRec = { rec ->
                            viewModel.scheduleSmartDailyRecommendation(rec) {
                                selectAndFocusDate(rec.dateKey)
                            }
                        },
                        onPreviewSmartRec = { rec ->
                            viewModel.openOutfitPreview(rec.outfit)
                            onOpenOutfitPreview()
                        },
                        onRemixSmartRec = { rec ->
                            viewModel.setStudioDraft(
                                garmentIds = rec.outfit.garmentIds,
                                title = rec.outfit.title,
                                occasion = rec.outfit.occasion
                            )
                            onOpenStyleStudio()
                        },
                        onShiftMonth = { delta ->
                            val cal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, displayYear)
                                set(Calendar.MONTH, displayMonth)
                                set(Calendar.DAY_OF_MONTH, 1)
                                add(Calendar.MONTH, delta)
                            }
                            displayYear = cal.get(Calendar.YEAR)
                            displayMonth = cal.get(Calendar.MONTH)
                        },
                        onJumpToToday = { selectAndFocusDate(todayDateKey) },
                        onScheduleForDate = { dateKey, presetOccasion ->
                            editingEntry = PlannerEntry(dateKey = dateKey, occasion = presetOccasion)
                            showAddDialog = true
                        },
                        onScheduleFestiveSuggestion = { suggestion ->
                            viewModel.scheduleFestiveSuggestion(suggestion) {
                                selectAndFocusDate(suggestion.event.dateKey)
                            }
                        },
                        onPreviewFestiveSuggestion = { suggestion ->
                            viewModel.openOutfitPreview(suggestion.curatedOutfit)
                            onOpenOutfitPreview()
                        },
                        onOpenFestiveStudio = { suggestion ->
                            viewModel.setStudioDraft(
                                garmentIds = suggestion.curatedOutfit.garmentIds,
                                title = suggestion.curatedTitle,
                                occasion = suggestion.curatedOutfit.occasion
                            )
                            onOpenStyleStudio()
                        },
                        onOpenProduct = onOpenProduct,
                        onOpenFestiveTab = { selectedTab = PlannerMode.FESTIVE.ordinal },
                        onEdit = { entry ->
                            editingEntry = entry
                            showAddDialog = true
                        },
                        onToggleWorn = viewModel::togglePlannerWorn,
                        onDelete = { viewModel.deletePlannerEntry(it.id) }
                    )
                }
                PlannerMode.FESTIVE -> {
                    FestiveCalendarTab(
                        suggestions = festiveSuggestions,
                        entries = entries,
                        filter = festiveCategoryFilter,
                        onFilterChange = { festiveCategoryFilter = it },
                        onOpenPlanSuite = { showFestiveSuiteDialog = true },
                        onScheduleSuggestion = { suggestion ->
                            viewModel.scheduleFestiveSuggestion(suggestion) {
                                selectAndFocusDate(suggestion.event.dateKey)
                            }
                        },
                        onPreviewSuggestion = { suggestion ->
                            viewModel.openOutfitPreview(suggestion.curatedOutfit)
                            onOpenOutfitPreview()
                        },
                        onOpenStudio = { suggestion ->
                            viewModel.setStudioDraft(
                                garmentIds = suggestion.curatedOutfit.garmentIds,
                                title = suggestion.curatedTitle,
                                occasion = suggestion.curatedOutfit.occasion
                            )
                            onOpenStyleStudio()
                        },
                        onOpenProduct = onOpenProduct
                    )
                }
                PlannerMode.AGENDA -> {
                    AgendaTab(
                        entries = entries.filter { !it.worn },
                        garments = garments,
                        occasionFilter = occasionFilter,
                        onOccasionFilterChange = { occasionFilter = it },
                        title = "Scheduled Looks",
                        emptyTitle = "No upcoming looks scheduled",
                        emptySubtitle = "Schedule outfits for festivals, work events, or weddings and spot laundry conflicts ahead of time.",
                        onToggleWorn = viewModel::togglePlannerWorn,
                        onEdit = { entry ->
                            editingEntry = entry
                            showAddDialog = true
                        },
                        onDelete = { viewModel.deletePlannerEntry(it.id) },
                        onAddNew = {
                            editingEntry = PlannerEntry(dateKey = selectedDateKey)
                            showAddDialog = true
                        }
                    )
                }
                PlannerMode.HISTORY -> {
                    AgendaTab(
                        entries = entries.filter { it.worn }.sortedByDescending { it.dateKey },
                        garments = garments,
                        occasionFilter = occasionFilter,
                        onOccasionFilterChange = { occasionFilter = it },
                        title = "Wear History Log",
                        emptyTitle = "No wear history logged yet",
                        emptySubtitle = "Tap 'Wore Today' on Today HQ or 'Mark Worn' on any scheduled look to build your wear log.",
                        onToggleWorn = viewModel::togglePlannerWorn,
                        onEdit = { entry ->
                            editingEntry = entry
                            showAddDialog = true
                        },
                        onDelete = { viewModel.deletePlannerEntry(it.id) },
                        onAddNew = {
                            editingEntry = PlannerEntry(dateKey = selectedDateKey)
                            showAddDialog = true
                        }
                    )
                }
                PlannerMode.PACKING -> {
                    TravelPackingTab(
                        garments = garments,
                        onSaveTrip = { tripEntry -> viewModel.savePlannerEntry(tripEntry) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        PlannerEditDialog(
            initial = editingEntry,
            availableOutfits = savedOutfits,
            garments = garments,
            onDismiss = { showAddDialog = false },
            onSave = { entry ->
                viewModel.savePlannerEntry(entry) {
                    showAddDialog = false
                    selectAndFocusDate(entry.dateKey)
                }
            }
        )
    }

    if (showFestiveSuiteDialog) {
        CustomWeddingSuiteDialog(
            initialDateKey = selectedDateKey,
            onDismiss = { showFestiveSuiteDialog = false },
            onCreateWeddingSuite = { weddingTitle, weddingDateKey ->
                viewModel.scheduleCustomWeddingSuite(weddingTitle, weddingDateKey) {
                    showFestiveSuiteDialog = false
                    selectAndFocusDate(weddingDateKey)
                }
            },
            onCreateSingleFestival = { festivalTitle, festivalDateKey, category ->
                viewModel.scheduleCustomFestival(festivalTitle, festivalDateKey, category) {
                    showFestiveSuiteDialog = false
                    selectAndFocusDate(festivalDateKey)
                }
            }
        )
    }
}

@Composable
private fun CalendarViewTab(
    year: Int,
    monthZeroBased: Int,
    selectedDateKey: String,
    todayDateKey: String,
    entries: List<PlannerEntry>,
    garments: List<Garment>,
    profile: UserProfile?,
    activeWeatherCity: String,
    weatherState: UiState<CityWeatherSnapshot>,
    festiveSuggestions: List<FestiveWardrobeSuggestion>,
    occasionFilter: PlannerOccasionFilter,
    onOccasionFilterChange: (PlannerOccasionFilter) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectWeatherCity: (String) -> Unit,
    onRefreshWeather: () -> Unit,
    onScheduleSmartRec: (SmartDailyOutfitRecommendation) -> Unit,
    onPreviewSmartRec: (SmartDailyOutfitRecommendation) -> Unit,
    onRemixSmartRec: (SmartDailyOutfitRecommendation) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onJumpToToday: () -> Unit,
    onScheduleForDate: (dateKey: String, presetOccasion: String) -> Unit,
    onScheduleFestiveSuggestion: (FestiveWardrobeSuggestion) -> Unit,
    onPreviewFestiveSuggestion: (FestiveWardrobeSuggestion) -> Unit,
    onOpenFestiveStudio: (FestiveWardrobeSuggestion) -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenFestiveTab: () -> Unit,
    onEdit: (PlannerEntry) -> Unit,
    onToggleWorn: (PlannerEntry) -> Unit,
    onDelete: (PlannerEntry) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val entriesByDate = remember(entries) { entries.groupBy { it.dateKey } }
    val allFestiveEvents = remember(festiveSuggestions) {
        festiveSuggestions.map { it.event }
    }
    val festiveEventsByDate = remember(allFestiveEvents) {
        allFestiveEvents.groupBy { it.dateKey }
    }
    val weatherByDate = remember(weatherState) {
        (weatherState as? UiState.Success)?.data?.forecastByDate.orEmpty()
    }
    val selectedDayRecommendation = remember(
        selectedDateKey,
        activeWeatherCity,
        garments,
        profile,
        weatherByDate,
        allFestiveEvents,
        entries
    ) {
        val adjacentPlannedIds = entries
            .filter { it.dateKey != selectedDateKey }
            .sortedByDescending { it.dateKey }
            .take(2)
            .flatMap { it.garmentIds }
            .toSet()
        SmartCalendarPlannerEngine.recommendDailyWearForDate(
            dateKey = selectedDateKey,
            city = activeWeatherCity,
            wardrobe = garments,
            profile = profile,
            weather = weatherByDate[selectedDateKey],
            culturalEvents = allFestiveEvents,
            recentlyPlannedGarmentIds = adjacentPlannedIds
        )
    }
    val selectedDayFestiveSuggestions = remember(festiveSuggestions, selectedDateKey) {
        festiveSuggestions.filter { it.event.dateKey == selectedDateKey }
    }
    val selectedDayEntries = remember(entriesByDate, selectedDateKey, occasionFilter) {
        entriesByDate[selectedDateKey].orEmpty().filter { it.matchesOccasionFilter(occasionFilter) }
    }
    val selectedDisplayDate = remember(selectedDateKey) {
        val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(selectedDateKey) }.getOrNull()
        if (parsed != null) SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(parsed) else selectedDateKey
    }
    val upcomingFiltered = remember(entries, todayDateKey, occasionFilter) {
        entries
            .filter { !it.worn && it.dateKey >= todayDateKey && it.matchesOccasionFilter(occasionFilter) }
            .take(5)
    }
    val nextFestivePreview = remember(festiveSuggestions, todayDateKey, activeWeatherCity) {
        val prioritizedIds = SmartCalendarPlannerEngine
            .prioritizeEventsForCity(festiveSuggestions.map { it.event }, activeWeatherCity)
            .filter { it.dateKey >= todayDateKey }
            .map { it.id }
            .take(5)
        prioritizedIds.mapNotNull { id -> festiveSuggestions.firstOrNull { it.event.id == id } }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 820.dp)
            .fillMaxSize()
            .testTag("planner_calendar_scroll"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "calendar_occasion_filters") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("planner_occasion_filter_row")
            ) {
                items(PlannerOccasionFilter.entries, key = { it.name }) { filter ->
                    val tag = when (filter) {
                        PlannerOccasionFilter.ALL -> "planner_filter_all"
                        PlannerOccasionFilter.FESTIVAL -> "planner_filter_festival"
                        PlannerOccasionFilter.WORK -> "planner_filter_work"
                        PlannerOccasionFilter.WEDDING -> "planner_filter_wedding"
                    }
                    EditorialSelectableChip(
                        label = filter.label,
                        selected = occasionFilter == filter,
                        onClick = { onOccasionFilterChange(filter) },
                        modifier = Modifier.testTag(tag)
                    )
                }
            }
        }

        item(key = "calendar_weather_banner") {
            CalendarWeatherForecastBanner(
                activeCity = activeWeatherCity,
                weatherState = weatherState,
                selectedDateKey = selectedDateKey,
                todayDateKey = todayDateKey,
                onSelectDate = onSelectDate,
                onSelectCity = onSelectWeatherCity,
                onRefresh = onRefreshWeather
            )
        }

        item(key = "calendar_grid_card") {
            MonthlyOutfitCalendarCard(
                year = year,
                monthZeroBased = monthZeroBased,
                selectedDateKey = selectedDateKey,
                todayDateKey = todayDateKey,
                entriesByDate = entriesByDate,
                occasionFilter = occasionFilter,
                onSelectDate = onSelectDate,
                onPreviousMonth = { onShiftMonth(-1) },
                onNextMonth = { onShiftMonth(1) },
                onJumpToToday = onJumpToToday,
                modifier = Modifier.testTag("planner_monthly_calendar"),
                festiveEventsByDate = festiveEventsByDate,
                weatherByDate = weatherByDate
            )
        }

        if (selectedDayRecommendation != null) {
            item(key = "smart_daily_recommendation") {
                val isRecScheduled = entries.any {
                    it.dateKey == selectedDayRecommendation.dateKey &&
                        (it.outfitId == selectedDayRecommendation.outfit.id ||
                            it.outfitTitle == selectedDayRecommendation.outfit.title)
                }
                SmartDailyOutfitRecommendationCard(
                    recommendation = selectedDayRecommendation,
                    isScheduled = isRecScheduled,
                    onSchedule = onScheduleSmartRec,
                    onPreview = onPreviewSmartRec,
                    onRemixInStudio = onRemixSmartRec
                )
            }
        }

        item(key = "selected_day_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedDateKey == todayDateKey) "TODAY'S SCHEDULE" else "SELECTED DAY",
                        style = EditorialEyebrowStyle,
                        color = tokens.cobaltAccent
                    )
                    Text(
                        text = selectedDisplayDate,
                        style = MaterialTheme.typography.titleLarge.merge(TabularNumericStyle)
                    )
                }
                OutlinedButton(
                    onClick = {
                        val preset = when (occasionFilter) {
                            PlannerOccasionFilter.FESTIVAL -> "Festival / Puja"
                            PlannerOccasionFilter.WORK -> "Work Event"
                            PlannerOccasionFilter.WEDDING -> "Wedding"
                            PlannerOccasionFilter.ALL -> "Work Event"
                        }
                        onScheduleForDate(selectedDateKey, preset)
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("planner_schedule_selected_day_btn")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Schedule Look")
                }
            }
        }

        if (selectedDayEntries.isEmpty()) {
            item(key = "selected_day_empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No look scheduled for $selectedDisplayDate",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Quick-schedule for an upcoming celebration or workday:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item("quick_sched_festival") {
                            EditorialSelectableChip(
                                label = "+ Festival",
                                selected = false,
                                onClick = { onScheduleForDate(selectedDateKey, "Festival / Puja") }
                            )
                        }
                        item("quick_sched_work") {
                            EditorialSelectableChip(
                                label = "+ Work Event",
                                selected = false,
                                onClick = { onScheduleForDate(selectedDateKey, "Work Event") }
                            )
                        }
                        item("quick_sched_wedding") {
                            EditorialSelectableChip(
                                label = "+ Wedding",
                                selected = false,
                                onClick = { onScheduleForDate(selectedDateKey, "Wedding") }
                            )
                        }
                    }
                }
            }
        } else {
            items(selectedDayEntries, key = { "cal_${it.id}" }) { entry ->
                PlannerEntryCard(
                    entry = entry,
                    garments = garments,
                    onToggleWorn = onToggleWorn,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
        }

        if (selectedDayFestiveSuggestions.isNotEmpty()) {
            item(key = "selected_day_festive_header") {
                EditorialSectionHeader(
                    eyebrow = "FESTIVE CALENDAR MATCH",
                    title = "Curated Ceremony & Festival Suggestion"
                )
            }
            items(selectedDayFestiveSuggestions, key = { "sel_fest_${it.event.id}" }) { suggestion ->
                val isScheduled = entries.any {
                    it.dateKey == suggestion.event.dateKey &&
                        (it.outfitId == suggestion.curatedOutfit.id || it.outfitTitle == suggestion.curatedTitle)
                }
                FestiveEventSuggestionCard(
                    suggestion = suggestion,
                    isScheduledOnCalendar = isScheduled,
                    onScheduleLook = onScheduleFestiveSuggestion,
                    onPreviewOutfit = onPreviewFestiveSuggestion,
                    onOpenStudio = onOpenFestiveStudio,
                    onOpenProduct = onOpenProduct
                )
            }
        }

        if (nextFestivePreview.isNotEmpty()) {
            item(key = "festive_horizon_preview") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        eyebrow = "INDIAN WEDDINGS & FESTIVALS",
                        title = "Upcoming Celebrations",
                        actionLabel = "All Festive",
                        onActionClick = onOpenFestiveTab
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("planner_festive_horizon_row")
                    ) {
                        items(nextFestivePreview, key = { "peek_${it.event.id}" }) { suggestion ->
                            val ev = suggestion.event
                            val isWed = ev.category == FestiveEventCategory.WEDDING_FUNCTION
                            Surface(
                                onClick = { onSelectDate(ev.dateKey) },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(
                                    0.75.dp,
                                    if (isWed) tokens.goldHairlineBorder else tokens.hairlineBorder
                                ),
                                modifier = Modifier
                                    .width(214.dp)
                                    .testTag("planner_festive_peek_${ev.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = ev.monthDayLabel.uppercase(),
                                            style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                                            color = if (isWed) tokens.vermilionCampaign else tokens.zariGold
                                        )
                                        EditorialTagPill(
                                            text = "${suggestion.readinessPercent}% ready",
                                            containerColor = tokens.zariGoldContainer,
                                            contentColor = tokens.onZariGoldContainer
                                        )
                                    }
                                    Text(
                                        text = ev.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = suggestion.curatedTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenFestiveTab,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = tokens.zariGold),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("planner_open_festive_tab_btn")
                    ) {
                        Icon(Icons.Outlined.Celebration, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Open Festive & Wedding Planner")
                    }
                }
            }
        }

        if (upcomingFiltered.isNotEmpty()) {
            item(key = "upcoming_highlights_header") {
                Spacer(Modifier.height(4.dp))
                EditorialSectionHeader(
                    eyebrow = "UPCOMING EVENTS",
                    title = "Next Scheduled Looks (${upcomingFiltered.size})"
                )
            }
            items(upcomingFiltered, key = { "up_${it.id}" }) { entry ->
                val hasConflict = entry.garmentIds.any { gid ->
                    garments.firstOrNull { it.id == gid }?.inLaundry == true
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                        .clickable { onSelectDate(entry.dateKey) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${entry.dateKey} · ${entry.occasion}".uppercase(),
                            style = EditorialEyebrowStyle.merge(TabularNumericStyle),
                            color = tokens.cobaltAccent
                        )
                        Text(
                            text = entry.outfitTitle,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    if (hasConflict) {
                        EditorialTagPill(
                            text = "Laundry Alert",
                            containerColor = tokens.vermilionContainer,
                            contentColor = tokens.onVermilionContainer
                        )
                    } else {
                        EditorialTagPill(text = "View Day")
                    }
                }
            }
        }
    }
}

@Composable
private fun FestiveCalendarTab(
    suggestions: List<FestiveWardrobeSuggestion>,
    entries: List<PlannerEntry>,
    filter: FestiveCategoryFilter,
    onFilterChange: (FestiveCategoryFilter) -> Unit,
    onOpenPlanSuite: () -> Unit,
    onScheduleSuggestion: (FestiveWardrobeSuggestion) -> Unit,
    onPreviewSuggestion: (FestiveWardrobeSuggestion) -> Unit,
    onOpenStudio: (FestiveWardrobeSuggestion) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    val filtered = remember(suggestions, filter) {
        when (filter) {
            FestiveCategoryFilter.ALL -> suggestions
            FestiveCategoryFilter.WEDDINGS -> suggestions.filter {
                it.event.category == FestiveEventCategory.WEDDING_FUNCTION
            }
            FestiveCategoryFilter.FESTIVALS -> suggestions.filter {
                it.event.category == FestiveEventCategory.CULTURAL_FESTIVAL
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 820.dp)
            .fillMaxSize()
            .testTag("planner_festive_scroll"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "festive_tab_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EditorialSectionHeader(
                        eyebrow = "INDIAN FESTIVE HORIZON",
                        title = "Weddings & Festivals (${filtered.size})",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onOpenPlanSuite,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("planner_add_wedding_suite_btn")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Plan Wedding")
                    }
                }
                Text(
                    text = "Upcoming Indian wedding rituals and cultural festivals paired with ready-to-wear looks from your Zari wardrobe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("festive_filter_row")
                ) {
                    items(FestiveCategoryFilter.entries, key = { it.name }) { cat ->
                        val tag = when (cat) {
                            FestiveCategoryFilter.ALL -> "festive_filter_all"
                            FestiveCategoryFilter.WEDDINGS -> "festive_filter_weddings"
                            FestiveCategoryFilter.FESTIVALS -> "festive_filter_festivals"
                        }
                        EditorialSelectableChip(
                            label = cat.label,
                            selected = filter == cat,
                            onClick = { onFilterChange(cat) },
                            modifier = Modifier.testTag(tag)
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.event.id }) { suggestion ->
            val isScheduled = entries.any {
                it.dateKey == suggestion.event.dateKey &&
                    (it.outfitId == suggestion.curatedOutfit.id || it.outfitTitle == suggestion.curatedTitle)
            }
            FestiveEventSuggestionCard(
                suggestion = suggestion,
                isScheduledOnCalendar = isScheduled,
                onScheduleLook = onScheduleSuggestion,
                onPreviewOutfit = onPreviewSuggestion,
                onOpenStudio = onOpenStudio,
                onOpenProduct = onOpenProduct
            )
        }
    }
}

@Composable
private fun AgendaTab(
    entries: List<PlannerEntry>,
    garments: List<Garment>,
    occasionFilter: PlannerOccasionFilter,
    onOccasionFilterChange: (PlannerOccasionFilter) -> Unit,
    title: String,
    emptyTitle: String,
    emptySubtitle: String,
    onToggleWorn: (PlannerEntry) -> Unit,
    onEdit: (PlannerEntry) -> Unit,
    onDelete: (PlannerEntry) -> Unit,
    onAddNew: () -> Unit
) {
    val filtered = remember(entries, occasionFilter) {
        entries.filter { it.matchesOccasionFilter(occasionFilter) }
    }
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 820.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "agenda_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    eyebrow = "STYLE LOG",
                    title = "$title (${filtered.size})"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PlannerOccasionFilter.entries, key = { it.name }) { filter ->
                        EditorialSelectableChip(
                            label = filter.label,
                            selected = occasionFilter == filter,
                            onClick = { onOccasionFilterChange(filter) }
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "agenda_empty") {
                EditorialEmptyState(
                    title = emptyTitle,
                    subtitle = emptySubtitle,
                    primaryLabel = "Schedule Outfit",
                    onPrimaryClick = onAddNew
                )
            }
        } else {
            items(filtered, key = { it.id }) { entry ->
                PlannerEntryCard(
                    entry = entry,
                    garments = garments,
                    onToggleWorn = onToggleWorn,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TravelPackingTab(
    garments: List<Garment>,
    onSaveTrip: (PlannerEntry) -> Unit
) {
    val tokens = LocalAtelierTokens.current
    var tripName by remember { mutableStateOf("Jaipur Long Weekend") }
    var tripDays by remember { mutableIntStateOf(3) }
    var selectedClimate by remember { mutableStateOf(TripClimate.WINTER) }
    val checkedIds = remember { mutableStateMapOf<String, Boolean>() }

    val cleanGarments = remember(garments) { garments.filter { !it.archived && !it.inLaundry } }
    val packedList = remember(cleanGarments, tripDays, selectedClimate) {
        val topsNeeded = tripDays.coerceAtLeast(1)
        val bottomsNeeded = (tripDays / 2).coerceAtLeast(1)
        val tops = cleanGarments.filter {
            it.category == GarmentCategory.TOPS.label || it.category == GarmentCategory.ETHNIC.label
        }.take(topsNeeded)
        val bottoms = cleanGarments.filter { it.category == GarmentCategory.BOTTOMS.label }.take(bottomsNeeded)
        val layers = cleanGarments.filter { it.category == GarmentCategory.OUTERWEAR.label }.take(
            if (selectedClimate == TripClimate.HUMID) 1 else 2
        )
        val shoes = cleanGarments.filter { it.category == GarmentCategory.FOOTWEAR.label }.take(2)
        val sets = if (selectedClimate == TripClimate.WEDDING) {
            cleanGarments.filter { it.category == GarmentCategory.SETS.label || it.category == GarmentCategory.ETHNIC.label }.take(2)
        } else emptyList()
        (tops + bottoms + layers + shoes + sets).distinctBy { it.id }
    }

    val packedCheckedCount = packedList.count { checkedIds[it.id] == true }
    val packingFraction = if (packedList.isEmpty()) 0f else packedCheckedCount.toFloat() / packedList.size.toFloat()

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 820.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "packing_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    eyebrow = "CAPSULE PACKING ENGINE",
                    title = "Weather-aware packing"
                )
                OutlinedTextField(
                    value = tripName,
                    onValueChange = { tripName = it },
                    label = { Text("Trip Name") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Duration: $tripDays days", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2, 3, 5, 7).forEach { days ->
                        EditorialSelectableChip(
                            label = "$days Days",
                            selected = tripDays == days,
                            onClick = { tripDays = days }
                        )
                    }
                }
                Text("Destination Climate", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TripClimate.entries.forEach { climate ->
                        EditorialSelectableChip(
                            label = climate.label,
                            selected = selectedClimate == climate,
                            onClick = { selectedClimate = climate }
                        )
                    }
                }
                Text(
                    text = selectedClimate.tip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (packedList.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
                            .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.small)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PACKED PROGRESS", style = EditorialEyebrowStyle, color = tokens.cobaltAccent)
                            Text(
                                text = "$packedCheckedCount / ${packedList.size} items",
                                style = MaterialTheme.typography.labelMedium.merge(TabularNumericStyle)
                            )
                        }
                        LinearProgressIndicator(
                            progress = { packingFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = tokens.cobaltAccent,
                            trackColor = tokens.hairlineBorder
                        )
                    }
                }
            }
        }

        items(packedList, key = { it.id }) { g ->
            val checked = checkedIds[g.id] ?: false
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(0.75.dp, tokens.hairlineBorder, MaterialTheme.shapes.medium)
                    .clickable { checkedIds[g.id] = !checked }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { checkedIds[g.id] = it }
                )
                GarmentVisualThumbnail(garment = g, modifier = Modifier.size(48.dp), cornerRadius = 8.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(g.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${g.category} · ${g.color}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item(key = "packing_save_btn") {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            Button(
                onClick = {
                    onSaveTrip(
                        PlannerEntry(
                            dateKey = today,
                            occasion = "Travel Capsule ($tripDays days)",
                            outfitTitle = "$tripName Packing (${packedList.size} pcs)",
                            garmentIds = packedList.map { it.id },
                            tripName = tripName,
                            destinationCity = selectedClimate.label.substringAfter("(").substringBefore(")"),
                            notes = selectedClimate.tip
                        )
                    )
                },
                enabled = packedList.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_packing_list_btn"),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Outlined.Luggage, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Packing Capsule to Planner")
            }
        }
    }
}
