package com.tinytalk.world.persona.design

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import com.tinytalk.world.persona.BuildConfig
import com.sa.network.chat.core.model.Channel

@Composable
fun ExpandableText(
	text: String,
	maxLines: Int = 2
) {
	var expanded by remember { mutableStateOf(false) }

	Column {
		Text(
			text = text,
			style = MaterialTheme.typography.bodySmall,
			maxLines = if (expanded) Int.MAX_VALUE else maxLines,
			overflow = if (expanded) TextOverflow.Visible else TextOverflow.Ellipsis
		)
		if (text.length > 80) { // Only show toggle if text is long
			TextButton(
				onClick = { expanded = !expanded },
				contentPadding = PaddingValues(0.dp),
				modifier = androidx.compose.ui.Modifier.align(Alignment.End) // right aligned like card actions
			) {
				Text(
					if (expanded) "Less" else "More",
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.primary
				)
			}
		}
	}
}

@Composable
fun PersonaCard(
    baseUrl: String,
    channel: Channel,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .padding(4.dp)
            .fillMaxWidth()
            .height(240.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = { onLongClick?.invoke() }
            ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
		Column {
			val url = if (channel.avatarPathLowRes?.startsWith("http") == true) {
				channel.avatarPathLowRes
			} else {
				// Build from base URL
				val path = Uri.encode(channel.avatarPathLowRes ?: "")
				baseUrl + path + BuildConfig.IMAGE_EXTENSION
			}


			Box {
				AsyncImage(
					model = url,
					contentDescription = channel.name,
					contentScale = ContentScale.Crop,
					modifier = Modifier
						.height(140.dp)
						.fillMaxWidth()
						.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
					placeholder = painterResource(com.tinytalk.world.core.designsystem.R.drawable.placeholder),
					error = painterResource(com.tinytalk.world.core.designsystem.R.drawable.placeholder)
				)
				if (channel.category == "Mine") {
					Box(
						modifier = Modifier
							.align(Alignment.BottomEnd)
							.padding(8.dp)
							.clip(RoundedCornerShape(12.dp))
							.background(MaterialTheme.colorScheme.secondaryContainer)
							.clickable(enabled = onEditClick != null) { onEditClick?.invoke() }
					) {
						Icon(
							imageVector = Icons.Filled.Edit,
							contentDescription = "Edit",
							tint = MaterialTheme.colorScheme.onSecondaryContainer,
							modifier = Modifier.padding(6.dp).size(16.dp)
						)
					}
				}
			}

			Column(modifier = Modifier.padding(12.dp)) {
				Text(
					text = channel.name,
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.Bold
				)
				ExpandableText(text = channel.description)
			}
		}
	}
}
