package com.nhoeller.manypixels.search.presentation

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.nhoeller.manypixels.R
import com.nhoeller.manypixels.search.presentation.components.ImageCard
import com.nhoeller.manypixels.search.presentation.components.SearchBar
import com.nhoeller.manypixels.search.presentation.model.ImageListItem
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
                        action.imageId,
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
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val isScrolling by remember {
        derivedStateOf {
            Log.d("Search", "in derivedState: ${listState.isScrollInProgress}")
            listState.isScrollInProgress
        }
    }

    if (isScrolling) {
        keyboardController?.hide()
    }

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
            state = listState,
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
                val error = if (lazyPagingItems.loadState.append is LoadState.Error)
                    (lazyPagingItems.loadState.append as LoadState.Error).error
                else
                    (lazyPagingItems.loadState.refresh as LoadState.Error).error
                keyboardController?.hide()
                scope.launch {
                    snackBarHostState.showSnackbar(
                        message = error.message ?: error.toString(),
                        duration = SnackbarDuration.Long
                    )
                }
            }
            if (lazyPagingItems.itemCount == 0) {
                item {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.empty_search_result))
                    }
                }
            } else {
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
