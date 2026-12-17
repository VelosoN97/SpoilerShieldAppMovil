
package com.spoilershield.app.repository

import com.spoilershield.app.database.ProtectedMediaDao
import com.spoilershield.app.database.ProtectedMediaEntity
import kotlinx.coroutines.flow.Flow

class ProtectedMediaRepository(
    private val protectedMediaDao: ProtectedMediaDao
) {

    // Obtener todas las películas y series
    fun getAllMedia(): Flow<List<ProtectedMediaEntity>> {
        return protectedMediaDao.getAllMedia()
    }

    // Obtener solamente los contenidos protegidos
    fun getActiveMedia(): Flow<List<ProtectedMediaEntity>> {
        return protectedMediaDao.getActiveMedia()
    }

    // Buscar contenido por identificador
    suspend fun getMediaById(
        mediaId: Int
    ): ProtectedMediaEntity? {
        return protectedMediaDao.getMediaById(mediaId)
    }

    // Obtener contenidos sin título original
    suspend fun getMediaWithoutOriginalTitle(): List<ProtectedMediaEntity> {
        return protectedMediaDao.getMediaWithoutOriginalTitle()
    }

    // Actualizar únicamente el título original
    suspend fun updateOriginalTitle(
        mediaId: Int,
        originalTitle: String
    ) {
        protectedMediaDao.updateOriginalTitle(
            mediaId,
            originalTitle
        )
    }

    // Registrar una película o serie
    suspend fun insertMedia(
        media: ProtectedMediaEntity
    ) {
        protectedMediaDao.insertMedia(media)
    }

    // Actualizar información completa
    suspend fun updateMedia(
        media: ProtectedMediaEntity
    ) {
        protectedMediaDao.updateMedia(media)
    }

    // Eliminar contenido
    suspend fun deleteMedia(
        media: ProtectedMediaEntity
    ) {
        protectedMediaDao.deleteMedia(media)
    }

    // Activar o desactivar protección
    suspend fun updateProtectionStatus(
        mediaId: Int,
        active: Boolean
    ) {
        protectedMediaDao.updateProtectionStatus(
            mediaId,
            active
        )
    }
}
