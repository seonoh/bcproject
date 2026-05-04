package com.seonoh.bccard.photoexplorer.ui.list.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.seonoh.bccard.photoexplorer.domain.model.Photo
import com.seonoh.bccard.photoexplorer.ui.list.SamplePhotos
import com.seonoh.bccard.photoexplorer.ui.theme.SeonohbcprojectTheme

@Composable
fun PhotoCard(
    photo: Photo,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val aspectRatio = (photo.width.toFloat() / photo.height.toFloat()).coerceIn(0.5f, 2f)
    val placeholderColor = parseHexColor(photo.color)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(12.dp))
            .background(placeholderColor)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = photo.urls.small,
            contentDescription = photo.altDescription ?: photo.description,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth(),
        )

        IconButton(
            onClick = onFavoriteToggle,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(36.dp),
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isFavorite) "좋아요 취소" else "좋아요",
                tint = if (isFavorite) MaterialTheme.colorScheme.primary else Color.White,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.4f))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = photo.user.name ?: photo.user.username,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
            )
            Text(
                text = "♥ ${photo.likes}",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private fun parseHexColor(hex: String?): Color {
    if (hex.isNullOrBlank()) return Color.LightGray
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        Color.LightGray
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun PhotoCardPreview() {
    SeonohbcprojectTheme {
        PhotoCard(
            photo = SamplePhotos.list.first(),
            isFavorite = false,
            onClick = {},
            onFavoriteToggle = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 180)
@Composable
private fun PhotoCardFavoritePreview() {
    SeonohbcprojectTheme {
        PhotoCard(
            photo = SamplePhotos.list[2],
            isFavorite = true,
            onClick = {},
            onFavoriteToggle = {},
        )
    }
}
