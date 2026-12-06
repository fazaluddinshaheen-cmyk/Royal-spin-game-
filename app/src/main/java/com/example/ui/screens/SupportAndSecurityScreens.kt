package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.StageBackground
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSurface
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.HotOrange
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PromoIndigo
import com.example.ui.theme.PromoViolet
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSurface
import com.example.ui.theme.StageSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * First-run Mobile Number registration prompt after Google Sign-In.
 * Saves the player's mobile number onto their private Firestore profile for wallet desk & live support.
 */
@Composable
fun MobileRegistrationDialog(
    initialName: String,
    initialPhone: String,
    busy: Boolean,
    onSave: (phone: String, displayName: String) -> Unit,
    onSkip: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    val digits = phone.filter(Char::isDigit).length
    val valid = digits in 7..15 && name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onSkip,
        containerColor = StageSurfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.PhoneAndroid, null, tint = GoldBright, modifier = Modifier.size(24.dp))
                Text(
                    text = "Register Mobile Number",
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Add your mobile number to complete player registration for wallet deposits, withdrawals, and live Admin support.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Player Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBright,
                        unfocusedBorderColor = StageBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }
                        if (cleaned.length <= 20) phone = cleaned
                    },
                    label = { Text("Mobile Number (e.g. 03001234567)") },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, null, tint = GoldBright) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBright,
                        unfocusedBorderColor = StageBorder
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                )
                Text(
                    text = "Secured by your Google Sign-In session. Direct SMS OTP requires enabling Phone Auth in Firebase Console.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = if (busy) "Saving..." else "Complete Registration",
                enabled = valid && !busy,
                onClick = { onSave(phone.trim(), name.trim()) },
                testTagName = "reg_phone_save_btn"
            )
        },
        dismissButton = {
            TextButton(onClick = onSkip, enabled = !busy) {
                Text("Later", color = TextSecondary)
            }
        }
    )
}

/**
 * Dedicated Admin Portal Master Code Lock Screen.
 * - First run: lets the verified Admin set & confirm their own 6-digit Master Code (stored as salted PBKDF2 hash in Firestore).
 * - Subsequent opens: requires entering that 6-digit Master Code on a sleek keypad.
 * - Zero hardcoded PINs in the binary; Firestore rules still enforce verified Admin identity server-side.
 */
@Composable
fun AdminMasterCodeScreen(
    adminDisplayName: String,
    pinConfigured: Boolean,
    isAdminAccount: Boolean,
    busy: Boolean,
    onSetupMasterCode: (pin: String, onResult: (String?) -> Unit) -> Unit,
    onVerifyMasterCode: (pin: String, onResult: (Boolean) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var entered by remember { mutableStateOf("") }
    var firstSetupPin by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val targetLen = 6

    fun onDigit(d: String) {
        if (busy || entered.length >= targetLen) return
        errorMsg = null
        val next = entered + d
        entered = next
        if (next.length == targetLen) {
            if (!isAdminAccount) {
                errorMsg = "Sign in with the verified Admin Google account first."
                entered = ""
                return
            }
            if (!pinConfigured) {
                if (firstSetupPin == null) {
                    firstSetupPin = next
                    entered = ""
                } else if (firstSetupPin == next) {
                    onSetupMasterCode(next) { err ->
                        if (err != null) {
                            errorMsg = err
                            firstSetupPin = null
                            entered = ""
                        }
                    }
                } else {
                    errorMsg = "Master codes did not match. Try again."
                    firstSetupPin = null
                    entered = ""
                }
            } else {
                onVerifyMasterCode(next) { ok ->
                    if (!ok) {
                        errorMsg = "Incorrect Master Code. Please try again."
                        entered = ""
                    }
                }
            }
        }
    }

    StageBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("pin_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = GoldBright)
                }
                Text(
                    text = "ADMIN PORTAL",
                    fontFamily = CinzelFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldBright,
                    fontSize = 18.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(GoldBright, GoldAmber)))
                    .border(2.dp, GoldCream, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (pinConfigured) Icons.Filled.Lock else Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = StageNavy,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            val headline = when {
                !isAdminAccount -> "Restricted Admin Access"
                !pinConfigured && firstSetupPin == null -> "Set 6-Digit Master Code"
                !pinConfigured -> "Confirm Master Code"
                else -> "Enter Admin Master Code"
            }
            val subtitle = when {
                !isAdminAccount -> "Only the verified Admin account can unlock this portal."
                !pinConfigured && firstSetupPin == null -> "Welcome $adminDisplayName. Choose your 6-digit Master Code (stored encrypted in cloud)."
                !pinConfigured -> "Re-enter the same 6-digit code to lock your Admin Panel."
                else -> "Welcome back, $adminDisplayName. Enter your 6-digit code to continue."
            }

            Text(
                text = headline,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = GoldCream,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )

            Spacer(Modifier.height(22.dp))

            // 6 PIN Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(targetLen) { idx ->
                    val filled = idx < entered.length
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (filled) GoldBright else StageSurface)
                            .border(
                                2.dp,
                                if (errorMsg != null) DangerRed else if (filled) GoldCream else StageBorder,
                                CircleShape
                            )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (busy) {
                CircularProgressIndicator(color = GoldBright, modifier = Modifier.size(28.dp))
            } else if (errorMsg != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DangerSurface,
                    border = BorderStroke(1.dp, DangerRed)
                ) {
                    Text(
                        text = errorMsg ?: "",
                        color = TextPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            } else {
                Spacer(Modifier.height(28.dp))
            }

            Spacer(Modifier.height(16.dp))

            // Numeric Keypad
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLR", "0", "DEL")
            )
            Column(
                modifier = Modifier.widthIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (key) {
                                            "CLR", "DEL" -> StageSurface.copy(alpha = 0.7f)
                                            else -> StageSurfaceElevated
                                        }
                                    )
                                    .border(1.2.dp, GoldBright.copy(alpha = 0.45f), CircleShape)
                                    .clickable(enabled = !busy) {
                                        when (key) {
                                            "CLR" -> {
                                                entered = ""
                                                errorMsg = null
                                            }
                                            "DEL" -> {
                                                if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                            }
                                            else -> onDigit(key)
                                        }
                                    }
                                    .testTag("pin_key_$key"),
                                contentAlignment = Alignment.Center
                            ) {
                                when (key) {
                                    "DEL" -> Icon(
                                        Icons.AutoMirrored.Filled.Backspace,
                                        "Delete digit",
                                        tint = GoldBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    "CLR" -> Text(
                                        "CLR",
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    else -> Text(
                                        key,
                                        color = GoldCream,
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 26.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.VerifiedUser, null, tint = EmeraldBright, modifier = Modifier.size(14.dp))
                Text(
                    text = "Protected with PBKDF2-SHA256 cloud hash",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}

/**
 * Full-screen Maintenance Mode lock shown in real time to non-admin players when Admin turns Maintenance ON.
 * Players can still open Live Support Chat to reach the Admin.
 */
@Composable
fun MaintenanceOverlayScreen(
    settings: AppSettings,
    unreadSupportCount: Int,
    onOpenLiveChat: () -> Unit,
    onSignOut: () -> Unit
) {
    StageBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
                borderColor = HotOrange.copy(alpha = 0.8f),
                backgroundColor = PromoIndigo.copy(alpha = 0.92f)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(HotOrange, GoldBright)))
                            .border(2.dp, GoldCream, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = "Under maintenance",
                            tint = StageNavy,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Text(
                        text = "UNDER MAINTENANCE",
                        fontFamily = CinzelFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = GoldBright,
                        textAlign = TextAlign.Center
                    )

                    if (settings.maintenanceEta.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PromoViolet,
                            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "Estimated Return: ${settings.maintenanceEta}",
                                color = GoldCream,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = settings.maintenanceMessage.ifBlank {
                            "Royal Spin is undergoing quick scheduled maintenance. Your virtual coins are safe — please check back soon!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    GoldPrimaryButton(
                        text = if (unreadSupportCount > 0) "Live Support Chat ($unreadSupportCount new)" else "Live Support Chat",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        onClick = onOpenLiveChat,
                        testTagName = "maintenance_chat_btn",
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, StageBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(16.dp))
                        Text("  Sign Out / Switch Account", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
