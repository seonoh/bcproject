package com.seonoh.bccard.photoexplorer.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.seonoh.bccard.photoexplorer.core.network.ApiErrorMapper
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.ui.common.DoubleBackToExit
import com.seonoh.bccard.photoexplorer.ui.list.component.PhotoCard
import com.seonoh.bccard.photoexplorer.ui.theme.SeonohbcprojectTheme
import kotlinx.coroutines.flow.flowOf

@Composable
fun PhotoListRoute(
    onPhotoClick: (String) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PhotoListViewModel = hiltViewModel(),
) {
    val photos = viewModel.photos.collectAsLazyPagingItems()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    DoubleBackToExit()
    PhotoListScreen(
        photos = photos,
        favoriteIds = favoriteIds,
        onPhotoClick = onPhotoClick,
        onFavoriteToggle = viewModel::toggleFavorite,
        onFavoritesClick = onFavoritesClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoListScreen(
    photos: LazyPagingItems<Photo>,
    favoriteIds: Set<String>,
    onPhotoClick: (String) -> Unit,
    onFavoriteToggle: (Photo) -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Unsplash Explorer") },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favorite Photos",
                            tint = Color.Red,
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
            when (val refresh = photos.loadState.refresh) {
                is LoadState.Loading -> LoadingView()
                is LoadState.Error -> ErrorView(
                    message = ApiErrorMapper.toUserMessage(refresh.error),
                    onRetry = { photos.retry() },
                )
                is LoadState.NotLoading -> PhotoGrid(
                    photos = photos,
                    favoriteIds = favoriteIds,
                    onPhotoClick = onPhotoClick,
                    onFavoriteToggle = onFavoriteToggle,
                )
            }
        }
    }
}

@Composable
private fun PhotoGrid(
    photos: LazyPagingItems<Photo>,
    favoriteIds: Set<String>,
    onPhotoClick: (String) -> Unit,
    onFavoriteToggle: (Photo) -> Unit,
) {
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalItemSpacing = 4.dp,
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            count = photos.itemCount,
            key = photos.itemKey { it.id },
            contentType = photos.itemContentType { "Photo" },
        ) { index ->
            val photo = photos[index] ?: return@items
            PhotoCard(
                photo = photo,
                isFavorite = favoriteIds.contains(photo.id),
                onClick = { onPhotoClick(photo.id) },
                onFavoriteToggle = { onFavoriteToggle(photo) },
            )
        }

        when (val append = photos.loadState.append) {
            is LoadState.Loading -> item(span = StaggeredGridItemSpan.FullLine) {
                LoadingFooter()
            }
            is LoadState.Error -> item(span = StaggeredGridItemSpan.FullLine) {
                AppendErrorFooter(
                    message = ApiErrorMapper.toUserMessage(append.error),
                    onRetry = { photos.retry() },
                )
            }
            is LoadState.NotLoading -> Unit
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
private fun LoadingFooter() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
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

@Composable
private fun AppendErrorFooter(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) {
            Text("다시 시도")
        }
    }
}

//테스트 데이터 추후 제거 필요.
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PhotoListScreenPreview() {
    val items = flowOf(PagingData.from(SamplePhotos.list)).collectAsLazyPagingItems()
    SeonohbcprojectTheme {
        PhotoListScreen(
            photos = items,
            favoriteIds = setOf(SamplePhotos.list[2].id),
            onPhotoClick = {},
            onFavoriteToggle = {},
            onFavoritesClick = {},
        )
    }
}
