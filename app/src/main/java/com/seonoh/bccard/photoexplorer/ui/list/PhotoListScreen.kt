package com.seonoh.bccard.photoexplorer.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.ui.list.component.PhotoCard
import com.seonoh.bccard.photoexplorer.ui.theme.SeonohbcprojectTheme

@Composable
fun PhotoListRoute(
    onPhotoClick: (String) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PhotoListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PhotoListScreen(
        uiState = uiState,
        onRetry = viewModel::loadPhotos,
        onPhotoClick = onPhotoClick,
        onFavoriteToggle = {},
        onFavoritesClick = onFavoritesClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoListScreen(
    uiState: PhotoListUiState,
    onRetry: () -> Unit,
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState) {
                PhotoListUiState.Loading -> LoadingView()
                is PhotoListUiState.Success -> PhotoGrid(
                    photos = uiState.photos,
                    onPhotoClick = onPhotoClick,
                    onFavoriteToggle = onFavoriteToggle,
                )
                is PhotoListUiState.Error -> ErrorView(
                    message = uiState.message,
                    onRetry = onRetry,
                )
            }
        }
    }
}

@Composable
private fun PhotoGrid(
    photos: List<Photo>,
    onPhotoClick: (String) -> Unit,
    onFavoriteToggle: (Photo) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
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

@Composable
private fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 16.dp)) {
            Text("다시 시도")
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PhotoListScreenSuccessPreview() {
    SeonohbcprojectTheme {
        PhotoListScreen(
            uiState = PhotoListUiState.Success(SamplePhotos.list),
            onRetry = {},
            onPhotoClick = {},
            onFavoriteToggle = {},
            onFavoritesClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PhotoListScreenLoadingPreview() {
    SeonohbcprojectTheme {
        PhotoListScreen(
            uiState = PhotoListUiState.Loading,
            onRetry = {},
            onPhotoClick = {},
            onFavoriteToggle = {},
            onFavoritesClick = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PhotoListScreenErrorPreview() {
    SeonohbcprojectTheme {
        PhotoListScreen(
            uiState = PhotoListUiState.Error("네트워크 연결을 확인해주세요"),
            onRetry = {},
            onPhotoClick = {},
            onFavoriteToggle = {},
            onFavoritesClick = {},
        )
    }
}
