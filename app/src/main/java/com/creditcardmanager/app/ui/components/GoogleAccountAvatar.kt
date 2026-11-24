package com.creditcardmanager.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import com.creditcardmanager.app.data.auth.GoogleUserProfile
import com.creditcardmanager.app.data.sync.SyncStatus
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Rose500
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun rememberAsyncImage(url: String?): ImageBitmap? {
    if (url.isNullOrBlank()) return null
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(url) {
        withContext(Dispatchers.IO) {
            try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.connectTimeout = 6000
                conn.readTimeout = 6000
                conn.doInput = true
                conn.connect()
                val input = conn.inputStream
                val decoded = BitmapFactory.decodeStream(input)
                input.close()
                conn.disconnect()
                if (decoded != null) {
                    bitmap = decoded.asImageBitmap()
                }
            } catch (_: Exception) {}
        }
    }
    return bitmap
}

/**
 * Modern circular User & Google Account avatar.
 * When backup is enabled and Google account is connected:
 * - Displays the actual Google account photo or styled initials
 * - Displays a small green backup-status indicator reflecting real backup status
 * Otherwise:
 * - Displays the user's default avatar with person icon
 */
@Composable
fun GoogleAccountAvatar(
    userProfile: GoogleUserProfile?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    showConnectedBadge: Boolean = true,
    syncStatus: SyncStatus = SyncStatus.IDLE,
    localUserName: String = ""
) {
    val isBackupEnabled = userProfile != null && userProfile.isCloudSyncEnabled

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (userProfile != null) {
            val photoBitmap = rememberAsyncImage(userProfile.photoUrl)
            val initial = remember(userProfile) {
                val name = userProfile.displayName.trim()
                val email = userProfile.email.trim()
                val char = if (name.isNotBlank()) name.first() else if (email.isNotBlank()) email.first() else 'G'
                char.uppercaseChar().toString()
            }

            if (photoBitmap != null) {
                Image(
                    bitmap = photoBitmap,
                    contentDescription = "Account: ${userProfile.displayName}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .border(
                            1.5.dp,
                            if (isBackupEnabled && syncStatus == SyncStatus.SYNCING) Amber500
                            else if (isBackupEnabled) Emerald500.copy(alpha = 0.8f)
                            else MaterialTheme.colorScheme.outlineVariant,
                            CircleShape
                        )
                )
            } else {
                // Elegant Google Initial Avatar
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (!isBackupEnabled) {
                                    listOf(ElectricBlue.copy(alpha = 0.7f), MaterialTheme.colorScheme.surfaceVariant)
                                } else if (syncStatus == SyncStatus.SYNCING) {
                                    listOf(ElectricBlue, Amber500)
                                } else {
                                    listOf(ElectricBlue, Emerald500)
                                }
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initial,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.44f).sp
                    )
                }
            }
        } else if (localUserName.isNotBlank()) {
            // Elegant Local Profile Initial Avatar (Offline Mode)
            val initial = remember(localUserName) {
                val trimmed = localUserName.trim()
                if (trimmed.isNotBlank()) trimmed.first().uppercaseChar().toString() else "U"
            }
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(ElectricBlue, Emerald500)
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.44f).sp
                )
            }
        } else {
            // Default User Avatar (Rule 3: Display 'K' for default 'Kapturer')
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(ElectricBlue, Emerald500)
                        )
                    )
                    .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "K",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.44f).sp
                )
            }
        }

        // Real Backup Status Indicator Badge
        if (showConnectedBadge && isBackupEnabled) {
            when (syncStatus) {
                SyncStatus.SYNCING -> {
                    Box(
                        modifier = Modifier
                            .size(size * 0.38f)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.background, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(size * 0.30f),
                            strokeWidth = 2.dp,
                            color = Amber500
                        )
                    }
                }
                SyncStatus.ERROR -> {
                    Box(
                        modifier = Modifier
                            .size(size * 0.32f)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(Rose500)
                            .border(1.dp, MaterialTheme.colorScheme.background, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Backup Error",
                            tint = Color.White,
                            modifier = Modifier.size(size * 0.20f)
                        )
                    }
                }
                else -> {
                    // Active Green Backup-Status Indicator
                    Box(
                        modifier = Modifier
                            .size(size * 0.30f)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(Emerald500)
                            .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape)
                    )
                }
            }
        }
    }
}
