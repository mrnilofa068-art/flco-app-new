package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AdminDrawerActiveEnd
import com.example.ui.theme.AdminDrawerActiveStart
import com.example.ui.theme.AdminDrawerBadgeBg
import com.example.ui.theme.AdminDrawerBadgeInk
import com.example.ui.theme.AdminDrawerBg
import com.example.ui.theme.AdminDrawerDivider
import com.example.ui.theme.AdminDrawerExitRed
import com.example.ui.theme.AdminDrawerGroupLabel
import com.example.ui.theme.AdminDrawerTextMuted
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.HomeBellInk
import com.example.ui.theme.HomeNoticeOrange
import com.example.ui.theme.HomeSurfaceWhite
import com.example.ui.theme.HomeVioletEnd
import com.example.ui.theme.LeaderboardAvatarBlue
import com.example.ui.theme.LeaderboardAvatarIndigo
import com.example.ui.theme.LeaderboardGoldDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.UpcomingFeeEmerald

internal enum class AdminSection(
    val title: String,
    val groupTitle: String?
) {
    DASHBOARD("Dashboard", null),
    MATCHES("Matches", "Game"),
    PARTICIPANTS("Participants & Result", "Game"),
    USERS("Users", "Players and money"),
    DEPOSITS("Deposits", "Players and money"),
    WITHDRAWALS("Withdrawals", "Players and money"),
    ALL_TRANSACTIONS("All Transactions", "Players and money"),
    AUTO_TRXID("Auto-TrxID", "Players and money"),
    PAY_NUMBERS("Pay Numbers", "Players and money"),
    PRO_BADGES("PRO Badges", "Control & alerts"),
    ANTI_HACK("Anti-Hack Ban", "Control & alerts"),
    PROMO_ADS("Promo Ads", "Control & alerts"),
    SUPPORT_LINKS("Support & Links", "Control & alerts"),
    SECURITY("Security & Keys", "Control & alerts")
}

internal data class AdminDrawerBadgeCounts(
    val pendingDeposits: Int,
    val pendingWithdrawals: Int,
    val readyTokens: Int,
    val proBadgeHolders: Int,
    val bannedUsers: Int,
    val activeAds: Int
)

private data class AdminDrawerEntry(
    val section: AdminSection,
    val icon: ImageVector,
    val iconTint: Color,
    val badgeCount: Int = 0,
    val testTagName: String? = null
)

@Composable
internal fun AdminDrawerSheetContent(
    selectedSection: AdminSection,
    adminEmail: String,
    badges: AdminDrawerBadgeCounts,
    onSelectSection: (AdminSection) -> Unit,
    onExitToPlayerPanel: () -> Unit
) {
    val gameEntries = listOf(
        AdminDrawerEntry(AdminSection.MATCHES, Icons.Default.EmojiEvents, LeaderboardAvatarBlue),
        AdminDrawerEntry(AdminSection.PARTICIPANTS, Icons.Default.Groups, HomeBellInk)
    )
    val financeEntries = listOf(
        AdminDrawerEntry(AdminSection.USERS, Icons.Default.People, LeaderboardAvatarIndigo),
        AdminDrawerEntry(AdminSection.DEPOSITS, Icons.Default.AccountBalanceWallet, LeaderboardAvatarBlue, badges.pendingDeposits),
        AdminDrawerEntry(AdminSection.WITHDRAWALS, Icons.Default.Savings, UpcomingFeeEmerald, badges.pendingWithdrawals),
        AdminDrawerEntry(AdminSection.ALL_TRANSACTIONS, Icons.AutoMirrored.Filled.ReceiptLong, HomeVioletEnd),
        AdminDrawerEntry(AdminSection.AUTO_TRXID, Icons.Default.Bolt, CyanTactical, badges.readyTokens),
        AdminDrawerEntry(AdminSection.PAY_NUMBERS, Icons.Default.Payments, LeaderboardGoldDark)
    )
    val controlEntries = listOf(
        AdminDrawerEntry(AdminSection.PRO_BADGES, Icons.Default.Stars, LeaderboardGoldDark, badges.proBadgeHolders, "admin_nav_pro_badges"),
        AdminDrawerEntry(AdminSection.ANTI_HACK, Icons.Default.Shield, CrimsonAlert, badges.bannedUsers),
        AdminDrawerEntry(AdminSection.PROMO_ADS, Icons.Default.Campaign, HomeNoticeOrange, badges.activeAds, "admin_nav_ads"),
        AdminDrawerEntry(AdminSection.SUPPORT_LINKS, Icons.Default.SupportAgent, UpcomingFeeEmerald),
        AdminDrawerEntry(AdminSection.SECURITY, Icons.Default.Key, EmberOrange)
    )

    ModalDrawerSheet(
        drawerContainerColor = AdminDrawerBg,
        drawerContentColor = TextPrimary,
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        windowInsets = WindowInsets.statusBars,
        modifier = Modifier.width(292.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_falco_app_logo),
                    contentDescription = "FLCO Admin Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FLCO Admin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = adminEmail.ifBlank { "Operator Console" },
                        style = MaterialTheme.typography.labelSmall,
                        color = AdminDrawerGroupLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AdminDrawerItemRow(
                    entry = AdminDrawerEntry(
                        section = AdminSection.DASHBOARD,
                        icon = Icons.Default.Dashboard,
                        iconTint = HomeVioletEnd
                    ),
                    selected = selectedSection == AdminSection.DASHBOARD,
                    onClick = { onSelectSection(AdminSection.DASHBOARD) }
                )

                AdminDrawerGroupHeader("Game")
                gameEntries.forEach { entry ->
                    AdminDrawerItemRow(
                        entry = entry,
                        selected = selectedSection == entry.section,
                        onClick = { onSelectSection(entry.section) }
                    )
                }

                AdminDrawerGroupHeader("Players and money")
                financeEntries.forEach { entry ->
                    AdminDrawerItemRow(
                        entry = entry,
                        selected = selectedSection == entry.section,
                        onClick = { onSelectSection(entry.section) }
                    )
                }

                AdminDrawerGroupHeader("Control & alerts")
                controlEntries.forEach { entry ->
                    AdminDrawerItemRow(
                        entry = entry,
                        selected = selectedSection == entry.section,
                        onClick = { onSelectSection(entry.section) }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            HorizontalDivider(color = AdminDrawerDivider, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExitToPlayerPanel)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag("admin_drawer_exit_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(HomeSurfaceWhite),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = AdminDrawerExitRed,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Exit to Player",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AdminDrawerExitRed
                )
            }
        }
    }
}

@Composable
private fun AdminDrawerGroupHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = AdminDrawerGroupLabel,
        modifier = Modifier.padding(start = 10.dp, top = 14.dp, bottom = 4.dp)
    )
}

@Composable
private fun AdminDrawerItemRow(
    entry: AdminDrawerEntry,
    selected: Boolean,
    onClick: () -> Unit
) {
    val rowShape = RoundedCornerShape(12.dp)
    val baseModifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
        .clip(rowShape)
        .let { mod ->
            if (entry.testTagName != null) mod.testTag(entry.testTagName) else mod
        }
        .let { mod ->
            if (selected) {
                mod.background(
                    Brush.horizontalGradient(
                        colors = listOf(AdminDrawerActiveStart, AdminDrawerActiveEnd)
                    )
                )
            } else {
                mod
            }
        }
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp)

    Row(
        modifier = baseModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(HomeSurfaceWhite),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = entry.icon,
                contentDescription = null,
                tint = entry.iconTint,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = entry.section.title,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) TextPrimary else AdminDrawerTextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (entry.badgeCount > 0) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = AdminDrawerBadgeBg,
                shape = CircleShape
            ) {
                Text(
                    text = entry.badgeCount.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdminDrawerBadgeInk,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}
