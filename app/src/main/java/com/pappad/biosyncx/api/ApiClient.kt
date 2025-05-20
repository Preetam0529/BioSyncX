package com.pappad.biosyncx.api

import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

object ApiClient {

    // Retrofit Interface
    interface ApiService {
        @POST("api/predict/{username}")
        fun getPrediction(
            @Path("username") username: String,
            @Header("x-api-key") apiKey: String
        ): Call<ApiResponse>
    }

    private const val BASE_URL = "http://15.207.247.120:5000"

    private val okHttpClient = OkHttpClient.Builder().build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(ApiService::class.java)

    // Call this method to perform the request
    fun fetchPrediction(username: String, apiKey: String, callback: (ApiResponse?) -> Unit) {
        val call = api.getPrediction(username, apiKey)

        call.enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    callback(response.body())  // Pass the successful response
                } else {
                    callback(null)             // Pass null on failure
                }
            }

            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                callback(null)                 // Pass null on failure
            }
        })
    }
}
