package com.nhoeller.manypixels.detail.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun DetailScreenRoot(
    imageUrl: String,
    modifier: Modifier = Modifier
) {
    Text("this is where the picture is going to be shown in detail: $imageUrl")
}