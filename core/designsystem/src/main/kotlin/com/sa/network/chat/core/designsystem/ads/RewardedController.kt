package com.sa.network.chat.core.designsystem.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.sa.chat.core.data.billing.SubscriptionManager

/** Simple Rewarded Ad controller: loads and shows a rewarded ad, invoking a callback on reward. */
class RewardedController(private val context: Context) {
    private var rewardedAd: RewardedAd? = null
    private var loading = false

    private val adsEnabled: Boolean by lazy { true }
    private val adUnitId: String by lazy { "ca-app-pub-3940256099942544/5224354917" }

    fun preload() {
        if (loading || !adsEnabled) return
        loading = true
        RewardedAd.load(context, adUnitId, AdRequest.Builder().build(), object: RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                loading = false
                rewardedAd = ad
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                loading = false
                rewardedAd = null
                Log.w("RewardedCtl", "Failed to load: ${'$'}{error.message}")
            }
        })
    }

    fun show(activity: Activity, onReward: () -> Unit, onDismiss: () -> Unit = {}) {
        if (!adsEnabled || SubscriptionManager.isSubscribedNow(context)) { onDismiss(); return }
        val ad = rewardedAd
        if (ad == null) { onDismiss(); preload(); return }
        ad.show(activity) {
            onReward()
        }
        // After showing, clear and preload next
        rewardedAd = null
        preload()
    }
}
