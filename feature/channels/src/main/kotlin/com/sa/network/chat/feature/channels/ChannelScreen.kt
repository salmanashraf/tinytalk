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
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.sa.network.chat.core.designsystem.theme.AIChatTheme
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.navigation.AppComposeNavigator
import com.sa.network.chat.feature.channels.ChannelItem
import com.sa.network.chat.feature.channels.ChannelsViewModel
import com.sa.network.chat.core.designsystem.ads.AdBanner

@Composable
fun ChannelScreen(
	channelsViewModel: ChannelsViewModel = hiltViewModel(),
	navigateToMessages: (Int, Channel) -> Unit,
	navigator: AppComposeNavigator<String>
) {
    val channels by channelsViewModel.channels.collectAsState()
    val visibleChannels = remember(channels) { channels.filter { it.name.isNotBlank() } }
	val baseUrl = channelsViewModel.firebaseBaseUrl

    Box(modifier = Modifier.fillMaxSize()) {
		if (channels.isEmpty()) {
			// ✨ Empty state UI
			EmptyChannelsState(onStartChat = {
				navigator.navigate("persona_gallery") {
					launchSingleTop = true
				}
			})
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(visibleChannels.size) { index ->
                        ChannelItem(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            channel = visibleChannels[index],
                            baseurl = baseUrl,
                            onClick = { navigateToMessages(index, visibleChannels[index]) }
                        )
                    }
                }
                // Ad banner at bottom (hidden if subscribed)
                AdBanner(modifier = Modifier.fillMaxWidth())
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
			Text(
				text = "No chats yet",
				style = AIChatTheme.typography.titleLarge
			)
			Text(
				text = "Start a conversation by selecting a character!",
				style = AIChatTheme.typography.bodyMedium,
				modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
			)
			Button(onClick = onStartChat) {
				Text("Choose Persona")
			}
		}
	}
}
