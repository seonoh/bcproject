package com.seonoh.bccard.photoexplorer.ui.common

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

@Composable
fun DoubleBackToExit(
    timeoutMs: Long = 2_000L,
    message: String = "한 번 더 누르면 종료됩니다",
) {
    val context = LocalContext.current
    var lastBackPressMs by rememberSaveable { mutableLongStateOf(0L) }

    BackHandler {
        val now = System.currentTimeMillis()
        if (now - lastBackPressMs < timeoutMs) {
            (context as? Activity)?.finish()
        } else {
            lastBackPressMs = now
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
