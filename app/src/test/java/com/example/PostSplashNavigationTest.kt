package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PermissionStatus
import com.example.ui.components.NetworkGateOverlay
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.PermissionsScreen
import com.example.ui.screens.TurboSplashScreen
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class PostSplashNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `fresh launch transitions from splash screen to permissions onboarding and launcher without blank screen`() {
        var showSplash by mutableStateOf(true)
        var prefsLoaded by mutableStateOf(false)
        var hasCompletedPermissionSetup by mutableStateOf(false)
        var isNetworkConnected by mutableStateOf(true)

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                TurboXRootFrame(
                    showSplash = showSplash,
                    prefsLoaded = prefsLoaded,
                    hasCompletedPermissionSetup = hasCompletedPermissionSetup,
                    isNetworkConnected = isNetworkConnected,
                    launchingGameName = null,
                    pendingRoute = null,
                    navHostContent = {
                        LauncherHomeScreen(
                            settings = GameTurboSettings(
                                hasCompletedPermissionSetup = hasCompletedPermissionSetup,
                                homeAnimation = false
                            ),
                            telemetry = HardwareTelemetry(actualFps = 90, cpuFreqMHz = 2200, ramUsedPercent = 44),
                            permissions = PermissionStatus(),
                            addedGames = emptyList(),
                            sessionHistory = emptyList(),
                            remainingTurboSeconds = 0L,
                            statusMessage = null,
                            isOverlayServiceRunning = false,
                            peekAppIcon = { null },
                            loadAppIconAsync = { null },
                            onSelectGame = {},
                            onStartPlay = {},
                            onAddTurboTimeClick = {},
                            onToggleOverlayService = {},
                            onNavigateAddApps = {},
                            onNavigateSettings = {},
                            onNavigatePermissions = {},
                            onBoostRam = {},
                            onRunPingTest = {},
                            onSelectCpuMode = {},
                            onSelectWallpaperTheme = { _, _ -> },
                            onDismissStatus = {},
                            allowAdBanner = false
                        )
                    },
                    onboardingContent = {
                        PermissionsScreen(
                            permissions = PermissionStatus(),
                            onRefreshPermissions = {},
                            onRequestDnd = {},
                            onRequestOverlay = {},
                            onRequestWriteSettings = {},
                            onRequestUsageStats = {},
                            onBack = { hasCompletedPermissionSetup = true },
                            isOnboardingMode = true,
                            onCompleteOnboarding = { hasCompletedPermissionSetup = true }
                        )
                    },
                    networkGateContent = {
                        NetworkGateOverlay(
                            onOpenNetworkSettings = {},
                            onRetryCheck = { isNetworkConnected = true }
                        )
                    },
                    splashContent = {
                        TurboSplashScreen(
                            onFinished = { showSplash = false },
                            prefsLoaded = prefsLoaded,
                            isLowRamDevice = true
                        )
                    }
                )
            }
        }

        // 1. Splash screen is visible on cold start even before prefsLoaded becomes true
        composeTestRule.mainClock.advanceTimeBy(120L)
        composeTestRule.onNodeWithTag("turbo_splash_screen").assertIsDisplayed()

        // Tapping splash before prefsLoaded must NOT dismiss splash prematurely
        composeTestRule.mainClock.advanceTimeBy(150L)
        composeTestRule.onNodeWithTag("turbo_splash_screen").performClick()
        assertTrue(showSplash)

        // 2. Once prefsLoaded = true and splash finishes, PermissionsScreen onboarding MUST appear (never blank)
        composeTestRule.runOnUiThread { prefsLoaded = true }
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(800L)
        composeTestRule.waitForIdle()
        assertFalse(showSplash)
        composeTestRule.onNodeWithTag("permissions_screen_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("grant_all_permissions_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skip_permissions_btn").assertIsDisplayed()

        // 3. Offline state after splash must show NetworkGateOverlay even during onboarding
        composeTestRule.runOnUiThread { isNetworkConnected = false }
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("retry_network_check_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("retry_network_check_btn").fetchSemanticsNodes().size)

        // 4. Completing onboarding transitions cleanly to LauncherHomeScreen
        composeTestRule.onNodeWithTag("skip_permissions_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(350L)
        composeTestRule.waitForIdle()
        assertTrue(hasCompletedPermissionSetup)
        composeTestRule.onNodeWithTag("start_play_button").assertIsDisplayed()
    }
}
