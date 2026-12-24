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

    fun startGrantObserver(onGrantClaimed: (minutes: Long, reason: String) -> Unit) {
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
                        it.copy(errorMessage = rootError.message ?: "Failed to check Turbo Time grants")
                    }
                }
                .collect { grants ->
                    _sessionMeta.update { it.copy(pendingGrantCount = grants.size) }
                    for (grant in grants) {
                        val id = grant.id
                        if (id.isBlank() || grant.minutes <= 0L) continue
                        if (!inFlightGrantIds.add(id)) continue
                        if (creditedGrantIds.contains(id)) continue

                        val claimResult = repository.claimTimeGrant(id)
                        if (claimResult.isSuccess) {
                            creditedGrantIds.add(id)
                            _sessionMeta.update {
                                it.copy(
                                    lastGrantMessage = "+${grant.minutes}m Turbo Time added",
                                    errorMessage = null
                                )
                            }
                            onGrantClaimed(grant.minutes, grant.reason)
                        } else {
                            inFlightGrantIds.remove(id)
                            val err = claimResult.exceptionOrNull()
                            _sessionMeta.update {
                                it.copy(errorMessage = err?.message ?: "Failed to claim Turbo Time grant")
                            }
                        }
                    }
                }
        }
    }

    fun syncDeviceProfile(telemetry: HardwareTelemetry, force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!force && lastAutoHeartbeatAtMs > 0L && (now - lastAutoHeartbeatAtMs) < 10 * 60_000L) {
            return
        }
        if (_sessionMeta.value.syncing) return
        _sessionMeta.update { it.copy(syncing = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.upsertDeviceProfile(telemetry)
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

    fun dismissAnnouncement(version: Long) {
        _sessionMeta.update { it.copy(dismissedAnnouncementVersion = version) }
    }

    fun dismissUpdate(versionCode: Long) {
        _sessionMeta.update { it.copy(dismissedUpdateVersionCode = versionCode) }
    }

    fun cancelActiveListeners() {
        grantsJob?.cancel()
        grantsJob = null
    }

    override fun onCleared() {
        cancelActiveListeners()
        super.onCleared()
    }
}
