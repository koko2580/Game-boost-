package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.CrosshairStyle
import com.example.data.GameSessionRecord
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceEngineStatus
import com.example.data.PermissionStatus
import com.example.data.TutorialCatalog
import com.example.data.TutorialLanguage
import com.example.data.TutorialModalType
import com.example.security.SecurityAuditReport
import com.example.ui.components.FloatingHudGuideDialog
import com.example.ui.components.TutorialCenterDialog
import com.example.ui.components.WelcomeOnboardingDialog
import com.example.ui.components.XSpaceTourDialog
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.PerformanceActions
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.GameTurboViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TutorialSystemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `1_and_9_welcome_onboarding_walks_4_steps_and_switches_bilingual_language`() {
        var lang by mutableStateOf(TutorialLanguage.MYANMAR)
        var completed = false

        composeTestRule.setContent {
            TurboGameXTheme {
                WelcomeOnboardingDialog(
                    language = lang,
                    onSelectLanguage = { lang = it },
                    onComplete = { completed = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("welcome_onboarding_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("ဂိမ်းထည့်ပြီး ၁ ချက်တည်း Boost လုပ်ပါ").assertIsDisplayed()

        // Switch to English (#9)
        composeTestRule.onNodeWithTag("tutorial_lang_EN").performClick()
        composeTestRule.waitForIdle()
        assertEquals(TutorialLanguage.ENGLISH, lang)
        composeTestRule.onNodeWithText("Add Games & Run 1-Tap Booster").assertIsDisplayed()

        // Step through all 4 slides (#1)
        composeTestRule.onNodeWithTag("onboarding_next_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("High-FPS Lock & Hyper-Performance Lab").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Drag-Anywhere Floating HUD & Pro Suite").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("X-Game Space Tactical Dashboard").assertIsDisplayed()

        composeTestRule.onNodeWithTag("onboarding_next_btn").performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun `4_xspace_3_zone_tour_navigates_all_3_zones_and_completes`() {
        var lang by mutableStateOf(TutorialLanguage.ENGLISH)
        var completed = false

        composeTestRule.setContent {
            TurboGameXTheme {
                XSpaceTourDialog(
                    language = lang,
                    onSelectLanguage = { lang = it },
                    onComplete = { completed = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("xspace_tour_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Live Telemetry & FPS Sparkline").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("xspace_tour_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("3D Hangar Carousel & Reactor Launch").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("xspace_tour_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Instant Presets & Command Bar").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("xspace_tour_done_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun `5_floating_hud_gesture_guide_switches_steps_and_triggers_hud_preview`() {
        var tryHudClicked = false

        composeTestRule.setContent {
            TurboGameXTheme {
                FloatingHudGuideDialog(
                    language = TutorialLanguage.ENGLISH,
                    onSelectLanguage = {},
                    onTryFloatingHud = { tryHudClicked = true },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("floating_hud_guide_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Drag Floating Pill Anywhere").assertIsDisplayed()

        composeTestRule.onNodeWithTag("hud_guide_step_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Tap to Expand Dual-Wing Panel").assertIsDisplayed()

        composeTestRule.onNodeWithTag("hud_guide_try_btn").performClick()
        composeTestRule.waitForIdle()
        assertTrue(tryHudClicked)
    }

    @Test
    fun `7_settings_contextual_tips_and_10_tutorial_guide_category_work_end_to_end`() {
        var settings by mutableStateOf(
            GameTurboSettings(
                tutorialLanguage = TutorialLanguage.ENGLISH,
                addedGamePackages = setOf("com.mobile.legends"),
                totalBoostCount = 2
            )
        )
        var replayClicked = false

        composeTestRule.setContent {
            TurboGameXTheme {
                SettingsScreen(
                    settings = settings,
                    telemetry = HardwareTelemetry(),
                    performanceStatus = PerformanceEngineStatus(),
                    permissions = PermissionStatus(overlayGranted = true),
                    securityAudit = SecurityAuditReport(),
                    statusMessage = null,
                    performanceActions = PerformanceActions(
                        onSetFpsGameTarget = {},
                        onSetFrameRateTarget = {},
                        onSetSlidingFrictionIndex = {},
                        onSetScrollingSensitivity = {},
                        onSetEnhanceTouchSensitivity = {},
                        onSetReduceTouchLatency = {},
                        onSetIncreaseCpuPerformance = {},
                        onSetIncreaseGpuPerformance = {},
                        onSetForceGpuOpenGl = {},
                        onSetEnableSkiaVulkan = {},
                        onSetHighPerfFpsControl = {},
                        onOpenPermissions = {},
                        onOpenDeveloperOptions = {}
                    ),
                    onUpdateSettings = { transform -> settings = transform(settings) },
                    onBoostRam = {},
                    onClearCache = {},
                    onSelectWallpaperTheme = { _, _ -> },
                    onOpenPermissions = {},
                    onDismissStatus = {},
                    onBack = {},
                    onReplayOnboarding = { replayClicked = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open Pro Aim & Audio category and tap Contextual ? Tip (#7)
        composeTestRule.onNodeWithTag("settings_cat_PRO_SUITE").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tip_pro_aim_guard").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Crosshair & Mistouch Guard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("contextual_tip_ok_btn").performClick()
        composeTestRule.waitForIdle()

        // Open Tutorial & Guide category (#10) and trigger Replay Onboarding
        composeTestRule.onNodeWithTag("settings_cat_TUTORIAL_GUIDE").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tutorial_center_content").assertIsDisplayed()
        composeTestRule.onNodeWithTag("whats_new_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("replay_onboarding_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(replayClicked)
    }

    @Test
    fun `8_and_10_starter_missions_compute_real_completion_and_dispatch_actions`() {
        val partialSettings = GameTurboSettings(
            addedGamePackages = setOf("com.pubg.imobile"),
            totalBoostCount = 1,
            crosshairStyle = CrosshairStyle.NONE
        )
        val missions = TutorialCatalog.buildStarterMissions(
            settings = partialSettings,
            permissions = PermissionStatus(overlayGranted = false, usageStatsGranted = false)
        )
        assertEquals(5, missions.size)
        assertTrue(missions[0].isCompleted) // Add game
        assertFalse(missions[1].isCompleted) // Permissions
        assertTrue(missions[2].isCompleted) // Boost
        assertFalse(missions[3].isCompleted) // X-Space
        assertFalse(missions[4].isCompleted) // HUD tools

        var clickedMission: String? = null
        composeTestRule.setContent {
            TurboGameXTheme {
                TutorialCenterDialog(
                    settings = partialSettings.copy(tutorialLanguage = TutorialLanguage.ENGLISH),
                    permissions = PermissionStatus(),
                    onSelectLanguage = {},
                    onReplayOnboarding = {},
                    onOpenXSpaceTour = {},
                    onOpenHudGuide = {},
                    onMissionAction = { clickedMission = it },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("starter_missions_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("mission_action_mission_permissions").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("mission_permissions", clickedMission)
    }

    @Test
    fun `viewmodel_persists_tutorial_language_and_completion_flags`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GameTurboViewModel(app)
        val job = CoroutineScope(Dispatchers.Default).launch {
            vm.settings.collect {}
        }

        fun awaitCondition(predicate: (GameTurboSettings) -> Boolean) {
            repeat(80) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (predicate(vm.settings.value)) return
                Thread.sleep(25L)
            }
        }

        vm.openTutorialModal(TutorialModalType.WELCOME_ONBOARDING)
        assertEquals(TutorialModalType.WELCOME_ONBOARDING, vm.activeTutorialModal.value)

        vm.setTutorialLanguage(TutorialLanguage.ENGLISH)
        awaitCondition { vm.settings.value.tutorialLanguage == TutorialLanguage.ENGLISH }

        vm.completeWelcomeTutorial()
        awaitCondition { vm.settings.value.hasCompletedWelcomeTutorial }
        assertEquals(TutorialModalType.NONE, vm.activeTutorialModal.value)

        vm.openTutorialModal(TutorialModalType.HOME_SPOTLIGHT)
        assertEquals(TutorialModalType.HOME_SPOTLIGHT, vm.activeTutorialModal.value)
        vm.completeHomeSpotlight()
        awaitCondition { vm.settings.value.hasCompletedHomeSpotlight }
        assertEquals(TutorialModalType.NONE, vm.activeTutorialModal.value)

        vm.completeXSpaceTour()
        awaitCondition { vm.settings.value.hasCompletedXSpaceTour && vm.settings.value.hasVisitedXGameSpace }

        vm.markFloatingHudTested()
        awaitCondition { vm.settings.value.hasTestedFloatingHud }

        job.cancel()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h860dp")
    fun `2_home_spotlight_coachmarks_walks_all_real_buttons_and_completes`() {
        var lang by mutableStateOf(TutorialLanguage.MYANMAR)
        var completed = false
        val sampleGame = InstalledAppInfo("com.test.arena", "Arena Legends", "2.1.0", false)

        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(
                        tutorialLanguage = lang,
                        addedGamePackages = setOf(sampleGame.packageName),
                        selectedGamePackage = sampleGame.packageName,
                        homeAnimation = false
                    ),
                    telemetry = HardwareTelemetry(actualFps = 120, cpuFreqMHz = 2400, ramUsedPercent = 44),
                    permissions = PermissionStatus(overlayGranted = true),
                    addedGames = listOf(sampleGame),
                    sessionHistory = emptyList<GameSessionRecord>(),
                    remainingTurboSeconds = 3600L,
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
                    showSpotlightCoachmarks = true,
                    onCompleteSpotlightCoachmarks = { completed = true },
                    onSelectTutorialLanguage = { lang = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("spotlight_coachmark_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("spotlight_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("ONE TAP Boost ခလုတ်").performScrollTo().assertIsDisplayed()

        // Switch to English inside Spotlight Card (#9 + #2)
        composeTestRule.onNodeWithTag("tutorial_lang_EN").performClick()
        composeTestRule.waitForIdle()
        assertEquals(TutorialLanguage.ENGLISH, lang)
        composeTestRule.onNodeWithText("1-Tap RAM & Cache Booster").performScrollTo().assertIsDisplayed()

        // Step 2: Reactor Launch
        composeTestRule.onNodeWithTag("spotlight_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Reactor Launch (Tap or Hold)").performScrollTo().assertIsDisplayed()

        // Step 3: + Add Games
        composeTestRule.onNodeWithTag("spotlight_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("+ Add Games Deck Button").performScrollTo().assertIsDisplayed()

        // Step 4: Quick-Draw Pill
        composeTestRule.onNodeWithTag("spotlight_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Quick-Draw Tactical Pill").performScrollTo().assertIsDisplayed()

        // Step 5: X-Game Space
        composeTestRule.onNodeWithTag("spotlight_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("X-Game Space Command Cockpit").performScrollTo().assertIsDisplayed()

        // Finish Spotlight Coachmarks
        composeTestRule.onNodeWithTag("spotlight_next_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(completed)
    }

    @Test
    fun `2_and_10_tutorial_center_launches_home_spotlight_coachmarks`() {
        var launchedSpotlight = false
        composeTestRule.setContent {
            TurboGameXTheme {
                TutorialCenterDialog(
                    settings = GameTurboSettings(tutorialLanguage = TutorialLanguage.ENGLISH),
                    permissions = PermissionStatus(),
                    onSelectLanguage = {},
                    onReplayOnboarding = {},
                    onOpenHomeSpotlight = { launchedSpotlight = true },
                    onOpenXSpaceTour = {},
                    onOpenHudGuide = {},
                    onMissionAction = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_home_spotlight_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(launchedSpotlight)
    }
}
