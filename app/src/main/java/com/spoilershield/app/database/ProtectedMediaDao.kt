
package com.spoilershield.app.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProtectedMediaDao {

    // Obtener todas las películas y series
    @Query("SELECT * FROM protected_media ORDER BY createdAt DESC")
    fun getAllMedia(): Flow<List<ProtectedMediaEntity>>

    // Obtener solamente los contenidos protegidos
    @Query("SELECT * FROM protected_media WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getActiveMedia(): Flow<List<ProtectedMediaEntity>>

    // Buscar un contenido por identificador
    @Query("SELECT * FROM protected_media WHERE id = :mediaId")
    suspend fun getMediaById(mediaId: Int): ProtectedMediaEntity?

    // Obtener contenidos que todavía no tienen título original
    @Query("""
        SELECT * FROM protected_media
        WHERE originalTitle IS NULL
        AND tmdbId IS NOT NULL
    """)
    suspend fun getMediaWithoutOriginalTitle(): List<ProtectedMediaEntity>

    // Actualizar únicamente el título original
    @Query("""
        UPDATE protected_media
        SET originalTitle = :originalTitle
        WHERE id = :mediaId
    """)
    suspend fun updateOriginalTitle(
        mediaId: Int,
        originalTitle: String
    )

    // Insertar una película o serie
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedia(media: ProtectedMediaEntity)

    // Actualizar una película o serie completa
    @Update
    suspend fun updateMedia(media: ProtectedMediaEntity)

    // Eliminar contenido
    @Delete
    suspend fun deleteMedia(media: ProtectedMediaEntity)

    // Activar o desactivar la protección
    @Query("UPDATE protected_media SET isActive = :active WHERE id = :mediaId")
    suspend fun updateProtectionStatus(
        mediaId: Int,
        active: Boolean
    )
}
