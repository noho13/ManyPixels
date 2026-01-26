package com.nhoeller.manypixels.search.presentation.model

data class ImageListItem(
    val id: Int,
    val originalId: String,
    val imageUrlSmall: String,
    val imageUrlFull: String,
    val imageDescription: String = "no description available",
)
