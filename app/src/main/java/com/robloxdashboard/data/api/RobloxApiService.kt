package com.robloxdashboard.data.api

import com.robloxdashboard.data.model.RobloxUser
import com.robloxdashboard.data.model.RobloxCurrency
import com.robloxdashboard.data.model.RobloxPremium
import com.robloxdashboard.data.model.RobloxAvatar
import com.robloxdashboard.data.model.RobloxFriends
import com.robloxdashboard.data.model.RobloxGroups
import com.robloxdashboard.data.model.RobloxInventory
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query

interface RobloxApiService {

    // User info
    @GET("v1/users/{userId}")
    suspend fun getUser(@Path("userId") userId: Long): Response<RobloxUser>

    @GET("v1/users/authenticated")
    suspend fun getAuthenticatedUser(@Header("Cookie") cookie: String): Response<RobloxUser>

    // Currency (Robux)
    @GET("v1/user/currency")
    suspend fun getCurrency(@Header("Cookie") cookie: String): Response<RobloxCurrency>

    // Premium status
    @GET("v1/user/premium")
    suspend fun getPremiumStatus(@Header("Cookie") cookie: String): Response<RobloxPremium>

    // Avatar
    @GET("v1/users/{userId}/avatar")
    suspend fun getAvatar(@Path("userId") userId: Long): Response<RobloxAvatar>

    // Friends count
    @GET("v1/users/{userId}/friends/count")
    suspend fun getFriendsCount(@Path("userId") userId: Long): Response<RobloxFriends>

    // Groups
    @GET("v1/users/{userId}/groups")
    suspend fun getGroups(@Path("userId") userId: Long): Response<RobloxGroups>

    // Inventory
    @GET("v2/users/{userId}/inventory/{assetType}")
    suspend fun getInventory(
        @Path("userId") userId: Long,
        @Path("assetType") assetType: Int,
        @Query("limit") limit: Int = 100,
        @Query("sortOrder") sortOrder: String = "Desc"
    ): Response<RobloxInventory>

    // Asset info
    @GET("v1/assets/{assetId}")
    suspend fun getAssetInfo(@Path("assetId") assetId: Long): Response<Any>

    // Authentication - get user ID from cookie
    @GET("mobileapi/userinfo")
    suspend fun getUserInfo(@Header("Cookie") cookie: String): Response<Any>

    // Get CSRF token for login
    @GET("login")
    suspend fun getLoginPage(): Response<Any>
}

object RobloxApiEndpoints {
    const val BASE_URL = "https://apis.roblox.com/"
    const val USERS_URL = "https://users.roblox.com/"
    const val ECONOMY_URL = "https://economy.roblox.com/"
    const val AVATAR_URL = "https://avatar.roblox.com/"
    const val FRIENDS_URL = "https://friends.roblox.com/"
    const val GROUPS_URL = "https://groups.roblox.com/"
    const val INVENTORY_URL = "https://inventory.roblox.com/"
    const val AUTH_URL = "https://auth.roblox.com/"
}