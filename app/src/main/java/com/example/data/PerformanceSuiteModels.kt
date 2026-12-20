package com.example.data

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

val PERF_THERMAL_THRESHOLD_OPTIONS = listOf(39, 41, 43, 45)
val PERF_CHARGE_DIM_OPTIONS = listOf(10, 20, 30)
val PERF_IDLE_DIM_MINUTES_OPTIONS = listOf(1, 2, 3, 5)
const val PERF_CHARGE_HEAT_TRIGGER_C = 38.0f
const val PERF_CHARGE_HEAT_RESET_C = 36.0f
const val PERF_SESSION_LOG_MAX_ENTRIES = 25

enum class PerfEventCause(val label: String) {
    STUTTER("STUTTER"),
    THERMAL("THERMAL"),
    CHARGING("CHARGING"),
    PING("PING"),
    BOOST("BOOST"),
    RESTORE("RESTORE")
}

@Immutable
data class PerfSessionEvent(
    val timestampMs: Long,
    val cause: PerfEventCause,
    val detail: String
) {
    fun formattedTime(): String =
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(timestampMs))
}

@Immutable
data class PerfExitSnapshot(
    val timestampMs: Long,
    val gameName: String,
    val brightnessFraction: Float,
    val autoBrightness: Boolean,
    val volumeFraction: Float,
    val autoRotate: Boolean,
    val wifiLockWasEnabled: Boolean,
    val keepAwakeWasEnabled: Boolean,
    val dndWasEnabled: Boolean
) {
    fun summary(): String {
        val bPct = (brightnessFraction * 100f).toInt().coerceIn(0, 100)
        val vPct = (volumeFraction * 100f).toInt().coerceIn(0, 100)
        return "Saved before $gameName • Bri $bPct% • Vol $vPct%"
    }
}

@Immutable
data class PerfSuiteRuntimeState(
    val wifiLockActive: Boolean = false,
    val wifiLockModeLabel: String = "Idle",
    val hasRestoreSnapshot: Boolean = false,
    val restoreSnapshotSummary: String = "No active snapshot yet",
    val thermalStepdownActive: Boolean = false,
    val chargeHeatDimActive: Boolean = false,
    val appliedChargeDimPercent: Int = 0,
    val pipelineRunning: Boolean = false,
    val lastPipelineSummary: String = "Ready — runs before game launch",
    val idleDimActive: Boolean = false,
    val sessionEvents: List<PerfSessionEvent> = emptyList()
)

object PerformanceSuiteCodec {

    fun encodeSnapshot(snapshot: PerfExitSnapshot?): String {
        if (snapshot == null) return ""
        return runCatching {
            JSONObject().apply {
                put("ts", snapshot.timestampMs)
                put("game", snapshot.gameName)
                put("bri", snapshot.brightnessFraction.toDouble())
                put("autoBri", snapshot.autoBrightness)
                put("vol", snapshot.volumeFraction.toDouble())
                put("autoRot", snapshot.autoRotate)
                put("wifi", snapshot.wifiLockWasEnabled)
                put("awake", snapshot.keepAwakeWasEnabled)
                put("dnd", snapshot.dndWasEnabled)
            }.toString()
        }.getOrDefault("")
    }

    fun decodeSnapshot(raw: String): PerfExitSnapshot? {
        if (raw.isBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            PerfExitSnapshot(
                timestampMs = obj.optLong("ts", 0L),
                gameName = obj.optString("game", "Game"),
                brightnessFraction = obj.optDouble("bri", 0.5).toFloat().coerceIn(0.05f, 1f),
                autoBrightness = obj.optBoolean("autoBri", false),
                volumeFraction = obj.optDouble("vol", 0.5).toFloat().coerceIn(0f, 1f),
                autoRotate = obj.optBoolean("autoRot", true),
                wifiLockWasEnabled = obj.optBoolean("wifi", false),
                keepAwakeWasEnabled = obj.optBoolean("awake", false),
                dndWasEnabled = obj.optBoolean("dnd", false)
            )
        }.getOrNull()
    }

    fun encodeSessionEvents(events: List<PerfSessionEvent>): String {
        if (events.isEmpty()) return ""
        return runCatching {
            val arr = JSONArray()
            events.take(PERF_SESSION_LOG_MAX_ENTRIES).forEach { ev ->
                arr.put(
                    JSONObject().apply {
                        put("ts", ev.timestampMs)
                        put("cause", ev.cause.name)
                        put("detail", ev.detail)
                    }
                )
            }
            arr.toString()
        }.getOrDefault("")
    }

    fun decodeSessionEvents(raw: String): List<PerfSessionEvent> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val cause = runCatching {
                        PerfEventCause.valueOf(obj.optString("cause", "STUTTER"))
                    }.getOrDefault(PerfEventCause.STUTTER)
                    add(
                        PerfSessionEvent(
                            timestampMs = obj.optLong("ts", 0L),
                            cause = cause,
                            detail = obj.optString("detail", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun appendSessionEvent(
        existing: List<PerfSessionEvent>,
        event: PerfSessionEvent,
        maxEntries: Int = PERF_SESSION_LOG_MAX_ENTRIES
    ): List<PerfSessionEvent> = (listOf(event) + existing).take(maxEntries)

    fun computeSteppedBrightness(baseBrightness: Float, dimPercent: Int): Float {
        val factor = (1f - (dimPercent.coerceIn(0, 50) / 100f))
        return (baseBrightness.coerceIn(0.05f, 1f) * factor).coerceIn(0.08f, 1f)
    }

    fun shouldTriggerThermalStepdown(
        batteryTempCelsius: Float,
        thresholdCelsius: Int,
        thermalHeadroomSeconds: Float?
    ): Boolean {
        if (batteryTempCelsius >= thresholdCelsius.toFloat()) return true
        if (thermalHeadroomSeconds != null && thermalHeadroomSeconds in 0f..8f) return true
        return false
    }
}
