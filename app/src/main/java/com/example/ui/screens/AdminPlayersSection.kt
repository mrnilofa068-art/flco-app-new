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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.RegistrationEntity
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
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.PlayerNameWithProBadge
import com.example.util.PlayerProfileAvatar

@Composable
internal fun AdminUsersTab(
    users: List<UserEntity>,
    allRegistrations: List<RegistrationEntity>,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onAdjustWallet: (String, String, String, Boolean, String) -> Unit,
    onSetPlayerBanStatus: (String, String, Boolean, String) -> Unit,
    onBanByUserIdInput: (String, Boolean, String) -> Unit,
    showSegmentedHeader: Boolean = true
) {
    var walletTarget by remember { mutableStateOf<UserEntity?>(null) }
    var banTarget by remember { mutableStateOf<UserEntity?>(null) }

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
        if (showSegmentedHeader) {
            item {
                AdminSegmentedBar(
                    items = listOf(
                        AdminSegmentItem("Players", users.size, CyanTactical),
                        AdminSegmentItem("Anti-Hack Ban", bannedCount, CrimsonAlert)
                    ),
                    selectedIndex = subTab,
                    onSelect = onSubTabChange
                )
            }
        }

        if (subTab == 1) {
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
        } else {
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
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PlayerProfileAvatar(
                                        profileImageBase64 = user.profileImageBase64,
                                        fallbackName = user.playerName,
                                        size = 42.dp,
                                        showProBadge = user.proBadgeEnabled,
                                        badgeSize = 15.dp
                                    )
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
                                        PlayerNameWithProBadge(
                                            name = "${user.playerName} (FF: ${user.ffUid})",
                                            proBadgeEnabled = user.proBadgeEnabled,
                                            textStyle = MaterialTheme.typography.titleMedium,
                                            textColor = TextPrimary,
                                            badgeSize = 17.dp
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
                                    modifier = Modifier.weight(1f).height(48.dp)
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
                                        modifier = Modifier.weight(1f).height(48.dp)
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
                                        modifier = Modifier.weight(1f).height(48.dp)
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
}
