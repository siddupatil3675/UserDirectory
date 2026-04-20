package com.example.presentation.ui.userdetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.core.model.User
import com.example.design.components.ErrorView
import com.example.design.components.InfoRow
import com.example.design.components.LoadingView
import com.example.design.components.SectionCard
import com.example.design.components.SectionTitle
import com.example.design.components.UserAvatar
import com.example.design.components.UserDirectoryTopAppBar
import com.example.design.theme.UserDirectoryTheme
import com.example.presentation.ui.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailScreen(
    onBack: () -> Unit,
    viewModel: UserDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            UserDirectoryTopAppBar(
                title = "User Details",
                showBackButton = true,
                onBack = onBack
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = uiState) {
                is UiState.Loading -> LoadingView(
                    modifier = Modifier.fillMaxSize(),
                )

                is UiState.Error -> ErrorView(
                    message = state.message,
                    modifier = Modifier.fillMaxSize(),
                    onRetry = viewModel::retry,
                )

                is UiState.Success -> UserDetailContent(user = state.data)
            }
        }
    }
}

@Composable
private fun UserDetailContent(user: User) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        UserAvatar(
            photoUrl = user.photoUrl,
            contentDescription = "Profile picture of ${user.name}",
            size = 120.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = user.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (user.company.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = user.company,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionCard {
            SectionTitle("Contact Information")
            InfoRow(icon = Icons.Default.Email, label = "Email", value = user.email)
            if (user.phone.isNotBlank()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                InfoRow(icon = Icons.Default.Phone, label = "Phone", value = user.phone)
            }
            if (user.username.isNotBlank()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                InfoRow(icon = Icons.Default.Person, label = "Username", value = "@${user.username}")
            }
        }

        if (user.address.isNotBlank() || user.state.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            SectionCard {
                SectionTitle("Address")
                val fullAddress = buildString {
                    if (user.address.isNotBlank()) append(user.address)
                    if (user.zip.isNotBlank()) { if (isNotEmpty()) append(", "); append(user.zip) }
                    if (user.state.isNotBlank()) { if (isNotEmpty()) append(", "); append(user.state) }
                    if (user.country.isNotBlank()) { if (isNotEmpty()) append(", "); append(user.country) }
                }
                InfoRow(icon = Icons.Default.LocationOn, label = "Address", value = fullAddress)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun UserDetailContentPreview() {
    UserDirectoryTheme {
        UserDetailContent(
            user = User(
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
            )
        )
    }
}
