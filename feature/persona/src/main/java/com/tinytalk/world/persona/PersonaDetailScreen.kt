package com.tinytalk.world.persona

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.ui.res.painterResource
import com.tinytalk.world.persona.BuildConfig
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.navigation.AppComposeNavigator
import kotlinx.serialization.json.Json
import java.net.URLEncoder

@Composable
fun PersonaDetailScreen(
    baseUrl: String,
    channel: Channel,
    navigator: AppComposeNavigator<String>,
) {
    val context = LocalContext.current
    val imageUrl = remember(channel.avatarPathLowRes, channel.avatarPath, baseUrl) {
        val preferred = channel.avatarPathLowRes?.takeIf { it.isNotBlank() } ?: channel.avatarPath
        if (preferred?.startsWith("http") == true) {
            preferred
        } else {
            val path = Uri.encode(preferred ?: "")
            baseUrl + path + BuildConfig.IMAGE_EXTENSION
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = channel.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(com.tinytalk.world.core.designsystem.R.drawable.placeholder),
                error = painterResource(com.tinytalk.world.core.designsystem.R.drawable.placeholder)
            )

            // Subtle bottom shadow over image for separation
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.25f)
                            )
                        )
                    )
            )
        }

        // Divider between image and actions
        Divider()

        // Buttons below image
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    val encoded = URLEncoder.encode(Json.encodeToString(Channel.serializer(), channel), "UTF-8")
                    navigator.navigate("messages/0/$encoded")
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat")
                Spacer(Modifier.size(6.dp))
                Text("Chat")
            }
//            OutlinedButton(
//                onClick = {
//                    val shareText = buildString {
//                        appendLine("${channel.name} — ${channel.category}")
//                        if (channel.description.isNotBlank()) appendLine(channel.description)
//                        imageUrl?.let { appendLine(it) }
//                    }
//                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
//                        type = "text/plain"
//                        putExtra(Intent.EXTRA_TEXT, shareText)
//                    }
//                    context.startActivity(Intent.createChooser(sendIntent, "Share persona"))
//                },
//                shape = RoundedCornerShape(10.dp),
//                modifier = Modifier.height(48.dp)
//            ) {
//                Icon(Icons.Filled.Share, contentDescription = "Share")
//                Spacer(Modifier.size(6.dp))
//                Text("Share")
//            }
        }

        // Category chip centered below buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 0.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            AssistChip(onClick = {}, label = { Text(channel.category) })
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = channel.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (channel.category == "Mine") {
                    OutlinedButton(onClick = { navigator.navigate("edit_persona/${channel.id}") }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit")
                        Spacer(Modifier.size(6.dp))
                        Text("Edit")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            if (channel.greeting.isNotBlank()) {
                Text(
                    text = channel.greeting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
            }
            Text(
                text = "Category: ${channel.category}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))
            if (channel.description.isNotBlank()) {
                Section(title = "About this persona", text = channel.description)
            }
        }
    }
}

@Composable
private fun Section(title: String, text: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    Text(text, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(10.dp))
}
