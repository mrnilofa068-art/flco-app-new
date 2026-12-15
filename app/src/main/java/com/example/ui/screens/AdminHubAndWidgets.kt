package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminConfig
import com.example.data.local.PromoBannerEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.local.VerifiedPaymentTokenEntity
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
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

internal data class AdminSegmentItem(
    val title: String,
    val badgeCount: Int? = null,
    val accent: Color = EmberOrangeBright
)

@Composable
internal fun AdminSegmentedBar(
    items: List<AdminSegmentItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Surface(
                    color = if (selected) item.accent.copy(alpha = 0.2f) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    border = if (selected) BorderStroke(1.dp, item.accent.copy(alpha = 0.75f)) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(index) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) item.accent else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.badgeCount != null && item.badgeCount > 0) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Surface(
                                color = if (selected) item.accent else SlateSurfaceElevated,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "${item.badgeCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) InkDark else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminOverviewTab(
    tournaments: List<TournamentEntity>,
    allUsers: List<UserEntity>,
    allTransactions: List<WalletTransactionEntity>,
    paymentTokens: List<VerifiedPaymentTokenEntity>,
    promoBanners: List<PromoBannerEntity>,
    adminConfig: AdminConfig,
    pendingRequestsCount: Int,
    onCreateMatchClick: () -> Unit,
    onNavigate: (tabIndex: Int, subTabIndex: Int) -> Unit
) {
    val liveMatchesCount = remember(tournaments) {
        tournaments.count { it.status == TournamentStatus.LIVE }
    }
    val upcomingMatchesCount = remember(tournaments) {
        tournaments.count { it.status == TournamentStatus.UPCOMING }
    }
    val readyTokensCount = remember(paymentTokens) {
        paymentTokens.count { !it.isClaimed }
    }
    val activeAdsCount = remember(promoBanners) {
        promoBanners.count { it.active }
    }
    val bannedUsersCount = remember(allUsers) {
        allUsers.count { it.banned }
    }
    val totalPlayerWallet = remember(allUsers) {
        allUsers.sumOf { it.walletBalance }.toInt()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    SlateSurfaceElevated,
                                    SlateSurface,
                                    EmberOrangeContainer.copy(alpha = 0.35f)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ESPORTS COMMAND OVERVIEW",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = CyberGold
                                )
                                Text(
                                    text = "Operator Console",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = adminConfig.adminEmail,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = NeonEmeraldContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(NeonEmerald)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "LIVE SYNC",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonEmerald
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricBox("PLAYERS", "${allUsers.size}", CyanTactical, Modifier.weight(1f))
                            MetricBox("MATCHES", "${tournaments.size}", CyberGold, Modifier.weight(1f))
                            MetricBox("PENDING", "$pendingRequestsCount", CrimsonAlert, Modifier.weight(1f))
                            MetricBox("WALLETS", "৳$totalPlayerWallet", NeonEmerald, Modifier.weight(1.15f))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onCreateMatchClick,
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create Match", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onNavigate(1, 1) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberGold,
                                    contentColor = InkDark
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Winner Lookup", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (pendingRequestsCount > 0) {
            item {
                Surface(
                    color = CrimsonContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigate(2, 0) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = CrimsonAlert,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "$pendingRequestsCount Wallet Request(s) Pending",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tap to approve or reject deposit & withdraw requests",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Queue",
                            tint = CrimsonAlert
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Quick Command Shortcuts",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminCommandTile(
                        title = "Tournaments",
                        subtitle = "$liveMatchesCount Live • $upcomingMatchesCount Upcoming",
                        icon = Icons.Default.EmojiEvents,
                        accent = CyberGold,
                        onClick = { onNavigate(1, 0) },
                        modifier = Modifier.weight(1f)
                    )
                    AdminCommandTile(
                        title = "Wallet Queue",
                        subtitle = "$pendingRequestsCount Pending Review",
                        icon = Icons.Default.AccountBalanceWallet,
                        accent = if (pendingRequestsCount > 0) CrimsonAlert else NeonEmerald,
                        badge = pendingRequestsCount.takeIf { it > 0 },
                        onClick = { onNavigate(2, 0) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminCommandTile(
                        title = "Auto-TrxID",
                        subtitle = "$readyTokensCount Ready Tokens",
                        icon = Icons.Default.Bolt,
                        accent = CyanTactical,
                        badge = readyTokensCount.takeIf { it > 0 },
                        onClick = { onNavigate(2, 1) },
                        modifier = Modifier.weight(1f)
                    )
                    AdminCommandTile(
                        title = "Pay Numbers",
                        subtitle = "bKash • Nagad • Rocket",
                        icon = Icons.Default.Payments,
                        accent = CyberGold,
                        onClick = { onNavigate(2, 2) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminCommandTile(
                        title = "Players List",
                        subtitle = "${allUsers.size} Total Accounts",
                        icon = Icons.Default.People,
                        accent = CyanTactical,
                        onClick = { onNavigate(3, 0) },
                        modifier = Modifier.weight(1f)
                    )
                    AdminCommandTile(
                        title = "Anti-Hack Ban",
                        subtitle = "$bannedUsersCount Banned IDs",
                        icon = Icons.Default.Shield,
                        accent = CrimsonAlert,
                        onClick = { onNavigate(3, 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminCommandTile(
                        title = "Promo Ads",
                        subtitle = "$activeAdsCount Active Banners",
                        icon = Icons.Default.Campaign,
                        accent = EmberOrangeBright,
                        badge = activeAdsCount.takeIf { it > 0 },
                        onClick = { onNavigate(4, 0) },
                        modifier = Modifier.weight(1f)
                    )
                    AdminCommandTile(
                        title = "Support & Links",
                        subtitle = "Telegram • Video Guides",
                        icon = Icons.Default.SupportAgent,
                        accent = NeonEmerald,
                        onClick = { onNavigate(4, 1) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (tournaments.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Matches",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmberOrangeBright,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigate(1, 0) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            tournaments.take(3).forEach { tour ->
                item(key = "hub_tour_${tour.id}") {
                    Surface(
                        color = SlateSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigate(1, 0) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = (if (tour.roomSerialNumber > 0) "#${tour.roomSerialNumber} • " else "") + tour.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${tour.mode} • Entry ৳${tour.entryFee.toInt()} • Prize ৳${tour.prizePool.toInt()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            StatusBadge(status = tour.status)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AdminCommandTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    badge: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                if (badge != null && badge > 0) {
                    Surface(
                        color = accent,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "$badge",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
