package com.robloxdashboard.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.robloxdashboard.data.local.Converters
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Entity(tableName = "accounts")
@Serializable
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val encryptedPassword: String, // Stored encrypted via Android Keystore
    val displayName: String? = null,
    val userId: Long? = null, // Roblox user ID
    val avatarUrl: String? = null,
    val robuxBalance: Long? = null,
    val isPremium: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val lastLoginAt: LocalDateTime? = null,
    val sortOrder: Int = 0,
    @TypeConverters(Converters::class) val tags: List<String> = emptyList()
) {
    companion object {
        const val TABLE_NAME = "accounts"
    }
}

@Serializable
data class RobloxUser(
    val id: Long,
    val name: String,
    val displayName: String,
    val description: String = "",
    val created: String,
    val isBanned: Boolean = false,
    val externalAppDisplayName: String? = null,
    val hasVerifiedBadge: Boolean = false
)

@Serializable
data class RobloxCurrency(
    val robux: Long
)

@Serializable
data class RobloxPremium(
    val isPremium: Boolean
)

@Serializable
data class RobloxAvatar(
    val imageUrl: String
)

@Serializable
data class RobloxFriends(
    val count: Int
)

@Serializable
data class RobloxGroups(
    val data: List<RobloxGroup>
)

@Serializable
data class RobloxGroup(
    val id: Long,
    val name: String,
    val description: String,
    val memberCount: Int,
    val role: RobloxGroupRole
)

@Serializable
data class RobloxGroupRole(
    val id: Long,
    val name: String,
    val rank: Int
)

@Serializable
data class RobloxInventory(
    val data: List<RobloxInventoryItem>
)

@Serializable
data class RobloxInventoryItem(
    val assetId: Long,
    val name: String,
    val assetType: RobloxAssetType
)

@Serializable
data class RobloxAssetType(
    val id: Int,
    val name: String
)