
package com.spoilershield.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.spoilershield.app.database.ProtectedMediaEntity
import com.spoilershield.app.repository.ProtectedMediaRepository
import com.spoilershield.app.repository.TmdbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log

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

    private val _isUpdatingAlternativeTitles =
        MutableStateFlow(false)

    val isUpdatingAlternativeTitles: StateFlow<Boolean> =
        _isUpdatingAlternativeTitles.asStateFlow()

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
            // Sincronizar títulos alternativos después de guardar
            synchronizeAlternativeTitles()
        }
    }

    // Recuperar títulos originales pendientes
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

    // Recuperar títulos alternativos pendientes
    fun synchronizeAlternativeTitles() {

        if (_isUpdatingAlternativeTitles.value) return

        viewModelScope.launch {

            _isUpdatingAlternativeTitles.value = true

            try {

                val pendingMedia =
                    repository.getMediaWithoutAlternativeTitles()

                Log.d(
                    "SpoilerShieldAlternatives",
                    "Contenidos pendientes: ${pendingMedia.size}"
                )

                for (media in pendingMedia) {

                    val tmdbId = media.tmdbId ?: continue

                    Log.d(
                        "SpoilerShieldAlternatives",
                        "Consultando: ${media.title} | ID: $tmdbId | Tipo: ${media.mediaType}"
                    )

                    val result = when (
                        media.mediaType.trim().uppercase()
                    ) {

                        "MOVIE", "PELICULA", "PELÍCULA" ->
                            tmdbRepository.getMovieAlternativeTitles(tmdbId)

                        "TV", "SERIE", "SERIES" ->
                            tmdbRepository.getSeriesAlternativeTitles(tmdbId)

                        else -> continue
                    }

                    result.onSuccess { titles ->

                        val alternativeTitles = titles
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .distinct()

                        val jsonTitles = Gson().toJson(alternativeTitles)

                        Log.d(
                            "SpoilerShieldAlternatives",
                            "Contenido: ${media.title}"
                        )

                        Log.d(
                            "SpoilerShieldAlternatives",
                            "Alternativos encontrados: ${alternativeTitles.size}"
                        )

                        Log.d(
                            "SpoilerShieldAlternatives",
                            "Nombres: $jsonTitles"
                        )

                        repository.updateAlternativeTitles(
                            mediaId = media.id,
                            alternativeTitles = jsonTitles
                        )

                        Log.d(
                            "SpoilerShieldAlternatives",
                            "Guardado correctamente en Room: ${media.title}"
                        )

                    }.onFailure { exception ->

                        Log.e(
                            "SpoilerShieldAlternatives",
                            "Error consultando ${media.title}: ${exception.message}",
                            exception
                        )
                    }
                }

            } catch (exception: Exception) {

                Log.e(
                    "SpoilerShieldAlternatives",
                    "Error durante la sincronización: ${exception.message}",
                    exception
                )

            } finally {

                _isUpdatingAlternativeTitles.value = false

                Log.d(
                    "SpoilerShieldAlternatives",
                    "Sincronización de títulos alternativos finalizada"
                )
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
