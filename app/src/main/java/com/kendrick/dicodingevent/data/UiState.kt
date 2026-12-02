package com.kendrick.dicodingevent.data

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

fun UiState<*>?.isLoadingOrSuccess(): Boolean = this is UiState.Loading || this is UiState.Success
