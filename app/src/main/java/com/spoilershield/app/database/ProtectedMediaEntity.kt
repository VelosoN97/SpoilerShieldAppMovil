
package com.spoilershield.app.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "protected_media")
data class ProtectedMediaEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    // Título original proporcionado por TMDb.
    val originalTitle: String? = null,

    // MOVIE o SERIES
    val mediaType: String,

    // Identificador original de TMDb.
    val tmdbId: Int? = null,

    // Indica si la protección está activada.
    val isActive: Boolean = true,

    // Fecha de registro.
    val createdAt: Long = System.currentTimeMillis()
)