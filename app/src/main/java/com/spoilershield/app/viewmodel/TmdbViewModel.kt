
package com.spoilershield.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spoilershield.app.network.TmdbMedia
import com.spoilershield.app.repository.TmdbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TmdbViewModel(
    private val repository: TmdbRepository = TmdbRepository()
) : ViewModel() {

    private val _searchResults =
        MutableStateFlow<List<TmdbMedia>>(emptyList())

    val searchResults: StateFlow<List<TmdbMedia>> =
        _searchResults.asStateFlow()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    fun searchMovies(query: String) {

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _errorMessage.value = null
            return
        }

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            repository.searchMovies(query.trim())
                .onSuccess { results ->
                    _searchResults.value = results
                }
                .onFailure { exception ->
                    _searchResults.value = emptyList()
                    _errorMessage.value =
                        exception.message ?: "Error al buscar películas"
                }

            _isLoading.value = false
        }
    }

    fun searchSeries(query: String) {

        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _errorMessage.value = null
            return
        }

        viewModelScope.launch {

            _isLoading.value = true
            _errorMessage.value = null

            repository.searchSeries(query.trim())
                .onSuccess { results ->
                    _searchResults.value = results
                }
                .onFailure { exception ->
                    _searchResults.value = emptyList()
                    _errorMessage.value =
                        exception.message ?: "Error al buscar series"
                }

            _isLoading.value = false
        }
    }

    fun clearResults() {
        _searchResults.value = emptyList()
        _errorMessage.value = null
        _isLoading.value = false
    }
}
