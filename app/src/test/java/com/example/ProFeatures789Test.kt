package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.AudioFxEngineStatus
import com.example.data.CrosshairStyle
import com.example.data.EqPreset
import com.example.data.GameAudioEnhancer
import com.example.data.GameTurboPreferencesRepository
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.StorageCleanPhase
import com.example.data.StorageCleanUiState
import com.example.data.StoragePressureCleaner
import com.example.data.StoragePressureLevel
import com.example.data.StorageRamHealthSnapshot
import com.example.data.SystemHardwareController
import com.example.ui.components.AfkDimmerOverlay
import com.example.ui.components.CrosshairAndMistouchCard
import com.example.ui.components.FootstepsAudioProCard
import com.example.ui.components.ProToolkitStudioDialog
import com.example.ui.components.ProToolkitStudioTab
import com.example.ui.components.StoragePressureCleanerCard
import com.example.ui.components.StoragePressureCleanerDialog
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.TurboGameXTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProFeatures789Test {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `audio enhancer computes deterministic 5-band curves and applies multi-band profile safely`() {
        val offBands = GameAudioEnhancer.computeBandGainsDb(
            enabled = false,
            preset = EqPreset.FPS_FOOTSTEPS,
            footstepsBoostDb = 6f,
            limiterEnabled = true
        )
        assertEquals(listOf(0f, 0f, 0f, 0f, 0f), offBands)

        val footstepsBands = GameAudioEnhancer.computeBandGainsDb(
            enabled = true,
            preset = EqPreset.FPS_FOOTSTEPS,
            footstepsBoostDb = 6.0f,
            limiterEnabled = true
        )
        assertEquals(5, footstepsBands.size)
        assertTrue("3.6kHz footsteps band should boost to 6.0dB", footstepsBands[3] == 6.0f)
        assertTrue("60Hz low sub-bass should be trimmed for clarity", footstepsBands[0] < 0f)

        val bassBands = GameAudioEnhancer.computeBandGainsDb(
            enabled = true,
            preset = EqPreset.BASS_BOOST,
            footstepsBoostDb = 3.0f,
            limiterEnabled = false
        )
        assertTrue("Bass boost should emphasize 60Hz", bassBands[0] >= 5.5f)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val enhancer = GameAudioEnhancer(context)
        val status = enhancer.applyMultiBandProfile(
            enabled = true,
            preset = EqPreset.FPS_FOOTSTEPS,
            footstepsBoostDb = 5.5f,
            limiterEnabled = true
        )
        assertEquals(EqPreset.FPS_FOOTSTEPS, status.activePreset)
        assertEquals(5, status.bandGainsDb.size)
        assertEquals(5, status.bandFreqLabels.size)
        assertEquals(5.5f, status.footstepsBoostDb, 0.01f)
        enhancer.releaseEffects()
    }

    @Test
    fun `storage cleaner evaluates pressure levels and cleans cache bytes without storage permissions`() = runBlocking {
        assertEquals(
            StoragePressureLevel.THROTTLE_RISK,
            StoragePressureCleaner.evaluatePressureLevel(storageFreeGb = 1.4f, storageUsedPercent = 82, ramUsedPercent = 65)
        )
        assertEquals(
            StoragePressureLevel.THROTTLE_RISK,
            StoragePressureCleaner.evaluatePressureLevel(storageFreeGb = 12f, storageUsedPercent = 92, ramUsedPercent = 50)
        )
        assertEquals(
            StoragePressureLevel.MODERATE,
            StoragePressureCleaner.evaluatePressureLevel(storageFreeGb = 4.2f, storageUsedPercent = 70, ramUsedPercent = 60)
        )
        assertEquals(
            StoragePressureLevel.HEALTHY,
            StoragePressureCleaner.evaluatePressureLevel(storageFreeGb = 18.5f, storageUsedPercent = 55, ramUsedPercent = 58)
        )

        val context = ApplicationProvider.getApplicationContext<Context>()
        val dummyCache = File(context.cacheDir, "pro_test_shader_cache.bin")
        dummyCache.writeBytes(ByteArray(16 * 1024) { 0x5A })
        assertTrue(dummyCache.exists())

        val hardware = SystemHardwareController(context)
        val cleaner = StoragePressureCleaner(context, hardware)
        val before = cleaner.inspectHealth()
        assertTrue(before.appCacheKb >= 16L)

        val result = cleaner.runPreLaunchClean(
            protectedPackages = emptySet(),
            allKnownPackages = emptyList(),
            backgroundLimitIndex = 1,
            cacheLimitIndex = 2,
            stepDelayMs = 0L
        )
        assertEquals(StorageCleanPhase.COMPLETED, result.phase)
        assertTrue(result.freedStorageKb >= 16L)
        assertFalse("Temp cache file should be purged", dummyCache.exists())
        assertNotNull(result.afterSnapshot)
    }

    @Test
    fun `preferences repository persists pro crosshair audio and storage settings`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = GameTurboPreferencesRepository(context)
        repo.updateSettings {
            it.copy(
                crosshairStyle = CrosshairStyle.RETICLE,
                crosshairColorIndex = 2,
                crosshairSizeDp = 62f,
                crosshairOpacity = 0.75f,
                crosshairOffsetX = 6,
                crosshairOffsetY = -4,
                edgeMistouchGuard = true,
                footstepsBoostDb = 6.5f,
                audioLimiterEnabled = false,
                lastStorageFreedKb = 512L
            )
        }
        val decoded = repo.settingsFlow.first()
        assertEquals(CrosshairStyle.RETICLE, decoded.crosshairStyle)
        assertEquals(2, decoded.crosshairColorIndex)
        assertEquals(62f, decoded.crosshairSizeDp, 0.01f)
        assertEquals(0.75f, decoded.crosshairOpacity, 0.01f)
        assertEquals(6, decoded.crosshairOffsetX)
        assertEquals(-4, decoded.crosshairOffsetY)
        assertTrue(decoded.edgeMistouchGuard)
        assertEquals(6.5f, decoded.footstepsBoostDb, 0.01f)
        assertFalse(decoded.audioLimiterEnabled)
        assertEquals(512L, decoded.lastStorageFreedKb)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h915dp")
    fun `crosshair mistouch card and afk dimmer unlock interaction work end to end`() {
        var settings by mutableStateOf(GameTurboSettings())
        var dimmerOpened by mutableStateOf(false)

        composeTestRule.setContent {
            TurboGameXTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        CrosshairAndMistouchCard(
                            settings = settings,
                            accentColor = ElectricCyan,
                            animateVisuals = false,
                            onSelectStyle = { style -> settings = settings.copy(crosshairStyle = style) },
                            onUpdateConfig = { c, s, o, x, y ->
                                settings = settings.copy(
                                    crosshairColorIndex = c ?: settings.crosshairColorIndex,
                                    crosshairSizeDp = s ?: settings.crosshairSizeDp,
                                    crosshairOpacity = o ?: settings.crosshairOpacity,
                                    crosshairOffsetX = x ?: settings.crosshairOffsetX,
                                    crosshairOffsetY = y ?: settings.crosshairOffsetY
                                )
                            },
                            onResetConfig = {
                                settings = settings.copy(
                                    crosshairColorIndex = 0,
                                    crosshairSizeDp = 48f,
                                    crosshairOpacity = 0.92f,
                                    crosshairOffsetX = 0,
                                    crosshairOffsetY = 0
                                )
                            },
                            onToggleEdgeMistouchGuard = { en -> settings = settings.copy(edgeMistouchGuard = en) },
                            onLaunchAfkDimmer = { dimmerOpened = true }
                        )
                    }
                    AfkDimmerOverlay(
                        visible = dimmerOpened,
                        telemetry = HardwareTelemetry(),
                        settings = settings,
                        onUnlock = { dimmerOpened = false }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("crosshair_style_RETICLE").performClick()
        composeTestRule.onNodeWithTag("crosshair_color_1").performClick()
        composeTestRule.onNodeWithTag("crosshair_nudge_right").performClick()
        composeTestRule.onNodeWithTag("switch_edge_mistouch_guard").performClick()
        composeTestRule.waitForIdle()

        assertEquals(CrosshairStyle.RETICLE, settings.crosshairStyle)
        assertEquals(1, settings.crosshairColorIndex)
        assertEquals(2, settings.crosshairOffsetX)
        assertTrue(settings.edgeMistouchGuard)

        composeTestRule.onNodeWithTag("crosshair_reset_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, settings.crosshairOffsetX)

        composeTestRule.onNodeWithTag("btn_launch_afk_dimmer").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(dimmerOpened)
        composeTestRule.onNodeWithTag("afk_dimmer_overlay").assertIsDisplayed()

        composeTestRule.onNodeWithTag("afk_dimmer_unlock_btn").performClick()
        composeTestRule.waitForIdle()
        assertFalse(dimmerOpened)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h915dp")
    fun `footsteps audio pro and storage cleaner studio dialogs render and trigger callbacks`() {
        var settings by mutableStateOf(GameTurboSettings())
        var testTonePlayed = 0
        var cleanTriggered = 0
        var dismissed = false

        composeTestRule.setContent {
            TurboGameXTheme {
                ProToolkitStudioDialog(
                    visible = true,
                    initialTab = ProToolkitStudioTab.AUDIO_PRO,
                    settings = settings,
                    telemetry = HardwareTelemetry(),
                    audioFxStatus = AudioFxEngineStatus(engineType = "DynamicsProcessing • Limiter"),
                    storageHealth = StorageRamHealthSnapshot(
                        storageTotalGb = 128f,
                        storageFreeGb = 16.5f,
                        storageUsedPercent = 87,
                        appCacheKb = 420L,
                        ramTotalMb = 8192L,
                        ramAvailableMb = 2048L,
                        ramUsedPercent = 75,
                        pressureLevel = StoragePressureLevel.MODERATE
                    ),
                    accentColor = EmeraldBright,
                    onSelectCrosshairStyle = {},
                    onUpdateCrosshairConfig = { _, _, _, _, _ -> },
                    onResetCrosshair = {},
                    onToggleEdgeMistouchGuard = {},
                    onLaunchAfkDimmer = {},
                    onApplyAudioPro = { en, preset, boost, lim ->
                        settings = settings.copy(
                            effectSoundEnabled = en,
                            eqPreset = preset,
                            footstepsBoostDb = boost,
                            audioLimiterEnabled = lim
                        )
                    },
                    onPlayAudioTestTone = { testTonePlayed++ },
                    onRefreshStorageHealth = {},
                    onRunPreLaunchClean = { cleanTriggered++ },
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("feature_8_audio_pro_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("audio_preset_MOBA_CLARITY").performClick()
        composeTestRule.onNodeWithTag("switch_audio_limiter").performClick()
        composeTestRule.onNodeWithTag("btn_audio_test_tone").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(EqPreset.MOBA_CLARITY, settings.eqPreset)
        assertFalse(settings.audioLimiterEnabled)
        assertEquals(1, testTonePlayed)

        // Switch to Storage & RAM Cleaner tab
        composeTestRule.onNodeWithTag("pro_studio_tab_STORAGE_CLEAN").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("feature_9_storage_cleaner_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_run_storage_clean").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, cleanTriggered)

        composeTestRule.onNodeWithTag("pro_studio_close_btn").performClick()
        composeTestRule.waitForIdle()
        assertTrue(dismissed)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w411dp-h915dp")
    fun `storage cleaner completion dialog shows freed metrics`() {
        var doneClicked = false
        composeTestRule.setContent {
            TurboGameXTheme {
                StoragePressureCleanerDialog(
                    state = StorageCleanUiState(
                        isVisible = true,
                        phase = StorageCleanPhase.COMPLETED,
                        progress = 1f,
                        freedStorageKb = 1024L,
                        freedRamMb = 180,
                        trimmedApps = 4
                    ),
                    onReClean = {},
                    onDismiss = { doneClicked = true }
                )
            }
        }
        composeTestRule.onNodeWithTag("storage_clean_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("storage_clean_done_btn").performClick()
        composeTestRule.waitForIdle()
        assertTrue(doneClicked)
    }
}
