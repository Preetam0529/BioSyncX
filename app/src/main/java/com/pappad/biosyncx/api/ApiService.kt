package com.pappad.biosyncx.api

import retrofit2.Call
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("api/predict/{username}")
    fun getPrediction(
        @Path("username") username: String,
        @Header("x-api-key") apiKey: String
    ): Call<ApiResponse>
}
