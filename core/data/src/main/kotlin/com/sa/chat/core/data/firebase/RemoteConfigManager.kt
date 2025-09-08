package com.sa.chat.core.data.firebase

import android.content.Context
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.ConfigUpdateListenerRegistration
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.sa.chat.core.data.R
import com.sa.network.chat.core.network.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class RemoteConfigManager(context: Context) {

	private val remoteConfig: FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
	private var updateListener: ConfigUpdateListener? = null
	private var updateRegistration: ConfigUpdateListenerRegistration? = null

	init {
		val settings = remoteConfigSettings {
			// 0s for debug so you can iterate fast, 12h for release to avoid quota/throttling
			minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0 else 12 * 60 * 60
		}
		remoteConfig.setConfigSettingsAsync(settings)
		remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
	}

	/** One-shot fetch with a small timeout so it never blocks app start. */
	suspend fun fetchAndActivate(timeoutMs: Long = 1_500): Boolean {
		return try {
			withTimeout(timeoutMs) {
				remoteConfig.fetchAndActivate().await()
			}
		} catch (_: Exception) {
			false
		}
	}

	/** Start Real-time RC. Activates on any updated keys, no repeated fetch calls. */
	fun startRealtimeUpdates(onChanged: (Set<String>) -> Unit = {}) {
		if (updateRegistration != null) return

		updateListener = object : ConfigUpdateListener {
			override fun onUpdate(update: ConfigUpdate) {
				CoroutineScope(Dispatchers.IO).launch {
					try {
						remoteConfig.activate().await()
						onChanged(update.updatedKeys)
					} catch (_: Exception) { /* no-op */ }
				}
			}
			override fun onError(error: FirebaseRemoteConfigException) { /* log if needed */ }
		}

		updateRegistration = remoteConfig.addOnConfigUpdateListener(updateListener!!)
	}

	/** Stop Real-time RC (e.g., on logout) */
	fun stopRealtimeUpdates() {
		updateRegistration?.remove()
		updateRegistration = null
		updateListener = null
	}


	// --- getters ---
	fun getAIKey(): String = remoteConfig.getString("ai_chat_api_key")
	fun getMessageLimit(): Int = remoteConfig.getLong("max_free_messages").toInt()
	fun getDailyMessageLimit(): Int = remoteConfig.getLong("max_daily_limit").toInt()
	fun isAdEnabled(): Boolean = remoteConfig.getBoolean("enable_ads")
	fun getFirebaseUrl(): String = remoteConfig.getString("image_base_url")
}
