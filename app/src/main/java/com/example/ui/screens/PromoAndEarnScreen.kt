package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.data.GameHistoryRecord
import com.example.data.LeaderboardEntry
import com.example.data.UserProfile
import com.example.data.formatCoins
import com.example.data.nextVipThreshold
import com.example.ui.components.CoinIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.VipShieldBadge
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.HotOrange
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PromoIndigo
import com.example.ui.theme.PromoMagenta
import com.example.ui.theme.PromoViolet
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSurface
import com.example.ui.theme.StageSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PromoScreen(
    profile: UserProfile?,
    settings: AppSettings,
    leaderboard: List<LeaderboardEntry>,
    busy: Boolean,
    onClaimDailyBonus: () -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToLobby)
    val todayEpoch = remember { System.currentTimeMillis() / 86_400_000L }
    val claimedToday = (profile?.lastBonusEpochDay ?: 0L) >= todayEpoch
    val streak = profile?.dailyStreak ?: 0L
    val baseDaily = settings.dailyBonusCoins

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily Check-In Bonus Card
        item(key = "daily_checkin") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(PromoIndigo, PromoViolet, PromoMagenta)))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DAILY CHECK-IN BONUS",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldCream,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Streak: $streak day${if (streak == 1L) "" else "s"}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                                color = GoldBright
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (day in 1..7) {
                            val activeMod = (streak % 7L).toInt()
                            val completed = if (claimedToday) day <= (if (activeMod == 0 && streak > 0) 7 else activeMod)
                            else day <= activeMod
                            val reward = baseDaily + (day - 1) * 50.0
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = if (completed) EmeraldBright.copy(alpha = 0.25f) else StageNavy.copy(alpha = 0.7f),
                                border = BorderStroke(
                                    1.dp,
                                    if (completed) EmeraldBright else GoldBright.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("D$day", color = GoldCream, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    if (completed) {
                                        Icon(Icons.Filled.CheckCircle, null, tint = EmeraldBright, modifier = Modifier.size(16.dp))
                                    } else {
                                        CoinIcon(size = 15.dp)
                                    }
                                    Text(
                                        text = reward.toInt().toString(),
                                        color = GoldBright,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    GoldPrimaryButton(
                        text = if (claimedToday) "Claimed Today — Come Back Tomorrow"
                        else if (busy) "Claiming..." else "Claim Daily Virtual Coins",
                        enabled = !claimedToday && !busy,
                        onClick = onClaimDailyBonus,
                        testTagName = "claim_daily_bonus_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Leaderboard Section
        item(key = "lb_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.EmojiEvents, null, tint = GoldBright, modifier = Modifier.size(22.dp))
                Text(
                    text = "LIVE LEADERBOARD (${settings.bannerPrizeText})",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (leaderboard.isEmpty()) {
            item(key = "lb_empty") {
                GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                    Text(
                        text = "Spin any game to post your score on the live leaderboard!",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(20.dp)
                    )
                }
            }
        } else {
            itemsIndexed(leaderboard, key = { _, e -> e.userId }) { idx, entry ->
                val rank = idx + 1
                val rankColor = when (rank) {
                    1 -> GoldBright
                    2 -> Color(0xFFE2E8F0)
                    3 -> HotOrange
                    else -> TextSecondary
                }
                val isMe = entry.userId == profile?.userId
                GlassCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    borderColor = if (isMe) GoldBright else StageBorder.copy(alpha = 0.35f),
                    backgroundColor = if (isMe) StageSurfaceElevated else StageSurface.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "#$rank",
                            color = rankColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            modifier = Modifier.width(34.dp)
                        )
                        PlayerAvatar(avatarIndex = entry.avatarIndex, size = 36.dp, borderColor = rankColor)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.displayName + if (isMe) " (You)" else "",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "VIP ${entry.vipLevel} • Best win ${formatCoins(entry.biggestWin)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CoinIcon(size = 16.dp)
                            Text(
                                text = formatCoins(entry.totalWon),
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EarnScreen(
    profile: UserProfile?,
    history: List<GameHistoryRecord>,
    onCopied: (String) -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToLobby)
    val clipboard = LocalClipboardManager.current
    val currentVip = profile?.vipLevel ?: 1L
    val wagered = profile?.totalWagered ?: 0.0
    val nextGoal = nextVipThreshold(currentVip)
    val progress = if (currentVip >= 10L) 1f else (wagered / nextGoal).toFloat().coerceIn(0f, 1f)
    val df = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // VIP Progress Card
        item(key = "vip_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                borderColor = GoldBright.copy(alpha = 0.7f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        VipShieldBadge(vipLevel = currentVip)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VIP LEVEL $currentVip",
                                color = GoldBright,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (currentVip >= 10L) "Maximum Royal Tier unlocked!"
                                else "${formatCoins(wagered)} / ${formatCoins(nextGoal)} coins played to VIP ${currentVip + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = GoldBright,
                        trackColor = StageNavy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatMini("Total Won", formatCoins(profile?.totalWon ?: 0.0), EmeraldBright)
                        StatMini("Total Played", formatCoins(wagered), GoldCream)
                        StatMini("Rounds", (profile?.spinsCount ?: 0L).toString(), GoldBright)
                    }
                }
            }
        }

        // Referral Invite Card
        item(key = "ref_card") {
            val code = profile?.referralCode ?: "RSPIN888"
            GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Share, null, tint = GoldBright, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Invite Friends Code",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Share your club code so friends can join Royal Spin lounge with 1,000 starter virtual coins.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StageNavy,
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                clipboard.setText(AnnotatedString(code))
                                onCopied("Copied invite code: $code")
                            }
                            .testTag("copy_referral_code")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = code,
                                color = GoldBright,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                letterSpacing = 2.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, null, tint = GoldCream, modifier = Modifier.size(16.dp))
                                Text("COPY", color = GoldCream, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Recent Play History
        item(key = "history_hdr") {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp).padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.History, null, tint = GoldBright, modifier = Modifier.size(20.dp))
                Text(
                    text = "Recent Play History (${history.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldCream,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (history.isEmpty()) {
            item(key = "hist_empty") {
                GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                    Text(
                        text = "No rounds played yet. Open any game in the lobby to spin!",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(20.dp)
                    )
                }
            }
        } else {
            items(history, key = { it.id }) { rec ->
                val isWin = rec.payoutAmount > 0
                val timeStr = rec.createdAt?.toDate()?.let { df.format(it) } ?: "Just now"
                GlassCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    borderColor = if (isWin) EmeraldBright.copy(alpha = 0.45f) else StageBorder.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.gameTitle,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${rec.outcomeSummary} • RTP ${rec.rtpSnapshot}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isWin) "+${formatCoins(rec.payoutAmount)}" else "-${formatCoins(rec.betAmount)}",
                                color = if (isWin) EmeraldBright else TextMuted,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Stake ${formatCoins(rec.betAmount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMini(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}
