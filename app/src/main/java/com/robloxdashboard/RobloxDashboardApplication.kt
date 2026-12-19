package com.robloxdashboard

import android.app.Application
import com.robloxdashboard.data.local.AppDatabase
import com.robloxdashboard.data.repository.AccountRepository

class RobloxDashboardApplication : Application() {

    companion object {
        @Suppress("UNUSED_PARAMETER")
        lateinit var instance: RobloxDashboardApplication
            private set
    }

    private var accountRepository: AccountRepository? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Initialize database
        AppDatabase.getDatabase(this)
    }

    fun getAccountRepository(): AccountRepository {
        return accountRepository ?: AccountRepository(this).also { accountRepository = it }
    }
}