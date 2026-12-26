package com.teacherrental.data.remote

import android.app.Activity
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.teacherrental.BuildConfig
import com.teacherrental.core.common.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class RazorpayOrderResponse(
    val bookingId: String,
    val paymentId: String,
    val orderId: String,
    val amountPaise: Long,
    val currency: String,
    val keyId: String,
    val description: String
)

data class RazorpaySuccessPayload(
    val razorpayPaymentId: String,
    val razorpayOrderId: String,
    val razorpaySignature: String
)

/**
 * Bridges Razorpay's Activity-level callback (`PaymentResultWithDataListener`)
 * back to the active Compose screen / ViewModel.
 */
object RazorpayBridge {
    private var onSuccessCallback: ((RazorpaySuccessPayload) -> Unit)? = null
    private var onErrorCallback: ((Int, String) -> Unit)? = null

    fun setCallbacks(
        onSuccess: (RazorpaySuccessPayload) -> Unit,
        onError: (Int, String) -> Unit
    ) {
        onSuccessCallback = onSuccess
        onErrorCallback = onError
    }

    fun clearCallbacks() {
        onSuccessCallback = null
        onErrorCallback = null
    }

    fun dispatchSuccess(paymentId: String?, paymentData: PaymentData?) {
        val cb = onSuccessCallback
        clearCallbacks()
        val resolvedPaymentId = paymentId ?: paymentData?.paymentId.orEmpty()
        val resolvedOrderId = paymentData?.orderId.orEmpty()
        val resolvedSignature = paymentData?.signature.orEmpty()
        cb?.invoke(
            RazorpaySuccessPayload(
                razorpayPaymentId = resolvedPaymentId,
                razorpayOrderId = resolvedOrderId,
                razorpaySignature = resolvedSignature
            )
        )
    }

    fun dispatchError(code: Int, response: String?) {
        val cb = onErrorCallback
        clearCallbacks()
        val message = parseRazorpayError(response)
        cb?.invoke(code, message)
    }

    private fun parseRazorpayError(raw: String?): String {
        if (raw.isNullOrBlank()) return "Payment cancelled or failed."
        return runCatching {
            val json = JSONObject(raw)
            json.optJSONObject("error")?.optString("description")
                ?.takeIf { it.isNotBlank() }
                ?: json.optString("description").takeIf { it.isNotBlank() }
                ?: raw
        }.getOrDefault(raw)
    }
}

/**
 * Calls your free external payment backend (e.g., Vercel serverless functions in `payment-backend/`)
 * to create Razorpay orders and verify payment signatures.
 * No Firebase Blaze / Cloud Functions plan required.
 */
object RazorpayPaymentClient {

    fun isConfigured(): Boolean = BuildConfig.PAYMENT_BACKEND_URL.isNotBlank()

    private fun normalizedBaseUrl(): String = BuildConfig.PAYMENT_BACKEND_URL.trim().trimEnd('/')

    suspend fun createOrder(
        idToken: String,
        teacherId: String,
        subject: String,
        date: String,
        time: String,
        durationHours: Double
    ): AppResult<RazorpayOrderResponse> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext AppResult.Error(
                "Razorpay backend is not configured yet. Add PAYMENT_BACKEND_URL and RAZORPAY_KEY_ID in gradle.properties."
            )
        }
        try {
            val body = JSONObject().apply {
                put("teacherId", teacherId)
                put("subject", subject)
                put("date", date)
                put("time", time)
                put("durationHours", durationHours)
            }
            val responseJson = postJson(
                urlString = "${normalizedBaseUrl()}/api/create-order",
                idToken = idToken,
                body = body
            )
            val resolvedKey = responseJson.optString("keyId").ifBlank { BuildConfig.RAZORPAY_KEY_ID }
            if (resolvedKey.isBlank()) {
                return@withContext AppResult.Error("Razorpay Key ID is missing from server and gradle.properties.")
            }
            AppResult.Success(
                RazorpayOrderResponse(
                    bookingId = responseJson.getString("bookingId"),
                    paymentId = responseJson.getString("paymentId"),
                    orderId = responseJson.getString("orderId"),
                    amountPaise = responseJson.getLong("amountPaise"),
                    currency = responseJson.optString("currency", "INR"),
                    keyId = resolvedKey,
                    description = responseJson.optString("description", "Tutoring Session")
                )
            )
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Could not start payment order.", t)
        }
    }

    suspend fun verifyPayment(
        idToken: String,
        bookingId: String,
        paymentId: String,
        payload: RazorpaySuccessPayload
    ): AppResult<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext AppResult.Error("PAYMENT_BACKEND_URL is not configured.")
        }
        try {
            val body = JSONObject().apply {
                put("bookingId", bookingId)
                put("paymentId", paymentId)
                put("razorpay_order_id", payload.razorpayOrderId)
                put("razorpay_payment_id", payload.razorpayPaymentId)
                put("razorpay_signature", payload.razorpaySignature)
            }
            postJson(
                urlString = "${normalizedBaseUrl()}/api/verify-payment",
                idToken = idToken,
                body = body
            )
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error(t.message ?: "Payment verification failed.", t)
        }
    }

    fun openCheckout(
        activity: Activity,
        order: RazorpayOrderResponse,
        customerName: String,
        customerEmail: String,
        customerPhone: String
    ) {
        val checkout = Checkout()
        checkout.setKeyID(order.keyId)

        val options = JSONObject().apply {
            put("name", "TeacherRental")
            put("description", order.description)
            put("order_id", order.orderId)
            put("currency", order.currency)
            put("amount", order.amountPaise)
            put("theme", JSONObject().apply {
                put("color", "#3B5BDB")
            })
            put("prefill", JSONObject().apply {
                if (customerName.isNotBlank()) put("name", customerName)
                if (customerEmail.isNotBlank()) put("email", customerEmail)
                if (customerPhone.isNotBlank()) put("contact", customerPhone)
            })
            put("retry", JSONObject().apply {
                put("enabled", true)
                put("max_count", 2)
            })
        }

        checkout.open(activity, options)
    }

    private fun postJson(urlString: String, idToken: String, body: JSONObject): JSONObject {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 20_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $idToken")
        }

        try {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }

            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.use {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
            }.orEmpty()

            val json = runCatching { JSONObject(responseText) }.getOrNull()
            if (statusCode !in 200..299) {
                val errMsg = json?.optString("error")?.takeIf { it.isNotBlank() }
                    ?: "Server error ($statusCode). Please try again."
                throw IllegalStateException(errMsg)
            }
            return json ?: throw IllegalStateException("Invalid server response.")
        } finally {
            connection.disconnect()
        }
    }
}
