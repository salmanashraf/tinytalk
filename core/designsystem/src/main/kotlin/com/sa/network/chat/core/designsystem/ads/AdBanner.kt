package com.sa.network.chat.core.designsystem.ads

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.sa.chat.core.data.billing.SubscriptionManager

/**
 * Simple AdMob banner wrapped for Compose. Hides itself if user is subscribed.
 * Uses test ad unit by default; supply your real unit via secrets plugin (ADMOB_BANNER_UNIT_ID).
 */
@Composable
fun AdBanner(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val adsEnabled = try {
        com.echopersona.chat.core.designsystem.BuildConfig.ADS_ENABLED.equals("true", ignoreCase = true)
    } catch (e: Throwable) { true }
    val isSubscribed = remember { SubscriptionManager.isSubscribedNow(context) }
    if (!adsEnabled || isSubscribed) return

    val adUnitIdValue = try {
        // BuildConfig is generated for designsystem module via secrets plugin
        com.echopersona.chat.core.designsystem.BuildConfig.ADMOB_BANNER_UNIT_ID
    } catch (e: Throwable) {
        "ca-app-pub-3940256099942544/6300978111" // test fallback
    }

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        factory = { ctx ->
            AdView(ctx).apply {
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitIdValue
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
