package com.example.data.local

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserEntity(
    val authUid: String = "",
    val email: String = "",
    val userId: String = "",
    val sequenceNumber: Long = 0L,
    val playerName: String = "",
    val ffUid: String = "",
    val walletBalance: Double = 0.0,
    val totalWon: Double = 0.0,
    val matchesPlayed: Int = 0,
    val totalKills: Int = 0,
    val referralCode: String = "",
    val referredByAuthUid: String = "",
    val referredByUserId: String = "",
    val referralCount: Int = 0,
    val referralEarnings: Double = 0.0,
    val lastClaimedTokenId: String? = null,
    val lastGiftTransferId: String? = null,
    val lastReceivedGiftId: String? = null,
    val lastCommissionRegId: String? = null,
    val banned: Boolean = false,
    val banReason: String = "",
    val bannedAt: Timestamp? = null,
    val profileImageBase64: String = "",
    val proBadgeEnabled: Boolean = false,
    val proBadgeGrantedBy: String = "",
    val proBadgeGrantedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class PlayerDirectoryEntry(
    val authUid: String = "",
    val userId: String = "",
    val playerName: String = "",
    val referralCode: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryEntity(
    val authUid: String = "",
    val userId: String = "",
    val playerName: String = "",
    val matchesPlayed: Int = 0,
    val totalWon: Double = 0.0,
    val monthlyWon: Double = 0.0,
    val totalKills: Int = 0,
    val profileImageBase64: String = "",
    val proBadgeEnabled: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
data class PlayerPublicAppearance(
    val authUid: String = "",
    val playerName: String = "",
    val profileImageBase64: String = "",
    val proBadgeEnabled: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class BadgeAuditLogEntity(
    @DocumentId val id: String = "",
    val targetAuthUid: String = "",
    val targetUserId: String = "",
    val targetPlayerName: String = "",
    val action: String = BadgeActionType.GRANTED,
    val reason: String = "",
    val adminAuthUid: String = "",
    val adminEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class GiftTransferEntity(
    @DocumentId val id: String = "",
    val senderAuthUid: String = "",
    val senderUserId: String = "",
    val recipientAuthUid: String = "",
    val recipientUserId: String = "",
    val amount: Double = 0.0,
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    val supportTelegram: String = "",
    val supportWhatsapp: String = "",
    val supportPhone: String = "",
    val depositVideoUrl: String = "",
    val giftVideoUrl: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val roomSerialNumber: Int = 0,
    val mode: String = "BR Solo",
    val mapName: String = "Bermuda",
    val entryFee: Double = 0.0,
    val prizePool: Double = 0.0,
    val perKillReward: Double = 0.0,
    val maxSlots: Int = 48,
    val joinedCount: Int = 0,
    val matchTimeText: String = "",
    val matchStartEpochMs: Long = 0L,
    val status: String = TournamentStatus.UPCOMING,
    val roomId: String = "",
    val roomPassword: String = "",
    val rulesSummary: String = "",
    val liveStreamUrl: String = "",
    val broadcastStatus: String = BroadcastStatus.OFFLINE,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RosterMember(
    val number: Int,
    val name: String,
    val ffUid: String
)

@Keep
@IgnoreExtraProperties
data class RegistrationEntity(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val authUid: String = "",
    val userId: String = "",
    val inGameName: String = "",
    val ffUid: String = "",
    val teamSize: Int = 1,
    val teammateNames: String = "",
    val teammateUids: String = "",
    val slotNumber: Int = 0,
    val entryFeePaid: Double = 0.0,
    val killsAwarded: Int = 0,
    val prizeWon: Double = 0.0,
    val teamId: String = "",
    val teamShortName: String = "",
    val teamFullName: String = "",
    val teamLogoUrl: String = "",
    val teamApprovalStatus: String = TeamApprovalStatus.NONE,
    val placementPoints: Int = 0,
    val totalPoints: Int = 0,
    val teamRanking: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @Exclude
    fun rosterMembers(): List<RosterMember> {
        val extraNames = teammateNames.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val extraUids = teammateUids.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val members = mutableListOf(
            RosterMember(
                number = 1,
                name = inGameName.ifBlank { "Player 1" },
                ffUid = ffUid
            )
        )
        val extraCount = maxOf((teamSize - 1).coerceAtLeast(0), maxOf(extraNames.size, extraUids.size))
        for (i in 0 until extraCount) {
            val memberName = extraNames.getOrNull(i).orEmpty().ifBlank { "Player ${i + 2}" }
            val memberUid = extraUids.getOrNull(i).orEmpty()
            members.add(
                RosterMember(
                    number = i + 2,
                    name = memberName,
                    ffUid = memberUid
                )
            )
        }
        return members
    }

    @Exclude
    fun allFfUids(): List<String> {
        val extraUids = teammateUids.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return (listOf(ffUid.trim()) + extraUids).filter { it.isNotEmpty() }
    }

    @Exclude
    fun computedTotalPoints(): Int = if (totalPoints > 0) totalPoints else (killsAwarded + placementPoints)
}

@Keep
data class BroadcastPlayerSnapshot(
    val playerName: String,
    val ffUid: String,
    val profileImageAvailable: Boolean,
    val proBadgeEnabled: Boolean
)

@Keep
data class BroadcastTeamSnapshot(
    val teamId: String,
    val slotNumber: Int,
    val teamShortName: String,
    val teamFullName: String,
    val teamLogoUrl: String,
    val teamApprovalStatus: String,
    val killPoints: Int,
    val placementPoints: Int,
    val totalPoints: Int,
    val teamRanking: Int,
    val players: List<BroadcastPlayerSnapshot>
)

@Keep
data class BroadcastMatchSnapshot(
    val matchId: String,
    val tournamentId: String,
    val roomSerialNumber: Int,
    val title: String,
    val mode: String,
    val mapName: String,
    val matchStatus: String,
    val liveStreamUrl: String,
    val broadcastStatus: String,
    val teams: List<BroadcastTeamSnapshot>
)

@Keep
@IgnoreExtraProperties
data class WalletTransactionEntity(
    @DocumentId val id: String = "",
    val authUid: String = "",
    val userId: String = "",
    val type: String = "",
    val amount: Double = 0.0,
    val method: String = "",
    val accountOrSender: String = "",
    val referenceCode: String = "",
    val status: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val createdAtMillis: Long
        get() = createdAt?.toDate()?.time ?: System.currentTimeMillis()
}

@Keep
@IgnoreExtraProperties
data class VerifiedPaymentTokenEntity(
    @DocumentId val id: String = "",
    val method: String = "",
    val trxId: String = "",
    val amount: Double = 0.0,
    val senderHint: String = "",
    val claimed: Boolean = false,
    val claimedByUserId: String? = null,
    val claimedByAuthUid: String? = null,
    @ServerTimestamp val claimedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    @get:Exclude
    val isClaimed: Boolean
        get() = claimed
}

@Keep
@IgnoreExtraProperties
data class PaymentNumbers(
    val bkash: String = "",
    val nagad: String = "",
    val rocket: String = "",
    val binancePay: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun forMethod(method: String): String = when (method) {
        "bKash" -> bkash
        "Nagad" -> nagad
        "Rocket" -> rocket
        "Binance Pay" -> binancePay
        else -> ""
    }
}

@Keep
@IgnoreExtraProperties
data class AdminConfig(
    val adminEmail: String = DEFAULT_ADMIN_EMAIL,
    val adminPassword: String = DEFAULT_ADMIN_PASSWORD,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_ADMIN_EMAIL = "mrnilofa068@gmail.com"
        const val DEFAULT_ADMIN_PASSWORD = "1122334455"
    }
}

object TournamentStatus {
    const val UPCOMING = "UPCOMING"
    const val LIVE = "LIVE"
    const val COMPLETED = "COMPLETED"
}

object BroadcastStatus {
    const val OFFLINE = "OFFLINE"
    const val READY = "READY"
    const val LIVE = "LIVE"
    const val ENDED = "ENDED"
}

object TeamApprovalStatus {
    const val NONE = "NONE"
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
}

object BadgeActionType {
    const val GRANTED = "GRANTED"
    const val REVOKED = "REVOKED"
}

object TransactionType {
    const val DEPOSIT = "DEPOSIT"
    const val WITHDRAW = "WITHDRAW"
    const val ENTRY_FEE = "ENTRY_FEE"
    const val PRIZE = "PRIZE"
    const val REFUND = "REFUND"
    const val ADMIN_CREDIT = "ADMIN_CREDIT"
    const val GIFT_SENT = "GIFT_SENT"
    const val GIFT_RECEIVED = "GIFT_RECEIVED"
    const val REFERRAL_BONUS = "REFERRAL_BONUS"
}

@Keep
@IgnoreExtraProperties
data class PromoBannerEntity(
    @DocumentId val id: String = "",
    val placement: String = PromoPlacement.HOME,
    val title: String = "",
    val subtitle: String = "",
    val ctaLabel: String = "",
    val targetAction: String = "matches",
    val actionUrl: String = "",
    val imageUrl: String = "",
    val imageBase64: String = "",
    val active: Boolean = true,
    val sortOrder: Int = 1,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object PromoPlacement {
    const val HOME = "HOME"
    const val WELCOME = "WELCOME"
    const val BOTH = "BOTH"
}

object TransactionStatus {
    const val PENDING = "PENDING"
    const val APPROVED = "APPROVED"
    const val REJECTED = "REJECTED"
    const val COMPLETED = "COMPLETED"
}
