package com.pappad.biosyncx.api

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import okhttp3.ConnectionSpec
import okhttp3.Protocol

object ApiClient {

    private const val TAG = "ApiClient"

    interface ApiService {
        @POST("api/predict/{username}")
        fun getPrediction(
            @Path("username") username: String,
            @Header("X-API-Key") apiKey: String
        ): Call<ApiResponse>
    }

    private const val BASE_URL = "http://15.207.247.120:5000/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Build a more resilient OkHttpClient
    private val okHttpClient by lazy {
        OkHttpClient.Builder().apply {
            // Logging
            addInterceptor(loggingInterceptor)

            // Connection timeouts
            connectTimeout(60, TimeUnit.SECONDS)
            readTimeout(60, TimeUnit.SECONDS)
            writeTimeout(60, TimeUnit.SECONDS)

            // Connection pooling settings
            connectionPool(okhttp3.ConnectionPool(0, 1, TimeUnit.SECONDS)) // Disable connection pooling

            // Retry logic
            retryOnConnectionFailure(true)

            // Protocol settings
            protocols(listOf(Protocol.HTTP_1_1)) // Force HTTP/1.1 only

            // Add connection specs for TLS negotiation
            connectionSpecs(listOf(
                ConnectionSpec.CLEARTEXT, // For HTTP
                ConnectionSpec.MODERN_TLS,
                ConnectionSpec.COMPATIBLE_TLS
            ))
        }.build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val api by lazy { retrofit.create(ApiService::class.java) }

    fun fetchPrediction(username: String, apiKey: String, callback: (ApiResponse?) -> Unit) {
        Log.d(TAG, "Starting API call for username: $username")

        // Create a fresh call
        val call = api.getPrediction(username, apiKey)

        // Add error handling and retry logic
        executeWithRetry(call, 3, 1000L) { success, response, error ->
            if (success && response != null) {
                Log.d(TAG, "API call successful")
                callback(response)
            } else {
                Log.e(TAG, "API call failed: ${error ?: "Unknown error"}")
                callback(null)
            }
        }
    }

    // Helper function for retry logic
    private fun executeWithRetry(
        call: Call<ApiResponse>,
        maxRetries: Int,
        delayMs: Long,
        currentRetry: Int = 0,
        callback: (Boolean, ApiResponse?, String?) -> Unit
    ) {
        if (currentRetry >= maxRetries) {
            callback(false, null, "Max retries exceeded")
            return
        }

        // Clone the call for each attempt - this is important!
        val callClone = call.clone()

        callClone.enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    callback(true, response.body(), null)
                } else {
                    val errorMsg = "HTTP ${response.code()}: ${response.message()}"
                    Log.e(TAG, "API error: $errorMsg")

                    // Retry server errors (500s) but not client errors (400s)
                    if (response.code() >= 500 && currentRetry < maxRetries - 1) {
                        retryAfterDelay(call, maxRetries, delayMs, currentRetry, callback)
                    } else {
                        callback(false, null, errorMsg)
                    }
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                Log.e(TAG, "Network failure", t)

                // For "Unexpected end of stream" and other network errors, retry
                if (currentRetry < maxRetries - 1) {
                    Log.d(TAG, "Retrying after failure (${currentRetry + 1}/$maxRetries)")
                    retryAfterDelay(call, maxRetries, delayMs, currentRetry, callback)
                } else {
                    callback(false, null, t.message ?: "Network error")
                }
            }
        })
    }

    private fun retryAfterDelay(
        call: Call<ApiResponse>,
        maxRetries: Int,
        delayMs: Long,
        currentRetry: Int,
        callback: (Boolean, ApiResponse?, String?) -> Unit
    ) {
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            Log.d(TAG, "Executing retry ${currentRetry + 1}/$maxRetries")
            executeWithRetry(call, maxRetries, delayMs, currentRetry + 1, callback)
        }, delayMs * (currentRetry + 1)) // Exponential backoff
    }
}