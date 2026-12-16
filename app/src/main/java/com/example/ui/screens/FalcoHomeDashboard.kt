package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.PromoBannerEntity
import com.example.data.local.PromoPlacement
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyberGoldContainer
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.EmberOrangeContainer
import com.example.ui.theme.FalcoCardObsidian
import com.example.ui.theme.FalcoCrimson
import com.example.ui.theme.FalcoCrimsonGlow
import com.example.ui.theme.HomeBellBg
import com.example.ui.theme.HomeBellInk
import com.example.ui.theme.HomeBorderSoft
import com.example.ui.theme.HomeCanvasBg
import com.example.ui.theme.HomeInkPrimary
import com.example.ui.theme.HomeInkSecondary
import com.example.ui.theme.HomeSurfaceWhite
import com.example.ui.theme.HomeWalletBg
import com.example.ui.theme.HomeWalletInk
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonEmeraldContainer
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FlcoSoundEffects
import com.example.util.PromoBannerImage
import com.example.util.observeTapSound
import com.example.util.openExternalAdUrl
import kotlinx.coroutines.delay

@Composable
fun FalcoEsportsTopBar(
    user: UserEntity,
    alertCount: Int,
    isLightShowcase: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onWalletClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    if (isLightShowcase) {
        Surface(
            color = HomeCanvasBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSettingsClick)
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = stringResource(R.string.app_name),
                        tint = HomeInkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Play",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = HomeInkPrimary,
                        maxLines = 1
                    )
                }

                Surface(
                    color = HomeSurfaceWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, HomeBorderSoft),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search matches",
                            tint = HomeInkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HomeInkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = HomeInkPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(HomeBellInk),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = HomeInkSecondary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .clickable { onSearchQueryChange("") }
                            )
                        }
                    }
                }

                Surface(
                    color = HomeWalletBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HomeWalletInk.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onWalletClick)
                        .testTag("topbar_wallet_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Open Wallet",
                            tint = HomeWalletInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "৳${formatAmount(user.walletBalance)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = HomeWalletInk,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = HomeBellBg,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onNotificationsClick)
                        .testTag("topbar_notifications_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        BadgedBox(
                            badge = {
                                if (alertCount > 0) {
                                    Badge(
                                        containerColor = FalcoCrimsonGlow,
                                        contentColor = Color.White
                                    ) {
                                        Text("$alertCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications & Room Alerts",
                                tint = HomeBellInk,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Surface(
        color = InkDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0A0204),
                            Color(0xFF1A0307),
                            Color(0xFF2B050B)
                        )
                    )
                )
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.2.dp, FalcoCrimsonGlow, RoundedCornerShape(10.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_falco_app_logo),
                                contentDescription = stringResource(R.string.app_name),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(34.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            FalcoCrimsonGlow,
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "FALCO",
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 21.sp,
                                lineHeight = 20.sp,
                                letterSpacing = 1.sp,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "ESPORTS",
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 13.sp,
                                lineHeight = 13.sp,
                                letterSpacing = 2.sp,
                                color = FalcoCrimsonGlow,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.falco_brand_motto),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            color = SlateSurfaceElevated.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onWalletClick)
                                .testTag("topbar_wallet_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = "Open Wallet",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳${formatAmount(user.walletBalance)}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = NeonEmerald,
                                    maxLines = 1
                                )
                            }
                        }

                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("topbar_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (alertCount > 0) {
                                        Badge(
                                            containerColor = FalcoCrimsonGlow,
                                            contentColor = TextPrimary
                                        ) {
                                            Text("$alertCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications & Room Alerts",
                                    tint = TextPrimary
                                )
                            }
                        }

                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.testTag("topbar_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Quick Settings",
                                tint = TextPrimary
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    FalcoCrimson.copy(alpha = 0.18f),
                                    FalcoCrimsonGlow.copy(alpha = 0.72f),
                                    FalcoCrimson.copy(alpha = 0.18f)
                                )
                            )
                        )
                )
            }
        }
    }
}

private data class FalcoBannerSlide(
    val gameLabel: String,
    val headlineMain: String,
    val headlineAccent: String,
    val subtitle: String,
    val ribbonTag: String,
    @DrawableRes val imageRes: Int,
    val actionKey: String,
    val imageUrl: String = "",
    val imageBase64: String = "",
    val actionUrl: String = "",
    val isCustomAd: Boolean = false
)

private val falcoHomeBanners = listOf(
    FalcoBannerSlide(
        gameLabel = "FREE FIRE",
        headlineMain = "FALCO",
        headlineAccent = "ESPORTS",
        subtitle = "TOURNAMENT",
        ribbonTag = "BATTLE • BOOYAH • BE A LEGEND",
        imageRes = R.drawable.img_hero_arena_1796888545911,
        actionKey = "tournaments"
    ),
    FalcoBannerSlide(
        gameLabel = "DAILY ROOMS",
        headlineMain = "SOLO &",
        headlineAccent = "SQUAD",
        subtitle = "CS 4v4 • PRO LEAGUE",
        ribbonTag = "INSTANT ROOM ID • CASH PRIZES",
        imageRes = R.drawable.img_mode_pro_league_1797070992896,
        actionKey = "live"
    ),
    FalcoBannerSlide(
        gameLabel = "INVITE & WIN",
        headlineMain = "REFER",
        headlineAccent = "& EARN",
        subtitle = "1% LIFETIME BONUS",
        ribbonTag = "SHARE CODE • PASSIVE REWARDS",
        imageRes = R.drawable.img_promo_refer_earn_1797129659217,
        actionKey = "refer"
    ),
    FalcoBannerSlide(
        gameLabel = "FAST PAYOUT",
        headlineMain = "WALLET",
        headlineAccent = "& GIFT",
        subtitle = "BKASH • NAGAD • BINANCE",
        ribbonTag = "AUTO TRXID • FRIEND BALANCE GIFT",
        imageRes = R.drawable.img_promo_support_guide_1797129659638,
        actionKey = "payments"
    )
)

@Composable
fun FalcoHomeDashboard(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    promoBanners: List<PromoBannerEntity> = emptyList(),
    searchQuery: String = "",
    onOpenTournaments: () -> Unit,
    onOpenLiveMatches: () -> Unit,
    onOpenMode: (String) -> Unit,
    onOpenTeams: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenRankings: () -> Unit,
    onOpenRefer: () -> Unit,
    onOpenFeaturedMatch: (TournamentEntity) -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    val joinedIds = remember(userRegistrations) {
        userRegistrations.map { it.tournamentId }.toSet()
    }
    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase() }
    val ongoingTournaments = remember(tournaments, normalizedQuery) {
        tournaments.filter { item ->
            item.status != TournamentStatus.COMPLETED && (
                normalizedQuery.isEmpty() ||
                    item.title.lowercase().contains(normalizedQuery) ||
                    item.mode.lowercase().contains(normalizedQuery) ||
                    item.mapName.lowercase().contains(normalizedQuery)
                )
        }
    }
    val liveMatches = remember(ongoingTournaments) {
        ongoingTournaments.filter { it.status == TournamentStatus.LIVE }
    }
    val upcomingMatches = remember(ongoingTournaments) {
        ongoingTournaments
            .filter { it.status == TournamentStatus.UPCOMING }
            .sortedWith(
                compareBy<TournamentEntity> { it.matchStartEpochMs.takeIf { ts -> ts > 0L } ?: Long.MAX_VALUE }
                    .thenByDescending { it.prizePool }
            )
    }
    val noticeText = remember(liveMatches.size, upcomingMatches.size, user.referralCode) {
        when {
            liveMatches.isNotEmpty() ->
                "${liveMatches.size} Live Room active now • ${upcomingMatches.size} upcoming matches • Refer code ${user.referralCode.ifBlank { "FLCO" }} for 1% lifetime bonus!"
            upcomingMatches.isNotEmpty() ->
                "${upcomingMatches.size} upcoming matches open • Instant Room ID before match start • Refer & Earn 1% lifetime bonus!"
            else ->
                "Welcome to FLCO Tournament • Instant Room ID & 1% Lifetime Referral Bonus!"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeCanvasBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                FalcoShowcaseHeroCard(
                    user = user,
                    promoBanners = promoBanners,
                    onBannerAction = { actionKey ->
                        when (actionKey) {
                            "live" -> onOpenLiveMatches()
                            "refer" -> onOpenRefer()
                            "payments" -> onOpenPayments()
                            else -> onOpenTournaments()
                        }
                    },
                    onOpenMode = onOpenMode,
                    onOpenWallet = onOpenPayments,
                    onSettingsClick = onSettingsClick
                )
            }

            item {
                FalcoAnnouncementStrip(
                    noticeText = noticeText,
                    onClick = onOpenTournaments
                )
            }

            item {
                FalcoLiveMatchesHeader(
                    liveCount = liveMatches.size,
                    onViewAllLive = onOpenLiveMatches
                )
            }

            if (liveMatches.isEmpty()) {
                item {
                    FalcoEmptyMatchesStateCard(
                        title = if (normalizedQuery.isNotEmpty()) {
                            "No live matches for \"$searchQuery\""
                        } else {
                            "No live room running right now"
                        },
                        subtitle = "Check upcoming matches below or browse all modes",
                        ctaLabel = "Browse",
                        onAction = onOpenTournaments
                    )
                }
            } else {
                items(liveMatches, key = { "live_${it.id}" }) { match ->
                    FalcoLiveMatchRowCard(
                        tournament = match,
                        isUserJoined = match.id in joinedIds,
                        onViewClick = { onOpenFeaturedMatch(match) }
                    )
                }
            }

            item {
                FalcoUpcomingMatchesSection(
                    upcomingMatches = upcomingMatches,
                    joinedTournamentIds = joinedIds,
                    searchQuery = searchQuery,
                    onViewAllUpcoming = onOpenTournaments,
                    onMatchClick = onOpenFeaturedMatch
                )
            }

            item {
                FalcoQuickArenaToolsSection(
                    user = user,
                    ongoingCount = ongoingTournaments.size,
                    liveCount = liveMatches.size,
                    joinedCount = userRegistrations.size,
                    onOpenTournaments = onOpenTournaments,
                    onOpenLiveMatches = onOpenLiveMatches,
                    onOpenTeams = onOpenTeams,
                    onOpenPayments = onOpenPayments,
                    onOpenRules = onOpenRules,
                    onOpenRankings = onOpenRankings,
                    onOpenRefer = onOpenRefer
                )
            }

            item { Spacer(modifier = Modifier.height(6.dp)) }
        }
    }
}

@Composable
private fun FalcoHeroBannerCarousel(
    promoBanners: List<PromoBannerEntity> = emptyList(),
    onBannerAction: (String) -> Unit
) {
    val context = LocalContext.current
    val slides = remember(promoBanners) {
        val activeCustom = promoBanners.filter {
            it.active && (it.placement == PromoPlacement.HOME || it.placement == PromoPlacement.BOTH)
        }
        if (activeCustom.isNotEmpty()) {
            activeCustom.map { banner ->
                FalcoBannerSlide(
                    gameLabel = if (banner.title.isNotBlank() || banner.subtitle.isNotBlank()) {
                        if (banner.targetAction == "url") "FEATURED AD" else "FLCO PROMO"
                    } else "",
                    headlineMain = banner.title,
                    headlineAccent = "",
                    subtitle = banner.subtitle,
                    ribbonTag = banner.ctaLabel,
                    imageRes = R.drawable.img_hero_arena_1796888545911,
                    actionKey = banner.targetAction,
                    imageUrl = banner.imageUrl,
                    imageBase64 = banner.imageBase64,
                    actionUrl = banner.actionUrl,
                    isCustomAd = true
                )
            }
        } else {
            falcoHomeBanners
        }
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(slides.size) {
        if (pagerState.currentPage >= slides.size) {
            pagerState.scrollToPage(0)
        }
        if (slides.size > 1) {
            while (true) {
                delay(4500L)
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(16.dp))
        ) { page ->
            val slide = slides[page.coerceIn(0, slides.lastIndex)]
            val hasText = slide.headlineMain.isNotBlank() ||
                slide.headlineAccent.isNotBlank() ||
                slide.subtitle.isNotBlank()
            val hasRibbon = slide.ribbonTag.isNotBlank()
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FalcoCrimson.copy(alpha = 0.78f)),
                colors = CardDefaults.cardColors(containerColor = FalcoCardObsidian),
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        if (slide.actionKey == "url" && slide.actionUrl.isNotBlank()) {
                            openExternalAdUrl(context, slide.actionUrl)
                        } else if (slide.actionKey != "none") {
                            onBannerAction(slide.actionKey)
                        }
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PromoBannerImage(
                        imageBase64 = slide.imageBase64,
                        imageUrl = slide.imageUrl,
                        fallbackRes = slide.imageRes,
                        contentDescription = slide.headlineMain.ifBlank { "FLCO Promo Banner" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (!slide.isCustomAd || hasText) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xF00B0204),
                                            Color(0xCC1E0307),
                                            Color(0x6640060D),
                                            Color(0x330B0204)
                                        )
                                    )
                                )
                        )
                    }

                    if (!slide.isCustomAd) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val lightning = Path().apply {
                                moveTo(size.width * 0.56f, 0f)
                                lineTo(size.width * 0.49f, size.height * 0.44f)
                                lineTo(size.width * 0.57f, size.height * 0.48f)
                                lineTo(size.width * 0.45f, size.height)
                            }
                            drawPath(
                                path = lightning,
                                color = FalcoCrimsonGlow.copy(alpha = 0.35f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                        }

                        Image(
                            painter = painterResource(id = R.drawable.ic_falco_app_logo),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, FalcoCrimsonGlow.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        )
                    }

                    if (hasText || hasRibbon) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = if (hasText) Arrangement.SpaceBetween else Arrangement.Bottom
                        ) {
                            if (hasText) {
                                Column(modifier = Modifier.fillMaxWidth(if (slide.isCustomAd) 0.92f else 0.76f)) {
                                    if (slide.gameLabel.isNotBlank()) {
                                        Text(
                                            text = slide.gameLabel,
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 13.sp,
                                            letterSpacing = 1.4.sp,
                                            color = CyberGold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                    if (slide.headlineMain.isNotBlank()) {
                                        Text(
                                            text = slide.headlineMain,
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = if (slide.isCustomAd) 24.sp else 32.sp,
                                            lineHeight = if (slide.isCustomAd) 25.sp else 30.sp,
                                            color = TextPrimary,
                                            maxLines = if (slide.isCustomAd) 2 else 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (slide.headlineAccent.isNotBlank()) {
                                        Text(
                                            text = slide.headlineAccent,
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 24.sp,
                                            lineHeight = 24.sp,
                                            color = FalcoCrimsonGlow,
                                            maxLines = 1
                                        )
                                    }
                                    if (slide.subtitle.isNotBlank()) {
                                        Text(
                                            text = slide.subtitle,
                                            fontFamily = RajdhaniFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 13.sp,
                                            letterSpacing = 0.8.sp,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            if (hasRibbon) {
                                Surface(
                                    color = CyberGold,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = slide.ribbonTag,
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.7.sp,
                                        color = InkDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (slides.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(slides.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (active) 9.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (active) FalcoCrimsonGlow else Color(0xFF564B4D))
                    )
                }
            }
        }
    }
}

@Composable
private fun FalcoActionGridTile(
    icon: ImageVector,
    label: String,
    badgeText: String?,
    badgeColor: Color,
    badgeTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = FalcoCardObsidian,
        border = BorderStroke(1.dp, FalcoCrimson.copy(alpha = 0.78f)),
        modifier = modifier
            .height(92.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF140305),
                            Color(0xFF28050A)
                        )
                    )
                )
                .padding(8.dp)
        ) {
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = badgeColor,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = CyberGold,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FalcoFeaturedCupCard(
    featuredTournament: TournamentEntity?,
    isUserJoined: Boolean,
    onClick: () -> Unit
) {
    val isLive = featuredTournament?.status == TournamentStatus.LIVE
    val statusText = when {
        featuredTournament == null -> "LIVE"
        isLive -> "LIVE"
        else -> "UPCOMING"
    }
    val cupTitle = featuredTournament?.title?.uppercase() ?: "FALCO GRAND CUP"
    val cupSubtitle = if (featuredTournament != null) {
        val slotsLeft = (featuredTournament.maxSlots - featuredTournament.joinedCount).coerceAtLeast(0)
        "${featuredTournament.joinedCount}/${featuredTournament.maxSlots} Teams • ${featuredTournament.mode} • Prize ৳${featuredTournament.prizePool.toInt()}" +
            if (slotsLeft == 0) " (Full)" else ""
    } else {
        "Solo • Duo • Squad • Cash Tournaments"
    }
    val ctaLabel = when {
        featuredTournament == null -> "Explore Matches"
        isUserJoined && featuredTournament.roomId.isNotBlank() -> "Watch Live"
        isLive -> "Watch Live"
        else -> "Join Match"
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, FalcoCrimson.copy(alpha = 0.86f)),
        colors = CardDefaults.cardColors(containerColor = FalcoCardObsidian),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_featured_cup_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF140305),
                            Color(0xFF2E050B),
                            Color(0xFF47060F)
                        )
                    )
                )
        ) {
            // Atmospheric crimson glow behind the trophy on the right
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            FalcoCrimsonGlow.copy(alpha = 0.42f),
                            CyberGold.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.80f, size.height * 0.50f),
                        radius = size.height * 0.78f
                    ),
                    center = Offset(size.width * 0.80f, size.height * 0.50f),
                    radius = size.height * 0.78f
                )
                val bolt = Path().apply {
                    moveTo(size.width * 0.64f, 0f)
                    lineTo(size.width * 0.59f, size.height * 0.42f)
                    lineTo(size.width * 0.65f, size.height * 0.46f)
                    lineTo(size.width * 0.56f, size.height)
                }
                drawPath(
                    path = bolt,
                    color = FalcoCrimsonGlow.copy(alpha = 0.45f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (isLive || featuredTournament == null) FalcoCrimsonGlow else CyberGold,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isLive || featuredTournament == null) TextPrimary else InkDark)
                            )
                            Text(
                                text = statusText,
                                fontFamily = RajdhaniFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                color = if (isLive || featuredTournament == null) TextPrimary else InkDark
                            )
                        }
                    }

                    Text(
                        text = cupTitle,
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 21.sp,
                        lineHeight = 22.sp,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = cupSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FalcoCrimson,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("home_featured_cta_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = ctaLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Crowned Gold Trophy Emblem Focal Visual
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(104.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        CyberGold.copy(alpha = 0.34f),
                                        FalcoCrimson.copy(alpha = 0.20f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(1.dp, CyberGold.copy(alpha = 0.38f), CircleShape)
                    )
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Featured Cup Trophy",
                        tint = CyberGold,
                        modifier = Modifier.size(62.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeModeQuickCard(
    category: ArenaModeCategory,
    availableCount: Int,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = FalcoCardObsidian),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.72f)),
        modifier = Modifier
            .width(138.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("home_quick_mode_${category.key}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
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
                                listOf(Color.Transparent, Color(0xCC120305))
                            )
                        )
                )
                Surface(
                    color = if (availableCount > 0) FalcoCrimsonGlow else SlateSurfaceElevated,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = "$availableCount LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (availableCount > 0) TextPrimary else TextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateSurface)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

data class FalcoNavDestination(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val falcoBottomDestinations = listOf(
    FalcoNavDestination(0, "Play", Icons.Filled.SportsEsports, Icons.Outlined.Home, "nav_home"),
    FalcoNavDestination(1, "Matches", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_schedule"),
    FalcoNavDestination(2, "Hub", Icons.Filled.PlayArrow, Icons.Outlined.PlayArrow, "nav_media"),
    FalcoNavDestination(3, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
    FalcoNavDestination(4, "Support", Icons.Filled.HeadsetMic, Icons.Outlined.HeadsetMic, "nav_support")
)

@Composable
fun FalcoBottomNavBar(
    selectedTab: Int,
    hasActiveSubScreen: Boolean,
    isLightShowcase: Boolean = false,
    onSelectTab: (Int) -> Unit
) {
    if (isLightShowcase) {
        Surface(
            color = HomeSurfaceWhite,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            border = BorderStroke(1.dp, HomeBorderSoft),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                falcoBottomDestinations.forEach { dest ->
                    val selected = !hasActiveSubScreen && selectedTab == dest.index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectTab(dest.index) }
                            .testTag(dest.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) HomeBellBg else Color.Transparent)
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label,
                                    tint = if (selected) HomeBellInk else HomeInkSecondary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) HomeBellInk else HomeInkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        return
    }

    Surface(
        color = InkDark,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF150306), Color(0xFF090203))
                    )
                )
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                FalcoCrimson.copy(alpha = 0.25f),
                                FalcoCrimsonGlow.copy(alpha = 0.65f),
                                FalcoCrimson.copy(alpha = 0.25f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                falcoBottomDestinations.forEach { dest ->
                    val selected = !hasActiveSubScreen && selectedTab == dest.index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectTab(dest.index) }
                            .testTag(dest.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = if (selected) FalcoCrimsonGlow else TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) FalcoCrimsonGlow else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(0.72f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(FalcoCrimsonGlow)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FalcoMediaHubScreen(
    user: UserEntity,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    onOpenGuide: (Boolean) -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenRefer: () -> Unit,
    onOpenMyMatches: () -> Unit,
    onOpenMatchDetails: (TournamentEntity) -> Unit
) {
    val joinedIds = remember(userRegistrations) {
        userRegistrations.map { it.tournamentId }.toSet()
    }
    val liveMatches = remember(tournaments) {
        tournaments.filter { it.status == TournamentStatus.LIVE }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, FalcoCrimson.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_falco_app_logo),
                        contentDescription = "Falco Media",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FALCO MEDIA & GUIDES",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Live room updates, tutorials & top rankings",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberGold
                        )
                    }
                }
            }
        }

        if (liveMatches.isNotEmpty()) {
            item {
                Text(
                    text = "LIVE TOURNAMENTS (${liveMatches.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = FalcoCrimsonGlow,
                    fontWeight = FontWeight.Bold
                )
            }
            items(liveMatches, key = { it.id }) { match ->
                val isJoined = match.id in joinedIds
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, FalcoCrimsonGlow.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenMatchDetails(match) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = FalcoCrimsonGlow, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = match.mode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberGold
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = match.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isJoined) "Joined • Tap for Room ID & Roster" else "Prize ৳${match.prizePool.toInt()} • ${match.joinedCount}/${match.maxSlots} Joined",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isJoined) NeonEmerald else TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Open Match",
                            tint = CyberGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "VIDEO TUTORIALS & HUBS",
                style = MaterialTheme.typography.labelLarge,
                color = CyberGold,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            MediaHubRowCard(
                icon = Icons.Default.PlayCircle,
                title = "কিভাবে টাকা ডিপোজিট করবেন?",
                subtitle = "bKash / Nagad / Rocket / Binance Pay ডিপোজিট ভিডিও ও গাইড।",
                badge = "GUIDE",
                accent = CyanTactical,
                onClick = { onOpenGuide(false) }
            )
        }
        item {
            MediaHubRowCard(
                icon = Icons.Default.PlayCircle,
                title = "কিভাবে বন্ধুকে গিফট পাঠাবেন?",
                subtitle = "১০ ডিজিটের FLCO User ID দিয়ে ইনস্ট্যান্ট ব্যালেন্স গিফট টিউটোরিয়াল।",
                badge = "GUIDE",
                accent = FalcoCrimsonGlow,
                onClick = { onOpenGuide(true) }
            )
        }
        item {
            MediaHubRowCard(
                icon = Icons.Default.SportsEsports,
                title = "My Joined Teams & Room Roster",
                subtitle = "${userRegistrations.size} matches joined • Room ID ও টিম লিস্ট দেখুন",
                badge = "ROOMS",
                accent = NeonEmerald,
                onClick = onOpenMyMatches
            )
        }
        item {
            MediaHubRowCard(
                icon = Icons.Default.Leaderboard,
                title = "Leaderboard (Top 50 Champions)",
                subtitle = "Monthly & Lifetime winners ranking",
                badge = "TOP 50",
                accent = CyberGold,
                onClick = onOpenLeaderboard
            )
        }
        item {
            MediaHubRowCard(
                icon = Icons.Default.CardGiftcard,
                title = "Refer & Earn (1% Lifetime)",
                subtitle = "Code: ${user.referralCode.ifBlank { "FLCO" }} • Earn 1% on friend matches",
                badge = "1% BONUS",
                accent = CyberGold,
                onClick = onOpenRefer
            )
        }
    }
}

@Composable
private fun MediaHubRowCard(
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
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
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
            Surface(color = SlateSurfaceElevated, shape = RoundedCornerShape(12.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Surface(
                color = SlateSurfaceElevated,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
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
fun FalcoSupportScreen(
    appSettings: AppSettings,
    onOpenGuide: (Boolean) -> Unit,
    onOpenTerms: () -> Unit
) {
    val context = LocalContext.current
    var banglaRules by remember { mutableStateOf(false) }

    val hasAnyContact = appSettings.supportTelegram.isNotBlank() ||
        appSettings.supportWhatsapp.isNotBlank() ||
        appSettings.supportPhone.isNotBlank()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, FalcoCrimson.copy(alpha = 0.72f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = CyberGoldContainer, shape = RoundedCornerShape(12.dp)) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = "Customer Support",
                            tint = CyberGold,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FALCO 24/7 SUPPORT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Deposit, Withdraw, Room ID & Match Dispute Help",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "OFFICIAL CONTACT CHANNELS",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyberGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (appSettings.supportTelegram.isNotBlank()) {
                        MediaHubRowCard(
                            icon = Icons.Default.SupportAgent,
                            title = "Telegram Support",
                            subtitle = appSettings.supportTelegram,
                            badge = "OPEN",
                            accent = CyanTactical,
                            onClick = { openExternalUrlOrCopy(context, "Telegram", appSettings.supportTelegram) }
                        )
                    }
                    if (appSettings.supportWhatsapp.isNotBlank()) {
                        MediaHubRowCard(
                            icon = Icons.Default.SupportAgent,
                            title = "WhatsApp Support",
                            subtitle = appSettings.supportWhatsapp,
                            badge = "CHAT",
                            accent = NeonEmerald,
                            onClick = {
                                val raw = appSettings.supportWhatsapp.trim()
                                val url = if (raw.startsWith("http", ignoreCase = true)) raw
                                else "https://wa.me/${raw.filter { it.isDigit() }}"
                                openExternalUrlOrCopy(context, "WhatsApp", url, copyValue = raw)
                            }
                        )
                    }
                    if (appSettings.supportPhone.isNotBlank()) {
                        MediaHubRowCard(
                            icon = Icons.Default.SupportAgent,
                            title = "Helpline Phone",
                            subtitle = appSettings.supportPhone,
                            badge = "CALL",
                            accent = CyberGold,
                            onClick = {
                                val tel = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${appSettings.supportPhone.trim()}"))
                                runCatching { context.startActivity(tel) }
                                    .onFailure { copyText(context, "Phone", appSettings.supportPhone) }
                            }
                        )
                    }
                    if (!hasAnyContact) {
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SlateOutline)
                        ) {
                            Text(
                                text = "Admin has not added Telegram/WhatsApp numbers yet. Check the Payments wallet screen for official numbers or wait for Admin setup.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onOpenGuide(false) },
                    border = BorderStroke(1.dp, CyanTactical.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Deposit Guide", color = CyanTactical, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onOpenGuide(true) },
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Gift Guide", color = CyberGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TOURNAMENT RULES",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = banglaRules,
                                onClick = { banglaRules = !banglaRules },
                                label = { Text(if (banglaRules) "বাংলা" else "EN") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyberGold,
                                    selectedLabelColor = InkDark
                                )
                            )
                            TextButton(onClick = onOpenTerms) {
                                Text("Full", color = CyberGold)
                            }
                        }
                    }

                    val rules = if (banglaRules) {
                        listOf(
                            "১. ফেয়ার প্লে: হ্যাক, কনফিগ বা এমুলেটর ব্যবহার করলে স্থায়ী ব্যান হবে।",
                            "২. সঠিক Free Fire UID ও নাম দিয়ে জয়েন করা বাধ্যতামূলক।",
                            "৩. ম্যাচ শুরুর ৫-১০ মিনিট আগে Room ID ও Password পাওয়া যাবে।"
                        )
                    } else {
                        listOf(
                            "1. Fair Play Only: Hacks, auto-headshot configs, or teaming cause permanent bans.",
                            "2. Always register with accurate Free Fire UID & IGN for prize payout.",
                            "3. Room ID & Password unlock 5-10 minutes before match start."
                        )
                    }
                    rules.forEach { rule ->
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateOutline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = rule,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickSettingsDialog(
    user: UserEntity,
    notificationsEnabled: Boolean,
    onConfigureNotifications: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSupport: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val soundEnabled by FlcoSoundEffects.soundEnabled.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_falco_app_logo),
                    contentDescription = "Falco Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, FalcoCrimsonGlow, RoundedCornerShape(8.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.settings_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${user.playerName} • ID ${user.userId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberGold
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (soundEnabled) CyberGold.copy(alpha = 0.6f) else SlateOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { FlcoSoundEffects.setSoundEnabled(context, !soundEnabled) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = null,
                                tint = if (soundEnabled) CyberGold else TextMuted
                            )
                            Column {
                                Text(
                                    text = stringResource(if (soundEnabled) R.string.sound_effects_on else R.string.sound_effects_off),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tap & match sound cues",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { FlcoSoundEffects.setSoundEnabled(context, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = InkDark,
                                checkedTrackColor = CyberGold
                            ),
                            modifier = Modifier.testTag("quick_settings_sound_toggle")
                        )
                    }
                }

                Surface(
                    color = SlateSurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (notificationsEnabled) NeonEmerald.copy(alpha = 0.5f) else SlateOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDismiss()
                            onConfigureNotifications()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = if (notificationsEnabled) NeonEmerald else FalcoCrimsonGlow
                            )
                            Column {
                                Text(
                                    text = if (notificationsEnabled) "Notifications Enabled" else "Notifications Off",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Room ID & payout push alerts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Text(
                            text = if (notificationsEnabled) "Manage" else "Allow",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = SlateOutline.copy(alpha = 0.45f))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenWallet()
                        },
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Wallet", color = NeonEmerald, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenProfile()
                        },
                        border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Profile", color = CyberGold, maxLines = 1)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenRules()
                        },
                        border = BorderStroke(1.dp, SlateOutline),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Rules", color = TextPrimary, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenSupport()
                        },
                        border = BorderStroke(1.dp, SlateOutline),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Support", color = TextPrimary, maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = FalcoCrimson, contentColor = TextPrimary)
            ) {
                Text("Done")
            }
        }
    )
}
