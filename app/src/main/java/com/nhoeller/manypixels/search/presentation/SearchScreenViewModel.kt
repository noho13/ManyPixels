package com.nhoeller.manypixels.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.nhoeller.manypixels.core.data.database.ImagesDatabase
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.core.domain.utils.onError
import com.nhoeller.manypixels.core.domain.utils.onSuccess
import com.nhoeller.manypixels.core.presentation.utils.toUiText
import com.nhoeller.manypixels.search.data.ImagesRemoteMediator
import com.nhoeller.manypixels.search.presentation.model.ImageListItem
import com.nhoeller.manypixels.search.presentation.model.toImageListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import io.ktor.client.HttpClient
import jakarta.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val PAGE_SIZE = 20

@HiltViewModel
class SearchScreenViewModel @Inject constructor(
    private val httpClient: HttpClient,
    private val db: ImagesDatabase,
) : ViewModel() {

    private var searchJob: Job? = null
    private var cachedRecords: List<ImageListItem> = emptyList()

    private val _state = MutableStateFlow(SearchScreenState())
    val state = _state
        .onStart {
            observeSearchQuery()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            _state.value
        )

    fun onAction(action: SearchScreenAction) {
        when (action) {
            is SearchScreenAction.OnImageClick -> {}
            is SearchScreenAction.OnSearchQueryChanged -> {
                _state.update {
                    it.copy(searchQuery = action.query)
                }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearchQuery() {
        state
            .map { it.searchQuery }
            .distinctUntilChanged()
            .debounce(500L)
            .onEach { query ->
                when {
                    query.isBlank() -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                searchResult = cachedRecords
                            )
                        }
                    }

                    query.length > 2 -> {
//                        searchJob?.cancel()
//                        searchJob = searchImages(query)
                        getImagesForTopic(query)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    @OptIn(ExperimentalPagingApi::class)
    fun getImagesForTopic(query: String): Flow<PagingData<Image>> =
        Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                prefetchDistance = 10,
                initialLoadSize = PAGE_SIZE,
            ),
            pagingSourceFactory = {
                db.getImagesDao().getImages()
            },
            remoteMediator = ImagesRemoteMediator(
                httpClient = httpClient,
                db = db,
                query = query
            )
        ).flow

//    private fun searchImages(query: String) = viewModelScope.launch {
//        _state.update {
//            it.copy(isLoading = true)
//        }
//        dataSource.searchForImages(query)
//            .onSuccess { searchResult ->
//                _state.update {
//                    it.copy(
//                        isLoading = false,
//                        errorMessage = null,
//                        searchResult = searchResult.map {
//                            it.toImageListItem()
//                        }
//                    )
//                }
//            }
//            .onError { error ->
//                _state.update {
//                    it.copy(
//                        isLoading = false,
//                        errorMessage = error.toUiText()
//                    )
//                }
//            }
//    }
}

val searchResult = (1..100).map {
    ImageListItem(
        id = "$it",
        imageUrlFull = "",
        imageUrlSmall = "",
        imageDescription = "$it image"
    )
}