package com.pappad.biosyncx.api

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pappad.biosyncx.api.ApiResponse

class SharedViewModel : ViewModel() {

    private val _apiResponse = MutableLiveData<ApiResponse?>()
    val apiResponse: LiveData<ApiResponse?> = _apiResponse

    fun setApiResponse(response: ApiResponse) {
        _apiResponse.value = response
    }

    fun clearApiResponse() {
        _apiResponse.value = null
    }
}