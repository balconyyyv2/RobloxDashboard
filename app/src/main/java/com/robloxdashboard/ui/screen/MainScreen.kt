package com.robloxdashboard.ui.screen

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.robloxdashboard.R
import com.robloxdashboard.data.model.Account
import com.robloxdashboard.ui.component.AccountCard
import com.robloxdashboard.ui.component.AddAccountDialog
import com.robloxdashboard.ui.component.ConfirmDeleteDialog
import com.robloxdashboard.ui.component.EditAccountDialog
import com.robloxdashboard.ui.theme.RobloxDashboardTheme
import com.robloxdashboard.ui.theme.RobloxRed
import com.robloxdashboard.util.DeepLinkLauncher
import kotlinx.coroutines.launch

@Composable
fun MainScreen() {
    val viewModel: MainViewModel = viewModel()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // UI State
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<Account?>(null) }
    var showEditDialog by remember { mutableStateOf<Account?>(null) }
    var showRefreshIndicator by remember { mutableStateOf(false) }

    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val lastRefreshError by viewModel.lastRefreshError.collectAsStateWithLifecycle()

    // Show error snackbar
    LaunchedEffect(lastRefreshError) {
        if (lastRefreshError != null) {
            snackbarHostState.showSnackbar(
                message = "Refresh failed: $lastRefreshError",
                actionLabel = "Retry",
                duration = androidx.compose.material3.SnackbarDuration.Indefinite
            ) { viewModel.refreshAllAccounts() }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            android.drawable.ic_menu_account_list,
                            contentDescription = null,
                            tint = RobloxRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Roblox Dashboard",
                            style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refreshAllAccounts() }, enabled = !isLoading) {
                        Icon(
                            androidx.compose.material.icons.filled.Refresh,
                            contentDescription = "Refresh all accounts",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
                    titleContentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(android.drawable.ic_menu_add, contentDescription = null) },
                text = { Text("Add Account") },
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
        ) {
            if (accounts.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier.size(100.dp)
                    ) {
                        Icon(
                            android.drawable.ic_menu_account_list,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(100.dp)
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No accounts yet",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add your first Roblox account to get started",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = androidx.compose.ui.text.TextAlign.Center
                    )
                }
            } else {
                // Account list
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    contentPadding = paddingValues
                ) {
                    items(accounts) { account ->
                        AccountCard(
                            account = account,
                            onClick = { launchRoblox(account) },
                            onLongClick = { showEditDialog = account },
                            onMenuClick = { showAccountMenu(account) }
                        )
                    }
                }
            }

            // Loading overlay
            if (isLoading || showRefreshIndicator) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        androidx.compose.material3.CircularProgressIndicator(
                            color = RobloxRed,
                            modifier = Modifier.size(48.dp)
                        )
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (showRefreshIndicator) "Refreshing accounts..." else "Loading...",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddDialog) {
        AddAccountDialog(
            onDismiss = { showAddDialog = false },
            onAddAccount = { username, password ->
                viewModel.addAccount(username, password)
            }
        )
    }

    showDeleteDialog?.let { account ->
        ConfirmDeleteDialog(
            accountName = account.displayName ?: account.username,
            onDismiss = { showDeleteDialog = null },
            onConfirm = { viewModel.deleteAccount(account) }
        )
    }

    showEditDialog?.let { account ->
        EditAccountDialog(
            account = account,
            onDismiss = { showEditDialog = null },
            onSave = { displayName, tags ->
                viewModel.updateAccountDisplayName(account, displayName, tags)
            }
        )
    }

    // Helper functions
    fun launchRoblox(account: Account) {
        val context = LocalContext.current
        if (DeepLinkLauncher.isRobloxInstalled(context)) {
            DeepLinkLauncher.openRobloxHome(context)
        } else {
            // Open Play Store
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${DeepLinkLauncher.ROBLOX_PACKAGE}"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun showAccountMenu(account: Account) {
        // In a real app, you'd show a dropdown menu here
        // For now, just show edit dialog on long click
        showEditDialog = account
    }
}