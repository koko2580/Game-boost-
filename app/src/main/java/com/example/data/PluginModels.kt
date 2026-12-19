package com.example.data

import android.util.Base64
import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

enum class TurboPluginId(val id: String) {
    AIM_RETICLE("aim_reticle"),
    MOBA_TIMERS("moba_timers"),
    FOOTSTEPS_AUDIO("footsteps_audio"),
    EDGE_SHIELD("edge_shield"),
    THERMAL_GUARD("thermal_guard"),
    AFK_SAVER("afk_saver"),
    DEEP_RAM_SWEEPER("deep_ram_sweeper"),
    DEEP_CACHE_CLEANER("deep_cache_cleaner"),
    AUTO_PREGAME_FLUSH("auto_pregame_flush"),
    PING_BANDWIDTH_CLEANER("ping_bandwidth_cleaner"),
    THERMAL_BG_FLUSH("thermal_bg_flush");

    fun isDeepBooster(): Boolean = when (this) {
        DEEP_RAM_SWEEPER,
        DEEP_CACHE_CLEANER,
        AUTO_PREGAME_FLUSH,
        PING_BANDWIDTH_CLEANER,
        THERMAL_BG_FLUSH -> true
        else -> false
    }

    companion object {
        val DEFAULT_ENABLED_IDS: Set<String> = setOf(
            THERMAL_GUARD.id,
            MOBA_TIMERS.id,
            DEEP_RAM_SWEEPER.id,
            DEEP_CACHE_CLEANER.id
        )

        val DEEP_BOOSTER_IDS: Set<String> = entries
            .filter { it.isDeepBooster() }
            .map { it.id }
            .toSet()
    }
}

@Immutable
data class TurboPluginSpec(
    val pluginId: TurboPluginId,
    val title: TutorialBilingualText,
    val description: TutorialBilingualText,
    val badge: TutorialBilingualText,
    val accentHex: Long,
    val isDeepBooster: Boolean = pluginId.isDeepBooster()
) {
    val id: String get() = pluginId.id
}

@Immutable
data class PluginQuickPack(
    val id: String,
    val title: TutorialBilingualText,
    val subtitle: TutorialBilingualText,
    val pluginIds: Set<String>,
    val accentHex: Long
)

@Immutable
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
            pluginId = TurboPluginId.DEEP_RAM_SWEEPER,
            title = TutorialBilingualText(
                my = "RAM & App လေးတာ ရှင်းလင်းစက်",
                en = "Deep RAM & Heavy-App Sweeper"
            ),
            description = TutorialBilingualText(
                my = "နောက်ကွယ်မှာ RAM စားနေတဲ့ App တွေကို ရှင်းထုတ်ပြီး လေးနေတဲ့ App တွေကို တစ်ချက်တည်း စစ်ပေးမည်",
                en = "Trims background RAM hogs and lets you force-stop heavy apps in 1 tap"
            ),
            badge = TutorialBilingualText("DEEP", "DEEP"),
            accentHex = 0xFF00E5FFL
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.DEEP_CACHE_CLEANER,
            title = TutorialBilingualText(
                my = "ဖုန်း Cache & Storage ရှင်းလင်းစက်",
                en = "Deep Cache & Storage Cleaner"
            ),
            description = TutorialBilingualText(
                my = "အမှိုက် Cache ဖိုင်တွေကို ရှင်းပေးပြီး Android System Storage Cleaner ကိုပါ တိုက်ရိုက်ဖွင့်ပေးမည်",
                en = "Purges temp & shader caches and opens Android Storage Manager for deep cleanup"
            ),
            badge = TutorialBilingualText("CLEAN", "CLEAN"),
            accentHex = 0xFF00E676L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.AUTO_PREGAME_FLUSH,
            title = TutorialBilingualText(
                my = "ဂိမ်းမဝင်ခင် Auto Deep Boost",
                en = "Auto Pre-Game Deep Flush"
            ),
            description = TutorialBilingualText(
                my = "Play နှိပ်တိုင်း RAM, Cache နဲ့ Shader တွေကို အလိုအလျောက် ရှင်းပြီးမှ ဂိမ်းဖွင့်ပေးမည်",
                en = "Automatically flushes RAM, clears caches & warms shaders every time you launch a game"
            ),
            badge = TutorialBilingualText("AUTO", "AUTO"),
            accentHex = 0xFFFFB300L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.PING_BANDWIDTH_CLEANER,
            title = TutorialBilingualText(
                my = "Ping & နောက်ကွယ်အင်တာနက် ထိန်းစက်",
                en = "Background Data & Ping Cleaner"
            ),
            description = TutorialBilingualText(
                my = "Wi-Fi Low-Latency Lock ဖွင့်ပေးပြီး နောက်ကွယ်မှာ အင်တာနက်ဆွဲသုံးနေတဲ့ App တွေကို စစ်ပေးမည်",
                en = "Locks Wi-Fi Low-Latency mode & scans background apps stealing bandwidth"
            ),
            badge = TutorialBilingualText("PING", "PING"),
            accentHex = 0xFF38BDF8L
        ),
        TurboPluginSpec(
            pluginId = TurboPluginId.THERMAL_BG_FLUSH,
            title = TutorialBilingualText(
                my = "ဖုန်းပူလာရင် Auto ဝန်လျှော့ရှင်းစက်",
                en = "Thermal Background Load Flush"
            ),
            description = TutorialBilingualText(
                my = "ဖုန်းအပူချိန် 40.5°C ကျော်လာတာနဲ့ နောက်ကွယ်ဝန်တွေကို အလိုအလျောက် ရှင်းချပေးမည်",
                en = "Auto-flushes background apps & caches whenever battery heat crosses 40.5°C"
            ),
            badge = TutorialBilingualText("HEAT", "HEAT"),
            accentHex = 0xFFFF5252L
        ),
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
            id = "pack_deep_boost",
            title = TutorialBilingualText("ဖုန်းတစ်ခုလုံး ရှင်း+Boost", "Deep Phone Clean Pack"),
            subtitle = TutorialBilingualText("RAM • Cache • Ping • Heat", "RAM • Cache • Ping • Heat"),
            pluginIds = setOf(
                TurboPluginId.DEEP_RAM_SWEEPER.id,
                TurboPluginId.DEEP_CACHE_CLEANER.id,
                TurboPluginId.AUTO_PREGAME_FLUSH.id,
                TurboPluginId.PING_BANDWIDTH_CLEANER.id,
                TurboPluginId.THERMAL_BG_FLUSH.id,
                TurboPluginId.THERMAL_GUARD.id
            ),
            accentHex = 0xFF00E676L
        ),
        PluginQuickPack(
            id = "pack_fps",
            title = TutorialBilingualText("FPS / Shooter Pack", "FPS / Shooter Pack"),
            subtitle = TutorialBilingualText("PUBG • CODM • Free Fire", "PUBG • CODM • Free Fire"),
            pluginIds = setOf(
                TurboPluginId.DEEP_RAM_SWEEPER.id,
                TurboPluginId.AUTO_PREGAME_FLUSH.id,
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
                TurboPluginId.DEEP_RAM_SWEEPER.id,
                TurboPluginId.PING_BANDWIDTH_CLEANER.id,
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
                TurboPluginId.THERMAL_BG_FLUSH.id,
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
                gamePanelStyle = obj.optString("panel").takeIf { it.isNotEmpty() }?.let { raw ->
                    when (raw) {
                        "X_MODE_DOCK",
                        "ROG_1_2_NEW",
                        "UPDATE_1_1_DOCK",
                        "TURBO_X_1_1",
                        "ROG_STYLE",
                        "XIAOMI_STYLE",
                        "REDMAGIC_STYLE",
                        "GAMESPACE_COCKPIT" -> GamePanelStyle.TURBO_X_GAME_GENIE_1_0
                        else -> enumOrNull<GamePanelStyle>(raw)
                    }
                },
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
