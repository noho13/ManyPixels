package com.nhoeller.manypixels.search.presentation

import com.nhoeller.manypixels.core.presentation.utils.UiText
import com.nhoeller.manypixels.search.presentation.model.ImageListItem

data class SearchScreenState(
    val isLoading: Boolean = false,
    val searchQuery: String = "Ortler",
    val searchResult: List<ImageListItem> = emptyList(),
    val errorMessage: UiText? = null,
)
