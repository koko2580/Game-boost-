package com.example

import android.app.Activity
import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.ads.UnityAdsManager
import com.example.ads.isRobolectricEnvironment
import com.example.voice.VoiceEngineCoordinator
import java.util.concurrent.CopyOnWriteArraySet

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class TurboGameApplication :
    Application(),
    DefaultLifecycleObserver,
    Application.ActivityLifecycleCallbacks {

    companion object {
        private val _isForegroundAppFlow = MutableStateFlow(false)
        val isForegroundAppFlow = _isForegroundAppFlow.asStateFlow()
    }

    lateinit var unityAdsManager: UnityAdsManager
        private set
    lateinit var voiceCoordinator: VoiceEngineCoordinator
        private set

    private var currentMainActivity: Activity? = null
    private var wentToBackground: Boolean = false
    private var activeResumedCount: Int = 0
    private val memoryTrimListeners = CopyOnWriteArraySet<(Int) -> Unit>()

    fun registerMemoryTrimListener(listener: (Int) -> Unit) {
        memoryTrimListeners.add(listener)
    }

    fun unregisterMemoryTrimListener(listener: (Int) -> Unit) {
        memoryTrimListeners.remove(listener)
    }

    override fun onCreate() {
        super<Application>.onCreate()
        unityAdsManager = UnityAdsManager(this)
        voiceCoordinator = VoiceEngineCoordinator(this)
        if (!isRobolectricEnvironment()) {
            registerActivityLifecycleCallbacks(this)
            ProcessLifecycleOwner.get().lifecycle.addObserver(this)
            Handler(Looper.getMainLooper()).postDelayed({
                if (activeResumedCount > 0) {
                    Looper.myQueue().addIdleHandler {
                        if (activeResumedCount > 0) {
                            unityAdsManager.initialize()
                        }
                        false
                    }
                }
            }, 6_000L)
        }
    }

    override fun onTrimMemory(level: Int) {
        super<Application>.onTrimMemory(level)
        if (::voiceCoordinator.isInitialized && level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL) {
            runCatching {
                voiceCoordinator.applyThermalOrMemoryThrottle(
                    temperatureCelsius = 0f,
                    ramPercent = 95,
                    memoryCritical = true
                )
            }
        }
        memoryTrimListeners.forEach { listener ->
            runCatching { listener(level) }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onLowMemory() {
        @Suppress("DEPRECATION")
        super<Application>.onLowMemory()
        onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL)
    }

    override fun onStart(owner: LifecycleOwner) {
        super<DefaultLifecycleObserver>.onStart(owner)
        if (!wentToBackground) return
        wentToBackground = false
        val activity = currentMainActivity ?: return
        unityAdsManager.showForegroundAdIfAvailable(activity)
    }

    override fun onStop(owner: LifecycleOwner) {
        super<DefaultLifecycleObserver>.onStop(owner)
        wentToBackground = true
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (activity is MainActivity) {
            currentMainActivity = activity
        }
    }

    override fun onActivityStarted(activity: Activity) {
        if (activity is MainActivity && !unityAdsManager.isShowingFullScreenAd) {
            currentMainActivity = activity
        }
    }

    override fun onActivityResumed(activity: Activity) {
        if (activity is MainActivity && !unityAdsManager.isShowingFullScreenAd) {
            currentMainActivity = activity
        }
        activeResumedCount += 1
        _isForegroundAppFlow.value = true
    }

    override fun onActivityPaused(activity: Activity) {
        activeResumedCount = (activeResumedCount - 1).coerceAtLeast(0)
        if (activeResumedCount == 0) {
            _isForegroundAppFlow.value = false
        }
    }

    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) {
        if (currentMainActivity === activity) {
            currentMainActivity = null
        }
    }
}
