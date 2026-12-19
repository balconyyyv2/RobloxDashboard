package com.robloxdashboard.data.repository

import android.content.Context
import com.robloxdashboard.data.api.ApiModule
import com.robloxdashboard.data.api.RobloxApiEndpoints
import com.robloxdashboard.data.api.RobloxApiService
import com.robloxdashboard.data.local.AccountDao
import com.robloxdashboard.data.local.AppDatabase
import com.robloxdashboard.data.model.Account
import com.robloxdashboard.data.model.RobloxUser
import com.robloxdashboard.util.CryptoUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference

class AccountRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val accountDao = db.accountDao()

    // API Services (lazy initialized)
    private val usersApi by lazy { ApiModule.provideUsersApiService(context) }
    private val economyApi by lazy { ApiModule.provideEconomyApiService(context) }
    private val avatarApi by lazy { ApiModule.provideAvatarApiService(context) }
    private val friendsApi by lazy { ApiModule.provideFriendsApiService(context) }
    private val groupsApi by lazy { ApiModule.provideGroupsApiService(context) }

    // In-memory cache for reactive UI
    private val _accounts = MutableStateFlow<List<Account>>(emptyList())
    val accounts: kotlinx.coroutines.flow.StateFlow<List<Account>> = _accounts.asStateFlow()

    init {
        observeAccounts()
    }

    private fun observeAccounts() {
        accountDao.getAllAccounts()
            .distinctUntilChanged()
            .onEach { _accounts.value = it }
            .launchIn(kotlinx.coroutines.CoroutineScope(Dispatchers.IO))
    }

    // CRUD Operations
    suspend fun addAccount(username: String, password: String): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val encryptedPassword = CryptoUtil.encrypt(context, password)
            val account = Account(
                username = username,
                encryptedPassword = encryptedPassword,
                sortOrder = _accounts.value.size
            )
            val id = accountDao.insertAccount(account)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAccount(account: Account): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val count = accountDao.updateAccount(account)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccount(account: Account): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val count = accountDao.deleteAccount(account)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccountById(id: Long): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val count = accountDao.deleteAccountById(id)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reorderAccounts(accountIds: List<Long>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            accountIds.forEachIndexed { index, id ->
                accountDao.updateSortOrder(id, index)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Password handling
    fun getDecryptedPassword(account: Account): String = CryptoUtil.decrypt(context, account.encryptedPassword)

    suspend fun updatePassword(account: Account, newPassword: String): Result<Account> = withContext(Dispatchers.IO) {
        try {
            val encryptedPassword = CryptoUtil.encrypt(context, newPassword)
            val updated = account.copy(encryptedPassword = encryptedPassword)
            accountDao.updateAccount(updated)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Roblox API Integration
    suspend fun fetchAccountDetails(account: Account): Result<Account> = withContext(Dispatchers.IO) {
        try {
            val password = getDecryptedPassword(account)
            val cookie = ".ROBLOSECURITY=$password"

            // Get authenticated user to find userId
            val userResponse = usersApi.getAuthenticatedUser(cookie)
            if (!userResponse.isSuccessful || userResponse.body() == null) {
                return@withContext Result.failure(Exception("Failed to authenticate: ${userResponse.code()}"))
            }

            val user = userResponse.body()!!
            val userId = user.id

            // Fetch all details in parallel
            val currencyResponse = economyApi.getCurrency(cookie)
            val premiumResponse = economyApi.getPremiumStatus(cookie)
            val avatarResponse = avatarApi.getAvatar(userId)
            val friendsResponse = friendsApi.getFriendsCount(userId)
            val groupsResponse = groupsApi.getGroups(userId)

            val robux = currencyResponse.body()?.robux
            val isPremium = premiumResponse.body()?.isPremium ?: false
            val avatarUrl = avatarResponse.body()?.imageUrl
            val friendsCount = friendsResponse.body()?.count

            val updated = account.copy(
                userId = userId,
                displayName = user.displayName,
                avatarUrl = avatarUrl,
                robuxBalance = robux,
                isPremium = isPremium,
                lastLoginAt = kotlinx.datetime.LocalDateTime.now()
            )

            accountDao.updateAccount(updated)
            accountDao.updateLastLogin(account.id!!, updated.lastLoginAt.toString())

            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun refreshAllAccounts(): Result<Int> = withContext(Dispatchers.IO) {
        var successCount = 0
        val accounts = _accounts.value
        for (account in accounts) {
            fetchAccountDetails(account).onSuccess {
                successCount++
            }
        }
        Result.success(successCount)
    }

    // Quick login - returns cookie for WebView or deep link
    fun getLoginCookie(account: Account): String {
        return ".ROBLOSECURITY=${getDecryptedPassword(account)}"
    }
}