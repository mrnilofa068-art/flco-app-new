package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PromoBannerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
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
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.observeTapSound

import androidx.activity.compose.BackHandler

@Composable
fun TournamentsLobbyScreen(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    roomRosterRegistrations: List<RegistrationEntity>,
    promoBanners: List<PromoBannerEntity> = emptyList(),
    onSelectDashboardTournament: (String?) -> Unit,
    onJoinTournament: (String, String, String, Int, List<String>, List<String>) -> Unit,
    onUpdateRoster: (String, String, String, List<String>, List<String>) -> Unit = { _, _, _, _, _ -> },
    onNavigateToWallet: () -> Unit,
    onRefreshRoomClick: (String) -> Unit = {},
    onOpenRefer: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
    onOpenGuide: (Boolean) -> Unit = {},
    onOpenTerms: () -> Unit = {},
    initialModeKey: String? = null,
    navigationToken: Int = 0
) {
    var selectedModeKey by remember { mutableStateOf(initialModeKey) }
    var selectedMatchTab by remember { mutableIntStateOf(0) }
    var joinTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var roomTarget by remember { mutableStateOf<Pair<TournamentEntity, RegistrationEntity>?>(null) }
    var detailsTarget by remember { mutableStateOf<TournamentEntity?>(null) }
    var rosterTarget by remember { mutableStateOf<TournamentEntity?>(null) }

    LaunchedEffect(navigationToken, initialModeKey) {
        if (navigationToken > 0) {
            selectedMatchTab = 0
            selectedModeKey = initialModeKey
        }
    }

    BackHandler(enabled = selectedModeKey != null) {
        selectedModeKey = null
    }

    val activeModeKey = selectedModeKey
    if (activeModeKey == null) {
        SelectModeView(
            user = user,
            tournaments = tournaments,
            promoBanners = promoBanners,
            onSelectMode = { modeKey ->
                selectedMatchTab = 0
                selectedModeKey = modeKey
            },
            onNavigateToWallet = onNavigateToWallet,
            onOpenRefer = onOpenRefer,
            onOpenLeaderboard = onOpenLeaderboard,
            onOpenSupport = onOpenSupport,
            onOpenGuide = onOpenGuide,
            onOpenTerms = onOpenTerms
        )
    } else {
        FreeFireMatchesView(
            modeKey = activeModeKey,
            selectedMatchTab = selectedMatchTab,
            onSelectMatchTab = { selectedMatchTab = it },
            user = user,
            tournaments = tournaments,
            userRegistrations = userRegistrations,
            onBackToModes = { selectedModeKey = null },
            onNavigateToWallet = onNavigateToWallet,
            onJoinClick = { joinTarget = it },
            onViewRoomClick = { tournament, registration ->
                roomTarget = tournament to registration
            },
            onViewMoreClick = { detailsTarget = it },
            onViewRosterClick = { tournament ->
                onSelectDashboardTournament(tournament.id)
                rosterTarget = tournament
            },
            onRefreshRoomClick = { tournament ->
                onRefreshRoomClick(tournament.id)
            }
        )
    }

    joinTarget?.let { tournament ->
        JoinTournamentDialog(
            tournament = tournament,
            user = user,
            onDismiss = { joinTarget = null },
            onConfirmJoin = { ign, ffUid, teamSize, teammateUids, teammateNames ->
                onJoinTournament(tournament.id, ign, ffUid, teamSize, teammateUids, teammateNames)
                joinTarget = null
            },
            onGoToWallet = {
                joinTarget = null
                onNavigateToWallet()
            }
        )
    }

    roomTarget?.let { (tournament, registration) ->
        RoomCredentialsDialog(
            tournament = tournament,
            registration = registration,
            onDismiss = { roomTarget = null }
        )
    }

    detailsTarget?.let { tournament ->
        LaunchedEffect(tournament.id) {
            onSelectDashboardTournament(tournament.id)
        }
        MatchDetailsDialog(
            tournament = tournament,
            userRegistration = userRegistrations.firstOrNull { it.tournamentId == tournament.id },
            registrations = roomRosterRegistrations.filter { it.tournamentId == tournament.id },
            currentUserAuthUid = user.authUid,
            onDismiss = {
                detailsTarget = null
                if (rosterTarget == null) {
                    onSelectDashboardTournament(null)
                }
            },
            onJoinClick = { joinTarget = tournament },
            onViewRoomClick = { reg -> roomTarget = tournament to reg },
            onRefreshParticipants = {
                onSelectDashboardTournament(tournament.id)
                onRefreshRoomClick(tournament.id)
            },
            onUpdateRoster = { ign, ffUid, mateUids, mateNames ->
                onUpdateRoster(tournament.id, ign, ffUid, mateUids, mateNames)
            }
        )
    }

    rosterTarget?.let { tournament ->
        RoomRosterDashboardDialog(
            tournament = tournament,
            registrations = roomRosterRegistrations.filter { it.tournamentId == tournament.id },
            currentUserAuthUid = user.authUid,
            onDismiss = {
                rosterTarget = null
                onSelectDashboardTournament(null)
            },
            onUpdateRoster = { ign, ffUid, mateUids, mateNames ->
                onUpdateRoster(tournament.id, ign, ffUid, mateUids, mateNames)
            }
        )
    }
}

@Composable
fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bg, fg) = when (status) {
        TournamentStatus.LIVE -> CrimsonContainer to CrimsonAlert
        TournamentStatus.UPCOMING -> CyberGoldContainer to CyberGold
        else -> SlateSurfaceHighlight to TextSecondary
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.6f))
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun JoinTournamentDialog(
    tournament: TournamentEntity,
    user: UserEntity,
    onDismiss: () -> Unit,
    onConfirmJoin: (String, String, Int, List<String>, List<String>) -> Unit,
    onGoToWallet: () -> Unit
) {
    val requiredTeamSize = remember(tournament.id, tournament.mode) {
        FlcoRepository.requiredTeamSizeForMode(tournament.mode)
    }
    val hasSavedValidUid = remember(user.ffUid) {
        !user.ffUid.startsWith("FF-", ignoreCase = true) &&
            FlcoRepository.isValidFreeFireUid(user.ffUid)
    }
    val hasSavedCustomName = remember(user.playerName, hasSavedValidUid) {
        hasSavedValidUid &&
            FlcoRepository.isValidFreeFireName(user.playerName) &&
            !user.playerName.startsWith("Player ", ignoreCase = true)
    }
    var name1 by remember(tournament.id) {
        mutableStateOf(if (hasSavedCustomName) user.playerName.replace(",", " ").trim() else "")
    }
    var uid1 by remember(tournament.id) {
        mutableStateOf(if (hasSavedValidUid) user.ffUid.trim() else "")
    }
    var name2 by remember(tournament.id) { mutableStateOf("") }
    var uid2 by remember(tournament.id) { mutableStateOf("") }
    var name3 by remember(tournament.id) { mutableStateOf("") }
    var uid3 by remember(tournament.id) { mutableStateOf("") }
    var name4 by remember(tournament.id) { mutableStateOf("") }
    var uid4 by remember(tournament.id) { mutableStateOf("") }
    var submitAttempted by remember(tournament.id) { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    val totalFee = FlcoRepository.calculateEntryFee(tournament.mode, tournament.entryFee, requiredTeamSize)
    val hasEnoughBalance = user.walletBalance >= totalFee

    val selectedTeammateNames = when (requiredTeamSize) {
        2 -> listOf(name2)
        4 -> listOf(name2, name3, name4)
        else -> emptyList()
    }
    val selectedTeammateUids = when (requiredTeamSize) {
        2 -> listOf(uid2)
        4 -> listOf(uid2, uid3, uid4)
        else -> emptyList()
    }

    val modeLockBanner = when (requiredTeamSize) {
        4 -> "SQUAD MODE LOCKED • ৪ জন প্লেয়ারের সবার Free Fire UID ও Game ID Name অবশ্যই দিতে হবে"
        2 -> "DUO MODE LOCKED • ২ জন প্লেয়ারের সবার Free Fire UID ও Game ID Name অবশ্যই দিতে হবে"
        else -> "SOLO MODE LOCKED • রুমে জয়েন করতে অবশ্যই Free Fire UID ও Game ID Name দিতে হবে"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Join ${tournament.title}", style = MaterialTheme.typography.headlineMedium) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Entry Fee: ৳${totalFee.toInt()} • Wallet Balance: ৳${user.walletBalance.toInt()}",
                    color = if (hasEnoughBalance) NeonEmerald else CrimsonAlert,
                    style = MaterialTheme.typography.labelLarge
                )

                Surface(
                    color = CyberGoldContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = CyberGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = modeLockBanner,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGold
                        )
                    }
                }

                if (!hasEnoughBalance) {
                    Text(
                        text = "Your wallet balance is too low (need ৳${totalFee.toInt()}). Add money in the Wallet tab to enter.",
                        color = TextSecondary
                    )
                } else {
                    Text(text = tournament.rulesSummary, style = MaterialTheme.typography.bodyMedium)

                    JoinPlayerInputSection(
                        playerNumber = 1,
                        subtitle = if (requiredTeamSize == 1) "Solo Player (Required)" else "Squad Leader / You (Required)",
                        nameValue = name1,
                        onNameChange = { name1 = it.replace(",", " ").take(40); dialogError = null },
                        uidValue = uid1,
                        onUidChange = { uid1 = sanitizeDigitsInput(it, 15); dialogError = null },
                        showValidationErrors = submitAttempted,
                        nameTag = "join_ign_input",
                        uidTag = "join_uid1_input"
                    )

                    if (requiredTeamSize >= 2) {
                        JoinPlayerInputSection(
                            playerNumber = 2,
                            subtitle = if (requiredTeamSize == 2) "Duo Partner (Required)" else "Squad Member 2 (Required)",
                            nameValue = name2,
                            onNameChange = { name2 = it.replace(",", " ").take(40); dialogError = null },
                            uidValue = uid2,
                            onUidChange = { uid2 = sanitizeDigitsInput(it, 15); dialogError = null },
                            showValidationErrors = submitAttempted,
                            nameTag = "join_name2_input",
                            uidTag = "join_uid2_input"
                        )
                    }

                    if (requiredTeamSize == 4) {
                        JoinPlayerInputSection(
                            playerNumber = 3,
                            subtitle = "Squad Member 3 (Required)",
                            nameValue = name3,
                            onNameChange = { name3 = it.replace(",", " ").take(40); dialogError = null },
                            uidValue = uid3,
                            onUidChange = { uid3 = sanitizeDigitsInput(it, 15); dialogError = null },
                            showValidationErrors = submitAttempted,
                            nameTag = "join_name3_input",
                            uidTag = "join_uid3_input"
                        )
                        JoinPlayerInputSection(
                            playerNumber = 4,
                            subtitle = "Squad Member 4 (Required)",
                            nameValue = name4,
                            onNameChange = { name4 = it.replace(",", " ").take(40); dialogError = null },
                            uidValue = uid4,
                            onUidChange = { uid4 = sanitizeDigitsInput(it, 15); dialogError = null },
                            showValidationErrors = submitAttempted,
                            nameTag = "join_name4_input",
                            uidTag = "join_uid4_input"
                        )
                    }

                    dialogError?.let { err ->
                        Surface(
                            color = CrimsonContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelMedium,
                                color = CrimsonAlert,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (hasEnoughBalance) {
                Button(
                    onClick = {
                        submitAttempted = true
                        val cleanName1 = name1.replace(",", " ").trim()
                        val cleanUid1 = uid1.replace(",", "").trim()
                        val cleanMateNames = selectedTeammateNames.map { it.replace(",", " ").trim() }
                        val cleanMateUids = selectedTeammateUids.map { it.replace(",", "").trim() }
                        val allUids = listOf(cleanUid1) + cleanMateUids
                        when {
                            !FlcoRepository.isValidFreeFireName(cleanName1) ->
                                dialogError = "অবশ্যই Player 1 এর Free Fire Game ID Name (কমপক্ষে ২ অক্ষর) দিন।"
                            !FlcoRepository.isValidFreeFireUid(cleanUid1) ->
                                dialogError = "অবশ্যই Player 1 এর সঠিক Free Fire UID (কমপক্ষে ৫ ডিজিট সংখ্যা) দিন।"
                            cleanMateNames.any { !FlcoRepository.isValidFreeFireName(it) } ->
                                dialogError = "$requiredTeamSize জন প্লেয়ারের সবার Free Fire Game ID Name (কমপক্ষে ২ অক্ষর) দিন।"
                            cleanMateUids.any { !FlcoRepository.isValidFreeFireUid(it) } ->
                                dialogError = "$requiredTeamSize জন প্লেয়ারের সবার সঠিক Free Fire UID (কমপক্ষে ৫ ডিজিট সংখ্যা) দিন।"
                            allUids.distinct().size != allUids.size ->
                                dialogError = "প্রতিটি প্লেয়ারের জন্য আলাদা Free Fire UID দিন।"
                            else -> onConfirmJoin(
                                cleanName1,
                                cleanUid1,
                                requiredTeamSize,
                                cleanMateUids,
                                cleanMateNames
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                    modifier = Modifier.testTag("join_confirm_button")
                ) {
                    Text(
                        if (totalFee <= 0) "Join ($requiredTeamSize P)"
                        else "Pay ৳${totalFee.toInt()} & Join ($requiredTeamSize P)"
                    )
                }
            } else {
                Button(
                    onClick = onGoToWallet,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark)
                ) {
                    Text("Go to Wallet")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun JoinPlayerInputSection(
    playerNumber: Int,
    subtitle: String,
    nameValue: String,
    onNameChange: (String) -> Unit,
    uidValue: String,
    onUidChange: (String) -> Unit,
    showValidationErrors: Boolean = false,
    nameTag: String,
    uidTag: String
) {
    val isNameError = showValidationErrors && !FlcoRepository.isValidFreeFireName(nameValue)
    val isUidError = showValidationErrors && !FlcoRepository.isValidFreeFireUid(uidValue)

    Surface(
        color = SlateSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isNameError || isUidError) CrimsonAlert.copy(alpha = 0.8f) else SlateOutline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "$playerNumber. $subtitle",
                style = MaterialTheme.typography.labelLarge,
                color = CyanTactical
            )
            OutlinedTextField(
                value = nameValue,
                onValueChange = onNameChange,
                label = { Text("Player $playerNumber Free Fire Game ID Name *") },
                placeholder = { Text("যেমন: FLCO_PLAYER") },
                isError = isNameError,
                supportingText = if (isNameError) {
                    { Text("অবশ্যই Free Fire Game ID Name দিন (কমপক্ষে ২ অক্ষর)", color = CrimsonAlert) }
                } else null,
                trailingIcon = {
                    PasteIconButton(onPaste = { onNameChange(it.replace("\n", "").trim()) })
                },
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag(nameTag)
            )
            OutlinedTextField(
                value = uidValue,
                onValueChange = onUidChange,
                label = { Text("Player $playerNumber Free Fire UID *") },
                placeholder = { Text("যেমন: 1234567890") },
                isError = isUidError,
                supportingText = if (isUidError) {
                    { Text("অবশ্যই সঠিক Free Fire UID দিন (কমপক্ষে ৫ ডিজিট)", color = CrimsonAlert) }
                } else null,
                trailingIcon = {
                    PasteIconButton(onPaste = { onUidChange(it) })
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = flcoFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag(uidTag)
            )
        }
    }
}

@Composable
fun RoomCredentialsDialog(
    tournament: TournamentEntity,
    registration: RegistrationEntity,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasRoom = tournament.roomId.isNotBlank() && tournament.roomPassword.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text("Match Room Details", style = MaterialTheme.typography.headlineMedium, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = (if (tournament.roomSerialNumber > 0) "Room #${tournament.roomSerialNumber} • " else "") +
                        "${tournament.title} • Slot #${registration.slotNumber}" +
                        if (registration.teamSize > 1) " (${registration.teamSize} Players)" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberGold
                )
                val roster = remember(registration) { registration.rosterMembers() }
                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SlateOutline)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("SQUAD / SLOT ROSTER", style = MaterialTheme.typography.labelSmall, color = CyanTactical)
                        roster.forEach { member ->
                            Text(
                                text = "${member.number}. ${member.name} (FF: ${member.ffUid})",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                if (hasRoom) {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("ROOM ID", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = tournament.roomId,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                IconButton(onClick = { copyText(context, "Room ID", tournament.roomId) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Room ID", tint = EmberOrangeBright)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("PASSWORD", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text(
                                        text = tournament.roomPassword,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                IconButton(onClick = { copyText(context, "Room Password", tournament.roomPassword) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Room Password", tint = CyberGold)
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Room ID & Password are not released yet. Admin publishes them 10-15 minutes before ${tournament.matchTimeText}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)) {
                Text("Close")
            }
        }
    )
}

@Composable
fun EditRegistrationRosterDialog(
    tournament: TournamentEntity,
    registration: RegistrationEntity,
    onDismiss: () -> Unit,
    onSaveRoster: (String, String, List<String>, List<String>) -> Unit
) {
    val initialRoster = remember(
        registration.id,
        registration.inGameName,
        registration.ffUid,
        registration.teammateNames,
        registration.teammateUids
    ) { registration.rosterMembers() }
    val requiredTeamSize = remember(registration.teamSize, initialRoster.size) {
        maxOf(registration.teamSize, initialRoster.size).coerceIn(1, 4)
    }

    var name1 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(0)?.name.orEmpty().ifBlank { registration.inGameName })
    }
    var uid1 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(0)?.ffUid.orEmpty().ifBlank { registration.ffUid })
    }
    var name2 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(1)?.name.orEmpty())
    }
    var uid2 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(1)?.ffUid.orEmpty())
    }
    var name3 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(2)?.name.orEmpty())
    }
    var uid3 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(2)?.ffUid.orEmpty())
    }
    var name4 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(3)?.name.orEmpty())
    }
    var uid4 by remember(registration.id) {
        mutableStateOf(initialRoster.getOrNull(3)?.ffUid.orEmpty())
    }
    var submitAttempted by remember(registration.id) { mutableStateOf(false) }
    var dialogError by remember(registration.id) { mutableStateOf<String?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(tournament.id) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val canEdit = FlcoRepository.canEditRegistrationRoster(tournament, nowMs)
    val targetStartMs = remember(tournament.id, tournament.matchStartEpochMs, tournament.matchTimeText, tournament.createdAt) {
        FlcoRepository.resolveMatchStartEpochMs(
            matchStartEpochMs = tournament.matchStartEpochMs,
            matchTimeText = tournament.matchTimeText,
            anchorEpochMs = tournament.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }
    val editRemainingMs = if (targetStartMs > 0L) {
        (targetStartMs - nowMs - FlcoRepository.ROSTER_EDIT_CUTOFF_MS).coerceAtLeast(0L)
    } else {
        0L
    }

    val selectedTeammateNames = when (requiredTeamSize) {
        2 -> listOf(name2)
        4 -> listOf(name2, name3, name4)
        else -> emptyList()
    }
    val selectedTeammateUids = when (requiredTeamSize) {
        2 -> listOf(uid2)
        4 -> listOf(uid2, uid3, uid4)
        else -> emptyList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Column {
                Text(
                    text = "Free Fire নাম ও UID পরিবর্তন",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CyberGold
                )
                Text(
                    text = "${tournament.title} • Slot #${registration.slotNumber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (canEdit) CyberGoldContainer else CrimsonContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (canEdit) CyberGold.copy(alpha = 0.65f) else CrimsonAlert.copy(alpha = 0.75f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (canEdit) Icons.Default.Schedule else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (canEdit) CyberGold else CrimsonAlert,
                            modifier = Modifier.size(16.dp)
                        )
                        val bannerText = if (canEdit) {
                            if (targetStartMs > 0L && editRemainingMs > 0L) {
                                val parts = FlcoRepository.formatCountdownParts(editRemainingMs)
                                "ম্যাচ শুরু হওয়ার ১০ মিনিট আগ পর্যন্ত এডিট করতে পারবেন (বাকি: ${parts.firstValue} ${parts.secondValue} ${parts.thirdValue})"
                            } else {
                                "ম্যাচ শুরু হওয়ার ১০ মিনিট আগ পর্যন্ত Free Fire UID ও নাম পরিবর্তন করা যাবে।"
                            }
                        } else {
                            "ম্যাচ শুরু হওয়ার ১০ মিনিটের কম বাকি আছে বা ম্যাচ শুরু হয়েছে — এখন আর পরিবর্তন করা যাবে না।"
                        }
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (canEdit) CyberGold else CrimsonAlert
                        )
                    }
                }

                JoinPlayerInputSection(
                    playerNumber = 1,
                    subtitle = if (requiredTeamSize == 1) "Solo Player (Required)" else "Squad Leader / You (Required)",
                    nameValue = name1,
                    onNameChange = { name1 = it.replace(",", " ").take(40); dialogError = null },
                    uidValue = uid1,
                    onUidChange = { uid1 = sanitizeDigitsInput(it, 15); dialogError = null },
                    showValidationErrors = submitAttempted,
                    nameTag = "edit_roster_name1_input",
                    uidTag = "edit_roster_uid1_input"
                )

                if (requiredTeamSize >= 2) {
                    JoinPlayerInputSection(
                        playerNumber = 2,
                        subtitle = if (requiredTeamSize == 2) "Duo Partner (Required)" else "Squad Member 2 (Required)",
                        nameValue = name2,
                        onNameChange = { name2 = it.replace(",", " ").take(40); dialogError = null },
                        uidValue = uid2,
                        onUidChange = { uid2 = sanitizeDigitsInput(it, 15); dialogError = null },
                        showValidationErrors = submitAttempted,
                        nameTag = "edit_roster_name2_input",
                        uidTag = "edit_roster_uid2_input"
                    )
                }

                if (requiredTeamSize == 4) {
                    JoinPlayerInputSection(
                        playerNumber = 3,
                        subtitle = "Squad Member 3 (Required)",
                        nameValue = name3,
                        onNameChange = { name3 = it.replace(",", " ").take(40); dialogError = null },
                        uidValue = uid3,
                        onUidChange = { uid3 = sanitizeDigitsInput(it, 15); dialogError = null },
                        showValidationErrors = submitAttempted,
                        nameTag = "edit_roster_name3_input",
                        uidTag = "edit_roster_uid3_input"
                    )
                    JoinPlayerInputSection(
                        playerNumber = 4,
                        subtitle = "Squad Member 4 (Required)",
                        nameValue = name4,
                        onNameChange = { name4 = it.replace(",", " ").take(40); dialogError = null },
                        uidValue = uid4,
                        onUidChange = { uid4 = sanitizeDigitsInput(it, 15); dialogError = null },
                        showValidationErrors = submitAttempted,
                        nameTag = "edit_roster_name4_input",
                        uidTag = "edit_roster_uid4_input"
                    )
                }

                dialogError?.let { err ->
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelMedium,
                            color = CrimsonAlert,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canEdit,
                onClick = {
                    submitAttempted = true
                    if (!FlcoRepository.canEditRegistrationRoster(tournament, System.currentTimeMillis())) {
                        dialogError = "ম্যাচ শুরু হওয়ার ১০ মিনিট আগে পরিবর্তনের সময় শেষ হয়ে গেছে।"
                        return@Button
                    }
                    val cleanName1 = name1.replace(",", " ").trim()
                    val cleanUid1 = uid1.replace(",", "").trim()
                    val cleanMateNames = selectedTeammateNames.map { it.replace(",", " ").trim() }
                    val cleanMateUids = selectedTeammateUids.map { it.replace(",", "").trim() }
                    val allUids = listOf(cleanUid1) + cleanMateUids
                    when {
                        !FlcoRepository.isValidFreeFireName(cleanName1) ->
                            dialogError = "অবশ্যই Player 1 এর Free Fire Game ID Name (কমপক্ষে ২ অক্ষর) দিন।"
                        !FlcoRepository.isValidFreeFireUid(cleanUid1) ->
                            dialogError = "অবশ্যই Player 1 এর সঠিক Free Fire UID (কমপক্ষে ৫ ডিজিট সংখ্যা) দিন।"
                        cleanMateNames.any { !FlcoRepository.isValidFreeFireName(it) } ->
                            dialogError = "$requiredTeamSize জন প্লেয়ারের সবার Free Fire Game ID Name (কমপক্ষে ২ অক্ষর) দিন।"
                        cleanMateUids.any { !FlcoRepository.isValidFreeFireUid(it) } ->
                            dialogError = "$requiredTeamSize জন প্লেয়ারের সবার সঠিক Free Fire UID (কমপক্ষে ৫ ডিজিট সংখ্যা) দিন।"
                        allUids.distinct().size != allUids.size ->
                            dialogError = "প্রতিটি প্লেয়ারের জন্য আলাদা Free Fire UID দিন।"
                        else -> onSaveRoster(
                            cleanName1,
                            cleanUid1,
                            cleanMateUids,
                            cleanMateNames
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                modifier = Modifier.testTag("edit_roster_save_button")
            ) {
                Text(if (canEdit) "Save Changes" else "Locked (<10m)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun RoomRosterSquadCard(
    registration: RegistrationEntity,
    isMySquad: Boolean,
    modeLabel: String,
    fallbackNumber: Int = 1,
    canEditRoster: Boolean = false,
    showEditStatus: Boolean = false,
    onEditRosterClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val roster = remember(registration) { registration.rosterMembers() }
    val effectiveTeamSize = maxOf(registration.teamSize, roster.size)
    val displaySlot = if (registration.slotNumber > 0) registration.slotNumber else fallbackNumber.coerceAtLeast(1)
    val accentColor = if (isMySquad) NeonEmerald else CyberGold

    if (effectiveTeamSize <= 1) {
        val player = roster.firstOrNull()
        val playerName = player?.name.orEmpty().ifBlank { registration.inGameName.ifBlank { "Player" } }
        val playerUid = player?.ffUid.orEmpty().ifBlank { registration.ffUid.ifBlank { "-" } }

        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (isMySquad) NeonEmerald else SlateOutline
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isMySquad) {
                                    listOf(NeonEmeraldContainer.copy(alpha = 0.45f), SlateSurface)
                                } else {
                                    listOf(SlateSurfaceElevated, SlateSurface)
                                }
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = 22.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor)
                        )
                        Text(
                            text = "${FlcoRepository.toBengaliDigits(displaySlot)}+$playerName",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isMySquad) {
                            Surface(
                                color = NeonEmeraldContainer,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, NeonEmerald)
                            ) {
                                Text(
                                    text = "আপনি",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = SlateSurfaceHighlight,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                if (playerUid != "-") {
                                    copyText(context, "FF UID", playerUid)
                                    Toast.makeText(context, "Copied UID $playerUid", Toast.LENGTH_SHORT).show()
                                }
                            }
                    ) {
                        Text(
                            text = playerUid,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanTactical,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                if (isMySquad && showEditStatus) {
                    SquadCardRosterEditFooter(
                        canEditRoster = canEditRoster,
                        onEditRosterClick = onEditRosterClick
                    )
                }
            }
        }
    } else {
        val teamTypeTag = if (effectiveTeamSize == 2) "DUO" else "SQUAD"

        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (isMySquad) NeonEmerald else SlateOutline
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Stylish Team Header Box Strip (e.g., "১. টিম")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = if (isMySquad) {
                                    listOf(NeonEmeraldContainer.copy(alpha = 0.55f), SlateSurfaceElevated)
                                } else {
                                    listOf(CyberGoldContainer.copy(alpha = 0.4f), SlateSurfaceElevated)
                                }
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${FlcoRepository.toBengaliDigits(displaySlot)}. টিম",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor
                        )
                        Surface(
                            color = SlateSurfaceHighlight,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = teamTypeTag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyanTactical,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (isMySquad) {
                        Surface(
                            color = NeonEmeraldContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NeonEmerald)
                        ) {
                            Text(
                                text = "আপনার টিম",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }

                HorizontalDivider(color = SlateOutline.copy(alpha = 0.65f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateSurfaceElevated)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    roster.forEachIndexed { idx, member ->
                        val memberUid = member.ffUid.ifBlank { "-" }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${FlcoRepository.toBengaliDigits(member.number)}+${member.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp)
                            )
                            Surface(
                                color = SlateSurfaceHighlight,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (memberUid != "-") {
                                            copyText(context, "FF UID", memberUid)
                                            Toast.makeText(context, "Copied UID $memberUid", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            ) {
                                Text(
                                    text = memberUid,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanTactical,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    if (idx < roster.lastIndex) {
                            HorizontalDivider(color = SlateOutline.copy(alpha = 0.35f))
                        }
                    }
                }

                if (isMySquad && showEditStatus) {
                    SquadCardRosterEditFooter(
                        canEditRoster = canEditRoster,
                        onEditRosterClick = onEditRosterClick
                    )
                }
            }
        }
    }
}

@Composable
private fun SquadCardRosterEditFooter(
    canEditRoster: Boolean,
    onEditRosterClick: (() -> Unit)?
) {
    HorizontalDivider(color = SlateOutline.copy(alpha = 0.55f))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(SlateSurface)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        if (canEditRoster && onEditRosterClick != null) {
            OutlinedButton(
                onClick = onEditRosterClick,
                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("squad_card_edit_roster_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Free Fire Name and UID",
                    tint = CyberGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "নাম ও FF UID এডিট করুন (১০ মি. আগে পর্যন্ত)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = CyberGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ম্যাচের ১০ মিনিট আগে নাম ও UID লক করা হয়েছে",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun RoomRosterDashboardDialog(
    tournament: TournamentEntity,
    registrations: List<RegistrationEntity>,
    currentUserAuthUid: String,
    onDismiss: () -> Unit,
    onUpdateRoster: (String, String, List<String>, List<String>) -> Unit = { _, _, _, _ -> }
) {
    var searchQuery by remember { mutableStateOf("") }
    var editRosterTarget by remember(tournament.id) { mutableStateOf<RegistrationEntity?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tournament.id) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val canEditRoster = remember(tournament, nowMs) {
        FlcoRepository.canEditRegistrationRoster(tournament, nowMs)
    }

    val sorted = remember(registrations, searchQuery) {
        registrations
            .filter { FlcoRepository.registrationMatchesQuery(it, searchQuery) }
            .sortedBy { it.slotNumber }
    }
    val teamLabel = remember(tournament.mode) {
        when (FlcoRepository.requiredTeamSizeForMode(tournament.mode)) {
            4 -> "Squad (4 Players)"
            2 -> "Duo (2 Players)"
            else -> "Solo (1 Player)"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Column {
                Text("Room Roster Dashboard", style = MaterialTheme.typography.titleLarge, color = CyberGold)
                Text(
                    text = (if (tournament.roomSerialNumber > 0) "Room #${tournament.roomSerialNumber} • " else "") +
                        "${tournament.title} • $teamLabel • ${registrations.size}/${tournament.maxSlots} Joined",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search FF Name, FF UID, or Slot") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("roster_dialog_search_input")
                )

                if (sorted.isEmpty()) {
                    Text(
                        text = if (registrations.isEmpty()) {
                            "No squads/players have joined this room yet."
                        } else {
                            "No squad matches \"$searchQuery\"."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    sorted.forEachIndexed { index, reg ->
                        val isMySquad = reg.authUid == currentUserAuthUid
                        RoomRosterSquadCard(
                            registration = reg,
                            isMySquad = isMySquad,
                            modeLabel = tournament.mode,
                            fallbackNumber = index + 1,
                            canEditRoster = isMySquad && canEditRoster,
                            showEditStatus = isMySquad,
                            onEditRosterClick = { editRosterTarget = reg }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)
            ) {
                Text("Close")
            }
        }
    )

    editRosterTarget?.let { reg ->
        EditRegistrationRosterDialog(
            tournament = tournament,
            registration = reg,
            onDismiss = { editRosterTarget = null },
            onSaveRoster = { ign, ffUid, mateUids, mateNames ->
                onUpdateRoster(ign, ffUid, mateUids, mateNames)
                editRosterTarget = null
            }
        )
    }
}

@Composable
fun MyMatchesScreen(
    currentUser: UserEntity,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    roomRosterRegistrations: List<RegistrationEntity>,
    selectedDashboardTournamentId: String?,
    onSelectDashboardTournament: (String?) -> Unit,
    onUpdateRoster: (String, String, String, List<String>, List<String>) -> Unit = { _, _, _, _, _ -> }
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = My Joined, 1 = Room Dashboard
    var selectedRoom by remember { mutableStateOf<Pair<TournamentEntity, RegistrationEntity>?>(null) }
    var editRosterTarget by remember { mutableStateOf<Pair<TournamentEntity, RegistrationEntity>?>(null) }
    var rosterSearch by remember { mutableStateOf("") }

    val activeDashboardTournament = remember(tournaments, userRegistrations, selectedDashboardTournamentId) {
        tournaments.firstOrNull { it.id == selectedDashboardTournamentId }
            ?: userRegistrations.firstNotNullOfOrNull { reg -> tournaments.firstOrNull { it.id == reg.tournamentId } }
            ?: tournaments.firstOrNull()
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (subTab == 0) "My Joined Matches" else "Room Roster Dashboard",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = if (subTab == 0) {
                    "Check your squad numbers, teammates, Room IDs, and match winnings."
                } else {
                    "Live Squad/Slot list with every player's Free Fire Name & UID."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    leadingIcon = { Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("My Joined (${userRegistrations.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmberOrange,
                        selectedLabelColor = TextPrimary,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("matches_subtab_joined")
                )
                FilterChip(
                    selected = subTab == 1,
                    onClick = {
                        subTab = 1
                        if (activeDashboardTournament != null && selectedDashboardTournamentId != activeDashboardTournament.id) {
                            onSelectDashboardTournament(activeDashboardTournament.id)
                        }
                    },
                    leadingIcon = { Icon(Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Room Dashboard") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGold,
                        selectedLabelColor = InkDark,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("matches_subtab_dashboard")
                )
            }
        }

        if (subTab == 0) {
            if (userRegistrations.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = "No Matches Joined Yet",
                        subtitle = "Join a Free Fire tournament from the Arena tab to get your Room ID & squad slot."
                    )
                }
            } else {
                items(userRegistrations, key = { it.id }) { reg ->
                    val tournament = tournaments.firstOrNull { it.id == reg.tournamentId }
                    if (tournament != null) {
                        val roster = remember(reg) { reg.rosterMembers() }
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
                                    Text(
                                        text = tournament.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusBadge(status = tournament.status)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = (if (tournament.roomSerialNumber > 0) "Room #${tournament.roomSerialNumber} • " else "") +
                                        "${tournament.mode} • ${tournament.mapName} • ${tournament.matchTimeText}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                val targetStartMs = remember(tournament.id, tournament.matchStartEpochMs, tournament.matchTimeText, tournament.createdAt) {
                                    FlcoRepository.resolveMatchStartEpochMs(
                                        matchStartEpochMs = tournament.matchStartEpochMs,
                                        matchTimeText = tournament.matchTimeText,
                                        anchorEpochMs = tournament.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                                    )
                                }
                                if (tournament.status == TournamentStatus.UPCOMING && targetStartMs > 0L) {
                                    val remMs = (targetStartMs - nowMs).coerceAtLeast(0L)
                                    val timerText = if (remMs > 0L) {
                                        val parts = FlcoRepository.formatCountdownParts(remMs)
                                        "Starts in ${parts.firstValue} : ${parts.secondValue} : ${parts.thirdValue}"
                                    } else {
                                        "Starting now — check Room ID"
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        color = NeonEmeraldContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Schedule, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = timerText,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NeonEmerald
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MetricBox(
                                        label = if (reg.teamSize > 1) "SQUAD (${reg.teamSize}P)" else "SLOT",
                                        value = "#${reg.slotNumber}",
                                        accent = CyberGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricBox("KILLS", "${reg.killsAwarded}", CyanTactical, Modifier.weight(1f))
                                    MetricBox("WON", "৳${reg.prizeWon.toInt()}", NeonEmerald, Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                val canEditRoster = FlcoRepository.canEditRegistrationRoster(tournament, nowMs)
                                Surface(
                                    color = SlateSurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, SlateOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "YOUR REGISTERED ROSTER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanTactical
                                        )
                                        roster.forEach { member ->
                                            Text(
                                                text = "${member.number}. ${member.name} (FF: ${member.ffUid})",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        if (canEditRoster) {
                                            OutlinedButton(
                                                onClick = { editRosterTarget = tournament to reg },
                                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.75f)),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(48.dp)
                                                    .testTag("joined_match_edit_roster_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit Free Fire Name and UID",
                                                    tint = CyberGold,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "নাম ও FF UID এডিট করুন (১০ মি. আগে পর্যন্ত)",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CyberGold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(top = 2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = null,
                                                    tint = TextMuted,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = "ম্যাচের ১০ মিনিট আগে নাম ও UID লক হয়েছে",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { selectedRoom = tournament to reg },
                                        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1.2f).height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Key, contentDescription = null, tint = CyberGold, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Room ID", color = CyberGold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onSelectDashboardTournament(tournament.id)
                                            subTab = 1
                                        },
                                        border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.6f)),
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Groups, contentDescription = null, tint = CyanTactical, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Roster", color = CyanTactical)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (tournaments.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = "No Rooms Available",
                        subtitle = "Tournament rooms will appear here once Admin creates a match."
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tournaments.forEach { tour ->
                            val isSelected = activeDashboardTournament?.id == tour.id
                            val modeTag = when (FlcoRepository.requiredTeamSizeForMode(tour.mode)) {
                                4 -> "Squad"
                                2 -> "Duo"
                                else -> "Solo"
                            }
                            val serialLabel = if (tour.roomSerialNumber > 0) "#${tour.roomSerialNumber} " else ""
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onSelectDashboardTournament(tour.id)
                                    rosterSearch = ""
                                },
                                label = { Text("${serialLabel}${tour.title} ($modeTag • ${tour.joinedCount}/${tour.maxSlots})") },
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

                activeDashboardTournament?.let { tour ->
                    item {
                        val teamReq = FlcoRepository.requiredTeamSizeForMode(tour.mode)
                        val modeDesc = when (teamReq) {
                            4 -> "Squad (4 Players per Squad)"
                            2 -> "Duo (2 Players per Duo)"
                            else -> "Solo (1 Player per Slot)"
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (tour.roomSerialNumber > 0) "Room #${tour.roomSerialNumber} • ${tour.title}" else tour.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CyberGold
                                )
                                Text(
                                    text = "${tour.mode} ($modeDesc) • ${tour.mapName} • ${tour.joinedCount}/${tour.maxSlots} Joined",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                OutlinedTextField(
                                    value = rosterSearch,
                                    onValueChange = { rosterSearch = it },
                                    label = { Text("Search FF Name or FF UID in this room") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                                    singleLine = true,
                                    colors = flcoFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("dashboard_roster_search_input")
                                )
                            }
                        }
                    }

                    val filteredRoster = roomRosterRegistrations
                        .filter { it.tournamentId == tour.id }
                        .filter { FlcoRepository.registrationMatchesQuery(it, rosterSearch) }
                        .sortedBy { it.slotNumber }

                    if (filteredRoster.isEmpty()) {
                        item {
                            EmptyArenaCard(
                                title = if (roomRosterRegistrations.isEmpty()) "No Squads Joined Yet" else "No Matching Squad",
                                subtitle = if (roomRosterRegistrations.isEmpty()) {
                                    "Registered Squad/Slot numbers and Free Fire names will appear live here."
                                } else {
                                    "No registered player matched \"$rosterSearch\"."
                                }
                            )
                        }
                    } else {
                        val canEditTourRoster = FlcoRepository.canEditRegistrationRoster(tour, nowMs)
                        itemsIndexed(filteredRoster, key = { _, reg -> reg.id }) { index, reg ->
                            val isMySquad = reg.authUid == currentUser.authUid
                            RoomRosterSquadCard(
                                registration = reg,
                                isMySquad = isMySquad,
                                modeLabel = tour.mode,
                                fallbackNumber = index + 1,
                                canEditRoster = isMySquad && canEditTourRoster,
                                showEditStatus = isMySquad,
                                onEditRosterClick = { editRosterTarget = tour to reg }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedRoom?.let { (t, r) ->
        RoomCredentialsDialog(tournament = t, registration = r, onDismiss = { selectedRoom = null })
    }

    editRosterTarget?.let { (t, r) ->
        EditRegistrationRosterDialog(
            tournament = t,
            registration = r,
            onDismiss = { editRosterTarget = null },
            onSaveRoster = { ign, ffUid, mateUids, mateNames ->
                onUpdateRoster(t.id, ign, ffUid, mateUids, mateNames)
                editRosterTarget = null
            }
        )
    }
}

@Composable
fun EmptyArenaCard(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun readClipboardText(context: Context): String? {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    val text = clip.getItemAt(0).coerceToText(context)?.toString()
    return text?.takeIf { it.isNotBlank() }
}

@Composable
fun PasteIconButton(
    onPaste: (String) -> Unit,
    tint: Color = CyberGold,
    contentDescription: String = "Paste"
) {
    val context = LocalContext.current
    IconButton(
        onClick = {
            val clipText = readClipboardText(context)
            if (clipText != null) {
                onPaste(clipText)
            } else {
                Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        Icon(
            imageVector = Icons.Default.ContentPaste,
            contentDescription = contentDescription,
            tint = tint
        )
    }
}

fun sanitizePasswordInput(current: String, incoming: String): String {
    val noNewlines = incoming.replace("\r", "").replace("\n", "")
    if (noNewlines.length <= 10) return noNewlines
    val isPaste = noNewlines.length - current.length > 1 || current.isEmpty()
    return if (isPaste) {
        noNewlines.trim().take(10)
    } else {
        current
    }
}

fun sanitizeDigitsInput(incoming: String, maxLen: Int): String {
    return incoming.filter { it.isDigit() }.take(maxLen)
}

fun sanitizePhonePaste(incoming: String): String {
    val cleaned = incoming.replace("\r", "").replace("\n", "").trim()
    val noPrefix = if (cleaned.startsWith("+88")) cleaned.removePrefix("+88") else cleaned
    return noPrefix.replace(" ", "").replace("-", "")
}
