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
import com.example.ai.StyleSaathiAiService
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.GuestWardrobeDataSource
import com.example.ui.MainViewModel
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WelcomeAuthScreen
import com.example.ui.theme.StyleSaathiTheme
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
    fun `app name matches StyleSaathi branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("StyleSaathi", appName)
    }

    @Test
    fun `welcome screen exposes Google Sign-In and Explore as Guest actions`() {
        var guestEntered = false
        composeRule.setContent {
            StyleSaathiTheme {
                WelcomeAuthScreen(
                    reducedMotion = true,
                    onAuthSuccess = {},
                    onExploreAsGuest = { guestEntered = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("google_sign_in_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("explore_guest_button").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(guestEntered)
    }

    @Test
    fun `today screen renders daily hero outfit and action shortcuts in guest mode`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = StyleSaathiAiService(),
            currentUserId = "guest"
        )

        composeRule.setContent {
            StyleSaathiTheme {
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
}
