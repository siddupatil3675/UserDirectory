package com.example.presentation

import app.cash.turbine.test
import androidx.lifecycle.SavedStateHandle
import com.example.core.model.UserRepository
import com.example.core.model.User
import com.example.presentation.ui.UiState
import com.example.presentation.ui.userdetail.UserDetailViewModel
import io.mockk.every
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class UserDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: UserRepository

    private val fakeUser = User(
        id = 1,
        name = "Melany Mills",
        email = "Jettie15@yahoo.com",
        phone = "(241) 480-9151",
        company = "Jaskolski - Spencer",
        username = "Ines26",
        address = "3743 W South Street",
        zip = "97521-8808",
        state = "Alaska",
        country = "Vietnam",
        photoUrl = "https://json-server.dev/ai-profiles/55.png"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(userId: Int = 1) =
        UserDetailViewModel(
            repository,
            SavedStateHandle(mapOf("userId" to userId))
        )

    // SUCCESS CASE
    @Test
    fun `uiState emits Loading then Success`() = runTest {
        every { repository.getUserById(1) } returns flow { emit(fakeUser) }

        val vm = createViewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val success = awaitItem()
            assertTrue(success is UiState.Success)
            assertEquals("Melany Mills", (success as UiState.Success).data.name)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // NETWORK ERROR
    @Test
    fun `uiState emits Error on network failure`() = runTest {
        every { repository.getUserById(any()) } returns flow {
            throw IOException("No internet")
        }

        val vm = createViewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val error = awaitItem()
            assertTrue(error is UiState.Error)
            assertTrue((error as UiState.Error).message.contains("wrong", true))

            cancelAndIgnoreRemainingEvents()
        }
    }

    // HTTP ERROR
    @Test
    fun `uiState emits Error on HTTP exception`() = runTest {
        every { repository.getUserById(99) } returns flow {
            throw RuntimeException("404")
        }

        val vm = createViewModel(99)

        vm.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val error = awaitItem()
            assertTrue(error is UiState.Error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // RETRY CASE
    @Test
    fun `retry emits Success after initial Error`() = runTest {
        every { repository.getUserById(1) } returnsMany listOf(
            flow { throw IOException() },
            flow { emit(fakeUser) }
        )

        val vm = createViewModel()

        vm.uiState.test {
            assertTrue(awaitItem() is UiState.Loading)

            val error = awaitItem()
            assertTrue(error is UiState.Error)

            // retry
            vm.retry()

            val loading = awaitItem()
            assertTrue(loading is UiState.Loading)

            val success = awaitItem()
            assertTrue(success is UiState.Success)
            assertEquals(1, (success as UiState.Success).data.id)

            cancelAndIgnoreRemainingEvents()
        }
    }
}