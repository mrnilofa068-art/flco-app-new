package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AdminConfig
import com.example.data.local.AppSettings
import com.example.data.local.PaymentNumbers
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.observeTapSound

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
    onCreateTournament: (String, String, String, String, String, String, String, String, String, Long) -> Unit,
    onUpdateRoomAndStatus: (String, String, String, String, String?, Long?) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onApproveTransaction: (String) -> Unit,
    onRejectTransaction: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String) -> Unit,
    onSaveAppSettings: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onAddPaymentToken: (String, String, String, String) -> Unit,
    onDeletePaymentToken: (VerifiedPaymentTokenEntity) -> Unit,
    onAdjustUserWallet: (String, String, String, Boolean, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit,
    onBanByUserIdInput: (String, Boolean, String) -> Unit,
    onUpdateAdminCredentials: (String, String, String, () -> Unit, (String) -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showAdminCredentialsDialog by remember { mutableStateOf(false) }

    val pendingCount = remember(allTransactions) {
        allTransactions.count { it.status == TransactionStatus.PENDING }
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
                            Text("FLCO Command Center", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("Control Hub • Live Sync", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showAdminCredentialsDialog = true }) {
                        Icon(Icons.Default.Password, contentDescription = "Operator Email & Key", tint = CyberGold)
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("admin_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Lock & Sign Out", tint = CrimsonAlert)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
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
                    icon = { Icon(Icons.Default.EmojiEvents, contentDescription = "Matches") },
                    label = { Text("Matches") },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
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
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Requests")
                        }
                    },
                    label = { Text("Requests") },
                    colors = adminNavItemColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.People, contentDescription = "Users") },
                    label = { Text("Users (${allUsers.size})") },
                    colors = adminNavItemColors()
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
                0 -> AdminTournamentsTab(
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allTransactions = allTransactions,
                    allUsers = allUsers,
                    pendingRequestsCount = pendingCount,
                    onUpdateRoomAndStatus = onUpdateRoomAndStatus,
                    onDeleteTournament = onDeleteTournament,
                    onAwardPrize = onAwardPrize,
                    onAdjustWallet = onAdjustUserWallet,
                    onSetPlayerBanStatus = onSetPlayerBanStatus
                )
                1 -> AdminWalletRequestsTab(
                    transactions = allTransactions,
                    paymentNumbers = paymentNumbers,
                    paymentTokens = paymentTokens,
                    appSettings = appSettings,
                    onApprove = onApproveTransaction,
                    onReject = onRejectTransaction,
                    onSavePaymentNumbers = onSavePaymentNumbers,
                    onSaveAppSettings = onSaveAppSettings,
                    onAddPaymentToken = onAddPaymentToken,
                    onDeletePaymentToken = onDeletePaymentToken
                )
                else -> AdminUsersTab(
                    users = allUsers,
                    tournaments = tournaments,
                    allRegistrations = allRegistrations,
                    allTransactions = allTransactions,
                    adminConfig = adminConfig,
                    onAdjustWallet = onAdjustUserWallet,
                    onAwardPrize = onAwardPrize,
                    onSetPlayerBanStatus = onSetPlayerBanStatus,
                    onBanByUserIdInput = onBanByUserIdInput,
                    onOpenChangeAdminCredentials = { showAdminCredentialsDialog = true },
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

@Composable
private fun AdminTournamentsTab(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allTransactions: List<WalletTransactionEntity>,
    allUsers: List<UserEntity>,
    pendingRequestsCount: Int,
    onUpdateRoomAndStatus: (String, String, String, String, String?, Long?) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onAdjustWallet: (String, String, String, Boolean, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit
) {
    var roomTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var playersTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var awardRegTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var walletTarget by remember { mutableStateOf<UserEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricBox("USERS", "${allUsers.size}", CyanTactical, Modifier.weight(1f))
                MetricBox("MATCHES", "${tournaments.size}", CyberGold, Modifier.weight(1f))
                MetricBox("PENDING", "$pendingRequestsCount", CrimsonAlert, Modifier.weight(1f))
            }
        }

        item {
            RoomSerialWinnerLookupCard(
                tournaments = tournaments,
                allRegistrations = allRegistrations,
                allTransactions = allTransactions,
                allUsers = allUsers,
                onAwardPrizeRequest = { awardRegTarget = it },
                onPayAppIdRequest = { walletTarget = it }
            )
        }

        items(tournaments, key = { it.id }) { tournament ->
            val joined = allRegistrations.filter { it.tournamentId == tournament.id }
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = CyberGoldContainer,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = if (tournament.roomSerialNumber > 0) {
                                        "ROOM SERIAL #${tournament.roomSerialNumber}"
                                    } else {
                                        "ROOM (NO SERIAL)"
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tournament.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(
                                "${tournament.mode} • ${tournament.mapName} • ${tournament.matchTimeText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        StatusBadge(status = tournament.status)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricBox("FEE", "৳${tournament.entryFee.toInt()}", EmberOrangeBright, Modifier.weight(1f))
                        MetricBox("PRIZE", "৳${tournament.prizePool.toInt()}", CyberGold, Modifier.weight(1f))
                        MetricBox("SLOTS", "${joined.size}/${tournament.maxSlots}", NeonEmerald, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (tournament.roomId.isBlank()) "Room: Not set yet"
                        else "Room ID: ${tournament.roomId}  |  Pass: ${tournament.roomPassword}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tournament.roomId.isBlank()) TextMuted else CyberGold
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { roomTarget = tournament },
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Room / Status")
                        }
                        OutlinedButton(
                            onClick = { playersTarget = tournament },
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Players (${joined.size})", color = CyberGold)
                        }
                        IconButton(onClick = { onDeleteTournament(tournament) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    roomTarget?.let { tournament ->
        EditRoomStatusDialog(
            tournament = tournament,
            onDismiss = { roomTarget = null },
            onSave = { roomId, roomPass, status, newTimeText, newStartMs ->
                onUpdateRoomAndStatus(tournament.id, roomId, roomPass, status, newTimeText, newStartMs)
                roomTarget = null
            }
        )
    }

    playersTarget?.let { tournament ->
        val regs = allRegistrations.filter { it.tournamentId == tournament.id }
        TournamentPlayersDialog(
            tournament = tournament,
            registrations = regs,
            transactions = allTransactions,
            users = allUsers,
            onDismiss = { playersTarget = null },
            onAwardPrize = onAwardPrize,
            onSetPlayerBanStatus = onSetPlayerBanStatus
        )
    }

    awardRegTarget?.let { reg ->
        AwardParticipantPrizeDialog(
            registration = reg,
            onDismiss = { awardRegTarget = null },
            onConfirm = { kills, prize ->
                onAwardPrize(reg.id, kills, prize)
                awardRegTarget = null
            }
        )
    }

    walletTarget?.let { user ->
        AdminAdjustWalletDialog(
            user = user,
            onDismiss = { walletTarget = null },
            onApply = { amount, isCredit, note ->
                onAdjustWallet(user.authUid, user.userId, amount, isCredit, note)
                walletTarget = null
            }
        )
    }
}

@Composable
private fun AdminWalletRequestsTab(
    transactions: List<WalletTransactionEntity>,
    paymentNumbers: PaymentNumbers,
    paymentTokens: List<VerifiedPaymentTokenEntity>,
    appSettings: AppSettings,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String) -> Unit,
    onSaveAppSettings: (String, String, String, String, String) -> Unit,
    onAddPaymentToken: (String, String, String, String) -> Unit,
    onDeletePaymentToken: (VerifiedPaymentTokenEntity) -> Unit
) {
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Queue, 1 = Auto-TrxID Setup
    val requests = remember(transactions) {
        transactions.filter { it.type == TransactionType.DEPOSIT || it.type == TransactionType.WITHDRAW }
    }
    val pendingQueueCount = remember(requests) {
        requests.count { it.status == TransactionStatus.PENDING }
    }
    val readyTokensCount = remember(paymentTokens) {
        paymentTokens.count { !it.isClaimed }
    }

    var bkashNum by remember(paymentNumbers.bkash) { mutableStateOf(paymentNumbers.bkash) }
    var nagadNum by remember(paymentNumbers.nagad) { mutableStateOf(paymentNumbers.nagad) }
    var rocketNum by remember(paymentNumbers.rocket) { mutableStateOf(paymentNumbers.rocket) }
    var binanceId by remember(paymentNumbers.binancePay) { mutableStateOf(paymentNumbers.binancePay) }

    var supportTelegram by remember(appSettings.supportTelegram) { mutableStateOf(appSettings.supportTelegram) }
    var supportWhatsapp by remember(appSettings.supportWhatsapp) { mutableStateOf(appSettings.supportWhatsapp) }
    var supportPhone by remember(appSettings.supportPhone) { mutableStateOf(appSettings.supportPhone) }
    var depositVideoUrl by remember(appSettings.depositVideoUrl) { mutableStateOf(appSettings.depositVideoUrl) }
    var giftVideoUrl by remember(appSettings.giftVideoUrl) { mutableStateOf(appSettings.giftVideoUrl) }

    val context = LocalContext.current
    val methods = listOf("bKash", "Nagad", "Rocket", "Binance Pay")
    var smsText by remember { mutableStateOf("") }
    var tokenMethod by remember { mutableStateOf("bKash") }
    var tokenAmount by remember { mutableStateOf("") }
    var tokenTrxId by remember { mutableStateOf("") }
    var tokenSender by remember { mutableStateOf("") }
    var parseNotice by remember { mutableStateOf<String?>(null) }

    fun applyParsedSms(raw: String) {
        smsText = raw
        val parsed = FlcoRepository.parsePaymentSms(raw, tokenMethod)
        tokenMethod = parsed.method
        if (parsed.amountText.isNotEmpty()) tokenAmount = parsed.amountText
        if (parsed.trxId.isNotEmpty()) tokenTrxId = parsed.trxId
        if (parsed.senderHint.isNotEmpty()) tokenSender = parsed.senderHint
        parseNotice = if (parsed.trxId.isNotEmpty() || parsed.amountText.isNotEmpty()) {
            "Extracted ${parsed.method}: ৳${parsed.amountText.ifEmpty { "?" }} | TrxID: ${parsed.trxId.ifEmpty { "?" }}"
        } else {
            "Could not auto-detect TrxID or amount from text. Please fill fields below."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    label = { Text("Queue ($pendingQueueCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmberOrange,
                        selectedLabelColor = TextPrimary,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    )
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    label = { Text("Auto-TrxID Setup ($readyTokensCount)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGold,
                        selectedLabelColor = InkDark,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        if (subTab == 1) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Receive Payment Numbers", style = MaterialTheme.typography.titleLarge, color = CyberGold)
                        Text(
                            "Players see these numbers in Add Money so they know where to send money.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = bkashNum,
                            onValueChange = { bkashNum = it.replace("\r", "").replace("\n", "") },
                            label = { Text("bKash Personal / Agent Number") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { bkashNum = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = nagadNum,
                            onValueChange = { nagadNum = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Nagad Number (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { nagadNum = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = rocketNum,
                            onValueChange = { rocketNum = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Rocket Number (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { rocketNum = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = binanceId,
                            onValueChange = { binanceId = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Binance Pay ID (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { binanceId = it.replace("\r", "").replace("\n", "").trim() })
                            },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onSavePaymentNumbers(bkashNum, nagadNum, rocketNum, binanceId) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Save Payment Numbers")
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Support & Video Guide Links", style = MaterialTheme.typography.titleLarge, color = CyanTactical)
                        Text(
                            "Players see these links in Customer Support and the Bengali Tutorial Guides.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = supportTelegram,
                            onValueChange = { supportTelegram = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Telegram Support Link / @Username") },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = supportWhatsapp,
                            onValueChange = { supportWhatsapp = it.replace("\r", "").replace("\n", "") },
                            label = { Text("WhatsApp Support Number or URL") },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = supportPhone,
                            onValueChange = { supportPhone = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Helpline Phone Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = depositVideoUrl,
                            onValueChange = { depositVideoUrl = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Deposit Guide Video URL (YouTube)") },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = giftVideoUrl,
                            onValueChange = { giftVideoUrl = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Gift Guide Video URL (YouTube)") },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSaveAppSettings(
                                    supportTelegram,
                                    supportWhatsapp,
                                    supportPhone,
                                    depositVideoUrl,
                                    giftVideoUrl
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanTactical, contentColor = InkDark),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Save Support & Guide Settings", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Add Received TrxID (Auto-Credit)", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Paste your bKash/Nagad SMS or enter the TrxID & amount manually. When a player submits this TrxID, their wallet credits automatically!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = smsText,
                            onValueChange = {
                                smsText = it
                                parseNotice = null
                            },
                            label = { Text("Paste Received Payment SMS (Optional)") },
                            trailingIcon = {
                                PasteIconButton(
                                    onPaste = { pasted -> applyParsedSms(pasted) },
                                    contentDescription = "Paste Payment SMS"
                                )
                            },
                            minLines = 2,
                            maxLines = 4,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val clip = readClipboardText(context)
                                    if (clip != null) {
                                        applyParsedSms(clip)
                                    } else {
                                        Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.8f)),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Default.ContentPaste, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Paste SMS", color = CyberGold)
                            }
                            OutlinedButton(
                                onClick = { applyParsedSms(smsText) },
                                border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Text("Extract TrxID", color = CyanTactical)
                            }
                        }

                        parseNotice?.let { msg ->
                            Text(msg, style = MaterialTheme.typography.labelMedium, color = CyberGold)
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            methods.forEach { method ->
                                FilterChip(
                                    selected = tokenMethod == method,
                                    onClick = { tokenMethod = method },
                                    label = { Text(method) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmberOrange,
                                        selectedLabelColor = TextPrimary
                                    )
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = tokenAmount,
                                onValueChange = { tokenAmount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Amount (৳)") },
                                trailingIcon = {
                                    PasteIconButton(onPaste = { tokenAmount = it.filter { ch -> ch.isDigit() || ch == '.' } })
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = flcoFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tokenTrxId,
                                onValueChange = { tokenTrxId = it.replace("\r", "").replace("\n", "") },
                                label = { Text("TrxID") },
                                trailingIcon = {
                                    PasteIconButton(onPaste = { tokenTrxId = it.replace("\r", "").replace("\n", "").trim().uppercase() })
                                },
                                singleLine = true,
                                colors = flcoFieldColors(),
                                modifier = Modifier.weight(1.4f)
                            )
                        }

                        OutlinedTextField(
                            value = tokenSender,
                            onValueChange = { tokenSender = it.replace("\r", "").replace("\n", "") },
                            label = { Text("Sender Number (Optional)") },
                            trailingIcon = {
                                PasteIconButton(onPaste = { tokenSender = sanitizePhonePaste(it) })
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                onAddPaymentToken(tokenMethod, tokenTrxId, tokenAmount, tokenSender)
                                smsText = ""
                                tokenAmount = ""
                                tokenTrxId = ""
                                tokenSender = ""
                                parseNotice = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save TrxID for Auto-Credit")
                        }
                    }
                }
            }

            item {
                Text(
                    "Recorded TrxID Tokens (${paymentTokens.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            if (paymentTokens.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = "No TrxID Tokens Saved",
                        subtitle = "Add a received bKash/Nagad TrxID above for automatic wallet verification."
                    )
                }
            } else {
                items(paymentTokens, key = { it.id }) { token ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (token.isClaimed) NeonEmerald.copy(alpha = 0.5f) else CyberGold.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${token.method} • ৳${token.amount.toInt()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (token.isClaimed) NeonEmerald else CyberGold
                                )
                                Text(
                                    text = "TrxID: ${token.trxId}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (token.isClaimed) {
                                        "CLAIMED by User ${token.claimedByUserId ?: "-"}"
                                    } else {
                                        "READY • Waiting for player to submit"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (token.isClaimed) NeonEmerald else TextSecondary
                                )
                            }
                            if (!token.isClaimed) {
                                IconButton(onClick = { onDeletePaymentToken(token) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete token", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text("Deposit & Withdraw Queue", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "Matched TrxIDs auto-approve instantly. Unmatched requests appear here for manual review.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            if (requests.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = "No Wallet Requests",
                        subtitle = "User deposit and withdrawal submissions will appear here."
                    )
                }
            } else {
                items(requests, key = { it.id }) { tx ->
                    val isPending = tx.status == TransactionStatus.PENDING
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, if (isPending) CyberGold.copy(alpha = 0.6f) else SlateOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${tx.type} • ৳${tx.amount.toInt()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (tx.type == TransactionType.DEPOSIT) NeonEmerald else CyberGold
                                )
                                Surface(
                                    color = when (tx.status) {
                                        TransactionStatus.PENDING -> CyberGoldContainer
                                        TransactionStatus.REJECTED -> CrimsonContainer
                                        else -> NeonEmeraldContainer
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = tx.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when (tx.status) {
                                            TransactionStatus.PENDING -> CyberGold
                                            TransactionStatus.REJECTED -> CrimsonAlert
                                            else -> NeonEmerald
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "User ID: ${tx.userId}  |  Method: ${tx.method}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Number: ${tx.accountOrSender}  |  Ref/TrxID: ${tx.referenceCode}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            if (isPending) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onApprove(tx.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonEmerald,
                                            contentColor = InkDark
                                        ),
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Approve")
                                    }
                                    OutlinedButton(
                                        onClick = { onReject(tx.id) },
                                        border = BorderStroke(1.dp, CrimsonAlert),
                                        modifier = Modifier.weight(1f).height(46.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = CrimsonAlert)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Reject", color = CrimsonAlert)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomSerialWinnerLookupCard(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allTransactions: List<WalletTransactionEntity>,
    allUsers: List<UserEntity>,
    onAwardPrizeRequest: (RegistrationEntity) -> Unit,
    onPayAppIdRequest: (UserEntity) -> Unit
) {
    var roomSerialInput by remember { mutableStateOf("") }
    var selectedLegacyRoomId by remember { mutableStateOf<String?>(null) }
    var ffUidQuery by remember { mutableStateOf("") }

    val usersByAuthUid = remember(allUsers) { allUsers.associateBy { it.authUid } }
    val tournamentsById = remember(tournaments) { tournaments.associateBy { it.id } }

    val matchedRoom = remember(tournaments, roomSerialInput, selectedLegacyRoomId) {
        when {
            roomSerialInput.isNotBlank() -> FlcoRepository.findTournamentByRoomSerial(tournaments, roomSerialInput)
            selectedLegacyRoomId != null -> tournaments.firstOrNull { it.id == selectedLegacyRoomId }
            else -> null
        }
    }

    val roomRegs = remember(matchedRoom, allRegistrations) {
        if (matchedRoom == null) emptyList()
        else allRegistrations.filter { it.tournamentId == matchedRoom.id }.sortedBy { it.slotNumber }
    }

    val cleanFfQuery = remember(ffUidQuery) { ffUidQuery.trim() }

    val scopedRegistrations = remember(matchedRoom, roomSerialInput, roomRegs, allRegistrations) {
        when {
            matchedRoom != null -> roomRegs
            roomSerialInput.isNotBlank() -> emptyList()
            else -> allRegistrations
        }
    }

    val matchedRegs = remember(cleanFfQuery, scopedRegistrations) {
        if (cleanFfQuery.isEmpty()) {
            if (matchedRoom != null) scopedRegistrations.take(6) else emptyList()
        } else {
            scopedRegistrations.filter { FlcoRepository.registrationMatchesQuery(it, cleanFfQuery) }
        }
    }

    val fallbackUsers = remember(cleanFfQuery, matchedRoom, roomSerialInput, allUsers, matchedRegs) {
        if (cleanFfQuery.isEmpty() || matchedRoom != null || roomSerialInput.isNotBlank()) emptyList()
        else {
            val matchedRegAuthUids = matchedRegs.map { it.authUid }.toSet()
            val qLower = cleanFfQuery.lowercase()
            val normId = FlcoRepository.normalizeUserIdInput(cleanFfQuery)
            allUsers.filter { u ->
                u.authUid !in matchedRegAuthUids && (
                    (normId != null && u.userId == normId) ||
                        u.ffUid.lowercase().contains(qLower) ||
                        u.playerName.lowercase().contains(qLower)
                    )
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.75f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = CyberGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Room Serial -> FF UID Winner Lookup", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                    Text(
                        text = "1) Enter Room Serial #  2) Enter Winner FF UID -> see Squad, App User ID & Entry Fee paid.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            OutlinedTextField(
                value = roomSerialInput,
                onValueChange = { incoming ->
                    roomSerialInput = incoming.filter { it.isDigit() || it == '#' }.take(8)
                    selectedLegacyRoomId = null
                },
                label = { Text("Step 1: Room Serial Number (e.g. 1, 2, 3)") },
                leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = CyberGold) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PasteIconButton(onPaste = { pasted ->
                            roomSerialInput = pasted.filter { it.isDigit() }.take(8)
                            selectedLegacyRoomId = null
                        })
                        if (roomSerialInput.isNotEmpty() || selectedLegacyRoomId != null) {
                            IconButton(onClick = {
                                roomSerialInput = ""
                                selectedLegacyRoomId = null
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear room serial", tint = TextSecondary)
                            }
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("admin_room_serial_lookup_input")
            )

            if (tournaments.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tournaments.take(10).forEach { tour ->
                        val isSelected = matchedRoom?.id == tour.id
                        val chipLabel = if (tour.roomSerialNumber > 0) {
                            "#${tour.roomSerialNumber} ${tour.title.take(16)}"
                        } else {
                            tour.title.take(18)
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    roomSerialInput = ""
                                    selectedLegacyRoomId = null
                                } else if (tour.roomSerialNumber > 0) {
                                    roomSerialInput = tour.roomSerialNumber.toString()
                                    selectedLegacyRoomId = null
                                } else {
                                    roomSerialInput = ""
                                    selectedLegacyRoomId = tour.id
                                }
                            },
                            label = { Text(chipLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGold,
                                selectedLabelColor = InkDark,
                                containerColor = SlateSurfaceElevated,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            if (roomSerialInput.isNotBlank() && matchedRoom == null) {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CrimsonAlert),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No Room found with Serial #${roomSerialInput.removePrefix("#")}.",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrimsonAlert,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else if (matchedRoom != null) {
                Surface(
                    color = NeonEmeraldContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = (if (matchedRoom.roomSerialNumber > 0) "Room #${matchedRoom.roomSerialNumber}: " else "Room: ") +
                                matchedRoom.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NeonEmerald
                        )
                        Text(
                            text = "${matchedRoom.mode} • Entry ৳${matchedRoom.entryFee.toInt()} • ${roomRegs.size}/${matchedRoom.maxSlots} Squads Joined",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = ffUidQuery,
                onValueChange = { ffUidQuery = it.replace("\r", "").replace("\n", "") },
                label = {
                    Text(
                        if (matchedRoom != null && matchedRoom.roomSerialNumber > 0) {
                            "Step 2: Winner Free Fire UID (Room #${matchedRoom.roomSerialNumber})"
                        } else {
                            "Step 2: Winner Free Fire UID or FF Name"
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberGold) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PasteIconButton(onPaste = {
                            ffUidQuery = it.replace("\r", "").replace("\n", "").trim()
                        })
                        if (ffUidQuery.isNotEmpty()) {
                            IconButton(onClick = { ffUidQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear FF UID", tint = TextSecondary)
                            }
                        }
                    }
                },
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("admin_winner_ffuid_search_input")
            )

            if (cleanFfQuery.isNotEmpty() || matchedRoom != null) {
                if (matchedRegs.isEmpty() && fallbackUsers.isEmpty()) {
                    Text(
                        text = when {
                            matchedRoom != null && roomRegs.isEmpty() ->
                                "No squads have joined ${matchedRoom.title} yet."
                            matchedRoom != null && cleanFfQuery.isNotEmpty() ->
                                "No player with FF UID \"$cleanFfQuery\" joined Room #${matchedRoom.roomSerialNumber}."
                            cleanFfQuery.isNotEmpty() ->
                                "No player or squad found for \"$cleanFfQuery\"."
                            else -> ""
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrimsonAlert
                    )
                } else {
                    if (matchedRoom != null && cleanFfQuery.isEmpty() && roomRegs.size > 6) {
                        Text(
                            text = "Showing first 6 of ${roomRegs.size} squads. Enter Winner FF UID above to filter.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberGold
                        )
                    }

                    matchedRegs.forEach { reg ->
                        val tour = tournamentsById[reg.tournamentId]
                        val leaderAccount = usersByAuthUid[reg.authUid]
                        val entryTx = FlcoRepository.findEntryTransactionForRegistration(reg, allTransactions)
                        val paidAmount = when {
                            reg.entryFeePaid > 0.0 -> reg.entryFeePaid
                            entryTx != null -> entryTx.amount
                            tour != null -> FlcoRepository.calculateEntryFee(tour.mode, tour.entryFee, reg.teamSize)
                            else -> 0.0
                        }
                        val roster = reg.rosterMembers()
                        val squadLabel = if (reg.teamSize > 1) "Squad #${reg.slotNumber}" else "Slot #${reg.slotNumber}"
                        val roomLabel = if (tour != null && tour.roomSerialNumber > 0) {
                            "Room #${tour.roomSerialNumber}"
                        } else {
                            tour?.title ?: "Match"
                        }

                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = CyberGoldContainer,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = roomLabel,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyberGold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = squadLabel,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CyberGold
                                        )
                                    }
                                    Text(
                                        text = "${tour?.mode ?: "-"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanTactical
                                    )
                                }

                                Surface(
                                    color = NeonEmeraldContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "App ID (Money Paid From): ${reg.userId}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonEmerald
                                        )
                                        Text(
                                            text = "Entry Paid: ৳${paidAmount.toInt()} • ${entryTx?.method ?: "Arena Wallet"}" +
                                                (entryTx?.referenceCode?.let { " • $it" } ?: ""),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                        if (leaderAccount != null) {
                                            Text(
                                                text = "Account: ${leaderAccount.playerName} • Current Wallet: ৳${leaderAccount.walletBalance.toInt()}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanTactical
                                            )
                                        }
                                    }
                                }

                                roster.forEach { member ->
                                    val isHit = cleanFfQuery.isNotEmpty() && (
                                        member.ffUid.contains(cleanFfQuery, ignoreCase = true) ||
                                            member.name.contains(cleanFfQuery, ignoreCase = true)
                                        )
                                    Text(
                                        text = "${member.number}. ${member.name} (FF: ${member.ffUid})" +
                                            if (isHit) "  [MATCH]" else "",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isHit) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isHit) CyberGold else TextSecondary
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onAwardPrizeRequest(reg) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = InkDark),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(44.dp)
                                    ) {
                                        Text("Award Prize")
                                    }
                                    if (leaderAccount != null) {
                                        OutlinedButton(
                                            onClick = { onPayAppIdRequest(leaderAccount) },
                                            border = BorderStroke(1.dp, CyberGold),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(44.dp)
                                        ) {
                                            Text("Pay App ID", color = CyberGold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    fallbackUsers.forEach { matchedUser ->
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "App ID: ${matchedUser.userId}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonEmerald
                                    )
                                    Text(
                                        text = "${matchedUser.playerName} • Profile FF: ${matchedUser.ffUid}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Wallet: ৳${matchedUser.walletBalance.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGold
                                    )
                                }
                                Button(
                                    onClick = { onPayAppIdRequest(matchedUser) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = InkDark),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Pay App ID")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserEntity>,
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allTransactions: List<WalletTransactionEntity>,
    adminConfig: AdminConfig,
    onAdjustWallet: (String, String, String, Boolean, String) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit,
    onBanByUserIdInput: (String, Boolean, String) -> Unit,
    onOpenChangeAdminCredentials: () -> Unit,
    onSignOut: () -> Unit
) {
    var walletTarget by remember { mutableStateOf<UserEntity?>(null) }
    var banTarget by remember { mutableStateOf<UserEntity?>(null) }
    var awardRegTarget by remember { mutableStateOf<RegistrationEntity?>(null) }

    var quickBanTargetInput by remember { mutableStateOf("") }
    var quickBanReason by remember { mutableStateOf("Using Hack / Fair Play Violation") }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableIntStateOf(0) } // 0 = All, 1 = Active, 2 = Banned

    val quickReasonPresets = remember {
        listOf("Using Hack", "Auto Headshot", "Teaming / Emulator", "Scam / Fake TrxID")
    }

    val matchedQuickTarget = remember(quickBanTargetInput, users) {
        val raw = quickBanTargetInput.trim()
        if (raw.isEmpty()) null
        else {
            val normalizedId = FlcoRepository.normalizeUserIdInput(raw)
            users.firstOrNull { u ->
                (normalizedId != null && u.userId == normalizedId) ||
                    u.ffUid.equals(raw, ignoreCase = true)
            }
        }
    }

    val bannedCount = remember(users) { users.count { it.banned } }
    val activeCount = users.size - bannedCount

    val filteredUsers = remember(users, allRegistrations, searchQuery, statusFilter) {
        val q = searchQuery.trim().lowercase()
        val matchingRegAuthUids = if (q.isEmpty()) emptySet() else {
            allRegistrations
                .filter { FlcoRepository.registrationMatchesQuery(it, q) }
                .map { it.authUid }
                .toSet()
        }
        users.filter { user ->
            val matchesFilter = when (statusFilter) {
                1 -> !user.banned
                2 -> user.banned
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                user.userId.lowercase().contains(q) ||
                user.playerName.lowercase().contains(q) ||
                user.ffUid.lowercase().contains(q) ||
                user.email.lowercase().contains(q) ||
                user.authUid in matchingRegAuthUids
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Security", style = MaterialTheme.typography.titleMedium, color = CyberGold)
                            Text(
                                text = "Email: ${adminConfig.adminEmail}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Change your admin Google email or password anytime.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onOpenChangeAdminCredentials,
                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("open_change_admin_pass_button")
                        ) {
                            Icon(Icons.Default.Password, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Change Email / Pass")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out", color = CrimsonAlert)
                        }
                    }
                }
            }
        }

        item {
            RoomSerialWinnerLookupCard(
                tournaments = tournaments,
                allRegistrations = allRegistrations,
                allTransactions = allTransactions,
                allUsers = users,
                onAwardPrizeRequest = { awardRegTarget = it },
                onPayAppIdRequest = { walletTarget = it }
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Anti-Hack Ban by User ID", style = MaterialTheme.typography.titleMedium, color = CrimsonAlert)
                            Text(
                                text = "Enter any 10-digit User ID (e.g. 0000000012 or 12) or FF UID to ban cheaters immediately.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = quickBanTargetInput,
                        onValueChange = { quickBanTargetInput = it.replace("\r", "").replace("\n", "") },
                        label = { Text("Player User ID or Free Fire UID") },
                        trailingIcon = {
                            PasteIconButton(onPaste = {
                                quickBanTargetInput = it.replace("\r", "").replace("\n", "").trim()
                            })
                        },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_quick_ban_userid_input")
                    )

                    matchedQuickTarget?.let { target ->
                        Surface(
                            color = if (target.banned) CrimsonContainer else SlateSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (target.banned) CrimsonAlert else CyanTactical.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${target.playerName} • ID: ${target.userId} (FF: ${target.ffUid})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (target.banned) "BANNED" else "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (target.banned) CrimsonAlert else NeonEmerald
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickReasonPresets.forEach { preset ->
                            FilterChip(
                                selected = quickBanReason == preset,
                                onClick = { quickBanReason = preset },
                                label = { Text(preset) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonAlert,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SlateSurfaceElevated,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = quickBanReason,
                        onValueChange = { quickBanReason = it.take(200) },
                        label = { Text("Ban Reason") },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_quick_ban_reason_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onBanByUserIdInput(quickBanTargetInput, true, quickBanReason)
                                quickBanTargetInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(46.dp)
                                .testTag("admin_quick_ban_button")
                        ) {
                            Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ban User ID")
                        }
                        OutlinedButton(
                            onClick = {
                                onBanByUserIdInput(quickBanTargetInput, false, "")
                                quickBanTargetInput = ""
                            },
                            border = BorderStroke(1.dp, NeonEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("admin_quick_unban_button")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Unban", color = NeonEmerald)
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Registered Player Accounts", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    "Global sequential User IDs: 0000000001, 0000000002 ... 0000000100+",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search User ID, Name, FF UID, or Email") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_users_search_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == 0,
                        onClick = { statusFilter = 0 },
                        label = { Text("All (${users.size})") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                    )
                    FilterChip(
                        selected = statusFilter == 1,
                        onClick = { statusFilter = 1 },
                        label = { Text("Active ($activeCount)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonEmerald, selectedLabelColor = InkDark)
                    )
                    FilterChip(
                        selected = statusFilter == 2,
                        onClick = { statusFilter = 2 },
                        label = { Text("Banned ($bannedCount)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonAlert, selectedLabelColor = TextPrimary)
                    )
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = if (users.isEmpty()) "No Players Registered Yet" else "No Matching Players",
                    subtitle = if (users.isEmpty()) {
                        "Player #1 via Google Sign-In receives global User ID 0000000001."
                    } else {
                        "Try clearing your search or switching the Active / Banned filter."
                    }
                )
            }
        } else {
            items(filteredUsers, key = { it.authUid.ifBlank { it.userId } }) { user ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        1.dp,
                        if (user.banned) CrimsonAlert.copy(alpha = 0.75f) else SlateOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "#${user.sequenceNumber} • ${user.userId}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberGold
                                    )
                                    Surface(
                                        color = if (user.banned) CrimsonContainer else NeonEmeraldContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (user.banned) "BANNED" else "ACTIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (user.banned) CrimsonAlert else NeonEmerald,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${user.playerName} (FF UID: ${user.ffUid})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                if (user.email.isNotBlank()) {
                                    Text(
                                        text = user.email,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                                if (user.banned) {
                                    Text(
                                        text = "Reason: ${user.banReason.ifBlank { "Fair play violation" }}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CrimsonAlert
                                    )
                                }
                            }
                            Text(
                                text = "৳${user.walletBalance.toInt()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { walletTarget = user },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Wallet")
                            }
                            if (user.banned) {
                                Button(
                                    onClick = { onSetPlayerBanStatus(user.authUid, user.userId, false, "") },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = InkDark),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Unban")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { banTarget = user },
                                    border = BorderStroke(1.dp, CrimsonAlert),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(44.dp)
                                ) {
                                    Icon(Icons.Default.Block, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ban ID", color = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    walletTarget?.let { user ->
        AdminAdjustWalletDialog(
            user = user,
            onDismiss = { walletTarget = null },
            onApply = { amount, isCredit, note ->
                onAdjustWallet(user.authUid, user.userId, amount, isCredit, note)
                walletTarget = null
            }
        )
    }

    banTarget?.let { user ->
        BanPlayerConfirmDialog(
            userId = user.userId,
            playerName = user.playerName,
            ffUid = user.ffUid,
            onDismiss = { banTarget = null },
            onConfirmBan = { reason ->
                onSetPlayerBanStatus(user.authUid, user.userId, true, reason)
                banTarget = null
            }
        )
    }

    awardRegTarget?.let { reg ->
        AwardParticipantPrizeDialog(
            registration = reg,
            onDismiss = { awardRegTarget = null },
            onConfirm = { kills, prize ->
                onAwardPrize(reg.id, kills, prize)
                awardRegTarget = null
            }
        )
    }
}

@Composable
private fun AdminAdjustWalletDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onApply: (String, Boolean, String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var isCredit by remember { mutableStateOf(true) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Wallet: ${user.userId}", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Player: ${user.playerName} • Current: ৳${user.walletBalance.toInt()}", color = CyberGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isCredit,
                        onClick = { isCredit = true },
                        label = { Text("+ Credit") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonEmerald,
                            selectedLabelColor = InkDark
                        )
                    )
                    FilterChip(
                        selected = !isCredit,
                        onClick = { isCredit = false },
                        label = { Text("- Deduct") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonAlert,
                            selectedLabelColor = TextPrimary
                        )
                    )
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Reason / Note") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(amount, isCredit, note) },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun BanPlayerConfirmDialog(
    userId: String,
    playerName: String,
    ffUid: String,
    onDismiss: () -> Unit,
    onConfirmBan: (String) -> Unit
) {
    var reason by remember { mutableStateOf("Using Hack / Fair Play Violation") }
    val presets = listOf("Using Hack", "Auto Headshot", "Teaming / Emulator", "Scam / Fake TrxID")

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Ban User ID $userId", color = CrimsonAlert) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Player: $playerName (FF UID: $ffUid)\nThis player will be locked out of matches & wallet immediately.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { item ->
                        FilterChip(
                            selected = reason == item,
                            onClick = { reason = item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonAlert,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(200) },
                    label = { Text("Ban Reason") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmBan(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = TextPrimary)
            ) {
                Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Confirm Ban")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun CreateTournamentDialog(
    nextRoomSerial: Int,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String, String, String, String, Long) -> Unit
) {
    val initialStartMs = remember { System.currentTimeMillis() + 30L * 60_000L }
    var title by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("BR Solo") }
    var mapName by remember { mutableStateOf("Bermuda") }
    var entryFee by remember { mutableStateOf("30") }
    var prizePool by remember { mutableStateOf("1000") }
    var perKill by remember { mutableStateOf("15") }
    var maxSlots by remember { mutableStateOf("48") }
    var targetStartEpochMs by remember { mutableLongStateOf(initialStartMs) }
    var matchTime by remember { mutableStateOf(FlcoRepository.formatScheduleText(initialStartMs)) }
    var rules by remember { mutableStateOf("") }
    var nowTickMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowTickMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    fun applyTargetOffset(minutesFromNow: Long) {
        val nextMs = System.currentTimeMillis() + minutesFromNow * 60_000L
        targetStartEpochMs = nextMs
        matchTime = FlcoRepository.formatScheduleText(nextMs)
    }

    fun nudgeTarget(deltaMinutes: Long) {
        val base = maxOf(targetStartEpochMs, System.currentTimeMillis())
        val nextMs = (base + deltaMinutes * 60_000L).coerceAtLeast(System.currentTimeMillis() + 60_000L)
        targetStartEpochMs = nextMs
        matchTime = FlcoRepository.formatScheduleText(nextMs)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Create Tournament", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = CyberGoldContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Auto Room Serial Number: #$nextRoomSerial",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tournament Title") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "BR Solo",
                        "BR Duo",
                        "BR Squad",
                        "Pro League",
                        "Survival",
                        "CS 4v4",
                        "Clash Squad",
                        "Lone Wolf",
                        "One Tap Only",
                        "CS Headshot",
                        "Lose 2 Win",
                        "Free Match"
                    ).forEach { item ->
                        FilterChip(
                            selected = mode == item,
                            onClick = { mode = item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                        )
                    }
                }
                val lockedSize = FlcoRepository.requiredTeamSizeForMode(mode)
                Text(
                    text = when (lockedSize) {
                        4 -> "Team Lock: Strictly 4 Players per Squad (All 4 FF Names & UIDs required)"
                        2 -> "Team Lock: Strictly 2 Players per Duo (Both FF Names & UIDs required)"
                        else -> "Team Lock: Strictly 1 Player per Slot (FF Name & UID required)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberGold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Bermuda", "Purgatory", "Kalahari", "Nexterra").forEach { item ->
                        FilterChip(
                            selected = mapName == item,
                            onClick = { mapName = item },
                            label = { Text(item) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberGold, selectedLabelColor = InkDark)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = entryFee,
                        onValueChange = { entryFee = it },
                        label = { Text("Entry ৳") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = prizePool,
                        onValueChange = { prizePool = it },
                        label = { Text("Prize ৳") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = perKill,
                        onValueChange = { perKill = it },
                        label = { Text("Per Kill ৳") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxSlots,
                        onValueChange = { maxSlots = it },
                        label = { Text("Max Slots") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live Match Start Timer Picker
                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live Match Countdown Timer",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonEmerald
                            )
                        }
                        val previewRem = (targetStartEpochMs - nowTickMs).coerceAtLeast(0L)
                        val previewParts = FlcoRepository.formatCountdownParts(previewRem)
                        Text(
                            text = if (targetStartEpochMs > 0L && previewRem > 0L) {
                                "Starts in: ${previewParts.firstValue} : ${previewParts.secondValue} : ${previewParts.thirdValue}"
                            } else {
                                "Custom text schedule (countdown resolved if time is valid)"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGold
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "+15m" to 15L,
                                "+30m" to 30L,
                                "+45m" to 45L,
                                "+1h" to 60L,
                                "+2h" to 120L,
                                "+3h" to 180L,
                                "+1d" to 1440L
                            ).forEach { (label, mins) ->
                                FilterChip(
                                    selected = false,
                                    onClick = { applyTargetOffset(mins) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = SlateSurface,
                                        labelColor = CyanTactical
                                    )
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("-5m" to -5L, "+5m" to 5L, "-1h" to -60L, "+1h" to 60L).forEach { (label, delta) ->
                                OutlinedButton(
                                    onClick = { nudgeTarget(delta) },
                                    border = BorderStroke(1.dp, SlateOutline),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = matchTime,
                    onValueChange = { input ->
                        matchTime = input
                        val parsed = FlcoRepository.resolveMatchStartEpochMs(0L, input, System.currentTimeMillis())
                        if (parsed > 0L) {
                            targetStartEpochMs = parsed
                        }
                    },
                    label = { Text("Schedule (e.g. 13 Dec 2026, 03:00 PM)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rules,
                    onValueChange = { rules = it },
                    label = { Text("Rules (Optional)") },
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val resolvedStart = FlcoRepository.resolveMatchStartEpochMs(
                        matchStartEpochMs = targetStartEpochMs,
                        matchTimeText = matchTime,
                        anchorEpochMs = System.currentTimeMillis()
                    )
                    onCreate(title, mode, mapName, entryFee, prizePool, perKill, maxSlots, matchTime, rules, resolvedStart)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun EditRoomStatusDialog(
    tournament: TournamentEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String?, Long?) -> Unit
) {
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPass by remember { mutableStateOf(tournament.roomPassword) }
    var status by remember { mutableStateOf(tournament.status) }
    var scheduleText by remember { mutableStateOf(tournament.matchTimeText) }
    var updatedStartMs by remember { mutableLongStateOf(tournament.matchStartEpochMs) }

    fun postponeBy(minutes: Long) {
        val base = maxOf(updatedStartMs, System.currentTimeMillis())
        val nextMs = base + minutes * 60_000L
        updatedStartMs = nextMs
        scheduleText = FlcoRepository.formatScheduleText(nextMs)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Update Room & Status", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Room ID") },
                    trailingIcon = {
                        PasteIconButton(onPaste = { roomId = it.replace("\r", "").replace("\n", "").trim() })
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomPass,
                    onValueChange = { roomPass = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Room Password") },
                    trailingIcon = {
                        PasteIconButton(onPaste = { roomPass = it.replace("\r", "").replace("\n", "").trim() })
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        TournamentStatus.UPCOMING,
                        TournamentStatus.LIVE,
                        TournamentStatus.COMPLETED
                    ).forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                        )
                    }
                }
                OutlinedTextField(
                    value = scheduleText,
                    onValueChange = { input ->
                        scheduleText = input
                        val parsed = FlcoRepository.resolveMatchStartEpochMs(0L, input, System.currentTimeMillis())
                        if (parsed > 0L) updatedStartMs = parsed
                    },
                    label = { Text("Schedule Time") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("+5m" to 5L, "+15m" to 15L, "+30m" to 30L).forEach { (label, mins) ->
                        OutlinedButton(
                            onClick = { postponeBy(mins) },
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = CyberGold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val timeChanged = scheduleText != tournament.matchTimeText || updatedStartMs != tournament.matchStartEpochMs
                    onSave(
                        roomId,
                        roomPass,
                        status,
                        if (timeChanged) scheduleText else null,
                        if (timeChanged) updatedStartMs else null
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun TournamentPlayersDialog(
    tournament: TournamentEntity,
    registrations: List<RegistrationEntity>,
    transactions: List<WalletTransactionEntity>,
    users: List<UserEntity>,
    onDismiss: () -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit
) {
    var awardTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var banRegTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var ffSearchQuery by remember { mutableStateOf("") }
    val usersByAuthUid = remember(users) { users.associateBy { it.authUid } }
    val filteredRegs = remember(registrations, ffSearchQuery) {
        registrations
            .filter { FlcoRepository.registrationMatchesQuery(it, ffSearchQuery) }
            .sortedBy { it.slotNumber }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Text(
                text = (if (tournament.roomSerialNumber > 0) "Room #${tournament.roomSerialNumber} • " else "") +
                    "Roster & Payout (${registrations.size})",
                color = TextPrimary
            )
        },
        text = {
            if (registrations.isEmpty()) {
                Text("No players have joined ${tournament.title} yet.", color = TextSecondary)
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = ffSearchQuery,
                        onValueChange = { ffSearchQuery = it },
                        label = { Text("Search FF UID, Name, or App ID") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberGold) },
                        trailingIcon = {
                            PasteIconButton(onPaste = { ffSearchQuery = it.replace("\r", "").replace("\n", "").trim() })
                        },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_tournament_players_search")
                    )

                    if (filteredRegs.isEmpty()) {
                        Text("No squad matches \"$ffSearchQuery\".", color = CrimsonAlert)
                    } else {
                        filteredRegs.forEach { reg ->
                            val isBanned = usersByAuthUid[reg.authUid]?.banned == true
                            val entryTx = FlcoRepository.findEntryTransactionForRegistration(reg, transactions)
                            val paidAmount = when {
                                reg.entryFeePaid > 0.0 -> reg.entryFeePaid
                                entryTx != null -> entryTx.amount
                                else -> FlcoRepository.calculateEntryFee(tournament.mode, tournament.entryFee, reg.teamSize)
                            }
                            val roster = reg.rosterMembers()
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isBanned) CrimsonAlert.copy(alpha = 0.7f) else SlateOutline)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Slot #${reg.slotNumber} • ${reg.inGameName}" +
                                                    if (reg.teamSize > 1) " (${reg.teamSize}P)" else "",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary
                                            )
                                            if (isBanned) {
                                                Surface(color = CrimsonContainer, shape = RoundedCornerShape(4.dp)) {
                                                    Text(
                                                        text = "BANNED",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CrimsonAlert,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "App ID: ${reg.userId} • Paid: ৳${paidAmount.toInt()}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyberGold
                                        )
                                        roster.forEach { member ->
                                            val isHit = ffSearchQuery.isNotBlank() && (
                                                member.ffUid.contains(ffSearchQuery.trim(), ignoreCase = true) ||
                                                    member.name.contains(ffSearchQuery.trim(), ignoreCase = true)
                                                )
                                            Text(
                                                text = "${member.number}. ${member.name} (FF: ${member.ffUid})",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isHit) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isHit) CyberGold else CyanTactical
                                            )
                                        }
                                        Text(
                                            text = "Kills: ${reg.killsAwarded} • Won: ৳${reg.prizeWon.toInt()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonEmerald
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                if (isBanned) {
                                                    onSetPlayerBanStatus(reg.authUid, reg.userId, false, "")
                                                } else {
                                                    banRegTarget = reg
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isBanned) Icons.Default.CheckCircle else Icons.Default.Block,
                                                contentDescription = if (isBanned) "Unban Player" else "Ban Player",
                                                tint = if (isBanned) NeonEmerald else CrimsonAlert
                                            )
                                        }
                                        Button(
                                            onClick = { awardTarget = reg },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Award")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)) {
                Text("Done")
            }
        }
    )

    banRegTarget?.let { reg ->
        BanPlayerConfirmDialog(
            userId = reg.userId,
            playerName = reg.inGameName,
            ffUid = reg.ffUid,
            onDismiss = { banRegTarget = null },
            onConfirmBan = { reason ->
                onSetPlayerBanStatus(reg.authUid, reg.userId, true, reason)
                banRegTarget = null
            }
        )
    }

    awardTarget?.let { reg ->
        AwardParticipantPrizeDialog(
            registration = reg,
            onDismiss = { awardTarget = null },
            onConfirm = { kills, prize ->
                onAwardPrize(reg.id, kills, prize)
                awardTarget = null
            }
        )
    }
}

@Composable
private fun AwardParticipantPrizeDialog(
    registration: RegistrationEntity,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var kills by remember { mutableStateOf("0") }
    var prize by remember { mutableStateOf("0") }
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Award ${registration.inGameName}", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "App User ID: ${registration.userId} (Slot #${registration.slotNumber})",
                    fontFamily = JetBrainsMonoFontFamily,
                    color = CyberGold
                )
                registration.rosterMembers().forEach { member ->
                    Text(
                        text = "${member.number}. ${member.name} (FF: ${member.ffUid})",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanTactical
                    )
                }
                OutlinedTextField(
                    value = kills,
                    onValueChange = { kills = it },
                    label = { Text("Kills") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = prize,
                    onValueChange = { prize = it },
                    label = { Text("Total Prize Amount (৳)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(kills, prize) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = InkDark)
            ) {
                Text("Credit Wallet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun ChangeAdminCredentialsDialog(
    currentAdminEmail: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, () -> Unit, (String) -> Unit) -> Unit
) {
    var adminEmail by remember(currentAdminEmail) { mutableStateOf(currentAdminEmail) }
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Update Admin Email & Password", color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Change the authorized Admin Gmail and/or Admin Password. Leave New Password blank to keep your existing password.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = adminEmail,
                    onValueChange = {
                        adminEmail = it.replace("\r", "").replace("\n", "").trim().take(120)
                        dialogError = null
                    },
                    label = { Text("Admin Google Email", maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = CyberGold) },
                    trailingIcon = {
                        PasteIconButton(onPaste = {
                            adminEmail = it.replace("\r", "").replace("\n", "").trim().take(120)
                            dialogError = null
                        })
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_email_input")
                )
                OutlinedTextField(
                    value = currentPass,
                    onValueChange = {
                        currentPass = it.replace("\r", "").replace("\n", "").take(24)
                        dialogError = null
                    },
                    label = { Text("Current Admin Password", maxLines = 1) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PasteIconButton(onPaste = {
                                currentPass = it.replace("\r", "").replace("\n", "").trim().take(24)
                                dialogError = null
                            })
                            IconButton(onClick = { showPass = !showPass }) {
                                Icon(
                                    imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_current_pass_input")
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = {
                        newPass = it.replace("\r", "").replace("\n", "").take(24)
                        dialogError = null
                    },
                    label = { Text("New Password (Optional, 6–24)", maxLines = 1) },
                    trailingIcon = {
                        PasteIconButton(onPaste = {
                            newPass = it.replace("\r", "").replace("\n", "").trim().take(24)
                            dialogError = null
                        })
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_new_pass_input")
                )
                if (newPass.isNotEmpty()) {
                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = {
                            confirmPass = it.replace("\r", "").replace("\n", "").take(24)
                            dialogError = null
                        },
                        label = { Text("Confirm New Password", maxLines = 1) },
                        trailingIcon = {
                            PasteIconButton(onPaste = {
                                confirmPass = it.replace("\r", "").replace("\n", "").trim().take(24)
                                dialogError = null
                            })
                        },
                        visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_confirm_new_pass_input")
                    )
                }

                dialogError?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanCurr = currentPass.trim()
                    val cleanEmail = adminEmail.trim().lowercase()
                    val cleanNew = newPass.trim()
                    val cleanConfirm = confirmPass.trim()
                    when {
                        cleanEmail.length !in 5..120 || !Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""").matches(cleanEmail) ->
                            dialogError = "Enter a valid Admin Google Email."
                        cleanCurr.isEmpty() -> dialogError = "Enter your current admin password."
                        cleanNew.isNotEmpty() && cleanNew.length !in 6..24 ->
                            dialogError = "New password must be 6–24 characters."
                        cleanNew.isNotEmpty() && cleanNew != cleanConfirm ->
                            dialogError = "New passwords do not match."
                        else -> onConfirm(
                            cleanCurr,
                            cleanEmail,
                            cleanNew,
                            { onDismiss() },
                            { errMsg -> dialogError = errMsg }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("admin_change_pass_save_button")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
