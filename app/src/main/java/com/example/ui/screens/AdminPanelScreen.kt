package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.local.PaymentNumbers
import com.example.data.local.PromoBannerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TransactionStatus
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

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
    onCreateTournament: (String, String, String, String, String, String, String, String, String, Long) -> Unit,
    onUpdateRoomAndStatus: (String, String, String, String, String?, Long?) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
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
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=Hub, 1=Matches, 2=Finance, 3=Players, 4=Control
    var matchesSubTab by rememberSaveable { mutableIntStateOf(0) }
    var financeSubTab by rememberSaveable { mutableIntStateOf(0) }
    var playersSubTab by rememberSaveable { mutableIntStateOf(0) }
    var controlSubTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    var showCreateDialog by remember { mutableStateOf(false) }
    var showAdminCredentialsDialog by remember { mutableStateOf(false) }

    val pendingCount = remember(allTransactions) {
        allTransactions.count { it.status == TransactionStatus.PENDING }
    }
    val activeAdsCount = remember(promoBanners) {
        promoBanners.count { it.active }
    }

    fun navigateTo(tab: Int, subTab: Int) {
        selectedTab = tab
        when (tab) {
            1 -> matchesSubTab = subTab
            2 -> financeSubTab = subTab
            3 -> playersSubTab = subTab
            4 -> controlSubTab = subTab
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateSurface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_falco_app_logo),
                            contentDescription = "FLCO App Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "FLCO Command Center",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when (selectedTab) {
                                    1 -> "Matches & Winner Lookup"
                                    2 -> "Wallet Queue, TrxID & Numbers"
                                    3 -> "Player Accounts & Anti-Hack"
                                    4 -> "Promo Ads, Support & Security"
                                    else -> "Executive Overview • Live Sync"
                                },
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
            if (selectedTab == 1 && matchesSubTab == 0) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = EmberOrange,
                    contentColor = TextPrimary,
                    modifier = Modifier.testTag("admin_create_tournament_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Tournament")
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = SlateSurface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Hub") },
                    label = { Text("Hub", maxLines = 1) },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Matches") },
                    label = { Text("Matches", maxLines = 1) },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (pendingCount > 0) {
                                    Badge(containerColor = CrimsonAlert, contentColor = TextPrimary) {
                                        Text("$pendingCount")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Finance")
                        }
                    },
                    label = { Text("Finance", maxLines = 1) },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Players") },
                    label = { Text("Players", maxLines = 1) },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (activeAdsCount > 0) {
                                    Badge(containerColor = CyberGold, contentColor = InkDark) {
                                        Text("$activeAdsCount")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = "Control")
                        }
                    },
                    label = { Text("Control", maxLines = 1) },
                    colors = adminNavItemColors(),
                    modifier = Modifier.testTag("admin_nav_ads")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> AdminOverviewTab(
                    tournaments = tournaments,
                    allUsers = allUsers,
                    allTransactions = allTransactions,
                    paymentTokens = paymentTokens,
                    promoBanners = promoBanners,
                    adminConfig = adminConfig,
                    pendingRequestsCount = pendingCount,
                    onCreateMatchClick = { showCreateDialog = true },
                    onNavigate = { tab, sub -> navigateTo(tab, sub) }
                )
                1 -> AdminTournamentsTab(
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allTransactions = allTransactions,
                    allUsers = allUsers,
                    subTab = matchesSubTab,
                    onSubTabChange = { matchesSubTab = it },
                    onUpdateRoomAndStatus = onUpdateRoomAndStatus,
                    onDeleteTournament = onDeleteTournament,
                    onAwardPrize = onAwardPrize,
                    onAdjustWallet = onAdjustUserWallet,
                    onSetPlayerBanStatus = onSetPlayerBanStatus
                )
                2 -> AdminWalletRequestsTab(
                    transactions = allTransactions,
                    paymentNumbers = paymentNumbers,
                    paymentTokens = paymentTokens,
                    subTab = financeSubTab,
                    onSubTabChange = { financeSubTab = it },
                    onApprove = onApproveTransaction,
                    onReject = onRejectTransaction,
                    onSavePaymentNumbers = onSavePaymentNumbers,
                    onAddPaymentToken = onAddPaymentToken,
                    onDeletePaymentToken = onDeletePaymentToken
                )
                3 -> AdminUsersTab(
                    users = allUsers,
                    allRegistrations = allRegistrations,
                    subTab = playersSubTab,
                    onSubTabChange = { playersSubTab = it },
                    onAdjustWallet = onAdjustUserWallet,
                    onSetPlayerBanStatus = onSetPlayerBanStatus,
                    onBanByUserIdInput = onBanByUserIdInput
                )
                else -> AdminControlSettingsTab(
                    promoBanners = promoBanners,
                    appSettings = appSettings,
                    adminConfig = adminConfig,
                    subTab = controlSubTab,
                    onSubTabChange = { controlSubTab = it },
                    onSavePromoBanner = onSavePromoBanner,
                    onTogglePromoBannerActive = onTogglePromoBannerActive,
                    onDeletePromoBanner = onDeletePromoBanner,
                    onSaveAppSettings = onSaveAppSettings,
                    onOpenChangeAdminCredentials = { showAdminCredentialsDialog = true },
                    onExitToPlayerPanel = onExitToPlayerPanel,
                    onSignOut = onSignOut
                )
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

@Composable
private fun adminNavItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = EmberOrangeBright,
    selectedTextColor = EmberOrangeBright,
    indicatorColor = EmberOrangeContainer,
    unselectedIconColor = TextSecondary,
    unselectedTextColor = TextSecondary
)
