package io.getstream.ai.chat.feature.channels

import androidx.compose.foundation.Image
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
import coil.compose.AsyncImage
import io.getstream.ai.chat.core.designsystem.theme.AIChatTheme
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.feature.channels.utils.getRelativeTime

@Composable
fun ChannelItem(
    modifier: Modifier = Modifier,
    channel: Channel,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (channel.avatarUrl.isNullOrBlank()) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = "Avatar",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )
        } else {
            AsyncImage(
                model = channel.avatarUrl,
                contentDescription = "Avatar",
                placeholder = painterResource(io.getstream.ai.chat.core.designsystem.R.drawable.placeholder),
                error = painterResource(io.getstream.ai.chat.core.designsystem.R.drawable.placeholder),
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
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

