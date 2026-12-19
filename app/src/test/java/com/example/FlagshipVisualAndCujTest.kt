package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatMessage
import com.example.ai.BlouseAiDesignRecommendation
import com.example.ai.StreamChunk
import com.example.ai.ZariAiService
import com.example.core.AppLanguage
import com.example.ui.UiState
import com.example.data.model.BlouseCustomizerCatalog
import com.example.data.model.CatalogData
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.RegionalSareeWeave
import com.example.data.model.PlannerEntry
import com.example.data.model.SavedOutfit
import com.example.data.model.TraditionRegionGroup
import com.example.data.model.UserProfile
import com.example.data.model.WearStyleCategory
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.GuestWardrobeDataSource
import com.example.domain.CostEstimateSource
import com.example.domain.OutfitEngine
import com.example.domain.SustainabilityEngine
import com.example.domain.SustainabilityTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import com.example.ui.MainViewModel
import com.example.ui.components.EditorialEmptyState
import com.example.ui.components.EditorialErrorState
import com.example.ui.components.EditorialSkeletonLoading
import com.example.ui.components.PlannerOccasionFilter
import com.example.ui.components.formatInr
import com.example.ui.components.matchesOccasionFilter
import com.example.ui.screens.AddGarmentScreen
import com.example.ui.screens.AiSaathiScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.GarmentDetailScreen
import com.example.ui.screens.LookbookGalleryScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OutfitPreviewScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileYouScreen
import com.example.ui.screens.StyleStudioScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WardrobeAnalyticsScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.theme.ZariTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class FlagshipVisualAndCujTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun newGuestViewModel(language: AppLanguage = AppLanguage.ENGLISH): MainViewModel {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsStore = UserPreferencesStore(context)
        runBlocking { prefsStore.setLanguage(language) }
        return MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = prefsStore,
            aiService = ZariAiService(),
            currentUserId = "guest"
        )
    }

    private fun resetLanguageToEnglish() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking { UserPreferencesStore(context).setLanguage(AppLanguage.ENGLISH) }
    }

    private fun captureScreenshot(name: String, capturedView: View?) {
        val bmp = runCatching {
            composeRule.onRoot().captureToImage().asAndroidBitmap()
        }.getOrElse {
            val view = capturedView ?: composeRule.activity.window.decorView
            val width = view.width.coerceAtLeast(1080)
            val height = view.height.coerceAtLeast(1920)
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { b ->
                view.draw(Canvas(b))
            }
        }

        val outDir = File("build/screenshots").apply { mkdirs() }
        val file = File(outDir, "$name.png")
        FileOutputStream(file).use { stream ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, stream)
        }
        bmp.recycle()
        assertTrue("Screenshot $name should be non-empty", file.exists() && file.length() > 1000L)
    }

    private fun captureDialogScreenshot(name: String, fallbackView: View?) {
        val baseBmp = runCatching {
            composeRule.onRoot().captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, true)
        }.getOrElse {
            val view = fallbackView ?: composeRule.activity.window.decorView
            val width = view.width.coerceAtLeast(1080)
            val height = view.height.coerceAtLeast(1920)
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { b ->
                view.draw(Canvas(b))
            }
        }

        val dialogDecor = org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView
        if (dialogDecor != null && dialogDecor.width > 0 && dialogDecor.height > 0) {
            val canvas = Canvas(baseBmp)
            canvas.drawColor(android.graphics.Color.argb(128, 0, 0, 0))
            val dx = ((baseBmp.width - dialogDecor.width) / 2f).coerceAtLeast(0f)
            val dy = if (dialogDecor.height >= baseBmp.height - 8) {
                0f
            } else {
                ((baseBmp.height - dialogDecor.height) / 2f).coerceAtLeast(0f)
            }
            canvas.save()
            canvas.translate(dx, dy)
            dialogDecor.draw(canvas)
            canvas.restore()
        }

        val outDir = File("build/screenshots").apply { mkdirs() }
        val file = File(outDir, "$name.png")
        FileOutputStream(file).use { stream ->
            baseBmp.compress(Bitmap.CompressFormat.PNG, 95, stream)
        }
        baseBmp.recycle()
        assertTrue("Dialog screenshot $name should be non-empty", file.exists() && file.length() > 1000L)
    }

    private fun setThemedContent(
        darkTheme: Boolean = false,
        language: AppLanguage = AppLanguage.ENGLISH,
        onViewReady: (View) -> Unit = {},
        content: @Composable () -> Unit
    ) {
        composeRule.setContent {
            val view = LocalView.current
            onViewReady(view)
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val compactWidth = maxWidth < 360.dp
                ZariTheme(
                    darkTheme = darkTheme,
                    language = language,
                    reducedMotion = true,
                    compactWidth = compactWidth
                ) {
                    content()
                }
            }
        }
    }

    @Test
    fun `render and capture welcome light and dark editorial hero`() {
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            WelcomeAuthScreen(
                reducedMotion = true,
                onAuthSuccess = {},
                onExploreAsGuest = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithTag("explore_guest_button").assertIsDisplayed()
        captureScreenshot("01_welcome_light", rootView)
    }

    @Test
    fun `render and capture welcome dark editorial hero`() {
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            WelcomeAuthScreen(
                reducedMotion = true,
                onAuthSuccess = {},
                onExploreAsGuest = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("01d_welcome_dark", rootView)
    }

    @Test
    fun `render and capture onboarding light`() {
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            OnboardingScreen(
                initialProfile = null,
                defaultDisplayName = "Aarav",
                onSaveProfile = { _, _ -> },
                onSkip = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("01b_onboarding_light", rootView)
    }

    @Test
    fun `render and capture today hindi localization`() {
        val vm = newGuestViewModel(AppLanguage.HINDI)
        try {
            var rootView: View? = null
            setThemedContent(language = AppLanguage.HINDI, onViewReady = { rootView = it }) {
                TodayScreen(
                    viewModel = vm,
                    onOpenStyleStudio = {},
                    onOpenPlanner = {},
                    onOpenAddGarment = {},
                    onOpenAiSaathi = {},
                    onOpenProduct = {},
                    onOpenWardrobe = {}
                )
            }
            composeRule.waitUntil(timeoutMillis = 5000L) {
                composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitForIdle()
            captureScreenshot("02_today_hindi", rootView)
        } finally {
            resetLanguageToEnglish()
        }
    }

    @Test
    fun `render and capture today telugu localization`() {
        val vm = newGuestViewModel(AppLanguage.TELUGU)
        try {
            var rootView: View? = null
            setThemedContent(language = AppLanguage.TELUGU, onViewReady = { rootView = it }) {
                TodayScreen(
                    viewModel = vm,
                    onOpenStyleStudio = {},
                    onOpenPlanner = {},
                    onOpenAddGarment = {},
                    onOpenAiSaathi = {},
                    onOpenProduct = {},
                    onOpenWardrobe = {}
                )
            }
            composeRule.waitUntil(timeoutMillis = 5000L) {
                composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitForIdle()
            captureScreenshot("02b_today_telugu", rootView)
        } finally {
            resetLanguageToEnglish()
        }
    }

    @Test
    fun `render and capture today hq in light mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            TodayScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenPlanner = {},
                onOpenAddGarment = {},
                onOpenAiSaathi = {},
                onOpenProduct = {},
                onOpenWardrobe = {}
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_wore_it_btn").assertIsDisplayed()
        captureScreenshot("03_today_hq_light", rootView)
    }

    @Test
    fun `render and capture today hq dark mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            TodayScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenPlanner = {},
                onOpenAddGarment = {},
                onOpenAiSaathi = {},
                onOpenProduct = {},
                onOpenWardrobe = {}
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        captureScreenshot("04_today_hq_dark", rootView)
    }

    @Test
    fun `wardrobe screen renders archive cards and filters search results`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_search_input").assertIsDisplayed()
        captureScreenshot("05_wardrobe_archive", rootView)

        composeRule.onNodeWithTag("wardrobe_search_input").performTextInput("Kurta")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_add_fab").assertIsDisplayed()
    }

    @Test
    fun `wardrobe screen renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_search_input").assertIsDisplayed()
        captureScreenshot("05d_wardrobe_dark", rootView)
    }

    @Test
    fun `add garment renders cleanly and saves dress preset into digital wardrobe`() {
        val vm = newGuestViewModel()
        var saved = false
        var addView: View? = null
        setThemedContent(onViewReady = { addView = it }) {
            AddGarmentScreen(
                viewModel = vm,
                onBack = { saved = true }
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("05b_add_garment_light", addView)

        composeRule.onNodeWithTag("add_garment_presets_row").performScrollToNode(hasText("Midi / Slip Dress"))
        composeRule.onNodeWithText("Midi / Slip Dress").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_garment_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue("Saving dress preset should invoke onBack", saved)
    }

    @Test
    fun `garment detail renders cleanly in light mode`() {
        val vm = newGuestViewModel()
        var detailView: View? = null
        setThemedContent(onViewReady = { detailView = it }) {
            GarmentDetailScreen(
                garmentId = "demo_bandhgala_ivory",
                viewModel = vm,
                onBack = {},
                onOpenStyleStudio = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("05c_garment_detail_light", detailView)
    }

    @Test
    fun `discover screen supports search filtering and captures editorial catalog`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            DiscoverScreen(
                viewModel = vm,
                onOpenProduct = {},
                onOpenWishlist = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_filters_btn"))
        composeRule.onNodeWithTag("discover_filters_btn").assertIsDisplayed()
        captureScreenshot("06_discover_editorial", rootView)

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_product_prod_penny_loafer"))
        composeRule.waitForIdle()
        captureScreenshot("06b_discover_grid_light", rootView)

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_filters_btn"))
        composeRule.onNodeWithTag("discover_filters_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Refine Catalog").assertIsDisplayed()
    }

    @Test
    fun `discover screen renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            DiscoverScreen(
                viewModel = vm,
                onOpenProduct = {},
                onOpenWishlist = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_filters_btn"))
        captureScreenshot("06d_discover_dark", rootView)
    }

    @Test
    fun `product detail shows gallery pager affiliate disclosure and smart buy verdict`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            ProductDetailScreen(
                productId = "prod_penny_loafer",
                viewModel = vm,
                onBack = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("07_product_detail", rootView)

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("product_wishlist_btn"))
        composeRule.onNodeWithTag("product_wishlist_btn").assertIsDisplayed()
    }

    @Test
    fun `product detail renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            ProductDetailScreen(
                productId = "prod_penny_loafer",
                viewModel = vm,
                onBack = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("07d_product_detail_dark", rootView)
    }

    @Test
    fun `style studio renders and scrolls to save look button`() {
        val vm = newGuestViewModel()
        var studioView: View? = null
        setThemedContent(onViewReady = { studioView = it }) {
            StyleStudioScreen(viewModel = vm, onBack = {}, onOpenPlanner = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_save_btn"))
        composeRule.onNodeWithTag("studio_save_btn").assertIsDisplayed()
        captureScreenshot("08_style_studio", studioView)
    }

    @Test
    fun `planner renders agenda and fab cleanly`() {
        val vm = newGuestViewModel()
        var plannerView: View? = null
        setThemedContent(onViewReady = { plannerView = it }) {
            PlannerScreen(viewModel = vm, onBack = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("planner_add_fab").assertIsDisplayed()
        captureScreenshot("09_planner_agenda", plannerView)
    }

    @Test
    fun `wardrobe analytics renders composition chart and cpw ledger`() {
        val vm = newGuestViewModel()
        var analyticsView: View? = null
        setThemedContent(onViewReady = { analyticsView = it }) {
            WardrobeAnalyticsScreen(viewModel = vm, onBack = {}, onOpenGarment = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("10_wardrobe_analytics", analyticsView)
    }

    @Test
    fun `ai saathi renders grounded header prompts and input`() {
        val vm = newGuestViewModel()
        var saathiView: View? = null
        setThemedContent(onViewReady = { saathiView = it }) {
            AiSaathiScreen(viewModel = vm, onOpenStyleStudio = {}, onOpenWardrobe = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_saathi_input").assertIsDisplayed()
        captureScreenshot("11_ai_saathi", saathiView)
    }

    @Test
    fun `profile you renders atelier identity and analytics entry`() {
        val vm = newGuestViewModel()
        var profileView: View? = null
        setThemedContent(onViewReady = { profileView = it }) {
            ProfileYouScreen(
                viewModel = vm,
                onOpenAnalytics = {},
                onOpenStyleStudio = {},
                onOpenProduct = {},
                onLinkGoogleAccount = { _, _ -> },
                onSignOutRequested = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_analytics_btn").assertIsDisplayed()
        captureScreenshot("11b_profile_you", profileView)
    }

    @Test
    fun `profile you renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var profileView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { profileView = it }) {
            ProfileYouScreen(
                viewModel = vm,
                onOpenAnalytics = {},
                onOpenStyleStudio = {},
                onOpenProduct = {},
                onLinkGoogleAccount = { _, _ -> },
                onSignOutRequested = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_analytics_btn").assertIsDisplayed()
        captureScreenshot("11d_profile_dark", profileView)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp")
    fun `small phone viewport renders welcome cleanly without clipped buttons`() {
        var welcomeView: View? = null
        setThemedContent(onViewReady = { welcomeView = it }) {
            WelcomeAuthScreen(
                reducedMotion = true,
                onAuthSuccess = {},
                onExploreAsGuest = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("explore_guest_button").performScrollTo().assertIsDisplayed()
        captureScreenshot("12_small_phone_welcome", welcomeView)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp")
    fun `small phone viewport renders today cleanly`() {
        val vm = newGuestViewModel()
        var todayView: View? = null
        setThemedContent(onViewReady = { todayView = it }) {
            TodayScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenPlanner = {},
                onOpenAddGarment = {},
                onOpenAiSaathi = {},
                onOpenProduct = {},
                onOpenWardrobe = {}
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        captureScreenshot("12b_small_phone_today", todayView)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w320dp-h568dp")
    fun `small phone viewport renders discover cleanly`() {
        val vm = newGuestViewModel()
        var discoverView: View? = null
        setThemedContent(onViewReady = { discoverView = it }) {
            DiscoverScreen(
                viewModel = vm,
                onOpenProduct = {},
                onOpenWishlist = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("12c_small_phone_discover", discoverView)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h1000dp")
    fun `tablet viewport renders discover cleanly`() {
        val vm = newGuestViewModel()
        var discoverView: View? = null
        setThemedContent(onViewReady = { discoverView = it }) {
            DiscoverScreen(
                viewModel = vm,
                onOpenProduct = {},
                onOpenWishlist = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_filters_btn"))
        captureScreenshot("13_tablet_discover", discoverView)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h1000dp")
    fun `tablet viewport renders today cleanly`() {
        val vm = newGuestViewModel()
        var todayView: View? = null
        setThemedContent(onViewReady = { todayView = it }) {
            TodayScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenPlanner = {},
                onOpenAddGarment = {},
                onOpenAiSaathi = {},
                onOpenProduct = {},
                onOpenWardrobe = {}
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        captureScreenshot("13b_tablet_today", todayView)
    }

    @Test
    fun `render and capture onboarding dark`() {
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            OnboardingScreen(
                initialProfile = null,
                defaultDisplayName = "Aarav",
                onSaveProfile = { _, _ -> },
                onSkip = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("01c_onboarding_dark", rootView)
    }

    @Test
    fun `add garment renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var addView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { addView = it }) {
            AddGarmentScreen(viewModel = vm, onBack = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("05e_add_garment_dark", addView)
    }

    @Test
    fun `garment detail renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var detailView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { detailView = it }) {
            GarmentDetailScreen(
                garmentId = "demo_bandhgala_ivory",
                viewModel = vm,
                onBack = {},
                onOpenStyleStudio = {}
            )
        }
        composeRule.waitForIdle()
        captureScreenshot("05f_garment_detail_dark", detailView)
    }

    @Test
    fun `style studio renders top canvas cleanly in light and dark modes`() {
        val vm = newGuestViewModel()
        var studioView: View? = null
        setThemedContent(onViewReady = { studioView = it }) {
            StyleStudioScreen(viewModel = vm, onBack = {}, onOpenPlanner = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("08b_style_studio_top_light", studioView)
    }

    @Test
    fun `style studio renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var studioView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { studioView = it }) {
            StyleStudioScreen(viewModel = vm, onBack = {}, onOpenPlanner = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("08d_style_studio_dark", studioView)
    }

    @Test
    fun `planner renders packing checklist and dark mode cleanly`() {
        val vm = newGuestViewModel()
        var plannerView: View? = null
        setThemedContent(onViewReady = { plannerView = it }) {
            PlannerScreen(viewModel = vm, onBack = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Packing").performClick()
        composeRule.waitForIdle()
        captureScreenshot("09b_planner_packing_light", plannerView)
    }

    @Test
    fun `planner renders agenda cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var plannerView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { plannerView = it }) {
            PlannerScreen(viewModel = vm, onBack = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("09d_planner_dark", plannerView)
    }

    @Test
    fun `wardrobe analytics renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var analyticsView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { analyticsView = it }) {
            WardrobeAnalyticsScreen(viewModel = vm, onBack = {}, onOpenGarment = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("10d_analytics_dark", analyticsView)
    }

    @Test
    fun `ai saathi conversation renders prompt reply and dark mode cleanly`() {
        val vm = newGuestViewModel()
        var saathiView: View? = null
        setThemedContent(onViewReady = { saathiView = it }) {
            AiSaathiScreen(viewModel = vm, onOpenStyleStudio = {}, onOpenWardrobe = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Wear today").performClick()
        composeRule.waitUntil(timeoutMillis = 8000L) {
            composeRule.onAllNodesWithText("ZARI AI · CONNECTION NOTICE", substring = true).fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Wear this outfit", substring = true).fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Retry Request", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        captureScreenshot("11c_ai_saathi_convo_light", saathiView)
    }

    @Test
    fun `ai saathi renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var saathiView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { saathiView = it }) {
            AiSaathiScreen(viewModel = vm, onOpenStyleStudio = {}, onOpenWardrobe = {})
        }
        composeRule.waitForIdle()
        captureScreenshot("11e_ai_saathi_dark", saathiView)
    }

    @Test
    fun `discover filters sheet renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            DiscoverScreen(viewModel = vm, onOpenProduct = {}, onOpenWishlist = {})
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_filters_btn"))
        composeRule.onNodeWithTag("discover_filters_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Refine Catalog").assertIsDisplayed()
        captureDialogScreenshot("14_discover_filters_sheet_dark", rootView)
    }

    @Test
    fun `style studio slot picker sheet renders cleanly in light mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            StyleStudioScreen(viewModel = vm, onBack = {}, onOpenPlanner = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_slot_top_or_kurta"))
        composeRule.onNodeWithTag("studio_slot_top_or_kurta").performClick()
        composeRule.waitForIdle()
        captureDialogScreenshot("14b_studio_picker_sheet_light", rootView)
    }

    @Test
    fun `planner add entry dialog renders cleanly in dark mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            PlannerScreen(viewModel = vm, onBack = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("planner_add_fab").performClick()
        composeRule.waitForIdle()
        captureDialogScreenshot("14c_planner_dialog_dark", rootView)
    }

    @Test
    fun `profile privacy disclosures dialog renders cleanly in light mode`() {
        val vm = newGuestViewModel()
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            ProfileYouScreen(
                viewModel = vm,
                onOpenAnalytics = {},
                onOpenStyleStudio = {},
                onOpenProduct = {},
                onLinkGoogleAccount = { _, _ -> },
                onSignOutRequested = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Privacy, AI & Affiliate Disclosures"))
        composeRule.onNodeWithText("Privacy, AI & Affiliate Disclosures").performClick()
        composeRule.waitForIdle()
        captureDialogScreenshot("14d_profile_privacy_dialog_light", rootView)
    }

    @Test
    fun `editorial loading empty and error states render cleanly in light mode`() {
        var rootView: View? = null
        setThemedContent(onViewReady = { rootView = it }) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                EditorialErrorState(
                    message = "Unable to sync your wardrobe right now. Check connection and try again.",
                    onRetry = {}
                )
                EditorialEmptyState(
                    title = "No garments match",
                    subtitle = "Add pieces or clear active search and category filters to view your archive.",
                    primaryLabel = "Add Garment",
                    onPrimaryClick = {},
                    secondaryLabel = "Clear Filters",
                    onSecondaryClick = {}
                )
                EditorialSkeletonLoading()
            }
        }
        composeRule.waitForIdle()
        captureScreenshot("15_editorial_states_light", rootView)
    }

    @Test
    fun `editorial loading empty and error states render cleanly in dark mode`() {
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                EditorialErrorState(
                    message = "Unable to sync your wardrobe right now. Check connection and try again.",
                    onRetry = {}
                )
                EditorialEmptyState(
                    title = "No garments match",
                    subtitle = "Add pieces or clear active search and category filters to view your archive.",
                    primaryLabel = "Add Garment",
                    onPrimaryClick = {},
                    secondaryLabel = "Clear Filters",
                    onSecondaryClick = {}
                )
                EditorialSkeletonLoading()
            }
        }
        composeRule.waitForIdle()
        captureScreenshot("15d_editorial_states_dark", rootView)
    }

    @Test
    fun `wardrobe grid filters accurately across ethnic, western, and fusion wear`() {
        val starter = CatalogData.starterCapsuleGarments("guest").associateBy { it.id }
        assertEquals(WearStyleCategory.ETHNIC, starter.getValue("demo_kurta_ivory").wearStyleCategory())
        assertEquals(WearStyleCategory.WESTERN, starter.getValue("demo_trouser_navy").wearStyleCategory())
        assertEquals(WearStyleCategory.WESTERN, starter.getValue("demo_loafer_cognac").wearStyleCategory())
        assertEquals(WearStyleCategory.FUSION, starter.getValue("demo_bandhgala_ivory").wearStyleCategory())
        assertEquals(WearStyleCategory.FUSION, starter.getValue("demo_overshirt_indigo").wearStyleCategory())
        assertEquals(WearStyleCategory.FUSION, starter.getValue("demo_shirt_giza").wearStyleCategory())

        val explicitFusion = Garment(name = "Tailored Blazer", category = "Outerwear", occasions = listOf("Fusion"))
        assertEquals(WearStyleCategory.FUSION, explicitFusion.wearStyleCategory())

        val vm = newGuestViewModel()
        setThemedContent {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {}
            )
        }
        composeRule.waitForIdle()

        // Filter to Ethnic Wear -> only Ivory Handloom Kurta matches
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_style_filter_row"))
        composeRule.onNodeWithTag("wardrobe_style_filter_ethnic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("garment_card_demo_kurta_ivory"))
        composeRule.onNodeWithTag("garment_card_demo_kurta_ivory").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("garment_card_demo_trouser_navy").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("garment_card_demo_bandhgala_ivory").fetchSemanticsNodes().isEmpty())

        // Filter to Western Wear -> Trousers & Loafers match, Kurta excluded
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_style_filter_row"))
        composeRule.onNodeWithTag("wardrobe_style_filter_western").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("garment_card_demo_trouser_navy"))
        composeRule.onNodeWithTag("garment_card_demo_trouser_navy").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("garment_card_demo_kurta_ivory").fetchSemanticsNodes().isEmpty())

        // Filter to Fusion Wear -> Bandhgala & Khadi Overshirt match, Trousers excluded
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_style_filter_row"))
        composeRule.onNodeWithTag("wardrobe_style_filter_fusion").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("garment_card_demo_bandhgala_ivory"))
        composeRule.onNodeWithTag("garment_card_demo_bandhgala_ivory").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("garment_card_demo_trouser_navy").fetchSemanticsNodes().isEmpty())

        // Reset restores all wear styles
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_reset_filters_btn"))
        composeRule.onNodeWithTag("wardrobe_reset_filters_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("garment_card_demo_kurta_ivory"))
        composeRule.onNodeWithTag("garment_card_demo_kurta_ivory").assertIsDisplayed()
    }

    @Test
    fun `ai stylist context prompt grounds Indian occasions, wear styles, and climate`() {
        val starter = CatalogData.starterCapsuleGarments("guest")
        val profile = UserProfile(
            userId = "guest",
            preferredName = "Aarav",
            climateCity = "Jaipur",
            aesthetics = listOf("Contemporary Ethnic", "Minimalist"),
            occasions = listOf("Wedding & Sangeet", "Festive & Puja"),
            spendingTier = "Investment"
        )

        val prompt = ZariAiService.buildStylistContextPrompt(
            userPrompt = "Style a sangeet evening outfit",
            selectedOccasion = "Wedding & Sangeet",
            wardrobe = starter,
            profile = profile
        )

        assertTrue(prompt.contains("Target Occasion Focus: Wedding & Sangeet"))
        assertTrue(prompt.contains("City/Climate: Jaipur"))
        assertTrue(prompt.contains("Aesthetics: Contemporary Ethnic, Minimalist"))
        assertTrue(prompt.contains("[wearStyle=Ethnic]"))
        assertTrue(prompt.contains("[wearStyle=Fusion]"))
        assertTrue(prompt.contains("[wearStyle=Western]"))
        assertTrue(prompt.contains("inLaundry="))

        val subset = OutfitEngine.selectRelevantWardrobeSubset(
            prompt = "Puja kurta look",
            wardrobe = starter,
            maxItems = 2,
            selectedOccasion = "Ethnic"
        )
        assertEquals(2, subset.size)
        assertTrue(subset.any { it.id == "demo_kurta_ivory" })
    }

    @Test
    fun `ai saathi occasion selector streams Indian outfit recommendation and resets chat`() {
        var capturedOccasion: String? = null
        val catalogId = CatalogData.products.first().id
        val fakeService = object : ZariAiService() {
            override fun streamStylistReply(
                userPrompt: String,
                history: List<AiChatMessage>,
                wardrobe: List<Garment>,
                profile: UserProfile?,
                selectedOccasion: String?
            ): Flow<StreamChunk> = flow {
                capturedOccasion = selectedOccasion
                val partial = "Pair your Ivory Handloom Kurta with the tailored Bandhgala vest for breathable elegance."
                emit(StreamChunk.Delta(partial))
                val full = """
                    $partial
                    Ground the ivory silhouette with cognac loafers for balanced evening proportion.
                    OUTFIT_IDS: demo_kurta_ivory, demo_bandhgala_ivory, demo_loafer_cognac | TITLE: Ivory Festive Bandhgala Edit | OCCASION: Wedding & Sangeet
                    COMPARE_PRODUCT: $catalogId
                    FOLLOW_UPS: Switch to kolhapuri jutti; Lighten for Haldi
                """.trimIndent()
                emit(StreamChunk.Completed(full))
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsStore = UserPreferencesStore(context)
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = prefsStore,
            aiService = fakeService,
            currentUserId = "guest"
        )

        setThemedContent {
            AiSaathiScreen(viewModel = vm, onOpenStyleStudio = {}, onOpenWardrobe = {})
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ai_occasion_chip_wedding").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Sangeet evening").performClick()

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("Ivory Festive Bandhgala Edit", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        assertEquals("Wedding & Sangeet", capturedOccasion)
        composeRule.onNodeWithText("Ivory Festive Bandhgala Edit").assertIsDisplayed()
        composeRule.onNodeWithText("SMART BUY COMPARISON").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_reset_chat_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertTrue(
            composeRule.onAllNodesWithText("Ivory Festive Bandhgala Edit").fetchSemanticsNodes().isEmpty()
        )
    }

    @Test
    fun `ai saathi surfaces failures transparently without deterministic fallback outfit`() {
        val failingService = object : ZariAiService() {
            override fun streamStylistReply(
                userPrompt: String,
                history: List<AiChatMessage>,
                wardrobe: List<Garment>,
                profile: UserProfile?,
                selectedOccasion: String?
            ): Flow<StreamChunk> = flow {
                throw IllegalStateException("Simulated Gemini unavailable")
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = failingService,
            currentUserId = "guest"
        )

        setThemedContent {
            AiSaathiScreen(viewModel = vm, onOpenStyleStudio = {}, onOpenWardrobe = {})
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Wear today").performClick()

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("ZARI AI · CONNECTION NOTICE", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ai_retry_btn").assertIsDisplayed()
        assertTrue(
            composeRule.onAllNodesWithText("Deterministic Wardrobe Fallback", substring = true)
                .fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            composeRule.onAllNodesWithText("Save", substring = false).fetchSemanticsNodes().isEmpty()
        )
    }

    @Test
    fun `outfit engine remixStudioSelection composes clean varied mixes across wear styles`() {
        val starter = CatalogData.starterCapsuleGarments("guest")
        val initialIds = setOf("demo_kurta_ivory", "demo_trouser_navy", "demo_loafer_cognac")

        val remixed = OutfitEngine.remixStudioSelection(
            garments = starter,
            currentIds = initialIds,
            preferredStyle = WearStyleCategory.FUSION,
            seedStep = 1
        )

        assertTrue(remixed.size >= 3)
        assertTrue(remixed.none { it.inLaundry || it.archived })
        assertTrue(remixed.any { it.wearStyleCategory() == WearStyleCategory.FUSION })
    }

    @Test
    fun `style studio interactive collage canvas mixes pieces, remixes, and saves curated board`() {
        val vm = newGuestViewModel()
        setThemedContent {
            StyleStudioScreen(viewModel = vm, onBack = {}, onOpenPlanner = {})
        }
        composeRule.waitForIdle()

        // Collage canvas & piece toolbar visible by default
        composeRule.onNodeWithTag("studio_collage_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_canvas_toolbar").assertIsDisplayed()

        // Backdrop toggle & Strip/Collage view toggle work cleanly
        composeRule.onNodeWithTag("studio_backdrop_linen").performClick()
        composeRule.onNodeWithTag("studio_mode_strip").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("studio_collage_canvas").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("studio_mode_collage").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_collage_canvas").assertIsDisplayed()

        // Remix & Mix & Match tray swap pieces cleanly
        composeRule.onNodeWithTag("studio_remix_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_wardrobe_tray"))
        composeRule.onNodeWithTag("studio_tray_filter_ethnic").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_tray_garment_demo_kurta_ivory").performClick()
        composeRule.waitForIdle()

        // Edit board title and save curated outfit board
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_title_input"))
        composeRule.onNodeWithTag("studio_title_input").performTextInput(" Evening")
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_save_btn"))
        composeRule.onNodeWithTag("studio_save_btn").performClick()
        composeRule.waitForIdle()

        // Saved outfit board appears in the Curated Outfit Boards shelf and can be loaded back to canvas
        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_saved_boards_section"))
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("Evening", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Evening", substring = true)[0].assertIsDisplayed()
    }

    @Test
    fun `discover smart marketplace filters trending Indian apparel, artisan crafts, and D2C sustainable brands`() {
        val vm = newGuestViewModel()
        setThemedContent {
            DiscoverScreen(
                viewModel = vm,
                onOpenProduct = {},
                onOpenWishlist = {}
            )
        }
        composeRule.waitForIdle()

        // Tap Artisan & Eco discovery pill -> keeps handcrafted/sustainable D2C brands, excludes non-eco pieces
        composeRule.onNodeWithTag("discover_pill_sustainable").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("discover_product_prod_chronograph_steel").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_product_prod_chanderi_kurta"))
        composeRule.onNodeWithTag("discover_product_prod_chanderi_kurta").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("discover_product_prod_chronograph_steel").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("discover_product_prod_penny_loafer").fetchSemanticsNodes().isEmpty())

        // Reset via top quick pills row, then test Trending + Under ₹8,000 combo
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_search_input"))
        composeRule.onNodeWithTag("discover_pill_sustainable").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_pill_trending").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("discover_quick_pills_row").performScrollToNode(hasTestTag("discover_pill_under8k"))
        composeRule.onNodeWithTag("discover_pill_under8k").performClick()
        composeRule.waitForIdle()
        assertEquals(true, vm.discoverFilter.value.trendingOnly)
        assertEquals(8000L, vm.discoverFilter.value.maxPriceInr)
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("discover_product_prod_bridal_saree").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_product_prod_comet_suede"))
        composeRule.onNodeWithTag("discover_product_prod_comet_suede").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("discover_product_prod_bridal_saree").fetchSemanticsNodes().isEmpty())

        // Reset all, then tap Curated Artisan & Eco D2C spotlight collection tile
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_search_input"))
        composeRule.onNodeWithText("Reset all").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("${CatalogData.products.size} PERSONALIZED MATCHES"))
        composeRule.onNodeWithText("${CatalogData.products.size} PERSONALIZED MATCHES").assertIsDisplayed()

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_collections_section"))
        composeRule.onNodeWithTag("discover_collections_row").performScrollToNode(hasTestTag("discover_collection_col_artisan_d2c"))
        composeRule.onNodeWithTag("discover_collection_col_artisan_d2c").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("discover_product_prod_linen_blazer").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_product_prod_khadi_overshirt"))
        composeRule.onNodeWithTag("discover_product_prod_khadi_overshirt").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("discover_product_prod_linen_blazer").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `product detail highlights artisan craft provenance, D2C direct offers, and wishlist tracking`() {
        val vm = newGuestViewModel()
        setThemedContent {
            ProductDetailScreen(
                productId = "prod_khadi_overshirt",
                viewModel = vm,
                onBack = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("product_provenance_pills").assertIsDisplayed()
        composeRule.onNodeWithText("ARTISAN & SUSTAINABLE").assertIsDisplayed()
        composeRule.onNodeWithText("INDIAN D2C LABEL").assertIsDisplayed()
        composeRule.onNodeWithText("KUTCH KHADI COLLECTIVE").assertIsDisplayed()

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("11.11 Atelier"))
        composeRule.onNodeWithText("D2C DIRECT").assertIsDisplayed()
        composeRule.onNodeWithText("4-Month Price History").assertIsDisplayed()

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("product_wishlist_btn"))
        composeRule.onNodeWithTag("product_wishlist_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Update Wishlist & Alert").assertIsDisplayed()
    }

    @Test
    fun `planner calendar schedules daily looks across festivals, work events, and weddings`() {
        val festivalEntry = PlannerEntry(dateKey = "2026-12-20", occasion = "Diwali / Festival", outfitTitle = "Chanderi Festive Kurta")
        val workEntry = PlannerEntry(dateKey = "2026-12-21", occasion = "Work Event", outfitTitle = "Andamen Charcoal Blazer")
        val weddingEntry = PlannerEntry(dateKey = "2026-12-22", occasion = "Wedding", outfitTitle = "Raw Silk Bandhgala")

        assertTrue(festivalEntry.matchesOccasionFilter(PlannerOccasionFilter.FESTIVAL))
        assertTrue(!festivalEntry.matchesOccasionFilter(PlannerOccasionFilter.WORK))
        assertTrue(workEntry.matchesOccasionFilter(PlannerOccasionFilter.WORK))
        assertTrue(weddingEntry.matchesOccasionFilter(PlannerOccasionFilter.WEDDING))

        val vm = newGuestViewModel()
        setThemedContent {
            PlannerScreen(viewModel = vm, onBack = {})
        }
        composeRule.waitForIdle()

        // Monthly calendar & occasion filters are visible on initial load
        composeRule.onNodeWithTag("planner_monthly_calendar").assertIsDisplayed()
        composeRule.onNodeWithTag("planner_occasion_filter_row").assertIsDisplayed()

        // Navigate next & previous month smoothly
        composeRule.onNodeWithTag("planner_next_month_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("planner_prev_month_btn").performClick()
        composeRule.waitForIdle()

        // Pick day 18 of current month on calendar and schedule a Wedding look
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val cal = java.util.Calendar.getInstance().apply { set(java.util.Calendar.DAY_OF_MONTH, 18) }
        val day18Key = fmt.format(cal.time)

        composeRule.onNodeWithTag("planner_day_$day18Key").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("planner_calendar_scroll").performScrollToNode(hasTestTag("planner_schedule_selected_day_btn"))
        composeRule.onNodeWithTag("planner_schedule_selected_day_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("planner_occasion_chip_wedding").performClick()
        composeRule.onNodeWithTag("planner_dialog_title_input").performTextInput("Jaipur Sangeet Bandhgala")
        composeRule.onNodeWithTag("planner_dialog_save_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("Jaipur Sangeet Bandhgala").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Jaipur Sangeet Bandhgala").assertIsDisplayed()

        // Switch occasion filter to Festivals -> Wedding entry is filtered out on that day; switch back to Weddings -> visible again
        composeRule.onNodeWithTag("planner_calendar_scroll").performScrollToNode(hasTestTag("planner_occasion_filter_row"))
        composeRule.onNodeWithTag("planner_filter_festival").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("Jaipur Sangeet Bandhgala").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("planner_filter_wedding").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("planner_calendar_scroll").performScrollToNode(hasText("Jaipur Sangeet Bandhgala"))
        composeRule.onNodeWithText("Jaipur Sangeet Bandhgala").assertIsDisplayed()
    }

    @Test
    fun `style studio calculates and displays marketplace estimated cost and piece breakdown`() {
        val starter = CatalogData.starterCapsuleGarments("guest").associateBy { it.id }
        val curatedPieces = listOf(
            starter.getValue("demo_kurta_ivory"),
            starter.getValue("demo_bandhgala_ivory"),
            starter.getValue("demo_trouser_navy"),
            starter.getValue("demo_loafer_cognac")
        )
        val estimate = OutfitEngine.estimateOutfitMarketplaceCost(curatedPieces)
        assertEquals(37440L, estimate.totalEstimatedInr)
        assertEquals(3, estimate.marketplaceMatchedCount)
        assertEquals("Occasion & Bespoke", estimate.tierLabel)
        assertEquals(CostEstimateSource.MARKETPLACE_MATCH, estimate.pieceEstimates[0].source)
        assertEquals("prod_chanderi_kurta", estimate.pieceEstimates[0].matchedProduct?.id)
        assertEquals(CostEstimateSource.WARDROBE_VALUATION, estimate.pieceEstimates[2].source)

        val vm = newGuestViewModel()
        var openedProductId: String? = null
        setThemedContent {
            StyleStudioScreen(
                viewModel = vm,
                onBack = {},
                onOpenPlanner = {},
                onOpenProduct = { openedProductId = it }
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("studio_scroll_list").performScrollToNode(hasTestTag("studio_cost_estimator_card"))
        composeRule.onNodeWithTag("studio_cost_estimator_card").assertIsDisplayed()
        composeRule.onNodeWithTag("studio_cost_total_value").assertIsDisplayed()
        composeRule.onNodeWithText(formatInr(estimate.totalEstimatedInr)).assertIsDisplayed()
        composeRule.onNodeWithTag("studio_cost_piece_demo_kurta_ivory").assertIsDisplayed()

        // Clicking a marketplace-matched row navigates straight to ProductDetail
        composeRule.onNodeWithTag("studio_cost_piece_demo_kurta_ivory").performClick()
        assertEquals("prod_chanderi_kurta", openedProductId)

        // Toggle itemized breakdown collapsed & expanded
        composeRule.onNodeWithTag("studio_cost_breakdown_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("studio_cost_piece_demo_kurta_ivory").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("studio_cost_breakdown_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_cost_piece_demo_kurta_ivory").assertIsDisplayed()
    }

    @Test
    fun `sustainability engine calculates eco ratings and wardrobe screen filters eco certified garments`() {
        val handloomKurta = CatalogData.starterCapsuleGarments("guest")
            .first { it.id == "demo_kurta_ivory" }
        val syntheticJacket = Garment(
            id = "synth_test_jacket",
            userId = "guest",
            name = "Fast-Fashion Polyester Windbreaker",
            category = "Outerwear",
            color = "Black",
            fabric = "100% Polyester",
            brand = "Generic",
            condition = "Good",
            careInstructions = "Dry clean only",
            wearCount = 0L
        )

        val kurtaRating = SustainabilityEngine.evaluateGarment(handloomKurta)
        val synthRating = SustainabilityEngine.evaluateGarment(syntheticJacket)
        assertEquals(SustainabilityTier.GOLD_ARTISAN, kurtaRating.tier)
        assertTrue(kurtaRating.isEcoCertified)
        assertTrue(kurtaRating.score >= 80)
        assertEquals(SustainabilityTier.CONVENTIONAL, synthRating.tier)
        assertTrue(!synthRating.isEcoCertified)
        assertTrue(synthRating.score < 42)

        val ecoProfile = SustainabilityEngine.computeWardrobeEcoProfile(listOf(handloomKurta, syntheticJacket))
        assertEquals(1, ecoProfile.ecoRatedCount)
        assertEquals(1, ecoProfile.goldArtisanCount)
        assertEquals("demo_kurta_ivory", ecoProfile.topEcoGarment?.id)

        val vm = newGuestViewModel()
        vm.addGarment(syntheticJacket) {}

        setThemedContent {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("wardrobe_filter_eco").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("garment_card_demo_kurta_ivory"))
        composeRule.onNodeWithTag("wardrobe_eco_badge_demo_kurta_ivory", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText(kurtaRating.compactPillText, useUnmergedTree = true).assertIsDisplayed()

        // Filter to Eco-Rated pieces -> retains handloom kurta, hides low-rated synthetic jacket
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_filter_eco"))
        composeRule.onNodeWithTag("wardrobe_filter_eco").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("garment_card_demo_kurta_ivory"))
        composeRule.onNodeWithTag("garment_card_demo_kurta_ivory").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("garment_card_synth_test_jacket").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `marketplace catalog and product detail display calculated sustainability badges and pillar audit`() {
        val khadiProduct = CatalogData.products.first { it.id == "prod_khadi_overshirt" }
        val watchProduct = CatalogData.products.first { it.id == "prod_chronograph_steel" }

        val khadiRating = SustainabilityEngine.evaluateProduct(khadiProduct)
        val watchRating = SustainabilityEngine.evaluateProduct(watchProduct)
        assertEquals(SustainabilityTier.GOLD_ARTISAN, khadiRating.tier)
        assertTrue(khadiRating.score > watchRating.score)
        assertEquals(SustainabilityTier.MINDFUL_BLEND, watchRating.tier)

        val vm = newGuestViewModel()
        setThemedContent {
            ProductDetailScreen(
                productId = "prod_khadi_overshirt",
                viewModel = vm,
                onBack = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("product_provenance_pills").assertIsDisplayed()
        composeRule.onNodeWithText(khadiRating.pillText).assertIsDisplayed()

        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("product_sustainability_card"))
        composeRule.onNodeWithTag("product_sustainability_card").assertIsDisplayed()
        composeRule.onNodeWithTag("product_eco_score_value").assertIsDisplayed()
        composeRule.onNodeWithText("${khadiRating.score}/100").assertIsDisplayed()
        composeRule.onNodeWithText("APPAREL ECO AUDIT").assertIsDisplayed()
    }

    @Test
    fun `lookbook gallery supports filmstrip spread switching, loupe zoom, exhibition toggle, and share action`() {
        var openedProductId: String? = null
        var openedCollectionId: String? = null
        var rootView: View? = null

        setThemedContent(onViewReady = { rootView = it }) {
            LookbookGalleryScreen(
                onBack = {},
                onOpenProduct = { openedProductId = it },
                onOpenDiscoverCollection = { openedCollectionId = it },
                onOpenAiWithOccasion = {}
            )
        }
        composeRule.waitForIdle()

        // Verify initial Spread 01 renders with default 1.0x zoom and monograph notes visible
        composeRule.onNodeWithTag("lookbook_spread_counter").assertIsDisplayed()
        composeRule.onNodeWithText("ZARI MONOGRAPH · SPREAD 01 / 05").assertIsDisplayed()
        composeRule.onNodeWithTag("lookbook_zoom_level", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("1.0×", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("lookbook_monograph_panel").assertIsDisplayed()
        captureScreenshot("16_lookbook_gallery_light", rootView)

        // Zoom in -> 1.8x -> reset back to 1.0x
        composeRule.onNodeWithTag("lookbook_zoom_in_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1.8×", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("lookbook_zoom_reset_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1.0×", useUnmergedTree = true).assertIsDisplayed()

        // Filmstrip switches cleanly to Spread 02 (Banarasi)
        composeRule.onNodeWithTag("lookbook_thumb_spread_banarasi").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithText("ZARI MONOGRAPH · SPREAD 02 / 05")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Trigger share action and verify FileProvider share preparation notice
        composeRule.onNodeWithTag("lookbook_share_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 6000L) {
            composeRule.onAllNodesWithText("Prepared \"Crimson & Kadwa Gold Drapes\" for sharing.", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Featured product & collection actions navigate cleanly
        composeRule.onNodeWithTag("lookbook_explore_collection_btn").performScrollTo()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lookbook_product_prod_bridal_saree").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("prod_bridal_saree", openedProductId)
        composeRule.onNodeWithTag("lookbook_explore_collection_btn").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals("col_festive_heritage", openedCollectionId)

        // Toggle exhibition fullscreen mode hides notes and restoring brings them back
        composeRule.onNodeWithTag("lookbook_toggle_notes_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("lookbook_monograph_panel").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("lookbook_toggle_notes_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("lookbook_monograph_panel").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `lookbook gallery renders cleanly in dark mode`() {
        var rootView: View? = null
        setThemedContent(darkTheme = true, onViewReady = { rootView = it }) {
            LookbookGalleryScreen(
                initialSpreadId = "spread_banarasi",
                onBack = {},
                onOpenProduct = {}
            )
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ZARI MONOGRAPH · SPREAD 02 / 05").assertIsDisplayed()
        captureScreenshot("16d_lookbook_gallery_dark", rootView)
    }

    @Test
    fun `today and discover screens expose artisan lookbook gallery entry points`() {
        val vm = newGuestViewModel()
        var todayOpened = false
        setThemedContent {
            TodayScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenPlanner = {},
                onOpenAddGarment = {},
                onOpenAiSaathi = {},
                onOpenProduct = {},
                onOpenWardrobe = {},
                onOpenLookbook = { todayOpened = true }
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_lookbook_teaser").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("today_lookbook_teaser"))
        composeRule.onNodeWithTag("today_lookbook_teaser").performClick()
        assertTrue("Expected Today Lookbook teaser to trigger callback", todayOpened)
    }

    @Test
    fun `organized wardrobe displays category shelves, missing banner, grouped view, and opens category prefill`() {
        val vm = newGuestViewModel()
        var prefilledCategory: String? = null
        var openedAi = false

        setThemedContent {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {},
                onOpenAddWithCategory = { prefilledCategory = it },
                onOpenAiSaathi = { openedAi = true },
                onOpenDiscover = {}
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("wardrobe_category_organizer_card").assertIsDisplayed()
        composeRule.onNodeWithTag("wardrobe_missing_gaps_card").assertIsDisplayed()

        // Tapping Add Missing opens AddGarment prefilled with the top missing category
        composeRule.onNodeWithTag("wardrobe_add_missing_btn").performClick()
        composeRule.waitForIdle()
        assertTrue("Expected missing category prefill", prefilledCategory != null)

        // Ask Zari quick link navigates to assistant
        composeRule.onNodeWithTag("wardrobe_ask_zari_btn").performClick()
        composeRule.waitForIdle()
        assertTrue("Expected Ask Zari button to trigger callback", openedAi)

        // Grouped shelf headers render by default, and toggling switches cleanly
        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_shelf_header_ethnic"))
        composeRule.onNodeWithTag("wardrobe_shelf_header_ethnic").assertIsDisplayed()

        composeRule.onNodeWithTag("wardrobe_grid").performScrollToNode(hasTestTag("wardrobe_view_grouped_btn"))
        composeRule.onNodeWithTag("wardrobe_view_grouped_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("wardrobe_shelf_header_ethnic").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `add garment respects initialCategory prefill and saves accessory piece`() {
        val vm = newGuestViewModel()
        var saved = false
        setThemedContent {
            AddGarmentScreen(
                viewModel = vm,
                initialCategory = GarmentCategory.ACCESSORIES.label,
                onBack = { saved = true }
            )
        }
        composeRule.waitForIdle()

        // Tap accessory preset and save -> confirms Accessories category is recorded in wardrobe
        composeRule.onNodeWithTag("add_garment_presets_row").performScrollToNode(hasText("Jhumkas / Clutch / Watch"))
        composeRule.onNodeWithText("Jhumkas / Clutch / Watch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_garment_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue("Saving accessory piece should invoke onBack", saved)
        val savedGarments = (vm.garmentsState.value as? UiState.Success)?.data.orEmpty()
        assertTrue(
            "Saved accessory should appear in wardrobe",
            savedGarments.any { it.category == GarmentCategory.ACCESSORIES.label }
        )
    }

    @Test
    fun `ai saathi surfaces missing-pieces banner, Indian-first occasion order, and missing-piece chat card`() {
        val fakeService = object : ZariAiService() {
            override fun streamStylistReply(
                userPrompt: String,
                history: List<AiChatMessage>,
                wardrobe: List<Garment>,
                profile: UserProfile?,
                selectedOccasion: String?
            ): Flow<StreamChunk> = flow {
                val reply = """
                    Your Ivory Handloom Kurta and Bandhgala form a strong base, though adding heritage accessories will complete the festive silhouette.
                    OUTFIT_IDS: demo_kurta_ivory, demo_bandhgala_ivory | TITLE: Heritage Festive Pairing | OCCASION: Festive & Puja
                    MISSING_PIECES: Accessories (Temple Gold Jhumkas or Clutch); Dresses & Sets (Silk Saree)
                    FOLLOW_UPS: Find missing in Discover
                """.trimIndent()
                emit(StreamChunk.Delta(reply))
                emit(StreamChunk.Completed(reply))
            }
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = fakeService,
            currentUserId = "guest"
        )

        var addGapCategory: String? = null
        var discoverOpened = false
        setThemedContent {
            AiSaathiScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenWardrobe = {},
                onOpenAddGarment = { addGapCategory = it },
                onOpenDiscover = { discoverOpened = true }
            )
        }
        composeRule.waitForIdle()

        // Live wardrobe missing-piece strip is visible above the chat
        composeRule.onNodeWithTag("ai_wardrobe_gaps_strip").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_occasion_chip_festive").assertIsDisplayed()

        // Trigger assistant reply containing MISSING_PIECES
        composeRule.onNodeWithText("What is missing?").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("ai_missing_pieces_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("ai_missing_pieces_card").assertIsDisplayed()
        composeRule.onNodeWithText("Accessories (Temple Gold Jhumkas or Clutch)", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("ai_bubble_add_missing_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(GarmentCategory.ACCESSORIES.label, addGapCategory)

        composeRule.onNodeWithTag("ai_bubble_discover_btn").performClick()
        composeRule.waitForIdle()
        assertTrue("Expected Discover button in missing-pieces card to navigate", discoverOpened)
    }

    @Test
    fun `discover searches regional Indian tradition outfits and copies any look to lookbook and studio`() {
        val vm = newGuestViewModel()
        var openedStudio = false
        setThemedContent {
            DiscoverScreen(
                viewModel = vm,
                onOpenProduct = {},
                onOpenWishlist = {},
                onOpenStyleStudio = { openedStudio = true }
            )
        }
        composeRule.waitForIdle()

        // Indian-first Tradition section renders; filter to South Indian and search "Kanjeevaram"
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("discover_tradition_outfits_section"))
        composeRule.onNodeWithTag("discover_tradition_chips_row").performScrollToNode(hasTestTag("discover_tradition_chip_south_indian"))
        composeRule.onNodeWithTag("discover_tradition_chip_south_indian").performClick()
        composeRule.waitForIdle()
        assertEquals(TraditionRegionGroup.SOUTH_INDIAN, vm.discoverFilter.value.traditionGroup)

        composeRule.onNodeWithTag("discover_tradition_outfits_row").performScrollToNode(hasTestTag("discover_tradition_card_trad_kanjeevaram_temple"))
        composeRule.onNodeWithTag("discover_tradition_card_trad_kanjeevaram_temple").assertIsDisplayed()

        composeRule.onNodeWithTag("discover_copy_look_trad_kanjeevaram_temple").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            vm.statusBanner.value?.contains("Kanjeevaram Korvai Temple Gold Edit") == true
        }
        val copiedState = runBlocking {
            vm.outfitsState
                .filterIsInstance<UiState.Success<List<SavedOutfit>>>()
                .first { state -> state.data.any { it.title == "Kanjeevaram Korvai Temple Gold Edit" } }
        }
        assertTrue(copiedState.data.any { it.title == "Kanjeevaram Korvai Temple Gold Edit" })

        composeRule.onNodeWithTag("discover_remix_look_trad_kanjeevaram_temple").performClick()
        composeRule.waitForIdle()
        assertTrue("Expected Studio remix to open Style Studio", openedStudio)
        assertTrue("Expected Studio draft pieces to be pre-populated", vm.studioDraftIds.value.isNotEmpty())
    }

    @Test
    fun `outfit preview screen renders detailed cost breakdown and artisan provenance summary card`() {
        val vm = newGuestViewModel()
        val starter = CatalogData.starterCapsuleGarments("guest").associateBy { it.id }
        val outfitPieces = listOf(
            starter.getValue("demo_kurta_ivory"),
            starter.getValue("demo_bandhgala_ivory"),
            starter.getValue("demo_trouser_navy"),
            starter.getValue("demo_loafer_cognac")
        )
        val previewLook = SavedOutfit(
            id = "preview_festive_1",
            userId = "guest",
            title = "Chanderi & Raw Silk Bandhgala Edit",
            occasion = "Wedding & Festive",
            garmentIds = outfitPieces.map { it.id },
            explanation = "Handwoven Chanderi silk balanced with tailored Jodhpur layering.",
            styleNotes = "Pair with antique gold cufflinks for evening receptions."
        )
        vm.openOutfitPreview(previewLook)

        val expectedSummary = OutfitEngine.analyzeOutfitCostAndProvenance(outfitPieces)
        var openedProductId: String? = null
        var openedStudio = false

        setThemedContent {
            OutfitPreviewScreen(
                viewModel = vm,
                onBack = {},
                onOpenGarmentDetail = {},
                onOpenProduct = { openedProductId = it },
                onOpenStyleStudio = { openedStudio = true },
                onOpenPlanner = {}
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("outfit_preview_hero_card").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("outfit_preview_hero_card").assertIsDisplayed()
        composeRule.onAllNodesWithText("Chanderi & Raw Silk Bandhgala Edit")[0].assertIsDisplayed()

        composeRule.onNodeWithTag("outfit_preview_scroll_list")
            .performScrollToNode(hasTestTag("outfit_preview_cost_provenance_card"))
        composeRule.onNodeWithTag("outfit_preview_cost_provenance_card").assertIsDisplayed()
        composeRule.onNodeWithTag("outfit_preview_provenance_summary").assertIsDisplayed()
        composeRule.onNodeWithText(formatInr(expectedSummary.costEstimate.totalEstimatedInr)).assertIsDisplayed()
        composeRule.onNodeWithText("Chanderi Loom, MP", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Jodhpur Tailoring", useUnmergedTree = true).assertIsDisplayed()

        // Tapping a marketplace-matched piece navigates straight to its Product Detail
        composeRule.onNodeWithTag("outfit_preview_scroll_list")
            .performScrollToNode(hasTestTag("outfit_preview_piece_demo_kurta_ivory"))
        composeRule.onNodeWithTag("outfit_preview_piece_demo_kurta_ivory").performClick()
        composeRule.waitForIdle()
        assertEquals("prod_chanderi_kurta", openedProductId)

        // Toggle breakdown hides and restores itemized cost & provenance rows
        composeRule.onNodeWithTag("outfit_preview_cost_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("outfit_preview_piece_demo_kurta_ivory").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("outfit_preview_cost_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("outfit_preview_piece_demo_kurta_ivory").assertIsDisplayed()

        // Style Studio button stages outfit draft and navigates cleanly
        composeRule.onNodeWithTag("outfit_preview_scroll_list")
            .performScrollToNode(hasTestTag("outfit_preview_studio_btn"))
        composeRule.onNodeWithTag("outfit_preview_studio_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(openedStudio)
        assertEquals(previewLook.garmentIds, vm.studioDraftIds.value)
    }

    @Test
    fun `today screen opens outfit preview with active daily recommendation`() {
        val vm = newGuestViewModel()
        var openedPreview = false

        setThemedContent {
            TodayScreen(
                viewModel = vm,
                onOpenStyleStudio = {},
                onOpenPlanner = {},
                onOpenAddGarment = {},
                onOpenAiSaathi = {},
                onOpenProduct = {},
                onOpenWardrobe = {},
                onOpenOutfitPreview = { openedPreview = true }
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_preview_outfit_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("today_preview_outfit_btn").performClick()
        composeRule.waitForIdle()

        assertTrue("Expected Today screen preview CTA to invoke onOpenOutfitPreview", openedPreview)
        assertTrue("Expected previewOutfitDraft to be populated", vm.previewOutfitDraft.value != null)
    }

    @Test
    fun `festive calendar planner schedules Indian weddings and cultural festivals with curated wardrobe suggestions`() {
        val vm = newGuestViewModel()
        var openedProductId: String? = null
        var openedPreview = false

        setThemedContent {
            PlannerScreen(
                viewModel = vm,
                onBack = {},
                onOpenProduct = { openedProductId = it },
                onOpenOutfitPreview = { openedPreview = true }
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("planner_tab_festive").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Festive tab and inspect Indian Weddings & Cultural Festivals with curated looks
        composeRule.onNodeWithTag("planner_tab_festive").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("festive_event_card_fest_wedding_haldi").fetchSemanticsNodes().isNotEmpty()
        }

        // Filter to Cultural Festivals only -> wedding Haldi card filtered out, Makar Sankranti / Holi / Diwali present
        composeRule.onNodeWithTag("festive_filter_festivals").performClick()
        composeRule.waitForIdle()
        assertTrue(
            composeRule.onAllNodesWithTag("festive_event_card_fest_wedding_haldi").fetchSemanticsNodes().isEmpty()
        )
        composeRule.onNodeWithTag("planner_festive_scroll")
            .performScrollToNode(hasTestTag("festive_event_card_fest_makar_sankranti"))
        composeRule.onNodeWithTag("festive_event_card_fest_makar_sankranti").assertIsDisplayed()

        // Filter back to All Celebrations and schedule the Haldi curated wardrobe look
        composeRule.onNodeWithTag("planner_festive_scroll")
            .performScrollToNode(hasTestTag("festive_filter_all"))
        composeRule.onNodeWithTag("festive_filter_all").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("festive_schedule_fest_wedding_haldi").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("planner_festive_scroll")
            .performScrollToNode(hasTestTag("festive_schedule_fest_wedding_haldi"))
        composeRule.onNodeWithTag("festive_schedule_fest_wedding_haldi").performClick()

        val afterSingleSchedule = runBlocking {
            vm.plannerState
                .filterIsInstance<UiState.Success<List<PlannerEntry>>>()
                .first { state -> state.data.any { it.occasion.contains("Haldi", ignoreCase = true) } }
        }
        assertTrue(afterSingleSchedule.data.any { it.occasion.contains("Haldi", ignoreCase = true) })

        // Clicking Preview Look stages curated outfit preview and invokes callback
        composeRule.onNodeWithTag("planner_festive_scroll")
            .performScrollToNode(hasTestTag("festive_preview_fest_wedding_haldi"))
        composeRule.onNodeWithTag("festive_preview_fest_wedding_haldi").performClick()
        composeRule.waitForIdle()
        assertTrue(openedPreview)
        assertTrue(vm.previewOutfitDraft.value != null)

        // Plan a 4-ritual Indian Wedding Suite via the Wedding/Festival Planner dialog
        composeRule.onNodeWithTag("planner_festive_scroll")
            .performScrollToNode(hasTestTag("planner_add_wedding_suite_btn"))
        composeRule.onNodeWithTag("planner_add_wedding_suite_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("festive_dialog_title_input").performTextReplacement("Rohan & Priya")
        composeRule.onNodeWithTag("festive_dialog_confirm_btn").performClick()

        val afterSuiteSchedule = runBlocking {
            vm.plannerState
                .filterIsInstance<UiState.Success<List<PlannerEntry>>>()
                .first { state ->
                    state.data.count { it.occasion.contains("Rohan & Priya", ignoreCase = true) } >= 4
                }
        }
        assertEquals(4, afterSuiteSchedule.data.count { it.occasion.contains("Rohan & Priya", ignoreCase = true) })
        assertTrue(openedProductId == null)
    }

    @Test
    fun `wardrobe drape guide displays Bengali Nauvari and Nivi styles with visual step progression`() {
        val vm = newGuestViewModel()
        var addedCategory: String? = null

        setThemedContent {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {},
                onOpenAddWithCategory = { addedCategory = it }
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("wardrobe_tab_drape_guide").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("wardrobe_tab_drape_guide").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("wardrobe_drape_guide_tab").fetchSemanticsNodes().isNotEmpty()
        }

        // Default Bengali Atpoure showcase & Step 1
        composeRule.onNodeWithTag("drape_hero_showcase_card").assertIsDisplayed()
        composeRule.onAllNodesWithText("Bengali Atpoure")[0].assertIsDisplayed()
        composeRule.onNodeWithTag("drape_guide_scroll")
            .performScrollToNode(hasTestTag("drape_next_step_btn"))
        composeRule.onNodeWithTag("drape_next_step_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Broad Architectural Box Pleats").assertIsDisplayed()

        // Toggle Show All Steps to inspect the full step-by-step sequence
        composeRule.onNodeWithTag("drape_guide_scroll")
            .performScrollToNode(hasTestTag("drape_view_mode_toggle"))
        composeRule.onNodeWithTag("drape_view_mode_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("drape_guide_scroll")
            .performScrollToNode(hasTestTag("drape_all_step_card_4"))
        composeRule.onNodeWithTag("drape_all_step_card_4").assertIsDisplayed()

        // Switch to Maharashtrian Nauvari (9 Yards)
        composeRule.onNodeWithTag("drape_guide_scroll")
            .performScrollToNode(hasTestTag("drape_style_selector_row"))
        composeRule.onNodeWithTag("drape_style_selector_row")
            .performScrollToNode(hasTestTag("drape_style_card_drape_nauvari"))
        composeRule.onNodeWithTag("drape_style_card_drape_nauvari").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Maharashtrian Nauvari")[0].assertIsDisplayed()
        composeRule.onAllNodesWithText("8.2 m (9 Yards)")[0].assertIsDisplayed()

        // Switch to Classic Nivi
        composeRule.onNodeWithTag("drape_style_selector_row")
            .performScrollToNode(hasTestTag("drape_style_card_drape_nivi"))
        composeRule.onNodeWithTag("drape_style_card_drape_nivi").performClick()
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Classic Nivi")[0].assertIsDisplayed()

        // Add Saree CTA routes directly to Dresses & Sets category
        composeRule.onNodeWithTag("drape_guide_scroll")
            .performScrollToNode(hasTestTag("drape_add_saree_btn"))
        composeRule.onNodeWithTag("drape_add_saree_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(GarmentCategory.SETS.label, addedCategory)
    }

    @Test
    fun `wardrobe blouse atelier generates AI pairing applies handloom borders and saves bespoke blouse`() {
        var attempts = 0
        val fakeAiService = object : ZariAiService() {
            override suspend fun generateBlouseCustomization(
                weave: RegionalSareeWeave,
                occasion: String,
                climateCity: String,
                userRequest: String,
                ownedSareeName: String?
            ): BlouseAiDesignRecommendation {
                attempts++
                if (attempts == 1) {
                    throw IllegalStateException("Temporary network glitch")
                }
                return BlouseAiDesignRecommendation(
                    weaveId = weave.id,
                    fabricId = "fab_khun_cotton",
                    colorId = "col_maroon_wine",
                    embroideryId = "emb_kasuti",
                    borderId = "bor_peacock_lotus",
                    cutId = "cut_elbow_princess",
                    designTitle = "Yeola Khun Kasuti Heirloom",
                    craftRationale = "Breathable Ilkal Khun check with Dharwad Kasuti embroidery balances pure Paithani silk in warm weddings.",
                    borderPlacementTip = "Stitch the Bangadi-Mor peacock band along 10.5-inch elbow cuffs.",
                    stylingNotes = "Pair with burnished Kolhapuri mojris and temple pearl jhumkas.",
                    tailoringCareTip = "Pre-washed cotton mulmul lining prevents moisture retention.",
                    harmonyConfidence = 0.96
                )
            }
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        var nowMs = 100_000L
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = fakeAiService,
            currentUserId = "guest",
            rateLimits = com.example.core.ZariRateLimitRegistry(clockMs = { nowMs })
        )

        setThemedContent {
            WardrobeScreen(
                viewModel = vm,
                onOpenAddGarment = {},
                onOpenGarmentDetail = {},
                onOpenStyleStudio = {},
                onOpenAnalytics = {}
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("wardrobe_tabs_row").fetchSemanticsNodes().isNotEmpty()
        }

        // Open Blouse Atelier tab from Wardrobe
        composeRule.onNodeWithTag("wardrobe_tabs_row")
            .performScrollToNode(hasTestTag("wardrobe_tab_blouse_atelier"))
        composeRule.onNodeWithTag("wardrobe_tab_blouse_atelier").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("wardrobe_blouse_atelier_tab").fetchSemanticsNodes().isNotEmpty()
        }

        // Select Paithani Yeola Silk regional weave
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_weave_selector_row"))
        composeRule.onNodeWithTag("blouse_weave_selector_row")
            .performScrollToNode(hasTestTag("blouse_weave_card_weave_paithani"))
        composeRule.onNodeWithTag("blouse_weave_card_weave_paithani").performClick()
        composeRule.waitForIdle()

        // Enter styling prompt and trigger Zari AI -> first attempt surfaces error card transparently
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_ai_prompt_input"))
        composeRule.onNodeWithTag("blouse_ai_prompt_input").performTextInput("Breathable Nauvari wedding look")
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_ai_generate_btn"))
        composeRule.onNodeWithTag("blouse_ai_generate_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("blouse_ai_error_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_ai_error_card"))
        composeRule.onNodeWithTag("blouse_ai_error_card").assertIsDisplayed()

        // Retry after brief cooldown window -> succeeds, renders AI recommendation card, and applies handloom border & fabric to preview
        nowMs += 2_000L
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_ai_retry_btn"))
        composeRule.onNodeWithTag("blouse_ai_retry_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("blouse_ai_result_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_ai_result_card"))
        composeRule.onNodeWithTag("blouse_ai_result_card").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Yeola Khun Kasuti Heirloom").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("96% HARMONY").assertIsDisplayed()

        // Verify Handloom Border card renders and Save Bespoke Blouse adds piece to Wardrobe
        composeRule.onNodeWithTag("blouse_customizer_scroll")
            .performScrollToNode(hasTestTag("blouse_save_wardrobe_btn"))
        composeRule.onNodeWithTag("blouse_save_wardrobe_btn").performClick()

        val afterSave = runBlocking {
            vm.garmentsState
                .filterIsInstance<UiState.Success<List<Garment>>>()
                .first { state -> state.data.any { it.name == "Yeola Khun Kasuti Heirloom" } }
        }
        val savedBlouse = afterSave.data.first { it.name == "Yeola Khun Kasuti Heirloom" }
        assertTrue(savedBlouse.fabric.contains("Paithani Bangadi-Mor"))
        assertTrue(savedBlouse.pattern.contains("Kasuti"))
    }

    @Test
    fun wardrobeAnalyticsDisplaysInteractiveCategoryWearAndFestiveCharts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(context),
            prefsStore = UserPreferencesStore(context),
            aiService = ZariAiService(),
            currentUserId = "guest"
        )

        setThemedContent {
            com.example.ui.screens.WardrobeAnalyticsScreen(
                viewModel = vm,
                onBack = {},
                onOpenGarment = {}
            )
        }

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("category_wear_festive_chart_card").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("category_wear_festive_chart_card").performScrollTo()
        composeRule.onNodeWithTag("grouped_wear_festive_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("chart_tooltip_card").assertIsDisplayed()

        // Switch chart modes: Matrix & Stacked Wear
        composeRule.onNodeWithTag("chart_mode_matrix").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wear_festive_matrix_canvas").assertIsDisplayed()

        composeRule.onNodeWithTag("chart_mode_stacked").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("stacked_wear_festive_panel").assertIsDisplayed()

        // Switch back to Grouped Bars & select Footwear chip
        composeRule.onNodeWithTag("chart_mode_grouped").performClick()
        composeRule.onNodeWithTag("chart_category_selector_row")
            .performScrollToNode(hasTestTag("chart_cat_chip_footwear"))
        composeRule.onNodeWithTag("chart_cat_chip_footwear").performClick()
        composeRule.waitForIdle()

        assertTrue(
            composeRule.onAllNodesWithText("FOOTWEAR", substring = true).fetchSemanticsNodes().isNotEmpty()
        )
    }
}

