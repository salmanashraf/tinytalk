package com.echopersona.chat

import android.app.Application
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.util.DebugLogger
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.logger.Logger
import com.sa.chat.core.data.billing.SubscriptionManager
import com.sa.chat.core.data.firebase.RemoteConfigManager
import dagger.hilt.android.HiltAndroidApp
import io.getstream.log.AndroidStreamLogger
import io.getstream.log.StreamLog
import io.getstream.log.taggedLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class AIChatApp : Application() {

	private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
	private val rcManager by lazy { RemoteConfigManager(this) }

		override fun onCreate() {
			super.onCreate()

		StreamLog.install(AndroidStreamLogger())
		newImageLoader()

		// Initialize AdMob
        MobileAds.initialize(this)
        // Mark emulator (and optional custom) as test device for debug/testing
        val testDevices = mutableListOf(AdRequest.DEVICE_ID_EMULATOR)
        kotlin.runCatching {
            val custom = com.echopersona.chat.BuildConfig.ADMOB_TEST_DEVICE_ID
            if (!custom.isNullOrBlank()) testDevices.add(custom)
        }
        val requestConfig = RequestConfiguration.Builder()
            .setTestDeviceIds(testDevices)
            .build()
        MobileAds.setRequestConfiguration(requestConfig)

		// Initialize subscriptions (product IDs from secrets)
			try {
				val p1 = BuildConfig.SUB_MONTHLY_ID
				val p2 = com.echopersona.chat.BuildConfig.SUB_6MONTH_ID
				val p3 = com.echopersona.chat.BuildConfig.SUB_YEARLY_ID
				SubscriptionManager.init(this, listOf(p1, p2, p3))

			} catch (e: Exception) {
				Log.e("AIChatApp", "SubscriptionManager init failed", e)
			}

			// Observe foreground/background
		ProcessLifecycleOwner.get().lifecycle.addObserver(
			object : DefaultLifecycleObserver {
				override fun onStart(owner: LifecycleOwner) {
					rcManager.startRealtimeUpdates()
				}
				override fun onStop(owner: LifecycleOwner) {
					rcManager.stopRealtimeUpdates()
				}
			}
		)


		// 🔹 One non-blocking fetch on app start
		appScope.launch {
			rcManager.fetchAndActivate()
		}

		// ✅ Keep your anonymous sign-in logic (good for stable UID / targeting)
		val auth = FirebaseAuth.getInstance()
		if (auth.currentUser == null) {
			auth.signInAnonymously()
				.addOnCompleteListener { task ->
					if (task.isSuccessful) {
						Log.d("AIChatApp", "✅ Anonymous sign-in: ${task.result?.user?.uid}")
					} else {
						Log.e("AIChatApp", "❌ Anonymous sign-in failed", task.exception)
					}
				}
		} else {
			Log.d("AIChatApp", "👤 User already signed in: ${auth.currentUser?.uid}")
			// Attach UID to Crashlytics (non-PII, internal ID)
			kotlin.runCatching { Firebase.crashlytics.setUserId(auth.currentUser?.uid ?: "") }
		}
	}

	fun newImageLoader() {
		SingletonImageLoader.setSafe { context ->
			ImageLoader.Builder(context)
				.crossfade(true)
				.diskCachePolicy(CachePolicy.ENABLED)
				.memoryCachePolicy(CachePolicy.ENABLED)
				.diskCache {
					DiskCache.Builder()
						.directory(cacheDir.resolve("echo_persona_ai_coil_cache"))
						.maxSizeBytes(512L * 1024 * 1024) // 512MB
						.build()
				}
				.memoryCache {
					MemoryCache.Builder()
						.maxSizePercent(context, 0.25)
						.build()
				}
				.logger(DebugLogger()) // optional
				.build()
		}
		// Firebase Analytics + Crashlytics (KTX style)
		kotlin.runCatching {
			Firebase.analytics.logEvent(FirebaseAnalytics.Event.APP_OPEN) {}
			Firebase.crashlytics.setCustomKey("process", "app")
		}.onFailure { /* ignore in debug/no services */ }
	}
}
