package com.echopersona.chat.ads

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.core.view.WindowCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sa.chat.core.data.billing.SubscriptionManager
import java.lang.ref.WeakReference

class InterstitialAdManager(private val context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var loadInProgress = false
    private var impressions = 0
    private var showOnLoad = false
    private var pendingActivityRef: WeakReference<Activity>? = null
    private var pendingOnDismiss: (() -> Unit)? = null
    private var prevStatusBarColor: Int? = null
    private var prevCutoutMode: Int? = null

    private val adUnitId: String by lazy {
        try {
            com.echopersona.chat.BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID
        } catch (e: Throwable) {
            "ca-app-pub-3940256099942544/1033173712"
        }
    }

    private val adsEnabled: Boolean by lazy {
        try { com.echopersona.chat.BuildConfig.ADS_ENABLED.equals("true", true) } catch (e: Throwable) { true }
    }
    private val isDebug: Boolean by lazy {
        try { com.echopersona.chat.BuildConfig.DEBUG } catch (e: Throwable) { false }
    }
    private fun debugToast(msg: String) { if (isDebug) Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }

    fun maybeShow(
        activity: Activity,
        frequency: Int = 3,
        onDismiss: () -> Unit = {},
        blockUntilShown: Boolean = false
    ) {
        if (!adsEnabled || SubscriptionManager.isSubscribedNow(context)) {
            onDismiss(); return
        }
        impressions++
        AdDebug.updateFrequency(frequency)
        AdDebug.updateCount(impressions)
        debugToast("Interstitial count: $impressions (freq=$frequency)")
        if (impressions % frequency != 0) {
            AdDebug.updateStatus("Not due")
            debugToast("Not due yet")
            onDismiss(); return
        }

        if (interstitialAd == null) {
            // Always capture the callback so we can release navigation on load failure
            pendingOnDismiss = onDismiss
            if (!loadInProgress) {
                showOnLoad = true
                pendingActivityRef = WeakReference(activity)
                preload()
                AdDebug.updateStatus("Loading…")
                debugToast("Interstitial due; loading…")
            } else {
                // Already loading — ensure we have an activity reference to show when ready
                if (pendingActivityRef?.get() == null) pendingActivityRef = WeakReference(activity)
                AdDebug.updateStatus("Loading…")
            }
            // If we must block navigation, don't call onDismiss here.
            if (!blockUntilShown) onDismiss()
            return
        }

        interstitialAd?.let { ad ->
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    onDismiss()
                    pendingActivityRef?.get()?.let { restoreWindow(it) }
                    preload()
                }
                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                    interstitialAd = null
                    onDismiss()
                    pendingActivityRef?.get()?.let { restoreWindow(it) }
                }
            }
            prepareWindow(activity)
            AdDebug.updateStatus("Showing")
            debugToast("Showing interstitial")
            ad.show(activity)
        } ?: onDismiss()
    }

    fun preload() {
        if (loadInProgress) return
        loadInProgress = true
        val request = AdRequest.Builder().build()
        InterstitialAd.load(context, adUnitId, request, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                loadInProgress = false
                interstitialAd = ad
                AdDebug.updateStatus("Loaded")
                debugToast("Interstitial loaded")
                if (showOnLoad) {
                    showOnLoad = false
                    val act = pendingActivityRef?.get()
                    pendingActivityRef = null
                    val next = pendingOnDismiss
                    pendingOnDismiss = null
                    if (act != null) {
                        prepareWindow(act)
                        AdDebug.updateStatus("Showing")
                        debugToast("Showing loaded interstitial now")
                        maybeShow(act, frequency = 1, onDismiss = { next?.invoke() }, blockUntilShown = true)
                    }
                }
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                loadInProgress = false
                interstitialAd = null
                Log.w("InterstitialAdManager", "Failed to load: ${error.message}")
                debugToast("Interstitial failed to load: ${error.code}")
                AdDebug.updateStatus("Load failed")
                // If navigation is waiting on load, release it
                pendingOnDismiss?.invoke()
                pendingOnDismiss = null
                pendingActivityRef = null
            }
        })
    }

    private fun prepareWindow(activity: Activity) {
        val w = activity.window
        // Save current
        prevStatusBarColor = w.statusBarColor
        prevCutoutMode = w.attributes.layoutInDisplayCutoutMode
        // Avoid display cutouts and ensure visible close button area
        val lp = w.attributes
        lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER
        w.attributes = lp
        w.statusBarColor = Color.BLACK
        WindowCompat.setDecorFitsSystemWindows(w, true)
    }

    private fun restoreWindow(activity: Activity) {
        val w = activity.window
        prevStatusBarColor?.let { w.statusBarColor = it }
        prevCutoutMode?.let {
            val lp = w.attributes
            lp.layoutInDisplayCutoutMode = it
            w.attributes = lp
        }
    }
}
