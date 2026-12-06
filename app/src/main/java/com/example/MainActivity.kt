package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DefaultCatalog
import com.example.data.GameConfig
import com.example.data.RoyalSpinRepository
import com.example.data.SupportChatThread
import com.example.data.UiState
import com.example.data.signOutUser
import com.example.ui.components.MainTab
import com.example.ui.components.RoyalBottomNavBar
import com.example.ui.components.StageBackground
import com.example.ui.screens.AdminMasterCodeScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.LiveChatScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.MaintenanceOverlayScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.MobileRegistrationDialog
import com.example.ui.screens.PromoScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.HotOrange
import com.example.ui.theme.HotRed
import com.example.ui.theme.RoyalSpinTheme
import com.example.ui.theme.StageNavy
import com.example.ui.theme.StageSurface
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RoyalSpinViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private data class ActiveChatTarget(
    val userId: String,
    val title: String,
    val subtitle: String,
    val playerDisplayName: String,
    val playerPhone: String,
    val asAdmin: Boolean
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            RoyalSpinTheme {
                RoyalSpinRoot()
            }
        }
    }
}

@Composable
private fun RoyalSpinRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null || user.uid.isBlank()) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedApp(
                userId = uid,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    userId: String,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val activityContext = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(activityContext) { CredentialManager.create(activityContext) }

    val vm: RoyalSpinViewModel = viewModel(
        key = userId,
        factory = viewModelFactory {
            initializer {
                RoyalSpinViewModel(
                    userId = userId,
                    repository = RoyalSpinRepository(context)
                )
            }
        }
    )

    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val gamesState by vm.gamesState.collectAsStateWithLifecycle()
    val games = (gamesState as? UiState.Success)?.data ?: DefaultCatalog.defaultGames
    val liveCloudGames by vm.liveGamesFromCloud.collectAsStateWithLifecycle()
    val settings by vm.appSettings.collectAsStateWithLifecycle()
    val leaderboard by vm.leaderboard.collectAsStateWithLifecycle()
    val paymentMethods by vm.paymentMethods.collectAsStateWithLifecycle()
    val myRequests by vm.myWalletRequests.collectAsStateWithLifecycle()
    val myHistory by vm.myGameHistory.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val adminSecurity by vm.adminSecurity.collectAsStateWithLifecycle()
    val adminUnlocked by vm.adminUnlocked.collectAsStateWithLifecycle()
    val allRequestsAdmin by vm.allWalletRequestsAdmin.collectAsStateWithLifecycle()
    val allUsersAdmin by vm.allUsersAdmin.collectAsStateWithLifecycle()
    val myChatThread by vm.myChatThread.collectAsStateWithLifecycle()
    val allChatThreadsAdmin by vm.allChatThreadsAdmin.collectAsStateWithLifecycle()
    val activeChatMessages by vm.activeChatMessages.collectAsStateWithLifecycle()
    val busy by vm.busyAction.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        val msg = toastMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    var selectedTab by remember { mutableStateOf(MainTab.GAMES) }
    var activeGameId by remember { mutableStateOf<String?>(null) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showAdminPinGate by remember { mutableStateOf(false) }
    var adminInitialTab by remember { mutableIntStateOf(0) }
    var activeChatTarget by remember { mutableStateOf<ActiveChatTarget?>(null) }
    var dismissedPhonePrompt by remember { mutableStateOf(false) }

    val activeGame: GameConfig? = remember(activeGameId, games) {
        activeGameId?.let { id -> games.firstOrNull { it.id == id } }
    }
    val pendingAdminCount = remember(allRequestsAdmin) {
        allRequestsAdmin.count { it.status == "PENDING" }
    }
    val adminUnreadChats = remember(allChatThreadsAdmin) {
        allChatThreadsAdmin.sumOf { it.unreadForAdmin }.toInt()
    }
    val myUnreadSupport = (myChatThread?.unreadForUser ?: 0L).toInt()
    val effectiveUnreadBadge = if (isAdmin) adminUnreadChats else myUnreadSupport

    fun openAdminWithGate(tab: Int = 0) {
        adminInitialTab = tab
        if (adminUnlocked) {
            showAdminPanel = true
        } else {
            showAdminPinGate = true
        }
    }

    fun openMySupportChat() {
        val pName = profile?.displayName?.ifBlank { "Player" } ?: "Player"
        val pPhone = profile?.phoneNumber ?: ""
        vm.openChatThread(userId)
        activeChatTarget = ActiveChatTarget(
            userId = userId,
            title = "Live Support • ${settings.adminDisplayName}",
            subtitle = "Online • Direct Admin Chat",
            playerDisplayName = pName,
            playerPhone = pPhone,
            asAdmin = false
        )
    }

    fun openAdminReplyChat(thread: SupportChatThread) {
        val tUid = thread.userId.ifBlank { thread.id }
        val pName = thread.userDisplayName.ifBlank { "Player" }
        val pPhone = thread.userPhone
        vm.openChatThread(tUid)
        activeChatTarget = ActiveChatTarget(
            userId = tUid,
            title = pName,
            subtitle = if (pPhone.isNotBlank()) "Mobile: $pPhone • Live" else "Player Live Support",
            playerDisplayName = pName,
            playerPhone = pPhone,
            asAdmin = true
        )
    }

    fun performSignOut() {
        signOutUser(
            credentialManager = credentialManager,
            scope = scope,
            onBeforeSignOut = {
                activeGameId = null
                showAdminPanel = false
                showAdminPinGate = false
                activeChatTarget = null
                vm.openChatThread(null)
                vm.lockAdminPortal()
            },
            onSignOutComplete = onSignedOut
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            activeChatTarget != null -> {
                val target = activeChatTarget!!
                LiveChatScreen(
                    title = target.title,
                    subtitle = target.subtitle,
                    messages = activeChatMessages,
                    viewerIsAdmin = target.asAdmin,
                    onSendMessage = { msg ->
                        vm.sendSupportMessage(
                            threadUserId = target.userId,
                            playerDisplayName = target.playerDisplayName,
                            playerPhone = target.playerPhone,
                            asAdmin = target.asAdmin,
                            text = msg
                        )
                    },
                    onMarkRead = { vm.markChatRead(target.userId, target.asAdmin) },
                    onBack = {
                        activeChatTarget = null
                        vm.openChatThread(null)
                    }
                )
            }

            showAdminPinGate -> {
                AdminMasterCodeScreen(
                    adminDisplayName = settings.adminDisplayName,
                    pinConfigured = adminSecurity?.configured() == true,
                    isAdminAccount = isAdmin,
                    busy = busy,
                    onSetupMasterCode = { pin, onResult ->
                        vm.setupAdminMasterCode(pin) { err ->
                            onResult(err)
                            if (err == null) {
                                showAdminPinGate = false
                                showAdminPanel = true
                            }
                        }
                    },
                    onVerifyMasterCode = { pin, onResult ->
                        vm.verifyAdminMasterCode(pin) { ok ->
                            onResult(ok)
                            if (ok) {
                                showAdminPinGate = false
                                showAdminPanel = true
                            }
                        }
                    },
                    onBack = { showAdminPinGate = false }
                )
            }

            showAdminPanel && isAdmin && adminUnlocked -> {
                AdminPanelScreen(
                    games = liveCloudGames.ifEmpty { games },
                    cloudGamesEmpty = liveCloudGames.isEmpty(),
                    settings = settings,
                    requests = allRequestsAdmin,
                    methods = paymentMethods,
                    users = allUsersAdmin,
                    chatThreads = allChatThreadsAdmin,
                    busy = busy,
                    initialTab = adminInitialTab,
                    onSeedDefaults = { vm.seedDefaults(it) },
                    onUpdateGame = { g, rtp, delta, enabled, badge ->
                        vm.updateGameControls(
                            game = g,
                            rtpPercent = rtp,
                            winBoostDelta = delta,
                            enabled = enabled,
                            badge = badge
                        )
                    },
                    onSaveSettings = { vm.saveAppSettings(it) },
                    onReviewRequest = { id, approve, note -> vm.reviewWalletRequest(id, approve, note) },
                    onSaveMethod = { method, onDone -> vm.savePaymentMethod(method, onDone) },
                    onDeleteMethod = { id, name -> vm.deletePaymentMethod(id, name) },
                    onAdjustPlayer = { uid, bal, vip, status, onDone ->
                        vm.adminAdjustPlayer(uid, bal, vip, status, onDone)
                    },
                    onOpenPlayerChat = { thread -> openAdminReplyChat(thread) },
                    onChangeMasterCode = { newPin, onDone -> vm.setupAdminMasterCode(newPin, onDone) },
                    onLockAdmin = {
                        vm.lockAdminPortal()
                        showAdminPanel = false
                    },
                    onBack = { showAdminPanel = false }
                )
            }

            settings.maintenanceMode && !isAdmin -> {
                MaintenanceOverlayScreen(
                    settings = settings,
                    unreadSupportCount = myUnreadSupport,
                    onOpenLiveChat = { openMySupportChat() },
                    onSignOut = { performSignOut() }
                )
            }

            activeGame != null -> {
                GamePlayScreen(
                    game = activeGame,
                    profile = profile,
                    settings = settings,
                    onRecordRound = { bet, payout, mult, rtp, summary ->
                        vm.recordRound(activeGame, bet, payout, mult, rtp, summary)
                    },
                    onOpenDeposit = {
                        activeGameId = null
                        selectedTab = MainTab.DEPOSIT
                    },
                    onBack = { activeGameId = null }
                )
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 840.dp
                    StageBackground {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                if (!useRail) {
                                    RoyalBottomNavBar(
                                        selectedTab = selectedTab,
                                        pendingAdminRequests = pendingAdminCount + adminUnreadChats,
                                        isAdmin = isAdmin,
                                        onSelect = { selectedTab = it }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .statusBarsPadding()
                            ) {
                                if (useRail) {
                                    val navItems = listOf(
                                        Triple(MainTab.GAMES, stringResource(R.string.nav_games), Icons.Filled.Casino),
                                        Triple(MainTab.PROMO, stringResource(R.string.nav_promo), Icons.Filled.CardGiftcard),
                                        Triple(MainTab.DEPOSIT, stringResource(R.string.nav_deposit), Icons.Filled.AccountBalanceWallet),
                                        Triple(MainTab.EARN, stringResource(R.string.nav_earn), Icons.Filled.MonetizationOn),
                                        Triple(MainTab.MENU, stringResource(R.string.nav_menu), Icons.Filled.Apps)
                                    )
                                    NavigationRail(
                                        containerColor = StageSurface.copy(alpha = 0.94f),
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        navItems.forEach { (tab, label, icon) ->
                                            NavigationRailItem(
                                                selected = selectedTab == tab,
                                                onClick = { selectedTab = tab },
                                                icon = { Icon(icon, label) },
                                                label = { Text(label) },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = StageNavy,
                                                    selectedTextColor = GoldBright,
                                                    indicatorColor = GoldBright,
                                                    unselectedIconColor = TextSecondary,
                                                    unselectedTextColor = TextSecondary
                                                )
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    // Admin-only warning ribbon when Maintenance Mode is ON
                                    if (settings.maintenanceMode && isAdmin) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Brush.horizontalGradient(listOf(HotRed, HotOrange)))
                                                .clickable { openAdminWithGate(3) }
                                                .testTag("admin_maintenance_ribbon")
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Filled.Build, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = "  MAINTENANCE MODE ACTIVE — Tap to manage",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                        if (profileState is UiState.Loading && gamesState is UiState.Loading) {
                                            CircularProgressIndicator(
                                                color = GoldBright,
                                                modifier = Modifier.align(Alignment.Center)
                                            )
                                        } else {
                                            when (selectedTab) {
                                                MainTab.GAMES -> LobbyScreen(
                                                    profile = profile,
                                                    games = games,
                                                    settings = settings,
                                                    leaderboard = leaderboard,
                                                    isAdmin = isAdmin,
                                                    pendingAdminCount = pendingAdminCount,
                                                    unreadSupportCount = effectiveUnreadBadge,
                                                    onOpenGame = { activeGameId = it.id },
                                                    onOpenDeposit = { selectedTab = MainTab.DEPOSIT },
                                                    onOpenLeaderboard = { selectedTab = MainTab.PROMO },
                                                    onOpenHistory = { selectedTab = MainTab.EARN },
                                                    onOpenLiveChat = {
                                                        if (isAdmin) openAdminWithGate(2) else openMySupportChat()
                                                    },
                                                    onOpenAdmin = { openAdminWithGate(0) },
                                                    onOpenProfile = { selectedTab = MainTab.MENU }
                                                )

                                                MainTab.PROMO -> PromoScreen(
                                                    profile = profile,
                                                    settings = settings,
                                                    leaderboard = leaderboard,
                                                    busy = busy,
                                                    onClaimDailyBonus = { vm.claimDailyBonus() },
                                                    onBackToLobby = { selectedTab = MainTab.GAMES }
                                                )

                                                MainTab.DEPOSIT -> WalletScreen(
                                                    profile = profile,
                                                    settings = settings,
                                                    methods = paymentMethods,
                                                    myRequests = myRequests,
                                                    busy = busy,
                                                    isAdmin = isAdmin,
                                                    onSubmitRequest = { type, method, amount, ref, note, onDone ->
                                                        vm.submitWalletRequest(type, method, amount, ref, note, onDone)
                                                    },
                                                    onCopied = { vm.showMessage(it) },
                                                    onOpenAdminMethods = { openAdminWithGate(3) },
                                                    onBackToLobby = { selectedTab = MainTab.GAMES }
                                                )

                                                MainTab.EARN -> EarnScreen(
                                                    profile = profile,
                                                    history = myHistory,
                                                    onCopied = { vm.showMessage(it) },
                                                    onBackToLobby = { selectedTab = MainTab.GAMES }
                                                )

                                                MainTab.MENU -> MenuScreen(
                                                    profile = profile,
                                                    isAdmin = isAdmin,
                                                    pendingAdminCount = pendingAdminCount,
                                                    unreadSupportCount = effectiveUnreadBadge,
                                                    busy = busy,
                                                    onUpdateProfile = { name, avatar, phone ->
                                                        vm.updateProfile(name, avatar, phone)
                                                    },
                                                    onOpenLiveChat = {
                                                        if (isAdmin) openAdminWithGate(2) else openMySupportChat()
                                                    },
                                                    onOpenAdminPanel = { openAdminWithGate(0) },
                                                    onSignOut = { performSignOut() },
                                                    onBackToLobby = { selectedTab = MainTab.GAMES }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // First-run Mobile Number registration prompt for newly signed-in players
        if (profile != null &&
            !profile.hasMobileNumber() &&
            !dismissedPhonePrompt &&
            !showAdminPinGate &&
            !showAdminPanel &&
            activeChatTarget == null
        ) {
            MobileRegistrationDialog(
                initialName = profile.displayName,
                initialPhone = profile.phoneNumber,
                busy = busy,
                onSave = { phone, name ->
                    vm.saveMobileNumber(phone, name) {
                        dismissedPhonePrompt = true
                    }
                },
                onSkip = { dismissedPhonePrompt = true }
            )
        }

        // Snackbar overlay when inside full-screen overlays
        if (showAdminPanel || activeGame != null || showAdminPinGate || activeChatTarget != null) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            )
        }
    }
}
