package com.example.cloud

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CpuMode
import com.example.data.GamePanelStyle
import com.example.data.WallpaperTheme
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CloudSyncViewModel(
    private val repository: TurboCloudRepository,
    private val currentUserId: String
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserCloudProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserCloudProfile?, UiState<UserCloudProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load cloud profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val feedbackState: StateFlow<UiState<List<UserFeedback>>> = repository.observeUserFeedback(currentUserId)
        .map<List<UserFeedback>, UiState<List<UserFeedback>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing user feedback", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load feedback tickets"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    fun syncProfile(
        cpuMode: CpuMode,
        wallpaperTheme: WallpaperTheme,
        panelStyle: GamePanelStyle,
        totalBoostCount: Long,
        adsWatchedCount: Long,
        showFeedbackMessage: Boolean = false
    ) {
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.syncUserProfile(
                cpuMode = cpuMode,
                wallpaperTheme = wallpaperTheme,
                panelStyle = panelStyle,
                totalBoostCount = totalBoostCount,
                adsWatchedCount = adsWatchedCount
            )
            _isSyncing.value = false
            if (showFeedbackMessage) {
                _actionMessage.value = result.fold(
                    onSuccess = { "Cloud profile synced" },
                    onFailure = { err -> err.localizedMessage ?: "Cloud sync failed" }
                )
            }
        }
    }

    fun submitFeedback(
        category: FeedbackCategory,
        message: String,
        deviceModel: String,
        appVersion: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.submitFeedback(
                category = category,
                message = message,
                deviceModel = deviceModel,
                appVersion = appVersion
            )
            _isSyncing.value = false
            result.fold(
                onSuccess = {
                    _actionMessage.value = "Feedback sent to Admin Inbox"
                    onSuccess()
                },
                onFailure = { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to send feedback"
                }
            )
        }
    }

    fun deleteFeedback(feedbackId: String) {
        viewModelScope.launch {
            val result = repository.deleteFeedback(feedbackId)
            _actionMessage.value = result.fold(
                onSuccess = { "Feedback ticket deleted" },
                onFailure = { err -> err.localizedMessage ?: "Failed to delete ticket" }
            )
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "CloudSyncVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
