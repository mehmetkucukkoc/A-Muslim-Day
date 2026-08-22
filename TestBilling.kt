import com.android.billingclient.api.*

fun test() {
    val builder = BillingFlowParams.ProductDetailsParams.newBuilder()
    // does builder have setQuantity?
    builder.setQuantity(5)
}
