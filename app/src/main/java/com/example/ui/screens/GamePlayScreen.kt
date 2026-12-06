package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppSettings
import com.example.data.GameConfig
import com.example.data.GameEngineType
import com.example.data.UserProfile
import com.example.data.formatCoins
import com.example.ui.components.CoinIcon
import com.example.ui.components.GameCardArtwork
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.StageBackground
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.DangerRed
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
import com.example.ui.theme.PromoViolet
import com.example.ui.theme.StageBlueBright
import com.example.ui.theme.StageBlueDark
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSurface
import com.example.ui.theme.StageSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GamePlayScreen(
    game: GameConfig,
    profile: UserProfile?,
    settings: AppSettings,
    onRecordRound: suspend (bet: Double, payout: Double, mult: Double, rtp: Int, summary: String) -> Result<Double>,
    onOpenDeposit: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val effectiveRtp = game.effectiveRtp(settings.globalRtpOffset)
    val balance = profile?.balance ?: 0.0
    val isSuspended = profile != null && !profile.accountActive()
    var showInfoDialog by remember { mutableStateOf(false) }

    val betSteps = remember(game.minBet, game.maxBet) {
        listOf(10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0)
            .filter { it in game.minBet..game.maxBet }
            .ifEmpty { listOf(game.minBet) }
    }
    var selectedBet by remember(game.id) { mutableDoubleStateOf(betSteps.first()) }

    StageBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("game_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back_cd),
                            tint = GoldBright
                        )
                    }
                    Column {
                        Text(
                            text = game.title.uppercase(),
                            fontFamily = CinzelFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = GoldBright
                        )
                        Text(
                            text = "Payout Rate: $effectiveRtp% • ${game.volatility}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(StageNavy.copy(alpha = 0.9f))
                            .border(1.dp, GoldBright.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                            .clickable(onClick = onOpenDeposit)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CoinIcon(size = 18.dp)
                        Text(
                            text = formatCoins(balance),
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = { showInfoDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Game payout info",
                            tint = TextSecondary
                        )
                    }
                }
            }

            if (isSuspended) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF45121B),
                    border = BorderStroke(1.dp, DangerRed)
                ) {
                    Text(
                        text = "Your account is currently paused by the Admin. Playing is disabled.",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Engine Dispatch
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                when (GameEngineType.fromRaw(game.engineType)) {
                    GameEngineType.SLOT_3X3 -> Slot3x3Engine(
                        game = game,
                        balance = balance,
                        selectedBet = selectedBet,
                        effectiveRtp = effectiveRtp,
                        disabled = isSuspended,
                        onRecordRound = onRecordRound
                    )
                    GameEngineType.CRASH -> RocketCrashEngine(
                        balance = balance,
                        selectedBet = selectedBet,
                        effectiveRtp = effectiveRtp,
                        disabled = isSuspended,
                        onRecordRound = onRecordRound
                    )
                    GameEngineType.WHEEL -> RoyalWheelEngine(
                        balance = balance,
                        selectedBet = selectedBet,
                        effectiveRtp = effectiveRtp,
                        disabled = isSuspended,
                        onRecordRound = onRecordRound
                    )
                    GameEngineType.FISHING -> OceanHunterEngine(
                        balance = balance,
                        selectedBet = selectedBet,
                        effectiveRtp = effectiveRtp,
                        disabled = isSuspended,
                        onRecordRound = onRecordRound
                    )
                }
            }

            // Bet Selector Strip
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Virtual Coin Stake",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "${formatCoins(selectedBet)} Coins",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        betSteps.forEach { step ->
                            val isSel = step == selectedBet
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) GoldBright else StageNavy.copy(alpha = 0.8f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) GoldCream else StageBorder.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .clickable { selectedBet = step }
                                    .testTag("bet_chip_${step.toInt()}")
                            ) {
                                Text(
                                    text = formatCoins(step),
                                    color = if (isSel) StageNavy else TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.virtual_coins_notice),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = StageSurfaceElevated,
            title = {
                Text(
                    text = "${game.title} • Payout Info",
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Base RTP %: ${game.rtpPercent}%", color = TextPrimary)
                    Text(
                        "Game Admin % Adjust: ${if (game.winBoostDelta >= 0) "+${game.winBoostDelta}" else "${game.winBoostDelta}"}%",
                        color = TextSecondary
                    )
                    Text(
                        "Global Admin % Offset: ${if (settings.globalRtpOffset >= 0) "+${settings.globalRtpOffset}" else "${settings.globalRtpOffset}"}%",
                        color = TextSecondary
                    )
                    Text(
                        "Effective Live Payout Rate: $effectiveRtp%",
                        color = EmeraldBright,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Stake range: ${formatCoins(game.minBet)} – ${formatCoins(game.maxBet)} virtual coins. All balances are virtual coins for entertainment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text("Got it", color = GoldBright)
                }
            }
        )
    }
}

private data class SlotSymbol(
    val id: Int,
    val name: String,
    val icon: ImageVector,
    val tint: Color,
    val payout3x: Double
)

@Composable
private fun Slot3x3Engine(
    game: GameConfig,
    balance: Double,
    selectedBet: Double,
    effectiveRtp: Int,
    disabled: Boolean,
    onRecordRound: suspend (bet: Double, payout: Double, mult: Double, rtp: Int, summary: String) -> Result<Double>
) {
    val symbols = remember(game.artworkKey) {
        listOf(
            SlotSymbol(0, "Star", Icons.Filled.Star, Color(0xFF60A5FA), 1.5),
            SlotSymbol(1, "Bolt", Icons.Filled.Bolt, CyanGlow, 2.0),
            SlotSymbol(2, "Flame", Icons.Filled.LocalFireDepartment, HotOrange, 3.0),
            SlotSymbol(3, "Gem", Icons.Filled.Diamond, EmeraldBright, 5.0),
            SlotSymbol(4, "Sun", Icons.Filled.WbSunny, GoldBright, 8.0),
            SlotSymbol(5, "Crown", Icons.Filled.EmojiEvents, PromoMagenta, 15.0)
        )
    }

    var grid by remember { mutableStateOf(List(9) { it % symbols.size }) }
    var winningCells by remember { mutableStateOf(setOf<Int>()) }
    var spinning by remember { mutableStateOf(false) }
    var autoSpin by remember { mutableStateOf(false) }
    var lastOutcome by remember { mutableStateOf("Tap SPIN to play virtual coins!") }
    var lastWin by remember { mutableDoubleStateOf(0.0) }
    val scope = rememberCoroutineScope()

    fun triggerSpin() {
        if (spinning || disabled) return
        if (balance < selectedBet) {
            lastOutcome = "Not enough virtual coins. Request a deposit!"
            autoSpin = false
            return
        }
        scope.launch {
            spinning = true
            winningCells = emptySet()
            lastWin = 0.0
            lastOutcome = "Spinning reels..."

            // Staggered rapid reel animation
            repeat(10) { tick ->
                grid = List(9) { idx ->
                    val col = idx % 3
                    if (tick < 6 + col * 2) Random.nextInt(symbols.size) else grid[idx]
                }
                delay(70L)
            }

            // Compute RTP-calibrated outcome (0..1 probability scales cleanly with admin effectiveRtp 10..99)
            val rtpRatio = effectiveRtp / 100.0
            val roll = Random.nextDouble()
            val winProb = (rtpRatio * 0.44).coerceIn(0.06, 0.72)

            val finalGrid = MutableList(9) { Random.nextInt(symbols.size) }
            val winIndices = mutableSetOf<Int>()
            var mult = 0.0
            var summary = "No line match"

            if (roll < winProb) {
                val tierRoll = Random.nextDouble()
                val sym = when {
                    tierRoll < 0.04 * rtpRatio -> symbols[5] // 15x jackpot crown
                    tierRoll < 0.14 * rtpRatio -> symbols[4] // 8x
                    tierRoll < 0.30 -> symbols[3]            // 5x
                    tierRoll < 0.52 -> symbols[2]            // 3x
                    tierRoll < 0.76 -> symbols[1]            // 2x
                    else -> symbols[0]                       // 1.5x
                }
                // Pick middle row, top row, bottom row, or diagonal
                val paylines = listOf(
                    listOf(3, 4, 5),
                    listOf(0, 1, 2),
                    listOf(6, 7, 8),
                    listOf(0, 4, 8),
                    listOf(2, 4, 6)
                )
                val line = paylines.random()
                line.forEach { finalGrid[it] = sym.id; winIndices.add(it) }
                mult = sym.payout3x
                summary = "3x ${sym.name} (${mult}x)"
            } else {
                // Ensure center row isn't accidentally matching on a non-win roll
                if (finalGrid[3] == finalGrid[4] && finalGrid[4] == finalGrid[5]) {
                    finalGrid[5] = (finalGrid[5] + 1) % symbols.size
                }
                if (finalGrid[0] == finalGrid[1] && finalGrid[1] == finalGrid[2]) {
                    finalGrid[2] = (finalGrid[2] + 1) % symbols.size
                }
                if (finalGrid[6] == finalGrid[7] && finalGrid[7] == finalGrid[8]) {
                    finalGrid[8] = (finalGrid[8] + 1) % symbols.size
                }
                // Small scatter comfort hit at high RTP
                if (Random.nextDouble() < (rtpRatio * 0.18).coerceIn(0.0, 0.30)) {
                    mult = 0.5
                    winIndices.add(4)
                    summary = "Scatter Refund (0.5x)"
                }
            }

            val payout = ((selectedBet * mult) * 100.0).roundToLong() / 100.0
            grid = finalGrid
            winningCells = winIndices

            val res = onRecordRound(selectedBet, payout, mult, effectiveRtp, summary)
            if (res.isSuccess) {
                lastWin = payout
                lastOutcome = if (payout > 0) {
                    "WIN +${formatCoins(payout)} coins • $summary"
                } else {
                    "Try again! ($summary)"
                }
            } else {
                autoSpin = false
                lastOutcome = res.exceptionOrNull()?.message ?: "Could not save spin."
            }
            spinning = false
        }
    }

    LaunchedEffect(autoSpin, spinning) {
        if (autoSpin && !spinning) {
            delay(850L)
            if (autoSpin && !spinning) triggerSpin()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Banner header card with game artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.5.dp, GoldBright.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
        ) {
            GameCardArtwork(
                artworkKey = game.artworkKey,
                contentDescription = game.title,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(StageNavy.copy(alpha = 0.88f), StageNavy.copy(alpha = 0.35f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(14.dp)
            ) {
                if (game.jackpotPool > 0) {
                    Text(
                        text = "JACKPOT POOL",
                        color = GoldCream,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = formatCoins(game.jackpotPool),
                        color = GoldBright,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    )
                } else {
                    Text(
                        text = game.title,
                        color = GoldBright,
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = game.subtitle,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Ornate 3x3 Slot Cabinet
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(listOf(GoldAmber, GoldDeep, StageNavy))
                )
                .border(2.5.dp, GoldBright, RoundedCornerShape(22.dp))
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StageNavy)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (r in 0 until 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val sym = symbols[grid[idx]]
                            val isWin = idx in winningCells
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.08f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isWin) {
                                            Brush.radialGradient(
                                                listOf(GoldBright.copy(alpha = 0.45f), StageBlueDark)
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                listOf(StageSurfaceElevated, StageBlueDark)
                                            )
                                        }
                                    )
                                    .border(
                                        width = if (isWin) 2.5.dp else 1.dp,
                                        color = if (isWin) GoldBright else StageBorder.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = sym.icon,
                                        contentDescription = sym.name,
                                        tint = sym.tint,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "${sym.payout3x}x",
                                        color = if (isWin) GoldCream else TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Outcome status pill
        AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn(), exit = fadeOut()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (lastWin > 0) Color(0xFF0A3D24) else StageSurface.copy(alpha = 0.9f),
                border = BorderStroke(
                    1.dp,
                    if (lastWin > 0) EmeraldBright else StageBorder.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = lastOutcome,
                    color = if (lastWin > 0) EmeraldBright else GoldCream,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }

        // Spin + Auto Spin Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (autoSpin) HotRed else StageSurfaceElevated,
                border = BorderStroke(1.dp, if (autoSpin) GoldCream else StageBorder),
                modifier = Modifier
                    .height(54.dp)
                    .clickable(enabled = !disabled) { autoSpin = !autoSpin }
                    .testTag("slot_auto_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (autoSpin) Icons.Filled.Stop else Icons.Filled.Autorenew,
                        contentDescription = "Auto spin",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (autoSpin) "STOP" else "AUTO",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            GoldPrimaryButton(
                text = if (spinning) "SPINNING..." else "SPIN (${formatCoins(selectedBet)})",
                icon = Icons.Filled.Casino,
                enabled = !spinning && !disabled,
                onClick = { triggerSpin() },
                testTagName = "slot_spin_button",
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            )
        }
    }
}

@Composable
private fun RocketCrashEngine(
    balance: Double,
    selectedBet: Double,
    effectiveRtp: Int,
    disabled: Boolean,
    onRecordRound: suspend (bet: Double, payout: Double, mult: Double, rtp: Int, summary: String) -> Result<Double>
) {
    var flying by remember { mutableStateOf(false) }
    var crashed by remember { mutableStateOf(false) }
    var cashedOut by remember { mutableStateOf(false) }
    var currentMult by remember { mutableDoubleStateOf(1.0) }
    var crashTarget by remember { mutableDoubleStateOf(2.0) }
    var activeBet by remember { mutableDoubleStateOf(0.0) }
    var statusText by remember { mutableStateOf("Launch the rocket and cash out before it pops!") }
    val scope = rememberCoroutineScope()

    fun sampleCrashPoint(rtp: Int): Double {
        // Classic RTP-scaled inverse uniform crash distribution
        val edge = (rtp / 100.0).coerceIn(0.10, 0.99)
        val u = Random.nextDouble(0.02, 0.999)
        val raw = edge / (1.0 - u)
        return raw.coerceIn(1.05, 18.0)
    }

    LaunchedEffect(flying) {
        if (flying) {
            currentMult = 1.0
            while (flying) {
                delay(65L)
                val step = 0.04 + (currentMult - 1.0) * 0.045
                val next = ((currentMult + step) * 100.0).roundToLong() / 100.0
                if (next >= crashTarget) {
                    currentMult = ((crashTarget) * 100.0).roundToLong() / 100.0
                    flying = false
                    crashed = true
                    statusText = "CRASHED at ${String.format("%.2fx", currentMult)}! Stake lost."
                    onRecordRound(activeBet, 0.0, 0.0, effectiveRtp, "Crashed at ${String.format("%.2fx", currentMult)}")
                    break
                } else {
                    currentMult = next
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(235.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(listOf(PromoIndigo, Color(0xFF1A0F45), StageNavy))
                )
                .border(2.dp, if (crashed) HotRed else GoldBright, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val progress = ((currentMult - 1.0) / 5.0).toFloat().coerceIn(0f, 1f)
                // Grid lines
                for (i in 1..4) {
                    val y = size.height * i / 5f
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.5f
                    )
                }
                // Rising trajectory curve
                val path = Path().apply {
                    moveTo(0f, size.height)
                    val endX = size.width * (0.08f + progress * 0.82f)
                    val endY = size.height * (0.92f - progress * 0.78f)
                    quadraticTo(endX * 0.55f, size.height * 0.95f, endX, endY)
                }
                drawPath(
                    path = path,
                    color = if (crashed) HotRed else if (cashedOut) EmeraldBright else GoldBright,
                    style = Stroke(width = 7f, cap = StrokeCap.Round)
                )
                val dotX = size.width * (0.08f + progress * 0.82f)
                val dotY = size.height * (0.92f - progress * 0.78f)
                drawCircle(
                    color = if (crashed) HotRed else GoldCream,
                    radius = 12f,
                    center = Offset(dotX, dotY)
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.RocketLaunch,
                    contentDescription = "Rocket",
                    tint = if (crashed) HotRed else if (cashedOut) EmeraldBright else GoldBright,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = String.format("%.2fx", currentMult),
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 44.sp,
                    color = if (crashed) HotRed else if (cashedOut) EmeraldBright else GoldBright
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (flying) {
            val estWin = ((activeBet * currentMult) * 100.0).roundToLong() / 100.0
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(EmeraldBright, EmeraldMid, EmeraldDeep)))
                    .border(1.5.dp, Color.White, RoundedCornerShape(16.dp))
                    .clickable {
                        val lockedMult = currentMult
                        flying = false
                        cashedOut = true
                        val payout = ((activeBet * lockedMult) * 100.0).roundToLong() / 100.0
                        statusText = "CASHED OUT +${formatCoins(payout)} at ${String.format("%.2fx", lockedMult)}!"
                        scope.launch {
                            onRecordRound(
                                activeBet,
                                payout,
                                lockedMult,
                                effectiveRtp,
                                "Cashed out ${String.format("%.2fx", lockedMult)}"
                            )
                        }
                    }
                    .testTag("crash_cashout_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CASH OUT  +${formatCoins(estWin)}",
                    color = StageNavy,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        } else {
            GoldPrimaryButton(
                text = "LAUNCH ROCKET (${formatCoins(selectedBet)})",
                icon = Icons.Filled.RocketLaunch,
                enabled = !disabled,
                testTagName = "crash_launch_button",
                onClick = {
                    if (balance < selectedBet) {
                        statusText = "Not enough virtual coins for this stake."
                        return@GoldPrimaryButton
                    }
                    activeBet = selectedBet
                    crashTarget = sampleCrashPoint(effectiveRtp)
                    crashed = false
                    cashedOut = false
                    statusText = "Climbing... Tap CASH OUT anytime!"
                    flying = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )
        }
    }
}

@Composable
private fun RoyalWheelEngine(
    balance: Double,
    selectedBet: Double,
    effectiveRtp: Int,
    disabled: Boolean,
    onRecordRound: suspend (bet: Double, payout: Double, mult: Double, rtp: Int, summary: String) -> Result<Double>
) {
    val segments = remember {
        listOf(
            0.0 to Color(0xFF334155),
            1.5 to StageBlueBright,
            0.5 to PromoViolet,
            2.0 to EmeraldMid,
            0.0 to Color(0xFF475569),
            3.0 to HotOrange,
            1.0 to CyanGlow,
            10.0 to HotRed
        )
    }
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("Spin the Royal Wheel for up to 10x coins!") }
    val scope = rememberCoroutineScope()

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sweep = 360f / segments.size
                rotate(rotation.value) {
                    segments.forEachIndexed { idx, (_, color) ->
                        drawArc(
                            color = color,
                            startAngle = idx * sweep - 90f,
                            sweepAngle = sweep,
                            useCenter = true,
                            size = Size(size.width, size.height)
                        )
                        drawArc(
                            color = GoldBright.copy(alpha = 0.7f),
                            startAngle = idx * sweep - 90f,
                            sweepAngle = sweep,
                            useCenter = true,
                            style = Stroke(width = 3f)
                        )
                    }
                }
                // Outer golden rim
                drawCircle(
                    color = GoldBright,
                    radius = size.minDimension / 2f,
                    style = Stroke(width = 10f)
                )
                // Top pointer triangle
                val pointer = Path().apply {
                    moveTo(size.width / 2f, 18f)
                    lineTo(size.width / 2f - 14f, -6f)
                    lineTo(size.width / 2f + 14f, -6f)
                    close()
                }
                drawPath(pointer, color = GoldCream)
                // Center hub
                drawCircle(color = StageNavy, radius = 34f)
                drawCircle(color = GoldBright, radius = 34f, style = Stroke(width = 5f))
            }
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Wheel hub",
                tint = GoldBright,
                modifier = Modifier.size(24.dp)
            )
        }

        // Segment legend pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
        ) {
            segments.distinctBy { it.first }.forEach { (m, col) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(col.copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("${m}x", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = StageSurface.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.5f))
        ) {
            Text(
                text = resultText,
                color = GoldCream,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(10.dp)
            )
        }

        GoldPrimaryButton(
            text = if (spinning) "SPINNING WHEEL..." else "SPIN WHEEL (${formatCoins(selectedBet)})",
            icon = Icons.Filled.PlayArrow,
            enabled = !spinning && !disabled,
            testTagName = "wheel_spin_button",
            onClick = {
                if (balance < selectedBet) {
                    resultText = "Not enough virtual coins."
                    return@GoldPrimaryButton
                }
                scope.launch {
                    spinning = true
                    resultText = "Good luck..."
                    val r = effectiveRtp / 100.0
                    val weights = listOf(
                        max(0.12, 0.42 - r * 0.25), // 0x
                        0.16 * r,                   // 1.5x
                        0.14,                       // 0.5x
                        0.12 * r,                   // 2x
                        max(0.10, 0.36 - r * 0.22), // 0x
                        0.06 * r,                   // 3x
                        0.15,                       // 1x
                        0.018 * r                   // 10x
                    )
                    val totalW = weights.sum()
                    var pick = Random.nextDouble() * totalW
                    var targetIdx = 0
                    for (i in weights.indices) {
                        pick -= weights[i]
                        if (pick <= 0) {
                            targetIdx = i; break
                        }
                    }
                    val sweep = 360f / segments.size
                    val targetAngleInWheel = targetIdx * sweep + sweep / 2f
                    val base = rotation.value - (rotation.value % 360f)
                    val destination = base + 360f * 5f + (360f - targetAngleInWheel)
                    rotation.animateTo(
                        targetValue = destination,
                        animationSpec = tween(2600, easing = CubicBezierEasing(0.15f, 0.85f, 0.25f, 1f))
                    )
                    val mult = segments[targetIdx].first
                    val payout = ((selectedBet * mult) * 100.0).roundToLong() / 100.0
                    onRecordRound(selectedBet, payout, mult, effectiveRtp, "Wheel landed ${mult}x")
                    resultText = if (payout > 0) "Landed ${mult}x • Won +${formatCoins(payout)} coins!"
                    else "Landed 0x • Spin again!"
                    spinning = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        )
    }
}

private data class ReefTarget(
    val id: Int,
    val label: String,
    val mult: Double,
    val color: Color,
    val icon: ImageVector
)

@Composable
private fun OceanHunterEngine(
    balance: Double,
    selectedBet: Double,
    effectiveRtp: Int,
    disabled: Boolean,
    onRecordRound: suspend (bet: Double, payout: Double, mult: Double, rtp: Int, summary: String) -> Result<Double>
) {
    val targets = remember {
        listOf(
            ReefTarget(0, "Gold Koi", 1.8, GoldBright, Icons.Filled.Phishing),
            ReefTarget(1, "Jade Turtle", 2.5, EmeraldBright, Icons.Filled.Pets),
            ReefTarget(2, "Pearl Star", 4.0, CyanGlow, Icons.Filled.Star),
            ReefTarget(3, "Kraken Boss", 8.0, PromoMagenta, Icons.Filled.LocalFireDepartment)
        )
    }
    var busy by remember { mutableStateOf(false) }
    var lastCatch by remember { mutableStateOf("Tap any glowing sea creature to cast your net!") }
    var lastHitId by remember { mutableIntStateOf(-1) }
    var phase by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) {
            delay(50L)
            phase = (phase + 0.08f) % (2f * PI.toFloat())
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF003554), Color(0xFF006494), Color(0xFF051923))
                    )
                )
                .border(2.dp, CyanGlow.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                .padding(14.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (i in 0..8) {
                    val bx = (size.width * ((i * 0.13f + 0.05f) % 1f))
                    val by = size.height * (1f - ((phase * 0.16f + i * 0.17f) % 1f))
                    drawCircle(
                        color = Color.White.copy(alpha = 0.16f),
                        radius = 4f + (i % 3) * 3f,
                        center = Offset(bx, by)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                targets.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { t ->
                            val isHighlighted = lastHitId == t.id
                            val bob = sin(phase + t.id * 1.6f) * 3f
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isHighlighted) t.color.copy(alpha = 0.35f)
                                else StageNavy.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    width = if (isHighlighted) 2.5.dp else 1.2.dp,
                                    color = t.color.copy(alpha = 0.85f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(82.dp)
                                    .clickable(enabled = !busy && !disabled) {
                                        if (balance < selectedBet) {
                                            lastCatch = "Not enough virtual coins to cast net."
                                            return@clickable
                                        }
                                        scope.launch {
                                            busy = true
                                            lastHitId = t.id
                                            lastCatch = "Casting energy net at ${t.label}..."
                                            delay(420L)
                                            val catchChance = min(0.82, ((effectiveRtp / 100.0) / t.mult).coerceIn(0.05, 0.82))
                                            val caught = Random.nextDouble() < catchChance
                                            val payout = if (caught) ((selectedBet * t.mult) * 100.0).roundToLong() / 100.0 else 0.0
                                            val m = if (caught) t.mult else 0.0
                                            onRecordRound(
                                                selectedBet,
                                                payout,
                                                m,
                                                effectiveRtp,
                                                if (caught) "Caught ${t.label} (${t.mult}x)" else "${t.label} escaped"
                                            )
                                            lastCatch = if (caught) {
                                                "CAUGHT ${t.label}! +${formatCoins(payout)} coins!"
                                            } else {
                                                "${t.label} slipped away! Try another cast."
                                            }
                                            busy = false
                                        }
                                    }
                                    .testTag("reef_target_${t.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp, vertical = (8 + bob).coerceAtLeast(2f).dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = t.icon,
                                        contentDescription = t.label,
                                        tint = t.color,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Column {
                                        Text(
                                            text = t.label,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${t.mult}x Prize",
                                            color = t.color,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = StageSurface.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, CyanGlow.copy(alpha = 0.5f))
        ) {
            Text(
                text = lastCatch,
                color = GoldCream,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
