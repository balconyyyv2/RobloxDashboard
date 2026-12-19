package com.robloxdashboard.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import com.robloxdashboard.data.model.Account
import com.robloxdashboard.util.CryptoUtil

object DeepLinkLauncher {
    private const val TAG = "DeepLinkLauncher"
    const val ROBLOX_PACKAGE = "com.roblox.client"
    const val ROBLOX_DEEP_LINK_SCHEME = "roblox"

    // Deep link patterns
    private const val DEEP_LINK_HOME = "roblox://home"
    private const val DEEP_LINK_PLACE = "roblox://placeId=%d"
    private const val DEEP_LINK_GAME = "roblox://gameId=%d"
    private const val DEEP_LINK_USER = "roblox://userId=%d"
    private const val DEEP_LINK_GROUP = "roblox://groupId=%d"
    private const val DEEP_LINK_CATALOG = "roblox://catalog"
    private const val DEEP_LINK_AVATAR = "roblox://avatar"
    private const val DEEP_LINK_FRIENDS = "roblox://friends"
    private const val DEEP_LINK_MESSAGES = "roblox://messages"
    private const val DEEP_LINK_SETTINGS = "roblox://settings"
    private const val DEEP_LINK_NAVIGATE = "roblox://navigate?placeId=%d"

    fun isRobloxInstalled(context: Context): Boolean {
        return try {
            context.packageManager.getPackageInfo(ROBLOX_PACKAGE, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    fun openRobloxHome(context: Context): Boolean {
        return openDeepLink(context, DEEP_LINK_HOME)
    }

    fun openRobloxPlace(context: Context, placeId: Long): Boolean {
        return openDeepLink(context, String.format(DEEP_LINK_PLACE, placeId))
    }

    fun openRobloxGame(context: Context, gameId: Long): Boolean {
        return openDeepLink(context, String.format(DEEP_LINK_GAME, gameId))
    }

    fun openRobloxUser(context: Context, userId: Long): Boolean {
        return openDeepLink(context, String.format(DEEP_LINK_USER, userId))
    }

    fun openRobloxGroup(context: Context, groupId: Long): Boolean {
        return openDeepLink(context, String.format(DEEP_LINK_GROUP, groupId))
    }

    fun openRobloxCatalog(context: Context): Boolean {
        return openDeepLink(context, DEEP_LINK_CATALOG)
    }

    fun openRobloxAvatar(context: Context): Boolean {
        return openDeepLink(context, DEEP_LINK_AVATAR)
    }

    fun openRobloxFriends(context: Context): Boolean {
        return openDeepLink(context, DEEP_LINK_FRIENDS)
    }

    fun openRobloxMessages(context: Context): Boolean {
        return openDeepLink(context, DEEP_LINK_MESSAGES)
    }

    fun openRobloxSettings(context: Context): Boolean {
        return openDeepLink(context, DEEP_LINK_SETTINGS)
    }

    fun openRobloxNavigate(context: Context, placeId: Long): Boolean {
        return openDeepLink(context, String.format(DEEP_LINK_NAVIGATE, placeId))
    }

    private fun openDeepLink(context: Context, deepLink: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLink))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to open deep link: $deepLink", e)
            fallbackToPackageLaunch(context)
        }
    }

    private fun fallbackToPackageLaunch(context: Context): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(ROBLOX_PACKAGE)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            intent?.let { context.startActivity(it) }
            intent != null
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Roblox package", e)
            false
        }
    }

    // For quick account switching - clears Roblox data and relaunches
    fun quickSwitchAccount(activity: Activity, account: Account, requestCode: Int = 1001): Boolean {
        // Note: This requires the user to manually log in after switching
        // Android doesn't allow clearing another app's data without root/device owner
        // Best we can do is launch Roblox and let user switch accounts
        return openRobloxHome(activity)
    }

    // Generate a login URL that can be used in a WebView for auto-login
    fun generateLoginUrl(context: Context, account: Account): String {
        val password = CryptoUtil.decrypt(context, account.encryptedPassword)
        // Roblox doesn't support direct cookie injection via URL
        // This would need a WebView with cookie injection
        return "https://www.roblox.com/login"
    }
}