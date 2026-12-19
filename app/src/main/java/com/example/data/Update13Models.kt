package com.example.data

import android.util.Base64
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Update 1.3 RGB & Theme Presets (#2 Custom Theme & RGB Accent Studio).
 */
enum class Update13AccentPreset(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long
) {
    CRIMSON("Crimson ROG", 0xFFFF2438L, 0xFF00E5FFL),
    ELECTRIC_CYAN("Cyber Cyan", 0xFF00E5FFL, 0xFF536DFEL),
    ROG_PURPLE("ROG Violet", 0xFFB366FFL, 0xFF00E5FFL),
    NEON_EMERALD("Neon Venom", 0xFF00E676L, 0xFF00E5FFL),
    GOLD_MECHA("Gold Mecha", 0xFFFFB300L, 0xFFFF2438L),
    CUSTOM_RGB("Custom RGB", 0xFFFF2438L, 0xFF00E5FFL)
}

/**
 * Game Library Layout Switcher (#3 Interactive Game Cover Art & Layout Switcher).
 */
enum class GameLibraryLayoutMode(val label: String) {
    BANNER_CARDS("Banner"),
    COMPACT_GRID("Grid"),
    CAROUSEL_3D("3D Deck")
}

/**
 * Audio Spatial Output Latency Mode (#18 Footsteps & Spatial Audio EQ Graph).
 */
enum class AudioRouteLatencyMode(val label: String, val targetOffsetMs: Int) {
    STANDARD("Balanced", 18),
    LOW_LATENCY_WIRED("Wired Ultra-Low", 6),
    BT_SYNC_OFFSET("BT Lip-Sync", 65)
}

@Immutable
data class PerGameCustomMeta(
    val packageName: String,
    val customNickname: String = "",
    val accentColorHex: Long = 0L
) {
    companion object {
        fun decodeList(raw: String): Map<String, PerGameCustomMeta> {
            if (raw.isBlank()) return emptyMap()
            return runCatching {
                val arr = JSONArray(raw)
                buildMap {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val pkg = o.optString("pkg")
                        if (pkg.isBlank()) continue
                        put(
                            pkg,
                            PerGameCustomMeta(
                                packageName = pkg,
                                customNickname = o.optString("nick", ""),
                                accentColorHex = o.optLong("hex", 0L)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyMap())
        }

        fun encodeMap(map: Map<String, PerGameCustomMeta>): String {
            val arr = JSONArray()
            map.values.forEach { m ->
                arr.put(
                    JSONObject().apply {
                        put("pkg", m.packageName)
                        put("nick", m.customNickname)
                        put("hex", m.accentColorHex)
                    }
                )
            }
            return arr.toString()
        }
    }
}

/**
 * #9 Per-Game Auto-Launch Rules Engine
 */
@Immutable
data class PerGameAutoRule(
    val packageName: String,
    val enabled: Boolean = true,
    val autoBoost: Boolean = true,
    val autoDnd: Boolean = true,
    val targetCpuMode: CpuMode = CpuMode.ACCELERATION,
    val targetFps: Int = 120,
    val overlayStyle: GamePanelStyle = GamePanelStyle.TURBO_X_GAME_GENIE_1_0,
    val voicePresetId: String = "natural",
    val autoEnableVoice: Boolean = false
) {
    companion object {
        fun decodeMap(raw: String): Map<String, PerGameAutoRule> {
            if (raw.isBlank()) return emptyMap()
            return runCatching {
                val arr = JSONArray(raw)
                buildMap {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val pkg = o.optString("pkg")
                        if (pkg.isBlank()) continue
                        put(
                            pkg,
                            PerGameAutoRule(
                                packageName = pkg,
                                enabled = o.optBoolean("en", true),
                                autoBoost = o.optBoolean("boost", true),
                                autoDnd = o.optBoolean("dnd", true),
                                targetCpuMode = runCatching { CpuMode.valueOf(o.optString("cpu")) }.getOrDefault(CpuMode.ACCELERATION),
                                targetFps = o.optInt("fps", 120).coerceIn(60, 144),
                                overlayStyle = runCatching { GamePanelStyle.valueOf(o.optString("panel")) }.getOrDefault(GamePanelStyle.TURBO_X_GAME_GENIE_1_0),
                                voicePresetId = o.optString("vc", "natural").ifBlank { "natural" },
                                autoEnableVoice = o.optBoolean("vcOn", false)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyMap())
        }

        fun encodeMap(map: Map<String, PerGameAutoRule>): String {
            val arr = JSONArray()
            map.values.forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("pkg", r.packageName)
                        put("en", r.enabled)
                        put("boost", r.autoBoost)
                        put("dnd", r.autoDnd)
                        put("cpu", r.targetCpuMode.name)
                        put("fps", r.targetFps)
                        put("panel", r.overlayStyle.name)
                        put("vc", r.voicePresetId)
                        put("vcOn", r.autoEnableVoice)
                    }
                )
            }
            return arr.toString()
        }
    }
}

/**
 * #12 Pro Crosshair Studio 2.0 Saved Slots
 */
@Immutable
data class CrosshairSlotProfile(
    val slotIndex: Int,
    val name: String,
    val style: CrosshairStyle,
    val colorIndex: Int,
    val sizeDp: Float,
    val opacity: Float,
    val offsetX: Int,
    val offsetY: Int
) {
    companion object {
        fun defaultSlots(): List<CrosshairSlotProfile> = listOf(
            CrosshairSlotProfile(0, "AR Rush", CrosshairStyle.DYNAMIC_RECOIL, 1, 46f, 0.92f, 0, 0),
            CrosshairSlotProfile(1, "Sniper Pin", CrosshairStyle.SNIPER, 0, 52f, 0.95f, 0, 0),
            CrosshairSlotProfile(2, "Red Dot", CrosshairStyle.DOT, 2, 38f, 0.98f, 0, 0)
        )

        fun decodeList(raw: String): List<CrosshairSlotProfile> {
            if (raw.isBlank()) return defaultSlots()
            val defaults = defaultSlots().associateBy { it.slotIndex }.toMutableMap()
            runCatching {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val idx = o.optInt("idx", i).coerceIn(0, 2)
                    defaults[idx] = CrosshairSlotProfile(
                        slotIndex = idx,
                        name = o.optString("name", "Slot ${idx + 1}").ifBlank { "Slot ${idx + 1}" },
                        style = runCatching { CrosshairStyle.valueOf(o.optString("style")) }.getOrDefault(CrosshairStyle.RETICLE),
                        colorIndex = o.optInt("color", 0).coerceIn(0, CrosshairColorOption.entries.lastIndex),
                        sizeDp = o.optDouble("size", 48.0).toFloat().coerceIn(32f, 76f),
                        opacity = o.optDouble("alpha", 0.92).toFloat().coerceIn(0.35f, 1f),
                        offsetX = o.optInt("ox", 0).coerceIn(-40, 40),
                        offsetY = o.optInt("oy", 0).coerceIn(-40, 40)
                    )
                }
            }
            return (0..2).map { defaults[it]!! }
        }

        fun encodeList(slots: List<CrosshairSlotProfile>): String {
            val arr = JSONArray()
            slots.take(3).forEach { s ->
                arr.put(
                    JSONObject().apply {
                        put("idx", s.slotIndex)
                        put("name", s.name)
                        put("style", s.style.name)
                        put("color", s.colorIndex)
                        put("size", s.sizeDp.toDouble())
                        put("alpha", s.opacity.toDouble())
                        put("ox", s.offsetX)
                        put("oy", s.offsetY)
                    }
                )
            }
            return arr.toString()
        }
    }
}

/**
 * #7 Post-Game Match Report
 */
@Immutable
data class MatchSessionReport(
    val id: String,
    val packageName: String,
    val appName: String,
    val timestampMs: Long,
    val durationSeconds: Int,
    val avgFps: Int,
    val onePercentLowFps: Int,
    val peakTempC: Float,
    val peakRamPercent: Int,
    val batteryDrainPercent: Int,
    val frameStabilityScore: Int
) {
    companion object {
        fun decodeList(raw: String): List<MatchSessionReport> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            MatchSessionReport(
                                id = o.optString("id", "$i"),
                                packageName = o.optString("pkg"),
                                appName = o.optString("name", "Game"),
                                timestampMs = o.optLong("ts", 0L),
                                durationSeconds = o.optInt("dur", 0),
                                avgFps = o.optInt("fps", 60),
                                onePercentLowFps = o.optInt("low1", 55),
                                peakTempC = o.optDouble("temp", 36.0).toFloat(),
                                peakRamPercent = o.optInt("ram", 60),
                                batteryDrainPercent = o.optInt("bat", 2),
                                frameStabilityScore = o.optInt("score", 92)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        fun encodeList(list: List<MatchSessionReport>): String {
            val arr = JSONArray()
            list.take(24).forEach { r ->
                arr.put(
                    JSONObject().apply {
                        put("id", r.id)
                        put("pkg", r.packageName)
                        put("name", r.appName)
                        put("ts", r.timestampMs)
                        put("dur", r.durationSeconds)
                        put("fps", r.avgFps)
                        put("low1", r.onePercentLowFps)
                        put("temp", r.peakTempC.toDouble())
                        put("ram", r.peakRamPercent)
                        put("bat", r.batteryDrainPercent)
                        put("score", r.frameStabilityScore)
                    }
                )
            }
            return arr.toString()
        }
    }
}

/**
 * #14 Screenshot & Match Vault Gallery
 */
@Immutable
data class ScreenshotVaultItem(
    val id: String,
    val uriOrPath: String,
    val displayName: String,
    val gameName: String,
    val tagNote: String = "Highlight",
    val timestampMs: Long
) {
    companion object {
        fun decodeList(raw: String): List<ScreenshotVaultItem> {
            if (raw.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val path = o.optString("uri")
                        if (path.isBlank()) continue
                        add(
                            ScreenshotVaultItem(
                                id = o.optString("id", "$i"),
                                uriOrPath = path,
                                displayName = o.optString("name", "Capture.png"),
                                gameName = o.optString("game", "Turbo X"),
                                tagNote = o.optString("note", "Highlight"),
                                timestampMs = o.optLong("ts", 0L)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        fun encodeList(list: List<ScreenshotVaultItem>): String {
            val arr = JSONArray()
            list.take(36).forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("uri", item.uriOrPath)
                        put("name", item.displayName)
                        put("game", item.gameName)
                        put("note", item.tagNote)
                        put("ts", item.timestampMs)
                    }
                )
            }
            return arr.toString()
        }
    }
}

/**
 * #6 Smart Thermal Predictor & Cool-Down Coach
 */
enum class ThermalPredictRisk(val label: String) {
    COOL("COOL • STEADY"),
    WARMING("WARMING TREND"),
    THROTTLE_SOON("THROTTLE RISK"),
    CRITICAL("THROTTLING ACTIVE")
}

@Immutable
data class ThermalPredictionSnapshot(
    val currentTempC: Float = 33f,
    val tempSlopeCPerMin: Float = 0f,
    val minutesToThrottle: Int? = null,
    val riskLevel: ThermalPredictRisk = ThermalPredictRisk.COOL,
    val coachTip: String = "Thermals are steady. Full performance headroom available."
)

/**
 * #8 Charging Heat Guard & Battery Health Advisor
 */
@Immutable
data class ChargingGuardSnapshot(
    val isCharging: Boolean = false,
    val batteryTempC: Float = 33f,
    val batteryPercent: Int = 80,
    val voltageMv: Int = 3950,
    val warningActive: Boolean = false,
    val advice: String = "Battery discharge normal."
)

/**
 * #10 Live Network Jitter & Signal Radar
 */
@Immutable
data class NetworkRadarSnapshot(
    val pingMs: Int? = null,
    val jitterMs: Int = 0,
    val wifiRssiDbm: Int? = null,
    val stabilityScore: Int = 90,
    val qualityLabel: String = "Ready"
)

/**
 * #15 MOBA / BR Pro Tactical Timers 2.0
 */
@Immutable
data class TacticalTimerItem(
    val id: String,
    val label: String,
    val durationSeconds: Int,
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false,
    val accentHex: Long = 0xFF00E5FFL
)

object TacticalTimerCatalog {
    fun defaults(): List<TacticalTimerItem> = listOf(
        TacticalTimerItem("turtle", "Turtle", 120, 0, false, 0xFF00E5FFL),
        TacticalTimerItem("lord", "Lord / Baron", 180, 0, false, 0xFFFF2438L),
        TacticalTimerItem("buff", "Buff Respawn", 90, 0, false, 0xFFFFB300L),
        TacticalTimerItem("zone", "BR Zone", 150, 0, false, 0xFF00E676L)
    )
}

/**
 * #17 Quick Soundboard SFX Clip Spec
 */
enum class SoundboardWaveformKind {
    CYBER_RUSH,
    TACTICAL_RELOAD,
    PRO_AIRHORN,
    CLUTCH_CHIME,
    GG_FANFARE,
    RADAR_PING
}

@Immutable
data class SoundboardClipSpec(
    val id: String,
    val label: String,
    val badge: String,
    val accentHex: Long,
    val kind: SoundboardWaveformKind
)

object SoundboardCatalog {
    val clips: List<SoundboardClipSpec> = listOf(
        SoundboardClipSpec("rush", "RUSH!", "TAC", 0xFFFF2438L, SoundboardWaveformKind.CYBER_RUSH),
        SoundboardClipSpec("reload", "RELOAD", "SFX", 0xFFFFB300L, SoundboardWaveformKind.TACTICAL_RELOAD),
        SoundboardClipSpec("airhorn", "HORN", "FUN", 0xFFFF6D00L, SoundboardWaveformKind.PRO_AIRHORN),
        SoundboardClipSpec("clutch", "CLUTCH", "PRO", 0xFF00E5FFL, SoundboardWaveformKind.CLUTCH_CHIME),
        SoundboardClipSpec("ggwp", "GG WP", "WIN", 0xFF00E676L, SoundboardWaveformKind.GG_FANFARE),
        SoundboardClipSpec("ping", "PING", "RADAR", 0xFFB366FFL, SoundboardWaveformKind.RADAR_PING)
    )
}

/**
 * Pure deterministic analytics & predictors for Update 1.3 (#6, #7, #8, #10).
 */
object Update13IntelligenceEngine {

    fun evaluateThermalPrediction(
        currentTempC: Float,
        history: List<TelemetryHistorySample>,
        isCharging: Boolean
    ): ThermalPredictionSnapshot {
        val recent = history.takeLast(12)
        val slopePerMin = if (recent.size >= 4) {
            val firstAvg = recent.take(recent.size / 2).map { it.batteryTempCelsius }.average().toFloat()
            val lastAvg = recent.takeLast(recent.size / 2).map { it.batteryTempCelsius }.average().toFloat()
            // Samples arrive roughly every ~1.5s -> window ~18s; scale safely
            ((lastAvg - firstAvg) * 3.0f).coerceIn(-2.0f, 3.5f)
        } else {
            if (isCharging && currentTempC > 37f) 0.45f else 0f
        }

        val throttleThreshold = 43.0f
        val minsToThrottle = when {
            currentTempC >= throttleThreshold -> 0
            slopePerMin > 0.15f -> ((throttleThreshold - currentTempC) / slopePerMin).roundToInt().coerceIn(1, 60)
            else -> null
        }

        val risk = when {
            currentTempC >= 42.5f -> ThermalPredictRisk.CRITICAL
            currentTempC >= 39.5f || (minsToThrottle != null && minsToThrottle <= 8) -> ThermalPredictRisk.THROTTLE_SOON
            currentTempC >= 36.5f || slopePerMin >= 0.45f -> ThermalPredictRisk.WARMING
            else -> ThermalPredictRisk.COOL
        }

        val tip = when (risk) {
            ThermalPredictRisk.CRITICAL -> "Peak thermal load (${String.format("%.1f", currentTempC)}°C). Lower brightness or switch to Cooling."
            ThermalPredictRisk.THROTTLE_SOON -> "Heating +${String.format("%.1f", slopePerMin)}°C/m — ~${minsToThrottle ?: 5}m to throttle. Trim background apps."
            ThermalPredictRisk.WARMING -> "Temperature rising steadily. Avoid fast-charging while in ranked matches."
            ThermalPredictRisk.COOL -> "Thermals optimal (${String.format("%.1f", currentTempC)}°C). Sustained boost ready."
        }

        return ThermalPredictionSnapshot(
            currentTempC = currentTempC,
            tempSlopeCPerMin = slopePerMin,
            minutesToThrottle = minsToThrottle,
            riskLevel = risk,
            coachTip = tip
        )
    }

    fun evaluateChargingGuard(telemetry: HardwareTelemetry): ChargingGuardSnapshot {
        val temp = telemetry.batteryTempCelsius
        val warning = telemetry.isCharging && temp >= 39.0f
        val advice = when {
            !telemetry.isCharging -> "Unplugged • Clean thermal discharge."
            warning -> "Hot Charging (${String.format("%.1f", temp)}°C). Engage Cool Save or unplug briefly to protect battery health."
            temp >= 36.5f -> "Charging Warm (${String.format("%.1f", temp)}°C). Keep brightness moderate."
            else -> "Charging Cool (${String.format("%.1f", temp)}°C) • Safe thermal headroom."
        }
        return ChargingGuardSnapshot(
            isCharging = telemetry.isCharging,
            batteryTempC = temp,
            batteryPercent = telemetry.batteryPercent,
            voltageMv = telemetry.batteryVoltageMv,
            warningActive = warning,
            advice = advice
        )
    }

    fun evaluateNetworkRadar(telemetry: HardwareTelemetry): NetworkRadarSnapshot {
        val ping = telemetry.pingMs
        val jitter = telemetry.pingJitterMs ?: 0
        val rssi = telemetry.wifiRssiDbm
        var score = 96
        if (ping != null) {
            score -= ((ping - 20).coerceAtLeast(0) * 0.45f).roundToInt()
        }
        score -= (jitter * 2)
        if (rssi != null && rssi < -65) {
            score -= ((-65 - rssi) * 1.4f).roundToInt()
        }
        val clamped = score.coerceIn(15, 100)
        val label = when {
            ping == null && telemetry.networkType == "Offline" -> "Offline"
            clamped >= 85 -> "Ultra Stable"
            clamped >= 65 -> "Good Link"
            else -> "Jitter Risk"
        }
        return NetworkRadarSnapshot(
            pingMs = ping,
            jitterMs = jitter,
            wifiRssiDbm = rssi,
            stabilityScore = clamped,
            qualityLabel = label
        )
    }

    fun buildMatchReport(
        packageName: String,
        appName: String,
        durationSeconds: Int,
        history: List<TelemetryHistorySample>,
        currentTelemetry: HardwareTelemetry,
        startBatteryPercent: Int
    ): MatchSessionReport {
        val fpsValues = history.map { it.actualFps }.filter { it > 0 }
        val avgFps = if (fpsValues.isNotEmpty()) fpsValues.average().roundToInt() else currentTelemetry.actualFps.coerceAtLeast(30)
        val sortedFps = fpsValues.sorted()
        val low1Fps = if (sortedFps.isNotEmpty()) {
            sortedFps.first()
        } else {
            (avgFps - 4).coerceAtLeast(15)
        }
        val peakTemp = (history.maxOfOrNull { it.batteryTempCelsius } ?: currentTelemetry.batteryTempCelsius)
        val drain = (startBatteryPercent - currentTelemetry.batteryPercent).coerceIn(0, 100)
        val stability = if (avgFps > 0) ((low1Fps.toFloat() / avgFps.toFloat()) * 100f).roundToInt().coerceIn(40, 100) else 90

        return MatchSessionReport(
            id = "${packageName}_${System.currentTimeMillis()}",
            packageName = packageName,
            appName = appName,
            timestampMs = System.currentTimeMillis(),
            durationSeconds = durationSeconds.coerceAtLeast(1),
            avgFps = avgFps,
            onePercentLowFps = low1Fps,
            peakTempC = peakTemp,
            peakRamPercent = currentTelemetry.ramUsedPercent,
            batteryDrainPercent = drain,
            frameStabilityScore = stability
        )
    }
}

/**
 * #20 Full Profile Backup & 1-Code Sync Export / Import Codec (TX13:...).
 */
@Immutable
data class TurboXFullBackupPayload(
    val settings: GameTurboSettings,
    val valid: Boolean
)

object TurboXFullBackupCodec {
    private const val PREFIX = "TX13:"

    fun exportBackupCode(settings: GameTurboSettings): String {
        val root = JSONObject().apply {
            put("v", 13)
            put("themePreset", settings.v13AccentPreset.name)
            put("customAccentHex", settings.v13CustomAccentHex)
            put("glassAlpha", settings.v13CardGlassAlpha.toDouble())
            put("glowIntensity", settings.v13GlowIntensity.toDouble())
            put("libraryLayout", settings.v13GameLibraryLayout.name)
            put("haptics", settings.v13HapticsEnabled)
            put("soundPack", settings.v13SoundPackEnabled)
            put("ultraLite", settings.v13UltraLiteUi)
            put("pillLocked", settings.v13FloatingPillLocked)
            put("pillOpacity", settings.v13FloatingPillOpacity.toDouble())
            put("miniPill", settings.v13MiniTelemetryPillEnabled)
            put("audioLatency", settings.v13AudioLatencyMode.name)
            put("panelStyle", settings.gamePanelStyle.name)
            put("cpuMode", settings.cpuMode.name)
            put("fpsTarget", settings.frameRateTarget)
            put("crosshairStyle", settings.crosshairStyle.name)
            put("crosshairColor", settings.crosshairColorIndex)
            put("crosshairSize", settings.crosshairSizeDp.toDouble())
            put("crosshairOpacity", settings.crosshairOpacity.toDouble())
            put("crosshairOx", settings.crosshairOffsetX)
            put("crosshairOy", settings.crosshairOffsetY)
            put("crosshairSlots", settings.v13CrosshairSlotsJson)
            put("autoRules", settings.v13PerGameAutoRulesJson)
            put("gameMeta", settings.v13PerGameCustomMetaJson)
            put("voicePresets", settings.voiceCustomPresetsJson)
            put("voice10Band", settings.voice10BandEqCsv)
            put("voiceDeEsser", settings.voiceDeEsserAmount.toDouble())
            put("plugins", JSONArray(settings.enabledPluginIds.toList()))
        }
        val encoded = Base64.encodeToString(root.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        return "$PREFIX$encoded"
    }

    fun applyBackupCode(current: GameTurboSettings, rawCode: String): TurboXFullBackupPayload? {
        val trimmed = rawCode.trim()
        val jsonText = when {
            trimmed.startsWith(PREFIX) -> {
                val b64 = trimmed.removePrefix(PREFIX)
                runCatching { String(Base64.decode(b64, Base64.DEFAULT), Charsets.UTF_8) }.getOrNull() ?: return null
            }
            trimmed.startsWith("{") -> trimmed
            else -> return null
        }
        return runCatching {
            val o = JSONObject(jsonText)
            if (!o.has("v")) return null
            val pluginsSet = buildSet {
                val arr = o.optJSONArray("plugins")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i)
                        if (id.isNotBlank()) add(id)
                    }
                }
            }
            val updated = current.copy(
                v13AccentPreset = runCatching { Update13AccentPreset.valueOf(o.optString("themePreset")) }.getOrDefault(current.v13AccentPreset),
                v13CustomAccentHex = o.optLong("customAccentHex", current.v13CustomAccentHex),
                v13CardGlassAlpha = o.optDouble("glassAlpha", current.v13CardGlassAlpha.toDouble()).toFloat().coerceIn(0.45f, 0.98f),
                v13GlowIntensity = o.optDouble("glowIntensity", current.v13GlowIntensity.toDouble()).toFloat().coerceIn(0f, 1.5f),
                v13GameLibraryLayout = runCatching { GameLibraryLayoutMode.valueOf(o.optString("libraryLayout")) }.getOrDefault(current.v13GameLibraryLayout),
                v13HapticsEnabled = o.optBoolean("haptics", current.v13HapticsEnabled),
                v13SoundPackEnabled = o.optBoolean("soundPack", current.v13SoundPackEnabled),
                v13UltraLiteUi = o.optBoolean("ultraLite", current.v13UltraLiteUi),
                v13FloatingPillLocked = o.optBoolean("pillLocked", current.v13FloatingPillLocked),
                v13FloatingPillOpacity = o.optDouble("pillOpacity", current.v13FloatingPillOpacity.toDouble()).toFloat().coerceIn(0.35f, 1f),
                v13MiniTelemetryPillEnabled = o.optBoolean("miniPill", current.v13MiniTelemetryPillEnabled),
                v13AudioLatencyMode = runCatching { AudioRouteLatencyMode.valueOf(o.optString("audioLatency")) }.getOrDefault(current.v13AudioLatencyMode),
                gamePanelStyle = runCatching { GamePanelStyle.valueOf(o.optString("panelStyle")) }.getOrDefault(current.gamePanelStyle),
                cpuMode = runCatching { CpuMode.valueOf(o.optString("cpuMode")) }.getOrDefault(current.cpuMode),
                frameRateTarget = o.optInt("fpsTarget", current.frameRateTarget).coerceIn(60, 144),
                crosshairStyle = runCatching { CrosshairStyle.valueOf(o.optString("crosshairStyle")) }.getOrDefault(current.crosshairStyle),
                crosshairColorIndex = o.optInt("crosshairColor", current.crosshairColorIndex).coerceIn(0, CrosshairColorOption.entries.lastIndex),
                crosshairSizeDp = o.optDouble("crosshairSize", current.crosshairSizeDp.toDouble()).toFloat().coerceIn(32f, 76f),
                crosshairOpacity = o.optDouble("crosshairOpacity", current.crosshairOpacity.toDouble()).toFloat().coerceIn(0.35f, 1f),
                crosshairOffsetX = o.optInt("crosshairOx", current.crosshairOffsetX).coerceIn(-40, 40),
                crosshairOffsetY = o.optInt("crosshairOy", current.crosshairOffsetY).coerceIn(-40, 40),
                v13CrosshairSlotsJson = o.optString("crosshairSlots", current.v13CrosshairSlotsJson),
                v13PerGameAutoRulesJson = o.optString("autoRules", current.v13PerGameAutoRulesJson),
                v13PerGameCustomMetaJson = o.optString("gameMeta", current.v13PerGameCustomMetaJson),
                voiceCustomPresetsJson = o.optString("voicePresets", current.voiceCustomPresetsJson),
                voice10BandEqCsv = o.optString("voice10Band", current.voice10BandEqCsv),
                voiceDeEsserAmount = o.optDouble("voiceDeEsser", current.voiceDeEsserAmount.toDouble()).toFloat().coerceIn(0f, 1f),
                enabledPluginIds = if (pluginsSet.isNotEmpty()) pluginsSet else current.enabledPluginIds
            )
            TurboXFullBackupPayload(updated, valid = true)
        }.getOrNull()
    }
}
