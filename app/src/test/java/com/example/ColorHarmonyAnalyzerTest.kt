package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ai.ZariAiService
import com.example.core.ZariRateLimitRegistry
import com.example.data.model.ColorHarmonyResult
import com.example.data.model.Garment
import com.example.data.model.GarmentCategory
import com.example.data.model.IndianSkinToneProfile
import com.example.data.model.SeasonalColorPalette
import com.example.data.preferences.UserPreferencesStore
import com.example.data.repository.GuestWardrobeDataSource
import com.example.ui.ColorHarmonyUiState
import com.example.ui.MainViewModel
import com.example.ui.screens.StyleStudioScreen
import com.example.ui.theme.ZariTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ColorHarmonyAnalyzerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `buildColorHarmonyPrompt includes garment hex swatches, skin tone undertone, seasonal palette, and climate`() {
        val top = Garment(
            id = "g_top",
            name = "Emerald Banarasi Kurta",
            category = GarmentCategory.ETHNIC.label,
            color = "Emerald",
            colorHex = 0xFF1E5F4E,
            fabric = "Banarasi Silk",
            pattern = "Zari Buti"
        )
        val bottom = Garment(
            id = "g_bot",
            name = "Raw Ivory Churidar",
            category = GarmentCategory.BOTTOMS.label,
            color = "Ivory",
            colorHex = 0xFFF4EFE6,
            fabric = "Raw Silk",
            pattern = "Solid"
        )

        val prompt = ZariAiService.buildColorHarmonyPrompt(
            topGarment = top,
            bottomGarment = bottom,
            skinTone = IndianSkinToneProfile.DUSKY_GOLDEN,
            seasonPalette = SeasonalColorPalette.FESTIVE_JEWEL,
            occasion = "Wedding & Sangeet",
            climateCity = "Jaipur"
        )

        assertTrue(prompt.contains("Emerald Banarasi Kurta"))
        assertTrue(prompt.contains("#1E5F4E"))
        assertTrue(prompt.contains("Raw Ivory Churidar"))
        assertTrue(prompt.contains("#F4EFE6"))
        assertTrue(prompt.contains("Dusky · Golden"))
        assertTrue(prompt.contains("Festive · Jewel"))
        assertTrue(prompt.contains("Jaipur"))
        assertTrue(prompt.contains("Wedding & Sangeet"))
    }

    @Test
    fun `StyleStudio color harmony analyzer selects skin tone and season, surfaces error retry, renders structured result, and enforces rate limit`() {
        var attempts = 0
        var capturedTone: IndianSkinToneProfile? = null
        var capturedSeason: SeasonalColorPalette? = null

        val fakeAi = object : ZariAiService() {
            override suspend fun analyzeColorHarmony(
                topGarment: Garment,
                bottomGarment: Garment,
                skinTone: IndianSkinToneProfile,
                seasonPalette: SeasonalColorPalette,
                occasion: String,
                climateCity: String
            ): ColorHarmonyResult {
                attempts++
                capturedTone = skinTone
                capturedSeason = seasonPalette
                if (attempts == 1) {
                    throw IllegalStateException("Temporary connection issue")
                }
                return ColorHarmonyResult(
                    harmonyScore = 92,
                    verdict = "Radiant Match",
                    topToBottomAnalysis = "Warm ivory illuminates the deeper bottom tone with clean heritage contrast.",
                    skinToneHarmony = "Golden-olive undertones glow beautifully against ivory and jewel accents.",
                    seasonalAlignment = "Ideal for Autumn spice daylight and candlelit festive evenings.",
                    bridgeAccentTip = "Add a muted antique gold zari dupatta to unify both silhouettes.",
                    bestMetalFinish = "Antique Gold",
                    occasionFit = "Festive & Puja",
                    recommendedSwapColors = listOf("Terracotta", "Deep Emerald")
                )
            }
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        var nowMs = 200_000L
        val registry = ZariRateLimitRegistry(clockMs = { nowMs })
        val vm = MainViewModel(
            dataSource = GuestWardrobeDataSource(),
            prefsStore = UserPreferencesStore(context),
            aiService = fakeAi,
            currentUserId = "guest",
            rateLimits = registry
        )

        composeRule.setContent {
            ZariTheme {
                StyleStudioScreen(
                    viewModel = vm,
                    onBack = {},
                    onOpenPlanner = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("studio_scroll_list").fetchSemanticsNodes().isNotEmpty() &&
                vm.garmentsState.value is com.example.ui.UiState.Success
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("studio_color_harmony_card"))
        composeRule.onNodeWithTag("studio_color_harmony_card").assertIsDisplayed()

        // Pick Dusky Golden skin tone and Autumn Spice season
        composeRule.onNodeWithTag("harmony_skin_tone_row")
            .performScrollToNode(hasTestTag("harmony_skin_tone_dusky_golden"))
        composeRule.onNodeWithTag("harmony_skin_tone_dusky_golden").performClick()

        composeRule.onNodeWithTag("harmony_season_row")
            .performScrollToNode(hasTestTag("harmony_season_autumn_spice"))
        composeRule.onNodeWithTag("harmony_season_autumn_spice").performClick()

        // Trigger first analysis -> transient failure shows transparent error card + Retry
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_analyze_btn"))
        composeRule.onNodeWithTag("harmony_analyze_btn").assertIsEnabled().performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            vm.colorHarmonyState.value is ColorHarmonyUiState.Error
        }
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_error_card"))
        composeRule.onNodeWithTag("harmony_error_card").assertIsDisplayed()
        assertEquals(IndianSkinToneProfile.DUSKY_GOLDEN, capturedTone)
        assertEquals(SeasonalColorPalette.AUTUMN_SPICE, capturedSeason)

        // Advance clock past spacing cooldown and tap Retry -> renders structured result card
        nowMs += 2_000L
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_retry_btn"))
        composeRule.onNodeWithTag("harmony_retry_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            vm.colorHarmonyState.value is ColorHarmonyUiState.Success
        }
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_result_card"))
        composeRule.onNodeWithTag("harmony_score_badge").assertIsDisplayed()
        composeRule.onNodeWithText("92%").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("RADIANT MATCH").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Antique Gold").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Terracotta").fetchSemanticsNodes().isNotEmpty())

        // Changing skin tone flags previous analysis as stale without losing the result
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_skin_tone_row"))
        composeRule.onNodeWithTag("harmony_skin_tone_row")
            .performScrollToNode(hasTestTag("harmony_skin_tone_fair_cool"))
        composeRule.onNodeWithTag("harmony_skin_tone_fair_cool").performClick()
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_result_card"))
        assertTrue(composeRule.onAllNodesWithText("Selection updated — tap Re-analyze for fresh guidance.").fetchSemanticsNodes().isNotEmpty())

        // Immediate repeat without advancing clock hits rate limit cleanly
        composeRule.onNodeWithTag("studio_scroll_list")
            .performScrollToNode(hasTestTag("harmony_analyze_btn"))
        composeRule.onNodeWithTag("harmony_analyze_btn").performClick()
        val stateAfterLimit = vm.colorHarmonyState.value
        assertTrue(stateAfterLimit is ColorHarmonyUiState.Error)
        assertTrue((stateAfterLimit as ColorHarmonyUiState.Error).message.contains("wait", ignoreCase = true))
        assertFalse(attempts > 2)
    }
}
