package com.nhoeller.manypixels.core.domain

import com.nhoeller.manypixels.core.data.networking.dto.Urls

data class DetailImage(
    val id: String,
    val urls: Urls,
    val user: User,
    val tags: List<Tag>,
)

data class User(
    val name: String,
    val bio: String?,
)

data class Tag(
    val type: String,
    val title: String,
)
