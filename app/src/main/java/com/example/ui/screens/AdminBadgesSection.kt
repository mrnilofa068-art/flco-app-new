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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BadgeActionType
import com.example.data.local.BadgeAuditLogEntity
import com.example.data.local.UserEntity
import com.example.data.repository.FlcoRepository
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ProBadgeBlack
import com.example.ui.theme.ProBadgeGold
import com.example.ui.theme.ProBadgeGoldBright
import com.example.ui.theme.ProBadgeRed
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FalcoProBadge
import com.example.util.PlayerNameWithProBadge
import com.example.util.PlayerProfileAvatar
import com.example.util.observeTapSound
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun AdminBadgesSection(
    users: List<UserEntity>,
    badgeAuditLogs: List<BadgeAuditLogEntity>,
    isBusy: Boolean,
    onSetProBadge: (targetAuthUid: String, grantBadge: Boolean, reason: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by rememberSaveable { mutableIntStateOf(0) } // 0 = All Players, 1 = PRO Holders
    var pendingActionTarget by remember { mutableStateOf<Pair<UserEntity, Boolean>?>(null) }

    val proHoldersCount = remember(users) { users.count { it.proBadgeEnabled } }
    val filteredUsers = remember(users, searchQuery, filterMode) {
        val q = searchQuery.trim().lowercase()
        val normId = FlcoRepository.normalizeUserIdInput(searchQuery.trim())
        users.filter { user ->
            val matchesFilter = when (filterMode) {
                1 -> user.proBadgeEnabled
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                user.playerName.lowercase().contains(q) ||
                user.userId.lowercase().contains(q) ||
                user.ffUid.lowercase().contains(q) ||
                user.email.lowercase().contains(q) ||
                (normId != null && user.userId == normId)
            matchesFilter && matchesQuery
        }.sortedWith(
            compareByDescending<UserEntity> { it.proBadgeEnabled }
                .thenBy { it.sequenceNumber }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ProBadgeGold.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FalcoProBadge(size = 34.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FALCO PRO Badge Control",
                                style = MaterialTheme.typography.titleLarge,
                                color = ProBadgeGoldBright
                            )
                            Text(
                                text = "Grant or revoke the PRO badge for any player. Participating in PRO LEGEND does not grant this badge.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricBox("PRO HOLDERS", "$proHoldersCount", ProBadgeGoldBright, Modifier.weight(1f))
                        MetricBox("TOTAL PLAYERS", "${users.size}", CyanTactical, Modifier.weight(1f))
                        MetricBox("AUDIT LOGS", "${badgeAuditLogs.size}", NeonEmerald, Modifier.weight(1f))
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search by Player Name, User ID, or FF UID") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyberGold) },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_badges_search_input")
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filterMode == 0,
                            onClick = { filterMode = 0 },
                            label = { Text("All Players (${users.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrange,
                                selectedLabelColor = TextPrimary
                            )
                        )
                        FilterChip(
                            selected = filterMode == 1,
                            onClick = { filterMode = 1 },
                            label = { Text("PRO Holders ($proHoldersCount)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ProBadgeGold,
                                selectedLabelColor = InkDark
                            )
                        )
                    }
                }
            }
        }

        if (filteredUsers.isEmpty()) {
            item {
                EmptyArenaCard(
                    title = if (filterMode == 1) "No PRO Badge Holders Yet" else "No Matching Players",
                    subtitle = if (filterMode == 1) {
                        "Switch to All Players to search and grant the FALCO PRO badge."
                    } else {
                        "Try searching by player username, 10-digit User ID, or Free Fire UID."
                    }
                )
            }
        } else {
            items(filteredUsers, key = { it.authUid.ifBlank { it.userId } }) { user ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (user.proBadgeEnabled) ProBadgeGold.copy(alpha = 0.8f) else SlateOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PlayerProfileAvatar(
                                profileImageBase64 = user.profileImageBase64,
                                fallbackName = user.playerName,
                                size = 46.dp,
                                showProBadge = user.proBadgeEnabled,
                                badgeSize = 16.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                PlayerNameWithProBadge(
                                    name = user.playerName,
                                    proBadgeEnabled = user.proBadgeEnabled,
                                    textStyle = MaterialTheme.typography.titleMedium,
                                    textColor = TextPrimary,
                                    badgeSize = 18.dp
                                )
                                Text(
                                    text = "ID: ${user.userId} • FF UID: ${user.ffUid}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CyanTactical
                                )
                                Text(
                                    text = "Matches: ${user.matchesPlayed} • Won: ৳${user.totalWon.toInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                if (user.proBadgeEnabled && user.proBadgeGrantedBy.isNotBlank()) {
                                    Text(
                                        text = "Granted by: ${user.proBadgeGrantedBy}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ProBadgeGoldBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                color = if (user.proBadgeEnabled) ProBadgeBlack else SlateSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (user.proBadgeEnabled) ProBadgeGold else SlateOutline
                                )
                            ) {
                                Text(
                                    text = if (user.proBadgeEnabled) "PRO ACTIVE" else "NO BADGE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (user.proBadgeEnabled) ProBadgeGoldBright else TextMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (user.proBadgeEnabled) {
                                OutlinedButton(
                                    onClick = { pendingActionTarget = user to false },
                                    enabled = !isBusy,
                                    border = BorderStroke(1.dp, CrimsonAlert),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_badge_toggle_${user.userId}")
                                ) {
                                    Text("Revoke FALCO PRO Badge", color = CrimsonAlert, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { pendingActionTarget = user to true },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ProBadgeGold,
                                        contentColor = InkDark
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_badge_toggle_${user.userId}")
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Grant FALCO PRO Badge", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SlateOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, tint = CyberGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Badge Assignment History (${badgeAuditLogs.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = CyberGold
                        )
                    }
                    if (badgeAuditLogs.isEmpty()) {
                        Text(
                            text = "No PRO badge grant or revoke actions recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        badgeAuditLogs.take(40).forEachIndexed { idx, log ->
                            val isGranted = log.action == BadgeActionType.GRANTED
                            val dateStr = remember(log.createdAtMillis) {
                                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                                    .format(Date(log.createdAtMillis))
                            }
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    (if (isGranted) NeonEmerald else CrimsonAlert).copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = if (isGranted) NeonEmeraldContainer else CrimsonContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = log.action,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isGranted) NeonEmerald else CrimsonAlert,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = dateStr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    Text(
                                        text = "${log.targetPlayerName} (ID: ${log.targetUserId})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    if (log.reason.isNotBlank()) {
                                        Text(
                                            text = "Reason: ${log.reason}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanTactical
                                        )
                                    }
                                    Text(
                                        text = "Admin: ${log.adminEmail.ifBlank { log.adminAuthUid }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyberGold
                                    )
                                }
                            }
                            if (idx < badgeAuditLogs.take(40).lastIndex) {
                                HorizontalDivider(color = SlateOutline.copy(alpha = 0.25f))
                            }
                        }
                    }
                }
            }
        }
    }

    pendingActionTarget?.let { (targetUser, grantBadge) ->
        var reason by remember(targetUser.authUid, grantBadge) {
            mutableStateOf(
                if (grantBadge) "Verified FALCO PRO Player"
                else "Badge revoked by Admin"
            )
        }
        AlertDialog(
            onDismissRequest = { pendingActionTarget = null },
            modifier = Modifier.observeTapSound(),
            containerColor = SlateSurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FalcoProBadge(size = 24.dp)
                    Text(
                        text = if (grantBadge) "Grant PRO Badge" else "Revoke PRO Badge",
                        color = if (grantBadge) ProBadgeGoldBright else CrimsonAlert
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Player: ${targetUser.playerName} • ID: ${targetUser.userId} (FF: ${targetUser.ffUid})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it.take(140) },
                        label = { Text("Audit Reason / Note") },
                        singleLine = true,
                        colors = flcoFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_badge_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetProBadge(targetUser.authUid, grantBadge, reason.trim())
                        pendingActionTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (grantBadge) ProBadgeGold else ProBadgeRed,
                        contentColor = if (grantBadge) InkDark else TextPrimary
                    ),
                    modifier = Modifier.testTag("admin_badge_confirm_button")
                ) {
                    Text(if (grantBadge) "Confirm Grant" else "Confirm Revoke", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingActionTarget = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
