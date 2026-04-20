package com.example.core.model

data class UserDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val company: String?,
    val username: String?,
    val address: String?,
    val zip: String?,
    val state: String?,
    val country: String?,
    val photo: String?
)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val company: String,
    val username: String,
    val address: String,
    val zip: String,
    val state: String,
    val country: String,
    val photoUrl: String
)

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    phone = phone ?: "",
    company = company ?: "",
    username = username ?: "",
    address = address ?: "",
    zip = zip ?: "",
    state = state ?: "",
    country = country ?: "",
    photoUrl = photo ?: "https://i.pravatar.cc/150?img=$id"
)
