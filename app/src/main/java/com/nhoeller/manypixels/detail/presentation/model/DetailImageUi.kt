package com.nhoeller.manypixels.detail.presentation.model

import com.nhoeller.manypixels.core.domain.DetailImage

data class DetailImageUi(
    val id: String,
    val userName: String,
    val bio: String?,
    val urlFull: String,
    val tags: List<Tag>,
)

data class Tag(
    val type: String,
    val title: String,
)

fun DetailImage.toDetailImageUi(): DetailImageUi {
    return DetailImageUi(
        id = id,
        urlFull = urls.full,
        userName = user.name,
        bio = user.bio,
        tags = tags.map { Tag(it.type, it.title) }
    )
}
