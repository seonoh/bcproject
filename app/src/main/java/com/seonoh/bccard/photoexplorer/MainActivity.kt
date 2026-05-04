package com.seonoh.bccard.photoexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.seonoh.bccard.photoexplorer.ui.list.PhotoListScreen
import com.seonoh.bccard.photoexplorer.ui.list.SamplePhotos
import com.seonoh.bccard.photoexplorer.ui.theme.SeonohbcprojectTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeonohbcprojectTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PhotoListScreen(
                        photos = SamplePhotos.list,
                        onPhotoClick = {},
                        onFavoriteToggle = {},
                        onFavoritesClick = {},
                    )
                }
            }
        }
    }
}
