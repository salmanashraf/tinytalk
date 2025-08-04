package io.getstream.ai.chat.feature.messages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.jeziellago.compose.markdowntext.MarkdownText
import io.getstream.ai.chat.core.designsystem.theme.AIChatTheme
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.Message
import io.getstream.ai.chat.core.navigation.AppComposeNavigator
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

        Column(modifier = Modifier.fillMaxSize()) {
            MessagesAppBar(channel = channel, onBackClick = onBackClick)
            MessageList(messages = messages, state = state, generatedMessage = generatedMessage, isLoading = showAnyLoader)
            MessageInput(
                text = text,
                onTextChanged = onTextChanged,
                onSendMessage = {
                    messagesViewModel.sendUserMessage(text)
                    onTextChanged("") // clear text field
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
    }


    @Composable
    private fun MessagesAppBar(
        channel: Channel,
        onBackClick: () -> Unit,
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
        }
    }

    @Composable
    private fun ColumnScope.MessageList(
		messages: List<Message>,
		state: LazyListState,
		generatedMessage: String,
		isLoading: Boolean,
    ) {
        LazyColumn(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(vertical = 16.dp, horizontal = 12.dp),
        ) {
            items(items = messages, key = { it.id }) { message ->
                if (message.isBot) {
                    BotMessageItem(message = message)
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
							)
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
    private fun BotMessageItem(message: Message) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row {
                Image(
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(42.dp),
                    painter = painterResource(io.getstream.ai.chat.core.designsystem.R.drawable.ic_gemini),
                    contentDescription = null,
                )

                Spacer(modifier = Modifier.width(8.dp))

                MarkdownText(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = AIChatTheme.colors.primary,
                            shape = RoundedCornerShape(12.dp).copy(bottomStart = CornerSize(0.dp)),
                        )
                        .padding(12.dp),
                    markdown = message.message,
                    style = TextStyle(color = Color.White),
                )
            }
        }
    }

    @Composable
    private fun UserMessageItem(message: Message) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                modifier = Modifier
                    .background(
                        color = AIChatTheme.colors.tertiary,
                        shape = RoundedCornerShape(12.dp).copy(bottomEnd = CornerSize(0.dp)),
                    )
                    .padding(12.dp),
                text = message.message,
                color = Color.White,
            )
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



