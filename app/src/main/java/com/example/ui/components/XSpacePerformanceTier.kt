package com.example.ui.components

import android.app.ActivityManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.data.GameTurboSettings

enum class XSpaceRenderTier {
    ULTRA,
    BALANCED,
    LITE
}

@Immutable
data class XSpaceRenderProfile(
    val tier: XSpaceRenderTier,
    val animateEmbers: Boolean,
    val emberCount: Int,
    val hexRadiusDp: Float,
    val useAmbientGlows: Boolean,
    val useTranslucentSurfaces: Boolean,
    val useSpringAnimations: Boolean,
    val transitionDurationMs: Int,
    val videoStartDelayMs: Long
) {
    val isLite: Boolean get() = tier == XSpaceRenderTier.LITE

    companion object {
        val ULTRA = XSpaceRenderProfile(
            tier = XSpaceRenderTier.ULTRA,
            animateEmbers = true,
            emberCount = 10,
            hexRadiusDp = 18f,
            useAmbientGlows = true,
            useTranslucentSurfaces = true,
            useSpringAnimations = true,
            transitionDurationMs = 240,
            videoStartDelayMs = 120L
        )
        val BALANCED = XSpaceRenderProfile(
            tier = XSpaceRenderTier.BALANCED,
            animateEmbers = true,
            emberCount = 6,
            hexRadiusDp = 21f,
            useAmbientGlows = true,
            useTranslucentSurfaces = true,
            useSpringAnimations = false,
            transitionDurationMs = 180,
            videoStartDelayMs = 180L
        )
        val LITE = XSpaceRenderProfile(
            tier = XSpaceRenderTier.LITE,
            animateEmbers = false,
            emberCount = 0,
            hexRadiusDp = 26f,
            useAmbientGlows = false,
            useTranslucentSurfaces = false,
            useSpringAnimations = false,
            transitionDurationMs = 110,
            videoStartDelayMs = 280L
        )
    }
}

/**
 * Pure, testable tier selector balancing smooth 60/90/120fps visuals against CPU/RAM/GPU cost.
 */
fun resolveXSpaceRenderProfile(
    isLowRamDevice: Boolean,
    totalRamMb: Long,
    cpuCores: Int,
    lowRamOverlayMode: Boolean,
    ultraLiteUi: Boolean,
    homeAnimation: Boolean
): XSpaceRenderProfile {
    val safeCores = cpuCores.coerceAtLeast(1)
    val lowRamHardware = isLowRamDevice || (totalRamMb in 1L..3_800L) || safeCores <= 4
    val midRamHardware = totalRamMb in 3_801L..5_800L || safeCores <= 6

    return when {
        lowRamHardware || lowRamOverlayMode || ultraLiteUi -> XSpaceRenderProfile.LITE
        !homeAnimation -> XSpaceRenderProfile.LITE.copy(
            hexRadiusDp = 20f,
            useAmbientGlows = true,
            useTranslucentSurfaces = true,
            transitionDurationMs = 120
        )
        midRamHardware -> XSpaceRenderProfile.BALANCED
        else -> XSpaceRenderProfile.ULTRA
    }
}

private fun readTotalRamMb(context: Context): Long = runCatching {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return@runCatching 0L
    val info = ActivityManager.MemoryInfo()
    am.getMemoryInfo(info)
    info.totalMem / (1024L * 1024L)
}.getOrDefault(0L)

private fun readSystemLowRamFlag(context: Context): Boolean = runCatching {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    am?.isLowRamDevice == true
}.getOrDefault(false)

@Composable
fun rememberXSpaceRenderProfile(
    settings: GameTurboSettings,
    isLowRamDeviceFlag: Boolean
): XSpaceRenderProfile {
    val context = LocalContext.current
    val hardware = remember(context) {
        Triple(
            readSystemLowRamFlag(context),
            readTotalRamMb(context),
            Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        )
    }
    return remember(
        hardware,
        isLowRamDeviceFlag,
        settings.lowRamOverlayMode,
        settings.v13UltraLiteUi,
        settings.homeAnimation
    ) {
        resolveXSpaceRenderProfile(
            isLowRamDevice = hardware.first || isLowRamDeviceFlag,
            totalRamMb = hardware.second,
            cpuCores = hardware.third,
            lowRamOverlayMode = settings.lowRamOverlayMode,
            ultraLiteUi = settings.v13UltraLiteUi,
            homeAnimation = settings.homeAnimation
        )
    }
}
