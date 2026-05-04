package com.seonoh.bccard.photoexplorer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.seonoh.bccard.photoexplorer.ui.detail.PhotoDetailRoute
import com.seonoh.bccard.photoexplorer.ui.list.PhotoListRoute

@Composable
fun PhotoExplorerNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = PhotoList,
    ) {
        composable<PhotoList> {
            PhotoListRoute(
                onPhotoClick = { photoId ->
                    navController.navigate(PhotoDetail(photoId))
                },
                onFavoritesClick = {},
            )
        }
        composable<PhotoDetail> {
            PhotoDetailRoute(
                onBack = navController::popBackStack,
            )
        }
    }
}
