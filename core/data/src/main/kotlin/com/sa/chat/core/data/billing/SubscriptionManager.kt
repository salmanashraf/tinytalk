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
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                anyActive = true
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
