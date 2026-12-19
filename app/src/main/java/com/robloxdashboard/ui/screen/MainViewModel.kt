package com.robloxdashboard.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.robloxdashboard.data.repository.AccountRepository
import com.robloxdashboard.data.model.Account
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: AccountRepository
) : ViewModel() {

    private val _accounts = MutableStateFlow<List<Account>>(emptyList())
    val accounts = _accounts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _lastRefreshError = MutableStateFlow<String?>(null)
    val lastRefreshError = _lastRefreshError.asStateFlow()

    init {
        observeAccounts()
    }

    private fun observeAccounts() {
        viewModelScope.launch {
            repository.accounts
                .onEach { _accounts.value = it }
                .collect()
        }
    }

    fun addAccount(username: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _lastRefreshError.value = null

            repository.addAccount(username, password)
                .onSuccess { _ ->
                    // Fetch details for the new account
                    _accounts.value.lastOrNull()?.let { account ->
                        fetchAccountDetails(account)
                    }
                }
                .onFailure { e ->
                    _lastRefreshError.value = e.message ?: "Failed to add account"
                }
                .also { _isLoading.value = false }
        }
    }

    fun deleteAccount(account: Account) {
        viewModelScope.launch {
            repository.deleteAccount(account)
                .onFailure { e ->
                    _lastRefreshError.value = e.message ?: "Failed to delete account"
                }
        }
    }

    fun updateAccountDisplayName(account: Account, displayName: String?, tags: List<String>) {
        viewModelScope.launch {
            val updated = account.copy(displayName = displayName, tags = tags)
            repository.updateAccount(updated)
                .onFailure { e ->
                    _lastRefreshError.value = e.message ?: "Failed to update account"
                }
        }
    }

    fun fetchAccountDetails(account: Account) {
        viewModelScope.launch {
            repository.fetchAccountDetails(account)
                .onSuccess { updated ->
                    // Update the account in the list
                    _accounts.value = _accounts.value.map { if (it.id == updated.id) updated else it }
                }
                .onFailure { }
        }
    }

    fun refreshAllAccounts() {
        viewModelScope.launch {
            _isLoading.value = true
            _lastRefreshError.value = null

            repository.refreshAllAccounts()
                .onSuccess { count ->
                    _lastRefreshError.value = if (count == 0) "No accounts updated" else null
                }
                .onFailure { e ->
                    _lastRefreshError.value = e.message ?: "Failed to refresh accounts"
                }
                .also { _isLoading.value = false }
        }
    }
}