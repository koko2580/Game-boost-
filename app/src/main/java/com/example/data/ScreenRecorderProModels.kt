package com.example.data

import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.os.Build
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

enum class RecorderOrientationLock(val label: String) {
    AUTO("Auto"),
    LANDSCAPE("Landscape"),
    PORTRAIT("Portrait")
}

enum class RecorderVideoCodec(val label: String, val mime: String, val tagline: String) {
    H264("H.264", "video/avc", "Best compatibility"),
    HEVC("H.265 (HEVC)", "video/hevc", "~40% smaller files")
}

enum class RecorderCountdown(val seconds: Int, val label: String) {
    OFF(0, "Off"),
    SEC_3(3, "3s"),
    SEC_5(5, "5s"),
    SEC_10(10, "10s")
}

@Immutable
data class SavedRecordingItem(
    val uriString: String,
    val displayName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val dateAddedSec: Long,
    val bookmarksSec: List<Long> = emptyList(),
    val filePath: String? = null
) {
    fun resolutionLabel(): String = if (width > 0 && height > 0) "${width}x${height}" else "MP4"
    fun formattedDuration(): String = ScreenRecorderProUtils.formatElapsed((durationMs / 1000L).coerceAtLeast(0L))
    fun formattedSize(): String = ScreenRecorderProUtils.formatBytes(sizeBytes)
}

object ScreenRecorderBookmarksCodec {

    fun encodeMap(map: Map<String, List<Long>>): String {
        if (map.isEmpty()) return ""
        return runCatching {
            val root = JSONObject()
            map.forEach { (fileName, stamps) ->
                if (stamps.isNotEmpty()) {
                    val arr = JSONArray()
                    stamps.sorted().distinct().forEach { arr.put(it) }
                    root.put(fileName, arr)
                }
            }
            root.toString()
        }.getOrDefault("")
    }

    fun decodeMap(raw: String): Map<String, List<Long>> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            buildMap {
                val keys = root.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val arr = root.optJSONArray(key) ?: continue
                    val list = buildList {
                        for (i in 0 until arr.length()) {
                            add(arr.optLong(i, 0L).coerceAtLeast(0L))
                        }
                    }.sorted().distinct()
                    if (list.isNotEmpty()) put(key, list)
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun putBookmarks(raw: String, displayName: String, stamps: List<Long>): String {
        val mutable = decodeMap(raw).toMutableMap()
        val cleaned = stamps.sorted().distinct()
        if (cleaned.isEmpty()) {
            mutable.remove(displayName)
        } else {
            mutable[displayName] = cleaned
        }
        return encodeMap(mutable)
    }

    fun renameKey(raw: String, oldName: String, newName: String): String {
        val mutable = decodeMap(raw).toMutableMap()
        val existing = mutable.remove(oldName) ?: return raw
        mutable[newName] = existing
        return encodeMap(mutable)
    }

    fun removeKey(raw: String, displayName: String): String {
        val mutable = decodeMap(raw).toMutableMap()
        if (mutable.remove(displayName) == null) return raw
        return encodeMap(mutable)
    }
}

@Immutable
data class RecorderCandidate(
    val quality: RecorderQuality,
    val width: Int,
    val height: Int,
    val fps: Int,
    val codec: RecorderVideoCodec,
    val bitrateBps: Int,
    val hardwareVerified: Boolean
)

@Immutable
data class RecorderSupportBadge(
    val supported: Boolean,
    val requiresHevc: Boolean = false,
    val maxFps: Int = 30
) {
    fun shortLabel(): String = when {
        supported -> "HW OK"
        requiresHevc -> "Use HEVC"
        maxFps > 0 -> "Max ${maxFps}fps"
        else -> "Unsupported"
    }
}

object ScreenRecorderProUtils {

    @Volatile
    private var cachedEncoderInfos: List<MediaCodecInfo>? = null

    private fun isRobolectricEnv(): Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    private fun getEncoderCodecInfos(): List<MediaCodecInfo> {
        if (!isRobolectricEnv()) {
            cachedEncoderInfos?.let { return it }
        }
        val encoders = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder }
        }.getOrDefault(emptyList())
        if (!isRobolectricEnv() && encoders.isNotEmpty()) {
            cachedEncoderInfos = encoders
        }
        return encoders
    }

    private fun isHardwareEncoder(info: MediaCodecInfo): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            info.isHardwareAccelerated
        } else {
            val name = info.name.lowercase(Locale.US)
            !name.startsWith("omx.google.") &&
                !name.startsWith("c2.android.") &&
                !name.contains(".sw.")
        }
    }

    fun isHighRes(quality: RecorderQuality): Boolean =
        quality == RecorderQuality.QHD_2K || quality == RecorderQuality.UHD_4K

    fun isHevcEncoderSupported(): Boolean {
        return runCatching {
            getEncoderCodecInfos().any { info ->
                isHardwareEncoder(info) &&
                    info.supportedTypes.any { it.equals("video/hevc", ignoreCase = true) }
            }
        }.getOrDefault(false)
    }

    fun recommendedBitrateBps(quality: RecorderQuality, fps: Int): Int {
        val base = when (quality) {
            RecorderQuality.SD_480P -> 4_000_000
            RecorderQuality.HD_720P -> 8_000_000
            RecorderQuality.FHD_1080P -> 14_000_000
            RecorderQuality.QHD_2K -> 24_000_000
            RecorderQuality.UHD_4K -> 38_000_000
        }
        return when {
            fps >= 120 -> (base * 1.45f).toInt().coerceAtMost(55_000_000)
            fps >= 60 -> (base * 1.25f).toInt().coerceAtMost(48_000_000)
            else -> base
        }
    }

    fun resolveDimensions(
        rawWidth: Int,
        rawHeight: Int,
        quality: RecorderQuality,
        orientation: RecorderOrientationLock,
        widthAlignment: Int = 2,
        heightAlignment: Int = 2
    ): Pair<Int, Int> {
        val isLandscape = when (orientation) {
            RecorderOrientationLock.LANDSCAPE -> true
            RecorderOrientationLock.PORTRAIT -> false
            RecorderOrientationLock.AUTO -> rawWidth >= rawHeight
        }
        val targetW = if (isLandscape) quality.longEdge else quality.shortEdge
        val targetH = if (isLandscape) quality.shortEdge else quality.longEdge
        val alignW = widthAlignment.coerceIn(2, 16)
        val alignH = heightAlignment.coerceIn(2, 16)
        val alignedW = ((targetW / alignW) * alignW).coerceAtLeast(480)
        val alignedH = ((targetH / alignH) * alignH).coerceAtLeast(480)
        return alignedW to alignedH
    }

    fun probeEncoderSupport(
        mime: String,
        width: Int,
        height: Int,
        fps: Int,
        requestedBitrateBps: Int,
        hardwareOnly: Boolean = true
    ): Pair<Boolean, Int> {
        return runCatching {
            val matching = getEncoderCodecInfos().filter { info ->
                (!hardwareOnly || isHardwareEncoder(info)) &&
                    info.supportedTypes.any { it.equals(mime, ignoreCase = true) }
            }
            for (info in matching) {
                val caps = runCatching { info.getCapabilitiesForType(mime).videoCapabilities }.getOrNull() ?: continue
                val sizeOk = runCatching { caps.isSizeSupported(width, height) }.getOrDefault(false)
                val sizeRateOk = if (sizeOk) {
                    runCatching { caps.areSizeAndRateSupported(width, height, fps.toDouble()) }.getOrDefault(false)
                } else false
                if (sizeRateOk) {
                    val clamped = runCatching { caps.bitrateRange.clamp(requestedBitrateBps) }
                        .getOrDefault(requestedBitrateBps.coerceIn(2_000_000, 60_000_000))
                    return@runCatching true to clamped
                }
            }
            false to requestedBitrateBps.coerceIn(2_000_000, 60_000_000)
        }.getOrDefault(false to requestedBitrateBps.coerceIn(2_000_000, 60_000_000))
    }

    fun queryMaxSupportedFps(
        mime: String,
        width: Int,
        height: Int,
        hardwareOnly: Boolean = true
    ): Int {
        return runCatching {
            var best = 0
            for (info in getEncoderCodecInfos()) {
                if (hardwareOnly && !isHardwareEncoder(info)) continue
                if (info.supportedTypes.none { it.equals(mime, ignoreCase = true) }) continue
                val caps = runCatching { info.getCapabilitiesForType(mime).videoCapabilities }.getOrNull() ?: continue
                if (!runCatching { caps.isSizeSupported(width, height) }.getOrDefault(false)) continue
                val upper = runCatching { caps.getSupportedFrameRatesFor(width, height).upper.toInt() }.getOrDefault(0)
                if (upper > best) best = upper
            }
            best
        }.getOrDefault(0)
    }

    fun probeQualitySupport(
        rawWidth: Int,
        rawHeight: Int,
        quality: RecorderQuality,
        fps: Int,
        orientation: RecorderOrientationLock,
        preferredCodec: RecorderVideoCodec
    ): RecorderSupportBadge {
        val (w, h) = resolveDimensions(rawWidth, rawHeight, quality, orientation)
        val recBps = recommendedBitrateBps(quality, fps)
        val (prefOk, _) = probeEncoderSupport(preferredCodec.mime, w, h, fps, recBps, hardwareOnly = true)
        if (prefOk) return RecorderSupportBadge(supported = true, requiresHevc = false, maxFps = fps)

        val prefMaxFps = queryMaxSupportedFps(preferredCodec.mime, w, h, hardwareOnly = true)
        if (preferredCodec == RecorderVideoCodec.H264) {
            val (hevcOk, _) = probeEncoderSupport(RecorderVideoCodec.HEVC.mime, w, h, fps, recBps, hardwareOnly = true)
            if (hevcOk) return RecorderSupportBadge(supported = false, requiresHevc = true, maxFps = prefMaxFps)
        }
        return RecorderSupportBadge(supported = false, requiresHevc = false, maxFps = prefMaxFps)
    }

    /**
     * Strictly resolves the exact requested resolution, FPS, and codec with NO fallback.
     * For 2K, 4K, and >60 FPS, returns null unless a genuine hardware encoder explicitly supports it.
     */
    fun resolveExactCandidate(
        rawWidth: Int,
        rawHeight: Int,
        requestedQuality: RecorderQuality,
        orientation: RecorderOrientationLock,
        requestedFps: Int,
        requestedCodec: RecorderVideoCodec,
        requestedBitrateBps: Int
    ): RecorderCandidate? {
        val (w, h) = resolveDimensions(rawWidth, rawHeight, requestedQuality, orientation)
        val targetBps = maxOf(requestedBitrateBps, recommendedBitrateBps(requestedQuality, requestedFps))
            .coerceIn(2_000_000, 60_000_000)
        val (hwOk, clampedBps) = probeEncoderSupport(
            mime = requestedCodec.mime,
            width = w,
            height = h,
            fps = requestedFps,
            requestedBitrateBps = targetBps,
            hardwareOnly = true
        )
        if (isHighRes(requestedQuality) || requestedFps > 60) {
            if (!hwOk) return null
        }
        return RecorderCandidate(
            quality = requestedQuality,
            width = w,
            height = h,
            fps = requestedFps,
            codec = requestedCodec,
            bitrateBps = if (hwOk) clampedBps else targetBps,
            hardwareVerified = hwOk
        )
    }

    fun formatElapsed(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val hrs = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return if (hrs > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        }
    }
}
