package com.example.data

import androidx.compose.runtime.Immutable

enum class TutorialLanguage(val code: String, val displayLabel: String) {
    MYANMAR("MY", "မြန်မာ"),
    ENGLISH("EN", "English")
}

enum class TutorialModalType {
    NONE,
    WELCOME_ONBOARDING,
    HOME_SPOTLIGHT,
    XSPACE_TOUR,
    FLOATING_HUD_GUIDE,
    STARTER_MISSIONS,
    TUTORIAL_CENTER
}

@Immutable
data class TutorialBilingualText(
    val my: String,
    val en: String
) {
    fun resolve(language: TutorialLanguage): String =
        if (language == TutorialLanguage.MYANMAR) my else en
}

@Immutable
data class OnboardingSlide(
    val id: String,
    val stepNumber: Int,
    val badge: TutorialBilingualText,
    val title: TutorialBilingualText,
    val subtitle: TutorialBilingualText,
    val bullets: List<TutorialBilingualText>,
    val accentHex: Long
)

@Immutable
data class XSpaceTourZone(
    val id: String,
    val zoneCode: String,
    val title: TutorialBilingualText,
    val description: TutorialBilingualText,
    val highlights: List<TutorialBilingualText>,
    val accentHex: Long
)

@Immutable
data class FloatingHudGuideStep(
    val id: String,
    val tag: TutorialBilingualText,
    val title: TutorialBilingualText,
    val description: TutorialBilingualText,
    val gestureHint: TutorialBilingualText,
    val accentHex: Long
)

@Immutable
data class StarterMissionItem(
    val id: String,
    val title: TutorialBilingualText,
    val description: TutorialBilingualText,
    val actionLabel: TutorialBilingualText,
    val isCompleted: Boolean
)

@Immutable
data class ContextualTipSpec(
    val id: String,
    val title: TutorialBilingualText,
    val summary: TutorialBilingualText,
    val proTip: TutorialBilingualText
)

@Immutable
data class WhatsNewEntry(
    val version: String,
    val title: TutorialBilingualText,
    val highlights: List<TutorialBilingualText>
)

@Immutable
data class SpotlightCoachmarkStep(
    val targetId: String,
    val badge: TutorialBilingualText,
    val title: TutorialBilingualText,
    val description: TutorialBilingualText,
    val actionHint: TutorialBilingualText,
    val accentHex: Long
)

object TutorialCatalog {

    val onboardingSlides: List<OnboardingSlide> = listOf(
        OnboardingSlide(
            id = "games_booster",
            stepNumber = 1,
            badge = TutorialBilingualText("အဆင့် ၁ • GAME COCKPIT", "STEP 1 • GAME COCKPIT"),
            title = TutorialBilingualText(
                "ဂိမ်းထည့်ပြီး ၁ ချက်တည်း Boost လုပ်ပါ",
                "Add Games & Run 1-Tap Booster"
            ),
            subtitle = TutorialBilingualText(
                "သင့်ဂိမ်းတွေကို Turbo X Deck ထဲထည့်ပြီး RAM ရှင်းခြင်း၊ Background App ထိန်းချုပ်ခြင်းတို့ကို ချက်ချင်းလုပ်နိုင်ပါတယ်။",
                "Organize your games in the Turbo X Deck and clear RAM & background pressure before every match."
            ),
            bullets = listOf(
                TutorialBilingualText(
                    "+ Add Games ခလုတ်နှိပ်ပြီး ဂိမ်းများ ရွေးထည့်ပါ",
                    "Tap + Add Games to pin your favorite titles"
                ),
                TutorialBilingualText(
                    "ONE TAP ခလုတ်ဖြင့် RAM နှင့် Cache ချက်ချင်းရှင်းပါ",
                    "Tap ONE TAP to reclaim memory and trim background apps"
                ),
                TutorialBilingualText(
                    "Hold & Boost ခလုတ်ကို ဖိထားပြီး Warp Tunnel ဖြင့် ဂိမ်းဖွင့်ပါ",
                    "Hold Boost & Launch to enter with the Cyber Warp Tunnel"
                )
            ),
            accentHex = 0xFFFF2438L
        ),
        OnboardingSlide(
            id = "fps_engine",
            stepNumber = 2,
            badge = TutorialBilingualText("အဆင့် ၂ • 120HZ & ADPF", "STEP 2 • 120HZ & ADPF"),
            title = TutorialBilingualText(
                "120Hz / 144Hz FPS Engine နှင့် Hyper Lab",
                "High-FPS Lock & Hyper-Performance Lab"
            ),
            subtitle = TutorialBilingualText(
                "Screen Refresh Rate 60Hz မကျသွားစေရန် ADPF PowerHAL နှင့် Display Frame Lock များကို ချိန်ညှိနိုင်ပါတယ်။",
                "Stabilize frame pacing with ADPF PowerHAL hints, Surface frame-rate voting, and Hyper Lab tools."
            ),
            bullets = listOf(
                TutorialBilingualText(
                    "Settings → Performance တွင် Frame Rate 60/90/120/144Hz ရွေးပါ",
                    "Choose 60/90/120/144Hz targets inside Settings → Performance"
                ),
                TutorialBilingualText(
                    "Hyper Lab → 120Hz Lock တွင် Shizuku / ADB System Refresh Lock စစ်ဆေးပါ",
                    "Use Hyper Lab → 120Hz Lock for System Refresh Lock & per-game checks"
                ),
                TutorialBilingualText(
                    "Battery Saver ပိတ်ထားပြီး Game Battery ကို Unrestricted ထားပါ",
                    "Keep Battery Saver off and set your game to Unrestricted battery"
                )
            ),
            accentHex = 0xFF00E5FFL
        ),
        OnboardingSlide(
            id = "floating_hud",
            stepNumber = 3,
            badge = TutorialBilingualText("အဆင့် ၃ • IN-GAME HUD", "STEP 3 • IN-GAME HUD"),
            title = TutorialBilingualText(
                "ဂိမ်းထဲမှ Floating HUD & Pro Tools",
                "Drag-Anywhere Floating HUD & Pro Suite"
            ),
            subtitle = TutorialBilingualText(
                "ဂိမ်းကစားနေရင်း ထွက်စရာမလိုဘဲ Crosshair၊ Footsteps EQ၊ Network Ping နဲ့ Cooling Prep တွေကို ဖွင့်သုံးနိုင်ပါတယ်။",
                "Control Crosshair, Footsteps EQ, Ping Monitor, and Cooling Engine directly over your game."
            ),
            bullets = listOf(
                TutorialBilingualText(
                    "Permissions တွင် Display Over Other Apps ကို ဖွင့်ပေးပါ",
                    "Grant Display Over Other Apps permission once in Permissions"
                ),
                TutorialBilingualText(
                    "Floating Pill ကို မျက်နှာပြင်ဘေးစွန်းများသို့ Drag ဆွဲရွှေ့နိုင်ပါတယ်",
                    "Drag the floating pill to any screen corner for zero obstruction"
                ),
                TutorialBilingualText(
                    "Pro Toolkit ထဲတွင် Custom Crosshair နှင့် AFK OLED Dimmer ပါဝင်ပါတယ်",
                    "Customize Crosshair size/color and AFK OLED Battery Saver anytime"
                )
            ),
            accentHex = 0xFF00E676L
        ),
        OnboardingSlide(
            id = "xspace_cockpit",
            stepNumber = 4,
            badge = TutorialBilingualText("အဆင့် ၄ • X-GAME SPACE", "STEP 4 • X-GAME SPACE"),
            title = TutorialBilingualText(
                "X-Game Space Command Cockpit",
                "X-Game Space Tactical Dashboard"
            ),
            subtitle = TutorialBilingualText(
                "ESPORTS, COOL, MAX 120 Presets များဖြင့် စက်စွမ်းဆောင်ရည်ကို တစ်ချက်တည်း ပြောင်းလဲကစားနိုင်ပါတယ်။",
                "Switch instantly between ESPORTS, COOL, and MAX 120 profiles in a 3-zone esports cockpit."
            ),
            bullets = listOf(
                TutorialBilingualText(
                    "အောက်ခြေ Bar သို့မဟုတ် Header မှ X-Space ကို နှိပ်ဝင်ပါ",
                    "Open X-Space from the Cockpit navigation bar"
                ),
                TutorialBilingualText(
                    "ESPORTS / COOL / MAX 120 Preset များကို ၁ ချက်တည်း ရွေးချယ်ပါ",
                    "Apply ESPORTS, COOL, or MAX 120 presets with one tap"
                ),
                TutorialBilingualText(
                    "Tutorial ကို Settings → Tutorial & Guide မှ အချိန်မရွေး ပြန်ကြည့်နိုင်ပါတယ်",
                    "Replay any guide anytime from Settings → Tutorial & Guide"
                )
            ),
            accentHex = 0xFFFFB300L
        )
    )

    val xSpaceTourZones: List<XSpaceTourZone> = listOf(
        XSpaceTourZone(
            id = "left_telemetry",
            zoneCode = "ZONE 01 • LEFT PANEL",
            title = TutorialBilingualText(
                "Telemetry & Live FPS Sparkline",
                "Live Telemetry & FPS Sparkline"
            ),
            description = TutorialBilingualText(
                "CPU Mode (Energy / Balanced / Acceleration) ကို ရွေးချယ်နိုင်ပြီး CPU, RAM, အပူချိန်နဲ့ Live FPS ဂရပ်ကို တိုက်ရိုက်ကြည့်ရှုနိုင်ပါတယ်။",
                "Switch CPU Modes and monitor real-time CPU clock, RAM load, thermals, and live FPS waveform."
            ),
            highlights = listOf(
                TutorialBilingualText("CPU Mode ၃ မျိုး ချက်ချင်းပြောင်းနိုင်ခြင်း", "Instant 3-tier CPU Mode selector"),
                TutorialBilingualText("Live FPS Sparkline ဖြင့် Frame ကျမှုစစ်ဆေးခြင်း", "Real-time FPS Sparkline drop monitor"),
                TutorialBilingualText("Ping Test ခလုတ်ဖြင့် Network Latency စစ်ခြင်း", "Built-in Ping & Jitter diagnostic")
            ),
            accentHex = 0xFF00E5FFL
        ),
        XSpaceTourZone(
            id = "center_hangar",
            zoneCode = "ZONE 02 • CENTER HANGAR",
            title = TutorialBilingualText(
                "3D Hangar & Reactor Boost Launch",
                "3D Hangar Carousel & Reactor Launch"
            ),
            description = TutorialBilingualText(
                "ဂိမ်း Card များကို ဘယ်/ညာ Slide ရွေးချယ်ပြီး 120Hz Lock ဖွင့်ကာ Reactor ခလုတ်ဖြင့် Boost + Launch လုပ်နိုင်ပါတယ်။",
                "Swipe through the 3D game hangar, arm the 120Hz lock toggle, and fire the Reactor Launch button."
            ),
            highlights = listOf(
                TutorialBilingualText("Hangar 3D Carousel မှ ဂိမ်းရွေးချယ်ခြင်း", "Swipeable 3D Hangar game cards"),
                TutorialBilingualText("120Hz Quick Lock ခလုတ်ဖြင့် FPS ထိန်းခြင်း", "Direct 120Hz Quick Lock switch"),
                TutorialBilingualText("Reactor Launch နှိပ်ပြီး Boost + ဂိမ်းဖွင့်ခြင်း", "Single-tap Boost & Launch sequence")
            ),
            accentHex = 0xFFFF2438L
        ),
        XSpaceTourZone(
            id = "right_controls",
            zoneCode = "ZONE 03 • RIGHT & BOTTOM",
            title = TutorialBilingualText(
                "Quick Presets & Tactical Command Bar",
                "Instant Presets & Command Bar"
            ),
            description = TutorialBilingualText(
                "ESPORTS, COOL, MAX 120 Preset များ၊ Crosshair, Audio EQ, DND နှင့် Bottom Bar မှ Floating HUD ခလုတ်များကို ထိန်းချုပ်နိုင်ပါတယ်။",
                "Trigger ESPORTS/COOL/MAX 120 presets, FPS cycle, Crosshair, DND, and launch the Floating HUD."
            ),
            highlights = listOf(
                TutorialBilingualText("ESPORTS / COOL / MAX 120 Preset Switch", "1-Tap ESPORTS / COOL / MAX 120 presets"),
                TutorialBilingualText("Crosshair, Screen Color & Footsteps EQ", "Quick Crosshair, Color Filter & EQ toggles"),
                TutorialBilingualText("Bottom Bar မှ Floating HUD နှင့် Hyper Lab ဝင်ခြင်း", "Bottom bar shortcuts to Floating HUD & Lab")
            ),
            accentHex = 0xFF00E676L
        )
    )

    val floatingHudGuideSteps: List<FloatingHudGuideStep> = listOf(
        FloatingHudGuideStep(
            id = "drag_pill",
            tag = TutorialBilingualText("GESTURE 01 • DRAG", "GESTURE 01 • DRAG"),
            title = TutorialBilingualText(
                "Floating Pill ကို Drag ဆွဲရွှေ့ပါ",
                "Drag Floating Pill Anywhere"
            ),
            description = TutorialBilingualText(
                "ဂိမ်းကစားနေစဉ် ခလုတ်မကွယ်စေရန် Floating Pill (သို့) Edge Blade ကို လက်ဖြင့် ဖိဆွဲပြီး ကြိုက်တဲ့ထောင့်မှာ ထားနိုင်ပါတယ်။",
                "Touch and drag the Floating Pill or Edge Handle to any edge of your screen so controls stay clear."
            ),
            gestureHint = TutorialBilingualText(
                "ဖိဆွဲရွှေ့ပါ • ဘယ်/ညာ ဘေးစွန်းသို့ ကပ်နိုင်သည်",
                "Press & drag • snaps cleanly along screen edges"
            ),
            accentHex = 0xFF00E5FFL
        ),
        FloatingHudGuideStep(
            id = "expand_panel",
            tag = TutorialBilingualText("GESTURE 02 • TAP / SWIPE", "GESTURE 02 • TAP / SWIPE"),
            title = TutorialBilingualText(
                "Tap နှိပ်ပြီး Dual-Wing HUD ဖွင့်ပါ",
                "Tap to Expand Dual-Wing Panel"
            ),
            description = TutorialBilingualText(
                "Pill ကို တစ်ချက်နှိပ်ရင် Radial Wheel (သို့) Game Panel ပွင့်လာပြီး RAM Boost, Cooling, FPS Target နဲ့ Brightness/Volume တို့ကို ချိန်ညှိနိုင်ပါတယ်။",
                "Tap the pill to open the Radial Wheel or Dual-Wing HUD for RAM Boost, FPS Lock, Brightness & Volume."
            ),
            gestureHint = TutorialBilingualText(
                "၁ ချက်နှိပ် = Radial / HUD • အပြင်ဘက်နှိပ် = ပြန်ပိတ်",
                "Tap = Open Wheel / HUD • Tap outside = Minimize"
            ),
            accentHex = 0xFFFF2438L
        ),
        FloatingHudGuideStep(
            id = "pro_toggles",
            tag = TutorialBilingualText("TOOLS • PRO HUD", "TOOLS • PRO HUD"),
            title = TutorialBilingualText(
                "Crosshair, FPS Meter & AFK Dimmer",
                "Crosshair, FPS Meter & AFK Dimmer"
            ),
            description = TutorialBilingualText(
                "FPS Shooter ဂိမ်းများအတွက် Crosshair, အမှောင်ခန်းအတွက် Night Contrast, Auto-Farm အတွက် AFK OLED Dimmer များကို ချက်ချင်းဖွင့်နိုင်ပါတယ်။",
                "Enable custom Crosshair reticles, Night Vision tint, Footsteps EQ, or OLED AFK Dimmer mid-game."
            ),
            gestureHint = TutorialBilingualText(
                "Settings → Overlay Style တွင် HUD ဒီဇိုင်း ၆ မျိုး ရွေးနိုင်သည်",
                "Switch among 6 HUD skins in Settings → Overlay Style"
            ),
            accentHex = 0xFF00E676L
        ),
        FloatingHudGuideStep(
            id = "cooling_120hz",
            tag = TutorialBilingualText("STABILITY • 120HZ", "STABILITY • 120HZ"),
            title = TutorialBilingualText(
                "Frame Drop Guard & Cooling Engine",
                "Frame Drop Guard & Cooling Prep"
            ),
            description = TutorialBilingualText(
                "ဖုန်းပူလာရင် Thermal Alert ပြသပြီး 1-Tap Cooling နှိပ်ခြင်းဖြင့် Background Sync များလျှော့ချကာ FPS တည်ငြိမ်စေပါတယ်။",
                "Get thermal drop alerts and trigger 1-Tap Cooling Prep to trim background loads and keep FPS steady."
            ),
            gestureHint = TutorialBilingualText(
                "HUD ထဲမှ Drop Guard / 120Hz Lock ခလုတ်ကို ဖွင့်ထားပါ",
                "Arm Drop Guard & 120Hz Lock inside the HUD panel"
            ),
            accentHex = 0xFFFFB300L
        )
    )

    val contextualTips: Map<String, ContextualTipSpec> = mapOf(
        "pro_aim_guard" to ContextualTipSpec(
            id = "pro_aim_guard",
            title = TutorialBilingualText(
                "Crosshair & Mistouch Guard",
                "Crosshair & Mistouch Guard"
            ),
            summary = TutorialBilingualText(
                "ဂိမ်းထဲတွင် Aim ချိန်ရာ၌ တိကျစေရန် Custom Crosshair အရောင်/အရွယ်အစား ချိန်ညှိနိုင်ပြီး ဘေးစွန်း Back-Swipe မှားမနှိပ်မိအောင် Edge Guard ဖွင့်နိုင်ပါတယ်။",
                "Place an on-screen tactical reticle with adjustable size/offset and block accidental edge back-swipes during intense matches."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: Red Dot (36–44dp) နှင့် Cyan/Emerald အရောင်က မြင်ကွင်းရှင်းစေပါတယ်။",
                "Pro Tip: A 36–44dp Cyan or Emerald reticle keeps your center sight crisp without blocking targets."
            )
        ),
        "pro_audio_eq" to ContextualTipSpec(
            id = "pro_audio_eq",
            title = TutorialBilingualText(
                "Footsteps EQ & Peak Limiter",
                "Footsteps EQ & Peak Limiter"
            ),
            summary = TutorialBilingualText(
                "Android DynamicsProcessing / Equalizer ကိုအသုံးပြုပြီး ခြေသံကြိမ်နှုန်း (3.6kHz) ကို မြှင့်တင်ပေးကာ ပေါက်ကွဲသံကျယ်လွန်းခြင်းကို Limiter ဖြင့် ထိန်းပေးပါတယ်။",
                "Boosts 3.6kHz footstep frequencies via Android audio DSP while taming loud explosion peaks with a limiter."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: နားကြပ် (Headset) တပ်ကစားချိန် FPS Footsteps Mode ကို ဖွင့်ထားပါ။",
                "Pro Tip: Pair FPS Footsteps EQ with wired or low-latency headphones for clearer directional cues."
            )
        ),
        "storage_pressure" to ContextualTipSpec(
            id = "storage_pressure",
            title = TutorialBilingualText(
                "Storage & RAM Pressure Guard",
                "Storage & RAM Pressure Guard"
            ),
            summary = TutorialBilingualText(
                "Flash Storage ပြည့်ကျပ်ခြင်းနှင့် Cache များစုပုံခြင်းကြောင့် Texture Loading ထစ်ငေါ့မှု မဖြစ်စေရန် Pre-Launch Cleanup ဖြင့် ရှင်းလင်းပေးပါတယ်။",
                "Scans internal flash free headroom, ZRAM pressure, and trims redundant caches so textures stream smoothly."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: Storage Free 15% အောက်ရောက်နေရင် ဂိမ်းမဖွင့်ခင် ၁ ကြိမ် Clean လုပ်ပါ။",
                "Pro Tip: Run a quick cleanup whenever free storage drops below 15% to prevent shader stutters."
            )
        ),
        "hyper_lab_intro" to ContextualTipSpec(
            id = "hyper_lab_intro",
            title = TutorialBilingualText(
                "Hyper-Performance Lab (10 Modules)",
                "Hyper-Performance Lab (10 Modules)"
            ),
            summary = TutorialBilingualText(
                "Per-Game Profile, 120Hz System Refresh Lock, Wi-Fi Low-Latency & DNS Benchmark, 1% Low FPS & OLED Thermal Saver တို့ကို တစ်နေရာတည်းမှာ အသေးစိတ် ချိန်ညှိနိုင်ပါတယ်။",
                "Fine-tune per-game profiles, 120Hz Refresh Lock, DNS Latency Benchmark, RAM Hog Inspector, and Touch Hz Lab."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: ဂိမ်းထဲဝင်ရင် 60FPS ကျတတ်ပါက 120Hz Lock Tab ထဲက Checklist ကို စစ်ဆေးပါ။",
                "Pro Tip: If a game drops from 120Hz to 60Hz, open the 120Hz Lock tab and complete the per-game checklist."
            )
        ),
        "overlay_hud_handle" to ContextualTipSpec(
            id = "overlay_hud_handle",
            title = TutorialBilingualText(
                "Floating Pill & Edge Handle Styles",
                "Floating Pill & Edge Handle Styles"
            ),
            summary = TutorialBilingualText(
                "ဂိမ်းပေါ်တွင် ပေါ်မည့် Floating Handle (Left/Right/Top G) နှင့် Pill ပုံစံ ၄ မျိုး၊ Radial Weapon Wheel တို့ကို ကြိုက်နှစ်သက်ရာ ပြောင်းနိုင်ပါတယ်။",
                "Choose between Edge Handles, 4 Floating Pill designs, and the quick 6-sector Radial Weapon Wheel."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: Minimal Reactor Ring သို့မဟုတ် Edge Blade က မျက်နှာပြင် နေရာအနည်းဆုံး ယူပါတယ်။",
                "Pro Tip: Minimal Reactor Ring or Edge Blade keeps the cleanest view on smaller phone screens."
            )
        ),
        "overlay_panel_skins" to ContextualTipSpec(
            id = "overlay_panel_skins",
            title = TutorialBilingualText(
                "Gaming Overlay Skins (Panel 1.0 & Game Genie)",
                "Gaming Overlay Skins (Panel 1.0 & Game Genie)"
            ),
            summary = TutorialBilingualText(
                "Turbo X Panel 1.0 နှင့် Turbo X Game Genie 1.0 စတဲ့ Overlay ဒီဇိုင်း ၂ မျိုးကို စိတ်ကြိုက်ပြောင်းသုံးနိုင်ပါတယ်။ Game Genie မှာ Live CPU MHz/RAM animation ပါဝင်ပြီး Screen အပြင်ကိုနှိပ်ရုံနဲ့ အလွယ်တကူ ပိတ်နိုင်ပါတယ်။",
                "Switch live between Turbo X Panel 1.0 and Turbo X Game Genie 1.0. Game Genie features real-time CPU MHz/RAM animations, smooth scrolling tool wings, and tap-outside to dismiss."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: ဖုန်း RAM နည်းပါက Advanced → Low-RAM Overlay Mode ကို ဖွင့်ထားပါ။",
                "Pro Tip: Enable Low-RAM Overlay Mode in Advanced settings on 4GB–6GB RAM devices for snappy HUD animations."
            )
        ),
        "xspace_intro_tips" to ContextualTipSpec(
            id = "xspace_intro_tips",
            title = TutorialBilingualText(
                "X-Space Animations & Audio",
                "X-Space Animations & Cyber Audio"
            ),
            summary = TutorialBilingualText(
                "X-Game Space ဝင်ချိန် Black Hole Portal Animation နှင့် Cyber Sound Effects များကို စိတ်ကြိုက် ဖွင့်/ပိတ် ထိန်းချုပ်နိုင်ပါတယ်။",
                "Toggle the cosmic Black Hole warp intro and synthesized UI sound effects when entering X-Game Space."
            ),
            proTip = TutorialBilingualText(
                "Pro Tip: ဂိမ်းထဲ အမြန်ဆုံးဝင်ချင်ရင် X Space Black Hole Intro ကို ပိတ်ထားနိုင်ပါတယ်။",
                "Pro Tip: Turn off the Black Hole intro if you prefer instant zero-delay entry into X-Game Space."
            )
        )
    )

    val whatsNewEntries: List<WhatsNewEntry> = listOf(
        WhatsNewEntry(
            version = "v1.5",
            title = TutorialBilingualText(
                "Gamer-First Update: Turbo Coins, Free Overlay & VIP Pass",
                "Gamer-First Update: Turbo Coins, Free Overlay & VIP Pass"
            ),
            highlights = listOf(
                TutorialBilingualText(
                    "အချိန်အလိုလိုကုန်နေသည့် Countdown Time နေရာတွင် ဂိမ်းမဆော့ရင် လုံးဝမကုန်သည့် Turbo Coins စနစ်သို့ ပြောင်းလဲလိုက်ပါပြီ",
                    "Replaced the expiring countdown timer with Turbo Coins — your balance never drains while idle"
                ),
                TutorialBilingualText(
                    "Daily Free +30 Coins, ကြော်ငြာ ၁ ခု +50 Coins နှင့် Redeem Code များဖြင့် Coin Store ထဲမှ Max Perf / 120Hz Lock / VIP No-Ads Pass များကို လွတ်လပ်စွာ လဲလှယ်နိုင်ပါပြီ",
                    "Earn +30 Daily Coins, +50 per Rewarded Ad, or Redeem Codes to unlock Max Performance, 120Hz Lock, and VIP No-Ads Passes in the Coin Store"
                ),
                TutorialBilingualText(
                    "Google Account ဝင်ရင် +50 Coins (တစ်ခါ) ရမည် • ဂိမ်းဖွင့်ရင် 5 Coins • Max Performance ဖွင့်ရင် 10 Coins (VIP = Free)",
                    "Google Sign-In awards +50 Coins (one-time per account) • Game Launch: 5 Coins • Max Performance: 10 Coins (VIP = Free)"
                )
            )
        ),
        WhatsNewEntry(
            version = "v1.4.1",
            title = TutorialBilingualText(
                "Hotfix: Floating Overlay Stability & X Space Optimization",
                "Hotfix: Floating Overlay Stability & X Space Optimization"
            ),
            highlights = listOf(
                TutorialBilingualText(
                    "Game Launch လုပ်ချိန် Floating Overlay ချက်ချင်းပြန်ပျောက်သွားတဲ့ Bug ကို အပြီးသတ်ပြင်ဆင်ပေးထားပါတယ်",
                    "Fixed the bug where the floating overlay closed right after launching a game"
                ),
                TutorialBilingualText(
                    "အင်တာနက်ခဏပြတ်တောက်ချိန်နှင့် Background Error များကြောင့် Overlay မပိတ်သွားအောင် ပိုမိုတည်ငြိမ်စွာ ထိန်းချုပ်ပေးထားပါတယ်",
                    "Improved overlay resilience during brief network handoffs and runtime errors"
                ),
                TutorialBilingualText(
                    "Game Card Video နောက်ခံနှင့် Low-End ဖုန်းများအတွက် X Space Smooth Animation Optimization ပါဝင်ပါတယ်",
                    "Includes custom Game Card video backgrounds and smoother low-end X Space animations"
                )
            )
        ),
        WhatsNewEntry(
            version = "v1.4",
            title = TutorialBilingualText(
                "No-Shizuku Pro Studio: Downscale, Recorder, Net Graph & Filter",
                "No-Shizuku Pro Studio: Downscale, Recorder, Net Graph & Filter"
            ),
            highlights = listOf(
                TutorialBilingualText(
                    "#1 Per-Game Resolution Downscale Helper — Native/Target Pixel တွက်ချက်မှု၊ GPU Load သက်သာနှုန်း % နှင့် 1-Tap Copy ADB Commands (No Shizuku / No Root)",
                    "#1 Per-Game Resolution Downscale Helper with exact W×H pixel math, GPU load savings % and 1-tap copy ADB commands (No Shizuku / No Root)"
                ),
                TutorialBilingualText(
                    "#5 Built-in No-Root Screen Recorder — Video-only H.264 MP4 (720p/1080p, 30/60 FPS, 6/10/16 Mbps), Movies/TurboX သို့ တိုက်ရိုက်သိမ်းဆည်းပြီး Live REC timer ပြသခြင်း",
                    "#5 Built-in No-Root Screen Recorder (video-only H.264 MP4, 720p/1080p, 30/60 FPS, Movies/TurboX) with notification Stop control and live REC timer"
                ),
                TutorialBilingualText(
                    "#7 Live Ping & Packet-Loss Graph + Private DNS Hub — Real-time TCP/DNS probe graph, Jitter/Loss %, Cloudflare/Google/AdGuard/Quad9 DNS hostname copy & Settings shortcut",
                    "#7 Live Ping & Packet-Loss Graph with continuous TCP/DNS probing, jitter/loss metrics, Private DNS preset copy and direct system settings shortcut"
                ),
                TutorialBilingualText(
                    "#8 Touch Sampling Rate (Hz) Meter, Gyro Calibration & Sensitivity Calculator — Live touch pad Hz/ms တိုင်းတာမှု, Gyro X/Y/Z zero-drift calibrate နှင့် PUBG/CODM/MLBB/Free Fire sens calculator",
                    "#8 Real Touch Sampling Rate (Hz) Meter, Gyroscope X/Y/Z calibration & sensitivity calculator for PUBG Mobile, COD Mobile, MLBB & Free Fire"
                ),
                TutorialBilingualText(
                    "#9 Game Visual Filter & Smart Night Eye Shield — Night Vision, Enemy Contrast, Blue-Light Shield, FPS Bright Lift & Custom slider (safe alpha cap ≤ 55%)",
                    "#9 Game Visual Filter & Smart Night Eye Shield overlay (Night Vision, Enemy Contrast, Blue-Light Shield, Bright Lift & Custom sliders safely capped at 55%)"
                )
            )
        ),
        WhatsNewEntry(
            version = "v1.3",
            title = TutorialBilingualText(
                "Command Hub, Streamlined Overlays & Live Telemetry",
                "Command Hub, Streamlined Overlays & Live Telemetry"
            ),
            highlights = listOf(
                TutorialBilingualText(
                    "Turbo X 1.3 Command Hub အသစ် — Theme & RGB Accent Studio, Thermal/Charging/Network Analytics, Per-Game Auto-Rules, MOBA/BR Timers, Touch/Gyro Lab, Screenshot Vault & TX13 Backup Code",
                    "New Turbo X 1.3 Command Hub: Theme & RGB Accent Studio, Thermal/Charging/Network Analytics, Per-Game Auto-Rules, MOBA/BR Timers, Touch/Gyro Lab, Screenshot Vault & TX13 Backup Code"
                ),
                TutorialBilingualText(
                    "Turbo X Game Genie 1.0 အဆင့်မြှင့်တင်မှု — Real-time CPU MHz/RAM rail animation, TURBO X emblem, Smooth vertical scroll tool wings နှင့် Screen နှိပ်ရုံဖြင့် အလွယ်တကူ ပိတ်နိုင်ခြင်း",
                    "Upgraded Turbo X Game Genie 1.0: Real-time CPU MHz/RAM animated rails, TURBO X emblem, smooth scrolling tool wings (no 1/2 paging), and tap-outside to dismiss"
                ),
                TutorialBilingualText(
                    "Turbo X Panel 1.0 ပိုမိုရှင်းလင်းစေခြင်း — Overlay ဒီဇိုင်းကို အဓိက ၂ မျိုးတည်းဖြင့် သေသပ်အောင် ပြင်ဆင်ပြီး အလင်း/အသံ vertical bar များ ဖယ်ရှားကာ ဂိမ်းမြင်ကွင်း ပိုကျယ်စေခြင်း",
                    "Cleaner Turbo X Panel 1.0 & streamlined overlay lineup (2 focused skins) with vertical brightness/volume bars removed for a wider gameplay view"
                ),
                TutorialBilingualText(
                    "Voice Changer နှင့် Microphone Permission အပြီးတိုင် ဖယ်ရှားခြင်း — No-Root ဖုန်းများအတွက် ပိုမိုပေါ့ပါး၊ လုံခြုံပြီး အမှန်တကယ်အလုပ်လုပ်သော Feature များကိုသာ စုစည်းပေးထားခြင်း",
                    "Removed Voice Changer & Microphone permission for a lighter, safer, more honest No-Root experience"
                )
            )
        ),
        WhatsNewEntry(
            version = "v1.2",
            title = TutorialBilingualText(
                "Max Performance Mode, Plugins Hub & Low-RAM Optimization",
                "Max Performance Mode, Plugins Hub & Low-RAM Optimization"
            ),
            highlights = listOf(
                TutorialBilingualText(
                    "Performance Modes အသစ် ၄ မျိုး — Battery Save, Balanced, Performance နှင့် Turbo Time ဖြင့်ဖွင့်နိုင်သော Max Performance (NO Root / NO Shizuku)",
                    "4 Performance Modes: Battery Save, Balanced, Performance & Time-Unlocked Max Performance (No Root / No Shizuku)"
                ),
                TutorialBilingualText(
                    "Max Performance SoC Engine — ADPF CPU/GPU WorkDuration Hints, Max Hz Refresh Lock, Unbuffered Touch နှင့် Thermal Anti-Drop FPS Guard",
                    "Max Performance Engine: ADPF CPU/GPU WorkDuration Hints, Max Panel Hz, Unbuffered Touch & Thermal Anti-Drop FPS Guard"
                ),
                TutorialBilingualText(
                    "Plugins Hub, Deep Boosters ၅ မျိုး & Hyper-Performance Lab Tool ၁၀ မျိုး (RAM Sweeper, Shader Pre-Warm, 1% Low FPS & Wi-Fi Low-Latency)",
                    "Plugins Hub (5 Deep Boosters) & 10 Hyper-Performance Lab Tools including Per-Game Profiles, DNS Benchmark & Shader Warmup"
                ),
                TutorialBilingualText(
                    "App Optimization — Low-RAM ဖုန်းများတွင်ပါ App ဖွင့်ချိန်ပိုမြန်ပြီး Scroll နှင့် Gameplay ပိုမို Smooth ဖြစ်စေခြင်း",
                    "App Optimization: Faster cold startup, O(1) VSync sampling, memory-trim caching & smoother gameplay on low-RAM devices"
                )
            )
        ),
        WhatsNewEntry(
            version = "v1.1",
            title = TutorialBilingualText(
                "X-Game Space UI/UX, 120Hz Anti-Drop & Tutorial System",
                "X-Game Space UI/UX, 120Hz Anti-Drop & Tutorial System"
            ),
            highlights = listOf(
                TutorialBilingualText(
                    "X-Game Space ဒီဇိုင်းသစ် (Adaptive Game Aura, Live FPS Sparkline, Cooling Fan Dial, Hangar 3D & Presets)",
                    "Refreshed X-Game Space with Adaptive Game Aura, Live FPS Sparkline, Cooling Dial & 3D Hangar"
                ),
                TutorialBilingualText(
                    "120Hz Anti-Drop Suite (System Refresh Lock, Shizuku/ADB 120Hz Support & ADPF Guard)",
                    "120Hz Anti-Drop Suite with System Refresh Lock, Surface Vote & ADPF Continuous Guard"
                ),
                TutorialBilingualText(
                    "Floating HUD Overlay Lifecycle Fix — Android 14/15/16 များတွင် Crash မဖြစ်ဘဲ တည်ငြိမ်စွာ Run နိုင်ခြင်း",
                    "Hardened Floating Overlay Window lifecycle stability across Android 14–16 devices"
                ),
                TutorialBilingualText(
                    "မြန်မာ / English ၂ ဘာသာ Tutorial System, Starter Missions & Quick Tours",
                    "New Bilingual (MY / EN) Tutorial System with Starter Missions & Interactive Guides"
                )
            )
        )
    )

    fun buildStarterMissions(
        settings: GameTurboSettings,
        permissions: PermissionStatus
    ): List<StarterMissionItem> = listOf(
        StarterMissionItem(
            id = "mission_add_game",
            title = TutorialBilingualText(
                "၁။ သင့်ပထမဆုံးဂိမ်းကို ထည့်ပါ",
                "1. Add Your First Game"
            ),
            description = TutorialBilingualText(
                "Turbo X ဂိမ်းစာရင်းထဲသို့ အနည်းဆုံး ဂိမ်း ၁ ခု ရွေးထည့်ပါ။",
                "Pin at least 1 installed game into your Turbo X launcher deck."
            ),
            actionLabel = TutorialBilingualText("ဂိမ်းထည့်မည်", "Add Game"),
            isCompleted = settings.addedGamePackages.isNotEmpty()
        ),
        StarterMissionItem(
            id = "mission_permissions",
            title = TutorialBilingualText(
                "၂။ Core Permissions ဖွင့်ပေးပါ",
                "2. Grant Overlay or Usage Access"
            ),
            description = TutorialBilingualText(
                "Floating HUD နှင့် Auto-Boost အလုပ်လုပ်ရန် Display Over Apps (သို့) Usage Access ဖွင့်ပါ။",
                "Enable Display Over Other Apps or Usage Access so Floating HUD & Auto-Boost work."
            ),
            actionLabel = TutorialBilingualText("Permissions ဖွင့်မည်", "Permissions"),
            isCompleted = permissions.overlayGranted || permissions.usageStatsGranted
        ),
        StarterMissionItem(
            id = "mission_boost",
            title = TutorialBilingualText(
                "၃။ One-Tap Booster ၁ ကြိမ် Run ပါ",
                "3. Run 1-Tap Booster Once"
            ),
            description = TutorialBilingualText(
                "Cockpit မှ ONE TAP ခလုတ်ကို နှိပ်ပြီး RAM နှင့် Cache ရှင်းလင်းစစ်ဆေးပါ။",
                "Tap ONE TAP on the Cockpit card to reclaim memory and verify headroom."
            ),
            actionLabel = TutorialBilingualText("Boost Run မည်", "Run Boost"),
            isCompleted = settings.totalBoostCount > 0
        ),
        StarterMissionItem(
            id = "mission_xspace",
            title = TutorialBilingualText(
                "၄။ X-Game Space ထဲ ဝင်ကြည့်ပါ",
                "4. Explore X-Game Space"
            ),
            description = TutorialBilingualText(
                "3-Zone Esports Cockpit ထဲဝင်ပြီး ESPORTS / MAX 120 Preset များ စမ်းသပ်ပါ။",
                "Enter the 3-zone X-Game Space dashboard and test ESPORTS or MAX 120 presets."
            ),
            actionLabel = TutorialBilingualText("X-Space ဖွင့်မည်", "Open X-Space"),
            isCompleted = settings.hasVisitedXGameSpace || settings.hasCompletedXSpaceTour
        ),
        StarterMissionItem(
            id = "mission_hud_tools",
            title = TutorialBilingualText(
                "၅။ Floating HUD & Pro Guide စမ်းပါ",
                "5. Try Floating HUD Guide or Pro Aim"
            ),
            description = TutorialBilingualText(
                "Floating HUD Gesture Guide ကို ဖတ်ရှုပါ (သို့) Crosshair / Pro Tools စမ်းဖွင့်ပါ။",
                "Open the Floating HUD Guide or try Crosshair / Pro Toolkit settings."
            ),
            actionLabel = TutorialBilingualText("HUD Guide ကြည့်မည်", "HUD Guide"),
            isCompleted = settings.hasTestedFloatingHud ||
                settings.crosshairStyle != CrosshairStyle.NONE ||
                settings.edgeMistouchGuard
        )
    )

    val homeSpotlightSteps: List<SpotlightCoachmarkStep> = listOf(
        SpotlightCoachmarkStep(
            targetId = "one_tap_boost",
            badge = TutorialBilingualText("SPOTLIGHT 01 • MEMORY", "SPOTLIGHT 01 • MEMORY"),
            title = TutorialBilingualText(
                "ONE TAP Boost ခလုတ်",
                "1-Tap RAM & Cache Booster"
            ),
            description = TutorialBilingualText(
                "ဂိမ်းမစခင် ဒီခလုတ်ကို တစ်ချက်နှိပ်ရင် RAM နှင့် Background App များကို ချက်ချင်းရှင်းလင်းပြီး Free Memory တိုးပေးပါတယ်။",
                "Tap once before launching to reclaim RAM, purge temporary caches, and trim idle background apps."
            ),
            actionHint = TutorialBilingualText(
                "Highlight ကွက် သို့မဟုတ် Next ကို နှိပ်ပါ",
                "Tap the glowing target or Next to continue"
            ),
            accentHex = 0xFFFF2438L
        ),
        SpotlightCoachmarkStep(
            targetId = "reactor_launch",
            badge = TutorialBilingualText("SPOTLIGHT 02 • LAUNCH", "SPOTLIGHT 02 • LAUNCH"),
            title = TutorialBilingualText(
                "Reactor Launch (Tap / Hold)",
                "Reactor Launch (Tap or Hold)"
            ),
            description = TutorialBilingualText(
                "တစ်ချက်နှိပ် (Tap) ရင် ဂိမ်းတန်းဖွင့်ပေးမည်။ ဖိထား (Hold) ရင် Cyber Boost + Warp Tunnel Animation ဖြင့် ဂိမ်းထဲဝင်ပေးပါတယ်။",
                "Tap for instant launch, or press & hold to charge the full Cyber Boost & Warp Tunnel launch."
            ),
            actionHint = TutorialBilingualText(
                "Hold = Boost + Launch • Tap = Direct Play",
                "Hold = Boost + Launch • Tap = Instant Play"
            ),
            accentHex = 0xFFFFB300L
        ),
        SpotlightCoachmarkStep(
            targetId = "add_game",
            badge = TutorialBilingualText("SPOTLIGHT 03 • LIBRARY", "SPOTLIGHT 03 • LIBRARY"),
            title = TutorialBilingualText(
                "+ Add Games ခလုတ်",
                "+ Add Games Deck Button"
            ),
            description = TutorialBilingualText(
                "သင့်ဖုန်းထဲရှိ ဂိမ်းများကို Turbo X Deck ထဲသို့ ထည့်သွင်းရန် နှိပ်ပါ။ ဂိမ်းထည့်မှ Per-Game 120Hz Profile ချိန်နိုင်ပါမယ်။",
                "Add installed games into your Turbo X deck so per-game 120Hz profiles and auto-boost activate."
            ),
            actionHint = TutorialBilingualText(
                "ဂိမ်းအသစ်ထည့်/ဖြုတ်ရန် ဒီခလုတ်ကို သုံးပါ",
                "Use this button anytime to manage your games"
            ),
            accentHex = 0xFF00E5FFL
        ),
        SpotlightCoachmarkStep(
            targetId = "quick_draw_pill",
            badge = TutorialBilingualText("SPOTLIGHT 04 • QUICK DOCK", "SPOTLIGHT 04 • QUICK DOCK"),
            title = TutorialBilingualText(
                "Quick-Draw Tool Pill",
                "Quick-Draw Tactical Pill"
            ),
            description = TutorialBilingualText(
                "ဒီ Pill ကို နှိပ် (သို့) အပေါ်သို့ Drag ဆွဲလိုက်ရင် Boost, Ping Test, Floating HUD နဲ့ Pro Toolkit များကို ချက်ချင်းဖွင့်သုံးနိုင်ပါတယ်။",
                "Tap or swipe up on this pill to open instant RAM Boost, Ping Test, Floating HUD & Pro Toolkit shortcuts."
            ),
            actionHint = TutorialBilingualText(
                "Swipe Up / Tap = Tactical Drawer",
                "Swipe Up or Tap = Quick Tool Drawer"
            ),
            accentHex = 0xFF00E676L
        ),
        SpotlightCoachmarkStep(
            targetId = "x_game_space",
            badge = TutorialBilingualText("SPOTLIGHT 05 • COCKPIT", "SPOTLIGHT 05 • COCKPIT"),
            title = TutorialBilingualText(
                "X-Game Space Dashboard",
                "X-Game Space Command Cockpit"
            ),
            description = TutorialBilingualText(
                "ဒီခလုတ်မှတစ်ဆင့် Pro Gamer 3-Zone Cockpit ထဲဝင်ပြီး 3D Hangar, Cooling Fan Dial နဲ့ ESPORTS / MAX 120 Presets များ သုံးနိုင်ပါတယ်။",
                "Enter the 3-zone esports cockpit featuring the 3D Hangar, Cooling Fan Dial & 1-tap MAX 120 presets."
            ),
            actionHint = TutorialBilingualText(
                "တစ်ဆင့်ချင်း လမ်းညွှန် ပြီးဆုံးပါပြီ",
                "Spotlight tour complete — ready to play!"
            ),
            accentHex = 0xFF00E5FFL
        )
    )
}
