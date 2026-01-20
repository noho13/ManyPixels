package com.nhoeller.manypixels.search.presentation

sealed interface SearchScreenAction {
    data class OnImageClick(val resourceUrl: String) :
        SearchScreenAction

    data class OnSearchQueryChanged(val query: String) : SearchScreenAction
}