
package com.spoilershield.app.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "protected_media")
data class ProtectedMediaEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val originalTitle: String? = null,

    // Nombres alternativos almacenados como JSON
    val alternativeTitles: String? = null,

    val mediaType: String,

    val tmdbId: Int? = null,

    val isActive: Boolean = true,

    val createdAt: Long = System.currentTimeMillis()
)
