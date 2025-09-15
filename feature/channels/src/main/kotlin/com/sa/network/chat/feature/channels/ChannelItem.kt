package com.sa.network.chat.feature.channels

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import kotlinx.coroutines.tasks.await
import com.echopersona.chat.core.designsystem.R
import com.sa.network.chat.core.designsystem.theme.AIChatTheme
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.network.BuildConfig
import com.sa.network.chat.feature.channels.utils.getRelativeTime

@Composable
fun ChannelItem(
    modifier: Modifier = Modifier,
    channel: Channel,
    baseurl: String,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (channel.avatarPath.isNullOrBlank() && channel.avatarPathLowRes.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )
        } else {
            // Prefer low-res, fallback to original
            val low = channel.avatarPathLowRes
            val orig = channel.avatarPath
            val path = low?.takeIf { it.isNotBlank() } ?: orig

            var imageUrl by remember(path) { mutableStateOf<String?>(null) }
            LaunchedEffect(path) {
                val p = path
                try {
                    imageUrl = when {
                        p.isNullOrBlank() -> null
                        // If we previously saved a non-token HTTP URL, re-resolve using the original non-http path if available
                        p.startsWith("http") && !p.contains("token=") -> {
                            val nonHttp = listOfNotNull(low, orig).firstOrNull { it?.startsWith("http") == false }
                            if (!nonHttp.isNullOrBlank()) {
                                Firebase.storage.reference.child(nonHttp).downloadUrl.await().toString()
                            } else p // fallback to given URL
                        }
                        p.startsWith("http") -> p
                        else -> Firebase.storage.reference.child(p).downloadUrl.await().toString()
                    }
                } catch (e: Exception) {
                    // Fallback to base URL + extension if provided
                    imageUrl = p?.let { baseurl + Uri.encode(it) + BuildConfig.IMAGE_EXTENSION }
                }
            }

//            AsyncImage(
//                model = imageUrl,
//                contentDescription = "Avatar",
//                placeholder = painterResource(R.drawable.placeholder),
//                error = painterResource(R.drawable.placeholder),
//                modifier = Modifier
//                    .size(48.dp)
//                    .clip(CircleShape)
//            )

            AsyncImage(
                model = imageUrl,
                contentDescription = "Avatar",
                modifier = Modifier
                    .clip(CircleShape)
                    .size(48.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.FillHeight,
                alignment = Alignment.Center,
                placeholder = painterResource(R.drawable.placeholder),
                error = painterResource(R.drawable.placeholder)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Text info
        Column(
            modifier = Modifier
                .weight(1f)
        ) {
            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleMedium,
                color = AIChatTheme.colors.textHighEmphasis
            )
            Text(
                text = channel.greeting.ifBlank { channel.description },
                style = MaterialTheme.typography.bodyMedium,
                color = AIChatTheme.colors.textMediumEmphasis,
                maxLines = 1
            )
        }

        // Last used time
        val relativeTime = remember(channel.lastUsedAt) {
            getRelativeTime(channel.lastUsedAt)
        }

        Text(
            text = relativeTime,
            style = MaterialTheme.typography.bodySmall,
            color = AIChatTheme.colors.textLowEmphasis
        )
    }
}
