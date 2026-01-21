package com.nhoeller.manypixels.search.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nhoeller.manypixels.search.presentation.model.ImageListItem
import com.nhoeller.manypixels.ui.theme.ManyPixelsTheme

@Composable
fun ImageCard(
    image: ImageListItem,
    onImageClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.size(200.dp),
        onClick = { onImageClick(image.originalId) }
    ) {
        AsyncImage(
            model = image.imageUrlSmall,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
private fun ImageCardPreview() {
    ManyPixelsTheme {
        ImageCard(
            image = ImageListItem(
                id = 1,
                originalId = "some Id",
                imageUrlSmall = "",
                imageUrlFull = "",
                imageDescription = "this is a description with a very long text," +
                        "this is a description with a very long text," +
                        "this is a description with a very long text"
            ),
            onImageClick = {}
        )
    }
}