package com.example.core.data.repository

import com.example.core.data.remote.UserApiService
import com.example.core.model.UserRepository
import com.example.core.model.toDomain
import com.example.core.network.safeApiCall
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val apiService: UserApiService
) : UserRepository {

    override fun getUsers() = flow {
        val users = safeApiCall {
            apiService.getUsers().map { it.toDomain() }
        }
        emit(users)
    }

    override fun getUserById(id: Int) = flow {
        val user = safeApiCall {
            apiService.getUserById(id).toDomain()
        }
        emit(user)
    }
}
