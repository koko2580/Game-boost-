package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.graphics.drawable.toDrawable
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.HyperPerformanceEngine
import com.example.data.InstalledAppInfo
import com.example.data.PermissionStatus
import com.example.data.SystemHardwareController
import com.example.ui.components.PerspectiveGameDeck
import com.example.ui.screens.AddAppsScreen
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.TurboSplashScreen
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.TurboGameXTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class AppOptimizationAndLowRamTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(sdk = [36])
    fun `hyper perf engine records samples in O(1) and computes stability on periodic snapshot`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = HyperPerformanceEngine(context)

        // Empty snapshot returns safe defaults
        val initial = engine.snapshotFrameStability(targetFps = 60, tempCelsius = 33f, ramUsedPercent = 50)
        assertEquals(0, initial.sampleCount)

        // Record 58 smooth 16.6ms frames and 2 stutter 42ms frames
        repeat(58) { engine.recordFrameSampleNs(16_600_000L) }
        repeat(2) { engine.recordFrameSampleNs(42_000_000L) }

        val stability = engine.snapshotFrameStability(targetFps = 60, tempCelsius = 33f, ramUsedPercent = 50)
        assertEquals(60, stability.sampleCount)
        assertTrue(stability.avgFps in 48..62)
        assertTrue(stability.onePercentLowFps in 20..30)
        assertTrue(stability.jankPercent > 2f)
    }

    @Test
    @Config(sdk = [36])
    fun `application trim memory hook and hardware controller cache eviction work under memory pressure`() {
        val app = ApplicationProvider.getApplicationContext<Application>() as TurboGameApplication
        val controller = SystemHardwareController(app)

        // Seed robolectric PackageManager with a drawable icon
        val pm = Shadows.shadowOf(app.packageManager)
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val pkg = "com.example.testgame.lowram"
        pm.setApplicationIcon(pkg, bmp.toDrawable(app.resources))

        val loaded = runBlocking { controller.loadAppIconAsync(pkg) }
        assertTrue(loaded != null)
        assertTrue(controller.peekCachedAppIcon(pkg) != null)

        var receivedLevel = -1
        val listener: (Int) -> Unit = { level ->
            receivedLevel = level
            controller.trimCachesForMemoryPressure(level)
        }
        app.registerMemoryTrimListener(listener)
        app.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)

        assertEquals(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL, receivedLevel)
        assertNull(controller.peekCachedAppIcon(pkg))

        app.unregisterMemoryTrimListener(listener)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `turbo splash screen finishes quickly in low ram mode once prefs loaded`() {
        var finished = false
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                TurboSplashScreen(
                    onFinished = { finished = true },
                    prefsLoaded = true,
                    isLowRamDevice = true
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(700L)
        composeTestRule.waitForIdle()
        assertTrue(finished)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `add apps screen and launcher home screen render smoothly in low ram mode with large game list`() {
        val largeList = (1..60).map { i ->
            InstalledAppInfo(
                packageName = "com.example.game$i",
                appName = "Cyber Arena $i",
                versionName = "1.$i.0",
                isSystemApp = false
            )
        }
        val addedSet = largeList.take(15).map { it.packageName }.toSet()
        var toggledPkg: String? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                AddAppsScreen(
                    apps = largeList,
                    addedPackages = addedSet,
                    isLoading = false,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onToggleApp = { toggledPkg = it },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Cyber Arena 1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_app_com.example.game1").performClick()
        assertEquals("com.example.game1", toggledPkg)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `launcher home and perspective deck render cleanly with low ram mode enabled`() {
        val games = (1..12).map { i ->
            InstalledAppInfo(
                packageName = "com.example.deck$i",
                appName = "Deck Game $i",
                versionName = "2.$i",
                isSystemApp = false
            )
        }
        var selectedPkg = games.first().packageName

        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(
                        lowRamOverlayMode = true,
                        selectedGamePackage = selectedPkg,
                        addedGamePackages = games.map { it.packageName }.toSet()
                    ),
                    telemetry = HardwareTelemetry(),
                    permissions = PermissionStatus(),
                    addedGames = games,
                    sessionHistory = emptyList(),
                    remainingTurboSeconds = 1800L,
                    statusMessage = null,
                    isOverlayServiceRunning = false,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSelectGame = { selectedPkg = it },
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
                    lowRamMode = true
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("game_dock_list").assertIsDisplayed()
        composeTestRule.onNodeWithText("Deck Game 2").performClick()
        assertEquals("com.example.deck2", selectedPkg)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `perspective game deck supports low ram mode selection cleanly`() {
        val games = listOf(
            InstalledAppInfo("com.example.a", "Alpha Strike", "1.0", false),
            InstalledAppInfo("com.example.b", "Bravo Legends", "1.2", false)
        )
        var selected = "com.example.a"
        composeTestRule.setContent {
            TurboGameXTheme {
                PerspectiveGameDeck(
                    games = games,
                    selectedPackage = selected,
                    accentColor = ElectricCyan,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSelectGame = { selected = it },
                    lowRamMode = true
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("deck_card_com.example.b").performClick()
        assertEquals("com.example.b", selected)
    }
}
