package com.seonoh.bccard.photoexplorer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.seonoh.bccard.photoexplorer.ui.detail.PhotoDetailScreen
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
        composable<PhotoDetail> { backStackEntry ->
            val args: PhotoDetail = backStackEntry.toRoute()
            PhotoDetailScreen(
                photoId = args.photoId,
                onBack = navController::popBackStack,
            )
        }
    }
}
