package com.nhoeller.manypixels.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.nhoeller.manypixels.detail.presentation.DetailScreenRoot
import com.nhoeller.manypixels.search.presentation.SearchListScreenRoot

@Composable
fun ManyPixelsApp() {
    val backStack = rememberNavBackStack(Home)
    Scaffold { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<Home> {
                    SearchListScreenRoot(
                        viewModel = hiltViewModel(),
                        onImageClick = { imageUrl -> backStack.add(Detail(imageUrl)) },

                        )
                }
                entry<Detail> { navKey ->
                    DetailScreenRoot(
                        modifier = Modifier.padding(innerPadding),
                        imageId = navKey.detailImageUrl,
                        viewModel = hiltViewModel()
                    )
                }
            }
        )
    }
}
