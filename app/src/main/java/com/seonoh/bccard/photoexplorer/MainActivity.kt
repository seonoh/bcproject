package com.seonoh.bccard.photoexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.seonoh.bccard.photoexplorer.ui.common.NetworkOfflineBanner
import com.seonoh.bccard.photoexplorer.ui.navigation.PhotoExplorerNavGraph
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
                    AppRoot()
                }
            }
        }
    }
}

@Composable
private fun AppRoot(
    appViewModel: AppViewModel = hiltViewModel(),
) {
    val isOnline by appViewModel.isOnline.collectAsStateWithLifecycle()
    Box(modifier = Modifier.fillMaxSize()) {
        PhotoExplorerNavGraph()
        if (!isOnline) {
            NetworkOfflineBanner(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
            )
        }
    }
}
