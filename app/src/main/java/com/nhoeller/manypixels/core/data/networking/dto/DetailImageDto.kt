package com.nhoeller.manypixels.core.data.networking.dto

import com.nhoeller.manypixels.core.domain.DetailImage
import com.nhoeller.manypixels.core.domain.Tag
import com.nhoeller.manypixels.core.domain.User
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DetailImageDto(
    @SerialName("id") val id: String,
    @SerialName("urls") val urls: Urls,
    @SerialName("user") val user: UserDto,
    @SerialName("tags") val tags: List<TagDto>,
)

@Serializable
data class UserDto(
    @SerialName("name") val name: String,
    @SerialName("bio") val bio: String?,
)

@Serializable
data class TagDto(
    @SerialName("type") val type: String,
    @SerialName("title") val title: String,
)

fun DetailImageDto.toDetailImage(): DetailImage {
    return DetailImage(
        id = id,
        urls = urls,
        user = User(name = user.name, bio = user.bio),
        tags = tags.map { Tag(it.type, it.title) }
    )
}
