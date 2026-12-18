package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.BlouseAiDesignRecommendation
import com.example.ai.GarmentRecognitionResult
import com.example.ai.StreamChunk
import com.example.ai.ZariAiService
import com.example.core.AppLanguage
import com.example.core.AppThemeMode
import com.example.core.safeUserErrorMessage
import com.example.data.model.BlouseAtelierSelection
import com.example.data.model.CanonicalProduct
import com.example.data.model.CatalogData
import com.example.data.model.CatalogSort
import com.example.data.model.FeedbackAction
import com.example.data.model.FestiveCalendarCatalog
import com.example.data.model.FestiveCalendarEvent
import com.example.data.model.FestiveEventCategory
import com.example.data.model.FestiveWardrobeSuggestion
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.RegionalSareeWeave
import com.example.data.model.MarketplaceCategory
import com.example.data.model.OutfitSource
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.SmartBuyAnalysis
import com.example.data.model.TraditionOutfitData
import com.example.data.model.TraditionRegionGroup
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory
import com.example.data.model.WishlistEntry
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.WardrobeDataSource
import com.example.domain.InspiredOutfitWardrobeMatch
import com.example.domain.OutfitAccessoryPairingPlan
import com.example.domain.OutfitEngine
import com.example.domain.SustainabilityEngine
import com.example.domain.WardrobeAnalyticsSummary
import com.example.domain.WardrobeEcoProfile
import com.example.domain.WardrobeGapReport
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface RecognitionUiState {
    data object Idle : RecognitionUiState
    data object Analyzing : RecognitionUiState
    data class Recognized(val result: GarmentRecognitionResult) : RecognitionUiState
    data class Failed(val message: String) : RecognitionUiState
}

sealed interface BlouseAiUiState {
    data object Idle : BlouseAiUiState
    data object Generating : BlouseAiUiState
    data class Success(val recommendation: BlouseAiDesignRecommendation) : BlouseAiUiState
    data class Error(val message: String) : BlouseAiUiState
}

data class DiscoverFilterState(
    val query: String = "",
    val category: MarketplaceCategory = MarketplaceCategory.ALL,
    val traditionGroup: TraditionRegionGroup = TraditionRegionGroup.ALL,
    val collectionId: String? = null,
    val aesthetic: String? = null,
    val brand: String? = null,
    val sizeQuery: String? = null,
    val maxPriceInr: Long? = null,
    val sustainableOnly: Boolean = false,
    val directToConsumerOnly: Boolean = false,
    val trendingOnly: Boolean = false,
    val sort: CatalogSort = CatalogSort.SMART_MATCH,
    val recentSearches: List<String> = emptyList()
)

class MainViewModel(
    private val dataSource: WardrobeDataSource,
    private val prefsStore: UserPreferencesStore,
    private val aiService: ZariAiService,
    val currentUserId: String
) : ViewModel() {

    val isGuest: Boolean get() = dataSource.isGuest

    val preferences: StateFlow<AppPreferences> = prefsStore.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppPreferences())

    val profileState: StateFlow<UiState<UserProfile?>> = dataSource.observeProfile(currentUserId)
        .toUiState("Failed to load style profile")

    val garmentsState: StateFlow<UiState<List<Garment>>> = dataSource.observeGarments(currentUserId)
        .toUiState("Failed to load wardrobe")

    val outfitsState: StateFlow<UiState<List<SavedOutfit>>> = dataSource.observeOutfits(currentUserId)
        .toUiState("Failed to load saved outfits")

    val plannerState: StateFlow<UiState<List<PlannerEntry>>> = dataSource.observePlanner(currentUserId)
        .toUiState("Failed to load planner")

    val wishlistState: StateFlow<UiState<List<WishlistEntry>>> = dataSource.observeWishlist(currentUserId)
        .toUiState("Failed to load wishlist")

    private val _todayOutfitOverrides = MutableStateFlow<Map<String, SavedOutfit>>(emptyMap())

    val dailyRecommendations: StateFlow<List<SavedOutfit>> = combine(
        garmentsState,
        profileState,
        _todayOutfitOverrides
    ) { garmentsUi, profileUi, overrides ->
        val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
        val profile = (profileUi as? UiState.Success)?.data
        val base = OutfitEngine.generateDailyRecommendations(garments, profile)
        base.map { outfit -> overrides[outfit.id] ?: outfit }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val analyticsSummary: StateFlow<WardrobeAnalyticsSummary> = garmentsState
        .map { ui ->
            val garments = (ui as? UiState.Success)?.data.orEmpty()
            OutfitEngine.computeAnalytics(garments)
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            OutfitEngine.computeAnalytics(emptyList())
        )

    val wardrobeEcoProfile: StateFlow<WardrobeEcoProfile> = garmentsState
        .map { ui ->
            val garments = (ui as? UiState.Success)?.data.orEmpty()
            SustainabilityEngine.computeWardrobeEcoProfile(garments)
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            SustainabilityEngine.computeWardrobeEcoProfile(emptyList())
        )

    val wardrobeGapReport: StateFlow<WardrobeGapReport> = garmentsState
        .map { ui ->
            val garments = (ui as? UiState.Success)?.data.orEmpty()
            OutfitEngine.computeWardrobeGaps(garments)
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            OutfitEngine.computeWardrobeGaps(emptyList())
        )

    private val _customFestiveEvents = MutableStateFlow<List<FestiveCalendarEvent>>(emptyList())

    val festiveEvents: StateFlow<List<FestiveCalendarEvent>> = _customFestiveEvents
        .map { custom ->
            (FestiveCalendarCatalog.upcomingEvents() + custom)
                .distinctBy { it.id }
                .sortedBy { it.dateKey }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            FestiveCalendarCatalog.upcomingEvents()
        )

    val festiveSuggestions: StateFlow<List<FestiveWardrobeSuggestion>> = combine(
        festiveEvents,
        garmentsState
    ) { events, garmentsUi ->
        val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
        OutfitEngine.buildFestiveSuggestions(events, garments)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            emptyList()
        )

    val accessoryPairingPlans: StateFlow<List<OutfitAccessoryPairingPlan>> = combine(
        outfitsState,
        dailyRecommendations,
        garmentsState
    ) { outfitsUi, daily, garmentsUi ->
        val saved = (outfitsUi as? UiState.Success)?.data.orEmpty()
        val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
        OutfitEngine.buildAccessoryPairingPlans(
            savedOutfits = saved,
            dailyRecommendations = daily,
            wardrobe = garments
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _selectedTodayIndex = MutableStateFlow(0)
    val selectedTodayIndex: StateFlow<Int> = _selectedTodayIndex.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _recognitionState = MutableStateFlow<RecognitionUiState>(RecognitionUiState.Idle)
    val recognitionState: StateFlow<RecognitionUiState> = _recognitionState.asStateFlow()

    private val _blouseAiState = MutableStateFlow<BlouseAiUiState>(BlouseAiUiState.Idle)
    val blouseAiState: StateFlow<BlouseAiUiState> = _blouseAiState.asStateFlow()

    private var activeBlouseAiJob: Job? = null

    private val _selectedAiOccasion = MutableStateFlow("All")
    val selectedAiOccasion: StateFlow<String> = _selectedAiOccasion.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<AiChatMessage>>(
        listOf(initialAiWelcomeMessage())
    )
    val chatMessages: StateFlow<List<AiChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiStreaming = MutableStateFlow(false)
    val isAiStreaming: StateFlow<Boolean> = _isAiStreaming.asStateFlow()

    private var activeAiJob: Job? = null
    private var lastUserPrompt: String? = null
    private var lastUserOccasion: String? = null

    private fun initialAiWelcomeMessage(): AiChatMessage = AiChatMessage(
        id = "welcome_zari",
        isUser = false,
        text = "Namaste! I am Zari, your Indian-first personal luxury stylist. Pick an occasion above or ask me to build outfits from your dresses, kurtas, tops, bottoms, footwear & accessories—and spot any missing pieces.",
        suggestedFollowUps = listOf("Today's festive look", "What is missing in my wardrobe?", "Festive puja kurta edit")
    )

    private val _studioDraftIds = MutableStateFlow<List<String>>(emptyList())
    val studioDraftIds: StateFlow<List<String>> = _studioDraftIds.asStateFlow()

    private val _studioDraftTitle = MutableStateFlow<String?>(null)
    val studioDraftTitle: StateFlow<String?> = _studioDraftTitle.asStateFlow()

    private val _studioDraftOccasion = MutableStateFlow<String?>(null)
    val studioDraftOccasion: StateFlow<String?> = _studioDraftOccasion.asStateFlow()

    private val _previewOutfitDraft = MutableStateFlow<SavedOutfit?>(null)
    val previewOutfitDraft: StateFlow<SavedOutfit?> = _previewOutfitDraft.asStateFlow()

    private val _discoverFilter = MutableStateFlow(DiscoverFilterState())
    val discoverFilter: StateFlow<DiscoverFilterState> = _discoverFilter.asStateFlow()

    private val _recentlyViewedProductIds = MutableStateFlow<List<String>>(emptyList())
    val recentlyViewedProductIds: StateFlow<List<String>> = _recentlyViewedProductIds.asStateFlow()

    val smartCatalogAnalyses: StateFlow<List<SmartBuyAnalysis>> = combine(
        garmentsState,
        profileState,
        _discoverFilter
    ) { garmentsUi, profileUi, filter ->
        val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
        val profile = (profileUi as? UiState.Success)?.data
        val activeCollection = filter.collectionId?.let { id ->
            CatalogData.collections.firstOrNull { it.id == id }
        }
        CatalogData.products
            .filter { product ->
                val matchesQuery = filter.query.isBlank() ||
                    product.name.contains(filter.query, ignoreCase = true) ||
                    product.brand.contains(filter.query, ignoreCase = true) ||
                    product.material.contains(filter.query, ignoreCase = true) ||
                    product.craftOrigin.contains(filter.query, ignoreCase = true) ||
                    product.aesthetics.any { it.contains(filter.query, ignoreCase = true) } ||
                    product.occasions.any { it.contains(filter.query, ignoreCase = true) }
                val matchesCollection = activeCollection == null || product.id in activeCollection.productIds
                val matchesCat = filter.category == MarketplaceCategory.ALL || product.category == filter.category
                val matchesAes = filter.aesthetic == null || product.aesthetics.any { it.equals(filter.aesthetic, true) }
                val matchesBrand = filter.brand == null || product.brand.equals(filter.brand, ignoreCase = true)
                val matchesSize = filter.sizeQuery.isNullOrBlank() ||
                    product.variants.any { it.sizeLabel.contains(filter.sizeQuery, ignoreCase = true) }
                val bestPrice = product.variants.firstOrNull()?.lowestPriceOffer?.totalPayableInr ?: Long.MAX_VALUE
                val matchesPrice = filter.maxPriceInr == null || bestPrice <= filter.maxPriceInr
                val matchesSust = !filter.sustainableOnly || product.isSustainable
                val matchesD2c = !filter.directToConsumerOnly || product.isDirectToConsumer
                val matchesTrending = !filter.trendingOnly || product.isTrending
                matchesQuery && matchesCollection && matchesCat && matchesAes && matchesBrand &&
                    matchesSize && matchesPrice && matchesSust && matchesD2c && matchesTrending
            }
            .map { product -> OutfitEngine.analyzeSmartBuy(product, garments, profile) }
            .let { list ->
                when (filter.sort) {
                    CatalogSort.SMART_MATCH -> list.sortedByDescending { it.utilityScore }
                    CatalogSort.PRICE_LOW_HIGH -> list.sortedBy {
                        it.product.variants.firstOrNull()?.lowestPriceOffer?.totalPayableInr ?: Long.MAX_VALUE
                    }
                    CatalogSort.PRICE_HIGH_LOW -> list.sortedByDescending {
                        it.product.variants.firstOrNull()?.lowestPriceOffer?.totalPayableInr ?: 0L
                    }
                    CatalogSort.ECO_RATING_HIGH_LOW -> list.sortedByDescending {
                        SustainabilityEngine.evaluateProduct(it.product).score
                    }
                }
            }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val inspiredTraditionOutfits: StateFlow<List<InspiredOutfitWardrobeMatch>> = combine(
        garmentsState,
        _discoverFilter
    ) { garmentsUi, filter ->
        val garments = (garmentsUi as? UiState.Success)?.data.orEmpty()
        val q = filter.query.trim().lowercase()
        TraditionOutfitData.outfits
            .filter { outfit ->
                val matchesRegion = filter.traditionGroup == TraditionRegionGroup.ALL ||
                    outfit.regionGroup == filter.traditionGroup
                val matchesQuery = q.isBlank() ||
                    outfit.title.contains(q, ignoreCase = true) ||
                    outfit.traditionTag.contains(q, ignoreCase = true) ||
                    outfit.regionGroup.label.contains(q, ignoreCase = true) ||
                    outfit.occasion.contains(q, ignoreCase = true) ||
                    outfit.creatorAttribution.contains(q, ignoreCase = true) ||
                    outfit.vibeSummary.contains(q, ignoreCase = true) ||
                    outfit.wearStyle.label.contains(q, ignoreCase = true) ||
                    outfit.searchKeywords.any { it.contains(q, ignoreCase = true) } ||
                    outfit.pieces.any {
                        it.itemName.contains(q, ignoreCase = true) ||
                            it.roleLabel.contains(q, ignoreCase = true) ||
                            it.category.label.contains(q, ignoreCase = true)
                    }
                matchesRegion && matchesQuery
            }
            .map { outfit -> OutfitEngine.matchInspiredOutfitToWardrobe(outfit, garments) }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            TraditionOutfitData.outfits.map { OutfitEngine.matchInspiredOutfitToWardrobe(it, emptyList()) }
        )

    private fun <T> Flow<T>.toUiState(errorFallback: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorFallback, rootError)
                emit(UiState.Error(safeUserErrorMessage(rootError, errorFallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun showBanner(message: String) {
        _statusBanner.value = message
    }

    fun cycleTodayRecommendation(total: Int) {
        if (total <= 1) return
        _selectedTodayIndex.update { (it + 1) % total }
    }

    fun selectTodayRecommendation(index: Int) {
        _selectedTodayIndex.value = index
    }

    fun swapTodayOutfitPiece(outfit: SavedOutfit, pieceToReplace: Garment) {
        val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
        val updated = OutfitEngine.swapPieceInOutfit(outfit, pieceToReplace, garments)
        if (updated != null) {
            _todayOutfitOverrides.update { it + (outfit.id to updated) }
            _statusBanner.value = "Swapped ${pieceToReplace.name} for an alternative from your archive."
        } else {
            _statusBanner.value = "No clean ${pieceToReplace.category.lowercase()} alternative available to swap."
        }
    }

    // --- Preferences ---
    fun setThemeMode(mode: AppThemeMode) = viewModelScope.launch { prefsStore.setThemeMode(mode) }
    fun setLanguage(language: AppLanguage) = viewModelScope.launch { prefsStore.setLanguage(language) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { prefsStore.setReducedMotion(enabled) }
    fun setAiPhotoConsent(granted: Boolean) = viewModelScope.launch { prefsStore.setAiPhotoConsent(granted) }
    fun setDailyReminder(enabled: Boolean) = viewModelScope.launch { prefsStore.setDailyReminder(enabled) }
    fun setPriceAlert(enabled: Boolean) = viewModelScope.launch { prefsStore.setPriceAlert(enabled) }
    fun setPrivacyScreenShield(enabled: Boolean) = viewModelScope.launch { prefsStore.setPrivacyScreenShield(enabled) }

    // --- Profile & Onboarding ---
    fun saveProfile(profile: UserProfile, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            dataSource.saveProfile(currentUserId, profile)
                .onSuccess {
                    _statusBanner.value = "Style profile saved."
                    onComplete()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Unable to save profile.")
                }
        }
    }

    // --- Wardrobe ---
    fun addGarment(garment: Garment, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            dataSource.addGarment(currentUserId, garment)
                .onSuccess { id ->
                    _recognitionState.value = RecognitionUiState.Idle
                    _statusBanner.value = "${garment.name} added to your wardrobe."
                    onSaved(id)
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Unable to save garment.")
                }
        }
    }

    fun updateGarment(garment: Garment, onUpdated: () -> Unit = {}) {
        viewModelScope.launch {
            dataSource.updateGarment(currentUserId, garment)
                .onSuccess {
                    _statusBanner.value = "Updated ${garment.name}."
                    onUpdated()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Unable to update garment.")
                }
        }
    }

    fun toggleFavorite(garment: Garment) {
        viewModelScope.launch {
            dataSource.toggleGarmentFlags(
                userId = currentUserId,
                garmentId = garment.id,
                favorite = !garment.favorite,
                inLaundry = garment.inLaundry,
                archived = garment.archived,
                wearCount = garment.wearCount,
                lastWornDate = garment.lastWornDate
            ).onFailure { e ->
                _statusBanner.value = safeUserErrorMessage(e, "Action failed.")
            }
        }
    }

    fun toggleLaundry(garment: Garment) {
        viewModelScope.launch {
            val next = !garment.inLaundry
            dataSource.toggleGarmentFlags(
                userId = currentUserId,
                garmentId = garment.id,
                favorite = garment.favorite,
                inLaundry = next,
                archived = garment.archived,
                wearCount = garment.wearCount,
                lastWornDate = garment.lastWornDate
            ).onSuccess {
                _statusBanner.value = if (next) "${garment.name} moved to laundry." else "${garment.name} is clean and ready."
            }.onFailure { e ->
                _statusBanner.value = safeUserErrorMessage(e, "Action failed.")
            }
        }
    }

    fun toggleArchive(garment: Garment) {
        viewModelScope.launch {
            val next = !garment.archived
            dataSource.toggleGarmentFlags(
                userId = currentUserId,
                garmentId = garment.id,
                favorite = garment.favorite,
                inLaundry = garment.inLaundry,
                archived = next,
                wearCount = garment.wearCount,
                lastWornDate = garment.lastWornDate
            ).onSuccess {
                _statusBanner.value = if (next) "${garment.name} archived." else "${garment.name} restored to wardrobe."
            }.onFailure { e ->
                _statusBanner.value = safeUserErrorMessage(e, "Action failed.")
            }
        }
    }

    fun logGarmentWear(garment: Garment) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val nextWear = garment.wearCount + 1L
            dataSource.toggleGarmentFlags(
                userId = currentUserId,
                garmentId = garment.id,
                favorite = garment.favorite,
                inLaundry = garment.inLaundry,
                archived = garment.archived,
                wearCount = nextWear,
                lastWornDate = today
            ).onSuccess {
                _statusBanner.value = "Logged wear #$nextWear for ${garment.name}."
            }.onFailure { e ->
                _statusBanner.value = safeUserErrorMessage(e, "Could not log wear.")
            }
        }
    }

    fun deleteGarment(garmentId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            dataSource.deleteGarment(currentUserId, garmentId)
                .onSuccess {
                    _statusBanner.value = "Garment removed."
                    onDeleted()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Failed to remove garment.")
                }
        }
    }

    fun seedStarterCapsule() {
        viewModelScope.launch {
            dataSource.seedStarterCapsule(currentUserId)
                .onSuccess {
                    _statusBanner.value = "Starter Indian & contemporary capsule added."
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Failed to add starter capsule.")
                }
        }
    }

    fun batchSetLaundry(garmentIds: Set<String>, inLaundry: Boolean) {
        val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            var failures = 0
            garmentIds.forEach { gid ->
                val g = garments.firstOrNull { it.id == gid } ?: return@forEach
                dataSource.toggleGarmentFlags(
                    userId = currentUserId,
                    garmentId = g.id,
                    favorite = g.favorite,
                    inLaundry = inLaundry,
                    archived = g.archived,
                    wearCount = g.wearCount,
                    lastWornDate = g.lastWornDate
                ).onFailure { failures++ }
            }
            _statusBanner.value = if (failures > 0) {
                "Updated ${garmentIds.size - failures} piece(s); $failures failed."
            } else if (inLaundry) {
                "Moved ${garmentIds.size} piece(s) to laundry."
            } else {
                "Marked ${garmentIds.size} piece(s) clean and ready."
            }
        }
    }

    fun batchArchive(garmentIds: Set<String>) {
        val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            var failures = 0
            garmentIds.forEach { gid ->
                val g = garments.firstOrNull { it.id == gid } ?: return@forEach
                dataSource.toggleGarmentFlags(
                    userId = currentUserId,
                    garmentId = g.id,
                    favorite = g.favorite,
                    inLaundry = g.inLaundry,
                    archived = true,
                    wearCount = g.wearCount,
                    lastWornDate = g.lastWornDate
                ).onFailure { failures++ }
            }
            _statusBanner.value = if (failures > 0) {
                "Archived ${garmentIds.size - failures} piece(s); $failures failed."
            } else {
                "Archived ${garmentIds.size} piece(s)."
            }
        }
    }

    // --- Outfits & Wear Events ---
    fun saveOutfit(outfit: SavedOutfit, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val toSave = outfit.copy(id = if (outfit.id.startsWith("today_")) "" else outfit.id)
            dataSource.saveOutfit(currentUserId, toSave)
                .onSuccess { id ->
                    val sig = outfit.garmentIds.sorted().joinToString("+").ifBlank { outfit.title.ifBlank { "curated_look" } }
                    dataSource.recordFeedback(currentUserId, sig, FeedbackAction.SAVED, outfit.occasion)
                    _statusBanner.value = "Saved \"${outfit.title}\" to your lookbook."
                    onSaved(id)
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Could not save outfit.")
                }
        }
    }

    fun markOutfitWornToday(outfit: SavedOutfit) {
        viewModelScope.launch {
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
            outfit.garmentIds.forEach { gid ->
                val g = garments.firstOrNull { it.id == gid }
                if (g != null) {
                    dataSource.toggleGarmentFlags(
                        userId = currentUserId,
                        garmentId = g.id,
                        favorite = g.favorite,
                        inLaundry = g.inLaundry,
                        archived = g.archived,
                        wearCount = g.wearCount + 1L,
                        lastWornDate = todayKey
                    )
                }
            }
            val sig = outfit.garmentIds.sorted().joinToString("+").ifBlank { outfit.title.ifBlank { "worn_look" } }
            dataSource.recordFeedback(currentUserId, sig, FeedbackAction.WORN, outfit.occasion)
            dataSource.savePlannerEntry(
                currentUserId,
                PlannerEntry(
                    dateKey = todayKey,
                    occasion = outfit.occasion,
                    outfitId = outfit.id,
                    outfitTitle = outfit.title,
                    garmentIds = outfit.garmentIds,
                    worn = true,
                    notes = "Logged from Today HQ"
                )
            ).onSuccess {
                _statusBanner.value = "Logged \"${outfit.title}\" as worn today."
            }.onFailure { e ->
                _statusBanner.value = safeUserErrorMessage(e, "Could not log worn outfit.")
            }
        }
    }

    fun rejectOutfitRecommendation(outfit: SavedOutfit, totalCount: Int) {
        viewModelScope.launch {
            val sig = outfit.garmentIds.sorted().joinToString("+").ifBlank { outfit.title.ifBlank { "rejected_look" } }
            dataSource.recordFeedback(currentUserId, sig, FeedbackAction.REJECTED, outfit.occasion)
            cycleTodayRecommendation(totalCount)
            _statusBanner.value = "Got it—showing an alternative outfit."
        }
    }

    fun deleteOutfit(outfitId: String) {
        viewModelScope.launch {
            dataSource.deleteOutfit(currentUserId, outfitId)
                .onFailure { e -> _statusBanner.value = safeUserErrorMessage(e, "Unable to delete outfit.") }
        }
    }

    fun toggleOutfitFavorite(outfit: SavedOutfit) {
        viewModelScope.launch {
            dataSource.toggleOutfitFavorite(
                userId = currentUserId,
                outfitId = outfit.id,
                favorite = !outfit.favorite,
                wearCount = outfit.wearCount
            ).onFailure { e -> _statusBanner.value = safeUserErrorMessage(e, "Action failed.") }
        }
    }

    fun setStudioDraft(garmentIds: List<String>, title: String? = null, occasion: String? = null) {
        _studioDraftIds.value = garmentIds.distinct()
        _studioDraftTitle.value = title
        _studioDraftOccasion.value = occasion
    }

    fun clearStudioDraft() {
        _studioDraftIds.value = emptyList()
        _studioDraftTitle.value = null
        _studioDraftOccasion.value = null
    }

    fun openOutfitPreview(outfit: SavedOutfit) {
        _previewOutfitDraft.value = outfit
    }

    fun clearOutfitPreview() {
        _previewOutfitDraft.value = null
    }

    // --- Planner ---
    fun savePlannerEntry(entry: PlannerEntry, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            dataSource.savePlannerEntry(currentUserId, entry)
                .onSuccess {
                    _statusBanner.value = "Planned for ${entry.dateKey}."
                    onSaved()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Could not save planner entry.")
                }
        }
    }

    fun togglePlannerWorn(entry: PlannerEntry) {
        viewModelScope.launch {
            dataSource.markPlannerWorn(currentUserId, entry)
                .onFailure { e -> _statusBanner.value = safeUserErrorMessage(e, "Could not update planner entry.") }
        }
    }

    fun deletePlannerEntry(entryId: String) {
        viewModelScope.launch {
            dataSource.deletePlannerEntry(currentUserId, entryId)
                .onFailure { e -> _statusBanner.value = safeUserErrorMessage(e, "Could not remove planner entry.") }
        }
    }

    fun scheduleFestiveSuggestion(
        suggestion: FestiveWardrobeSuggestion,
        onScheduled: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val event = suggestion.event
            val existingEntries = (plannerState.value as? UiState.Success)?.data.orEmpty()
            val matchingExisting = existingEntries.firstOrNull {
                it.dateKey == event.dateKey &&
                    (it.outfitId == suggestion.curatedOutfit.id || it.outfitTitle == suggestion.curatedTitle)
            }
            val occasionLabel = when (event.category) {
                FestiveEventCategory.WEDDING_FUNCTION -> "Wedding · ${event.title}"
                FestiveEventCategory.CULTURAL_FESTIVAL -> "Festival · ${event.title}"
            }.take(80)
            val noteText = buildString {
                append(event.dressCodeLabel)
                if (suggestion.matchedGarments.isNotEmpty()) {
                    append(" · ${suggestion.readinessPercent}% closet ready")
                }
                if (event.stylingTip.isNotBlank()) {
                    append(" · ${event.stylingTip}")
                }
            }.take(300)

            val entry = (matchingExisting ?: PlannerEntry()).copy(
                dateKey = event.dateKey,
                occasion = occasionLabel,
                outfitId = suggestion.curatedOutfit.id,
                outfitTitle = suggestion.curatedTitle,
                garmentIds = suggestion.curatedOutfit.garmentIds,
                notes = noteText
            )
            dataSource.savePlannerEntry(currentUserId, entry)
                .onSuccess {
                    _statusBanner.value = "Scheduled \"${suggestion.curatedTitle}\" for ${event.title} (${event.monthDayLabel})."
                    onScheduled()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Could not schedule festive look.")
                }
        }
    }

    fun scheduleCustomWeddingSuite(
        weddingTitle: String,
        weddingDateKey: String,
        onScheduled: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val suiteEvents = FestiveCalendarCatalog.buildCustomWeddingSuiteEvents(weddingTitle, weddingDateKey)
            _customFestiveEvents.update { current ->
                (current + suiteEvents).distinctBy { it.id }
            }
            val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
            var savedCount = 0
            suiteEvents.forEach { event ->
                val suggestion = OutfitEngine.suggestWardrobeForFestiveEvent(event, garments)
                val entry = PlannerEntry(
                    dateKey = event.dateKey,
                    occasion = "Wedding · ${event.title}".take(80),
                    outfitId = suggestion.curatedOutfit.id,
                    outfitTitle = suggestion.curatedTitle,
                    garmentIds = suggestion.curatedOutfit.garmentIds,
                    notes = "${event.dressCodeLabel} · ${event.stylingTip}".take(300)
                )
                if (dataSource.savePlannerEntry(currentUserId, entry).isSuccess) {
                    savedCount++
                }
            }
            _statusBanner.value = "Planned $savedCount Indian wedding functions for $weddingTitle with curated looks."
            onScheduled()
        }
    }

    fun scheduleCustomFestival(
        festivalTitle: String,
        festivalDateKey: String,
        category: FestiveEventCategory = FestiveEventCategory.CULTURAL_FESTIVAL,
        onScheduled: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val parsed = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(festivalDateKey) }.getOrNull()
            val shortLabel = if (parsed != null) SimpleDateFormat("dd MMM", Locale.US).format(parsed) else festivalDateKey
            val cleanTitle = festivalTitle.trim().ifBlank { "Cultural Celebration" }
            val customEvent = FestiveCalendarEvent(
                id = "custom_fest_${System.currentTimeMillis()}",
                title = cleanTitle,
                subtitle = "Custom scheduled Indian celebration",
                category = category,
                dateKey = festivalDateKey,
                monthDayLabel = shortLabel,
                regionOrTradition = "Indian Heritage Celebration",
                dressCodeLabel = "Handloom Silk, Zari & Artisan Craft",
                craftSuggestion = "Chanderi Kurta or Structured Bandhgala with Heritage Footwear",
                recommendedColors = listOf("Warm Ivory" to 0xFFF7F5F0L, "Zari Gold" to 0xFFC8A24CL),
                preferredWearStyle = WearStyleCategory.ETHNIC,
                keywordHints = listOf("kurta", "bandhgala", "festive", "puja", "saree", "jhumka", "mojri", "chanderi"),
                suggestedProductIds = listOf("prod_chanderi_kurta", "prod_kundan_jhumka", "prod_zari_potli"),
                stylingTip = "Pair heirloom weaves with warm antique gold accents and comfortable artisan footwear."
            )
            _customFestiveEvents.update { current -> (current + customEvent).distinctBy { it.id } }
            val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
            val suggestion = OutfitEngine.suggestWardrobeForFestiveEvent(customEvent, garments)
            val entry = PlannerEntry(
                dateKey = customEvent.dateKey,
                occasion = if (category == FestiveEventCategory.WEDDING_FUNCTION) "Wedding · $cleanTitle" else "Festival · $cleanTitle",
                outfitId = suggestion.curatedOutfit.id,
                outfitTitle = suggestion.curatedTitle,
                garmentIds = suggestion.curatedOutfit.garmentIds,
                notes = "${customEvent.dressCodeLabel} · ${suggestion.readinessPercent}% closet ready".take(300)
            )
            dataSource.savePlannerEntry(currentUserId, entry)
                .onSuccess {
                    _statusBanner.value = "Scheduled $cleanTitle ($shortLabel) with curated look."
                    onScheduled()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Could not schedule festival.")
                }
        }
    }

    fun copyInspiredOutfitToLookbook(
        match: InspiredOutfitWardrobeMatch,
        onCopied: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val outfit = match.outfit
            val matchedIds = match.matchedGarmentsByRole.values.map { it.id }.distinct()
            val missingSummary = if (match.missingPieces.isEmpty()) {
                "100% ready from your wardrobe."
            } else {
                "Missing: ${match.missingPieces.joinToString(", ") { "${it.roleLabel} (${it.category.label})" }}."
            }
            val explanation = "${outfit.vibeSummary} $missingSummary".trim().take(500)
            val toSave = SavedOutfit(
                title = outfit.title,
                occasion = "${outfit.traditionTag} · ${outfit.occasion}".take(50),
                garmentIds = matchedIds,
                explanation = explanation,
                styleNotes = "Copied Look · ${outfit.creatorAttribution}".take(300),
                source = OutfitSource.STYLE_STUDIO.wireValue
            )
            dataSource.saveOutfit(currentUserId, toSave)
                .onSuccess {
                    val sig = matchedIds.sorted().joinToString("+").ifBlank { outfit.id }
                    dataSource.recordFeedback(currentUserId, sig, FeedbackAction.SAVED, outfit.occasion)
                    _statusBanner.value = if (match.missingPieces.isEmpty()) {
                        "Copied \"${outfit.title}\" to your Lookbook (${matchedIds.size} wardrobe pieces matched)."
                    } else {
                        "Copied \"${outfit.title}\" to Lookbook (${matchedIds.size}/${outfit.pieces.size} matched · Missing: ${match.missingPieces.joinToString { it.category.label }})."
                    }
                    onCopied()
                }
                .onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Unable to copy outfit.")
                }
        }
    }

    fun copyInspiredOutfitToStudio(match: InspiredOutfitWardrobeMatch) {
        val matchedIds = match.matchedGarmentsByRole.values.map { it.id }.distinct()
        setStudioDraft(
            garmentIds = matchedIds,
            title = match.outfit.title,
            occasion = match.outfit.occasion
        )
        _statusBanner.value = if (match.missingPieces.isEmpty()) {
            "Loaded \"${match.outfit.title}\" into Style Studio."
        } else {
            "Loaded ${matchedIds.size} owned piece(s) into Studio · Missing: ${match.missingPieces.joinToString { it.category.label }}."
        }
    }

    // --- Marketplace & Wishlist ---
    fun updateDiscoverFilter(transform: (DiscoverFilterState) -> DiscoverFilterState) {
        _discoverFilter.update(transform)
    }

    fun recordDiscoverSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return
        _discoverFilter.update { state ->
            state.copy(
                recentSearches = (listOf(trimmed) + state.recentSearches.filterNot { it.equals(trimmed, true) }).take(6)
            )
        }
    }

    fun clearDiscoverFilters() {
        _discoverFilter.update { prev ->
            DiscoverFilterState(recentSearches = prev.recentSearches)
        }
    }

    fun markProductViewed(productId: String) {
        _recentlyViewedProductIds.update { list ->
            (listOf(productId) + list.filterNot { it == productId }).take(8)
        }
    }

    fun toggleWishlist(product: CanonicalProduct, variantLabel: String, currentBestPriceInr: Long, targetPriceInr: Long, alertEnabled: Boolean) {
        viewModelScope.launch {
            val existing = (wishlistState.value as? UiState.Success)?.data
                ?.firstOrNull { it.productId == product.id }
            if (existing != null && !alertEnabled) {
                dataSource.deleteWishlistEntry(currentUserId, existing.id)
                    .onSuccess { _statusBanner.value = "Removed ${product.name} from wishlist." }
                    .onFailure { e -> _statusBanner.value = safeUserErrorMessage(e, "Unable to remove from wishlist.") }
            } else {
                dataSource.saveWishlistEntry(
                    currentUserId,
                    WishlistEntry(
                        id = existing?.id ?: "wish_${product.id}",
                        userId = currentUserId,
                        productId = product.id,
                        productName = product.name,
                        brand = product.brand,
                        variantLabel = variantLabel,
                        targetPriceInr = targetPriceInr,
                        currentBestPriceInr = currentBestPriceInr,
                        alertEnabled = alertEnabled
                    )
                ).onSuccess {
                    _statusBanner.value = if (alertEnabled) {
                        "Saved with price-drop alert at ₹$targetPriceInr."
                    } else {
                        "Saved ${product.name} to wishlist."
                    }
                }.onFailure { e ->
                    _statusBanner.value = safeUserErrorMessage(e, "Unable to update wishlist.")
                }
            }
        }
    }

    fun removeWishlistEntry(wishlistId: String) {
        viewModelScope.launch {
            dataSource.deleteWishlistEntry(currentUserId, wishlistId)
                .onFailure { e -> _statusBanner.value = safeUserErrorMessage(e, "Unable to remove wishlist entry.") }
        }
    }

    // --- AI Garment Recognition ---
    fun resetRecognition() {
        _recognitionState.value = RecognitionUiState.Idle
    }

    fun resetBlouseAiState() {
        activeBlouseAiJob?.cancel()
        activeBlouseAiJob = null
        _blouseAiState.value = BlouseAiUiState.Idle
    }

    fun generateAiBlouseMatch(
        weave: RegionalSareeWeave,
        occasion: String,
        userRequest: String = "",
        ownedSareeName: String? = null,
        onRecommendationReady: (BlouseAiDesignRecommendation) -> Unit = {}
    ) {
        activeBlouseAiJob?.cancel()
        val profile = (profileState.value as? UiState.Success)?.data
        val city = profile?.climateCity?.takeIf { it.isNotBlank() } ?: "Bengaluru"
        _blouseAiState.value = BlouseAiUiState.Generating
        activeBlouseAiJob = viewModelScope.launch {
            try {
                val recommendation = aiService.generateBlouseCustomization(
                    weave = weave,
                    occasion = occasion,
                    climateCity = city,
                    userRequest = userRequest,
                    ownedSareeName = ownedSareeName
                )
                _blouseAiState.value = BlouseAiUiState.Success(recommendation)
                onRecommendationReady(recommendation)
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Blouse AI match timed out", e)
                _blouseAiState.value = BlouseAiUiState.Error(
                    "Zari AI timed out while matching fabrics and borders. Please check your connection and retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Blouse AI customization failed", e)
                val reason = safeUserErrorMessage(e, "network or verification issue")
                _blouseAiState.value = BlouseAiUiState.Error(
                    "Unable to generate AI blouse pairing ($reason). Tap Retry to try again."
                )
            }
        }
    }

    fun saveCustomBlouseToWardrobe(
        selection: BlouseAtelierSelection,
        aiTitle: String? = null,
        aiCareTip: String? = null,
        onSaved: (String) -> Unit = {}
    ) {
        val garmentName = aiTitle?.takeIf { it.isNotBlank() }
            ?: "${selection.color.name} ${selection.fabric.name} Blouse"
        val customBlouse = Garment(
            name = garmentName.take(80),
            category = GarmentCategory.ETHNIC.label,
            subcategory = "Handloom Blouse · ${selection.cut.label}".take(50),
            color = selection.color.name,
            colorHex = selection.color.hex,
            fabric = "${selection.fabric.name} · ${selection.border.name}".take(50),
            pattern = "${selection.embroidery.name} (${selection.weave.name})".take(40),
            fit = selection.cut.sleeveLabel,
            occasions = listOf("Wedding", "Festive", "Ethnic", "Puja"),
            seasons = listOf("All-Season", "Festive"),
            brand = "Zari Bespoke Atelier (${selection.fabric.weaveOrigin})".take(60),
            priceInr = selection.estimatedCostInr,
            condition = "Bespoke",
            careInstructions = aiCareTip?.take(120)
                ?: "Pre-washed mulmul lining · Gentle handloom steam & dry clean"
        )
        addGarment(customBlouse) { id ->
            _statusBanner.value = "Saved bespoke blouse \"$garmentName\" to your Zari wardrobe."
            onSaved(id)
        }
    }

    fun analyzeGarmentBitmap(bitmap: Bitmap) {
        if (!preferences.value.aiPhotoConsent) {
            _recognitionState.value = RecognitionUiState.Failed(
                "Please enable AI Photo Recognition Consent before analyzing garment photos."
            )
            return
        }
        viewModelScope.launch {
            _recognitionState.value = RecognitionUiState.Analyzing
            try {
                val result = aiService.recognizeGarmentFromBitmap(bitmap)
                _recognitionState.value = RecognitionUiState.Recognized(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI garment recognition failed", e)
                _recognitionState.value = RecognitionUiState.Failed(
                    safeUserErrorMessage(e, "AI recognition failed. Please fill garment attributes manually.")
                )
            }
        }
    }

    // --- AI Saathi Chat ---
    fun selectAiOccasion(occasion: String) {
        _selectedAiOccasion.value = occasion.ifBlank { "All" }
    }

    fun resetAiChat() {
        cancelAiStreaming()
        lastUserPrompt = null
        lastUserOccasion = null
        _chatMessages.value = listOf(initialAiWelcomeMessage())
    }

    fun cancelAiStreaming() {
        activeAiJob?.cancel()
        activeAiJob = null
        _isAiStreaming.value = false
    }

    fun retryLastAiMessage() {
        val prompt = lastUserPrompt ?: return
        sendAiSaathiMessage(prompt, selectedOccasion = lastUserOccasion)
    }

    fun sendAiSaathiMessage(promptText: String, selectedOccasion: String? = null) {
        val trimmed = promptText.trim()
        if (trimmed.isBlank() || _isAiStreaming.value) return
        val activeOccasion = (selectedOccasion ?: _selectedAiOccasion.value)
            .trim()
            .takeIf { it.isNotBlank() && !it.equals("All", ignoreCase = true) }

        lastUserPrompt = trimmed
        lastUserOccasion = activeOccasion

        val garments = (garmentsState.value as? UiState.Success)?.data.orEmpty()
        val profile = (profileState.value as? UiState.Success)?.data
        val userMsg = AiChatMessage(
            id = "u_${UUID.randomUUID()}",
            isUser = true,
            text = trimmed,
            occasionTag = activeOccasion
        )
        val assistantMsgId = "a_${UUID.randomUUID()}"
        val priorHistory = _chatMessages.value

        _chatMessages.value = priorHistory + userMsg + AiChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            occasionTag = activeOccasion
        )
        _isAiStreaming.value = true

        activeAiJob?.cancel()
        activeAiJob = viewModelScope.launch {
            try {
                aiService.streamStylistReply(
                    userPrompt = trimmed,
                    history = priorHistory,
                    wardrobe = garments,
                    profile = profile,
                    selectedOccasion = activeOccasion
                ).collect { chunk ->
                    when (chunk) {
                        is StreamChunk.Delta -> {
                            updateAssistantMessage(assistantMsgId, chunk.accumulatedText, garments, profile, isFinal = false, isError = false)
                        }
                        is StreamChunk.Completed -> {
                            updateAssistantMessage(assistantMsgId, chunk.fullText, garments, profile, isFinal = true, isError = false)
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Zari AI streaming timed out", e)
                updateAssistantMessage(
                    messageId = assistantMsgId,
                    rawText = "Zari AI timed out while waiting for Gemini. Check your connection and tap Retry Request.",
                    garments = garments,
                    profile = profile,
                    isFinal = true,
                    isError = true
                )
            } catch (e: CancellationException) {
                _chatMessages.update { msgs ->
                    msgs.map { m ->
                        if (m.id == assistantMsgId && m.text.isBlank()) {
                            m.copy(text = "Generation stopped.", isError = false)
                        } else m
                    }
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Zari AI chat failed", e)
                val reason = safeUserErrorMessage(e, "network or verification error")
                updateAssistantMessage(
                    messageId = assistantMsgId,
                    rawText = "Zari AI could not connect to Gemini ($reason). Please check your connection and tap Retry Request.",
                    garments = garments,
                    profile = profile,
                    isFinal = true,
                    isError = true
                )
            } finally {
                _isAiStreaming.value = false
            }
        }
    }

    private fun updateAssistantMessage(
        messageId: String,
        rawText: String,
        garments: List<Garment>,
        profile: UserProfile?,
        isFinal: Boolean,
        isError: Boolean
    ) {
        val cleanValidIdsSet = garments.filter { !it.archived && !it.inLaundry }.map { it.id }.toSet()
        val catalogIdsSet = CatalogData.products.map { it.id }.toSet()
        val lines = rawText.lines()

        val outfitLine = if (!isError) lines.lastOrNull { it.trim().startsWith("OUTFIT_IDS:") } else null
        val missingLine = if (!isError) lines.lastOrNull { it.trim().startsWith("MISSING_PIECES:") } else null
        val compareLine = if (!isError) lines.lastOrNull { it.trim().startsWith("COMPARE_PRODUCT:") } else null
        val followUpsLine = if (!isError) lines.lastOrNull { it.trim().startsWith("FOLLOW_UPS:") } else null

        val cleanText = lines.filterNot {
            it == outfitLine || it == missingLine || it == compareLine || it == followUpsLine
        }.joinToString("\n").trim()

        var parsedIds = emptyList<String>()
        var parsedTitle: String? = null
        var parsedOccasion: String? = null
        if (outfitLine != null) {
            outfitLine.split("|").forEach { seg ->
                val trimmed = seg.trim()
                when {
                    trimmed.startsWith("OUTFIT_IDS:") -> {
                        parsedIds = trimmed.removePrefix("OUTFIT_IDS:")
                            .split(",")
                            .map { it.trim() }
                            .filter { it in cleanValidIdsSet }
                            .distinct()
                    }
                    trimmed.startsWith("TITLE:") -> parsedTitle = trimmed.removePrefix("TITLE:").trim()
                    trimmed.startsWith("OCCASION:") -> parsedOccasion = trimmed.removePrefix("OCCASION:").trim()
                }
            }
        }

        // Repair completed AI look only when Gemini emitted OUTFIT_IDS but referenced a laundry/archived/invalid ID
        if (!isError && isFinal && (parsedIds.size == 1 || (outfitLine != null && parsedIds.isEmpty())) && cleanValidIdsSet.size >= 2) {
            val repaired = OutfitEngine.generateDailyRecommendations(
                garments = garments,
                profile = profile,
                occasionFilter = parsedOccasion ?: lastUserOccasion
            ).firstOrNull()
            if (repaired != null) {
                parsedIds = repaired.garmentIds.filter { it in cleanValidIdsSet }
                if (parsedTitle.isNullOrBlank()) parsedTitle = repaired.title
                if (parsedOccasion.isNullOrBlank()) parsedOccasion = repaired.occasion
            }
        }

        val parsedMissing = missingLine?.trim()
            ?.removePrefix("MISSING_PIECES:")
            ?.split(";")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && !it.equals("None", ignoreCase = true) }
            ?.take(6)
            .orEmpty()

        val parsedCompareId = compareLine?.trim()
            ?.removePrefix("COMPARE_PRODUCT:")
            ?.trim()
            ?.takeIf { it in catalogIdsSet }

        val parsedFollowUps = followUpsLine?.trim()
            ?.removePrefix("FOLLOW_UPS:")
            ?.split(";")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() }
            ?.take(3)
            .orEmpty()
            .ifEmpty {
                if (isFinal && !isError) listOf("Make it more festive", "What is missing in my wardrobe?", "Swap footwear")
                else emptyList()
            }

        _chatMessages.update { msgs ->
            msgs.map { m ->
                if (m.id == messageId) {
                    m.copy(
                        text = cleanText,
                        suggestedGarmentIds = parsedIds,
                        suggestedOutfitTitle = parsedTitle,
                        suggestedOccasion = parsedOccasion,
                        compareProductId = parsedCompareId,
                        missingPieces = parsedMissing,
                        suggestedFollowUps = parsedFollowUps,
                        isError = isError
                    )
                } else m
            }
        }
    }

    suspend fun exportAllDataJson(): Result<String> = dataSource.exportUserDataJson(currentUserId)

    suspend fun deleteAccountData(): Result<Unit> =
        dataSource.deleteAllUserData(currentUserId)
            .onSuccess { prefsStore.clearAll() }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
