package com.example.firebase

import android.content.Context
import android.os.Build
import com.example.BuildConfig
import com.example.R
import com.example.data.HardwareTelemetry
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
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
        const val COLLECTION_REDEEM_CODES = "redeem_codes"
        const val COLLECTION_REDEEM_CLAIMS = "redeem_claims"
        const val COLLECTION_BUG_REPORTS = "bug_reports"

        private val REDEEM_CODE_REGEX = Regex("^[A-Z0-9_-]{4,32}$")

        fun normalizeRedeemCode(raw: String): String =
            raw.trim().uppercase().replace(" ", "")

        fun isValidRedeemCodeFormat(code: String): Boolean =
            REDEEM_CODE_REGEX.matches(code)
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

    fun observeMyBugReports(): Flow<List<RemoteBugReport>> = flow {
        val uid = requireUserId()
        val path = COLLECTION_BUG_REPORTS
        emitAll(
            db.collection(COLLECTION_BUG_REPORTS)
                .whereEqualTo("uid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RemoteBugReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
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

    fun observeMyVipStatus(): Flow<VipStatus> = flow {
        val uid = requireUserId()
        val userDocRef = db.collection(COLLECTION_USERS).document(uid)
        val userVipFlow = userDocRef.snapshots()
            .map { snap ->
                if (!snap.exists()) {
                    VipStatus()
                } else {
                    val active = snap.getBoolean("vipActive") == true
                    val expiresAt = snap.getTimestamp("vipExpiresAt")?.toDate()?.time
                    val label = snap.getString("vipLabel").orEmpty().trim().take(60)
                    val now = System.currentTimeMillis()
                    when {
                        !active -> VipStatus()
                        expiresAt == null -> VipStatus(
                            active = true,
                            expiresAtMs = 0L,
                            lifetime = true,
                            label = label.ifBlank { "VIP No-Ads Pass" },
                            source = "ADMIN"
                        )
                        expiresAt > now -> VipStatus(
                            active = true,
                            expiresAtMs = expiresAt,
                            lifetime = false,
                            label = label.ifBlank { "VIP No-Ads Pass" },
                            source = "ADMIN"
                        )
                        else -> VipStatus()
                    }
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(VipStatus())
            }

        val redeemVipFlow = db.collection(COLLECTION_REDEEM_CLAIMS)
            .whereEqualTo("uid", uid)
            .snapshots()
            .map { snap ->
                val now = System.currentTimeMillis()
                var bestExpiryMs = 0L
                var bestCode = ""
                for (doc in snap.documents) {
                    val grantType = RedeemGrantType.fromRaw(doc.getString("grantType"))
                    if (grantType != RedeemGrantType.VIP_DAYS) continue
                    val vipDays = (doc.get("vipDays") as? Number)?.toLong() ?: 0L
                    if (vipDays <= 0L) continue
                    val claimedAt = doc.getTimestamp(
                        "claimedAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toDate()?.time ?: continue
                    val expiresAt = claimedAt + (vipDays.coerceIn(1L, 365L) * 86_400_000L)
                    if (expiresAt > now && expiresAt > bestExpiryMs) {
                        bestExpiryMs = expiresAt
                        bestCode = doc.getString("code").orEmpty()
                    }
                }
                if (bestExpiryMs > now) {
                    VipStatus(
                        active = true,
                        expiresAtMs = bestExpiryMs,
                        lifetime = false,
                        label = if (bestCode.isNotBlank()) "VIP Pass ($bestCode)" else "VIP No-Ads Pass",
                        source = "REDEEM_CODE"
                    )
                } else {
                    VipStatus()
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(VipStatus())
            }

        emitAll(
            combine(userVipFlow, redeemVipFlow) { adminVip, promoVip ->
                val now = System.currentTimeMillis()
                when {
                    adminVip.active && adminVip.lifetime -> adminVip
                    adminVip.isCurrentlyActive(now) && promoVip.isCurrentlyActive(now) ->
                        if (adminVip.expiresAtMs >= promoVip.expiresAtMs) adminVip else promoVip
                    adminVip.isCurrentlyActive(now) -> adminVip
                    promoVip.isCurrentlyActive(now) -> promoVip
                    else -> VipStatus()
                }
            }
        )
    }

    suspend fun upsertDeviceProfile(
        telemetry: HardwareTelemetry,
        totalGamesAdded: Int = 0
    ): Result<Unit> {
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
            val safeVersionName = BuildConfig.VERSION_NAME.trim().take(30).ifBlank { "1.5" }
            val safeApi = Build.VERSION.SDK_INT.coerceIn(21, 50)
            val safeRamPct = telemetry.ramUsedPercent.coerceIn(0, 100).toLong()
            val safeRamTotalMb = telemetry.ramTotalMb.coerceIn(0, 262144).toLong()
            val safeRefreshHz = telemetry.displayRefreshRateHz.coerceIn(30, 240).toLong()
            val safeGamesCount = totalGamesAdded.coerceIn(0, 500).toLong()
            val safeLastError = AppErrorReporter.lastErrorSummary?.trim()?.take(200)?.ifBlank { null }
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
                "ramTotalMb" to safeRamTotalMb,
                "displayRefreshHz" to safeRefreshHz,
                "totalGamesAdded" to safeGamesCount,
                "lastErrorSummary" to safeLastError,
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
                    "ramTotalMb" to safeRamTotalMb,
                    "displayRefreshHz" to safeRefreshHz,
                    "totalGamesAdded" to safeGamesCount,
                    "lastErrorSummary" to safeLastError,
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

    suspend fun redeemGiftCode(rawCode: String): Result<RedeemCodeResult> {
        val normalized = normalizeRedeemCode(rawCode)
        if (!isValidRedeemCodeFormat(normalized)) {
            return Result.failure(IllegalArgumentException("Enter a valid code (4–32 letters/numbers)"))
        }
        var docPath = "$COLLECTION_REDEEM_CODES/$normalized"
        return try {
            val uid = requireUserId()
            val codeRef = db.collection(COLLECTION_REDEEM_CODES).document(normalized)
            val claimRef = db.collection(COLLECTION_REDEEM_CLAIMS).document("${normalized}_$uid")
            docPath = codeRef.path

            val result = db.runTransaction { tx ->
                val codeSnap = tx.get(codeRef)
                if (!codeSnap.exists()) {
                    throw IllegalStateException("Code not found")
                }
                val claimSnap = tx.get(claimRef)
                if (claimSnap.exists()) {
                    throw IllegalStateException("You already redeemed this code")
                }
                val active = codeSnap.getBoolean("active") ?: false
                if (!active) {
                    throw IllegalStateException("This code is no longer active")
                }
                val expiresAt = codeSnap.getTimestamp("expiresAt")
                if (expiresAt != null && expiresAt.toDate().time < Timestamp.now().toDate().time) {
                    throw IllegalStateException("This code has expired")
                }
                val maxUses = (codeSnap.get("maxUses") as? Number)?.toLong() ?: 0L
                val usedCount = (codeSnap.get("usedCount") as? Number)?.toLong() ?: 0L
                if (usedCount >= maxUses) {
                    throw IllegalStateException("This code has reached its usage limit")
                }
                val grantType = RedeemGrantType.fromRaw(codeSnap.getString("grantType"))
                val vipDays = if (grantType == RedeemGrantType.VIP_DAYS) {
                    ((codeSnap.get("vipDays") as? Number)?.toLong() ?: 0L).coerceIn(1L, 365L)
                } else {
                    0L
                }
                val coins = if (grantType == RedeemGrantType.TURBO_COINS) {
                    ((codeSnap.get("coins") as? Number)?.toLong() ?: 0L).coerceIn(1L, 100_000L)
                } else {
                    0L
                }
                val rawMinutes = (codeSnap.get("minutes") as? Number)?.toLong() ?: 0L
                val minutes = when (grantType) {
                    RedeemGrantType.VIP_DAYS, RedeemGrantType.TURBO_COINS -> rawMinutes.coerceIn(0L, 1440L)
                    RedeemGrantType.TURBO_MINUTES -> rawMinutes.coerceIn(1L, 1440L)
                }
                val description = codeSnap.getString("description").orEmpty().take(160)

                val claimPayload = linkedMapOf<String, Any>(
                    "code" to normalized,
                    "uid" to uid,
                    "minutes" to minutes,
                    "claimedAt" to FieldValue.serverTimestamp()
                )
                if (grantType == RedeemGrantType.VIP_DAYS) {
                    claimPayload["grantType"] = RedeemGrantType.VIP_DAYS.name
                    claimPayload["vipDays"] = vipDays
                } else if (grantType == RedeemGrantType.TURBO_COINS) {
                    claimPayload["grantType"] = RedeemGrantType.TURBO_COINS.name
                    claimPayload["coins"] = coins
                }

                tx.set(claimRef, claimPayload)
                tx.update(
                    codeRef,
                    mapOf(
                        "usedCount" to (usedCount + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                RedeemCodeResult(
                    code = normalized,
                    grantType = grantType,
                    minutes = minutes,
                    vipDays = vipDays,
                    coins = coins,
                    description = description
                )
            }.await()

            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IllegalStateException) {
            Result.failure(e)
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitBugReport(
        category: BugReportCategory,
        severity: BugReportSeverity,
        title: String,
        description: String,
        telemetry: HardwareTelemetry,
        attachErrorLog: Boolean
    ): Result<String> {
        val cleanTitle = title.trim().take(120)
        val cleanDesc = description.trim().take(1500)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a short issue title"))
        }
        if (cleanDesc.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please describe what happened"))
        }
        var docPath = COLLECTION_BUG_REPORTS
        return try {
            val uid = requireUserId()
            val user = Firebase.auth.currentUser
            val docRef = db.collection(COLLECTION_BUG_REPORTS).document()
            docPath = docRef.path

            val safeModel = telemetry.deviceModel
                .ifBlank { "${Build.MANUFACTURER} ${Build.MODEL}" }
                .trim()
                .take(100)
                .ifBlank { "Android Device" }
            val safeEmail = user?.email?.trim()?.take(120)?.ifBlank { null }
            val safeVersionName = BuildConfig.VERSION_NAME.trim().take(30).ifBlank { "1.5" }
            val safeApi = Build.VERSION.SDK_INT.coerceIn(21, 50).toLong()
            val safeLog = if (attachErrorLog) {
                AppErrorReporter.recentLogText(1400).ifBlank { null }
            } else {
                null
            }

            val payload = linkedMapOf<String, Any?>(
                "uid" to uid,
                "email" to safeEmail,
                "category" to category.name,
                "severity" to severity.name,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "errorLog" to safeLog,
                "deviceModel" to safeModel,
                "androidApi" to safeApi,
                "appVersionCode" to BuildConfig.VERSION_CODE.toLong(),
                "appVersionName" to safeVersionName,
                "status" to BugReportStatus.OPEN.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
