package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Zero-permission Pre-Launch Storage & RAM Pressure Cleaner.
 * Uses StatFs internal filesystem headroom, app/external cache analysis,
 * ActivityManager memory telemetry, and /proc/meminfo ZRAM inspection.
 */
class StoragePressureCleaner(
    private val context: Context,
    private val hardware: SystemHardwareController
) {
    suspend fun inspectHealth(): StorageRamHealthSnapshot = withContext(Dispatchers.IO) {
        readHealthSnapshotInternal()
    }

    suspend fun runPreLaunchClean(
        protectedPackages: Set<String>,
        allKnownPackages: List<String>,
        backgroundLimitIndex: Int,
        cacheLimitIndex: Int,
        stepDelayMs: Long = 220L,
        onProgress: (StorageCleanPhase, Float, StorageRamHealthSnapshot?) -> Unit = { _, _, _ -> }
    ): StorageCleanUiState = withContext(Dispatchers.IO) {
        onProgress(StorageCleanPhase.SCANNING, 0.16f, null)
        val before = readHealthSnapshotInternal()
        if (stepDelayMs > 0L) delay(stepDelayMs)

        onProgress(StorageCleanPhase.CLEANING_CACHE, 0.44f, before)
        val clearedKb = hardware.clearAppCaches(cacheLimitIndex.coerceAtLeast(1))
        if (stepDelayMs > 0L) delay(stepDelayMs)

        onProgress(StorageCleanPhase.TRIMMING_RAM, 0.72f, before)
        val boostResult = hardware.performRealMemoryBoost(
            protectedPackages = protectedPackages,
            allKnownPackages = allKnownPackages,
            backgroundLimitIndex = backgroundLimitIndex,
            cacheLimitIndex = cacheLimitIndex.coerceAtLeast(1)
        )
        if (stepDelayMs > 0L) delay(stepDelayMs)

        onProgress(StorageCleanPhase.VERIFYING, 0.90f, before)
        val after = readHealthSnapshotInternal()
        if (stepDelayMs > 0L) delay(stepDelayMs)

        val totalFreedKb = (clearedKb + boostResult.clearedCacheKb).coerceAtLeast(0L)
        StorageCleanUiState(
            isVisible = true,
            phase = StorageCleanPhase.COMPLETED,
            progress = 1f,
            beforeSnapshot = before,
            afterSnapshot = after,
            freedStorageKb = totalFreedKb,
            freedRamMb = boostResult.freedMb,
            trimmedApps = boostResult.trimmedPackages
        )
    }

    private fun readHealthSnapshotInternal(): StorageRamHealthSnapshot {
        val (totalGb, freeGb, usedPct) = readInternalStorageStats()
        val internalCacheBytes = computeDirectoryBytes(context.cacheDir) +
            computeDirectoryBytes(context.codeCacheDir)
        val externalCacheBytes = computeDirectoryBytes(runCatching { context.externalCacheDir }.getOrNull())

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val ramTotalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val ramAvailMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val ramUsedPercent = (((ramTotalMb - ramAvailMb).toFloat() / ramTotalMb.toFloat()) * 100f)
            .toInt()
            .coerceIn(0, 100)
        val zramMb = readZramTotalMb()

        val pressure = evaluatePressureLevel(
            storageFreeGb = freeGb,
            storageUsedPercent = usedPct,
            ramUsedPercent = ramUsedPercent
        )
        val advice = buildAdvice(pressure, freeGb, usedPct, ramUsedPercent)

        return StorageRamHealthSnapshot(
            storageTotalGb = totalGb,
            storageFreeGb = freeGb,
            storageUsedPercent = usedPct,
            appCacheKb = internalCacheBytes / 1024L,
            externalCacheKb = externalCacheBytes / 1024L,
            ramTotalMb = ramTotalMb,
            ramAvailableMb = ramAvailMb,
            ramUsedPercent = ramUsedPercent,
            zramTotalMb = zramMb,
            pressureLevel = pressure,
            advice = advice
        )
    }

    private fun readInternalStorageStats(): Triple<Float, Float, Int> {
        return runCatching {
            val path = context.filesDir?.path ?: context.cacheDir.path
            val stat = StatFs(path)
            val totalBytes = stat.totalBytes.coerceAtLeast(1L)
            val availBytes = stat.availableBytes.coerceIn(0L, totalBytes)
            val gbDivisor = 1024f * 1024f * 1024f
            val totalGb = (totalBytes / gbDivisor).coerceAtLeast(0.1f)
            val freeGb = (availBytes / gbDivisor).coerceAtLeast(0f)
            val usedPct = (((totalBytes - availBytes).toDouble() / totalBytes.toDouble()) * 100.0)
                .toInt()
                .coerceIn(0, 100)
            Triple(totalGb, freeGb, usedPct)
        }.getOrDefault(Triple(64f, 24f, 62))
    }

    private fun computeDirectoryBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.listFiles()?.forEach { child ->
            total += if (child.isDirectory) {
                computeDirectoryBytes(child)
            } else {
                child.length()
            }
        }
        return total
    }

    private fun readZramTotalMb(): Long {
        return runCatching {
            val file = File("/proc/meminfo")
            if (!file.exists()) return@runCatching 0L
            var swapKb = 0L
            file.bufferedReader().useLines { lines ->
                for (line in lines) {
                    if (line.startsWith("SwapTotal:")) {
                        swapKb = line.substringAfter(":").trim().substringBefore(" ").toLongOrNull() ?: 0L
                        break
                    }
                }
            }
            swapKb / 1024L
        }.getOrDefault(0L)
    }

    companion object {
        fun evaluatePressureLevel(
            storageFreeGb: Float,
            storageUsedPercent: Int,
            ramUsedPercent: Int
        ): StoragePressureLevel {
            return when {
                storageFreeGb < 2.0f || storageUsedPercent >= 90 || ramUsedPercent >= 86 ->
                    StoragePressureLevel.THROTTLE_RISK
                storageFreeGb < 5.0f || storageUsedPercent >= 78 || ramUsedPercent >= 72 ->
                    StoragePressureLevel.MODERATE
                else -> StoragePressureLevel.HEALTHY
            }
        }

        fun buildAdvice(
            level: StoragePressureLevel,
            storageFreeGb: Float,
            storageUsedPercent: Int,
            ramUsedPercent: Int
        ): String = when (level) {
            StoragePressureLevel.THROTTLE_RISK ->
                "High I/O & memory pressure (${storageUsedPercent}% storage, ${ramUsedPercent}% RAM). Run cleanup before match."
            StoragePressureLevel.MODERATE ->
                "Moderate load (${String.format(java.util.Locale.US, "%.1f", storageFreeGb)} GB free). Quick cache & RAM trim recommended."
            StoragePressureLevel.HEALTHY ->
                "Optimal flash & RAM headroom (${String.format(java.util.Locale.US, "%.1f", storageFreeGb)} GB free) — zero I/O choke."
        }
    }
}
