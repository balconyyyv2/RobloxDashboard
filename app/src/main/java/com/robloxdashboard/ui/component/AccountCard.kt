package com.robloxdashboard.ui.component

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.robloxdashboard.R
import com.robloxdashboard.data.model.Account
import com.robloxdashboard.ui.theme.RobloxRed
import kotlinx.datetime.format.DateTimeFormatter
import androidx.compose.ui.platform.LocalContext

@Composable
fun AccountCard(
    account: Account,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    showMenu: Boolean = true
) {
    val displayName = account.displayName ?: account.username
    val username = account.username
    val robux = account.robuxBalance ?: 0L
    val isPremium = account.isPremium
    val avatarUrl = account.avatarUrl

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick)
            .combinedClickable(
                onLongClick = onLongClick,
                onClick = onClick
            ),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
            contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar
            Box(
                modifier = Modifier.size(56.dp),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl != null && avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(avatarUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Avatar for $displayName",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    // Placeholder avatar
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RobloxRed.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            android.drawable.ic_menu_account_list,
                            contentDescription = null,
                            tint = RobloxRed
                        )
                    }
                }

                // Premium badge overlay
                if (isPremium) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                    ) {
                        Icon(
                            android.drawable.ic_star,
                            contentDescription = "Premium",
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Account info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayName,
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
                    )
                    if (displayName != username) {
                        Text(
                            text = "@$username",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Robux
                    Row(
                        modifier = Modifier
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            android.drawable.ic_menu_gallery,
                            contentDescription = null,
                            tint = Color(0xFF00A2E8),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formatRobux(robux),
                            style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                            color = Color(0xFF00A2E8),
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                        )
                    }

                    // Premium indicator
                    if (isPremium) {
                        Row(
                            modifier = Modifier.padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                android.drawable.ic_star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Premium",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFD700),
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Menu button
            if (showMenu && onMenuClick != null) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        android.drawable.ic_menu_more,
                        contentDescription = "More options",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: androidx.compose.ui.res.PainterResource = androidx.compose.ui.res.painterResource(id = android.drawable.ic_menu_add),
    title: String,
    subtitle: String,
    onActionClick: () -> Unit,
    actionLabel: String
) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.size(80.dp)
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(80.dp)
            )
        }
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = subtitle,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = androidx.compose.ui.text.TextAlign.Center
        )
        androidx.compose.material3.Button(
            onClick = onActionClick,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(text = actionLabel)
        }
    }
}

fun formatRobux(robux: Long): String {
    return when {
        robux >= 1_000_000 -> String.format("%.1fM", robux / 1_000_000.0)
        robux >= 1_000 -> String.format("%.1fK", robux / 1_000.0)
        else -> robux.toString()
    }
}