package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

class RoyalSpinRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    fun isBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = false) && user.isEmailVerified
    }

    suspend fun checkIsAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        if (user.email == BOOTSTRAPPED_ADMIN_EMAIL && user.isEmailVerified) return true
        val path = "admins/${user.uid}"
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // --- ACCOUNT REGISTRATION / BOOTSTRAP ---
    suspend fun ensureUserProfile(): Result<UserProfile> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val existing = snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
            if (snap.exists() && existing != null) {
                ensureLeaderboardDoc(existing)
                Result.success(existing)
            } else {
                val safeName = (user.displayName?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                    ?: "Player")
                    .trim()
                    .take(40)
                val safeEmail = (user.email ?: "").take(120)
                val refCode = "RS" + uid.filter { it.isLetterOrDigit() }.uppercase().take(6).padEnd(6, '7')
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "avatarIndex" to 0L,
                    "balance" to DEFAULT_STARTING_COINS,
                    "vipLevel" to 1L,
                    "totalWon" to 0.0,
                    "totalWagered" to 0.0,
                    "spinsCount" to 0L,
                    "dailyStreak" to 0L,
                    "lastBonusEpochDay" to 0L,
                    "referralCode" to refCode,
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
                val createdProfile = UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = safeName,
                    email = safeEmail,
                    avatarIndex = 0L,
                    balance = DEFAULT_STARTING_COINS,
                    vipLevel = 1L,
                    referralCode = refCode,
                    accountStatus = "ACTIVE"
                )
                ensureLeaderboardDoc(createdProfile)
                Result.success(createdProfile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun ensureLeaderboardDoc(profile: UserProfile) {
        val path = "leaderboard/${profile.userId}"
        try {
            val lbRef = db.collection("leaderboard").document(profile.userId)
            if (!lbRef.get().await().exists()) {
                lbRef.set(
                    mapOf(
                        "userId" to profile.userId,
                        "displayName" to profile.displayName.take(40).ifBlank { "Player" },
                        "avatarIndex" to profile.avatarIndex.coerceIn(0L, 5L),
                        "vipLevel" to profile.vipLevel.coerceIn(1L, 10L),
                        "totalWon" to profile.totalWon.coerceAtLeast(0.0),
                        "biggestWin" to 0.0,
                        "listed" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
        }
    }

    // --- REALTIME OBSERVATION STREAMS ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeGames(asAdmin: Boolean): Flow<List<GameConfig>> = flow {
        val uid = requireUserId()
        val path = "games"
        val query = if (asAdmin && isBootstrappedAdmin()) {
            db.collection("games")
        } else {
            db.collection("games").whereEqualTo("enabled", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(GameConfig::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAppSettings(): Flow<AppSettings> = flow {
        val uid = requireUserId()
        val path = "app_settings/global"
        emitAll(
            db.collection("app_settings").document("global")
                .snapshots()
                .map { snap ->
                    snap.toObject(AppSettings::class.java, ServerTimestampBehavior.ESTIMATE) ?: AppSettings()
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("listed", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LeaderboardEntry::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalWon }
                        .take(50)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePaymentMethods(asAdmin: Boolean): Flow<List<PaymentMethod>> = flow {
        val uid = requireUserId()
        val path = "payment_methods"
        val query = if (asAdmin && isBootstrappedAdmin()) {
            db.collection("payment_methods")
        } else {
            db.collection("payment_methods").whereEqualTo("enabled", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(PaymentMethod::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyWalletRequests(uid: String): Flow<List<WalletRequest>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "wallet_requests"
        emitAll(
            db.collection("wallet_requests")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletRequest::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllWalletRequestsAdmin(): Flow<List<WalletRequest>> = flow {
        val uid = requireUserId()
        val path = "wallet_requests"
        emitAll(
            db.collection("wallet_requests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletRequest::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<WalletRequest> { if (it.status == "PENDING") 0 else 1 }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.balance }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyGameHistory(uid: String): Flow<List<GameHistoryRecord>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid/game_history"
        emitAll(
            db.collection("users").document(uid).collection("game_history")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GameHistoryRecord::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(30)
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- PLAYER MUTATIONS ---
    suspend fun recordGameRound(
        gameId: String,
        gameTitle: String,
        betAmount: Double,
        payoutAmount: Double,
        multiplier: Double,
        rtpSnapshot: Int,
        outcomeSummary: String
    ): Result<Double> {
        var path = "users"
        return try {
            val uid = requireUserId()
            require(betAmount in 1.0..100_000.0) { "Bet out of range" }
            require(payoutAmount >= 0.0 && payoutAmount <= 500_000.0) { "Payout out of bounds" }
            path = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val histRef = userRef.collection("game_history").document()
            val lbRef = db.collection("leaderboard").document(uid)

            val newBalance = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val currentBalance = (userSnap.get("balance") as? Number)?.toDouble() ?: 0.0
                val status = userSnap.getString("accountStatus") ?: "ACTIVE"
                if (status != "ACTIVE") {
                    throw IllegalStateException("Your account is currently suspended by admin.")
                }
                if (currentBalance + 0.0001 < betAmount) {
                    throw IllegalStateException("Insufficient virtual coins for this bet.")
                }
                val currentWon = (userSnap.get("totalWon") as? Number)?.toDouble() ?: 0.0
                val currentWagered = (userSnap.get("totalWagered") as? Number)?.toDouble() ?: 0.0
                val currentSpins = (userSnap.get("spinsCount") as? Number)?.toLong() ?: 0L
                val displayName = (userSnap.getString("displayName") ?: "Player").take(40)
                val avatarIndex = (userSnap.get("avatarIndex") as? Number)?.toLong() ?: 0L

                val updatedBalance = ((currentBalance - betAmount + payoutAmount) * 100.0).roundToLong() / 100.0
                val safeBalance = updatedBalance.coerceIn(0.0, 1_000_000_000.0)
                val updatedWagered = ((currentWagered + betAmount) * 100.0).roundToLong() / 100.0
                val updatedWon = ((currentWon + payoutAmount) * 100.0).roundToLong() / 100.0
                val updatedVip = computeVipLevel(updatedWagered)

                val lbSnap = tx.get(lbRef)
                val prevBiggest = (lbSnap.get("biggestWin") as? Number)?.toDouble() ?: 0.0

                tx.update(
                    userRef,
                    mapOf(
                        "balance" to safeBalance,
                        "totalWagered" to updatedWagered,
                        "totalWon" to updatedWon,
                        "spinsCount" to (currentSpins + 1L),
                        "vipLevel" to updatedVip,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val safeGameId = gameId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "arcade_game" }
                tx.set(
                    histRef,
                    mapOf(
                        "gameId" to safeGameId.take(64),
                        "gameTitle" to gameTitle.take(50).ifBlank { "Game" },
                        "betAmount" to betAmount,
                        "payoutAmount" to payoutAmount,
                        "multiplier" to multiplier.coerceIn(0.0, 1000.0),
                        "rtpSnapshot" to rtpSnapshot.coerceIn(10, 99).toLong(),
                        "outcomeSummary" to outcomeSummary.take(80).ifBlank { "Completed" },
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (lbSnap.exists()) {
                    tx.update(
                        lbRef,
                        mapOf(
                            "displayName" to displayName,
                            "avatarIndex" to avatarIndex.coerceIn(0L, 5L),
                            "vipLevel" to updatedVip,
                            "totalWon" to updatedWon,
                            "biggestWin" to max(prevBiggest, payoutAmount),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                safeBalance
            }.await()
            Result.success(newBalance)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyBonus(bonusCoins: Double): Result<Double> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val safeBonus = bonusCoins.coerceIn(50.0, 5000.0)
            val todayEpochDay = System.currentTimeMillis() / 86_400_000L
            path = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val credited = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val status = snap.getString("accountStatus") ?: "ACTIVE"
                if (status != "ACTIVE") throw IllegalStateException("Account suspended.")
                val lastDay = (snap.get("lastBonusEpochDay") as? Number)?.toLong() ?: 0L
                if (lastDay >= todayEpochDay) {
                    throw IllegalStateException("Today's daily bonus has already been claimed!")
                }
                val currentBal = (snap.get("balance") as? Number)?.toDouble() ?: 0.0
                val streak = (snap.get("dailyStreak") as? Number)?.toLong() ?: 0L
                val nextStreak = if (lastDay == todayEpochDay - 1L) streak + 1L else 1L
                val streakReward = min(5000.0, safeBonus + ((nextStreak - 1L) % 7L) * 50.0)
                tx.update(
                    userRef,
                    mapOf(
                        "balance" to (currentBal + streakReward),
                        "dailyStreak" to nextStreak,
                        "lastBonusEpochDay" to todayEpochDay,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                streakReward
            }.await()
            Result.success(credited)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, avatarIndex: Long, phoneNumber: String? = null): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(40)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty." }
            val safeAvatar = avatarIndex.coerceIn(0L, 5L)
            path = "users/$uid"
            val userUpdates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "avatarIndex" to safeAvatar,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (phoneNumber != null) {
                val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }.trim().take(20)
                userUpdates["phoneNumber"] = cleanPhone
            }
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), userUpdates)
            batch.update(
                db.collection("leaderboard").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "avatarIndex" to safeAvatar,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMobileNumber(phoneNumber: String, displayName: String? = null): Result<Unit> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }.trim().take(20)
            require(cleanPhone.filter(Char::isDigit).length >= 7) { "Enter a valid mobile number (at least 7 digits)." }
            path = "users/$uid"
            val updates = mutableMapOf<String, Any>(
                "phoneNumber" to cleanPhone,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanName = displayName?.trim()?.take(40)?.takeIf { it.isNotEmpty() }
            if (cleanName != null) updates["displayName"] = cleanName
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), updates)
            if (cleanName != null) {
                batch.update(
                    db.collection("leaderboard").document(uid),
                    mapOf("displayName" to cleanName, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitWalletRequest(
        userDisplayName: String,
        requestType: String,
        method: PaymentMethod,
        amount: Double,
        accountRef: String,
        note: String
    ): Result<Unit> {
        val path = "wallet_requests"
        return try {
            val uid = requireUserId()
            require(requestType in listOf("DEPOSIT", "WITHDRAW")) { "Invalid request type." }
            require(amount in method.minAmount..method.maxAmount) {
                "Amount must be between ${formatCoins(method.minAmount)} and ${formatCoins(method.maxAmount)}."
            }
            val cleanRef = accountRef.trim().take(80)
            require(cleanRef.length >= 2) { "Please enter a valid reference or account handle." }
            val cleanNote = note.trim().take(160).takeIf { it.isNotEmpty() }

            val docRef = db.collection("wallet_requests").document()
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "userDisplayName" to userDisplayName.trim().take(40).ifBlank { "Player" },
                "requestType" to requestType,
                "methodId" to method.id,
                "methodName" to method.name.take(40),
                "amount" to amount,
                "accountRef" to cleanRef,
                "note" to cleanNote,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN MUTATIONS ---
    suspend fun seedDefaultCatalogIfEmpty(forceOverwrite: Boolean = false): Result<Unit> {
        val path = "games"
        return try {
            requireUserId()
            val batch = db.batch()
            var ops = 0

            val existingGames = db.collection("games").get().await().documents.map { it.id }.toSet()
            for (g in DefaultCatalog.defaultGames) {
                if (forceOverwrite || g.id !in existingGames) {
                    val ref = db.collection("games").document(g.id)
                    batch.set(
                        ref,
                        mapOf(
                            "title" to g.title,
                            "subtitle" to g.subtitle,
                            "category" to g.category,
                            "engineType" to g.engineType,
                            "artworkKey" to g.artworkKey,
                            "rtpPercent" to g.rtpPercent,
                            "winBoostDelta" to g.winBoostDelta,
                            "volatility" to g.volatility,
                            "minBet" to g.minBet,
                            "maxBet" to g.maxBet,
                            "jackpotPool" to g.jackpotPool,
                            "badge" to g.badge,
                            "featured" to g.featured,
                            "enabled" to g.enabled,
                            "sortOrder" to g.sortOrder,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    ops++
                }
            }

            val existingMethods = db.collection("payment_methods").get().await().documents.map { it.id }.toSet()
            for (m in DefaultCatalog.defaultMethods) {
                if (forceOverwrite || m.id !in existingMethods) {
                    val ref = db.collection("payment_methods").document(m.id)
                    batch.set(
                        ref,
                        mapOf(
                            "name" to m.name,
                            "direction" to m.direction,
                            "accountTitle" to m.accountTitle,
                            "accountNumber" to m.accountNumber,
                            "instructions" to m.instructions,
                            "minAmount" to m.minAmount,
                            "maxAmount" to m.maxAmount,
                            "enabled" to m.enabled,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    ops++
                }
            }

            val settingsRef = db.collection("app_settings").document("global")
            if (forceOverwrite || !settingsRef.get().await().exists()) {
                val defaults = AppSettings()
                batch.set(
                    settingsRef,
                    mapOf(
                        "globalRtpOffset" to defaults.globalRtpOffset,
                        "depositsEnabled" to defaults.depositsEnabled,
                        "withdrawalsEnabled" to defaults.withdrawalsEnabled,
                        "bannerTitle" to defaults.bannerTitle,
                        "bannerPrizeText" to defaults.bannerPrizeText,
                        "welcomeBonus" to defaults.welcomeBonus,
                        "dailyBonusCoins" to defaults.dailyBonusCoins,
                        "adminDisplayName" to defaults.adminDisplayName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                ops++
            }

            if (ops > 0) batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateGameControls(
        gameId: String,
        rtpPercent: Long,
        winBoostDelta: Long,
        enabled: Boolean,
        badge: String,
        volatility: String,
        minBet: Double,
        maxBet: Double,
        jackpotPool: Double
    ): Result<Unit> {
        val path = "games/$gameId"
        return try {
            requireUserId()
            val safeMin = minBet.coerceIn(1.0, 10_000.0)
            val safeMax = max(safeMin, maxBet.coerceAtMost(100_000.0))
            db.collection("games").document(gameId).update(
                mapOf(
                    "rtpPercent" to rtpPercent.coerceIn(10L, 99L),
                    "winBoostDelta" to winBoostDelta.coerceIn(-40L, 40L),
                    "enabled" to enabled,
                    "badge" to badge.takeIf { it in listOf("NONE", "HOT", "NEW") }.orEmpty().ifBlank { "NONE" },
                    "volatility" to volatility.takeIf { it in listOf("LOW", "MEDIUM", "HIGH") }.orEmpty().ifBlank { "MEDIUM" },
                    "minBet" to safeMin,
                    "maxBet" to safeMax,
                    "jackpotPool" to jackpotPool.coerceIn(0.0, 999_999_999.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> {
        val path = "app_settings/global"
        return try {
            requireUserId()
            val payload = mapOf(
                "globalRtpOffset" to settings.globalRtpOffset.coerceIn(-30L, 30L),
                "depositsEnabled" to settings.depositsEnabled,
                "withdrawalsEnabled" to settings.withdrawalsEnabled,
                "bannerTitle" to settings.bannerTitle.trim().take(60).ifBlank { "DAILY LEADERBOARD" },
                "bannerPrizeText" to settings.bannerPrizeText.trim().take(40).ifBlank { "COINS 88,888" },
                "welcomeBonus" to settings.welcomeBonus.coerceIn(0.0, 50_000.0),
                "dailyBonusCoins" to settings.dailyBonusCoins.coerceIn(0.0, 5_000.0),
                "adminDisplayName" to settings.adminDisplayName.trim().take(40).ifBlank { "Fazaluddin" },
                "maintenanceMode" to settings.maintenanceMode,
                "maintenanceMessage" to settings.maintenanceMessage.trim().take(240)
                    .ifBlank { "Scheduled maintenance in progress. Please check back soon!" },
                "maintenanceEta" to settings.maintenanceEta.trim().take(40),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val ref = db.collection("app_settings").document("global")
            if (ref.get().await().exists()) {
                ref.update(payload).await()
            } else {
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADMIN MASTER CODE (SALTED PBKDF2 HASH IN ADMIN-ONLY DOC) ---
    fun observeAdminSecurity(): Flow<AdminSecurityDoc?> = flow {
        val uid = requireUserId()
        val path = "admin_security/master_code"
        emitAll(
            db.collection("admin_security").document("master_code")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(AdminSecurityDoc::class.java, ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setAdminMasterCode(pin: String): Result<Unit> {
        val path = "admin_security/master_code"
        return try {
            requireUserId()
            val cleanPin = pin.filter(Char::isDigit)
            require(cleanPin.length in 4..8) { "Master code must be 4 to 8 digits." }
            val (salt, hash) = MasterCodeHasher.hashPin(cleanPin)
            db.collection("admin_security").document("master_code").set(
                mapOf(
                    "pinSalt" to salt,
                    "pinHash" to hash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- REAL-TIME LIVE SUPPORT CHAT ---
    fun observeMyChatThread(uid: String): Flow<SupportChatThread?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "support_chats/$uid"
        emitAll(
            db.collection("support_chats").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(SupportChatThread::class.java, ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllChatThreadsAdmin(): Flow<List<SupportChatThread>> = flow {
        val uid = requireUserId()
        val path = "support_chats"
        emitAll(
            db.collection("support_chats")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportChatThread::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeChatMessages(threadUserId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        require(threadUserId.isNotBlank()) { "Thread user ID must not be blank" }
        val path = "support_chats/$threadUserId/messages"
        emitAll(
            db.collection("support_chats").document(threadUserId).collection("messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val fsErr = unwrapFirestoreCause(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendSupportMessage(
        threadUserId: String,
        playerDisplayName: String,
        playerPhone: String,
        senderName: String,
        asAdmin: Boolean,
        text: String
    ): Result<Unit> {
        val path = "support_chats/$threadUserId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val role = if (asAdmin) "ADMIN" else "USER"
            val preview = cleanText.take(300)
            val threadRef = db.collection("support_chats").document(threadUserId)
            val msgRef = threadRef.collection("messages").document()

            db.runTransaction { tx ->
                val snap = tx.get(threadRef)
                val safePlayerName = playerDisplayName.trim().take(40).ifBlank { "Player" }
                val safePhone = playerPhone.trim().take(20)
                if (!snap.exists()) {
                    tx.set(
                        threadRef,
                        mapOf(
                            "userId" to threadUserId,
                            "userDisplayName" to safePlayerName,
                            "userPhone" to safePhone,
                            "lastMessage" to preview,
                            "lastSenderRole" to role,
                            "unreadForAdmin" to if (asAdmin) 0L else 1L,
                            "unreadForUser" to if (asAdmin) 1L else 0L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val prevAdminUnread = (snap.get("unreadForAdmin") as? Number)?.toLong() ?: 0L
                    val prevUserUnread = (snap.get("unreadForUser") as? Number)?.toLong() ?: 0L
                    tx.update(
                        threadRef,
                        mapOf(
                            "userDisplayName" to (if (asAdmin) (snap.getString("userDisplayName") ?: safePlayerName) else safePlayerName),
                            "userPhone" to (if (asAdmin) (snap.getString("userPhone") ?: safePhone) else safePhone),
                            "lastMessage" to preview,
                            "lastSenderRole" to role,
                            "unreadForAdmin" to if (asAdmin) 0L else min(9999L, prevAdminUnread + 1L),
                            "unreadForUser" to if (asAdmin) min(9999L, prevUserUnread + 1L) else 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.set(
                    msgRef,
                    mapOf(
                        "senderId" to uid,
                        "senderName" to senderName.trim().take(40).ifBlank { if (asAdmin) "Admin" else "Player" },
                        "senderRole" to role,
                        "text" to cleanText,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markChatRead(threadUserId: String, asAdmin: Boolean): Result<Unit> {
        val path = "support_chats/$threadUserId"
        return try {
            requireUserId()
            val ref = db.collection("support_chats").document(threadUserId)
            val snap = ref.get().await()
            if (snap.exists()) {
                val field = if (asAdmin) "unreadForAdmin" else "unreadForUser"
                val cur = (snap.get(field) as? Number)?.toLong() ?: 0L
                if (cur > 0L) {
                    ref.update(
                        mapOf(
                            field to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePaymentMethod(method: PaymentMethod): Result<Unit> {
        val isNew = method.id.isBlank()
        val path = if (isNew) "payment_methods" else "payment_methods/${method.id}"
        return try {
            requireUserId()
            val cleanName = method.name.trim().take(40)
            require(cleanName.length >= 2) { "Method name must be at least 2 characters." }
            val cleanTitle = method.accountTitle.trim().take(60)
            require(cleanTitle.isNotEmpty()) { "Account title is required." }
            val cleanNumber = method.accountNumber.trim().take(60)
            require(cleanNumber.isNotEmpty()) { "Account number / handle is required." }
            val safeMin = method.minAmount.coerceIn(10.0, 1_000_000.0)
            val safeMax = max(safeMin, method.maxAmount.coerceAtMost(10_000_000.0))
            val safeDir = if (method.direction in listOf("DEPOSIT", "WITHDRAW", "BOTH")) method.direction else "BOTH"

            if (isNew) {
                val docRef = db.collection("payment_methods").document()
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "direction" to safeDir,
                        "accountTitle" to cleanTitle,
                        "accountNumber" to cleanNumber,
                        "instructions" to method.instructions.trim().take(200),
                        "minAmount" to safeMin,
                        "maxAmount" to safeMax,
                        "enabled" to method.enabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("payment_methods").document(method.id).update(
                    mapOf(
                        "name" to cleanName,
                        "direction" to safeDir,
                        "accountTitle" to cleanTitle,
                        "accountNumber" to cleanNumber,
                        "instructions" to method.instructions.trim().take(200),
                        "minAmount" to safeMin,
                        "maxAmount" to safeMax,
                        "enabled" to method.enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePaymentMethod(methodId: String): Result<Unit> {
        val path = "payment_methods/$methodId"
        return try {
            requireUserId()
            db.collection("payment_methods").document(methodId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically reviews a Deposit/Withdrawal request and updates player balance inside a single Firestore transaction.
     */
    suspend fun reviewWalletRequest(
        requestId: String,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val path = "wallet_requests/$requestId"
        return try {
            val adminUid = requireUserId()
            val reqRef = db.collection("wallet_requests").document(requestId)
            val cleanNote = adminNote.trim().take(160).takeIf { it.isNotEmpty() }

            db.runTransaction { tx ->
                val reqSnap = tx.get(reqRef)
                if (!reqSnap.exists()) throw IllegalStateException("Request not found.")
                val status = reqSnap.getString("status") ?: "PENDING"
                if (status != "PENDING") throw IllegalStateException("Request already $status.")

                val targetUid = reqSnap.getString("userId")
                    ?: throw IllegalStateException("Invalid request user.")
                val reqType = reqSnap.getString("requestType") ?: "DEPOSIT"
                val amount = (reqSnap.get("amount") as? Number)?.toDouble() ?: 0.0

                val userRef = db.collection("users").document(targetUid)
                val userSnap = tx.get(userRef)
                if (!userSnap.exists()) throw IllegalStateException("Target player profile not found.")
                val currentBal = (userSnap.get("balance") as? Number)?.toDouble() ?: 0.0

                if (approve) {
                    val newBal = if (reqType == "DEPOSIT") {
                        (currentBal + amount).coerceAtMost(1_000_000_000.0)
                    } else {
                        if (currentBal + 0.0001 < amount) {
                            throw IllegalStateException("Player balance (${formatCoins(currentBal)}) is lower than withdrawal amount.")
                        }
                        max(0.0, currentBal - amount)
                    }
                    tx.update(
                        userRef,
                        mapOf(
                            "balance" to ((newBal * 100.0).roundToLong() / 100.0),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val updateMap = mapOf<String, Any?>(
                    "status" to if (approve) "APPROVED" else "REJECTED",
                    "adminNote" to (cleanNote ?: if (approve) "Approved by Admin" else "Rejected by Admin"),
                    "reviewedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                tx.update(reqRef, updateMap)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAdjustPlayer(
        targetUid: String,
        newBalance: Double,
        newVipLevel: Long,
        newStatus: String
    ): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            val safeStatus = if (newStatus == "SUSPENDED") "SUSPENDED" else "ACTIVE"
            db.collection("users").document(targetUid).update(
                mapOf(
                    "balance" to newBalance.coerceIn(0.0, 1_000_000_000.0),
                    "vipLevel" to newVipLevel.coerceIn(1L, 10L),
                    "accountStatus" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
