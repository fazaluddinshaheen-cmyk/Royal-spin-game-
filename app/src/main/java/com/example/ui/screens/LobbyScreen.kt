package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppSettings
import com.example.data.GameCategory
import com.example.data.GameConfig
import com.example.data.LeaderboardEntry
import com.example.data.UserProfile
import com.example.data.formatCoins
import com.example.ui.components.CoinIcon
import com.example.ui.components.GameCardArtwork
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.VipShieldBadge
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldRich
import com.example.ui.theme.HotOrange
import com.example.ui.theme.HotRed
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PromoIndigo
import com.example.ui.theme.PromoMagenta
import com.example.ui.theme.PromoPink
import com.example.ui.theme.PromoViolet
import com.example.ui.theme.StageBlueBright
import com.example.ui.theme.StageBlueDark
import com.example.ui.theme.StageBlueMid
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSkyGlow
import com.example.ui.theme.StageSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun LobbyScreen(
    profile: UserProfile?,
    games: List<GameConfig>,
    settings: AppSettings,
    leaderboard: List<LeaderboardEntry>,
    isAdmin: Boolean,
    pendingAdminCount: Int,
    unreadSupportCount: Int = 0,
    onOpenGame: (GameConfig) -> Unit,
    onOpenDeposit: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenLiveChat: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(GameCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var countdownSec by remember { mutableLongStateOf(27_530L) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            countdownSec = if (countdownSec > 0) countdownSec - 1 else 28_800L
        }
    }

    val visibleGames = remember(games, selectedCategory, searchQuery, isAdmin) {
        games
            .filter { isAdmin || it.enabled }
            .filter { selectedCategory == GameCategory.ALL || it.category == selectedCategory.raw }
            .filter {
                searchQuery.isBlank() ||
                    it.title.contains(searchQuery.trim(), ignoreCase = true) ||
                    it.subtitle.contains(searchQuery.trim(), ignoreCase = true)
            }
            .sortedBy { it.sortOrder }
    }

    val heroGames = remember(visibleGames, selectedCategory, searchQuery) {
        if (selectedCategory == GameCategory.ALL && searchQuery.isBlank()) {
            visibleGames.filter { it.featured }.take(3)
        } else {
            emptyList()
        }
    }
    val heroIds = remember(heroGames) { heroGames.map { it.id }.toSet() }
    val gridGames = remember(visibleGames, heroIds) {
        visibleGames.filterNot { it.id in heroIds }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 5
            maxWidth >= 600.dp -> 4
            else -> 3
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Top Glossy Arcade Status Header Bar (matches screenshot!)
            item(key = "header") {
                LobbyTopBar(
                    profile = profile,
                    isAdmin = isAdmin,
                    pendingAdminCount = pendingAdminCount,
                    unreadSupportCount = unreadSupportCount,
                    onAvatarClick = onOpenProfile,
                    onDepositClick = onOpenDeposit,
                    onHistoryClick = onOpenHistory,
                    onLiveChatClick = onOpenLiveChat,
                    onAdminClick = onOpenAdmin
                )
            }

            // 2. Daily Leaderboard Podium Banner
            item(key = "banner") {
                DailyLeaderboardBanner(
                    title = settings.bannerTitle,
                    prizeText = settings.bannerPrizeText,
                    topThree = leaderboard.take(3),
                    onClick = onOpenLeaderboard
                )
            }

            // 3. Category Beveled Pill Strip
            item(key = "categories") {
                CategoryPillBar(
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it }
                )
            }

            // 4. Search Bar
            item(key = "search") {
                SearchGameField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it }
                )
            }

            // 5. Tall Hero Row (Row 1 — 3 signature vertical cards inspired by screenshot)
            if (heroGames.isNotEmpty()) {
                item(key = "hero_row") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        heroGames.forEachIndexed { idx, game ->
                            HeroGameCard(
                                game = game,
                                effectiveRtp = game.effectiveRtp(settings.globalRtpOffset),
                                isAdmin = isAdmin,
                                countdownText = if (idx == 2) formatCountdown(countdownSec) else null,
                                onClick = { onOpenGame(game) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 6. Standard Multi-Column Arcade Grid
            if (gridGames.isEmpty() && heroGames.isEmpty()) {
                item(key = "empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = StageSurface.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, StageBorder.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Casino,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No games match your filter",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Try another category or clear your search.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                val rows = gridGames.chunked(columns)
                items(count = rows.size, key = { r -> "grid_row_$r" }) { rowIdx ->
                    val rowItems = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        rowItems.forEach { game ->
                            CompactGameCard(
                                game = game,
                                effectiveRtp = game.effectiveRtp(settings.globalRtpOffset),
                                isAdmin = isAdmin,
                                onClick = { onOpenGame(game) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 7. Subtle Virtual Coin Entertainment Disclaimer
            item(key = "disclaimer") {
                Text(
                    text = stringResource(R.string.virtual_coins_notice),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun LobbyTopBar(
    profile: UserProfile?,
    isAdmin: Boolean,
    pendingAdminCount: Int,
    unreadSupportCount: Int,
    onAvatarClick: () -> Unit,
    onDepositClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onLiveChatClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        StageBlueBright.copy(alpha = 0.85f),
                        StageBlueDark.copy(alpha = 0.95f)
                    )
                )
            )
            .border(1.5.dp, StageSkyGlow.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        // Player Avatar
        PlayerAvatar(
            avatarIndex = profile?.avatarIndex ?: 0L,
            size = 42.dp,
            modifier = Modifier
                .clickable(onClick = onAvatarClick)
                .testTag("lobby_avatar_button")
        )

        // VIP Shield
        VipShieldBadge(vipLevel = profile?.vipLevel ?: 1L)

        // Coin Balance Pill with '+' Quick Top-Up
        Row(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(StageNavy.copy(alpha = 0.9f))
                .border(1.dp, GoldBright.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .clickable(onClick = onDepositClick)
                .testTag("lobby_balance_pill")
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoinIcon(size = 24.dp)
            Text(
                text = formatCoins(profile?.balance ?: 0.0),
                color = GoldBright,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(GoldCream, GoldBright, HotOrange))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add virtual coins",
                    tint = StageNavy,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Wallet shortcut
        GlossyHeaderIconButton(
            icon = Icons.Filled.AccountBalanceWallet,
            contentDescription = "Open wallet",
            onClick = onDepositClick,
            testTagName = "header_wallet_btn"
        )

        // History shortcut (compact for players; admins access via Earn tab to preserve space)
        if (!isAdmin) {
            GlossyHeaderIconButton(
                icon = Icons.Filled.History,
                contentDescription = "Play history",
                onClick = onHistoryClick,
                testTagName = "header_history_btn"
            )
        }

        // Live Support Chat shortcut (with unread badge)
        GlossyHeaderIconButton(
            icon = Icons.Filled.SupportAgent,
            contentDescription = "Live support chat",
            badgeCount = unreadSupportCount,
            onClick = onLiveChatClick,
            testTagName = "header_chat_btn"
        )

        // Separate Admin Portal shortcut (protected by Master Code)
        if (isAdmin) {
            GlossyHeaderIconButton(
                icon = Icons.Filled.AdminPanelSettings,
                contentDescription = "Admin control panel",
                highlightGold = true,
                badgeCount = pendingAdminCount,
                onClick = onAdminClick,
                testTagName = "header_admin_btn"
            )
        }
    }
}

@Composable
private fun GlossyHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    highlightGold: Boolean = false,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    testTagName: String
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (highlightGold) {
                    Brush.verticalGradient(listOf(GoldBright, GoldAmber))
                } else {
                    Brush.verticalGradient(listOf(StageSkyGlow.copy(alpha = 0.85f), StageBlueMid))
                }
            )
            .border(
                1.dp,
                if (highlightGold) GoldCream else Color.White.copy(alpha = 0.45f),
                RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTagName),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlightGold) StageNavy else Color.White,
            modifier = Modifier.size(20.dp)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(HotRed)
                    .border(1.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 9) "!" else badgeCount.toString(),
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun DailyLeaderboardBanner(
    title: String,
    prizeText: String,
    topThree: List<LeaderboardEntry>,
    onClick: () -> Unit
) {
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(PromoIndigo, PromoViolet, PromoMagenta.copy(alpha = 0.85f), PromoIndigo)
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(listOf(GoldBright, PromoPink, GoldBright)),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("leaderboard_banner")
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Headline & Prize Pool
            Column(
                modifier = Modifier.weight(1.25f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title.uppercase(),
                    color = GoldCream,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "win from",
                    color = TextSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = prizeText,
                    color = GoldBright,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    lineHeight = 24.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Tap to view live player rankings",
                    color = GoldCream.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Right Mini Podium (2nd, 1st, 3rd)
            Row(
                modifier = Modifier.weight(0.95f),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom
            ) {
                PodiumSlot(
                    rank = "2nd",
                    entry = second,
                    fallbackScore = "11,777",
                    pedestalHeight = 22.dp,
                    accent = Color(0xFFE2E8F0)
                )
                PodiumSlot(
                    rank = "1st",
                    entry = first,
                    fallbackScore = "17,777",
                    pedestalHeight = 30.dp,
                    accent = GoldBright,
                    showCrown = true
                )
                PodiumSlot(
                    rank = "3rd",
                    entry = third,
                    fallbackScore = "7,777",
                    pedestalHeight = 18.dp,
                    accent = HotOrange
                )
            }
        }
    }
}

@Composable
private fun PodiumSlot(
    rank: String,
    entry: LeaderboardEntry?,
    fallbackScore: String,
    pedestalHeight: androidx.compose.ui.unit.Dp,
    accent: Color,
    showCrown: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(44.dp)
    ) {
        if (showCrown) {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(12.dp)
            )
        } else {
            Text(text = rank, color = accent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
        PlayerAvatar(
            avatarIndex = entry?.avatarIndex ?: if (showCrown) 1L else 2L,
            size = if (showCrown) 28.dp else 23.dp,
            borderColor = accent
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight)
                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                .background(
                    Brush.verticalGradient(listOf(PromoMagenta, PromoIndigo))
                )
                .border(0.8.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (entry != null) formatCoins(entry.totalWon) else fallbackScore,
                color = GoldBright,
                fontSize = 7.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun CategoryPillBar(
    selected: GameCategory,
    onSelect: (GameCategory) -> Unit
) {
    val tabs = listOf(
        Triple(GameCategory.ALL, Icons.Filled.CalendarMonth, false),
        Triple(GameCategory.SLOTS, Icons.Filled.Casino, false),
        Triple(GameCategory.FISHING, Icons.Filled.Phishing, false),
        Triple(GameCategory.CRASH, Icons.Filled.RocketLaunch, true),
        Triple(GameCategory.WHEEL, Icons.Filled.Explore, false)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF7EC0FA), Color(0xFF4A90D9), Color(0xFF2B63B8))
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (category, icon, isHot) ->
            val isSelected = category == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (isSelected) {
                            Brush.verticalGradient(listOf(GoldCream, GoldBright, GoldRich))
                        } else {
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .then(
                        if (isSelected) Modifier.border(1.dp, Color.White, RoundedCornerShape(18.dp))
                        else Modifier
                    )
                    .clickable { onSelect(category) }
                    .testTag("cat_${category.raw.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category.label,
                        tint = if (isSelected) StageNavy else StageNavy.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                    if (isSelected) {
                        Text(
                            text = category.label.uppercase(),
                            color = StageNavy,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
                if (isHot && !isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 1.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(HotRed)
                            .padding(horizontal = 3.dp, vertical = 0.5.dp)
                    ) {
                        Text(
                            text = "Hot",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchGameField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(StageBlueDark.copy(alpha = 0.82f))
            .border(1.dp, StageSkyGlow.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = StageSkyGlow,
            modifier = Modifier.size(20.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_game_hint),
                    color = TextSecondary.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                cursorBrush = SolidColor(GoldBright),
                textStyle = TextStyle(
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_game_input")
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear search",
                tint = TextSecondary,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onQueryChange("") }
            )
        }
    }
}

@Composable
private fun HeroGameCard(
    game: GameConfig,
    effectiveRtp: Int,
    isAdmin: Boolean,
    countdownText: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.57f)
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(listOf(GoldCream, GoldBright, GoldDeep, GoldBright)),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}")
    ) {
        GameCardArtwork(
            artworkKey = game.artworkKey,
            contentDescription = game.title,
            modifier = Modifier.fillMaxSize()
        )

        // Dim overlay if disabled (visible only to Admin)
        if (!game.enabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "DISABLED",
                    color = HotRed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }

        // Bottom readable vignette
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(82.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, StageNavy.copy(alpha = 0.78f), StageNavy.copy(alpha = 0.96f))
                    )
                )
        )

        // Floating Jackpot pill (on high jackpot hero cards)
        if (game.jackpotPool >= 4_000_000) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "JACKPOT",
                    color = GoldBright,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(StageBlueDark.copy(alpha = 0.92f))
                        .border(1.dp, GoldBright, RoundedCornerShape(8.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = formatCoins(game.jackpotPool),
                        color = GoldCream,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }

        // Admin RTP badge indicator
        if (isAdmin) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StageNavy.copy(alpha = 0.85f))
                    .border(0.8.dp, EmeraldBright, RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$effectiveRtp%",
                    color = EmeraldBright,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Countdown timer pill (matching screenshot right hero card)
        if (countdownText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(PromoPink, PromoMagenta)))
                    .border(1.dp, GoldCream, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = countdownText,
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Title + Green Play Orb
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, bottom = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = game.title.uppercase(),
                fontFamily = CinzelFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                color = GoldBright,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "PLAY",
                color = GoldCream,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Glowing green circular launch button (inspired by screenshot badge)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(EmeraldBright, EmeraldMid, EmeraldDeep)))
                .border(1.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.play_game_cd),
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun CompactGameCard(
    game: GameConfig,
    effectiveRtp: Int,
    isAdmin: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.92f)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.6.dp,
                brush = Brush.verticalGradient(listOf(GoldBright, GoldDeep)),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}")
    ) {
        GameCardArtwork(
            artworkKey = game.artworkKey,
            contentDescription = game.title,
            modifier = Modifier.fillMaxSize()
        )

        if (!game.enabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "OFF",
                    color = HotRed,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            }
        }

        // Bottom gradient for crisp label legibility
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, StageNavy.copy(alpha = 0.85f), StageNavy)
                    )
                )
        )

        // HOT or NEW badge
        when (game.badge) {
            "HOT" -> Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(HotRed, HotOrange)))
                    .border(0.8.dp, GoldCream, RoundedCornerShape(8.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = GoldCream,
                    modifier = Modifier.size(10.dp)
                )
                Text(
                    text = "Hot",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            "NEW" -> Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldBright)))
                    .border(0.8.dp, Color.White, RoundedCornerShape(8.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "New",
                    color = StageNavy,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Jackpot pill if > 0
        if (game.jackpotPool >= 1_000_000) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StageBlueDark.copy(alpha = 0.92f))
                    .border(0.8.dp, GoldBright, RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = formatCoins(game.jackpotPool),
                    color = GoldBright,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        } else if (isAdmin) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(StageNavy.copy(alpha = 0.85f))
                    .border(0.8.dp, EmeraldBright, RoundedCornerShape(6.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$effectiveRtp%",
                    color = EmeraldBright,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Game Title
        Text(
            text = game.title.uppercase(),
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 10.sp,
            lineHeight = 11.sp,
            color = GoldCream,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, end = 26.dp, bottom = 5.dp)
        )

        // Green Play orb
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(EmeraldBright, EmeraldDeep)))
                .border(1.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.play_game_cd),
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

private fun formatCountdown(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return String.format("%02d:%02d:%02d", h, m, s)
}
