package com.kendrick.dicodingevent.ui.common

import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import com.kendrick.dicodingevent.R
import com.kendrick.dicodingevent.data.UiState

/**
 * Shows exactly one of: loading indicator, error message (tap to retry) or content.
 */
fun <T> UiState<T>.bind(
    progress: View,
    errorView: TextView,
    content: View,
    onSuccess: (T) -> Unit
) {
    progress.isVisible = this is UiState.Loading
    errorView.isVisible = this is UiState.Error
    content.isVisible = this is UiState.Success
    when (this) {
        is UiState.Loading -> Unit
        is UiState.Error -> errorView.text = errorView.context.getString(R.string.error_retry, message)
        is UiState.Success -> onSuccess(data)
    }
}
