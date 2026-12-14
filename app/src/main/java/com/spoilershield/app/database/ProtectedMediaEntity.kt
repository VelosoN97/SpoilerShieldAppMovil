package com.spoilershield.app.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "protected_media")
data class ProtectedMediaEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    //peliculas o series
    val mediaType: String,

    //indica si la protección está activada
    val isActive: Boolean = true,

    //fecha de registro
    val createdAt: Long = System.currentTimeMillis()
)