package com.example.ronniepad.monetization

import android.app.Activity
import android.content.Context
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
import com.example.ronniepad.data.catalog.ShopCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BillingUiState(
    val connected: Boolean = false,
    val productsById: Map<String, ProductDetails> = emptyMap(),
    val statusMessage: String? = null
)

class PlayBillingManager(
    appContext: Context,
    private val onVerifiedPurchase: (productId: String, purchaseToken: String) -> Unit
) {
    private val _state = MutableStateFlow(BillingUiState())
    val state = _state.asStateFlow()

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase ->
                    handlePurchase(purchase)
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(statusMessage = "Compra cancelada.")
            }
            else -> {
                _state.value = _state.value.copy(
                    statusMessage = "Google Play Billing: ${billingResult.debugMessage.ifBlank { "no disponible en este dispositivo" }}"
                )
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .enableAutoServiceReconnection()
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            queryCatalogProducts()
            return
        }
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.value = _state.value.copy(connected = true, statusMessage = null)
                    queryCatalogProducts()
                } else {
                    _state.value = _state.value.copy(
                        connected = false,
                        statusMessage = "Play Store en modo catálogo (publica los SKUs en Play Console para compras reales)."
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.value = _state.value.copy(connected = false)
            }
        })
    }

    private fun queryCatalogProducts() {
        val products = ShopCatalog.iapPacks.map { pack ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(pack.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val map = queryResult.productDetailsList.associateBy { it.productId }
                _state.value = _state.value.copy(productsById = map)
            } else {
                Log.w(TAG, "queryProductDetails failed: ${billingResult.debugMessage}")
            }
        }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        val details = _state.value.productsById[productId]
        if (details == null) {
            _state.value = _state.value.copy(
                statusMessage = "Producto '$productId' listo para Play Console. Configura los SKUs en tu cuenta de Google Play para completar pagos reales."
            )
            return
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .build()
                )
            )
            .build()
        billingClient.launchBillingFlow(activity, flowParams)
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val productId = purchase.products.firstOrNull() ?: return
            val consumeParams = ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.consumeAsync(consumeParams) { result, _ ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    onVerifiedPurchase(productId, purchase.purchaseToken)
                }
            }
        }
    }

    fun clearMessage() {
        _state.value = _state.value.copy(statusMessage = null)
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    private companion object {
        const val TAG = "PlayBilling"
    }
}
