package com.nhoeller.manypixels.search.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nhoeller.manypixels.R
import com.nhoeller.manypixels.search.presentation.components.SearchBar
import com.nhoeller.manypixels.ui.theme.ManyPixelsTheme

@Composable
fun SearchListScreenRoot(
    viewModel: SearchScreenViewModel,
    onRecordClick: (String, String?) -> Unit,
    modifier: Modifier = Modifier.Companion,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        action = { action ->
            when (action) {
                is SearchScreenAction.OnRecordClicked -> {
                    onRecordClick(
                        action.resourceUrl,
                        action.coverUrl
                    )
                }

                else -> Unit
            }
            viewModel.onAction(action)
        },
        modifier = modifier
    )
}

@Composable
fun SearchScreen(
    state: SearchScreenState,
    action: (SearchScreenAction) -> Unit,
    modifier: Modifier = Modifier.Companion,
) {
    Surface {
        Column(
            horizontalAlignment = Alignment.Companion.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)

        ) {
            SearchBar(
                searchQuery = state.searchQuery,
                onValueChange = { query ->
                    action(SearchScreenAction.OnSearchQueryChanged(query))
                }
            )
            if (state.isLoading) {
                Box(
                    modifier = Modifier.Companion
                        .fillMaxSize(),
                    contentAlignment = Alignment.Companion.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                when {
                    state.errorMessage != null -> {
                        Text(
                            text = state.errorMessage.asString(),
                            textAlign = TextAlign.Companion.Center,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    state.searchResult.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.empty_search_result),
                            textAlign = TextAlign.Companion.Center,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                    }

                    else -> {
                        LazyColumn(
                            state = rememberLazyListState(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.searchResult, key = { it }) {
//                                RecordItem(
//                                    recordUi = it,
//                                    onRecordClick = { recordUi ->
//                                        Log.d("SearchScreen", "SearchScreen: clicked $recordUi")
//                                        action(
//                                            SearchScreenAction.OnRecordClicked(
//                                                recordUi.resourceUrl,
//                                                recordUi.imageUrl
//                                            )
//                                        )
//                                    }
//                                )
                            }
                        }
                    }

                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SearchScreenPreview() {
    ManyPixelsTheme {
        SearchScreen(
            state = SearchScreenState(
                searchQuery = "Yukimi",
                searchResult = searchResult
            ),
            action = {}
        )
    }
}