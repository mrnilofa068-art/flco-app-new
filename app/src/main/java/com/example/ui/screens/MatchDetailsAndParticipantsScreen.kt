package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.BroadcastStatus
import com.example.data.local.PlayerPublicAppearance
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.repository.FlcoRepository
import com.example.ui.theme.BroadcastLiveRed
import com.example.ui.theme.BroadcastReadyCyan
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ProBadgeBlack
import com.example.ui.theme.ProBadgeGold
import com.example.ui.theme.ProBadgeGoldBright
import com.example.util.observeTapSound
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailsDialog(
    tournament: TournamentEntity,
    userRegistration: RegistrationEntity? = null,
    registrations: List<RegistrationEntity> = emptyList(),
    playerAppearancesByUid: Map<String, PlayerPublicAppearance> = emptyMap(),
    currentUserAuthUid: String = "",
    onDismiss: () -> Unit,
    onJoinClick: () -> Unit = {},
    onViewRoomClick: (RegistrationEntity) -> Unit = {},
    onRefreshParticipants: () -> Unit = {},
    onViewRoster: () -> Unit = {},
    onUpdateRoster: (String, String, List<String>, List<String>, String?) -> Unit = { _, _, _, _, _ -> }
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var showParticipants by remember(tournament.id) { mutableStateOf(false) }
    var searchQuery by remember(tournament.id) { mutableStateOf("") }
    var editRosterTarget by remember(tournament.id) { mutableStateOf<RegistrationEntity?>(null) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(tournament.id) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val sortedParticipants = remember(registrations, searchQuery) {
        registrations
            .filter { FlcoRepository.registrationMatchesQuery(it, searchQuery) }
            .sortedWith(
                compareBy<RegistrationEntity> { if (it.slotNumber > 0) it.slotNumber else Int.MAX_VALUE }
                    .thenBy { it.createdAt?.seconds ?: 0L }
            )
    }

    val joinedCount = maxOf(tournament.joinedCount, registrations.size)
    val maxSlots = tournament.maxSlots.coerceAtLeast(1)
    val spotsAvailable = (maxSlots - joinedCount).coerceAtLeast(0)
    val isFull = spotsAvailable == 0
    val isCompleted = tournament.status == TournamentStatus.COMPLETED
    val isLive = tournament.status == TournamentStatus.LIVE
    val teamReq = remember(tournament.mode) { FlcoRepository.requiredTeamSizeForMode(tournament.mode) }
    val modeLabel = when (teamReq) {
        4 -> "Squad"
        2 -> "Duo"
        else -> "Solo"
    }

    val targetStartMs = remember(tournament.id, tournament.matchStartEpochMs, tournament.matchTimeText, tournament.createdAt) {
        FlcoRepository.resolveMatchStartEpochMs(
            matchStartEpochMs = tournament.matchStartEpochMs,
            matchTimeText = tournament.matchTimeText,
            anchorEpochMs = tournament.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        )
    }
    val remainingMs = if (targetStartMs > 0L) (targetStartMs - nowMs).coerceAtLeast(0L) else 0L
    val isUrgentCountdown = !isCompleted && !isLive && targetStartMs > 0L && remainingMs in 1L..300_000L
    val canEditRoster = remember(tournament, nowMs) {
        FlcoRepository.canEditRegistrationRoster(tournament, nowMs)
    }

    val footerBannerBg = when {
        isCompleted -> SlateSurfaceHighlight
        isLive || isFull -> CrimsonAlert
        isUrgentCountdown -> EmberOrange
        else -> Color(0xFF28B446)
    }
    val footerBannerFg = Color.White

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)

        Scaffold(
            modifier = Modifier.observeTapSound(),
            containerColor = ObsidianBg,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SlateSurface,
                        titleContentColor = TextPrimary
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("match_details_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "Join the Battle",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = (if (tournament.roomSerialNumber > 0) "Match #${tournament.roomSerialNumber} • " else "") +
                                    "${tournament.mode} • ${tournament.mapName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanTactical,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                )
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Countdown & Spots Strip (Matches Reference Screenshot)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(footerBannerBg)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = footerBannerFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val countdownLabel = when {
                                isCompleted -> "Match Ended"
                                isLive -> "Match Live"
                                targetStartMs > 0L && remainingMs > 0L -> {
                                    val parts = FlcoRepository.formatCountdownParts(remainingMs)
                                    "${parts.firstValue}: ${parts.secondValue}: ${parts.thirdValue}"
                                }
                                targetStartMs > 0L -> "Starting Now"
                                else -> tournament.matchTimeText
                            }
                            Text(
                                text = countdownLabel,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge,
                                color = footerBannerFg
                            )
                        }
                        Text(
                            text = when {
                                isCompleted -> "Completed"
                                isFull -> "Room Full"
                                else -> "$spotsAvailable Spots available"
                            },
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = footerBannerFg
                        )
                    }

                    // Bottom Full-Width JOIN / JOINED Button
                    Surface(
                        color = when {
                            userRegistration != null -> NeonEmerald
                            isCompleted || isFull -> SlateSurfaceHighlight
                            else -> Color(0xFFF6EA2E)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clickable(enabled = userRegistration != null || (!isFull && !isCompleted)) {
                                if (userRegistration != null) {
                                    onViewRoomClick(userRegistration)
                                } else {
                                    onJoinClick()
                                }
                            }
                            .testTag("match_details_bottom_join_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (userRegistration != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = InkDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "JOINED (SLOT #${userRegistration.slotNumber}) • VIEW ROOM ID",
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = InkDark,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = when {
                                        isCompleted -> "ENDED"
                                        isFull -> "CLOSED"
                                        else -> "J O I N"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isCompleted || isFull) TextMuted else InkDark,
                                    letterSpacing = 2.sp
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Match Summary Card
                item(key = "summary") {
                    Surface(
                        color = SlateSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = tournament.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Schedule: ${tournament.matchTimeText} • Type: $modeLabel • Slots: $joinedCount/$maxSlots",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetricBox("PRIZE POOL", "৳${tournament.prizePool.toInt()}", NeonEmerald, Modifier.weight(1f))
                                MetricBox("PER KILL", "৳${tournament.perKillReward.toInt()}", CyanTactical, Modifier.weight(1f))
                                MetricBox(
                                    "ENTRY",
                                    if (tournament.entryFee <= 0) "FREE" else "৳${tournament.entryFee.toInt()}",
                                    CyberGold,
                                    Modifier.weight(1f)
                                )
                            }
                            if (tournament.broadcastStatus != BroadcastStatus.OFFLINE || tournament.liveStreamUrl.isNotBlank()) {
                                val bAccent = if (tournament.broadcastStatus == BroadcastStatus.LIVE) {
                                    BroadcastLiveRed
                                } else {
                                    BroadcastReadyCyan
                                }
                                Surface(
                                    color = SlateSurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, bAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Broadcast Feed Prep: ${tournament.broadcastStatus}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = bAccent
                                        )
                                        if (tournament.liveStreamUrl.isNotBlank()) {
                                            Text(
                                                text = "Stream URL: ${tournament.liveStreamUrl}",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Rules Box
                item(key = "rules") {
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "MATCH RULES & PRIZE BREAKDOWN",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = CyanTactical
                            )
                            HorizontalDivider(color = SlateOutline.copy(alpha = 0.6f))
                            Text(
                                text = tournament.rulesSummary.ifBlank {
                                    "Standard Fair-Play Tournament Rules apply. No teaming, hacks, or emulators unless specified. Room ID & Password release 4-5 mins before match start."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                // VIEW PARTICIPANTS Pill Button Directly Below Rules (Matches Screenshot 1)
                item(key = "view_participants_btn") {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (showParticipants) CyberGold.copy(alpha = 0.8f) else Color(0xFF9F86D9)
                            ),
                            color = Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = if (showParticipants) {
                                            listOf(Color(0xFF534085), Color(0xFF7B57B5))
                                        } else {
                                            listOf(Color(0xFF5C4590), Color(0xFF755BA8))
                                        }
                                    )
                                )
                                .clickable {
                                    val nextState = !showParticipants
                                    showParticipants = nextState
                                    if (nextState) {
                                        onRefreshParticipants()
                                        coroutineScope.launch {
                                            delay(120L)
                                            listState.animateScrollToItem(3)
                                        }
                                    }
                                    onViewRoster()
                                }
                                .testTag("view_participants_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (showParticipants) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "View Participants",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (showParticipants) {
                                        "HIDE PARTICIPANTS ($joinedCount)"
                                    } else {
                                        "VIEW PARTICIPANTS ($joinedCount)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 0.7.sp
                                )
                            }
                        }
                    }
                }

                // Participants Header & Search (Revealed When Clicking VIEW PARTICIPANTS — Screenshot 2)
                if (showParticipants) {
                    item(key = "participants_header") {
                        AnimatedVisibility(
                            visible = showParticipants,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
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
                                            tint = CyberGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Participants",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CyberGold
                                        )
                                        Surface(
                                            color = CyberGoldContainer,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = "${registrations.size}/$maxSlots",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            onRefreshParticipants()
                                            Toast.makeText(
                                                context,
                                                "পার্টিসিপেন্ট লিস্ট রিফ্রেশ হয়েছে",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier.testTag("participants_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Refresh Participants",
                                            tint = CyberGold
                                        )
                                    }
                                }

                                if (registrations.isNotEmpty()) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        label = { Text("খুঁজুন: Game Name বা Free Fire UID") },
                                        leadingIcon = {
                                            Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary)
                                        },
                                        singleLine = true,
                                        colors = flcoFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("participants_search_input")
                                    )
                                }
                            }
                        }
                    }

                    if (FlcoRepository.isProLegendMode(tournament.mode) &&
                        sortedParticipants.any { it.teamShortName.isNotBlank() }
                    ) {
                        item(key = "pro_legend_scoreboard") {
                            val scoreboardTeams = sortedParticipants.sortedWith(
                                compareBy<RegistrationEntity> {
                                    if (it.teamRanking > 0) it.teamRanking else Int.MAX_VALUE
                                }.thenByDescending { it.computedTotalPoints() }
                                    .thenBy { it.slotNumber }
                            )
                            Surface(
                                color = SlateSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "PRO LEGEND SCOREBOARD",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberGold
                                    )
                                    scoreboardTeams.forEach { teamReg ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (teamReg.teamRanking > 0) "#${teamReg.teamRanking}" else "S${teamReg.slotNumber}",
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyberGold
                                                )
                                                Surface(
                                                    color = ProBadgeBlack,
                                                    shape = RoundedCornerShape(4.dp),
                                                    border = BorderStroke(1.dp, ProBadgeGold)
                                                ) {
                                                    Text(
                                                        text = teamReg.teamShortName.ifBlank { "T${teamReg.slotNumber}" },
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ProBadgeGoldBright,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                                Text(
                                                    text = teamReg.teamFullName.ifBlank { teamReg.inGameName },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "${teamReg.killsAwarded}K • ${teamReg.placementPoints}P • ${teamReg.computedTotalPoints()}PTS",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanTactical
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (sortedParticipants.isEmpty()) {
                        item(key = "participants_empty") {
                            Surface(
                                color = SlateSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, SlateOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (registrations.isEmpty()) {
                                        "এখনো কোনো প্লেয়ার বা টিম জয়েন করেনি। প্রথম হিসেবে জয়েন করুন!"
                                    } else {
                                        "\"$searchQuery\" এর সাথে কোনো প্লেয়ার বা টিম মেলেনি।"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = sortedParticipants,
                            key = { _, reg -> reg.id }
                        ) { index, reg ->
                            val isMySquad = reg.authUid == currentUserAuthUid
                            RoomRosterSquadCard(
                                registration = reg,
                                isMySquad = isMySquad,
                                modeLabel = tournament.mode,
                                fallbackNumber = index + 1,
                                playerAppearancesByUid = playerAppearancesByUid,
                                canEditRoster = isMySquad && canEditRoster,
                                showEditStatus = isMySquad,
                                onEditRosterClick = { editRosterTarget = reg }
                            )
                        }
                    }
                }
            }
        }
    }

    editRosterTarget?.let { reg ->
        EditRegistrationRosterDialog(
            tournament = tournament,
            registration = reg,
            onDismiss = { editRosterTarget = null },
            onSaveRoster = { ign, ffUid, mateUids, mateNames, logoUrl ->
                onUpdateRoster(ign, ffUid, mateUids, mateNames, logoUrl)
                editRosterTarget = null
            }
        )
    }
}
