package com.example.firebase

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HardwareTelemetry
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CloudConfigStreamState {
    data object Loading : CloudConfigStreamState
    data class Success(val config: RemoteAppConfig?) : CloudConfigStreamState
    data class Error(val message: String) : CloudConfigStreamState
}

class TurboCloudSessionViewModel(
    private val repository: TurboCloudRepository,
    val user: CloudUserSummary
) : ViewModel() {

    private val _sessionMeta = MutableStateFlow(
        CloudSyncUiState(
            firebaseAvailable = true,
            user = user
        )
    )
    val sessionMeta: StateFlow<CloudSyncUiState> = _sessionMeta.asStateFlow()

    private val inFlightGrantIds = mutableSetOf<String>()
    private val creditedGrantIds = mutableSetOf<String>()
    private var grantsJob: Job? = null
    private var bugReportsJob: Job? = null
    private var vipJob: Job? = null
    private var lastAutoHeartbeatAtMs: Long = 0L

    val configState: StateFlow<CloudConfigStreamState> = repository.observeAppConfig()
        .map<RemoteAppConfig?, CloudConfigStreamState> { CloudConfigStreamState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudConfigStreamState.Error(rootError.message ?: "Failed to load remote config"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudConfigStreamState.Loading
        )

    fun startGrantObserver(
        onGrantClaimed: (minutes: Long, reason: String) -> Unit,
        onCoinsClaimed: (coins: Int, reason: String) -> Unit = { _, _ -> }
    ) {
        if (grantsJob?.isActive == true) return
        grantsJob = viewModelScope.launch {
            repository.observePendingTimeGrants()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    _sessionMeta.update {
                        it.copy(errorMessage = rootError.message ?: "Failed to check rewards")
                    }
                }
                .collect { grants ->
                    val activeGrants = grants.filter { !it.isExpired() }
                    _sessionMeta.update { it.copy(pendingGrantCount = activeGrants.size) }
                    for (grant in activeGrants) {
                        val id = grant.id
                        val isCoinGrant = grant.parsedGrantType() == RedeemGrantType.TURBO_COINS
                        if (id.isBlank()) continue
                        if (isCoinGrant && grant.effectiveCoins() <= 0) continue
                        if (!isCoinGrant && grant.minutes <= 0L) continue
                        if (!inFlightGrantIds.add(id)) continue
                        if (creditedGrantIds.contains(id)) continue

                        val claimResult = repository.claimTimeGrant(id)
                        if (claimResult.isSuccess) {
                            creditedGrantIds.add(id)
                            if (isCoinGrant) {
                                val coinAmt = grant.effectiveCoins()
                                _sessionMeta.update {
                                    it.copy(
                                        lastGrantMessage = "+$coinAmt Turbo Coins added",
                                        errorMessage = null
                                    )
                                }
                                onCoinsClaimed(coinAmt, grant.reason)
                            } else {
                                _sessionMeta.update {
                                    it.copy(
                                        lastGrantMessage = "+${grant.minutes}m Turbo Time added",
                                        errorMessage = null
                                    )
                                }
                                onGrantClaimed(grant.minutes, grant.reason)
                            }
                        } else {
                            inFlightGrantIds.remove(id)
                            val err = claimResult.exceptionOrNull()
                            _sessionMeta.update {
                                it.copy(errorMessage = err?.message ?: "Failed to claim reward grant")
                            }
                        }
                    }
                }
        }
    }

    fun startBugReportsObserver() {
        if (bugReportsJob?.isActive == true) return
        bugReportsJob = viewModelScope.launch {
            repository.observeMyBugReports()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { reports ->
                    _sessionMeta.update { it.copy(myBugReports = reports) }
                }
        }
    }

    fun startVipObserver(onVipChanged: (VipStatus) -> Unit) {
        if (vipJob?.isActive == true) return
        vipJob = viewModelScope.launch {
            repository.observeMyVipStatus()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { status ->
                    _sessionMeta.update { it.copy(vipStatus = status) }
                    onVipChanged(status)
                }
        }
    }

    fun syncDeviceProfile(
        telemetry: HardwareTelemetry,
        totalGamesAdded: Int = 0,
        force: Boolean = false
    ) {
        val now = System.currentTimeMillis()
        if (!force && lastAutoHeartbeatAtMs > 0L && (now - lastAutoHeartbeatAtMs) < 10 * 60_000L) {
            return
        }
        if (_sessionMeta.value.syncing) return
        _sessionMeta.update { it.copy(syncing = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.upsertDeviceProfile(telemetry, totalGamesAdded)
            if (result.isSuccess) {
                val syncedAt = System.currentTimeMillis()
                lastAutoHeartbeatAtMs = syncedAt
                _sessionMeta.update {
                    it.copy(
                        syncing = false,
                        lastSyncedAtMs = syncedAt,
                        errorMessage = null
                    )
                }
            } else {
                _sessionMeta.update {
                    it.copy(
                        syncing = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Cloud sync failed"
                    )
                }
            }
        }
    }

    fun redeemGiftCode(
        rawCode: String,
        onSuccess: (RedeemCodeResult) -> Unit
    ) {
        if (_sessionMeta.value.redeeming) return
        _sessionMeta.update { it.copy(redeeming = true, redeemMessage = null, redeemError = null) }
        viewModelScope.launch {
            val result = repository.redeemGiftCode(rawCode)
            result.onSuccess { redeemed ->
                val note = if (redeemed.description.isNotBlank()) " • ${redeemed.description}" else ""
                val msg = when (redeemed.grantType) {
                    RedeemGrantType.VIP_DAYS -> {
                        val bonusMin = if (redeemed.minutes > 0L) " + ${redeemed.minutes}m" else ""
                        "VIP No-Ads Pass activated (${redeemed.vipDays}d)$bonusMin$note"
                    }
                    RedeemGrantType.TURBO_COINS -> {
                        "Redeemed +${redeemed.coins} Turbo Coins$note"
                    }
                    RedeemGrantType.TURBO_MINUTES -> {
                        "Redeemed +${redeemed.minutes}m Turbo Time$note"
                    }
                }
                _sessionMeta.update {
                    it.copy(
                        redeeming = false,
                        redeemMessage = msg,
                        redeemError = null
                    )
                }
                onSuccess(redeemed)
            }.onFailure { err ->
                _sessionMeta.update {
                    it.copy(
                        redeeming = false,
                        redeemMessage = null,
                        redeemError = err.message ?: "Failed to redeem code"
                    )
                }
            }
        }
    }

    fun submitBugReport(
        category: BugReportCategory,
        severity: BugReportSeverity,
        title: String,
        description: String,
        telemetry: HardwareTelemetry,
        attachErrorLog: Boolean,
        onSubmitted: () -> Unit = {}
    ) {
        if (_sessionMeta.value.submittingBugReport) return
        _sessionMeta.update {
            it.copy(submittingBugReport = true, bugReportMessage = null, bugReportError = null)
        }
        viewModelScope.launch {
            val result = repository.submitBugReport(
                category = category,
                severity = severity,
                title = title,
                description = description,
                telemetry = telemetry,
                attachErrorLog = attachErrorLog
            )
            result.onSuccess {
                _sessionMeta.update {
                    it.copy(
                        submittingBugReport = false,
                        bugReportMessage = "Report sent! Track status & reply below.",
                        bugReportError = null
                    )
                }
                onSubmitted()
            }.onFailure { err ->
                _sessionMeta.update {
                    it.copy(
                        submittingBugReport = false,
                        bugReportMessage = null,
                        bugReportError = err.message ?: "Failed to send bug report"
                    )
                }
            }
        }
    }

    fun dismissAnnouncement(version: Long) {
        _sessionMeta.update { it.copy(dismissedAnnouncementVersion = version) }
    }

    fun dismissUpdate(versionCode: Long) {
        _sessionMeta.update { it.copy(dismissedUpdateVersionCode = versionCode) }
    }

    fun cancelActiveListeners() {
        grantsJob?.cancel()
        grantsJob = null
        bugReportsJob?.cancel()
        bugReportsJob = null
        vipJob?.cancel()
        vipJob = null
    }

    override fun onCleared() {
        cancelActiveListeners()
        super.onCleared()
    }
}
