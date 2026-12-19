package com.robloxdashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.robloxdashboard.ui.screen.MainScreen
import com.robloxdashboard.ui.screen.MainViewModel
import com.robloxdashboard.ui.theme.RobloxDashboardTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel((application as RobloxDashboardApplication).getAccountRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RobloxDashboardTheme {
                MainScreen()
            }
        }
    }
}