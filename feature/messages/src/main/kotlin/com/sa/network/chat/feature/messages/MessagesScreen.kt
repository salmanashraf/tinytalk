package com.sa.network.chat.feature.messages

import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.echopersona.chat.feature.messages.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.storage.storage
import com.sa.chat.core.data.billing.SubscriptionManager
import com.sa.network.chat.core.designsystem.ads.InterstitialController
import com.sa.network.chat.core.designsystem.ads.RewardedController
import com.sa.network.chat.core.designsystem.theme.AIChatTheme
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.Message
import com.sa.network.chat.core.navigation.AppComposeNavigator
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlinx.serialization.json.Json
import java.net.URLEncoder

@Composable
fun MessageScreen(
	index: Int,
	channel: Channel,
	navigator: AppComposeNavigator<String>,
	onBackClick: () -> Unit,
	openSettingsSignal: Boolean = false,
	onConsumeOpenSettings: () -> Unit = {}
) {
	val messagesViewModel = hiltViewModel<MessagesViewModel, MessagesViewModel.Factory> { factory ->
		factory.create(index, channel)
	}

	val state = rememberLazyListState()
	val messages by messagesViewModel.messages.collectAsStateWithLifecycle()
    val latestResponse by messagesViewModel.latestResponse.collectAsStateWithLifecycle()
    val remainingToday by messagesViewModel.remainingToday.collectAsStateWithLifecycle()
	var generatedMessage by remember { mutableStateOf("") }
	val (text, onTextChanged) = remember { mutableStateOf("") }
	val showLoginPrompt by messagesViewModel.showLoginPrompt.collectAsState()
	val isLoading by messagesViewModel.isLoading.collectAsStateWithLifecycle()
	val isHistoryLoading by messagesViewModel.isHistoryLoading.collectAsStateWithLifecycle()
	val showAnyLoader = isLoading || isHistoryLoading
	val coroutineScope = rememberCoroutineScope()
	var fontSize by remember { mutableFloatStateOf(16f) }
	val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	var showSheet by remember { mutableStateOf(false) }

	val low = channel.avatarPathLowRes
	val orig = channel.avatarPath
	val preferred = low?.takeIf { it.isNotBlank() } ?: orig
	var imageUrl by remember(preferred) { mutableStateOf("") }

	// Load image URL
	LaunchedEffect(preferred) {
		imageUrl = try {
			when {
				preferred.isNullOrBlank() -> ""
				preferred.startsWith("http") && !preferred.contains("token=") -> {
					val nonHttp = listOfNotNull(low, orig).firstOrNull { it?.startsWith("http") == false }
					if (!nonHttp.isNullOrBlank()) {
						Firebase.storage.reference.child(nonHttp).downloadUrl.await().toString()
					} else preferred
				}
				preferred.startsWith("http") -> preferred
				else -> Firebase.storage.reference.child(preferred).downloadUrl.await().toString()
			}
		} catch (e: Exception) {
			messagesViewModel.firebaseBaseUrl + Uri.encode(preferred ?: "") + BuildConfig.IMAGE_EXTENSION
		}
	}

	// Interstitial ads preload
	val context = LocalContext.current
    val interstitial = remember { InterstitialController(context) }
    LaunchedEffect(Unit) { interstitial.preload() }
    val rewarded = remember { RewardedController(context) }
    LaunchedEffect(Unit) { rewarded.preload() }

	// Generated message updates
	LaunchedEffect(latestResponse) {
		latestResponse?.let {
			if (!generatedMessage.endsWith(it)) {
				generatedMessage += it
			}
		}
	}

	// Scroll to bottom on new messages
	LaunchedEffect(messages, generatedMessage) {
		if (messages.isNotEmpty()) {
			state.scrollToItem(messages.lastIndex)
		}
	}

	// Reset generated message if it matches last AI message
	LaunchedEffect(messages) {
		val latestAiMessage = messages.lastOrNull { it.isBot }
		if (
			latestAiMessage != null &&
			generatedMessage.isNotBlank() &&
			latestAiMessage.message.contains(generatedMessage.trim().take(20), ignoreCase = true)
		) {
			generatedMessage = ""
		}
	}

	val configuration = LocalConfiguration.current
	val isCompactHeight = configuration.screenHeightDp in 0..640

	// React to centralized app bar settings
	LaunchedEffect(openSettingsSignal) {
		if (openSettingsSignal) {
			showSheet = true
			onConsumeOpenSettings()
		}
	}

	// --- Insets
	val density = LocalDensity.current
	val imeVisible = WindowInsets.ime.getBottom(density) > 0

    // --- Root Layout ---
	Box(
		modifier = Modifier.fillMaxSize()
	) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.animateContentSize()
		) {
			if (isHistoryLoading) {
				LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
			}

			MessageList(
				messages = messages,
				state = state,
				generatedMessage = generatedMessage,
				isLoading = showAnyLoader,
				fontSize = fontSize.sp,
				imageUrl = imageUrl,
				onAvatarClick = {
					val encoded = URLEncoder.encode(
						Json.encodeToString(Channel.serializer(), channel),
						"UTF-8"
					)
					navigator.navigate("persona_detail/$encoded")
				},
				modifier = Modifier.weight(1f)
			)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                if (!imeVisible) {
                    com.sa.network.chat.core.designsystem.ads.AdBanner(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                var sendCount by remember { mutableStateOf(0) }
                MessageInput(
					text = text,
					onTextChanged = onTextChanged,
					onSendMessage = { message ->
						coroutineScope.launch {
							messagesViewModel.sendUserMessage(message)
							sendCount += 1
                            (context as? android.app.Activity)?.let { act ->
                                // Show more frequently than before (was 25)
                                interstitial.maybeShow(act, frequency = 5)
                            }
                            kotlin.runCatching {
                                val isSubscribed = SubscriptionManager.isSubscribedNow(context)
                                val userStatus = if (isSubscribed) "premium" else "free"
                                val hashRegex = Regex("#(\\w+)")
                                val tags = hashRegex.findAll(message).map { it.groupValues[1].lowercase() }.toList()
                                Firebase.analytics.logEvent("send_message") {
                                    param("channel_id", channel.id)
                                    param("channel_name", channel.name)
                                    param("category", channel.category)
                                    param("image_url", channel.avatarPathLowRes.toString())
                                    param("user_status", userStatus)
                                    remainingToday?.let { param("remaining_before", it.toLong()) }
                                    if (tags.isNotEmpty()) param("tags", tags.joinToString(",").take(100))
                                }
                            }
						}
						onTextChanged("")
					},
					dense = isCompactHeight,
					modifier = Modifier
						.fillMaxWidth()
						// Keep input above keyboard without duplicating nav bar padding
						.imePadding()
				)
			}
		}
	}

    // Dialogs / sheets
    if (showLoginPrompt) {
		AlertDialog(
			onDismissRequest = { messagesViewModel.dismissLoginPrompt() },
			title = { Text("Chat Limit Reached") },
			text = { Text("Sign in or upgrade to Premium to remove limits and ads.") },
			confirmButton = {
				TextButton(onClick = {
					messagesViewModel.dismissLoginPrompt()
					navigator.navigate("login")
				}) { Text("Sign In") }
			},
			dismissButton = {
				Row {
					TextButton(onClick = { messagesViewModel.dismissLoginPrompt() }) {
						Text("Cancel")
    }

    val showDailyLimit by messagesViewModel.showDailyLimitPrompt.collectAsState()
    if (showDailyLimit) {
        AlertDialog(
            onDismissRequest = { messagesViewModel.dismissDailyLimitPrompt() },
            title = { Text("Daily Limit Reached") },
            text = { Text("You’ve reached today’s chat limit. Watch an ad to get 5 more messages, or upgrade for unlimited chatting.") },
            confirmButton = {
                TextButton(onClick = {
                    (context as? android.app.Activity)?.let { act ->
                        rewarded.show(activity = act, onReward = {
                            messagesViewModel.grantDailyBonus(5)
                        }, onDismiss = {})
                    } ?: messagesViewModel.dismissDailyLimitPrompt()
                }) { Text("Watch Ad (+5)") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { messagesViewModel.dismissDailyLimitPrompt() }) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = {
                        messagesViewModel.dismissDailyLimitPrompt()
                        navigator.navigate("settings")
                    }) { Text("Go Premium") }
                }
            }
        )
    }
					Spacer(modifier = Modifier.width(8.dp))
					TextButton(onClick = {
						messagesViewModel.dismissLoginPrompt()
						navigator.navigate("settings")
					}) { Text("Go Premium") }
				}
			}
		)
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
private fun MessageList(
	messages: List<Message>,
	state: LazyListState,
	generatedMessage: String,
	isLoading: Boolean,
	fontSize: TextUnit,
	imageUrl: String,
	onAvatarClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	LazyColumn(
		state = state,
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = 12.dp),
		contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
	) {
		items(messages, key = { msg ->
			msg.id.ifBlank { "${msg.sender}-${msg.createdAt}" }
		}) { message ->
			if (message.isBot) {
				BotMessageItem(message = message, fontSize = fontSize, imageUrl = imageUrl, onAvatarClick = onAvatarClick)
			} else {
				UserMessageItem(message = message, fontSize = fontSize)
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
						fontSize = fontSize,
						imageUrl = imageUrl,
						onAvatarClick = onAvatarClick
					)
					Spacer(modifier = Modifier.height(8.dp))
					CircularProgressIndicator(
						modifier = Modifier.size(34.dp).align(Alignment.CenterHorizontally)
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
	dense: Boolean = false,
	modifier: Modifier = Modifier,
) {
	val canSend = text.isNotBlank()
	val colors = AIChatTheme.colors
	val bubblePaddingV = if (dense) 8.dp else 12.dp
	val outerPadding = if (dense) 8.dp else 12.dp
	val sendSize = if (dense) 32.dp else 36.dp
	val font = if (dense) 13.sp else 14.sp

	Row(
		modifier = modifier
			.fillMaxWidth()
			.background(MaterialTheme.colorScheme.surface)
			.padding(outerPadding),
		verticalAlignment = Alignment.CenterVertically
	) {
		Box(
			modifier = Modifier
				.weight(1f)
				.clip(RoundedCornerShape(24.dp))
				.background(colors.black10)
				.padding(horizontal = 16.dp, vertical = bubblePaddingV)
		) {
			BasicTextField(
				value = text,
				onValueChange = onTextChanged,
				textStyle = TextStyle(
					color = colors.textHighEmphasis,
					fontSize = font
				),
				modifier = Modifier.fillMaxWidth(),
				maxLines = 3,
				keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
				keyboardActions = KeyboardActions(onSend = {
					if (canSend) onSendMessage(text)
				}),
				cursorBrush = SolidColor(colors.cursorColor),
				decorationBox = { innerTextField ->
					if (text.isBlank()) {
						Text(
							text = "Ask me anything...",
							color = colors.textPlaceholder,
							fontSize = font
						)
					}
					innerTextField()
				}
			)
		}

		Spacer(modifier = Modifier.width(8.dp))

		Icon(
			imageVector = Icons.AutoMirrored.Filled.Send,
			contentDescription = "Send",
			tint = if (canSend) colors.cursorColor else colors.black20,
			modifier = Modifier
				.size(sendSize)
				.clickable(enabled = canSend) { onSendMessage(text) }
				.padding(4.dp)
		)
	}
}
