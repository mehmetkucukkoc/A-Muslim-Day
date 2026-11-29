package com.example.core.billing

import android.app.Activity
import android.content.Context
import android.os.Build
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.queryProductDetails
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * One-time donations through Google Play. The product ids must exist and be active in Play Console
 * (Monetize › In-app products). Purchases are consumed so the same donation can be given again.
 */
class Donations(context: Context, private val scope: CoroutineScope) : PurchasesUpdatedListener {

    enum class Tier(val productId: String) {
        SMALL("support_tea_25"), MEDIUM("support_coffee_50"), LARGE("support_feast_100")
    }

    enum class Status { CONNECTING, READY, UNAVAILABLE, NOT_FROM_PLAY, PURCHASING, THANKS, CANCELLED, FAILED }

    private val app = context.applicationContext
    private val _status = MutableStateFlow(Status.CONNECTING)
    val status: StateFlow<Status> = _status.asStateFlow()

    private val _prices = MutableStateFlow<Map<Tier, String>>(emptyMap())
    val prices: StateFlow<Map<Tier, String>> = _prices.asStateFlow()

    private val details = mutableMapOf<Tier, ProductDetails>()

    /** Play only sells to copies it installed itself; a USB or test install cannot pay. */
    val installedFromPlay: Boolean = runCatching {
        val installer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            app.packageManager.getInstallSourceInfo(app.packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            app.packageManager.getInstallerPackageName(app.packageName)
        }
        installer == "com.android.vending"
    }.getOrDefault(false)

    private val client: BillingClient = BillingClient.newBuilder(app)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    init {
        if (!installedFromPlay) _status.value = Status.NOT_FROM_PLAY
        connect()
    }

    private fun connect() {
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    loadProducts()
                } else {
                    Log.w("Donations", "Setup: ${result.responseCode} ${result.debugMessage}")
                    if (installedFromPlay) _status.value = Status.UNAVAILABLE
                }
            }

            override fun onBillingServiceDisconnected() {
                if (_status.value == Status.READY) _status.value = Status.CONNECTING
            }
        })
    }

    private fun loadProducts() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(Tier.entries.map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            })
            .build()
        scope.launch {
            val result = runCatching { client.queryProductDetails(params) }.getOrNull()
            val list = result?.productDetailsList.orEmpty()
            details.clear()
            val prices = mutableMapOf<Tier, String>()
            for (tier in Tier.entries) {
                list.firstOrNull { it.productId == tier.productId }?.let { d ->
                    details[tier] = d
                    d.oneTimePurchaseOfferDetails?.formattedPrice?.let { prices[tier] = it }
                }
            }
            _prices.value = prices
            _status.value = when {
                !installedFromPlay -> Status.NOT_FROM_PLAY
                details.isEmpty() -> Status.UNAVAILABLE
                else -> Status.READY
            }
        }
    }

    fun buy(activity: Activity, tier: Tier) {
        val d = details[tier]
        if (d == null) {
            _status.value = if (installedFromPlay) Status.UNAVAILABLE else Status.NOT_FROM_PLAY
            return
        }
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).build()))
            .build()
        _status.value = Status.PURCHASING
        val result = client.launchBillingFlow(activity, params)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) _status.value = Status.FAILED
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> purchases.orEmpty().forEach(::consume)
            BillingClient.BillingResponseCode.USER_CANCELED -> _status.value = Status.CANCELLED
            else -> _status.value = Status.FAILED
        }
    }

    private fun consume(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        client.consumeAsync(ConsumeParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()) { r, _ ->
            _status.value = if (r.responseCode == BillingClient.BillingResponseCode.OK) Status.THANKS else Status.FAILED
        }
    }

    fun close() = client.endConnection()
}
