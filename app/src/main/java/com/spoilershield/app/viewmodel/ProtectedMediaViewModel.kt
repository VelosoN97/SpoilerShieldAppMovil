
package com.spoilershield.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spoilershield.app.database.ProtectedMediaEntity
import com.spoilershield.app.repository.ProtectedMediaRepository
import com.spoilershield.app.repository.TmdbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProtectedMediaViewModel(
    private val repository: ProtectedMediaRepository,
    private val tmdbRepository: TmdbRepository = TmdbRepository()
) : ViewModel() {

    private val _mediaList =
        MutableStateFlow<List<ProtectedMediaEntity>>(emptyList())

    val mediaList: StateFlow<List<ProtectedMediaEntity>> =
        _mediaList.asStateFlow()

    private val _isUpdatingOriginalTitles =
        MutableStateFlow(false)

    val isUpdatingOriginalTitles: StateFlow<Boolean> =
        _isUpdatingOriginalTitles.asStateFlow()

    init {
        loadMedia()
    }

    // Cargar contenidos guardados
    private fun loadMedia() {
        viewModelScope.launch {
            repository.getAllMedia().collect { media ->
                _mediaList.value = media
            }
        }
    }

    // Agregar una película o serie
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

    // Recuperar automáticamente los títulos originales pendientes
    fun synchronizeOriginalTitles() {

        if (_isUpdatingOriginalTitles.value) return

        viewModelScope.launch {

            _isUpdatingOriginalTitles.value = true

            try {

                val pendingMedia =
                    repository.getMediaWithoutOriginalTitle()

                for (media in pendingMedia) {

                    val tmdbId = media.tmdbId ?: continue

                    val result = when (
                        media.mediaType.trim().uppercase()
                    ) {

                        "MOVIE", "PELICULA", "PELÍCULA" ->
                            tmdbRepository.getMovieDetails(tmdbId)

                        "TV", "SERIE", "SERIES" ->
                            tmdbRepository.getSeriesDetails(tmdbId)

                        else -> continue
                    }

                    result.onSuccess { details ->

                        val originalTitle = details
                            .displayOriginalTitle
                            ?.trim()
                            ?.takeIf { it.isNotEmpty() }

                        if (originalTitle != null) {

                            repository.updateOriginalTitle(
                                mediaId = media.id,
                                originalTitle = originalTitle
                            )
                        }
                    }
                }

            } finally {
                _isUpdatingOriginalTitles.value = false
            }
        }
    }

    // Eliminar contenido
    fun deleteMedia(media: ProtectedMediaEntity) {
        viewModelScope.launch {
            repository.deleteMedia(media)
        }
    }

    // Activar o desactivar protección
    fun updateProtection(
        mediaId: Int,
        active: Boolean
    ) {
        viewModelScope.launch {
            repository.updateProtectionStatus(mediaId, active)
        }
    }
}
