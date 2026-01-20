package com.nhoeller.manypixels

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.nhoeller.manypixels.detail.presentation.DetailScreenRoot
import com.nhoeller.manypixels.navigation.Detail
import com.nhoeller.manypixels.navigation.Home
import com.nhoeller.manypixels.search.presentation.SearchListScreenRoot
import com.nhoeller.manypixels.search.presentation.SearchScreenViewModel
import com.nhoeller.manypixels.ui.theme.ManyPixelsTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: SearchScreenViewModel by viewModels<SearchScreenViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val backStack = remember { mutableStateListOf<Any>(Home) }

            ManyPixelsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.removeLastOrNull() },
                        entryProvider = { route ->
                            when (route) {
                                is Home -> NavEntry(route) {
                                    SearchListScreenRoot(
                                        viewModel = viewModel,
                                        onImageClick = { imageUrl -> backStack.add(imageUrl) },
                                        modifier = Modifier.padding(innerPadding)
                                    )
                                }
                                is Detail -> NavEntry(route) {
                                    DetailScreenRoot(
                                        modifier = Modifier.padding(innerPadding),
                                        imageUrl = route.detailImageUrl
                                    )
                                }
                                else -> NavEntry(Unit) { Text("Unknown route: $route") }
                            }
                        }
                    )

                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ManyPixelsTheme {
        Greeting("Android")
    }
}