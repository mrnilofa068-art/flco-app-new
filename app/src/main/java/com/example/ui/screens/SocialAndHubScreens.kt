package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.LeaderboardEntryEntity
import com.example.data.local.PromoBannerEntity
import com.example.data.local.PromoPlacement
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.data.local.TournamentStatus
import com.example.data.local.TransactionStatus
import com.example.data.local.TransactionType
import com.example.data.local.UserEntity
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
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateOutline
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SlateSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.PromoBannerImage
import com.example.util.observeTapSound
import com.example.util.openExternalAdUrl
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

data class PromoSlide(
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    @DrawableRes val imageRes: Int,
    val targetAction: String,
    val imageUrl: String = "",
    val imageBase64: String = "",
    val actionUrl: String = "",
    val isCustomAd: Boolean = false
)

private val defaultPromoSlides = listOf(
    PromoSlide(
        title = "FLCO ARENA MATCHES LIVE",
        subtitle = "Join Solo, Duo, Squad, CS Headshot, Lose 2 Win & Free Matches!",
        ctaLabel = "Explore Matches",
        imageRes = R.drawable.img_hero_arena_1796888545911,
        targetAction = "matches"
    ),
    PromoSlide(
        title = "REFER & EARN 1% LIFETIME",
        subtitle = "Share your FLCO code and earn 1% instant commission on every friend's paid match.",
        ctaLabel = "Open Refer & Earn",
        imageRes = R.drawable.img_promo_refer_earn_1797129659217,
        targetAction = "refer"
    ),
    PromoSlide(
        title = "INSTANT TRXID & GIFT BALANCE",
        subtitle = "Auto-verify deposits, send wallet gifts to friends, or contact 24/7 support.",
        ctaLabel = "Need Help / Guides",
        imageRes = R.drawable.img_promo_support_guide_1797129659638,
        targetAction = "support"
    )
)

private fun PromoBannerEntity.toPromoSlide(): PromoSlide = PromoSlide(
    title = title,
    subtitle = subtitle,
    ctaLabel = ctaLabel,
    imageRes = R.drawable.img_hero_arena_1796888545911,
    targetAction = targetAction,
    imageUrl = imageUrl,
    imageBase64 = imageBase64,
    actionUrl = actionUrl,
    isCustomAd = true
)

@Composable
fun HeroPromoCarousel(
    customBanners: List<PromoBannerEntity> = emptyList(),
    onAction: (String) -> Unit
) {
    val context = LocalContext.current
    val slides = remember(customBanners) {
        val activeHome = customBanners.filter {
            it.active && (it.placement == PromoPlacement.HOME || it.placement == PromoPlacement.BOTH)
        }
        if (activeHome.isNotEmpty()) activeHome.map { it.toPromoSlide() } else defaultPromoSlides
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })

    LaunchedEffect(slides.size) {
        if (pagerState.currentPage >= slides.size) {
            pagerState.scrollToPage(0)
        }
        if (slides.size > 1) {
            while (true) {
                delay(4200)
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(RoundedCornerShape(18.dp))
        ) { page ->
            val slide = slides[page.coerceIn(0, slides.lastIndex)]
            val hasText = slide.title.isNotBlank() || slide.subtitle.isNotBlank()
            val hasCta = slide.ctaLabel.isNotBlank()
            Card(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.45f)),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        if (slide.targetAction == "url" && slide.actionUrl.isNotBlank()) {
                            openExternalAdUrl(context, slide.actionUrl)
                        } else if (slide.targetAction != "none") {
                            onAction(slide.targetAction)
                        }
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    PromoBannerImage(
                        imageBase64 = slide.imageBase64,
                        imageUrl = slide.imageUrl,
                        fallbackRes = slide.imageRes,
                        contentDescription = slide.title.ifBlank { "FLCO Promo Banner" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (hasText || !slide.isCustomAd) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            ObsidianBg.copy(alpha = 0.94f),
                                            ObsidianBg.copy(alpha = 0.72f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                    if (hasText || hasCta) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = if (hasText) Arrangement.SpaceBetween else Arrangement.Bottom
                        ) {
                            if (hasText) {
                                Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                                    if (slide.title.isNotBlank()) {
                                        Text(
                                            text = slide.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CyberGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    if (slide.subtitle.isNotBlank()) {
                                        Text(
                                            text = slide.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (hasCta) {
                                Surface(
                                    color = CyberGold,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = slide.ctaLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) CyberGold else SlateOutline)
                    )
                }
            }
        }
    }
}

@Composable
fun WelcomePromoDialog(
    customBanners: List<PromoBannerEntity> = emptyList(),
    onDismiss: () -> Unit,
    onAction: (String) -> Unit
) {
    val context = LocalContext.current
    val slides = remember(customBanners) {
        val activeWelcome = customBanners.filter {
            it.active && (it.placement == PromoPlacement.WELCOME || it.placement == PromoPlacement.BOTH)
        }
        if (activeWelcome.isNotEmpty()) activeWelcome.map { it.toPromoSlide() } else defaultPromoSlides
    }
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onDismiss)

    LaunchedEffect(slides.size) {
        if (pagerState.currentPage >= slides.size) {
            pagerState.scrollToPage(0)
        }
        if (slides.size > 1) {
            while (true) {
                delay(4200L)
                val next = (pagerState.currentPage + 1) % slides.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, CyberGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .observeTapSound()
                .testTag("welcome_promo_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_falco_app_logo),
                            contentDescription = "FLCO App Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(7.dp))
                        )
                        Surface(
                            color = CyberGoldContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "WELCOME TO FLCO ARENA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CyberGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp).testTag("welcome_promo_close")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Promo", tint = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    ) { page ->
                        val slide = slides[page.coerceIn(0, slides.lastIndex)]
                        val hasText = slide.title.isNotBlank() || slide.subtitle.isNotBlank()
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    if (slide.targetAction == "url" && slide.actionUrl.isNotBlank()) {
                                        onDismiss()
                                        openExternalAdUrl(context, slide.actionUrl)
                                    } else if (slide.targetAction != "none") {
                                        onDismiss()
                                        onAction(slide.targetAction)
                                    }
                                }
                        ) {
                            PromoBannerImage(
                                imageBase64 = slide.imageBase64,
                                imageUrl = slide.imageUrl,
                                fallbackRes = slide.imageRes,
                                contentDescription = slide.title.ifBlank { "FLCO Welcome Ad" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (hasText || !slide.isCustomAd) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    ObsidianBg.copy(alpha = 0.75f),
                                                    ObsidianBg.copy(alpha = 0.96f)
                                                )
                                            )
                                        )
                                )
                            }
                            if (hasText) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(14.dp)
                                ) {
                                    if (slide.title.isNotBlank()) {
                                        Text(
                                            text = slide.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CyberGold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    if (slide.subtitle.isNotBlank()) {
                                        Text(
                                            text = slide.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (slides.size > 1) {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    val prev = if (pagerState.currentPage == 0) slides.lastIndex else pagerState.currentPage - 1
                                    pagerState.animateScrollToPage(prev)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 4.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.65f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous", tint = TextPrimary)
                        }

                        IconButton(
                            onClick = {
                                scope.launch {
                                    val next = (pagerState.currentPage + 1) % slides.size
                                    pagerState.animateScrollToPage(next)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 4.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.65f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next", tint = TextPrimary)
                        }
                    }
                }

                if (slides.size > 1) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(slides.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (active) 22.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(if (active) CyberGold else SlateOutline)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val currentSlide = slides[pagerState.currentPage.coerceIn(0, slides.lastIndex)]
                val resolvedCtaLabel = currentSlide.ctaLabel.ifBlank {
                    when (currentSlide.targetAction) {
                        "url" -> "Open Ad"
                        "none" -> "Got It"
                        "refer" -> "Refer & Earn"
                        "support" -> "Support"
                        "payments" -> "Open Wallet"
                        "live" -> "Watch Live"
                        else -> "Explore Matches"
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, SlateOutline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("Later", color = TextSecondary)
                    }
                    Button(
                        onClick = {
                            onDismiss()
                            if (currentSlide.targetAction == "url" && currentSlide.actionUrl.isNotBlank()) {
                                openExternalAdUrl(context, currentSlide.actionUrl)
                            } else if (currentSlide.targetAction != "none") {
                                onAction(currentSlide.targetAction)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f).height(46.dp)
                    ) {
                        Text(resolvedCtaLabel, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsInboxDialog(
    notificationsEnabled: Boolean,
    tournaments: List<TournamentEntity>,
    userRegistrations: List<RegistrationEntity>,
    transactions: List<WalletTransactionEntity>,
    onConfigureNotifications: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val joinedIds = remember(userRegistrations) { userRegistrations.map { it.tournamentId }.toSet() }
    val liveRoomTournaments = remember(tournaments, joinedIds) {
        tournaments.filter { it.id in joinedIds && it.roomId.isNotBlank() && it.status != TournamentStatus.COMPLETED }
    }
    val recentAlerts = remember(transactions) {
        transactions.filter {
            it.type in listOf(
                TransactionType.PRIZE,
                TransactionType.GIFT_RECEIVED,
                TransactionType.REFERRAL_BONUS,
                TransactionType.ADMIN_CREDIT,
                TransactionType.DEPOSIT,
                TransactionType.WITHDRAW
            )
        }.take(8)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = CyberGold)
                Text("Notifications & Room Alerts", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = if (notificationsEnabled) NeonEmeraldContainer else EmberOrangeContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (notificationsEnabled) NeonEmerald else EmberOrange)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (notificationsEnabled) "Push Alerts Active" else "Push Alerts Off",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (notificationsEnabled) NeonEmerald else CyberGold
                            )
                            Text(
                                text = if (notificationsEnabled) "You get instant Room ID & payout alerts." else "Enable notifications for Room IDs & results.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                        if (!notificationsEnabled) {
                            TextButton(onClick = onConfigureNotifications) {
                                Text("Allow", color = CyberGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (liveRoomTournaments.isNotEmpty()) {
                    Text("LIVE ROOM CREDENTIALS", style = MaterialTheme.typography.labelSmall, color = NeonEmerald)
                    liveRoomTournaments.forEach { t ->
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = "ID: ${t.roomId} | Pass: ${t.roomPassword.ifBlank { "Open" }}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CyberGold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        copyText(context, "Room Details", "ID: ${t.roomId} | Pass: ${t.roomPassword}")
                                        Toast.makeText(context, "Room ID & Password copied!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Room", tint = CyberGold)
                                }
                            }
                        }
                    }
                }

                Text("RECENT ACTIVITY", style = MaterialTheme.typography.labelSmall, color = CyanTactical)
                if (recentAlerts.isEmpty()) {
                    Text(
                        text = "No recent wallet or match alerts yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                } else {
                    recentAlerts.forEach { tx ->
                        Surface(
                            color = SlateSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SlateOutline)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text(
                                    text = "${tx.type.replace("_", " ")} • ৳${formatAmount(tx.amount)} (${tx.status})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (tx.status == TransactionStatus.REJECTED) CrimsonAlert else NeonEmerald
                                )
                                if (tx.note.isNotBlank()) {
                                    Text(tx.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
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
fun SupportCenterDialog(
    appSettings: AppSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasAnyContact = appSettings.supportTelegram.isNotBlank() ||
        appSettings.supportWhatsapp.isNotBlank() ||
        appSettings.supportPhone.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = CyberGold)
                Text("Customer Support & Help", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Need help with deposits, Room IDs, match disputes, or account issues? Contact FLCO Admin support directly:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (appSettings.supportTelegram.isNotBlank()) {
                    SupportChannelRow(
                        label = "Telegram Support",
                        value = appSettings.supportTelegram,
                        accent = CyanTactical,
                        onOpen = { openExternalUrlOrCopy(context, "Telegram", appSettings.supportTelegram) }
                    )
                }
                if (appSettings.supportWhatsapp.isNotBlank()) {
                    SupportChannelRow(
                        label = "WhatsApp Support",
                        value = appSettings.supportWhatsapp,
                        accent = NeonEmerald,
                        onOpen = {
                            val raw = appSettings.supportWhatsapp.trim()
                            val url = if (raw.startsWith("http", ignoreCase = true)) raw
                            else "https://wa.me/${raw.filter { it.isDigit() }}"
                            openExternalUrlOrCopy(context, "WhatsApp", url, copyValue = raw)
                        }
                    )
                }
                if (appSettings.supportPhone.isNotBlank()) {
                    SupportChannelRow(
                        label = "Helpline Phone",
                        value = appSettings.supportPhone,
                        accent = CyberGold,
                        onOpen = {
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
                            text = "Admin has not added Telegram/WhatsApp numbers yet. Check the Wallet tab for official payment numbers or wait for Admin setup.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(12.dp)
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
private fun SupportChannelRow(
    label: String,
    value: String,
    accent: Color,
    onOpen: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        color = SlateSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row {
                IconButton(onClick = {
                    copyText(context, label, value)
                    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy $label", tint = TextSecondary)
                }
                IconButton(onClick = onOpen) {
                    Icon(Icons.Default.Call, contentDescription = "Open $label", tint = accent)
                }
            }
        }
    }
}

@Composable
fun GuideTutorialDialog(
    isGiftGuide: Boolean,
    videoUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val title = if (isGiftGuide) {
        "কিভাবে বন্ধুকে গিফট পাঠাবেন?"
    } else {
        "কিভাবে টাকা ডিপোজিট করবেন?"
    }
    val steps = if (isGiftGuide) {
        listOf(
            "১. ওয়ালেট পেজ থেকে 'GIFT' বাটনে ট্যাপ করুন।",
            "২. আপনার বন্ধুর ১০ ডিজিটের FLCO User ID লিখুন এবং নাম যাচাই করুন।",
            "৩. কমপক্ষে ৳১০ বা তার বেশি গিফট অ্যামাউন্ট লিখে কনফার্ম করুন।",
            "৪. সঙ্গে সঙ্গে আপনার বন্ধুর ওয়ালেটে ব্যালেন্স যোগ হয়ে যাবে।"
        )
    } else {
        listOf(
            "১. ওয়ালেট থেকে 'Add Money' বাটনে ট্যাপ করুন।",
            "২. bKash / Nagad / Rocket / Binance Pay সিলেক্ট করে অ্যাডমিন নাম্বার কপি করুন।",
            "৩. আপনার অ্যাপ থেকে সেন্ড মানি করার পর ট্রানজেকশন আইডি (TrxID) কপি করুন।",
            "৪. Amount, Sender Number এবং TrxID বসিয়ে Submit করলে ভেরিফাই হয়ে টাকা যোগ হবে।"
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = { Text(title, color = CyberGold, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                steps.forEach { step ->
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                if (videoUrl.isNotBlank()) {
                    Button(
                        onClick = { openExternalUrlOrCopy(context, "Tutorial Video", videoUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ভিডিও টিউটোরিয়াল দেখুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)) {
                Text("বুঝেছি")
            }
        }
    )
}

@Composable
fun TermsConditionsDialog(
    onDismiss: () -> Unit
) {
    var bangla by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.observeTapSound(),
        containerColor = SlateSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = CyberGold)
                    Text("Terms & Conditions", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                }
                FilterChip(
                    selected = bangla,
                    onClick = { bangla = !bangla },
                    label = { Text(if (bangla) "বাংলা" else "EN") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGold,
                        selectedLabelColor = InkDark
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val rules = if (bangla) {
                    listOf(
                        "১. ফেয়ার প্লে বাধ্যতামূলক: কোনো হ্যাক, স্ক্রিপ্ট, কনফিগ বা এমুলেটর ব্যবহার করলে স্থায়ীভাবে ব্যান করা হবে।",
                        "২. সঠিক Free Fire UID ও নাম: ম্যাচ জেতার পর পুরস্কার পাওয়ার জন্য সঠিক FF UID দেওয়া বাধ্যতামূলক।",
                        "৩. টিম লক নিয়ম: Solo ম্যাচে ১ জন, Duo ম্যাচে ২ জন এবং Squad ম্যাচে ৪ জন প্লেয়ার দিয়েই জয়েন করতে হবে।",
                        "৪. রুম আইডি ও পাসওয়ার্ড: ম্যাচ শুরু হওয়ার ৫-১০ মিনিট আগে ম্যাচ কার্ডে ও নোটিফিকেশনে দেওয়া হবে।",
                        "৫. ওয়ালেট ও গিফট: উইথড্র ন্যূনতম ৳২০ এবং গিফট ব্যালেন্স ন্যূনতম ৳১০।"
                    )
                } else {
                    listOf(
                        "1. Fair Play Only: Using hacks, auto-headshot scripts, config files, or unauthorized teaming results in an immediate permanent ban.",
                        "2. Accurate FF UID & IGN: Always register with your real Free Fire UID & Name so Admin can verify winners and credit prizes.",
                        "3. Strict Team Lock: Solo requires 1 player, Duo requires 2 players, and Squad requires 4 full players.",
                        "4. Room Credentials: Room ID & Password unlock 5-10 minutes before match start on your Match card.",
                        "5. Wallet & Transfers: Minimum withdrawal is ৳20, minimum friend gift is ৳10. Fake TrxID claims may cause suspension."
                    )
                }
                rules.forEach { line ->
                    Surface(
                        color = SlateSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SlateOutline)
                    ) {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.fillMaxWidth().padding(10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmberOrange)) {
                Text(if (bangla) "ঠিক আছে" else "Agree & Close")
            }
        }
    )
}

@Composable
fun ReferAndEarnScreen(
    user: UserEntity,
    isBusy: Boolean,
    onApplyReferralCode: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var bangla by remember { mutableStateOf(false) }
    var friendCode by remember { mutableStateOf("") }
    val myRefCode = remember(user.referralCode, user.sequenceNumber) {
        user.referralCode.ifBlank { "FLCO" + user.sequenceNumber.coerceAtLeast(1L).toString().padStart(6, '0') }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("refer_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text("Refer & Earn", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("1% Lifetime Commission", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                    }
                }
                FilterChip(
                    selected = bangla,
                    onClick = { bangla = !bangla },
                    label = { Text(if (bangla) "বাংলা" else "English") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyberGold,
                        selectedLabelColor = InkDark,
                        containerColor = SlateSurfaceElevated,
                        labelColor = TextSecondary
                    )
                )
            }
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
                    border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_promo_refer_earn_1797129659217),
                            contentDescription = "Refer and Earn",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(128.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Text(
                            text = if (bangla) "বন্ধুদের রেফার করে আজীবন ১% কমিশন আয় করুন!" else "Earn 1% Lifetime Commission Every Time Friends Play!",
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberGold
                        )
                        Text(
                            text = if (bangla) {
                                "আপনার রেফার কোড বন্ধুদের দিন। তারা আপনার কোড ব্যবহার করে পেইড ম্যাচ খেললেই এন্ট্রি ফি-এর ১% স্বয়ংক্রিয়ভাবে আপনার ওয়ালেটে যোগ হবে!"
                            } else {
                                "Share your personal FLCO code. Whenever a friend joins a paid tournament after applying your code, 1% of their entry fee credits straight to your wallet!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Surface(
                            color = CyberGoldContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CyberGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    copyText(context, "Referral Code", myRefCode)
                                    Toast.makeText(context, "Copied $myRefCode!", Toast.LENGTH_SHORT).show()
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("YOUR REFERRAL CODE", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                                    Text(
                                        text = myRefCode,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 24.sp,
                                        color = TextPrimary
                                    )
                                    Text("Tap to Copy", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                }
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Code", tint = CyberGold)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricBox(
                                label = "TOTAL REFERRALS",
                                value = "${user.referralCount}",
                                accent = CyanTactical,
                                modifier = Modifier.weight(1f)
                            )
                            MetricBox(
                                label = "TOTAL EARNED",
                                value = "৳${formatAmount(user.referralEarnings)}",
                                accent = NeonEmerald,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                shareText(
                                    context,
                                    "Join FLCO Tournament with my Referral Code $myRefCode! Play Free Fire Solo/Duo/Squad & win cash prizes."
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGold, contentColor = InkDark),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (bangla) "রেফার কোড শেয়ার করুন" else "Share Referral Code", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, SlateOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (bangla) "বন্ধুর রেফার কোড যুক্ত করুন" else "Have a Friend's Referral Code?",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        if (user.referredByUserId.isNotBlank()) {
                            Surface(
                                color = NeonEmeraldContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, NeonEmerald),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald)
                                    Text(
                                        text = if (bangla) {
                                            "আপনি রেফার কোড যুক্ত করেছেন (বন্ধুর আইডি: ${user.referredByUserId})"
                                        } else {
                                            "Referral linked to Friend ID: ${user.referredByUserId}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NeonEmerald
                                    )
                                }
                            }
                        } else {
                            OutlinedTextField(
                                value = friendCode,
                                onValueChange = { friendCode = it.uppercase().replace(" ", "").take(20) },
                                label = { Text("Enter Referral Code (e.g. FLCO000001)") },
                                trailingIcon = {
                                    PasteIconButton(onPaste = { friendCode = it.trim().uppercase().take(20) })
                                },
                                singleLine = true,
                                colors = flcoFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("refer_code_input")
                            )
                            Button(
                                onClick = {
                                    onApplyReferralCode(friendCode)
                                    friendCode = ""
                                },
                                enabled = !isBusy && friendCode.trim().length >= 4,
                                colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("refer_apply_button")
                            ) {
                                Text(if (bangla) "কোড অ্যাক্টিভ করুন" else "Apply Referral Code", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    currentUser: UserEntity,
    entries: List<LeaderboardEntryEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var modeTab by remember { mutableIntStateOf(0) } // 0 = MONTHLY, 1 = LIFETIME

    val sortedEntries = remember(entries, modeTab) {
        if (modeTab == 0) {
            entries.sortedWith(
                compareByDescending<LeaderboardEntryEntity> { it.monthlyWon }
                    .thenByDescending { it.matchesPlayed }
            )
        } else {
            entries.sortedWith(
                compareByDescending<LeaderboardEntryEntity> { it.totalWon }
                    .thenByDescending { it.matchesPlayed }
            )
        }.take(50)
    }

    val myRankIndex = remember(sortedEntries, currentUser.authUid) {
        sortedEntries.indexOfFirst { it.authUid == currentUser.authUid }
    }
    val topPlayer = sortedEntries.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("leaderboard_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Column {
                            Text("Leaderboard", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("Top 50 FLCO Arena Champions", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = modeTab == 0,
                            onClick = { modeTab = 0 },
                            label = { Text("MONTHLY") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberGold,
                                selectedLabelColor = InkDark,
                                containerColor = SlateSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = modeTab == 1,
                            onClick = { modeTab = 1 },
                            label = { Text("LIFETIME") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrange,
                                selectedLabelColor = TextPrimary,
                                containerColor = SlateSurfaceElevated,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (topPlayer != null) {
                    item {
                        val topWon = if (modeTab == 0) topPlayer.monthlyWon else topPlayer.totalWon
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, CyberGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(CyberGoldContainer, SlateSurface)
                                        )
                                    )
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(color = CyberGold, shape = CircleShape, modifier = Modifier.size(48.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.EmojiEvents, contentDescription = "Top #1", tint = InkDark, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text("#1 TOP PLAYER", style = MaterialTheme.typography.labelSmall, color = CyberGold, fontWeight = FontWeight.Bold)
                                        Text(topPlayer.playerName, style = MaterialTheme.typography.titleLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "ID: ${topPlayer.userId} • ${topPlayer.matchesPlayed} matches",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = "৳${topWon.toInt()}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    color = NeonEmerald
                                )
                            }
                        }
                    }
                }

                if (sortedEntries.isEmpty()) {
                    item {
                        EmptyArenaCard(
                            title = "Leaderboard Initializing",
                            subtitle = "Play matches and win prizes to claim the #1 spot!"
                        )
                    }
                } else {
                    itemsIndexed(sortedEntries, key = { _, item -> item.authUid }) { index, entry ->
                        val rank = index + 1
                        val wonVal = if (modeTab == 0) entry.monthlyWon else entry.totalWon
                        val isMe = entry.authUid == currentUser.authUid
                        val rankColor = when (rank) {
                            1 -> CyberGold
                            2 -> CyanTactical
                            3 -> EmberOrangeBright
                            else -> TextSecondary
                        }
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isMe) EmberOrangeContainer else SlateSurface
                            ),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (isMe) CyberGold else SlateOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#$rank",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = rankColor,
                                        modifier = Modifier.width(42.dp)
                                    )
                                    Column {
                                        Text(
                                            text = entry.playerName + if (isMe) " (You)" else "",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "ID: ${entry.userId} • ${entry.matchesPlayed} matches",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = "৳${wonVal.toInt()}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonEmerald
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sticky YOUR RANK Bar
        Surface(
            color = SlateSurfaceElevated,
            border = BorderStroke(1.dp, CyberGold.copy(alpha = 0.6f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("YOUR RANK", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                    Text(
                        text = if (myRankIndex >= 0) "#${myRankIndex + 1} • ${currentUser.playerName}" else "Top 50+ • ${currentUser.playerName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                val myDisplayWon = if (modeTab == 0 && myRankIndex >= 0) sortedEntries[myRankIndex].monthlyWon else currentUser.totalWon
                Text(
                    text = "৳${myDisplayWon.toInt()} (${currentUser.matchesPlayed}M)",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NeonEmerald
                )
            }
        }
    }
}

@Composable
fun AllStatementsScreen(
    transactions: List<WalletTransactionEntity>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filtered = remember(transactions, searchQuery, selectedFilter) {
        transactions.filter { tx ->
            val matchesFilter = when (selectedFilter) {
                "Deposit" -> tx.type == TransactionType.DEPOSIT || tx.type == TransactionType.ADMIN_CREDIT
                "Withdraw" -> tx.type == TransactionType.WITHDRAW
                "Participation" -> tx.type in listOf(
                    TransactionType.ENTRY_FEE,
                    TransactionType.PRIZE,
                    TransactionType.REFUND,
                    TransactionType.GIFT_SENT,
                    TransactionType.GIFT_RECEIVED,
                    TransactionType.REFERRAL_BONUS
                )
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                tx.type.lowercase().contains(q) ||
                tx.method.lowercase().contains(q) ||
                tx.referenceCode.lowercase().contains(q) ||
                tx.accountOrSender.lowercase().contains(q) ||
                tx.note.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Surface(color = SlateSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(bottom = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("statements_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Column {
                        Text("All Statements", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("${filtered.size} transactions", style = MaterialTheme.typography.labelSmall, color = CyberGold)
                    }
                }
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search TrxID, method, match, or note...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    colors = flcoFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("statements_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Deposit", "Withdraw", "Participation").forEach { chip ->
                        FilterChip(
                            selected = selectedFilter == chip,
                            onClick = { selectedFilter = chip },
                            label = { Text(chip) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmberOrange,
                                selectedLabelColor = TextPrimary,
                                containerColor = SlateSurfaceElevated,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, SlateOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = TextMuted, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No Matching Statements", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Try another filter or search keyword.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    TransactionRowCard(tx)
                }
            }
        }
    }
}

fun formatAmount(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        amount.toInt().toString()
    } else {
        String.format(Locale.US, "%.2f", amount)
    }
}

fun shareText(context: Context, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}

fun openExternalUrlOrCopy(context: Context, label: String, rawUrl: String, copyValue: String = rawUrl) {
    val trimmed = rawUrl.trim()
    val url = if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        trimmed
    } else if (trimmed.startsWith("@")) {
        "https://t.me/${trimmed.removePrefix("@")}"
    } else {
        trimmed
    }
    val opened = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }.isSuccess
    if (!opened) {
        copyText(context, label, copyValue)
        Toast.makeText(context, "$label copied: $copyValue", Toast.LENGTH_SHORT).show()
    }
}
