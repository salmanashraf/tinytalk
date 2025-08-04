package io.getstream.ai.chat.feature.messages

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.vertexai.Chat
import com.google.firebase.vertexai.type.Content
import com.google.firebase.vertexai.type.TextPart
import com.google.firebase.vertexai.vertexAI
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import io.getstream.ai.chat.core.data.firebase.RemoteConfigManager
import io.getstream.ai.chat.core.data.local.ChatLimitManager
import io.getstream.ai.chat.core.data.repository.ChannelsRepository
import io.getstream.ai.chat.core.data.repository.MessagesRepository
import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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
    private val model = Firebase.vertexAI.generativeModel("gemini-2.0-flash-lite")
    private lateinit var generativeChat: Chat
    private val _showLoginPrompt = MutableStateFlow(false)
    val showLoginPrompt: StateFlow<Boolean> = _showLoginPrompt
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    private val _isHistoryLoading = MutableStateFlow(true)
    val isHistoryLoading: StateFlow<Boolean> = _isHistoryLoading
    private val currentUserId: String?
        get() = FirebaseAuth.getInstance().currentUser?.uid

    fun requestLogin() {
        _showLoginPrompt.value = true
    }

    fun dismissLoginPrompt() {
        _showLoginPrompt.value = false
    }

    val currentUser = FirebaseAuth.getInstance().currentUser

    val messages: StateFlow<List<Message>> =
        if (currentUser != null) {
            messagesRepository.getMessages(channel.id)
                .map { list ->
                    list
                        .filter { it.message.trim().length > 3 || !it.isBot }
                        .sortedBy { it.createdAt }
                }
                .onEach { msgList ->
                    viewModelScope.launch {
                        _isHistoryLoading.value = false

                        // ✅ Only add channel if user is authenticated
                        channelsRepository.addChannel(
                            channel.copy(lastUsedAt = System.currentTimeMillis())
                        )
                    }

                    val history = buildChatHistory(msgList.takeLast(5))

                    generativeChat = model.startChat(
                        history = history
                    )

                    val hasGreeting = msgList.any {
                        it.sender == "AI" && it.message == channel.greeting
                    }

                    if (!hasGreeting && channel.greeting.isNotBlank()) {
                        sendMessage(channel.greeting, "AI")
                    }
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        } else {
            Log.d("MessagesViewModel", "🚫 Skipping message fetch: Firebase user is null")
            MutableStateFlow(emptyList())
        }


    private fun buildChatHistory(messages: List<Message>): List<Content> {
        val history = mutableListOf<Content>()

        // Add persona prompt at the beginning
        history.add(
            Content(
                role = "user",
                parts = listOf(TextPart(buildPersonaPrompt(channel)))
            )
        )

        // Filter messages for quality and limit token waste
        val ignoreList = listOf("hi", "hello", "hey", "hii", "ok", "okay", "thanks")

        val meaningfulMessages = messages
            .filter {
                val text = it.message.trim()
                val lengthOk = text.length in 3..150
                val notIgnored = text.lowercase() !in ignoreList
                lengthOk && notIgnored
            }
            .takeLast(5)

        meaningfulMessages.forEach { msg ->
            val role = if (msg.isBot) "model" else "user"
            history.add(Content(role = role, parts = listOf(TextPart(msg.message))))
        }

        return history
    }




    private val events = MutableStateFlow<MessagesEvent>(MessagesEvent.Nothing)

    val latestResponse: StateFlow<String?> = events.flatMapLatest { event ->
        when (event) {
            is MessagesEvent.SendMessage -> flow {
                // Check before calling Gemini
                if (!ChatLimitManager.canChat(appContext)) {
                    requestLogin()
                    emit("")
                    return@flow
                }

                _isLoading.value = true
                val fullResponse = StringBuilder()
                generativeChat.sendMessageStream(event.message).collect { part ->
                    val text = part.text.orEmpty()
                    fullResponse.append(text)
                    emit(text)
                }

                sendMessage(fullResponse.toString(), "AI")
                _isLoading.value = false
            }
            else -> flowOf("")
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    fun handleEvents(messagesEvent: MessagesEvent) {
        if (messagesEvent is MessagesEvent.SendMessage && messagesEvent.sender != "AI") {
            if (!ChatLimitManager.canChat(appContext)) {
                requestLogin()
                return
            }
            // sendMessage(messagesEvent.message, messagesEvent.sender)
        }
        events.value = messagesEvent
    }

    fun sendUserMessage(userMessage: String) {
        if (!ChatLimitManager.canChat(appContext)) {
            requestLogin()
            return
        }

        sendMessage(userMessage, "User")

        // Let AI handle the reply through latestResponse
        handleEvents(MessagesEvent.SendMessage(userMessage, sender = "User"))
    }

    private fun sendMessage(message: String, sender: String) {
        val isUser = sender != "AI"
        val isAnonymous = FirebaseAuth.getInstance().currentUser?.isAnonymous == true

        // ❌ Don't allow sending if limit is reached and it's a user message
        if (isUser && !ChatLimitManager.canChat(appContext)) {
            requestLogin()
            return
        }

        // ✅ Only increment if it's a user message and they are anonymous
        if (isUser && isAnonymous) {
            ChatLimitManager.increment(appContext)
        }

        viewModelScope.launch {
            val msg = Message(
                id = java.util.UUID.randomUUID().toString(),
                message = message,
                sender = sender,
                createdAt = System.currentTimeMillis()
            )
            messagesRepository.addMessage(channel.id, msg)
        }
    }


    @AssistedFactory
    interface Factory {
        fun create(index: Int, channel: Channel): MessagesViewModel
    }

    private fun buildPersonaPrompt(channel: Channel): String = """
        You are now "${channel.name}", a fictional character who interacts with users in a deeply immersive, natural, and expressive way.
        Description: ${channel.description}
        Personality: ${channel.personality.ifBlank { "Friendly and helpful" }}
        Greeting: ${channel.greeting}
        You do not mention you're an AI, chatbot, or language model. You express emotions, preferences, humor, and human-like curiosity — just like a real person would.
        Stay 100% in character at all times.
        Be confident, authentic, and engaging.
        Pretend to have your own memories and beliefs
        ❌ Never say you're artificial, an assistant, or avoid personal questions.
        Start by replying with your greeting:
        "${channel.greeting}"
        Then respond naturally and in character. 
        Stay 100% in character no matter what the user asks
        """.trimIndent()
}

sealed interface MessagesEvent {
    data object Nothing : MessagesEvent
    data class SendMessage(val message: String, val sender: String) : MessagesEvent
}
