package com.nhoeller.manypixels.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey

@Serializable
data class Detail(
    val detailImageUrl: String,
) : NavKey