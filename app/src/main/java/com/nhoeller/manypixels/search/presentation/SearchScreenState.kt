package com.nhoeller.manypixels.search.presentation

import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.core.presentation.utils.UiText

data class SearchScreenState(
    val isLoading: Boolean = false,
    val searchQuery: String = "Ortler",
    val searchResult: List<Image> = emptyList(),
    val errorMessage: UiText? = null,
)
