package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.savedstate.findViewTreeSavedStateRegistryOwner
import androidx.test.core.app.ApplicationProvider
import com.example.data.ControlPanelLayout
import com.example.data.GameTurboPreferencesRepository
import com.example.data.SystemHardwareController
import com.example.service.GameOverlayService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.shadows.ShadowSettings

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GameOverlayServiceLifecycleTest {

    @Test
    fun `attachOverlayWindows attaches FrameLayout hudContainer and ComposeView with ViewTree owners`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ShadowSettings.setCanDrawOverlays(true)
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNet = cm.activeNetwork
        if (activeNet != null) {
            val caps = ShadowNetworkCapabilities.newInstance()
            Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            Shadows.shadowOf(cm).setNetworkCapabilities(activeNet, caps)
        }

        val controller = Robolectric.buildService(GameOverlayService::class.java)
        val service = controller.get()

        // Initialize minimal fields required by attachOverlayWindows without launching infinite loops
        GameOverlayService::class.java.getDeclaredField("windowManager").apply {
            isAccessible = true
            set(service, service.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
        }
        GameOverlayService::class.java.getDeclaredField("repo").apply {
            isAccessible = true
            set(service, GameTurboPreferencesRepository(context.applicationContext))
        }
        val hw = SystemHardwareController(context.applicationContext)
        GameOverlayService::class.java.getDeclaredField("hardware").apply {
            isAccessible = true
            set(service, hw)
        }
        GameOverlayService::class.java.getDeclaredField("overlayPerfController").apply {
            isAccessible = true
            set(service, com.example.data.GamingOverlayPerfController(hw))
        }
        GameOverlayService::class.java.getDeclaredField("storageCleaner").apply {
            isAccessible = true
            set(service, com.example.data.StoragePressureCleaner(context.applicationContext, hw))
        }

        val attachMethod = GameOverlayService::class.java.getDeclaredMethod("attachOverlayWindows").apply {
            isAccessible = true
        }
        val attached = attachMethod.invoke(service) as Boolean
        assertTrue(attached)

        try {
            val hudContainer = GameOverlayService::class.java.getDeclaredField("hudPassThroughView").run {
                isAccessible = true
                get(service) as? FrameLayout
            }
            val ctrlView = GameOverlayService::class.java.getDeclaredField("controlView").run {
                isAccessible = true
                get(service) as? ComposeView
            }

            assertNotNull(hudContainer)
            assertNotNull(ctrlView)
            assertEquals(2, hudContainer!!.childCount)

            val childCompose = hudContainer.getChildAt(1) as ComposeView
            // Verify root FrameLayout (checked by WindowRecomposer onAttachedToWindow) and child ComposeView both have ViewTree owners
            assertNotNull(hudContainer.findViewTreeLifecycleOwner())
            assertNotNull(hudContainer.findViewTreeViewModelStoreOwner())
            assertNotNull(hudContainer.findViewTreeSavedStateRegistryOwner())
            assertNotNull(childCompose.findViewTreeLifecycleOwner())
            assertNotNull(ctrlView!!.findViewTreeLifecycleOwner())
            assertNotNull(ctrlView.findViewTreeViewModelStoreOwner())
            assertNotNull(ctrlView.findViewTreeSavedStateRegistryOwner())
        } finally {
            controller.destroy()
            assertFalse(GameOverlayService.isRunning)
        }
    }

    @Test
    fun `expanding compact dock sets bottom-anchored responsive width window leaving upper gameplay unobstructed`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ShadowSettings.setCanDrawOverlays(true)
        val controller = Robolectric.buildService(GameOverlayService::class.java)
        val service = controller.get()

        GameOverlayService::class.java.getDeclaredField("windowManager").apply {
            isAccessible = true
            set(service, service.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
        }
        GameOverlayService::class.java.getDeclaredField("repo").apply {
            isAccessible = true
            set(service, GameTurboPreferencesRepository(context.applicationContext))
        }
        val hw = SystemHardwareController(context.applicationContext)
        GameOverlayService::class.java.getDeclaredField("hardware").apply {
            isAccessible = true
            set(service, hw)
        }
        GameOverlayService::class.java.getDeclaredField("overlayPerfController").apply {
            isAccessible = true
            set(service, com.example.data.GamingOverlayPerfController(hw))
        }
        GameOverlayService::class.java.getDeclaredField("storageCleaner").apply {
            isAccessible = true
            set(service, com.example.data.StoragePressureCleaner(context.applicationContext, hw))
        }

        val attachMethod = GameOverlayService::class.java.getDeclaredMethod("attachOverlayWindows").apply {
            isAccessible = true
        }
        assertTrue(attachMethod.invoke(service) as Boolean)

        try {
            val toggleMethod = GameOverlayService::class.java.getDeclaredMethod(
                "toggleExpanded",
                Boolean::class.javaPrimitiveType,
                ControlPanelLayout::class.java
            ).apply { isAccessible = true }
            toggleMethod.invoke(service, true, ControlPanelLayout.LEFT_EDGE_SWIPE)

            val lp = GameOverlayService::class.java.getDeclaredField("controlLayoutParams").run {
                isAccessible = true
                get(service) as? WindowManager.LayoutParams
            }
            assertNotNull(lp)
            assertEquals(WindowManager.LayoutParams.MATCH_PARENT, lp!!.width)
            assertEquals(WindowManager.LayoutParams.MATCH_PARENT, lp.height)
            assertTrue((lp.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) != 0)
        } finally {
            controller.destroy()
        }
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h412dp")
    fun `expanding overlay in landscape uses full-screen tap-outside window`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ShadowSettings.setCanDrawOverlays(true)
        val controller = Robolectric.buildService(GameOverlayService::class.java)
        val service = controller.get()

        GameOverlayService::class.java.getDeclaredField("windowManager").apply {
            isAccessible = true
            set(service, service.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
        }
        GameOverlayService::class.java.getDeclaredField("repo").apply {
            isAccessible = true
            set(service, GameTurboPreferencesRepository(context.applicationContext))
        }
        val hw = SystemHardwareController(context.applicationContext)
        GameOverlayService::class.java.getDeclaredField("hardware").apply {
            isAccessible = true
            set(service, hw)
        }
        GameOverlayService::class.java.getDeclaredField("overlayPerfController").apply {
            isAccessible = true
            set(service, com.example.data.GamingOverlayPerfController(hw))
        }
        GameOverlayService::class.java.getDeclaredField("storageCleaner").apply {
            isAccessible = true
            set(service, com.example.data.StoragePressureCleaner(context.applicationContext, hw))
        }

        val attachMethod = GameOverlayService::class.java.getDeclaredMethod("attachOverlayWindows").apply {
            isAccessible = true
        }
        assertTrue(attachMethod.invoke(service) as Boolean)

        try {
            val toggleMethod = GameOverlayService::class.java.getDeclaredMethod(
                "toggleExpanded",
                Boolean::class.javaPrimitiveType,
                ControlPanelLayout::class.java
            ).apply { isAccessible = true }
            toggleMethod.invoke(service, true, ControlPanelLayout.LEFT_EDGE_SWIPE)

            val lp = GameOverlayService::class.java.getDeclaredField("controlLayoutParams").run {
                isAccessible = true
                get(service) as? WindowManager.LayoutParams
            }
            assertNotNull(lp)
            assertEquals(WindowManager.LayoutParams.MATCH_PARENT, lp!!.width)
            assertEquals(WindowManager.LayoutParams.MATCH_PARENT, lp.height)
            assertTrue((lp.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) != 0)
        } finally {
            controller.destroy()
        }
    }

    @Test
    fun `shouldStopForExpiredTurboTime ignores unloaded default zero expiry and stops only when loaded and expired`() {
        val now = 1_766_700_000_000L
        // Before initial DataStore emission completes, latestSettings has default 0L — must NOT stop service.
        assertFalse(
            GameOverlayService.shouldStopForExpiredTurboTime(
                settingsLoaded = false,
                expiresAtMs = 0L,
                nowMs = now
            )
        )
        // Once settings load with an active future expiry — must keep service running.
        assertFalse(
            GameOverlayService.shouldStopForExpiredTurboTime(
                settingsLoaded = true,
                expiresAtMs = now + 60_000L,
                nowMs = now
            )
        )
        // Once settings load and turbo time is expired — must stop service.
        assertTrue(
            GameOverlayService.shouldStopForExpiredTurboTime(
                settingsLoaded = true,
                expiresAtMs = now - 1L,
                nowMs = now
            )
        )
        assertTrue(
            GameOverlayService.shouldStopForExpiredTurboTime(
                settingsLoaded = true,
                expiresAtMs = 0L,
                nowMs = now
            )
        )
    }
}
