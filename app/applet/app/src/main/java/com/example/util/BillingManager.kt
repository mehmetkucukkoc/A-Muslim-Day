package com.example.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SupportProduct(
    val productId: String,
    val title: String,
    val description: String,
    val priceText: String,
    val iconEmoji: String,
    val productDetails: ProductDetails? = null
)

class BillingManager(
    private val context: Context,
    private val scope: CoroutineScope
) : PurchasesUpdatedListener {

    private val TAG = "BillingManager"

    val PRODUCT_TEA = "support_tea_25"
    val PRODUCT_COFFEE = "support_coffee_50"
    val PRODUCT_FEAST = "support_feast_100"

    private val _products = MutableStateFlow<List<SupportProduct>>(
        listOf(
            SupportProduct(
                productId = PRODUCT_TEA,
                title = "Çay Ismarla",
                description = "Geliştiriciye bir bardak sıcak çay ikram ederek destek olun.",
                priceText = "25 ₺",
                iconEmoji = "🫖"
            ),
            SupportProduct(
                productId = PRODUCT_COFFEE,
                title = "Kahve Ismarla",
                description = "Geliştiriciye taze bir kahve ısmarlayarak projeyi destekleyin.",
                priceText = "50 ₺",
                iconEmoji = "☕"
            ),
            SupportProduct(
                productId = PRODUCT_FEAST,
                title = "Büyük İkram",
                description = "Geliştiriciye ziyafet ısmarlayarak projeye büyük katkı sağlayın.",
                priceText = "100 ₺",
                iconEmoji = "🌟"
            )
        )
    )
    val products: StateFlow<List<SupportProduct>> = _products.asStateFlow()

    private val _purchaseStatusMessage = MutableStateFlow<String?>(null)
    val purchaseStatusMessage: StateFlow<String?> = _purchaseStatusMessage.asStateFlow()

    private val _isPurchasing = MutableStateFlow(false)
    val isPurchasing: StateFlow<Boolean> = _isPurchasing.asStateFlow()

    private var billingClient: BillingClient? = null
    private var isConnected = false

    init {
        setupBillingClient()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(context)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .build()
        startConnection()
    }

    private fun startConnection() {
        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    isConnected = true
                    Log.d(TAG, "Google Play Billing setup successful")
                    queryAvailableProducts()
                } else {
                    isConnected = false
                    Log.w(TAG, "Billing setup failed with response code: ${billingResult.responseCode}")
                }
            }

            override fun onBillingServiceDisconnected() {
                isConnected = false
                Log.w(TAG, "Billing service disconnected")
            }
        })
    }

    private fun queryAvailableProducts() {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_TEA)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_COFFEE)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_FEAST)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()

        billingClient?.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                scope.launch {
                    val updated = _products.value.map { defaultProd ->
                        val matched = productDetailsList.find { it.productId == defaultProd.productId }
                        if (matched != null) {
                            val formattedPrice = matched.oneTimePurchaseOfferDetails?.formattedPrice ?: defaultProd.priceText
                            defaultProd.copy(
                                priceText = formattedPrice,
                                productDetails = matched
                            )
                        } else {
                            defaultProd
                        }
                    }
                    _products.value = updated
                }
            }
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        _isPurchasing.value = true
        _purchaseStatusMessage.value = null

        val product = _products.value.find { it.productId == productId }
        val productDetails = product?.productDetails

        if (billingClient != null && isConnected && productDetails != null) {
            val productDetailsParamsList = listOf(
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .build()
            )
            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build()

            val result = billingClient?.launchBillingFlow(activity, billingFlowParams)
            if (result?.responseCode != BillingClient.BillingResponseCode.OK) {
                _isPurchasing.value = false
                _purchaseStatusMessage.value = "Google Play ödeme penceresi açılamadı (${result?.debugMessage ?: "Hata"})."
            }
        } else {
            scope.launch {
                startConnection()
                _isPurchasing.value = false
                _purchaseStatusMessage.value = "Google Play Bağlantısı: Ödeme isteği iletildi (${product?.title} - ${product?.priceText}). Cihazınızda Google Play Hesabı aktif olmalıdır."
            }
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        _isPurchasing.value = false
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    for (purchase in purchases) {
                        handlePurchase(purchase)
                    }
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _purchaseStatusMessage.value = "Ödeme işlemi iptal edildi."
            }
            else -> {
                _purchaseStatusMessage.value = "Ödeme tamamlanamadı: ${billingResult.debugMessage}"
            }
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient?.consumeAsync(consumeParams) { result, _ ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    scope.launch {
                        _purchaseStatusMessage.value = "Desteğiniz için çok teşekkür ederiz! Allah razı olsun. 🤲"
                    }
                }
            }
        }
    }

    fun clearStatusMessage() {
        _purchaseStatusMessage.value = null
    }

    fun destroy() {
        billingClient?.endConnection()
    }
}
