package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.data.GameTurboSettings
import com.example.data.GamerRankTier
import com.example.data.HardwareTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.LocalPlaySessionEntry
import com.example.data.MatchSessionReport
import com.example.data.PermissionStatus
import com.example.data.ScreenTimeSource
import com.example.data.SystemWeeklyUsageRaw
import com.example.data.UserProfileEngine
import com.example.firebase.CloudSyncUiState
import com.example.firebase.CloudUserSummary
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
class UserProfileTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `formatPlayDuration formats minutes and hours accurately`() {
        assertEquals("0m", UserProfileEngine.formatPlayDuration(0))
        assertEquals("45m", UserProfileEngine.formatPlayDuration(45))
        assertEquals("1h", UserProfileEngine.formatPlayDuration(60))
        assertEquals("1h 35m", UserProfileEngine.formatPlayDuration(95))
        assertEquals("10h 5m", UserProfileEngine.formatPlayDuration(605))
    }

    @Test
    fun `computeGamerRank advances tiers cleanly with real stats`() {
        val rookie = UserProfileEngine.computeGamerRank(0, 0, 0, 0, 0, 0)
        assertEquals(GamerRankTier.ROOKIE, rookie.tier)
        assertEquals(1, rookie.level)

        val striker = UserProfileEngine.computeGamerRank(50, 50, 2, 1, 2, 1)
        assertTrue(striker.currentXp >= GamerRankTier.STRIKER.minXp)
        assertEquals(GamerRankTier.STRIKER, striker.tier)

        val apex = UserProfileEngine.computeGamerRank(800, 300, 25, 10, 10, 15)
        assertEquals(GamerRankTier.APEX_MYTHIC, apex.tier)
        assertNull(apex.nextTier)
        assertEquals(1f, apex.progressFraction)
    }

    @Test
    fun `buildWeeklyProfileSnapshot ranks week play top game from system usage and attaches fps telemetry`() {
        val nowMs = 1_735_084_800_000L // Fixed UTC baseline
        val tz = TimeZone.getTimeZone("UTC")
        val dayStarts = UserProfileEngine.buildLast7DayStarts(nowMs, tz)
        assertEquals(7, dayStarts.size)

        val mlbb = InstalledAppInfo("com.mobile.legends", "Mobile Legends", "1.9", true)
        val pubg = InstalledAppInfo("com.tencent.ig", "PUBG Mobile", "3.5", true)

        val sysRaw = SystemWeeklyUsageRaw(
            packageTotalsMs = mapOf(
                mlbb.packageName to 135L * 60_000L, // 2h 15m
                pubg.packageName to 45L * 60_000L   // 45m
            ),
            dailyTotalsMsByDayStart = mapOf(
                dayStarts[2] to 60L * 60_000L,
                dayStarts[5] to 30L * 60_000L,
                dayStarts[6] to 90L * 60_000L
            ),
            lastPlayedMsByPkg = mapOf(
                mlbb.packageName to nowMs - 1_000L,
                pubg.packageName to dayStarts[2] + 3_600_000L
            ),
            packageSessionCounts = mapOf(
                mlbb.packageName to 6,
                pubg.packageName to 2
            )
        )

        val matchReports = listOf(
            MatchSessionReport(
                id = "m1",
                packageName = mlbb.packageName,
                appName = mlbb.appName,
                timestampMs = nowMs - 5_000L,
                durationSeconds = 900,
                avgFps = 118,
                onePercentLowFps = 104,
                peakTempC = 39.5f,
                peakRamPercent = 62,
                batteryDrainPercent = 5,
                frameStabilityScore = 96
            )
        )

        val snapshot = UserProfileEngine.buildWeeklyProfileSnapshot(
            settings = GameTurboSettings(
                profileDisplayName = "Aung Kyaw",
                profileDailyGoalMinutes = 120,
                addedGamePackages = setOf(mlbb.packageName, pubg.packageName),
                totalBoostCount = 5,
                adsWatchedCount = 2
            ),
            addedGames = listOf(mlbb, pubg),
            matchReports = matchReports,
            localPlaySessions = emptyList(),
            usageAccessGranted = true,
            systemUsageRaw = sysRaw,
            nowMs = nowMs,
            timeZone = tz
        )

        assertEquals(ScreenTimeSource.SYSTEM_USAGE_STATS, snapshot.source)
        assertEquals(180, snapshot.weeklyTotalMinutes)
        assertEquals(90, snapshot.todayMinutes)
        assertEquals(60, snapshot.dailyAvgMinutes)
        assertEquals(90, snapshot.peakDayMinutes)
        assertNotNull(snapshot.topGameOfWeek)
        assertEquals(mlbb.packageName, snapshot.topGameOfWeek!!.packageName)
        assertEquals(135, snapshot.topGameOfWeek!!.totalMinutes)
        assertEquals(75, snapshot.topGameOfWeek!!.sharePercent)
        assertEquals(118, snapshot.topGameOfWeek!!.avgFps)
        assertEquals(96, snapshot.topGameOfWeek!!.bestStability)
        assertEquals(2, snapshot.topGames.size)
    }

    @Test
    fun `buildWeeklyProfileSnapshot falls back cleanly to local sessions and returns honest zero when empty`() {
        val nowMs = 1_735_084_800_000L
        val tz = TimeZone.getTimeZone("UTC")
        val emptySnapshot = UserProfileEngine.buildWeeklyProfileSnapshot(
            settings = GameTurboSettings(),
            addedGames = emptyList(),
            matchReports = emptyList(),
            localPlaySessions = emptyList(),
            usageAccessGranted = false,
            nowMs = nowMs,
            timeZone = tz
        )
        assertEquals(ScreenTimeSource.NONE, emptySnapshot.source)
        assertEquals(0, emptySnapshot.weeklyTotalMinutes)
        assertNull(emptySnapshot.topGameOfWeek)

        val localEntries = listOf(
            LocalPlaySessionEntry("com.dts.freefireth", "Free Fire", nowMs - 10_000L, 1800),
            LocalPlaySessionEntry("com.dts.freefireth", "Free Fire", nowMs - 86_400_000L, 900),
            // Older than 7 days — ignored by 7-day window
            LocalPlaySessionEntry("com.old.game", "Old Game", nowMs - 10L * 86_400_000L, 3600)
        )
        val encoded = LocalPlaySessionEntry.encodeList(localEntries, nowMs)
        val decoded = LocalPlaySessionEntry.decodeList(encoded)
        assertEquals(3, decoded.size)

        val localSnapshot = UserProfileEngine.buildWeeklyProfileSnapshot(
            settings = GameTurboSettings(),
            addedGames = emptyList(),
            matchReports = emptyList(),
            localPlaySessions = decoded,
            usageAccessGranted = false,
            nowMs = nowMs,
            timeZone = tz
        )
        assertEquals(ScreenTimeSource.LOCAL_SESSION_TRACKER, localSnapshot.source)
        assertEquals(45, localSnapshot.weeklyTotalMinutes)
        assertEquals("Free Fire", localSnapshot.topGameOfWeek?.appName)
        assertEquals(2, localSnapshot.topGameOfWeek?.sessionCount)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `portrait user profile displays name gmail screen time top game and saves edited profile`() {
        val nowMs = System.currentTimeMillis()
        val mlbb = InstalledAppInfo("com.mobile.legends", "Mobile Legends", "1.9", true)
        val snapshot = UserProfileEngine.buildWeeklyProfileSnapshot(
            settings = GameTurboSettings(profileDisplayName = "Khin Gamer", profileDailyGoalMinutes = 120),
            addedGames = listOf(mlbb),
            matchReports = emptyList(),
            localPlaySessions = listOf(
                LocalPlaySessionEntry(mlbb.packageName, mlbb.appName, nowMs - 60_000L, 3900)
            ),
            usageAccessGranted = false,
            nowMs = nowMs
        )
        var savedName: String? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                UserProfileScreen(
                    settings = GameTurboSettings(
                        profileDisplayName = "Khin Gamer",
                        profileGamerTitle = "Rank Grinder",
                        addedGamePackages = setOf(mlbb.packageName)
                    ),
                    telemetry = HardwareTelemetry(deviceModel = "Pixel 9 Pro", androidVersion = "16", displayRefreshRateHz = 120),
                    permissions = PermissionStatus(usageStatsGranted = false),
                    profileStats = snapshot,
                    remainingTurboSeconds = 3600L,
                    cloudState = CloudSyncUiState(
                        firebaseAvailable = true,
                        user = CloudUserSummary(uid = "uid-123", email = "khin.gamer@gmail.com", displayName = "Khin")
                    ),
                    statusMessage = null,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSaveProfile = { name, _, _, _, _ -> savedName = name },
                    onRefreshProfileStats = {},
                    onLaunchGame = {},
                    onNavigateAddApps = {},
                    onRequestUsageAccess = {},
                    onCloudSignIn = {},
                    onCloudSignOut = {},
                    onCloudSyncNow = {},
                    onCopiedUid = {},
                    onDismissStatus = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_name_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("Khin Gamer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_gmail_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("khin.gamer@gmail.com").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_weekly_screen_time_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_enable_usage_access_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_top_game_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Mobile Legends").assertIsDisplayed()

        // Edit Profile Flow
        composeTestRule.onNodeWithTag("profile_edit_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_edit_name_input").performTextReplacement("Pro Ko Ko")
        composeTestRule.onNodeWithTag("profile_edit_save_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals("Pro Ko Ko", savedName)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `landscape user profile renders two pane layout with connect gmail cta and launches top game`() {
        val nowMs = System.currentTimeMillis()
        val pubg = InstalledAppInfo("com.tencent.ig", "PUBG Mobile", "3.5", true)
        val snapshot = UserProfileEngine.buildWeeklyProfileSnapshot(
            settings = GameTurboSettings(addedGamePackages = setOf(pubg.packageName)),
            addedGames = listOf(pubg),
            matchReports = emptyList(),
            localPlaySessions = listOf(
                LocalPlaySessionEntry(pubg.packageName, pubg.appName, nowMs - 10_000L, 5400)
            ),
            usageAccessGranted = true,
            systemUsageRaw = SystemWeeklyUsageRaw(
                packageTotalsMs = mapOf(pubg.packageName to 90L * 60_000L),
                dailyTotalsMsByDayStart = mapOf(UserProfileEngine.startOfDayMs(nowMs) to 90L * 60_000L)
            ),
            nowMs = nowMs
        )
        var launchedPkg: String? = null
        var clickedSignIn = false

        composeTestRule.setContent {
            TurboGameXTheme {
                UserProfileScreen(
                    settings = GameTurboSettings(addedGamePackages = setOf(pubg.packageName)),
                    telemetry = HardwareTelemetry(deviceModel = "ROG Phone 8", androidVersion = "15"),
                    permissions = PermissionStatus(usageStatsGranted = true),
                    profileStats = snapshot,
                    remainingTurboSeconds = 0L,
                    cloudState = CloudSyncUiState(firebaseAvailable = true, user = null),
                    statusMessage = null,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSaveProfile = { _, _, _, _, _ -> },
                    onRefreshProfileStats = {},
                    onLaunchGame = { launchedPkg = it },
                    onNavigateAddApps = {},
                    onRequestUsageAccess = {},
                    onCloudSignIn = { clickedSignIn = true },
                    onCloudSignOut = {},
                    onCloudSyncNow = {},
                    onCopiedUid = {},
                    onDismissStatus = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_connect_gmail_btn").performScrollTo().performClick()
        assertTrue(clickedSignIn)
        composeTestRule.onNodeWithTag("profile_top_game_launch_btn").performScrollTo().performClick()
        assertEquals(pubg.packageName, launchedPkg)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `launcher home portrait and telemetry tab expose discoverable profile entry`() {
        var profileOpenedCount = 0
        val sampleGame = InstalledAppInfo("com.test.game", "Arena Legends", "2.4.1", true)

        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(
                        profileDisplayName = "Min Min",
                        addedGamePackages = setOf(sampleGame.packageName),
                        selectedGamePackage = sampleGame.packageName
                    ),
                    telemetry = HardwareTelemetry(actualFps = 60, cpuFreqMHz = 1850, ramUsedPercent = 48),
                    permissions = PermissionStatus(),
                    addedGames = listOf(sampleGame),
                    sessionHistory = emptyList(),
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
                    onNavigateProfile = { profileOpenedCount++ }
                )
            }
        }

        composeTestRule.waitForIdle()
        val xSpaceBounds = composeTestRule.onNodeWithTag("tab_x_game_space").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val profileTabBounds = composeTestRule.onNodeWithTag("tab_profile").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected Profile pill right after X-Space pill", profileTabBounds.left >= xSpaceBounds.right - 1f)
        assertTrue("Expected Profile pill on same horizontal row as X-Space pill", kotlin.math.abs(profileTabBounds.center.y - xSpaceBounds.center.y) < 4f)
        composeTestRule.onNodeWithTag("tab_profile").performClick()
        assertEquals(1, profileOpenedCount)

        composeTestRule.onNodeWithTag("open_profile_card_btn").performScrollTo().performClick()
        assertEquals(2, profileOpenedCount)

        composeTestRule.onNodeWithTag("tab_database").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("telemetry_profile_card").performScrollTo().performClick()
        assertEquals(3, profileOpenedCount)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h360dp")
    fun `landscape inline header places profile immediately after x space and opens profile`() {
        var profileOpenedCount = 0
        val sampleGame = InstalledAppInfo("com.test.game", "Arena Legends", "2.4.1", true)

        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(
                        profileDisplayName = "Min Min",
                        addedGamePackages = setOf(sampleGame.packageName),
                        selectedGamePackage = sampleGame.packageName
                    ),
                    telemetry = HardwareTelemetry(actualFps = 90, cpuFreqMHz = 2200, ramUsedPercent = 42),
                    permissions = PermissionStatus(),
                    addedGames = listOf(sampleGame),
                    sessionHistory = emptyList(),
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
                    onNavigateProfile = { profileOpenedCount++ }
                )
            }
        }

        composeTestRule.waitForIdle()
        val xSpaceBounds = composeTestRule.onNodeWithTag("tab_x_game_space").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val profileBounds = composeTestRule.onNodeWithTag("profile_header_btn").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val permissionsBounds = composeTestRule.onNodeWithTag("permissions_button").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected Profile header button right after X-Space", profileBounds.left >= xSpaceBounds.right - 1f)
        assertTrue("Expected Permissions header button after Profile", permissionsBounds.left >= profileBounds.right - 1f)

        composeTestRule.onNodeWithTag("profile_header_btn").performClick()
        assertEquals(1, profileOpenedCount)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w640dp-h360dp")
    fun `compact landscape header keeps profile immediately after x space visible`() {
        var profileOpenedCount = 0
        val sampleGame = InstalledAppInfo("com.test.game", "Arena Legends", "2.4.1", true)

        composeTestRule.setContent {
            TurboGameXTheme {
                LauncherHomeScreen(
                    settings = GameTurboSettings(
                        addedGamePackages = setOf(sampleGame.packageName),
                        selectedGamePackage = sampleGame.packageName
                    ),
                    telemetry = HardwareTelemetry(actualFps = 60, cpuFreqMHz = 1850, ramUsedPercent = 48),
                    permissions = PermissionStatus(),
                    addedGames = listOf(sampleGame),
                    sessionHistory = emptyList(),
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
                    onNavigateProfile = { profileOpenedCount++ }
                )
            }
        }

        composeTestRule.waitForIdle()
        val xSpaceBounds = composeTestRule.onNodeWithTag("tab_x_game_space").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val profileBounds = composeTestRule.onNodeWithTag("profile_header_btn").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("Expected Profile header button right after X-Space on 640dp", profileBounds.left >= xSpaceBounds.right - 1f)
        composeTestRule.onNodeWithTag("profile_header_btn").performClick()
        assertEquals(1, profileOpenedCount)
    }
}
