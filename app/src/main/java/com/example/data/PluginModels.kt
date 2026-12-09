package com.example.data

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject

enum class TurboPluginId(val id: String) {
    AIM_RETICLE("aim_reticle"),
    MOBA_TIMERS("moba_timers"),
    FOOTSTEPS_AUDIO("footsteps_audio"),
    EDGE_SHIELD("edge_shield"),
    THERMAL_GUARD("thermal_guard"),
    AFK_SAVER("afk_saver");

    companion object {
        val DEFAULT_ENABLED_IDS: Set<String> = setOf(
            THERMAL_GUARD.id,
            MOBA_TIMERS.id
        )
    }
}

data class TurboPluginSpec(
    val pluginId: TurboPluginId,
    val title: TutorialBilingualText,
    val description: TutorialBilingualText,
    val badge: TutorialBilingualText,
    val accentHex: Long
) {
    val id: String get() = pluginId.id
}

data class PluginQuickPack(
    val id: String,
    val title: TutorialBilingualText,
    val subtitle: TutorialBilingualText,
    val pluginIds: Set<String>,
    val accentHex: Long
)

data class ImportedPluginSetup(
    val enabledPlugins: Set<String>,
    val cpuMode: CpuMode?,
    val gamePanelStyle: GamePanelStyle?,
    val crosshairStyle: CrosshairStyle?,
    val eqPreset: EqPreset?,
    val edgeMistouchGuard: Boolean?,
    val frameDropProtectionEnabled: Boolean?
)

object PluginCatalog {

    val plugins: List<TurboPluginSpec> = listOf(
        TurboPluginSpec(
            pluginId = TurboPluginId.AIM_RETICLE,
            title = TutorialBilingualText(
                my = "Aim Crosshair အကူ",
                en = "Aim Crosshair Pack"
            ),
            description = TutorialBilingualText(
                my = "သေနတ်ပစ်ဂိမ်းတွေမှာ Aim ချိန်ပိုတိကျစေဖို့ မျက်နှာပြင်အလယ် Reticle ထည့်ပေးမည်",
                en = "Adds a clean center aiming dot & reticle for shooter games"
            ),
            badge = TutorialBilingualText("FPS", "FPS"),
            accentHex = 0xFFFF2438L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.MOBA_TIMERS,
            title = TutorialBilingualText(
                my = "Boss & Buff အချိန်မှတ်",
                en = "Boss & Buff Timers"
            ),
            description = TutorialBilingualText(
                my = "Lord, Turtle, Buff, Airdrop တွေအတွက် 1-Tap Countdown ခလုတ် Overlay ထဲထည့်ပေးမည်",
                en = "Adds 1-tap countdown timers (1:30 / 2:00 / 3:00) inside the Overlay"
            ),
            badge = TutorialBilingualText("MOBA", "MOBA"),
            accentHex = 0xFF00E5FFL
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.FOOTSTEPS_AUDIO,
            title = TutorialBilingualText(
                my = "ခြေသံပိုကြား Audio Boost",
                en = "Footsteps Audio Boost"
            ),
            description = TutorialBilingualText(
                my = "ရန်သူခြေသံကို ပိုရှင်းစေပြီး ပေါက်ကွဲသံကျယ်လွန်းတာကို ထိန်းညှိပေးမည်",
                en = "Boosts footsteps clarity and softens loud explosion peaks"
            ),
            badge = TutorialBilingualText("AUDIO", "AUDIO"),
            accentHex = 0xFFFFB300L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.EDGE_SHIELD,
            title = TutorialBilingualText(
                my = "ဘေးစွန်းမှားမနှိပ် Shield",
                en = "Mistouch Edge Shield"
            ),
            description = TutorialBilingualText(
                my = "ဂိမ်းကစားနေစဉ် ဘေးစွန်းမှားပွတ်ပြီး ဂိမ်းထွက်သွားခြင်းမှ ကာကွယ်ပေးမည်",
                en = "Blocks accidental side-edge back swipes while fighting"
            ),
            badge = TutorialBilingualText("TOUCH", "TOUCH"),
            accentHex = 0xFF00E676L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.THERMAL_GUARD,
            title = TutorialBilingualText(
                my = "အပူလျှော့ & FPS ထိန်း",
                en = "Cool-Down & FPS Guard"
            ),
            description = TutorialBilingualText(
                my = "ဖုန်းပူလာချိန် Frame ကျမှုမဖြစ်အောင် အလိုအလျောက် သတိပေးထိန်းညှိပေးမည်",
                en = "Watches device heat and stabilizes FPS before drops happen"
            ),
            badge = TutorialBilingualText("COOL", "COOL"),
            accentHex = 0xFF38BDF8L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.AFK_SAVER,
            title = TutorialBilingualText(
                my = "Auto-Farm မျက်နှာပြင်ပိတ် Save",
                en = "AFK Screen-Off Saver"
            ),
            description = TutorialBilingualText(
                my = "Auto-Farm ထားချိန် မျက်နှာပြင်ကို အမည်းပိတ်ချပြီး ဘက်ထရီအသက်သာဆုံး Run ပေးမည်",
                en = "Dims screen to pure black with slide-unlock for overnight Auto-Farm"
            ),
            badge = TutorialBilingualText("SAVE", "SAVE"),
            accentHex = 0xFF00E676L
        )
    )

    val quickPacks: List<PluginQuickPack> = listOf(
        PluginQuickPack(
            id = "pack_fps",
            title = TutorialBilingualText("FPS / Shooter Pack", "FPS / Shooter Pack"),
            subtitle = TutorialBilingualText("PUBG • CODM • Free Fire", "PUBG • CODM • Free Fire"),
            pluginIds = setOf(
                TurboPluginId.AIM_RETICLE.id,
                TurboPluginId.FOOTSTEPS_AUDIO.id,
                TurboPluginId.EDGE_SHIELD.id,
                TurboPluginId.THERMAL_GUARD.id
            ),
            accentHex = 0xFFFF2438L
        ),
        PluginQuickPack(
            id = "pack_moba",
            title = TutorialBilingualText("MOBA / Ranked Pack", "MOBA / Ranked Pack"),
            subtitle = TutorialBilingualText("MLBB • Wild Rift • AOV", "MLBB • Wild Rift • AOV"),
            pluginIds = setOf(
                TurboPluginId.MOBA_TIMERS.id,
                TurboPluginId.EDGE_SHIELD.id,
                TurboPluginId.THERMAL_GUARD.id
            ),
            accentHex = 0xFF00E5FFL
        ),
        PluginQuickPack(
            id = "pack_afk",
            title = TutorialBilingualText("Auto-Farm / Chill Pack", "Auto-Farm / Chill Pack"),
            subtitle = TutorialBilingualText("RPG • Idle • Battery Save", "RPG • Idle • Battery Save"),
            pluginIds = setOf(
                TurboPluginId.AFK_SAVER.id,
                TurboPluginId.THERMAL_GUARD.id
            ),
            accentHex = 0xFF00E676L
        )
    )
}

object PluginShareCodec {
    private const val PREFIX = "TURBOX1:"

    fun exportSetup(settings: GameTurboSettings): String {
        val json = JSONObject().apply {
            put("v", 1)
            put("plugins", JSONArray(settings.enabledPluginIds.sorted()))
            put("cpu", settings.cpuMode.name)
            put("panel", settings.gamePanelStyle.name)
            put("crosshair", settings.crosshairStyle.name)
            put("eq", settings.eqPreset.name)
            put("shield", settings.edgeMistouchGuard)
            put("guard", settings.frameDropProtectionEnabled)
        }
        val encoded = Base64.encodeToString(
            json.toString().toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        return "$PREFIX$encoded"
    }

    fun importSetup(rawInput: String): ImportedPluginSetup? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        val jsonStr = if (trimmed.startsWith(PREFIX)) {
            val payload = trimmed.removePrefix(PREFIX).trim()
            runCatching {
                String(Base64.decode(payload, Base64.DEFAULT), Charsets.UTF_8)
            }.getOrNull() ?: return null
        } else if (trimmed.startsWith("{")) {
            trimmed
        } else {
            return null
        }

        return runCatching {
            val obj = JSONObject(jsonStr)
            val validIds = TurboPluginId.entries.map { it.id }.toSet()
            val arr = obj.optJSONArray("plugins") ?: JSONArray()
            val plugins = buildSet {
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i)
                    if (id in validIds) add(id)
                }
            }
            ImportedPluginSetup(
                enabledPlugins = plugins,
                cpuMode = obj.optString("cpu").takeIf { it.isNotEmpty() }?.let { enumOrNull<CpuMode>(it) },
                gamePanelStyle = obj.optString("panel").takeIf { it.isNotEmpty() }?.let { enumOrNull<GamePanelStyle>(it) },
                crosshairStyle = obj.optString("crosshair").takeIf { it.isNotEmpty() }?.let { enumOrNull<CrosshairStyle>(it) },
                eqPreset = obj.optString("eq").takeIf { it.isNotEmpty() }?.let { enumOrNull<EqPreset>(it) },
                edgeMistouchGuard = if (obj.has("shield")) obj.optBoolean("shield") else null,
                frameDropProtectionEnabled = if (obj.has("guard")) obj.optBoolean("guard") else null
            )
        }.getOrNull()
    }

    private inline fun <reified T : Enum<T>> enumOrNull(name: String): T? =
        runCatching { enumValueOf<T>(name) }.getOrNull()
}
