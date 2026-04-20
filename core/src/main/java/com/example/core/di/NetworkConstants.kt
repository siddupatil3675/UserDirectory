package com.example.core.di

/**
 * Provides centralized network-related configuration constants used throughout the application,
 * primarily for configuring networking clients within the Dependency Injection (DI) layer.
 */
object NetworkConstants {
    const val BASE_URL = "https://fake-json-api.mock.beeceptor.com/"
    const val TIMEOUT_SECONDS = 30L
}