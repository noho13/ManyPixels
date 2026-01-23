package com.nhoeller.manypixels.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.nhoeller.manypixels.core.domain.Image
import com.nhoeller.manypixels.search.data.ImagesRemoteMediator
import com.nhoeller.manypixels.search.domain.ImageRepository
import com.nhoeller.manypixels.search.presentation.model.ImageListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

const val PAGE_SIZE = 10

@HiltViewModel
class SearchScreenViewModel @Inject constructor(
    private val repository: ImageRepository,
//    private val httpClient: HttpClient,
//    private val db: ImagesDatabase,
) : ViewModel() {

    private val _query = MutableStateFlow("Los Angeles")
    val query = _query.asStateFlow()

//    @OptIn(ExperimentalPagingApi::class)
//    val pager = Pager(
//    config = PagingConfig(
//        pageSize = PAGE_SIZE,
//        prefetchDistance = 0,
//    ),
//    pagingSourceFactory = {
//        db.getImagesDao().getImages("Barcelona")
//    },
//    remoteMediator = ImagesRemoteMediator(
//        httpClient = httpClient,
//        db = db,
//        query = "Barcelona"
//    )
//).flow.map { pagingData -> pagingData.map { it.toImageListItem() } }
//        .cachedIn(viewModelScope)
//
//    val staticPagingDataFlow: Flow<PagingData<ImageListItem>> = repository.searchForImages("Lanzarote")
//        .map { pagingData -> pagingData.map { image -> image.toImageListItem() } }
//        .cachedIn(viewModelScope)

    @OptIn(ExperimentalPagingApi::class, ExperimentalCoroutinesApi::class, FlowPreview::class)
    val pagingDataFlow: Flow<PagingData<ImageListItem>> = _query
        .filter { it.length > 2 }
        .debounce(500L)
        .flatMapLatest { newQuery ->
            repository.searchForImages(newQuery)
                .map { pagingData -> pagingData.map { image -> image.toImageListItem() } }

//            Pager(
//                config = PagingConfig(
//                    pageSize = PAGE_SIZE,
//                    prefetchDistance = 0,
//                ),
//                pagingSourceFactory = {
//                    db.getImagesDao().getImages(newQuery)
//                },
//                remoteMediator = ImagesRemoteMediator(
//                    httpClient = httpClient,
//                    db = db,
//                    query = newQuery
//                )
//            ).flow.map { pagingData -> pagingData.map { it.toImageListItem() } }
//                .cachedIn(viewModelScope)
        }.cachedIn(viewModelScope)

    fun onAction(action: SearchScreenAction) {
        when (action) {
            is SearchScreenAction.OnImageClick -> {}
            is SearchScreenAction.OnSearchQueryChanged -> {
                _query.value = action.query
            }
        }
    }

    private fun Image.toImageListItem(): ImageListItem {
        return ImageListItem(
            id = id,
            originalId = originalId,
            imageUrlSmall = imageUrlSmall,
            imageUrlFull = imageUrlFull,
            imageDescription = description ?: "no description was given"
        )
    }
}

val searchResult = (1..100).map {
    ImageListItem(
        id = it,
        originalId = "$it",
        imageUrlFull = "",
        imageUrlSmall = "",
        imageDescription = "$it image"
    )
}