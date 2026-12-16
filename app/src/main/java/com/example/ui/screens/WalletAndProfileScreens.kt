package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.PaymentNumbers
import com.example.data.local.PlayerDirectoryEntry
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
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
import com.example.ui.theme.ProBadgeBlack
import com.example.ui.theme.ProBadgeGold
import com.example.ui.theme.ProBadgeGoldBright
import com.example.ui.theme.ProBadgeRed
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FalcoProBadge
import com.example.util.FlcoSoundEffects
import com.example.util.PlayerNameWithProBadge
import com.example.util.PlayerProfileAvatar
import com.example.util.ProfileAvatarCropDialog
import com.example.util.decodeUriToEditableBitmap
import com.example.util.observeTapSound
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    user: UserEntity,
    transactions: List<WalletTransactionEntity>,
    paymentNumbers: PaymentNumbers,
    isBusy: Boolean = false,
    onRequestDeposit: (String, String, String, String) -> Unit,
    onRequestWithdraw: (String, String, String) -> Unit,
    onLookupRecipient: (String, (Result<PlayerDirectoryEntry>) -> Unit) -> Unit = { _, _ -> },
    onSendGift: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onOpenGuide: (Boolean) -> Unit = {},
    onOpenAllStatements: () -> Unit = {}
) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showGiftDialog by remember { mutableStateOf(false) }
    var filterStatus by remember { mutableStateOf("All") }

    val filteredTx = remember(transactions, filterStatus) {
        when (filterStatus) {
            "Pending" -> transactions.filter { it.status == TransactionStatus.PENDING }
            "Approved" -> transactions.filter {
                it.status == TransactionStatus.APPROVED || it.status == TransactionStatus.COMPLETED
            }
            "Rejected" -> transactions.filter { it.status == TransactionStatus.REJECTED }
            else -> transactions
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Balance Hero Card
            Card(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.55f)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(EmberOrangeContainer, SlateSurface, SlateSurfaceElevated)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ARENA WALLET BALANCE",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold
                            )
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = CyberGold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "৳${String.format(Locale.US, "%.2f", user.walletBalance)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricBox(
                                label = "WINNING BALANCE",
                                value = "৳${formatAmount(user.totalWon)}",
                                accent = NeonEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "MATCHES",
                                value = "${user.matchesPlayed}",
                                accent = CyberGold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showDepositDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_add_money_button")
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { showWithdrawDialog = true },
                                border = BorderStroke(1.dp, CyberGold),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("wallet_withdraw_button")
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = CyberGold, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Withdraw", color = CyberGold, maxLines = 1)
                            }
                            Button(
                                onClick = { showGiftDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = InkDark),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(50.dp)
                                    .testTag("wallet_gift_button")
                            ) {
                                Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gift", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WalletGuideRow(
                    title = "কিভাবে টাকা ডিপোজিট করবেন?",
                    onClick = { onOpenGuide(false) }
                )
                WalletGuideRow(
                    title = "কিভাবে বন্ধুকে গিফট পাঠাবেন?",
                    onClick = { onOpenGuide(true) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Transaction History", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                TextButton(
                    onClick = onOpenAllStatements,
                    modifier = Modifier.testTag("wallet_see_all_statements")
                ) {
                    Text("See all...", color = CyberGold, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Pending", "Approved", "Rejected").forEach { label ->
                    FilterChip(
                        selected = filterStatus == label,
                        onClick = { filterStatus = label },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmberOrange,
                            selectedLabelColor = TextPrimary,
                            containerColor = SlateSurface,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        if (filteredTx.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No transactions yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            "Deposits, withdrawals, gifts, match fees, and prizes appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredTx, key = { it.id }) { tx ->
                TransactionRowCard(tx)
            }
        }
    }

    if (showDepositDialog) {
        DepositDialog(
            paymentNumbers = paymentNumbers,
            onDismiss = { showDepositDialog = false },
            onSubmit = { amount, method, sender, trxId ->
                onRequestDeposit(amount, method, sender, trxId)
                showDepositDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            availableBalance = user.walletBalance,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { amount, method, receiver ->
                onRequestWithdraw(amount, method, receiver)
                showWithdrawDialog = false
            }
        )
    }

    if (showGiftDialog) {
        GiftBalanceDialog(
            currentUser = user,
            isBusy = isBusy,
            onLookupRecipient = onLookupRecipient,
            onDismiss = { showGiftDialog = false },
            onSendGift = { recipientId, amountText, note ->
                onSendGift(recipientId, amountText, note) {
                    showGiftDialog = false
                }
            }
        )
    }
}

@Composable
private fun WalletGuideRow(
    title: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = CyberGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = CyberGoldContainer,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.7f))
            ) {
                Text(
                    text = "দেখুন",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyberGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun GiftBalanceDialog(
    currentUser: UserEntity,
    isBusy: Boolean,
    onLookupRecipient: (String, (Result<PlayerDirectoryEntry>) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSendGift: (String, String, String) -> Unit
) {
    var recipientId by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var lookupLoading by remember { mutableStateOf(false) }
    var foundRecipient by remember { mutableStateOf<PlayerDirectoryEntry?>(null) }
    var lookupError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = NeonEmerald)
                Text("Gift Balance to Friend", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Available: ৳${formatAmount(currentUser.walletBalance)} • Minimum Gift ৳10",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberGold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = recipientId,
                        onValueChange = {
                            recipientId = sanitizeDigitsInput(it, 10)
                            foundRecipient = null
                            lookupError = null
                        },
                        label = { Text("Friend User ID (10 digits)") },
                        trailingIcon = {
                            PasteIconButton(onPaste = {
                                recipientId = sanitizeDigitsInput(it, 10)
                                foundRecipient = null
                                lookupError = null
                            })
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.weight(1f).testTag("gift_recipient_input")
                    )
                    Button(
                        onClick = {
                            lookupLoading = true
                            lookupError = null
                            foundRecipient = null
                            onLookupRecipient(recipientId) { res ->
                                lookupLoading = false
                                res.onSuccess { entry ->
                                    if (entry.authUid == currentUser.authUid) {
                                        lookupError = "You cannot gift balance to yourself."
                                    } else {
                                        foundRecipient = entry
                                    }
                                }.onFailure { err ->
                                    lookupError = err.message ?: "Player not found."
                                }
                            }
                        },
                        enabled = !lookupLoading && recipientId.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(52.dp).testTag("gift_lookup_button")
                    ) {
                        if (lookupLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = InkDark, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Search, contentDescription = "Find Friend", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                foundRecipient?.let { rec ->
                    Surface(
                        color = NeonEmeraldContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Friend Verified: ${rec.playerName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = NeonEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "User ID: ${rec.userId} • Ref: ${rec.referralCode}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                lookupError?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Gift Amount (Min ৳10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("gift_amount_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Message / Note (Optional)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSendGift(recipientId, amount, note) },
                enabled = !isBusy && recipientId.isNotBlank() && amount.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = InkDark),
                modifier = Modifier.testTag("gift_submit_button")
            ) {
                Text(if (isBusy) "Sending..." else "Send Gift", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun TransactionRowCard(tx: WalletTransactionEntity) {
    val isCredit = tx.type in listOf(
        TransactionType.DEPOSIT,
        TransactionType.PRIZE,
        TransactionType.REFUND,
        TransactionType.ADMIN_CREDIT,
        TransactionType.GIFT_RECEIVED,
        TransactionType.REFERRAL_BONUS
    )
    val amountColor = if (isCredit) NeonEmerald else EmberOrangeBright
    val prefix = if (isCredit) "+" else "-"
    val dateStr = remember(tx.createdAtMillis) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.createdAtMillis))
    }
    val (statusBg, statusFg) = when (tx.status) {
        TransactionStatus.PENDING -> CyberGoldContainer to CyberGold
        TransactionStatus.REJECTED -> CrimsonContainer to CrimsonAlert
        else -> NeonEmeraldContainer to NeonEmerald
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isCredit) NeonEmeraldContainer else EmberOrangeContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                    contentDescription = null,
                    tint = amountColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${tx.type.replace("_", " ")} • ${tx.method}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = tx.note.ifEmpty { "${tx.accountOrSender} (${tx.referenceCode})" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(text = dateStr, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${prefix}৳${formatAmount(tx.amount)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = amountColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(color = statusBg, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = tx.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DepositDialog(
    paymentNumbers: PaymentNumbers,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val methods = listOf("bKash", "Nagad", "Rocket", "Binance Pay")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var amount by remember { mutableStateOf("") }
    var senderNumber by remember { mutableStateOf("") }
    var trxId by remember { mutableStateOf("") }
    var copiedFeedback by remember { mutableStateOf(false) }

    val receiveNumber = paymentNumbers.forMethod(selectedMethod)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Add Money to Wallet", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Send money to the number below, then submit your TrxID. Matched TrxIDs credit your wallet automatically!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    methods.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = {
                                selectedMethod = method
                                copiedFeedback = false
                            },
                            label = { Text(method) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrange,
                                selectedLabelColor = TextPrimary
                            )
                        )
                    }
                }

                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "SEND MONEY TO (${selectedMethod.uppercase()})",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold
                            )
                            Text(
                                text = receiveNumber.ifBlank { "Not set yet by Admin" },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (receiveNumber.isBlank()) TextMuted else TextPrimary
                            )
                            if (copiedFeedback) {
                                Text("Number copied!", style = MaterialTheme.typography.labelSmall, color = NeonEmerald)
                            }
                        }
                        if (receiveNumber.isNotBlank()) {
                            IconButton(
                                onClick = {
                                    copyText(context, "$selectedMethod Number", receiveNumber)
                                    copiedFeedback = true
                                }
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy payment number",
                                    tint = CyberGold
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Amount (৳)") },
                    trailingIcon = {
                        PasteIconButton(
                            onPaste = { pasted -> amount = pasted.filter { ch -> ch.isDigit() || ch == '.' } },
                            contentDescription = "Paste Amount"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                )
                OutlinedTextField(
                    value = senderNumber,
                    onValueChange = { senderNumber = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Your Sender Number / Wallet ID") },
                    trailingIcon = {
                        PasteIconButton(
                            onPaste = { pasted -> senderNumber = sanitizePhonePaste(pasted) },
                            contentDescription = "Paste Sender Number"
                        )
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_sender_input")
                )
                OutlinedTextField(
                    value = trxId,
                    onValueChange = { trxId = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Transaction ID (TrxID)") },
                    trailingIcon = {
                        PasteIconButton(
                            onPaste = { pasted -> trxId = pasted.replace("\r", "").replace("\n", "").trim().uppercase() },
                            contentDescription = "Paste TrxID"
                        )
                    },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_trx_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount, selectedMethod, senderNumber, trxId) },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("deposit_submit_button")
            ) {
                Text("Submit & Verify")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun WithdrawDialog(
    availableBalance: Double,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    val methods = listOf("bKash", "Nagad", "Rocket")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var amount by remember { mutableStateOf("") }
    var receiverNumber by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Withdraw Winnings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Available: ৳${availableBalance.toInt()} • Minimum ৳20",
                    style = MaterialTheme.typography.labelLarge,
                    color = CyberGold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    methods.forEach { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method },
                            label = { Text(method) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGold,
                                selectedLabelColor = InkDark
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Withdraw Amount (৳)") },
                    trailingIcon = {
                        PasteIconButton(
                            onPaste = { pasted -> amount = pasted.filter { ch -> ch.isDigit() || ch == '.' } },
                            contentDescription = "Paste Withdraw Amount"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                )
                OutlinedTextField(
                    value = receiverNumber,
                    onValueChange = { receiverNumber = it.replace("\r", "").replace("\n", "") },
                    label = { Text("Receiver Account Number") },
                    trailingIcon = {
                        PasteIconButton(
                            onPaste = { pasted -> receiverNumber = sanitizePhonePaste(pasted) },
                            contentDescription = "Paste Receiver Number"
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_number_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount, selectedMethod, receiverNumber) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                modifier = Modifier.testTag("withdraw_submit_button")
            ) {
                Text("Request Withdraw")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun ProfileScreen(
    user: UserEntity,
    notificationsEnabled: Boolean = false,
    canOpenHiddenConsole: Boolean = false,
    isSavingAvatar: Boolean = false,
    onOpenHiddenConsole: () -> Unit = {},
    onConfigureNotifications: () -> Unit = {},
    onUpdateProfile: (String, String) -> Unit,
    onSaveProfileAvatar: (String, () -> Unit) -> Unit = { _, _ -> },
    onRemoveProfileAvatar: (() -> Unit) -> Unit = { _ -> },
    onDownloadRecoveryCard: () -> Unit,
    onNavigateToWallet: () -> Unit = {},
    onOpenAllStatements: () -> Unit = {},
    onOpenReferAndEarn: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
    onOpenTerms: () -> Unit = {},
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val soundEnabled by FlcoSoundEffects.soundEnabled.collectAsStateWithLifecycle()
    var showEditDialog by remember { mutableStateOf(false) }
    var pendingCropBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var secretTapCount by remember { mutableIntStateOf(0) }
    var lastSecretTapMs by remember { mutableLongStateOf(0L) }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            decodeUriToEditableBitmap(context, uri)
                .onSuccess { bmp -> pendingCropBitmap = bmp }
                .onFailure { err ->
                    Toast.makeText(context, err.message ?: "Could not load selected picture.", Toast.LENGTH_SHORT).show()
                }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clickable(enabled = !isSavingAvatar) {
                                avatarPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_avatar_picker_trigger"),
                        contentAlignment = Alignment.Center
                    ) {
                        PlayerProfileAvatar(
                            profileImageBase64 = user.profileImageBase64,
                            fallbackName = user.playerName,
                            size = 94.dp,
                            showProBadge = user.proBadgeEnabled,
                            badgeSize = 28.dp,
                            fallbackDrawableRes = R.drawable.img_player_avatar_1796888545969,
                            borderColor = EmberOrange
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                avatarPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isSavingAvatar,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profile_change_photo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Change profile photo",
                                tint = CyberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (user.profileImageBase64.isBlank()) "Upload Photo" else "Change Photo",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberGold
                            )
                        }

                        if (user.profileImageBase64.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onRemoveProfileAvatar {} },
                                enabled = !isSavingAvatar,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_remove_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Remove profile photo",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Remove",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrimsonAlert
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    PlayerNameWithProBadge(
                        name = user.playerName,
                        proBadgeEnabled = user.proBadgeEnabled,
                        textStyle = MaterialTheme.typography.headlineMedium,
                        textColor = TextPrimary,
                        badgeSize = 24.dp
                    )
                    if (user.proBadgeEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = ProBadgeBlack,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ProBadgeGold.copy(alpha = 0.85f)),
                            modifier = Modifier.testTag("profile_falco_pro_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FalcoProBadge(size = 18.dp)
                                Text(
                                    text = "FALCO PRO MEMBER",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ProBadgeGoldBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "FF UID: ${user.ffUid}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    if (user.email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = user.email, style = MaterialTheme.typography.labelMedium, color = CyberGold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fixed Uneditable User ID Box (copyable number only)
                    Surface(
                        color = CyberGoldContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "PERMANENT USER ID (#${user.sequenceNumber})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberGold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = user.userId,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    letterSpacing = 2.sp,
                                    color = TextPrimary
                                )
                            }
                            IconButton(onClick = { copyText(context, "User ID", user.userId) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy User ID", tint = CyberGold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Wallet Hero shortcut bar inside Profile
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateToWallet)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("WALLET BALANCE • WINNING ৳${formatAmount(user.totalWon)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                Text(
                                    text = "৳${formatAmount(user.walletBalance)}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    color = NeonEmerald
                                )
                            }
                            Surface(
                                color = EmberOrange,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "+ ADD",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricBox("MATCHES", "${user.matchesPlayed}", EmberOrangeBright, Modifier.weight(1f))
                        MetricBox("REFERRALS", "${user.referralCount}", CyanTactical, Modifier.weight(1f))
                        MetricBox("WINNINGS", "৳${formatAmount(user.totalWon)}", CyberGold, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    ProfileHubMenuRow(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "My Wallet",
                        subtitle = "Balance ৳${formatAmount(user.walletBalance)} • Deposit, Withdraw & Gift",
                        accent = NeonEmerald,
                        onClick = onNavigateToWallet
                    )
                    HorizontalDivider(color = SlateOutline.copy(alpha = 0.5f))
                    ProfileHubMenuRow(
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        title = "All Statements",
                        subtitle = "Full searchable transaction ledger",
                        accent = CyanTactical,
                        onClick = onOpenAllStatements
                    )
                    HorizontalDivider(color = SlateOutline.copy(alpha = 0.5f))
                    ProfileHubMenuRow(
                        icon = Icons.Default.CardGiftcard,
                        title = "Refer & Earn",
                        subtitle = "1% lifetime bonus • Earned ৳${formatAmount(user.referralEarnings)}",
                        badge = "NEW",
                        accent = CyberGold,
                        onClick = onOpenReferAndEarn
                    )
                    HorizontalDivider(color = SlateOutline.copy(alpha = 0.5f))
                    ProfileHubMenuRow(
                        icon = Icons.Default.Leaderboard,
                        title = "Leaderboard",
                        subtitle = "Monthly & Lifetime Top 50 players",
                        badge = "NEW",
                        accent = EmberOrangeBright,
                        onClick = onOpenLeaderboard
                    )
                    HorizontalDivider(color = SlateOutline.copy(alpha = 0.5f))
                    ProfileHubMenuRow(
                        icon = Icons.Default.Description,
                        title = "Terms & Conditions",
                        subtitle = "Fair-play rules & wallet policies (EN / বাংলা)",
                        accent = TextSecondary,
                        onClick = onOpenTerms
                    )
                    HorizontalDivider(color = SlateOutline.copy(alpha = 0.5f))
                    ProfileHubMenuRow(
                        icon = Icons.Default.SupportAgent,
                        title = "Customer Support",
                        subtitle = "Telegram, WhatsApp & Helpline support",
                        accent = CyanTactical,
                        onClick = onOpenSupport
                    )
                    HorizontalDivider(color = SlateOutline.copy(alpha = 0.5f))
                    val myRefCode = user.referralCode.ifBlank { "FLCO" }
                    ProfileHubMenuRow(
                        icon = Icons.Default.Share,
                        title = "Share App",
                        subtitle = "Invite friends with code $myRefCode",
                        accent = CyberGold,
                        onClick = {
                            shareText(
                                context,
                                "Play Free Fire tournaments on FLCO Tournament! Use my Referral Code $myRefCode to join Solo, Duo & Squad cash matches."
                            )
                        }
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (notificationsEnabled) NeonEmerald.copy(alpha = 0.5f) else EmberOrange.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                        contentDescription = null,
                        tint = if (notificationsEnabled) NeonEmerald else EmberOrangeBright,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (notificationsEnabled) "Notifications Enabled" else "Notifications Off",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (notificationsEnabled) {
                                "Room IDs, match alerts & payout updates are active."
                            } else {
                                "Turn on to receive Room ID & wallet alerts."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = onConfigureNotifications,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (notificationsEnabled) SlateSurfaceElevated else EmberOrange,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("profile_notifications_button")
                    ) {
                        Text(if (notificationsEnabled) "Settings" else "Allow")
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (soundEnabled) CyberGold.copy(alpha = 0.55f) else SlateOutline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { FlcoSoundEffects.setSoundEnabled(context, !soundEnabled) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = stringResource(
                            if (soundEnabled) R.string.sound_effects_on else R.string.sound_effects_off
                        ),
                        tint = if (soundEnabled) CyberGold else TextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                if (soundEnabled) R.string.sound_effects_on else R.string.sound_effects_off
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(
                                if (soundEnabled) R.string.sound_effects_desc_on else R.string.sound_effects_desc_off
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { checked ->
                            FlcoSoundEffects.setSoundEnabled(context, checked)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = InkDark,
                            checkedTrackColor = CyberGold,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = SlateSurfaceElevated,
                            uncheckedBorderColor = SlateOutline
                        ),
                        modifier = Modifier.testTag("profile_sound_toggle")
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Account Actions", style = MaterialTheme.typography.titleLarge, color = TextPrimary)

                    Button(
                        onClick = onDownloadRecoveryCard,
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("profile_download_card_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download Player ID Card Image")
                    }

                    OutlinedButton(
                        onClick = { showEditDialog = true },
                        border = BorderStroke(1.dp, SlateOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit IGN & Free Fire UID", color = TextPrimary)
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAlert)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out of Google", color = CrimsonAlert)
                    }
                }
            }
        }

        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (canOpenHiddenConsole) {
                            val now = System.currentTimeMillis()
                            secretTapCount = if (now - lastSecretTapMs <= 2500L) secretTapCount + 1 else 1
                            lastSecretTapMs = now
                            if (secretTapCount >= 5) {
                                secretTapCount = 0
                                onOpenHiddenConsole()
                            }
                        }
                    }
                    .padding(vertical = 4.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_falco_app_logo),
                    contentDescription = "FLCO App Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                )
                Text(
                    text = "FLCO Tournament • Version ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }

    if (showEditDialog) {
        var newName by remember { mutableStateOf(user.playerName) }
        var newUid by remember { mutableStateOf(user.ffUid) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            modifier = Modifier.observeTapSound(),
            containerColor = SlateSurface,
            title = { Text("Edit Player Details", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Fixed User ID (${user.userId}) is permanent and cannot be modified.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CyberGold
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it.replace("\r", "").replace("\n", "") },
                        label = { Text("In-Game Name") },
                        trailingIcon = {
                            PasteIconButton(onPaste = { pasted -> newName = pasted.replace("\r", "").replace("\n", "").trim() })
                        },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newUid,
                        onValueChange = { newUid = sanitizeDigitsInput(it, 15) },
                        label = { Text("Free Fire UID") },
                        trailingIcon = {
                            PasteIconButton(onPaste = { pasted -> newUid = sanitizeDigitsInput(pasted, 15) })
                        },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(newName, newUid)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    val cropBmp = pendingCropBitmap
    if (cropBmp != null) {
        ProfileAvatarCropDialog(
            sourceBitmap = cropBmp,
            hasExistingAvatar = user.profileImageBase64.isNotBlank(),
            isSaving = isSavingAvatar,
            onDismiss = {
                pendingCropBitmap?.recycle()
                pendingCropBitmap = null
            },
            onRemoveExisting = {
                onRemoveProfileAvatar {
                    pendingCropBitmap?.recycle()
                    pendingCropBitmap = null
                }
            },
            onConfirmCroppedBase64 = { base64 ->
                onSaveProfileAvatar(base64) {
                    pendingCropBitmap?.recycle()
                    pendingCropBitmap = null
                }
            }
        )
    }
}

@Composable
private fun ProfileHubMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                if (badge != null) {
                    Surface(color = CyberGoldContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CyberGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMuted
        )
    }
}
