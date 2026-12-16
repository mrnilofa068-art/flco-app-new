package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.local.AdminConfig
import com.example.data.local.AppSettings
import com.example.data.local.BadgeActionType
import com.example.data.local.BadgeAuditLogEntity
import com.example.data.local.BroadcastMatchSnapshot
import com.example.data.local.BroadcastPlayerSnapshot
import com.example.data.local.BroadcastStatus
import com.example.data.local.BroadcastTeamSnapshot
import com.example.data.local.GiftTransferEntity
import com.example.data.local.LeaderboardEntryEntity
import com.example.data.local.PaymentNumbers
import com.example.data.local.PlayerDirectoryEntry
import com.example.data.local.PlayerPublicAppearance
import com.example.data.local.PromoBannerEntity
import com.example.data.local.PromoPlacement
import com.example.data.local.RegistrationEntity
import com.example.data.local.TeamApprovalStatus
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round

data class CountdownParts(
    val firstValue: String,
    val firstUnit: String,
    val secondValue: String,
    val secondUnit: String,
    val thirdValue: String,
    val thirdUnit: String
)

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(exception: Throwable, operationType: OperationType, path: String?): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = Firebase.auth
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

data class DepositOutcome(
    val autoApproved: Boolean,
    val amount: Double,
    val trxId: String
)

data class ParsedPaymentSms(
    val method: String,
    val amountText: String,
    val trxId: String,
    val senderHint: String
)

class FlcoRepository(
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
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun statusRank(status: String): Int = when (status) {
        TournamentStatus.LIVE -> 0
        TournamentStatus.UPCOMING -> 1
        else -> 2
    }

    fun observePlayer(uid: String): Flow<UserEntity?> = flow {
        requireUserId()
        val docRef = db.collection("players").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    fun observeTournaments(): Flow<List<TournamentEntity>> = flow {
        val uid = requireUserId()
        val path = "tournaments"
        emitAll(
            db.collection(path)
                .whereIn("status", listOf(TournamentStatus.UPCOMING, TournamentStatus.LIVE, TournamentStatus.COMPLETED))
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TournamentEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<TournamentEntity> { statusRank(it.status) }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeUserRegistrations(uid: String): Flow<List<RegistrationEntity>> = flow {
        requireUserId()
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("authUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeTournamentRegistrations(tournamentId: String): Flow<List<RegistrationEntity>> = flow {
        val uid = requireUserId()
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("tournamentId", tournamentId)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<RegistrationEntity> { it.slotNumber }
                                .thenBy { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeUserTransactions(uid: String): Flow<List<WalletTransactionEntity>> = flow {
        requireUserId()
        val path = "wallet_transactions"
        emitAll(
            db.collection(path)
                .whereEqualTo("authUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletTransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observePaymentNumbers(): Flow<PaymentNumbers> = flow {
        val uid = requireUserId()
        val docRef = db.collection("config").document("payment_numbers")
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PaymentNumbers::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PaymentNumbers()
                    } else PaymentNumbers()
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    fun observeAppSettings(): Flow<AppSettings> = flow {
        val uid = requireUserId()
        val docRef = db.collection("config").document("app_settings")
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AppSettings()
                    } else AppSettings()
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    fun observePromoBanners(): Flow<List<PromoBannerEntity>> = flow {
        val uid = requireUserId()
        val path = "promo_banners"
        emitAll(
            db.collection(path)
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PromoBannerEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<PromoBannerEntity> { it.sortOrder }
                            .thenByDescending { it.createdAt?.seconds ?: 0L }
                    )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>> = flow {
        val uid = requireUserId()
        val path = "leaderboard_entries"
        emitAll(
            db.collection(path)
                .orderBy("totalWon", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntryEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<UserEntity>> = flow {
        val uid = requireUserId()
        val path = "players"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sequenceNumber }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAllRegistrationsForAdmin(): Flow<List<RegistrationEntity>> = flow {
        val uid = requireUserId()
        val path = "registrations"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(RegistrationEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.slotNumber }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAllTransactionsForAdmin(): Flow<List<WalletTransactionEntity>> = flow {
        val uid = requireUserId()
        val path = "wallet_transactions"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WalletTransactionEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<WalletTransactionEntity> { if (it.status == TransactionStatus.PENDING) 0 else 1 }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observePaymentTokensForAdmin(): Flow<List<VerifiedPaymentTokenEntity>> = flow {
        val uid = requireUserId()
        val path = "verified_payment_tokens"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VerifiedPaymentTokenEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<VerifiedPaymentTokenEntity> { if (it.claimed) 1 else 0 }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    fun observeAdminConfigForAdmin(): Flow<AdminConfig> = flow {
        val uid = requireUserId()
        val docRef = db.collection("config").document("admin")
        emitAll(
            docRef.snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AdminConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: AdminConfig(
                                adminEmail = auth.currentUser?.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL
                            )
                    } else {
                        AdminConfig(
                            adminEmail = auth.currentUser?.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL
                        )
                    }
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.GET, docRef.path, uid)
                }
        )
    }

    fun observeBadgeAuditLogsForAdmin(): Flow<List<BadgeAuditLogEntity>> = flow {
        val uid = requireUserId()
        val path = "badge_audit_logs"
        emitAll(
            db.collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BadgeAuditLogEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logAndRethrowIfNeeded(error, OperationType.LIST, path, uid)
                }
        )
    }

    private fun logAndRethrowIfNeeded(error: Throwable, op: OperationType, path: String, expectedUid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    suspend fun ensurePlayerProfile(firebaseUser: FirebaseUser): Result<UserEntity> {
        val uid = firebaseUser.uid
        val path = "players/$uid"
        return try {
            val playerRef = db.collection("players").document(uid)
            val counterRef = db.collection("counters").document("users")
            val email = firebaseUser.email.orEmpty().trim().lowercase().take(120)
            val rawName = firebaseUser.displayName.orEmpty().trim()

            val resultUser = db.runTransaction { tx ->
                val existingSnap = tx.get(playerRef)
                if (existingSnap.exists()) {
                    return@runTransaction existingSnap.toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: throw IllegalStateException("Corrupt player record.")
                }

                val counterSnap = tx.get(counterRef)
                val assignedSeq: Long
                if (counterSnap.exists()) {
                    assignedSeq = counterSnap.getLong("nextSeq") ?: 1L
                    tx.update(
                        counterRef,
                        mapOf(
                            "nextSeq" to (assignedSeq + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    assignedSeq = 1L
                    tx.set(
                        counterRef,
                        mapOf(
                            "nextSeq" to 2L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val fixedUserId = formatSequentialUserId(assignedSeq)
                val referralCode = generateReferralCode(assignedSeq)
                val safeName = rawName.take(40).let {
                    if (it.length >= 2) it else "Player ${fixedUserId.takeLast(4)}"
                }
                val defaultFfUid = "FF-${fixedUserId.takeLast(6)}"

                val payload = mapOf(
                    "authUid" to uid,
                    "email" to email,
                    "userId" to fixedUserId,
                    "sequenceNumber" to assignedSeq,
                    "playerName" to safeName,
                    "ffUid" to defaultFfUid,
                    "walletBalance" to 0.0,
                    "totalWon" to 0.0,
                    "matchesPlayed" to 0,
                    "totalKills" to 0,
                    "referralCode" to referralCode,
                    "referredByAuthUid" to "",
                    "referredByUserId" to "",
                    "referralCount" to 0,
                    "referralEarnings" to 0.0,
                    "banned" to false,
                    "banReason" to "",
                    "profileImageBase64" to "",
                    "proBadgeEnabled" to false,
                    "proBadgeGrantedBy" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                tx.set(playerRef, payload)

                val directoryRef = db.collection("player_directory").document(fixedUserId)
                tx.set(
                    directoryRef,
                    mapOf(
                        "authUid" to uid,
                        "userId" to fixedUserId,
                        "playerName" to safeName,
                        "referralCode" to referralCode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val leaderboardRef = db.collection("leaderboard_entries").document(uid)
                tx.set(
                    leaderboardRef,
                    mapOf(
                        "authUid" to uid,
                        "userId" to fixedUserId,
                        "playerName" to safeName,
                        "matchesPlayed" to 0,
                        "totalWon" to 0.0,
                        "monthlyWon" to 0.0,
                        "totalKills" to 0,
                        "profileImageBase64" to "",
                        "proBadgeEnabled" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                UserEntity(
                    authUid = uid,
                    email = email,
                    userId = fixedUserId,
                    sequenceNumber = assignedSeq,
                    playerName = safeName,
                    ffUid = defaultFfUid,
                    walletBalance = 0.0,
                    totalWon = 0.0,
                    matchesPlayed = 0,
                    totalKills = 0,
                    referralCode = referralCode,
                    banned = false,
                    banReason = ""
                )
            }.await()

            val syncedUser = syncDirectoryAndLeaderboardIfNeeded(resultUser)
            Result.success(syncedUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncDirectoryAndLeaderboardIfNeeded(player: UserEntity): UserEntity {
        if (player.authUid.isBlank() || player.userId.isBlank()) return player
        val refCode = player.referralCode.ifBlank { generateReferralCode(player.sequenceNumber.coerceAtLeast(1L)) }
        val safeName = player.playerName.trim().let {
            if (it.length >= 2) it.take(40) else "Player ${player.userId.takeLast(4)}"
        }
        return try {
            val playerRef = db.collection("players").document(player.authUid)
            val dirRef = db.collection("player_directory").document(player.userId)
            val lbRef = db.collection("leaderboard_entries").document(player.authUid)
            val needsCodeUpdate = player.referralCode.isBlank()
            val dirExists = dirRef.get().await().exists()
            val lbExists = lbRef.get().await().exists()

            if (needsCodeUpdate || !dirExists || !lbExists) {
                db.runTransaction { tx ->
                    val lbSnap = tx.get(lbRef)
                    val pSnap = tx.get(playerRef)
                    val existingLbMonthly = lbSnap.getDouble("monthlyWon") ?: 0.0
                    val existingLbKills = (lbSnap.getLong("totalKills") ?: player.totalKills.toLong()).toInt().coerceAtLeast(0)
                    if (pSnap.exists() && pSnap.getString("referralCode").isNullOrBlank()) {
                        tx.update(
                            playerRef,
                            mapOf(
                                "referralCode" to refCode,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    tx.set(
                        dirRef,
                        mapOf(
                            "authUid" to player.authUid,
                            "userId" to player.userId,
                            "playerName" to safeName,
                            "referralCode" to refCode,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    if (!lbSnap.exists()) {
                        tx.set(
                            lbRef,
                            mapOf(
                                "authUid" to player.authUid,
                                "userId" to player.userId,
                                "playerName" to safeName,
                                "matchesPlayed" to player.matchesPlayed,
                                "totalWon" to player.totalWon,
                                "monthlyWon" to existingLbMonthly.coerceAtMost(player.totalWon),
                                "totalKills" to existingLbKills,
                                "profileImageBase64" to player.profileImageBase64,
                                "proBadgeEnabled" to player.proBadgeEnabled,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }.await()
            }
            if (needsCodeUpdate) player.copy(referralCode = refCode) else player
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("FlcoRepository", "Directory/Leaderboard sync skipped: ${e.message}")
            player
        }
    }

    suspend fun checkIsCurrentUserAdmin(): Boolean {
        val current = auth.currentUser ?: return false
        return try {
            db.collection("config").document("admin").get().await()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val fse = generateSequence<Throwable>(e) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fse?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                false
            } else {
                current.email?.equals(AdminConfig.DEFAULT_ADMIN_EMAIL, ignoreCase = true) == true &&
                    current.isEmailVerified
            }
        }
    }

    suspend fun verifyAdminPassword(enteredPassword: String): Result<AdminConfig> {
        val cleanPass = enteredPassword.trim()
        if (cleanPass.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your security key."))
        }
        val path = "config/admin"
        return try {
            val current = auth.currentUser
                ?: throw IllegalArgumentException("Sign in with your authorized Google account first.")

            val docRef = db.collection("config").document("admin")
            val snap = try {
                docRef.get().await()
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    throw IllegalArgumentException("This Google account (${current.email ?: "-"}) is not authorized.")
                }
                throw e
            }

            if (!snap.exists()) {
                val expected = AdminConfig.DEFAULT_ADMIN_PASSWORD
                val isDefaultWithSpaceQuirk = cleanPass.replace(" ", "").equals(expected, ignoreCase = true)
                if (cleanPass != expected && !isDefaultWithSpaceQuirk) {
                    throw IllegalArgumentException("Invalid security key. Please try again.")
                }
                val bootstrapEmail = current.email?.trim()?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL
                docRef.set(
                    mapOf(
                        "adminEmail" to bootstrapEmail,
                        "adminPassword" to AdminConfig.DEFAULT_ADMIN_PASSWORD,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(AdminConfig(adminEmail = bootstrapEmail, adminPassword = AdminConfig.DEFAULT_ADMIN_PASSWORD))
            } else {
                val config = snap.toObject(AdminConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("System configuration invalid.")
                val isDefaultWithSpaceQuirk = config.adminPassword == AdminConfig.DEFAULT_ADMIN_PASSWORD &&
                    cleanPass.replace(" ", "").equals(config.adminPassword, ignoreCase = true)
                if (cleanPass != config.adminPassword && !isDefaultWithSpaceQuirk) {
                    throw IllegalArgumentException("Invalid security key. Please try again.")
                }
                Result.success(config)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun updateAdminCredentials(
        currentPassword: String,
        newEmail: String,
        newPassword: String
    ): Result<AdminConfig> {
        val cleanCurr = currentPassword.trim()
        val cleanEmail = newEmail.trim().lowercase()
        val cleanNewPass = newPassword.trim()
        val path = "config/admin"

        if (cleanCurr.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter your current admin password."))
        }
        if (cleanEmail.length !in 5..120 || !Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""").matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid Admin Google Email (e.g. name@gmail.com)."))
        }

        return try {
            val current = auth.currentUser ?: error("Admin must be signed in with Google.")
            val docRef = db.collection("config").document("admin")
            val snap = docRef.get().await()
            val existingCfg = if (snap.exists()) {
                snap.toObject(AdminConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: AdminConfig(adminEmail = current.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL)
            } else {
                AdminConfig(adminEmail = current.email?.lowercase() ?: AdminConfig.DEFAULT_ADMIN_EMAIL)
            }

            if (cleanCurr != existingCfg.adminPassword) {
                return Result.failure(IllegalArgumentException("Current admin password is incorrect."))
            }

            val finalPassword = if (cleanNewPass.isEmpty()) {
                existingCfg.adminPassword
            } else {
                if (cleanNewPass.length !in 6..24) {
                    return Result.failure(IllegalArgumentException("New admin password must be 6–24 characters."))
                }
                cleanNewPass
            }

            docRef.set(
                mapOf(
                    "adminEmail" to cleanEmail,
                    "adminPassword" to finalPassword,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(AdminConfig(adminEmail = cleanEmail, adminPassword = finalPassword))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureSeedTournamentsIfAdmin(): Result<Unit> {
        val path = "tournaments"
        return try {
            requireUserId()
            val existing = db.collection(path).limit(1).get().await()
            if (existing.isEmpty) {
                val batch = db.batch()
                val nowMs = System.currentTimeMillis()
                val seed1Start = nowMs + 20L * 60_000L
                val seed2Start = nowMs + 5L * 60_000L
                val seed3Start = nowMs + 95L * 60_000L
                val seeds = listOf(
                    mapOf(
                        "title" to "FLCO Bermuda Solo Cup #1",
                        "roomSerialNumber" to 1,
                        "mode" to "BR Solo",
                        "mapName" to "Bermuda",
                        "entryFee" to 30.0,
                        "prizePool" to 1000.0,
                        "perKillReward" to 15.0,
                        "maxSlots" to 48,
                        "joinedCount" to 0,
                        "matchTimeText" to formatScheduleText(seed1Start),
                        "matchStartEpochMs" to seed1Start,
                        "status" to TournamentStatus.UPCOMING,
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to "No emulators, no teaming, level 35+ ID required. Room ID opens 10 mins early.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "title" to "FLCO Clash Squad 4v4 Rush",
                        "roomSerialNumber" to 2,
                        "mode" to "CS 4v4",
                        "mapName" to "Kalahari",
                        "entryFee" to 50.0,
                        "prizePool" to 1600.0,
                        "perKillReward" to 20.0,
                        "maxSlots" to 16,
                        "joinedCount" to 0,
                        "matchTimeText" to formatScheduleText(seed2Start),
                        "matchStartEpochMs" to seed2Start,
                        "status" to TournamentStatus.LIVE,
                        "roomId" to "77841209",
                        "roomPassword" to "FLCO44",
                        "rulesSummary" to "Best of 7 rounds. Unlimited ammo off. Screenshot winner screen.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    mapOf(
                        "title" to "FLCO Purgatory Squad War",
                        "roomSerialNumber" to 3,
                        "mode" to "BR Squad",
                        "mapName" to "Purgatory",
                        "entryFee" to 40.0,
                        "prizePool" to 2000.0,
                        "perKillReward" to 15.0,
                        "maxSlots" to 48,
                        "joinedCount" to 0,
                        "matchTimeText" to formatScheduleText(seed3Start),
                        "matchStartEpochMs" to seed3Start,
                        "status" to TournamentStatus.UPCOMING,
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to "Full squad fair play. No hacks or config files.",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                seeds.forEach { data ->
                    val ref = db.collection(path).document()
                    batch.set(ref, data)
                }
                batch.set(
                    db.collection("counters").document("tournaments"),
                    mapOf(
                        "nextSeq" to 4L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerProfile(playerName: String, ffUid: String): Result<Unit> {
        val cleanName = playerName.trim()
        val cleanUid = ffUid.trim()
        if (cleanName.length !in 2..40) {
            return Result.failure(IllegalArgumentException("In-Game Name must be 2–40 characters."))
        }
        if (cleanUid.length !in 1..30) {
            return Result.failure(IllegalArgumentException("Free Fire UID must be 1–30 characters."))
        }
        var docPath = "players"
        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val lbRef = db.collection("leaderboard_entries").document(uid)
            docPath = playerRef.path
            db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player profile not found.")
                val lbSnap = tx.get(lbRef)
                val existingMonthly = lbSnap.getDouble("monthlyWon") ?: 0.0
                val existingLbKills = (lbSnap.getLong("totalKills") ?: player.totalKills.toLong()).toInt().coerceAtLeast(0)
                val refCode = player.referralCode.ifBlank { generateReferralCode(player.sequenceNumber.coerceAtLeast(1L)) }

                tx.update(
                    playerRef,
                    mapOf(
                        "playerName" to cleanName,
                        "ffUid" to cleanUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (player.userId.isNotBlank()) {
                    tx.set(
                        db.collection("player_directory").document(player.userId),
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "playerName" to cleanName,
                            "referralCode" to refCode,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (player.userId.isNotBlank()) {
                    tx.set(
                        lbRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "playerName" to cleanName,
                            "matchesPlayed" to player.matchesPlayed,
                            "totalWon" to player.totalWon,
                            "monthlyWon" to existingMonthly.coerceAtMost(player.totalWon),
                            "totalKills" to existingLbKills,
                            "profileImageBase64" to player.profileImageBase64,
                            "proBadgeEnabled" to player.proBadgeEnabled,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerAvatar(imageBase64: String): Result<Unit> {
        val cleanBase64 = imageBase64.trim()
        if (cleanBase64.length > 210_000) {
            return Result.failure(IllegalArgumentException("Profile image is too large. Please crop a smaller image."))
        }
        var docPath = "players"
        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val lbRef = db.collection("leaderboard_entries").document(uid)
            docPath = playerRef.path
            db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player profile not found.")
                if (player.banned) {
                    error("Account ${player.userId} is banned.")
                }
                val lbSnap = tx.get(lbRef)
                val existingMonthly = lbSnap.getDouble("monthlyWon") ?: 0.0
                val existingLbKills = (lbSnap.getLong("totalKills") ?: player.totalKills.toLong()).toInt().coerceAtLeast(0)

                tx.update(
                    playerRef,
                    mapOf(
                        "profileImageBase64" to cleanBase64,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (player.userId.isNotBlank()) {
                    tx.set(
                        lbRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "playerName" to player.playerName.ifBlank { "Player ${player.userId.takeLast(4)}" }.take(40),
                            "matchesPlayed" to player.matchesPlayed,
                            "totalWon" to player.totalWon,
                            "monthlyWon" to existingMonthly.coerceAtMost(player.totalWon),
                            "totalKills" to existingLbKills,
                            "profileImageBase64" to cleanBase64,
                            "proBadgeEnabled" to player.proBadgeEnabled,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun adminSetProBadge(
        targetAuthUid: String,
        grantBadge: Boolean,
        reason: String = ""
    ): Result<UserEntity> {
        val path = "players/$targetAuthUid"
        return try {
            val adminUid = requireUserId()
            val adminEmail = auth.currentUser?.email?.trim().orEmpty().ifBlank { "Admin" }.take(120)
            val playerRef = db.document(path)
            val lbRef = db.collection("leaderboard_entries").document(targetAuthUid)
            val auditRef = db.collection("badge_audit_logs").document()

            val updated = db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player not found.")
                val lbSnap = tx.get(lbRef)
                val existingMonthly = lbSnap.getDouble("monthlyWon") ?: 0.0
                val existingLbKills = (lbSnap.getLong("totalKills") ?: player.totalKills.toLong()).toInt().coerceAtLeast(0)

                tx.update(
                    playerRef,
                    mapOf(
                        "proBadgeEnabled" to grantBadge,
                        "proBadgeGrantedBy" to if (grantBadge) adminEmail else "",
                        "proBadgeGrantedAt" to if (grantBadge) FieldValue.serverTimestamp() else null,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (player.userId.isNotBlank()) {
                    tx.set(
                        lbRef,
                        mapOf(
                            "authUid" to player.authUid,
                            "userId" to player.userId,
                            "playerName" to player.playerName.ifBlank { "Player ${player.userId.takeLast(4)}" }.take(40),
                            "matchesPlayed" to player.matchesPlayed,
                            "totalWon" to player.totalWon,
                            "monthlyWon" to existingMonthly.coerceAtMost(player.totalWon),
                            "totalKills" to existingLbKills,
                            "profileImageBase64" to player.profileImageBase64,
                            "proBadgeEnabled" to grantBadge,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    auditRef,
                    mapOf(
                        "targetAuthUid" to player.authUid,
                        "targetUserId" to player.userId,
                        "targetPlayerName" to player.playerName.ifBlank { "Player ${player.userId.takeLast(4)}" }.take(40),
                        "action" to if (grantBadge) BadgeActionType.GRANTED else BadgeActionType.REVOKED,
                        "reason" to reason.trim().ifBlank {
                            if (grantBadge) "Granted via Admin Panel" else "Revoked via Admin Panel"
                        }.take(200),
                        "adminAuthUid" to adminUid,
                        "adminEmail" to adminEmail,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                player.copy(
                    proBadgeEnabled = grantBadge,
                    proBadgeGrantedBy = if (grantBadge) adminEmail else ""
                )
            }.await()
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinTournament(
        tournamentId: String,
        inGameName: String,
        ffUid: String,
        teamSize: Int = 1,
        teammateUids: List<String> = emptyList(),
        teammateNames: List<String> = emptyList(),
        teamShortName: String = "",
        teamFullName: String = "",
        teamLogoUrl: String = ""
    ): Result<RegistrationEntity> {
        val cleanIgn = inGameName.replace(",", " ").trim()
        val cleanUid = ffUid.replace(",", "").trim()
        val sanitizedNames = teammateNames.map { it.replace(",", " ").trim() }
        val sanitizedUids = teammateUids.map { it.replace(",", "").trim() }
        val normalizedShort = normalizeTeamShortName(teamShortName)
        val cleanFullTeam = teamFullName.trim().take(60)
        val cleanLogoUrl = teamLogoUrl.trim().take(400)

        if (!isValidFreeFireName(cleanIgn)) {
            return Result.failure(
                IllegalArgumentException("রুমে জয়েন করতে অবশ্যই Player 1 এর Free Fire Game ID Name (কমপক্ষে ২ অক্ষর) দিতে হবে।")
            )
        }
        if (!isValidFreeFireUid(cleanUid)) {
            return Result.failure(
                IllegalArgumentException("রুমে জয়েন করতে অবশ্যই Player 1 এর সঠিক Free Fire UID (কমপক্ষে ৫ ডিজিট সংখ্যা) দিতে হবে।")
            )
        }

        val path = "registrations/${tournamentId}"
        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val tourRef = db.collection("tournaments").document(tournamentId)
            val regRef = db.collection("registrations").document("${tournamentId}_$uid")
            val lbRef = db.collection("leaderboard_entries").document(uid)
            val txRef = db.collection("wallet_transactions").document()
            val refBonusTxRef = db.collection("wallet_transactions").document()

            val joined = db.runTransaction { tx ->
                val playerSnap = tx.get(playerRef)
                val player = playerSnap.toObject(UserEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: error("Player account not found.")
                if (player.banned) {
                    error("Account ${player.userId} is banned: ${player.banReason.ifBlank { "Fair play violation" }}")
                }
                val tourSnap = tx.get(tourRef)
                val tournament = tourSnap.toObject(TournamentEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: error("Tournament not found.")

                val lbSnap = tx.get(lbRef)
                val existingMonthly = lbSnap.getDouble("monthlyWon") ?: 0.0
                val existingLbKills = (lbSnap.getLong("totalKills") ?: player.totalKills.toLong()).toInt().coerceAtLeast(0)
                val referrerAuthUid = player.referredByAuthUid.trim()
                val referrerRef = if (referrerAuthUid.isNotEmpty() && referrerAuthUid != uid) {
                    db.collection("players").document(referrerAuthUid)
                } else null
                val referrerSnap = referrerRef?.let { tx.get(it) }

                val existingRegSnap = tx.get(regRef)
                val isProLegend = isProLegendMode(tournament.mode)
                val shortLockRef = if (isProLegend && isValidTeamShortName(normalizedShort)) {
                    tourRef.collection("team_short_names").document(normalizedShort)
                } else null
                val shortLockSnap = shortLockRef?.let { tx.get(it) }

                if (tournament.status == TournamentStatus.COMPLETED) {
                    error("This tournament is already completed.")
                }
                if (existingRegSnap.exists()) {
                    error("You already joined this tournament.")
                }
                if (tournament.joinedCount >= tournament.maxSlots) {
                    error("All ${tournament.maxSlots} slots are full.")
                }
                if (isProLegend) {
                    if (!isValidTeamShortName(normalizedShort)) {
                        error("Enter a valid Team Short Name (2–8 letters/numbers, e.g. REC).")
                    }
                    if (!isValidTeamFullName(cleanFullTeam)) {
                        error("Enter your Team Full Name (2–60 characters, e.g. Royal Sports Club).")
                    }
                    if (shortLockSnap?.exists() == true) {
                        error("Team Short Name '$normalizedShort' is already taken in this match.")
                    }
                }

                val requiredTeamSize = requiredTeamSizeForMode(tournament.mode)
                if (teamSize != requiredTeamSize) {
                    error("${tournament.mode} requires strictly $requiredTeamSize players.")
                }
                val requiredTeammates = (requiredTeamSize - 1).coerceAtLeast(0)
                val cleanTeammatesUids = sanitizedUids.take(requiredTeammates)
                val cleanTeammatesNames = sanitizedNames.take(requiredTeammates)

                if (cleanTeammatesNames.size < requiredTeammates || cleanTeammatesNames.any { !isValidFreeFireName(it) }) {
                    error("রুমে জয়েন করতে $requiredTeamSize জন প্লেয়ারের সবার Free Fire Game ID Name দিতে হবে।")
                }
                if (cleanTeammatesUids.size < requiredTeammates || cleanTeammatesUids.any { !isValidFreeFireUid(it) }) {
                    error("রুমে জয়েন করতে $requiredTeamSize জন প্লেয়ারের সবার সঠিক Free Fire UID (সংখ্যা) দিতে হবে।")
                }
                val allUids = listOf(cleanUid) + cleanTeammatesUids
                if (allUids.distinct().size != allUids.size) {
                    error("প্রতিটি প্লেয়ারের জন্য আলাদা Free Fire UID দিতে হবে।")
                }

                val totalFee = calculateEntryFee(tournament.mode, tournament.entryFee, requiredTeamSize)
                if (player.walletBalance < totalFee) {
                    error("Insufficient wallet balance. Need ৳${totalFee.toInt()}.")
                }

                val slotNumber = tournament.joinedCount + 1
                val teammatesUidsJoined = cleanTeammatesUids.joinToString(", ").take(160)
                val teammatesNamesJoined = cleanTeammatesNames.joinToString(", ").take(200)
                val newMatchesPlayed = player.matchesPlayed + 1
                val generatedTeamId = if (isProLegend || normalizedShort.isNotEmpty()) {
                    "TM-${normalizedShort.ifBlank { uid.take(4).uppercase() }}-${slotNumber.toString().padStart(2, '0')}"
                } else ""
                val teamApprovalStatus = if (isProLegend) TeamApprovalStatus.PENDING else TeamApprovalStatus.NONE

                tx.update(
                    playerRef,
                    mapOf(
                        "walletBalance" to (player.walletBalance - totalFee),
                        "matchesPlayed" to newMatchesPlayed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    tourRef,
                    mapOf(
                        "joinedCount" to slotNumber,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (shortLockRef != null) {
                    tx.set(
                        shortLockRef,
                        mapOf(
                            "registrationId" to regRef.id,
                            "authUid" to uid,
                            "teamShortName" to normalizedShort,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    regRef,
                    mapOf(
                        "tournamentId" to tournamentId,
                        "authUid" to uid,
                        "userId" to player.userId,
                        "inGameName" to cleanIgn.take(40),
                        "ffUid" to cleanUid.take(30),
                        "teamSize" to requiredTeamSize,
                        "teammateNames" to teammatesNamesJoined,
                        "teammateUids" to teammatesUidsJoined,
                        "slotNumber" to slotNumber,
                        "entryFeePaid" to totalFee,
                        "killsAwarded" to 0,
                        "prizeWon" to 0.0,
                        "teamId" to generatedTeamId,
                        "teamShortName" to normalizedShort,
                        "teamFullName" to cleanFullTeam,
                        "teamLogoUrl" to cleanLogoUrl,
                        "teamApprovalStatus" to teamApprovalStatus,
                        "placementPoints" to 0,
                        "totalPoints" to 0,
                        "teamRanking" to 0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val lbName = player.playerName.ifBlank { cleanIgn }.take(40)
                tx.set(
                    lbRef,
                    mapOf(
                        "authUid" to uid,
                        "userId" to player.userId,
                        "playerName" to lbName,
                        "matchesPlayed" to newMatchesPlayed,
                        "totalWon" to player.totalWon,
                        "monthlyWon" to existingMonthly.coerceAtMost(player.totalWon),
                        "totalKills" to existingLbKills,
                        "profileImageBase64" to player.profileImageBase64,
                        "proBadgeEnabled" to player.proBadgeEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (totalFee > 0) {
                    val label = if (requiredTeamSize > 1) "$requiredTeamSize Players" else "Solo"
                    tx.set(
                        txRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "type" to TransactionType.ENTRY_FEE,
                            "amount" to totalFee,
                            "method" to "Arena Wallet",
                            "accountOrSender" to tournament.title.take(80),
                            "referenceCode" to "MATCH-${tournamentId.take(12)}",
                            "status" to TransactionStatus.COMPLETED,
                            "note" to "Entry fee for ${tournament.title} ($label)".take(200),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )

                    val commission = calculateReferralCommission(totalFee)
                    val referrer = referrerSnap?.takeIf { it.exists() }?.toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    if (referrerRef != null && referrer != null && !referrer.banned && commission > 0.0) {
                        val nextReferrerBal = round((referrer.walletBalance + commission) * 100.0) / 100.0
                        val nextReferrerEarn = round((referrer.referralEarnings + commission) * 100.0) / 100.0
                        tx.update(
                            referrerRef,
                            mapOf(
                                "walletBalance" to nextReferrerBal,
                                "referralEarnings" to nextReferrerEarn,
                                "lastCommissionRegId" to regRef.id,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        tx.set(
                            refBonusTxRef,
                            mapOf(
                                "authUid" to referrer.authUid,
                                "userId" to referrer.userId,
                                "type" to TransactionType.REFERRAL_BONUS,
                                "amount" to commission,
                                "method" to "Referral 1%",
                                "accountOrSender" to player.userId,
                                "referenceCode" to "REF-${tournamentId.take(12)}",
                                "status" to TransactionStatus.COMPLETED,
                                "note" to "1% commission from ${player.playerName} (${player.userId})".take(200),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }

                RegistrationEntity(
                    id = regRef.id,
                    tournamentId = tournamentId,
                    authUid = uid,
                    userId = player.userId,
                    inGameName = cleanIgn.take(40),
                    ffUid = cleanUid.take(30),
                    teamSize = requiredTeamSize,
                    teammateNames = teammatesNamesJoined,
                    teammateUids = teammatesUidsJoined,
                    slotNumber = slotNumber,
                    entryFeePaid = totalFee,
                    teamId = generatedTeamId,
                    teamShortName = normalizedShort,
                    teamFullName = cleanFullTeam,
                    teamLogoUrl = cleanLogoUrl,
                    teamApprovalStatus = teamApprovalStatus
                )
            }.await()

            Result.success(joined)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRegistrationRoster(
        tournamentId: String,
        inGameName: String,
        ffUid: String,
        teammateUids: List<String> = emptyList(),
        teammateNames: List<String> = emptyList(),
        teamLogoUrl: String? = null
    ): Result<Unit> {
        val cleanIgn = inGameName.replace(",", " ").trim()
        val cleanUid = ffUid.replace(",", "").trim()
        val sanitizedNames = teammateNames.map { it.replace(",", " ").trim() }
        val sanitizedUids = teammateUids.map { it.replace(",", "").trim() }

        if (!isValidFreeFireName(cleanIgn)) {
            return Result.failure(
                IllegalArgumentException("অবশ্যই Player 1 এর Free Fire Game ID Name (কমপক্ষে ২ অক্ষর) দিতে হবে।")
            )
        }
        if (!isValidFreeFireUid(cleanUid)) {
            return Result.failure(
                IllegalArgumentException("অবশ্যই Player 1 এর সঠিক Free Fire UID (কমপক্ষে ৫ ডিজিট সংখ্যা) দিতে হবে।")
            )
        }

        val path = "registrations/${tournamentId}"
        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val tourRef = db.collection("tournaments").document(tournamentId)
            val regRef = db.collection("registrations").document("${tournamentId}_$uid")

            db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player account not found.")
                if (player.banned) {
                    error("Account ${player.userId} is banned.")
                }

                val tournament = tx.get(tourRef).toObject(
                    TournamentEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Tournament not found.")

                if (!canEditRegistrationRoster(tournament, System.currentTimeMillis())) {
                    error("ম্যাচ শুরু হওয়ার ১০ মিনিট আগে নাম ও Free Fire UID পরিবর্তনের সময় শেষ হয়ে গেছে।")
                }

                val regSnap = tx.get(regRef)
                val reg = regSnap.toObject(
                    RegistrationEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Your match registration was not found.")

                if (reg.authUid != uid) {
                    error("You can only edit your own registered roster.")
                }

                val requiredTeamSize = reg.teamSize.coerceIn(1, 4)
                val requiredTeammates = (requiredTeamSize - 1).coerceAtLeast(0)
                val cleanTeammatesUids = sanitizedUids.take(requiredTeammates)
                val cleanTeammatesNames = sanitizedNames.take(requiredTeammates)

                if (cleanTeammatesNames.size < requiredTeammates || cleanTeammatesNames.any { !isValidFreeFireName(it) }) {
                    error("$requiredTeamSize জন প্লেয়ারের সবার Free Fire Game ID Name দিতে হবে।")
                }
                if (cleanTeammatesUids.size < requiredTeammates || cleanTeammatesUids.any { !isValidFreeFireUid(it) }) {
                    error("$requiredTeamSize জন প্লেয়ারের সবার সঠিক Free Fire UID (সংখ্যা) দিতে হবে।")
                }

                val allUids = listOf(cleanUid) + cleanTeammatesUids
                if (allUids.distinct().size != allUids.size) {
                    error("প্রতিটি প্লেয়ারের জন্য আলাদা Free Fire UID দিতে হবে।")
                }

                val updateMap = mutableMapOf<String, Any>(
                    "inGameName" to cleanIgn.take(40),
                    "ffUid" to cleanUid.take(30),
                    "teammateNames" to cleanTeammatesNames.joinToString(", ").take(200),
                    "teammateUids" to cleanTeammatesUids.joinToString(", ").take(160),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (teamLogoUrl != null) {
                    updateMap["teamLogoUrl"] = teamLogoUrl.trim().take(400)
                }
                tx.update(regRef, updateMap)
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePaymentNumbers(numbers: PaymentNumbers): Result<Unit> {
        val path = "config/payment_numbers"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "bkash" to numbers.bkash.trim().take(30),
                    "nagad" to numbers.nagad.trim().take(30),
                    "rocket" to numbers.rocket.trim().take(30),
                    "binancePay" to numbers.binancePay.trim().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> {
        val path = "config/app_settings"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "supportTelegram" to settings.supportTelegram.trim().take(120),
                    "supportWhatsapp" to settings.supportWhatsapp.trim().take(60),
                    "supportPhone" to settings.supportPhone.trim().take(40),
                    "depositVideoUrl" to settings.depositVideoUrl.trim().take(200),
                    "giftVideoUrl" to settings.giftVideoUrl.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun savePromoBanner(
        bannerId: String?,
        placement: String,
        title: String,
        subtitle: String,
        ctaLabel: String,
        targetAction: String,
        actionUrl: String,
        imageUrl: String,
        imageBase64: String,
        active: Boolean,
        sortOrder: Int
    ): Result<Unit> {
        val cleanPlacement = when (placement.trim().uppercase()) {
            PromoPlacement.WELCOME -> PromoPlacement.WELCOME
            PromoPlacement.BOTH -> PromoPlacement.BOTH
            else -> PromoPlacement.HOME
        }
        val cleanAction = targetAction.trim().lowercase().let {
            if (it in setOf("matches", "live", "refer", "payments", "support", "url", "none")) it else "matches"
        }
        val cleanTitle = title.trim().take(80)
        val cleanSubtitle = subtitle.trim().take(180)
        val cleanCta = ctaLabel.trim().take(40)
        val cleanActionUrl = actionUrl.trim().take(500)
        val cleanImageUrl = imageUrl.trim().take(500)
        val cleanBase64 = imageBase64.trim()

        if (cleanBase64.isEmpty() && cleanImageUrl.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please pick an image from your gallery or enter an image URL."))
        }
        if (cleanBase64.length > 420_000) {
            return Result.failure(IllegalArgumentException("Selected image is too large. Please pick a smaller image."))
        }
        if (cleanImageUrl.isNotEmpty() &&
            !cleanImageUrl.startsWith("https://", ignoreCase = true) &&
            !cleanImageUrl.startsWith("http://", ignoreCase = true)
        ) {
            return Result.failure(IllegalArgumentException("Image URL must start with https:// or http://"))
        }
        if (cleanAction == "url" && cleanActionUrl.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter the advertisement link URL."))
        }

        val cleanId = bannerId?.trim()?.takeIf { it.isNotEmpty() }
        val path = if (cleanId == null) "promo_banners" else "promo_banners/$cleanId"
        return try {
            requireUserId()
            val safeOrder = sortOrder.coerceIn(1, 999)
            if (cleanId == null) {
                db.collection("promo_banners").document().set(
                    mapOf(
                        "placement" to cleanPlacement,
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "ctaLabel" to cleanCta,
                        "targetAction" to cleanAction,
                        "actionUrl" to cleanActionUrl,
                        "imageUrl" to cleanImageUrl,
                        "imageBase64" to cleanBase64,
                        "active" to active,
                        "sortOrder" to safeOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("promo_banners").document(cleanId).update(
                    mapOf(
                        "placement" to cleanPlacement,
                        "title" to cleanTitle,
                        "subtitle" to cleanSubtitle,
                        "ctaLabel" to cleanCta,
                        "targetAction" to cleanAction,
                        "actionUrl" to cleanActionUrl,
                        "imageUrl" to cleanImageUrl,
                        "imageBase64" to cleanBase64,
                        "active" to active,
                        "sortOrder" to safeOrder,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePromoBannerActive(bannerId: String, active: Boolean): Result<Unit> {
        val cleanId = bannerId.trim()
        if (cleanId.isEmpty()) return Result.failure(IllegalArgumentException("Invalid banner ID."))
        val path = "promo_banners/$cleanId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePromoBanner(bannerId: String): Result<Unit> {
        val cleanId = bannerId.trim()
        if (cleanId.isEmpty()) return Result.failure(IllegalArgumentException("Invalid banner ID."))
        val path = "promo_banners/$cleanId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun lookupDirectoryUserById(userIdInput: String): Result<PlayerDirectoryEntry> {
        val normalizedId = normalizeUserIdInput(userIdInput)
            ?: return Result.failure(IllegalArgumentException("Enter a valid 10-digit User ID."))
        val path = "player_directory/$normalizedId"
        return try {
            requireUserId()
            val snap = db.document(path).get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No player found with User ID $normalizedId."))
            }
            val entry = snap.toObject(PlayerDirectoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Invalid directory record."))
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun sendGiftBalance(
        recipientUserIdInput: String,
        amount: Double,
        note: String = ""
    ): Result<GiftTransferEntity> {
        if (amount < 10.0) {
            return Result.failure(IllegalArgumentException("Minimum gift amount is ৳10."))
        }
        val normalizedTargetId = normalizeUserIdInput(recipientUserIdInput)
            ?: return Result.failure(IllegalArgumentException("Enter a valid friend App User ID."))
        val cleanNote = note.trim().ifEmpty { "Gift to friend" }.take(120)
        val path = "gift_transfers"

        return try {
            val uid = requireUserId()
            val dirSnap = db.collection("player_directory").document(normalizedTargetId).get().await()
            val dirEntry = dirSnap.toObject(PlayerDirectoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("No player found with App User ID $normalizedTargetId."))

            if (dirEntry.authUid == uid) {
                return Result.failure(IllegalArgumentException("You cannot send a gift to your own account."))
            }

            val senderRef = db.collection("players").document(uid)
            val recipientRef = db.collection("players").document(dirEntry.authUid)
            val giftRef = db.collection("gift_transfers").document()
            val senderTxRef = db.collection("wallet_transactions").document()
            val recipientTxRef = db.collection("wallet_transactions").document()

            val giftRecord = db.runTransaction { tx ->
                val sender = tx.get(senderRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Sender profile not found.")
                val recipient = tx.get(recipientRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Recipient profile not found.")

                if (sender.banned) {
                    error("Account ${sender.userId} is banned.")
                }
                if (recipient.banned) {
                    error("Recipient ${recipient.userId} is currently suspended.")
                }
                if (sender.walletBalance < amount) {
                    error("Insufficient wallet balance (Available: ৳${sender.walletBalance.toInt()}).")
                }

                tx.set(
                    giftRef,
                    mapOf(
                        "senderAuthUid" to sender.authUid,
                        "senderUserId" to sender.userId,
                        "recipientAuthUid" to recipient.authUid,
                        "recipientUserId" to recipient.userId,
                        "amount" to amount,
                        "note" to cleanNote,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    senderRef,
                    mapOf(
                        "walletBalance" to (sender.walletBalance - amount),
                        "lastGiftTransferId" to giftRef.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    recipientRef,
                    mapOf(
                        "walletBalance" to (recipient.walletBalance + amount),
                        "lastReceivedGiftId" to giftRef.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    senderTxRef,
                    mapOf(
                        "authUid" to sender.authUid,
                        "userId" to sender.userId,
                        "type" to TransactionType.GIFT_SENT,
                        "amount" to amount,
                        "method" to "Gift Balance",
                        "accountOrSender" to recipient.userId,
                        "referenceCode" to "GIFT-${giftRef.id.take(10).uppercase()}",
                        "status" to TransactionStatus.COMPLETED,
                        "note" to "Gift sent to ${recipient.playerName} (${recipient.userId})".take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    recipientTxRef,
                    mapOf(
                        "authUid" to recipient.authUid,
                        "userId" to recipient.userId,
                        "type" to TransactionType.GIFT_RECEIVED,
                        "amount" to amount,
                        "method" to "Gift Balance",
                        "accountOrSender" to sender.userId,
                        "referenceCode" to "GIFT-${giftRef.id.take(10).uppercase()}",
                        "status" to TransactionStatus.COMPLETED,
                        "note" to "Gift received from ${sender.playerName} (${sender.userId})".take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                GiftTransferEntity(
                    id = giftRef.id,
                    senderAuthUid = sender.authUid,
                    senderUserId = sender.userId,
                    recipientAuthUid = recipient.authUid,
                    recipientUserId = recipient.userId,
                    amount = amount,
                    note = cleanNote
                )
            }.await()

            Result.success(giftRecord)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun applyReferralCode(rawCode: String): Result<String> {
        val cleanCode = rawCode.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (cleanCode.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid Referral Code (e.g. FLCO000001)."))
        }
        val path = "player_directory"
        return try {
            val uid = requireUserId()
            val dirSnap = db.collection(path)
                .whereEqualTo("referralCode", cleanCode)
                .limit(1)
                .get()
                .await()
            val referrerDir = dirSnap.documents.firstOrNull()?.toObject(
                PlayerDirectoryEntry::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalArgumentException("No player found with referral code $cleanCode."))

            if (referrerDir.authUid == uid) {
                return Result.failure(IllegalArgumentException("You cannot use your own referral code."))
            }

            val callerRef = db.collection("players").document(uid)
            val referrerRef = db.collection("players").document(referrerDir.authUid)

            val appliedMsg = db.runTransaction { tx ->
                val caller = tx.get(callerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player profile not found.")
                val referrer = tx.get(referrerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Referrer account not found.")

                if (caller.banned) error("Your account is banned.")
                if (referrer.banned) error("Referrer account is suspended.")
                if (caller.referredByAuthUid.isNotBlank()) {
                    error("You already applied referral code ${caller.referredByUserId}.")
                }

                tx.update(
                    callerRef,
                    mapOf(
                        "referredByAuthUid" to referrer.authUid,
                        "referredByUserId" to referrer.userId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    referrerRef,
                    mapOf(
                        "referralCount" to (referrer.referralCount + 1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                "Linked to ${referrer.playerName} (${referrer.userId})! They earn 1% on your paid matches."
            }.await()

            Result.success(appliedMsg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddPaymentToken(
        method: String,
        trxId: String,
        amount: Double,
        senderHint: String = ""
    ): Result<String> {
        val cleanTrx = trxId.trim().uppercase().replace(" ", "")
        if (cleanTrx.length < 4 || cleanTrx.length > 40) {
            return Result.failure(IllegalArgumentException("Enter a valid TrxID (4–40 characters)."))
        }
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Enter a valid positive amount."))
        }
        val tokenId = makeTokenDocId(method, cleanTrx)
        val path = "verified_payment_tokens/$tokenId"

        return try {
            requireUserId()
            val tokenRef = db.collection("verified_payment_tokens").document(tokenId)
            val existingPendingSnap = db.collection("wallet_transactions")
                .whereEqualTo("type", TransactionType.DEPOSIT)
                .whereEqualTo("method", method)
                .whereEqualTo("referenceCode", cleanTrx)
                .get()
                .await()

            val alreadyApproved = existingPendingSnap.documents.any {
                it.getString("status") == TransactionStatus.APPROVED
            }
            if (alreadyApproved) {
                return Result.failure(IllegalArgumentException("TrxID $cleanTrx for $method has already been credited."))
            }

            val pendingDoc = existingPendingSnap.documents.firstOrNull {
                it.getString("status") == TransactionStatus.PENDING
            }
            val pendingTx = pendingDoc?.toObject(
                WalletTransactionEntity::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val msg = db.runTransaction { tx ->
                if (tx.get(tokenRef).exists()) {
                    error("TrxID $cleanTrx for $method is already recorded.")
                }

                if (pendingTx != null && pendingDoc != null && abs(pendingTx.amount - amount) < 0.01) {
                    val playerRef = db.collection("players").document(pendingTx.authUid)
                    val player = tx.get(playerRef).toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Pending player not found.")

                    tx.set(
                        tokenRef,
                        mapOf(
                            "method" to method,
                            "trxId" to cleanTrx,
                            "amount" to amount,
                            "senderHint" to senderHint.trim().take(40),
                            "claimed" to true,
                            "claimedByUserId" to player.userId,
                            "claimedByAuthUid" to player.authUid,
                            "claimedAt" to FieldValue.serverTimestamp(),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + pendingTx.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        pendingDoc.reference,
                        mapOf(
                            "status" to TransactionStatus.APPROVED,
                            "note" to "${pendingTx.note} • Auto-matched by TrxID".take(200),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    "TrxID $cleanTrx matched pending deposit & auto-credited ৳${amount.toInt()} to ${player.userId}!"
                } else {
                    tx.set(
                        tokenRef,
                        mapOf(
                            "method" to method,
                            "trxId" to cleanTrx,
                            "amount" to amount,
                            "senderHint" to senderHint.trim().take(40),
                            "claimed" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    "TrxID $cleanTrx (৳${amount.toInt()}) saved! Player wallet auto-credits when they submit it."
                }
            }.await()

            Result.success(msg)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePaymentToken(token: VerifiedPaymentTokenEntity): Result<Unit> {
        val path = "verified_payment_tokens/${token.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun requestDeposit(
        amount: Double,
        method: String,
        senderNumber: String,
        trxId: String
    ): Result<DepositOutcome> {
        if (amount <= 0) return Result.failure(IllegalArgumentException("Enter a valid deposit amount."))
        val cleanSender = senderNumber.trim().take(80)
        val cleanTrx = trxId.trim().uppercase().replace(" ", "").take(60)
        if (cleanSender.length < 4) return Result.failure(IllegalArgumentException("Enter a valid sender number."))
        if (cleanTrx.length < 4) return Result.failure(IllegalArgumentException("Enter a valid Transaction ID (TrxID)."))

        val tokenId = makeTokenDocId(method, cleanTrx)
        val path = "wallet_transactions"

        return try {
            val uid = requireUserId()
            val myTxSnap = db.collection("wallet_transactions")
                .whereEqualTo("authUid", uid)
                .get()
                .await()

            val myDeposits = myTxSnap.toObjects(
                WalletTransactionEntity::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).filter { it.type == TransactionType.DEPOSIT && it.method == method && it.referenceCode == cleanTrx }

            if (myDeposits.any { it.status == TransactionStatus.APPROVED }) {
                return Result.failure(IllegalArgumentException("This TrxID ($cleanTrx) has already been credited."))
            }

            val playerRef = db.collection("players").document(uid)
            val tokenRef = db.collection("verified_payment_tokens").document(tokenId)
            val txRef = db.collection("wallet_transactions").document()

            val outcome = db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("User not found.")
                if (player.banned) {
                    error("Account ${player.userId} is banned: ${player.banReason.ifBlank { "Fair play violation" }}")
                }

                val tokenSnap = tx.get(tokenRef)
                if (tokenSnap.exists()) {
                    val token = tokenSnap.toObject(
                        VerifiedPaymentTokenEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Invalid token.")

                    if (token.claimed) {
                        error("This TrxID ($cleanTrx) was already claimed.")
                    }
                    if (abs(token.amount - amount) >= 0.01) {
                        error("Amount mismatch! TrxID $cleanTrx is verified for ৳${token.amount.toInt()}, not ৳${amount.toInt()}.")
                    }

                    tx.update(
                        tokenRef,
                        mapOf(
                            "claimed" to true,
                            "claimedByUserId" to player.userId,
                            "claimedByAuthUid" to uid,
                            "claimedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + amount),
                            "lastClaimedTokenId" to tokenId,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tx.set(
                        txRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "type" to TransactionType.DEPOSIT,
                            "amount" to amount,
                            "method" to method,
                            "accountOrSender" to cleanSender,
                            "referenceCode" to cleanTrx,
                            "status" to TransactionStatus.APPROVED,
                            "note" to "Auto-verified via $method TrxID",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    DepositOutcome(autoApproved = true, amount = amount, trxId = cleanTrx)
                } else {
                    if (myDeposits.any { it.status == TransactionStatus.PENDING }) {
                        error("This TrxID ($cleanTrx) is already pending verification.")
                    }
                    tx.set(
                        txRef,
                        mapOf(
                            "authUid" to uid,
                            "userId" to player.userId,
                            "type" to TransactionType.DEPOSIT,
                            "amount" to amount,
                            "method" to method,
                            "accountOrSender" to cleanSender,
                            "referenceCode" to cleanTrx,
                            "status" to TransactionStatus.PENDING,
                            "note" to "Deposit via $method (Waiting for TrxID match)",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    DepositOutcome(autoApproved = false, amount = amount, trxId = cleanTrx)
                }
            }.await()

            Result.success(outcome)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun requestWithdraw(
        amount: Double,
        method: String,
        receiverNumber: String
    ): Result<Unit> {
        if (amount < 20) return Result.failure(IllegalArgumentException("Minimum withdrawal is ৳20."))
        val cleanReceiver = receiverNumber.trim().take(80)
        if (cleanReceiver.length < 4) return Result.failure(IllegalArgumentException("Enter a valid receiver number."))
        val path = "wallet_transactions"

        return try {
            val uid = requireUserId()
            val playerRef = db.collection("players").document(uid)
            val txRef = db.collection("wallet_transactions").document()

            db.runTransaction { tx ->
                val player = tx.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("User not found.")
                if (player.banned) {
                    error("Account ${player.userId} is banned: ${player.banReason.ifBlank { "Fair play violation" }}")
                }
                if (player.walletBalance < amount) {
                    error("Insufficient balance (Available: ৳${player.walletBalance.toInt()}).")
                }
                tx.update(
                    playerRef,
                    mapOf(
                        "walletBalance" to (player.walletBalance - amount),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    txRef,
                    mapOf(
                        "authUid" to uid,
                        "userId" to player.userId,
                        "type" to TransactionType.WITHDRAW,
                        "amount" to amount,
                        "method" to method,
                        "accountOrSender" to cleanReceiver,
                        "referenceCode" to "WD-${System.currentTimeMillis().toString().takeLast(6)}",
                        "status" to TransactionStatus.PENDING,
                        "note" to "Withdrawal to $method ($cleanReceiver)".take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun approveTransaction(txId: String): Result<Unit> {
        val path = "wallet_transactions/$txId"
        return try {
            requireUserId()
            val txRef = db.document(path)
            db.runTransaction { tr ->
                val item = tr.get(txRef).toObject(
                    WalletTransactionEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Transaction not found.")
                if (item.status != TransactionStatus.PENDING) error("Transaction already processed.")

                if (item.type == TransactionType.DEPOSIT) {
                    val playerRef = db.collection("players").document(item.authUid)
                    val player = tr.get(playerRef).toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Player not found.")
                    tr.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + item.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tr.update(
                    txRef,
                    mapOf(
                        "status" to TransactionStatus.APPROVED,
                        "note" to "${item.note} • Approved".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun rejectTransaction(txId: String): Result<Unit> {
        val path = "wallet_transactions/$txId"
        return try {
            requireUserId()
            val txRef = db.document(path)
            db.runTransaction { tr ->
                val item = tr.get(txRef).toObject(
                    WalletTransactionEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Transaction not found.")
                if (item.status != TransactionStatus.PENDING) error("Transaction already processed.")

                if (item.type == TransactionType.WITHDRAW) {
                    val playerRef = db.collection("players").document(item.authUid)
                    val player = tr.get(playerRef).toObject(
                        UserEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: error("Player not found.")
                    tr.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + item.amount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tr.update(
                    txRef,
                    mapOf(
                        "status" to TransactionStatus.REJECTED,
                        "note" to "${item.note} • Rejected".take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTournament(
        title: String,
        mode: String,
        mapName: String,
        entryFee: Double,
        prizePool: Double,
        perKillReward: Double,
        maxSlots: Int,
        matchTimeText: String,
        rulesSummary: String,
        matchStartEpochMs: Long = 0L
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.length !in 3..80) return Result.failure(IllegalArgumentException("Title must be 3–80 characters."))
        if (maxSlots !in 2..100) return Result.failure(IllegalArgumentException("Max slots must be between 2 and 100."))
        val path = "tournaments"
        val cleanSchedule = matchTimeText.trim().ifEmpty { "Soon" }.take(60)
        val resolvedStartMs = resolveMatchStartEpochMs(
            matchStartEpochMs = matchStartEpochMs,
            matchTimeText = cleanSchedule,
            anchorEpochMs = System.currentTimeMillis()
        ).coerceAtLeast(0L)

        return try {
            requireUserId()
            val existingToursSnap = db.collection(path).get().await()
            val maxExistingSerial = existingToursSnap.documents.maxOfOrNull { doc ->
                (doc.getLong("roomSerialNumber") ?: 0L).toInt()
            } ?: 0
            val floorSerial = maxOf(maxExistingSerial, existingToursSnap.size()) + 1

            val counterRef = db.collection("counters").document("tournaments")
            val tourRef = db.collection(path).document()

            db.runTransaction { tr ->
                val counterSnap = tr.get(counterRef)
                val assignedSerial = if (counterSnap.exists()) {
                    val seq = (counterSnap.getLong("nextSeq") ?: 1L).toInt()
                    maxOf(seq, floorSerial)
                } else {
                    floorSerial
                }

                tr.set(
                    counterRef,
                    mapOf(
                        "nextSeq" to (assignedSerial + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tr.set(
                    tourRef,
                    mapOf(
                        "title" to cleanTitle,
                        "roomSerialNumber" to assignedSerial,
                        "mode" to mode,
                        "mapName" to mapName,
                        "entryFee" to entryFee.coerceAtLeast(0.0),
                        "prizePool" to prizePool.coerceAtLeast(0.0),
                        "perKillReward" to perKillReward.coerceAtLeast(0.0),
                        "maxSlots" to maxSlots,
                        "joinedCount" to 0,
                        "matchTimeText" to cleanSchedule,
                        "matchStartEpochMs" to resolvedStartMs,
                        "status" to TournamentStatus.UPCOMING,
                        "roomId" to "",
                        "roomPassword" to "",
                        "rulesSummary" to rulesSummary.trim().ifEmpty {
                            "Fair play rules apply. Room ID & Password appear before match start."
                        }.take(400),
                        "liveStreamUrl" to "",
                        "broadcastStatus" to BroadcastStatus.OFFLINE,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournamentRoomAndStatus(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        status: String,
        matchTimeText: String? = null,
        matchStartEpochMs: Long? = null,
        entryFee: Double? = null,
        liveStreamUrl: String? = null,
        broadcastStatus: String? = null
    ): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            val tourRef = db.document(path)
            db.runTransaction { tx ->
                val existing = tx.get(tourRef).toObject(
                    TournamentEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Tournament not found.")

                val updates = mutableMapOf<String, Any>(
                    "roomId" to roomId.trim().take(40),
                    "roomPassword" to roomPassword.trim().take(40),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!matchTimeText.isNullOrBlank()) {
                    updates["matchTimeText"] = matchTimeText.trim().take(60)
                }
                if (matchStartEpochMs != null && matchStartEpochMs >= 0L) {
                    updates["matchStartEpochMs"] = matchStartEpochMs
                }
                if (entryFee != null) {
                    if (entryFee < 0.0) error("Joining fee cannot be negative.")
                    if (abs(entryFee - existing.entryFee) > 0.001) {
                        if (!canEditJoiningFee(existing)) {
                            error("Joining fee cannot be changed after registration closes or match starts.")
                        }
                        updates["entryFee"] = entryFee
                    }
                }
                if (liveStreamUrl != null) {
                    updates["liveStreamUrl"] = liveStreamUrl.trim().take(400)
                }
                if (broadcastStatus != null && broadcastStatus in listOf(
                        BroadcastStatus.OFFLINE,
                        BroadcastStatus.READY,
                        BroadcastStatus.LIVE,
                        BroadcastStatus.ENDED
                    )
                ) {
                    updates["broadcastStatus"] = broadcastStatus
                }
                tx.update(tourRef, updates)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminReviewTeamIdentity(
        registrationId: String,
        teamShortName: String,
        teamFullName: String,
        teamLogoUrl: String,
        approvalStatus: String
    ): Result<Unit> {
        val normalizedShort = normalizeTeamShortName(teamShortName)
        val cleanFull = teamFullName.trim().take(60)
        val cleanLogo = teamLogoUrl.trim().take(400)
        if (!isValidTeamShortName(normalizedShort)) {
            return Result.failure(IllegalArgumentException("Team Short Name must be 2–8 letters/numbers."))
        }
        if (!isValidTeamFullName(cleanFull)) {
            return Result.failure(IllegalArgumentException("Team Full Name must be 2–60 characters."))
        }
        val path = "registrations/$registrationId"
        return try {
            requireUserId()
            val regRef = db.document(path)
            db.runTransaction { tx ->
                val reg = tx.get(regRef).toObject(
                    RegistrationEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Registration not found.")
                val tourRef = db.collection("tournaments").document(reg.tournamentId)
                val oldShort = normalizeTeamShortName(reg.teamShortName)
                val oldLockRef = if (oldShort.isNotEmpty()) tourRef.collection("team_short_names").document(oldShort) else null
                val newLockRef = tourRef.collection("team_short_names").document(normalizedShort)
                val oldLockSnap = oldLockRef?.let { tx.get(it) }
                val newLockSnap = if (normalizedShort != oldShort) tx.get(newLockRef) else oldLockSnap

                if (normalizedShort != oldShort && newLockSnap?.exists() == true) {
                    val heldByReg = newLockSnap.getString("registrationId").orEmpty()
                    if (heldByReg != reg.id) {
                        error("Team Short Name '$normalizedShort' is already used by another team in this match.")
                    }
                }

                if (oldLockRef != null && oldLockSnap?.exists() == true &&
                    (oldShort != normalizedShort || approvalStatus == TeamApprovalStatus.REJECTED)
                ) {
                    tx.delete(oldLockRef)
                }

                if (approvalStatus != TeamApprovalStatus.REJECTED) {
                    tx.set(
                        newLockRef,
                        mapOf(
                            "registrationId" to reg.id,
                            "authUid" to reg.authUid,
                            "teamShortName" to normalizedShort,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val teamId = reg.teamId.ifBlank {
                    "TM-$normalizedShort-${reg.slotNumber.coerceAtLeast(1).toString().padStart(2, '0')}"
                }
                tx.update(
                    regRef,
                    mapOf(
                        "teamId" to teamId,
                        "teamShortName" to normalizedShort,
                        "teamFullName" to cleanFull,
                        "teamLogoUrl" to cleanLogo,
                        "teamApprovalStatus" to approvalStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateTeamBroadcastScore(
        registrationId: String,
        placementPoints: Int,
        teamRanking: Int
    ): Result<Unit> {
        if (placementPoints < 0) return Result.failure(IllegalArgumentException("Placement points cannot be negative."))
        if (teamRanking !in 0..100) return Result.failure(IllegalArgumentException("Team ranking must be 0–100."))
        val path = "registrations/$registrationId"
        return try {
            requireUserId()
            val regRef = db.document(path)
            db.runTransaction { tx ->
                val reg = tx.get(regRef).toObject(
                    RegistrationEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Registration not found.")
                val computedTotal = reg.killsAwarded + placementPoints
                tx.update(
                    regRef,
                    mapOf(
                        "placementPoints" to placementPoints,
                        "totalPoints" to computedTotal,
                        "teamRanking" to teamRanking,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refreshTournament(tournamentId: String): Result<TournamentEntity> {
        val path = "tournaments/$tournamentId"
        return try {
            requireUserId()
            val snap = db.document(path).get().await()
            val tournament = snap.toObject(
                TournamentEntity::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: error("Match not found.")
            Result.success(tournament)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTournament(tournament: TournamentEntity): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun awardPrizeToParticipant(registrationId: String, kills: Int, prizeAmount: Double): Result<Unit> {
        if (kills < 0 || prizeAmount < 0) {
            return Result.failure(IllegalArgumentException("Kills and prize cannot be negative."))
        }
        val path = "registrations/$registrationId"
        return try {
            requireUserId()
            val regRef = db.document(path)
            val txRef = db.collection("wallet_transactions").document()

            db.runTransaction { tr ->
                val reg = tr.get(regRef).toObject(
                    RegistrationEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Registration not found.")
                val playerRef = db.collection("players").document(reg.authUid)
                val player = tr.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player not found.")
                val lbRef = db.collection("leaderboard_entries").document(reg.authUid)
                val lbSnap = tr.get(lbRef)
                val existingMonthly = lbSnap.getDouble("monthlyWon") ?: 0.0
                val existingLbKills = (lbSnap.getLong("totalKills") ?: player.totalKills.toLong()).toInt().coerceAtLeast(0)

                val nextKillsAwarded = reg.killsAwarded + kills
                val nextTotalPoints = nextKillsAwarded + reg.placementPoints

                tr.update(
                    regRef,
                    mapOf(
                        "killsAwarded" to nextKillsAwarded,
                        "prizeWon" to (reg.prizeWon + prizeAmount),
                        "totalPoints" to nextTotalPoints,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                if (kills > 0 || prizeAmount > 0) {
                    val newTotalWon = player.totalWon + prizeAmount
                    val newMonthlyWon = existingMonthly + prizeAmount
                    val newTotalKills = player.totalKills + kills
                    val newLbKills = maxOf(newTotalKills, existingLbKills + kills)
                    tr.update(
                        playerRef,
                        mapOf(
                            "walletBalance" to (player.walletBalance + prizeAmount),
                            "totalWon" to newTotalWon,
                            "totalKills" to newTotalKills,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    tr.set(
                        lbRef,
                        mapOf(
                            "authUid" to player.authUid,
                            "userId" to player.userId,
                            "playerName" to player.playerName.ifBlank { reg.inGameName }.take(40),
                            "matchesPlayed" to player.matchesPlayed,
                            "totalWon" to newTotalWon,
                            "monthlyWon" to newMonthlyWon.coerceAtMost(newTotalWon),
                            "totalKills" to newLbKills,
                            "profileImageBase64" to player.profileImageBase64,
                            "proBadgeEnabled" to player.proBadgeEnabled,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (prizeAmount > 0) {
                    tr.set(
                        txRef,
                        mapOf(
                            "authUid" to player.authUid,
                            "userId" to player.userId,
                            "type" to TransactionType.PRIZE,
                            "amount" to prizeAmount,
                            "method" to "Arena Wallet",
                            "accountOrSender" to "Match #${reg.tournamentId.take(10)}",
                            "referenceCode" to "WIN-${reg.tournamentId.take(12)}",
                            "status" to TransactionStatus.COMPLETED,
                            "note" to "Prize awarded ($kills kills)".take(200),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreditOrAdjustUserWallet(playerAuthUid: String, amountDelta: Double, note: String): Result<Unit> {
        if (amountDelta == 0.0) return Result.failure(IllegalArgumentException("Amount cannot be zero."))
        val path = "players/$playerAuthUid"
        return try {
            requireUserId()
            val playerRef = db.document(path)
            val txRef = db.collection("wallet_transactions").document()

            db.runTransaction { tr ->
                val player = tr.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("User not found.")
                val nextBal = player.walletBalance + amountDelta
                if (nextBal < 0) error("Wallet balance cannot go below ৳0.")

                tr.update(
                    playerRef,
                    mapOf(
                        "walletBalance" to nextBal,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tr.set(
                    txRef,
                    mapOf(
                        "authUid" to player.authUid,
                        "userId" to player.userId,
                        "type" to if (amountDelta > 0) TransactionType.ADMIN_CREDIT else TransactionType.WITHDRAW,
                        "amount" to abs(amountDelta),
                        "method" to "Admin Panel",
                        "accountOrSender" to "FLCO Admin",
                        "referenceCode" to "ADM-${System.currentTimeMillis().toString().takeLast(6)}",
                        "status" to TransactionStatus.COMPLETED,
                        "note" to note.trim().ifEmpty {
                            if (amountDelta > 0) "Credited by Admin" else "Deducted by Admin"
                        }.take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun setPlayerBanStatus(
        playerAuthUid: String,
        banned: Boolean,
        reason: String = ""
    ): Result<UserEntity> {
        val cleanAuthUid = playerAuthUid.trim()
        if (cleanAuthUid.isEmpty()) {
            return Result.failure(IllegalArgumentException("Invalid player account ID."))
        }
        val path = "players/$cleanAuthUid"
        return try {
            val adminUid = requireUserId()
            if (banned && cleanAuthUid == adminUid) {
                return Result.failure(IllegalArgumentException("You cannot ban your own active Admin account."))
            }
            val playerRef = db.document(path)
            val cleanReason = reason.trim().ifEmpty { "Using Hack / Fair Play Violation" }.take(200)

            val updatedPlayer = db.runTransaction { tr ->
                val player = tr.get(playerRef).toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ) ?: error("Player account not found.")

                val updates = if (banned) {
                    mapOf(
                        "banned" to true,
                        "banReason" to cleanReason,
                        "bannedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf(
                        "banned" to false,
                        "banReason" to "",
                        "bannedAt" to FieldValue.delete(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                tr.update(playerRef, updates)
                player.copy(
                    banned = banned,
                    banReason = if (banned) cleanReason else "",
                    bannedAt = if (banned) player.bannedAt else null
                )
            }.await()

            Result.success(updatedPlayer)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun banOrUnbanByUserIdInput(
        userIdOrFfUid: String,
        banned: Boolean,
        reason: String = ""
    ): Result<UserEntity> {
        val raw = userIdOrFfUid.trim()
        if (raw.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a 10-digit User ID or Free Fire UID."))
        }
        val path = "players"
        return try {
            val adminUid = requireUserId()
            val normalizedUserId = normalizeUserIdInput(raw)

            var matchedPlayer: UserEntity? = null
            if (normalizedUserId != null) {
                val byUserId = db.collection(path)
                    .whereEqualTo("userId", normalizedUserId)
                    .limit(1)
                    .get()
                    .await()
                matchedPlayer = byUserId.documents.firstOrNull()?.toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            if (matchedPlayer == null) {
                val byFfUid = db.collection(path)
                    .whereEqualTo("ffUid", raw)
                    .limit(1)
                    .get()
                    .await()
                matchedPlayer = byFfUid.documents.firstOrNull()?.toObject(
                    UserEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

            val target = matchedPlayer
                ?: return Result.failure(IllegalArgumentException("No player found with User ID / FF UID \"$raw\"."))
            if (banned && target.authUid == adminUid) {
                return Result.failure(IllegalArgumentException("You cannot ban your own active Admin account."))
            }

            setPlayerBanStatus(
                playerAuthUid = target.authUid,
                banned = banned,
                reason = reason
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    companion object {
        const val ROSTER_EDIT_CUTOFF_MS = 600_000L // 10 minutes before match start

        fun canEditRegistrationRoster(
            tournament: TournamentEntity,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            if (tournament.status != TournamentStatus.UPCOMING) return false
            val startMs = resolveMatchStartEpochMs(
                matchStartEpochMs = tournament.matchStartEpochMs,
                matchTimeText = tournament.matchTimeText,
                anchorEpochMs = tournament.createdAt?.toDate()?.time ?: nowMs
            )
            if (startMs <= 0L) return true
            return (startMs - nowMs) > ROSTER_EDIT_CUTOFF_MS
        }

        fun formatSequentialUserId(sequenceNumber: Long): String {
            return sequenceNumber.toString().padStart(10, '0')
        }

        fun generateReferralCode(sequenceNumber: Long): String {
            val safeSeq = sequenceNumber.coerceAtLeast(1L)
            return "FLCO" + safeSeq.toString().padStart(6, '0')
        }

        fun calculateReferralCommission(entryFee: Double): Double {
            if (entryFee <= 0.0) return 0.0
            return round(entryFee * 0.01 * 100.0) / 100.0
        }

        fun normalizeUserIdInput(rawInput: String): String? {
            val trimmed = rawInput.trim()
            if (trimmed.isEmpty()) return null
            val digitsOnly = trimmed.replace(Regex("[\\s-]"), "")
            return if (digitsOnly.length in 1..10 && digitsOnly.all { it.isDigit() }) {
                digitsOnly.padStart(10, '0')
            } else {
                null
            }
        }

        fun makeTokenDocId(method: String, trxId: String): String {
            val cleanMethod = method.lowercase().replace(Regex("[^a-z0-9]"), "").ifEmpty { "pay" }
            val cleanTrx = trxId.trim().uppercase().replace(Regex("[^A-Z0-9]"), "")
            return "${cleanMethod}_${cleanTrx}".take(120)
        }

        fun isProLegendMode(mode: String): Boolean {
            val clean = mode.trim()
            return clean.equals("Pro League", ignoreCase = true) ||
                clean.equals("Pro Legend", ignoreCase = true)
        }

        fun normalizeTeamShortName(raw: String): String {
            return raw.trim().uppercase().replace(Regex("[^A-Z0-9]"), "").take(8)
        }

        fun isValidTeamShortName(shortName: String): Boolean {
            val clean = normalizeTeamShortName(shortName)
            return clean.length in 2..8 && clean.matches(Regex("^[A-Z0-9]{2,8}$"))
        }

        fun isValidTeamFullName(fullName: String): Boolean {
            val clean = fullName.trim()
            return clean.length in 2..60
        }

        fun canEditJoiningFee(tournament: TournamentEntity): Boolean {
            return tournament.status == TournamentStatus.UPCOMING &&
                tournament.joinedCount < tournament.maxSlots
        }

        fun requiredTeamSizeForMode(mode: String): Int = when {
            mode.contains("Squad", ignoreCase = true) ||
                mode.contains("4v4", ignoreCase = true) ||
                mode.contains("4 VS 4", ignoreCase = true) ||
                isProLegendMode(mode) -> 4
            mode.contains("Duo", ignoreCase = true) -> 2
            else -> 1
        }

        fun defaultTeamSizeForMode(mode: String): Int = requiredTeamSizeForMode(mode)

        fun isValidFreeFireName(name: String): Boolean {
            val clean = name.replace(",", " ").trim()
            return clean.length in 2..40
        }

        fun isValidFreeFireUid(uid: String): Boolean {
            val clean = uid.replace(",", "").trim()
            return clean.length in 5..15 && clean.all { it.isDigit() }
        }

        fun toBengaliDigits(number: Int): String {
            val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
            return number.toString().map { ch ->
                if (ch in '0'..'9') bengaliDigits[ch - '0'] else ch
            }.joinToString("")
        }

        fun registrationMatchesQuery(reg: RegistrationEntity, query: String): Boolean {
            val q = query.trim().lowercase()
            if (q.isEmpty()) return true
            val normalizedId = normalizeUserIdInput(q)
            if (normalizedId != null && reg.userId == normalizedId) return true
            if (reg.userId.lowercase().contains(q)) return true
            if (reg.ffUid.lowercase().contains(q)) return true
            if (reg.inGameName.lowercase().contains(q)) return true
            if (reg.teamShortName.lowercase().contains(q)) return true
            if (reg.teamFullName.lowercase().contains(q)) return true
            if (reg.teamId.lowercase().contains(q)) return true
            if (reg.teammateUids.lowercase().contains(q)) return true
            if (reg.teammateNames.lowercase().contains(q)) return true
            return reg.rosterMembers().any { member ->
                member.ffUid.lowercase().contains(q) || member.name.lowercase().contains(q)
            }
        }

        fun buildBroadcastMatchSnapshot(
            tournament: TournamentEntity,
            registrations: List<RegistrationEntity>,
            appearancesByAuthUid: Map<String, PlayerPublicAppearance>
        ): BroadcastMatchSnapshot {
            val sortedTeams = registrations.sortedWith(
                compareBy<RegistrationEntity> { if (it.teamRanking > 0) it.teamRanking else Int.MAX_VALUE }
                    .thenByDescending { it.computedTotalPoints() }
                    .thenBy { it.slotNumber }
            )
            val teamSnapshots = sortedTeams.mapIndexed { idx, reg ->
                val appearance = appearancesByAuthUid[reg.authUid]
                val members = reg.rosterMembers()
                val players = members.mapIndexed { mIdx, member ->
                    BroadcastPlayerSnapshot(
                        playerName = member.name,
                        ffUid = member.ffUid,
                        profileImageAvailable = mIdx == 0 && (appearance?.profileImageBase64?.isNotBlank() == true),
                        proBadgeEnabled = mIdx == 0 && (appearance?.proBadgeEnabled == true)
                    )
                }
                BroadcastTeamSnapshot(
                    teamId = reg.teamId.ifBlank { "TM-${reg.slotNumber.toString().padStart(2, '0')}" },
                    slotNumber = reg.slotNumber,
                    teamShortName = reg.teamShortName,
                    teamFullName = reg.teamFullName,
                    teamLogoUrl = reg.teamLogoUrl,
                    teamApprovalStatus = reg.teamApprovalStatus,
                    killPoints = reg.killsAwarded,
                    placementPoints = reg.placementPoints,
                    totalPoints = reg.computedTotalPoints(),
                    teamRanking = if (reg.teamRanking > 0) reg.teamRanking else (idx + 1),
                    players = players
                )
            }
            return BroadcastMatchSnapshot(
                matchId = tournament.id,
                tournamentId = tournament.id,
                roomSerialNumber = tournament.roomSerialNumber,
                title = tournament.title,
                mode = tournament.mode,
                mapName = tournament.mapName,
                matchStatus = tournament.status,
                liveStreamUrl = tournament.liveStreamUrl,
                broadcastStatus = tournament.broadcastStatus,
                teams = teamSnapshots
            )
        }

        fun broadcastSnapshotToJson(snapshot: BroadcastMatchSnapshot): String {
            val teamsArray = JSONArray()
            snapshot.teams.forEach { team ->
                val playersArray = JSONArray()
                team.players.forEach { p ->
                    playersArray.put(
                        JSONObject().apply {
                            put("playerName", p.playerName)
                            put("ffUid", p.ffUid)
                            put("profileImageAvailable", p.profileImageAvailable)
                            put("proBadgeEnabled", p.proBadgeEnabled)
                        }
                    )
                }
                teamsArray.put(
                    JSONObject().apply {
                        put("teamId", team.teamId)
                        put("slotNumber", team.slotNumber)
                        put("teamShortName", team.teamShortName)
                        put("teamFullName", team.teamFullName)
                        put("teamLogoUrl", team.teamLogoUrl)
                        put("teamApprovalStatus", team.teamApprovalStatus)
                        put("killPoints", team.killPoints)
                        put("placementPoints", team.placementPoints)
                        put("totalPoints", team.totalPoints)
                        put("teamRanking", team.teamRanking)
                        put("players", playersArray)
                    }
                )
            }
            return JSONObject().apply {
                put("matchId", snapshot.matchId)
                put("tournamentId", snapshot.tournamentId)
                put("roomSerialNumber", snapshot.roomSerialNumber)
                put("title", snapshot.title)
                put("mode", snapshot.mode)
                put("mapName", snapshot.mapName)
                put("matchStatus", snapshot.matchStatus)
                put("liveStreamUrl", snapshot.liveStreamUrl)
                put("broadcastStatus", snapshot.broadcastStatus)
                put("teams", teamsArray)
            }.toString(2)
        }

        fun findTournamentByRoomSerial(
            tournaments: List<TournamentEntity>,
            serialInput: String
        ): TournamentEntity? {
            val cleanedDigits = serialInput.trim().removePrefix("#").filter { it.isDigit() }
            val serial = cleanedDigits.toIntOrNull() ?: return null
            if (serial <= 0) return null
            return tournaments.firstOrNull { it.roomSerialNumber == serial }
        }

        fun findEntryTransactionForRegistration(
            reg: RegistrationEntity,
            transactions: List<WalletTransactionEntity>
        ): WalletTransactionEntity? {
            val expectedRef = "MATCH-${reg.tournamentId.take(12)}"
            return transactions.firstOrNull { tx ->
                tx.authUid == reg.authUid &&
                    tx.type == TransactionType.ENTRY_FEE &&
                    tx.referenceCode == expectedRef
            }
        }

        fun calculateEntryFee(mode: String, baseFee: Double, teamSize: Int): Double {
            val safeBase = baseFee.coerceAtLeast(0.0)
            return if (mode.contains("Solo", ignoreCase = true) && teamSize > 1) {
                safeBase * teamSize
            } else {
                safeBase
            }
        }

        fun parsePaymentSms(rawText: String, fallbackMethod: String = "bKash"): ParsedPaymentSms {
            val text = rawText.trim()
            val detectedMethod = when {
                text.contains("nagad", ignoreCase = true) -> "Nagad"
                text.contains("rocket", ignoreCase = true) -> "Rocket"
                text.contains("binance", ignoreCase = true) -> "Binance Pay"
                text.contains("bkash", ignoreCase = true) -> "bKash"
                else -> fallbackMethod
            }

            val primaryTrxRegex = Regex(
                """(?:TrxID|TxnID|TxnId|TxID|Transaction\s*ID|Trx\s*ID)[:\s#-]*([A-Za-z0-9]{5,30})""",
                RegexOption.IGNORE_CASE
            )
            val fallbackRefRegex = Regex(
                """\bRef(?:erence)?[:\s#-]*([A-Za-z0-9]{5,30})""",
                RegexOption.IGNORE_CASE
            )
            val trxId = (
                primaryTrxRegex.find(text)?.groupValues?.getOrNull(1)
                    ?: fallbackRefRegex.find(text)?.groupValues?.getOrNull(1)
                )?.uppercase().orEmpty()

            val prefixAmountRegex = Regex(
                """(?:Tk\.?|BDT|৳)\s*([0-9]+(?:,[0-9]{3})*(?:\.[0-9]+)?)""",
                RegexOption.IGNORE_CASE
            )
            val suffixAmountRegex = Regex(
                """\b([1-9][0-9]{0,5}(?:,[0-9]{3})*(?:\.[0-9]+)?)\s*(?:Tk\.?|BDT|taka)\b""",
                RegexOption.IGNORE_CASE
            )
            val rawAmt = prefixAmountRegex.find(text)?.groupValues?.getOrNull(1)
                ?: suffixAmountRegex.find(text)?.groupValues?.getOrNull(1).orEmpty()
            val cleanAmt = rawAmt.replace(",", "").let { numStr ->
                val dbl = numStr.toDoubleOrNull()
                if (dbl != null && dbl % 1.0 == 0.0) dbl.toInt().toString() else numStr
            }

            val senderRegex = Regex("""\b(01[3-9][0-9]{8})\b""")
            val sender = senderRegex.find(text)?.groupValues?.getOrNull(1).orEmpty()

            return ParsedPaymentSms(
                method = detectedMethod,
                amountText = cleanAmt,
                trxId = trxId,
                senderHint = sender
            )
        }

        fun formatScheduleText(epochMs: Long): String {
            val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            return fmt.format(Date(epochMs))
        }

        fun resolveMatchStartEpochMs(
            matchStartEpochMs: Long,
            matchTimeText: String,
            anchorEpochMs: Long = System.currentTimeMillis()
        ): Long {
            if (matchStartEpochMs > 0L) return matchStartEpochMs
            val clean = matchTimeText.trim()
            if (clean.isEmpty()) return 0L

            val fullPatterns = listOf(
                "dd MMM yyyy, hh:mm a",
                "dd MMM yyyy, h:mm a",
                "dd MMM yyyy • hh:mm a",
                "dd MMM yyyy • h:mm a",
                "dd MMM yyyy hh:mm a",
                "yyyy-MM-dd HH:mm"
            )
            for (pattern in fullPatterns) {
                val parsed = runCatching {
                    SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(clean)
                }.getOrNull()
                if (parsed != null) return parsed.time
            }

            val timeRegex = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)""", RegexOption.IGNORE_CASE)
            val match = timeRegex.find(clean) ?: return 0L
            val hour12 = match.groupValues[1].toIntOrNull() ?: return 0L
            val minute = match.groupValues[2].toIntOrNull() ?: return 0L
            val isPm = match.groupValues[3].equals("PM", ignoreCase = true)
            if (hour12 !in 1..12 || minute !in 0..59) return 0L

            val hour24 = when {
                isPm && hour12 != 12 -> hour12 + 12
                !isPm && hour12 == 12 -> 0
                else -> hour12
            }

            val cal = Calendar.getInstance().apply {
                timeInMillis = anchorEpochMs
                if (clean.contains("Tomorrow", ignoreCase = true)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                set(Calendar.HOUR_OF_DAY, hour24)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return cal.timeInMillis
        }

        fun formatCountdownParts(remainingMs: Long): CountdownParts {
            val totalSeconds = (remainingMs / 1000L).coerceAtLeast(0L)
            val days = totalSeconds / 86_400L
            val hours = (totalSeconds % 86_400L) / 3_600L
            val minutes = (totalSeconds % 3_600L) / 60L
            val seconds = totalSeconds % 60L
            return if (days > 0L) {
                CountdownParts(
                    firstValue = "${days}d",
                    firstUnit = "DAYS",
                    secondValue = "${hours.toString().padStart(2, '0')}h",
                    secondUnit = "HRS",
                    thirdValue = "${minutes.toString().padStart(2, '0')}m",
                    thirdUnit = "MIN"
                )
            } else {
                CountdownParts(
                    firstValue = "${hours}h",
                    firstUnit = "HRS",
                    secondValue = "${minutes.toString().padStart(2, '0')}m",
                    secondUnit = "MIN",
                    thirdValue = "${seconds.toString().padStart(2, '0')}s",
                    thirdUnit = "SEC"
                )
            }
        }
    }
}
