package com.nhoeller.manypixels.core.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nhoeller.manypixels.core.domain.Image

@Entity(tableName = "images")
data class ImageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int?,
    val originalId: String,
    val imageUrlRaw: String,
    val imageUrlFull: String,
    val imageUrlSmall: String,
    val description: String?,
    val topic: String,
    val page: Int,
)


