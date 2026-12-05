package com.example.cloud

import android.content.Context
import com.example.R
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Locale

class RemoteAppControlRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeAppConfig(): Flow<AppConfig?> {
        val path = "app_config/global"
        return db.collection("app_config").document("global")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    fun observeDeviceGift(deviceId: String): Flow<DeviceGift?> {
        val normalizedId = deviceId.trim().uppercase(Locale.US)
        require(DEVICE_ID_REGEX.matches(normalizedId)) { "Invalid Turbo Device ID format." }
        val path = "device_gifts/$normalizedId"
        return db.collection("device_gifts").document(normalizedId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(DeviceGift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
    }

    suspend fun fetchGiftCode(rawCode: String): Result<GiftCode?> {
        val normalizedCode = rawCode.trim().uppercase(Locale.US)
        if (!GIFT_CODE_REGEX.matches(normalizedCode)) {
            return Result.failure(
                IllegalArgumentException("Use 3-32 characters: A-Z, 0-9, '-' or '_'.")
            )
        }
        val path = "gift_codes/$normalizedCode"
        return try {
            val snapshot = db.collection("gift_codes").document(normalizedCode).get().await()
            if (!snapshot.exists()) {
                Result.success(null)
            } else {
                val gift = snapshot.toObject(
                    GiftCode::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                Result.success(gift)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    companion object {
        private val DEVICE_ID_REGEX = Regex("^[A-Z0-9-]{4,64}$")
        private val GIFT_CODE_REGEX = Regex("^[A-Z0-9_-]{3,32}$")
    }
}
