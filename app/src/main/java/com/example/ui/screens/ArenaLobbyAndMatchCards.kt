package com.example.ui.screens

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.BroadcastStatus
import com.example.data.local.PromoBannerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.data.repository.FlcoRepository
import kotlinx.coroutines.delay
import com.example.ui.theme.BroadcastLiveRed
import com.example.ui.theme.BroadcastReadyCyan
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

data class ArenaModeCategory(
    val key: String,
    val title: String,
    val matchKeys: List<String>,
    @DrawableRes val imageRes: Int,
    val accentColor: Color
)

object ArenaModeCatalog {
    const val ALL_KEY = "ALL"
    const val LIVE_KEY = "LIVE"

    val modes: List<ArenaModeCategory> = listOf(
        ArenaModeCategory(
            key = "solo_br",
            title = "SOLO BR MATCH",
            matchKeys = listOf("BR Solo", "Solo BR Match", "Solo"),
            imageRes = R.drawable.img_mode_solo_br_1797070990932,
            accentColor = CyanTactical
        ),
        ArenaModeCategory(
            key = "duo_br",
            title = "DUO BR MATCH",
            matchKeys = listOf("BR Duo", "Duo BR Match", "Duo"),
            imageRes = R.drawable.img_hero_arena_1796888545911,
            accentColor = EmberOrangeBright
        ),
        ArenaModeCategory(
            key = "pro_league",
            title = "PRO LEGEND",
            matchKeys = listOf("Pro League", "Pro Legend", "BR Squad", "Squad"),
            imageRes = R.drawable.img_mode_pro_league_1797070992896,
            accentColor = CyberGold
        ),
        ArenaModeCategory(
            key = "survival",
            title = "SURVIVAL",
            matchKeys = listOf("Survival"),
            imageRes = R.drawable.img_mode_survival_1797070993035,
            accentColor = NeonEmerald
        ),
        ArenaModeCategory(
            key = "cs_4v4",
            title = "CS 4 VS 4",
            matchKeys = listOf("CS 4v4", "CS 4 VS 4"),
            imageRes = R.drawable.img_mode_clash_squad_1797070994459,
            accentColor = CyanTactical
        ),
        ArenaModeCategory(
            key = "clash_squad",
            title = "CLASH SQUAD",
            matchKeys = listOf("Clash Squad"),
            imageRes = R.drawable.img_tactical_map_1796888545729,
            accentColor = EmberOrange
        ),
        ArenaModeCategory(
            key = "lone_wolf",
            title = "LONE WOLF",
            matchKeys = listOf("Lone Wolf"),
            imageRes = R.drawable.img_mode_one_tap_1797070993229,
            accentColor = CrimsonAlert
        ),
        ArenaModeCategory(
            key = "one_tap",
            title = "ONE TAP ONLY",
            matchKeys = listOf("One Tap Only", "One Tap"),
            imageRes = R.drawable.img_mode_pro_league_1797070992896,
            accentColor = CyberGold
        ),
        ArenaModeCategory(
            key = "cs_headshot",
            title = "CS HEADSHOT",
            matchKeys = listOf("CS Headshot"),
            imageRes = R.drawable.img_mode_cs_headshot_1797129659240,
            accentColor = CrimsonAlert
        ),
        ArenaModeCategory(
            key = "lose_to_win",
            title = "LOSE 2 WIN",
            matchKeys = listOf("Lose 2 Win"),
            imageRes = R.drawable.img_mode_lose_to_win_1797129658222,
            accentColor = NeonEmerald
        ),
        ArenaModeCategory(
            key = "free_match",
            title = "FREE MATCH",
            matchKeys = listOf("Free Match"),
            imageRes = R.drawable.img_mode_free_match_1797129657889,
            accentColor = CyanTactical
        )
    )

    fun matchesCategory(tournament: TournamentEntity, modeKey: String): Boolean {
        if (modeKey == ALL_KEY) return true
        if (modeKey == LIVE_KEY) return tournament.status == TournamentStatus.LIVE
        val category = modes.firstOrNull { it.key == modeKey } ?: return true
        val raw = tournament.mode.trim()
        return category.matchKeys.any { key -> raw.equals(key, ignoreCase = true) }
    }

    fun categoryTitle(modeKey: String): String {
        if (modeKey == ALL_KEY) return "ALL MATCHES"
        if (modeKey == LIVE_KEY) return "LIVE MATCHES"
        return modes.firstOrNull { it.key == modeKey }?.title ?: "FREE FIRE MATCHES"
    }

    @DrawableRes
    fun imageForTournament(tournament: TournamentEntity): Int {
        val raw = tournament.mode.trim()
        return modes.firstOrNull { cat ->
            cat.matchKeys.any { it.equals(raw, ignoreCase = true) }
        }?.imageRes ?: R.drawable.img_mode_pro_league_1797070992896
    }

    fun displayTypeLabel(mode: String): String = when {
        mode.contains("CS Headshot", ignoreCase = true) -> "Headshot"
        mode.contains("Lose 2 Win", ignoreCase = true) -> "Lose 2 Win"
        mode.contains("Free Match", ignoreCase = true) -> "Free"
        mode.contains("4v4", ignoreCase = true) || mode.contains("4 VS 4", ignoreCase = true) -> "4v4"
        mode.contains("Clash Squad", ignoreCase = true) -> "Clash Squad"
        mode.contains("Pro Legend", ignoreCase = true) || mode.contains("Pro League", ignoreCase = true) -> "Pro Legend"
        mode.contains("Squad", ignoreCase = true) -> "Squad"
        mode.contains("Duo", ignoreCase = true) -> "Duo"
        mode.contains("Lone Wolf", ignoreCase = true) -> "1v1"
        mode.contains("One Tap", ignoreCase = true) -> "One Tap"
        mode.contains("Survival", ignoreCase = true) -> "Survival"
        else -> "Solo"
    }
}

@Composable
fun SelectModeView(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    promoBanners: List<PromoBannerEntity> = emptyList(),
    onSelectMode: (String) -> Unit,
    onNavigateToWallet: () -> Unit,
    onOpenRefer: () -> Unit = {},
    onOpenLeaderboard: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
    onOpenGuide: (Boolean) -> Unit = {},
    onOpenTerms: () -> Unit = {}
) {
    val ongoingTotal = remember(tournaments) {
        tournaments.count { it.status != TournamentStatus.COMPLETED }
    }
    val modePairs = remember { ArenaModeCatalog.modes.chunked(2) }
    var lobbyTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Games, 1 = Others

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeroPromoCarousel(
                customBanners = promoBanners,
                onAction = { action ->
                    when (action) {
                        "matches" -> onSelectMode(ArenaModeCatalog.ALL_KEY)
                        "live" -> onSelectMode(ArenaModeCatalog.LIVE_KEY)
                        "payments" -> onNavigateToWallet()
                        "refer" -> onOpenRefer()
                        "support" -> onOpenSupport()
                    }
                }
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenSupport)
                    .testTag("home_support_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Surface(
                            color = CyberGoldContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SupportAgent,
                                contentDescription = "Customer Support",
                                tint = CyberGold,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Need any Help?",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Customer Support • Deposit, Room ID & Match Help",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        color = CyberGold,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Contact",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkDark
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = InkDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_falco_app_logo),
                        contentDescription = "FLCO App Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "WELCOME, ${user.playerName.uppercase()}",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$ongoingTotal live & upcoming matches",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberGold
                        )
                    }
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onNavigateToWallet)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wallet",
                                tint = NeonEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "৳${formatAmount(user.walletBalance)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = lobbyTab == 0,
                    onClick = { lobbyTab = 0 },
                    leadingIcon = {
                        Icon(Icons.Default.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Games") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGold,
                        selectedLabelColor = InkDark,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("lobby_tab_games")
                )
                FilterChip(
                    selected = lobbyTab == 1,
                    onClick = { lobbyTab = 1 },
                    leadingIcon = {
                        Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("Others") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmberOrange,
                        selectedLabelColor = TextPrimary,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("lobby_tab_others")
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    color = EmberOrangeContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectMode(ArenaModeCatalog.ALL_KEY) }
                        .testTag("view_all_matches_chip")
                ) {
                    Text(
                        text = "All ($ongoingTotal)",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (lobbyTab == 0) {
            items(modePairs) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { category ->
                        val availableCount = remember(tournaments, category.key) {
                            tournaments.count {
                                it.status != TournamentStatus.COMPLETED &&
                                    ArenaModeCatalog.matchesCategory(it, category.key)
                            }
                        }
                        ModeGridCard(
                            category = category,
                            availableCount = availableCount,
                            onClick = { onSelectMode(category.key) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OthersHubRowCard(
                        icon = Icons.Default.CardGiftcard,
                        title = "Refer & Earn (1% Lifetime)",
                        subtitle = "Share your code ${user.referralCode.ifBlank { "FLCO" }} & earn 1% on every friend's paid match.",
                        badge = "NEW",
                        accent = CyberGold,
                        onClick = onOpenRefer
                    )
                    OthersHubRowCard(
                        icon = Icons.Default.Leaderboard,
                        title = "Leaderboard (Top 50)",
                        subtitle = "Monthly & Lifetime Champions ranking with your live rank.",
                        badge = "TOP 50",
                        accent = NeonEmerald,
                        onClick = onOpenLeaderboard
                    )
                    OthersHubRowCard(
                        icon = Icons.Default.PlayCircle,
                        title = "কিভাবে টাকা ডিপোজিট করবেন?",
                        subtitle = "bKash / Nagad / Rocket / Binance Pay ডিপোজিট গাইড দেখুন।",
                        badge = "দেখুন",
                        accent = CyanTactical,
                        onClick = { onOpenGuide(false) }
                    )
                    OthersHubRowCard(
                        icon = Icons.Default.PlayCircle,
                        title = "কিভাবে বন্ধুকে গিফট পাঠাবেন?",
                        subtitle = "বন্ধুর ১০ ডিজিটের FLCO User ID দিয়ে ব্যালেন্স গিফট গাইড।",
                        badge = "দেখুন",
                        accent = EmberOrangeBright,
                        onClick = { onOpenGuide(true) }
                    )
                    OthersHubRowCard(
                        icon = Icons.Default.Description,
                        title = "Terms & Conditions",
                        subtitle = "Fair-play, Room ID timing & payout policies (EN / বাংলা)।",
                        badge = "RULES",
                        accent = TextSecondary,
                        onClick = onOpenTerms
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun OthersHubRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = SlateSurfaceElevated,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.padding(10.dp).size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Surface(
                color = SlateSurfaceElevated,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ModeGridCard(
    category: ArenaModeCategory,
    availableCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SlateOutline),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("mode_card_${category.key}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                Image(
                    painter = painterResource(id = category.imageRes),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    SlateSurface.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateSurfaceElevated)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$availableCount matches available",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (availableCount > 0) NeonEmerald else TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun FreeFireMatchesView(
    modeKey: String,
    selectedMatchTab: Int,
    onSelectMatchTab: (Int) -> Unit,
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    onBackToModes: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onJoinClick: (TournamentEntity) -> Unit,
    onViewRoomClick: (TournamentEntity, RegistrationEntity) -> Unit,
    onViewMoreClick: (TournamentEntity) -> Unit,
    onViewRosterClick: (TournamentEntity) -> Unit,
    onRefreshRoomClick: (TournamentEntity) -> Unit = {}
) {
    val modeTitle = remember(modeKey) { ArenaModeCatalog.categoryTitle(modeKey) }
    val modeFiltered = remember(tournaments, modeKey) {
        tournaments.filter { ArenaModeCatalog.matchesCategory(it, modeKey) }
    }
    val displayedMatches = remember(modeFiltered, selectedMatchTab) {
        if (selectedMatchTab == 0) {
            modeFiltered.filter { it.status != TournamentStatus.COMPLETED }
        } else {
            modeFiltered.filter { it.status == TournamentStatus.COMPLETED }
        }
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Sub-header with Back Navigation & Mode Label
        Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackToModes,
                            modifier = Modifier.testTag("matches_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Select Mode",
                                tint = TextPrimary
                            )
                        }
                        Column {
                            Text(
                                text = "Free Fire Matches",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = modeTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold
                            )
                        }
                    }

                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onNavigateToWallet)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.AccountBalanceWallet,
                                contentDescription = "Wallet",
                                tint = NeonEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "৳${user.walletBalance.toInt()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }
                    }
                }

                // ONGOING / RESULTS Tabs (matching Screenshot 2)
                Row(modifier = Modifier.fillMaxWidth()) {
                    MatchTabItem(
                        label = "ONGOING",
                        icon = Icons.Default.SportsEsports,
                        selected = selectedMatchTab == 0,
                        onClick = { onSelectMatchTab(0) },
                        modifier = Modifier.weight(1f).testTag("matches_tab_ongoing")
                    )
                    MatchTabItem(
                        label = "RESULTS",
                        icon = Icons.Default.EmojiEvents,
                        selected = selectedMatchTab == 1,
                        onClick = { onSelectMatchTab(1) },
                        modifier = Modifier.weight(1f).testTag("matches_tab_results")
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (displayedMatches.isEmpty()) {
                item {
                    EmptyArenaCard(
                        title = if (selectedMatchTab == 0) {
                            "No Ongoing Matches in $modeTitle"
                        } else {
                            "No Completed Results Yet"
                        },
                        subtitle = if (selectedMatchTab == 0) {
                            "Wait for Admin to schedule a new $modeTitle match or tap Back to try another mode."
                        } else {
                            "Finished matches and prize results will appear here."
                        }
                    )
                }
            } else {
                items(displayedMatches, key = { it.id }) { tournament ->
                    val userReg = userRegistrations.firstOrNull { it.tournamentId == tournament.id }
                    FlcoMatchCard(
                        tournament = tournament,
                        userRegistration = userReg,
                        nowMs = nowMs,
                        onJoinClick = { onJoinClick(tournament) },
                        onViewRoomClick = {
                            if (userReg != null) onViewRoomClick(tournament, userReg)
                        },
                        onViewMoreClick = { onViewMoreClick(tournament) },
                        onViewRosterClick = { onViewRosterClick(tournament) },
                        onRefreshRoomClick = { onRefreshRoomClick(tournament) }
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MatchTabItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) CyberGold else TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) CyberGold else TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(3.dp)
                .background(if (selected) CyberGold else Color.Transparent)
        )
    }
}

@Composable
private fun FlcoMatchCard(
    tournament: TournamentEntity,
    userRegistration: RegistrationEntity?,
    nowMs: Long,
    onJoinClick: () -> Unit,
    onViewRoomClick: () -> Unit,
    onViewMoreClick: () -> Unit,
    onViewRosterClick: () -> Unit,
    onRefreshRoomClick: () -> Unit
) {
    val joinedCount = tournament.joinedCount
    val maxSlots = tournament.maxSlots.coerceAtLeast(1)
    val remainingPlayers = (maxSlots - joinedCount).coerceAtLeast(0)
    val progress = (joinedCount.toFloat() / maxSlots).coerceIn(0f, 1f)
    val isFull = joinedCount >= maxSlots
    val isCompleted = tournament.status == TournamentStatus.COMPLETED
    val isLive = tournament.status == TournamentStatus.LIVE
    val thumbRes = remember(tournament.mode) { ArenaModeCatalog.imageForTournament(tournament) }
    val typeLabel = remember(tournament.mode) { ArenaModeCatalog.displayTypeLabel(tournament.mode) }
    val displayTitle = remember(tournament.title, tournament.roomSerialNumber) {
        if (tournament.roomSerialNumber > 0 && !tournament.title.contains("Match", ignoreCase = true)) {
            "${tournament.title} || Match #${tournament.roomSerialNumber}"
        } else {
            tournament.title
        }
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

    val footerBg = when {
        isCompleted -> SlateSurfaceHighlight
        isLive || isFull -> CrimsonAlert
        isUrgentCountdown -> EmberOrange
        else -> NeonEmerald
    }
    val footerFg = when {
        isCompleted -> TextSecondary
        isLive || isFull || isUrgentCountdown -> TextPrimary
        else -> InkDark
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            1.dp,
            when {
                userRegistration != null -> NeonEmerald.copy(alpha = 0.75f)
                isFull || isLive -> CrimsonAlert.copy(alpha = 0.65f)
                else -> SlateOutline
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onViewMoreClick)
    ) {
        Column {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header Row: Thumbnail + Title + DateTime + Slot Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = thumbRes),
                        contentDescription = tournament.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = CyberGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tournament.matchTimeText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (userRegistration != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = NeonEmeraldContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, NeonEmerald)
                        ) {
                            Text(
                                text = if (userRegistration.teamShortName.isNotBlank()) {
                                    "[${userRegistration.teamShortName}] #${userRegistration.slotNumber}"
                                } else {
                                    "Slot #${userRegistration.slotNumber}"
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Map, Type, Device & Room Serial Chips Row
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = NeonEmeraldContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Map: ${tournament.mapName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = SlateSurfaceHighlight,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Type: $typeLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanTactical,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SlateOutline)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Smartphone,
                            contentDescription = "Mobile Match",
                            tint = TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).size(16.dp)
                        )
                    }
                    if (tournament.roomSerialNumber > 0) {
                        Surface(
                            color = CyberGoldContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "Room #${tournament.roomSerialNumber}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium,
                                color = CyberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (isLive) {
                        Surface(
                            color = CrimsonContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CrimsonAlert)
                        ) {
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CrimsonAlert,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (tournament.broadcastStatus == BroadcastStatus.READY ||
                        tournament.broadcastStatus == BroadcastStatus.LIVE
                    ) {
                        val bColor = if (tournament.broadcastStatus == BroadcastStatus.LIVE) {
                            BroadcastLiveRed
                        } else {
                            BroadcastReadyCyan
                        }
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, bColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "Broadcast: ${tournament.broadcastStatus}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = bColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3-Column Metrics Strip with Vertical Dividers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TOTAL PRIZE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "৳${tournament.prizePool.toInt()}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = NeonEmerald
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Surface(
                            color = SlateSurfaceHighlight,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onViewMoreClick)
                                .testTag("view_more_button_${tournament.id}")
                        ) {
                            Text(
                                text = "VIEW MORE",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanTactical,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    VerticalDivider(
                        color = SlateOutline,
                        modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "PER KILL",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "৳${tournament.perKillReward.toInt()}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Surface(
                            color = CyberGoldContainer,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onViewRosterClick)
                                .testTag("view_roster_button_${tournament.id}")
                        ) {
                            Text(
                                text = "ROSTER (${tournament.joinedCount})",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    VerticalDivider(
                        color = SlateOutline,
                        modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ENTRY FEE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (tournament.entryFee <= 0) "FREE" else "৳${tournament.entryFee.toInt()}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = CyberGold
                        )
                        if (userRegistration != null) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Surface(
                                color = NeonEmeraldContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = if (userRegistration.teamSize > 1) {
                                        "SQUAD #${userRegistration.slotNumber}"
                                    } else {
                                        "SLOT #${userRegistration.slotNumber}"
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress + Players Need + 32/48 + JOIN / JOINED Button Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (isFull) CrimsonAlert else CyanTactical,
                            trackColor = SlateSurfaceHighlight,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isFull) CrimsonContainer else SlateSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isFull) CrimsonAlert.copy(alpha = 0.5f) else SlateOutline
                                )
                            ) {
                                Text(
                                    text = if (isFull) "Room Full" else "$remainingPlayers Players Need",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isFull) CrimsonAlert else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = SlateSurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SlateOutline)
                            ) {
                                Text(
                                    text = "$joinedCount/$maxSlots",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (userRegistration != null) {
                        Button(
                            onClick = onViewRoomClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CyberGold,
                                contentColor = InkDark
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("view_room_button_${tournament.id}")
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("JOINED", fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Button(
                            onClick = onJoinClick,
                            enabled = !isFull && !isCompleted,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonEmerald,
                                contentColor = InkDark,
                                disabledContainerColor = if (isFull && !isCompleted) CrimsonAlert else SlateSurfaceHighlight,
                                disabledContentColor = if (isFull && !isCompleted) TextPrimary else TextMuted
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("join_tournament_button_${tournament.id}")
                        ) {
                            Text(
                                text = when {
                                    isCompleted -> "ENDED"
                                    isFull -> "CLOSED"
                                    else -> "JOIN"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Dashed Inline Room ID & Password Box (Matching Screenshot)
                if (userRegistration != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val context = LocalContext.current
                    val hasRoomCreds = tournament.roomId.isNotBlank()
                    val dashColor = if (hasRoomCreds) NeonEmerald else SlateOutline

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateSurfaceElevated)
                            .drawBehind {
                                drawRoundRect(
                                    color = dashColor,
                                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                                    style = Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 9f), 0f)
                                    )
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // ROOM ID Column
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "ROOM ID:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                        Text(
                                            text = tournament.roomId.ifBlank { "Waiting..." },
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (hasRoomCreds) NeonEmerald else CyberGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (hasRoomCreds) {
                                                copyText(context, "Room ID", tournament.roomId)
                                                Toast.makeText(context, "Room ID copied!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Room ID is not posted yet.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Room ID",
                                            tint = if (hasRoomCreds) NeonEmerald else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                // PASSWORD Column
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "PASSWORD:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                        Text(
                                            text = if (hasRoomCreds) tournament.roomPassword.ifBlank { "Open" } else "Waiting...",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (hasRoomCreds) NeonEmerald else CyberGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (hasRoomCreds && tournament.roomPassword.isNotBlank()) {
                                                copyText(context, "Room Password", tournament.roomPassword)
                                                Toast.makeText(context, "Password copied!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Password is not posted yet.", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy Password",
                                            tint = if (hasRoomCreds) NeonEmerald else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = CyberGoldContainer,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f))
                                ) {
                                    Text(
                                        text = "Your Slot #${userRegistration.slotNumber}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    color = SlateSurfaceHighlight,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(onClick = onRefreshRoomClick)
                                        .testTag("refresh_room_button_${tournament.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Refresh Room Details",
                                            tint = NeonEmerald,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Refresh",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonEmerald
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (hasRoomCreds) {
                                    "রুম আইডি ও পাসওয়ার্ড লাইভ হয়েছে! কপি করে গেমে জয়েন করুন।"
                                } else {
                                    "ম্যাচের ৪-৫ মিনিট আগে আইডি ও পাসওয়ার্ড দেওয়া হবে"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasRoomCreds) NeonEmerald else EmberOrangeBright,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Bottom Full-Width Live Countdown Footer Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(footerBg)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = footerFg,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                when {
                    isCompleted -> {
                        Text(
                            text = "MATCH COMPLETED • VIEW WINNINGS IN MY MATCHES",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = footerFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    isLive -> {
                        Text(
                            text = "MATCH IS LIVE NOW • JOIN ROOM",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = footerFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    targetStartMs > 0L && remainingMs > 0L -> {
                        val parts = FlcoRepository.formatCountdownParts(remainingMs)
                        val boxBg = if (footerFg == InkDark) Color(0xFF0A3D28) else Color(0xFF1A1114)
                        Text(
                            text = "STARTS IN:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = footerFg
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CountdownUnitPill(parts.firstValue, parts.firstUnit, boxBg)
                        Text(
                            text = ":",
                            fontWeight = FontWeight.ExtraBold,
                            color = footerFg,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        CountdownUnitPill(parts.secondValue, parts.secondUnit, boxBg)
                        Text(
                            text = ":",
                            fontWeight = FontWeight.ExtraBold,
                            color = footerFg,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        CountdownUnitPill(parts.thirdValue, parts.thirdUnit, boxBg)
                    }
                    targetStartMs > 0L -> {
                        Text(
                            text = "STARTING NOW • CHECK ROOM ID & PASSWORD",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = footerFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    else -> {
                        Text(
                            text = if (isFull) {
                                "SLOTS FULL • STARTS: ${tournament.matchTimeText.uppercase()}"
                            } else {
                                "STARTS: ${tournament.matchTimeText.uppercase()}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = footerFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountdownUnitPill(
    valueText: String,
    unitLabel: String,
    boxBg: Color
) {
    Surface(
        color = boxBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valueText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

