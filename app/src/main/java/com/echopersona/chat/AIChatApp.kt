package com.echopersona.chat

import android.app.Application
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dagger.hilt.android.HiltAndroidApp
import io.getstream.log.AndroidStreamLogger
import io.getstream.log.StreamLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch


@HiltAndroidApp
class AIChatApp : Application() {

	private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

	override fun onCreate() {
		super.onCreate()

		StreamLog.install(AndroidStreamLogger())

		val remoteConfig = FirebaseRemoteConfig.getInstance()

		val configSettings = remoteConfigSettings {
			minimumFetchIntervalInSeconds = 3600
		}
		remoteConfig.setConfigSettingsAsync(configSettings)
		remoteConfig.setDefaultsAsync(io.getstream.ai.chat.core.data.R.xml.remote_config_defaults)

		//  Safe scoped launch
		appScope.launch {
			remoteConfig.fetchAndActivate()
		}

		// ✅ Ensure anonymous user is signed in for stable UID
		val auth = FirebaseAuth.getInstance()
		if (auth.currentUser == null) {
			auth.signInAnonymously()
				.addOnCompleteListener { task ->
					if (task.isSuccessful) {
						val user = task.result?.user
						Log.d("AIChatApp", "✅ Anonymous sign-in: ${user?.uid}")
					} else {
						Log.e("AIChatApp", "❌ Anonymous sign-in failed", task.exception)
					}
				}
		} else {
			Log.d("AIChatApp", "👤 User already signed in: ${auth.currentUser?.uid}")
		}
	}
}
