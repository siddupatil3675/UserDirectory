package com.example.presentation.ui.userlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.core.model.User
import com.example.design.components.ErrorView
import com.example.design.components.LoadingView
import com.example.design.components.UserAvatar
import com.example.design.components.UserDirectoryTopAppBar
import com.example.design.theme.UserDirectoryTheme
import com.example.presentation.ui.UiState

@Composable
fun UserListScreen(
    onUserClick: (Int) -> Unit,
    viewModel: UserListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    UserListContent(
        uiState = uiState,
        onUserClick = onUserClick,
        onRefresh = viewModel::refresh
    )
}

@Composable
private fun UserListContent(
    uiState: UiState<List<User>>,
    onUserClick: (Int) -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            UserDirectoryTopAppBar(
                title = "User Directory",
                showBackButton = false
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is UiState.Loading -> LoadingView(
                    modifier = Modifier.fillMaxSize()
                )

                is UiState.Error -> ErrorView(
                    message = uiState.message,
                    modifier = Modifier.fillMaxSize(),
                    onRetry = onRefresh,
                )

                is UiState.Success -> {
                    if (uiState.data.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "No users found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(uiState.data, key = { it.id }) { user ->
                                UserListItem(user = user, onClick = { onUserClick(user.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserListItem(user: User, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(
                photoUrl = user.photoUrl,
                contentDescription = "Profile picture of ${user.name}",
                size = 56.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (user.company.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = user.company,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }
    }
}
class UserPreviewProvider : PreviewParameterProvider<User> {
    override val values = sequenceOf(
        User(
            id = 1,
            name = "John Doe",
            email = "john.doe@example.com",
            phone = "123-456-7890",
            company = "Tech Solutions Inc.",
            username = "johndoe",
            address = "123 Main St",
            zip = "12345",
            state = "CA",
            country = "USA",
            photoUrl = "https://i.pravatar.cc/150?img=1"
        ),
        User(
            id = 2,
            name = "Jane Smith",
            email = "jane@example.com",
            phone = "",
            company = "Microsoft",
            username = "janesmith",
            address = "",
            zip = "",
            state = "",
            country = "",
            photoUrl = ""
        )
    )
}

class UserListUiStateProvider : PreviewParameterProvider<UiState<List<User>>> {
    private val users = UserPreviewProvider().values.toList()

    override val values = sequenceOf(
        UiState.Loading,
        UiState.Success(users),
        UiState.Error("Failed to load users")
    )
}

@Preview(showBackground = true)
@Composable
private fun UserListItemPreview(
    @PreviewParameter(UserPreviewProvider::class) user: User
) {
    UserDirectoryTheme {
        UserListItem(user = user, onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun UserListContentPreview(
    @PreviewParameter(UserListUiStateProvider::class) uiState: UiState<List<User>>
) {
    UserDirectoryTheme {
        UserListContent(uiState = uiState, onUserClick = {}, onRefresh = {})
    }
}


