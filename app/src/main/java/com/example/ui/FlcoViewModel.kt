package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdminConfig
import com.example.data.local.AppSettings
import com.example.data.local.BadgeAuditLogEntity
import com.example.data.local.LeaderboardEntryEntity
import com.example.data.local.PaymentNumbers
import com.example.data.local.PlayerDirectoryEntry
import com.example.data.local.PlayerPublicAppearance
import com.example.data.local.PromoBannerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.util.CredentialsImageExporter
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class UiNotice {
    data class Success(val message: String) : UiNotice()
    data class Error(val message: String) : UiNotice()
}

@OptIn(ExperimentalCoroutinesApi::class)
class FlcoViewModel(
    private val repository: FlcoRepository,
    val currentUserId: String
) : ViewModel() {

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _isCurrentUserAdmin = MutableStateFlow(false)
    val isCurrentUserAdmin: StateFlow<Boolean> = _isCurrentUserAdmin.asStateFlow()

    private val _isProfileInitializing = MutableStateFlow(true)
    val isProfileInitializing: StateFlow<Boolean> = _isProfileInitializing.asStateFlow()

    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    private val _joinSuccessRegistration = MutableStateFlow<RegistrationEntity?>(null)
    val joinSuccessRegistration: StateFlow<RegistrationEntity?> = _joinSuccessRegistration.asStateFlow()

    fun clearJoinSuccessDialog() {
        _joinSuccessRegistration.value = null
    }

    private val _notices = MutableSharedFlow<UiNotice>(extraBufferCapacity = 8)
    val notices = _notices.asSharedFlow()

    private fun unwrapFirestoreError(error: Throwable): Exception? {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: (error as? Exception)
    }

    val currentUser: StateFlow<UserEntity?> = repository.observePlayer(currentUserId)
        .catch { err ->
            val fse = unwrapFirestoreError(err)
            if (fse != null) _profileError.value = fse.localizedMessage ?: "Failed to load player profile."
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tournaments: StateFlow<List<TournamentEntity>> = repository.observeTournaments()
        .catch { err ->
            val fse = unwrapFirestoreError(err)
            if (fse != null) emitError(fse.localizedMessage ?: "Failed to sync tournaments.")
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userRegistrations: StateFlow<List<RegistrationEntity>> = repository.observeUserRegistrations(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userTransactions: StateFlow<List<WalletTransactionEntity>> = repository.observeUserTransactions(currentUserId)
        .catch { err ->
            unwrapFirestoreError(err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentNumbers: StateFlow<PaymentNumbers> = repository.observePaymentNumbers()
        .catch { err ->
            unwrapFirestoreError(err)
            emit(PaymentNumbers())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PaymentNumbers())

    val appSettings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { err ->
            unwrapFirestoreError(err)
            emit(AppSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val promoBanners: StateFlow<List<PromoBannerEntity>> = repository.observePromoBanners()
        .catch { err ->
            unwrapFirestoreError(err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val leaderboardEntries: StateFlow<List<LeaderboardEntryEntity>> = repository.observeLeaderboard()
        .catch { err ->
            unwrapFirestoreError(err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDashboardTournamentId = MutableStateFlow<String?>(null)
    val selectedDashboardTournamentId: StateFlow<String?> = _selectedDashboardTournamentId.asStateFlow()

    val roomRosterRegistrations: StateFlow<List<RegistrationEntity>> = _selectedDashboardTournamentId
        .flatMapLatest { tournamentId ->
            if (tournamentId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeTournamentRegistrations(tournamentId).catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDashboardTournament(tournamentId: String?) {
        _selectedDashboardTournamentId.value = tournamentId
    }

    // Admin-only real-time listeners: strictly gated by isAdminUnlocked so regular players never hit PERMISSION_DENIED
    val allUsers: StateFlow<List<UserEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAllUsersForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRegistrations: StateFlow<List<RegistrationEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAllRegistrationsForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<WalletTransactionEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAllTransactionsForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPaymentTokens: StateFlow<List<VerifiedPaymentTokenEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observePaymentTokensForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminConfig: StateFlow<AdminConfig> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeAdminConfigForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(AdminConfig())
                }
            } else flowOf(AdminConfig())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminConfig())

    val badgeAuditLogs: StateFlow<List<BadgeAuditLogEntity>> = _isAdminUnlocked
        .flatMapLatest { unlocked ->
            if (unlocked) {
                repository.observeBadgeAuditLogsForAdmin().catch { err ->
                    unwrapFirestoreError(err)
                    emit(emptyList())
                }
            } else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerAppearancesByUid: StateFlow<Map<String, PlayerPublicAppearance>> = combine(
        leaderboardEntries,
        currentUser,
        allUsers
    ) { leaderboard, me, adminUsers ->
        val map = LinkedHashMap<String, PlayerPublicAppearance>()
        leaderboard.forEach { entry ->
            map[entry.authUid] = PlayerPublicAppearance(
                authUid = entry.authUid,
                playerName = entry.playerName,
                profileImageBase64 = entry.profileImageBase64,
                proBadgeEnabled = entry.proBadgeEnabled
            )
        }
        adminUsers.forEach { user ->
            map[user.authUid] = PlayerPublicAppearance(
                authUid = user.authUid,
                playerName = user.playerName,
                profileImageBase64 = user.profileImageBase64,
                proBadgeEnabled = user.proBadgeEnabled
            )
        }
        if (me != null) {
            map[me.authUid] = PlayerPublicAppearance(
                authUid = me.authUid,
                playerName = me.playerName,
                profileImageBase64 = me.profileImageBase64,
                proBadgeEnabled = me.proBadgeEnabled
            )
        }
        map
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun ensurePlayerProfile(firebaseUser: FirebaseUser) {
        viewModelScope.launch {
            _isProfileInitializing.value = true
            _profileError.value = null
            try {
                val adminStatus = repository.checkIsCurrentUserAdmin()
                _isCurrentUserAdmin.value = adminStatus

                val res = repository.ensurePlayerProfile(firebaseUser)
                res.onFailure { err ->
                    _profileError.value = err.localizedMessage ?: "Failed to create your player profile."
                }
                if (adminStatus) {
                    repository.ensureSeedTournamentsIfAdmin()
                }
            } finally {
                _isProfileInitializing.value = false
            }
        }
    }

    fun clearAdminAuthError() {
        _adminAuthError.value = null
    }

    fun unlockAdmin(
        password: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (_isBusy.value) return
        _adminAuthError.value = null
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.verifyAdminPassword(password)
                res.onSuccess {
                    _isCurrentUserAdmin.value = true
                    _isAdminUnlocked.value = true
                    _adminAuthError.value = null
                    repository.ensureSeedTournamentsIfAdmin()
                    emitSuccess("Command Center unlocked")
                    onSuccess()
                }.onFailure { err ->
                    val msg = err.message ?: "Verification failed."
                    _adminAuthError.value = msg
                    onError(msg)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
        _adminAuthError.value = null
    }

    fun updateAdminCredentials(
        currentPassword: String,
        newEmail: String,
        newPassword: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = repository.updateAdminCredentials(currentPassword, newEmail, newPassword)
                res.onSuccess { updated ->
                    val currentSignedInEmail = Firebase.auth.currentUser?.email?.trim()?.lowercase()
                    if (currentSignedInEmail != updated.adminEmail.lowercase()) {
                        _isAdminUnlocked.value = false
                        _isCurrentUserAdmin.value = false
                        emitSuccess("Admin credentials updated! Sign in with ${updated.adminEmail} for Admin access.")
                    } else {
                        emitSuccess("Admin email & password updated!")
                    }
                    onSuccess()
                }.onFailure { err ->
                    val msg = err.message ?: "Could not update admin credentials."
                    onError(msg)
                    emitError(msg)
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun downloadRecoveryCard(context: Context, user: UserEntity) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                CredentialsImageExporter.saveRecoveryCardToGallery(context, user)
                    .onSuccess { path -> emitSuccess("ID Card saved to $path") }
                    .onFailure { err -> emitError(err.message ?: "Could not save ID card image.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun updateProfile(playerName: String, ffUid: String) {
        viewModelScope.launch {
            repository.updatePlayerProfile(playerName, ffUid)
                .onSuccess { emitSuccess("Profile updated") }
                .onFailure { emitError(it.message ?: "Could not update profile.") }
        }
    }

    fun updatePlayerAvatar(imageBase64: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.updatePlayerAvatar(imageBase64)
                    .onSuccess {
                        emitSuccess(if (imageBase64.isBlank()) "Profile picture removed." else "Profile picture saved!")
                        onSuccess()
                    }
                    .onFailure { emitError(it.message ?: "Could not save profile picture.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun removePlayerAvatar(onSuccess: () -> Unit = {}) {
        updatePlayerAvatar("", onSuccess)
    }

    fun joinTournament(
        tournamentId: String,
        inGameName: String,
        ffUid: String,
        teamSize: Int = 1,
        teammateUids: List<String> = emptyList(),
        teammateNames: List<String> = emptyList(),
        teamShortName: String = "",
        teamFullName: String = "",
        teamLogoUrl: String = ""
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.joinTournament(
                tournamentId = tournamentId,
                inGameName = inGameName,
                ffUid = ffUid,
                teamSize = teamSize,
                teammateUids = teammateUids,
                teammateNames = teammateNames,
                teamShortName = teamShortName,
                teamFullName = teamFullName,
                teamLogoUrl = teamLogoUrl
            )
            _isBusy.value = false
            res.onSuccess { reg ->
                _joinSuccessRegistration.value = reg
                val teamText = if (reg.teamShortName.isNotBlank()) {
                    " [${reg.teamShortName}]"
                } else if (reg.teamSize > 1) {
                    " (${reg.teamSize} Players)"
                } else ""
                emitSuccess("Joined match! Your Slot #${reg.slotNumber}$teamText")
            }.onFailure { err ->
                emitError(err.message ?: "Could not join tournament.")
            }
        }
    }

    fun updateRegistrationRoster(
        tournamentId: String,
        inGameName: String,
        ffUid: String,
        teammateUids: List<String> = emptyList(),
        teammateNames: List<String> = emptyList(),
        teamLogoUrl: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateRegistrationRoster(
                tournamentId = tournamentId,
                inGameName = inGameName,
                ffUid = ffUid,
                teammateUids = teammateUids,
                teammateNames = teammateNames,
                teamLogoUrl = teamLogoUrl
            )
            _isBusy.value = false
            res.onSuccess {
                emitSuccess("Free Fire নাম ও UID আপডেট হয়েছে!")
            }.onFailure { err ->
                emitError(err.message ?: "নাম ও UID পরিবর্তন করা যায়নি।")
            }
        }
    }

    fun requestDeposit(amountText: String, method: String, senderNumber: String, trxId: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric amount.")
            return
        }
        viewModelScope.launch {
            repository.requestDeposit(amount, method, senderNumber, trxId)
                .onSuccess { outcome ->
                    if (outcome.autoApproved) {
                        emitSuccess("Auto-verified! ৳${outcome.amount.toInt()} added to your wallet instantly!")
                    } else {
                        emitSuccess("Submitted! Wallet updates automatically once TrxID ${outcome.trxId} is verified.")
                    }
                }
                .onFailure { emitError(it.message ?: "Deposit request failed.") }
        }
    }

    fun requestWithdraw(amountText: String, method: String, receiverNumber: String) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric amount.")
            return
        }
        viewModelScope.launch {
            repository.requestWithdraw(amount, method, receiverNumber)
                .onSuccess { emitSuccess("Withdrawal request submitted!") }
                .onFailure { emitError(it.message ?: "Withdrawal request failed.") }
        }
    }

    fun lookupRecipientForGift(
        userIdInput: String,
        onResult: (Result<PlayerDirectoryEntry>) -> Unit
    ) {
        viewModelScope.launch {
            onResult(repository.lookupDirectoryUserById(userIdInput))
        }
    }

    fun sendGiftBalance(
        recipientUserId: String,
        amountText: String,
        note: String,
        onSuccess: () -> Unit = {}
    ) {
        val amount = amountText.toDoubleOrNull()
        if (amount == null) {
            emitError("Enter a valid numeric gift amount.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.sendGiftBalance(recipientUserId, amount, note)
                    .onSuccess { gift ->
                        emitSuccess("Sent ৳${gift.amount.toInt()} gift to User ${gift.recipientUserId}!")
                        onSuccess()
                    }
                    .onFailure { emitError(it.message ?: "Gift transfer failed.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun applyReferralCode(
        code: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.applyReferralCode(code)
                    .onSuccess { msg ->
                        emitSuccess(msg)
                        onSuccess()
                    }
                    .onFailure { emitError(it.message ?: "Could not apply referral code.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    // Admin Operations
    fun savePaymentNumbers(bkash: String, nagad: String, rocket: String, binancePay: String) {
        viewModelScope.launch {
            repository.savePaymentNumbers(
                PaymentNumbers(
                    bkash = bkash,
                    nagad = nagad,
                    rocket = rocket,
                    binancePay = binancePay
                )
            )
                .onSuccess { emitSuccess("Payment receive numbers synced live!") }
                .onFailure { emitError(it.message ?: "Could not save payment numbers.") }
        }
    }

    fun saveAppSettings(
        supportTelegram: String,
        supportWhatsapp: String,
        supportPhone: String,
        depositVideoUrl: String,
        giftVideoUrl: String
    ) {
        viewModelScope.launch {
            repository.saveAppSettings(
                AppSettings(
                    supportTelegram = supportTelegram,
                    supportWhatsapp = supportWhatsapp,
                    supportPhone = supportPhone,
                    depositVideoUrl = depositVideoUrl,
                    giftVideoUrl = giftVideoUrl
                )
            )
                .onSuccess { emitSuccess("Support & Guide settings saved live!") }
                .onFailure { emitError(it.message ?: "Could not save app settings.") }
        }
    }

    fun savePromoBanner(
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
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.savePromoBanner(
                    bannerId = bannerId,
                    placement = placement,
                    title = title,
                    subtitle = subtitle,
                    ctaLabel = ctaLabel,
                    targetAction = targetAction,
                    actionUrl = actionUrl,
                    imageUrl = imageUrl,
                    imageBase64 = imageBase64,
                    active = active,
                    sortOrder = sortOrder
                )
                    .onSuccess {
                        emitSuccess(
                            if (bannerId.isNullOrBlank()) "Ad banner launched live!"
                            else "Ad banner updated!"
                        )
                    }
                    .onFailure { emitError(it.message ?: "Could not save ad banner.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun togglePromoBannerActive(bannerId: String, active: Boolean) {
        viewModelScope.launch {
            repository.togglePromoBannerActive(bannerId, active)
                .onSuccess {
                    emitSuccess(if (active) "Ad banner activated!" else "Ad banner paused")
                }
                .onFailure { emitError(it.message ?: "Could not update ad status.") }
        }
    }

    fun deletePromoBanner(bannerId: String) {
        viewModelScope.launch {
            repository.deletePromoBanner(bannerId)
                .onSuccess { emitSuccess("Ad banner deleted") }
                .onFailure { emitError(it.message ?: "Could not delete ad banner.") }
        }
    }

    fun adminAddPaymentToken(method: String, trxId: String, amountText: String, senderHint: String = "") {
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            emitError("Enter a valid positive amount.")
            return
        }
        viewModelScope.launch {
            repository.adminAddPaymentToken(method, trxId, amount, senderHint)
                .onSuccess { msg -> emitSuccess(msg) }
                .onFailure { emitError(it.message ?: "Could not save TrxID token.") }
        }
    }

    fun deletePaymentToken(token: VerifiedPaymentTokenEntity) {
        viewModelScope.launch {
            repository.deletePaymentToken(token)
                .onSuccess { emitSuccess("TrxID token removed") }
                .onFailure { emitError(it.message ?: "Could not delete TrxID token.") }
        }
    }

    fun approveTransaction(txId: String) {
        viewModelScope.launch {
            repository.approveTransaction(txId)
                .onSuccess { emitSuccess("Transaction approved") }
                .onFailure { emitError(it.message ?: "Approval failed.") }
        }
    }

    fun rejectTransaction(txId: String) {
        viewModelScope.launch {
            repository.rejectTransaction(txId)
                .onSuccess { emitSuccess("Transaction rejected") }
                .onFailure { emitError(it.message ?: "Rejection failed.") }
        }
    }

    fun createTournament(
        title: String,
        mode: String,
        mapName: String,
        entryFeeText: String,
        prizePoolText: String,
        perKillText: String,
        maxSlotsText: String,
        matchTimeText: String,
        rulesSummary: String,
        matchStartEpochMs: Long = 0L
    ) {
        val entryFee = entryFeeText.toDoubleOrNull() ?: 0.0
        val prizePool = prizePoolText.toDoubleOrNull() ?: 0.0
        val perKill = perKillText.toDoubleOrNull() ?: 0.0
        val maxSlots = maxSlotsText.toIntOrNull() ?: 48
        viewModelScope.launch {
            repository.createTournament(
                title = title,
                mode = mode,
                mapName = mapName,
                entryFee = entryFee,
                prizePool = prizePool,
                perKillReward = perKill,
                maxSlots = maxSlots,
                matchTimeText = matchTimeText,
                rulesSummary = rulesSummary,
                matchStartEpochMs = matchStartEpochMs
            )
                .onSuccess { emitSuccess("Tournament published live to all players!") }
                .onFailure { emitError(it.message ?: "Failed to create tournament.") }
        }
    }

    fun updateTournamentRoomAndStatus(
        tournamentId: String,
        roomId: String,
        roomPassword: String,
        status: String,
        matchTimeText: String? = null,
        matchStartEpochMs: Long? = null,
        entryFee: Double? = null,
        liveStreamUrl: String? = null,
        broadcastStatus: String? = null
    ) {
        viewModelScope.launch {
            repository.updateTournamentRoomAndStatus(
                tournamentId = tournamentId,
                roomId = roomId,
                roomPassword = roomPassword,
                status = status,
                matchTimeText = matchTimeText,
                matchStartEpochMs = matchStartEpochMs,
                entryFee = entryFee,
                liveStreamUrl = liveStreamUrl,
                broadcastStatus = broadcastStatus
            )
                .onSuccess { emitSuccess("Match room & settings synced live") }
                .onFailure { emitError(it.message ?: "Update failed.") }
        }
    }

    fun adminReviewTeamIdentity(
        registrationId: String,
        teamShortName: String,
        teamFullName: String,
        teamLogoUrl: String,
        approvalStatus: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.adminReviewTeamIdentity(
                    registrationId = registrationId,
                    teamShortName = teamShortName,
                    teamFullName = teamFullName,
                    teamLogoUrl = teamLogoUrl,
                    approvalStatus = approvalStatus
                )
                    .onSuccess {
                        emitSuccess("Team identity updated (${approvalStatus.lowercase()})!")
                        onSuccess()
                    }
                    .onFailure { emitError(it.message ?: "Could not update team identity.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun adminUpdateTeamBroadcastScore(
        registrationId: String,
        placementPointsText: String,
        teamRankingText: String,
        onSuccess: () -> Unit = {}
    ) {
        val placement = placementPointsText.toIntOrNull()
        val ranking = teamRankingText.toIntOrNull()
        if (placement == null || placement < 0) {
            emitError("Enter valid placement points (0 or more).")
            return
        }
        if (ranking == null || ranking !in 0..100) {
            emitError("Enter valid team ranking (0–100).")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.adminUpdateTeamBroadcastScore(registrationId, placement, ranking)
                    .onSuccess {
                        emitSuccess("Team placement & ranking points saved!")
                        onSuccess()
                    }
                    .onFailure { emitError(it.message ?: "Could not save team score.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun adminSetProBadge(
        targetAuthUid: String,
        grantBadge: Boolean,
        reason: String = "",
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                repository.adminSetProBadge(targetAuthUid, grantBadge, reason)
                    .onSuccess { updated ->
                        val msg = if (grantBadge) {
                            "FALCO PRO badge granted to ${updated.playerName}!"
                        } else {
                            "FALCO PRO badge removed from ${updated.playerName}."
                        }
                        emitSuccess(msg)
                        onSuccess()
                    }
                    .onFailure { emitError(it.message ?: "Could not update PRO badge.") }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun refreshTournamentRoom(tournamentId: String) {
        viewModelScope.launch {
            repository.refreshTournament(tournamentId)
                .onSuccess { tour ->
                    if (tour.roomId.isNotBlank()) {
                        emitSuccess("Room ID ${tour.roomId} is live!")
                    } else {
                        emitSuccess("Synced! ম্যাচের ৪-৫ মিনিট আগে আইডি ও পাসওয়ার্ড দেওয়া হবে।")
                    }
                }
                .onFailure { emitError(it.message ?: "Could not refresh room status.") }
        }
    }

    fun deleteTournament(tournament: TournamentEntity) {
        viewModelScope.launch {
            repository.deleteTournament(tournament)
                .onSuccess { emitSuccess("Tournament removed") }
                .onFailure { emitError(it.message ?: "Delete failed.") }
        }
    }

    fun awardPrizeToParticipant(registrationId: String, killsText: String, prizeText: String) {
        val kills = killsText.toIntOrNull() ?: 0
        val prize = prizeText.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            repository.awardPrizeToParticipant(registrationId, kills, prize)
                .onSuccess { emitSuccess("Prize credited to player wallet!") }
                .onFailure { emitError(it.message ?: "Could not award prize.") }
        }
    }

    fun adminAdjustUserWallet(playerAuthUid: String, userIdLabel: String, amountText: String, isCredit: Boolean, note: String) {
        val raw = amountText.toDoubleOrNull()
        if (raw == null || raw <= 0) {
            emitError("Enter a positive amount.")
            return
        }
        val delta = if (isCredit) raw else -raw
        viewModelScope.launch {
            repository.adminCreditOrAdjustUserWallet(playerAuthUid, delta, note)
                .onSuccess { emitSuccess("Wallet updated for $userIdLabel") }
                .onFailure { emitError(it.message ?: "Wallet adjustment failed.") }
        }
    }

    fun setPlayerBanStatus(
        playerAuthUid: String,
        userIdLabel: String,
        banned: Boolean,
        reason: String = ""
    ) {
        viewModelScope.launch {
            repository.setPlayerBanStatus(playerAuthUid, banned, reason)
                .onSuccess { updated ->
                    val label = updated.userId.ifBlank { userIdLabel }
                    if (banned) {
                        emitSuccess("User $label (${updated.playerName}) banned!")
                    } else {
                        emitSuccess("User $label (${updated.playerName}) unbanned!")
                    }
                }
                .onFailure { emitError(it.message ?: "Could not update ban status.") }
        }
    }

    fun banOrUnbanByUserIdInput(
        userIdOrFfUid: String,
        banned: Boolean,
        reason: String = ""
    ) {
        viewModelScope.launch {
            repository.banOrUnbanByUserIdInput(userIdOrFfUid, banned, reason)
                .onSuccess { updated ->
                    if (banned) {
                        emitSuccess("Banned User ${updated.userId} (${updated.playerName})!")
                    } else {
                        emitSuccess("Unbanned User ${updated.userId} (${updated.playerName})!")
                    }
                }
                .onFailure { emitError(it.message ?: "Could not process ban request.") }
        }
    }

    private fun emitSuccess(msg: String) {
        _notices.tryEmit(UiNotice.Success(msg))
    }

    private fun emitError(msg: String) {
        _notices.tryEmit(UiNotice.Error(msg))
    }
}
