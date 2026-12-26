package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.InstalledAppInfo
import com.example.ui.components.CARD_VIDEO_ROTATION_AUTO
import com.example.ui.components.GameCardVideoCodec
import com.example.ui.components.GameCardVideoConfig
import com.example.ui.components.VideoMetadataInfo
import com.example.ui.components.XSpaceGameCarousel
import com.example.ui.components.computeTextureCoverTransform
import com.example.ui.components.detectSurfaceTextureRotationDeg
import com.example.ui.components.resolveVideoOrientationPlan
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GameCardVideoTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun codecRoundTrip_supportsSetRotateRemoveAndLegacyString() {
        var json = ""
        json = GameCardVideoCodec.withVideo(
            rawJson = json,
            packageName = "com.mobile.legends",
            config = GameCardVideoConfig(path = "/files/ml.mp4", rotationMode = CARD_VIDEO_ROTATION_AUTO)
        )
        json = GameCardVideoCodec.withVideo(
            rawJson = json,
            packageName = "com.tencent.ig",
            config = GameCardVideoConfig(path = "/files/pubg.mp4", rotationMode = 90)
        )

        val parsed = GameCardVideoCodec.parseAll(json)
        assertEquals("/files/ml.mp4", parsed["com.mobile.legends"]?.path)
        assertEquals(CARD_VIDEO_ROTATION_AUTO, parsed["com.mobile.legends"]?.rotationMode)
        assertEquals(90, parsed["com.tencent.ig"]?.rotationMode)

        val rotatedJson = GameCardVideoCodec.withRotation(json, "com.mobile.legends", 180)
        assertEquals(180, GameCardVideoCodec.parseAll(rotatedJson)["com.mobile.legends"]?.rotationMode)

        val removedJson = GameCardVideoCodec.withoutVideo(rotatedJson, "com.tencent.ig")
        val afterRemove = GameCardVideoCodec.parseAll(removedJson)
        assertNull(afterRemove["com.tencent.ig"])
        assertEquals("/files/ml.mp4", afterRemove["com.mobile.legends"]?.path)

        val legacyParsed = GameCardVideoCodec.parseAll("""{"com.legacy.game":"/files/legacy.mp4"}""")
        assertEquals("/files/legacy.mp4", legacyParsed["com.legacy.game"]?.path)
        assertEquals(CARD_VIDEO_ROTATION_AUTO, legacyParsed["com.legacy.game"]?.rotationMode)
    }

    @Test
    fun detectSurfaceTextureRotation_identifiesAllFourOrientations() {
        val identity = floatArrayOf(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f
        )
        val rot90 = floatArrayOf(
            0f, 1f, 0f, 0f,
            -1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f
        )
        val rot180 = floatArrayOf(
            -1f, 0f, 0f, 0f,
            0f, -1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f
        )
        val rot270 = floatArrayOf(
            0f, -1f, 0f, 0f,
            1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f
        )
        assertEquals(0, detectSurfaceTextureRotationDeg(identity))
        assertEquals(90, detectSurfaceTextureRotationDeg(rot90))
        assertEquals(180, detectSurfaceTextureRotationDeg(rot180))
        assertEquals(270, detectSurfaceTextureRotationDeg(rot270))
    }

    @Test
    fun coverTransform_preservesAspectRatioAndCoversLandscapeCard() {
        val cardW = 334f
        val cardH = 172f

        // Landscape 16:9 video, unrotated
        val tLand = computeTextureCoverTransform(cardW, cardH, 1920f, 1080f, 0)
        val drawnLandW = cardW * tLand.scaleX
        val drawnLandH = cardH * tLand.scaleY
        assertTrue(drawnLandW >= cardW - 0.1f && drawnLandH >= cardH - 0.1f)
        assertEquals(1920f / 1080f, drawnLandW / drawnLandH, 0.01f)
        assertEquals(0f, tLand.rotationDeg, 0.01f)

        // Portrait video encoded raw 1920x1080 with 90deg rotation needed
        val tRot90 = computeTextureCoverTransform(cardW, cardH, 1920f, 1080f, 90)
        // After rotating 90deg, pre-rotation X becomes final height, Y becomes final width
        val finalW = cardH * tRot90.scaleY
        val finalH = cardW * tRot90.scaleX
        assertTrue(finalW >= cardW - 0.1f && finalH >= cardH - 0.1f)
        assertEquals(1080f / 1920f, finalW / finalH, 0.01f)
        assertEquals(90f, tRot90.rotationDeg, 0.01f)

        // Upside-down 180deg landscape video
        val tRot180 = computeTextureCoverTransform(cardW, cardH, 1920f, 1080f, 180)
        assertEquals(180f, tRot180.rotationDeg, 0.01f)
        assertEquals(1920f / 1080f, (cardW * tRot180.scaleX) / (cardH * tRot180.scaleY), 0.01f)
    }

    @Test
    fun orientationPlan_avoidsDoubleRotationWhenSurfaceTextureAlreadyRotated() {
        val meta = VideoMetadataInfo(width = 1920, height = 1080, rotationDeg = 90)

        // Decoder already applied 90deg on SurfaceTexture -> remaining rotation must be 0, dims swapped
        val (dimsAutoSt, rotAutoSt) = resolveVideoOrientationPlan(
            metadata = meta,
            rotationMode = CARD_VIDEO_ROTATION_AUTO,
            surfaceTextureRotationDeg = 90
        )
        assertEquals(0, rotAutoSt)
        assertEquals(1080f, dimsAutoSt.first, 0.01f)
        assertEquals(1920f, dimsAutoSt.second, 0.01f)

        // SurfaceTexture did NOT rotate -> apply 90deg in TextureView using raw dims
        val (dimsAutoRaw, rotAutoRaw) = resolveVideoOrientationPlan(
            metadata = meta,
            rotationMode = CARD_VIDEO_ROTATION_AUTO,
            surfaceTextureRotationDeg = 0
        )
        assertEquals(90, rotAutoRaw)
        assertEquals(1920f, dimsAutoRaw.first, 0.01f)
        assertEquals(1080f, dimsAutoRaw.second, 0.01f)
    }

    @Test
    fun selectedGameCard_showsPencilEditButtonAndInvokesCallback() {
        val game = InstalledAppInfo(
            packageName = "com.test.game",
            appName = "Test Game",
            versionName = "1.0.0",
            isSystemApp = false
        )
        var editedPackage: String? = null

        composeTestRule.setContent {
            TurboGameXTheme {
                XSpaceGameCarousel(
                    addedGames = listOf(game),
                    selectedGamePackage = game.packageName,
                    totalUsageMinutes = 12,
                    compactHeight = false,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSelectGame = {},
                    onOpenGameTools = {},
                    onNavigateAddApps = {},
                    onEditGameCard = { editedPackage = it.packageName }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Edit game card video").assertIsDisplayed()
        composeTestRule.onNodeWithTag("xspace_game_tune_btn").performClick()
        assertEquals("com.test.game", editedPackage)
    }
}
