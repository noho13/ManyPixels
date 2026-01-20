package com.nhoeller.manypixels.core.data.networking.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageDto(
    @SerialName("id") val id: String,
    @SerialName("slug") val slug: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("width") val width: Int,
    @SerialName("height") val height: Int,
    @SerialName("description") val description: String? = "no description",
    @SerialName("urls") val urls: Urls,
)

@Serializable
data class Urls(
    @SerialName("raw") val raw: String,
    @SerialName("full") val full: String,
    @SerialName("regular") val regular: String,
    @SerialName("small") val small: String,
)
