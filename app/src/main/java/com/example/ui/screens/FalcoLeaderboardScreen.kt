package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LeaderboardEntryEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.CyberGold
import com.example.ui.theme.FalcoCrimson
import com.example.ui.theme.FalcoCrimsonGlow
import com.example.ui.theme.HomeBellBg
import com.example.ui.theme.HomeBellInk
import com.example.ui.theme.HomeBorderSoft
import com.example.ui.theme.HomeCanvasBg
import com.example.ui.theme.HomeInkPrimary
import com.example.ui.theme.HomeInkSecondary
import com.example.ui.theme.HomeSurfaceTinted
import com.example.ui.theme.HomeSurfaceWhite
import com.example.ui.theme.HomeWalletBg
import com.example.ui.theme.HomeWalletInk
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LeaderboardAvatarAmber
import com.example.ui.theme.LeaderboardAvatarBlue
import com.example.ui.theme.LeaderboardAvatarEmerald
import com.example.ui.theme.LeaderboardAvatarIndigo
import com.example.ui.theme.LeaderboardAvatarPink
import com.example.ui.theme.LeaderboardAvatarViolet
import com.example.ui.theme.LeaderboardBronze
import com.example.ui.theme.LeaderboardBronzeDark
import com.example.ui.theme.LeaderboardGold
import com.example.ui.theme.LeaderboardGoldDark
import com.example.ui.theme.LeaderboardHeroEnd
import com.example.ui.theme.LeaderboardHeroMid
import com.example.ui.theme.LeaderboardHeroStart
import com.example.ui.theme.LeaderboardProgressActive
import com.example.ui.theme.LeaderboardSilver
import com.example.ui.theme.LeaderboardSilverDark
import com.example.ui.theme.ModeBlueEnd
import com.example.util.FalcoProBadge
import com.example.util.PlayerProfileAvatar

private val leaderboardAvatarPalette = listOf(
    LeaderboardAvatarIndigo,
    LeaderboardAvatarAmber,
    LeaderboardAvatarPink,
    LeaderboardAvatarEmerald,
    LeaderboardAvatarViolet,
    LeaderboardAvatarBlue
)

@Composable
fun FalcoLeaderboardShowcaseScreen(
    currentUser: UserEntity,
    entries: List<LeaderboardEntryEntity>,
    alertCount: Int = 0,
    onWalletClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var modeTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Most Wins, 1 = Most Kills
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val sortedEntries = remember(entries, modeTab) {
        if (modeTab == 0) {
            entries.sortedWith(
                compareByDescending<LeaderboardEntryEntity> { it.totalWon }
                    .thenByDescending { it.matchesPlayed }
                    .thenByDescending { it.totalKills }
            )
        } else {
            entries.sortedWith(
                compareByDescending<LeaderboardEntryEntity> { it.totalKills }
                    .thenByDescending { it.totalWon }
                    .thenByDescending { it.matchesPlayed }
            )
        }.take(50)
    }

    val normalizedQuery = remember(searchQuery) { searchQuery.trim().lowercase() }
    val rankedWithIndices = remember(sortedEntries) {
        sortedEntries.mapIndexed { idx, item -> (idx + 1) to item }
    }
    val listRows = remember(rankedWithIndices, normalizedQuery) {
        if (normalizedQuery.isEmpty()) {
            rankedWithIndices.drop(3)
        } else {
            rankedWithIndices.filter { (_, entry) ->
                entry.playerName.lowercase().contains(normalizedQuery) ||
                    entry.userId.lowercase().contains(normalizedQuery)
            }
        }
    }

    val maxTabScore = remember(sortedEntries, modeTab) {
        if (modeTab == 0) {
            (sortedEntries.maxOfOrNull { it.totalWon } ?: 0.0).coerceAtLeast(1.0)
        } else {
            (sortedEntries.maxOfOrNull { it.totalKills } ?: 0).toDouble().coerceAtLeast(1.0)
        }
    }

    val myRankIndex = remember(sortedEntries, currentUser.authUid) {
        sortedEntries.indexOfFirst { it.authUid == currentUser.authUid }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeCanvasBg)
    ) {
        LeaderboardShowcaseTopBar(
            walletBalance = currentUser.walletBalance,
            alertCount = alertCount,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onWalletClick = onWalletClick,
            onNotificationsClick = onNotificationsClick,
            onBack = onBack
        )

        Box(modifier = Modifier.weight(1f)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LeaderboardHeroPodiumCard(
                        topThree = sortedEntries.take(3),
                        modeTab = modeTab,
                        onSelectTab = { modeTab = it }
                    )
                }

                item {
                    Surface(
                        color = HomeSurfaceWhite,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, HomeBorderSoft),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Text(
                                text = if (normalizedQuery.isEmpty()) {
                                    "Other Players"
                                } else {
                                    "Search Results (${listRows.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = HomeInkSecondary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )

                            if (listRows.isEmpty()) {
                                Text(
                                    text = when {
                                        normalizedQuery.isNotEmpty() -> "No players found for \"$searchQuery\""
                                        sortedEntries.isEmpty() -> "Play matches & earn prizes to claim the #1 podium!"
                                        else -> "More champions will appear here as players compete."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HomeInkSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 22.dp)
                                )
                            } else {
                                listRows.forEachIndexed { rowIdx, (rank, entry) ->
                                    val isMe = entry.authUid == currentUser.authUid
                                    val scoreRatio = if (modeTab == 0) {
                                        (entry.totalWon / maxTabScore).toFloat().coerceIn(0.08f, 1f)
                                    } else {
                                        (entry.totalKills.toDouble() / maxTabScore).toFloat().coerceIn(0.08f, 1f)
                                    }
                                    LeaderboardPlayerListRow(
                                        rank = rank,
                                        entry = entry,
                                        modeTab = modeTab,
                                        isMe = isMe,
                                        progressFraction = scoreRatio,
                                        avatarColor = leaderboardAvatarPalette[(rank - 1).coerceAtLeast(0) % leaderboardAvatarPalette.size]
                                    )
                                    if (rowIdx < listRows.lastIndex) {
                                        HorizontalDivider(
                                            color = HomeBorderSoft.copy(alpha = 0.55f),
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom "Your Rank" Bar
            Surface(
                color = HomeSurfaceWhite,
                border = BorderStroke(1.dp, HomeBorderSoft),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "YOUR RANK",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = HomeBellInk
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (myRankIndex >= 0) {
                                    "#${myRankIndex + 1} • ${currentUser.playerName}"
                                } else {
                                    "Unranked • ${currentUser.playerName}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = HomeInkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (currentUser.proBadgeEnabled) {
                                FalcoProBadge(size = 17.dp)
                            }
                        }
                    }
                    Surface(
                        color = if (modeTab == 0) HomeWalletBg else FalcoCrimson.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        val rightText = if (modeTab == 0) {
                            "৳${formatAmount(currentUser.totalWon)} • ${currentUser.matchesPlayed}M"
                        } else {
                            "${currentUser.totalKills} Kills • ${currentUser.matchesPlayed}M"
                        }
                        Text(
                            text = rightText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = if (modeTab == 0) HomeWalletInk else FalcoCrimson,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardShowcaseTopBar(
    walletBalance: Double,
    alertCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onWalletClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onBack: () -> Unit
) {
    Surface(
        color = HomeCanvasBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("leaderboard_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = HomeInkPrimary
                )
            }

            Text(
                text = "Leaderboard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = HomeInkPrimary,
                maxLines = 1
            )

            Surface(
                color = HomeSurfaceWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, HomeBorderSoft),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search players",
                        tint = HomeInkSecondary,
                        modifier = Modifier.size(15.dp)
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
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            cursorBrush = SolidColor(HomeBellInk),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("leaderboard_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = HomeInkSecondary,
                            modifier = Modifier
                                .size(15.dp)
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
                    .testTag("leaderboard_wallet_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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
                        text = "৳${formatAmount(walletBalance)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = HomeWalletInk,
                        maxLines = 1
                    )
                }
            }

            Surface(
                color = HomeBellBg,
                shape = CircleShape,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onNotificationsClick)
                    .testTag("leaderboard_notifications_button")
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
                            contentDescription = "Alerts",
                            tint = HomeBellInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardHeroPodiumCard(
    topThree: List<LeaderboardEntryEntity>,
    modeTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = LeaderboardHeroMid),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LeaderboardHeroStart,
                            LeaderboardHeroMid,
                            LeaderboardHeroEnd
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            CyberGold.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.45f),
                        radius = size.width * 0.48f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = size.width * 0.48f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 0.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Row: Podium Icon + Leaderboard Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Leaderboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Top players ranking",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // Segmented Toggle: Most Wins | Most Kills
                Surface(
                    color = Color.Black.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LeaderboardSegmentPill(
                            label = "Most Wins",
                            selected = modeTab == 0,
                            onClick = { onSelectTab(0) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("leaderboard_tab_wins")
                        )
                        LeaderboardSegmentPill(
                            label = "Most Kills",
                            selected = modeTab == 1,
                            onClick = { onSelectTab(1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("leaderboard_tab_kills")
                        )
                    }
                }

                // 3-Step Podium: 2nd (Left) - 1st (Center) - 3rd (Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    PodiumStageColumn(
                        rank = 2,
                        entry = second,
                        modeTab = modeTab,
                        medalSize = 54.dp,
                        pillarHeight = 48.dp,
                        modifier = Modifier.weight(1f)
                    )
                    PodiumStageColumn(
                        rank = 1,
                        entry = first,
                        modeTab = modeTab,
                        medalSize = 68.dp,
                        pillarHeight = 68.dp,
                        modifier = Modifier.weight(1.12f)
                    )
                    PodiumStageColumn(
                        rank = 3,
                        entry = third,
                        modeTab = modeTab,
                        medalSize = 50.dp,
                        pillarHeight = 36.dp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) HomeSurfaceWhite else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) HomeInkPrimary else Color.White.copy(alpha = 0.9f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PodiumStageColumn(
    rank: Int,
    entry: LeaderboardEntryEntity?,
    modeTab: Int,
    medalSize: Dp,
    pillarHeight: Dp,
    modifier: Modifier = Modifier
) {
    val playerName = entry?.playerName?.ifBlank { "Player" } ?: "Open Slot"
    val metricText = when {
        entry == null -> if (modeTab == 0) "৳0" else "0 Kills"
        modeTab == 0 -> "৳${formatAmount(entry.totalWon)}"
        else -> "${entry.totalKills} Kills"
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        PodiumMedalEmblem(
            rank = rank,
            size = medalSize
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = playerName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (entry?.proBadgeEnabled == true) {
                FalcoProBadge(size = 15.dp)
            }
        }

        Text(
            text = metricText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (rank == 1) 13.sp else 12.sp,
            color = LeaderboardGold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pillarHeight)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (rank == 1) 0.28f else 0.20f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    )
                )
                .border(
                    width = 0.8.dp,
                    color = Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$rank",
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (rank == 1) 28.sp else 22.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun PodiumMedalEmblem(
    rank: Int,
    size: Dp
) {
    val (ringLight, ringDark, ribbonColor, rankLabel, tierLabel) = when (rank) {
        1 -> MedalPalette(LeaderboardGold, LeaderboardGoldDark, FalcoCrimson, "1st", "GOLD")
        2 -> MedalPalette(LeaderboardSilver, LeaderboardSilverDark, ModeBlueEnd, "2nd", "SILVER")
        else -> MedalPalette(LeaderboardBronze, LeaderboardBronzeDark, HomeWalletInk, "3rd", "BRONZE")
    }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height * 0.46f
            val radius = this.size.minDimension * 0.34f

            // Subtle outer glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ringLight.copy(alpha = 0.38f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = radius * 1.55f
                ),
                center = Offset(cx, cy),
                radius = radius * 1.55f
            )

            // Bottom ribbon tails
            val leftRibbon = Path().apply {
                moveTo(cx - radius * 0.45f, cy + radius * 0.65f)
                lineTo(cx - radius * 0.62f, this@Canvas.size.height * 0.97f)
                lineTo(cx - radius * 0.25f, this@Canvas.size.height * 0.85f)
                lineTo(cx - radius * 0.05f, cy + radius * 0.75f)
                close()
            }
            val rightRibbon = Path().apply {
                moveTo(cx + radius * 0.45f, cy + radius * 0.65f)
                lineTo(cx + radius * 0.62f, this@Canvas.size.height * 0.97f)
                lineTo(cx + radius * 0.25f, this@Canvas.size.height * 0.85f)
                lineTo(cx + radius * 0.05f, cy + radius * 0.75f)
                close()
            }
            drawPath(leftRibbon, color = ribbonColor)
            drawPath(rightRibbon, color = ribbonColor)

            // Crown silhouette on top of medal
            val crownPath = Path().apply {
                val crownBottom = cy - radius * 0.92f
                val crownTop = cy - radius * 1.38f
                moveTo(cx - radius * 0.42f, crownBottom)
                lineTo(cx - radius * 0.48f, crownTop + radius * 0.14f)
                lineTo(cx - radius * 0.18f, crownBottom - radius * 0.16f)
                lineTo(cx, crownTop)
                lineTo(cx + radius * 0.18f, crownBottom - radius * 0.16f)
                lineTo(cx + radius * 0.48f, crownTop + radius * 0.14f)
                lineTo(cx + radius * 0.42f, crownBottom)
                close()
            }
            drawPath(crownPath, color = ringLight)

            // Metallic medal body + outer ring
            drawCircle(
                brush = Brush.verticalGradient(listOf(ringLight, ringDark)),
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.65f),
                radius = radius * 0.86f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = size * 0.08f)
        ) {
            if (rank == 1) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.95f),
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = rankLabel,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (rank == 1) 13.sp else 11.sp,
                lineHeight = 12.sp,
                color = Color.White
            )
            Text(
                text = tierLabel,
                fontWeight = FontWeight.Bold,
                fontSize = if (rank == 1) 8.sp else 7.sp,
                lineHeight = 8.sp,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

private data class MedalPalette(
    val light: Color,
    val dark: Color,
    val ribbon: Color,
    val rankLabel: String,
    val tierLabel: String
)

@Composable
private fun LeaderboardPlayerListRow(
    rank: Int,
    entry: LeaderboardEntryEntity,
    modeTab: Int,
    isMe: Boolean,
    progressFraction: Float,
    avatarColor: Color
) {
    val initial = entry.playerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
    val subtitle = if (modeTab == 0) {
        "${entry.matchesPlayed} Matches • ${entry.totalKills} Kills"
    } else {
        "${entry.matchesPlayed} Matches • ৳${formatAmount(entry.totalWon)}"
    }
    val metricValue = if (modeTab == 0) {
        "৳${formatAmount(entry.totalWon)}"
    } else {
        "${entry.totalKills} Kills"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isMe) HomeBellBg.copy(alpha = 0.45f) else Color.Transparent)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "$rank",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (isMe) HomeBellInk else HomeInkSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(24.dp)
        )

        PlayerProfileAvatar(
            profileImageBase64 = entry.profileImageBase64,
            fallbackName = entry.playerName.ifBlank { initial },
            size = 40.dp,
            showProBadge = entry.proBadgeEnabled,
            badgeSize = 16.dp,
            accentColor = avatarColor,
            borderColor = avatarColor.copy(alpha = 0.7f)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = entry.playerName.ifBlank { "Player" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = HomeInkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (entry.proBadgeEnabled) {
                    FalcoProBadge(size = 16.dp)
                }
                if (isMe) {
                    Surface(
                        color = HomeBellBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "You",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = HomeBellInk,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = HomeInkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Thin purple score indicator bar matching the screenshot
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(HomeSurfaceTinted)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(LeaderboardProgressActive)
                )
            }
        }

        Text(
            text = metricValue,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = if (modeTab == 0) HomeWalletInk else FalcoCrimson,
            maxLines = 1
        )
    }
}
