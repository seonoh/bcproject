package com.seonoh.bccard.photoexplorer.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.ui.list.component.PhotoCard
import com.seonoh.bccard.photoexplorer.ui.theme.SeonohbcprojectTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoListScreen(
    photos: List<Photo>,
    onPhotoClick: (String) -> Unit,
    onFavoriteToggle: (Photo) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Unsplash Photos") },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "좋아요 목록",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            items(items = photos, key = { it.id }) { photo ->
                PhotoCard(
                    photo = photo,
                    isFavorite = false,
                    onClick = { onPhotoClick(photo.id) },
                    onFavoriteToggle = { onFavoriteToggle(photo) },
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PhotoListScreenPreview() {
    SeonohbcprojectTheme {
        PhotoListScreen(
            photos = SamplePhotos.list,
            onPhotoClick = {},
            onFavoriteToggle = {},
            onFavoritesClick = {},
        )
    }
}
