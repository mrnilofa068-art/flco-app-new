package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LiveTv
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.BroadcastStatus
import com.example.data.local.PlayerPublicAppearance
import com.example.data.local.RegistrationEntity
import com.example.data.local.TeamApprovalStatus
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.repository.FlcoRepository
import com.example.ui.theme.BroadcastLiveRed
import com.example.ui.theme.BroadcastReadyCyan
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ProBadgeBlack
import com.example.ui.theme.ProBadgeGold
import com.example.ui.theme.ProBadgeGoldBright
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TeamApprovedGreen
import com.example.ui.theme.TeamPendingAmber
import com.example.ui.theme.TeamRejectedRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.PlayerNameWithProBadge
import com.example.util.PlayerProfileAvatar
import com.example.util.TeamCrestEmblem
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
                        "Pro Legend",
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
    onSave: (String, String, String, String?, Long?, Double?, String?, String?) -> Unit
) {
    val canEditFee = remember(tournament) { FlcoRepository.canEditJoiningFee(tournament) }
    var roomId by remember { mutableStateOf(tournament.roomId) }
    var roomPass by remember { mutableStateOf(tournament.roomPassword) }
    var status by remember { mutableStateOf(tournament.status) }
    var entryFeeInput by remember(tournament.id) {
        mutableStateOf(
            if (tournament.entryFee % 1.0 == 0.0) tournament.entryFee.toInt().toString()
            else tournament.entryFee.toString()
        )
    }
    var broadcastStatus by remember(tournament.id) {
        mutableStateOf(tournament.broadcastStatus.ifBlank { BroadcastStatus.OFFLINE })
    }
    var liveStreamUrl by remember(tournament.id) { mutableStateOf(tournament.liveStreamUrl) }
    var scheduleText by remember { mutableStateOf(tournament.matchTimeText) }
    var updatedStartMs by remember { mutableLongStateOf(tournament.matchStartEpochMs) }
    var dialogError by remember { mutableStateOf<String?>(null) }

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
        title = { Text("Update Room, Fee & Broadcast Prep", color = TextPrimary) },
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

                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (canEditFee) CyberGold.copy(alpha = 0.6f) else SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = entryFeeInput,
                            onValueChange = {
                                entryFeeInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8)
                                dialogError = null
                            },
                            enabled = canEditFee,
                            label = { Text("Joining Fee (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("admin_edit_joining_fee_input")
                        )
                        Text(
                            text = if (canEditFee) {
                                "Admin can adjust joining fee per match anytime before registration closes."
                            } else {
                                "Joining fee locked because registration is full or match is ${tournament.status}."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (canEditFee) CyberGold else TextMuted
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

                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BroadcastReadyCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "FUTURE BROADCAST PREPARATION",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BroadcastReadyCyan
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                BroadcastStatus.OFFLINE,
                                BroadcastStatus.READY,
                                BroadcastStatus.LIVE,
                                BroadcastStatus.ENDED
                            ).forEach { bStatus ->
                                FilterChip(
                                    selected = broadcastStatus == bStatus,
                                    onClick = { broadcastStatus = bStatus },
                                    label = { Text(bStatus) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (bStatus == BroadcastStatus.LIVE) BroadcastLiveRed else BroadcastReadyCyan,
                                        selectedLabelColor = InkDark
                                    )
                                )
                            }
                        }
                        OutlinedTextField(
                            value = liveStreamUrl,
                            onValueChange = { liveStreamUrl = it.replace("\r", "").replace("\n", "").take(240) },
                            label = { Text("Live Stream URL (Optional Prep)") },
                            placeholder = { Text("https://youtube.com/live/...") },
                            singleLine = true,
                            colors = flcoFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("admin_edit_stream_url_input")
                        )
                    }
                }

                dialogError?.let { err ->
                    Text(text = err, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedFee = entryFeeInput.trim().toDoubleOrNull()
                    if (canEditFee && (parsedFee == null || parsedFee < 0.0 || parsedFee > 50_000.0)) {
                        dialogError = "Enter a valid joining fee (৳0 – ৳50,000)."
                        return@Button
                    }
                    val timeChanged = scheduleText != tournament.matchTimeText || updatedStartMs != tournament.matchStartEpochMs
                    val feeChanged = canEditFee && parsedFee != null && parsedFee != tournament.entryFee
                    val streamChanged = liveStreamUrl.trim() != tournament.liveStreamUrl
                    val bStatusChanged = broadcastStatus != tournament.broadcastStatus
                    onSave(
                        roomId,
                        roomPass,
                        status,
                        if (timeChanged) scheduleText else null,
                        if (timeChanged) updatedStartMs else null,
                        if (feeChanged) parsedFee else null,
                        if (streamChanged) liveStreamUrl.trim() else null,
                        if (bStatusChanged) broadcastStatus else null
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("admin_edit_room_save_button")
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
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit,
    onReviewTeam: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onUpdateTeamScore: (String, String, String) -> Unit = { _, _, _ -> }
) {
    var awardTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var reviewTeamTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var scoreTeamTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var showBroadcastJsonDialog by remember { mutableStateOf(false) }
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = (if (tournament.roomSerialNumber > 0) "Room #${tournament.roomSerialNumber} • " else "") +
                        "Roster & Payout (${registrations.size})",
                    color = TextPrimary
                )
                OutlinedButton(
                    onClick = { showBroadcastJsonDialog = true },
                    border = BorderStroke(1.dp, BroadcastReadyCyan.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(34.dp).testTag("admin_broadcast_snapshot_button")
                ) {
                    Icon(Icons.Default.LiveTv, contentDescription = null, tint = BroadcastReadyCyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Broadcast JSON Feed", style = MaterialTheme.typography.labelSmall, color = BroadcastReadyCyan)
                }
            }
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
                        label = { Text("Search Team, FF UID, Name, or App ID") },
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
                            val leaderUser = usersByAuthUid[reg.authUid]
                            val isBanned = leaderUser?.banned == true
                            val entryTx = FlcoRepository.findEntryTransactionForRegistration(reg, transactions)
                            val paidAmount = when {
                                reg.entryFeePaid > 0.0 -> reg.entryFeePaid
                                entryTx != null -> entryTx.amount
                                else -> FlcoRepository.calculateEntryFee(tournament.mode, tournament.entryFee, reg.teamSize)
                            }
                            val roster = reg.rosterMembers()
                            val hasTeamIdentity = reg.teamShortName.isNotBlank() ||
                                reg.teamFullName.isNotBlank() ||
                                FlcoRepository.isProLegendMode(tournament.mode)
                            val approvalColor = when (reg.teamApprovalStatus) {
                                TeamApprovalStatus.APPROVED -> TeamApprovedGreen
                                TeamApprovalStatus.REJECTED -> TeamRejectedRed
                                else -> TeamPendingAmber
                            }
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isBanned) CrimsonAlert.copy(alpha = 0.7f) else SlateOutline)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (hasTeamIdentity) {
                                                TeamCrestEmblem(
                                                    teamShortName = reg.teamShortName.ifBlank { "S${reg.slotNumber}" },
                                                    teamLogoUrl = reg.teamLogoUrl,
                                                    size = 34.dp
                                                )
                                            } else if (leaderUser != null) {
                                                PlayerProfileAvatar(
                                                    profileImageBase64 = leaderUser.profileImageBase64,
                                                    fallbackName = reg.inGameName,
                                                    size = 32.dp,
                                                    showProBadge = leaderUser.proBadgeEnabled,
                                                    badgeSize = 12.dp
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (reg.teamShortName.isNotBlank()) {
                                                        Surface(
                                                            color = ProBadgeBlack,
                                                            shape = RoundedCornerShape(5.dp),
                                                            border = BorderStroke(1.dp, ProBadgeGold)
                                                        ) {
                                                            Text(
                                                                text = reg.teamShortName,
                                                                fontFamily = JetBrainsMonoFontFamily,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = ProBadgeGoldBright,
                                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                    PlayerNameWithProBadge(
                                                        name = if (reg.teamFullName.isNotBlank()) {
                                                            "Slot #${reg.slotNumber} • ${reg.teamFullName}"
                                                        } else {
                                                            "Slot #${reg.slotNumber} • ${reg.inGameName}" +
                                                                if (reg.teamSize > 1) " (${reg.teamSize}P)" else ""
                                                        },
                                                        proBadgeEnabled = leaderUser?.proBadgeEnabled == true,
                                                        textStyle = MaterialTheme.typography.titleMedium,
                                                        textColor = TextPrimary,
                                                        badgeSize = 16.dp,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                }
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (hasTeamIdentity) {
                                                        Text(
                                                            text = "Team: ${reg.teamApprovalStatus}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = approvalColor
                                                        )
                                                    }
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
                                            }
                                        }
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
                                    }

                                    Text(
                                        text = "App ID: ${reg.userId} • Paid: ৳${paidAmount.toInt()}" +
                                            if (reg.teamId.isNotBlank()) " • TeamID: ${reg.teamId}" else "",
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
                                        text = "Kills: ${reg.killsAwarded} • Place: ${reg.placementPoints} • Total: ${reg.computedTotalPoints()} pts" +
                                            (if (reg.teamRanking > 0) " • Rank #${reg.teamRanking}" else "") +
                                            " • Won: ৳${reg.prizeWon.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonEmerald
                                    )

                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { awardTarget = reg },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text("Award Prize", style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (hasTeamIdentity) {
                                            OutlinedButton(
                                                onClick = { reviewTeamTarget = reg },
                                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.7f)),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("admin_review_team_button_${reg.slotNumber}")
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, tint = CyberGold, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Review Team", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                                            }
                                            OutlinedButton(
                                                onClick = { scoreTeamTarget = reg },
                                                border = BorderStroke(1.dp, BroadcastReadyCyan.copy(alpha = 0.7f)),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier.testTag("admin_score_team_button_${reg.slotNumber}")
                                            ) {
                                                Icon(Icons.Default.Leaderboard, contentDescription = null, tint = BroadcastReadyCyan, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Rank & Pts", style = MaterialTheme.typography.labelSmall, color = BroadcastReadyCyan)
                                            }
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

    reviewTeamTarget?.let { reg ->
        AdminReviewTeamDialog(
            registration = reg,
            onDismiss = { reviewTeamTarget = null },
            onSave = { shortName, fullName, logoUrl, status ->
                onReviewTeam(reg.id, shortName, fullName, logoUrl, status)
                reviewTeamTarget = null
            }
        )
    }

    scoreTeamTarget?.let { reg ->
        AdminTeamScoreDialog(
            registration = reg,
            onDismiss = { scoreTeamTarget = null },
            onSave = { placementPts, ranking ->
                onUpdateTeamScore(reg.id, placementPts, ranking)
                scoreTeamTarget = null
            }
        )
    }

    if (showBroadcastJsonDialog) {
        val snapshotJson = remember(tournament, registrations, users) {
            val snapshot = FlcoRepository.buildBroadcastMatchSnapshot(
                tournament = tournament,
                registrations = registrations,
                appearancesByAuthUid = usersByAuthUid.mapValues { (_, u) ->
                    PlayerPublicAppearance(
                        authUid = u.authUid,
                        playerName = u.playerName,
                        profileImageBase64 = u.profileImageBase64,
                        proBadgeEnabled = u.proBadgeEnabled
                    )
                }
            )
            FlcoRepository.broadcastSnapshotToJson(snapshot)
        }
        AdminBroadcastSnapshotDialog(
            tournament = tournament,
            snapshotJson = snapshotJson,
            onDismiss = { showBroadcastJsonDialog = false }
        )
    }
}

@Composable
internal fun AdminReviewTeamDialog(
    registration: RegistrationEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var shortName by remember(registration.id) { mutableStateOf(registration.teamShortName) }
    var fullName by remember(registration.id) { mutableStateOf(registration.teamFullName) }
    var logoUrl by remember(registration.id) { mutableStateOf(registration.teamLogoUrl) }
    var approvalStatus by remember(registration.id) { mutableStateOf(registration.teamApprovalStatus) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Review Team Identity (Slot #${registration.slotNumber})", color = CyberGold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TeamCrestEmblem(
                        teamShortName = shortName.ifBlank { "TAG" },
                        teamLogoUrl = logoUrl,
                        size = 40.dp
                    )
                    Text(
                        text = "Leader: ${registration.inGameName} (ID: ${registration.userId})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                OutlinedTextField(
                    value = shortName,
                    onValueChange = {
                        shortName = FlcoRepository.normalizeTeamShortName(it)
                        err = null
                    },
                    label = { Text("TEAM SHORT NAME * (2–8 chars)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_review_team_short_input")
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it.replace("\r", "").replace("\n", "").take(60)
                        err = null
                    },
                    label = { Text("TEAM FULL NAME *") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_review_team_full_input")
                )
                OutlinedTextField(
                    value = logoUrl,
                    onValueChange = { logoUrl = it.replace("\r", "").replace("\n", "").trim().take(240) },
                    label = { Text("Team Logo URL (Optional)") },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        TeamApprovalStatus.APPROVED to TeamApprovedGreen,
                        TeamApprovalStatus.PENDING to TeamPendingAmber,
                        TeamApprovalStatus.REJECTED to TeamRejectedRed
                    ).forEach { (st, color) ->
                        FilterChip(
                            selected = approvalStatus == st,
                            onClick = { approvalStatus = st },
                            label = { Text(st) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color,
                                selectedLabelColor = InkDark
                            )
                        )
                    }
                }
                err?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = CrimsonAlert) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanShort = FlcoRepository.normalizeTeamShortName(shortName)
                    val cleanFull = fullName.replace(",", " ").trim()
                    when {
                        !FlcoRepository.isValidTeamShortName(cleanShort) ->
                            err = "Short name must be 2–8 alphanumeric characters."
                        !FlcoRepository.isValidTeamFullName(cleanFull) ->
                            err = "Full team name must be 2–60 characters."
                        else -> onSave(cleanShort, cleanFull, logoUrl.trim(), approvalStatus)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("admin_review_team_save_button")
            ) {
                Text("Save Decision")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
internal fun AdminTeamScoreDialog(
    registration: RegistrationEntity,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var placementInput by remember(registration.id) { mutableStateOf(registration.placementPoints.toString()) }
    var rankingInput by remember(registration.id) { mutableStateOf(registration.teamRanking.toString()) }
    val previewPlacement = placementInput.toIntOrNull() ?: 0
    val previewTotal = registration.killsAwarded + previewPlacement.coerceAtLeast(0)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Text(
                text = "Team Points & Rank (${registration.teamShortName.ifBlank { "Slot #${registration.slotNumber}" }})",
                color = BroadcastReadyCyan
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Kill Points: ${registration.killsAwarded} • Computed Total: $previewTotal pts",
                    fontFamily = JetBrainsMonoFontFamily,
                    color = CyberGold
                )
                OutlinedTextField(
                    value = placementInput,
                    onValueChange = { placementInput = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Placement Points") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_team_placement_input")
                )
                OutlinedTextField(
                    value = rankingInput,
                    onValueChange = { rankingInput = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Team Ranking (1, 2, 3... or 0)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("admin_team_ranking_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(placementInput, rankingInput) },
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastReadyCyan, contentColor = InkDark),
                modifier = Modifier.testTag("admin_team_score_save_button")
            ) {
                Text("Save Score", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
internal fun AdminBroadcastSnapshotDialog(
    tournament: TournamentEntity,
    snapshotJson: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Broadcast Snapshot JSON", color = BroadcastReadyCyan) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Prepared API-ready match/team payload for future live streaming & AI broadcast overlays (live video broadcast is not active yet).",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberGold
                )
                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = snapshotJson,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    copyText(context, "Broadcast Snapshot ${tournament.id}", snapshotJson)
                    Toast.makeText(context, "Broadcast JSON copied!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BroadcastReadyCyan, contentColor = InkDark)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy JSON", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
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
