package com.spoilershield.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.spoilershield.app.repository.ProtectedMediaRepository

class ViewModelFactory(
    private val repository: ProtectedMediaRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                ProtectedMediaViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return ProtectedMediaViewModel(repository) as T
        }
        throw IllegalArgumentException(
            "ViewModel desconocido: ${modelClass.name}"
        )
    }
}