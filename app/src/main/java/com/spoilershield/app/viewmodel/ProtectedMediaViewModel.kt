
package com.spoilershield.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spoilershield.app.database.ProtectedMediaEntity
import com.spoilershield.app.repository.ProtectedMediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProtectedMediaViewModel(
    private val repository: ProtectedMediaRepository
) : ViewModel() {

    private val _mediaList =
        MutableStateFlow<List<ProtectedMediaEntity>>(emptyList())

    val mediaList: StateFlow<List<ProtectedMediaEntity>> =
        _mediaList.asStateFlow()

    init {
        loadMedia()
    }

    // Cargar películas y series.
    private fun loadMedia() {
        viewModelScope.launch {
            repository.getAllMedia().collect { media ->
                _mediaList.value = media
            }
        }
    }

    // Agregar una película o serie.
    fun addMedia(
        title: String,
        mediaType: String,
        tmdbId: Int? = null,
        originalTitle: String? = null
    ) {
        if (title.isBlank()) return

        viewModelScope.launch {
            repository.insertMedia(
                ProtectedMediaEntity(
                    title = title.trim(),
                    originalTitle = originalTitle?.trim()?.takeIf {
                        it.isNotEmpty()
                    },
                    mediaType = mediaType,
                    tmdbId = tmdbId
                )
            )
        }
    }

    // Eliminar contenido.
    fun deleteMedia(media: ProtectedMediaEntity) {
        viewModelScope.launch {
            repository.deleteMedia(media)
        }
    }

    // Activar o desactivar protección.
    fun updateProtection(
        mediaId: Int,
        active: Boolean
    ) {
        viewModelScope.launch {
            repository.updateProtectionStatus(
                mediaId,
                active
            )
        }
    }
}