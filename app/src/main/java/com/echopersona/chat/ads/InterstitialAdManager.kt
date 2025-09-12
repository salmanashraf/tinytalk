package com.echopersona.chat.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sa.chat.core.data.billing.SubscriptionManager
import android.graphics.Color
import androidx.core.view.WindowCompat
import android.view.WindowManager
import java.lang.ref.WeakReference

class InterstitialAdManager(private val context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var loadInProgress = false
    private var impressions = 0
    private var showOnLoad = false
    private var pendingActivityRef: WeakReference<Activity>? = null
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

    fun maybeShow(activity: Activity, frequency: Int = 3, onDismiss: () -> Unit = {}) {
        if (!adsEnabled || SubscriptionManager.isSubscribedNow(context)) {
            onDismiss(); return
        }
        impressions++
        if (impressions % frequency != 0) {
            onDismiss(); return
        }

        if (interstitialAd == null) {
            if (!loadInProgress) {
                showOnLoad = true
                pendingActivityRef = WeakReference(activity)
                preload()
            }
            // If still null, bail; we'll show when loaded.
            onDismiss(); return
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
                if (showOnLoad) {
                    showOnLoad = false
                    val act = pendingActivityRef?.get()
                    pendingActivityRef = null
                    if (act != null) {
                        prepareWindow(act)
                        maybeShow(act, frequency = 1) {}
                    }
                }
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                loadInProgress = false
                interstitialAd = null
                Log.w("InterstitialAdManager", "Failed to load: ${error.message}")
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
