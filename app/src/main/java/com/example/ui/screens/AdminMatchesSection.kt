package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BroadcastStatus
import com.example.data.local.RegistrationEntity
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
import com.example.ui.theme.EmberOrangeBright
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
internal fun AdminTournamentsTab(
    tournaments: List<TournamentEntity>,
    allRegistrations: List<RegistrationEntity>,
    allTransactions: List<WalletTransactionEntity>,
    allUsers: List<UserEntity>,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onUpdateRoomAndStatus: (String, String, String, String, String?, Long?, Double?, String?, String?) -> Unit,
    onDeleteTournament: (TournamentEntity) -> Unit,
    onAwardPrize: (String, String, String) -> Unit,
    onReviewTeamIdentity: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onUpdateTeamBroadcastScore: (String, String, String) -> Unit = { _, _, _ -> },
    onAdjustWallet: (String, String, String, Boolean, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit,
    showSegmentedHeader: Boolean = true
) {
    var statusFilter by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Live, 2=Upcoming, 3=Completed
    var roomTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var playersTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var awardRegTarget by remember { mutableStateOf<RegistrationEntity?>(null) }
    var walletTarget by remember { mutableStateOf<UserEntity?>(null) }

    val filteredTournaments = remember(tournaments, statusFilter) {
        when (statusFilter) {
            1 -> tournaments.filter { it.status == TournamentStatus.LIVE }
            2 -> tournaments.filter { it.status == TournamentStatus.UPCOMING }
            3 -> tournaments.filter { it.status == TournamentStatus.COMPLETED }
            else -> tournaments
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
                        AdminSegmentItem("Matches", tournaments.size, EmberOrangeBright),
                        AdminSegmentItem("Winner Lookup", null, CyberGold)
                    ),
                    selectedIndex = subTab,
                    onSelect = onSubTabChange
                )
            }
        }

        if (subTab == 1) {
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
        } else {
            item {
                val liveCount = remember(tournaments) { tournaments.count { it.status == TournamentStatus.LIVE } }
                val upcomingCount = remember(tournaments) { tournaments.count { it.status == TournamentStatus.UPCOMING } }
                val completedCount = remember(tournaments) { tournaments.count { it.status == TournamentStatus.COMPLETED } }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = statusFilter == 0,
                        onClick = { statusFilter = 0 },
                        label = { Text("All (${tournaments.size})") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange, selectedLabelColor = TextPrimary)
                    )
                    FilterChip(
                        selected = statusFilter == 1,
                        onClick = { statusFilter = 1 },
                        label = { Text("Live ($liveCount)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CrimsonAlert, selectedLabelColor = TextPrimary)
                    )
                    FilterChip(
                        selected = statusFilter == 2,
                        onClick = { statusFilter = 2 },
                        label = { Text("Upcoming ($upcomingCount)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyberGold, selectedLabelColor = InkDark)
                    )
                    FilterChip(
                        selected = statusFilter == 3,
                        onClick = { statusFilter = 3 },
                        label = { Text("Done ($completedCount)") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonEmerald, selectedLabelColor = InkDark)
                    )
                }
            }

            if (filteredTournaments.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = if (tournaments.isEmpty()) "No Matches Created Yet" else "No Matches in This Filter",
                        subtitle = if (tournaments.isEmpty()) {
                            "Tap the + button at bottom right to publish your first tournament."
                        } else {
                            "Switch the status filter above to see your other matches."
                        }
                    )
                }
            } else {
                items(filteredTournaments, key = { it.id }) { tournament ->
                    val joined = allRegistrations.filter { it.tournamentId == tournament.id }
                    val fillRatio = if (tournament.maxSlots > 0) {
                        (joined.size.toFloat() / tournament.maxSlots.toFloat()).coerceIn(0f, 1f)
                    } else 0f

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
                                verticalAlignment = Alignment.Top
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
                                    if (tournament.broadcastStatus != BroadcastStatus.OFFLINE) {
                                        val bColor = if (tournament.broadcastStatus == BroadcastStatus.LIVE) {
                                            BroadcastLiveRed
                                        } else {
                                            BroadcastReadyCyan
                                        }
                                        Text(
                                            text = "Broadcast: ${tournament.broadcastStatus}" +
                                                if (tournament.liveStreamUrl.isNotBlank()) " • URL Linked" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = bColor
                                        )
                                    }
                                }
                                StatusBadge(status = tournament.status)
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricBox("FEE", "৳${tournament.entryFee.toInt()}", EmberOrangeBright, Modifier.weight(1f))
                                MetricBox("PRIZE", "৳${tournament.prizePool.toInt()}", CyberGold, Modifier.weight(1f))
                                MetricBox("SLOTS", "${joined.size}/${tournament.maxSlots}", NeonEmerald, Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { fillRatio },
                                color = if (fillRatio >= 1f) CrimsonAlert else NeonEmerald,
                                trackColor = SlateSurfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (tournament.roomId.isBlank()) "Room Credentials: Not set yet"
                                    else "Room ID: ${tournament.roomId}  •  Pass: ${tournament.roomPassword.ifBlank { "Open" }}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (tournament.roomId.isBlank()) TextMuted else CyberGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { roomTarget = tournament },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Room / Status")
                                }
                                OutlinedButton(
                                    onClick = { playersTarget = tournament },
                                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Default.Groups, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Players (${joined.size})", color = CyberGold)
                                }
                                IconButton(
                                    onClick = { onDeleteTournament(tournament) },
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    roomTarget?.let { tournament ->
        EditRoomStatusDialog(
            tournament = tournament,
            onDismiss = { roomTarget = null },
            onSave = { roomId, roomPass, status, newTimeText, newStartMs, newFee, streamUrl, bStatus ->
                onUpdateRoomAndStatus(
                    tournament.id,
                    roomId,
                    roomPass,
                    status,
                    newTimeText,
                    newStartMs,
                    newFee,
                    streamUrl,
                    bStatus
                )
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
            onSetPlayerBanStatus = onSetPlayerBanStatus,
            onReviewTeam = onReviewTeamIdentity,
            onUpdateTeamScore = onUpdateTeamBroadcastScore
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
internal fun RoomSerialWinnerLookupCard(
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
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
                                            text = if (reg.teamShortName.isNotBlank()) {
                                                "[${reg.teamShortName}] $squadLabel"
                                            } else squadLabel,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CyberGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                    Text(
                                        text = reg.teamFullName.ifBlank { tour?.mode ?: "-" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanTactical,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(0.8f, fill = false)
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
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Award Prize")
                                    }
                                    if (leaderAccount != null) {
                                        OutlinedButton(
                                            onClick = { onPayAppIdRequest(leaderAccount) },
                                            border = BorderStroke(1.dp, CyberGold),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).height(48.dp)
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
