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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppSettings
import com.example.data.PaymentMethod
import com.example.data.RequestStatus
import com.example.data.UserProfile
import com.example.data.WalletRequest
import com.example.data.formatCoins
import com.example.ui.components.CoinIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.HotOrange
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PendingSurface
import com.example.ui.theme.PromoIndigo
import com.example.ui.theme.PromoViolet
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSurface
import com.example.ui.theme.StageSurfaceElevated
import com.example.ui.theme.SuccessSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun WalletScreen(
    profile: UserProfile?,
    settings: AppSettings,
    methods: List<PaymentMethod>,
    myRequests: List<WalletRequest>,
    busy: Boolean,
    isAdmin: Boolean,
    onSubmitRequest: (type: String, method: PaymentMethod, amount: Double, ref: String, note: String, onDone: () -> Unit) -> Unit,
    onCopied: (String) -> Unit,
    onOpenAdminMethods: () -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToLobby)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 Deposit, 1 Withdraw, 2 History
    val isDeposit = selectedTab == 0
    val filteredMethods = remember(methods, selectedTab) {
        methods.filter { it.enabled && if (selectedTab == 0) it.supportsDeposit() else it.supportsWithdraw() }
    }
    var selectedMethodId by remember(filteredMethods) {
        mutableStateOf(filteredMethods.firstOrNull()?.id ?: "")
    }
    val selectedMethod = filteredMethods.firstOrNull { it.id == selectedMethodId } ?: filteredMethods.firstOrNull()

    var amountInput by remember { mutableStateOf("500") }
    var refInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    val tfColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = GoldBright,
        unfocusedBorderColor = StageBorder.copy(alpha = 0.55f),
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = GoldBright,
        unfocusedLabelColor = TextSecondary,
        cursorColor = GoldBright
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Balance Summary Card
        item(key = "wallet_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.horizontalGradient(listOf(PromoIndigo, PromoViolet, StageSurfaceElevated)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "VIRTUAL COIN WALLET",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldCream,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoinIcon(size = 28.dp)
                            Text(
                                text = formatCoins(profile?.balance ?: 0.0),
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 28.sp,
                                color = GoldBright
                            )
                        }
                        Text(
                            text = "All deposits & withdrawals reviewed by Admin (${settings.adminDisplayName})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = GoldBright.copy(alpha = 0.35f),
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }

        // Segmented Tabs
        item(key = "wallet_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(StageSurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val labels = listOf(
                    stringResource(R.string.wallet_deposit_tab),
                    stringResource(R.string.wallet_withdraw_tab),
                    "${stringResource(R.string.wallet_history_tab)} (${myRequests.size})"
                )
                labels.forEachIndexed { idx, label ->
                    val active = idx == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) GoldBright else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .testTag("wallet_tab_$idx")
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (active) StageNavy else TextSecondary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (selectedTab == 0 || selectedTab == 1) {
            val channelOpen = if (isDeposit) settings.depositsEnabled else settings.withdrawalsEnabled
            if (!channelOpen) {
                item(key = "paused") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        borderColor = HotOrange.copy(alpha = 0.7f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Lock, null, tint = HotOrange, modifier = Modifier.size(36.dp))
                            Text(
                                text = "${if (isDeposit) "Deposits" else "Withdrawals"} Paused by Admin",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "The Admin has temporarily disabled new ${if (isDeposit) "deposit" else "withdrawal"} requests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (filteredMethods.isEmpty()) {
                item(key = "no_methods") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "No ${if (isDeposit) "deposit" else "withdrawal"} methods configured yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isAdmin) "Open Admin Control Panel to add or enable methods."
                                else "Please check back once the Admin enables active methods.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            if (isAdmin) {
                                GoldPrimaryButton(
                                    text = "Configure Methods in Admin",
                                    onClick = onOpenAdminMethods
                                )
                            }
                        }
                    }
                }
            } else {
                // Method Picker
                item(key = "method_list") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "1. Choose Admin-Approved Method",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldCream
                        )
                        filteredMethods.forEach { method ->
                            val picked = method.id == selectedMethod?.id
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (picked) StageSurfaceElevated else StageSurface.copy(alpha = 0.78f),
                                border = BorderStroke(
                                    width = if (picked) 2.dp else 1.dp,
                                    color = if (picked) GoldBright else StageBorder.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedMethodId = method.id }
                                    .testTag("method_${method.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isDeposit) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                                contentDescription = null,
                                                tint = if (isDeposit) EmeraldBright else GoldBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = method.name,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            )
                                        }
                                        Text(
                                            text = "${formatCoins(method.minAmount)}–${formatCoins(method.maxAmount)}",
                                            color = GoldBright,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (isDeposit) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${method.accountTitle} • ${method.accountNumber}",
                                                color = TextSecondary,
                                                fontSize = 12.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    clipboard.setText(AnnotatedString(method.accountNumber))
                                                    onCopied("Copied ${method.accountNumber}")
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.ContentCopy,
                                                    contentDescription = "Copy account number",
                                                    tint = GoldBright,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (method.instructions.isNotBlank()) {
                                        Text(
                                            text = method.instructions,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Request Form
                if (selectedMethod != null) {
                    item(key = "wallet_form") {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isDeposit) "2. Submit Virtual Coin Deposit Request"
                                    else "2. Submit Virtual Coin Withdrawal Request",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldCream
                                )

                                // Quick coin presets
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(100, 500, 1000, 5000).forEach { preset ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (amountInput == preset.toString()) GoldBright else StageNavy,
                                            border = BorderStroke(1.dp, StageBorder.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { amountInput = preset.toString() }
                                        ) {
                                            Text(
                                                text = formatCoins(preset.toDouble()),
                                                color = if (amountInput == preset.toString()) StageNavy else TextPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { amountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Virtual Coins (${formatCoins(selectedMethod.minAmount)} - ${formatCoins(selectedMethod.maxAmount)})") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = tfColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wallet_amount_input")
                                )

                                OutlinedTextField(
                                    value = refInput,
                                    onValueChange = { if (it.length <= 80) refInput = it },
                                    label = {
                                        Text(
                                            if (isDeposit) "Reference / Receipt ID"
                                            else "Receiving Account / Handle"
                                        )
                                    },
                                    singleLine = true,
                                    colors = tfColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wallet_ref_input")
                                )

                                OutlinedTextField(
                                    value = noteInput,
                                    onValueChange = { if (it.length <= 160) noteInput = it },
                                    label = { Text("Note for Admin (optional)") },
                                    maxLines = 2,
                                    colors = tfColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
                                val canSubmit = !busy &&
                                    parsedAmount in selectedMethod.minAmount..selectedMethod.maxAmount &&
                                    refInput.trim().length >= 2

                                GoldPrimaryButton(
                                    text = if (busy) "Submitting..." else if (isDeposit) "Submit Deposit Request" else "Submit Withdrawal Request",
                                    enabled = canSubmit,
                                    testTagName = "wallet_submit_button",
                                    onClick = {
                                        onSubmitRequest(
                                            if (isDeposit) "DEPOSIT" else "WITHDRAW",
                                            selectedMethod,
                                            parsedAmount,
                                            refInput.trim(),
                                            noteInput.trim()
                                        ) {
                                            refInput = ""
                                            noteInput = ""
                                            selectedTab = 2
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Request History
            if (myRequests.isEmpty()) {
                item(key = "empty_hist") {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.ReceiptLong, null, tint = GoldBright, modifier = Modifier.size(38.dp))
                            Text("No requests yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Your deposit and withdrawal requests appear here with live Admin approval status.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(myRequests, key = { it.id }) { req ->
                    WalletRequestRow(
                        req = req,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    )
                }
            }
        }

        item(key = "wallet_disclaimer") {
            Text(
                text = stringResource(R.string.virtual_coins_notice),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WalletRequestRow(
    req: WalletRequest,
    modifier: Modifier = Modifier
) {
    val status = RequestStatus.fromRaw(req.status)
    val (bg, fg, icon) = when (status) {
        RequestStatus.APPROVED -> Triple(SuccessSurface, EmeraldBright, Icons.Filled.CheckCircle)
        RequestStatus.REJECTED -> Triple(DangerSurface, DangerRed, Icons.Filled.Lock)
        RequestStatus.PENDING -> Triple(PendingSurface, GoldBright, Icons.Filled.HourglassTop)
    }
    val df = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val timeLabel = req.createdAt?.toDate()?.let { df.format(it) } ?: "Just now"

    GlassCard(modifier = modifier, borderColor = fg.copy(alpha = 0.45f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (req.requestType == "DEPOSIT") "DEPOSIT" else "WITHDRAW",
                        color = if (req.requestType == "DEPOSIT") EmeraldBright else GoldAmber,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "• ${req.methodName}",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = bg) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(icon, null, tint = fg, modifier = Modifier.size(12.dp))
                        Text(status.label, color = fg, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ref: ${req.accountRef}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "${if (req.requestType == "DEPOSIT") "+" else "-"}${formatCoins(req.amount)} Coins",
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                if (!req.adminNote.isNullOrBlank()) {
                    Text("Admin: ${req.adminNote}", style = MaterialTheme.typography.labelSmall, color = fg)
                }
            }
        }
    }
}
