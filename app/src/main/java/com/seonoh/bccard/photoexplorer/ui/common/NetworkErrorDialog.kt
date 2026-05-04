package com.seonoh.bccard.photoexplorer.ui.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun NetworkErrorDialog(
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("네트워크 연결 끊김") },
        text = { Text("인터넷 연결을 확인한 뒤 다시 시도해주세요.") },
        confirmButton = {
            TextButton(onClick = onRetry) {
                Text("재시도")
            }
        },
        dismissButton = {
            TextButton(onClick = onExit) {
                Text("종료")
            }
        },
    )
}
