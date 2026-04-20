package com.example.core

import com.example.core.data.remote.UserApiService
import com.example.core.data.repository.UserRepositoryImpl
import com.example.core.model.UserDto
import com.example.core.network.AppException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertFailsWith

class UserRepositoryImplTest {

    private lateinit var apiService: UserApiService
    private lateinit var repository: UserRepositoryImpl

    private val fakeUserDto = UserDto(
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
        photo = "https://json-server.dev/ai-profiles/55.png"
    )

    @Before
    fun setUp() {
        apiService = mockk()
        repository = UserRepositoryImpl(apiService)
    }

    @Test
    fun `getUsers emits mapped domain models`() = runTest {
        coEvery { apiService.getUsers() } returns listOf(fakeUserDto)

        val users = repository.getUsers().first()

        assertEquals(1, users.size)
        assertEquals("Melany Mills", users[0].name)
        assertEquals("Jettie15@yahoo.com", users[0].email)
        assertEquals("Jaskolski - Spencer", users[0].company)
        assertEquals("Alaska", users[0].state)
        assertEquals("3743 W South Street", users[0].address)
    }

    @Test
    fun `getUsers throws NetworkException on IOException`() = runTest {
        coEvery { apiService.getUsers() } throws IOException("No internet")

        val exception = assertFailsWith<AppException.NetworkException> {
            repository.getUsers().first()
        }

        assertEquals("No internet connection. Please check your network.", exception.message)
    }

    @Test
    fun `getUsers maps missing optional fields to empty strings`() = runTest {
        val minimalDto = fakeUserDto.copy(
            phone = null, company = null, address = null,
            zip = null, state = null, country = null
        )

        coEvery { apiService.getUsers() } returns listOf(minimalDto)

        val user = repository.getUsers().first()[0]

        assertEquals("", user.phone)
        assertEquals("", user.company)
        assertEquals("", user.address)
        assertEquals("", user.state)
    }

    @Test
    fun `getUserById emits correct user`() = runTest {
        coEvery { apiService.getUserById(1) } returns fakeUserDto

        val user = repository.getUserById(1).first()

        assertEquals(1, user.id)
        coVerify(exactly = 1) { apiService.getUserById(1) }
    }

    @Test
    fun `getUserById throws NetworkException on IOException`() = runTest {
        coEvery { apiService.getUserById(any()) } throws IOException("Timeout")

        assertFailsWith<AppException.NetworkException> {
            repository.getUserById(99).first()
        }
    }

    @Test
    fun `getUserById uses pravatar fallback when photo is null`() = runTest {
        val dtoWithoutPhoto = fakeUserDto.copy(id = 5, photo = null)
        coEvery { apiService.getUserById(5) } returns dtoWithoutPhoto

        val user = repository.getUserById(5).first()

        assertTrue(user.photoUrl.contains("pravatar"))
        assertTrue(user.photoUrl.contains("5"))
    }
}