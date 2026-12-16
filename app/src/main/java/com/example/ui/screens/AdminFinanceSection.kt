package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.PaymentNumbers
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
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
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminWalletRequestsTab(
    transactions: List<WalletTransactionEntity>,
    paymentNumbers: PaymentNumbers,
    paymentTokens: List<VerifiedPaymentTokenEntity>,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    onSavePaymentNumbers: (String, String, String, String) -> Unit,
    onAddPaymentToken: (String, String, String, String) -> Unit,
    onDeletePaymentToken: (VerifiedPaymentTokenEntity) -> Unit,
    showSegmentedHeader: Boolean = true,
    lockedTypeFilter: String? = null
) {
    var queueFilter by rememberSaveable(lockedTypeFilter) {
        mutableIntStateOf(if (lockedTypeFilter == null) 1 else 0)
    } // 0=Pending, 1=All, 2=Deposits, 3=Withdraws

    val requests = remember(transactions, lockedTypeFilter) {
        transactions.filter { tx ->
            when (lockedTypeFilter) {
                TransactionType.DEPOSIT -> tx.type == TransactionType.DEPOSIT
                TransactionType.WITHDRAW -> tx.type == TransactionType.WITHDRAW
                else -> tx.type == TransactionType.DEPOSIT || tx.type == TransactionType.WITHDRAW
            }
        }
    }
    val pendingQueueCount = remember(requests) {
        requests.count { it.status == TransactionStatus.PENDING }
    }
    val readyTokensCount = remember(paymentTokens) {
        paymentTokens.count { !it.isClaimed }
    }

    val filteredRequests = remember(requests, queueFilter, lockedTypeFilter) {
        if (lockedTypeFilter != null) {
            if (queueFilter == 0) requests.filter { it.status == TransactionStatus.PENDING }
            else requests
        } else {
            when (queueFilter) {
                0 -> requests.filter { it.status == TransactionStatus.PENDING }
                2 -> requests.filter { it.type == TransactionType.DEPOSIT }
                3 -> requests.filter { it.type == TransactionType.WITHDRAW }
                else -> requests
            }
        }
    }

    var bkashNum by remember(paymentNumbers.bkash) { mutableStateOf(paymentNumbers.bkash) }
    var nagadNum by remember(paymentNumbers.nagad) { mutableStateOf(paymentNumbers.nagad) }
    var rocketNum by remember(paymentNumbers.rocket) { mutableStateOf(paymentNumbers.rocket) }
    var binanceId by remember(paymentNumbers.binancePay) { mutableStateOf(paymentNumbers.binancePay) }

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
        if (showSegmentedHeader) {
            item {
                AdminSegmentedBar(
                    items = listOf(
                        AdminSegmentItem("Queue", pendingQueueCount, EmberOrangeBright),
                        AdminSegmentItem("Auto-TrxID", readyTokensCount, CyanTactical),
                        AdminSegmentItem("Numbers", null, CyberGold)
                    ),
                    selectedIndex = subTab,
                    onSelect = onSubTabChange
                )
            }
        }

        when (subTab) {
            1 -> {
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
                                "Paste your bKash/Nagad SMS or enter the TrxID & amount manually. When a player submits this TrxID, their wallet credits automatically.",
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
            }

            2 -> {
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
                                Text("Save Payment Numbers", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    val queueTitle = when (lockedTypeFilter) {
                        TransactionType.DEPOSIT -> "Deposit Requests Queue"
                        TransactionType.WITHDRAW -> "Withdrawal Requests Queue"
                        else -> "All Wallet Transactions"
                    }
                    val queueSubtitle = when (lockedTypeFilter) {
                        TransactionType.DEPOSIT -> "Matched TrxIDs auto-credit instantly. Review remaining player bKash/Nagad/Rocket deposits here."
                        TransactionType.WITHDRAW -> "Approve or reject player cash-out withdrawal requests with payout details."
                        else -> "Complete history and live queue of all player deposits and withdrawals."
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(queueTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            queueSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = queueFilter == 0,
                                onClick = { queueFilter = 0 },
                                label = { Text("Pending ($pendingQueueCount)") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonAlert, selectedLabelColor = TextPrimary)
                            )
                            FilterChip(
                                selected = queueFilter == 1,
                                onClick = { queueFilter = 1 },
                                label = {
                                    Text(
                                        when (lockedTypeFilter) {
                                            TransactionType.DEPOSIT -> "All Deposits (${requests.size})"
                                            TransactionType.WITHDRAW -> "All Withdrawals (${requests.size})"
                                            else -> "All (${requests.size})"
                                        }
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                            )
                            if (lockedTypeFilter == null) {
                                FilterChip(
                                    selected = queueFilter == 2,
                                    onClick = { queueFilter = 2 },
                                    label = { Text("Deposits") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonEmerald, selectedLabelColor = InkDark)
                                )
                                FilterChip(
                                    selected = queueFilter == 3,
                                    onClick = { queueFilter = 3 },
                                    label = { Text("Withdraws") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberGold, selectedLabelColor = InkDark)
                                )
                            }
                        }
                    }
                }

                if (filteredRequests.isEmpty()) {
                    item {
                        EmptyArenaCard(
                            title = if (queueFilter == 0) {
                                when (lockedTypeFilter) {
                                    TransactionType.DEPOSIT -> "No Pending Deposits"
                                    TransactionType.WITHDRAW -> "No Pending Withdrawals"
                                    else -> "No Pending Requests"
                                }
                            } else {
                                "No Transactions Found"
                            },
                            subtitle = if (queueFilter == 0) {
                                "All pending submissions in this section have been reviewed."
                            } else {
                                "Player wallet submissions will appear here automatically."
                            }
                        )
                    }
                } else {
                    items(filteredRequests, key = { it.id }) { tx ->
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
}
