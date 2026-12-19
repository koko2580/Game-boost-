package com.example

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.CpuMode
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GamePanelStyle
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.PermissionStatus
import com.example.data.PluginCatalog
import com.example.data.PluginShareCodec
import com.example.data.RamHogAppInfo
import com.example.data.StoragePressureLevel
import com.example.data.StorageRamHealthSnapshot
import com.example.data.TurboPluginId
import com.example.data.TutorialLanguage
import com.example.ui.components.GamePanelOverlayContent
import com.example.ui.components.OverlayCallbacks
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.PluginsHubScreen
import com.example.ui.theme.TurboGameXTheme
import com.example.viewmodel.GameTurboViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class PluginsSystemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(sdk = [36])
    fun `plugin share codec round trips setup cleanly and ignores invalid strings`() {
        val original = GameTurboSettings(
            enabledPluginIds = setOf(TurboPluginId.AIM_RETICLE.id, TurboPluginId.EDGE_SHIELD.id),
            cpuMode = CpuMode.ACCELERATION,
            gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
            crosshairStyle = CrosshairStyle.RETICLE,
            eqPreset = EqPreset.FPS_FOOTSTEPS,
            edgeMistouchGuard = true,
            frameDropProtectionEnabled = true
        )
        val exported = PluginShareCodec.exportSetup(original)
        assertTrue(exported.startsWith("TURBOX1:"))

        val decoded = PluginShareCodec.importSetup(exported)
        assertNotNull(decoded)
        assertEquals(setOf(TurboPluginId.AIM_RETICLE.id, TurboPluginId.EDGE_SHIELD.id), decoded!!.enabledPlugins)
        assertEquals(CpuMode.ACCELERATION, decoded.cpuMode)
        assertEquals(GamePanelStyle.TURBO_X_GAME_GENIE_1_0, decoded.gamePanelStyle)
        assertEquals(CrosshairStyle.RETICLE, decoded.crosshairStyle)
        assertEquals(EqPreset.FPS_FOOTSTEPS, decoded.eqPreset)
        assertEquals(true, decoded.edgeMistouchGuard)
        assertEquals(true, decoded.frameDropProtectionEnabled)

        // Legacy & removed styles decode safely to TURBO_X_GAME_GENIE_1_0
        assertEquals(
            GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
            PluginShareCodec.importSetup("""{"panel":"ROG_STYLE"}""")?.gamePanelStyle
        )
        assertEquals(
            GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
            PluginShareCodec.importSetup("""{"panel":"REDMAGIC_STYLE"}""")?.gamePanelStyle
        )
        assertEquals(
            GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
            PluginShareCodec.importSetup("""{"panel":"X_MODE_DOCK"}""")?.gamePanelStyle
        )
        assertEquals(
            GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
            PluginShareCodec.importSetup("""{"panel":"ROG_1_2_NEW"}""")?.gamePanelStyle
        )
        assertEquals(
            GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
            PluginShareCodec.importSetup("""{"panel":"UPDATE_1_1_DOCK"}""")?.gamePanelStyle
        )

        // Unknown / malicious tokens must be rejected safely
        assertNull(PluginShareCodec.importSetup(""))
        assertNull(PluginShareCodec.importSetup("not_a_valid_code"))
        val filtered = PluginShareCodec.importSetup("""{"plugins":["aim_reticle","unknown_malicious_dex"]}""")
        assertNotNull(filtered)
        assertEquals(setOf(TurboPluginId.AIM_RETICLE.id), filtered!!.enabledPlugins)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `plugins hub renders packs toggles language switch and import dialog in portrait`() {
        var appliedPackId: String? = null
        var toggledPluginId: String? = null
        var importedCode: String? = null
        var selectedLang = TutorialLanguage.MYANMAR

        val sampleSettings = GameTurboSettings(
            tutorialLanguage = TutorialLanguage.MYANMAR,
            enabledPluginIds = TurboPluginId.DEFAULT_ENABLED_IDS
        )
        val validExport = PluginShareCodec.exportSetup(
            sampleSettings.copy(enabledPluginIds = PluginCatalog.quickPacks.first().pluginIds)
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                PluginsHubScreen(
                    settings = sampleSettings.copy(tutorialLanguage = selectedLang),
                    statusMessage = null,
                    onTogglePlugin = { toggledPluginId = it },
                    onApplyQuickPack = { appliedPackId = it },
                    onExportSetupCode = { validExport },
                    onImportSetupCode = { code ->
                        importedCode = code
                        true
                    },
                    onSelectLanguage = { selectedLang = it },
                    onOpenProStudio = {},
                    onLaunchAfkDimmer = {},
                    onDismissStatus = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("plugins_hub_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("plugins_lang_ENGLISH").performClick()
        assertEquals(TutorialLanguage.ENGLISH, selectedLang)

        composeTestRule.onNodeWithTag("plugin_pack_pack_fps").performClick()
        assertEquals("pack_fps", appliedPackId)

        composeTestRule.onNodeWithTag("plugins_lazy_list")
            .performScrollToNode(hasTestTag("plugin_toggle_aim_reticle"))
        composeTestRule.onNodeWithTag("plugin_toggle_aim_reticle").performClick()
        assertEquals("aim_reticle", toggledPluginId)

        composeTestRule.onNodeWithTag("plugins_lazy_list")
            .performScrollToNode(hasTestTag("plugins_import_setup_btn"))
        composeTestRule.onNodeWithTag("plugins_import_setup_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("plugins_import_input").performTextInput(validExport)
        composeTestRule.onNodeWithTag("plugins_import_apply_btn").performClick()
        assertEquals(validExport, importedCode)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `plugins hub adapts cleanly to landscape handheld viewport`() {
        composeTestRule.setContent {
            TurboGameXTheme {
                PluginsHubScreen(
                    settings = GameTurboSettings(tutorialLanguage = TutorialLanguage.ENGLISH),
                    statusMessage = null,
                    onTogglePlugin = {},
                    onApplyQuickPack = {},
                    onExportSetupCode = { "TURBOX1:e30=" },
                    onImportSetupCode = { true },
                    onSelectLanguage = {},
                    onOpenProStudio = {},
                    onLaunchAfkDimmer = {},
                    onDismissStatus = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("plugins_deep_clean_now_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("plugins_lazy_list")
            .performScrollToNode(hasTestTag("plugin_pack_pack_deep_boost"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("plugin_pack_pack_deep_boost").assertIsDisplayed()
        composeTestRule.onNodeWithTag("plugin_pack_pack_fps").assertIsDisplayed()
        composeTestRule.onNodeWithTag("plugin_pack_pack_moba").assertIsDisplayed()
        composeTestRule.onNodeWithTag("plugin_pack_pack_afk").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `deep booster plugins catalog round trip hero clean action storage shortcut and ram hog stop work cleanly`() {
        val deepIds = TurboPluginId.DEEP_BOOSTER_IDS
        assertEquals(5, deepIds.size)
        val deepPack = PluginCatalog.quickPacks.first { it.id == "pack_deep_boost" }
        assertTrue(deepPack.pluginIds.containsAll(deepIds))

        val exportedDeep = PluginShareCodec.exportSetup(GameTurboSettings(enabledPluginIds = deepIds))
        val importedDeep = PluginShareCodec.importSetup(exportedDeep)
        assertNotNull(importedDeep)
        assertEquals(deepIds, importedDeep!!.enabledPlugins)

        var runAllCount = 0
        var runPluginId: String? = null
        var openStorageCount = 0
        var forceStopPkg: String? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                PluginsHubScreen(
                    settings = GameTurboSettings(
                        tutorialLanguage = TutorialLanguage.ENGLISH,
                        enabledPluginIds = deepIds,
                        lastFreedMb = 180,
                        lastStorageFreedKb = 2048L
                    ),
                    statusMessage = null,
                    onTogglePlugin = {},
                    onApplyQuickPack = {},
                    onExportSetupCode = { exportedDeep },
                    onImportSetupCode = { true },
                    onSelectLanguage = {},
                    onOpenProStudio = {},
                    onLaunchAfkDimmer = {},
                    onDismissStatus = {},
                    onBack = {},
                    telemetry = HardwareTelemetry(ramUsedPercent = 68, batteryTempCelsius = 38.4f),
                    storageHealth = StorageRamHealthSnapshot(
                        storageTotalGb = 128f,
                        storageFreeGb = 18.5f,
                        pressureLevel = StoragePressureLevel.HEALTHY
                    ),
                    ramHogs = listOf(
                        RamHogAppInfo(
                            packageName = "com.example.heavyvideo",
                            appName = "Heavy Video App",
                            estimatedPssMb = 340,
                            importanceLabel = "Bg Service",
                            isProtected = false
                        )
                    ),
                    onRunAllDeepBoosters = { runAllCount++ },
                    onRunPluginNow = { runPluginId = it },
                    onOpenSystemStorageCleaner = { openStorageCount++ },
                    onForceStopRamHog = { forceStopPkg = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("plugins_deep_clean_now_btn").assertIsDisplayed().performClick()
        assertEquals(1, runAllCount)

        composeTestRule.onNodeWithTag("plugins_lazy_list")
            .performScrollToNode(hasTestTag("plugin_action_deep_ram_sweeper"))
        composeTestRule.onNodeWithTag("plugin_action_deep_ram_sweeper").performClick()
        assertEquals(TurboPluginId.DEEP_RAM_SWEEPER.id, runPluginId)

        composeTestRule.onNodeWithTag("plugins_lazy_list")
            .performScrollToNode(hasTestTag("plugin_stop_hog_com.example.heavyvideo"))
        composeTestRule.onNodeWithTag("plugin_stop_hog_com.example.heavyvideo").performClick()
        assertEquals("com.example.heavyvideo", forceStopPkg)

        composeTestRule.onNodeWithTag("plugins_lazy_list")
            .performScrollToNode(hasTestTag("plugins_system_storage_btn"))
        composeTestRule.onNodeWithTag("plugins_system_storage_btn").performClick()
        assertEquals(1, openStorageCount)
    }

    @Test
    @Config(sdk = [36])
    fun `viewmodel thermal auto flush obeys threshold and cooldown when plugin enabled`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = GameTurboViewModel(app)
        val collector = CoroutineScope(Dispatchers.Default).launch {
            vm.settings.collect {}
        }

        fun awaitCondition(predicate: (GameTurboSettings) -> Boolean) {
            repeat(80) {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                if (predicate(vm.settings.value)) return
                Thread.sleep(25L)
            }
        }

        // Wait until prefs are loaded, then enable THERMAL_BG_FLUSH
        awaitCondition { it.enabledPluginIds.isNotEmpty() }
        if (TurboPluginId.THERMAL_BG_FLUSH.id !in vm.settings.value.enabledPluginIds) {
            vm.togglePlugin(TurboPluginId.THERMAL_BG_FLUSH.id)
        }
        awaitCondition { TurboPluginId.THERMAL_BG_FLUSH.id in it.enabledPluginIds }

        // Below threshold -> must not trigger
        assertFalse(vm.evaluateThermalAutoFlushIfNeeded(tempCelsius = 38.0f, nowMs = 100_000L))

        // At/above 40.5C -> triggers first flush, then respects 45s cooldown
        assertTrue(vm.evaluateThermalAutoFlushIfNeeded(tempCelsius = 41.2f, nowMs = 100_000L))
        assertFalse(vm.evaluateThermalAutoFlushIfNeeded(tempCelsius = 42.0f, nowMs = 120_000L))
        assertTrue(vm.evaluateThermalAutoFlushIfNeeded(tempCelsius = 41.8f, nowMs = 150_000L))

        val beforeBoostCount = vm.settings.value.totalBoostCount
        vm.runAllActiveDeepBoosters()
        awaitCondition { it.totalBoostCount > beforeBoostCount }
        assertTrue(vm.settings.value.totalBoostCount > beforeBoostCount)

        collector.cancel()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `dock overlay renders manual plugin timers bar with start pause and reset controls`() {
        composeTestRule.setContent {
            TurboGameXTheme {
                GamePanelOverlayContent(
                    settings = GameTurboSettings(
                        gamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
                        enabledPluginIds = setOf(TurboPluginId.MOBA_TIMERS.id),
                        lowRamOverlayMode = true
                    ),
                    telemetry = HardwareTelemetry(actualFps = 120, cpuFreqMHz = 2600, ramUsedPercent = 40),
                    brightnessFraction = 0.7f,
                    volumeFraction = 0.6f,
                    autoBrightness = false,
                    autoRotate = false,
                    stopwatchSeconds = 0L,
                    isStopwatchRunning = false,
                    statusMessage = null,
                    callbacks = testOverlayCallbacks()
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("update11_quick_control_pill").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("overlay_plugin_timers_bar").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_timer_lord").performClick()
        composeTestRule.onNodeWithText("3:00").assertIsDisplayed()
        composeTestRule.onNodeWithTag("overlay_timer_lord_reset").performClick()
        composeTestRule.onNodeWithText("180s").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `home screen and quick draw dock expose plugins navigation cleanly`() {
        var pluginsClicks = 0
        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(),
                    telemetry = HardwareTelemetry(),
                    permissions = PermissionStatus(),
                    addedGames = emptyList(),
                    sessionHistory = emptyList(),
                    remainingTurboSeconds = 1200L,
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
                    onNavigatePlugins = { pluginsClicks += 1 }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_plugins_btn").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, pluginsClicks)

        composeTestRule.onNodeWithTag("quick_draw_dock_trigger").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("quick_dock_plugins_btn").assertIsDisplayed().performClick()
        assertEquals(2, pluginsClicks)
    }

    private fun testOverlayCallbacks(): OverlayCallbacks = OverlayCallbacks(
        onHomeClick = {},
        onSettingsClick = {},
        onGamesClick = {},
        onPowerExitClick = {},
        onMinimizeClick = {},
        onSelectCpuMode = {},
        onCycleFrameRate = {},
        onBoostRam = {},
        onClearCache = {},
        onPingTest = {},
        onToggleStopwatch = {},
        onResetStopwatch = {},
        onToggleActiveInfo = {},
        onToggleTurboX = {},
        onToggleDataPanel = {},
        onCycleCrosshair = {},
        onCycleScreenColor = {},
        onToggleScreenZoom = {},
        onToggleBackgroundControl = {},
        onToggleEffectSound = {},
        onToggleScreenScaling = {},
        onToggleKeyMap = {},
        onBrightnessChange = {},
        onVolumeChange = {},
        onToggleAutoRotate = {},
        onToggleAutoBrightness = {},
        onToggleNoNotifications = {},
        onToggleDnd = {},
        onOpenWifi = {},
        onScreenshotInfo = {},
        onQuickApp = { _, _ -> }
    )
}
