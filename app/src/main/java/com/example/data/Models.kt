package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.max
import kotlin.math.min

const val BOOTSTRAPPED_ADMIN_EMAIL = "fazaluddinshaheen@gmail.com"
const val DEFAULT_STARTING_COINS = 1000.0

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class GameCategory(val raw: String, val label: String) {
    ALL("ALL", "All"),
    SLOTS("SLOTS", "Slots"),
    FISHING("FISHING", "Fishing"),
    CRASH("CRASH", "Crash"),
    WHEEL("WHEEL", "Wheel");

    companion object {
        fun fromRaw(value: String): GameCategory =
            entries.firstOrNull { it.raw == value } ?: SLOTS
    }
}

enum class GameEngineType(val raw: String) {
    SLOT_3X3("SLOT_3X3"),
    CRASH("CRASH"),
    WHEEL("WHEEL"),
    FISHING("FISHING");

    companion object {
        fun fromRaw(value: String): GameEngineType =
            entries.firstOrNull { it.raw == value } ?: SLOT_3X3
    }
}

enum class GameBadge(val raw: String) {
    NONE("NONE"),
    HOT("HOT"),
    NEW("NEW");

    companion object {
        fun fromRaw(value: String): GameBadge =
            entries.firstOrNull { it.raw == value } ?: NONE
    }
}

enum class MethodDirection(val raw: String, val label: String) {
    DEPOSIT("DEPOSIT", "Deposit Only"),
    WITHDRAW("WITHDRAW", "Withdraw Only"),
    BOTH("BOTH", "Deposit & Withdraw");

    companion object {
        fun fromRaw(value: String): MethodDirection =
            entries.firstOrNull { it.raw == value } ?: BOTH
    }
}

enum class RequestStatus(val raw: String, val label: String) {
    PENDING("PENDING", "Pending"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromRaw(value: String): RequestStatus =
            entries.firstOrNull { it.raw == value } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val email: String = "",
    val phoneNumber: String = "",
    val avatarIndex: Long = 0L,
    val balance: Double = DEFAULT_STARTING_COINS,
    val vipLevel: Long = 1L,
    val totalWon: Double = 0.0,
    val totalWagered: Double = 0.0,
    val spinsCount: Long = 0L,
    val dailyStreak: Long = 0L,
    val lastBonusEpochDay: Long = 0L,
    val referralCode: String = "RSPIN100",
    val accountStatus: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun accountActive(): Boolean = accountStatus == "ACTIVE"
    fun hasMobileNumber(): Boolean = phoneNumber.filter(Char::isDigit).length >= 7
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val avatarIndex: Long = 0L,
    val vipLevel: Long = 1L,
    val totalWon: Double = 0.0,
    val biggestWin: Double = 0.0,
    val listed: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameConfig(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "SLOTS",
    val engineType: String = "SLOT_3X3",
    val artworkKey: String = "garuda",
    val rtpPercent: Long = 88L,
    val winBoostDelta: Long = 0L,
    val volatility: String = "MEDIUM",
    val minBet: Double = 10.0,
    val maxBet: Double = 5000.0,
    val jackpotPool: Double = 0.0,
    val badge: String = "NONE",
    val featured: Boolean = false,
    val enabled: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveRtp(globalOffset: Long): Int =
        min(99, max(10, (rtpPercent + winBoostDelta + globalOffset).toInt()))
}

@Keep
@IgnoreExtraProperties
data class PaymentMethod(
    @DocumentId val id: String = "",
    val name: String = "",
    val direction: String = "BOTH",
    val accountTitle: String = "",
    val accountNumber: String = "",
    val instructions: String = "",
    val minAmount: Double = 100.0,
    val maxAmount: Double = 50000.0,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun supportsDeposit(): Boolean = direction == "DEPOSIT" || direction == "BOTH"
    fun supportsWithdraw(): Boolean = direction == "WITHDRAW" || direction == "BOTH"
}

@Keep
@IgnoreExtraProperties
data class WalletRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userDisplayName: String = "",
    val requestType: String = "DEPOSIT",
    val methodId: String = "",
    val methodName: String = "",
    val amount: Double = 0.0,
    val accountRef: String = "",
    val note: String? = null,
    val status: String = "PENDING",
    val adminNote: String? = null,
    val reviewedBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameHistoryRecord(
    @DocumentId val id: String = "",
    val gameId: String = "",
    val gameTitle: String = "",
    val betAmount: Double = 0.0,
    val payoutAmount: Double = 0.0,
    val multiplier: Double = 0.0,
    val rtpSnapshot: Long = 88L,
    val outcomeSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "global",
    val globalRtpOffset: Long = 0L,
    val depositsEnabled: Boolean = true,
    val withdrawalsEnabled: Boolean = true,
    val bannerTitle: String = "SLOTGAMES DAILY LEADERBOARD",
    val bannerPrizeText: String = "COINS 88,888",
    val welcomeBonus: Double = 1000.0,
    val dailyBonusCoins: Double = 250.0,
    val adminDisplayName: String = "Fazaluddin",
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "Royal Spin is undergoing quick scheduled maintenance. Your virtual coins are safe — please check back soon!",
    val maintenanceEta: String = "30 mins",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSecurityDoc(
    @DocumentId val id: String = "master_code",
    val pinSalt: String = "",
    val pinHash: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun configured(): Boolean = pinSalt.length >= 12 && pinHash.length >= 32
}

@Keep
@IgnoreExtraProperties
data class SupportChatThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userDisplayName: String = "Player",
    val userPhone: String = "",
    val lastMessage: String = "",
    val lastSenderRole: String = "USER",
    val unreadForAdmin: Long = 0L,
    val unreadForUser: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "USER",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun computeVipLevel(totalWagered: Double): Long = when {
    totalWagered >= 500_000 -> 10L
    totalWagered >= 250_000 -> 9L
    totalWagered >= 120_000 -> 8L
    totalWagered >= 60_000 -> 7L
    totalWagered >= 30_000 -> 6L
    totalWagered >= 15_000 -> 5L
    totalWagered >= 6_000 -> 4L
    totalWagered >= 2_500 -> 3L
    totalWagered >= 800 -> 2L
    else -> 1L
}

fun nextVipThreshold(currentVip: Long): Double = when (currentVip) {
    1L -> 800.0
    2L -> 2_500.0
    3L -> 6_000.0
    4L -> 15_000.0
    5L -> 30_000.0
    6L -> 60_000.0
    7L -> 120_000.0
    8L -> 250_000.0
    9L -> 500_000.0
    else -> 500_000.0
}

fun formatCoins(value: Double): String {
    return if (value >= 1_000_000) {
        String.format("%,.0f", value)
    } else if (value % 1.0 == 0.0) {
        String.format("%,.0f", value)
    } else {
        String.format("%,.2f", value)
    }
}

object DefaultCatalog {
    val defaultGames: List<GameConfig> = listOf(
        GameConfig(
            id = "fortune_garuda",
            title = "Fortune Garuda",
            subtitle = "1000x Sun Wings Reels",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "garuda",
            rtpPercent = 88L,
            winBoostDelta = 0L,
            volatility = "HIGH",
            minBet = 10.0,
            maxBet = 5000.0,
            jackpotPool = 1_000_000.0,
            badge = "NONE",
            featured = true,
            enabled = true,
            sortOrder = 1L
        ),
        GameConfig(
            id = "power_of_kraken",
            title = "Power of Kraken",
            subtitle = "Deep Sea Titan Jackpot",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "kraken",
            rtpPercent = 86L,
            winBoostDelta = 0L,
            volatility = "HIGH",
            minBet = 10.0,
            maxBet = 10000.0,
            jackpotPool = 6_262_942.0,
            badge = "NONE",
            featured = true,
            enabled = true,
            sortOrder = 2L
        ),
        GameConfig(
            id = "treasure_aztec",
            title = "Treasure Aztec",
            subtitle = "Sun Temple Golden Spins",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "aztec",
            rtpPercent = 90L,
            winBoostDelta = 0L,
            volatility = "MEDIUM",
            minBet = 10.0,
            maxBet = 5000.0,
            jackpotPool = 2_450_000.0,
            badge = "NONE",
            featured = true,
            enabled = true,
            sortOrder = 3L
        ),
        GameConfig(
            id = "fortune_gems",
            title = "Fortune Gems",
            subtitle = "500x Emerald Dragon Crest",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "gems",
            rtpPercent = 89L,
            winBoostDelta = 0L,
            volatility = "MEDIUM",
            minBet = 10.0,
            maxBet = 5000.0,
            jackpotPool = 0.0,
            badge = "HOT",
            featured = false,
            enabled = true,
            sortOrder = 4L
        ),
        GameConfig(
            id = "lucky_gems",
            title = "Lucky Gems",
            subtitle = "500x Ruby Lion Spin",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "lucky_gems",
            rtpPercent = 87L,
            winBoostDelta = 0L,
            volatility = "MEDIUM",
            minBet = 10.0,
            maxBet = 5000.0,
            jackpotPool = 0.0,
            badge = "HOT",
            featured = false,
            enabled = true,
            sortOrder = 5L
        ),
        GameConfig(
            id = "fortune_gems_2",
            title = "Fortune Gems 2",
            subtitle = "Royal Crown Multipliers",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "gems_2",
            rtpPercent = 85L,
            winBoostDelta = 0L,
            volatility = "HIGH",
            minBet = 20.0,
            maxBet = 10000.0,
            jackpotPool = 4_837_806.0,
            badge = "HOT",
            featured = false,
            enabled = true,
            sortOrder = 6L
        ),
        GameConfig(
            id = "rocket_crash",
            title = "Rocket Crash",
            subtitle = "Cash out before liftoff pop",
            category = "CRASH",
            engineType = "CRASH",
            artworkKey = "rocket",
            rtpPercent = 91L,
            winBoostDelta = 0L,
            volatility = "HIGH",
            minBet = 10.0,
            maxBet = 5000.0,
            jackpotPool = 0.0,
            badge = "HOT",
            featured = false,
            enabled = true,
            sortOrder = 7L
        ),
        GameConfig(
            id = "ocean_hunter",
            title = "Ocean Hunter",
            subtitle = "Catch glowing reef prizes",
            category = "FISHING",
            engineType = "FISHING",
            artworkKey = "ocean",
            rtpPercent = 90L,
            winBoostDelta = 0L,
            volatility = "LOW",
            minBet = 10.0,
            maxBet = 2500.0,
            jackpotPool = 0.0,
            badge = "NEW",
            featured = false,
            enabled = true,
            sortOrder = 8L
        ),
        GameConfig(
            id = "royal_wheel",
            title = "Royal Wheel",
            subtitle = "Spin up to 10x multiplier",
            category = "WHEEL",
            engineType = "WHEEL",
            artworkKey = "wheel",
            rtpPercent = 88L,
            winBoostDelta = 0L,
            volatility = "MEDIUM",
            minBet = 10.0,
            maxBet = 5000.0,
            jackpotPool = 0.0,
            badge = "NEW",
            featured = false,
            enabled = true,
            sortOrder = 9L
        ),
        GameConfig(
            id = "lucky_monkey",
            title = "Lucky Monkey",
            subtitle = "Jungle gold coin reels",
            category = "SLOTS",
            engineType = "SLOT_3X3",
            artworkKey = "monkey",
            rtpPercent = 92L,
            winBoostDelta = 0L,
            volatility = "LOW",
            minBet = 10.0,
            maxBet = 3000.0,
            jackpotPool = 0.0,
            badge = "NEW",
            featured = false,
            enabled = true,
            sortOrder = 10L
        )
    )

    val defaultMethods: List<PaymentMethod> = listOf(
        PaymentMethod(
            id = "easypaisa_desk",
            name = "EasyPaisa Desk",
            direction = "BOTH",
            accountTitle = "Fazaluddin Lounge Desk",
            accountNumber = "Configure in Admin",
            instructions = "Enter your virtual top-up or redemption reference code for admin review.",
            minAmount = 100.0,
            maxAmount = 50000.0,
            enabled = true
        ),
        PaymentMethod(
            id = "jazzcash_desk",
            name = "JazzCash Desk",
            direction = "BOTH",
            accountTitle = "Fazaluddin Lounge Desk",
            accountNumber = "Configure in Admin",
            instructions = "Submit reference ID; admin approves virtual coin balance updates.",
            minAmount = 100.0,
            maxAmount = 50000.0,
            enabled = true
        ),
        PaymentMethod(
            id = "voucher_code",
            name = "Arcade Voucher",
            direction = "DEPOSIT",
            accountTitle = "Club Gift Desk",
            accountNumber = "ROYAL-VOUCHER",
            instructions = "Enter your event voucher code to request bonus virtual coins.",
            minAmount = 50.0,
            maxAmount = 25000.0,
            enabled = true
        ),
        PaymentMethod(
            id = "bank_desk",
            name = "Club Desk Transfer",
            direction = "WITHDRAW",
            accountTitle = "Admin Approval Desk",
            accountNumber = "DESK-001",
            instructions = "Provide receiving desk label for admin virtual coin redemption approval.",
            minAmount = 200.0,
            maxAmount = 100000.0,
            enabled = true
        )
    )
}
