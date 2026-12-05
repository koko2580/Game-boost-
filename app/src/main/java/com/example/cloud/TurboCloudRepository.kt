package com.example.cloud

import android.content.Context
import android.os.Build
import com.example.BuildConfig
import com.example.R
import com.example.data.CpuMode
import com.example.data.GamePanelStyle
import com.example.data.WallpaperTheme
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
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
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<UserCloudProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for profile stream." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserCloudProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserFeedback(userId: String): Flow<List<UserFeedback>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch for feedback stream." }
        val path = "feedback"
        emitAll(
            db.collection("feedback")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { querySnapshot ->
                    querySnapshot
                        .toObjects(UserFeedback::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncUserProfile(
        cpuMode: CpuMode,
        wallpaperTheme: WallpaperTheme,
        panelStyle: GamePanelStyle,
        totalBoostCount: Long,
        adsWatchedCount: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val currentUser = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google before syncing profile.")
            val uid = currentUser.uid
            require(uid.isNotBlank()) { "Authenticated user UID is blank." }

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path

            val safeDisplayName = (currentUser.displayName?.trim().takeIf { !it.isNullOrBlank() } ?: "Turbo X Gamer").take(80)
            val safeEmail = currentUser.email?.trim()?.takeIf { it.isNotBlank() }?.take(160)
            val safeDevice = ("${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Android Device" }).take(100)
            val safeAndroidVer = (Build.VERSION.RELEASE ?: "Unknown").take(32)
            val safeVersionName = BuildConfig.VERSION_NAME.ifBlank { "1.1" }.take(24)
            val safeVersionCode = BuildConfig.VERSION_CODE.toLong().coerceAtLeast(1L)
            val safeBoosts = totalBoostCount.coerceIn(0L, 10_000_000L)
            val safeAds = adsWatchedCount.coerceIn(0L, 1_000_000L)

            val existingSnapshot = docRef.get().await()
            if (!existingSnapshot.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeDisplayName,
                    "email" to safeEmail,
                    "deviceModel" to safeDevice,
                    "androidVersion" to safeAndroidVer,
                    "appVersionName" to safeVersionName,
                    "appVersionCode" to safeVersionCode,
                    "cpuMode" to cpuMode.name,
                    "wallpaperTheme" to wallpaperTheme.name.take(40),
                    "panelStyle" to panelStyle.name.take(40),
                    "totalBoostCount" to safeBoosts,
                    "adsWatchedCount" to safeAds,
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to safeDisplayName,
                    "email" to safeEmail,
                    "deviceModel" to safeDevice,
                    "androidVersion" to safeAndroidVer,
                    "appVersionName" to safeVersionName,
                    "appVersionCode" to safeVersionCode,
                    "cpuMode" to cpuMode.name,
                    "wallpaperTheme" to wallpaperTheme.name.take(40),
                    "panelStyle" to panelStyle.name.take(40),
                    "totalBoostCount" to safeBoosts,
                    "adsWatchedCount" to safeAds,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitFeedback(
        category: FeedbackCategory,
        message: String,
        deviceModel: String,
        appVersion: String
    ): Result<Unit> {
        var docPath = "feedback"
        return try {
            val currentUser = auth.currentUser
                ?: throw IllegalStateException("User must be signed in with Google before submitting feedback.")
            val uid = currentUser.uid
            require(uid.isNotBlank()) { "Authenticated user UID is blank." }

            val trimmedMsg = message.trim()
            require(trimmedMsg.length in 3..1000) { "Feedback message must be 3 to 1000 characters." }

            val docRef = db.collection("feedback").document()
            docPath = docRef.path

            val safeEmail = currentUser.email?.trim()?.takeIf { it.isNotBlank() }?.take(160)
            val safeName = currentUser.displayName?.trim()?.takeIf { it.isNotBlank() }?.take(80)
            val safeDevice = deviceModel.trim().ifBlank { "Android Device" }.take(100)
            val safeVersion = appVersion.trim().ifBlank { BuildConfig.VERSION_NAME }.take(24)

            val payload = mapOf(
                "userId" to uid,
                "userEmail" to safeEmail,
                "displayName" to safeName,
                "category" to category.name,
                "message" to trimmedMsg,
                "deviceModel" to safeDevice,
                "appVersion" to safeVersion,
                "status" to FeedbackStatus.OPEN.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFeedback(feedbackId: String): Result<Unit> {
        var docPath = "feedback/$feedbackId"
        return try {
            requireUserId()
            require(feedbackId.isNotBlank()) { "Feedback ID must not be blank." }
            val docRef = db.collection("feedback").document(feedbackId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
