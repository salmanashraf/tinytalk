package com.sa.network.chat.feature.messages

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sa.network.chat.core.designsystem.theme.AIChatTheme
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.Message
import com.sa.network.chat.core.navigation.AppComposeNavigator
import com.echopersona.chat.feature.messages.BuildConfig
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun MessageScreen(
	index: Int,
	channel: Channel,
	navigator: AppComposeNavigator<String>,
	onBackClick: () -> Unit
) {
	val messagesViewModel = hiltViewModel<MessagesViewModel, MessagesViewModel.Factory> { factory ->
		factory.create(index, channel)
	}

	val state = rememberLazyListState()
	val messages by messagesViewModel.messages.collectAsStateWithLifecycle()
	val latestResponse by messagesViewModel.latestResponse.collectAsStateWithLifecycle()
	var generatedMessage by remember { mutableStateOf("") }
	val (text, onTextChanged) = remember { mutableStateOf("") }
	val showLoginPrompt by messagesViewModel.showLoginPrompt.collectAsState()
	val isLoading by messagesViewModel.isLoading.collectAsStateWithLifecycle()
	val isHistoryLoading by messagesViewModel.isHistoryLoading.collectAsStateWithLifecycle()
	val showAnyLoader = isLoading || isHistoryLoading
	var showLoginDialog by remember { mutableStateOf(false) }
	val coroutineScope = rememberCoroutineScope()
	var fontSize by remember { mutableFloatStateOf(16f) }
	val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	var showSheet by remember { mutableStateOf(false) }
	val imageUrl = messagesViewModel.firebaseBaseUrl+Uri.encode(channel.avatarPathLowRes)+ BuildConfig.IMAGE_EXTENSION

	LaunchedEffect(latestResponse) {
		latestResponse?.let {
			if (!generatedMessage.endsWith(it)) {
				generatedMessage += it
			}
		}
	}

	LaunchedEffect(messages, generatedMessage) {
		if (messages.isNotEmpty()) {
			state.scrollToItem(messages.lastIndex)
		}
	}

	LaunchedEffect(messages) {
		println("🧠 Firebase messages: ${messages.lastOrNull { it.isBot }?.message}")
		println("🧪 Streaming preview: $generatedMessage")
		val latestAiMessage = messages.lastOrNull { it.isBot }
		if (
			latestAiMessage != null &&
			generatedMessage.isNotBlank() &&
			latestAiMessage.message.contains(generatedMessage.trim().take(20), ignoreCase = true)
		) {
			generatedMessage = ""
		}
	}

	Column(modifier = Modifier.fillMaxSize()
		.consumeWindowInsets(WindowInsets.safeDrawing)) {
		MessagesAppBar(
			channel = channel,
			onBackClick = { onBackClick() },
			actions = {
				IconButton(onClick = { showSheet = true }) {
					Icon(Icons.Default.Settings, contentDescription = "Settings")
				}
			}
		)
		MessageList(
			messages = messages,
			state = state,
			generatedMessage = generatedMessage,
			isLoading = showAnyLoader,
			fontSize = fontSize.sp,
			imageUrl = imageUrl
		)
		MessageInput(
			text = text,
			onTextChanged = onTextChanged,
			onSendMessage = { message ->
				coroutineScope.launch {
					messagesViewModel.sendUserMessage(message)
				}
				onTextChanged("")
			},
		)

		if (showLoginPrompt) {
			AlertDialog(
				onDismissRequest = { messagesViewModel.dismissLoginPrompt() },
				title = { Text("Chat Limit Reached") },
				text = { Text("Sign in to continue chatting and unlock unlimited conversations.") },
				confirmButton = {
					TextButton(onClick = {
						messagesViewModel.dismissLoginPrompt()
						navigator.navigate("login")
					}) {
						Text("Sign In")
					}
				},
				dismissButton = {
					TextButton(onClick = {
						messagesViewModel.dismissLoginPrompt()
					}) {
						Text("Cancel")
					}
				}
			)
		}


	}


	if (showSheet) {
		ModalBottomSheet(
			onDismissRequest = { showSheet = false },
			sheetState = sheetState
		) {
			Column(modifier = Modifier.padding(16.dp)) {
				Text(
					text = "Adjust Font Size",
					style = MaterialTheme.typography.titleMedium,
					modifier = Modifier.padding(bottom = 12.dp)
				)

				Slider(
					value = fontSize,
					onValueChange = { fontSize = it },
					valueRange = 12f..24f,
					steps = 6,
					modifier = Modifier.fillMaxWidth()
				)

				Text(
					text = "Current: ${fontSize.toInt()}sp",
					style = MaterialTheme.typography.bodySmall,
					modifier = Modifier.align(Alignment.CenterHorizontally)
				)

				Spacer(modifier = Modifier.height(8.dp))
			}
		}
	}

}


@Composable
private fun MessagesAppBar(
	channel: Channel,
	onBackClick: () -> Unit,
	actions: @Composable RowScope.() -> Unit = {}
) {
	Box(
		modifier = Modifier
            .background(AIChatTheme.colors.background)
            .fillMaxWidth()
            .padding(8.dp),
	) {
		Icon(
			modifier = Modifier
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .size(30.dp)
                .clickable { onBackClick.invoke() },
			tint = AIChatTheme.colors.textPlaceholder,
			imageVector = Icons.AutoMirrored.Default.ArrowBack,
			contentDescription = null,
		)

		Text(
			modifier = Modifier.align(Alignment.Center),
			text = channel.name,
			fontWeight = FontWeight.Bold,
			color = AIChatTheme.colors.textHighEmphasis,
			fontSize = 17.sp,
		)

		Row(
			modifier = Modifier.align(Alignment.CenterEnd)
		) {
			actions()
		}
	}

}

@Composable
private fun ColumnScope.MessageList(
	messages: List<Message>,
	state: LazyListState,
	generatedMessage: String,
	isLoading: Boolean,
	fontSize: TextUnit,
	imageUrl: String
) {
	LazyColumn(
		state = state,
		modifier = Modifier
            .fillMaxSize()
            .weight(1f)
            .padding(vertical = 16.dp, horizontal = 12.dp),
	) {
		items(messages, key = { msg ->
			msg.id.ifBlank { "${msg.sender}-${msg.createdAt}" }
		}) { message ->
			if (message.isBot) {
				BotMessageItem(message = message, imageUrl = imageUrl)
			} else {
				UserMessageItem(message = message)
			}
		}

		if (isLoading && generatedMessage.isNotBlank()) {
			item {
				Column(horizontalAlignment = Alignment.CenterHorizontally) {
					BotMessageItem(
						message = Message(
							id = UUID.randomUUID().toString(),
							message = generatedMessage,
							sender = "AI"
						),
						imageUrl = imageUrl
					)
					Spacer(modifier = Modifier.height(8.dp))
					CircularProgressIndicator(
						modifier = Modifier
                            .size(34.dp)
                            .align(Alignment.CenterHorizontally)
					)
				}
			}
		}


	}
}


@Composable
private fun MessageInput(
	text: String,
	onTextChanged: (String) -> Unit,
	onSendMessage: (String) -> Unit,
) {
	val canSend = text.isNotBlank()
	val colors = AIChatTheme.colors

	Row(
		modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		// Rounded bubble input
		Box(
			modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(colors.black10)
                .padding(horizontal = 16.dp, vertical = 12.dp)
		) {
			BasicTextField(
				value = text,
				onValueChange = onTextChanged,
				textStyle = TextStyle(
					color = colors.textHighEmphasis,
					fontSize = 14.sp
				),
				modifier = Modifier.fillMaxWidth(),
				maxLines = 3,
				keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
				keyboardActions = KeyboardActions(onSend = {
					if (canSend) {
						onSendMessage(text)
						onTextChanged("")
					}
				}),
				cursorBrush = SolidColor(colors.cursorColor), // ✅ This fixes the black cursor issue
				decorationBox = { innerTextField ->
					if (text.isBlank()) {
						Text(
							text = "Ask me anything...",
							color = colors.textPlaceholder,
							fontSize = 14.sp
						)
					}
					innerTextField()
				}
			)

		}

		Spacer(modifier = Modifier.width(8.dp))

		// Send button (outside bubble)
		Icon(
			imageVector = Icons.AutoMirrored.Filled.Send,
			contentDescription = "Send",
			tint = if (canSend) colors.cursorColor else colors.black20,
			modifier = Modifier
                .size(36.dp)
                .clickable(enabled = canSend) {
                    onSendMessage(text)
                    onTextChanged("")
                }
                .padding(4.dp)
		)
	}
}



