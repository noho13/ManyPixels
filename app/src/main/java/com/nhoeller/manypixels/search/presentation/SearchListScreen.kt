package com.nhoeller.manypixels.search.presentation

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.nhoeller.manypixels.search.presentation.components.ImageCard
import com.nhoeller.manypixels.search.presentation.components.SearchBar
import com.nhoeller.manypixels.search.presentation.model.ImageListItem
import com.nhoeller.manypixels.ui.theme.ManyPixelsTheme
import kotlinx.coroutines.launch

@Composable
fun SearchListScreenRoot(
    viewModel: SearchScreenViewModel = hiltViewModel(),
    onImageClick: (String) -> Unit,
    snackBarHostState: SnackbarHostState,
    modifier: Modifier = Modifier.Companion,
) {
    val images = viewModel.pagingDataFlow.collectAsLazyPagingItems()
    val query by viewModel.query.collectAsStateWithLifecycle()
    SearchScreenPaging(
        lazyPagingItems = images,
        query = query,
        action = { action ->
            when (action) {
                is SearchScreenAction.OnImageClick -> {
                    onImageClick(
                        action.resourceUrl,
                    )
                }
                else -> Unit
            }
            viewModel.onAction(action)
        },
        snackBarHostState = snackBarHostState,
        modifier = modifier,
    )
}

@Composable
fun SearchScreenPaging(
    lazyPagingItems: LazyPagingItems<ImageListItem>,
    query: String,
    action: (SearchScreenAction) -> Unit,
    snackBarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)

    ) {
        SearchBar(
            searchQuery = query,
            onValueChange = { query ->
                action(SearchScreenAction.OnSearchQueryChanged(query))
            }
        )

        LazyColumn(
            state = rememberLazyListState(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            if (lazyPagingItems.loadState.refresh == LoadState.Loading) {
                item {
                    Text(
                        text = "Waiting for items to load from the backend",
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentWidth(Alignment.CenterHorizontally)
                    )
                }
            }

            if (lazyPagingItems.loadState.refresh is LoadState.Error || lazyPagingItems.loadState.append is LoadState.Error) {
                Log.d("SearchScreen", "error state")
                val error = if (lazyPagingItems.loadState.append is LoadState.Error)
                    (lazyPagingItems.loadState.append as LoadState.Error).error
                else
                    (lazyPagingItems.loadState.refresh as LoadState.Error).error

                Log.d("SearchScreen", "error is: $error")
                scope.launch {
                    snackBarHostState.showSnackbar(
                        message = error.message ?: error.toString(),
                        duration = SnackbarDuration.Long
                    )
                }
            }

            items(count = lazyPagingItems.itemCount) { index ->
                val item = lazyPagingItems[index]
                item?.let {
                    ImageCard(
                        image = it,
                        onImageClick = { action(SearchScreenAction.OnImageClick(it)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (lazyPagingItems.loadState.append == LoadState.Loading) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentWidth(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

//@Composable
//fun SearchScreen(
//    state: SearchScreenState,
//    action: (SearchScreenAction) -> Unit,
//    modifier: Modifier = Modifier.Companion,
//) {
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.spacedBy(16.dp),
//        modifier = modifier
//            .fillMaxSize()
//            .padding(horizontal = 16.dp)
//
//    ) {
//        SearchBar(
//            searchQuery = state.searchQuery,
//            onValueChange = { query ->
//                action(SearchScreenAction.OnSearchQueryChanged(query))
//            }
//        )
//        if (state.isLoading) {
//            Box(
//                modifier = Modifier
//                    .fillMaxSize(),
//                contentAlignment = Alignment.Center
//            ) {
//                CircularProgressIndicator()
//            }
//        } else {
//            when {
//                state.errorMessage != null -> {
//                    Text(
//                        text = state.errorMessage.asString(),
//                        textAlign = TextAlign.Center,
//                        style = MaterialTheme.typography.headlineSmall,
//                        color = MaterialTheme.colorScheme.error
//                    )
//                }
//
//                state.searchResult == null -> {
//                    Text(
//                        text = stringResource(R.string.empty_search_result),
//                        textAlign = TextAlign.Center,
//                        style = MaterialTheme.typography.headlineSmall,
//                    )
//                }
//
//                else -> {
//                    LazyColumn(
//                        state = rememberLazyListState(),
//                        verticalArrangement = Arrangement.spacedBy(12.dp),
//                        modifier = Modifier.padding(vertical = 8.dp)
//                    ) {
//                        items(state.searchResult, key = { it.id }) { imageListItem ->
//                            ImageCard(
//                                image = imageListItem,
//                                onImageClick = { action(SearchScreenAction.OnImageClick(it)) },
//                                modifier = Modifier.fillMaxWidth()
//                            )
//                        }
//                    }
//                }
//
//            }
//        }
//    }
//}

@PreviewLightDark
@Composable
private fun SearchScreenPreview() {
    ManyPixelsTheme {
//        SearchScreen(
//            state = SearchScreenState(
//                searchQuery = "Yukimi",
//                searchResult = searchResult
//            ),
//            action = {}
//        )
    }
}