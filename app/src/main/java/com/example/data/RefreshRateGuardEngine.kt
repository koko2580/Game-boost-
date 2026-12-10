package com.example.data

import android.Manifest
import androidx.compose.runtime.Immutable
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

enum class RefreshLockCapability(val label: String) {
    LOCKED_SECURE("120Hz System Locked"),
    PARTIAL_SYSTEM_WRITE("System Write Only"),
    NEEDS_ADB_PERMISSION("Needs ADB / Shizuku Grant"),
    UNLOCKED("Standby (OS Default)")
}

data class SystemRefreshSnapshot(
    val sysMinRefreshRate: String? = null,
    val sysPeakRefreshRate: String? = null,
    val sysUserRefreshRate: String? = null,
    val globalMinRefreshRate: String? = null,
    val globalPeakRefreshRate: String? = null,
    val secMiuiRefreshRate: String? = null
) {
    fun encode(): String = JSONObject().apply {
        put("sMin", sysMinRefreshRate ?: "__UNSET__")
        put("sPeak", sysPeakRefreshRate ?: "__UNSET__")
        put("sUser", sysUserRefreshRate ?: "__UNSET__")
        put("gMin", globalMinRefreshRate ?: "__UNSET__")
        put("gPeak", globalPeakRefreshRate ?: "__UNSET__")
        put("secMiui", secMiuiRefreshRate ?: "__UNSET__")
    }.toString()

    companion object {
        fun decode(raw: String): SystemRefreshSnapshot? {
            if (raw.isBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                fun optVal(key: String): String? {
                    val v = obj.optString(key, "__UNSET__")
                    return if (v == "__UNSET__") null else v
                }
                SystemRefreshSnapshot(
                    sysMinRefreshRate = optVal("sMin"),
                    sysPeakRefreshRate = optVal("sPeak"),
                    sysUserRefreshRate = optVal("sUser"),
                    globalMinRefreshRate = optVal("gMin"),
                    globalPeakRefreshRate = optVal("gPeak"),
                    secMiuiRefreshRate = optVal("secMiui")
                )
            }.getOrNull()
        }
    }
}

@Immutable
data class SystemRefreshLockState(
    val isLocked: Boolean = false,
    val targetHz: Int = 120,
    val hasWriteSecureSettings: Boolean = false,
    val hasWriteSettings: Boolean = false,
    val shizukuInstalled: Boolean = false,
    val currentMinHz: Int? = null,
    val currentPeakHz: Int? = null,
    val currentUserHz: Int? = null,
    val capability: RefreshLockCapability = RefreshLockCapability.UNLOCKED,
    val statusDetail: String = "Standby — OS manages refresh rate",
    val adbGrantCommand: String = ""
)

data class GameRefreshStep(
    val id: String,
    val title: String,
    val detail: String
)

data class GameRefreshPlaybook(
    val packageName: String,
    val gameTitle: String,
    val loadingScreenNote: String,
    val recommendedInGamePreset: String,
    val steps: List<GameRefreshStep>
)

class RefreshRateGuardEngine(private val context: Context) {

    fun buildAdbGrantCommand(): String =
        "adb shell pm grant ${context.packageName} ${Manifest.permission.WRITE_SECURE_SETTINGS}"

    fun hasWriteSecureSettings(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.WRITE_SECURE_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun isShizukuInstalled(): Boolean = runCatching {
        context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
        true
    }.getOrDefault(false)

    fun copyAdbCommandToClipboard(): Boolean = runCatching {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        cm.setPrimaryClip(ClipData.newPlainText("Turbo X 120Hz ADB Command", buildAdbGrantCommand()))
        true
    }.getOrDefault(false)

    fun openShizukuApp(): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: return false
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openXiaomiHighRefreshOrDisplaySettings(): Boolean {
        val candidates = listOf(
            Intent().apply {
                setClassName("com.android.settings", "com.android.settings.display.ScreenResolutionActivity")
            },
            Intent().apply {
                setClassName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity")
            },
            Intent("miui.intent.action.POWER_HIDE_MODE_APP_LIST"),
            Intent(Settings.ACTION_DISPLAY_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val resolved = runCatching { context.packageManager.resolveActivity(intent, 0) != null }.getOrDefault(false)
            if (resolved && runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return runCatching {
            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    fun openAppBatteryUnrestrictedSettings(packageName: String?): Boolean {
        val pkg = packageName?.takeIf { it.isNotBlank() } ?: context.packageName
        val appDetails = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(appDetails)
            true
        }.getOrDefault(false)
    }

    fun inspectSystemRefreshState(
        lockEnabled: Boolean,
        targetHz: Int
    ): SystemRefreshLockState {
        val hasSecure = hasWriteSecureSettings()
        val hasSysWrite = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)
        val shizuku = isShizukuInstalled()
        val cr = context.contentResolver

        val sysMin = readSettingIntOrFloat(cr, SettingTable.SYSTEM, "min_refresh_rate")
        val sysPeak = readSettingIntOrFloat(cr, SettingTable.SYSTEM, "peak_refresh_rate")
        val sysUser = readSettingIntOrFloat(cr, SettingTable.SYSTEM, "user_refresh_rate")
        val globMin = readSettingIntOrFloat(cr, SettingTable.GLOBAL, "min_refresh_rate")
        val globPeak = readSettingIntOrFloat(cr, SettingTable.GLOBAL, "peak_refresh_rate")

        val resolvedMin = sysMin ?: globMin
        val resolvedPeak = sysPeak ?: globPeak

        val capability = when {
            lockEnabled && hasSecure -> RefreshLockCapability.LOCKED_SECURE
            lockEnabled && hasSysWrite -> RefreshLockCapability.PARTIAL_SYSTEM_WRITE
            !hasSecure && !hasSysWrite -> RefreshLockCapability.NEEDS_ADB_PERMISSION
            !hasSecure && lockEnabled -> RefreshLockCapability.NEEDS_ADB_PERMISSION
            else -> RefreshLockCapability.UNLOCKED
        }

        val detail = when (capability) {
            RefreshLockCapability.LOCKED_SECURE ->
                "System Lock active at ${targetHz}Hz (min=${resolvedMin ?: targetHz}Hz, peak=${resolvedPeak ?: targetHz}Hz, miui=${sysUser ?: targetHz}Hz)"
            RefreshLockCapability.PARTIAL_SYSTEM_WRITE ->
                "System Write active (${targetHz}Hz); grant ADB WRITE_SECURE_SETTINGS to lock HyperOS PowerKeeper too"
            RefreshLockCapability.NEEDS_ADB_PERMISSION ->
                "Grant 1-time ADB or Shizuku permission so Turbo X can lock min/peak/user_refresh_rate across games"
            RefreshLockCapability.UNLOCKED ->
                if (hasSecure) "ADB Secure Permission READY — Toggle ON to lock ${targetHz}Hz in games"
                else "OS default refresh curve (Home 120Hz / Games may drop to 60Hz)"
        }

        return SystemRefreshLockState(
            isLocked = lockEnabled && (hasSecure || hasSysWrite),
            targetHz = targetHz,
            hasWriteSecureSettings = hasSecure,
            hasWriteSettings = hasSysWrite,
            shizukuInstalled = shizuku,
            currentMinHz = resolvedMin,
            currentPeakHz = resolvedPeak,
            currentUserHz = sysUser,
            capability = capability,
            statusDetail = detail,
            adbGrantCommand = buildAdbGrantCommand()
        )
    }

    fun captureCurrentSnapshot(): SystemRefreshSnapshot {
        val cr = context.contentResolver
        return SystemRefreshSnapshot(
            sysMinRefreshRate = runCatching { Settings.System.getString(cr, "min_refresh_rate") }.getOrNull(),
            sysPeakRefreshRate = runCatching { Settings.System.getString(cr, "peak_refresh_rate") }.getOrNull(),
            sysUserRefreshRate = runCatching { Settings.System.getString(cr, "user_refresh_rate") }.getOrNull(),
            globalMinRefreshRate = runCatching { Settings.Global.getString(cr, "min_refresh_rate") }.getOrNull(),
            globalPeakRefreshRate = runCatching { Settings.Global.getString(cr, "peak_refresh_rate") }.getOrNull(),
            secMiuiRefreshRate = runCatching { Settings.Secure.getString(cr, "miui_refresh_rate") }.getOrNull()
        )
    }

    /**
     * Applies min/peak/user_refresh_rate to prevent HyperOS/MIUI PowerKeeper & LTPO
     * from dropping foreground apps/games from 120Hz down to 60Hz.
     * Captures a pre-lock snapshot on first lock so exit always restores the original values.
     */
    fun applySystemRefreshLock(
        requestedHz: Int,
        supportedRates: List<Int>,
        existingSnapshotJson: String
    ): Pair<String, SystemRefreshLockState> {
        val targetHz = resolveSupportedRefreshTarget(requestedHz, supportedRates)
        val hasSecure = hasWriteSecureSettings()
        val hasSysWrite = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)

        val snapshotJson = existingSnapshotJson.ifBlank {
            captureCurrentSnapshot().encode()
        }

        if (!hasSecure && !hasSysWrite) {
            return snapshotJson to inspectSystemRefreshState(lockEnabled = false, targetHz = targetHz)
        }

        val cr = context.contentResolver
        var anyWriteSucceeded = false

        if (hasSysWrite || hasSecure) {
            anyWriteSucceeded = runCatching {
                Settings.System.putFloat(cr, "peak_refresh_rate", targetHz.toFloat())
            }.getOrDefault(false) || anyWriteSucceeded
            anyWriteSucceeded = runCatching {
                Settings.System.putFloat(cr, "min_refresh_rate", targetHz.toFloat())
            }.getOrDefault(false) || anyWriteSucceeded
            anyWriteSucceeded = runCatching {
                Settings.System.putInt(cr, "user_refresh_rate", targetHz)
            }.getOrDefault(false) || anyWriteSucceeded
        }

        if (hasSecure) {
            anyWriteSucceeded = runCatching {
                Settings.Global.putFloat(cr, "min_refresh_rate", targetHz.toFloat())
            }.getOrDefault(false) || anyWriteSucceeded
            anyWriteSucceeded = runCatching {
                Settings.Global.putFloat(cr, "peak_refresh_rate", targetHz.toFloat())
            }.getOrDefault(false) || anyWriteSucceeded
            anyWriteSucceeded = runCatching {
                Settings.Secure.putInt(cr, "miui_refresh_rate", targetHz)
            }.getOrDefault(false) || anyWriteSucceeded
        }

        val state = inspectSystemRefreshState(lockEnabled = anyWriteSucceeded, targetHz = targetHz)
        return snapshotJson to state
    }

    fun restoreSystemRefreshLock(snapshotJson: String): SystemRefreshLockState {
        val snap = SystemRefreshSnapshot.decode(snapshotJson)
        val hasSecure = hasWriteSecureSettings()
        val hasSysWrite = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)
        val cr = context.contentResolver

        if (snap != null && (hasSecure || hasSysWrite)) {
            restoreSystemKey(cr, "min_refresh_rate", snap.sysMinRefreshRate)
            restoreSystemKey(cr, "peak_refresh_rate", snap.sysPeakRefreshRate)
            restoreSystemKey(cr, "user_refresh_rate", snap.sysUserRefreshRate)
            if (hasSecure) {
                restoreGlobalKey(cr, "min_refresh_rate", snap.globalMinRefreshRate)
                restoreGlobalKey(cr, "peak_refresh_rate", snap.globalPeakRefreshRate)
                restoreSecureKey(cr, "miui_refresh_rate", snap.secMiuiRefreshRate)
            }
        }
        return inspectSystemRefreshState(lockEnabled = false, targetHz = 120)
    }

    private fun restoreSystemKey(cr: android.content.ContentResolver, key: String, value: String?) {
        runCatching {
            if (value == null) {
                val deleted = runCatching { cr.delete(Settings.System.getUriFor(key), null, null) }.getOrDefault(0)
                if (deleted == 0) Settings.System.putString(cr, key, null)
            } else {
                Settings.System.putString(cr, key, value)
            }
        }
    }

    private fun restoreGlobalKey(cr: android.content.ContentResolver, key: String, value: String?) {
        runCatching {
            if (value == null) {
                val deleted = runCatching { cr.delete(Settings.Global.getUriFor(key), null, null) }.getOrDefault(0)
                if (deleted == 0) Settings.Global.putString(cr, key, null)
            } else {
                Settings.Global.putString(cr, key, value)
            }
        }
    }

    private fun restoreSecureKey(cr: android.content.ContentResolver, key: String, value: String?) {
        runCatching {
            if (value == null) {
                val deleted = runCatching { cr.delete(Settings.Secure.getUriFor(key), null, null) }.getOrDefault(0)
                if (deleted == 0) Settings.Secure.putString(cr, key, null)
            } else {
                Settings.Secure.putString(cr, key, value)
            }
        }
    }

    private enum class SettingTable { SYSTEM, GLOBAL }

    private fun readSettingIntOrFloat(
        cr: android.content.ContentResolver,
        table: SettingTable,
        key: String
    ): Int? = runCatching {
        val raw = when (table) {
            SettingTable.SYSTEM -> Settings.System.getString(cr, key)
            SettingTable.GLOBAL -> Settings.Global.getString(cr, key)
        } ?: return null
        raw.toFloatOrNull()?.toInt()?.takeIf { it > 0 }
    }.getOrNull()

    companion object {
        fun resolveSupportedRefreshTarget(requestedHz: Int, supportedRates: List<Int>): Int {
            val clean = supportedRates.filter { it >= 60 }.sorted()
            if (clean.isEmpty()) return requestedHz.coerceIn(60, 144)
            return clean.minByOrNull { abs(it - requestedHz) } ?: clean.last()
        }

        fun getPlaybookForGame(packageName: String?, appLabel: String? = null): GameRefreshPlaybook {
            val pkg = packageName?.trim().orEmpty()
            val label = appLabel?.takeIf { it.isNotBlank() } ?: pkg.ifBlank { "Selected Game" }
            return when {
                pkg == "com.mobile.legends" || pkg.startsWith("com.mobile.legends") -> GameRefreshPlaybook(
                    packageName = pkg,
                    gameTitle = "Mobile Legends: Bang Bang",
                    loadingScreenNote = "MLBB hard-caps the loading & intro screens at 60 FPS; 90/120Hz activates inside Lobby & Match once Ultra Refresh Rate is enabled.",
                    recommendedInGamePreset = "Refresh Rate: Ultra • Graphics: High",
                    steps = listOf(
                        GameRefreshStep("mlbb_refresh", "In-Game Refresh Rate -> Ultra", "Settings -> Basic -> Refresh Rate -> Ultra (or Super if 90Hz)."),
                        GameRefreshStep("mlbb_gfx", "Disable Outline / HD Mode if throttling", "Lower Shadow/Outline if battery > 40°C causes 60Hz fallback."),
                        GameRefreshStep("mlbb_miui", "Xiaomi Game Turbo -> Custom 120Hz", "Open HyperOS Game Turbo -> MLBB -> Custom FPS = 120 & Performance mode."),
                        GameRefreshStep("mlbb_battery", "Set MLBB Battery to No Restrictions", "App Info -> Battery Saver -> No restrictions so PowerKeeper won't clamp 60Hz.")
                    )
                )
                pkg in setOf("com.tencent.ig", "com.pubg.imobile", "com.pubg.krmobile", "com.rekoo.pubgm", "com.vng.pubgmobile") -> GameRefreshPlaybook(
                    packageName = pkg,
                    gameTitle = "PUBG Mobile / BGMI",
                    loadingScreenNote = "Lobby defaults to 60 FPS on many ROMs; Smooth graphics is required to unlock 90/120 FPS in Combat.",
                    recommendedInGamePreset = "Graphics: Smooth • Frame Rate: Ultra Extreme (120fps)",
                    steps = listOf(
                        GameRefreshStep("pubg_gfx", "Graphics -> Smooth", "Higher presets (HDR/Ultra HD) lock out 90/120 FPS on most SoCs."),
                        GameRefreshStep("pubg_fps", "Frame Rate -> Ultra Extreme / 90fps", "Apply in BOTH Combat & Lobby tabs in Graphics & Audio."),
                        GameRefreshStep("pubg_aa", "Turn OFF Auto-Adjust Graphics", "Prevents PUBG engine from silently stepping down to 60 FPS mid-fight."),
                        GameRefreshStep("pubg_power", "Xiaomi Display -> Allow 120Hz for PUBG", "Display -> Refresh Rate -> Apps using high refresh rate -> Enable.")
                    )
                )
                pkg in setOf("com.activision.callofduty.shooter", "com.garena.game.codm", "com.tencent.tmgp.cod") -> GameRefreshPlaybook(
                    packageName = pkg,
                    gameTitle = "Call of Duty: Mobile",
                    loadingScreenNote = "CoDM supports Ultra (90/120fps) in Multiplayer, while menus & some BR modes stay at 60fps.",
                    recommendedInGamePreset = "Graphics: Low/Medium • Frame Rate: Ultra",
                    steps = listOf(
                        GameRefreshStep("codm_fps", "Audio & Graphics -> Frame Rate: Ultra", "Select Ultra for 90/120 FPS in Multiplayer (Max is capped at 60fps)."),
                        GameRefreshStep("codm_preload", "Run Shader Preload after updates", "Audio & Graphics -> Start Shader Preload to avoid 60Hz frame drops."),
                        GameRefreshStep("codm_battery", "Disable OS Battery Saver & Adaptive Hz", "Turn ON Turbo X 120Hz Lock or allow high refresh in Display settings.")
                    )
                )
                pkg in setOf("com.dts.freefireth", "com.dts.freefiremax") -> GameRefreshPlaybook(
                    packageName = pkg,
                    gameTitle = "Free Fire / MAX",
                    loadingScreenNote = "Normal FPS mode caps at 30/60Hz; High FPS + HyperOS whitelist unlocks smooth 90/120Hz pacing.",
                    recommendedInGamePreset = "Display: Standard/Ultra • High FPS: High",
                    steps = listOf(
                        GameRefreshStep("ff_fps", "Settings -> Display -> High FPS: High", "Must be switched from Normal to High inside Free Fire settings."),
                        GameRefreshStep("ff_power", "Allow 120Hz & No Battery Restrictions", "Disable HyperOS Battery Saver per-app limit for Free Fire.")
                    )
                )
                pkg.contains("genshin", ignoreCase = true) || pkg.contains("wuthering", ignoreCase = true) || pkg.contains("honkai", ignoreCase = true) -> GameRefreshPlaybook(
                    packageName = pkg,
                    gameTitle = label,
                    loadingScreenNote = "Open-world RPG Android builds typically cap engine FPS at 60 FPS unless 120fps option appears in Graphics.",
                    recommendedInGamePreset = "FPS: 60 (or 120 if shown) • Render Res: Medium",
                    steps = listOf(
                        GameRefreshStep("rpg_fps", "Graphics -> Set FPS to Max (60/120)", "Verify FPS isn't left at default 30 FPS."),
                        GameRefreshStep("rpg_heat", "Enable ADPF Clock Guard & Cool Prep", "Thermal >= 41°C drops panel refresh to 60Hz automatically.")
                    )
                )
                else -> GameRefreshPlaybook(
                    packageName = pkg.ifBlank { "default_game" },
                    gameTitle = label,
                    loadingScreenNote = "Some apps & game loading screens request 60Hz from Android SurfaceFlinger or get throttled by HyperOS PowerKeeper.",
                    recommendedInGamePreset = "In-Game FPS: Max / 120Hz + Display High Refresh ON",
                    steps = listOf(
                        GameRefreshStep("gen_ingame", "Enable Max / 120Hz inside App Settings", "Check Graphics/Display menu inside $label for 90/120 FPS toggle."),
                        GameRefreshStep("gen_whitelist", "Xiaomi High Refresh Whitelist -> ON", "Settings -> Display -> Refresh Rate -> Apps using high refresh rate."),
                        GameRefreshStep("gen_battery", "App Battery Saver -> No Restrictions", "Prevents MIUI PowerKeeper from forcing 60Hz after opening the app."),
                        GameRefreshStep("gen_adblock", "Turn ON System 120Hz Lock (ADB/Shizuku)", "Forces min_refresh_rate=120Hz system-wide while this game is active.")
                    )
                )
            }
        }

        fun decodeChecklistState(jsonRaw: String): Map<String, Set<String>> {
            if (jsonRaw.isBlank()) return emptyMap()
            return runCatching {
                val obj = JSONObject(jsonRaw)
                buildMap {
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val pkg = keys.next()
                        val arr = obj.optJSONArray(pkg) ?: continue
                        val set = buildSet {
                            for (i in 0 until arr.length()) {
                                val stepId = arr.optString(i)
                                if (stepId.isNotBlank()) add(stepId)
                            }
                        }
                        if (set.isNotEmpty()) put(pkg, set)
                    }
                }
            }.getOrDefault(emptyMap())
        }

        fun toggleChecklistStep(
            jsonRaw: String,
            packageName: String,
            stepId: String
        ): String {
            val map = decodeChecklistState(jsonRaw).toMutableMap()
            val current = map[packageName]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(stepId)) {
                current.remove(stepId)
            }
            if (current.isEmpty()) map.remove(packageName) else map[packageName] = current
            return JSONObject().apply {
                map.forEach { (pkg, set) ->
                    put(pkg, JSONArray(set.toList()))
                }
            }.toString()
        }
    }
}
