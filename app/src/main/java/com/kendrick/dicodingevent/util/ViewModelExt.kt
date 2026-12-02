package com.kendrick.dicodingevent.util

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kendrick.dicodingevent.data.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Runs [block] in a coroutine and publishes Loading, then Success or Error to [target]. */
fun <T> ViewModel.fetch(target: MutableLiveData<UiState<T>>, block: suspend () -> T): Job {
    target.value = UiState.Loading
    return viewModelScope.launch {
        target.value = try {
            UiState.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.toUserMessage())
        }
    }
}
