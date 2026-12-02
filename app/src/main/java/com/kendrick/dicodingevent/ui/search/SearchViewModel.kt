package com.kendrick.dicodingevent.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.kendrick.dicodingevent.data.UiState
import com.kendrick.dicodingevent.data.repository.EventRepository
import com.kendrick.dicodingevent.data.response.ListEventsItem
import com.kendrick.dicodingevent.util.fetch
import kotlinx.coroutines.Job

class SearchViewModel(private val repository: EventRepository) : ViewModel() {

    private val _result = MutableLiveData<UiState<List<ListEventsItem>>>()
    val result: LiveData<UiState<List<ListEventsItem>>> = _result

    private var lastQuery: String? = null
    private var job: Job? = null

    fun search(query: String) {
        lastQuery = query
        job?.cancel()
        job = fetch(_result) { repository.searchEvents(query) }
    }

    fun retry() {
        lastQuery?.let { search(it) }
    }
}
