package com.nhoeller.manypixels.search.presentation

import com.nhoeller.manypixels.core.presentation.utils.UiText

data class SearchScreenState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val searchResult: List<String> = emptyList(),
    val errorMessage: UiText? = null,
)
