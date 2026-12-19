package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ai.ZariAiService
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.GuestWardrobeDataSource
import com.example.ui.MainViewModel
import com.example.ui.components.ZariBrandLoadingScreen
import com.example.ui.components.ZariLogoIntroOverlay
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.theme.ZariTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `app name matches Zari branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Zari", appName)
    }

    @Test
    fun `welcome screen exposes Google Sign-In, Explore as Guest, and Replay Intro actions`() {
        var guestEntered = false
        var replayed = false
        composeRule.setContent {
            ZariTheme {
                WelcomeAuthScreen(
                    reducedMotion = true,
                    onAuthSuccess = {},
                    onExploreAsGuest = { guestEntered = true },
                    onReplayIntro = { replayed = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("welcome_replay_intro_button").assertIsDisplayed().performClick()
        assertTrue(replayed)
        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("explore_guest_button").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(guestEntered)
    }

    @Test
    fun `new Zari logo assets, brand loading screen, and intro overlay behave cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.resources.openRawResourceFd(R.raw.zari_logo_intro).use { afd ->
            assertTrue("Animated logo video resource must be non-empty", afd.length > 100_000L)
        }

        var introFinished = false
        composeRule.setContent {
            ZariTheme {
                ZariBrandLoadingScreen(statusMessage = "Loading Zari Heritage Archive...")
                ZariLogoIntroOverlay(
                    visible = true,
                    reducedMotion = false,
                    onIntroFinished = { introFinished = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zari_brand_loading_screen").assertIsDisplayed()
        assertTrue("Intro overlay should short-circuit cleanly in Robolectric", introFinished)
    }

    @Test
    fun `today screen renders daily hero outfit and action shortcuts in guest mode`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = ZariAiService(),
            currentUserId = "guest"
        )

        composeRule.setContent {
            ZariTheme {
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
        }

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("today_wore_it_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_wore_it_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("today_save_outfit_btn").assertIsDisplayed()
        composeRule.onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasTestTag("today_style_studio_btn"))
        composeRule.onNodeWithTag("today_style_studio_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("today_planner_btn").assertIsDisplayed()
    }

    @Test
    fun `wardrobe screen filters by festive suitability with staggered grid and smooth layout shifts`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(context),
            prefsStore = UserPreferencesStore(context),
            aiService = ZariAiService(),
            currentUserId = "guest"
        )

        composeRule.setContent {
            ZariTheme {
                WardrobeScreen(
                    viewModel = vm,
                    onOpenAddGarment = {},
                    onOpenGarmentDetail = {},
                    onOpenStyleStudio = {},
                    onOpenAnalytics = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("wardrobe_festive_filter_row").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("wardrobe_festive_filter_celebration"))
        composeRule.onNodeWithTag("wardrobe_festive_filter_celebration").performClick()
        composeRule.waitForIdle()

        // Festive ethnic & heritage items remain, casual everyday shirts filter out cleanly
        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("garment_card_demo_kurta_ivory"))
        composeRule.onNodeWithTag("garment_card_demo_kurta_ivory").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("garment_card_demo_shirt_giza").fetchSemanticsNodes().size)

        // Switch to Festive Blend tier -> tailored wedding-adjacent trousers appear
        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("wardrobe_festive_filter_blend"))
        composeRule.onNodeWithTag("wardrobe_festive_filter_blend").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("garment_card_demo_trouser_navy"))
        composeRule.onNodeWithTag("garment_card_demo_trouser_navy").assertIsDisplayed()

        // Switch to Everyday tier and toggle flat grid layout shift -> everyday mandarin shirt appears
        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("wardrobe_festive_filter_everyday"))
        composeRule.onNodeWithTag("wardrobe_festive_filter_everyday").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("wardrobe_view_grouped_btn"))
        composeRule.onNodeWithTag("wardrobe_view_grouped_btn").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("wardrobe_grid")
            .performScrollToNode(hasTestTag("garment_card_demo_shirt_giza"))
        composeRule.onNodeWithTag("garment_card_demo_shirt_giza").assertIsDisplayed()
    }
}
