package com.nhoeller.manypixels.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.nhoeller.manypixels.detail.presentation.DetailScreenRoot
import com.nhoeller.manypixels.search.presentation.SearchListScreenRoot

@Composable
fun ManyPixelsApp() {
    val backStack = rememberNavBackStack(Home)
    val snackBarHostState = remember {
        SnackbarHostState()
    }
    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackBarHostState
            )
        },
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier.padding(innerPadding),
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<Home> {
                    SearchListScreenRoot(
                        onImageClick = { imageUrl -> backStack.add(Detail(imageUrl)) },
                        snackBarHostState = snackBarHostState
                    )
                }
                entry<Detail> { navKey ->
                    DetailScreenRoot(
                        imageId = navKey.detailImageUrl,
                    )
                }
            }
        )
    }
}
