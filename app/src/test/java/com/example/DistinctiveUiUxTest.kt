package com.example

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.example.data.ControlPanelLayout
import com.example.data.CpuMode
import com.example.data.CrosshairStyle
import com.example.data.FloatingPillStyle
import com.example.data.GameTurboSettings
import com.example.data.HardwareTelemetry
import com.example.data.InstalledAppInfo
import com.example.data.StorageRamHealthSnapshot
import com.example.data.TelemetryHistorySample
import com.example.ui.components.CyberWarpLaunchOverlay
import com.example.ui.components.EsportsTurbineRotor
import com.example.ui.components.HoldToBoostLaunchButton
import com.example.ui.components.InteractiveSpinReactorDial
import com.example.ui.components.LiveTelemetrySparklineCard
import com.example.ui.components.MechaParallaxHudBackground
import com.example.ui.components.PerspectiveGameDeck
import com.example.ui.components.QuickDrawGesturePill
import com.example.ui.components.QuickDrawToolDockSheet
import com.example.ui.components.RadialWeaponWheelOverlay
import com.example.ui.components.RadialWheelSector
import com.example.ui.components.SmartFloatingTriggerPill
import com.example.ui.components.ThermalZoneBadge
import com.example.ui.components.computeThermalAmbientState
import com.example.ui.components.deriveGameAccentColor
import com.example.ui.components.rememberGyroParallaxOffset
import com.example.ui.screens.ControlPanelSettingSection
import com.example.ui.theme.CrimsonTurbo
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.TurboGameXTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DistinctiveUiUxTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `1_interactive_spin_reactor_dial_cycles_cpu_modes_on_tap`() {
        var mode by mutableStateOf(CpuMode.ENERGY_SAVING)

        composeTestRule.setContent {
            TurboGameXTheme {
                InteractiveSpinReactorDial(
                    glowColor = ElectricCyan,
                    secondaryColor = CrimsonTurbo,
                    cpuMode = mode,
                    actualFps = 120,
                    cpuFreqMHz = 2850,
                    ramUsedPercent = 48,
                    animatePulse = false,
                    onSelectCpuMode = { mode = it },
                    modifier = Modifier.size(180.dp)
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("spin_reactor_dial").assertIsDisplayed().performClick()
        assertEquals(CpuMode.BALANCED, mode)

        composeTestRule.onNodeWithTag("spin_reactor_dial").performClick()
        assertEquals(CpuMode.ACCELERATION, mode)

        composeTestRule.onNodeWithTag("spin_reactor_dial").performClick()
        assertEquals(CpuMode.MAX_PERFORMANCE, mode)

        composeTestRule.onNodeWithTag("spin_reactor_dial").performClick()
        assertEquals(CpuMode.ENERGY_SAVING, mode)
    }

    @Test
    fun `2_perspective_game_deck_and_per_game_accent_derivation`() {
        val redBitmap = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(240, 20, 40))
        }.asImageBitmap()
        val blueBitmap = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.rgb(20, 140, 245))
        }.asImageBitmap()

        val redAccent = deriveGameAccentColor("com.game.red", redBitmap, ElectricCyan)
        val blueAccent = deriveGameAccentColor("com.game.blue", blueBitmap, ElectricCyan)
        assertTrue(redAccent.red > redAccent.blue)
        assertTrue(blueAccent.blue > blueAccent.red)
        assertNotEquals(redAccent, blueAccent)

        var selectedPkg by mutableStateOf("com.game.one")
        val games = listOf(
            InstalledAppInfo("com.game.one", "Apex Legends", "1.0", isSystemApp = false),
            InstalledAppInfo("com.game.two", "Genshin Impact", "4.8", isSystemApp = false)
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                PerspectiveGameDeck(
                    games = games,
                    selectedPackage = selectedPkg,
                    accentColor = CrimsonTurbo,
                    peekAppIcon = { null },
                    loadAppIconAsync = { null },
                    onSelectGame = { selectedPkg = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("perspective_game_deck").assertIsDisplayed()
        composeTestRule.onNodeWithTag("deck_card_com.game.two").assertIsDisplayed().performClick()
        assertEquals("com.game.two", selectedPkg)
    }

    @Test
    fun `3_radial_weapon_wheel_overlay_renders_all_6_sectors_and_dispatches_actions`() {
        val clickedSectors = mutableListOf<RadialWheelSector>()
        var openedFullHud = false
        var dismissed = false

        composeTestRule.setContent {
            TurboGameXTheme {
                RadialWeaponWheelOverlay(
                    settings = GameTurboSettings(frameRateTarget = 90, turboXMode = true),
                    telemetry = HardwareTelemetry(actualFps = 90, batteryTempCelsius = 35.5f),
                    isCoolingActive = true,
                    accentColor = CrimsonTurbo,
                    onSectorClick = { clickedSectors.add(it) },
                    onOpenFullPanel = { openedFullHud = true },
                    onDismiss = { dismissed = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("radial_wheel_overlay").assertIsDisplayed()
        RadialWheelSector.entries.forEach { sector ->
            composeTestRule.onNodeWithTag("wheel_sector_${sector.name}").assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("wheel_sector_BOOST").performClick()
        composeTestRule.onNodeWithTag("wheel_sector_COOLING").performClick()
        assertEquals(listOf(RadialWheelSector.BOOST, RadialWheelSector.COOLING), clickedSectors)

        composeTestRule.onNodeWithTag("wheel_open_full_hud").assertIsDisplayed().performClick()
        assertTrue(openedFullHud)

        composeTestRule.onNodeWithTag("wheel_dismiss_btn").assertIsDisplayed().performClick()
        assertTrue(dismissed)
    }

    @Test
    fun `4_and_7_mecha_hud_parallax_and_thermal_ambient_zones`() {
        val coolAmbient = computeThermalAmbientState(32.5f, CpuMode.BALANCED, CrimsonTurbo)
        assertEquals("ICE COOL", coolAmbient.zoneLabel)
        assertEquals(ElectricCyan, coolAmbient.primaryGlow)

        val warmAmbient = computeThermalAmbientState(38.2f, CpuMode.BALANCED, CrimsonTurbo)
        assertEquals("WARM LOAD", warmAmbient.zoneLabel)
        assertEquals(CyberAmber, warmAmbient.primaryGlow)

        val hotAmbient = computeThermalAmbientState(43.0f, CpuMode.ACCELERATION, CrimsonTurbo)
        assertEquals("OVERDRIVE HOT", hotAmbient.zoneLabel)
        assertEquals(CrimsonTurbo, hotAmbient.primaryGlow)

        composeTestRule.setContent {
            TurboGameXTheme {
                val gyroOffset = rememberGyroParallaxOffset(enabled = true)
                Box(modifier = Modifier.fillMaxSize()) {
                    MechaParallaxHudBackground(
                        ambient = hotAmbient,
                        parallaxOffset = gyroOffset,
                        animateVisuals = false
                    )
                    ThermalZoneBadge(ambient = hotAmbient, tempCelsius = 43.0f)
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("mecha_hud_canvas").assertIsDisplayed()
        composeTestRule.onNodeWithTag("thermal_zone_badge").assertIsDisplayed()
        composeTestRule.onNodeWithText("OVERDRIVE HOT • 43.0°C").assertIsDisplayed()
    }

    @Test
    fun `6a_smart_floating_trigger_pill_renders_all_4_styles_and_handles_gestures`() {
        var currentStyle by mutableStateOf(FloatingPillStyle.DYNAMIC_PILL)
        var tapped = false
        var longPressed = false

        composeTestRule.setContent {
            TurboGameXTheme {
                SmartFloatingTriggerPill(
                    style = currentStyle,
                    layout = ControlPanelLayout.RIGHT_EDGE_MENU,
                    telemetry = HardwareTelemetry(actualFps = 120, cpuFreqMHz = 2900, batteryTempCelsius = 34f),
                    settings = GameTurboSettings(lowRamOverlayMode = true),
                    accentColor = ElectricCyan,
                    onPrimaryTap = { tapped = true },
                    onOpenFullPanel = { longPressed = true },
                    onDrag = { _, _ -> }
                )
            }
        }
        composeTestRule.waitForIdle()

        FloatingPillStyle.entries.forEach { style ->
            currentStyle = style
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("floating_pill_${style.name}").assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("floating_pill_DOT_RING").performClick()
        assertTrue(tapped)
        composeTestRule.onNodeWithTag("floating_pill_DOT_RING").performTouchInput { longClick() }
        assertTrue(longPressed)
    }

    @Test
    fun `6b_settings_control_panel_selects_pill_style_and_radial_wheel`() {
        var currentStyle by mutableStateOf(FloatingPillStyle.DYNAMIC_PILL)
        var radialEnabled by mutableStateOf(true)

        composeTestRule.setContent {
            TurboGameXTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ControlPanelSettingSection(
                        selectedLayout = ControlPanelLayout.RIGHT_EDGE_MENU,
                        onSelectLayout = {},
                        selectedPillStyle = currentStyle,
                        onSelectPillStyle = { currentStyle = it },
                        radialWheelEnabled = radialEnabled,
                        onToggleRadialWheel = { radialEnabled = it }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("floating_pill_style_EDGE_BLADE").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(FloatingPillStyle.EDGE_BLADE, currentStyle)

        composeTestRule.onNodeWithTag("toggle_radial_wheel").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(false, radialEnabled)
    }

    @Test
    fun `8_esports_turbine_rotor_and_live_sparkline_telemetry_card`() {
        val samples = listOf(
            TelemetryHistorySample(1800, 33.2f, 60, 16.6f),
            TelemetryHistorySample(2400, 34.0f, 90, 11.1f),
            TelemetryHistorySample(2950, 34.8f, 120, 8.3f)
        )

        composeTestRule.setContent {
            TurboGameXTheme {
                LiveTelemetrySparklineCard(
                    samples = samples,
                    currentTelemetry = HardwareTelemetry(
                        cpuFreqMHz = 2950,
                        batteryTempCelsius = 34.8f,
                        actualFps = 120,
                        frameTimeMs = 8.3f
                    ),
                    accentColor = EmeraldBright,
                    isTurboOrCooling = true,
                    animateVisuals = false
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("live_telemetry_sparkline_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("esports_turbine_rotor").assertIsDisplayed()
        composeTestRule.onNodeWithText("TURBINE TELEMETRY WAVEFORM").assertIsDisplayed()
        composeTestRule.onNodeWithText("120 FPS • 2950 MHz • 34.8°C").assertIsDisplayed()
    }

    @Test
    fun `9_hold_to_boost_button_and_quick_draw_tool_dock_sheet`() {
        var instantCount = 0
        var holdBoostCount = 0
        var dockVisible by mutableStateOf(false)
        var boostedRam = false

        composeTestRule.setContent {
            TurboGameXTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    HoldToBoostLaunchButton(
                        accentColor = CrimsonTurbo,
                        accentDeep = CrimsonTurbo,
                        onInstantLaunch = { instantCount++ },
                        onHoldBoostAndLaunch = { holdBoostCount++ }
                    )
                    QuickDrawGesturePill(
                        accentColor = ElectricCyan,
                        onOpenQuickDock = { dockVisible = true }
                    )
                    QuickDrawToolDockSheet(
                        visible = dockVisible,
                        settings = GameTurboSettings(),
                        storageHealth = StorageRamHealthSnapshot(storageFreeGb = 32.4f),
                        accentColor = ElectricCyan,
                        onDismiss = { dockVisible = false },
                        onBoostRam = { boostedRam = true },
                        onRunPingTest = {},
                        onToggleOverlay = {},
                        onOpenProStudio = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("start_play_button").assertIsDisplayed().performClick()
        assertEquals(1, instantCount)

        composeTestRule.onNodeWithTag("quick_draw_dock_trigger").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("quick_draw_tool_dock_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText("QUICK-DRAW TACTICAL DOCK").assertIsDisplayed()
        composeTestRule.onNodeWithText("One Tap Boost").performClick()
        composeTestRule.waitForIdle()
        assertTrue(boostedRam)
        assertEquals(false, dockVisible)
    }

    @Test
    fun `10_cyber_warp_launch_overlay_displays_0_6s_warp_tunnel`() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            TurboGameXTheme {
                CyberWarpLaunchOverlay(
                    gameName = "PUBG Mobile",
                    cpuModeLabel = "ACCELERATION",
                    glowColor = CrimsonTurbo
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(120)

        composeTestRule.onNodeWithTag("cyber_warp_launch_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("TURBO X WARP ENGAGED").assertIsDisplayed()
        composeTestRule.onNodeWithText("Launching PUBG Mobile • ACCELERATION").assertIsDisplayed()
        composeTestRule.onNodeWithText("0.6s Hyper-Boost Tunnel").assertIsDisplayed()
    }
}
