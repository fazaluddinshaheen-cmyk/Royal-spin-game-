package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Phishing
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyanGlow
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MainTab(val testTag: String) {
    GAMES("nav_games"),
    PROMO("nav_promo"),
    DEPOSIT("nav_deposit"),
    EARN("nav_earn"),
    MENU("nav_menu")
}

@Composable
fun StageBackground(
    modifier: Modifier = Modifier,
    showSpotlights: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        StageNavy,
                        StageBlueDark,
                        StageBlueMid,
                        StageBlueDark,
                        StageNavy
                    )
                )
            )
    ) {
        if (showSpotlights) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Overhead stage truss bar accent
                val trussY = 48f
                drawLine(
                    color = StageSkyGlow.copy(alpha = 0.22f),
                    start = Offset(0f, trussY),
                    end = Offset(w, trussY),
                    strokeWidth = 3f
                )
                val step = (w / 10f).coerceAtLeast(36f)
                var x = 0f
                while (x < w) {
                    drawLine(
                        color = StageSkyGlow.copy(alpha = 0.14f),
                        start = Offset(x, 0f),
                        end = Offset(x + step * 0.5f, trussY),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = StageSkyGlow.copy(alpha = 0.14f),
                        start = Offset(x + step * 0.5f, trussY),
                        end = Offset(x + step, 0f),
                        strokeWidth = 2f
                    )
                    x += step
                }

                // Three glowing overhead spotlight cones
                val centers = listOf(w * 0.14f, w * 0.5f, w * 0.86f)
                centers.forEach { cx ->
                    val cone = Path().apply {
                        moveTo(cx - 22f, 20f)
                        lineTo(cx + 22f, 20f)
                        lineTo(cx + w * 0.24f, h * 0.42f)
                        lineTo(cx - w * 0.24f, h * 0.42f)
                        close()
                    }
                    drawPath(
                        path = cone,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f),
                                StageSkyGlow.copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = h * 0.42f
                        )
                    )
                }

                // Soft royal ambient glow behind game grid
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            StageSkyGlow.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.5f, h * 0.52f),
                        radius = w * 0.85f
                    ),
                    radius = w * 0.85f,
                    center = Offset(w * 0.5f, h * 0.52f)
                )
            }
        }
        content()
    }
}

@Composable
fun CoinIcon(
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(GoldCream, GoldBright, GoldRich, GoldDeep),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height)
            ),
            radius = r,
            center = c
        )
        drawCircle(
            color = GoldDeep.copy(alpha = 0.65f),
            radius = r * 0.78f,
            center = c,
            style = Stroke(width = r * 0.12f)
        )
        // Center 5-point star
        val starPath = Path()
        val outer = r * 0.48f
        val inner = r * 0.22f
        for (i in 0 until 10) {
            val angle = -PI / 2.0 + i * PI / 5.0
            val rad = if (i % 2 == 0) outer else inner
            val px = c.x + (rad * cos(angle)).toFloat()
            val py = c.y + (rad * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, color = GoldCream)
    }
}

@Composable
fun VipShieldBadge(
    vipLevel: Long,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = 40.dp, height = 38.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.04f)
                lineTo(w * 0.94f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.74f)
                lineTo(w * 0.5f, h * 0.96f)
                lineTo(w * 0.16f, h * 0.74f)
                lineTo(w * 0.06f, h * 0.24f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(
                    colors = listOf(GoldCream, GoldBright, GoldRich, GoldDeep)
                )
            )
            drawPath(
                path = shield,
                color = GoldCream.copy(alpha = 0.8f),
                style = Stroke(width = 2.5f)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = vipLevel.toString(),
                color = StageNavy,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 13.sp
            )
            Text(
                text = "VIP",
                color = GoldDeep,
                fontSize = 7.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 8.sp
            )
        }
    }
}

@Composable
fun PlayerAvatar(
    avatarIndex: Long,
    size: Dp = 44.dp,
    borderColor: Color = GoldBright,
    modifier: Modifier = Modifier
) {
    val palettes = listOf(
        listOf(PromoMagenta, PromoViolet, PromoIndigo),
        listOf(GoldBright, GoldRich, GoldDeep),
        listOf(EmeraldBright, EmeraldMid, EmeraldDeep),
        listOf(CyanGlow, StageBlueBright, StageNavy),
        listOf(HotOrange, HotRed, Color(0xFF6B0F1A)),
        listOf(PromoPink, PromoMagenta, StageBlueMid)
    )
    val icons = listOf(
        Icons.Filled.AutoAwesome,
        Icons.Filled.EmojiEvents,
        Icons.Filled.Diamond,
        Icons.Filled.RocketLaunch,
        Icons.Filled.Star,
        Icons.Filled.Shield
    )
    val idx = (avatarIndex.toInt().coerceAtLeast(0)) % palettes.size
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.radialGradient(palettes[idx]))
            .border(2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icons[idx],
            contentDescription = "Player avatar",
            tint = GoldCream,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
fun GameCardArtwork(
    artworkKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    when (artworkKey) {
        "garuda" -> Image(
            painter = painterResource(id = R.drawable.img_game_garuda_1796540285383),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "kraken" -> Image(
            painter = painterResource(id = R.drawable.img_game_kraken_1796540287639),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "aztec" -> Image(
            painter = painterResource(id = R.drawable.img_game_aztec_1796540288739),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "gems" -> Image(
            painter = painterResource(id = R.drawable.img_game_gems_1796540288431),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        "lucky_gems" -> Box(modifier = modifier) {
            Image(
                painter = painterResource(id = R.drawable.img_game_gems_1796540288431),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                HotOrange.copy(alpha = 0.25f),
                                HotRed.copy(alpha = 0.35f)
                            )
                        )
                    )
            )
        }
        "gems_2" -> Box(modifier = modifier) {
            Image(
                painter = painterResource(id = R.drawable.ic_royal_spin_logo_1796540283740),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        "rocket" -> ProceduralArcadeArt(
            colors = listOf(Color(0xFF1A0B4B), Color(0xFF5B189A), Color(0xFFFF512F)),
            accent = GoldBright,
            icon = Icons.Filled.RocketLaunch,
            label = "CRASH x100",
            modifier = modifier
        )
        "ocean" -> ProceduralArcadeArt(
            colors = listOf(Color(0xFF022B4A), Color(0xFF0077B6), Color(0xFF00D2D3)),
            accent = GoldCream,
            icon = Icons.Filled.Phishing,
            label = "REEF HUNT",
            modifier = modifier
        )
        "wheel" -> ProceduralWheelArt(modifier = modifier)
        "monkey" -> ProceduralArcadeArt(
            colors = listOf(Color(0xFF1B4332), Color(0xFF40916C), Color(0xFFF5A623)),
            accent = GoldCream,
            icon = Icons.Filled.Pets,
            label = "JUNGLE 777",
            modifier = modifier
        )
        else -> ProceduralArcadeArt(
            colors = listOf(StageBlueDark, StageBlueBright, PromoMagenta),
            accent = GoldBright,
            icon = Icons.Filled.Casino,
            label = "ARCADE",
            modifier = modifier
        )
    }
}

@Composable
private fun ProceduralArcadeArt(
    colors: List<Color>,
    accent: Color,
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.42f)
            val maxR = size.minDimension * 0.65f
            for (i in 0 until 12) {
                val angle = (i * 30.0) * PI / 180.0
                drawLine(
                    color = accent.copy(alpha = 0.18f),
                    start = c,
                    end = Offset(
                        c.x + (maxR * 1.4f * cos(angle)).toFloat(),
                        c.y + (maxR * 1.4f * sin(angle)).toFloat()
                    ),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.45f), Color.Transparent),
                    center = c,
                    radius = maxR * 0.7f
                ),
                radius = maxR * 0.7f,
                center = c
            )
            drawCircle(
                color = GoldBright.copy(alpha = 0.45f),
                radius = maxR * 0.45f,
                center = c,
                style = Stroke(width = 3f)
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = GoldCream,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun ProceduralWheelArt(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.radialGradient(listOf(PromoViolet, PromoIndigo, StageNavy))
        ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(86.dp)
                .offset(y = (-8).dp)
        ) {
            val wedgeColors = listOf(
                HotRed, GoldRich, EmeraldMid, StageBlueBright,
                PromoMagenta, GoldBright, CyanGlow, HotOrange
            )
            val sweep = 360f / wedgeColors.size
            wedgeColors.forEachIndexed { idx, col ->
                drawArc(
                    color = col,
                    startAngle = idx * sweep - 90f,
                    sweepAngle = sweep,
                    useCenter = true,
                    size = Size(size.width, size.height)
                )
            }
            drawCircle(
                color = GoldBright,
                radius = size.minDimension / 2f,
                style = Stroke(width = 6f)
            )
            drawCircle(color = GoldCream, radius = size.minDimension * 0.16f)
        }
        Icon(
            imageVector = Icons.Filled.TrackChanges,
            contentDescription = "Royal Wheel",
            tint = GoldDeep,
            modifier = Modifier
                .size(16.dp)
                .offset(y = (-8).dp)
        )
    }
}

@Composable
fun RoyalBottomNavBar(
    selectedTab: MainTab,
    pendingAdminRequests: Int,
    isAdmin: Boolean,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple(MainTab.GAMES, stringResource(R.string.nav_games), Icons.Filled.Casino),
        Triple(MainTab.PROMO, stringResource(R.string.nav_promo), Icons.Filled.CardGiftcard),
        Triple(MainTab.DEPOSIT, stringResource(R.string.nav_deposit), Icons.Filled.AccountBalanceWallet),
        Triple(MainTab.EARN, stringResource(R.string.nav_earn), Icons.Filled.MonetizationOn),
        Triple(MainTab.MENU, stringResource(R.string.nav_menu), Icons.Filled.Apps)
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            StageBlueBright.copy(alpha = 0.92f),
                            StageBlueDark.copy(alpha = 0.98f),
                            StageNavy
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(StageBorder.copy(alpha = 0.4f), GoldBright.copy(alpha = 0.85f), StageBorder.copy(alpha = 0.4f))
                    ),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                )
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (tab, label, icon) ->
                    val selected = tab == selectedTab
                    val showBadge = tab == MainTab.MENU && isAdmin && pendingAdminRequests > 0
                    val isCenter = tab == MainTab.DEPOSIT
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) {
                                    Brush.verticalGradient(
                                        listOf(
                                            GoldBright.copy(alpha = 0.28f),
                                            GoldRich.copy(alpha = 0.12f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .then(
                                if (selected) Modifier.border(
                                    1.dp,
                                    GoldBright.copy(alpha = 0.7f),
                                    RoundedCornerShape(16.dp)
                                ) else Modifier
                            )
                            .clickable { onSelect(tab) }
                            .testTag(tab.testTag)
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCenter) 34.dp else 28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                selected -> Brush.linearGradient(listOf(GoldBright, GoldAmber))
                                                isCenter -> Brush.linearGradient(listOf(PromoMagenta, PromoViolet))
                                                else -> Brush.linearGradient(
                                                    listOf(
                                                        StageSurface.copy(alpha = 0.9f),
                                                        StageBlueMid.copy(alpha = 0.7f)
                                                    )
                                                )
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (selected) StageNavy else GoldCream,
                                        modifier = Modifier.size(if (isCenter) 20.dp else 17.dp)
                                    )
                                }
                                if (showBadge) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 5.dp, y = (-3).dp)
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(HotRed)
                                            .border(1.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (pendingAdminRequests > 9) "!" else pendingAdminRequests.toString(),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                color = if (selected) GoldBright else TextSecondary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = StageBorder.copy(alpha = 0.45f),
    backgroundColor: Color = StageSurface.copy(alpha = 0.88f),
    shape: RoundedCornerShape = RoundedCornerShape(18.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Box(content = content)
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTagName: String = ""
) {
    val bg = if (enabled) {
        Brush.verticalGradient(listOf(GoldCream, GoldBright, GoldRich, GoldAmber))
    } else {
        Brush.verticalGradient(listOf(Color.Gray.copy(alpha = 0.5f), Color.DarkGray.copy(alpha = 0.6f)))
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(if (enabled) 6.dp else 0.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, if (enabled) GoldCream else Color.Gray, RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (testTagName.isNotEmpty()) Modifier.testTag(testTagName) else Modifier)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) StageNavy else TextPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = text,
                color = if (enabled) StageNavy else TextPrimary.copy(alpha = 0.6f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
