package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.PromoBannerEntity
import com.example.data.local.PromoPlacement
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.UserEntity
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberGold
import com.example.ui.theme.CyanTactical
import com.example.ui.theme.FalcoCrimson
import com.example.ui.theme.FalcoCrimsonGlow
import com.example.ui.theme.HomeBellBg
import com.example.ui.theme.HomeBellInk
import com.example.ui.theme.HomeBorderSoft
import com.example.ui.theme.HomeInkPrimary
import com.example.ui.theme.HomeInkSecondary
import com.example.ui.theme.HomeNoticeOrange
import com.example.ui.theme.HomeSurfaceTinted
import com.example.ui.theme.HomeSurfaceWhite
import com.example.ui.theme.HomeVioletEnd
import com.example.ui.theme.HomeVioletStart
import com.example.ui.theme.HomeWalletBg
import com.example.ui.theme.HomeWalletInk
import com.example.ui.theme.InkDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ModeBlueEnd
import com.example.ui.theme.ModeBlueStart
import com.example.util.FalcoProBadge
import com.example.util.PlayerProfileAvatar
import com.example.ui.theme.ModeGreenEnd
import com.example.ui.theme.ModeGreenStart
import com.example.ui.theme.ModeOrangeEnd
import com.example.ui.theme.ModeOrangeStart
import com.example.ui.theme.ModePurpleEnd
import com.example.ui.theme.ModePurpleStart
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.RajdhaniFontFamily
import com.example.ui.theme.UpcomingFeeEmerald
import com.example.ui.theme.UpcomingFreeViolet
import com.example.ui.theme.UpcomingMutedText
import com.example.ui.theme.UpcomingNavyEnd
import com.example.ui.theme.UpcomingNavyStart
import com.example.ui.theme.UpcomingTealEnd
import com.example.ui.theme.UpcomingTealStart
import com.example.ui.theme.UpcomingVioletEnd
import com.example.ui.theme.UpcomingVioletStart
import com.example.util.PromoBannerImage
import com.example.util.openExternalAdUrl
import kotlinx.coroutines.delay

internal data class ShowcaseHeroSlide(
    val gameLabel: String,
    val headlineMain: String,
    val headlineAccent: String,
    val subtitle: String,
    val ctaLabel: String,
    @DrawableRes val imageRes: Int,
    val actionKey: String,
    val imageUrl: String = "",
    val imageBase64: String = "",
    val actionUrl: String = "",
    val isCustomAd: Boolean = false
)

private val defaultShowcaseSlides = listOf(
    ShowcaseHeroSlide(
        gameLabel = "PLAY • COMPETE • WIN",
        headlineMain = "BATTLE",
        headlineAccent = "ROYALE",
        subtitle = "DAILY CASH ROOMS",
        ctaLabel = "Join Now",
        imageRes = R.drawable.img_hero_arena_1796888545911,
        actionKey = "tournaments"
    ),
    ShowcaseHeroSlide(
        gameLabel = "DAILY CUSTOM ROOMS",
        headlineMain = "CLASH",
        headlineAccent = "SQUAD",
        subtitle = "4V4 • LONE WOLF • PRO LEAGUE",
        ctaLabel = "Play Live",
        imageRes = R.drawable.img_mode_pro_league_1797070992896,
        actionKey = "live"
    ),
    ShowcaseHeroSlide(
        gameLabel = "INVITE & EARN",
        headlineMain = "REFER",
        headlineAccent = "& EARN",
        subtitle = "1% LIFETIME COMMISSION",
        ctaLabel = "Share Code",
        imageRes = R.drawable.img_promo_refer_earn_1797129659217,
        actionKey = "refer"
    )
)

private data class QuickModePillSpec(
    val modeKey: String,
    val title: String,
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

private val showcaseQuickModes = listOf(
    QuickModePillSpec(
        modeKey = "clash_squad",
        title = "Clash Squad",
        icon = Icons.Default.GpsFixed,
        startColor = ModeBlueStart,
        endColor = ModeBlueEnd
    ),
    QuickModePillSpec(
        modeKey = "lone_wolf",
        title = "Lone Wolf",
        icon = Icons.Default.Bolt,
        startColor = ModePurpleStart,
        endColor = ModePurpleEnd
    ),
    QuickModePillSpec(
        modeKey = "duo_br",
        title = "Duo Match",
        icon = Icons.Default.Groups,
        startColor = ModeOrangeStart,
        endColor = ModeOrangeEnd
    ),
    QuickModePillSpec(
        modeKey = "free_match",
        title = "Practice Room",
        icon = Icons.Default.SportsEsports,
        startColor = ModeGreenStart,
        endColor = ModeGreenEnd
    )
)

@Composable
internal fun FalcoShowcaseHeroCard(
    user: UserEntity,
    promoBanners: List<PromoBannerEntity>,
    onBannerAction: (String) -> Unit,
    onOpenMode: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val slides = remember(promoBanners) {
        val activeCustom = promoBanners.filter {
            it.active && (it.placement == PromoPlacement.HOME || it.placement == PromoPlacement.BOTH)
        }
        if (activeCustom.isNotEmpty()) {
            activeCustom.map { banner ->
                ShowcaseHeroSlide(
                    gameLabel = if (banner.targetAction == "url") "FEATURED PROMO" else "FLCO ESPORTS",
                    headlineMain = banner.title,
                    headlineAccent = "",
                    subtitle = banner.subtitle,
                    ctaLabel = banner.ctaLabel.ifBlank { "Join Now" },
                    imageRes = R.drawable.img_hero_arena_1796888545911,
                    actionKey = banner.targetAction,
                    imageUrl = banner.imageUrl,
                    imageBase64 = banner.imageBase64,
                    actionUrl = banner.actionUrl,
                    isCustomAd = true
                )
            }
        } else {
            defaultShowcaseSlides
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

    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HomeBorderSoft),
        colors = CardDefaults.cardColors(containerColor = UpcomingNavyStart),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_featured_cup_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val slide = slides[page.coerceIn(0, slides.lastIndex)]
                    val hasText = slide.headlineMain.isNotBlank() ||
                        slide.headlineAccent.isNotBlank() ||
                        slide.subtitle.isNotBlank()

                    Box(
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
                        PromoBannerImage(
                            imageBase64 = slide.imageBase64,
                            imageUrl = slide.imageUrl,
                            fallbackRes = slide.imageRes,
                            contentDescription = slide.headlineMain.ifBlank { "FLCO Featured Arena" },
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
                                                Color(0xE60B1028),
                                                Color(0xA6141C3D),
                                                Color(0x33141C3D)
                                            )
                                        )
                                    )
                            )
                        }

                        if (!slide.isCustomAd || hasText || slide.ctaLabel.isNotBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 14.dp, end = 14.dp, top = 46.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.Bottom,
                                horizontalAlignment = Alignment.Start
                            ) {
                                if (slide.gameLabel.isNotBlank() && hasText) {
                                    Text(
                                        text = slide.gameLabel,
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        letterSpacing = 1.2.sp,
                                        color = CyberGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (slide.headlineMain.isNotBlank()) {
                                    Text(
                                        text = slide.headlineMain,
                                        fontFamily = RajdhaniFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = if (slide.isCustomAd) 23.sp else 28.sp,
                                        lineHeight = if (slide.isCustomAd) 24.sp else 27.sp,
                                        color = Color.White,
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
                                        fontSize = 26.sp,
                                        lineHeight = 25.sp,
                                        color = CyberGold,
                                        maxLines = 1
                                    )
                                }
                                if (slide.subtitle.isNotBlank()) {
                                    Text(
                                        text = slide.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                if (slide.ctaLabel.isNotBlank()) {
                                    Surface(
                                        color = CyberGold,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier.testTag("home_featured_cta_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = slide.ctaLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.ExtraBold,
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
                    }
                }

                // Compact top overlay inside Hero Card: Player profile chip + Won/Settings pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0x990D1025),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlayerProfileAvatar(
                                profileImageBase64 = user.profileImageBase64,
                                fallbackName = user.playerName.ifBlank { "Player" },
                                size = 22.dp,
                                showProBadge = false,
                                fallbackDrawableRes = R.drawable.ic_falco_app_logo,
                                borderColor = Color.White.copy(alpha = 0.65f)
                            )
                            Text(
                                text = user.playerName.ifBlank { "Player" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (user.proBadgeEnabled) {
                                FalcoProBadge(size = 16.dp)
                            }
                            Text(
                                text = "ID ${user.userId.takeLast(4)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CyberGold,
                                fontFamily = JetBrainsMonoFontFamily,
                                maxLines = 1
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color(0x990D1025),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(0.8.dp, CyberGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onOpenWallet)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = null,
                                    tint = CyberGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Won ৳${formatAmount(user.totalWon)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        Surface(
                            color = Color(0x990D1025),
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onSettingsClick)
                                .testTag("topbar_settings_button")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Quick Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Pager dots at bottom-right of banner artwork
                if (slides.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 12.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(slides.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .width(if (active) 14.dp else 6.dp)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) CyberGold else Color.White.copy(alpha = 0.45f))
                            )
                        }
                    }
                }
            }

            // 4 Quick Game-Mode Shortcut Pills integrated cleanly at the base of the Hero Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UpcomingNavyStart)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                showcaseQuickModes.forEach { item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(item.startColor, item.endColor)
                                )
                            )
                            .border(
                                width = 0.8.dp,
                                color = Color.White.copy(alpha = 0.24f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onOpenMode(item.modeKey) }
                            .testTag("home_quick_mode_${item.modeKey}")
                            .padding(horizontal = 4.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(12.dp)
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
internal fun FalcoAnnouncementStrip(
    noticeText: String,
    onClick: () -> Unit
) {
    Surface(
        color = HomeSurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HomeBorderSoft),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("home_announcement_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(HomeNoticeOrange.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Announcement",
                    tint = HomeNoticeOrange,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = noticeText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = HomeInkPrimary,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .basicMarquee(iterations = Int.MAX_VALUE)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = HomeInkSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun FalcoLiveMatchesHeader(
    liveCount: Int,
    onViewAllLive: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(CrimsonAlert)
            )
            Text(
                text = "Live Matches",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = HomeInkPrimary
            )
        }
        TextButton(
            onClick = onViewAllLive,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier.testTag("home_view_all_live")
        ) {
            Text(
                text = if (liveCount > 0) "All ($liveCount)" else "Explore",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = HomeBellInk
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = HomeBellInk,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun FalcoLiveMatchRowCard(
    tournament: TournamentEntity,
    isUserJoined: Boolean,
    onViewClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = HomeSurfaceWhite),
        border = BorderStroke(1.dp, HomeBorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onViewClick)
            .testTag("home_live_card_${tournament.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(id = ArenaModeCatalog.imageForTournament(tournament)),
                    contentDescription = tournament.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = HomeInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = HomeBellInk,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${tournament.joinedCount}/${tournament.maxSlots} Playing" +
                            if (isUserJoined) " • Joined" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isUserJoined) HomeWalletInk else HomeInkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = HomeBellInk,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = tournament.matchTimeText.ifBlank { "Room Live Now" },
                        style = MaterialTheme.typography.labelSmall,
                        color = HomeInkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(HomeVioletStart, HomeVioletEnd)
                        )
                    )
                    .clickable(onClick = onViewClick)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "View",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun FalcoEmptyMatchesStateCard(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onAction: () -> Unit
) {
    Surface(
        color = HomeSurfaceWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HomeBorderSoft),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = HomeInkPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = HomeInkSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(HomeVioletStart, HomeVioletEnd)))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
internal fun FalcoUpcomingMatchesSection(
    upcomingMatches: List<TournamentEntity>,
    joinedTournamentIds: Set<String>,
    searchQuery: String,
    onViewAllUpcoming: () -> Unit,
    onMatchClick: (TournamentEntity) -> Unit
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
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = HomeBellInk,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Upcoming Matches",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = HomeInkPrimary
                )
            }
            TextButton(
                onClick = onViewAllUpcoming,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                modifier = Modifier.testTag("home_view_all_modes")
            ) {
                Text(
                    text = "All (${upcomingMatches.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HomeBellInk
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = HomeBellInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (upcomingMatches.isEmpty()) {
            FalcoEmptyMatchesStateCard(
                title = if (searchQuery.isNotBlank()) "No matches match \"$searchQuery\"" else "No upcoming matches yet",
                subtitle = "Open the full Arena schedule or clear your search filter.",
                ctaLabel = "Browse",
                onAction = onViewAllUpcoming
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                itemsIndexed(upcomingMatches, key = { _, item -> item.id }) { index, tournament ->
                    UpcomingShowcaseCard(
                        tournament = tournament,
                        colorVariantIndex = index,
                        isJoined = tournament.id in joinedTournamentIds,
                        onClick = { onMatchClick(tournament) }
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingShowcaseCard(
    tournament: TournamentEntity,
    colorVariantIndex: Int,
    isJoined: Boolean,
    onClick: () -> Unit
) {
    val (bgStart, bgEnd) = when (colorVariantIndex % 3) {
        0 -> UpcomingNavyStart to UpcomingNavyEnd
        1 -> UpcomingVioletStart to UpcomingVioletEnd
        else -> UpcomingTealStart to UpcomingTealEnd
    }
    val isFree = tournament.entryFee <= 0.0
    val isFull = tournament.joinedCount >= tournament.maxSlots

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgStart),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .width(166.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("home_upcoming_card_${tournament.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Image(
                    painter = painterResource(id = ArenaModeCatalog.imageForTournament(tournament)),
                    contentDescription = tournament.mode,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                )

                Surface(
                    color = if (isFree) UpcomingFreeViolet else UpcomingFeeEmerald,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isFree) "Free" else "Entry ৳${formatAmount(tournament.entryFee)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = tournament.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "PRIZE POOL",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    color = UpcomingMutedText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = CyberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "৳${formatAmount(tournament.prizePool)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = CyberGold,
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = CyanTactical,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = tournament.matchTimeText.ifBlank { tournament.mode },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = UpcomingMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                color = when {
                    isJoined -> NeonEmerald.copy(alpha = 0.2f)
                    isFull -> Color.White.copy(alpha = 0.12f)
                    else -> Color.White.copy(alpha = 0.18f)
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    width = 0.8.dp,
                    color = if (isJoined) NeonEmerald.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.24f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isJoined -> "Joined (${tournament.joinedCount}/${tournament.maxSlots})"
                            isFull -> "Slot Full"
                            else -> "Join Match (${tournament.joinedCount}/${tournament.maxSlots})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isJoined) NeonEmerald else Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
internal fun FalcoQuickArenaToolsSection(
    user: UserEntity,
    ongoingCount: Int,
    liveCount: Int,
    joinedCount: Int,
    onOpenTournaments: () -> Unit,
    onOpenLiveMatches: () -> Unit,
    onOpenTeams: () -> Unit,
    onOpenPayments: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenRankings: () -> Unit,
    onOpenRefer: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Arena Shortcuts",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = HomeInkPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShowcaseShortcutTile(
                icon = Icons.Default.EmojiEvents,
                label = "Tournaments",
                badge = if (ongoingCount > 0) "$ongoingCount" else null,
                accent = HomeBellInk,
                onClick = onOpenTournaments,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_tile_tournaments")
            )
            ShowcaseShortcutTile(
                icon = Icons.Default.PlayArrow,
                label = "Live Rooms",
                badge = if (liveCount > 0) "LIVE" else null,
                accent = FalcoCrimson,
                onClick = onOpenLiveMatches,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_tile_live")
            )
            ShowcaseShortcutTile(
                icon = Icons.Default.Groups,
                label = "My Teams",
                badge = if (joinedCount > 0) "$joinedCount" else null,
                accent = HomeWalletInk,
                onClick = onOpenTeams,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_tile_teams")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShowcaseShortcutTile(
                icon = Icons.Default.AccountBalanceWallet,
                label = "Wallet",
                badge = null,
                accent = HomeWalletInk,
                onClick = onOpenPayments,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_tile_payments")
            )
            ShowcaseShortcutTile(
                icon = Icons.Default.Description,
                label = "Rules",
                badge = null,
                accent = HomeNoticeOrange,
                onClick = onOpenRules,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_tile_rules")
            )
            ShowcaseShortcutTile(
                icon = Icons.Default.BarChart,
                label = "Rankings",
                badge = null,
                accent = HomeVioletEnd,
                onClick = onOpenRankings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_tile_rankings")
            )
        }

        Surface(
            color = HomeSurfaceWhite,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, HomeBorderSoft),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenRefer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(HomeSurfaceTinted),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = "Refer & Earn",
                            tint = HomeBellInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Refer & Earn 1% Lifetime",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = HomeInkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Your Code: ${user.referralCode.ifBlank { "FLCO" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = HomeBellInk,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Refer & Earn",
                    tint = HomeInkSecondary
                )
            }
        }
    }
}

@Composable
private fun ShowcaseShortcutTile(
    icon: ImageVector,
    label: String,
    badge: String?,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = HomeSurfaceWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, HomeBorderSoft),
        shadowElevation = 1.dp,
        modifier = modifier
            .height(78.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            if (!badge.isNullOrBlank()) {
                Surface(
                    color = accent,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = HomeInkPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
