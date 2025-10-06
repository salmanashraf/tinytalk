package com.sa.network.chat.feature.messages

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
import com.sa.chat.core.data.firebase.RemoteConfigManager
import com.sa.chat.core.data.local.ChatLimitManager
import com.sa.chat.core.data.local.DailyLimitManager
import com.sa.chat.core.data.billing.SubscriptionManager
import com.sa.chat.core.data.repository.ChannelsRepository
import com.sa.chat.core.data.repository.MessagesRepository
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.Message
import com.sa.network.chat.feature.messages.PersonaPromptBuilder.buildPrompt
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
 

@HiltViewModel(assistedFactory = MessagesViewModel.Factory::class)
class MessagesViewModel @AssistedInject constructor(
	application: Application,
	private val messagesRepository: MessagesRepository,
	private val channelsRepository: ChannelsRepository,
	private val remoteConfigManager: RemoteConfigManager,
	@Assisted private val index: Int,
	@Assisted private val channel: Channel
) : AndroidViewModel(application) {

	private val appContext = application.applicationContext
	val firebaseBaseUrl: String get() = remoteConfigManager.getFirebaseUrl()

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

    private val _showDailyLimitPrompt = MutableStateFlow(false)
    val showDailyLimitPrompt: StateFlow<Boolean> = _showDailyLimitPrompt

    private val _remainingToday = MutableStateFlow<Int?>(null)
    val remainingToday: StateFlow<Int?> = _remainingToday

	private val currentUser = FirebaseAuth.getInstance().currentUser
    private var didUpgradeImage = false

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
                    // Always bump last used time
                    // And normalize avatar paths to a raw Storage path (not a signed URL) when available
                    val preferred = channel.avatarPathLowRes?.takeIf { it.isNotBlank() } ?: channel.avatarPath
                    val rawFromHttp = preferred?.takeIf { it.startsWith("http") }?.let { parseFirebaseStoragePath(it) }
                    val rawPreferred = rawFromHttp ?: preferred
                    val needsRawUpdate = !rawPreferred.isNullOrBlank() && (rawFromHttp != null || !rawPreferred.startsWith("http"))
                    val updated = if (needsRawUpdate) {
                        channel.copy(
                            lastUsedAt = System.currentTimeMillis(),
                            avatarPathLowRes = rawPreferred,
                            avatarPath = rawPreferred
                        )
                    } else {
                        channel.copy(lastUsedAt = System.currentTimeMillis())
                    }
                    channelsRepository.addChannel(updated)

                    val intro = channel.introScene ?: channel.greeting

						val hasIntroMessage = msgList.any {
							it.sender == "AI" && it.message == intro
						}

                    if (!hasIntroMessage && intro.isNotBlank()) {
                        sendMessage(intro, "AI")
                    }

                    recalcRemaining()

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
				if (!ChatLimitManager.canChat(appContext, maxLimit = remoteConfigManager.getMessageLimit())) {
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
				} catch (_: PromptBlockedException) {
					val blockedMsg = "⚠️ That message wasn't allowed. Please try rephrasing."
					sendMessage(blockedMsg, "AI")
					emit(blockedMsg)
				} catch (_: FirebaseAIException) {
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
            if (!ChatLimitManager.canChat(appContext, maxLimit = remoteConfigManager.getMessageLimit())) {
                requestLogin()
                return
            }
            // Enforce daily limit for logged-in users (non-subscribed)
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            val isSubscribed = SubscriptionManager.isSubscribedNow(appContext)
            if (!isSubscribed && uid != null && FirebaseAuth.getInstance().currentUser?.isAnonymous == false) {
                val baseDaily = remoteConfigManager.getDailyMessageLimit().coerceAtLeast(0)
                if (!DailyLimitManager.canChat(appContext, uid, baseDaily)) {
                    _showDailyLimitPrompt.value = true
                    return
                }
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
        if (!ChatLimitManager.canChat(
                appContext,
                maxLimit = remoteConfigManager.getMessageLimit()
            )
        ) {
            requestLogin()
            return
        }

        // Enforce daily limit for logged-in (non-subscribed).
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val isSubscribed = SubscriptionManager.isSubscribedNow(appContext)
        if (!isSubscribed && uid != null && FirebaseAuth.getInstance().currentUser?.isAnonymous == false) {
            val baseDaily = remoteConfigManager.getDailyMessageLimit().coerceAtLeast(0)
            if (!DailyLimitManager.canChat(appContext, uid, baseDaily)) {
                _showDailyLimitPrompt.value = true
                return
            }
        }

		_isLoading.value = true

		// ✅ Inject catchphrase (25% chance) if available
		val phrase = channel.catchphrases?.takeIf { it.isNotEmpty() }?.random()
        val injectedMessage = if (phrase != null && (0..100).random() < 25) {
            "$phrase\n\n$userMessage"
        } else {
            userMessage
        }

		handleEvents(MessagesEvent.SendMessage(injectedMessage, sender = "User"))
	}


    private fun sendMessage(message: String, sender: String) {
        val isUser = sender != "AI"
        val isAnonymous = FirebaseAuth.getInstance().currentUser?.isAnonymous == true

        if (isUser && !ChatLimitManager.canChat(appContext, maxLimit = remoteConfigManager.getMessageLimit())) {
            requestLogin()
            return
        }
        if (isUser && isAnonymous) {
            ChatLimitManager.increment(appContext)
        }
        // Count towards daily limit for logged-in non-subscribed users
        if (isUser && !isAnonymous) {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            val isSubscribed = SubscriptionManager.isSubscribedNow(appContext)
            if (!isSubscribed && uid != null) {
                DailyLimitManager.increment(appContext, uid)
                recalcRemaining()
            }
        }

        viewModelScope.launch {
            // Build tags: premium/free status, sender type, and any #hashtags in message
            val isSubscribed = SubscriptionManager.isSubscribedNow(appContext)
            val baseTags = mutableListOf<String>()
            baseTags += if (isSubscribed) "premium" else "free"
            baseTags += if (sender.equals("AI", ignoreCase = true)) "ai" else "user"

            // Extract hashtags like #tag123 from the message text
            val hashRegex = Regex("#(\\w+)")
            hashRegex.findAll(message).map { it.groupValues[1].lowercase() }.forEach { t ->
                if (t.isNotBlank()) baseTags += "#${'$'}t"
            }

            val msg = Message(
                id = UUID.randomUUID().toString(),
                message = message,
                sender = sender,
                createdAt = System.currentTimeMillis(),
                tags = baseTags.distinct()
            )
            messagesRepository.addMessage(channel.id, msg)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(index: Int, channel: Channel): MessagesViewModel
    }

    fun dismissDailyLimitPrompt() { _showDailyLimitPrompt.value = false }

    fun grantDailyBonus(amount: Int = 5) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        DailyLimitManager.grantBonus(appContext, uid, amount)
        _showDailyLimitPrompt.value = false
        recalcRemaining()
    }

    private fun recalcRemaining() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val isAnon = FirebaseAuth.getInstance().currentUser?.isAnonymous == true
        val isSubscribed = SubscriptionManager.isSubscribedNow(appContext)
        _remainingToday.value = if (uid != null && !isAnon && !isSubscribed) {
            val baseDaily = remoteConfigManager.getDailyMessageLimit().coerceAtLeast(0)
            DailyLimitManager.getRemaining(appContext, uid, baseDaily)
        } else null
    }
}

sealed interface MessagesEvent {
    data object Nothing : MessagesEvent
    data class SendMessage(val message: String, val sender: String) : MessagesEvent
}

private fun parseFirebaseStoragePath(downloadUrl: String): String? {
    val marker = "/o/"
    val idx = downloadUrl.indexOf(marker)
    if (idx == -1) return null
    val start = idx + marker.length
    val end = downloadUrl.indexOf('?', start).let { if (it == -1) downloadUrl.length else it }
    val encoded = downloadUrl.substring(start, end)
    return runCatching { java.net.URLDecoder.decode(encoded, "UTF-8") }.getOrNull()
}
