package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.security.AppSecurityGuard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "game_turbo_prefs")

class GameTurboPreferencesRepository(private val context: Context) {

    val securityGuard = AppSecurityGuard(context)

    @Volatile
    var lastVaultTamperDetected: Boolean = false
        private set

    private object Keys {
        val AUTO_DND = booleanPreferencesKey("auto_dnd_on_enter")
        val MUTE_NOTIF = booleanPreferencesKey("mute_notifications_in_game")
        val PREVENT_MEMORY_LEAKS = booleanPreferencesKey("prevent_memory_leaks")
        val DISABLE_THREE_FINGER = booleanPreferencesKey("disable_three_finger_screenshot")
        val CPU_UNIT_FORMAT = stringPreferencesKey("cpu_unit_format")
        val CPU_MODE = stringPreferencesKey("cpu_mode")

        val FPS_GAME_TARGET = intPreferencesKey("fps_game_target")
        val FRAME_RATE_TARGET = intPreferencesKey("frame_rate_target")
        val SLIDING_FRICTION_INDEX = intPreferencesKey("sliding_friction_index")
        val SCROLLING_SENSITIVITY = intPreferencesKey("scrolling_sensitivity")
        val ENHANCE_TOUCH = booleanPreferencesKey("enhance_touch")
        val REDUCE_TOUCH_LATENCY = booleanPreferencesKey("reduce_touch_latency")
        val INCREASE_CPU = booleanPreferencesKey("increase_cpu")
        val INCREASE_GPU = booleanPreferencesKey("increase_gpu")
        val FORCE_OPENGL = booleanPreferencesKey("force_opengl")
        val ENABLE_VULKAN = booleanPreferencesKey("enable_vulkan")
        val HIGH_PERF_FPS = booleanPreferencesKey("high_perf_fps")
        val OPTIMIZE_FRAME_PACING = booleanPreferencesKey("optimize_frame_pacing")
        val ENABLE_ADPF_HINTS = booleanPreferencesKey("enable_adpf_hints")
        val DISABLE_POWER_SAVING = booleanPreferencesKey("disable_power_saving_in_game")
        val SMART_BG_CONTROL = booleanPreferencesKey("smart_background_control")
        val DISPLAY_RES_OPT = booleanPreferencesKey("display_resolution_opt")
        val PREFERRED_DISPLAY_MODE_ID = intPreferencesKey("preferred_display_mode_id")
        val SUSTAINED_PERF_MODE = booleanPreferencesKey("sustained_performance_mode")
        val AUTO_PERF_OPT = booleanPreferencesKey("auto_performance_optimization")

        val BG_LIMIT_INDEX = intPreferencesKey("bg_limit_index")
        val CACHE_LIMIT_INDEX = intPreferencesKey("cache_limit_index")

        val WALLPAPER_THEME = stringPreferencesKey("wallpaper_theme")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val CONTROL_PANEL_LAYOUT = stringPreferencesKey("control_panel_layout")
        val GAME_PANEL_STYLE = stringPreferencesKey("game_panel_style")
        val FLOATING_PILL_STYLE = stringPreferencesKey("floating_pill_style")
        val RADIAL_OVERLAY_WHEEL = booleanPreferencesKey("radial_overlay_wheel")
        val GYRO_PARALLAX_ENABLED = booleanPreferencesKey("gyro_parallax_enabled")

        val NOTIF_MUTE_MODE = booleanPreferencesKey("notification_mute_mode")
        val DND_MODE = booleanPreferencesKey("dnd_mode")
        val LOCK_BRIGHTNESS = booleanPreferencesKey("lock_brightness")
        val LOCKED_BRIGHTNESS_VALUE = floatPreferencesKey("locked_brightness_value")
        val ROTATION_LOCK = booleanPreferencesKey("rotation_lock")
        val OPENING_ANIM = booleanPreferencesKey("opening_animation")
        val HOME_ANIM = booleanPreferencesKey("home_animation")
        val X_SPACE_INTRO_ENABLED = booleanPreferencesKey("x_space_intro_enabled")
        val X_SPACE_INTRO_SOUND_ENABLED = booleanPreferencesKey("x_space_intro_sound_enabled")
        val X_SPACE_UI_SOUND_ENABLED = booleanPreferencesKey("x_space_ui_sound_enabled")
        val LOW_RAM_OVERLAY = booleanPreferencesKey("low_ram_overlay")
        val AUTO_DETECT_GAME = booleanPreferencesKey("auto_detect_game_launch")

        val CROSSHAIR_STYLE = stringPreferencesKey("crosshair_style")
        val SCREEN_COLOR_MODE = stringPreferencesKey("screen_color_mode")
        val SCREEN_ZOOM = booleanPreferencesKey("screen_zoom")
        val ZOOM_SCALE = floatPreferencesKey("zoom_scale")
        val ACTIVE_INFO_HUD = booleanPreferencesKey("active_info_hud")
        val TURBO_X_MODE = booleanPreferencesKey("turbo_x_mode")
        val EFFECT_SOUND = booleanPreferencesKey("effect_sound")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val SCREEN_SCALING = booleanPreferencesKey("screen_scaling")
        val KEYMAP_TRIGGER = booleanPreferencesKey("keymap_trigger")
        val DATA_PANEL = booleanPreferencesKey("data_panel")
        val REDUCE_PING = booleanPreferencesKey("reduce_ping")
        val BG_CONTROL = booleanPreferencesKey("bg_control")

        val ADDED_GAME_PACKAGES = stringSetPreferencesKey("added_game_packages")
        val SELECTED_GAME_PACKAGE = stringPreferencesKey("selected_game_package")
        val TOTAL_BOOST_COUNT = intPreferencesKey("total_boost_count")
        val LAST_FREED_MB = intPreferencesKey("last_freed_mb")
        val TOTAL_USAGE_MINUTES = intPreferencesKey("total_usage_minutes")
        val TURBO_TIME_EXPIRES_AT_MS = longPreferencesKey("turbo_time_expires_at_ms")
        val ADS_WATCHED_COUNT = intPreferencesKey("ads_watched_count")
        val TURBO_TIME_VAULT_TOKEN = stringPreferencesKey("turbo_time_vault_v1")
        val HAS_COMPLETED_PERMISSION_SETUP = booleanPreferencesKey("has_completed_permission_setup")
        val HAS_COMPLETED_ACCOUNT_ONBOARDING = booleanPreferencesKey("has_completed_account_onboarding")
        val SUPER_PERF_SELECTED_GAME = stringPreferencesKey("super_perf_selected_game")
        val SUPER_PERF_UNLOCK_VAULT = stringPreferencesKey("super_perf_unlock_vault_v1")
        val SUPER_PERF_WARNING_ACCEPTED = booleanPreferencesKey("super_perf_warning_accepted")
        val SUPER_PERF_AUTO_START = booleanPreferencesKey("super_perf_auto_start")
        val SUPER_PERF_PRESET = stringPreferencesKey("super_perf_preset")
        val ESPORTS_MODE_ENABLED = booleanPreferencesKey("overlay_esports_mode_enabled")
        val ESPORTS_RESTORE_SNAPSHOT = stringPreferencesKey("overlay_esports_restore_snapshot")
        val FPS_60_STABLE_ENABLED = booleanPreferencesKey("overlay_fps60_stable_enabled")
        val FPS_RESTORE_SNAPSHOT = stringPreferencesKey("overlay_fps_restore_snapshot")
        val PERF_BOOST_ACTIVE = booleanPreferencesKey("overlay_perf_boost_active")
        val PERF_BOOST_RESTORE_SNAPSHOT = stringPreferencesKey("overlay_perf_boost_restore_snapshot")
        val LAST_PERF_BOOST_SUMMARY = stringPreferencesKey("overlay_last_perf_boost_summary")
        val FRAME_DROP_PROTECTION = booleanPreferencesKey("overlay_frame_drop_protection")
        val FRAME_DROP_SNOOZE_UNTIL = longPreferencesKey("overlay_frame_drop_snooze_until")
        val FPS_OPT_TARGET = intPreferencesKey("overlay_fps_opt_target")
        val FPS_OPT_DISPLAY_CONSENT = booleanPreferencesKey("overlay_fps_opt_display_consent")
        val HIGH_FPS_MODE_ENABLED = booleanPreferencesKey("overlay_high_fps_mode_enabled")
        val HIGH_FPS_TARGET_HZ = intPreferencesKey("overlay_high_fps_target_hz")
        val CROSSHAIR_COLOR_INDEX = intPreferencesKey("pro_crosshair_color_index")
        val CROSSHAIR_SIZE_DP = floatPreferencesKey("pro_crosshair_size_dp")
        val CROSSHAIR_OPACITY = floatPreferencesKey("pro_crosshair_opacity")
        val CROSSHAIR_OFFSET_X = intPreferencesKey("pro_crosshair_offset_x")
        val CROSSHAIR_OFFSET_Y = intPreferencesKey("pro_crosshair_offset_y")
        val EDGE_MISTOUCH_GUARD = booleanPreferencesKey("pro_edge_mistouch_guard")
        val AFK_DIMMER_ACTIVE = booleanPreferencesKey("pro_afk_dimmer_active")
        val FOOTSTEPS_BOOST_DB = floatPreferencesKey("pro_footsteps_boost_db")
        val AUDIO_LIMITER_ENABLED = booleanPreferencesKey("pro_audio_limiter_enabled")
        val LAST_STORAGE_FREED_KB = longPreferencesKey("pro_last_storage_freed_kb")
        val LAST_STORAGE_CLEANED_AT_MS = longPreferencesKey("pro_last_storage_cleaned_at_ms")
        val PER_GAME_PROFILES_JSON = stringPreferencesKey("u12_per_game_profiles_json")
        val WIFI_LOW_LATENCY_LOCK = booleanPreferencesKey("u12_wifi_low_latency_lock")
        val PREFERRED_DNS_SERVER = stringPreferencesKey("u12_preferred_dns_server")
        val BANDWIDTH_GUARD_ENABLED = booleanPreferencesKey("u12_bandwidth_guard_enabled")
        val CHARGE_HEAT_BALANCER = booleanPreferencesKey("u12_charge_heat_balancer")
        val SELF_THROTTLE_IN_GAME = booleanPreferencesKey("u12_self_throttle_in_game")
        val OLED_THERMAL_SAVER = booleanPreferencesKey("u12_oled_thermal_saver")
        val OLED_DIM_STRENGTH = floatPreferencesKey("u12_oled_dim_strength")
        val TOUCH_EDGE_DEADZONE_PX = intPreferencesKey("u12_touch_edge_deadzone_px")
        val TOUCH_AIM_CURVE_GAIN = floatPreferencesKey("u12_touch_aim_curve_gain")
        val AUTO_SHADER_WARMUP = booleanPreferencesKey("u12_auto_shader_warmup")
        val SYS_REFRESH_LOCK_ENABLED = booleanPreferencesKey("r120_sys_refresh_lock_enabled")
        val SYS_REFRESH_LOCK_AUTO_GAME = booleanPreferencesKey("r120_sys_refresh_lock_auto_game")
        val SYS_REFRESH_TARGET_HZ = intPreferencesKey("r120_sys_refresh_target_hz")
        val SYS_REFRESH_RESTORE_SNAPSHOT = stringPreferencesKey("r120_sys_refresh_restore_snapshot")
        val OVERLAY_SURFACE_VOTE_ENABLED = booleanPreferencesKey("r120_overlay_surface_vote_enabled")
        val ADPF_CONTINUOUS_GUARD_ENABLED = booleanPreferencesKey("r120_adpf_continuous_guard_enabled")
        val GAME_120HZ_CHECKLIST_JSON = stringPreferencesKey("r120_game_checklist_json")
        val TUTORIAL_LANGUAGE = stringPreferencesKey("tut_language")
        val HAS_COMPLETED_WELCOME_TUTORIAL = booleanPreferencesKey("tut_welcome_completed")
        val HAS_COMPLETED_HOME_SPOTLIGHT = booleanPreferencesKey("tut_home_spotlight_completed")
        val HAS_COMPLETED_XSPACE_TOUR = booleanPreferencesKey("tut_xspace_tour_completed")
        val HAS_VISITED_XGAME_SPACE = booleanPreferencesKey("tut_visited_xspace")
        val HAS_TESTED_FLOATING_HUD = booleanPreferencesKey("tut_tested_floating_hud")
        val SHOW_STARTER_MISSIONS_CARD = booleanPreferencesKey("tut_show_starter_missions")
        val ENABLED_PLUGIN_IDS = stringSetPreferencesKey("plugins_enabled_ids")
        // Update 1.3 BIG UPDATE
        val V13_ACCENT_PRESET = stringPreferencesKey("v13_accent_preset")
        val V13_CUSTOM_ACCENT_HEX = longPreferencesKey("v13_custom_accent_hex")
        val V13_CARD_GLASS_ALPHA = floatPreferencesKey("v13_card_glass_alpha")
        val V13_GLOW_INTENSITY = floatPreferencesKey("v13_glow_intensity")
        val V13_GAME_LIBRARY_LAYOUT = stringPreferencesKey("v13_game_library_layout")
        val V13_HAPTICS_ENABLED = booleanPreferencesKey("v13_haptics_enabled")
        val V13_SOUND_PACK_ENABLED = booleanPreferencesKey("v13_sound_pack_enabled")
        val V13_ULTRA_LITE_UI = booleanPreferencesKey("v13_ultra_lite_ui")
        val V13_FLOATING_PILL_LOCKED = booleanPreferencesKey("v13_floating_pill_locked")
        val V13_FLOATING_PILL_OPACITY = floatPreferencesKey("v13_floating_pill_opacity")
        val V13_MINI_TELEMETRY_PILL = booleanPreferencesKey("v13_mini_telemetry_pill")
        val V13_AUDIO_LATENCY_MODE = stringPreferencesKey("v13_audio_latency_mode")
        val V13_CROSSHAIR_SLOTS_JSON = stringPreferencesKey("v13_crosshair_slots_json")
        val V13_PER_GAME_AUTO_RULES_JSON = stringPreferencesKey("v13_per_game_auto_rules_json")
        val V13_PER_GAME_CUSTOM_META_JSON = stringPreferencesKey("v13_per_game_custom_meta_json")
        val V13_MATCH_REPORTS_JSON = stringPreferencesKey("v13_match_reports_json")
        val V13_SCREENSHOT_VAULT_JSON = stringPreferencesKey("v13_screenshot_vault_json")
        val V13_MOBA_BUBBLE_VISIBLE = booleanPreferencesKey("v13_moba_bubble_visible")
        // Update 1.4 (No Root / No Shizuku)
        val V14_DOWNSCALE_PROFILES_JSON = stringPreferencesKey("v14_downscale_profiles_json")
        val V14_RECORDER_QUALITY = stringPreferencesKey("v14_recorder_quality")
        val V14_RECORDER_FPS = stringPreferencesKey("v14_recorder_fps")
        val V14_RECORDER_BITRATE = stringPreferencesKey("v14_recorder_bitrate")
        val V14_RECORDER_CODEC = stringPreferencesKey("v14_recorder_codec")
        val V14_RECORDER_ORIENTATION = stringPreferencesKey("v14_recorder_orientation")
        val V14_RECORDER_COUNTDOWN = stringPreferencesKey("v14_recorder_countdown")
        val V14_RECORDER_FLOATING_PILL = booleanPreferencesKey("v14_recorder_floating_pill")
        val V14_RECORDER_BOOKMARKS_JSON = stringPreferencesKey("v14_recorder_bookmarks_json")
        val V14_PRIVATE_DNS_PRESET = stringPreferencesKey("v14_private_dns_preset")
        val V14_VISUAL_FILTER_PRESET = stringPreferencesKey("v14_visual_filter_preset")
        val V14_FILTER_WARMTH = floatPreferencesKey("v14_filter_warmth")
        val V14_FILTER_DIMMER = floatPreferencesKey("v14_filter_dimmer")
        val V14_FILTER_OPACITY = floatPreferencesKey("v14_filter_opacity")
        // Performance Settings Suite
        val PERF_AUTO_RESTORE_ON_EXIT = booleanPreferencesKey("perf_auto_restore_on_exit")
        val PERF_EXIT_RESTORE_SNAPSHOT = stringPreferencesKey("perf_exit_restore_snapshot")
        val PERF_THERMAL_THRESHOLD_C = intPreferencesKey("perf_thermal_threshold_c")
        val PERF_CHARGE_DIM_PERCENT = intPreferencesKey("perf_charge_dim_percent")
        val PERF_PRELAUNCH_PIPELINE_ENABLED = booleanPreferencesKey("perf_prelaunch_pipeline_enabled")
        val PERF_LAST_PIPELINE_SUMMARY = stringPreferencesKey("perf_last_pipeline_summary")
        val PERF_KEEP_SCREEN_AWAKE = booleanPreferencesKey("perf_keep_screen_awake")
        val PERF_IDLE_DIM_ENABLED = booleanPreferencesKey("perf_idle_dim_enabled")
        val PERF_IDLE_DIM_MINUTES = intPreferencesKey("perf_idle_dim_minutes")
        val PERF_SESSION_LOG_JSON = stringPreferencesKey("perf_session_log_json")
        // User Profile & Weekly Game Screen Time
        val PROFILE_DISPLAY_NAME = stringPreferencesKey("profile_display_name")
        val PROFILE_GAMER_TITLE = stringPreferencesKey("profile_gamer_title")
        val PROFILE_DAILY_GOAL_MINUTES = intPreferencesKey("profile_daily_goal_minutes")
        val PROFILE_AVATAR_PRESET = intPreferencesKey("profile_avatar_preset")
        val PROFILE_AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val PROFILE_WEEKLY_PLAY_JSON = stringPreferencesKey("profile_weekly_play_json")
        // Rewarded Ad Pro Feature Unlocks
        val PRO_REFRESH_LOCK_UNLOCK_UNTIL_MS = longPreferencesKey("pro_refresh_lock_unlock_until_ms")
        val PRO_ADPF_GUARD_UNLOCK_UNTIL_MS = longPreferencesKey("pro_adpf_guard_unlock_until_ms")
        // Per-game custom card background videos
        val GAME_CARD_VIDEOS_JSON = stringPreferencesKey("game_card_videos_json")
        // v1.5 Daily free check-in & cached VIP No-Ads Pass state
        val LAST_DAILY_FREE_CLAIM_DATE = stringPreferencesKey("v15_last_daily_free_claim_date")
        val VIP_ACTIVE_CACHED = booleanPreferencesKey("v15_vip_active_cached")
        val VIP_EXPIRES_AT_MS = longPreferencesKey("v15_vip_expires_at_ms")
        val VIP_LIFETIME = booleanPreferencesKey("v15_vip_lifetime")
        val VIP_LABEL = stringPreferencesKey("v15_vip_label")
        // Turbo Coins Wallet (AES-256-GCM sealed balance + unlocks)
        val COIN_WALLET_VAULT_TOKEN = stringPreferencesKey("v15_coin_wallet_vault_v1")
        val LAST_DAILY_COIN_CLAIM_DATE = stringPreferencesKey("v15_last_daily_coin_claim_date")
        val COIN_MIGRATION_DONE = booleanPreferencesKey("v15_coin_migration_done")
        val COIN_HISTORY_JSON = stringPreferencesKey("v15_coin_history_json")
        val GOOGLE_SIGN_IN_BONUS_CLAIMED_UIDS = stringSetPreferencesKey("v15_google_bonus_claimed_uids")
        val FIRST_COIN_REDEEM_CLAIMED_UIDS = stringSetPreferencesKey("v15_first_coin_redeem_uids")
        val STARTER_PACK_CLAIMED_UIDS = stringSetPreferencesKey("v15_starter_pack_claimed_uids")
    }

    val settingsFlow: Flow<GameTurboSettings> = context.dataStore.data.map { prefs ->
        decode(prefs)
    }

    suspend fun updateSettings(transform: (GameTurboSettings) -> GameTurboSettings) {
        context.dataStore.edit { prefs ->
            val updated = transform(decode(prefs))
            prefs[Keys.AUTO_DND] = updated.autoDndOnEnter
            prefs[Keys.MUTE_NOTIF] = updated.muteNotificationsInGame
            prefs[Keys.PREVENT_MEMORY_LEAKS] = updated.preventMemoryLeaks
            prefs[Keys.DISABLE_THREE_FINGER] = updated.disableThreeFingerScreenshot
            prefs[Keys.CPU_UNIT_FORMAT] = updated.cpuUnitFormat.name
            prefs[Keys.CPU_MODE] = updated.cpuMode.name
            prefs[Keys.FPS_GAME_TARGET] = updated.fpsGameTarget
            prefs[Keys.FRAME_RATE_TARGET] = updated.frameRateTarget
            prefs[Keys.SLIDING_FRICTION_INDEX] = updated.slidingFrictionIndex
            prefs[Keys.SCROLLING_SENSITIVITY] = updated.scrollingSensitivity
            prefs[Keys.ENHANCE_TOUCH] = updated.enhanceTouchSensitivity
            prefs[Keys.REDUCE_TOUCH_LATENCY] = updated.reduceTouchLatency
            prefs[Keys.INCREASE_CPU] = updated.increaseCpuPerformance
            prefs[Keys.INCREASE_GPU] = updated.increaseGpuPerformance
            prefs[Keys.FORCE_OPENGL] = updated.forceGpuOpenGl
            prefs[Keys.ENABLE_VULKAN] = updated.enableSkiaVulkan
            prefs[Keys.HIGH_PERF_FPS] = updated.highPerfFpsControl
            prefs[Keys.OPTIMIZE_FRAME_PACING] = updated.optimizeFramePacing
            prefs[Keys.ENABLE_ADPF_HINTS] = updated.enableAdpfHints
            prefs[Keys.DISABLE_POWER_SAVING] = updated.disablePowerSavingInGame
            prefs[Keys.SMART_BG_CONTROL] = updated.smartBackgroundControl
            prefs[Keys.DISPLAY_RES_OPT] = updated.displayResolutionOpt
            prefs[Keys.PREFERRED_DISPLAY_MODE_ID] = updated.preferredDisplayModeId
            prefs[Keys.SUSTAINED_PERF_MODE] = updated.sustainedPerformanceMode
            prefs[Keys.AUTO_PERF_OPT] = updated.autoPerformanceOptimization
            prefs[Keys.BG_LIMIT_INDEX] = updated.backgroundLimitIndex
            prefs[Keys.CACHE_LIMIT_INDEX] = updated.cacheLimitIndex
            prefs[Keys.WALLPAPER_THEME] = updated.wallpaperTheme.name
            if (updated.customWallpaperUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = updated.customWallpaperUri
            } else {
                prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            }
            prefs[Keys.CONTROL_PANEL_LAYOUT] = updated.controlPanelLayout.name
            prefs[Keys.GAME_PANEL_STYLE] = updated.gamePanelStyle.name
            prefs[Keys.FLOATING_PILL_STYLE] = updated.floatingPillStyle.name
            prefs[Keys.RADIAL_OVERLAY_WHEEL] = updated.radialOverlayWheelEnabled
            prefs[Keys.GYRO_PARALLAX_ENABLED] = updated.gyroParallaxEnabled
            prefs[Keys.NOTIF_MUTE_MODE] = updated.notificationMuteMode
            prefs[Keys.DND_MODE] = updated.dndMode
            prefs[Keys.LOCK_BRIGHTNESS] = updated.lockBrightness
            prefs[Keys.LOCKED_BRIGHTNESS_VALUE] = updated.lockedBrightnessValue
            prefs[Keys.ROTATION_LOCK] = updated.rotationLock
            prefs[Keys.OPENING_ANIM] = updated.openingAnimation
            prefs[Keys.HOME_ANIM] = updated.homeAnimation
            prefs[Keys.X_SPACE_INTRO_ENABLED] = updated.xSpaceIntroEnabled
            prefs[Keys.X_SPACE_INTRO_SOUND_ENABLED] = updated.xSpaceIntroSoundEnabled
            prefs[Keys.X_SPACE_UI_SOUND_ENABLED] = updated.xSpaceUiSoundEnabled
            prefs[Keys.LOW_RAM_OVERLAY] = updated.lowRamOverlayMode
            prefs[Keys.AUTO_DETECT_GAME] = updated.autoDetectGameLaunch
            prefs[Keys.CROSSHAIR_STYLE] = updated.crosshairStyle.name
            prefs[Keys.SCREEN_COLOR_MODE] = updated.screenColorMode.name
            prefs[Keys.SCREEN_ZOOM] = updated.screenZoomEnabled
            prefs[Keys.ZOOM_SCALE] = updated.zoomScale
            prefs[Keys.ACTIVE_INFO_HUD] = updated.activeInfoHud
            prefs[Keys.TURBO_X_MODE] = updated.turboXMode
            prefs[Keys.EFFECT_SOUND] = updated.effectSoundEnabled
            prefs[Keys.EQ_PRESET] = updated.eqPreset.name
            prefs[Keys.SCREEN_SCALING] = updated.screenScalingWide
            prefs[Keys.KEYMAP_TRIGGER] = updated.keyMapTriggerVisible
            prefs[Keys.DATA_PANEL] = updated.dataPanelVisible
            prefs[Keys.REDUCE_PING] = updated.reducePingEnabled
            prefs[Keys.BG_CONTROL] = updated.backgroundControlEnabled
            prefs[Keys.ADDED_GAME_PACKAGES] = updated.addedGamePackages
            if (updated.selectedGamePackage != null) {
                prefs[Keys.SELECTED_GAME_PACKAGE] = updated.selectedGamePackage
            } else {
                prefs.remove(Keys.SELECTED_GAME_PACKAGE)
            }
            prefs[Keys.TOTAL_BOOST_COUNT] = updated.totalBoostCount
            prefs[Keys.LAST_FREED_MB] = updated.lastFreedMb
            prefs[Keys.TOTAL_USAGE_MINUTES] = updated.totalUsageMinutes

            // Seal Turbo Time & ad count with Android Keystore AES-256-GCM; purge plaintext keys
            val sealed = securityGuard.sealTurboCredit(
                expiresAtWallMs = updated.turboTimeExpiresAtMs,
                adsWatchedCount = updated.adsWatchedCount
            )
            if (sealed != null) {
                prefs[Keys.TURBO_TIME_VAULT_TOKEN] = sealed
            }
            prefs.remove(Keys.TURBO_TIME_EXPIRES_AT_MS)
            prefs.remove(Keys.ADS_WATCHED_COUNT)
            prefs[Keys.HAS_COMPLETED_PERMISSION_SETUP] = updated.hasCompletedPermissionSetup
            prefs[Keys.HAS_COMPLETED_ACCOUNT_ONBOARDING] = updated.hasCompletedAccountOnboarding

            // Super High Performance Mode (Single Selected Game + Sealed 2-Ad Unlock + Warning)
            val resolvedSuperGame = updated.superPerfSelectedGamePackage
                ?.takeIf { it in updated.addedGamePackages }
            if (resolvedSuperGame != null) {
                prefs[Keys.SUPER_PERF_SELECTED_GAME] = resolvedSuperGame
            } else {
                prefs.remove(Keys.SUPER_PERF_SELECTED_GAME)
            }
            val sealedSuperUnlock = securityGuard.sealSuperPerfUnlock(
                ad1Watched = updated.superPerfAd1Watched,
                ad2Watched = updated.superPerfAd2Watched,
                unlocked = updated.superPerfUnlocked,
                unlockedAtWallMs = updated.superPerfUnlockedAtMs
            )
            if (sealedSuperUnlock != null) {
                prefs[Keys.SUPER_PERF_UNLOCK_VAULT] = sealedSuperUnlock
            }
            prefs[Keys.SUPER_PERF_WARNING_ACCEPTED] = updated.superPerfWarningAccepted
            prefs[Keys.SUPER_PERF_AUTO_START] = updated.superPerfAutoStartOnLaunch
            prefs[Keys.SUPER_PERF_PRESET] = updated.superPerfPreset
            prefs[Keys.ESPORTS_MODE_ENABLED] = updated.esportsModeEnabled
            prefs[Keys.ESPORTS_RESTORE_SNAPSHOT] = updated.esportsRestoreSnapshot
            prefs[Keys.FPS_60_STABLE_ENABLED] = updated.fps60StableEnabled
            prefs[Keys.FPS_RESTORE_SNAPSHOT] = updated.fpsRestoreSnapshot
            prefs[Keys.PERF_BOOST_ACTIVE] = updated.performanceBoostActive
            prefs[Keys.PERF_BOOST_RESTORE_SNAPSHOT] = updated.perfBoostRestoreSnapshot
            prefs[Keys.LAST_PERF_BOOST_SUMMARY] = updated.lastPerfBoostSummary
            prefs[Keys.FRAME_DROP_PROTECTION] = updated.frameDropProtectionEnabled
            prefs[Keys.FRAME_DROP_SNOOZE_UNTIL] = updated.frameDropAlertSnoozedUntilMs
            prefs[Keys.FPS_OPT_TARGET] = updated.fpsOptimizationTarget
            prefs[Keys.FPS_OPT_DISPLAY_CONSENT] = updated.fpsOptDisplayConsent
            prefs[Keys.HIGH_FPS_MODE_ENABLED] = updated.highFpsModeEnabled
            prefs[Keys.HIGH_FPS_TARGET_HZ] = updated.highFpsTargetHz
            prefs[Keys.CROSSHAIR_COLOR_INDEX] = updated.crosshairColorIndex.coerceIn(0, CrosshairColorOption.entries.lastIndex)
            prefs[Keys.CROSSHAIR_SIZE_DP] = updated.crosshairSizeDp.coerceIn(32f, 76f)
            prefs[Keys.CROSSHAIR_OPACITY] = updated.crosshairOpacity.coerceIn(0.35f, 1f)
            prefs[Keys.CROSSHAIR_OFFSET_X] = updated.crosshairOffsetX.coerceIn(-40, 40)
            prefs[Keys.CROSSHAIR_OFFSET_Y] = updated.crosshairOffsetY.coerceIn(-40, 40)
            prefs[Keys.EDGE_MISTOUCH_GUARD] = updated.edgeMistouchGuard
            prefs[Keys.AFK_DIMMER_ACTIVE] = updated.afkDimmerActive
            prefs[Keys.FOOTSTEPS_BOOST_DB] = updated.footstepsBoostDb.coerceIn(0f, 8f)
            prefs[Keys.AUDIO_LIMITER_ENABLED] = updated.audioLimiterEnabled
            prefs[Keys.LAST_STORAGE_FREED_KB] = updated.lastStorageFreedKb.coerceAtLeast(0L)
            prefs[Keys.LAST_STORAGE_CLEANED_AT_MS] = updated.lastStorageCleanedAtMs.coerceAtLeast(0L)
            prefs[Keys.PER_GAME_PROFILES_JSON] = updated.perGameProfilesJson
            prefs[Keys.WIFI_LOW_LATENCY_LOCK] = updated.wifiLowLatencyLockEnabled
            prefs[Keys.PREFERRED_DNS_SERVER] = updated.preferredDnsServer
            prefs[Keys.BANDWIDTH_GUARD_ENABLED] = updated.bandwidthGuardEnabled
            prefs[Keys.CHARGE_HEAT_BALANCER] = updated.chargeHeatBalancerEnabled
            prefs[Keys.SELF_THROTTLE_IN_GAME] = updated.selfThrottleInGameEnabled
            prefs[Keys.OLED_THERMAL_SAVER] = updated.oledThermalSaverEnabled
            prefs[Keys.OLED_DIM_STRENGTH] = updated.oledDimStrength.coerceIn(0.05f, 0.35f)
            prefs[Keys.TOUCH_EDGE_DEADZONE_PX] = updated.touchEdgeDeadzonePx.coerceIn(0, 40)
            prefs[Keys.TOUCH_AIM_CURVE_GAIN] = updated.touchAimCurveGain.coerceIn(0.8f, 1.6f)
            prefs[Keys.AUTO_SHADER_WARMUP] = updated.autoShaderWarmupOnLaunch
            prefs[Keys.SYS_REFRESH_LOCK_ENABLED] = updated.systemRefreshLockEnabled
            prefs[Keys.SYS_REFRESH_LOCK_AUTO_GAME] = updated.systemRefreshLockAutoOnGame
            prefs[Keys.SYS_REFRESH_TARGET_HZ] = updated.systemRefreshTargetHz.coerceIn(60, 144)
            prefs[Keys.SYS_REFRESH_RESTORE_SNAPSHOT] = updated.systemRefreshRestoreSnapshot
            prefs[Keys.OVERLAY_SURFACE_VOTE_ENABLED] = updated.overlaySurfaceVoteEnabled
            prefs[Keys.ADPF_CONTINUOUS_GUARD_ENABLED] = updated.adpfContinuousGuardEnabled
            prefs[Keys.GAME_120HZ_CHECKLIST_JSON] = updated.game120HzChecklistJson
            prefs[Keys.TUTORIAL_LANGUAGE] = updated.tutorialLanguage.name
            prefs[Keys.HAS_COMPLETED_WELCOME_TUTORIAL] = updated.hasCompletedWelcomeTutorial
            prefs[Keys.HAS_COMPLETED_HOME_SPOTLIGHT] = updated.hasCompletedHomeSpotlight
            prefs[Keys.HAS_COMPLETED_XSPACE_TOUR] = updated.hasCompletedXSpaceTour
            prefs[Keys.HAS_VISITED_XGAME_SPACE] = updated.hasVisitedXGameSpace
            prefs[Keys.HAS_TESTED_FLOATING_HUD] = updated.hasTestedFloatingHud
            prefs[Keys.SHOW_STARTER_MISSIONS_CARD] = updated.showStarterMissionsCard
            prefs[Keys.ENABLED_PLUGIN_IDS] = updated.enabledPluginIds
            prefs[Keys.V13_ACCENT_PRESET] = updated.v13AccentPreset.name
            prefs[Keys.V13_CUSTOM_ACCENT_HEX] = updated.v13CustomAccentHex
            prefs[Keys.V13_CARD_GLASS_ALPHA] = updated.v13CardGlassAlpha.coerceIn(0.45f, 0.98f)
            prefs[Keys.V13_GLOW_INTENSITY] = updated.v13GlowIntensity.coerceIn(0f, 1.5f)
            prefs[Keys.V13_GAME_LIBRARY_LAYOUT] = updated.v13GameLibraryLayout.name
            prefs[Keys.V13_HAPTICS_ENABLED] = updated.v13HapticsEnabled
            prefs[Keys.V13_SOUND_PACK_ENABLED] = updated.v13SoundPackEnabled
            prefs[Keys.V13_ULTRA_LITE_UI] = updated.v13UltraLiteUi
            prefs[Keys.V13_FLOATING_PILL_LOCKED] = updated.v13FloatingPillLocked
            prefs[Keys.V13_FLOATING_PILL_OPACITY] = updated.v13FloatingPillOpacity.coerceIn(0.35f, 1f)
            prefs[Keys.V13_MINI_TELEMETRY_PILL] = updated.v13MiniTelemetryPillEnabled
            prefs[Keys.V13_AUDIO_LATENCY_MODE] = updated.v13AudioLatencyMode.name
            prefs[Keys.V13_CROSSHAIR_SLOTS_JSON] = updated.v13CrosshairSlotsJson
            prefs[Keys.V13_PER_GAME_AUTO_RULES_JSON] = updated.v13PerGameAutoRulesJson
            prefs[Keys.V13_PER_GAME_CUSTOM_META_JSON] = updated.v13PerGameCustomMetaJson
            prefs[Keys.V13_MATCH_REPORTS_JSON] = updated.v13MatchReportsJson
            prefs[Keys.V13_SCREENSHOT_VAULT_JSON] = updated.v13ScreenshotVaultJson
            prefs[Keys.V13_MOBA_BUBBLE_VISIBLE] = updated.v13MobaBubbleVisible
            prefs[Keys.V14_DOWNSCALE_PROFILES_JSON] = updated.v14DownscaleProfilesJson
            prefs[Keys.V14_RECORDER_QUALITY] = updated.v14RecorderQuality.name
            prefs[Keys.V14_RECORDER_FPS] = updated.v14RecorderFps.name
            prefs[Keys.V14_RECORDER_BITRATE] = updated.v14RecorderBitrate.name
            prefs[Keys.V14_RECORDER_CODEC] = updated.v14RecorderCodec.name
            prefs[Keys.V14_RECORDER_ORIENTATION] = updated.v14RecorderOrientation.name
            prefs[Keys.V14_RECORDER_COUNTDOWN] = updated.v14RecorderCountdown.name
            prefs[Keys.V14_RECORDER_FLOATING_PILL] = updated.v14RecorderFloatingPill
            prefs[Keys.V14_RECORDER_BOOKMARKS_JSON] = updated.v14RecorderBookmarksJson
            prefs[Keys.V14_PRIVATE_DNS_PRESET] = updated.v14PrivateDnsPreset.name
            prefs[Keys.V14_VISUAL_FILTER_PRESET] = updated.v14VisualFilterPreset.name
            prefs[Keys.V14_FILTER_WARMTH] = updated.v14FilterWarmth.coerceIn(0f, 1f)
            prefs[Keys.V14_FILTER_DIMMER] = updated.v14FilterDimmer.coerceIn(0f, 0.45f)
            prefs[Keys.V14_FILTER_OPACITY] = updated.v14FilterOpacity.coerceIn(0f, 0.55f)
            prefs[Keys.PERF_AUTO_RESTORE_ON_EXIT] = updated.perfAutoRestoreOnExit
            prefs[Keys.PERF_EXIT_RESTORE_SNAPSHOT] = updated.perfExitRestoreSnapshot
            prefs[Keys.PERF_THERMAL_THRESHOLD_C] = updated.perfThermalThresholdC.coerceIn(39, 45)
            prefs[Keys.PERF_CHARGE_DIM_PERCENT] = updated.perfChargeDimPercent.coerceIn(10, 30)
            prefs[Keys.PERF_PRELAUNCH_PIPELINE_ENABLED] = updated.perfPreLaunchPipelineEnabled
            prefs[Keys.PERF_LAST_PIPELINE_SUMMARY] = updated.perfLastPipelineSummary
            prefs[Keys.PERF_KEEP_SCREEN_AWAKE] = updated.perfKeepScreenAwake
            prefs[Keys.PERF_IDLE_DIM_ENABLED] = updated.perfIdleDimEnabled
            prefs[Keys.PERF_IDLE_DIM_MINUTES] = updated.perfIdleDimMinutes.coerceIn(1, 5)
            prefs[Keys.PERF_SESSION_LOG_JSON] = updated.perfSessionLogJson
            prefs[Keys.PROFILE_DISPLAY_NAME] = updated.profileDisplayName.take(36)
            prefs[Keys.PROFILE_GAMER_TITLE] = updated.profileGamerTitle.take(32)
            prefs[Keys.PROFILE_DAILY_GOAL_MINUTES] = updated.profileDailyGoalMinutes.coerceIn(15, 720)
            prefs[Keys.PROFILE_AVATAR_PRESET] = updated.profileAvatarPreset.coerceIn(0, 5)
            if (!updated.profileAvatarUri.isNullOrBlank()) {
                prefs[Keys.PROFILE_AVATAR_URI] = updated.profileAvatarUri
            } else {
                prefs.remove(Keys.PROFILE_AVATAR_URI)
            }
            prefs[Keys.PROFILE_WEEKLY_PLAY_JSON] = updated.profileWeeklyPlayJson
            prefs[Keys.PRO_REFRESH_LOCK_UNLOCK_UNTIL_MS] = updated.proRefreshLockUnlockUntilMs
            prefs[Keys.PRO_ADPF_GUARD_UNLOCK_UNTIL_MS] = updated.proAdpfGuardUnlockUntilMs
            prefs[Keys.GAME_CARD_VIDEOS_JSON] = updated.gameCardVideosJson
            prefs[Keys.LAST_DAILY_FREE_CLAIM_DATE] = updated.lastDailyFreeClaimDateKey.take(16)
            prefs[Keys.VIP_ACTIVE_CACHED] = updated.vipActiveCached
            prefs[Keys.VIP_EXPIRES_AT_MS] = updated.vipExpiresAtMs
            prefs[Keys.VIP_LIFETIME] = updated.vipLifetime
            prefs[Keys.VIP_LABEL] = updated.vipLabel.take(60)
            // Seal Coin Wallet & unlock expiries with Android Keystore AES-256-GCM
            val sealedCoinWallet = securityGuard.sealCoinWallet(
                coinBalance = updated.turboCoins,
                totalCoinsEarned = updated.totalCoinsEarned,
                maxPerfUnlockUntilMs = updated.maxPerfUnlockUntilMs,
                coinVipUntilMs = updated.coinVipUntilMs
            )
            if (sealedCoinWallet != null) {
                prefs[Keys.COIN_WALLET_VAULT_TOKEN] = sealedCoinWallet
            }
            prefs[Keys.LAST_DAILY_COIN_CLAIM_DATE] = updated.lastDailyCoinClaimDateKey.take(16)
            prefs[Keys.COIN_MIGRATION_DONE] = updated.coinMigrationDone
            prefs[Keys.COIN_HISTORY_JSON] = updated.coinHistoryJson.take(4096)
            prefs[Keys.GOOGLE_SIGN_IN_BONUS_CLAIMED_UIDS] = updated.googleSignInBonusClaimedUids
            prefs[Keys.FIRST_COIN_REDEEM_CLAIMED_UIDS] = updated.firstCoinRedeemClaimedUids
            prefs[Keys.STARTER_PACK_CLAIMED_UIDS] = updated.starterPackClaimedUids
        }
    }

    suspend fun getRemainingTurboSecondsChecked(): Long {
        val prefs = context.dataStore.data.first()
        val token = prefs[Keys.TURBO_TIME_VAULT_TOKEN]
        if (token.isNullOrBlank()) return 0L
        val unsealed = securityGuard.unsealTurboCredit(token)
        lastVaultTamperDetected = unsealed.tampered
        return unsealed.effectiveRemainingSeconds
    }

    private fun decode(prefs: Preferences): GameTurboSettings {
        val vaultToken = prefs[Keys.TURBO_TIME_VAULT_TOKEN]
        val unsealed = if (!vaultToken.isNullOrBlank()) {
            securityGuard.unsealTurboCredit(vaultToken).also {
                lastVaultTamperDetected = it.tampered
            }
        } else {
            lastVaultTamperDetected = false
            null
        }
        val resolvedExpiresAt = unsealed?.expiresAtWallMs ?: 0L
        val resolvedAdsCount = unsealed?.adsWatchedCount ?: 0
        val superUnlockToken = prefs[Keys.SUPER_PERF_UNLOCK_VAULT]
        val unsealedSuper = if (!superUnlockToken.isNullOrBlank()) {
            securityGuard.unsealSuperPerfUnlock(superUnlockToken)
        } else {
            com.example.security.SealedSuperPerfUnlock()
        }
        val coinWalletToken = prefs[Keys.COIN_WALLET_VAULT_TOKEN]
        val unsealedCoinWallet = if (!coinWalletToken.isNullOrBlank()) {
            securityGuard.unsealCoinWallet(coinWalletToken)
        } else {
            com.example.security.SealedCoinWallet()
        }

        return GameTurboSettings(
            autoDndOnEnter = prefs[Keys.AUTO_DND] ?: true,
            muteNotificationsInGame = prefs[Keys.MUTE_NOTIF] ?: false,
            preventMemoryLeaks = prefs[Keys.PREVENT_MEMORY_LEAKS] ?: true,
            disableThreeFingerScreenshot = prefs[Keys.DISABLE_THREE_FINGER] ?: false,
            cpuUnitFormat = enumOrDefault(prefs[Keys.CPU_UNIT_FORMAT], CpuUnitFormat.MHZ),
            cpuMode = enumOrDefault(prefs[Keys.CPU_MODE], CpuMode.ACCELERATION),
            fpsGameTarget = prefs[Keys.FPS_GAME_TARGET] ?: 0,
            frameRateTarget = prefs[Keys.FRAME_RATE_TARGET] ?: 60,
            slidingFrictionIndex = prefs[Keys.SLIDING_FRICTION_INDEX] ?: 0,
            scrollingSensitivity = prefs[Keys.SCROLLING_SENSITIVITY] ?: 0,
            enhanceTouchSensitivity = prefs[Keys.ENHANCE_TOUCH] ?: false,
            reduceTouchLatency = prefs[Keys.REDUCE_TOUCH_LATENCY] ?: false,
            increaseCpuPerformance = prefs[Keys.INCREASE_CPU] ?: false,
            increaseGpuPerformance = prefs[Keys.INCREASE_GPU] ?: false,
            forceGpuOpenGl = prefs[Keys.FORCE_OPENGL] ?: false,
            enableSkiaVulkan = prefs[Keys.ENABLE_VULKAN] ?: false,
            highPerfFpsControl = prefs[Keys.HIGH_PERF_FPS] ?: false,
            optimizeFramePacing = prefs[Keys.OPTIMIZE_FRAME_PACING] ?: true,
            enableAdpfHints = prefs[Keys.ENABLE_ADPF_HINTS] ?: true,
            disablePowerSavingInGame = prefs[Keys.DISABLE_POWER_SAVING] ?: true,
            smartBackgroundControl = prefs[Keys.SMART_BG_CONTROL] ?: true,
            displayResolutionOpt = prefs[Keys.DISPLAY_RES_OPT] ?: false,
            preferredDisplayModeId = prefs[Keys.PREFERRED_DISPLAY_MODE_ID] ?: 0,
            sustainedPerformanceMode = prefs[Keys.SUSTAINED_PERF_MODE] ?: false,
            autoPerformanceOptimization = prefs[Keys.AUTO_PERF_OPT] ?: false,
            backgroundLimitIndex = prefs[Keys.BG_LIMIT_INDEX] ?: 0,
            cacheLimitIndex = prefs[Keys.CACHE_LIMIT_INDEX] ?: 0,
            wallpaperTheme = enumOrDefault(prefs[Keys.WALLPAPER_THEME], WallpaperTheme.OBSIDIAN_CRIMSON),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            controlPanelLayout = enumOrDefault(prefs[Keys.CONTROL_PANEL_LAYOUT], ControlPanelLayout.RIGHT_EDGE_MENU),
            gamePanelStyle = resolveGamePanelStyle(prefs[Keys.GAME_PANEL_STYLE]),
            floatingPillStyle = enumOrDefault(prefs[Keys.FLOATING_PILL_STYLE], FloatingPillStyle.DYNAMIC_PILL),
            radialOverlayWheelEnabled = prefs[Keys.RADIAL_OVERLAY_WHEEL] ?: false,
            gyroParallaxEnabled = prefs[Keys.GYRO_PARALLAX_ENABLED] ?: true,
            notificationMuteMode = prefs[Keys.NOTIF_MUTE_MODE] ?: false,
            dndMode = prefs[Keys.DND_MODE] ?: false,
            lockBrightness = prefs[Keys.LOCK_BRIGHTNESS] ?: false,
            lockedBrightnessValue = prefs[Keys.LOCKED_BRIGHTNESS_VALUE] ?: 0.75f,
            rotationLock = prefs[Keys.ROTATION_LOCK] ?: false,
            openingAnimation = prefs[Keys.OPENING_ANIM] ?: true,
            homeAnimation = prefs[Keys.HOME_ANIM] ?: true,
            xSpaceIntroEnabled = prefs[Keys.X_SPACE_INTRO_ENABLED] ?: true,
            xSpaceIntroSoundEnabled = prefs[Keys.X_SPACE_INTRO_SOUND_ENABLED] ?: true,
            xSpaceUiSoundEnabled = prefs[Keys.X_SPACE_UI_SOUND_ENABLED] ?: true,
            lowRamOverlayMode = prefs[Keys.LOW_RAM_OVERLAY] ?: false,
            autoDetectGameLaunch = prefs[Keys.AUTO_DETECT_GAME] ?: true,
            crosshairStyle = enumOrDefault(prefs[Keys.CROSSHAIR_STYLE], CrosshairStyle.NONE),
            screenColorMode = enumOrDefault(prefs[Keys.SCREEN_COLOR_MODE], ScreenColorMode.DEFAULT),
            screenZoomEnabled = prefs[Keys.SCREEN_ZOOM] ?: false,
            zoomScale = prefs[Keys.ZOOM_SCALE] ?: 2.0f,
            activeInfoHud = prefs[Keys.ACTIVE_INFO_HUD] ?: false,
            turboXMode = prefs[Keys.TURBO_X_MODE] ?: false,
            effectSoundEnabled = prefs[Keys.EFFECT_SOUND] ?: true,
            eqPreset = enumOrDefault(prefs[Keys.EQ_PRESET], EqPreset.FPS_FOOTSTEPS),
            screenScalingWide = prefs[Keys.SCREEN_SCALING] ?: false,
            keyMapTriggerVisible = prefs[Keys.KEYMAP_TRIGGER] ?: false,
            dataPanelVisible = prefs[Keys.DATA_PANEL] ?: false,
            reducePingEnabled = prefs[Keys.REDUCE_PING] ?: false,
            backgroundControlEnabled = prefs[Keys.BG_CONTROL] ?: true,
            addedGamePackages = prefs[Keys.ADDED_GAME_PACKAGES] ?: emptySet(),
            selectedGamePackage = prefs[Keys.SELECTED_GAME_PACKAGE],
            totalBoostCount = prefs[Keys.TOTAL_BOOST_COUNT] ?: 0,
            lastFreedMb = prefs[Keys.LAST_FREED_MB] ?: 0,
            totalUsageMinutes = prefs[Keys.TOTAL_USAGE_MINUTES] ?: 0,
            turboTimeExpiresAtMs = resolvedExpiresAt,
            adsWatchedCount = resolvedAdsCount,
            hasCompletedPermissionSetup = prefs[Keys.HAS_COMPLETED_PERMISSION_SETUP] ?: false,
            hasCompletedAccountOnboarding = prefs[Keys.HAS_COMPLETED_ACCOUNT_ONBOARDING] ?: false,
            superPerfSelectedGamePackage = prefs[Keys.SUPER_PERF_SELECTED_GAME]
                ?.takeIf { it in (prefs[Keys.ADDED_GAME_PACKAGES] ?: emptySet()) },
            superPerfAd1Watched = unsealedSuper.ad1Watched,
            superPerfAd2Watched = unsealedSuper.ad2Watched,
            superPerfUnlocked = unsealedSuper.unlocked,
            superPerfUnlockedAtMs = unsealedSuper.unlockedAtWallMs,
            superPerfWarningAccepted = prefs[Keys.SUPER_PERF_WARNING_ACCEPTED] ?: false,
            superPerfAutoStartOnLaunch = prefs[Keys.SUPER_PERF_AUTO_START] ?: true,
            superPerfPreset = prefs[Keys.SUPER_PERF_PRESET] ?: "COMPETITIVE",
            esportsModeEnabled = prefs[Keys.ESPORTS_MODE_ENABLED] ?: false,
            esportsRestoreSnapshot = prefs[Keys.ESPORTS_RESTORE_SNAPSHOT] ?: "",
            fps60StableEnabled = prefs[Keys.FPS_60_STABLE_ENABLED] ?: false,
            fpsRestoreSnapshot = prefs[Keys.FPS_RESTORE_SNAPSHOT] ?: "",
            performanceBoostActive = prefs[Keys.PERF_BOOST_ACTIVE] ?: false,
            perfBoostRestoreSnapshot = prefs[Keys.PERF_BOOST_RESTORE_SNAPSHOT] ?: "",
            lastPerfBoostSummary = prefs[Keys.LAST_PERF_BOOST_SUMMARY] ?: "",
            frameDropProtectionEnabled = prefs[Keys.FRAME_DROP_PROTECTION] ?: true,
            frameDropAlertSnoozedUntilMs = prefs[Keys.FRAME_DROP_SNOOZE_UNTIL] ?: 0L,
            fpsOptimizationTarget = prefs[Keys.FPS_OPT_TARGET] ?: 0,
            fpsOptDisplayConsent = prefs[Keys.FPS_OPT_DISPLAY_CONSENT] ?: false,
            highFpsModeEnabled = prefs[Keys.HIGH_FPS_MODE_ENABLED] ?: false,
            highFpsTargetHz = prefs[Keys.HIGH_FPS_TARGET_HZ] ?: 60,
            crosshairColorIndex = (prefs[Keys.CROSSHAIR_COLOR_INDEX] ?: 0).coerceIn(0, CrosshairColorOption.entries.lastIndex),
            crosshairSizeDp = (prefs[Keys.CROSSHAIR_SIZE_DP] ?: 48f).coerceIn(32f, 76f),
            crosshairOpacity = (prefs[Keys.CROSSHAIR_OPACITY] ?: 0.92f).coerceIn(0.35f, 1f),
            crosshairOffsetX = (prefs[Keys.CROSSHAIR_OFFSET_X] ?: 0).coerceIn(-40, 40),
            crosshairOffsetY = (prefs[Keys.CROSSHAIR_OFFSET_Y] ?: 0).coerceIn(-40, 40),
            edgeMistouchGuard = prefs[Keys.EDGE_MISTOUCH_GUARD] ?: false,
            afkDimmerActive = prefs[Keys.AFK_DIMMER_ACTIVE] ?: false,
            footstepsBoostDb = (prefs[Keys.FOOTSTEPS_BOOST_DB] ?: 4.5f).coerceIn(0f, 8f),
            audioLimiterEnabled = prefs[Keys.AUDIO_LIMITER_ENABLED] ?: true,
            lastStorageFreedKb = prefs[Keys.LAST_STORAGE_FREED_KB] ?: 0L,
            lastStorageCleanedAtMs = prefs[Keys.LAST_STORAGE_CLEANED_AT_MS] ?: 0L,
            perGameProfilesJson = prefs[Keys.PER_GAME_PROFILES_JSON] ?: "",
            wifiLowLatencyLockEnabled = prefs[Keys.WIFI_LOW_LATENCY_LOCK] ?: false,
            preferredDnsServer = prefs[Keys.PREFERRED_DNS_SERVER] ?: "1.1.1.1",
            bandwidthGuardEnabled = prefs[Keys.BANDWIDTH_GUARD_ENABLED] ?: true,
            chargeHeatBalancerEnabled = prefs[Keys.CHARGE_HEAT_BALANCER] ?: true,
            selfThrottleInGameEnabled = prefs[Keys.SELF_THROTTLE_IN_GAME] ?: true,
            oledThermalSaverEnabled = prefs[Keys.OLED_THERMAL_SAVER] ?: false,
            oledDimStrength = (prefs[Keys.OLED_DIM_STRENGTH] ?: 0.14f).coerceIn(0.05f, 0.35f),
            touchEdgeDeadzonePx = (prefs[Keys.TOUCH_EDGE_DEADZONE_PX] ?: 12).coerceIn(0, 40),
            touchAimCurveGain = (prefs[Keys.TOUCH_AIM_CURVE_GAIN] ?: 1.15f).coerceIn(0.8f, 1.6f),
            autoShaderWarmupOnLaunch = prefs[Keys.AUTO_SHADER_WARMUP] ?: true,
            systemRefreshLockEnabled = prefs[Keys.SYS_REFRESH_LOCK_ENABLED] ?: false,
            systemRefreshLockAutoOnGame = prefs[Keys.SYS_REFRESH_LOCK_AUTO_GAME] ?: true,
            systemRefreshTargetHz = (prefs[Keys.SYS_REFRESH_TARGET_HZ] ?: 120).coerceIn(60, 144),
            systemRefreshRestoreSnapshot = prefs[Keys.SYS_REFRESH_RESTORE_SNAPSHOT] ?: "",
            overlaySurfaceVoteEnabled = prefs[Keys.OVERLAY_SURFACE_VOTE_ENABLED] ?: true,
            adpfContinuousGuardEnabled = prefs[Keys.ADPF_CONTINUOUS_GUARD_ENABLED] ?: true,
            game120HzChecklistJson = prefs[Keys.GAME_120HZ_CHECKLIST_JSON] ?: "",
            tutorialLanguage = enumOrDefault(prefs[Keys.TUTORIAL_LANGUAGE], TutorialLanguage.MYANMAR),
            hasCompletedWelcomeTutorial = prefs[Keys.HAS_COMPLETED_WELCOME_TUTORIAL] ?: false,
            hasCompletedHomeSpotlight = prefs[Keys.HAS_COMPLETED_HOME_SPOTLIGHT] ?: false,
            hasCompletedXSpaceTour = prefs[Keys.HAS_COMPLETED_XSPACE_TOUR] ?: false,
            hasVisitedXGameSpace = prefs[Keys.HAS_VISITED_XGAME_SPACE] ?: false,
            hasTestedFloatingHud = prefs[Keys.HAS_TESTED_FLOATING_HUD] ?: false,
            showStarterMissionsCard = prefs[Keys.SHOW_STARTER_MISSIONS_CARD] ?: true,
            enabledPluginIds = prefs[Keys.ENABLED_PLUGIN_IDS] ?: TurboPluginId.DEFAULT_ENABLED_IDS,
            v13AccentPreset = enumOrDefault(prefs[Keys.V13_ACCENT_PRESET], Update13AccentPreset.CRIMSON),
            v13CustomAccentHex = prefs[Keys.V13_CUSTOM_ACCENT_HEX] ?: 0xFFFF2438L,
            v13CardGlassAlpha = (prefs[Keys.V13_CARD_GLASS_ALPHA] ?: 0.86f).coerceIn(0.45f, 0.98f),
            v13GlowIntensity = (prefs[Keys.V13_GLOW_INTENSITY] ?: 0.85f).coerceIn(0f, 1.5f),
            v13GameLibraryLayout = enumOrDefault(prefs[Keys.V13_GAME_LIBRARY_LAYOUT], GameLibraryLayoutMode.CAROUSEL_3D),
            v13HapticsEnabled = prefs[Keys.V13_HAPTICS_ENABLED] ?: true,
            v13SoundPackEnabled = prefs[Keys.V13_SOUND_PACK_ENABLED] ?: true,
            v13UltraLiteUi = prefs[Keys.V13_ULTRA_LITE_UI] ?: false,
            v13FloatingPillLocked = prefs[Keys.V13_FLOATING_PILL_LOCKED] ?: false,
            v13FloatingPillOpacity = (prefs[Keys.V13_FLOATING_PILL_OPACITY] ?: 0.88f).coerceIn(0.35f, 1f),
            v13MiniTelemetryPillEnabled = prefs[Keys.V13_MINI_TELEMETRY_PILL] ?: false,
            v13AudioLatencyMode = enumOrDefault(prefs[Keys.V13_AUDIO_LATENCY_MODE], AudioRouteLatencyMode.STANDARD),
            v13CrosshairSlotsJson = prefs[Keys.V13_CROSSHAIR_SLOTS_JSON] ?: "",
            v13PerGameAutoRulesJson = prefs[Keys.V13_PER_GAME_AUTO_RULES_JSON] ?: "",
            v13PerGameCustomMetaJson = prefs[Keys.V13_PER_GAME_CUSTOM_META_JSON] ?: "",
            v13MatchReportsJson = prefs[Keys.V13_MATCH_REPORTS_JSON] ?: "",
            v13ScreenshotVaultJson = prefs[Keys.V13_SCREENSHOT_VAULT_JSON] ?: "",
            v13MobaBubbleVisible = prefs[Keys.V13_MOBA_BUBBLE_VISIBLE] ?: false,
            v14DownscaleProfilesJson = prefs[Keys.V14_DOWNSCALE_PROFILES_JSON] ?: "",
            v14RecorderQuality = enumOrDefault(prefs[Keys.V14_RECORDER_QUALITY], RecorderQuality.HD_720P),
            v14RecorderFps = enumOrDefault(prefs[Keys.V14_RECORDER_FPS], RecorderFps.FPS_30),
            v14RecorderBitrate = enumOrDefault(prefs[Keys.V14_RECORDER_BITRATE], RecorderBitrate.MBPS_10),
            v14RecorderCodec = enumOrDefault(prefs[Keys.V14_RECORDER_CODEC], RecorderVideoCodec.H264),
            v14RecorderOrientation = enumOrDefault(prefs[Keys.V14_RECORDER_ORIENTATION], RecorderOrientationLock.AUTO),
            v14RecorderCountdown = enumOrDefault(prefs[Keys.V14_RECORDER_COUNTDOWN], RecorderCountdown.OFF),
            v14RecorderFloatingPill = prefs[Keys.V14_RECORDER_FLOATING_PILL] ?: true,
            v14RecorderBookmarksJson = prefs[Keys.V14_RECORDER_BOOKMARKS_JSON] ?: "",
            v14PrivateDnsPreset = enumOrDefault(prefs[Keys.V14_PRIVATE_DNS_PRESET], PrivateDnsPreset.CLOUDFLARE),
            v14VisualFilterPreset = enumOrDefault(prefs[Keys.V14_VISUAL_FILTER_PRESET], GameVisualFilterPreset.OFF),
            v14FilterWarmth = (prefs[Keys.V14_FILTER_WARMTH] ?: 0.35f).coerceIn(0f, 1f),
            v14FilterDimmer = (prefs[Keys.V14_FILTER_DIMMER] ?: 0.0f).coerceIn(0f, 0.45f),
            v14FilterOpacity = (prefs[Keys.V14_FILTER_OPACITY] ?: 0.16f).coerceIn(0f, 0.55f),
            perfAutoRestoreOnExit = prefs[Keys.PERF_AUTO_RESTORE_ON_EXIT] ?: true,
            perfExitRestoreSnapshot = prefs[Keys.PERF_EXIT_RESTORE_SNAPSHOT] ?: "",
            perfThermalThresholdC = (prefs[Keys.PERF_THERMAL_THRESHOLD_C] ?: 42).coerceIn(39, 45),
            perfChargeDimPercent = (prefs[Keys.PERF_CHARGE_DIM_PERCENT] ?: 20).coerceIn(10, 30),
            perfPreLaunchPipelineEnabled = prefs[Keys.PERF_PRELAUNCH_PIPELINE_ENABLED] ?: true,
            perfLastPipelineSummary = prefs[Keys.PERF_LAST_PIPELINE_SUMMARY] ?: "",
            perfKeepScreenAwake = prefs[Keys.PERF_KEEP_SCREEN_AWAKE] ?: false,
            perfIdleDimEnabled = prefs[Keys.PERF_IDLE_DIM_ENABLED] ?: true,
            perfIdleDimMinutes = (prefs[Keys.PERF_IDLE_DIM_MINUTES] ?: 3).coerceIn(1, 5),
            perfSessionLogJson = prefs[Keys.PERF_SESSION_LOG_JSON] ?: "",
            profileDisplayName = prefs[Keys.PROFILE_DISPLAY_NAME] ?: "",
            profileGamerTitle = (prefs[Keys.PROFILE_GAMER_TITLE] ?: "Tactical Striker").ifBlank { "Tactical Striker" },
            profileDailyGoalMinutes = (prefs[Keys.PROFILE_DAILY_GOAL_MINUTES] ?: 120).coerceIn(15, 720),
            profileAvatarPreset = (prefs[Keys.PROFILE_AVATAR_PRESET] ?: 0).coerceIn(0, 5),
            profileAvatarUri = prefs[Keys.PROFILE_AVATAR_URI],
            profileWeeklyPlayJson = prefs[Keys.PROFILE_WEEKLY_PLAY_JSON] ?: "",
            proRefreshLockUnlockUntilMs = prefs[Keys.PRO_REFRESH_LOCK_UNLOCK_UNTIL_MS] ?: 0L,
            proAdpfGuardUnlockUntilMs = prefs[Keys.PRO_ADPF_GUARD_UNLOCK_UNTIL_MS] ?: 0L,
            gameCardVideosJson = prefs[Keys.GAME_CARD_VIDEOS_JSON] ?: "",
            lastDailyFreeClaimDateKey = prefs[Keys.LAST_DAILY_FREE_CLAIM_DATE] ?: "",
            vipActiveCached = prefs[Keys.VIP_ACTIVE_CACHED] ?: false,
            vipExpiresAtMs = prefs[Keys.VIP_EXPIRES_AT_MS] ?: 0L,
            vipLifetime = prefs[Keys.VIP_LIFETIME] ?: false,
            vipLabel = prefs[Keys.VIP_LABEL] ?: "",
            turboCoins = if (unsealedCoinWallet.tampered) 0 else unsealedCoinWallet.coinBalance,
            totalCoinsEarned = if (unsealedCoinWallet.tampered) 0 else unsealedCoinWallet.totalCoinsEarned,
            lastDailyCoinClaimDateKey = prefs[Keys.LAST_DAILY_COIN_CLAIM_DATE] ?: "",
            coinMigrationDone = prefs[Keys.COIN_MIGRATION_DONE] ?: false,
            maxPerfUnlockUntilMs = if (unsealedCoinWallet.tampered) 0L else unsealedCoinWallet.maxPerfUnlockUntilMs,
            coinVipUntilMs = if (unsealedCoinWallet.tampered) 0L else unsealedCoinWallet.coinVipUntilMs,
            coinHistoryJson = prefs[Keys.COIN_HISTORY_JSON] ?: "",
            googleSignInBonusClaimedUids = prefs[Keys.GOOGLE_SIGN_IN_BONUS_CLAIMED_UIDS] ?: emptySet(),
            firstCoinRedeemClaimedUids = prefs[Keys.FIRST_COIN_REDEEM_CLAIMED_UIDS] ?: emptySet(),
            starterPackClaimedUids = prefs[Keys.STARTER_PACK_CLAIMED_UIDS] ?: emptySet()
        )
    }

    private fun resolveGamePanelStyle(raw: String?): GamePanelStyle = when (raw) {
        null, "", "X_MODE_DOCK", "ROG_1_2_NEW", "UPDATE_1_1_DOCK", "TURBO_X_1_1" -> GamePanelStyle.TURBO_X_GAME_GENIE_1_0
        else -> enumOrDefault(raw, GamePanelStyle.TURBO_X_GAME_GENIE_1_0)
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
