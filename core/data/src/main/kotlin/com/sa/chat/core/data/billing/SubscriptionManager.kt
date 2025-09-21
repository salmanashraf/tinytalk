package com.sa.chat.core.data.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.android.billingclient.api.PendingPurchasesParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Minimal subscription manager that:
 * - connects BillingClient
 * - exposes isSubscribed state
 * - launches purchase flow for a given productId
 * - persists state in SharedPreferences for easy reads from UI/Compose
 */
object SubscriptionManager {
    private const val TAG = "SubscriptionManager"
    private const val PREFS = "subscription_prefs"
    private const val KEY_SUBSCRIBED = "is_subscribed"
    private const val KEY_LAST_PRODUCT_ID = "last_product_id"
    private const val KEY_LAST_PURCHASE_TIME = "last_purchase_time"

    private var billingClient: BillingClient? = null
    private var cachedProducts: Map<String, ProductDetails> = emptyMap()

    private val scope = CoroutineScope(Dispatchers.IO)
    private val _isSubscribed = MutableStateFlow(false)
    val isSubscribed: StateFlow<Boolean> = _isSubscribed

    fun init(context: Context, productIds: List<String>) {
        if (billingClient != null) return

        billingClient = BillingClient.newBuilder(context)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts() // 🔹 available in v5 but REMOVED in v8
                    .build()
            )
            .enableAutoServiceReconnection() // Add this line to enable reconnection
            .setListener { billingResult, purchases ->
                handlePurchases(context, purchases ?: emptyList())
            }.build()

        connectAndWarmUp(context, productIds)
        // Load persisted state eagerly
        _isSubscribed.value = readPersisted(context)
    }

    private fun connectAndWarmUp(context: Context, productIds: List<String>) {
        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Billing setup OK, querying products...")
                    scope.launch {
                        queryActiveSubscriptions(context)
                        preloadProducts(productIds)
                    }
                } else {
                    Log.w(TAG, "Billing setup failed: ${result.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Billing service disconnected")
            }
        })
    }

    private suspend fun preloadProducts(productIds: List<String>) {
        val client = billingClient ?: return
        if (productIds.isEmpty()) return

        val productList = productIds.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        val result = client.queryProductDetails(params)
        cachedProducts = result.productDetailsList?.associateBy { it.productId } ?: emptyMap()
    }

    suspend fun queryActiveSubscriptions(context: Context) {
        val client = billingClient ?: return
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val purchasesResult = client.queryPurchasesAsync(params)
        handlePurchases(context, purchasesResult.purchasesList ?: emptyList())
    }

    private fun handlePurchases(context: Context, purchases: List<Purchase>) {
        val client = billingClient
        var anyActive = false
        var lastProductId: String? = null
        var lastPurchaseTime: Long? = null
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                anyActive = true
                // Track basic info for subscription period calculations
                if (lastProductId == null) lastProductId = purchase.products.firstOrNull()
                if (lastPurchaseTime == null && purchase.purchaseTime > 0) lastPurchaseTime = purchase.purchaseTime
                if (client != null && !purchase.isAcknowledged) {
                    scope.launch {
                        kotlin.runCatching {
                            client.acknowledgePurchase(
                                com.android.billingclient.api.AcknowledgePurchaseParams.newBuilder()
                                    .setPurchaseToken(purchase.purchaseToken)
                                    .build()
                            )
                        }
                    }
                }
            }
        }

        persist(context, anyActive)
        if (anyActive) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            prefs.edit()
                .putString(KEY_LAST_PRODUCT_ID, lastProductId)
                .putLong(KEY_LAST_PURCHASE_TIME, lastPurchaseTime ?: 0L)
                .apply()
        }
        _isSubscribed.value = anyActive
    }

    private fun persist(context: Context, value: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SUBSCRIBED, value)
            .apply()
    }

    private fun readPersisted(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_SUBSCRIBED, false)

    fun isSubscribedNow(context: Context): Boolean = readPersisted(context)

    private fun readLastProductId(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LAST_PRODUCT_ID, null)

    private fun readLastPurchaseTime(context: Context): Long =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_LAST_PURCHASE_TIME, 0L)

    private fun mapCycleMonths(productId: String): Int? = when (productId) {
        com.sa.chat.core.data.BuildConfig.SUB_MONTHLY_ID -> 1
        com.sa.chat.core.data.BuildConfig.SUB_6MONTH_ID -> 6
        com.sa.chat.core.data.BuildConfig.SUB_YEARLY_ID -> 12
        else -> null
    }

    fun getSubscriptionDaysRemaining(context: Context): Int? {
        if (!isSubscribedNow(context)) return null
        val pid = readLastProductId(context) ?: return null
        val startMs = readLastPurchaseTime(context).takeIf { it > 0 } ?: return null
        val cycleMonths = mapCycleMonths(pid) ?: return null

        return try {
            val zone = java.time.ZoneId.systemDefault()
            val startDate = java.time.Instant.ofEpochMilli(startMs).atZone(zone).toLocalDate()
            val today = java.time.LocalDate.now(zone)

            if (!today.isAfter(startDate)) {
                // Not yet a full day elapsed; next renewal is start + cycle months
                val next = startDate.plusMonths(cycleMonths.toLong())
                val days = java.time.temporal.ChronoUnit.DAYS.between(today, next).toInt()
                days.coerceAtLeast(0)
            }

            // Compute cycles elapsed in months (whole cycles), then next renewal date using calendar months
            val monthsBetween = java.time.temporal.ChronoUnit.MONTHS.between(startDate, today)
            val cyclesElapsed = (monthsBetween / cycleMonths).coerceAtLeast(0)
            val currentCycleStart = startDate.plusMonths(cyclesElapsed * cycleMonths)
            val nextRenewal = currentCycleStart.plusMonths(cycleMonths.toLong())
            val remainingDays = java.time.temporal.ChronoUnit.DAYS.between(today, nextRenewal).toInt()
            remainingDays.coerceAtLeast(0)
        } catch (_: Throwable) {
            null
        }
    }

    fun launchSubscriptionPurchase(activity: Activity, productId: String) {
        val client = billingClient ?: return
        scope.launch {
            // Ensure product details are ready
            if (!cachedProducts.containsKey(productId)) {
                preloadProducts(listOf(productId))
            }
            val details = cachedProducts[productId] ?: return@launch
            val offer = details.subscriptionOfferDetails?.firstOrNull()
                ?: return@launch

            val params = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(details)
                            .setOfferToken(offer.offerToken)
                            .build()
                    )
                )
                .build()

            withContext(Dispatchers.Main) {
                client.launchBillingFlow(activity, params)
            }
        }
    }
}
