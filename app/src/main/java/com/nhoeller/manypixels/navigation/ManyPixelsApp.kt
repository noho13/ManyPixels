package com.nhoeller.manypixels.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.nhoeller.manypixels.detail.presentation.DetailScreenRoot
import com.nhoeller.manypixels.search.presentation.SearchListScreenRoot

@Composable
fun ManyPixelsApp() {
    val backStack = rememberSaveable { mutableStateListOf<Any>(Home) }
    Scaffold { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = { navKey ->
                when (navKey) {
                    is Home -> NavEntry(navKey) {
                        SearchListScreenRoot(
                            viewModel = hiltViewModel(),
                            onImageClick = { imageUrl -> backStack.add(Detail(imageUrl)) },

                            )
                    }
                    is Detail -> NavEntry(navKey) {
                        DetailScreenRoot(
                            modifier = Modifier.padding(innerPadding),
                            imageId = navKey.detailImageUrl,
                            viewModel = hiltViewModel()
                        )
                    }
                    else -> NavEntry(Unit) { Text("Unknown route: $navKey") }
                }
            }
        )
    }
}
