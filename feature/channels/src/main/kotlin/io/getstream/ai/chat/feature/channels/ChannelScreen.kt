package com.echopersona.channels

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.getstream.ai.chat.core.designsystem.theme.AIChatTheme
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.navigation.AppComposeNavigator
import io.getstream.ai.chat.feature.channels.ChannelItem
import io.getstream.ai.chat.feature.channels.ChannelsViewModel

@Composable
fun ChannelScreen(
	channelsViewModel: ChannelsViewModel = hiltViewModel(),
	navigateToMessages: (Int, Channel) -> Unit,
	navigator: AppComposeNavigator<String>
) {
	val channels by channelsViewModel.channels.collectAsState()

	Box(modifier = Modifier.fillMaxSize()) {
		if (channels.isEmpty()) {
			// ✨ Empty state UI
			EmptyChannelsState(onStartChat = {
				navigator.navigate("persona_gallery") {
					launchSingleTop = true
				}
			})
		} else {
			LazyColumn(modifier = Modifier.fillMaxSize()) {
				items(channels.size) { index ->
					ChannelItem(
						modifier = Modifier
							.fillMaxWidth()
							.padding(horizontal = 16.dp, vertical = 8.dp),
						channel = channels[index],
						onClick = { navigateToMessages(index, channels[index]) }
					)
				}
			}
		}

	}
}


@Composable
private fun BoxScope.ChannelFloatingButton(
	navigator: AppComposeNavigator<String>
) {
	FloatingActionButton(
		onClick = {
			// ✅ Navigate to persona creation screen
			navigator.navigate("persona_gallery") {
				launchSingleTop = true
			}

		},
		modifier = Modifier
			.align(Alignment.BottomEnd)
			.padding(bottom = 32.dp, end = 16.dp)
	) {
		Icon(
			imageVector = Icons.Default.Add,
			tint = AIChatTheme.colors.primary,
			contentDescription = "Create Persona"
		)
	}
}

@Composable
private fun EmptyChannelsState(
	onStartChat: () -> Unit
) {
	Box(
		modifier = Modifier.fillMaxSize(),
		contentAlignment = Alignment.Center
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			androidx.compose.material3.Text(
				text = "No chats yet",
				style = AIChatTheme.typography.titleLarge
			)
			androidx.compose.material3.Text(
				text = "Start a conversation by selecting a character!",
				style = AIChatTheme.typography.bodyMedium,
				modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
			)
			androidx.compose.material3.Button(onClick = onStartChat) {
				androidx.compose.material3.Text("Choose Persona")
			}
		}
	}
}

