package com.example

import android.Manifest
import android.app.Application
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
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
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.ui.FlcoViewModel
import com.example.ui.UiNotice
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.findActivity
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.auth.signOutFromGoogle
import com.example.util.FlcoNotificationHelper
import com.example.util.FlcoSoundEffects
import com.example.util.observeTapSound
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AllStatementsScreen
import com.example.ui.screens.ArenaModeCatalog
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FalcoBottomNavBar
import com.example.ui.screens.FalcoEsportsTopBar
import com.example.ui.screens.FalcoHomeDashboard
import com.example.ui.screens.FalcoMediaHubScreen
import com.example.ui.screens.FalcoSupportScreen
import com.example.ui.screens.GameJoinedSuccessDialog
import com.example.ui.screens.GuideTutorialDialog
import com.example.ui.screens.HiddenConsoleDialog
import com.example.ui.screens.JoinTournamentDialog
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MatchDetailsDialog
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.NotificationsInboxDialog
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickSettingsDialog
import com.example.ui.screens.ReferAndEarnScreen
import com.example.ui.screens.RoomCredentialsDialog
import com.example.ui.screens.SupportCenterDialog
import com.example.ui.screens.TermsConditionsDialog
import com.example.ui.screens.TournamentsLobbyScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WelcomePromoDialog
import com.example.ui.screens.formatAmount
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.FlcoTournamentTheme
import com.example.ui.theme.HomeCanvasBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FlcoNotificationHelper.ensureChannels(this)
        FlcoSoundEffects.init(this)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FlcoTournamentTheme {
                Box(modifier = Modifier.fillMaxSize().observeTapSound()) {
                    FlcoTournamentApp()
                }
            }
        }
    }
}

@Composable
fun FlcoTournamentApp() {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) {
        FirebaseApp.getApps(context).isNotEmpty() ||
            runCatching { FirebaseApp.initializeApp(context) }.getOrNull() != null
    }
    if (!isFirebaseReady) {
        MissingFirebaseConfigScreen()
        return
    }

    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authStateFlow = remember { Firebase.auth.authStateFlow() }
    val currentFirebaseUser by authStateFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    // Always launch cleanly as a normal player app; hidden console only opens on secret 5-tap trigger.
    var activePortal by rememberSaveable { mutableStateOf("player") }
    var autoSignInDone by remember { mutableStateOf(Firebase.auth.currentUser != null) }
    var isGoogleSignInBusy by remember { mutableStateOf(false) }
    var googleAuthError by remember { mutableStateOf<String?>(null) }

    var activeGoogleSignInJob by remember { mutableStateOf<Job?>(null) }

    // Holds security key entered in the hidden AuthScreen dialog while Google Sign-In completes
    var pendingAdminPassword by remember { mutableStateOf<String?>(null) }
    var showAuthScreenInsteadOfShell by rememberSaveable { mutableStateOf(false) }
    var openHiddenConsoleOnAuth by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!autoSignInDone) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { autoSignInDone = true },
                onUnauthenticated = { autoSignInDone = true },
                scope = scope
            )
        }
    }

    fun cancelActiveGoogleSignIn() {
        activeGoogleSignInJob?.cancel()
        activeGoogleSignInJob = null
        isGoogleSignInBusy = false
        pendingAdminPassword = null
    }

    fun triggerGoogleSignIn(forConsoleWithKey: String? = null) {
        activeGoogleSignInJob?.cancel()
        googleAuthError = null
        isGoogleSignInBusy = true
        pendingAdminPassword = forConsoleWithKey
        activeGoogleSignInJob = onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { user ->
                activeGoogleSignInJob = null
                isGoogleSignInBusy = false
                if (user != null) {
                    showAuthScreenInsteadOfShell = false
                }
            },
            onAuthError = { msg ->
                activeGoogleSignInJob = null
                isGoogleSignInBusy = false
                pendingAdminPassword = null
                googleAuthError = msg
            },
            onAuthCancelled = {
                activeGoogleSignInJob = null
                isGoogleSignInBusy = false
                pendingAdminPassword = null
            },
            scope = scope
        )
    }

    val activeUser = currentFirebaseUser
    if (!autoSignInDone && activeUser == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EmberOrange)
        }
        return
    }

    if (activeUser == null || showAuthScreenInsteadOfShell) {
        AuthScreen(
            isBusy = isGoogleSignInBusy,
            authError = googleAuthError,
            signedInEmail = activeUser?.email,
            openHiddenConsoleInitially = openHiddenConsoleOnAuth,
            onClearError = { googleAuthError = null },
            onPlayerGoogleSignIn = {
                activePortal = "player"
                openHiddenConsoleOnAuth = false
                triggerGoogleSignIn(null)
            },
            onCancelSignIn = { cancelActiveGoogleSignIn() },
            onHiddenConsoleSignInAndUnlock = { enteredKey ->
                val cleanKey = enteredKey.trim()
                if (cleanKey.isEmpty()) {
                    googleAuthError = "Enter your security key."
                } else {
                    activePortal = "admin"
                    openHiddenConsoleOnAuth = true
                    if (activeUser != null) {
                        pendingAdminPassword = cleanKey
                        showAuthScreenInsteadOfShell = false
                    } else {
                        triggerGoogleSignIn(cleanKey)
                    }
                }
            },
            onHiddenConsoleSwitchGoogle = {
                activePortal = "admin"
                openHiddenConsoleOnAuth = true
                signOutFromGoogle(
                    credentialManager = credentialManager,
                    scope = scope,
                    onSignOutComplete = {
                        googleAuthError = null
                        pendingAdminPassword = null
                        showAuthScreenInsteadOfShell = false
                    }
                )
            }
        )
    } else {
        key(activeUser.uid) {
            AuthenticatedFlcoApp(
                firebaseUser = activeUser,
                isAdminPortal = (activePortal == "admin"),
                initialPendingAdminPassword = pendingAdminPassword,
                onConsumePendingAdminPassword = { pendingAdminPassword = null },
                onEnterHiddenConsole = {
                    openHiddenConsoleOnAuth = false
                    activePortal = "admin"
                },
                onReturnToAdminLoginError = { msg ->
                    googleAuthError = msg
                    openHiddenConsoleOnAuth = true
                    showAuthScreenInsteadOfShell = true
                },
                onExitAdminToPlayer = {
                    activePortal = "player"
                    openHiddenConsoleOnAuth = false
                    pendingAdminPassword = null
                    showAuthScreenInsteadOfShell = false
                },
                onSignOut = {
                    activePortal = "player"
                    openHiddenConsoleOnAuth = false
                    signOutFromGoogle(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = {
                            googleAuthError = null
                            pendingAdminPassword = null
                            showAuthScreenInsteadOfShell = false
                        }
                    )
                }
            )
        }
    }
}

@Composable
private fun MissingFirebaseConfigScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = EmberOrangeBright,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = "Firebase Config Missing",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "This APK was built without app/google-services.json. Upload app/google-services.json to your GitHub app/ folder and rebuild the APK, or generate the APK directly from AI Studio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedFlcoApp(
    firebaseUser: FirebaseUser,
    isAdminPortal: Boolean,
    initialPendingAdminPassword: String?,
    onConsumePendingAdminPassword: () -> Unit,
    onEnterHiddenConsole: () -> Unit,
    onReturnToAdminLoginError: (String) -> Unit,
    onExitAdminToPlayer: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val uid = firebaseUser.uid

    val viewModel: FlcoViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                val repo = FlcoRepository(db)
                FlcoViewModel(repo, uid)
            }
        }
    )

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isProfileInitializing by viewModel.isProfileInitializing.collectAsStateWithLifecycle()
    val profileError by viewModel.profileError.collectAsStateWithLifecycle()
    val isCurrentUserAdmin by viewModel.isCurrentUserAdmin.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val adminAuthError by viewModel.adminAuthError.collectAsStateWithLifecycle()
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val userRegistrations by viewModel.userRegistrations.collectAsStateWithLifecycle()
    val userTransactions by viewModel.userTransactions.collectAsStateWithLifecycle()
    val paymentNumbers by viewModel.paymentNumbers.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val promoBanners by viewModel.promoBanners.collectAsStateWithLifecycle()
    val leaderboardEntries by viewModel.leaderboardEntries.collectAsStateWithLifecycle()
    val roomRosterRegistrations by viewModel.roomRosterRegistrations.collectAsStateWithLifecycle()
    val selectedDashboardTournamentId by viewModel.selectedDashboardTournamentId.collectAsStateWithLifecycle()

    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allRegistrations by viewModel.allRegistrations.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allPaymentTokens by viewModel.allPaymentTokens.collectAsStateWithLifecycle()
    val adminConfig by viewModel.adminConfig.collectAsStateWithLifecycle()
    val badgeAuditLogs by viewModel.badgeAuditLogs.collectAsStateWithLifecycle()
    val playerAppearancesByUid by viewModel.playerAppearancesByUid.collectAsStateWithLifecycle()
    val joinSuccessRegistration by viewModel.joinSuccessRegistration.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var showProfileHiddenConsoleDialog by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    var lastNoticeIsError by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationsEnabled by remember {
        mutableStateOf(FlcoNotificationHelper.areNotificationsEnabled(context))
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = FlcoNotificationHelper.areNotificationsEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        notificationsEnabled = FlcoNotificationHelper.areNotificationsEnabled(context)
    }

    LaunchedEffect(currentUser != null) {
        if (currentUser != null && FlcoNotificationHelper.shouldAutoPromptPermission(context)) {
            FlcoNotificationHelper.markPermissionPrompted(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var previousTournaments by remember { mutableStateOf<Map<String, TournamentEntity>>(emptyMap()) }
    var tournamentBaselineReady by remember { mutableStateOf(false) }
    var previousTxStatuses by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var txBaselineReady by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser != null) {
        if (currentUser != null) {
            delay(3000)
            if (!tournamentBaselineReady) {
                previousTournaments = tournaments.associateBy { it.id }
                tournamentBaselineReady = true
            }
            if (!txBaselineReady) {
                previousTxStatuses = userTransactions.associateBy({ it.id }, { it.status })
                txBaselineReady = true
            }
        }
    }

    LaunchedEffect(tournaments, userRegistrations, currentUser) {
        val activePlayer = currentUser ?: return@LaunchedEffect
        if (activePlayer.banned) return@LaunchedEffect
        if (!tournamentBaselineReady) {
            if (tournaments.isNotEmpty()) {
                previousTournaments = tournaments.associateBy { it.id }
                tournamentBaselineReady = true
            }
            return@LaunchedEffect
        }

        val joinedIds = userRegistrations.map { it.tournamentId }.toSet()
        tournaments.forEach { tournament ->
            val prev = previousTournaments[tournament.id]
            if (prev == null) {
                if (tournament.status != TournamentStatus.COMPLETED) {
                    FlcoNotificationHelper.postNotification(
                        context = context,
                        channelId = FlcoNotificationHelper.CHANNEL_MATCH_UPDATES,
                        notificationId = ("new_${tournament.id}").hashCode(),
                        title = "New Tournament: ${tournament.title}",
                        body = "${tournament.mode} (${tournament.mapName}) • Entry ৳${tournament.entryFee.toInt()} • Prize ৳${tournament.prizePool.toInt()}"
                    )
                }
            } else if (tournament.id in joinedIds) {
                val roomUpdated = tournament.roomId.isNotBlank() &&
                    (tournament.roomId != prev.roomId || tournament.roomPassword != prev.roomPassword)
                if (roomUpdated) {
                    FlcoNotificationHelper.postNotification(
                        context = context,
                        channelId = FlcoNotificationHelper.CHANNEL_MATCH_UPDATES,
                        notificationId = ("room_${tournament.id}").hashCode(),
                        title = "Room Details Live: ${tournament.title}",
                        body = "Room ID: ${tournament.roomId} • Pass: ${tournament.roomPassword.ifBlank { "Open" }}"
                    )
                }
            }
        }
        previousTournaments = tournaments.associateBy { it.id }
    }

    LaunchedEffect(userTransactions, currentUser) {
        val activePlayer = currentUser ?: return@LaunchedEffect
        if (activePlayer.banned) return@LaunchedEffect
        if (!txBaselineReady) {
            if (userTransactions.isNotEmpty()) {
                previousTxStatuses = userTransactions.associateBy({ it.id }, { it.status })
                txBaselineReady = true
            }
            return@LaunchedEffect
        }

        userTransactions.forEach { tx ->
            val prevStatus = previousTxStatuses[tx.id]
            if (prevStatus == null) {
                if (tx.type in listOf(
                        TransactionType.PRIZE,
                        TransactionType.ADMIN_CREDIT,
                        TransactionType.REFUND,
                        TransactionType.GIFT_RECEIVED,
                        TransactionType.REFERRAL_BONUS
                    )
                ) {
                    FlcoNotificationHelper.postNotification(
                        context = context,
                        channelId = FlcoNotificationHelper.CHANNEL_WALLET_UPDATES,
                        notificationId = ("tx_${tx.id}").hashCode(),
                        title = "Wallet Credited: +৳${formatAmount(tx.amount)}",
                        body = tx.note.ifBlank { "${tx.type.replace("_", " ")} added to your FLCO Wallet." }
                    )
                }
            } else if (prevStatus == TransactionStatus.PENDING && prevStatus != tx.status) {
                FlcoNotificationHelper.postNotification(
                    context = context,
                    channelId = FlcoNotificationHelper.CHANNEL_WALLET_UPDATES,
                    notificationId = ("tx_${tx.id}").hashCode(),
                    title = "${tx.type} ${tx.status}",
                    body = "৳${tx.amount.toInt()} via ${tx.method} has been ${tx.status.lowercase()}."
                )
            }
        }
        previousTxStatuses = userTransactions.associateBy({ it.id }, { it.status })
    }

    LaunchedEffect(uid, isAdminPortal) {
        if (!isAdminPortal) {
            viewModel.lockAdmin()
            viewModel.ensurePlayerProfile(firebaseUser)
        }
    }

    LaunchedEffect(initialPendingAdminPassword, isAdminPortal) {
        val pendingPass = initialPendingAdminPassword
        if (isAdminPortal && !pendingPass.isNullOrBlank()) {
            onConsumePendingAdminPassword()
            viewModel.unlockAdmin(
                password = pendingPass,
                onError = { errMsg ->
                    onReturnToAdminLoginError(errMsg)
                }
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.notices.collect { notice ->
            lastNoticeIsError = if (notice is UiNotice.Error) 1 else 0
            val msg = when (notice) {
                is UiNotice.Success -> notice.message
                is UiNotice.Error -> notice.message
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        when {
            isAdminPortal && isAdminUnlocked -> {
                AdminPanelScreen(
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allTransactions = allTransactions,
                    allUsers = allUsers,
                    paymentNumbers = paymentNumbers,
                    paymentTokens = allPaymentTokens,
                    adminConfig = adminConfig,
                    appSettings = appSettings,
                    promoBanners = promoBanners,
                    badgeAuditLogs = badgeAuditLogs,
                    isBusy = isBusy,
                    onCreateTournament = viewModel::createTournament,
                    onUpdateRoomAndStatus = viewModel::updateTournamentRoomAndStatus,
                    onDeleteTournament = viewModel::deleteTournament,
                    onAwardPrize = viewModel::awardPrizeToParticipant,
                    onReviewTeamIdentity = { regId, shortName, fullName, logoUrl, status ->
                        viewModel.adminReviewTeamIdentity(regId, shortName, fullName, logoUrl, status)
                    },
                    onUpdateTeamBroadcastScore = { regId, placement, ranking ->
                        viewModel.adminUpdateTeamBroadcastScore(regId, placement, ranking)
                    },
                    onSetProBadge = { targetUid, grant, reason ->
                        viewModel.adminSetProBadge(targetUid, grant, reason)
                    },
                    onApproveTransaction = viewModel::approveTransaction,
                    onRejectTransaction = viewModel::rejectTransaction,
                    onSavePaymentNumbers = viewModel::savePaymentNumbers,
                    onSaveAppSettings = viewModel::saveAppSettings,
                    onSavePromoBanner = viewModel::savePromoBanner,
                    onTogglePromoBannerActive = viewModel::togglePromoBannerActive,
                    onDeletePromoBanner = viewModel::deletePromoBanner,
                    onAddPaymentToken = viewModel::adminAddPaymentToken,
                    onDeletePaymentToken = viewModel::deletePaymentToken,
                    onAdjustUserWallet = viewModel::adminAdjustUserWallet,
                    onSetPlayerBanStatus = viewModel::setPlayerBanStatus,
                    onBanByUserIdInput = viewModel::banOrUnbanByUserIdInput,
                    onUpdateAdminCredentials = viewModel::updateAdminCredentials,
                    onExitToPlayerPanel = {
                        viewModel.lockAdmin()
                        onExitAdminToPlayer()
                    },
                    onSignOut = {
                        viewModel.lockAdmin()
                        onSignOut()
                    }
                )
            }

            isAdminPortal -> {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    if (isBusy || !initialPendingAdminPassword.isNullOrBlank()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = EmberOrange)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Verifying System Access...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = EmberOrangeBright,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Console Locked",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Verify your authorized Google account and security key to access this console.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { onSignOut() },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Return to Sign In")
                                }
                            }
                        }
                    }
                }
            }

            currentUser != null && currentUser!!.banned -> {
                BannedAccountScreen(
                    user = currentUser!!,
                    onSignOut = onSignOut
                )
            }

            currentUser != null -> {
                val user = currentUser!!
                UserMainShell(
                    user = user,
                    notificationsEnabled = notificationsEnabled,
                    isBusy = isBusy,
                    canOpenHiddenConsole = isCurrentUserAdmin,
                    tournaments = tournaments,
                    userRegistrations = userRegistrations,
                    roomRosterRegistrations = roomRosterRegistrations,
                    selectedDashboardTournamentId = selectedDashboardTournamentId,
                    userTransactions = userTransactions,
                    paymentNumbers = paymentNumbers,
                    appSettings = appSettings,
                    promoBanners = promoBanners,
                    leaderboardEntries = leaderboardEntries,
                    playerAppearancesByUid = playerAppearancesByUid,
                    onConfigureNotifications = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !FlcoNotificationHelper.hasRuntimePermission(context)
                        ) {
                            val activity = context.findActivity()
                            val shouldShowRationale = activity != null &&
                                ActivityCompat.shouldShowRequestPermissionRationale(
                                    activity,
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            val alreadyPrompted = !FlcoNotificationHelper.shouldAutoPromptPermission(context)
                            if (!alreadyPrompted || shouldShowRationale) {
                                FlcoNotificationHelper.markPermissionPrompted(context)
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                FlcoNotificationHelper.openAppNotificationSettings(context)
                            }
                        } else {
                            FlcoNotificationHelper.openAppNotificationSettings(context)
                        }
                    },
                    onSelectDashboardTournament = viewModel::selectDashboardTournament,
                    onJoinTournament = viewModel::joinTournament,
                    onUpdateRoster = viewModel::updateRegistrationRoster,
                    onRefreshRoomClick = viewModel::refreshTournamentRoom,
                    onRequestDeposit = viewModel::requestDeposit,
                    onRequestWithdraw = viewModel::requestWithdraw,
                    onLookupRecipient = viewModel::lookupRecipientForGift,
                    onSendGift = viewModel::sendGiftBalance,
                    onApplyReferralCode = { code -> viewModel.applyReferralCode(code) },
                    onUpdateProfile = viewModel::updateProfile,
                    onSaveProfileAvatar = viewModel::updatePlayerAvatar,
                    onRemoveProfileAvatar = viewModel::removePlayerAvatar,
                    onDownloadRecoveryCard = { viewModel.downloadRecoveryCard(context, user) },
                    onOpenHiddenConsole = {
                        if (isCurrentUserAdmin) {
                            viewModel.clearAdminAuthError()
                            showProfileHiddenConsoleDialog = true
                        }
                    },
                    onLogout = onSignOut
                )
            }

            isProfileInitializing || profileError == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_falco_app_logo),
                            contentDescription = "FLCO App Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        CircularProgressIndicator(color = EmberOrange)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Syncing your FLCO player profile...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Could Not Load Profile",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = profileError ?: "Please check your internet connection and retry.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { viewModel.ensurePlayerProfile(firebaseUser) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Retry")
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, SlateOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Sign Out", color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = if (lastNoticeIsError == 1) CrimsonContainer else NeonEmeraldContainer,
                contentColor = if (lastNoticeIsError == 1) TextPrimary else NeonEmerald
            )
        }
    }

    if (showProfileHiddenConsoleDialog && isCurrentUserAdmin) {
        HiddenConsoleDialog(
            isBusy = isBusy,
            authError = adminAuthError,
            signedInEmail = firebaseUser.email,
            onClearError = { viewModel.clearAdminAuthError() },
            onVerifyAndUnlock = { enteredKey ->
                viewModel.unlockAdmin(
                    password = enteredKey.trim(),
                    onSuccess = {
                        showProfileHiddenConsoleDialog = false
                        onEnterHiddenConsole()
                    }
                )
            },
            onSwitchGoogle = null,
            onDismiss = {
                viewModel.clearAdminAuthError()
                showProfileHiddenConsoleDialog = false
            }
        )
    }

    joinSuccessRegistration?.let { reg ->
        GameJoinedSuccessDialog(
            registration = reg,
            onDismiss = viewModel::clearJoinSuccessDialog
        )
    }
}

@Composable
private fun BannedAccountScreen(
    user: UserEntity,
    onSignOut: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, CrimsonAlert),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Account Banned",
                        tint = CrimsonAlert,
                        modifier = Modifier
                            .padding(14.dp)
                            .size(40.dp)
                    )
                }
                Text(
                    text = "ACCOUNT BANNED",
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrimsonAlert,
                    textAlign = TextAlign.Center
                )
                Surface(
                    color = EmberOrangeContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "User ID: ${user.userId} • ${user.playerName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    color = CrimsonContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Reason",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrimsonAlert
                        )
                        Text(
                            text = user.banReason.ifBlank { "Using Hack / Fair Play Violation" },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                }
                Text(
                    text = "Your FLCO Tournament account has been suspended by Admin. Tournament entry, deposits, withdrawals, and profile updates are disabled.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "If Admin lifts this ban for your User ID, your account will unlock automatically.",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("banned_sign_out_button")
                ) {
                    Text("Sign Out")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserMainShell(
    user: UserEntity,
    notificationsEnabled: Boolean,
    isBusy: Boolean,
    canOpenHiddenConsole: Boolean,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    roomRosterRegistrations: List<RegistrationEntity>,
    selectedDashboardTournamentId: String?,
    userTransactions: List<WalletTransactionEntity>,
    paymentNumbers: PaymentNumbers,
    appSettings: AppSettings,
    promoBanners: List<PromoBannerEntity>,
    leaderboardEntries: List<LeaderboardEntryEntity>,
    playerAppearancesByUid: Map<String, PlayerPublicAppearance>,
    onConfigureNotifications: () -> Unit,
    onSelectDashboardTournament: (String?) -> Unit,
    onJoinTournament: (String, String, String, Int, List<String>, List<String>, String, String, String) -> Unit,
    onUpdateRoster: (String, String, String, List<String>, List<String>, String?) -> Unit,
    onRefreshRoomClick: (String) -> Unit,
    onRequestDeposit: (String, String, String, String) -> Unit,
    onRequestWithdraw: (String, String, String) -> Unit,
    onLookupRecipient: (String, (Result<PlayerDirectoryEntry>) -> Unit) -> Unit,
    onSendGift: (String, String, String, () -> Unit) -> Unit,
    onApplyReferralCode: (String) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSaveProfileAvatar: (String, () -> Unit) -> Unit,
    onRemoveProfileAvatar: (() -> Unit) -> Unit,
    onDownloadRecoveryCard: () -> Unit,
    onOpenHiddenConsole: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeSubScreen by rememberSaveable { mutableStateOf<String?>(null) } // "wallet", "my_matches", "refer", "leaderboard", "statements"
    var homeSearchQuery by rememberSaveable { mutableStateOf("") }
    var scheduleInitialMode by rememberSaveable { mutableStateOf<String?>(null) }
    var scheduleNavToken by rememberSaveable { mutableIntStateOf(0) }
    var showWelcomePromo by rememberSaveable { mutableStateOf(true) }
    var showNotificationsInbox by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showSupportDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var activeGuideIsGift by remember { mutableStateOf<Boolean?>(null) }
    var featuredDetailsTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var featuredJoinTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var featuredRoomTarget by remember { mutableStateOf<Pair<TournamentEntity, RegistrationEntity>?>(null) }

    val isHomeShowcase = activeSubScreen == null && selectedTab == 0
    val isLeaderboardShowcase = activeSubScreen == "leaderboard"
    val isLightSystemBars = isHomeShowcase || isLeaderboardShowcase
    val view = LocalView.current
    val context = LocalContext.current
    DisposableEffect(isLightSystemBars, view) {
        val window = context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = isLightSystemBars
        controller?.isAppearanceLightNavigationBars = isLightSystemBars
        onDispose {
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
        }
    }

    val joinedTournamentIds = remember(userRegistrations) {
        userRegistrations.map { it.tournamentId }.toSet()
    }
    val alertCount = remember(tournaments, joinedTournamentIds, userTransactions) {
        val liveRooms = tournaments.count {
            it.id in joinedTournamentIds && it.roomId.isNotBlank() && it.status != TournamentStatus.COMPLETED
        }
        val pendingTx = userTransactions.count { it.status == TransactionStatus.PENDING }
        liveRooms + pendingTx
    }

    fun openScheduleWithMode(modeKey: String?) {
        activeSubScreen = null
        scheduleInitialMode = modeKey
        scheduleNavToken += 1
        selectedTab = 1
    }

    BackHandler(enabled = activeSubScreen != null || selectedTab != 0) {
        if (activeSubScreen != null) {
            activeSubScreen = null
        } else {
            selectedTab = 0
        }
    }

    Scaffold(
        containerColor = if (isLightSystemBars) HomeCanvasBg else ObsidianBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (!isLeaderboardShowcase) {
                FalcoEsportsTopBar(
                    user = user,
                    alertCount = alertCount,
                    isLightShowcase = isHomeShowcase,
                    searchQuery = homeSearchQuery,
                    onSearchQueryChange = { homeSearchQuery = it },
                    onWalletClick = { activeSubScreen = "wallet" },
                    onNotificationsClick = { showNotificationsInbox = true },
                    onSettingsClick = { showSettingsDialog = true }
                )
            }
        },
        bottomBar = {
            if (!isLeaderboardShowcase) {
                FalcoBottomNavBar(
                    selectedTab = selectedTab,
                    hasActiveSubScreen = activeSubScreen != null,
                    isLightShowcase = isHomeShowcase,
                    onSelectTab = { tabIndex ->
                        activeSubScreen = null
                        if (tabIndex == 1) {
                            scheduleInitialMode = null
                            scheduleNavToken += 1
                        }
                        selectedTab = tabIndex
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeSubScreen) {
                "wallet" -> Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
                    Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { activeSubScreen = null },
                                modifier = Modifier.testTag("wallet_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimary
                                )
                            }
                            Column {
                                Text("Payments & Wallet", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text("Deposit, Withdraw & Friend Gift", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WalletScreen(
                            user = user,
                            transactions = userTransactions,
                            paymentNumbers = paymentNumbers,
                            isBusy = isBusy,
                            onRequestDeposit = onRequestDeposit,
                            onRequestWithdraw = onRequestWithdraw,
                            onLookupRecipient = onLookupRecipient,
                            onSendGift = onSendGift,
                            onOpenGuide = { isGift -> activeGuideIsGift = isGift },
                            onOpenAllStatements = { activeSubScreen = "statements" }
                        )
                    }
                }
                "my_matches" -> Column(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
                    Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { activeSubScreen = null },
                                modifier = Modifier.testTag("teams_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = TextPrimary
                                )
                            }
                            Column {
                                Text("Joined Teams & Rooms", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text("Room IDs, Slots & Squad Rosters", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        MyMatchesScreen(
                            currentUser = user,
                            tournaments = tournaments,
                            userRegistrations = userRegistrations,
                            roomRosterRegistrations = roomRosterRegistrations,
                            selectedDashboardTournamentId = selectedDashboardTournamentId,
                            playerAppearancesByUid = playerAppearancesByUid,
                            onSelectDashboardTournament = onSelectDashboardTournament,
                            onUpdateRoster = onUpdateRoster
                        )
                    }
                }
                "refer" -> ReferAndEarnScreen(
                    user = user,
                    isBusy = isBusy,
                    onApplyReferralCode = onApplyReferralCode,
                    onBack = { activeSubScreen = null }
                )
                "leaderboard" -> LeaderboardScreen(
                    currentUser = user,
                    entries = leaderboardEntries,
                    alertCount = alertCount,
                    onWalletClick = { activeSubScreen = "wallet" },
                    onNotificationsClick = { showNotificationsInbox = true },
                    onBack = { activeSubScreen = null }
                )
                "statements" -> AllStatementsScreen(
                    transactions = userTransactions,
                    onBack = { activeSubScreen = null }
                )
                else -> when (selectedTab) {
                    0 -> FalcoHomeDashboard(
                        user = user,
                        tournaments = tournaments,
                        userRegistrations = userRegistrations,
                        promoBanners = promoBanners,
                        searchQuery = homeSearchQuery,
                        onOpenTournaments = { openScheduleWithMode(ArenaModeCatalog.ALL_KEY) },
                        onOpenLiveMatches = {
                            val hasLive = tournaments.any { it.status == TournamentStatus.LIVE }
                            openScheduleWithMode(
                                if (hasLive) ArenaModeCatalog.LIVE_KEY else ArenaModeCatalog.ALL_KEY
                            )
                        },
                        onOpenMode = { modeKey -> openScheduleWithMode(modeKey) },
                        onOpenTeams = { activeSubScreen = "my_matches" },
                        onOpenPayments = { activeSubScreen = "wallet" },
                        onOpenRules = { showTermsDialog = true },
                        onOpenRankings = { activeSubScreen = "leaderboard" },
                        onOpenRefer = { activeSubScreen = "refer" },
                        onOpenFeaturedMatch = { tournament ->
                            onSelectDashboardTournament(tournament.id)
                            featuredDetailsTarget = tournament
                        },
                        onSettingsClick = { showSettingsDialog = true }
                    )
                    1 -> TournamentsLobbyScreen(
                        user = user,
                        tournaments = tournaments,
                        userRegistrations = userRegistrations,
                        roomRosterRegistrations = roomRosterRegistrations,
                        promoBanners = promoBanners,
                        playerAppearancesByUid = playerAppearancesByUid,
                        onSelectDashboardTournament = onSelectDashboardTournament,
                        onJoinTournament = onJoinTournament,
                        onUpdateRoster = onUpdateRoster,
                        onNavigateToWallet = { activeSubScreen = "wallet" },
                        onRefreshRoomClick = onRefreshRoomClick,
                        onOpenRefer = { activeSubScreen = "refer" },
                        onOpenLeaderboard = { activeSubScreen = "leaderboard" },
                        onOpenSupport = { showSupportDialog = true },
                        onOpenGuide = { isGift -> activeGuideIsGift = isGift },
                        onOpenTerms = { showTermsDialog = true },
                        initialModeKey = scheduleInitialMode,
                        navigationToken = scheduleNavToken
                    )
                    2 -> FalcoMediaHubScreen(
                        user = user,
                        tournaments = tournaments,
                        userRegistrations = userRegistrations,
                        onOpenGuide = { isGift -> activeGuideIsGift = isGift },
                        onOpenLeaderboard = { activeSubScreen = "leaderboard" },
                        onOpenRefer = { activeSubScreen = "refer" },
                        onOpenMyMatches = { activeSubScreen = "my_matches" },
                        onOpenMatchDetails = { tournament ->
                            onSelectDashboardTournament(tournament.id)
                            featuredDetailsTarget = tournament
                        }
                    )
                    3 -> ProfileScreen(
                        user = user,
                        notificationsEnabled = notificationsEnabled,
                        canOpenHiddenConsole = canOpenHiddenConsole,
                        isSavingAvatar = isBusy,
                        onConfigureNotifications = onConfigureNotifications,
                        onUpdateProfile = onUpdateProfile,
                        onSaveProfileAvatar = onSaveProfileAvatar,
                        onRemoveProfileAvatar = onRemoveProfileAvatar,
                        onDownloadRecoveryCard = onDownloadRecoveryCard,
                        onNavigateToWallet = { activeSubScreen = "wallet" },
                        onOpenAllStatements = { activeSubScreen = "statements" },
                        onOpenReferAndEarn = { activeSubScreen = "refer" },
                        onOpenLeaderboard = { activeSubScreen = "leaderboard" },
                        onOpenSupport = { selectedTab = 4 },
                        onOpenTerms = { showTermsDialog = true },
                        onOpenHiddenConsole = onOpenHiddenConsole,
                        onLogout = onLogout
                    )
                    else -> FalcoSupportScreen(
                        appSettings = appSettings,
                        onOpenGuide = { isGift -> activeGuideIsGift = isGift },
                        onOpenTerms = { showTermsDialog = true }
                    )
                }
            }
        }
    }

    featuredDetailsTarget?.let { tournament ->
        LaunchedEffect(tournament.id) {
            onSelectDashboardTournament(tournament.id)
        }
        MatchDetailsDialog(
            tournament = tournament,
            userRegistration = userRegistrations.firstOrNull { it.tournamentId == tournament.id },
            registrations = roomRosterRegistrations.filter { it.tournamentId == tournament.id },
            playerAppearancesByUid = playerAppearancesByUid,
            currentUserAuthUid = user.authUid,
            onDismiss = {
                featuredDetailsTarget = null
                onSelectDashboardTournament(null)
            },
            onJoinClick = { featuredJoinTarget = tournament },
            onViewRoomClick = { reg -> featuredRoomTarget = tournament to reg },
            onRefreshParticipants = {
                onSelectDashboardTournament(tournament.id)
                onRefreshRoomClick(tournament.id)
            },
            onUpdateRoster = { ign, ffUid, mateUids, mateNames, logoUrl ->
                onUpdateRoster(tournament.id, ign, ffUid, mateUids, mateNames, logoUrl)
            }
        )
    }

    featuredJoinTarget?.let { tournament ->
        JoinTournamentDialog(
            tournament = tournament,
            user = user,
            onDismiss = { featuredJoinTarget = null },
            onConfirmJoin = { ign, ffUid, teamSize, teammateUids, teammateNames, shortName, fullName, logoUrl ->
                onJoinTournament(
                    tournament.id,
                    ign,
                    ffUid,
                    teamSize,
                    teammateUids,
                    teammateNames,
                    shortName,
                    fullName,
                    logoUrl
                )
                featuredJoinTarget = null
                featuredDetailsTarget = null
            },
            onGoToWallet = {
                featuredJoinTarget = null
                featuredDetailsTarget = null
                activeSubScreen = "wallet"
            }
        )
    }

    featuredRoomTarget?.let { (tournament, registration) ->
        RoomCredentialsDialog(
            tournament = tournament,
            registration = registration,
            onDismiss = { featuredRoomTarget = null }
        )
    }

    if (showSettingsDialog) {
        QuickSettingsDialog(
            user = user,
            notificationsEnabled = notificationsEnabled,
            onConfigureNotifications = onConfigureNotifications,
            onOpenWallet = { activeSubScreen = "wallet" },
            onOpenProfile = {
                activeSubScreen = null
                selectedTab = 3
            },
            onOpenRules = { showTermsDialog = true },
            onOpenSupport = {
                activeSubScreen = null
                selectedTab = 4
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showWelcomePromo) {
        WelcomePromoDialog(
            customBanners = promoBanners,
            onDismiss = { showWelcomePromo = false },
            onAction = { action ->
                when (action) {
                    "matches" -> openScheduleWithMode(ArenaModeCatalog.ALL_KEY)
                    "live" -> {
                        val hasLive = tournaments.any { it.status == TournamentStatus.LIVE }
                        openScheduleWithMode(
                            if (hasLive) ArenaModeCatalog.LIVE_KEY else ArenaModeCatalog.ALL_KEY
                        )
                    }
                    "payments" -> activeSubScreen = "wallet"
                    "refer" -> activeSubScreen = "refer"
                    "support" -> {
                        activeSubScreen = null
                        selectedTab = 4
                    }
                }
            }
        )
    }

    if (showNotificationsInbox) {
        NotificationsInboxDialog(
            notificationsEnabled = notificationsEnabled,
            tournaments = tournaments,
            userRegistrations = userRegistrations,
            transactions = userTransactions,
            onConfigureNotifications = {
                showNotificationsInbox = false
                onConfigureNotifications()
            },
            onDismiss = { showNotificationsInbox = false }
        )
    }

    if (showSupportDialog) {
        SupportCenterDialog(
            appSettings = appSettings,
            onDismiss = { showSupportDialog = false }
        )
    }

    if (showTermsDialog) {
        TermsConditionsDialog(
            onDismiss = { showTermsDialog = false }
        )
    }

    activeGuideIsGift?.let { isGift ->
        GuideTutorialDialog(
            isGiftGuide = isGift,
            videoUrl = if (isGift) appSettings.giftVideoUrl else appSettings.depositVideoUrl,
            onDismiss = { activeGuideIsGift = null }
        )
    }
}
