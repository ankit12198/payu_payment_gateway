package com.example.payu

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.webkit.WebView
import com.payu.base.models.ErrorResponse
import com.payu.base.models.PayUPaymentParams
import com.payu.checkoutpro.PayUCheckoutPro
import com.payu.checkoutpro.models.PayUCheckoutProConfig
import com.payu.checkoutpro.utils.PayUCheckoutProConstants
import com.payu.ui.model.listeners.PayUCheckoutProListener
import com.payu.ui.model.listeners.PayUHashGenerationListener
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.*

@Composable
fun CheckoutSummaryScreen() {
    val context = LocalContext.current
    val activity = context as Activity

    val merchantKey = "oLlHpU"
    val salt = "A9dF6mZaXUBBHiHUzFXPm5035rBC4IXe"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Order Summary", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Amount: ₹1.00")
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = {
            launchPayUCheckout(activity, merchantKey, salt)
        }) {
            Text(text = "Pay Now")
        }
    }
}

private fun launchPayUCheckout(activity: Activity, key: String, salt: String) {
    val params = PayUPaymentParams.Builder()
        .setAmount("1.0")
        .setIsProduction(false)
        .setKey(key)
        .setProductInfo("Test Product")
        .setFirstName("John")
        .setEmail("ankit@gmail.com")
        .setPhone("6397932471")
        .setTransactionId("T" + System.currentTimeMillis())
        .setUserCredential("$key:ankit@gmail.com")
        .setSurl("https://cbjs.payu.in/sdk/success")
        .setFurl("https://cbjs.payu.in/sdk/failure")
        .build()

    val payUCheckoutProConfig = PayUCheckoutProConfig().apply {
    }

    PayUCheckoutPro.open(
        activity,
        params,
        payUCheckoutProConfig,
        object : PayUCheckoutProListener {
            override fun onPaymentSuccess(response: Any) {
                Toast.makeText(activity, "Payment Success", Toast.LENGTH_SHORT).show()
                Log.d("PayU", "Success: $response")
            }

            override fun onPaymentFailure(response: Any) {
                Toast.makeText(activity, "Payment Failed", Toast.LENGTH_SHORT).show()
                Log.d("PayU", "Failure: $response")
            }

            override fun onPaymentCancel(isActionByUser: Boolean) {
                Toast.makeText(activity, "Payment Cancelled", Toast.LENGTH_SHORT).show()
            }

            override fun onError(errorResponse: ErrorResponse) {
                val errorMessage = errorResponse.errorMessage
                Log.d("PayU", "Error: $errorMessage")
                Toast.makeText(activity, "Error: $errorMessage", Toast.LENGTH_SHORT).show()
            }

            override fun setWebViewProperties(webView: WebView?, bank: Any?) {
                // Optional: Customize WebView properties here
            }

            override fun generateHash(
                map: HashMap<String, String?>,
                payUHashGenerationListener: PayUHashGenerationListener
            ) {
                if (map.containsKey(PayUCheckoutProConstants.CP_HASH_STRING) &&
                    map.containsKey(PayUCheckoutProConstants.CP_HASH_NAME)
                ) {
                    val hashString = map[PayUCheckoutProConstants.CP_HASH_STRING]!!
                    val hashName = map[PayUCheckoutProConstants.CP_HASH_NAME]!!

                    val hash = calculateHash(hashString + salt)
                    val hashMap = HashMap<String, String?>()
                    hashMap[hashName] = hash
                    payUHashGenerationListener.onHashGenerated(hashMap)
                }
            }
        }
    )
}

private fun calculateHash(hashString: String): String {
    try {
        val messageDigest = MessageDigest.getInstance("SHA-512")
        messageDigest.update(hashString.toByteArray())
        val md = messageDigest.digest()
        val sb = StringBuilder()
        for (aMd in md) {
            sb.append(Integer.toString((aMd.toInt() and 0xff) + 0x100, 16).substring(1))
        }
        return sb.toString()
    } catch (e: NoSuchAlgorithmException) {
        e.printStackTrace()
    }
    return ""
}
