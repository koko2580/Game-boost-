package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.example.R
import com.example.TurboGameApplication
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.TextMuted
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

object UnityAdUnitIds {
    const val DEFAULT_BANNER_PLACEMENT = "Banner_Android"
    const val DEFAULT_INTERSTITIAL_PLACEMENT = "Interstitial_Android"
    const val DEFAULT_REWARDED_PLACEMENT = "Rewarded_Android"

    fun isValidGameId(gameId: String): Boolean {
        val trimmed = gameId.trim()
        return trimmed.isNotEmpty() &&
            !trimmed.startsWith("YOUR_", ignoreCase = true) &&
            trimmed.all { it.isDigit() }
    }

    fun isTestMode(isDebug: Boolean = BuildConfig.DEBUG): Boolean = isDebug
}

object AdLoadPolicy {
    const val ERROR_CODE_NETWORK = 1
    const val ERROR_CODE_NO_FILL = 2
    const val ERROR_CODE_THROTTLE = 3
    const val ERROR_CODE_TIMEOUT = 4
    const val ERROR_CODE_INTERNAL = 5

    private val THROTTLE_BACKOFF_MS = longArrayOf(30_000L, 60_000L, 90_000L)
    private val STANDARD_BACKOFF_MS = longArrayOf(15_000L, 30_000L, 60_000L, 120_000L)
    private val REWARDED_BACKOFF_MS = longArrayOf(2_500L, 5_000L, 10_000L, 20_000L, 35_000L)
    const val SSL_CIRCUIT_BREAKER_MS = 60_000L

    fun isSslOrWebViewError(errorMessage: String?): Boolean {
        val lower = errorMessage?.lowercase().orEmpty()
        return lower.contains("ssl") ||
            lower.contains("handshake") ||
            lower.contains("cert") ||
            lower.contains("trust anchor") ||
            lower.contains("javascriptengine") ||
            lower.contains("webview") ||
            lower.contains("err_cert")
    }

    fun isThrottleError(errorCode: Int, errorMessage: String?): Boolean {
        val lower = errorMessage?.lowercase().orEmpty()
        return errorCode == ERROR_CODE_THROTTLE ||
            lower.contains("too many") ||
            lower.contains("wait a few seconds") ||
            lower.contains("recently failed") ||
            lower.contains("rate limit")
    }

    fun computeBackoffMs(
        errorCode: Int,
        errorMessage: String?,
        consecutiveFailures: Int,
        isRewarded: Boolean = false
    ): Long {
        if (isSslOrWebViewError(errorMessage)) {
            return SSL_CIRCUIT_BREAKER_MS
        }
        val index = (consecutiveFailures - 1).coerceAtLeast(0)
        return when {
            isThrottleError(errorCode, errorMessage) ->
                THROTTLE_BACKOFF_MS[index.coerceAtMost(THROTTLE_BACKOFF_MS.lastIndex)]
            isRewarded ->
                REWARDED_BACKOFF_MS[index.coerceAtMost(REWARDED_BACKOFF_MS.lastIndex)]
            else ->
                STANDARD_BACKOFF_MS[index.coerceAtMost(STANDARD_BACKOFF_MS.lastIndex)]
        }
    }

    fun sanitizeUserErrorMessage(errorCode: Int, errorMessage: String?): String {
        val lower = errorMessage?.lowercase().orEmpty()
        return when {
            isSslOrWebViewError(errorMessage) ->
                "Ad server TLS blocked by network or DNS. Switch network or disable ad blocker."
            isThrottleError(errorCode, errorMessage) ->
                "Ad server is warming up. Auto-retrying shortly..."
            errorCode == ERROR_CODE_NO_FILL || lower.contains("no fill") || lower.contains("no_fill") ->
                "Ad inventory is busy right now. Retrying automatically..."
            errorCode == ERROR_CODE_NETWORK || lower.contains("network") || lower.contains("timeout") ->
                "Connection unstable while loading ad. Retrying shortly..."
            else ->
                "Ad is temporarily unavailable. Please wait a moment."
        }
    }
}

class UnityAdsManager(private val appContext: Context) {

    companion object {
        private const val TAG = "UnityAdsManager"
        private const val FOREGROUND_AD_COOLDOWN_MS = 600_000L // 10 minutes between foreground interstitials
        private const val INTERSTITIAL_COOLDOWN_MS = 240_000L // 4 minutes between Interstitials
        private const val MAX_AUTO_RETRIES = 3
        private const val MAX_REWARDED_AUTO_RETRIES = 8
        private const val MAX_INIT_AUTO_RETRIES = 4
        private const val INIT_TIMEOUT_GUARD_MS = 15_000L
        private const val REWARDED_LOAD_TIMEOUT_MS = 18_000L
        private const val REWARDED_KEEP_WARM_MIN_INTERVAL_MS = 15_000L
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val bgScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val gameId: String by lazy {
        runCatching { appContext.getString(R.string.unity_game_id).trim() }
            .getOrDefault("")
    }

    private val bannerPlacement: String by lazy {
        runCatching { appContext.getString(R.string.unity_banner_placement).trim() }
            .getOrDefault(UnityAdUnitIds.DEFAULT_BANNER_PLACEMENT)
            .ifEmpty { UnityAdUnitIds.DEFAULT_BANNER_PLACEMENT }
    }

    private val interstitialPlacement: String by lazy {
        runCatching { appContext.getString(R.string.unity_interstitial_placement).trim() }
            .getOrDefault(UnityAdUnitIds.DEFAULT_INTERSTITIAL_PLACEMENT)
            .ifEmpty { UnityAdUnitIds.DEFAULT_INTERSTITIAL_PLACEMENT }
    }

    private val rewardedPlacement: String by lazy {
        runCatching { appContext.getString(R.string.unity_rewarded_placement).trim() }
            .getOrDefault(UnityAdUnitIds.DEFAULT_REWARDED_PLACEMENT)
            .ifEmpty { UnityAdUnitIds.DEFAULT_REWARDED_PLACEMENT }
    }

    @Volatile
    private var isInitialized = false

    private val isInitializing = AtomicBoolean(false)

    @Volatile
    private var tlsBlockedUntilElapsedMs = 0L

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    private val _adHostHealthy = MutableStateFlow(false)
    val adHostHealthy: StateFlow<Boolean> = _adHostHealthy.asStateFlow()

    @Volatile
    private var pendingInterstitialLoad = false

    @Volatile
    private var pendingRewardedLoad = false

    private var interstitialLoaded = false
    private var isLoadingInterstitial = false
    private var interstitialFailures = 0
    private var interstitialNextAllowedElapsedMs = 0L
    private var interstitialRetryRunnable: Runnable? = null
    private var lastInterstitialShownMs: Long = 0L
    private var lastForegroundAdShownMs: Long = 0L
    private var suppressForegroundAdUntilMs: Long = 0L

    private var initFailures = 0
    private var initRetryRunnable: Runnable? = null

    private var rewardedLoaded = false
    private var rewardedFailures = 0
    private var rewardedNextAllowedElapsedMs = 0L
    private var rewardedRetryRunnable: Runnable? = null
    private var rewardedCountdownRunnable: Runnable? = null
    private var rewardedLoadTimeoutRunnable: Runnable? = null
    private var lastEnsureWarmElapsedMs = 0L
    private val pendingRewardedCallbacks = mutableListOf<() -> Unit>()

    private var bannerFailures = 0
    private var bannerNextAllowedElapsedMs = 0L

    private val _rewardedAdReady = MutableStateFlow(false)
    val rewardedAdReady: StateFlow<Boolean> = _rewardedAdReady.asStateFlow()

    private val _rewardedAdLoading = MutableStateFlow(false)
    val rewardedAdLoading: StateFlow<Boolean> = _rewardedAdLoading.asStateFlow()

    private val _rewardedAdError = MutableStateFlow<String?>(null)
    val rewardedAdError: StateFlow<String?> = _rewardedAdError.asStateFlow()

    private val _rewardedCooldownSeconds = MutableStateFlow(0)
    val rewardedCooldownSeconds: StateFlow<Int> = _rewardedCooldownSeconds.asStateFlow()

    @Volatile
    var isShowingFullScreenAd: Boolean = false
        private set

    fun bannerPlacementId(): String = bannerPlacement

    fun initialize(userInitiated: Boolean = false) {
        if (isInitialized || isRobolectricEnvironment()) return
        if (isEmulatorEnvironment() && !userInitiated) {
            _rewardedAdLoading.value = false
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (now < tlsBlockedUntilElapsedMs && !userInitiated) {
            _rewardedAdLoading.value = false
            return
        }
        if (userInitiated) {
            tlsBlockedUntilElapsedMs = 0L
            initRetryRunnable?.let { mainHandler.removeCallbacks(it) }
            initRetryRunnable = null
        }

        if (!UnityAdUnitIds.isValidGameId(gameId)) {
            _adHostHealthy.value = false
            mainHandler.post {
                _rewardedAdLoading.value = false
                _rewardedAdError.value = "Unity Game ID not configured yet — ads paused."
            }
            return
        }

        if (!isInitializing.compareAndSet(false, true)) return

        bgScope.launch {
            val networkOk = isNetworkAvailable()
            if (!networkOk) {
                isInitializing.set(false)
                _rewardedAdLoading.value = false
                return@launch
            }
            val webViewReady = hasUsableWebView() && runCatching { UnityAds.isSupported }.getOrDefault(false)
            if (!webViewReady) {
                isInitializing.set(false)
                _adHostHealthy.value = false
                tlsBlockedUntilElapsedMs = SystemClock.elapsedRealtime() + AdLoadPolicy.SSL_CIRCUIT_BREAKER_MS
                _rewardedAdLoading.value = false
                _rewardedAdError.value = "Ad services unavailable on this device."
                return@launch
            }

            val startInitOnMain = Runnable {
                var handoffToAsyncSdkCallback = false
                try {
                    if (isInitialized || UnityAds.isInitialized) {
                        isInitialized = true
                        isInitializing.set(false)
                        _adHostHealthy.value = true
                        _isSdkInitialized.value = true
                        scheduleInitialAdLoads()
                        return@Runnable
                    }

                    val initTimeoutGuard = Runnable {
                        if (!isInitialized) {
                            isInitializing.set(false)
                        }
                    }
                    mainHandler.postDelayed(initTimeoutGuard, INIT_TIMEOUT_GUARD_MS)
                    handoffToAsyncSdkCallback = true

                    UnityAds.initialize(
                        appContext,
                        gameId,
                        UnityAdUnitIds.isTestMode(),
                        object : IUnityAdsInitializationListener {
                            override fun onInitializationComplete() {
                                mainHandler.removeCallbacks(initTimeoutGuard)
                                initRetryRunnable?.let { mainHandler.removeCallbacks(it) }
                                initRetryRunnable = null
                                initFailures = 0
                                isInitialized = true
                                isInitializing.set(false)
                                _adHostHealthy.value = true
                                _isSdkInitialized.value = true
                                if (BuildConfig.DEBUG) Log.d(TAG, "UnityAds initialized (testMode=${UnityAdUnitIds.isTestMode()})")
                                scheduleInitialAdLoads()
                            }

                            override fun onInitializationFailed(
                                error: UnityAds.UnityAdsInitializationError?,
                                message: String?
                            ) {
                                mainHandler.removeCallbacks(initTimeoutGuard)
                                isInitializing.set(false)
                                initFailures++
                                val isSsl = AdLoadPolicy.isSslOrWebViewError(message)
                                if (isSsl) {
                                    markSslOrWebViewCircuitBreaker(message)
                                } else {
                                    _adHostHealthy.value = false
                                    mainHandler.post {
                                        _rewardedAdLoading.value = false
                                        _rewardedAdError.value = AdLoadPolicy.sanitizeUserErrorMessage(
                                            AdLoadPolicy.ERROR_CODE_INTERNAL,
                                            message
                                        )
                                    }
                                    if (initFailures <= MAX_INIT_AUTO_RETRIES) {
                                        val retryDelayMs = 4_000L * initFailures
                                        initRetryRunnable?.let { mainHandler.removeCallbacks(it) }
                                        val retry = Runnable { initialize(userInitiated = false) }
                                        initRetryRunnable = retry
                                        mainHandler.postDelayed(retry, retryDelayMs)
                                    }
                                }
                                if (BuildConfig.DEBUG) {
                                    Log.w(TAG, "UnityAds init failed: $error ($message)")
                                }
                            }
                        }
                    )
                } catch (t: Throwable) {
                    handoffToAsyncSdkCallback = false
                    if (BuildConfig.DEBUG) Log.e(TAG, "UnityAds init exception", t)
                    _rewardedAdLoading.value = false
                } finally {
                    if (!handoffToAsyncSdkCallback) {
                        isInitializing.set(false)
                    }
                }
            }

            mainHandler.post {
                if (userInitiated) {
                    startInitOnMain.run()
                } else {
                    Looper.myQueue().addIdleHandler {
                        startInitOnMain.run()
                        false
                    }
                }
            }
        }
    }

    private fun scheduleInitialAdLoads() {
        mainHandler.post {
            pendingRewardedLoad = false
            // Always prioritize preloading the rewarded ad immediately so it is ready on first tap.
            loadRewardedAd()

            pendingInterstitialLoad = false
            mainHandler.postDelayed({ loadInterstitialAd() }, 5_000L)
        }
    }

    fun onNetworkConnected() {
        if (isRobolectricEnvironment() || isEmulatorEnvironment()) return
        tlsBlockedUntilElapsedMs = 0L
        bannerFailures = 0
        bannerNextAllowedElapsedMs = 0L
        rewardedFailures = 0
        rewardedNextAllowedElapsedMs = 0L
        initFailures = 0
        if (!isInitialized) {
            initialize(userInitiated = false)
        } else {
            _adHostHealthy.value = true
            mainHandler.post {
                loadRewardedAd()
                mainHandler.postDelayed({ loadInterstitialAd() }, 3_000L)
            }
        }
    }

    fun ensureRewardedAdReady(forceEvenIfThrottled: Boolean = false) {
        if (isRobolectricEnvironment() || rewardedLoaded || _rewardedAdLoading.value) return
        if (isEmulatorEnvironment() && !forceEvenIfThrottled) return
        if (!UnityAdUnitIds.isValidGameId(gameId)) return
        val now = SystemClock.elapsedRealtime()
        if (!forceEvenIfThrottled && (now - lastEnsureWarmElapsedMs) < REWARDED_KEEP_WARM_MIN_INTERVAL_MS) {
            return
        }
        lastEnsureWarmElapsedMs = now
        if (!_isSdkInitialized.value) {
            pendingRewardedLoad = true
            initialize(userInitiated = forceEvenIfThrottled)
            return
        }
        if (!_adHostHealthy.value && isNetworkAvailable()) {
            _adHostHealthy.value = true
        }
        if (forceEvenIfThrottled) {
            forceReloadRewardedAd()
        } else if (now >= rewardedNextAllowedElapsedMs && now >= tlsBlockedUntilElapsedMs) {
            // Reset exhausted failure count once cooldown has passed so ads keep warming automatically.
            if (rewardedFailures >= MAX_REWARDED_AUTO_RETRIES) {
                rewardedFailures = 0
            }
            loadRewardedAd()
        }
    }

    private fun hasUsableWebView(): Boolean = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WebView.getCurrentWebViewPackage() != null
        } else {
            true
        }
    }.getOrDefault(false)

    private fun markSslOrWebViewCircuitBreaker(errorMessage: String?) {
        _adHostHealthy.value = false
        tlsBlockedUntilElapsedMs = SystemClock.elapsedRealtime() + AdLoadPolicy.SSL_CIRCUIT_BREAKER_MS
        bannerNextAllowedElapsedMs = tlsBlockedUntilElapsedMs
        rewardedNextAllowedElapsedMs = tlsBlockedUntilElapsedMs
        interstitialNextAllowedElapsedMs = tlsBlockedUntilElapsedMs
        _rewardedAdError.value = AdLoadPolicy.sanitizeUserErrorMessage(
            AdLoadPolicy.ERROR_CODE_NETWORK,
            errorMessage
        )
    }

    fun suppressForegroundAdTemporarily(durationMs: Long = 90_000L) {
        suppressForegroundAdUntilMs = System.currentTimeMillis() + durationMs
    }

    fun isNetworkAvailable(): Boolean {
        if (isRobolectricEnvironment()) return true
        return runCatching {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@runCatching true
            val network = cm.activeNetwork ?: return@runCatching false
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
            // Check INTERNET rather than strict VALIDATED so VPNs and mobile carriers don't block ad preloads.
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(true)
    }

    // region Banner Throttle Helpers
    fun canAttemptBannerLoad(): Boolean {
        if (isRobolectricEnvironment()) return false
        if (!_isSdkInitialized.value || !_adHostHealthy.value) return false
        if (!isNetworkAvailable()) return false
        val now = SystemClock.elapsedRealtime()
        return now >= tlsBlockedUntilElapsedMs && now >= bannerNextAllowedElapsedMs
    }

    fun recordBannerSuccess() {
        bannerFailures = 0
        bannerNextAllowedElapsedMs = 0L
    }

    fun recordBannerFailure(errorMessage: String?) {
        bannerFailures++
        if (AdLoadPolicy.isSslOrWebViewError(errorMessage)) {
            markSslOrWebViewCircuitBreaker(errorMessage)
        }
        val backoff = AdLoadPolicy.computeBackoffMs(
            AdLoadPolicy.ERROR_CODE_INTERNAL,
            errorMessage,
            bannerFailures
        )
        bannerNextAllowedElapsedMs = SystemClock.elapsedRealtime() + backoff
        if (BuildConfig.DEBUG) {
            Log.w("UnityAdsBannerBar", "Banner paused ${backoff / 1000}s after error: $errorMessage")
        }
    }
    // endregion

    // region Interstitial & Foreground Return Ad
    fun loadInterstitialAd() {
        if (isRobolectricEnvironment() || isLoadingInterstitial || interstitialLoaded) return
        if (!_isSdkInitialized.value) {
            pendingInterstitialLoad = true
            initialize()
            return
        }
        if (!_adHostHealthy.value || !isNetworkAvailable()) return
        val now = SystemClock.elapsedRealtime()
        if (now < tlsBlockedUntilElapsedMs || now < interstitialNextAllowedElapsedMs) return

        isLoadingInterstitial = true
        runCatching {
            UnityAds.load(
                interstitialPlacement,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String?) {
                        isLoadingInterstitial = false
                        interstitialLoaded = true
                        interstitialFailures = 0
                        interstitialNextAllowedElapsedMs = 0L
                        interstitialRetryRunnable?.let { mainHandler.removeCallbacks(it) }
                        interstitialRetryRunnable = null
                        if (BuildConfig.DEBUG) Log.d(TAG, "Unity Interstitial loaded: $placementId")
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String?,
                        error: UnityAds.UnityAdsLoadError?,
                        message: String?
                    ) {
                        isLoadingInterstitial = false
                        interstitialLoaded = false
                        interstitialFailures++
                        val mappedCode = mapUnityLoadError(error)
                        val isSslError = AdLoadPolicy.isSslOrWebViewError(message)
                        if (isSslError) {
                            markSslOrWebViewCircuitBreaker(message)
                        }
                        val backoff = AdLoadPolicy.computeBackoffMs(mappedCode, message, interstitialFailures)
                        interstitialNextAllowedElapsedMs = SystemClock.elapsedRealtime() + backoff
                        if (BuildConfig.DEBUG) {
                            Log.w(TAG, "Unity Interstitial deferred ${backoff / 1000}s ($error: $message)")
                        }
                        if (!isSslError && interstitialFailures <= MAX_AUTO_RETRIES) {
                            interstitialRetryRunnable?.let { mainHandler.removeCallbacks(it) }
                            val runnable = Runnable { loadInterstitialAd() }
                            interstitialRetryRunnable = runnable
                            mainHandler.postDelayed(runnable, backoff)
                        }
                    }
                }
            )
        }.onFailure {
            isLoadingInterstitial = false
            interstitialLoaded = false
        }
    }

    fun showInterstitialIfReady(activity: Activity, onComplete: () -> Unit = {}) {
        if (isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) {
            onComplete()
            return
        }
        val now = System.currentTimeMillis()
        if (now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS) {
            onComplete()
            return
        }
        if (!interstitialLoaded || !_isSdkInitialized.value) {
            loadInterstitialAd()
            onComplete()
            return
        }

        interstitialLoaded = false
        isShowingFullScreenAd = true
        UnityAds.show(
            activity,
            interstitialPlacement,
            UnityAdsShowOptions(),
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    isShowingFullScreenAd = false
                    loadInterstitialAd()
                    onComplete()
                }

                override fun onUnityAdsShowStart(placementId: String?) {
                    isShowingFullScreenAd = true
                }

                override fun onUnityAdsShowClick(placementId: String?) = Unit

                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    isShowingFullScreenAd = false
                    val finishedAt = System.currentTimeMillis()
                    lastInterstitialShownMs = finishedAt
                    lastForegroundAdShownMs = finishedAt
                    loadInterstitialAd()
                    onComplete()
                }
            }
        )
    }

    fun showForegroundAdIfAvailable(activity: Activity, onComplete: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        if (isShowingFullScreenAd ||
            activity.isFinishing ||
            activity.isDestroyed ||
            now < suppressForegroundAdUntilMs ||
            now - lastForegroundAdShownMs < FOREGROUND_AD_COOLDOWN_MS ||
            now - lastInterstitialShownMs < INTERSTITIAL_COOLDOWN_MS
        ) {
            onComplete()
            return
        }
        if (!interstitialLoaded || !_isSdkInitialized.value) {
            loadInterstitialAd()
            onComplete()
            return
        }
        showInterstitialIfReady(activity, onComplete)
    }

    fun delayNextInterstitial() {
        lastInterstitialShownMs = System.currentTimeMillis()
    }
    // endregion

    // region Rewarded Ad
    private fun startRewardedCooldownTicker() {
        rewardedCountdownRunnable?.let { mainHandler.removeCallbacks(it) }
        val ticker = object : Runnable {
            override fun run() {
                val remMs = rewardedNextAllowedElapsedMs - SystemClock.elapsedRealtime()
                if (remMs > 0L) {
                    _rewardedCooldownSeconds.value = ((remMs + 999L) / 1000L).toInt()
                    mainHandler.postDelayed(this, 1000L)
                } else {
                    _rewardedCooldownSeconds.value = 0
                    rewardedCountdownRunnable = null
                }
            }
        }
        rewardedCountdownRunnable = ticker
        ticker.run()
    }

    private fun clearRewardedTimers() {
        rewardedRetryRunnable?.let { mainHandler.removeCallbacks(it) }
        rewardedRetryRunnable = null
        rewardedCountdownRunnable?.let { mainHandler.removeCallbacks(it) }
        rewardedCountdownRunnable = null
        rewardedLoadTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        rewardedLoadTimeoutRunnable = null
        _rewardedCooldownSeconds.value = 0
    }

    private fun flushPendingRewardedCallbacks() {
        val callbacks = synchronized(pendingRewardedCallbacks) {
            if (pendingRewardedCallbacks.isEmpty()) return
            pendingRewardedCallbacks.toList().also { pendingRewardedCallbacks.clear() }
        }
        callbacks.forEach { cb -> runCatching { cb() } }
    }

    private fun clearPendingRewardedCallbacks() {
        synchronized(pendingRewardedCallbacks) {
            pendingRewardedCallbacks.clear()
        }
    }

    fun forceReloadRewardedAd(onLoadedCallback: (() -> Unit)? = null) {
        if (isRobolectricEnvironment()) return
        if (onLoadedCallback != null) {
            if (rewardedLoaded) {
                onLoadedCallback()
                return
            }
            synchronized(pendingRewardedCallbacks) {
                pendingRewardedCallbacks.add(onLoadedCallback)
            }
        }
        rewardedNextAllowedElapsedMs = 0L
        tlsBlockedUntilElapsedMs = 0L
        rewardedFailures = 0
        clearRewardedTimers()
        if (_rewardedAdLoading.value && _isSdkInitialized.value) {
            // Already actively loading; arm timeout watchdog so it cannot stall.
            armRewardedLoadTimeoutWatchdog()
            return
        }
        if (!_isSdkInitialized.value) {
            pendingRewardedLoad = true
            _rewardedAdLoading.value = true
            _rewardedAdError.value = null
            initialize(userInitiated = true)
            return
        }
        loadRewardedAd()
    }

    private fun armRewardedLoadTimeoutWatchdog() {
        rewardedLoadTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        val watchdog = Runnable {
            if (!rewardedLoaded && _rewardedAdLoading.value) {
                _rewardedAdLoading.value = false
                rewardedFailures++
                clearPendingRewardedCallbacks()
                val backoffMs = AdLoadPolicy.computeBackoffMs(
                    AdLoadPolicy.ERROR_CODE_TIMEOUT,
                    "Load timed out",
                    rewardedFailures,
                    isRewarded = true
                )
                rewardedNextAllowedElapsedMs = SystemClock.elapsedRealtime() + backoffMs
                _rewardedAdError.value = AdLoadPolicy.sanitizeUserErrorMessage(
                    AdLoadPolicy.ERROR_CODE_TIMEOUT,
                    "timeout"
                )
                startRewardedCooldownTicker()
                if (rewardedFailures <= MAX_REWARDED_AUTO_RETRIES) {
                    val retry = Runnable { loadRewardedAd() }
                    rewardedRetryRunnable = retry
                    mainHandler.postDelayed(retry, backoffMs + 250L)
                }
            }
        }
        rewardedLoadTimeoutRunnable = watchdog
        mainHandler.postDelayed(watchdog, REWARDED_LOAD_TIMEOUT_MS)
    }

    fun loadRewardedAd(onLoadedCallback: (() -> Unit)? = null) {
        if (isRobolectricEnvironment()) return
        if (rewardedLoaded) {
            _rewardedAdReady.value = true
            _rewardedAdLoading.value = false
            _rewardedAdError.value = null
            clearRewardedTimers()
            onLoadedCallback?.invoke()
            flushPendingRewardedCallbacks()
            return
        }
        if (onLoadedCallback != null) {
            synchronized(pendingRewardedCallbacks) {
                pendingRewardedCallbacks.add(onLoadedCallback)
            }
        }
        if (_rewardedAdLoading.value) return

        val now = SystemClock.elapsedRealtime()
        if (now < tlsBlockedUntilElapsedMs) {
            _rewardedAdLoading.value = false
            clearPendingRewardedCallbacks()
            if (_rewardedAdError.value.isNullOrBlank()) {
                _rewardedAdError.value =
                    "Ad server TLS blocked by network or DNS. Switch network or disable ad blocker."
            }
            return
        }

        if (!UnityAdUnitIds.isValidGameId(gameId)) {
            _rewardedAdLoading.value = false
            clearPendingRewardedCallbacks()
            _rewardedAdError.value = "Unity Game ID not configured yet — ads paused."
            return
        }

        if (!_isSdkInitialized.value) {
            if (isEmulatorEnvironment()) {
                _rewardedAdLoading.value = false
                clearPendingRewardedCallbacks()
                return
            }
            pendingRewardedLoad = true
            _rewardedAdLoading.value = true
            _rewardedAdError.value = null
            initialize(userInitiated = false)
            return
        }

        if (!isNetworkAvailable()) {
            _rewardedAdLoading.value = false
            clearPendingRewardedCallbacks()
            _rewardedAdError.value = "Connect to Wi-Fi or mobile data to load ad."
            return
        }

        if (!_adHostHealthy.value) {
            _adHostHealthy.value = true
        }

        if (now < rewardedNextAllowedElapsedMs) {
            val remainingSec = ((rewardedNextAllowedElapsedMs - now + 999L) / 1000L).toInt()
            _rewardedCooldownSeconds.value = remainingSec
            _rewardedAdLoading.value = false
            if (_rewardedAdError.value.isNullOrBlank()) {
                _rewardedAdError.value = "Ad server is warming up. Auto-retrying shortly..."
            }
            startRewardedCooldownTicker()
            return
        }

        _rewardedAdLoading.value = true
        _rewardedAdError.value = null
        armRewardedLoadTimeoutWatchdog()

        runCatching {
            UnityAds.load(
                rewardedPlacement,
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String?) {
                        mainHandler.post {
                            rewardedLoaded = true
                            rewardedFailures = 0
                            rewardedNextAllowedElapsedMs = 0L
                            clearRewardedTimers()
                            _rewardedAdReady.value = true
                            _rewardedAdLoading.value = false
                            _rewardedAdError.value = null
                            if (BuildConfig.DEBUG) Log.d(TAG, "Unity Rewarded loaded: $placementId")
                            flushPendingRewardedCallbacks()
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String?,
                        error: UnityAds.UnityAdsLoadError?,
                        message: String?
                    ) {
                        mainHandler.post {
                            rewardedLoadTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
                            rewardedLoadTimeoutRunnable = null
                            rewardedLoaded = false
                            rewardedFailures++
                            clearPendingRewardedCallbacks()
                            val mappedCode = mapUnityLoadError(error)
                            val isSslError = AdLoadPolicy.isSslOrWebViewError(message)
                            if (isSslError) {
                                markSslOrWebViewCircuitBreaker(message)
                            }
                            val backoffMs = AdLoadPolicy.computeBackoffMs(
                                mappedCode,
                                message,
                                rewardedFailures,
                                isRewarded = true
                            )
                            rewardedNextAllowedElapsedMs = SystemClock.elapsedRealtime() + backoffMs
                            _rewardedAdReady.value = false
                            _rewardedAdLoading.value = false
                            _rewardedAdError.value = AdLoadPolicy.sanitizeUserErrorMessage(mappedCode, message)
                            startRewardedCooldownTicker()
                            if (BuildConfig.DEBUG) {
                                Log.w(TAG, "Unity Rewarded deferred ${backoffMs / 1000}s ($error: $message)")
                            }

                            if (!isSslError && rewardedFailures <= MAX_REWARDED_AUTO_RETRIES) {
                                rewardedRetryRunnable?.let { mainHandler.removeCallbacks(it) }
                                val runnable = Runnable { loadRewardedAd() }
                                rewardedRetryRunnable = runnable
                                mainHandler.postDelayed(runnable, backoffMs + 250L)
                            }
                        }
                    }
                }
            )
        }.onFailure { err ->
            rewardedLoadTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
            rewardedLoadTimeoutRunnable = null
            rewardedLoaded = false
            clearPendingRewardedCallbacks()
            _rewardedAdReady.value = false
            _rewardedAdLoading.value = false
            _rewardedAdError.value = AdLoadPolicy.sanitizeUserErrorMessage(
                AdLoadPolicy.ERROR_CODE_INTERNAL,
                err.message
            )
        }
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onClosedWithoutReward: () -> Unit,
        onNotReady: () -> Unit
    ) {
        if (isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) {
            onNotReady()
            return
        }
        if (!rewardedLoaded || !_isSdkInitialized.value) {
            _rewardedAdReady.value = false
            ensureRewardedAdReady(forceEvenIfThrottled = true)
            onNotReady()
            return
        }

        rewardedLoaded = false
        _rewardedAdReady.value = false
        isShowingFullScreenAd = true

        UnityAds.show(
            activity,
            rewardedPlacement,
            UnityAdsShowOptions(),
            object : IUnityAdsShowListener {
                override fun onUnityAdsShowFailure(
                    placementId: String?,
                    error: UnityAds.UnityAdsShowError?,
                    message: String?
                ) {
                    isShowingFullScreenAd = false
                    rewardedFailures = 0
                    rewardedNextAllowedElapsedMs = 0L
                    _rewardedAdError.value = "Unable to display ad right now. Reloading next ad..."
                    mainHandler.post { loadRewardedAd() }
                    onClosedWithoutReward()
                }

                override fun onUnityAdsShowStart(placementId: String?) {
                    isShowingFullScreenAd = true
                }

                override fun onUnityAdsShowClick(placementId: String?) = Unit

                override fun onUnityAdsShowComplete(
                    placementId: String?,
                    state: UnityAds.UnityAdsShowCompletionState?
                ) {
                    isShowingFullScreenAd = false
                    val finishedAt = System.currentTimeMillis()
                    lastForegroundAdShownMs = finishedAt
                    lastInterstitialShownMs = finishedAt
                    // Immediately preload the next rewarded ad with zero backoff so back-to-back views are instant.
                    rewardedFailures = 0
                    rewardedNextAllowedElapsedMs = 0L
                    mainHandler.post { loadRewardedAd() }
                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                        onRewardEarned()
                    } else {
                        onClosedWithoutReward()
                    }
                }
            }
        )
    }

    private fun mapUnityLoadError(error: UnityAds.UnityAdsLoadError?): Int = when (error) {
        UnityAds.UnityAdsLoadError.TIMEOUT -> AdLoadPolicy.ERROR_CODE_TIMEOUT
        UnityAds.UnityAdsLoadError.NO_FILL -> AdLoadPolicy.ERROR_CODE_NO_FILL
        UnityAds.UnityAdsLoadError.INVALID_ARGUMENT,
        UnityAds.UnityAdsLoadError.INITIALIZE_FAILED,
        UnityAds.UnityAdsLoadError.INTERNAL_ERROR -> AdLoadPolicy.ERROR_CODE_INTERNAL
        null -> AdLoadPolicy.ERROR_CODE_INTERNAL
    }
    // endregion
}

fun isRobolectricEnvironment(): Boolean =
    Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

fun isEmulatorEnvironment(): Boolean {
    if (isRobolectricEnvironment()) return false
    val fp = Build.FINGERPRINT.lowercase()
    val model = Build.MODEL.lowercase()
    val product = Build.PRODUCT.lowercase()
    val hw = Build.HARDWARE.lowercase()
    val brand = Build.BRAND.lowercase()
    val device = Build.DEVICE.lowercase()
    return hw.contains("ranchu") ||
        hw.contains("goldfish") ||
        hw.contains("cuttlefish") ||
        fp.startsWith("generic") ||
        fp.contains("emulator") ||
        model.contains("emulator") ||
        model.contains("android sdk built for") ||
        model.contains("sdk_gphone") ||
        product.contains("sdk_gphone") ||
        product.contains("emulator") ||
        product.contains("vbox") ||
        (brand.startsWith("generic") && device.startsWith("generic"))
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun UnityAdsBannerBar(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    allowAdLoad: Boolean = true
) {
    val containerHeight = if (compact) 52.dp else 54.dp
    if (LocalInspectionMode.current || isRobolectricEnvironment() || isEmulatorEnvironment() || !allowAdLoad) {
        BannerDockPlaceholder(modifier, containerHeight)
        return
    }

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val unityAdsManager = remember(context) {
        (context.applicationContext as? TurboGameApplication)?.unityAdsManager
    }
    val sdkReady by (unityAdsManager?.isSdkInitialized ?: remember { MutableStateFlow(false) })
        .collectAsState()
    val hostHealthy by (unityAdsManager?.adHostHealthy ?: remember { MutableStateFlow(false) })
        .collectAsState()

    var bannerStabilized by remember(allowAdLoad, sdkReady, hostHealthy) { mutableStateOf(false) }
    LaunchedEffect(allowAdLoad, sdkReady, hostHealthy) {
        bannerStabilized = false
        if (allowAdLoad && sdkReady && hostHealthy) {
            delay(2_200L)
            withFrameNanos { }
            withFrameNanos { }
            bannerStabilized = true
        }
    }

    if (activity == null || !sdkReady || !hostHealthy || !bannerStabilized) {
        BannerDockPlaceholder(modifier, containerHeight)
        return
    }

    val placementId = remember(unityAdsManager) {
        unityAdsManager?.bannerPlacementId() ?: UnityAdUnitIds.DEFAULT_BANNER_PLACEMENT
    }

    var bannerView by remember(activity, placementId) { mutableStateOf<BannerView?>(null) }
    var bannerLoaded by remember(activity, placementId) { mutableStateOf(false) }
    var retryAttempt by remember(activity, placementId) { mutableIntStateOf(0) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    LaunchedEffect(activity, placementId, bannerStabilized) {
        if (bannerStabilized && bannerView == null) {
            withFrameNanos { }
            awaitUnityBannerMainIdle()
            val created = runCatching {
                BannerView(activity, placementId, UnityBannerSize(320, 50)).apply {
                    listener = object : BannerView.Listener() {
                        override fun onBannerLoaded(bannerAdView: BannerView?) {
                            bannerLoaded = true
                            unityAdsManager?.recordBannerSuccess()
                        }

                        override fun onBannerFailedToLoad(
                            bannerAdView: BannerView?,
                            errorInfo: BannerErrorInfo?
                        ) {
                            bannerLoaded = false
                            unityAdsManager?.recordBannerFailure(errorInfo?.errorMessage)
                            if (retryAttempt < 3) {
                                retryAttempt += 1
                            }
                        }
                    }
                }
            }.getOrNull()
            bannerView = created
        }
    }

    val activeBanner = bannerView
    if (activeBanner == null) {
        BannerDockPlaceholder(modifier, containerHeight)
        return
    }

    Box(
        modifier = modifier
            .testTag("unity_banner_container")
            .fillMaxWidth()
            .height(containerHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(MidnightSurface.copy(alpha = 0.94f))
            .border(1.dp, CyberBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!bannerLoaded) {
            Text("Sponsored Banner", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }

        LaunchedEffect(sdkReady, hostHealthy, activeBanner, retryAttempt) {
            if (sdkReady && hostHealthy && !bannerLoaded) {
                if (retryAttempt > 0) {
                    delay(15_000L * retryAttempt)
                } else {
                    withFrameNanos { }
                    delay(280L)
                    awaitUnityBannerMainIdle()
                }
                val allowed = unityAdsManager?.canAttemptBannerLoad() ?: false
                if (allowed && !bannerLoaded) {
                    runCatching { activeBanner.load() }
                        .onFailure { err ->
                            unityAdsManager?.recordBannerFailure(err.message)
                        }
                }
            }
        }

        DisposableEffect(activeBanner) {
            onDispose {
                runCatching {
                    (activeBanner.parent as? ViewGroup)?.removeView(activeBanner)
                }
                mainHandler.postDelayed({
                    Looper.myQueue().addIdleHandler {
                        runCatching { activeBanner.destroy() }
                        false
                    }
                }, 1_600L)
            }
        }

        key(activeBanner) {
            AndroidView(
                factory = { activeBanner },
                modifier = Modifier
                    .width(320.dp)
                    .height(50.dp)
            )
        }
    }
}

private suspend fun awaitUnityBannerMainIdle() {
    suspendCancellableCoroutine { cont ->
        val queue = Looper.myQueue()
        val handler = android.os.MessageQueue.IdleHandler {
            if (cont.isActive) cont.resume(Unit)
            false
        }
        queue.addIdleHandler(handler)
        cont.invokeOnCancellation {
            runCatching { queue.removeIdleHandler(handler) }
        }
    }
}

@Composable
private fun BannerDockPlaceholder(
    modifier: Modifier = Modifier,
    height: Dp = 54.dp
) {
    Box(
        modifier = modifier
            .testTag("unity_banner_container")
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(12.dp))
            .background(MidnightSurface.copy(alpha = 0.92f))
            .border(1.dp, CyberBorder.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("Sponsored Banner", style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}
