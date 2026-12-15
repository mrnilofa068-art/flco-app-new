package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.observeTapSound
import kotlinx.coroutines.delay

@Composable
internal fun AdminAdjustWalletDialog(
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
internal fun BanPlayerConfirmDialog(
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
internal fun CreateTournamentDialog(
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
internal fun EditRoomStatusDialog(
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
internal fun TournamentPlayersDialog(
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
internal fun AwardParticipantPrizeDialog(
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
internal fun ChangeAdminCredentialsDialog(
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
