package com.example

import com.example.ui.components.XSpaceRenderTier
import com.example.ui.components.resolveXSpaceRenderProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XSpaceOptimizationTest {

    @Test
    fun flagshipHardware_selectsUltraTier() {
        val profile = resolveXSpaceRenderProfile(
            isLowRamDevice = false,
            totalRamMb = 8192L,
            cpuCores = 8,
            lowRamOverlayMode = false,
            ultraLiteUi = false,
            homeAnimation = true
        )
        assertEquals(XSpaceRenderTier.ULTRA, profile.tier)
        assertTrue(profile.animateEmbers)
        assertTrue(profile.useSpringAnimations)
        assertTrue(profile.useAmbientGlows)
        assertEquals(10, profile.emberCount)
    }

    @Test
    fun midRangeHardware_selectsBalancedTier() {
        val profile = resolveXSpaceRenderProfile(
            isLowRamDevice = false,
            totalRamMb = 4096L,
            cpuCores = 8,
            lowRamOverlayMode = false,
            ultraLiteUi = false,
            homeAnimation = true
        )
        assertEquals(XSpaceRenderTier.BALANCED, profile.tier)
        assertTrue(profile.animateEmbers)
        assertFalse(profile.useSpringAnimations)
        assertEquals(6, profile.emberCount)
    }

    @Test
    fun lowRamOrQuadCoreOrUltraLite_selectsLiteTier() {
        val byFlag = resolveXSpaceRenderProfile(
            isLowRamDevice = true,
            totalRamMb = 6144L,
            cpuCores = 8,
            lowRamOverlayMode = false,
            ultraLiteUi = false,
            homeAnimation = true
        )
        val byRam = resolveXSpaceRenderProfile(
            isLowRamDevice = false,
            totalRamMb = 3072L,
            cpuCores = 8,
            lowRamOverlayMode = false,
            ultraLiteUi = false,
            homeAnimation = true
        )
        val byCores = resolveXSpaceRenderProfile(
            isLowRamDevice = false,
            totalRamMb = 8192L,
            cpuCores = 4,
            lowRamOverlayMode = false,
            ultraLiteUi = false,
            homeAnimation = true
        )
        val byUltraLite = resolveXSpaceRenderProfile(
            isLowRamDevice = false,
            totalRamMb = 8192L,
            cpuCores = 8,
            lowRamOverlayMode = false,
            ultraLiteUi = true,
            homeAnimation = true
        )

        listOf(byFlag, byRam, byCores, byUltraLite).forEach { p ->
            assertEquals(XSpaceRenderTier.LITE, p.tier)
            assertFalse(p.animateEmbers)
            assertEquals(0, p.emberCount)
            assertFalse(p.useAmbientGlows)
            assertFalse(p.useTranslucentSurfaces)
            assertFalse(p.useSpringAnimations)
            assertTrue(p.hexRadiusDp >= 24f)
            assertTrue(p.videoStartDelayMs >= 250L)
        }
    }

    @Test
    fun animationsDisabled_disablesEmbersButKeepsVisualPolish() {
        val profile = resolveXSpaceRenderProfile(
            isLowRamDevice = false,
            totalRamMb = 8192L,
            cpuCores = 8,
            lowRamOverlayMode = false,
            ultraLiteUi = false,
            homeAnimation = false
        )
        assertEquals(XSpaceRenderTier.LITE, profile.tier)
        assertFalse(profile.animateEmbers)
        assertTrue(profile.useAmbientGlows)
        assertTrue(profile.useTranslucentSurfaces)
    }
}
