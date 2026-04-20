package com.example.presentation

import app.cash.turbine.test
import com.example.core.model.UserRepository
import com.example.core.model.User
import com.example.presentation.ui.UiState
import com.example.presentation.ui.userlist.UserListViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class UserListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: UserRepository
    private lateinit var viewModel: UserListViewModel

    private fun makeUser(id: Int) = User(
        id = id,
        name = "User$id",
        email = "user$id@test.com",
        phone = "123",
        company = "Company",
        username = "user$id",
        address = "123 St",
        zip = "00000",
        state = "CA",
        country = "US",
        photoUrl = "url"
    )

    private val fakeUsers = listOf(makeUser(1), makeUser(2), makeUser(3))

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // SUCCESS FLOW
    @Test
    fun `uiState emits Loading then Success`() = runTest {
        every { repository.getUsers() } returns flow { emit(fakeUsers) }

        viewModel = UserListViewModel(repository)

        viewModel.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val success = awaitItem()
            assertTrue(success is UiState.Success)
            assertEquals(3, (success as UiState.Success).data.size)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // ERROR FLOW
    @Test
    fun `uiState emits Error when repository throws`() = runTest {
        every { repository.getUsers() } returns flow {
            throw IOException("No internet")
        }

        viewModel = UserListViewModel(repository)

        viewModel.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val error = awaitItem()
            assertTrue(error is UiState.Error)
            assertTrue((error as UiState.Error).message.contains("wrong", true))

            cancelAndIgnoreRemainingEvents()
        }
    }

    // RETRY FLOW
    @Test
    fun `retry emits Success after initial Error`() = runTest {
        every { repository.getUsers() } returnsMany listOf(
            flow { throw IOException() },
            flow { emit(fakeUsers) }
        )

        viewModel = UserListViewModel(repository)

        viewModel.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val error = awaitItem()
            assertTrue(error is UiState.Error)

            // trigger retry
            viewModel.refresh()

            val loading = awaitItem()
            assertTrue(loading is UiState.Loading)

            val success = awaitItem()
            assertTrue(success is UiState.Success)
            assertEquals(3, (success as UiState.Success).data.size)

            cancelAndIgnoreRemainingEvents()
        }
    }
}