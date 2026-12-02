package com.kendrick.dicodingevent.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.kendrick.dicodingevent.data.EventType
import com.kendrick.dicodingevent.data.UiState
import com.kendrick.dicodingevent.data.isLoadingOrSuccess
import com.kendrick.dicodingevent.data.repository.EventRepository
import com.kendrick.dicodingevent.data.response.ListEventsItem
import com.kendrick.dicodingevent.util.fetch

/**
 * Shared by Home, Upcoming and Finished fragments (scoped to MainActivity),
 * so loaded data survives tab switches and orientation changes.
 */
class EventViewModel(private val repository: EventRepository) : ViewModel() {

    private val upcoming = MutableLiveData<UiState<List<ListEventsItem>>>()
    private val finished = MutableLiveData<UiState<List<ListEventsItem>>>()

    fun events(active: Int): LiveData<UiState<List<ListEventsItem>>> = target(active)

    private fun target(active: Int) = if (active == EventType.UPCOMING) upcoming else finished

    fun load(active: Int, force: Boolean = false) {
        val live = target(active)
        if (!force && live.value.isLoadingOrSuccess()) return
        fetch(live) { repository.getEvents(active) }
    }
}
