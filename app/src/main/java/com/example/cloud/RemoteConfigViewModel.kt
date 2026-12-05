package com.example.cloud

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import java.util.Locale

class RemoteConfigViewModel(
    private val repository: RemoteAppControlRepository?,
    val deviceId: String
) : ViewModel() {

    val appConfigState: StateFlow<UiState<AppConfig?>> = if (repository == null) {
        MutableStateFlow<UiState<AppConfig?>>(
            UiState.Error("Firebase Cloud is not configured in this build.")
        ).asStateFlow()
    } else {
        repository.observeAppConfig()
            .map<AppConfig?, UiState<AppConfig?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing app_config", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load remote config"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val deviceGiftState: StateFlow<UiState<DeviceGift?>> = if (repository == null) {
        MutableStateFlow<UiState<DeviceGift?>>(UiState.Success(null)).asStateFlow()
    } else {
        repository.observeDeviceGift(deviceId)
            .map<DeviceGift?, UiState<DeviceGift?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing device_gifts", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to check device gifts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    private val _isRedeemingCode = MutableStateFlow(false)
    val isRedeemingCode: StateFlow<Boolean> = _isRedeemingCode.asStateFlow()

    private val _giftCodeFeedback = MutableStateFlow<String?>(null)
    val giftCodeFeedback: StateFlow<String?> = _giftCodeFeedback.asStateFlow()

    fun redeemGiftCode(
        rawCode: String,
        claimedGiftIds: Set<String>,
        onGiftGranted: (giftId: String, bonusMinutes: Long, title: String, message: String) -> Unit
    ) {
        if (repository == null) {
            _giftCodeFeedback.value = "Firebase Cloud is not configured in this build."
            return
        }
        val normalized = rawCode.trim().uppercase(Locale.US)
        if (normalized.length !in 3..32) {
            _giftCodeFeedback.value = "Enter a valid gift code (3-32 chars)."
            return
        }
        val claimKey = "CODE_$normalized"
        if (claimKey in claimedGiftIds) {
            _giftCodeFeedback.value = "Code $normalized was already claimed on this device."
            return
        }
        viewModelScope.launch {
            _isRedeemingCode.value = true
            val result = repository.fetchGiftCode(normalized)
            _isRedeemingCode.value = false
            result.fold(
                onSuccess = { gift ->
                    when {
                        gift == null -> {
                            _giftCodeFeedback.value = "Gift code \"$normalized\" not found."
                        }
                        !gift.active -> {
                            _giftCodeFeedback.value = "Gift code \"$normalized\" has expired or been paused."
                        }
                        !gift.isRedeemableFor(deviceId) -> {
                            _giftCodeFeedback.value = "Code \"$normalized\" is assigned to a different Device ID."
                        }
                        else -> {
                            val title = gift.giftTitle.ifBlank { "Turbo Gift Redeemed" }
                            val msg = gift.giftMessage.ifBlank {
                                "+${gift.bonusMinutes}m Turbo Time added to your device!"
                            }
                            onGiftGranted(claimKey, gift.bonusMinutes, title, msg)
                            _giftCodeFeedback.value = "Claimed +${gift.bonusMinutes}m from $normalized!"
                        }
                    }
                },
                onFailure = { err ->
                    _giftCodeFeedback.value = err.localizedMessage ?: "Unable to verify gift code right now."
                }
            )
        }
    }

    fun clearGiftCodeFeedback() {
        _giftCodeFeedback.value = null
    }

    private companion object {
        const val TAG = "RemoteConfigVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
