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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import com.example.data.AppSettings
import com.example.data.GameConfig
import com.example.data.MethodDirection
import com.example.data.PaymentMethod
import com.example.data.SupportChatThread
import com.example.data.UserProfile
import com.example.data.WalletRequest
import com.example.data.formatCoins
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StageBackground
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.HotOrange
import com.example.ui.theme.HotRed
import com.example.ui.theme.PendingSurface
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSurface
import com.example.ui.theme.StageSurfaceElevated
import com.example.ui.theme.SuccessSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToLong

@Composable
fun AdminPanelScreen(
    games: List<GameConfig>,
    cloudGamesEmpty: Boolean,
    settings: AppSettings,
    requests: List<WalletRequest>,
    methods: List<PaymentMethod>,
    users: List<UserProfile>,
    chatThreads: List<SupportChatThread>,
    busy: Boolean,
    initialTab: Int = 0,
    onSeedDefaults: (Boolean) -> Unit,
    onUpdateGame: (GameConfig, rtp: Long, delta: Long, enabled: Boolean, badge: String) -> Unit,
    onSaveSettings: (AppSettings) -> Unit,
    onReviewRequest: (requestId: String, approve: Boolean, note: String) -> Unit,
    onSaveMethod: (PaymentMethod, onDone: () -> Unit) -> Unit,
    onDeleteMethod: (String, String) -> Unit,
    onAdjustPlayer: (uid: String, balance: Double, vip: Long, status: String, onDone: () -> Unit) -> Unit,
    onOpenPlayerChat: (SupportChatThread) -> Unit,
    onChangeMasterCode: (newPin: String, onDone: (String?) -> Unit) -> Unit,
    onLockAdmin: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var requestFilter by remember { mutableStateOf("PENDING") }
    var playerSearch by remember { mutableStateOf("") }
    var editingMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var showNewMethodDialog by remember { mutableStateOf(false) }
    var showChangePinDialog by remember { mutableStateOf(false) }
    var editingPlayer by remember { mutableStateOf<UserProfile?>(null) }
    var reviewingRequest by remember { mutableStateOf<Pair<WalletRequest, Boolean>?>(null) }

    val pendingCount = remember(requests) { requests.count { it.status == "PENDING" } }
    val unreadChatCount = remember(chatThreads) { chatThreads.sumOf { it.unreadForAdmin }.toInt() }

    StageBackground(showSpotlights = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StageSurface)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_cd), tint = GoldBright)
                    }
                    Icon(Icons.Filled.AdminPanelSettings, null, tint = GoldBright, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.size(6.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Admin • ${settings.adminDisplayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (settings.maintenanceMode) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = HotRed
                                ) {
                                    Text(
                                        text = "MAINT ON",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Master Code Unlocked • Cloud Control",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSeedDefaults(false) },
                        enabled = !busy
                    ) {
                        Icon(Icons.Filled.Refresh, "Sync defaults", tint = GoldCream)
                    }
                    IconButton(
                        onClick = onLockAdmin,
                        modifier = Modifier.testTag("admin_lock_button")
                    ) {
                        Icon(Icons.Filled.Lock, "Lock admin portal", tint = HotOrange)
                    }
                }
            }

            // 5 Admin Tabs: Game %, Req, Chat, System, Players
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StageNavy)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    "Game %",
                    if (pendingCount > 0) "Req($pendingCount)" else "Req",
                    if (unreadChatCount > 0) "Chat($unreadChatCount)" else "Chat",
                    "System",
                    "Users"
                )
                tabs.forEachIndexed { idx, label ->
                    val active = idx == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) GoldBright else StageSurface)
                            .clickable { selectedTab = idx }
                            .testTag("admin_tab_$idx")
                            .padding(vertical = 9.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (active) StageNavy else TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Content
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTab == 0) {
                    // GLOBAL % UP / DOWN CONTROL
                    item(key = "global_rtp") {
                        var globalOffset by remember(settings.globalRtpOffset) {
                            mutableFloatStateOf(settings.globalRtpOffset.toFloat())
                        }
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                            borderColor = GoldBright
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
                                        text = "Global Game % Up / Down",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldBright,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    val v = globalOffset.roundToLong()
                                    Text(
                                        text = if (v >= 0) "+$v%" else "$v%",
                                        color = if (v > 0) EmeraldBright else if (v < 0) HotRed else GoldCream,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                }
                                Text(
                                    text = "Shifts effective payout percentage across ALL games in real time.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Slider(
                                    value = globalOffset,
                                    onValueChange = { globalOffset = it },
                                    valueRange = -30f..30f,
                                    steps = 59,
                                    colors = SliderDefaults.colors(
                                        thumbColor = GoldBright,
                                        activeTrackColor = GoldBright
                                    ),
                                    modifier = Modifier.testTag("global_rtp_slider")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(-20L, -10L, -5L, 0L, 5L, 10L, 20L).forEach { step ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (globalOffset.roundToLong() == step) GoldBright else StageNavy,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    globalOffset = step.toFloat()
                                                    onSaveSettings(settings.copy(globalRtpOffset = step))
                                                }
                                        ) {
                                            Text(
                                                text = if (step > 0) "+$step" else "$step",
                                                color = if (globalOffset.roundToLong() == step) StageNavy else TextPrimary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                                if (globalOffset.roundToLong() != settings.globalRtpOffset) {
                                    GoldPrimaryButton(
                                        text = "Apply Global Offset (${if (globalOffset.roundToLong() >= 0) "+" else ""}${globalOffset.roundToLong()}%)",
                                        enabled = !busy,
                                        onClick = { onSaveSettings(settings.copy(globalRtpOffset = globalOffset.roundToLong())) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    if (cloudGamesEmpty) {
                        item(key = "seed_banner") {
                            GoldPrimaryButton(
                                text = "Initialize Default Games in Cloud",
                                enabled = !busy,
                                onClick = { onSeedDefaults(false) },
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            )
                        }
                    }

                    items(games, key = { it.id }) { game ->
                        AdminGameControlCard(
                            game = game,
                            globalOffset = settings.globalRtpOffset,
                            onSave = { rtp, delta, enabled, badge ->
                                onUpdateGame(game, rtp, delta, enabled, badge)
                            },
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                        )
                    }
                } else if (selectedTab == 1) {
                    // DEPOSIT & WITHDRAWAL REQUESTS QUEUE
                    item(key = "req_filters") {
                        Row(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("PENDING", "ALL", "DEPOSIT", "WITHDRAW").forEach { f ->
                                val active = requestFilter == f
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) GoldBright else StageSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { requestFilter = f }
                                ) {
                                    Text(
                                        text = f,
                                        color = if (active) StageNavy else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    val filtered = requests.filter {
                        when (requestFilter) {
                            "PENDING" -> it.status == "PENDING"
                            "DEPOSIT" -> it.requestType == "DEPOSIT"
                            "WITHDRAW" -> it.requestType == "WITHDRAW"
                            else -> true
                        }
                    }

                    if (filtered.isEmpty()) {
                        item(key = "req_empty") {
                            GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                                Text(
                                    text = "No $requestFilter wallet requests right now.",
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(24.dp)
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { req ->
                            AdminRequestCard(
                                req = req,
                                busy = busy,
                                onApprove = { reviewingRequest = req to true },
                                onReject = { reviewingRequest = req to false },
                                modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                            )
                        }
                    }
                } else if (selectedTab == 2) {
                    // REAL-TIME LIVE SUPPORT CHAT INBOX
                    if (chatThreads.isEmpty()) {
                        item(key = "chat_inbox_empty") {
                            GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, null, tint = GoldBright, modifier = Modifier.size(36.dp))
                                    Text(
                                        text = "No player support chats yet",
                                        color = GoldCream,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "When players send a live support message (or when you tap Chat in the Users tab), threads appear here in real time.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(chatThreads, key = { it.userId.ifBlank { it.id } }) { thread ->
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 640.dp)
                                    .clickable { onOpenPlayerChat(thread) }
                                    .testTag("admin_chat_thread_${thread.userId}"),
                                borderColor = if (thread.unreadForAdmin > 0) GoldBright else StageBorder.copy(alpha = 0.45f)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(GoldBright.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, null, tint = GoldBright, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = thread.userDisplayName.ifBlank { "Player" },
                                                color = TextPrimary,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (thread.userPhone.isNotBlank()) {
                                                Text(
                                                    text = "• ${thread.userPhone}",
                                                    color = GoldCream,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Text(
                                            text = (if (thread.lastSenderRole == "ADMIN") "You: " else "") + thread.lastMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (thread.unreadForAdmin > 0) GoldBright else TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (thread.unreadForAdmin > 0) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(HotRed)
                                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "${thread.unreadForAdmin}",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedTab == 3) {
                    // MAINTENANCE MODE CONTROL CARD
                    item(key = "maintenance_card") {
                        var maintMsg by remember(settings.maintenanceMessage) { mutableStateOf(settings.maintenanceMessage) }
                        var maintEta by remember(settings.maintenanceEta) { mutableStateOf(settings.maintenanceEta) }
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                            borderColor = if (settings.maintenanceMode) HotRed else StageBorder.copy(alpha = 0.55f)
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Filled.Build,
                                            null,
                                            tint = if (settings.maintenanceMode) HotRed else HotOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Maintenance Mode",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (settings.maintenanceMode) HotRed else GoldBright,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = if (settings.maintenanceMode) "ACTIVE — Players see lock screen + Live Chat"
                                                else "OFF — Arcade is open to all players",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (settings.maintenanceMode) HotOrange else EmeraldBright
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = settings.maintenanceMode,
                                        onCheckedChange = { enabled ->
                                            onSaveSettings(
                                                settings.copy(
                                                    maintenanceMode = enabled,
                                                    maintenanceMessage = maintMsg,
                                                    maintenanceEta = maintEta
                                                )
                                            )
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = HotRed
                                        ),
                                        modifier = Modifier.testTag("admin_maintenance_switch")
                                    )
                                }
                                OutlinedTextField(
                                    value = maintEta,
                                    onValueChange = { if (it.length <= 40) maintEta = it },
                                    label = { Text("Estimated Return (e.g. 30 mins)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_maint_eta_input")
                                )
                                OutlinedTextField(
                                    value = maintMsg,
                                    onValueChange = { if (it.length <= 240) maintMsg = it },
                                    label = { Text("Maintenance Notice for Players") },
                                    maxLines = 3,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_maint_msg_input")
                                )
                                if (maintMsg != settings.maintenanceMessage || maintEta != settings.maintenanceEta) {
                                    GoldPrimaryButton(
                                        text = "Save Maintenance Message",
                                        enabled = !busy,
                                        onClick = {
                                            onSaveSettings(
                                                settings.copy(
                                                    maintenanceMessage = maintMsg,
                                                    maintenanceEta = maintEta
                                                )
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // ADMIN MASTER CODE SECURITY CARD
                    item(key = "master_code_card") {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                            borderColor = GoldBright.copy(alpha = 0.55f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Key, null, tint = GoldBright, modifier = Modifier.size(24.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Admin Master Code",
                                        color = GoldCream,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Encrypted 6-digit PIN stored safely in Firestore.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showChangePinDialog = true },
                                    border = BorderStroke(1.dp, GoldBright),
                                    modifier = Modifier.testTag("admin_change_pin_btn")
                                ) {
                                    Text("Change", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // MASTER WALLET SWITCHES + DEPOSIT/WITHDRAW METHODS CRUD
                    item(key = "wallet_switches") {
                        var bannerTitle by remember(settings.bannerTitle) { mutableStateOf(settings.bannerTitle) }
                        var bannerPrize by remember(settings.bannerPrizeText) { mutableStateOf(settings.bannerPrizeText) }
                        GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Master Access Switches",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Allow Player Deposit Requests", color = TextPrimary, fontSize = 13.sp)
                                    Switch(
                                        checked = settings.depositsEnabled,
                                        onCheckedChange = { onSaveSettings(settings.copy(depositsEnabled = it)) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldBright)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Allow Player Withdrawal Requests", color = TextPrimary, fontSize = 13.sp)
                                    Switch(
                                        checked = settings.withdrawalsEnabled,
                                        onCheckedChange = { onSaveSettings(settings.copy(withdrawalsEnabled = it)) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldBright)
                                    )
                                }
                                OutlinedTextField(
                                    value = bannerTitle,
                                    onValueChange = { if (it.length <= 60) bannerTitle = it },
                                    label = { Text("Lobby Banner Title") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = bannerPrize,
                                    onValueChange = { if (it.length <= 40) bannerPrize = it },
                                    label = { Text("Lobby Prize Text") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (bannerTitle != settings.bannerTitle || bannerPrize != settings.bannerPrizeText) {
                                    GoldPrimaryButton(
                                        text = "Save Banner Text",
                                        enabled = !busy,
                                        onClick = {
                                            onSaveSettings(settings.copy(bannerTitle = bannerTitle, bannerPrizeText = bannerPrize))
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    item(key = "add_method_btn") {
                        GoldPrimaryButton(
                            text = "Add Deposit / Withdrawal Method",
                            icon = Icons.Filled.Add,
                            onClick = { showNewMethodDialog = true },
                            testTagName = "admin_add_method_btn",
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)
                        )
                    }

                    items(methods, key = { it.id }) { method ->
                        GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${method.name} (${method.direction})",
                                            color = GoldCream,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "${method.accountTitle} • ${method.accountNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Range: ${formatCoins(method.minAmount)} – ${formatCoins(method.maxAmount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright
                                        )
                                    }
                                    Switch(
                                        checked = method.enabled,
                                        onCheckedChange = { onSaveMethod(method.copy(enabled = it)) {} }
                                    )
                                    IconButton(onClick = { editingMethod = method }) {
                                        Icon(Icons.Filled.Edit, "Edit method", tint = GoldBright)
                                    }
                                    IconButton(onClick = { onDeleteMethod(method.id, method.name) }) {
                                        Icon(Icons.Filled.Delete, "Delete method", tint = DangerRed)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // REGISTERED PLAYERS MANAGEMENT (with Mobile Number search & direct Chat)
                    item(key = "player_search") {
                        OutlinedTextField(
                            value = playerSearch,
                            onValueChange = { if (it.length <= 50) playerSearch = it },
                            label = { Text("Search name, email, or mobile number") },
                            leadingIcon = { Icon(Icons.Filled.Search, null, tint = GoldBright) },
                            trailingIcon = {
                                if (playerSearch.isNotEmpty()) {
                                    IconButton(onClick = { playerSearch = "" }) {
                                        Icon(Icons.Filled.Close, "Clear", tint = TextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                                .testTag("admin_player_search_input")
                        )
                    }

                    val filteredUsers = users.filter { u ->
                        val q = playerSearch.trim()
                        q.isBlank() ||
                            u.displayName.contains(q, ignoreCase = true) ||
                            u.email.contains(q, ignoreCase = true) ||
                            u.phoneNumber.contains(q, ignoreCase = true)
                    }

                    items(filteredUsers, key = { it.userId }) { user ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp),
                            borderColor = if (user.accountActive()) StageBorder.copy(alpha = 0.45f) else DangerRed
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlayerAvatar(avatarIndex = user.avatarIndex, size = 40.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${user.displayName} (VIP ${user.vipLevel})",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    if (user.hasMobileNumber()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(Icons.Filled.PhoneAndroid, null, tint = GoldBright, modifier = Modifier.size(12.dp))
                                            Text(
                                                text = user.phoneNumber,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldCream,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Text(user.email, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "Bal: ${formatCoins(user.balance)} • Won: ${formatCoins(user.totalWon)} • ${user.accountStatus}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (user.accountActive()) EmeraldBright else DangerRed
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onOpenPlayerChat(
                                            SupportChatThread(
                                                id = user.userId,
                                                userId = user.userId,
                                                userDisplayName = user.displayName,
                                                userPhone = user.phoneNumber
                                            )
                                        )
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Chat, "Chat with player", tint = EmeraldBright)
                                }
                                OutlinedButton(
                                    onClick = { editingPlayer = user },
                                    border = BorderStroke(1.dp, GoldBright),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Edit", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Review Request Confirmation Dialog
    reviewingRequest?.let { (req, approve) ->
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewingRequest = null },
            containerColor = StageSurfaceElevated,
            title = {
                Text(
                    text = if (approve) "Approve ${req.requestType}?" else "Reject ${req.requestType}?",
                    color = if (approve) EmeraldBright else DangerRed,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${req.userDisplayName} • ${formatCoins(req.amount)} coins via ${req.methodName}\nRef: ${req.accountRef}",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (approve) {
                        Text(
                            text = if (req.requestType == "DEPOSIT") "This will immediately ADD +${formatCoins(req.amount)} virtual coins to the player's balance."
                            else "This will immediately DEDUCT -${formatCoins(req.amount)} virtual coins from the player's balance.",
                            color = GoldBright,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { if (it.length <= 160) note = it },
                        label = { Text("Admin note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReviewRequest(req.id, approve, note)
                        reviewingRequest = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (approve) EmeraldBright else DangerRed,
                        contentColor = if (approve) StageNavy else Color.White
                    )
                ) {
                    Text(if (approve) "Confirm Approve" else "Confirm Reject", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewingRequest = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Create / Edit Payment Method Dialog
    if (showNewMethodDialog || editingMethod != null) {
        MethodEditorDialog(
            initial = editingMethod ?: PaymentMethod(minAmount = 100.0, maxAmount = 50000.0, enabled = true),
            onDismiss = {
                showNewMethodDialog = false
                editingMethod = null
            },
            onSave = { updated ->
                onSaveMethod(updated) {
                    showNewMethodDialog = false
                    editingMethod = null
                }
            }
        )
    }

    // Adjust Player Dialog
    editingPlayer?.let { player ->
        PlayerAdjustDialog(
            player = player,
            onDismiss = { editingPlayer = null },
            onSave = { bal, vip, status ->
                onAdjustPlayer(player.userId, bal, vip, status) {
                    editingPlayer = null
                }
            }
        )
    }

    // Change 6-Digit Master Code Dialog
    if (showChangePinDialog) {
        var newPin by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var pinErr by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) showChangePinDialog = false },
            containerColor = StageSurfaceElevated,
            title = { Text("Change Admin Master Code", color = GoldBright, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter and confirm a new 6-digit Master Code. Stored encrypted with PBKDF2-SHA256.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = {
                            pinErr = null
                            newPin = it.filter(Char::isDigit).take(6)
                        },
                        label = { Text("New 6-Digit Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = {
                            pinErr = null
                            confirmPin = it.filter(Char::isDigit).take(6)
                        },
                        label = { Text("Confirm 6-Digit Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinErr != null) {
                        Text(pinErr ?: "", color = DangerRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPin.length != 6) {
                            pinErr = "Code must be exactly 6 digits."
                        } else if (newPin != confirmPin) {
                            pinErr = "Codes do not match."
                        } else {
                            onChangeMasterCode(newPin) { err ->
                                if (err == null) showChangePinDialog = false
                                else pinErr = err
                            }
                        }
                    },
                    enabled = !busy && newPin.length == 6 && confirmPin.length == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = StageNavy)
                ) {
                    Text(if (busy) "Saving..." else "Update Code", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePinDialog = false }, enabled = !busy) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AdminGameControlCard(
    game: GameConfig,
    globalOffset: Long,
    onSave: (rtp: Long, delta: Long, enabled: Boolean, badge: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var rtp by remember(game.id, game.rtpPercent) { mutableFloatStateOf(game.rtpPercent.toFloat()) }
    var delta by remember(game.id, game.winBoostDelta) { mutableStateOf(game.winBoostDelta) }
    val eff = (rtp.roundToLong() + delta + globalOffset).coerceIn(10L, 99L)
    val dirty = rtp.roundToLong() != game.rtpPercent || delta != game.winBoostDelta

    GlassCard(
        modifier = modifier,
        borderColor = if (game.enabled) StageBorder.copy(alpha = 0.5f) else HotRed.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(game.title, color = GoldCream, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    Text(
                        text = "${game.category} • Base ${rtp.roundToLong()}% • Adj ${if (delta >= 0) "+$delta" else "$delta"}% • Live $eff%",
                        color = EmeraldBright,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (game.badge) {
                        "HOT" -> HotRed
                        "NEW" -> EmeraldBright
                        else -> StageNavy
                    },
                    modifier = Modifier.clickable {
                        val next = when (game.badge) {
                            "NONE" -> "HOT"
                            "HOT" -> "NEW"
                            else -> "NONE"
                        }
                        onSave(game.rtpPercent, game.winBoostDelta, game.enabled, next)
                    }
                ) {
                    Text(
                        text = game.badge,
                        color = if (game.badge == "NEW") StageNavy else Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.size(6.dp))
                Switch(
                    checked = game.enabled,
                    onCheckedChange = { onSave(game.rtpPercent, game.winBoostDelta, it, game.badge) }
                )
            }

            Slider(
                value = rtp,
                onValueChange = { rtp = it },
                valueRange = 10f..99f,
                colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = EmeraldBright)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(-10L, -5L, 5L, 10L).forEach { step ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (step < 0) DangerSurface else SuccessSurface,
                        border = BorderStroke(1.dp, if (step < 0) HotRed else EmeraldBright),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val nextDelta = (delta + step).coerceIn(-40L, 40L)
                                delta = nextDelta
                                onSave(rtp.roundToLong(), nextDelta, game.enabled, game.badge)
                            }
                    ) {
                        Text(
                            text = if (step > 0) "+$step%" else "$step%",
                            color = if (step < 0) HotOrange else EmeraldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                }
                if (dirty) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GoldBright,
                        modifier = Modifier.clickable {
                            onSave(rtp.roundToLong(), delta, game.enabled, game.badge)
                        }
                    ) {
                        Text(
                            text = "SAVE",
                            color = StageNavy,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRequestCard(
    req: WalletRequest,
    busy: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPending = req.status == "PENDING"
    GlassCard(
        modifier = modifier,
        borderColor = when (req.status) {
            "APPROVED" -> EmeraldBright.copy(alpha = 0.5f)
            "REJECTED" -> DangerRed.copy(alpha = 0.5f)
            else -> GoldBright
        }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${req.requestType} • ${req.userDisplayName}",
                    color = if (req.requestType == "DEPOSIT") EmeraldBright else GoldAmber,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "${formatCoins(req.amount)} Coins",
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }
            Text(
                text = "Method: ${req.methodName} • Ref: ${req.accountRef}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )
            if (!req.note.isNullOrBlank()) {
                Text("Player note: ${req.note}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (isPending) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        enabled = !busy,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = StageNavy),
                        modifier = Modifier.weight(1f).testTag("approve_req_${req.id}")
                    ) {
                        Icon(Icons.Filled.Check, null, modifier = Modifier.size(16.dp))
                        Text(" Approve", fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !busy,
                        border = BorderStroke(1.dp, DangerRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        modifier = Modifier.weight(1f).testTag("reject_req_${req.id}")
                    ) {
                        Icon(Icons.Filled.Close, null, modifier = Modifier.size(16.dp))
                        Text(" Reject", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (req.status == "APPROVED") SuccessSurface else if (req.status == "REJECTED") DangerSurface else PendingSurface
                ) {
                    Text(
                        text = "${req.status}${if (!req.adminNote.isNullOrBlank()) " — ${req.adminNote}" else ""}",
                        color = if (req.status == "APPROVED") EmeraldBright else DangerRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MethodEditorDialog(
    initial: PaymentMethod,
    onDismiss: () -> Unit,
    onSave: (PaymentMethod) -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var direction by remember { mutableStateOf(initial.direction) }
    var title by remember { mutableStateOf(initial.accountTitle) }
    var number by remember { mutableStateOf(initial.accountNumber) }
    var instr by remember { mutableStateOf(initial.instructions) }
    var minAmt by remember { mutableStateOf(initial.minAmount.toInt().toString()) }
    var maxAmt by remember { mutableStateOf(initial.maxAmount.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StageSurfaceElevated,
        title = {
            Text(
                text = if (initial.id.isBlank()) "Add Wallet Method" else "Edit Wallet Method",
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 40) name = it }, label = { Text("Method Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MethodDirection.entries.forEach { d ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (direction == d.raw) GoldBright else StageNavy,
                            modifier = Modifier.weight(1f).clickable { direction = d.raw }
                        ) {
                            Text(
                                text = d.raw,
                                color = if (direction == d.raw) StageNavy else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(value = title, onValueChange = { if (it.length <= 60) title = it }, label = { Text("Account Title") }, singleLine = true)
                OutlinedTextField(value = number, onValueChange = { if (it.length <= 60) number = it }, label = { Text("Account Number / Handle") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = minAmt,
                        onValueChange = { minAmt = it.filter(Char::isDigit) },
                        label = { Text("Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxAmt,
                        onValueChange = { maxAmt = it.filter(Char::isDigit) },
                        label = { Text("Max") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = instr, onValueChange = { if (it.length <= 200) instr = it }, label = { Text("Instructions") }, maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mn = (minAmt.toDoubleOrNull() ?: 100.0).coerceAtLeast(10.0)
                    val mx = (maxAmt.toDoubleOrNull() ?: 50000.0).coerceAtLeast(mn)
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            direction = direction,
                            accountTitle = title.trim(),
                            accountNumber = number.trim(),
                            instructions = instr.trim(),
                            minAmount = mn,
                            maxAmount = mx
                        )
                    )
                },
                enabled = name.trim().length >= 2 && title.isNotBlank() && number.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = StageNavy)
            ) {
                Text("Save", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun PlayerAdjustDialog(
    player: UserProfile,
    onDismiss: () -> Unit,
    onSave: (balance: Double, vip: Long, status: String) -> Unit
) {
    var balText by remember { mutableStateOf(player.balance.toString()) }
    var vipText by remember { mutableStateOf(player.vipLevel.toString()) }
    var suspended by remember { mutableStateOf(!player.accountActive()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StageSurfaceElevated,
        title = { Text("Adjust ${player.displayName}", color = GoldBright, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = balText,
                    onValueChange = { balText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Virtual Coin Balance") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldBright)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(500.0, 1000.0, 5000.0).forEach { add ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessSurface,
                            modifier = Modifier.weight(1f).clickable {
                                val cur = balText.toDoubleOrNull() ?: 0.0
                                balText = (cur + add).toString()
                            }
                        ) {
                            Text(
                                "+${add.toInt()}",
                                color = EmeraldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = vipText,
                    onValueChange = { vipText = it.filter(Char::isDigit) },
                    label = { Text("VIP Level (1–10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Suspend Account", color = DangerRed, fontWeight = FontWeight.SemiBold)
                    Switch(checked = suspended, onCheckedChange = { suspended = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val b = (balText.toDoubleOrNull() ?: player.balance).coerceAtLeast(0.0)
                    val v = (vipText.toLongOrNull() ?: player.vipLevel).coerceIn(1L, 10L)
                    onSave(b, v, if (suspended) "SUSPENDED" else "ACTIVE")
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = StageNavy)
            ) {
                Text("Update Player", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}
