package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Password
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AdminConfig
import com.example.data.local.AppSettings
import com.example.data.local.BadgeAuditLogEntity
import com.example.data.local.PaymentNumbers
import com.example.data.local.PromoBannerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allTransactions: List<WalletTransactionEntity>,
    allUsers: List<UserEntity>,
    paymentNumbers: PaymentNumbers,
    paymentTokens: List<VerifiedPaymentTokenEntity>,
    adminConfig: AdminConfig,
    appSettings: AppSettings = AppSettings(),
    promoBanners: List<PromoBannerEntity> = emptyList(),
    badgeAuditLogs: List<BadgeAuditLogEntity> = emptyList(),
    isBusy: Boolean = false,
    onCreateTournament: (String, String, String, String, String, String, String, String, String, Long) -> Unit,
    onUpdateRoomAndStatus: (String, String, String, String, String?, Long?, Double?, String?, String?) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onReviewTeamIdentity: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onUpdateTeamBroadcastScore: (String, String, String) -> Unit = { _, _, _ -> },
    onSetProBadge: (String, Boolean, String) -> Unit = { _, _, _ -> },
    onApproveTransaction: (String) -> Unit,
    onRejectTransaction: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String) -> Unit,
    onSaveAppSettings: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onSavePromoBanner: (String?, String, String, String, String, String, String, String, String, Boolean, Int) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onTogglePromoBannerActive: (String, Boolean) -> Unit = { _, _ -> },
    onDeletePromoBanner: (String) -> Unit = {},
    onAddPaymentToken: (String, String, String, String) -> Unit,
    onDeletePaymentToken: (VerifiedPaymentTokenEntity) -> Unit,
    onAdjustUserWallet: (String, String, String, Boolean, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit,
    onBanByUserIdInput: (String, Boolean, String) -> Unit,
    onUpdateAdminCredentials: (String, String, String, () -> Unit, (String) -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onExitToPlayerPanel: () -> Unit = onSignOut
) {
    var selectedSectionName by rememberSaveable { mutableStateOf(AdminSection.DASHBOARD.name) }
    val selectedSection = remember(selectedSectionName) {
        AdminSection.entries.firstOrNull { it.name == selectedSectionName } ?: AdminSection.DASHBOARD
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    BackHandler(enabled = drawerState.isOpen || selectedSection != AdminSection.DASHBOARD) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            selectedSectionName = AdminSection.DASHBOARD.name
        }
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showAdminCredentialsDialog by remember { mutableStateOf(false) }

    val pendingDepositsCount = remember(allTransactions) {
        allTransactions.count {
            it.type == TransactionType.DEPOSIT && it.status == TransactionStatus.PENDING
        }
    }
    val pendingWithdrawalsCount = remember(allTransactions) {
        allTransactions.count {
            it.type == TransactionType.WITHDRAW && it.status == TransactionStatus.PENDING
        }
    }
    val pendingCount = pendingDepositsCount + pendingWithdrawalsCount
    val readyTokensCount = remember(paymentTokens) {
        paymentTokens.count { !it.isClaimed }
    }
    val bannedUsersCount = remember(allUsers) {
        allUsers.count { it.banned }
    }
    val proBadgeHoldersCount = remember(allUsers) {
        allUsers.count { it.proBadgeEnabled }
    }
    val activeAdsCount = remember(promoBanners) {
        promoBanners.count { it.active }
    }

    fun selectSection(section: AdminSection) {
        selectedSectionName = section.name
        scope.launch { drawerState.close() }
    }

    fun navigateFromHub(tab: Int, subTab: Int) {
        selectedSectionName = when (tab) {
            1 -> if (subTab == 1) AdminSection.PARTICIPANTS.name else AdminSection.MATCHES.name
            2 -> when (subTab) {
                1 -> AdminSection.AUTO_TRXID.name
                2 -> AdminSection.PAY_NUMBERS.name
                else -> when {
                    pendingDepositsCount > 0 && pendingWithdrawalsCount == 0 -> AdminSection.DEPOSITS.name
                    pendingWithdrawalsCount > 0 && pendingDepositsCount == 0 -> AdminSection.WITHDRAWALS.name
                    else -> AdminSection.ALL_TRANSACTIONS.name
                }
            }
            3 -> if (subTab == 1) AdminSection.ANTI_HACK.name else AdminSection.USERS.name
            4 -> when (subTab) {
                1 -> AdminSection.SUPPORT_LINKS.name
                2 -> AdminSection.SECURITY.name
                else -> AdminSection.PROMO_ADS.name
            }
            else -> AdminSection.DASHBOARD.name
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AdminDrawerSheetContent(
                selectedSection = selectedSection,
                adminEmail = adminConfig.adminEmail,
                badges = AdminDrawerBadgeCounts(
                    pendingDeposits = pendingDepositsCount,
                    pendingWithdrawals = pendingWithdrawalsCount,
                    readyTokens = readyTokensCount,
                    proBadgeHolders = proBadgeHoldersCount,
                    bannedUsers = bannedUsersCount,
                    activeAds = activeAdsCount
                ),
                onSelectSection = { selectSection(it) },
                onExitToPlayerPanel = {
                    scope.launch { drawerState.close() }
                    onExitToPlayerPanel()
                }
            )
        }
    ) {
        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.statusBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSurface),
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("admin_drawer_menu_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (pendingCount > 0) {
                                        Badge(containerColor = CrimsonAlert, contentColor = TextPrimary) {
                                            Text("$pendingCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open Admin Sections Menu",
                                    tint = TextPrimary
                                )
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_falco_app_logo),
                                contentDescription = "FLCO App Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = selectedSection.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "FLCO Admin • ${selectedSection.groupTitle ?: "Executive Overview"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showAdminCredentialsDialog = true }) {
                            Icon(Icons.Default.Password, contentDescription = "Operator Email & Key", tint = CyberGold)
                        }
                        IconButton(
                            onClick = onExitToPlayerPanel,
                            modifier = Modifier.testTag("admin_logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Exit to Player Panel", tint = CrimsonAlert)
                        }
                    }
                )
            },
            floatingActionButton = {
                if (selectedSection == AdminSection.MATCHES) {
                    FloatingActionButton(
                        onClick = { showCreateDialog = true },
                        containerColor = EmberOrange,
                        contentColor = TextPrimary,
                        modifier = Modifier.testTag("admin_create_tournament_fab")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Create Tournament")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedSection) {
                    AdminSection.DASHBOARD -> AdminOverviewTab(
                        tournaments = tournaments,
                        allUsers = allUsers,
                        allTransactions = allTransactions,
                        paymentTokens = paymentTokens,
                        promoBanners = promoBanners,
                        adminConfig = adminConfig,
                        pendingRequestsCount = pendingCount,
                        onCreateMatchClick = { showCreateDialog = true },
                        onNavigate = { tab, sub -> navigateFromHub(tab, sub) }
                    )

                    AdminSection.MATCHES -> AdminTournamentsTab(
                        tournaments = tournaments,
                        allRegistrations = allRegistrations,
                        allTransactions = allTransactions,
                        allUsers = allUsers,
                        subTab = 0,
                        onSubTabChange = { if (it == 1) selectSection(AdminSection.PARTICIPANTS) },
                        onUpdateRoomAndStatus = onUpdateRoomAndStatus,
                        onDeleteTournament = onDeleteTournament,
                        onAwardPrize = onAwardPrize,
                        onReviewTeamIdentity = onReviewTeamIdentity,
                        onUpdateTeamBroadcastScore = onUpdateTeamBroadcastScore,
                        onAdjustWallet = onAdjustUserWallet,
                        onSetPlayerBanStatus = onSetPlayerBanStatus,
                        showSegmentedHeader = false
                    )

                    AdminSection.PARTICIPANTS -> AdminTournamentsTab(
                        tournaments = tournaments,
                        allRegistrations = allRegistrations,
                        allTransactions = allTransactions,
                        allUsers = allUsers,
                        subTab = 1,
                        onSubTabChange = { if (it == 0) selectSection(AdminSection.MATCHES) },
                        onUpdateRoomAndStatus = onUpdateRoomAndStatus,
                        onDeleteTournament = onDeleteTournament,
                        onAwardPrize = onAwardPrize,
                        onReviewTeamIdentity = onReviewTeamIdentity,
                        onUpdateTeamBroadcastScore = onUpdateTeamBroadcastScore,
                        onAdjustWallet = onAdjustUserWallet,
                        onSetPlayerBanStatus = onSetPlayerBanStatus,
                        showSegmentedHeader = false
                    )

                    AdminSection.USERS -> AdminUsersTab(
                        users = allUsers,
                        allRegistrations = allRegistrations,
                        subTab = 0,
                        onSubTabChange = { if (it == 1) selectSection(AdminSection.ANTI_HACK) },
                        onAdjustWallet = onAdjustUserWallet,
                        onSetPlayerBanStatus = onSetPlayerBanStatus,
                        onBanByUserIdInput = onBanByUserIdInput,
                        showSegmentedHeader = false
                    )

                    AdminSection.DEPOSITS -> AdminWalletRequestsTab(
                        transactions = allTransactions,
                        paymentNumbers = paymentNumbers,
                        paymentTokens = paymentTokens,
                        subTab = 0,
                        onSubTabChange = {},
                        onApprove = onApproveTransaction,
                        onReject = onRejectTransaction,
                        onSavePaymentNumbers = onSavePaymentNumbers,
                        onAddPaymentToken = onAddPaymentToken,
                        onDeletePaymentToken = onDeletePaymentToken,
                        showSegmentedHeader = false,
                        lockedTypeFilter = TransactionType.DEPOSIT
                    )

                    AdminSection.WITHDRAWALS -> AdminWalletRequestsTab(
                        transactions = allTransactions,
                        paymentNumbers = paymentNumbers,
                        paymentTokens = paymentTokens,
                        subTab = 0,
                        onSubTabChange = {},
                        onApprove = onApproveTransaction,
                        onReject = onRejectTransaction,
                        onSavePaymentNumbers = onSavePaymentNumbers,
                        onAddPaymentToken = onAddPaymentToken,
                        onDeletePaymentToken = onDeletePaymentToken,
                        showSegmentedHeader = false,
                        lockedTypeFilter = TransactionType.WITHDRAW
                    )

                    AdminSection.ALL_TRANSACTIONS -> AdminWalletRequestsTab(
                        transactions = allTransactions,
                        paymentNumbers = paymentNumbers,
                        paymentTokens = paymentTokens,
                        subTab = 0,
                        onSubTabChange = {},
                        onApprove = onApproveTransaction,
                        onReject = onRejectTransaction,
                        onSavePaymentNumbers = onSavePaymentNumbers,
                        onAddPaymentToken = onAddPaymentToken,
                        onDeletePaymentToken = onDeletePaymentToken,
                        showSegmentedHeader = false,
                        lockedTypeFilter = null
                    )

                    AdminSection.AUTO_TRXID -> AdminWalletRequestsTab(
                        transactions = allTransactions,
                        paymentNumbers = paymentNumbers,
                        paymentTokens = paymentTokens,
                        subTab = 1,
                        onSubTabChange = {},
                        onApprove = onApproveTransaction,
                        onReject = onRejectTransaction,
                        onSavePaymentNumbers = onSavePaymentNumbers,
                        onAddPaymentToken = onAddPaymentToken,
                        onDeletePaymentToken = onDeletePaymentToken,
                        showSegmentedHeader = false
                    )

                    AdminSection.PAY_NUMBERS -> AdminWalletRequestsTab(
                        transactions = allTransactions,
                        paymentNumbers = paymentNumbers,
                        paymentTokens = paymentTokens,
                        subTab = 2,
                        onSubTabChange = {},
                        onApprove = onApproveTransaction,
                        onReject = onRejectTransaction,
                        onSavePaymentNumbers = onSavePaymentNumbers,
                        onAddPaymentToken = onAddPaymentToken,
                        onDeletePaymentToken = onDeletePaymentToken,
                        showSegmentedHeader = false
                    )

                    AdminSection.PRO_BADGES -> AdminBadgesSection(
                        users = allUsers,
                        badgeAuditLogs = badgeAuditLogs,
                        isBusy = isBusy,
                        onSetProBadge = onSetProBadge
                    )

                    AdminSection.ANTI_HACK -> AdminUsersTab(
                        users = allUsers,
                        allRegistrations = allRegistrations,
                        subTab = 1,
                        onSubTabChange = { if (it == 0) selectSection(AdminSection.USERS) },
                        onAdjustWallet = onAdjustUserWallet,
                        onSetPlayerBanStatus = onSetPlayerBanStatus,
                        onBanByUserIdInput = onBanByUserIdInput,
                        showSegmentedHeader = false
                    )

                    AdminSection.PROMO_ADS -> AdminControlSettingsTab(
                        promoBanners = promoBanners,
                        appSettings = appSettings,
                        adminConfig = adminConfig,
                        subTab = 0,
                        onSubTabChange = {},
                        onSavePromoBanner = onSavePromoBanner,
                        onTogglePromoBannerActive = onTogglePromoBannerActive,
                        onDeletePromoBanner = onDeletePromoBanner,
                        onSaveAppSettings = onSaveAppSettings,
                        onOpenChangeAdminCredentials = { showAdminCredentialsDialog = true },
                        onExitToPlayerPanel = onExitToPlayerPanel,
                        onSignOut = onSignOut,
                        showSegmentedHeader = false
                    )

                    AdminSection.SUPPORT_LINKS -> AdminControlSettingsTab(
                        promoBanners = promoBanners,
                        appSettings = appSettings,
                        adminConfig = adminConfig,
                        subTab = 1,
                        onSubTabChange = {},
                        onSavePromoBanner = onSavePromoBanner,
                        onTogglePromoBannerActive = onTogglePromoBannerActive,
                        onDeletePromoBanner = onDeletePromoBanner,
                        onSaveAppSettings = onSaveAppSettings,
                        onOpenChangeAdminCredentials = { showAdminCredentialsDialog = true },
                        onExitToPlayerPanel = onExitToPlayerPanel,
                        onSignOut = onSignOut,
                        showSegmentedHeader = false
                    )

                    AdminSection.SECURITY -> AdminControlSettingsTab(
                        promoBanners = promoBanners,
                        appSettings = appSettings,
                        adminConfig = adminConfig,
                        subTab = 2,
                        onSubTabChange = {},
                        onSavePromoBanner = onSavePromoBanner,
                        onTogglePromoBannerActive = onTogglePromoBannerActive,
                        onDeletePromoBanner = onDeletePromoBanner,
                        onSaveAppSettings = onSaveAppSettings,
                        onOpenChangeAdminCredentials = { showAdminCredentialsDialog = true },
                        onExitToPlayerPanel = onExitToPlayerPanel,
                        onSignOut = onSignOut,
                        showSegmentedHeader = false
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        val nextRoomSerial = remember(tournaments) {
            ((tournaments.maxOfOrNull { it.roomSerialNumber } ?: 0).coerceAtLeast(tournaments.size)) + 1
        }
        CreateTournamentDialog(
            nextRoomSerial = nextRoomSerial,
            onDismiss = { showCreateDialog = false },
            onCreate = { title, mode, map, fee, prize, kill, slots, time, rules, startEpochMs ->
                onCreateTournament(title, mode, map, fee, prize, kill, slots, time, rules, startEpochMs)
                showCreateDialog = false
            }
        )
    }

    if (showAdminCredentialsDialog) {
        ChangeAdminCredentialsDialog(
            currentAdminEmail = adminConfig.adminEmail,
            onDismiss = { showAdminCredentialsDialog = false },
            onConfirm = { currPass, newEmail, newPass, onSuccess, onError ->
                onUpdateAdminCredentials(currPass, newEmail, newPass, onSuccess, onError)
            }
        )
    }
}
