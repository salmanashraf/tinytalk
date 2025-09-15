package com.sa.network.chat.core.designsystem.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.sa.chat.core.data.billing.SubscriptionManager
import java.lang.ref.WeakReference
import android.graphics.Color
import androidx.core.view.WindowCompat
import android.view.WindowManager

class InterstitialController(private val context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var loadInProgress = false
    private var impressions = 0
    private var showOnLoad = false
    private var pendingActivityRef: WeakReference<Activity>? = null
    private var pendingOnDismiss: (() -> Unit)? = null
    private var prevStatusBarColor: Int? = null
    private var prevCutoutMode: Int? = null

    private val adsEnabled: Boolean by lazy {
        try { com.echopersona.chat.core.designsystem.BuildConfig.ADS_ENABLED.equals("true", true) } catch (e: Throwable) { true }
    }

    private val adUnitId: String by lazy {
        try {
            com.echopersona.chat.core.designsystem.BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID
        } catch (e: Throwable) {
            "ca-app-pub-3940256099942544/1033173712"
        }
    }

    fun maybeShow(
        activity: Activity,
        frequency: Int = 5,
        onDismiss: () -> Unit = {},
        blockUntilShown: Boolean = false
    ) {
        if (!adsEnabled || SubscriptionManager.isSubscribedNow(context)) { onDismiss(); return }

        impressions++
        if (impressions % frequency != 0) { onDismiss(); return }

        if (interstitialAd == null) {
            // Queue navigation callback so we can resume on load failure
            pendingOnDismiss = onDismiss
            if (!loadInProgress) {
                showOnLoad = true
                pendingActivityRef = WeakReference(activity)
                preload()
            } else {
                if (pendingActivityRef?.get() == null) pendingActivityRef = WeakReference(activity)
            }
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
            ad.show(activity)
        } ?: onDismiss()
    }

    fun preload() {
        if (loadInProgress || !adsEnabled) return
        loadInProgress = true
        val request = AdRequest.Builder().build()
        InterstitialAd.load(context, adUnitId, request, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                loadInProgress = false; interstitialAd = ad
                if (showOnLoad) {
                    showOnLoad = false
                    val act = pendingActivityRef?.get()
                    pendingActivityRef = null
                    val next = pendingOnDismiss
                    pendingOnDismiss = null
                    if (act != null) { prepareWindow(act); maybeShow(act, frequency = 1, onDismiss = { next?.invoke() }, blockUntilShown = true) }
                }
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                loadInProgress = false; interstitialAd = null; Log.w("InterstitialCtl", "Failed: ${error.message}")
                pendingOnDismiss?.invoke(); pendingOnDismiss = null; pendingActivityRef = null
            }
        })
    }

    private fun prepareWindow(activity: Activity) {
        val w = activity.window
        prevStatusBarColor = w.statusBarColor
        prevCutoutMode = w.attributes.layoutInDisplayCutoutMode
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
