package com.example.firebase

import android.content.Context
import android.os.Build
import com.example.BuildConfig
import com.example.R
import com.example.data.HardwareTelemetry
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TurboCloudRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        const val COLLECTION_APP_CONFIG = "app_config"
        const val DOC_CONFIG_CURRENT = "current"
        const val COLLECTION_USERS = "users"
        const val COLLECTION_TIME_GRANTS = "turbo_time_grants"
    }

    private fun requireUserId(): String {
        val uid = Firebase.auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun observeAppConfig(): Flow<RemoteAppConfig?> = flow {
        val uid = requireUserId()
        val docRef = db.collection(COLLECTION_APP_CONFIG).document(DOC_CONFIG_CURRENT)
        val path = docRef.path
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        RemoteAppConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePendingTimeGrants(): Flow<List<RemoteTurboTimeGrant>> = flow {
        val uid = requireUserId()
        val path = COLLECTION_TIME_GRANTS
        emitAll(
            db.collection(COLLECTION_TIME_GRANTS)
                .whereEqualTo("targetUid", uid)
                .whereEqualTo("status", GrantStatus.PENDING.name)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RemoteTurboTimeGrant::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertDeviceProfile(telemetry: HardwareTelemetry): Result<Unit> {
        var docPath = "$COLLECTION_USERS/unauthenticated"
        return try {
            val uid = requireUserId()
            val user = Firebase.auth.currentUser
            val docRef = db.collection(COLLECTION_USERS).document(uid)
            docPath = docRef.path

            val safeModel = telemetry.deviceModel
                .ifBlank { "${Build.MANUFACTURER} ${Build.MODEL}" }
                .trim()
                .take(100)
                .ifBlank { "Android Device" }
            val safeVersionName = BuildConfig.VERSION_NAME.trim().take(30).ifBlank { "1.4.1" }
            val safeApi = Build.VERSION.SDK_INT.coerceIn(21, 50)
            val safeRamPct = telemetry.ramUsedPercent.coerceIn(0, 100).toLong()
            val rawBatteryTemp = telemetry.batteryTempCelsius.toDouble()
            val safeBatteryTemp = if (rawBatteryTemp.isFinite()) rawBatteryTemp.coerceIn(0.0, 100.0) else 0.0
            val safeDisplayName = user?.displayName?.trim()?.take(80)?.ifBlank { null }
            val safeEmail = user?.email?.trim()?.take(120)?.ifBlank { null }

            val createPayload = linkedMapOf<String, Any?>(
                "uid" to uid,
                "displayName" to safeDisplayName,
                "email" to safeEmail,
                "appVersionCode" to BuildConfig.VERSION_CODE.toLong(),
                "appVersionName" to safeVersionName,
                "androidApi" to safeApi.toLong(),
                "deviceModel" to safeModel,
                "ramUsedPercent" to safeRamPct,
                "batteryTempC" to safeBatteryTemp,
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updatePayload = linkedMapOf<String, Any?>(
                    "displayName" to safeDisplayName,
                    "email" to safeEmail,
                    "appVersionCode" to BuildConfig.VERSION_CODE.toLong(),
                    "appVersionName" to safeVersionName,
                    "androidApi" to safeApi.toLong(),
                    "deviceModel" to safeModel,
                    "ramUsedPercent" to safeRamPct,
                    "batteryTempC" to safeBatteryTemp,
                    "lastSeenAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                try {
                    docRef.update(updatePayload).await()
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        docRef.set(createPayload).await()
                    } else {
                        throw e
                    }
                }
            } else {
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun claimTimeGrant(grantId: String): Result<Unit> {
        var docPath = "$COLLECTION_TIME_GRANTS/$grantId"
        return try {
            requireUserId()
            require(grantId.isNotBlank()) { "Grant ID must not be blank" }
            val docRef = db.collection(COLLECTION_TIME_GRANTS).document(grantId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to GrantStatus.CLAIMED.name,
                    "claimedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
