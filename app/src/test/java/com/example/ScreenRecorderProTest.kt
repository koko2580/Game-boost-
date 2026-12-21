package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.GameTurboSettings
import com.example.data.RecorderBitrate
import com.example.data.RecorderCountdown
import com.example.data.RecorderFps
import com.example.data.RecorderOrientationLock
import com.example.data.RecorderQuality
import com.example.data.RecorderSupportBadge
import com.example.data.RecorderVideoCodec
import com.example.data.SavedRecordingItem
import com.example.data.ScreenRecorderBookmarksCodec
import com.example.data.ScreenRecorderProUtils
import com.example.data.ScreenRecorderUiState
import com.example.ui.screens.ScreenRecorderProActions
import com.example.ui.screens.ScreenRecorderProTab
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ScreenRecorderProTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `dimension resolver supports 480p through 4K and respects orientation lock and alignment`() {
        val (sdW, sdH) = ScreenRecorderProUtils.resolveDimensions(
            rawWidth = 1080,
            rawHeight = 2400,
            quality = RecorderQuality.SD_480P,
            orientation = RecorderOrientationLock.LANDSCAPE
        )
        assertEquals(854, sdW)
        assertEquals(480, sdH)

        val (hdW, hdH) = ScreenRecorderProUtils.resolveDimensions(
            rawWidth = 1080,
            rawHeight = 2400,
            quality = RecorderQuality.HD_720P,
            orientation = RecorderOrientationLock.LANDSCAPE
        )
        assertEquals(1280, hdW)
        assertEquals(720, hdH)

        val (fhdPortW, fhdPortH) = ScreenRecorderProUtils.resolveDimensions(
            rawWidth = 2400,
            rawHeight = 1080,
            quality = RecorderQuality.FHD_1080P,
            orientation = RecorderOrientationLock.PORTRAIT
        )
        assertEquals(1080, fhdPortW)
        assertEquals(1920, fhdPortH)

        val (aligned16W, aligned16H) = ScreenRecorderProUtils.resolveDimensions(
            rawWidth = 2400,
            rawHeight = 1080,
            quality = RecorderQuality.FHD_1080P,
            orientation = RecorderOrientationLock.PORTRAIT,
            widthAlignment = 16,
            heightAlignment = 16
        )
        assertEquals(1072, aligned16W)
        assertEquals(1920, aligned16H)
        assertEquals(0, aligned16W % 16)
        assertEquals(0, aligned16H % 16)

        val (qhdW, qhdH) = ScreenRecorderProUtils.resolveDimensions(
            rawWidth = 1080,
            rawHeight = 2400,
            quality = RecorderQuality.QHD_2K,
            orientation = RecorderOrientationLock.LANDSCAPE
        )
        assertEquals(2560, qhdW)
        assertEquals(1440, qhdH)

        val (uhdW, uhdH) = ScreenRecorderProUtils.resolveDimensions(
            rawWidth = 1080,
            rawHeight = 2400,
            quality = RecorderQuality.UHD_4K,
            orientation = RecorderOrientationLock.LANDSCAPE
        )
        assertEquals(3840, uhdW)
        assertEquals(2160, uhdH)
    }

    @Test
    fun `recommended bitrate scales across resolution and 120fps safely`() {
        val sd30 = ScreenRecorderProUtils.recommendedBitrateBps(RecorderQuality.SD_480P, 30)
        val hd60 = ScreenRecorderProUtils.recommendedBitrateBps(RecorderQuality.HD_720P, 60)
        val fhd120 = ScreenRecorderProUtils.recommendedBitrateBps(RecorderQuality.FHD_1080P, 120)
        val qhd60 = ScreenRecorderProUtils.recommendedBitrateBps(RecorderQuality.QHD_2K, 60)
        val uhd120 = ScreenRecorderProUtils.recommendedBitrateBps(RecorderQuality.UHD_4K, 120)

        assertEquals(4_000_000, sd30)
        assertEquals(10_000_000, hd60)
        assertTrue(fhd120 > ScreenRecorderProUtils.recommendedBitrateBps(RecorderQuality.FHD_1080P, 60))
        assertTrue(qhd60 > fhd120)
        assertEquals(55_000_000, uhd120)
    }

    @Test
    fun `strict exact resolver rejects unsupported 2K 4K and 120fps without fallback`() {
        assertNull(
            ScreenRecorderProUtils.resolveExactCandidate(
                rawWidth = 2400,
                rawHeight = 1080,
                requestedQuality = RecorderQuality.QHD_2K,
                orientation = RecorderOrientationLock.LANDSCAPE,
                requestedFps = 60,
                requestedCodec = RecorderVideoCodec.H264,
                requestedBitrateBps = RecorderBitrate.MBPS_24.bps
            )
        )
        assertNull(
            ScreenRecorderProUtils.resolveExactCandidate(
                rawWidth = 2400,
                rawHeight = 1080,
                requestedQuality = RecorderQuality.UHD_4K,
                orientation = RecorderOrientationLock.LANDSCAPE,
                requestedFps = 60,
                requestedCodec = RecorderVideoCodec.H264,
                requestedBitrateBps = RecorderBitrate.MBPS_40.bps
            )
        )
        assertNull(
            ScreenRecorderProUtils.resolveExactCandidate(
                rawWidth = 2400,
                rawHeight = 1080,
                requestedQuality = RecorderQuality.FHD_1080P,
                orientation = RecorderOrientationLock.LANDSCAPE,
                requestedFps = 120,
                requestedCodec = RecorderVideoCodec.H264,
                requestedBitrateBps = RecorderBitrate.MBPS_24.bps
            )
        )
        assertEquals("HW OK", RecorderSupportBadge(supported = true, maxFps = 120).shortLabel())
        assertEquals("Use HEVC", RecorderSupportBadge(supported = false, requiresHevc = true, maxFps = 0).shortLabel())
        assertEquals("Max 60fps", RecorderSupportBadge(supported = false, maxFps = 60).shortLabel())
        assertEquals("Unsupported", RecorderSupportBadge(supported = false, maxFps = 0).shortLabel())
        assertTrue(ScreenRecorderProUtils.isHighRes(RecorderQuality.QHD_2K))
        assertTrue(ScreenRecorderProUtils.isHighRes(RecorderQuality.UHD_4K))
        assertTrue(!ScreenRecorderProUtils.isHighRes(RecorderQuality.FHD_1080P))
    }

    @Test
    fun `bookmarks codec puts renames and removes keys cleanly`() {
        var json = ScreenRecorderBookmarksCodec.putBookmarks("", "clip_a.mp4", listOf(125L, 12L, 12L, 200L))
        assertEquals(listOf(12L, 125L, 200L), ScreenRecorderBookmarksCodec.decodeMap(json)["clip_a.mp4"])

        json = ScreenRecorderBookmarksCodec.renameKey(json, "clip_a.mp4", "clutch_rank.mp4")
        assertTrue(ScreenRecorderBookmarksCodec.decodeMap(json)["clip_a.mp4"] == null)
        assertEquals(listOf(12L, 125L, 200L), ScreenRecorderBookmarksCodec.decodeMap(json)["clutch_rank.mp4"])

        json = ScreenRecorderBookmarksCodec.removeKey(json, "clutch_rank.mp4")
        assertTrue(ScreenRecorderBookmarksCodec.decodeMap(json).isEmpty())
    }

    @Test
    fun `format helpers display readable duration and file size`() {
        assertEquals("02:05", ScreenRecorderProUtils.formatElapsed(125L))
        assertEquals("1:01:05", ScreenRecorderProUtils.formatElapsed(3665L))
        assertEquals("512 KB", ScreenRecorderProUtils.formatBytes(512L * 1024L))
        assertEquals("12.5 MB", ScreenRecorderProUtils.formatBytes((12.5 * 1024.0 * 1024.0).toLong()))
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `screen recorder pro tab wires pause bookmark codec orientation countdown pill and library`() {
        var pausedToggled = false
        var bookmarked = false
        var pickedCodec: RecorderVideoCodec? = null
        var pickedOrientation: RecorderOrientationLock? = null
        var pickedCountdown: RecorderCountdown? = null
        var pillToggled: Boolean? = null
        var playedItem: SavedRecordingItem? = null

        val sampleClip = SavedRecordingItem(
            uriString = "content://media/external/video/media/42",
            displayName = "TurboX_test.mp4",
            durationMs = 95_000L,
            sizeBytes = 15_728_640L,
            width = 1280,
            height = 720,
            dateAddedSec = 1_700_000_000L,
            bookmarksSec = listOf(18L, 74L)
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ScreenRecorderProTab(
                        settings = GameTurboSettings(),
                        recorderState = ScreenRecorderUiState(
                            isRecording = true,
                            elapsedSeconds = 42L,
                            bookmarksSec = listOf(14L)
                        ),
                        recordings = listOf(sampleClip),
                        actions = ScreenRecorderProActions(
                            onUpdateConfig = { _, _, _ -> },
                            onUpdateCodec = { pickedCodec = it },
                            onUpdateOrientation = { pickedOrientation = it },
                            onUpdateCountdown = { pickedCountdown = it },
                            onToggleFloatingPill = { pillToggled = it },
                            onToggleRecording = {},
                            onTogglePauseResume = { pausedToggled = true },
                            onAddBookmark = { bookmarked = true },
                            onPlayRecording = { playedItem = it }
                        )
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("rec_pause_resume_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(pausedToggled)

        composeTestRule.onNodeWithTag("rec_bookmark_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(bookmarked)

        composeTestRule.onNodeWithTag("rec_floating_pill_toggle").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(false, pillToggled)

        composeTestRule.onNodeWithTag("rec_play_TurboX_test.mp4").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(sampleClip.displayName, playedItem?.displayName)

        // Ensure idle options are untouched while recording
        assertTrue(pickedCodec == null && pickedOrientation == null && pickedCountdown == null)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `unsupported device locks 2K 4K 120fps and blocks Start when 4K is preselected`() {
        var selectedQuality: RecorderQuality? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ScreenRecorderProTab(
                        settings = GameTurboSettings(v14RecorderQuality = RecorderQuality.UHD_4K),
                        recorderState = ScreenRecorderUiState(isRecording = false),
                        recordings = emptyList(),
                        actions = ScreenRecorderProActions(
                            onUpdateConfig = { q, _, _ -> if (q != null) selectedQuality = q },
                            onToggleRecording = {}
                        ),
                        supportProbe = { q, f, _, _ ->
                            if (ScreenRecorderProUtils.isHighRes(q) || f > 60) {
                                RecorderSupportBadge(supported = false, maxFps = 0)
                            } else {
                                RecorderSupportBadge(supported = true, maxFps = f)
                            }
                        }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("v14_recorder_toggle_btn").performScrollTo().assertIsNotEnabled()
        composeTestRule.onNodeWithTag("rec_quality_QHD_2K").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithTag("rec_quality_UHD_4K").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithTag("rec_fps_120").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithTag("rec_quality_SD_480P").performScrollTo().assertIsEnabled().performClick()
        assertEquals(RecorderQuality.SD_480P, selectedQuality)
    }

    @Test
    @Config(sdk = [36], qualifiers = "w360dp-h800dp")
    fun `supported device unlocks and selects 480p 2K 4K 120fps and 40Mbps on narrow screen`() {
        var selectedQuality: RecorderQuality? = null
        var selectedFps: RecorderFps? = null
        var selectedBitrate: RecorderBitrate? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ScreenRecorderProTab(
                        settings = GameTurboSettings(),
                        recorderState = ScreenRecorderUiState(isRecording = false),
                        recordings = emptyList(),
                        actions = ScreenRecorderProActions(
                            onUpdateConfig = { q, f, b ->
                                if (q != null) selectedQuality = q
                                if (f != null) selectedFps = f
                                if (b != null) selectedBitrate = b
                            },
                            onToggleRecording = {}
                        ),
                        supportProbe = { _, f, _, _ ->
                            RecorderSupportBadge(supported = true, maxFps = f)
                        }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("rec_quality_SD_480P").performScrollTo().assertIsEnabled().performClick()
        assertEquals(RecorderQuality.SD_480P, selectedQuality)

        composeTestRule.onNodeWithTag("rec_quality_QHD_2K").performScrollTo().assertIsEnabled().performClick()
        assertEquals(RecorderQuality.QHD_2K, selectedQuality)

        composeTestRule.onNodeWithTag("rec_quality_UHD_4K").performScrollTo().assertIsEnabled().performClick()
        assertEquals(RecorderQuality.UHD_4K, selectedQuality)

        composeTestRule.onNodeWithTag("rec_fps_120").performScrollTo().assertIsEnabled().performClick()
        assertEquals(RecorderFps.FPS_120, selectedFps)

        composeTestRule.onNodeWithTag("rec_bitrate_${RecorderBitrate.MBPS_40.bps}").performScrollTo().assertIsEnabled().performClick()
        assertEquals(RecorderBitrate.MBPS_40, selectedBitrate)
    }
}
