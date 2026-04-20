package com.example.design.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.design.theme.UserDirectoryTheme

/**
 * A circular avatar image loaded from a URL.
 *
 * @param photoUrl URL of the image to load.
 * @param contentDescription Accessibility description.
 * @param size Diameter of the avatar. Defaults to 56.dp for list items.
 */
@Composable
fun UserAvatar(
    photoUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    AsyncImage(
        model = photoUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
    )
}

@Preview(showBackground = true)
@Composable
private fun UserAvatarPreview() {
    UserDirectoryTheme {
        UserAvatar(
            photoUrl = "https://i.pravatar.cc/150?img=1",
            contentDescription = "John Doe",
            size = 56.dp
        )
    }
}
