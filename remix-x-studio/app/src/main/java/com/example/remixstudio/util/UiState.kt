package com.example.remixstudio.util

/**
 * UiState
 *
 * Generic global UI State wrapper handling Loading, Success, Error, and Idle states
 * when fetching data from Gemini API, Firestore, or Room local database.
 */
sealed interface UiState<out T> {
    object Idle : UiState<Nothing>
    object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>
}
