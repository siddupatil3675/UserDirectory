package com.example.design.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.example.design.theme.UserDirectoryTheme

/**
 * App-wide TopAppBar with consistent branding colors.
 *
 * @param title Title text to display.
 * @param modifier Modifier for the TopAppBar.
 * @param showBackButton Whether to show the back navigation icon.
 * @param onBack Lambda to call when the back arrow is tapped.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDirectoryTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Preview(showBackground = true, name = "No Back")
@Composable
private fun TopAppBarNoBackPreview() {
    UserDirectoryTheme {
        UserDirectoryTopAppBar(title = "User Directory")
    }
}

@Preview(showBackground = true, name = "With Back")
@Composable
private fun TopAppBarWithBackPreview() {
    UserDirectoryTheme {
        UserDirectoryTopAppBar(
            title = "User Details",
            showBackButton = true,
            onBack = {}
        )
    }
}
