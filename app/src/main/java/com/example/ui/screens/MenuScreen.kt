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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.UserProfile
import com.example.data.formatCoins
import com.example.ui.components.GlassCard
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.VipShieldBadge
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldCream
import com.example.ui.theme.HotRed
import com.example.ui.theme.StageBorder
import com.example.ui.theme.StageNavy
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MenuScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    pendingAdminCount: Int,
    unreadSupportCount: Int = 0,
    busy: Boolean,
    onUpdateProfile: (displayName: String, avatarIndex: Long, phoneNumber: String) -> Unit,
    onOpenLiveChat: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onSignOut: () -> Unit,
    onBackToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToLobby)
    var nameInput by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "Player") }
    var phoneInput by remember(profile?.phoneNumber) { mutableStateOf(profile?.phoneNumber ?: "") }
    var avatarChoice by remember(profile?.avatarIndex) { mutableLongStateOf(profile?.avatarIndex ?: 0L) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Profile Header
        item(key = "profile_hdr") {
            GlassCard(
                modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                borderColor = GoldBright.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PlayerAvatar(avatarIndex = avatarChoice, size = 58.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "Player",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (profile?.hasMobileNumber() == true) {
                            Text(
                                text = "Mobile: ${profile.phoneNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldCream,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Balance: ${formatCoins(profile?.balance ?: 0.0)} Coins • ${profile?.accountStatus ?: "ACTIVE"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }
                    VipShieldBadge(vipLevel = profile?.vipLevel ?: 1L)
                }
            }
        }

        // Admin Control Panel Card
        item(key = "admin_entry") {
            if (isAdmin) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(GoldBright, GoldAmber)))
                        .clickable(onClick = onOpenAdminPanel)
                        .testTag("open_admin_panel_button")
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(StageNavy.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin panel",
                                tint = StageNavy,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ADMIN PORTAL (MASTER CODE)",
                                color = StageNavy,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Fazaluddin • Game %, Deposit/Withdraw, Live Chat & Maintenance",
                                color = StageNavy.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (pendingAdminCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(HotRed)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "$pendingAdminCount",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = StageNavy
                        )
                    }
                }
            } else {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp),
                    borderColor = StageBorder.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Lock, null, tint = TextMuted, modifier = Modifier.size(26.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Panel (Restricted)",
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Sign in with verified Admin Google account ($BOOTSTRAPPED_ADMIN_EMAIL) to manage game %, deposit methods & withdrawal approvals.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Live Support Chat Card
        item(key = "live_chat_entry") {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clickable(onClick = onOpenLiveChat)
                    .testTag("menu_live_chat_button"),
                borderColor = EmeraldBright.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(EmeraldBright.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAdmin) Icons.AutoMirrored.Filled.Chat else Icons.Filled.SupportAgent,
                            contentDescription = "Live support chat",
                            tint = EmeraldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAdmin) "Player Support Inbox (Live Chat)" else "Live Support Chat",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isAdmin) "Reply to player messages in real time"
                            else "Message Admin directly for deposit, withdraw & game help",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (unreadSupportCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(HotRed)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "$unreadSupportCount",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = EmeraldBright
                    )
                }
            }
        }

        // Customize Profile & Avatar
        item(key = "edit_profile") {
            GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Edit, null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Edit Player Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldCream,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in 0L..5L) {
                            PlayerAvatar(
                                avatarIndex = i,
                                size = 44.dp,
                                borderColor = if (avatarChoice == i) GoldBright else Color.Transparent,
                                modifier = Modifier
                                    .clickable { avatarChoice = i }
                                    .testTag("avatar_choice_$i")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 40) nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBright,
                            unfocusedBorderColor = StageBorder.copy(alpha = 0.55f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { raw ->
                            val cleaned = raw.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }
                            if (cleaned.length <= 20) phoneInput = cleaned
                        },
                        label = { Text("Mobile Number (e.g. 03001234567)") },
                        leadingIcon = { Icon(Icons.Filled.PhoneAndroid, null, tint = GoldBright) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBright,
                            unfocusedBorderColor = StageBorder.copy(alpha = 0.55f),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedLabelColor = GoldBright,
                            unfocusedLabelColor = TextSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_phone_input")
                    )
                    Text(
                        text = "Your mobile number links with wallet requests and live support. Direct SMS OTP requires enabling Phone Auth in Firebase Console.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    GoldPrimaryButton(
                        text = if (busy) "Saving..." else "Save Profile",
                        enabled = !busy && nameInput.trim().isNotEmpty(),
                        onClick = { onUpdateProfile(nameInput.trim(), avatarChoice, phoneInput.trim()) },
                        testTagName = "save_profile_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Security & Fair Notice
        item(key = "security_card") {
            GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp)) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.VerifiedUser, null, tint = EmeraldBright, modifier = Modifier.size(22.dp))
                    Text(
                        text = stringResource(R.string.virtual_coins_notice) +
                            " Account security is enforced with Google Sign-In and server-side Firestore rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Sign Out
        item(key = "sign_out_btn") {
            OutlinedButton(
                onClick = onSignOut,
                border = BorderStroke(1.dp, DangerRed),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, modifier = Modifier.size(18.dp))
                Text(
                    text = "  ${stringResource(R.string.sign_out)}",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }

        item(key = "footer") {
            Text(
                text = "Royal Spin v1.0",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
