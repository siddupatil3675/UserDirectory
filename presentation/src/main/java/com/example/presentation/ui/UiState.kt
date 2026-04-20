package com.example.presentation.ui

/**
 * Represents the various states of the UI for a given data type [T].
 */
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
