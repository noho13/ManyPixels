package com.nhoeller.manypixels.core.domain

data class Image(
    val id: Int,
    val originalId: String,
    val imageUrlRaw: String,
    val imageUrlFull: String,
    val imageUrlSmall: String,
    val description: String? = "no description available",
    val topic: String,
)