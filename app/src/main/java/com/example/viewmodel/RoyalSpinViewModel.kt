package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminSecurityDoc
import com.example.data.AppSettings
import com.example.data.ChatMessage
import com.example.data.DefaultCatalog
import com.example.data.GameConfig
import com.example.data.GameHistoryRecord
import com.example.data.LeaderboardEntry
import com.example.data.MasterCodeHasher
import com.example.data.PaymentMethod
import com.example.data.RoyalSpinRepository
import com.example.data.SupportChatThread
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WalletRequest
import com.example.data.formatCoins
import com.example.data.unwrapFirestoreCause
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class RoyalSpinViewModel(
    val userId: String,
    private val repository: RoyalSpinRepository
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(repository.isBootstrappedAdmin())
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _activeChatUserId = MutableStateFlow<String?>(null)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _busyAction = MutableStateFlow(false)
    val busyAction: StateFlow<Boolean> = _busyAction.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(userId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = unwrapFirestoreCause(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "Unable to load profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val appSettings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { error ->
            val fsErr = unwrapFirestoreCause(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(AppSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val gamesState: StateFlow<UiState<List<GameConfig>>> = _isAdmin
        .flatMapLatest { admin ->
            repository.observeGames(asAdmin = admin)
                .map<List<GameConfig>, UiState<List<GameConfig>>> { live ->
                    UiState.Success(live.ifEmpty { DefaultCatalog.defaultGames })
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(UiState.Success(DefaultCatalog.defaultGames))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val liveGamesFromCloud: StateFlow<List<GameConfig>> = _isAdmin
        .flatMapLatest { admin ->
            repository.observeGames(asAdmin = admin)
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val leaderboard: StateFlow<List<LeaderboardEntry>> = repository.observeLeaderboard()
        .catch { error ->
            val fsErr = unwrapFirestoreCause(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val paymentMethods: StateFlow<List<PaymentMethod>> = _isAdmin
        .flatMapLatest { admin ->
            repository.observePaymentMethods(asAdmin = admin)
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myWalletRequests: StateFlow<List<WalletRequest>> = repository.observeMyWalletRequests(userId)
        .catch { error ->
            val fsErr = unwrapFirestoreCause(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myGameHistory: StateFlow<List<GameHistoryRecord>> = repository.observeMyGameHistory(userId)
        .catch { error ->
            val fsErr = unwrapFirestoreCause(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allWalletRequestsAdmin: StateFlow<List<WalletRequest>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin || !repository.isBootstrappedAdmin()) flowOf(emptyList())
            else repository.observeAllWalletRequestsAdmin()
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allUsersAdmin: StateFlow<List<UserProfile>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin || !repository.isBootstrappedAdmin()) flowOf(emptyList())
            else repository.observeAllUsersAdmin()
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminSecurity: StateFlow<AdminSecurityDoc?> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(null)
            else repository.observeAdminSecurity()
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(null)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val myChatThread: StateFlow<SupportChatThread?> = repository.observeMyChatThread(userId)
        .catch { error ->
            val fsErr = unwrapFirestoreCause(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allChatThreadsAdmin: StateFlow<List<SupportChatThread>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(emptyList())
            else repository.observeAllChatThreadsAdmin()
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeChatMessages: StateFlow<List<ChatMessage>> = _activeChatUserId
        .flatMapLatest { targetId ->
            if (targetId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeChatMessages(targetId)
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            val profileRes = repository.ensureUserProfile()
            profileRes.onFailure {
                _toastMessage.value = "Sync warning: ${it.localizedMessage ?: "Check connection"}"
            }
            val adminVerified = repository.checkIsAdmin()
            _isAdmin.value = adminVerified
            if (adminVerified) {
                repository.seedDefaultCatalogIfEmpty(forceOverwrite = false)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    suspend fun recordRound(
        game: GameConfig,
        betAmount: Double,
        payoutAmount: Double,
        multiplier: Double,
        rtpSnapshot: Int,
        outcomeSummary: String
    ): Result<Double> {
        val res = repository.recordGameRound(
            gameId = game.id,
            gameTitle = game.title,
            betAmount = betAmount,
            payoutAmount = payoutAmount,
            multiplier = multiplier,
            rtpSnapshot = rtpSnapshot,
            outcomeSummary = outcomeSummary
        )
        res.onFailure {
            _toastMessage.value = it.message ?: "Round could not be saved."
        }
        return res
    }

    fun claimDailyBonus() {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.claimDailyBonus(appSettings.value.dailyBonusCoins)
            _busyAction.value = false
            res.onSuccess { reward ->
                _toastMessage.value = "Claimed +${formatCoins(reward)} daily virtual coins!"
            }.onFailure {
                _toastMessage.value = it.message ?: "Unable to claim daily bonus."
            }
        }
    }

    fun updateProfile(displayName: String, avatarIndex: Long, phoneNumber: String? = null) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.updateProfile(displayName, avatarIndex, phoneNumber)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "Profile updated!"
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to update profile."
            }
        }
    }

    fun saveMobileNumber(phone: String, displayName: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.saveMobileNumber(phone, displayName)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "Mobile number registered!"
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not save mobile number."
            }
        }
    }

    // --- ADMIN MASTER CODE PORTAL ---
    fun setupAdminMasterCode(pin: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = withContext(Dispatchers.Default) {
                repository.setAdminMasterCode(pin)
            }
            _busyAction.value = false
            res.onSuccess {
                _adminUnlocked.value = true
                _toastMessage.value = "Admin Master Code saved & unlocked."
                onResult(null)
            }.onFailure { err ->
                onResult(err.message ?: "Could not save Master Code.")
            }
        }
    }

    fun verifyAdminMasterCode(pin: String, onResult: (Boolean) -> Unit) {
        val sec = adminSecurity.value
        if (sec == null || !sec.configured()) {
            onResult(false)
            return
        }
        viewModelScope.launch {
            _busyAction.value = true
            val ok = withContext(Dispatchers.Default) {
                MasterCodeHasher.verifyPin(pin, sec.pinSalt, sec.pinHash)
            }
            _busyAction.value = false
            if (ok) {
                _adminUnlocked.value = true
            }
            onResult(ok)
        }
    }

    fun lockAdminPortal() {
        _adminUnlocked.value = false
    }

    // --- LIVE SUPPORT CHAT ---
    fun openChatThread(threadUserId: String?) {
        _activeChatUserId.value = threadUserId
    }

    fun sendSupportMessage(
        threadUserId: String,
        playerDisplayName: String,
        playerPhone: String,
        asAdmin: Boolean,
        text: String
    ) {
        val currentProfile = (userProfileState.value as? UiState.Success)?.data
        val senderName = if (asAdmin) {
            appSettings.value.adminDisplayName.ifBlank { "Admin" }
        } else {
            currentProfile?.displayName?.ifBlank { playerDisplayName } ?: playerDisplayName
        }
        viewModelScope.launch {
            val res = repository.sendSupportMessage(
                threadUserId = threadUserId,
                playerDisplayName = playerDisplayName,
                playerPhone = playerPhone,
                senderName = senderName,
                asAdmin = asAdmin,
                text = text
            )
            res.onFailure {
                _toastMessage.value = it.message ?: "Message failed to send."
            }
        }
    }

    fun markChatRead(threadUserId: String, asAdmin: Boolean) {
        viewModelScope.launch {
            repository.markChatRead(threadUserId, asAdmin)
        }
    }

    fun submitWalletRequest(
        requestType: String,
        method: PaymentMethod,
        amount: Double,
        accountRef: String,
        note: String,
        onDone: () -> Unit = {}
    ) {
        val currentProfile = (userProfileState.value as? UiState.Success)?.data
        if (requestType == "WITHDRAW" && currentProfile != null && amount > currentProfile.balance) {
            _toastMessage.value = "Amount exceeds your virtual coin balance."
            return
        }
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.submitWalletRequest(
                userDisplayName = currentProfile?.displayName ?: "Player",
                requestType = requestType,
                method = method,
                amount = amount,
                accountRef = accountRef,
                note = note
            )
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "${if (requestType == "DEPOSIT") "Deposit" else "Withdrawal"} request submitted for Admin approval."
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not submit request."
            }
        }
    }

    // --- ADMIN ACTIONS ---
    fun seedDefaults(forceOverwrite: Boolean) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.seedDefaultCatalogIfEmpty(forceOverwrite)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = if (forceOverwrite) "Default games & methods restored." else "Cloud catalog synced."
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to initialize catalog."
            }
        }
    }

    fun updateGameControls(
        game: GameConfig,
        rtpPercent: Long = game.rtpPercent,
        winBoostDelta: Long = game.winBoostDelta,
        enabled: Boolean = game.enabled,
        badge: String = game.badge,
        volatility: String = game.volatility,
        minBet: Double = game.minBet,
        maxBet: Double = game.maxBet,
        jackpotPool: Double = game.jackpotPool
    ) {
        viewModelScope.launch {
            val res = repository.updateGameControls(
                gameId = game.id,
                rtpPercent = rtpPercent,
                winBoostDelta = winBoostDelta,
                enabled = enabled,
                badge = badge,
                volatility = volatility,
                minBet = minBet,
                maxBet = maxBet,
                jackpotPool = jackpotPool
            )
            res.onSuccess {
                _toastMessage.value = "${game.title} updated (${rtpPercent}% base, ${if (winBoostDelta >= 0) "+$winBoostDelta" else "$winBoostDelta"}% adj)."
            }.onFailure {
                _toastMessage.value = it.message ?: "Could not update game."
            }
        }
    }

    fun saveAppSettings(updated: AppSettings) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.saveAppSettings(updated)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "Global arcade controls saved."
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to save settings."
            }
        }
    }

    fun savePaymentMethod(method: PaymentMethod, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.savePaymentMethod(method)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "Method \"${method.name}\" saved."
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to save method."
            }
        }
    }

    fun deletePaymentMethod(methodId: String, name: String) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.deletePaymentMethod(methodId)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "Removed \"$name\"."
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to delete method."
            }
        }
    }

    fun reviewWalletRequest(requestId: String, approve: Boolean, adminNote: String) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.reviewWalletRequest(requestId, approve, adminNote)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = if (approve) "Request approved & balance updated!" else "Request rejected."
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to review request."
            }
        }
    }

    fun adminAdjustPlayer(targetUid: String, newBalance: Double, newVip: Long, newStatus: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busyAction.value = true
            val res = repository.adminAdjustPlayer(targetUid, newBalance, newVip, newStatus)
            _busyAction.value = false
            res.onSuccess {
                _toastMessage.value = "Player wallet updated."
                onDone()
            }.onFailure {
                _toastMessage.value = it.message ?: "Failed to update player."
            }
        }
    }
}
