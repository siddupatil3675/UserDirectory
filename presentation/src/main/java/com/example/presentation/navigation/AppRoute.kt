package com.example.presentation.navigation

import kotlinx.serialization.Serializable
/**
 * Represents the available navigation destinations within the application.
 *
 * This sealed hierarchy is used for type-safe navigation, leveraging Kotlin Serialization
 * to define routes and their associated arguments.
 */
@Serializable
sealed class AppRoute {

    @Serializable
    data object UserList : AppRoute()

    @Serializable
    data class UserDetail(
        val userId: Int,
    ) : AppRoute()
}