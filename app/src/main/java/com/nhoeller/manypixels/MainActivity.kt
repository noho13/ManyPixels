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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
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
            ManyPixelsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    SearchListScreenRoot(
                        viewModel = viewModel,
                        onImageClick = { _, _ -> },
                        modifier = Modifier.padding(innerPadding)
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