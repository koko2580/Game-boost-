package com.example.data

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

enum class GamerRankTier(
    val label: String,
    val minXp: Int,
    val colorHex: Long
) {
    ROOKIE("Rookie Pilot", 0, 0xFF94A3B8L),
    STRIKER("Cyber Striker", 150, 0xFF00E5FFL),
    VANGUARD("Tactical Vanguard", 450, 0xFF00E676L),
    ACE_PILOT("Ace Commander", 900, 0xFFFFB300L),
    CYBER_LEGEND("Cyber Legend", 1700, 0xFFFF2438L),
    APEX_MYTHIC("Apex Mythic", 3000, 0xFFA855F7L)
}

data class GamerRankProgress(
    val tier: GamerRankTier = GamerRankTier.ROOKIE,
    val nextTier: GamerRankTier? = GamerRankTier.STRIKER,
    val level: Int = 1,
    val currentXp: Int = 0,
    val progressFraction: Float = 0f,
    val xpToNext: Int = 150
)

data class LocalPlaySessionEntry(
    val packageName: String,
    val appName: String,
    val timestampMs: Long,
    val durationSeconds: Int
) {
    companion object {
        private const val RETENTION_MS = 14L * 24L * 60L * 60L * 1000L
        private const val MAX_ENTRIES = 200

        fun decodeList(raw: String): List<LocalPlaySessionEntry> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val pkg = obj.optString("pkg", "").trim()
                        if (pkg.isBlank()) continue
                        add(
                            LocalPlaySessionEntry(
                                packageName = pkg,
                                appName = obj.optString("name", pkg).ifBlank { pkg },
                                timestampMs = obj.optLong("ts", 0L),
                                durationSeconds = obj.optInt("dur", 0).coerceAtLeast(0)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        fun encodeList(entries: List<LocalPlaySessionEntry>, nowMs: Long = System.currentTimeMillis()): String {
            val cutoff = nowMs - RETENTION_MS
            val trimmed = entries
                .filter { it.timestampMs >= cutoff && it.durationSeconds > 0 && it.packageName.isNotBlank() }
                .sortedByDescending { it.timestampMs }
                .take(MAX_ENTRIES)
            val arr = JSONArray()
            trimmed.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("pkg", item.packageName)
                        put("name", item.appName)
                        put("ts", item.timestampMs)
                        put("dur", item.durationSeconds)
                    }
                )
            }
            return arr.toString()
        }
    }
}

enum class ScreenTimeSource(val label: String) {
    SYSTEM_USAGE_STATS("Android Usage Access"),
    LOCAL_SESSION_TRACKER("Turbo X Session Log"),
    NONE("No Activity Recorded Yet")
}

data class DailyScreenTimeBucket(
    val dayStartMs: Long,
    val dayLabel: String,
    val minutes: Int,
    val isToday: Boolean
)

data class WeeklyGamePlayEntry(
    val packageName: String,
    val appName: String,
    val totalMinutes: Int,
    val sessionCount: Int,
    val sharePercent: Int,
    val lastPlayedMs: Long,
    val avgFps: Int? = null,
    val bestStability: Int? = null
)

data class SystemWeeklyUsageRaw(
    val packageTotalsMs: Map<String, Long> = emptyMap(),
    val dailyTotalsMsByDayStart: Map<Long, Long> = emptyMap(),
    val lastPlayedMsByPkg: Map<String, Long> = emptyMap(),
    val packageSessionCounts: Map<String, Int> = emptyMap()
)

data class UserProfileStatsSnapshot(
    val weeklyTotalMinutes: Int = 0,
    val todayMinutes: Int = 0,
    val dailyAvgMinutes: Int = 0,
    val peakDayLabel: String = "—",
    val peakDayMinutes: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val dailyBuckets: List<DailyScreenTimeBucket> = emptyList(),
    val topGames: List<WeeklyGamePlayEntry> = emptyList(),
    val topGameOfWeek: WeeklyGamePlayEntry? = null,
    val source: ScreenTimeSource = ScreenTimeSource.NONE,
    val usageAccessGranted: Boolean = false,
    val gamerRank: GamerRankProgress = GamerRankProgress(),
    val lifetimeBoosts: Int = 0,
    val lifetimeAdsWatched: Int = 0,
    val totalMatchesLogged: Int = 0,
    val bestAvgFps: Int? = null,
    val bestStabilityScore: Int? = null,
    val lastUpdatedMs: Long = 0L
)

object UserProfileEngine {

    val DEFAULT_GAMER_TITLES: List<String> = listOf(
        "Tactical Striker",
        "FPS Sharpshooter",
        "MOBA Strategist",
        "Frame Chaser",
        "Rank Grinder",
        "Esports Tactician"
    )

    val DAILY_GOAL_OPTIONS: List<Int> = listOf(60, 120, 180, 240, 360)

    fun formatPlayDuration(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val hours = safe / 60
        val mins = safe % 60
        return when {
            hours <= 0 -> "${mins}m"
            mins == 0 -> "${hours}h"
            else -> "${hours}h ${mins}m"
        }
    }

    fun computeGamerRank(
        totalUsageMinutes: Int,
        weeklyMinutes: Int,
        totalBoostCount: Int,
        adsWatchedCount: Int,
        addedGamesCount: Int,
        matchReportCount: Int
    ): GamerRankProgress {
        val effectivePlayMins = maxOf(totalUsageMinutes.coerceAtLeast(0), weeklyMinutes.coerceAtLeast(0))
        val currentXp = (
            effectivePlayMins * 3 +
                totalBoostCount.coerceAtLeast(0) * 18 +
                adsWatchedCount.coerceAtLeast(0) * 35 +
                addedGamesCount.coerceAtLeast(0) * 25 +
                matchReportCount.coerceAtLeast(0) * 20
            ).coerceAtLeast(0)

        val tiers = GamerRankTier.entries
        val tierIndex = tiers.indexOfLast { currentXp >= it.minXp }.coerceAtLeast(0)
        val currentTier = tiers[tierIndex]
        val nextTier = tiers.getOrNull(tierIndex + 1)

        val progress = if (nextTier == null) {
            1f
        } else {
            val span = (nextTier.minXp - currentTier.minXp).coerceAtLeast(1)
            ((currentXp - currentTier.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
        val xpToNext = if (nextTier == null) 0 else (nextTier.minXp - currentXp).coerceAtLeast(0)
        val level = (currentXp / 100) + 1

        return GamerRankProgress(
            tier = currentTier,
            nextTier = nextTier,
            level = level,
            currentXp = currentXp,
            progressFraction = progress,
            xpToNext = xpToNext
        )
    }

    fun startOfDayMs(
        timestampMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = timestampMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun buildLast7DayStarts(
        nowMs: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): List<Long> {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = startOfDayMs(nowMs, timeZone)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        return List(7) {
            val value = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, 1)
            value
        }
    }

    fun buildWeeklyProfileSnapshot(
        settings: GameTurboSettings,
        addedGames: List<InstalledAppInfo>,
        matchReports: List<MatchSessionReport>,
        localPlaySessions: List<LocalPlaySessionEntry>,
        usageAccessGranted: Boolean,
        systemUsageRaw: SystemWeeklyUsageRaw? = null,
        resolvedLabels: Map<String, String> = emptyMap(),
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): UserProfileStatsSnapshot {
        val dayStarts = buildLast7DayStarts(nowMs = nowMs, timeZone = timeZone)
        val weekStartMs = dayStarts.first()
        val todayStartMs = dayStarts.last()
        val dayFormat = SimpleDateFormat("EEE", Locale.US).apply { this.timeZone = timeZone }

        val labelByPkg = buildMap {
            putAll(resolvedLabels)
            matchReports.forEach { if (it.appName.isNotBlank()) put(it.packageName, it.appName) }
            localPlaySessions.forEach { if (it.appName.isNotBlank()) put(it.packageName, it.appName) }
            addedGames.forEach { if (it.appName.isNotBlank()) put(it.packageName, it.appName) }
        }

        val reportsThisWeek = matchReports.filter { it.timestampMs in weekStartMs..nowMs }
        val allReportsByPkg = matchReports.groupBy { it.packageName }

        val localThisWeek = localPlaySessions.filter {
            it.timestampMs in weekStartMs..nowMs && it.durationSeconds > 0
        }

        // Choose real data source priority:
        // 1) System UsageStatsManager (when granted and non-zero data returned)
        // 2) Local real Turbo X session logs + MatchSessionReport durations
        val sysTotalMinutesMap = mutableMapOf<String, Int>()
        val sysDailyMinutesMap = mutableMapOf<Long, Int>()
        if (usageAccessGranted && systemUsageRaw != null) {
            systemUsageRaw.packageTotalsMs.forEach { (pkg, ms) ->
                val mins = (ms / 60_000L).toInt()
                if (mins > 0) sysTotalMinutesMap[pkg] = mins
            }
            systemUsageRaw.dailyTotalsMsByDayStart.forEach { (dayStart, ms) ->
                val mins = (ms / 60_000L).toInt()
                if (mins > 0) sysDailyMinutesMap[dayStart] = mins
            }
        }

        val hasSystemData = sysTotalMinutesMap.values.sum() > 0 || sysDailyMinutesMap.values.sum() > 0

        val dailyMinutesMap: Map<Long, Int>
        val pkgMinutesMap: Map<String, Int>
        val pkgSessionCountMap: Map<String, Int>
        val pkgLastPlayedMap: Map<String, Long>
        val source: ScreenTimeSource

        if (hasSystemData) {
            source = ScreenTimeSource.SYSTEM_USAGE_STATS
            dailyMinutesMap = dayStarts.associateWith { d -> sysDailyMinutesMap[d] ?: 0 }
            pkgMinutesMap = sysTotalMinutesMap
            pkgSessionCountMap = systemUsageRaw?.packageSessionCounts.orEmpty()
            pkgLastPlayedMap = systemUsageRaw?.lastPlayedMsByPkg.orEmpty()
        } else {
            // Merge localPlaySessions and reportsThisWeek without double-counting close timestamps
            val combinedSecondsByPkg = mutableMapOf<String, Int>()
            val combinedSecondsByDay = mutableMapOf<Long, Int>()
            val countByPkg = mutableMapOf<String, Int>()
            val lastByPkg = mutableMapOf<String, Long>()

            if (localThisWeek.isNotEmpty()) {
                localThisWeek.forEach { entry ->
                    combinedSecondsByPkg[entry.packageName] =
                        (combinedSecondsByPkg[entry.packageName] ?: 0) + entry.durationSeconds
                    val dayKey = startOfDayMs(entry.timestampMs, timeZone)
                    if (dayKey in dayStarts) {
                        combinedSecondsByDay[dayKey] =
                            (combinedSecondsByDay[dayKey] ?: 0) + entry.durationSeconds
                    }
                    countByPkg[entry.packageName] = (countByPkg[entry.packageName] ?: 0) + 1
                    lastByPkg[entry.packageName] = maxOf(lastByPkg[entry.packageName] ?: 0L, entry.timestampMs)
                }
            } else if (reportsThisWeek.isNotEmpty()) {
                reportsThisWeek.forEach { rep ->
                    combinedSecondsByPkg[rep.packageName] =
                        (combinedSecondsByPkg[rep.packageName] ?: 0) + rep.durationSeconds.coerceAtLeast(0)
                    val dayKey = startOfDayMs(rep.timestampMs, timeZone)
                    if (dayKey in dayStarts) {
                        combinedSecondsByDay[dayKey] =
                            (combinedSecondsByDay[dayKey] ?: 0) + rep.durationSeconds.coerceAtLeast(0)
                    }
                    countByPkg[rep.packageName] = (countByPkg[rep.packageName] ?: 0) + 1
                    lastByPkg[rep.packageName] = maxOf(lastByPkg[rep.packageName] ?: 0L, rep.timestampMs)
                }
            }

            if (combinedSecondsByPkg.values.sum() > 0) {
                source = ScreenTimeSource.LOCAL_SESSION_TRACKER
                dailyMinutesMap = dayStarts.associateWith { dayKey ->
                    val secs = combinedSecondsByDay[dayKey] ?: 0
                    if (secs > 0) ((secs + 30) / 60).coerceAtLeast(1) else 0
                }
                pkgMinutesMap = combinedSecondsByPkg.mapValues { (_, secs) ->
                    if (secs > 0) ((secs + 30) / 60).coerceAtLeast(1) else 0
                }
                pkgSessionCountMap = countByPkg
                pkgLastPlayedMap = lastByPkg
            } else {
                source = ScreenTimeSource.NONE
                dailyMinutesMap = dayStarts.associateWith { 0 }
                pkgMinutesMap = emptyMap()
                pkgSessionCountMap = emptyMap()
                pkgLastPlayedMap = emptyMap()
            }
        }

        val dailyBuckets = dayStarts.map { dayStart ->
            DailyScreenTimeBucket(
                dayStartMs = dayStart,
                dayLabel = dayFormat.format(Date(dayStart)),
                minutes = (dailyMinutesMap[dayStart] ?: 0).coerceAtLeast(0),
                isToday = dayStart == todayStartMs
            )
        }

        val bucketSum = dailyBuckets.sumOf { it.minutes }
        val pkgSum = pkgMinutesMap.values.sum()
        val weeklyTotalMinutes = maxOf(bucketSum, pkgSum)
        val todayMinutes = dailyBuckets.lastOrNull()?.minutes ?: 0
        val activeDaysCount = dailyBuckets.count { it.minutes > 0 }.coerceAtLeast(1)
        val dailyAvgMinutes = if (weeklyTotalMinutes > 0) (weeklyTotalMinutes.toFloat() / activeDaysCount).roundToInt() else 0
        val peakBucket = dailyBuckets.maxByOrNull { it.minutes }?.takeIf { it.minutes > 0 }

        val topGames = pkgMinutesMap.entries
            .filter { it.value > 0 }
            .sortedWith(
                compareByDescending<Map.Entry<String, Int>> { it.value }
                    .thenByDescending { pkgLastPlayedMap[it.key] ?: 0L }
            )
            .take(8)
            .map { (pkg, mins) ->
                val share = if (pkgSum > 0) {
                    ((mins.toFloat() / pkgSum.toFloat()) * 100f).roundToInt().coerceIn(1, 100)
                } else 0
                val pkgReports = allReportsByPkg[pkg].orEmpty()
                val avgFps = pkgReports.takeIf { it.isNotEmpty() }?.map { it.avgFps }?.average()?.roundToInt()
                val bestStability = pkgReports.maxOfOrNull { it.frameStabilityScore }
                val appName = labelByPkg[pkg] ?: pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
                WeeklyGamePlayEntry(
                    packageName = pkg,
                    appName = appName,
                    totalMinutes = mins,
                    sessionCount = (pkgSessionCountMap[pkg] ?: pkgReports.size.coerceAtLeast(1)).coerceAtLeast(1),
                    sharePercent = share,
                    lastPlayedMs = pkgLastPlayedMap[pkg] ?: pkgReports.maxOfOrNull { it.timestampMs } ?: 0L,
                    avgFps = avgFps,
                    bestStability = bestStability
                )
            }

        val rank = computeGamerRank(
            totalUsageMinutes = settings.totalUsageMinutes,
            weeklyMinutes = weeklyTotalMinutes,
            totalBoostCount = settings.totalBoostCount,
            adsWatchedCount = settings.adsWatchedCount,
            addedGamesCount = settings.addedGamePackages.size,
            matchReportCount = matchReports.size
        )

        return UserProfileStatsSnapshot(
            weeklyTotalMinutes = weeklyTotalMinutes,
            todayMinutes = todayMinutes,
            dailyAvgMinutes = dailyAvgMinutes,
            peakDayLabel = peakBucket?.dayLabel ?: "—",
            peakDayMinutes = peakBucket?.minutes ?: 0,
            dailyGoalMinutes = settings.profileDailyGoalMinutes.coerceIn(15, 720),
            dailyBuckets = dailyBuckets,
            topGames = topGames,
            topGameOfWeek = topGames.firstOrNull(),
            source = source,
            usageAccessGranted = usageAccessGranted,
            gamerRank = rank,
            lifetimeBoosts = settings.totalBoostCount,
            lifetimeAdsWatched = settings.adsWatchedCount,
            totalMatchesLogged = matchReports.size,
            bestAvgFps = matchReports.maxOfOrNull { it.avgFps },
            bestStabilityScore = matchReports.maxOfOrNull { it.frameStabilityScore },
            lastUpdatedMs = nowMs
        )
    }

    fun queryDeviceWeeklyGameStats(
        context: Context,
        candidateGamePackages: Set<String>,
        allInstalledGames: List<InstalledAppInfo>,
        nowMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Pair<SystemWeeklyUsageRaw, Map<String, String>> {
        val targetGames = mutableSetOf<String>().apply {
            addAll(candidateGamePackages)
        }
        val labels = mutableMapOf<String, String>()
        allInstalledGames.forEach { labels[it.packageName] = it.appName }

        // Also check PackageManager for Android category GAME across installed apps
        runCatching {
            val pm = context.packageManager
            val apps = pm.getInstalledApplications(0)
            apps.forEach { app ->
                val isGame = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    app.category == ApplicationInfo.CATEGORY_GAME
                } else {
                    @Suppress("DEPRECATION")
                    (app.flags and ApplicationInfo.FLAG_IS_GAME) != 0
                }
                if (isGame || app.packageName in targetGames) {
                    targetGames.add(app.packageName)
                    if (!labels.containsKey(app.packageName)) {
                        labels[app.packageName] = pm.getApplicationLabel(app)?.toString()?.ifBlank { app.packageName } ?: app.packageName
                    }
                }
            }
        }

        if (targetGames.isEmpty()) {
            return SystemWeeklyUsageRaw() to labels
        }

        val dayStarts = buildLast7DayStarts(nowMs = nowMs, timeZone = timeZone)
        val weekStartMs = dayStarts.first()

        val raw = runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return@runCatching SystemWeeklyUsageRaw()

            val pkgTotalsMs = mutableMapOf<String, Long>()
            val lastPlayedMs = mutableMapOf<String, Long>()
            val dailyTotalsMs = mutableMapOf<Long, Long>()
            val pkgSessions = mutableMapOf<String, Int>()

            // Aggregate per-day foreground usage cleanly across daily buckets
            for (i in dayStarts.indices) {
                val dayStart = dayStarts[i]
                val dayEnd = if (i < dayStarts.lastIndex) dayStarts[i + 1] - 1L else nowMs
                val dayStats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, dayStart, dayEnd).orEmpty()
                // Deduplicate same package per day bucket by keeping max or summing disjoint buckets falling inside [dayStart, dayEnd]
                var dayTotalForGames = 0L
                val bestPerPkgForDay = mutableMapOf<String, Long>()
                dayStats.forEach { stat ->
                    val pkg = stat.packageName ?: return@forEach
                    if (pkg !in targetGames) return@forEach
                    val fgMs = stat.totalTimeInForeground
                    if (fgMs <= 0L) return@forEach
                    // Ensure bucket overlaps [dayStart, dayEnd]
                    if (stat.lastTimeUsed in dayStart..dayEnd || stat.firstTimeStamp in dayStart..dayEnd) {
                        val existing = bestPerPkgForDay[pkg] ?: 0L
                        if (fgMs > existing) {
                            bestPerPkgForDay[pkg] = fgMs
                        }
                        if (stat.lastTimeUsed > (lastPlayedMs[pkg] ?: 0L)) {
                            lastPlayedMs[pkg] = stat.lastTimeUsed
                        }
                    }
                }
                bestPerPkgForDay.forEach { (pkg, ms) ->
                    dayTotalForGames += ms
                    pkgTotalsMs[pkg] = (pkgTotalsMs[pkg] ?: 0L) + ms
                    pkgSessions[pkg] = (pkgSessions[pkg] ?: 0) + 1
                }
                if (dayTotalForGames > 0L) {
                    dailyTotalsMs[dayStart] = dayTotalForGames
                }
            }

            // Cross-verify package totals with queryAndAggregateUsageStats for the 7-day range
            val agg = usm.queryAndAggregateUsageStats(weekStartMs, nowMs)
            agg?.forEach { (pkg, stat) ->
                if (pkg in targetGames && stat.totalTimeInForeground > 0L) {
                    val existing = pkgTotalsMs[pkg] ?: 0L
                    if (stat.totalTimeInForeground > existing) {
                        pkgTotalsMs[pkg] = stat.totalTimeInForeground
                    }
                    if (stat.lastTimeUsed > (lastPlayedMs[pkg] ?: 0L)) {
                        lastPlayedMs[pkg] = stat.lastTimeUsed
                    }
                }
            }

            SystemWeeklyUsageRaw(
                packageTotalsMs = pkgTotalsMs,
                dailyTotalsMsByDayStart = dailyTotalsMs,
                lastPlayedMsByPkg = lastPlayedMs,
                packageSessionCounts = pkgSessions
            )
        }.getOrDefault(SystemWeeklyUsageRaw())

        return raw to labels
    }
}
