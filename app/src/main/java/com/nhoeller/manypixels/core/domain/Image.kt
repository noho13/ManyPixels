package com.nhoeller.manypixels.core.domain

data class Image(
    val id: String,
    val imageUrlRaw: String,
    val imageUrlFull: String,
    val imageUrlSmall: String,
    val description: String? = "no description available",
)