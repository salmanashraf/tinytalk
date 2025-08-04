package io.getstream.ai.chat.feature.messages

import android.R.attr.text
import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FirebaseAIException
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseAuth
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.getstream.ai.chat.core.data.firebase.RemoteConfigManager
import io.getstream.ai.chat.core.data.local.ChatLimitManager
import io.getstream.ai.chat.core.data.repository.ChannelsRepository
import io.getstream.ai.chat.core.data.repository.MessagesRepository
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.Message
import io.getstream.ai.chat.feature.messages.PersonaPromptBuilder.buildPrompt
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonNull.content
import java.util.UUID

@dagger.hilt.android.lifecycle.HiltViewModel(assistedFactory = MessagesViewModel.Factory::class)
class MessagesViewModel @AssistedInject constructor(
	application: Application,
	private val messagesRepository: MessagesRepository,
	private val channelsRepository: ChannelsRepository,
	private val remoteConfigManager: RemoteConfigManager,
	@Assisted private val index: Int,
	@Assisted private val channel: Channel
) : AndroidViewModel(application) {

	private val appContext = application.applicationContext

	private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
		.generativeModel(
			modelName = "gemini-2.5-flash",
			systemInstruction = content {
				text(buildPrompt(channel)) // your persona prompt goes here
			}
		)

	private val _showLoginPrompt = MutableStateFlow(false)
	val showLoginPrompt: StateFlow<Boolean> = _showLoginPrompt
	private val _isLoading = MutableStateFlow(false)
	val isLoading: StateFlow<Boolean> = _isLoading
	private val _isHistoryLoading = MutableStateFlow(true)
	val isHistoryLoading: StateFlow<Boolean> = _isHistoryLoading

	private val currentUser = FirebaseAuth.getInstance().currentUser

	fun requestLogin() {
		_showLoginPrompt.value = true
	}

	fun dismissLoginPrompt() {
		_showLoginPrompt.value = false
	}

	val messages: StateFlow<List<Message>> =
		if (currentUser != null) {
			messagesRepository.getMessages(channel.id)
				.map { list ->
					list.filter { it.message.trim().length > 3 || !it.isBot }
						.sortedBy { it.createdAt }
				}
				.onEach { msgList ->
					viewModelScope.launch {
						_isHistoryLoading.value = false
						channelsRepository.addChannel(channel.copy(lastUsedAt = System.currentTimeMillis()))

						val hasGreeting = msgList.any {
							it.sender == "AI" && it.message == channel.greeting
						}

						if (!hasGreeting && channel.greeting.isNotBlank()) {
							sendMessage(channel.greeting, "AI")
						}
					}
				}
				.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
		} else {
			Log.d("MessagesViewModel", "🚫 Skipping message fetch: Firebase user is null")
			MutableStateFlow(emptyList())
		}

	private val events = MutableStateFlow<MessagesEvent>(MessagesEvent.Nothing)

	val latestResponse: StateFlow<String?> = events.flatMapLatest { event ->
		when (event) {
			is MessagesEvent.SendMessage -> flow {
				if (!ChatLimitManager.canChat(appContext)) {
					requestLogin()
					emit("")
					return@flow
				}

				_isLoading.value = true

				try {
					val response = model.generateContent(event.message)
					val reply = response.text ?: "⚠️ No response"
					sendMessage(reply, "AI")
					emit(reply)
				} catch (e: PromptBlockedException) {
					val blockedMsg = "⚠️ That message wasn't allowed. Please try rephrasing."
					sendMessage(blockedMsg, "AI")
					emit(blockedMsg)
				} catch (e: FirebaseAIException) {
					val fallback = "⚠️ Something went wrong. Try again later."
					sendMessage(fallback, "AI")
					emit(fallback)
				} finally {
					_isLoading.value = false
				}
			}

			else -> flowOf("")
		}
	}.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

	fun handleEvents(messagesEvent: MessagesEvent) {
		// Only save actual user input (not prompt-wrapped message)
		if (messagesEvent is MessagesEvent.SendMessage && messagesEvent.sender != "AI") {
			if (!ChatLimitManager.canChat(appContext)) {
				requestLogin()
				return
			}
			viewModelScope.launch {
				val cleanMessage = messagesEvent.message
					.takeIf { !it.contains("You are") } ?: return@launch
				sendMessage(cleanMessage, messagesEvent.sender)
			}
		}
		events.value = messagesEvent
	}

	fun sendUserMessage(userMessage: String) {
		if (!ChatLimitManager.canChat(appContext)) {
			requestLogin()
			return
		}
		_isLoading.value = true
		handleEvents(MessagesEvent.SendMessage(userMessage, sender = "User"))
	}

	private fun sendMessage(message: String, sender: String) {
		val isUser = sender != "AI"
		val isAnonymous = FirebaseAuth.getInstance().currentUser?.isAnonymous == true

		if (isUser && !ChatLimitManager.canChat(appContext)) {
			requestLogin()
			return
		}
		if (isUser && isAnonymous) {
			ChatLimitManager.increment(appContext)
		}

		viewModelScope.launch {
			val msg = Message(
				id = UUID.randomUUID().toString(),
				message = message,
				sender = sender,
				createdAt = System.currentTimeMillis()
			)
			messagesRepository.addMessage(channel.id, msg)
		}
	}

	private suspend fun isFirstRealUserMessage(channelId: String): Boolean {
		val existingMessages = messagesRepository.getMessages(channelId).firstOrNull().orEmpty()
		return existingMessages.none { it.sender == "User" }
	}

	@AssistedFactory
	interface Factory {
		fun create(index: Int, channel: Channel): MessagesViewModel
	}
}

sealed interface MessagesEvent {
	data object Nothing : MessagesEvent
	data class SendMessage(val message: String, val sender: String) : MessagesEvent
}