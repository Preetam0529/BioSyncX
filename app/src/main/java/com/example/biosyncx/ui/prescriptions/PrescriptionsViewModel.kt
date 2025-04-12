package com.example.biosyncx.ui.prescriptions

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.biosyncx.FirestoreHelper

class PrescriptionsViewModel(
    private val firestoreHelper: FirestoreHelper,
    private val username: String
) : ViewModel() {

    private val _prescriptions = MutableLiveData<Set<String>>(setOf())
    val prescriptions: LiveData<Set<String>> = _prescriptions

    fun loadPrescriptions() {
        firestoreHelper.getUserPrescriptions(username) { prescriptionList ->
            _prescriptions.postValue(prescriptionList.toSet())
        }
    }

    fun addPrescription(uri: String) {
        val currentList = _prescriptions.value ?: setOf()
        _prescriptions.value = currentList + uri
    }

    fun removePrescription(uri: String) {
        val currentList = _prescriptions.value ?: setOf()
        _prescriptions.value = currentList - uri
    }
}

class PrescriptionsViewModelFactory(
    private val firestoreHelper: FirestoreHelper,
    private val username: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PrescriptionsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PrescriptionsViewModel(firestoreHelper, username) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
